"""Repeat the current Thunderclap work6 source-to-editable-primary prototype.

Fresh package extraction is checked against the probes' canonical inputs.
Neither the configured rig nor the editor clock is claimed to be actual
gameplay selection. This does not emit a MOD runtime animation or skill event.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from datetime import datetime, timezone
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import traceback

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
SOURCE = 'art/abilities/d2_skills_245048_20261010'
READER = 'tools/destiny_skill_assets/current_source_loader/read_current_structured_tags.ps1'
ACTION = 'tools/destiny_skill_assets/current_source_loader/probe_thunderclap_action_clip.py'
PRIMARY = 'tools/destiny_skill_assets/current_source_loader/probe_thunderclap_primary_source.py'
EXPORTER = 'tools/destiny_skill_assets/latest/export_basis_source_blockbench.py'
BB = 'build/current-snare-shared-prefix-20261011/blockbench_diagnostics_tool1/validate_blockbench_diagnostics.cjs'
BB_ASAR = _project_path(Path('E:/Program Files/Blockbench/resources/app.asar'))
BB_SHA = '159f00351e2a23f119628fac37693b2e2e60ec150fef207cdf76d5f1a14b5ba6'
PINS = {
    READER: 'd0a283954a1119b50fa1804481ddbcafa7f16f24bb390d8d0b42d3ab375bc63a',
    ACTION: '75cef04ac8ef4bc79364cc8d2dd7a6a77e5443c4f426055fd254ef667672fa49',
    PRIMARY: '24499fd8b81ee61894d8299ae1c5ce6f54d9ea69498b17681640abc0cce72c4e',
    EXPORTER: 'c5eb3264c7e427cb6e44e34f88b68ac287fce2d3776544ccd8ee8d9db71f14c0',
    'tools/destiny_skill_assets/latest/export_skeleton.py': '7b81113a0353c1ec24ed3392d13d9cfebc7a6a8c8bb63c9d4832f8f44cd6a224',
    BB: '2b33d9c2b60fc053e1fdb22b6bc902d4bfcd390cea48c07db4cd5261ddc3a2cc',
    SOURCE + '/source_lock_extended.json': 'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
    SOURCE + '/player_structure.json': 'dbb76f0f9b267fb29a0c95148466587fcb37268b3df9f56d6b87059a29c9579a',
}
RAW = {
    '80A8ABF6': (7056, '98d431e05eed51e194ee3ec36efdd84fac42aff0c825c49d19681f24c98441c0'),
    '80C3AC72': (8032, '16bd0c418d04074380d6dfe59e6f1bfcabe6a60067eea5cbe7683e5666721048'),
    '80C3ABDE': (8000, '42d7fb1cccf93d1141fb5ecbd1e64bb4320656d25a1b280d9824cff8373a8afc'),
}


def sha(path):
    h = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as f:
        for b in iter(lambda: f.read(8 * 1024 * 1024), b''):
            h.update(b)
    return h.hexdigest()


def ref(path):
    p = _project_path(Path(path)).resolve()
    return dict(path=str(p), bytes=p.stat().st_size, sha256=sha(p))


def read(path):
    return json.loads(_project_path(Path(path)).read_text('utf-8-sig'))


def write(path, value):
    _project_path(Path(path)).write_text(json.dumps(value, indent=2, ensure_ascii=False, allow_nan=False) + '\n', 'utf-8')


def need(value, message):
    if not value:
        raise ValueError(message)


def now():
    return datetime.now(timezone.utc).isoformat()


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', required=True, type=Path)
    ap.add_argument('--skip-blockbench', action='store_true')
    args = ap.parse_args()
    out = args.out.resolve()
    need(not out.exists(), 'Preserving previous outputs; require a fresh directory')
    out.mkdir(parents=True)
    logs = out / 'logs'
    logs.mkdir()
    receipt = out / 'pipeline_index.json'
    j = dict(status='running', started_utc=now(), tool=ref(__file__), stages=[], inputs={},
        source_version='245048.26.10.05.2202.v500_live.main',
        skill=dict(class_name='Titan', element='Arc', name='Thunderclap', inventory_hash=2708585279,
            component='80C39361', work=6, action_key='607690F8', view=None, phase=None, variant=None),
        source_to_primary_only=True,
        boundaries=dict(actual_actor_selected=False, actual_rig_selected=False, actual_view_verified=False,
            actual_group_activation=False, gameplay_events_verified=False, actual_playback_clock=False,
            auxiliary_streams_composed=False, root_motion_to_server_verified=False, FP=False, TP=False,
            runtime_animation_emitted=False, MOD_integrated=False, in_game_verified=False,
            complete_skill_sample=False, four_element_system_complete=False),
        dependency_limit='Version-locked research prototype; still requires pinned build snapshots/evidence and installed Python libraries.')

    def checkpoint():
        write(receipt, j)

    def stage(name, command, env=None):
        row = dict(name=name, command=[str(c) for c in command], cwd=str(ROOT), started_utc=now())
        j['stages'].append(row)
        checkpoint()
        print(json.dumps(dict(stage=name, status='running')), flush=True)
        actual_env = dict(os.environ, PYTHONDONTWRITEBYTECODE='1')
        if env:
            actual_env.update({k: str(v) for k, v in env.items()})
            row['environment_overrides'] = {k: str(v) for k, v in env.items()}
        stdout, stderr = logs / (name + '.stdout.log'), logs / (name + '.stderr.log')
        with stdout.open('wb') as so, stderr.open('wb') as se:
            result = subprocess.run([str(c) for c in command], cwd=ROOT, env=actual_env,
                                    stdout=so, stderr=se, check=False)
        row.update(returncode=result.returncode, ended_utc=now(), stdout=ref(stdout), stderr=ref(stderr))
        checkpoint()
        need(result.returncode == 0, name + ' failed; original diagnostics preserved')
        print(json.dumps(dict(stage=name, status='finished', exit=result.returncode)), flush=True)

    try:
        for rel, h in PINS.items():
            p = _project_path(ROOT / rel)
            need(p.is_file() and sha(p) == h, 'Pinned input changed: ' + rel)
            j['inputs'][rel] = ref(p)
        lock_path = _project_path(ROOT / SOURCE / 'source_lock_extended.json')
        lock = read(lock_path)
        need(lock['exe_version'] == j['source_version'], 'Source version changed')
        exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
        need(sha(exe) == lock['exe_sha256'], 'Current EXE changed')
        need(sha(lock['tiger_path']) == lock['tiger_sha256'], 'Tiger changed')
        j['current_executable'], j['current_tiger'] = ref(exe), ref(lock['tiger_path'])
        shutil.copyfile(lock_path, out / 'source_lock.json')
        pwsh = shutil.which('pwsh')
        need(pwsh is not None, 'PowerShell7 required for current package reader')
        tags = out / 'source_tags.txt'
        tags.write_text('\n'.join(RAW) + '\n', 'ascii')
        fresh = out / 'raw'
        stage('reextract_current', [pwsh, '-NoProfile', '-File', _project_path(ROOT / READER),
              '-TagList', tags, '-SourceLock', lock_path, '-OutDir', fresh,
              '-CharmDir', _project_path(Path(lock['tiger_path'])).parent])
        extraction_logs = list(fresh.glob('extraction_*.json'))
        need(len(extraction_logs) == 1, 'Expected one extraction receipt')
        rows = read(extraction_logs[0])
        need(len(rows) == 3 and all(r['status'] == 'extracted' for r in rows), 'Not all three sources extracted')
        successes = {r['hash']: r for r in rows}
        need(set(successes) == set(RAW), 'Source identity changed')
        j['extraction'] = ref(extraction_logs[0])
        j['canonical_inputs_equal_fresh_extraction'] = []
        for tag, (size, h) in RAW.items():
            canonical = _project_path(ROOT / SOURCE / 'raw' / (tag + '.bin'))
            extracted = _project_path(Path(successes[tag]['file']))
            need(extracted.stat().st_size == size and sha(extracted) == h == sha(canonical), 'Raw mismatch: ' + tag)
            j['canonical_inputs_equal_fresh_extraction'].append(dict(hash=tag, canonical=ref(canonical),
                fresh=ref(extracted), equal=True, package_record=successes[tag], actual_probe_input=str(canonical)))
        j['probe_input_policy'] = 'Probes read canonical paths; actual fresh extraction SHA equality is checked, not claimed as a different input ABI.'
        action_dir = out / 'action_reference'
        stage('original_action_lookup', [sys.executable, _project_path(ROOT / ACTION), '--out', action_dir])
        action_path = action_dir / 'thunderclap_action_clip_contract.json'
        action = read(action_path)
        need(action['clip']['hash32'] == '80A8ABF6' and action['controls']['ordered_groups_match'], 'Conditional action source changed')
        j['source_reference'] = ref(action_path)
        j['events'] = action['events']
        primary_dir = out / 'primary'
        stage('original_primary_decode', [sys.executable, _project_path(ROOT / PRIMARY), '--out', primary_dir, '--sample-grid', 'half-frames'])
        primary_path = primary_dir / 'thunderclap_primary_source_contract.json'
        primary = read(primary_path)
        need(primary['status'] == 'original_current_full_primary_controls_and_conditional_source_pose_math_verified'
             and len(primary['samples']) == 47 and primary['original_group_prefix_count'] == 72, 'Primary scope changed')
        j['primary_source'] = ref(primary_path)
        basis_path = out / 'editor_basis_config.json'
        write(basis_path, dict(basis=[[1, 0, 0], [0, 0, 1], [0, -1, 0]], editor_units_per_source_unit=1,
            axis_policy='Full proper matrix basis conjugation before parent-local decomposition; source physical units, actual view/camera and Minecraft target coordinates unassigned.',
            source_profile_conditions=dict(guardian_class='Titan', element='Arc', skill='Thunderclap',
                inventory_hash=2708585279, component='80C39361', work=6, action_key='607690F8', clip='80A8ABF6',
                primary_receipt=ref(primary_path), action_reference=ref(action_path), source_rig='80C3AC72', source_skeleton='80C3ABDE',
                full_primary_ordered_groups_match=True, actual_skill_rig_selected=False, actual_group_activation=False,
                source_view=None, source_phase=None, source_variant=None, full_clip_composition=False)))
        authoring = out / 'editable_source'
        stage('export_editable_source', [sys.executable, _project_path(ROOT / EXPORTER), '--poses', primary['artifact']['path'],
              '--out', authoring, '--source-frame-key', 'source_frame_times',
              '--pose-key', 'conditional_source_order_object_poses_xyzw_xyzs', '--basis-config', basis_path])
        export_path = authoring / 'source_blockbench_export.json'
        exported = read(export_path)
        need((exported['animations'], exported['bones'], exported['sampled_poses']) == (1, 72, 47), 'Source authoring scope changed')
        j['editable_export'] = ref(export_path)
        j['clip'] = dict(source_hash='80A8ABF6', source_hash64=action['clip']['hash64'], source_frames=24,
            source_rig='80C3AC72', source_skeleton='80C3ABDE', samples=47, view=None, phase=None, variant=None,
            physical_duration_seconds=None, editor_length=exported['clips'][0]['editor_length'],
            editor_time_policy='float32(source_frame * original float32 0x3D088889); physical clock not verified',
            source_original_primary_pose=primary['artifact'], extraction='Current physical package verified and re-extracted',
            conversion='Conditional primary source-order poses to editable source skeleton; no runtime or FP/TP retarget')
        if not args.skip_blockbench:
            need(BB_ASAR.is_file() and sha(BB_ASAR) == BB_SHA, 'Installed Blockbench app differs')
            node = shutil.which('node')
            need(node is not None, 'Node required for installed Blockbench QA')
            base = out / 'blockbench_baseline'
            baseline_path = base / 'baseline_report.json'
            stage('blockbench_baseline', [node, _project_path(ROOT / BB), '--probe'],
                  dict(BB_QA_BASE=base, NATIVE_BB_REPORT=baseline_path, BLOCKBENCH_ASAR=BB_ASAR))
            base = out / 'blockbench_model'
            model_path = base / 'native_blockbench_loader_report.json'
            stage('blockbench_actual_import', [node, _project_path(ROOT / BB), '--object-only', authoring / 'conditional_source_editor_basis.bbmodel'],
                  dict(BB_QA_BASE=base, NATIVE_BB_REPORT=model_path, BLOCKBENCH_ASAR=BB_ASAR))
            baseline, model = read(baseline_path), read(model_path)
            need(baseline['state']['version'] == '5.2.1' and model['passed'] is True and len(model['results']) == 1,
                 'Actual installed application check failed')
            result = model['results'][0]
            need((result['samples'], result['animations'], result['groups']) == (3384, 1, 72), 'Application sampling scope changed')
            j['blockbench'] = dict(installed_app=ref(BB_ASAR), baseline=ref(baseline_path), actual_import=ref(model_path),
                samples=result['samples'], position_error=result['position_error'], rotation_error=result['rotation_error'],
                baseline_renderer_errors=baseline['rendererErrors'], baseline_rejections=baseline['state']['rejections'],
                model_diagnostics=result['rendererDiagnostics'],
                scope='Actual application model read and keyed source-pose sampling only; renderer diagnostics retained, no game or full-skill acceptance.')
        else:
            j['blockbench'] = dict(skipped=True, reason='Explicit --skip-blockbench')
        j['status'] = 'conditional_thunderclap_work6_primary_source_authoring_complete'
        j['counts'] = dict(reextracted_current_raw=3, conditional_source_clips=1, source_bones=72,
            source_samples=47, editable_source_animations=1, complete_FP_TP_conversions=0,
            MOD_integrated=0, in_game_verified=0, complete_skill_samples=0)
        j['ended_utc'] = now()
        excluded = ('blockbench_baseline/', 'blockbench_model/', 'blockbench_rigged_weapons/')
        j['artifacts'] = [ref(p) for p in sorted(out.rglob('*')) if p.is_file() and p != receipt
                          and not any(p.relative_to(out).as_posix().startswith(a) for a in excluded)]
        if not args.skip_blockbench:
            j['artifacts'].extend([ref(baseline_path), ref(model_path)])
    except Exception as e:
        j.update(status='failed_preserved', error=repr(e), traceback=traceback.format_exc(), ended_utc=now())
    checkpoint()
    print(json.dumps(dict(status=j['status'], receipt=ref(receipt), counts=j.get('counts'))), flush=True)
    return 0 if j['status'] == 'conditional_thunderclap_work6_primary_source_authoring_complete' else 1


if __name__ == '__main__':
    sys.exit(main())
