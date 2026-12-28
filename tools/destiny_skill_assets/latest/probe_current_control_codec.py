"""Bounded current-byte follow-up for complete serialized control components.

Original current wrapper bytes run against real bounded source files and an
explicit harness map/output ABI. Type1 is separately labelled conditional on
the read-only partial snapshot's uninitialized starts descriptor. No descriptor
or runtime cache is filled, no host DLL/game/old backend is invoked, and neither
the enclosing runtime clip dispatcher nor control rig is claimed equivalent.
"""
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import sqlite3
import struct

import numpy as np

import current_control_codec as decoder
import probe_current_clip_codec as frozen
from preserve_npz import save_or_verify

PROJECT, BASE = frozen.PROJECT, frozen.BASE
INITIALIZERS = {
    0x396E0: (0x396F1, 0x21DE490, 0x302F8B0, '660f6f05a84d1a02660f7f05c061ff02c3'),
    0x39740: (0x39751, 0x21DE2C0, 0x302F8F0, '660f6f05784b1a02660f7f05a061ff02c3'),
}
FUNCTIONS = tuple(sorted(set((*frozen.VM_FUNCTIONS, *frozen.LEAVES, 0x610E20,
    0x60E250, 0x60E060, 0x60E330, 0x16C3510, 0x60F460, 0x60FB50,
    0x60EFE0, 0x60EEE0, 0x60F0C0, 0x2115690, 0x21155C0, 0x2115870, *INITIALIZERS))))
DESCRIPTOR_POINTER_RVA, DESCRIPTOR_RVA = 0x2A37868, 0x3E41C10
INPUT_TOOLS = {
    'probe_current_clip_codec.py': '5def39fce96477cfbc0db0b60e5b7b2bd383977dd733aa986c58bf79d7502b8b',
    'current_codec_primitives.py': '31a5185f8f79c715afee112b21318bec0edabbef1b60d3f62412f9f733966c96',
}
DEFAULT_TAGS = ('80A8A000', '80A8A001', '80A8A004', '80A8AE8E', '80A8AE96',
                '80A8AEA3', '80A8A137', '80A8A31F', '80A8A4F8', '80A8A7A8', '80A8B8AC')


def parts_for(native, function):
    if function in INITIALIZERS:
        end, source, destination, raw_hex = INITIALIZERS[function]
        if native.image[function:end].hex() != raw_hex:
            raise ValueError('Current constant-copy initializer bytes changed')
        instructions = list(native.md.disasm(native.image[function:end], BASE + function))
        if len(instructions) != 3 or instructions[-1].mnemonic != 'ret':
            raise ValueError('Current constant-copy initializer boundary differs')
        for ins, index, expected in ((instructions[0], 1, source), (instructions[1], 0, destination)):
            operand = ins.operands[index]
            if ins.mnemonic != 'movdqa' or operand.type != frozen.cx.X86_OP_MEM or operand.mem.base != frozen.cx.X86_REG_RIP or ins.address + ins.size + operand.mem.disp != BASE + expected:
                raise ValueError('Current initializer does not copy the declared immutable constant')
        return [(function, end, None)]
    return frozen.parts_for(native, function)


