"""Compare the new lightning VS/PS to original DXBC, then render an isolated burst."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import math
import numpy as np
from PIL import Image, ImageDraw
from check_native_shockwave_gpu import ROOT, texture, moderngl, Oracle

SOURCE=_project_path(ROOT/'art/abilities/d2_pulse_86657')
ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx/center_bolts')
TAGS=['80c70b91','80c23fc1','80c23c13','80c70ba6']


def uniforms(camera=(0,0,8)):
    vs={0:np.zeros((97,4),'f4'),11:np.eye(4,dtype='f4'),12:np.zeros((8,4),'f4')}
    vs[0][0,0]=vs[0][96,0]=1
    vs[12][:4]=np.diag([.19,.19,.02,1]);vs[12][3,2]=.5;vs[12][7,:3]=camera
    ps={0:np.zeros((82,4),'f4'),8:np.zeros((5,4),'f4'),13:np.ones((2,4),'f4')}
    ps[0][0,2]=1 # Explicit neutral material extern; original exposure is unresolved.
    ps[0][77,:2]=(1,.25);ps[0][78,:2]=(1,.25);ps[0][81,0]=4
    return vs,ps


def configure(graphics,vs,ps):
    for prefix,values in [('vs',vs),('ps',ps)]:
        for slot,value in values.items():
            key=f'{prefix}_cb{slot}'
            if key in graphics:graphics[key].write(value.tobytes())
    graphics['HostClip'].write(np.eye(4,dtype='f4').tobytes())
    for i in range(4):graphics[f't{i}'].value=i


def main():
    ctx=moderngl.create_standalone_context(require=430);oracle=Oracle()
    curves=ctx.compute_shader((ASSETS/'curves.comp').read_text())
    graphics=ctx.program(vertex_shader=(ASSETS/'vertex.vert').read_text(),fragment_shader=(ASSETS/'pixel.frag').read_text())
    vao=ctx.vertex_array(graphics,[])
    data={i:(ASSETS/f'{t}.dds').read_bytes() for i,t in enumerate(TAGS)}
    textures={i:texture(ctx,b) for i,b in data.items()};textures[1].repeat_x=textures[1].repeat_y=False
    birth=ctx.buffer(np.array([[.6,.8,0,0]],'f4').tobytes());attrs=ctx.buffer(bytes(144))
    fbo=ctx.simple_framebuffer((256,256),components=4,dtype='f4');fbo.use()
    vertex=(SOURCE/'shaders/80FDA5E0.dxbc').read_bytes();pixel=(SOURCE/'shaders/80FEB767.dxbc').read_bytes()
    checks=[]
    for camera in [(0,0,8),(2,1,8),(0,0,2)]:
        vs,ps=uniforms(camera);configure(graphics,vs,ps)
        for seed in [1,19,137,7919]:
            for age in [0,.02,.055,.12]:
                birth.bind_to_storage_buffer(0);attrs.bind_to_storage_buffer(1)
                curves['Elapsed'].value=age;curves['Seed'].value=seed;curves.run();ctx.memory_barrier()
                values=np.frombuffer(attrs.read(),np.float32).reshape(1,9,4).copy()
                assert np.isfinite(values).all()
                ps[0][0,2]=values[0,8,2]
                # Oracle needs native LUT sampler s2. An explicit scene entry enables its s2 defaults.
                expected=oracle.draw(vertex,pixel,values[:,:8,:].copy(),vs,ps,data,(256,256),scene_textures={11:[0,0,0,0]})
                attrs.bind_to_storage_buffer(0)
                for slot,tex in textures.items():tex.use(slot)
                fbo.clear();vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=1)
                actual=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(256,256,4)[::-1]
                assert np.isfinite(actual).all() and np.isfinite(expected).all()
                error=float(np.max(np.abs(actual-expected)))
                normalized=float(np.max(np.abs(actual-expected)/(1+np.abs(expected))))
                assert normalized<.005,(camera,seed,age,error,normalized)
                if age>=.12 or camera==(0,0,2):assert not np.any(actual[:,:,:3])
                checks.append(dict(camera=camera,seed=seed,age=age,max_error=error,normalized_error=normalized,lit_pixels=int(np.count_nonzero(actual[:,:,2]))))
    assert max(x['lit_pixels'] for x in checks)>100,'All-black rendering is not acceptance'
    # Diagnostic host schedule; the shape and shading of each bolt remain the native programs.
    births=[]
    for i in range(160):
        angle=i*2.399963229728653;z=((i*37)%101)/50-1;r=math.sqrt(max(0,1-z*z))
        births.append([r*math.cos(angle),r*math.sin(angle),z,(i//8)*.02])
    birth.release();attrs.release();birth=ctx.buffer(np.array(births,'f4').tobytes());attrs=ctx.buffer(bytes(160*144))
    vs,ps=uniforms();configure(graphics,vs,ps);curves['Seed'].value=137
    images=[]
    ctx.enable(moderngl.BLEND);ctx.blend_func=moderngl.ONE,moderngl.ONE
    for elapsed in [.02,.06,.1,.18,.26,.34,.42,.50]:
        curves['Elapsed'].value=elapsed;birth.bind_to_storage_buffer(0);attrs.bind_to_storage_buffer(1);curves.run(group_x=160);ctx.memory_barrier()
        attrs.bind_to_storage_buffer(0)
        for slot,tex in textures.items():tex.use(slot)
        fbo.clear();vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=160)
        actual=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(256,256,4)[::-1,:,:3]
        rgb=np.where(actual<=.0031308,12.92*actual,1.055*np.maximum(actual,0)**(1/2.4)-.055)
        im=Image.fromarray((np.clip(rgb,0,1)*255).astype('u1'));ImageDraw.Draw(im).text((5,5),f'Native bolt layer / {elapsed:.2f}s',fill='white');images.append(im)
    out=_project_path(ROOT/'build/native-center-bolts-checks');out.mkdir(parents=True,exist_ok=True)
    sheet=Image.new('RGB',(1024,512))
    for i,im in enumerate(images):sheet.paste(im,((i%4)*256,(i//4)*256))
    sheet.save(out/'center_bolts_frames.png')
    images[0].save(out/'center_bolts.gif',save_all=True,append_images=images[1:],duration=80,loop=0)
    report=dict(reference='Original D3D11 VS+PS with identical generated particle attributes and original DDS',cases=len(checks),
        max_error=max(x['max_error'] for x in checks),max_normalized_error=max(x['normalized_error'] for x in checks),checks=checks,emitter_binding_verified=False,minecraft_in_game_verified=False)
    (out/'report.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps({k:v for k,v in report.items() if k!='checks'}));oracle.close()


if __name__=='__main__':main()
