"""Re-extract, decode and author two current conditional Snare source clips.

This recipe emits an editable source prototype, never a Minecraft animation or
an assertion of actual actor, rig, view, event, weight or gameplay selection.
Frozen research probes still read canonical inputs; equality with the fresh
extraction is checked explicitly rather than misrepresenting their input ABI.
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
PROJECT = _project_path(Path(__file__)).resolve().parents[3]
SOURCE = 'art/abilities/d2_skills_245048_20261010'
VERSION = '245048.26.10.05.2202.v500_live.main'
READER = 'tools/destiny_skill_assets/current_source_loader/read_current_structured_tags.ps1'
PRIMARY = 'build/current-snare-shared-prefix-20261011/probe_shared_prefix_consumer.py'
AUX = 'build/current-snare-shared-prefix-20261011/probe_auxiliary_source_consumer.py'
NAMED = 'build/current-snare-named-vector-stream-20261011/probe_named_vector_stream.py'
STARTS = 'build/current-type1-starts-identity-20261011/probe_starts_identity.py'
CONSUMERS = 'build/current-type1-starts-identity-20261011/probe_snare_starts_consumers.py'
EXPORTER = 'tools/destiny_skill_assets/latest/export_basis_source_blockbench.py'
BB = 'build/current-snare-shared-prefix-20261011/blockbench_diagnostics_tool1/validate_blockbench_diagnostics.cjs'
REFERENCE = 'build/current-snare-source-evidence-20261011/run1/conditional_clip_index.json'
PINS = {
    READER: 'd0a283954a1119b50fa1804481ddbcafa7f16f24bb390d8d0b42d3ab375bc63a',
    PRIMARY: '4f50922385da335c1a61caaf98a22b679af6c6b55c7191999934d13e2695c5b6',
    AUX: '57db751b61eb93c5f7663d05195412565f6987d07a523a2ecd6aee6f7b680721',
    NAMED: '5afe6bb2b5d2a2e25f22a49dc6fcb929cfb18af19b9007f0fb77981b8430dd8f',
    STARTS: '8e83dc6c3c7aa342bc08e7d03a9018756a7e97b278537e06bcbdc3a60afbfb1e',
    CONSUMERS: 'be5939958147097accc0c2b5955491f5394af5f129c4c14a59bd74a4b9836d79',
    EXPORTER: 'c5eb3264c7e427cb6e44e34f88b68ac287fce2d3776544ccd8ee8d9db71f14c0',
    'tools/destiny_skill_assets/latest/export_skeleton.py': '7b81113a0353c1ec24ed3392d13d9cfebc7a6a8c8bb63c9d4832f8f44cd6a224',
    BB: '2b33d9c2b60fc053e1fdb22b6bc902d4bfcd390cea48c07db4cd5261ddc3a2cc',
    REFERENCE: '2f4eb56c74a21fce0d23080e4bbdce59389729a14dfbf182e1f887ed3a7f9bf3',
    SOURCE + '/source_lock_extended.json': 'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
    SOURCE + '/player_structure.json': 'dbb76f0f9b267fb29a0c95148466587fcb37268b3df9f56d6b87059a29c9579a',
    'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin': '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031',
    'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin': '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
}
RAW = {
    '80A8A80A': (7352, 'ac03900fe302ecb6cdaf09374b08adf8cba466b7176cde1ebef3fb142481bcee'),
    '80A8A8D8': (8129, 'd195b37f48cb8aece2b47b4794fc06d149161a864244dc9d46922ea43569a05a'),
    '80C3AC72': (8032, '16bd0c418d04074380d6dfe59e6f1bfcabe6a60067eea5cbe7683e5666721048'),
    '80C3ABDE': (8000, '42d7fb1cccf93d1141fb5ecbd1e64bb4320656d25a1b280d9824cff8373a8afc'),
    '80C3A79C': (24, '96a3042a3c919c2a0f0a9c00cdf9593dc4e9d6af972950d914ff3ebbc01e9a70'),
}
BB_ASAR = _project_path(Path('E:/Program Files/Blockbench/resources/app.asar'))
BB_SHA = '159f00351e2a23f119628fac37693b2e2e60ec150fef207cdf76d5f1a14b5ba6'


def sha(path):
    h = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as stream:
        for block in iter(lambda: stream.read(8 * 1024 * 1024), b''):
            h.update(block)
    return h.hexdigest()


def ref(path):
    p = _project_path(Path(path)).resolve()
    return dict(path=str(p), bytes=p.stat().st_size, sha256=sha(p))


def read(path):
    return json.loads(_project_path(Path(path)).read_text('utf-8-sig'))


def write(path, value):
    _project_path(Path(path)).write_text(json.dumps(value, indent=2, ensure_ascii=False, allow_nan=False) + '\n', 'utf-8')


def need(condition, message):
    if not condition:
        raise ValueError(message)


def now():
    return datetime.now(timezone.utc).isoformat()


def a79c_adapter():
    """Derive an auditable, single-tag reader without editing the frozen guard."""
    text = (_project_path(PROJECT / READER)).read_text('utf-8-sig')
    old = "if($bytes.Length -lt 32 -or [BitConverter]::ToUInt64($bytes,0) -ne [uint64]$bytes.Length){throw 'Rejected structured source header, including unresolved all-zero output'}"
    new = """# Exact current 24B empty correction source only; not a general admission change.
  if($tag -ne '80C3A79C' -or $metadata.Reference.Hash32 -ne [Convert]::ToUInt32('80808C51',16)){throw 'Only current A79C/class80808C51 is admitted by this adapter'}
  if($bytes.Length -ne 24 -or [BitConverter]::ToUInt64($bytes,0) -ne 24){throw 'Current empty correction prefix/size differs'}
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)).ToLowerInvariant() -ne '96a3042a3c919c2a0f0a9c00cdf9593dc4e9d6af972950d914ff3ebbc01e9a70'){throw 'Current empty correction bytes differ'}"""
    need(text.count(old) == 1, 'Frozen reader admission window differs')
    return text.replace(old, new)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', required=True, type=Path)
    parser.add_argument('--skip-blockbench', action='store_true', help='Keep authoring output but omit optional installed-app QA.')
    args = parser.parse_args()
    out = args.out.resolve()
    need(not out.exists(), 'Refuse existing output directory; use an entirely new --out')
    out.mkdir(parents=True)
    logs = out / 'logs'
    logs.mkdir()
    index = dict(status='running', started_utc=now(), tool=ref(__file__), source_version=VERSION,
                 stages=[], inputs={}, canonical_input_sha_equals_reextracted=[], clips=[],
                 scope='245048 conditional source prototype; no MOD runtime animation, skill timing or FP/TP assignment.',
                 boundaries=dict(actual_actor_selected=False, actual_rig_selected=False, actual_profile_selected=False,
                                 actual_view_verified=False, phase_verified=False, variant_verified=False,
                                 actual_weights_verified=False, live_playback_clock_verified=False,
                                 auxiliary_streams_composed=False, gameplay_events_verified=False,
                                 FP=False, TP=False, complete_sample_verified=False, mod_integrated=False,
                                 in_game_verified=False, four_element_system_complete=False))
    receipt = out / 'pipeline_index.json'

    def checkpoint():
        write(receipt, index)

    def stage(name, command, env=None, allowed=(0,)):
        row = dict(name=name, command=[str(c) for c in command], cwd=str(PROJECT), started_utc=now())
        index['stages'].append(row)
        checkpoint()
        print(json.dumps(dict(stage=name, status='running')), flush=True)
        stdout = logs / (name + '.stdout.log')
        stderr = logs / (name + '.stderr.log')
        actual_env = dict(os.environ, PYTHONDONTWRITEBYTECODE='1')
        if env:
            actual_env.update({k: str(v) for k, v in env.items()})
            row['environment_overrides'] = {k: str(v) for k, v in env.items()}
        with stdout.open('wb') as sout, stderr.open('wb') as serr:
            result = subprocess.run([str(c) for c in command], cwd=PROJECT, env=actual_env, stdout=sout, stderr=serr, check=False)
        row.update(returncode=result.returncode, ended_utc=now(), stdout=ref(stdout), stderr=ref(stderr))
        checkpoint()
        need(result.returncode in allowed, f'{name} failed with exit {result.returncode}; see preserved logs')
        print(json.dumps(dict(stage=name, status='finished', returncode=result.returncode)), flush=True)
        return result.returncode

    def probe(name, script, folder, filename, expected, extra=()):
        dest = out / folder
        stage(name, [sys.executable, _project_path(PROJECT / script), *extra, '--out', dest])
        path = dest / filename
        report = read(path)
        need(report.get('status') == expected, f'{name} receipt does not establish its bounded success')
        index[name] = ref(path)
        checkpoint()
        return path, report

    try:
        for relative, expected in PINS.items():
            path = _project_path(PROJECT / relative)
            need(path.is_file() and sha(path) == expected, 'Frozen input differs: ' + relative)
            index['inputs'][relative] = ref(path)
        for tag, (length, expected) in RAW.items():
            path = _project_path(PROJECT / SOURCE / 'raw' / (tag + '.bin'))
            need(path.stat().st_size == length and sha(path) == expected, 'Canonical raw differs: ' + tag)
            index['inputs'][str(path.relative_to(PROJECT))] = ref(path)
        lock_path = _project_path(PROJECT / SOURCE / 'source_lock_extended.json')
        lock = read(lock_path)
        need(lock['exe_version'] == VERSION, 'Unexpected current source version')
        exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
        need(sha(exe) == lock['exe_sha256'], 'Current game executable differs from source lock')
        need(sha(lock['tiger_path']) == lock['tiger_sha256'], 'Current Tiger library differs from source lock')
        index['current_executable'] = ref(exe)
        index['current_tiger'] = ref(lock['tiger_path'])
        shutil.copyfile(lock_path, out / 'source_lock.json')
        pwsh = shutil.which('pwsh')
        need(pwsh is not None, 'PowerShell 7 is required for the pinned Tiger reader')
        tag_list = out / 'source_tags.txt'
        tag_list.write_text('\n'.join(RAW) + '\n', 'ascii')
        extract = out / 'raw_strict_reader'
        code = stage('reextract_five_strict', [pwsh, '-NoProfile', '-File', _project_path(PROJECT / READER),
                     '-TagList', tag_list, '-SourceLock', lock_path, '-OutDir', extract,
                     '-CharmDir', _project_path(Path(lock['tiger_path'])).parent], allowed=(1,))
        extraction_logs = list(extract.glob('extraction_*.json'))
        need(len(extraction_logs) == 1, 'Expected one strict extraction receipt')
        rows = read(extraction_logs[0])
        need(code == 1 and len(rows) == 5, 'Expected exact five-tag strict-reader rejection scope')
        successes = {r['hash']: r for r in rows if r['status'] == 'extracted'}
        failures = [r for r in rows if r['status'] == 'failed']
        need(set(successes) == set(RAW) - {'80C3A79C'} and len(failures) == 1 and failures[0]['hash'] == '80C3A79C',
             'Strict reader failed outside the known 24B A79C admission boundary')
        need('Rejected structured source header' in failures[0]['error'], 'A79C failed for a different reason')
        index['strict_reader_rejection'] = dict(receipt=ref(extraction_logs[0]), rejected_tag='80C3A79C',
            actual_returncode=1, reason='Frozen reader requires at least32B; this real class80808C51 empty table has24B.',
            original_guard_passed=False, other_four_tags_extracted=True)
        adapter = out / 'read_exact_current_a79c.ps1'
        adapter.write_text(a79c_adapter(), 'utf-8')
        tag24 = out / 'source_tag_a79c.txt'
        tag24.write_text('80C3A79C\n', 'ascii')
        extract24 = out / 'raw_exact_a79c'
        stage('reextract_exact24_a79c', [pwsh, '-NoProfile', '-File', adapter, '-TagList', tag24,
              '-SourceLock', lock_path, '-OutDir', extract24, '-CharmDir', _project_path(Path(lock['tiger_path'])).parent])
        logs24 = list(extract24.glob('extraction_*.json'))
        need(len(logs24) == 1, 'Expected exact A79C extraction receipt')
        row24 = read(logs24[0])
        need(len(row24) == 1 and row24[0]['hash'] == '80C3A79C' and row24[0]['status'] == 'extracted'
             and row24[0]['class'] == '80808C51', 'Exact current24B extraction identity differs')
        successes['80C3A79C'] = row24[0]
        index['exact24_adapter'] = dict(tool=ref(adapter), derived_from_frozen_reader_sha256=PINS[READER],
            receipt=ref(logs24[0]), scope='Only exact A79C/class80808C51/24B/native length prefix/fixed SHA; no frozen reader edit.')
        for tag, (length, expected) in RAW.items():
            fresh = _project_path(Path(successes[tag]['file']))
            canonical = _project_path(PROJECT / SOURCE / 'raw' / (tag + '.bin'))
            need(fresh.stat().st_size == length and sha(fresh) == expected == sha(canonical), 'Fresh/canonical mismatch: ' + tag)
            index['canonical_input_sha_equals_reextracted'].append(dict(hash=tag, canonical_input=ref(canonical),
                reextracted=ref(fresh), equal=True, actual_probe_input_path=str(canonical),
                method='Tiger GetFileMetadata/GetFileBytes with current strategy; strict reader' if tag != '80C3A79C' else 'Exact24B adapter derived from pinned strict reader',
                package_record=successes[tag]))
        index['frozen_probe_input_policy'] = 'Probes read canonical paths, not fresh paths. All five canonical source SHA values equal this run actual package re-extraction. Internal old evidence inputs remain pinned by each frozen probe.'
        checkpoint()
        primary_path, primary = probe('primary_decode', PRIMARY, 'primary', 'snare_shared_prefix_consumer.json',
            'conditional_original_shared_prefix_primary_math_emitted', ('--sample-grid', 'half-frames'))
        probe('auxiliary_decode', AUX, 'auxiliary', 'snare_auxiliary_source_consumer.json', 'conditional_original_auxiliary_sources_decoded')
        probe('named_vector_decode', NAMED, 'named_vector', 'snare_named_vector_source_contract.json', 'source_named_vector_decoded_conditional_cold_starts')
        proof_path, proof = probe('starts_identity', STARTS, 'starts_identity', 'starts_identity_contract.json',
            'serialized_starts_two_byte_dispatch_proved_without_cold_value')
        consumers_path, consumers = probe('starts_consumers', CONSUMERS, 'starts_consumers', 'snare_starts_consumer_contract.json',
            'all_eight_serialized_type1_streams_force_two_byte_starts')
        need(consumers['summary']['type1_source_headers'] == 8 and consumers['summary']['present_component_consumers'] == 14
             and consumers['summary']['raw_starts_width_unknown'] == 0, 'Actual starts source proof scope differs')
        index['starts_interpretation'] = dict(new_identity_proof=ref(proof_path), new_consumer_proof=ref(consumers_path),
            raw_two_byte_width_proven_for_these_eight_headers=True, actual_postload_executed=False,
            note='Fresh proof separately discharges cold0-dependent raw starts-width ambiguity; older frozen probe notes remain intact. Runtime initialized ID upperbits/live arrays are not supplied.')
        poses = [_project_path(Path(r['artifact']['path'])) for r in primary['clips']]
        need(len(poses) == 2 and [len(r['samples']) for r in primary['clips']] == [55, 57], 'Unexpected new pose sampling scope')
        basis_path = out / 'editor_basis_config.json'
        write(basis_path, dict(basis=[[1, 0, 0], [0, 0, 1], [0, -1, 0]], editor_units_per_source_unit=1,
            axis_policy='Explicit proper authoring basis applied by full H*M*inverse(H) matrices; physical unit, game camera/view and Minecraft target coordinates unverified.',
            source_profile_conditions=dict(original_pose_receipt=str(primary_path), original_pose_receipt_sha256=sha(primary_path),
                source_clips=['80A8A80A', '80A8A8D8'], source_rig='80C3AC72', source_skeleton='80C3ABDE',
                configured_pair_is_actual_binding=False, actual_skill_rig_selected=False, actual_view_verified=False,
                starts_identity_receipt=str(proof_path), starts_consumers_receipt=str(consumers_path),
                auxiliary_streams_included=False, actual_weights_verified=False, full_skill_verified=False)))
        authoring = out / 'editable_source'
        stage('export_editable_source', [sys.executable, _project_path(PROJECT / EXPORTER), '--poses', *poses, '--out', authoring,
              '--source-frame-key', 'times_source_frames', '--pose-key', 'conditional_object_poses', '--basis-config', basis_path])
        export_path = authoring / 'source_blockbench_export.json'
        exported = read(export_path)
        need(exported['animations'] == 2 and exported['bones'] == 72 and exported['sampled_poses'] == 112,
             'Authoring output scope differs')
        index['editable_export'] = ref(export_path)
        evidence = {r['source_hash']: r for r in read(_project_path(PROJECT / REFERENCE))}
        for r in primary['clips']:
            tag = r['hash']
            source = evidence[tag]
            index['clips'].append(dict(guardian_class='Hunter', element='Void', skill='Snare Bomb', inventory_hash=1139822081,
                source_version=VERSION, native_item='80DE108E', wrapper='80C30FA1', component='80C33B64',
                view='unresolved', phase='unresolved', variant='unresolved', conditional_action_key=source['variant_condition']['action_key'],
                source_hash=tag, source_hash64=source['source_hash64'], current_package_entry=successes[tag],
                source_reference_evidence=ref(_project_path(PROJECT / REFERENCE)), source_reference_record=source,
                extraction_status='re-extracted from actual locked current package; canonical SHA equals fresh SHA',
                conversion_status='conditional shared-prefix primary original math -> source-order poses -> editable source-basis joints',
                native_source_frame_count=r['frames_raw'], sampled_native_source_frames=[s['time_source_frame'] for s in r['samples']],
                samples=len(r['samples']), original_duration_getter=r['source_time_fields'], duration_unit='unknown',
                editor_time_mapping=dict(formula='float32(native_source_frame * float32(0x3D088889))',
                    last_editor_seconds=exported['clips'][len(index['clips'])]['editor_length'], original_game_seconds_verified=False),
                configured_source_skeleton='80C3ABDE', configured_source_rig='80C3AC72', actual_source_binding_verified=False,
                selected_primary_channels_by_lane=r['selected_source_channels_by_lane'], untouched_C8_controls=r['unselected_controls'],
                partial_source_group_consumer=True, primary_pose_artifact=r['artifact'], auxiliary_and_named_streams_composed=False,
                actual_weights_verified=False, actual_game_selection_verified=False, runtime_animation_emitted=False,
                mod_integrated=False, in_game_verified=False))
        if not args.skip_blockbench:
            need(BB_ASAR.is_file() and sha(BB_ASAR) == BB_SHA, 'Installed Blockbench app differs from pinned5.2.1 app.asar')
            node = shutil.which('node')
            need(node is not None, 'Node runtime is required for installed Blockbench QA')
            index['blockbench_app'] = ref(BB_ASAR)
            base = out / 'blockbench_baseline'
            baseline_path = base / 'baseline_report.json'
            stage('blockbench_no_model_baseline', [node, _project_path(PROJECT / BB), '--probe'],
                dict(BB_QA_BASE=base, NATIVE_BB_REPORT=baseline_path, BLOCKBENCH_ASAR=BB_ASAR))
            base = out / 'blockbench_model'
            model_report_path = base / 'native_blockbench_loader_report.json'
            stage('blockbench_actual_import', [node, _project_path(PROJECT / BB), '--object-only', authoring / 'conditional_source_editor_basis.bbmodel'],
                dict(BB_QA_BASE=base, NATIVE_BB_REPORT=model_report_path, BLOCKBENCH_ASAR=BB_ASAR))
            baseline, model = read(baseline_path), read(model_report_path)
            need(baseline['state']['version'] == '5.2.1' and model['passed'] is True and len(model['results']) == 1,
                 'Installed Blockbench verification scope differs')
            result = model['results'][0]
            need(result['samples'] == 8064 and result['animations'] == 2 and result['groups'] == 72,
                 'Actual Blockbench did not verify expected8064 source transforms')
            index['blockbench_verification'] = dict(baseline=ref(baseline_path), actual_import=ref(model_report_path),
                samples=result['samples'], position_max_error=result['position_error'], rotation_matrix_max_error=result['rotation_error'],
                baseline_renderer_errors=baseline['rendererErrors'], baseline_rejections=baseline['state']['rejections'],
                model_renderer_diagnostics=result['rendererDiagnostics'],
                statement='Actual installed project codec and source-pose sampling verified; startup renderer errors/rejections are preserved, not erased or asserted absent. This does not verify actual game skill/view/rig selection.')
        else:
            index['blockbench_verification'] = dict(skipped=True, reason='Explicit --skip-blockbench; exporter alone is not actual app verification')
        index.update(status='conditional_current_source_authoring_complete', ended_utc=now(),
                     counts=dict(reextracted_current_raw=5, conditional_primary_source_clips=2, conditional_source_poses=112,
                                 source_skeleton_bones=72, editable_source_animations=2, FP_TP_converted_skills=0,
                                 MOD_integrated_skills=0, in_game_verified_skills=0, complete_skill_samples=0))
        # QA runtime copies/profile are isolated process dependencies, not source deliverables.
        excluded = ('blockbench_baseline/', 'blockbench_model/', 'blockbench_rigged_weapons/')
        index['artifacts'] = [ref(p) for p in sorted(out.rglob('*')) if p.is_file() and p != receipt
                              and not any(p.relative_to(out).as_posix().startswith(prefix) for prefix in excluded)]
        if not args.skip_blockbench:
            index['artifacts'] += [ref(baseline_path), ref(model_report_path)]
    except Exception as error:
        index.update(status='failed_preserved', ended_utc=now(), error=str(error), traceback=traceback.format_exc())
        checkpoint()
        print(json.dumps(dict(status=index['status'], error=str(error), receipt=ref(receipt))), flush=True)
        return 1
    checkpoint()
    print(json.dumps(dict(status=index['status'], counts=index['counts'], receipt=ref(receipt))), flush=True)
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