class CurrentControlVM:
    """Logical read/write/fetch bounds over original current instructions only."""
    SOURCE, BUFFER, STACK, STOP = frozen.BoundedVM.SOURCE, frozen.BoundedVM.BUFFER, frozen.BoundedVM.STACK, frozen.BoundedVM.STOP
    OUTPUT = BUFFER + 0x1000

    def __init__(self, native, initialize_masks=True):
        self.native = native
        self.vm = frozen.unicorn.Uc(frozen.unicorn.UC_ARCH_X86, frozen.unicorn.UC_MODE_64)
        self.code_ranges, self.constants, self.instructions = [], [], {}
        self.snapshot_reads, self.calls, self.executed = Counter(), Counter(), Counter()
        self.instruction_count = self.reads = self.writes = 0
        self.initializer_active = None
        self.initializer_records = []
        self.source_length = self.source_mapped = 0
        self.output_size = 0
        pages = set()
        for function in FUNCTIONS:
            for a, b, _ in parts_for(native, function):
                self.code_ranges.append((BASE + a, BASE + b))
        for a, b in self.code_ranges:
            pages.update(range(a & ~4095, (b + 4095) & ~4095, 4096))
            for ins in native.md.disasm(native.image[a - BASE:b - BASE], a):
                self.instructions[ins.address] = ins
                for operand in ins.operands:
                    if operand.type == frozen.cx.X86_OP_MEM and operand.mem.base == frozen.cx.X86_REG_RIP:
                        target = ins.address + ins.size + operand.mem.disp
                        self.constants.append((target, target + operand.size))
                        pages.update(range(target & ~4095, (target + operand.size + 4095) & ~4095, 4096))
        pointer = struct.unpack_from('<Q', native.image, DESCRIPTOR_POINTER_RVA)[0]
        if pointer != BASE + DESCRIPTOR_RVA or native.image[DESCRIPTOR_RVA:DESCRIPTOR_RVA + 4] != bytes(4):
            raise ValueError('Current partial-snapshot starts descriptor changed')
        # Admit only these four actual image bytes; never initialize or replace them.
        self.snapshot_range = (pointer, pointer + 4)
        pages.add(pointer & ~4095)
        for page in sorted(pages):
            self.vm.mem_map(page, 4096)
            self.vm.mem_write(page, native.image[page - BASE:page - BASE + 4096])
            permission = frozen.unicorn.UC_PROT_READ
            if any(a < page + 4096 and page < b for a, b in self.code_ranges):
                permission |= frozen.unicorn.UC_PROT_EXEC
            self.vm.mem_protect(page, 4096, permission)
        self.vm.mem_map(self.BUFFER, 0x6000, frozen.unicorn.UC_PROT_READ | frozen.unicorn.UC_PROT_WRITE)
        self.vm.mem_map(self.STACK, 0x20000, frozen.unicorn.UC_PROT_READ | frozen.unicorn.UC_PROT_WRITE)
        self.vm.mem_map(self.STOP, 4096, frozen.unicorn.UC_PROT_READ | frozen.unicorn.UC_PROT_EXEC)
        self.vm.hook_add(frozen.unicorn.UC_HOOK_CODE, self.on_code)
        self.vm.hook_add(frozen.unicorn.UC_HOOK_MEM_READ | frozen.unicorn.UC_HOOK_MEM_WRITE, self.on_memory)
        for function, (end, source, destination, raw_hex) in (INITIALIZERS.items() if initialize_masks else []):
            before = bytes(self.vm.mem_read(BASE + destination, 16))
            self.vm.mem_protect((BASE + destination) & ~4095, 4096, frozen.unicorn.UC_PROT_READ | frozen.unicorn.UC_PROT_WRITE)
            self.initializer_active = function
            try:
                self.execute(function, {})
            finally:
                self.initializer_active = None
                self.vm.mem_protect((BASE + destination) & ~4095, 4096, frozen.unicorn.UC_PROT_READ)
            after = bytes(self.vm.mem_read(BASE + destination, 16))
            if after != native.image[source:source + 16]:
                raise ValueError('Original current mask initializer did not copy the actual immutable bytes')
            self.initializer_records.append(dict(function_rva=f'{function:08X}', end_rva=f'{end:08X}', raw_hex=raw_hex,
                original_function_sha256=frozen.sha(native.image[function:end]), source_rva=f'{source:08X}', destination_rva=f'{destination:08X}',
                original_source_raw_hex=native.image[source:source + 16].hex(), destination_snapshot_before_hex=before.hex(),
                destination_after_original_function_hex=after.hex(), exact_copy_verified=True, manually_filled=False,
                immutable_callback_pointer_matches=[dict(rva=f'{p:08X}', raw_hex=native.image[p:p + 8].hex()) for p in
                    range(0x2161E30, 0x2161E58, 8) if struct.unpack_from('<Q', native.image, p)[0] == BASE + function]))

    def on_code(self, vm, address, size, _):
        if address == self.STOP:
            vm.emu_stop(); return
        if address not in self.instructions or not any(a <= address < address + size <= b for a, b in self.code_ranges):
            raise RuntimeError(f'Rejected unknown current instruction {address:X}')
        self.instruction_count += 1
        self.executed[f'{address - BASE:08X}'] += 1
        ins = self.instructions[address]
        if ins.mnemonic == 'call':
            self.calls[f'{address - BASE:08X} {ins.op_str}'] += 1

    def on_memory(self, vm, access, address, size, value, _):
        write = access == frozen.unicorn.UC_MEM_WRITE
        stack = self.STACK <= address < address + size <= self.STACK + 0x20000
        context = self.BUFFER <= address < address + size <= self.BUFFER + 48
        selection = self.BUFFER + 0x80 <= address < address + size <= self.BUFFER + 0xC8
        output = self.OUTPUT <= address < address + size <= self.OUTPUT + self.output_size
        source = self.SOURCE <= address < address + size <= self.SOURCE + self.source_length
        constant = any(a <= address < address + size <= b for a, b in self.constants)
        snapshot = self.snapshot_range[0] <= address < address + size <= self.snapshot_range[1]
        initializer_write = (self.initializer_active is not None and write and
            BASE + INITIALIZERS[self.initializer_active][2] <= address < address + size <= BASE + INITIALIZERS[self.initializer_active][2] + 16 and
            self.vm.reg_read(frozen.ux.UC_X86_REG_RIP) == BASE + self.initializer_active + 8)
        if not (stack or context or selection or output or initializer_write or (not write and (source or constant or snapshot))):
            raise RuntimeError(f'Rejected {"write" if write else "read"} outside logical extent {address:X}+{size}')
        if snapshot:
            self.snapshot_reads[f'{address - BASE:08X}+{size}'] += 1
        if write: self.writes += 1
        else: self.reads += 1

    def load_source(self, data, span):
        if self.source_mapped: self.vm.mem_unmap(self.SOURCE, self.source_mapped)
        self.source_length = len(data); self.source_mapped = (len(data) + 4095) & ~4095
        self.output_size = span * 32
        self.vm.mem_map(self.SOURCE, self.source_mapped)
        self.vm.mem_write(self.SOURCE, data)
        self.vm.mem_protect(self.SOURCE, self.source_mapped, frozen.unicorn.UC_PROT_READ)

    def execute(self, function, args, xmm=None):
        for name in ('RAX', 'RBX', 'RCX', 'RDX', 'RSI', 'RDI', 'RBP', *('R' + str(n) for n in range(8, 16))):
            self.vm.reg_write(getattr(frozen.ux, 'UC_X86_REG_' + name), 0)
        for n in range(16): self.vm.reg_write(getattr(frozen.ux, 'UC_X86_REG_XMM' + str(n)), 0)
        rsp = self.STACK + 0x10008
        self.vm.reg_write(frozen.ux.UC_X86_REG_RSP, rsp)
        self.vm.mem_write(rsp - 0x2000, bytes(0x2200)); self.vm.mem_write(rsp, struct.pack('<Q', self.STOP))
        for name, value in args.items(): self.vm.reg_write(getattr(frozen.ux, 'UC_X86_REG_' + name), value)
        for name, value in (xmm or {}).items():
            self.vm.reg_write(getattr(frozen.ux, 'UC_X86_REG_' + name), int.from_bytes(struct.pack('<4f', *value), 'little'))
        self.vm.emu_start(BASE + function, self.STOP, count=2000000)
        if self.vm.reg_read(frozen.ux.UC_X86_REG_RIP) != self.STOP:
            raise RuntimeError('Current bounded wrapper did not return within instruction limit')

    def sample(self, clip, time):
        initial = np.zeros((clip['channel_span'], 8), dtype=np.float32)
        initial[:, 3] = initial[:, 7] = 1.
        self.vm.mem_write(self.OUTPUT, initial.tobytes())
        for codec in clip['codecs']:
            local_time = 0. if codec['pointer_offset'] == 16 else time
            self.execute(0x51A560, dict(RCX=self.BUFFER, R8=codec['frames']), {'XMM1': [local_time, 0., 0., 0.]})
            view = bytearray(72)
            for offset, count, record in zip((0, 24, 48), codec['counts'], codec['array_records'][:3]):
                struct.pack_into('<iiQ', view, offset, 0, count - 1, 0)
                struct.pack_into('<Q', view, offset + 16, self.SOURCE + record['data_offset'] if count else 0)
            self.vm.mem_write(self.BUFFER + 0x80, bytes(view))
            wrapper = {1: 0x60E250, 2: 0x60EFE0, 3: 0x2115690}[codec['version']]
            self.execute(wrapper, dict(RCX=self.SOURCE + codec['payload_offset'], RDX=self.BUFFER,
                R8=self.BUFFER + 0x80, R9=self.OUTPUT))
        return np.frombuffer(self.vm.mem_read(self.OUTPUT, self.output_size), dtype='<f4').copy().reshape(-1, 8)


