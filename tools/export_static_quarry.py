"""Generate the compact static quarry blueprint from the approved local MC block design.
Run with Python + numpy. Requires the V05 static export, V06 transit system and V07 masks.
The original sample terrain is not embedded in the mod.
"""
from pathlib import Path
from collections import defaultdict
import numpy as np, os, gzip, math, struct, json, csv, contextlib, io
repo=Path(__file__).resolve().parents[1]
world=Path(os.environ.get('DESTINY2_WORKSPACE',repo.parent/'destiny2mod-workspace'))/'art/world'
root=world/'cabal-rotary-quarry-07'
env={'__file__':str(root/'layout.py')}
src=(root/'layout.py').read_text('utf8').split("(D/'metrics.json').write_text")[0]
with contextlib.redirect_stdout(io.StringIO()):exec(compile(src,env['__file__'],'exec'),env)
X,Z,R,B,bench,deck,core,aisles,track,ramp,cat,corr,last,c1,c2,apron,lip,top,chamber,bank,U,W,q=[env[k] for k in 'X Z R B bench deck core aisles track ramp cat corr last c1 c2 apron lip top chamber bank U W q'.split()]
dst=repo/'src/main/resources/data/destiny2mod/quarry'
dst.mkdir(exist_ok=True,parents=True)
columns={}; cells=defaultdict(dict)
def section(mask,kind,h,end=200):
 for i,j in zip(*np.where(mask)):
  val=int(h if np.isscalar(h) else h[i,j])
  columns[int(X[i,j]),int(Z[i,j])]=(kind,val,end if np.isscalar(end) else int(end[i,j]))
# Datum relative earthwork. A rim is only excavated if it rises above a cut line.
section(env['rim'],2,env['blend']-B)
section(core,1,bench-B)
section(bank&~core,3,16)
section(chamber,3,15,27)
section(apron,4,18)
section(c1,4,20,40)
section(c2&~c1,4,20,32)
section(corr&~core,5,last-B,np.where(env['exitmask'],200,last-B+6))
section((U>=78)&(U<129)&(abs(abs(W-.14)-15)<12)&(R>85),9,54)
for k in 'AB':
 section(aisles[k],7,np.rint(U-128).astype(int))
 section(deck[k]<999,6,deck[k]-B)
section(ramp,8,track-B)
patch=json.loads((root/'conditions/test_widening.json').read_text())
for x,z,old,y in patch['columns_x_z_old_new']:
 assert not core[env['ix'](x,z)]
 columns[x,z]=(5 if x<-95 else 8,y-B,y-B+6 if x<-95 else 200)
arms={'20':[],'21':[]}
for m,g,x,y,z,b in env['static']:
 x,y,z=map(int,(x,y,z))
 if m in ('02','20','21') or (m=='03' and g[0]=='A') or (m=='04' and g[0] in 'AB') or (m=='01' and g[0]=='F'):
  cells[x,z][y]=b
  if m in arms:arms[m].append((x,z))
for k,L in arms.items():
 spans=np.ptp(np.array(L),axis=0)
 assert spans.argmax()==(1 if k=='20' else 0)
 print(k,spans)
def put(x,y,z,b):
 cells[x,z][y]='minecraft:'+b
# Recessed threshold and 20-block receiving floor; leave the mouth clear.
for (x,z),(kind,h,stop) in list(columns.items()):
 if kind in (4,5):
  d=z-4;depth=round(-98.06+.161*(z-3.82))-x
  if kind==4 and h==20:
   base='polished_andesite'
   r=math.hypot(x+107,z-6)
   if abs(r-5)<.51 or abs(r-4)<.44:base='yellow_terracotta' if abs(r-5)<.51 else 'polished_blackstone'
   if abs(d) in (8,9) and depth<=12:base='gray_concrete'
   if -109<=x<=-100 and z==6 and r>5:base='smooth_stone'
   put(x,19,z,base)
   if depth in (1,2,3) and abs(d)>=9:
    for y in range(20,40):put(x,y,z,'ochre_froglight' if depth==2 and y in (22,23,36) else 'gray_concrete')
   if depth in (1,2,3):
    for y in range(38,40):put(x,y,z,'red_terracotta' if depth==1 and y==38 else 'gray_concrete')
   if x in (-104,-115) and abs(d)>=9 and z<14 and d<=10:
    for y in range(20,38):put(x,y,z,'smooth_stone' if y in (22,34) else 'gray_concrete')
   if (x%7==0 and z%7==0) or (x==-109 and z in (3,9)):put(x,stop-1,z,'ochre_froglight')
  if kind==5:
   put(x,h-1,z,'smooth_stone' if x%8==0 else 'polished_andesite')
   if stop<200:
    put(x,stop-1,z,'ochre_froglight' if x%6==0 and z in (40,33,28) else 'gray_concrete')
    if x%8==0 and z in (37,43) and x>=-104:put(x,h,z,'red_terracotta')
 if kind==8:
  put(x,h-1,z,'smooth_stone' if (x+z)%12==0 else 'polished_andesite')
