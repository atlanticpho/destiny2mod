"""Shared Minecraft arm geometry and native hand-contact coordinate adaptation."""
import numpy as np
from export_animations import transform,RUNTIME_BASIS


def hand_binding(pose,gun,side,wrist,elbow,contact,*,bind_skeleton=None,source_arm_axis=False):
    c=RUNTIME_BASIS
    hand=np.linalg.inv(gun)@transform(pose[wrist,:4],pose[wrist,4:7],pose[wrist,7])
    end=(np.linalg.inv(gun)@np.r_[pose[elbow,4:7],1])[:3]
    bind_local=None
    if bind_skeleton is not None:
        # The animated attachment is a weapon locator. In the source bow rig
        # both attachment controls deliberately track the same bow transform;
        # the drawing hand is elsewhere. Preserve the authored attachment's
        # bind offset on its own animated wrist instead of following that
        # independent weapon control as a physical palm.
        w,b=bind_skeleton[wrist],bind_skeleton[contact]
        if b['parent']!=wrist:raise ValueError('Hand contact is not on its owned wrist')
        local=np.linalg.inv(transform(w['rotation'],w['position'],w['scale']))@np.r_[b['position'],1]
        bind_local=local[:3]
        point=(hand@np.r_[bind_local,1])[:3]
    else:point=(np.linalg.inv(gun)@np.r_[pose[contact,4:7],1])[:3]
    up=c@(end-point);up/=np.linalg.norm(up)
    use_forearm=source_arm_axis or bind_skeleton is not None
    orientation=np.linalg.inv(gun)@transform(pose[elbow,:4],pose[elbow,4:7],pose[elbow,7]) if use_forearm else hand
    z=c@orientation[:3,2];z-=up*np.dot(z,up);z/=np.linalg.norm(z)
    rotation=np.column_stack([np.cross(up,z),up,z])
    correction=np.linalg.inv(c@orientation[:3,:3]@c.T)@rotation
    rest=[6 if side=='right' else -6,20,0]
    result=dict(source_bone=wrist,source_elbow=elbow,source_contact_bone=contact,
        contact_kind='native_hand_attachment',pivot_source=hand[:3,3].tolist(),
        runtime_rotation_correction=correction.tolist(),rest_pivot_pixels=rest,
        wrist_point_pixels=[rest[0],20,0],
        note='MC terminal face follows native hand attachment; _pos is the MC shoulder mounting frame, not a second hand/contact anchor')
    if bind_local is not None:
        result.update(source_contact_bind_local=bind_local.tolist(),source_rotation_bone=elbow,
            source_arm_axis_from_elbow_contact=True,
            contact_kind='source_bind_attachment_on_animated_wrist',
            note='MC rigid arm terminal follows the source authored bind hand contact on its own wrist; native forearm rotation drives the rigid MC arm without turning wrist flex into whole-arm motion; _pos remains the shoulder')
    elif source_arm_axis:
        result.update(source_rotation_bone=elbow,source_arm_axis_from_elbow_contact=True,
            note='MC rigid arm terminal keeps the original animated attachment; native forearm roll and the current elbow-to-contact axis drive the arm, so wrist flex does not rotate the entire rigid MC arm; _pos remains the shoulder')
    return result
def add_arm_preview_cubes(bones):
    """Same 4x12x4 arm proxies as Mindbender; runtime replaces these with skin arms."""
    for bone in bones:
        if bone['name'] not in ('lefthand_pos','righthand_pos'):continue
        if bone.get('cubes'):continue
        offset=np.array([-8,0,-2] if bone['name']=='lefthand_pos' else [4,0,-2])
        bone['cubes']=[dict(origin=(np.array(bone['pivot'])+offset).tolist(),size=[4,12,4],uv=[0,0])]

