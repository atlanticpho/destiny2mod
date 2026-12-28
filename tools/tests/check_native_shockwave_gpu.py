"""Original D3D11 VS+PS versus shipped GLSL, using the same native BC4/BC5 bytes."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c
import hashlib
import json
from pathlib import Path
import struct
import sys
import numpy as np
from PIL import Image,ImageDraw
from native_d3d_oracle import Oracle

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl
ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx/shockwave')
ORIGINAL=_project_path(ROOT/'art/abilities/d2_grenades_86657')


def texture(ctx,dds):
    h,w=struct.unpack_from('<2I',dds,12);fmt=struct.unpack_from('<I',dds,128)[0]
    if fmt==29:
        tex=ctx.texture((w,h),4,dds[148:148+w*h*4],internal_format=0x8c43)
        tex.filter=(moderngl.LINEAR,moderngl.LINEAR);tex.repeat_x=tex.repeat_y=True
        return tex
    block,internal,channels={72:(8,0x8c4d,4),80:(8,0x8dbb,1),83:(16,0x8dbd,2)}[fmt]
    size=((w+3)//4)*((h+3)//4)*block
    tex=ctx.texture((w,h),channels);tex.use(0)
    dll=c.WinDLL('opengl32.dll');dll.wglGetProcAddress.restype=c.c_void_p;dll.wglGetProcAddress.argtypes=[c.c_char_p]
    upload=c.WINFUNCTYPE(None,c.c_uint,c.c_int,c.c_uint,c.c_int,c.c_int,c.c_int,c.c_int,c.c_void_p)(dll.wglGetProcAddress(b'glCompressedTexImage2D'))
    raw=c.create_string_buffer(dds[148:148+size]);upload(0xde1,0,internal,w,h,0,size,raw)
    assert dll.glGetError()==0
    tex.filter=(moderngl.LINEAR,moderngl.LINEAR);tex.repeat_x=tex.repeat_y=True
    return tex


def curve_reference(phase,external_radius=0,external_scale=0):
    b=(ORIGINAL/'raw/80BDE32B.bin').read_bytes()
    sys.path.insert(0,str(_project_path(ROOT/'tools/destiny_skill_assets')))
    from grenade_vfx import array
    const=np.array([struct.unpack_from('<4f',b,o) for o in array(b,0x60,16,0x80800090)],dtype=np.float64)
    t=np.clip(phase,0,1)
    def cubic(index,x):return np.clip(np.polyval(const[index],x),0,1)
    def spline(index):
        knots=const[index+4]
        segment=np.searchsorted(knots,t,side='right')-1
        if segment<0:return 0
        return np.clip(np.polyval(const[index:index+4,segment],t),0,1)
    r=const[18,0]+(const[19,0]-const[18,0])*cubic(17,t)
    r*=const[21,0]+(const[22,0]-const[21,0])*cubic(20,np.clip(external_radius,0,1))
    r*=const[26,0]+(const[27,0]-const[26,0])*cubic(25,np.clip(external_scale*const[23,0]+const[24,0],0,1))
    return np.array([const[1,0]*cubic(2,t),r,const[3,0]*cubic(4,t),const[5,0]*spline(6),const[11,0]*spline(12)])


def main():
    ctx=moderngl.create_standalone_context(require=430);oracle=Oracle()
    curves=ctx.compute_shader((ASSETS/'curves.comp').read_text())
    graphics=ctx.program(vertex_shader=(ASSETS/'vertex.vert').read_text(),fragment_shader=(ASSETS/'pixel.frag').read_text())
    vao=ctx.vertex_array(graphics,[]);buffer=ctx.buffer(bytes(64));buffer.bind_to_storage_buffer(1)
    data={i:(ASSETS/f'{tag}.dds').read_bytes() for i,tag in enumerate(['80c704c6','80c709ea'])}
    textures={i:texture(ctx,b) for i,b in data.items()}
    target=ctx.texture((256,256),4,dtype='f4');fbo=ctx.framebuffer([target]);fbo.use()
    vs={0:np.zeros((77,4),np.float32),11:np.eye(4,dtype='f4'),12:np.zeros((8,4),np.float32)}
    vs[0][2,2]=1;vs[0][76,0]=1;vs[12][:4]=np.diag([.22,.22,.1,1]);vs[12][4,0]=1;vs[12][5,1]=1;vs[12][7,2]=8
    ps={0:np.array([[1.5,1.5,0,0]],np.float32),2:np.array([[1e-6,0,0,0]],np.float32),8:np.zeros((5,4),np.float32),12:np.zeros((13,4),np.float32),13:np.ones((2,4),np.float32)}
    vertex=(ORIGINAL/'shaders/8152C86A.dxbc').read_bytes();pixel=(ORIGINAL/'shaders/8152C83F.dxbc').read_bytes()
    graphics['HostClip'].write(np.eye(4,dtype='f4').tobytes());graphics['HostViewport'].value=(256,256)
    graphics['t0'].value=0;graphics['t1'].value=1
    for slot,values in vs.items():graphics[f'vs_cb{slot}'].write(values.tobytes())
    for slot,values in ps.items():graphics[f'ps_cb{slot}'].write(values.tobytes())
    phases=[0,.001,.016666999,.1,.3,.5,.623467,.8,.9512,.999,1]
    reports=[];images=[]
    for phase in phases:
        for ext in [0,1.2]:
            curves['NormalizedAge'].value=phase;curves['ExternalRadius'].value=ext;curves['ExternalScale'].value=ext
            buffer.bind_to_storage_buffer(1);curves.run();ctx.memory_barrier()
            attrs=np.frombuffer(buffer.read(),np.float32).copy().reshape(1,4,4)
            got=attrs[0].reshape(-1)[[9,10,11,12,13]]
            np.testing.assert_allclose(got,curve_reference(phase,ext,ext),atol=6e-5,rtol=2e-5)
            # Original VS and PS see the exact same generated attributes and constants.
            expected=oracle.draw(vertex,pixel,attrs,vs,ps,data,(256,256))
            buffer.bind_to_storage_buffer(0)
            for slot,tex in textures.items():tex.use(slot)
            fbo.clear();vao.render(moderngl.TRIANGLE_STRIP,vertices=4,instances=1)
            actual=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(256,256,4)[::-1]
            assert np.isfinite(actual).all() and np.isfinite(expected).all()
            error=np.abs(actual-expected)
            assert np.max(error)<.02,(phase,ext,float(np.max(error)))
            if phase>=.999:assert not np.any(actual[:,:,:3]),'Native lifetime discard failed'
            reports.append(dict(phase=phase,external=ext,max_error=float(np.max(error)),lit_pixels=int(np.count_nonzero(actual[:,:,2]))))
            if ext==0:
                srgb=np.where(actual[:,:,:3]<=.0031308,actual[:,:,:3]*12.92,1.055*np.maximum(actual[:,:,:3],0)**(1/2.4)-.055)
                im=Image.fromarray((np.clip(srgb,0,1)*255).astype('u1'));ImageDraw.Draw(im).text((5,5),f'Native shockwave / phase {phase:.3f}',fill='white');images.append(im)
    out=_project_path(ROOT/'build/native-shockwave-checks');out.mkdir(parents=True,exist_ok=True)
    sheet=Image.new('RGB',(256*4,256*2))
    for i,j in enumerate([0,2,3,4,5,6,7,10]):sheet.paste(images[j],((i%4)*256,(i//4)*256))
    sheet.save(out/'shockwave_frames.png')
    report=dict(reference='Original unmodified D3D11 vertex and pixel DXBC on hardware',gpu=ctx.info['GL_RENDERER'],
                cases=len(reports),max_error=max(r['max_error'] for r in reports),checks=reports,
                curve_reference='independent polynomial evaluation of source constants, not original VM execution',
                emitter_vm_verified=False,minecraft_in_game_verified=False)
    (out/'report.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps({k:v for k,v in report.items() if k!='checks'}));oracle.close()


if __name__=='__main__':main()
