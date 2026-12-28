"""Work[62] dynamic and raster differential tests against unmodified D3D11 DXBC."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import numpy as np
from check_native_spark_gpu import ROOT,ORIGINAL,gpu,check,moderngl,Oracle
from check_native_shockwave_gpu import texture
from native_particle_step_inputs import apply as apply_step

ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx/secondary_spark')
TAGS={'birth':'815795E3','update':'80FEA377','prepare':'815282A0'}


def constants(stage,count,time=0,seed=0,dt=1/60):
    cb=np.zeros(({'birth':80,'update':135,'prepare':79}[stage],4),np.float32)
    cb[76 if stage=='prepare' else 77,0]=count
    if stage=='birth':
        cb[14,0]=seed
        transforms=np.zeros((64,4),np.float32);transforms[32:,3]=1
        return {0:cb,9:transforms,10:np.zeros((3,4),np.float32)}
    if stage=='update':
        cb[0,0]=1e-6;apply_step(62,cb,dt)
        view=np.zeros((13,4),np.float32);view[:4]=np.eye(4);view[7,:3]=[0,0,8]
        return {0:cb,12:view}
    return {0:cb}


def uniforms(camera=(0,0,8),projection=None,exposure=1):
    vs={0:np.zeros((77,4),np.float32),11:np.eye(4,dtype='f4'),12:np.zeros((8,4),np.float32)}
    vs[0][2,1]=1;vs[0][76,0]=1
    vs[12][:4]=np.eye(4) if projection is None else projection;vs[12][7,:3]=camera
    ps={13:np.ones((2,4),np.float32)};ps[13][1,2:]=exposure
    return vs,ps


def configure(graphics,vs,ps,clip):
    for prefix,values in [('vs',vs),('ps',ps)]:
        for slot,data in values.items():
            name=f'{prefix}_cb{slot}'
            if name in graphics:graphics[name].write(data.tobytes())
    graphics['HostClip'].write(clip);graphics['t0'].value=0


def main():
    ctx=moderngl.create_standalone_context(require=430);oracle=Oracle()
    shaders={s:ctx.compute_shader((ASSETS/f'{s}.comp').read_text()) for s in TAGS}
    binary={s:(ORIGINAL/f'{tag}.dxbc').read_bytes() for s,tag in TAGS.items()}
    results=[];capture={}
    try:
        for count,seed in [(1,0),(25,1),(64,923),(65,98765)]:
            cb=constants('birth',count,seed=seed)
            actual=gpu(ctx,shaders['birth'],cb,count,stride=6)
            current=oracle.execute(binary['birth'],cb,count,stride=6)
            check('birth',count,seed,actual,current,results)
            accumulated=actual
            # Lifetime uses native MAD (cross-API contraction can differ by one ULP).
            # Unscaled random channels must still match bit for bit.
            assert np.array_equal(actual[:,3,1:],current[:,3,1:]) and np.array_equal(actual[:,4:],current[:,4:]),'Native RNG channels differ'
            assert ((current[:,3,0]>=3)&(current[:,3,0]<=8)).all()
            for frame in range(486):
                cb=constants('update',count,time=frame/60)
                actual=gpu(ctx,shaders['update'],cb,count,current,6)
                expected=oracle.execute(binary['update'],cb,count,current,empty_scene=True,stride=6)
                check('update',count,seed,actual,expected,results,frame)
                accumulated=gpu(ctx,shaders['update'],cb,count,accumulated,6)
                current=expected
                if frame in (0,3,12,30,60,95,179,299,419,485):
                    cb=constants('prepare',count)
                    attrs=gpu(ctx,shaders['prepare'],cb,count,current,7)
                    reference=oracle.execute(binary['prepare'],cb,count,current,stride=7)
                    check('prepare',count,seed,attrs,reference,results,frame)
                    check('accumulated_update',count,seed,accumulated,current,results,frame)
                    if count==25:capture[frame]=reference
            assert (current[:,2,0]>.999).all(),'Native lifetime did not expire'
        graphics=ctx.program(vertex_shader=(ASSETS/'vertex.vert').read_text(),fragment_shader=(ASSETS/'pixel.frag').read_text())
        vao=ctx.vertex_array(graphics,[])
        dds=(ASSETS.parent/'textures/80c70c86.dds').read_bytes();mask=texture(ctx,dds)
        target=ctx.texture((256,256),4,dtype='f4');fbo=ctx.framebuffer([target]);fbo.use()
        vertex=(ORIGINAL/'80FDB9E2.dxbc').read_bytes();pixel=(ORIGINAL/'815282A3.dxbc').read_bytes()
        raster=[]
        # Single particle avoids cross-API primitive ordering when native quads overlap.
        for camera,exposure in [((0,0,8),1),((3,4,8),.25),((0,0,8),0)]:
            for frame,attrs in capture.items():
                attrs=attrs[:1].copy()
                # Follow and magnify the original millimetre-width quad. A distant
                # wide shot would silently test mostly empty pixels.
                position=attrs[0,1,:3]
                scale=np.array([4,4,.005],np.float32)
                vs,ps=uniforms(np.array(camera)+position,np.diag([*scale,1]),exposure)
                vs[12][3,:3]=-position*scale;vs[12][3,2]+=.5
                configure(graphics,vs,ps,np.eye(4,dtype='f4').tobytes())
                expected=oracle.draw(vertex,pixel,attrs,vs,ps,{0:dds},(256,256))
                buffer=ctx.buffer(attrs.tobytes());buffer.bind_to_storage_buffer(0);mask.use(0)
                fbo.clear();vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=1)
                actual=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(256,256,4)[::-1]
                assert np.isfinite(actual).all() and np.isfinite(expected).all()
                error=float(np.max(np.abs(actual-expected)))
                normalized=float(np.max(np.abs(actual-expected)/(1+np.abs(expected))))
                assert normalized<.005,(camera,exposure,frame,error,normalized)
                assert not np.any(actual[:,:,1:]),'Original BC4 R001 or zero alpha changed'
                if frame==485 or exposure==0:assert not np.any(actual)
                raster.append(dict(camera=camera,exposure=exposure,frame=frame,max_abs=error,
                    normalized_error=normalized,lit_pixels=int(np.count_nonzero(actual[:,:,0]))))
                buffer.release()
        assert sum(r['lit_pixels']>20 for r in raster)>=10,'Raster tests did not exercise enough visible quads'
        output=_project_path(ROOT/'build/native-secondary-spark-checks');output.mkdir(parents=True,exist_ok=True)
        report=dict(reference='Original DXBC on D3D11 hardware',gpu=ctx.info['GL_RENDERER'],
            dynamic_cases=len(results),raster_cases=len(raster),max_dynamic_error=max(r['max_abs'] for r in results),
            max_raster_normalized_error=max(r['normalized_error'] for r in raster),results=results,raster=raster,
            native_shader_math_verified=True,host_externs_verified=False,scene_collision_verified=False,
            grenade_binding_verified=False,minecraft_in_game_verified=False)
        (output/'report.json').write_text(json.dumps(report,indent=2)+'\n')
        print(json.dumps({k:v for k,v in report.items() if k not in ('results','raster')}))
    finally:
        oracle.close();ctx.release()


if __name__=='__main__':main()
