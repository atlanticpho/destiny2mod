#!/usr/bin/env python3
"""Real GL comparison of current projectile uniforms vs production parameter-texture VSH.

Only current shipped profiles, PNG mips and shaders are read. No previous export,
native oracle, regenerated shader math or Minecraft test-only rendering shortcut.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import re
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
RES = _project_path(ROOT / "src/main/resources")
CORE = RES / "assets/minecraft/shaders/core"
sys.path.insert(0, str(_project_path(ROOT / "build/native-screen-python")))
import moderngl
import numpy as np
from PIL import Image

sys.path.insert(0, str(_project_path(ROOT / "tools/weapon_pipeline")))
from particle_curves import Machine


class ClosedMachine(Machine):
    def evaluate(self, node):
        if node["op"] == "select":
            value = self.evaluate(node["arg"]); components = node["components"]
            return np.full(4, value[components[0]]) if node.get("splat", False) else np.r_[value[components], np.zeros(4-len(components))]
        if node["op"] == "splice":
            first, second = [self.evaluate(n) for n in node["args"]]
            result = first.copy(); result[node["components"]] = second[:len(node["components"])];return result
        return super().evaluate(node)


def source(name):
    file = CORE / name
    if not file.exists():
        file = RES / "assets/minecraft/shaders/include" / name
    text = file.read_text(encoding="utf-8")
    text = re.sub(r'^\s*#moj_import\s+["<]([^">]+)[">]\s*$',
                  lambda m: re.sub(r'^\s*#version[^\n]*', '', source(m[1]), flags=re.M), text, flags=re.M)
    return re.sub(r'#version\s+150', '#version 330', text)


def sample(rows, age):
    a = np.asarray(rows, np.float32)
    hi = min(len(a) - 1, max(1, int(np.searchsorted(a[:, 0], age))))
    fraction = np.clip((age - a[hi - 1, 0]) / (a[hi, 0] - a[hi - 1, 0]), 0, 1)
    return a[hi - 1] + (a[hi] - a[hi - 1]) * fraction


def parameters(layer, variant, fraction, clock):
    track = layer["variants"][variant]
    s = sample(track["samples"], track["lifetime"] * fraction)
    vm = ClosedMachine({"defaults": []}, {}, 1, host_scalars={0: clock, 1: clock})
    values = [np.asarray(vm.evaluate(expression), np.float32) for expression in track.get("uniform_expressions", [])]
    mode = layer["mode"]
    if mode == 2 and values:
        s[16:20] = values[0]
    if mode == 5:
        s[10:14] = values[0]
    extra = np.zeros(9, np.float32)
    if mode in (4, 9, 10):
        extra = sample(track["extra_samples"], track["lifetime"] * fraction)
        s[10:14], s[16:20], extra[1:5] = values[0], values[1], values[2]
    return np.asarray([[*s[3:6], 0], s[6:10], s[10:14], s[16:20], extra[1:5], extra[5:9]], np.float32)


class Fixture:
    def __init__(self):
        self.ctx = moderngl.create_standalone_context(require=330)
        self.old = self.ctx.program(vertex_shader=source("d2_projectile_effect.vsh"), fragment_shader=source("d2_projectile_effect.fsh"))
        self.batch = self.ctx.program(vertex_shader=source("d2_projectile_batch.vsh"), fragment_shader=source("d2_projectile_batch.fsh"))
        self.target = self.ctx.texture((80, 80), 4, dtype="f4")
        self.fb = self.ctx.framebuffer([self.target], self.ctx.depth_renderbuffer((80, 80)))
        self.texture_cache = {}
        java = (_project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeProjectileBatch.java")).read_text()
        self.capacity = int(re.search(r'CAPACITY\s*=\s*(\d+)', java)[1])
        self.row_ids = [0, 1, 3, 127, 255, 256, self.capacity - 2, self.capacity - 1]
        self.parameter_texture = self.ctx.texture((6, self.capacity), 4, dtype="f4")
        self.parameter_texture.filter = (moderngl.NEAREST, moderngl.NEAREST)
        self.parameter_texture.use(4)
        for program in (self.old, self.batch):
            for name in ("ModelViewMat", "ProjMat"):
                program[name].write(np.eye(4, dtype=np.float32).tobytes())
            for slot, name in enumerate(("Sampler0", "SourceMask", "SourceShape", "SourcePalette")):
                if name in program:
                    program[name] = slot
        self.batch["SourceParameters"] = 4

    def texture(self, specification):
        key = specification["texture"]
        if key in self.texture_cache:
            return self.texture_cache[key]
        levels = []
        for mip in specification["mips"]:
            a = np.asarray(Image.open(RES / mip["asset"]).convert("RGBA"), np.float32) / 255
            if specification.get("srgb"):
                rgb = a[:, :, :3]
                a[:, :, :3] = np.where(rgb <= .04045, rgb / 12.92, ((rgb + .055) / 1.055) ** 2.4)
            levels.append(np.ascontiguousarray(a))
        h, w, _ = levels[0].shape
        texture = self.ctx.texture((w, h), 4, levels[0].tobytes(), dtype="f4")
        if len(levels) > 1:
            texture.build_mipmaps(0, len(levels) - 1)
            for level, a in enumerate(levels[1:], 1):
                texture.write(a.tobytes(), level=level)
        texture.filter = (moderngl.LINEAR_MIPMAP_NEAREST if len(levels) > 1 else moderngl.LINEAR, moderngl.LINEAR)
        texture.repeat_x, texture.repeat_y = specification.get("wrap", [True, True])
        self.texture_cache[key] = texture
        return texture

    def layer(self, layer):
        for slot in range(4):
            self.texture(layer["textures"][min(slot, len(layer["textures"]) - 1)]).use(slot)
        for program in (self.old, self.batch):
            common = {"Mode": layer["mode"], "MaskExponent": layer["mask_exponent"],
                      "SourceUVScale": layer.get("source_uv_scale", 1),
                      "SourceMaskMaxLod": len(layer["textures"][3 if layer["mode"] == 9 else min(1, len(layer["textures"]) - 1)]["mips"]) - 1,
                      "SourceAtlas": [*layer.get("atlas_scale", [1, 1]), *layer.get("atlas_offset", [0, 0])],
                      "SourceAtlasCount": layer.get("atlas_count", 1)}
            for name, value in common.items():
                if name in program:
                    program[name] = value

    def geometry(self, layer, overlap, reverse=False, depth=.0):
        records = []
        for i in range(8):
            col, row = i % 4, i // 4
            if overlap:
                x, y, size = -.72 + i * .025, -.70 + i * .023, 1.36
            else:
                x, y, size = -.98 + col * .49, -.98 + row * .98, .46
            xmax = 1 if layer["mode"] in (1, 3) else 18
            points = [(x, y, 0, 0), (x + size, y, xmax, 0), (x + size, y + size, xmax, 1), (x, y + size, 0, 1)]
            corners = []
            for corner in (0, 1, 2, 0, 2, 3):
                px, py, u, v = points[corner]
                corners.append((px, py, depth, 1, 1, 1, .25 + i * .09, u, v))
            records.append(np.asarray(corners, np.float32))
        order = list(range(8))
        if reverse:
            order.reverse()
        return records, order

    def draw(self, layers, fraction, clock, overlap, reverse, batched, occluded=False):
        self.fb.use(); self.ctx.viewport = (0, 0, 80, 80)
        self.fb.clear(.07, .11, .17, .2, depth=.2 if occluded else 1)
        self.ctx.enable(moderngl.BLEND | moderngl.DEPTH_TEST)
        self.ctx.depth_func = "<="
        self.ctx.depth_mask = False
        self.ctx.blend_func = (moderngl.ONE, moderngl.ONE_MINUS_SRC_ALPHA, moderngl.ONE, moderngl.ONE_MINUS_SRC_ALPHA)
        for layer in layers:
            self.layer(layer)
            rows = [parameters(layer, i, fraction, clock) for i in range(8)]
            vertices, order = self.geometry(layer, overlap, reverse)
            if batched:
                texels = np.zeros((self.capacity, 6, 4), np.float32)
                for i, row in enumerate(rows):
                    texels[self.row_ids[i]] = row
                self.parameter_texture.write(texels.tobytes()); self.parameter_texture.use(4)
                floating = self.ctx.buffer(np.concatenate([vertices[i] for i in order]).tobytes())
                indices = self.ctx.buffer(np.asarray([[self.row_ids[i], 0] for i in order for _ in range(6)], np.int32).tobytes())
                vao = self.ctx.vertex_array(self.batch, [(floating, "3f 4f 2f", "Position", "Color", "UV0"), (indices, "2i", "UV1")])
                vao.render(moderngl.TRIANGLES); vao.release();floating.release();indices.release()
            else:
                for i in order:
                    for n, value in zip(("Tint", "Control", "UVTransform", "MaskTransform", "NoiseTransform", "ExtraMasks"), rows[i]):
                        if n in self.old:
                            self.old[n] = tuple(value[:3] if n == "Tint" else value)
                    floating = self.ctx.buffer(vertices[i].tobytes())
                    vao = self.ctx.vertex_array(self.old, [(floating, "3f 4f 2f", "Position", "Color", "UV0")])
                    vao.render(moderngl.TRIANGLES);vao.release();floating.release()
        return np.frombuffer(self.target.read(), np.float32).reshape(80, 80, 4).copy()


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path, default=_project_path(ROOT / "build/projectile-perf-20261009/native-projectile-batch-gpu.json"))
    args = parser.parse_args()
    fixture = Fixture();cases=[];modes=set();layers=0;nonzero=0;maximum=0
    profiles = list(sorted((RES / "assets/destiny2_gunpack/native").glob("*_projectile_effects.json")))
    for path in profiles:
        profile = json.loads(path.read_text())
        for layer in profile["layers"]:
            modes.add(layer["mode"]);layers+=1
        for fraction, clock, overlap, reverse, occluded in ((.08, 0, False, False, False), (.31, .25, True, False, False), (.72, 3.5, True, True, False), (.31, 51.25, True, False, True)):
            old = fixture.draw(profile["layers"], fraction, clock, overlap, reverse, False, occluded)
            batch = fixture.draw(profile["layers"], fraction, clock, overlap, reverse, True, occluded)
            error = float(np.max(np.abs(old - batch)));maximum=max(maximum,error)
            changes=int(np.count_nonzero(np.max(np.abs(old-np.asarray([.07,.11,.17,.2],np.float32)),axis=2)>1e-6));nonzero+=changes>0
            cases.append(dict(profile=path.name,fraction=fraction,clock=clock,overlap=overlap,reverse_order=reverse,occluded=occluded,max_absolute_error=error,changed_pixels=changes))
            assert error <= 2e-5, cases[-1]
            if occluded:
                assert changes == 0, cases[-1]
    assert modes == set(range(1,11)), modes
    assert nonzero > len(profiles), "Insufficient nonzero original material coverage"
    hashes={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in (CORE/"d2_projectile_effect.fsh",CORE/"d2_projectile_batch.vsh",CORE/"d2_projectile_batch.fsh")}
    report=dict(schema="actual_current_projectile_uniform_vs_parameter_texture_gpu_v1",status="PASS",gpu=fixture.ctx.info["GL_RENDERER"],profiles=len(profiles),layers=layers,modes=sorted(modes),cases=cases,max_absolute_error=maximum,nonzero_cases=nonzero,shader_sha256=hashes,all_eight_source_variants_per_case=True,source_native_png_mips_srgb=True,parameter_row_indices=fixture.row_ids,real_rgba32f_parameter_texture=True,old_export_or_native_oracle_used=False,whole_minecraft_pipeline_verified=False,boundary="Current production GLSL uniform path versus actual production batch vertex/fragment shaders on a real GL device; original current profile variants/clock expressions/textures, premultiplied multi-layer order and opaque depth. Does not prove Minecraft emitter timing, hand or Iris routing.")
    args.output.parent.mkdir(parents=True,exist_ok=True);args.output.write_text(json.dumps(report,indent=2)+"\n",encoding="utf-8")
    print(json.dumps({k:report[k] for k in ("status","gpu","profiles","layers","modes","max_absolute_error","nonzero_cases")}))


if __name__ == "__main__":
    main()
