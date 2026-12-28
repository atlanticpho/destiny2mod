"""Independently attach confirmed original skill meshes to accepted FP contacts.

The common actor marker is an explicit MC frame adapter, as is the existing
common-actor FP camera default. It is not claimed to be owned by the FP actor.
No TP curve/pose, MOD holding calibration, decoder or animation replay is used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import json
import shutil
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
import numpy as np
from scipy.spatial.transform import Rotation
from collect_named_melee_actions import EV,ref,save
from retarget_native_melee_fp import E
from retarget_current_marksman_tp_candidate import C,require


def checked(r):
    p=_project_path(Path(r['path']));require(ref(p)==r,'Source fingerprint changed');return p


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--locator-evidence',type=Path,required=True);ap.add_argument('--actions',default='61,62',help='Confirmed mesh-bearing independent FP actions: 59,61,62,63')
    a=ap.parse_args();actions=[int(v) for v in a.actions.split(',')];require(len(set(actions))==len(actions)and set(actions)<=set((59,61,62,63)),'Unsupported or duplicate FP action')
    out=a.out.resolve();out.mkdir(parents=True,exist_ok=False);(out/'curves').mkdir()
    assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod');registry=assets/'guardian_skill_meshes.json';data=json.loads(registry.read_bytes());shutil.copy2(registry,out/'previous_registry.json')
    decoded_path=EV/'native_melee_fp_20261012/decoded_run2/output_index.json';decoded=json.loads(decoded_path.read_bytes())
    profiles_path=assets/'guardian_fp_profiles.json';profiles=json.loads(profiles_path.read_bytes())['profiles']
    evidence=json.loads(a.locator_evidence.read_bytes());entries=[]
    for action in actions:
        tp_clip={59:'native_245048_shield_throw_abca',61:'native_245048_weighted_knife_ab51',62:'native_245048_knife_trick_ab11',63:'native_245048_throwing_hammer_ab1d'}[action]
        template,=[b for b in data['bindings']if b['view']=='tp'and b['body_clip']==tp_clip]
        locator=template['locator'];hand=template['hand'];marker=evidence['markers'][locator];local=np.array(marker['local_xyzw_xyz_scale'])
        require(marker['hand']==hand and abs(local[7]-1)<2e-5,'Unsupported common marker hand/scale')
        profile,=[p for p in profiles if p['action']==action];body_path=assets/'guardian_animations'/(profile['clip']+'.json');runtime=json.loads(body_path.read_bytes())
        row,=[r for r in decoded['clips']if r['tag']==profile['source_clip']];z=np.load(checked(row['primary']))
        require(runtime['source_primary_sha256']==row['primary']['sha256']and runtime['target_view']=='fp'and runtime['source_view']=='inventory_owned_first_person','Independent FP ownership differs')
        names={f'{int(h):08X}':i for i,h in enumerate(z['name_hashes'])};controls={int(t):i for i,t in enumerate(z['descriptor_output_targets'])}
        wrist=names[marker['wrist_hash']];contact=marker['parent_node'];contact_hash=f'{int(z["name_hashes"][contact]):08X}'
        require(marker['parent_hash']is None or names[marker['parent_hash']]==contact,'Common marker parent differs from FP contact')
        require(z['selected_primary_presence_scale_rotation_translation'][:,[controls[wrist],controls[contact]]].all(),'FP contact or wrist control unaccepted')
        poses=z['conditional_object_poses'].astype(float);times=z['times_source_frames'].astype(float)*20/30
        require(np.allclose(poses[:,[wrist,contact],7],1,rtol=0,atol=2e-5),'Scaled FP wrist/contact needs an explicit mesh scale adapter')
        segments=np.array(runtime['segment_frames'][hand+'Arm']);require(np.allclose(segments[:,0],times,rtol=0,atol=1e-7),'Independent FP clock differs')
        lower=Rotation.from_quat(segments[:,4:8]).as_matrix()@Rotation.from_quat(segments[:,8:12]).as_matrix()
        source_r=Rotation.from_quat(poses[:,contact,:4]).as_matrix();socket_r=source_r@Rotation.from_quat(local[:4]).as_matrix()
        socket_p=poses[:,contact,4:7]+(source_r@local[4:7,None])[...,0]
        relative_r=lower.transpose(0,2,1)@E@socket_r@C.T
        relative_p=(lower.transpose(0,2,1)@((socket_p-poses[:,wrist,4:7])@E.T)[...,None])[...,0]
        err=float(np.abs(lower@relative_r-E@socket_r@C.T).max());require(err<1e-6,'FP socket frame equation differs')
        q=Rotation.from_matrix(relative_r).as_quat()
        for i in range(1,len(q)):
            if np.dot(q[i-1],q[i])<0:q[i]*=-1
        frames=np.column_stack((times,relative_p,q));require(np.isfinite(frames).all(),'Invalid independent FP socket')
        name=_project_path(Path(profile['clip'])).name+'_'+locator;curve_path=out/'curves'/(name+'.json')
        source=dict(schema=1,space='MC_wrist_relative_blocks',source_end_ticks=float(times[-1]),frames=frames.tolist(),
            source_version=decoded['source_version'],target_view='fp',body_clip=profile['clip'],body_resource=ref(body_path),
            hand=hand,locator=locator,source_anchor_kind='accepted_inventory_FP_contact_with_common_actor_marker',
            runtime_length_contract=dict(storage='source_wrist_relative_lengths',reader='NativeSkillMeshAssets.curve',conversion='NativeSkillMetric.blocks(source_offset)',MC_forearm_not_scaled=True),
            source_primary=row['primary'],independent_FP_route=row['route'],common_actor_marker=ref(a.locator_evidence),
            source_wrist_hash=marker['wrist_hash'],source_contact_hash=contact_hash,source_FP_contact_and_wrist_accepted=True,
            source_to_FP_camera_basis=E.tolist(),source_to_mesh_basis=C.tolist(),
            MC_adapter='Independent FP contact transform relative to actual constrained FP forearm/wrist; common marker local frame, not FP-owned marker dispatch.',
            native_FP_actor_locator_owner_verified=False,native_mesh_attachment_confirmed=False,native_IK_recovered=False,game_verified=False)
        save(curve_path,source);target=assets/'skill_meshes/sockets'/curve_path.name;target.parent.mkdir(parents=True,exist_ok=True)
        require(not target.exists()or ref(target)['sha256']==ref(curve_path)['sha256'],'Refuse changed FP curve');shutil.copy2(curve_path,target)
        tp_body=json.loads((assets/'guardian_animations'/(tp_clip+'.json')).read_bytes())
        require(tp_body['inventory_hash']==row['route']['inventory_hash'],'FP/TP original prop item differs')
        binding=copy.deepcopy(template);binding.update(view='fp',action=action,body_clip=profile['clip'],body_sha256=ref(body_path)['sha256'],
            socket_curve='destiny2mod:skill_meshes/sockets/'+curve_path.name,socket_sha256=ref(target)['sha256'],hand=hand,locator=locator,
            visible_start_ticks=0,visible_end_ticks=float(times[-1]),attachment_policy='MC_slot_using_native_locator_and_source_mesh_frame',
            MC_assignment='Original same-skill mesh/source frame at independently decoded inventory FP contact; common body marker is a declared MC frame adapter. Not a TP curve or current MOD holding pose.',
            native_FP_actor_locator_owner_verified=False,native_locator_selection_verified=False,source_anchor_kind=source['source_anchor_kind'])
        binding['source_role']='original_same_skill_mesh_at_independent_FP_contact_MC_adapter'
        binding['source_role_before_independent_FP_adapter']=template['source_role']
        binding['source_evidence']['socket']=ref(curve_path)
        binding['source_evidence']['independent_FP_contact_adapter']=dict(decoded=ref(decoded_path),profile_contract=ref(profiles_path),primary=row['primary'],curve=ref(curve_path),common_actor_marker=ref(a.locator_evidence))
        old=[b for b in data['bindings']if b['view']=='fp'and b.get('action')==action];require(not old or old==[binding],'Existing FP attachment differs')
        if not old:data['bindings'].append(binding)
        entries.append(dict(action=action,source_clip=profile['source_clip'],body=ref(body_path),primary=row['primary'],curve=ref(target),orientation_equation_max_error=err,source_wrist_node=wrist,source_contact_node=contact))
    registry.write_text(json.dumps(data,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf-8')
    save(out/'publication_index.json',dict(tool=ref(__file__),source_version=decoded['source_version'],registry=ref(registry),bindings=entries,
        new_FP_mesh_bindings=len(entries),native_decoders_rerun=False,TP_curves_reused=False,body_resources_changed=False,
        native_FP_held_dispatch_verified=False,compiled=False,packaged=False,first_person_game_verified=False,multiplayer_verified=False))
    print(json.dumps(dict(FP_bindings=len(entries),total_bindings=len(data['bindings']),registry=str(registry))))


if __name__=='__main__':main()
