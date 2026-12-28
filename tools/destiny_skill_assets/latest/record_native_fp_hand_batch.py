"""Freeze the current FP hand implementation and bounded, failed visual batch.

No decoder, client launch, synthetic screenshot or acceptance promotion.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
import numpy as np
from collect_named_melee_actions import ref,save

BATCH=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/held_grip_camera_20261012')
ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod')


def read(path):return json.loads(path.read_text(encoding='utf-8-sig'))
def need(value,message):
    if not value:raise ValueError(message)
def resource(value):
    need(value.startswith('destiny2mod:')and'..'not in value,'Unexpected asset')
    return ASSETS/value.split(':',1)[1]


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    a=ap.parse_args();a.out.mkdir(parents=True,exist_ok=False)
    files=[ASSETS/name for name in ('guardian_fp_camera.json','guardian_fp_profiles.json','guardian_skill_meshes.json',
        'guardian_skill_grip_adapters.json','guardian_skill_shield_mounts.json')]
    source=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client')
    files += [source/name for name in ('animation/NativeGuardianFPAssets.java','render/NativeSkillMeshRenderer.java',
        'render/armor/NativeGuardianFPGeometry.java','render/armor/NativeGuardianFirstPersonRenderer.java')]
    checks=[]
    for folder in ('melee','grenade'):
        index_path=BATCH/'hand_retarget_run2'/folder/'output_index.json';index=read(index_path);files.append(index_path)
        bb=_project_path(Path(index['blockbench']['path']));need(ref(bb)==index['blockbench'],'Changed new BB');files.append(bb)
        for row in index['clips']:
            generated=_project_path(Path(row['runtime']['path']));live=ASSETS/'guardian_animations/fp'/generated.name
            old=BATCH/'hand_stage_run2/previous/guardian_animations/fp'/generated.name
            need(ref(generated)==row['runtime']and generated.read_bytes()==live.read_bytes(),'Generated/live runtime differs')
            new_data=read(live);old_data=read(old);need(new_data['source_primary_sha256']==old_data['source_primary_sha256'],'Source identity differs')
            primary=_project_path(Path(row['primary']['path']));need(ref(primary)==row['primary'],'Original primary changed')
            for side in ('leftArm','rightArm'):
                new=np.array(new_data['segment_frames'][side]);prior=np.array(old_data['segment_frames'][side])
                need(new.shape==(len(prior),18)and np.max(np.abs(new[:,:14]-prior))<1e-8,'Previous shoulder/elbow/wrist changed')
            checks.append(dict(source_clip=row['tag'],original_primary=row['primary'],live=ref(live),previous=ref(old),
                shoulder_elbow_wrist_first14_columns_unchanged=True))
            files.append(live)
    need(len(checks)==12,'Incomplete installed hand batch')
    registry=read(ASSETS/'guardian_skill_meshes.json');need(len(registry['bindings'])==31,'Current held count differs')
    for row in registry['bindings']:
        for field,pin in [('mesh','mesh_sha256'),('texture','texture_sha256'),('socket_curve','socket_sha256')]:
            need(ref(resource(row[field]))['sha256']==row[pin],'Changed held pin '+pin)
        body=ASSETS/'guardian_animations'/(row['body_clip']+'.json')
        need(ref(body)['sha256']==row['body_sha256'],'Changed body pin')
        if row['view']=='fp':
            curve_path=resource(row['socket_curve']);curve=read(curve_path)
            old_curve=_project_path(Path(curve['MC_hand_upgrade']['previous_socket']['path']))
            need(ref(old_curve)==curve['MC_hand_upgrade']['previous_socket'],'Original socket changed')
            need(curve['frames']==read(old_curve)['frames'],'Original FP socket keys changed')
            need(curve['body_resource']['sha256']==row['body_sha256'],'FP curve body mismatch')
            files.append(curve_path)
    receipt_path=BATCH/'client_hand_batch_run1/receipt.json';receipt=read(receipt_path)
    need(receipt['case_count']==17 and len(receipt['captures'])==51 and not receipt['gaps'],'Incomplete actual batch')
    review_path=BATCH/'client_hand_review_run1/receipt_check.json'
    anatomy=BATCH/'fp_retarget_audit_run1/source_palmar_dorsal_audit.json'
    target=BATCH/'client_hand_review_run1/hand_semantics/original_hand_semantics_and_wrist_components.json'
    for p in (anatomy,target,review_path,BATCH/'compile_after_hand_anatomy.log',_project_path(ROOT/'docs/NATIVE_FP_HAND_BINDING_2026-10-12.md')):
        files.append(p)
    snapshots=[]
    for i,p in enumerate(dict.fromkeys(files)):
        # Keep the destination below Windows MAX_PATH; the exact original
        # absolute path remains in the manifest rather than repeated in dirs.
        dst=a.out/'source_snapshot'/f'{i:03d}-{p.name}';dst.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,dst)
        snapshots.append(dict(source=ref(p),snapshot=ref(dst)))
    staging=read(BATCH/'hand_stage_run2/installation.json');audit=staging['previous_audit']
    report=dict(schema=1,status='FP_hand_bound_palm_basis_corrected_visual_incomplete',index_is_acceptance=False,
        tool=ref(_project_path(Path(__file__))),source_snapshot=snapshots,source_runtime_checks=checks,
        held_binding_count=31,independent_FP_clips=12,independent_FP_actions=14,
        anatomy=dict(source=ref(anatomy),target=ref(target),geometry_yaw_degrees=dict(right=90,left=-90),
            source_wrist_or_prop_rotation_changed_by_geometry_yaw=False,geometry_yaw_actual_client_reviewed=False),
        actual_client=dict(receipt=ref(receipt_path),review=ref(review_path),cases=17,captures=51,gaps=receipt['gaps'],
            screenshot_sha256=[ref(p)for p in sorted((BATCH/'client_hand_batch_run1').glob('*.png'))],
            captured_before_geometry_palm_quarter_turn=True,visual_pass=False,camera_pass=False,
            near_cut_findings=9,source_FP_clips_captured=12,unarmored_prop_cases=4,previous_missing_Sentinel_captured=True),
        current_camera_depth_blocks=read(ASSETS/'guardian_fp_camera.json')['depth_blocks'],
        historical_staging_audit=dict(recorded=audit,current=ref(_project_path(Path(audit['path']))),
            matches_original_record=ref(_project_path(Path(audit['path'])))['sha256']==audit['sha256'],
            original_audit_bytes_available=False,old_runtime_backups_preserved=True,
            present_source_recheck='This fresh record compares twelve preserved old runtimes, installed/new outputs and original NPZ pins; the old receipt is not edited.'),
        compiled=ref(BATCH/'compile_after_hand_anatomy.log'),packaged=False,installed_to_user_game=False,
        native_dynamic_camera_verified=False,complete_native_composition_verified=False,
        multiplayer_acceptance=False,full_skill_acceptance=False,four_element_system_complete=False,
        original_artist_projects_or_mesh_or_primary_modified=False)
    save(a.out/'integration_record.json',report);print(json.dumps(ref(a.out/'integration_record.json')))


if __name__=='__main__':main()
