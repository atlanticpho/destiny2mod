"""Compare the shipped eye fragment program with source three-mask equations on GL.

Also checks the signed-short tangent transport through the shipped vertex shader.
This is shader math/transport verification, not a full D2 TFX/HDR visual claim.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import sys
from pathlib import Path
import numpy as np
from PIL import Image

REPO = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(REPO / 'build/native-screen-python')))
import moderngl


def main():
    core = _project_path(REPO / 'src/main/resources/assets/minecraft/shaders/core')
    fragment = (core / 'd2_ghost_eye.fsh').read_text()
    vertex = (core / 'd2_ghost_eye.vsh').read_text()
    source = _project_path(Path('E:/A1/ghost/eye/materials/materials.json'))
    constants = next(m for m in json.loads(source.read_text(encoding='utf-8-sig')) if m['material'] == '80CF64DF')['stages']['Pixel']['cbuffer']
    mask = np.array(Image.open(_project_path(REPO / 'src/main/resources/assets/destiny2mod/textures/entity/ghost/generalist_eye_mask.png')).convert('RGB'))[..., 0]
    h, w = mask.shape
    assert max(mask[0].max(),mask[-1].max(),mask[:,0].max(),mask[:,-1].max()) == 0
    ctx = moderngl.create_standalone_context(require=330)
    texture = ctx.texture((w, h), 1, mask.tobytes())
    texture.filter = (moderngl.LINEAR, moderngl.LINEAR)
    texture.repeat_x = texture.repeat_y = True
    texture.use(0)
    lids=[]
    for unit,name in [(1,'generalist_eye_lid'),(2,'generalist_eye_lid_secondary')]:
        pixels=np.array(Image.open(_project_path(REPO / f'src/main/resources/assets/destiny2mod/textures/entity/ghost/{name}.png')).convert('RGB'))[...,0]
        lid=ctx.texture((pixels.shape[1],pixels.shape[0]),1,pixels.tobytes());lid.filter=(moderngl.LINEAR,moderngl.LINEAR)
        lid.repeat_x=lid.repeat_y=True;lid.use(unit);lids.append((pixels,lid))
    target = ctx.texture((w, h), 4, dtype='f4')
    fbo = ctx.framebuffer([target]); fbo.use()
    program = ctx.program(vertex_shader='''#version 150
in vec2 point;
uniform vec3 View;
uniform float Closure;
out vec2 uv; out vec3 eyePosition; out vec3 eyeNormal;
out vec3 eyeTangent; out vec3 eyeBitangent;
out float eyeClosure;
void main() {
    gl_Position=vec4(point,0,1); uv=point*.5+.5;
    eyePosition=-View; eyeNormal=vec3(0,0,1);
    eyeTangent=vec3(1,0,0); eyeBitangent=vec3(0,1,0);
    eyeClosure=Closure;
}''', fragment_shader=fragment)
    vao = ctx.vertex_array(program, [(ctx.buffer(np.array([-1,-1,3,-1,-1,3], dtype='f4').tobytes()), '2f', 'point')])
    uniforms = json.loads((core / 'd2_ghost_eye.json').read_text())['uniforms']
    for u in uniforms:
        if u['name'] in program and u['type'] == 'float':
            program[u['name']].value = tuple(u['values']) if u['count'] > 1 else u['values'][0]
    program['FogStart'].value=100; program['FogEnd'].value=200
    for i in range(3):program[f'Sampler{i}'].value=i
    uv = np.stack(np.meshgrid((np.arange(w)+.5)/w, (np.arange(h)+.5)/h), axis=-1)
    def sample(coords,mask=mask,border=True):
        h,w=mask.shape
        texel=coords*np.array([w,h])-.5; lo=np.floor(texel).astype(int); f=texel-lo
        a=mask[lo[...,1]%h,lo[...,0]%w]/255.
        b=mask[lo[...,1]%h,(lo[...,0]+1)%w]/255.
        c=mask[(lo[...,1]+1)%h,lo[...,0]%w]/255.
        d=mask[(lo[...,1]+1)%h,(lo[...,0]+1)%w]/255.
        filtered=(a*(1-f[...,0])+b*f[...,0])*(1-f[...,1])+(c*(1-f[...,0])+d*f[...,0])*f[...,1]
        return np.where(np.all((coords>=0)&(coords<=1),axis=-1),filtered,0) if border else filtered
    checks=[]; images=[]
    cases=[(v,0) for v in [(0,0,1),(.25,.1,1),(-.3,.12,1),(.7,-.3,1),(2,1,1),(0,0,-1)]]
    cases += [((0,0,1),v) for v in [.2,.5,.8,1]]
    primary=sample(uv,lids[0][0],False);secondary=sample(uv,lids[1][0],False)
    for view,closure in cases:
        program['Closure'].value=closure
        program['View'].value=view; fbo.clear(); vao.render()
        gpu=np.frombuffer(target.read(), dtype='f4').reshape(h,w,4)
        if view[2] < 0:
            expected=np.zeros((h,w,3))
        else:
            direction=np.array([view[0],-view[1]])/view[2]
            near=sample(uv-direction*constants[13][0])[...,None]
            base=sample(uv)[...,None]; far=sample(uv-direction*constants[16][0])[...,None]
            native=near*np.array(constants[14])+(1-constants[18][0])*base*np.array(constants[15])+constants[18][0]*far*np.array(constants[17])
            native[...,:3]*=((primary>closure)&(secondary>0))[...,None]
            expected=np.clip(native[...,:3]*native[...,3,None],0,1)**(1/2.2)
        error=float(np.max(np.abs(gpu[...,:3]-expected)))
        # Normalized 8-bit texture filtering has driver interpolation precision;
        # allow one 8-bit display level after the nonlinear gamma conversion.
        assert error < 1/255, (view,closure,error)
        assert np.isfinite(gpu).all()
        checks.append(dict(view=view,closure=closure,max_error=error));images.append(gpu)
    assert np.max(np.abs(images[0]-images[1])) > .1, 'Parallax did not move the source shape'
    assert images[-1][...,:3].max()==0, 'Fully closed authored eyelid must extinguish the eye'
    visible=[np.count_nonzero(im[...,:3].max(axis=-1)) for im in [images[0],*images[-4:]]]
    assert all(a>b for a,b in zip(visible,visible[1:])),visible

    # Capture the real VS outputs, including signed integer attributes and both
    # handedness signs, to detect a black eye caused by a flipped tangent frame.
    transport=ctx.program(vertex_shader=vertex,varyings=['eyeNormal','eyeTangent','eyeBitangent','eyeClosure'])
    for name in ['ModelViewMat','ProjMat']: transport[name].write(np.eye(4,dtype='f4').tobytes())
    record=np.zeros(2,dtype=[('p','f4',3),('uv','f4',2),('uv1','i2',2),('uv2','i2',2),('n','f4',3),('color','u1',4)])
    record['p'][:,2]=-1;record['n'][:,2]=1;record['uv1'][:,0]=32767;record['uv2'][:,1]=[32767,-32767]
    record['color']=[[0x12,0x34,255,255],[0xab,0xcd,255,255]]
    vb=ctx.buffer(record.tobytes()); out=ctx.buffer(reserve=2*10*4)
    vao2=ctx.vertex_array(transport,[(vb,'3f 2f 2i2 2i2 3f 4f1','Position','UV0','UV1','UV2','Normal','Color')],skip_errors=True)
    vao2.transform(out,mode=moderngl.POINTS,vertices=2)
    got=np.frombuffer(out.read(),dtype='f4').reshape(2,10)
    expected=np.array([[0,0,1,1,0,0,0,1,0,0x1234/65535],[0,0,1,1,0,0,0,-1,0,0xabcd/65535]])
    assert np.allclose(got,expected,atol=1e-6),got
    report=dict(renderer=ctx.info['GL_RENDERER'],fragment_sha256=hashlib.sha256(fragment.encode()).hexdigest(),
                vertex_sha256=hashlib.sha256(vertex.encode()).hexdigest(),cases=checks,
                signed_tangent_transport=True,per_vertex_eyelid_transport=True,source_eyelid_comparisons_verified=True,
                external_overrides_and_exposure_verified=False)
    (_project_path(REPO/'docs/ghost/eye_gpu_verification.json')).write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(report,indent=2))


if __name__=='__main__': main()
