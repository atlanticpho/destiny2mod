"""Compare every original core work[57] MRT against GL, including 3D atmosphere samples."""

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

ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx/lit_core')


def curve_reference(phase,random):
    sys.path.insert(0,str(_project_path(ROOT/'tools/destiny_skill_assets')))
    from grenade_vfx import array
    data=(ORIGINAL/'raw/80C23FD6.bin').read_bytes()
    values=np.array([struct.unpack_from('<4f',data,o) for o in array(data,0x60,16,0x80800090)],np.float64)
    t=np.clip(phase,0,1)
    radius=values[1,0]+np.clip(np.polyval(values[0],t),0,1)*(values[2,0]-values[1,0])
    segment=np.searchsorted(values[8],t,side='right')-1
    opacity=values[3,0]*np.clip(np.polyval(values[4:8,segment],t),0,1) if segment>=0 else 0
    rotation=values[10,0]+np.clip(np.polyval(values[9],random),0,1)*(values[11,0]-values[10,0])
    return radius,opacity,rotation


def scene(width,height,mode):
    yy,xx=np.mgrid[:height,:width];u=(xx+.5)/width;v=(yy+.5)/height
    depth=np.zeros((height,width,4),np.float32);depth[:]=[100,100,0,1]
    if mode=='split':depth[:]=[1.25,10,0,.35]
    elif mode=='covered':depth[:]=[0,0,0,1]
    elif mode=='edge':depth[:,:,0]=u*4;depth[:,:,1]=v*8;depth[:,:,3]=u
    light=np.zeros_like(depth);light[:]=[.5,.6,.7,.25]
    light[:,:,0]*=u;light[:,:,1]*=v
    atmos=np.zeros_like(depth);atmos[:]=[.05,.02,.01,.75]
    atmos[:,:,0]*=u;atmos[:,:,1]*=v
    z,y,x=np.mgrid[:8,:8,:8];volume=np.zeros((8,8,8,4),np.float32)
    volume[:,:,:,0]=(.5+z)/8;volume[:,:,:,1]=(.5+x)/8;volume[:,:,:,2]=(.5+y)/8;volume[:,:,:,3]=.25
    if mode=='no_atmosphere':volume[:]=0
    if mode=='dark':light[:]=0
    return {10:depth[::4,::4].copy(),11:light,16:atmos,17:volume}


