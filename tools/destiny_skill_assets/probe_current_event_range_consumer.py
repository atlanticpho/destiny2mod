"""Current native frame-unit/range consumers under explicit source-byte ABI.

No initialized resource cache or event descriptor is supplied. The duration
leaf is executed on real source prefixes; marker ranges are conditional static
evaluations, never gameplay release events or skill bindings.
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
import struct
import sys

PROJECT = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline')]
import unicorn
from unicorn import x86_const as ux
from capstone import x86 as cx
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex


def sha(data):
    return hashlib.sha256(data).hexdigest()


def read(path):
    return json.loads(path.read_text('utf-8-sig'))


def f32(value):
    return struct.unpack('<f', struct.pack('<f', value))[0]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path, default=_project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010'))
    parser.add_argument('--events', type=Path, default=_project_path(PROJECT / 'build/current-clip-event-followup-20261010/current_clip_event_structure_probe.json'))
    parser.add_argument('--out', type=Path, default=_project_path(PROJECT / 'build/current-event-range-consumer-20261010'))
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    n = CurrentNativeIndex(_project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    s = CurrentSchemaIndex(n)
    b, assertions = n.image, []

    def instruction(at, expected):
        ins = next(n.md.disasm(b[at:at + 15], BASE + at))
        if ins.mnemonic + ' ' + ins.op_str != expected:
            raise ValueError('Current original instruction differs: ' + hex(at))
        assertions.append(dict(rva=hex(at), instruction=expected, raw_hex=bytes(ins.bytes).hex()))
        return ins

    for at, expected in (
        (0xA8210, 'call 0x1401cd5e0'), (0xA8215, 'xor r14d, r14d'), (0xA8218, 'mov rsi, rax'),
        (0xA821B, 'movsx r11d, word ptr [rax + 0x140]'), (0xA8223, 'mov edx, dword ptr [rax + 0x160]'),
        (0xA8229, 'dec r11d'), (0xA8234, 'mov rcx, qword ptr [rip + 0x27d256d]'),
        (0xA823B, 'lea r8d, [r14 + 0x10]'), (0xA823F, 'mov r9, qword ptr [rax + 0x168]'),
        (0xA8251, 'mov r15d, dword ptr [rcx]'), (0xA8259, 'lea rax, [r8 + r9]'),
        (0xA825D, 'lea rcx, [rsi + 0x168]'), (0xA8264, 'add rcx, rax'),
        (0xA826B, 'mov rdx, qword ptr [rcx]'), (0xA8273, 'add rcx, rdx'),
        (0xA827B, 'mov eax, dword ptr [rcx - 4]'), (0xA827E, 'cmp eax, r15d'),
        (0xA828C, 'movzx ecx, byte ptr [rax + 4]'), (0xA8290, 'cmp cl, 0x30'),
        (0xA8295, 'movsx r14d, word ptr [rax]'), (0xA829B, 'cmp cl, 0x31'),
        (0xA82A0, 'movsx r11d, word ptr [rax]'), (0xA82A4, 'add r8, 8'),
        (0xA82CF, 'movd xmm2, r11d'), (0xA82D6, 'movd xmm1, r14d'),
        (0xA82DE, 'cvtdq2ps xmm2, xmm2'), (0xA82E1, 'cvtdq2ps xmm1, xmm1'),
        (0xA82E4, 'divss xmm2, dword ptr [rip + 0x2152c3c]'),
        (0xA82EC, 'divss xmm1, dword ptr [rip + 0x2152c34]'),
        (0xA82FA, 'movss dword ptr [rsp + 0x30], xmm2'), (0xA8300, 'movss dword ptr [rsp + 0x28], xmm1'),
        (0xA830B, 'call 0x1400adcb0'), (0x1CD600, 'mov rax, qword ptr [rip + 0x2e4bff9]'),
        (0x460FCA, 'mov rax, qword ptr [rip + 0x24198b7]'), (0x460FD8, 'mov edx, dword ptr [rax]'),
        (0x460FDA, 'call 0x1413fd4d0'), (0x46105B, 'mov edx, dword ptr [rcx + 0x160]'),
        (0x461069, 'mov rax, qword ptr [rip + 0x2419738]'), (0x46108B, 'mov ebp, dword ptr [rax]'),
        (0x4610B5, 'mov eax, dword ptr [r8 + rdx - 4]'), (0x4610BA, 'cmp eax, ebp'),
        (0x4610C9, 'movzx edx, byte ptr [rax + 4]'), (0x4610CD, 'cmp dl, 0x1c'),
        (0x4610D2, 'movsx edi, word ptr [rax]'), (0x4610D7, 'cmp dl, 0x1d'),
        (0x4610DC, 'movsx esi, word ptr [rax]'), (0x4610F3, 'call 0x140d78e20'),
        (0x4610F8, 'movss xmm5, dword ptr [rip + 0x1d99e28]'),
        (0x46111E, 'divss xmm4, xmm5'), (0x461122, 'divss xmm1, xmm5'),
        (0x3EDB26, 'movss xmm6, dword ptr [rax + 0x14]'), (0x3EDB2B, 'call 0x140d78e20'),
        (0x3EDB30, 'mulss xmm0, xmm6'), (0xADE0C, 'call 0x1403edac0'),
        (0xADE48, 'movss dword ptr [rdi + 0x68], xmm2'), (0xADE79, 'movss dword ptr [rdi + 0x6c], xmm3'),
        (0xADE95, 'mulss xmm6, dword ptr [rip + 0x214d08b]'),
        (0xD78E20, 'movsx eax, word ptr [rcx + 0x140]'), (0xD78E27, 'dec eax'),
        (0xD78E29, 'movd xmm0, eax'), (0xD78E2D, 'cvtdq2ps xmm0, xmm0'),
        (0xD78E30, 'mulss xmm0, dword ptr [rip + 0x1486d94]'), (0xD78E38, 'ret '),
    ):
        instruction(at, expected)

    def rip(at):
        ins = next(n.md.disasm(b[at:at + 15], BASE + at))
        op = next(o for o in ins.operands if o.type == cx.X86_OP_MEM and o.mem.base == cx.X86_REG_RIP)
        return ins.address + ins.size + op.mem.disp - BASE

    schemas, joins = {}, []
    for at, tag, expected_global in ((0xA8234, '80808C1A', 0x287A7A8), (0x461069, '80808C1A', 0x287A7A8),
                                     (0x460FCA, '80808BE0', 0x287A888)):
        row = s.schema(tag)
        identity = row['native_identities']
        glob = rip(at)
        descriptor = struct.unpack_from('<Q', b, glob)[0]
        if glob != expected_global or len(identity) != 1 or descriptor != int(identity[0]['descriptor'], 16):
            raise ValueError('Current consumer typed global identity mismatch')
        id_at, meta = int(identity[0]['identity_row_rva'], 16), int(row['metadata_rva'], 16)
        schemas[tag] = dict(**row, raw_metadata_hex=b[meta:meta + row['metadata_size']].hex())
        joins.append(dict(instruction_rva=hex(at), source_schema=tag, global_rva=hex(glob),
            global_raw8_hex=b[glob:glob + 8].hex(), descriptor_rva=hex(descriptor - BASE),
            descriptor_snapshot_first32_hex=b[descriptor - BASE:descriptor - BASE + 32].hex(),
            identity_row_rva=hex(id_at), identity_row_raw16_hex=b[id_at:id_at + 16].hex(),
            runtime_source_id_initialized=False))
    if schemas['80808C1A']['header_type'] != '80808C1D' or schemas['80808C1A']['declared_value_size'] != 6:
        raise ValueError('Current marker extent/base differs')
    if any(rip(at) != 0x21FAF28 for at in (0xA82E4, 0xA82EC, 0x4610F8, 0xADE95)):
        raise ValueError('Current range frame-unit constant differs')
    duration_constant = rip(0xD78E30)
    thirty = struct.unpack_from('<f', b, 0x21FAF28)[0]
    inverse = struct.unpack_from('<f', b, duration_constant)[0]
    if thirty != 30 or inverse != f32(1 / 30) or rip(0x1CD600) != 0x3019600 or b[0x3019600:0x3019620] != bytes(32):
        raise ValueError('Current constants/cache boundary differs')
    artifacts = []
    for target in (0xA8150, 0x460FC0, 0xADCB0, 0x3EDAC0, 0x3EDC50):
        path = args.out / f'{target:08X}.asm'
        parts = n.dump(target, path)
        artifacts.append(dict(rva=hex(target), unwind_parts=parts, path=str(path), sha256=sha(path.read_bytes())))
    leaf = b[0xD78E20:0xD78E39]
    if len(list(n.md.disasm(leaf, BASE + 0xD78E20))) != 6:
        raise ValueError('Duration leaf extent changed')
    # Only the six immutable duration instructions execute. No getters/type filters/cache writes execute.
    vm = unicorn.Uc(unicorn.UC_ARCH_X86, unicorn.UC_MODE_64)
    for page in sorted({(BASE + 0xD78E20) & ~4095, (BASE + duration_constant) & ~4095}):
        vm.mem_map(page, 4096)
        vm.mem_write(page, b[page - BASE:page - BASE + 4096])
        vm.mem_protect(page, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_EXEC)
    source, stack, stop = 0x200000000, 0x210000000, 0x220000000
    for page in (source, stack, stop):
        vm.mem_map(page, 4096)
    vm.mem_protect(stop, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_EXEC)
    executed = Counter()

    def code(machine, address, size, _):
        if not BASE + 0xD78E20 <= address < BASE + 0xD78E39:
            raise ValueError('Duration VM left admitted original leaf')
        executed[hex(address - BASE)] += 1

    vm.hook_add(unicorn.UC_HOOK_CODE, code)
    events = read(args.events)
    if events['current_image']['sha256'] != n.sha256 or events['summary']['parsed'] != 6633 or events['refused']:
        raise ValueError('Typed event input differs')
    rows, markers = [], Counter()
    for clip in events['clips']:
        data = (args.source / 'raw' / (clip['hash'] + '.bin')).read_bytes()
        if sha(data) != clip['source_sha256']:
            raise ValueError('Current source hash differs')
        frames = struct.unpack_from('<h', data, 0x140)[0]
        if frames != clip['clip_frame_count'] or frames < 1:
            raise ValueError('Signed current frame count is not admitted')
        vm.mem_write(source, data[:0x142])
        vm.reg_write(ux.UC_X86_REG_RCX, source)
        vm.reg_write(ux.UC_X86_REG_RSP, stack + 0x800)
        vm.mem_write(stack + 0x800, struct.pack('<Q', stop))
        vm.emu_start(BASE + 0xD78E20, stop, count=7)
        if vm.reg_read(ux.UC_X86_REG_RIP) != stop:
            raise ValueError('Original duration leaf did not finish')
        duration_bits = vm.reg_read(ux.UC_X86_REG_XMM0) & 0xFFFFFFFF
        original_duration = struct.unpack('<f', struct.pack('<I', duration_bits))[0]
        expected = f32(f32(frames - 1) * inverse)
        if original_duration != expected:
            raise ValueError('Original duration leaf differs from native-float formula')
        start, end = 0, frames - 1
        matching, other_range = [], []
        for event in clip['events']:
            at = event['object_offset']
            if event['object_schema'] != '80808C1A':
                continue
            if data[at - 4:at + 6].hex() != event['raw_class_and_value_hex']:
                raise ValueError('Typed marker source bytes differ')
            frame, marker = struct.unpack_from('<h', data, at)[0], data[at + 4]
            markers[marker] += 1
            row = dict(index=event['index'], offset=at, frame_signed_i16=frame, marker_u8=marker,
                       raw_class_and_value_hex=event['raw_class_and_value_hex'])
            if marker in (0x30, 0x31):
                matching.append(row)
                if marker == 0x30:
                    start = frame
                else:
                    end = frame
            if marker in (0x1C, 0x1D):
                other_range.append(row)
        rows.append(dict(hash=clip['hash'], source_sha256=clip['source_sha256'], source_frames=frames,
            conditional_original_leaf_duration=original_duration, original_duration_xmm0_low_u32=f'{duration_bits:08X}',
            duration_input_abi='rcx points to exact serialized source bytes through +0x142; no cache/getter',
            marker30_31_records=matching, marker1C_1D_records=other_range,
            conditional_A8150_preclamp_range=dict(start_frame=start, end_frame=end,
                start_native_time_unit=f32(f32(start) / thirty), end_native_time_unit=f32(f32(end) / thirty),
                original_iteration_last_matching_marker_wins=True, runtime_type_filter_not_executed=True),
            actual_runtime_schedule_verified=False, original_release_event=None, skill_binding_verified=False))
    report = dict(analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()), current_image_sha256=n.sha256,
        event_inventory=dict(path=str(args.events), sha256=sha(args.events.read_bytes())),
        dependencies={str(_project_path(PROJECT / p)): sha((_project_path(PROJECT / p)).read_bytes()) for p in (
            'tools/weapon_pipeline/current_native_schema_index.py', 'tools/weapon_pipeline/divinity_current_native_index.py')},
        asserted_instructions=assertions, schemas=schemas, typed_global_identity_joins=joins, asm_artifacts=artifacts,
        native_frame_units=dict(range_divisor_rva='0x21faf28', range_divisor_f32=thirty,
            duration_multiplier_rva=hex(duration_constant), duration_multiplier_raw4_hex=b[duration_constant:duration_constant + 4].hex(),
            duration_multiplier_f32=inverse, duration_formula='float32(float32(signed_frames-1)*float32(1/30))',
            wrapper_3EDAC0_scale_default=1, wrapper_scale_override='non-null input+8 pointer: float32 at +14',
            playback_rate_and_selected_variant_unverified=True),
        summary=dict(sources=len(rows), original_duration_leaf_samples=len(rows), original_duration_leaf_instructions=sum(executed.values()),
            executed_instruction_counts=dict(executed), marker_u8_counts=dict(sorted(markers.items())),
            marker30_31_sources=sum(bool(r['marker30_31_records']) for r in rows),
            marker1C_1D_sources=sum(bool(r['marker1C_1D_records']) for r in rows)), clips=rows,
        confirmed=dict(current_typed_native_clip_and_marker_identity_join_verified=True,
            current_original_marker_range_and_time_unit_operands_verified=True,
            conditional_source_duration_leaf_original_byte_execution_verified=True,
            actual_runtime_descriptor_source_id_initialized=False, actual_source_cache_acceptance_verified=False,
            original_marker_range_consumer_executed=False, original_skill_release_event_verified=False,
            original_event_scheduler_verified=False, selected_skill_playback_rate_verified=False,
            skill_binding_verified=False, fp_tp_converted=False, live_game_verified=False),
        boundaries=dict(runtime_cache_modified=False, runtime_descriptor_filled=False, old_backend_executed=False,
            host_dll_or_game_executed=False, source_npz_or_runtime_assets_written=False,
            duration_leaf_abi_is_not_full_game_decoder_acceptance=True))
    path = args.out / 'event_range_consumer_probe.json'
    path.write_text(json.dumps(report, indent=2) + '\n', 'utf-8')
    print(json.dumps(report['summary']))
    print('Conditional current frame units verified; skill release, scheduler and native end-to-end remain false')


if __name__ == '__main__':
    main()
