"""Current bind-base native consumers and bounded provider refusals.

This proves input-reference -> named manager container -> typed interface
consumer instructions. It does not supply a selected source configuration,
resource cache, concrete skill, animation state, or callback execution.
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
from capstone import x86 as cx
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from probe_current_native_schemas import declared_fields

EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
IMAGE_SHA = '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'
CURRENT = _project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review')
IMAGE = CURRENT / 'current-metadata-stage2-image.bin'
BLOCKS = ((0x6D30BC, 0x6D82B9), (0x93F78C, 0x9414D3), (0xFA4421, 0xFA6168),
          (0xCE9641, 0xCEAD70), (0xDBFACC, 0xDC0CA6), (0xEB9A8C, 0xEBAC66))


def sha(data):
    return hashlib.sha256(data).hexdigest()


def file_sha(path):
    h = hashlib.sha256()
    with path.open('rb') as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b''):
            h.update(block)
    return h.hexdigest()


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True, help='Existing 245048 source evidence root')
    args = parser.parse_args()
    evidence = args.out.resolve()
    out = evidence / 'current_ability_bind_followup'
    asm = out / 'asm'
    asm.mkdir(parents=True, exist_ok=True)
    lock_path = evidence / 'source_lock_extended.json'
    prior_path = evidence / 'current_ability_links_probe.json'
    checkpoint_path = CURRENT / 'bootstrap/checkpoint.json'
    lock = read(lock_path)
    prior = read(prior_path)
    checkpoint = read(checkpoint_path)
    exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
    if lock['exe_sha256'] != EXE_SHA or file_sha(exe) != EXE_SHA or file_sha(IMAGE) != IMAGE_SHA:
        raise ValueError('Current EXE/image fingerprint changed')
    if checkpoint['executable_sha256'] != EXE_SHA or checkpoint['image_sha256'] != IMAGE_SHA:
        raise ValueError('Current checkpoint association changed')
    native = CurrentNativeIndex(IMAGE)
    index = CurrentSchemaIndex(native)
    image = native.image
    if native.sha256 != IMAGE_SHA or struct.unpack_from('<Q', image, 0x3019600)[0] != 0:
        raise ValueError('Current partial recovery/cache boundary changed')
    records = {}
    for tag in ('80802E60', '80809AD8', '808090DF', '80809A78', '80809A8B', '80809AE7', '8080602F', '8080601C'):
        row = index.schema(tag)
        p = int(row['metadata_rva'], 16)
        records[tag] = dict(**row, raw_metadata_hex=image[p:p + row['metadata_size']].hex(),
                            declared_fields=declared_fields(index, row))
    if (records['80802E60']['declared_value_size'], records['80809AD8']['declared_value_size'],
            records['8080601C']['declared_value_size']) != (40, 152, 1740):
        raise ValueError('Current admitted type extents changed')
    manager_fields = {r['name']: r for t in prior['named_dynamic_types'] if t['hash'] == '80C2FE55' for r in t['fields']}
    for name, expected in (('ability_component_blocks', 0x30), ('ability_tag_references', 0x60),
                           ('base_ability_interfaces', 0x120), ('active_ability_interfaces', 0x300)):
        if manager_fields[name]['byte_offset'] != expected:
            raise ValueError('Current named manager field changed: ' + name)
    interface_path = next(r for r in prior['owned_manager_interface_paths'] if r['source_hash'] == '80C2FEB3')
    bind_row = next(r for r in interface_path['path_rows'] if r['name'] == 'bind_base_abilities')
    if (bind_row['selector'], bind_row['ordinal'], bind_row['native_method']['callback'],
            bind_row['native_postload_callback_destination_offset'], interface_path['source_relative_pointer']) != (
            2, 5, '0x140b0a430', 0xC0, 24):
        raise ValueError('Owned current bind-base row identity changed')
    raw_paths = []
    for tag in ('80C2FE55', '80C2FEB3'):
        p = evidence / 'raw' / (tag + '.bin')
        expected = next(x['sha256'] for x in prior['source_files'] if x['hash'] == tag)
        if file_sha(p) != expected:
            raise ValueError('Current source SHA changed: ' + tag)
        raw_paths.append(dict(hash=tag, path=str(p), sha256=expected))

    assertions = []
    def instruction(rva, expected):
        ins = next(native.md.disasm(image[rva:rva + 15], BASE + rva))
        text = ins.mnemonic + ' ' + ins.op_str
        if text != expected:
            raise ValueError(f'Current original operand changed at {rva:X}: {text}')
        result = dict(rva=hex(rva), instruction=text, raw_hex=bytes(ins.bytes).hex())
        assertions.append(result)
        return ins

    for rva, expected in (
        (0xB0A473, 'mov rsi, r8'), (0xB0A4DD, 'mov qword ptr [rsp + 0x30], r8'),
        (0xB0A558, 'add rsi, 0x1475'), (0xB0A570, 'mov ecx, dword ptr [rsi - 5]'),
        (0xB0A598, 'mov rax, qword ptr [rsi + 3]'), (0xB0A5A1, 'call 0x140e28870'),
        (0xB0A605, 'add rsi, 0x98'), (0xB0A610, 'cmp r15d, 0xc'),
        (0xB0A61A, 'mov r13, qword ptr [rsp + 0x58]'),
        (0xB0A69A, 'lea rax, [rsi + 6]'), (0xB0A69E, 'shl rax, 4'),
        (0xB0A6A5, 'mov qword ptr [rsp + 0x38], rax'),
        (0xB0A74E, 'call 0x14160e8e0'), (0xB0A762, 'call 0x140cd2dc0'),
        (0xB0A772, 'call 0x140ccfb00'), (0xB0A791, 'call 0x140636f30'),
        (0xB0A927, 'mov rax, qword ptr [rip + 0x1f85072]'),
        (0xB0A92E, 'lea rbx, [rsi + rsi*4]'), (0xB0A932, 'lea r15, [r13 + 0x120]'),
        (0xB0A939, 'lea r15, [r15 + rbx*8]'), (0xB0A93D, 'mov r8, r15'),
        (0xB0A940, 'mov edx, dword ptr [rax]'), (0xB0A942, 'call 0x1400d79a0'),
        (0xB0A95E, 'mov dword ptr [r13 + rsi*4 + 0x30], eax'),
        (0xB0A968, 'mov rax, qword ptr [rsp + 0x38]'),
        (0xB0A96D, 'movups xmmword ptr [rax + r13], xmm0'),
        (0xB0A98B, 'lea rbx, [rsi + 0x10]'), (0xB0A98F, 'lea rbx, [rbx + rbx*2]'),
        (0xB0A993, 'shl rbx, 4'), (0xB0A997, 'add rbx, r13'),
        (0xB0A9AC, 'mov qword ptr [rbx + 0x18], rcx'),
        (0xB0A9B4, 'mov qword ptr [rbx + 0x20], rax'),
        (0xB0A9BC, 'mov dword ptr [rbx + 0x28], eax'),
        (0xB0A9C3, 'movups xmmword ptr [rbx], xmm0'),
        (0xB0A9CC, 'movsd qword ptr [rbx + 0x10], xmm1'),
        (0xB0AC44, 'sub qword ptr [rsp + 0x30], rax'),
        (0xB0AC56, 'lea r12, [rax + 0x1470]'),
        (0xB0AD2B, 'call 0x1406d2430'), (0xB0AD30, 'mov r8, qword ptr [rsp + 0x30]'),
        (0xB0AD39, 'add r8, r12'), (0xB0AD3C, 'mov rdx, r12'),
        (0xB0AD3F, 'call 0x1406d2760'), (0xB0ADA3, 'add r12, 0x98'),
        (0xB0ADAA, 'add rbx, 0x28'), (0xB0ADAE, 'add rdi, 0x30'),
        (0xCD2E20, 'mov rcx, qword ptr [rip + 0x1b95499]'),
        (0xCD2ED1, 'mov rcx, qword ptr [rip + 0x1b92830]'),
        (0x17EDA82, 'mov rdi, rdx'), (0x17EDC00, 'mov r8, rdi'),
        (0x17EDC03, 'lea rdx, [rsp + 0x50]'), (0x17EDC08, 'call 0x1407b6510'),
        (0x7B6540, 'mov rsi, r8'), (0x7B6818, 'mov r8, rsi'),
        (0x7B6880, 'call 0x140845ae0'),
        (0x845AF0, 'add rax, 0xa8'), (0x6D2440, 'add rax, 0x180'),
        (0x6D2770, 'add rax, 0x1f8'),
    ):
        instruction(rva, expected)

    typed_queries = []
    for rva, tag, expected_global in ((0xB0A927, '80802E60', 0x2A8F9A0),
                                     (0xCD2E20, '808090DF', 0x28682C0),
                                     (0xCD2ED1, '80809AD8', 0x2865708)):
        ins = next(native.md.disasm(image[rva:rva + 15], BASE + rva))
        mem = next(op for op in ins.operands if op.type == cx.X86_OP_MEM and op.mem.base == cx.X86_REG_RIP)
        global_rva = ins.address + ins.size + mem.mem.disp - BASE
        descriptor = struct.unpack_from('<Q', image, global_rva)[0]
        identities = records[tag]['native_identities']
        if global_rva != expected_global or len(identities) != 1 or descriptor != int(identities[0]['descriptor'], 16):
            raise ValueError('Current original query/type identity mismatch: ' + tag)
        typed_queries.append(dict(instruction_rva=hex(rva), pointer_rva=hex(global_rva),
            pointer_raw_hex=image[global_rva:global_rva + 8].hex(), descriptor=hex(descriptor), schema=tag,
            identity_row_rva=identities[0]['identity_row_rva']))
    all_registries = [r for a, b in BLOCKS for r in registrations(native, a, b)]
    iface_descriptor = records['80802E60']['native_identities'][0]['descriptor']
    matching = [r for r in all_registries if r['descriptor'] == iface_descriptor]
    if len(matching) != 1 or len(matching[0]['methods']) <= 19:
        raise ValueError('Current queried interface registry missing/bounds changed')

    functions = []
    for rva in (0xB0A430, 0xCD2DC0, 0xD79A0, 0x636F30, 0x7B6510, 0x17EDA50, 0x1643EB0):
        path = asm / f'{rva:08X}.asm'
        parts = native.dump(rva, path)
        functions.append(dict(rva=hex(rva), path=str(path), sha256=sha(path.read_bytes()),
            parts=[dict(start_rva=hex(a), end_rva=hex(b), unwind_rva=hex(u),
                        sha256=sha(image[a:b]), raw_hex=image[a:b].hex()) for a, b, u in parts]))
    leaves = []
    for a, b in ((0xE28870, 0xE28896), (0xCCFB00, 0xCCFB07),
                 (0x845AE0, 0x845B08), (0x6D2430, 0x6D2458), (0x6D2760, 0x6D2788)):
        code = list(native.md.disasm(image[a:b], BASE + a))
        if not code or code[-1].address + code[-1].size != BASE + b:
            raise ValueError('Complete original leaf/dispatch extent differs')
        path = asm / f'{a:08X}.asm'
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in code) + '\n', encoding='utf8')
        leaves.append(dict(rva=hex(a), end_rva=hex(b), path=str(path), sha256=sha(path.read_bytes()),
                           raw_hex=image[a:b].hex(), source_sha256=sha(image[a:b])))

    preset = records['8080601C']
    m = int(preset['metadata_rva'], 16)
    streams = []
    for offset in (0x38, 0x40):
        relative = struct.unpack_from('<q', image, m + offset)[0]
        start = m + offset + relative
        streams.append(dict(pointer_offset=hex(offset), relative=relative, target_rva=hex(start),
            first96_raw_hex=image[start:start + 96].hex(),
            direct_rip_references_in_recovered_first_text=native.rip_references(start)))
    inputs = [lock_path, prior_path, checkpoint_path]
    dependencies = [_project_path(Path(__file__)), _project_path(PROJECT / 'tools/weapon_pipeline/divinity_current_native_index.py'),
                    _project_path(PROJECT / 'tools/weapon_pipeline/current_native_schema_index.py'),
                    _project_path(PROJECT / 'tools/destiny_skill_assets/latest/probe_current_native_schemas.py')]
    result = dict(status='PASS_static_consumer_chain_only', analysis_tool_sha256=file_sha(_project_path(Path(__file__))),
        current_image=dict(path=str(IMAGE), sha256=IMAGE_SHA, bytes=len(image), partial_bootstrap=True,
                           protected_later_code_and_initialization_incomplete=True),
        executable_sha256=EXE_SHA, executable_version=lock['exe_version'],
        evidence_inputs=[dict(path=str(p), sha256=file_sha(p)) for p in inputs],
        dependencies=[dict(path=str(p), sha256=file_sha(p)) for p in dependencies], source_files=raw_paths,
        current_compiler_schemas=records, asserted_instructions=assertions, functions=functions,
        asm_artifacts=[dict(path=r['path'], sha256=r['sha256']) for r in functions + leaves],
        complete_leaf_and_veneer_exports=leaves, typed_resource_queries=typed_queries,
        owned_bind_method=bind_row,
        wrapper_offset_accounting=dict(serialized_callback_offset=192, original_source_relative_pointer=24,
            original_wrapper_add=168, equality='168+24=192', source='80C2FEB3',
            same_wrapper_does_not_establish_selected_interface=True),
        named_manager_destinations={name: manager_fields[name] for name in (
            'ability_component_blocks', 'ability_tag_references', 'base_ability_interfaces', 'active_ability_interfaces')},
        native_input_consumers=dict(input_reference_formula='incoming_r8+0x1470+index*0x98', count=12,
            reference_bytes=16, reference_copy_leaf='0xE28870',
            tag_destination_formula='manager+0x60+index*16', tag_store_rva='0xB0A96D',
            component_handle_destination_formula='manager+0x30+index*4', handle_store_rva='0xB0A95E',
            base_interface_query=dict(schema='80802E60', call_rva='0xB0A942', output_formula='manager+0x120+index*40'),
            conditional_active_copy=dict(source_bytes=40, destination_formula='manager+0x300+index*48',
                                         reference_handle_fields_translated=True),
            per_slot_dispatch=dict(call_rva='0xB0AD3F', wrapper_rva='0x6D2760', wrapper_add=504,
                original_input_argument_formula='incoming_r8+0x1470+index*0x98',
                other_argument_formula='incoming_rdx+0x1470+index*0x98',
                selected_interface_metadata_or_callback_verified=False),
            queried_interface_registry=matching[0],
            native_method_names_not_admitted=True,
            successful_runtime_query_or_component_creation_verified=False),
        bounded_provider_extension=dict(actual_direct_call='0x17EDC08 -> 0x7B6510',
            original_input_flow='17EDA50 incoming rdx -> rdi -> 7B6510 r8 -> rsi -> 845AE0 r8',
            provider_native_type_verified=False, wrapper_interface_at_object_0x88_verified=False,
            wrapper_promoted_to_bind_base_abilities=False),
        preset_stream_refusal=dict(schema='8080601C', declared_value_size=1740, streams=streams,
            interpreted=False, reason='Indirect metadata+38/+40 shared streams; no direct recovered text RIP consumers. No admitted original interpreter or field semantics.'),
        rejected_or_unconfirmed=[
            'The supplied r8 record is native input, not the 109-row authored configuration or the 1740-byte preset.',
            'No original writer/provider connects a concrete selected skill or the109 configuration rows to r8.',
            'The7B6510 wrapper input has an actual caller but its interface type and input source schema remain unbound.',
            '6D2760 dispatch slot arithmetic and abstract signature do not reveal the selected source accessor or callback.',
            'Source type checks808090DF/80809AD8 do not identify an individual ability or action.',
            'No claim that bounded recovered first text includes all protected/uninitialized consumers.',
        ],
        confirmed=dict(native_input_reference_to_named_tag_slot_verified=True,
            typed_component_query_to_named_base_slot_verified=True,
            conditional_base_to_active_interface_copy_verified=True,
            native_per_slot_input_dispatch_verified=True, bounded_wrapper_argument_provider_verified=True,
            concrete_bind_base_input_type_verified=False, authored_configuration_to_manager_verified=False,
            selected_interface_metadata_or_callback_verified=False, skill_binding_verified=False,
            skill_bindings_confirmed=0, animation_binding_verified=False, original_events_verified=False,
            runtime_cache_populated=False, original_callbacks_executed=False, vm_executed=False,
            game_executed=False, host_dll_loading=False, live_process_read=False))
    destination = out / 'current_ability_bind_followup_probe.json'
    destination.write_text(json.dumps(result, indent=2) + '\n', encoding='utf8')
    print('CURRENT_ABILITY_BIND_FOLLOWUP_OK', len(assertions), 'instructions;', len(records),
          'schemas; input->manager slot->80802E60 consumer; actual skill bindings0')


if __name__ == '__main__':
    main()
