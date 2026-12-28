"""Owned unmodified DXBC versus generated GLSL; deterministic interpolant fixtures.

This verifies arithmetic/branches, not gameplay producers or in-game appearance.
Uniform texture fixtures deliberately separate arithmetic from source art sampling.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys,struct,time
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests'))]
import numpy as np,moderngl,glcontext
from source_motion import read,write,sha
from current_forward_codegen import CATALOG
from check_ntte_plate_native import NativePlateOracle
from check_native_dye import compile_vs
from native_glsl import load
from reticle_material import decode,evaluate,prune_vector_lanes
from check_bow_arrow_lifecycle_gpu import f32

def run(variants=None,output=None):
    ctx=moderngl.create_standalone_context(require=330)
    vertex='''#version 150
in vec2 position;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=position*.5+.5;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=vec4(-.4,0,.4,.8);gl_Position=vec4(position,0,1);}'''
    fragment_template=load(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_current.fsh'))
    positions=ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes())
    textures=[];fixture=[.31,.47,.61,.83]
    for i in range(12):
        t=ctx.texture((1,1),4,np.array(fixture,'f4').tobytes(),dtype='f4');t.use(i);textures.append(t)
    target=ctx.simple_framebuffer((64,64),components=4,dtype='f4');target.use()
    oracle=NativePlateOracle();cases=[];compilations=[]
    try:
        for pixel,spec in read(CATALOG).items():
            if variants is not None and spec['variant'] not in variants:continue
            if spec.get('static_screen_dye'):continue # separate six-slot coverage proof
            fragment=fragment_template.replace('#version 150','#version 150\n#define D2_CURRENT_VARIANT '+str(spec['variant']),1)
            started=time.perf_counter();gl=ctx.program(vertex_shader=vertex,fragment_shader=fragment)
            compilations.append(dict(variant=spec['variant'],seconds=time.perf_counter()-started,sha256=sha(fragment.encode())))
            print('COMPILED',spec['variant'],compilations[-1]['seconds'],flush=True)
            vao=ctx.simple_vertex_array(gl,positions,'position')
            for i in range(12):
                if f'Sampler{i}'in gl:gl[f'Sampler{i}']=i
                if i<7:
                    if f'PatternSample{i}'in gl:gl[f'PatternSample{i}']=(0,0,0,0)
                    if f'PatternLod{i}'in gl:gl[f'PatternLod{i}']=(0,0,0,0)
            if 'ViewTangent'in gl:gl['ViewTangent']=(1,0,0,1)
            if 'SourceGain'in gl:gl['SourceGain']=1
            path=_project_path(Path(spec['source']));tag=path.stem.split('_')[0];m=next(m for m in read(path.parent/'materials.json')if m['material']==tag)
            color='TEXCOORD8'in path.with_suffix('.hlsl').read_text()
            vs=compile_vs('''struct O{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 u:TEXCOORD3;float4 w:TEXCOORD4;'''+('float4 c:TEXCOORD8;'if color else '')+'''float4 p:SV_POSITION;};
O main(float4 a:TEXCOORD0,uint id:SV_VertexID){O o;float2 p=float2(id&1,id>>1);o.p=float4(p.x*2-1,1-p.y*2,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.u=p.xyxy;o.w=float4(0,0,-1,0);'''+('o.c=float4(.3,.5,.7,.9);'if color else '')+'return o;}')
            stage=m['stages']['Pixel'];vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
            for control in(.2,.65,1.):
                inputs={}
                for i in vm['inputs']:
                    if i['kind']=='object_channel':inputs[i['key']]=[control]*4
                    elif i['kind']=='float':inputs[f"{i['extern']}:{i['index']}:float"]=1.25 if i['index']in(0,1)else .75
                    elif i['kind']=='vec4':inputs[f"{i['extern']}:{i['index']}:vec4"]=[1.]*4
                    elif i['kind']=='global_channel':inputs['global_channel:'+i['key']]=[0.]*4
                cb=np.array(stage['cbuffer'],'f4')
                with np.errstate(divide='ignore',invalid='ignore'):
                    for key,o in vm['outputs'].items():cb[int(key)]=f32(o['expression'],inputs)
                for i in range(51):
                    if f'Cb{i}'in gl:gl[f'Cb{i}']=tuple(cb[i])if i<len(cb)else(0,0,0,0)
                if 'ProgramMode'in gl:gl['ProgramMode']=spec['variant']+7
                native={15:[1]*4,20:[1]*4,21:np.ones((1,1,1,4),'f4')}
                native.update({slot:fixture for slot,sampler in spec['samples']})
                samplers={s:struct.pack('<4IfII6f',21,3,3,3,0,1,1,0,0,0,0,0,32)for _,s in spec['samples']}
                cb12=np.zeros((15,4),'f4');cb12[12:14]=1
                expected=oracle.draw(vs,path.read_bytes(),np.zeros((1,1,4),'f4'),{},
                    {0:cb,8:np.ones((8,4),'f4'),12:cb12,13:np.ones((2,4),'f4')},{},size=(64,64),scene_textures=native,scene_samplers=samplers)
                target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                actual=np.frombuffer(target.read(components=4,dtype='f4'),'f4').reshape(64,64,4)
                delta=np.abs(expected-actual)/(1+np.abs(expected))
                error=float(np.nanmax(delta));finite=bool(np.isfinite(actual).all()and np.isfinite(expected).all())
                row=dict(material=tag,variant=spec['variant'],control=control,error=error,finite=finite,native_visible=int(np.count_nonzero(np.max(expected[...,:3],axis=-1)>1e-6)),native_peak=float(expected.max()),gl_peak=float(actual.max()))
                cases.append(row)
                if error>.005 or not finite:print('MISMATCH',row,flush=True)
            vao.release();gl.release()
    finally:oracle.close();ctx.release()
    result=dict(scope=__doc__,cases=cases,shader_sha256=sha(fragment_template.encode()),compilations=compilations,passed=all(c['finite']and c['error']<.005 for c in cases))
    if not cases:raise ValueError('No GPU cases selected')
    write(Path(output) if output else _project_path(ROOT/'build/renegades-full-motion-20261018/current-forward-gpu.json'),result)
    print('CURRENT_FORWARD_GPU',result['passed'],len(cases),max(c['error']for c in cases))
    if not result['passed']:raise AssertionError('Original DXBC mismatch')
if __name__=='__main__':
    import argparse
    parser=argparse.ArgumentParser();parser.add_argument('--variants',nargs='+',type=int);parser.add_argument('--output')
    args=parser.parse_args();run(args.variants,args.output)
