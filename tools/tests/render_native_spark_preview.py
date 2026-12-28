"""Render the shipped native dynamic stages + original BC4 into an offline preview."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c
import json
import struct
from PIL import Image,ImageDraw
from check_native_spark_gpu import *


def main():
    ctx=moderngl.create_standalone_context(require=430)
    compute={s:ctx.compute_shader((ASSETS/f'{s}.comp').read_text()) for s in TAGS}
    draw=ctx.program(vertex_shader=(ASSETS/'vertex.vert').read_text(),fragment_shader=(ASSETS/'spark.frag').read_text())
    vao=ctx.vertex_array(draw,[])
    dds=(ASSETS.parent/'textures/80c70c86.dds').read_bytes();h,w=struct.unpack_from('<2I',dds,12)
    size=((w+3)//4)*((h+3)//4)*8;raw=c.create_string_buffer(dds[148:148+size])
    tex=ctx.texture((w,h),1);tex.use(0)
    dll=c.WinDLL('opengl32.dll');dll.wglGetProcAddress.restype=c.c_void_p;dll.wglGetProcAddress.argtypes=[c.c_char_p]
    upload=c.WINFUNCTYPE(None,c.c_uint,c.c_int,c.c_uint,c.c_int,c.c_int,c.c_int,c.c_int,c.c_void_p)(dll.wglGetProcAddress(b'glCompressedTexImage2D'))
    upload(0xde1,0,0x8dbb,w,h,0,size,raw);assert dll.glGetError()==0
    tex.filter=(moderngl.LINEAR,moderngl.LINEAR)
    canvas=ctx.texture((640,480),4,dtype='f4');fbo=ctx.framebuffer([canvas]);fbo.use()
    cb=np.zeros((93,4),np.float32);cb[1,1]=1;cb[77,0]=1;cb[88,0]=1;cb[92,1]=1
    draw['cb0'].write(cb.tobytes());draw['cb11'].write(np.eye(4,dtype='f4').tobytes())
    camera=np.zeros((8,4),np.float32);camera[:4]=np.eye(4);camera[7,:3]=[0,0,12]
    draw['cb12'].write(camera.tobytes());draw['CB13'].value=(1,1,1,1);draw['NativeMask'].value=0
    # Perspective host camera, 60 degrees, 1.333 aspect. No procedural spark geometry.
    f=1/np.tan(np.pi/6);near=.1;far=100
    projection=np.array([[f/(640/480),0,0,0],[0,f,0,0],[0,0,-(far+near)/(far-near),-2*far*near/(far-near)],[0,0,-1,0]],dtype='f4')
    view=np.eye(4,dtype='f4');view[2,3]=-12
    draw['HostClip'].write((projection@view).T.copy().tobytes())
    ctx.enable(moderngl.BLEND);ctx.blend_func=(moderngl.ONE,moderngl.ONE)
    data=gpu(ctx,compute['birth'],constants('birth',25),25)
    frames=[];visible=[];sums=[]
    for frame in range(97):
        if frame:data=gpu(ctx,compute['update'],constants('update',25,time=(frame-1)/60),25,data)
        vertices=gpu(ctx,compute['prepare'],constants('prepare',25),25,data,7)
        storage=ctx.buffer(vertices.tobytes());storage.bind_to_storage_buffer(0)
        fbo.clear(0,0,0,0);tex.use(0);vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=25)
        rgb=np.frombuffer(fbo.read(components=3,dtype='f4'),dtype='f4').reshape(480,640,3)[::-1]
        assert np.isfinite(rgb).all()
        sums.append(float(rgb.sum()));visible.append(int((rgb.max(axis=2)>1e-5).sum()))
        # sRGB display conversion only, just as a display framebuffer would use.
        srgb=np.where(rgb<=.0031308,rgb*12.92,1.055*np.maximum(rgb,0)**(1/2.4)-.055)
        im=Image.fromarray((np.clip(srgb,0,1)*255).astype('u1'))
        ImageDraw.Draw(im).text((12,12),f'Native node 61 | {frame/60:.3f} s | offline GPU / empty scene',fill=(180,180,180))
        frames.append(im);storage.release()
    assert max(visible)>100,'Native geometry produced no meaningful image'
    assert visible[-1]==0,'Expired native particles still visible'
    assert sum(visible[:40])>sum(visible[-20:]),'Burst did not fade out'
    out=_project_path(ROOT/'build/native-spark-checks');out.mkdir(parents=True,exist_ok=True)
    frames[0].save(out/'native_spark_motion.gif',save_all=True,append_images=frames[1:]+[frames[-1]]*30,duration=17,loop=0)
    sheet=Image.new('RGB',(1280,960))
    for cell,frame in enumerate([0,6,18,48]):sheet.paste(frames[frame],((cell%2)*640,(cell//2)*480))
    sheet.save(out/'native_spark_frames.png')
    (out/'visual_report.json').write_text(json.dumps(dict(visible_pixels=visible,total_linear_light=sums,
        minecraft_in_game_verified=False,scene='empty synthetic host frame',geometry='original 80FEA503 vertex program'),indent=2))
    print(json.dumps(dict(frames=len(frames),peak_visible_pixels=max(visible),final_visible_pixels=visible[-1])))


if __name__=='__main__':main()
