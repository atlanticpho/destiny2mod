"""Bounded current 9A9F provider binder proof; no actor/cache construction claim."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64
import unicorn.x86_const as xr
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex

OUT = _project_path(Path('build/sword-acceptance-20261008/request-current/binder-mode-review'))
SOURCE = _project_path(Path('build/sword-acceptance-20261008/request-current/actor-type-source/raw/80A5A33B.bin'))
SLOT = 0x1378


def sha(data):
    return hashlib.sha256(data).hexdigest()


def native_optional_guard(native, component, optional):
    """Run the original formal unbound-provider branch, without a code hook."""
    u = Uc(UC_ARCH_X86, UC_MODE_64)
    for page in (0x1646000, 0x3019000):
        u.mem_map(BASE + page, 0x1000)
        u.mem_write(BASE + page, native.image[page:page + 0x1000])
    heap, stack = 0x70000000, 0x71000000
    u.mem_map(heap, 0x10000)
    u.mem_map(stack, 0x10000)
    cache, tables, source, first, second, bindings = [heap + x for x in (0, 0x100, 0x1000, 0x4000, 0x4100, 0x4200)]
    data = bytearray(component)
    data[SLOT + 0x10] = optional
    u.mem_write(source, bytes(data))
    # Resource handles and their backing allocation are an explicit scratch
    # adapter. No actor, requested interface or callback is fabricated.
    u.mem_write(BASE + 0x3019600, struct.pack('<Q', cache))
    u.mem_write(cache, struct.pack('<Q', tables))
    u.mem_write(tables + 8, struct.pack('<Q', source))
    u.mem_write(tables + 0x30, struct.pack('<II', len(data), 0))
    u.mem_write(first, struct.pack('<IIQII', 0, 0x80809a9f, SLOT, 0x811c9dc5, 0))
    u.mem_write(second, struct.pack('<IIQII', 0xffffffff, 0xffffffff, 0, 0x811c9dc5, 0xffff))
    u.mem_write(bindings, struct.pack('<QQQQQ', first, 0, second, 0xffffffffffffffff, 0))
    for reg, value in ((xr.UC_X86_REG_R12, bindings), (xr.UC_X86_REG_RBP, 0),
                       (xr.UC_X86_REG_R13, 0), (xr.UC_X86_REG_RSI, 1),
                       (xr.UC_X86_REG_RSP, stack + 0x8000)):
        u.reg_write(reg, value)
    u.emu_start(BASE + 0x1646831, BASE + 0x1646b28, count=300)
    return bool(u.reg_read(xr.UC_X86_REG_RSI) & 0xff)


def audit():
    native = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(native)
    source = SOURCE.read_bytes()
    assert struct.unpack_from('<IIQ', source, SLOT) == (0x80a5a33b, 0x80809a9e, 0x6f0)
    assert struct.unpack_from('<IIQ', source, 0x6f0) == (0x80a5a33b, 0x80809a9f, SLOT)
    assert struct.unpack_from('<QII', source, SLOT + 0x10) == (1, 0x80806492, 0)
    checks = []

    def require(rva, mnemonic, operands):
        ins = next(native.md.disasm(native.image[rva:rva + 15], BASE + rva))
        assert (ins.mnemonic, ins.op_str) == (mnemonic, operands)
        checks.append(dict(rva=f'{rva:08X}', instruction=mnemonic + ' ' + operands,
                           bytes=native.image[rva:rva + ins.size].hex()))

    for row in ((0xb9f181, 'call', '0x1416467f0'),
                (0x164683f, 'movsx', 'ecx, byte ptr [rdx + 0x16]'),
                (0x1646869, 'movsx', 'ecx, byte ptr [rax + 0x16]'),
                (0x1646b1f, 'cmp', 'byte ptr [r8 + rcx + 0x10], r13b'),
                (0x1646b24, 'cmove', 'esi, r13d'),
                (0x1646ab7, 'call', '0x140b9d370'),
                (0x1646abc, 'lea', 'rdx, [rdi + 0x10]'),
                (0x1646ac3, 'lea', 'r8, [rax + 0x20]'),
                (0x1646ac7, 'call', '0x1416461e0'),
                (0x16461f3, 'movzx', 'eax, byte ptr [r10 + 0x16]'),
                (0x16461fa, 'je', '0x14164633b'),
                (0x1646200, 'cmp', 'al, 2'),
                (0x1646202, 'jne', '0x14164638b'),
                (0x1646386, 'call', '0x1400df650'),
                (0xdf660, 'lea', 'rdi, [r8 + 0x18]'),
                (0xdf667, 'movups', 'xmmword ptr [r8], xmm0'),
                (0xdf6ba, 'mov', 'dword ptr [r8 + 0x10], edx'),
                (0xdf6c1, 'call', '0x140524070'),
                (0xdf739, 'mov', 'qword ptr [rdi + 8], rcx'),
                (0x1646a48, 'call', '0x140233ed0')):
        require(*row)
    special = []
    for instruction_rva, schema in ((0x164688f, 0x80809591), (0x16468fa, 0x80809a9d)):
        ins = next(native.md.disasm(native.image[instruction_rva:instruction_rva + 15], BASE + instruction_rva))
        slot = ins.address + ins.size + ins.operands[1].mem.disp - BASE
        descriptor = struct.unpack_from('<Q', native.image, slot)[0]
        identity = schemas.schema(schema)
        assert any(int(r['descriptor'], 16) == descriptor for r in identity['native_identities'])
        special.append(dict(instruction_rva=hex(instruction_rva), descriptor_slot_rva=hex(slot),
                            descriptor=hex(descriptor), schema=identity))
    assert native_optional_guard(native, source, 1) is True
    assert native_optional_guard(native, source, 0) is False
    OUT.mkdir(parents=True, exist_ok=True)
    functions = {}
    for rva in (0xb9efe0, 0x16467f0, 0x16461e0, 0xb9d370, 0xdf650):
        parts = native.dump(rva, OUT / f'{rva:08X}.asm')
        functions[f'{rva:08X}'] = [dict(start=hex(a), end=hex(b), sha256=sha(native.image[a:b])) for a, b, _ in parts]
    receipt = dict(status='PASS', scope='Bounded binder semantics; actual receiver binding not claimed',
        image_sha256=native.sha256, source_path=str(SOURCE), source_sha256=sha(source),
        source_slot=dict(definition_body=0xf98, definition_relative=0x3e0, definition_absolute=SLOT,
                         runtime_body=0xd0, runtime_relative=0x620, runtime_absolute=0x6f0,
                         flag_plus10=1, requested_type_plus18='80806492'),
        semantics=dict(flag_plus10='Permits unbound second provider; not the endpoint mode',
                       endpoint_mode='Different field: original 24-byte pattern endpoint byte+16; loader handles0/2',
                       ordinary_9a9f='First target consumes decoded second provider at runtime slot+20',
                       decoded_pair_layout=dict(original_endpoint_copy=0x20, target_plus8_copy_u32=0x30,
                                                resolved_pair_bytes16=0x38),
                       special_callback_validation='233ED0 belongs to9A9D branch, not9A9F'),
        original_guard_cases=[dict(flag=1, accepted=True), dict(flag=0, accepted=False)],
        special_branch_identities=special, verified_instructions=checks, native_functions=functions,
        boundaries=['This proof does not assert whether the actual pattern second endpoint is bound',
                    'No6492 requested-type conversion or callback binding is proven by flag+10 or this ordinary loader',
                    'Runtime slot+30 is a field inside the decoded provider result, not by itself a callback pointer',
                    'Actor property construction and global resource-cache searches were not performed'])
    target = OUT / 'receipt.json'
    target.write_text(json.dumps(receipt, indent=2) + '\n', encoding='utf8')
    print(dict(passed=True, source_sha256=sha(source), instructions=len(checks), original_guard_cases=2,
               receipt=str(target), sha256=sha(target.read_bytes())))
    return receipt


if __name__ == '__main__':
    audit()
