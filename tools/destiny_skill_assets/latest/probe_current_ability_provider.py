"""Current original player-record provider and script-name-section refusals.

Only recovered static code, original type metadata and shipped reflection
bytes are read. No cache population, bootstrap, callback or game execution.
The wrapper chain remains unbound to a selected ability-manager interface.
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
PROJECT = _project_path(Path(__file__)).resolve().parents[3]
for part in ('build/weapon-tools/python', 'tools/weapon_pipeline'):
    sys.path.insert(0, str(_project_path(PROJECT / part)))
import numpy as np
from capstone import x86 as cx
from divinity_current_native_index import BASE, CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex, COUNT, ROOT, SOURCE_TABLE
from probe_current_native_schemas import declared_fields
from probe_ability_manager import parse_named_members
from probe_current_ability_bind_followup import EXE_SHA, IMAGE_SHA, CURRENT, IMAGE, sha, file_sha, read

SOURCES = {
    '80C0D76B': '79e8d796c10438fc7bb816b0b157f01e3f2870a28115a0dcf401e709bc506052',
    '80C0D76C': 'f6f37717cbd4a4293997474ca90855a51b4ee38bdfa9f3e255d6757521abae80',
    '80C0D76D': '7a7c0d2e5fcaf942e0e5b1b2e19bca3dfd1121fe104b8ff126d2f742331bcb7e',
}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    evidence = args.out.resolve()
    out = evidence / 'current_ability_bind_followup'
    asm = out / 'provider_asm'
    asm.mkdir(parents=True, exist_ok=True)
    lock_path = evidence / 'source_lock_extended.json'
    prior_path = out / 'current_ability_bind_followup_probe.json'
    checkpoint_path = CURRENT / 'bootstrap/checkpoint.json'
    lock, checkpoint, prior = read(lock_path), read(checkpoint_path), read(prior_path)
    exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
    if lock['exe_sha256'] != EXE_SHA or file_sha(exe) != EXE_SHA or file_sha(IMAGE) != IMAGE_SHA:
        raise ValueError('Current EXE/image fingerprint changed')
    if checkpoint['executable_sha256'] != EXE_SHA or checkpoint['image_sha256'] != IMAGE_SHA:
        raise ValueError('Current checkpoint association changed')
    if prior['analysis_tool_sha256'] != '8a85fcc48155438489d9874b4de8df7d8a135d73b2f1f4ac0a0001817a46e27f':
        raise ValueError('Frozen bind consumer analysis tool differs')
    if file_sha(prior_path) != '66f5b8436df4721a20cb5d0f907b3de7e1a8cc83814cd3dbdd270c2ce653f5c3':
        raise ValueError('Frozen bind consumer evidence differs')
    native = CurrentNativeIndex(IMAGE)
    index = CurrentSchemaIndex(native)
    image = native.image
    if native.sha256 != IMAGE_SHA or struct.unpack_from('<Q', image, 0x3019600)[0]:
        raise ValueError('Partial current recovery/resource cache boundary changed')
    assertions = []

    def instruction(rva, expected):
        ins = next(native.md.disasm(image[rva:rva + 15], BASE + rva))
        text = ins.mnemonic + ' ' + ins.op_str
        if text != expected:
            raise ValueError(f'Current original operand changed at {rva:X}: {text}')
        assertions.append(dict(rva=hex(rva), instruction=text, raw_hex=bytes(ins.bytes).hex()))

    for rva, text in (
        (0xB5D18, 'call 0x1402e12a0'), (0xB5D1D, 'mov rdx, rax'),
        (0xB5D27, 'jmp 0x1417eda50'), (0xB5A5A, 'mov rbx, rdx'),
        (0xB5A5F, 'call 0x1402e12a0'), (0xB5A64, 'mov r8d, 0x20c8'),
        (0xB5A6A, 'mov rdx, rbx'), (0xB5A6D, 'mov rcx, rax'),
        (0xB5A70, 'call 0x141aafe56'), (0xB5A77, 'je 0x1400b5a83'),
        (0xB5A79, 'mov rdx, rbx'), (0xB5A7E, 'call 0x1417eda50'),
        (0x2E12A9, 'call 0x140a3c270'), (0x2E12AE, 'add rax, 0x2750'),
        (0xA3C634, 'movzx ecx, si'), (0xA3C637, 'imul rax, rcx, 0x4f20'),
        (0xA3C63E, 'add rax, qword ptr [rbx + 8]'),
        (0x17EDA82, 'mov rdi, rdx'), (0x17EDA8F, 'call 0x140a3c270'),
        (0x17EDA9C, 'lea rdx, [rax + 0x2750]'), (0x17EDAA3, 'call 0x1417eaca0'),
        (0x17EDC00, 'mov r8, rdi'), (0x17EDC03, 'lea rdx, [rsp + 0x50]'),
        (0x17EDC08, 'call 0x1407b6510'), (0x7B6540, 'mov rsi, r8'),
        (0x7B6818, 'mov r8, rsi'), (0x7B6879, 'mov rdx, r15'),
        (0x7B6880, 'call 0x140845ae0'),
        (0x17EB2E5, 'lea r15, [r14 + 0x1470]'), (0x17EB2EC, 'lea ebp, [rdx + 0xc]'),
        (0x17EB2EF, 'lea rbx, [rsi + 0x1474]'), (0x17EB300, 'mov eax, dword ptr [r15]'),
        (0x17EB307, 'mov dword ptr [rbx - 4], eax'),
        (0x17EB354, 'add rbx, 0x98'), (0x17EB35B, 'lea r15, [r15 + 0x98]'),
        (0x17EB362, 'sub rbp, 1'), (0x17EB366, 'jne 0x1417eb300'),
        (0x17EB368, 'lea rcx, [rsi + 0x1b90]'), (0x17EB36F, 'mov r8d, 0x528'),
        (0x17EB375, 'lea rdx, [r14 + 0x1b90]'),
        (0x7D3B0, 'mov al, 1'), (0x7D3B2, 'ret '),
    ):
        instruction(rva, text)
    functions = []
    for target in (0xB5D10, 0xB5A50, 0x2E12A0, 0xA3C270, 0x17EDA50, 0x17EACA0, 0x7B6510):
        path = asm / f'{target:08X}.asm'
        functions.append(dict(rva=hex(target), unwind_parts=native.dump(target, path),
            asm_path=str(path), asm_sha256=file_sha(path)))
    leaf_path = asm / '0007D3B0.asm'
    leaf_path.write_text('\n'.join(f'{BASE + int(x["rva"],16):X}: {x["instruction"]}' for x in assertions[-2:]) + '\n', encoding='utf8')
    functions.append(dict(rva='0x7d3b0', no_unwind_leaf=True, complete_original_hex=image[0x7D3B0:0x7D3B3].hex(),
        asm_path=str(leaf_path), asm_sha256=file_sha(leaf_path)))

    # Admission requires actual original E8/E9 operands at an unwind boundary.
    targets = (0x17EDA50, 0x17EACA0)
    calls = {hex(t): [] for t in targets}
    cache = {}
    blob = image[0x1000:0x215C000]
    for alignment in range(4):
        count = (len(blob) - alignment) // 4
        positions = np.arange(count, dtype='i8') * 4 + alignment + 0x1000
        relative_targets = np.frombuffer(blob, '<i4', count, alignment).astype('i8') + positions + 4
        for target in targets:
            for value in positions[np.flatnonzero(relative_targets == target)]:
                at = int(value) - 1
                if image[at] not in (0xE8, 0xE9):
                    continue
                entry = native.entry(at)
                if entry is None:
                    continue
                if entry[0] not in cache:
                    cache[entry[0]] = list(native.md.disasm(image[entry[0]:entry[1]], BASE + entry[0]))
                for ins in cache[entry[0]]:
                    if (ins.address != BASE + at or ins.mnemonic not in ('call', 'jmp') or
                            ins.operands[0].type != cx.X86_OP_IMM or ins.operands[0].imm != BASE + target):
                        continue
                    calls[hex(target)].append(dict(site=hex(at), owner=hex(native.owners[entry[0]]), raw_hex=bytes(ins.bytes).hex()))
    if len(calls['0x17eda50']) != 2 or len(calls['0x17eaca0']) != 3:
        raise ValueError('Original provider call admission changed')

    def schema(tag):
        row = index.schema(tag)
        start = int(row['metadata_rva'], 16)
        return dict(**row, raw_metadata_hex=image[start:start + row['metadata_size']].hex(),
                    declarations=declared_fields(index, row))

    size_only = [schema(r['schema']) for r in index.rows.values() if r['declared_value_size'] == 0x20C8]
    exact_fields, covering, errors = [], [], []
    minimum_extent_count = 0
    known = {r['schema'] for r in index.rows.values()}
    for row in index.rows.values():
        try:
            declared = declared_fields(index, row)
        except Exception as exc:
            errors.append(dict(schema=row['schema'], reason=str(exc)))
            continue
        matches = [f for f in declared['fields'] if f['byte_offset'] == 0x2750 or f['type_handle'] == '80803905']
        if matches:
            exact_fields.append(dict(schema=row['schema'], declarations=matches))
        if row['declared_value_size'] < 0x1B90:
            continue
        minimum_extent_count += 1
        for field in declared['fields']:
            if field['byte_offset'] == 0x1470:
                exact_fields.append(dict(schema=row['schema'], declarations=[field]))
            if (field['byte_offset'] <= 0x1470 and field['type_handle'] in known and
                    field['byte_offset'] + index.rows[int(field['type_handle'], 16)]['declared_value_size'] >= 0x1B90):
                covering.append(dict(owner_schema=row['schema'], owner_declared_size=row['declared_value_size'],
                    field=field, field_type=schema(field['type_handle']), ownership_verified=False))
    if len(index.rows) != COUNT or minimum_extent_count != 306 or len(covering) != 9 or exact_fields or errors:
        raise ValueError('Bounded provider declaration filter changed')
    if len(size_only) != 1 or size_only[0]['schema'] != '80803905':
        raise ValueError('Size-only candidate result changed')

    sources = []
    for tag, expected_sha in SOURCES.items():
        path = evidence / 'raw' / (tag + '.bin')
        data = path.read_bytes()
        if sha(data) != expected_sha:
            raise ValueError('Frozen source reflection SHA changed: ' + tag)
        source = dict(hash=tag, path=str(path), bytes=len(data), sha256=expected_sha,
                      full_original_hex=data.hex(), named_members=parse_named_members(data), sections=[])
        for offset in (0x30, 0x38, 0x40):
            rel = struct.unpack_from('<q', data, offset)[0]
            if not rel:
                source['sections'].append(dict(pointer_offset=offset, null=True))
                continue
            at = offset + rel
            if not 4 <= at <= len(data) - 8:
                raise ValueError('Source section pointer outside reflection file')
            typ, count = struct.unpack_from('<I', data, at - 4)[0], struct.unpack_from('<Q', data, at)[0]
            item = dict(pointer_offset=offset, raw_pointer_hex=data[offset:offset + 8].hex(),
                target_offset=at, section_class=f'{typ:08X}', first_qword=count, raw96_hex=data[at:at + 96].hex())
            if offset == 0x30:
                if typ != 0x8080010D or count > 64 or at + 8 + count * 8 > len(data):
                    raise ValueError('Method-name table class/count/bounds differ')
                item['method_names'] = []
                for i in range(count):
                    p = at + 8 + i * 8
                    name = p + struct.unpack_from('<q', data, p)[0]
                    if not 0 <= name < len(data):
                        raise ValueError('Method-name pointer outside reflection file')
                    end = data.index(0, name)
                    item['method_names'].append(dict(selector=i, pointer_offset=p,
                        raw_pointer_hex=data[p:p + 8].hex(), string_offset=name, name=data[name:end].decode('ascii')))
            source['sections'].append(item)
        sources.append(source)
    names = next(x for x in sources if x['hash'] == '80C0D76C')['sections'][0]['method_names']
    if [x['name'] for x in names] != ['fixup_debug_biped_stats', 'get_preset_build', 'import']:
        raise ValueError('Dynamic definition method selectors changed')

    dependencies = [_project_path(Path(__file__)), _project_path(PROJECT / 'tools/weapon_pipeline/divinity_current_native_index.py'),
        _project_path(PROJECT / 'tools/weapon_pipeline/current_native_schema_index.py'),
        _project_path(PROJECT / 'tools/destiny_skill_assets/latest/probe_current_native_schemas.py'),
        _project_path(PROJECT / 'tools/destiny_skill_assets/latest/probe_ability_manager.py'),
        _project_path(PROJECT / 'tools/destiny_skill_assets/latest/probe_current_ability_bind_followup.py')]
    result = dict(analysis_tool_sha256=file_sha(_project_path(Path(__file__))),
        current_image=dict(path=str(IMAGE), sha256=native.sha256, bytes=len(image), partial_offline_bootstrap=True,
            installed_exe_path=str(exe), installed_exe_sha256=EXE_SHA, compiler_root=hex(ROOT),
            compiler_table=hex(SOURCE_TABLE), compiler_count=COUNT),
        evidence_inputs=[dict(path=str(p), sha256=file_sha(p)) for p in (lock_path, prior_path, checkpoint_path)],
        dependencies=[dict(path=str(p), sha256=file_sha(p)) for p in dependencies],
        asserted_instructions=assertions, functions=functions,
        actual_provider_chain=dict(index_record_formula='A3C270: datums_pointer[+8]+(player_index&0xFFFF)*0x4F20',
            subrecord_formula='2E12A0: A3C270(player_index)+0x2750',
            actual_provider_calls=calls, recovered_call_scan_bounds=['0x1000', '0x215c000'],
            flow='B5D10:2E12A0 result -> rdx ->17EDA50:rdi ->7B6510:r8/rsi ->845AE0:r8',
            conditional_alternative='B5A50 compares incoming pointer against2E12A0 result over0x20C8 bytes, and passes incoming pointer only on comparison nonzero',
            comparison_function_semantics_decoded=False,
            record_copy='17EACA0 independently copies12 records at0x1470+i*0x98, then0x528 bytes from0x1B90',
            selected_wrapper_interface_verified=False, wrapper_promoted_to_bind_base_abilities=False,
            datums_pointer_protected_getter_decrypted=False),
        declaration_filter=dict(compiler_rows_examined=COUNT, minimum_extent=0x1B90, eligible_count=minimum_extent_count,
            actual_exact_fields=exact_fields, parser_refusals=errors, covering_only_candidates=covering,
            comparison_size_only_candidates=size_only, size_only_owner_binding_refused=True),
        script_reflection_sources=sources,
        script_method_body_refusal=dict(dynamic_owner='80C0D76C', dynamic_selector=2, dynamic_name='import',
            method_name_pointer_offset=0x7D8, literal_offset=0xABA,
            unrelated_native_owner='80806019', native_method_name='import_native', native_selector=0,
            native_callback='0x14007D3B0', native_original_hex='b001c3',
            native_return_constant_is_not_import_body=True,
            reason='Source+30 is8080010D literal-name pointers; +38/+40 are metadata/default sections without an admitted executing consumer. No script body is admitted from these bytes.'),
        rejected_or_unconfirmed=[
            'No original type identity joins runtime player subrecord to80803905;0x20C8 equality alone is rejected.',
            'No admitted field@1470/2750 or type80803905 connects the examined declarations to this provider.',
            'Nine covering fields are extent candidates only and do not establish12*0x98 layout ownership.',
            'No binding from109-row authoredconfiguration or90 debugpresets to current player subrecord.',
            'The845AE0 genericwrapper input path is real; selected interface/callback remains unknown.',
            'Recovered first text/call scan excludes protected executable sections and does not establish whole-game absence.',
        ],
        confirmed=dict(original_player_record_provider_instructions_verified=True,
            original_twelve_slot_copy_instructions_verified=True, dynamic_import_name_selector_verified=True,
            dynamic_import_body_decoded=False, native_input_type_verified=False,
            selected_bind_base_interface_verified=False, authored_configuration_to_manager_verified=False,
            skill_binding_verified=False, skill_bindings_confirmed=0, animation_binding_verified=False,
            original_events_verified=False, runtime_cache_populated=False, original_callbacks_executed=False,
            vm_executed=False, game_executed=False, host_dll_loading=False, live_process_read=False))
    destination = out / 'current_ability_provider_probe.json'
    destination.write_text(json.dumps(result, indent=2) + '\n', encoding='utf8')
    print('CURRENT_ABILITY_PROVIDER_OK', len(assertions), 'instructions;', len(functions), 'asm;',
          minimum_extent_count, 'bounded declarations; player record->wrapper input; selected skill bindings0')


if __name__ == '__main__':
    main()
