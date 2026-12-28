"""Native PS48/49 bytecode against production GLSL; scene inputs are explicit.

48 uses actual original two textures and their mip chains. 49 isolates the
shared normal/reflection/channel equations with explicit linear RGBA inputs;
native UV1 detail-normal baking is the existing separately tested Gear path.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c
import struct
import os
import sys
from pathlib import Path
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'tools/tests'))]
import moderngl
from native_d3d_oracle import Oracle,call,check,P,U,L,Initial
from check_native_dye import compile_vs
from source_motion import read,write,sha
from reticle_material import evaluate


from check_ntte_plate_native import NativePlateOracle

class CubeOracle(NativePlateOracle):
    def texture(self,values):
        if not isinstance(values,dict) or 'cube_faces' not in values:return super().texture(values)
        faces=np.ascontiguousarray(values['cube_faces'],dtype=np.float32);_,h,w,_=faces.shape
        desc=(U*11)(w,h,1,6,2,1,0,0,8,0,4)
        initial=(Initial*6)(*[Initial(f.ctypes.data,w*16,f.nbytes) for f in faces])
        texture=P();check(call(self.device,5,L,P,c.POINTER(Initial),c.POINTER(P))(desc,initial,c.byref(texture)))
        self.objects.append(texture);view=P();srv=(U*6)(2,9,0,1,0,0)
        check(call(self.device,7,L,P,P,c.POINTER(P))(texture,srv,c.byref(view)))
        self.objects.append(view);return view


def run(root,staged,out,variant_only=None):
    root=_project_path(Path(root));shared=_project_path(Path(read(root/'converted/source_lens_assets.json')['shared_root']))
    folder=_project_path(root/'source/lens_effects/materials');materials={m['material']:m for m in read(folder/'materials.json')}
    ctx=moderngl.create_standalone_context(require=330)
    parameter=c.WinDLL('opengl32.dll').glTexParameterf
    parameter.argtypes=[c.c_uint,c.c_uint,c.c_float];parameter.restype=None
    vs='''#version 150
in vec2 position;uniform vec4 UV;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=(position*.5+.5)*UV.xy+UV.zw;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=vec4(1,0,0,1);gl_Position=vec4(position,0,1);}'''
    production=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_bow_forward.fsh')
    gl=ctx.program(vertex_shader=vs,fragment_shader=__import__('native_glsl').load(production))
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    native_vs=compile_vs('''cbuffer cb0:register(b0){float4 uv;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4((p*.5+.5)*uv.xy+uv.zw,0,0);o.world=float3(0,0,-1);return o;}''')
    textures=[];oracle=CubeOracle();cases=[]
    try:
        for record in read(staged):
            layer=record['layer'];proof=record['proof'];variant=layer['gear_variant'];tag=layer['material']
            if variant_only is not None and variant != variant_only:continue
            gl['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes());gl['ProgramMode']=7+variant
            native={15:[1,1,1,1],20:[1,1,1,1],21:np.ones((1,1,1,4),'f4')};samplers={}
            for i in range(12):
                value=[.18,.35,.67,.83] if i==0 else [.5,.5,1,1] if i==7 else [.13,.61,.27,.05] if i==8 else [.25,.4,.6,1]
                tex=ctx.texture((1,1),4,np.array(value,'f4').tobytes(),dtype='f4');tex.use(i);textures.append(tex)
                if f'Sampler{i}' in gl:gl[f'Sampler{i}']=i
            gl['Srgb']=(0,0);gl['FlowSrgb']=(0,0,0);gl['FlowWrap1']=(0,0);gl['CubeLod']=(0,0,0,0)
            if variant==48:
                for field,unit,slot in [('mask',0,4),('gstack',8,5)]:
                    ref=layer[field];srgb=layer[field+'_srgb'];mips=[np.asarray(Image.open(shared/m['asset']).convert('RGBA'),np.uint8) for m in ref['mips']]
                    if os.environ.get('D2_OPTICS_FLOAT'):
                        mips=[v.astype('f4')/255 for v in mips]
                        if srgb:
                            for v in mips:v[...,:3]=np.where(v[...,:3]<=.04045,v[...,:3]/12.92,((v[...,:3]+.055)/1.055)**2.4)
                    texture=ctx.texture((mips[0].shape[1],mips[0].shape[0]),4,mips[0].tobytes(),dtype='f4' if os.environ.get('D2_OPTICS_FLOAT') else 'f1',internal_format=0x8814 if os.environ.get('D2_OPTICS_FLOAT') else 0x8C43 if srgb else 0x8058);texture.build_mipmaps(max_level=len(mips)-1)
                    for i,mip in enumerate(mips):texture.write(mip.tobytes(),level=i)
                    texture.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR)
                    texture.repeat_x=True;texture.repeat_y=True;texture.use(unit);textures.append(texture)
                    # sourceLinearMip applies the original sampler bias once.
                    parameter(3553,34049,0);parameter(3553,33082,0);parameter(3553,33083,0 if os.environ.get('D2_OPTICS_LOD0') else len(mips)-1);parameter(3553,34046,1)
                    native[slot]=dict(native_mips=mips) if os.environ.get('D2_OPTICS_FLOAT') else dict(rgba8_mips=mips,srgb=srgb)
                    descriptor=proof['samplers'][field]['descriptor']
                    samplers[3]=struct.pack('<4IfII6f',descriptor['filter'],descriptor['address_u'],descriptor['address_v'],descriptor['address_w'],descriptor['mip_bias'],1,1,0,0,0,0,descriptor['min_lod'],0 if os.environ.get('D2_OPTICS_LOD0') else descriptor['max_lod'])
                gl['Srgb']=(int(layer['mask_srgb']),0);gl['FlowSrgb']=(0,0,int(layer['gstack_srgb']))
                gl['FlowWrap1']=tuple(int(v) for v in layer['pattern_wrap']);gl['MaskLod']=layer['mask_lod'];gl['AuxLod']=layer['gstack_lod']
            else:
                native.update({0:[.18,.35,.67,.83],1:[.5,.5,1,1],2:[.13,.61,.27,.05],5:[.5,.5,0,0],7:[.5,.5,0,0],9:[.5,.5,0,0],26:dict(cube_faces=np.tile([.25,.4,.6,1],(6,1,1,1)))})
                samplers[5]=samplers[6]=struct.pack('<4IfII6f',21,3,3,3,0,1,1,0,0,0,0,0,0)
            for size,uv in [(32,(1,1,0,0)),(64,(.37,.71,.1,.2)),(16,(1.2,1.4,-.1,-.2))]:
                target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use();gl['UV']=uv
                for aim,time,ammo in [(0,0,0),(.5,.37,1),(1,1.23,1),(1,2.17,3)]:
                    cb=np.array(layer['cbuffer'],'f4');inputs={'79FD498A':[aim]*4,'32CC5402':[ammo]*4,'9F7F13A9':[1]*4,'64590948':[1]*4,'1:0:float':time,'1:1:float':time}
                    for key,curve in layer['dynamic_constants'].items():cb[int(key)]=curve[round(aim*1000)]
                    for name in ('object_constants','time_constants'):
                        for key,expression in layer.get(name,{}).items():cb[int(key)]=evaluate(expression,inputs)
                    if variant==48 and os.environ.get('D2_OPTICS_NO_DISTORT'):cb[16,0]=0
                    for i,value in enumerate(cb):
                        if f'Cb{i}' in gl:gl[f'Cb{i}']=value
                    constants={0:cb[:29 if variant==48 else 20],7:np.zeros((63,4),'f4'),8:np.ones((8,4),'f4'),12:np.zeros((15,4),'f4'),13:np.ones((2,4),'f4')}
                    expected=oracle.draw(native_vs,(folder/f'{tag}_Pixel.bin').read_bytes(),np.zeros((1,1,4),'f4'),{0:np.array([uv],'f4')},constants,{},size=(size,size),scene_textures=native,scene_samplers=samplers)
                    target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                    actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
                    if not np.isfinite(actual).all() or not np.isfinite(expected).all():raise AssertionError('Nonfinite original optical response')
                    error=np.abs(actual-expected)
                    if variant==48 and size==64 and ammo==1 and aim==1:
                        np.savez(_project_path(Path(out)).with_suffix('.npz'),actual=actual,expected=expected,cb=cb)
                    cases.append(dict(variant=variant,material=tag,aim=aim,time=time,ammo=ammo,size=size,
                        mean_error=float(error.mean()),p99_normalized=float(np.quantile(error/(1+np.abs(expected)),.99)), max_error=float(error.max()),normalized_max=float((error/(1+np.abs(expected))).max()),native_peak=float(expected.max()),visible_pixels=int(np.any(expected[...,:3]>1e-6,axis=-1).sum())))
                target.release()
    finally:oracle.close();ctx.release()
    maximum=max(v['normalized_max'] for v in cases)
    result=dict(status='passed' if maximum<.005 else 'failed',cases=cases,maximum_normalized_error=maximum,scope=__doc__,production_shader=str(production),production_shader_sha256=sha(__import__('native_glsl').load(production).encode()),production_wrapper_sha256=sha(production.read_bytes()))
    write(out,result);print(result['status'],len(cases),maximum)
    assert maximum<.005
    assert all(any(c['variant']==v and c['visible_pixels']>0 for c in cases) for v in ([variant_only] if variant_only else [48,49]))
    return result


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('--root',required=True);p.add_argument('--staged',required=True);p.add_argument('--out',required=True);p.add_argument('--variant',type=int);a=p.parse_args();run(a.root,a.staged,a.out,a.variant)
