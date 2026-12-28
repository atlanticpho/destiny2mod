"""Actual transfer GLSL + RGBA16F premultiplied blend, SDR and depth checks."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import sys
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl
from source_motion import write

def check():
    ctx=moderngl.create_standalone_context(require=330)
    vs='#version 150\nin vec2 p;void main(){gl_Position=vec4(p,0,1);}'
    transfer=ctx.program(vertex_shader=vs,fragment_shader=(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_transfer.fsh')).read_text().replace('in vec2 texCoord;',''))
    paint=ctx.program(vertex_shader=vs,fragment_shader='#version 150\nuniform vec4 Color;out vec4 fragColor;void main(){fragColor=Color;}')
    buf=ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes())
    tv=ctx.simple_vertex_array(transfer,buf,'p');pv=ctx.simple_vertex_array(paint,buf,'p')
    scene=np.zeros((1,256,4),'u1');scene[0,:,:3]=np.arange(256)[:,None];scene[0,:,3]=255
    input=ctx.texture((256,1),4,scene.tobytes());linear=ctx.texture((256,1),4,dtype='f2');output=ctx.texture((256,1),4,dtype='f1')
    depth=ctx.depth_renderbuffer((256,1));lf=ctx.framebuffer([linear],depth);out=ctx.framebuffer([output]);transfer['Sampler0']=0
    def decode():
        lf.use();ctx.disable(moderngl.BLEND|moderngl.DEPTH_TEST);input.use(0);transfer['TransferMode']=0;tv.render(moderngl.TRIANGLE_STRIP)
    def encode():
        out.use();ctx.disable(moderngl.BLEND|moderngl.DEPTH_TEST);linear.use(0);transfer['TransferMode']=1;tv.render(moderngl.TRIANGLE_STRIP)
        return np.frombuffer(output.read(),np.uint8).reshape(1,256,4)
    def layer(c):
        lf.use();ctx.enable(moderngl.BLEND);ctx.blend_func=(moderngl.ONE,moderngl.ONE_MINUS_SRC_ALPHA,moderngl.ONE,moderngl.ONE_MINUS_SRC_ALPHA);paint['Color']=c;pv.render(moderngl.TRIANGLE_STRIP)
    decode();roundtrip=encode();assert np.array_equal(roundtrip,scene)
    decode();layer((0,0,0,.5));half=encode();assert half[0,255,0]==188 # correct half of linear white; old path was 128
    decode();layer((2,0,0,0));layer((0,0,0,.75));hdr=encode();assert hdr[0,0,0]==188 # retain 2.0 until later layer occlusion
    decode();lf.clear(depth=.25);input.use(0);tv.render(moderngl.TRIANGLE_STRIP)
    ctx.enable(moderngl.DEPTH_TEST);ctx.depth_func='<=';layer((1,0,0,1));blocked=encode();assert np.array_equal(blocked,scene)
    result=dict(roundtrip_all_256_rgba8_exact=True,linear_half_white=int(half[0,255,0]),hdr_preserved_until_later_occlusion=int(hdr[0,0,0]),copied_nearer_depth_blocks_surface=True,source='production transfer fragment GLSL and RGBA16F blend')
    write(_project_path(ROOT/'build/requested-weapons-20261006/catalog/lens-composite-gpu.json'),result);print(result)
if __name__=='__main__':check()
