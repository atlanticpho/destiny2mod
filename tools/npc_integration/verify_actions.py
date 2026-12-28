from pathlib import Path
import json,struct,hashlib,sys
import numpy as np
D=Path(sys.argv[1])
A=Path('src/main/resources/assets/destiny2mod')
manifest=json.loads((D/'index.json').read_text())
rows=[];branches=0;count=0;trans=0;frames=0;seams=[];jumps=[];totprops=0
for name,desc in manifest.items():
 p=A/f'sanctuary/actions/{name}.bin'
 assert hashlib.sha256(p.read_bytes()).hexdigest()==desc['sha256']
 geom=json.loads((A/f'geo/npc/{name}.geo.json').read_text())['minecraft:geometry'][0]['bones']
 names={b['name'] for b in geom}
 with p.open('rb') as stream:
  u=lambda:struct.unpack('>I',stream.read(4))[0]
  s=lambda:stream.read(struct.unpack('>H',stream.read(2))[0]).decode()
  def arr(n):
   v=np.frombuffer(stream.read(4*n),'>f')
   assert len(v)==n and np.isfinite(v).all()
   return v
  assert u()==0x4e504302 and u()==16
  targets=[s()for i in range(16)]; assert len(set(targets))==16 and set(targets)<=names
  models=u()
  for i in range(models):
   tex=s();assert (A/f'textures/entity/npc/prop_{tex}.png').exists()
   array=arr(u()*9).reshape(-1,9);assert len(array)%3==0
  assert u()==len(desc['branches'])
  for w in desc['branches']:
   branches+=1;assert s()==w['sequence']
   delays=arr(4); assert np.allclose(delays[:3],[.5,1,.1])
   assert u()==len(w['clips'])
   poses=[]
   for clip in w['clips']:
    assert s()==clip['source'][-8:];event,hold=arr(2);nf=u();assert nf==clip['frames']
    assert np.allclose([event,hold],[clip['event'],clip['hold']]) and hold>=event and nf>=2
    m=arr(nf*67).reshape(nf,67);count+=1;frames+=nf
    assert np.max(abs(np.linalg.norm(m[:,3:].reshape(-1,4),axis=1)-1))<1e-5
    poses.append(m);np_=u();totprops+=np_
    for j in range(np_):
     assert u()<models
     start,length,variant=u(),u(),u();assert 0<=start<start+length<=nf
     assert variant<=5 and [start,length]==clip['props'][j]
     prop=arr(length*7).reshape(-1,7)
     assert np.max(abs(np.linalg.norm(prop[:,3:],axis=1)-1))<1e-5
   for g,group in enumerate(w['groups']):
    assert [u()for i in range(u())]==group
    assert bool(group)==(g!=4 or name!='tess')
    if g in (2,3):trans+=len(group);continue
    if not group:continue
    base=poses[group[0]]
    for k in group:
     def diff(v1,v2):
      q1=v1[3:].reshape(-1,4);q2=v2[3:].reshape(-1,4)
      return round(float(np.max(2*np.arccos(np.clip(abs((q1*q2).sum(1)),0,1))*180/np.pi)),2)
     m=poses[k];t=(name,g,w['clips'][k]['source'][-8:])
     if k==group[0]:seams.append((diff(m[0],m[-1]),*t))
     else:jumps.append((max(diff(m[0],base[0]),diff(m[-1],base[0])),*t))
   rows.append([name,w['sequence'],*map(float,delays),[[w['clips'][k]['source'][-8:]for k in group]for group in w['groups']]])
  assert not stream.read(1)
print('rigs branches transitions clips frames prop ranges',len(manifest),branches,trans,count,frames,totprops)
print('base end to start',sorted(seams,reverse=True)[:6])
print('extra to base',sorted(jumps,reverse=True)[:8])
(D/'verification.json').write_text(json.dumps(dict(rows=rows,seams=seams,gesture_deltas=jumps,transitions=trans,clips=count,frames=frames,prop_ranges=totprops),indent=2))
