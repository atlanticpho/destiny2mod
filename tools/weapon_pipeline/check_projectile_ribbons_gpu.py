"""Actual unmodified trail PS DXBC vs common production GLSL functions."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,struct,sys
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from check_projectile_kinetic_gpu import native_image
from source_motion import read,write,sha
from particle_curves import decode
from source_projectile_ribbons import machine
import moderngl

def run(folder,profiles,out):
    folder=_project_path(Path(folder));materials={m['material']:m for m in read(folder/'materials/materials.json')}
    vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};
struct O{float4 a:TEXCOORD0;float4 b:TEXCOORD1;float4 c:TEXCOORD2;float4 d:TEXCOORD3;float4 e:TEXCOORD4;float4 f:TEXCOORD5;float4 g:TEXCOORD6;float4 h:TEXCOORD7;float4 p:SV_POSITION;};
O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p,0,1);o.a=C[0];o.b=C[1];o.c=C[2];o.d=C[3];o.e=C[4];o.f=C[5];o.g=C[6];o.h=C[7];return o;}''')
    arc_vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};
struct O{float4 a:TEXCOORD0;float3 b:TEXCOORD1;float h:TEXCOORD7;float4 c:TEXCOORD2;float4 d:TEXCOORD3;float4 e:TEXCOORD4;float4 f:TEXCOORD5;float4 g:TEXCOORD6;float4 p:SV_POSITION;};
O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p,0,1);o.a=C[0];o.b=C[1].xyz;o.h=C[7].x;o.c=C[2];o.d=C[3];o.e=C[4];o.f=C[5];o.g=C[6];return o;}''')
    ctx=moderngl.create_standalone_context(require=330)
    gl=ctx.program(vertex_shader='''#version 330
in vec2 p;uniform vec2 UV;uniform float Visible;out vec2 texCoord;out float visibility;
void main(){gl_Position=vec4(p,0,1);texCoord=UV;visibility=Visible;}''',fragment_shader='''#version 330
uniform sampler2D Sampler0,SourceMask,SourceShape,SourcePalette;uniform int Mode;uniform float SourceUVScale,MaskExponent,SourceMaskMaxLod;
uniform vec3 Tint;uniform vec4 Control,UVTransform,MaskTransform;in vec2 texCoord;in float visibility;out vec4 fragColor;
'''+(_project_path(ROOT/'tools/weapon_pipeline/glsl/source_projectile_ribbons.glsl')).read_text()+'''
void main(){fragColor=sourceProjectileRibbon(texCoord,visibility,Mode);}''')
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([[-1,-1],[1,-1],[-1,1],[1,1]],np.float32)),'p')
    target=ctx.texture((4,4),4,dtype='f4');fb=ctx.framebuffer([target]);fb.use()
    sampler=struct.pack('<4IfII6f',21,1,1,1,-.5,1,1,0,0,0,0,0,0)
    oracle=Oracle();checks=[];nonzero={}
    try:
        for profile in profiles:
            layer=read(profile);mode=layer['mode'];mat=materials[layer['material']]
            ps=(folder/'materials'/f"{layer['material']}_Pixel.bin").read_bytes()
            assert sha(ps)==layer['pixel_sha256']
            program=decode((folder/'raw'/f"{layer['program']}.bin").read_bytes())
            yy,xx=np.mgrid[:8,:8]
            gradient={0:[np.stack([(xx+1)/9,(yy+1)/9,(xx+yy+1)/17,np.ones((8,8))],2).astype(np.float32)],1:[np.stack([(xx+yy+1)/17]*3+[np.ones((8,8))],2).astype(np.float32)]}
            original={t['slot']:native_image(t) for t in mat['stages']['Pixel']['textures']}
            for texture_set,inputs in [('gradient',gradient),('source_mips_srgb',original)]:
                key=layer['material']+'/'+texture_set;nonzero[key]=0;textures=[]
                for slot,name in enumerate(('Sampler0','SourceMask','SourceShape','SourcePalette')):
                    data=inputs.get(slot,inputs[0]);h,w,_=data[0].shape
                    tex=ctx.texture((w,h),4,data[0].tobytes(),dtype='f4')
                    if len(data)>1:
                        tex.build_mipmaps(0,len(data)-1)
                        for i,img in enumerate(data[1:],1):tex.write(img.tobytes(),level=i)
                    tex.filter=(moderngl.LINEAR_MIPMAP_LINEAR if len(data)>1 else moderngl.LINEAR,moderngl.LINEAR)
                    tex.repeat_x=tex.repeat_y=not(mode==8 and slot==1);tex.use(slot);gl[name]=slot;textures.append(tex)
                for frame in (2,20,47):
                    s=list(layer['variants'][2]['samples'][frame]);track=layer['variants'][2]
                    for seconds in (0,7.25):
                        vm=machine(program,track['seed'],2 if mode==5 else 4,seconds)
                        for stage in (7,0,1):vm.stage(stage)
                        if mode==5:s[10:14]=vm.banks[5,0].tolist()
                        for uv in ([.5,.4],[2.3,.63],[7.1,.3],[120,.73]):
                            visible=.7;cb=np.array(mat['stages']['Pixel']['cbuffer'],np.float32)
                            vals=np.zeros((8,4),np.float32);vals[0]=[uv[0]*layer['source_uv_scale'],uv[1],visible,0]
                            if mode==5:
                                cb[9]=s[10:14];vals[3]=s[16:20];vals[4]=[*s[3:6],uv[0]]
                                vals[6]=[s[9],s[1],s[8],s[7]];vals[7,0]=s[6]
                            elif mode==6:
                                cb[10,:3]=s[3:6];vals[3]=s[10:14];vals[4,2]=uv[0];vals[5,:3]=[0,s[1],s[6]]
                            elif mode==7:
                                cb[10,:3]=s[3:6];vals[3]=[uv[0],0,s[1],s[6]]
                            else:
                                cb[9,:3]=s[3:6];vals[1,2]=1;vals[3]=s[10:14];vals[4,2]=uv[0]
                                vals[5]=[s[8],0,s[9],s[1]];vals[6,:2]=[s[7],s[6]]
                            cb8=np.zeros((8,4),np.float32);cb8[7,:3]=1
                            cb8[6,3]=1
                            cb13=np.zeros((2,4),np.float32);cb13[1,[0,3]]=1
                            cb3=np.zeros((16,4),np.float32);cb3[[2,3,4,6],:3]=4;cb3[8,0]=1
                            sh=np.zeros((1,1,1,4),np.float32);sh[:,:,:,3]=1
                            point_sampler=struct.pack('<4IfII6f',20,3,3,3,-.5,1,1,0,0,0,0,0,0)
                            native=oracle.draw(arc_vs if mode==5 else vs,ps,np.zeros((1,1,4),np.float32),{4:vals},
                                {0:cb,3:cb3,8:cb8,2:np.array([[.000001,0,0,0]],np.float32),12:np.zeros((15,4),np.float32),13:cb13},{},size=(4,4),
                                scene_textures={**{i:{'native_mips':inputs.get(i,inputs[0])} for i in range(4)},10:[0,0,0,0],11:[0,0,0,0],13:[0,0,0,0],16:sh,17:sh,18:sh,19:np.ones((1,1,1,4),np.float32),20:[0,0,0,1],21:np.zeros((1,1,1,4),np.float32)},scene_samplers={**{i:sampler for i in (1,2,3,4,5)},6:point_sampler})[2,2]
                            gl['Mode']=mode;gl['SourceUVScale']=layer['source_uv_scale'];gl['MaskExponent']=layer['mask_exponent']
                            gl['SourceMaskMaxLod']=len(inputs.get(1,inputs[0]))-1
                            gl['UV']=uv;gl['Visible']=visible;gl['Tint']=s[3:6];gl['Control']=s[6:10]
                            gl['UVTransform']=s[10:14];gl['MaskTransform']=s[16:20]
                            fb.clear();vao.render(moderngl.TRIANGLE_STRIP)
                            actual=np.frombuffer(target.read(),np.float32).reshape(4,4,4)[2,2]
                            nonzero[key]+=int(max(actual[:3])>1e-6)
                            checks.append(dict(material=layer['material'],mode=mode,textures=texture_set,frame=frame,seconds=seconds,uv=uv,native=native.tolist(),glsl=actual.tolist(),error=float(abs(native-actual).max())))
                for tex in textures:tex.release()
        error=max(c['error'] for c in checks);passed=error<2e-4 and all(nonzero.values())
        result=dict(status='passed' if passed else 'failed',max_error=error,nonzero=nonzero,cases=checks,
            scope='Original unmodified Pixel DXBC versus shared production GLSL; real source curves/mips/sRGB plus independent gradient textures. Neutral exposure/fog/soft-depth, no assertion of source scheduler or VS tessellation.')
        write(_project_path(Path(out)),result);print(result['status'],len(checks),error,nonzero)
        if not passed:raise SystemExit(1)
    finally:oracle.close();ctx.release()

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--folder',required=True);p.add_argument('--profile',action='append',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();run(a.folder,a.profile,a.output)
