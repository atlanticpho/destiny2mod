"""Original projectile DXBC versus the shipped world shader (neutral scene)."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys,json,struct
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
import moderngl
from source_motion import read,write

def main():
    folder=_project_path(Path('E:/A1/weapons/workbench/2399110176/runs/latest_20261006_2399110176/source/projectile_effects'))
    profile=read(folder.parent.parent/'converted/source_projectile_effects.json')
    vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};
struct O {float4 a:TEXCOORD0;float3 b:TEXCOORD1;float q:TEXCOORD7;float4 c:TEXCOORD2;float4 d:TEXCOORD3;float4 e:TEXCOORD4;float4 f:TEXCOORD5;float4 g:TEXCOORD6;float4 p:SV_POSITION;};
O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p,0,1);o.a=C[0];o.b=0;o.q=C[1].x;o.c=0;o.d=C[2];o.e=C[3];o.f=C[4];o.g=C[5];return o;}''')
    ctx=moderngl.create_standalone_context(require=330)
    frag=(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_projectile_effect.fsh')).read_text().replace('#version 150','#version 330')
    program=ctx.program(vertex_shader='''#version 330
in vec2 p;uniform vec2 UV;uniform float Visible;out vec2 texCoord;out float visibility;out vec3 sourceViewVector;void main(){gl_Position=vec4(p,0,1);texCoord=UV;visibility=Visible;sourceViewVector=vec3(0,0,1);}''',fragment_shader=frag)
    vbo=ctx.buffer(np.array([[-1,-1],[1,-1],[-1,1],[1,1]],np.float32));vao=ctx.simple_vertex_array(program,vbo,'p')
    target=ctx.texture((4,4),4,dtype='f4');fb=ctx.framebuffer([target]);fb.use()
    oracle=Oracle();results=[]
    sampler=struct.pack('<4IfII6f',21,1,1,1,0,1,1,0,0,0,0,0,0)
    inputs={0:[.4,.3,.2,1],1:[.25,.8,.1,1],2:[.6,.3,.2,1]}
    for slot,name in enumerate(['Sampler0','SourceMask','SourceShape']):
        tex=ctx.texture((1,1),4,np.array(inputs[slot],np.float32).tobytes(),dtype='f4');tex.use(slot);program[name]=slot
    for layer in profile['layers']:
        mode=layer['mode'];mat=next(m for m in read(folder/'materials/materials.json') if m['material']==layer['material']);cb=np.array(mat['stages']['Pixel']['cbuffer'],np.float32)
        for s in [layer['variants'][i]['samples'][j] for i,j in [(0,0),(2,12),(5,32),(7,54)]]:
            uv=[.4,.6] if mode==1 else [2,.6];vis=.7
            values=np.zeros((8,4),np.float32);values[0]=[*uv,vis,0];values[1,0]=s[6];values[2]=s[10:14];values[3]=[*s[3:6],uv[0]]
            if mode==1:values[5]=[s[9],0,s[8],s[7]];cb[11,:3]=s[3:6]
            else:values[5]=[s[9],0,s[8],s[7]];cb[9]=s[16:20]
            cb8=np.zeros((8,4),np.float32);cb8[7,:3]=1
            cb13=np.zeros((2,4),np.float32);cb13[1,[0,3]]=1
            native=oracle.draw(vs,(folder/'materials'/f"{layer['material']}_Pixel.bin").read_bytes(),np.zeros((1,1,4),np.float32),{4:values},
                {0:cb,4:values,8:cb8,2:np.array([[.000001,0,0,0]],np.float32),12:np.zeros((13,4),np.float32),13:cb13},{},size=(4,4),scene_textures={**inputs,10:[0,0,0,0],11:[0,0,0,0],13:[0,0,0,0],20:[0,0,0,0]},scene_samplers={1:sampler,2:sampler,3:sampler})[2,2]
            program['Mode']=mode;program['MaskExponent']=layer['mask_exponent'];program['UV']=uv;program['Visible']=vis;program['Tint']=s[3:6];program['Control']=[s[6],s[7],s[8],s[9]];program['UVTransform']=s[10:14];program['MaskTransform']=s[16:20]
            fb.clear();vao.render(moderngl.TRIANGLE_STRIP);actual=np.frombuffer(target.read(),np.float32).reshape(4,4,4)[2,2]
            error=float(abs(native-actual).max());results.append(dict(mode=mode,particle=layer['particle'],age=s[0],native=native.tolist(),actual=actual.tolist(),max_error=error))
    oracle.close();ctx.release();maximum=max(x['max_error'] for x in results)
    out=dict(status='passed' if maximum<2e-4 else 'failed',cases=results,max_error=maximum,scope='original unmodified projectile Pixel DXBC versus production GLSL; linear constant texture samples and neutral native atmosphere/soft-depth; excludes MC geometry/emitter-rate parity')
    write(_project_path(ROOT/'build/weapon-followup-20261007/eyes/projectile-gpu.json'),out);print(out['status'],len(results),maximum)
    if maximum>=2e-4:raise SystemExit(1)
if __name__=='__main__':main()
