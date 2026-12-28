"""Native view-oriented elliptical flash, bound by both shader hashes.

The emitted direction and camera determine the two axes. The source 2.5-power
view factor changes one dimension; it is not the existing axial strip shader.
MC supplies a stationary, animated muzzle frame and neutral scene visibility.
"""
import numpy as np
from particle_curves import Machine,FIELDS

PROGRAM=('2adcc8a9e9541c56672a53090664a5ff186b0ee6de250fd1009b8b604cfae464',
         'feea7650a2830d584c476f2ff9e580707266b49d28613d106238b65b2ea29353')

def parameters(mat):
    expected=[91,0,88,33,91,1,88,34,91,2,88,35,93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,104]
    if mat['stages']['Pixel']['bytecode']!=expected or mat['stages']['Vertex']['bytecode']!=[75,26,0,82,9,74,27,77,82,106]:
        raise ValueError('Unverified elliptic material routing')
    return dict(elliptic=True,source_billboard=True,uniform_opacity=True,additive=False,
                scene_light_adapter='MC visibility/exposure one; source soft depth and native atmosphere unavailable')

def sample(program,aim,seed):
    m=Machine(program,{'D9C46BC4':aim},seed)
    for bank,count in ((5,8),(2,7)):
        for i in range(count):m.banks[bank,i]=np.zeros(4)
    if any(w.get('target',[])[:2]==[5,0] and 1 in FIELDS[w['target'][2]] for st in program['stages'] for w in st):
        raise ValueError('Elliptic source visibility is not host-owned')
    m.banks[5,0][1]=1;m.banks[2,2][:3]=[1,0,0]
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<1:raise ValueError('Unsupported elliptic lifetime')
    rows=[]
    for age in np.linspace(0,.999,64):
        b,i=program['descriptors'][0];m.banks[b,i//4][i%4]=age;m.stage(4)
        direction,position,tint,shape,light=[m.banks[1,i] for i in range(5)]
        if not np.allclose(direction[:3],[1,0,0]) or not np.allclose(position[:3],0):raise ValueError('Unimplemented moving elliptic birth')
        opacity=m.banks[5,0][1] if position[3]<=.999 else 0
        row=[life*age,shape[3],tint[3],*tint[:3],light[1],light[0],0,shape[3],0,0,opacity,shape[2],shape[1]]
        if not np.all(np.isfinite(row)) or not 0<=shape[3]<5 or min(shape[1:3])<0:raise ValueError('Invalid elliptic curves')
        rows.append([round(float(v),7) for v in row])
    return dict(lifetime=float(life),samples=rows)

def reference_vertices(origin,axis,camera,size,minimum,maximum,rotation):
    origin=np.asarray(origin,float);axis=np.asarray(axis,float);axis/=np.linalg.norm(axis)
    view=np.asarray(camera,float)-origin;view/=np.linalg.norm(view);side=np.cross(axis,view)
    if np.linalg.norm(side)<1e-10:return []
    side/=np.linalg.norm(side);up=np.cross(view,side)
    length=minimum+abs(np.dot(axis,view))**2.5*(maximum-minimum);co=np.cos(rotation);si=np.sin(rotation)
    return [(origin+size*(side*(y*maximum*co+x*length*si)+up*(x*length*co-y*maximum*si))).tolist() for x,y in ((-1,1),(-1,-1),(1,-1),(1,1))]
