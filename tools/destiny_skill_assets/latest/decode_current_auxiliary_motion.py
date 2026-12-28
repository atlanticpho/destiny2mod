"""Decode the twelve bound-source raw+60 type2 streams, without bone mapping.

The output keeps original source-frame coordinates and independent component
ordinals. One actual source is compared with the complete current D799B0
non-looping wrapper and D7A310 mode1 consumer. Original constant-copy functions
initialize masks; resource caches, TLS, runtime identities and starts are not
fabricated. This is neither a complete live clip nor a world-displacement claim.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in (
    'build/weapon-tools/python', 'tools/weapon_pipeline',
    'tools/destiny_skill_assets/latest')]

import numpy as np
import current_control_codec as decoder
import probe_current_control_codec as backend
from preserve_npz import save_or_verify
from trace_player import resource

BASE, frozen = backend.BASE, backend.frozen
IMAGE = 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
MODE_REPORT = 'build/current-marksman-control-mode-20261011/marksman_control_mode_probe.json'
INPUTS = {
    MODE_REPORT: 'e71cecd77ef25f5e3438239c0f7ed4baac81ac69ff93755531854979bf85a7dc',
    'build/current-hunter-dodge-source-20261011/marksman_source_binding_contract.json': 'fcde7617447bfaa0d5bde28c0983242376749a87e934ee31e47a352475f518d9',
    'art/abilities/d2_skills_245048_20261010/source_lock_extended.json': 'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
    'tools/destiny_skill_assets/latest/current_control_codec.py': 'e919b5808a7b6e2f083e082e27160004bf658c2bb677eab3de2fe914991ddd43',
    'tools/destiny_skill_assets/latest/current_codec_primitives.py': '31a5185f8f79c715afee112b21318bec0edabbef1b60d3f62412f9f733966c96',
    'tools/destiny_skill_assets/latest/probe_current_clip_codec.py': '5def39fce96477cfbc0db0b60e5b7b2bd383977dd733aa986c58bf79d7502b8b',
    'tools/destiny_skill_assets/latest/probe_current_control_codec.py': 'c86d13b2937d9c583930eabab0ed1dfde02c3e847c584d358f394de91ebf46f1',
    'tools/destiny_skill_assets/latest/trace_player.py': '3da2a6b8dc52f301f50feddc052fd945e52c8a92eeb1c25cd7e673e513455e96',
    'tools/destiny_skill_assets/latest/trace_action_graph.py': 'a33cbc1b33aa2c4bd1edf493e71398630b20b3c38c8629e22c056b0c04e34974',
    'tools/destiny_skill_assets/latest/preserve_npz.py': '4118f17222145e695b652cd204f03194d17a051242bb0a31b5cfbce9645e7a5d',
    'tools/weapon_pipeline/divinity_current_native_index.py': '5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87',
}
EXTRA_FUNCTIONS = (0xD799B0, 0xD79110, 0xD7A310)
HALF_INITIALIZER = (0x39820, 0x3982F, 0x21D61F0, 0x302F9C0,
                    '0f2805c9c919020f29059261ff02c3')


def need(value, reason):
    if not value:
        raise ValueError(reason)


def sha(value):
    return hashlib.sha256(value).hexdigest()


def digest(path):
    h = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as f:
        for block in iter(lambda: f.read(1024 * 1024), b''):
            h.update(block)
    return h.hexdigest()


def file_record(path):
    p = _project_path(Path(path)).resolve()
    return dict(path=str(p.relative_to(PROJECT)), sha256=digest(p), bytes=p.stat().st_size)


def array_record(value):
    a = np.ascontiguousarray(value)
    return dict(shape=list(a.shape), dtype=a.dtype.str, sha256=sha(a.tobytes()), bytes=a.nbytes)


def parse_independent_type2(data, payload_expected, frames):
    """Use actual raw+60 and exact array ownership, with no channel-map reads."""
    target = resource(data, 0x60)
    need(target == (0x80808B42, payload_expected), 'Actual independent resource target changed')
    payload = target[1]
    need(struct.unpack_from('<4H', data, payload) == (2, 0, 1, 1), 'Independent type2 counts differ')
    need(struct.unpack_from('<I', data, payload + 16)[0] == frames, 'Independent frame count differs')
    arrays, records = {}, []
    for relative, stride, cls, fmt, dtype, label, count in (
        (24, 2, 0x8080000A, 'H', '<u2', 'samples_u16', frames * 7),
        (40, 4, 0x8080000F, 'f', '<f4', 'ranges_f32', 7),
        (56, 4, 0x8080000F, 'f', '<f4', 'offsets_f32', 7),
    ):
        a, r = decoder.array(data, payload + relative, stride, cls, fmt)
        a = a.astype(dtype)
        start = r['data_offset']
        need(len(a) == count and start is not None and start + a.nbytes <= len(data),
             'Independent array count/extent differs')
        need(data[start:start + a.nbytes] == a.tobytes(), 'Independent array bytes differ')
        arrays[label] = a
        records.append(dict(relative_offset=relative, label=label, **r, **array_record(a)))
    tracks = []
    for component, parameter, width in (('rotation', 0, 4), ('translation', 4, 3)):
        start = parameter * frames
        words = arrays['samples_u16'][start:start + frames * width].reshape(frames, width)
        t = dict(version=2, component=component, kind='uniform', track=0,
                 source_track_ordinal=0, words=words,
                 range=arrays['ranges_f32'][parameter:parameter + width],
                 offset=arrays['offsets_f32'][parameter:parameter + width],
                 word_offset=records[0]['data_offset'] + start * 2,
                 parameter_first_ordinal=parameter)
        need('channel' not in t and data[t['word_offset']:t['word_offset'] + words.nbytes] == words.tobytes(),
             'Independent track bytes changed or channel assigned')
        tracks.append(t)
    return dict(pointer_offset=0x60, payload_offset=payload, frames=frames,
                counts=[0, 1, 1], codec_class='80808B42', tracks=tracks,
                arrays=arrays, array_records=records, channel_maps_read=False,
                exact_unique_sample_ownership=True)


class IndependentMotionVM(backend.CurrentControlVM):
    """Add only owned current independent wrappers to the frozen bounded VM."""
    def __init__(self, native):
        super().__init__(native)
        self.extra_parts = []
        mapped = {p for a, b, _ in self.vm.mem_regions() for p in range(a, b + 1, 4096)}
        pages, executable_pages = set(), set()
        for function in (*EXTRA_FUNCTIONS, HALF_INITIALIZER[0]):
            if function == HALF_INITIALIZER[0]:
                need(native.image[function:HALF_INITIALIZER[1]].hex() == HALF_INITIALIZER[4], 'Original half initializer bytes differ')
                parts = [(function, HALF_INITIALIZER[1], None)]
            else:
                entry = native.entry(function)
                need(entry is not None and native.owners[entry[0]] == function, 'Independent wrapper unwind owner changed')
                parts = native.groups[function]
            for a, b, unwind in parts:
                self.extra_parts.append(dict(function_rva=f'{function:08X}', start_rva=f'{a:08X}',
                    end_rva=f'{b:08X}', unwind_rva=f'{unwind:08X}' if unwind else None, sha256=sha(native.image[a:b])))
                code = list(native.md.disasm(native.image[a:b], BASE + a))
                need(code and code[-1].address + code[-1].size == BASE + b,
                     'Independent wrapper part is not exactly decoded')
                self.code_ranges.append((BASE + a, BASE + b))
                executable_pages.update(range((BASE + a) & ~4095, (BASE + b + 4095) & ~4095, 4096))
                for i in code:
                    self.instructions[i.address] = i
                    for o in i.operands:
                        if o.type == frozen.cx.X86_OP_MEM and o.mem.base == frozen.cx.X86_REG_RIP:
                            target = i.address + i.size + o.mem.disp
                            need(BASE <= target < target + o.size <= BASE + len(native.image),
                                 'Independent RIP target outside current image')
                            self.constants.append((target, target + o.size))
                            pages.update(range(target & ~4095, (target + o.size + 4095) & ~4095, 4096))
        pages.update(executable_pages)
        for page in sorted(pages - mapped):
            self.vm.mem_map(page, 4096)
            self.vm.mem_write(page, native.image[page - BASE:page - BASE + 4096])
            self.vm.mem_protect(page, 4096, frozen.unicorn.UC_PROT_READ)
        for page in sorted(executable_pages):
            self.vm.mem_protect(page, 4096, frozen.unicorn.UC_PROT_READ | frozen.unicorn.UC_PROT_EXEC)

    def on_memory(self, vm, access, address, size, value, _):
        if getattr(self, 'half_initializer_active', False) and access == frozen.unicorn.UC_MEM_WRITE:
            need(vm.reg_read(frozen.ux.UC_X86_REG_RIP) == BASE + 0x39827 and
                 BASE + HALF_INITIALIZER[3] <= address < address + size <= BASE + HALF_INITIALIZER[3] + 16,
                 'Rejected non-original half initializer write')
            self.writes += 1
            return
        super().on_memory(vm, access, address, size, value, _)

    def initialize_half(self):
        function, end, source, destination, raw_hex = HALF_INITIALIZER
        code = [self.instructions[BASE + function], self.instructions[BASE + function + 7]]
        for i, index, expected in ((code[0], 1, source), (code[1], 0, destination)):
            o = i.operands[index]
            need(i.mnemonic == 'movaps' and o.type == frozen.cx.X86_OP_MEM and o.mem.base == frozen.cx.X86_REG_RIP and
                 i.address + i.size + o.mem.disp == BASE + expected, 'Original half initializer does not copy declared bytes')
        before = bytes(self.vm.mem_read(BASE + destination, 16))
        self.vm.mem_protect((BASE + destination) & ~4095, 4096, frozen.unicorn.UC_PROT_READ | frozen.unicorn.UC_PROT_WRITE)
        self.half_initializer_active = True
        try:
            run = self.invoke(function, {})
        finally:
            self.half_initializer_active = False
            self.vm.mem_protect((BASE + destination) & ~4095, 4096, frozen.unicorn.UC_PROT_READ)
        after = bytes(self.vm.mem_read(BASE + destination, 16))
        need(after == self.native.image[source:source + 16] == struct.pack('<4f', .5, .5, .5, .5),
             'Original half initializer output differs from actual immutable half constant')
        return dict(**run, function_sha256=sha(self.native.image[function:end]), function_raw_hex=raw_hex,
                    source_rva=f'{source:08X}', destination_rva=f'{destination:08X}',
                    source_raw_hex=self.native.image[source:source + 16].hex(), destination_before_hex=before.hex(),
                    destination_after_original_function_hex=after.hex(), exact_copy_verified=True, manually_filled=False)

    def invoke(self, function, registers, xmm=None, stack_qwords=()):
        # Only the declared ABI inputs are supplied. Unknown code/reads still
        # reject through the frozen VM's logical hooks; no call is intercepted.
        for name in ('RAX', 'RBX', 'RCX', 'RDX', 'RSI', 'RDI', 'RBP', *('R' + str(n) for n in range(8, 16))):
            self.vm.reg_write(getattr(frozen.ux, 'UC_X86_REG_' + name), 0)
        for n in range(16):
            self.vm.reg_write(getattr(frozen.ux, 'UC_X86_REG_XMM' + str(n)), 0)
        rsp = self.STACK + 0x10008
        self.vm.reg_write(frozen.ux.UC_X86_REG_RSP, rsp)
        self.vm.mem_write(rsp - 0x2000, bytes(0x2200))
        self.vm.mem_write(rsp, struct.pack('<Q', self.STOP))
        for index, value in enumerate(stack_qwords):
            self.vm.mem_write(rsp + 0x28 + index * 8, struct.pack('<Q', value))
        for name, value in registers.items():
            self.vm.reg_write(getattr(frozen.ux, 'UC_X86_REG_' + name), value)
        for name, value in (xmm or {}).items():
            self.vm.reg_write(getattr(frozen.ux, 'UC_X86_REG_' + name), int.from_bytes(struct.pack('<4f', *value), 'little'))
        before = self.instruction_count
        calls_before, executed_before = self.calls.copy(), self.executed.copy()
        self.vm.emu_start(BASE + function, self.STOP, count=20000)
        need(self.vm.reg_read(frozen.ux.UC_X86_REG_RIP) == self.STOP, 'Independent wrapper did not return')
        return dict(entry_rva=f'{function:08X}', original_instructions_executed=self.instruction_count - before,
                    calls=dict(self.calls - calls_before), executed_rvas=dict(self.executed - executed_before),
                    all_calls_original=True, unknown_calls_stubbed=False)


def native_comparison(native, source, clip):
    vm = IndependentMotionVM(native)
    vm.load_source(source, 1)
    codec_boundaries = []
    def observe_codec_boundary(uc, address, size, _):
        if address == BASE + 0xD79F86:
            rsp = uc.reg_read(frozen.ux.UC_X86_REG_RSP)
            value = bytes(uc.mem_read(rsp + 0x70, 32))
            context = bytes(uc.mem_read(rsp + 0x90, 48))
            codec_boundaries.append(dict(original_boundary_rva='00D79F86', output_raw_hex=value.hex(),
                output_xyzw_xyzs=list(struct.unpack('<8f', value)), output_sha256=sha(value),
                frame_context_raw_hex=context.hex(), observed_only_no_interception=True))
    vm.vm.hook_add(frozen.unicorn.UC_HOOK_CODE, observe_codec_boundary)
    time = 0.5
    expected = np.r_[decoder.evaluate(clip['tracks'][0], time, clip['frames']),
                      decoder.evaluate(clip['tracks'][1], time, clip['frames']), np.float32(1.)].astype(np.float32)
    vm.vm.mem_write(vm.OUTPUT, bytes.fromhex('a5a5c07f') * 8)
    run = vm.invoke(0xD799B0, dict(RCX=vm.SOURCE + 0x10, RDX=vm.OUTPUT, R9=0),
                    {'XMM2': [time, 0., 0., 0.]}, (0x3F800000,))
    actual = np.frombuffer(vm.vm.mem_read(vm.OUTPUT, 32), dtype='<f4').copy()
    need(np.isfinite(actual).all(), 'Original independent wrapper produced nonfinite output')
    baseline_error = float(np.abs(actual - expected).max())
    need(baseline_error > 1e-5, 'Expected frozen cold half-constant baseline no longer differs')
    baseline = dict(**run, time_source_frames=time, scalar=1., loop=False,
                    output_xyzw_xyzs=actual.tolist(), reference_xyzw_xyzs=expected.tolist(),
                    output_sha256=sha(actual.tobytes()), max_absolute_error=baseline_error,
                    half_destination_snapshot_hex=native.image[0x302F9C0:0x302F9D0].hex(),
                    rejected_as_initialized_wrapper_equivalence=True,
                    actual_codec_output_before_wrapper_composition=codec_boundaries[-1],
                    cause='D7A189 subtracts the actual cold302F9C0 zero rather than original initialized half; original codec translation itself is unchanged.')
    half = vm.initialize_half()
    vm.vm.mem_write(vm.OUTPUT, bytes.fromhex('a5a5c07f') * 8)
    run = vm.invoke(0xD799B0, dict(RCX=vm.SOURCE + 0x10, RDX=vm.OUTPUT, R9=0),
                    {'XMM2': [time, 0., 0., 0.]}, (0x3F800000,))
    actual = np.frombuffer(vm.vm.mem_read(vm.OUTPUT, 32), dtype='<f4').copy()
    error = float(np.abs(actual - expected).max())
    need(np.isfinite(actual).all() and error <= 1e-5, 'Original initialized independent wrapper/math discrepancy')
    need(np.array_equal(np.asarray(codec_boundaries[-1]['output_xyzw_xyzs'], dtype=np.float32), expected),
         'Original independent codec boundary/reference differs')
    direct = dict(**run, time_source_frames=time, non_looping=True, scalar=1.,
                  abi=dict(RCX='actual source raw+0x10', RDX='independent 32B destination',
                           XMM2='source-frame time 0.5', R9B=0, entry_stack_28_float32=1.),
                  output_xyzw_xyzs=actual.tolist(), reference_xyzw_xyzs=expected.tolist(),
                  actual_codec_output_before_wrapper_composition=codec_boundaries[-1],
                  output_sha256=sha(actual.tobytes()), max_absolute_error=error, tolerance=1e-5)
    # D7A310 itself supplies original scalar=delta=1 and loop=0. This checks
    # the actual mode1 final masks, rather than assuming the raw XYZ difference
    # survives to the separately supplied outputA.
    vm.vm.mem_write(vm.OUTPUT, bytes.fromhex('a5a5c07f') * 8)
    run = vm.invoke(0xD7A310, dict(RCX=vm.SOURCE + 0x10, RDX=0, R8=vm.OUTPUT, R9=vm.OUTPUT + 16))
    actual = np.frombuffer(vm.vm.mem_read(vm.OUTPUT, 32), dtype='<f4').copy()
    t = clip['tracks'][1]
    difference = np.asarray(decoder.evaluate(t, 1., clip['frames']) - decoder.evaluate(t, 0., clip['frames']), dtype=np.float32)
    expected = np.zeros(8, dtype=np.float32)
    expected[:2] = difference[:2]
    error = float(np.abs(actual - expected).max())
    need(np.isfinite(actual).all() and error <= 1e-5, 'Original mode1 consumer/reference discrepancy')
    consumer = dict(**run, integer_time_source_frames=0, delta_source_frames=1., scalar=1., loop=False,
                    outputA16=actual[:4].tolist(), outputB16=actual[4:].tolist(),
                    source_translation_difference_xyz=difference.tolist(),
                    reference_outputA16=expected[:4].tolist(), reference_outputB16=expected[4:].tolist(),
                    actual_original_codec_sample_boundaries=codec_boundaries[-2:],
                    output_sha256=sha(actual.tobytes()), max_absolute_error=error, tolerance=1e-5)
    return dict(source_hash='80A8AAE0', full_current_D799B0=direct, full_current_D7A310_D79110=consumer,
                original_mask_initializers=vm.initializer_records,
                rejected_cold_half_constant_baseline=baseline, original_half_initializer=half,
                snapshot_reads=dict(vm.snapshot_reads), extra_function_parts=vm.extra_parts,
                native_all_twelve_all_frames_parity=False, complete_live_clip_equivalence=False)


def native_evidence(native, out):
    functions = sorted(set((*EXTRA_FUNCTIONS, HALF_INITIALIZER[0], 0x51A560, 0x16C36E0, 0x60F0C0, 0x1AAE150, *backend.INITIALIZERS)))
    records, artifacts, instruction_index = [], [], {}
    asm = out / 'asm'
    asm.mkdir(exist_ok=True)
    for function in functions:
        parts, lines = [], []
        parts_source = [(function, HALF_INITIALIZER[1], None)] if function == HALF_INITIALIZER[0] else backend.parts_for(native, function)
        for a, b, unwind in parts_source:
            parts.append(dict(start_rva=f'{a:08X}', end_rva=f'{b:08X}', unwind_rva=f'{unwind:08X}' if unwind else None,
                              sha256=sha(native.image[a:b])))
            code = list(native.md.disasm(native.image[a:b], BASE + a))
            need(code and code[-1].address + code[-1].size == BASE + b, 'Original evidence part boundary differs')
            for i in code:
                instruction_index[i.address - BASE] = i
                lines.append(f'{i.address - BASE:08X}: {i.bytes.hex():32} {i.mnemonic} {i.op_str}')
        p = asm / f'{function:08X}.asm'
        p.write_text('\n'.join(lines) + '\n', encoding='utf-8')
        artifacts.append(file_record(p))
        records.append(dict(rva=f'{function:08X}', parts=parts))
    assertions = {}
    for rva, text in {
        0xD79EFF: 'mov rax, qword ptr [rbx + 0x50]',
        0xD79F50: 'lea rcx, [rbx + 0x50]', 0xD79F5C: 'xor edx, edx',
        0xD79F69: 'call 0x1416c36e0', 0xD79F73: 'xor edx, edx',
        0xD79F81: 'call 0x14060f0c0',
        0xD7917A: 'movzx eax, byte ptr [rcx + 0x136]',
        0xD791E3: 'call 0x140d799b0', 0xD79203: 'call 0x140d799b0',
        0xD7923E: 'subps xmm1, xmm0',
        0xD79550: 'movups xmmword ptr [rbx], xmm6',
        0xD79559: 'movups xmmword ptr [rdi], xmm8',
        0xD7A336: 'call 0x140d79110',
    }.items():
        i = instruction_index[rva]
        need(i.mnemonic + ' ' + i.op_str == text, 'Original asserted instruction changed')
        assertions[f'{rva:08X}'] = dict(raw_hex=i.bytes.hex(), text=text)
    constants = []
    for rva in (0xD79540, 0xD79165, 0xD7A314, 0xD7A189):
        i = instruction_index[rva]
        o = next(o for o in i.operands if o.type == frozen.cx.X86_OP_MEM and o.mem.base == frozen.cx.X86_REG_RIP)
        target = i.address + i.size + o.mem.disp - BASE
        raw = native.image[target:target + o.size]
        constants.append(dict(instruction_rva=f'{rva:08X}', raw_hex=i.bytes.hex(), instruction=i.mnemonic + ' ' + i.op_str,
                              source_rva=f'{target:08X}', constant_raw_hex=raw.hex(), constant_sha256=sha(raw)))
    need(constants[0]['constant_raw_hex'] == 'ffffffffffffffff00000000ffffffff', 'Mode1 final component mask changed')
    need(constants[1]['constant_raw_hex'] == 'ffffffffffffffffffffffff00000000', 'Current XYZ mask changed')
    need(constants[2]['constant_raw_hex'] == '0000803f', 'Original D7A310 scalar/delta differs')
    return records, artifacts, assertions, constants


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, default=_project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010/current_auxiliary_motion_followup'))
    args = p.parse_args()
    out = args.out.resolve()
    out.mkdir(parents=True, exist_ok=True)
    report_path = out / 'current_auxiliary_motion_index.json'
    report = dict(schema_version=1, status='started', analysis_tool_sha256=digest(__file__),
                  evidence_inputs={}, rejected=[], old_backend_executed=False)
    try:
        for relative, expected in INPUTS.items():
            need(digest(_project_path(PROJECT / relative)) == expected, 'Frozen input changed: ' + relative)
        report['evidence_inputs'] = dict(INPUTS)
        mode = json.loads((_project_path(PROJECT / MODE_REPORT)).read_text('utf-8-sig'))
        lock = json.loads((_project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')).read_text('utf-8-sig'))
        need(lock['exe_sha256'] == frozen.EXE_SHA, 'Actual current EXE source differs')
        need((mode['independent_typed_field']['name_hash'], mode['independent_typed_field']['type_handle'],
              mode['independent_typed_field']['byte_offset']) == ('8ACE0AD2', '80808B26', 0x50), 'Independent current schema field differs')
        native = frozen.CurrentNativeIndex(_project_path(PROJECT / IMAGE), expected_sha=IMAGE_SHA)
        report['current_image'] = file_record(native.path)
        report['current_source_build'] = lock['exe_file_version'] if 'exe_file_version' in lock else '245048.26.10.05.2202.v500_live.main'
        report['current_exe_sha256'] = lock['exe_sha256']
        records, artifacts, assertions, constants = native_evidence(native, out)
        report.update(functions=records, asm_artifacts=artifacts, asserted_instructions=assertions,
                      original_consumer_constants=constants,
                      dependency_versions=dict(numpy=np.__version__, unicorn=frozen.unicorn.__version__, capstone=frozen.capstone.__version__))
        clips, parsed, total = [], {}, 0
        for entry in mode['clips']:
            tag = entry['hash']
            source = _project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010/raw' / (tag + '.bin'))
            need(digest(source) == entry['source']['sha256'], 'Actual clip source changed')
            data = source.read_bytes()
            frames = struct.unpack_from('<H', data, 0x140)[0]
            need(frames == entry['frames'] and struct.unpack_from('<H', data, 0x146)[0] == 1, 'Source dimensions/mode differ')
            clip = parse_independent_type2(data, entry['independent_payload'], frames)
            parsed[tag] = (data, clip)
            times = np.arange(2 * frames - 1, dtype=np.float32) * np.float32(0.5)
            rot = np.stack([decoder.evaluate(clip['tracks'][0], float(t), frames) for t in times]).astype('<f4')[:, None, :]
            trans = np.stack([decoder.evaluate(clip['tracks'][1], float(t), frames) for t in times]).astype('<f4')[:, None, :]
            need(np.isfinite(rot).all() and np.isfinite(trans).all(), 'Independent sample is nonfinite')
            difference = np.stack([decoder.evaluate(clip['tracks'][1], min(float(t) + 1., frames - 1), frames) -
                                   decoder.evaluate(clip['tracks'][1], float(t), frames) for t in times]).astype('<f4')
            consumerA = np.zeros((len(times), 4), dtype='<f4')
            consumerA[:, :2] = difference[:, :2]
            arrays = dict(source_frame_times=times, rotation_xyzw=rot, translation_xyz=trans,
                          rotation_source_track_ordinals=np.array([0], dtype='<u2'),
                          translation_source_track_ordinals=np.array([0], dtype='<u2'),
                          raw_samples_u16=clip['arrays']['samples_u16'], raw_ranges_f32=clip['arrays']['ranges_f32'],
                          raw_offsets_f32=clip['arrays']['offsets_f32'],
                          mode1_nonloop_delta1_translation_difference_xyz=difference,
                          mode1_nonloop_delta1_outputA16=consumerA,
                          mode1_nonloop_delta1_outputB16=np.zeros((len(times), 4), dtype='<f4'))
            path = out / (tag + '.independent_type2_tracks.npz')
            save_or_verify(path, **arrays)
            tracks = []
            for t in clip['tracks']:
                words = np.ascontiguousarray(t['words'])
                tracks.append(dict(component=t['component'], source_track_ordinal=0, kind='uniform',
                                   word_offset=t['word_offset'], words=array_record(words),
                                   quantization_parameter_first=t['parameter_first_ordinal'],
                                   range=t['range'].tolist(), offset=t['offset'].tolist(),
                                   primary_control_index=None, bone_index=None))
            sequence = np.concatenate((rot[:, 0, :], trans[:, 0, :]), axis=1)
            frame_hashes = [sha(a.tobytes()) for a in sequence]
            clips.append(dict(hash=tag, source=file_record(source), raw_pointer_offset=0x60,
                              raw_pointer_hex=data[0x60:0x68].hex(), codec_class='80808B42', version=2,
                              payload_offset=clip['payload_offset'], frames=frames, counts=[0, 1, 1],
                              arrays=clip['array_records'], tracks=tracks, samples=len(times), npz=file_record(path),
                              npz_arrays={k: array_record(v) for k, v in arrays.items()},
                              source_frame_sample_hashes=frame_hashes, unique_sample_hashes=len(set(frame_hashes)),
                              max_component_change_from_first=np.abs(sequence - sequence[0]).max(axis=0).tolist(),
                              original_frame_axis=True, fps=None, source_axis_conversion_applied=False,
                              channel_maps_read=False, exact_unique_sample_ownership=True,
                              numerical_current_wrapper_parity_for_this_clip=(tag == '80A8AAE0')))
            report['evidence_inputs'][str(source.relative_to(PROJECT))] = digest(source)
            total += len(times)
        report['native_comparison'] = native_comparison(native, *parsed['80A8AAE0'])
        report.update(status='twelve_independent_type2_streams_decoded_bounded_native_wrapper_passed',
                      clip_count=len(clips), source_frame_sample_count=total, clips=clips,
                      consumer_formula=dict(raw_mode=1, original_wrapper='00D7A310→00D79110→00D799B0',
                          conditions='Non-looping, source time in [0,frames-1], delta=1 source frame and scalar=1. D7A310 supplies these latter three values in current original instructions.',
                          stream_sample='D799B0 yields independent quaternion and translation with W=1; no scale track exists in these actual source payloads.',
                          nonloop_time='D799B0 clamps t to the finite source-frame extent on the admitted nonnegative non-looping path.',
                          intermediate='Difference = translation(clamp(t+1)) - translation(t), after complete current D799B0 sample.',
                          outputA16='[Difference[0], Difference[1], 0, 0]. D79540 clears component2 using immutable216DEA0 mask; the previous D79290 clears W.',
                          outputB16='[0,0,0,0] at D79559; these are separately supplied 16B destinations.',
                          raw_translation_values_are_not_consumer_output=True,
                          physical_component_axes_and_world_displacement_semantics_verified=False),
                      confirmed=dict(actual_raw60_type2_source_parsed=True, all_twelve_independent_streams_decoded=True,
                          bounded_current_full_wrapper_sample_parity=True, bounded_current_mode1_consumer_sample_parity=True,
                          all_twelve_all_frames_native_parity=False, actual_live_source_selected=False,
                          live_input_time_delta_scalar_verified=False, complete_clip_decoded=False,
                          independent_stream_rootmotion_semantics_verified=False, independent_stream_main_pose_composition_verified=False,
                          primary_control_mapping_verified=False, bone_mapping_verified=False,
                          runtime_rig_selected=False, original_game_executed=False, FP_verified=False, TP_verified=False,
                          skill_release_verified=False, ready_for_MOD=False),
                      boundaries=['Only raw+60 independent type2 payloads are included; primary72 and raw+48 auxiliary type1 streams remain separate.',
                          'Numerical native check uses one actual source at one D799B0 time and one original integer D7A310 request; it is not all-clip native parity.',
                          'Only three actual original constant-copy initializers396E0/39740/39820 execute; the cold half-constant wrapper discrepancy is preserved. Runtime cache and TLS/starts descriptors remain untouched.',
                          'No fabricated channel map, scale track, or runtime identity is supplied.',
                          'No FPS, target axes, units, direction, FP/TP, world displacement, release, Blockbench or MOD assignment is made.'])
        need(len(clips) == 12 and total == 726, 'Actual twelve-source sample extent differs')
    except Exception as exc:
        report['status'] = 'rejected'
        report['rejected'].append(dict(type=type(exc).__name__, reason=str(exc)))
        report_path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
        raise
    report_path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(index=file_record(report_path), clip_count=len(clips), samples=total,
                          tool_sha256=digest(__file__), status=report['status'])))


if __name__ == '__main__':
    main()
