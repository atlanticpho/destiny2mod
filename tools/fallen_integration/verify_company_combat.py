"""Read a finished Fallen company verification, validate source & report live observations."""
from pathlib import Path
import sys,json,hashlib,re
from PIL import Image
import numpy as np
base,proof=map(Path,sys.argv[1:3])
assets=Path('src/main/resources/assets/destiny2mod')
def read(p):return json.loads(p.read_bytes())
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
hashes={}
for file in ('textures/fallen/company_shots.png','fallen/company_shots.json','atlases/captain_shots.json','textures/fallen/wards.png','../minecraft/shaders/core/d2_fallen_ward.vsh','../minecraft/shaders/core/d2_fallen_ward.fsh','../minecraft/shaders/core/d2_fallen_ward.json'):
 hashes[file]=sha(assets/file)
 assert hashes[file]==sha(Path('build/resources/main/assets/destiny2mod')/file)
original=read(base/'weapons.json')
shots=read(assets/'fallen/company_shots.json')
assert len(original)==14 and len(set(s['projectile']for s in shots))==11
image=np.asarray(Image.open(assets/'textures/fallen/company_shots.png'))
occupied=set()
for s in shots:
 assert original[s['weapon']]['projectile']==s['projectile']
 assert len(s['responses'])==8
 contacts=s.get('contacts',[None]*8)
 assert len(contacts)==8 and len(s['trail']['widths'])==6
 unique={v['first']:v for v in contacts if v}
 if 'rack' in s:unique[s['rack']['first']]=s['rack']
 for layer in [*s['muzzle'],s['head'],s['trail'],*s['impact'],*unique.values()]:
  assert 0<layer['life']<=2000 and layer['delay']>=0
  for k,r in enumerate(layer['radii']):
   idx=layer['first']-256+k
   assert 0<=idx<256 and idx not in occupied and 0<r<20
   i,j=divmod(idx,16)
   cell=image[i*64:i*64+64,j*64:j*64+64,:3]
   assert cell.max()>0 and cell[[0,-1]].max()==0
   if layer is not s['trail']:assert cell[:,[0,-1]].max()==0
   occupied.add(idx)
assert len(occupied)==201 and max(occupied)<224
assert not image[896:1024,:,:3].any()
ward=np.asarray(Image.open(assets/'textures/fallen/wards.png'))
assert ward.shape==(1024,1024,4) and ward[:512,512:,0].std()>2
assert ward[768+23,:][768:771,:3].argmax(1).tolist()==[2,2,0]
ports=Path('src/main/java/com/atlanticpho/destiny2mod/enemy/fallen/CompanySockets.java').read_text()
keys=re.findall(r'Socket ([A-Z_]+)=new Socket\(([^)]+)\)',ports)
mounts=dict(keys)
keys.extend((name,mounts[owner]) for name,owner in re.findall(r'Socket ([A-Z_]+)=([A-Z_]+);',ports))
assert len(keys)==20
catalog=read(assets/'enemy/company/catalog.json')
import gzip
errors=[]
for key,raw in keys:
 k=key.lower()
 if k.endswith(('_top','_right','_left','_rack')):k=k.rsplit('_',1)[0]
 conf=catalog[k]
 filename='enemy/company/'+conf['tracks']['attack']+'.pose.gz'
 hashes[filename]=sha(assets/filename)
 b=gzip.decompress((assets/filename).read_bytes())
 v=np.frombuffer(b,dtype='>f4',offset=8).reshape(*np.frombuffer(b,dtype='>i4',count=2),3,4)
 bone,*p=map(float,raw.replace('f','').split(','))
 assert int(bone)<v.shape[1] and np.isfinite(v[:,int(bone)]).all()
 xyz=v[0,int(bone)]@np.r_[p[:3],1.]
 errors.append(float(np.linalg.norm(xyz-p[3:6])))
 assert abs(p[6]-conf['origin'])<1e-5
