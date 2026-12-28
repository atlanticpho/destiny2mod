"""Apply owned runtime actions through the original rig-group compositor.

A selected clip may carry extra groups for another weapon tail. The native
compositor, not an index truncation or foreign skeleton retarget, decides which
groups the owning rig accepts. Absolute direct decoding remains strict.
"""
from pathlib import Path
import numpy as np
from source_motion import read, write, sha
from inspect_clips import inspect
from decode_action_selectors import fnv


def prepare(root, oracle, actions=None):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from decode_latest import LatestRuntime
    from check_source_pose_layers_native import create, adapt_clip
    from assemble_source_player import resolve_roles
    root = Path(root); out = root / 'converted'; source = root / 'source/player_motion'
    selectors = list((out / 'native').glob('*_player_selectors.json'))
    if len(selectors) != 1: raise ValueError('Expected one owned firing selector')
    selector = read(selectors[0]); resources = read(out / 'player_motion_discovery.json')['resources']
    if actions is None:
        from source_action_contract import runtime_aliases
        actions=tuple(sorted(set(runtime_aliases(selector).values())|{'fire_1','sprint_loop'}))
    decoded = root / 'animation_research/player_decoded'
    report = read(decoded / 'decode_report.json'); existing = {c['tag']: c for c in report['clips']}
    tags = {c['clip'] for action in selector['evaluations'] if action['action_hash'] in {fnv(name) for name in actions}
            for variant in action['variants'] for c in variant.get('choices') or []}
    tags -= set(existing)
    if not tags: return []
    rt = LatestRuntime(source, resources['control']['tag'], resources['skeleton']['tag'], Path(oracle))
    if any(report.get(k) != v for k, v in rt.provenance.items()):
        raise ValueError('Owning firing pose backend differs from the current decoded library')
    rig = read(out / 'rig.json'); roles = resolve_roles(rt.skeleton_rows, rig['source'])
    guardian_indices = [roles['camera'], *[h['contact'] for h in roles['hands'].values()]]
    raw = {tag: (source / 'raw' / (tag + '.bin')).read_bytes() for tag in tags}
    if any(sha(data) != selector['source_sha256'].get(tag) for tag, data in raw.items()):
        raise ValueError('Changed owned firing clip')
    deferred=[dict(tag=tag,reason='Additive action retains its separate base-composition route')
              for tag,data in raw.items() if inspect(data,tag)['mode_raw']!=0]
    raw={tag:data for tag,data in raw.items() if inspect(data,tag)['mode_raw']==0}
    if not raw:return []
    stack = create(rt, (source / 'raw' / (resources['control']['tag'] + '.bin')).read_bytes(), raw)
    rows = []
    for tag, data in sorted(raw.items()):
        header = inspect(data, tag)
        if header['mode_raw'] != 0: raise ValueError('Firing layer requires its separate base composition')
        _, last = stack.matching_prefix(adapt_clip(data)[0])
        if last < max(guardian_indices): raise ValueError('Native firing clip does not accept the owned camera and hands')
        times = np.linspace(0, 1, (header['frames'] - 1) * 4 + 1); controls = []; poses = []
        for phase in times:
            stack.begin(); stack.append(0, 1., [(tag, float(phase) * (header['frames'] - 1), 1.)]); stack.finalize()
            value = stack.evaluate(); controls.append(value); poses.append(rt.evaluate(value))
        controls = np.asarray(controls); poses = np.asarray(poses)
        if not np.isfinite(controls).all() or not np.isfinite(poses).all(): raise ValueError('Nonfinite original firing pose')
        path = decoded / (tag + '.npz')
        np.savez_compressed(path, normalized_times=times, controls=controls, object_poses=poses)
        row = dict(tag=tag, frames=header['frames'], samples=len(times), samples_per_frame=4,
                   missing_channel_policy='original_rig_group_compositor', sha256=sha(data), mode_raw=header['mode_raw'],
                   position_range_metres=float(np.max(np.ptp(poses[:, :, 4:7], axis=0))),
                   min_quaternion_norm=float(np.linalg.norm(poses[:, :, :4], axis=2).min()),
                   max_quaternion_norm=float(np.linalg.norm(poses[:, :, :4], axis=2).max()),
                   embedded_event_paths=header['embedded_event_paths'], sample_sha256=sha(path.read_bytes()),
                   original_group_composition=dict(accepted_controls=last + 1, total_controls=rt.count,
                       clip_controls=header['channels'], unmatched_source_tail_controls=max(0,header['channels']-last-1),
                       unmatched_target_tail_controls=rt.count-last-1,
                       provenance=stack.provenance, rig=rt.provenance))
        rows.append(row)
        print('ORIGINAL_ACTION_GROUPS',tag,last+1,'accepted of',header['channels'],flush=True)
    report['clips'].extend(rows); write(decoded / 'decode_report.json', report)
    write(out / 'source_owned_action_pose_report.json', dict(schema=1, actions=list(actions), clips=rows,
        deferred=deferred,original_keys_modified=False,rule='Original group matching, unchanged accepted channels; unmatched target tail retains owned rig defaults'))
    return rows
