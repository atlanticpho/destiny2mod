"""Archive this character-action source snapshot without building or replaying poses."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import datetime
import json
from pathlib import Path
import shutil
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.dont_write_bytecode=True
sys.path.insert(0,str(_project_path(Path(__file__)).parent))
from collect_named_melee_actions import ref,save


def need(condition,message):
    if not condition:raise ValueError(message)


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    body_receipt=EV/'native_body_targets_20261012/runtime_source_integration_20261012.json'
    socket_path=EV/'native_body_socket_20261012/converted_run1/output_index.json'
    pose_root=EV/'native_body_pose_bank_20261012'
    fp_root=EV/'native_fp_base_20261012'
    body=json.loads(body_receipt.read_bytes());socket=json.loads(socket_path.read_bytes())
    first=json.loads((pose_root/'converted_run1/output_index.json').read_bytes())
    retry=json.loads((pose_root/'converted_empty_view_run1/output_index.json').read_bytes())
    mc=json.loads((pose_root/'mc_targets_run1/output_index.json').read_bytes())
    fp=json.loads((fp_root/'converted_mc_run2/output_index.json').read_bytes())
    decoded_fp=json.loads((fp_root/'decoded_run1/output_index.json').read_bytes())
    need({r['tag']for r in first['clips']}.isdisjoint({r['tag']for r in retry['clips']}),'Pose retry overlaps successes')
    need({r['tag']for r in first['failures']}=={r['tag']for r in retry['clips']} and not retry['failures'] and not mc['failures'],'Pose retry/constraints incomplete')
    # Pin the actual first-pass implementation rather than today's edited path.
    old_prefixes=list((EV/'native_body_targets_20261012/tool_sources').rglob('current_full_weight_prefix.py'))
    old_prefix=next((p for p in old_prefixes if ref(p)['sha256']==first['prefix']['sha256']),None)
    need(old_prefix is not None,'First-pass original prefix snapshot missing')
    need(ref(retry['prefix']['path'])==retry['prefix'],'Retry prefix changed since execution')
    prefix_archive=out/'decoder_prefixes';prefix_archive.mkdir()
    shutil.copy2(old_prefix,prefix_archive/'first_pass_prefix.py')
    shutil.copy2(retry['prefix']['path'],prefix_archive/'empty_dynamic_view_retry_prefix.py')
    java_root=_project_path(Path('src/main/java/com/atlanticpho/destiny2mod'))
    java=[java_root/p for p in ('client/animation/NativeGuardianBodySockets.java','client/animation/NativeGuardianGroundPose.java',
        'client/animation/NativeGuardianAirPose.java','client/mobility/EmotePose.java','client/event/ClientEvent.java',
        'client/renderer/item/GunItemRenderer.java')]
    python=[_project_path(Path('tools/destiny_skill_assets/latest'))/p for p in ('collect_native_body_pose_bank.py','convert_native_locomotion.py',
        'current_full_weight_prefix.py','trace_action_graph.py','retarget_native_body_targets.py','export_native_body_sockets.py',
        'collect_native_fp_base.py','decode_native_melee_fp.py','retarget_native_melee_fp.py','record_native_body_holding_progress.py')]
    archived=[]
    for relative in java+python:
        p=_project_path(ROOT/relative);target=out/'tool_sources'/relative;target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,target)
        archived.append(dict(source=ref(p),archive=ref(target)))
    assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
    ground=json.loads((assets/'guardian_ground_profiles.json').read_bytes());air=json.loads((assets/'guardian_airborne_profiles.json').read_bytes())
    active={c['clip']for p in ground['profiles'] for c in [p['standing']]+[r for m in p['motion_sets']for r in m['cycles']]+p['turns']}
    active|={r['clip']for p in air['profiles']for r in p['actions'].values()}
    manifest=json.loads(_project_path(Path(socket['contract']['path'])).read_bytes());bound={r['body_clip']for r in manifest['bindings']}
    need(active<=bound,'Active body lacks a converted locator')
    document=_project_path(ROOT/'docs/NATIVE_BODY_HOLDING_PROGRESS_2026-10-12.md')
    report=dict(status='character_actions_and_holding_in_progress',updated_utc=datetime.datetime.now(datetime.timezone.utc).isoformat(),
        source_version=body['source_version'],previous_character_receipt=ref(body_receipt),documentation=ref(document),
        pose_bank=dict(references=ref(pose_root/'reference_index.json'),first_pass=ref(pose_root/'converted_run1/output_index.json'),
            first_pass_prefix_archive=ref(prefix_archive/'first_pass_prefix.py'),empty_view_retry=ref(pose_root/'converted_empty_view_run1/output_index.json'),
            retry_prefix_archive=ref(prefix_archive/'empty_dynamic_view_retry_prefix.py'),MC_constraints=ref(pose_root/'mc_targets_run1/output_index.json'),
            extracted=42,conditional_primary=len(first['clips'])+len(retry['clips']),full72=first['full_primary_clips']+retry['full_primary_clips'],
            MC_constraint_clips=len(mc['clips']),runtime_state_bound=0,group_semantics_confirmed=False),
        TP_named_weapon_locator=dict(conversion=ref(socket_path),source_evidence=socket['source_evidence'],converted=len(socket['clips']),
            binding_contract=socket['contract'],source_wired_active_body_clips=len(active),unbound_body_clips=len(bound-active),
            installed=socket['installed'],full_native_IK_recovered=False,native_holding_complete=False),
        independent_FP_base=dict(references=ref(fp_root/'collected_run1/reference_index.json'),decoded=ref(fp_root/'decoded_run1/output_index.json'),
            conversion=ref(fp_root/'converted_mc_run2/output_index.json'),blockbench=fp['blockbench'],extracted=15,conditional_primary=len(decoded_fp['clips']),
            converted=fp['converted'],source_primary_counts=[r['accepted_primary_counts']for r in decoded_fp['clips']],
            undecoded=decoded_fp['failures'],runtime_state_bound=0,installed=0,inventory_scope=[2990047042],weapon_export_backend_globally_enabled=False),
        latest_body_Blockbench=socket['blockbench'],Blockbench_animations=socket['animations'],archived_source=archived,
        coverage_matrix=ref(EV/'coverage.md'),coverage_rows=ref(EV/'coverage.json'),character_actions_complete=False,
        independent_FP_melee_source_wiring_unchanged=10,skill_body_source_wiring_unchanged=True,skill_event_timing_changed=False,
        gameplay_damage_energy_server_position_changed=False,pulse_research_modified=False,
        additional_syntax_check_run=False,prior_syntax_receipt_is_historical=True,compiled=False,packaged=False,deployed=False,
        Blockbench_replayed=False,game_verified=False,multiplayer_verified=False,
        next_order=['Bind independent FP base to its owned weapon selection/clock and common arm/weapon drawing without calibrating to old MOD holding.',
            'Continue independently identified character state branches; preserve unbound/composition1 gaps without substituting other clips.',
            'Continue remaining native skill animations after character base/holding; no ammo-consumer prerequisite.',
            'After the full action batch, perform one unified compile/package and real localFP/localTP/tracked-player validation.'])
    report_path=out/'progress.json';save(report_path,report)
    for name in ('current_work_index.json','active_sample.json'):
        path=EV/name;shutil.copy2(path,out/('previous_'+name));d=json.loads(path.read_bytes())
        d['native_character_holding_followup_20261012']=ref(report_path)
        d['latest_native_body_research_blockbench']=socket['blockbench']
        d['latest_native_FP_base_candidate_blockbench']=fp['blockbench']
        d['character_actions_complete']=False
        if name=='current_work_index.json':d['task_status']=report['status'];d['next_order']=report['next_order']
        else:d['active_work']='Native character holding and independent FP base, then remaining native skill animations.';d['batch_next_order']=report['next_order']
        path.write_text(json.dumps(d,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf8')
    print(json.dumps(dict(report=str(report_path),body_animations=socket['animations'],source_wired_locator_clips=len(active),
        unbound_locator_clips=len(bound-active),pose_bank_primary=report['pose_bank']['conditional_primary'],FP_base=fp['converted'])))


if __name__=='__main__':main()
