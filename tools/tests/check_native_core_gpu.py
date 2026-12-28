"""Original core work[58] VS+PS versus GLSL, including native fades and sRGB sampling."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import numpy as np
from PIL import Image,ImageDraw
from check_native_shockwave_gpu import ROOT,ORIGINAL,texture,moderngl,Oracle

ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx/core')
TAGS=['80c709f4','80c709ea','80c23fcf']


def uniforms(camera=(0,0,8),projection=None):
    vs={0:np.zeros((114,4),np.float32),11:np.eye(4,dtype='f4'),12:np.zeros((8,4),np.float32)}
    vs[0][[0,103,113],0]=1;vs[0][105,0]=90
    vs[12][:4]=np.eye(4) if projection is None else projection
    vs[12][7,:3]=camera
    ps={0:np.zeros((78,4),np.float32),2:np.array([[1e-6,0,0,0]],np.float32),
        12:np.zeros((13,4),np.float32),13:np.ones((2,4),np.float32)}
    ps[0][77,:2]=1
    return vs,ps


def configure(graphics,vs,ps,clip,size):
    for prefix,values in [('vs',vs),('ps',ps)]:
        for slot,data in values.items():
            name=f'{prefix}_cb{slot}'
            if name in graphics:graphics[name].write(data.tobytes())
    graphics['HostClip'].write(clip)
    if 'HostViewport' in graphics:graphics['HostViewport'].value=size
    for slot in range(3):graphics[f't{slot}'].value=slot


def main():
    ctx=moderngl.create_standalone_context(require=430);oracle=Oracle()
    curves=ctx.compute_shader((ASSETS/'curves.comp').read_text())
    graphics=ctx.program(vertex_shader=(ASSETS/'vertex.vert').read_text(),fragment_shader=(ASSETS/'pixel.frag').read_text())
    vao=ctx.vertex_array(graphics,[]);buffer=ctx.buffer(bytes(160))
    data={i:(ASSETS/f'{tag}.dds').read_bytes() for i,tag in enumerate(TAGS)}
    textures={i:texture(ctx,b) for i,b in data.items()}
    target=ctx.texture((256,256),4,dtype='f4');fbo=ctx.framebuffer([target]);fbo.use()
    vertex=(ORIGINAL/'shaders/80FDA81F.dxbc').read_bytes();pixel=(ORIGINAL/'shaders/80FDA821.dxbc').read_bytes()
    curves['HostAxis'].value=(0,1,0)
    checks=[];images=[]
    scenarios=[('base',(0,0,8),(.5,.15,.5)),('near',(0,0,5),(.5,.15,.5)),
               ('oblique',(3,4,8),(.2,.7,.9)),('alternate',(0,0,8),(.9,.95,.1))]
    for scenario,camera,random in scenarios:
        vs,ps=uniforms(camera,np.diag([.45,.45,.1,1]))
        # Keep the entire tilted quad inside the shared D3D [0,1] / GL [-1,1] clip range.
        vs[12][3,2]=.5
        configure(graphics,vs,ps,np.eye(4,dtype='f4').tobytes(),(256,256))
        for phase in [0,.016667,.1,.3,.5,.8,.999,1]:
            curves['NormalizedAge'].value=phase;curves['HostRandom'].value=random
            buffer.bind_to_storage_buffer(1);curves.run();ctx.memory_barrier()
            attrs=np.frombuffer(buffer.read(),np.float32).copy().reshape(1,10,4)
            assert np.isfinite(attrs).all()
            expected=oracle.draw(vertex,pixel,attrs,vs,ps,data,(256,256))
            buffer.bind_to_storage_buffer(0)
            for slot,tex in textures.items():tex.use(slot)
            fbo.clear();vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=1)
            actual=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(256,256,4)[::-1]
            assert np.isfinite(actual).all() and np.isfinite(expected).all()
            error=float(np.max(np.abs(actual-expected)))
            normalized=float(np.max(np.abs(actual-expected)/(1+np.abs(expected))))
            # HDR reaches ~48. Require <=0.5% of (1 + reference radiance),
            # allowing cross-API interpolation/filter precision without clipping HDR.
            if normalized>=.005:
                np.savez(_project_path(ROOT/'build/native-core-mismatch.npz'),actual=actual,expected=expected,attributes=attrs)
            assert normalized<.005,(scenario,phase,error,normalized)
            if phase==1 or scenario=='near':assert not np.any(actual[:,:,:3]),'Native fade failed'
            checks.append(dict(scenario=scenario,phase=phase,max_error=error,normalized_error=normalized,lit_pixels=int(np.count_nonzero(actual[:,:,2]))))
            if scenario=='base':
                srgb=np.where(actual[:,:,:3]<=.0031308,actual[:,:,:3]*12.92,1.055*np.maximum(actual[:,:,:3],0)**(1/2.4)-.055)
                im=Image.fromarray((np.clip(srgb,0,1)*255).astype('u1'));ImageDraw.Draw(im).text((5,5),f'Native core arc / {phase:.3f}',fill='white');images.append(im)
    assert max(r['lit_pixels'] for r in checks)>100
    out=_project_path(ROOT/'build/native-core-checks');out.mkdir(parents=True,exist_ok=True)
    sheet=Image.new('RGB',(1024,512))
    for i,im in enumerate(images):sheet.paste(im,((i%4)*256,(i//4)*256))
    sheet.save(out/'core_frames.png')
    report=dict(reference='Original unmodified D3D11 VS+PS on hardware; identical generated attributes',
                gpu=ctx.info['GL_RENDERER'],cases=len(checks),max_error=max(r['max_error'] for r in checks),
                max_normalized_error=max(r['normalized_error'] for r in checks),checks=checks,
                native_vm_verified=False,minecraft_in_game_verified=False,complete_explosion=False)
    (out/'report.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps({k:v for k,v in report.items() if k!='checks'}));oracle.close()


if __name__=='__main__':main()
