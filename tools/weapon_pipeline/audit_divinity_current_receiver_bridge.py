"""Bounded current BDB5 receiver bridge, with explicitly synthetic controls.

The controls execute original copy/dispatch instructions. They do not construct
or substitute a real target's receiver, execute a callee, or prove Judgment FX.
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

from divinity_current_native_index import CurrentNativeIndex, registrations, BASE


def sha(data):
    return hashlib.sha256(data).hexdigest()


def leaf(index, start, end):
    rows = list(index.md.disasm(index.image[start:end], BASE+start))
    if not rows or rows[-1].address + rows[-1].size != BASE+end:
        raise ValueError('Incomplete current leaf boundary')
    return rows


def controls(index):
    u = Uc(UC_ARCH_X86, UC_MODE_64)
    u.mem_map(BASE, (len(index.image)+4095)&~4095)
    u.mem_write(BASE, index.image)
    heap, stack = 0x60000000, 0x70000000
    u.mem_map(heap, 0x10000); u.mem_map(stack, 0x10000)
    row, output, meta, pair, receiver, payload, stop = [heap+x for x in
        (0, 0x1000, 0x2000, 0x3000, 0x4000, 0x5000, 0xF000)]
    cases = []

    # Actual 1677AC0 copies a property row into the 40-byte query result.
    source = bytearray(0x28)
    struct.pack_into('<i', source, 4, -0x1234)
    struct.pack_into('<I', source, 0xC, 0x76543210)
    source[0x10:0x28] = bytes(range(24))
    u.mem_write(row, bytes(source)); u.mem_write(output, b'\xCD'*40)
    sp = stack+0xFFF8; u.mem_write(sp, struct.pack('<Q', stop))
    for reg, val in ((xr.UC_X86_REG_RSP, sp), (xr.UC_X86_REG_RCX, row),
            (xr.UC_X86_REG_RDX, output), (xr.UC_X86_REG_R8, 0x13572468)):
        u.reg_write(reg, val)
    writes = []
    hook = u.hook_add(UC_HOOK_MEM_WRITE, lambda m,a,p,n,v,_: writes.append((p,n)))
    try:
        u.emu_start(BASE+0x1677AC0, stop, count=100, timeout=1_000_000)
    finally:
        u.hook_del(hook)
    expected = bytearray(source[0x10:0x28]+bytes(16))
    struct.pack_into('<IIq', expected, 0x18, 0x13572468, 0x76543210, -0x1234)
    if u.reg_read(xr.UC_X86_REG_RIP) != stop or u.mem_read(output,40) != expected:
        raise ValueError('Original property-row copier control differs')
    if not all(output <= p and p+n <= output+40 for p,n in writes):
        raise ValueError('Copier wrote outside explicit output')
    cases.append(dict(case='original_property_row_copy', passed=True,
        entry_rva='0x1677AC0', input_kind='synthetic property-row bytes and query data handle',
        result_bytes=bytes(expected).hex(), output_bytes=40,
        actual_target_property_row_recovered=False))

    # These are stop addresses, deliberately not pretend native receivers.
    for entry, slot in ((0x29CD60,0x78),(0x29CD00,0x90)):
        u.mem_write(meta, bytes(0x200))
        u.mem_write(meta+0x18, struct.pack('<Q',0x100))
        u.mem_write(meta+0x100+slot, struct.pack('<Q',stop))
        u.mem_write(pair, struct.pack('<QQ',meta,receiver))
        u.mem_write(payload, struct.pack('<I',0x80CFD327))
        for reg,val in ((xr.UC_X86_REG_RSP,sp),(xr.UC_X86_REG_RCX,pair),
                (xr.UC_X86_REG_RDX,0x12345678),(xr.UC_X86_REG_R8,payload)):
            u.reg_write(reg,val)
        writes=[]
        hook=u.hook_add(UC_HOOK_MEM_WRITE,lambda m,a,p,n,v,_: writes.append((p,n)))
        try:
            u.emu_start(BASE+entry,stop,count=100,timeout=1_000_000)
        finally:
            u.hook_del(hook)
        if (u.reg_read(xr.UC_X86_REG_RIP) != stop or
                u.reg_read(xr.UC_X86_REG_RCX) != receiver or
                u.reg_read(xr.UC_X86_REG_RDX) != 0x12345678 or writes):
            raise ValueError('Original dispatcher control differs')
        if slot==0x78 and u.reg_read(xr.UC_X86_REG_R8) != payload:
            raise ValueError('Damage argument not preserved by original dispatcher')
        cases.append(dict(case=f'original_dispatch_slot_{slot:X}',passed=True,
            entry_rva=hex(entry),slot=hex(slot),
            resolved_formula=f'metadata + qword(metadata+0x18) + {hex(slot)}',
            this_becomes_pair_second_pointer=True, owner_argument_preserved=True,
            damage_pointer_preserved=slot==0x78, actual_receiver_callee_executed=False))
    return cases


def main():
    index=CurrentNativeIndex()
    out=_project_path(Path('build/divinity-world-cage-20261008/current-native-review/BDB5'))
    descriptor=struct.unpack_from('<Q',index.image,0x286F9E0)[0]
    if descriptor != 0x1432CC430:
        raise ValueError('Exact current queried descriptor pointer differs')
    if struct.unpack_from('<QII',index.image,0x2227840) != (descriptor,0x22602D90,0):
        raise ValueError('Exact current queried type identity differs')
    record=index.image[0x44EB890:0x44EB920]
    if struct.unpack_from('<QIIII',record) != (0x90,0x22602D90,0,0x80809AC3,0x28):
        raise ValueError('Current queried context compiler header differs')
    registry=next(r for r in registrations(index,0xEB9A8C,0xEBAC66)
        if int(r['descriptor'],16)==descriptor)
    if len(registry['methods']) != 5 or any(int(m['callback'],16) for m in registry['methods']):
        raise ValueError('Current context declaration table differs')
    for start,end,slot in ((0x29CD60,0x29CD7A,0x78),(0x29CD00,0x29CD1C,0x90)):
        rows=leaf(index,start,end)
        if rows[-1].mnemonic!='jmp' or rows[-1].op_str!='qword ptr [rax]':
            raise ValueError('Current dynamic receiver tail differs')
        if not any(s.mnemonic=='add' and s.op_str==f'rax, {hex(slot)}' for s in rows):
            raise ValueError('Current dynamic receiver slot differs')
    for rva in (0x643220,0x644A00,0xDBB40,0xDBA80,0x16778C0):
        index.dump(rva,out/f'receiver-0x{rva:x}.asm')
    rows=leaf(index,0x1677AC0,0x1677AE4)
    out.joinpath('receiver-property-copy.asm').write_text('\n'.join(
        f'{s.address:X}: {s.mnemonic} {s.op_str}' for s in rows)+'\n',encoding='utf8')
    refs=index.rip_references(0x286F9E0)
    if len(refs)!=8:
        raise ValueError('Exact queried-type reference set differs')
    result=dict(status='bounded_receiver_bridge_verified_concrete_receiver_unbound',
        frozen_image_sha256=index.sha256, queried_type_name_hash='22602D90',
        queried_type_compiler_rva='0x44EB890', queried_type_header='80809AC3',
        queried_context_bytes=40, queried_type_metadata_sha256=sha(record),
        queried_type_identity_row='0x2227840', queried_type_descriptor=hex(descriptor),
        queried_descriptor_pointer_slot='0x286F9E0', queried_type_registry=registry,
        exact_pointer_reference_set=refs,
        declaration_null_callback_count=5,
        declaration_interpretation='These five stored callback addresses are zero. This does not prove a concrete receiver has no implementation; it is not a concrete callee table.',
        BDB5_activate_chain=['D7DF30','644A00','DBB40','DBA80','16778C0','DBA70','1677AC0','29CD60'],
        property_lookup='Current code queries the actor/context resource property table; the result is selected by runtime query key and copied from its actual property row.',
        property_result_contract=dict(first_24_bytes='propertyRow[0x10:0x28]',
            result_0x18='query data/resource handle passed through iterator+0x18',
            result_0x1C='propertyRow u32+0xC',result_0x20='sign-extended propertyRow s32+4'),
        BDB5_receiver_pair=dict(metadata='state+0x40 resource handle resolved by current resource cache',
            data='state+0x48 resource handle resolved by current cache, plus state+0x50 offset'),
        activate_dispatch='29CD60: metadata + qword(metadata+0x18) + 0x78; RCX=pair[1], RDX=owner entity, R8=&configured damage hash80CFD327',
        deactivate_dispatch='29CD00: metadata + qword(metadata+0x18) + 0x90; RCX=pair[1]',
        controls=controls(index),
        exact_remaining_boundary='Actual target actor/context property row, resolved receiver metadata/data tuple, and its relative calltable+0x18. The frozen pre-static-initialization image has no populated live resource cache/actor instance to supply that row.',
        generic_current_instruction_bridge_executed=True,
        concrete_receiver_constructed=False, concrete_receiver_callee_executed=False,
        BDB5_direct_FX_handle_output=False,
        source_damage80CFD327_effect_reference_explained_by_actual_consumer=False,
        concrete_receiver_damage_only_semantics_proven=False,
        judgment_dispatch_verified=False, original_cage_renderer_modified=False,
        scope='Only the already selected BDB5 queried-type/receiver chain; no new material, emitter or package candidate search')
    out.joinpath('current-receiver-bridge-check.json').write_text(json.dumps(result,indent=2),encoding='utf8')
    print(result['status'],len(result['controls']),'controls',len(refs),'exact type refs')


if __name__=='__main__':
    main()
