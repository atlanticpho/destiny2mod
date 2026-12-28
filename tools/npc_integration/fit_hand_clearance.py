"""Offline MC proportion adapter: outward palm clearance against measured torso cubes.

Native clips, joint identities, twist and limb lengths remain inputs. This is
not a claim that Destiny uses these MC collision constraints.
"""
import numpy as np
from scipy.optimize import brentq
from scipy.spatial.transform import Rotation as R

def cube_boxes(bone):
    pivot=np.array(bone['pivot'])*[-1,1,1];centres=[];axes=[];halves=[]
    for cube in bone.get('cubes',[]):
        half=np.array(cube['size'])/2
        if min(half)<=0:continue
        centre=(np.array(cube['origin'])+half)*[-1,1,1]
        cp=np.array(cube.get('pivot',[0,0,0]))*[-1,1,1]
        cr=R.from_euler('xyz',np.array(cube.get('rotation',[0,0,0]))*[-1,-1,1],degrees=True).as_matrix()
        centres.append(cr@(centre-cp)+cp-pivot);axes.append(cr);halves.append(half)
    return np.array(centres),np.array(axes),np.array(halves)

def gaps(c,a,h,bc,ba,bh):
    """Signed SAT separation for every actual oriented cube pair."""
    count=len(c);other=len(bc)
    aa=np.broadcast_to(a[:,None,:,:].swapaxes(-1,-2),(count,other,3,3))
    bb=np.broadcast_to(ba[None,:,:,:].swapaxes(-1,-2),(count,other,3,3))
    axes=np.concatenate([aa,bb,np.cross(aa[:,:,:,None,:],bb[:,:,None,:,:]).reshape(count,other,9,3)],axis=2)
    lengths=np.linalg.norm(axes,axis=-1);valid=lengths>1e-10
    axes=axes/np.where(valid,lengths,1)[...,None]
    ra=np.einsum('nmki,nij->nmkj',axes,a)
    rb=np.einsum('nmki,mij->nmkj',axes,ba)
    separation=np.abs(np.einsum('nmki,nmi->nmk',axes,c[:,None,:]-bc[None,:,:]))
    separation-=np.einsum('nmkj,nj->nmk',np.abs(ra),h)+np.einsum('nmkj,mj->nmk',np.abs(rb),bh)
    return np.where(valid,separation,-np.inf).max(axis=2).ravel()

def fit(bones,desired,align):
    frames=len(desired['body']);report=[]
    positions={};rotations={}
    def pose(name):
        if name in positions:return positions[name],rotations[name]
        b=bones[name];pivot=np.array(b['pivot'])*[-1,1,1];parent=b.get('parent')
        if parent:
            pp,pr=pose(parent);position=pp+np.einsum('fij,j->fi',pr,pivot-np.array(bones[parent]['pivot'])*[-1,1,1])
        else:position=np.repeat(pivot[None],frames,axis=0)
        rotation=desired.get(name)
        if rotation is None:
            local=R.from_euler('xyz',np.array(b.get('rotation',[0,0,0]))*[-1,-1,1],degrees=True).as_matrix()
            rotation=pr@local if parent else np.repeat(local[None],frames,axis=0)
        positions[name]=position;rotations[name]=rotation;return position,rotation
    torso=[]
    for name in ('body','waist'):
        p,r=pose(name);c,a,h=cube_boxes(bones[name])
        torso.append((np.einsum('fij,nj->fni',r,c)+p[:,None,:],np.einsum('fij,njk->fnik',r,a),h))
    body_c=np.concatenate([v[0] for v in torso],axis=1);body_a=np.concatenate([v[1] for v in torso],axis=1);body_h=np.concatenate([v[2] for v in torso])
    for side in ('L','R'):
        arm=next(n for n in bones if n in ('upperarm_'+side,'upper_arm_'+side));fore='forearm_'+side;hand='hand_'+side
        pivots=[np.array(bones[n]['pivot'])*[-1,1,1] for n in (arm,fore,hand)]
        upper=pivots[1]-pivots[0];lower=pivots[2]-pivots[1];u=np.linalg.norm(upper);l=np.linalg.norm(lower)
        shoulder=pose(arm)[0];fc,fa,fh=cube_boxes(bones[fore]);hc,ha,hh=cube_boxes(bones[hand])
        corrections=[];minimum=0
        for frame in range(frames):
            ar=desired[arm][frame].copy();fr=desired[fore][frame].copy();hr=desired[hand][frame]
            elbow=ar@upper;wrist=elbow+fr@lower;bc=body_c[frame]-shoulder[frame];ba=body_a[frame]
            def candidate(delta):
                target=wrist+delta;distance=np.linalg.norm(target);axis=target/distance
                pole=elbow-axis*(elbow@axis);pole/=np.linalg.norm(pole)
                reach=np.clip(distance,abs(u-l)+1e-10,u+l-1e-10)
                along=(u*u-l*l+reach*reach)/(2*reach)
                e=axis*along+pole*np.sqrt(max(0,u*u-along*along))
                afr=align(fr@lower,target-e)@fr;aar=align(ar@upper,e)@ar
                c=np.concatenate([fc@afr.T+e,hc@hr.T+target]);a=np.concatenate([afr@fa,hr@ha]);h=np.concatenate([fh,hh])
                return aar,afr,gaps(c,a,h,bc,ba,body_h),distance
            _,_,initial,_=candidate(np.zeros(3));minimum=min(minimum,float(initial.min()))
            if initial.min()>=-1e-6:continue
            # The outward axis is measured between the model's two shoulder
            # pivots and transformed by the source chest orientation. Keeping
            # this contact side avoids a nearest-point solver jumping between
            # different sides of a belt/chest cube on adjacent frames.
            other=next(n for n in bones if n in ('upperarm_'+('R' if side=='L' else 'L'),'upper_arm_'+('R' if side=='L' else 'L')))
            lateral=pivots[0]-np.array(bones[other]['pivot'])*[-1,1,1]
            outward=desired['body'][frame]@(lateral/np.linalg.norm(lateral))
            projection=float(wrist@outward)
            maximum=-projection+np.sqrt(max(0,projection*projection+(u+l-1e-7)**2-float(wrist@wrist)))
            # Numerical clearance corresponds to exported seven-decimal tracks.
            def clearance(distance):return float(candidate(outward*distance)[2].min())-1e-6
            if maximum<=0 or clearance(maximum)<0:raise ValueError(('Measured arm cannot clear torso outward',side,frame))
            distance=brentq(clearance,0,maximum,xtol=1e-10)
            delta=outward*distance
            aar,afr,separation,_=candidate(delta)
            if separation.min()<-1e-6:raise ValueError(('Hand clearance unresolved',side,frame,float(separation.min())))
            desired[arm][frame]=aar;desired[fore][frame]=afr
            corrections.append(dict(frame=frame,palm_delta=delta.tolist(),length=float(np.linalg.norm(delta))))
        report.append(dict(side=side,corrected_frames=len(corrections),initial_max_penetration=-minimum,
            max_palm_adjustment=max((r['length'] for r in corrections),default=0),corrections=corrections))
    return report
