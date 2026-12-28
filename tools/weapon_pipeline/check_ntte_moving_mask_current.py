"""Shipped moving-mask GLSL versus the unmodified source pixel DXBC.

Both backends receive newly exported current-build original RGBA8 mip levels and
the same native wrap/trilinear/-0.5 sampler. Current-source mip hashes must match every installed texture level. This isolates
material math and sampling; Minecraft projection and gameplay remain separate.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as C,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[2]
import argparse
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--current-source',type=Path,required=True)
parser.add_argument('--out',type=Path,required=True)
parser.add_argument('--implicit-control',action='store_true')
parser.add_argument('--extended',action='store_true')
args=parser.parse_args()
OUT=args.out.parent;OUT.mkdir(parents=True,exist_ok=True)
CURRENT=args.current_source
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'build/native-screen-python'))]
import numpy as np,moderngl
from PIL import Image
from source_motion import read,write,sha
from native_d3d_oracle import Oracle,Initial,call,check,P,U,L
from check_native_dye import compile_vs

class SourceSRGBOracle(Oracle):
    def texture(self,values):
        if not isinstance(values,dict) or 'native_srgb_mips' not in values:return super().texture(values)
        levels=[np.ascontiguousarray(v,dtype=np.uint8) for v in values['native_srgb_mips']]
        h,w,channels=levels[0].shape
        if channels!=4 or any(v.shape!=(max(1,h>>i),max(1,w>>i),4) for i,v in enumerate(levels)):raise ValueError('Native sRGB mip dimensions')
        desc=(U*11)(w,h,len(levels),1,29,1,0,0,8,0,0) # DXGI_FORMAT_R8G8B8A8_UNORM_SRGB
        initial=(Initial*len(levels))(*[Initial(v.ctypes.data,v.shape[1]*4,v.nbytes) for v in levels])
        tex=P();check(call(self.device,5,L,P,C.POINTER(Initial),C.POINTER(P))(desc,initial,C.byref(tex)))
        self.objects.append(tex);view=P();check(call(self.device,7,L,P,P,C.POINTER(P))(tex,None,C.byref(view)))
        self.objects.append(view);return view
ctx=moderngl.create_standalone_context(require=330)
shaders=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core')
vertex=(shaders/'d2_muzzle_mask.vsh').read_text().replace('out vec2 texCoord;','out vec2 texCoord;out vec4 tint;uniform float InputSpan;').replace('texCoord=UV0;','texCoord=UV0*InputSpan;tint=vec4(1);')
from native_glsl import load; fragment=load(shaders/'d2_world_effect.fsh')
production_fragment=fragment
if args.implicit_control:
    fragment=fragment.replace('sourceHardwareMip(SourceMaskNoise,','texture(SourceMaskNoise,').replace('sourceHardwareMip(SourceMaskAtlas,','texture(SourceMaskAtlas,').replace('sourceHardwareMip(Sampler0,','texture(Sampler0,')
program=ctx.program(vertex_shader=vertex,fragment_shader=fragment)
for key in ('ModelViewMat','ProjMat'):program[key].write(np.eye(4,dtype='f4').tobytes())
verts=np.array([[-1,-1,0,0,0],[1,-1,0,1,0],[-1,1,0,0,1],[1,1,0,1,1]],'f4')
vbo=ctx.buffer(verts.tobytes());vao=ctx.vertex_array(program,[(vbo,'3f 2f','Position','UV0')])
profile=read(_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native/weapon_1594120904_muzzle_flash.json'))
layer=next(l for l in profile['layers'] if l.get('moving_mask'))
materials=next(m for m in read(CURRENT/'materials/materials.json') if m['material']==layer['material'])
assert layer['pixel_sha256']==sha((CURRENT/'materials'/f"{layer['material']}_Pixel.bin").read_bytes())
provenance=read(CURRENT/'resource-provenance.json')
assert provenance['inventory_hash']==1594120904
assert provenance['materials'][layer['material']]['pixel_sha256']==layer['pixel_sha256']
source_texture_mips={}
source_sampler=next(s for s in materials['stages']['Pixel']['samplers'] if s['index']==1)
assert source_sampler['filter']==21 and source_sampler['mip_bias']==-.5 and source_sampler['address_u']==source_sampler['address_v']==1
native_textures={};gl_textures=[];gl=C.WinDLL('opengl32.dll')
gl.glTexParameterf.argtypes=[C.c_uint,C.c_uint,C.c_float]
for slot,(name,ref) in enumerate([('Sampler0',layer['texture']),('SourceMaskAtlas',layer['atlas']),('SourceMaskNoise',layer['distortion'])]):
    byte_levels=[]
    source=next(t for t in materials['stages']['Pixel']['textures'] if t['slot']==slot)
    assert ref['srgb']==source['srgb']
    assert source['srgb'], 'This original moving-mask shader family uses three source sRGB textures'
    assert len(ref['mips'])==len(source['native_mips']['levels'])
    source_texture_mips[slot]=[]
    for mip,fresh in zip(ref['mips'],source['native_mips']['levels']):
        installed=np.asarray(Image.open(_project_path(ROOT/'src/main/resources'/mip['asset'])).convert('RGBA'),np.uint8)
        pixels=np.asarray(Image.open(fresh['file']).convert('RGBA'),np.uint8)
        assert np.array_equal(installed,pixels),('Current source differs from installed mip',slot,fresh['file'])
        source_texture_mips[slot].append(sha(pixels.tobytes()));byte_levels.append(pixels)
    native_textures[slot]=dict(native_srgb_mips=byte_levels)
    texture=ctx.texture((byte_levels[0].shape[1],byte_levels[0].shape[0]),4,byte_levels[0].tobytes(),dtype='f1',internal_format=0x8c43)
    texture.build_mipmaps(0,len(byte_levels)-1)
    for level,image in enumerate(byte_levels):texture.write(image.tobytes(),level=level)
    texture.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR);texture.repeat_x=texture.repeat_y=True
    texture.use(slot);gl.glTexParameterf(0x0de1,0x8501,-.5)
    program[name]=slot;gl_textures.append(texture)

inputs=';'.join(f'float4 v{i}:TEXCOORD{i}' for i in range(10))+';'
outputs=';'.join(f'float4 v{i}:TEXCOORD{i}' for i in range(9))+';float2 v9:TEXCOORD9;float4 p:SV_POSITION;'
copy=''.join(f'o.v{i}=a.v{i};' for i in range(9))+'o.v9=a.v9.xy;'
native_vertex=compile_vs('cbuffer cb0:register(b0){float4 domain;};struct In{'+inputs+'};struct Out{'+outputs+'};Out main(In a,uint id:SV_VertexID){Out o;'+copy+
    'float2 uv=float2(id>>1,id&1);o.v0.xy=uv*domain.x;o.p=float4(uv.x*2-1,1-uv.y*2,0,1);return o;}')
pixel=(CURRENT/'materials'/f"{layer['material']}_Pixel.bin").read_bytes()
native=SourceSRGBOracle();cases=[]
cb8=np.zeros((8,4),'f4');cb8[7,:3]=1
cb13=np.zeros((2,4),'f4');cb13[1]=1
cb12=np.zeros((13,4),'f4');cb12[12]=1
sampler=lambda filt,wrap,maxlod:struct.pack('<4IfII6f',filt,wrap,wrap,wrap,-.5,1,1,0,0,0,0,0,maxlod)
native_textures[20]=[0,0,0,1];native_textures[21]=np.ones((1,1,1,4),'f4')
sizes=[(37,29),(128,128),(256,256)]+([(2,2),(4,4),(8,8),(16,16)] if args.extended else [])
domains=[1,4,16] if args.extended else [1]
for size,span in [(size,span) for size in sizes for span in domains]:
    program['InputSpan']=span
    target=ctx.texture(size,4,dtype='f4');fbo=ctx.framebuffer([target]);fbo.use();ctx.viewport=(0,0,*size)
    for seed in [0,3]:
        track=layer['aim_steps'][0][seed]
        for index in [0,8,32,64,96,127]:
            s=track['samples'][index]
            program['SourceMovingMask']=1;program['DitherLowAlpha']=0;program['SourceTint']=tuple(s[3:6])
            program['SourceControl']=(s[6],s[7],s[8],s[10]);program['SourceNoise']=s[9]
            program['SourceColorUV']=tuple(s[11:15]);program['SourceNoiseUV']=tuple(s[15:19])
            fbo.clear();vao.render(moderngl.TRIANGLE_STRIP,vertices=4)
            actual=np.frombuffer(fbo.read(components=4,dtype='f4'),'f4').reshape(size[1],size[0],4).copy()
            attr=np.zeros((1,10,4),'f4')
            attr[0,0]=[0,0,s[10],1];attr[0,2]=[0,0,2,0]
            attr[0,3]=s[11:15];attr[0,4]=s[15:19];attr[0,5,:3]=s[3:6]
            attr[0,8]=[0,s[9],1,s[8]];attr[0,9,:2]=s[7],s[6]
            expected=native.draw(native_vertex,pixel,attr,{0:np.array([[span,0,0,0]],'f4')},
                {8:cb8,13:cb13,12:cb12,2:np.array([[.1,0,0,0]],'f4')},{},size=size,
                scene_textures=native_textures,scene_samplers={1:sampler(20,3,9),2:sampler(21,1,9)})
            absolute=float(np.max(np.abs(actual[...,:3]-expected[...,:3])))
            normalized=float(np.max(np.abs(actual[...,:3]-expected[...,:3])/np.maximum(1,np.abs(expected[...,:3]))))
            cases.append(dict(size=size,uv_span=span,seed_index=seed,source_sample=index,age=s[0],max_abs_rgb_error=absolute,
                              max_normalized_rgb_error=normalized,nonzero_pixels=int(np.any(expected[...,:3]>1e-6,axis=-1).sum()),
                              peak_rgb=float(expected[...,:3].max()),gl_peak_rgb=float(actual[...,:3].max()),
                              max_abs_alpha_error=float(np.max(np.abs(actual[...,3]-expected[...,3]))),
                              flip_y_error=float(np.max(np.abs(actual[::-1,:,:3]-expected[...,:3]))),
                              flip_x_error=float(np.max(np.abs(actual[:,::-1,:3]-expected[...,:3])))))
    fbo.release();target.release()
native.close()
result=dict(status='passed' if max(r['max_normalized_rgb_error'] for r in cases)<2e-4 else 'failed',
    cases=cases,case_count=len(cases),max_abs_rgb_error=max(r['max_abs_rgb_error'] for r in cases),
    max_normalized_rgb_error=max(r['max_normalized_rgb_error'] for r in cases),
    normalized_error_definition='max(abs(GL.rgb - D3D.rgb) / max(1,abs(D3D.rgb))) componentwise',
    acceptance_threshold=2e-4,threshold_basis='Preselected diagnostic float32 interpolation tolerance, not a source-engine guarantee. Alpha is separately checked and both source and direct world outputs must be zero. A larger full-mip error remains a failure.',
    original_pixel_sha256=sha(pixel),production_fragment_sha256=sha(production_fragment.encode()),executed_gl_fragment_sha256=sha(fragment.encode()),gpu=ctx.info.get('GL_RENDERER'),
    upload_format='GL_SRGB8_ALPHA8 / DXGI_R8G8B8A8_UNORM_SRGB, same authored PNG bytes',
    native_srgb=True,mip0_only=False,explicit_lod_diagnostic_not_production=False,
    production_profile_sha256=sha((_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native/weapon_1594120904_muzzle_flash.json')).read_bytes()),
    scope=__doc__,client_visual_verified=False)
import re
manifest=_project_path(Path('E:/SteamLibrary/steamapps/appmanifest_1085660.acf')).read_bytes()
build_id=re.search(rb'"buildid"\s*"(\d+)"',manifest).group(1).decode()
assert build_id==provenance['steam_build_id'], 'Installed game build changed since fresh source export'
result.update(current_source=str(CURRENT),current_mip_sha256=source_texture_mips,current_sampler=source_sampler,implicit_control=args.implicit_control,extended_footprints=args.extended,steam_installed_build=build_id,steam_manifest_sha256=sha(manifest),current_source_ps_unmodified=True,current_provenance_sha256=sha((CURRENT/'resource-provenance.json').read_bytes()))
write(args.out,result)
print(json.dumps({k:result[k] for k in ['status','case_count','max_normalized_rgb_error','steam_installed_build','implicit_control']}))
ctx.release()
if (result['status']=='passed')==args.implicit_control:raise SystemExit(1)
