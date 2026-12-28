"""Retain the complete Solar Grenade group graph and current native dispatch.

Static source decoding only. It never evaluates a channel, starts a work node,
runs a native instruction, renders an effect, or admits the skill for testing.
"""
import argparse
import hashlib
import json
import struct
from pathlib import Path

from close_solar_grenade_work_clocks import SOURCES, CurrentNativeIndex, BASE, pin
from source_fire_effects import sequence_nodes


def predicate(data, owner, field):
    relative = struct.unpack_from('<q', data, owner + field)[0]
    if not relative:
        return None
    at = owner + field + relative
    if at < 4 or at + 16 > len(data):
        raise ValueError('Predicate leaves its original resource')
    kind = data[at]
    size = 24 if kind == 3 else 16
    if at + size > len(data):
        raise ValueError('Incomplete original group predicate')
    result = dict(offset=at, schema=f'{struct.unpack_from("<I", data, at-4)[0]:08X}',
                  kind=kind, raw=data[at:at+size].hex())
    if kind == 0:
        low, high, channel = struct.unpack_from('<ffi', data, at+4)
        result.update(minimum=low, maximum_exclusive=high, source_channel_index=channel,
                      consumer='10E8680: ctx+108 row48+138 graph and +13C scalar index')
    return result


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    args = ap.parse_args()
    if args.out.exists():
        raise FileExistsError('Use a fresh source evidence directory')
    args.out.mkdir(parents=True)
    native = CurrentNativeIndex()
    expected_tables = {
        0x10E9270: (0x10E901E, 0x10E8F4E, 0x10E90EF, 0x10E8FD2,
                    0x10E8F4E, 0x10E8F4E, 0x10E91EB),
        0x10ED5CC: (0x10ED350, 0x10ED31E, 0x10ED3ED, 0x10ED341,
                    0x10ED31E, 0x10ED31E, 0x10ED3F9),
    }
    tables = {}
    for at, expected in expected_tables.items():
        actual = struct.unpack_from('<7I', native.image, at)
        if actual != expected:
            raise ValueError('Current source group jump table changed')
        tables[f'{at:08X}'] = [f'{x:08X}' for x in actual]
    snapshots = []
    for rva in (0x10E8680, 0x10E8A30, 0x10E8D50, 0x10EA040, 0x10EA430,
                0x10EAD60, 0x10EC1C0, 0x10EC2E0, 0x10ECDD0, 0x10ED290,
                0x10EEC40, 0x10E7D40, 0x10EE070, 0x10EBB90):
        p = args.out/f'{rva:08X}.asm'
        native.dump(rva, p)
        snapshots.append(pin(p))
    expected_ins = {
        0x10E8F20: 'call 0x1410e8680',
        0x10E8F8D: 'call 0x1410eec40',
        0x10E907D: 'call 0x1410ead60',
        0x10E90A3: 'inc dword ptr [rsi + 0x20]',
        0x10ED32A: 'sub dword ptr [rdi + 0x20], eax',
        0x10ED39B: 'call 0x1410ead60',
        0x10ED4A6: 'call 0x141647370',
        0x10ED4F9: 'comiss xmm1, dword ptr [rsi + 0x40]',
        0x10ED504: 'comiss xmm0, xmm1',
        0x10ED519: 'mov byte ptr [rdi + 0x20], 1',
        0x10ED555: 'mov qword ptr [rdi + 8], rcx',
        0x10ED5BC: 'call 0x1410eec40',
        0x10EA5BC: 'call qword ptr [rdx + rbx + 0x30]',
        0x10EA5DA: 'jbe 0x1410ea632',
        0x10EA5E9: 'mov qword ptr [rbp + 8], rbx',
        0x10EA6F8: 'inc byte ptr [rax + 0x19]',
        0x10EA881: 'call 0x1410ed290',
        0x10EA892: 'call 0x1410ec2e0',
    }
    exact = {}
    for at, wanted in expected_ins.items():
        ins = next(native.md.disasm(native.image[at:at+15], BASE+at))
        actual = ins.mnemonic+' '+ins.op_str
        if actual != wanted:
            raise ValueError(f'Current source changed at {at:X}: {actual}')
        exact[f'{at:08X}'] = actual
    sequences = []
    for tag, path in SOURCES.items():
        data = Path(path).read_bytes()
        groups = []
        nodes = sequence_nodes(data)
        for node in nodes:
            if node['group'] != 'group':
                continue
            at = node['offset']
            kind, repeats, repeat_forever, entity_selector = data[at+28:at+32]
            if kind not in (0, 1, 6):
                raise ValueError('Solar source acquired an unclosed group kind')
            relative = struct.unpack_from('<q', data, at+40)[0]
            count = struct.unpack_from('<I', data, at+32)[0]
            pointer = at+56+relative if relative else 0
            if count and (not pointer or pointer+count*4 > len(data)):
                raise ValueError('Child array leaves its original resource')
            packed = struct.unpack_from(f'<{count}I', data, pointer) if count else ()
            children = []
            for value in packed:
                child_type = 'work' if value & 255 else 'group'
                child_index = value >> 16
                match = [n for n in nodes if n['group'] == child_type and n['index'] == child_index]
                if len(match) != 1:
                    raise ValueError('Child reference has no unique source body')
                child = match[0]
                flags = struct.unpack_from('<I', data, child['offset']+8)[0]
                children.append(dict(kind=child_type, index=child_index, flags=flags,
                                     blocking=(flags & 1) == 0, packed=f'{value:08X}'))
            group = dict(node, native_kind=kind, flags=struct.unpack_from('<I', data, at+8)[0],
                         delay_range=list(struct.unpack_from('<2f', data, at+12)),
                         duration_range=list(struct.unpack_from('<2f', data, at+20)),
                         repeat_count=repeats, repeat_forever=bool(repeat_forever),
                         start_predicate=predicate(data, at, 48),
                         finish_predicate=predicate(data, at, 56), children=children,
                         dispatch={0:'serial', 1:'parallel', 6:'channel-range latch'}[kind])
            if kind == 6:
                low, high, channel, name, restart, transform = struct.unpack_from('<ffII2B', data, at+64)
                group['channel_gate'] = dict(minimum=low, maximum_exclusive=high,
                    source_channel_index=channel, name_hash=f'{name:08X}',
                    entity_selector=entity_selector, restart_children=bool(restart),
                    source_transform=bool(transform), provider_closed=False)
            groups.append(group)
        sequences.append(dict(tag=tag, source=pin(path), groups=groups))
    report = dict(schema=1, tool=pin(__file__), native_image_sha256=native.sha256,
        jump_tables=tables, exact_native_instructions=exact, native_snapshots=snapshots,
        sequences=sequences,
        original_semantics={
            'kind0':'start ordered children until the first blocking active child; child completion resumes the cursor',
            'kind1':'start all children in source order; count only blocking active children',
            'kind6':'start no children until source low<=channel.x<high; leave range clears latch and clock; +50 controls restart',
            'work_tick':'update callback first; positive clock is decremented without same-tick completion; only an already-zero clock ends or starts a delayed node',
            'frame_order':'ascending active work indices, then ascending active group indices; source insertion/removal adjusts the iteration cursors',
            'zero_duration':'10E7D40 still registers work, marks running, invokes start, and returns true',
            'repeats':'source group +1E allows indefinite repeats; otherwise +1D caps iterations; no guessed loop cap',
        },
        remaining=['actual channel providers and entity ownership',
                   'current runtime settings 0285DE60/0285DE74 provenance',
                   'all work-kind callbacks and full skill lifecycle integration'],
        source_only=True, native_code_executed=False, VM_run=False, GL_run=False, MC_run=False,
        complete_skill=False, full_skill_test_allowed=False)
    p = args.out/'report.json'
    p.write_text(json.dumps(report, indent=2)+'\n', encoding='utf8')
    print(json.dumps(pin(p)))


if __name__ == '__main__':
    main()
