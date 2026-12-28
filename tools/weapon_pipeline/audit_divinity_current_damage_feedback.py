"""Bounded current-image audit of the actual 80CFD327 -> 80C3A817 edge.

This does not execute an actor, DLL, effect factory or game process.  The only
execution is the original four-channel buffer setter on explicit scratch state.
The existing bootstrap/getter/receiver controls are intentionally not rerun.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_MEM_WRITE
import unicorn.x86_const as xr

from divinity_current_native_index import CurrentNativeIndex, BASE

OUT = _project_path(Path('build/divinity-world-cage-20261008/current-effect-consumer'))
RAW = _project_path(Path('build/divinity-world-cage-20261008/critical-native-interface/raw'))


def sha(data):
    return hashlib.sha256(data).hexdigest()


def source(path, schema):
    data = path.read_bytes()
    meta = json.loads(path.with_suffix('.json').read_text(encoding='utf-8-sig'))
    assert sha(data) == meta['sha256'].lower(), path
    assert meta['metadata']['Reference']['Hash32'] == schema, path
    return data, dict(path=str(path), sha256=sha(data), bytes=len(data), schema=f'{schema:08X}')


def instruction(index, rva):
    ins = next(index.md.disasm(index.image[rva:rva+15], BASE+rva))
    return ins.mnemonic+' '+ins.op_str


def leaf_dump(index, rva):
    lines = []
    for ins in index.md.disasm(index.image[rva:rva+0x100], BASE+rva):
        lines.append(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}')
        if ins.mnemonic in ('ret', 'jmp'):
            break
    else:
        raise ValueError('Leaf did not terminate within bound')
    path = OUT/f'{rva:#x}.asm'
    path.write_text('\n'.join(lines)+'\n', encoding='utf8')
    return path


def buffer_controls(index):
    # Explicit double-buffer and device-index fixtures, not live input state.
    u = Uc(UC_ARCH_X86, UC_MODE_64)
    u.mem_map(BASE, (len(index.image)+4095)&~4095)
    u.mem_write(BASE, index.image)
    stack = 0x70000000
    u.mem_map(stack, 0x20000)
    stop = stack+0x100
    result = []
    for buffer, device, channels in ((0, 0, (.125, .25, .5, 1.0)),
                                     (1, 3, (.5, .25, 1.0, 0.0))):
        u.mem_write(BASE+0x2FBC120, struct.pack('<i', buffer))
        sp = stack+0x1F000
        u.mem_write(sp, struct.pack('<Q', stop))
        u.mem_write(sp+0x28, struct.pack('<f', channels[3]))
        u.reg_write(xr.UC_X86_REG_RSP, sp)
        u.reg_write(xr.UC_X86_REG_RCX, device)
        for reg, val in zip((xr.UC_X86_REG_XMM1, xr.UC_X86_REG_XMM2,
                             xr.UC_X86_REG_XMM3), channels):
            u.reg_write(reg, int.from_bytes(struct.pack('<f', val), 'little'))
        writes = []
        hook = u.hook_add(UC_HOOK_MEM_WRITE,
            lambda machine, access, address, length, value, _: writes.append((address, length)))
        try:
            u.emu_start(BASE+0x13F03D0, stop, count=100, timeout=1_000_000)
        finally:
            u.hook_del(hook)
        assert u.reg_read(xr.UC_X86_REG_RIP) == stop
        dest = BASE+0x2FBB9C0+buffer*0x3B0+0x310+device*0x10
        actual = struct.unpack('<4f', u.mem_read(dest, 16))
        assert actual == channels, (actual, channels)
        assert sorted(writes) == [(dest+n, 4) for n in (0, 4, 8, 12)], writes
        result.append(dict(buffer=buffer, device=device, channels=list(actual),
            destination=hex(dest), writes_only_four_channels=True))
    return result


def main():
    index = CurrentNativeIndex()
    OUT.mkdir(parents=True, exist_ok=True)
    damage, dmeta = source(RAW/'80CFD327.bin', 0x80809B06)
    effect, emeta = source(RAW/'80C3A817.bin', 0x808031DE)
    assert struct.unpack_from('<Q', damage, 0x4A0)[0] == 0x1F302188784A0000
    count = struct.unpack_from('<Q', effect, 8)[0]
    array_header = 0x10+struct.unpack_from('<Q', effect, 0x10)[0]
    assert count == 2 and struct.unpack_from('<Q', effect, array_header)[0] == count
    assert struct.unpack_from('<I', effect, array_header+8)[0] == 0x80803005
    children = {}
    for tag, schema in ((0x80C3A814, 0x808031D3),
                        (0x80C3A815, 0x808031C2), (0x80C3A816, 0x808031C2)):
        _, meta = source(OUT/'source/raw'/f'{tag:08X}.bin', schema)
        children[f'{tag:08X}'] = meta
    rows = []
    for n in range(count):
        at = array_header+0x10+n*0x24
        mode, flags = struct.unpack_from('<BB', effect, at)
        fields = {f'+0x{x:X}': f'{struct.unpack_from("<I", effect, at+x)[0]:08X}'
                  for x in (4, 8, 12, 16, 20, 24, 28)}
        assert mode == n and flags == 2
        assert fields['+0x8'] == f'{0x80C3A815+n:08X}'
        assert fields['+0xC'] == '80C3A814'
        assert all(fields[f'+0x{x:X}'] == 'FFFFFFFF' for x in (4, 16, 20, 28))
        rows.append(dict(offset=hex(at), mode=mode, flags=flags, raw_u32_fields=fields))

    # Assert exact current instructions, not old-image address analogies.
    checks = {
        0x191C346: 'call 0x140580080',
        0x191CC0C: 'call 0x1409ffd00',
        0x577E96: 'call 0x141936aa0',
        0x577EBB: 'call 0x1413f03d0',
        0x13F0769: 'call 0x1413ef390',
        0xB26528: 'mov qword ptr [rip + 0x24f79b9], rax',
        0xB26A45: 'call rax',
        0x7E179C: 'call 0x140a01a60',
        0x7E68C9: 'call 0x140a01a60',
        0xB145FF: 'call 0x140b14900',
        0x19E4F5B: 'lea rax, [rip + 0x90c20e]',
        0x19E4F6C: 'mov qword ptr [rbx], rax',
        0xB14A5A: 'call 0x140b195e0',
        0xB19695: 'call 0x140c35660',
        0xB14C1F: 'mov qword ptr [rsi + 0x150], rbx',
    }
    for rva, expected in checks.items():
        assert instruction(index, rva) == expected, (hex(rva), instruction(index, rva))
    strings = {}
    for rva, expected in ((0x21DBF00, b'xinput1_4.dll'),
                          (0x21DBF10, b'XInputGetState'), (0x21DBF20, b'XInputSetState')):
        actual = index.image[rva:rva+80].split(b'\0')[0]
        assert actual == expected
        strings[hex(rva)] = actual.decode('ascii')
    assert instruction(index, 0xB26514) == 'lea rdx, [rip + 0x16b5a05]'
    assert 0xB2651B+0x16B5A05 == 0x21DBF20
    assert struct.unpack_from('<Q', index.image, 0x22F1218)[0] == BASE+0xB14540
    assert 0x19E4F62+0x90C20E == 0x22F1170
    # Internal C++ component record: key64, type index, factory, follow-up.
    # The first key is not a pointer and must not be treated as a descriptor.
    template_key, template_type, template_factory = struct.unpack_from('<QQQ', index.image, 0x29CD1F8)
    view_key, view_type, view_factory = struct.unpack_from('<QQQ', index.image, 0x29CD228)
    assert (template_key, template_type, template_factory) == (0xEA6A2533476DECA0, 0x46, BASE+0xB1C0F0)
    assert (view_key, view_type, view_factory) == (0x9A4616E270E8DA78, 0x4E, BASE+0x19E4ED0)

    functions = (0xE88E70, 0x1919FF0, 0x191B090, 0x580080, 0x1936AA0,
                 0x577A00, 0x13F04A0, 0x13EF390, 0xB269B0, 0xB264E0,
                 0x9FFD00, 0xA01A60, 0x7E6850, 0xB14540, 0xB14900,
                 0xB14CE0, 0x113F8D0, 0x76DC70, 0x19E4ED0, 0xB195E0,
                 0xB14BA0, 0xB14C90, 0xB1C0F0)
    artifacts = []
    for rva in functions:
        path = OUT/f'{rva:#x}.asm'
        parts = index.dump(rva, path)
        artifacts.append(dict(path=str(path), sha256=sha(path.read_bytes()),
            unwind_parts=[[hex(x) for x in part] for part in parts]))
    path = leaf_dump(index, 0x13F03D0)
    artifacts.append(dict(path=str(path), sha256=sha(path.read_bytes()),
        boundary='Current original leaf entry; bounded to first ret, no unwind record'))

    result = dict(
        status='actual_damage_feedback_children_traced_judgment_world_visual_still_unbound',
        frozen_image_sha256=index.sha256,
        scope='Only actual 80CFD327 -> 80C3A817 -> 814/815/816 source children and their current consumers',
        source_edge=dict(damage=dmeta, offset='0x4A0', hash64='1F302188784A0000',
            target_hash32='80C3A817', target=emeta,
            hash64_resolution_evidence='Previously extracted hash64_links; target bytes and metadata SHA rechecked here'),
        source_rows=rows, children=children,
        native_row_dispatch=dict(entry='E88E70 -> 1919FF0 -> 191B090', stride='0x24',
            row_C='580080: timed sixteen-slot channel pool',
            row_8='D0F730 check then 9FFD00: timed four-slot local view pool',
            row_8_gate='Source flags byte bit 1 plus actual caller flag at stack+0x348; not assumed always active',
            source_other_resource_slots='row+4/+10/+14/+1C are FFFFFFFF in both actual rows',
            parent_BDB5_receiver_calls_this_entry_verified=False),
        controller_feedback=dict(source='80C3A814 / 808031D3',
            current_path=['191B090(row+C)', '580080', '1936AA0', '577A00', '13F03D0',
                          '13F04A0', '13EF390', 'B269B0'],
            classification='Controller vibration feedback; not the world cage material/emitter',
            evidence='Four curves clamped to four 0..1 channels; original device buffer setter; dynamic XInputSetState pointer initialization',
            api_pointer_slot_rva='0x301DEE8', initializer_rva='0xB264E0', strings=strings,
            original_buffer_setter_controls=buffer_controls(index),
            execution_boundary='Original 13F03D0 only on explicit scratch buffer/device state; no XInput/DLL/API call executed'),
        view_feedback=dict(sources=['80C3A815', '80C3A816'], source_schema='808031C2',
            current_path=['191B090(row+8)', '9FFD00', 'A01A60', 'local view aggregate +0xAD60'],
            native_source_fields='Timed resource+0x18 and +0x68 vector curves, copied source+0x48..+0x5C scalars',
            consumers=['B14540 -> B14900/B14CE0', '113F8D0 -> 76DC70 runtime pool'],
            view_consumer_factory=dict(factory_rva='0x19E4ED0', object_bytes='0x3C0',
                vtable_rva='0x22F1170', callback_pointer_rva='0x22F1218',
                internal_constructor_arguments=['0x29CD220', '0x3CFA980'],
                own_internal_type_key=f'{view_key:016X}', own_internal_type_index=hex(view_type),
                boundary='Internal C++ object constructor, not a serialized 31C2 type identity'),
            context_template=dict(type_key_slot='0x29CD1F8',
                internal_type_key=f'{template_key:016X}', internal_type_index=hex(template_type),
                factory_rva='0xB1C0F0', object_bytes='0x1E0',
                lookup='B14BA0 -> 334910(context, key64) -> object+0x150',
                boundary='Actual context component instance/source template still missing; key64 is not a metadata pointer'),
            context_child_factory='B14900 -> B195E0 -> C35660 uses actual context-selected child component; its type remains unbound',
            proven='Four local timed slots -> view aggregate; original consumers apply position/curve terms',
            not_proven='Final view effect component/shader identity and original target activation; not labeled as a Judgment sphere layer'),
        checked_current_instructions={hex(k): v for k, v in checks.items()}, artifacts=artifacts,
        receiver_boundary='Actual target actor/context property row -> receiver metadata/data -> relative calltable +0x78/+0x90 remains unbound',
        original_judgment_world_fx_handle_verified=False,
        renderer_modified=False, production_java_modified=False, gradle_mc_or_install_run=False,
        prior_bootstrap_getter_and_receiver_controls_rerun=False)
    path = OUT/'current-damage-feedback-receipt.json'
    path.write_text(json.dumps(result, indent=2), encoding='utf8')
    print(result['status'], '2 source rows / 3 children / 2 new original buffer controls')


if __name__ == '__main__':
    main()
