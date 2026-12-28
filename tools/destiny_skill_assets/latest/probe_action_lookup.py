"""Cross-check current action lookup bytes with the existing selector decoder.

This verifies typed structure, topology, pool index bounds and actor socket
ownership. It does not execute a latest-game selector, recover its runtime
inputs, bind a skill or assign an animation to first/third person.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import importlib.util
import json
import math
from pathlib import Path
import sqlite3
import struct
import sys

from trace_player import array, pointer, resource, u32


def typed(blob, head, stride, expected):
    rows = array(blob, head, stride)
    if rows:
        if u32(blob, rows[0] - 8) != expected:
            raise ValueError(f'Unexpected array type at {head:X}')
        if struct.unpack_from('<Q', blob, rows[0] - 16)[0] != len(rows):
            raise ValueError(f'Array count copy differs at {head:X}')
    return rows


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', required=True, type=Path)
    args = parser.parse_args()
    root = _project_path(Path(__file__)).resolve().parents[3]
    decoder_path = _project_path(root / 'tools/weapon_pipeline/decode_action_selectors.py')
    inspector_path = decoder_path.with_name('inspect_clips.py')
    sys.path.insert(0, str(decoder_path.parent))
    spec = importlib.util.spec_from_file_location('current_existing_selectors', decoder_path)
    decoder = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(decoder)
    db = sqlite3.connect(args.out / 'package_index.sqlite3')
    sources = []

    def load(tag, expected):
        records = db.execute('SELECT class,size,package FROM entries WHERE hash=?', (int(tag, 16),)).fetchall()
        if len(records) != 1 or records[0][0] != expected:
            raise ValueError('Source class missing or ambiguous: ' + tag)
        blob = (args.out / 'raw' / (tag + '.bin')).read_bytes()
        if len(blob) != records[0][1] or struct.unpack_from('<Q', blob)[0] != len(blob):
            raise ValueError('Source size changed: ' + tag)
        sources.append(dict(hash=tag, class_id=f'{expected:08X}', bytes=len(blob), package=records[0][2],
                            sha256=hashlib.sha256(blob).hexdigest()))
        return blob

    owner = load('80C2FFB0', 0x80809B06)
    payload = resource(owner, 24)
    if payload is None or payload[0] != 0x808025F8:
        raise ValueError('Unexpected owner payload')
    slots = []
    for index in range(33):
        at = payload[1] + 0xA8 + index * 4
        tag = u32(owner, at)
        null = tag in (0xFFFFFFFF, 0x811C9DC5)
        records = [] if null else db.execute('SELECT class FROM entries WHERE hash=?', (tag,)).fetchall()
        if not null and len(records) != 1:
            raise ValueError('Owner slot target missing or ambiguous')
        slots.append(dict(index=index, offset=at, raw_u32=f'{tag:08X}',
                          sentinel=null, target_class=None if null else f'{records[0][0]:08X}',
                          member_semantics_verified=False, view=None))
    if slots[0]['raw_u32'] != '80C2FF98' or slots[1]['raw_u32'] != '80C2FF9B' or slots[3]['raw_u32'] != '80C2FF9C':
        raise ValueError('Owner pool/registry/lookup targets changed')
    pool = load('80C2FF98', 0x8080289F)
    handles = typed(pool, 8, 16, 0x80808BDF)
    bank = []
    for index, at in enumerate(typed(pool, 0x58, 48, 0x80808BDE)):
        handle_index = u32(pool, at + 40)
        if handle_index >= len(handles) or pool[at + 24:at + 40] != pool[handles[handle_index]:handles[handle_index] + 16]:
            raise ValueError('Pool descriptor/handle identity differs')
        bank.append(dict(row=index, bank_offset=at, name=f'{u32(pool, at + 16):08X}',
                         hash64=f'{struct.unpack_from("<Q", pool, at + 32)[0]:016X}', handle_index=handle_index))
    lookup = load('80C2FF9C', 0x80802612)
    labels = typed(lookup, 8, 8, 0x808025DB)
    definitions = typed(lookup, 24, 16, 0x808025DC)
    identities = [struct.unpack_from('<II', lookup, at) for at in labels]
    if any(a[0] >= b[0] for a, b in zip(identities, identities[1:])):
        raise ValueError('Lookup hashes are not unique ascending values')
    if {index for name, index in identities} != set(range(len(definitions))):
        raise ValueError('Lookup does not completely cover its definition indices')
    # Reuse the existing project decoder for its byte layout and topology checks.
    # Do not call select(): its executable oracle is SK2999, not this build.
    decoded = decoder.decode(lookup, bank, {})
    by_index = {}
    for row in decoded:
        by_index.setdefault(row['selector_index'], row)
    nodes = []
    for index, at in enumerate(definitions):
        kind, reserved = struct.unpack_from('<II', lookup, at)
        target = pointer(lookup, at + 8)
        cls = u32(lookup, target - 4)
        if reserved != 0 or (kind, cls) not in ((1, 0x808025E1), (2, 0x808025DF)):
            raise ValueError('Unknown lookup resource variant')
        row = by_index[index]
        if kind == 1:
            groups = [typed(lookup, target, 8, 0x808025E6)]
            byte_values = []
        else:
            groups = [typed(lookup, group, 8, 0x808025E6)
                      for group in typed(lookup, target, 16, 0x808025E4)]
            byte_values = [lookup[q] for q in typed(lookup, target + 16, 1, 0x80808912)]
            typed(lookup, target + 32, 36, 0x8080262A)
            typed(lookup, target + 48, 4, 0x80802629)
            if len(byte_values) != len(set(byte_values)) or set(byte_values) != {link[0] for link in row['links']}:
                raise ValueError('Byte values differ from first fields of signed16 link pairs')
        if [[q for q in group] for group in groups] != [[choice['offset'] for choice in group] for group in row['choices']]:
            raise ValueError('Independent typed choice traversal differs from existing decoder')
        for group in row['choices']:
            for choice in group:
                if not math.isfinite(choice['weight']):
                    raise ValueError('Nonfinite stored choice scalar')
                choice['bank_index_space_verified'] = False
                choice['scalar_semantics_verified'] = False
                choice['skill'] = choice['view'] = choice['phase'] = None
        nodes.append(dict(index=index, offset=at, variant_word=kind, resource_pointer_offset=at + 8,
                          payload_offset=target, payload_class=f'{cls:08X}',
                          choices=row['choices'], conditions=row['conditions'], signed16_links=row['links'],
                          link_first_field_values=byte_values, byte_values_link_set_equality_verified=kind == 2,
                          condition_execution_verified=False, view=None, skill=None, event_times=None))
    label_rows = []
    exact_labels = []
    for at, (name, index) in zip(labels, identities):
        matching = [choice for group in nodes[index]['choices'] for choice in group if int(choice['name'], 16) == name]
        record = dict(offset=at, name_hash=f'{name:08X}', definition_index=index,
                      candidate_strings=[], source_string_verified=False, view=None, skill=None)
        label_rows.append(record)
        if matching:
            exact_labels.append(dict(**record, matching_bank_rows=[c['bank_row'] for c in matching]))
    selector_blob = load('80C2FF9D', 0x8080260C)
    selector_indices = set()
    for at in typed(selector_blob, 8, 48, 0x80802539):
        index = u32(selector_blob, at)
        if index >= len(bank) or f'{struct.unpack_from("<Q", selector_blob, at + 16)[0]:016X}' != bank[index]['hash64']:
            raise ValueError('Independent selector/descriptor handle identity differs')
        selector_indices.add(index)
    choice_indices = {choice['bank_row'] for node in nodes for group in node['choices'] for choice in group}
    index_domains = dict(choice_distinct_indices=len(choice_indices), selector_distinct_indices=len(selector_indices),
        intersection=sorted(choice_indices & selector_indices), union_count=len(choice_indices | selector_indices),
        descriptor_count=len(bank), uncovered_descriptor_indices=sorted(set(range(len(bank))) - (choice_indices | selector_indices)),
        selector_descriptor_handle_identity_verified=True, choice_descriptor_index_space_verified=False,
        inferred_complement_association_rejected=True,
        reason='The sets nearly partition descriptors but overlap and leave gaps. Set sizes, bounds and complement proximity do not independently establish choice index semantics.')
    registry_blob = load('80C2FF9B', 0x80808AB6)
    registry_groups = typed(registry_blob, 8, 32, 0x80808ABA)
    for group in registry_groups:
        typed(registry_blob, group, 8, 0x80808ABE)
        typed(registry_blob, group + 16, 32, 0x80808ABD)
    registry = decoder.decode_registry(registry_blob, {})

    entity = load('80C304B0', 0x80809AD8)
    component_rows = typed(entity, 8, 12, 0x80809ACD)
    owned = {u32(entity, at) for at in component_rows}
    if 0x80C3ACBF not in owned or 0x80C3ABDE not in owned:
        raise ValueError('Actor does not own socket/skeleton components')
    # Current actor-owned records contain repeated lookup hashes. Their current
    # typed layout is evidence; names do not establish the component's consumer.
    movement_tag = '80C3AB55'
    if int(movement_tag, 16) not in owned:
        raise ValueError('Actor does not own the lookup-hash record component')
    movement = load(movement_tag, 0x80809B06)
    movement_instance = resource(movement, 16)
    movement_payload = resource(movement, 24)
    if movement_instance is None or movement_instance[0] != 0x80806402 or movement_payload is None or movement_payload[0] != 0x80806400:
        raise ValueError('Actor lookup-hash component classes changed')
    movement_head = movement_payload[1] + 0x68
    movement_rows = typed(movement, movement_head, 64, 0x80806405)
    native_schema_path=args.out/'current_native_schema_probe.json'
    native_schema_report=json.loads(native_schema_path.read_text(encoding='utf-8'))
    native_types={r['schema']:r for r in native_schema_report['records']}
    nested_stride=native_types['80806408']['declared_value_size']
    if (native_types['80806405']['declared_value_size']!=64 or nested_stride!=112
            or native_schema_report['source_version']!='245048.26.10.05.2202.v500_live.main'):
        raise ValueError('Current native movement declared strides changed')
    label_map = {int(row['name_hash'], 16): row for row in label_rows}
    movement_name_candidates = {int(decoder.fnv(name), 16): name
                                for name in ('double_jump', 'airborne', 'glide')}
    movement_records = []
    for index, at in enumerate(movement_rows):
        pairs = []
        for field in (16, 24, 32):
            first, second = struct.unpack_from('<II', movement, at + field)
            if first != second:
                raise ValueError('Observed actor record paired hashes differ')
            identity = label_map.get(first)
            pairs.append(dict(offsets=[at + field, at + field + 4], raw_hash=f'{first:08X}',
                paired_word_equality_verified=True,
                lookup_offset=identity['offset'] if identity else None,
                lookup_definition_index=identity['definition_index'] if identity else None,
                exact_lookup_hash_equality_verified=identity is not None,
                candidate_strings=([movement_name_candidates[first]] if first in movement_name_candidates else []),
                candidate_name_method='explicit_FNV_preimage_check_only',
                source_literal_string_verified=False, field_role_verified=False))
        nested = typed(movement, at + 48, nested_stride, 0x80806408)
        movement_records.append(dict(index=index, offset=at, raw_record_hex=movement[at:at + 64].hex(),
            raw_first_u32=u32(movement, at), hash_pairs=pairs,
            nested_head=at + 48, nested_count=len(nested), nested_element_class='80806408' if nested else None,
            nested_data_start=nested[0] if nested else None, nested_element_stride=nested_stride,
            nested_native_declared_stride_verified=True,
            nested_records=[dict(offset=p,raw_bytes=movement[p:p+nested_stride].hex()) for p in nested],
            nested_record_layout_decoded=False, state_semantics_verified=False,
            animation_dispatch_verified=False, skill=None, view=None, phase=None))
    property_offset = movement_payload[1] + 0x50
    property_tag = f'{u32(movement, property_offset):08X}'
    load(property_tag, 0x80809B23)
    actor_lookup_component = dict(entity='80C304B0', component=movement_tag,
        entity_component_offset=next(at for at in component_rows if u32(entity, at) == int(movement_tag, 16)),
        entity_component_index=next(i for i, at in enumerate(component_rows) if u32(entity, at) == int(movement_tag, 16)),
        instance_class='80806402', instance_offset=movement_instance[1], payload_class='80806400', payload_offset=movement_payload[1],
        records_head=movement_head, record_element_class='80806405', record_stride=64,
        records=movement_records, entity_component_ownership_verified=True,
        reflective_property_reference=dict(offset=property_offset, target=property_tag, target_class='80809B23',
            execution_field_semantics_verified=False, animation_resource_identity=False),
        component_role_verified=False, field_consumer_verified=False,
        runtime_state_assignment_verified=False, animation_dispatch_verified=False,
        skill_binding_verified=False,
        native_schema_evidence_sha256=hashlib.sha256(native_schema_path.read_bytes()).hexdigest(),
        note='Actor ownership, repeated hash equality and current declared record strides are confirmed. The lookup labels double_jump/airborne/glide are dictionary hypotheses, not source strings or proof of release, phase or animation dispatch. Nested field behavior remains unknown.')
    socket = load('80C3ACBF', 0x80809B06)
    socket_payload = resource(socket, 24)
    if socket_payload is None or socket_payload[0] != 0x8080819D:
        raise ValueError('Unexpected socket payload class')
    socket_rows = typed(socket, socket_payload[1] + 0xB8, 48, 0x808081A9)
    camera_rows = [at for at in socket_rows if u32(socket, at + 40) == int(decoder.fnv('fp_camera'), 16)]
    if len(camera_rows) != 1:
        raise ValueError('Actor camera name hash missing or ambiguous')
    camera_at = camera_rows[0]
    values = struct.unpack_from('<8f4I', socket, camera_at)
    if not all(math.isfinite(value) for value in values[:8]) or abs(sum(v * v for v in values[:4]) - 1) > 1e-5:
        raise ValueError('Invalid socket transform')
    skeleton = load('80C3ABDE', 0x80809B06)
    skeleton_payload = resource(skeleton, 24)
    if skeleton_payload is None or skeleton_payload[0] != 0x808081DE:
        raise ValueError('Unexpected skeleton payload class')
    bones = typed(skeleton, skeleton_payload[1] + 0x90, 16, 0x80808642)
    parent = values[9]
    if parent >= len(bones):
        raise ValueError('Socket parent out of bounds')
    parent_hash, parent_parent, child, sibling = struct.unpack_from('<Iiii', skeleton, bones[parent])
    camera = dict(entity='80C304B0', component='80C3ACBF', skeleton='80C3ABDE',
        payload_class='8080819D', payload_offset=socket_payload[1], sockets_head=socket_payload[1] + 0xB8,
        socket_element_class='808081A9', socket_stride=48, socket_count=len(socket_rows),
        offset=camera_at, field_offsets=dict(rotation_xyzw=camera_at, translation_xyz=camera_at + 16,
        scale=camera_at + 28, space=camera_at + 32, parent_index=camera_at + 36,
        name_hash=camera_at + 40, opaque=camera_at + 44),
        rotation_xyzw=list(values[:4]), translation_xyz=list(values[4:7]), scale=values[7],
        raw_space=values[8], parent_index=parent, name_hash=f'{values[10]:08X}',
        exact_fnv_preimage='fp_camera', source_literal_string_verified=False,
        raw_opaque=f'{values[11]:08X}', parent_name_hash=f'{parent_hash:08X}', parent_parent=parent_parent,
        entity_component_ownership_verified=True, parent_index_structural_binding_verified=True,
        latest_camera_execution_verified=False, dynamic_provider_execution_verified=False,
        skill_camera_binding_verified=False, skill_first_person_animation_binding_verified=False)
    counts = dict(lookup_rows=len(label_rows), definitions=len(nodes), simple_definitions=sum(n['variant_word'] == 1 for n in nodes),
                  conditional_definitions=sum(n['variant_word'] == 2 for n in nodes),
                  choices=sum(len(group) for n in nodes for group in n['choices']),
                  condition_records=sum(len(n['conditions']) for n in nodes),
                  link_records=sum(len(n['signed16_links']) for n in nodes),
                  exact_lookup_choice_descriptor_name_matches=len(exact_labels))
    result = dict(sources=sources, tool_dependencies=[dict(path=str(path), sha256=hashlib.sha256(path.read_bytes()).hexdigest())
                  for path in (_project_path(Path(__file__)), decoder_path, inspector_path, _project_path(Path(__file__)).with_name('trace_player.py'))],
        source_lock_sha256=hashlib.sha256((args.out / 'source_lock.json').read_bytes()).hexdigest(),
        owner='80C2FFB0', owner_payload_offset=payload[1], owner_payload_class='808025F8', owner_tag_slots=slots,
        lookup='80C2FF9C', lookup_head=8, definitions_head=24, lookup_element_class='808025DB',
        definition_element_class='808025DC', lookup_rows=label_rows, definitions=nodes,
        exact_lookup_choice_descriptor_name_matches=exact_labels, registry='80C2FF9B', token_registry=registry,
        index_domain_comparison=index_domains, current_actor_lookup_hash_component=actor_lookup_component,
        current_actor_camera=camera, counts=counts,
        independent_typed_traversal_matches_existing_decoder=True,
        lookup_definition_index_space_verified=True, choice_index_bounds_verified=True,
        choice_descriptor_index_space_verified=False, latest_selector_execution_verified=False,
        native_runtime_input_assignment_verified=False, first_person_animation_binding_verified=False,
        third_person_animation_binding_verified=False, original_event_timing_verified=False,
        skill_animation_bindings_confirmed=0,
        note='Choices are in descriptor bounds; eight exact lookup/choice descriptor label identities corroborate the candidate bank association. Bounds alone do not prove the whole index space. Existing select() and old executable oracles were not run. No lookup label, socket name, registry token or fallback is a skill release binding.')
    (args.out / 'action_lookup_probe.json').write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(**counts, actor_socket_count=len(socket_rows), skill_bindings=0)))


if __name__ == '__main__':
    main()
