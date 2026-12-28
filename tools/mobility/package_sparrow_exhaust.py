"""Build the Sparrow nozzle mesh and ribbon materials from a guardian collection delivery.
Usage: python tools/mobility/package_sparrow_exhaust.py <guardian delivery folder> <parent 80C455F6.bin>
MC adapters: engine socket calibration in body coordinates, boost input, neutral
unidentified external channels, scene exposure and local emitter orientation.
"""
import json, sys
from pathlib import Path
root=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(root/'tools/weapon_pipeline'))
G=Path(sys.argv[1])
M=root/'src/main/resources/assets/destiny2mod'
def read(p):return json.loads(p.read_text('utf-8-sig'))
I=read(G/'collection-index.json')
sp=[x['variants'][0]for x in I['entries'] if '快雀'in x['request']['类别']]
CO={e['entity']:e['components'] for e in read(G/'direct-entity-components.json')}
B0=read(G/'direct-component-bodies.json')
pi={x['tag']:x for x in read(G/'particle-inputs.json')}
B0={x['tag']:x for x in B0}
groups={str(x['inventory_hash']):[(y['tag'],z['tag'],[(w['index'],w['parent_group'],p['particle_tag']) for w in B0[z['tag']]['parsed']['works']for p in w.get('particles',[])if p['particle_tag'] in pi]) for y in x['native_entity_models']for z in CO[y['tag']] if B0[z['tag']]['parsed']['works']]for x in sp}
pg=G/'particle-geometry-assets'
models=read(pg/'model-index.json')
ps={x['material']:x for x in read(G/'material-stages.json')if x['stage']=='Pixel'}
def pr(t):
 a=pi[t]['fields'];return read(G/('particle-programs/'+a[0]['tag']+'.json')),ps[a[-1]['tag']]
mx={x['tag']:x for x in models};tags=list(dict.fromkeys(t for l in groups.values()for _,_,w in l for i,g,t in w if t in mx))
import hashlib,struct
def hlsl(a):
 return (G/'shader-source'/(hashlib.sha256(Path(a['program']).read_bytes()).hexdigest()+'.hlsl')).read_text()
vs={x['material']:x for x in read(G/'material-stages.json')if x['stage']=='Vertex'}
from particle_curves import Machine
from source_spatial_flash import point_count
import numpy as np
def ageSample(m,age,drive):
 v=Machine(m,{'084044E3':np.full(4,drive)},1)
 v.banks[1,1]=np.array([0.,0.,0.,age])
 v.stage(1);v.stage(4)
 return v
import re
# The MC adapter traverses throttle 0..1 and then boost 0..1. Keep both
# values separate so full throttle at cruise does not ignite the boost shell.
LEVELS=9
def drive_inputs(level):
 throttle=min(1.,level*2)
 boost=max(0.,level*2-1)
 return throttle,boost

def parent_graph():
 from source_object_channels import component
 b=Path(sys.argv[2]).read_bytes()
 graph=component(b,Path(sys.argv[2]).stem)
 body=24+struct.unpack_from('<q',b,24)[0]
 def array(at,width):
  n,offset=struct.unpack_from('<Qq',b,at)
  return range(at+offset+24,at+offset+24+n*width,width)
 rows=list(array(body+0x148,112))
 def row(key):
  return next(k for k in rows if struct.unpack_from('<I',b,k)[0]==key)
 def check(key,bytecode,inputs):
  at=row(key)
  assert bytes(b[k] for k in array(at+8,1)).hex()==bytecode
  assert [struct.unpack_from('<I',b,rows[struct.unpack_from('<I',b,k)[0]])[0] for k in array(at+56,4)]==inputs
 check(0x05B8ED9D,'4a004a0129002a290045002a2900034c00',[0x627FBD17,0xBDFA0735])
 check(0xBDFA0735,'4a004c00',[0x67CEB936])
 check(0x15F774C9,'4a004a01034c00',[0x084044E3,0x9B959A1B])
 check(0x52E234D8,'4a002955284a010142004201164c00',[0x3B289173,0x084044E3])
 curve=np.asarray([struct.unpack_from('<4f',b,k)for k in array(row(0x05B8ED9D)+24,16)])
 return graph['sha256'],curve
