"""Audit latest relic action candidates without borrowing an unrelated weapon.

An exact selector result is not an Effigy binding. This report keeps the
missing sphere dispatch separate from original carry-object clips and from
the already implemented Minecraft combat adapter.
"""
import argparse
import struct
from pathlib import Path

from decode_action_selectors import decode, decode_registry, fnv, select
from inspect_clips import array, inspect
from source_motion import read, sha, write
from source_sword_holding import raw_path, resolve


CARRY_TYPES = ('E24D9A0C', '285610BC', 'AFA6D2DC')
SWORD_ACTIONS = {'light_1': 'CE9A511F', 'light_2': 'CE9A511C',
                 'light_3': 'CE9A511D', 'heavy': '35F9730A',
                 'guard_loop': '2D75B471', 'guard_enter': '03CF0DED'}


def selected_type_path(selection):
    return [row for row in selection.get('path', []) if row['dimension'] == 3]


def admit_sphere_action(selection, *, sphere_dispatch_verified):
    """No family substitution or authored entry fallback can prove ownership."""
    if not sphere_dispatch_verified:
        return False
    paths = selected_type_path(selection)
    return bool(selection.get('choices')) and bool(paths) and not any(
        row.get('entry_fallback', False) for row in paths)


def checked(path):
    blob = path.read_bytes()
    metadata = read(path.with_suffix('.json'))
    if sha(blob) != metadata['sha256'].lower():
        raise ValueError('Raw resource differs from latest extraction: ' + str(path))
    return blob


def without_names(value):
    if isinstance(value, dict):
        return {key: without_names(row) for key, row in value.items() if key != 'names'}
    if isinstance(value, list):
        return [without_names(row) for row in value]
    return value


