"""Offline only. Replay 245298 numerical motion inputs with D3D11 WARP and
check the installed control tables. No install lookup, resource writes or client.
Requires NumPy, moderngl, texture2ddecoder, and the existing weapon tools.
"""
from pathlib import Path
import argparse,csv,json,struct,hashlib
root=Path(__file__).resolve().parents[2]
rs=root/'src/main/resources/assets'
a=rs/'destiny2mod/native'
sh=rs/'minecraft/shaders/core'
def read(p):return json.loads(p.read_text('utf-8-sig'))
def rows(p):return list(csv.DictReader(p.open(encoding='utf-8-sig')))
args=argparse.ArgumentParser()
args.add_argument('--chain',type=Path)
args.add_argument('--delivery',type=Path)
options=args.parse_args()
out=options.chain
f=options.delivery
deps=rows(root/'docs/FIKRUL_GPU_DEPENDENCIES.csv')
import moderngl as gl,numpy as np,texture2ddecoder as dec
ctx=gl.create_standalone_context(require=330)
sp='d2_perk_sprite'
p=ctx.program(vertex_shader=(sh/(sp+'.vsh')).read_text(),fragment_shader=(sh/(sp+'.fsh')).read_text())
for name in ['ModelViewMat','ProjMat']:p[name].write(np.eye(4,dtype='f4').tobytes())
p['BurstProjection'].value=(1.01,-.1)
for slot,name in enumerate(['Sampler0','SourcePalette','SourceShape','BurstDetail','SourceNoise']):p[name].value=slot
dim=96
fb=ctx.simple_framebuffer((dim,dim),dtype='f4');fb.use()
depth=ctx.texture((dim,dim),1,dtype='f4')
verts=np.array([[x,y,0,(x+1)*.5,(y+1)*.5,1,1,1,1]for y in [-1,1]for x in [-1,1]],dtype='f4')
buf=ctx.buffer(verts.tobytes())
vao=ctx.vertex_array(p,[(buf,'3f 2f 4f','Position','UV0','Color')])
def asset(path):
 ns,path=path.split(':');return (rs/ns/path).read_bytes()
