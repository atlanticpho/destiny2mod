"""Read-only current type1 starts-descriptor construction/identity follow-up.

The native constructor is disassembled, never executed here. Immutable rows
join its descriptor to the current compiler's four-byte integer source type.
The later source-ID assignment and initialized runtime type remain unverified.
"""
import argparse
import json
from pathlib import Path
import struct

import probe_current_clip_codec as frozen

EXPECTED_CONTROL_TOOL = 'c86d13b2937d9c583930eabab0ed1dfde02c3e847c584d358f394de91ebf46f1'
EXPECTED_DECODER_TOOL = 'e919b5808a7b6e2f083e082e27160004bf658c2bb677eab3de2fe914991ddd43'
EXPECTED_LOCK = 'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff'


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args(); out = args.out.resolve(); dest = out / 'current_codec_type_followup'
    dest.mkdir(exist_ok=True)
    native = frozen.CurrentNativeIndex(frozen.IMAGE); schemas = frozen.CurrentSchemaIndex(native)
    inputs = [out / 'source_lock_extended.json', out / 'current_codec_followup/current_control_codec_probe.json',
        out / 'current_codec_followup/serialized_source_index.json', Path(__file__).parent / 'current_control_codec.py',
        Path(__file__).parent / 'probe_current_control_codec.py', Path(frozen.__file__),
        frozen.PROJECT / 'tools/weapon_pipeline/divinity_current_native_index.py',
        frozen.PROJECT / 'tools/weapon_pipeline/current_native_schema_index.py']
    fingerprints = {str(p.relative_to(frozen.PROJECT)): frozen.sha(p.read_bytes()) for p in inputs}
    if frozen.sha(inputs[0].read_bytes()) != EXPECTED_LOCK or frozen.sha(inputs[3].read_bytes()) != EXPECTED_DECODER_TOOL or frozen.sha(inputs[4].read_bytes()) != EXPECTED_CONTROL_TOOL:
        raise ValueError('Frozen current source/control-tool fingerprint changed')
    control = frozen.read(inputs[1]); index = frozen.read(inputs[2])
    if control['analysis_tool_sha256'] != EXPECTED_CONTROL_TOOL or index['analysis_tool_sha256'] != EXPECTED_CONTROL_TOOL or control['current_image']['sha256'] != native.sha256:
        raise ValueError('Current report/source/image association differs')
    records = {}
    for tag in ('80800006', '80800007', '80809FB6', '80809FB7'):
        row = schemas.schema(tag); row['declared_properties'] = frozen.declared_fields(schemas, row); records[tag] = row
    pointer_rva, descriptor_rva = 0x2A37868, 0x3E41C10
    if struct.unpack_from('<Q', native.image, pointer_rva)[0] != frozen.BASE + descriptor_rva:
        raise ValueError('Current starts descriptor pointer changed')
    identity = records['80800007']['native_identities']
    if len(identity) != 1 or int(identity[0]['descriptor'], 16) != frozen.BASE + descriptor_rva or int(identity[0]['identity_row_rva'], 16) != 0x232B160:
        raise ValueError('Current four-byte integer descriptor identity is ambiguous or changed')
    if records['80800007']['declared_value_size'] != 4 or records['80800006']['declared_value_size'] != 2:
        raise ValueError('Current source scalar sizes changed')
    start, end, count = 0x232A6B0, 0x232BB40, 329
    for p in range(start, end, 16):
        pointer, name, reserved = struct.unpack_from('<QII', native.image, p)
        if not frozen.BASE + 0x276A000 <= pointer < frozen.BASE + 0x429E000 or not name or reserved:
            raise ValueError('Current identity table contains an unexpected row')
    if (end - start)//16 != count: raise ValueError('Current identity count differs')
    expected = {
        0x7953F4: 'call 0x140794190', 0x7953F9: 'lea rax, [rip + 0x1b952b0]',
        0x795400: 'mov qword ptr [rip + 0x36ae7e5], 0x149',
        0x795410: 'mov qword ptr [rip + 0x36ae7d1], rax', 0x795422: 'jmp 0x1414052e0',
        0x794190: 'lea rax, [rip + 0x36ad119]', 0x794197: 'lea rcx, [rip + 0x36afa32]',
        0x7941A0: 'mov dword ptr [rax], 0xffffffff', 0x7941A6: 'add rax, 0x20',
        0x7941AA: 'cmp rax, rcx', 0x7941AD: 'jl 0x1407941a0',
        0x7945C9: 'lea rax, [rip + 0x22a3f08]', 0x7945D0: 'mov qword ptr [rip + 0x36ad651], rax',
        0x60E09E: 'cmp r8d, dword ptr [rax]', 0x60E0A1: 'jne 0x14060e0c6',
        0x60E0B9: 'mov r9d, dword ptr [rax]', 0x60E0E1: 'movsx r9d, word ptr [rax]',
    }
    assertions = {}
    for rva, text in expected.items():
        ins = next(native.md.disasm(native.image[rva:rva + 15], frozen.BASE + rva))
        if (ins.mnemonic + ' ' + ins.op_str).strip() != text: raise ValueError(f'Current instruction changed {rva:X}')
        assertions[f'{rva:08X}'] = dict(raw_hex=ins.bytes.hex(), text=text)
    functions, artifacts = [], []
    bounds = [(0x794190, 0x7953AE, None), (0x14052E0, 0x140532E, None)]
    bounds.extend(frozen.parts_for(native, 0x7953F0))
    for a, b, unwind in bounds:
        seq = list(native.md.disasm(native.image[a:b], frozen.BASE + a))
        if not seq or seq[0].address != frozen.BASE + a or seq[-1].address + seq[-1].size != frozen.BASE + b:
            raise ValueError('Current function block is not completely decoded')
        if a == 0x794190 and (len(seq) != 666 or seq[-1].mnemonic != 'ret'):
            raise ValueError('Current descriptor-constructor leaf boundary differs')
        path = dest / f'{a:08X}.asm'
        path.write_text('\n'.join(f'{i.address - frozen.BASE:08X}: {i.bytes.hex():24} {i.mnemonic} {i.op_str}' for i in seq) + '\n', encoding='utf-8')
        functions.append(dict(start_rva=f'{a:08X}', end_rva=f'{b:08X}', unwind_rva=f'{unwind:08X}' if unwind is not None else None,
            original_bytes_sha256=frozen.sha(native.image[a:b]), instruction_count=len(seq), executed=False))
        artifacts.append(dict(path=str(path.relative_to(out)), sha256=frozen.sha(path.read_bytes())))
    loop_start = 0x794197 + struct.unpack_from('<i', native.image, 0x794193)[0]
    loop_end = 0x79419E + struct.unpack_from('<i', native.image, 0x79419A)[0]
    if loop_start != 0x3E412B0 or loop_end != 0x3E43BD0 or (loop_end - loop_start)//32 != count or (descriptor_rva - loop_start)%32:
        raise ValueError('Current constructor loop does not cover the admitted starts descriptor')
    metadata_rva = 0x7945D0 + struct.unpack_from('<i', native.image, 0x7945CC)[0]
    target = 0x7945D7 + struct.unpack_from('<i', native.image, 0x7945D3)[0]
    if metadata_rva != 0x2A384D8 or target != descriptor_rva + 24:
        raise ValueError('Current descriptor metadata assignment changed')
    sources = []
    for row in index['entries']:
        codecs = [c for c in row['codecs'] if c['version'] == 1]
        if not codecs: continue
        data = (out / 'raw' / (row['hash'] + '.bin')).read_bytes()
        if frozen.sha(data) != row['source_sha256']: raise ValueError('Frozen current source index association differs')
        for c in codecs:
            head = c['payload_offset'] + 112
            offsets = frozen.typed(data, head, 2, 0x80800006)
            if len(offsets) != sum(c['counts']) + 1: raise ValueError('Current starts count differs')
            sources.append(dict(hash=row['hash'], source_sha256=row['source_sha256'], codec_offset=c['payload_offset'],
                starts_header_offset=head, starts_count=len(offsets), actual_element_class='80800006', serialized_stride=2,
                starts_metadata_offset=offsets[0] - 16, starts_metadata_hex=data[offsets[0] - 16:offsets[0]].hex(),
                starts_bytes_sha256=frozen.sha(data[offsets[0]:offsets[0] + len(offsets)*2])))
    report = dict(analysis_tool_sha256=frozen.sha(Path(__file__).read_bytes()), current_image=dict(sha256=native.sha256, bytes=len(native.image), partial_bootstrap_snapshot=True),
        evidence_inputs=fingerprints, functions=functions, asserted_instructions=assertions, asm_artifacts=artifacts, source_declarations=records,
        descriptor_identity_join=dict(pointer_rva=f'{pointer_rva:08X}', pointer_raw_hex=native.image[pointer_rva:pointer_rva + 8].hex(),
            descriptor_rva=f'{descriptor_rva:08X}', snapshot_first_dword_hex=native.image[descriptor_rva:descriptor_rva + 4].hex(),
            identity_row_rva='0232B160', identity_row_raw_hex=native.image[0x232B160:0x232B170].hex(), source_schema='80800007', declared_size=4,
            immutable_table_start_rva=f'{start:08X}', immutable_table_end_rva=f'{end:08X}', immutable_table_count=count,
            immutable_table_sha256=frozen.sha(native.image[start:end])),
        original_constructor_static_dataflow=dict(start_rva='00794190', end_rva='007953AE', executed=False,
            first_dword_loop_start_rva=f'{loop_start:08X}', first_dword_loop_end_rva=f'{loop_end:08X}', stride=32, count=count,
            starts_descriptor_ordinal=(descriptor_rva - loop_start)//32, constructor_first_dword_value='FFFFFFFF',
            metadata_target_field_rva=f'{target:08X}', metadata_pointer_rva=f'{metadata_rva:08X}', metadata_raw_hex=native.image[metadata_rva:metadata_rva + 16].hex()),
        sources=sources, summary=dict(real_current_type1_payloads_checked=len(sources), all_starts_element_classes=['80800006'],
            actual_serialized_short_stride=2, equality_branch_descriptor_source_schema='80800007', equality_branch_width=4),
        confirmed=dict(starts_comparison_descriptor_current_source_identity_join_verified=True,
            original_constructor_sets_first_dword_invalid_and_metadata_pointer_static_dataflow_verified=True,
            actual_source_starts_short_array_identity_and_extent_verified=True, current_runtime_descriptor_source_id_writer_verified=False,
            type1_starts_runtime_type_identity_verified=False, complete_current_game_decoder_equivalence_verified=False,
            current_control_to_rig_bridge_verified=False, bone_pose_solver_verified=False, skill_binding_verified=False,
            first_person_verified=False, third_person_verified=False, multiplayer_verified=False),
        limitations=['The actual later writer that replaces constructor -1 with an initialized source type ID has not been traced or executed.',
            'All 4198 currently extracted sandbox type1 payloads use serialized source class80800006, two-byte starts; no real four-byte starts sample is admitted.',
            'The immutable descriptor identity proves the comparison owner, not a fully initialized game, enclosing clip dispatcher or rig/skill binding.'],
        vm_executed=False, old_backend_executed=False, game_started=False, host_dll_executed=False, fabricated_runtime_cache=False)
    path = dest / 'current_starts_type_probe.json'; path.write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(report['summary'], indent=2)); print('report_sha256', frozen.sha(path.read_bytes()))


if __name__ == '__main__': main()
