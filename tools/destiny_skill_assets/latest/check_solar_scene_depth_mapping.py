"""Finite arithmetic correspondence only; no GL context, shaders or MC launch."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib
import json
import math
import shutil
import struct

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
OUT=EV/'solar_scene_depth_adapter_run1'
JAVA=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSkillSceneDepth.java')


def f32(v):return struct.unpack('<f',struct.pack('<f',v))[0]
def ref(p):
    b=p.read_bytes()
    return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())


def main():
    if OUT.exists():raise FileExistsError('Fresh evidence required')
    OUT.mkdir(parents=True)
    cases=[]
    # Representative perspective coefficients, not runtime near/far providers.
    for near,far,c,lo,hi in [(.05,64,-1,0,1),(.05,512,-1,0,1),(.1,1024,-1,0,1),
            (.125,96,-1,.2,.8),(.05,256,-1,1,0),(.05,128,-2,0,1)]:
        a=f32(-(far+near)/(far-near)*(-c));b=f32(-2*far*near/(far-near)*(-c))
        scale=(hi-lo)*.5;offset=(hi+lo)*.5
        x=-(offset+scale*a/c)/(scale*b);y=1/(scale*b)
        xf,yf=f32(x),f32(y)
        for distance in [near,near*2,1,4,16,far*.5,far]:
            clipw=-c*distance;clipz=-a*distance+b
            window=offset+scale*(clipz/clipw)
            result=1/(window*y+x)
            relative=abs(result-clipw)/clipw
            if relative>2e-10:raise AssertionError('Projection reciprocal mapping differs')
            # Diagnostic of the float arithmetic native uniforms will use.
            actual_depth=f32(window);denominator=f32(f32(actual_depth*yf)+xf)
            float_result=1/denominator if denominator else None
            cases.append(dict(fixture_near=near,fixture_far=far,A=a,B=b,C=c,
                gl_depth_range=[lo,hi],clip_w=clipw,window_depth=window,
                source_cb2=[xf,yf,0,0],reconstructed_clip_w=result,relative_error=relative,
                float_reconstruction=float_result,
                float_relative_error=abs(float_result-clipw)/clipw if float_result else None))
    pixels=[]
    for width,height in [(1,1),(854,480),(1920,1080),(3840,2160)]:
        for xx,yy in [(0,0),(width//2,height//2),(width-1,height-1)]:
            frag=(xx+.5,yy+.5)
            native=[int(f32(f32(f32(1/d)*p)*d)) for p,d in zip(frag,[width,height])]
            if native!=[xx,yy]:raise AssertionError('Fragment/depth texel correspondence differs')
            pixels.append(dict(dimensions=[width,height],gl_frag_coord=frag,source_texel=native,
                cb12_row12=[width,height,f32(1/width),f32(1/height)],y_flip=False))
    sources=[]
    for p in sorted((EV/'solar_mc_scene_adapters_run4/materials').glob('*/native_solar_*.fsh')):
        text=p.read_text(encoding='utf8')
        if 'texelFetch(P_t10_load' not in text:continue
        if 'P_cb2[0].y + P_cb2[0].x' not in text:raise AssertionError('Different source inverse-depth formula')
        if 'P_cb12[12].xy' not in text or 'P_cb12[12].zw' not in text:raise AssertionError('Different source pixel mapping')
        sources.append(ref(p))
    shutil.copyfile(JAVA,OUT/JAVA.name);shutil.copyfile(__file__,OUT/_project_path(Path(__file__)).name)
    (OUT/'README.txt').write_text(
        'NativeSkillSceneDepth API: capture(Matrix4f):int, sourceDepthConstants():float[4], pixelSizeRow():float[4], width():int,height():int.\n'
        'Existing capture():int and close() remain compatible with Silence inverse-projection consumers.\n'
        'Call once before source draws with the same actual world projection. Put sourceDepthConstants into P_cb2 row0 and pixelSizeRow into P_cb12 row12. Bind the returned copied texture to P_t10_load.\n'
        'GL projection has clipZ=A*eyeZ+B, clipW=C*eyeZ. If GLdepthRange=(lo,hi), scale=(hi-lo)/2,offset=(hi+lo)/2, then cb2.x=-(offset+scale*A/C)/(scale*B),cb2.y=1/(scale*B). This reconstructs clip.w, matching source VS varying. No near/far guess.\n'
        'Ordinary MC C=-1 gives the conventional1/near,1/far-1/near, but the implementation derives actual matrix coefficients and GLdepthRange.\n'
        'Source cb12 row12 is [attachmentWidth,attachmentHeight,1/width,1/height]. Both gl_FragCoord and same-direction depth blit use lower-left GL origin. No Y flip or substitute constant-depth texture.\n'
        'Depth-only FBO/texture preserves the queried actual source internal format, including packed depth/stencil and same-size late format changes. The texture ID is reused on resize; no delete can silently unbind it from other sampler units during capture.\n'
        'Capture saves/restores read/draw FBO, actual active texture unit and2D binding, sampler object, PBO unpack binding and scissor enable. It does not mutate viewport, depth test/mask, clear color/depth, blend or any source texture parameters. Source/copied texture IDs cannot alias.\n'
        'No finite/non-oblique perspective, no depth attachment, unsupported clip-origin/depth mode or format mismatch throws; no fabricated depth fallback. Caller must drop the layer rather than draw it with wrong inputs.\n'
        'close is lifecycle resource destruction; call it on logout/world disposal/resource reload after source draws. Native emission scheduling, original scene providers and native visual fidelity are not recovered by this helper.\n'
        'This report is only42 projection and12 pixel arithmetic fixtures, plus current shader formula inspection. It is not GL copy/state/runtime verification or a compiled build.\n',encoding='utf8')
    receipt=dict(schema=1,projection_math_cases=len(cases),pixel_math_cases=len(pixels),
        source_depth_shader_count=len(sources),source_shader_pins=sources,projection_fixtures=cases,pixel_fixtures=pixels,
        max_double_relative_error=max(c['relative_error']for c in cases),
        max_float_relative_error=max(c['float_relative_error']for c in cases if c['float_relative_error'] is not None),
        actual_depth_GL_copy_tested=False,GL_state_restoration_tested=False,MC_run=False,Gradle_run=False,
        source_native_dispatch_recovered=False,production_file=ref(JAVA),tool=ref(_project_path(Path(__file__))))
    p=OUT/'math_mapping_receipt.json';p.write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(receipt=ref(p),projection_cases=len(cases),pixel_cases=len(pixels),source_shaders=len(sources),
        max_double_relative_error=receipt['max_double_relative_error'],max_float_relative_error=receipt['max_float_relative_error'])))


if __name__=='__main__':main()
