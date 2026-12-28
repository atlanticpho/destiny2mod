"""Read-only source and disassembly contract for Solar terminal9 feedback.

This decodes serialized resources and instruction bytes only. It never invokes
native callbacks, runs a VM, compiles Java, or admits the skill to runtime.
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

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT / 'build/weapon-tools/python')), str(_project_path(ROOT / 'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import BASE, CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import array, resource
import prepare_solar_grenade_field_owner as source_base

SOURCES = {
    '80A5A754': _project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80A5A754.bin')),
    '80A5A752': _project_path(Path('E:/A2/solar_grenade_a752_20261013_run1/raw/80A5A752.bin')),
    '80C3A44C': _project_path(Path('E:/A2/solar_grenade_a752_audio_more_20261013_run1/raw/80C3A44C.bin')),
}


def pin(path):
    path = _project_path(Path(path))
    blob = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(blob), sha256=hashlib.sha256(blob).hexdigest())


def require(value, message):
    if not value:
        raise ValueError(message)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    require(not args.out.exists(), 'Fresh static evidence directory required')
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    definitions = {}
    for tag in ('80803F70', '80803F71', '8080211C', '8080211D', '8080211E', '808031DE', '80803004', '80803005', '80804099', '808091B3', '80803FF7'):
        row = schemas.schema(tag)
        definitions[tag] = dict(schema=row, fields=declared_fields(schemas, row))
    b = SOURCES['80A5A752'].read_bytes()
    a754 = SOURCES['80A5A754'].read_bytes()
    require(resource(b, 24) == (0x80803F70, 224), 'A752 definition moved')
    require(resource(a754, 24) == (0x80802AA1, 3312), 'A754 definition moved')
    require(struct.unpack_from('<I', a754, 3312 + 0x1D0)[0] == 0x80A5A752,
            'Terminal9 source fallback changed')
    fields = definitions['80803F70']['fields']['fields']
    require(any(x['byte_offset'] == 192 and x['type_handle'] == '8080211C' for x in fields), '211C field moved')
    require(any(x['byte_offset'] == 272 and x['type_handle'] == '80803F71' for x in fields), '3F71 field moved')
    require(b[224 + 272:224 + 288] == bytes(16), 'A752 3F71 is no longer authored zero')
    list_at = 224 + 192
    require(struct.unpack_from('<I', b, list_at + 8)[0] == 0, '211C inherited 91B3 predicate count changed')
    rows = array(b, list_at + 32, 24)
    require(rows == [720], 'A752 211E rows changed')
    header = list_at + 40 + struct.unpack_from('<q', b, list_at + 40)[0]
    require(header == 704 and struct.unpack_from('<QI', b, header) == (1, 0x8080211E), '211E typed header changed')
    ref_at = rows[0] + 8
    handle, packed, hash64 = struct.unpack_from('<IIQ', b, ref_at)
    require((handle, packed, hash64) == (0xFFFFFFFF, 0, 0x94F4CA9723ED0000), '211E feedback reference changed')
    with sqlite3.connect((source_base.SK / 'package_index.sqlite3').as_uri() + '?mode=ro', uri=True) as database:
        resolution = database.execute('select hash32,class,package,record_offset from hash64 where hash64=?',
                                      (f'{hash64:016X}',)).fetchall()
    require({(r[0], r[1]) for r in resolution} == {(0x80C3A44C, 0x808031DE)}, 'Feedback hash64 resolution differs')
    type_slot = 0x2A810B0
    descriptor = struct.unpack_from('<Q', native.image, type_slot)[0]
    require(descriptor == int(definitions['808031DE']['schema']['native_identities'][0]['descriptor'], 16),
            '848F90 feedback branch is not a 31DE type comparison')

    checks = {
        0xBD8800: 'mov qword ptr [rbp - 0x4c], 0xffffffffffffffff',
        0xBD8AFC: 'lea rax, [rbp - 0x4c]',
        0xBD8B23: 'call 0x14084dbc0',
        0xBD8BA0: 'lea r8, [rbp - 0x80]',
        0xBD8BCA: 'call 0x140bde460',
        0x84DBDA: 'mov rax, qword ptr [rip + 0x222a27f]',
        0x84DC10: 'call 0x140643220',
        0x84DC64: 'mov ebx, dword ptr [rcx + rax + 0x24]',
        0x84DC84: 'cmp dword ptr [rdi + 0x3c], -1',
        0x84DC90: 'cmp ebx, -1',
        0x84DC99: 'movzx eax, word ptr [rdi + 0x3c]',
        0x84DCB9: 'call 0x140643220',
        0x84DD0D: 'mov ebx, dword ptr [rcx + rax + 0x24]',
        0x84DD11: 'mov r8d, dword ptr [rdi + 0x38]',
        0x84DD82: 'call 0x1408480d0',
        0x848124: 'mov dword ptr [r15], ecx',
        0xBD4BB9: 'lea rcx, [r14 + 0x34]',
        0xBD4BDA: 'mov qword ptr [rsp + 0x78], rcx',
        0xBD4DB5: 'mov rax, qword ptr [rsp + 0x328]',
        0xBD4DC1: 'mov qword ptr [rsp + 0xc8], rax',
        0xBD504B: 'mov rax, qword ptr [rsp + 0xc8]',
        0xBD506A: 'mov qword ptr [rsp + 0xb8], rax',
        0x1724D5A: 'mov rax, qword ptr [rsp + 0x138]',
        0x1724D7A: 'mov qword ptr [rbx + 0xf0], rax',
        0xBD1F26: 'mov r8d, 0x5a0',
        0xBD1F2F: 'call 0x141aafe5c',
        0xBD1F95: 'lea rax, [rbp - 0x60]',
        0xBD1F9C: 'mov qword ptr [rsp + 0x28], rax',
        0xBD1FAF: 'call 0x140be0f80',
        0xBE104E: 'mov r9, qword ptr [rsp + 0xb8]',
        0xBE106B: 'call 0x140bdb320',
        0xBDB34E: 'mov rsi, r9',
        0xBDB3A7: 'lea r9, [rsi + 0x10]',
        0xBDB3B9: 'call 0x140bdbeb0',
        0xBDBEE7: 'mov qword ptr [rbp - 0x68], r9',
        0xBDC503: 'mov rax, qword ptr [rbp - 0x68]',
        0xBDC50F: 'mov qword ptr [rsp + 0x28], rax',
        0xBDC51F: 'call 0x140bd8690',
        0xBD4978: 'mov r10d, dword ptr [rdi + 0x310]',
        0xBD4997: 'cmp ebx, dword ptr [rdx + rdi + 0x358]',
        0xBD49A0: 'cmp eax, dword ptr [rdx + rdi + 0x354]',
        0xBD49A9: 'cmp r8d, dword ptr [rdx + rdi + 0x35c]',
        0xBD49C8: 'cmp r9d, 6',
        0xBD49D6: 'add rdx, 0x314',
        0xBD49E6: 'lea rcx, [r14 + 0x34]',
        0xBD49F9: 'movups xmmword ptr [rdx], xmm0',
        0xBD4AF7: 'addss xmm2, dword ptr [rax + rdi + 0x360]',
        0xBD4B00: 'inc dword ptr [rax + rdi + 0x378]',
        0xBD4B2F: 'cmp edx, 0xc',
        0xBD206E: 'cmp dword ptr [rbp + 0x2c0], ebx',
        0xBD2083: 'lea rdx, [rbp + 0x2c4]',
        0xBD208A: 'imul rcx, rax, 0x68',
        0xBD20A1: 'mov qword ptr [rsp + 0x78], rdx',
        0xBD211B: 'call 0x140bd4d30',
        0xBD21CE: 'call 0x140bda4a0',
        0xBD3A0A: 'mov r12d, dword ptr [rcx + 8]',
        0xBD3C41: 'mov rax, qword ptr [rip + 0x1ea45c0]',
        0xBD3C4D: 'call 0x1414183b0',
        0xBD3C54: 'je 0x140bd439d',
        0xBD41DE: 'call 0x140bd4870',
        0xBD4393: 'call 0x140bd4870',
        0xBD4C2C: 'call 0x140bd4d30',
        0xBD5139: 'call 0x141724c40',
        0xBD515C: 'call 0x141742f20',
        0x1724CCE: 'call 0x140edae80',
        0x1742F53: 'mov rax, qword ptr [rdx + 0xf0]',
        0x1742FA3: 'call 0x140ed3e40',
        0xED414D: 'call 0x140848f90',
        0xEDC926: 'mov rdx, qword ptr [rax + 0x18]',
        0xEDC931: 'mov qword ptr [r14 + 8], rdx',
        0xEDB6D0: 'mov rdx, qword ptr [rcx + 8]',
        0xEDB6D9: 'lea rax, [rdx + 0xc0]',
        0x84B14C: 'call 0x140edb6d0',
        0x84B16A: 'call 0x140ba38e0',
        0x84B177: 'mov eax, dword ptr [rdi + 0x20]',
        0x84B1A0: 'mov rax, qword ptr [r13 + 0x28]',
        0x84B1BD: 'lea rax, [rcx + 0x18]',
        0x84B1CB: 'mov ebx, dword ptr [rax]',
        0x84B216: 'call 0x1404038e0',
        0x84B21B: 'mov rax, qword ptr [rip + 0x2235e8e]',
        0x84B227: 'jne 0x14084b26c',
        0x84B22D: 'mov r9d, ebx',
        0x84B23C: 'mov r8, rbx',
        0x84B23F: 'mov rdx, r15',
        0x84B262: 'call 0x1416eb590',
        0x84B383: 'add rdi, 0x18',
        0xBA3925: 'jmp 0x140ba3930',
        0xBA3991: 'cmp dword ptr [rdi + 8], ebx',
        0xBA3994: 'jle 0x140ba39dd',
        0xBA39DD: 'mov al, 1',
        0x16EB5D0: 'mov esi, r9d',
        0x16EB642: 'mov r13d, dword ptr [rax + 0x60]',
        0x16EB7C1: 'call 0x141811040',
        0x16EB7C9: 'mov dword ptr [rbp - 0x10], esi',
        0x16EBB88: 'mov edx, 0xffffffff',
        0x16EBB91: 'mov ecx, r13d',
        0x16EBB83: 'mov byte ptr [rsp + 0x38], 1',
        0x16EBBA7: 'call 0x140e88e70',
        0x13DCF0: 'cmp dword ptr [rcx], -1',
        0x13DCF3: 'setne al',
        0xE88E94: 'call 0x14013dcf0',
        0xE88EFA: 'call 0x141919ff0',
        0x191AFF6: 'call 0x14191b090',
        0x191B070: 'call 0x14191b090',
        0x191A0DD: 'mov dword ptr [rax + 0x10], 1',
        0x191A125: 'mov rax, qword ptr [rsp + 0xb0]',
        0x191A165: 'call 0x141919920',
        0x191B18E: 'call 0x141743780',
        0x191B193: 'movss xmm0, dword ptr [rsp + 0x2bc]',
        0x191B19C: 'comiss xmm0, dword ptr [rip + 0x884c09]',
        0x191B1A3: 'jbe 0x14191b1b2',
        0x191B313: 'mov ecx, 1',
        0x191B318: 'cmp eax, ecx',
        0x191B33E: 'jne 0x14191b3b6',
        0x191B388: 'xor ecx, ecx',
        0x191B38A: 'cmp eax, ecx',
        0x191B3B0: 'je 0x14191cc13',
        0x191B3D0: 'movzx eax, byte ptr [rax + 1]',
        0x191B3D7: 'and eax, 1',
        0x174384A: 'call 0x140ed4bd0',
        0xED521A: 'movss dword ptr [rbx + 0x1c], xmm0',
        0x191B2A0: 'imul rcx, rcx, 0x24',
        0x191C346: 'call 0x140580080',
        0x191C4F5: 'call 0x140a03060',
        0x191C6CD: 'call 0x140e89c10',
        0x191CC0C: 'call 0x1409ffd00',
    }
    instructions = {}
    for rva, expected in checks.items():
        ins = next(native.md.disasm(native.image[rva:rva + 15], BASE + rva))
        actual = ins.mnemonic + ' ' + ins.op_str
        require(actual == expected, f'Instruction differs at {rva:08X}: {actual}')
        instructions[f'{rva:08X}'] = dict(instruction=actual, bytes=ins.bytes.hex())
    require(struct.unpack_from('<f', native.image, 0x219FDAC)[0] == 0.0, 'Row state threshold changed')
    feedback = SOURCES['80C3A44C'].read_bytes()
    feedback_rows = array(feedback, 8, 36)
    require([(feedback[at], feedback[at + 1]) for at in feedback_rows] == [(0, 2), (1, 2)],
            'A752 feedback modes/flags changed')
    args.out.mkdir(parents=True)
    dump_paths = []
    for rva in (0xBD3950, 0xBD4870, 0xBD4D30, 0x1724C40, 0xEDAE80, 0x1742F20,
                0xED3E40, 0xEDC810, 0x848F90, 0x16EB590, 0xE88E70, 0x1919FF0, 0x191B090, 0xBA3930,
                0x1919920, 0x1743780, 0xED4BD0, 0xBD8690, 0x84DBC0, 0x8480D0,
                0xBD1E80, 0xBE0F80, 0xBDB320, 0xBDBEB0, 0xEDB2A0, 0xEDC220):
        dest = args.out / f'{rva:08X}.asm'
        native.dump(rva, dest)
        dump_paths.append(pin(dest))
    for begin, end in ((0xEDB6D0, 0xEDB6E5), (0xBA38E0, 0xBA392B), (0x13DCF0, 0x13DCF7), (0x1811040, 0x18110A6)):
        leaf = [f'{ins.address:X}: {ins.mnemonic} {ins.op_str}'
                for ins in native.md.disasm(native.image[begin:end], BASE + begin)]
        require(leaf[-1].endswith(': ret '), 'Leaf boundary differs')
        dest = args.out / f'{begin:08X}.asm'
        dest.write_text('\n'.join(leaf) + '\n', encoding='utf8')
        dump_paths.append(pin(dest))
    contract = dict(
        schema=1, item=2216698406, source_only=True,
        image=pin(native.path), tool=pin(__file__), sources={tag: pin(path) for tag, path in SOURCES.items()},
        compiler_declarations=definitions, instructions=instructions, static_disassembly=dump_paths,
        source_feedback=dict(body_schema='80803F70', body_offset=224, field_type='8080211C', field_offset=192,
            embedded_offset=list_at, array_field_offset=32, array_header=header, row_schema='8080211E',
            row_stride=24, rows=rows, reference_offset=ref_at, raw_reference=b[ref_at:ref_at + 16].hex(),
            hash64=f'{hash64:016X}', resolved_tag='80C3A44C', resolved_schema='808031DE', resolution=resolution),
        source_selection_java=pin(_project_path(ROOT / 'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarTerminalFeedback.java')),
        source_aggregation_java=pin(_project_path(ROOT / 'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarTerminalAggregation.java')),
        authored_3F71=dict(field_offset=272, file_offset=496, bytes=b[496:512].hex(),
            no_feedback_hash64_at_this_field=True),
        terminal_type_branch=dict(type_slot='02A78208', schema='80803F70',
            yes='BD3950 business branch -> BD4870; immediate processing calls BD4D30 -> 1724C40 -> 1742F20',
            no='BD439D generic late-reference path; A41D90/CCFB00/641D60 is not the sole A752 path',
            aggregate_queue='BD4870 may append to a supplied aggregation context instead of calling BD4D30 immediately'),
        receiver_branch=dict(entry='1742F20',
            yes='request+F0 points to a valid receiver handle -> ED3E40 -> 848F90',
            no='request+F0 invalid handle -> EDB2A0/EDC220 fallback',
            contact_record='BD8690 frame-80; receiver block starts +34 at frame-4C, initially invalid',
            producer='qualifying collision ->84DBC0 ->8480D0; output+0 preserves the receiver handle',
            interface_schema='80803FF7', type_slot='02A77E60', descriptor='143EA8080',
            selection='query contact actor, then actor+3C parent chain until valid interface definition+24 handle',
            pointer_flow='BD4870 contact+34 -> BD4D30 arg16 -> 1724C40 arg24 -> request+F0',
            protected_prologue_feasibility_closed=False),
        owned_tick_aggregation=dict(
            allocation='BD1E80 clears 0x5A0 local bytes at frame-60 each update',
            parameter_flow='local base ->BE0F80 arg6 ->BDB320 R9 ->BDBEB0 R9=base+10 ->BD8690 arg6 ->BD3950 arg5 ->BD4870 arg8',
            aggregator_offset_from_local_base=16, group_count_offset=0x310, group_rows_offset=0x314,
            group_stride=0x68, group_capacity=6, geometry_capacity=12,
            matching_key=['actor argument', 'material name from7FC700', 'A752 loaded resource handle'],
            receiver_block='first 64 bytes of each group copy original contact+34',
            accumulation='sum BDE2D0 amounts at group+4C, AND boolean+50, increment count+64; retain first metadata',
            overflow='a new seventh distinct group processes immediately; existing six groups continue accumulating',
            representative='index at insertion, clamped to11 once 12 geometry rows exist',
            flush='after all active targets, BD2080 iterates group insertion order and BD211B calls BD4D30 with retained receiver block',
            subsequent_geometry_pass='BD2140 iterates stored contacts in insertion order ->BDA4A0',
            independent_A752_actor_creation=False),
        feedback_dispatch=dict(entry='848F90', field_accessor='EDB6D0 -> request+8 definition +C0',
            predicate=dict(entry='BA38E0 -> BA3930', source_schema='808091B3',
                source_offset=list_at, authored_mode_byte=b[list_at], authored_condition_count=0,
                result=True, proof='BA3991 count+8 == 0 -> BA3994 -> BA39DD mov al,1'),
            iteration='count+20, relative header+28, reference starts at header+18, row stride18',
            loaded_reference_required=True, type_slot=f'{type_slot:08X}', type_descriptor=f'{descriptor:X}',
            accepted_type='808031DE', call='84B262 -> 16EB590 -> E88E70 -> 1919FF0 -> 191B090',
            params_at_84B262=dict(ecx='target actor', rdx='damage request', r8='damage context', r9d='resolved 31DE handle'),
            params_at_16EBBA7=dict(ecx='target actor +98 component, resolved +60 handle or -1',
                edx=-1, r8='feedback parameters initialized by 1811040 with 31DE handle at +0',
                r9='damage context', validity_gate='E88E70 -> 13DCF0 requires feedback parameter handle != -1'),
            row_consumers={'4': 'A03060', '8': '9FFD00', '12': '580080', '20': 'E89C10'}),
        authored_row_selection=dict(rows=[dict(ordinal=i, offset=at, mode=feedback[at], flags=feedback[at + 1])
                for i, at in enumerate(feedback_rows)],
            predicate='successful 1743780 (3FF7 query -> ED4BD0) output+1C > 0.0',
            predicate_semantic_name=None, threshold_constant_rva='0219FDAC', threshold=0.0,
            when_true='exclude mode1, admit authored row0', when_false='exclude mode0, admit authored row1',
            simultaneous_authored_rows=False,
            flags='191B3D0 tests bit0 only for its early caller-flag gate; both authored flags2 have bit0 clear',
            failed_1743780_output_not_replaced_with_invented_default=True),
        recipient_expansion=dict(entry='1919FF0', actual_input_edx=-1,
            behavior='1919920 fills parallel recipient-index and reference arrays with capacity1; loop dispatches each admitted recipient',
            no_recipients='no 191B090 call on the EDX=-1 path',
            fixed_world_or_all_actor_recipient_not_assumed=True),
        remaining=[
            'BD3950, 1742F20 and ED3E40 relocated/protected prologue reachability is not proved by these business bodies',
            '31D8/31C2/31C7/31D3 parameter scales and clocks still need their selected native consumer joins',
        ],
        explicit_MC_bridge_inputs=[
            'original owner mapping and world contact geometry/admission',
            'contact actor/parent chain, 3FF7 interface lookup and definition+24 receiver handle',
            '8480D0 receiver partition/material result, without inventing a receiver on failure',
            '1919920 recipient/reference pairs (capacity1), actor transforms and scene routing',
            'successful1743780 output+1C; failed query is not assigned a fabricated zero',
        ],
        native_executed=False, VM_run=False, compiled=False, GL_run=False, MC_run=False,
        runtime_admitted=False, complete_skill=False)
    out = args.out / 'a752_dispatch_contract.json'
    out.write_text(json.dumps(contract, ensure_ascii=False, indent=2) + '\n', encoding='utf8')
    print(json.dumps(dict(contract=pin(out), instruction_count=len(instructions),
                         feedback_field='3F70+C0:211C', source_only=True), ensure_ascii=False))


if __name__ == '__main__':
    main()