def audit(root, player, evidence):
    root, player, evidence = map(Path, (root, player, evidence))
    catalog = read(root/'source/catalog.json')
    if catalog['strategy'] != 'DESTINY2_LATEST' or len(catalog['items']) != 1:
        raise ValueError('Audit requires one latest weapon')
    item = catalog['items'][0]
    if item['inventory_hash'] != 1363238943:
        raise ValueError('Audit requires Ruinous Effigy ownership')
    selectors = read(player/'selectors.json')
    registry = {int(k): v for k, v in read(player/'registry.json').items()}
    bank_data = checked(raw_path(player, '80C2FF98'))
    bank = [dict(row=index, bank_offset=offset,
        name=f'{struct.unpack_from("<I", bank_data, offset+16)[0]:08X}',
        hash64=f'{struct.unpack_from("<Q", bank_data, offset+32)[0]:016X}')
        for index, offset in enumerate(array(bank_data, 88, 48))]
    if bank != read(player/'bank.json'):
        raise ValueError('Decoded player bank is stale')
    decoded_registry = decode_registry(checked(raw_path(player, '80C2FF9B')), {})
    if without_names(decoded_registry) != without_names(registry):
        raise ValueError('Decoded player registry is stale')
    decoded_selectors = decode(checked(raw_path(player, '80C2FF9C')), bank, {})
    if without_names(decoded_selectors) != without_names(selectors):
        raise ValueError('Decoded player selectors are stale')
    actions = {row['action_hash']: row for row in selectors}
    links = {row['hash64']: row['target'] for name in (
        'resolved64.json', 'additional/resolved64.json', 'more/resolved64.json')
        for row in read(player/name)}
    extra = evidence/'carry-clips'
    links.update({row['hash64']: row['target'] for row in read(extra/'resolved64.json')})
    context = {0: '811C9DC5', 1: '4866DB53', 2: '811C9DC5',
               10: 'A4C2F6BD', 11: '96B84350', 20: 'D9E0E1E1', 21: 'B976E27E'}
    fingerprints = {str(player/name): sha((player/name).read_bytes()) for name in (
        'selectors.json', 'registry.json', 'resolved64.json',
        'additional/resolved64.json', 'more/resolved64.json')}
    fingerprints[str(root/'source/catalog.json')] = sha((root/'source/catalog.json').read_bytes())
    for tag in ('80C2FFB0', '80C2FF9E', '80C2FF9D', '80C2FF98', '80C2FF9B', '80C2FF9C'):
        path = raw_path(player, tag)
        fingerprints[str(path)] = sha(path.read_bytes())

    def clip(tag):
        path = extra/'raw'/(tag+'.bin')
        if not path.exists():
            try:
                path = raw_path(player, tag)
            except FileNotFoundError:
                return dict(clip=tag, status='not_extracted')
        blob = checked(path)
        header = inspect(blob, tag)
        fingerprints[str(path)] = sha(blob)
        return dict(clip=tag, source_sha256=sha(blob), source=str(path),
            frames=header['frames'], composition_mode_raw=header['composition_mode_raw'],
            loop_raw=header['loop_raw'], embedded_event_paths=header['embedded_event_paths'])

    rejected = []
    for token in CARRY_TYPES:
        for role, action in SWORD_ACTIONS.items():
            selection = select(actions[action], context | {3: token}, registry)
            rejected.append(dict(role=role, action_hash=action, type_token=token,
                selection=selection, admitted=admit_sphere_action(selection,
                    sphere_dispatch_verified=False), reason='unverified sphere dispatch and unrelated type fallback'))
            if not any(row.get('entry_fallback') for row in selected_type_path(selection)):
                raise ValueError('Previously rejected sword fallback now has a real type branch; inspect before freezing')
    carries = []
    for token in CARRY_TYPES:
        standing = resolve(player, token)
        candidates = []
        for name in ('ready', 'put_away', 'melee_weak_1'):
            action = fnv(name)
            selection = select(actions[action], context | {3: token}, registry)
            candidates.append(dict(action_hash=action, matching_name=name,
                selection=selection, clips=[clip(links[c['hash64']]) for c in selection.get('choices', [])],
                effigy_dispatch_verified=False, installed=False))
        # Enumerate the whole selector set, rather than assuming the sphere
        # must use the sword action names. Parent carry branches are legitimate
        # native inheritance, but still cannot establish Effigy ownership.
        family_actions = []
        for action in selectors:
            selection = select(action, context | {3: token}, registry)
            if not selection.get('choices') or not any(
                    row['token'] in CARRY_TYPES and not row.get('entry_fallback')
                    for row in selected_type_path(selection)):
                continue
            family_actions.append(dict(action_hash=action['action_hash'],
                registered_names=action['names'], selection=selection,
                clips=[dict(hash64=c['hash64'], clip=links.get(c['hash64']))
                       for c in selection['choices']], installed=False))
        carries.append(dict(type_token=token, registered_names=registry[3][token]['names'],
            registered_ancestors=registry[3][token]['ancestors'],
            verified_hash_preimage='carry_object_heavy' if token == fnv('carry_object_heavy') else None,
            standing=dict(**standing['standing'], selection=standing['selection'],
                header=clip(standing['standing']['clip'])), actions=candidates,
            all_authored_carry_type_actions=family_actions,
            effigy_type_assignment_verified=False, installed=False))

    searches = []
    for folder, filename in (
        ('perk-references', 'reference_search.json'),
        ('cradle-references', 'reference_search.json'),
        ('global-cradle-references', 'reference_search.json'),
        ('carry-type-references', 'reference_search.json'),
        ('consumer-references', 'reference_search.json'),
        ('classes', 'class-name-roots.json'),
        ('named-roots', 'named-roots.json')):
        path = evidence/folder/filename
        report = read(path)
        searches.append(dict(scope=folder, report=str(path), report_sha256=sha(path.read_bytes()),
            checked=report.get('checked', report.get('total_named')), matches=report['matches']))
        for raw in (path.parent/'raw').glob('*.bin'):
            fingerprints[str(raw)] = sha(raw.read_bytes())
    return dict(schema=1, inventory_hash=item['inventory_hash'], source_strategy='DESTINY2_LATEST',
        latest_weapon_root=str(root), selected_pattern=item['pattern'],
        selected_content_group=item['content_group'],
        original_name_preimages={word: fnv(word) for word in (
            'cradle_trace', 'cradle_orb', 'cradle_orb_spawner', 'carry_object_heavy', 'melee_weak_1')},
        bounded_source_searches=searches, original_carry_candidates=carries,
        search_limitations=dict(reference_scan='4-byte aligned uint32 and resolved uint64; metadata types 8/16; resource size 32..2097152 bytes',
            no_claim_of_absence='Names may be stripped or identities encoded differently; no negative scan proves no native sphere consumer exists',
            selector_context=context, selectors_checked_per_type=len(selectors)),
        rejected_sword_substitutions=rejected,
        original_sphere_dispatch_verified=False, original_sphere_type_verified=False,
        original_sphere_action_profile=None, original_sphere_action_installed=False,
        final_energy_self_damage=dict(status='frozen_missing_source_formula',
            documented_interval_seconds=.7, initial_damage=None, progression_formula=None,
            interval_source='Clarity 5d5b7e31685a851d9cd5e04634193876c61bb5c9 published Evolution entry; existing EFFIGY_RELIC_COMPLETION_2026-10-08.md',
            native_formula_recovered=False, installed=False),
        source_sha256=fingerprints,
        runtime_modified=False, minecraft_adaptation_still_available=True,
        remaining_entry_points=[
            'Recover the sphere-spawn gameplay consumer of sandbox identities EBB8292F/6386BB64/6386BB67/ADE9BBF6; inventory rows alone provide no consumer pointer',
            'Recover that spawned entity native animation/category token, then prove its selection into carry registry E24D9A0C/285610BC/AFA6D2DC or another type',
            'Resolve original heavy/guard graph action dispatch and timing from that sphere owner, not sword/shield entry fallbacks',
            'Recover final-ammo guard self-damage consumer initial amount, recurrence/increments and termination; the documented 0.7 second interval alone is insufficient'],
        conclusion='Original carry candidates are now explicit; none proves the Effigy sphere. '
            'Sword and shield entry fallbacks are rejected, and no self-damage formula is fabricated.')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--root', type=Path, required=True)
    parser.add_argument('--player', type=Path, required=True)
    parser.add_argument('--evidence', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    report = audit(args.root, args.player, args.evidence)
    write(args.output, report)
    print('Frozen:', len(report['rejected_sword_substitutions']), 'rejected substitutions;',
          len(report['original_carry_candidates']), 'source carry families; native actions and formula remain unresolved')
