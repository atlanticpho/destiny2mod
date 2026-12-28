"""MC saddle constraints for the two source chassis. No changes to source clip samples."""
from pathlib import Path
import json,gzip
import numpy as np
from scipy.spatial.transform import Rotation as R
resources=Path(__file__).resolve().parents[2]/'src/main/resources'
assets=resources/'assets/destiny2mod/guardian_animations/pike'
assets.mkdir(exist_ok=True)
def unit(v):return v/np.linalg.norm(v)
def aim(a,b):
    a,b=unit(a),unit(b)
    return R.from_quat([*np.cross(a,b),1+np.dot(a,b)])
def ik(a,end,pole,u,v):
    d=unit(end-a)
    h=np.clip(np.linalg.norm(end-a),abs(u-v)+.001,u+v-.001)
    x=(h*h+u*u-v*v)/(2*h)
    return a+d*x+unit(pole-d*np.dot(d,pole))*np.sqrt(max(0,u*u-x*x)),a+d*h
def player(heavy):
    tracks={}
    def setpart(key,v):tracks[key]=[[0,*np.round(v,6).tolist()]]
    def part(key,o,p,q,joint=None):
        setpart(key+'.position',o-np.asarray(p))
        setpart(key+'.rotation',q.as_euler('xyz',degrees=True))
        if joint is not None:
            setpart(key+'.joint_rotation',joint.as_euler('xyz',degrees=True))
            a,b,c=joint.apply([0,1,0])
            setpart(key+'.bend',[np.degrees(np.arctan2(a,c)),np.degrees(np.arccos(np.clip(b,-1,1))),0])
    hip=np.array([0.,12.,0.])
    torso=R.from_euler('x',42 if heavy else 32,degrees=True)
    base=hip-torso.apply([0,12,0])
    part('torso',base,[0,0,0],torso,R.identity())
    part('head',base,[0,0,0],R.from_euler('x',4,degrees=True))
    for s,name in [(1,'left'),(-1,'right')]:
        for arm in (True,False):
            if arm:
                p=[5*s,2,0]
                a=base+torso.apply(p)
                target=np.array([s*(5.4 if heavy else 3.7),9.5 if heavy else 13.4,-12.5 if heavy else -8.6])
                pole=np.array([s*.65,.2,1])
            else:
                p=[1.9*s,12,0]
                a=np.array(p)
                target=np.array([s*(7.6 if heavy else 5.8),21.2,-.8])
                pole=np.array([s*.65,0,-1])
            b,c=ik(a,target,pole,6,6)
            q=aim([0,1,0],b-a)
            part(name+('Arm' if arm else 'Leg'),a,p,q,aim([0,1,0],q.inv().apply(c-b)))
    return dict(length_ticks=1,rig='blockbench_local_v2',blend_in_ticks=0,blend_out_ticks=0,tracks=tracks)

def enemy(bank,heavy):
    p=np.asarray(bank['pivots'])
    parent=bank['parents']
    assert parent[17]==16 and parent[49]==48 and parent[3]==parent[7]==2
    # Store local transforms for the existing 77-bone skinning palette.
    f=np.zeros((len(p),6))
    f[2,:3]=[0,12.7,0]-p[2]
    rot=[];pos=[]
    targets={}
    lean=R.from_euler('x',-40 if heavy else -32,degrees=True)
    for i,j in enumerate(parent):
        prev=R.identity() if j<0 else rot[j]
        point=p[i] if j<0 else pos[j]+prev.apply(p[i]-p[j]+f[i,:3])
        world=prev
        if i==11:world=lean
        if i==43:world=R.identity()
        if i in (3,7,15,47,30,62):
            s=np.sign(p[i,0])
            if i in (3,7):
                end=np.array([s*(8 if heavy else 7),4.,1.])
                pole=np.array([s*.62,0,-1])
            elif i in (15,47):
                end=np.array([s*5.,16.7 if heavy else 13.3,-11.6 if heavy else -8.7])
                pole=np.array([s,-.15,.75])
            else:
                end=np.array([s*6.,12.,-6.])
                pole=np.array([s,0,.5])
            targets[i],targets[i+1]=ik(point,end,pole,np.linalg.norm(p[i+1]-p[i]),np.linalg.norm(p[i+2]-p[i+1]))
        if i in targets:world=aim(prev.apply(p[i+1]-p[i]),targets[i]-point)*prev
        if i in (5,9):world=R.identity()
        if i in (17,49,32,64):world=aim(p[i+1]-p[i],[0,-.7,-1])
        f[i,3:]=(prev.inv()*world).as_euler('xyz')
        rot.append(world);pos.append(point)
    assert np.isfinite(f).all()
    return dict(length=1/30,loop=True,frames=[f.round(7).tolist()]*2,trajectory=[[0]*4]*2)
for heavy,name in [(False,'normal'),(True,'heavy')]:
    (assets/(name+'.json')).write_text(json.dumps(player(heavy),separators=(',',':')),encoding='utf8')
for kind in ['dreg','vandal']:
    path=resources/('data/destiny2mod/fallen/'+kind+'.json.gz')
    bank=json.loads(gzip.decompress(path.read_bytes()))
    for heavy,key in [(False,'mc.pike'),(True,'mc.heavy_pike')]:
        bank['clips'][key]=enemy(bank,heavy)
    path.write_bytes(gzip.compress(json.dumps(bank,separators=(',',':'),allow_nan=False).encode(),mtime=0))
