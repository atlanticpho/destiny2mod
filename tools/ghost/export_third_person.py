"""Retarget the original third-person Ghost upper-arm pose and native hand attachment.

Minecraft locomotion remains responsible for torso/legs. Native ready/exit clips
are constant holds with teleport markers, not invented arm-raising animation.
"""
import hashlib
import json
import sys
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation as R

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT/'tools/mobility'))
sys.path.insert(0, str(ROOT/'tools/weapon_pipeline'))
from export_emote_tracks import bone, BONES, C
from decode_action_selectors import fnv, select

SOURCE = Path('E:/A1/ghost/third_person')
PLAYER = Path('E:/A1/mobility/sparrow/presentation/player')
read = lambda p: json.loads(p.read_text(encoding='utf-8-sig'))
sha = lambda p: hashlib.sha256(p.read_bytes()).hexdigest()

def matrix(p):
    m=np.eye(4);m[:3,:3]=R.from_quat(p[:4]).as_matrix()*p[7];m[:3,3]=p[4:7];return m

def export():
    actions=read(PLAYER/'all_selectors.json')
    resolved={x['hash64']:x['target'] for x in read(SOURCE/'resolved64.json')}
    decoded=read(SOURCE/'decoded/decode_report.json')
    metadata={x['tag']:x for x in decoded['clips']}
    idle_pose=np.load(SOURCE/'decoded/80A8A62E.npz')['object_poses'][0]
    skeleton=read(SOURCE/'first_person_skeleton.json')
    assert skeleton == BONES, 'Third-person rig differs from the verified Guardian skeleton'
    fp=Path('E:/A1/ghost/first_person')
    held=np.load(fp/'decoded/80A8A04F.npz')['object_poses'][-1]
    # Original Ghost root belongs to the left-hand attachment subtree (72 -> 23 -> 21).
    fp_bones=read(fp/'first_person_skeleton.json')
    assert fp_bones[72]['parent']==23 and fp_bones[23]['parent']==bone('b_l_hand')
    attachment=np.linalg.inv(matrix(held[bone('b_l_hand')]))@matrix(held[72])
    mesh_basis=np.array([[0,1,0],[0,0,1],[1,0,0.]])
    dest=ROOT/'src/main/resources/assets/destiny2mod/guardian_animations/ghost'
    dest.mkdir(parents=True,exist_ok=True)
    sockets={};reports=[]
    for name in ('ready','ghost_idle','ghost_exit'):
        action=next(a for a in actions if a['action_hash']==fnv(name))
        # This explicitly chooses the authored 'unspecified' posture leaf. No
        # claim that its zero mask implements the complete native selector.
        chosen=select(action,{0:'811C9DC5',1:fnv('unspecified'),3:fnv('ghost'),10:fnv('combat')})
        assert len(chosen['choices'])==1
        tag=resolved[chosen['choices'][0]['hash64']]
        poses=np.load(SOURCE/'decoded'/f'{tag}.npz')['object_poses']
        # The ready/exit assets write only root controls 0/1. Their inherited
        # controller rest is not an authored arm animation. Hold the explicitly
        # authored ghost_idle endpoint while using their source event duration.
        pose_tag=tag
        if name!='ghost_idle':
            poses=np.repeat(idle_pose[None,:,:],len(poses),axis=0)
            pose_tag='80A8A62E'
        duration=(metadata[tag]['frames']-1)*20/30
        times=np.linspace(0,duration,len(poses));tracks={}
        chest=bone('b_spine_3')
        neutral=C@R.from_quat(BONES[chest]['rotation']).as_matrix()@R.from_quat(poses[:,chest,:4]).as_matrix().transpose(0,2,1)
        def rotation(index,end):
            y=np.array(BONES[end]['position'])-BONES[index]['position'];y/=np.linalg.norm(y)
            x=np.array([0.,1.,0.]);x-=y*np.dot(x,y);x/=np.linalg.norm(x)
            basis=np.column_stack((x,y,np.cross(x,y)))
            return neutral@R.from_quat(poses[:,index,:4]).as_matrix()@R.from_quat(BONES[index]['rotation']).as_matrix().T@basis
        def put(key,values):tracks[key]=np.round(np.column_stack((times,values)),7).tolist()
        for side in ('l','r'):
            part='leftArm' if side=='l' else 'rightArm'
            upper,lower,wrist=[bone(f'b_{side}_{n}') for n in ('upperarm','forearm','hand')]
            u=rotation(upper,lower);l=rotation(lower,wrist)
            put(part+'.rotation',np.rad2deg(np.unwrap(R.from_matrix(u).as_euler('xyz'),axis=0)))
            put(part+'.joint_rotation',np.rad2deg(np.unwrap(R.from_matrix(u.transpose(0,2,1)@l).as_euler('xyz'),axis=0)))
            if side=='l':
                frames=[]
                for i,p in enumerate(poses):
                    native=matrix(p[wrist])@attachment
                    m=np.eye(4)
                    m[:3,:3]=l[i].T@neutral[i]@native[:3,:3]@mesh_basis.T
                    # Native hover offset retained; MC wrist is ten pixels below
                    # the shoulder and shares the four-pixel elbow with armor.
                    m[:3,3]=l[i].T@neutral[i]@(native[:3,3]-p[wrist,4:7])+[0,6/16,0]
                    q=R.from_matrix(m[:3,:3]).as_quat()
                    if frames and np.dot(q,frames[-1][0][:4])<0:q=-q
                    frames.append([np.r_[q,m[:3,3],1].tolist()])
                sockets[name]=dict(tag=tag,duration=duration/20,frames=frames)
        out=dest/(name+'.json')
        out.write_text(json.dumps(dict(length_ticks=int(np.ceil(duration)),rig='blockbench_local_v2',
            source_clip=pose_tag,source_sha256=metadata[pose_tag]['sha256'],timing_clip=tag,tracks=tracks),separators=(',',':'))+'\n',encoding='utf8')
        reports.append(dict(action=name,selection=chosen,clip=tag,pose_clip=pose_tag,decode=metadata[tag],output_sha256=sha(out)))
    socket_path=ROOT/'src/main/resources/assets/destiny2mod/animations/ghost/third_person.json'
    socket_path.write_text(json.dumps(dict(clips=sockets),separators=(',',':'))+'\n',encoding='utf8')
    report=dict(selector='80C2FF9C',bank='80C2FF98',skeleton='80C3ABDE',control='80C3AC72',
        clips=reports,decoder={k:v for k,v in decoded.items() if k not in ('clips','failures')},
        attachment_source='80A8A04F endpoint, inverse(left_hand) * Ghost root',
        attachment_source_sha256=sha(fp/'raw/80A8A04F.bin'),socket_sha256=sha(socket_path),
        adapters=['Original upper-arm/forearm rotations relative to chest; MC torso and walking legs remain live.',
            'MC arm lengths and 4-pixel elbow; source hover offset/orientation, no new Ghost geometry.',
            'MC two-tick weight transition; original teleport event dispatch still unresolved.'],
        native_full_body_graph=False,native_ik=False)
    (ROOT/'docs/ghost/third_person_manifest.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print('Exported 3 native third-person upper-body clips and original hand attachment')

if __name__=='__main__':export()
