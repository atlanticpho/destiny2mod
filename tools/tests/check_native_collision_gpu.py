"""Native collision DXBC versus translated GLSL with independently defined scene planes."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import numpy as np
import check_native_spark_gpu as primary
import check_native_secondary_spark_gpu as secondary
from check_native_depth_gpu import projection,copy_depth

ROOT=primary.ROOT


def camera_view(eye):
    eye=np.array(eye,dtype=np.float64);back=eye/np.linalg.norm(eye)
    right=np.cross([0,1,0],back);right/=np.linalg.norm(right);up=np.cross(back,right)
    view=np.eye(4);view[:3,:3]=np.stack([right,up,back]);view[:3,3]=-view[:3,:3]@eye
    return view.astype('f4')


def plane_scene(w,h,proj,view,normal,scenario):
    yy,xx=np.mgrid[:h,:w]
    rays=np.stack([(2*(xx+.5)/w-1)/proj[0,0],(1-2*(yy+.5)/h)/proj[1,1],-np.ones((h,w))],axis=-1)
    inverse=np.linalg.inv(view);eye=inverse[:3,3];local_rays=rays@inverse[:3,:3].T
    divisor=local_rays@normal
    linear=-np.dot(eye,normal)/np.where(abs(divisor)>1e-12,divisor,1e-12)
    if scenario=='occluder':linear=np.where(xx<w//2,(.7-np.dot(eye,normal))/divisor,linear)
    valid=(linear>.1)&(linear<128)
    if scenario=='sky':valid[:]=False
    if scenario=='edge':valid&=xx>=w//2
    # Independently encode the exact plane normal and reciprocal linear depth for D3D.
    normals=np.ones((h,w,4),np.float32);normals[:,:,:3]=normal*.5+.5
    normals[~valid]=[.5,.5,1,1]
    depth=np.zeros((h,w,4),np.float32);depth[:,:,0]=np.where(valid,np.maximum(1/linear-1e-6,0),0)
    encoded=np.where(valid,128/(128-.1)-(128*.1/(128-.1))/linear,1).astype('f4')
    return normals,depth,encoded


def main():
    ctx=primary.moderngl.create_standalone_context(require=430);oracle=primary.Oracle();checks=[];continuous=[]
    try:
        for node,module,stride in [(61,primary,5),(62,secondary,6)]:
            update=ctx.compute_shader((module.ASSETS/'update.comp').read_text())
            binary=(module.ORIGINAL/f"{module.TAGS['update']}.dxbc").read_bytes()
            birth=(module.ORIGINAL/f"{module.TAGS['birth']}.dxbc").read_bytes()
            for w,h,fov,eye in [(160,120,60,(0,3,8)),(321,241,90,(3,4,8)),(960,540,60,(3,4,8))]:
                proj=projection(w,h,fov,.1,128);view=camera_view(eye);clip=proj@view
                update['HostUseSceneCollision'].value=1;update['HostSceneDepth'].value=3
                update['HostInverseProjection'].write(np.linalg.inv(proj).T.copy().tobytes())
                update['HostInverseClip'].write(np.linalg.inv(clip).T.copy().tobytes())
                source=ctx.depth_texture((w,h));copied=ctx.depth_texture((w,h));copied.compare_func=''
                for normal_tuple in [(0,0,1),(0,1,0),(.3,.4,1)]:
                    normal=np.array(normal_tuple,dtype='f4');normal/=np.linalg.norm(normal)
                    tangent=np.cross([0,1,0],normal)
                    if np.linalg.norm(tangent)<.1:tangent=np.array([1.,0,0])
                    tangent/=np.linalg.norm(tangent)
                    for scenario in ['cross','miss','sky','offscreen','edge','occluder','disabled']:
                        update['HostUseSceneCollision'].value=0 if scenario=='disabled' else 1
                        scene=plane_scene(w,h,proj,view,normal,scenario)
                        source.write(scene[2][::-1].copy().tobytes());copy_depth(source,copied,w,h);copied.use(3)
                        state=oracle.execute(birth,module.constants('birth',5,seed=923),5,stride=stride)
                        state[:,0,:3]=-normal*15+tangent*2;state[:,0,3]=100000
                        state[:,1,:3]=normal*(.8 if scenario=='miss' else .12)+np.linspace(-.8,.8,5)[:,None]*tangent
                        if scenario=='offscreen':state[:,1,:3]+=tangent*1000
                        state[:,1,3]=0
                        cb=module.constants('update',5);cb[0][0,:2]=[1e-6,1]
                        cb[12][:4]=clip.T;cb[12][7,:3]=eye;cb[12][12]=[w,h,1/w,1/h]
                        if scenario=='disabled':cb=module.constants('update',5)
                        actual=primary.gpu(ctx,update,cb,5,state,stride)
                        expected=oracle.execute(binary,cb,5,state,stride=stride,scene=scene[:2] if scenario!='disabled' else None,empty_scene=scenario=='disabled')
                        assert np.isfinite(actual).all() and np.isfinite(expected).all()
                        delta=np.abs(actual-expected);error=float(delta.max())
                        # Depth reconstruction at float precision changes finite differences;
                        # normals and velocities are tested numerically, not via a shared normal oracle.
                        tolerance=.01+np.abs(expected)*.0005
                        if not np.all(delta<=tolerance):
                            np.savez(_project_path(ROOT/'build/native-collision-mismatch.npz'),actual=actual,expected=expected,state=state)
                            raise AssertionError((node,w,normal_tuple,scenario,error))
                        if node==62:
                            collisions=int(np.count_nonzero(actual[:,1,3]>0))
                            assert np.array_equal(actual[:,1,3],expected[:,1,3]),'Collision counters differ'
                            if scenario=='cross':assert collisions>=3 and (actual[actual[:,1,3]>0,0,:3]@normal>0).all(),'Expected native reflection'
                            if scenario in ('miss','sky','offscreen','disabled'):assert collisions==0,'Spurious scene collision'
                        else:
                            # Work[61] projects velocity onto the surface rather than reflecting it.
                            collisions=int(np.count_nonzero(actual[:,0,3]==0))
                            assert np.array_equal(actual[:,0,3]==0,expected[:,0,3]==0),'Slide decisions differ'
                            if scenario=='cross':assert collisions>=3 and (np.abs(actual[actual[:,0,3]==0,0,:3]@normal)<.025).all(),'Expected native tangential slide'
                            if scenario in ('miss','sky','offscreen','disabled'):assert collisions==0,'Spurious primary reflection'
                        checks.append(dict(node=node,size=[w,h],fov=fov,normal=normal_tuple,scenario=scenario,max_error=error,collisions=collisions))
                        if scenario=='cross':
                            for frame in range(1,61):
                                if node==61:cb[0][3,2]=frame/60
                                actual=primary.gpu(ctx,update,cb,5,actual,stride)
                                expected=oracle.execute(binary,cb,5,expected,stride=stride,scene=scene[:2])
                                assert np.isfinite(actual).all() and np.isfinite(expected).all(),'Nonfinite continuous collision'
                                if frame in (10,30,60):
                                    drift=float(np.max(np.abs(actual-expected)))
                                    assert np.all(np.abs(actual-expected)<=.02+np.abs(expected)*.0005),(node,w,normal_tuple,frame,drift)
                                    continuous.append(dict(node=node,size=[w,h],normal=normal_tuple,frame=frame,max_error=drift))
                source.release();copied.release()
            update.release()
        out=_project_path(ROOT/'build/native-collision-checks');out.mkdir(parents=True,exist_ok=True)
        report=dict(reference='Original D3D11 update DXBC with analytic plane depth and normals',
            gpu=ctx.info['GL_RENDERER'],cases=len(checks),max_error=max(c['max_error'] for c in checks),checks=checks,
            continuous_cases=len(continuous),max_continuous_error=max(c['max_error'] for c in continuous),continuous=continuous,
            copied_gl_depth=True,normals_reconstructed_from_depth=True,native_collision_instructions_changed=False,
            minecraft_in_game_verified=False,limitations=['Visible opaque depth only','Current depth snapshot during catch-up'])
        (out/'report.json').write_text(json.dumps(report,indent=2)+'\n')
        print(json.dumps({k:v for k,v in report.items() if k not in ('checks','continuous')}))
    finally:oracle.close();ctx.release()


if __name__=='__main__':main()
