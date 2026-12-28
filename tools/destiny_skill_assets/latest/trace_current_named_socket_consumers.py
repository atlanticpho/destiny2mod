"""Trace current named socket consumers and execute only their local read block.

The scratch fixture distinguishes selected-row local data from the independently
composed query result. It does not execute query selection, providers or a game.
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
sys.path[:0] = [str(_project_path(ROOT / 'build/weapon-tools/python')), str(_project_path(ROOT / 'tools/weapon_pipeline'))]
from capstone import x86 as cx
from divinity_current_native_index import BASE, CurrentNativeIndex
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_MEM_READ
from unicorn.x86_const import UC_X86_REG_RSP


def ins_at(n, at, mnemonic, operands):
    i = next(n.md.disasm(n.image[at:at + 16], BASE + at))
    if (i.mnemonic, i.op_str) != (mnemonic, operands):
        raise ValueError(f'Current instruction mismatch at {at:X}')
    return dict(rva=f'{at:08X}', raw_hex=i.bytes.hex(), instruction=i.mnemonic + ' ' + i.op_str)


def native_local_read(n):
    first, end = 0x17E832E, 0x17E8349
    expected_instructions = [
        (0x17E832E, 'mov', 'rax, qword ptr [rsp + 0x100]'),
        (0x17E8336, 'movups', 'xmm3, xmmword ptr [rax]'),
        (0x17E8339, 'movaps', 'xmmword ptr [rsp + 0x60], xmm3'),
        (0x17E833E, 'movups', 'xmm13, xmmword ptr [rax + 0x10]'),
        (0x17E8343, 'movaps', 'xmmword ptr [rsp + 0x70], xmm13'),
    ]
    instructions = [ins_at(n, *row) for row in expected_instructions]
    cases = []
    for local in ([0., 0., 0., 1., 0., 0., 1.6600000858306885, .9999998807907104],
                  [0., 0., .6, .8, -3., 7., 11., .75]):
        composed = [1., 0., 0., 0., 31., 42., 53., 2.]
        u = Uc(UC_ARCH_X86, UC_MODE_64)
        page = (BASE + first) & ~4095
        u.mem_map(page, 4096)
        u.mem_write(BASE + first, n.image[first:end])
        scratch, sp, row = 0x51000000, 0x51001000, 0x51003000
        u.mem_map(scratch, 0x10000)
        u.mem_write(sp + 0xE0, struct.pack('<8f', *composed))
        u.mem_write(sp + 0x100, struct.pack('<Q', row))
        u.mem_write(row, struct.pack('<8f', *local))
        reads = []
        u.hook_add(UC_HOOK_MEM_READ, lambda _u, _access, address, size, _value, _user: reads.append(
            dict(address=hex(address), bytes=size)))
        u.reg_write(UC_X86_REG_RSP, sp)
        u.emu_start(BASE + first, BASE + end, count=16)
        actual = list(struct.unpack('<8f', u.mem_read(sp + 0x60, 32)))
        expected = list(struct.unpack('<8f', struct.pack('<8f', *local)))
        if actual != expected or actual == composed:
            raise ValueError('Current block did not exclusively select row-local data')
        cases.append(dict(local_fixture=expected, composed_fixture=composed,
                          actual=actual, memory_reads=reads))
    return dict(block=f'{first:08X}..{end:08X}', instructions=instructions,
                cases=cases, original_block_executed=True,
                query_or_provider_executed=False, game_execution=False,
                fixture_input_semantics='Only the query-result layout and data-read choice are exercised')


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    if a.out.exists():
        raise ValueError('Use a fresh directory; existing evidence is preserved')
    n = CurrentNativeIndex()
    baseline = _project_path(ROOT / 'build/current-actor-socket-contract-20261011/current_actor_socket_contract.json')
    b = baseline.read_bytes()
    if hashlib.sha256(b).hexdigest() != 'bd9f69f865802413c4ce0e1308b1de2cfc8745dcc945f2f4dc8172c85e0f6c86':
        raise ValueError('Current socket source contract changed')
    if json.loads(b)['current_image']['sha256'] != n.sha256:
        raise ValueError('Source and consumer images differ')
    reads = [(0xD82C08, 0x28938C8), (0x17E82F3, 0x28938C8), (0xD1B252, 0x29889C8)]
    globals_read = []
    for at, target in reads:
        i = next(n.md.disasm(n.image[at:at + 16], BASE + at))
        if not any(o.type == cx.X86_OP_MEM and o.mem.base == cx.X86_REG_RIP and
                   i.address + i.size + o.mem.disp == BASE + target for o in i.operands):
            raise ValueError('Current query-key source mismatch')
        if struct.unpack_from('<I', n.image, target)[0] != 0x973771A3:
            raise ValueError('Current query-key global differs from source socket hash')
        globals_read.append(dict(reader=f'{at:08X}', global_rva=f'{target:08X}', value='973771A3'))
    sites = [
        (0x17E8329, 'call', '0x140b9f230'),
        (0xD82C43, 'call', '0x140b9f230'),
        (0xD1B280, 'call', '0x140b9f230'),
        (0xD82D56, 'mov', 'rdx, qword ptr [rbp - 0x30]'),
        (0xD82D77, 'movups', 'xmm4, xmmword ptr [rdx + 0x10]'),
        (0xD82D7E, 'movups', 'xmm7, xmmword ptr [rdx]'),
        (0xD82D9D, 'movsxd', 'rax, dword ptr [rdx + 0x24]'),
        (0xD1B2F6, 'movaps', 'xmm2, xmmword ptr [rbp + 0x70]'),
        (0xD1B3C0, 'movaps', 'xmm0, xmmword ptr [rbp + 0x80]'),
    ]
    instructions = [ins_at(n, *row) for row in sites]
    audit = native_local_read(n)
    a.out.mkdir(parents=True)
    for fn in (0xB9F230, 0x1646550, 0xD82770, 0x17E80E0, 0xD1A9A0,
               0x3F0960, 0xD7EAD0):
        n.dump(fn, a.out / 'asm' / f'{fn:08X}.asm')
    report = dict(
        scope='Current named socket query and concrete read choices; no live skill or FP/TP attribution',
        current_image=dict(path=str(n.path), sha256=n.sha256),
        tool_sha256=hashlib.sha256(_project_path(Path(__file__)).read_bytes()).hexdigest(),
        source_contract=dict(path=str(baseline), sha256=hashlib.sha256(b).hexdigest()),
        query_key_reads=globals_read, source_name_hash='973771A3', exact_fnv_preimage='fp_camera',
        source_literal_string_verified=False, selected_instructions=instructions,
        query_contract='B9F230 calls635DF0 with EDX=3, resolves its returned component and adds30, then B9DF90; selector semantics and actual runtime provider remain unobserved',
        concrete_consumers=[
            dict(entry='17E80E0', caller='D7EAD0', query_call='17E8329', result='rsp+E0',
                 source='result+20 selected-row pointer; local row+0 rotation and row+10 translation/scale',
                 read_block_audit='native_local_read'),
            dict(entry='D82770', caller='3F0960', query_call='D82C43', result='rbp-50',
                 source='result+20 selected-row pointer; local row+0/+10 and parent row+24',
                 conditions='query count>0, rig node valid,74B3C0 succeeds; protected preceding logic not executed'),
            dict(entry='D1A9A0', query_call='D1B280', result='rbp+70',
                 source='result+0/+10 provider-composed transform',
                 space='Absolute model/world/view semantics remain unverified'),
        ],
        native_local_read=audit,
        confirmed=dict(current_named_hash_to_query_static_connection=True,
                       current_selected_row_local_read_block_executed=True,
                       current_local_and_composed_read_choices_distinguished=True),
        unresolved=dict(actual_selected_source_row_observed=False,
                        dynamic_provider_executed=False,
                        skill_first_person_animation_binding_verified=False,
                        skill_third_person_animation_binding_verified=False,
                        root_and_world_space_verified=False,
                        whole_consumer_executed=False,
                        mod_integrated=False,in_game_verified=False),
        boundary='The scratch block cannot prove query success, actual provider, camera override, skill view selection or visual equivalence',
    )
    path = a.out / 'current_named_socket_consumers.json'
    path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf8')
    print(json.dumps(dict(path=str(path), sha256=hashlib.sha256(path.read_bytes()).hexdigest(),
                          current_reader_cases=len(audit['cases']), skill_view_binding_verified=False)))


if __name__ == '__main__':
    main()