# Low bulkheads, sample pallets, floor guidance and an unobstructed chest.
for a,b,w,l,H in [(-126,11,7,4,3),(-128,16,6,5,2),(-121,22,4,2,1)]:
 for x in range(a,a+w):
  for z in range(b,b+l):
   if not (x,z) in columns or columns[x,z][0]!=4:continue
   for j in range(H):
    put(x,20+j,z,'gray_concrete' if j==0 else 'red_terracotta' if j in (1,H-1) else 'light_gray_concrete')
for x,z in [(-118,12),(-120,17),(-121,24),(-113,25),(-111,8),(-104,0),(-91,40),(-77,40)]:
 h=columns[x,z][1];put(x,h-1,z,'ochre_froglight')
put(-122,20,18,'chest[facing=east]')
for x,z in [(-123,12),(-126,19),(-120,23)]:put(x,max(cells[x,z])+1,z,'barrel[facing=up]')
# No placeholder in the apertures; actual doors are initialized at worldgen.
for module,_,x,y,z,ang in json.loads((env['P6']/'placements.json').read_text())['doors']:
 for j in range(-4,5):
  for t in range(4):cells[x+(j if not ang else 0),z+(j if ang else 0)].pop(y+t,None)
# The walking surface and machine skins are constructed material, not ore-replaceable stone.
for col in cells.values():
 for y,v in col.items():
  if v=='minecraft:andesite': col[y]='minecraft:polished_andesite'
states=sorted({v for col in cells.values() for v in col.values()})
def write(f,fmt,*vals):f.write(struct.pack('>'+fmt,*vals))
def string(f,s):
 b=s.encode('utf8');write(f,'H',len(b));f.write(b)
keys=sorted(columns.keys()|cells.keys())
with gzip.GzipFile(str(dst/'static_v7.bin.gz'),'wb',mtime=0) as f:
 write(f,'ii',0x51525937,len(states))
 for s in states:string(f,s)
 write(f,'i',len(keys))
 for x,z in keys:
  kind,h,e=columns.get((x,z),(0,0,0))
  col=cells[x,z]
  write(f,'hhBhhh',x,z,kind,h,e,len(col))
  for y,block in sorted(col.items()):write(f,'hB',y,states.index(block))
 print('palette',len(states),'columns',len(keys),'cells',sum(map(len,cells.values())))
# Bake the approved rotated Cubes into faces, centred relative to the controlling block.
src=json.loads((env['P6']/'transit.cubes.json').read_text('utf8'))
def rot(ang):
 x,y,z=np.radians(ang);c,s=np.cos([x,y,z]),np.sin([x,y,z])
 return np.array([[c[2],-s[2],0],[s[2],c[2],0],[0,0,1]])@np.array([[c[1],0,s[1]],[0,1,0],[-s[1],0,c[1]]])@np.array([[1,0,0],[0,c[0],-s[0]],[0,s[0],c[0]]])
colors={'casing':0x24252c,'iron':0x48535d,'liner':0xe1d3ad,'ignition':0xff902d,'collar':0xbc7844,'carmine':0x872c24,'oxide':0xb6452b,'tread':0x4c5158}
with gzip.GzipFile(str(dst/'launchers.bin.gz'),'wb',mtime=0) as f:
 for k in 'ABCDE':
  site=src['sites'][k];b=np.array(site['base']);block=np.rint(b).astype(int)
  draw=[];C=np.array([0,0,3])
  def transform(p,tube):
   if tube:p=rot([0,site['pitch'],0])@((p-C)*site['scale'])+site['pivotTo']
   a=rot([0,0,site['yaw']])@p
   return (a[0]+b[0]-block[0]+.5,a[2],-a[1]+b[2]-block[2]+.5)
  for p in src['parts']:
   tag=p['part']
   if tag not in site['parts']:continue
   points=np.array([[-1,-1,-1],[1,-1,-1],[1,1,-1],[-1,1,-1],[-1,-1,1],[1,-1,1],[1,1,1],[-1,1,1]])*np.array(p['size'])*.5
   vs=[transform(rot(p['anglesXYZ'])@u+p['center'],tag in 'ABD') for u in points]
   tint=colors.get(p['finish'].split('/')[-1],0x544641);hot=tag in 'DGJ'
   if hot:tint=0xff8c27 if k in 'ABC' else 0x5c4432
   for face in [(0,3,2,1),(4,5,6,7),(0,1,5,4),(1,2,6,5),(2,3,7,6),(3,0,4,7)]:draw.append((tint,hot and k in 'ABC',[vs[l] for l in face]))
  if k in 'ABC':
   for j in range(48):
    pts=[transform(np.array([-.84,r*math.cos(aa),3+r*math.sin(aa)]),True) for r,aa in [(1.42,j*math.pi/24),(1.72,j*math.pi/24),(1.72,(j+1)*math.pi/24),(1.42,(j+1)*math.pi/24)]]
    draw.append((0xffb13c,True,pts))
  write(f,'hhhH',*block,len(draw))
  for tint,hot,pts in draw:write(f,'iB12f',tint,hot,*np.ravel(pts))
  path=env['routes'].get(k,[])
  if k=='C':
   t=np.linspace(0,1,257)
   path=np.column_stack((-29.7511-77.2489*t,39.6526+77.2489*np.tan(np.pi/12)*t-(18.6526+77.2489*np.tan(np.pi/12))*t*t,6*t*t*(3-2*t)))
  write(f,'H',len(path))
  for p in path:write(f,'fff',*p)
 print('transit',list(src['sites']))
