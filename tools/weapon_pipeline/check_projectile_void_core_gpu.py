"""Unmodified native 80A6CA41 PS versus the actual production fragment shader."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,struct,sys,ctypes
from pathlib import Path
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from check_projectile_kinetic_gpu import native_image
from source_projectile_kinetic import machine
from particle_curves import decode
from source_motion import read,write,sha
import moderngl

DIAGNOSTICS={
    'uv':('float4(uv,0,1)','vec4(uv,0,1)'),
    'noise_uv':('float4(nuv,0,1)','vec4(nuv,0,1)'),
    'noise':('float4(noise,0,1)','vec4(noise,0,1)'),
    'warp':('float4(warp,0,1)','vec4(warp,0,1)'),
    'mask_a_uv':('float4(au,0,1)','vec4(au,0,1)'),
    'mask_b_uv':('float4(bu,0,1)','vec4(bu,0,1)'),
    'mask_a':('t2.Sample(s1_s,au)','texture(SourceShape,au)'),
    'mask_b':('t1.Sample(s1_s,bu)','texture(SourceMask,bu)'),
    'mask_a_lod':('float4(t2.CalculateLevelOfDetail(s1_s,au),t2.CalculateLevelOfDetailUnclamped(s1_s,au),0,1)','vec4(textureQueryLOD(SourceShape,au),0,1)'),
    'mask_b_lod':('float4(t1.CalculateLevelOfDetail(s1_s,bu),t1.CalculateLevelOfDetailUnclamped(s1_s,bu),0,1)','vec4(textureQueryLOD(SourceMask,bu),0,1)'),
    'noise_lod':('float4(t0.CalculateLevelOfDetail(s1_s,nuv),t0.CalculateLevelOfDetailUnclamped(s1_s,nuv),0,1)','vec4(textureQueryLOD(Sampler0,nuv),0,1)'),
    'mask_a_grad':('t2.SampleGrad(s1_s,au,ddx(au),ddy(au))','textureGrad(SourceShape,au,dFdx(au),dFdy(au))'),
    'mask_b_grad':('t1.SampleGrad(s1_s,bu,ddx(bu),ddy(bu))','textureGrad(SourceMask,bu,dFdx(bu),dFdy(bu))'),
    'mask_a_deriv':('float4(ddx(au),ddy(au))','vec4(dFdx(au),dFdy(au))'),
    'mask_b_deriv':('float4(ddx(bu),ddy(bu))','vec4(dFdx(bu),dFdy(bu))'),
    'palette':('t3.Sample(s6_s,float2(t2.Sample(s1_s,uv).x,v4.y))','textureLod(SourcePalette,vec2(texture(SourceShape,uv).r,Control.z),0)'),
}

def run(folder,profile,out,diagnostic=None,baseline=False,hardware_srgb=False):
    folder=_project_path(Path(folder));layer=read(profile)
    assert layer['mode']==9 and layer['source_angular_fade'] is False
    mat=next(m for m in read(folder/'materials/materials.json') if m['material']==layer['material'])
    ps=(folder/'materials'/f"{layer['material']}_Pixel.bin").read_bytes()
    assert sha(ps)==layer['pixel_sha256']
    program=decode((folder/'raw'/f"{layer['program']}.bin").read_bytes())
    vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};
struct O{float4 a:TEXCOORD0;float3 b:TEXCOORD1;float h:TEXCOORD6;float4 c:TEXCOORD2;float4 d:TEXCOORD3;float4 e:TEXCOORD4;float4 f:TEXCOORD5;float4 p:SV_POSITION;};
O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.a=C[0];o.b=C[1].xyz;o.h=C[7].x;o.c=C[2];o.d=C[3];o.e=C[4];o.f=C[5];o.a.xy+=p*C[6].xy*float2(.0599999987,1);o.e.x+=p.x*C[6].x;return o;}''')
    fragment=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_projectile_effect.fsh')
    fragment_source=fragment.read_text().replace('#version 150','#version 330',1)
    if baseline:
        # Counterfactual only: preserve all original mips and sampler state;
        # remove the compatibility helper at its four production call sites.
        at=fragment_source.index('vec4 sourceProjectileVoidCore(')
        fragment_source=fragment_source[:at]+fragment_source[at:].replace('sourceProjectileLinearSample(','texture(')
    if diagnostic:
        from check_trinity_sampling_gpu import compile_ps
        source=(folder/'materials'/f"{layer['material']}_Pixel.hlsl").read_text()
        hlsl='float2 uv=v0.xy;float2 nuv=uv*cb0[12].xy+cb0[12].zw;float2 noise=t0.Sample(s1_s,nuv).xy-.5;float2 warp=uv+noise*cb0[98].xx;float2 au=warp*cb0[9].xy+cb0[9].zw;float2 bu=warp*cb0[11].xy+cb0[11].zw;'
        ps=compile_ps(source[:source.index('  float4 r0')]+hlsl+'o0='+DIAGNOSTICS[diagnostic][0]+';return;}')
        glsl='vec2 uv=vec2(texCoord.x*.0599999987,texCoord.y);vec2 nuv=uv*NoiseTransform.xy+NoiseTransform.zw;vec2 noise=sourceProjectileLinearSample(Sampler0,nuv).xy-.5;vec2 warp=uv+noise*.2;vec2 au=warp*UVTransform.xy+UVTransform.zw;vec2 bu=warp*MaskTransform.xy+MaskTransform.zw;'
        fragment_source=fragment_source[:fragment_source.index('void main()')]+ 'void main(){'+glsl+'fragColor='+DIAGNOSTICS[diagnostic][1].replace('texture(','sourceProjectileLinearSample(')+';}'
        fragment_source=fragment_source.replace('#version 330','#version 330\n#extension GL_ARB_texture_query_lod:require',1)
    ctx=moderngl.create_standalone_context(require=330)
    gl=ctx.program(vertex_shader='''#version 330
in vec2 p;uniform vec2 UV,Gradient;uniform float Visible;out vec2 texCoord;out float visibility;out vec3 sourceViewVector;
void main(){gl_Position=vec4(p,0,1);texCoord=UV+p*Gradient;visibility=Visible;sourceViewVector=vec3(0,0,1);}''',fragment_shader=fragment_source)
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([[-1,-1],[1,-1],[-1,1],[1,1]],np.float32)),'p')
    target=ctx.texture((4,4),4,dtype='f4');fb=ctx.framebuffer([target]);fb.use()
    def sampler_bytes(index):
        s=next(s for s in mat['stages']['Pixel']['samplers'] if s['index']==index)
        return struct.pack('<4IfII6f',s['filter'],s['address_u'],s['address_v'],s['address_w'],s['mip_bias'],s['max_anisotropy'],1,*s['border_color'],s['min_lod'],s['max_lod'])
    linear=sampler_bytes(0);point=sampler_bytes(5)
    yy,xx=np.mgrid[:8,:8]
    gradient={i:[np.stack([(xx+yy+1)/17,(yy+1)/9,(xx+1)/9,np.ones((8,8))],2).astype(np.float32)] for i in range(4)}
    original={t['slot']:native_image(t) for t in mat['stages']['Pixel']['textures']}
    srgb={t['slot']:t['srgb'] for t in mat['stages']['Pixel']['textures']}
    if hardware_srgb:
        original={t['slot']:[np.ascontiguousarray(Image.open(x['file']).convert('RGBA'),dtype=np.uint8) for x in t['native_mips']['levels']] for t in mat['stages']['Pixel']['textures']}
    library=ctypes.WinDLL('opengl32.dll');parameter=library.glTexParameterf;parameter.argtypes=[ctypes.c_uint,ctypes.c_uint,ctypes.c_float];library.glBindTexture.argtypes=[ctypes.c_uint,ctypes.c_uint]
    from check_ntte_plate_native import NativePlateOracle
    checks=[];nonzero={};oracle=NativePlateOracle()
    try:
        for texture_set,inputs in [('gradient',gradient),('source_mips_srgb',original)]:
            nonzero[texture_set]=0;textures=[]
            for slot,name in enumerate(('Sampler0','SourceMask','SourceShape','SourcePalette')):
                data=inputs[slot];h,w,_=data[0].shape;rgba8=data[0].dtype==np.uint8
                tex=ctx.texture((w,h),4,data[0].tobytes(),dtype='f1' if rgba8 else 'f4',internal_format=(0x8C43 if srgb[slot] else 0x8058) if rgba8 else 0x8814)
                if len(data)>1:
                    tex.build_mipmaps(0,len(data)-1)
                    for i,img in enumerate(data[1:],1):tex.write(img.tobytes(),level=i)
                tex.filter=(moderngl.LINEAR_MIPMAP_LINEAR if len(data)>1 else moderngl.LINEAR,moderngl.LINEAR)
                tex.repeat_x=tex.repeat_y=slot!=3;tex.use(slot);parameter(3553,34049,-.5)
                if name in gl:gl[name]=slot
                textures.append(tex)
            for i,tex in enumerate(textures):
                tex.use(i);library.glBindTexture(3553,tex.glo);parameter(3553,34049,-.5)
            for variant,track in enumerate(layer['variants']):
                for frame in (2,20,47):
                    s=track['samples'][frame];extra=track['extra_samples'][frame]
                    for seconds in (0,7.25,28799.5):
                        vm=machine(program,track['seed'],4,seconds)
                        for stage in (7,0,1):vm.stage(stage)
                        uniforms=[vm.banks[5,i].tolist() for i in (0,2,3)]
                        for gradient_uv in ([0,0],[.25,.01],[3,.12],[40,.2]):
                            for uv in ([2.3,.63],[7.1,.3],[120,.73]):
                                if diagnostic and (texture_set!='source_mips_srgb' or variant!=2 or frame!=20 or seconds!=0 or gradient_uv!=[3,.12] or uv!=[7.1,.3]):continue
                                visible=.7;cb=np.array(mat['stages']['Pixel']['cbuffer'],np.float32)
                                cb[9]=uniforms[0];cb[11]=uniforms[1];cb[12]=uniforms[2];cb[13,:3]=s[3:6]
                                vals=np.zeros((8,4),np.float32);vals[0]=[uv[0]*layer['source_uv_scale'],uv[1],visible,1]
                                vals[1,2]=1;vals[2]=[0,0,2,0];vals[3]=extra[5:9]
                                vals[4]=[uv[0],s[8],0,0];vals[5]=[0,s[9],s[1],s[7]];vals[7,0]=s[6];vals[6,:2]=gradient_uv
                                cb8=np.zeros((8,4),np.float32);cb8[7,:3]=1;cb8[6,3]=1
                                cb13=np.zeros((2,4),np.float32);cb13[1,[0,3]]=1
                                cb3=np.zeros((16,4),np.float32);cb3[[2,3,4,6],:3]=4;cb3[8,0]=1
                                sh=np.zeros((1,1,1,4),np.float32);sh[:,:,:,3]=1
                                native=oracle.draw(vs,ps,np.zeros((1,1,4),np.float32),{4:vals},
                                    {0:cb,3:cb3,8:cb8,2:np.array([[.000001,0,0,0]],np.float32),12:np.zeros((15,4),np.float32),13:cb13},{},size=(4,4),
                                    scene_textures={**{i:({'rgba8_mips':inputs[i],'srgb':srgb[i]} if inputs[i][0].dtype==np.uint8 else {'native_mips':inputs[i]}) for i in range(4)},10:[0,0,0,0],11:[0,0,0,0],13:[0,0,0,0],16:sh,17:sh,18:sh,19:np.ones((1,1,1,4),np.float32),20:[0,0,0,1],21:np.zeros((1,1,1,4),np.float32)},scene_samplers={**{i:linear for i in (1,2,3,4,5)},6:point})[2,2]
                                for name,value in dict(Mode=9,SourceUVScale=layer['source_uv_scale'],MaskExponent=layer['mask_exponent'],SourceMaskMaxLod=len(inputs[3])-1,UV=uv,Gradient=gradient_uv,Visible=visible,Tint=s[3:6],Control=s[6:10],UVTransform=uniforms[0],MaskTransform=uniforms[1],NoiseTransform=uniforms[2],ExtraMasks=extra[5:9]).items():
                                    if name in gl:gl[name]=value
                                fb.clear();vao.render(moderngl.TRIANGLE_STRIP)
                                actual=np.frombuffer(target.read(),np.float32).reshape(4,4,4)[2,2]
                                nonzero[texture_set]+=int(max(actual[:3])>1e-6)
                                checks.append(dict(variant=variant,textures=texture_set,frame=frame,seconds=seconds,uv=uv,gradient=gradient_uv,native=native.tolist(),glsl=actual.tolist(),error=float(abs(native-actual).max())))
            for tex in textures:tex.release()
        error=max(c['error'] for c in checks);passed=error<2e-4 and (diagnostic is not None or all(nonzero.values()))
        result=dict(status='passed' if passed else 'failed',threshold=.0002,max_error=error,nonzero=nonzero,cases=checks,implicit_baseline=baseline,hardware_srgb=hardware_srgb,
                    pixel_sha256=sha(ps),production_fragment_sha256=sha(fragment.read_bytes()),profile_sha256=sha(_project_path(Path(profile)).read_bytes()),
                    scope='Actual original PS DXBC versus actual full production GLSL. Eight seeds, three age/clock/distance samples and four derivative gradients, source mips/sRGB and independent gradient. Neutral scene/soft depth. Original scheduler and source VS tessellation not asserted.')
        write(_project_path(Path(out)),result);print(result['status'],len(checks),error,nonzero)
        if not passed and not diagnostic and not baseline:raise SystemExit(1)
    finally:oracle.close();ctx.release()

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--folder',required=True);p.add_argument('--profile',required=True);p.add_argument('--output',required=True);p.add_argument('--diagnostic',choices=list(DIAGNOSTICS));p.add_argument('--baseline',action='store_true');p.add_argument('--hardware-srgb',action='store_true')
    a=p.parse_args();run(a.folder,a.profile,a.output,a.diagnostic,a.baseline,a.hardware_srgb)
