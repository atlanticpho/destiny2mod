"""Perspective + copied GL depth against original D3D11 grenade fades.

The reference sees independently generated inverse linear depth; GL reconstructs
it from a real depth texture copied with the same API as the Minecraft adapter.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c
import json
import numpy as np
from PIL import Image,ImageDraw
from check_native_shockwave_gpu import ROOT,ORIGINAL,texture,moderngl,Oracle
from check_native_core_gpu import uniforms as core_uniforms


def projection(w,h,fov,near,far):
    f=1/np.tan(np.radians(fov)/2)
    return np.array([[f/(w/h),0,0,0],[0,f,0,0],[0,0,-(far+near)/(far-near),-2*far*near/(far-near)],[0,0,-1,0]],np.float32)


def copy_depth(source,destination,w,h):
    dll=c.WinDLL('opengl32.dll');dll.wglGetProcAddress.restype=c.c_void_p;dll.wglGetProcAddress.argtypes=[c.c_char_p]
    fn=c.WINFUNCTYPE(None,c.c_uint,c.c_uint,*([c.c_int]*4),c.c_uint,c.c_uint,*([c.c_int]*7))(dll.wglGetProcAddress(b'glCopyImageSubData'))
    fn(source.glo,0xde1,0,0,0,0,destination.glo,0xde1,0,0,0,0,w,h,1)
    assert dll.glGetError()==0


def main():
    ctx=moderngl.create_standalone_context(require=430);oracle=Oracle();checks=[];panels=[]
    for layer in ['shockwave','core']:
        folder=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx'/layer)
        curves=ctx.compute_shader((folder/'curves.comp').read_text())
        program=ctx.program(vertex_shader=(folder/'vertex.vert').read_text(),fragment_shader=(folder/'pixel.frag').read_text())
        vao=ctx.vertex_array(program,[]);attributes=ctx.buffer(bytes(64 if layer=='shockwave' else 160))
        tags=['80c704c6','80c709ea'] if layer=='shockwave' else ['80c709f4','80c709ea','80c23fcf']
        data={i:(folder/f'{tag}.dds').read_bytes() for i,tag in enumerate(tags)}
        textures={i:texture(ctx,b) for i,b in data.items()}
        curves['NormalizedAge'].value=.3
        if layer=='shockwave':curves['ExternalRadius'].value=0;curves['ExternalScale'].value=0
        else:curves['HostAxis'].value=(0,1,0);curves['HostRandom'].value=(.5,.15,.5)
        attributes.bind_to_storage_buffer(1);curves.run();ctx.memory_barrier()
        attrs=np.frombuffer(attributes.read(),np.float32).reshape(1,-1,4)
        vs_tag,ps_tag=('8152C86A','8152C83F') if layer=='shockwave' else ('80FDA81F','80FDA821')
        vertex=(ORIGINAL/f'shaders/{vs_tag}.dxbc').read_bytes();pixel=(ORIGINAL/f'shaders/{ps_tag}.dxbc').read_bytes()
        for w,h,fov,near,far,distance in [(240,180,60,.1,128,8),(513,385,90,.5,1024,12)]:
            proj=projection(w,h,fov,near,far);view=np.eye(4,dtype='f4');view[2,3]=-distance
            clip=proj@view;native_clip=clip.copy();native_clip[2]=(clip[2]+clip[3])*.5
            if layer=='core':vs,ps=core_uniforms((0,0,distance))
            else:
                vs={0:np.zeros((77,4),np.float32),11:np.eye(4,dtype='f4'),12:np.zeros((8,4),np.float32)}
                vs[0][2,2]=vs[0][76,0]=1;vs[12][:4]=np.eye(4);vs[12][4,0]=vs[12][5,1]=1;vs[12][7,2]=distance
                ps={0:np.array([[1.5,1.5,0,0]],np.float32),2:np.zeros((1,4),np.float32),8:np.zeros((5,4),np.float32),12:np.zeros((13,4),np.float32),13:np.ones((2,4),np.float32)}
            ps[2][0]=[0,1,0,0];ps[12][12]=[w,h,1/w,1/h]
            for prefix,constants in [('vs',vs),('ps',ps)]:
                for slot,value in constants.items():
                    if f'{prefix}_cb{slot}' in program:program[f'{prefix}_cb{slot}'].write(value.tobytes())
            native_vs={slot:value.copy() for slot,value in vs.items()};native_vs[12][:4]=native_clip.T
            program['HostUseSceneDepth'].value=1;program['HostSceneDepth'].value=3
            program['HostClip'].write(clip.T.copy().tobytes());program['HostViewport'].value=(w,h)
            program['HostInverseProjection'].write(np.linalg.inv(proj).T.copy().tobytes())
            for slot in textures:program[f't{slot}'].value=slot
            target=ctx.texture((w,h),4,dtype='f4');fbo=ctx.framebuffer([target]);fbo.use()
            source=ctx.depth_texture((w,h));copied=ctx.depth_texture((w,h));copied.compare_func=''
            yy,xx=np.mgrid[:h,:w];gaps=[-.25,0,.25,.75,1.5,3,'gradient','asymmetric','sky']
            energies=[]
            # The native shockwave VS moves its quad 0.5 units toward the camera.
            surface_depth=distance-(.5 if layer=='shockwave' else 0)
            for gap in gaps:
                if gap=='gradient':linear=surface_depth+(yy/h)*3-.3
                elif gap=='asymmetric':linear=surface_depth+np.where((yy<h*.53)&(xx<w*.51),.2,2.5)
                elif gap=='sky':linear=np.full((h,w),far)
                else:linear=np.full((h,w),surface_depth+gap)
                native_depth=np.zeros((h,w,4),np.float32);native_depth[:,:,0]=1/linear
                expected=oracle.draw(vertex,pixel,attrs,native_vs,ps,data,(w,h),depth_values=native_depth)
                # OpenGL depth, with bottom-left rows. This encoding is independent of the inverse-projection shader.
                encoded=((far/(far-near))-(far*near/(far-near))/linear).astype('f4')
                source.write(encoded[::-1].copy().tobytes());copy_depth(source,copied,w,h)
                copied.use(3);attributes.bind_to_storage_buffer(0)
                for slot,tex in textures.items():tex.use(slot)
                fbo.clear();vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=1)
                actual=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(h,w,4)[::-1]
                assert np.isfinite(actual).all() and np.isfinite(expected).all()
                difference=np.abs(actual-expected);normalized=float(np.max(difference/(1+np.abs(expected))))
                assert normalized<.005,(layer,w,gap,float(difference.max()),normalized)
                if isinstance(gap,(float,int)) and gap<=0:assert actual[:,:,:3].max()<.002,(layer,w,gap,float(actual[:,:,:3].max()),float(expected[:,:,:3].max()))
                energy=float(actual[:,:,:3].sum());energies.append(energy)
                checks.append(dict(layer=layer,size=[w,h],fov=fov,gap=gap,max_error=float(difference.max()),normalized_error=normalized,energy=energy))
                if w==240 and gap in [.25,3,'gradient','asymmetric']:
                    srgb=np.where(actual[:,:,:3]<=.0031308,actual[:,:,:3]*12.92,1.055*np.maximum(actual[:,:,:3],0)**(1/2.4)-.055)
                    im=Image.fromarray((np.clip(srgb,0,1)*255).astype('u1'));ImageDraw.Draw(im).text((5,5),f'{layer} | gap {gap}',fill='white');panels.append(im)
            assert energies[5]>0 and energies[2]<energies[3]<energies[5],(layer,w,energies,attrs.tolist())
            source.release();copied.release();fbo.release();target.release()
        attributes.release();vao.release();program.release();curves.release()
        for tex in textures.values():tex.release()
    out=_project_path(ROOT/'build/native-depth-checks');out.mkdir(parents=True,exist_ok=True)
    sheet=Image.new('RGB',(960,360))
    for i,panel in enumerate(panels):sheet.paste(panel,((i%4)*240,(i//4)*180))
    sheet.save(out/'native_depth_frames.png')
    report=dict(cases=len(checks),max_error=max(r['max_error'] for r in checks),max_normalized_error=max(r['normalized_error'] for r in checks),
                gpu=ctx.info['GL_RENDERER'],reference='unmodified D3D11 VS+PS, perspective projection, independently encoded linear depth',
                copied_gl_depth=True,checks=checks,minecraft_in_game_verified=False)
    (out/'report.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps({k:v for k,v in report.items() if k!='checks'}));oracle.close()


if __name__=='__main__':main()
