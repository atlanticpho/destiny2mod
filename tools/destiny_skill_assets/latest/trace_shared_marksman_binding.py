"""Verify the four element-specific item routes to the shared Marksman program.

This composes the frozen item-selector and named-action proofs, rechecking the
actual inventory map, typed item rows and shared program bytes. It does not
execute a decoder, infer a view/event, or count four completed native skills.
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

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
SOURCE = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
sys.path.insert(0, str(_project_path(Path(__file__)).parent))
from trace_player import array, resource

ITEMS = {'arc': 426473316, 'solar': 3636300854,
         'void': 2816982784, 'stasis': 3933525366}
JOIN = 'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json'
BINDING = 'build/current-hunter-dodge-source-20261011/marksman_source_binding_contract.json'
PINS = {
    JOIN: '68dc7ddc1d1c270c257a1bab2e890baa9db36958cee7864e5ae0a0875ce1a1e4',
    BINDING: 'fcde7617447bfaa0d5bde28c0983242376749a87e934ee31e47a352475f518d9',
    'art/abilities/d2_skills_245048_20261010/native_definitions.json': '4f894c93b5d09616e31e7d1d547cae00e2214faa943dc4b2b4672fba1740a0c0',
    'art/abilities/d2_skills_245048_20261010/coverage.json': '9a3cf607e69a38b6424f16a7951bfaaf86aab636a6db84feb7568b4988d72298',
    'tools/destiny_skill_assets/latest/trace_player.py': '3da2a6b8dc52f301f50feddc052fd945e52c8a92eeb1c25cd7e673e513455e96',
}


def need(value, message):
    if not value:
        raise ValueError(message)


def fingerprint(path):
    path = _project_path(Path(path))
    data = path.read_bytes()
    return {'path': str(path.resolve()), 'bytes': len(data),
            'sha256': hashlib.sha256(data).hexdigest()}


def unique(rows, key, value):
    found = [row for row in rows if row[key] == value]
    need(len(found) == 1, f'Expected one {key}={value}; found {len(found)}')
    return found[0]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    need(not args.out.exists(), 'Output must be a new directory')
    inputs = []
    for name, expected in PINS.items():
        record = fingerprint(_project_path(ROOT / name))
        need(record['sha256'] == expected, 'Frozen input changed: ' + name)
        inputs.append(record)
    join = json.loads((_project_path(ROOT / JOIN)).read_text(encoding='utf-8'))
    binding = json.loads((_project_path(ROOT / BINDING)).read_text(encoding='utf-8'))
    definitions = json.loads((SOURCE / 'native_definitions.json').read_text(encoding='utf-8'))
    coverage = json.loads((SOURCE / 'coverage.json').read_text(encoding='utf-8'))

    map_path = SOURCE / 'raw' / (definitions['map_hash'] + '.bin')
    mapped = map_path.read_bytes()
    map_record = fingerprint(map_path)
    need(map_record['sha256'] == definitions['map_sha256'], 'Inventory map changed')
    inputs.append(map_record)
    map_rows = set(array(mapped, 8, 32))
    need(struct.unpack_from('<I', mapped, min(map_rows) - 8)[0] == 0x8080799B,
         'Inventory map row type changed')

    # Existing source proof supplies exact files, not a source-name heuristic.
    source_inputs = {_project_path(Path(row['path'])).name: row for row in binding['evidence_inputs']}
    shared_bytes = {}
    for name in ('80C36BB8.bin', '80C3223D.bin', '80C36BB5.bin'):
        expected = source_inputs[name]
        record = fingerprint(expected['path'])
        need(record['sha256'] == expected['sha256'], 'Shared source changed: ' + name)
        shared_bytes[name] = _project_path(Path(expected['path'])).read_bytes()
        inputs.append(record)
    contract = binding['source_binding_contract']
    need(contract['wrapper'] == '80C36BB8' and contract['program_selector'] == 'DB9D3510',
         'Anchor source contract changed')
    wrapper = shared_bytes['80C36BB8.bin']
    need(struct.unpack_from('<II', wrapper, 176)[0] == 0x80C3223D
         and struct.unpack_from('<I', wrapper, 188)[0] == 0x80C36BB5,
         'Shared wrapper members changed')
    modifier = shared_bytes['80C36BB5.bin']
    at = contract['modifier_row_offset']
    need(modifier[at:at + 56].hex() == contract['modifier_row_raw56_hex'],
         'Shared modifier row changed')
    need(resource(modifier, at + 0x30) == (0x80803446, 7872)
         and struct.unpack_from('<I', modifier, 7872 + 16)[0] == 0xDB9D3510,
         'Modifier no longer selects the proven program')
    program = shared_bytes['80C3223D.bin']
    at = contract['selected_program_offset']
    need(program[at:at + 248].hex() == contract['program_raw248_hex'],
         'Shared program row changed')
    action_keys = [row['action_key'] for row in binding['action_fields']]
    need([f'{key:08X}' for key in struct.unpack_from('<4I', program, at + 0xC8)] == action_keys,
         'Shared action fields changed')

    anchor = binding['source_item']['property_rows'][0]
    routes = []
    for element, item_hash in ITEMS.items():
        context = unique(coverage, 'inventory_hash', item_hash)
        need((context['character_class'], context['element'], context['category']) ==
             ('hunter', element, 'class'), 'Catalog context changed')
        item = unique(definitions['records'], 'inventory_hash', item_hash)
        source_path = SOURCE / 'raw' / (item['native_definition_hash'] + '.bin')
        record = fingerprint(source_path)
        raw = source_path.read_bytes()
        need(record['sha256'] == item['sha256'] and len(raw) == item['expected_bytes']
             and struct.unpack_from('<Q', raw)[0] == len(raw)
             and struct.unpack_from('<I', raw, 136)[0] == item_hash,
             'Source item identity/size/SHA changed')
        map_at = item['map_record_offset']
        need(map_at in map_rows and struct.unpack_from('<I', mapped, map_at)[0] == item_hash
             and struct.unpack_from('<I', mapped, map_at + 16)[0] == int(item['native_definition_hash'], 16),
             'Actual inventory map no longer binds this source item')
        kind, origin = resource(raw, 104)
        need(kind == 0x80807381, 'Item property container type changed')
        properties = array(raw, origin + 32, 40)
        need(len(properties) == 1 and struct.unpack_from('<I', raw, properties[0] - 8)[0] == 0x80807385,
             'Expected one typed modifier record')
        property_at = properties[0]
        need(raw[property_at:property_at + 40].hex() == anchor['raw40_hex'],
             'Item does not share the actual anchor modifier bytes')
        route = unique(join['records'], 'inventory_hash', item_hash)
        need(route['source_hash'] == item['native_definition_hash'] and len(route['property_rows']) == 1,
             'Frozen selector route source changed')
        row = route['property_rows'][0]
        for key in ('raw40_hex', 'source_selector_byte', 'local_parameter_key',
                    'conditional_source_slot', 'conditional_wrapper',
                    'source_to_runtime_mappings', 'selector_source_row_offset',
                    'selector_source_raw28_hex', 'lookup_source'):
            need(row[key] == anchor[key], 'Different shared selector route: ' + key)
        need(row['source_offset'] == property_at, 'Actual typed row offset differs')
        inputs.append(record)
        routes.append({'character_class': 'hunter', 'element': element,
                       'inventory_hash': item_hash, 'source_hash': item['native_definition_hash'],
                       'source_item': record, 'map_offset': map_at,
                       'map_raw32_hex': mapped[map_at:map_at + 32].hex(),
                       'property_offset': property_at, 'property_raw40_hex': row['raw40_hex'],
                       'conditional_source_slot': 9, 'selector': 44,
                       'modifier_key': '461BBBF9', 'shared_wrapper': '80C36BB8',
                       'program_selector': 'DB9D3510', 'selected_program_row': 3,
                       'conditional_static_shared_route_verified': True,
                       'runtime_activation_verified': False,
                       'element_specific_interactions_verified': False})

    report = {'status': 'four_item_routes_to_one_shared_conditional_marksman_action_set',
              'analysis_tool': fingerprint(__file__), 'inputs': inputs,
              'exe_version': '245048.26.10.05.2202.v500_live.main',
              'manifest_version': definitions['manifest_version'],
              'shared_action_keys': action_keys,
              'shared_source_clips': sorted({choice['hash32'] for row in binding['action_fields']
                                            for choice in row['conditional_choices']}),
              'routes': routes,
              'counts': {'element_specific_item_routes': 4, 'unique_shared_action_sets': 1,
                         'new_animation_files': 0, 'complete_fp_tp_skills': 0,
                         'integrated_native_skills': 0, 'live_verified_native_skills': 0},
              'scope': ['Conditional source contract inherited from the locked original named-action proof.',
                        'This proves shared authored action routing, not equal final behavior in all elements.',
                        'Element status/aspect/fragment effects and actual source selection remain unverified.',
                        'No view, phase, gameplay event, time unit or cancellation semantics is inferred.',
                        'No MOD code, original animation, runtime cache or game process was changed.']}
    args.out.mkdir(parents=True)
    destination = args.out / 'shared_marksman_binding.json'
    destination.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps({'report': str(destination.resolve()), 'sha256': fingerprint(destination)['sha256'],
                      'element_item_routes': 4, 'shared_action_sets': 1,
                      'completed_native_skills': 0}, ensure_ascii=False))


if __name__ == '__main__':
    main()
