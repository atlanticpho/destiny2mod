"""Resolve structure-local coordinates from the exact packaged worldgen grids.
Run from the project root with Python 3.11+. No loading of Blender or client files.
"""
from collections import defaultdict, deque
from pathlib import Path
import gzip, io, struct, json, math
data = Path(__file__).resolve().parents[1]/'src/main/resources/data/destiny2mod/quarry'
def take(fmt):
    return struct.unpack('>'+fmt, stream.read(struct.calcsize('>'+fmt)))
def num(fmt):
    return take(fmt)[0]
def word():
    return stream.read(num('H')).decode()
def blocks():
    return [word().split(':')[1].split('[')[0] for _ in range(num('H'))]

# Local drawing coordinates, before subtracting the authored pivot. Target
# positions may be installed devices, while arrival points are standing cells.
focus = {
    '5B': [(13,15),(12,28),(27,18)], '1B': [(9,11)],
    'Q':[(90,-32),(106,-40)], 'R': [(-32,-24),(-32,0),(10,-24)], 'H': [(20,40),(20,32),(65,4)],
    'C2': [(-6,7),(2,-7)], 'L1': [(30,25),(14,26),(43,17),(39,40)],
    'M4': [(33,37),(33,24)], '7A': [(21,30),(38,30),(71,26)]}
entries = {
    '5B':[(0,17),(13,37),(50,21)], '1B':[(0,11),(22,10)],
    'R':[(-32,20),(26,-24)], 'H':[(11,41),(29,41)],
    'C2':[(-8,7),(7,4)], 'L1':[(8,19),(45,8),(49,34)],
    'M2':[(15,21),(33,21)], 'M5':[(15,44),(42,51),(36,57)],
    'S3':[(4,13),(21,13)], 'M4':[(13,34),(56,29)], '7A':[(0,30),(82,26)]}
beacons = {'5B':(13,16),'R':(-35,-5),'H':(14,34),'L1':(24,42),'M2':(24,26),
           'M4':(32,54),'7A':(47,51),'Q':(110,-39)}
events = {'A':4,'B':3,'C':5,'D':3,'H':4,'R':3,'Q':5,
          '1':2,'2':1,'3':9,'4':2,'5':1,'6':2,'7':9,
          'S1':6,'S2':6,'S3':7,'S4':8,'S5':8,'S6':8,
          'M1':8,'M2':7,'M3':6,'M4':8,'M5':7,'L1':6,'L2':8,'L3':6}
neighbors = ((1,0),(-1,0),(0,1),(0,-1))
def dist(a,b):
    return (a[0]-b[0])**2+(a[1]-b[1])**2
