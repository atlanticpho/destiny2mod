"""Reproduce the bounded current control-rig getter registration evidence.

Reads only the locked current image, source lock and control-rig report. It
does not execute the VM/game, initialize caches, or infer a typed runtime
object from a compatible layout. Getter registration and actual caller object
identity remain separate conclusions.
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

import capstone
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields


IMAGE = _project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin')
EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
LOCK_SHA = 'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff'
RIG_REPORT_SHA = 'e6f57f3c8febd144fadea612ea9a616e030819cccaf61e0376a340da745f6e17'
RIG_TOOL_SHA = '492e3bf1160b2887d385e99bfbec8528f04555990e22cf753a7ccabdae6cb55f'
REGISTRATION_BOUNDS = (0x1A9FFEC, 0x1AA0051)
POINTER_SCAN_BOUNDS = (0x215C000, 0x276A000)
EXPLICIT_LEAVES = {0x3EA360: 0x3EA3BF, 0x251120: 0x251174}
EXPECTED = {
    0x1AA0003: 'mov rax, qword ptr [rip + 0xff8c9e]',
    0x1AA001A: 'mov ecx, dword ptr [rax]',
    0x1AA001C: 'lea rax, [rip + 0x8ff26d]',
    0x1AA0023: 'mov qword ptr [rip + 0x2445b86], rax',
    0x1AA0031: 'mov dword ptr [rip + 0x2445b71], ecx',
    0x1AA0037: 'mov dword ptr [rip + 0x2445b77], 0x22',
    0x3EA360: 'mov r8d, dword ptr [rcx + 0xa18]',
    0x3EA370: 'mov rdx, qword ptr [r9 + 0xa20]',
    0x3EA394: 'mov rax, qword ptr [rip + 0x2c2f265]',
    0x251120: 'mov r9d, dword ptr [rcx]',
    0x251147: 'mov rax, qword ptr [rip + 0x2dc84b2]',
    0x251155: 'mov rax, qword ptr [r10 + 8]',
    0xD80FA0: 'mov eax, edx', 0xD80FA5: 'and edx, 0x1fff',
    0xD80FC2: 'mov rax, qword ptr [rip + 0x2298637]',
    0xD80FD0: 'imul edx, dword ptr [r8 + 0x30]',
    0xD80FD5: 'movsxd rax, dword ptr [r8 + 0x34]',
    0xD80FD9: 'mov ebx, edx',
    0xD80FDB: 'add rbx, qword ptr [r8 + 8]',
    0xD80FDF: 'and rax, qword ptr [rbx + 8]',
    0xD80FE3: 'sub rbx, rax',
    0xD8111C: 'mov rcx, rbx', 0xD8112F: 'call 0x1403ea360',
    0xD81134: 'mov rcx, rax', 0xD81137: 'call 0x140251120',
    0xD8113C: 'mov r14, rax', 0xD81318: 'mov rdx, r14',
    0xD81326: 'call 0x140dcb110',
}


def sha(data):
    return hashlib.sha256(data).hexdigest()


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def record(ins):
    return dict(rva=f'{ins.address - BASE:08X}', raw_hex=bytes(ins.bytes).hex(),
                instruction=ins.mnemonic + ' ' + ins.op_str)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    out = args.out.resolve()
    for name, digest in (('source_lock_extended.json', LOCK_SHA), ('current_control_rig_probe.json', RIG_REPORT_SHA)):
        if sha((out / name).read_bytes()) != digest:
            raise ValueError('Frozen current getter input fingerprint differs: ' + name)
    lock = read(out / 'source_lock_extended.json')
    rig = read(out / 'current_control_rig_probe.json')
    if lock['exe_sha256'] != EXE_SHA or rig['analysis_tool_sha256'] != RIG_TOOL_SHA:
        raise ValueError('Current executable/rig-tool association differs')
    rig_tool = _project_path(PROJECT / 'tools/destiny_skill_assets/latest/probe_current_control_rig.py')
    if sha(rig_tool.read_bytes()) != RIG_TOOL_SHA:
        raise ValueError('Frozen rig static tool differs')
    native = CurrentNativeIndex(IMAGE)
    if native.sha256 != rig['current_image']['sha256']:
        raise ValueError('Current image differs from rig report')
    schemas = CurrentSchemaIndex(native)
    groups = registrations(native, *REGISTRATION_BOUNDS)
    group = [g for g in groups if g['descriptor'] == '0x143ede2a0']
    if len(group) != 1:
        raise ValueError('Current getter registration owner is absent or ambiguous')
    group = group[0]
    if group['table'] != '0x14239f290' or group['registry_record'] != '0x143ee5ba8' or len(group['methods']) != 34:
        raise ValueError('Current getter method table/count/registry differs')
    methods = [m for m in group['methods'] if m['callback'] == '0x1403ea360']
    if [(m['ordinal'], m['signature'], m['raw_flags'], m['entry_rva']) for m in methods] != [
        (32, '12F76705', [0, 1], '0x239f490'), (33, '12F76705', [0, 1], '0x239f4a0')]:
        raise ValueError('Current getter callback/signature/ordinal evidence differs')
    for method in methods:
        at = int(method['entry_rva'], 16)
        method['raw_record_hex'] = native.image[at:at + 16].hex()
    source_schema = schemas.schema('808028B1')
    if (source_schema['name_hash'] != '817836E7' or source_schema['metadata_rva'] != '0x458d070'
            or source_schema['declared_value_size'] != 3264 or len(source_schema['native_identities']) != 1):
        raise ValueError('Current getter source declaration identity differs')
    identity = source_schema['native_identities'][0]
    if identity['descriptor'] != group['descriptor'] or identity['identity_row_rva'] != '0x239d3c0':
        raise ValueError('Current getter descriptor-to-source identity join differs')
    identity_rva = int(identity['identity_row_rva'], 16)
    if struct.unpack_from('<QII', native.image, identity_rva) != (BASE + 0x3EDE2A0, 0x817836E7, 0):
        raise ValueError('Current immutable identity raw row differs')
    records = {}
    for tag in ('808028B1', '80809A9E', '8080BB25'):
        row = schemas.schema(tag)
        row['declared_properties'] = declared_fields(schemas, row)
        at = int(row['metadata_rva'], 16)
        row['metadata_raw_hex'] = native.image[at:at + row['metadata_size']].hex()
        if sha(bytes.fromhex(row['metadata_raw_hex'])) != row['metadata_sha256']:
            raise ValueError('Current schema metadata bytes differ')
        records[tag] = row
    nested = [f for f in records['808028B1']['declared_properties']['fields'] if f['byte_offset'] == 0x9E0]
    if len(nested) != 1 or nested[0]['type_handle'] != '80809A9E':
        raise ValueError('Current nested member declaration differs')
    if records['80809A9E']['header_type'] != '8080BB25' or records['80809A9E']['declared_value_size'] != 80:
        raise ValueError('Current one-level nested base/size differs')
    if records['80809A9E']['declared_properties']['fields'] or records['8080BB25']['declared_properties']['fields']:
        raise ValueError('Nested resource declaration assumption requires renewed review')
    windows, by_rva, function_records = {}, {}, []
    for function in (0x1A9FFA0, 0xD80F70, *EXPLICIT_LEAVES):
        if function in EXPLICIT_LEAVES:
            parts = [(function, EXPLICIT_LEAVES[function], None)]
        else:
            entry = native.entry(function)
            if entry is None or native.owners[entry[0]] != function:
                raise ValueError('Current getter/caller unwind owner differs')
            parts = native.groups[function]
        instructions = []
        for a, b, unwind in parts:
            decoded = list(native.md.disasm(native.image[a:b], BASE + a))
            instructions.extend(decoded)
            by_rva.update((i.address - BASE, i) for i in decoded)
        windows[function] = instructions
        function_records.append(dict(rva=f'{function:08X}', explicit_leaf_bounds=function in EXPLICIT_LEAVES,
            parts=[dict(start=f'{a:08X}', end=f'{b:08X}', unwind_rva=f'{u:08X}' if u else None,
                        sha256=sha(native.image[a:b])) for a, b, u in parts]))
    assertions = []
    for rva, text in EXPECTED.items():
        ins = by_rva.get(rva)
        if ins is None or ins.mnemonic + ' ' + ins.op_str != text:
            raise ValueError(f'Current getter/caller instruction differs: {rva:X}')
        assertions.append(record(ins))
    hits, at = [], POINTER_SCAN_BOUNDS[0]
    while True:
        at = native.image.find(struct.pack('<Q', BASE + 0xD80F70), at, POINTER_SCAN_BOUNDS[1])
        if at < 0:
            break
        hits.append(f'{at:08X}')
        at += 1
    owner_has_caller = any(m['callback'] == '0x140d80f70' for m in group['methods'])
    if owner_has_caller or hits:
        raise ValueError('Previously absent bounded caller callback registration changed')
    descriptor_pointer = struct.unpack_from('<Q', native.image, 0x2A98CA8)[0]
    if descriptor_pointer != BASE + 0x3EDE2A0:
        raise ValueError('Current initializer static descriptor pointer differs')
    if native.image[0x3019600:0x3019608] != bytes(8):
        raise ValueError('Current snapshot dynamic resource cache assumption changed')
    asm_dir = out / 'current_rig_getter_static'
    asm_dir.mkdir(exist_ok=True)
    artifacts = []
    for name, functions in (('registration_and_getters', (0x1A9FFA0, *EXPLICIT_LEAVES)), ('caller', (0xD80F70,))):
        lines = ['; Current image SHA256 ' + native.sha256, '; Static evidence only. No VM/game/cache initialization.']
        for function in functions:
            lines.append(f'; owner/explicit leaf RVA {function:08X}')
            for ins in windows[function]:
                if function == 0x1A9FFA0 and not REGISTRATION_BOUNDS[0] <= ins.address - BASE < REGISTRATION_BOUNDS[1]:
                    continue
                lines.append(f'{ins.address - BASE:08X}: {bytes(ins.bytes).hex():24} {ins.mnemonic} {ins.op_str}')
        path = asm_dir / (name + '.asm')
        path.write_text('\n'.join(lines) + '\n', encoding='utf-8')
        artifacts.append(dict(path=path.relative_to(out).as_posix(), sha256=sha(path.read_bytes())))
    dependencies = ('tools/weapon_pipeline/divinity_current_native_index.py', 'tools/weapon_pipeline/current_native_schema_index.py',
                    'tools/destiny_skill_assets/latest/probe_current_native_schemas.py', 'tools/destiny_skill_assets/latest/trace_player.py')
    report = dict(schema_version=1, status='current_getter_registered_source_owner_verified_runtime_rig_bridge_unverified',
        analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),
        evidence_inputs={name: sha((out / name).read_bytes()) for name in ('source_lock_extended.json', 'current_control_rig_probe.json')},
        dependency_sha256={name: sha((_project_path(PROJECT / name)).read_bytes()) for name in dependencies},
        current_image=dict(path=IMAGE.relative_to(PROJECT).as_posix(), sha256=native.sha256, bytes=len(native.image),
            base=f'{BASE:X}', partial_offline_bootstrap=True), executable_sha256=EXE_SHA, executable_version=lock['exe_version'],
        functions=function_records, asserted_instructions=assertions, capstone_version=capstone.__version__,
        getter_registration=dict(initializer_owner_rva='01A9FFA0',
            initializer_block_rva_bounds=[f'{r:08X}' for r in REGISTRATION_BOUNDS], registry=group, matched_methods=methods,
            static_descriptor_pointer_rva='02A98CA8', static_descriptor_pointer_raw_hex=native.image[0x2A98CA8:0x2A98CB0].hex(),
            immutable_identity_row=identity, immutable_identity_row_raw_hex=native.image[identity_rva:identity_rva + 16].hex()),
        current_compiler_schemas=records,
        conditional_layout=dict(source_owner='808028B1', member_offset=0x9E0, member_type='80809A9E', member_size=80,
            getter_fields=[dict(object_offset=0xA18, nested_offset=0x38, read_size=4), dict(object_offset=0xA20, nested_offset=0x40, read_size=8)],
            declared_resource_return_type_verified=False, note='Offset containment is not a typed resource declaration or proof of actual caller type.'),
        caller=dict(owner_rva='00D80F70', registered_among_getter_owner_methods=owner_has_caller,
            immutable_direct_callback_pointer_scan_rva_bounds=[f'{r:08X}' for r in POINTER_SCAN_BOUNDS],
            immutable_direct_callback_pointer_hits=hits,
            actual_getter_rcx_flow='EntryEDX is decoded through current cache records intoRBX; D80FDB adds cache-record+8, D80FDF/FE3 apply object+8/cache-record+34 adjustment. D8111C copiesRBX toRCX directly before3EA360. EntryRCX is not retained as thisRBX.',
            downstream='D81134 moves getter output toRCX for251120; D8113C retains output inR14; D81318 passesR14 asDCB110 argument2.',
            same_entry_this_as_getter_input_verified=False, actual_rbx_type_verified=False,
            dynamic_resource_cache_rva='03019600', dynamic_resource_cache_raw_hex=native.image[0x3019600:0x3019608].hex(),
            note='No callback pointer in the bounded immutable range does not prove that no runtime registration exists elsewhere.'),
        source_rig_baseline={key: rig['source_rig'][key] for key in ('hash', 'class_id', 'sha256', 'payload_class', 'payload_offset')},
        asm_artifacts=artifacts,
        rejected_or_unconfirmed=[
            'The current registered owner of3EA360 is808028B1; actualRBX resolved byD80F70 from its entryEDX remains untyped because the dynamic cache is empty.',
            'Nested80809A9E and its one-level base8080BB25 have no declared members. Getter+A18/A20 cannot be upgraded to a declared typed resource field.',
            '251120 is a generic resource-cache resolver without a current source-type comparison. Its return type80808B5F and actual80C3AC72 association remain unverified.',
            'No source-to-runtime rig bridge, animation channel bridge, control/root pose solve, skill binding or retarget result follows from this static registration evidence.',
        ],
        confirmed=dict(current_image_identity_verified=True, current_getter_registration_verified=True,
            current_getter_registered_source_owner_verified=True, current_getter_methods_32_33_verified=True,
            current_getter_owner_declaration_join_verified=True, current_caller_register_flow_verified=True,
            current_caller_object_type_verified=False, current_getter_return_type_B5F_verified=False,
            current_runtime_input_type_bridge_verified=False, source_rig_runtime_binding_verified=False,
            animation_channel_mapping_verified=False, control_pose_solver_verified=False, pose_solver=False,
            original_decoder_equivalence_verified=False, skill_binding_verified=False,
            first_person_retarget_verified=False, third_person_retarget_verified=False,
            native_vm_executed=False, host_game_execution=False, host_dll_loading=False,
            old_backend_executed=False, dynamic_cache_fabricated=False, raw_skill_animation_exports=0))
    (out / 'current_rig_getter_probe.json').write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print('current getter registered owner808028B1; methods32/33;', len(assertions), 'instruction assertions; actual caller/B5F/solver false')


if __name__ == '__main__':
    main()
