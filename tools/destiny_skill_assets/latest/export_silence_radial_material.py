"""Convert current Silence/Squall radial material; stage only, never synthesize a texture.

The original shader is procedural. Retain that shader's equations rather than
substituting a sprite. External scene fog/exposure/depth remain caller adapters.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import hashlib
import json
import shutil
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
FX = _project_path(ROOT / "art/abilities/d2_skills_245048_20261010/skill_effects_20261012")
PINS = {
    "particle_run1/raw/80C31EB2.bin": "b3e0c804032b1c98c5280506ec2c8706caa8e025771b031fcb5dca83259c214d",
    "program_run1/raw/80C31EAC.bin": "2f047481747a31ca25d76c69a8d769dd0f09d18f4ff0db7c7881154b50847eb4",
    "material_run1/materials/80C31EB1_Vertex.bin": "dfd6dbb228b9961dac44e4825c39c0fae6dbfa3017fd783851d3c0c1e66075c6",
    "material_run1/materials/80C31EB1_Vertex.hlsl": "9ad2b288a9a8c4122a73011614e1ce27116be53e1acd6cb7f3a1600a0d4af125",
    "material_run1/materials/80C31EB1_Pixel.bin": "b33cd9a8e303a30110d8ab4e5a5559a27f0229c0102b3c2722b33526e6622e4a",
    "material_run1/materials/80C31EB1_Pixel.hlsl": "669c2caa36d49ddf1b4d6ae14c181c832eb32d139520c3c245331172e9cab065",
}


def sha(path):
    return hashlib.sha256(_project_path(Path(path)).read_bytes()).hexdigest()


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + "\n", encoding="utf-8")


PIXEL = '''// Original 80C31EB1 core, from pinned PS DXBC. No intrinsic textures.
// SceneColorScale/Exposure/Emissive and soft depth are explicit scene inputs.
vec4 d2SilenceRadial(vec2 uv, float visibility, float opacity,
                      float sourceClipW, float sceneLinearDepth,
                      vec3 sceneColorScale, float exposure, float emissive) {
    float radial = max(0.0, 1.0-length(uv*2.0-1.0));
    float rawAlpha = clamp(opacity*radial,0.0,1.0);
    if(rawAlpha < 9.99999997e-7) discard;
    float alpha = clamp(visibility*rawAlpha,0.0,1.0);
    float signal = max(0.0,(radial-2.51188652e-7)*1.00000024);
    vec3 rgb = signal*exposure*emissive*sceneColorScale*vec3(0.131999999,0.243864,1.0);
    float surface = sourceClipW+0.5*(1.0-radial);
    float span = 0.5*(2.0-radial);
    alpha *= clamp((sceneLinearDepth-surface)/span,0.0,1.0);
    return vec4(rgb*alpha,alpha);
}
'''

GEOMETRY = '''// Original camera-facing half-meter quad. All vectors share one world basis.
struct D2SilenceRadialVertex { vec3 world; vec2 uv; float visibility; float opacity; };
D2SilenceRadialVertex d2SilenceRadialVertex(int sourceVertexId, vec4 v0, vec4 v1,
        vec4 v2, mat4 sourceFrame, vec3 cameraRight, vec3 cameraUp, vec3 eye,
        float genericVisibility, float particleVisibility) {
    vec2 corners[4]=vec2[4](vec2(-1,1),vec2(-1,-1),vec2(1,1),vec2(1,-1));
    vec2 uvs[4]=vec2[4](vec2(0,0),vec2(0,1),vec2(1,0),vec2(1,1));
    vec2 c=corners[sourceVertexId]; float s=sin(v1.w), co=cos(v1.w);
    c=vec2(co*c.x-s*c.y,co*c.y+s*c.x);
    vec3 center=(sourceFrame*vec4(v1.xyz,1.0)).xyz;
    float distance=length(eye-center);
    float visibility=clamp(min(distance*0.5-0.5,10000.0-distance),0.0,1.0)
        *genericVisibility*particleVisibility;
    if(v0.w>0.999000013)visibility=0.0;
    D2SilenceRadialVertex o;
    o.world=center+0.5*(cameraRight*c.x+cameraUp*c.y);
    o.uv=uvs[sourceVertexId];o.visibility=visibility;o.opacity=v2.y;return o;
}
'''


def literal_pixel(hlsl):
    # Keep the original register order through the native core. Scene resources
    # are separate adapters; their full untouched code is archived alongside.
    body = "  r0.xy = v0.xy" + hlsl.split("  r0.xy = v0.xy", 1)[1]
    body = body.split("  r0.z = dot(-v2.xyz", 1)[0]
    body = body.replace("float2(", "vec2(").replace("saturate(", "sourceSaturate(")
    body = body.replace("w1.x", "opacity").replace("v0.xy", "uv").replace("v0.z", "visibility")
    body = body.replace("cmp(r0.z < 0)", "(r0.z < 0.0 ? 1.0 : 0.0)").replace("r0.z != 0", "r0.z != 0.0")
    body = body.replace("max(0,", "max(0.0,").replace("1 + -r0.x", "1.0 + -r0.x")
    body = body.replace("r1.y = 1;", "r1.y = 1.0;")
    body = body.replace("cb13[1].w", "emissive").replace("cb13[1].xw", "vec2(exposure,emissive)")
    body = body.replace("cb13[1].x", "exposure").replace("cb8[7]", "sceneColorScale")
    return '''float sourceSaturate(float x){return clamp(x,0.0,1.0);}
vec4 d2SilenceRadial(vec2 uv,float visibility,float opacity,float sourceClipW,
    float sceneLinearDepth,vec3 sceneColorScale,float exposure,float emissive){
vec4 r0=vec4(0.0),r1=vec4(0.0),r2=vec4(0.0);
''' + body + '''r2.xy=r1.xy;
vec3 rgb=r2.xyz*vec3(0.131999999,0.243864,1.0);
float surface=sourceClipW+0.5*r0.w;
float soft=clamp((sceneLinearDepth-surface)/(0.5*r0.x),0.0,1.0);
float alpha=r0.y*soft;
return vec4(rgb*alpha,alpha);}
'''


def gpu_check(out, literal):
    import numpy as np
    sys.path.insert(0, str(_project_path(ROOT / "build/native-screen-python")))
    import moderngl
    ctx = moderngl.create_standalone_context(require=330)
    vertex = "#version 330\nin vec2 Position;out vec2 uv;void main(){uv=Position*.5+.5;gl_Position=vec4(Position,0,1);}\n"
    tail = '''in vec2 uv;uniform float Visibility,Opacity,Depth,Exposure,Emissive;
uniform vec3 ColorScale;out vec4 Color;void main(){
Color=d2SilenceRadial(uv,Visibility,Opacity,4.0,Depth,ColorScale,Exposure,Emissive);}
'''
    programs = [ctx.program(vertex_shader=vertex, fragment_shader="#version 330\n"+s+tail) for s in (PIXEL, literal)]
    vb = ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1], dtype="f4").tobytes())
    vaos = [ctx.simple_vertex_array(p, vb, "Position") for p in programs]
    size=128;tex=ctx.texture((size,size),4,dtype="f4");fb=ctx.framebuffer([tex]);fb.use()
    yy,xx=np.mgrid[:size,:size];uv=np.stack([(xx+.5)/size,(yy+.5)/size],axis=-1).astype("f4")
    checks=[]
    for visibility,opacity,depth,exposure,emissive in [(1,1,10,1,1),(.4,.5,4.4,.7,2),(1,1,3.5,1,1),(1,0,10,1,1),(0,1,10,1,1),(1,.5,4.75,2,.3)]:
        scale=np.array([.8,1,.6],dtype="f4");results=[]
        for p,v in zip(programs,vaos):
            for k,val in [("Visibility",visibility),("Opacity",opacity),("Depth",depth),("Exposure",exposure),("Emissive",emissive)]:p[k].value=val
            p["ColorScale"].value=tuple(float(x) for x in scale);fb.clear();v.render(mode=moderngl.TRIANGLE_STRIP)
            results.append(np.frombuffer(tex.read(),dtype="f4").reshape(size,size,4).copy())
        radial=np.maximum(0,1-np.linalg.norm(uv*2-1,axis=-1));raw=np.clip(opacity*radial,0,1)
        alpha=np.clip(visibility*raw,0,1)*np.clip((depth-(4+.5*(1-radial)))/(.5*(2-radial)),0,1)
        rgb=np.maximum(0,(radial-np.float32(2.51188652e-7))*np.float32(1.00000024))[...,None]*exposure*emissive*scale*np.array([.131999999,.243864,1],dtype="f4")
        expected=np.concatenate([rgb*alpha[...,None],alpha[...,None]],axis=-1);expected[raw<1e-6]=0
        np.testing.assert_allclose(results[0],results[1],rtol=4e-6,atol=4e-6)
        np.testing.assert_allclose(results[0],expected,rtol=4e-6,atol=4e-6)
        checks.append(dict(visibility=visibility,opacity=opacity,depth=depth,exposure=exposure,emissive=emissive,
                           register_error=float(abs(results[0]-results[1]).max()),numpy_error=float(abs(results[0]-expected).max())))
    write(out/"gpu_validation_receipt.json",dict(status="passed",renderer=ctx.info["GL_RENDERER"],checks=checks,
        scope="New converted PS arithmetic against literal source register order and independent NumPy. Not MC/native live comparison."))


def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument("--out",type=Path,required=True);parser.add_argument("--gpu",action="store_true")
    args=parser.parse_args();out=args.out.resolve();out.mkdir(parents=True,exist_ok=True);pins={}
    for relative,expected in PINS.items():
        path=FX/relative
        if sha(path)!=expected:raise ValueError("Pinned current source changed: "+str(path))
        dest=out/"source"/path.name;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,dest)
        pins[path.name]=dict(path=str(path),sha256=expected,bytes=path.stat().st_size,staged=str(dest.relative_to(out)))
    particle=(FX/"particle_run1/raw/80C31EB2.bin").read_bytes()
    assert struct.unpack_from("<I",particle,0)[0]==0x80C31EAC and struct.unpack_from("<I",particle,24)[0]==0x80C31EB1
    assert all(struct.unpack_from("<I",particle,offset)[0]==0xffffffff for offset in (8,12,20))
    materials=FX/"material_run1/materials/materials.json"
    material=next(m for m in json.loads(materials.read_text("utf-8-sig")) if m["material"]=="80C31EB1")
    assert not material["stages"]["Vertex"]["textures"] and not material["stages"]["Pixel"]["textures"]
    write(out/"source/material_metadata.json",material)
    literal=literal_pixel((FX/"material_run1/materials/80C31EB1_Pixel.hlsl").read_text())
    for name,code in [("silence_radial_material.glsl",PIXEL),("silence_radial_register_translation.glsl",literal),("silence_radial_geometry.glsl",GEOMETRY)]:
        (out/name).write_text(code,encoding="utf-8")
    write(out/"material.json",dict(schema=1,source_version="245048.26.10.05.2202.v500_live.main",inventory_hash=2625980631,
        particle="80C31EB2",program="80C31EAC",material="80C31EB1",source_files=pins,textures=[],original_mips=0,
        program_sha256=PINS["program_run1/raw/80C31EAC.bin"],vertex_sha256=PINS["material_run1/materials/80C31EB1_Vertex.bin"],pixel_sha256=PINS["material_run1/materials/80C31EB1_Pixel.bin"],
        abi=dict(age="v0.w",center="v1.xyz",roll_radians="v1.w",opacity="v2.y",half_size=.5,source_quad_order=[0,1,3,2]),
        scene_adapter=dict(depth="MC linear scene depth",color_scale=[1,1,1],exposure=1,emissive=1,fog="MC renderer integration pending"),
        boundary="Typed same-skill config ownership. Original first/second sickle role, native activation, emitter count/frame/birth remain unbound. No authored texture or color substitute.",
        converted=True,mc_integrated=False,mc_verified=False))
    shutil.copy2(__file__,out/_project_path(Path(__file__)).name)
    if args.gpu:gpu_check(out,literal)
    write(out/"export_receipt.json",dict(status="passed",out=str(out),tool_sha256=sha(__file__),material_sha256=sha(out/"material.json"),gpu=args.gpu,production_changed=False))
    print(json.dumps(dict(status="passed",out=str(out),intrinsic_textures=0,gpu=args.gpu)))


if __name__=="__main__":main()
