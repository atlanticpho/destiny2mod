"""Verify actual lift/throw server sends before and after the bounded stop fix.

The real GameTests exercise production skill methods and their packet sends;
the same production client sequence decides acceptance. This evidence does not
assert that a game client rendered the result. That is a separate two-client run.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path


def read(path):
    return json.loads(_project_path(Path(path)).read_text('utf-8-sig'))


def sha(path):
    return hashlib.sha256(_project_path(Path(path)).read_bytes()).hexdigest()


def require(value, message):
    if not value:
        raise ValueError(message)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--index', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    root = _project_path(Path(__file__)).resolve().parents[2]
    index = read(args.index)
    require(index['passed'] and (index['before_required_passed'], index['before_required_failed'],
            index['after_required_passed'], index['after_required_failed']) == (1, 2, 3, 0),
            'Actual failure-before/pass-after scope differs')
    inputs = [dict(path=str(args.index.resolve()), sha256=sha(args.index))]

    def keep(item):
        require(sha(item['path']) == item['sha256'], 'Frozen stop evidence changed: ' + item['path'])
        inputs.append(item)

    for name in ('exact_diff', 'baseline_log', 'post_log', 'fixture_preparation_failure_log',
                 'test_source', 'template', 'report'):
        keep(index[name])
    baseline = _project_path(Path(index['baseline_log']['path'])).read_text('utf-8', errors='replace')
    post = _project_path(Path(index['post_log']['path'])).read_text('utf-8', errors='replace')
    require('2 required tests failed' in baseline and 'All 3 required tests passed' in post
            and 'BUILD SUCCESSFUL' in post, 'Actual GameTest logs do not substantiate the counterexample and fix')
    require(len(index['sources']) == 4, 'Bounded production fix differs')
    for row in index['sources']:
        keep(dict(path=row['snapshot'], sha256=row['sha256']))
        keep(row['after'])
    for phase in ('before', 'after'):
        for scenario, row in index[phase].items():
            keep(row['receipt'])
            receipt = read(row['receipt']['path'])
            require(receipt['scenario'] == scenario and receipt['facts'] == row['facts']
                    and receipt['packets'] == row['packets'], 'Actual server receipt differs from frozen index')
            require(all(set(packet) == {'entityId', 'action', 'start', 'duration', 'dx', 'dz'}
                        for packet in row['packets']), 'Wire field count changed')
    before = index['before']['lift-then-grenade-landing']
    after = index['after']['lift-then-grenade-landing']
    require([p['action'] for p in before['packets']] == [5, 6, 0]
            and [p['action'] for p in after['packets']] == [5, 6, 50], 'Real lift/throw/landing sends differ')
    require(before['facts']['stop_would_end_replacement_throw']
            and not after['facts']['stop_would_end_replacement_throw']
            and before['facts']['actual_grenade_released'] and after['facts']['actual_grenade_released'],
            'Actual contradictory server release/client stop counterexample was lost')
    require(after['packets'][0]['start'] == after['packets'][1]['start'] == after['packets'][2]['start'],
            'Strong same-tick replacement control differs')
    facts = after['facts']
    require(facts['spent_cooldown'] == 900 and facts['remaining_cooldown'] == 893,
            'Actual single budget spend/release check differs')
    require(index['after']['own-lift-landing']['facts']['stop_ends_own_lift']
            and index['after']['own-lift-landing']['facts']['remaining_lift_ticks'] == 0,
            'Matching own-lift positive control failed')
    order = index['after']['stop-before-lift-start']['facts']
    require(not order['stop_ends_unrelated_throw'] and not order['late_lift_start_revived']
            and order['same_tick_throw_accepted'], 'Real stop/start delivery-order control failed')
    require(index['wire_fields'] == 6 and index['protocol_version'] == '18'
            and not any(index[k] for k in ('all_STOP0_instance_ordering_resolved',
                        'actual_multiplayer_visual_verified', 'native_release_event_time_verified')),
            'Bounded ownership fix promoted to global protocol/native/multiplayer acceptance')
    build = _project_path(root / 'build/guardian-loadout-build.log')
    log = build.read_text('utf-8', errors='replace')
    require(all(name in log for name in ('> Task :runGuardianSkillGameTest', '> Task :runGuardianActionSyncGameTest',
                '> Task :runGuardianLoadoutGameTest', '> Task :runGuardianStopOwnershipGameTest', '> Task :jar'))
            and log.count('All 7 required tests passed') == 2
            and 'All 14 required tests passed' in log and 'All 3 required tests passed' in log
            and 'BUILD SUCCESSFUL' in log, 'Current unified 31-test build is missing')
    keep(dict(path=str(build), sha256=sha(build)))
    result = dict(schema=1, passed=True, analysis_tool_sha256=sha(__file__), inputs=inputs,
        failed_before=2, bounded_stop_ownership_regressions_passed=3, current_unified_server_tests_passed=31,
        actual_production_lift_throw_landing_same_tick_counterexample_verified=True,
        actual_production_release_and_single_budget_spend_verified=True,
        matching_lift_landing_still_ends_visual=True, stopped_lift_cannot_revive=True,
        same_tick_replacement_throw_survives=True, client_decision_uses_production_sequence=True,
        actual_multiplayer_visual_verified=False, all_STOP0_instance_ordering_resolved=False,
        native_skill_animation_verified=False, first_native_end_to_end_sample_verified=False,
        native_release_event_time_verified=False, wire_fields=6, protocol_version='18')
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, indent=2) + '\n', 'utf-8')
    print('PASS actual same-tick lift/throw/landing fix: before 2 failures, after 3 passes; unified server 31; real-client visuals and native sample remain separate')


if __name__ == '__main__':
    main()
