"""Current native input-owner registration/query/write/read chain, read-only.

This follows an actual indirect-wrapper caller, not a named skill. No native
callback, VM, game or cache fixture is executed. Generic wrapper reuse is an
explicit rejection of attributing a call to bind_base_abilities by slot alone.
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

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[3]
for folder in ('build/weapon-tools/python', 'tools/weapon_pipeline'):
    sys.path.insert(0, str(_project_path(PROJECT / folder)))
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from probe_current_native_schemas import declared_fields
from probe_ability_manager import parse_named_members
from trace_player import resource

EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
IMAGE_SHA = '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'
CURRENT = _project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review')
IMAGE = CURRENT / 'current-metadata-stage2-image.bin'
BLOCK = (0x10D00EC, 0x10D1B00)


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
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    out = a.out.resolve()
    lock_path = out / 'source_lock_extended.json'
    lock = read(lock_path)
    exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
    if lock['exe_sha256'] != EXE_SHA or file_sha(exe) != EXE_SHA or file_sha(IMAGE) != IMAGE_SHA:
        raise ValueError('Current executable/image source lock changed')
    checkpoint_path = CURRENT / 'bootstrap/checkpoint.json'
    checkpoint = read(checkpoint_path)
    if checkpoint['executable_sha256'] != EXE_SHA or checkpoint['image_sha256'] != IMAGE_SHA:
        raise ValueError('Current checkpoint/executable association changed')
    native = CurrentNativeIndex(IMAGE)
    schemas = CurrentSchemaIndex(native)
    image = native.image
    records = {}
    for tag in ('80805F8D', '80809A9E', '80808636'):
        row = schemas.schema(tag)
        at = int(row['metadata_rva'], 16)
        records[tag] = dict(**row, raw_metadata_hex=image[at:at + row['metadata_size']].hex(),
                            declared_fields=declared_fields(schemas, row))
    owner = records['80805F8D']
    if (owner['metadata_rva'], owner['declared_value_size'], owner['name_hash']) != ('0x472f118', 160, '07845E96'):
        raise ValueError('Current callback source owner changed')
    identities = owner['native_identities']
    if len(identities) != 1 or identities[0]['descriptor'] != '0x143e872a0':
        raise ValueError('Current callback native owner identity ambiguous/changed')
    groups = registrations(native, *BLOCK)
    regs = [r for r in groups if r['descriptor'] == identities[0]['descriptor']]
    if len(regs) != 1:
        raise ValueError('Current callback original registry join ambiguous')
    registry = regs[0]
    method = registry['methods'][4]
    if (registry['table'], len(registry['methods']), method['entry_rva'], method['callback'], method['signature']) != (
            '0x142357d10', 6, '0x2357d50', '0x140fdf910', 'BBADD904'):
        raise ValueError('Current callback original method table changed')
    metadata = int(owner['metadata_rva'], 16)
    method_head = metadata + 0x30 + struct.unpack_from('<q', image, metadata + 0x30)[0]
    if (struct.unpack_from('<I', image, method_head - 4)[0] != 0x8080010D
            or struct.unpack_from('<Q', image, method_head)[0] != 6):
        raise ValueError('Current source declaration method count changed')
    slot = owner['declared_fields']['fields']
    if [(x['name_hash'], x['type_handle'], x['byte_offset']) for x in slot] != [('918E2747', '80809A9E', 0x50)]:
        raise ValueError('Current owner declared input slot changed')
    if records['80809A9E']['declared_value_size'] != 80 or 0x50 + 80 != owner['declared_value_size']:
        raise ValueError('Current owner slot extent changed')
    required = records['80808636']['native_identities']
    if (len(required) != 1 or required[0]['descriptor'] != '0x1432dc910'
            or struct.unpack_from('<Q', image, 0x2879F78)[0] != 0x1432DC910
            or registry['methods'][3]['callback'] != '0x14171fcd0'):
        raise ValueError('Current initializer queried interface identity changed')
    if struct.unpack_from('<Q', image, 0x3019600)[0] != 0:
        raise ValueError('Partial image cache boundary changed; probe refuses live-cache interpretation')

    asserted = []
    for rva, expected in (
        (0x10D02F0, 'mov dword ptr [rip + 0x2dbe8b2], ecx'),
        (0x10D02F6, 'mov dword ptr [rip + 0x2dbe8b8], 6'),
        (0x10D0300, 'lea rax, [rip + 0x1287a09]'),
        (0x10D0307, 'mov qword ptr [rip + 0x2dbe8a2], rax'),
        (0x171FCE5, 'mov rax, qword ptr [rip + 0x115a28c]'),
        (0x171FCFC, 'mov edx, dword ptr [rax]'), (0x171FCFE, 'call 0x1400dfee0'),
        (0x171FD03, 'test al, al'), (0x171FD05, 'je 0x14171fd2a'),
        (0x171FD11, 'movups xmmword ptr [rbx + 0x70], xmm0'),
        (0x171FD1B, 'movups xmmword ptr [rbx + 0x80], xmm1'),
        (0x171FD22, 'movsd qword ptr [rbx + 0x90], xmm0'),
        (0xFDF963, 'mov r10d, dword ptr [rcx + 0x88]'),
        (0xFDF974, 'mov r8d, dword ptr [rcx + 0x80]'),
        (0xFDF97E, 'mov r9, qword ptr [rip + 0x2039c7b]'),
        (0xFDFA52, 'mov rdx, qword ptr [r14 + 0x90]'),
        (0xFDFDD9, 'call 0x1406d24f0'),
        (0x6D24F3, 'mov r9, qword ptr [rax + 0x18]'),
        (0x6D2500, 'add rax, 0x138'), (0x6D2509, 'jmp qword ptr [rax]')):
        ins = next(native.md.disasm(image[rva:rva + 15], BASE + rva))
        if ins.mnemonic + ' ' + ins.op_str != expected:
            raise ValueError('Current original query/write/read operand changed: ' + hex(rva))
        asserted.append(dict(rva=hex(rva), instruction=expected, raw_hex=bytes(ins.bytes).hex()))

    runtime_path, actor_path = out / 'native_runtime_schemas.json', out / 'player_structure.json'
    dynamic = read(runtime_path)['records']
    actors = read(actor_path)['components']
    source_files, dynamic_hits, refusals, actor_hits = [], [], [], []
    for row in dynamic:
        path = out / 'raw' / (row['hash'] + '.bin')
        data = path.read_bytes()
        if sha(data) != row['sha256']:
            raise ValueError('Current bounded dynamic source changed')
        source_files.append(dict(hash=row['hash'], path=str(path), sha256=sha(data)))
        try:
            named = parse_named_members(data)
        except (ValueError, struct.error) as error:
            refusals.append(dict(hash=row['hash'], error=str(error)))
            continue
        for m in named['methods']:
            if m['raw_type_or_owner_handle'] == '80805F8D':
                dynamic_hits.append(dict(hash=row['hash'], named_method=m))
    for row in actors:
        path = out / 'raw' / (row['hash'] + '.bin')
        data = path.read_bytes()
        if sha(data) != row['sha256']:
            raise ValueError('Current bounded actor source changed')
        source_files.append(dict(hash=row['hash'], path=str(path), sha256=sha(data)))
        for pointer_offset in (16, 24):
            try:
                target = resource(data, pointer_offset)
            except (ValueError, struct.error):
                continue
            if target and target[0] == 0x80805F8D:
                actor_hits.append(dict(hash=row['hash'], pointer_offset=pointer_offset, payload_offset=target[1]))
    db_path = out / 'package_index.sqlite3'
    db = sqlite3.connect(f'file:{db_path}?mode=ro', uri=True)
    matches = db.execute('SELECT hash,class,type,subtype,size,package,entry_index,package_id,patch FROM entries WHERE class=? ORDER BY hash', (0x80805F8D,)).fetchall()
    class_plan = [dict(zip(('hash', 'class', 'type', 'subtype', 'size', 'package', 'entry_index', 'package_id', 'patch'), r)) for r in matches]
    db.close()

    asm_dir = out / 'current_ability_input_asm'
    asm_dir.mkdir(parents=True, exist_ok=True)
    functions, artifacts = [], []
    for rva in (0x10D00A0, 0x171FCD0, 0xFDF910, 0xFDF860):
        path = asm_dir / f'{rva:08X}.asm'
        parts = native.dump(rva, path)
        artifacts.append(dict(path=str(path), sha256=file_sha(path)))
        functions.append(dict(rva=hex(rva), parts=[dict(start=hex(x), end=hex(y), unwind=hex(z), sha256=sha(image[x:y])) for x, y, z in parts]))
    path = asm_dir / '006D24F0.asm'
    path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in native.md.disasm(image[0x6D24F0:0x6D2518], BASE + 0x6D24F0)) + '\n', encoding='utf-8')
    artifacts.append(dict(path=str(path), sha256=file_sha(path)))
    dependencies = [_project_path(Path(__file__)), _project_path(PROJECT / 'tools/weapon_pipeline/divinity_current_native_index.py'),
        _project_path(PROJECT / 'tools/weapon_pipeline/current_native_schema_index.py'),
        _project_path(PROJECT / 'tools/destiny_skill_assets/latest/probe_current_native_schemas.py'),
        _project_path(PROJECT / 'tools/destiny_skill_assets/latest/probe_ability_manager.py'),
        _project_path(PROJECT / 'tools/destiny_skill_assets/latest/trace_player.py'),
        _project_path(PROJECT / 'tools/destiny_skill_assets/latest/export_skeleton.py')]
    result = dict(status='current_native_owner_and_interface_input_chain_verified_binding_unconfirmed',
        analysis_tool_sha256=file_sha(_project_path(Path(__file__))),
        current_image=dict(path=str(IMAGE), sha256=IMAGE_SHA, bytes=len(image), partial_offline_bootstrap=True),
        executable_sha256=EXE_SHA, executable_version=lock['exe_version'],
        evidence_inputs=[dict(path=str(p), sha256=file_sha(p)) for p in (lock_path, checkpoint_path, runtime_path, actor_path, db_path)],
        dependencies=[dict(path=str(p), sha256=file_sha(p)) for p in dependencies],
        source_files=source_files, current_compiler_schemas=records,
        registration_block=dict(start=hex(BLOCK[0]), end=hex(BLOCK[1]), sha256=sha(image[BLOCK[0]:BLOCK[1]]),
            registry_records_parsed=len(groups), entire_block_original_mov_lea_verified=True),
        owner_registration=registry, selected_method=method,
        original_method_table_raw_hex=image[0x2357D10:0x2357D70].hex(),
        owner_slot=slot[0], queried_interface=dict(schema='80808636', pointer_global_rva='0x2879f78',
            descriptor='0x1432dc910', pointer_raw_hex=image[0x2879F78:0x2879F80].hex(),
            initializer_selector=3, callback_rva='0x171fcd0', query_call_rva='0x171fcfe',
            successful_write_offsets=[0x70, 0x80, 0x90], successful_write_total_bytes=40,
            consumer_selector=4, consumer_callback_rva='0xfdf910', consumer_read_offsets=[0x80, 0x88, 0x90]),
        functions=functions, asserted_instructions=asserted, asm_artifacts=artifacts,
        bounded_existing_sources=dict(dynamic_schema_files=len(dynamic), strict_named_refusals=refusals,
            owner_method_matches=dynamic_hits, actor_components=len(actors), explicit_actor_type_pointer_matches=actor_hits,
            note='Only current203 dynamic declarations and64 actor components. No all-game owner absence claim.'),
        exact_class_query=dict(sql='entries.class == 0x80805F8D', matches=class_plan,
            scope='Only frozen current package_index.sqlite3; no embedded type search or new extraction.',
            extraction_performed=False),
        rejected_or_unconfirmed=['The native type has no admitted plaintext class/method names; retain schema and ordinal identities.',
            'The selected80808636 concrete source accessor/tag and callback metadata are unresolved through zero cache03019600.',
            '6D24F0 is reused across interfaces; its call or slot arithmetic alone is not a named ability/action/event binding.',
            'The845AE0 r8-input candidate is not promoted to bind_base_abilities; another caller supplies a bool.',
            'SQLite direct-class matches cannot cover embedded type references or excluded/unindexed resources.'],
        confirmed=dict(current_owner_type_registry_selector_join_verified=True,
            current_queried_interface_identity_verified=True, current_slot_write_read_offsets_verified=True,
            concrete_source_accessor_verified=False, current_runtime_component_selection_verified=False,
            bind_base_abilities_input_type_verified=False, skill_binding_verified=False,
            skill_bindings_confirmed=0, animation_binding_verified=False, runtime_cache_populated=False,
            original_callbacks_executed=False, vm_executed=False, game_executed=False,
            host_dll_loading=False, live_process_read=False))
    (out / 'current_ability_input_probe.json').write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('CURRENT_ABILITY_INPUT_OK', 'owner80805F8D selector4; query80808636;', len(asserted), 'instructions;', len(class_plan), 'direct-class matches; skill bindings0')


if __name__ == '__main__':
    main()
