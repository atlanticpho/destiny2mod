"""Collect the four finite real-client gun/action cases and completed logs.

The run predates the throw hand-projection correction. Visual review and
updated first-person framing acceptance are separate from these wire checks.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import importlib.util
import json
from pathlib import Path


def sha(path):
    return hashlib.sha256(_project_path(Path(path)).read_bytes()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--run-id', required=True)
    parser.add_argument('--logs', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    root = _project_path(Path(__file__)).resolve().parents[2]
    validator = _project_path(root / 'tools/tests/verify_guardian_weapon_action_clients.py')
    spec = importlib.util.spec_from_file_location('weapon_action_numeric_validator', validator)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    result = module.verify(root, args.run_id)
    if not result['passed'] or len(result['checks']) != 127 or len(result['pictures']) != 16:
        raise ValueError('Finite real gun/action evidence failed independent verification')
    inputs = list(result['receipts'].values()) + result['current_source_fingerprints_not_retroactive_build_proof']
    for role in ('host', 'observer'):
        log = (args.logs / (role + '.log')).resolve()
        text = log.read_text('utf-8', errors='replace')
        if '[GuardianWeaponActionClientSmoke] PASS role=' + role not in text or 'BUILD SUCCESSFUL' not in text:
            raise ValueError('Completed actual client log missing: ' + role)
        inputs.append(dict(path=str(log), sha256=sha(log)))
    source_audit = _project_path(root / 'build/guardian-weapon-action-source-audit.json')
    inputs.append(dict(path=str(source_audit), sha256=sha(source_audit)))
    result.update(analysis_tool_sha256=sha(_project_path(Path(__file__))), numeric_validator=dict(path=str(validator), sha256=sha(validator)),
        inputs=inputs, game_assertion_receipts_and_completed_logs_verified=True,
        actual_existing_one_gun_manual_throw_four_cases_verified=True,
        actual_busy_rejection_and_fresh_shot_positive_verified=True,
        actual_accepted_reload_before_and_during_throw_verified=True,
        observed_reload_or_ads_concurrency_is_approved_design=False,
        captured_before_throw_projection_fix=True, updated_throw_first_person_framing_verified=False,
        all_weapons_or_multiplayer_scenarios_verified=False, first_native_end_to_end_sample_verified=False,
        visual_review_automatically_inferred=False)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', 'utf-8')
    print('PASS four finite actual gun/manual-throw cases: 127 numeric checks, 16 PNGs; native and full FP framing false')


if __name__ == '__main__':
    main()
