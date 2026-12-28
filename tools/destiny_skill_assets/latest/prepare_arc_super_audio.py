"""Export the current source-owned root Work6 for three Arc supers.

The historical action join is only a locator. Current item/property, wrapper
membership, action request, sequence bytes, root predicates and sound references
are independently checked before exporting the selected current Wwise media.
"""
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

ROOT = Path(__file__).resolve().parents[3]
sys.path[:0] = [str(ROOT/'tools'), str(ROOT/'tools/weapon_pipeline'), str(Path(__file__).parent)]
from artifact_store import ArtifactStore
from workspace_paths import resolve_project_path
from prepare_super_work6_audio import BASE_LOCK, extract, export, pin, save
from prepare_solar_grenade_field_owner import array, resource
from prepare_thermite_continuation import predicate
from source_fire_effects import sequence_nodes

EVIDENCE = Path(resolve_project_path(ROOT/'art/abilities/d2_skills_245048_20261010'))
ROUTES = EVIDENCE/'priority_actions_20261012/owned_run1/action_routes.json'
SELECTED = (
    (1081893460, 'E99951FE', '80C36154', 1),
    (1081893460, 'E99951FE', '80C36177', 1),
    (1081893461, 'FC7E9BEF', '80C3AF8C', 0),
    (1081893461, 'FC7E9BEF', '80C3AF8F', 0),
    (119041298, '78FE3586', '80C3DEB0', 23),
    (119041298, '39961203', '80C3DEB1', 23),
)


def verify_storm_selector(actor, wrapper, profile):
    # Current actor and the 245298 branch proof must stay paired. Validate
    # addresses and Wwise timing in the export step, never at ability use.
    if hashlib.sha256(actor).hexdigest() != '4a543c32049dda9e9251cafca556d203e71f7ffc7b97c84a3d27b3b06dfe3370':
        raise ValueError('Recheck the 80C36081 support selector before publishing')
    for at, port, output, seq, sound, delay in (
            (3424, 0x4470, 0x600, '80C36154', '80D4B25A', 350),
            (3648, 0x48D0, 0x9B0, '80C36177', '80D4B261', 0)):
        if (struct.unpack_from('<III', wrapper, at) != (0x80C36081, 0x8080918C, port)
                or struct.unpack_from('<II', wrapper, at+24) != (int(seq, 16), 0x80809190)
                or struct.unpack_from('<III', actor, port) != (0x80C36081, 0x8080918B, 0xC0+output)):
            raise ValueError('Stormtrance support output changed')
        work, = [w for w in profile['works'] if w['sequence'] == seq]
        bank, = [b for b in profile['sound_definitions'] if b['sound'] == sound]
        nodes = bank['nodes']
        actions = nodes[bank['binding']['entry_event']]['actions']
        play, = [nodes[key] for key in actions if nodes[key]['target'] == '1806F0BC']
        if work['sound'] != sound or len(actions) != 4 or play['action_properties'].get('58', 0) != delay:
            raise ValueError('Stormtrance entry actions changed')


