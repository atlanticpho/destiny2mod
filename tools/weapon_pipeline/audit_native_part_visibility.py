"""Run the original SK2999 per-view part filter and its draw callback offline.

Uses synthetic resource handles, stage tables and ownership inputs, with actual
exported part flags/visibility indices. Does not attach to a game or modify assets.
The native executable is old; testing modern part inputs is not a modern runtime
capture. No native filtering instructions are replaced or stubbed.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import hashlib
import json
import struct
from pathlib import Path

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64
from unicorn.x86_const import (
    UC_X86_REG_RAX, UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R8,
    UC_X86_REG_R9, UC_X86_REG_RIP, UC_X86_REG_RSP,
)

SHA = '05e1003488d03739f2e9dd7f563f751a8f77bcfe6deee77a8439530ef3b6e26c'
BASE = 0x140000000


def audit(image, source):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    blob = Path(image).read_bytes()
    if hashlib.sha256(blob).hexdigest() != SHA:
        raise ValueError('Unsupported original executable')
    rows = json.loads(Path(source).read_text(encoding='utf-8-sig'))
    u = Uc(UC_ARCH_X86, UC_MODE_64)
    u.mem_map(BASE, (len(blob) + 4095) & ~4095)
    u.mem_write(BASE, blob)
    stack, data, stop = 0x50000000, 0x51000000, 0x52000000
    for p in (stack, data, stop):
        u.mem_map(p, 0x10000)

    def write(at, fmt, *values):
        u.mem_write(at, struct.pack(fmt, *values))

    def call(rva, *args):
        sp = stack + 0xff08
        u.reg_write(UC_X86_REG_RSP, sp)
        write(sp, '<Q', stop)
        for reg, value in zip((UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R8, UC_X86_REG_R9), args):
            u.reg_write(reg, value)
        for i, value in enumerate(args[4:]):
            write(sp + 0x28 + i * 8, '<Q', value)
        u.emu_start(BASE + rva, stop, count=100000)
        assert u.reg_read(UC_X86_REG_RIP) == stop, 'Native function did not return'
        return u.reg_read(UC_X86_REG_RAX) & 255

    cases = []
    for entity in sorted({r['entity'] for r in rows}):
        parts = sorted((r for r in rows if r['entity'] == entity), key=lambda r: r['part'])
        assert {r['mesh'] for r in parts} == {0}, 'Fixture currently supports one mesh per entity'
        indices = [r['unk16'] | r['unk17'] << 8 for r in parts]
        count = (max(indices) + 32) & ~31
        size = count // 8
        assert size <= 100
        for mode, mask, name in ((2, 1, 'first_person_player'), (3, 4, 'first_person_iron_sight'), (4, 0, 'view_4_unchanged')):
            for owned in (False, True):
                for initially_hidden in (False, True):
                    u.mem_write(data, bytes(0x10000))
                    obj, descriptors, root, model = data, data + 0x1000, data + 0x2000, data + 0x3000
                    mesh, source_bits, array_header = data + 0x4000, data + 0x5000, data + 0x6000
                    view, output, draw_context = data + 0x8000, data + 0x9000, data + 0xa000
                    # Native resource descriptor bucket 0: handles 0 and 1.
                    write(BASE + 0x2439c70, '<Q', data + 0xf000)
                    write(data + 0xf000, '<Q', descriptors)
                    write(descriptors + 8, '<Q', root)
                    write(descriptors + 0x30, '<I', 0x1000)
                    write(root + 0x1dc, '<I', 1)
                    write(model + 0x30, '<I', count)
                    write(model + 0x10, '<Q', 1)
                    write(model + 0x18, '<Q', mesh - (model + 0x28))
                    write(mesh + 0x20, '<Q', array_header - (mesh + 0x20))
                    # Stage does not affect this filter: one populated range,
                    # 22 empty ranges, all source records retained in order.
                    write(mesh + 0x28, '<24H', 0, *([len(parts)] * 23))
                    write(obj + 0x178, '<Q', source_bits - 0x10 - (obj + 0x178))
                    write(obj + 0x24, '<I', 123)
                    write(view + 0x260, '<II', 1, 123 if owned else 456)
                    baseline = (1 << count) - 1
                    if initially_hidden:
                        baseline &= ~(1 << indices[0])
                    u.mem_write(source_bits, baseline.to_bytes(size, 'little'))
                    for i, (part, index) in enumerate(zip(parts, indices)):
                        at = array_header + 0x10 + i * 0x20
                        write(at + 0x14, '<HHH', part['external_identifier'], index, part['flags'] & 0xffff)
                    assert call(0x1226b20, obj, mode, view, count, output) == 1
                    actual = int.from_bytes(u.mem_read(output, size), 'little')
                    expected = baseline
                    if owned and mask:
                        for part, index in zip(parts, indices):
                            if not part['flags'] & mask:
                                expected &= ~(1 << index)
                    assert actual == expected, (entity, mode, owned, initially_hidden, actual, expected)
                    write(draw_context + 0x20, '<Q', output)
                    outcomes = []
                    for i, (part, index) in enumerate(zip(parts, indices)):
                        visible = bool(call(0x1188a20, draw_context, 0, array_header + 0x10 + i * 0x20))
                        assert visible == bool(expected >> index & 1)
                        outcomes.append(dict(part=part['part'], stage=part['stage'], lod=part['lod'],
                                             flags=hex(part['flags']), visibility_index=index, visible=visible))
                    cases.append(dict(entity=entity, view=mode, view_name=name, locally_owned=owned,
                                      initial_first_part_hidden=initially_hidden, parts=outcomes))
    names = {}
    for address in (0x1c47db0, 0x1c47dd0, 0x1c47df0):
        names[hex(address)] = blob[address:blob.index(b'\0', address)].decode('ascii')
    return dict(image_sha256=SHA, original_functions=['1226B20', '1188A20'], native_code_stubs=[],
                source_fields=str(source), view_name_strings=names, cases=cases,
                latest_executable_tested=False, gameplay_visual_verified=False,
                conditions='Filter applies only to locally selected objects in player/iron views; pre-hidden parts remain hidden.')


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('image', type=Path)
    p.add_argument('source', type=Path)
    p.add_argument('--output', type=Path, required=True)
    a = p.parse_args()
    result = audit(a.image, a.source)
    a.output.parent.mkdir(parents=True, exist_ok=True)
    a.output.write_text(json.dumps(result, indent=2), encoding='utf-8')
    print(json.dumps(dict(output=str(a.output), cases=len(result['cases']),
                         native_draw_checks=sum(len(c['parts']) for c in result['cases']),
                         native_code_stubs=result['native_code_stubs'])))
