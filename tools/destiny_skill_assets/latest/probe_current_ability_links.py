"""Bounded current ability-manager native links, without executing native code.

Only shipped named members, explicit interface rows, immutable compiler source
identities and original instructions are joined. The partial bootstrap image
contains no admitted live ability resource cache, loadout or animation binding.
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

from current_native_schema_index import CurrentSchemaIndex, ROOT, SOURCE_TABLE, COUNT
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from probe_ability_manager import parse_named_members
from probe_current_native_schemas import declared_fields
from source_named_fields import decode_class, decode_interface_accessor
from trace_player import pointer, resource

EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
IMAGE_SHA = '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'
CURRENT = _project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review')
IMAGE = CURRENT / 'current-metadata-stage2-image.bin'
BLOCKS = ((0x6D30BC, 0x6D82B9), (0x93F78C, 0x9414D3), (0xFA4421, 0xFA6168),
          (0xCE9641, 0xCEAD70), (0xDBFACC, 0xDC0CA6), (0xEB9A8C, 0xEBAC66))
OWNERS = {'80802E3C', '80802E42', '80802B84', '80802BCF', '80802B82'}


def sha(data):
    return hashlib.sha256(data).hexdigest()


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    out = args.out.resolve()
    lock_path = out / 'source_lock_extended.json'
    lock = read(lock_path)
    if lock['exe_sha256'] != EXE_SHA:
        raise ValueError('Current skill source lock executable changed')
    exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
    if sha(exe.read_bytes()) != EXE_SHA or sha(IMAGE.read_bytes()) != IMAGE_SHA:
        raise ValueError('Installed executable or frozen image fingerprint changed')
    checkpoint_path = CURRENT / 'bootstrap/checkpoint.json'
    checkpoint = read(checkpoint_path)
    saved_probe_path = CURRENT / 'bootstrap/probe.json'
    saved_probe = read(saved_probe_path)
    if (checkpoint['executable_sha256'] != EXE_SHA or checkpoint['image_sha256'] != IMAGE_SHA
            or sha((CURRENT / 'bootstrap/synthetic-image.bin').read_bytes()) != IMAGE_SHA
            or saved_probe['executable_sha256'] != EXE_SHA
            or saved_probe['synthetic_image_sha256'] != IMAGE_SHA
            or any(saved_probe[k] for k in ('host_game_execution', 'host_dll_loading', 'network_access'))):
        raise ValueError('Current checkpoint provenance/boundary changed')
    native = CurrentNativeIndex(IMAGE)  # Keep its independent hard fingerprint.
    schemas = CurrentSchemaIndex(native)
    image = native.image
    if native.sha256 != IMAGE_SHA or len(schemas.rows) != COUNT:
        raise ValueError('Original current compiler source index changed')
    evidence_path = out / 'ability_manager_probe.json'
    evidence = read(evidence_path)
    runtime_path = out / 'native_runtime_schemas.json'
    dynamic_records = {r['hash']: r for r in read(runtime_path)['records']}
    expected = {r['hash']: r['sha256'] for r in evidence['source_files']}
    expected.update({r['hash']: r['sha256'] for r in evidence['definition_reflective_paths']})
    expected.update({k: r['sha256'] for k, r in dynamic_records.items()})
    config_reference = evidence['player_datum_definition']['abilities_configuration_reference']
    expected[config_reference['target_source_hash']] = config_reference['target_source_sha256']
    # Titan is an explicit actor component in the already verified structure.
    player_path = out / 'player_structure.json'
    player = read(player_path)
    titan_sources = [r for r in player['components'] if r['hash'] == '80C30356']
    if len(titan_sources) != 1:
        raise ValueError('Current actor structure does not uniquely own Titan component')
    expected['80C30356'] = titan_sources[0]['sha256']
    sources = {}
    db = sqlite3.connect(f'file:{out / "package_index.sqlite3"}?mode=ro', uri=True)

    def source(tag, required_class=None):
        path = out / 'raw' / (tag + '.bin')
        data = path.read_bytes()
        digest = sha(data)
        if tag not in expected or digest != expected[tag].lower():
            raise ValueError('Current owned source digest absent or changed: ' + tag)
        found = db.execute('SELECT class,size,package FROM entries WHERE hash=?', (int(tag, 16),)).fetchall()
        if len(found) != 1 or len(data) != found[0][1]:
            raise ValueError('Current source index identity/size changed: ' + tag)
        klass, size, package = found[0]
        if required_class is not None and klass != required_class:
            raise ValueError('Current owned source class changed: ' + tag)
        sources[tag] = dict(hash=tag, path=str(path), sha256=digest, bytes=size,
                            class_id=f'{klass:08X}', package=package)
        return data

    schema_records = {}

    def static(tag):
        if tag not in schema_records:
            if len(schema_records) >= 96:
                raise ValueError('Bounded ability-link static schema export exceeds 96')
            row = schemas.schema(tag)
            at = int(row['metadata_rva'], 16)
            raw = image[at:at + row['metadata_size']]
            if sha(raw) != row['metadata_sha256']:
                raise ValueError('Current source metadata digest changed')
            schema_records[tag] = dict(**row, metadata_raw_hex=raw.hex(),
                                      declared_fields=declared_fields(schemas, row))
        return schema_records[tag]

    registry_groups = []
    block_records = []
    for start, end in BLOCKS:
        found = registrations(native, start, end)
        block_records.append(dict(start_rva=hex(start), end_rva=hex(end),
                                  sha256=sha(image[start:end]), records=len(found),
                                  interpretation='complete original straight-line MOV/LEA writes; not executed'))
        registry_groups.extend(found)
    used_registries = {}

    def registry(tag):
        row = static(tag)
        descriptors = {x['descriptor'] for x in row['native_identities']}
        matches = [r for r in registry_groups if r['descriptor'] in descriptors]
        if not matches:
            raise LookupError('No native registry for this exact immutable type in the six bounded blocks: ' + tag)
        if len(matches) != 1:
            raise ValueError('Ambiguous current immutable type/native registry join: ' + tag)
        found = matches[0]
        at, count = int(found['table'], 16) - BASE, len(found['methods'])
        method_decl_rel = struct.unpack_from('<q', image, int(row['metadata_rva'], 16) + 0x30)[0]
        if not method_decl_rel:
            raise ValueError('Registered current owner lacks compiler method count: ' + tag)
        head = int(row['metadata_rva'], 16) + 0x30 + method_decl_rel
        if struct.unpack_from('<I', image, head - 4)[0] != 0x8080010D:
            raise ValueError('Original current method section class changed: ' + tag)
        declared_count = struct.unpack_from('<Q', image, head)[0]
        if declared_count != count or head + 8 + count * 8 > int(row['metadata_rva'], 16) + row['metadata_size']:
            raise ValueError('Original declaration/registry method count mismatch: ' + tag)
        used_registries[tag] = dict(**found, method_table_raw_hex=image[at:at + count * 16].hex(),
                                   method_table_sha256=sha(image[at:at + count * 16]),
                                   original_declared_method_section_rva=hex(head),
                                   original_declared_count=declared_count,
                                   original_declared_method_payload_raw_hex=image[head:head + 8 + count * 8].hex(),
                                   runtime_type_registration_executed=False)
        return found

    dynamic = {}
    joined_methods, excluded_methods = [], []
    for tag in ('80C2FE55', '80C2FE58', '80C3034F', '80C30354'):
        data = source(tag, 0x80800000)
        parsed = parse_named_members(data)
        name = decode_class(data)['name']
        dynamic[tag] = dict(hash=tag, name=name, sha256=sha(data),
                            fields=parsed['fields'], methods=parsed['methods'], struct_size=parsed['struct_size'])
        for method in parsed['methods']:
            owner, index = method['raw_type_or_owner_handle'], method['method_index']
            if owner not in OWNERS:
                excluded_methods.append(dict(source_hash=tag, name=method['name'], owner=owner,
                                             selector=index, reason='outside explicit manager/Titan native-owner scope'))
                continue
            found = registry(owner)
            if not 0 <= index < len(found['methods']):
                raise ValueError('Named method selector exceeds original owner table')
            implementation = found['methods'][index]
            if int(implementation['callback'], 16) == 0:
                raise ValueError('Named concrete owner method has no original callback')
            callback = int(implementation['callback'], 16) - BASE
            joined_methods.append(dict(source_hash=tag, source_sha256=sha(data), name=method['name'],
                named_member_record_offset=method['record_offset'], name_literal_offset=method['name_literal_offset'],
                raw_named_member=method['raw_record_hex'], owner_schema=owner, selector=index,
                native_identity=static(owner)['native_identities'], native_method=implementation,
                callback_rva=hex(callback), callback_first_16_bytes=image[callback:callback + 16].hex(),
                join='shipped owner/selector -> formal compiler identity -> exact current registry table row',
                native_callback_executed=False))

    manager = source('80C2FEC8', 0x80809B06)
    i_type, i_origin = resource(manager, 16)
    d_type, d_origin = resource(manager, 24)
    if (i_type, d_type, i_origin, d_origin) != (0x80C2FE55, 0x80C2FE58, 0xC0, 0x6C8):
        raise ValueError('Current manager component reciprocal payload changed')
    if (struct.unpack_from('<IIQ', manager, d_origin) != (0x80C2FEC8, i_type, i_origin)
            or struct.unpack_from('<IIQ', manager, i_origin) != (0x80C2FEC8, d_type, d_origin)):
        raise ValueError('Current manager reciprocal definition/instance reference changed')
    fields = {f['name']: f for f in dynamic['80C2FE58']['fields']}
    paths = []
    for old in evidence['definition_reflective_paths']:
        field = fields[old['field_name']]
        at = d_origin + field['byte_offset']
        relative, target, reserved = struct.unpack_from('<qII', manager, at)
        if at + relative != d_origin or target != int(old['hash'], 16) or reserved:
            raise ValueError('Named current definition interface owner/path changed')
        data = source(old['hash'], 0x80809B23)
        decoded = decode_interface_accessor(data)
        if decoded['definition_interface'] != field['type_handle']:
            raise ValueError('Named definition field/interface type mismatch')
        try:
            interface = registry(decoded['instance_interface'])
            interface_refusal = None
        except LookupError as error:
            interface = None
            interface_refusal = str(error)
        if interface and len(interface['methods']) != len(decoded['entries']):
            raise ValueError('Shipped path/current interface method count mismatch')
        rows = []
        for ordinal, entry in enumerate(decoded['entries']):
            owner = registry(entry['owner_schema'])
            method = owner['methods'][entry['selector']]
            declaration = interface['methods'][ordinal] if interface else None
            names = [m['name'] for m in dynamic['80C2FE55']['methods']
                     if m['raw_type_or_owner_handle'] == entry['owner_schema']
                     and m['method_index'] == entry['selector']]
            if (len(names) != 1 or declaration and method['signature'] != declaration['signature']
                    or int(method['callback'], 16) == 0):
                raise ValueError('Current named path/interface/native signature join mismatch')
            rows.append(dict(ordinal=ordinal, source_record_offset=entry['offset'],
                source_record_raw_hex=data[entry['offset']:entry['offset'] + 24].hex(),
                owner_schema=entry['owner_schema'], selector=entry['selector'], name=names[0],
                native_method=method, interface_method=declaration, signature_equal=True if declaration else None,
                native_postload_callback_destination_offset=entry['offset'] + 8,
                callback_already_present_in_serialized_source=False))
        paths.append(dict(field_name=old['field_name'], field_type=field['type_handle'],
            named_field_record_offset=field['record_offset'], source_field_offset=at,
            source_field_raw_hex=manager[at:at + 32].hex(), field_owner_target_offset=d_origin,
            source_hash=old['hash'], definition_interface=decoded['definition_interface'],
            instance_interface=decoded['instance_interface'], path_rows=rows,
            source_relative_pointer_offset=24, source_relative_pointer=struct.unpack_from('<q', data, 24)[0],
            current_source_to_native_selector_join_verified=True,
            current_source_to_native_selector_and_signature_join_verified=interface is not None,
            interface_signature_refusal=interface_refusal,
            runtime_fixup_executed=False, actual_selected_runtime_interface_verified=False))

    instructions = []

    def require(rva, instruction):
        ins = next(native.md.disasm(image[rva:rva + 15], BASE + rva))
        actual = ins.mnemonic + (' ' + ins.op_str if ins.op_str else '')
        if actual != instruction:
            raise ValueError(f'Current original instruction changed at {rva:X}: {actual}')
        item = dict(rva=hex(rva), instruction=actual, raw_bytes=bytes(ins.bytes).hex())
        instructions.append(item)
        return item

    for rva, ins in (
        (0xB0B0FC, 'lea rbx, [rcx + 0x320]'), (0xB0B103, 'mov r14, r8'),
        (0xB0B106, 'mov rbp, rdx'), (0xB0B137, 'lea rcx, [rbx - 8]'),
        (0xB0B179, 'movups xmm0, xmmword ptr [rbx - 0x20]'),
        (0xB0B1B0, 'mov r9, qword ptr [rip + 0x250e449]'),
        (0xB0B1ED, 'mov r8, r14'), (0xB0B24C, 'mov rdx, rbp'),
        (0xB0B254, 'call 0x1406d24f0'), (0xB0B25B, 'add rbx, 0x30'),
        (0xB0B25F, 'cmp edi, 0xc'),
        (0x6D24F0, 'mov rax, qword ptr [rcx]'), (0x6D24F3, 'mov r9, qword ptr [rax + 0x18]'),
        (0x6D24FC, 'mov rcx, qword ptr [rcx + 8]'), (0x6D2500, 'add rax, 0x138'),
        (0x6D2506, 'add rax, r9'), (0x6D2509, 'jmp qword ptr [rax]'),
        (0xB0A558, 'add rsi, 0x1475'), (0xB0A570, 'mov ecx, dword ptr [rsi - 5]'),
        (0xB0A598, 'mov rax, qword ptr [rsi + 3]'), (0xB0A605, 'add rsi, 0x98'),
        (0xB0A610, 'cmp r15d, 0xc'), (0xB0A95E, 'mov dword ptr [r13 + rsi*4 + 0x30], eax'),
        (0xB0A96D, 'movups xmmword ptr [rax + r13], xmm0'),
        (0xFD68F7, 'call 0x140fd6d50'), (0xFD6F50, 'mov r10d, dword ptr [rbx + 0x3c8]'),
        (0xFD6F61, 'mov r8d, dword ptr [rbx + 0x3c0]'),
        (0xFD6FEB, 'mov rdx, qword ptr [rbx + 0x3d0]'),
        (0xFD7004, 'lea rdx, [rsi + 0x280]'), (0xFD700F, 'call 0x14029de50'),
        (0x29DE53, 'mov r8, qword ptr [rax + 0x18]'), (0x29DE60, 'add rax, 0x48'),
        (0x29DE64, 'add rax, r8'), (0x29DE67, 'jmp qword ptr [rax]'),
        (0xB0CD2F, 'lea rsi, [rcx + 0x5b4]'), (0xB0CD36, 'mov r15d, 0xc'),
        (0xB0CD43, 'movups xmmword ptr [rsi], xmm0'),
        (0xB0CD51, 'movups xmmword ptr [rsi + 0x10], xmm1'),
        (0xB0CD59, 'movups xmmword ptr [rsi + 0x20], xmm0'),
        (0xB0CF20, 'add rsi, 4'), (0xB0CF24, 'add rdi, 0x28'),
        (0xB0CF1C, 'add rbx, 0x30')):
        require(rva, ins)

    # Match all twelve actual load/store instructions, not just the getter name.
    getter = list(native.md.disasm(image[0xB0B460:0xB0B4EC], BASE + 0xB0B460))
    loads = [x for x in getter if x.mnemonic == 'movups' and 'ptr [rcx' in x.op_str]
    stores = [x for x in getter if x.mnemonic == 'movups' and x.op_str.startswith('xmmword ptr [rdx')]
    if len(loads) != 12 or len(stores) != 12 or getter[-1].mnemonic != 'ret':
        raise ValueError('Current ability tags getter extent/copy count changed')
    for i, (load, store) in enumerate(zip(loads, stores)):
        if load.operands[1].mem.disp != 0x60 + i * 16 or store.operands[0].mem.disp != i * 16:
            raise ValueError('Current named ability tags getter copy range changed')
        require(load.address - BASE, load.mnemonic + ' ' + load.op_str)
        require(store.address - BASE, store.mnemonic + ' ' + store.op_str)

    instance_fields = {f['name']: f for f in dynamic['80C2FE55']['fields']}
    if (instance_fields['active_ability_interfaces']['byte_offset'] != 0x300
            or instance_fields['ability_tag_references']['byte_offset'] != 0x60
            or instance_fields['ability_translation_stats']['byte_offset'] != 0x5B4
            or static('8080AE98')['declared_value_size'] != 12 * 48
            or static('8080AE94')['declared_value_size'] != 12 * 16
            or static('8080AE92')['declared_value_size'] != 12 * 4):
        raise ValueError('Named original manager field/native copy or stride identity changed')
    containers = []
    for name, count, stride in [('ability_component_blocks', 12, 4), ('ability_tag_references', 12, 16),
                                ('base_ability_interfaces', 12, 40), ('active_ability_interfaces', 12, 48),
                                ('ability_translation_stats', 12, 4)]:
        f = instance_fields[name]
        declared_size = static(f['type_handle'])['declared_value_size']
        if declared_size != count * stride:
            raise ValueError('Bounded manager field size/independent loop stride mismatch')
        at = i_origin + f['byte_offset']
        containers.append(dict(name=name, type_handle=f['type_handle'], byte_offset=f['byte_offset'],
            source_offset=at, declared_size=declared_size, count=count, element_stride=stride,
            count_basis='current get_max_ability_count returns 12; current getter/update/setter or bind loops',
            raw_records=[dict(index=i, source_offset=at + i * stride,
                              raw_hex=manager[at + i * stride:at + (i + 1) * stride].hex()) for i in range(count)],
            source_is_serialized_default=True, live_population_verified=False))

    titan = source('80C30356', 0x80809B06)
    titan_instance, titan_origin = resource(titan, 16)
    titan_definition, titan_definition_origin = resource(titan, 24)
    if (titan_instance, titan_definition) != (0x80C3034F, 0x80C30354):
        raise ValueError('Current Titan source type pair changed')
    ti = {f['name']: f for f in dynamic['80C3034F']['fields']}['ability_manager_component_slot']
    td = {f['name']: f for f in dynamic['80C30354']['fields']}['ability_manager_component_slot']
    slot_at = titan_definition_origin + td['byte_offset']
    owner, typ, offset, zero = struct.unpack_from('<4I', titan, slot_at)
    required_interface = struct.unpack_from('<I', titan, slot_at + 0x18)[0]
    if (ti['byte_offset'], owner, typ, offset, zero, required_interface) != (
            0x390, 0x80C30356, 0x80809A9E, titan_origin + ti['byte_offset'], 0, 0x80802E57):
        raise ValueError('Titan named component slot/required interface identity changed')
    ability_path = next(p for p in paths if p['source_hash'] == '80C2FEB3')
    callback_offset = 0x48 + ability_path['source_relative_pointer']
    targets = [r for r in ability_path['path_rows']
               if r['native_postload_callback_destination_offset'] == callback_offset]
    if len(targets) != 1 or targets[0]['name'] != 'set_ability_base_stat_values_from_array':
        raise ValueError('Original typed Titan interface wrapper does not select the named manager setter')
    titan_link = dict(named_method='translate_stats', native_owner='80802B84', selector=5,
        callback_rva='0xfd6680', explicit_direct_call='0xfd68f7 -> 0xfd6d50',
        instance_slot_named_member=ti, definition_slot_named_member=td,
        definition_slot_source_offset=slot_at, definition_slot_raw_hex=titan[slot_at:slot_at + 40].hex(),
        instance_slot_source_offset=offset, instance_slot_raw_hex=titan[offset:offset + 80].hex(),
        required_instance_interface=f'{required_interface:08X}',
        observed_interface_tuple_offsets=[0x3C0, 0x3C8, 0x3D0],
        wrapper_rva='0x29de50', wrapper_source_relative_pointer=ability_path['source_relative_pointer'],
        selected_source_callback_offset=callback_offset, selected_interface_row=targets[0],
        setter_named_destination=instance_fields['ability_translation_stats'], setter_copy_bytes=48,
        caller_argument_offset=0x280, setter_count=12,
        proof_level='static typed caller -> compatible owned current interface row -> native setter instructions',
        selected_runtime_component_instance_verified=False, source_to_live_ability_stat_values_verified=False)

    # The actual configured array is independent of the manager's runtime tag
    # container. Admit its own current row schema instead of equating the names.
    config = source(config_reference['target_source_hash'], 0x80809B06)
    config_type, config_origin = resource(config, 24)
    head = config_reference['target_array_header_offset']
    if (f'{config_type:08X}', config_origin, head) != ('80C0D76D', 0xD8, 0xE8):
        raise ValueError('Current declared configuration source/header changed')
    count = struct.unpack_from('<Q', config, head)[0]
    body = pointer(config, head + 8)
    start = body + 16
    row_schema = static('80802F9A')
    row_size = row_schema['declared_value_size']
    if (count != 109 or struct.unpack_from('<Q', config, body)[0] != count
            or struct.unpack_from('<I', config, start - 8)[0] != 0x80802F9A
            or row_size != 24 or start + count * row_size > len(config)):
        raise ValueError('Current configured ability typed rows/count/stride changed')
    members = row_schema['declared_fields']['fields']
    if [(m['name_hash'], m['type_handle'], m['byte_offset']) for m in members] != [('A8BC8DA5', '80809F78', 8)]:
        raise ValueError('Current configured ability row native declarations changed')
    static('80809F78')
    configured_array = dict(source_hash=config_reference['target_source_hash'],
        source_reference=config_reference, array_header_offset=head, body_offset=body,
        records_start_offset=start, count=count, row_schema='80802F9A', row_stride=row_size,
        native_declared_fields=members,
        records=[dict(index=i, source_offset=start + i * row_size,
                      raw_hex=config[start + i * row_size:start + (i + 1) * row_size].hex()) for i in range(count)],
        confirmed_link_to_manager_runtime_tag_container=False,
        confirmed_link_to_action_state_lookup_or_event=False,
        refusal='The actual 109-row current configuration and original row field at +8 are verified; no admitted original pointer/writer connects these rows to populated manager tag/interface containers.')

    asm_dir = out / 'current_ability_links_asm'
    asm_dir.mkdir(parents=True, exist_ok=True)
    native_functions = []
    for rva in (0xB0B0D0, 0xB0A430, 0xB080F0, 0xB0A350, 0xB0B4F0, 0xB0CD00,
                0xFD6680, 0xFD6D50, 0xFD6D20, 0xFD6CF0, 0xFD75E0, 0xFD6CC0):
        path = asm_dir / f'{rva:08X}.asm'
        parts = native.dump(rva, path)
        native_functions.append(dict(entry_rva=hex(rva), path=str(path), sha256=sha(path.read_bytes()),
            parts=[dict(start_rva=hex(a), end_rva=hex(b), unwind_rva=hex(u),
                        raw_hex=image[a:b].hex(), sha256=sha(image[a:b])) for a, b, u in parts],
            protected_entry_trampoline=(rva == 0xB080F0), original_code_executed=False))
    for start, end in ((0xB0B460, 0xB0B4EC), (0xB0A400, 0xB0A421), (0x29BC50, 0x29BC53),
                       (0x1A98B10, 0x1A98B16), (0x6D24F0, 0x6D2518), (0x29DE50, 0x29DE76)):
        decoded = list(native.md.disasm(image[start:end], BASE + start))
        if not decoded or decoded[-1].address + decoded[-1].size != BASE + end:
            raise ValueError('Explicit leaf/veneer instruction extent changed')
        path = asm_dir / f'{start:08X}.asm'
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in decoded) + '\n', encoding='utf-8')
        native_functions.append(dict(entry_rva=hex(start), end_rva=hex(end), path=str(path),
            sha256=sha(path.read_bytes()), raw_hex=image[start:end].hex(), source_sha256=sha(image[start:end]),
            extent_basis='explicit bounded leaf return or complete two-branch dispatch veneer',
            original_code_executed=False))

    preset = static('8080601C')
    at = int(preset['metadata_rva'], 16)
    zero_sections = {hex(o): struct.unpack_from('<q', image, at + o)[0] for o in (0x28, 0x30, 0x48, 0x50)}
    if preset['declared_value_size'] != 1740 or any(zero_sections.values()):
        raise ValueError('Previously bounded current opaque preset declaration changed')
    preset_refusal = dict(schema='8080601C', value_size=1740, original_zero_section_relative_pointers=zero_sections,
        status='refused_field_or_method_semantic_binding',
        reason='Original named/property/method pointers are zero; source identity and value size do not expose loadout fields.',
        next_possible_bounded_path='Original shared +38/+40 default/layout stream interpreter; not decoded in this probe.',
        opaque_stream_targets=[dict(metadata_relative_pointer_offset=o,
            relative=struct.unpack_from('<q', image, at + o)[0],
            target_rva=hex(at + o + struct.unpack_from('<q', image, at + o)[0])) for o in (0x38, 0x40)],
        preset_contents_scanned_for_skill_tags=False)

    dependencies = [_project_path(Path(__file__)), _project_path(PROJECT / 'tools/destiny_skill_assets/latest/probe_ability_manager.py'),
        _project_path(PROJECT / 'tools/destiny_skill_assets/latest/probe_current_native_schemas.py'),
        _project_path(PROJECT / 'tools/weapon_pipeline/divinity_current_native_index.py'),
        _project_path(PROJECT / 'tools/weapon_pipeline/current_native_schema_index.py'),
        _project_path(PROJECT / 'tools/weapon_pipeline/source_named_fields.py'),
        _project_path(PROJECT / 'tools/weapon_pipeline/audit_current_interface_postload_writer.py')]
    result = dict(schema=1, status='PASS', source_version=lock['exe_version'], source_exe_sha256=EXE_SHA,
        image=dict(path=str(IMAGE), bytes=len(image), sha256=IMAGE_SHA,
                   provenance='existing frozen current partial offline TLS-bootstrap checkpoint',
                   compiler_root_rva=hex(ROOT), compiler_source_table_rva=hex(SOURCE_TABLE), compiler_count=COUNT,
                   checkpoint_path=str(checkpoint_path), checkpoint_sha256=sha(checkpoint_path.read_bytes()),
                   saved_probe_path=str(saved_probe_path), saved_probe_sha256=sha(saved_probe_path.read_bytes()),
                   bootstrap_stop=saved_probe['stop'], initialized_game_runtime=False),
        inputs=[dict(path=str(p), sha256=sha(p.read_bytes())) for p in (lock_path, evidence_path, runtime_path, player_path)],
        source_files=list(sources.values()), static_schemas=list(schema_records.values()),
        named_dynamic_types=list(dynamic.values()), registration_blocks=block_records,
        used_native_registries=used_registries, named_method_native_joins=joined_methods,
        excluded_named_methods=excluded_methods, owned_manager_interface_paths=paths,
        original_instructions=instructions, native_function_exports=native_functions,
        manager_default_containers=containers, titan_static_stat_dispatch=titan_link,
        current_configured_abilities=configured_array,
        manager_action_dispatch=dict(named_method='update_actions', owner='80802E3C', selector=13,
            callback_rva='0xb0b0d0', named_field='active_ability_interfaces', field_offset=0x300,
            slots=12, slot_stride=48, resolved_active_slot_interface_call='0xb0b254 -> 0x6d24f0',
            veneer_callback_formula='metadata + relative(metadata+0x18) + 0x138; indirect jump through that slot',
            required_runtime_resource_cache_pointer_rva='0x3019600',
            concrete_active_interface_metadata_and_callback_verified=False,
            concrete_ability_action_lookup_event_binding_verified=False),
        manager_tag_getter=dict(named_method='get_ability_tags', selector=16, callback_rva='0xb0b460',
            named_field='ability_tag_references', original_read_offset=0x60, original_copy_bytes=192,
            copied_slots=12, slot_stride=16, original_load_store_ranges_verified=True,
            nondefault_or_selected_ability_tags_verified=False),
        bind_base_input=dict(callback_rva='0xb0a430', incoming_argument_register='r8',
            observed_12_slot_input_start_offset=0x1470, input_stride=0x98,
            serialized_input_owner_type_verified=False, supplied_current_skill_configuration_verified=False,
            note='Explicit original input reads; not attributed to 1740-byte preset or any named skill.'),
        refused_preset=preset_refusal, dependencies=[dict(path=str(p), sha256=sha(p.read_bytes())) for p in dependencies],
        concrete_ability_resource_bindings_confirmed=0, skill_animation_bindings_confirmed=0,
        original_skill_events_verified=False, original_native_callbacks_executed=False,
        offline_vm_executed=False, fake_resource_cache_created=False, live_process_read=False,
        boundaries=['Source path rows are reflective owner/selector bindings, not concrete skill tags.',
            'Original static dispatch and field copies are verified; actor cache/registration/postload were not run.',
            'A typed compatible interface does not prove its selected live component or source skill.',
            'The partial bootstrap still has protected entries and incomplete later initialization.',
            'No source skill definition -> actual animation/lookup/event chain is established by this probe.'])
    destination = out / 'current_ability_links_probe.json'
    destination.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('CURRENT_ABILITY_LINKS_OK', len(joined_methods), 'named native methods;',
          sum(len(p['path_rows']) for p in paths), 'owned interface rows;',
          len(native_functions), 'original ASM exports; skill bindings 0')


if __name__ == '__main__':
    main()
