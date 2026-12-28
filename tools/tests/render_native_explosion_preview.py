"""Five shipped layers over 8.1 seconds, with explicit empty host scene inputs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import numpy as np
from PIL import Image,ImageDraw
from check_native_spark_gpu import ROOT,ASSETS,constants,gpu,moderngl
from check_native_shockwave_gpu import texture
from check_native_core_gpu import uniforms as core_uniforms,configure as configure_core,TAGS
from check_native_secondary_spark_gpu import ASSETS as SECONDARY,constants as secondary_constants,uniforms as secondary_uniforms,configure as configure_secondary
from check_native_smoke_gpu import ASSETS as SMOKE,uniforms as smoke_uniforms,configure as configure_smoke


def main():
    ctx=moderngl.create_standalone_context(require=430)
    sparks={n:ctx.compute_shader((ASSETS/f'{n}.comp').read_text()) for n in ['birth','update','prepare']}
    spark=ctx.program(vertex_shader=(ASSETS/'vertex.vert').read_text(),fragment_shader=(ASSETS/'spark.frag').read_text())
    spark_vao=ctx.vertex_array(spark,[])
    secondary_stages={n:ctx.compute_shader((SECONDARY/f'{n}.comp').read_text()) for n in ['birth','update','prepare']}
    secondary=ctx.program(vertex_shader=(SECONDARY/'vertex.vert').read_text(),fragment_shader=(SECONDARY/'pixel.frag').read_text())
    secondary_vao=ctx.vertex_array(secondary,[])
    smoke_curves=ctx.compute_shader((SMOKE/'curves.comp').read_text())
    smoke=ctx.program(vertex_shader=(SMOKE/'vertex.vert').read_text(),fragment_shader=(SMOKE/'pixel.frag').read_text())
    smoke_vao=ctx.vertex_array(smoke,[]);smoke_data=ctx.buffer(bytes(9*16))
    smoke_textures=[texture(ctx,(SMOKE/f'{tag}.dds').read_bytes()) for tag in ['80c70b9c','80c70b9a']]
    directory=ASSETS.parent/'shockwave'
    curves=ctx.compute_shader((directory/'curves.comp').read_text())
    wave=ctx.program(vertex_shader=(directory/'vertex.vert').read_text(),fragment_shader=(directory/'pixel.frag').read_text())
    wave_vao=ctx.vertex_array(wave,[]);wave_data=ctx.buffer(bytes(64))
    core_dir=ASSETS.parent/'core'
    core_curves=ctx.compute_shader((core_dir/'curves.comp').read_text())
    core=ctx.program(vertex_shader=(core_dir/'vertex.vert').read_text(),fragment_shader=(core_dir/'pixel.frag').read_text())
    core_vao=ctx.vertex_array(core,[]);core_data=ctx.buffer(bytes(160))
    core_textures=[texture(ctx,(core_dir/f'{tag}.dds').read_bytes()) for tag in TAGS]
    spark_mask=texture(ctx,(ASSETS.parent/'textures/80c70c86.dds').read_bytes())
    wave_mask=texture(ctx,(directory/'80c704c6.dds').read_bytes());noise=texture(ctx,(directory/'80c709ea.dds').read_bytes())
    target=ctx.texture((640,480),4,dtype='f4');fbo=ctx.framebuffer([target]);fbo.use()
    f=1/np.tan(np.pi/6);near=.1;far=100
    projection=np.array([[f/(640/480),0,0,0],[0,f,0,0],[0,0,-(far+near)/(far-near),-2*far*near/(far-near)],[0,0,-1,0]],dtype='f4')
    view=np.eye(4,dtype='f4');view[2,3]=-8
    clip=(projection@view).T.copy().tobytes()
    vs,ps=smoke_uniforms();configure_smoke(smoke,vs,ps,projection@view,640,480)
    smoke['HostUseSingleDepth'].value=1
    smoke_curves['HostRandom'].value=(.5,.5,.5,.5)
    cb=np.zeros((93,4),np.float32);cb[1,1]=1;cb[77,0]=1;cb[88,0]=1;cb[92,1]=1
    spark['cb0'].write(cb.tobytes());spark['cb11'].write(np.eye(4,dtype='f4').tobytes())
    camera=np.zeros((8,4),np.float32);camera[:4]=np.eye(4);camera[7,:3]=[0,0,8]
    spark['cb12'].write(camera.tobytes());spark['CB13'].value=(1,1,1,1);spark['NativeMask'].value=0;spark['HostClip'].write(clip)
    vs,ps=secondary_uniforms();configure_secondary(secondary,vs,ps,clip)
    camera[4,0]=1;camera[5,1]=1
    cb=np.zeros((77,4),np.float32);cb[2,2]=1;cb[76,0]=1
    for name,data in {'vs_cb0':cb,'vs_cb11':np.eye(4,dtype='f4'),'vs_cb12':camera,
        'ps_cb0':np.array([[1.5,1.5,0,0]],np.float32),'ps_cb2':np.array([[1e-6,0,0,0]],np.float32),
        'ps_cb8':np.zeros((5,4),np.float32),'ps_cb12':np.zeros((13,4),np.float32),'ps_cb13':np.ones((2,4),np.float32)}.items():wave[name].write(data.tobytes())
    wave['HostClip'].write(clip);wave['HostViewport'].value=(640,480);wave['t0'].value=0;wave['t1'].value=1
    curves['ExternalRadius'].value=0;curves['ExternalScale'].value=0
    vs,ps=core_uniforms();configure_core(core,vs,ps,clip,(640,480))
    core_curves['HostAxis'].value=(0,1,0);core_curves['HostRandom'].value=(.5,.15,.5)
    ctx.enable(moderngl.BLEND);ctx.blend_func=(moderngl.ONE,moderngl.ONE)
    state=gpu(ctx,sparks['birth'],constants('birth',25,seed=1),25)
    secondary_state=gpu(ctx,secondary_stages['birth'],secondary_constants('birth',25,seed=1),25,stride=6)
    frames=[];checks=[]
    for frame in range(487):
        age=frame/60
        if frame:
            if frame<=96:state=gpu(ctx,sparks['update'],constants('update',25,time=(frame-1)/60),25,state)
            secondary_state=gpu(ctx,secondary_stages['update'],secondary_constants('update',25),25,secondary_state,6)
        # Preserve 60 Hz simulation; export a manageable 30 fps diagnostic animation.
        if frame%2:continue
        fbo.clear();spark_mask.use(0)
        if frame<=96:
            vertices=gpu(ctx,sparks['prepare'],constants('prepare',25),25,state,7)
            particles=ctx.buffer(vertices.tobytes());particles.bind_to_storage_buffer(0)
            spark_vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=25);particles.release()
        vertices=gpu(ctx,secondary_stages['prepare'],secondary_constants('prepare',25),25,secondary_state,7)
        particles=ctx.buffer(vertices.tobytes());particles.bind_to_storage_buffer(0)
        secondary_vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=25);particles.release()
        if age<.215:
            curves['NormalizedAge'].value=age/.215;wave_data.bind_to_storage_buffer(1);curves.run();ctx.memory_barrier()
            wave_data.bind_to_storage_buffer(0);wave_mask.use(0);noise.use(1)
            wave_vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=1)
        if age<1:
            core_curves['NormalizedAge'].value=age;core_data.bind_to_storage_buffer(1);core_curves.run();ctx.memory_barrier()
            core_data.bind_to_storage_buffer(0)
            for slot,tex in enumerate(core_textures):tex.use(slot)
            core_vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=1)
            smoke_curves['NormalizedAge'].value=age;smoke_curves['HostEmitterPhase'].value=age
            smoke_data.bind_to_storage_buffer(1);smoke_curves.run();ctx.memory_barrier();smoke_data.bind_to_storage_buffer(0)
            for slot,tex in enumerate(smoke_textures):tex.use(slot)
            smoke_vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=1)
        pixels=np.frombuffer(fbo.read(components=3,dtype='f4'),np.float32).reshape(480,640,3)[::-1]
        assert np.isfinite(pixels).all()
        checks.append(dict(time=age,visible_pixels=int((pixels.max(axis=2)>1e-5).sum())))
        srgb=np.where(pixels<=.0031308,pixels*12.92,1.055*np.maximum(pixels,0)**(1/2.4)-.055)
        im=Image.fromarray((np.clip(srgb,0,1)*255).astype('u1'))
        ImageDraw.Draw(im).text((12,12),f'Native spark 61/62 + shockwave + core arc + smoke | {age:.3f} s | offline',fill=(200,200,200))
        frames.append(im)
    assert max(c['visible_pixels'] for c in checks)>10000
    assert checks[-1]['visible_pixels']==0
    out=_project_path(ROOT/'build/native-explosion-checks');out.mkdir(parents=True,exist_ok=True)
    frames[0].save(out/'native_explosion_motion.gif',save_all=True,append_images=frames[1:]+[frames[-1]]*15,duration=[30,30,40]*(len(frames)//3)+[30]*(len(frames)%3+15),loop=0)
    sheet=Image.new('RGB',(1280,960))
    for cell,frame in enumerate([1,3,10,30]):sheet.paste(frames[frame],((cell%2)*640,(cell//2)*480))
    sheet.save(out/'native_explosion_frames.png')
    report=dict(frames=len(frames),peak_pixels=max(c['visible_pixels'] for c in checks),checks=checks,
                minecraft_in_game_verified=False,complete_explosion=False,
                layers=['spark61','secondary_spark62','shockwave59','core_arc58','smoke63'],host_lifetime_seconds={'shockwave':.215,'core_arc':1,'smoke':1},
                native_secondary_spark_lifetime_seconds=[3,8],simulation_hz=60,export_fps=30)
    (out/'report.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps({k:v for k,v in report.items() if k!='checks'}))


if __name__=='__main__':main()
