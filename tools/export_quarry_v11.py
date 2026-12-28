"""Build the second-pit terrain columns and block runs from the V11 Blender source grid."""
import argparse, collections, csv, gzip, math, struct
from pathlib import Path
import numpy as np

parser = argparse.ArgumentParser()
parser.add_argument('model', type=Path, help='V11 directory with blocks.csv.gz and heights.npy')
args = parser.parse_args()
h = np.load(args.model / 'heights.npy', allow_pickle=False)
assert h.shape == (305, 305)
palette = {}
columns = collections.defaultdict(dict)
groups = collections.defaultdict(set)
a = math.radians(-19.5)
def along(x,z):
    return x*math.cos(a)+z*math.sin(a)

with gzip.open(args.model / 'blocks.csv.gz','rt',encoding='utf8') as f:
    next(f)
    for name,x,y,z,state in csv.reader(f):
        k=name[:2]
        if k=='01': continue
        x,y,z=int(x),int(y),int(z)
        assert k in ('04','05','06','07','11','12','13','14','20','21','22')
        if k=='04' and along(x,z)>=120: continue
        assert y not in columns[x,z] and -99<=y<=222 and abs(x)<=128 and abs(z)<=128
        columns[x,z][y]=palette.setdefault(state,len(palette))
        groups[x,z].add(k)
# A few joints in the Blender walkway rise two blocks in a single step. Keep
# the authored deck and shim only its low side to make the route traversable.
deck={}
for key,g in groups.items():
    if not (g & {'04','05'}): continue
    floors=[y for y in columns[key] if y<0]
    if floors: deck[key]=max(floors)
directions=((1,0,'east'),(-1,0,'west'),(0,1,'south'),(0,-1,'north'))
for (x,z),level in sorted(deck.items(),key=lambda pair:-pair[1]):
    if '05' not in groups[x,z] and along(x,z)>98: continue
    for dx,dz,_ in directions:
        key=x+dx,z+dz
        if key in deck and deck[key]<deck[x,z]-1 and '05' in groups[key]:
            for y in range(deck[key]+1,deck[x,z]):
                columns[key][y]=palette.setdefault('minecraft:polished_andesite',len(palette))
            deck[key]=deck[x,z]-1
# Finish adjacent rises with stairs using the same material as the deck.
for (x,z),y in deck.items():
    if '05' not in groups[x,z] or y+1 in columns[x,z]: continue
    for dx,dz,side in directions:
        if deck.get((x+dx,z+dz))==y+1:
            name=f'minecraft:polished_andesite_stairs[facing={side}]'
            columns[x,z][y+1]=palette.setdefault(name,len(palette))
            break
# The tall casing is hollow. Fit both return flanges to the changing end
# profile, then check every slice against an exterior flood (including corners).
def occupied(x,y,z):
    return y in columns.get((x,z),{})
def state_id(name):
    return palette.setdefault('minecraft:'+name,len(palette))
def seam(x,y,z,id):
    columns[x,z].setdefault(y,id)

plates={id for name,id in palette.items() if 'armor_plate' in name}
for y in range(75,205):
    for side in (-1,1):
        z=side*11
        left=min(x for x in range(-36,-16) if occupied(x,y,z))
        finish=columns[left,z][y]
        # The two slanted plates are partial blocks. Back them with a solid web.
        for x in range(-30,19):
            if columns[x,13*side].get(y) in plates:
                seam(x,y,12*side,state_id('red_terracotta'))
        for depth in (11,12,13):
            for x in range(left+depth-11,-28):
                seam(x,y,depth*side,finish)
        for x in (18,19):
            for depth in (11,12,13):
                seam(x,y,depth*side,state_id('polished_deepslate'))
# Check a true 3D air component, with the roof, sloping upper return and all
# inner ledges in place. A single unobstructed exit fails the export.
def adj(x,y,z):
    return ((x-1,y,z),(x+1,y,z),(x,y-1,z),(x,y+1,z),(x,y,z-1),(x,y,z+1))
