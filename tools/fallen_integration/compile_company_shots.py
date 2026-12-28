"""Pack principal 245298 emitters into one company sprite. Usage: python -B tools/fallen_integration/compile_company_shots.py CAPTURE BRIG_CAPTURE
Inputs refs.txt, util.py, current/raw, mats and more (extract_materials.ps1).
Radii, ribbon widths, exposure and alpha envelopes map the native layers to MC additive LDR.
"""
import sys,hashlib
from PIL import Image
from pathlib import Path
sys.path.insert(0,sys.argv[2])
from util import *
extraRoot=y
y=Path(sys.argv[1])
extra='80E1602E 80E16031 80E15B13 80E15B16 80CF3F40'.split()
def schema(k,s):return [c for c in comp(k) if c in files and kind(c)=='8080'+s]
pairs={}
for k in roots+extra:
 gun=next(c for c in comp(k) if link(c,'80809AD8').get(body(c)+7936))
 p=link(gun)[body(gun)+7936]
 flash=schema(k,'2CF4')[0]
 m=[v for o,v in link(flash,'80809AD8').items() if o-body(flash) in (216,240)]
 control=schema(p,'2AA1')[0]
 table=t(control,body(control)+688)
 pairs[k]=(gun,p,m,control,table)
def impacts(x):
 return {t(x,m):link(x).get(i+8) for g in array(b(x),152,24) for m in array(b(x),g+8,32) for i in array(b(x),m+8,32) if t(x,i)=='FFFFFFFF' and t(x,i+4)=='00000000'}
