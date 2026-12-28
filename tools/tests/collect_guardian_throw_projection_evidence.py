"""Verify frozen actual pre/post throw-hand projection evidence and its limits.

This reads real render receipts and completed logs. It does not start a game,
infer visual approval from geometry, or promote the authored throw to a native
Destiny skill. The independent Java projection checker remains a separate step.
"""
import argparse
import hashlib
import json
from pathlib import Path


def sha(path):
    return hashlib.sha256(Path(path).read_bytes()).hexdigest()


def read(path):
    return json.loads(Path(path).read_text('utf-8-sig'))


def require(value, message):
    if not value:
        raise ValueError(message)


def record(path):
    path = Path(path).resolve()
    return dict(path=str(path), sha256=sha(path))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--index', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    index = read(args.index)
    require(index['passed'] and index['independent_checks'] == 162,
            'Frozen projection index or independent check count differs')
    inputs = [record(args.index)]
    for key in ('source_audit', 'before_source_audit', 'exact_production_diff', 'fixture',
                'independent_checker', 'independent_log', 'post_run_log',
                'counterfactual_diagnosis', 'report'):
        item = index[key]
        require(sha(item['path']) == item['sha256'], 'Frozen evidence changed: ' + key)
        inputs.append(item)
    log = Path(index['post_run_log']['path']).read_text('utf-8', errors='replace')
    require('[GuardianThrowFramingClientProbe] PASS' in log and 'BUILD SUCCESSFUL' in log,
            'Actual post-fix game did not finish successfully')
    log = Path(index['independent_log']['path']).read_text('utf-8')
    require('PASS GuardianThrowProjectionChecks: 162 checks;' in log,
            'Independent actual-render projection comparison missing')
    audit = read(index['source_audit']['path'])
    changed = [Path(row['path']).name for row in audit['sources'] if row['changed']]
    require(sorted(changed) == ['ArcFirstPersonRenderer.java', 'NativeGunFov.java']
            and len(audit['sources']) == 10
            and all(row.get('reconstructed_before_matches_frozen_sha')
                    for row in audit['sources'] if row['changed']),
            'Two-file fix or preserved-source scope differs')
    require(not any(index[k] for k in ('native_skill_animation_verified', 'full_hand_framing_verified',
                                       'post_fix_multiplayer_retested', 'counterfactual_is_actual_screenshot')),
            'Frozen projection evidence promoted beyond its actual scope')
    require([run['run_id'] for run in index['runs']] ==
            ['throw-framing-1791634149949', 'throw-framing-1791634469524'],
            'Actual before/after runs differ')
    pictures, runs = [], []
    for run, sample_count in zip(index['runs'], (419, 425)):
        receipt = run['receipt']
        require(sha(receipt['path']) == receipt['sha256'], 'Actual render receipt changed')
        data = read(receipt['path'])
        require(run['passed'] and data['passed'] and run['captures'] == len(data['captures']) == 30
                and run['samples'] == len(data['samples']) == sample_count
                and run['fixture_checks'] == 20, 'Actual six-cast fixture scope differs')
        inputs.append(receipt)
        for row in run['pngs']:
            require(sha(row['path']) == row['sha256'], 'Actual render PNG changed')
            pictures.append(dict(**row, run_id=run['run_id']))
        require(len(run['pngs']) == 30, 'Actual capture index is incomplete')
        runs.append(dict(run_id=run['run_id'], casts=6, captures=30, samples=sample_count))
    require(len(index['comparison']) == 30, 'Before/after comparison is incomplete')
    for row in index['comparison']:
        if row['target_elapsed'] == 24:
            require(abs(row['before_hand_fov'] - row['after_hand_fov']) < 1e-5,
                    'Ordinary hand projection did not return')
        else:
            require(row['after_hand_fov'] == 70, 'Skill takeover did not keep incoming hand lens')
    lookup = {(r['label'], r['target_elapsed']): r for r in index['comparison']}
    opening = lookup[('gun-ads-armor', 6)]
    require(opening['before_inside_vertices'] == 0 and opening['after_inside_vertices'] == 681,
            'Actual armor opening projection result differs')
    require(lookup[('gun-ads-armor', 11)]['after_hand_ndc'][1] < -1
            and lookup[('gun-ads-armor', 16)]['after_inside_vertices'] == 0,
            'Remaining manual-animation crop was lost from the report')
    result = dict(schema=1, passed=True, analysis_tool_sha256=sha(__file__),
        inputs=inputs, runs=runs, pictures=pictures, independent_projection_checks=162,
        real_post_fix_casts=6, real_post_fix_captures=30,
        actual_existing_manual_throw_hidden_gun_projection_fix_verified=True,
        game_assertion_receipts_and_completed_logs_verified=True,
        manual_png_review_required=True, visual_review_automatically_inferred=False,
        before_ads_armor_opening_visible_vertices=0, after_ads_armor_opening_visible_vertices=681,
        middle_hand_socket_below_viewport=True, late_arm_entirely_outside_viewport=True,
        native_skill_animation_verified=False, first_native_end_to_end_sample_verified=False,
        full_first_person_grip_framing_verified=False, post_fix_multiplayer_retested=False,
        all_weapon_fov_armor_scenarios_verified=False, counterfactual_is_actual_screenshot=False,
        limitations=index['limitations'])
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', 'utf-8')
    print('PASS actual six-cast FP projection correction: 30 post PNGs / 162 independent checks; middle/late crop remains; native sample 0')


if __name__ == '__main__':
    main()
