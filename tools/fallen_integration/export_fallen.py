"""Export the legacy pose/locator inputs only. Geometry and materials belong to compile_captain.py."""
from pathlib import Path
import gzip, hashlib, json, sys, warnings
import numpy as np
from scipy.spatial.transform import Rotation as R

HERE=Path(__file__).resolve().parent
REPO=HERE.parents[1]
SOURCE=Path('E:/A1/fallen/blockbench_native_animation')
ASSETS=REPO/'src/main/resources/assets/destiny2mod'
DATA=REPO/'src/main/resources/data/destiny2mod/fallen'
sys.path.insert(0,str(SOURCE/'recipe'))
from native_trajectory import read_trajectory
from assemble_native_review import eulers
C=np.array([[0,-1,0],[0,0,1],[-1,0,0]])
def read(p):return json.loads(p.read_text(encoding='utf8'))
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def write(p,obj):
 p.parent.mkdir(parents=True,exist_ok=True)
 p.write_text(json.dumps(obj,ensure_ascii=False,separators=(',',':'),allow_nan=False),encoding='utf8')
def main():
 records=[];banks={};variants={};evidence=[]
 compiled=read(DATA/'variants.json')
 for manifest in sorted((SOURCE/'models').glob('*/*_80*.json')):
  row=read(manifest);path=Path(row['file']);assert sha(path)==row['sha256'],'Artist edit requires review'
  model=read(path);unit=row['unit'];key=(unit+'_'+row['tag']).lower();records.append(row)
  binding=read(path.parent/'rig_binding.json');bind=binding['bones'];ids={b['uuid']:i for i,b in enumerate(bind)}
  names=['native_'+b['source'].lower() for b in bind];pivots=np.array([b['pivot_bb'] for b in bind]);parents=[b['parent'] for b in bind]
  textures=compiled[key]['textures']
  for path_name in textures:
   assert (ASSETS/path_name).is_file(), 'Run compile_captain.py --infantry first'
  elements={e['uuid']:e for e in model['elements']};seen=set();element_owner={};muzzle=None;grip_id=row['equipment'][0]['parent_native_grip_uuid']
  markers=row['equipment'][0]['muzzle_markers']
  if markers:muzzle=np.array(markers[0]['origin'])
  else:
   # Geometry-derived firing socket at the canonical weapon's forward end.
   # It is explicit approximation until original muzzle locators are recovered.
   w=read(Path(row['equipment'][0]['source']));G=np.array(row['equipment'][0]['source_grip_matrix'])
   corners=[]
   for e in w['elements']:
    p=np.array(e['origin']);r=R.from_euler('xyz',e.get('rotation',[0,0,0]),degrees=True)
    v=np.array([[e[['from','to'][x]][0],e[['from','to'][y]][1],e[['from','to'][z]][2]] for x in range(2) for y in range(2) for z in range(2)])
    corners.extend((r.apply(v-p)+p)@C/16)
   v=np.array(corners);end=v[v[:,0]>v[:,0].max()-.04];tip=np.median(end,axis=0)
   muzzle=C@(G[:3,:3]@tip+G[:3,3])*16
  def visit(nodes,owner=None):
   for node in nodes:
    if isinstance(node,dict):
     assert np.max(np.abs(node.get('rotation',[0,0,0])))<1e-6,'Rotated helper cannot be flattened'
     visit(node.get('children',[]),ids.get(node['uuid'],owner));continue
    assert owner is not None and node not in seen;seen.add(node);element_owner[node]=owner;e=elements[node]
    assert e.get('type','cube')=='cube' and not e.get('inflate',0)
  visit(model['outliner']);assert seen==set(elements)
  bank=banks.setdefault(unit,dict(names=names,clips={}))
  clip_keys=[];meta={a['name']:a for a in row['animations']};socket_clips={}
  for a in model['animations']:
   name=a['name'];n=max(1,round(a['length']*30)+1);frames=np.zeros((n,77,6));times=np.arange(n)/30
   for uuid,animator in a['animators'].items():
    assert uuid in ids and not animator.get('quaternion_interpolation',False)
    for channel,start in [('position',0),('rotation',3)]:
     keys=sorted([k for k in animator['keyframes'] if k['channel']==channel],key=lambda x:x['time'])
     if not keys:continue
     assert all(k['interpolation']=='linear' for k in keys)
     t=[k['time'] for k in keys];v=np.array([[float(k['data_points'][0][ax]) for ax in 'xyz'] for k in keys])
     for j in range(3):frames[:,ids[uuid],start+j]=np.interp(times,t,v[:,j])
   trajectory=np.zeros((n,4));m=meta[name]
   if name.startswith('native.') and m.get('native_trajectory',{}).get('present'):
    tr,rr,_=read_trajectory(m['source'],n,m['source_scale_relative_to_rig']);factor=binding['source_to_body_scale']
    # Entity movement consumes only heading and displacement relative to frame 0.
    # Initial offsets, pitch and roll remain in the original animated root.
    heading=np.unwrap(np.arctan2(rr[:,1,0],rr[:,0,0]));heading-=heading[0];tr=tr-tr[0]
    planar=R.from_euler('z',heading[:,None]).as_matrix()
    trajR=C@planar@C.T;inv=trajR.transpose(0,2,1);translation=tr@C.T*16*factor
    rootpos=frames[:,0,:3]+pivots[0]
    frames[:,0,:3]=np.einsum('fij,fj->fi',inv,rootpos-translation)-pivots[0]
    with warnings.catch_warnings():
     warnings.simplefilter('ignore');frames[:,0,3:]=eulers(inv@R.from_euler('xyz',frames[:,0,3:],degrees=True).as_matrix())
    # C maps source to BB and the renderer turns 180 Y.
    trajectory[:,:3]=np.stack([tr[:,1],tr[:,2],tr[:,0]],axis=1)*factor
    trajectory[:,3]=-heading*180/np.pi
   # Baked deformed muzzle from original grip, no authored arm aiming.
   worldp=np.zeros((n,77,3));worldr=np.zeros((n,77,3,3));localr=R.from_euler('xyz',frames[:,:,3:].reshape(-1,3),degrees=True).as_matrix().reshape(n,77,3,3)
   for i,pa in enumerate(parents):
    if pa<0:worldp[:,i]=pivots[i]+frames[:,i,:3];worldr[:,i]=localr[:,i]
    else:
     worldp[:,i]=worldp[:,pa]+np.einsum('fij,fj->fi',worldr[:,pa],pivots[i]-pivots[pa]+frames[:,i,:3]);worldr[:,i]=worldr[:,pa]@localr[:,i]
   grip=ids[grip_id];socket=worldp[:,grip]+np.einsum('fij,j->fi',worldr[:,grip],muzzle-pivots[grip])
   socket_clips[name]=np.round(socket*np.array([-1,1,-1])/16,7).tolist()
   converted=frames.copy();converted[:,:,3:]*=np.pi/180
   item=dict(length=a['length'],loop=bool(m.get('original_loop',False)),frames=np.round(converted,7).tolist(),trajectory=np.round(trajectory,7).tolist())
   if name in bank['clips']:assert bank['clips'][name]==item
   else:bank['clips'][name]=item
   clip_keys.append(name)
  roles=row.get('runtime_roles',{})
  for options in roles.values():
   assert all(o['clip'] in clip_keys and o['clip'].startswith('native.') and o['weight']>0 for o in options)
  attack=roles.get('melee',[{}])[0].get('clip')
  hold=next((n for n in clip_keys if n.startswith('source_pose.melee.') and n.endswith('.start')), 'reference.native_control_rest')
  idle=roles.get('idle',[{}])[0].get('clip',hold)
  walk=roles.get('walk',[{}])[0].get('clip',idle)
  # Exact neutral-pose upper bound, including horns and attached weapons, for
  # the existing Skiff belly mount. A standing collision AABB is not sufficient.
  neutral=np.array(bank['clips'][idle]['frames'][0]);nq=R.from_euler('xyz',neutral[:,3:]).as_matrix();npiv=np.zeros((77,3))
  for i,pa in enumerate(parents):
   if pa<0:npiv[i]=pivots[i]+neutral[i,:3]
   else:npiv[i]=npiv[pa]+nq[pa]@(pivots[i]-pivots[pa]+neutral[i,:3]);nq[i]=nq[pa]@nq[i]
  top=0.
  for uuid,e in elements.items():
   i=element_owner[uuid];origin=np.array(e['origin']);rot=R.from_euler('xyz',e.get('rotation',[0,0,0]),degrees=True)
   corners=np.array([[e[['from','to'][x]][0],e[['from','to'][y]][1],e[['from','to'][z]][2]]for x in range(2)for y in range(2)for z in range(2)])
   posed=(rot.apply(corners-origin)+origin-pivots[i])@nq[i].T+npiv[i];top=max(top,float(posed[:,1].max()/16))
  variants[key]=dict(unit=unit,tag=row['tag'],family=row['family'],textures=textures,attack=attack or '',idle=idle,walk=walk,roles=roles,sockets=socket_clips,carried_height=top)
  evidence.append(dict(variant=key,source=str(path),sha256=sha(path),cubes=len(elements),bones=len(bind),original_animations=len(clip_keys),attack=attack,locomotion_verified=walk!=idle,muzzle_source='authored_source_locator' if markers else 'canonical_geometry_tip',complete_native_conversion=False))
 for unit,bank in banks.items():
  DATA.mkdir(parents=True,exist_ok=True)
  with gzip.GzipFile(filename=str(DATA/f'{unit}.json.gz'),mode='wb',mtime=0) as f:f.write(json.dumps(bank,separators=(',',':')).encode())
 write(DATA/'variants.json',variants)
 write(ASSETS/'animations/fallen_static.animation.json',dict(format_version='1.8.0',animations={}))
 write(HERE/'asset_manifest.json',evidence);write(SOURCE/'variant_manifest.json',records)
 print('EXPORTED',len(variants),'variants;',sum(len(b['clips']) for b in banks.values()),'distinct species clips')

if __name__=='__main__':main()
