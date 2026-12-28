"""Check untouched source topology and GPU glimmer equation against source constants."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,sys
from pathlib import Path
import numpy as np
from PIL import Image
REPO=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(REPO/'build/native-screen-python')))
import moderngl
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
source={p['index']:p for p in read(_project_path(Path('E:/A1/loot/source/80C31379/mesh.json')))}
glimmer_source={p['index']:p for p in read(_project_path(Path('E:/A1/loot/glimmer-extra-source/80C31199/mesh.json')))}
model=read(_project_path(REPO/'src/main/resources/assets/destiny2mod/models/loot/native.json'))
for name,parts in model['models'].items():
    assert len(parts)==(2 if name.startswith('glimmer') else 3 if name=='material' else 4)
    for part in parts:
        src=(glimmer_source if name.startswith('glimmer') else source)[part['source_part']];v=np.array(part['vertices']);p=np.array(src['positions']);n=np.array(src['normals']);uv=np.array(src['uv'])
        np.testing.assert_array_equal(v[:,:3],p[:,[0,2,1]]*[1,1,-1])
        np.testing.assert_array_equal(v[:,3:6],n[:,[0,2,1]]*[1,1,-1])
        np.testing.assert_allclose(v[:,6:8],np.column_stack([uv[:,0],1-uv[:,1]]))
        ids={x:i for i,x in enumerate(src['vertex_indices'])}
        assert part['triangles']==[[ids[i] for i in t] for t in src['triangles']]

core=_project_path(REPO/'src/main/resources/assets/minecraft/shaders/core')
ctx=moderngl.create_standalone_context(require=330)
vs='''#version 150
in vec2 point;uniform vec3 View;out vec2 uv;out vec3 eyePosition,N,T,B;out float worldLight;
void main(){gl_Position=vec4(point,0,1);uv=point*.5+.5;eyePosition=-View;
N=vec3(0,0,1);T=vec3(1,0,0);B=vec3(0,1,0);worldLight=.3;}'''
program=ctx.program(vertex_shader=vs,fragment_shader=(core/'d2_loot_glimmer_block.fsh').read_text())
for u in read(core/'d2_loot_80c3ea3d.json')['uniforms']:
    if u['name'] in program and u['type']=='float':program[u['name']].value=tuple(u['values']) if u['count']>1 else u['values'][0]
maps=[];textures=[]
for index,tag in enumerate(['810893eb','80a683b8','80a68416']):
    pixels=np.array(Image.open(_project_path(REPO/f'src/main/resources/assets/destiny2mod/textures/entity/loot/source/{tag}.png')).convert('RGBA'))
    h,w=pixels.shape[:2];texture=ctx.texture((w,h),4,pixels.tobytes());texture.filter=(moderngl.LINEAR,moderngl.LINEAR);texture.repeat_x=texture.repeat_y=True;texture.use(index)
    program[f'Sampler{index}'].value=index;maps.append(pixels/255);textures.append(texture)
size=96;target=ctx.texture((size,size),4,dtype='f4');fbo=ctx.framebuffer([target]);fbo.use()
vao=ctx.vertex_array(program,[(ctx.buffer(np.array([-1,-1,3,-1,-1,3],dtype='f4').tobytes()),'2f','point')])
cb=next(m for m in read(_project_path(Path('E:/A1/loot/glimmer-extra-source/materials/materials.json'))) if m['material']=='80C3EA3D')['stages']['Pixel']['cbuffer']
uv=np.stack(np.meshgrid((np.arange(size)+.5)/size,(np.arange(size)+.5)/size),axis=-1)
def sample(index,q,point=False):
    p=maps[index];h,w=p.shape[:2]
    if point:
        i=np.floor(np.mod(q,1)*[w,h]).astype(int);return p[i[...,1],i[...,0]]
    q=q*np.array([w,h])-.5;lo=np.floor(q).astype(int);f=q-lo
    x=f[...,0,None];y=f[...,1,None]
    return (p[lo[...,1]%h,lo[...,0]%w]*(1-x)+p[lo[...,1]%h,(lo[...,0]+1)%w]*x)*(1-y)+(p[(lo[...,1]+1)%h,lo[...,0]%w]*(1-x)+p[(lo[...,1]+1)%h,(lo[...,0]+1)%w]*x)*y
errors=[];images=[]
for view in [(0,0,1),(.5,.2,1),(1,.3,.15),(0,0,-1),(.7,.2,-.8)]:
    view=np.array(view,dtype=float);view/=np.linalg.norm(view);program['View'].value=tuple(view)
    vao.render();actual=np.frombuffer(target.read(),dtype=np.float32).reshape(size,size,4)[...,:3]
    mask=sample(0,uv*cb[15][:2]+cb[15][2:])[...,1]*cb[16][0]+cb[16][1]
    n1=sample(1,uv*cb[26][:2]+cb[26][2:],True);n2=sample(2,uv*cb[28][:2]+cb[28][2:])
    xy=n1[...,:2]*cb[27][0]+cb[27][1]+n2[...,:2]*cb[29][0]+cb[29][1]
    normal=np.dstack((xy,np.sqrt(np.maximum(0,1-(xy*xy).sum(-1)))))
    normal/=np.linalg.norm(normal,axis=-1)[...,None];facing=normal@view
    base=np.array(cb[1][:3])+np.array(cb[2][:3])*np.minimum(1,np.maximum(0,mask)**cb[0][0])[...,None]
    rim=np.clip(facing*facing*cb[17][0]+cb[17][1],0,1)**cb[18][0]
    strength=np.clip(rim*np.maximum(0,cb[19][1]*mask+cb[19][0])**cb[20][0]*cb[21][0],0,1)
    emission=np.clip(np.array(cb[22][:3])+np.array(cb[23][:3])*strength[...,None],cb[24][0],cb[25][0])
    combined=base*.3+emission
    expected=combined
    error=float(np.max(abs(actual-expected)));assert error<.006,error;errors.append(error);images.append(actual)
view_delta=max(float(abs(images[0]-other).max()) for other in images[1:])
assert view_delta>.005,f'Original glimmer normal/emission must respond to viewing direction: {view_delta}'
shell=(core/'d2_loot_glimmer_shell.fsh').read_text();function=shell[shell.index('float volumeNoise('):shell.index('void main()')]
volume=np.frombuffer(_project_path(Path('E:/A1/loot/volume.rgba')).read_bytes(),np.uint8).reshape(64,64,64,4)[...,0]/255
atlas=np.array(Image.open(_project_path(REPO/'src/main/resources/assets/destiny2mod/textures/entity/loot/source/80d8a478_volume.png')).convert('RGBA'))
volumeTexture=ctx.texture((64,4096),4,atlas.tobytes());volumeTexture.filter=(moderngl.LINEAR,moderngl.LINEAR);volumeTexture.use(0)
vp=ctx.program(vertex_shader=vs,fragment_shader='#version 150\nuniform sampler2D Sampler3;uniform float Slice;in vec2 uv;out vec4 fragColor;\n'+function+'\nvoid main(){fragColor=vec4(volumeNoise(vec3(uv*3.7-1.2,Slice)));}')
vvao=ctx.vertex_array(vp,[(ctx.buffer(np.array([-1,-1,3,-1,-1,3],dtype='f4').tobytes()),'2f','point')])
volumeErrors=[]
for z in [-1.003,-.37,0,.237,.999,1.01,2.13]:
    vp['Slice'].value=z;vvao.render();actual=np.frombuffer(target.read(),dtype=np.float32).reshape(size,size,4)[...,0]
    q=np.dstack((uv*3.7-1.2,np.full((size,size),z)));q=1-abs(np.mod(q,2)-1);q=np.clip(q,.5/64,1-.5/64)*64-.5
    lo=np.floor(q).astype(int);f=q-lo;expected=np.zeros((size,size))
    for a in range(2):
        for b in range(2):
            for c in range(2):
                i=np.minimum(lo+np.array([a,b,c]),63);weight=(f[...,0] if a else 1-f[...,0])*(f[...,1] if b else 1-f[...,1])*(f[...,2] if c else 1-f[...,2])
                expected+=volume[i[...,2],i[...,1],i[...,0]]*weight
    error=float(abs(actual-expected).max());assert error<.006,error;volumeErrors.append(error)
report={'source_geometry_verified':True,'source_parts':{n:[p['source_part'] for p in ps] for n,ps in model['models'].items()},'gpu_glimmer_max_errors':errors,'gpu_volume_mirror_trilinear_errors':volumeErrors,'view_dependent_sampling_verified':True,'scope':'Source local sampling equations + documented LDR adapter, not original D2 scene/HDR fidelity.'}
(_project_path(REPO/'docs/loot/material_checks.json')).write_text(json.dumps(report,indent=2)+'\n')
print(json.dumps(report))