def track_record(track, data):
    row = {k: v for k, v in track.items() if k not in ('words', 'times', 'tangents', 'range', 'offset')}
    row['sample_words_shape'] = list(track['words'].shape)
    offset = track['word_offset']; size = track['words'].size * 2
    row['sample_words_sha256'] = frozen.sha(data[offset:offset + size])
    row['signed_words_minmax'] = [int(track['words'].min()), int(track['words'].max())]
    for key in ('range', 'offset', 'times', 'tangents'):
        if key in track: row[key] = np.asarray(track[key]).tolist()
    if track['kind'] == 'curve':
        row['time_raw_hex'] = data[track['time_offset']:track['time_offset'] + track['times'].size].hex()
        row['tangent_raw_hex'] = data[track['tangent_offset']:track['tangent_offset'] + track['tangents'].size].hex()
    return row


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    p.add_argument('--hash', action='append', dest='tags')
    p.add_argument('--native-all-frames', action='store_true', help='Compare every integer frame in selected real files')
    args = p.parse_args(); out = args.out.resolve(); target = out / 'current_codec_followup'
    target.mkdir(exist_ok=True); asm_dir = target / 'asm'; asm_dir.mkdir(exist_ok=True)
    dependencies = {name: frozen.sha((Path(__file__).parent / name).read_bytes()) for name in INPUT_TOOLS}
    if dependencies != INPUT_TOOLS: raise ValueError('Frozen current primitive dependency changed')
    lock = frozen.read(out / 'source_lock_extended.json')
    prior = frozen.read(out / 'current_clip_codec_probe.json')
    if lock['exe_sha256'] != frozen.EXE_SHA or prior['analysis_tool_sha256'] != INPUT_TOOLS['probe_current_clip_codec.py']:
        raise ValueError('Current source/primitive report association changed')
    native = frozen.CurrentNativeIndex(frozen.IMAGE)
    if prior['current_image']['sha256'] != native.sha256: raise ValueError('Current image differs from prior probe')
    schemas = frozen.CurrentSchemaIndex(native); declarations = {}
    for tag in ('80808B40', '80808B41', '80808B42', '80808B43', '80808B44', '80808B45'):
        row = schemas.schema(tag); row['declared_properties'] = frozen.declared_fields(schemas, row); declarations[tag] = row
    expected_fields = {'80808B44': {24: '80809F07', 40: '80808C54', 56: '80809F05'},
        '80808B43': {16: '80809AE8', 32: '80809AE8', 48: '80809F1F', 64: '80809F1F', 80: '80809F07', 96: '80809F07', 112: '80809FB6'}}
    for tag, fields in expected_fields.items():
        actual = {r['byte_offset']: r['type_handle'] for r in declarations[tag]['declared_properties']['fields']}
        if actual != fields: raise ValueError(f'Current {tag} source fields differ')
    function_records, asm_artifacts = [], []
    for function in FUNCTIONS:
        parts, lines = [], []
        for a, b, unwind in parts_for(native, function):
            parts.append(dict(start_rva=f'{a:08X}', end_rva=f'{b:08X}', unwind_rva=f'{unwind:08X}' if unwind is not None else None, sha256=frozen.sha(native.image[a:b])))
            lines.extend(f'{i.address - BASE:08X}: {i.bytes.hex():24} {i.mnemonic} {i.op_str}' for i in native.md.disasm(native.image[a:b], BASE + a))
        path = asm_dir / f'{function:08X}.asm'; path.write_text('\n'.join(lines) + '\n', encoding='utf-8')
        asm_artifacts.append(dict(path=str(path.relative_to(out)), sha256=frozen.sha(path.read_bytes())))
        function_records.append(dict(rva=f'{function:08X}', parts=parts))
    assertions = {}
    for rva, expected in {0x60E152: 'movsx ecx, word ptr [r10 + rax*2]', 0x60E464: 'movsx eax, word ptr [r9 + rdx*2 + 4]',
            0x60E213: 'call 0x14060f460', 0x60E58D: 'call 0x14060fb50',
            0x21155D4: 'movss xmm3, dword ptr [rcx + 0x14]', 0x21155D9: 'movss xmm4, dword ptr [rcx + 0x18]',
            0x60E097: 'mov rax, qword ptr [rip + 0x24297ca]', 0x60E0E1: 'movsx r9d, word ptr [rax]',
            0x60E2CB: 'call 0x1416c3510', 0x60E2FB: 'call 0x14060e330'}.items():
        ins = next(native.md.disasm(native.image[rva:rva + 15], BASE + rva))
        if (ins.mnemonic + ' ' + ins.op_str).strip() != expected: raise ValueError(f'Current original instruction differs {rva:X}')
        assertions[f'{rva:08X}'] = dict(raw_hex=ins.bytes.hex(), text=expected)
    vm = CurrentControlVM(native)
    db = sqlite3.connect((out / 'package_index.sqlite3').as_uri() + '?mode=ro', uri=True)
    baseline = CurrentControlVM(native, initialize_masks=False)
    baseline_rejections = []
    for tag in ('80A8A000', '80A8A001', '80A8A004'):
        data = (out / 'raw' / (tag + '.bin')).read_bytes(); clip = decoder.parse_clip(data)
        baseline.load_source(data, clip['channel_span'])
        actual = baseline.sample(clip, 0.); expected, _ = decoder.evaluate_clip(clip, 0.)
        difference = np.abs(actual - expected)
        baseline_rejections.append(dict(hash=tag, source_sha256=frozen.sha(data), time_in_frames=0.,
            current_wrapper_without_original_initializer_output_sha256=frozen.sha(actual.tobytes()),
            scale_mask_snapshot_hex=native.image[0x302F8B0:0x302F8C0].hex(), translation_mask_snapshot_hex=native.image[0x302F8F0:0x302F900].hex(),
            rotation_max_absolute_error=float(difference[:, :4].max()), translation_max_absolute_error=float(difference[:, 4:7].max()),
            scale_max_absolute_error=float(difference[:, 7].max()), rejected_as_current_initialized_codec_equivalence=bool(np.any(difference > 1e-5)),
            resolution='Execute only the two independently verified original current constant-copy leaves; never fill masks manually.'))
    source_rows = db.execute('SELECT hash,size,package FROM entries WHERE class=? AND package LIKE ? ORDER BY hash', (0x80808BE0, '%sandbox%')).fetchall()
    source_index, source_rejections, source_missing, payload_counts = [], [], [], Counter()
    for h, size, package in source_rows:
        tag = f'{h:08X}'; path = out / 'raw' / (tag + '.bin')
        if not path.exists(): source_missing.append(tag); continue
        data = path.read_bytes()
        try:
            if len(data) != size: raise ValueError('Current package source size differs')
            clip = decoder.parse_clip(data)
            codecs = []
            for c in clip['codecs']:
                payload_counts[f"pointer{c['pointer_offset']}_type{c['version']}_{c['codec_class']}"] += 1
                codecs.append(dict(pointer_offset=c['pointer_offset'], payload_offset=c['payload_offset'], codec_class=c['codec_class'],
                    version=c['version'], counts=c['counts'], track_count=len(c['tracks']), declared_array_count=len(c['array_records'])))
            source_index.append(dict(hash=tag, source_sha256=frozen.sha(data), source_bytes=len(data), package=package,
                frames=clip['frames'], channel_span=clip['channel_span'], model_nodes=clip['model_nodes'], mode_raw=clip['mode_raw'], codecs=codecs,
                serialized_structure_parsed=True, numerical_output_for_this_file_verified=False, rig_binding_verified=False, skill_binding_verified=False))
        except (ValueError, IndexError, struct.error) as error:
            source_rejections.append(dict(hash=tag, source_sha256=frozen.sha(data), source_bytes=len(data), package=package, reason=type(error).__name__ + ': ' + str(error)))
    index_path = target / 'serialized_source_index.json'
    index_path.write_text(json.dumps(dict(analysis_tool_sha256=frozen.sha(Path(__file__).read_bytes()),
        decoder_tool_sha256=frozen.sha(Path(decoder.__file__).read_bytes()), source_lock_sha256=frozen.sha((out / 'source_lock_extended.json').read_bytes()),
        requested=len(source_rows), parsed=len(source_index), rejected=source_rejections, missing=source_missing,
        payload_counts=dict(payload_counts), entries=source_index, complete_current_game_decoder_equivalence_verified=False,
        bone_pose_solver_verified=False, skill_binding_verified=False), indent=2) + '\n', encoding='utf-8')
    files, rejected, summaries = [], [], Counter()
    errors = {'rotation': 0., 'translation': 0., 'scale': 0.}; compared_values = 0
    for tag in args.tags or DEFAULT_TAGS:
        record = dict(hash=tag, status='rejected_before_evaluation')
        try:
            data = (out / 'raw' / (tag + '.bin')).read_bytes()
            package = db.execute('SELECT class,size,package,entry_index,package_id,patch FROM entries WHERE hash=?', (int(tag, 16),)).fetchall()
            if len(package) != 1 or package[0][0] != 0x80808BE0 or package[0][1] != len(data): raise ValueError('Current package class/size differs')
            clip = decoder.parse_clip(data); span, frames = clip['channel_span'], clip['frames']
            vm.load_source(data, span)
            times = sorted(set([0., .5, float(frames - 1), (frames - 1)/2. + .25] + ([float(i) for i in range(frames)] if args.native_all_frames else [])))
            comparisons = []
            for time in times:
                expected, masks = decoder.evaluate_clip(clip, time); actual = vm.sample(clip, time)
                row_errors = {'rotation': float(np.max(np.abs(actual[:, :4] - expected[:, :4]))),
                    'translation': float(np.max(np.abs(actual[:, 4:7] - expected[:, 4:7]))), 'scale': float(np.max(np.abs(actual[:, 7] - expected[:, 7])))}
                # Tolerance scales only with float32 magnitude; record absolute error separately.
                tolerance = np.maximum(np.float32(1e-5), np.abs(actual) * np.float32(1e-6))
                if not np.isfinite(actual).all() or np.any(np.abs(actual - expected) > tolerance):
                    at = np.unravel_index(np.argmax(np.abs(actual - expected) / tolerance), actual.shape)
                    raise ValueError(f'Current wrapper/reference parity differs time={time} channel/lane={at} actual={actual[at]} reference={expected[at]} error={row_errors}')
                for key, value in row_errors.items(): errors[key] = max(errors[key], value)
                compared_values += actual.size
                comparisons.append(dict(time_in_frames=time, max_absolute_error=row_errors, current_byte_output_sha256=frozen.sha(actual.tobytes()),
                    current_math_output_sha256=frozen.sha(expected.tobytes()), compared_float_count=actual.size,
                    native_output_xyzw_translation_scale=actual.tolist(), conditional_type1_snapshot_dispatch=any(c['version'] == 1 for c in clip['codecs'])))
            outputs = np.stack([decoder.evaluate_clip(clip, float(i))[0] for i in range(frames)])
            _, masks = decoder.evaluate_clip(clip, 0.)
            npz = target / (tag + '.npz')
            save_or_verify(npz, rotation_xyzw=outputs[:, :, :4], translation=outputs[:, :, 4:7], scale=outputs[:, :, 7:8],
                scale_present=masks[0], rotation_present=masks[1], translation_present=masks[2], time_in_frames=np.arange(frames, dtype=np.float32))
            old_path = out / 'decoded_controls' / (tag + '.npz'); prior_comparison = None
            if old_path.exists():
                prior_npz = np.load(old_path, allow_pickle=False)
                prior_comparison = dict(path=str(old_path.relative_to(out)), sha256=frozen.sha(old_path.read_bytes()),
                    old_decoder_executed=False, old_file_modified=False, components={})
                for key, current_values in (('rotation_xyzw', outputs[:, :, :4]), ('translation', outputs[:, :, 4:7]), ('scale', outputs[:, :, 7:8])):
                    old_values = prior_npz[key]
                    if old_values.shape != current_values.shape: raise ValueError('Prior inferred NPZ shape differs')
                    difference = np.abs(old_values - current_values)
                    location = np.unravel_index(int(np.argmax(difference)), difference.shape)
                    prior_comparison['components'][key] = dict(max_absolute_difference=float(difference.max()),
                        values_differing_above_1e_minus_5=int(np.sum(difference > 1e-5)), max_location_frame_channel_lane=list(map(int, location)),
                        old_inferred_value=float(old_values[location]), independent_current_math_value=float(current_values[location]))
                prior_npz.close()
            codec_records = []
            for c in clip['codecs']:
                for track in c['tracks']: summaries[f"type{c['version']}_{track['component']}_{track['kind']}"] += 1
                codec_records.append({**{k: v for k, v in c.items() if k not in ('tracks', 'maps')},
                    'maps': [m.tolist() for m in c['maps']], 'tracks': [track_record(t, data) for t in c['tracks']]})
            record.update(status='independent_current_control_arrays_exported', source_sha256=frozen.sha(data), source_bytes=len(data),
                package=package[0][2], entry_index=package[0][3], package_id=package[0][4], patch=package[0][5],
                source_class='80808BE0', frames=frames, channel_span=span, model_nodes=clip['model_nodes'], mode_raw=clip['mode_raw'],
                codecs=codec_records, comparisons=comparisons, exported_path=str(npz.relative_to(out)), exported_sha256=frozen.sha(npz.read_bytes()),
                prior_inferred_npz_comparison=prior_comparison,
                exported_integer_frame_count=frames, exported_float_count=int(outputs.size),
                complete_serialized_source_components_evaluated=True, sampled_wrapper_numerical_parity=True,
                type1_wrapper_parity_conditional_on_partial_snapshot=any(c['version'] == 1 for c in clip['codecs']),
                complete_current_game_decoder_equivalence_verified=False, bone_pose_solver_verified=False, skill_binding_verified=False,
                fps=None, duration_seconds=None, view=None, phase=None, variant=None, event_times=None)
        except (ValueError, IndexError, struct.error, RuntimeError, frozen.unicorn.UcError) as error:
            record['rejection'] = type(error).__name__ + ': ' + str(error)
            rejected.append(dict(hash=tag, reason=record['rejection']))
        files.append(record)
        print(tag, record['status'], record.get('rejection', ''), flush=True)
    report = dict(analysis_tool_sha256=frozen.sha(Path(__file__).read_bytes()), decoder_tool_sha256=frozen.sha(Path(decoder.__file__).read_bytes()),
        current_image=dict(path=str(frozen.IMAGE.relative_to(PROJECT)), sha256=native.sha256, bytes=len(native.image), base=f'{BASE:X}', partial_bootstrap_snapshot=True),
        current_executable_sha256=lock['exe_sha256'], evidence_inputs={str(path.relative_to(PROJECT)): frozen.sha(path.read_bytes()) for path in
            (out / 'source_lock_extended.json', out / 'current_clip_codec_probe.json', Path(frozen.__file__), Path(decoder.rotation.__file__),
             PROJECT / 'tools/weapon_pipeline/divinity_current_native_index.py', PROJECT / 'tools/weapon_pipeline/current_native_schema_index.py',
             PROJECT / 'tools/destiny_skill_assets/latest/trace_action_graph.py', PROJECT / 'tools/destiny_skill_assets/latest/trace_player.py',
             Path(__file__).with_name('preserve_npz.py'))},
        functions=function_records, asserted_instructions=assertions, asm_artifacts=asm_artifacts, current_source_declarations=declarations,
        emulation=dict(unicorn_version=frozen.unicorn.__version__, capstone_version=frozen.capstone.__version__, instruction_count=vm.instruction_count,
            memory_reads=vm.reads, memory_writes=vm.writes, original_calls=dict(vm.calls), executed_instruction_counts=dict(vm.executed),
            host_dll_executed=False, game_started=False, old_backend_executed=False, fabricated_runtime_cache=False,
            original_current_mask_initializer_execution=vm.initializer_records,
            descriptor_snapshot_read=dict(pointer_rva=f'{DESCRIPTOR_POINTER_RVA:08X}', pointer_raw_hex=native.image[DESCRIPTOR_POINTER_RVA:DESCRIPTOR_POINTER_RVA + 8].hex(),
                target_rva=f'{DESCRIPTOR_RVA:08X}', original_target_raw_hex=native.image[DESCRIPTOR_RVA:DESCRIPTOR_RVA + 4].hex(),
                reads=dict(vm.snapshot_reads), initialized_in_game_type_identity_verified=False, modified_or_fabricated=False),
            harness_abi='original wrappers: RCX actual codec, RDX original frame context, R8 explicit finite selection map view, R9 initialized span*32 output'),
        summary=dict(requested_files=len(files), exported_files=sum('exported_path' in r for r in files), rejected_files=len(rejected),
            native_sample_count=sum(len(r.get('comparisons', [])) for r in files), native_compared_float_count=compared_values,
            exported_integer_frames=sum(r.get('exported_integer_frame_count', 0) for r in files), track_counts=dict(summaries), max_absolute_error=errors,
            source_structure_requested=len(source_rows), source_structure_parsed=len(source_index), source_structure_rejected=len(source_rejections), source_missing=len(source_missing)),
        source_structure_index=dict(path=str(index_path.relative_to(out)), sha256=frozen.sha(index_path.read_bytes()), payload_counts=dict(payload_counts)),
        original_zero_mask_rejected_baselines=baseline_rejections,
        tolerance=dict(absolute=1e-5, relative_to_current_byte_magnitude=1e-6), files=files, rejected=rejected,
        confirmed=dict(current_type0_declaration_and_instruction_layout_traced=True, current_type0_real_source_sample_verified=False,
            current_type1_signed_linear_quantization_instruction_verified=True, current_type1_linear_tangents_after_range_transform_instruction_verified=True,
            current_type3_scale_range_offset_instruction_order_verified=True, finite_current_wrapper_sample_parity_verified=not rejected,
            current_mask_initializer_bytes_and_exact_execution_verified=True,
            type1_starts_runtime_type_identity_verified=False, complete_current_game_decoder_equivalence_verified=False,
            current_control_to_rig_bridge_verified=False, bone_pose_solver_verified=False, skill_binding_verified=False,
            first_person_verified=False, third_person_verified=False, multiplayer_verified=False, ready_to_port=False),
        limitations=['Type0 is traced to declaration 80808B44 but no real extracted corpus sample is admitted.',
            'Type1 complete wrappers are conditional checks using the exact read-only zero descriptor in this partial snapshot; game runtime array-type initialization remains unverified.',
            'The enclosing 51AD70 dispatcher/cache, timing in seconds, control-rig semantics, bones, skill provenance, FP/TP and multiplayer are not established.',
            'These new arrays preserve current serialized control channels. They are not Blockbench animations and do not replace old decoded_controls or relax its assertions.'])
    destination = target / 'current_control_codec_probe.json'
    destination.write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(report['summary'], indent=2)); print('report_sha256', frozen.sha(destination.read_bytes()), flush=True)
    if rejected: raise SystemExit(1)


if __name__ == '__main__': main()
