"""Compare one current serialized CONTROL candidate with bounded original bytes.

This deliberately exports research control arrays, not a skill, bone pose or
Blockbench animation. The admitted candidate and dependencies are SHA pinned.
Type1 parity retains the original partial image's zero starts descriptor.
No original game, host DLL, old decoder, runtime cache or export guard is run.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
import sys

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[2]
LATEST = _project_path(PROJECT / 'tools/destiny_skill_assets/latest')
sys.path[:0] = [str(LATEST), str(_project_path(PROJECT / 'tools/weapon_pipeline')),
               str(_project_path(PROJECT / 'build/weapon-tools/python'))]

import numpy as np
import current_control_codec as decoder
import probe_current_control_codec as harness

frozen = harness.frozen
TAG = '80A8AD97'
SOURCE_SHA = '13fdfe9039a4c0c8b80ebb3b00acecd4da7c37ec3514b1167d404722605b7a5c'
HARNESS_SHA = 'c86d13b2937d9c583930eabab0ed1dfde02c3e847c584d358f394de91ebf46f1'
DECODER_SHA = 'e919b5808a7b6e2f083e082e27160004bf658c2bb677eab3de2fe914991ddd43'
LOOKUP = _project_path(PROJECT / 'build/current-rig-property-table-followup-20261010/lookup_bridge/controller_lookup_bridge_probe.json')
LOOKUP_SHA = 'faeccc249c054f632cdf685d526949d6275be9a37d23bb782399bd29e2c3c159'
LOOKUP_TOOL = LOOKUP.parent.parent / 'probe_controller_lookup_bridge.py'
LOOKUP_TOOL_SHA = '282fdb3d8bec5ba0eff033ff72291c07241a0f67e447a49475f6d002f1b63c16'


def need(ok, reason):
    if not ok:
        raise ValueError(reason)


def sha(data):
    return hashlib.sha256(data).hexdigest()


def file_record(path):
    """Stream full file, rejecting observed mutation during fingerprinting."""
    path = path.resolve()
    before = path.stat()
    digest = hashlib.sha256()
    with path.open('rb') as stream:
        while block := stream.read(4 * 1024 * 1024):
            digest.update(block)
    after = path.stat()
    need((before.st_size, before.st_mtime_ns) == (after.st_size, after.st_mtime_ns),
         f'Input changed while hashing: {path}')
    return dict(path=str(path), bytes=after.st_size, sha256=digest.hexdigest(),
                mtime_ns=after.st_mtime_ns, full_file_sha256=True)


def read_json(path):
    return json.loads(path.read_text(encoding='utf-8'))


def write_json(path, value):
    with path.open('x', encoding='utf-8', newline='\n') as stream:
        json.dump(value, stream, indent=2, allow_nan=False)
        stream.write('\n')


def package_provenance(source, lock, data):
    db_path = source / 'package_index.sqlite3'
    with sqlite3.connect(db_path.as_uri() + '?mode=ro', uri=True) as database:
        rows = database.execute('SELECT hash,class,type,subtype,size,package,entry_index,package_id,patch '
                                'FROM entries WHERE hash=?', (int(TAG, 16),)).fetchall()
        need(len(rows) == 1, 'Candidate is not a unique current package-index entry')
        row = rows[0]
        need(row[:5] == (int(TAG, 16), 0x80808BE0, 8, 0, len(data)),
             'Candidate current class/type/subtype/size differs')
        hash64_rows = database.execute('SELECT DISTINCT hash32,class FROM hash64 WHERE hash64=?',
                                      ('2FE67069EC640000',)).fetchall()
        need(hash64_rows == [(int(TAG, 16), 0x80808BE0)],
             'Current Hash64 index no longer uniquely resolves the conditional candidate')
    package = _project_path(Path(row[5])).resolve()
    need(package.parent == (_project_path(Path(lock['game_path'])) / 'packages').resolve(),
         'Indexed package is outside the current locked game packages directory')
    family = [p for p in lock['package_files']
              if p['package_id'] == row[7] and _project_path(Path(p['path'])).name.rsplit('_', 1)[0] == package.name.rsplit('_', 1)[0]]
    need(len(family) == 3 and sorted(p['patch'] for p in family) == [0, 1, 2],
         'Current candidate package patch family differs')
    packages = []
    selected = None
    for declared in sorted(family, key=lambda p: p['patch']):
        path = _project_path(Path(declared['path'])).resolve()
        rec = file_record(path)
        with path.open('rb') as stream:
            header = stream.read(0x130)
            need(len(header) == 0x130, 'Package header is short')
            package_id = struct.unpack_from('<H', header, 0x10)[0]
            patch = struct.unpack_from('<H', header, 0x30)[0]
            count = struct.unpack_from('<I', header, 0x60)[0]
            table = struct.unpack_from('<I', header, 0x44)[0]
            need((package_id, patch, count, table, rec['bytes'], sha(header)) ==
                 (declared['package_id'], declared['patch'], declared['entries'], declared['table_offset'],
                  declared['bytes'], declared['header_sha256']), 'Actual package header/length differs from source lock')
            need(0 < count <= 8192 and 0x130 <= table <= table + count * 16 <= rec['bytes'],
                 'Actual package entry table exceeds bounds')
            rec.update(package_id=package_id, patch=patch, entry_count=count, entry_table_offset=table,
                       original_header_sha256=sha(header), original_header_hex=header.hex())
            if path == package:
                need(row[6] < count, 'Candidate entry is outside current package table')
                entry_at = table + row[6] * 16
                stream.seek(entry_at)
                entry = stream.read(16)
                cls, kind, placement = struct.unpack('<IIQ', entry)
                actual = (0x80800000 + (package_id << 13) + row[6], cls,
                          (kind >> 9) & 127, (kind >> 6) & 7, placement >> 28,
                          str(path), row[6], package_id, patch)
                need(actual == (*row[:5], str(package), *row[6:]),
                     'Actual original package entry differs from the unique SQLite index row')
                selected = dict(**rec, entry_index=row[6], entry_offset=entry_at, entry_raw16_hex=entry.hex(),
                                class_id=f'{cls:08X}', type=(kind >> 9) & 127, subtype=(kind >> 6) & 7,
                                declared_source_size=placement >> 28, placement_raw_u64=f'{placement:016X}')
        packages.append(rec)
    need(selected is not None, 'Locked patch family does not contain the indexed metadata package')
    return dict(index=file_record(db_path), matching_entry_count=1, metadata_package=selected,
                package_patch_family=packages, unique_hash64_target_rows=[dict(hash=TAG, class_id='80808BE0')],
                raw_bytes_reextracted_this_probe=False,
                physical_payload_block_patch_resolution_verified=False,
                scope='The unique original entry and all locked family package files are fingerprinted. '
                      'The already extracted raw file is SHA pinned; this probe does not re-extract/decrypt its physical blocks.')


def conditional_lookup(source):
    need(file_record(LOOKUP)['sha256'] == LOOKUP_SHA, 'Conditional lookup evidence changed')
    need(file_record(LOOKUP_TOOL)['sha256'] == LOOKUP_TOOL_SHA, 'Conditional lookup probe changed')
    evidence = read_json(LOOKUP)
    need(evidence['analysis_tool_sha256'] == LOOKUP_TOOL_SHA, 'Lookup report/tool association differs')
    inputs = []
    for path, expected in evidence['evidence_inputs'].items():
        rec = file_record(_project_path(PROJECT / path))
        need(rec['sha256'] == expected, f'Conditional lookup input changed: {path}')
        inputs.append(rec)
    row = evidence['third_source_single_choice']
    need((row['key'], row['source_lookup_row'], row['definition_index'], row['raw_kind'],
          row['choices_array']['count'], row['current_complete_native_result'],
          row['source_pool_descriptor_index'], row['source_pool_handle_index'], row['hash64']) ==
         ('99D8D173', 570, 130, 1, 1, 934, 934, 839, '2FE67069EC640000'),
         'Conditional serialized lookup indices changed')
    need(row['target_control_resource']['targets'] == [dict(hash=TAG, class_id='80808BE0')],
         'Conditional serialized lookup target differs')
    child = (_project_path(PROJECT / row['source_path'])).read_bytes()
    key_at = row['typed_payload_offset'] + row['key_field_offset']
    need(child[key_at:key_at + 4].hex() == row['key_raw4_hex'] and
         struct.unpack_from('<I', child, key_at)[0] == int(row['key'], 16),
         'Original child lookup key bytes differ')
    lookup = (source / 'raw/80C2FF9C.bin').read_bytes()
    pool = (source / 'raw/80C2FF98.bin').read_bytes()
    for offset, count, raw in ((row['row_offset'], 8, row['row_raw8_hex']),
                               (row['definition_offset'], 16, row['definition_raw16_hex']),
                               (row['choices_array']['start'], 8, row['choices_raw8_hex'])):
        need(lookup[offset:offset + count].hex() == raw, 'Original conditional lookup bytes differ')
    for offset, count, raw in ((row['source_pool_descriptor_offset'], 48, row['source_pool_descriptor_raw48_hex']),
                               (row['source_pool_handle_offset'], 16, row['source_pool_handle_raw16_hex'])):
        need(pool[offset:offset + count].hex() == raw, 'Original conditional pool bytes differ')
    need(struct.unpack_from('<Q', pool, row['source_pool_handle_offset'] + 8)[0] == int(row['hash64'], 16),
         'Conditional original handle Hash64 differs')
    need(row['frozen_original_current_pool_getter_result']['returned_handle'] == 'FFFFFFFF' and
         not row['actual_source_key_published_to_live_lookup_input_verified'] and
         not row['actual_live_clip_selected_verified'], 'Lookup limitations were promoted')
    return dict(report=file_record(LOOKUP), tool=file_record(LOOKUP_TOOL), inputs=inputs,
                third_source_single_choice=row, reference_chain_conditional=True,
                original_pool_getter_returned_handle='FFFFFFFF',
                original_lookup_reexecuted_this_probe=False,
                actual_source_key_published_to_live_lookup_input_verified=False,
                actual_live_clip_selected_verified=False, actor_or_resource_cache_constructed=False,
                skill_binding_verified=False, rig_binding_verified=False,
                scope='SHA-frozen bounded native single-choice lookup evidence and current serialized source bytes; '
                      'not an actual actor selection, active clip, named skill or view.')


def function_evidence(native, out):
    directory = out / 'asm'
    directory.mkdir()
    records = []
    for function in harness.FUNCTIONS:
        parts, lines = [], []
        for start, end, unwind in harness.parts_for(native, function):
            parts.append(dict(start_rva=f'{start:08X}', end_rva=f'{end:08X}',
                              unwind_rva=f'{unwind:08X}' if unwind is not None else None,
                              sha256=sha(native.image[start:end])))
            lines.extend(f'{i.address - frozen.BASE:08X}: {i.bytes.hex():24} {i.mnemonic} {i.op_str}'
                         for i in native.md.disasm(native.image[start:end], frozen.BASE + start))
        path = directory / f'{function:08X}.asm'
        with path.open('x', encoding='utf-8', newline='\n') as stream:
            stream.write('\n'.join(lines) + '\n')
        records.append(dict(rva=f'{function:08X}', parts=parts, disassembly=file_record(path)))
    return records


def existing_event_evidence(data):
    path = _project_path(PROJECT / 'build/current-marker-selection-bridge-20261010/80A8AD97_candidate_event_join.json')
    event = read_json(path)
    need(event['source_hash'] == TAG and event['source_sha256'] == sha(data),
         'Existing raw event evidence is not associated with this exact candidate')
    inventory = file_record(_project_path(Path(event['event_inventory']['path'])))
    need(inventory['sha256'] == event['event_inventory']['sha256'], 'Current event inventory changed')
    need([(r['frame'], r['marker']) for r in event['marker_rows']] ==
         [(0, 13), (0, 22), (33, 24), (34, 23), (35, 47), (39, 14)],
         'Existing six raw event values differ')
    for row in event['marker_rows']:
        need(row['type_prefix_offset'] + 4 == row['value_offset'] and
             data[row['type_prefix_offset']:row['value_offset'] + 6].hex() == row['raw_class_and_value_hex'],
             'Current raw event object bytes differ from existing corrected value-offset evidence')
    need(not any(event[k] for k in ('marker1_present', 'source_selection_verified', 'skill_binding_verified',
                                   'event_semantics_verified', 'event_release_time_verified', 'fps_verified')),
         'Existing raw event limitations were promoted')
    return dict(report=file_record(path), inventory=inventory, source_hash=TAG, source_sha256=sha(data),
                marker_rows=event['marker_rows'], marker1_present=False,
                decoded_again_by_this_probe=False, event_semantics_verified=False,
                event_release_time_verified=False, fps_verified=False,
                scope='Reuse the existing corrected raw-object inventory; these are frame/marker integers, not skill event times.')


def vm_record(vm, native):
    return dict(unicorn_version=frozen.unicorn.__version__, capstone_version=frozen.capstone.__version__,
                instruction_count=vm.instruction_count, memory_reads=vm.reads, memory_writes=vm.writes,
                original_calls=dict(vm.calls), executed_instruction_counts=dict(vm.executed),
                original_current_mask_initializer_execution=vm.initializer_records,
                descriptor_snapshot_read=dict(pointer_rva=f'{harness.DESCRIPTOR_POINTER_RVA:08X}',
                    pointer_raw_hex=native.image[harness.DESCRIPTOR_POINTER_RVA:harness.DESCRIPTOR_POINTER_RVA + 8].hex(),
                    target_rva=f'{harness.DESCRIPTOR_RVA:08X}',
                    original_target_raw_hex=native.image[harness.DESCRIPTOR_RVA:harness.DESCRIPTOR_RVA + 4].hex(),
                    reads=dict(vm.snapshot_reads), initialized_in_game_type_identity_verified=False,
                    modified_or_fabricated=False),
                logical_bounds=dict(source=[f'{vm.SOURCE:X}', f'{vm.SOURCE + vm.source_length:X}'],
                    source_bytes=vm.source_length, source_read_only=True,
                    frame_context=[f'{vm.BUFFER:X}', f'{vm.BUFFER + 48:X}'],
                    explicit_selection_view=[f'{vm.BUFFER + 0x80:X}', f'{vm.BUFFER + 0xC8:X}'],
                    initialized_output=[f'{vm.OUTPUT:X}', f'{vm.OUTPUT + vm.output_size:X}'],
                    output_bytes=vm.output_size, stack=[f'{vm.STACK:X}', f'{vm.STACK + 0x20000:X}'],
                    return_sentinel=f'{vm.STOP:X}', instruction_limit_per_call=2000000,
                    instruction_fetch_ranges=[[f'{a - frozen.BASE:08X}', f'{b - frozen.BASE:08X}'] for a, b in vm.code_ranges],
                    admitted_original_read_ranges=[[f'{a - frozen.BASE:08X}', f'{b - frozen.BASE:08X}'] for a, b in vm.constants],
                    rejected_out_of_bounds_reads_writes_or_unknown_fetches=True),
                harness_abi='RCX actual serialized codec; RDX original native frame context; '
                            'R8 explicit finite selection view from original map arrays; '
                            'R9 initialized channel_span*32 control output; no actor context.',
                host_dll_executed=False, game_started=False, old_backend_executed=False,
                enclosing_runtime_clip_dispatcher_executed=False, fabricated_runtime_cache=False)


def run(source, tag, out):
    need(tag == TAG, 'Only the explicitly admitted 80A8AD97 candidate is supported')
    lock_path = source / 'source_lock_extended.json'
    lock = read_json(lock_path)
    primitive_path = source / 'current_clip_codec_probe.json'
    control_path = source / 'current_codec_followup/current_control_codec_probe.json'
    serialized_path = source / 'current_codec_followup/serialized_source_index.json'
    prior = read_json(primitive_path)
    control = read_json(control_path)
    need(lock['exe_sha256'] == frozen.EXE_SHA == control['current_executable_sha256'],
         'Current executable evidence association changed')
    dependencies = {n: sha((LATEST / n).read_bytes()) for n in harness.INPUT_TOOLS}
    need(dependencies == harness.INPUT_TOOLS, 'Frozen primitive dependencies changed')
    need(sha(_project_path(Path(harness.__file__)).read_bytes()) == HARNESS_SHA == control['analysis_tool_sha256'],
         'Frozen control harness changed')
    need(sha(_project_path(Path(decoder.__file__)).read_bytes()) == DECODER_SHA == control['decoder_tool_sha256'],
         'Frozen independent control evaluator changed')
    need(prior['analysis_tool_sha256'] == dependencies['probe_current_clip_codec.py'],
         'Prior primitive report/tool association differs')
    tools = [_project_path(Path(__file__)), _project_path(Path(harness.__file__)), _project_path(Path(harness.__file__)).with_name('preserve_npz.py'),
             _project_path(Path(decoder.__file__)), _project_path(Path(frozen.__file__)),
             _project_path(Path(decoder.rotation.__file__)), LATEST / 'trace_player.py', LATEST / 'trace_action_graph.py',
             LATEST / 'probe_current_native_schemas.py',
             _project_path(PROJECT / 'tools/weapon_pipeline/divinity_current_native_index.py'),
             _project_path(PROJECT / 'tools/weapon_pipeline/current_native_schema_index.py')]
    tool_records = [file_record(p) for p in tools]
    # Fingerprint all previously produced controls and formal reports touched
    # only as read-only evidence; never read them through the old decoder.
    protected = [lock_path, primitive_path, control_path, serialized_path,
                 source / 'package_index.sqlite3', source / 'raw' / f'{tag}.bin',
                 source / 'decoded_controls' / f'{tag}.npz',
                 source / 'decoded_controls/catalog.json']
    protected.extend(tools[1:])
    protected_before = {str(p.resolve()): file_record(p) for p in protected}
    executable = file_record(_project_path(Path(lock['game_path'])) / 'destiny2.exe')
    need(executable['sha256'] == frozen.EXE_SHA, 'Actual installed executable differs from locked current executable')
    executable['version_from_verified_hash_lock'] = lock['exe_version']
    executable['version_resource_independently_parsed_this_probe'] = False
    manifest = file_record(_project_path(Path(lock['steam_manifest']['path'])))
    need(manifest['sha256'] == lock['steam_manifest']['sha256'], 'Actual Steam manifest differs from current source lock')
    data = (source / 'raw' / f'{tag}.bin').read_bytes()
    need(sha(data) == SOURCE_SHA, 'Admitted candidate raw source SHA differs')
    package = package_provenance(source, lock, data)
    lookup = conditional_lookup(source)
    events = existing_event_evidence(data)
    native = frozen.CurrentNativeIndex(frozen.IMAGE)
    need(native.sha256 == prior['current_image']['sha256'] == control['current_image']['sha256'],
         'Actual current partial image differs from both frozen codec reports')
    functions = function_evidence(native, out)
    clip = decoder.parse_clip(data)
    need((clip['frames'], clip['model_nodes'], clip['channel_span'], clip['mode_raw']) == (40, 72, 72, 1),
         'Admitted candidate dimensions/mode changed')
    indexed = [r for r in read_json(serialized_path)['entries'] if r['hash'] == tag]
    need(len(indexed) == 1 and indexed[0]['source_sha256'] == SOURCE_SHA and
         indexed[0]['source_bytes'] == len(data), 'Serialized current source index association differs')
    need([(c['pointer_offset'], c['codec_class'], c['version'], c['counts']) for c in clip['codecs']] ==
         [(16, '80808B40', 3, [72, 21, 59]), (24, '80808B43', 1, [0, 51, 13])],
         'Candidate codec classes/map counts changed')
    baseline = harness.CurrentControlVM(native, initialize_masks=False)
    baseline.load_source(data, clip['channel_span'])
    zero_output = baseline.sample(clip, 0.)
    zero_expected, _ = decoder.evaluate_clip(clip, 0.)
    zero_difference = np.abs(zero_output - zero_expected)
    zero_tolerance = np.maximum(np.float32(1e-5), np.abs(zero_output) * np.float32(1e-6))
    baseline_record = dict(time_in_frames=0., original_initializers_executed=False,
        actual_partial_snapshot_scale_mask_hex=native.image[0x302F8B0:0x302F8C0].hex(),
        actual_partial_snapshot_translation_mask_hex=native.image[0x302F8F0:0x302F900].hex(),
        original_byte_output_sha256=sha(zero_output.tobytes()),
        independent_math_output_sha256=sha(zero_expected.tobytes()),
        max_absolute_error=float(zero_difference.max()),
        values_outside_tolerance=int(np.sum(zero_difference > zero_tolerance)),
        rejected_as_initialized_codec_equivalence=bool(np.any(zero_difference > zero_tolerance)),
        emulation=vm_record(baseline, native))
    vm = harness.CurrentControlVM(native)
    vm.load_source(data, clip['channel_span'])
    need(len(vm.initializer_records) == 2 and all(r['exact_copy_verified'] and not r['manually_filled']
         for r in vm.initializer_records), 'Original current mask initialization execution not verified')
    times = np.arange(clip['frames'] * 2 - 1, dtype=np.float32) * np.float32(.5)
    expected_values, native_values, rows = [], [], []
    max_errors = dict(rotation=0., translation=0., scale=0.)
    masks = None
    for time in times:
        before_reads = Counter(vm.snapshot_reads)
        expected, current_masks = decoder.evaluate_clip(clip, float(time))
        actual = vm.sample(clip, float(time))
        difference = np.abs(actual - expected)
        tolerance = np.maximum(np.float32(1e-5), np.abs(actual) * np.float32(1e-6))
        need(np.isfinite(actual).all() and np.all(difference <= tolerance),
             f'Original current wrapper/reference parity rejected at frame {time}: max error {difference.max()}')
        if masks is None:
            masks = current_masks
        else:
            need(np.array_equal(masks, current_masks), 'Serialized component presence masks changed across frame evaluation')
        errors = dict(rotation=float(difference[:, :4].max()), translation=float(difference[:, 4:7].max()),
                      scale=float(difference[:, 7].max()))
        for key, value in errors.items():
            max_errors[key] = max(max_errors[key], value)
        descriptor_reads = dict(vm.snapshot_reads - before_reads)
        need(bool(descriptor_reads), 'Type1 sample did not actually read the admitted original starts descriptor')
        rows.append(dict(time_in_frames=float(time), integer_frame=float(time).is_integer(),
                         compared_float_count=int(actual.size), max_absolute_error=errors,
                         original_current_output_sha256=sha(actual.tobytes()),
                         independent_math_output_sha256=sha(expected.tobytes()),
                         actual_original_descriptor_reads=descriptor_reads,
                         type1_parity_conditional_on_partial_snapshot=True))
        expected_values.append(expected)
        native_values.append(actual)
    reference = np.stack(expected_values)
    outputs = np.stack(native_values)
    need(bytes(vm.vm.mem_read(vm.SOURCE, len(data))) == data, 'Original read-only candidate source buffer changed')
    npz = out / f'{tag}-candidate-controls.npz'
    with npz.open('xb') as stream:
        np.savez_compressed(stream, time_in_frames=times, integer_frame_indices=np.arange(0, len(times), 2, dtype=np.int32),
            control_rotation_xyzw=reference[:, :, :4], control_translation_xyz=reference[:, :, 4:7],
            control_scale=reference[:, :, 7:8], original_current_wrapper_controls=outputs,
            scale_present=masks[0], rotation_present=masks[1], translation_present=masks[2])
    codec_records = []
    track_counts = Counter()
    for codec in clip['codecs']:
        for track in codec['tracks']:
            track_counts[f"type{codec['version']}_{track['component']}_{track['kind']}"] += 1
        codec_records.append({**{k: v for k, v in codec.items() if k not in ('tracks', 'maps')},
                              'maps': [m.tolist() for m in codec['maps']],
                              'tracks': [harness.track_record(t, data) for t in codec['tracks']]})
    protected_after = {str(p.resolve()): file_record(p) for p in protected}
    need(protected_before == protected_after, 'Read-only source/tool/formal control evidence changed during this probe')
    for previous in package['package_patch_family']:
        current = file_record(_project_path(Path(previous['path'])))
        need(all(current[key] == previous[key] for key in current),
             'Package patch family changed after numerical evaluation')
    return dict(schema_version=1, status='candidate_controls_current_byte_parity_verified_conditionally',
        generated_utc=datetime.now(timezone.utc).isoformat(), source_hash=tag,
        source=file_record(source / 'raw' / f'{tag}.bin'), source_class='80808BE0', package_provenance=package,
        executable=executable, steam_manifest=manifest, tools=tool_records,
        evidence_inputs=[file_record(p) for p in (lock_path, primitive_path, control_path, serialized_path)],
        current_image=dict(path=str(frozen.IMAGE.resolve()), bytes=len(native.image), sha256=native.sha256,
                           base=f'{frozen.BASE:X}', partial_bootstrap_snapshot=True),
        conditional_reference_chain=lookup, existing_raw_event_evidence=events, functions=functions,
        clip=dict(frames=clip['frames'], model_nodes=clip['model_nodes'], channel_span=clip['channel_span'],
                  mode_raw=clip['mode_raw'], mode_semantics_verified=False,
                  base_or_additive_combination_verified=False, codecs=codec_records),
        original_zero_mask_baseline=baseline_record, emulation=vm_record(vm, native),
        comparisons=rows, tolerance=dict(absolute=1e-5, relative_to_original_current_magnitude=1e-6),
        export=dict(**file_record(npz), container='NPZ', values='serialized control channels, not bone poses',
                    sample_frames=times.tolist(), quaternion_renormalization_applied=False,
                    runtime_asset=False, blockbench_project=False),
        summary=dict(integer_samples=clip['frames'], half_frame_samples=clip['frames'] - 1,
            total_samples=len(times), compared_float_count=int(outputs.size), track_counts=dict(track_counts),
            max_absolute_error=max_errors, component_present_counts=dict(scale=int(masks[0].sum()),
                rotation=int(masks[1].sum()), translation=int(masks[2].sum()))),
        source_and_formal_outputs_unchanged=dict(verified=True, before=protected_before, after=protected_after),
        confirmed=dict(all_integer_and_half_frame_wrapper_samples_verified=True,
            original_mask_initializer_execution_verified=True, original_zero_descriptor_read_verified=True,
            type1_parity_conditional_on_partial_snapshot=True,
            type1_runtime_starts_type_identity_verified=False,
            complete_current_game_decoder_equivalence_verified=False,
            active_actor_clip_selection_verified=False, current_control_to_rig_bridge_verified=False,
            bone_pose_solver_verified=False, skill_binding_verified=False,
            first_person_verified=False, third_person_verified=False, multiplayer_verified=False,
            original_skill_event_timing_verified=False, ready_to_port=False),
        fps=None, duration_seconds=None, character_class=None, element=None, skill=None, view=None,
        phase=None, variant=None, skeleton=None, event_times=None,
        limitations=['Type1 checks retain the exact uninitialized zero starts descriptor of the admitted partial image; game runtime array-type initialization is not verified.',
            'Only the two exact original mask constant-copy initializer leaves write the original 16-byte mask destinations; no masks, descriptor, actor or runtime cache are fabricated.',
            'The conditional serialized lookup does not prove the source key reached a live actor lookup or that the original FFFFFFFF pool handle became a usable active clip.',
            'Mode1 remains an uninterpreted raw value. Base/additive composition, control-rig ownership and bone solving remain unverified.',
            'Frame indices are not FPS or seconds. No named skill, FP/TP view, phase, variant or release event is assigned.',
            'The exported NPZ is a research artifact; no runtime cache/assets, old NPZ or user Blockbench project is overwritten.'])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path, required=True, help='Existing current evidence root, read only')
    parser.add_argument('--hash', dest='tag', required=True, help='Explicit candidate hash; currently only 80A8AD97 is admitted')
    parser.add_argument('--out', type=Path, required=True, help='NEW independent directory under project/build')
    args = parser.parse_args()
    source, out = args.source.resolve(), args.out.resolve()
    need(source.is_dir(), 'Current source evidence root is absent')
    need(out.is_relative_to((_project_path(PROJECT / 'build')).resolve()) and out != (_project_path(PROJECT / 'build')).resolve(),
         'Candidate research output must be a new directory under project/build')
    need(not out.is_relative_to(source), 'Candidate output must not modify the existing source evidence tree')
    out.mkdir(parents=True, exist_ok=False)
    try:
        report = run(source, args.tag.upper().removeprefix('0X'), out)
    except Exception as error:
        write_json(out / 'candidate_control_rejection.json', dict(status='rejected',
            generated_utc=datetime.now(timezone.utc).isoformat(), source=str(source), requested_hash=args.tag,
            tool=file_record(_project_path(Path(__file__))), error=type(error).__name__ + ': ' + str(error),
            ready_to_port=False, runtime_assets_modified=False))
        raise
    report_path = out / 'candidate_control_probe.json'
    write_json(report_path, report)
    print(json.dumps(report['summary'], indent=2), flush=True)
    print('report', str(report_path), 'sha256', file_record(report_path)['sha256'], flush=True)


if __name__ == '__main__':
    main()