for x in range(-27,28):
    for z in range(-7,8):
        seam(x,53,z,state_id('gray_concrete'))
def inside():
    queue=collections.deque((0,h,0) for h in (57,76,97,121,145,169,193)); seen=set(queue)
    while queue:
        key=queue.popleft()
        x,y,z=key
        if not (-36<x<45 and abs(z)<15 and 54<=y<=205):
            raise ValueError('tower leaks at '+str(key))
        for item in adj(*key):
            if item not in seen and not occupied(*item):
                seen.add(item);queue.append(item)
    return seen
room=inside()
lamp=state_id('ochre_froglight')
def install(x,y,z):
    assert occupied(x,y,z)
    columns[x,z][y]=lamp

# Recessed floor bars and paired service lights on the inner faces of the
# closed shaft. The external plates and cutting drums keep their materials.
for x in (-23,-14,-5,4,13,22):
    for z in (-4,4):
        for a in (x,x+1):install(a,53,z)
for floor in (74,96,120,144,168,192):
    for x in (-26,-16,-6,4,14):
        for z in (-8,0,8):
            for a in (x,x+1):
                if (a,floor+1,z) in room:install(a,floor,z)
for y in (86,98,110,122,134,146,158,170,182,194):
    for x in (-21,-11,0,10):
        for side in (-1,1):
            z=next(k for k in range(1,15) if occupied(x,y,k*side))
            if occupied(x,y,(z+1)*side):install(x,y,z*side)
print('sealed tower',len(room))
# Project the emitted light through air only. Light ledges hidden behind
# bearing housings from their horizontal faces, never through an opaque wall.
lit={}
def flood(x,y,z):
    q=collections.deque([((x,y,z),15)])
    while q:
        key,value=q.popleft()
        if value<2: continue
        for dest in adj(*key):
            if dest in room and lit.get(dest,0)<value-1:
                lit[dest]=value-1
                q.append((dest,value-1))
for (x,z),levels in columns.items():
    for y,b in levels.items():
        if b==lamp and y>=52:flood(x,y,z)
feet=sorted(key for key in room if occupied(key[0],key[1]-1,key[2]) and (key[0],key[1]+1,key[2]) in room)

for x,y,z in feet:
    if lit.get((x,y,z),0)>=4: continue
    install(x,y-1,z)
    flood(x,y-1,z)
assert len(feet)>8000 and min(lit.get(a,0) for a in feet)>=4
print('floors',len(feet),min(lit.get(a,0) for a in feet),'lamps',sum(1 for c in columns.values() for h,s in c.items() if h>=52 and s==lamp))

assert len(palette)<256
out=Path(__file__).resolve().parents[1]/'src/main/resources/data/destiny2mod/quarry/static_v11.bin.gz'
rows=[]
for x in range(-128,129):
    for z in range(-128,129):
        r=math.hypot(x,z)
        g=groups.get((x,z),set())
        floor=int(h[x+152,z+152])+1
        if r<=88 or g & {'05','06','07'} or (x<-75 and r<=93 and floor<-36):
            kind=1
        elif '04' in g:
            kind=2 if along(x,z)<100 else 3
        else:
            assert not g
            continue
        row=columns.get((x,z),{})
        if row: floor=min(floor,min(row))
        if kind in (2,3):floor=min(floor,-4)
        assert -104<=floor<96,(x,z,floor)
        rows.append((x,z,kind,floor,row))
with out.open('wb') as file, gzip.GzipFile(fileobj=file,mode='wb',mtime=0) as f:
    f.write(struct.pack('>IH',0x51525942,len(palette)))
    for state in palette:
        buf=state.encode('ascii')
        f.write(struct.pack('>H',len(buf))+buf)
    f.write(struct.pack('>I',len(rows)))
    for x,z,kind,floor,row in rows:
        f.write(struct.pack('>hhbbH',x,z,kind,floor,len(row)))
        for y,state in sorted(row.items()): f.write(struct.pack('>hB',y,state))
print(out,len(rows),sum(len(row) for *_,row in rows),len(palette),out.stat().st_size)

