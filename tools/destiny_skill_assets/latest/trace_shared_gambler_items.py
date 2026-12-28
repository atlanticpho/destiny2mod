"""Bind four element-specific inventory items to the retained named Gambler program.

Reads actual item/map/selector bytes, inherits the already decoded action graph.
Does not decode/replay animations, launch a native VM, compile or run the game.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
ART = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
sys.path.insert(0, str(_project_path(Path(__file__)).parent))
from trace_player import array, resource


def ref(path):
    path = _project_path(Path(path))
    raw = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(raw), sha256=hashlib.sha256(raw).hexdigest())


def one(rows, key, value):
    matches = [row for row in rows if row[key] == value]
    if len(matches) != 1:
        raise ValueError('Expected unique ' + key + '=' + str(value))
    return matches[0]


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', required=True, type=Path)
    args = ap.parse_args()
    out = args.out.resolve()
    out.mkdir(parents=True, exist_ok=False)
    source_path = ART / 'batch_next/gambler/run2/gambler_source_contract.json'
    source = json.loads(source_path.read_text(encoding='utf-8-sig'))
    definitions_path = ART / 'native_definitions.json'
    definitions = json.loads(definitions_path.read_text(encoding='utf-8-sig'))
    join_path = _project_path(ROOT / 'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')
    join = json.loads(join_path.read_text(encoding='utf-8-sig'))
    anchor, = source['source_item']['property_rows']
    map_path = ART / 'raw' / (definitions['map_hash'] + '.bin')
    if ref(map_path)['sha256'] != definitions['map_sha256']:
        raise ValueError('Source inventory map differs')
    raw_map = map_path.read_bytes()
    map_rows = set(array(raw_map, 8, 32))
    selector_path = ART / 'raw/80C0C0E3.bin'
    selector = selector_path.read_bytes()
    at = anchor['lookup_source']['offset']
    if selector[at:at+24].hex() != anchor['lookup_source']['raw24_hex']:
        raise ValueError('Retained selector lookup bytes differ')
    report = dict(status='four_element_items_bound_to_shared_gambler_program',
        source_version='245048.26.10.05.2202.v500_live.main', tool=ref(__file__),
        source_program_contract=ref(source_path), definitions=ref(definitions_path),
        inventory_map=ref(map_path), selector=ref(selector_path), item_selector_join=ref(join_path),
        program_selector=source['program_selector'], shared_source_clips=[x['source_clip'] for x in source['action_fields']],
        routes=[], original_element_interactions_verified=False, original_FP_TP_verified=False,
        original_gameplay_events_verified=False, game_executed=False, animation_replayed=False)
    for element, item_hash in [('arc',426473317),('solar',3636300855),('void',2816982785),('stasis',3933525367)]:
        item = one(definitions['records'], 'inventory_hash', item_hash)
        path = ART / 'raw' / (item['native_definition_hash'] + '.bin')
        fingerprint = ref(path)
        raw = path.read_bytes()
        if fingerprint['sha256'] != item['sha256'] or len(raw) != item['expected_bytes'] or struct.unpack_from('<I',raw,136)[0] != item_hash:
            raise ValueError('Item source identity differs')
        at = item['map_record_offset']
        if at not in map_rows or struct.unpack_from('<I',raw_map,at)[0] != item_hash or struct.unpack_from('<I',raw_map,at+16)[0] != int(item['native_definition_hash'],16):
            raise ValueError('Item inventory map route differs')
        kind, payload = resource(raw,104)
        if kind != 0x80807381:
            raise ValueError('Different item property container type')
        offsets = array(raw,payload+32,40)
        if len(offsets) != 1 or struct.unpack_from('<I',raw,offsets[0]-8)[0] != 0x80807385 or raw[offsets[0]:offsets[0]+40].hex() != anchor['raw40_hex']:
            raise ValueError('Item does not own the exact Gambler modifier bytes')
        route = one(join['records'],'inventory_hash',item_hash)
        prop, = route['property_rows']
        for key in ('raw40_hex','source_selector_byte','local_parameter_key','conditional_source_slot',
                    'conditional_wrapper','source_to_runtime_mappings','selector_source_row_offset',
                    'selector_source_raw28_hex','lookup_source'):
            if prop[key] != anchor[key]:
                raise ValueError('Different source item selector field: ' + key)
        report['routes'].append(dict(character_class='hunter',element=element,inventory_hash=item_hash,
            source_hash=item['native_definition_hash'],source_item=fingerprint,map_offset=at,
            map_raw32_hex=raw_map[at:at+32].hex(),property_offset=offsets[0],
            property_raw40_hex=anchor['raw40_hex'],local_parameter_key=prop['local_parameter_key'],
            conditional_wrapper=prop['conditional_wrapper'],conditional_source_slot=prop['conditional_source_slot'],
            source_program_selector=source['program_selector'],conditional_static_shared_route_verified=True,
            runtime_activation_verified=False))
    with (out/'shared_gambler_binding.json').open('x',encoding='utf-8') as stream:
        json.dump(report,stream,ensure_ascii=False,allow_nan=False,indent=2)
        stream.write('\n')
    print(json.dumps(dict(record=str(out/'shared_gambler_binding.json'),element_routes=len(report['routes']),game_executed=False)))


if __name__ == '__main__':
    main()
