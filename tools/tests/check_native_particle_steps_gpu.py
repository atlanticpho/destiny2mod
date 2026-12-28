"""Exercise recovered clock aliases, native damping and force integration on both APIs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import numpy as np
from PIL import Image,ImageDraw
import check_native_spark_gpu as primary
import check_native_secondary_spark_gpu as secondary
from native_particle_step_inputs import REGISTERS

ROOT=primary.ROOT


def main():
    ctx=primary.moderngl.create_standalone_context(require=430);oracle=primary.Oracle()
    checks=[];analytical=[];curves=[]
    try:
        for node,module,stride,force_slot in [(61,primary,5,150),(62,secondary,6,133)]:
            shader=ctx.compute_shader((module.ASSETS/'update.comp').read_text())
            source=(module.ORIGINAL/f"{module.TAGS['update']}.dxbc").read_bytes()
            birth=(module.ORIGINAL/f"{module.TAGS['birth']}.dxbc").read_bytes()
            initial=oracle.execute(birth,module.constants('birth',25,seed=923),25,stride=stride)
            for dt in [0,1/120,1/60,1/30]:
                for force in [(0,0,0),(0,-9.8,0),(2,1,-3)]:
                    actual=initial.copy();reference=initial.copy()
                    velocity=initial[:,0,:3].astype(np.float64)
                    position=initial[:,1,:3].astype(np.float64)
                    for frame in range(60):
                        values=module.constants('update',25,time=frame*dt,dt=dt)
                        values[0][force_slot,:3]=force
                        actual=primary.gpu(ctx,shader,values,25,actual,stride)
                        reference=oracle.execute(source,values,25,reference,empty_scene=True,stride=stride)
                        if node==62:
                            # Independent recurrence from the original update instructions:
                            # (velocity + 0.75 * externalForce * dt) * (1 - clamp(dt)).
                            velocity=(velocity+np.array(force)*np.float32(dt)*.75)*(1-np.float32(dt))
                            position+=velocity*np.float32(dt)
                        if frame in (0,29,59):
                            primary.check(f'{node}/dt={dt}/force={force}',25,923,actual,reference,checks,frame)
                            if node==62:
                                error=max(float(np.max(np.abs(actual[:,0,:3]-velocity))),float(np.max(np.abs(actual[:,1,:3]-position))))
                                assert error<.0002,(dt,force,frame,error)
                                analytical.append(dict(dt=dt,force=force,frame=frame,max_error=error))
                    if node==62 and force==(0,0,0) and dt>0:
                        ratio=float(np.linalg.norm(actual[0,0,:3])/np.linalg.norm(initial[0,0,:3]))
                        assert abs(ratio-(1-dt)**60)<1e-5,'Shared clock failed to drive native damping'
            shader.release()
        # Full-lifetime comparison to the previous missing-damping inputs, on original D3D11.
        source=(secondary.ORIGINAL/'80FEA377.dxbc').read_bytes()
        initial=oracle.execute((secondary.ORIGINAL/'815795E3.dxbc').read_bytes(),secondary.constants('birth',1,seed=1),1,stride=6)
        corrected=initial.copy();previous=initial.copy()
        for frame in range(481):
            curves.append(dict(time=frame/60,corrected_speed=float(np.linalg.norm(corrected[0,0,:3])),
                previous_speed=float(np.linalg.norm(previous[0,0,:3])),
                corrected_distance=float(np.linalg.norm(corrected[0,1,:3])),previous_distance=float(np.linalg.norm(previous[0,1,:3]))))
            if frame==480:break
            cb=secondary.constants('update',1);corrected=oracle.execute(source,cb,1,corrected,empty_scene=True,stride=6)
            cb[0][132]=0;cb[0][134]=0
            previous=oracle.execute(source,cb,1,previous,empty_scene=True,stride=6)
        assert curves[-1]['corrected_speed']<curves[0]['corrected_speed']*.001
        assert curves[-1]['corrected_distance']<curves[-1]['previous_distance']*.15
        out=_project_path(ROOT/'build/native-particle-step-checks');out.mkdir(parents=True,exist_ok=True)
        report=dict(reference='Unmodified D3D11 DXBC, GL translation and independent node-62 recurrence',
            gpu=ctx.info['GL_RENDERER'],cases=len(checks),analytical_cases=len(analytical),
            max_error=max(c['max_abs'] for c in checks),max_analytical_error=max(c['max_error'] for c in analytical),
            step_registers=REGISTERS,checks=checks,analytical=analytical,speed_comparison=curves,
            force_inputs='Explicit diagnostic vectors; runtime force remains zero',
            native_force_value_verified=False,minecraft_in_game_verified=False)
        (out/'report.json').write_text(json.dumps(report,indent=2)+'\n')
        # Diagnostic chart, not a rendered effect or original game capture.
        im=Image.new('RGB',(800,360),(20,24,30));draw=ImageDraw.Draw(im)
        draw.text((28,18),'Native work[62] speed / zero host force / original D3D11 shader',fill='white')
        draw.text((28,40),'Before: missing damping step (orange) | Corrected native bindings (cyan)',fill='white')
        draw.line([(50,75),(50,305),(770,305)],fill=(150,150,150))
        for key,color in [('previous_speed',(255,170,70)),('corrected_speed',(50,215,240))]:
            points=[(50+r['time']/8*720,305-r[key]/curves[0]['previous_speed']*210) for r in curves]
            draw.line(points,fill=color,width=3)
        for t in [0,2,4,6,8]:draw.text((45+t/8*720,315),f'{t}s',fill='white')
        draw.text((5,85),'100%',fill='white');draw.text((20,295),'0%',fill='white')
        im.save(out/'native_damping_comparison.png')
        print(json.dumps({k:v for k,v in report.items() if k not in ('checks','analytical','speed_comparison')}))
    finally:oracle.close();ctx.release()


if __name__=='__main__':main()