assert max(errors)<1e-5
result={'hashes':hashes,'hosts':len(original),'rounds':len(shots),'cells':len(occupied),'ports':len(keys),'maxSerializationError':max(errors)}
print('atlas',len(occupied),'ports',len(keys),'rounding',max(errors))
for mode in ['vanilla','photon']:
 folder=proof/('compact-'+mode)
 text=folder.with_suffix('.log').read_text('utf8',errors='replace')
 assert 'BUILD SUCCESSFUL' in text,mode
 records=[s.split('[FallenCheck] ')[-1]for s in text.splitlines()if '[FallenCheck] 'in s]
 assert 'GL=0' in records[-1] and 'COMPLETE' in records[-1]
 assert all(any(t in line for line in records)for t in ['mixed50 OK','volatile-break-stun OK','slow-suppression OK','jolt-stun OK','hold OK','recover OK','hard-shield-ownership OK','shield-save OK','alive=50','shield-test void=0.6666667 solar=0.0'])
 shots=set(r.split()[1] for r in records if r.startswith('first '))
 assert set('EYE PRIME_EYE EXILE_EYE BRIG LARGE_BRIG BRIG_RIGHT LARGE_RIGHT BRIG_BURST LARGE_BURST BRIG_SHELL LARGE_SHELL LARGE_RACK ROTARY TRIPOD'.split())<=shots
 samples=[int(x.split('frustum=')[-1]) for x in records if 'frustum=' in x]
 assert len(samples)>=5 and min(samples)==50,(mode,samples)
 assert len([s for s in records if s.startswith('brigLight=') and s.endswith('corrected=15728640')])==3
 assert len([s for s in records if s.startswith('lift=') and 'exposed=true' in s and float(s.split('y=')[-1])>140])==3
 views={}
 for path in sorted(folder.glob('view*.png')):
  rgb=np.asarray(Image.open(path).convert('RGB'))
  views[path.name]=dict(sha=sha(path),nearlyWhitePct=round(100*np.mean(rgb.min(-1)>245),3))
 hasLinks='links-773 OK' in records
 assert len(views)==(18 if hasLinks else 15)
 if hasLinks:assert 'links-793 OK' in records and 'links-808 OK' in records
 assert 'delay OK' in records and 'recharged OK' in records
 wardSamples=[x for x in records if x.startswith('shielded tick=')]
 assert len(wardSamples)>=4 and all(x.endswith('visible=50 surfaces=50')for x in wardSamples),wardSamples
 assert any(x.startswith('shieldFrames=')for x in records)
 assert 'paired-launch OK' in records and 'release-links OK' in records and 'ward-sync OK' in records and 'ward-break OK' in records
 assert any(x.startswith('jet age=') and int(x.split('=')[1].split()[0]) in range(32) for x in records)
 startup,shutdown=text.split('[FallenCheck] COMPLETE',1)
 assert 'ERROR]' not in startup
 assert ('Using shaderpack: photon_v1.3a.zip' in startup)==(mode=='photon')
 assert 'shader '+str(mode=='photon').lower()+' OK' in records
 gc=(folder/'gc.log').read_text()
 times=re.findall(r'\[([0-9:]+)\][^\n]+FallenCheck\] view tick=',text)
 lo,hi=times[0],times[-1]
 pauses=[float(m[2])for m in re.finditer(r'T([0-9:]+)\.\d+.*? Pause [^\n]+ ([0-9.]+)ms',gc)if lo<=m[1]<=hi]
 wt=re.findall(r'\[([0-9:]+)\][^\n]+FallenCheck\] shielded tick=',text)
 window=[wt[0],wt[-1]]
 live=[float(m[2])for m in re.finditer(r'T([0-9:]+)\.\d+.*? Pause [^\n]+ ([0-9.]+)ms',gc)if window[0]<=m[1]<=window[1]]
 result[mode]=dict(shieldSampleWindow=window,shieldPausesMs=live,evacuationFailure=bool(re.search('Evacuation Failure|To-space exhausted',gc,re.I)),observed=records,screens=views,shutdownErrors=shutdown.count('ERROR]'),
                   gcWindow=[lo,hi],pausesMs=pauses,fullGC=gc.count('Pause Full'))

 print(mode,records[-2], [x.split('frustum=')[-1] for x in records if 'frustum=' in x])
(proof/'report.json').write_text(json.dumps(result,indent=2))
