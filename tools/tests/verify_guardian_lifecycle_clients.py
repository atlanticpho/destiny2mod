"""Independently check actual lifecycle receipts; keep native acceptance separate."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def read(path):
    return json.loads(path.read_text('utf-8'))


def require(condition, message):
    if not condition:
        raise ValueError(message)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for name in ('host', 'observer', 'host-log', 'observer-log', 'reconciliation', 'output'):
        parser.add_argument('--' + name, type=Path, required=True)
    args = parser.parse_args()
    root = _project_path(Path(__file__)).resolve().parents[2]
    host, observer, launcher = read(args.host), read(args.observer), read(args.reconciliation)
    run = host['run_id']
    require(run == observer['run_id'] == launcher['run_id'] and run.startswith('lifecycle-'), 'Run identity differs')
    source = _project_path(root / 'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianLifecycleClientSmoke.java')
    runner = _project_path(root / 'tools/tests/run_guardian_lifecycle_clients.ps1')
    expected_sources = ((source, 'f9510548f5aacafa55b2c7ab42000ed96866766e27d3b490eb65c35143195b77'),
                        (runner, 'c9a360dfe85e1f89522a3a6cbe227f35ef45b34d65c44534762759c999e1b254'))
    for path, expected in expected_sources:
        require(sha(path) == expected, 'Actual lifecycle fixture/runner changed: ' + str(path))
    inputs, captures, checks = [], [], {}
    for role, receipt, path, log_path, count in (
            ('host', host, args.host, args.host_log, 11), ('observer', observer, args.observer, args.observer_log, 9)):
        base = (_project_path(root / ('build/guardian-lifecycle-' + role) / 'lifecycle-evidence')).resolve()
        require(path.resolve().parent == base, role + ' receipt is outside isolated evidence')
        require(receipt['role'] == role and receipt['passed'] and receipt['stage'] == 7, role + ' receipt did not pass')
        require(receipt['fixture_budget_reset_between_cases'] and receipt['native_skill_animation_verified'] is False,
                role + ' scope boundary differs')
        require(receipt['player_animator_installed'] and receipt['player_animator_version'] == '2.0.4+1.21.1',
                role + ' real optional animator missing')
        log = log_path.read_text('utf-8', errors='replace')
        require('[GuardianLifecycleClientSmoke] PASS role=' + role in log and 'BUILD SUCCESSFUL' in log,
                role + ' completed client log missing')
        recorded = launcher['roles'][role]
        require(recorded['sha256'] == sha(path) and recorded['log_sha256'] == sha(log_path), 'Launcher reconciliation input differs')
        require(len(receipt['captures']) == len(receipt['capture_views']) == len(receipt['capture_rendered_poses']) == count,
                role + ' capture scope differs')
        labels = set()
        for filename, view, pose in zip(receipt['captures'], receipt['capture_views'], receipt['capture_rendered_poses']):
            png = _project_path(Path(filename))
            png = (png if png.is_absolute() else base.parent / png).resolve()
            require(png.parent == base and png.read_bytes().startswith(b'\x89PNG\r\n\x1a\n'), 'Actual isolated PNG missing')
            prefix = run + '-' + role + '-'
            require(png.name.startswith(prefix), 'PNG belongs to another run')
            label = png.stem[len(prefix):]
            labels.add(label)
            stage = view['stage']
            active = label.endswith('-active')
            require(1 <= stage <= 6, 'Unexpected lifecycle stage')
            if active:
                action = 6 if stage == 2 else 3
                require(stage in (2, 4, 6) and view['action'] == action and view['motionActive'] and view['actionLayerActive'],
                        'Actual active view has no matching action layer')
                require(view['clip'] == ('pulse_throw' if stage == 2 else 'barricade') and
                        view['start'] + 5 <= view['time'] < view['start'] + view['duration'], 'Capture outside actual middle of action')
                require(any(p['stage'] == stage and all(p['packet'][k] == view[v] for k, v in (
                    ('entityId', 'entity'), ('action', 'action'), ('start', 'start'), ('duration', 'duration')))
                    for p in receipt['inbound_packets']), 'Actual rendered action lacks decoded wire evidence')
            else:
                require(view['action'] == 0 and not view['motionActive'] and not view['actionLayerActive'], 'Interrupted/finished action persists')
            expected_camera = 'THIRD_PERSON_BACK' if role == 'host' and active and stage in (4, 6) else 'FIRST_PERSON'
            require(view['camera'] == expected_camera, 'Actual camera differs')
            if role == 'observer' and stage == 5:
                require(view['entity'] == -1 and view['identity'] == 0 and not view['alive'], 'Observer still tracks transferred owner')
                # The last old model readback may remain when its entity is absent; it is not a current rendered owner pose.
            elif role == 'observer' or expected_camera == 'THIRD_PERSON_BACK':
                require(pose is not None and pose['stage'] == stage and abs(pose['time'] - view['time']) <= 1,
                        'Actual tracked model render missing')
                if active:
                    require(abs(pose['leftArmX']) > 1 if stage == 2 else abs(pose['bodyY']) > .2, 'Rendered action stayed idle')
                else:
                    require(max(abs(pose[k]) for k in ('bodyX', 'bodyY', 'bodyZ', 'leftArmY', 'rightArmY')) < 1e-4 and
                            max(abs(pose[k]) for k in ('leftArmX', 'leftArmZ', 'rightArmX', 'rightArmZ')) < .2,
                            'Finished tracked model retains cast pose')
            if stage in (1, 3, 5):
                require(view['clientGrenades'] == view['clientBarriers'] == 0, 'Interrupted entities still visible')
            if stage == 5 and role == 'host':
                require(view['dimension'] == 'minecraft:the_nether', 'Owner did not actually change client dimension')
            captures.append(dict(role=role, label=label, path=str(png), sha256=sha(png), actual_view=view, rendered_pose=pose))
        expected_labels = {'grenade-death-respawn-clean', 'grenade-after-respawn-active', 'grenade-after-respawn-clean',
                           'barricade-death-respawn-clean', 'barricade-after-respawn-active', 'barricade-after-respawn-clean',
                           'tracking-reentry-active', 'tracking-reentry-clean'}
        expected_labels.add('dimension-during-grenade-' + ('clean' if role == 'host' else 'dimension-clean'))
        if role == 'host':
            expected_labels.update(('grenade-death-death-clean', 'barricade-death-death-clean'))
        require(labels == expected_labels, 'Actual lifecycle scene coverage differs')
        checks[role] = dict(recorded=len(receipt['checks']), unique=len(set(receipt['checks'])), repeated_checks_are_not_independent_scenarios=True)
        inputs.extend(dict(path=str(p.resolve()), sha256=sha(p)) for p in (path, log_path))

    snapshots = host['server_snapshots']
    require(len(snapshots) == 12 and all(s['players'] == 2 and s['alive'] for s in snapshots), 'Actual two-player server snapshots missing')
    require(all(a['time'] <= b['time'] for a, b in zip(snapshots, snapshots[1:])), 'Server snapshots out of order')
    for stage in range(1, 7):
        group = [s for s in snapshots if s['stage'] == stage]
        require(len(group) == 2 and all(s['busy'] == s['cast'] == 0 for s in group), 'Server finished-state phase differs')
        if stage in (1, 3, 5):
            require(all(s['grenades'] == s['barriers'] == 0 and s['targetHealth'] == 200 for s in group), 'Interrupt caused late entity/damage')
        if stage in (1, 2, 5):
            require(group[0]['grenadeCooldown'] > group[1]['grenadeCooldown'] > 0, 'Spent grenade budget did not continue ticking')
        if stage == 2:
            require(all(s['targetHealth'] == 180 and s['grenades'] == 1 for s in group), 'Fresh post-respawn real grenade did not damage')
        if stage in (4, 6):
            require(all(s['barriers'] == 1 for s in group) and group[0]['classCooldown'] > group[1]['classCooldown'] > 0,
                    'Fresh real barrier did not deploy/spend budget')
        if stage == 3:
            require(all(s['classCooldown'] == 0 for s in group), 'Death-before-deploy unexpectedly charged class cooldown')
        if stage == 5:
            require(all(s['dimension'] == 'minecraft:the_nether' for s in group) and
                    group[0]['classCooldown'] > group[1]['classCooldown'] > 0, 'Cross-world cleanup refunded barrier budget')
    events = host['lifecycle_events']
    respawns = []
    for stage in (1, 3):
        group = [e for e in events if e['stage'] == stage]
        cast = next(e for e in group if e['event'] == 'cast-before-real-death')
        dead = next(e for e in group if e['event'] == 'owner-really-dead')
        early = next(e for e in group if e['event'] == 'real-start-tracking')
        respawn = next(e for e in group if e['event'] == 'real-player-respawn-event')
        require(cast['busy'] + cast['cast'] > 0 and dead['busy'] == dead['cast'] == 0 and
                cast['identity'] == dead['identity'] != respawn['identity'] == early['identity'] and
                group.index(early) < group.index(respawn), 'Actual respawn replacement/order not reproduced')
        death_view = next(v for v in host['capture_views'] if v['stage'] == stage and not v['alive'])
        clean_view = next(v for v in host['capture_views'] if v['stage'] == stage and v['alive'])
        require(death_view['screen'] == 'DeathScreen' and clean_view['identity'] != death_view['identity'], 'Actual client death/respawn replacement missing')
        require(sum(c['stage'] == stage and c['action'] == 'PERFORM_RESPAWN' for c in host['outbound_vanilla_commands']) == 1,
                'Actual vanilla PERFORM_RESPAWN packet missing')
        respawns.append(dict(stage=stage, old_server_identity=cast['identity'], new_server_identity=respawn['identity'],
                             old_client_identity=death_view['identity'], new_client_identity=clean_view['identity'],
                             early_tracking_before_respawn_event=True))
    dimension = next(e for e in events if e['event'] == 'owner-actually-transferred')
    before = next(e for e in events if e['event'] == 'cast-before-real-dimension')
    require(before['busy'] > 0 and before['dimension'] == 'minecraft:overworld' and dimension['dimension'] == 'minecraft:the_nether'
            and dimension['busy'] == dimension['cast'] == 0, 'Actual active cross-world cancellation missing')
    tracking = [e for e in events if e['stage'] == 6 and e['time'] >= host['tracking_original_start']]
    names = [e['event'] for e in tracking]
    require(names == ['tracking-original-cast', 'viewer-moved-out', 'real-stop-tracking', 'viewer-moved-back', 'real-start-tracking'],
            'Actual tracking leave/reentry event order differs')
    require(tracking[-1]['cast'] > 0 and tracking[-1]['time'] > tracking[0]['time'], 'Reentry was outside original active cast')
    original_start = host['tracking_original_start']
    for role, receipt in (('host', host), ('observer', observer)):
        starts = [p['packet'] for p in receipt['inbound_packets'] if p['packet']['action'] != 0]
        require(len(starts) == (6 if role == 'host' else 7), role + ' actual action wire count differs')
        for stage, kind in ((1, 6), (2, 6), (3, 3), (4, 3), (5, 6), (6, 3)):
            require(any(p['stage'] == stage and p['packet']['action'] == kind for p in receipt['inbound_packets']), 'Cast wire stage missing')
        reentry = [p['packet'] for p in receipt['inbound_packets'] if p['stage'] == 6 and p['packet']['action'] == 3]
        require(len(reentry) == (1 if role == 'host' else 2) and all(p['start'] == original_start and p['duration'] == 30 for p in reentry),
                'Tracking replay restarted action instead of preserving original time')
    host_actions = {(p['packet']['entityId'], p['packet']['action'], p['packet']['start'], p['packet']['duration'])
                    for p in host['inbound_packets'] if p['packet']['action'] != 0}
    observer_actions = {(p['packet']['entityId'], p['packet']['action'], p['packet']['start'], p['packet']['duration'])
                        for p in observer['inbound_packets'] if p['packet']['action'] != 0}
    require(host_actions == observer_actions, 'Owner/observer action start/duration differs')
    require(launcher['passed'] and launcher['original_wrapper_exit'] == 1 and launcher['games_rerun'] is False and
            launcher['new_runner_handle_fix_verified_by_minimal_process_repro'], 'Launcher exit limitation was hidden/changed')
    require(all(r['child_process_exit_code'] == 'unavailable from original wrapper' for r in launcher['roles'].values()),
            'Unavailable original child exit was promoted')
    report = dict(passed=True, run_id=run, analysis_tool_sha256=sha(_project_path(Path(__file__))),
        inputs=inputs + [dict(path=str(args.reconciliation.resolve()), sha256=sha(args.reconciliation))],
        fixture_sources=[dict(path=str(p), sha256=sha(p)) for p, _ in expected_sources],
        captures=captures, checks=checks, actual_scenarios=6, actual_server_snapshots=len(snapshots),
        respawn_replacements=respawns, tracking_original_start=original_start,
        actual_existing_arc_real_death_respawn_dimension_tracking_reentry_verified=True,
        original_wrapper_exit=1, original_child_process_exit_unavailable=True,
        game_assertion_receipts_and_completed_gradle_logs_verified=True,
        native_skill_animation_verified=False, first_native_end_to_end_sample_verified=False,
        all_multiplayer_scenarios_verified=False, moving_or_weapon_pose_compatibility_verified=False,
        limits=['Existing authored Arc grenade and barricade only; six bounded real scenarios.',
                'Per-case fixture budget resets do not prove natural complete cooldown recovery.',
                'Deployed final barrier is the intended positive case; cancelled barrier is counted in all loaded server worlds.',
                'A stale last model readback is not accepted as a rendered absent entity.',
                'No arbitrary reorder, native event/pose equivalence, weapon grip or first-person framing quality acceptance.'])
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('PASS actual lifecycle receipts: six scenarios, 20 PNGs; native and full multiplayer acceptance false')


if __name__ == '__main__':
    main()
