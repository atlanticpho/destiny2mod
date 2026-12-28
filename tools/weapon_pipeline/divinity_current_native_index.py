"""Read-only static index of the hash-frozen current 245048 mapped image.

No old function addresses/type registrations are imported. The image is a
partial offline bootstrap snapshot, not an executable or initialized game.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from bisect import bisect_right
import hashlib
from pathlib import Path
import struct

import capstone
from capstone import x86 as cx
import numpy as np

BASE = 0x140000000
DEFAULT = _project_path(Path('build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
SHA = '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'


class CurrentNativeIndex:
    def __init__(self, path=DEFAULT, expected_sha=SHA):
        self.path = _project_path(Path(path)); self.image = self.path.read_bytes()
        self.sha256 = hashlib.sha256(self.image).hexdigest()
        if self.sha256 != expected_sha:
            raise ValueError('Current mapped-image SHA mismatch')
        pe = struct.unpack_from('<I', self.image, 0x3c)[0]
        if struct.unpack_from('<Q', self.image, pe+24+24)[0] != BASE:
            raise ValueError('Unexpected current image base')
        at, size = struct.unpack_from('<II', self.image, pe+24+112+3*8)
        self.entries = list(struct.iter_unpack('<III', self.image[at:at+size]))
        self.starts = [e[0] for e in self.entries]; self.groups = {}; self.owners = {}
        if self.starts != sorted(self.starts):
            raise ValueError('Current unwind table is not sorted')
        for entry in self.entries:
            e = entry; seen = set()
            while self.image[e[2]] >> 3 & 4:
                if e[2] in seen:
                    raise ValueError('Unwind chain cycle')
                seen.add(e[2]); p = e[2]+4+((self.image[e[2]+2]+1)&~1)*2
                e = struct.unpack_from('<III', self.image, p)
            self.groups.setdefault(e[0], []).append(entry); self.owners[entry[0]] = e[0]
        self.md = capstone.Cs(capstone.CS_ARCH_X86, capstone.CS_MODE_64)
        self.md.detail = True

    def entry(self, rva):
        i = bisect_right(self.starts, rva)-1
        return self.entries[i] if i >= 0 and rva < self.entries[i][1] else None

    def dump(self, rva, destination):
        entry = self.entry(rva)
        if entry is None:
            raise ValueError(f'No current unwind function at {rva:X}')
        parts = self.groups[self.owners[entry[0]]]
        rows = []
        for a, b, unwind in parts:
            rows.append(f'; unwind part RVA {a:08X}..{b:08X}, info {unwind:08X}')
            rows.extend(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}'
                for ins in self.md.disasm(self.image[a:b], BASE+a))
        destination = _project_path(Path(destination)); destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_text('\n'.join(rows)+'\n', encoding='utf8')
        return parts

    def rip_references(self, target, start=0x1000, end=0x215c000):
        """All rel32 candidates, admitted only by actual instruction operands."""
        result = []; blob = self.image[start:end]; candidates = []
        for alignment in range(4):
            n = (len(blob)-alignment)//4
            values = np.frombuffer(blob, '<i4', count=n, offset=alignment).astype('i8')
            positions = np.arange(n, dtype='i8')*4+alignment+start
            hits = np.flatnonzero(values+positions+4 == target)
            candidates.extend((positions[hits]).tolist())
        cache = {}
        for displacement in sorted(candidates):
            entry = self.entry(displacement)
            if entry is None:
                continue
            if entry[0] not in cache:
                cache[entry[0]] = list(self.md.disasm(self.image[entry[0]:entry[1]], BASE+entry[0]))
            for ins in cache[entry[0]]:
                if not ins.address <= BASE+displacement < ins.address+ins.size:
                    continue
                if any(op.type == cx.X86_OP_MEM and op.mem.base == cx.X86_REG_RIP and
                    ins.address+ins.size+op.mem.disp == BASE+target for op in ins.operands):
                    result.append(dict(rva=hex(ins.address-BASE), owner=hex(self.owners[entry[0]]),
                        instruction=ins.mnemonic+' '+ins.op_str, target=hex(target)))
        return result

    def type_identity(self, class_id):
        """Join explicit compiler class section to its immutable identity row.

        No implicit/builtin schema numbering is inferred. A source definition
        without an explicit class section returns no result and stays unbound.
        """
        blob = self.image; needle = struct.pack('<I', class_id); at = 0; rows = []
        while True:
            at = blob.find(needle, at)
            if at < 0:
                break
            class_offset = at; at += 1
            if class_offset < 12 or struct.unpack_from('<I', blob, class_offset-12)[0] != 0x8080010a:
                continue
            for metadata in range(class_offset-16, max(0, class_offset-0x10000), -4):
                size, name_hash, reserved = struct.unpack_from('<QII', blob, metadata)
                if reserved or not 0x20 <= size <= 0x10000 or size % 4 or not metadata+16 <= class_offset < metadata+size:
                    continue
                if metadata+size > len(blob):
                    continue
                hits = []; h = 0; key = struct.pack('<II', name_hash, 0)
                while True:
                    h = blob.find(key, max(h, 0x215c000), 0x276a000)
                    if h < 0:
                        break
                    identity = h-8; h += 1
                    if identity % 8:
                        continue
                    descriptor = struct.unpack_from('<Q', blob, identity)[0]
                    if not BASE+0x276a000 <= descriptor < BASE+0x429e000:
                        continue
                    hits.append((identity, descriptor))
                if len(hits) != 1:
                    continue
                identity, descriptor = hits[0]
                rows.append(dict(class_id=f'{class_id:08X}', descriptor=hex(descriptor),
                    name_hash=f'{name_hash:08X}', identity_row_rva=hex(identity), metadata_rva=hex(metadata),
                    metadata_size=size, class_rva=hex(class_offset),
                    metadata_sha256=hashlib.sha256(blob[metadata:metadata+size]).hexdigest(),
                    header_type=f'{struct.unpack_from("<I", blob, metadata+16)[0]:08X}'))
                break
        return rows


def registrations(index, start, end):
    """Read current straight-line descriptor/method initializer instructions.

    Same structural format as the old audit, but every instruction/table comes
    from the supplied SHA-verified current image and caller-selected bounds.
    """
    regs = {}; writes = {}; sites = {}; cursor = BASE+start
    for ins in index.md.disasm(index.image[start:end], BASE+start):
        if ins.address != cursor or ins.mnemonic not in ('mov', 'lea'):
            raise ValueError('Current registry body is not a complete straight-line mov/lea block')
        cursor += ins.size; dst, src = ins.operands
        def address(op):
            if op.type != cx.X86_OP_MEM or op.mem.base != cx.X86_REG_RIP:
                raise ValueError('Expected current RIP-relative registry access')
            return ins.address+ins.size+op.mem.disp
        if ins.mnemonic == 'lea':
            value = address(src)
        elif src.type == cx.X86_OP_IMM:
            value = src.imm
        elif src.type == cx.X86_OP_REG:
            value = regs[ins.reg_name(src.reg)]
        elif src.type == cx.X86_OP_MEM and src.mem.base == cx.X86_REG_RIP and src.size == 8:
            value = struct.unpack_from('<Q', index.image, address(src)-BASE)[0]
        elif src.type == cx.X86_OP_MEM and src.mem.base == cx.X86_REG_RAX and src.mem.disp == 0 and src.size == 4:
            value = ('type_descriptor', regs['rax'])
        else:
            raise ValueError('Unsupported current registry operand')
        if dst.type == cx.X86_OP_REG:
            regs[ins.reg_name(dst.reg)] = value
        else:
            target = address(dst); writes[target] = value; sites[target] = ins.address
    if cursor != BASE+end:
        raise ValueError('Incomplete current registry coverage')
    result = []
    for at, value in writes.items():
        if not isinstance(value, tuple):
            continue
        table, count = writes[at+8], writes[at+16]
        if not isinstance(table, int) or not isinstance(count, int) or not 0 < count < 128:
            raise ValueError('Invalid current method table')
        methods = []
        for ordinal in range(count):
            p = table-BASE+ordinal*16
            callback, signature, a, b = struct.unpack_from('<QIHH', index.image, p)
            if callback and not BASE <= callback < BASE+len(index.image):
                raise ValueError('Current callback outside image')
            methods.append(dict(ordinal=ordinal, callback=hex(callback), signature=f'{signature:08X}',
                raw_flags=[a, b], entry_rva=hex(p)))
        result.append(dict(descriptor=hex(value[1]), registry_record=hex(at),
            type_write_instruction=hex(sites[at]), table=hex(table), methods=methods))
    return result
