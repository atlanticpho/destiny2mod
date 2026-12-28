"""Actual latest source PS DXBC versus production direct-world trace GLSL.

Source exposure/ambient/atmosphere and far soft depth are explicit neutral
inputs in both pipelines. This verifies pixel math, source textures/mips and
curve bindings, separately from original emission/conditional dispatch.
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
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from source_motion import read,write,sha
from native_glsl import load
from check_beam_outer_gpu import Inputs
from particle_curves import decode
import moderngl

class UniformInputs(Inputs):
    def evaluate(self,n):
        if n['op']=='splice':
            a=self.evaluate(n['args'][0]).copy();b=self.evaluate(n['args'][1])
            for i,c in enumerate(n['components']):a[c]=b[i]
            return a
        return super().evaluate(n)

def main():
    ctx=moderngl.create_standalone_context(require=330)
    gl=ctx.program(vertex_shader='''#version 150
in vec2 position;uniform vec2 UV;out vec2 texCoord;out vec4 tint;
void main(){texCoord=UV;tint=vec4(1);gl_Position=vec4(position,0,1);}''',fragment_shader=load(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_world_effect.fsh')))
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position');fbo=ctx.simple_framebuffer((4,4),components=4,dtype='f4');fbo.use();gl['Sampler0']=0
    round_vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};struct O{float4 a:TEXCOORD0;float3 b:TEXCOORD1;float p:TEXCOORD4;float4 c:TEXCOORD2;float4 d:TEXCOORD3;float4 pos:SV_POSITION;};O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;o.pos=float4(float2((float)(id&1)*2-1,(float)(id>>1)*2-1),0,1);o.a=C[0];o.b=C[1].xyz;o.p=C[1].w;o.c=C[2];o.d=C[3];return o;}''')
    needle_vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};struct O{float4 a:TEXCOORD0;float4 b:TEXCOORD1;float4 c:TEXCOORD2;float4 d:TEXCOORD3;float4 pos:SV_POSITION;};O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;o.pos=float4(float2((float)(id&1)*2-1,(float)(id>>1)*2-1),0,1);o.a=C[0];o.b=C[1];o.c=C[2];o.d=C[3];return o;}''')
    sampler=struct.pack('<4IfII6f',21,1,1,1,-.5,1,1,0,0,0,0,0,8);cb8=np.zeros((8,4),'f4');cb8[7,:3]=1;cb13=np.zeros((2,4),'f4');cb13[1,[0,3]]=1
    oracle=Oracle();rows=[];nonzero={}
    try:
        for ident in ['4103414242','1363238943']:
            run=_project_path(Path(f'E:/A1/weapons/workbench/{ident}/runs/latest_20261007_{ident}'));profile=read(run/f'converted/first_person/native/weapon_{ident}_muzzle_flash.json')
            mats={x['material']:x for x in read(run/'source/fire_effects/materials/materials.json')}
            for layer in profile['layers']:
                mode=layer.get('trace_flash_mode',0)
                if mode not in (1,2,3):continue
                mat=mats[layer['material']];cb=np.array(mat['stages']['Pixel']['cbuffer'],'f4');texture=layer['texture'];images=[]
                for mip in texture['mips']:images.append(np.asarray(Image.open(_project_path(Path('E:/A1/weapons/workbench/_shared'))/mip['asset']).convert('RGBA'),dtype='f4')/255)
                for texture_kind in ['constant-mask','native-mips']:
                    h,w,_=images[0].shape;t=ctx.texture((w,h),4,images[0].tobytes(),dtype='f4')
                    t.build_mipmaps(0,len(images)-1)
                    for level,img in enumerate(images[1:],1):t.write(img.tobytes(),level=level)
                    t.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR);t.repeat_x=t.repeat_y=True;t.use(0);key=f'{ident}/{layer["node"]}/{texture_kind}';nonzero[key]=0
                    for ai,vi,age in [(0,0,0),(5,2,10),(10,5,32),(0,7,55)]:
                        track=layer['aim_steps'][ai][vi]
                        for point in track.get('trace_points',[track]):
                            sample=np.array(point['samples'][age],'f4')
                            for uv,mask in [([.2,.3],[.2,.4,.7,.3]),([.5,.5],[.5,.2,.9,.8]),([.73,.61],[.9,.7,.1,1.])]:
                                inputs={'native_mips':images}
                                if texture_kind=='constant-mask':
                                    inputs=np.array(mask,'f4').reshape(1,1,4);t.release();t=ctx.texture((1,1),4,inputs.tobytes(),dtype='f4');t.use(0)
                                interp=np.zeros((8,4),'f4');interp[0]=[*uv,sample[12],0];interp[2]=[0,0,1,0]
                                if mode==1:interp[1,3]=sample[6];interp[3]=[sample[11],sample[10],sample[1],sample[8]]
                                elif mode==2:interp[3]=[*sample[3:6],sample[6]]
                                else:
                                    interp[1,3]=sample[8];interp[3]=[*sample[3:6],sample[1]]
                                    original=decode((run/f'source/fire_effects/raw/{layer["program"]}.bin').read_bytes())
                                    noise=UniformInputs(original,dict(clock=age*.37)).evaluate(layer['trace_noise_uniforms'][vi]);cb[9]=noise;cb[13,1]=sample[7];gl['SourceTraceNoise']=noise
                                native=oracle.draw(round_vs if mode in (1,3) else needle_vs,(run/f'source/fire_effects/materials/{layer["material"]}_Pixel.bin').read_bytes(),np.zeros((1,1,4),'f4'),{4:interp},{0:cb,2:np.array([[.000001,0,0,0]],'f4'),8:cb8,12:np.zeros((13,4),'f4'),13:cb13},{},size=(4,4),scene_textures={0:inputs,10:[0,0,0,0],20:[0,0,0,1],21:np.zeros((1,1,1,4),'f4')},scene_samplers={1:sampler,2:sampler})[2,2]
                                gl['UV']=uv;gl['SourceTraceMode']=mode;gl['SourceTint']=sample[3:6];gl['SourceControl']=[*sample[6:9],sample[12]];gl['SourceTraceFlips']=sample[10:12]
                                fbo.clear();vao.render(moderngl.TRIANGLE_STRIP);actual=np.frombuffer(fbo.read(components=4,dtype='f4'),'f4').reshape(4,4,4)[2,2];nonzero[key]+=int(max(actual[:3])>1e-6)
                                rows.append(dict(weapon=ident,node=layer['node'],material=layer['material'],mode=mode,textures=texture_kind,aim=ai/10,variation=vi,age_sample=age,uv=uv,native=native.tolist(),production_gl=actual.tolist(),max_error=float(abs(native-actual).max())))
                    t.release()
    finally:oracle.close()
    maximum=max(r['max_error'] for r in rows);passed=maximum<.0001 and all(nonzero.values())
    result=dict(status='passed' if passed else 'failed',scope=__doc__,gpu=ctx.info['GL_RENDERER'],cases=rows,nonzero=nonzero,max_error=maximum,shader_sha256=sha((_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_trace_muzzle.glsl')).read_bytes()))
    write(_project_path(ROOT/'build/weapon-visual-repair-20261008/beam/trace-muzzle-original-ps-gpu.json'),result);print('TRACE_MUZZLE_GPU',result['status'],len(rows),maximum,nonzero)
    if not passed:raise SystemExit(1)

if __name__=='__main__':main()
