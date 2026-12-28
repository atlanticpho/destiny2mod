"""Compile/link the shipped GLSL and compare actual GPU pixels to an independent CPU reference.

Install moderngl into build/native-screen-python, or use an interpreter providing it.
These are shader/coordinate tests, not an assertion of Minecraft integration or D2 visual parity.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'build/native-screen-python')))
import moderngl
import numpy as np
from PIL import Image, ImageDraw

SHADERS = _project_path(ROOT / 'src/main/resources/assets/minecraft/shaders/core')
OUT = _project_path(ROOT / 'build/native-screen-checks')


def reference(source, count, cb):
    h,w,_ = source.shape
    x,y = np.meshgrid((np.arange(w)+.5)/w,1-(np.arange(h)+.5)/h)
    uv = np.stack([x,y],axis=-1)
    direction = cb[3][:2] - uv*cb[3][2]
    with np.errstate(divide='ignore',invalid='raise'):
        bounds = np.maximum((1-uv)/direction,-uv/direction)
    ray = np.minimum(np.minimum(bounds[...,0],bounds[...,1]),1)[...,None]*direction*cb[1][0]
    length = np.linalg.norm(ray,axis=-1,keepdims=True)
    step = ray*cb[4][0]/(length+1e-6)*np.minimum(cb[2][0],length)
    weights = np.concatenate([cb[s] for s in range(5,9)])[:count]
    out = np.zeros_like(source,dtype=np.float64)
    for i,weight in enumerate(weights):
        p = uv+i*step
        # D3D top-left coordinates to GL bottom-left storage, bilinear clamp-to-edge.
        fx = np.clip(p[...,0]*w-.5,0,w-1)
        fy = np.clip((1-p[...,1])*h-.5,0,h-1)
        x0,y0 = fx.astype(int),fy.astype(int)
        x1,y1 = np.minimum(x0+1,w-1),np.minimum(y0+1,h-1)
        ax,ay = (fx-x0)[...,None],(fy-y0)[...,None]
        color = (source[y0,x0]*(1-ax)+source[y0,x1]*ax)*(1-ay)+(source[y1,x0]*(1-ax)+source[y1,x1]*ax)*ay
        out += color*weight
    return out*cb[9][0]


def main():
    OUT.mkdir(parents=True,exist_ok=True)
    ctx = moderngl.create_standalone_context(require=320)
    manifest = json.loads((_project_path(ROOT/'art/abilities/d2_grenades_86657/native_screen_port.json')).read_text())
    results=[]
    thumbnails=[]
    for pipeline in manifest['pipelines']:
        n=pipeline['taps'];name=pipeline['runtime_shader']
        fsh=(SHADERS/f'{name}.fsh').read_text()
        assert hashlib.sha256(fsh.encode()).hexdigest()==pipeline['glsl_sha256']
        program=ctx.program(vertex_shader=(SHADERS/f'{name}.vsh').read_text(),fragment_shader=fsh)
        vertices=ctx.buffer(np.array([-1,-1,0, 3,-1,0, -1,3,0],dtype='f4').tobytes())
        vao=ctx.vertex_array(program,[(vertices,'3f','Position')])
        for w,h in [(64,48),(63,47)]:
            x,y=np.meshgrid(np.arange(w)/w,np.arange(h)/h)
            source=np.stack([x,y,((x*8).astype(int)%2)^((y*8).astype(int)%2),np.ones_like(x)],axis=-1).astype('f4')
            tex=ctx.texture((w,h),4,source.tobytes(),dtype='f4');tex.filter=(moderngl.LINEAR,moderngl.LINEAR)
            tex.repeat_x=False;tex.repeat_y=False
            target=ctx.texture((w,h),4,dtype='f4');fbo=ctx.framebuffer([target]);fbo.use()
            tex.use(0);program['Scene'].value=0
            for strength in (0,.08,.4):
                for center in ((.5,.5),(.2,.7)):
                    for weighted in (False,True):
                        cb={i:np.zeros(4,dtype='f4') for i in range(1,11)}
                        cb[1][0]=strength;cb[2][0]=.15;cb[3][:]=[*center,1,0]
                        cb[4][:]=pipeline['default_outputs'][4]
                        weights=np.linspace(.2,1.5,n,dtype='f4') if weighted else np.ones(n,dtype='f4')
                        for i,value in enumerate(weights): cb[5+i//4][i%4]=value
                        cb[9][0]=1/sum(weights);cb[10][:]=[w,h,1/w,1/h]
                        for slot in pipeline['uniform_slots']:program[f'CB{slot}'].value=tuple(cb[slot])
                        vao.render(moderngl.TRIANGLES)
                        actual=np.frombuffer(fbo.read(components=4,dtype='f4'),dtype='f4').reshape(h,w,4)
                        expected=reference(source,n,cb)
                        error=float(np.max(np.abs(actual-expected)))
                        assert np.isfinite(actual).all(),(n,w,h,strength,center)
                        assert np.max(np.abs(actual-expected)[...,[0,1,3]])<.0001,(n,w,h,strength,center,weighted,error)
                        # GL linear filtering quantizes interpolation fractions on this GPU;
                        # the high-contrast checker gets a 1/256 error bound, gradients stay tighter.
                        assert error<1/256,(n,w,h,strength,center,weighted,error)
                        if strength==0:assert np.max(np.abs(actual-source))<.0002
                        results.append(dict(taps=n,size=[w,h],strength=strength,center=center,weighted=weighted,max_error=error))
                        if (w,strength,center,weighted)==(64,.08,(.5,.5),False):
                            thumbnails.append((f'{n} taps',actual.copy()))
                            if n==8:thumbnails.insert(0,('Input',source.copy()))
            fbo.release();target.release();tex.release()
        vao.release();vertices.release();program.release()
    report=dict(renderer=ctx.info['GL_RENDERER'],gl_version=ctx.info['GL_VERSION'],cases=len(results),
        maximum_error=max(r['max_error'] for r in results),checks=results,minecraft_in_game_verified=False)
    (OUT/'report.json').write_text(json.dumps(report,indent=2)+'\n')
    sheet=Image.new('RGB',(512,424),'#17191d');draw=ImageDraw.Draw(sheet)
    for i,(label,frame) in enumerate(thumbnails):
        image=Image.fromarray((np.clip(frame[::-1,:,:3],0,1)*255).astype('uint8')).resize((256,192))
        col,row=i%2,i//2
        sheet.paste(image,(col*256,row*212+20));draw.text((col*256+8,row*212+4),label,fill='white')
    sheet.save(OUT/'native_radial_gpu.png')
    ctx.release()
    print(json.dumps({k:v for k,v in report.items() if k!='checks'}))


if __name__=='__main__':main()
