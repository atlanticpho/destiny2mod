"""Trace current clip codec inputs and compare bounded current-byte primitives.

No game, host DLL, old backend, dynamic-cache fabrication or complete decoder
is executed. Isolated original x64 functions/one normalization block run only
with explicitly bounded source/harness inputs and original image constants.
Their parity does not establish the complete codec, control rig or a skill.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
import sys

PROJECT = _project_path(Path(__file__)).resolve().parents[3]
for directory in (_project_path(PROJECT / 'build/weapon-tools/python'), _project_path(PROJECT / 'tools/weapon_pipeline')):
    sys.path.insert(0, str(directory))

import numpy as np
import unicorn
import capstone
from unicorn import x86_const as ux
from capstone import x86 as cx
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex
from probe_current_native_schemas import declared_fields
from trace_action_graph import typed
from trace_player import resource
import current_codec_primitives as math_reference


IMAGE = _project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin')
EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
RIG_TOOL_SHA = '492e3bf1160b2887d385e99bfbec8528f04555990e22cf753a7ccabdae6cb55f'
LEAVES = {0x51A560: 0x51A60F, 0x7F140: 0x7F151, 0xD7A2E0: 0xD7A2F5}
NATIVE_FUNCTIONS = (0x51AD70, 0x51D730, 0x519CA0, 0x60E250, 0x60EFE0, 0x2115690,
                    0x16C3510, 0x6100B0, 0x6101A0, 0x610470, 0x16C5030,
                    0x16C36E0, 0x21152A0, 0x1AAE150)
VM_FUNCTIONS = (0x6100B0, 0x6101A0, 0x610470, 0x16C5030, 0x16C36E0, 0x21152A0, 0x1AAE150)
NORMALIZE_BLOCK = (0x16C3666, 0x16C36D4)
EXPECTED = {
    0x51D7A5: 'call 0x14051ad70', 0x519D44: 'call 0x14051ad70',
    0x51B32A: 'lea r13, [rbx + 0x10]',
    0x51B32E: 'movsx eax, word ptr [r13 + 0x130]',
    0x51BA4F: 'call 0x14007f140',
    0x51BA54: 'movsx edx, byte ptr [rax]',
    0x51BAC3: 'call 0x140610e20', 0x51BAAB: 'call 0x14060e250',
    0x51BA93: 'call 0x14060efe0', 0x51BA7B: 'call 0x142115690',
    0x51BDA1: 'call 0x140d7a2e0',
    0x51BE15: 'call 0x140610e20', 0x51BDFD: 'call 0x14060e250',
    0x51BDE5: 'call 0x14060efe0', 0x51BDCD: 'call 0x142115690',
    0x60E2CB: 'call 0x1416c3510',
    0x60F05B: 'call 0x1416c36e0',
    0x211570B: 'call 0x1421152a0',
    0x16C35CC: 'call 0x1406101a0', 0x16C3661: 'call 0x140610470',
    0x61059B: 'call 0x1406100b0', 0x6105B4: 'call 0x1406100b0',
    0x610665: 'call 0x1416c5030',
    0x6100ED: 'and ax, 0xfffe',
    0x610106: 'mulss xmm8, xmm0', 0x61010B: 'mulss xmm1, xmm0',
    0x61011F: 'mulss xmm2, xmm0',
    0x16C50C8: 'divss xmm3, xmm4', 0x16C50CC: 'divss xmm1, xmm4',
    0x16C50D3: 'mulss xmm1, xmm5',
    0x16C50D7: 'andps xmm0, xmm6', 0x16C50DA: 'mulss xmm0, xmm1',
}


def sha(data):
    return hashlib.sha256(data).hexdigest()


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def parts_for(native, function):
    if function in LEAVES:
        return [(function, LEAVES[function], None)]
    entry = native.entry(function)
    if entry is None or native.owners[entry[0]] != function:
        raise ValueError(f'Current function unwind owner differs: {function:X}')
    return native.groups[function]


class BoundedVM:
    """Original current bytes, immutable constants and finite in-memory inputs.

    Pages are mapped for x86 access, but read/write/fetch hooks additionally
    enforce logical extents. Unknown code, reads, writes and cookie failure are
    rejected. No external function is stubbed and no resource cache is filled.
    """
    SOURCE, BUFFER, STACK, STOP = 0x210000000, 0x200000000, 0x300000000, 0x400000000

    def __init__(self, native):
        self.native, self.vm = native, unicorn.Uc(unicorn.UC_ARCH_X86, unicorn.UC_MODE_64)
        self.code_ranges, self.constants, self.instructions = [], [], {}
        pages = set()
        for function in (*VM_FUNCTIONS, *LEAVES):
            for a, b, _ in parts_for(native, function):
                self.code_ranges.append((BASE + a, BASE + b))
        self.code_ranges.append((BASE + NORMALIZE_BLOCK[0], BASE + NORMALIZE_BLOCK[1]))
        for a, b in self.code_ranges:
            pages.update(range(a & ~4095, (b + 4095) & ~4095, 4096))
            for ins in native.md.disasm(native.image[a - BASE:b - BASE], a):
                self.instructions[ins.address] = ins
                for op in ins.operands:
                    if op.type == cx.X86_OP_MEM and op.mem.base == cx.X86_REG_RIP:
                        target = ins.address + ins.size + op.mem.disp
                        self.constants.append((target, target + op.size))
                        pages.update(range(target & ~4095, (target + op.size + 4095) & ~4095, 4096))
        for page in sorted(pages):
            self.vm.mem_map(page, 4096)
            self.vm.mem_write(page, native.image[page - BASE:page - BASE + 4096])
            self.vm.mem_protect(page, 4096, unicorn.UC_PROT_READ | (unicorn.UC_PROT_EXEC if
                any(a < page + 4096 and page < b for a, b in self.code_ranges) else 0))
        self.vm.mem_map(self.BUFFER, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_WRITE)
        self.vm.mem_map(self.STACK, 0x20000, unicorn.UC_PROT_READ | unicorn.UC_PROT_WRITE)
        self.vm.mem_map(self.STOP, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_EXEC)
        self.source_length = self.source_mapped = 0
        self.instruction_count, self.calls, self.functions_seen = 0, Counter(), Counter()
        self.mem_reads = self.mem_writes = 0
        self.vm.hook_add(unicorn.UC_HOOK_CODE, self.on_code)
        self.vm.hook_add(unicorn.UC_HOOK_MEM_READ | unicorn.UC_HOOK_MEM_WRITE, self.on_memory)

    def on_code(self, vm, address, size, _):
        if address == self.STOP:
            vm.emu_stop()
            return
        if address not in self.instructions or not any(a <= address < address + size <= b for a, b in self.code_ranges):
            raise RuntimeError(f'Rejected execution outside admitted current instructions: {address:X}')
        self.instruction_count += 1
        ins = self.instructions[address]
        if ins.mnemonic == 'call':
            self.calls[f'{address - BASE:08X} {ins.op_str}'] += 1

    def on_memory(self, vm, access, address, size, value, _):
        write = access == unicorn.UC_MEM_WRITE
        stack = self.STACK <= address < address + size <= self.STACK + 0x20000
        harness = self.BUFFER <= address < address + size <= self.BUFFER + 0x140
        source = self.SOURCE <= address < address + size <= self.SOURCE + self.source_length
        constant = any(a <= address < address + size <= b for a, b in self.constants)
        if not (stack or harness or (not write and (source or constant))):
            raise RuntimeError(f'Rejected {"write" if write else "read"} outside logical extents: {address:X}+{size}')
        if write:
            self.mem_writes += 1
        else:
            self.mem_reads += 1

    def load_source(self, data):
        if self.source_mapped:
            self.vm.mem_unmap(self.SOURCE, self.source_mapped)
        self.source_mapped = (len(data) + 4095) & ~4095
        self.source_length = len(data)
        self.vm.mem_map(self.SOURCE, self.source_mapped)
        self.vm.mem_write(self.SOURCE, data)
        self.vm.mem_protect(self.SOURCE, self.source_mapped, unicorn.UC_PROT_READ)

    def execute(self, function, args, xmm=None, stack_args=(), block=False):
        for name in ('RAX', 'RBX', 'RCX', 'RDX', 'RSI', 'RDI', 'RBP', *('R' + str(n) for n in range(8, 16))):
            self.vm.reg_write(getattr(ux, 'UC_X86_REG_' + name), 0)
        for n in range(16):
            self.vm.reg_write(getattr(ux, 'UC_X86_REG_XMM' + str(n)), 0)
        rsp = self.STACK + (0x10000 if block else 0x10008)
        self.vm.reg_write(ux.UC_X86_REG_RSP, rsp)
        self.vm.mem_write(rsp - 0x2000, b'\0' * 0x2200)
        self.vm.mem_write(rsp, struct.pack('<Q', self.STOP))
        for i, value in enumerate(stack_args):
            self.vm.mem_write(rsp + 0x28 + i * 8, struct.pack('<Q', value))
        for name, value in args.items():
            self.vm.reg_write(getattr(ux, 'UC_X86_REG_' + name), value)
        for name, value in (xmm or {}).items():
            self.vm.reg_write(getattr(ux, 'UC_X86_REG_' + name), int.from_bytes(struct.pack('<4f', *value), 'little'))
        end = BASE + NORMALIZE_BLOCK[1] if block else self.STOP
        before = self.instruction_count
        self.vm.emu_start(BASE + function, end, count=20000)
        if self.vm.reg_read(ux.UC_X86_REG_RIP) != end:
            raise RuntimeError('Bounded current leaf did not reach its admitted return/end')
        self.functions_seen[f'{function:08X}'] += 1
        return self.instruction_count - before

    def context(self, time, frames):
        self.execute(0x51A560, dict(RCX=self.BUFFER, R8=frames), {'XMM1': [time, 0., 0., 0.]})
        return bytes(self.vm.mem_read(self.BUFFER, 48))

    def normalized(self, quaternion):
        rsp = self.STACK + 0x10000
        # execute() clears its stack; these four float inputs must be installed
        # after register/stack preparation, immediately before the block starts.
        original = self.vm.emu_start
        def start(begin, end, **kwargs):
            self.vm.mem_write(rsp + 0x40, struct.pack('<4f', *quaternion))
            return original(begin, end, **kwargs)
        self.vm.emu_start = start
        try:
            self.execute(NORMALIZE_BLOCK[0], dict(RSI=self.BUFFER + 0x100), block=True)
        finally:
            self.vm.emu_start = original
        return np.array(struct.unpack('<4f', self.vm.mem_read(self.BUFFER + 0x100, 16)))

    def output(self):
        return np.array(struct.unpack('<4f', self.vm.mem_read(self.BUFFER + 0x100, 16)))


def array_record(data, head, stride, cls):
    offsets = typed(data, head, stride, cls)
    return dict(header_offset=head, stride=stride, element_class=f'{cls:08X}', count=len(offsets),
                data_offset=offsets[0] if offsets else None,
                raw_header_hex=data[head:head + 16].hex()), offsets


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    args = p.parse_args()
    out = args.out.resolve()
    lock = read(out / 'source_lock_extended.json')
    if lock['exe_sha256'] != EXE_SHA:
        raise ValueError('Current source executable lock differs')
    rig_tool = _project_path(PROJECT / 'tools/destiny_skill_assets/latest/probe_current_control_rig.py')
    if sha(rig_tool.read_bytes()) != RIG_TOOL_SHA:
        raise ValueError('Frozen rig static probe fingerprint changed')
    rig_probe = read(out / 'current_control_rig_probe.json')
    if rig_probe['analysis_tool_sha256'] != RIG_TOOL_SHA:
        raise ValueError('Frozen rig report/tool association differs')
    native = CurrentNativeIndex(IMAGE)
    if rig_probe['current_image']['sha256'] != native.sha256:
        raise ValueError('Rig/clip static probes use different current images')
    schemas = CurrentSchemaIndex(native)
    schema_records = {}
    for tag in ('80808BE0', '80808B1F', '80808B23', '80808B24', '80808B25', '80808B26',
                '80808B56', '80808B40', '80808B41', '80808B42', '80808B43', '80808B45'):
        row = schemas.schema(tag)
        row['declared_properties'] = declared_fields(schemas, row)
        schema_records[tag] = row
    fields = {r['byte_offset']: r['type_handle'] for r in schema_records['80808BE0']['declared_properties']['fields']}
    if fields.get(16) != '80808B1F' or schema_records['80808B1F']['declared_value_size'] != 320:
        raise ValueError('Current clip inline header declaration differs')
    fields = {r['byte_offset']: r['type_handle'] for r in schema_records['80808B1F']['declared_properties']['fields']}
    if fields.get(0) != '80808B26' or fields.get(8) != '80808B26':
        raise ValueError('Current codec source-pointer declarations differ')
    by_rva, function_records = {}, []
    for function in (*NATIVE_FUNCTIONS, *LEAVES):
        parts = parts_for(native, function)
        for a, b, _ in parts:
            by_rva.update((ins.address - BASE, ins) for ins in native.md.disasm(native.image[a:b], BASE + a))
        function_records.append(dict(rva=f'{function:08X}', parts=[dict(start=f'{a:08X}', end=f'{b:08X}',
            unwind_rva=f'{u:08X}' if u else None, sha256=sha(native.image[a:b])) for a, b, u in parts],
            leaf_bounds_are_explicit_when_no_unwind=function in LEAVES))
    instructions = []
    for rva, text in EXPECTED.items():
        ins = by_rva.get(rva)
        if ins is None or ins.mnemonic + ' ' + ins.op_str != text:
            raise ValueError(f'Current codec instruction changed: {rva:X}')
        instructions.append(dict(rva=f'{rva:08X}', raw_hex=bytes(ins.bytes).hex(), instruction=text))
    vm = BoundedVM(native)
    db = sqlite3.connect((out / 'package_index.sqlite3').as_uri() + '?mode=ro', uri=True)
    samples, comparisons, getter_checks, context_checks = [], [], [], []
    packed_endpoint_checks, tangent_checks = [], []
    catalog = {row['hash']: row for row in read(out / 'decoded_controls/catalog.json')}
    for tag, pointer, expected_version in (('80A8A607', 24, 1), ('80A8A001', 24, 2),
                                           ('80A8A004', 24, 3), ('80A8A000', 16, 3)):
        path = out / 'raw' / (tag + '.bin')
        data = path.read_bytes()
        entry = db.execute('SELECT class,size,package,entry_index,package_id,patch FROM entries WHERE hash=?',
                           (int(tag, 16),)).fetchall()
        if len(entry) != 1 or entry[0][0] != 0x80808BE0 or entry[0][1] != len(data) or sha(data) != catalog[tag]['sha256']:
            raise ValueError('Current sample source package/class/size/SHA differs')
        payload = resource(data, pointer)
        version, ns, nr, nt = struct.unpack_from('<4H', data, payload[1])
        frames = struct.unpack_from('<H', data, 0x140)[0] if pointer == 24 else 1
        if version != expected_version or payload[0] != {1: 0x80808B43, 2: 0x80808B42, 3: 0x80808B40}[version]:
            raise ValueError('Current sample codec class/version differs')
        codec = payload[1]
        arrays = {}
        layout = ((16, 2, 0x80800006), (32, 2, 0x80800006), (48, 1, 0x80800009),
                  (64, 1, 0x80800009), (80, 4, 0x8080000F), (96, 4, 0x8080000F), (112, 2, 0x80800006)) if version == 1 else (
                  ((24, 2, 0x8080000A), (40, 4, 0x8080000F), (56, 4, 0x8080000F)) if version == 2 else
                  ((56, 2, 0x8080000A), (72, 4, 0x8080000F), (88, 4, 0x8080000F)))
        array_metadata = []
        for relative, stride, cls in layout:
            meta, offsets = array_record(data, codec + relative, stride, cls)
            array_metadata.append(meta)
            arrays[relative] = offsets
        map_head = 0xE8 if pointer == 24 else 0xB8
        map_meta, map_offsets = array_record(data, map_head, 2, 0x8080000A)
        channels = [struct.unpack_from('<H', data, off)[0] for off in map_offsets]
        if len(channels) != nr:
            raise ValueError('Current rotation map count differs from codec count')
        vm.load_source(data)
        vm.execute(0x7F140 if pointer == 16 else 0xD7A2E0, dict(RCX=vm.SOURCE + 16))
        actual_pointer = vm.vm.reg_read(ux.UC_X86_REG_RAX) - vm.SOURCE
        if actual_pointer != codec:
            raise ValueError('Current source pointer getter disagrees with declared/raw pointer')
        getter_checks.append(dict(hash=tag, pointer_offset=pointer, expected_payload_offset=codec,
            current_byte_payload_offset=actual_pointer, matched=True))
        npz_path = out / 'decoded_controls' / (tag + '.npz')
        with np.load(npz_path) as npz:
            inferred = npz['rotation_xyzw'].copy()
        sample = dict(hash=tag, source_sha256=sha(data), bytes=len(data), package=entry[0][2],
            entry_index=entry[0][3], package_id=entry[0][4], patch=entry[0][5], source_class='80808BE0',
            inline_header_class='80808B1F', inline_header_offset=16, codec_pointer_offset=pointer,
            codec_payload_offset=codec, codec_class=f'{payload[0]:08X}', version_raw=version,
            frames=frames, rotation_tracks=nr, counts=[ns, nr, nt], array_records=array_metadata,
            rotation_map=map_meta, rotation_channels=channels, inferred_npz_sha256=sha(npz_path.read_bytes()))
        samples.append(sample)
        time_values = [float(i) for i in range(frames)] + ([.5, (frames - 1) / 2. + .25] if frames > 1 else [])
        for time in sorted(set(time_values)):
            context_raw = vm.context(time, frames)
            context = math_reference.frame_context(time, frames)
            if struct.unpack_from('<II', context_raw, 4) != (context['first'], context['second']):
                raise ValueError('Current frame context integer reference differs')
            weights = struct.unpack_from('<f', context_raw, 16)[0], struct.unpack_from('<f', context_raw, 32)[0]
            context_checks.append(dict(hash=tag, time=time, raw_context_hex=context_raw.hex(),
                first=context['first'], second=context['second'], weights=weights,
                reference_max_error=max(abs(weights[0] - float(context['second_weight'])),
                                        abs(weights[1] - float(context['first_weight'])))))
            for track in range(nr):
                raw_curve = reference_raw = None
                if version == 1:
                    start = struct.unpack_from('<h', data, arrays[112][ns + track])[0]
                    if start == 0:
                        raise ValueError('Zero curve/dense selector is outside verified paths')
                    if start < 0:
                        offset = arrays[16][-start - 1]
                        if -start - 1 + frames * 3 > len(arrays[16]):
                            raise ValueError('Current dense rotation exceeds source array')
                        words = np.array(struct.unpack_from('<' + str(frames * 3) + 'H', data, offset)).reshape(frames, 3)
                        vm.execute(0x6101A0, dict(RCX=vm.BUFFER, RDX=vm.SOURCE + offset, R8=vm.BUFFER + 0x100),
                                   stack_args=[0])
                        actual, reference = vm.output(), math_reference.dense_packed_rotation(words, time, frames)
                        path_name, source_offsets = 'type1_dense_rotation', dict(selector_offset=arrays[112][ns + track], dense_offset=offset)
                    else:
                        curve = arrays[32][start - 1]
                        ti, tangent, segment_count = struct.unpack_from('<3H', data, curve)
                        if not 0 < segment_count <= 4096 or start - 1 + 3 + (segment_count + 1) * 3 > len(arrays[32]):
                            raise ValueError('Current curve endpoint bounds differ')
                        if ti + segment_count > len(arrays[48]) or tangent + segment_count * 4 > len(arrays[64]):
                            raise ValueError('Current curve time/tangent bounds differ')
                        words = np.array(struct.unpack_from('<' + str((segment_count + 1) * 3) + 'H', data, curve + 6)).reshape(segment_count + 1, 3)
                        deltas = np.array([data[off] for off in arrays[48][ti:ti + segment_count]])
                        tangent_values = np.array([data[off] for off in arrays[64][tangent:tangent + segment_count * 4]]).reshape(segment_count, 4)
                        vm.execute(0x610470, dict(RCX=vm.BUFFER, RDX=segment_count, R8=vm.SOURCE + curve + 6,
                            R9=vm.SOURCE + arrays[48][ti]), stack_args=[vm.SOURCE + arrays[64][tangent], vm.BUFFER + 0x100, 0, 0])
                        if vm.vm.reg_read(ux.UC_X86_REG_RAX) & 0xFF != 1:
                            raise ValueError('Current curve primitive rejected bounded sample')
                        raw_curve = vm.output()
                        reference_raw = math_reference.curved_rotation_raw(words, deltas, tangent_values, time, frames)
                        actual, reference = vm.normalized(raw_curve), math_reference.normalize_quaternion(reference_raw)
                        path_name, source_offsets = 'type1_curved_rotation', dict(selector_offset=arrays[112][ns + track],
                            curve_offset=curve, time_offset=arrays[48][ti], tangent_offset=arrays[64][tangent], segment_count=segment_count)
                elif version == 2:
                    scalar_start = ns + track * 4
                    begin = scalar_start * frames
                    words = np.array([struct.unpack_from('<H', data, off)[0] for off in arrays[24][begin:begin + frames * 4]]).reshape(frames, 4)
                    ranges = np.array([struct.unpack_from('<f', data, off)[0] for off in arrays[40][scalar_start:scalar_start + 4]])
                    offsets = np.array([struct.unpack_from('<f', data, off)[0] for off in arrays[56][scalar_start:scalar_start + 4]])
                    vm.execute(0x16C36E0, dict(RCX=vm.SOURCE + codec, RDX=track, R8=vm.BUFFER, R9=vm.BUFFER + 0x100))
                    actual, reference = vm.output(), math_reference.uniform_rotation(words, ranges, offsets, time, frames)
                    path_name, source_offsets = 'type2_rotation', dict(raw_data_offset=arrays[24][begin], ranges_offset=arrays[40][scalar_start], offsets_offset=arrays[56][scalar_start])
                else:
                    begin = (ns + track * 4) * frames
                    words = np.array([struct.unpack_from('<H', data, off)[0] for off in arrays[56][begin:begin + frames * 4]]).reshape(frames, 4)
                    vm.execute(0x21152A0, dict(RCX=vm.SOURCE + codec, RDX=track, R8=vm.BUFFER, R9=vm.BUFFER + 0x100))
                    actual, reference = vm.output(), math_reference.fixed_range_rotation(words, time, frames)
                    path_name, source_offsets = 'type3_rotation', dict(raw_data_offset=arrays[56][begin])
                error = float(np.max(np.abs(actual - reference)))
                if not np.isfinite(actual).all() or error > 1e-5:
                    raise ValueError(f'Current byte/reference rotation mismatch {tag}/{track}/{time}: {error}')
                # Explicit real-source leaf checks supplement the complete
                # curve/dense samples; no endpoint or tangent input is invented.
                if version == 1 and time == 0. and track < 6:
                    endpoint_offset = curve + 6 if start > 0 else offset
                    endpoint_native = []
                    for endpoint_index in range(2):
                        source_offset = endpoint_offset + endpoint_index * 6
                        vm.execute(0x6100B0, dict(RCX=vm.SOURCE + source_offset, RDX=vm.BUFFER + 0x100))
                        native_raw = bytes(vm.vm.mem_read(vm.BUFFER + 0x100, 20))
                        native_value = np.array(struct.unpack_from('<4f', native_raw, 4))
                        reference_value = math_reference.packed_quaternion(words[endpoint_index])
                        leaf_error = float(np.max(np.abs(native_value - reference_value)))
                        if leaf_error > 1e-5:
                            raise ValueError('Current real-source packed endpoint mismatch')
                        endpoint_native.append(native_value)
                        packed_endpoint_checks.append(dict(hash=tag, track=track, endpoint=endpoint_index,
                            source_offset=source_offset, source_raw_hex=data[source_offset:source_offset + 6].hex(),
                            packed_words=words[endpoint_index].tolist(), current_byte_raw_output_hex=native_raw.hex(),
                            current_byte_xyzw=native_value.tolist(), current_math_xyzw=reference_value.tolist(),
                            current_math_max_error=leaf_error, native_function_rva='006100B0'))
                    if start > 0:
                        first, second = endpoint_native
                        tangent_raw = tangent_values[0]
                        table = np.zeros((4, 4), dtype=np.float32)
                        table[:, 0], table[:, 1] = first, second
                        vm.vm.mem_write(vm.BUFFER + 0x80, table.tobytes())
                        high = (tangent_raw >> 4).astype(np.int16) - 7
                        low = (tangent_raw & 15).astype(np.int16) - 7
                        tangent_struct = struct.pack('<I4b4b', 4, *high, *low)
                        vm.vm.mem_write(vm.BUFFER + 0x120, tangent_struct)
                        vm.execute(0x16C5030, dict(RCX=vm.BUFFER + 0x80, RDX=vm.BUFFER + 0x120))
                        native_table = np.frombuffer(vm.vm.mem_read(vm.BUFFER + 0x80, 64), dtype=np.float32).reshape(4, 4)
                        native_slopes = native_table[:, 2:4].T.copy()
                        reference_slopes = np.array(math_reference.rotation_tangents(first, second, tangent_raw))
                        leaf_error = float(np.max(np.abs(native_slopes - reference_slopes)))
                        if leaf_error > 1e-5:
                            raise ValueError('Current real-source tangent mismatch')
                        tangent_checks.append(dict(hash=tag, track=track, segment=0,
                            source_endpoint_offset=endpoint_offset, source_endpoint_raw_hex=data[endpoint_offset:endpoint_offset + 12].hex(),
                            source_tangent_offset=arrays[64][tangent], source_tangent_raw_hex=data[arrays[64][tangent]:arrays[64][tangent] + 4].hex(),
                            native_input_struct_hex=tangent_struct.hex(), current_byte_slopes=native_slopes.tolist(),
                            current_math_slopes=reference_slopes.tolist(), current_math_max_error=leaf_error,
                            native_function_rva='016C5030'))
                inferred_value = inferred[int(time), channels[track]] if time.is_integer() else None
                comparisons.append(dict(hash=tag, pointer_offset=pointer, path=path_name, track=track,
                    channel=channels[track], time_in_frames=time, source_offsets=source_offsets,
                    current_byte_xyzw=actual.tolist(), current_math_xyzw=reference.tolist(),
                    current_byte_raw_curve_xyzw=raw_curve.tolist() if raw_curve is not None else None,
                    current_math_raw_curve_xyzw=reference_raw.tolist() if reference_raw is not None else None,
                    current_raw_curve_max_error=float(np.max(np.abs(raw_curve - reference_raw))) if raw_curve is not None else None,
                    current_math_max_error=error,
                    inferred_npz_xyzw=inferred_value.tolist() if inferred_value is not None else None,
                    inferred_npz_max_error=float(np.max(np.abs(actual - inferred_value))) if inferred_value is not None else None,
                    complete_decoder_equivalence_verified=False))
    db.close()
    asm_directory = out / 'current_clip_codec_static'
    asm_directory.mkdir(exist_ok=True)
    asm_artifacts = []
    for name, functions in (('clip_route', (0x51AD70, 0x51D730, 0x519CA0)),
                            ('rotation_paths', (0x60E250, 0x60EFE0, 0x2115690, 0x16C3510, 0x16C36E0, 0x21152A0)),
                            ('rotation_primitives', (0x6100B0, 0x6101A0, 0x610470, 0x16C5030, 0x1AAE150, *LEAVES))):
        lines = [f'; Current image SHA256 {native.sha256}', '; Original current bytes; linear unwind listing may include table data.']
        for function in functions:
            lines.append(f'; owner/explicit leaf RVA {function:08X}')
            for a, b, unwind in parts_for(native, function):
                lines.append(f'; part RVA {a:08X}..{b:08X}, unwind {unwind}')
                lines.extend(f'{i.address - BASE:08X}: {bytes(i.bytes).hex():24} {i.mnemonic} {i.op_str}'
                    for i in native.md.disasm(native.image[a:b], BASE + a))
        path = asm_directory / (name + '.asm')
        path.write_text('\n'.join(lines) + '\n', encoding='utf-8')
        asm_artifacts.append(dict(path=path.relative_to(out).as_posix(), sha256=sha(path.read_bytes())))
    stats = {}
    for path_name in sorted({row['path'] for row in comparisons}):
        rows = [row for row in comparisons if row['path'] == path_name]
        errors = [r['inferred_npz_max_error'] for r in rows if r['inferred_npz_max_error'] is not None]
        stats[path_name] = dict(samples=len(rows), current_math_max_error=max(r['current_math_max_error'] for r in rows),
            inferred_npz_compared=len(errors), inferred_npz_max_error=max(errors, default=None),
            inferred_npz_samples_over_1e_minus5=sum(e > 1e-5 for e in errors))
    constants = [dict(rva=f'{a - BASE:08X}', size=b - a, raw_hex=native.image[a - BASE:b - BASE].hex())
                 for a, b in sorted(set(vm.constants))]
    report = dict(schema_version=1, status='current_rotation_primitive_bytes_sampled_complete_decoder_unverified',
        analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()), current_math_tool_sha256=sha(_project_path(Path(math_reference.__file__)).read_bytes()),
        evidence_inputs={name: sha((out / name).read_bytes()) for name in ('source_lock_extended.json', 'current_control_rig_probe.json', 'decoded_controls/catalog.json')},
        current_image=dict(path=IMAGE.relative_to(PROJECT).as_posix(), sha256=native.sha256,
            bytes=len(native.image), base=f'{BASE:X}', partial_offline_bootstrap=True),
        executable_sha256=EXE_SHA, executable_version=lock['exe_version'],
        current_compiler_schemas=schema_records, functions=function_records, asserted_instructions=instructions,
        source_samples=samples, source_pointer_getter_current_byte_checks=getter_checks,
        frame_context_checks=context_checks, packed_endpoint_checks=packed_endpoint_checks,
        rotation_tangent_checks=tangent_checks, rotation_comparisons=comparisons, statistics=stats,
        input_data_flow=[
            'Current80808BE0 compiler declaration owns80808B1F at+10; the latter declares codec pointer members at+0/+8 and map aggregates at+98/+C8.',
            'Current51AD70 forms r13=resolved object+10; fixed/dynamic calls7F140/D7A2E0 resolve r13+0/+8. The sampled source bytes produce identical pointer targets in isolated current getters.',
            'Current51AD70 dispatches payload byte0 cases0/1/2/3 to610E20/60E250/60EFE0/2115690; current wrappers select mapped rotation channels and call16C3510/16C36E0/21152A0.',
            'Current type1 rotation wrapper uses signed selectors, dense6101A0 or curve610470, then a native normalization block. Only explicit bounded functions/block are emulated here; the serialized/runtime starts-array type-dispatch is not bypassed inside an executed wrapper.',
        ],
        comparison_tolerance=dict(current_math_quaternion_max_component_absolute=1e-5,
            inferred_npz_difference_threshold_for_reporting=1e-5),
        vm=dict(engine='Unicorn', version=unicorn.__version__, capstone_version=capstone.__version__, original_current_bytes_only=True,
            instruction_count=vm.instruction_count, function_entry_counts=dict(vm.functions_seen),
            observed_call_sites=dict(vm.calls), memory_reads=vm.mem_reads, memory_writes=vm.mem_writes,
            immutable_rip_inputs=constants, source_memory_read_only=True, source_reads_bounded_by_actual_file_length=True,
            harness_buffer_logical_extent=0x140, harness_stack_extent=0x20000, instruction_limit_per_entry=20000,
            native_cookie_checker_executed_without_stub=True, dynamic_cache_fabricated=False,
            normalization_block_rva_bounds=[f'{v:08X}' for v in NORMALIZE_BLOCK],
            normalization_block_input='Original curve float4 at stack+40; output rsi; block stops before epilogue. This is explicit block emulation, not a complete wrapper call.'),
        rejected_or_unconfirmed=[
            'The resolved resource object in51AD70 depends on currentRVA03019600 dynamic cache, still zero; whole51AD70 was not emulated.',
            'The runtime type identity of resolved source objects and serialized array class descriptors remains unbridged; identical declarations and pointers are structural/candidate evidence.',
            'Whole type1 wrapper16C3510 reads runtime starts-array type identity through a global descriptor pointer; no dynamic state was fabricated to run it.',
            'Only rotation paths in four source payload samples were checked. Scale/translation paths and type0 remain unverified here.',
            'Source channel indices and root/control solve semantics, additive flags, FPS, view, stage, event, skill and multiplayer animation remain unverified.',
            'Inferred NPZ differences are measured against its existing output, not upgraded to current native full-decoder truth.',
            'Packed X multiplies the current1/32767 float constant after clearing the low bit; the old shared1/32766 expression must not be presented as identical.',
        ],
        asm_artifacts=asm_artifacts,
        confirmed=dict(current_image_identity_verified=True, current_declared_clip_header_structure_verified=True,
            source_pointer_getter_sample_parity_verified=True, current_rotation_primitives_sample_parity_verified=True,
            current_packed_endpoint_real_source_sample_parity_verified=bool(packed_endpoint_checks),
            current_rotation_tangent_real_source_sample_parity_verified=bool(tangent_checks),
            current_type1_dense_rotation_samples_verified='type1_dense_rotation' in stats,
            current_type1_curve_rotation_samples_verified='type1_curved_rotation' in stats,
            current_type2_rotation_samples_verified='type2_rotation' in stats,
            current_type3_rotation_samples_verified='type3_rotation' in stats,
            native_primitive_vm_executed=True, native_full_decoder_executed=False,
            current_runtime_input_type_bridge_verified=False, complete_codec1_decoder_equivalence_verified=False,
            original_decoder_equivalence_verified=False, animation_channel_mapping_verified=False,
            control_pose_solver_verified=False, pose_solver=False, skill_binding_verified=False,
            first_person_retarget_verified=False, third_person_retarget_verified=False,
            host_game_execution=False, host_dll_loading=False, old_backend_executed=False,
            dynamic_cache_fabricated=False, raw_skill_animation_exports=0),
        next_steps=['Expand current-byte scale/translation primitive evidence, retaining separate per-version status.',
            'Recover runtime array-descriptor initialization/source identity before attempting complete codec1 wrapper parity.',
            'Version only proved current mathematical paths into the adapter; preserve unsupported/inferred paths and full decoder parity=false.',
            'Then solve current control hierarchy and independently retarget views after actual skill/phase/event binding.'])
    (out / 'current_clip_codec_probe.json').write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print('current-byte rotation primitive comparisons', len(comparisons), 'statistics', json.dumps(stats),
          '; complete decoder false; control solver false')


if __name__ == '__main__':
    main()
