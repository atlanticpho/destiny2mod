"""Exercise the shipped shaders against original compressed BC4 data on the local GL driver."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes
import hashlib
import json
from pathlib import Path
import struct
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl
import numpy as np


def decode_bc4(data,w,h):
    out=np.empty((h,w),dtype=np.float64)
    for by in range((h+3)//4):
        for bx in range((w+3)//4):
            offset=(by*((w+3)//4)+bx)*8
            a,b=data[offset:offset+2]
            table=[a/255,b/255]
            if a>b:table.extend(((7-i)*a+i*b)/(7*255) for i in range(1,7))
            else:table.extend(((5-i)*a+i*b)/(5*255) for i in range(1,5));table.extend((0,1))
            bits=int.from_bytes(data[offset+2:offset+8],'little')
            for i in range(16):
                x,y=bx*4+i%4,by*4+i//4
                if x<w and y<h:out[y,x]=table[(bits>>(3*i))&7]
    return out


def main():
    ctx=moderngl.create_standalone_context(require=430)
    root=_project_path(ROOT/'src/main/resources/assets')
    meta=json.loads((_project_path(root/'destiny2mod/native_vfx/particle_materials_86657.json')).read_text())
    dds=(_project_path(root/'destiny2mod/native_vfx/textures/80c70c86.dds')).read_bytes()
    h,w=struct.unpack_from('<2I',dds,12)
    size=((w+3)//4)*((h+3)//4)*8
    blocks=dds[148:148+size]
    original=_project_path(ROOT/'art/abilities/d2_grenades_86657/textures/80C70C86.dds')
    assert dds==original.read_bytes()
    assert struct.unpack_from('<I',dds,128)[0]==80
    red=decode_bc4(blocks,w,h)
    tex=ctx.texture((w,h),1,dtype='f1');tex.use(0)
    # Upload the bytes the Java loader uploads. No PNG conversion or recompression.
    gl=ctypes.WinDLL('opengl32.dll');gl.wglGetProcAddress.restype=ctypes.c_void_p
    gl.wglGetProcAddress.argtypes=[ctypes.c_char_p]
    addr=gl.wglGetProcAddress(b'glCompressedTexImage2D')
    assert addr not in (None,0,1,2,3,-1)
    upload=ctypes.WINFUNCTYPE(None,ctypes.c_uint,ctypes.c_int,ctypes.c_uint,ctypes.c_int,ctypes.c_int,
        ctypes.c_int,ctypes.c_int,ctypes.c_void_p)(addr)
    data=ctypes.create_string_buffer(blocks)
    upload(0x0de1,0,0x8dbb,w,h,0,size,data)
    assert gl.glGetError()==0
    tex.filter=(moderngl.LINEAR,moderngl.LINEAR);tex.repeat_x=True;tex.repeat_y=True
    target=ctx.texture((w,h),4,dtype='f4');fbo=ctx.framebuffer([target]);fbo.use()
    # One-to-one texel centres isolate native BC4 channel mapping and shader math from raster geometry.
    vertices=ctx.buffer(np.array([-1,-1,0,0,0, 3,-1,0,2,0, -1,3,0,0,2],dtype='f4').tobytes())
    checks=[]
    for record in meta['materials']:
        name=record['shader'];node=record['node']
        fragment=(_project_path(root/f'minecraft/shaders/core/{name}.fsh')).read_bytes()
        assert hashlib.sha256(fragment).hexdigest()==record['glsl_sha256']
        assert hashlib.sha256(dds).hexdigest()==record['texture_dds_sha256']
        program=ctx.program(vertex_shader=(_project_path(root/f'minecraft/shaders/core/{name}.vsh')).read_text(),fragment_shader=fragment.decode())
        for matrix in ['ModelViewMat','ProjMat']:program[matrix].write(np.eye(4,dtype='f4').tobytes())
        program['NativeMask'].value=0
        vao=ctx.vertex_array(program,[(vertices,'3f 2f','Position','UV0')])
        for opacity,intensity,exposure in [(0,1,1),(.5,1,1),(1,1,1),(1,0,1),(1,2,.25),(.25,.5,1.5)]:
            program['CB13'].value=(1,1,exposure,exposure)
            program['Control'].value=(intensity,)*4
            program['Opacity'].value=opacity
            if 'ScalarControl' in program:program['ScalarControl'].value=1
            tex.use(0)
            vao.render(moderngl.TRIANGLES)
            actual=np.frombuffer(fbo.read(components=4,dtype='f4'),dtype='f4').reshape(h,w,4)
            expected=np.zeros_like(actual,dtype=np.float64)
            gamma=red**2.20000005
            if node==61:
                attenuation=np.clip(opacity*gamma,0,1)*intensity*exposure*exposure
                expected[:,:,0]=attenuation*.0669009984
                expected[:,:,1]=attenuation*.467738986
                # Final native .zwx swizzle applies the mask to blue in the last operation.
                expected[:,:,2]=attenuation
            else:
                expected[:,:,0]=np.maximum((gamma-2.51188652e-7)*1.00000024,0)*intensity*exposure*exposure*np.clip(opacity,0,1)
            error=float(np.max(np.abs(actual-expected)))
            assert np.isfinite(actual).all()
            # Hardware BC4 interpolation can quantize the CPU's rational endpoint interpolation.
            assert error<.004,(node,opacity,intensity,exposure,error)
            assert np.max(np.abs(actual[:,:,3]))==0
            if node==62:assert np.max(np.abs(actual[:,:,1:3]))==0,'BC4 incorrectly expanded into RGB'
            if intensity==0:assert np.max(np.abs(actual))==0
            checks.append(dict(node=node,opacity=opacity,intensity=intensity,exposure=exposure,max_error=error))
        vao.release();program.release()
    # The dynamic pipeline consumes native VS varyings instead of diagnostic uniforms.
    # Check its separate fragment adapter against the same independent pixel oracle.
    program=ctx.program(vertex_shader='''#version 430 core
in vec3 Position; in vec2 UV0;
uniform float Opacity; uniform float Intensity;
out vec4 nativeUvOpacity; out vec2 nativeSizeBrightness;
void main(){gl_Position=vec4(Position,1);nativeUvOpacity=vec4(UV0,Opacity,1);nativeSizeBrightness=vec2(1,Intensity);}
''',fragment_shader=(_project_path(root/'destiny2mod/native_vfx/spark/spark.frag')).read_text())
    program['NativeMask'].value=0
    vao=ctx.vertex_array(program,[(vertices,'3f 2f','Position','UV0')])
    for opacity,intensity,exposure in [(0,1,1),(.5,1,1),(1,1,1),(1,0,1),(1,2,.25),(.25,.5,1.5)]:
        program['Opacity'].value=opacity;program['Intensity'].value=intensity;program['CB13'].value=(1,1,exposure,exposure)
        tex.use(0);vao.render(moderngl.TRIANGLES)
        actual=np.frombuffer(fbo.read(components=4,dtype='f4'),dtype='f4').reshape(h,w,4)
        expected=np.zeros_like(actual,dtype=np.float64)
        expected[:,:,:3]=np.clip(opacity*red**2.20000005,0,1)[:,:,None]*intensity*exposure**2*np.array([.0669009984,.467738986,1])
        error=float(np.max(np.abs(actual-expected)))
        assert np.isfinite(actual).all() and error<.004,(opacity,intensity,exposure,error)
        checks.append(dict(node='dynamic_61',opacity=opacity,intensity=intensity,exposure=exposure,max_error=error))
    vao.release();program.release()
    out=_project_path(ROOT/'build/native-particle-checks');out.mkdir(parents=True,exist_ok=True)
    report=dict(renderer=ctx.info['GL_RENDERER'],checks=checks,cases=len(checks),
        max_error=max(c['max_error'] for c in checks),native_bc4_upload=True,simulation_verified=False,minecraft_in_game_verified=False)
    (out/'report.json').write_text(json.dumps(report,indent=2)+'\n')
    vertices.release();fbo.release();target.release();tex.release();ctx.release()
    print(json.dumps({k:v for k,v in report.items() if k!='checks'}))


if __name__=='__main__':main()