graph_sha,throttle_curve=parent_graph()

def channels(m,level):
 throttle,boost=drive_inputs(level)
 engine=min(1.,abs(throttle)+boost)
 # 627FBD17 provider remains unidentified. A powered MC vehicle uses unit
 # strength. Hover fraction is unity while supported, no simulated hovering.
 throttle_fx=float(Machine._spline_lanes(throttle_curve[:4],throttle_curve[4],np.full(4,throttle))[0])
 values={'52E234D8':engine,'15F774C9':boost,'084044E3':boost,
         '1DA4D07B':.5,'E2C96876':.5,'05B8ED9D':throttle_fx}
 return {k:np.full(4,values.get(k,0.)) for k in re.findall("'key': '(.*?)'",str(m['stages']))}

def ribbon(m,distance,drive,age=0.,time=0.):
 channels_in=channels(m,drive)
 v=Machine(m,channels_in,1,{0:time})
 for i in range(10): v.banks[1,i]=np.zeros(4)
 def descriptor(index,value):
  bank,offset=m['descriptors'][index]
  assert bank==1
  v.banks[bank,offset//4][offset%4]=value
 # Time belongs to the emitter. Stage 5 receives a separate axial coordinate.
 descriptor(0,age)
 v.stage(1);v.stage(6);v.stage(2);v.stage(4)
 descriptor(35,distance)
 v.stage(5)
 return v

# MC sockets fitted to the engine geometry. Values are forward, up, outlet radius.
sockets={
 '80C4FAE9':(-.974,.390,.077), '80C58DBD':(-.974,.390,.077),
 '80C5A08D':(-1.00,.485,.109), '80C45CCF':(-1.00,.485,.109),
 '80C59A54':(-1.00,.485,.109), '80C4F85E':(-.854,.217,.052),
 '80F92171':(-1.11,.354,.095), '80C50588':(-.92,.284,.080)}
def values(t,mode,m,mat,age,power):
 if mode==0:
  v=ageSample(m,age,drive_inputs(power)[1])
  b=lambda i:v.banks[1,i]
  # Vertex programs pack UV, optional particle colour, falloff and emission.
  cb='cb0[10].xyz' in hlslText[t]
  tint=v.banks[5,1][:3] if cb else b(4)[:3]
  uv=b(0)
  if cb:edge=b(4)[2:];alpha,gain=b(5)[2:]
  elif mat['constants'][98][0]:edge=b(5)[2:];alpha,gain=b(6)[1:3]
  else:edge=[0,1];alpha=b(5)[3];gain=b(6)[0]
  return [*tint,*uv,*edge,alpha,gain,*b(3)[:3],0,0,0,0]
 v=ribbon(m,age,power)
 b=lambda i:v.banks[1,i]
 # Particle phase uses a fixed MC seed. Emitter age and axial position are independent.
 if mode==2:return [*b(2)[:3],1,1,0,0,0,0,b(3)[3],b(4)[0],0,0,0,b(3)[2],b(3)[1],v.banks[5,7][3],v.banks[5,6][0]]
 if mode==3:color,dist,edge,alpha,gain=v.banks[5,4][:3],b(7)[3],b(7)[2],1,b(8)[0]
 elif 'cb0[15].xyz' in hlslText[t]:
  color,dist,edge,alpha,gain=v.banks[5,6][:3],b(7)[0],b(7)[1],b(7)[2],b(8)[0]
 else:
  color,dist,edge,alpha,gain=v.banks[5,4][:3],b(7)[1],b(7)[2],b(7)[3],b(8)[1]
 offset=0 if mode==3 else v.banks[5,7 if 'cb0[15].xyz' in hlslText[t] else 5][3]
 # The mode 5 vertex shader projects quads across and along the velocity axis.
 # Vertex scale = (width, mix(length, width, abs(dot(view,axis))^2.5)).
 vertex=vertexText[t]
 if mode==3:
  assert 'r1.y = r0.w * -0.5 + 1.5' in vertex
  geometry=[b(7)[3],1,1.5,0]
 elif 'cb0[15].xyz' in hlslText[t]:
  assert 'r1.x = 0.649999976' in vertex and 'float2(0,0.5)' in vertex
  geometry=[b(7)[2],.65,1.5,.5]
 else:
  assert 'r1.x = 0.5;' in vertex and 'float2(0,0.400000006)' in vertex
  geometry=[b(7)[3],.5,1.5,.4]
 return [*color,*b(0),dist,edge,alpha,gain,*b(1)[2:],offset,*geometry]

def wake(m,mode,level):
 v=Machine(m,channels(m,level),1,{0:0})
 for bank in (1,2,5):
  for i in range(12):v.banks.setdefault((bank,i),np.zeros(4))
 for stage in (7,0,1,6,2,3):v.stage(stage)
 life=v.scalar(10)
 assert 0<life<=.5 and m['descriptors'][0]==[1,7]
 samples=[]
 for age in np.linspace(0.,1.,49):
  v.banks[1,1][3]=age
  v.stage(4)
  width,alpha=v.banks[1,3][1:3]
  if mode==4:tint,gain=[1,0,0],v.banks[5,2][0]
  elif mode==5:tint,gain=[1,1,1],1.
  else:tint,gain=[1,.310777009,.102113001],v.banks[5,4][0]
  row=[*tint,1.,1.,0.,0.,0.,0.,alpha,gain,life,0.,0.,width,1.,1.,0.]
  samples.append([round(float(x),7)for x in row])
 return samples

data=dict(parentGraph=graph_sha,vehicles={},layers={},textures=[],defaultVehicle='',mesh=None)
hlslText={};vertexText={}
for item in read(M/'collections/catalogue.json'):
 if item['kind']!='sparrow':continue
 (entity,component,work),=[x for x in groups[str(item['inventoryHash'])] if any(t in tags for _,_,t in x[2])]
 record=B0[component]
 raw=Path(record['source']['file']).read_bytes()
 assert hashlib.sha256(raw).hexdigest()==record['source']['sha256']
 # 808091D9 lower band for boost_hover_composite, on the mesh branch.
 (threshold,)=[struct.unpack_from('<f',raw,n-12)[0] for n in range(12,len(raw)-4,4)
               if raw[n:n+4]==bytes.fromhex('c974f715') and raw[n-8:n]==bytes.fromhex('ffff7f7f01000000')]
 (powerGate,)=[struct.unpack_from('<f',raw,n-12)[0] for n in range(12,len(raw)-4,4)
               if raw[n:n+4]==bytes.fromhex('e5a47a15') and raw[n-8:n]==bytes.fromhex('ffff7f7f00000000')]
 bindings=[]
 for i,group,t in work:
  m,mat=pr(t)
  if m['geometry_mode']==2:
   if 'o0.xyzw = float4(0,0,0,0)' in hlsl(mat):continue
   assert (m['birth_transform'],m['render_transform'])==(0,1)
  elif m['geometry_mode'] not in (1,5):continue
  bindings.append(dict(tag=t,work=i,group=group))
  if t in data['layers']:continue
  a=pi[t]
  assert m['source_sha256']==hashlib.sha256(Path(next(r['source']['file'] for r in read(G/'particle-program-index.json') if r['tag']==a['fields'][0]['tag'])).read_bytes()).hexdigest()
  tx=[e['tag']for e in mat['textures']]
  hlslText[t]=hlsl(mat);vertexText[t]=hlsl(vs[mat["material"]])
  if m['geometry_mode']==2:
   mode={0:4,1:5,2:6}[len(tx)]
   assert 'o3.' in vertexText[t] and 'v3.w' in hlslText[t]
   assert tx==[[],['80D89F54'],['80D8A475','80D8A2EB']][mode-4]
   span=0
  elif t in tags:
   part,=read(pg/mx[t]['file'])['parts']
   mesh=dict(positions=[[y,z,x]for x,y,z,_ in part['positions']],normals=[[y,z,x]for x,y,z,_ in part['normals']],uv=part['uv'],triangles=part['triangles'])
   mesh['outerRadius']=float(max(np.hypot(x,y) for x,y,z in mesh['positions']))
   if data['mesh'] is not None:assert data['mesh']==mesh
   data['mesh']=mesh
   mode=0
   assert 't2.Sample' in hlslText[t] and '0.187380001,0.270581007' in hlslText[t]
   span=struct.unpack_from('<f',raw,record['parsed']['works'][i]['node_offset']+20)[0]
  else:
   mode=2 if len(tx)==1 else (3 if 't2.Sample(s2_s' in hlslText[t] else 1)
   span=0
  if mode==0:mask,noise,dist=tx
  if mode==1:noise,dist,trail=tx
  if mode==2:trail,=tx
  if mode==3:noise,trail,dist=tx
  levels=np.linspace(0.,1.,LEVELS)
  samples=[wake(m,mode,power) if mode>=4 else
           [[round(float(v),6)for v in values(t,mode,m,mat,i/48,power)]for i in range(49)]for power in levels]
  assert np.isfinite(samples).all()
  period=span
  axial=[]
  if 0<mode<4:
   for power in levels:
    vm=ribbon(m,0.,power)
    span=float(vm.scalar(66));density=float(vm.scalar(68))
    assert span>0 and density>0 and m['birth_transform']==m['render_transform']==0
    # Mode 5: this emitter writes register 4:0 (descriptor 33) every update.
    # Source mode 5 sizes its point array from the static bound. The live span only positions points.
    assert m['descriptors'][33]==[4,0] and any(x['target']==[4,0,4]for x in m['stages'][1])
    scroll=[round(float(ribbon(m,0.,power,age=n/48).banks[1,0][2]),6) for n in range(49)]
    axial.append(dict(span=span,density=density,count=point_count(m['emission_span_bound'],density),
      bound=m['emission_span_bound'],scroll=scroll))

  data['layers'][t]=dict(mode=mode,axial=axial,program=a['fields'][0]['tag'],programSha=m['source_sha256'],material=mat['material'],
    vertexSha=hashlib.sha256(Path(vs[mat['material']]['program']).read_bytes()).hexdigest(),pixelSha=hashlib.sha256(Path(mat['program']).read_bytes()).hexdigest(),textures=tx,
    seconds=max(a[0][11] for a in samples) if mode>=4 else float(Machine(m,{},1).scalar(10)),period=period,edgePower=mat['constants'][98][0] if mode==0 else 0,
    rim=mat['constants'][108][:3] if mode==0 else [],samples=samples)
 data['vehicles'][item['id']]=dict(entity=entity,component=component,threshold=threshold,powerGate=powerGate,socket=sockets[entity],bindings=bindings)
 if item['englishName']=='Wayfarer Zero':data['defaultVehicle']=item['id']
assert data['defaultVehicle']
data['textures']=[mask,noise,dist,trail]
# The second material pass uses only three further textures for this catalogue.
import shutil
images=read(G/'known-textures.json')
for t in sorted({t for l in data['layers'].values() if l['mode']>=4 for t in l['textures']}):
 origin=Path(images[t]['levels'][0]['file'])
 assert images[t]['current_package_verified'] and origin.name.startswith(t+'_') and images[t]['levels'][0]['mip']==0
 dest=M/f'textures/mobility/native_vfx/{t.lower()}.png'
 if not dest.exists():shutil.copyfile(origin,dest)
 assert dest.read_bytes()==origin.read_bytes()
 data['textures'].append(t)
assert data['textures'][4:]==['80D89F54','80D8A2EB','80D8A475']
for layer in data['layers'].values():
 if layer['mode']<4:assert layer['textures']==[[mask,noise,dist],[noise,dist,trail],[trail],[noise,trail,dist]][layer['mode']]
for tag in data['textures']:assert (M/f'textures/mobility/native_vfx/{tag.lower()}.png').exists()
out=M/'mobility/sparrow_exhaust.json'
out.write_text(json.dumps(data,allow_nan=False,separators=(',',':'))+'\n','utf8')
print(len(data['vehicles']),len(data['layers']),out.stat().st_size)

