"""Original arrow PS DXBC versus production GLSL, including native zero widths.

Inputs are explicit source-channel values, not a claim of native gameplay.
IEEE division is retained so collapsed bands are exercised instead of hidden.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import struct
import sys
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')));sys.path.insert(0,str(_project_path(ROOT/'tools/tests')))
import moderngl
from check_native_dye import compile_vs
from check_ntte_plate_native import NativePlateOracle
from source_bow_forward import decode_tfx
from source_motion import read,write,sha


def f32(node,inputs):
    op=node['op']
    if op=='constant':return np.asarray(node['value'],'f4')
    if op=='input':
        key=node['key'] if node['kind']=='object_channel' else f"global_channel:{node['key']}" if 'key'in node else f"{node['extern']}:{node['index']}:{node['kind']}"
        value=inputs[key];return np.full(4,value,'f4') if np.isscalar(value) else np.asarray(value,'f4')
    if 'args'in node:
        a,b=[f32(c,inputs) for c in node['args'][:2]]
        if op=='spline8_chain':
            if not b[0]>=np.float32(node['constants'][8][0]):return a.copy()
            return f32(dict(op='spline8',constants=node['constants'],arg=dict(op='constant',value=b)),inputs)
        if op=='merge':return np.concatenate((a[:node['count']],b[:4-node['count']]))
        if op=='dot':return np.full(4,(a[0]*b[0]+a[2]*b[2])+(a[1]*b[1]+a[3]*b[3]),'f4')
        if op=='cubic':return ((b[0]*a+b[1])*a+b[2])*a+b[3]
        if op in ('lerp','mad'):
            c=f32(node['args'][2],inputs);return b+(a-b)*c if op=='lerp' else a*b+c
        return {'add':np.add,'subtract':np.subtract,'multiply':np.multiply,'divide':np.divide,'min':np.minimum,'max':np.maximum}[op](a,b,dtype=np.float32)
    a=f32(node['arg'],inputs)
    if op=='swizzle':return a[node['components']]
    if op=='saturate':return np.clip(a,0,1)
    if op=='floor':return np.floor(a).astype('f4')
    if op=='fract':return a-np.floor(a)
    if op=='negate':return -a
    if op in ('sincos_rotations','jitter','indexed_random'):
        from particle_curves import Machine
        return Machine({'defaults':[]},{},0).evaluate(dict(op=op,arg=dict(op='constant',value=a.tolist()))).astype('f4')
    if op in ('sin_rotations','cos_rotations'):
        v=a.astype('f8')+(.25 if op=='cos_rotations' else 0)
        v-=np.floor(v+.5);wave=v*(8-16*np.abs(v))
        return (wave*(.225*np.abs(wave)+.775)).astype('f4')
    if op=='wander':
        def wave(v):
            v-=np.floor(v+.5);return v*(8-16*abs(v))
        t=float(a[0]);v=(.5+wave(t*4.08+.92)*wave(t*1.83+.12)*.02
            +wave(t*1.02+.33)*wave(t*3.09+.37)*.02
            +wave(t*(3/5.37)+.26)*wave(t*.39+.16)*.28
            +wave(t*(3/9.67)+.54)*wave(t*.87+.79)*.28)
        return np.full(4,v,'f4')
    if op in ('spline4','spline8'):
        rows=np.asarray(node['constants'],'f4');offset=4 if op=='spline8' and a[0]>=rows[9,0] else 0
        c3,c2,c1,c0=rows[offset:offset+4];knots=rows[9 if offset else 8] if op=='spline8' else rows[4]
        step=a>=knots;active=np.r_[np.logical_xor(step[:-1],step[1:]),step[-1]]
        polynomial=(c3*a+c2)*(a*a)+(c1*a+c0)
        result=np.bitwise_xor.reduce(np.where(active,polynomial,np.float32(0)).view('u4')).view('f4')
        return np.full(4,result,'f4')
    if op=='gradient4':
        rows=np.asarray(node['constants'],'f4');starts=rows[5];ends=np.r_[starts[1:],np.float32(1)]
        weights=np.array([float(x>=s) if e==s else np.clip((x-s)/(e-s),0,1) for x,s,e in zip(a,starts,ends)],'f4')
        out=rows[0].copy()
        for j in range(4):out+=rows[1:5,j]*weights[j]
        return out
    raise ValueError('Unsupported arrow TFX operator '+op)


def run(root,out):
    root=_project_path(Path(root));folder=_project_path(root/'source/lens_effects/materials');tag='80CF63FE'
    material=next(m for m in read(folder/'materials.json') if m['material']==tag);vm=decode_tfx(material['stages']['Pixel'])
    pixel=(folder/f'{tag}_Pixel.bin').read_bytes();oracle=NativePlateOracle();ctx=moderngl.create_standalone_context(require=330)
    production=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_bow_forward.fsh')
    program=ctx.program(vertex_shader='''#version 150
in vec2 position;uniform vec4 InputUv;uniform vec3 InputNormal;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=(position*.5+.5)*InputUv.xy+InputUv.zw;viewPosition=vec3(0,0,-1);viewNormal=InputNormal;vertexTangent=vec4(1);gl_Position=vec4(position,0,1);}''',fragment_shader=__import__('native_glsl').load(production))
    vao=ctx.simple_vertex_array(program,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    texture=ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4')
    for i in range(12):
        texture.use(i)
        if f'Sampler{i}'in program:program[f'Sampler{i}']=i
    program['ProgramMode']=53;program['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes())
    vs=compile_vs('''cbuffer cb0:register(b0){float4 uvTransform;float4 normal;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float4 world:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p.x,-p.y,0,1);o.n=normal;o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4((p*.5+.5)*uvTransform.xy+uvTransform.zw,0,0);o.world=float4(0,0,-1,0);return o;}''')
    cases=[]
    try:
        for control in [0,.001,.01,.2,.65,.675,.7,.72,1]:
            inputs={'07AA2D14':control,'global_channel:25':[0]*4,'1:0:float':.37}
            cb=np.asarray(material['stages']['Pixel']['cbuffer'],'f4')
            with np.errstate(divide='ignore',invalid='ignore'):
                for slot,value in vm['outputs'].items():cb[int(slot)]=f32(value['expression'],inputs)
            for i,value in enumerate(cb):
                if f'Cb{i}'in program:program[f'Cb{i}']=value
            for size,uv in [(1,(1,1,0,0)),(3,(1,1,0,0)),(17,(1,1,0,0)),(32,(.37,.51,.13,.21))]:
                target=ctx.simple_framebuffer((size,size),components=4,dtype='f4');target.use();program['InputUv']=uv
                for normal in [(0,0,1),(.3,.4,.5)]:
                    program['InputNormal']=normal
                    expected=oracle.draw(vs,pixel,np.zeros((1,1,4),'f4'),{0:np.asarray([uv,[*normal,1]],'f4')},
                        {0:cb,12:np.zeros((15,4),'f4'),13:np.ones((2,4),'f4')},{},size=(size,size),
                        scene_textures={15:[1]*4,20:[1]*4,21:np.ones((1,1,1,4),'f4')})
                    target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                    actual=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(size,size,4)
                    if not np.isfinite(expected).all() or not np.isfinite(actual).all():raise AssertionError(('Nonfinite arrow pixel',control,size,expected.tolist(),actual.tolist()))
                    error=float(np.max(np.abs(actual-expected)/(1+np.abs(expected))))
                    cases.append(dict(control=control,size=size,uv=uv,normal=normal,normalized_error=error,native_peak=float(expected.max()),
                        native_visible_pixels=int(np.count_nonzero(np.max(expected[...,:3],axis=-1)>1e-6)),collapsed_native_band=bool(not np.isfinite(cb[8:14]).all())))
                target.release()
    finally:oracle.close();ctx.release()
    maximum=max(c['normalized_error'] for c in cases)
    report=dict(status='passed' if maximum<.005 else 'failed',cases=cases,max_normalized_error=maximum,
        original_pixel_sha256=sha(pixel),production_shader_sha256=sha(__import__('native_glsl').load(production).encode()),
        zero_width_division_retained=True,source_producer_claim=False,acceptance_normalized=.005)
    write(out,report);print('BOW_ARROW_LIFECYCLE_GPU',report['status'],len(cases),maximum)
    if report['status']!='passed':raise AssertionError('Arrow lifecycle shader mismatch')
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root');p.add_argument('--out',required=True);a=p.parse_args();run(a.root,a.out)
