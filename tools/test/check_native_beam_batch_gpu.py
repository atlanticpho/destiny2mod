#!/usr/bin/env python3
"""Current source beam GLSL uniforms versus actual float32 segment texture VSH."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import re
from pathlib import Path

from check_native_projectile_batch_gpu import ClosedMachine, Fixture, CORE, RES, ROOT, moderngl, np, source


class BeamMachine(ClosedMachine):
    def __init__(self, clock, inputs):
        super().__init__({"defaults": []}, {}, 1, host_scalars={0: clock, 1: clock})
        self.inputs = inputs

    def evaluate(self, node):
        if node["op"] == "beam_input":
            return np.full(4, self.inputs[node["key"]], np.float32)
        return super().evaluate(node)


def parameters(layer, variant, clock, source_length):
    inputs = {"aim": variant/7, "longitudinal": (variant+.5)/8, "age": variant/8, "beam_length": source_length}
    vm = BeamMachine(clock, inputs)
    expressions = layer.get("expression_variants", [layer.get("expressions")]*8)[variant]
    value = lambda name: np.asarray(vm.evaluate(expressions[name]), np.float32)
    tint, uv = value("color"), value("uv")
    control = [value("visibility")[0] if layer["mode"] == 2 else 1,
               value("mask_bias")[0], value("mask_gain")[0], value("intensity")[0]]
    mask = value("mask_uv") if layer["mode"] > 0 else np.asarray([1, 1, 0, 0], np.float32)
    phase = value("palette_phase")[0] if layer["mode"] == 2 else 0
    return np.asarray([[*tint[:3], 1], control, uv, mask, [phase, 0, 0, 0]], np.float32)


class BeamFixture(Fixture):
    def __init__(self):
        self.ctx = moderngl.create_standalone_context(require=330)
        self.old = self.ctx.program(vertex_shader=source("d2_projectile_beam.vsh"), fragment_shader=source("d2_projectile_beam.fsh"))
        self.batch = self.ctx.program(vertex_shader=source("d2_projectile_beam_batch.vsh"), fragment_shader=source("d2_projectile_beam_batch.fsh"))
        self.target = self.ctx.texture((96, 96), 4, dtype="f4")
        self.fb = self.ctx.framebuffer([self.target], self.ctx.depth_renderbuffer((96, 96)))
        self.texture_cache = {}
        java = (_project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeBeamBatch.java")).read_text()
        self.capacity = int(re.search(r'CAPACITY\s*=\s*(\d+)', java)[1])
        self.row_ids = [0, 1, 3, 127, 255, 256, self.capacity-2, self.capacity-1]
        self.parameter_texture = self.ctx.texture((5, self.capacity), 4, dtype="f4")
        self.parameter_texture.filter = (moderngl.NEAREST, moderngl.NEAREST)
        self.parameter_texture.use(3)
        for program in (self.old, self.batch):
            program["ModelViewMat"].write(np.eye(4, dtype=np.float32).tobytes())
            # Preserve full view-space distance while sampling a single valid
            # screen plane: these are shader-unit probes, not fake MC cameras.
            projection = np.eye(4, dtype=np.float32);projection[2, 2] = 0
            program["ProjMat"].write(projection.tobytes())
            for slot, name in enumerate(("Sampler0", "SourceMask", "SourcePalette")):
                if name in program:
                    program[name] = slot
        self.batch["SourceParameters"] = 3

    def layer(self, layer, scale):
        textures = layer.get("textures", [layer["texture"]])
        textures = list(textures);textures[0] = layer["texture"]
        for slot in range(3):
            self.texture(textures[min(slot, len(textures)-1)]).use(slot)
        for program in (self.old, self.batch):
            for name, value in {"SourceScale": scale, "MaskMix": layer["mask_mix"], "Mode": layer["mode"], "PaletteMaxLod": len(textures[-1]["mips"])-1}.items():
                if name in program:
                    program[name] = value

    def geometry(self, source_length, distance, overlap, reverse):
        records=[]
        for i in range(8):
            if overlap:
                x, y, width, height = -.75+i*.025, -.55+i*.018, 1.4, .8
            else:
                x, y, width, height = -.98+(i%4)*.49, -.93+(i//4)*.95, .46, .70
            p=[(x,y,0,0),(x+width,y,source_length,0),(x+width,y+height,source_length,1),(x,y+height,0,1)]
            records.append(np.asarray([[p[k][0],p[k][1],distance,p[k][2],p[k][3]] for k in (0,1,2,0,2,3)],np.float32))
        order=list(range(8))
        if reverse:
            order.reverse()
        return records,order

    def draw(self, layers, clock, source_length, distance, scale, overlap, reverse, batched, occluded=False):
        self.fb.use();self.ctx.viewport=(0,0,96,96)
        self.fb.clear(.07,.11,.17,.2,depth=.2 if occluded else 1)
        self.ctx.enable(moderngl.BLEND|moderngl.DEPTH_TEST);self.ctx.depth_func="<=";self.ctx.depth_mask=False
        self.ctx.blend_func=(moderngl.ONE,moderngl.ONE,moderngl.ONE,moderngl.ONE)
        for layer in layers:
            self.layer(layer,scale)
            rows=[parameters(layer,i,clock,source_length) for i in range(8)]
            vertices,order=self.geometry(source_length,distance,overlap,reverse)
            if batched:
                texels=np.zeros((self.capacity,5,4),np.float32)
                for i,row in enumerate(rows):
                    texels[self.row_ids[i]]=row
                self.parameter_texture.write(texels.tobytes());self.parameter_texture.use(3)
                floating=self.ctx.buffer(np.concatenate([vertices[i] for i in order]).tobytes())
                indices=self.ctx.buffer(np.asarray([[self.row_ids[i],0] for i in order for _ in range(6)],np.int32).tobytes())
                vao=self.ctx.vertex_array(self.batch,[(floating,"3f 2f","Position","UV0"),(indices,"2i","UV1")])
                vao.render(moderngl.TRIANGLES);vao.release();floating.release();indices.release()
            else:
                for i in order:
                    for name,value in zip(("Tint","Control","UVTransform","MaskTransform","PalettePhase"),rows[i]):
                        if name in self.old:
                            self.old[name]=float(value[0]) if name=="PalettePhase" else tuple(value[:3] if name=="Tint" else value)
                    floating=self.ctx.buffer(vertices[i].tobytes())
                    vao=self.ctx.vertex_array(self.old,[(floating,"3f 2f","Position","UV0")])
                    vao.render(moderngl.TRIANGLES);vao.release();floating.release()
        return np.frombuffer(self.target.read(),np.float32).reshape(96,96,4).copy()


def main():
    parser=argparse.ArgumentParser();parser.add_argument("--output",type=Path,default=_project_path(ROOT/"build/projectile-perf-20261009/native-beam-batch-gpu.json"));args=parser.parse_args()
    fixture=BeamFixture();cases=[];modes=set();layers=0;nonzero=0;maximum=0
    profiles=list(sorted((RES/"assets/destiny2_gunpack/native").glob("*_beam_effects.json")))
    settings=[(0,2,.25,1,False,False,False),(.25,12,3.5,1,True,False,False),(3.5,96,48,1,True,True,False),(51.25,256,96,.5,True,False,False),(.25,24,8,1,True,False,True)]
    for path in profiles:
        profile=json.loads(path.read_text())
        modes.update(l["mode"] for l in profile["layers"]);layers+=len(profile["layers"])
        for perspective in ("first_person","third_person"):
            selected=[l for l in profile["layers"] if l["perspective"]==perspective]
            for clock,length,distance,scale,overlap,reverse,occluded in settings:
                old=fixture.draw(selected,clock,length,distance,scale,overlap,reverse,False,occluded)
                batch=fixture.draw(selected,clock,length,distance,scale,overlap,reverse,True,occluded)
                delta=np.abs(old-batch);error=float(np.max(delta));maximum=max(maximum,error)
                relative=float(np.max(delta/np.maximum(np.abs(old),1.0)))
                changes=int(np.count_nonzero(np.max(np.abs(old-np.asarray([.07,.11,.17,.2],np.float32)),axis=2)>1e-6));nonzero+=changes>0
                row=dict(profile=path.name,perspective=perspective,clock=clock,source_length=length,view_distance=distance,source_scale=scale,overlap=overlap,reverse_order=reverse,occluded=occluded,max_absolute_error=error,max_relative_to_max_one_or_signal=relative,maximum_hdr_signal=float(np.max(np.abs(old))),changed_pixels=changes);cases.append(row)
                assert np.all(delta<=2e-6+3e-6*np.abs(old)),row
                if occluded:
                    assert changes==0,row
    assert len(profiles)==2 and layers==12 and modes=={0,1,2}
    assert nonzero>=12,"Insufficient source beam nonzero output coverage"
    shaders=[CORE/"d2_projectile_beam.fsh",CORE/"d2_projectile_beam_batch.vsh",CORE/"d2_projectile_beam_batch.fsh",RES/"assets/minecraft/shaders/include/d2_beam_core.glsl"]
    result=dict(schema="actual_current_beam_uniform_vs_parameter_texture_gpu_v1",status="PASS",gpu=fixture.ctx.info["GL_RENDERER"],profiles=len(profiles),layers=layers,modes=sorted(modes),cases=cases,max_absolute_error=maximum,nonzero_cases=nonzero,shader_sha256={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in shaders},parameter_texture_shape=[5,fixture.capacity],parameter_row_indices=fixture.row_ids,real_rgba32f_parameter_texture=True,source_native_png_mips_srgb=True,source_beam_input_keys=["aim","longitudinal","age","beam_length"],all_eight_source_variants_per_case=True,old_export_or_native_oracle_used=False,whole_minecraft_pipeline_verified=False,boundary="Real GL current source beam uniform versus actual batch shaders. All 12 material layers, 8 source variants/segment-input sets, source mips, varying derivatives/length/view-distance, additive multi-layer order and opaque depth. Does not prove MC emitter timing, muzzle capture, Iris routing or original scene externs.")
    args.output.parent.mkdir(parents=True,exist_ok=True);args.output.write_text(json.dumps(result,indent=2)+"\n",encoding="utf-8")
    print(json.dumps({k:result[k] for k in ("status","gpu","profiles","layers","modes","max_absolute_error","nonzero_cases")}))


if __name__=="__main__":
    main()
