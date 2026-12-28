"""Retarget decoded original Guardian emotes to Minecraft's articulated player.

Preserves source timing and joint motion. Fixed anatomical axis conversion and
Minecraft limb proportions are adapters, not Destiny's original IK scheduler.
"""
import json
import sys
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation

REPO = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / 'tools/weapon_pipeline'))
from source_motion import skeleton_rows
from decode_action_selectors import fnv

ROOT = Path('E:/A1/mobility/emotes')
SOURCE = ROOT / 'source/raw'
BONES = skeleton_rows((SOURCE / '80C3ABDE.bin').read_bytes())
IDS = {b['hash']: b['index'] for b in BONES}
def bone(name): return IDS[fnv(name)]
C = np.array([[0, 1, 0], [0, 0, -1], [-1, 0, 0.]])
ROLES = {'head': ('b_head', None), 'torso': ('b_spine_3', None),
         'leftArm': ('b_l_upperarm', 'b_l_forearm'), 'rightArm': ('b_r_upperarm', 'b_r_forearm'),
         'leftLeg': ('b_l_thigh', 'b_l_calf'), 'rightLeg': ('b_r_thigh', 'b_r_calf')}
CLIPS = {'hunter_wave': '80A8B002', 'hunter_sit_enter': '80CC940A', 'hunter_sit_loop': '80CC940C',
         'hunter_sit_exit': '80CC940B', 'titan_sit_enter': '80CC93E2', 'titan_sit_loop': '80CC93EF',
         'titan_sit_exit': '80CC93E4', 'warlock_sit_enter': '80A8B4F9',
         'warlock_sit_loop': '80A8B4F8', 'warlock_sit_exit': '80A8B4FA'}

def main(root=ROOT, clips=CLIPS):
    ghost = Path('E:/A1/ghost/first_person/raw')
    # The 72-bone player skeleton exactly matches the common Guardian skeleton.
    # Its own 72-control rig differs from the first-person control rig; never
    # decode these emotes with a truncated first-person controller.
    same = BONES == json.loads((ghost.parent/'first_person_skeleton.json').read_text(encoding='utf-8'))[:72]
    if not same: raise ValueError('Guardian bone identities, hierarchy or bind pose differ')
    standing = np.load(ROOT/'decoded/80A8B002.npz')['object_poses'][0]
    reports = json.loads((root/'decoded/decode_report.json').read_text(encoding='utf-8'))
    metadata = {c['tag']: c for c in reports['clips']}
    dest = REPO/'src/main/resources/assets/destiny2mod/guardian_animations/emotes'
    dest.mkdir(parents=True, exist_ok=True)
    for name, tag in clips.items():
        poses = np.load(root/'decoded'/f'{tag}.npz')['object_poses']
        times = np.linspace(0, (metadata[tag]['frames']-1)*20/30, len(poses))
        # ModelParts are siblings: derive their pivots from the pelvis/waist,
        # not independent metre-space source translations.
        pivots = {'torso': np.array([0.,0,0]), 'head': np.array([0.,0,0]),
                  'leftArm': np.array([5.,2,0]), 'rightArm': np.array([-5.,2,0]),
                  'leftLeg': np.array([1.9,12,0]), 'rightLeg': np.array([-1.9,12,0])}
        def mapped(label):
            i=bone(label)
            return C @ Rotation.from_quat(poses[:,i,:4]).as_matrix() @ Rotation.from_quat(BONES[i]['rotation']).as_matrix().T @ C.T
        pelvis_r=mapped('b_pelvis'); chest_r=mapped('b_spine_3')
        # Ground-relative pelvis displacement adapted to the 12-pixel MC legs.
        unit=12/standing[bone('b_pelvis'),6]
        hip=(poses[:,bone('b_pelvis'),4:7]-standing[bone('b_pelvis'),4:7]) @ C.T * unit + [0,12,0]
        torso=hip-pelvis_r @ np.array([0.,12,0])
        waist=torso+pelvis_r @ np.array([0.,6,0])
        positions={'torso':torso,'head':waist+chest_r @ np.array([0.,-6,0])}
        for part in ('leftArm','rightArm'):
            positions[part]=waist+chest_r @ (pivots[part]-[0,6,0])
        for part in ('leftLeg','rightLeg'):
            positions[part]=hip+pelvis_r @ (pivots[part]-[0,12,0])
        rotations={'torso':pelvis_r,'head':mapped('b_head')}
        joints={'torso':pelvis_r.transpose(0,2,1) @ chest_r}
        def align(reference,direction):
            # Retain source twist while pointing local +Y down the actual segment.
            y=direction/np.linalg.norm(direction,axis=1)[:,None]
            x=reference[:,:,0]-y*np.sum(reference[:,:,0]*y,axis=1)[:,None]
            for k in range(len(x)):
                if np.linalg.norm(x[k])<1e-6:
                    x[k]=reference[k,:,2]-y[k]*np.dot(reference[k,:,2],y[k])
            x/=np.linalg.norm(x,axis=1)[:,None]
            return np.stack((x,y,np.cross(x,y)),axis=2)
        for part,(label,child_label) in ROLES.items():
            if not child_label: continue
            i=bone(label);j=bone(child_label)
            end=bone(label.replace('upperarm','hand').replace('thigh','foot'))
            upper=(poses[:,j,4:7]-poses[:,i,4:7]) @ C.T
            lower=(poses[:,end,4:7]-poses[:,j,4:7]) @ C.T
            rotations[part]=align(mapped(label),upper)
            lower_r=align(mapped(child_label),lower)
            joints[part]=rotations[part].transpose(0,2,1) @ lower_r
            # Exact lower-segment direction: no negated forward axis.
            assert np.max(abs((rotations[part] @ joints[part])[:,:,1]-lower/np.linalg.norm(lower,axis=1)[:,None]))<1e-6
        tracks={}
        def put(key,values): tracks[key]=np.round(np.column_stack((times,values)),7).tolist()
        for part in pivots:
            put(part+'.position',positions[part]-pivots[part])
            put(part+'.rotation',np.rad2deg(np.unwrap(Rotation.from_matrix(rotations[part]).as_euler('xyz'),axis=0)))
            if part in joints:
                joint=joints[part];put(part+'.joint_rotation',np.rad2deg(np.unwrap(Rotation.from_matrix(joint).as_euler('xyz'),axis=0)))
                direction=joint[:,:,1]
                bends=np.column_stack((np.rad2deg(np.unwrap(np.arctan2(direction[:,0],direction[:,2]))),np.rad2deg(np.arccos(np.clip(direction[:,1],-1,1))),np.zeros(len(times))))
                put(part+'.bend',bends)
        put('body.bend',np.zeros((len(times),3)))
        result = dict(length_ticks=int(np.ceil(times[-1])), space='blockbench_local_v2', blend_in_ticks=2, blend_out_ticks=0,
                      source_clip=tag, source_sha256=metadata[tag]['sha256'], description='Original Destiny 2 clip; Connected MC pelvis/waist retarget with source segment directions and exact joint rotations; no native IK.', tracks=tracks)
        # GuardianMotionClips uses this field for absolute pivot deltas.
        result['rig'] = 'blockbench_local_v2'
        (dest/f'{name}.json').write_text(json.dumps(result,separators=(',',':')),encoding='utf-8')
    print('Exported',len(clips),'original emote tracks; verified common 72-bone Guardian skeleton; native 72-control rig')

if __name__ == '__main__': main()
