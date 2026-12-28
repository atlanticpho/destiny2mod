"""Static Solar secondary attachment lookup and phase-provider source contract.

No original instructions or callbacks are executed. The source hash buckets
are read as serialized records; player sample membership is not a live actor
selection. All source inputs and current-image instructions are pinned.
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
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT / 'build/weapon-tools/python')), str(_project_path(ROOT / 'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_named_fields import decode_interface_accessor
from trace_player import array, resource

SOURCES = {
    '80C372C1': _project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80C372C1.bin')),
    '80A5A77F': _project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80A5A77F.bin')),
    '80C3727E': _project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80C3727E.bin')),
    '80C304B0': _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/raw/80C304B0.bin'),
    '80C3ABDE': _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/raw/80C3ABDE.bin'),
    '80C3A7D0': _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/raw/80C3A7D0.bin'),
    '80C3474B': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80C3474B.bin')),
}


def pin(path):
    path = _project_path(Path(path))
    data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def require(value, message):
    if not value:
        raise ValueError(message)


def property_buckets(data, keys):
    base = 0x38
    count = struct.unpack_from('<I', data, base + 8)[0]
    relative = struct.unpack_from('<q', data, base + 16)[0]
    header = base + 16 + relative
    require(relative != 0 and struct.unpack_from('<QI', data, header) == (count, 0x80809AF0),
            'Source property bucket header changed')
    start = header + 16
    require(start + count * 8 <= len(data), 'Source property buckets exceed resource')
    properties = array(data, 0x50, 40)
    result = {f'{key:08X}': [] for key in keys}
    for ordinal in range(count):
        at = start + ordinal * 8
        key, first, count_and_chain = struct.unpack_from('<IHH', data, at)
        if key not in keys:
            continue
        row_count = count_and_chain & 0x7FFF
        require(first + row_count <= len(properties), 'Source property range exceeds rows')
        rows = []
        for row_index in range(first, first + row_count):
            row = properties[row_index]
            words = struct.unpack_from('<10I', data, row)
            require(words[5] == 0x80809B1F and words[7] == 0 and words[9] == 0,
                    'Source property interface reference differs')
            rows.append(dict(ordinal=row_index, offset=hex(row), raw40=data[row:row + 40].hex(),
                             owner_instance=f'{words[3]:08X}', component=f'{words[4]:08X}',
                             interface_offset=hex(words[6]), accessor=f'{words[8]:08X}'))
        result[f'{key:08X}'].append(dict(bucket=ordinal, offset=hex(at), first=first,
                                       count=row_count, collision_chain=bool(count_and_chain & 0x8000), rows=rows))
    return dict(seed=f'{struct.unpack_from("<I", data, base)[0]:08X}', capacity=count,
                bucket_header=hex(header), rows=properties.__len__(), matches=result)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    require(not args.out.exists(), 'Fresh static evidence output required')
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    source = {tag: path.read_bytes() for tag, path in SOURCES.items()}
    schema_rows = {}
    for tag in ('808035C2', '80809AA8', '80808636', '808081DD', '8080364D',
                '8080365B', '8080365C', '8080365E', '80803691', '8080368B', '80803648'):
        row = schemas.schema(tag)
        schema_rows[tag] = dict(schema=row, fields=declared_fields(schemas, row))
    require(schema_rows['808035C2']['schema']['name_hash'] == 'BFB8E3D3', '35C2 lookup key changed')
    require(schema_rows['80809AA8']['schema']['name_hash'] == '730A5E8C', '9AA8 lookup key changed')
    buckets = {tag: property_buckets(source[tag], {0xBFB8E3D3, 0x730A5E8C})
               for tag in ('80C372C1', '80A5A77F', '80C304B0')}
    for tag in buckets:
        require(not buckets[tag]['matches']['BFB8E3D3'], 'A source-local35C2 row now exists')
    require(not buckets['80A5A77F']['matches']['730A5E8C'], 'A77F local9AA8 row changed')
    expected = {'80C372C1': (33, '80C3727E', '0x2b0'), '80C304B0': (318, '80C3ABDE', '0x5d8')}
    for tag, (ordinal, component, offset) in expected.items():
        matches = buckets[tag]['matches']['730A5E8C']
        require(len(matches) == 1 and len(matches[0]['rows']) == 1, '9AA8 row must be unique in this source')
        row = matches[0]['rows'][0]
        require((row['ordinal'], row['component'], row['interface_offset'], row['accessor']) ==
                (ordinal, component, offset, '80C3A7D0'), 'Exact9AA8 source provider changed')
        require(resource(source[component], 16) == (0x808081DD, 192), '9AA8 owner instance changed')
        at = int(offset, 16)
        relative, accessor, reserved = struct.unpack_from('<qII', source[component], at)
        require(accessor == 0x80C3A7D0 and not reserved, 'Embedded accessor changed')
        definition = resource(source[component], 24)
        require(definition == (0x808081DE, at + relative), 'Embedded accessor no longer refers to81DE definition')
        require(struct.unpack_from('<IIQ', source[component], at + relative) ==
                (int(component, 16), 0x808081DD, 192), 'Accessor definition reciprocal81DD instance changed')
    accessor = decode_interface_accessor(source['80C3A7D0'])
    require(accessor['instance_interface'] == '80808636' and
            schema_rows['80808636']['schema']['header_type'] == '80809AA8', 'Accessor interface ancestry changed')
    regs = registrations(native, 0xEB9A8C, 0xEBAC66) + registrations(native, 0x6D30BC, 0x6D82B9)
    descriptors = {r['descriptor'] for r in schema_rows['808081DD']['schema']['native_identities']}
    owner_regs = [r for r in regs if r['descriptor'] in descriptors]
    require(len(owner_regs) == 1, 'Unique81DD method registration missing')
    for entry in accessor['entries']:
        require(entry['owner_schema'] == '808081DD', 'Accessor method owner changed')
        entry['original_method'] = owner_regs[0]['methods'][entry['selector']]
    main = source['80C3474B']
    require(resource(main, 16) == (0x80803648, 192), 'Solar main instance changed')
    nested = 192 + 0x9A0
    require(resource(main, nested + 0x200) == (0x8080365B, 7376), 'Default phase provider changed')
    require(struct.unpack_from('<IIQ', main, 7376) == (0x80C3474B, 0x8080365C, 12368),
            'Default phase provider reciprocal definition changed')
    require(struct.unpack_from('<IIQ', main, 12368) == (0x80C3474B, 0x8080365B, 7376),
            'Default phase definition reciprocal instance changed')
    require(struct.unpack_from('<Q', native.image, 0x2A7F0E8)[0] == 0x143EB7EF0 and
            any(r['descriptor'] == '0x143eb7ef0' for r in schema_rows['8080365E']['schema']['native_identities']),
            '6648F0 selector type is not365E')
    require(struct.unpack_from('<Q', native.image, 0x2A7EF48)[0] == 0x143EB7870 and
            any(r['descriptor'] == '0x143eb7870' for r in schema_rows['8080368B']['schema']['native_identities']),
            'Solar runtime modifier target is not368B')
    main_descriptors = {r['descriptor'] for r in schema_rows['80803648']['schema']['native_identities']}
    main_regs = [r for r in regs if r['descriptor'] in main_descriptors]
    require(len(main_regs) == 1 and main_regs[0]['methods'][0]['callback'] == '0x140668e60' and
            main_regs[0]['methods'][4]['callback'] == '0x140668b70', 'Solar initializer/reset method join changed')
    instructions = {
        0x6DAAA0: 'mov rax, qword ptr [rcx + 0x38]', 0x6DAAA4: 'mov ecx, dword ptr [rax + 0x20]',
        0x6F2BCB: 'mov eax, dword ptr [rax + 0x98]', 0x17BC132: 'mov eax, dword ptr [rdx + 0x60]',
        0x17BC545: 'mov dword ptr [r15 + 0x268], ebx', 0x17BF57F: 'mov edx, dword ptr [r14 + 0x268]',
        0x17BF5D1: 'mov esi, dword ptr [rdx + 0x2c]', 0x17BF872: 'mov rcx, rdi',
        0x17BF877: 'call 0x140643220', 0x17BF883: 'je 0x1417bf960',
        0x17BF93A: 'call 0x1406d1600', 0x17BF93F: 'and r13b, al',
        0x17BF959: 'call 0x1406373a0', 0x17BF96E: 'mov rcx, rbx',
        0x17BF973: 'call 0x140643220', 0x17BF989: 'call 0x14063b2f0',
        0x17BF9A4: 'mov qword ptr [r14 + 0xe0], rax', 0x17BF9D2: 'call 0x1400dab10',
        0x643288: 'call 0x1400dd3d0', 0xDD3D0: 'mov edx, dword ptr [rdx + 0x4c]',
        0xDD161: 'mov eax, dword ptr [rcx + 8]', 0xDBAAE: 'lea rdx, [rax + 0x38]',
        0xDBAB2: 'call 0x1416778c0', 0x16778DF: 'call 0x141677d40',
        0x65EF5A: 'cmp dword ptr [r8 + 0x180], -1', 0x65EF64: 'movups xmm0, xmmword ptr [r8 + 0x180]',
        0x6648FB: 'call 0x14065eeb0', 0x664913: 'call 0x14096bb80',
        0x66491A: 'je 0x140664972', 0x66475E: 'mov r9, qword ptr [rax + 0x30]',
        0x664767: 'movsxd r8, dword ptr [rax + 0x38]', 0x66476F: 'imul rdx, r8, 0x70',
        0x664789: 'mov rcx, qword ptr [rax]', 0x664836: 'call 0x14065eeb0',
        0x668F0E: 'mov ecx, dword ptr [rdi + 0x24]',
        0x668F13: 'mov rdx, qword ptr [rip + 0x241602e]',
        0x668F5F: 'mov dword ptr [rdi + 0xb58], ecx',
        0x668F6B: 'mov dword ptr [rdi + 0xb5c], r8d',
        0x668F75: 'lea rax, [rdi + 0xd20]',
        0x668F7F: 'mov qword ptr [rdi + 0xb60], rax',
        0x668B9B: 'lea rbx, [rsi + 0xd20]',
        0x668BF4: 'call 0x14180a360',
        0x668C08: 'lea rcx, [rsi + 0x9a0]',
        0x668C12: 'mov rdx, rbx',
        0x668C4A: 'call 0x140660130',
        0x660135: 'mov rax, qword ptr [rcx + 0x200]',
        0x66018F: 'mov ebx, dword ptr [r8 - 4]',
        0x6601DC: 'mov dword ptr [r10 + 0x184], ebx',
        0x6601E3: 'mov dword ptr [r10 + 0x180], r11d',
        0x6601EA: 'mov qword ptr [r10 + 0x188], r9',
        0x668C62: 'call 0x140b040c0',
        0xB040D7: 'mov r11d, dword ptr [rcx + 0x8a8]',
        0xB040EB: 'je 0x140b04256',
        0xB041D9: 'call 0x1406d2f30',
        0xB04239: 'call 0x1406d2f70',
    }
    checked = []
    for at, expected_instruction in instructions.items():
        instruction = next(native.md.disasm(native.image[at:at + 15], BASE + at, count=1))
        require(instruction.mnemonic + ' ' + instruction.op_str == expected_instruction,
                'Original instruction differs at ' + hex(at))
        checked.append(dict(rva=hex(at), instruction=expected_instruction, bytes=instruction.bytes.hex()))
    args.out.mkdir(parents=True)
    for tag, data in source.items():
        path = args.out / 'source' / (tag + '.bin')
        path.parent.mkdir(exist_ok=True)
        path.write_bytes(data)
    artifacts = []
    for at in (0x17BC050, 0x17BF410, 0x643220, 0xDD0E0, 0xDBA80, 0x16778C0, 0x1677D40,
               0x6373A0, 0x63B2F0, 0x6438F0, 0x7A07A0, 0x1456560, 0x65EEB0, 0x6648F0, 0x664740,
               0x668E60, 0x668B70, 0x660130, 0x180A360, 0xB040C0):
        path = args.out / 'asm' / f'{at:08X}.asm'
        native.dump(at, path)
        artifacts.append(pin(path))
    report = dict(schema=1, tool=pin(__file__), current_image=pin(native.path),
                  source_pins={tag: pin(path) for tag, path in SOURCES.items()}, schemas=schema_rows,
                  source_property_buckets=buckets, accessor=accessor, owner_registration=owner_regs[0],
                  original_query_contract='643220 ->DD3D0 actor+4C ->DD0E0 descriptor resource+8 name hash ->DBA80/561970 source pattern+38 ->16778C0/1677D40',
                  original_owner_contract=dict(activation_actor='6DAAA0 returns DWORD[QWORD[activationContext+38]+20]',
                      phase_owner='6F2BB0 reads actor+98; resolved component+60 ->17BC545 phase268',
                      secondary_owner='17BF57F resolves phase268, record+2C ->ESI ownerActorHandle; RBX is actor table entry',
                      fixed_player_resource_selected=False,
                      sample_304B0='source membership proof only; trace_player default argument cannot prove activation context identity'),
                  attachment_contract=dict(primary_query='new actor35C2, name hash BFB8E3D3',
                      primary_success='query success && optional context result &&6D1600 callback ->6373A0',
                      fallback_query='original owner actor9AA8, name hash730A5E8C; if success ->63B2F0',
                      local_source_372C1_has_35C2=False,
                      local_source_372C1_9AA8_is_not_the_owner_fallback=True,
                      actor_resource_chain_or_runtime_extra_components_not_assumed_absent=True,
                      common_attachment_tail='7A07A0 admission ->1456560(original child handle,parent interface,index,0)',
                      publication='after attachment branch, created handle ->phaseE0/output and DAB10(owner,5F6317D5,created,8A6E000D)'),
                  modifier_contract=dict(default_instance='80C3474B@7376 /8080365B', default_definition='80C3474B@12368 /8080365C',
                      authored_relative_pointer_offset=nested + 0x200,
                      source_bound_override_raw16=main[nested + 0x1B8:nested + 0x1C8].hex(),
                      provider_precedence='65EEB0: if bound reference1B8 resolves and referenced object+180 handle!=-1, return object+180; otherwise authored relative pointer200; invalid when neither',
                      selector_admission='6648F0 accepts provider of8080365E through96BB80; source default365B is sibling, not subtype365E',
                      selected_row='365E relative row array30 plus signed index38*70; row-relative expression20',
                      fallback='664740 falls back to65EEB0 when selector or selected expression is absent',
                      default_rate='existing pinned365B/365C expression is constant1',
                      initializer=dict(registered_method=main_regs[0]['methods'][0],
                          reference_destination='main+B58 = nested9A0+1B8',
                          reference_type='8080368B via current immutable descriptor143EB7870/global2A7EF48',
                          handle='main+24', resolved_pointer='main+D20',
                          bound_reference_is_actually_written_by_original_initializer=True),
                      reset=dict(registered_method=main_regs[0]['methods'][4],
                          path='668B70 ->180A360 copies381D defaults ->660130(nested364D,main+D20) ->B040C0',
                          write='660130 materializes original nested+200 pointer to365B as368B+180/184/188 typed reference',
                          original_default_provider_write_verified=True,
                          subsequent_modifier_dispatch='B040C0 requires main+8A8 valid;6D2F30 once per context14 row, then6D2F70 repeated by signed clamped per-row count',
                          selected_provider_after_modifiers_still_requires_exact8A0_interface_and_modifier_context=True),
                      selected_live_override_not_inferred_from_source_sentinel=True),
                  prior_clock_receipt=pin('E:/A2/solar_phase_clock_20261013_run13/static_clock_trace.json'),
                  instruction_checks=checked, artifacts=artifacts,
                  required_unresolved=['Exact authored player pattern(s) supplying this activation context remain unbound',
                      'Dynamic actor resource-chain additions could affect35C2 query; source-local absence alone is not a whole-actor proof',
                      'Original phase1B8 producer and default365B provider are closed; subsequent main8A0 modifier-interface binding/context and any365E selection require tracing',
                      'Original attachment admission and downstream1456560 protected pointer decoding remain conditional'],
                  native_code_executed=False, VM_run=False, instruction_emulator_used=False,
                  MC_run=False, GPU_run=False, individual_effect_test_run=False, production_modified=False)
    path = args.out / 'attachment_modifier_contract.json'
    path.write_text(json.dumps(report, indent=2, ensure_ascii=False) + '\n', encoding='utf8')
    print(json.dumps(dict(receipt=pin(path), source_patterns=len(buckets), native_checks=len(checked))))


if __name__ == '__main__':
    main()
