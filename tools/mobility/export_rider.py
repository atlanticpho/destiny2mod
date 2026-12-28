"""Retarget the verified settled Sparrow seat pose to Minecraft proportions.

Seat hold uses the initial sample of the original sparrow_driver clip. Native IK and the vehicle_boost blend contract are not recovered.
"""
import json, sys, hashlib
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
REPO=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(REPO/'tools/weapon_pipeline'))
sys.path.insert(0,str(REPO/'tools/mobility'))
from export_emote_tracks import BONES, C, ROLES, bone


ROOT=Path('E:/A1/mobility/sparrow/presentation')
def main():
    # Frame zero from the current compositor + primary rig, before external
    # vehicle target solving. Only retarget the settled pose, not the full clip.
    stage=Path(sys.argv[1])
    report=json.loads((stage/'80A8A830-trace.json').read_text())
    assert report['composition']['source_sha256']==hashlib.sha256((stage/'raw/80A8A830.bin').read_bytes()).hexdigest()
    assert hashlib.sha256(Path('E:/A1/mobility/emotes/source/raw/80C3ABDE.bin').read_bytes()).hexdigest()==hashlib.sha256((stage/'raw/80C3ABDE.bin').read_bytes()).hexdigest()
    poses=np.load(stage/'80A8A830.npy',allow_pickle=False)[None].astype(float)
    assert poses.shape==(1,len(BONES),8)
    shift=-poses[0,bone('b_pelvis'),4:7].copy()
    # The former extra 0.15 m drop placed the hip centre on the seat.
    # The forward-leaning MC torso needs its two-pixel half depth above it.
    poses[:,:,4:7]+=shift
    # MC ModelParts are siblings, not the original Guardian joint hierarchy.
    # Anchor the rigid 12-pixel torso at the saddle, then derive every attached
    # pivot from that same torso transform. Independent source translations
    # separate the skin cubes as soon as the torso leans forward.
    torso_index=bone('b_spine_3')
    torso_rotation=C@Rotation.from_quat(poses[:,torso_index,:4]).as_matrix()@Rotation.from_quat(BONES[torso_index]['rotation']).as_matrix().T@C.T
    hip=np.array([0.,12.,0.])
    neck=hip-np.einsum('nij,j->ni',torso_rotation,[0.,12.,0.])
    bind_pivots={'head':[0.,0.,0.],'torso':[0.,0.,0.],
                 'leftArm':[5.,2.,0.],'rightArm':[-5.,2.,0.],
                 'leftLeg':[1.9,12.,0.],'rightLeg':[-1.9,12.,0.]}
    pivots={part:neck+np.einsum('nij,j->ni',torso_rotation,offset) for part,offset in bind_pivots.items()}
    times=np.array([0.]);tracks={}
    for part,(label,child_label) in ROLES.items():
        i=bone(label);bind_r=Rotation.from_quat(BONES[i]['rotation']).as_matrix();basis=C.T
        if child_label:
            j=bone(child_label);axis_y=np.array(BONES[j]['position'])-BONES[i]['position'];axis_y/=np.linalg.norm(axis_y)
            axis_x=np.array([0.,1,0]);axis_x-=axis_y*np.dot(axis_x,axis_y);axis_x/=np.linalg.norm(axis_x)
            basis=np.column_stack((axis_x,axis_y,np.cross(axis_x,axis_y)))
        rotations=C@Rotation.from_quat(poses[:,i,:4]).as_matrix()@bind_r.T@basis
        if child_label:
            # Source pre-IK elbow/knee positions are unsolved controls. Solve MC's
            # articulated segments toward the original hand/foot target instead.
            # The source upper-limb orientation supplies the bend plane; no posed
            # angles or substitute animation are authored here.
            end=bone(label.replace('upperarm','hand').replace('thigh','foot'))
            target=(poses[:,end,4:7])@C.T*16+np.array([0.,12.,0.])-pivots[part]
            distance=np.linalg.norm(target,axis=1);axis=target/distance[:,None]
            source_axis=rotations[:,:,1]
            pole=source_axis-axis*np.sum(source_axis*axis,axis=1)[:,None]
            pole/=np.linalg.norm(pole,axis=1)[:,None]
            length=4 if part.endswith("Arm") else 6
            reach=np.clip(distance,abs(length-6)+.001,length+6-.001)
            along=(reach**2+length**2-36)/(2*reach)
            upper=axis*along[:,None]+pole*np.sqrt(np.maximum(0,length**2-along**2))[:,None]
            lower=axis*reach[:,None]-upper
            desired=upper/length
            cross=np.cross(source_axis,desired);cross/=np.linalg.norm(cross,axis=1)[:,None]
            angle=np.arccos(np.clip(np.sum(source_axis*desired,axis=1),-1,1))
            rotations=Rotation.from_rotvec(cross*angle[:,None]).as_matrix()@rotations
        angles=np.rad2deg(np.unwrap(Rotation.from_matrix(rotations).as_euler('xyz'),axis=0))
        positions=pivots[part]-bind_pivots[part]
        for kind,values in [('rotation',angles),('position',positions)]:tracks[part+'.'+kind]=np.round(np.column_stack((times,values)),6).tolist()
        if child_label:
            end=bone(label.replace('upperarm','hand').replace('thigh','foot'))
            local=np.einsum('nij,nj->ni',rotations.transpose(0,2,1),lower)
            bend=np.arccos(np.clip(np.sum(upper*lower,axis=1)/(np.linalg.norm(upper,axis=1)*np.linalg.norm(lower,axis=1)),-1,1))
            direction=np.arctan2(local[:,0],-local[:,2])
            tracks[part+'.bend']=np.round(np.column_stack((times,np.rad2deg(np.unwrap(direction)),np.rad2deg(bend),np.zeros(len(times)))),6).tolist()
            # The renderer consumes the local hinge quaternion on split limbs.
            # Rotate +Y toward the solved forearm/shin, without adding twist.
            unit=local/np.linalg.norm(local,axis=1)[:,None]
            axis=np.cross([0.,1.,0.],unit)
            axis/=np.maximum(np.linalg.norm(axis,axis=1)[:,None],1e-10)
            joint=Rotation.from_rotvec(axis*bend[:,None]).as_euler('xyz',degrees=True)
            tracks[part+'.joint_rotation']=np.round(np.column_stack((times,joint)),6).tolist()
        elif part=='torso':
            tracks['torso.joint_rotation']=[[0.,0.,0.,0.]]
    out=REPO/'src/main/resources/assets/destiny2mod/guardian_animations/sparrow';out.mkdir(parents=True,exist_ok=True)
    result=dict(length_ticks=1,rig='blockbench_local_v2',blend_in_ticks=0,blend_out_ticks=0,tracks=tracks)
    (out/'driver_seated.json').write_text(json.dumps(result,separators=(',',':')))
    evidence=dict(mc_hip_pivot_px=12,mc_pelvis_drop=0,seat_component='80C455EF',seat_token_offset=1520,seat_token='sparrow_driver',selector='80C2FF9C',context_dimension=2,
        seat_action='0A56905D',seat_bank_row=743,seat_clip='80A8A830',seat_sample=0,
        boost_layer_table='80C2FFB7',boost_layer='vehicle_boost',boost_clip_reference_offset=70872,boost_clip='80A8ACAC',
        composition='Settled seat sample; boost layer excluded pending native blend contract',pelvis_translation_m=shift.tolist(),
        auxiliary_inputs=report['auxiliary'],source_sha256={t:hashlib.sha256((stage/'raw'/f'{t}.bin').read_bytes()).hexdigest() for t in ['80A8A830','80C3AC72','80C3ABDE']},
        native_ik=False,native_blend_graph=False,mc_adapter='Original settled seat rotation and hand/foot targets. MC rigid torso anchored at saddle; head, shoulder and hip pivots derived from its transform. Two-segment IK (arms 4+6 pixels, legs 6+6 pixels) with source bend plane; native IK is not executed. Boost layer intentionally excluded.')
    (REPO/'docs/mobility/driver-seated-source.json').write_text(json.dumps(evidence,indent=2));print('Exported original seat pose with MC proportion IK')
if __name__=='__main__':main()
