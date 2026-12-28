"""Read bounded static schemas from the existing current-build recovery image.

No bootstrap, VM, game, DLL, process-memory read or native callback is executed.
The image is a partial offline checkpoint; its static source declarations do
not establish a current player skill, phase, event, control pose or FPS.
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

PROJECT = _project_path(Path(__file__)).resolve().parents[3]
for directory in (_project_path(PROJECT / 'build/weapon-tools/python'), _project_path(PROJECT / 'tools/weapon_pipeline')):
    sys.path.insert(0, str(directory))

from current_native_schema_index import CurrentSchemaIndex, ROOT, ROOT_SIZE, SOURCE_TABLE, COUNT
from divinity_current_native_index import CurrentNativeIndex, BASE
from trace_player import pointer, resource, u32


EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
IMAGE_SHA = '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'
CURRENT = _project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review')
IMAGE = CURRENT / 'current-metadata-stage2-image.bin'
TARGETS = {
    '80806400', '80806402', '80806401', '80806405', '80806406', '80806408',
    '8080601B', '8080601C', '80802091', '80808BE0', '80808B5F', '80808C5F',
    '808081DE', '808025F8', '80802612', '808025DB', '808025DC', '808025DF', '808025E1',
    # Explicit current manager/Titan member and base types, not neighboring IDs.
    '80802E3C', '80802E42', '8080AE90', '8080AE94', '8080AE96', '8080AE98',
    '80809A9F', '80809A9E', '80802BD0', '80802B83', '80802BDC',
}


def sha(data):
    return hashlib.sha256(data).hexdigest()


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def declared_fields(index, row):
    """The existing current compiler declaration layout, with explicit bounds.

    Reference: weapon_pipeline/audit_bow_factory_source_callers_current.py
    declared_fields(). The preceding base declaration is not actual member 0.
    """
    image = index.native.image
    at = int(row['metadata_rva'], 16)
    end = at + row['metadata_size']
    if row['metadata_size'] < 0x58:
        return dict(status='no_admitted_declaration_section', fields=[])
    rel = struct.unpack_from('<q', image, at + 0x50)[0]
    if not rel:
        return dict(status='no_declared_property_pointer', fields=[])
    table = at + 0x50 + rel
    if not at + 4 <= table or table + 24 > end:
        raise ValueError('Current compiler property section outside metadata bounds')
    if u32(image, table - 4) != 0x8080012F:
        raise ValueError('Current compiler property section class changed')
    count = struct.unpack_from('<Q', image, table)[0]
    if count > 4096 or table + 24 + count * 12 > end:
        raise ValueError('Current compiler property count/extent invalid')
    fields = []
    for i in range(count):
        record = table + 24 + i * 12
        name, typ, offset = struct.unpack_from('<III', image, record)
        if offset >= row['declared_value_size']:
            raise ValueError('Current compiler property offset outside declared value')
        fields.append(dict(record_rva=hex(record), name_hash=f'{name:08X}',
                           type_handle=f'{typ:08X}', byte_offset=offset,
                           raw_record_hex=image[record:record + 12].hex()))
    return dict(status='bounds_class_and_field_offsets_verified', table_rva=hex(table),
                field_count=count, stride=12, base_declaration_raw_hex=image[table + 8:table + 24].hex(),
                fields=fields)


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    lock = read(a.out / 'source_lock_extended.json')
    if lock['exe_sha256'] != EXE_SHA:
        raise ValueError('Skill source lock does not identify the frozen current executable')
    exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
    if sha(exe.read_bytes()) != EXE_SHA:
        raise ValueError('Installed current executable SHA changed')
    image_bytes = IMAGE.read_bytes()
    if sha(image_bytes) != IMAGE_SHA:
        raise ValueError('Frozen current recovery image SHA changed')
    checkpoint_path = CURRENT / 'bootstrap/checkpoint.json'
    checkpoint = read(checkpoint_path)
    if checkpoint['executable_sha256'] != EXE_SHA or checkpoint['image_sha256'] != IMAGE_SHA:
        raise ValueError('Checkpoint/current executable/recovery image association mismatch')
    synthetic = CURRENT / 'bootstrap/synthetic-image.bin'
    if sha(synthetic.read_bytes()) != IMAGE_SHA:
        raise ValueError('Saved checkpoint image differs from frozen recovery image')
    probe_path = CURRENT / 'bootstrap/probe.json'
    saved_probe = read(probe_path)
    if (saved_probe['executable_sha256'] != EXE_SHA or saved_probe['synthetic_image_sha256'] != IMAGE_SHA
            or saved_probe['host_game_execution'] or saved_probe['host_dll_loading'] or saved_probe['network_access']):
        raise ValueError('Saved bootstrap provenance/boundary differs')
    # The default expected SHA is deliberately retained; no caller override is
    # exposed and the immutable index independently checks all source rows.
    native = CurrentNativeIndex(IMAGE)
    schemas = CurrentSchemaIndex(native)
    if native.sha256 != IMAGE_SHA or len(schemas.rows) != COUNT:
        raise ValueError('Current schema index fingerprint/count mismatch')

    records, refused = {}, []

    def admit(tag, reason):
        if tag in records:
            records[tag]['admission_reasons'].append(reason)
            return
        if len(records) >= 256:
            raise ValueError('Bounded current schema export would exceed 256; refusing expansion')
        try:
            identity = schemas.schema(tag)
            properties = declared_fields(schemas, identity)
        except ValueError as e:
            refused.append(dict(schema=tag, reason=reason, error=str(e)))
            return
        at = int(identity['metadata_rva'], 16)
        data = native.image[at:at + identity['metadata_size']]
        if sha(data) != identity['metadata_sha256']:
            raise ValueError('Current schema record digest changed')
        records[tag] = dict(**identity, admission_reasons=[reason], declarations=properties,
                            metadata_raw_hex=data.hex(), native_registration_executed=False,
                            all_native_fields_or_semantics_recovered=False)

    for tag in sorted(TARGETS):
        admit(tag, 'explicit current action/movement/control/rig/preset or manager/Titan source type')
    direct = list(records.values())
    for row in direct:
        for field in row['declarations']['fields']:
            admit(field['type_handle'], f"one declared field level from {row['schema']}@{field['byte_offset']:X}")
    if refused:
        raise ValueError('Explicit or one-level schema refusal: ' + json.dumps(refused))

    def source(tag):
        path = a.out / 'raw' / (tag + '.bin')
        data = path.read_bytes()
        return data, dict(hash=tag, path=str(path), bytes=len(data), sha256=sha(data))

    def typed_array(data, head, element, expected_count=None):
        count = struct.unpack_from('<Q', data, head)[0]
        if expected_count is not None and count != expected_count:
            raise ValueError('Current typed array count changed')
        stride = records[element]['declared_value_size']
        if not count:
            return dict(header_offset=head, count=0, element_class=element, element_stride=stride,
                        source_header_hex=data[head:head + 16].hex(), records=[],
                        native_declared_stride_verified=True)
        body = pointer(data, head + 8)
        start = body + 16
        if (start + count * stride > len(data) or u32(data, start - 8) != int(element, 16)
                or struct.unpack_from('<Q', data, body)[0] != count):
            raise ValueError('Current typed array element/count/stride/extent mismatch')
        return dict(header_offset=head, count=count, array_body_offset=body, element_start_offset=start,
                    element_class=element, element_stride=stride, element_end_offset=start + count * stride,
                    source_header_hex=data[head:head + 16].hex(), body_header_hex=data[body:start].hex(),
                    records=[dict(index=i, source_offset=start + i * stride,
                                  raw_bytes=data[start + i * stride:start + (i + 1) * stride].hex())
                             for i in range(count)],
                    native_declared_stride_verified=True, element_value_semantics_verified=False)

    movement, movement_source = source('80C3AB55')
    typ, origin = resource(movement, 24)
    if typ != 0x80806400:
        raise ValueError('Current movement source type changed')
    array_field = next(f for f in records['80806400']['declarations']['fields']
                       if f['type_handle'] == '80806401')
    movement_array = typed_array(movement, origin + array_field['byte_offset'], '80806405', 4)
    nested_field = next(f for f in records['80806405']['declarations']['fields']
                        if f['type_handle'] == '80806406')
    for row in movement_array['records']:
        row['nested_declared_array'] = typed_array(movement, row['source_offset'] + nested_field['byte_offset'],
                                                   '80806408')
    movement_check = dict(source=movement_source, pointer_offset=24, type_handle='80806400',
                          payload_origin=origin, declared_array_field=array_field,
                          array=movement_array, nested_array_field=nested_field,
                          source_type_and_stride_verified=True, skill_action_event_semantics_verified=False)

    datum, datum_source = source('80C0D775')
    datum_type, datum_origin = resource(datum, 24)
    if datum_type != 0x80C0D76C:
        raise ValueError('Current player datum definition type changed')
    dynamic = next(r for r in read(a.out / 'native_runtime_schemas.json')['records'] if r['hash'] == '80C0D76C')
    fields = {f['name']: f for f in dynamic['named_members']['data']['fields']}
    preset_field = fields['preset_debug_builds']
    # Store exact array extent and edge bytes without interpreting or copying
    # all 90 debug loadouts as if they were approved current skill definitions.
    preset_array = typed_array(datum, datum_origin + preset_field['byte_offset'], '8080601C', 90)
    count_field = fields['preset_debug_build_count']
    count_at = datum_origin + count_field['byte_offset']
    if u32(datum, count_at) != preset_array['count']:
        raise ValueError('Independent debug preset count differs')
    preset_array['first_record_edge_hex'] = preset_array['records'][0]['raw_bytes'][:128]
    preset_array['last_record_edge_hex'] = preset_array['records'][-1]['raw_bytes'][-128:]
    del preset_array['records']
    preset_array['raw_source_region_sha256'] = sha(datum[preset_array['element_start_offset']:preset_array['element_end_offset']])
    preset_check = dict(source=datum_source, definition_type='80C0D76C', payload_origin=datum_origin,
                        named_array_field=preset_field, array=preset_array,
                        independent_count_field=dict(name=count_field['name'], source_offset=count_at,
                                                     raw_bytes=datum[count_at:count_at + 4].hex(), value=u32(datum, count_at)),
                        stride=records['8080601C']['declared_value_size'], element_stride_verified=True,
                        complete_element_fields_decoded=False, preset_skill_contents_decoded=False,
                        current_loadout_selection_verified=False)
    reference = _project_path(PROJECT / 'tools/weapon_pipeline/audit_bow_factory_source_callers_current.py')
    dependencies = [_project_path(PROJECT / 'tools/weapon_pipeline/divinity_current_native_index.py'),
                    _project_path(PROJECT / 'tools/weapon_pipeline/current_native_schema_index.py'), reference]
    report = dict(source_version=lock['exe_version'], installed_executable=dict(path=str(exe), sha256=EXE_SHA),
                  frozen_image=dict(path=str(IMAGE), sha256=IMAGE_SHA, bytes=len(native.image), image_base=hex(BASE),
                                    kind='partial offline current TLS-bootstrap checkpoint; not initialized/runnable game'),
                  checkpoint=dict(path=str(checkpoint_path), sha256=sha(checkpoint_path.read_bytes()),
                                  executable_sha256=checkpoint['executable_sha256'], image_sha256=checkpoint['image_sha256'],
                                  synthetic_image_path=str(synthetic), provenance_probe_path=str(probe_path),
                                  provenance_probe_sha256=sha(probe_path.read_bytes()),
                                  saved_stop=saved_probe['stop'], saved_rip=saved_probe['final_rip']),
                  compiler_source_index=dict(root_rva=hex(ROOT), root_size=ROOT_SIZE,
                                            source_table_rva=hex(SOURCE_TABLE), count=COUNT,
                                            original_reader_rva='0x1404CF0', original_table_layout_checks_passed=True),
                  dependencies=[dict(path=str(x), sha256=sha(x.read_bytes())) for x in dependencies],
                  scope=dict(direct_targets=sorted(TARGETS), depth_of_additional_declared_fields=1,
                             maximum_records=256, exported_records=len(records), generic_type_arguments_followed=False),
                  records=[records[k] for k in sorted(records)], refused=refused,
                  movement_source_type_and_stride_check=movement_check, debug_preset_stride_check=preset_check,
                  partial_bootstrap_boundary=dict(readable_scope='Recovered first .text/.rdata/.data and compiler metadata in .vmp0',
                      remaining='Second protected .text bootstrap and later initialization remain incomplete; protected entry points may remain',
                      static_CPP_initialization_executed=False, live_actor_or_resource_cache_initialized=False),
                  this_probe_executed_bootstrap=False, this_probe_executed_VM_or_native_callbacks=False,
                  actual_game_process_started=False, live_process_memory_read=False,
                  skill_animation_bindings_confirmed=0, event_times_recovered=False, animation_fps_recovered=False,
                  pose_solver_recovered=False,
                  note='Current static schema metadata and declared sizes are now available and supersede a disk-only absence inference. '
                       'Exact source arrays use current declared strides; field names/behavior, live selection, '
                       'events, FPS and pose solving require separate evidence.')
    (a.out / 'current_native_schema_probe.json').write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print('current immutable compiler schemas', len(records), 'movement stride', movement_array['element_stride'],
          'nested stride', records['80806408']['declared_value_size'], 'preset stride', preset_check['stride'],
          'skill bindings 0; no VM/game executed')


if __name__ == '__main__':
    main()
