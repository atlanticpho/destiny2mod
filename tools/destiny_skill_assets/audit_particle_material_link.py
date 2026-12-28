"""Audit original build-86657 CPU emitter -> material bindings in scratch memory.

Only writes analysis/material_link. Does not import or run any port/export tool.
Unicorn runs preserved original instructions with synthetic inputs; this is not
a live capture of a grenade or evidence that a particular skill selects a layer.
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
DEST = SOURCE / 'analysis/material_link'
SNAPSHOTS = _project_path(ROOT / 'build/native-d2-probe')


def sha(data):
    return hashlib.sha256(data).hexdigest()


def dump(name, value):
    (DEST / name).write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def u32(data, offset):
    return struct.unpack_from('<I', data, offset)[0]


def typed_array(data, offset, stride, class_id):
    count = struct.unpack_from('<Q', data, offset)[0]
    head = offset + 8 + struct.unpack_from('<q', data, offset + 8)[0]
    assert u32(data, head - 4) == 0x80809FBD
    assert struct.unpack_from('<Q', data, head)[0] == count
    assert u32(data, head + 8) == class_id
    assert head + 16 + count * stride <= len(data)
    return [head + 16 + i * stride for i in range(count)]


def evidence(sections):
    text = sections['text-1000.bin'][1]
    ranges = [
        ('cpu_draw_emitter_resolution', 0x11EF590, 0x11EF670),
        ('cpu_draw_bind_calls', 0x11EF701, 0x11EF72D),
        ('emitter_bank5_setup', 0x11F25E5, 0x11F2798),
        ('cpu_generic_extern_copy', 0x11EC200, 0x11EC2CC),
        ('raster_extract_material_inputs', 0x11EBDDF, 0x11EC0F1),
        ('raster_draw_input_copy', 0x12119C0, 0x1211A4B),
        ('extern_push_zero_allocate', 0x125EB90, 0x125EC9C),
        ('extern_pop_restore', 0x125EAB0, 0x125EB83),
        ('material_vm_entry', 0x125C830, 0x125C968),
        ('material_extern_scalar_and_vector_read', 0x125E1DB, 0x125E249),
        ('material_constant_store', 0x125E373, 0x125E398),
        ('cpu_particle_extern_initialization', 0x11EC2D0, 0x11EC600),
        ('other_draw_particle_float77_writer', 0x12130ED, 0x1213105),
        ('pipeline_state_merge', 0x125EE90, 0x125EF33),
        ('blend_bind', 0x122FE10, 0x122FE59),
        ('candidate_update_worker_arguments', 0x1210B50, 0x1210C71),
        ('candidate_update_argument_record', 0x1213570, 0x12136EA),
        ('candidate_update_feedback_write', 0x1214249, 0x121427C),
        ('candidate_feedback_smoother', 0x1204F00, 0x1204FCD),
    ]
    cs = capstone.Cs(capstone.CS_ARCH_X86, capstone.CS_MODE_64)
    cs.detail = True
    records = []
    decoded = {}
    for name, start, end in ranges:
        code = text[start - 0x1000:end - 0x1000]
        instructions = list(cs.disasm(code, start))
        assert sum(i.size for i in instructions) == len(code), name
        decoded.update({i.address: (i.mnemonic, i.op_str) for i in instructions})
        (DEST / f'{name}.bin').write_bytes(code)
        (DEST / f'{name}.asm').write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in instructions), encoding='ascii')
        records.append(dict(name=name, rva=f'{start:08X}', end_exclusive=f'{end:08X}', bytes=len(code), sha256=sha(code)))
    expected = {
        0x11EC213: ('mov', 'edx, 0x19'),
        0x11EC21D: ('mov', 'r9d, dword ptr [rbx + 0x70]'),
        0x11EC26D: ('mov', 'r9d, dword ptr [rdx + 0x1a8]'),
        0x11EC2B1: ('movzx', 'r8d, byte ptr [rax + 0x147]'),
        0x11EC2B9: ('call', '0x187e85c'),
        0x125EBE2: ('mov', 'qword ptr [rcx + rbp*8 + 0x1008], rbx'),
        0x125E223: ('add', 'rcx, qword ptr [rsi + rax*8 + 0x1008]'),
        0x125E1F3: ('movss', 'xmm0, dword ptr [rax + rcx*4]'),
        0x125EE96: ('mov', 'r8d, dword ptr [rdx + 0x20]'),
        0x12130FF: ('mov', 'dword ptr [rbp + 0x134], eax'),
        0x11EBFB8: ('mov', 'qword ptr [rbx + 0x10], rcx'),
        0x11EBFCF: ('call', '0x187e85c'),
        0x11EBFE7: ('mov', 'byte ptr [rbx + 0x3f], al'),
        0x11EC090: ('mov', 'eax, dword ptr [r13 + 0x34]'),
        0x11EC094: ('mov', 'dword ptr [rbx + 0x34], eax'),
        0x1210C4E: ('mov', 'rax, qword ptr [rbx + 0xb0]'),
        0x1210C55: ('mov', 'qword ptr [rsp + 0x20], rax'),
        0x1214277: ('movss', 'dword ptr [rdi + 0x34], xmm6'),
    }
    for addr, value in expected.items():
        assert decoded.get(addr) == value, (hex(addr), decoded.get(addr), value)
    dispatch = text[0x125E938 - 0x1000:0x125E938 - 0x1000 + 85 * 4]
    assert struct.unpack_from('<I', dispatch, 0x3C * 4)[0] == 0x125E1DB
    assert struct.unpack_from('<I', dispatch, 0x3D * 4)[0] == 0x125E213
    assert struct.unpack_from('<I', dispatch, 0x43 * 4)[0] == 0x125E373
    (DEST / 'material_vm_dispatch.bin').write_bytes(dispatch)
    return dict(fragments=records, instruction_assertions=len(expected),
                dispatch=dict(rva='0125E938', sha256=sha(dispatch), entries=85,
                              op_3c='0125E1DB', op_3d='0125E213', op_43='0125E373'))


def samplers_and_states(material, sections):
    db = sqlite3.connect(f'file:{(_project_path(ROOT / "art/guardian_animations/d2_original_20260921/package_index.sqlite3")).as_posix()}?mode=ro', uri=True)
    samplers = []
    for i, offset in enumerate(typed_array(material, 0x308, 16, 0x808073F3)):
        tag = u32(material, offset)
        row = db.execute('select class,type,subtype,size,package from entries where hash=?', (tag,)).fetchone()
        assert row[1:4] == (34, 1, 8)
        payload_tag = row[0]
        payload = (SOURCE / 'raw' / f'{payload_tag:08X}.bin').read_bytes()
        assert len(payload) == 52
        fields = struct.unpack('<4IfII4f2f', payload)
        samplers.append(dict(table_index=i, material_reference_offset=offset, header=f'{tag:08X}',
            payload=f'{payload_tag:08X}', payload_reference_source='package entry reference/class word, not the eight zero header bytes',
            payload_sha256=sha(payload), payload_hex=payload.hex(),
            d3d11_sampler_desc=dict(filter=fields[0], address_u=fields[1], address_v=fields[2], address_w=fields[3],
                mip_lod_bias=fields[4], max_anisotropy=fields[5], comparison_func=fields[6],
                border_color=list(fields[7:11]), min_lod=fields[11], max_lod=fields[12])))
    state = u32(material, 0x20)
    blend_raw = sections['rdata.bin'][1][0x1C4A810 - 0x1B91000 + 8 * 132:0x1C4A810 - 0x1B91000 + 9 * 132]
    values = struct.unpack('<33I', blend_raw)
    assert values[0] == 8
    for target in range(4):
        assert values[1 + target * 8:9 + target * 8] == (1, 2, 6, 1, 2, 6, 1, 15)
    (DEST / 'blend8_source_record.bin').write_bytes(blend_raw)
    return dict(samplers=samplers, raw_material_pipeline_state=f'{state:08X}',
        blend_index_if_no_forced_override=8, blend_table_record=dict(rva=f'{0x1C4A810+8*132:08X}',
            bytes=132,sha256=sha(blend_raw), targets=[dict(enabled=True, src=2, dst=6, op=1,
            src_alpha=2, dst_alpha=6, op_alpha=1, write_mask=15) for _ in range(4)]),
        merge='Each high-bit-set material state byte overrides context+1660; a high-bit-set context+1664 byte then overrides the result. Low seven bits select the state.',
        scope='Material explicitly selects blend8. Actual draw/pass forced override and blend resource creation are not executed by this audit.')


def native_check(sections, material, program):
    uc = Uc(UC_ARCH_X86, UC_MODE_64)
    for name, (address, data) in sections.items():
        uc.mem_map(address, (len(data) + 4095) // 4096 * 4096)
        uc.mem_write(address, data)
    base = 0x10000000
    uc.mem_map(base, 0x200000)
    context, registry, objects = base, base + 0x10000, base + 0x20000
    packet, raw_material = base + 0x30000, base + 0x40000
    emitter, particle_program = objects + 5 * 0x400, objects + 6 * 0x400
    cb, stack, stop = base + 0x50000, base + 0x1EFFF8, base + 0x1F0000
    particle_extern = base + 0x60000
    collection, job, handles, records = base + 0x80000, base + 0x81000, base + 0x82000, base + 0x83000
    holders, geometry, render_data, wrapper = base + 0x84000, base + 0x85000, base + 0x90000, base + 0x91000
    rigid_extern = base + 0xA0000
    uc.mem_write(0x2439C70, struct.pack('<Q', registry))
    uc.mem_write(registry, struct.pack('<Q', registry + 0x100))
    uc.mem_write(registry + 0x108, struct.pack('<Q', objects))
    uc.mem_write(registry + 0x130, struct.pack('<II', 0x400, 0))
    uc.mem_write(packet + 0x70, struct.pack('<I', 5))
    uc.mem_write(emitter + 0x1A8, struct.pack('<I', 6))
    uc.mem_write(particle_program, program)
    uc.mem_write(raw_material, material)
    uc.mem_write(job + 0x30, struct.pack('<Q', collection))
    uc.mem_write(collection + 0x50, struct.pack('<Q', handles))
    uc.mem_write(collection + 0x78, struct.pack('<Q', records))
    uc.mem_write(handles, struct.pack('<I', 5))
    for field, slot in [(0,0), (0x10,8), (0x18,16)]:
        uc.mem_write(collection + field, struct.pack('<Q', holders + slot))
        uc.mem_write(holders + slot, struct.pack('<Q', geometry + slot * 256))
    hooks = []

    def ret():
        sp = uc.reg_read(UC_X86_REG_RSP)
        target = struct.unpack('<Q', uc.mem_read(sp, 8))[0]
        uc.reg_write(UC_X86_REG_RSP, sp + 8)
        uc.reg_write(UC_X86_REG_RIP, target)

    def host_call(machine, address, size, userdata):
        if address == 0x187E85C:
            dst, src, count = [uc.reg_read(r) for r in (UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R8)]
            uc.mem_write(dst, bytes(uc.mem_read(src, count)))
            uc.reg_write(UC_X86_REG_RAX, dst)
            hooks.append(dict(function='memcpy', dst=dst, src=src, bytes=count))
            ret()
        elif address == 0x187E862:
            dst, value, count = [uc.reg_read(r) for r in (UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R8)]
            uc.mem_write(dst, bytes([value & 255]) * count)
            uc.reg_write(UC_X86_REG_RAX, dst)
            hooks.append(dict(function='memset', bytes=count))
            ret()
        elif address == 0x187C480:
            ret()  # Security cookie check does not participate in binding.
        elif address == 0x36BFB0:
            out = uc.reg_read(UC_X86_REG_RDX)
            count = uc.reg_read(UC_X86_REG_R8)
            uc.mem_write(render_data, bytes(0x4000))
            uc.mem_write(out, struct.pack('<QII', render_data, count, 0))
            hooks.append(dict(function='extraction scratch allocator', bytes=count))
            ret()
        elif address == 0x367720:
            out = uc.reg_read(UC_X86_REG_RCX)
            uc.mem_write(out, struct.pack('<16f', 1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1))
            uc.reg_write(UC_X86_REG_RAX, out)
            ret()

    uc.hook_add(UC_HOOK_CODE, host_call)

    def run(start, *args, stack_args=()):
        uc.mem_write(stack, struct.pack('<Q', stop))
        uc.reg_write(UC_X86_REG_RSP, stack)
        for reg, value in zip((UC_X86_REG_RCX, UC_X86_REG_RDX, UC_X86_REG_R8, UC_X86_REG_R9), args):
            uc.reg_write(reg, value)
        for i, value in enumerate(stack_args):
            uc.mem_write(stack + 0x28 + i * 8, struct.pack('<Q', value))
        try:
            uc.emu_start(start, stop, count=250000)
        except Exception as exc:
            raise RuntimeError(f'Native binding execution failed at {uc.reg_read(UC_X86_REG_RIP):08X}') from exc
        assert uc.reg_read(UC_X86_REG_RIP) == stop

    cases = []
    for values, scalar77 in [((.25, .375, 250., -7.), .625), ((.75, .875, 1500., 11.), .3125), ((2., 3., 411.25, 5.), -0.375)]:
        uc.mem_write(context, bytes(0x2000))
        uc.mem_write(context + 0x1000, struct.pack('<I', 0x20))
        emitter_bits = struct.pack('<4f', *values)
        uc.mem_write(emitter, emitter_bits)
        # Header lookup reads +8; its low bits are zero so no header adjustment.
        # The source z field occupies +8. Set resolver mask=0, as above.
        run(0x11EC200, context, packet)
        generic_ptr = struct.unpack('<Q', uc.mem_read(context + 0x1008 + 25 * 8, 8))[0]
        assert generic_ptr == context + 0x20
        assert bytes(uc.mem_read(generic_ptr, 16)) == emitter_bits
        assert bytes(uc.mem_read(generic_ptr + 16, 144)) == bytes(144)
        uc.mem_write(context + 0x1008 + 26 * 8, struct.pack('<Q', particle_extern))
        uc.mem_write(particle_extern + 77 * 4, struct.pack('<f', scalar77))
        uc.mem_write(cb, bytes(0x1000))
        run(0x125C830, context, raw_material + 0x68, cb, base + 0x70000)
        output0 = struct.unpack('<4f', uc.mem_read(cb, 16))
        output96 = struct.unpack('<4f', uc.mem_read(cb + 96 * 16, 16))
        assert output0 == values
        assert output96 == (scalar77,) * 4
        cases.append(dict(emitter_bank5_vec0=list(values), injected_particle_extern_float77=scalar77,
                          material_vs_cb0_vec0=list(output0), material_vs_cb0_vec96=list(output96)))
    assert all(h['src'] == emitter and h['bytes'] == 16 for h in hooks if h['function'] == 'memcpy')
    raster_cases = []
    for slot, (values, scalar77) in zip((0, 3, 7), [((.25, .375, 250., -7.), .625), ((.75, .875, 1500., 11.), .3125), ((2., 3., 411.25, 5.), -0.375)]):
        # The array at collection+78 is indirect. Nonzero slots verify stride.
        uc.mem_write(context, bytes(0x2000))
        uc.mem_write(context + 0x1000, struct.pack('<I', 0x20))
        emitter_bits = struct.pack('<4f', *values)
        uc.mem_write(emitter, emitter_bits)
        uc.mem_write(job + 0x0C, struct.pack('<h', slot))
        uc.mem_write(handles + slot * 4, struct.pack('<I', 5))
        uc.mem_write(records + slot * 0x40 + 0x34, struct.pack('<f', scalar77))
        run(0x11EBDDF, 0, wrapper, job, base + 0xB0000)
        assert struct.unpack('<Q', uc.mem_read(wrapper + 0x10, 8))[0] == render_data
        assert struct.unpack('<Q', uc.mem_read(render_data + 0x10, 8))[0] == render_data + 0x50
        assert bytes(uc.mem_read(render_data + 0x50, 16)) == emitter_bits
        assert bytes(uc.mem_read(render_data + 0x3F, 1)) == b'\x10'
        assert struct.unpack('<f', uc.mem_read(render_data + 0x34, 4))[0] == scalar77
        run(0x125EB90, context, 25, 0xA0)
        generic_ptr = uc.reg_read(UC_X86_REG_RAX)
        run(0x125EB90, context, 26, 0x160)
        particle_ptr = uc.reg_read(UC_X86_REG_RAX)
        run(0x12119C0, 0, render_data, 0, context, stack_args=(0, generic_ptr, particle_ptr, rigid_extern))
        assert bytes(uc.mem_read(generic_ptr, 16)) == emitter_bits
        # Execute the two aligned source instructions in raster draw setup.
        uc.reg_write(UC_X86_REG_R12, render_data)
        uc.reg_write(UC_X86_REG_RBP, particle_ptr)
        uc.emu_start(0x12130FA, 0x1213105, count=2)
        assert struct.unpack('<f', uc.mem_read(particle_ptr + 0x134, 4))[0] == scalar77
        uc.mem_write(cb, bytes(0x1000))
        run(0x125C830, context, raw_material + 0x68, cb, base + 0x70000)
        output0 = struct.unpack('<4f', uc.mem_read(cb, 16))
        output96 = struct.unpack('<4f', uc.mem_read(cb + 96 * 16, 16))
        assert output0 == values and output96 == (scalar77,) * 4
        raster_cases.append(dict(slot=slot, emitter_vec0=list(values), extracted_record_float34=scalar77,
            raster_generic_vec0=list(output0), raster_particle_float77=output96[0]))
    return dict(cases=cases, raster_chain_cases=raster_cases, passed=True,
        original_functions_executed=['011EC200', '011EBDDF', '012119C0', '0125EB90', '0125C830'],
        original_aligned_fragments_executed=['012130FA..01213105'],
        stubs=['CRT memcpy', 'CRT memset', 'security cookie check', 'extraction scratch allocator', 'transform-to-matrix helper (identity synthetic transform)'],
        meaning='Proves original pointer/copy/TFX computation under controlled synthetic inputs, including distinct x/y/z/w. Does not capture a live skill, opacity provider, exposure, or actual pass selection.',
        scope='Original source instructions executed in independent scratch memory; no game process started or modified')


def main():
    DEST.mkdir(parents=True, exist_ok=True)
    sections = {name: (rva, (SNAPSHOTS / name).read_bytes()) for name, rva in [
        ('text-1000.bin', 0x1000), ('rdata.bin', 0x1B91000), ('data.bin', 0x1F11000)]}
    material = (SOURCE / 'raw/80FC6A18.bin').read_bytes()
    program = (SOURCE / 'raw/80BFB10F.bin').read_bytes()
    assert program[0x147] == 16
    assert bytes(material[o] for o in typed_array(material, 0x68, 1, 0x80800009)).hex() == '3d190043003c1a4d4360'
    result = dict(build='86657.20.08.23.1800.d2_rc',
        source_sections=[dict(file=name, rva=f'{rva:08X}', bytes=len(data), sha256=sha(data)) for name, (rva, data) in sections.items()],
        material=dict(tag='80FC6A18', sha256=sha(material)), program=dict(tag='80BFB10F', sha256=sha(program), generic_copy_bytes=program[0x147]),
        engine=evidence(sections), samplers_and_states=samplers_and_states(material, sections),
        native_execution=native_check(sections, material, program),
        confirmed_pointer_flow=['VM bank5 points to emitter state', 'CPU draw packet+70 resolves the emitter state',
            '11EC200 resolves emitterState+1A8 program and memcpy to allocated extern25 with byte count program+147',
            '125EB90 publishes buffer at renderContext+1008+25*8',
            'material opcode3D reads that pointer; vec4[0] is stored by opcode43 in cb0[0]',
            'Raster extract builder 11EBDDF also memcpy(emitterState, program+147 bytes) into renderData+50; renderData+10 points there',
            '12119C0 copies renderData+10 to allocated extern25 before raster material binding',
            '250..1500 stage1 bank5[0].z therefore has a source-derived path to cb0[0].z',
            'record = *(collection+0x78)+slot*0x40; record+0x34 -> renderData+0x34 -> extern26+0x134 -> material scalar77 -> VS cb0[96]'],
        candidate_upstream_writer=dict(scope='Static candidate only; job+B0 has not been proven identical to *(collection+78)+slot*40',
            path=['1210C4E/C55 passes *(job+0xB0) as argument5 to 1213570',
                '12135DF receives argument5 in rdi',
                '1214255 calls 1204F00 using updateContext+0x8C feedback state',
                '1214277 stores that return value at rdi+0x34'],
            helper='1204F00 smooths a supplied ratio around 1 with a dead band, asymmetric changes and output clamp 0..2.5; this is not a resource spline'),
        unresolved=['Actual grenade event/layer selection', 'CPU draw applicability/visibility in a live original grenade',
            'Extracted collection record+34 upstream writer, meaning and live value for extern26[77]', 'cb8/cb13 scopes and live exposure',
            'Render pass forced override at context+1664', 'Full sampler/blend object creation and live GPU binding capture'],
        ready_to_port=False)
    dump('audit.json', result)
    print(json.dumps(dict(passed=result['native_execution']['passed'], direct_cases=len(result['native_execution']['cases']),
        raster_cases=len(result['native_execution']['raster_chain_cases']), total_cases=len(result['native_execution']['cases'])+len(result['native_execution']['raster_chain_cases']),
        engine_fragments=len(result['engine']['fragments']), sampler_payloads=len(result['samplers_and_states']['samplers']), ready_to_port=False)))


if __name__ == '__main__':
    main()
