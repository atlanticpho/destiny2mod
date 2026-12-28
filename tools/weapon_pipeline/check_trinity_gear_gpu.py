"""Unmodified full original Trinity PS916/91B versus an production expanded GLSL core.

Original resource cube mip bytes are decoded to linear float on both APIs.
Factory detail normal and explicit source object controls are supplied. Neutral
white ambient, exposure, atmosphere and screen visibility are stated inputs.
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
import os
import struct
import sys
import numpy as np
from PIL import Image

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
import moderngl
from check_divinity_cube_gpu import CubeOracle
from check_ntte_plate_native import NativePlateOracle
from check_native_dye import compile_vs
from native_d3d_oracle import U
from reticle_material import decode,evaluate,prune_vector_lanes

RUN=_project_path(Path('E:/A1/weapons/workbench/814876685/runs/latest_20261007_814876685'))
FOLDER=RUN/'source/lens_effects/materials'
HERE=_project_path(ROOT/"build/weapon-visual-repair-20261008/trinitygear")
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--out',type=Path,default=HERE/'production-ps-gpu.json')
parser.add_argument('--extended-footprints',action='store_true')
parser.add_argument('--legacy-aniso-control',action='store_true',help='Build-only negative control; bypass the production fractional-mip helper')
args=parser.parse_args()
args.out.parent.mkdir(parents=True,exist_ok=True)
OUT=args.out.parent
read=lambda p:json.loads(_project_path(Path(p)).read_text(encoding='utf8'))
sha=lambda p:hashlib.sha256(_project_path(Path(p)).read_bytes()).hexdigest()
materials={m['material']:m for m in read(FOLDER/'materials.json')}
assets=read(RUN/'converted/source_lens_assets.json')
shared=_project_path(Path(assets['shared_root']))
dyes=sorted(read(RUN/'source/dyes.json'),key=lambda d:d['channel'])
cb7=np.zeros((63,4),'f4')
fields=['AlbedoTint','EmissiveTintColorAndIntensityBias','MaterialParams','MaterialAdvancedParams','RoughnessRemap','WornAlbedoTint','WearRemap','WornRoughnessRemap','WornMaterialParameters']
for i,row in enumerate(dyes):
    for j,key in enumerate(['DetailDiffuseTransform','DetailNormalTransform','SpecAaTransform']):cb7[i*3+j]=row['fields'][key]
    for j,prefix in enumerate(['Primary','Secondary']):
        for k,key in enumerate(fields):cb7[9+(i*2+j)*9+k]=row['fields'][prefix+key]

vs=compile_vs('''cbuffer cb0:register(b0){float4 uv;float4 settings;float4 basis;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float4 world:TEXCOORD4;float4 color:TEXCOORD8;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,settings.x);float2 q=(p*.5+.5)*uv.xy+uv.zw;q=q.x*basis.xy+q.y*basis.zw;o.uv=float4(q,q);o.world=float4(0,0,-1,0);o.color=1;return o;}''')
ctx=moderngl.create_standalone_context(require=330)
shader=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_trinity.fsh')
from native_glsl import load
expanded=load(shader)
if args.legacy_aniso_control:
    start=expanded.index('vec4 trinityPlateSample(')
    end=expanded.index('\n}',start)+2
    expanded=expanded[:start]+'vec4 trinityPlateSample(sampler2D plate,vec2 uv){return texture(plate,uv);}' + expanded[end:]
program=ctx.program(vertex_shader='''#version 150
in vec2 position;uniform vec4 InputUv;uniform vec4 Basis;uniform vec3 InputView;
out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){vec2 q=(position*.5+.5)*InputUv.xy+InputUv.zw;texCoord=q.x*Basis.xy+q.y*Basis.zw;viewPosition=-InputView;viewNormal=vec3(0,0,1);vertexTangent=vec4(1,0,0,1);gl_Position=vec4(position,0,1);}''',fragment_shader=expanded)
vao=ctx.simple_vertex_array(program,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
for i in (1,2,11,15,17):program['Gear'+str(i)]=cb7[i]
# Inverse of the MC -> native world axis conversion; isolated oracle basis.
axes=np.array([[0,1,0,0],[0,0,1,0],[-1,0,0,0],[0,0,0,1]],'f4')
program['CameraToWorld'].write(axes.T.tobytes())
for i in range(12):
    if f'Sampler{i}'in program:program[f'Sampler{i}']=i
program['TrinityEnvironment']=12

gl=c.WinDLL('opengl32.dll')
gl.glBindTexture.argtypes=[U,U];gl.glTexSubImage2D.argtypes=[U,c.c_int,c.c_int,c.c_int,c.c_int,c.c_int,U,U,c.c_void_p]
gl.glTexParameterf.argtypes=[U,U,c.c_float];gl.glEnable.argtypes=[U]
gl.glEnable(0x884F) # seamless cube filtering, matching D3D11 cube SRV semantics

cube=next(r for r in assets['surfaces']if r['material']=='80CFA916')
cube=next(r['resource']for r in cube['inputs']if r['stage']=='Pixel'and r['slot']==26)
faces=[]
for face in ('px','nx','py','ny','pz','nz'):
    levels=[]
    for ref in cube['faces'][face].get('mips',[cube['faces'][face]]):
        image=np.asarray(Image.open(shared/ref['asset']).convert('RGBA'),np.float32)/255
        if cube['srgb']:image[...,:3]=np.where(image[...,:3]<=.04045,image[...,:3]/12.92,((image[...,:3]+.055)/1.055)**2.4)
        levels.append(np.ascontiguousarray(image,dtype=np.float32))
    faces.append(levels)
levels=len(faces[0]);h,w,_=faces[0][0].shape
cube_texture=ctx.texture_cube((w,h),4,dtype='f4');cube_texture.build_mipmaps(max_level=levels-1)
gl.glBindTexture(0x8513,cube_texture.glo)
for f,chain in enumerate(faces):
    for level,image in enumerate(chain):gl.glTexSubImage2D(0x8515+f,level,0,0,image.shape[1],image.shape[0],0x1908,0x1406,image.ctypes.data)
cube_texture.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR)
cube_texture.use(12);program['CubeLod']=(-.5,0,float(levels-1),1)

def texture(value,slot,*,srgb=False,repeat=False,anisotropy=1):
    if isinstance(value,dict):
        chain=value.get('native_mips',value.get('rgba8_mips'));a=chain[0]
        srgb=value.get('srgb',False)
    else:chain=None
    if chain is None:a=np.asarray(value,np.float32)
    if a.ndim==1:a=a.reshape(1,1,4)
    a=np.ascontiguousarray(a)
    byte_texture=isinstance(value,dict)and 'rgba8_mips'in value
    t=ctx.texture((a.shape[1],a.shape[0]),4,a.tobytes(),dtype='f1'if byte_texture else 'f4',internal_format=0x8C43 if byte_texture and srgb else 0x8058 if byte_texture else 0x8814);t.filter=(moderngl.LINEAR,moderngl.LINEAR)
    if chain is not None:
        t.build_mipmaps(max_level=len(chain)-1)
        for level,image in enumerate(chain):t.write(image.tobytes(),level=level)
        t.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR)
    t.repeat_x=t.repeat_y=repeat;t.anisotropy=anisotropy;t.use(slot)
    gl.glBindTexture(0x0DE1,t.glo);gl.glTexParameterf(0x0DE1,34049,-.5)
    return t


class PlateCubeOracle(CubeOracle):
    def texture(self,value):
        if isinstance(value,dict)and 'rgba8_mips'in value:return NativePlateOracle.texture(self,value)
        return super().texture(value)

oracle=PlateCubeOracle();cases=[];textures=[];worst=0;plate_mip_hashes={}
try:
    for mode,tag in enumerate(('80CFA916','80CFA91B')):
        material=materials[tag];stage=material['stages']['Pixel'];vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
        expressions={k:prune_vector_lanes(v['expression'])for k,v in vm['outputs'].items()}
        samplers={b['encoded_target']-32:stage['samplers'][b['expression']['index']]for b in vm['bindings']if b['kind']=='sampler'}
        sampler_bytes={i:struct.pack('<4IfII6f',s['filter'],s['address_u'],s['address_v'],s['address_w'],s['mip_bias'],s['max_anisotropy'],1,0,0,0,0,s['min_lod'],s['max_lod'])for i,s in samplers.items()}
        program['ProgramMode']=61+mode
        # Constant inputs isolate exact normal/detail/algebra/cube equations;
        # native masks are also tested below with their exported plate level0.
        sources=[('constant',0,[.18,.35,.67,.83],[.57,.39,1,1],[.13,.61,.27,.45],[[.58,.41,.88,1]]*3)]
        if not os.environ.get('D2_TRINITY_CONSTANT_ONLY'):
            plates=[]
            owner=read(HERE/'source-plate-mips/source-plate-mips.json')['entities'][0]
            for kind,suffix in (('AlbedoPlate','albedo'),('NormalPlate','normal'),('GStackPlate','gstack')):
                plate=next(p for p in owner['rows']if p['kind']==kind);assert len(plate['transforms'])==1
                t=plate['transforms'][0]
                assert t['translation']==[0,0]and t['scale']==[plate['width'],plate['height']]
                levels2=[]
                for m in t['native_mips']['levels']:
                    a=np.asarray(Image.open(m['file']).convert('RGBA'),np.uint8)
                    levels2.append(np.ascontiguousarray(a,dtype=np.uint8))
                assert np.array_equal(np.asarray(Image.open(t['native_mips']['levels'][0]['file']).convert('RGBA')),np.asarray(Image.open(RUN/f'source/textures/80D0E227_{suffix}.png').convert('RGBA')))
                plates.append(dict(rgba8_mips=levels2,srgb=t['srgb']))
                plate_mip_hashes[kind]=[hashlib.sha256(v.tobytes()).hexdigest()for v in levels2]
            details=[np.asarray(Image.open(RUN/f"source/textures/{d['textures'][1]}.png").convert('RGBA'),np.float32)/255 for d in dyes]
            sources.append(('source_plate_native_mips',0,*plates,details))
        for kind,slot,albedo,normal,stack,details in sources:
            for t in textures:t.release()
            textures=[]
            native={0:albedo,1:normal,2:stack,5:details[0],7:details[1],9:details[2],20:[1,1,1,1],21:np.ones((1,1,1,4),'f4'),26:dict(cube_mips=faces)}
            for i,value in enumerate((albedo,normal,stack,*details)):textures.append(texture(value,(0,7,8,9,3,4)[i],repeat=i>=3,anisotropy=4 if i<3 else 1))
            footprints=[(size,uv,(1,0,0,1)) for size,uv in ((32,(1,1,0,0)),(64,(.37,.71,.1,.2)),(16,(1.2,1.4,-.1,-.2)))]
            if args.extended_footprints:
                footprints.extend([(size,uv,(1,0,0,1)) for size,uv in ((128,(.37,.71,.1,.2)),(64,(.71,.37,.2,.1)),(64,(.37,.37,.1,.2)),(128,(1.13,.07,-.04,.47)),(128,(.07,1.13,.47,-.04)),(64,(.128,1.18,.2,-.1)),(64,(.019,.027,.1,.3)))])
                footprints.extend([(64,(.37,.71,.1,.2),(.8,.6,-.6,.8)),(64,(.37,.71,.1,.2),(1,.3,.45,1)),(128,(1.13,.07,-.04,.47),(.8,.6,-.6,.8))])
            for size,uv,basis in footprints:
                target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use();program['InputUv']=uv;program['Basis']=basis
                for control,aim,ammo in ((0,0,0),(.5,.5,23),(1,1,43)):
                    inputs={v['key']:[control]*4 for v in vm['inputs']if v['kind']=='object_channel'}
                    inputs.update({'32CC5402':[ammo]*4,'9F7F13A9':[43]*4,'79FD498A':[aim]*4,'1:8:float':0,'texture_dimensions:6':[w,h,1,levels]})
                    cb=np.zeros((50,4),'f4');cb[:len(stage['cbuffer'])]=stage['cbuffer']
                    for k,expression in expressions.items():cb[int(k)]=evaluate(expression,inputs)
                    for view in ((0,0,1),(.55,.25,.8),(-.3,.7,-.5)):
                        view=np.asarray(view,'f4');view/=np.linalg.norm(view);program['InputView']=view
                        cb12=np.zeros((15,4),'f4');cb12[14,:3]=view+[0,0,-1]
                        for minimum in (0,1.5,3):
                            cb[22 if mode==0 else 34,0]=minimum;
                            for index,value in enumerate(cb):
                                if f'Cb{index}'in program:program[f'Cb{index}']=value
                            expected=oracle.draw(vs,(FOLDER/f'{tag}_Pixel.bin').read_bytes(),np.zeros((1,1,4),'f4'),{0:np.array([uv,[slot+.1,0,0,0],basis],'f4')},
                                {0:cb[:37 if mode==0 else 50],7:cb7,8:np.ones((8,4),'f4'),12:cb12,13:np.ones((2,4),'f4')},{},size=(size,size),scene_textures=native,scene_samplers=sampler_bytes)
                            target.clear();vao.render(moderngl.TRIANGLE_STRIP)
                            actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
                            assert np.isfinite(actual).all()and np.isfinite(expected).all(),(tag,kind,control)
                            delta=abs(actual-expected);error=float((delta/(1+abs(expected))).max())
                            cases.append(dict(material=tag,source_kind=kind,size=size,uv=uv,uv_basis=basis,source_control=control,aim=aim,ammo=ammo,view=view.tolist(),minimum_lod=minimum,
                                max_normalized_error=error,max_absolute_error=float(delta.max()),mean_error=float(delta.mean()),p95_absolute_error=float(np.percentile(delta,95)),p99_absolute_error=float(np.percentile(delta,99)),
                                pixels_above_normalized_tolerance=int(np.any(delta/(1+abs(expected))>.005,axis=-1).sum()),pixel_count=size*size,
                                visible_pixels=int(np.any(expected[...,:3]>1e-6,axis=-1).sum()),native_peak=float(expected.max())))
                            if error>.005:np.savez(OUT/f'failure-{tag}-{kind}.npz',actual=actual,expected=expected,cb=cb)
                            if error>worst:
                                worst=error;np.savez(OUT/'worst-full-ps.npz',actual=actual,expected=expected,cb=cb)
                                expected_image=np.clip(expected[...,:3],0,1);actual_image=np.clip(actual[...,:3],0,1)
                                heat=np.clip(delta[...,:3]*10,0,1)
                                panel=np.concatenate((expected_image,actual_image,heat),axis=1)
                                Image.fromarray((panel*255).astype('u1')).resize((size*12,size*4)).save(OUT/'worst-full-ps.png')
                target.release()
finally:oracle.close();ctx.release()
maximum=max(x['max_normalized_error']for x in cases)
report=dict(status='passed'if maximum<.005 else 'failed',cases=cases,maximum_normalized_error=maximum,source_pixel_sha256={tag:sha(FOLDER/f'{tag}_Pixel.bin')for tag in ('80CFA916','80CFA91B')},
    production_shader_sha256=hashlib.sha256(expanded.encode()).hexdigest(),
    source_plate_mip_sha256=plate_mip_hashes,
    source_environment_mip_sha256=[[hashlib.sha256(v.tobytes()).hexdigest()for v in face]for face in faces],
    factory_gear_constants_sha256=hashlib.sha256(cb7.tobytes()).hexdigest(),
    source_pixel_cbuffer_sha256={tag:hashlib.sha256(np.asarray(materials[tag]['stages']['Pixel']['cbuffer'],'f4').tobytes()).hexdigest()for tag in ('80CFA916','80CFA91B')},
    source_sampler_sha256={tag:hashlib.sha256(json.dumps(materials[tag]['stages']['Pixel']['samplers'],sort_keys=True).encode()).hexdigest()for tag in ('80CFA916','80CFA91B')},
    factory_primary_detail_normal_sha256=hashlib.sha256((np.asarray(Image.open(RUN/f"source/textures/{dyes[0]['textures'][1]}.png").convert('RGBA'),np.float32)/255).tobytes()).hexdigest(),
    equation_constant_texture_cases=sum(x['source_kind']=='constant'for x in cases),equations_passed=max(x['max_normalized_error']for x in cases if x['source_kind']=='constant')<.005,
    original_texture_samples_passed=max(x['max_normalized_error']for x in cases if x['source_kind']!='constant')<.005,
    matching_square_wide_samples_passed=max(x['max_normalized_error']for x in cases if x['size']in(16,32))<.005,
    fractional_mip_compatibility='Original ANISO4 tap footprint retained; two bias-only integer mip samples explicitly blended using unmodified raw source lambda',legacy_aniso_negative_control=args.legacy_aniso_control,extended_footprints=args.extended_footprints,scope=__doc__,production_runtime_modified=not args.legacy_aniso_control,source_ps_unmodified=True,
    engineering_tolerance=.005,cube_srgb='Original source decoded mip RGBA8 -> linear float on both APIs',source_plate_mips='Original identity plates five native levels; exact mip0 content equality verified; detail normal mip0 only',
    neutral_scene_inputs=['cb8[7] white ambient','cb13[1] exposure/atmosphere one','t20.w=1 and t21=1 screen visibility one'],
    native_object_providers_verified=False,source_vs_execution_verified=False)
out=args.out;out.write_text(json.dumps(report,indent=2),encoding='utf8')
print(json.dumps(dict(status=report['status'],cases=len(cases),maximum_normalized_error=maximum)))
if maximum>=.005:raise SystemExit(1)
