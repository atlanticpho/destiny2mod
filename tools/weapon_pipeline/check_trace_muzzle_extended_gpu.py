"""Additional trace muzzle PS: original DXBC versus complete production GLSL.

Authored native mip texels are sRGB decoded before filtering where the source
SRV requests sRGB. Exposure/atmosphere/ambient and far soft-depth are explicit
neutral inputs. This test does not assert native emitter dispatch equivalence.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import re,struct,sys
from pathlib import Path
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from native_glsl import load
from source_motion import read,write,sha
import moderngl

def source_vs(text):
    signature=text.split('void main(',1)[1].split('out float4 o0',1)[0]
    fields=re.findall(r'(float[234]?)\s+(\w+)\s*:\s*TEXCOORD(\d+)',signature)
    outputs=''.join(f'{t} {n}:TEXCOORD{i};' for t,n,i in fields)
    assign=''.join(f'o.{n}=C[{i}]'+('.x' if t=='float' else '.xyz' if t=='float3' else '.xy' if t=='float2' else '')+';' for t,n,i in fields)
    return compile_vs('cbuffer cb4:register(b4){float4 C[16];};struct O{'+outputs+'float4 pos:SV_POSITION;};O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;o.pos=float4(float2((float)(id&1)*2-1,(float)(id>>1)*2-1),0,1);'+assign+'return o;}')

def main():
    ctx=moderngl.create_standalone_context(require=330)
    gl=ctx.program(vertex_shader='#version 150\nin vec2 position;uniform vec2 UV;out vec2 texCoord;out vec4 tint;void main(){texCoord=UV;tint=vec4(1);gl_Position=vec4(position,0,1);}',fragment_shader=load(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_world_effect.fsh')))
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    fbo=ctx.simple_framebuffer((4,4),components=4,dtype='f4');fbo.use()
    for name,unit in [('Sampler0',0),('SourceMaskAtlas',1),('SourceMaskNoise',2),('SourceTracePalette',3)]:gl[name]=unit
    sampler=struct.pack('<4IfII6f',21,1,1,1,-.5,1,1,0,0,0,0,0,16)
    clamp=struct.pack('<4IfII6f',20,3,3,3,-.5,1,1,0,0,0,0,0,16)
    cb8=np.zeros((8,4),'f4');cb8[7,:3]=1;cb13=np.zeros((2,4),'f4');cb13[1,[0,3]]=1
    oracle=Oracle();rows=[];nonzero={}
    try:
        for ident in ['4103414242','1363238943']:
            run=_project_path(Path(f'E:/A1/weapons/workbench/{ident}/runs/latest_20261007_{ident}'))
            profile=read(run/f'converted/first_person/native/weapon_{ident}_muzzle_flash.json');mats={x['material']:x for x in read(run/'source/fire_effects/materials/materials.json')}
            for layer in profile['layers']:
                mode=layer.get('trace_flash_mode',0)
                if mode<4:continue
                mat=mats[layer['material']];ps=(run/f'source/fire_effects/materials/{layer["material"]}_Pixel.bin').read_bytes();vs=source_vs((run/f'source/fire_effects/materials/{layer["material"]}_Pixel.hlsl').read_text());cb=np.array(mat['stages']['Pixel']['cbuffer'],'f4')
                if mode>=6:
                    base=110 if mode==8 else 102;cb[base,:2]=layer['tile_scale'];cb[base+1,:2]=layer['tile_offset'];cb[base+4,0]=layer['tile_count'];gl['SourceTraceAtlas']=[*layer['tile_scale'],*layer['tile_offset']];gl['SourceTraceTileCount']=layer['tile_count']
                textures={};objects=[]
                for key,slot,unit in [('texture',0,0),('atlas',2 if mode==6 else 1,1),('distortion',3 if mode==6 else 2,2),('palette',1,3)]:
                    if key not in layer:continue
                    ref=layer[key];images=[]
                    for mip in ref['mips']:
                        a=np.asarray(Image.open(_project_path(Path('E:/A1/weapons/workbench/_shared'))/mip['asset']).convert('RGBA'),dtype='f4')/255
                        if ref['srgb']:a[:,:,:3]=np.where(a[:,:,:3]<=.04045,a[:,:,:3]/12.92,((a[:,:,:3]+.055)/1.055)**2.4)
                        images.append(a)
                    h,w,_=images[0].shape;t=ctx.texture((w,h),4,images[0].tobytes(),dtype='f4');t.build_mipmaps(0,len(images)-1)
                    for level,a in enumerate(images[1:],1):t.write(a.tobytes(),level=level)
                    t.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR);t.repeat_x,t.repeat_y=ref['wrap'];t.use(unit);objects.append(t);textures[slot]={'native_mips':images}
                key=f'{ident}/{layer["node"]}';nonzero[key]=0
                for ai,vi,age in [(0,0,0),(5,2,10),(10,5,32),(0,7,55)]:
                    s=np.array(layer['aim_steps'][ai][vi]['samples'][age],'f4')
                    for uv in [[.2,.3],[.5,.5],[.73,.61]]:
                        p=np.zeros((16,4),'f4');p[0]=[*uv,s[12],0];p[2,2]=1
                        if mode==4:p[3]=s[20:24];p[4]=s[24:28];p[5,:3]=s[3:6];p[8]=[0,*s[28:31]];p[9]=[s[31],1,s[7],s[6]]
                        elif mode==5:p[3]=s[20:24];p[4,:3]=s[3:6];p[6]=[0,0,s[28],s[29]];p[7]=[s[30],s[31],1,s[7]];p[8,0]=s[6]
                        elif mode==6:p[3,:3]=s[3:6];p[4]=[s[20],0,s[22],s[21]];p[5]=[s[23],1,s[8],s[7]];p[6,0]=s[6]
                        elif mode==7:p[3,:3]=s[3:6];p[4]=[0,2.2/s[21],0,s[20]];p[5]=[s[1],s[8],s[7],s[6]]
                        else:p[3]=[0,0,2.2/s[21],0];p[4]=[s[20],s[1],s[8],s[7]];p[5,0]=s[6]
                        source=oracle.draw(vs,ps,np.zeros((1,1,4),'f4'),{4:p},{0:cb,2:np.array([[.000001,0,0,0]],'f4'),8:cb8,12:np.zeros((13,4),'f4'),13:cb13},{},size=(4,4),scene_textures={**textures,10:[0,0,0,0],20:[0,0,0,1],21:np.zeros((1,1,1,4),'f4')},scene_samplers={1:sampler,2:sampler,3:clamp if mode==6 else sampler})[2,2]
                        gl['UV']=uv;gl['SourceTraceMode']=mode;gl['SourceTint']=s[3:6];gl['SourceControl']=[*s[6:9],s[12]]
                        for name,start in [('SourceTraceA',20),('SourceTraceB',24),('SourceTraceC',28)]:gl[name]=s[start:start+4]
                        fbo.clear();vao.render(moderngl.TRIANGLE_STRIP);actual=np.frombuffer(fbo.read(components=4,dtype='f4'),'f4').reshape(4,4,4)[2,2];nonzero[key]+=int(max(actual[:3])>1e-6)
                        rows.append(dict(weapon=ident,node=layer['node'],mode=mode,aim=ai/10,variation=vi,age=age,uv=uv,source=source.tolist(),production=actual.tolist(),max_error=float(abs(source-actual).max())))
                for t in objects:t.release()
    finally:oracle.close()
    maximum=max(x['max_error'] for x in rows);passed=maximum<.0001 and all(nonzero.values())
    report=dict(status='passed' if passed else 'failed',scope=__doc__,cases=rows,max_error=maximum,nonzero=nonzero,shader_sha256=sha((_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_trace_muzzle.glsl')).read_bytes()))
    write(_project_path(ROOT/'build/weapon-visual-repair-20261008/beam/trace-muzzle-extended-original-ps-gpu.json'),report);print('EXTENDED_TRACE_MUZZLE_GPU',report['status'],len(rows),maximum,nonzero)
    if not passed:raise SystemExit(1)

if __name__=='__main__':main()
