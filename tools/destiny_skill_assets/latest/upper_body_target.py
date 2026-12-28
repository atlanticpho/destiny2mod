"""Keep body-reference FK when exporting an upper-body action to parallel MC bones.

An unselected native pelvis is still a reference input to chest-relative rotation.
Dropping that reference transform while keeping chest-relative angles is invalid.
Derived target tracks below do not turn retained C8 into new animated coverage.
No current MOD weapon/idle pose participates in this adapter.
"""
import numpy as np
from scipy.spatial.transform import Rotation
import retarget_current_marksman_tp_candidate as body

DERIVED = ('torso.position', 'torso.rotation', 'head.position',
           'leftArm.position', 'rightArm.position')
REQUIRED = ('torso.joint_rotation', 'torso.bend', 'head.rotation',
            'leftArm.rotation', 'rightArm.rotation')


def compose(all_tracks, owner_tracks):
    body.require(all(k in owner_tracks for k in REQUIRED), 'Incomplete upper-body owner selection')
    result = {k:all_tracks[k] for k in owner_tracks}
    body.require(not any(k.startswith(('leftLeg.', 'rightLeg.', 'body.')) for k in result), 'Lower-body owner in upper-body export')
    result.update({k:all_tracks[k] for k in DERIVED})
    return result


def contract(owner_tracks):
    return dict(source_animated_owner_tracks=list(owner_tracks),derived_target_reference_tracks=list(DERIVED),
        reference_policy='Retain the exact conditional source pelvis/C8 reference used to solve this pose; do not replace it with MC held/idle pose.',
        pelvis_reference_is_additional_animation_coverage=False,lower_body_tracks_exported=False,
        complete_native_locomotion_weapon_composition=False,
        target_policy='MC proportion adapter: parallel head/arm pivots explicitly follow the same pelvis/chest FK as the torso; original conditional arm rotations retained.')


def geometry_report(tracks):
    """Check the reported shoulder separation at every baked key, including onset."""
    vec = lambda k:np.asarray(tracks[k],dtype=float)[:,1:]
    rot = lambda k:Rotation.from_euler('xyz',vec(k),degrees=True).as_matrix()
    pelvis = rot('torso.rotation')
    chest = pelvis @ rot('torso.joint_rotation')
    torso = vec('torso.position')
    waist = torso + pelvis @ np.array([0.,6.,0.])
    residuals = {}
    for part in ('leftArm','rightArm','head'):
        wanted = waist + chest @ (body.PIVOTS[part]-[0,6,0])
        actual = body.PIVOTS[part] + vec(part+'.position')
        residuals[part] = float(np.abs(actual-wanted).max())
    body.require(max(residuals.values())<2e-5, 'Upper-body FK is internally inconsistent')
    return dict(samples=len(torso),max_pivot_FK_error_pixels=residuals,
        first_frame_positions={p:(body.PIVOTS[p]+vec(p+'.position')[0]).tolist() for p in ('head','leftArm','rightArm')},
        first_frame_source_reference_rotation_degrees=vec('torso.rotation')[0].tolist(),
        shoulder_displacement_max_pixels={p:float(np.linalg.norm(vec(p+'.position'),axis=1).max()) for p in ('leftArm','rightArm')},
        source_pose_or_live_composition_verified_by_this_check=False)
