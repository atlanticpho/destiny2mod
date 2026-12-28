"""Probe current-build named reflection members and ability-manager defaults.

This reads the shipped 808000EF -> 8080010F records, not a live process.
Its field-offset interpretation is cross-checked against independently parsed
8080012F declarations. Method indices are never treated as byte offsets.
"""
import argparse
import hashlib
import json
from pathlib import Path
import re
import sqlite3
import struct

from export_skeleton import fnv1
from trace_player import pointer, resource, u32


def parse_named_members(b):
    """Return strict current-format named fields/methods, or a refusal reason.

    Fourteen files in the current bounded 203-file scope do not satisfy all
    these checks. Callers must retain their errors rather than force a layout.
    """
    if len(b) < 88 or struct.unpack_from('<Q', b)[0] != len(b):
        raise ValueError('Named reflection file size/header mismatch')
    reflected = resource(b, 40)
    if not reflected or reflected[0] != 0x808000EF:
        raise ValueError('Named reflection resource is not 808000EF')
    block = resource(b, reflected[1] + 40)
    if not block or block[0] != 0x8080010F:
        raise ValueError('Named member resource is not 8080010F')
    head = block[1]
    if head + 24 > len(b):
        raise ValueError('Named member header out of bounds')
    count = struct.unpack_from('<Q', b, head)[0]
    size, raw_unknown, counterpart, reserved = struct.unpack_from('<4I', b, head + 8)
    if size != u32(b, 20):
        raise ValueError(f'Named member struct size {size} differs from dynamic header {u32(b, 20)}')
    if reserved or count > 10000 or head + 24 + count * 24 > len(b):
        raise ValueError('Named member count/extent/reserved mismatch')
    fields, methods, names = [], [], set()
    for index in range(count):
        row = head + 24 + index * 24
        name_offset = pointer(b, row)
        end = b.find(b'\0', name_offset, min(len(b), name_offset + 4096))
        if end < 0 or not re.fullmatch(rb'[A-Za-z_][A-Za-z0-9_.:]*', b[name_offset:end]):
            raise ValueError(f'Invalid named member literal at record {row:X}')
        name = b[name_offset:end].decode('ascii')
        if name in names:
            raise ValueError(f'Duplicate named member literal {name}')
        names.add(name)
        typ, value, flags, zero = struct.unpack_from('<4I', b, row + 8)
        if zero:
            raise ValueError(f'Named member reserved value nonzero at {row:X}')
        entry = dict(index=index, record_offset=row, name_pointer_offset=row,
                     name_literal_offset=name_offset, name=name, name_hash=fnv1(name),
                     raw_type_or_owner_handle=f'{typ:08X}', raw_flags=f'{flags:08X}',
                     raw_record_hex=b[row:row + 24].hex())
        if flags & 0xFFFF == 0x16:
            entry.update(method_index=value, execution_or_signature_decoded=False)
            methods.append(entry)
        else:
            if value >= size:
                raise ValueError(f'Named field {name} byte offset {value} outside struct {size}')
            entry.update(byte_offset=value, type_handle=f'{typ:08X}',
                         nested_type_layout_decoded=False)
            fields.append(entry)
    return dict(reflection_resource_offset=reflected[1], reflection_class='808000EF',
                member_header_offset=head, member_class='8080010F', member_count=count,
                member_stride=24, struct_size=size, raw_unknown_header=raw_unknown,
                counterpart_handle=f'{counterpart:08X}', fields=fields, methods=methods,
                method_classification='observed flags low16 == 0x16; method execution not decoded')


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    schemas = json.loads((a.out / 'native_runtime_schemas.json').read_text('utf-8'))['records']
    db = sqlite3.connect(a.out / 'package_index.sqlite3')
    sources, decoded, refused, comparisons = [], {}, [], []
    for schema in schemas:
        tag = schema['hash']
        b = (a.out / 'raw' / (tag + '.bin')).read_bytes()
        sha = hashlib.sha256(b).hexdigest()
        if sha != schema['sha256']:
            raise ValueError(f'Existing schema SHA differs: {tag}')
        try:
            parsed = parse_named_members(b)
        except (ValueError, struct.error) as e:
            refused.append(dict(hash=tag, source_sha256=sha, error=str(e)))
            continue
        decoded[tag] = parsed
        for prop in schema['properties']:
            matches = [x for x in parsed['fields'] if x['name_hash'] == prop['name_hash']
                       and x['type_handle'] == prop['type_handle']
                       and x['byte_offset'] == prop['byte_offset']]
            if len(matches) != 1:
                raise ValueError(f'Independent declared-property identity mismatch: {tag} {prop}')
            comparisons.append(dict(source_hash=tag, declared_property_record_offset=prop['record_offset'],
                                    named_member_record_offset=matches[0]['record_offset'],
                                    name=matches[0]['name'], type_handle=prop['type_handle'],
                                    byte_offset=prop['byte_offset'], identity_verified=True))
    selected = ['80C2FE55', '80C2FE58', '80C3034F', '80C30354', '80C0D76C', '80C0D76D']
    selected_members = []
    for tag in selected:
        schema = next(x for x in schemas if x['hash'] == tag)
        selected_members.append(dict(hash=tag, source_sha256=schema['sha256'],
                                     package=schema['package'], **decoded[tag]))

    tag = '80C2FEC8'
    b = (a.out / 'raw' / (tag + '.bin')).read_bytes()
    meta = db.execute('SELECT class,size,package FROM entries WHERE hash=?', (int(tag, 16),)).fetchall()
    if len(meta) != 1 or meta[0][0] != 0x80809B06 or len(b) != meta[0][1]:
        raise ValueError('Ability-manager component source identity mismatch')
    sources.append(dict(hash=tag, class_id='80809B06', package=meta[0][2],
                        bytes=len(b), sha256=hashlib.sha256(b).hexdigest()))
    payloads, references = [], []
    for slot, schema_hash in [(16, '80C2FE55'), (24, '80C2FE58')]:
        payload = resource(b, slot)
        if not payload or f'{payload[0]:08X}' != schema_hash:
            raise ValueError('Current ability-manager type/payload changed')
        origin = payload[1]
        definition = decoded[schema_hash]
        if origin + definition['struct_size'] > len(b):
            raise ValueError('Ability-manager payload extent invalid')
        field_rows = []
        offsets = sorted({x['byte_offset'] for x in definition['fields']} | {definition['struct_size']})
        for field in definition['fields']:
            start = origin + field['byte_offset']
            end = origin + next(x for x in offsets if x > field['byte_offset'])
            # These bytes stop at the next named field; they are not a decoded
            # type extent, especially for inherited/container-valued fields.
            hits = []
            for o in range(start, end - 3, 4):
                value = u32(b, o)
                if value < 0x80810000 or value == 0xFFFFFFFF:
                    continue
                targets = db.execute('SELECT class,size FROM entries WHERE hash=?', (value,)).fetchall()
                if targets:
                    hits.append(dict(offset=o, hash=f'{value:08X}',
                                     targets=[dict(class_id=f'{c:08X}', bytes=n) for c, n in targets],
                                     typed_reference_semantics_verified=False))
            row = dict(name=field['name'], type_handle=field['type_handle'],
                       named_member_record_offset=field['record_offset'],
                       byte_offset=field['byte_offset'], source_offset=start,
                       next_named_field_offset=end, bytes_to_next_named_field=b[start:end].hex(),
                       byte_extent_is_type_size=False, indexed_u32_value_candidates=hits)
            if field['name'] in ('definition_reference', 'default_instance_reference'):
                source, typ, target, zero = struct.unpack_from('<4I', b, start)
                expected = '80C2FE58' if slot == 16 else '80C2FE55'
                expected_offset = resource(b, 24 if slot == 16 else 16)[1]
                if source != int(tag, 16) or f'{typ:08X}' != expected or target != expected_offset or zero:
                    raise ValueError('Named counterpart source/type/offset identity mismatch')
                row['counterpart_reference'] = dict(source_hash=tag, type_handle=expected,
                                                   target_offset=target, identity_verified=True)
            if field['name'] == 'parts':
                row['serialized_array_header_u64'] = list(struct.unpack_from('<QQ', b, start))
                if row['serialized_array_header_u64'] != [0, 0]:
                    raise ValueError('Ability manager default parts no longer empty')
                row['serialized_default_array_empty']=True
            for hit in hits:
                if hit['targets'][0]['class_id'] == '80809B23':
                    references.append(dict(field_name=field['name'], **hit))
            field_rows.append(row)
        payloads.append(dict(pointer_offset=slot, type_definition=schema_hash, origin=origin,
                             struct_size=definition['struct_size'], fields=field_rows,
                             source_is_serialized_default_template=True,
                             runtime_container_population_verified=False))

    property_paths = []
    for ref in references:
        path = a.out / 'raw' / (ref['hash'] + '.bin')
        if not path.exists():
            property_paths.append(dict(**ref, missing=True))
            continue
        data = path.read_bytes()
        count = u32(data, 16)
        if len(data) != struct.unpack_from('<Q', data)[0] or count > 10000:
            raise ValueError('Reflection path header/count invalid')
        if count:
            row_start = pointer(data, 24) + 16
            if u32(data, row_start - 8) != 0x80809B25 or row_start + count * 24 != len(data):
                raise ValueError('Reflection path typed rows/extent changed')
        else:
            row_start = 0
        rows = [dict(record_offset=row_start + i * 24,
                     raw_u32=list(struct.unpack_from('<6I', data, row_start + i * 24))) for i in range(count)]
        property_paths.append(dict(**ref, missing=False, sha256=hashlib.sha256(data).hexdigest(),
                                   bytes=len(data), raw_header_u32=list(struct.unpack_from('<4I', data, 8)),
                                   rows=rows, role='reflective member path, not ability-resource tag',
                                   path_execution_and_member_indices_decoded=False))
    # Named scalar slots and debug presets are shipped definitions; none of
    # these default values establish a live player's selected skill or state.
    datum_tag = '80C0D775'
    datum = (a.out / 'raw' / (datum_tag + '.bin')).read_bytes()
    datum_meta = db.execute('SELECT class,size,package FROM entries WHERE hash=?',
                            (int(datum_tag, 16),)).fetchall()
    if len(datum_meta) != 1 or datum_meta[0][0] != 0x80809B06 or len(datum) != datum_meta[0][1]:
        raise ValueError('Current player datum component source identity mismatch')
    datum_payload = resource(datum, 24)
    if not datum_payload or datum_payload[0] != 0x80C0D76C:
        raise ValueError('Current player datum definition payload type changed')
    datum_origin = datum_payload[1]
    datum_type = decoded['80C0D76C']
    datum_fields = {f['name']: f for f in datum_type['fields']}
    datum_source = dict(hash=datum_tag, class_id='80809B06', package=datum_meta[0][2],
                        bytes=len(datum), sha256=hashlib.sha256(datum).hexdigest())
    sources.append(datum_source)

    def datum_field(name, size):
        f = datum_fields[name]
        at = datum_origin + f['byte_offset']
        if at + size > len(datum):
            raise ValueError('Player datum named field outside source')
        return dict(name=name, type_handle=f['type_handle'],
                    named_member_record_offset=f['record_offset'],
                    name_literal_offset=f['name_literal_offset'],
                    byte_offset=f['byte_offset'], source_offset=at,
                    raw_bytes=datum[at:at + size].hex())

    config_ref = datum_field('abilities_configuration', 16)
    target_tag, target_type, target_offset, target_reserved = struct.unpack_from(
        '<4I', datum, config_ref['source_offset'])
    config_tag = f'{target_tag:08X}'
    config = (a.out / 'raw' / (config_tag + '.bin')).read_bytes()
    config_payload = resource(config, 24)
    config_abilities = next(f for f in decoded['80C0D76D']['fields'] if f['name'] == 'abilities')
    if (not config_payload or config_payload[0] != 0x80C0D76D or target_reserved
            or f'{target_type:08X}' != config_abilities['type_handle']
            or target_offset != config_payload[1] + config_abilities['byte_offset']):
        raise ValueError('Player datum -> declared configuration abilities identity mismatch')
    config_ref.update(target_source_hash=config_tag,
                      target_source_sha256=hashlib.sha256(config).hexdigest(),
                      target_definition_type='80C0D76D', target_payload_offset=config_payload[1],
                      target_array_type=f'{target_type:08X}', target_array_header_offset=target_offset,
                      target_named_field=config_abilities, identity_verified=True,
                      current_player_loadout_or_runtime_selection_verified=False)

    presets = datum_field('preset_debug_builds', 16)
    head = presets['source_offset']
    count = struct.unpack_from('<Q', datum, head)[0]
    body = pointer(datum, head + 8)
    start = body + 16
    if (body + 16 > len(datum) or u32(datum, start - 8) != 0x8080601C
            or struct.unpack_from('<Q', datum, body)[0] != count):
        raise ValueError('Current debug preset typed array header identity mismatch')
    declared_count = datum_field('preset_debug_build_count', 4)
    declared_count['raw_u32_value'] = u32(datum, declared_count['source_offset'])
    if declared_count['raw_u32_value'] != count:
        raise ValueError('Player datum debug preset count fields disagree')
    native_schema_path=a.out/'current_native_schema_probe.json'
    native_schema_report=json.loads(native_schema_path.read_text(encoding='utf-8'))
    native_preset=next(r for r in native_schema_report['records'] if r['schema']=='8080601C')
    native_stride=native_preset['declared_value_size']
    if (native_schema_report['source_version']!='245048.26.10.05.2202.v500_live.main'
            or not native_schema_report['debug_preset_stride_check']['element_stride_verified']
            or start+count*native_stride>len(datum)):
        raise ValueError('Current native preset stride evidence disagrees with source bounds')
    presets.update(count=count, array_body_offset=body, element_start_offset=start,
                   element_class='8080601C', array_body_header_raw_bytes=datum[body:start].hex(),
                   independent_count_field=declared_count, count_identity_verified=True,
                   element_stride=native_stride, native_declared_stride_verified=True,
                   native_schema_evidence_sha256=hashlib.sha256(native_schema_path.read_bytes()).hexdigest(),
                   element_layout_decoded=False,
                   preset_skill_contents_decoded=False,
                   current_player_loadout_or_runtime_selection_verified=False)
    slot_names = ['ability_slot_LB', 'ability_slot_super', 'ability_slot_RB',
                  'ability_slot_vert_movement', 'ability_slot_hori_movement',
                  'ability_slot_summon_vehicle', 'ability_slot_air_move',
                  'ability_class_ability', 'ability_slot_weapon',
                  'ability_utility_ability', 'ability_auxiliary_energy', 'ability_slot_count']
    slots = []
    for name in slot_names:
        row = datum_field(name, 4)
        if row['type_handle'] != '80800007':
            raise ValueError('Player datum slot field type changed')
        row.update(raw_u32_value=u32(datum, row['source_offset']),
                   name_and_value_source_verified=True,
                   input_binding_and_current_skill_selection_verified=False)
        slots.append(row)
    datum_report = dict(source=datum_source, pointer_offset=24, definition_type='80C0D76C',
                        definition_source_sha256=next(s['sha256'] for s in schemas if s['hash'] == '80C0D76C'),
                        payload_origin=datum_origin, abilities_configuration_reference=config_ref,
                        preset_debug_builds=presets, configured_slot_fields=slots,
                        native_enum_type_claimed=False, current_loadout_state_or_action_binding_verified=False,
                        note='Named scalar slot fields and a 90-entry serialized debug-preset array are confirmed. '
                             'Current native metadata confirms the element stride; preset field semantics remain unknown, no preset skill content is inferred, and '
                             'these defaults do not establish a live loadout, release state or animation binding.')
    lock = json.loads((a.out / 'source_lock_extended.json').read_text('utf-8'))
    result = dict(source_version=lock['exe_version'], source_exe_sha256=lock['exe_sha256'],
                  scope='Shipped dynamic member metadata plus current player script ability-manager default component',
                  source_files=sources, named_member_format=dict(successful_schemas=len(decoded),
                      refused_schemas=refused, independent_declared_property_checks=comparisons,
                      independent_declared_property_checks_count=len(comparisons),
                      data_field_count=sum(len(x['fields']) for x in decoded.values()),
                      method_count=sum(len(x['methods']) for x in decoded.values()),
                      static_EXE_schema_recovered=False),
                  selected_named_member_definitions=selected_members,
                  ability_manager_payloads=payloads, definition_reflective_paths=property_paths,
                  player_datum_definition=datum_report,
                  concrete_ability_resource_bindings_confirmed=0, skill_animation_bindings_confirmed=0,
                  scripts_executed=False, live_process_read=False,
                  note='Named inherited fields are located and counterpart references cross-checked. '
                       'The shipped manager has an empty default parts array and sentinel/runtime containers; '
                       'no concrete ability-to-action binding is established by these template values.')
    (a.out / 'ability_manager_probe.json').write_text(json.dumps(result, indent=2) + '\n', encoding='utf-8')
    print('named schemas', len(decoded), 'refused', len(refused), 'independent property matches', len(comparisons),
          'manager reflective paths', len(property_paths), 'ability/action bindings 0')


if __name__ == '__main__':
    main()
