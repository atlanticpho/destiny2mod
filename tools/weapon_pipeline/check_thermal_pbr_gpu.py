"""Execute the shipped Iris UV/MRT thermal shader on actual GL hardware.
Native PS algebra is checked separately by check_thermal_body.py; this checks
its explicit LabPBR adapter, including AO and the zero-emission sentinel.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import sys
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'tools/tests'))]
import moderngl
from native_glsl import load
from source_motion import read,write
from reticle_material import evaluate
from source_dye_pixels import gbuffer
from source_gear_forward import linear,srgb

def run():
    ctx=moderngl.create_standalone_context(require=330)
    path=_project_path(ROOT/'src/main/resources/assets/destiny2mod/shaders/program')
    gpu=ctx.program(vertex_shader=load(path/'source_opaque_pbr.vsh'),geometry_shader=load(path/'source_opaque_pbr.gsh'),fragment_shader=load(path/'source_opaque_pbr.fsh'))
    def setv(k,v):
        if k in gpu:gpu[k]=v
    plane=np.array([[-16,-16,-16,0,0,0,0,1,1,0,0,1],[16,-16,-16,1,0,0,0,1,1,0,0,1],[-16,16,-16,0,1,0,0,1,1,0,0,1],[16,16,-16,1,1,0,0,1,1,0,0,1]],'f4')
    vb=ctx.buffer(plane.tobytes());ib=ctx.buffer(np.array([0,1,2,2,1,3],'u4').tobytes())
    vao=ctx.vertex_array(gpu,[(vb,'3f 2f 3f 4f','Position','AtlasUv','Normal','Tangent')],ib)
    for key in ['OriginalPose','OriginalProjection']:gpu[key].write(np.eye(4,dtype='f4').tobytes())
    gpu['OriginalNormal'].write(np.eye(3,dtype='f4').tobytes())
    for k,v in {'UvTransform':(1,1,0,0),'DefaultTangent':(1,0,0,1),'InvertV':0,'HasTangents':1,'OriginalCcw':1,'OriginalViewport':(16,16),'ProgramMode':94,'SourceGain':1,'VertexColors':0}.items():setv(k,v)
    ts=[ctx.texture((16,16),4,dtype='f4') for _ in range(3)];fbo=ctx.framebuffer(ts)
    tx=[ctx.texture((1,1),4,dtype='f4') for _ in range(4)]
    for i,t in enumerate(tx):t.use(i);setv('Sampler'+str(i),i);setv('PatternLod'+str(i),(0,0,0,0));setv('PatternSample'+str(i),(0,0,int(i==0),0))
    rows=[];negative=[]
    for proof in sorted((_project_path(ROOT/'build/renegades-thermal-body-20261018')).glob('weapon_*.json')):
        weapon=read(proof)['weapon'];data=read(_project_path(ROOT/f'src/main/resources/assets/destiny2_gunpack/native/weapon_{weapon}_lens.json'))
        for layer in data['layers']:
            if layer.get('gear_variant')!=87:continue
            colors=[]
            for ao in [.25,1.]:
                for heat,over,vent in [(0,0,0),(.27,0,0),(.66,0,0),(.93,0,0),(1,1,1),(.25,1,1),(0,0,1)]:
                    values=[np.array([.31,.4,.21,.8]),np.array([.61,.39,ao,.7]),np.array([.73,.2,0,1]),np.array([.2,.4,.6,1])]
                    for t,v in zip(tx,values):t.write(v.astype('f4').tobytes())
                    cb=np.array(layer['cbuffer'],float);inputs={'MC_RENEGADES_HEAT':[heat]*4,'MC_RENEGADES_OVERHEATED':[over]*4,'MC_RENEGADES_VENTING':[vent]*4,'1:0:float':1.25,'1:1:float':1.25}
                    for k,e in layer['time_constants'].items():cb[int(k)]=evaluate(e,inputs)
                    for i,v in enumerate(cb):setv('Cb'+str(i),v)
                    e=cb[1,:3] if abs(cb[2,0]-cb[6,0])<1e-5 else cb[0,:3]
                    if cb[11,0]>.5:e=(values[3][:3]*cb[5,0]+cb[5,1])*cb[0,:3]*cb[6,0]*cb[10,0]
                    e=e*values[0][3];color,parameter,_=gbuffer(linear(values[0][:3])*cb[7,0],e,ao)
                    peak=e.max();radiance=color.max()*(2**(np.clip(parameter*2-1.00784314,0,1)*13-7)-.0078125)
                    glow=max(1,np.floor(np.clip(radiance,0,1)*254+.5))/255 if peak>0 else 1
                    expected=[np.r_[srgb(color),1],np.array([.61,.39,ao,1]),np.array([.7,1,0,glow])]
                    fbo.use();fbo.clear();vao.render(mode=moderngl.TRIANGLES)
                    actual=[np.frombuffer(fbo.read(attachment=i,components=4,dtype='f4'),np.float32).reshape(16,16,4)[8,8].copy() for i in range(3)]
                    error=max(float(abs(a-b).max()) for a,b in zip(actual,expected))
                    rows.append(dict(weapon=weapon,material=layer['material'],heat=heat,overheat=over,vent=vent,ao=ao,max_error=error))
                    if ao==1:colors.append(actual[0])
            negative.append(dict(weapon=weapon,material=layer['material'],cold_to_hot_color_difference=float(abs(colors[0]-colors[4]).max())))
    error=max(r['max_error'] for r in rows)
    result=dict(status='passed' if error<5e-5 else 'failed',renderer=ctx.info['GL_RENDERER'],cases=len(rows),max_error=error,rows=rows,heat_negative_control=negative,actual_client=False,scope=__doc__)
    write(_project_path(ROOT/'build/renegades-thermal-body-20261018/thermal-pbr-gpu.json'),result)
    print(result['status'],len(rows),error,ctx.info['GL_RENDERER'])
    assert error<5e-5
    assert max(r['cold_to_hot_color_difference'] for r in negative)>.01
if __name__=='__main__':run()
