"""Unmodified original cooldown DXBC versus the complete shipped variant 56.

Original RGBA8/SRGB8 mip bytes, the production shader include expansion and
source trilinear sampler are consumed. Native scene inputs are the declared MC
neutral exposure/atmosphere/volume adapter; independent full PS scene cases are
recorded by check_divinity_cooldown_gpu.py. Native parent handles are not claimed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys,struct
from pathlib import Path
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'tools/tests'))]
import moderngl
from check_native_dye import compile_vs
from check_ntte_plate_native import NativePlateOracle
from source_motion import read,write,sha
from reticle_material import decode,evaluate
from native_glsl import load

def run():
    root=_project_path(Path('E:/A1/weapons/workbench/4103414242/runs/latest_20261007_4103414242'))
    output=_project_path(ROOT/'build/weapon-visual-repair-20261008/divinity-scope-native');output.mkdir(parents=True,exist_ok=True)
    folder=_project_path(root/'source/lens_effects/materials');tag='80CFFE7E'
    material=next(m for m in read(folder/'materials.json')if m['material']==tag);stage=material['stages']['Pixel']
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    profile=read(_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native/weapon_4103414242_lens.json'))
    layer=next(l for l in profile['layers']if l['gear_variant']==56)
    shared=_project_path(Path(read(root/'converted/source_lens_assets.json')['shared_root']))
    production=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_bow_forward.fsh');expanded=load(production)
    ctx=moderngl.create_standalone_context(require=330)
    gl=ctx.program(vertex_shader='''#version 150
in vec2 position;uniform vec4 InputUv;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=(position*.5+.5)*InputUv.xy+InputUv.zw;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=vec4(1,0,0,1);gl_Position=vec4(position,0,1);}''',fragment_shader=expanded)
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    fallback=ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4')
    for i in range(12):
        fallback.use(i)
        if f'Sampler{i}'in gl:gl[f'Sampler{i}']=i
    if 'CameraToWorld'in gl:gl['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes())
    gl['ProgramMode']=63
    if 'SourceGain'in gl:gl['SourceGain']=1
    native={15:[1,1,1,1],20:[1,1,1,1],21:np.zeros((1,1,1,4),'f4')};textures=[];mip_proof=[]
    for j,(resource,srgb,wrap,lod)in enumerate(zip(layer['flow_textures'],layer['flow_srgb'],layer['flow_wrap'],layer['flow_lod'])):
        rgba=[np.asarray(Image.open(shared/r['asset']).convert('RGBA'),np.uint8)for r in resource['mips']]
        native[j+4]=dict(rgba8_mips=rgba,srgb=srgb)
        texture=ctx.texture((rgba[0].shape[1],rgba[0].shape[0]),4,rgba[0].tobytes(),dtype='f1',internal_format=0x8C43 if srgb else 0x8058)
        texture.build_mipmaps(max_level=len(rgba)-1)
        for level,image in enumerate(rgba):
            texture.write(image.tobytes(),level=level);mip_proof.append(dict(slot=j+4,mip=level,rgba_sha256=sha(image.tobytes())))
        texture.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR);texture.repeat_x=wrap[0];texture.repeat_y=wrap[1];texture.use(j+1);textures.append(texture)
        gl[f'FlowLod{j+1}']=lod;gl[f'FlowWrap{j+1}']=tuple(int(v)for v in wrap)
    if 'FlowSrgb'in gl:gl['FlowSrgb']=tuple(int(v)for v in layer['flow_srgb'])
    bindings={b['encoded_target']-32:b['expression']['index']for b in vm['bindings']if b['kind']=='sampler'}
    descriptor=next(s for s in stage['samplers']if s['index']==bindings[3])
    sampler=struct.pack('<4IfII6f',descriptor['filter'],descriptor['address_u'],descriptor['address_v'],descriptor['address_w'],descriptor['mip_bias'],descriptor['max_anisotropy'],1,0,0,0,0,descriptor['min_lod'],descriptor['max_lod'])
    vs=compile_vs('''cbuffer cb4:register(b4){float4 uv;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float4 w:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 a:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4((p*.5+.5)*uv.xy+uv.zw,0,0);o.w=float4(0,0,-1,0);return o;}''')
    oracle=NativePlateOracle();pixel=(folder/f'{tag}_Pixel.bin').read_bytes();cases=[]
    try:
        for size,uv in [(128,(1,1,0,0)),(32,(1,1,0,0)),(8,(1.4,1.6,-.17,-.31)),(64,(.37,.51,.13,.21)),(64,(.071,.043,.47,.53))]:
            target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use();gl['InputUv']=uv
            for cooldown in (0,.1,.4,.7,1):
                for seconds in (0,.17,2.5,17):
                    cb=np.asarray(stage['cbuffer'],'f4');inputs={'1BB3068B':[cooldown]*4,'1:0:float':seconds,'1:1:float':seconds,'global_channel:25':[0.]*4}
                    for slot,output_row in vm['outputs'].items():cb[int(slot)]=evaluate(output_row['expression'],inputs)
                    for i,value in enumerate(cb):
                        if f'Cb{i}'in gl:gl[f'Cb{i}']=value
                    source=oracle.draw(vs,pixel,np.zeros((1,1,4),'f4'),{4:np.asarray([uv],'f4')},{0:cb,12:np.zeros((15,4),'f4'),13:np.ones((2,4),'f4')},{},size=(size,size),scene_textures=native,scene_samplers={3:sampler})
                    target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP);actual=np.frombuffer(target.read(components=4,dtype='f4'),'f4').reshape(size,size,4)
                    delta=np.abs(source-actual);normalized=delta/(1+np.abs(source))
                    cases.append(dict(size=size,uv=uv,cooldown=cooldown,time=seconds,max_error=float(delta.max()),max_normalized_error=float(normalized.max()),nonzero_pixels=int(np.count_nonzero(source[...,:3].max(-1)>1e-6))))
            target.release()
    finally:oracle.close();ctx.release()
    maximum=max(c['max_normalized_error']for c in cases);result=dict(status='passed'if maximum<.005 and sum(c['nonzero_pixels']for c in cases)>0 else'failed',
        engineering_tolerance=.005,source_ps_unmodified=True,production_shader_expanded_sha256=sha(expanded.encode()),production_shader=str(production),source_pixel_sha256=sha(pixel),source_vertex_sha256=sha((folder/f'{tag}_Vertex.bin').read_bytes()),
        source_pixel_cbuffer_sha256=sha(np.asarray(stage['cbuffer'],'f4').tobytes()),source_sampler_sha256=sha(__import__('json').dumps(descriptor,sort_keys=True).encode()),
        source_mip_rgba8_sha256=mip_proof,source_rgba8_srgb8_native_mips=True,production_variant=56,cases=cases,max_normalized_error=maximum,
        original_scene_adapter='MC neutral exposure=1 atmosphere=1 volume=0; actual MC scene depth/fog handled separately',native_handles_recovered=False,native_cross_object_order_verified=False)
    write(output/'80CFFE7E-production-ps-gpu.json',result);print(result['status'],len(cases),maximum)
    if result['status']!='passed':raise SystemExit(1)
    return result

if __name__=='__main__':run()
