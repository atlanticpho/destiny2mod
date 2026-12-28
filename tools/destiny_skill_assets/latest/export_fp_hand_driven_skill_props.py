"""Export source-Hand-driven MC grips for the three held FP skill props.

The old generic weapon contact counter-rotates against the casting hand. Its
world orientation is NOT a verified skill-prop attachment. This adapter retains
the source skeleton's static Hand->contact->marker bind, then drives that frame
with the independently admitted Hand rotation. It does not invent a spin or
claim recovery of original skill-prop dispatch/additive animation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
from pathlib import Path
import shutil
import sys

sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
import numpy as np
from scipy.spatial.transform import Rotation
from retarget_native_melee_fp import E
from retarget_current_marksman_tp_candidate import C

ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
BATCH=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/held_grip_camera_20261012')
MARKERS=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/sockets/run1/locator_source_evidence.json')
DRIVER='source_hand_bind_grip_MC_adapter'


def read(path):return json.loads(path.read_bytes())
def save(path,value):path.write_text(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf-8')
def ref(path):
    data=path.read_bytes()
    return dict(path=str(path.resolve()),bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
def checked(reference):
    path=_project_path(Path(reference['path']));assert ref(path)==reference,'Pinned input changed: '+str(path);return path
def lower(rows):return Rotation.from_quat(rows[:,4:8]).as_matrix()@Rotation.from_quat(rows[:,8:12]).as_matrix()
def extent(rotation):return float(np.rad2deg(Rotation.from_matrix(rotation[0].T@rotation).magnitude()).max())


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--conversion',type=Path,default=BATCH/'anatomical_retarget_run1/melee/output_index.json')
    ap.add_argument('--markers',type=Path,default=MARKERS)
    ap.add_argument('--out',type=Path,required=True)
    args=ap.parse_args();out=args.out.resolve();out.mkdir(parents=True,exist_ok=False)
    (out/'curves').mkdir();(out/'source_tools').mkdir()
    shutil.copy2(__file__,out/'source_tools'/_project_path(Path(__file__)).name)
    conversion=read(args.conversion);markers=read(args.markers)
    registry_path=ASSETS/'guardian_skill_meshes.json';registry=read(registry_path)
    grips_path=ASSETS/'guardian_skill_grip_adapters.json';grips=read(grips_path)
    entries=[]
    for tag in ('80A8A5B3','80A8A5B6','80A8A5C3'):
        row,=[r for r in conversion['clips'] if r['tag']==tag]
        clip_path=checked(row['runtime']);clip=read(clip_path)
        name='fp/'+row['name'];binding,=[b for b in registry['bindings'] if b['view']=='fp' and b['body_clip']==name]
        grip,=[g for g in grips['bindings'] if g['key']['view']=='fp' and g['key']['body_clip']==name]
        assert binding['hand']==grip['key']['hand']=='right'
        marker=markers['markers'][binding['locator']];local=np.array(marker['local_xyzw_xyz_scale'])
        with np.load(checked(row['primary'])) as source:
            bind=source['source_bind'].astype(float);poses=source['conditional_object_poses'].astype(float)
            names={f'{int(h):08X}':i for i,h in enumerate(source['name_hashes'])}
            wrist=names[marker['wrist_hash']];contact=marker['parent_node']
            controls={int(t):i for i,t in enumerate(source['descriptor_output_targets'])}
            assert source['selected_primary_presence_scale_rotation_translation'][:,controls[wrist]].all()
            assert int(source['parents'][contact])==wrist
            assert names[marker['parent_hash']]==contact and abs(local[7]-1)<2e-5
            times=source['times_source_frames'].astype(float)*20/30
        hand_bind=Rotation.from_quat(bind[wrist,:4]).as_matrix()
        contact_bind=Rotation.from_quat(bind[contact,:4]).as_matrix()
        marker_r=Rotation.from_quat(local[:4]).as_matrix()
        local_bind=hand_bind.T@contact_bind@marker_r
        source_hand=Rotation.from_quat(poses[:,wrist,:4]).as_matrix()
        desired_world=E@source_hand@local_bind@C.T
        rows=np.array(clip['segment_frames']['rightArm'],float)
        assert rows.shape[1]==18 and np.allclose(rows[:,0],times,atol=1e-8)
        lower_r=lower(rows);wrist_r=Rotation.from_quat(rows[:,14:18]).as_matrix()
        relative=lower_r.transpose(0,2,1)@desired_world
        hand_world=lower_r@wrist_r
        hand_relative=hand_world.transpose(0,2,1)@desired_world
        residual=float(np.max(np.abs(hand_relative-hand_relative[0])))
        assert residual<1e-6,'Grip must be static in the admitted Hand frame'
        assert np.allclose(np.linalg.det(relative),1,atol=1e-7)
        q=Rotation.from_matrix(relative).as_quat()
        for i in range(1,len(q)):
            if np.dot(q[i-1],q[i])<0:q[i]*=-1
        palm=(wrist_r@np.column_stack((times*0,rows[:,13]/64,times*0))[...,None])[...,0]
        old_socket_path=ASSETS/binding['socket_curve'].split(':',1)[1];old_socket=read(old_socket_path)
        curve=copy.deepcopy(old_socket)
        curve.update(frames=np.column_stack((times,palm,q)).tolist(),body_resource=ref(clip_path),
            source_anchor_kind=DRIVER,rotation_driver=DRIVER,
            runtime_length_contract=dict(storage='actual_MC_palm_offset_blocks',reader='NativeSkillMeshAssets.curve',conversion='none_MC_palm_is_not_source_geometry',original_mesh_and_grip_use_NativeSkillMetric=True),
            MC_adapter='Admitted independent FP Hand(t) with static source-bind Hand->contact->common marker frame; proper rotations throughout. Position is the target MC palm.',
            native_prop_rotation_recovered=False,native_FP_prop_attachment_verified=False,
            native_mesh_attachment_confirmed=False,native_held_prop_selection_verified=False,
            source_hand_rotation_admitted=True,source_primary=row['primary'],
            static_bind_hand_to_contact_to_marker=local_bind.tolist(),
            original_generic_contact_animation_consumed=False,
            original_prop_independent_spin_recovered=False,game_verified=False)
        curve.pop('MC_hand_upgrade',None)
        diagnostics=dict(source_hand_node=wrist,source_contact_node=contact,
            source_hand_bind_xyzw=bind[wrist,:4].tolist(),source_contact_bind_xyzw=bind[contact,:4].tolist(),
            hand_to_prop_world_relative_max_abs_difference=residual,
            old_contact_world_rotation_extent_degrees=extent(E@Rotation.from_quat(poses[:,contact,:4]).as_matrix()@marker_r@C.T),
            new_prop_world_rotation_extent_degrees=extent(desired_world),
            source_hand_world_rotation_extent_degrees=extent(hand_world),
            camera_proper_basis_determinant=float(np.linalg.det(E)),mesh_proper_basis_determinant=float(np.linalg.det(C)))
        assert abs(diagnostics['new_prop_world_rotation_extent_degrees']-diagnostics['source_hand_world_rotation_extent_degrees'])<1e-5
        curve['rotation_adapter_evidence']=diagnostics
        path=out/'curves'/(row['name']+'_hand_grip_v4.json');save(path,curve)
        entries.append(dict(body_clip=name,hand='right',inventory_hash=grip['key']['inventory_hash'],
            curve=ref(path),evidence=[ref(args.conversion),row['primary'],ref(args.markers),ref(registry_path),ref(grips_path)],
            rotation_driver=DRIVER,driver=DRIVER,native_prop_rotation_recovered=False,
            native_FP_prop_attachment_verified=False,diagnostics=diagnostics))
    index=out/'override_index.json'
    save(index,dict(schema=1,status='native_fp_prop_rotation_overrides',source_version=conversion['source_version'],
        tool=ref(_project_path(Path(__file__))),executed_tool=ref(out/'source_tools'/_project_path(Path(__file__)).name),bindings=entries,
        source_hand_rotation_recovered=True,native_prop_rotation_recovered=False,
        native_FP_prop_attachment_verified=False,live_assets_modified=False,
        shield_policy='Existing MC forearm mount follows the articulated lower arm, independent of wrist socket; no palm grip override.',
        limitations=['Original final skill-prop attachment, auxiliary mixing and independent spin are not recovered.',
            'MC source-bind static grip replaces generic weapon-contact counterrotation; original surfaces and source Hand curves are unchanged.',
            'Original visibility/event dispatch is not recovered; existing server release handling remains authoritative.']))
    print(json.dumps(dict(index=str(index),hand_driven_props=len(entries),native_prop_rotation_recovered=False)))


if __name__=='__main__':main()
