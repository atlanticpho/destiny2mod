"""Pinned old-image barrel method registration, not gameplay dispatch inference."""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import hashlib
import struct
from pathlib import Path
from types import SimpleNamespace

import capstone
from capstone import x86 as cx
from native_original_producer_bindings import metadata_identity
from source_motion import write

BASE = 0x140000000
IMAGE_SHA = '05e1003488d03739f2e9dd7f563f751a8f77bcfe6deee77a8439530ef3b6e26c'


def audit(path):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    blob = Path(path).read_bytes()
    if hashlib.sha256(blob).hexdigest() != IMAGE_SHA:
        raise ValueError('Original executable image changed')
    md = capstone.Cs(capstone.CS_ARCH_X86, capstone.CS_MODE_64)
    md.detail = True
    instructions = {i.address - BASE: i for i in md.disasm(blob[0x186df42:0x186df80], BASE+0x186df42)}
    # Writes at DF49/DF4F finish the preceding registration. This entry starts
    # with the descriptor load at DF42 and owns DF62/DF70/DF76 only.
    expected = {
        0x186df42: ('mov', 'rax, qword ptr [rip + 0x824b07]'),
        0x186df59: ('mov', 'ecx, dword ptr [rax]'),
        0x186df5b: ('lea', 'rax, [rip + 0x4955ce]'),
        0x186df62: ('mov', 'qword ptr [rip + 0x1a21d3f], rax'),
        0x186df70: ('mov', 'dword ptr [rip + 0x1a21d2a], ecx'),
        0x186df76: ('mov', 'dword ptr [rip + 0x1a21d30], 0x26'),
    }
    for rva, pair in expected.items():
        ins = instructions[rva]
        if (ins.mnemonic, ins.op_str) != pair:
            raise ValueError('Registration instruction mismatch')

    def rip(rva):
        ins = instructions[rva]
        operand = next(o for o in ins.operands if o.type == cx.X86_OP_MEM and o.mem.base == cx.X86_REG_RIP)
        return ins.address + ins.size + operand.mem.disp - BASE

    descriptor = struct.unpack_from('<Q', blob, rip(0x186df42))[0]
    identity = metadata_identity(SimpleNamespace(image=blob), 0x1d01a20, 0x392b7e8, 0x392b990, 0x80803889)
    if int(identity['descriptor'], 16) != descriptor:
        raise ValueError('Descriptor identity mismatch')
    record, table = rip(0x186df70), rip(0x186df5b)
    if rip(0x186df62) != record+8 or rip(0x186df76) != record+16:
        raise ValueError('Method registry layout mismatch')
    count = instructions[0x186df76].operands[1].imm
    methods = []
    for ordinal in range(count):
        callback, signature, a, b = struct.unpack_from('<QIHH', blob, table+ordinal*16)
        if callback and not BASE <= callback < BASE+len(blob):
            raise ValueError('Method callback outside image')
        methods.append(dict(ordinal=ordinal, callback_rva=f'{callback-BASE:08X}' if callback else None,
                            signature=f'{signature:08X}', flags=[a,b]))
    targets = {13: '00CBC8C0', 23: '01869F70', 24: '01869F80', 26: '00CB4F00'}
    for ordinal, callback in targets.items():
        if methods[ordinal]['callback_rva'] != callback:
            raise ValueError('Known recoil callback changed')
    return dict(image_sha256=IMAGE_SHA, profile='SK2999', identity=identity,
                table_rva=f'{table:08X}', registry_rva=f'{record:08X}', methods=methods,
                registration_verified=True, gameplay_callers_bound=False,
                latest_method_ordinals_verified=False, runtime_installed=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--image', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    result = audit(args.image)
    write(args.output, result)
    print(f"Verified {len(result['methods'])} registered methods; gameplay callers remain unbound")
