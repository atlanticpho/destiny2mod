"""Build-86657 source audit: per-slot raster record vs frame update header.

Writes analysis/record_producer only. Original instructions run in Unicorn
scratch memory. This is not an original-game event capture or a MOD exporter.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'build/mobility-python')))
import capstone
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
from unicorn.x86_const import *

DEST = _project_path(ROOT / 'art/abilities/d2_pulse_86657/analysis/record_producer')
SNAPSHOTS = _project_path(ROOT / 'build/native-d2-probe')
CONTEXT = 0x2E7ABC0
COLLECTION = CONTEXT + 0x20
RECORDS = 0x2E80B60
UPDATE_JOB = 0x1FD66C0
UPDATE_CONTEXT = 0x2E8BBF0


def sha(data):
    return hashlib.sha256(data).hexdigest()


def evidence(sections):
    code = sections['text-1000.bin'][1]
    ranges = [
        ('source_context_init', 0x11E9A90, 0x11E9D5D),
        ('source_context_task_payload', 0x119FFE0, 0x11A00C7),
        ('source_context_worker', 0x11E9D60, 0x11EA1B1),
        ('frame_and_slot_record_builder', 0x11EA1F0, 0x11EACD8),
        ('record_slot_address', 0x11EA65F, 0x11EA728),
        ('record_value_evaluators', 0x11EA7F1, 0x11EA8CB),
        ('frame_header_allocate', 0x11EA313, 0x11EA3C1),
        ('frame_header_publish', 0x11EAC7F, 0x11EACB6),
        ('frame_header_consumer', 0x11A43B0, 0x11A443B),
        ('update_job_entry', 0x120ED70, 0x120EE00),
        ('update_job_header_publish', 0x120F036, 0x120F063),
        ('update_task_payload', 0x1211F50, 0x1212063),
        ('task_payload_copy', 0x354AF0, 0x354B79),
        ('update_worker', 0x1210B50, 0x1210C71),
        ('update_function', 0x1213570, 0x12142D9),
        ('feedback_smoother', 0x1204F00, 0x1204FCD),
        ('instance_time_conversion', 0x35FC40, 0x35FC61),
        ('instance_time_normalization', 0x40D270, 0x40D2E2),
        ('instance_boundary_weight', 0x5893A0, 0x5894FB),
        ('expression_scalar_input', 0x588B00, 0x588B58),
        ('expression_resource_inputs', 0x588B60, 0x588CA8),
        ('raster_extract', 0x11EBDDF, 0x11EC0F1),
    ]
    cs = capstone.Cs(capstone.CS_ARCH_X86, capstone.CS_MODE_64)
    cs.detail = True
    decoded = {}
    result = []
    for name, start, end in ranges:
        raw = code[start - 0x1000:end - 0x1000]
        ins = list(cs.disasm(raw, start))
        assert sum(i.size for i in ins) == len(raw), name
        decoded.update({i.address: (i.mnemonic, i.op_str) for i in ins})
        (DEST / f'{name}.bin').write_bytes(raw)
        (DEST / f'{name}.asm').write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in ins), encoding='ascii')
        result.append(dict(name=name, rva=f'{start:08X}', end_exclusive=f'{end:08X}', bytes=len(raw), sha256=sha(raw)))
    expected = {
        0x11E9C9F: ('lea', 'rax, [rip + 0x1c96eba]'),
        0x11E9CA6: ('mov', 'qword ptr [rip + 0x1c90fab], rax'),
        0x11EA693: ('shl', 'rsi, 6'),
        0x11EA71C: ('add', 'rsi, qword ptr [r12 + 0x98]'),
        0x11EA8A5: ('mulss', 'xmm6, dword ptr [rax]'),
        0x11EA8B6: ('movss', 'dword ptr [rsi + 0x34], xmm6'),
        0x11EAC83: ('mov', 'qword ptr [rax + 0x39c28], r12'),
        0x11A4424: ('mov', 'rax, qword ptr [rbx + 0x39c28]'),
        0x120F05C: ('mov', 'qword ptr [rip + 0xdc770d], r15'),
        0x1211FF1: ('mov', 'qword ptr [rbp + 0x18], r8'),
        0x354B70: ('rep movsb', 'byte ptr [rdi], byte ptr [rsi]'),
        0x1210C4E: ('mov', 'rax, qword ptr [rbx + 0xb0]'),
        0x12135DF: ('mov', 'rdi, qword ptr [rbp + 0x800]'),
        0x1214277: ('movss', 'dword ptr [rdi + 0x34], xmm6'),
    }
    for address, value in expected.items():
        assert decoded.get(address) == value, (hex(address), decoded.get(address), value)
    # The source argument loaded into r15 is preserved until its global store.
    entry = list(cs.disasm(code[0x120EDCA - 0x1000:0x120F063 - 0x1000], 0x120EDCA))
    writes = [i.address for i in entry if any(r in i.regs_access()[1] for r in (capstone.x86.X86_REG_R15, capstone.x86.X86_REG_R15D))]
    assert writes == [0x120EDCA], writes
    return dict(fragments=result, instruction_assertions=len(expected), r15_preservation_asserted=True)


def native_check(sections):
    uc = Uc(UC_ARCH_X86, UC_MODE_64)
    for name, (address, raw) in sections.items():
        uc.mem_map(address, (len(raw) + 4095) // 4096 * 4096)
        uc.mem_write(address, raw)
    base = 0x10000000
    uc.mem_map(base, 0x400000)
    frame = base
    stack = base + 0x3EFFF8
    stop = base + 0x3F0000
    locals_base = base + 0x100000
    header = base + 0x110000
    input_vecs = base + 0x120000
    entities = base + 0x130000
    factor_ptr = base + 0x140000
    camera = base + 0x150000
    group_header = base + 0x160000
    payload = base + 0x170000
    descriptor = base + 0x180000
    output_handle = base + 0x190000
    instance, resource, expression_arrays = base + 0x1A0000, base + 0x1B0000, base + 0x1C0000
    captures = []
    execution_end = [0]
    active_evaluator = [None]

    def q(address):
        return struct.unpack('<Q', uc.mem_read(address, 8))[0]

    def f(address):
        return struct.unpack('<f', uc.mem_read(address, 4))[0]

    def putq(address, value):
        uc.mem_write(address, struct.pack('<Q', value))

    def putf(address, value):
        uc.mem_write(address, struct.pack('<f', value))

    def ret():
        sp = uc.reg_read(UC_X86_REG_RSP)
        target = q(sp)
        uc.reg_write(UC_X86_REG_RSP, sp + 8)
        uc.reg_write(UC_X86_REG_RIP, target)

    def hook(machine, address, size, userdata):
        if address == execution_end[0]:
            uc.emu_stop()
            return
        if active_evaluator[0] is not None:
            def low_float(register):
                return struct.unpack('<f', struct.pack('<I', uc.reg_read(register) & 0xFFFFFFFF))[0]
            if address == 0x11EA86D:
                active_evaluator[0]['boundary_weight'] = low_float(UC_X86_REG_XMM6)
            elif address == 0x11EA875:
                active_evaluator[0]['normalized_expression_input'] = low_float(UC_X86_REG_XMM0)
            elif address == 0x11EA8A5:
                active_evaluator[0]['main_expression_result_x'] = f(uc.reg_read(UC_X86_REG_RAX))
        if address == 0x187C480 or address == 0xB94700 or address == 0x126FE30:
            ret()
        elif address == 0x3192B0:
            uc.reg_write(UC_X86_REG_RAX, descriptor)
            ret()
        elif address == 0x314920:
            out = uc.reg_read(UC_X86_REG_RCX)
            task = uc.reg_read(UC_X86_REG_RDX)
            copied = bytes(uc.mem_read(task + 8, 32))
            uc.mem_write(payload, copied)
            captures.append(dict(kind='original_task_payload_copy', pointers=list(struct.unpack('<4Q', copied))))
            putq(out, 0x1234)
            uc.reg_write(UC_X86_REG_RAX, out)
            ret()
        elif address == 0x1208990:
            uc.reg_write(UC_X86_REG_RAX, 0)
            ret()
        elif address == 0x120ED70 and capture_consumer[0]:
            captured_header = q(uc.reg_read(UC_X86_REG_RSP) + 0x28)
            captures.append(dict(kind='frame_consumer_argument5', pointer=captured_header))
            assert captured_header == header
            ret()
        elif address == 0x1213570:
            captured_header = q(uc.reg_read(UC_X86_REG_RSP) + 0x28)
            captures.append(dict(kind='update_function_argument5', pointer=captured_header))
            assert captured_header == header

    capture_consumer = [False]
    uc.hook_add(UC_HOOK_CODE, hook)

    def prepare(start, *args, stack_args=()):
        uc.reg_write(UC_X86_REG_RSP, stack)
        putq(stack, stop)
        for register, value in zip((UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R8, UC_X86_REG_R9), args):
            uc.reg_write(register, value)
        for i, value in enumerate(stack_args):
            putq(stack + 0x28 + i * 8, value)
        return start

    def execute(start, end=stop):
        execution_end[0] = end
        try:
            uc.emu_start(start, end, count=500000)
        except Exception as exc:
            raise RuntimeError(f'Native producer audit failed at {uc.reg_read(UC_X86_REG_RIP):08X}') from exc
        assert uc.reg_read(UC_X86_REG_RIP) == end

    # Execute source initialization of the shared per-slot record array pointer.
    execute(0x11E9C9F, 0x11E9CAD)
    assert q(CONTEXT + 0x98) == q(COLLECTION + 0x78) == RECORDS
    putq(CONTEXT + 0x90, entities)
    uc.mem_write(input_vecs, bytes(0x100))
    record_cases = []
    for slot, factor_a, factor_b in [(0, .25, .5), (3, 1., .75), (7, 2., .625)]:
        putf(header + 0x34, -7.)
        # Source slot calculation 11EA688..728 also copies an entity record.
        uc.reg_write(UC_X86_REG_R12, CONTEXT)
        uc.reg_write(UC_X86_REG_RBX, slot)
        uc.reg_write(UC_X86_REG_RDI, slot * 0xF0)
        uc.reg_write(UC_X86_REG_RCX, input_vecs)
        uc.reg_write(UC_X86_REG_RBP, locals_base)
        uc.reg_write(UC_X86_REG_RSP, stack)
        execute(0x11EA688, 0x11EA728)
        target = q(locals_base + 0x50)
        assert target == RECORDS + slot * 0x40
        # Execute the source product/store, with both evaluator results supplied.
        putq(stack + 0x48, entities + slot * 0xF0)
        putq(stack + 0x40, input_vecs)
        putq(locals_base - 0x50, input_vecs)
        putq(locals_base - 0x48, input_vecs)
        putf(factor_ptr, factor_b)
        uc.reg_write(UC_X86_REG_RSP, stack)
        uc.reg_write(UC_X86_REG_RAX, factor_ptr)
        uc.reg_write(UC_X86_REG_XMM6, struct.unpack('<I', struct.pack('<f', factor_a))[0])
        execute(0x11EA891, 0x11EA8BB)
        assert f(target + 0x34) == factor_a * factor_b
        assert f(header + 0x34) == -7.
        record_cases.append(dict(slot=slot, record_pointer=target, supplied_evaluator_results=[factor_a, factor_b],
            stored_record_float34=f(target + 0x34), distinct_header_float34=f(header + 0x34)))

    # Synthetic expression resources use the build-86657 constant opcode 34.
    # The original evaluator and expression VM execute; no result is stubbed.
    def constant_expression(block, arena, value):
        uc.mem_write(block, bytes(0x40))
        uc.mem_write(block, struct.pack('<QqQq', 4, arena - block - 8, 1, arena + 0x100 - block - 24))
        uc.mem_write(arena, bytes(16) + b'\x34\x00\x3e\x00')
        uc.mem_write(arena + 0x100, bytes(16) + struct.pack('<4f', value, value, value, value))

    constant_expression(resource + 0x50, expression_arrays, .75)
    constant_expression(resource + 0x98, expression_arrays + 0x1000, .5)
    constant_expression(resource + 0xE0, expression_arrays + 0x2000, .25)
    putf(resource + 0x90, 1.)
    putf(resource + 0xD8, 1.)
    putf(instance + 0x24, 2.)
    putf(instance + 0x48, 4.)
    putq(instance + 8, 0)
    evaluator_cases = []
    for age, expected in [(0., .1875), (.5, .1875), (2., .75), (3.5, .375), (4., .375)]:
        active_evaluator[0] = {}
        putq(instance + 0x28, int(age * 673200))
        putq(locals_base + 0x50, RECORDS + 3 * 0x40)
        putq(stack + 0x40, input_vecs)
        putq(stack + 0x48, entities + 3 * 0xF0)
        uc.reg_write(UC_X86_REG_RSI, instance)
        uc.reg_write(UC_X86_REG_RDI, resource)
        uc.reg_write(UC_X86_REG_RBP, locals_base)
        uc.reg_write(UC_X86_REG_RSP, stack)
        execute(0x11EA827, 0x11EA8BB)
        assert f(RECORDS + 3 * 0x40 + 0x34) == expected, (age, f(RECORDS + 3 * 0x40 + 0x34), expected)
        assert active_evaluator[0]['normalized_expression_input'] == max(0., 1. - age / 2.)
        assert active_evaluator[0]['boundary_weight'] * active_evaluator[0]['main_expression_result_x'] == expected
        evaluator_cases.append(dict(converted_time=age, instance_duration24=2., instance_duration48=4.,
            boundary_duration0=1., boundary_duration48=1., boundary_expression_values=[.5, .25],
            main_expression_value=.75, stored_record_float34=f(RECORDS + 3 * 0x40 + 0x34), **active_evaluator[0]))
        active_evaluator[0] = None

    # Publish a separately allocated frame header using the original stores.
    uc.reg_write(UC_X86_REG_RAX, header - 0xF)
    uc.reg_write(UC_X86_REG_RSI, 0)
    uc.reg_write(UC_X86_REG_RBP, locals_base)
    uc.reg_write(UC_X86_REG_RSP, stack)
    execute(0x11EA388, 0x11EA3B8)
    assert uc.reg_read(UC_X86_REG_R12) == header
    putq(locals_base - 0x30, frame)
    uc.mem_write(locals_base - 0x20, bytes(64))
    execute(0x11EAC7F, 0x11EACB6)
    assert q(frame + 0x39C28) == header
    assert all(header != RECORDS + slot * 0x40 for slot in range(512))
    capture_consumer[0] = True
    execute(prepare(0x11A43B0, frame))
    capture_consumer[0] = False

    # Execute original prologue loading argument5 into r15, then source global
    # writes. Static analysis above checks r15 preservation through the gap.
    execute(prepare(0x120ED70, 0, 0, 0, 0, stack_args=(header, camera, 0, 0, 0, frame)), 0x120EDCE)
    assert uc.reg_read(UC_X86_REG_R15) == header
    uc.reg_write(UC_X86_REG_R12, input_vecs)
    execute(0x120F036, 0x120F063)
    assert q(UPDATE_JOB + 0xB0) == header

    # Execute the complete original task-payload builder and rep-movsb copy.
    putq(descriptor, 0x1234)
    execute(prepare(0x1211F50, output_handle, frame))
    assert [q(payload + i * 8) for i in range(3)] == [UPDATE_CONTEXT, UPDATE_JOB, frame]

    # Empty collection: execute the full original worker and update function,
    # including both feedback helpers. This tests the receiver, not particle
    # loop contributions or source evaluator helpers.
    putq(UPDATE_CONTEXT + 0x60, group_header)
    putq(frame + 0x425C8, camera)
    putq(UPDATE_JOB + 0xB8, group_header)
    header_cases = []
    previous_records = bytes(uc.mem_read(RECORDS, 512 * 0x40))
    for value in [1., .5, 2.]:
        uc.mem_write(UPDATE_JOB + 0x8C, struct.pack('<fIB3x', value, 9, 0))
        uc.mem_write(UPDATE_JOB + 0x80, struct.pack('<fIB3x', value, 9, 0))
        putf(header + 0x34, -7.)
        execute(prepare(0x1210B50, payload))
        expected = struct.unpack('<f', struct.pack('<f', value - .005))[0]
        assert f(header + 0x34) == expected, (value, f(header + 0x34), expected)
        assert bytes(uc.mem_read(RECORDS, 512 * 0x40)) == previous_records
        header_cases.append(dict(initial_feedback=value, feedback_ratio=0., initial_count=9,
            updated_header_float34=f(header + 0x34), per_slot_records_unchanged=True))
    return dict(passed=True, record_product_cases=record_cases, source_evaluator_cases=evaluator_cases,
        independent_header_update_cases=header_cases,
        original_full_functions_executed=['011A43B0', '01211F50', '00354AF0', '01210B50', '01213570', '01204F00',
            '0035FC40', '0040D270', '005893A0', '00588B00', '00588B60', '003B7A80', '003BA270'],
        original_fragments_executed=['011E9C9F..011E9CAD', '011EA688..011EA728', '011EA891..011EA8BB',
            '011EA827..011EA8BB', '011EA388..011EA3B8', '011EAC7F..011EACB6', '0120ED70..0120EDCE', '0120F036..0120F063'],
        stubs=['security cookie check', 'telemetry B94700', '126FE30 frame consumer pre-call',
            '3192B0 task descriptor lookup', '314920 task submit/future creation (captures original copied payload)',
            '1208990 lookup, unused with empty collection', '120ED70 intercepted only in frame consumer capture case'],
        supplied_inputs=['Both per-slot evaluator results only in product-isolation cases',
            'Synthetic expression resources with no bound parameter providers, original constant opcode34',
            'Scratch allocation result before original alignment',
            'Empty collection, synthetic frame/camera and feedback states'],
        captures=captures, no_game_process=True, no_live_event_capture=True)


def main():
    DEST.mkdir(parents=True, exist_ok=True)
    sections = {name: (rva, (SNAPSHOTS / name).read_bytes()) for name, rva in [
        ('text-1000.bin', 0x1000), ('rdata.bin', 0x1B91000), ('data.bin', 0x1F11000)]}
    result = dict(build='86657.20.08.23.1800.d2_rc',
        source_sections=[dict(file=name, rva=f'{rva:08X}', bytes=len(raw), sha256=sha(raw)) for name, (rva, raw) in sections.items()],
        engine=evidence(sections), native_execution=native_check(sections),
        structures_identical=False,
        conclusion='The prior updateJob+B0/1214277 candidate writes an independent frame header, not the per-slot raster record.',
        confirmed=['Context 2E7ABC0+98 and collection 2E7ABE0+78 alias the same pointer to records 2E80B60',
            '11EA693/11EA71C selects per-slot record; 11EA8B6 writes its float34 from a product of evaluator outputs',
            '11EA388..3B8 aligns a separate allocated header; 11EAC83 publishes it at frame+39C28',
            '11A4424 -> 120ED70 argument5 -> 120F05C writes that header to updateJob 1FD66C0+B0',
            '1211F50/354AF0 builds and copies payload [2E8BBF0,1FD66C0,frame]',
            '1210B50 -> 1213570 argument5/rdi -> 1214277 updates the independent header+34'],
        source_record_formula=dict(time='uint64(instance+28) converted by 35FC40 to float32 / 673200',
            boundary='If instance+28!=-1, 5893A0 reads definition+90: duration+0, expression+8, duration+48, expression+50. For a denominator whose absolute value exceeds the original epsilon, durations are scaled by clamp(instance+48/(duration0+duration48),0,1); the small-denominator branch uses scale 0. It then selects a boundary expression or 1 by elapsed/remaining time. Otherwise boundary factor=1.',
            expression='40D270 returns clamp(1-time/float(instance+0x24),0,1) when duration24>0, else0. 588B00 evaluates definition+50 with this scalar splatted as input0 and any original resource input providers.',
            result='record+34 = boundary factor * first component of definition+50 expression result'),
        unresolved=['Actual instance/definition resource tags and bound input providers for the skill layer',
            'Authored expression values/durations and their live progression',
            'Particle-loop metrics supplying frame feedback ratio', 'Actual skill event/layer dispatch and live value',
            'Pass override, exposure and complete GPU capture'],
        per_slot_record_may_be_called_opacity=False, ready_to_port=False)
    (DEST / 'audit.json').write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(passed=result['native_execution']['passed'],
        record_product_cases=len(result['native_execution']['record_product_cases']),
        independent_header_update_cases=len(result['native_execution']['independent_header_update_cases']),
        source_evaluator_cases=len(result['native_execution']['source_evaluator_cases']),
        total_cases=sum(len(result['native_execution'][key]) for key in ('record_product_cases', 'independent_header_update_cases', 'source_evaluator_cases')),
        fragments=len(result['engine']['fragments']), instruction_assertions=result['engine']['instruction_assertions'],
        structures_identical=False, ready_to_port=False)))


if __name__ == '__main__':
    main()
