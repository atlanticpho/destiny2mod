"""Stage exact 245048 shield ribbon 80C3601F -> 80C3601C, without a host guess.

No production files are changed. Intrinsic textures are genuinely absent; the
source PS is procedural, with external scene depth/fog resources only. Optional
standalone GPU checks test translated arithmetic, not original D3D or Minecraft.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import hashlib
import json
import math
import re
import shutil
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / "art/abilities/d2_skills_245048_20261010/skill_effects_20261012")
MATERIAL = "80C3601C"
PINS = {
    "particle_run1/raw/80C3601F.bin": "6975c2f33229b6089be4f09b4b09ca147ff3f803aef8466efa1f305b4780e125",
    "program_run1/raw/80C36019.bin": "3fb148da1d79b6e3d897f22760a7fae0da6d6695a6739d4e8789e7ff62686759",
    "material_run1/materials/80C3601C_Vertex.hlsl": "25a7618ae4a01a3e26e70aeb9b48b31d1d0c282e532861d71c3ad95c1bf1cd50",
    "material_run1/materials/80C3601C_Vertex.bin": "1bf70a420b59cc6cf79ba1ccd79c61da150f1bf3eeac2cd687e83f62218aa698",
    "material_run1/materials/80C3601C_Pixel.hlsl": "0b1e554b273ba4077297d40dd933c8a69bd44cad39574f95099e17de7a7552ef",
    "material_run1/materials/80C3601C_Pixel.bin": "97c1bff0886473baa2595a4c64f5d18d351c076ff3567491215f5c5c405f9889",
}


def sha(path):
    return hashlib.sha256(_project_path(Path(path)).read_bytes()).hexdigest()


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + "\n", encoding="utf-8")


def compact_pixel():
    return '''// Exact 80C3601C / PS 80C31147 core. No intrinsic textures or samplers.
// Inputs are native VS varyings, not a newly chosen MC particle shape/color.
// Neutral MC scene adapter: exposure and color scale=1, volumetric fog=0.
// softIntersection=1 for documented hard MC depth; source soft depth below.
float d2ShieldRibbonSoftDepth(float sceneLinearDepth, float sourceClipW) {
    return clamp(2.0 * (sceneLinearDepth - sourceClipW), 0.0, 1.0);
}
vec4 d2ShieldRibbonMaterial(vec4 sourceV0, vec3 sourceColor,
                           float sourceFade, float sourceOpacity,
                           float softIntersection) {
    float side = sourceV0.y;
    float edge0 = clamp(abs(side) * -5.71428585 + 1.5, 0.0, 1.0);
    float edge1 = clamp(abs(side - 1.0) * -5.71428585 + 1.5, 0.0, 1.0);
    float middle = max(0.0, 1.0 - 2.0 * abs(side - 0.5));
    float across = middle * clamp(middle * 0.1 + edge0 + edge1, 0.0, 1.0);
    float longitudinal = exp2(10.0 * log2(clamp(0.5 * (sourceV0.x - 0.5), 0.0, 1.0)));
    float rawAlpha = clamp(sourceOpacity * across * longitudinal, 0.0, 1.0);
    // Source tests raw shape before multiplying source visibility.
    if (rawAlpha - 9.99999997e-7 < 0.0) discard;
    float alpha = clamp(sourceV0.z * rawAlpha, 0.0, 1.0);
    float remaining = 1.0 - exp2(2.20000005 * log2(max(0.00100000005, sourceFade)));
    float colorScale = max(0.0, remaining / max(9.99999975e-6, remaining));
    alpha *= softIntersection;
    return vec4(sourceColor * colorScale * 5.0 * alpha, alpha); // HDR5, premultiplied
}
'''


def literal_pixel(hlsl):
    body = "  r0.x = saturate(abs(v0.y)" + hlsl.split("  r0.x = saturate(abs(v0.y)", 1)[1]
    body = body.split("  r0.yzw = cb13[1].www", 1)[0]
    body = re.sub(r"float([234])\(", r"vec\1(", body)
    body = body.replace("saturate(", "sourceSaturate(")
    body = body.replace("w1.x", "w1")
    body = body.replace("cb0[100].x", "0.1")
    body = body.replace("max(0,", "max(0.0,").replace("1 + -r0.y", "1.0 + -r0.y")
    body = body.replace("10 * r0.y", "10.0 * r0.y")
    body = body.replace("cmp(r0.y < 0)", "(r0.y < 0.0 ? 1.0 : 0.0)")
    body = body.replace("r0.y != 0", "r0.y != 0.0")
    if "cb0[" in body or "cmp(" in body:
        raise ValueError("Untranslated source pixel instruction")
    return '''float sourceSaturate(float x){return clamp(x,0.0,1.0);}
vec4 d2ShieldRibbonMaterial(vec4 v0,vec3 sourceColor,float sourceFade,float w1,float softIntersection){
vec4 v3=vec4(sourceColor,v0.x),v4=vec4(0.0,0.0,0.0,sourceFade);
vec4 r0=vec4(0.0),r1=vec4(0.0),r2=vec4(0.0),r3=vec4(0.0),r4=vec4(0.0);
''' + body + '''r0.x *= softIntersection;
return vec4(r0.yzw * 5.0 * r0.xxx, r0.x);
}
'''


def geometry_shader():
    return '''// Exact 80C31145 geometry, in SOURCE world coordinates.
// Callers must apply the same axis/unit adapter to position, direction, and eye.
// Do not apply SourceFrame rotation a second time to p4 width direction.
struct D2ShieldRibbonVertex {
    vec4 clip; vec4 v0; vec3 radialView; vec3 toEye;
    vec3 color; float colorFade; float opacity; vec3 world;
};
int d2ShieldRibbonRow(int vertexId) { return vertexId / 2; }
int d2ShieldRibbonSide(int vertexId) { return vertexId - 2 * d2ShieldRibbonRow(vertexId); }
int d2ShieldRibbonCenterIndex(int row, int base) { return base + row * 5 + 1; }
int d2ShieldRibbonNeighborIndex(int row, int count, int base, int stride) {
    if (count <= 1) return -1; // source nextLocal=(0,0,0); no buffer fetch
    return base + (row == count - 1 ? row - 1 : row + 1) * stride + 1;
}
vec3 d2ShieldRibbonNextLocal(vec3 current, vec3 neighbor, int row, int count) {
    if (count <= 1) return vec3(0.0);
    return row == count - 1 ? 2.0 * current - neighbor : neighbor;
}
vec3 d2ShieldRibbonWidthDirection(vec2 yawPitch) {
    return vec3(cos(yawPitch.x) * cos(yawPitch.y),
                sin(yawPitch.x) * cos(yawPitch.y), sin(-yawPitch.y));
}
D2ShieldRibbonVertex d2ShieldRibbonVertex(int vertexId, int pointCount,
        vec4 p0, vec4 p1, vec4 p3, vec4 p4, vec3 neighborLocal,
        mat4 sourceFrame, vec3 sourceEye, mat4 sourceProjectionView,
        float particleVisibility) {
    int row=d2ShieldRibbonRow(vertexId), side=d2ShieldRibbonSide(vertexId);
    vec3 center=(sourceFrame * vec4(p1.xyz,1.0)).xyz;
    vec3 nextLocal=d2ShieldRibbonNextLocal(p1.xyz,neighborLocal,row,pointCount);
    vec3 nextWorld=(sourceFrame * vec4(nextLocal,1.0)).xyz;
    vec3 tangent=nextWorld-center;
    tangent=length(tangent)>9.99999975e-6 ? tangent : vec3(1.0,0.0,0.0);
    tangent=normalize(tangent);
    vec3 eyeVector=sourceEye-center;
    float distance=length(eyeVector);
    vec3 viewDirection=normalize(eyeVector);
    float start=cos(5.0*0.0174532942), end=cos(15.0*0.0174532942);
    float angleFade=clamp((abs(dot(viewDirection,tangent))-start)/(end-start),0.0,1.0);
    float rangeFade=clamp(min(distance*0.666666985-0.666666985,10000.0-distance),0.0,1.0);
    float alpha=rangeFade*angleFade*particleVisibility;
    if (p1.w>0.999000013) alpha=0.0;
    vec3 width=d2ShieldRibbonWidthDirection(p4.xy);
    vec3 world=center + (side==0 ? -0.449999988 : 0.449999988)*width;
    D2ShieldRibbonVertex o;
    o.world=world; o.clip=sourceProjectionView*vec4(world,1.0);
    o.v0=vec4(p0.w,float(side),alpha,o.clip.w);
    // This source varying is unused by PS; retain rather than invent a normal.
    o.radialView=normalize(eyeVector-dot(tangent,eyeVector)*tangent);
    o.toEye=sourceEye-world; o.color=p3.xyz; o.colorFade=p4.z; o.opacity=p4.w;
    return o;
}
'''


def numpy_pixel(uv, visibility, opacity, fade, color, soft):
    import numpy as np
    side = uv[..., 1]
    across0 = np.clip(abs(side) * np.float32(-5.71428585) + np.float32(1.5), 0, 1)
    across1 = np.clip(abs(side - 1) * np.float32(-5.71428585) + np.float32(1.5), 0, 1)
    middle = np.maximum(0, 1 - 2 * abs(side - .5))
    shape = middle * np.clip(middle * np.float32(.1) + across0 + across1, 0, 1)
    with np.errstate(divide="ignore", invalid="ignore"):
        longitudinal = np.exp2(np.float32(10) * np.log2(np.clip(.5 * (uv[..., 0] * 3 - .5), 0, 1)))
    raw = np.clip(np.float32(opacity) * shape * longitudinal, 0, 1)
    alpha = np.clip(np.float32(visibility) * raw, 0, 1) * np.float32(soft)
    remaining = np.float32(1) - np.exp2(np.float32(2.20000005) * np.log2(np.maximum(np.float32(.00100000005), np.float32(fade))))
    scale = np.maximum(0, remaining / np.maximum(np.float32(9.99999975e-6), remaining))
    rgba = np.concatenate([np.asarray(color, dtype="f4") * np.float32(scale) * 5 * alpha[..., None], alpha[..., None]], axis=-1)
    rgba[raw < np.float32(9.99999997e-7)] = 0
    return rgba


def cpu_vertex(vertex_id, count, p0, p1, p3, p4, neighbor, frame, eye, projection, visibility):
    import numpy as np
    row, side = divmod(vertex_id, 2)
    center = (frame @ np.r_[p1[:3], 1])[:3]
    local = np.zeros(3) if count <= 1 else 2 * p1[:3] - neighbor if row == count - 1 else neighbor
    delta = (frame @ np.r_[local, 1])[:3] - center
    tangent = delta if np.linalg.norm(delta) > 9.99999975e-6 else np.array([1., 0., 0.])
    tangent = tangent / np.linalg.norm(tangent)
    to_eye = eye - center
    distance = np.linalg.norm(to_eye)
    angular = np.clip((abs(np.dot(to_eye / distance, tangent)) - math.cos(5 * .0174532942)) /
                      (math.cos(15 * .0174532942) - math.cos(5 * .0174532942)), 0, 1)
    range_fade = np.clip(min(distance * .666666985 - .666666985, 10000 - distance), 0, 1)
    alpha = 0 if p1[3] > .999000013 else range_fade * angular * visibility
    width = np.array([math.cos(p4[0]) * math.cos(p4[1]), math.sin(p4[0]) * math.cos(p4[1]), math.sin(-p4[1])])
    world = center + (-.449999988 if side == 0 else .449999988) * width
    clip = projection @ np.r_[world, 1]
    return np.r_[world, 1, p0[3], side, alpha, clip[3], p3[:3], p4[3], eye - world, p4[2]].astype("f4")


def gpu_verify(out, compact, literal, geometry):
    import numpy as np
    sys.path.insert(0, str(_project_path(ROOT / "build/native-screen-python")))
    import moderngl
    ctx = moderngl.create_standalone_context(require=330)
    vertex = "#version 330\nin vec2 position;out vec2 uv;void main(){uv=position*.5+.5;gl_Position=vec4(position,0,1);}\n"
    tail = '''
in vec2 uv; uniform float Visibility,Opacity,Fade,Soft; uniform vec3 FixtureColor;
out vec4 Color;void main(){Color=d2ShieldRibbonMaterial(vec4(uv.x*3.0,uv.y,Visibility,1.0),FixtureColor,Fade,Opacity,Soft);}
'''
    programs = [ctx.program(vertex_shader=vertex, fragment_shader="#version 330\n" + shader + tail) for shader in (compact, literal)]
    vb = ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1], dtype="f4").tobytes())
    vaos = [ctx.simple_vertex_array(p, vb, "position") for p in programs]
    size = 192
    tex = ctx.texture((size,size),4,dtype="f4"); framebuffer = ctx.framebuffer([tex]);framebuffer.use()
    yy,xx = np.mgrid[:size,:size]
    uv = np.stack([(xx+.5)/size, (yy+.5)/size], axis=-1).astype("f4")
    # Identity white is a numerical fixture input only. It is NOT a runtime color.
    fixture_color = [1., 1., 1.]
    checks = []
    for visibility, opacity, fade, soft in [(0,1,0,1),(1,0,0,1),(1,1,0,1),(.2,.3,.5,1),(1,1,.99,1),(1,1,1,1),(1,1,1.1,1),(1,1,0,.2),(1,1,0,0)]:
        results = []
        for p,vao in zip(programs,vaos):
            for name,value in [("Visibility",visibility),("Opacity",opacity),("Fade",fade),("Soft",soft)]:p[name].value=value
            p["FixtureColor"].value=fixture_color
            framebuffer.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
            results.append(np.frombuffer(tex.read(),dtype="f4").reshape(size,size,4).copy())
        oracle = numpy_pixel(uv,visibility,opacity,fade,fixture_color,soft)
        np.testing.assert_allclose(results[0],results[1],rtol=4e-6,atol=4e-6)
        np.testing.assert_allclose(results[0],oracle,rtol=2e-5,atol=2e-5)
        checks.append(dict(visibility=visibility,opacity=opacity,color_fade=fade,soft=soft,
                           max_register_error=float(abs(results[0]-results[1]).max()),
                           max_numpy_error=float(abs(results[0]-oracle).max()),max_rgb=float(results[0][...,:3].max())))
    # Run the exported VS geometry function on GPU and compare to an independent
    # double-precision CPU oracle. Render to MRT for reliable headless readback.
    gfrag = "#version 330\n" + geometry + '''
uniform int VertexId,Count;uniform vec4 P0,P1,P3,P4;uniform vec3 Neighbor,Eye;
uniform mat4 Frame,Projection;uniform float Visibility;
layout(location=0) out vec4 G0;layout(location=1) out vec4 G1;
layout(location=2) out vec4 G2;layout(location=3) out vec4 G3;
void main(){D2ShieldRibbonVertex o=d2ShieldRibbonVertex(VertexId,Count,P0,P1,P3,P4,Neighbor,Frame,Eye,Projection,Visibility);
 G0=vec4(o.world,1.0);G1=o.v0;G2=vec4(o.color,o.opacity);G3=vec4(o.toEye,o.colorFade);}
'''
    p = ctx.program(vertex_shader=vertex, fragment_shader=gfrag)
    vao = ctx.simple_vertex_array(p,vb,"position")
    targets=[ctx.texture((1,1),4,dtype="f4") for _ in range(4)]
    framebuffer=ctx.framebuffer(targets);framebuffer.use();ctx.viewport=(0,0,1,1)
    identity=np.eye(4,dtype="f4")
    # Nontrivial translated/rotated frame proves source width is NOT frame-rotated.
    rotated=np.array([[0,-1,0,3],[1,0,0,-2],[0,0,1,4],[0,0,0,1]],dtype="f4")
    p0=np.array([0,0,0,2.5],dtype="f4");p3=np.array([1,1,1,0],dtype="f4")
    gchecks=[]
    cases=[(0,3,[1,2,3,0],[.3,.2,0,1],[2,3,4],[8,6,9],identity),
           (1,3,[1,2,3,0],[.3,.2,0,1],[2,3,4],[8,6,9],identity),
           (4,3,[1,2,3,0],[.7,-.2,0,.3],[0,1,2],[8,6,9],rotated),
           (5,3,[1,2,3,0],[.7,-.2,0,.3],[0,1,2],[8,6,9],rotated),
           (0,1,[0,0,0,0],[0,0,0,1],[0,0,0],[0,8,0],identity),
           (0,2,[0,0,0,1],[0,0,0,1],[1,0,0],[0,8,0],identity),
           (0,2,[0,0,0,0],[0,0,0,1],[1,0,0],[0,.5,0],identity),
           (0,2,[0,0,0,0],[0,0,0,1],[1,0,0],[8,0,0],identity)]
    for vi,count,p1,p4,neighbor,eye,frame in cases:
        p1,p4,neighbor,eye=[np.asarray(v,dtype="f4") for v in (p1,p4,neighbor,eye)]
        p["VertexId"].value=vi;p["Count"].value=count;p["Visibility"].value=.75
        for name,value in [("P0",p0),("P1",p1),("P3",p3),("P4",p4),("Neighbor",neighbor),("Eye",eye)]:p[name].value=tuple(float(v) for v in value)
        p["Frame"].write(frame.T.tobytes());p["Projection"].write(identity.T.tobytes())
        vao.render(mode=moderngl.TRIANGLE_STRIP)
        actual=np.concatenate([np.frombuffer(t.read(),dtype="f4") for t in targets])
        expected=cpu_vertex(vi,count,p0,p1,p3,p4,neighbor,frame,eye,identity,.75)
        np.testing.assert_allclose(actual,expected,rtol=3e-6,atol=3e-6)
        gchecks.append(dict(vertex_id=vi,point_count=count,max_cpu_error=float(abs(actual-expected).max()),world=actual[:3].tolist(),v0=actual[4:8].tolist()))
    write(out/"gpu_validation_receipt.json",dict(status="passed",renderer=ctx.info["GL_RENDERER"],pixel_checks=checks,geometry_checks=gchecks,
        fixture_boundary="White numerical source-color fixture is not a runtime material value. Geometry vectors are test inputs only.",
        scope="Exported GLSL vs HLSL PS register translation and independent NumPy PS/CPU VS. No original D3D execution, no native ribbon host proof, no Minecraft test."))


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out",type=Path,default=EV/"native_vfx_port_20261012/shield_second_material_run1")
    parser.add_argument("--gpu",action="store_true")
    args=parser.parse_args();out=args.out.resolve();out.mkdir(parents=True,exist_ok=True)
    pins={}
    for relative,expected in PINS.items():
        path=EV/relative
        if sha(path)!=expected:raise ValueError("Pinned source changed: "+str(path))
        staged=out/"source"/path.name;staged.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,staged)
        pins[path.name]=dict(path=str(path),sha256=expected,bytes=path.stat().st_size,staged=str(staged.relative_to(out)).replace("\\","/"))
    particle=(EV/"particle_run1/raw/80C3601F.bin").read_bytes()
    assert struct.unpack_from("<I",particle,0)[0]==0x80C36019
    assert struct.unpack_from("<I",particle,0x18)[0]==0x80C3601C
    source=EV/"material_run1/materials"
    material=next(m for m in json.loads((source/"materials.json").read_text("utf-8-sig")) if m["material"]==MATERIAL)
    vs,ps=material["stages"]["Vertex"],material["stages"]["Pixel"]
    assert vs["shader"]=="80C31145" and ps["shader"]=="80C31147"
    assert not vs["textures"] and not ps["textures"],"Unexpected intrinsic texture; do not omit source mips"
    assert vs["cbuffer"][110][0]==5 and vs["cbuffer"][111][0]==10 and abs(ps["cbuffer"][100][0]-.1)<1e-8
    expected_tfx=[77,27,0,87,66,74,27,76,82,37,74,27,75,82,38,74,27,74,82,117,74,27,77,82,120]
    assert vs["bytecode"]==expected_tfx
    sys.path.insert(0,str(_project_path(ROOT/"tools/weapon_pipeline")));from reticle_material import decode
    pixel_tfx=decode(dict(ps,tfx_bytecode=ps["bytecode"]))
    if pixel_tfx["status"]!="decoded":raise ValueError(pixel_tfx)
    hlsl=(source/"80C3601C_Pixel.hlsl").read_text()
    compact,literal,geometry=compact_pixel(),literal_pixel(hlsl),geometry_shader()
    for name,text in [("shield_ribbon_material.glsl",compact),("shield_ribbon_register_translation.glsl",literal),("shield_ribbon_geometry.glsl",geometry)]:
        (out/name).write_text(text,encoding="utf-8")
    write(out/"source/material_80C3601C.json",material)
    freeze=EV/"material_run1/source_freeze_materials.json"
    version=json.loads(freeze.read_text("utf-8-sig"))["source_version"]
    abi=dict(buffer="t2 Buffer<float4>",float4_per_point=5,
        address=dict(current="base + 5*row",center="base + 5*row + 1",neighbor="base + stride*(row+1) + 1; last row uses row-1 then 2*current-neighbor",source_base_cb="VS cb0[37].x",source_stride_cb="VS cb0[38].x",source_count_cb="VS cb0[117].x",source_visibility_cb="VS cb0[120].x"),
        fields=[dict(index=0,lanes="w",role="longitudinal alpha gate; copied to v0.x and v3.w",binding="external ribbon host input; 80C36019 does not define this field"),
                dict(index=1,lanes="xyz,w",role="local center, normalized age/deactivation scalar",binding="p1.w>0.999000013 suppresses VS alpha; source program owner resolves age"),
                dict(index=2,lanes="xyzw",role="not read by this VS/PS",binding="preserve raw field when available"),
                dict(index=3,lanes="xyz",role="linear source RGB, PS color",binding="source program descriptor 7 -> constants 12/13 color lerp, exported by program tool"),
                dict(index=4,lanes="xy,z,w",role="width yaw/pitch radians in SOURCE world axes, color fade, opacity",binding="xy external ribbon host; z/w source program output")],
        vertex_order="vertexId 2*row = negative side, 2*row+1 = positive side; source side UV is 0 or 1",
        topology="two vertices per point; consecutive rows form an open strip; MC may submit quads [2i,2i+1,2i+3,2i+2]",
        half_width=0.449999988,width_scale_source="fixed VS literal; not SourceFrame-scaled",
        width_direction="(cos(yaw)*cos(pitch),sin(yaw)*cos(pitch),sin(-pitch))",
        tangent="next world center-current; <=1e-5 fallback source (1,0,0); last extrapolates; pointCount<=1 uses source local origin as next",
        maximum_point_count=None,closed_loop=False,closed_loop_boundary="No wrap or closure in this VS. Original host capacity/draw range remains external.",
        source_unit="shader world units; physical unit not independently identified here",
        coordinate_boundary="p1 local xyz is transformed by source cb1 columns; width angles expand directly in source world axes. Map center/width/eye together. No global 180-degree workaround.")
    write(out/"ribbon_geometry_profile.json",abi)
    manifest=dict(schema=1,particle="80C3601F",program="80C36019",material=MATERIAL,vertex_shader=vs["shader"],pixel_shader=ps["shader"],source_version=version,
        chain_evidence=dict(particle_to_program=dict(file="source/80C3601F.bin",offset=0,encoding="little-endian u32",value="80C36019"),
            particle_to_material=dict(file="source/80C3601F.bin",offset=24,encoding="little-endian u32",value="80C3601C"),
            material_to_shaders=dict(file="source/material_80C3601C.json",vertex_field="stages.Vertex.shader",pixel_field="stages.Pixel.shader")),
        source_files=pins,source_material_index=dict(path=str(source/"materials.json"),sha256=sha(source/"materials.json")),
        extraction_freeze=dict(path=str(freeze),sha256=sha(freeze)),
        source_material_row=dict(file="source/material_80C3601C.json",sha256=sha(out/"source/material_80C3601C.json")),
        textures=[],native_mip_count=0,texture_boundary="No intrinsic VS/PS texture bindings in source material. t10 is external scene depth; t11/t13/t20/t21 are scene fog. No replacement noise or texture is generated.",
        source_pixel_tfx=pixel_tfx,source_vertex_tfx=dict(raw_bytecode=vs["bytecode"],binding=dict(source_extern=27,index=0,encoded_target=66,shader_resource="t2"),
            scalar_outputs={"37":76,"38":75,"117":74,"120":77},boundary="Exact narrow mapping from pinned source bytecode and HLSL; resource opcode 87 preserved, original host buffers not recreated."),
        render_states=material["render_states"],blend=dict(rgb=["ONE","ONE_MINUS_SRC_ALPHA"],alpha=["ONE","ONE_MINUS_SRC_ALPHA"],operation="ADD",premultiplied=True),
        constants=dict(vertex_110=vs["cbuffer"][110],vertex_111=vs["cbuffer"][111],pixel_100=ps["cbuffer"][100],source_hdr_multiplier=5),
        geometry=dict(file="shield_ribbon_geometry.glsl",sha256=sha(out/"shield_ribbon_geometry.glsl"),profile="ribbon_geometry_profile.json",profile_sha256=sha(out/"ribbon_geometry_profile.json")),
        shader=dict(file="shield_ribbon_material.glsl",sha256=sha(out/"shield_ribbon_material.glsl"),uniforms=[],samplers=[],function="vec4 d2ShieldRibbonMaterial(vec4 sourceV0, vec3 sourceColor, float sourceFade, float sourceOpacity, float softIntersection)",
            varying_contract=dict(sourceV0="x=p0.w,y=side[0..1],z=VS alpha,w=source clip.w",sourceColor="p3.xyz source linear RGB",sourceFade="p4.z",sourceOpacity="p4.w"),output="linear HDR5 premultiplied RGBA"),
        mc_scene_adaptation=dict(exposure_cb13_1_x=1,exposure_cb13_1_w=1,scene_color_cb8_7=[1,1,1],fog_color=[0,0,0],fog_transmittance=1,
            recommended_depth="MC hard depth test enabled with softIntersection=1. Source soft intersection may be enabled only with consistent linear scene depth and sourceClipW.",
            soft_depth_formula="saturate(2*(1/(nativeDepth*cb2[0].y+cb2[0].x)-sourceClipW))",
            omitted_source_inputs=["t10 native scene depth and cb2 linearization when hard depth is used","t11/t13/t20/t21 scene fog","cb8[5/6] fog","cb0[118] fog distance TFX","cb12 native projection/view adaptors"],
            boundary="Core source geometry/shape/color/alpha/HDR preserved. Native fog/exposure/soft intersection not claimed by hard-depth adapter."),
        host_binding="External p0.w/p4.xy/count/stride/base/visibility remain explicit caller inputs. Original emitter/history host is not identified by this material export.",
        conversion_status="source_pixel_and_ribbon_geometry_converted_not_mc_integrated")
    write(out/"material.json",manifest)
    write(out/"assets/destiny2mod/native_skills/vfx/shield_throw_source_ribbon.json",manifest)
    (out/"README.txt").write_text("\n".join([
        "80C3601F -> 80C36019 -> 80C3601C / VS80C31145 PS80C31147", "Source version: "+version,
        "Reproduce from repository root: python -X utf8 -B tools/destiny_skill_assets/latest/export_shield_second_material_port.py --gpu",
        "This new directory is staging only; production Java/resources and previous evidence are untouched.",
        "material.json textures=[] is intentional: source intrinsic texture lists are empty. No native mips exist to export for this material.",
        "ribbon_geometry_profile.json documents every consumed float4 lane, center/neighbor indices and source strip order.",
        "shader core requires no uniforms/samplers: pass sourceV0/color/fade/opacity and declared depth adapter.",
        "MC hard depth + neutral fog/exposure is permitted adaptation. It is not original scene-depth/fog reconstruction.",
        "Source p0.w longitudinal gate and p4.xy width yaw/pitch are external host values. The material tool does not invent these inputs.",
        "No shader closure/max count is present. Native host storage/lifecycle, emitter factor and source input axes/units remain separate evidence.",
        "MC history points and their direction/distance mapping must be reported as MC adaptation, not original host behavior.",
        "GPU verification uses white numerical color and synthetic point vectors ONLY as arithmetic fixtures. No fixture color is in the runtime profile.",
        "Standalone GLSL/NumPy/CPU verification is not original D3D execution, complete original VFX restoration or Minecraft acceptance.", ""
    ]),encoding="utf-8")
    shutil.copy2(__file__,out/_project_path(Path(__file__)).name)
    if args.gpu:gpu_verify(out,compact,literal,geometry)
    write(out/"export_receipt.json",dict(status="passed",source_version=version,manifest_sha256=sha(out/"material.json"),geometry_sha256=sha(out/"shield_ribbon_geometry.glsl"),
        exporter_sha256=sha(_project_path(Path(__file__))),archived_exporter_sha256=sha(out/_project_path(Path(__file__)).name),
        pixel_shader_sha256=sha(out/"shield_ribbon_material.glsl"),intrinsic_textures=0,original_mips=0,gpu_check=args.gpu,
        production_java_changed=False,production_resources_installed=False,mc_validation=False,
        command=[sys.executable,str(_project_path(Path(__file__)).resolve()),"--out",str(out)]+(["--gpu"] if args.gpu else [])))
    print(json.dumps(dict(status="passed",out=str(out),textures=0,mips=0,gpu=args.gpu)))


if __name__=="__main__":main()
