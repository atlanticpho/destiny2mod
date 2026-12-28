"""Production tangent-frame and lightmap sampling against geometric references."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import sys

import numpy as np

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'build/native-screen-python')))
import moderngl


def main():
    shaders = _project_path(ROOT / 'src/main/resources/assets/minecraft/shaders/core')
    vertex = (shaders / 'd2_gear_surface.vsh').read_text()
    fragment = (shaders / 'd2_gear_surface.fsh').read_text()
    block = fragment[fragment.index('    vec3 N=normalize(normal)'):fragment.index('    vec3 V=normalize(')]
    ctx = moderngl.create_standalone_context(require=430)
    program = ctx.program(vertex_shader=vertex, fragment_shader='''#version 150
uniform sampler2D Sampler3, Sampler2;
in vec2 uv, lightUv;
in vec3 position, normal;
out vec4 normalResult, lightResult;
void main(){
''' + block + '''
normalResult=vec4(N,1);lightResult=texture(Sampler2,lightUv);}
''', fragment_outputs={'normalResult': 0, 'lightResult': 1})
    buffers = {
        'Position': ctx.buffer(np.array([[-1,-1,0],[1,-1,0],[-1,1,0],[1,1,0]], 'f4').tobytes()),
        'Normal': ctx.buffer(np.tile([0,0,1], (4,1)).astype('f4').tobytes()),
        'UV0': ctx.buffer(reserve=4*2*4), 'UV2': ctx.buffer(reserve=4*2*4),
    }
    vao = ctx.vertex_array(program, [(buffers[name], '2i' if name=='UV2' else '2f' if name=='UV0' else '3f', name) for name in buffers])
    program['ModelViewMat'].write(np.eye(4, dtype='f4').tobytes())
    program['ProjMat'].write(np.eye(4, dtype='f4').tobytes())
    program['Sampler3'].value=3
    program['Sampler2'].value=2
    normal = ctx.texture((1,1),4,np.array([.65,.35,1,1],'f4').tobytes(),dtype='f4')
    normal.use(3)
    light = np.zeros((16,16,4), dtype='f4')
    for y in range(16):
        for x in range(16):
            light[y,x]=[x/15,y/15,((x*11+y*7)%17)/16,1]
    lightmap = ctx.texture((16,16),4,light.tobytes(),dtype='f4')
    lightmap.filter=(moderngl.LINEAR,moderngl.LINEAR)
    lightmap.repeat_x=lightmap.repeat_y=False
    lightmap.use(2)
    fbo=ctx.framebuffer([ctx.texture((4,4),4,dtype='f4') for _ in range(2)])
    fbo.use()
    base=np.array([[0,0],[1,0],[0,1],[1,1]],'f4')
    nz=np.sqrt(1-.3*.3-.3*.3)
    frames=[]
    for mirror_u in [False,True]:
        for mirror_v in [False,True]:
            uv=base.copy()
            if mirror_u:uv[:,0]=1-uv[:,0]
            if mirror_v:uv[:,1]=1-uv[:,1]
            frames.append((f'mirror_u={mirror_u},mirror_v={mirror_v}',uv,[(-1 if mirror_u else 1)*.3,(-1 if mirror_v else 1)*-.3,nz]))
    frames.append(('rotated90',np.stack([base[:,1],1-base[:,0]],axis=1),[.3,.3,nz]))
    rows=[]
    for label,uv,expected in frames:
        buffers['UV0'].write(uv.astype('f4').tobytes())
        buffers['UV2'].write(np.tile([7*16,11*16],(4,1)).astype('i4').tobytes())
        vao.render(moderngl.TRIANGLE_STRIP,vertices=4)
        got=np.frombuffer(fbo.read(components=4,attachment=0,dtype='f4'),np.float32).reshape(4,4,4)[2,2,:3]
        rows.append(dict(uv_case=label,expected=expected,actual=got.tolist(),max_error=float(abs(got-expected).max())))
    lights=[]
    for y in range(16):
        for x in range(16):
            buffers['UV2'].write(np.tile([x*16,y*16],(4,1)).astype('i4').tobytes())
            vao.render(moderngl.TRIANGLE_STRIP,vertices=4)
            got=np.frombuffer(fbo.read(components=4,attachment=1,dtype='f4'),np.float32).reshape(4,4,4)[2,2]
            lights.append(float(abs(got-light[y,x]).max()))
    maximum=max(r['max_error'] for r in rows)
    result=dict(status='passed' if maximum<1e-6 and max(lights)<1e-6 else 'failed',gpu=ctx.info['GL_RENDERER'],
        tangent_frames=rows,tangent_frame_max_error=maximum,lightmap_texels=len(lights),lightmap_max_error=max(lights),
        production_vertex_sha256=hashlib.sha256(vertex.encode()).hexdigest(),
        production_fragment_sha256=hashlib.sha256(fragment.encode()).hexdigest(),
        reference='Analytic plane dP/du,dP/dv for five independent UV orientations, and exact 16x16 texel values',
        scope='Actual production vertex source and tangent frame block executed on GPU; not a full lighting or gameplay test')
    out=_project_path(ROOT/'build/requested-weapons-20261006/iridescence/native-gear-frame-gpu-report.json')
    out.write_text(json.dumps(result,indent=2),encoding='utf-8')
    print(json.dumps({k:result[k] for k in ['status','gpu','tangent_frame_max_error','lightmap_texels','lightmap_max_error']}))
    ctx.release()
    if result['status']!='passed':raise SystemExit(1)


if __name__=='__main__':main()
