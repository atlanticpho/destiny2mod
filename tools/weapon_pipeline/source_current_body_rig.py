"""Portable current DC9D80 body descriptor math, before auxiliary jobs.

The current Guardian 72-control program is independent of FP F61420. Inputs
and outputs remain source object SRT; gameplay directions are explicit inputs.
"""
import math, struct
import numpy as np
from source_control_rig import compose, inverse, qmul, rotate, IDENTITY


def normalized(q):
    norm=float(np.linalg.norm(q))
    return np.asarray(q,dtype=float)/norm if norm else np.zeros(len(q))


def nlerp(a,b,w):
    b=b if np.dot(a,b)>=0 else -b
    return normalized(a+(b-a)*w)


def direction_rotation(direction,weight):
    # 1752960 modes0/1: original fixed forward+X to weighted ctx direction.
    forward=np.array([1.,0.,0.]);side=np.array([0.,1.,0.])
    target=normalized(forward+(np.asarray(direction[:3])-forward)*np.clip(weight,0,1))
    dot=float(forward@target)
    if dot < -.9999:
        return np.r_[normalized(np.cross(side,forward)),0.]
    middle=normalized(forward+target)
    return np.r_[np.cross(forward,middle),forward@middle]


def evaluate(schema,controls,direction_a=(1,0,0,0),direction_b=(1,0,0,0)):
    bind=np.asarray(schema['bind'],dtype=float);second=np.asarray(schema['second_reference'],dtype=float)
    out=np.full_like(bind,np.nan);out[0]=IDENTITY
    def direct(i):return IDENTITY if i==-1 else out[i]
    def reference(raw,at,bone):
        first,other,mode=struct.unpack_from('<hhb',raw,at)
        if mode in (0,3):return direct(first).copy()
        if mode==1:
            return compose(direct(first),compose(inverse(bind[first]),bind[bone])) if first!=-1 else bind[bone].copy()
        if mode==2:return out[0].copy()
        if mode==4:return compose(out[0],inverse(second[bone]))
        if mode==5:
            a,b=direct(first),direct(other)
            return np.r_[nlerp(a[:4],b[:4],.5),(a[4:]+b[4:])*.5]
        if mode==6:
            value=reference(raw,at+6,bone)
            weight=struct.unpack_from('<f',raw,at+12)[0]
            direction_kind=struct.unpack_from('<b',raw,at+18)[0]
            if direction_kind==0:direction=direction_b
            elif direction_kind==1:direction=direction_a
            else:
                target=struct.unpack_from('<h',raw,at+16)[0]
                direction=normalized(direct(target)[4:7]-out[bone][4:7])
            value[:4]=direction_rotation(direction,weight)
            return value
        raise ValueError('Unsupported current body reference mode '+str(mode))
    def translation(raw,at,bone):
        # 1753910 mode6 recurses into its embedded +6 descriptor.
        if struct.unpack_from('<b',raw,at+4)[0]==6:return translation(raw,at+6,bone)
        return reference(raw,at,bone)[4:]
    def propagation(d):
        bone,root=d['bone'],d['chain']
        delta=compose(inverse(out[root]),out[bone])
        inv_bind=inverse(bind[root]);chain=[];p=schema['hierarchy'][bone]['parent']
        while p not in (root,-1) and len(chain)<16:
            chain.append(p);p=schema['hierarchy'][p]['parent']
        for i,p in enumerate(reversed(chain),1):
            weight=i/(len(chain)+1)
            part=np.r_[nlerp(IDENTITY[:4],delta[:4],weight),IDENTITY[4:]+(delta[4:]-IDENTITY[4:])*weight]
            original=compose(inv_bind,bind[p])
            result=np.r_[nlerp(original[:4],part[:4],weight),original[4:]+(part[4:]-original[4:])*weight]
            out[p]=compose(out[root],result)
    for d,control in zip(schema['descriptors'],controls):
        raw=bytes.fromhex(d['raw']);bone=d['bone'];control=np.array(control,dtype=float);control[:4]=normalized(control[:4])
        if d['operation']==0:out[bone]=compose(reference(raw,4,bone),control)
        elif d['operation']==1:
            q=reference(raw,4,bone)[:4]
            ts=translation(raw,24,bone)
            out[bone]=np.r_[qmul(q,control[:4]),ts[:3]+control[4:7],ts[3]*control[7]]
        else:raise ValueError('Unsupported current body operation')
        if d['propagation']==1:propagation(d)
    if not np.isfinite(out).all():raise ValueError('Unwritten or nonfinite current body output')
    return out