def main():
    ctx=moderngl.create_standalone_context(require=430);oracle=Oracle();w,h=192,160
    curves=ctx.compute_shader((ASSETS/'curves.comp').read_text())
    program=ctx.program(vertex_shader=(ASSETS/'vertex.vert').read_text(),fragment_shader=(ASSETS/'pixel.frag').read_text())
    vao=ctx.vertex_array(program,[]);buffer=ctx.buffer(bytes(64));dds=(ASSETS/'80c23fd9.dds').read_bytes();mask=texture(ctx,dds)
    targets=[ctx.texture((w,h),4,dtype='f4') for _ in range(4)];fbo=ctx.framebuffer(targets);fbo.use()
    vs={0:np.zeros((78,4),np.float32),11:np.eye(4,dtype='f4'),12:np.zeros((8,4),np.float32)}
    vs[0][[0,77],0]=1;vs[12][:4]=np.diag([.075,.075,.05,1]);vs[12][3,2]=.5
    vs[12][4,0]=vs[12][5,1]=1;vs[12][7,2]=8
    ps={2:np.zeros((6,4),np.float32),8:np.zeros((8,4),np.float32),12:np.zeros((13,4),np.float32),13:np.ones((2,4),np.float32)}
    ps[2][5,0]=1;ps[8][5,:3]=[.3,.5,.9];ps[8][6,:3]=[.05,.08,.1];ps[8][7,:3]=[.1,.2,.3]
    ps[12][12]=[w,h,1/w,1/h]
    for prefix,values in [('vs',vs),('ps',ps)]:
        for slot,data in values.items():
            if f'{prefix}_cb{slot}' in program:program[f'{prefix}_cb{slot}'].write(data.tobytes())
    program['HostClip'].write(np.eye(4,dtype='f4').tobytes());program['HostViewport'].value=(w,h)
    for unit,slot in enumerate([0,10,11,16,17]):program[f't{slot}'].value=unit
    vertex=(ORIGINAL/'shaders/80FEA763.dxbc').read_bytes();pixel=(ORIGINAL/'shaders/80C23FDC.dxbc').read_bytes()
    provenance=json.loads((ASSETS/'provenance.json').read_text())
    samplers={r['slot']:(ORIGINAL/f"raw/{r['buffer']}.bin").read_bytes() for r in provenance['samplers'] if r['slot']>1}
    checks=[];panels=[];maximum_split=0
    for mode in ['far','split','covered','edge','no_atmosphere','dark','copied_front','copied_back']:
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
            tex.filter=(moderngl.NEAREST,moderngl.NEAREST) if slot==10 else (moderngl.LINEAR,moderngl.LINEAR)
            tex.repeat_x=tex.repeat_y=False
            if slot==17:tex.repeat_z=False
            textures[slot]=tex
        for phase in [0,.1,.4,.8,.999,1]:
            random=.37;curves['NormalizedAge'].value=phase;curves['HostRandom'].value=random
            buffer.bind_to_storage_buffer(1);curves.run();ctx.memory_barrier()
            attrs=np.frombuffer(buffer.read(),np.float32).copy().reshape(1,4,4)
            np.testing.assert_allclose(attrs[0,2,1:4],curve_reference(phase,random),atol=6e-5,rtol=2e-5)
            expected=oracle.draw(vertex,pixel,attrs,native_vs,ps,{0:dds},(w,h),scene_textures=inputs,render_targets=4,scene_samplers=samplers)
            buffer.bind_to_storage_buffer(0);mask.use(0)
            for unit,slot in enumerate([10,11,16,17],1):textures[slot].use(unit)
            fbo.clear();vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=1)
            actual=np.stack([np.frombuffer(fbo.read(attachment=i,components=4,dtype='f4'),np.float32).reshape(h,w,4)[::-1] for i in range(4)])
            assert np.isfinite(actual).all() and np.isfinite(expected).all()
            errors=np.max(np.abs(actual-expected),axis=(1,2,3));assert errors.max()<.001,(mode,phase,errors.tolist())
            for color,coverage in [(0,2),(1,3)]:
                np.testing.assert_array_equal(actual[color,:,:,3],actual[coverage,:,:,0])
                for channel in range(1,4):np.testing.assert_array_equal(actual[coverage,:,:,0],actual[coverage,:,:,channel])
            if mode in ['covered','copied_front'] or phase==1:assert not np.any(actual)
            if mode=='far':np.testing.assert_array_equal(actual[0],actual[1])
            if mode=='split':maximum_split=max(maximum_split,float(np.max(np.abs(actual[0]-actual[1]))))
            checks.append(dict(mode=mode,phase=phase,errors=errors.tolist(),peak=float(actual.max())))
            if phase==.1 and mode in ['far','split']:
                for i in range(4):
                    rgb=np.clip(actual[i,:,:,:3]*20,0,1) # Clearly labeled diagnostic gain, not a render exposure.
                    im=Image.fromarray((rgb**(1/2.2)*255).astype('u1'));ImageDraw.Draw(im).text((5,5),f'{mode} / target {i} / gain 20',fill='white');panels.append(im)
        for tex in textures.values():tex.release()
        if real:source.release();copied.release()
    assert maximum_split>.001
    assert max(row['peak'] for row in checks if row['mode']=='copied_back')>.001
    out=_project_path(ROOT/'build/native-lit-core-checks');out.mkdir(parents=True,exist_ok=True)
    sheet=Image.new('RGB',(w*4,h*2))
    for i,panel in enumerate(panels):sheet.paste(panel,((i%4)*w,(i//4)*h))
    sheet.save(out/'lit_core_targets.png')
    report=dict(cases=len(checks),targets_per_case=4,max_error=max(max(r['errors']) for r in checks),gpu=ctx.info['GL_RENDERER'],checks=checks,
                reference='unmodified D3D11 VS+PS, four unblended RGBA32F outputs, original BC1 sRGB bytes',
                independent_curve_reference=True,copied_depth_tested=True,emitter_vm_verified=False,composition_verified=False,minecraft_in_game_verified=False)
    (out/'report.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps({k:v for k,v in report.items() if k!='checks'}));oracle.close()


if __name__=='__main__':main()
