"""Collect the bounded actual lift/throw LAN regression after both fixes.

This checks completed games, original receipts and explicitly frozen source
identities. It does not establish native skill conversion or full hand framing.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from datetime import datetime
import hashlib
import importlib.util
import json
from pathlib import Path


def sha(path):
    return hashlib.sha256(_project_path(Path(path)).read_bytes()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--run', required=True)
    parser.add_argument('--logs', type=Path, required=True)
    parser.add_argument('--launcher-log', type=Path, required=True)
    parser.add_argument('--source-audit', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    root = _project_path(Path(__file__)).resolve().parents[2]
    validator = _project_path(root / 'tools/tests/verify_guardian_lift_throw_clients.py')
    spec = importlib.util.spec_from_file_location('actual_lift_throw_validator', validator)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    result = module.verify(root, args.run)
    if not result['passed'] or len(result['checks']) != 147 or len(result['pictures']) != 12:
        raise ValueError('Actual two-case owner/observer lift/throw verification failed')
    inputs = list(result['receipts'].values()) + result['sources']

    def keep(row):
        if sha(row['path']) != row['sha256']:
            raise ValueError('Frozen input changed: ' + row['path'])
        inputs.append(row)

    # These source identities were frozen before this client run. The receipts
    # and completed Gradle logs, rather than a post-hoc source hash alone, prove
    # that this was a new rendered game test.
    stop_index = _project_path(root / 'build/guardian-stopownership-verification.json')
    keep(dict(path=str(stop_index), sha256='b70cf8d04faa8f81899f2bd6a90a3bcc242cb3211813dcc96e363411eb9acb8d'))
    stop = json.loads(stop_index.read_text('utf-8'))
    for row in stop['sources']:
        keep(row['after'])
    for rel, digest in (
        ('src/main/java/com/atlanticpho/destiny2mod/client/render/NativeGunFov.java',
         '1eaeefcf1cf903ca82b1411f2559e2b3b4eb7c2233682a9ca2135456a34cca33'),
        ('src/main/java/com/atlanticpho/destiny2mod/client/render/armor/ArcFirstPersonRenderer.java',
         'ae455e4b1a8243eb7c447a51f18bc3df652a67a7db48893438d57b4bee771e3c')):
        keep(dict(path=str(_project_path(root / rel)), sha256=digest))
    for role in ('host', 'observer'):
        path = (args.logs / (role + '.log')).resolve()
        text = path.read_text('utf-8', errors='replace')
        if '[GuardianLiftThrowClientSmoke] PASS role=' + role not in text or 'BUILD SUCCESSFUL' not in text:
            raise ValueError('Completed actual game log missing: ' + role)
        keep(dict(path=str(path), sha256=sha(path)))
    launcher = args.launcher_log.resolve()
    text = launcher.read_text('utf-8', errors='replace')
    if ('Child exits: host=0 observer=0' not in text or
            'PASS existing manual Arc lift-throw controls/casts observational two-client fixture: ' + args.run not in text):
        raise ValueError('Successful owned launcher/child exits are not recorded')
    keep(dict(path=str(launcher), sha256=sha(launcher)))
    source_audit = args.source_audit.resolve()
    keep(dict(path=str(source_audit), sha256=sha(source_audit)))
    audit = json.loads(source_audit.read_text('utf-8'))
    prior = audit['pre_final_run_source_observation']
    keep(dict(path=prior['path'], sha256=prior['sha256']))
    prior_result = json.loads(_project_path(Path(prior['path'])).read_text('utf-8'))
    prior_sources = {r['path']: r['sha256'] for r in prior_result['sources']}
    prior_time = datetime.fromisoformat(prior['mtime_utc']).timestamp()
    launch_time = datetime.fromisoformat(audit['final_log_directory_creation_utc']).timestamp()
    if not (audit['run_id'] == args.run and audit['passed'] and len(audit['sources']) == 6
            and not audit['compilation_proof'] and not prior_result['passed']
            and abs(_project_path(Path(prior['path'])).stat().st_mtime - prior_time) < .001
            and prior_time < launch_time and abs(args.logs.stat().st_ctime - launch_time) < .001):
        raise ValueError('Source preflight provenance or historical rejected capture run differs')
    for row in audit['sources']:
        digest = row['pre_final_run_sha256']
        if (not row['unchanged'] or row['post_final_run_sha256'] != digest
                or prior_sources.get(row['path']) != digest or sha(row['path']) != digest):
            raise ValueError('Production source changed around final game run: ' + row['path'])
    for row in audit['final_run_logs'] + [audit['final_run_verification'], audit['parent_unified_build_reference']]:
        keep(row)
    frozen_verification = json.loads(_project_path(Path(audit['final_run_verification']['path'])).read_text('utf-8'))
    if (not frozen_verification['passed'] or frozen_verification['run_id'] != args.run
            or frozen_verification['checks'] != result['checks']
            or audit['final_run_verification']['checks'] != 147):
        raise ValueError('Fresh independent verification differs from frozen final run')
    result.update(schema=1, analysis_tool_sha256=sha(__file__), inputs=inputs,
        numeric_validator=dict(path=str(validator), sha256=sha(validator)),
        actual_existing_manual_arc_lift_throw_landing_owner_fp_tp_remote_verified=True,
        actual_ordered_lift_stop_does_not_end_replacement_throw_verified=True,
        actual_grenade_release_and_natural_cleanup_verified=True,
        game_assertion_receipts_and_completed_logs_verified=True,
        launcher_output_is_tool_return_transcription=True,
        post_throw_projection_fix_finite_multiplayer_retested=True,
        manual_png_review_required=True, visual_review_automatically_inferred=False,
        full_first_person_grip_framing_verified=False,
        native_skill_animation_verified=False, first_native_end_to_end_sample_verified=False,
        original_release_event_time_verified=False, all_multiplayer_scenarios_verified=False,
        all_STOP0_instance_ordering_resolved=False)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', 'utf-8')
    print('PASS bounded actual lift/throw LAN evidence:', len(result['checks']),
          'checks, 12 PNGs; native sample and full first-person framing remain unverified')


if __name__ == '__main__':
    main()
