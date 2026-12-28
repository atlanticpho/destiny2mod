"""Restore legacy GL02 root precision after replaying its owned source controls.

The legacy converted/rig.json layout predates player_assembly. Its decoded NPZ
does not record a sample SHA, so a new hash alone is not admission evidence:
every selected cached sample is first reproduced from original clip/rig bytes
and its existing explicit holding transform. Only two-decimal-equivalent root
channels are replaced. Hands, parts, audio, time keys and BB remain untouched.
"""
import argparse
import copy
import json
import struct
from pathlib import Path
from managed_research import bounded_research,snapshot_copy
from source_export_guards import require_legacy_export_safe

import numpy as np

from complete_mountaintop_motion import rebase_controls
from decode_latest import LatestRuntime, array
from export_animations import local_channels
from inspect_clips import inspect
from refresh_idle_precision import ACTIONS, ALIASES, KINDS, checked, desired_clips, protected, replace_channel, source_sample
from source_motion import read, sha, write


def equal_samples(actual, expected, label):
    """Deterministic native replay must be byte-value equal, not visually close."""
    actual, expected = np.asarray(actual), np.asarray(expected)
    if actual.shape != expected.shape or not np.array_equal(actual, expected):
        raise ValueError('Original replay differs from cached ' + label)


def replay_legacy(root, tags, oracle):
    """Verify complete selected samples, including original GL02 holding basis."""
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None, None, operation='refresh_legacy_root_precision.replay_legacy')
    root = Path(root); source = root / 'source'; decoded = root / 'animation_research/decoded'
    report_path = decoded / 'decode_report.json'; report = read(report_path)
    rt = LatestRuntime(source, report['rig'], report['skeleton'], Path(oracle))
    for field in ('rig_sha256', 'skeleton_sha256', 'backend_sha256'):
        if report[field] != rt.provenance[field]:
            raise ValueError('Legacy source/backend changed: ' + field)
    if read(source / 'first_person_skeleton.json') != rt.skeleton_rows:
        raise ValueError('Legacy first-person skeleton does not match owned bytes')
    records = {row['tag']: row for row in report['clips']}; runtimes = {}; rows = {}; owned_files = {}
    def original_bytes(tag):
        path = source / 'raw' / (tag + '.bin')
        if tag in records: checked(path, records[tag]['sha256'], 'owned original legacy reference')
        data = path.read_bytes(); owned_files[str(path)] = sha(data); return data
    def reference_controls(evaluator, tag, phase, sparse=False):
        data = original_bytes(tag); header = inspect(data, tag)
        return evaluator.decode_controls(data, header, phase, missing_controls=evaluator.rest) if sparse else evaluator.decode(data, header, phase)[0]
    for tag in sorted(tags):
        row = records[tag]; path = decoded / (tag + '.npz')
        data_path = source / 'raw' / (tag + '.bin')
        checked(data_path, row['sha256'], 'owned legacy clip')
        data = original_bytes(tag); header = inspect(data, tag)
        sprint = row.get('retarget_policy') == 'retargeted original 109 hold * inverse(111 start) * original 111 control'
        jump = row.get('retarget_policy') == 'target_hold * inverse(source_jump_start) * original_control'
        if (header['mode_raw'] != 0 and not sprint) or row['mode_raw'] != 0:
            raise ValueError('Legacy additive clip has no admitted existing composition')
        with np.load(path) as npz:
            cached = {k: npz[k].copy() for k in npz.files}
        times = np.linspace(0, 1, (header['frames'] - 1) * row['samples_per_frame'] + 1)
        equal_samples(cached['normalized_times'], times, tag + ' time grid')
        source_rt = rt; basis = None; count = None; evidence = {}
        if 'retarget_policy' in row:
            if row['retarget_policy'] not in (
                    'target_hold * inverse(source_hold) * original_control; GL02 internal rest',
                    'retargeted original 109 hold * inverse(111 start) * original 111 control',
                    'target_hold * inverse(source_jump_start) * original_control'):
                raise ValueError('Unsupported existing legacy holding adapter ' + tag)
            if not jump and (row.get('retarget_rig') != report['rig'] or row.get('common_controls') != 73):
                raise ValueError('Unverified legacy common-control contract')
            key = (report['rig'], report['skeleton']) if jump else (row['source_rig'], row['source_skeleton'])
            if key not in runtimes:
                runtimes[key] = rt if jump else LatestRuntime(source, *key, Path(oracle))
            source_rt = runtimes[key]; count = rt.count if jump else row['common_controls']; descriptors = []
            for rig_tag in (key[0], report['rig']):
                raw = (source / 'raw' / (rig_tag + '.bin')).read_bytes()
                body = 24 + struct.unpack_from('<q', raw, 24)[0]
                at = array(raw, body + 0xb8); descriptors.append(raw[at:at + count * 52])
            if descriptors[0] != descriptors[1] or (not jump and sha(descriptors[0]) != row['shared_descriptor_sha256']):
                raise ValueError('Legacy common-control descriptors changed')
            equal_samples(source_rt.rest[:count], rt.rest[:count], 'common control rest')
            if source_rt.skeleton_rows[:count] != rt.skeleton_rows[:count]:
                raise ValueError('Legacy common skeleton binding changed')
            for block in header['blocks']:
                if block['dynamic'] and any(i >= count for mask in block['channel_masks'] for i in mask):
                    raise ValueError('Original shared clip animates unmatched weapon internals')
            if sprint:
                # This is the exact old adapter, not a new layer schedule:
                # rebase source109 hold to target reload hold, then attach the
                # original111 layer delta using its explicitly supplied rest.
                common = reference_controls(source_rt, '80A8A10B', 0.)[:count]
                target = reference_controls(rt, row['target_hold_clip'], row['target_hold_time'])[:count]
                source_hold = reference_controls(source_rt, row['source_hold_clip'], row['source_hold_time'], True)[:count]
                bases = [reference_controls(source_rt, tag, 0., True)[:count], rebase_controls(source_hold, common, target)]
            else:
                bases = [reference_controls(evaluator, base_tag, phase)[:count] for base_tag, phase, evaluator in (
                    (row['source_hold_clip'], row['source_hold_time'], source_rt),
                    (row['target_hold_clip'], row['target_hold_time'], rt))]
            basis = bases
            equal_samples(cached['source_base_controls'], basis[0], tag + ' source holding basis')
            equal_samples(cached['target_base_controls'], basis[1], tag + ' target holding basis')
            evidence = dict(policy=row['retarget_policy'], source_rig=source_rt.provenance,
                source_hold_clip=row['source_hold_clip'], source_hold_time=row['source_hold_time'],
                target_hold_clip=row['target_hold_clip'], target_hold_time=row['target_hold_time'],
                shared_descriptor_sha256=sha(descriptors[0]), sparse_rest_explicitly_composed=sprint)
        for i, phase in enumerate(times):
            if sprint:
                original = source_rt.decode_controls(data, header, float(phase), missing_controls=source_rt.rest); pose = None
            else:
                original, pose = source_rt.decode(data, header, float(phase))
            controls = original
            if basis is not None:
                equal_samples(cached['shared_original_controls'][i], original, tag + ' original controls')
                controls = rt.rest.copy()
                controls[:count] = rebase_controls(original[:count], basis[0], basis[1])
                pose = rt.evaluate(controls)
            equal_samples(cached['controls'][i], controls, tag + ' controls at ' + str(i))
            equal_samples(cached['object_poses'][i], pose, tag + ' object pose at ' + str(i))
        rows[tag] = dict(source=str(path), sample_sha256=sha(path.read_bytes()), samples=len(times),
            original_clip_sha256=row['sha256'], native_replay_value_error=0.0,
            target_rig=rt.provenance, existing_mapping=evidence)
        print(tag, len(times), 'owned native replay samples verified', flush=True)
    return rows, rt.skeleton_rows, dict(decode_report=str(report_path), decode_report_sha256=sha(report_path.read_bytes()), original_reference_files=owned_files)


