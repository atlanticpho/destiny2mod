"""Pin Snare's embedded method reference and conditional kind28 lookup route.

Read-only inspection of current original source and owned code; no game, VM,
resource-cache synthesis, descriptor class-ID patch, decoder or MOD write.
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
for directory in ('build/weapon-tools/python', 'tools/weapon_pipeline',
                  'tools/destiny_skill_assets/latest'):
    sys.path.insert(0, str(_project_path(ROOT / directory)))
from divinity_current_native_index import CurrentNativeIndex, BASE, registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_named_fields import decode_interface_accessor
from trace_player import resource

IMAGE = 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
PINS = {
    IMAGE: '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
    'build/current-snare-bomb-source-20261011/raw/80C33B64.bin':
        '794ca27fb608b83df621c7983fa94a2dc6b94871203e418522cdcbcb2c090d4c',
    'build/current-snare-bomb-source-20261011/raw/80C30F9F.bin':
        'df87882c3727b1186b1d019ba29eaca0e0b2a76c644b51512fe68b075725389f',
    'build/current_ability_bind_followup/selector_ad8_raw/80C30FA1.bin':
        '67442ba5fcfd8096037bb902d2dd99bb64b783a4fb1127c0cfb553d72ade53d6',
    'build/current-snare-animation-references-20261011/run1/snare_animation_references_contract.json':
        '129e7491c533ec4e7a25a15b99343abe022216c841997125ef45b5ddbbc57a26',
    'art/abilities/d2_skills_245048_20261010/source_lock_extended.json':
        'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
}


def sha(path):
    h = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b''):
            h.update(block)
    return h.hexdigest()


def need(value, reason):
    if not value:
        raise ValueError(reason)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    need(not args.out.exists(), 'Refuse an existing output directory')
    inputs = {}

    def dep(path, expected=None):
        path = _project_path(Path(path)).resolve()
        digest = sha(path)
        need(expected is None or digest == expected, 'Input SHA differs: ' + str(path))
        inputs[str(path)] = dict(bytes=path.stat().st_size, sha256=digest)
        return path

    for path, expected in PINS.items():
        dep(_project_path(ROOT / path), expected)
    for path in ('tools/weapon_pipeline/divinity_current_native_index.py',
                 'tools/weapon_pipeline/current_native_schema_index.py',
                 'tools/weapon_pipeline/source_named_fields.py',
                 'tools/destiny_skill_assets/latest/probe_current_native_schemas.py',
                 'tools/destiny_skill_assets/latest/read_tags.ps1'):
        dep(_project_path(ROOT / path))
    lock = json.loads((_project_path(ROOT / list(PINS)[-1])).read_text('utf-8-sig'))
    need(lock['exe_version'] == '245048.26.10.05.2202.v500_live.main', 'Source version differs')
    dep(_project_path(Path(lock['game_path'])) / 'destiny2.exe', lock['exe_sha256'])
    native = CurrentNativeIndex(_project_path(ROOT / IMAGE), expected_sha=PINS[IMAGE])
    schema_index = CurrentSchemaIndex(native)
    schemas = {}
    for tag in ('808034B1', '8080364D', '8080381D', '8080365C', '8080367D',
                '80803678', '8080367B', '80802BBF', '80802BC0', '80806531'):
        row = schema_index.schema(tag)
        schemas[tag] = dict(row, declaration=declared_fields(schema_index, row))
    regs = registrations(native, 0x6D30BC, 0x6D82B9)

    def registry(tag):
        descriptor = schemas[tag]['native_identities'][0]['descriptor']
        values = [x for x in regs if x['descriptor'] == descriptor]
        need(len(values) == 1, 'Owner registry is not unique: ' + tag)
        return values[0]

    mainreg, statereg = registry('808034B1'), registry('8080364D')
    need(mainreg['methods'][12]['callback'] == '0x140666f30', 'Main key getter differs')
    need(statereg['methods'][8]['callback'] == '0x140660ed0', 'Nested key getter differs')
    need(mainreg['methods'][12]['signature'] == statereg['methods'][8]['signature'] == '2E060467',
         'Owner getter signatures differ')
    source = (_project_path(ROOT / 'build/current-snare-bomb-source-20261011/raw/80C33B64.bin')).read_bytes()
    modifier = (_project_path(ROOT / 'build/current-snare-bomb-source-20261011/raw/80C30F9F.bin')).read_bytes()
    wrapper = (_project_path(ROOT / 'build/current_ability_bind_followup/selector_ad8_raw/80C30FA1.bin')).read_bytes()
    need(struct.unpack_from('<IIQ', source, 3424) == (0x80C33B64, 0x8080381D, 14816),
         'Nested364D source reference differs')
    need(struct.unpack_from('<IIQ', source, 14816) == (0x80C33B64, 0x8080364D, 3424),
         'Nested source reciprocal differs')
    method_ref = struct.unpack_from('<IIIIQ', source, 3424 + 0x20)
    need(method_ref == (0x808034B1, 12, 0x80C33B64, 0x808034B1, 192),
         'Embedded key method reference differs')
    need(struct.unpack_from('<qIIQ', source, 15208) == (-0x188, 0x80C36AC1, 0, 0),
         'Source2BC0 export differs')
    prop = wrapper[9200:9240]
    need(struct.unpack_from('<II4xQII', prop, 12) ==
         (0x8080364D, 0x80C33B64, 15208, 0x80C36AC1, 0), 'Wrapper property54 differs')
    need(struct.unpack_from('<III', prop, 0) == (0, 0xCA0, 0), 'Wrapper nested owner offset differs')
    need(struct.unpack_from('<H', source, 14816+0x10)[0] == 28, 'Source kind differs')
    need(resource(source, 14816+0x20) == (0x8080365C, 21344), 'Default365C reference differs')
    need(resource(source, 3424+0x200) == (0x8080365B, 12432), 'Runtime default365B pointer differs')
    need(struct.unpack_from('<IIQ', source, 12432) == (0x80C33B64, 0x8080365C, 21344),
         'Default365B source reference differs')
    default_pair = struct.unpack_from('<II', source, 21344+0x30)
    modifier_pair = struct.unpack_from('<II', modifier, 10272+0x10)
    need(default_pair == (0xA561CF51, 0x811C9DC5), 'Default pair differs')
    need(modifier_pair == (0xFC3FDB00,)*2, 'Modifier pair differs')
    extraction_root = _project_path(ROOT / 'build/current-snare-action-publisher-20261011')
    receipts = sorted((extraction_root / 'nested_accessor_raw').glob('extraction_*.json'))
    need(len(receipts) == 1, 'Nested extraction receipt is not unique')
    dep(receipts[0])
    extracted = json.loads(receipts[0].read_text('utf-8-sig'))
    need(len(extracted) == 4 and all(x['status'] == 'extracted' for x in extracted),
         'Nested accessor extraction is incomplete')
    accessors = {}
    for item in extracted:
        path = dep(_project_path(Path(item['file'])), item['sha256'])
        need(path.stat().st_size == item['bytes'] and item['source_version'] == lock['exe_version'],
             'Extracted accessor metadata differs')
        accessors[item['hash']] = dict(extraction=item, decoded=decode_interface_accessor(path.read_bytes()))
    ac = accessors['80C36AC1']['decoded']
    need((ac['definition_interface'], ac['instance_interface'], len(ac['entries'])) ==
         ('80802BC0', '80802BBF', 31), 'Actual source interface differs')
    need(ac['entries'][25] == dict(offset=664, owner_schema='8080364D', selector=8),
         'Actual source interface getter ordinal differs')

    expected = {
        0x666C6F: 'lea r8, [rdi + 0x1020]', 0x666C79: 'call 0x14180a550',
        0x666C7E: 'lea rcx, [rdi + 0xca0]', 0x666C85: 'lea rdx, [rdi + 0x1020]',
        0x666C8C: 'call 0x140660130',
        0x660EFE: 'mov eax, dword ptr [rbx + 0x20]',
        0x660F05: 'dec eax', 0x660F07: 'cmp eax, -3',
        0x660F17: 'call 0x141a95440', 0x660F21: 'mov dword ptr [rdi], ecx',
        0x660F9A: 'call 0x140664560',
        0x660FBB: 'mov rax, qword ptr [rip + 0x241e136]',
        0x660FCB: 'cmp edx, dword ptr [rax]',
        0x661115: 'mov eax, dword ptr [rsi + 0x34]',
        0x66111F: 'mov eax, dword ptr [rsi + 0x30]',
        0x666F95: 'mov eax, dword ptr [rdi + 0x1024]',
        0x666FAB: 'mov eax, dword ptr [rdi + 0x1020]',
        0x65F20C: 'mov r14, qword ptr [r12 + 8]',
        0x65F2B1: 'movzx eax, word ptr [rbx + r14 + 0x10]',
        0x65F2BA: 'mov word ptr [r15], ax',
        0x65F32D: 'lea r8, [r14 + 0x188]',
        0x65F34A: 'add r8, rbx', 0x65F34D: 'mov rax, qword ptr [rip + 0x243503c]',
        0x65F354: 'lea rsi, [r15 + 0x10]', 0x65F369: 'call 0x141440330',
        0x65F379: 'call 0x1400df650', 0x65F3AD: 'movups xmmword ptr [rsi], xmm0',
        0x65F642: 'mov rax, qword ptr [rip + 0x23fd59f]',
        0x65F654: 'call 0x140c3c220',
        0x17BC095: 'mov r12, r8', 0x17BC13E: 'lea rcx, [r12 + 0x10]',
        0x17BC15D: 'call 0x141646e70', 0x17BC518: 'call 0x140941540',
        0x94155B: 'add rax, 0x288', 0x941577: 'call rax',
        0x17BC8CB: 'mov esi, dword ptr [rsp + 0x54]',
        0x17BC8DB: 'cmp esi, 0x811c9dc5', 0x17BC8E3: 'mov dword ptr [rsp + 0x5c], esi',
        0x17BC8E7: 'lea r9, [rsp + 0x5c]', 0x17BC8F8: 'call 0x1400b26c0',
        0xB277A: 'call 0x1403ea2e0', 0xB2797: 'call 0x1403d9f20',
        0x1A9545E: 'call 0x1405243a0', 0x1A954B4: 'call qword ptr [rsp + 0x28]',
        0x5243C5: 'call 0x141aad4a0', 0x5243D1: 'call 0x1410f1610',
        0x10F172D: 'movsxd rax, dword ptr [rsi + 4]',
        0x10F1736: 'shl rax, 4', 0x10F173A: 'add rax, qword ptr [rcx]',
    }
    instructions = []
    for at, text in expected.items():
        entry = native.entry(at)
        need(entry is not None, f'No owned instruction at {at:X}')
        owner = native.owners[entry[0]]
        decoded = {i.address-BASE: i for a,z,_ in native.groups[owner]
                   for i in native.md.disasm(native.image[a:z], BASE+a)}
        ins = decoded[at]
        need(ins.mnemonic+' '+ins.op_str == text, f'Instruction differs at {at:X}')
        instructions.append(dict(rva=f'{at:08X}', owner=f'{owner:08X}',
                                 instruction=text, raw_hex=ins.bytes.hex()))
    functions = []
    args.out.mkdir(parents=True)
    for at in (0x666C20, 0x660130, 0x660ED0, 0x666F30, 0x65F030, 0x17BC050,
               0x941540, 0x1A95440, 0x5243A0, 0x10F1610, 0xB26C0):
        parts = native.dump(at, args.out / 'asm' / f'{at:08X}.asm')
        functions.append(dict(rva=f'{at:08X}', parts=[dict(start=f'{a:08X}', end=f'{z:08X}',
            unwind=f'{u:08X}', sha256=hashlib.sha256(native.image[a:z]).hexdigest()) for a,z,u in parts],
            asm=dict(path=str((args.out/'asm'/f'{at:08X}.asm').resolve()),
                     sha256=sha(args.out/'asm'/f'{at:08X}.asm'))))
    # Exact direct-call target without unwind. Its three RETs and all local
    # conditional/unconditional branches are within this explicit closed span.
    leaf = list(native.md.disasm(native.image[0x664560:0x6646D2], BASE+0x664560))
    need(leaf[-1].mnemonic == 'ret' and leaf[-1].address+leaf[-1].size == BASE+0x6646D2,
         'Effective source-ref leaf endpoint differs')
    need(sum(i.mnemonic == 'ret' for i in leaf) == 3, 'Effective source-ref returns differ')
    leaf_path = args.out/'asm/00664560.closed_leaf.asm'
    leaf_path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in leaf)+'\n', 'utf-8')
    table_slot = 0x2891160+28*8
    kind_object = struct.unpack_from('<Q', native.image, table_slot)[0]
    vtable = struct.unpack_from('<Q', native.image, kind_object-BASE)[0]
    need((kind_object, vtable) == (0x142891DD0, 0x14223E278), 'Kind28 identity differs')
    need(struct.unpack_from('<Q', native.image, vtable-BASE+0x10)[0] == BASE+0x17BC050,
         'Kind28 start callback differs')
    report = dict(
        status='PASS_current_source_conditional_method_reference_to_kind28_lookup',
        tool=dict(path=str(_project_path(Path(__file__)).resolve()), sha256=sha(__file__)), inputs=inputs,
        named_source=dict(skill='Snare Bomb', inventory_hash=1139822081, main='80C33B64',
            instance_offset=192, nested364D_offset=3424, definition381D_offset=14816),
        schemas=schemas, registrations=dict(main=mainreg, nested=statereg),
        actual_accessor_extraction=accessors,
        embedded_method_reference=dict(offset=3424+0x20, raw24_hex=source[3424+0x20:3424+0x20+24].hex(),
            owner_schema='808034B1', selector=12, resource='80C33B64', instance_schema='808034B1',
            instance_offset=192, getter='00666F30',
            integer_id_guard='Unsigned (id-1)<=0xFFFFFFFD; not a mode1/2 check',
            resolver='1A95440 -> 5243A0 -> 1AAD4A0/10F1610 -> selected16B method record',
            actual_resolver_execution=False),
        source_interface=dict(wrapper_property_ordinal=54, wrapper_property_offset=9200,
            wrapper_property_raw40_hex=prop.hex(), owner_subobject_offset=0xCA0,
            serialized_export_offset=15208, serialized_export_raw24_hex=source[15208:15232].hex(),
            interface_definition='80802BC0', interface_instance='80802BBF', ordinal=25,
            owner_selector=8, getter='00660ED0', thunk='00941540', thunk_slot_offset=0x288,
            owner_signature='2E060467', interface_signature_parity_independently_verified=False),
        key_precedence=dict(
            first='6648F0/66F290 active override can bypass the embedded method reference',
            embedded='If valid and not bypassed, nested+20 references main selector12/666F30',
            main_getter='CE03E0 on state+744 chooses aggregate+4 or+0; no view meaning assigned',
            modifier_source=dict(resource='80C30F9F', value_offset=10272,
                pair_hex=[f'{x:08X}' for x in modifier_pair],
                conditional_effect='If the exact367D modifier applies, either main getter branch returnsFC3FDB00'),
            fallback='664560 resolves aggregate+180/188 effective ref; otherwise nested+200 default365B',
            default_source=dict(runtime365B_offset=12432, source365C_offset=21344,
                pair_hex=[f'{x:08X}' for x in default_pair],
                conditional_effect='365C typed branch returnsA561CF51 because+34 is811C9DC5'),
            actual_active_override=False, actual_modifier_application=False),
        request_and_lookup=dict(source_kind=28, serialized_source_kind_offset=14816+0x10,
            request_source='65F030 resolves state[0]/state[8] then source381D+188 export',
            request_interface_field_offset=0x10, interface_publish='1440330 -> DF650 -> request+10',
            request_typed_schema='80806531', request_descriptor_global='02A5CBE8',
            request_submitter='0065F654 -> C3C220 dynamic receiver; actual target not executed',
            kind_table_rva='02891160', kind_slot_rva=f'{table_slot:08X}',
            kind_slot_raw8_hex=native.image[table_slot:table_slot+8].hex(),
            kind_object_va=f'{kind_object:016X}', kind_object_raw8_hex=native.image[kind_object-BASE:kind_object-BASE+8].hex(),
            vtable_va=f'{vtable:016X}', start_callback='017BC050',
            getter_route='17BC13E/15D materializes request+10 -> 17BC518/941540 calls ordinal25 -> nested364D method8',
            lookup_route='Getter output rsp54 ->17BC8CB/8E3 rsp5C ->17BC8E7 R9 ->17BC8F8 B26C0 ->3EA2E0/3D9F20',
            conditions=['Request reaches kind28 dispatcher with source-derived40B interface',
                        'Original type/method and resource handles are successfully materialized',
                        'Earlier start gates succeed and source key is not811C9DC5']),
        original_instructions=instructions, original_functions=functions,
        effective_ref_leaf=dict(start='00664560', end='006646D2',
            raw_sha256=hashlib.sha256(native.image[0x664560:0x6646D2]).hexdigest(),
            asm=dict(path=str(leaf_path.resolve()), sha256=sha(leaf_path)), executed=False),
        boundaries=dict(static_source_method_reference_verified=True,
            conditional_kind28_lookup_route_verified=True, native_execution_performed=False,
            source_cache_materialized=False, actual_request_submitted=False, actual_key_selected=False,
            actual_clip_selected=False, view_FP_TP_verified=False, gameplay_release_verified=False,
            phase_time_unit_verified=False, original_skill_end_to_end_verified=False,
            descriptor_classIDs_patched=False, MOD_or_runtime_asset_modified=False),
        next_concrete_input='Original type/method resource materialization for source34B1/selector12, then current source-derived state/owner handles; no classID/mode fabrication')
    dest = args.out/'snare_action_publisher_contract.json'
    dest.write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n', 'utf-8')
    print(json.dumps(dict(status=report['status'], report=str(dest.resolve()),
                         sha256=sha(dest), extracted_accessors=len(accessors),
                         conditional_kind=28, live_request=False), ensure_ascii=False))


if __name__ == '__main__':
    main()
