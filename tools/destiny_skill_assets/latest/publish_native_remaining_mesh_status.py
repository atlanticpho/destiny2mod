"""Publish current animation/mesh status without upgrading gameplay or game QA.

Preserves prior receipts and snapshots coverage/index inputs before changing
current pointers. Exact original item evidence, not resource names, joins props.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
BASE = EV / 'remaining_actions_mesh_20261012'
ASSETS = _project_path(ROOT / 'src/main/resources/assets/destiny2mod')


def read(path):
    return json.loads(path.read_bytes())


def ref(path):
    data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def save(path, data):
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2, allow_nan=False) + '\n', encoding='utf8')


def original(receipt):
    path = _project_path(Path(receipt['path']))
    if ref(path) != receipt:
        raise ValueError('Original evidence changed: ' + str(path))
    return read(path)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    parser.add_argument('--compile-log', type=Path, required=True)
    parser.add_argument('--resources-log', type=Path, required=True)
    args = parser.parse_args()
    for path in (args.compile_log, args.resources_log):
        if 'BUILD SUCCESSFUL' not in path.read_text(encoding='utf8', errors='replace'):
            raise ValueError('No successful batch task in ' + str(path))
    out = args.out.resolve()
    out.mkdir(parents=True, exist_ok=False)
    files = [EV / name for name in ('coverage.json', 'coverage.md', 'current_work_index.json', 'active_sample.json')]
    for path in files:
        (out / ('previous_' + path.name)).write_bytes(path.read_bytes())
    coverage = read(EV / 'coverage.json')
    registry = read(ASSETS / 'guardian_skill_meshes.json')
    hold_registry = ASSETS / 'guardian_skill_mesh_adapters.json'
    hold_rows = read(hold_registry)['bindings'] if hold_registry.exists() else []
    groups = {}
    for row in registry['bindings']:
        evidence = original(row['source_evidence']['item_prop'])
        inventory = evidence['inventory_hash']
        if not evidence['configured_item_to_prop_resource_confirmed']:
            raise ValueError('Unconfirmed original item to prop binding')
        groups.setdefault(inventory, []).append(row)
    for row in coverage:
        if row['inventory_hash'] not in groups:
            continue
        bindings = groups[row['inventory_hash']]
        row['native_prop_mesh_20261012'] = dict(
            registry=ref(ASSETS / 'guardian_skill_meshes.json'), source_version=registry['source_version'],
            original_mesh_extracted=True, coordinate_converted=True, source_wired=True,
            TP_bindings=sum(b['view'] == 'tp' for b in bindings),
            independent_FP_bindings=sum(b['view'] == 'fp' for b in bindings),
            bindings=[{key: b[key] for key in ('view', 'body_clip', 'hand', 'mesh', 'texture',
                        'socket_curve', 'source_role', 'source_frame_kind')} for b in bindings],
            native_locator_dispatch_verified=False, native_visibility_timing_verified=False,
            native_material_complete=False, full_native_skill_complete=False,
            compiled=True, game_verified=False, multiplayer_verified=False)
        # Separate original FP decoding status from historic TP-only prose.
        if any(b['view'] == 'fp' for b in bindings):
            row['mc_adaptation']['camera'] = 'Independent inventory-owned FP arm clips and separately retargeted FP prop sockets; live camera/projection unverified'
        row.setdefault('gap_before_native_prop_mesh_20261012', row.get('gap'))
        row['gap'] = ('本轮原版条件身体动作与道具mesh已源码接入；'
                      + ('独立FP双臂及独立FP握点已源码接入，实时相机/投影与IK仍缺；' if any(b['view'] == 'fp' for b in bindings)
                         else '独立FP道具握点未接入；')
                      + '原版阶段选择、显隐/释放事件、完整材质与持续阶段仍有限定，玩法/能量/伤害/状态及实机、多人验证未因此完成。')
    for hold in hold_rows:
        evidence = original(hold['source_evidence']['item_prop'])
        row, = [r for r in coverage if r['inventory_hash'] == evidence['inventory_hash']]
        row['native_prop_mesh_20261012']['MC_sustained_mesh_adapter'] = dict(
            registry=ref(hold_registry), actions=hold['MC_actions'], mesh=hold['mesh'],
            source_animation_sampled=False, native_sustained_phase_verified=False,
            body_animation_is_existing_MC=True, super_lifetime='existing_server_synchronized_state')
    save(EV / 'coverage.json', coverage)
    core = [r for r in coverage if r['category'] in ('grenade', 'melee', 'class', 'super')]
    counts = dict(catalogue_rows=len(coverage), catalogue_body_source_wired=sum(bool(r['integrated']) for r in coverage),
                  core_rows=len(core), core_body_source_wired=sum(bool(r['integrated']) for r in core),
                  core_without_body_source=sum(not r['integrated'] for r in core),
                  partial_gameplay=sum(r['mod_status'] != 'missing' for r in coverage),
                  missing_gameplay=sum(r['mod_status'] == 'missing' for r in coverage),
                  cast_mesh_bindings=len(registry['bindings']),
                  TP_cast_mesh_bindings=sum(r['view'] == 'tp' for r in registry['bindings']),
                  independent_FP_cast_mesh_bindings=sum(r['view'] == 'fp' for r in registry['bindings']),
                  distinct_cast_mesh_resources=len({r['mesh'] for r in registry['bindings']}),
                  MC_static_sustained_mesh_adapters=len(hold_rows))
    models = list((ASSETS / 'skill_meshes').glob('*.json'))
    counts['installed_native_mesh_files'] = len(models)
    code_paths = [
        'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSequenceAnimations.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianActionDefinitions.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/animation/NativeGuardianGroundAssets.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/GuardianActionClient.java',
        'src/main/java/com/atlanticpho/destiny2mod/network/GuardianActionPacket.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSkillMeshAssets.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSkillMeshRenderer.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/render/armor/ArmorPlayerLayer.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/render/armor/NativeGuardianFirstPersonRenderer.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/event/ClientEvent.java',
        'src/main/java/com/atlanticpho/destiny2mod/mixin/client/ItemInHandLayerMixin.java']
    tools = list((_project_path(ROOT / 'tools/destiny_skill_assets/latest')).glob('*mesh*.py')) + [
        _project_path(ROOT / 'tools/destiny_skill_assets/latest/export_native_skill_sockets.py'),
        _project_path(ROOT / 'tools/destiny_skill_assets/latest/publish_native_thruster_batch.py')]
    evidence_paths = [_project_path(BASE / 'actions/thruster_integrated_run1/integration_record.json'),
                      _project_path(BASE / 'sockets/independent_fp_run2/publication_index.json'),
                      _project_path(BASE / 'mesh/locked_source_proof.json'),
                      _project_path(BASE / 'mesh/additional_locked_source_proof.json'),
                      _project_path(BASE / 'mesh/BATCH_CURRENT_20261012.json'),
                      _project_path(BASE / 'mesh/twilight_limits_run1/twilight_mesh_limits.json'),
                      _project_path(BASE / 'mesh/twilight_limits_run1/twilight_rig_audit_run1.json'),
                      _project_path(BASE / 'actions/REMAINING_BOUNDARIES.md')]
    evidence_paths += sorted((_project_path(BASE / 'mesh')).glob('merged_run*/merge_receipt.json'))
    evidence_paths += sorted((_project_path(BASE / 'render')).rglob('*review*.json'))
    evidence_paths += sorted((_project_path(BASE / 'sockets')).glob('independent_fp_*/publication_index.json'))
    holds = [hold_registry] if hold_registry.exists() else []
    receipt = dict(schema=1, source_version=registry['source_version'], counts=counts,
        registry=ref(ASSETS / 'guardian_skill_meshes.json'), hold_registry=[ref(p) for p in holds],
        coverage=ref(EV / 'coverage.json'), report=ref(_project_path(ROOT / 'docs/NATIVE_REMAINING_ACTIONS_AND_MESH_2026-10-12.md')),
        code=[ref(_project_path(ROOT / p)) for p in code_paths if (_project_path(ROOT / p)).exists()],
        tools=[ref(p) for p in sorted(set(tools))], evidence=[ref(p) for p in evidence_paths],
        validation=dict(type_compilation=ref(args.compile_log), resource_copy=ref(args.resources_log),
                        packaged=False, deployed=False, Blockbench_visual_replay=False,
                        first_person_game_verified=False, third_person_game_verified=False,
                        multiplayer_game_verified=False),
        remaining=[{k: r[k] for k in ('character_class', 'element', 'category', 'inventory_hash', 'name', 'name_zh')}
                   for r in core if not r['integrated']],
        complete_four_elements=False, complete_native_skills=False)
    record = out / 'integration_record.json'
    save(record, receipt)
    for filename in ('current_work_index.json', 'active_sample.json'):
        path = EV / filename
        index = read(path)
        index['native_remaining_actions_and_mesh_20261012'] = ref(record)
        index['current_source_summary_20261012'] = counts
        index['current_scope_note_20261012'] = 'Current counts and validation are in current_source_summary_20261012 and native_remaining_actions_and_mesh_20261012. Older embedded batch receipt fields retain their historical scope; compilation is not game acceptance.'
        index['all_skill_actions_complete'] = False
        index['character_actions_complete'] = False
        index['active_focus_20261012'] = 'Remaining native body actions and original skill mesh props, with explicit static MC adapters and separate FP sockets'
        if filename == 'current_work_index.json':
            index['task_status'] = 'remaining_native_actions_mesh_source_integrated_unreleased_incomplete'
            index['coverage']['rows'] = ref(EV / 'coverage.json')
            index['coverage']['matrix'] = ref(EV / 'coverage.md')
            index['coverage']['animation_only_rows_with_missing_gameplay'] = sum(r['integrated'] and r['mod_status'] == 'missing' for r in coverage)
            runtime = index['runtime_revision_in_progress']
            runtime['current_revision_type_compilation_verified'] = True
            runtime['type_compilation_evidence'] = ref(args.compile_log)
            runtime['resource_copy_evidence'] = ref(args.resources_log)
            runtime['current_revision_in_game_verified'] = False
            runtime['deployed_to_user_game'] = False
            runtime['work_state'] = 'native_action_and_mesh_batch_source_wired; type_compile_and_resource_copy_passed; package_and_game_pending'
            runtime['scope'] = 'Prior native body/FP layers plus four directional Thruster clips and original skill mesh props; full source phases/gameplay remain incomplete'
        save(path, index)
    save(out / 'current_pointers.json', {name: ref(EV / name) for name in ('coverage.json', 'current_work_index.json', 'active_sample.json')})
    print(json.dumps(counts))


if __name__ == '__main__':
    main()
