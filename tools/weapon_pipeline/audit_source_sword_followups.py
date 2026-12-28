"""Recheck installed sword selectors against owned DESTINY2_LATEST resources.

This records event integers without assigning unverified cancel-window meaning.
The queue and combo-lifetime scheduler are explicitly Minecraft adaptations.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
from pathlib import Path

from decode_action_selectors import select, decode, decode_registry
from inspect_clips import inspect, array
from source_motion import component_body, read, write
from source_sword_motion import raw_events
from source_named_fields import decode_class


def audit(repo, workbench, player, output):
    rows = []
    selector_raw = (player / 'raw/80C2FF9C.bin').read_bytes()
    bank_raw = (player / 'raw/80C2FF98.bin').read_bytes()
    registry_raw = (player / 'raw/80C2FF9B.bin').read_bytes()
    # Decode the original bank/selector/registry again. Do not rely on the
    # previously generated selectors.json when checking current provenance.
    bank = [dict(bank_offset=at, name=f'{struct.unpack_from("<I", bank_raw, at+16)[0]:08X}',
                 hash64=f'{struct.unpack_from("<Q", bank_raw, at+32)[0]:016X}')
            for at in array(bank_raw, 88, 48)]
    selectors = {row['action_hash']: row for row in decode(selector_raw, bank, {})}
    registry = decode_registry(registry_raw, {})
    links = {row['hash64']: row['target'] for name in ('resolved64.json', 'additional/resolved64.json', 'more/resolved64.json')
             if (player / name).exists() for row in read(player / name)}
    for inventory in (1270948323, 3487253372, 3366545721):
        roots = sorted((workbench / str(inventory) / 'runs').glob('latest_import_*'))
        if not roots:
            raise ValueError('Latest owned sword run absent: ' + str(inventory))
        source = roots[-1] / 'source'
        catalog = read(source / 'catalog.json')
        if catalog['strategy'] != 'DESTINY2_LATEST':
            raise ValueError('Sword source is not latest')
        installed = _project_path(repo / 'src/main/resources/data/destiny2_gunpack/data/guns' / f'weapon_{inventory}_data.json')
        asset = _project_path(repo / 'src/main/resources/assets/destiny2_gunpack/data/guns' / installed.name)
        if installed.read_bytes() != asset.read_bytes():
            raise ValueError('Sword assets/data differ: ' + str(inventory))
        profile = read(installed)['source_sword']
        proof = read(_project_path(repo / 'build/requested-weapons-20261006/sword-install/reports' / f'weapon_{inventory}.json'))
        if hashlib.sha256(selector_raw).hexdigest() != proof['selector_sha256']:
            raise ValueError('Player selector source revision changed')
        tag = proof['dispatch_component']
        raw = (source / 'raw' / (tag + '.bin')).read_bytes()
        digest = hashlib.sha256(raw).hexdigest()
        if digest != profile['source_sha256'] or digest != proof['dispatch_sha256']:
            raise ValueError('Source dispatch revision differs from installed profile')
        if component_body(raw)[1] != 0x808036B6:
            raise ValueError('Unknown source melee dispatch component')
        context = {0: '811C9DC5', 1: '4866DB53', 2: '811C9DC5', 3: proof['subtype']['token'],
                   10: 'A4C2F6BD', 11: '96B84350'}
        actions = []
        for key, action in profile['actions'].items():
            selector = action['source_action']
            offsets = [at for at in range(0, len(raw)-3, 4) if struct.unpack_from('<I', raw, at)[0] == int(selector, 16)]
            if not offsets:
                raise ValueError('Action not owned by weapon melee component')
            choice = select(selectors[selector], context, registry)
            if len(choice.get('choices', [])) != 1:
                raise ValueError('Source action does not resolve uniquely')
            clip = links[choice['choices'][0]['hash64']]
            if action['clip'] != 'native.' + clip.lower():
                raise ValueError('Installed action differs from original selector')
            clip_raw = (player / 'raw' / (clip + '.bin')).read_bytes()
            header = inspect(clip_raw, clip)
            duration = (header['frames']-1) / 30
            if abs(action['duration_seconds']-duration) > 1e-10:
                raise ValueError('Installed action duration differs from original frames')
            converted = read(_project_path(repo / 'src/main/resources/assets/destiny2mod/guardian_animations/swords' / (clip.lower()+'.json')))
            if converted['source_sha256'] != header['sha256']:
                raise ValueError('Converted animation has another source revision')
            actions.append(dict(action=key, selector=selector, owned_offsets=offsets, clip=clip,
                sha256=header['sha256'], frames=header['frames'], duration_seconds=duration,
                raw_events=raw_events(clip_raw), event_integer_semantics_recovered=False))
        timing_candidates = []
        gameplay = read(roots[-1] / 'converted/source_gameplay_sword.json')
        for owner in gameplay['owners']:
            owner_raw = (source / 'raw' / (owner['tag'] + '.bin')).read_bytes()
            if hashlib.sha256(owner_raw).hexdigest() != owner['sha256']:
                raise ValueError('Sword stat owner source revision changed')
            body, _ = component_body(owner_raw)
            definition = (source / 'raw' / (owner['definition'] + '.bin')).read_bytes()
            for name, field in decode_class(definition)['fields'].items():
                if not any(word in name for word in ('rof', 'speed', 'attack', 'swing', 'cooldown', 'duration')):
                    continue
                candidate = dict(owner=owner['tag'], definition=owner['definition'], name=name, field=field)
                if field['schema'] == '80800070' and field['flags'] == 20:
                    offset = body + field['offset']
                    channel = f'{struct.unpack_from("<I", owner_raw, offset)[0]:08X}'
                    evaluation = next((value for value in gameplay['channel_evaluation']
                                       if value['component'] == owner['tag'] and value['channel'] == channel), None)
                    candidate.update(channel=channel, offset=offset, evaluation=evaluation)
                timing_candidates.append(candidate)
        rows.append(dict(inventory_hash=inventory, source=str(source), dispatch=tag,
            dispatch_sha256=digest, subtype=proof['subtype'], actions=actions,
            named_translator_timing_candidates=timing_candidates,
            timing_boundary='The standard_rof_channel scalar is not a recovered seconds/cancel deadline; sword_stun_duration_channel is not an attack interval.'))
    lament = rows[1]
    heavy = next(a for a in lament['actions'] if a['action'] == 'heavy')
    revved = next(a for a in lament['actions'] if a['action'] == 'powered_heavy')
    assert heavy['clip'] == '80A8AA40' and revved['clip'] == '80A8AB7E'
    assert heavy['sha256'] != revved['sha256']
    result = dict(source_strategy='DESTINY2_LATEST', swords=rows,
        original_player_resources={tag: hashlib.sha256(data).hexdigest() for tag,data in
            (('80C2FF9C',selector_raw),('80C2FF98',bank_raw),('80C2FF9B',registry_raw))},
        lament_distinct_original_heavy_clips=True,
        early_combo_cancel_window_recovered=False,
        minecraft_adaptation='one queued input; original full clip deadline; same-tick follow-up; active Banshee combo and click context choose its original revved branch',
        scope='Owned source selectors, frames and converted clip provenance. No claim of native complete action graph or C1A cancel semantics.')
    write(output, result)
    print(json.dumps(dict(swords=len(rows), actions=sum(len(s['actions']) for s in rows),
        distinct_lament_heavy=True, early_cancel_window_recovered=False, output=str(output))))
    return result


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--repo', type=Path, default=_project_path(Path('.')))
    parser.add_argument('--workbench', type=Path, default=_project_path(Path('E:/A1/weapons/workbench')))
    parser.add_argument('--player', type=Path, default=_project_path(Path('build/requested-weapons-20261006/sword-player')))
    parser.add_argument('--output', type=Path, default=_project_path(Path('build/sword-chain-followup-20261008/source-audit.json')))
    args = parser.parse_args()
    audit(args.repo, args.workbench, args.player, args.output)
