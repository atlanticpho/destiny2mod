"""Bounded build86657 source audit of 80BC3136 definition+68 entity reference.

Only writes analysis/skill_entity_reference; no game or MOD changes.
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

DEST = _project_path(ROOT / 'art/abilities/d2_pulse_86657/analysis/skill_entity_reference')
RAW = _project_path(ROOT / 'art/guardian_animations/d2_original_20260921/raw')
LOAD_BASE = 0x7FF651B20000


def sha(b): return hashlib.sha256(b).hexdigest()
def u32(b, o): return struct.unpack_from('<I', b, o)[0]
def q(b, o): return struct.unpack_from('<q', b, o)[0]


def source_resources():
    dbpath = _project_path(ROOT / 'art/guardian_animations/d2_original_20260921/package_index.sqlite3')
    db = sqlite3.connect(f'file:{dbpath.as_posix()}?mode=ro', uri=True)
    def item(tag):
        path = RAW / f'{tag}.bin'; b = path.read_bytes()
        row = db.execute('SELECT class,size,package FROM entries WHERE hash=?', (int(tag, 16),)).fetchone()
        assert len(b) == row[1] == u32(b, 0)
        return b, dict(tag=tag, file=str(path.relative_to(ROOT)), bytes=len(b), sha256=sha(b),
                       package_class=f'{row[0]:08X}', package=row[2])
    source, src = item('80BC3136')
    root_i, root_d = 16 + q(source, 16), 24 + q(source, 24)
    assert (root_i, root_d) == (0x80, 0x1340)
    assert (u32(source, root_i - 4), u32(source, root_i + 4)) == (0x80804369, 0x80804368)
    assert (u32(source, root_d - 4), u32(source, root_d + 4)) == (0x80804368, 0x80804369)
    instance, definition, field = 0xB60, 0x1970, 0x19D8
    assert u32(source, field) == 0x80B80DC5 and field == definition + 0x68
    assert q(source, instance + 8) == definition and q(source, definition + 8) == instance
    assert u32(source, instance) == u32(source, definition) == 0x80BC3136
    assert u32(source, instance + 4) == 0x808044DF and u32(source, definition + 4) == 0x8080436D
    assert u32(source, instance - 4) == u32(source, definition - 4) == 0
    src.update(root_instance_offset=root_i, root_definition_offset=root_d,
               root_instance_allocation_marker='80804369', root_instance_header_type='80804368',
               root_definition_allocation_marker='80804368', root_definition_header_type='80804369',
               embedded_instance_offset=instance, embedded_instance_header_type='808044DF',
               embedded_instance_preceding_word='00000000',
               embedded_definition_offset=definition, embedded_definition_header_type='8080436D',
               embedded_definition_preceding_word='00000000',
               embedded_preceding_word_is_registered_allocation_marker=False,
               reference_offset=field, reference_delta=0x68, target='80B80DC5',
               reciprocal_instance_definition_offsets_verified=True)
    entity, target = item('80B80DC5')
    assert target['package_class'] == '80809C0F'
    count = q(entity, 16); head = 24 + q(entity, 24)
    assert count == 15 and q(entity, head) == count
    assert u32(entity, head - 4) == 0x80809FBD and u32(entity, head + 8) == 0x80809C04
    components = []
    # The original lookup reaches its first match in the fourth array entry.
    for index in range(4):
        offset = head + 16 + index * 12
        tag = f'{u32(entity, offset):08X}'
        b, rec = item(tag)
        i, d = 16 + q(b, 16), 24 + q(b, 24)
        rec.update(array_index=index, reference_offset=offset, instance_offset=i, definition_offset=d,
                   definition_allocation_marker=f'{u32(b,d-4):08X}', definition_header_type=f'{u32(b,d+4):08X}',
                   instance_allocation_marker=f'{u32(b,i-4):08X}', instance_header_type=f'{u32(b,i+4):08X}')
        components.append(rec)
    assert components[3]['tag'] == '80BC3146' and components[3]['reference_offset'] == 0xE4
    assert components[3]['definition_allocation_marker'] == '8080388F'
    component_bytes = (_project_path(ROOT / components[3]['file'])).read_bytes()
    component_definition = components[3]['definition_offset']
    components[3]['subsequent_read_fields'] = [dict(definition_delta=rel, file_offset=component_definition + rel,
        raw_bits=component_bytes[component_definition + rel:component_definition + rel + 4].hex(),
        float_value=struct.unpack_from('<f', component_bytes, component_definition + rel)[0],
        official_semantic_name_verified=False) for rel in (0x88, 0xD8)]
    target.update(resource_count=count, resource_array_header=head, checked_prefix_components=components)
    db.close()
    return dict(source=src, target_entity=target, lookup_component_type='8080388F', selected_resource='80BC3146')


def evidence(sections):
    code, rdata, data = (sections[k][1] for k in ('text-1000.bin', 'rdata.bin', 'data.bin'))
    cs = capstone.Cs(capstone.CS_ARCH_X86, capstone.CS_MODE_64)
    fragments, decoded = [], {}
    for name, a, z in [
        ('registered_callback_and_consumer_call', 0xD29750, 0xD29832),
        ('definition68_consumer', 0xD150A0, 0xD1528F),
        ('entity_resource_type_lookup', 0x55A0E0, 0x55A16B),
        ('entity_array_reference_read', 0x9EB640, 0x9EB648),
        ('resource_definition_marker_type_test', 0xA40560, 0xA405C5),
        ('unresolved_creation_candidate_entry', 0xD283D0, 0xD283EB),
        ('registered_complex_callback_entry', 0xD25060, 0xD25065),
    ]:
        raw = code[a - 0x1000:z - 0x1000]; ins = list(cs.disasm(raw, a))
        assert sum(i.size for i in ins) == len(raw), name
        decoded.update({i.address: (i.mnemonic, i.op_str) for i in ins})
        (DEST / f'{name}.bin').write_bytes(raw)
        (DEST / f'{name}.asm').write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in ins), encoding='ascii')
        fragments.append(dict(name=name, rva=f'{a:08X}', end_exclusive=f'{z:08X}', bytes=len(raw), sha256=sha(raw)))
    expected = {
        0xD2978C: ('call', '0xd150a0'),
        0xD150B0: ('mov', 'rcx, qword ptr [rcx + 8]'),
        0xD15102: ('mov', 'ecx, dword ptr [rcx + rax + 0x68]'),
        0xD15162: ('cmp', 'byte ptr [r8 + rax + 0x40], bl'),
        0xD15170: ('mov', 'ecx, dword ptr [r8 + rax + 0x50]'),
        0xD151C9: ('call', '0x55a0e0'),
        0x55A137: ('call', '0xa40560'),
        0xA405B8: ('mov', 'ecx, dword ptr [rax + r8 + 0x14]'),
    }
    for a, ins in expected.items(): assert decoded.get(a) == ins, (hex(a), decoded.get(a), ins)
    data_fragments = []
    def take(name, section, a, n):
        origin, b = sections[section]; raw = b[a - origin:a - origin + n]
        assert len(raw) == n
        (DEST / f'{name}.bin').write_bytes(raw)
        data_fragments.append(dict(name=name, section=section, rva=f'{a:08X}', bytes=n, sha256=sha(raw)))
        return raw
    types = []
    for cls, pointer, descriptor in [(0x80804368, 0x208A5F0, 0x3272590),
                                      (0x80804369, 0x208A5E0, 0x3272570),
                                      (0x8080436D, 0x208A590, 0x32724D0),
                                      (0x808044DF, 0x2088B50, 0x326EB10)]:
        p = take(f'type_{cls:08X}_pointer', 'data.bin', pointer, 16)
        d = take(f'type_{cls:08X}_descriptor', 'data.bin', descriptor, 32)
        assert struct.unpack_from('<Q', p)[0] - LOAD_BASE == descriptor
        assert struct.unpack_from('<Q', d, 24)[0] - LOAD_BASE == pointer
        assert u32(p, 8) == u32(d, 0) == cls
        types.append(dict(type=f'{cls:08X}', pointer_rva=f'{pointer:08X}', descriptor_rva=f'{descriptor:08X}', reciprocal=True))
    registration = take('definition_type_callback_registration', 'data.bin', 0x32805E8, 24)
    assert struct.unpack_from('<Q', registration, 8)[0] - LOAD_BASE == 0x1CF8E90
    assert u32(registration, 0) == 0x8080436D and q(registration, 16) == 40
    callback_raw = take('definition_type_callback_table', 'rdata.bin', 0x1CF8E90, 40 * 16)
    callbacks = [dict(index=i, callback_rva=f'{struct.unpack_from("<Q",callback_raw,i*16)[0]-LOAD_BASE:08X}',
                      key=f'{u32(callback_raw,i*16+8):08X}', flags=f'{u32(callback_raw,i*16+12):08X}') for i in range(40)]
    assert callbacks[18]['callback_rva'] == '00D29750'
    lookup = take('lookup_requested_type_pointer', 'data.bin', 0x2092A20, 16)
    lookup_descriptor = struct.unpack_from('<Q', lookup)[0] - LOAD_BASE
    desc = take('lookup_requested_type_descriptor', 'data.bin', lookup_descriptor, 32)
    assert lookup_descriptor == 0x328B610 and u32(desc, 0) == 0x8080388F
    return dict(fragments=fragments, data_fragments=data_fragments, instruction_assertions=len(expected),
                loaded_image_base=f'{LOAD_BASE:016X}', registered_types=types,
                callback_registration_rva='032805E8', callbacks=callbacks, consumer_callback_index=18,
                consumer_callback_key='3088896A', consumer_callback_event_name_verified=False,
                lookup_type_global_rva='02092A20', lookup_type_descriptor_rva='0328B610', lookup_type='8080388F')


def native_check(sections, resources):
    uc = Uc(UC_ARCH_X86, UC_MODE_64)
    for address, raw in sections.values():
        uc.mem_map(address, (len(raw) + 4095) // 4096 * 4096); uc.mem_write(address, raw)
    base = 0x10000000; uc.mem_map(base, 0x800000)
    source, target, alternate, override = base, base + 0x10000, base + 0x20000, base + 0x30000
    registry, pools = base + 0x70000, base + 0x80000
    stack = base + 0x7EFFF8
    def putq(a, v): uc.mem_write(a, struct.pack('<Q', v & 0xFFFFFFFFFFFFFFFF))
    def puti(a, v): uc.mem_write(a, struct.pack('<I', v & 0xFFFFFFFF))
    def getq(a): return struct.unpack('<Q', uc.mem_read(a, 8))[0]
    def ret():
        sp = uc.reg_read(UC_X86_REG_RSP)
        uc.reg_write(UC_X86_REG_RIP, getq(sp)); uc.reg_write(UC_X86_REG_RSP, sp + 8)
    def bind(handle, pointer):
        signed = struct.unpack('<i', struct.pack('<I', handle))[0] >> 13
        pool_index = (((signed & 0xFFFFFFFF) | 0xFFC0000) >> 18) & (signed & 0xFFFF)
        pool = pools + pool_index * 64
        putq(pool + 8, pointer - (handle & 0x1FFF))
        puti(pool + 0x30, 1); puti(pool + 0x34, 0)
    putq(0x2439C70, registry); putq(registry, pools)
    # Normalize only the snapshot's absolute metadata pointer for RVA execution.
    putq(0x2092A20, 0x328B610)
    source_bytes = (_project_path(ROOT / resources['source']['file'])).read_bytes()
    target_bytes = (_project_path(ROOT / resources['target_entity']['file'])).read_bytes()
    uc.mem_write(source, source_bytes); uc.mem_write(target, target_bytes); uc.mem_write(alternate, target_bytes)
    bind(0x80BC3136, source); bind(0x80B80DC5, target); bind(0x2000, override); bind(0x4000, alternate)
    instance = source + 0xB60
    predicate_types = {int(c['tag'], 16): int(c['definition_allocation_marker'], 16)
                       for c in resources['target_entity']['checked_prefix_components']}
    active = [{}]
    def hook(machine, a, size, userdata):
        if a == 0xD151CE: uc.emu_stop(); return
        if a == 0xD15106: active[0]['definition68_raw_reference'] = uc.reg_read(UC_X86_REG_RCX)
        if a == 0xD15175: active[0]['selected_reference_after_override'] = uc.reg_read(UC_X86_REG_RCX)
        if a == 0x55A0E0:
            active[0]['entity_pointer_at_lookup'] = uc.reg_read(UC_X86_REG_RDX)
            active[0]['requested_type'] = f'{uc.reg_read(UC_X86_REG_R8):08X}'
            active[0]['lookup_output_pointer'] = uc.reg_read(UC_X86_REG_RCX)
        if a == 0xA40560:
            handle, requested = uc.reg_read(UC_X86_REG_RCX), uc.reg_read(UC_X86_REG_RDX)
            matched = predicate_types[handle] == requested
            active[0].setdefault('type_predicate_checks', []).append(dict(resource_tag=f'{handle:08X}',
                raw_definition_allocation_marker=f'{predicate_types[handle]:08X}', requested_type=f'{requested:08X}', matched=matched))
            uc.reg_write(UC_X86_REG_RAX, int(matched)); ret()
    uc.hook_add(UC_HOOK_CODE, hook)
    cases = []
    for label, enabled, count, expected in [('no_override', None, 0, 0x80B80DC5),
                                           ('override_disabled', 0, 1, 0x80B80DC5),
                                           ('override_empty', 1, 0, 0x80B80DC5),
                                           ('override_active', 1, 1, 0x4000)]:
        active[0] = dict(label=label, supplied_override_enabled=enabled, supplied_override_count=count)
        puti(instance + 0x1A0, 0xFFFFFFFF if enabled is None else 0x2000)
        putq(instance + 0x1A8, 0)
        uc.mem_write(override + 0x40, bytes([enabled or 0])); puti(override + 0x48, count); puti(override + 0x50, 0x4000)
        uc.mem_write(stack - 0x10000, bytes(0x10000)); putq(stack, base + 0x7F0000)
        uc.reg_write(UC_X86_REG_RSP, stack); uc.reg_write(UC_X86_REG_RCX, instance)
        uc.emu_start(0xD150A0, 0xD151CE, count=100000)
        assert uc.reg_read(UC_X86_REG_RIP) == 0xD151CE
        observed = active[0]
        observed['returned_resource_tag'] = f'{struct.unpack("<I",uc.mem_read(observed["lookup_output_pointer"],4))[0]:08X}'
        assert observed['definition68_raw_reference'] == 0x80B80DC5
        assert observed['selected_reference_after_override'] == expected
        assert observed['entity_pointer_at_lookup'] == (alternate if expected == 0x4000 else target)
        assert observed['requested_type'] == '8080388F' and observed['returned_resource_tag'] == '80BC3146'
        assert len(observed['type_predicate_checks']) == 4
        cases.append(observed)
    return dict(passed=True, cases=cases, original_fragments_executed=['00D150A0..00D151CE', '0055A0E0', '009EB640'],
                stubs=['A40560 type predicate replaced by exact equality against four source-verified definition allocation markers; original inheritance/type registry not executed'],
                supplied_environment=['Synthetic handle pools bind original numeric source/entity hashes; no original loader hash-to-handle proof',
                    'Synthetic alternate entity handle0x4000 bound to a copy of target raw entity',
                    'instance+1A0/+1A8 and override object+40/+48/+50 supplied for four branch cases',
                    '2092A20 absolute snapshot pointer normalized to descriptor RVA328B610 for RVA execution'],
                stop_boundary='D151CE, immediately after component lookup; later parameter math and entity creation not executed',
                original_loader_executed=False, original_type_inheritance_executed=False,
                entity_creation_executed=False, live_skill_event_verified=False)


def main():
    DEST.mkdir(parents=True, exist_ok=True)
    sections = {n: (a, (_project_path(ROOT / 'build/native-d2-probe' / n)).read_bytes()) for n, a in [
        ('text-1000.bin', 0x1000), ('rdata.bin', 0x1B91000), ('data.bin', 0x1F11000)]}
    resources = source_resources()
    result = dict(schema_version=1, build='86657.20.08.23.1800.d2_rc',
        analysis_script_sha256=sha(_project_path(Path(__file__)).read_bytes()),
        source_sections=[dict(file=n, rva=f'{a:08X}', bytes=len(b), sha256=sha(b)) for n,(a,b) in sections.items()],
        resources=resources, engine=evidence(sections), native_execution=native_check(sections, resources),
        definition68_consumer_verified=True, source_entity_component_query_verified=True,
        original_inheritance_first_match_selection_verified=False,
        field_may_be_named_spawn_entity=False, original_skill_dispatch_verified=False, ready_to_port=False,
        unresolved=['Callback key3088896A actual event name and event delivery',
                    'Original resource owner hash to valid runtime handle conversion',
                    'Live values and producer of instance+1A0/+1A8 override',
                    'Full creation path; candidate D283D0 jumps to RVA4804F5A, registered D25060 to7E2A85B; both captured in second text section but not covered/executed in this three-section audit',
                    'Actual skill selects which component resource/sequence and when'])
    (DEST / 'audit.json').write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(passed=True, controlled_cases=len(result['native_execution']['cases']),
        code_fragments=len(result['engine']['fragments']), data_fragments=len(result['engine']['data_fragments']),
        instruction_assertions=result['engine']['instruction_assertions'], definition68_consumer_verified=True, entity_creation_verified=False)))


if __name__ == '__main__': main()
