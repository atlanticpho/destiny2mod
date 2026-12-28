"""Original unmodified PS80CFA91E versus the production transparent pulse."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c
import struct
import sys
from pathlib import Path
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'tools/tests'))]
import moderngl
from check_native_dye import compile_vs
from check_ntte_plate_native import NativePlateOracle
from source_motion import read,write,sha
from source_trinity_transparents import compile_layer
from source_lens_runtime import source_uv_transform
from reticle_material import evaluate

def run():
    root=_project_path(Path('E:/A1/weapons/workbench/814876685/runs/latest_20261007_814876685'));out=_project_path(ROOT/'build/weapon-visual-repair-20261008/trinity-pulse')
    out.mkdir(exist_ok=True,parents=True)
    folder=_project_path(root/'source/lens_effects/materials');tag='80CFA91E'
    material=next(m for m in read(folder/'materials.json')if m['material']==tag)
    plan=read(_project_path(root/'converted/material_plan.json'));chart=next(x for x in plan['charts']if x['part']['material']==tag)
    assets=read(_project_path(root/'converted/source_lens_assets.json'));shared=_project_path(Path(assets['shared_root']));ref=next(x for x in assets['surfaces']if x['material']==tag)
    layer,proof=compile_layer(root,chart,material,folder,shared,['probe'],source_uv_transform(plan,chart),ref,{},allow_unverified_probe=True)
    write(out/'layer.json',dict(layer=layer,proof=proof))
    ctx=moderngl.create_standalone_context(require=330);path=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_bow_forward.fsh')
    glsl=__import__('native_glsl').load(path)
    gl=ctx.program(vertex_shader='''#version150
in vec2 position;uniform vec4 InputUv;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=(position*.5+.5)*InputUv.xy+InputUv.zw;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=vec4(1);gl_Position=vec4(position,0,1);}'''.replace('#version150','#version 150'),fragment_shader=glsl)
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    white=ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4')
    for slot in range(12):
        white.use(slot)
        if f'Sampler{slot}'in gl:gl[f'Sampler{slot}']=slot
    gl['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes());gl['ProgramMode']=60;gl['FlowLod1']=layer['flow_lod'][0]
    native={20:[1,1,1,1],21:np.ones((1,1,1,4),'f4')};samplers={};textures=[]
    param=c.WinDLL('opengl32.dll').glTexParameterf;param.argtypes=[c.c_uint,c.c_uint,c.c_float]
    for texture,slot,native_slot,srgb,desc in [(layer['mask'],0,2,False,proof['samplers']['plate']['descriptor']),
            (layer['flow_textures'][0],1,26,layer['flow_srgb'][0],proof['samplers']['noise'])]:
        rgba=[np.asarray(Image.open(shared / r['asset']).convert('RGBA'),np.uint8)for r in texture['mips']]
        native[native_slot]=dict(rgba8_mips=rgba,srgb=srgb)
        samplers[1 if slot==0 else 2]=struct.pack('<4IfII6f',desc['filter'],desc['address_u'],desc['address_v'],desc['address_w'],desc['mip_bias'],desc['max_anisotropy'],1,0,0,0,0,desc['min_lod'],desc['max_lod'])
        t=ctx.texture((rgba[0].shape[1],rgba[0].shape[0]),4,rgba[0].tobytes(),dtype='f1',internal_format=0x8C43 if srgb else 0x8058)
        t.build_mipmaps(max_level=len(rgba)-1)
        for i,image in enumerate(rgba):t.write(image.tobytes(),level=i)
        t.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR);t.repeat_x=t.repeat_y=False;t.use(slot);textures.append(t)
        param(3553,34049,desc['mip_bias']if slot==0 else 0);param(3553,33082,0);param(3553,33083,len(rgba)-1);param(3553,34046,desc['max_anisotropy']if slot==0 else 1)
    vs=compile_vs('''cbuffer cb0:register(b0){float4 uv;};struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float4 w:TEXCOORD4;float4 color:TEXCOORD8;float4 p:SV_POSITION;};
Out main(float4 a:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4((p*.5+.5)*uv.xy+uv.zw,0,0);o.w=float4(0,0,-1,0);o.color=1;return o;}''')
    oracle=NativePlateOracle();pixel=(folder/f'{tag}_Pixel.bin').read_bytes();rows=[]
    try:
        for size,uv in [(128,(1,1,0,0)),(32,(1,1,0,0)),(8,(1,1,0,0)),(64,(1.1,.08,-.03,.47)),(64,(.37,.71,.13,.21))]:
            target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use();gl['InputUv']=uv
            for element,unknown,frame in [(0,0,0),(1,0,0),(2,0,0),(0,.5,0),(0,0,1),(0,1,-1)]:
                inputs={'49FCE899':[element]*4,'D9C46BC4':[unknown]*4,'D9ED22AC':[unknown]*4,'1:8:float':frame}
                cb=np.array(layer['cbuffer'],'f4')
                for k,v in proof['tfx']['outputs'].items():cb[int(k)]=evaluate(v['expression'],inputs)
                for i,v in enumerate(cb):
                    if f'Cb{i}'in gl:gl[f'Cb{i}']=v
                expected=oracle.draw(vs,pixel,np.zeros((1,1,4),'f4'),{0:np.asarray([uv],'f4')},{0:cb,8:np.ones((8,4),'f4'),12:np.zeros((15,4),'f4'),13:np.ones((2,4),'f4')},{},size=(size,size),scene_textures=native,scene_samplers=samplers)
                target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP);actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
                error=np.abs(actual-expected);rows.append(dict(size=size,uv=uv,element=element,synthetic_unknown=unknown,synthetic_frame8=frame,
                    maximum_error=float(error.max()),normalized_error=float((error/(1+np.abs(expected))).max()),native_visible=int(np.count_nonzero(expected[...,:3].max(-1)>1e-6))))
            target.release()
    finally:oracle.close();ctx.release()
    maximum=max(x['normalized_error']for x in rows);result=dict(status='passed'if maximum<.005 else'failed',engineering_tolerance=.005,cases=rows,
        max_normalized_error=maximum,source_ps_sha256=sha(pixel),production_shader_sha256=sha(glsl.encode()),unknown_channel_mapping_verified=False,
        inputs='Unmodified original PS DXBC, original RGBA8/SRGB8 mip bytes, ANISO4 plate + border21 noise, unit ambient/exposure/visibility')
    write(out/'gpu.json',result);print(result['status'],maximum)

if __name__=='__main__':run()

