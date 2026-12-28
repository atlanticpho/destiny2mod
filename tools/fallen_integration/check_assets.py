"""Independent saved-BB vs runtime root-motion/socket and material audit."""
from pathlib import Path
import gzip,hashlib,json
import numpy as np
from scipy.spatial.transform import Rotation as R
from PIL import Image
HERE=Path(__file__).resolve().parent;ROOT=HERE.parents[1];RES=ROOT/'src/main/resources';DATA=RES/'data/destiny2mod/fallen';ASSETS=RES/'assets/destiny2mod'
read=lambda p:json.loads(p.read_text(encoding='utf8'))
variants=read(DATA/'variants.json');manifest=read(HERE/'asset_manifest.json');H=np.diag([-1,1,-1]);maxp=maxr=0.;count=0
# The shipped FK repair superseded the original BB finger keys. Use the
# released bytes only for that known edition, with every other bone still
# checked against the BB project. Unknown banks retain the full BB audit.
released=read(HERE/'native_combat_release.json')['resources']
repaired={p.name for p in DATA.glob('*.json.gz')
          if hashlib.sha256(p.read_bytes()).hexdigest()==released.get('data/destiny2mod/fallen/'+p.name)}
finger_count=0
for row in manifest:
 key=row['variant'];v=variants[key];bb=read(Path(row['source']));bind=read(Path(row['source']).parent/'rig_binding.json')['bones'];ids={b['uuid']:i for i,b in enumerate(bind)};parents=[b['parent'] for b in bind];pivots=np.array([b['pivot_bb'] for b in bind]);bank=json.loads(gzip.decompress((DATA/(v['unit']+'.json.gz')).read_bytes()))
 assert len(bind)==77
 assert not (ASSETS/f'geo/fallen/{key}.geo.json').exists()
 parts=[Path(path).stem for path in v['textures']]
 assert parts[0]=='body' and v['tag'].lower() in parts[1:] and len(parts) in (2,3)
 assert len(set(parts))==len(parts)
 palette=None
 for part in parts:
  raw=gzip.decompress((ASSETS/'enemy'/v['unit']/(part+'.mesh.gz')).read_bytes())
  assert raw[:4]==b'CAP1'
  slots,vertices=np.frombuffer(raw,dtype='>i4',offset=4,count=2)
  assert 0<slots<=76 and vertices%4==0 and len(raw)==12+slots*8+vertices*52
  if palette is None:palette=raw[12:12+slots*8]
  assert raw[12:12+slots*8]==palette
 for t in v['textures']:
  p=ASSETS/t;im=Image.open(p);im.verify();assert max(Image.open(p).size)<=4096
 for anim in bb['animations']:
  if not anim['name'].startswith('native.'):continue
  runtime=bank['clips'][anim['name']];native=np.array(runtime['frames']);trajectory=np.array(runtime['trajectory']);n=len(native)
  assert np.max(abs(trajectory[0]))<.0001,(key,anim['name'],'nonidentity initial trajectory')
  frames=sorted(set([0,n//3,2*n//3,n-1]));times=np.array(frames)/30
  saved=np.zeros((len(frames),77,6))
  for uuid,a in anim['animators'].items():
   for channel,k in [('position',0),('rotation',3)]:
    keys=sorted([x for x in a['keyframes'] if x['channel']==channel],key=lambda x:x['time'])
    if not keys:continue
    for j,axis in enumerate('xyz'):saved[:,ids[uuid],k+j]=np.interp(times,[x['time'] for x in keys],[float(x['data_points'][0][axis]) for x in keys])
  saved[:,:,3:]*=np.pi/180
  def world(channels):
   p=np.zeros_like(channels[:,:,:3]);q=R.from_euler('xyz',channels[:,:,3:].reshape(-1,3)).as_matrix().reshape(len(frames),77,3,3)
   for i,pa in enumerate(parents):
    if pa<0:p[:,i]=pivots[i]+channels[:,i,:3]
    else:p[:,i]=p[:,pa]+np.einsum('fij,fj->fi',q[:,pa],pivots[i]-pivots[pa]+channels[:,i,:3]);q[:,i]=q[:,pa]@q[:,i]
   return p,q
  sp,sr=world(saved);rp,rr=world(native[frames]);tr=trajectory[frames]
  turn=R.from_euler('y',-tr[:,3:4],degrees=True).as_matrix()
  actualp=np.einsum('fij,fbj->fbi',turn@H,rp/16)+tr[:,None,:3]
  expectedp=sp@H/16;actualr=(turn@H)[:,None]@rr;expectedr=H@sr
  if v['unit']+'.json.gz' in repaired:
   original=np.array([bone['native_index']<41 for bone in bind])
   assert original.sum()==41
   finger_count+=len(frames)*36
   expectedp,actualp,expectedr,actualr=[x[:,original] for x in (expectedp,actualp,expectedr,actualr)]
  maxp=max(maxp,float(abs(actualp-expectedp).max()));maxr=max(maxr,float(abs(actualr-expectedr).max()));count+=len(frames)*len(actualp[0])
assert maxp<.00002 and maxr<.00002,(maxp,maxr)
report=dict(status='PASS',variants=len(variants),source_to_runtime_bone_samples=count,released_finger_samples=finger_count,max_world_position_error_blocks=maxp,max_world_rotation_matrix_error=maxr,checks=['CAP1 body and mount palettes and corner lengths','body and root from BB, repaired finger banks by exact released SHA-256','PNG decoding','texture dimensions','in-place pose plus server root trajectory reconstructs saved BB world poses'])
(HERE/'asset_validation.json').write_text(json.dumps(report,indent=2));print(report)
