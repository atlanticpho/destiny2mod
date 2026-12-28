"""Portable subset of original F61420 for verified first-person control rigs.

This is a descriptor program, not skeleton-parent FK: controls are executed in
stored order, and reference bones can differ from the skeleton parent.
Unimplemented source descriptor modes fail instead of substituting a parent.
"""
from pathlib import Path
import struct
import numpy as np
from decode_latest import array

IDENTITY=np.array([0.,0.,0.,1.,0.,0.,0.,1.])


def qmul(a,b):
    return np.r_[a[3]*b[:3]+b[3]*a[:3]+np.cross(a[:3],b[:3]),a[3]*b[3]-a[:3]@b[:3]]


def rotate(q,p):
    # The original SIMD formula assumes unit quaternions. Do not renormalize
    # already-composed reference rotations as that changes its semantics.
    return 2*(q[:3]*(q[:3]@p)+(q[3]*q[3]-.5)*p+q[3]*np.cross(q[:3],p))


def compose(a,b):
    return np.r_[qmul(a[:4],b[:4]),a[4:7]+a[7]*rotate(a[:4],b[4:7]),a[7]*b[7]]


def inverse(a):
    q=a[:4]*[-1,-1,-1,1]
    return np.r_[q,rotate(q,-a[4:7])/a[7],1/a[7]]


def schema(rig,skeleton):
    rb=24+struct.unpack_from('<q',rig,24)[0];sb=24+struct.unpack_from('<q',skeleton,24)[0]
    nc=struct.unpack_from('<I',rig,rb+0xb8)[0];nb=struct.unpack_from('<I',skeleton,sb+0x90)[0]
    at=array(rig,rb+0xb8);hierarchy=array(skeleton,sb+0x90)
    desc=[]
    for i in range(nc):
        p=at+i*52
        desc.append(dict(channel=i,bone=struct.unpack_from('<h',rig,p+44)[0],
            chain=struct.unpack_from('<h',rig,p+46)[0],operation=struct.unpack_from('<b',rig,p+48)[0],
            propagation=struct.unpack_from('<b',rig,p+49)[0],reference=struct.unpack_from('<h',rig,p+4)[0],
            reference_mode=struct.unpack_from('<b',rig,p+8)[0],raw=rig[p:p+52].hex()))
    def transforms(data,at,count):
        return np.frombuffer(data,dtype='<f4',count=count*8,offset=at).reshape(count,8).tolist()
    return dict(schema=1,descriptors=desc,
        hierarchy=[dict(hash=f'{struct.unpack_from("<I",skeleton,hierarchy+i*16)[0]:08X}',
                        parent=struct.unpack_from('<i',skeleton,hierarchy+i*16+4)[0]) for i in range(nb)],
        bind=transforms(skeleton,array(skeleton,sb+0xa0),nb),
        second_reference=transforms(skeleton,array(skeleton,sb+0xb0),nb),
        rest=transforms(rig,array(rig,rb+0xc8),nc),
        native_entry='0x140F61420',reference_entry='0x140F60700')


def evaluate(s,controls):
    bind=np.array(s['bind'],dtype=float);second=np.array(s['second_reference'],dtype=float)
    out=bind.copy();controls=np.asarray(controls,dtype=float)
    if controls.shape!=(len(s['descriptors']),8):raise ValueError('Wrong control dimensions')
    for d,c in zip(s['descriptors'],controls):
        if d['operation']!=0:raise ValueError(f"Unsupported descriptor operation {d['operation']}")
        m=d['reference_mode'];r=d['reference'];i=d['bone']
        if m in (0,3):reference=out[r] if r!=-1 else IDENTITY
        elif m==2:reference=out[0]
        else:raise ValueError(f'Unsupported reference mode {m}')
        c=c.copy();length=np.linalg.norm(c[:4]);c[:4]=c[:4]/length if length else 0
        out[i]=compose(reference,c)
        p=d['propagation']
        if p==-1:continue
        if p!=0:raise ValueError(f'Unsupported propagation mode {p}')
        parent=s['hierarchy'][i]['parent'];grand=s['hierarchy'][parent]['parent']
        if grand!=-1:out[parent]=compose(out[grand],compose(inverse(bind[grand]),bind[parent]))
    return out
