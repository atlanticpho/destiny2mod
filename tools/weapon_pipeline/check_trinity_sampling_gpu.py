"""Isolate original Trinity ANISO4 samples, coordinates, derivatives and LOD.

The compiled diagnostic PS is not the unmodified source admission oracle. Both
APIs retain the original ANISO4/clamp/-0.5 descriptor and five decoded mip bytes.
Every intermediate is reported independently; the source full-PS test remains
the admission check at 0.005.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse, ctypes as c, hashlib, json, struct, sys
import numpy as np
from PIL import Image

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(ROOT / 'tools/weapon_pipeline')), str(_project_path(ROOT / 'tools/tests')), str(_project_path(ROOT / 'build/native-screen-python'))]
import moderngl
from check_ntte_plate_native import NativePlateOracle
from check_native_dye import compile_vs
from native_d3d_oracle import P, U, L, call
from reticle_material import decode

RUN = _project_path(Path('E:/A1/weapons/workbench/814876685/runs/latest_20261007_814876685'))
FOLDER = RUN / 'source/lens_effects/materials'
DATA = _project_path(ROOT / 'build/weapon-visual-repair-20261008/trinitygear')
read = lambda p: json.loads(_project_path(Path(p)).read_text(encoding='utf8'))

def compile_ps(text):
    data = text.encode(); blob = P(); errors = P()
    fn = c.WinDLL('d3dcompiler_47.dll').D3DCompile
    fn.argtypes = [P,c.c_size_t,c.c_char_p,P,P,c.c_char_p,c.c_char_p,U,U,c.POINTER(P),c.POINTER(P)]; fn.restype = L
    hr = fn(data,len(data),None,None,None,b'main',b'ps_5_0',0,0,c.byref(blob),c.byref(errors))
    if hr < 0: raise RuntimeError(c.string_at(call(errors,3,P)()).decode())
    result = c.string_at(call(blob,3,P)(),call(blob,4,c.c_size_t)()); call(blob,2,U)()
    return result

VERTEX_HLSL = '''cbuffer cb0:register(b0){float4 uv;float4 basis;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float4 world:TEXCOORD4;float4 color:TEXCOORD8;float4 p:SV_POSITION;};
Out main(float4 a:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=0;o.t=0;o.b=0;float2 q=(p*.5+.5)*uv.xy+uv.zw;o.uv=float4(q.x*basis.xy+q.y*basis.zw,0,0);o.world=0;o.color=1;return o;}'''
VERTEX_GLSL = '''#version 150
in vec2 position;uniform vec4 InputUv;uniform vec4 Basis;out vec2 uv;
void main(){vec2 q=(position*.5+.5)*InputUv.xy+InputUv.zw;uv=q.x*Basis.xy+q.y*Basis.zw;gl_Position=vec4(position,0,1);}'''

def run(output):
    output = _project_path(Path(output)); output.mkdir(parents=True,exist_ok=True)
    owner = read(DATA/'source-plate-mips/source-plate-mips.json')['entities'][0]
    stage = next(m for m in read(FOLDER/'materials.json') if m['material']=='80CFA916')['stages']['Pixel']
    vm = decode(dict(stage,tfx_bytecode=stage['bytecode']))
    samplers = {b['encoded_target']-32:stage['samplers'][b['expression']['index']] for b in vm['bindings'] if b['kind']=='sampler'}
    sampler_bytes = {i:struct.pack('<4IfII6f',s['filter'],s['address_u'],s['address_v'],s['address_w'],s['mip_bias'],s['max_anisotropy'],1,0,0,0,0,s['min_lod'],s['max_lod']) for i,s in samplers.items()}
    source = (FOLDER/'80CFA916_Pixel.hlsl').read_text()
    prefix = source[:source.index('  float4 r0')]
    modes = {
        'uv': ('float4(v3.xy,0,1)', 'vec4(uv,0,1)'),
        'derivatives': ('float4(ddx(v3.xy),ddy(v3.xy))', 'vec4(dFdx(uv),dFdy(uv))'),
        'lod': ('float4(T.CalculateLevelOfDetail(S,v3.xy),T.CalculateLevelOfDetailUnclamped(S,v3.xy),0,1)', 'vec4(textureQueryLOD(T,uv),0,1)'),
        'sample': ('T.Sample(S,v3.xy)', 'texture(T,uv)'),
        **{f'level{i}':(f'T.SampleLevel(S,v3.xy,{i}.0)',f'textureLod(T,uv,{i}.0)') for i in range(5)},
        'grad': ('T.SampleGrad(S,v3.xy,ddx(v3.xy),ddy(v3.xy))', 'textureGrad(T,uv,dFdx(uv),dFdy(uv))'),
        'explicit_aniso_mip_mix': ('T.Sample(S,v3.xy)', 'anisoMipMix(T,uv)'),
        'production_aniso_bias_mix': ('T.Sample(S,v3.xy)', 'trinityPlateSample(T,uv)'),
    }
    ctx = moderngl.create_standalone_context(require=330)
    buffer = ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes())
    vs = compile_vs(VERTEX_HLSL); oracle = NativePlateOracle()
    gl = c.WinDLL('opengl32.dll'); gl.glBindTexture.argtypes=[U,U]; gl.glTexParameterf.argtypes=[U,U,c.c_float]
    rows=[]; arrays={}; hashes={}; descriptors=[]
    production_path=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_trinity_gear.glsl')
    production_source=production_path.read_text(encoding='utf8')
    begin=production_source.index('vec4 trinityPlateSample(')
    production_helper=production_source[begin:production_source.index('\n}',begin)+2]
    try:
        for slot,kind in enumerate(('AlbedoPlate','NormalPlate','GStackPlate')):
            ref=next(p for p in owner['rows']if p['kind']==kind)['transforms'][0]
            images=[np.ascontiguousarray(Image.open(x['file']).convert('RGBA'),dtype='u1') for x in ref['native_mips']['levels']]
            hashes[kind]=[hashlib.sha256(i.tobytes()).hexdigest() for i in images]
            tex=ctx.texture((images[0].shape[1],images[0].shape[0]),4,images[0].tobytes(),dtype='f1',internal_format=0x8C43 if ref['srgb']else 0x8058)
            tex.build_mipmaps(max_level=len(images)-1)
            for mip,image in enumerate(images):tex.write(image.tobytes(),level=mip)
            tex.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR); tex.repeat_x=tex.repeat_y=False; tex.anisotropy=4; tex.use(0)
            gl.glBindTexture(0xDE1,tex.glo); gl.glTexParameterf(0xDE1,34049,-.5)
            gl.glGetTexParameterfv.argtypes=[U,U,c.POINTER(c.c_float)]
            def get(parameter):
                value=c.c_float();gl.glGetTexParameterfv(0xDE1,parameter,c.byref(value));return value.value
            actual_binding={key:get(value) for key,value in dict(anisotropy=0x84FE,lod_bias=34049,min_filter=0x2801,mag_filter=0x2800,max_level=0x813D,wrap_s=0x2802,wrap_t=0x2803).items()}
            assert actual_binding==dict(anisotropy=4,lod_bias=-.5,min_filter=9987,mag_filter=9729,max_level=4,wrap_s=33071,wrap_t=33071)
            descriptors.append(dict(kind=kind,source=samplers[slot+2],actual_gl=actual_binding))
            for name,(hlsl,glsl) in modes.items():
                hlsl=hlsl.replace('T.',f't{slot}.').replace('(S,',f'(s{slot+2}_s,')
                ps=compile_ps(prefix+'o0='+hlsl+';return;}')
                program=ctx.program(vertex_shader=VERTEX_GLSL,fragment_shader='''#version 150
#extension GL_ARB_texture_query_lod:require
uniform sampler2D T;in vec2 uv;out vec4 fragColor;
vec4 anisoMipMix(sampler2D t,vec2 q){
    float lambda=textureQueryLOD(t,q).y;
    float lo=floor(lambda),hi=ceil(lambda);
    vec2 dx=dFdx(q),dy=dFdy(q);
    vec4 a=textureGrad(t,q,dx*exp2(lo-lambda),dy*exp2(lo-lambda));
    vec4 b=textureGrad(t,q,dx*exp2(hi-lambda),dy*exp2(hi-lambda));
    return mix(a,b,fract(lambda));
}
'''+production_helper+'''\nvoid main(){fragColor='''+glsl+';}')
                vao=ctx.simple_vertex_array(program,buffer,'position')
                footprints=[(size,uv,(1,0,0,1)) for size,uv in ((32,(1,1,0,0)),(64,(.37,.71,.1,.2)),(16,(1.2,1.4,-.1,-.2)),(128,(.37,.71,.1,.2)),(64,(.71,.37,.2,.1)),(64,(.37,.37,.1,.2)),(64,(.37,.71,.100001,.200001)),(128,(1.13,.07,-.04,.47)),(128,(.07,1.13,.47,-.04)),(64,(.128,1.18,.2,-.1)),(64,(.83,.193,.03,.4)),(64,(.019,.027,.1,.3)))]
                footprints.extend([(64,(.37,.71,.1,.2),(.8,.6,-.6,.8)),(64,(.37,.71,.1,.2),(1,.3,.45,1)),(128,(1.13,.07,-.04,.47),(.8,.6,-.6,.8))])
                footprints.extend([(64,(0,0,.1,.2),(1,0,0,1))])
                for size,uv,basis in footprints:
                    fbo=ctx.simple_framebuffer((size,size),components=4,dtype='f4');fbo.use();program['InputUv']=uv;program['Basis']=basis;tex.use(0);vao.render(moderngl.TRIANGLE_STRIP)
                    actual=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
                    expected=oracle.draw(vs,ps,np.zeros((1,1,4),'f4'),{0:np.array([uv,basis],'f4')},{},{},size=(size,size),scene_textures={slot:dict(rgba8_mips=images,srgb=ref['srgb'])},scene_samplers=sampler_bytes)
                    delta=abs(actual-expected);norm=delta/(1+abs(expected));idx=np.unravel_index(np.argmax(norm),norm.shape)
                    if name not in ('lod',):assert np.isfinite(actual).all()and np.isfinite(expected).all(),(kind,name,size,uv,basis)
                    row=dict(kind=kind,mode=name,size=size,uv=uv,basis=basis,max_error=float(delta.max()),normalized_error=float(norm.max()),mean_error=float(np.mean(delta,dtype=np.float64)),above_005=int(np.any(norm>.005,axis=-1).sum()),worst_index=idx,expected_worst=expected[idx[0],idx[1]].tolist(),actual_worst=actual[idx[0],idx[1]].tolist())
                    if name=='lod':row['raw_lambda_absolute_error']=float(delta[...,1].max())
                    row['worst_index']=[int(i)for i in idx];rows.append(row)
                    key=f'{kind}-{name}-{size}-'+','.join(str(x)for x in (*uv,*basis))
                    arrays[key+'-native']=expected;arrays[key+'-gl']=actual
                    fbo.release()
                vao.release();program.release()
            tex.release()
    finally:oracle.close();ctx.release()
    np.savez_compressed(output/'intermediates.npz',**arrays)
    raw_lod_max=max(r['raw_lambda_absolute_error']for r in rows if r['mode']=='lod'and any(r['uv'][:2]))
    maximum=max(r['normalized_error']for r in rows if r['mode']=='production_aniso_bias_mix')
    report=dict(status='passed'if maximum<.005 else 'failed',scope=__doc__,sampler=samplers[2],bindings=descriptors,rows=rows,mip_sha256=hashes,engineering_tolerance=.005,nondegenerate_raw_lod_max_error=raw_lod_max,zero_gradient_note='D3D raw lambda -64.5 versus GL negative FLT_MAX sentinel; original and production magnification samples remain exactly equal',production_sample_max_normalized_error=maximum,production_include_sha256=hashlib.sha256(production_path.read_bytes()).hexdigest(),production_helper_sha256=hashlib.sha256(production_helper.encode()).hexdigest(),source_ps_sha256=hashlib.sha256((FOLDER/'80CFA916_Pixel.bin').read_bytes()).hexdigest())
    (output/'diagnostic.json').write_text(json.dumps(report,indent=2),encoding='utf8')
    print(json.dumps({name:max(r['normalized_error']for r in rows if r['mode']==name) for name in modes},indent=2))
    if maximum>=.005:raise SystemExit(1)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',required=True);a=p.parse_args();run(a.out)