def particles(k):return [v for c in schema(k,'8179') for v in link(c,'80806920').values()]
from solar_cpu_opcode_decoder import Machine,decode
def emitter(p,age=.25):
 d=decode(b(t(p,0)))
 m=Machine(d,{},123,host_scalars={0:0,1:0},transforms={0:[[0,0,0,0],[0,0,0,1]]})
 for bank in (1,2,5):
  for i in range(12):m.banks[bank,i]=np.zeros(4)
 for stage in (7,0,1,6,2,3):m.stage(stage)
 bank,i=m.program['descriptors'][0];m.banks[bank,i//4][i%4]=age
 m.stage(4)
 return m
mats={m['material']:m['stages']['Pixel'] for sub in ['mats','more'] for m in json.loads((y/sub/'materials/materials.json').read_bytes()) if 'Pixel' in m['stages']}

def material_set(folder):
 return {row['material']:row['stages'] for row in json.loads((folder/'materials/materials.json').read_bytes())}
shaders=material_set(y/'mats')|material_set(y/'more')|material_set(extraRoot/'mats')|material_set(extraRoot/'contact')|material_set(extraRoot/'rocket')
def image(texture):
 name=Path(texture['file']).name
 return Image.open(next(path/'textures'/name for path in (y,extraRoot)if (path/'textures'/name).exists())).convert('RGBA')
def dynamics(p,mode):
 # 245298 stage 4 particle curves. Only use known output lanes on each emitter.
 # The MC amplitude/width normalization is separate from the source evaluator.
 lanes={'80CEA37E':(9,10),'80CEAAF9':(9,10),'80CA4CC6':(9,10),'80E111D7':(9,10),
  '80D92404':(9,10),'80D92470':(9,10),'80CF547A':(12,13),'80D88572':(8,12),
  '80D8F122':(9,10),'80D8DFD2':(12,16),'80D92558':(12,19),'80D923FC':(12,19),
  '80CCCF38':(11,13),'810AB5F7':(11,13),'80CCCEE9':(13,15),'810AB637':(13,15),
  '80E1193A':(13,15),'80E11209':(20,23),'80E12489':(20,23),'80CEA3D9':(27,30),
  '80CEAB04':(27,30),'80E1198A':(20,19),'80CF54F5':(13,15),
  '80D8EC7F':(32,34),'80D8EA4C':(32,34),'80D8ECD9':(12,16)}
 if mode=='head':return np.ones((2,1))
 a,b0=lanes[p]
 values=np.array([[emitter(p,age).banks[1,i//4][i%4] for i in [a,b0]] for age in np.linspace(.01,.94,6)]).T
 assert np.isfinite(values).all() and np.min(values)>=0 and values.min(0).max()>0,(p,values)
 width,gain=values/values.max(axis=1)[:,None]
 vertex=shaders[t(p,24)]['Vertex']
 code=bytes(vertex['bytecode'])
 # TFX 42 00 4A 1B 47 42 01 03 02 52 67 -> VS cb0[103].x.
 # Use the shared particle LOD policy 27:71=0 and sample the HLSL fade
 # for the MC ribbon lifetime coordinate in place of a full GPU simulation.
 if mode=='trail' and bytes([66,0,74,27,71,66,1,3,2,82,103]) in code:
  c=vertex['tfx_constants']
  fade=c[0][0]-0*c[1][0]
  gain*=np.clip((1+fade-np.linspace(0,1,6))*3.33333302,0,1)
 return np.stack([.24+.94*width,gain])
out=Path('src/main/resources/assets/destiny2mod')
java=Path('src/main/java/com/atlanticpho/destiny2mod/enemy/fallen/CaptainRound.java').read_text()
atlas=np.zeros((1024,1024,4),'u1')
slot=0
report={}
effects=[]
# Indices in the sequence work list: aperture, flight head, ribbon. The
# first firing entity on each turret only supplies non-particle work.
select={'80A6D980':(3,0,1),'80A6DBED':(3,0,1),'80CF3EE7':(2,0,3),
 '80E16003':(0,1,3),'80E15AFF':(0,1,3),'80A71F4E':(1,1,0),'80CC0B64':(1,1,0),
 '80E161C5':(0,1,2),'80E15A8E':(0,1,2),'80E161C1':(3,0,3),'80E15B86':(3,0,3)}
def tint(p):
 shader=next(y.glob('*/materials/'+t(p,24)+'_Pixel.hlsl')).read_text()
 pair=re.findall(r'\.(xy|yz) = float2\(([0-9.]+),([0-9.]+)\)',shader)[-1]
 _,a,b=pair
 return np.array([1,float(a),float(b)] if pair[0]=='yz' else [float(a),float(b),1])
def layer(k,index,color,radius,mode):
 global slot
 p=particles(k)[index]
 if k in ('80D8DC41','80D8DC63','80D8D9B8'):
  seq=schema(k,'8179')[0]
  # Particle variants are indirect lists. Select the first material branch for MC.
  assert p in link(seq,'80806920').values()
  node=next(n for n in nodes(seq) if n.get('particle_references')==['FFFFFFFF'])
 else:seq,node=next((s,n)for s in schema(k,'8179')for n in nodes(s)if p in n.get('particle_references',[]))
 material=t(p,24)
 texture=shaders[material]['Pixel']['textures'][0]
 img=image(texture)
 red=np.asarray(img.resize((64,64),Image.Resampling.LANCZOS),dtype=float)[:,:,0]/255
 life=emitter(p).scalar(10)
 if mode=='head':life=1 # held by flight, including emitters with no independent lifetime
 if mode=='trail':
  # Compress the native slice into one longitudinal sample, avoiding tile seams.
  red=red.mean(axis=1)[:,None]*np.linspace(1,.03,64)
 assert red.max()>0 and life>0,(p,life)
 mask=(red/red.max())**1.7
 # A noise input can be tiled by the source shader. Fade the boundary of
 # the finite MC quad so the tile itself never appears as a square flash.
 fade=np.clip((1-np.abs(np.linspace(-1,1,64)))*2.5,0,1)
 mask*=fade[:,None]
 if mode!='trail':mask*=fade[None,:]
 if mode=='flash' and p in ('80D92558','80D923FC'):
  # Both launchers feed a tiled noise map. Shape the glow with the
  # matching flight particle's falloff, before the LDR transfer curve.
  flight=t('80E11966',24)
  falloff=mats[flight]['textures'][0]
  src=Image.open(y/'textures'/Path(falloff['file']).name).convert('RGBA')
  glow=np.asarray(src.resize((64,64),Image.Resampling.LANCZOS),dtype=float)[:,:,0]/255
  mask*=glow**1.7
 count=1 if mode in ('head','trail') else 6
 sizes=[]
 start=slot
 widths,gains=dynamics(p,mode)
 if mode=='trail':mask*=np.interp(np.linspace(0,1,64),np.linspace(0,1,6),gains)
 for i0,age in enumerate(np.linspace(0,.94,count)):
  strength=1 if mode=='trail' else (.03+gains[i0]*.97)
  l=mask[:,:,None]*color*strength*(.32 if mode=='impact' else .85)
  rgb=np.rint(255*(l/(1+l))**(1/2.2)).astype('u1')
  i,j=divmod(slot,16)
  atlas[i*64:i*64+64,j*64:j*64+64]=np.dstack([rgb,rgb.max(axis=2)])
  sizes.append(round(radius*widths[i0],5))
  slot+=1
 return dict(first=256+start,radii=sizes,life=round(life*20,5),delay=round(node['start']*20,5),
  widths=np.round(widths,5).tolist() if mode=="trail" else None,sequence=seq,source=p,material=material,texture=texture['tag'])
for host,weapons in zip(roots[2:3]+roots[4:7],(extra[-1:],extra[:2],extra[2:4],extra[2:4])):
 for weapon in weapons:
  assert any(weapon in link(z,'80809AD8').values() for z in schema(host,'31EA'))
for k,(g,p,m,c,x) in pairs.items():
 assert link(g)[body(g)+7960]==p
 speed,gravity,life,dist=[f(c,body(c)+i)[0] for i in (240,384,112,124)]
 report[k]=dict(barrel=g,projectile=p,muzzle=m,controller=c,table=x,speed=speed,gravity=gravity,seconds=life,distance=dist,impacts=impacts(x))
 if any(e['projectile']==p for e in effects):continue
 row=re.search(r'\("'+k+'","'+p+r'",([0-9.]+),([0-9.]+),([0-9.]+),([0-9.]+)[,)]',java)
 assert row and tuple(map(float,row.groups()))==(speed,gravity,life,dist),k
 mi,hi,ti=select[p];flash=m[-1]
 color=tint(particles(flash)[mi] if p in ('80A6D980','80A6DBED') else particles(p)[hi])
 assert max(color)==1
 size=.31 if k in roots[-2:] else .95 if k in roots[:5] else .68
 hit=impacts(x)['46DF4B41']
 effects.append(dict(weapon=k,projectile=p,muzzle=[layer(flash,mi,color,size,'flash')],
  head=layer(p,hi,color,size*.68,'head'),trail=layer(p,ti,color,size*.105,'trail'),
  impact=[layer(hit,2 if hit in ['80D93D18','80D9396C'] else 1,color,size*1.18,'impact')]))
 # A sparse table uses its own generic material row. Never apply Shank overlays to other families.
 surfaces='46DF4B41 5BE7C38C 23A85690 7F72E8D4 865F9DDA 3441F9C8 A244EF96 54FC684B'.split()
 mapping=impacts(x)
 routes=[mapping.get(i) or mapping['54FC684B'] for i in surfaces]
 effects[-1]['responses']=routes
 if x in ('80E15FD1','80A71F34','80CC0B4A'):
  assert routes=='80D93D18 80D93DD4 80D93CCB 80D93CDF 80D93DA6 80D93D55 80D93C91 80D93C31'.split()
 else:
  terrain={}
  for response in sorted(set(routes)-{hit}):
   if response=='80D8DD7D':
    assert '80D89E19' in link('80D8EC34').values() and '80D89E17' in link('80D8E253').values() and t('80D89E17',4)=='80D89E16'
    texture=shaders['80D89E16']['Pixel']['textures'][0]
    mask=np.asarray(image(texture).resize((64,64)),float)[:,:,0]/255.
    yy,xx=np.mgrid[-1:1:64j,-1:1:64j]
    mask*=np.clip((1-np.hypot(xx,yy))*2,0,1)
    rgb=np.rint(180*mask[:,:,None]*color**.45).astype('u1')
    i,j=divmod(slot,16)
    atlas[i*64:i*64+64,j*64:j*64+64]=np.dstack([rgb,rgb.max(2)])
    terrain[response]=dict(first=slot+256,radii=[size*.68],life=4,delay=0,source='80D89E17',material='80D89E16',texture=texture['tag'])
    slot+=1
   else:
    terrain[response]=layer(response,int(response=='80D8DC63'),color,size*1.2,'impact')
  effects[-1]['contacts']=[terrain.get(key)for key in routes]
# 80E12356 rocket_fire -> fx -> 80E15F3A -> 80E110B2.
# Sample the short launch plume (80E11084 PS t0/t1), no scene depth or distortion.
rocket='80E11087'
assert t(rocket,24)=='80E11084' and rocket in link('80E110B2','80806920').values()
stage=shaders['80E11084']['Pixel']
hlsl=(extraRoot/'rocket/materials/80E11084_Pixel.hlsl').read_text()
tint3=np.array(list(map(float,re.search(r'r1.xyz = float3\(([^)]+)\) \* r1.xyz',hlsl)[1].split(','))))
def sampleR(row):return np.asarray(image(row).resize((64,64),Image.Resampling.LANCZOS),float)[:,:,0]/255
baseMask,noise=map(sampleR,stage['textures'])
yy,xx=np.mgrid[-1:1:64j,-1:1:64j]
width=[]
for age in np.linspace(.01,.805,6):
 cpu=emitter(rocket,age)
 radius,opacity,energy=cpu.banks[1,4][2],cpu.banks[1,4][3],cpu.banks[1,5][0]
 width.append(round(float(radius)*1.5,5))
 mask=np.clip(noise.T[:,::-1]*opacity-.05,0,1)*baseMask*np.clip((1-np.hypot(xx,yy))*3,0,1)
 light=mask[:,:,None]*tint3*energy*.01
 rgb=np.rint(255*(light/(1+light))**(1/2.2)).astype('u1')
 i,j=divmod(slot,16)
 atlas[i*64:i*64+64,j*64:j*64+64]=np.dstack([rgb,rgb.max(2)])
 slot+=1
next(s for s in effects if s['projectile']=='80E15A8E')['rack']=dict(first=256+slot-6,radii=width,
 life=round(cpu.scalar(10)*20,5),delay=0,sequence='80E110B2',source=rocket,material='80E11084')
assert len(effects)==11 and slot<=224
for p in (y/'current/raw').glob('*.bin'):
 meta=json.loads(p.with_suffix('.json').read_bytes())
 assert meta['source_version'].startswith('245298.') and hashlib.sha256(p.read_bytes()).hexdigest()==meta['sha256'].lower()
# The input capture can be archived. Do not rewrite its evidence on recook.
assert json.loads((y/'weapons.json').read_bytes())==report
(out/'fallen/company_shots.json').write_text(json.dumps(effects,allow_nan=False,separators=(',',':')))
Image.fromarray(atlas).save(out/'textures/fallen/company_shots.png')
print(len(report),len(effects),slot)
