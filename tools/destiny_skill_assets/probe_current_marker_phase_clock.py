"""Current 245048 marker threshold -> integer phase clock, without live source selection.

Only closed original time-conversion and marker-query leaves execute. Source interfaces, actor
state, delta context and resource cache are never fabricated or executed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
import sys

PROJECT = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline')]
import unicorn
from unicorn import x86_const as ux
from capstone import x86 as cx
from divinity_current_native_index import BASE, CurrentNativeIndex

INPUTS = {
    'build/current-marker-rate-caller-followup-20261010/contract/marker_rate_contract_probe.json': '7112325cc4247b9c39d08a00653773800eb735d489fcc513779ee8a74588a8b3',
    'build/current-marker-selection-bridge-20261010/80A8AD97_candidate_event_join.json': '18f3b5d8eb64155bb6102c157910e493708f36d6e174266423b258bdff81508f',
    'build/current-clip-event-followup-20261010/current_clip_event_structure_probe.json': '37f1d4aad8536ab72b4755a1251e5d1af56a3eefe3c8c38d0d2ce8efe4542fb3',
    'build/current-marker-lookup-20261010/marker_lookup_probe.json': 'bad2d93b057427a4d5f01600c3638e6964472883e0ce0d831be1dc8e24653553',
}
EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
LEAVES = {0x10D22E0: 0x10D2323, 0x10D2220: 0x10D2257, 0x340E10: 0x340E1B}


def digest(path):
    h = hashlib.sha256()
    with _project_path(Path(path)).open('rb') as stream:
        for data in iter(lambda: stream.read(1024 * 1024), b''):
            h.update(data)
    return h.hexdigest()


def ref(path):
    return dict(path=str(_project_path(Path(path)).resolve()), sha256=digest(path))


def f32(value):
    return struct.unpack('<f', struct.pack('<f', value))[0]


def need(ok, message):
    if not ok:
        raise ValueError(message)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path, default=_project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010'))
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    need(not args.out.exists(), 'Output must be a new independent directory')
    need(digest(_project_path(PROJECT / 'tools/weapon_pipeline/divinity_current_native_index.py')) ==
         '5d2eec9b08621d2d901f8be2f2a47bd93dbe89ea114fff61e969837d5f9b6b87', 'Current native index tool changed')
    n = CurrentNativeIndex(_project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    b = n.image
    frozen = {}
    for path, expected in INPUTS.items():
        p = _project_path(PROJECT / path)
        need(digest(p) == expected, 'Frozen source input changed: ' + path)
        frozen[path] = json.loads(p.read_text('utf-8-sig'))
    contract = frozen[next(iter(INPUTS))]
    need(contract['current_image']['sha256'] == n.sha256, 'Contract image differs')
    for function in contract['functions']:
        for part in function['unwind_parts']:
            a, z = int(part['start_rva'], 16), int(part['end_rva_exclusive'], 16)
            need(hashlib.sha256(b[a:z]).hexdigest() == part['raw_sha256'], 'Frozen caller bytes changed')
    events = frozen['build/current-clip-event-followup-20261010/current_clip_event_structure_probe.json']
    need(events['current_image']['sha256'] == n.sha256 and not events['refused'], 'Typed inventory changed')
    lock_path = args.source / 'source_lock_extended.json'
    lock = json.loads(lock_path.read_text('utf-8-sig'))
    exe = _project_path(Path(lock['game_path'])) / 'destiny2.exe'
    need(lock['exe_sha256'] == EXE_SHA and digest(exe) == EXE_SHA, 'Current executable differs from 245048')
    lookup_path = _project_path(PROJECT / 'build/current-marker-lookup-20261010/marker_lookup_probe.json')
    lookup = frozen['build/current-marker-lookup-20261010/marker_lookup_probe.json']
    lookup_tool = _project_path(PROJECT / 'tools/destiny_skill_assets/probe_current_marker_lookup.py')
    need(lookup['current_image_sha256'] == n.sha256 and lookup['analysis_tool_sha256'] == digest(lookup_tool)
         and lookup['summary']['mismatches'] == 0, 'Frozen marker lookup execution evidence differs')
    instructions = []

    def ins(at, expected):
        i = next(n.md.disasm(b[at:at + 15], BASE + at))
        need(i.mnemonic + ' ' + i.op_str == expected, f'Current instruction differs: {at:X}')
        instructions.append(dict(rva=f'{at:08X}', raw_hex=bytes(i.bytes).hex(), instruction=expected))
        return i

    for at, expected in (
        (0x340E10, 'mov qword ptr [rcx], 0'),
        (0x6DAB60, 'add rcx, 0x48'), (0x6DAB64, 'jmp 0x1410d2220'),
        (0x6DAB70, 'mov rax, qword ptr [rcx + 0x48]'), (0x6DAB74, 'mov qword ptr [rdx], rax'),
        (0xBFDE51, 'mov r15, rdx'), (0xBFDE54, 'mov rsi, r8'), (0xBFDE57, 'mov rcx, r15'),
        (0xBFDE62, 'call 0x1406dab70'), (0xBFDE73, 'mov rax, qword ptr [rax]'),
        (0xBFDE76, 'add qword ptr [rsi + 0x288], rax'),
        (0xBFE1CB, 'movsx ecx, byte ptr [rsi + 0x274]'), (0xBFE1EA, 'call 0x1417c1140'),
        (0xBFE1FE, 'call 0x1417c0710'), (0xBFE219, 'movsx ecx, byte ptr [rsi + 0x278]'),
        (0xBFE2A8, 'mov rcx, qword ptr [rsi + 0x298]'), (0xBFE2AF, 'cmp qword ptr [rsi + 0x288], rcx'),
        (0xBFE2B6, 'jb 0x140bfe328'), (0xBFE2BB, 'call 0x1417bfec0'),
        (0xBFE30D, 'mov rcx, qword ptr [rsi + 0x290]'), (0xBFE314, 'cmp qword ptr [rsi + 0x288], rcx'),
        (0xBFE323, 'call 0x1417bf360'),
        (0x17BFEFA, 'call 0x140340e10'), (0x17BFEFF, 'mov rax, qword ptr [rax]'),
        (0x17BFF02, 'cmp qword ptr [r14 + 0x298], rax'), (0x17BFF09, 'jbe 0x1417bff23'),
        (0x17BFF0B, 'lea rcx, [r14 + 0x288]'), (0x17BFF12, 'call 0x1410d2220'),
        (0x17BFF17, 'lea rcx, [r14 + 0x298]'), (0x17BFF1E, 'call 0x1410d2220'),
        (0x17C01BB, 'call 0x1410d22e0'), (0x17C01C0, 'mov rcx, qword ptr [rax]'),
        (0x17C01C3, 'cmp qword ptr [r14 + 0x288], rcx'), (0x17C01CA, 'jb 0x1417c0219'),
        (0x17C01E1, 'call 0x140d78e40'), (0x17C01FB, 'jne 0x1417c01b4'),
        (0x17C0220, 'call 0x1410d22e0'), (0x17C0228, 'mov qword ptr [r14 + 0x298], rcx'),
        (0x17C0247, 'mov al, 8'), (0x17C024B, 'mov al, 3'),
        (0x17C0260, 'mov byte ptr [r14 + 0x278], al'),
        (0x17C0960, 'cmp qword ptr [rdi + 0x288], rax'), (0x17C0967, 'jb 0x1417c0971'),
        (0x17C096C, 'call 0x1417bfec0'), (0x17C0AD4, 'cmp qword ptr [rdi + 0x288], rcx'),
        (0x17C0AE0, 'call 0x1417bfec0'), (0x17C1308, 'cmp qword ptr [rdi + 0x288], rax'),
        (0x17C1314, 'call 0x1417bfec0'), (0x17C1324, 'mov byte ptr [rdi + 0x278], 3'),
        (0x17BFBE7, 'mov byte ptr [r14 + 0x278], al'), (0x17BFBEE, 'call 0x140340e10'),
        (0x17BFBF6, 'mov qword ptr [r14 + 0x288], rcx'),
        (0x17F494B, 'mov r14, rdx'), (0x17F4AFF, 'call 0x1402337a0'),
        (0x17F4B04, 'test al, al'), (0x17F4B06, 'je 0x1417f4b13'),
        (0x17F4B08, 'mov ebx, 0x10'), (0x17F4B0D, 'lea r8d, [rbx - 1]'),
        (0x17F4B13, 'mov ebx, 0x12'), (0x17F4B18, 'lea r8d, [rbx - 1]'),
        (0x17F4B24, 'call 0x140d78d70'), (0x17F4B29, 'mov r8d, ebx'),
        (0x17F4B36, 'call 0x140d78d70'), (0x17F4B3B, 'mov r8d, 0xd'),
        (0x17F4B4B, 'call 0x140d78d70'), (0x17F4B50, 'mov r8d, 0xe'),
        (0x17F4B60, 'call 0x140d78d70'), (0x17F4B73, 'cmovl ebx, esi'),
        (0x17F4B7E, 'mov dword ptr [r12], ebx'), (0x17F4B8E, 'cmovg ecx, edi'),
        (0x17F4B99, 'mov dword ptr [r15], ecx'),
        (0x17CA123, 'lea rcx, [r14 + 8]'), (0x17CA135, 'call 0x1400b3250'),
        (0x17CA13F, 'mov rdx, rax'), (0x17CA14A, 'call 0x1417f4920'),
        (0x17CA167, 'mulss xmm0, xmm1'), (0x17CA16B, 'divss xmm0, dword ptr [r14 + 0x28]'),
        (0x17CA17A, 'movss dword ptr [r14 + 0xa0], xmm0'),
        (0x17CA18F, 'mulss xmm7, xmm1'), (0x17CA193, 'divss xmm7, dword ptr [r14 + 0x28]'),
        (0x17CA19E, 'movss dword ptr [r14 + 0xa4], xmm7'),
    ):
        ins(at, expected)

    def rip(at):
        i = next(n.md.disasm(b[at:at + 15], BASE + at))
        op = next(o for o in i.operands if o.type == cx.X86_OP_MEM and o.mem.base == cx.X86_REG_RIP)
        return i.address + i.size + op.mem.disp - BASE

    need(all(rip(at) == 0x21DDF04 for at in (0x10D2230, 0x10D224E, 0x10D22F1)), 'Time conversion shared factor changed')
    factor = struct.unpack_from('<f', b, 0x21DDF04)[0]
    need(factor == 673200.0 and rip(0x10D22E9) == 0x219448C, 'Original time conversion constants changed')
    need(struct.unpack_from('<f', b, 0x219448C)[0] == float(1 << 63), 'Unsigned conversion threshold differs')
    range_factor_rva = rip(0x17CA153)
    need(range_factor_rva == 0x21FFBCC and struct.unpack_from('<f', b, range_factor_rva)[0] == f32(1 / 30),
         'Original range conversion factor differs')
    args.out.mkdir(parents=True)
    functions = []
    for at in (0xBFDE30, 0x17BFEC0, 0x17C0710, 0x17C1140, 0x17BF410, 0x17BEF40, 0x17F4920, 0x17C9AD0, 0xD78D70):
        p = args.out / f'{at:08X}.asm'
        parts = n.dump(at, p)
        functions.append(dict(rva=f'{at:08X}', parts=[dict(start=f'{a:08X}', end_exclusive=f'{z:08X}', sha256=hashlib.sha256(b[a:z]).hexdigest()) for a, z, _ in parts], asm=ref(p), execution='static_only'))
    ranges = dict(LEAVES)
    ranges.update({0x6DAB60: 0x6DAB69, 0x6DAB70: 0x6DAB7B})
    for at, end in ranges.items():
        p = args.out / f'{at:08X}_exact.asm'
        code = list(n.md.disasm(b[at:end], BASE + at))
        need(sum(i.size for i in code) == end - at, 'Bounded leaf instruction coverage differs')
        p.write_text('\n'.join(f'{i.address-BASE:08X}: {bytes(i.bytes).hex()} {i.mnemonic} {i.op_str}' for i in code) + '\n', 'utf-8')
        functions.append(dict(rva=f'{at:08X}', start=f'{at:08X}', end_exclusive=f'{end:08X}', raw_sha256=hashlib.sha256(b[at:end]).hexdigest(), asm=ref(p), execution='closed_leaf_only' if at in LEAVES else 'static_only'))

    # Do not execute actor/interface/cache code. Only exact original leaf bodies
    # and immutable constant bytes are executable/readable in the harness.
    vm = unicorn.Uc(unicorn.UC_ARCH_X86, unicorn.UC_MODE_64)
    admitted = {i.address for a, z in LEAVES.items() for i in n.md.disasm(b[a:z], BASE + a)}
    pages = {(BASE + a) & ~4095 for a in LEAVES} | {(BASE + a) & ~4095 for a in (0x21DDF04, 0x219448C)}
    for page in pages:
        vm.mem_map(page, 4096)
        vm.mem_write(page, b[page - BASE:page - BASE + 4096])
        vm.mem_protect(page, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_EXEC)
    output, stack, stop = 0x200000000, 0x210000000, 0x220000000
    for page in (output, stack, stop):
        vm.mem_map(page, 4096)
    vm.mem_protect(stop, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_EXEC)
    vm_counts = dict(instructions=0, reads=0, writes=0)

    def on_code(machine, address, size, data):
        need(address in admitted, 'Time leaf escaped exact admitted instructions')
        vm_counts['instructions'] += 1

    def on_memory(machine, access, address, size, value, data):
        constant = any(BASE + a <= address < address + size <= BASE + a + 4 for a in (0x21DDF04, 0x219448C))
        abi = output <= address < address + size <= output + 8 or stack + 0x800 <= address < address + size <= stack + 0x808
        need(abi or access == unicorn.UC_MEM_READ and constant, 'Time leaf accessed outside output/stack/constants')
        vm_counts['reads' if access == unicorn.UC_MEM_READ else 'writes'] += 1

    vm.hook_add(unicorn.UC_HOOK_CODE, on_code)
    vm.hook_add(unicorn.UC_HOOK_MEM_READ | unicorn.UC_HOOK_MEM_WRITE, on_memory)

    def call(at, scalar=0, ticks=0):
        vm.reg_write(ux.UC_X86_REG_RCX, output)
        vm.reg_write(ux.UC_X86_REG_RSP, stack + 0x800)
        vm.reg_write(ux.UC_X86_REG_XMM1, struct.unpack('<I', struct.pack('<f', scalar))[0])
        vm.mem_write(output, struct.pack('<Q', ticks))
        vm.mem_write(stack + 0x800, struct.pack('<Q', stop))
        vm.emu_start(BASE + at, stop, count=40)
        need(vm.reg_read(ux.UC_X86_REG_RIP) == stop, 'Original time leaf did not return')
        if at == 0x10D2220:
            return struct.unpack('<f', struct.pack('<I', vm.reg_read(ux.UC_X86_REG_XMM0) & 0xFFFFFFFF))[0]
        need(vm.reg_read(ux.UC_X86_REG_RAX) == output, 'Original constructor did not return output reference')
        return struct.unpack('<Q', vm.mem_read(output, 8))[0]

    need(call(0x340E10, ticks=987654321) == 0, 'Zero constructor did not clear output')
    need(call(0x10D22E0, scalar=-1.0) == 0, 'Original time constructor negative clamp differs')
    # Reuse the already verified exact serialized-source ABI, not an actor or
    # resource-cache stand-in. Execute only the closed original first-marker
    # helper for the new candidates' actual numeric markers.
    marker_vm = unicorn.Uc(unicorn.UC_ARCH_X86, unicorn.UC_MODE_64)
    marker_instructions = {i.address: i for a, z, _ in n.groups[0xD78D70] for i in n.md.disasm(b[a:z], BASE + a)}
    need(all(i.mnemonic != 'call' for i in marker_instructions.values()), 'Marker query is no longer a closed original body')
    for page in sorted({i & ~4095 for i in marker_instructions}):
        marker_vm.mem_map(page, 4096)
        marker_vm.mem_write(page, b[page - BASE:page - BASE + 4096])
        marker_vm.mem_protect(page, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_EXEC)
    marker_source, marker_stack, marker_output, marker_stop = 0x240000000, 0x250000000, 0x260000000, 0x270000000
    marker_source_capacity = 0x10000
    marker_vm.mem_map(marker_source, marker_source_capacity, unicorn.UC_PROT_READ)
    for page in (marker_stack, marker_output, marker_stop):
        marker_vm.mem_map(page, 4096)
    marker_vm.mem_protect(marker_stop, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_EXEC)
    marker_length = 0
    marker_counts = dict(instructions=0, reads=0, writes=0, queries=0)

    def marker_code(machine, address, size, data):
        need(address in marker_instructions, 'Marker query escaped the closed original body')
        marker_counts['instructions'] += 1

    def marker_memory(machine, access, address, size, value, data):
        abi = marker_stack <= address < address + size <= marker_stack + 4096 or marker_output <= address < address + size <= marker_output + 8
        source_read = access == unicorn.UC_MEM_READ and marker_source <= address < address + size <= marker_source + marker_length
        need(abi or source_read, 'Marker query accessed outside exact source/output/stack ABI')
        marker_counts['reads' if access == unicorn.UC_MEM_READ else 'writes'] += 1

    marker_vm.hook_add(unicorn.UC_HOOK_CODE, marker_code)
    marker_vm.hook_add(unicorn.UC_HOOK_MEM_READ | unicorn.UC_HOOK_MEM_WRITE, marker_memory)

    def marker_query(marker):
        marker_vm.reg_write(ux.UC_X86_REG_RCX, marker_source)
        marker_vm.reg_write(ux.UC_X86_REG_RDX, marker_output)
        marker_vm.reg_write(ux.UC_X86_REG_R8, marker & 0xFFFFFFFF)
        marker_vm.reg_write(ux.UC_X86_REG_RSP, marker_stack + 0x800)
        marker_vm.mem_write(marker_stack + 0x800, struct.pack('<Q', marker_stop))
        marker_vm.mem_write(marker_output, b'\xCC' * 8)
        marker_vm.emu_start(BASE + 0xD78D70, marker_stop, count=100000)
        need(marker_vm.reg_read(ux.UC_X86_REG_RIP) == marker_stop and marker_vm.reg_read(ux.UC_X86_REG_RAX) == marker_output,
             'Original marker query did not return output reference')
        marker_counts['queries'] += 1
        return struct.unpack('<q', marker_vm.mem_read(marker_output, 8))[0]

    selected = []
    db = sqlite3.connect(f'file:{args.source / "package_index.sqlite3"}?mode=ro', uri=True)
    conditional_tags = ('80A8A6AD', '80A8A764', '80A8A67C', '80A8A663')
    for tag in conditional_tags + ('80A8AD97', '80A8A327', '80A8AB55', '80A8B39B'):
        row = next(x for x in events['clips'] if x['hash'] == tag)
        p = args.source / 'raw' / (tag + '.bin')
        raw = p.read_bytes()
        need(digest(p) == row['source_sha256'], 'Selected raw source SHA differs')
        metadata = db.execute('SELECT class,size,package,entry_index,patch FROM entries WHERE hash=?', (int(tag, 16),)).fetchall()
        need(len(metadata) == 1 and metadata[0][:2] == (0x80808BE0, len(raw)), 'Selected source index is not unique typed clip')
        signed_frames = struct.unpack_from('<h', raw, 0x140)[0]
        need(signed_frames == row['clip_frame_count'], 'Selected actual frame-count bytes differ')
        marker_rows = []
        for event in row['events']:
            a = event['object_offset']
            need(raw[a - 4:a + event['declared_value_bytes']].hex() == event['raw_class_and_value_hex'], 'Actual event object differs')
            need(struct.unpack_from('<q', raw, event['pointer_offset'])[0] + event['pointer_offset'] == a, 'Actual event relative pointer differs')
            if event['object_schema'] == '80808C1A':
                frame = struct.unpack_from('<h', raw, a)[0]
                marker = struct.unpack_from('<b', raw, a + 4)[0]
                need(raw[a + 2] == 2, 'Selected native marker category differs')
                marker_rows.append(dict(event_index=event['index'], value_offset=a, type_prefix_offset=a - 4,
                    raw_hex=raw[a - 4:a + 6].hex(), signed_frame=frame, signed_marker=marker))
        frames = [e['signed_frame'] for e in marker_rows if e['signed_marker'] == 1]
        prior = next(x for x in lookup['sources'] if x['hash'] == tag)
        need(prior['source_sha256'] == row['source_sha256'] and prior['source_marker1_frames'] == frames, 'Frozen real native lookup source differs')
        need(any(q['function_rva'] == '0xd78d70' and q['marker_signed_i8'] == 1
                 and q['original_return_frame_i64'] == (frames[0] if frames else -1) for q in prior['queries']), 'Original marker1 lookup not present in frozen evidence')
        conversions = []
        for frame in sorted(set(frames)):
            for interface_scalar in (1.0, 2.0):
                threshold = f32(f32(f32(frame) / 30.0) * f32(1.0 / interface_scalar))
                ticks = call(0x10D22E0, scalar=threshold)
                expected = int(f32(max(threshold, 0) * factor))
                need(ticks == expected, 'Original integer phase threshold differs from independent float32 conversion')
                back = call(0x10D2220, ticks=ticks)
                need(back == f32(f32(ticks) / factor), 'Original inverse clock conversion differs')
                conversions.append(dict(source_marker_frame=frame, hypothetical_interface_scalar=interface_scalar,
                    interface_scalar_observed_in_live_context=False, conditional_float_threshold=threshold,
                    original_integer_clock_threshold=ticks, original_inverse_float=back,
                    actual_scheduler_executed=False, seconds_or_fps_verified=False))
        range_queries, conditional_ranges = [], []
        if tag in conditional_tags:
            marker_length = len(raw)
            need(marker_length <= marker_source_capacity, 'Selected raw exceeds marker ABI mapping')
            marker_vm.mem_write(marker_source, raw)
            queried = {}
            for marker in (1, 4, 0x0D, 0x0E, 0x0F, 0x10, 0x11, 0x12):
                value = marker_query(marker)
                expected_frames = [e['signed_frame'] for e in marker_rows if e['signed_marker'] == marker]
                need(value == (expected_frames[0] if expected_frames else -1), 'Original candidate marker query differs from raw object bytes')
                queried[marker] = value
                range_queries.append(dict(marker_signed_i8=marker, original_return_frame_i64=value))
            for interface_boolean, left, right in ((True, 0x0F, 0x10), (False, 0x11, 0x12)):
                low = [queried[m] for m in (left, 0x0E) if queried[m] != -1]
                high = [queried[m] for m in (right, 0x0D) if queried[m] != -1]
                conditional_ranges.append(dict(hypothetical_2337A0_boolean=interface_boolean,
                    output_r8_frame=min(low) if low else -1, output_r9_frame=max(high) if high else -1,
                    raw_helper_combine_static_only=True, actual_2337A0_result_observed=False,
                    actual_source_selected=False, gameplay_meaning_verified=False))
        selected.append(dict(hash=tag, source=ref(p), unique_index_row=dict(source_class=f'{metadata[0][0]:08X}',
            bytes=metadata[0][1], package=metadata[0][2], entry_index=metadata[0][3], metadata_patch=metadata[0][4]),
            signed_frame_count=signed_frames, marker_rows=marker_rows, actual_marker1_frames=frames,
            reused_original_lookup_queries=prior['queries'], conditional_integer_threshold_samples=conversions,
            original_candidate_numeric_marker_queries=range_queries, conditional_range_math=conditional_ranges,
            source_role='conditional_lookup_candidate_supplied_by_parent_not_active_selection' if tag in conditional_tags else 'prior_candidate_or_marker_query_counterexample_only',
            actual_source_selected=False, skill_binding_verified=False))
    db.close()
    phase_tables = []
    for rva, count, consumer in ((0x17C0BFC, 9, 0x17C0710), (0x17C1468, 6, 0x17C1140)):
        phase_tables.append(dict(table_rva=f'{rva:08X}', consumer=f'{consumer:08X}',
            rows=[dict(raw_phase=i, raw4_hex=b[rva + 4*i:rva + 4*i + 4].hex(), branch_target_rva=f'{struct.unpack_from("<I", b, rva + 4*i)[0]:08X}') for i in range(count)], semantic_names_assigned=False))
    report = dict(tool=ref(__file__), argv=sys.argv, current_image=ref(n.path), current_executable=ref(exe),
        source_lock=ref(lock_path), exe_version_from_sha_locked_manifest=lock['exe_version'],
        source_index=ref(args.source / 'package_index.sqlite3'),
        frozen_inputs=[ref(_project_path(PROJECT / p)) for p in INPUTS],
        tools=[ref(_project_path(PROJECT / 'tools/weapon_pipeline/divinity_current_native_index.py')), ref(lookup_tool)],
        asserted_original_instructions=instructions, original_functions=functions,
        integer_time_contract=dict(factor_rva='021DDF04', factor_raw4_hex=b[0x21DDF04:0x21DDF08].hex(), factor_float32=factor,
            convert_to_integer='010D22E0: uint64-style truncate(float32(max(input,0)*673200)); high-bit conversion branch retained',
            convert_to_float='010D2220: unsigned qword to float32 / 673200',
            zero_constructor='00340E10 writes zero; it is not a sampled now clock',
            elapsed_clock='state+288 receives caller-context+48 qword through006DAB70 at00BFDE76',
            matching_float_delta='006DAB60 tail-calls010D2220 on the same context+48',
            marker_threshold='017C01BB/017C0220 converts the frozen frame/30/conditional-interface-value result',
            next_boundary='when uint64(state+288) < converted threshold, store state+298; equality is due and scans next strict-greater marker',
            reentry_readonly_time_conversions='017BFF02..017BFF1E: if state+298>0, call010D2220 on state+288 and state+298; neither call writes state',
            actual_phase_clock_zero_write='017BF410:017BFBEE calls00340E10 on a temporary;017BFBF3 reads its zero qword;017BFBF6 explicitly writes state+288=0',
            zero_write_live_branch_admission_verified=False,
            live_context_delta_value_verified=False, units_are_seconds_verified=False, clip_fps_verified=False),
        raw_phase_tables=phase_tables,
        phase_flow=dict(mode0='00BFDE30 state+274==0: rawphase2 can call017BFEC0 once +288>=+298 and interface gate false; rawphase1 uses+290 then017BF360; rawphase3 calls017C0FF0',
            mode1='017C0710 table dispatch; two admitted call sites condition +288>=+298 before017BFEC0',
            mode2='017C1140 call017BFEC0 gated by+288>=+2B0, then017BF360 and literal phase3; no inferred gameplay meaning',
            selected_runtime_actor_or_skill_verified=False),
        conditional_range_consumer=dict(function_rva='017F4920', source_argument='RDX preserved in R14',
            branch='Current interface path ending2337A0 true chooses0F/10; false or an earlier failed guard chooses11/12',
            raw_frame_outputs='R8 output=min(valid first chosen-left,first0E);R9 output=max(valid first chosen-right,first0D);-1 when neither exists',
            known_caller='017C9AD0 at017CA14A supplies B3250(outState+8) as source; writes converted outputs atoutState+A0/A4',
            conversion_factor_rva=f'{range_factor_rva:08X}', conversion_factor_raw4_hex=b[range_factor_rva:range_factor_rva + 4].hex(),
            conversion='float32(frame)*original_float32(1/30)/outState+28;fallback for-1 is original1.0',
            native_helper_or_caller_executed=False, actual_source_selected=False,
            actual_interface_boolean_or_outState28_verified=False, downstream_time_comparison_or_gameplay_meaning_verified=False,
            category4_event_consumer_verified=False, seconds_or_fps_verified=False),
        selected_actual_sources=selected, vm=dict(allowed_original_functions=[f'{a:08X}' for a in LEAVES],
            accesses=vm_counts, interfaces_or_actor_state_executed=False, synthesized_live_source_or_resource_cache=False,
            source_files_modified=False, function_stubs=False),
        candidate_marker_vm=dict(original_function='00D78D70', accesses=marker_counts,
            abi='exact SHA checked serialized bytes in read-only source mapping;8-byte output and bounded stack',
            host_copies_exact_source_bytes_to_read_only_vm_mapping=True,
            actor_or_resource_cache_fabricated=False, full_range_consumer_executed=False),
        findings=['Marker integer clock conversion and raw phase comparison are now connected to current original byte functions.',
            'The four conditional lookup candidates80A8A6AD/80A8A764/80A8A67C/80A8A663 and80A8AD97 have no marker1; none proves an active17BFEC0 source. Three typed marker1 sources supply one, two distinct, and duplicate frame counterexamples without skill names.',
            'The current017BFEC0 pair of010D2220 calls are getters, not setters: do not claim phase clock reset merely from lea or a zero constructor elsewhere.',
            'A strict frame threshold skips duplicate marker1 records at the same frame and wrap is disabled in this consumer; this is not a generic all-event emitter.'],
        verification_boundaries=dict(actual_clip_selected=False, marker1_gameplay_or_release_meaning_verified=False,
            skill_binding_verified=False, fp_tp_verified=False, fps_verified=False, seconds_verified=False,
            full_live_event_dispatch_verified=False, ready_to_port=False),
        boundaries=dict(native_accepted_samples=0, old_backend_executed=False, host_game_or_dll_executed=False,
            production_or_assets_modified=False, decoded_pose_or_animation_exports=0,
            indexed_package_label_is_not_physical_payload_patch_proof=True,
            captured_code_image_is_not_live_initialized_actor_or_game_context=True,
            exploratory_dumps_outside_output_are_not_validated_contract_artifacts=True))
    path = args.out / 'marker_phase_clock_probe.json'
    path.write_text(json.dumps(report, indent=2) + '\n', 'utf-8')
    print(json.dumps(dict(report=ref(path), selected_sources=len(selected), native_accepted_samples=0,
        advancement='original internal time leaf and raw phaseclock consumers; no source selection or release binding')))


if __name__ == '__main__':
    main()
