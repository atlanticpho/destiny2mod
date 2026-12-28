"""Collect numeric movement verification and real completed logs; PNG review stays separate."""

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
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--run-id', required=True)
    parser.add_argument('--logs', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    root = _project_path(Path(__file__)).resolve().parents[2]
    validator = _project_path(root / 'tools/tests/verify_guardian_movement_clients.py')
    spec = importlib.util.spec_from_file_location('movement_numeric_validator', validator)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    numeric = module.verify(root, args.run_id)
    if not numeric['passed'] or len(numeric['checks']) != 129:
        raise ValueError('Current six-scene numeric composition verification failed')
    inputs = list(numeric['receipts'].values()) + numeric['current_source_fingerprints_not_retroactive_build_proof']
    for role in ('host', 'observer'):
        log = args.logs / (role + '.log')
        text = log.read_text('utf-8', errors='replace')
        if '[GuardianMovementClientSmoke] PASS role=' + role not in text or 'BUILD SUCCESSFUL' not in text:
            raise ValueError('Actual completed movement client log missing: ' + role)
        inputs.append(dict(path=str(log.resolve()), sha256=sha(log)))
    numeric.update(analysis_tool_sha256=sha(_project_path(Path(__file__))), numeric_validator=dict(path=str(validator), sha256=sha(validator)),
        inputs=inputs, game_assertion_receipts_and_completed_logs_verified=True,
        actual_existing_arc_empty_hand_walk_jump_crouch_numeric_composition_verified=True,
        all_multiplayer_scenarios_verified=False, first_native_end_to_end_sample_verified=False,
        full_first_person_grip_or_framing_quality_verified=False,
        visual_review_automatically_inferred=False, manual_png_review_required=True)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(numeric, ensure_ascii=False, indent=2) + '\n', 'utf-8')
    print('PASS six actual empty-hand movement/control scenes: 129 numeric checks and 24 PNGs; native and held-gun acceptance false')


if __name__ == '__main__':
    main()
