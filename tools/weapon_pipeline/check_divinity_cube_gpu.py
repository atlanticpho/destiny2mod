"""Latest unmodified Divinity forward DXBC versus the production variant 51.

Tests shader arithmetic, the native cube face/mip images, alpha, view directions
and normal decode. Neutral native exposure/atmosphere/ambient are explicit;
this does not claim Minecraft geometry or original scene-provider parity.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c
from pathlib import Path
import struct
import sys
import numpy as np
from PIL import Image

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle,Initial,P,U,L,call,check
from check_native_dye import compile_vs
from source_motion import read,write,sha
from native_glsl import load
import moderngl


class CubeOracle(Oracle):
    def texture(self,values):
        if not isinstance(values,dict) or 'cube_mips' not in values:return super().texture(values)
        faces=values['cube_mips'];levels=len(faces[0]);h,w,_=faces[0][0].shape
        if len(faces)!=6 or any(len(f)!=levels for f in faces):raise ValueError('Cube mip contract')
        images=[np.ascontiguousarray(v,dtype=np.float32) for f in faces for v in f]
        desc=(U*11)(w,h,levels,6,2,1,0,0,8,0,4)
        initial=(Initial*len(images))(*[Initial(v.ctypes.data,v.shape[1]*16,v.nbytes) for v in images])
        texture=P();check(call(self.device,5,L,P,c.POINTER(Initial),c.POINTER(P))(desc,initial,c.byref(texture)))
        self.objects.append(texture);view=P()
        check(call(self.device,7,L,P,P,c.POINTER(P))(texture,None,c.byref(view)))
        self.objects.append(view);return view


def main():
    run=_project_path(Path('E:/A1/weapons/workbench/4103414242/runs/latest_20261007_4103414242'))
    out=_project_path(ROOT/'build/weapon-visual-repair-20261008/beam');out.mkdir(parents=True,exist_ok=True)
    profile=read(run/'converted/source_lens_runtime.json')
    layers=[x for x in profile['layers'] if x.get('gear_variant')==51]
    assert len(layers)==3
    materials={x['material']:x for x in read(run/'source/lens_effects/materials/materials.json')}
    vertex=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};struct O{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;float4 p:SV_POSITION;};O main(float4 a:TEXCOORD0,uint id:SV_VertexID){O o;o.p=float4(float2((float)(id&1)*2-1,(float)(id>>1)*2-1),0,1);o.n=C[0];o.t=C[1];o.b=C[2];o.uv=float4(.5,.5,.5,.5);o.world=0;return o;}''')
    shader_path=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh')
    shader_include=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_lens_core.glsl')
    expanded_shader=load(shader_path)
    shader_fingerprints=dict(wrapper_sha256=sha(shader_path.read_bytes()),
        include_sha256=sha(shader_include.read_bytes()),expanded_sha256=sha(expanded_shader.encode('utf-8')))
    ctx=moderngl.create_standalone_context(require=330)
    program=ctx.program(vertex_shader='''#version 150
in vec2 position;uniform vec3 InputView;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=vec2(.5);viewPosition=-InputView;viewNormal=vec3(0,0,1);vertexTangent=vec4(1,0,0,1);gl_Position=vec4(position,0,1);}
''',fragment_shader=expanded_shader)
    for slot in range(12):
        if f'Sampler{slot}' in program:program[f'Sampler{slot}']=slot
    program['ProgramMode']=58;program['Srgb']=(0,0)
    program['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes())
    vao=ctx.simple_vertex_array(program,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    fbo=ctx.simple_framebuffer((4,4),components=4,dtype='f4');fbo.use()
    oracle=CubeOracle();rows=[];normal_texture=ctx.texture((1,1),4,dtype='f4');normal_texture.use(7)
    stack=ctx.texture((1,1),4,np.array([.25,.5,.7,0],'f4').tobytes(),dtype='f4');stack.use(8)
    faces=[]
    for ref in layers[0]['faces']:
        levels=[]
        for mip in ref.get('mips',[ref]):
            path=_project_path(Path('E:/A1/weapons/workbench/_shared'))/mip['asset']
            image=np.asarray(Image.open(path).convert('RGBA'),dtype=np.float32)/255
            image[...,:3]=np.where(image[...,:3]>.04045,((image[...,:3]+.055)/1.055)**2.4,image[...,:3]/12.92)
            levels.append(image)
        faces.append(levels)
    glfaces=[]
    for index,levels in enumerate(faces):
        h,w,_=levels[0].shape;t=ctx.texture((w,h),4,levels[0].tobytes(),dtype='f4')
        if len(levels)>1:
            t.build_mipmaps(0,len(levels)-1)
            for mip,img in enumerate(levels[1:],1):t.write(img.tobytes(),level=mip)
        t.use(index+1);glfaces.append(t)
    sampler=struct.pack('<4IfII6f',21,3,3,3,-.5,1,1,0,0,0,0,0,6)
    interp=np.zeros((8,4),np.float32);interp[0]=[-1,0,0,0];interp[1]=[0,1,0,0];interp[2]=[0,0,1,0]
    cb8=np.zeros((8,4),np.float32);cb8[7,:3]=1
    cb13=np.zeros((2,4),np.float32);cb13[1,[0,3]]=1
    try:
        for layer in layers:
            cb=np.array(layer['cbuffer'],np.float32)[:25]
            for key,curve in layer['dynamic_constants'].items():cb[int(key)]=curve[0]
            for normal in [(.5,.5,1,1),(.6,.35,1,1)]:
                normal_texture.write(np.array(normal,'f4').tobytes())
                for view in [(0,0,1),(0,0,-1),(.85,.1,.3),(-.8,.2,.4),(.1,.9,.3),(.2,-.8,.4)]:
                    view=np.array(view,np.float32);view/=np.linalg.norm(view);program['InputView']=view
                    cb12=np.zeros((15,4),np.float32);cb12[14,:3]=[-view[2],view[0],view[1]]
                    for lod in [0,1.5,3]:
                        cb[19,0]=lod
                        for i,row in enumerate(cb):
                            if f'Cb{i}' in program:program[f'Cb{i}']=row
                        program['CubeLod']=layer['cube_lod']
                        native=oracle.draw(vertex,(run/f"source/lens_effects/materials/{layer['material']}_Pixel.bin").read_bytes(),np.zeros((1,1,4),np.float32),{4:interp},
                            {0:cb,7:np.zeros((63,4),np.float32),8:cb8,12:cb12,13:cb13},{},size=(4,4),
                            scene_textures={1:normal,2:[.25,.5,.7,0],20:[0,0,0,1],21:np.zeros((1,1,1,4),np.float32),26:{'cube_mips':faces}},scene_samplers={1:sampler,2:sampler,3:sampler,4:sampler,5:sampler})[2,2]
                        fbo.clear();vao.render(moderngl.TRIANGLE_STRIP)
                        actual=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(4,4,4)[2,2]
                        rows.append(dict(material=layer['material'],bones=layer['bones'],view=view.tolist(),normal=normal,minimum_lod=lod,native=native.tolist(),production_gl=actual.tolist(),max_error=float(abs(native-actual).max())))
    finally:oracle.close()
    maximum=max(x['max_error'] for x in rows)
    if shader_fingerprints!=dict(wrapper_sha256=sha(shader_path.read_bytes()),
            include_sha256=sha(shader_include.read_bytes()),expanded_sha256=sha(load(shader_path).encode('utf-8'))):
        raise RuntimeError('Production shader changed while the original-PS audit was running')
    result=dict(status='passed' if maximum<.0002 else 'failed',gpu=ctx.info['GL_RENDERER'],cases=rows,max_error=maximum,
        source_pixel_sha256=sha((run/'source/lens_effects/materials/80CFFE94_Pixel.bin').read_bytes()),
        production_shader_sha256=shader_fingerprints['wrapper_sha256'],
        production_shader_fingerprints=shader_fingerprints,
        production_expanded_shader_sha256=shader_fingerprints['expanded_sha256'],
        scope=__doc__,tolerance='0.0002 absolute RGB error; alpha tolerance 1e-6; authored -0.5 sampler bias retained in both pipelines')
    assert max(abs(np.array(x['native'])[3]-np.array(x['production_gl'])[3]) for x in rows)<1e-6
    write(out/'divinity-cube-original-ps-gpu.json',result)
    print('DIVINITY_CUBE_GPU',result['status'],len(rows),maximum)
    if result['status']!='passed':raise SystemExit(1)


if __name__=='__main__':main()
