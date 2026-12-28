"""Unmodified Uncivil scope PS versus live screen pass plus static dye folding.

Six source dye slots and both coverage branches; constant source texture fixtures
isolate arithmetic. This does not prove preintegrated atlas filtering equivalence.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys,struct
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'tools/tests'))]
import numpy as np,moderngl
from source_motion import read,write,sha
from current_forward_codegen import CATALOG,SCREEN_DYE_PIXEL
from source_gear_forward import shade
from check_ntte_plate_native import NativePlateOracle
from check_native_dye import compile_vs
from native_glsl import load
from reticle_material import decode,evaluate,prune_vector_lanes

def run():
    ctx=moderngl.create_standalone_context(require=330)
    vertex='''#version 150
in vec2 position;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=vec2(position.x,-position.y)*.5+.5;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=vec4(1);gl_Position=vec4(position,0,1);}'''
    fragment=load(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_current.fsh'))
    gl=ctx.program(vertex_shader=vertex,fragment_shader=fragment)
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    textures=[]
    for i in range(12):
        t=ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4');t.use(i);textures.append(t)
        if f'Sampler{i}'in gl:gl[f'Sampler{i}']=i
        if i<7:
            if f'PatternSample{i}'in gl:gl[f'PatternSample{i}']=(0,0,0,0)
            if f'PatternLod{i}'in gl:gl[f'PatternLod{i}']=(0,0,0,0)
    gl['SourceGain']=1;gl['SceneSize']=(64,64);gl['ProgramMode']=93
    target=ctx.simple_framebuffer((64,64),components=4,dtype='f4');target.use()
    spec=read(CATALOG)[SCREEN_DYE_PIXEL];path=_project_path(Path(spec['source']));tag='80D12FEE'
    stage=next(m for m in read(path.parent/'materials.json')if m['material']==tag)['stages']['Pixel']
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    oracle=NativePlateOracle();cases=[]
    try:
        for slot in range(6):
            vs=compile_vs('''struct O{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 u:TEXCOORD3;float4 w:TEXCOORD4;float4 p:SV_POSITION;};
O main(float4 a:TEXCOORD0,uint id:SV_VertexID){O o;float2 p=float2(id&1,id>>1);o.p=float4(p.x*2-1,1-p.y*2,0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,'''+str(slot)+''');o.u=p.xyxy;o.w=float4(0,0,-1,0);return o;}''')
            cb7=np.zeros((63,4),'f4');cb7[[0,3,6]]=[1,1,0,0]
            for s in range(6):
                cb7[9+s*9]=[.3+s*.08,.7-s*.04,.45+s*.03,1]
                cb7[11+s*9]=[.4,0,0,0];cb7[14+s*9]=[.2,.3,.5,1]
                cb7[15+s*9]=[0,1,0,1];cb7[17+s*9]=[.8,0,0,0]
            fields=dict(PrimaryAlbedoTint=cb7[9+slot*9],PrimaryMaterialParams=cb7[11+slot*9],PrimaryWornAlbedoTint=cb7[14+slot*9],PrimaryWornMaterialParameters=cb7[17+slot*9],PrimaryWearRemap=cb7[15+slot*9])
            for coverage in (.1,.8):
                base=np.array([.31,.47,.61]);detail=np.array([.6,.3,.8]);gs=np.array([.2,.4,.6,coverage])
                baked=shade(base,gs,detail,fields,'Primary');baked[3]=float(coverage>=40/255)
                for control in (.2,.65,1.):
                    inputs={}
                    for i in vm['inputs']:
                        if i['kind']=='object_channel':inputs[i['key']]=[control]*4
                        elif i['kind']=='float':inputs[f"{i['extern']}:{i['index']}:float"]=1.25 if i['index']in(0,1)else 0.
                        elif i['kind']=='vec4':inputs[f"{i['extern']}:{i['index']}:vec4"]=[0.]*4
                        elif i['kind']=='global_channel':inputs['global_channel:'+i['key']]=[0.]*4
                    inputs['6A1C27EE']=[1.]*4
                    cb=np.array(stage['cbuffer'],'f4')
                    for key,o in vm['outputs'].items():cb[int(key)]=evaluate(prune_vector_lanes(o['expression']),inputs)
                    for i in range(51):
                        if f'Cb{i}'in gl:gl[f'Cb{i}']=tuple(cb[i])if i<len(cb)else(0,0,0,0)
                    for i,value in enumerate(([*base,1],baked,cb7[9+slot*9])):textures[i].write(np.asarray(value,'f4').tobytes())
                    native={0:[*base,1],2:gs,4:[*detail,1],6:[*detail,1],8:[*detail,1],20:[1]*4,21:np.ones((1,1,1,4),'f4')}
                    samplers={s:struct.pack('<4IfII6f',21,3,3,3,0,1,1,0,0,0,0,0,32)for s in range(1,5)}
                    cb12=np.zeros((15,4),'f4');cb12[12]=[0,0,1/64,1/64];cb12[13]=1
                    cb13=np.ones((13,4),'f4');cb13[12]=[0,0,64,64]
                    expected=oracle.draw(vs,path.read_bytes(),np.zeros((1,1,4),'f4'),{},{0:cb,7:cb7,8:np.ones((8,4),'f4'),12:cb12,13:cb13},{},size=(64,64),scene_textures=native,scene_samplers=samplers)
                    target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                    actual=np.frombuffer(target.read(components=4,dtype='f4'),'f4').reshape(64,64,4)[::-1]
                    error=float(np.nanmax(np.abs(expected-actual)/(1+np.abs(expected))))
                    finite=bool(np.isfinite(actual).all()and np.isfinite(expected).all())
                    row=dict(slot=slot,coverage=coverage,control=control,error=error,finite=finite,native_visible=int(np.count_nonzero(np.max(expected[...,:3],axis=-1)>1e-6)))
                    cases.append(row)
                    if error>.005 or not finite:print('MISMATCH',row,flush=True)
    finally:oracle.close();ctx.release()
    result=dict(scope=__doc__,cases=cases,shader_sha256=sha(fragment.encode()),passed=all(c['finite']and c['error']<.005 for c in cases))
    write(_project_path(ROOT/'build/renegades-full-motion-20261018/current-screen-dye-gpu.json'),result)
    print('CURRENT_SCREEN_DYE_GPU',result['passed'],len(cases),max(c['error']for c in cases))
    if not result['passed']:raise AssertionError('Original scope DXBC mismatch')
if __name__=='__main__':run()
