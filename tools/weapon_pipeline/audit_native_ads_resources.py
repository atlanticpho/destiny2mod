"""Read-only audit of the 37-weapon source ADS action replacement.

Checks each installed/cache backup independently. No source asset is rewritten.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from collections import Counter
from pathlib import Path

import numpy as np

from inspect_clips import inspect


def read(path):
    return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig'))


def digest(data):
    return hashlib.sha256(data).hexdigest()


def canonical(value):
    return json.dumps(value, ensure_ascii=False, sort_keys=True, separators=(',', ':'))


def object_values(text, start=0):
    """Get literal JSON value spans without conflating whitespace with data."""
    decoder = json.JSONDecoder()
    pos = start
    while text[pos].isspace():
        pos += 1
    if text[pos] != '{':
        raise ValueError('Expected object')
    pos += 1
    result = {}
    while True:
        while text[pos].isspace() or text[pos] == ',':
            pos += 1
        if text[pos] == '}':
            return result
        key, pos = decoder.raw_decode(text, pos)
        while text[pos].isspace() or text[pos] == ':':
            pos += 1
        begin = pos
        _, pos = decoder.raw_decode(text, pos)
        result[key] = text[begin:pos]


def first_differences(a, b, path='', limit=24):
    result = []
    if canonical(a) == canonical(b):
        return result
    if isinstance(a, dict) and isinstance(b, dict):
        for k in sorted(set(a) | set(b)):
            p = path + '/' + str(k)
            if k not in a or k not in b:
                result.append(dict(path=p, before=a.get(k), after=b.get(k)))
            else:
                result.extend(first_differences(a[k], b[k], p, limit))
            if len(result) >= limit:
                return result[:limit]
    elif isinstance(a, list) and isinstance(b, list) and len(a) == len(b):
        for i, (x, y) in enumerate(zip(a, b)):
            result.extend(first_differences(x, y, path + '/' + str(i), limit))
            if len(result) >= limit:
                return result[:limit]
    else:
        result.append(dict(path=path, before=a, after=b))
    return result[:limit]


def runtime_scope(before, after):
    allowed = {'selectors', 'action_contexts', 'required_clips', 'mc_ads_fire_clips',
               'source_ads_fire_dispatch', 'mc_ads_fire_evidence', 'mc_ads_static_parts'}
    changed = sorted(k for k in set(before) | set(after) if before.get(k) != after.get(k))
    errors = []
    if set(changed) - allowed:
        errors.append(dict(reason='unexpected_top_level', fields=sorted(set(changed)-allowed)))
    if {k: v for k, v in before.get('selectors', {}).items() if k != 'actions'} != {
            k: v for k, v in after.get('selectors', {}).items() if k != 'actions'}:
        errors.append(dict(reason='non_action_selector_metadata_changed'))
    old_actions = {v['action_hash']: v for v in before['selectors']['actions']}
    new_actions = {v['action_hash']: v for v in after['selectors']['actions']}
    if len(old_actions) != len(before['selectors']['actions']) or len(new_actions) != len(after['selectors']['actions']):
        errors.append(dict(reason='duplicate_action_hash'))
    if {k: v for k, v in old_actions.items() if k != '95B824E4'} != {
            k: v for k, v in new_actions.items() if k != '95B824E4'}:
        errors.append(dict(reason='non_ADS_action_changed'))
    if {k: v for k, v in before.get('action_contexts', {}).items() if k != 'iron_sight_fire'} != {
            k: v for k, v in after.get('action_contexts', {}).items() if k != 'iron_sight_fire'}:
        errors.append(dict(reason='non_ADS_context_changed'))
    dispatch = after['source_ads_fire_dispatch']
    targets = {'native.' + r['tag'].lower() for r in dispatch['clips']}
    required_added = set(after['required_clips']) - set(before['required_clips'])
    required_removed = set(before['required_clips']) - set(after['required_clips'])
    if required_added - targets or any(not k.startswith('mc_ads.') for k in required_removed):
        errors.append(dict(reason='unexpected_required_clips_change'))
    hip = {'native.' + r['clip'].lower() for r in after['action_evidence']['shoot']['candidates']}
    if set(after['mc_ads_fire_clips']) != hip or set(after['mc_ads_fire_clips'].values()) - targets:
        errors.append(dict(reason='ADS_mapping_ownership_changed'))
    if 'mc_ads_fire_evidence' in after or 'mc_ads_static_parts' in after:
        errors.append(dict(reason='legacy_evidence_retained'))
    return dict(changed_top_level=changed, non_ADS_actions_preserved=len(old_actions)-int('95B824E4' in old_actions),
                added_required=sorted(required_added), removed_required=sorted(required_removed), errors=errors)


def vectors(channel):
    return np.asarray([channel[k] for k in sorted(channel, key=float)] if isinstance(channel, dict) else [channel], float)


def timelines(animations, root, runtime):
    raw = _project_path(root / 'source/player_motion/raw')
    alias = {name: ['native.' + c['clip'].lower() for c in row.get('candidates', [])]
             for name, row in runtime['action_evidence'].items()}
    rows = []
    for name, animation in animations.items():
        declared = animation['animation_length']
        endpoints = []
        for bone, channels in animation.get('bones', {}).items():
            for kind, keys in channels.items():
                if isinstance(keys, dict):
                    times = [float(k) for k in keys]
                    endpoints.append(dict(bone=bone, kind=kind, end=max(times), begin=min(times), count=len(times)))
        bone_end = max((r['end'] for r in endpoints), default=0.)
        sounds = animation.get('sound_effects', {})
        sound_end = max((float(t) for t in sounds), default=0.)
        runtime_end = max(bone_end, sound_end)
        source = None
        if name.startswith('native.'):
            tag = name.split('.', 1)[1].upper()
            path = raw / (tag+'.bin')
            if path.exists():
                header = inspect(path.read_bytes(), tag)
                source = dict(tag=tag, frames=header['frames'], fps=30,
                              seconds=(header['frames']-1)/30., sha256=header['sha256'])
        elif len(alias.get(name, [])) == 1:
            tag = alias[name][0].split('.', 1)[1].upper()
            path = raw / (tag+'.bin')
            if path.exists():
                header = inspect(path.read_bytes(), tag)
                source = dict(tag=tag, frames=header['frames'], fps=30,
                              seconds=(header['frames']-1)/30., sha256=header['sha256'], via='action_evidence_alias')
        rows.append(dict(animation=name, declared=declared, source=source, bone_end=bone_end,
                         sound_end=sound_end, runtime_end=runtime_end, sound_markers=sounds,
                         channels_checked=len(endpoints),
                         endpoints_not_at_declared=[r for r in endpoints if abs(r['end']-declared)>1e-6],
                         channels_outside_declared=[r for r in endpoints if r['begin'] < 0 or r['end']>declared+1e-6],
                         sound_extends_pose=sound_end>bone_end+1e-6,
                         runtime_differs_declared=abs(runtime_end-declared)>1e-6,
                         declared_differs_source=source is not None and abs(source['seconds']-declared)>1e-6))
    firing = set(runtime['mc_ads_fire_clips']) | set(runtime['mc_ads_fire_clips'].values()) | {'shoot'}
    return dict(animation_count=len(rows), channel_count=sum(r['channels_checked'] for r in rows),
                source_duration_checked=sum(r['source'] is not None for r in rows),
                firing=[r for r in rows if r['animation'] in firing],
                anomalies=[r for r in rows if r['runtime_differs_declared'] or r['declared_differs_source']
                           or r['sound_extends_pose'] or r['channels_outside_declared']], rows=rows)


def part_comparison(animations, runtime, old_runtime, rig):
    idle_name = 'native.' + runtime['action_evidence']['idle_aim']['candidates'][0]['clip'].lower()
    idle = animations[idle_name]['bones']
    parts = [rig['bone_names'][str(row['index'])] for row in rig['source'] if row['parent'] != -1]
    legacy_parts = {p['bone'] for entry in old_runtime.get('mc_ads_static_parts', []) for p in entry['parts']}
    result = []
    for name in sorted(set(runtime['mc_ads_fire_clips'].values())):
        for bone in parts:
            shot = animations[name]['bones'].get(bone)
            hold = idle.get(bone)
            if not shot or not hold:
                result.append(dict(animation=name, bone=bone, error='missing_part'))
                continue
            differences = []
            for kind in ('position', 'rotation', 'scale'):
                a, b = vectors(shot[kind]), vectors(hold[kind])
                threshold = 1.0 if kind == 'rotation' else .02 if kind == 'position' else .001
                delta0, delta1 = a[0]-b[0], a[-1]-b[0]
                if kind == 'rotation':
                    delta0 = (delta0+180)%360-180
                    delta1 = (delta1+180)%360-180
                span = a.max(0)-a.min(0)
                if max(np.max(np.abs(delta0)), np.max(np.abs(delta1))) > threshold:
                    differences.append(dict(channel=kind, first=a[0].tolist(), last=a[-1].tolist(),
                        hold=b[0].tolist(), span=span.tolist(), first_delta=delta0.tolist(), last_delta=delta1.tolist(),
                        idle_static=bool(np.max(np.abs(b-b[0]))<.002),
                        shot_static=bool(np.max(np.abs(a-a[0]))<.002),
                        persistent_static_axes=[i for i in range(3) if span[i]<.002 and abs(delta1[i])>threshold],
                        returns_to_hold=bool(np.max(np.abs(delta1))<=threshold)))
            prior_holding = [p for p in runtime.get('mc_holding_parts', [])
                             if p['clip'].lower() == idle_name.split('.', 1)[1] and p['bone'] == bone]
            result.append(dict(animation=name, holding=idle_name, bone=bone,
                               previously_preserved_deployable_sight=bone in legacy_parts,
                               existing_holding_adapter=prior_holding, differences=differences))
    return dict(parts_checked=len(result), legacy_sights_checked=sum(r.get('previously_preserved_deployable_sight', False) for r in result),
                static_discrepancies=[r for r in result if any(d['shot_static'] and d['idle_static'] or d['persistent_static_axes']
                                                             for d in r.get('differences', []))], rows=result)


def source_boundary_evidence(root, runtime, rig, parts):
    """Inspect stored object poses independently of the JSON channel offsets."""
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    def matrix(pose):
        x, y, z, w = pose[:4] / np.linalg.norm(pose[:4])
        result = np.eye(4)
        result[:3, :3] = np.asarray([
            [1-2*(y*y+z*z), 2*(x*y-z*w), 2*(x*z+y*w)],
            [2*(x*y+z*w), 1-2*(x*x+z*z), 2*(y*z-x*w)],
            [2*(x*z-y*w), 2*(y*z+x*w), 1-2*(x*x+y*y)]]) * pose[7]
        result[:3, 3] = pose[4:7]
        return result
    report = read(_project_path(root/'animation_research/ads_fire_decoded/report.json'))
    fp = {r['hash']: r for r in report['skeleton']}
    result = []
    for issue in parts['static_discrepancies']:
        row = next(r for r in rig['source'] if rig['bone_names'][str(r['index'])] == issue['bone'])
        parent = rig['source'][row['parent']]
        tags = {'ADS_fire': issue['animation'].split('.', 1)[1].upper(),
                'ADS_idle': issue['holding'].split('.', 1)[1].upper()}
        tags.update({'hip_fire_'+str(i): r['clip'] for i, r in enumerate(runtime['action_evidence']['shoot']['candidates'])})
        samples = {}
        for action, tag in tags.items():
            path = _project_path(root/'animation_research'/('ads_fire_decoded' if action=='ADS_fire' else 'player_decoded')/(tag+'.npz'))
            if not path.exists():
                samples[action] = dict(tag=tag, status='sample_cache_absent')
                continue
            poses = np.load(path)['object_poses']
            boundaries = []
            for index in (0, -1):
                a, b = poses[index, fp[parent['hash']]['index']], poses[index, fp[row['hash']]['index']]
                local = np.linalg.inv(matrix(a)) @ matrix(b)
                boundaries.append(dict(sample=index, position_native_units=local[:3, 3].tolist()))
            raw = _project_path(root/'source/player_motion/raw'/(tag+'.bin'))
            samples[action] = dict(tag=tag, path=str(path), sample_sha256=digest(path.read_bytes()),
                                   raw_clip_sha256=digest(raw.read_bytes()) if raw.exists() else None,
                                   parent_hash=parent['hash'], part_hash=row['hash'], boundaries=boundaries)
        result.append(dict(bone=issue['bone'], source_bind_position=row['position'], samples=samples,
                           existing_holding_adapter=issue['existing_holding_adapter'],
                           conclusion='Existing MC holding adapter replaced the source ADS part basis with hip fire/reload terminal consensus; new ADS fire preserves its source basis.',
                           limitation='Reads existing decoded pose caches; no new native instruction execution is claimed by this audit.'))
    return result


def audit(backups, inventory, output):
    entries = read(backups)
    roots = {w['weapon']: _project_path(Path(w['root'])) for w in read(inventory)['weapons']}
    records = []
    weapons = []
    for index in range(0, len(entries), 4):
        group = entries[index:index+4]
        slug = _project_path(Path(group[0]['path'])).name.removesuffix('.animation.json')
        root = roots[slug]
        documents = []
        texts = []
        for entry in group:
            before_bytes, after_bytes = _project_path(Path(entry['backup'])).read_bytes(), _project_path(Path(entry['path'])).read_bytes()
            before, after = json.loads(before_bytes), json.loads(after_bytes)
            row = dict(**entry, weapon=slug, scope='cache' if _project_path(Path(entry['path'])).is_absolute() else 'installed',
                       before_sha_verified=digest(before_bytes)==entry['before_sha256'],
                       after_sha_verified=digest(after_bytes)==entry['after_sha256'])
            if 'animations' in before:
                old, new = before['animations'], after['animations']
                raw_old = object_values(object_values(before_bytes.decode('utf-8-sig'))['animations'])
                raw_new = object_values(object_values(after_bytes.decode('utf-8-sig'))['animations'])
                preserved = sorted(k for k in old if not k.startswith('mc_ads.'))
                changed = [k for k in preserved if k not in new or canonical(old[k]) != canonical(new[k])]
                raw_changed = [k for k in preserved if raw_old[k] != raw_new.get(k)]
                row.update(kind='animation', preserved_non_mc_ads_count=len(preserved),
                           changed_non_mc_ads=changed, literal_subtree_format_changes=raw_changed,
                           all_non_mc_ads_data_identical=not changed,
                           all_non_mc_ads_literal_subtrees_identical=not raw_changed,
                           added=sorted(set(new)-set(old)), removed=sorted(set(old)-set(new)),
                           other_document_fields_unchanged={k:v for k,v in before.items() if k!='animations'}=={
                               k:v for k,v in after.items() if k!='animations'},
                           unexpected_changes={k:first_differences(old[k],new.get(k)) for k in changed})
            else:
                row.update(kind='runtime', **runtime_scope(before, after))
            records.append(row)
            documents.append((before, after))
            texts.append((before_bytes, after_bytes))
        current_animations = documents[0][1]['animations']
        old_runtime, current_runtime = documents[1]
        allowed_targets = {'native.'+r['tag'].lower() for r in current_runtime['source_ads_fire_dispatch']['clips']}
        for row in records[-4:]:
            if row['kind'] == 'animation':
                row['added_only_owned_iron_sight_fire'] = not (set(row['added'])-allowed_targets)
                row['removed_only_mc_ads'] = all(k.startswith('mc_ads.') for k in row['removed'])
        rig = read(_project_path(Path(group[2]['path'])).parent.parent/'rig.json')
        timing = timelines(current_animations, root, current_runtime)
        parts = part_comparison(current_animations, current_runtime, old_runtime, rig)
        parts['source_boundary_evidence'] = source_boundary_evidence(root, current_runtime, rig, parts) if parts['static_discrepancies'] else []
        weapons.append(dict(weapon=slug, root=str(root),
                            installed_cache_animation_identical=texts[0][1]==texts[2][1],
                            installed_cache_runtime_identical=texts[1][1]==texts[3][1],
                            installed_cache_animation_data_identical=canonical(documents[0][1])==canonical(documents[2][1]),
                            installed_cache_runtime_data_identical=canonical(documents[1][1])==canonical(documents[3][1]),
                            installed_cache_before_animation_data_identical=canonical(documents[0][0])==canonical(documents[2][0]),
                            installed_cache_data_differences=first_differences(documents[0][1],documents[2][1]),
                            timelines=timing, parts=parts))
        print(slug, 'timing_anomalies='+str(len(timing['anomalies'])),
              'part_static_flags='+str(len(parts['static_discrepancies'])), flush=True)
    violations = [r for r in records if not r['before_sha_verified'] or not r['after_sha_verified'] or
                  (r['kind']=='animation' and (not r['all_non_mc_ads_data_identical'] or not r['added_only_owned_iron_sight_fire']
                   or not r['removed_only_mc_ads'] or not r['other_document_fields_unchanged'])) or r.get('errors')]
    report = dict(schema=1, scope='Current 37 weapons; installed resources and conversion cache; audit-only, no asset mutation',
        backup_manifest=str(backups), backup_manifest_sha256=digest(_project_path(Path(backups)).read_bytes()),
        summary=dict(weapons=len(weapons), files=len(records), allowed_mutation_scope_passed=not violations,
                     installed_cache_parity=all(w['installed_cache_animation_identical'] and w['installed_cache_runtime_identical'] for w in weapons),
                     installed_cache_data_parity=all(w['installed_cache_animation_data_identical'] and w['installed_cache_runtime_data_identical'] for w in weapons),
                     installed_cache_serialization_only_differences=[w['weapon'] for w in weapons if not w['installed_cache_animation_identical'] and w['installed_cache_animation_data_identical']],
                     non_mc_ads_clips_compared=sum(r.get('preserved_non_mc_ads_count',0) for r in records),
                     modified_non_mc_ads_clips=sum(len(r.get('changed_non_mc_ads',[])) for r in records),
                     formatting_only_animation_files=sum(bool(r.get('literal_subtree_format_changes')) and not r.get('changed_non_mc_ads') for r in records),
                     timing_anomalies=sum(len(w['timelines']['anomalies']) for w in weapons),
                     firing_clock_anomalies=sum(any(r['sound_extends_pose'] or r['runtime_differs_declared'] or r['declared_differs_source'] for r in w['timelines']['firing']) for w in weapons),
                     parts_checked=sum(w['parts']['parts_checked'] for w in weapons),
                     legacy_deployable_sights_checked=sum(w['parts']['legacy_sights_checked'] for w in weapons),
                     persistent_part_offset_weapons=[w['weapon'] for w in weapons if w['parts']['static_discrepancies']]),
        caveats=['Dynamic mechanisms may start away from idle and return normally; static axes retained away from idle are flagged separately.',
                 '30 fps is the existing export timebase; this audit checks frames/timebase consistency, not the entire native dynamic layer schedule.',
                 'ObjectAnimation computes playback length from channel and sound marker endpoints, not animation_length alone.',
                 'Pose blend retains the ordinary firing sound channel; the ADS-only pose contributes no duplicate sound channel.'],
        violations=violations, files=records, weapons=weapons)
    output.parent.mkdir(parents=True,exist_ok=True)
    output.write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
    return report


if __name__ == '__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--backups',type=Path,default=_project_path(Path('build/ads-native-fire-20261006/refresh/backups.json')))
    p.add_argument('--inventory',type=Path,default=_project_path(Path('build/weapon-recoil-all-20261005/inventory-verification.json')))
    p.add_argument('--output',type=Path,default=_project_path(Path('build/ads-native-fire-20261006/resource-audit.json')))
    a=p.parse_args();print(json.dumps(audit(a.backups,a.inventory,a.output)['summary'],indent=2))
