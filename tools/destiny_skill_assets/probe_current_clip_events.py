"""Inventory current typed clip event records without assigning skills or seconds.

The weapon parser is a useful pointer-layout lead. Its default 30 fps, two
accepted record kinds and audio semantics are not imported as current proof.
Every object is bounded by the hash-frozen current compiler declaration.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
import sys

PROJECT = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import CurrentNativeIndex
from probe_current_native_schemas import declared_fields


def sha(data):
    return hashlib.sha256(data).hexdigest()


def read(path):
    return json.loads(path.read_text('utf-8-sig'))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path, default=_project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010'))
    parser.add_argument('--out', type=Path, default=_project_path(PROJECT / 'build/current-clip-event-followup-20261010'))
    args = parser.parse_args()
    source, out = args.source.resolve(), args.out.resolve()
    out.mkdir(parents=True, exist_ok=True)
    native = CurrentNativeIndex(_project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    index = CurrentSchemaIndex(native)
    lock_path = source / 'source_lock_extended.json'
    lock = read(lock_path)
    if lock['exe_sha256'] != 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3':
        raise ValueError('Current event structural seeds require the frozen 245048 executable')
    source_index_path = source / 'current_codec_followup/serialized_source_index.json'
    source_index = read(source_index_path)
    schemas = {}

    def declaration(tag):
        tag = f'{tag:08X}' if isinstance(tag, int) else tag
        if tag not in schemas:
            row = index.schema(tag)
            row['declared_properties'] = declared_fields(index, row)
            at = int(row['metadata_rva'], 16)
            row['metadata_raw_hex'] = native.image[at:at + row['metadata_size']].hex()
            schemas[tag] = row
        return schemas[tag]

    root = declaration('80808BE0')
    fields = {r['byte_offset']: r['type_handle'] for r in root['declared_properties']['fields']}
    if fields.get(0x160) != '80808B19':
        raise ValueError('Current clip declared +160 owner differs')
    container = declaration('80808B19')
    element = declaration('80808C08')
    if container['declared_value_size'] != 16 or element['declared_value_size'] != 8:
        raise ValueError('Current event array container/element declaration differs')
    ef = element['declared_properties']['fields']
    if len(ef) != 1 or ef[0]['byte_offset'] != 0 or ef[0]['type_handle'] != '80808C09':
        raise ValueError('Current event element pointer declaration differs')
    declaration('80808C09')
    declaration('80808C1D')
    db = sqlite3.connect(f'file:{source / "package_index.sqlite3"}?mode=ro', uri=True)
    rows, refused = [], []
    kinds, raw_categories, possible_out_of_frame, nonmonotonic = Counter(), Counter(), [], []
    empty = objects = 0
    for source_row in source_index['entries']:
        tag = source_row['hash']
        try:
            data = (source / 'raw' / (tag + '.bin')).read_bytes()
            meta = db.execute('SELECT class,size,package,entry_index,patch FROM entries WHERE hash=?', (int(tag, 16),)).fetchall()
            if len(meta) != 1 or meta[0][0] != 0x80808BE0 or meta[0][1] != len(data) or sha(data) != source_row['source_sha256']:
                raise ValueError('Current clip package/type/size/source SHA differs')
            frames = struct.unpack_from('<H', data, 0x140)[0]
            count, reserved, relative = struct.unpack_from('<IIq', data, 0x160)
            if reserved or count > 10000:
                raise ValueError('Current event array header has unadmitted reserved/count')
            events = []
            array_header = None
            if count:
                header = 0x168 + relative
                if not 0 <= header < header + 16 + count * 8 <= len(data):
                    raise ValueError('Current typed event pointer array exceeds source')
                if struct.unpack_from('<IIII', data, header) != (count, 0, 0x80808C08, 0):
                    raise ValueError('Current event pointer array count/element identity differs')
                array_header = dict(offset=header, raw_hex=data[header:header + 16].hex())
                for i in range(count):
                    ptr = header + 16 + i * 8
                    delta = struct.unpack_from('<q', data, ptr)[0]
                    target = ptr + delta
                    if delta == 0 or target < 4 or target + 4 > len(data):
                        raise ValueError('Current event polymorphic pointer exceeds source')
                    kind = struct.unpack_from('<I', data, target - 4)[0]
                    schema = declaration(kind)
                    ancestry, base = [schema['schema']], schema['header_type']
                    while base != 'FFFFFFFF' and len(ancestry) < 16:
                        if base in ancestry:
                            raise ValueError('Current event declaration inheritance cycle')
                        ancestry.append(base)
                        base = declaration(base)['header_type']
                    size = schema['declared_value_size']
                    if '80808C1D' not in ancestry or not 4 <= size <= 4096 or target + size > len(data):
                        raise ValueError('Current event object lacks admitted current base/extent')
                    a, b = struct.unpack_from('<HH', data, target)
                    row = dict(index=i, pointer_offset=ptr, pointer_relative=delta, object_offset=target,
                        object_schema=schema['schema'], declared_value_bytes=size, ancestry=ancestry,
                        raw_class_and_value_hex=data[target - 4:target + size].hex(),
                        candidate_frame_index_u16=a, candidate_category_u16=b,
                        original_time_consumer_verified=False, category_semantics_verified=False,
                        event_time_seconds=None, skill_binding_verified=False)
                    # Keep raw fields only; their audio/VFX/gameplay roles need a consumer.
                    if schema['schema'] == '80808C11':
                        row['raw_payload_u32_at_04'] = f'{struct.unpack_from("<I", data, target + 4)[0]:08X}'
                        row['raw_payload_u32_at_08'] = f'{struct.unpack_from("<I", data, target + 8)[0]:08X}'
                    if schema['schema'] == '80808C13':
                        row['raw_reference16_at_20_hex'] = data[target + 32:target + 48].hex()
                    events.append(row)
                    kinds[schema['schema']] += 1
                    raw_categories[f'{schema["schema"]}/{b}'] += 1
                    if a >= frames:
                        possible_out_of_frame.append(dict(hash=tag, event_index=i, raw_index=a, clip_frames=frames))
                if any(a['candidate_frame_index_u16'] > b['candidate_frame_index_u16'] for a, b in zip(events, events[1:])):
                    nonmonotonic.append(tag)
            else:
                empty += 1
            objects += len(events)
            rows.append(dict(hash=tag, source_sha256=sha(data), bytes=len(data), source_class='80808BE0',
                package=meta[0][2], entry_index=meta[0][3], patch=meta[0][4], clip_frame_count=frames,
                declared_container='80808B19', container_offset=0x160, raw_header_hex=data[0x160:0x170].hex(),
                serialized_element_class='80808C08', serialized_element_stride=8, array_header=array_header,
                events=events, event_count=count, fps=None, duration_seconds=None,
                animation_or_skill_name=None, actual_event_schedule_verified=False))
        except (OSError, ValueError, struct.error) as error:
            refused.append(dict(hash=tag, error_type=type(error).__name__, reason=str(error)))
    db.close()
    report = dict(analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),
        current_image=dict(path=str(native.path), sha256=native.sha256, partial_bootstrap_snapshot=True),
        source_lock=dict(path=str(lock_path), sha256=sha(lock_path.read_bytes()), exe_version=lock['exe_version'], exe_sha256=lock['exe_sha256']),
        source_index=dict(path=str(source_index_path), sha256=sha(source_index_path.read_bytes())),
        dependencies={str(_project_path(PROJECT / p)): sha((_project_path(PROJECT / p)).read_bytes()) for p in (
            'tools/weapon_pipeline/current_native_schema_index.py', 'tools/weapon_pipeline/divinity_current_native_index.py',
            'tools/destiny_skill_assets/latest/probe_current_native_schemas.py')},
        weapon_parser_lead=dict(path=str(_project_path(PROJECT / 'tools/weapon_pipeline/bind_mountaintop_audio.py')),
            sha256=sha((_project_path(PROJECT / 'tools/weapon_pipeline/bind_mountaintop_audio.py')).read_bytes()),
            default_fps_or_record_kind_filter_or_audio_semantics_imported=False),
        summary=dict(requested=len(source_index['entries']), parsed=len(rows), refused=len(refused),
            empty_event_arrays=empty, event_objects=objects, object_kind_counts=dict(sorted(kinds.items())),
            raw_category_counts=dict(sorted(raw_categories.items())), candidate_index_outside_frame_count=possible_out_of_frame,
            nonmonotonic_candidate_index_sources=nonmonotonic), schemas=schemas, clips=rows, refused=refused,
        confirmed=dict(current_typed_event_pointer_and_object_extent_verified=not refused,
            original_event_scheduler_or_time_consumer_verified=False, original_fps_verified=False,
            event_audio_vfx_or_gameplay_meaning_verified=False, skill_binding_verified=False,
            fp_or_tp_animation_converted=False, game_verification=False),
        boundaries=dict(old_backend_executed=False, host_dll_or_game_executed=False, cache_modified=False,
            runtime_event_or_skill_files_written=False, finite_inventory_is_not_skill_acceptance=True))
    path = out / 'current_clip_event_structure_probe.json'
    path.write_text(json.dumps(report, indent=2) + '\n', 'utf-8')
    print(json.dumps(report['summary']))
    if refused:
        raise SystemExit(1)


if __name__ == '__main__':
    main()
