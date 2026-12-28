"""Read-only flight regression. Run with NumPy, moderngl, texture2ddecoder.
Optional --delivery replays the numeric trajectories with Windows D3D11 WARP.
No client, install lookup, file writes, or screen access.
"""
from pathlib import Path
import argparse, json, hashlib, struct
root=Path(__file__).resolve().parents[2]
rs=root/'src/main/resources/assets'
a=rs/'destiny2_gunpack/native'
sh=rs/'minecraft/shaders/core'
def read(p):return json.loads(p.read_text('utf-8-sig'))
parser=argparse.ArgumentParser()
parser.add_argument('--delivery',type=Path)
r=parser.parse_args().delivery
import numpy as np,moderngl as gl,texture2ddecoder as dec
ctx=gl.create_standalone_context(require=330)
frag=(sh/'d2_projectile_effect.fsh').read_text()
direct=ctx.program(vertex_shader=(sh/'d2_projectile_effect.vsh').read_text(),fragment_shader=frag)
batch=(sh/'d2_projectile_batch.fsh').read_text().replace('#moj_import "d2_projectile_effect.fsh"',frag.split('\n',1)[1])
p=ctx.program(vertex_shader=(sh/'d2_projectile_batch.vsh').read_text(),fragment_shader=batch)
for u in ('ModelViewMat','ProjMat'):p[u].write(np.eye(4,dtype='f4').tobytes())
N=128
fb=ctx.simple_framebuffer((N,N),dtype='f4');fb.use()
p['FlightProjection'].value=(1.01,-.1)
p['SourceParameters'].value=3
p['Sampler0'].value=0;p['SourceMask'].value=1;p['SourceShape'].value=2
depth=ctx.texture((N,N),1,dtype='f4')
params=ctx.texture((6,1),4,dtype='f4')
def run(layer):
 mode=layer['mode']
 verts=np.array([[x,y,0,1,1,1,1,(x+1)*.5*(6 if mode>31 else 1),(y+1)*.5,0,0]for y in [-1,1] for x in [-1,1]],dtype='f4')
 buf=ctx.buffer(verts.tobytes())
 vao=ctx.vertex_array(p,[(buf,'3f 4f 2f 2i','Position','Color','UV0','UV1')])
 tex=[]
 for t in layer['nativeChains']:
  ns,path=t['resource'].split(':')
  raw=(rs/ns/path).read_bytes()
  assert hashlib.sha256(raw).hexdigest()==t['sha256']
  w,h,fmt=t['width'],t['height'],t['format']
  data={72:dec.decode_bc1,80:dec.decode_bc4,99:dec.decode_bc7}[fmt](raw,w,h)
  pixels=np.frombuffer(data,dtype='u1').reshape(h,w,4)[:,:,[2,1,0,3]].copy()
  tex.append(ctx.texture((w,h),4,pixels.tobytes(),internal_format=0x8058 if fmt==80 else 0x8C43))
 p['Mode'].value=mode
 for i,item in enumerate(tex):item.use(i)
 params.use(3);depth.use(2)
 def draw(z):
  depth.write(np.full((N,N),z,'f4').tobytes())
  fb.clear()
  vao.render(gl.TRIANGLE_STRIP)
  out=np.frombuffer(fb.read(components=4,dtype='f4'),dtype='f4').reshape(-1,4)
  assert np.isfinite(out).all()
  return int(np.any(out[:,:3]>0,axis=1).sum())
 counts=[]
 for variant in layer['variants']:
  rows=variant['samples']
  s=rows[len(rows)//5].copy()
  if mode==31:s[9]=1
  if mode==29:s[13]=s[1]
  data=np.array([*s[3:6],1,*s[6:14],*s[16:20],1,1,0,0,1,1,0,0],dtype='f4')
  params.write(data.tobytes())
  counts.append(draw(1))
  if mode in (29,32,33):assert draw(0)==0
 print(mode,layer['particle'],counts)
 assert min(counts)>0
 for item in [vao,buf,*tex]:item.release()
modes=set()
for gun in ('2376481550','370712896','3588934839'):
 for layer in read(a/f'weapon_{gun}_projectile_effects.json')['layers']:
  if layer['mode']>=29:run(layer);modes.add(layer['mode'])
assert modes==set(range(29,34))

# Check both independently registered shader interfaces.
surface=ctx.program(vertex_shader=(sh/'d2_actor_surface.vsh').read_text(),
                    fragment_shader=(sh/'d2_actor_surface.fsh').read_text())
for prog,file in ((surface,'d2_actor_surface'),(p,'d2_projectile_batch'),(direct,'d2_projectile_effect')):
 desc=read(sh/(file+'.json'))
 assert all(d['name'] in prog for d in desc['samplers'] if file=='d2_actor_surface')
 assert 'Layered' in prog if prog is surface else 'FlightProjection' in prog
print('PASS batch and material programs')
# Instrument the equations with scalar inputs, no art files or visible window.
def check_surface():
 n=17
 output=ctx.simple_framebuffer((n,n),dtype='f4')
 output.use()
 textures=[]
 for i,name in enumerate(('Sampler0','SurfaceMask','Sampler2','SurfaceNormal','DetailColor','DetailNormal','SurfaceDetail')):
  surface[name].value=i
  texture=ctx.texture((16,16),4,dtype='f4')
  texture.use(i)
  textures.append(texture)
 def set_input(slot,value):
  textures[slot].write(np.tile(np.array(value,'f4'),(16,16,1)).tobytes())
 for slot,value in enumerate(((.3,.3,.3,1),(.8,.4,.2,.6),(.8,.8,.8,1),(.5,.5,.8,1),
                             (.2,.3,.5,1),(.6,.55,.5,1),(.4,.5,.6,1))):
  set_input(slot,value)
 verts=np.array([[x,y,0,x*.5+.5,y*.5+.5,0,0,0,0,1]for y in (-1,1)for x in (-1,1)],dtype='f4')
 buf=ctx.buffer(verts.tobytes())
 vao=ctx.vertex_array(surface,[(buf,'3f 2f 2i 3f','Position','UV0','UV2','Normal')])
 proj=np.eye(4,dtype='f4')
 proj[2,2]=.01
 surface['ProjMat'].write(proj.tobytes())
 def measure(distance):
  mv=np.eye(4,dtype='f4')
  mv[3,2]=-distance
  surface['ModelViewMat'].write(mv.tobytes())
  output.clear()
  vao.render(gl.TRIANGLE_STRIP)
  data=np.frombuffer(output.read(components=3,dtype='f4'),dtype='f4')
  assert np.isfinite(data).all()
  return data.reshape(n,n,3)[n//2,n//2]
 for branch in (0,1):
  surface['Layered'].value=branch
  near=measure(1)
  far=measure(90)
  # With zero incident light, only the distance response remains.
  # The layered pattern above has no red emission and attenuates red albedo.
  assert far[2]>near[2] and far[1]>near[1]
  set_input(2,(0,0,0,1))
  tint=np.array([0,.025667237,.14658621]) if branch else np.array([.035601314,.10946171,.3662526])*.8
  for dist in (1,20,90):
   strength=1.8+45*np.clip((dist-2)/73.,0,1) if branch else 1.5+11*np.clip((dist-6)/44.,0,1)
   np.testing.assert_allclose(measure(dist),np.power(tint*strength,1/2.2),atol=2.e-5)
  set_input(2,(.8,.8,.8,1))
  set_input(1,(0,0,0,1))
  np.testing.assert_allclose(measure(1),measure(90),atol=1e-5)
  set_input(1,(.8,.4,.2,.6))
 for item in [vao,buf,output,*textures]:item.release()
check_surface()
print('PASS two surface responses with numeric inputs only')
if not r:raise SystemExit
wep={k:read(a/f'weapon_{k}_projectile_effects.json')for k in ['2376481550','370712896','3588934839']}
missing={row['particle']:key for key,prof in wep.items()for row in prof['layers'] if row['mode']>=29}
parts={y['tag']:y for y in read(r/'particle-inputs.json')if y['tag']in missing}
def tag(data,n):return '%08X'%struct.unpack_from('<I',data,n)[0]
roles={k:[tag(Path(row['source']['file']).read_bytes(),i)for i in (0,8,12,20,24)] for k,row in parts.items()}
csdata={t['material']:t for t in read(r/'material-stages.json')if t['stage']=='Compute'}
ix=read(r/'shader-source-index.json')
def info(i):return next(y for y in ix if any(t['material']==i and t['stage']=='Compute'for t in y['owners']))
def src(i):return Path(info(i)['hlsl']['file']).read_text('utf8')
from particle_curves import Machine
def bow(t,b,age=0,attached=0,life=0,seed=123):
 p=read(r/('particle-programs/'+t+'.json'))
 m=Machine(p,dict(B120D867=b,FCE565B9=attached,**{'0179D3CE':life,'49FCE899':3}),seed,host_scalars={1:0},transforms={0:np.array([[0,0,0,0],[0,0,0,1]],np.float32)})
 for bank in [1,2,4,5,6]:
  for i in range(12):m.banks[bank,i]=np.zeros(4)
 for st in [7,0,1,6,2,3]:m.stage(st)
 bank,index=p['descriptors'][0];m.banks[bank,index//4][index%4]=age;m.stage(4)
 return m
from source_projectile_stasis import NativeCompute,SEEDS,_constants
def compute(gpu,ids,seed=123,steps=1):
 bs,up,pr=ids
 def dx(i):
  b=Path(csdata[i]['program']).read_bytes()
  assert hashlib.sha256(b).hexdigest()==info(i)['sha256']
  return b
 def cb(i,stage):return _constants({'cbuffer':csdata[i]['constants']},stage,seed) if stage!='update' else {0:np.array(csdata[i]['constants'],np.float32)}
 birth=cb(bs,'birth')
 b=dx(bs);u=dx(up);q=dx(pr)
 stride=src(bs).count('store_uav_typed')
 stream=src(pr).count('store_uav_typed')
 state=gpu.execute(b,birth,1,stride=stride)
 prep=cb(pr,'prepare')
 update=cb(up,'update')
 update[0][89,0]=1
 if 'cb12[' in src(up):
  view=np.zeros((15,4),np.float32);view[3,3]=1;view[12]=1
  update[12]=view; update[0][0,0]=1e-4
 update.update({9:birth[9],10:birth[10]})
 tfx=csdata[up]['tfx']
 for i in range(len(tfx)-4):
  if tfx[i:i+4]==[74,27,78,82]:update[0][tfx[i+4],:]=1/60
 for n in range(steps):
  result=gpu.execute(q,prep,1,state,stride=stream)
  yield state[0],result[0]
  state=gpu.execute(u,update,1,state,stride=stride,source_slot=2 if 'Buffer<float4> t2' in src(up) else 0)

def pack(vals):
 assert len(vals)==20
 assert np.isfinite(vals).all()
 return [round(float(x),8)for x in vals]
def variant(gpu,k,seed,mode):
 rows=[]
 if mode in (32,33):
  cpu=roles[k][0]
  life=bow(cpu,0,seed=seed).scalar(10)
  for age in np.linspace(0,.999,64):
   m=bow(cpu,0,age,seed=seed); get=lambda i:m.banks[1,i]
   if mode==32:
    rows.append(pack([life*age,m.banks[5,4][0],0,1,1,1,get(3)[1],0,0,0,1,1,0,0,1,1,0,0,0,0]))
   else:
    rows.append(pack([life*age,m.banks[5,5][3],0,*m.banks[5,4][:3],get(7)[2],get(7)[3],get(8)[0],get(8)[1],*get(0),1,1,*get(1)]))
  return dict(lifetime=life,samples=rows)
 indices={29:(0,3),30:(2,2),31:(1,3)}
 for n,(state,record)in enumerate(compute(gpu,roles[k][1:4],seed,301)):
  age=float(record[indices[mode]])
  if n>0 and age>=.999:break
  t=n/60.
  if mode==29:
   x=[t,record[4,0],record[2,3],*record[3,:3],*record[4,1:3],*record[2,:2],*record[1,:3],0,1,1,*record[0,:3],0]
  if mode==30:
   x=[t,record[4,0],np.pi+record[3,0],1,1,1,*record[3,2:4],record[4,1],record[2,0],*record[1,:3],0,1,1,*record[0,:3],0]
  if mode==31:
   x=[t,record[4,2],record[5,2]*6.282+record[3,3],*record[3,:3],record[4,1],record[4,3],record[5,0],0,*record[1,:3],0,1,1,*record[2,:3],0]
  rows.append(pack(x))
 assert age>=.999 and len(rows)>1,(k,age,len(rows))
 life=n/60./age if age<1.2 else n/60.
 assert rows[-1][0]<life<=5
 return dict(lifetime=life,samples=rows,birth_seed=seed)

gpu=NativeCompute(driver=5)
try:
 for profile in wep.values():
  for layer in profile['layers']:
   k=layer['particle']
   if k not in missing:continue
   mode=layer['mode']
   assert layer['program']==roles[k][0]
   for seed,expected in zip(SEEDS,layer['variants'],strict=True):
    item=variant(gpu,k,seed,mode)
    np.testing.assert_allclose(item['lifetime'],expected['lifetime'],atol=1e-6)
    np.testing.assert_allclose(item['samples'],expected['samples'],atol=1e-6)
   print('PASS motion',k,len(layer['variants']))
finally:gpu.close()
for t,register,component,life in [('80CEC08E',3,1,0),('80CEC095',8,0,.3)]:
 for attached in (0,1):
  ref=bow(t,0,.28,attached,0)
  if attached:assert abs(ref.scalar(10)-life)<1e-6
  for sec in np.linspace(0,1,21):
   actual=bow(t,0,.28,attached,sec)
   factor=((.655172*sec-.310345)*sec-1.344828)*sec+1
   assert abs(actual.banks[1,register][component]-factor*ref.banks[1,register][component])<2e-6
print('PASS attachment and lifetime transfer')