def bake(k,cx,cz,land,cols,doors):
    def full(b):
        return not any(x in b for x in ('stairs','slab','chest','barrel','torch','wall','plasma','leaves','fence',
                 'lantern','chain','bars','vine','pane','conflux','node','door','rod','grate','carpet','layer','button','rail','plate','lightning','ladder','candle','campfire','anvil','banner','sensor'))
    walk={}
    safe=set()
    devices=[]
    for (x,z),h in land.items():
        c=cols[x,z]
        for y,b in c.items():
            if b in ('vex_node','vex_conflux'):devices.append((x,z,y))
        floor=min([h,*c])
        for y in sorted({floor,*[j+1 for j in c]}):
            under=c.get(y-1,'ground')
            if not (full(under) or 'stairs' in under or 'slab' in under):continue
            if any(y+t in c for t in (0,1)):continue
            pt=x,z,y
            walk.setdefault((x,z),[]).append(pt)
            if full(under) and all(abs(x-u)+abs(z-v)>d for u,v,d in doors):safe.add(pt)
    def near(t,opts):
        return min(opts,key=lambda a:(dist(a,t)+3*abs(a[2]-(t[2] if len(t)>2 else 0)),a))
    def flood(start):
        q=deque([start]);seen={start:0}
        while q:
            p=q.popleft()
            x,z,y=p
            for dx,dz in neighbors:
                for nxt in walk.get((x+dx,z+dz),()):
                    if nxt in seen or abs(nxt[2]-y)>1:continue
                    lo=min(p,nxt,key=lambda e:e[2])
                    if nxt[2]!=y and lo[2]+2 in cols[lo[:2]]:continue
                    seen[nxt]=seen[p]+1;q.append(nxt)
        return seen
    fallback=(cx,max(z for x,z in land)-2)
    preferred=beacons.get(k,fallback)
    while safe:
        beacon=near(preferred,safe)
        distances=flood(beacon)
        opts={p for p in safe.intersection(distances) if distances[p]<=72 and dist(p,beacon)<=50**2}
        far=[p for p in opts if dist(p,beacon)>=25]
        if far and any(dist(p,far[0])>=25 for p in far):break
        safe.difference_update(distances)
    else:raise ValueError(k)
    def choose(points,avoid):
        return max(points,key=lambda p:(min(dist(p,a)for a in avoid),-abs(p[2]),p))
    objectives=sorted(devices)
    for e in focus.get(k,[]):
        if not any(a[:2]==e for a in objectives):objectives.append(near(e,opts))
    if not objectives:objectives=[near((cx,cz),[p for p in opts if dist(p,beacon)>=4])]
    ground=[p for p in opts if p[2]+2 not in cols[p[:2]] and
            min(dist(p,a) for a in [beacon,*objectives])>=(4 if k=="M2" else 9)]
    ingress=[]
    for e in entries.get(k,[]):
        a=near(e,ground)
        if a not in ingress:ingress.append(a)
    while len(ingress)<2:
        ingress.append(choose(ground,[beacon,*objectives,*ingress]))
    avoid=objectives+ingress
    def suitable(ps):
        return [p for p in ps if min(dist(p,a)for a in avoid)>=4]
    def detail(p):
        x,z,y=p
        return sum(bool(cols[x+dx,z+dz]) for dx,dz in neighbors)
    far=suitable(far)
    first=min(far,key=lambda p:(min(dist(p,a)for a in objectives)-detail(p)*2,p))
    second=max(far,key=lambda p:(min(dist(first,p),dist(beacon,p))+detail(p)*6,p))
    assert dist(first,second)>=16,k
    reward=near(beacon,[p for p in suitable(opts) if min(dist(a,p)for a in [first,second,beacon])>=9])
    if k=='5B':assert beacon==(13,16,1)
    def local(p):return [p[0]-cx,p[2],p[1]-cz]
    event=events.get(k,events.get(k[0]))
    if event==2:
        # A sequence of three search centres in unmodified terrain behind the landmark.
        # These are not spawn pads. The driver still needs to validate the actual feet.
        rear=min(z for x,z in land)-7
        objectives=[(cx+delta,rear+abs(delta)//3,0) for delta in (-24,0,24)]
    if event==9 and len(objectives)==1:
        # Two interception points, on opposite approaches to the supply cache.
        objectives=[near((min(x for x,z in land)+4,cz),suitable(opts)),*objectives,
                    near((max(x for x,z in land)-4,cz),suitable(opts))]
        if len(set(objectives))!=len(objectives) or any(a in (beacon,first,second,reward) for a in objectives):
            ends=[a for a in opts if min(dist(a,b) for b in [beacon,first,second,reward,*ingress,objectives[1]])>=4]
            objectives=[min(ends),objectives[1],max(ends)]
    return dict(event=event,beacon=local(beacon),first=local(first),second=local(second),
                reward=local(reward),targets=list(map(local,objectives)),entrances=list(map(local,ingress)))

sites={}
for file in ('patrol','patrol_factions'):
    stream=io.BytesIO(gzip.decompress((data/(file+'.bin.gz')).read_bytes()))
    assert stream.read(4)==b'CBL1'
    pal=blocks()
    for _ in range(num('B')):
        k=word();cx,cz,n=take('bbH')
        land={};cols=defaultdict(dict)
        for i in range(n):
            x,z,h,t,size=take('bbbBB');x+=cx;z+=cz
            if t<16:land[x,z]=h
            for j in range(size):
                y,b=take('bH');cols[x,z][y]=pal[b]
        doors=[]
        for j in range(num('B')):
            kind=word();u,y,v,turn=take('bbbb');doors.append((u+cx,v+cz,{'HA':11,'W':5,'S':3}[kind]))
        sites[k]=bake(k,cx,cz,land,cols,doors)
    assert not stream.read()
stream=io.BytesIO(gzip.decompress((data/'static_v11.bin.gz').read_bytes()))
assert stream.read(4)==b'QRYB'
pal=blocks()
land={};cols=defaultdict(dict)
for _ in range(num('I')):
    u,v,kind,h,size=take('hhbbH')
    col=dict(take('hB')for _ in range(size))
    if 84<=u<=119 and -54<=v<=-18 and abs(.334*u+.943*v)<8:
        land[u,v]=h
        cols[u,v]={y:pal[b] for y,b in col.items()}
sites['Q']=bake('Q',0,0,land,cols,[])
assert len(sites)==47
for k,v in sites.items():
    assert v['event'] and len(set(map(tuple,v['entrances'])))>=2
    print(k,v['beacon'],v['first'],v['second'],v['reward'],v['targets'],v['entrances'])
(data/'patrol_venues.json').write_text(json.dumps(sites,indent=2)+'\n',encoding='utf8')

