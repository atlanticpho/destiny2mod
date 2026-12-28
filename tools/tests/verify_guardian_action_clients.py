"""Check two real-client Arc regression receipts without upgrading native skill status."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path


def read(path):
    return json.loads(path.read_text('utf-8'))


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--host', type=Path, required=True)
    parser.add_argument('--observer', type=Path, required=True)
    parser.add_argument('--host-log', type=Path, required=True)
    parser.add_argument('--observer-log', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    root = _project_path(Path(__file__)).resolve().parents[2]
    host, observer = read(args.host), read(args.observer)

    def require(value, message):
        if not value:
            raise ValueError(message)

    require(host['run_id'] == observer['run_id'] and host['run_id'].startswith('action-'), 'Two-client run identities differ')
    run = host['run_id']
    evidence, all_captures = [], []
    labels = {1: 'grenade-fp', 2: 'grenade-tp', 3: 'grenade-cancel-before-release',
              4: 'barricade', 5: 'barricade-cancel-deployed'}
    entity_ids = set()
    for role, receipt, receipt_path, log_path in (
            ('host', host, args.host, args.host_log), ('observer', observer, args.observer, args.observer_log)):
        require(receipt['role'] == role and receipt['passed'] and receipt['stage'] == 6 and receipt.get('error') is None,
                role + ' did not finish actual assertions')
        require(receipt['fixture_budget_reset_between_cases'] and not receipt['native_skill_animation_verified'],
                role + ' scope/budget reset boundary changed')
        require(receipt.get('player_animator_installed') is True, role + ' did not load the existing third-person animator')
        base = _project_path(root / ('build/guardian-action-' + role) / 'action-evidence')
        require(receipt_path.resolve().parent == base, role + ' receipt is outside the isolated directory')
        log = log_path.read_text('utf-8', errors='replace')
        require('[GuardianActionClientSmoke] PASS role=' + role in log and 'BUILD SUCCESSFUL' in log,
                role + ' completed run log is missing')
        require(len(receipt['captures']) == len(receipt['capture_views']) == len(receipt['capture_rendered_poses']) == 8,
                role + ' capture/rendered-pose scope differs')
        actual_labels = set()
        for filename, view, rendered in zip(receipt['captures'], receipt['capture_views'], receipt['capture_rendered_poses']):
            path = _project_path(Path(filename))
            path = (path if path.is_absolute() else base.parent / path).resolve()
            require(path.parent == base and path.read_bytes().startswith(b'\x89PNG\r\n\x1a\n'), role + ' actual PNG is missing/outside evidence')
            stage = view['stage']
            require(stage in labels, role + ' capture stage is outside the five real scenarios')
            prefix = run + '-' + role + '-'
            require(path.name.startswith(prefix) and path.suffix == '.png', role + ' capture belongs to a different run')
            label = path.stem[len(prefix):]
            require(label.startswith(labels[stage] + '-'), role + ' capture label differs from actual stage')
            suffix = label[len(labels[stage]) + 1:]
            actual_labels.add(label)
            entity_ids.add(view['entity'])
            third_person = role == 'host' and (stage == 2 or stage == 4 and suffix == 'active')
            require(view['camera'] == ('THIRD_PERSON_BACK' if third_person else 'FIRST_PERSON'),
                    role + ' actual camera differs from the requested owner/observer scene')
            if suffix == 'active':
                expected_action = 3 if stage == 4 else 6
                require(stage in (1, 2, 4) and view['action'] == expected_action and view['motionActive'] and view['actionLayerActive']
                        and view['clip'] == ('barricade' if stage == 4 else 'pulse_throw')
                        and view['start'] + (8 if stage == 4 else 5) <= view['time'] < view['start'] + view['duration'],
                        role + ' screenshot is outside the required middle of the action')
                require(any(p['packet']['entityId'] == view['entity'] and p['packet']['action'] == view['action']
                            and p['packet']['start'] == view['start'] and p['packet']['duration'] == view['duration']
                            for p in receipt['inbound_packets']), role + ' active motion lacks matching decoded real wire packet')
            else:
                require(view['action'] == 0 and not view['motionActive'] and not view['actionLayerActive']
                        and (view['clip'] == '' or view['time'] >= view['start'] + view['duration']),
                        role + ' ending/cancel capture still has an action motion')
                require(suffix == ('deployed' if role == 'host' and stage == 4 else 'clean'), role + ' ending capture label differs')
                if stage == 4:
                    require(view['clientBarriers'] == 1, role + ' did not observe the actual deployed barrier')
                if stage in (3, 5):
                    require(view['clientGrenades'] == view['clientBarriers'] == 0, role + ' cancelled entities remain visible')
            if role == 'observer' or third_person:
                require(rendered is not None and rendered['stage'] == stage and abs(rendered['time'] - view['time']) <= 1,
                        role + ' did not capture an actual model render for this scene')
                if suffix == 'active':
                    require(abs(rendered['leftArmX']) > 1 if stage in (1, 2) else abs(rendered['bodyY']) > .2,
                            role + ' rendered model stayed at the idle pose during the motion')
                else:
                    require(max(abs(rendered[k]) for k in ('bodyX', 'bodyY', 'bodyZ', 'leftArmY', 'rightArmY')) < 1e-4
                            and max(abs(rendered[k]) for k in ('leftArmX', 'leftArmZ', 'rightArmX', 'rightArmZ')) < .2,
                            role + ' actual rendered ending/cancel pose retains the cast')
            all_captures.append(dict(role=role, label=label, path=str(path), sha256=sha(path), actual_view=view,
                                     actual_rendered_model_pose=rendered))
        expected = {labels[s] + '-' + ('deployed' if role == 'host' and s == 4 else 'clean') for s in labels}
        expected.update(labels[s] + '-active' for s in (1, 2, 4))
        require(actual_labels == expected, role + ' scene/capture coverage differs')
        evidence.extend(dict(path=str(p.resolve()), sha256=sha(p)) for p in (receipt_path, log_path))
    require(len(entity_ids) == 1, 'Owner action entity differs between captures')
    owner_entity = next(iter(entity_ids))
    for role, receipt in (('host', host), ('observer', observer)):
        packets = receipt['inbound_packets']
        for stage, kind in ((1, 6), (2, 6), (3, 6), (3, 0), (4, 3)):
            require(any(p['stage'] == stage and p['packet']['entityId'] == owner_entity and p['packet']['action'] == kind for p in packets),
                    role + ' lacks actual cast/STOP wire evidence for stage ' + str(stage))
    observer_wire = {(r['packet']['entityId'], r['packet']['action'], r['packet']['start'], r['packet']['duration'])
                     for r in observer['inbound_packets']}
    paired = []
    for row in host['inbound_packets']:
        packet = row['packet']
        if packet['entityId'] != owner_entity or packet['action'] == 0:
            continue
        key = (packet['entityId'], packet['action'], packet['start'], packet['duration'])
        require(key in observer_wire, 'Owner and observer did not receive the same action/start/duration')
        paired.append(dict(stage=row['stage'], entity=key[0], action=key[1], start=key[2], duration=key[3]))
    snapshots = host['server_snapshots']
    require(len(snapshots) >= 5 and all(s['players'] == 2 for s in snapshots), 'Real two-player server snapshots are missing')
    require(all(a['time'] <= b['time'] for a, b in zip(snapshots, snapshots[1:])), 'Server snapshots are out of scenario order')
    groups = []
    for s in snapshots:
        if s['element'] == 'SOLAR':
            kind = 'cancel_before_release' if s['classCooldown'] == 0 else 'cancel_deployed'
        else:
            kind = 'deployed' if s['barriers'] == 1 else 'released'
        if not groups or groups[-1][0] != kind:
            groups.append((kind, []))
        groups[-1][1].append(s)
    require([g[0] for g in groups] == ['released', 'cancel_before_release', 'deployed', 'cancel_deployed'],
            'Actual server scenario ordering differs')
    require(len(groups[0][1]) >= 2 and all(s['targetHealth'] < 200 and s['grenadeCooldown'] > 0 for s in groups[0][1]),
            'Positive real grenade damage/spent charge is missing')
    require(all(s['targetHealth'] == 200 and s['grenades'] == s['barriers'] == s['busy'] == 0 and s['grenadeCooldown'] > 0
                for s in groups[1][1]), 'Cancel before release caused late damage/entity or refunded its charge')
    require(all(s['barriers'] == 1 and s['classCooldown'] > 0 for s in groups[2][1]), 'Real deployed barrier/cooldown is missing')
    require(all(s['barriers'] == s['grenades'] == s['cast'] == 0 and s['classCooldown'] > 0 for s in groups[3][1]),
            'Deployed barrier cancellation left residue/refunded its charge')
    source = _project_path(root / 'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/GuardianActionClientSmoke.java')
    runner = _project_path(root / 'tools/tests/run_guardian_action_clients.ps1')
    animator = _project_path(root / 'build/playeranimator-compat/player-animation-lib-forge-2.0.4+1.21.1.jar')
    report = dict(passed=True, run_id=run, inputs=evidence,
                  analysis_tool_sha256=sha(_project_path(Path(__file__))),
                  fixture=dict(path=str(source), sha256=sha(source)), runner=dict(path=str(runner), sha256=sha(runner)),
                  existing_optional_animator=dict(path=str(animator), sha256=sha(animator),
                      host_version=host.get('player_animator_version'), observer_version=observer.get('player_animator_version')),
                  captures=all_captures, paired_owner_observer_actions=paired, server_snapshots=len(snapshots),
                  player_animator_installed_on_both_clients=True,
                  actual_existing_arc_owner_fp_tp_remote_tracking_verified=True,
                  actual_existing_arc_cancel_before_release_and_deployed_cleanup_verified=True,
                  native_skill_animation_verified=False, all_multiplayer_scenarios_verified=False,
                  first_native_end_to_end_sample_verified=False, passive_effects_verified=False,
                  fixture_budget_reset_between_cases=True,
                  limits=['Existing authored Arc grenade and barricade only.',
                          'Per-case fixture budget resets do not demonstrate natural cooldown recovery.',
                          'Decoded wire and screenshots do not establish native source binding or event timing.',
                          'No moving/aiming/shooting/reloading, death, dimension transfer or arbitrary reorder acceptance.'])
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('PASS two real-client existing Arc receipt; 16 captured frames; native sample and full multiplayer false')


if __name__ == '__main__':
    main()
