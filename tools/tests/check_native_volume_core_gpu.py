"""Original work[60] DXBC versus GL: all MRTs, SH probes and native textures."""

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
from check_native_lit_core_gpu import scene as base_scene
from check_native_depth_gpu import projection,copy_depth

ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx/volume_core')


def check_curves(attrs,phase,random):
    """Independent scalar/vector polynomials for visible size, tint and opacity."""
    sys.path.insert(0,str(_project_path(ROOT/'tools/destiny_skill_assets')))
    from grenade_vfx import array
    raw=(ORIGINAL/'raw/80FC6A11.bin').read_bytes()
    c=np.array([struct.unpack_from('<4f',raw,i) for i in array(raw,0x60,16,0x80800090)],np.float64)
    t=np.clip(phase,0,1);x,y,z,w=np.clip(random,0,1)
    polynomial=lambda index,value:np.clip(np.polyval(c[index],value),0,1)
    lerp=lambda index,value:c[index]+value*(c[index+1]-c[index])
    segment=np.searchsorted(c[28],t,side='right')-1
    opacity=0 if segment<0 else np.clip(np.polyval(c[24:28,segment],t),0,1)
    np.testing.assert_allclose(attrs[4,:3],lerp(12,polynomial(11,t))[:3],atol=8e-6)
    np.testing.assert_allclose(attrs[5,:3],lerp(18,x)[:3],atol=8e-6)
    np.testing.assert_allclose(attrs[8],[x,c[5,0]*polynomial(6,t),lerp(8,polynomial(7,t))[0],z],atol=8e-6)
    np.testing.assert_allclose(attrs[9],[lerp(15,y)[0],lerp(21,polynomial(20,t))[0],
        c[23,0]*opacity*lerp(30,polynomial(29,y))[0],x],atol=8e-6)
    np.testing.assert_allclose(attrs[11,2:],[lerp(36,y)[0],lerp(42,y)[0]],atol=8e-6)
    np.testing.assert_allclose(attrs[0],[.75-.25*y,.75-.25*y,0,x],atol=1e-6)


def scene(width,height,mode):
    inputs=base_scene(width,height,mode)
    y,x=np.mgrid[:8,:8];u=(x+.5)/8;v=(y+.5)/8
    for slot in range(12,16):
        sh=np.zeros((8,8,4),np.float32)
        sh[:]=[.04*(slot-11),-.025,.035,.3+.1*(slot-12)]
        sh[:,:,0]*=u;sh[:,:,1]*=v
        if mode=='no_sh':sh[:]=0
        inputs[slot]=sh
    return inputs


