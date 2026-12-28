"""Compare the scanned hologram GLSL against its unmodified original PS."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import sys,struct
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
sys.path.insert(0,str(_project_path(ROOT/'tools/tests')))
import moderngl
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from source_motion import read,write
from reticle_material import evaluate


def run():
    root=_project_path(Path('E:/A1/weapons/workbench/1392919471/runs/latest_20261006_1392919471'))
    layer=read(_project_path(root/'converted/source_lens_runtime.json'))['layers'][0]
    shared=_project_path(Path(read(root/'converted/source_lens_assets.json')['shared_root']))
    size=128;ctx=moderngl.create_standalone_context(require=330)
    vertex='''#version 150
in vec2 position;uniform vec4 InputColor;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=position*.5+.5;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=InputColor*2.0-1.0;gl_Position=vec4(position,0,1);}'''
    gl=ctx.program(vertex_shader=vertex,fragment_shader=__import__('native_glsl').load(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh')))
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use()
    fallback=ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4')
    for i in range(11):fallback.use(i);gl[f'Sampler{i}']=i
    native={15:[1,1,1,1],20:[1,1,1,1],21:np.ones((1,1,1,4),'f4')}
    textures=[]
    for i,ref in enumerate(layer['flow_textures']):
        rgba=[np.asarray(Image.open(shared/r['asset']).convert('RGBA'),np.float32)/255 for r in ref.get('mips',[ref])]
        t=ctx.texture((rgba[0].shape[1],rgba[0].shape[0]),4,rgba[0].tobytes(),dtype='f4')
        if len(rgba)>1:
            t.build_mipmaps(max_level=len(rgba)-1)
            for level,v in enumerate(rgba):t.write(v.tobytes(),level=level)
        t.use(i+1);textures.append(t)
        if layer['flow_srgb'][i]:
            for v in rgba:v[...,:3]=np.where(v[...,:3]<=.04045,v[...,:3]/12.92,((v[...,:3]+.055)/1.055)**2.4)
        native[i+4]={'native_mips':rgba}
        gl[f'FlowLod{i+1}']=layer.get('flow_lod',[[0,0,0,0]]*3)[i]
    gl['ProgramMode']=33;gl['Srgb']=(0,0);gl['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes())
    gl['FlowSrgb']=tuple(int(v) for v in layer['flow_srgb']);gl['FlowBorder']=(0,0,0)
    for i,wrap in enumerate(layer['flow_wrap']):gl[f'FlowWrap{i+1}']=tuple(int(v) for v in wrap)
    vs=compile_vs('''cbuffer cb0:register(b0){float4 color;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float4 world:TEXCOORD4;float4 c:TEXCOORD8;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4(p*.5+.5,0,0);o.world=float4(0,0,-1,0);o.c=color;return o;}''')
    ps=(_project_path(root/'source/lens_effects/materials/80D00D86_Pixel.bin')).read_bytes()
    oracle=Oracle();cb12=np.zeros((15,4),'f4');cb13=np.ones((2,4),'f4')
    wrap=layer['flow_wrap'][0];lod=layer.get('flow_lod',[[0,0,0,0]])[0];sampler=struct.pack('<4IfII6f',21,1 if wrap[0] else 3,1 if wrap[1] else 3,3,lod[0],1,1,0,0,0,0,lod[1],16 if lod[2]>0 else 0)
    rows=[]
    for color in [(0,1,0,1),(1,0,0,1),(.5019608,.5019608,.5019608,1)]:
        gl['InputColor']=color
        for time in [0,.63,3.]:
            cb=np.asarray(layer['cbuffer'],'f4').copy()
            for k,v in layer['dynamic_constants'].items():cb[int(k)]=v[0]
            for k,e in layer.get('time_constants',{}).items():cb[int(k)]=evaluate(e,{'1:0:float':time,'1:1:float':time})
            for i,c in enumerate(cb):
                if f'Cb{i}' in gl:gl[f'Cb{i}']=c
            expected=oracle.draw(vs,ps,np.zeros((1,1,4),'f4'),{0:np.asarray([color],'f4')},{0:cb,12:cb12,13:cb13},{},size=(size,size),scene_textures=native,scene_samplers={3:sampler})
            target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
            actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
            delta=abs(expected-actual);rows.append(dict(color=color,time=time,max_error=float(delta.max()),mean_error=float(delta.mean()),native_peak=float(expected.max()),native_visible=int(np.count_nonzero(np.max(expected[...,:3],axis=-1)>1e-6))))
    oracle.close()
    out=_project_path(ROOT/'build/requested-weapons-20261006/catalog/scan-native-ps.json');write(out,dict(cases=rows,scope=__doc__))
    print(rows)
if __name__=='__main__':run()
