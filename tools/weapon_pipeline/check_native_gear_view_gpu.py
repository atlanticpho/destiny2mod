"""Execute the production view-colour include and compare the native MRT formula."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import sys
import numpy as np
from source_motion import read,write,sha
from source_gear_shell import view_color,view_fields
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl

def run(source,out):
    cb=np.asarray(next(m for m in read(_project_path(Path(source))/'materials/materials.json') if m['material']=='80D096BB')['stages']['Pixel']['cbuffer'])
    fields=view_fields(cb);path=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_native_view_color.glsl')
    ctx=moderngl.create_standalone_context(require=330)
    vs='#version 150\nin vec2 p;void main(){gl_Position=vec4(p,0,1);}'
    fs='#version 150\n'+path.read_text()+'''\nuniform vec3 Base, N, V;out vec4 result;
void main(){result=vec4(nativeGearViewColor(Base,N,V,vec2(.5)),1);}'''
    program=ctx.program(vertex_shader=vs,fragment_shader=fs);buffer=ctx.buffer(np.asarray([[-1,-1],[1,-1],[-1,1],[1,1]],'f4').tobytes())
    vao=ctx.vertex_array(program,[(buffer,'2f','p')]);fbo=ctx.simple_framebuffer((4,4),components=4,dtype='f4');fbo.use()
    values=np.zeros((48,4),'f4');values[:6]=fields;program['ViewColor'].write(values.tobytes());program['Sampler1'].value=1
    texture=ctx.texture((1,1),4,dtype='f4');texture.use(1);rows=[];rng=np.random.default_rng(12)
    for count in [0,1]:
        program['ViewColorCount'].value=count
        for index in [0,1,2]:
            texture.write(np.asarray([index/255,0,0,1],'f4').tobytes())
            for angle in np.linspace(0,np.pi,33):
                n=np.array([.2,-.1,1]);n/=np.linalg.norm(n);v=np.array([np.sin(angle),0,np.cos(angle)])
                base=rng.uniform(0,1,3);program['Base'].value=tuple(base);program['N'].value=tuple(n);program['V'].value=tuple(v)
                vao.render(moderngl.TRIANGLE_STRIP,vertices=4);got=np.frombuffer(fbo.read(components=4,dtype='f4'),'f4').reshape(4,4,4)[2,2,:3]
                expected=view_color(base,np.asarray(np.dot(n,v)**2),fields) if count==1 and index==1 else base
                rows.append(float(abs(got-expected).max()))
    result=dict(status='passed' if max(rows)<3e-6 else 'failed',cases=len(rows),max_error=max(rows),gpu=ctx.info['GL_RENDERER'],production_include_sha256=sha(path.read_bytes()),
                scope='Original nonzero view constants; 33 view angles; covered, uncovered, out-of-range and disabled material states')
    write(out,result);print(result)
    ctx.release()
    if result['status']!='passed':raise AssertionError('Live view colour differs from source formula')

if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('source');p.add_argument('--out',required=True);a=p.parse_args();run(a.source,a.out)
