"""Read-only verification of legacy precision reports against current sources."""
import argparse
from pathlib import Path

import numpy as np

from export_animations import local_channels, runtime_number
from refresh_idle_precision import checked, protected
from source_motion import read, sha, write


def audit(report_path, resources, snapshots=None):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    report_path = Path(report_path); result = read(report_path); root = Path(result['source_root'])
    snapshots = {} if snapshots is None else snapshots
    rig = read(result['rig_path']); checked(Path(result['rig_path']), result['rig_sha256'], 'legacy MC rig')
    bone = next(row for row in rig['source'] if row['parent'] == -1)
    rig['source'] = [bone]; rig['hands'] = {}; checks = []; protections = []
    display = Path(resources) / 'assets/destiny2_gunpack/display/guns' / (result['weapon'] + '_display.json')
    if read(display)['animation'] != 'destiny2_gunpack:' + result['weapon']:
        raise ValueError('Actual display animation changed after precision recovery')
    checked(Path(result['replay']['decode_report']), result['replay']['decode_report_sha256'], 'legacy decode report')
    for path,digest in result['replay'].get('original_reference_files',{}).items():
        checked(Path(path),digest,'original legacy reference')
    for i, change in enumerate(result['changes']):
        path = Path(change['file']); checkpoint = path
        if sha(path.read_bytes()) != change['after_sha256']:
            checkpoint = snapshots.get((str(path),change['after_sha256']))
            if checkpoint is None: raise ValueError('Legacy animation changed without a later admitted phase')
        checked(checkpoint, change['after_sha256'], 'published legacy phase checkpoint')
        if change['changed_clips']:
            before = report_path.parent / 'before' / (str(i).zfill(2) + '-' + path.name)
            checked(before, change['before_sha256'], 'original legacy backup')
            if protected(read(before), result['bone'], change['changed_clips']) != protected(read(checkpoint), result['bone'], change['changed_clips']):
                raise ValueError('Protected non-root fields changed in legacy resource')
            protections.append(dict(file=str(path), before=str(before), checkpoint=str(checkpoint), unchanged_except_allowed_root=True))
    for check in result['checks']:
        entry = result['source_clips'][check['clip']]; sample = Path(entry['source'])
        checked(sample, entry['source_sha256'], 'admitted legacy samples')
        skeleton = read(root / 'source/first_person_skeleton.json')
        provenance = entry['provenance']
        if provenance['route'].startswith('ads'):
            skeleton = read(root / 'animation_research/ads_fire_decoded/report.json')['skeleton']
        else:
            checked(root / 'source/raw' / (check['clip'][7:].upper() + '.bin'), provenance['original_clip_sha256'], 'original legacy clip')
            for field in ('rig','skeleton'):
                evidence = provenance['target_rig']
                checked(root / 'source/raw' / (evidence[field] + '.bin'), evidence[field + '_sha256'], 'original legacy ' + field)
            if provenance['native_replay_value_error'] != 0.:
                raise ValueError('Legacy samples were not reproduced exactly')
        with np.load(sample) as cached:
            channels, _, _ = local_channels(cached['object_poses'], skeleton, rig, 2)
            times = cached['normalized_times']
        animation = read(check['file'])['animations'][check['clip']]; track = animation['bones'][result['bone']]
        for metric in check['channels']:
            kind = metric['channel']; keys = sorted(track[kind], key=float)
            actual = np.asarray([track[kind][key] for key in keys]); values = channels[result['bone']][kind]
            precise = np.asarray([[runtime_number(value) for value in row] for row in values])
            if not np.array_equal(actual, precise): raise ValueError('Legacy root differs from precise admitted source')
            if not np.allclose(np.asarray(keys,float), times * animation['animation_length'], atol=5.1e-8,rtol=0):
                raise ValueError('Legacy source time keys changed')
            checks.append(dict(clip=check['clip'], channel=kind, actual_loaded=check['actual_loaded'],
                samples=len(values), max_error=float(abs(actual-values).max()), changed=metric['changed']))
    active = [row for row in checks if row['actual_loaded']]
    return dict(weapon=result['weapon'], report=str(report_path.resolve()), report_sha256=sha(report_path.read_bytes()),
        actual_loaded_clips=len({row['clip'] for row in active}), actual_loaded_channels=len(active),
        changed_actual_channels=sum(row['changed'] for row in active),
        native_replayed_samples=sum(row['provenance'].get('samples',0) for row in result['source_clips'].values()),
        native_replay_max_error=0., max_after_source_error=max(row['max_error'] for row in checks), rejected=len(result['rejected']),
        display_sha256=sha(display.read_bytes()), copies=result['changes'], protected_fields_checks=protections,
        source_channel_checks=checks, bb_modified=False, hands_parts_audio_timing_other_states_modified=False, actual_client_verified=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__); parser.add_argument('--reports', type=Path, nargs='+', required=True)
    parser.add_argument('--resources',type=Path,default=Path('src/main/resources')); parser.add_argument('--output',type=Path,required=True)
    args=parser.parse_args(); snapshots={}; latest={}
    for report_path in args.reports:
        for i,change in enumerate(read(report_path)['changes']):
            path=Path(change['file']); latest[str(path)]=change['after_sha256']
            if change['changed_clips']:
                snapshots[(str(path),change['before_sha256'])]=report_path.parent / 'before' / (str(i).zfill(2)+'-'+path.name)
    for path,digest in latest.items():checked(Path(path),digest,'final legacy animation')
    rows=[audit(path,args.resources,snapshots) for path in args.reports]
    result=dict(weapons=rows, actual_loaded_clips=sum(row['actual_loaded_clips'] for row in rows),
        actual_loaded_channels=sum(row['actual_loaded_channels'] for row in rows), changed_actual_channels=sum(row['changed_actual_channels'] for row in rows),
        native_replayed_samples=sum(row['native_replayed_samples'] for row in rows), native_replay_max_error=0.,
        rejected=sum(row['rejected'] for row in rows), final_animation_sha256=latest, actual_client_verified=False)
    write(args.output,result); print({key:value for key,value in result.items() if key!='weapons'})
