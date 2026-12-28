"""One bounded GPU fixture for the new host MRT compositor, not native dispatch/MC QA.

Consumes the unchanged 80A5B505 original-PS translation and its original decoded
normal mip0. Numerical scene/depth inputs are test fixtures, never production
textures. Does not rerun earlier CPU/Compute/material-port proofs or touch src.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, ctypes, hashlib, json, sys, traceback
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
PS=EV/'solar_tfx_bindings_run3/mc_wrappers/80A5B505/native_solar_80a5b505.fsh'
DXBC=_project_path(Path('E:/A2/solar_element_materials_20261013_run2/materials/80A5B505_Pixel.bin'))
NORMAL=_project_path(Path('E:/A2/solar_element_materials_20261013_run2/textures/80D8A041_c1efe484d73767bc29181ed647ba55bc016d21b1d5c019a915bfd5274a8957eb_native2_m0.png'))
VERSION='245048.26.10.05.2202.v500_live.main'

def ref(p):
    p=_project_path(Path(p));b=p.read_bytes()
    return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def dump(p,v):p.write_text(json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf-8')

def run(stage,out):
    sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
    import moderngl
    import numpy as np
    from PIL import Image
    assert ref(PS)['sha256']=='86928271e2389c3a2ba46d8db012ce9487dcc5704a3c37753451ca154a6d8184'
    assert ref(DXBC)['sha256']=='8a509411e228d5dd504d20964187772faf9fc81f7ab575dd21652e878cd3a788'
    assert ref(NORMAL)['sha256']=='644f2f184323d162a27a42fa561d1bc47ac265c7f3760319af6e6799bd1c9db3'
    ctx=moderngl.create_standalone_context(require=330)
    gl=ctypes.windll.opengl32
    gl.glDepthMask.argtypes=[ctypes.c_ubyte]
    gl.wglGetProcAddress.argtypes=[ctypes.c_char_p];gl.wglGetProcAddress.restype=ctypes.c_void_p
    def proc(name,types):
        address=gl.wglGetProcAddress(name.encode());assert address not in (None,0,1,2,3,-1),name
        return ctypes.WINFUNCTYPE(None,*types)(address)
    bind=proc('glBindFramebuffer',[ctypes.c_uint,ctypes.c_uint])
    blit=proc('glBlitFramebuffer',[ctypes.c_int]*8+[ctypes.c_uint,ctypes.c_uint])
    W,H=128,96
    x=(np.arange(W,dtype=np.float32)+.5)/W;y=(np.arange(H,dtype=np.float32)+.5)/H
    xx,yy=np.meshgrid(x,y)
    numerical_scene=np.stack([xx,yy,(xx+yy)*.5,np.ones_like(xx)*.625],axis=-1).astype('f4')
    numerical_depth=np.where(xx<.5,.45,.65).astype('f4')
    scene_color=ctx.texture((W,H),4,numerical_scene.tobytes(),dtype='f4')
    scene_color.filter=(moderngl.LINEAR,moderngl.LINEAR);scene_color.repeat_x=scene_color.repeat_y=False
    scene_depth=ctx.depth_texture((W,H),numerical_depth.tobytes());scene_depth.compare_func=''
    scene=ctx.framebuffer([scene_color],scene_depth)
    saved_color=ctx.texture((W,H),4,dtype='f4');saved_color.filter=(moderngl.LINEAR,moderngl.LINEAR)
    saved_color.repeat_x=saved_color.repeat_y=False
    saved_depth=ctx.depth_texture((W,H));saved_depth.compare_func='';saved_depth.repeat_x=saved_depth.repeat_y=False
    saved=ctx.framebuffer([saved_color],saved_depth)
    raster_depth=ctx.depth_texture((W,H));raster_depth.compare_func=''
    encoded=ctx.texture((W,H),4,dtype='f2');encoded.filter=(moderngl.NEAREST,moderngl.NEAREST)
    metadata=ctx.texture((W,H),4,dtype='f4');metadata.filter=(moderngl.NEAREST,moderngl.NEAREST)
    mrt=ctx.framebuffer([encoded,metadata],raster_depth)
    # This is a real framebuffer copy of the current numerical scene/depth.
    bind(0x8CA8,scene.glo);bind(0x8CA9,saved.glo)
    blit(0,0,W,H,0,0,W,H,0x4000|0x100,0x2600)
    bind(0x8CA9,mrt.glo);blit(0,0,W,H,0,0,W,H,0x100,0x2600)
    assert saved_depth.glo!=raster_depth.glo
    assert np.array_equal(np.frombuffer(saved_color.read(),dtype='f4'),numerical_scene.ravel())
    assert np.max(np.abs(np.frombuffer(saved_depth.read(),dtype='f4')-numerical_depth.ravel()))<1e-6
    assert np.max(np.abs(np.frombuffer(raster_depth.read(),dtype='f4')-numerical_depth.ravel()))<1e-6
    vertex='''#version 330
in vec2 FixtureCorner;
uniform float FixtureClipZ,FixtureAlpha,FixtureWorldZ;
out vec4 Native_TEXCOORD0;out vec3 Native_TEXCOORD1,Native_TEXCOORD2;out float Native_TEXCOORD3;
void main(){gl_Position=vec4(FixtureCorner,FixtureClipZ,1);
Native_TEXCOORD0=vec4(FixtureCorner*.5+.5,FixtureAlpha,0);
Native_TEXCOORD1=vec3(0);Native_TEXCOORD2=vec3(0,0,FixtureWorldZ);Native_TEXCOORD3=1;}
'''
    program=ctx.program(vertex_shader=vertex,fragment_shader=PS.read_text(encoding='utf-8'))
    corners=np.array([[-1,-1],[1,-1],[-1,1],[1,1]],dtype='f4')
    corner_buffer=ctx.buffer(corners.tobytes())
    vao=ctx.vertex_array(program,[(corner_buffer,'2f','FixtureCorner')])
    im=Image.open(NORMAL).convert('RGBA');normal=ctx.texture(im.size,4,im.tobytes());normal.filter=(moderngl.LINEAR,moderngl.LINEAR)
    normal.repeat_x=normal.repeat_y=True;normal.use(0);program['P_t0_s1_s'].value=0
    cb0=np.zeros((3,4),dtype='f4');cb0[0,0]=.12;cb0[1,1]=.12
    cb12=np.zeros((8,4),dtype='f4');cb12[7,2]=10
    program['P_cb0'].write(cb0.tobytes());program['P_cb12'].write(cb12.tobytes())
    def layer(alpha,z,clip=0):
        normal.use(0);program['FixtureAlpha'].value=alpha;program['FixtureWorldZ'].value=z;program['FixtureClipZ'].value=clip
        vao.render(mode=moderngl.TRIANGLE_STRIP)
    def single(alpha,z):
        a=ctx.texture((W,H),4,dtype='f4');b=ctx.texture((W,H),4,dtype='f4');f=ctx.framebuffer([a,b])
        f.use();f.clear();ctx.disable(moderngl.DEPTH_TEST|moderngl.BLEND);layer(alpha,z)
        av=np.frombuffer(a.read(),dtype='f4').reshape(H,W,4).copy();bv=np.frombuffer(b.read(),dtype='f4').reshape(H,W,4).copy()
        f.release();a.release();b.release();return av,bv
    A,MA=single(.55,6);B,MB=single(.75,7)
    encoded.write(bytes(W*H*4*2));metadata.write(bytes(W*H*4*4))
    mrt.use();ctx.enable(moderngl.DEPTH_TEST|moderngl.BLEND);ctx.depth_func='<=';gl.glDepthMask(0)
    ctx.blend_equation=moderngl.FUNC_ADD
    ctx.blend_func=(moderngl.ONE,moderngl.ONE_MINUS_SRC_ALPHA,moderngl.ONE,moderngl.ONE_MINUS_SRC_ALPHA)
    layer(.55,6);layer(.75,7)
    field=np.frombuffer(encoded.read(),dtype='f2').astype('f4').reshape(H,W,4)
    meta=np.frombuffer(metadata.read(),dtype='f4').reshape(H,W,4).copy()
    visible=numerical_depth>=.5
    expected_field=(B+A.astype('f2').astype('f4')*(1-B[...,3:4])).astype('f2').astype('f4')
    expected_meta=MB+MA*(1-MB[...,3:4])
    expected_field[~visible]=0;expected_meta[~visible]=0
    field_error=float(np.max(np.abs(field-expected_field)));meta_error=float(np.max(np.abs(meta-expected_meta)))
    assert field_error<.00025,(field_error,'Original ONE/INV_SRC_ALPHA offset MRT blend')
    assert meta_error<1e-6,(meta_error,'Original metadata MRT blend')
    assert np.count_nonzero(field[...,3])>0,'Fixture must exercise alpha as signed-Y, not opacity'
    assert np.count_nonzero(field[~visible])==0 and np.count_nonzero(field[visible])>0
    before_field=encoded.read();before_meta=metadata.read();layer(.75,7,.9)
    assert encoded.read()==before_field and metadata.read()==before_meta,'Hidden source geometry must not alter either target'
    resolve_vertex=(stage/'resources/assets/destiny2mod/shaders/core/native_skill_mrt_resolve.vsh').read_text(encoding='utf-8')
    resolve_pixel=(stage/'resources/assets/destiny2mod/shaders/core/native_skill_mrt_resolve.fsh').read_text(encoding='utf-8')
    resolve=ctx.program(vertex_shader=resolve_vertex,fragment_shader=resolve_pixel)
    packed=np.array([[-1,-1,0,0,0],[1,-1,0,1,0],[-1,1,0,0,1],[1,1,0,1,1]],dtype='f4')
    resolve_buffer=ctx.buffer(packed.tobytes());rv=ctx.vertex_array(resolve,[(resolve_buffer,'3f 2f','Position','UV0')])
    output=ctx.texture((W,H),4,dtype='f4');resolved=ctx.framebuffer([output])
    saved_color.use(0);encoded.use(1);saved_depth.use(2)
    resolve['SceneColor'].value=0;resolve['EncodedOffset'].value=1;resolve['SceneDepth'].value=2
    resolve['ResolveScale'].value=(H/W*.1,.1);resolve['InverseProjection'].write(np.eye(4,dtype='f4').tobytes())
    resolve['DepthGuardBlocks'].value=0
    def draw_resolve():
        resolved.use();ctx.disable(moderngl.BLEND|moderngl.DEPTH_TEST);rv.render(mode=moderngl.TRIANGLE_STRIP)
        return np.frombuffer(output.read(),dtype='f4').reshape(H,W,4).copy()
    rendered=draw_resolve()
    uv=np.stack([xx,yy],axis=-1);delta=(field[...,:2]-field[...,2:])*np.array([H/W*.1,.1],dtype='f4')
    # LINEAR CLAMP_TO_EDGE reference at pixel centers, matching the host shader.
    def sample_scene(coords):
        px=np.clip(coords[...,0]*W-.5,0,W-1);py=np.clip(coords[...,1]*H-.5,0,H-1)
        x0=np.floor(px).astype(int);y0=np.floor(py).astype(int);x1=np.minimum(x0+1,W-1);y1=np.minimum(y0+1,H-1)
        fx=(px-x0)[...,None];fy=(py-y0)[...,None]
        return ((numerical_scene[y0,x0]*(1-fx)+numerical_scene[y0,x1]*fx)*(1-fy)
            +(numerical_scene[y1,x0]*(1-fx)+numerical_scene[y1,x1]*fx)*fy)
    reference=sample_scene(np.clip(uv+delta,0,1));resolve_error=float(np.max(np.abs(rendered-reference)))
    # Numerical fixture tolerance: one 1/256-pixel interpolation step in this
    # linear-ramp scene, plus 1e-7. Do not claim a specific hardware weight
    # quantization model: the attempted rounded-weight model did NOT agree.
    # The prior over-strict 1e-6/model failures remain archived separately.
    linear_scene_tolerance=1/(256*min(W,H))+1e-7
    dump(out/'resolve_precision_observation.json',dict(ideal_bilinear_error=resolve_error,
        acceptance_tolerance=linear_scene_tolerance,exact_weight_quantization_unresolved=True,
        renderer=ctx.info['GL_RENDERER']))
    assert resolve_error<linear_scene_tolerance,resolve_error
    assert np.max(np.abs(rendered[...,3]-numerical_scene[...,3]))<1e-7,'Encoded field alpha must not blend scene opacity'
    changed=int(np.count_nonzero(np.max(np.abs(rendered-numerical_scene),axis=2)>1e-6));assert changed>0
    resolve['ResolveScale'].value=(0,0);identity=draw_resolve()
    identity_error=float(np.max(np.abs(identity-numerical_scene)));assert identity_error<1e-6
    # Deliberate nonzero MC policy test, separate from preserved metadata.
    resolve['ResolveScale'].value=(.5,.5);resolve['DepthGuardBlocks'].value=.1
    guarded=draw_resolve();resolve['DepthGuardBlocks'].value=0;unguarded=draw_resolve()
    guard_changed=int(np.count_nonzero(np.max(np.abs(guarded-unguarded),axis=2)>1e-6))
    assert guard_changed>0,'Fixture must exercise optional MC depth-edge guard'
    np.savez_compressed(out/'mrt_and_resolve.npz',offset=field,metadata=meta,scene=numerical_scene,depth=numerical_depth,
        resolved=rendered,reference=reference,guarded=guarded,unguarded=unguarded)
    # Numerical images are diagnostic fixture images, not produced game assets.
    Image.fromarray(np.clip(rendered[...,:3][::-1]*255,0,255).astype('u1')).save(out/'resolved_numeric_fixture.png')
    receipt=dict(schema=1,source_version=VERSION,kind='new_host_MRT_composition_GPU_fixture',passed=True,
        source_ps_wrapper=ref(PS),source_dxbc=ref(DXBC),source_normal_mip0=ref(NORMAL),
        resolve_vertex=ref(stage/'resources/assets/destiny2mod/shaders/core/native_skill_mrt_resolve.vsh'),
        resolve_pixel=ref(stage/'resources/assets/destiny2mod/shaders/core/native_skill_mrt_resolve.fsh'),
        gpu=dict(vendor=ctx.info['GL_VENDOR'],renderer=ctx.info['GL_RENDERER'],version=ctx.info['GL_VERSION']),
        width=W,height=H,original_blend=dict(rgb='ONE/ONE_MINUS_SRC_ALPHA/ADD',alpha='ONE/ONE_MINUS_SRC_ALPHA/ADD',targets=[0,1]),
        float_host_formats=dict(offset='RGBA16F',metadata='RGBA32F',scene='RGBA32F numerical fixture'),
        max_offset_blend_error=field_error,max_metadata_blend_error=meta_error,max_resolve_error=resolve_error,
        ideal_linear_sampler_tolerance=linear_scene_tolerance,exact_weight_quantization_unresolved=True,
        max_zero_scale_identity_error=identity_error,changed_scene_pixels=changed,depth_guard_changed_pixels=guard_changed,
        independent_sample_and_raster_depth_copies=True,hidden_geometry_changed_targets=False,
        signed_offset_formula='(o0.xy-o0.zw)*MC_explicit_ResolveScale',metadata_mode='PRESERVE_ONLY_original_consumer_unbound',
        source_metadata_values_used_in_resolve=False,scene_alpha_preserved=True,
        shader_syntax_compile=True,java_GL_execution=False,MC_client_test=False,native_emitter_or_live_dispatch_verified=False,
        limits=['Numerical scene/depth and rigid-normal basis are explicit offline fixtures, not runtime assets',
            'Exact original PS translation is consumed unchanged; original VS/particle/TFX live ABI is not validated here',
            'Original normal mip0 only is sampled; no mip is generated and full-mip LOD readiness is not claimed',
            'No native target format or final original compositor parameter is claimed recovered',
            'Original target1 downstream consumer/dispatch remain unbound; no metadata meaning is invented',
            'Java FBO/cache lifecycle still needs root unified client validation'])
    dump(out/'receipt.json',receipt);ctx.release();return receipt

def main():
    p=argparse.ArgumentParser();p.add_argument('--stage',type=Path,required=True);p.add_argument('--out',type=Path,required=True)
    args=p.parse_args();args.out.mkdir(parents=True,exist_ok=False)
    try:
        receipt=run(args.stage,args.out);print(json.dumps({k:receipt[k] for k in ['passed','changed_scene_pixels','max_offset_blend_error','max_metadata_blend_error','max_resolve_error']},indent=2))
    except Exception as e:
        dump(args.out/'failure.json',dict(passed=False,error=repr(e),traceback=traceback.format_exc()));raise

if __name__=='__main__':main()