@bounded_research('legacy-root-precision',per_slug=True,
                  admission=lambda:require_legacy_export_safe(None,None,operation='refresh_legacy_root_precision.refresh'))
def refresh(root, slug, resources, output, oracle, apply=False, actions=None):
    root, resources, output = map(Path, (root, resources, output)); output = output / slug
    if apply and (output / 'report.json').exists():
        raise ValueError('Use a fresh legacy apply output to preserve original backups')
    asset = resources / 'assets/destiny2_gunpack'; runtime = read(asset / 'native' / (slug + '_runtime.json'))
    requested_actions = ACTIONS if actions is None else tuple(actions)
    if not requested_actions: raise ValueError('Legacy precision action scope is empty')
    rig_path = root / 'converted/rig.json'; rig = read(rig_path); names = desired_clips(runtime, requested_actions)
    ads_tags = {row['tag'] for row in read(root / 'animation_research/ads_fire_decoded/report.json')['clips']}
    legacy_tags = {name[7:].upper() for name in names if name[7:].upper() not in ads_tags}
    legacy, skeleton, replay = replay_legacy(root, legacy_tags, oracle)
    root_bone = next(b for b in rig['source'] if b['parent'] == -1); bone = rig['bone_names'][str(root_bone['index'])]
    root_rig = copy.deepcopy(rig); root_rig['source'] = [root_bone]; root_rig['hands'] = {}
    sources = {}
    for name, actions in names.items():
        tag = name[7:].upper(); bones = skeleton
        if tag in legacy:
            entry = legacy[tag]; sample = Path(entry['source']); provenance = dict(route='legacy_owned_native_replay', **entry)
            checked(sample, entry['sample_sha256'], 'native-replayed legacy samples')
        else:
            sample, bones, provenance = source_sample(root, slug, tag)
        with np.load(sample) as cached:
            channels, error, _ = local_channels(cached['object_poses'], bones, root_rig, 2)
            times = cached['normalized_times'].copy()
        if error > 1e-5: raise ValueError('Legacy root runtime transform did not close')
        sources[name] = dict(channels=channels[bone], times=times, source=str(sample),
            source_sha256=sha(sample.read_bytes()), actions=sorted(actions), roundtrip_error=error, provenance=provenance)
    directories = [asset / 'animations', root / 'converted/animations', root / 'converted/first_person/animations',
        root / 'resourcepack/assets/destiny2_gunpack/animations']
    pending = []; checks = []; file_rows = []; rejected = []; active_path = asset / 'animations' / (slug + '.animation.json')
    display_path = asset / 'display/guns' / (slug + '_display.json')
    if read(display_path)['animation'] != 'destiny2_gunpack:' + slug:
        raise ValueError('Legacy adapter requires an explicitly matched display animation resource')
    for directory in directories:
        for filename in (slug + '.animation.json', slug + '_native.animation.json'):
            path = directory / filename
            if not path.exists(): continue
            data = read(path); old = copy.deepcopy(data); animations = data['animations']; updates = {}; allowed = set()
            for name, entry in sources.items():
                if name not in animations: continue
                animation = animations[name]; track = animation.get('bones', {}).get(bone); metrics = []
                if set(track or {}) != set(KINDS): raise ValueError('Unsupported legacy root channel set')
                new = copy.deepcopy(track)
                for kind, values in entry['channels'].items():
                    try:
                        new[kind], metric = replace_channel(track[kind], values, entry['times'], animation['animation_length'])
                        metrics.append(dict(channel=kind, **metric))
                    except ValueError as exc:
                        rejected.append(dict(file=str(path), clip=name, channel=kind, reason=str(exc), actual_loaded=path == active_path))
                if metrics:
                    updates[name] = new; allowed.add(name)
                    checks.append(dict(file=str(path), actual_loaded=path == active_path, clip=name,
                        source=entry['source'], actions=entry['actions'], channels=metrics))
            for name in set(requested_actions) & animations.keys():
                matches = [n for n in updates if old['animations'][n]['bones'][bone] == old['animations'][name].get('bones', {}).get(bone)
                    and old['animations'][n]['animation_length'] == old['animations'][name]['animation_length']]
                if not matches: continue
                if any(updates[n] != updates[matches[0]] for n in matches[1:]):
                    rejected.append(dict(file=str(path), clip=name, reason='Ambiguous rounded alias', actual_loaded=path == active_path)); continue
                updates[name] = copy.deepcopy(updates[matches[0]]); allowed.add(name)
            for name, track in updates.items(): animations[name]['bones'][bone] = track
            if protected(old, bone, allowed) != protected(data, bone, allowed):
                raise AssertionError('Legacy precision modified protected fields')
            changed = [name for name in allowed if old['animations'][name]['bones'][bone] != animations[name]['bones'][bone]]
            row = dict(file=str(path), actual_loaded=path == active_path, changed_clips=sorted(changed),
                before_sha256=sha(path.read_bytes()), preserved_non_root_fields=True)
            if changed:
                staged = output / 'staged' / (str(len(pending)).zfill(2) + '-' + path.name); write(staged, data)
                row['after_sha256'] = sha(staged.read_bytes()); pending.append((path, row['before_sha256'], staged))
            else: row['after_sha256'] = row['before_sha256']
            file_rows.append(row)
    # Profiles in this layout do not record animation SHA. Update any publisher
    # that does, only if its old hash uniquely identifies a changed own copy.
    hash_updates = {}
    for row in file_rows:
        if row['before_sha256'] != row['after_sha256']:
            hash_updates.setdefault(row['before_sha256'], set()).add(row['after_sha256'])
    profiles = {asset / 'native' / (slug + '_runtime.json'), root / 'converted/native' / (slug + '_runtime.json'),
        root / 'resourcepack/assets/destiny2_gunpack/native' / (slug + '_runtime.json')}
    for path in sorted(profiles):
        if not path.exists(): continue
        profile = read(path); matches = hash_updates.get(profile.get('animation_sha256'), set())
        if not matches: continue
        if len(matches) != 1: raise ValueError('Ambiguous legacy animation provenance hash')
        profile['animation_sha256'] = next(iter(matches))
        staged = output / 'staged' / (str(len(pending)).zfill(2) + '-' + path.name); write(staged, profile)
        pending.append((path, sha(path.read_bytes()), staged))
    if any(row['actual_loaded'] for row in rejected): raise ValueError('Actual legacy animation did not pass complete source equivalence')
    if apply:
        for path, digest in replay.get('original_reference_files', {}).items():
            checked(Path(path), digest, 'original legacy reference before mutation')
        for entry in sources.values():
            checked(Path(entry['source']), entry['source_sha256'], 'admitted source samples before mutation')
        for path, digest, _ in pending:
            if sha(path.read_bytes()) != digest: raise ValueError('File changed during legacy staging')
        for i, (path, _, staged) in enumerate(pending):
            backup = output / 'before' / (str(i).zfill(2) + '-' + path.name)
            backup.parent.mkdir(parents=True, exist_ok=True); snapshot_copy(path,backup); path.write_bytes(staged.read_bytes())
    result = dict(schema=1, weapon=slug, source_root=str(root), bone=bone, rig_path=str(rig_path),
        rig_sha256=sha(rig_path.read_bytes()), actual_loaded_animation=str(active_path.resolve()),
        display_sha256=sha(display_path.read_bytes()), replay=replay, source_clips={n:{k:v for k,v in e.items() if k not in ('channels','times')} for n,e in sources.items()},
        requested_actions=list(requested_actions), runtime_decimal_places=8, files=len(pending), applied=apply,
        changes=file_rows, checks=checks, rejected=rejected, bb_modified=False, hand_tracks_modified=False,
        part_tracks_modified=False, audio_or_timeline_modified=False, actual_client_verified=False)
    write(output / 'report.json', result); return result


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__); parser.add_argument('root', type=Path)
    parser.add_argument('--weapon', required=True); parser.add_argument('--resources', type=Path, default=Path('src/main/resources'))
    parser.add_argument('--output', type=Path, required=True); parser.add_argument('--oracle-directory', type=Path, required=True)
    parser.add_argument('--actions', help='Comma-separated explicit action scope; defaults to idle/fire only')
    parser.add_argument('--apply', action='store_true'); args = parser.parse_args()
    report = refresh(args.root, args.weapon, args.resources, args.output, args.oracle_directory, args.apply,
        tuple(args.actions.split(',')) if args.actions else None)
    print(json.dumps(dict(weapon=report['weapon'], files=report['files'], applied=report['applied'],
        actual_clips=sum(row['actual_loaded'] for row in report['checks']), rejected=len(report['rejected']))))