def prepare(out: Path):
    out.mkdir(parents=True, exist_ok=True)
    ArtifactStore().depend_on([ROUTES, BASE_LOCK])
    old = json.loads(ROUTES.read_text('utf8'))
    chosen = []
    for inventory, action, sequence, work in SELECTED:
        matches = [r for r in old['routes'] if r['inventory_hash'] == inventory
                   and r['action_key'] == action
                   and any(q['graph'] == sequence for q in r['requests'])]
        if len(matches) != 1:
            raise ValueError('Exact owned Arc action request is not unique')
        chosen.append((inventory, action, sequence, work, matches[0]))
    tags = sorted({'80C36081'} | {v for _, _, seq, _, row in chosen for v in (row['item_hash'], row['wrapper'], seq)})
    current = extract(tags, out/'identity', 'Arc exact item/wrapper/root Work6 ownership and current source comparison')
    works, proofs = [], []
    for inventory, action, sequence, work, row in chosen:
        item = (current/(row['item_hash']+'.bin')).read_bytes()
        prop = row['property']; offset = prop['source_offset']
        if struct.unpack_from('<I', item, 136)[0] != inventory or item[offset:offset+40].hex() != prop['raw40_hex']:
            raise ValueError('Current Arc item/property changed; binding must be traced again')
        wrapper = (current/(row['wrapper']+'.bin')).read_bytes()
        members = {struct.unpack_from('<I', wrapper, p)[0] for p in array(wrapper, 8, 12)}
        if int(sequence, 16) not in members:
            raise ValueError('Current Arc wrapper does not own the sequence')
        source = current/(sequence+'.bin'); blob = source.read_bytes()
        previous = EVIDENCE/'priority_actions_20261012/owned_run1/raw'/(sequence+'.bin')
        if hashlib.sha256(blob).digest() != hashlib.sha256(previous.read_bytes()).digest():
            raise ValueError('Current Arc sequence differs; existing action/phase proof cannot be reused')
        request = next(q for q in row['requests'] if q['graph'] == sequence)
        at = request['node_offset']
        if blob[at:at+44].hex() != request['node_raw44_hex']:
            raise ValueError('Current original Arc action request differs')
        nodes = sequence_nodes(blob)
        node = next(n for n in nodes if n['group'] == 'work' and n['index'] == work)
        group = next(n for n in nodes if n['group'] == 'group' and n['index'] == 0)
        at = group['offset']
        root = dict(kind=blob[at+28], repeat_count=blob[at+29], repeat_forever=bool(blob[at+30]),
                    delay_duration=list(struct.unpack_from('<4f', blob, at+12)),
                    predicates=[predicate(blob, at, field) for field in (48, 56)])
        if node['schema'] != '80806640' or node['parent'] != 0 or node['start'] != 0:
            raise ValueError('Arc audio is not an immediate root Work6')
        if root != dict(kind=1, repeat_count=0, repeat_forever=False, delay_duration=[0.,0.,0.,0.], predicates=[None,None]):
            raise ValueError('Arc root has an additional native gate or schedule')
        rt = resource(blob, 16)[1]
        bound = []
        for p in array(blob, rt+0x100, 48):
            definition = struct.unpack_from('<Q', blob, p+8)[0]
            bound.append(f'{struct.unpack_from("<I", blob, definition+32)[0]:08X}')
        if bound[0] != 'E729F6E8':
            raise ValueError('Arc sound relationship input changed')
        works.append(dict(inventory_hash=inventory, action_key=action, sequence=sequence, work=work,
                          offset=node['offset'], expected_sequence_sha256=hashlib.sha256(blob).hexdigest(),
                          parent_group=0, source_start_seconds=0, root=root, bound_keys=bound))
        proofs.append(dict(inventory_hash=inventory, action_key=action, item=pin(current/(row['item_hash']+'.bin')),
                           item_property=prop, wrapper=pin(current/(row['wrapper']+'.bin')),
                           sequence=pin(source), action_request=request, historical_sequence=pin(previous),
                           current_sequence_equals_historical=True, current_configured_ownership_verified=True))
    spec = out/'spec.json'
    save(spec, dict(works=works, host_policy=dict(
        admission='Only accepted, paid server Arc super start. Root Work6 clock is zero.',
        relationship='Explicit MC viewer/owner affiliation supplies original bound key E729F6E8.',
        placement='Actual MC owner position; original actor/socket allocation is not claimed.',
        retirement='Actual super end/cancel closes owned voices. Preview and replay do not create voices.',
        stormtrance='80C36081+B74 at paid entry: supported now or within 100 ms selects 80C36154 / 80D4B25A, otherwise 80C36177 / 80D4B261. MC uses a two-tick collision prediction.')))
    save(out/'ownership.json', dict(current_source_version=json.loads(BASE_LOCK.read_text('utf8'))['exe_version'],
                                  historical_action_join=pin(ROUTES), proofs=proofs,
                                  stormtrance_support_selector_recovered=True, other_variant_selection_restored=False))
    export(spec, out/'source', 'native_skills/arc/super_audio.json', 'native_skills.arc.supers.')
    profile_path=ROOT/'src/main/resources/assets/destiny2mod/native_skills/arc/super_audio.json'
    profile=json.loads(profile_path.read_text('utf8'))
    verify_storm_selector((current/'80C36081.bin').read_bytes(), (current/'80A5B54B.bin').read_bytes(), profile)
    groups=[]
    for inventory in (119041298,1081893461):
        pair=[row for row in profile['works'] if row['inventory_hash']==inventory]
        signatures={(row['sound'],row['entry_event'],row['companion_event']) for row in pair}
        if len(pair)!=2 or len(signatures)!=1:
            raise ValueError('Arc runtime representatives require equal original sound events')
        groups.append(dict(inventory_hash=inventory,sequences=[r['sequence'] for r in pair],
                           source_event=next(iter(signatures)),native_sequence_selector_recovered=False))
    save(out/'admission.json',dict(profile=pin(profile_path),equivalent_sound_groups=groups,
        stormtrance_selector=dict(inventory=1081893460, supported='80C36154', unsupported='80C36177', prediction_seconds=0.1),
        source_work_duration='Zero source Work duration triggers one event; its original media/playlist tails are not repeated.',
        mc_lifetime='Actual paid START sends one event; actual END/STOP and world/owner retirement close remaining voices.',
        settings='Standard MC PLAYERS sound category, master volume and pause; native mixing/RTPC data preserved.',
        reload='Own active voices retire without replay; paid-cast high water retained; shared media decoder cleared by the existing renderer reload.',
        MC_run=False,audible_acceptance=False))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    prepare(parser.parse_args().out)
