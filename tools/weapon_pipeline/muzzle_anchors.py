"""Weapon-owned neutral fallback anchors from converted mounts and source camera.

These are MC mounting measurements, not decoded Destiny socket semantics.
The live renderer supplies the animated anchor for every weapon at runtime.
"""
import numpy as np


def neutral_profile(rig, muzzle, eye=None, *, ads_camera_gun=None):
    scale=float(rig['units_per_metre'])
    if not np.isfinite(scale) or scale<=0:
        raise ValueError('Invalid model scale')
    muzzle=np.asarray(muzzle,dtype=float);eye=np.asarray(eye,dtype=float) if eye is not None else None
    camera=np.asarray(rig['reference_camera_gun'],dtype=float)
    if muzzle.shape!=(3,) or camera.shape!=(4,4) or (ads_camera_gun is None and (eye is None or eye.shape!=(3,))):
        raise ValueError('Invalid neutral anchor dimensions')
    source=np.array([-muzzle[2]/scale,muzzle[0]/scale,muzzle[1]/scale,1.])
    cam=camera@source
    if not np.all(np.isfinite(cam)) or abs(cam[3]-1)>1e-5:
        raise ValueError('Expected an affine source camera transform')
    if ads_camera_gun is None:ads=(muzzle-eye)*np.array([-1,1,1])/16
    else:
        matrix=np.asarray(ads_camera_gun,dtype=float)
        if matrix.shape!=(4,4) or not np.all(np.isfinite(matrix)):raise ValueError('Invalid source ADS camera')
        value=matrix@source
        if abs(value[3]-1)>1e-5:raise ValueError('Expected affine source ADS camera')
        ads=np.array([-value[1],value[2],-value[0]])*scale/16
    profile=dict(hip=np.array([-cam[1],cam[2],-cam[0]])*scale/16,ads=ads)
    for name,a in profile.items():
        if not np.all(np.isfinite(a)) or abs(a[0])>1 or abs(a[1])>1.3 or not -4.5<=a[2]<=0 or np.linalg.norm(a)>5:
            raise ValueError(f'{name} neutral muzzle outside server bounds: {a}')
    return {name:a.round(5).tolist() for name,a in profile.items()}