def check_layer(layer):
 k=layer['work'];b=asset(layer['curves'])
 magic,work,n,*counts=struct.unpack_from('<4sHH8H',b)
 assert magic==b'FMB1'and work==k
 p['Mode'].value={6:33,9:34,10:35,11:36}[k]
 textures=[]
 for m in layer['maps']:
  fmt=m['format'];w,h=m['width'],m['height']
  pixels={72:dec.decode_bc1,80:dec.decode_bc4,83:dec.decode_bc5}[fmt](asset(m['resource']),w,h)
  rgb=np.frombuffer(pixels,dtype='u1').reshape(h,w,4)[:,:,[2,1,0,3]].copy()
  t=ctx.texture((w,h),4,rgb.tobytes(),internal_format=0x8C43 if fmt==72 else 0x8058)
  t.repeat_x=t.repeat_y=m['wrap'];textures.append(t)
 for i,t in enumerate(textures):t.use(i)
 depth.use(4)
 data=np.frombuffer(b,dtype='<f4',offset=24).reshape(-1,n)
 def measure(z):
  depth.write(np.full((dim,dim),z,'f4').tobytes())
  fb.clear();vao.render(gl.TRIANGLE_STRIP)
  im=np.frombuffer(fb.read(components=4,dtype='f4'),dtype='f4').reshape(-1,4)
  assert np.isfinite(im).all()
  return int(np.any(im[:,:3]>0,axis=1).sum())
 result=[]
 for count in counts:
  hits=[]
  for i in [1,count//4,count//2]:
   t=data[i]
   p['BurstTint'].value=(0,0,0,t[7]) if k==6 else tuple(t[8:12])
   if k==11:p['BurstParams'].value=(t[12],0.,0.,0.)
   if k in (9,10):
    p['BurstUV'].value=tuple(t[12:16])
    p['BurstParams'].value=(*t[16:19],t[19]if k==10 else t[3])
    if k==10:p['BurstPalette'].value=tuple(t[20:24])
    assert measure(0)==0
   hits.append(measure(1))
  result.append(max(hits))
  data=data[count:]
 print('work',k,'pixels',result)
 assert min(result)>0 and len(data)==0
 for tex in textures:tex.release()
for layer in read(a/'mini_screeb_perk_particles.json')['explosion']:
 if 'motion'in layer:check_layer(layer['motion'])

if not(out and f):raise SystemExit
import ctypes as C,re,numpy as np
compiler=C.WinDLL('d3dcompiler_47.dll')
def asm(b):
 blob=C.c_void_p()
 hr=compiler.D3DDisassemble(b,len(b),0,None,C.byref(blob))
 assert not hr
 def call(idx,t):
  return C.WINFUNCTYPE(t,C.c_void_p)(C.cast(blob,C.POINTER(C.POINTER(C.c_void_p))).contents[idx])(blob)
 try:return C.string_at(call(3,C.c_void_p),call(4,C.c_size_t)).decode().splitlines()
 finally:call(2,C.c_ulong)
def program(x):return (f/'shaders'/(x['shader_body']+'.dxbc')).read_bytes()
def raw(x):return (out/'raw'/(x['compute_material']+'.bin')).read_bytes()
def chunk(b,at,sz):
 count,rel=struct.unpack_from('<Qq',b,at)
 pos=at+8+rel+16
 assert not count or pos+sz*count<=len(b)
 return b[pos:pos+sz*count]

from source_projectile_stasis import NativeCompute,SEEDS,_constants
from source_projectile_kinetic import machine
def setup(group):
 desc=[asm(program(x))for x in group]
 strides=[sum('store_uav' in s for s in seq)for seq in desc]
 cb=[np.frombuffer(chunk(raw(x),912,16),'<f4').reshape(-1,4).copy()for x in group]
 t=chunk(raw(group[1]),864,1)
 step=[t[i+4] for i in range(len(t)-4) if t[i:i+4]==bytes([74,27,78,82])]
 for k in step:cb[1][k]=1/60
 slot=2 if any('dcl_resource_buffer' in l and 't2'in l for l in desc[1])else 0
 if bytes([76,27,1,83,25])in t:cb[1][25:28]=np.eye(4,dtype=np.float32)[:3]
 links=[]
 for i,x in enumerate(group):
  t=chunk(raw(x),864,1)
  for j in range(len(t)-4):
   if t[j:j+2]==bytes([75,26])and t[j+3]==82:links.append((i,t[j+4],t[j+2]))
 return [program(x)for x in group],strides,cb,slot,links,read(out/'programs'/(group[0]['cpu']+'.json'))
def simulate(gpu,params,seed,n):
 (b,u,p),(ns,nu,nr),cb,slot,links,pr=params
 if links:
  m=machine(pr,seed,4)
  for st in (7,0,1,6,2,3):m.stage(st)
  for i,dst,src in links:cb[i][dst]=m.banks[5,src]
 birth=_constants({'cbuffer':cb[0]},'birth',seed)
 prep=_constants({'cbuffer':cb[2]},'prepare',seed)
 cb[1][89,0]=1
 update={0:cb[1],9:birth[9],10:birth[10]}
 if slot:
  view=np.zeros((16,4),np.float32);view[3,3]=1;view[12]=1
  update[12]=view;cb[1][0,0]=1e-4
 state=gpu.execute(b,birth,1,stride=ns)
 for i in range(n):
  frame=gpu.execute(p,prep,1,state,stride=nr)
  yield state[0],frame[0]
  state=gpu.execute(u,update,1,state,stride=nu,source_slot=slot)

def simulate_all():
 gpu=NativeCompute(driver=5)
 try:
  for i in range(0,len(deps),3):
   x=deps[i];work=int(x['work']);params=setup(deps[i:i+3])
   age=0 if work in (4,6)else 2 if work==13 else 1
   variants=[]
   for seed in SEEDS:
    samples=[]
    for step,(_,frame)in enumerate(simulate(gpu,params,seed,480)):
     if frame[age,3]>=.999:break
     samples.append(frame)
    assert step<479 and len(samples)>1,(work,seed,step)
    variants.append(np.stack(samples))
   yield work,variants
 finally:gpu.close()

def controls(work,s):
 if work==6:
  # local position, size, direction, gain, XY, angle
  return [*s[1,:3],s[3,1],*s[0,:3],s[3,2],*s[2,:2],s[2,3],0]
 if work==9:
  return [*s[2,:3],s[6,1],s[3,0],s[3,1],s[7,1]*6.282+s[3,3],0,*s[4,:3],s[7,0],*s[0],s[6,0],s[6,2],s[6,3],0]
 if work==10:
  return [*s[2,:3],s[7,2],s[3,0],s[3,1],s[8,3]*6.282+s[3,3],0,*s[4,:3],s[8,1],*s[0],s[6,2],s[7,3],s[8,0],s[7,1],s[5,3],s[5,2],s[6,3],s[7,0]]
 if work==11:
  return [*s[1,:3],s[3,2],*s[0,:3],s[3,0]+s[4,2]*6.282,*s[2,:3],s[4,0],s[3,3],0,0,0]
 raise ValueError(work)
def pack(work,variants):
 records=[np.asarray([controls(work,s)for s in v],dtype='<f4')for v in variants]
 assert len(records)==8 and all(np.isfinite(v).all()for v in records)
 return struct.pack('<4sHH8H',b'FMB1',work,records[0].shape[1],*[len(v) for v in records])+b''.join(x.tobytes() for x in records)

# Validate this bounded source set offline before running any original program.
index={d['shader_body']:d for d in rows(f/'program-index.csv')}
assert len(deps)==len(index)==27
for d in deps:
 rec=index[d['shader_body']]
 data=program(d)
 assert len(data)==int(d['body_bytes']) and hashlib.sha256(data).hexdigest()==d['body_sha256']
 assert rec['shader_header']==d['shader_header'] and rec['shader_kind']=='Compute'
 head=Path(rec['header_file']).read_bytes()
 assert hashlib.sha256(head).hexdigest()==d['header_sha256'] and struct.unpack_from('<I',head,8)[0]==len(data)
 assert struct.unpack_from('<I',raw(d),832)[0]==int(d['shader_header'],16)
# 26 supplies CPU uniform vectors. 27:1 is evaluated with a local identity
# basis and 27:78 with a 60 Hz step. Unbound collision fields are not a
# reconstruction of terrain, camera, gravity transform or spawn distribution.
installed={d['motion']['work']:d['motion'] for d in read(a/'mini_screeb_perk_particles.json')['explosion'] if 'motion' in d}
for work,variants in simulate_all():
 sizes=list(map(len,variants))
 print('simulation',work,len(sizes),sum(sizes),min(sizes),max(sizes))
 if work in installed:
  assert asset(installed[work]['curves'])==pack(work,variants)
print('PASS 27 inputs, 9 families, 72 trajectory tests,',len(installed),'installed control sets')
