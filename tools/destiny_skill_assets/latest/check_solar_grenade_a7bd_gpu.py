"""Execute the new three-kernel group once on GL43, outside Minecraft.

Pins all candidate resources, compiles the original raster pair and runs the
source volume-driven simulation to its original life. No visibility or MC
event acceptance is inferred from this hardware/SSBO check.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import struct
import sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
import numpy as np
import moderngl
import prepare_solar_grenade_field_owner as io

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--candidate',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    if _project_path(Path(io.wp(a.out))).exists():raise FileExistsError('Fresh check output required')
    base=a.candidate/'resources/assets/destiny2mod';receipt=io.read(a.candidate/'receipt.json')
    for row in receipt['files']:
        p=a.candidate/'resources'/_project_path(Path(row['path'])).relative_to('src/main/resources')
        if io.ref(p)['sha256']!=row['sha256']:raise ValueError('Candidate changed')
    profile=io.read(base/'native_skills/vfx/solar_grenade_a7bd_compute_profile.json')
    report=dict(schema=1,candidate=io.ref(a.candidate/'receipt.json'),tool=io.ref(__file__),passed=False,MC_run=False,visual_acceptance=False,source_schedule_recovered=False)
    ctx=moderngl.create_standalone_context(require=430)
    try:
        report['GL_renderer']=ctx.info['GL_RENDERER'];report['GL_version']=ctx.info['GL_VERSION']
        kernels={r:ctx.compute_shader(io.raw(base/k['resource'].split(':')[1]).decode('utf-8')) for r,k in profile['kernels'].items()}
        raster=profile['raster']['shader'].split(':')[1]
        pair=ctx.program(vertex_shader=io.raw(base/f'shaders/core/{raster}.vsh').decode('utf-8'),fragment_shader=io.raw(base/f'shaders/core/{raster}.fsh').decode('utf-8'))
        report['raster_linked']=True
        v=profile['volume'];volume=ctx.texture3d((v['width'],v['height'],v['depth']),4,io.raw(base/v['resource'].split(':')[1]),dtype='f1')
        volume.filter=(moderngl.LINEAR,moderngl.LINEAR);volume.repeat_x=volume.repeat_y=volume.repeat_z=True;volume.use(location=0)
        kernels['update']['C_t1_s1'].value=0
        states=[ctx.buffer(reserve=64*3*16),ctx.buffer(reserve=64*3*16)];prepared=ctx.buffer(reserve=64*4*16);counter=ctx.buffer(b'\0'*8);counter.bind_to_storage_buffer(3)
        def expr(n,p):
            if n['op']=='input':return p[f"{n['extern']}:{n['index']}:{n['kind']}"]
            if n['op']=='swizzle':return expr(n['arg'],p)[n['components']]
            raise ValueError('Unbound TFX expression '+n['op'])
        def dispatch(role,input_buffer,output_buffer,dt):
            k=profile['kernels'][role];shader=kernels[role]
            scalar=lambda value:np.full(4,value,dtype=np.float32)
            providers={f"26:{r['register']}:vec4":np.array(r['expression']['value'],np.float32) for r in profile['cpu_generic_rows']}
            providers.update({'27:77:float':scalar(1),'27:71:float':scalar(0),'27:78:float':scalar(dt),'27:79:float':scalar(0),'27:82:float':scalar(12345),
                '27:83:float':scalar(0),'27:84:float':scalar(1),'27:1:mat4':np.eye(4,dtype=np.float32).flatten(),'80:32:float':scalar(64),'80:5:vec4':scalar(0)})
            for name,rows in k['register_arrays'].items():
                data=np.zeros((rows,4),np.float32)
                if name=='C_cb0':
                    data[:]=np.array(k['source_static_rows'][:rows],np.float32)
                    for row,spec in k['source_tfx_AST']['outputs'].items():
                        value=expr(spec['expression'],providers);start=int(row)*4;data.reshape(-1)[start:start+len(value)]=value
                elif name=='C_cb9':
                    data[:,3]=1
                    for slot,pair in profile['mc_policy']['emitter_local_frames'].items():
                        data[int(slot)]=pair[0];data[int(slot)+32]=pair[1]
                elif name=='C_cb10':
                    slots=profile['mc_policy']['emitter_transform_slots'][role]
                    if len(slots)!=rows:raise ValueError('Source selector extent changed')
                    data[:,0]=slots
                else:raise ValueError('Unknown kernel array '+name)
                shader[name].write(data.tobytes())
            input_buffer.bind_to_storage_buffer(0);output_buffer.bind_to_storage_buffer(1)
            shader.run(group_x=1);ctx.memory_barrier()
        dispatch('birth',states[1],states[0],0)
        snapshots=[];current=0
        for step in range(46):
            if step:
                dispatch('update',states[current],states[1-current],1/60);current=1-current
            counter.write(struct.pack('<I',0),offset=0);dispatch('prepare',states[current],prepared,1/60)
            if step in [0,1,15,30,45]:
                state=np.frombuffer(states[current].read(),np.float32).reshape(64,3,4);render=np.frombuffer(prepared.read(),np.float32).reshape(64,4,4)
                if not np.isfinite(state).all() or not np.isfinite(render).all():raise ValueError('Nonfinite original GPU state/prepared output')
                # Native birth extent is at most4.1; source bounded unit-force
                # integration cannot legitimately jump to millions of units.
                if np.max(np.abs(state[:,1,:3]))>8:raise ValueError('Source motion escaped the conservative8-unit bound; inspect integer/sign semantics')
                live,births=struct.unpack('<2I',counter.read())
                if births!=64:raise ValueError('Single-birth counter differs')
                snapshots.append(dict(step=step,seconds=step/60,births=births,live=live,age_range=[float(state[:,0,3].min()),float(state[:,0,3].max())],
                    position_min=state[:,1,:3].min(axis=0).tolist(),position_max=state[:,1,:3].max(axis=0).tolist(),prepared_size_range=[float(render[:,2,2].min()),float(render[:,2,2].max())]))
        if not .999< snapshots[-1]['age_range'][0]<1.001:raise ValueError('Source delta/lifetime update differs')
        report.update(passed=True,compiled_compute_kernels=3,source_volume=io.ref(base/v['resource'].split(':')[1]),dispatches=1+45+46,snapshots=snapshots,
            finite_state_records=64,finite_prepared_records=64,respawn=False,actual_GPU_births=64,MC_event_accepted=False,complete_original_effect=False)
    except Exception as e:
        report['error']=str(e);raise
    finally:
        ctx.release();io.save(a.out/'receipt.json',report)
    print(json.dumps(dict(passed=report['passed'],out=str(a.out),GPU_dispatches=report['dispatches'],MC_run=False)))

if __name__=='__main__':main()
