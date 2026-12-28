"""Compare all special opaque material MRTs with unmodified source DXBC.

Lighting is the explicit MC adapter, tested separately from source GBuffer values.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import sys, struct
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'tools/tests'))]
import moderngl
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from source_motion import read,write
from native_glsl import load

def run():
    size=64;ctx=moderngl.create_standalone_context(require=330);oracle=Oracle()
    vertex='''#version 150
in vec2 position;uniform vec4 InputTangent;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=position*.5+.5;viewPosition=vec3(.15,.12,-1);viewNormal=vec3(0,0,1);vertexTangent=InputTangent;gl_Position=vec4(position,0,1);}'''
    gl=ctx.program(vertex_shader=vertex,fragment_shader=load(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh')))
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use()
    vs=compile_vs('''struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;float4 c:TEXCOORD5;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4(p*.5+.5,0,0);o.world=float3(.15,.12,-1);o.c=float4(1,.5,.5,1);return o;}''')
    rows=[];lighting=[]
    for h in [370712896,2399110176,4230965989]:
        root=_project_path(Path(f'E:/A1/weapons/workbench/{h}/runs/latest_20261006_{h}'))
        profile=read(_project_path(root/'converted/source_lens_runtime.json'));shared=_project_path(Path(read(root/'converted/source_lens_assets.json')['shared_root']))
        for layer in profile['layers']:
            if not layer.get('source_opaque'):continue
            variant=layer['gear_variant'];textures=[]
            def bind(slot,pixels):
                a=np.asarray(pixels,'f4');a=a if a.ndim==3 else a.reshape(1,1,4)
                t=ctx.texture((a.shape[1],a.shape[0]),4,a.tobytes(),dtype='f4');t.use(slot);textures.append(t)
                gl[f'Sampler{slot}']=slot
                return a
            for i in range(12):bind(i,[1,1,1,1])
            albedo=np.array([.1,.32,.4,.9],'f4');aux=np.array([.37,.43,.61,1],'f4');normal=np.array([.55,.43,.35,1],'f4');cube=np.array([.13,.22,.31,1],'f4')
            native={4:bind(0,albedo)}
            if layer['mask_srgb']:native[4]=np.where(native[4]<=.04045,native[4]/12.92,((native[4]+.055)/1.055)**2.4);native[4][...,3]=albedo[3]
            if variant in (32,34):
                for i,a in enumerate([albedo,aux,normal]):
                    native[i+4]=bind(i+1,a).copy()
                    if layer['flow_srgb'][i]:native[i+4][...,:3]=np.where(native[i+4][...,:3]<=.04045,native[i+4][...,:3]/12.92,((native[i+4][...,:3]+.055)/1.055)**2.4)
                gl['FlowSrgb']=tuple(float(v) for v in layer['flow_srgb'])
            if variant==35:
                # A smooth, varying source input tests height derivatives and shot smoothness.
                y,x=np.mgrid[:size,:size];height=np.stack([.12+.8*x/(size-1),.5+.1*y/(size-1),np.ones_like(x)*.4,np.ones_like(x)],-1).astype('f4')
                native[6]=bind(9,height)
                native[5]=np.tile(cube,(6,1,1,1))
                for i in range(1,7):bind(i,cube)
            gl['ProgramMode']=float(7+variant);gl['Srgb']=(float(layer['mask_srgb']),float(layer['cube_srgb']))
            gl['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes());gl['NativeLightTransform'].write(np.eye(4,dtype='f4').tobytes())
            gl['InputTangent']=(1,0,0,1);gl['NativeLightUv']=(.5,.5)
            gl['Light0_Direction']=(.2,1,-.7);gl['Light1_Direction']=(-.2,1,.7)
            gl['FlowBorder']=(0,0,0);gl['CubeLod']=(0,0,0,0)
            for i in range(1,4):gl[f'FlowWrap{i}']=(0,0);gl[f'FlowLod{i}']=(0,0,0,0)
            native_cb=np.asarray(layer['cbuffer'],'f4').copy()
            for k,curve in layer['dynamic_constants'].items():native_cb[int(k)]=curve[0]
            # Compare shader math with the same exported CB, independently of VM evaluation.
            cases=[('source',native_cb)]
            if variant==35:
                shot=native_cb.copy();shot[58,1]=.25 if native_cb[58,1]>1 else 2.5;cases.append(('alternate_original_shot_cb58',shot))
            sampler=struct.pack('<4IfII6f',21,3,3,3,0,1,1,0,0,0,0,0,0)
            rendered=[]
            for name,cb in cases:
                for i,c in enumerate(cb):
                    if f'Cb{i}' in gl:gl[f'Cb{i}']=c
                expected=oracle.draw(vs,(_project_path(root/f'source/lens_effects/materials/{layer["material"]}_Pixel.bin')).read_bytes(),np.zeros((1,1,4),'f4'),{}, {0:cb,12:np.zeros((15,4),'f4')},{},size=(size,size),scene_textures=native,scene_samplers={1:sampler,2:sampler},render_targets=4)
                for mrt in range(3):
                    gl['SourceGbufferAudit']=float(mrt+1);target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                    actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
                    delta=abs(expected[mrt]-actual)
                    rows.append(dict(material=layer['material'],variant=variant,case=name,mrt=mrt,max_error=float(delta.max()),mean_error=float(delta.mean()),native_peak=float(expected[mrt].max())))
                gl['SourceGbufferAudit']=0.;target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                rendered.append(np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4).copy())
            if len(rendered)==2:lighting.append(dict(material=layer['material'],pixels_changed=int(np.count_nonzero(np.max(abs(rendered[0]-rendered[1]),axis=-1)>1e-6)),max_change=float(abs(rendered[0]-rendered[1]).max())))
            for t in textures:t.release()
    oracle.close();write(_project_path(ROOT/'build/requested-weapons-20261006/catalog/special-opaque-mrt.json'),dict(scope=__doc__,cases=rows,mc_lighting=lighting))
    for row in rows:print(row)
    print(lighting)
    assert max(r['max_error'] for r in rows if r['mrt']>0)<1e-5, 'Source GBuffer normal/material mismatch'
    assert max(r['max_error'] for r in rows if r['mrt']==0)<.006, 'Source albedo mismatch'
    # Hardware D3D bilinear uses finite subtexel weights; the steep source Fresnel
    # magnifies the <1e-5 height-normal difference on this gradient fixture.
    assert all(r['pixels_changed']>0 for r in lighting),'Source smoothness not visible'

if __name__=='__main__':run()
