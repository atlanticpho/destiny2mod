"""Bounded static current-build control-rig call/data-flow evidence.

Uses the hash-frozen 245048 recovery image, never an old backend or native VM.
Exact instructions, chained unwind parts, current compiler declarations and
source bytes are retained separately. A matching layout does not establish the
typed runtime argument, the animation stream mapping or a working pose solver.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
import sys

PROJECT = _project_path(Path(__file__)).resolve().parents[3]
for directory in (_project_path(PROJECT / 'build/weapon-tools/python'), _project_path(PROJECT / 'tools/weapon_pipeline')):
    sys.path.insert(0, str(directory))

from audit_bow_scalar_writer_dispatch_current import direct_calls
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex
from probe_current_native_schemas import declared_fields
from trace_action_graph import typed
from trace_player import resource


IMAGE = _project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin')
EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
RIG_SHA = '16bd0c418d04074380d6dfe59e6f1bfcabe6a60067eea5cbe7683e5666721048'
FUNCTIONS = (0xDC9D80, 0xDCB110, 0xD80F70, 0x16E2950, 0x1752960, 0x1753090, 0x1753910)
JUMP_TABLES = {
    0x1752960: (0x175306C, (0x17529BD, 0x17529E1, 0x1752AD2, 0x17529BD, 0x1752AE1, 0x1752B63, 0x1752C33)),
    0x1753090: (0x17538E8, (0x1753168, 0x175318E, 0x17534A2, 0x1753168, 0x17534B5, 0x175367E, 0x17537EE)),
    0x1753910: (0x1753E8C, (0x1753C6F, 0x1753A08, 0x1753C61, 0x1753C6F, 0x1753C8F, 0x1753DEE, 0x17539CE)),
}
# These assertions are current bytes decoded at admitted instruction starts.
# They make the manual data-flow interpretation reviewable and fail on drift.
EXPECTED = {
    0xDC9DC2: 'mov rsi, rcx',
    0xDC9DDA: 'cmp dword ptr [rcx + 0x10], r15d',
    0xDC9E43: 'imul rdi, rax, 0x34',
    0xDC9E47: 'add rdi, qword ptr [rsi + 0x18]',
    0xDC9E4B: 'movsx r8, word ptr [rdi + 0x2c]',
    0xDC9E62: 'movups xmm4, xmmword ptr [r12]',
    0xDC9E6A: 'movups xmm0, xmmword ptr [r12 + 0x10]',
    0xDC9E73: 'movsx ecx, byte ptr [rdi + 0x30]',
    0xDC9E85: 'shl rbx, 5',
    0xDC9E89: 'add rbx, r14',
    0xDC9F0F: 'lea r9, [rdi + 0x18]',
    0xDC9F1D: 'mov qword ptr [rsp + 0x28], r14',
    0xDC9F26: 'call 0x141753910',
    0xDC9F37: 'lea r9, [rdi + 4]',
    0xDC9F45: 'mov qword ptr [rsp + 0x28], r14',
    0xDC9F4E: 'call 0x141752960',
    0xDCA014: 'lea r9, [rdi + 4]',
    0xDCA022: 'mov qword ptr [rsp + 0x28], r14',
    0xDCA02B: 'call 0x141753090',
    0xDCA126: 'movups xmmword ptr [rbx], xmm3',
    0xDCA131: 'cmp byte ptr [rdi + 0x31], 1',
    0xDCA147: 'movsx rdx, word ptr [rdi + 0x2e]',
    0xDCA150: 'mov rax, qword ptr [rsi + 0x38]',
    0xDCA157: 'shl r9, 5',
    0xDCA163: 'movups xmm1, xmmword ptr [r9 + r14]',
    0xDCA92D: 'add r12, 0x20',
    0xDCA931: 'cmp r15d, dword ptr [rsi + 0x10]',
    0xDCB13E: 'movsxd r9, dword ptr [rdx + 0xb8]',
    0xDCB145: 'mov rsi, rcx',
    0xDCB156: 'mov rax, qword ptr [rdx + 0xc0]',
    0xDCB162: 'lea r8, [rdx + 0xd0]',
    0xDCB169: 'add r8, rax',
    0xDCB171: 'mov qword ptr [rbp - 0x49], r8',
    0xDCB175: 'mov qword ptr [rbp - 0x51], r9',
    0xDCB179: 'movups xmm0, xmmword ptr [rbp - 0x51]',
    0xDCB17D: 'movups xmmword ptr [rsi + 0x10], xmm0',
    0xDCB18B: 'mov rax, qword ptr [rdx + 0xd0]',
    0xDCB197: 'lea rcx, [rdx + 0xe0]',
    0xDCB19E: 'add rcx, rax',
    0xDCB1A1: 'movsxd rax, dword ptr [rdx + 0xc8]',
    0xDCB1B7: 'movups xmmword ptr [rsi + 0x20], xmm0',
    0xD81137: 'call 0x140251120',
    0xD8113C: 'mov r14, rax',
    0xD812D2: 'lea rcx, [rbp - 0x20]',
    0xD81318: 'mov rdx, r14',
    0xD81326: 'call 0x140dcb110',
    0xD8133A: 'lea rcx, [rbp - 0x20]',
    0xD81383: 'lea rax, [rbp + 0xaa0]',
    0xD81395: 'mov qword ptr [rsp + 0x20], rax',
    0xD8139A: 'call 0x140dc9d80',
    0x16E2B79: 'lea rcx, [r14 + 0x10]',
    0x16E2BA5: 'call 0x140dc9d80',
    0x175298C: 'mov r11, rdx',
    0x1752996: 'mov r10, rcx',
    0x175299C: 'movsx rax, byte ptr [r9 + 4]',
    0x17529BD: 'movsx rax, word ptr [r9]',
    0x17529CD: 'mov rax, qword ptr [rbp + 0x77]',
    0x17529D1: 'shl rcx, 5',
    0x17529D5: 'movups xmm0, xmmword ptr [rcx + rax]',
    0x17529D9: 'movups xmmword ptr [rbx], xmm0',
    0x17529F5: 'mov rdx, qword ptr [r10 + 0x38]',
    0x1752AD6: 'movups xmm0, xmmword ptr [rax]',
    0x1753123: 'movsx rax, byte ptr [r9 + 4]',
    0x1753168: 'movsx rax, word ptr [r9]',
    0x1753179: 'movups xmm0, xmmword ptr [rax + rsi]',
    0x1753985: 'movsx eax, byte ptr [r9 + 4]',
    0x1753C6F: 'movsx rax, word ptr [r9]',
    0x1753C7C: 'shl rax, 5',
    0x1753C80: 'movups xmm0, xmmword ptr [rax + rdx + 0x10]',
    0x1753C85: 'movdqu xmmword ptr [r10], xmm0',
}


def sha(data):
    return hashlib.sha256(data).hexdigest()


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def ins_record(ins):
    return dict(rva=f'{ins.address - BASE:08X}', raw_hex=bytes(ins.bytes).hex(),
                instruction=ins.mnemonic + ' ' + ins.op_str)


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    args = p.parse_args()
    out = args.out.resolve()
    lock = read(out / 'source_lock_extended.json')
    if lock['exe_sha256'] != EXE_SHA:
        raise ValueError('Current source lock executable identity differs')
    native = CurrentNativeIndex(IMAGE)  # Retain its strict default image SHA.
    schemas = CurrentSchemaIndex(native)
    checkpoint = read(IMAGE.parent / 'bootstrap/checkpoint.json')
    if checkpoint['executable_sha256'] != EXE_SHA or checkpoint['image_sha256'] != native.sha256:
        raise ValueError('Current checkpoint executable/image association differs')

    by_rva, functions = {}, []
    for function in FUNCTIONS:
        entry = native.entry(function)
        if entry is None or native.owners[entry[0]] != function:
            raise ValueError(f'Current function unwind owner differs: {function:X}')
        parts = native.groups[function]
        instructions = []
        for start, end, unwind in parts:
            part = list(native.md.disasm(native.image[start:end], BASE + start))
            instructions.extend(part)
            by_rva.update((ins.address - BASE, ins) for ins in part)
        functions.append(dict(owner_rva=f'{function:08X}',
            unwind_parts=[dict(start_rva=f'{a:08X}', end_rva=f'{b:08X}',
                unwind_rva=f'{c:08X}', bytes_sha256=sha(native.image[a:b])) for a, b, c in parts],
            instruction_count=len(instructions),
            linear_unwind_disassembly_includes_possible_tail_jump_table_data=True,
            note='Admitted evidence sites below are individually asserted instructions; full linear listing is not a recovered control-flow graph.'))
    admitted = []
    for rva, expected in EXPECTED.items():
        ins = by_rva.get(rva)
        if ins is None or ins.mnemonic + ' ' + ins.op_str != expected:
            raise ValueError(f'Current instruction changed at {rva:X}: {ins}')
        admitted.append(ins_record(ins))

    dispatches = []
    for function, (table, expected) in JUMP_TABLES.items():
        actual = struct.unpack_from('<7I', native.image, table)
        if actual != expected:
            raise ValueError('Current control reference helper dispatch changed')
        if any(target not in by_rva for target in actual):
            raise ValueError('Dispatch target is not an admitted instruction start')
        dispatches.append(dict(helper_rva=f'{function:08X}', table_rva=f'{table:08X}',
            table_raw_hex=native.image[table:table + 28].hex(),
            cases=[dict(kind_raw=i, target_rva=f'{target:08X}') for i, target in enumerate(actual)],
            native_vm_executed=False))

    source_path = out / 'raw/80C3AC72.bin'
    source = source_path.read_bytes()
    if sha(source) != RIG_SHA:
        raise ValueError('Current rig raw digest differs')
    payload = resource(source, 24)
    if payload is None or payload[0] != 0x80808B5F:
        raise ValueError('Current rig resource-pointer class differs')
    origin = payload[1]
    descriptor_offsets = typed(source, origin + 0xB8, 52, 0x80808C56)
    bind_offsets = typed(source, origin + 0xC8, 32, 0x80809F4F)
    if len(descriptor_offsets) != 72 or len(bind_offsets) != 72:
        raise ValueError('Current source descriptor/transform table extent differs')
    db = sqlite3.connect((out / 'package_index.sqlite3').as_uri() + '?mode=ro', uri=True)
    entries = db.execute('SELECT class,size,package,entry_index,package_id,patch FROM entries WHERE hash=?',
                         (0x80C3AC72,)).fetchall()
    db.close()
    if len(entries) != 1 or entries[0][1] != len(source):
        raise ValueError('Current source package entry provenance differs')
    cls, size, package, entry_index, package_id, patch = entries[0]
    rig_probe = read(out / 'rig_mapping_probe.json')
    rig_probe_inputs = {k.replace('\\', '/'): v for k, v in rig_probe['evidence_inputs'].items()}
    if rig_probe_inputs.get('raw/80C3AC72.bin') != RIG_SHA:
        raise ValueError('Existing reciprocal/name/parent evidence has a different source')
    source_rows = []
    for index, off in enumerate(descriptor_offsets):
        rotation = struct.unpack_from('<hhbb', source, off + 4)
        translation = struct.unpack_from('<hhbb', source, off + 0x18)
        target, conditional, mode, flag = struct.unpack_from('<hhbb', source, off + 0x2C)
        source_rows.append(dict(descriptor_index=index, source_offset=off,
            raw_52_bytes=source[off:off + 52].hex(),
            rotation_subrecord=dict(offset=4, first_reference_i16=rotation[0],
                second_reference_i16=rotation[1], kind_raw_i8=rotation[2], auxiliary_i8=rotation[3]),
            translation_subrecord=dict(offset=24, first_reference_i16=translation[0],
                second_reference_i16=translation[1], kind_raw_i8=translation[2], auxiliary_i8=translation[3]),
            target_i16_at_2C=target, conditional_reference_i16_at_2E=conditional,
            mode_raw_i8_at_30=mode, condition_raw_i8_at_31=flag,
            semantic_binding_to_runtime_argument_verified=False))
    schema_records = {}
    for tag in ('80808BE0', '80808B1F', '80808B5F', '80808C56', '80809F4F', '808025F8'):
        row = schemas.schema(tag)
        row['declared_properties'] = declared_fields(schemas, row)
        identities = []
        for identity in row['native_identities']:
            descriptor = int(identity['descriptor'], 16) - BASE
            identities.append(dict(**identity, descriptor_first_32_bytes_hex=native.image[descriptor:descriptor + 32].hex(),
                code_rip_references=native.rip_references(descriptor),
                code_scan_rva_bounds=['00001000', '0215C000']))
        row['native_identities'] = identities
        schema_records[tag] = row
    if schema_records['80808C56']['declared_value_size'] != 52 or schema_records['80809F4F']['declared_value_size'] != 32:
        raise ValueError('Current compiler table element sizes differ')
    fields = {r['byte_offset']: r['type_handle'] for r in schema_records['80808B5F']['declared_properties']['fields']}
    if fields.get(0xB8) != '80808B61' or fields.get(0xC8) != '80809A40':
        raise ValueError('Current compiler rig table declarations differ')

    asm = out / 'current_control_rig_static'
    asm.mkdir(exist_ok=True)
    artifacts = []
    for label, owners in [('eval', (0xDC9D80,)), ('view_and_caller', (0xDCB110, 0xD80F70)),
                          ('reference_helpers', (0x1752960, 0x1753090, 0x1753910))]:
        lines = [f'; current image SHA256 {native.sha256}',
                 '; Static linear unwind listings; no VM or native callback executed.',
                 '; Tail dispatch data may be linearly disassembled; use asserted evidence sites in JSON.']
        for function in owners:
            lines.append(f'; owner RVA {function:08X}')
            for start, end, unwind in native.groups[function]:
                lines.append(f'; part RVA {start:08X}..{end:08X}, unwind {unwind:08X}')
                lines.extend(f'{i.address - BASE:08X}: {bytes(i.bytes).hex():24} {i.mnemonic} {i.op_str}'
                             for i in native.md.disasm(native.image[start:end], BASE + start))
        path = asm / (label + '.asm')
        path.write_text('\n'.join(lines) + '\n', encoding='utf-8')
        artifacts.append(dict(path=path.relative_to(out).as_posix(), sha256=sha(path.read_bytes())))

    report = dict(schema_version=1, analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),
        evidence_inputs={name: sha((out / name).read_bytes()) for name in
            ('source_lock_extended.json', 'rig_mapping_probe.json', 'raw/80C3AC72.bin')},
        status='current_static_control_rig_route_candidate_runtime_type_bridge_unverified',
        executable_sha256=EXE_SHA, executable_version=lock['exe_version'],
        current_image=dict(path=IMAGE.relative_to(PROJECT).as_posix(), sha256=native.sha256,
            bytes=len(native.image), mapped_base=f'{BASE:X}', partial_offline_bootstrap=True,
            unwind_entry_count=len(native.entries), checkpoint_provenance_checked=True),
        source_rig=dict(hash='80C3AC72', class_id=f'{cls:08X}', sha256=RIG_SHA, bytes=size,
            package=package, entry_index=entry_index, package_id=package_id, patch=patch,
            payload_pointer_offset=24, payload_class='80808B5F', payload_offset=origin,
            descriptor_table_header=origin + 0xB8, descriptor_element_class='80808C56', descriptor_stride=52,
            transform_table_header=origin + 0xC8, transform_element_class='80809F4F', transform_stride=32,
            source_rows=source_rows, prior_rig_mapping_probe_sha256=sha((out / 'rig_mapping_probe.json').read_bytes())),
        functions=functions, asserted_instructions=admitted, helper_kind_dispatches=dispatches,
        validated_direct_calls=direct_calls(native, list(FUNCTIONS)), current_compiler_schemas=schema_records,
        static_data_flow=[
            dict(chain='D80F70 -> 251120 -> DCB110 -> DC9D80',
                evidence_sites=['00D81137', '00D8113C', '00D812D2', '00D81318', '00D81326', '00D8133A', '00D8139A'],
                finding='The return of 251120 is retained in r14 and passed as DCB110 argument2; DCB110 argument1 and DC9D80 argument1 use the identical caller stack address rbp-20.',
                argument_alias_data_flow_confirmed=True, input_object_current_type_identity_confirmed=False),
            dict(chain='DCB110 input object -> runtime view -> DC9D80 descriptor iteration',
                evidence_sites=['00DCB13E', '00DCB156', '00DCB162', '00DCB169', '00DCB171', '00DCB175', '00DCB179', '00DCB17D', '00DC9E43', '00DC9E47'],
                finding='DCB110 copies signed count at input+B8 and nonzero relative pointer input+D0+[input+C0] into runtime view+10/+18. DC9D80 traverses that view with stride52. This exactly matches the source table header pointer formula, conditionally on the unproved source/runtime type bridge.',
                array_alias_data_flow_confirmed=True, typed_source_bridge_confirmed=False),
            dict(chain='DCB110 input+C8/+D0 -> runtime view+20/+28',
                evidence_sites=['00DCB18B', '00DCB197', '00DCB19E', '00DCB1A1', '00DCB1B7'],
                finding='The second table is copied as signed count input+C8 and pointer input+E0+[input+D0]. Its actual use as a specific animation-control stream is not established.',
                array_alias_data_flow_confirmed=True, animation_stream_mapping_confirmed=False),
            dict(chain='descriptor target+2C -> 32byte output index',
                evidence_sites=['00DC9E4B', '00DC9E85', '00DC9E89', '00DCA126'],
                finding='The descriptor signed short at+2C selects a 32byte record in argument7/output table. Source reciprocal/name/parent evidence independently maps source+2C to source skeleton indices; passing that source table to this function is still conditional.',
                native_index_use_confirmed=True, source_to_native_semantic_bridge_confirmed=False),
            dict(chain='descriptor+30 mode -> reference helper(s)',
                evidence_sites=['00DC9E73', '00DC9F0F', '00DC9F26', '00DC9F37', '00DC9F4E', '00DCA014', '00DCA02B'],
                finding='Mode1 invokes translation helper1753910 with descriptor+18 and rotation helper1752960 with descriptor+4; mode0 invokes combined helper1753090 with descriptor+4. Other mode values skip these branches. Helpers inspect signed byte subrecord+4 and dispatch kinds0..6.',
                native_dispatch_confirmed=True, all_kind_mathematics_verified=False),
            dict(chain='helper kind0/3 -> indexed reference in current output table',
                evidence_sites=['00DC9F45', '017529BD', '017529CD', '017529D1', '017529D5', '017529D9', '00DC9F1D', '01753C6F', '01753C7C', '01753C80', '01753C85'],
                finding='Kind0 and3 share an entry reading signed short subrecord+0; when this reference is not-1 the helper selects argument6 records at stride32. This argument is the outer evaluator output table r14. Rotation reads the first16bytes and translation the next16bytes. Kind0 is not a constant-rotation opcode. It does not prove any inferred decoder output or raw channel index space.',
                reference_read_confirmed=True, original_decoder_equivalence_verified=False),
            dict(chain='descriptor+31 conditional -> descriptor+2E reference',
                evidence_sites=['00DCA131', '00DCA147', '00DCA150', '00DCA157', '00DCA163'],
                finding='Only when raw byte+31 equals1 does this branch index a32byte record using signed short+2E and also read runtime view+38. +2E is not proven to be the source skeleton parent; source parent equivalence was established for+04 in the separate rig probe.',
                conditional_reference_read_confirmed=True, conditional_reference_semantics_confirmed=False),
        ],
        rejected_or_unconfirmed=[
            'Do not label descriptor+2E as source skeleton parent; source+04 is the independently checked parent field.',
            'Do not label kind0 as constant; the current static helper selects a referenced output record.',
            'Do not label helper reference indices as animation-channel indices; they index the evolving output record table.',
            'No recovered current runtime typed getter/registration joins the DCB110 input object to compiler type80808B5F yet.',
            'Zero descriptor contents/no admitted RIP references in this partial image do not prove absent native implementation.',
            'No current byte evidence yet binds 80808BE0 or 808025F8 to this route, a skill, view, stage or event.',
            'Linear disassembly may include dispatch-table data in unwind extent; only asserted sites/call operands are admitted.',
            'The inferred decoder rotation-change counterexamples remain inferred outputs; this static route is not original-decoder parity.',
        ],
        next_steps=[
            'Resolve current resource/interface getter producing D80F70 r14 through current 3EA360/251120 source identity and source component declaration; retain unknown if dynamic registration is absent.',
            'Trace current 51D730 and519CA0 wrappers into51AD70; join actual codec input pointers and current80808BE0/80808B1F declared members before assigning a clip decoder.',
            'Recover actual target argument6/7 setup and initialized data bounds, then separately validate small non-game current-byte emulation before porting any equations; this probe performs no emulation.',
            'Compare current native and inferred raw controls across all codec kinds and merged group layouts, then solve the conditional control/output hierarchy and independently retarget first/third person.',
        ],
        asm_artifacts=artifacts,
        confirmed=dict(current_image_identity_verified=True, current_static_instruction_sites_verified=True,
            chained_unwind_boundaries_recorded=True, caller_stack_view_alias_verified=True,
            conditional_source_layout_correspondence_verified=True, kind0_reference_read_static_verified=True,
            current_runtime_input_type_bridge_verified=False, animation_channel_mapping_verified=False,
            rotation_default_or_override_semantics_verified=False, control_pose_solver_verified=False,
            pose_solver=False, first_person_retarget_verified=False, third_person_retarget_verified=False,
            original_decoder_equivalence_verified=False, skill_binding_verified=False,
            native_vm_executed=False, host_game_execution=False, host_dll_loading=False,
            old_backend_executed=False, raw_skill_animation_exports=0),
        note='Static current-build evidence narrows a control-rig route. It neither decodes animations nor completes the source/runtime type bridge, pose solver, skill binding, export or game verification.')
    path = out / 'current_control_rig_probe.json'
    path.write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print('current static rig', len(functions), 'functions', len(admitted), 'asserted sites;',
          'typed runtime bridge false; solver false; native VM false')


if __name__ == '__main__':
    main()
