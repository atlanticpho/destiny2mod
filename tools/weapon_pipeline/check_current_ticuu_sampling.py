"""Current original implicit PS48 sampling against the installed GLSL wrapper.

Reads freshly extracted current material metadata/DXBC/mips; existing installed
assets are the implementation under test, never the original-data oracle.
Scene exposure is explicitly neutral. This does not recover object providers.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import ctypes as c
import hashlib
import json
import re
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(ROOT / 'build/weapon-tools/python')), str(_project_path(ROOT / 'build/native-screen-python')),
               str(_project_path(ROOT / 'tools/tests')), str(_project_path(ROOT / 'tools/weapon_pipeline'))]
import moderngl
import numpy as np
from PIL import Image
from check_ntte_plate_native import NativePlateOracle
from check_native_dye import compile_vs
from native_glsl import load
from reticle_material import decode, evaluate


def sha(path):
    return hashlib.sha256(_project_path(Path(path)).read_bytes()).hexdigest()


def run(source, out, implicit_control=False):
    folder = _project_path(Path(source))
    records = json.loads((folder / 'materials.json').read_text(encoding='utf8'))
    original = next(v for v in records if v['material'] == '80CF7D29')
    stage = original['stages']['Pixel']
    ps = folder / '80CF7D29_Pixel.bin'
    assert sha(ps) == 'c00e77aae00c82e63f5a7e862708a25b7abe9081aa425d2772be7d9bcf8e83f8'
    profile = _project_path(ROOT / 'src/main/resources/assets/destiny2_gunpack/native/weapon_3260753130_lens.json')
    layer = next(v for v in json.loads(profile.read_text())['layers'] if v.get('gear_variant') == 48)
    vm = decode(dict(stage, tfx_bytecode=stage['bytecode']))
    assert vm['status'] == 'decoded'
    sampler = next(s for s in stage['samplers'] if s['index'] == 2)
    assert (sampler['filter'], sampler['address_u'], sampler['address_v'], sampler['mip_bias'], sampler['max_anisotropy']) == (21, 1, 1, -.5, 1)
    mip_records = []
    images = {}
    for field, slot in [('mask', 4), ('gstack', 5)]:
        source_texture = next(t for t in stage['textures'] if t['slot'] == slot)
        assert source_texture['srgb'] == layer[field + '_srgb'] is True
        levels = source_texture['native_mips']['levels']
        assert len(levels) == len(layer[field]['mips']) == 10
        images[slot] = []
        for actual, installed in zip(levels, layer[field]['mips']):
            source_pixels = np.asarray(Image.open(actual['file']).convert('RGBA'), np.uint8)
            installed_path = _project_path(ROOT / 'src/main/resources' / installed['asset'])
            assert np.array_equal(source_pixels, np.asarray(Image.open(installed_path).convert('RGBA'), np.uint8)), (slot, actual['mip'])
            images[slot].append(source_pixels)
            mip_records.append(dict(slot=slot, mip=actual['mip'], current_file=actual['file'],
                                    current_sha256=sha(actual['file']), installed_file=str(installed_path),
                                    installed_sha256=sha(installed_path), dimensions=list(source_pixels.shape[:2])))
    wrapper = _project_path(ROOT / 'src/main/resources/assets/minecraft/shaders/core/d2_lens_bow_forward.fsh')
    fragment = load(wrapper)
    production_fragment = fragment
    if implicit_control:
        start = fragment.index('vec4 sourceLinearMip(sampler2D image,vec2 uv,vec4 lod,vec2 wrap){')
        end = fragment.index('\nvec4 sourceHeight', start)
        fragment = fragment[:start] + 'vec4 sourceLinearMip(sampler2D image,vec2 uv,vec4 lod,vec2 wrap){return texture(image,uv,lod.x);}' + fragment[end:]
    ctx = moderngl.create_standalone_context(require=330)
    gl = ctx.program(vertex_shader='''#version 150
in vec2 position;uniform vec4 UV;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=(position*.5+.5)*UV.xy+UV.zw;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=vec4(1,0,0,1);gl_Position=vec4(position,0,1);}''', fragment_shader=fragment)
    vao = ctx.simple_vertex_array(gl, ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1], 'f4').tobytes()), 'position')
    native_vs = compile_vs('''cbuffer cb0:register(b0){float4 uv;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4((p*.5+.5)*uv.xy+uv.zw,0,0);o.world=float3(0,0,-1);return o;}''')
    textures = []
    parameter = c.WinDLL('opengl32.dll').glTexParameterf
    parameter.argtypes = [c.c_uint, c.c_uint, c.c_float]
    for unit in range(12):
        tex = ctx.texture((1,1), 4, np.ones(4,'f4').tobytes(), dtype='f4'); tex.use(unit); textures.append(tex)
        if f'Sampler{unit}' in gl: gl[f'Sampler{unit}'] = unit
    native = {15:[1,1,1,1],20:[1,1,1,1],21:np.ones((1,1,1,4),'f4')}
    for slot, unit in [(4,0),(5,8)]:
        mips = images[slot]
        tex = ctx.texture((mips[0].shape[1],mips[0].shape[0]),4,mips[0].tobytes(),dtype='f1',internal_format=0x8C43)
        tex.build_mipmaps(max_level=len(mips)-1)
        for level, image in enumerate(mips):tex.write(image.tobytes(), level=level)
        tex.filter=(moderngl.LINEAR_MIPMAP_LINEAR, moderngl.LINEAR);tex.repeat_x=tex.repeat_y=True;tex.use(unit);textures.append(tex)
        for key,value in [(0x8501,0),(0x813a,0),(0x813b,9),(0x84fe,1)]:parameter(0x0de1,key,value)
        native[slot]=dict(rgba8_mips=mips,srgb=True)
    descriptor=struct.pack('<4IfII6f',21,1,1,1,-.5,1,1,0,0,0,0,0,sampler['max_lod'])
    gl['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes());gl['ProgramMode']=55
    gl['Srgb']=(1,0);gl['FlowSrgb']=(0,0,1);gl['FlowWrap1']=(1,1)
    gl['MaskLod']=layer['mask_lod'];gl['AuxLod']=layer['gstack_lod'];gl['CubeLod']=(0,0,0,0)
    footprints=[((32,32),(1,1,0,0)),((64,64),(.37,.71,.1,.2)),((16,16),(1.2,1.4,-.1,-.2)),
                ((37,29),(1,1,.123,.567)),((128,32),(1,1,0,0)),((32,128),(1,1,0,0)),
                ((8,8),(1,1,0,0)),((4,4),(4,4,-1,-1)),((128,128),(.125,.125,.33,.51)),
                ((64,64),(8,8,.17,-.17)),((16,16),(32,32,.1,.1)),((128,128),(2.37,.29,-.1,.5))]
    controls=[(0,0,0),(.37,.25,1),(1.23,1,1),(2.17,1,3),(11.31,.73,1)]
    oracle=NativePlateOracle();cases=[]
    try:
        for size,uv in footprints:
            target=ctx.simple_framebuffer(size,components=4,dtype='f4');target.use();gl['UV']=uv
            for time,charge,ammo in controls:
                cb=np.asarray(stage['cbuffer'],'f4').copy()
                inputs={'global_channel:25':[0]*4,'1:1:float':time,'D9ED22AC':[0]*4,'7AA347DD':[charge]*4,'32CC5402':[ammo]*4}
                for key,value in vm['outputs'].items():cb[int(key)]=evaluate(value['expression'],inputs)
                for i,value in enumerate(cb):
                    if f'Cb{i}' in gl:gl[f'Cb{i}']=value
                constants={0:cb,7:np.zeros((63,4),'f4'),8:np.ones((8,4),'f4'),12:np.zeros((15,4),'f4'),13:np.ones((2,4),'f4')}
                expected=oracle.draw(native_vs,ps.read_bytes(),np.zeros((1,1,4),'f4'),{0:np.asarray([uv],'f4')},constants,{},size=size,scene_textures=native,scene_samplers={3:descriptor})
                target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                actual=np.frombuffer(target.read(components=4,dtype='f4'),'f4').reshape(size[1],size[0],4)
                assert np.isfinite(actual).all() and np.isfinite(expected).all()
                error=np.abs(actual-expected)
                cases.append(dict(size=size,uv=uv,time=time,known_charge_input=charge,rounds=ammo,
                                  maximum_normalized_error=float((error/(1+np.abs(expected))).max()),maximum_absolute_error=float(error.max()),
                                  native_nonzero_rgb_pixels=int(np.any(expected[...,:3]>1e-6,axis=-1).sum())))
            target.release()
        maximum=max(v['maximum_normalized_error'] for v in cases)
        manifest=_project_path(Path('E:/SteamLibrary/steamapps/appmanifest_1085660.acf'))
        result=dict(status='passed' if maximum<.005 else 'failed',case_count=len(cases),cases=cases,
                    maximum_normalized_error=maximum,acceptance_threshold=.005,threshold_changed=False,
                    normalization='max(abs(GL-D3D)/(1+abs(D3D))), same original PS48 acceptance definition',
                    source_ps_unmodified=True,source_ps_sha256=sha(ps),source_material_metadata_sha256=sha(folder/'materials.json'),
                    source_tfx_bytecode_sha256=hashlib.sha256(bytes(stage['bytecode'])).hexdigest(),
                    production_shader_sha256=hashlib.sha256(production_fragment.encode()).hexdigest(),executed_shader_sha256=hashlib.sha256(fragment.encode()).hexdigest(),
                    production_profile_sha256=sha(profile),current_mips=mip_records,current_sampler=sampler,
                    steam_build_id=re.search(r'"buildid"\s*"(\d+)"',manifest.read_text()).group(1),steam_manifest_sha256=sha(manifest),
                    gpu=ctx.info.get('GL_RENDERER'),implicit_control=implicit_control,source_mip0_forced=False,
                    current_original_implicit_sampling=True,client_visual_verified=False,unknown_provider_D9ED22AC_recovered=False,
                    scene_adapter='Neutral exposure/atmosphere/visibility; explicit offline known charge and rounds, unknown D9 remains neutral. No runtime input is injected.',
                    tool_sha256=sha(__file__))
        out=_project_path(Path(out));out.parent.mkdir(parents=True,exist_ok=True);out.write_text(json.dumps(result,indent=2)+'\n')
        print(json.dumps({k:result[k] for k in ['status','case_count','maximum_normalized_error','implicit_control']}))
        assert (maximum<.005) != implicit_control, 'Preserved threshold or negative control did not behave as required'
        assert any(v['native_nonzero_rgb_pixels']>0 for v in cases)
    finally:oracle.close();ctx.release()


if __name__ == '__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--current-source',required=True);p.add_argument('--out',required=True);p.add_argument('--implicit-control',action='store_true')
    a=p.parse_args();run(a.current_source,a.out,a.implicit_control)
