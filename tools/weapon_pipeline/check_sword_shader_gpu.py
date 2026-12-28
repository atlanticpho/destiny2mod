"""Compile shipped forward shader; compare new blade programs with source math.

Synthetic constant textures isolate arithmetic and visibility from geometry.
This does not claim Minecraft pose, lighting, or world integration acceptance.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import sys
import json
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl


def run(roots,output):
    ctx=moderngl.create_standalone_context(require=330)
    fragment=__import__('native_glsl').load(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh'))
    vertex='''#version 150
in vec2 position;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=position*.5+.5;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=vec4(1,0,0,1);gl_Position=vec4(position,0,1);}
'''
    p=ctx.program(vertex_shader=vertex,fragment_shader=fragment)
    textures=[]
    for i in range(11):
        values=[.2,.3,.4,.5] if i==0 else [.5,.5,1,1] if i==7 else [.25,.25,.25,1]
        texture=ctx.texture((1,1),4,np.array(values,np.float32).tobytes(),dtype='f4')
        textures.append(texture);texture.use(i)
        if f'Sampler{i}' in p:p[f'Sampler{i}']=i
    p['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes());p['Srgb']=(0,0)
    vao=ctx.simple_vertex_array(p,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],dtype='f4').tobytes()),'position')
    fbo=ctx.simple_framebuffer((4,4),components=4,dtype='f4');fbo.use();results=[]
    for root in roots:
        for path in (_project_path(Path(root)/'converted/runtime_visual/native')).glob('*_lens.json'):
            profile=json.loads(path.read_text())
            for layer in profile['layers']:
                variant=layer['gear_variant']
                for i,c in enumerate(layer['cbuffer']):
                    if f'Cb{i}' in p:p[f'Cb{i}']=c
                p['ProgramMode']=7+variant
                if variant==15:
                    for visibility in [0,1]:
                        p['Cb19']=(visibility,)*4;fbo.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                        got=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(-1,4)[0]
                        value=(np.array([.2,.3,.4,.5])+np.array(layer['cbuffer'][15])+np.array(layer['cbuffer'][16])*.25)*layer['cbuffer'][17][0]
                        expected=np.r_[value[:3]*value[3],value[3]*layer['cbuffer'][18][0]] if visibility>=layer['cbuffer'][20][0] else np.zeros(4)
                        error=float(abs(got-expected).max());assert error<1e-5,(got,expected)
                        results.append(dict(variant=variant,visibility=visibility,max_error=error))
                elif variant==16:
                    p['FlowWrap1']=(1,1)
                    for energy in [0,.25,1]:
                        p['Cb14']=(energy,)*4;fbo.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                        got=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(4,4,4)
                        y,x=np.mgrid[:4,:4];uv=np.stack([(x+.5)/4,(y+.5)/4],axis=-1)
                        band=lambda u,c:np.clip(c[1]*abs(u+c[2])+c[0],0,1)
                        value=.2*(np.array(layer['cbuffer'][13])+np.array(layer['cbuffer'][11]))
                        coverage=band(uv[...,0],layer['cbuffer'][8])*band(uv[...,1],layer['cbuffer'][9])
                        expected=np.zeros_like(got);expected[...,:3]=value[:3]*value[3]*energy*coverage[...,None]**2
                        error=float(abs(got-expected).max());assert error<1e-5,(got,expected)
                        results.append(dict(variant=variant,energy=energy,max_error=error))
                else:raise ValueError('Not a new blade program')
    if {r['variant'] for r in results}!={15,16}:raise ValueError('Missing program acceptance')
    report=dict(status='passed',renderer=ctx.info['GL_RENDERER'],cases=results,
                scope='real shipped GLSL compilation and forward color/alpha/visibility arithmetic; not Minecraft in-game acceptance')
    _project_path(Path(output)).write_text(json.dumps(report,indent=2))
    return report


if __name__=='__main__':
    import argparse
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('roots',nargs='+',type=Path);parser.add_argument('--output',required=True,type=Path)
    args=parser.parse_args();result=run(args.roots,args.output)
    print('BLADE_GPU_OK',len(result['cases']),max(c['max_error'] for c in result['cases']))
