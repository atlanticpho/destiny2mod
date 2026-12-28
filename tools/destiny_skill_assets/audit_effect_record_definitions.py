"""Build-86657 sequence instance/definition audit; source-only controlled execution.

Writes only analysis/record_definitions. No game, MOD exporter, or src mutation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import sqlite3
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'build/mobility-python')))
import capstone
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
from unicorn.x86_const import *

SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
DEST = SOURCE / 'analysis/record_definitions'
LOAD_BASE = 0x7FF651B20000


def sha(b):
    return hashlib.sha256(b).hexdigest()


def u32(b, o):
    return struct.unpack_from('<I', b, o)[0]


def q(b, o):
    return struct.unpack_from('<q', b, o)[0]


def typed_array(b, field, stride, element_class):
    count = q(b, field)
    if count == 0:
        return []
    head = field + 8 + q(b, field + 8)
    assert 0 < count < 100000 and head + 16 + count * stride <= len(b)
    assert u32(b, head - 4) == 0x80809FBD
    assert q(b, head) == count and u32(b, head + 8) == element_class
    return list(range(head + 16, head + 16 + count * stride, stride))


def parse_expression(b, offset):
    code_offsets = typed_array(b, offset, 1, 0x80800009)
    constant_offsets = typed_array(b, offset + 16, 16, 0x80800090)
    bindings = q(b, offset + 48)
    assert bindings == 0  # Both focused authored nodes have no external providers.
    return dict(offset=offset, bytecode=bytes(b[o] for o in code_offsets).hex(),
                constant_offsets=constant_offsets,
                constants=[list(struct.unpack_from('<4f', b, o)) for o in constant_offsets],
                bound_provider_count=bindings, bound_provider_relative_pointer=q(b, offset + 56),
                block_sha256=sha(b[offset:offset + 64]))


def parse_resources():
    dbpath = _project_path(ROOT / 'art/guardian_animations/d2_original_20260921/package_index.sqlite3')
    db = sqlite3.connect(f'file:{dbpath.as_posix()}?mode=ro', uri=True)
    result = []
    for tag, expected_particle in [('80F2F014', '80F2F00E'), ('80BC051A', '80FC707E')]:
        path = SOURCE / 'raw' / f'{tag}.bin'
        b = path.read_bytes()
        row = db.execute('SELECT class,size,package FROM entries WHERE hash=?', (int(tag, 16),)).fetchone()
        assert row[0] == 0x80809C36 and row[1] == len(b) == u32(b, 0)
        root_instance, root_definition = 16 + q(b, 16), 24 + q(b, 24)
        assert u32(b, root_instance - 4) == 0x808084D7
        assert u32(b, root_instance) == u32(b, root_definition) == int(tag, 16)
        assert u32(b, root_instance + 4) == u32(b, root_definition - 4) == 0x808084E9
        assert u32(b, root_definition + 4) == 0x808084D7
        assert q(b, root_instance + 8) == root_definition and q(b, root_definition + 8) == root_instance
        instance_rows = typed_array(b, root_instance + 0xB0, 48, 0x808093E5)
        definition_rows = typed_array(b, root_definition + 0x168, 24, 0x808093E6)
        index = 2
        irow, drow = instance_rows[index], definition_rows[index]
        assert (u32(b, irow), u32(b, irow + 4)) == (int(tag, 16), 0x808093E6)
        assert (u32(b, drow), u32(b, drow + 4)) == (int(tag, 16), 0x808093E5)
        instance_field = irow + 32
        native_field = root_instance + 0xB8 + q(b, root_instance + 0xB8) + (index + 1) * 48
        assert instance_field == native_field
        instance = instance_field + q(b, instance_field)
        definition = q(b, instance + 8)
        assert drow + 16 + q(b, drow + 16) == definition
        assert q(b, definition + 8) == instance
        assert u32(b, instance) == u32(b, definition) == int(tag, 16)
        assert u32(b, instance + 4) == u32(b, definition - 4) == 0x80806CC6
        assert u32(b, definition + 4) == u32(b, instance - 4) == 0x80806CC5
        particles = typed_array(b, definition + 0x40, 24, 0x80806CC8)
        assert len(particles) == 1 and u32(b, particles[0] + 16) == int(expected_particle, 16)
        expressions = {name: parse_expression(b, definition + offset)
                       for name, offset in [('main', 0x50), ('end_boundary', 0x98), ('start_boundary', 0xE0)]}
        for expr in expressions.values():
            assert expr['bytecode'] == '34003e00' and expr['constants'] == [[1., 1., 1., 1.]]
        durations = [struct.unpack_from('<f', b, definition + o)[0] for o in (0x90, 0xD8)]
        assert durations == [0., 0.] and b[definition + 0x30] == 4
        result.append(dict(tag=tag, file=str(path.relative_to(ROOT)), sha256=sha(b), bytes=len(b),
                           package_class=f'{row[0]:08X}', package=row[2], work_index=index,
                           root_instance_offset=root_instance, root_instance_allocation_marker='808084D7',
                           root_instance_header_type='808084E9',
                           root_definition_offset=root_definition, root_definition_allocation_marker='808084E9',
                           root_definition_header_type='808084D7',
                           instance_row_offset=irow, native_instance_pointer_field=instance_field,
                           instance_offset=instance, instance_header_type='80806CC6', instance_allocation_marker='80806CC5',
                           definition_row_offset=drow, definition_offset=definition,
                           definition_header_type='80806CC5', definition_allocation_marker='80806CC6',
                           reciprocal_instance_definition_offsets_verified=True,
                           particle_reference_offset=particles[0] + 16, particle_tag=expected_particle,
                           callback_kind=4, authored_duration28=struct.unpack_from('<f', b, definition + 0x28)[0],
                           boundary_durations=durations, expressions=expressions))
    db.close()
    return result


def evidence(sections):
    b = sections['text-1000.bin'][1]
    cs = capstone.Cs(capstone.CS_ARCH_X86, capstone.CS_MODE_64)
    ranges = [
        ('producer_boundary_constant_load', 0x11EA5F7, 0x11EA60A),
        ('producer_instance_lookup_and_evaluation', 0x11EA767, 0x11EA8BB),
        ('work_definition_accessor', 0x589020, 0x589041),
        ('work_instance_accessor', 0x589050, 0x589074),
        ('generic_kind_callback_selection', 0x58749E, 0x587548),
        ('generic_kind_start_callback', 0x5875A7, 0x58767A),
        ('particle_sequence_callback', 0x11E6340, 0x11E6447),
        ('particle_resource_spawn_forwarding', 0x1212AF0, 0x1212E7A),
        ('spawn_entry_arguments', 0x12065D0, 0x1206628),
        ('spawn_initializer_forwarding', 0x1206C87, 0x1206D3E),
        ('particle_work_identity_initializer', 0x11E83A0, 0x11E8445),
        ('boundary_evaluator', 0x5893A0, 0x5894FB),
        ('main_input_normalization', 0x40D270, 0x40D2E2),
        ('expression_scalar_wrapper', 0x588B00, 0x588B58),
        ('expression_bound_provider_resolution', 0x588B60, 0x588CA8),
    ]
    fragments, decoded = [], {}
    for name, a, z in ranges:
        raw = b[a - 0x1000:z - 0x1000]
        ins = list(cs.disasm(raw, a))
        assert sum(i.size for i in ins) == len(raw), name
        decoded.update({i.address: (i.mnemonic, i.op_str) for i in ins})
        (DEST / f'{name}.bin').write_bytes(raw)
        (DEST / f'{name}.asm').write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in ins), encoding='ascii')
        fragments.append(dict(name=name, rva=f'{a:08X}', end_exclusive=f'{z:08X}', bytes=len(raw), sha256=sha(raw)))
    expected = {
        0x11EA602: ('movss', 'xmm7, dword ptr [rip + 0x9b8576]'),
        0x11EA775: ('mov', 'rax, qword ptr [rip + 0x124f4f4]'),
        0x11EA7BC: ('movsx', 'rax, word ptr [rdi + 0x44]'),
        0x11EA7C9: ('mov', 'rcx, qword ptr [r8 + 0xb8]'),
        0x11EA7F1: ('mov', 'edx, dword ptr [rsi]'),
        0x11EA832: ('mov', 'rax, qword ptr [rsi + 8]'),
        0x11EA851: ('add', 'rcx, 0x90'),
        0x11EA882: ('add', 'r8, 0x50'),
        0x11EA86A: ('movaps', 'xmm6, xmm7'),
        0x11E840E: ('mov', 'dword ptr [rcx + 0x48], r8d'),
        0x11E841A: ('mov', 'word ptr [rcx + 0x44], ax'),
        0x1212BA1: ('mov', 'edi, dword ptr [r13 + 0x24]'),
        0x1212CAC: ('mov', 'dword ptr [rsp + 0x20], eax'),
        0x1206D39: ('call', '0x11e83a0'),
        0x589415: ('xorps', 'xmm1, xmm1'),
    }
    for address, instruction in expected.items():
        assert decoded.get(address) == instruction, (hex(address), decoded.get(address), instruction)
    data = sections['data.bin'][1]
    data_fragments = []
    def take_data(name, a, n):
        raw = data[a - 0x1F11000:a - 0x1F11000 + n]
        assert len(raw) == n
        (DEST / f'{name}.bin').write_bytes(raw)
        data_fragments.append(dict(name=name, rva=f'{a:08X}', bytes=n, sha256=sha(raw)))
        return raw
    types = []
    for cls, pointer, descriptor in [(0x808084D7, 0x1F8BAF8, 0x27CD8C0),
                                      (0x808084E9, 0x1F93860, 0x27E1AC0),
                                      (0x80806CC6, 0x206A428, 0x3243130),
                                      (0x80806CC5, 0x206A438, 0x3243150)]:
        p = take_data(f'type_{cls:08X}_pointer', pointer, 16)
        d = take_data(f'type_{cls:08X}_descriptor', descriptor, 32)
        assert struct.unpack_from('<Q', p)[0] - LOAD_BASE == descriptor
        assert struct.unpack_from('<Q', d, 24)[0] - LOAD_BASE == pointer
        assert u32(p, 8) == u32(d, 0) == cls
        types.append(dict(class_id=f'{cls:08X}', pointer_rva=f'{pointer:08X}', descriptor_rva=f'{descriptor:08X}', reciprocal=True))
    table = 0x2744AF0
    slot = take_data('sequence_kind4_callbacks', table + 4 * 96, 96)
    callback = struct.unpack_from('<Q', slot, 8)[0] - LOAD_BASE
    assert callback == 0x11E6340
    constant_rva = 0x11EA602 + 8 + 0x9B8576
    rdata = sections['rdata.bin'][1]
    constant = rdata[constant_rva - 0x1B91000:constant_rva - 0x1B91000 + 4]
    assert constant_rva == 0x1BA2B80 and constant == struct.pack('<f', 1.)
    (DEST / 'sentinel_boundary_constant.bin').write_bytes(constant)
    data_fragments.append(dict(name='sentinel_boundary_constant', section='rdata.bin',
                               rva=f'{constant_rva:08X}', bytes=4, sha256=sha(constant)))
    return dict(fragments=fragments, data_fragments=data_fragments, instruction_assertions=len(expected),
                loaded_image_base=f'{LOAD_BASE:016X}', registered_types=types,
                callback_table_rva=f'{table:08X}', callback_kind=4, start_callback_rva=f'{callback:08X}',
                sentinel_boundary_constant=dict(load_rva='011EA602', constant_rva=f'{constant_rva:08X}',
                                                value=1., inherited_by_sentinel_at_rva='011EA86A'))


def native_check(sections, resources):
    uc = Uc(UC_ARCH_X86, UC_MODE_64)
    for address, raw in sections.values():
        uc.mem_map(address, (len(raw) + 4095) // 4096 * 4096)
        uc.mem_write(address, raw)
    base = 0x10000000
    uc.mem_map(base, 0x400000)
    resource, entity, record = base, base + 0x10000, base + 0x20000
    registry, pools = base + 0x30000, base + 0x40000
    locals_base, stack, stop = base + 0x100000, base + 0x3EFFF8, base + 0x3F0000
    iterator, output_handle = base + 0x60000, base + 0x70000
    def putq(a, v): uc.mem_write(a, struct.pack('<Q', v & 0xFFFFFFFFFFFFFFFF))
    def putf(a, v): uc.mem_write(a, struct.pack('<f', v))
    def getq(a): return struct.unpack('<Q', uc.mem_read(a, 8))[0]
    def getf(a): return struct.unpack('<f', uc.mem_read(a, 4))[0]
    def regf(r): return struct.unpack('<f', struct.pack('<I', uc.reg_read(r) & 0xFFFFFFFF))[0]
    active, end, mode = [{}], [0], ['evaluate']
    def ret():
        sp = uc.reg_read(UC_X86_REG_RSP)
        uc.reg_write(UC_X86_REG_RIP, getq(sp))
        uc.reg_write(UC_X86_REG_RSP, sp + 8)
    def hook(machine, a, size, userdata):
        if a == end[0]: uc.emu_stop(); return
        if a == 0x187C480: ret(); return
        if mode[0] == 'forward' and a == 0x121C4A0:
            uc.reg_write(UC_X86_REG_RAX, 0); ret(); return
        if mode[0] == 'forward' and a == 0x12065D0:
            active[0]['spawn_particle_handle'] = uc.reg_read(UC_X86_REG_RCX)
            active[0]['spawn_context_handle'] = uc.reg_read(UC_X86_REG_R8)
            active[0]['spawn_work_index'] = getq(uc.reg_read(UC_X86_REG_RSP) + 0x28) & 0xFFFFFFFF
            uc.reg_write(UC_X86_REG_RAX, 1); ret(); return
        if mode[0] != 'evaluate': return
        if a == 0x11EA7F1: active[0]['instance_pointer'] = uc.reg_read(UC_X86_REG_RSI)
        if a == 0x11EA832: active[0]['resource_pointer'] = uc.reg_read(UC_X86_REG_RDI)
        if a == 0x11EA845: active[0]['converted_time'] = regf(UC_X86_REG_XMM0)
        if a == 0x11EA860: active[0]['boundary_pointer'] = uc.reg_read(UC_X86_REG_RCX)
        if a == 0x589415: active[0]['small_denominator_branch_executed'] = True
        if a == 0x58940E: active[0]['duration_sum_division_executed'] = True
        if a == 0x11EA86A: active[0]['sentinel_inherited_xmm7'] = regf(UC_X86_REG_XMM7)
        if a == 0x11EA86D: active[0]['boundary_weight'] = regf(UC_X86_REG_XMM6)
        if a == 0x11EA875: active[0]['normalized_main_input'] = regf(UC_X86_REG_XMM0)
        if a == 0x11EA88C: active[0]['main_expression_pointer'] = uc.reg_read(UC_X86_REG_R8)
        if a == 0x588B60: active[0].setdefault('expression_blocks_executed', []).append(uc.reg_read(UC_X86_REG_R8) - resource)
        if a == 0x11EA8A5: active[0]['main_result_x'] = getf(uc.reg_read(UC_X86_REG_RAX))
    uc.hook_add(UC_HOOK_CODE, hook)
    def execute(start, finish=stop):
        end[0] = finish
        uc.emu_start(start, finish, count=1000000)
        assert uc.reg_read(UC_X86_REG_RIP) == finish, hex(uc.reg_read(UC_X86_REG_RIP))
    def prepare(*args, stack_args=()):
        uc.mem_write(stack - 0x10000, bytes(0x10000))
        putq(stack, stop)
        uc.reg_write(UC_X86_REG_RSP, stack)
        for reg, value in zip((UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R8, UC_X86_REG_R9), args): uc.reg_write(reg, value)
        for i, v in enumerate(stack_args): putq(stack + 0x28 + i * 8, v)
    putq(0x2439C70, registry); putq(registry, pools)
    # Two synthetic pools bind the original owner to its blob and context handle
    # 0x2000 to the in-blob root instance. This is not the original loader.
    putq(pools + 8, resource)
    uc.mem_write(pools + 0x30, struct.pack('<Ii', 1, 0))
    cases, forwarding = [], []
    for item in resources:
        raw = (_project_path(ROOT / item['file'])).read_bytes()
        root, inst, definition = (item[k] for k in ('root_instance_offset', 'instance_offset', 'definition_offset'))
        context = resource + root
        putq(pools + 64 + 8, context)
        uc.mem_write(pools + 64 + 0x30, struct.pack('<Ii', 1, 0))
        for label, ticks, duration24, time48 in [
            ('raw_zero_state', 0, 0., 0.),
            ('start', 0, item['authored_duration28'], item['authored_duration28']),
            ('middle', int(item['authored_duration28'] * 673200 / 2), item['authored_duration28'], item['authored_duration28']),
            ('end', int(item['authored_duration28'] * 673200), item['authored_duration28'], item['authored_duration28']),
            ('past_end', int(item['authored_duration28'] * 673200 * 2), item['authored_duration28'], item['authored_duration28']),
            ('sentinel', -1, item['authored_duration28'], item['authored_duration28']),
        ]:
            uc.mem_write(resource, raw)
            # Explicit handle substitution; definition offsets and expressions unchanged.
            uc.mem_write(resource + inst, struct.pack('<I', 0))
            putq(resource + inst + 0x28, ticks)
            putf(resource + inst + 0x24, duration24); putf(resource + inst + 0x48, time48)
            uc.mem_write(entity + 0x44, struct.pack('<h2xI', 2, 0x2000))
            active[0] = dict(tag=item['tag'], label=label, supplied_ticks28=ticks,
                             supplied_duration24=duration24, supplied_time48=time48,
                             small_denominator_branch_executed=False, duration_sum_division_executed=False)
            prepare()
            putq(stack + 0x48, entity); putq(locals_base + 0x50, record)
            uc.reg_write(UC_X86_REG_RDI, entity); uc.reg_write(UC_X86_REG_RSI, 0)
            uc.reg_write(UC_X86_REG_RBP, locals_base)
            # Execute the real upstream constant load before the isolated lookup
            # fragment; do not silently supply XMM7=1 to the sentinel branch.
            execute(0x11EA602, 0x11EA60A)
            execute(0x11EA767, 0x11EA8BB)
            observed = active[0]
            observed['stored_record_float34'] = getf(record + 0x34)
            assert observed['instance_pointer'] == resource + inst
            assert observed['resource_pointer'] == resource
            assert observed['main_expression_pointer'] == resource + definition + 0x50
            assert observed['stored_record_float34'] == observed['boundary_weight'] == observed['main_result_x'] == 1.
            assert observed['duration_sum_division_executed'] is False
            assert observed['small_denominator_branch_executed'] is (ticks != -1)
            if ticks != -1: assert observed['boundary_pointer'] == resource + definition + 0x90
            observed['boundary_factor_source'] = 'original_5893A0_evaluator' if ticks != -1 else 'sentinel_inherits_original_11EA602_xmm7_constant'
            if ticks == -1: assert observed['sentinel_inherited_xmm7'] == 1.
            cases.append(observed)
        # Run the real resource-list forwarding function; intercept the particle
        # allocator/creator to capture identity arguments without creating particles.
        uc.mem_write(resource, raw)
        uc.mem_write(context + 0x24, struct.pack('<I', 0x2000))
        mode[0] = 'forward'; active[0] = dict(tag=item['tag'])
        prepare(resource + definition, context, 2, stack_args=(output_handle,))
        uc.reg_write(UC_X86_REG_XMM3, 0)
        execute(0x1212AF0)
        assert active[0]['spawn_context_handle'] == 0x2000 and active[0]['spawn_work_index'] == 2
        assert active[0]['spawn_particle_handle'] == int(item['particle_tag'], 16)
        # Original initializer prefix writes the exact pair consumed by 11EA767.
        prepare(entity, 0, 0x2000, 0, stack_args=(2, 0, 0))
        execute(0x11E83A0, 0x11E8445)
        assert struct.unpack('<h', uc.mem_read(entity + 0x44, 2))[0] == 2
        assert struct.unpack('<I', uc.mem_read(entity + 0x48, 4))[0] == 0x2000
        active[0]['initializer_identity_pair_verified'] = True
        forwarding.append(active[0]); mode[0] = 'evaluate'
    return dict(passed=True, raw_resource_evaluator_cases=cases, resource_forwarding_cases=forwarding,
                original_code_executed=['011EA602..011EA60A', '011EA767..011EA8BB', '005893A0', '0040D270', '00588B00',
                                        '00588B60', '003B7A80', '003BA270', '01212AF0', '011E83A0..011E8445'],
                stubs=['187C480 security cookie check', '121C4A0 emitter-handle validation returns false only in forwarding cases',
                       '12065D0 particle creator returns true and captures arguments only in forwarding cases'],
                supplied_environment=['Synthetic handle registry/pools; owner hash in focused node instance replaced by handle0',
                                      'Synthetic entityWork+44/+48 identity and record destination',
                                      'Controlled instance+24/+28/+48 states; raw definition offsets, expression code/constants/bindings unchanged',
                                      'XMM7 inherited from separately executed original 11EA602 load of rdata1BA2B80=1; full upstream slot loop not executed',
                                      'Root context+24 assigned handle0x2000 for resource forwarding'],
                original_loader_executed=False, actual_skill_dispatch_verified=False, live_capture=False)


def main():
    DEST.mkdir(parents=True, exist_ok=True)
    sections = {name: (rva, (_project_path(ROOT / 'build/native-d2-probe' / name)).read_bytes()) for name, rva in [
        ('text-1000.bin', 0x1000), ('rdata.bin', 0x1B91000), ('data.bin', 0x1F11000)]}
    resources = parse_resources()
    result = dict(schema_version=1, build='86657.20.08.23.1800.d2_rc',
                  source_sections=[dict(file=name, rva=f'{rva:08X}', bytes=len(raw), sha256=sha(raw)) for name, (rva, raw) in sections.items()],
                  resources=resources, engine=evidence(sections), native_execution=native_check(sections, resources),
                  source_definition_binding_verified=True, actual_skill_dispatch_verified=False,
                  original_loader_hash_to_handle_verified=False, live_time_progression_verified=False,
                  record_may_be_officially_named_opacity=False, ready_to_port=False,
                  unresolved=['Actual skill/event selection of the two candidate sequence resources',
                              'Original resource-loader owner hash to live handle conversion/allocation',
                              'Actual instance+24/+28/+48 state progression and lifetime dispatch',
                              'Pass overrides, exposure, complete GPU/raster capture'])
    (DEST / 'audit.json').write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(passed=True, resources=len(resources), evaluator_cases=len(result['native_execution']['raw_resource_evaluator_cases']),
                          forwarding_cases=len(result['native_execution']['resource_forwarding_cases']),
                          code_fragments=len(result['engine']['fragments']), data_fragments=len(result['engine']['data_fragments']),
                          instruction_assertions=result['engine']['instruction_assertions'], ready_to_port=False)))


if __name__ == '__main__':
    main()
