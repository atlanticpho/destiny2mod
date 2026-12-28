"""Unmodified native PS DXBC vs independent mode4 GLSL, source clock and mips.

VS fixture supplies original interpolants; this checks PS translation, not the
native emitter scheduler or MC trail tessellation. No production runtime edits.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,struct,sys
from pathlib import Path
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from source_motion import read,write,sha
from particle_curves import decode
from source_projectile_kinetic import machine,UNIFORM_REGISTERS,PAIR
from test_source_prism_flash import ClosedMachine
import moderngl


def native_image(texture):
    result=[]
    for level in texture['native_mips']['levels']:
        image=np.array(Image.open(level['file']).convert('RGBA'),np.float32)/255
        if texture['srgb']:
            rgb=image[:,:,:3]
            image[:,:,:3]=np.where(rgb<=.04045,rgb/12.92,((rgb+.055)/1.055)**2.4)
        result.append(np.ascontiguousarray(image))
    return result


def run(folder,profile,out):
    folder=_project_path(Path(folder));layer=read(profile)
    material=layer['material']
    mat=next(m for m in read(folder/'materials/materials.json') if m['material']==material)
    ps=(folder/'materials'/f'{material}_Pixel.bin').read_bytes()
    assert (sha(ps),sha((folder/'materials'/f'{material}_Vertex.bin').read_bytes()))==PAIR
    particle=decode((folder/'raw'/f"{layer['program']}.bin").read_bytes())
    vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};
struct O{float4 a:TEXCOORD0;float4 b:TEXCOORD1;float4 c:TEXCOORD2;float4 d:TEXCOORD3;float4 e:TEXCOORD4;float3 f:TEXCOORD5;float4 p:SV_POSITION;};
O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p,0,1);o.a=C[0];o.b=0;o.c=0;o.d=C[1];o.e=C[2];o.f=C[3].xyz;return o;}''')
    ctx=moderngl.create_standalone_context(require=330)
    fragment='''#version 330
uniform sampler2D Sampler0,SourceMask,SourceShape;
uniform vec3 Tint;uniform vec4 Control,UVTransform,MaskTransform,NoiseTransform,ExtraMasks;
in vec2 texCoord;in float visibility;out vec4 fragColor;
'''+(_project_path(ROOT/'tools/weapon_pipeline/glsl/source_projectile_kinetic.glsl')).read_text()+'''
void main(){fragColor=sourceProjectileKinetic(texCoord,visibility);}'''
    gl=ctx.program(vertex_shader='''#version 330
in vec2 p;uniform vec2 UV;uniform float Visible;out vec2 texCoord;out float visibility;
void main(){gl_Position=vec4(p,0,1);texCoord=UV;visibility=Visible;}''',fragment_shader=fragment)
    vbo=ctx.buffer(np.array([[-1,-1],[1,-1],[-1,1],[1,1]],np.float32))
    vao=ctx.simple_vertex_array(gl,vbo,'p')
    target=ctx.texture((4,4),4,dtype='f4');fb=ctx.framebuffer([target]);fb.use()
    sampler=struct.pack('<4IfII6f',21,1,1,1,-.5,1,1,0,0,0,0,0,0)
    oracle=Oracle();checks=[];nonzero={};phase_changes={}
    yy,xx=np.mgrid[:8,:8]
    gradient={0:[np.stack([xx/9,yy/9,(xx+yy)/18,np.ones((8,8))],2).astype(np.float32)],
              1:[np.stack([(xx+yy+1)/17]*3+[np.ones((8,8))],2).astype(np.float32)],
              2:[np.stack([xx/8,yy/8,np.zeros((8,8)),np.ones((8,8))],2).astype(np.float32)]}
    original={t['slot']:native_image(t) for t in mat['stages']['Pixel']['textures']}
    try:
        for texture_set,inputs in [('diagnostic_gradient',gradient),('source_native_mips_srgb',original)]:
            textures=[]
            for slot,name in enumerate(('Sampler0','SourceMask','SourceShape')):
                data=inputs[slot];h,w,_=data[0].shape
                tex=ctx.texture((w,h),4,data[0].tobytes(),dtype='f4')
                if len(data)>1:
                    tex.build_mipmaps(0,len(data)-1)
                    for i,img in enumerate(data[1:],1):tex.write(img.tobytes(),level=i)
                tex.filter=(moderngl.LINEAR_MIPMAP_LINEAR if len(data)>1 else moderngl.LINEAR,moderngl.LINEAR)
                tex.repeat_x=tex.repeat_y=True;tex.use(slot);gl[name]=slot;textures.append(tex)
            nonzero[texture_set]=0;phase_changes[texture_set]=[]
            for seed_index,frame in ((0,1),(2,12),(4,30),(7,53)):
                track=layer['variants'][seed_index];s=track['samples'][frame];extra=track['extra_samples'][frame]
                for time in (0,.25,3.5,51.25):
                    clock=time%28800
                    vm=machine(particle,track['seed'],1,time)
                    for stage in (7,0,1):vm.stage(stage)
                    closed=ClosedMachine(particle,{},track['seed'],{1:clock})
                    uniforms=[closed.evaluate(n) for n in track['uniform_expressions']]
                    np.testing.assert_allclose(uniforms,[vm.banks[5,i] for i in UNIFORM_REGISTERS],atol=1e-7)
                    for uv in ([.5,.4],[2.3,.63],[7.1,-.3]):
                        visible=.7;cb=np.array(mat['stages']['Pixel']['cbuffer'],np.float32)
                        cb[9],cb[11],cb[12]=uniforms;cb[14,:3]=s[3:6]
                        values=np.zeros((8,4),np.float32)
                        values[0]=[uv[0]*.100000001,uv[1],visible*s[9],0]
                        values[1]=extra[5:9];values[2,0]=uv[0]
                        values[3,:3]=[s[1],s[7],s[6]]
                        cb8=np.zeros((8,4),np.float32);cb8[7,:3]=1
                        cb13=np.zeros((2,4),np.float32);cb13[1,[0,3]]=1
                        volume=np.zeros((1,1,1,4),np.float32)
                        native=oracle.draw(vs,ps,np.zeros((1,1,4),np.float32),{4:values},
                            {0:cb,4:values,8:cb8,2:np.array([[.000001,0,0,0]],np.float32),12:np.zeros((13,4),np.float32),13:cb13},{},size=(4,4),
                            scene_textures={**{i:{'native_mips':v} for i,v in inputs.items()},10:[0,0,0,0],11:[0,0,0,0],13:[0,0,0,0],20:[0,0,0,1],21:volume},scene_samplers={i:sampler for i in (1,2,3)})[2,2]
                        gl['UV']=uv;gl['Visible']=visible;gl['Tint']=s[3:6]
                        gl['Control']=[s[6],s[7],s[8],s[9]]
                        for name,value in zip(('UVTransform','MaskTransform','NoiseTransform'),uniforms):gl[name]=value
                        gl['ExtraMasks']=extra[5:9]
                        fb.clear();vao.render(moderngl.TRIANGLE_STRIP)
                        actual=np.frombuffer(target.read(),np.float32).reshape(4,4,4)[2,2]
                        error=float(abs(native-actual).max())
                        nonzero[texture_set]+=int(actual[3]>0)
                        if seed_index==0 and uv[0]==2.3:phase_changes[texture_set].append(actual.tolist())
                        checks.append(dict(textures=texture_set,seed=track['seed'],frame=frame,seconds=time,uv=uv,native=native.tolist(),glsl=actual.tolist(),max_error=error))
            for tex in textures:tex.release()
        maximum=max(c['max_error'] for c in checks)
        changed={k:len({tuple(v) for v in values})>1 for k,values in phase_changes.items()}
        passed=maximum<2e-4 and all(nonzero.values()) and all(changed.values())
        result=dict(status='passed' if passed else 'failed',cases=checks,max_error=maximum,nonzero_cases=nonzero,clock_changes_pixels=changed,
            source_pixel_sha256=PAIR[0],source_vertex_sha256=PAIR[1],source_program_sha256=particle['source_sha256'],
            scope='unmodified original kinetic PS vs standalone mode4 GLSL; independent gradient textures and decoded original full mip chains with sRGB; 4 representative variations of 8 exported seeds, native host1 live time AST; constant interpolants force mip0; neutral original scene/exposure/soft-depth; excludes native VS geometry, source scheduler and in-game acceptance')
        write(_project_path(Path(out)),result);print(result['status'],len(checks),maximum,nonzero,changed)
        if not passed:raise SystemExit(1)
    finally:
        oracle.close();ctx.release()


if __name__=='__main__':
    ap=argparse.ArgumentParser();ap.add_argument('--folder',required=True);ap.add_argument('--profile',required=True);ap.add_argument('--output',required=True)
    a=ap.parse_args();run(a.folder,a.profile,a.output)