def main():
    ctx=moderngl.create_standalone_context(require=430);oracle=Oracle();w,h=192,160
    curves=ctx.compute_shader((ASSETS/'curves.comp').read_text())
    program=ctx.program(vertex_shader=(ASSETS/'vertex.vert').read_text(),fragment_shader=(ASSETS/'pixel.frag').read_text())
    vao=ctx.vertex_array(program,[]);buffer=ctx.buffer(bytes(12*16))
    dds={i:(ASSETS/f'{tag}.dds').read_bytes() for i,tag in enumerate(['80c70ba6','80c7093b','80c709ea'])}
    masks={slot:texture(ctx,data) for slot,data in dds.items()}
    targets=[ctx.texture((w,h),4,dtype='f4') for _ in range(4)];fbo=ctx.framebuffer(targets);fbo.use()
    vs={0:np.zeros((94,4),np.float32),11:np.eye(4,dtype='f4'),12:np.zeros((8,4),np.float32)}
    vs[0][[4,93],0]=1;vs[12][:4]=np.diag([.22,.22,.05,1]);vs[12][3,2]=.5
    vs[12][4,0]=vs[12][5,1]=vs[12][6,2]=1;vs[12][7,2]=8
    ps={0:np.zeros((122,4),np.float32),2:np.zeros((6,4),np.float32),8:np.zeros((8,4),np.float32),
        12:np.zeros((13,4),np.float32),13:np.ones((2,4),np.float32)}
    metadata=json.loads((ASSETS/'provenance.json').read_text())
    for row in metadata['ps_defaults']:ps[0][row['register']]=row['value']
    ps[0][0,0]=1;ps[0][4,2]=.7;ps[0][118,0]=1;ps[0][119,:3]=[.8,.6,.4]
    ps[0][120,0]=2;ps[0][121,:3]=[.2,.3,1]
    ps[2][5,0]=1;ps[8][4,2:]=[.35,.65]
    ps[8][5,:3]=[.3,.5,.9];ps[8][6,:3]=[.05,.08,.1];ps[8][7,:3]=[.5,.7,1]
    ps[12][12]=[w,h,1/w,1/h]
    for prefix,values in [('vs',vs),('ps',ps)]:
        for slot,data in values.items():
            if f'{prefix}_cb{slot}' in program:program[f'{prefix}_cb{slot}'].write(data.tobytes())
    program['HostClip'].write(np.eye(4,dtype='f4').tobytes());program['HostViewport'].value=(w,h)
    slots=[0,1,2,10,11,12,13,14,15,16,17]
    for unit,slot in enumerate(slots):program[f't{slot}'].value=unit
    vertex=(ORIGINAL/'shaders/80FEB759.dxbc').read_bytes();pixel=(ORIGINAL/'shaders/80FEB756.dxbc').read_bytes()
    samplers={r['slot']:(ORIGINAL/f"raw/{r['buffer']}.bin").read_bytes() for r in metadata['samplers'] if r['slot']>1}
    checks=[];panels=[];mode_frames={}
    for mode in ['far','split','covered','edge','no_atmosphere','dark','no_sh','copied_front','copied_back']:
        inputs=scene(w,h,mode);textures={}
        real=mode.startswith('copied')
        program['HostUseSingleDepth'].value=int(real);program['HostUseSceneDepth'].value=int(real)
        native_vs={k:v.copy() for k,v in vs.items()}
        if real:
            host_view=vs[12].copy();host_view[:4]=np.eye(4,dtype='f4');program['vs_cb12'].write(host_view.tobytes())
            proj=projection(w,h,60,.1,128);view=np.eye(4,dtype='f4');view[2,3]=-8;clip=proj@view
            native_clip=clip.copy();native_clip[2]=(clip[2]+clip[3])*.5;native_vs[12][:4]=native_clip.T
            program['HostClip'].write(clip.T.copy().tobytes())
            distance=2 if mode=='copied_front' else 20
            inputs[10][:]=[distance,distance,0,1]
            encoded=np.full((h,w),128/(128-.1)-(128*.1/(128-.1))/distance,np.float32)
            source=ctx.depth_texture((w,h));copied=ctx.depth_texture((w,h));copied.compare_func=''
            source.write(encoded.tobytes());copy_depth(source,copied,w,h);copied.use(11)
            program['HostSceneDepth'].value=11;program['HostInverseProjection'].write(np.linalg.inv(proj).T.copy().tobytes())
        for slot,values in inputs.items():
            tex=ctx.texture3d((8,8,8),4,values.tobytes(),dtype='f4') if slot==17 else ctx.texture((values.shape[1],values.shape[0]),4,values.tobytes(),dtype='f4')
            tex.filter=(moderngl.NEAREST,moderngl.NEAREST) if slot in [10,12,13,14,15] else (moderngl.LINEAR,moderngl.LINEAR)
            tex.repeat_x=tex.repeat_y=False
            if slot==17:tex.repeat_z=False
            textures[slot]=tex
        for random in [(.23,.37,.18,.8),(.8,.7,.73,.2)]:
            for phase in [0,.1,.4,.8,.999,1]:
                curves['NormalizedAge'].value=phase;curves['HostRandom'].value=random
                if 'HostEmitterRandom' in curves:curves['HostEmitterRandom'].value=.5
                buffer.bind_to_storage_buffer(1);curves.run();ctx.memory_barrier()
                attrs=np.frombuffer(buffer.read(),np.float32).copy().reshape(12,4);check_curves(attrs,phase,random)
                expected=oracle.draw(vertex,pixel,attrs[:11][None],native_vs,ps,dds,(w,h),scene_textures=inputs,render_targets=4,scene_samplers=samplers)
                buffer.bind_to_storage_buffer(0)
                for unit,slot in enumerate(slots):(masks[slot] if slot in masks else textures[slot]).use(unit)
                fbo.clear();vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=1)
                actual=np.stack([np.frombuffer(fbo.read(attachment=i,components=4,dtype='f4'),np.float32).reshape(h,w,4)[::-1] for i in range(4)])
                assert np.isfinite(actual).all() and np.isfinite(expected).all(),(mode,phase,'nonfinite')
                errors=np.max(np.abs(actual-expected),axis=(1,2,3));assert errors.max()<.001,(mode,phase,errors.tolist())
                for color,coverage in [(0,2),(1,3)]:
                    np.testing.assert_array_equal(actual[color,:,:,3],actual[coverage,:,:,0])
                    for channel in range(1,4):np.testing.assert_array_equal(actual[coverage,:,:,0],actual[coverage,:,:,channel])
                if mode in ['covered','copied_front'] or phase==1:assert not np.any(actual)
                if mode=='far':np.testing.assert_array_equal(actual[0],actual[1])
                checks.append(dict(mode=mode,phase=phase,random=random,errors=errors.tolist(),peak=float(actual.max())))
                if phase==.1 and random[0]==.23:
                    mode_frames[mode]=actual.copy()
                    if mode in ['far','split']:
                        for i in range(4):
                            # Native output displayed at normal exposure; coverage is grayscale.
                            im=Image.fromarray((np.clip(actual[i,:,:,:3],0,1)**(1/2.2)*255).astype('u1'))
                            ImageDraw.Draw(im).text((5,5),f'{mode} / target {i} / gain 1',fill='white');panels.append(im)
        for tex in textures.values():tex.release()
        if real:source.release();copied.release()
    assert np.max(np.abs(mode_frames['split'][0]-mode_frames['split'][1]))>.001
    for mode in ['no_atmosphere','dark','no_sh']:
        assert np.max(np.abs(mode_frames['far'][0,:,:,:3]-mode_frames[mode][0,:,:,:3]))>1e-5,mode
    out=_project_path(ROOT/'build/native-volume-core-checks');out.mkdir(parents=True,exist_ok=True)
    sheet=Image.new('RGB',(w*4,h*2))
    for i,panel in enumerate(panels):sheet.paste(panel,((i%4)*w,(i//4)*h))
    sheet.save(out/'volume_core_targets.png')
    assert max(row['peak'] for row in checks if row['mode']=='copied_back')>.001
    report=dict(cases=len(checks),targets_per_case=4,max_error=max(max(r['errors']) for r in checks),gpu=ctx.info['GL_RENDERER'],checks=checks,
        reference='unmodified D3D11 VS+PS, four unblended RGBA32F outputs, original BC1 sRGB/BC4/BC5 bytes',
        independent_curve_reference=True,copied_depth_tested=True,runtime_installed=True,emitter_vm_verified=False,composition_verified=False,minecraft_in_game_verified=False)
    (out/'report.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps({k:v for k,v in report.items() if k!='checks'}));oracle.close()


if __name__=='__main__':main()
