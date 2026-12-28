"""Trace owned latest sword input through current request publication.

This proves a real input getter/caller ABI and preserves the request's owned
metadata. It does not replace actor/activity consumers or enable an early
cancel deadline. The two branches of state+1210 are deliberately distinguished
from an animation-time window.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import ast
import hashlib
import json
from pathlib import Path
import struct
import zipfile

from unicorn import UC_HOOK_CODE
import unicorn.x86_const as xr

import audit_current_interface_postload_writer as writer
from audit_sword_next_attack_current import WEAPONS, source_raw, endpoint, native_pair, candidates
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from inspect_clips import array
from source_named_fields import component_type_pair, decode_class, decode_interface_accessor
from source_motion import component_body

OUT = _project_path(Path('build/sword-acceptance-20261008/input-current'))
GETTERS = _project_path(Path('build/sword-acceptance-20261008/owned-input-getters/raw'))
INSTALL = _project_path(Path('build/weapon-native-completion-20261008/install-acceptance.json'))


def sha(data):
    return hashlib.sha256(data).hexdigest()


def production_fields(installation):
    """Check actual shipped fields; do not reinterpret the zero MC defaults."""
    package = _project_path(Path('tools/weapon_pipeline/source_sword_package.py'))
    tree = ast.parse(package.read_text(encoding='utf8'))
    names = ('energy_cost', 'minimum_energy', 'minimum_guard_seconds')
    defaults = []
    for node in ast.walk(tree):
        if not isinstance(node, ast.Call) or not isinstance(node.func, ast.Name) or node.func.id != 'dict':
            continue
        fields = {kw.arg: kw.value for kw in node.keywords}
        if all(name in fields for name in names):
            defaults.append({name: ast.literal_eval(fields[name]) for name in names})
    assert defaults == [dict.fromkeys(names, 0)], defaults
    receipt = json.loads(installation.read_text(encoding='utf-8-sig'))
    jar = _project_path(Path(receipt['destination']))
    with jar.open('rb') as stream:
        jar_sha = hashlib.file_digest(stream, 'sha256').hexdigest()
    assert jar_sha == receipt['sha256'], (str(jar), jar_sha, receipt['sha256'])
    rows = []
    with zipfile.ZipFile(jar) as archive:
        for weapon in WEAPONS:
            paths = [f'{base}/destiny2_gunpack/data/guns/weapon_{weapon}_data.json' for base in ('assets','data')]
            copies = []
            for relative in paths:
                path = _project_path(Path('src/main/resources'))/relative
                source = path.read_bytes()
                installed = archive.read(relative)
                assert source == installed, (weapon, relative, 'installed/source mismatch')
                data = json.loads(source)
                assert data['source_inventory_hash'] == weapon
                actions = data['source_sword']['actions']
                values = {key: {name: action[name] for name in names} for key, action in actions.items()}
                assert all(all(value == 0 for value in row.values()) for row in values.values()), (weapon, values)
                copies.append(dict(path=relative, source_sha256=sha(source), installed_sha256=sha(installed), actions=values))
            assert copies[0]['actions'] == copies[1]['actions']
            rows.append(dict(weapon=weapon, action_count=len(copies[0]['actions']), copies=copies))
    assert sum(row['action_count'] for row in rows) == 16
    return dict(status='PASS', installation_receipt=str(installation),
        installed_jar=str(jar), installed_jar_sha256=jar_sha,
        source_package=str(package),source_package_sha256=sha(package.read_bytes()),
        package_defaults=defaults[0],weapons=rows,total_unique_actions=16,
        fields_imported_from_CA_CB_or_2EBA=False,
        field_policy='Existing zero MC defaults; no native energy or guard-threshold restoration is claimed',
        production_changes_required_for_magazine_role_correction=False)


def owned_inputs(workbench, schemas):
    result = []
    for weapon in WEAPONS:
        folder = workbench/str(weapon)/'runs/latest_import_20261006/source/raw'
        catalog = json.loads((folder.parent/'catalog.json').read_text(encoding='utf-8-sig'))
        assert catalog['strategy'] == 'DESTINY2_LATEST'
        item = catalog['items'][0]
        pattern = source_raw(folder, item['pattern'])
        members = [struct.unpack_from('<I', pattern, at)[0] for at in array(pattern, 8, 12)]
        bindings = []
        for tag in item['resources']:
            data = source_raw(folder, tag)
            try:
                pair = component_type_pair(data, tag)
            except ValueError:
                continue
            declaration_raw = source_raw(folder, pair['definition'])
            declaration = decode_class(declaration_raw)
            field = declaration['fields'].get('melee_weapon_component_slot')
            if not field:
                continue
            assert field['schema'] == '80809A9F'
            source_at = pair['body_offset']+field['offset']
            for at in array(pattern, 24, 56):
                first = endpoint(pattern, at, members)
                second = endpoint(pattern, at+24, members)
                if (first['resource'], first['schema'], first['target']) != (tag, '80809A9F', source_at):
                    continue
                assert second['schema'] == '80802BCB'
                melee = source_raw(folder, second['resource'])
                prop = second['target']
                relative, getter, flags, trailing = struct.unpack_from('<qIIQ', melee, prop)
                assert flags == trailing == 0
                runtime_at = prop+relative
                configuration = native_pair(melee, second['resource'], runtime_at, 0x808036B6, 0x808036F2)
                getter_tag = f'{getter:08X}'
                getter_raw = source_raw(GETTERS, getter_tag)
                accessor = decode_interface_accessor(getter_raw)
                assert (accessor['definition_interface'], accessor['instance_interface']) == ('80802BCB','80802BCA')
                assert accessor['entries'][7]['owner_schema'] == '808036F2'
                assert accessor['entries'][7]['selector'] == 12
                body, _ = component_body(melee)
                action_rows = []
                for row in candidates(melee, body, schemas):
                    offset = row['row_offset']
                    # 36BD embeds 38D8 at +8, as declared in current metadata.
                    action = offset+8
                    action_rows.append(dict(array_field=hex(row['array_field']), row_offset=hex(offset),
                        input_mask=row['input_mask'], action_metadata_offset=hex(action),
                        action_metadata_schema='808038D8', action_metadata_sha256=sha(melee[action:action+120]),
                        action_metadata_hex=melee[action:action+120].hex(),
                        priority_f32=struct.unpack_from('<f',melee,action+4)[0],
                        inline_pointer_relative=struct.unpack_from('<q',melee,action+8)[0],
                        copied_scalar_0x30=struct.unpack_from('<f',melee,action+0x30)[0],
                        copied_scalar_0x58=struct.unpack_from('<f',melee,action+0x58)[0],
                        native_deadline_semantics_verified=False))
                bindings.append(dict(pattern_offset=hex(at), translator=tag,
                    declaration=pair['definition'], declaration_sha256=sha(declaration_raw),
                    source_named_field=field, first=first, second=second,
                    melee_sha256=sha(melee), configuration_offset=hex(configuration),
                    getter=getter_tag, getter_sha256=sha(getter_raw), getter_row=7,
                    getter_selector=12, action_rows=action_rows))
        assert len(bindings) == 1, (weapon, len(bindings))
        result.append(dict(weapon=weapon, pattern=item['pattern'], pattern_sha256=sha(pattern), **bindings[0]))
    return result


def instruction(native, rva, expected):
    ins = next(native.md.disasm(native.image[rva:rva+15], BASE+rva))
    actual = ins.mnemonic+' '+ins.op_str
    assert actual == expected, (hex(rva), actual, expected)
    return dict(rva=hex(rva), instruction=actual, bytes=native.image[rva:rva+ins.size].hex())


def run(native, schemas, weapons):
    groups = [entry for a,b in writer.BLOCKS for entry in registrations(native,a,b)]
    # Reuse the separately verified original postload/cache fixture for only
    # the owned input getter. This is process-local; no shared file is changed.
    writer.SOURCES = {'80CEBBFD': GETTERS/'80CEBBFD.bin'}
    items, owners = writer.source_rows(native, schemas, groups)
    item = items[0]
    row = item['rows'][7]
    assert row['callback'] == hex(BASE+0x2A16D0)
    assert row['signature'] == row['interface_signature'] == '596E761E'
    fixture = writer.WriterFixture(native, owners)
    original_writer = fixture.controls(item)
    fixture.u.mem_write(fixture.raw, item['data'])
    fixture.run(0x160D2C0, fixture.status, 4, fixture.source_handle,
        [(fixture.raw+r['offset']+8,fixture.raw+r['offset']+24) for r in item['rows']]+
        [(fixture.status,fixture.status+8)])
    view = fixture.alloc(0x40)
    data = fixture.alloc(0x10000)
    fixture.pack(view, '<QQ', fixture.raw, data)
    allowed = [(BASE+0x6D1A70,BASE+0x6D1A96), (BASE+0x2A16D0,BASE+0x2A16F2)]
    abi = []
    for kind in (0,1,2,7,8,31,32,255):
        sp = fixture.STACK+0x1F008
        fixture.pack(sp, '<Q', fixture.stop)
        fixture.u.reg_write(xr.UC_X86_REG_RSP, sp)
        fixture.u.reg_write(xr.UC_X86_REG_RCX, view)
        # Poison upper bits to distinguish DL from a struct/output argument.
        fixture.u.reg_write(xr.UC_X86_REG_RDX, 0x1234567800000000 | kind)
        visited = []
        def code(u, address, size, ignored):
            if not any(a <= address < b for a,b in allowed):
                raise ValueError(f'Unknown input ABI instruction: {address:#x}')
            visited.append(address)
        hook = fixture.u.hook_add(UC_HOOK_CODE,code)
        try:
            fixture.u.emu_start(BASE+0x6D1A70, BASE+0x2A1720, count=100, timeout=1_000_000)
        finally:
            fixture.u.hook_del(hook)
        assert fixture.u.reg_read(xr.UC_X86_REG_RIP) == BASE+0x2A1720
        actual_data = fixture.u.reg_read(xr.UC_X86_REG_RCX)
        mask_pointer = fixture.u.reg_read(xr.UC_X86_REG_RDX)
        mask = fixture.u.mem_read(mask_pointer,1)[0]
        assert actual_data == data and mask == ((1 << (kind & 31)) & 255)
        assert BASE+0x2A16D0 in visited
        abi.append(dict(input_dl=kind, mask=mask, receiver_is_original_view_data=True,
            stopped_before_actual_candidate_reader=True, original_callees_stubbed=[]))
    # The actual reader records the accepted *row+8*, not its condition entry.
    selected_rows = []
    for weapon in weapons:
        for source in weapon['action_rows']:
            row_address = data+int(source['row_offset'],16)
            fixture.u.reg_write(xr.UC_X86_REG_R14,row_address)
            fixture.u.reg_write(xr.UC_X86_REG_RAX,data+0xF000)
            fixture.u.mem_write(row_address,bytes([source['input_mask']]))
            fixture.u.emu_start(BASE+0x2A1A8A,BASE+0x2A1A99,count=10)
            accepted = fixture.u.reg_read(xr.UC_X86_REG_RBP)
            assert accepted == row_address+8
            fixture.u.emu_start(BASE+0x2A1A5C,BASE+0x2A1A5F,count=2)
            assert fixture.u.reg_read(xr.UC_X86_REG_RAX) == accepted
            selected_rows.append(dict(weapon=weapon['weapon'],row_offset=source['row_offset'],
                accepted_is_row_plus_8=True, scope='original selection/return blocks only'))
    return dict(signature=row, original_postload=original_writer, input_abi=abi,
        selected_row_return=selected_rows, full_candidate_or_actor_execution=False)


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--workbench',type=Path,default=_project_path(Path('E:/A1/weapons/workbench')))
    parser.add_argument('--output',type=Path,default=OUT/'owned-input-acceptance.json')
    parser.add_argument('--installation',type=Path,default=INSTALL)
    args=parser.parse_args()
    native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native)
    weapons=owned_inputs(args.workbench,schemas)
    checks=[instruction(native,rva,ins) for rva,ins in (
        (0x67BDE0,'mov rax, qword ptr [rip + 0x24185f1]'),
        (0x67BDF3,'call 0x140644a00'),
        (0x67AF94,'lea rcx, [rsi + 0xc30]'),
        (0x67AFF1,'movzx edx, bl'),
        (0x67AFF8,'call 0x1406d1a70'),
        (0x67AFFD,'mov qword ptr [rsp + 0x30], rax'),
        (0x67919C,'movzx edx, byte ptr [r14 + 0xc96]'),
        (0x6791D3,'call 0x14067aea0'),
        (0x6792D1,'mov rcx, r15'),
        (0x6792DD,'call 0x141845360'),
        (0x6674E5,'cmp byte ptr [r14 + 0x1210], 0'),
        (0x6674ED,'je 0x140667535'),
        (0x66750E,'call 0x14065f030'),
        (0x667538,'call 0x140679100'),
        (0x1845CED,'movss xmm0, dword ptr [r13 + 0x30]'),
        (0x1845CF3,'movss dword ptr [rbp + 0x48], xmm0'),
        (0x1845D42,'movss xmm0, dword ptr [r13 + 0x58]'),
        (0x1845D48,'movss dword ptr [rbp + 0x58], xmm0'),
        (0x1846014,'call 0x1400c5810'),
        (0xC58F1,'call 0x140c3c220'))]
    assert struct.unpack_from('<Q',native.image,0x2A943D8)[0] == BASE+0x3ED8930
    declaration=schemas.schema(0x808036BD)
    at=int(declaration['metadata_rva'],16)
    assert struct.unpack_from('<III',native.image,at+0x78) == (0x886B2C17,0x808038D8,8)
    execution=run(native,schemas,weapons)
    installed=production_fields(args.installation)
    OUT.mkdir(parents=True,exist_ok=True)
    functions=[]
    for rva in (0x67BDC0,0x67AD90,0x67AEA0,0x679100,0x666FD0,0x1845360,0xC5810,0xB02C80):
        path=OUT/(f'{rva:#x}-confirmed-input-path.asm')
        parts=native.dump(rva,path)
        functions.append(dict(rva=hex(rva),parts=parts,path=str(path),
            code_sha256=sha(b''.join(native.image[a:b] for a,b,_ in parts))))
    report=dict(status='PASS_bounded_input_ABI_and_request_metadata_early_cancel_incomplete',
        image=dict(path=str(native.path),sha256=native.sha256,base=hex(BASE),initialized_live_game=False),
        weapons=weapons,schemas=[schemas.schema(s) for s in (0x80802BCA,0x808034C5,0x808034B1,0x808036BD,0x808038D8)],
        native_instruction_checks=checks,functions=functions,execution=execution,production_field_audit=installed,
        actual_input_path='owned 2BCB/2BCA getter row7 -> 6D1A70 -> 2A16D0 -> 2A1720; 67AEA0 -> 679100 -> 1845360 -> 0C5810 -> C3C220',
        branch_1210='true: 65F030 queue path; false: 679100 request publication',
        clock_2C4='B02C80 computes a clamped integer-valued scalar from protected state+2C0 minus evaluate(+68)*+1F4; not a verified animation clock',
        request_types=['0x60','0x63'],request_type_is_activity_handler_subtype_verified=False,
        original_early_cancel_window_verified=False,production_contract_enabled=False,
        original_consumer_callees_stubbed=[],
        missing=['0C5810 actor+650 interface concrete request callback and accepted activity consumer',
            'owned 808038D8 request/action reference -> actual activity begin/end -> next-input acceptance predicate',
            'recovery/cancel clock producer, units and per-current-action to next-candidate acceptance boundary'],
        prohibited_inferences=['state+1210 is not named an unconditional attack allow flag',
            'state+2C4/1200/1204 are not interpreted as animation seconds',
            'request types 0x60/0x63 are not mapped to handler enum by integer equality',
            'inline scalars 0/-1 are not replaced by guessed clip fractions'])
    args.output.parent.mkdir(parents=True,exist_ok=True)
    args.output.write_text(json.dumps(report,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
    print(json.dumps(dict(status=report['status'],weapons=len(weapons),
        native_abi_cases=len(execution['input_abi']),selected_row_cases=len(execution['selected_row_return']),
        early_cancel=False,output=str(args.output))))


if __name__=='__main__':
    main()
