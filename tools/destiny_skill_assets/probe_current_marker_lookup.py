"""Run current first/next marker helpers on real serialized clips, without cache.

The source ABI, marker lookup and its current caller are checked separately
from marker meaning, live scheduling, skill selection and pose conversion.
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
from divinity_current_native_index import BASE, CurrentNativeIndex


def sha(data):
    return hashlib.sha256(data).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path, default=_project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010'))
    parser.add_argument('--events', type=Path, default=_project_path(PROJECT / 'build/current-clip-event-followup-20261010/current_clip_event_structure_probe.json'))
    parser.add_argument('--out', type=Path, default=_project_path(PROJECT / 'build/current-marker-lookup-20261010'))
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    inventory = json.loads(args.events.read_text('utf-8'))
    n = CurrentNativeIndex(_project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    if inventory['current_image']['sha256'] != n.sha256 or inventory['refused'] or inventory['summary']['parsed'] != 6633:
        raise ValueError('Current typed clip/event scope differs')
    if inventory['analysis_tool_sha256'] != sha((_project_path(PROJECT / 'tools/destiny_skill_assets/probe_current_clip_events.py')).read_bytes()):
        raise ValueError('Current event inventory generator differs')
    assertions = []
    for at, expected in (
        (0xD78D7B, 'movsxd r9, dword ptr [rcx + 0x160]'), (0xD78D9D, 'mov rbx, qword ptr [rcx + 0x168]'),
        (0xD78DAC, 'add rdx, 0x2f'), (0xD78DCB, 'cmp byte ptr [rcx + 2], 2'),
        (0xD78DDC, 'movsx edx, byte ptr [r10 + 4]'), (0xD78DE1, 'cmp edx, r8d'),
        (0xD78DF0, 'movsx rax, word ptr [rcx]'), (0xD78DF4, 'mov qword ptr [rdi], rax'),
        (0xD78E4E, 'movsxd r11, dword ptr [rcx + 0x160]'), (0xD78E75, 'mov rsi, qword ptr [rcx + 0x168]'),
        (0xD78EA8, 'cmp byte ptr [rax + 2], 2'), (0xD78EAE, 'movsx rdi, word ptr [rax]'),
        (0xD78EB2, 'cmp rdi, r9'), (0xD78EB5, 'jle 0x140d78ecb'),
        (0xD78EC2, 'movsx eax, byte ptr [rax + 4]'), (0xD78EC6, 'cmp eax, r8d'),
        (0xD78ED5, 'mov qword ptr [r14], rdi'), (0xD78EE2, 'cmp byte ptr [rsp + 0x38], r15b'),
        (0xD78F27, 'cmp byte ptr [rcx + 2], 2'), (0xD78F37, 'movsx edx, byte ptr [rdx + 4]'),
        (0xD78F4A, 'movsx rbx, word ptr [rcx]'), (0xD78F4E, 'mov qword ptr [r14], rbx'),
        (0x17C0159, 'mov r8d, 1'), (0x17C0163, 'mov rcx, rsi'), (0x17C0166, 'call 0x140d78d70'),
        (0x17C017A, 'mov ebx, dword ptr [rax]'), (0x17C01A6, 'divss xmm6, xmm8'),
        (0x17C01AB, 'mulss xmm6, xmm7'), (0x17C01CC, 'movsxd r9, ebx'),
        (0x17C01D3, 'mov r8d, 1'), (0x17C01D9, 'mov byte ptr [rsp + 0x20], 0'),
        (0x17C01DE, 'mov rcx, rsi'), (0x17C01E1, 'call 0x140d78e40'),
        (0x17C01E6, 'mov ebx, dword ptr [rax]'), (0x17C01EF, 'divss xmm6, xmm8'),
        (0x17C01F4, 'mulss xmm6, xmm7'),
    ):
        ins = next(n.md.disasm(n.image[at:at + 15], BASE + at))
        if ins.mnemonic + ' ' + ins.op_str != expected:
            raise ValueError('Original marker/caller instruction differs at ' + hex(at))
        assertions.append(dict(rva=hex(at), instruction=expected, raw_hex=bytes(ins.bytes).hex()))
    vm = unicorn.Uc(unicorn.UC_ARCH_X86, unicorn.UC_MODE_64)
    ranges, artifacts, instructions = [], [], {}
    for owner in (0xD78D70, 0xD78E40):
        for a, z, _ in n.groups[owner]:
            ranges.append((BASE + a, BASE + z))
            for ins in n.md.disasm(n.image[a:z], BASE + a):
                instructions[ins.address] = ins
                if ins.mnemonic == 'call':
                    raise ValueError('Marker helper unexpectedly calls outside the closed original body')
        path = args.out / f'{owner:08X}.asm'
        parts = n.dump(owner, path)
        artifacts.append(dict(rva=hex(owner), unwind_parts=parts, path=str(path), sha256=sha(path.read_bytes())))
    caller_path = args.out / '017BFEC0.asm'
    parts = n.dump(0x17BFEC0, caller_path)
    artifacts.append(dict(rva='0x17bfec0', unwind_parts=parts, path=str(caller_path), sha256=sha(caller_path.read_bytes())))
    pages = {page for a, z in ranges for page in range(a & ~4095, (z + 4095) & ~4095, 4096)}
    for page in sorted(pages):
        vm.mem_map(page, 4096)
        vm.mem_write(page, n.image[page - BASE:page - BASE + 4096])
        vm.mem_protect(page, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_EXEC)
    source, stack, output, stop = 0x200000000, 0x210000000, 0x220000000, 0x230000000
    source_size = (max(c['bytes'] for c in inventory['clips']) + 4095) & ~4095
    vm.mem_map(source, source_size, unicorn.UC_PROT_READ)
    for at in (stack, output, stop):
        vm.mem_map(at, 4096)
    vm.mem_protect(stop, 4096, unicorn.UC_PROT_READ | unicorn.UC_PROT_EXEC)
    executed, source_length = Counter(), 0

    def code(machine, address, size, _):
        if address not in instructions:
            raise ValueError('Marker helper left its complete admitted instruction bodies')
        executed[hex(address - BASE)] += 1

    def memory(machine, access, address, size, value, _):
        writable = stack <= address < address + size <= stack + 4096 or output <= address < address + size <= output + 8
        readable_source = source <= address < address + size <= source + source_length
        if not (writable or access == unicorn.UC_MEM_READ and readable_source):
            raise ValueError('Marker VM accessed outside exact source/output/stack ABI')

    vm.hook_add(unicorn.UC_HOOK_CODE, code)
    vm.hook_add(unicorn.UC_HOOK_MEM_READ | unicorn.UC_HOOK_MEM_WRITE, memory)
    rows, total, positive, categories, representatives = [], 0, 0, Counter(), set()

    def evaluate(function, marker, threshold, wrap):
        vm.reg_write(ux.UC_X86_REG_RCX, source)
        vm.reg_write(ux.UC_X86_REG_RDX, output)
        vm.reg_write(ux.UC_X86_REG_R8, marker & 0xFFFFFFFF)
        vm.reg_write(ux.UC_X86_REG_R9, threshold & 0xFFFFFFFFFFFFFFFF)
        vm.reg_write(ux.UC_X86_REG_RSP, stack + 0x800)
        vm.mem_write(stack + 0x800, struct.pack('<Q', stop))
        vm.mem_write(stack + 0x828, bytes([int(wrap)]))
        vm.emu_start(BASE + function, stop, count=100000)
        if vm.reg_read(ux.UC_X86_REG_RIP) != stop or vm.reg_read(ux.UC_X86_REG_RAX) != output:
            raise ValueError('Original marker helper failed to finish/return output reference')
        return struct.unpack('<q', vm.mem_read(output, 8))[0]

    for clip in inventory['clips']:
        data = (args.source / 'raw' / (clip['hash'] + '.bin')).read_bytes()
        if sha(data) != clip['source_sha256']:
            raise ValueError('Actual source SHA differs')
        source_length = len(data)
        vm.mem_write(source, data)
        markers = {}
        for event in clip['events']:
            at = event['object_offset']
            if data[at - 4:at + event['declared_value_bytes']].hex() != event['raw_class_and_value_hex']:
                raise ValueError('Event pointer/object bytes differ')
            category = data[at + 2]
            categories[category] += 1
            if category == 2:
                # This is the native byte filter, not a fabricated type-descriptor ID.
                marker = struct.unpack_from('<b', data, at + 4)[0]
                markers.setdefault(marker, []).append(struct.unpack_from('<h', data, at)[0])
        queries = [(0xD78D70, 1, -1, False)]
        values = markers.get(1, [])
        if values:
            positive += 1
            for threshold in sorted({-1, values[0], values[-1], clip['clip_frame_count']}):
                for wrap in (False, True):
                    queries.append((0xD78E40, 1, threshold, wrap))
            queries.extend(((0xD78D70, 127, -1, False), (0xD78E40, 127, -1, True)))
        for marker, sequence in markers.items():
            if marker in representatives:
                continue
            representatives.add(marker)
            queries.extend(((0xD78D70, marker, -1, False), (0xD78E40, marker, sequence[-1], False),
                            (0xD78E40, marker, sequence[-1], True)))
        results = []
        for function, marker, threshold, wrap in queries:
            matches = markers.get(marker, [])
            future = matches if function == 0xD78D70 else [f for f in matches if f > threshold]
            expected = future[0] if future else matches[0] if wrap and matches else -1
            result = evaluate(function, marker, threshold, wrap)
            if result != expected:
                raise ValueError('Original marker lookup differs from independent source-order reference')
            results.append(dict(function_rva=hex(function), marker_signed_i8=marker, threshold_signed_i64=threshold,
                wrap_if_no_future=wrap, original_return_frame_i64=result, independent_expected_frame=expected))
            total += 1
        rows.append(dict(hash=clip['hash'], source_sha256=clip['source_sha256'], source_bytes=len(data),
                         source_marker1_frames=values, queries=results))
    report = dict(analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()), current_image_sha256=n.sha256,
        event_inventory=dict(path=str(args.events), sha256=sha(args.events.read_bytes())), asserted_instructions=assertions,
        asm_artifacts=artifacts, sources=rows,
        abi=dict(rcx='full exact serialized source bytes', rdx='8-byte output frame reference', r8d='signed marker byte promoted to int32',
            r9='signed threshold frame for next helper', stack_arg5='wrap boolean',
            filters='event object byte+2 == 2; signed marker byte+4; signed frame word+0',
            next_rule='first source-order matching frame strictly greater than threshold, else first if wrap, else -1'),
        current_caller=dict(function_rva='0x17bfec0', first_call='0x17c0166', next_call='0x17c01e1',
            marker_argument=1, next_threshold='sign-extended previous returned frame', wrap_argument=False,
            actual_caller_owner_type_or_skill_unverified=True, actual_selected_clip_unverified=True,
            caller_native_division_and_rate_multiplication_static_only=True),
        summary=dict(sources=len(rows), marker1_positive_sources=positive, original_vm_queries=total,
            marker_representatives=len(representatives), original_instructions=sum(executed.values()),
            event_category_byte_counts=dict(categories), mismatches=0),
        confirmed=dict(original_current_first_and_next_marker_helpers_executed_on_source_bytes=True,
            original_current_source_order_strict_threshold_and_wrap_semantics_verified=True,
            original_current_caller_marker_argument_and_threshold_flow_verified=True,
            full_live_event_scheduler_verified=False, gameplay_or_release_marker_meaning_verified=False,
            runtime_selected_clip_verified=False, skill_binding_verified=False,
            fp_tp_pose_conversion_verified=False, game_acceptance_verified=False),
        boundaries=dict(resource_cache_filled=False, runtime_type_descriptor_written=False, old_backend_executed=False,
            host_game_or_dll_executed=False, runtime_skill_events_written=False,
            explicit_source_abi_is_not_live_scheduler_acceptance=True))
    path = args.out / 'marker_lookup_probe.json'
    path.write_text(json.dumps(report, indent=2) + '\n', 'utf-8')
    print(json.dumps(report['summary']))
    print('Actual current marker lookup verified under source ABI; skill/event meaning and live scheduling remain false')


if __name__ == '__main__':
    main()
