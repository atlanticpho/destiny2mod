"""Isolate the original latest deferred material emission consumer on D3D11."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import sys,struct,hashlib
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'tools/tests'))]
import moderngl
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from source_motion import write

def run():
    source=_project_path(Path('E:/A1/weapons/render_globals_latest_20261006/materials/80C0D035_Pixel.bin'))
    pixel=source.read_bytes();oracle=Oracle();ctx=moderngl.create_standalone_context(require=330)
    common=(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_native_lighting.glsl')).read_text(encoding='utf-8')
    runtime=(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh')).read_text(encoding='utf-8')
    assert 'base=gbufferColor;emission=gbufferColor*nativeGbufferEmission(emissionParameter);' in runtime
    gl=ctx.program(vertex_shader='#version 150\nin vec2 p;void main(){gl_Position=vec4(p,0,1);}',fragment_shader='#version 150\nuniform vec4 G0,G2;out vec4 fragColor;\n'+common+'\nvoid main(){fragColor=vec4(G0.rgb*nativeGbufferEmission(G2.y),1);}')
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'p');target=ctx.simple_framebuffer((1,1),components=4,dtype='f4');target.use()
    vs=compile_vs('''struct Out{float4 a:TEXCOORD0;float4 b:TEXCOORD1;float4 uv:TEXCOORD2;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.a=float4(0,0,1,1);o.b=float4(0,0,-1,0);o.uv=float4(.5,.5,.5,.5);return o;}''')
    cb=np.zeros((62,4),'f4');cb[61,0]=1
    cb12=np.zeros((13,4),'f4');cb12[12]=[1,1,0,0]
    cb13=np.zeros((6,4),'f4');cb13[1]=[1,0,0,1];cb13[5,2]=10000
    sampler=struct.pack('<4IfII6f',21,3,3,3,0,1,1,0,0,0,0,0,0)
    rows=[]
    for color in [(.27,.36,1),(.3,.8,.6),(1,0,0),(0,0,0)]:
        for encoded in [.5,.5001,.51,.55,.6,.7,.8,.9,1.]:
            textures={i:np.zeros((1,1,4),'f4') for i in range(12)}
            textures[0][0,0]=[1,0,0,1];textures[4][0,0]=[.5,.5,1,0]
            textures[5][0,0]=[*color,0];textures[6][0,0]=[0,encoded,0,1];textures[11][0,0]=[1,0,0,1]
            native=oracle.draw(vs,pixel,np.zeros((1,1,4),'f4'),{}, {0:cb,12:cb12,13:cb13},{},size=(1,1),scene_textures=textures,scene_samplers={0:sampler})[0,0]
            gl['G0']=(*color,0);gl['G2']=(0,encoded,0,1);vao.render(mode=moderngl.TRIANGLE_STRIP)
            actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32)
            rows.append(dict(color=color,encoded_emission=encoded,native=native.tolist(),runtime=actual.tolist(),error=float(abs(actual-native).max())))
    oracle.close();report=dict(scope=__doc__,source_pixel_sha256=hashlib.sha256(pixel).hexdigest(),production_consumer_sha256=hashlib.sha256(common.encode()).hexdigest(),cases=rows,max_error=max(r['error'] for r in rows),adapter='Native cb13[1].xw exposure fixed to 1; scene lights/atmosphere isolated to zero, not an inferred native scene')
    write(_project_path(ROOT/'build/requested-weapons-20261006/catalog/deferred-emission-consumer.json'),report)
    print('cases',len(rows),'maximum',report['max_error']);print(rows[-10])
    assert all(np.isfinite(r['native']).all() for r in rows)
    assert report['max_error']<.0001

if __name__=='__main__':run()
