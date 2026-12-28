"""Current BDB5 getter on the unchanged source definition, isolated in Unicorn.

The resource-cache memory layout is an explicit fixture inferred from the
admitted current getter. No allocator, game state or FX receiver is stubbed.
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


def sha(data):
    return hashlib.sha256(data).hexdigest()


def main():
    index = CurrentNativeIndex()
    path = _project_path(Path('build/divinity-world-cage-20261008/target-entities/raw/80CF086C.bin'))
    source = path.read_bytes(); metadata = json.loads(path.with_suffix('.json').read_text(encoding='utf-8-sig'))
    if sha(source) != metadata['sha256'].lower():
        raise ValueError('Original component SHA differs')
    if struct.unpack_from('<4I', source, 0x128) != (0x80cf086c, 0x8080bdb5, 0xc0, 0):
        raise ValueError('Actual reciprocal definition differs')
    damage = struct.unpack_from('<I', source, 0x128+0x90)[0]
    if damage != 0x80cfd327:
        raise ValueError('Actual source damage reference differs')
    u = Uc(UC_ARCH_X86, UC_MODE_64)
    u.mem_map(BASE, (len(index.image)+4095)&~4095); u.mem_write(BASE, index.image)
    heap = 0x60000000; u.mem_map(heap, 0x200000)
    stack = 0x70000000; u.mem_map(stack, 0x20000)
    state, output, cache, table, raw, stop = [heap+n for n in (0, 0x1000, 0x40000, 0x41000, 0x100000, 0xf0000)]
    u.mem_write(BASE+0x3019600, struct.pack('<Q', cache))
    u.mem_write(cache, struct.pack('<Q', table))
    u.mem_write(table+8, struct.pack('<Q', raw))
    # Handle zero indexes this fixture table. The source bytes remain intact.
    u.mem_write(table+0x30, struct.pack('<II', len(source), 0))
    rows = []
    for label, altered, payload in [('original_definition', None, 0),
            ('event_payload_control', None, 0x12345678), ('source_field_control', 0x12345678, 0)]:
        data = bytearray(source)
        if altered is not None:
            struct.pack_into('<I', data, 0x1b8, altered)
        u.mem_write(raw, bytes(data)); u.mem_write(state, bytes(0x60))
        u.mem_write(state+8, struct.pack('<Q', 0x128))
        u.mem_write(state+0x48, struct.pack('<I', payload))
        u.mem_write(output, bytes.fromhex('cdcdcdcd')); sp = stack+0x1fff8
        u.mem_write(sp, struct.pack('<Q', stop))
        for reg, value in [(xr.UC_X86_REG_RSP, sp), (xr.UC_X86_REG_RCX, state), (xr.UC_X86_REG_RDX, output)]:
            u.reg_write(reg, value)
        writes = []
        hook = u.hook_add(UC_HOOK_MEM_WRITE, lambda machine, access, address, length, value, _: writes.append((address, length)))
        try:
            u.emu_start(BASE+0xd7e0c0, stop, count=1000, timeout=1_000_000)
        finally:
            u.hook_del(hook)
        if u.reg_read(xr.UC_X86_REG_RIP) != stop:
            raise ValueError('Current getter did not return')
        actual = struct.unpack('<I', u.mem_read(output, 4))[0]
        expected = damage if altered is None else altered
        if actual != expected or writes != [(output, 4)]:
            raise ValueError((label, actual, expected, writes))
        rows.append(dict(case=label, unchanged_source=altered is None, event_payload_u32=hex(payload),
            expected=hex(expected), actual=hex(actual), writes_only_output=True))
    result = dict(status='passed_current_original_getter', frozen_image_sha256=index.sha256,
        source_component='80CF086C', source_component_sha256=sha(source), source_definition_offset='0x128',
        source_damage_field_offset='0x1B8', source_damage_definition='80CFD327', getter_rva='0xD7E0C0',
        actual_getter_output_kind='configured resource hash32 read from definition+0x90, not a live cage/state scalar',
        fixture='Explicit synthetic resource-cache handle0/table/raw mapping; actual current getter instructions and unchanged original definition in primary/control-event cases',
        live_cache_producer_recovered=False, judgment_dispatch_verified=False,
        dynamic_receiver_material_or_FX_handle_verified=False, rows=rows)
    output_path = _project_path(Path('build/divinity-world-cage-20261008/current-native-review/BDB5/current-damage-accessor-check.json'))
    output_path.write_text(json.dumps(result, indent=2), encoding='utf8')
    print(result['status'], len(rows), rows[0]['actual'])


if __name__ == '__main__':
    main()
