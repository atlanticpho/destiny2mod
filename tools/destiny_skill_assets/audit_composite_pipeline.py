"""Source-only pipeline-state evidence. Never writes a frozen preview or MOD code."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'build/mobility-python')))
import capstone
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
from unicorn.x86_const import *

SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
DEST = SOURCE / 'analysis/composite_pipeline'
SNAPSHOTS = _project_path(ROOT / 'build/native-d2-probe')
SECTIONS = [('text-1000.bin', 0x1000), ('rdata.bin', 0x1B91000), ('data.bin', 0x1F11000)]


def sha(data):
    return hashlib.sha256(data).hexdigest()


def write(name, obj):
    (DEST / name).write_text(json.dumps(obj, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def sources():
    return {name: (rva, (SNAPSHOTS / name).read_bytes()) for name, rva in SECTIONS}


def preserve(sections):
    cs = capstone.Cs(capstone.CS_ARCH_X86, capstone.CS_MODE_64)
    cs.detail = True
    records = []
    ranges = [
        ('state_merge', 0x125EE90, 0x125EF33),
        ('blend_bind', 0x122FE10, 0x122FE59),
        ('state_byte1_bind', 0x1230070, 0x12300C8),
        ('state_byte2_bind', 0x1230850, 0x12308A2),
        ('state_byte3_bind', 0x1230010, 0x1230061),
        ('blend_create', 0x11D9CC0, 0x11D9E83),
    ]
    for name, start, end in ranges:
        raw = sections['text-1000.bin'][1][start - 0x1000:end - 0x1000]
        instructions = list(cs.disasm(raw, start))
        assert sum(i.size for i in instructions) == len(raw), name
        (DEST / (name + '.bin')).write_bytes(raw)
        (DEST / (name + '.asm')).write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in instructions), encoding='ascii')
        records.append(dict(name=name, rva=f'{start:08X}', end_exclusive=f'{end:08X}', bytes=len(raw), sha256=sha(raw)))
    table = sections['rdata.bin'][1][0x1C4A810 - 0x1B91000:0x1C4A810 - 0x1B91000 + 90 * 132]
    assert len(table) == 90 * 132
    states = []
    for index in range(90):
        values = struct.unpack_from('<33I', table, index * 132)
        assert values[0] == index
        states.append(dict(index=index, targets=[dict(zip(
            ['enabled', 'src', 'dst', 'op', 'src_alpha', 'dst_alpha', 'op_alpha', 'write_mask'], values[1 + t * 8:9 + t * 8])) for t in range(4)]))
    (DEST / 'blend_states.bin').write_bytes(table)
    write('blend_states.json', states)
    return records, dict(rva='01C4A810', bytes=len(table), sha256=sha(table), count=90)


def native(sections):
    uc = Uc(UC_ARCH_X86, UC_MODE_64)
    for address, data in sections.values():
        uc.mem_map(address, (len(data) + 4095) // 4096 * 4096)
        uc.mem_write(address, data)
    base = 0x10000000
    uc.mem_map(base, 0x200000)
    context, material, cache, resources = base, base + 0x10000, base + 0x20000, base + 0x30000
    device, vtable, out = base + 0x40000, base + 0x41000, base + 0x42000
    stack, stop = base + 0x1EFF00, base + 0x1F0000
    stubs = dict(create=stop + 0x10, blend=stop + 0x20, depth=stop + 0x30, raster=stop + 0x40)
    q = lambda address, value: uc.mem_write(address, struct.pack('<Q', value))
    d = lambda address, value: uc.mem_write(address, struct.pack('<I', value & 0xFFFFFFFF))
    q(context + 0x1650, cache)
    q(cache, resources)
    q(cache + 0x50, device)
    q(device, vtable)
    for offset, name in [(0xA0, 'create'), (0x118, 'blend'), (0x120, 'depth'), (0x158, 'raster')]:
        q(vtable + offset, stubs[name])
    events = []

    def ret():
        sp = uc.reg_read(UC_X86_REG_RSP)
        target = struct.unpack('<Q', uc.mem_read(sp, 8))[0]
        uc.reg_write(UC_X86_REG_RSP, sp + 8)
        uc.reg_write(UC_X86_REG_RIP, target)

    def hook(machine, address, size, userdata):
        if address == 0x187E862:
            dst, value, length = [uc.reg_read(r) for r in (UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R8)]
            uc.mem_write(dst, bytes([value & 255]) * length)
            uc.reg_write(UC_X86_REG_RAX, dst)
            ret()
        elif address in [0x187C480, 0x111E200]:
            ret()  # Cookie/failed-HRESULT logging are outside the state computation.
        elif address in stubs.values():
            name = next(k for k, v in stubs.items() if v == address)
            values = [uc.reg_read(r) for r in (UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R8, UC_X86_REG_R9)]
            event = dict(method=name, args=values)
            if name == 'create':
                event['descriptor_hex'] = bytes(uc.mem_read(values[1], 264)).hex()
                q(values[2], 0xABCDEF00)
                uc.reg_write(UC_X86_REG_RAX, 0)
            if name == 'blend':
                event['blend_factor_bits'] = bytes(uc.mem_read(values[2], 16)).hex()
            events.append(event)
            ret()

    uc.hook_add(UC_HOOK_CODE, hook)

    def run(address, *args):
        q(stack, stop)
        uc.reg_write(UC_X86_REG_RSP, stack)
        for reg, value in zip((UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R8, UC_X86_REG_R9), args):
            uc.reg_write(reg, value)
        uc.emu_start(address, stop, count=100000)
        assert uc.reg_read(UC_X86_REG_RIP) == stop

    # Run all original state-table records through the original D3D11 descriptor
    # constructor, capturing only the final virtual CreateBlendState submission.
    create_cases = []
    table_bytes = (DEST / 'blend_states.bin').read_bytes()
    for index in range(90):
        events.clear()
        run(0x11D9CC0, device, index, out)
        assert len(events) == 1 and events[0]['method'] == 'create'
        descriptor = bytes.fromhex(events[0]['descriptor_hex'])
        assert struct.unpack_from('<2I', descriptor) == (0, 1)
        source = struct.unpack_from('<33I', table_bytes, index * 132)
        targets = []
        for target in range(8):
            raw = descriptor[8 + target * 32:40 + target * 32]
            values = struct.unpack('<8I', raw)
            expected = source[1 + min(target, 3) * 8:9 + min(target, 3) * 8]
            assert values[:7] == expected[:7]
            # Constructor disables the write mask of the last four targets.
            assert values[7] == (expected[7] if target < 4 else expected[7] & 0xFFFFFF00)
            targets.append(dict(enabled=values[0], src=values[1], dst=values[2], op=values[3],
                                src_alpha=values[4], dst_alpha=values[5], op_alpha=values[6], write_mask=raw[28]))
        create_cases.append(dict(index=index, descriptor_sha256=sha(descriptor), descriptor_hex=descriptor.hex(), targets=targets))

    # Unique test handles are explicit fixtures, not original COM objects.
    blend_handles = {index: 0xB1000000 + index for index in range(90)}
    for index, handle in blend_handles.items():
        q(resources + index * 8, handle)
    for index in range(83):
        q(resources + 0x2D0 + index * 8, 0xD1000000 + index)
        q(resources + 0x568 + index * 8, 0xD2000000 + index)
    for index in range(81):
        q(resources + 0x800 + index * 8, 0xA1000000 + index)
    cases = []
    tests = [
        ('work1_material_default', 0x00820088, 0x00000000, 0),
        ('work9_inherits_blend_zero', 0x00820000, 0x00000000, 0),
        ('work9_inherits_blend8', 0x00820000, 0x00000008, 0),
        ('work20_material_default', 0x00810088, 0x00000000, 0),
        ('forced_pass_wins', 0x00820088, 0x00000008, 0x81808381),
        ('mixed_inheritance', 0x02810380, 0x01020408, 0x00820000),
    ]
    for name, word, inherited, forced in tests:
        for reverse in [False, True]:
            for offset in [0xAF8, 0xAFC, 0xB00, 0xB04]:
                d(cache + offset, 0)
            d(cache + 0xB08, 17)
            uc.mem_write(cache + 0x20, bytes([reverse]))
            d(context + 0x1660, inherited)
            d(context + 0x1664, forced)
            d(material + 0x20, word)
            expected = []
            for lane in range(4):
                m, i, f = [(v >> (lane * 8)) & 255 for v in [word, inherited, forced]]
                expected.append((f if f & 128 else m if m & 128 else i) & 127)
            assert expected[0] < 90 and expected[1] < 83 and expected[2] < 9 and expected[3] < 9
            events.clear()
            run(0x125EE90, context, material)
            first = list(events)
            actual = [struct.unpack('<I', uc.mem_read(cache + o, 4))[0] for o in [0xAF8, 0xAFC, 0xB04, 0xB00]]
            assert actual == expected, (name, actual, expected)
            for event in first:
                if event['method'] == 'blend':
                    assert event['args'][1] == blend_handles[expected[0]]
                    assert event['args'][3] == 0xFFFFFFFF
                elif event['method'] == 'depth':
                    assert event['args'][1] == (0xD1000000 if reverse else 0xD2000000) + expected[1]
                    assert event['args'][2] == 17
                elif event['method'] == 'raster':
                    # Original merge sets byte2 before byte3; intermediate RS
                    # binding may differ, final binding must match both lanes.
                    pass
                else:
                    raise AssertionError(event)
            if expected[2] or expected[3]:
                final_raster = [e for e in first if e['method'] == 'raster'][-1]
                assert final_raster['args'][1] == 0xA1000000 + expected[3] * 9 + expected[2]
            events.clear()
            run(0x125EE90, context, material)
            assert not events, (name, 'original cache failed to deduplicate unchanged state')
            cases.append(dict(name=name, depth_branch_flag=reverse, material=f'{word:08X}', inherited=f'{inherited:08X}',
                              forced=f'{forced:08X}', state_lanes=actual, terminal_submissions=first, second_submission_count=0))
    write('native_checks.json', dict(
        constructor_cases=create_cases, merge_and_bind_cases=cases,
        all_passed=True, fixture='Synthetic device/resource handles and context states. Original functions execute unmodified.',
        external_stubs=['memset', 'security_cookie', 'HRESULT logging', 'D3D11 CreateBlendState/OMSetBlendState/OMSetDepthStencilState/RSSetState virtual endpoints'],
        actual_pass_override_verified=False, actual_particle_targets_verified=False))
    return dict(constructor_cases=len(create_cases), merge_and_bind_cases=len(cases), all_passed=True)


def material_states():
    inventory_path = SOURCE / 'analysis/layer_inventory/inventory.json'
    inventory = json.loads(inventory_path.read_text(encoding='utf-8-sig'))
    tags = set()

    def visit(value):
        if isinstance(value, dict):
            if value.get('role') == 'material' and 'tag' in value:
                tags.add(value['tag'])
            for item in value.values():
                visit(item)
        elif isinstance(value, list):
            for item in value:
                visit(item)

    visit(inventory)
    records = []
    for tag in sorted(tags):
        path = next((p for p in [SOURCE / 'raw' / (tag + '.bin'),
                                 _project_path(ROOT / 'art/abilities/d2_grenades_86657/raw' / (tag + '.bin')),
                                 *sorted((SOURCE / 'analysis').glob('*/raw/' + tag + '.bin'))]
                     if p.is_file()), None)
        assert path is not None, tag
        raw = path.read_bytes()
        word = struct.unpack_from('<I', raw, 0x20)[0]
        lanes = [(word >> (8 * i)) & 255 for i in range(4)]
        records.append(dict(tag=tag, path=path.relative_to(ROOT).as_posix(), sha256=sha(raw),
                            packed_state=f'{word:08X}', lanes=[dict(value=b & 127, explicitly_overrides_default=bool(b & 128)) for b in lanes]))
    assert len(records) >= 7
    write('material_states.json', records)
    return dict(path=inventory_path.relative_to(ROOT).as_posix(), sha256=sha(inventory_path.read_bytes()), materials=len(records))


def main():
    DEST.mkdir(parents=True, exist_ok=True)
    sections = sources()
    functions, table = preserve(sections)
    checks = native(sections)
    materials = material_states()
    write('source_manifest.json', dict(
        sections=[dict(file=name, rva=f'{address:08X}', bytes=len(data), sha256=sha(data)) for name, (address, data) in sections.items()],
        code_fragments=functions, blend_table=table, native_checks=checks, inventory=materials,
        tool=dict(path=_project_path(Path(__file__)).relative_to(ROOT).as_posix(), sha256=sha(_project_path(Path(__file__)).read_bytes())),
        output_files=[dict(path=p.relative_to(DEST).as_posix(), bytes=p.stat().st_size, sha256=sha(p.read_bytes()))
                      for p in sorted(DEST.iterdir()) if p.is_file() and p.name not in ['source_manifest.json', 'README.md']],
        limitations=['Pass state override and live skill dispatch are not implied by a material reference.']))
    print(json.dumps(dict(fragments=len(functions), blend_states=table['count'], native_checks=checks)))


if __name__ == '__main__':
    main()
