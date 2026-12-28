"""Port exact 245048 material 80C36015 pixel core; no particle host assumptions.

Stages source-identical mip PNGs plus NativeMuzzleFlash.Texture-compatible refs.
The GPU check compares a compact GLSL port, a register-by-register HLSL
translation, and independent NumPy arithmetic fed the actual GPU noise samples.
It does not claim D3D execution, emitter/sequence fidelity, or Minecraft acceptance.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import ctypes
import hashlib
import json
import re
import shutil
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / "art/abilities/d2_skills_245048_20261010/skill_effects_20261012")
MATERIAL = "80C36015"
PINS = {
    "80C36015_Pixel.hlsl": "91f67212a662079a2341b3ee18abadf97ab474cde22b64a07db0630f8c32422f",
    "80C36015_Pixel.bin": "bc1f99959f36e4b17390d9f250fb03d3672fa982175546621300e3a7bd6e2e61",
}


def sha(path):
    return hashlib.sha256(_project_path(Path(path)).read_bytes()).hexdigest()


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2, allow_nan=False) + "\n", encoding="utf-8")


def fmt(value):
    value = format(value, ".10g")
    return value if "." in value or "e" in value else value + ".0"


def core_shader(cb):
    color = ", ".join(fmt(v) for v in cb[100][:3])
    return f'''// Exact material {MATERIAL} / Pixel shader 80C3113E.
// Sampler objects own original wrap, trilinear filtering, mip bias -0.5.
// NativeNoise1 MUST be hardware sRGB; NativeNoise0 linear. Never bias twice.
uniform sampler2D NativeNoise0;
uniform sampler2D NativeNoise1;
uniform vec4 SourceCb10; // Generic[1] from source material TFX; supplied by owner.
uniform vec4 SourceCb11; // Generic[2] from source material TFX; supplied by owner.
const vec3 SourceColor100 = vec3({color});
const float SourceWarp103 = {fmt(cb[103][0])};
const float SourceAlphaExponent110 = {fmt(cb[110][0])};
// Exposure cb13[1].x/w=1, cb8[7].xyz=1; scene fog contribution=0.
// These are declared MC scene adapters, not recovered Destiny scene inputs.
vec4 d2ShieldMaterial(vec3 v0) {{
    vec2 flow = texture(NativeNoise0, v0.xy * SourceCb11.xy + SourceCb11.zw).xy;
    vec2 warped = v0.xy + (flow - vec2(0.5)) * SourceWarp103;
    vec3 noise = clamp(texture(NativeNoise1, warped * SourceCb10.xy + SourceCb10.zw).xyz
                       * 0.75 + vec3(0.25), 0.0, 1.0);
    float radial = clamp(length(warped - vec2(0.5)) * -2.5 + 1.25, 0.0, 1.0);
    // Preserve source log2/exp2 order and edge discard; do not replace shape.
    radial = min(1.0, exp2(SourceAlphaExponent110 * log2(radial)));
    if (radial * 0.400000006 - 9.99999997e-7 < 0.0) discard;
    float alpha = clamp(v0.z * (0.400000006 * radial), 0.0, 1.0);
    float colorRadius = clamp(length(v0.xy - vec2(0.5)) * 5.78034687 - 0.393063992, 0.0, 1.0);
    vec3 color = SourceColor100 + colorRadius * vec3(-0.233869001, -0.130364001, -0.225270003);
    color = max(vec3(0.0), (color * noise - vec3(2.51188652e-7)) * 1.00000024);
    return vec4(color * 10.0 * alpha, alpha); // source HDR10, premultiplied.
}}
'''


def literal_shader(hlsl, cb):
    body = hlsl.split("  r0.xy = v0.xy", 1)[1]
    body = "  r0.xy = v0.xy" + body.split("  r0.yzw = cb13[1].www", 1)[0]
    body = re.sub(r"float([234])\(", r"vec\1(", body)
    body = body.replace("t0.Sample(s1_s, r0.xy)", "texture(NativeNoise0, r0.xy)")
    body = body.replace("t1.Sample(s1_s, r0.xy)", "texture(NativeNoise1, r0.xy)")
    body = body.replace("saturate(", "sourceSaturate(")
    body = body.replace("min(1, r0.x)", "min(1.0, r0.x)")
    body = body.replace("cmp(r0.y < 0)", "(r0.y < 0.0 ? 1.0 : 0.0)")
    body = body.replace("r0.y != 0", "r0.y != 0.0")
    body = body.replace("cb0[10]", "SourceCb10").replace("cb0[11]", "SourceCb11")
    for i in (100, 103, 110):
        body = body.replace(f"cb0[{i}]", "vec4(" + ",".join(fmt(v) for v in cb[i]) + ")")
    if "cb0[" in body or "Sample(" in body or "cmp(" in body:
        raise ValueError("Untranslated source pixel core")
    return '''uniform sampler2D NativeNoise0;
uniform sampler2D NativeNoise1;
uniform vec4 SourceCb10, SourceCb11;
float sourceSaturate(float x){return clamp(x,0.0,1.0);}
vec3 sourceSaturate(vec3 x){return clamp(x,0.0,1.0);}
vec4 d2ShieldMaterial(vec3 v0){vec4 r0=vec4(0.0),r1=vec4(0.0);
''' + body + "return vec4(r0.yzw * 10.0 * r0.xxx,r0.x);\n}\n"


def source_textures(stage, out):
    sampler = stage["samplers"][0]
    assert sampler["address_u"] == sampler["address_v"] == 1 and sampler["filter"] == 21
    assert sampler["mip_bias"] == -0.5
    result = []
    for texture in sorted(stage["textures"], key=lambda t: t["slot"]):
        mips = []
        for level in texture["native_mips"]["levels"]:
            source = _project_path(Path(level["file"]))
            digest = sha(source)
            relative = _project_path(Path("assets/destiny2mod/textures/native_skills/vfx")) / (digest + "_m" + str(level["mip"]) + ".png")
            target = out / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            if target.exists() and sha(target) != digest:
                raise ValueError("Conflicting staged original mip " + str(target))
            if not target.exists():
                shutil.copy2(source, target)
            mips.append(dict(texture="destiny2mod:native_skills/vfx/" + target.stem,
                             file=str(relative).replace("\\", "/"), source=str(source), sha256=digest,
                             width=level["width"], height=level["height"], mip=level["mip"]))
        result.append(dict(texture=mips[0]["texture"], srgb=texture["srgb"], wrap=[True, True],
                           lod=[sampler["mip_bias"], sampler["min_lod"], min(sampler["max_lod"], len(mips)-1), 0.0],
                           mips=mips, source_tag=texture["tag"], slot=texture["slot"],
                           source_sampler=sampler, native_mip_count=texture["native_mips"]["native_mip_count"],
                           source_full_mip_bytes_sha256=texture["native_mips"]["source_sha256"]))
    return result


def gpu_verify(out, compact, literal, textures):
    import numpy as np
    from PIL import Image
    sys.path.insert(0, str(_project_path(ROOT / "build/native-screen-python")))
    import moderngl
    ctx = moderngl.create_standalone_context(require=330)
    gl = ctypes.windll.opengl32
    gl.glTexParameterf.argtypes = [ctypes.c_uint, ctypes.c_uint, ctypes.c_float]
    installed = []; sampler_checks=[]
    for ref in textures:
        size = ref["mips"][0]
        # Allocate chain, then overwrite EVERY generated level with exact original PNG bytes.
        tex = ctx.texture((size["width"], size["height"]), 4, dtype="f1",
                          internal_format=0x8C43 if ref["srgb"] else 0x8058)
        tex.build_mipmaps(0, len(ref["mips"])-1)
        for mip in ref["mips"]:
            raw = Image.open(out / mip["file"]).convert("RGBA").tobytes()
            tex.write(raw, level=mip["mip"])
            if tex.read(level=mip["mip"]) != raw:
                raise ValueError("GPU original mip differs from uploaded source")
        tex.filter = (moderngl.LINEAR_MIPMAP_LINEAR, moderngl.LINEAR)
        tex.repeat_x = tex.repeat_y = True
        tex.use(ref["slot"])
        gl.glTexParameterf(0x0DE1, 0x8501, -0.5)  # GL_TEXTURE_LOD_BIAS
        bias=ctypes.c_float()
        gl.glGetTexParameterfv(0x0DE1,0x8501,ctypes.byref(bias))
        assert bias.value == -.5,"Original sampler mip bias was not applied"
        sampler_checks.append(dict(slot=ref["slot"],original_mips_readback_equal=True,
                                   mip_count=len(ref["mips"]),srgb_internal_format=ref["srgb"],mip_bias=bias.value))
        installed.append(tex)
    vertex = '''#version 330
in vec2 position;out vec2 uv;
void main(){uv=position*.5+.5;gl_Position=vec4(position,0,1);}
'''
    programs = []
    for source in (compact, literal):
        fragment = "#version 330\nin vec2 uv;uniform float VertexAlpha;\n" + source + '''
layout(location=0) out vec4 Color;layout(location=1) out vec4 Noise0;layout(location=2) out vec4 Noise1;
void main(){
  Noise0=texture(NativeNoise0,uv*SourceCb11.xy+SourceCb11.zw);
  vec2 warped=uv+(Noise0.xy-vec2(.5))*.1;
  Noise1=texture(NativeNoise1,warped*SourceCb10.xy+SourceCb10.zw);
  Color=d2ShieldMaterial(vec3(uv,VertexAlpha));
}
'''
        p = ctx.program(vertex_shader=vertex, fragment_shader=fragment)
        for slot in range(2):p[f"NativeNoise{slot}"].value = slot
        programs.append(p)
    size = 192
    targets = [ctx.texture((size,size),4,dtype="f4") for _ in range(3)]
    frame = ctx.framebuffer(targets);frame.use()
    vb = ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1], dtype="f4").tobytes())
    vaos = [ctx.simple_vertex_array(p,vb,"position") for p in programs]
    yy,xx=np.mgrid[:size,:size]
    uv=np.stack([(xx+.5)/size,(yy+.5)/size],axis=-1).astype("f4")
    color100=np.asarray([.32689324,.20437221,.6962496],dtype="f4")
    checks=[];previews=[]
    for clock,alpha in [(0,0),(0,.2),(0,1),(.137,1),(.63,1),(1.4,1),(4.8,1),(17.17,1)]:
        cb10=(.75,1,(2*clock)%1,(.1*clock)%1)
        cb11=(.2,1,(2.2*clock)%1,(.4*clock)%1)
        results=[]
        for p,vao in zip(programs,vaos):
            p["SourceCb10"].value=cb10;p["SourceCb11"].value=cb11;p["VertexAlpha"].value=alpha
            frame.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
            results.append([np.frombuffer(t.read(),dtype="f4").reshape(size,size,4).copy() for t in targets])
        compact_pixels=results[0][0];literal_pixels=results[1][0]
        np.testing.assert_allclose(compact_pixels,literal_pixels,rtol=3e-6,atol=3e-6)
        # A source discard suppresses all MRT writes. Test only retained pixels.
        live=compact_pixels[...,3]>0
        oracle_error=0.0
        if live.any():
            n0,n1=results[0][1][...,:2],results[0][2][...,:3]
            warped=uv+(n0-.5)*np.float32(.1)
            radial=np.clip(np.sqrt(np.sum((warped-.5)**2,axis=-1))*(-2.5)+1.25,0,1)
            radial=np.minimum(1,np.exp2(np.float32(3)*np.log2(np.maximum(radial,np.finfo(np.float32).tiny))))
            a=np.clip(np.float32(alpha)*np.float32(.400000006)*radial,0,1)
            cr=np.clip(np.sqrt(np.sum((uv-.5)**2,axis=-1))*np.float32(5.78034687)-np.float32(.393063992),0,1)
            c=color100+cr[...,None]*np.asarray([-.233869001,-.130364001,-.225270003],dtype="f4")
            noise=np.clip(n1*.75+.25,0,1)
            c=np.maximum(0,(c*noise-np.float32(2.51188652e-7))*np.float32(1.00000024))
            oracle=np.concatenate([c*10*a[...,None],a[...,None]],axis=-1)
            np.testing.assert_allclose(compact_pixels[live],oracle[live],rtol=2e-5,atol=2e-5)
            oracle_error=float(np.max(np.abs(compact_pixels[live]-oracle[live])))
        checks.append(dict(clock_fixture=clock,vertex_alpha_fixture=alpha,live_pixels=int(live.sum()),
                           max_register_translation_error=float(np.max(abs(compact_pixels-literal_pixels))),
                           max_numpy_material_error=oracle_error,max_rgb=float(compact_pixels[...,:3].max())))
        if alpha==1:
            # Review display only: preserve raw float HDR separately; display uses documented Reinhard.
            np.save(out/f"gpu_hdr_{clock:g}.npy",compact_pixels)
            rgb=compact_pixels[...,:3];display=np.clip(rgb/(1+rgb),0,1)
            im=Image.fromarray(np.round(display*255).astype("u1"),"RGB").transpose(Image.Transpose.FLIP_TOP_BOTTOM)
            im.save(out/f"gpu_material_{clock:g}.png");previews.append(im)
    assert any(c["max_rgb"]>1 for c in checks),"HDR10 was unexpectedly clamped"
    assert any(c["live_pixels"]==0 for c in checks),"zero source alpha did not suppress premultiplied RGB"
    sheet=Image.new("RGB",(size*3,size*2))
    for i,im in enumerate(previews):sheet.paste(im,(i%3*size,i//3*size))
    sheet.save(out/"gpu_material_contact_sheet.png")
    write(out/"gpu_validation_receipt.json",dict(status="passed",renderer=ctx.info["GL_RENDERER"],checks=checks,sampler_checks=sampler_checks,
        scope="Pixel core on UV fixture, source mips and source sampler. Not native D3D execution or MC rendering.",
        mip_policy="Every authored mip uploaded; no generated mip survives.",
        fixtures="cb10/cb11 owner-Generic example values supplied for checking; particle placement/host not inferred.",
        color_space="Noise1 uses hardware sRGB decode before filtering; noise0 linear; output linear float HDR.",
        display_only="PNG previews Reinhard RGB/(1+RGB); NPY contains unclamped shader output."))


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out",type=Path,default=EV/"native_vfx_port_20261012/shield_material_run1")
    parser.add_argument("--gpu",action="store_true")
    args=parser.parse_args();out=args.out.resolve();out.mkdir(parents=True,exist_ok=True)
    source=EV/"material_run1/materials";pins={}
    for name,expected in PINS.items():
        path=source/name;actual=sha(path)
        if actual!=expected:raise ValueError("Pinned source changed: "+str(path))
        pins[name]=dict(path=str(path),sha256=actual)
    data=(source/"80C36015_Pixel.bin").read_bytes()
    if data[:4]!=b"DXBC":raise ValueError("Not original DXBC")
    chunk_count=struct.unpack_from("<I",data,28)[0]
    chunks=[data[struct.unpack_from("<I",data,32+4*i)[0]:][:4].decode("ascii") for i in range(chunk_count)]
    materials=json.loads((source/"materials.json").read_text(encoding="utf-8-sig"))
    material=next(m for m in materials if m["material"]==MATERIAL);stage=material["stages"]["Pixel"]
    sys.path.insert(0,str(_project_path(ROOT/"tools/weapon_pipeline")))
    from reticle_material import decode
    tfx=decode(dict(stage,tfx_bytecode=stage["bytecode"]))
    if tfx["status"]!="decoded":raise ValueError(tfx)
    assert tfx["outputs"]["10"]["expression"]==dict(op="input",kind="vec4",extern=26,name=None,index=1)
    assert tfx["outputs"]["11"]["expression"]==dict(op="input",kind="vec4",extern=26,name=None,index=2)
    cb=stage["cbuffer"];hlsl=(source/"80C36015_Pixel.hlsl").read_text()
    compact=core_shader(cb);literal=literal_shader(hlsl,cb)
    (out/"shield_material.glsl").write_text(compact,encoding="utf-8")
    (out/"shield_material_register_translation.glsl").write_text(literal,encoding="utf-8")
    textures=source_textures(stage,out)
    freeze_path=EV/"material_run1/source_freeze_materials.json"
    freeze=json.loads(freeze_path.read_text(encoding="utf-8-sig"))
    manifest=dict(schema=1,material=MATERIAL,pixel_shader=stage["shader"],source_version=freeze["source_version"],
        extraction_freeze=dict(path=str(freeze_path),sha256=sha(freeze_path),data=freeze),
        source_files=pins,dxbc_chunks=chunks,source_material_index=dict(path=str(source/"materials.json"),sha256=sha(source/"materials.json")),
        source_tfx=tfx,textures=textures,render_states=material["render_states"],
        constants={str(i):cb[i] for i in (100,103,110)},
        shader=dict(file="shield_material.glsl",sha256=sha(out/"shield_material.glsl"),samplers=["NativeNoise0","NativeNoise1"],
                    uniforms=["SourceCb10","SourceCb11"],function="vec4 d2ShieldMaterial(vec3 v0)",
                    vertex_input="v0.xy source UV, v0.z source alpha; source VS supplied by caller",output="linear HDR10 premultiplied RGBA"),
        mc_scene_adaptation=dict(exposure_cb13_1_x=1,exposure_cb13_1_w=1,scene_color_cb8_7=[1,1,1],fog_color=[0,0,0],fog_transmittance=1,
            omitted_source_inputs=["t11/t13/t20/t21 scene fog resources","cb8[5/6] fog coefficients","cb12[12].zw screen UV","cb0[122] fog distance expression"],
            boundary="Source pixel shape/color/texture/alpha/HDR preserved; Destiny adaptive exposure and volumetric fog are not recreated."),
        host_binding="None: Generic1/2 and particle frame are explicit caller inputs; no guessed source host.",
        conversion_status="pixel_core_converted_original_mips_staged_not_mc_integrated")
    write(out/"material.json",manifest)
    staged=out/"assets/destiny2mod/native_skills/vfx/shield_throw_source_layer.json"
    write(staged,manifest)
    (out/"README.txt").write_text(
        "80C36015 pixel core conversion, original version " + freeze["source_version"] + "\n\n"
        "Reproduce: python -X utf8 -B tools/destiny_skill_assets/latest/export_shield_material_port.py --gpu\n"
        "Run the repository tool from the repository root; the archived tool copy is a source freeze.\n"
        "shield_material.glsl: uniform sampler2D NativeNoise0/1; uniform vec4 SourceCb10/11.\n"
        "Function: vec4 d2ShieldMaterial(vec3 v0); source UV=v0.xy and source VS alpha=v0.z.\n"
        "Sampler bias is installed by NativeMuzzleFlash.sourceTexture(texture,true); do not bias again in GLSL.\n"
        "material.json.textures is NativeMuzzleFlash.Texture-compatible; unknown provenance fields can be ignored.\n"
        "Every PNG mip in assets/ is a byte-identical original export, without recoloring or regeneration.\n"
        "Source HLSL radial shape, warp, noise, original purple constants, HDR10 and premultiplied output are retained.\n"
        "MC scene adapter: neutral exposure/color=1, volumetric fog contribution=0/transmittance=1.\n"
        "No particle host/frame/position/emission or native scene fog has been inferred by this material tool.\n"
        "GPU tests compare translated pixel arithmetic on a UV plane, not native D3D execution or MC appearance.\n"
        "Review PNGs use Reinhard for display; NPY contains unclamped linear HDR output.\n",
        encoding="utf-8")
    shutil.copy2(__file__,out/_project_path(Path(__file__)).name)
    if args.gpu:gpu_verify(out,compact,literal,textures)
    write(out/"export_receipt.json",dict(status="passed",original_mips=len([m for t in textures for m in t["mips"]]),
        manifest_sha256=sha(out/"material.json"),shader_sha256=sha(out/"shield_material.glsl"),gpu_check=args.gpu,
        production_java_changed=False,production_resources_installed=False,mc_validation=False,
        command=[sys.executable,str(_project_path(Path(__file__)).resolve()),"--out",str(out)]+(["--gpu"] if args.gpu else [])))
    print(json.dumps(dict(status="passed",out=str(out),textures=len(textures),mips=sum(len(t["mips"]) for t in textures),gpu=args.gpu)))


if __name__=="__main__":main()
