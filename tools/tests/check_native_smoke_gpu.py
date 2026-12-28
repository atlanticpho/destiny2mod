"""Original work[63] VS/PS and four outputs, plus the host single-depth scene adapter."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import struct
import sys
import numpy as np
from PIL import Image,ImageDraw
from check_native_shockwave_gpu import ROOT,ORIGINAL,texture,moderngl,Oracle
from check_native_depth_gpu import projection,copy_depth

ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx/smoke')


def uniforms(camera=(0,0,8)):
    vs={0:np.zeros((102,4),np.float32),11:np.eye(4,dtype='f4'),12:np.zeros((8,4),np.float32)}
    vs[0][[0,81],0]=1;vs[0][101,0]=.3
    vs[12][:4]=np.eye(4);vs[12][4,0]=vs[12][5,1]=1;vs[12][7,:3]=camera
    ps={0:np.zeros((81,4),np.float32),2:np.zeros((6,4),np.float32),8:np.zeros((5,4),np.float32),
        12:np.zeros((13,4),np.float32),13:np.ones((2,4),np.float32)}
    for row in json.loads((ASSETS/'provenance.json').read_text())['ps_defaults']:ps[0][row['register']]=row['value']
    ps[2][5,0]=1
    return vs,ps


def configure(program,vs,ps,clip,w,h):
    for prefix,values in [('vs',vs),('ps',ps)]:
        for slot,value in values.items():
            if f'{prefix}_cb{slot}' in program:program[f'{prefix}_cb{slot}'].write(value.tobytes())
    program['HostClip'].write(clip.T.copy().tobytes());program['HostViewport'].value=(w,h)
    program['t0'].value=0;program['t1'].value=1;program['t10'].value=2
    program['HostUseMaterialBuffer'].value=1


def main():
    ctx=moderngl.create_standalone_context(require=430);oracle=Oracle();w,h=192,160
    curves=ctx.compute_shader((ASSETS/'curves.comp').read_text())
    program=ctx.program(vertex_shader=(ASSETS/'vertex.vert').read_text(),fragment_shader=(ASSETS/'pixel.frag').read_text())
    vao=ctx.vertex_array(program,[]);buffer=ctx.buffer(bytes(9*16))
    dds={i:(ASSETS/f'{tag}.dds').read_bytes() for i,tag in enumerate(['80c70b9c','80c70b9a'])}
    textures={i:texture(ctx,b) for i,b in dds.items()}
    targets=[ctx.texture((w,h),4,dtype='f4') for _ in range(4)];fbo=ctx.framebuffer(targets);fbo.use()
    vertex=(ORIGINAL/'shaders/80FEB75E.dxbc').read_bytes();pixel=(ORIGINAL/'shaders/80FEB75C.dxbc').read_bytes()
    meta=json.loads((ASSETS/'provenance.json').read_text())
    samplers={r['slot']:(ORIGINAL/f"raw/{r['buffer']}.bin").read_bytes() for r in meta['samplers'] if r['slot']==2}
    sys.path.insert(0,str(_project_path(ROOT/'tools/destiny_skill_assets')));from grenade_vfx import array
    data=(ORIGINAL/'raw/80BDE33B.bin').read_bytes()
    constants=np.array([struct.unpack_from('<4f',data,o) for o in array(data,0x60,16,0x80800090)])
    checks=[];panels=[];split=0
    try:
        for mode in ['far','covered','split','edge','copied_front','copied_back','host_empty']:
            real=mode.startswith('copied')
            vs,ps=uniforms();ps[12][12]=[w,h,1/w,1/h]
            proj=projection(w,h,60,.1,128);view=np.eye(4,dtype='f4');view[2,3]=-8;clip=proj@view
            if not real:
                vs[12][:4]=np.diag([.15,.15,.05,1]);vs[12][3,2]=.5
            configure(program,vs,ps,clip if real else np.eye(4,dtype='f4'),w,h)
            program['HostUseSceneDepth'].value=int(real)
            program['HostUseSingleDepth'].value=int(real or mode=='host_empty')
            scene=np.zeros((h,w,4),np.float32);scene[:]=[100,100,0,1]
            if mode=='covered':scene[:]=[0,0,0,1]
            if mode=='split':scene[:]=[1.5,10,0,.35]
            if mode=='edge':
                yy,xx=np.mgrid[:h,:w];scene[:,:,0]=xx/w*8;scene[:,:,1]=yy/h*8;scene[:,:,3]=xx/w
            if real:
                distance=2 if mode=='copied_front' else 10;scene[:]=[distance,distance,0,1]
                encoded=np.full((h,w),128/(128-.1)-(128*.1/(128-.1))/distance,np.float32)
                source=ctx.depth_texture((w,h));copied=ctx.depth_texture((w,h));copied.compare_func=''
                source.write(encoded.tobytes());copy_depth(source,copied,w,h);copied.use(3)
                program['HostSceneDepth'].value=3;program['HostInverseProjection'].write(np.linalg.inv(proj).T.copy().tobytes())
            scene_tex=ctx.texture((w,h),4,scene.tobytes(),dtype='f4');scene_tex.filter=(moderngl.NEAREST,moderngl.NEAREST)
            scene_tex.repeat_x=scene_tex.repeat_y=False
            for random in [(.5,.5,.5,.5),(.2,.8,.9,.1)]:
                for phase in [0,.1,.4,.8,1]:
                    curves['NormalizedAge'].value=phase;curves['HostEmitterPhase'].value=phase
                    curves['HostRandom'].value=random
                    buffer.bind_to_storage_buffer(1);curves.run();ctx.memory_barrier()
                    attrs=np.frombuffer(buffer.read(),np.float32).copy().reshape(9,4)
                    assert np.isfinite(attrs).all()
                    size=constants[4,0]+random[0]*(constants[5,0]-constants[4,0])
                    np.testing.assert_allclose(attrs[0],[size,size,0,-1+2*random[0]],atol=1e-6)
                    radius=constants[8,0]+np.clip(np.polyval(constants[7],random[1]),0,1)*(constants[9,0]-constants[8,0])
                    color=constants[14,:3]+np.clip(np.polyval(constants[13],random[1]),0,1)*(constants[15,:3]-constants[14,:3])
                    np.testing.assert_allclose(attrs[6,0],radius,atol=1e-5)
                    np.testing.assert_allclose(attrs[3,:3],color,atol=1e-5)
                    np.testing.assert_allclose(attrs[8,2],constants[27,0]+random[2]*(constants[28,0]-constants[27,0]),atol=1e-6)
                    ps[0][0]=attrs[8]
                    native_vs={k:v.copy() for k,v in vs.items()}
                    if real:
                        native_clip=clip.copy();native_clip[2]=(clip[2]+clip[3])*.5;native_vs[12][:4]=native_clip.T
                    expected=oracle.draw(vertex,pixel,attrs[:8][None],native_vs,ps,dds,(w,h),scene_textures={10:scene},render_targets=4,scene_samplers=samplers)
                    buffer.bind_to_storage_buffer(0)
                    for slot,tex in textures.items():tex.use(slot)
                    scene_tex.use(2);fbo.clear();vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=1)
                    actual=np.stack([np.frombuffer(fbo.read(attachment=i,components=4,dtype='f4'),np.float32).reshape(h,w,4)[::-1] for i in range(4)])
                    assert np.isfinite(actual).all() and np.isfinite(expected).all()
                    error=float(np.max(np.abs(actual-expected)));assert error<.001,(mode,random,phase,error)
                    assert not np.any(actual[2:]) and not np.any(actual[:,:,:,3])
                    if mode in ['far','covered','copied_front','copied_back']:np.testing.assert_array_equal(actual[0],actual[1])
                    if mode in ['covered','copied_front'] or phase in [0,1]:assert not np.any(actual)
                    if mode=='split':split=max(split,float(np.max(np.abs(actual[0]-actual[1]))))
                    checks.append(dict(mode=mode,random=random,phase=phase,max_error=error,peak=float(actual.max())))
                    if random[0]==.5 and mode=='far':
                        rgb=actual[0,:,:,:3];srgb=np.where(rgb<=.0031308,rgb*12.92,1.055*np.maximum(rgb,0)**(1/2.4)-.055)
                        im=Image.fromarray((np.clip(srgb,0,1)*255).astype('u1'));ImageDraw.Draw(im).text((5,5),f'Native smoke / {phase:.2f} / host inputs',fill='white');panels.append(im)
            scene_tex.release()
            if real:source.release();copied.release()
        assert split>.0001 and max(c['peak'] for c in checks)>.001
        out=_project_path(ROOT/'build/native-smoke-checks');out.mkdir(parents=True,exist_ok=True)
        sheet=Image.new('RGB',(w*5,h))
        for i,im in enumerate(panels):sheet.paste(im,(i*w,0))
        sheet.save(out/'native_smoke_frames.png')
        report=dict(reference='Original D3D11 VS/PS, all four outputs; independently evaluated selected source curves',
            cases=len(checks),targets_per_case=4,max_error=max(c['max_error'] for c in checks),checks=checks,
            copied_depth_tested=True,emitter_vm_verified=False,minecraft_in_game_verified=False,complete_explosion=False)
        (out/'report.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps({k:v for k,v in report.items() if k!='checks'}))
    finally:oracle.close();ctx.release()


if __name__=='__main__':main()
