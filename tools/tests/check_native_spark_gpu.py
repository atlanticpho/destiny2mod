"""Compare translated stages to the *original DXBC* executed by D3D11 hardware."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import sys
from pathlib import Path
import numpy as np

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl
from native_d3d_oracle import Oracle
from native_particle_step_inputs import apply as apply_step

ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx/spark')
ORIGINAL=_project_path(ROOT/'art/abilities/d2_grenades_86657/shaders')
TAGS={'birth':'80FA395E','update':'80FEA909','prepare':'80FEA903'}


def constants(stage,count,time=0,seed=0,dt=1/60):
    sizes={'birth':80,'update':152,'prepare':79}
    cb=np.zeros((sizes[stage],4),np.float32)
    cb[77 if stage!='prepare' else 76,0]=count
    if stage=='birth':
        cb[14,0]=seed
        transforms=np.zeros((64,4),np.float32);transforms[32:,3]=1
        return {0:cb,9:transforms,10:np.zeros((3,4),np.float32)}
    if stage=='update':
        cb[0,0]=1e-6 # Empty host scene: reconstructed depth is far away.
        cb[3,2]=time;apply_step(61,cb,dt)
        view=np.zeros((13,4),np.float32);view[:4]=np.eye(4);view[7,:3]=[0,0,8]
        return {0:cb,12:view}
    cb[1,0]=3 # Unresolved external scalar: explicitly shared diagnostic input.
    return {0:cb}


def gpu(ctx,program,values,count,data=None,stride=5):
    for slot,rows in values.items():program[f'cb{slot}'].write(rows.tobytes())
    inp=ctx.buffer(data.tobytes() if data is not None else bytes(16));inp.bind_to_storage_buffer(0)
    out=ctx.buffer(bytes(count*stride*16));out.bind_to_storage_buffer(1)
    program.run(group_x=(count+63)//64);ctx.memory_barrier()
    result=np.frombuffer(out.read(),np.float32).copy().reshape(count,stride,4)
    inp.release();out.release();return result


def main():
    ctx=moderngl.create_standalone_context(require=430);oracle=Oracle()
    shaders={s:ctx.compute_shader((ASSETS/f'{s}.comp').read_text()) for s in TAGS}
    binary={s:(ORIGINAL/f'{tag}.dxbc').read_bytes() for s,tag in TAGS.items()}
    results=[];capture={}
    try:
        for count,seed in [(1,0),(25,0),(64,923),(65,98765)]:
            cb=constants('birth',count,seed=seed)
            actual=gpu(ctx,shaders['birth'],cb,count)
            expected=oracle.execute(binary['birth'],cb,count)
            check('birth',count,seed,actual,expected,results)
            # RNG channels are integer-sensitive and must match exactly, not just visually.
            assert np.array_equal(actual[:,3:],expected[:,3:]),'RNG register conversion mismatch'
            current=expected
            for frame in range(96):
                time=frame/60
                cb=constants('update',count,time=time)
                actual=gpu(ctx,shaders['update'],cb,count,current)
                expected=oracle.execute(binary['update'],cb,count,current,empty_scene=True)
                check('update',count,seed,actual,expected,results,frame)
                current=expected
                if frame in (0,3,12,30,60,95):
                    cb=constants('prepare',count)
                    render=gpu(ctx,shaders['prepare'],cb,count,current,7)
                    reference=oracle.execute(binary['prepare'],cb,count,current,stride=7)
                    check('prepare',count,seed,render,reference,results,frame)
                    if count==25:capture[f'frame_{frame}']=render
            assert (current[:,1,3] > .999).all(),'Particles must expire through native normalized age'
        # Compile native VS + PS as well; the dynamics images below use these exact stages.
        render=ctx.program(vertex_shader=(ASSETS/'vertex.vert').read_text(),fragment_shader=(ASSETS/'spark.frag').read_text())
        render.release()
        output=_project_path(ROOT/'build/native-spark-checks');output.mkdir(parents=True,exist_ok=True)
        np.savez(output/'native_frames.npz',**capture)
        report=dict(gpu=ctx.info['GL_RENDERER'],reference='Original DXBC, D3D11 hardware device',
                    cases=len(results),max_abs_error=max(x['max_abs'] for x in results),results=results,
                    native_shader_math_verified=True,host_externs_verified=False,scene_collision_verified=False,
                    grenade_binding_verified=False,minecraft_in_game_verified=False)
        (output/'report.json').write_text(json.dumps(report,indent=2)+'\n')
        print(json.dumps({k:v for k,v in report.items() if k!='results'}))
    finally:
        oracle.close()
        for shader in shaders.values():shader.release()
        ctx.release()


def check(stage,count,seed,actual,expected,results,frame=None):
    assert np.isfinite(actual).all(),(stage,count,seed,frame,'nonfinite GPU')
    assert np.isfinite(expected).all(),(stage,count,seed,frame,'nonfinite original')
    err=np.abs(actual-expected)
    # Float fused-operation/trig implementations can differ between GL and D3D11.
    tolerance=.002+np.abs(expected)*.00015
    if not (err<=tolerance).all():
        idx=np.unravel_index(np.argmax(err/tolerance),err.shape)
        raise AssertionError((stage,count,seed,frame,idx,float(actual[idx]),float(expected[idx]),float(err.max())))
    results.append(dict(stage=stage,count=count,seed=seed,frame=frame,max_abs=float(err.max())))


if __name__=='__main__':main()
