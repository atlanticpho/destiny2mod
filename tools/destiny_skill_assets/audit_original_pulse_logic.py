"""Analyze build-86657 source references and CPU emitter consumers only.

Writes exclusively art/abilities/d2_pulse_86657/analysis. Never invokes a runtime
exporter, modifies Minecraft sources, builds a JAR, or launches the game.
The inventory includes candidate/shared branches, NOT a verified grenade layer set.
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

sys.path.insert(0, str(_project_path(Path(__file__).resolve().parents[2] / 'build/mobility-python')))
import capstone
from grenade_vfx import ROOT, DEFAULT_OUT, OUT, array, sequence, u32
from export_native_shockwave import curves  # Pure parser; export() is never called.

SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
DEST = SOURCE / 'analysis'


def digest(data):
    return hashlib.sha256(data).hexdigest()


def raw_path(tag):
    for folder in (SOURCE, OUT, DEFAULT_OUT):
        path = folder / 'raw' / f'{tag}.bin'
        if path.exists():
            return path
    raise FileNotFoundError(tag)


def raw(tag):
    return raw_path(tag).read_bytes()


def save(name, data):
    (DEST / name).write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def engine_evidence():
    snapshots = _project_path(ROOT / 'build/native-d2-probe')
    text = (snapshots / 'text-1000.bin').read_bytes()
    rdata = (snapshots / 'rdata.bin').read_bytes()
    prior = json.loads((OUT / 'engine_86657/provenance.json').read_text())
    # Anchor the section mapping to an independently preserved prior extract.
    for item in prior['functions']:
        start = item['rva'] - 0x1000
        assert digest(text[start:start + item['bytes']]) == item['sha256'], item['name']
    ranges = [
        ('emitter_banks_and_stage1', 0x11F25E5, 0x11F2798),
        ('emitter_init_stage0_burst', 0x120E357, 0x120E4D2),
        ('emitter_normalized_time', 0x1210A40, 0x1210A99),
        ('spawn_rate_accumulator', 0x11E1760, 0x11E18FE),
        ('spawn_capacity_consumer', 0x11E0DC0, 0x11E0E98),
        ('distance_emission_guard', 0x11E0EA0, 0x11E104F),
        ('birth_stages_and_generated_vectors', 0x11E7E00, 0x11E7F8B),
        ('birth_initial_state', 0x11EF140, 0x11EF1C3),
        ('position_shape_selector', 0x11E13F0, 0x11E1745),
        ('position_sphere_radius', 0x11E46D0, 0x11E4751),
        ('random_direction', 0x11ECA10, 0x11ECB2C),
        ('velocity_selector', 0x11E1050, 0x11E11E4),
        ('particle_update_banks', 0x11E48D3, 0x11E4A3E),
        ('particle_age_to_stage4', 0x11E4BF0, 0x11E4CE4),
        ('birth_count_storage', 0x1212A5D, 0x1212A82),
    ]
    cs = capstone.Cs(capstone.CS_ARCH_X86, capstone.CS_MODE_64)
    cs.detail = True
    folder = DEST / 'engine_86657'
    folder.mkdir(exist_ok=True)
    records, constants, instructions = [], {}, {}
    for name, start, end in ranges:
        data = text[start - 0x1000:end - 0x1000]
        decoded = list(cs.disasm(data, start))
        assert sum(i.size for i in decoded) == len(data), name
        instructions.update({i.address: (i.mnemonic, i.op_str) for i in decoded})
        (folder / f'{name}.bin').write_bytes(data)
        (folder / f'{name}.asm').write_text(''.join(
            f'{i.address:08X} {i.mnemonic} {i.op_str}\n' for i in decoded), encoding='ascii')
        records.append(dict(name=name, rva=f'{start:08X}', end_exclusive=f'{end:08X}',
                            bytes=len(data), sha256=digest(data)))
        for ins in decoded:
            for operand in ins.operands:
                if operand.type != capstone.x86.X86_OP_MEM or operand.mem.base != capstone.x86.X86_REG_RIP:
                    continue
                addr = ins.address + ins.size + operand.mem.disp
                if 0x1B91000 <= addr <= 0x1B91000 + len(rdata) - 16:
                    constants[f'{addr:08X}'] = rdata[addr-0x1B91000:addr-0x1B91000+16].hex()
    expected = {
        0x11E17EE: ('movsx', 'rax, word ptr [rax + 0x14]'),
        0x11E1803: ('mulss', 'xmm1, dword ptr [rax + rcx*4]'),
        0x11E1837: ('movsx', 'rax, word ptr [rax + 0x22]'),
        0x120E482: ('movsx', 'rax, word ptr [rax + 0x20]'),
        0x11E143C: ('movsx', 'rcx, byte ptr [rax + 0x115]'),
        0x11E1081: ('movsx', 'ecx, byte ptr [rax + 0x116]'),
        0x11E4C24: ('movsx', 'rax, word ptr [rdx + 0xa]'),
        0x11E4C88: ('divss', 'xmm1, xmm0'),
    }
    for addr, instruction in expected.items():
        assert instructions[addr] == instruction, (hex(addr), instructions.get(addr))
    jump = text[0x11E1748-0x1000:0x11E1760-0x1000]
    assert struct.unpack_from('<I', jump, 2*4)[0] == 0x11E153F
    (folder / 'position_shape_jump_table.bin').write_bytes(jump)
    result = dict(build='86657.20.08.23.1800.d2_rc',
        snapshot_origin='Previously captured loaded local game sections; no live capture in this audit',
        original_executable_sha256_recorded_at_capture=prior['executable_sha256'],
        sections=[dict(file='build/native-d2-probe/text-1000.bin', rva='00001000', sha256=digest(text)),
                  dict(file='build/native-d2-probe/rdata.bin', rva='01B91000', sha256=digest(rdata))],
        fragments=records, rdata_constants_bits=constants,
        shape_jump_table=dict(rva='011E1748', sha256=digest(jump), targets=[f'{x:08X}' for x in struct.unpack('<6I', jump)]),
        consumer_instruction_assertions=len(expected), full_runtime_dispatch_verified=False)
    save('engine_evidence.json', result)
    return result


def material_record(tag):
    b = raw(tag)
    stages = {}
    for name, shader, textures, expr, const, sampler in [
        ('vs', 0x48, 0x50, 0x68, 0x98, 0x88),
        ('ps', 0x2C8, 0x2D0, 0x2E8, 0x318, 0x308),
    ]:
        stages[name] = dict(shader=f'{u32(b,shader):08X}', shader_offset=shader,
            textures=[dict(slot=u32(b,o), tag=f'{u32(b,o+4):08X}', reference_offset=o+4)
                      for o in array(b,textures,8,0x80807211)],
            expression_hex=bytes(b[o] for o in array(b,expr,1,0x80800009)).hex(),
            constants=[dict(index=i, offset=o, bits=b[o:o+16].hex())
                       for i,o in enumerate(array(b,const,16,0x80800090))],
            samplers=[dict(index=i, reference_offset=o, tag=f'{u32(b,o):08X}', raw_record=b[o:o+16].hex())
                      for i,o in enumerate(array(b,sampler,16,0x808073F3))])
    return dict(tag=tag, sha256=digest(b), stages=stages)


def candidate_inventory(db):
    sequences, materials, particles, programs, missing = [], {}, {}, {}, set()
    for path in sorted((SOURCE / 'raw').glob('*.bin')):
        entry = db.execute('SELECT class FROM entries WHERE hash=?', (int(path.stem,16),)).fetchone()
        if entry != (0x80809C36,):
            continue
        graph = sequence(path.stem, path.read_bytes(), {})
        if graph is None:
            continue
        sequences.append(graph)
        for node in graph['flow'] + graph['work']:
            for p in node['particle_systems']:
                if p['empty'] or p['tag'] in particles:
                    continue
                tag = p['tag']
                try:
                    b = raw(tag)
                except FileNotFoundError:
                    missing.add(tag)
                    continue
                assert db.execute('SELECT class FROM entries WHERE hash=?',(int(tag,16),)).fetchone() == (0x80806E28,)
                rec = dict(tag=tag, sha256=digest(b), fields={})
                for offset,role in [(0,'program'),(4,'compute_04'),(8,'compute_08'),(16,'compute_10'),(20,'material'),(24,'layout')]:
                    rec['fields'][role] = dict(offset=offset, tag=f'{u32(b,offset):08X}')
                particles[tag] = rec
                program = rec['fields']['program']['tag']
                if program not in programs:
                    try:
                        pb = raw(program)
                        assert db.execute('SELECT class FROM entries WHERE hash=?',(int(program,16),)).fetchone() == (0x80806E2C,)
                        defaults = [list(struct.unpack_from('<4f',pb,o)) for o in array(pb,8,16,0x80800090)]
                        flat = [v for row in defaults for v in row]
                        semantics = {}
                        for offset,role in [(0x14,'rate'),(0x20,'burst'),(0x22,'capacity'),(0x1A,'shape_parameter'),(0x1E,'speed')]:
                            bank,scalar=struct.unpack_from('<BB',pb,0x80+offset)
                            semantics[role]=dict(descriptor_offset=offset,bank=bank,scalar_index=scalar,
                                default=flat[scalar] if bank==6 and scalar<len(flat) else None)
                        programs[program]=dict(tag=program,sha256=digest(pb),defaults=defaults,
                            semantic_defaults=semantics,stage_byte_counts=list(struct.unpack_from('<8H',pb,0x70)),
                            position_selector=pb[0x115],velocity_selector=pb[0x116],
                            note='Static defaults only. Per-program writes, flags and branch reachability require analysis.')
                    except FileNotFoundError:
                        missing.add(program)
                material = rec['fields']['material']['tag']
                if material in ('00000000','FFFFFFFF') or material in materials:
                    continue
                try:
                    materials[material] = material_record(material)
                except FileNotFoundError:
                    missing.add(material)
    result = dict(scope='Extracted candidate sequences only; includes shared/unrelated branches',
        skill_dispatch_verified=False, sequences=sequences, particles=particles, programs=programs, materials=materials,
        missing_extracted_dependencies=sorted(missing))
    save('candidate_reference_inventory.json', result)
    return result


def route_evidence(db):
    source=json.loads((SOURCE/'center_bolts_route_audit.json').read_text())
    for edge in source['edges']:
        b=raw(edge['source'])
        assert digest(b)==edge['source_sha256']
        assert u32(b,edge['offset'])==int(edge['target'],16)
        if edge['kind']=='typed_entity_resource':
            assert db.execute('SELECT class FROM entries WHERE hash=?',(int(edge['source'],16),)).fetchone()==(0x80809C0F,)
            count=u32(b,16)
            start=24+struct.unpack_from('<q',b,24)[0]+16
            assert edge['offset'] in range(start,start+count*12,12)
    g=sequence('80F2F014',raw('80F2F014'),{})
    assert g['work'][2]['particle_systems'][0]['tag']=='80F2F00E'
    assert g['sha256']==source['sequence_sha256']
    save('candidate_skill_route.json',dict(edges=source['edges'],work=g['work'][2],
        stored_reference_bytes_revalidated=True,skill_dispatch_verified=False,
        visual_role_verified=False,blocking_edges=[e for e in source['edges'] if e['kind']=='untyped_word_candidate']))


def focused_program():
    b = raw('80BFB10F')
    defaults = [dict(offset=o, bits=b[o:o+16].hex(), values=list(struct.unpack_from('<4f',b,o)))
                for o in array(b,8,16,0x80800090)]
    scalars = [v for row in defaults for v in row['values']]
    descriptors = []
    for offset in range(0,0x6E,2):
        bank,scalar = struct.unpack_from('<BB',b,0x80+offset)
        descriptors.append(dict(offset=offset, program_offset=0x80+offset, bank=bank,
            scalar_index=scalar, register=scalar//4, lane='xyzw'[scalar%4], sentinel=bank==255,
            source_default=scalars[scalar] if bank==6 else None))
    def semantic(offset, bank, scalar, expected):
        item = descriptors[offset//2]
        assert (item['bank'],item['scalar_index']) == (bank,scalar)
        if bank == 6:
            assert abs(item['source_default']-expected)<1e-6
        return item
    roles = {}
    for name,offset,bank,scalar,value in [
        ('rate_per_time_unit',0x14,6,18,20),('initial_burst',0x20,6,17,15),
        ('capacity',0x22,6,16,20),('shape_radius',0x1A,6,15,.25),
        ('speed',0x1E,6,11,.1),('emitter_normalized_age',4,5,1,None),
        ('lifetime',0x0A,0,2,None),('particle_age_accumulator',0x54,0,0,None),
        ('particle_age_shader_input',0,1,15,None),
    ]:
        roles[name] = semantic(offset,bank,scalar,value)
    assert b[0x115:0x117] == b'\x02\x03'
    constants,writes,code = curves(b)
    counts = list(struct.unpack_from('<8H',b,0x70))
    assert counts == [0,16,142,48,53,0,25,0] and sum(counts)==len(code)
    stages, offset = [],0
    for index,count in enumerate(counts):
        stages.append(dict(index=index, offset=offset, bytes=count,
                           writes=[w for w in writes if offset<=w['offset']<offset+count]))
        offset += count
    assert b[0x80+0x62] == 255  # No distance-based emission on the traced path.
    result = dict(program='80BFB10F',sha256=digest(b),default_array_bank=6,
        defaults=defaults,semantic_descriptors=descriptors,consumer_confirmed_roles=roles,
        shape_selector=dict(offset=0x115,value=b[0x115],branch_rva='011E153F'),
        direction_selector=dict(offset=0x116,value=b[0x116],branch_rva='011E10B0'),
        bytecode_sha256=digest(code),bytecode_hex=code.hex(),constants=constants,stages=stages,
        birth_order=[6,2,'native position and velocity generation',3,'native transform'],
        local_birth_position='normalize(vec3(2*u3-1,2*u2-1,2*u1-1)) * max(radius,0.001) * axisScale',
        local_birth_velocity='normalize(local_birth_position) * speed',
        random='uint32 LCG 1664525*s+1013904223; high16 * floatBits(0x37800080)',
        distribution='Normalized cube samples: NOT a uniform sphere sampler',
        source_seed_and_world_transform_verified=False,
        emitter_bank5_to_material_extern25_checked_in_this_audit=False,
        supplemental_material_audit='material_link/audit.json',
        original_skill_trigger_verified=False)
    assert tuple(scalars[:3])==(1,1,1)
    save('80BFB10F_emitter_logic.json',result)
    return result


def textures(db):
    material=material_record('80FC6A18')
    ps=material['stages']['ps']; vs=material['stages']['vs']
    assert [t['tag'] for t in ps['textures']]==['80C70B91','80C23FC1','80C23C13','80C70BA6']
    assert ps['expression_hex']=='4c0049214c0149223d19004300'
    assert vs['expression_hex']=='3d190043003c1a4d4360'
    for item in ps['textures']:
        tag=item['tag'];h=raw(tag)
        fmt=u32(h,4);_,width,height,depth,layers=struct.unpack_from('<5H',h,12)
        entry=db.execute('SELECT class FROM entries WHERE hash=?',(int(tag,16),)).fetchone()[0]
        large=u32(h,0x24); payload=entry if large in (0,0xffffffff) else large
        data=raw(f'{payload:08X}')
        dds=(SOURCE/'textures'/f'{tag}.dds').read_bytes()
        assert dds[:4]==b'DDS ' and dds[148:]==data
        assert struct.unpack_from('<I',dds,128)[0]==fmt
        item.update(width=width,height=height,depth=depth,layers=layers,dxgi=fmt,
                    payload_tag=f'{payload:08X}',payload_sha256=digest(data),dds_sha256=digest(dds))
    for stage in material['stages'].values():
        tag=stage['shader'];dxbc=(SOURCE/'shaders'/f'{tag}.dxbc').read_bytes()
        payload=db.execute('SELECT class FROM entries WHERE hash=?',(int(tag,16),)).fetchone()[0]
        assert dxbc==raw(f'{payload:08X}') and dxbc[:4]==b'DXBC'
        stage['dxbc_sha256']=digest(dxbc)
    for index,expected in [(77,(1,.25,0,0)),(78,(1,.25,0,0)),(81,(4,0,0,0))]:
        assert struct.unpack('<4f',bytes.fromhex(ps['constants'][index]['bits']))==expected
    material['atlas_selection']='floor(4 * per_birth_random); no time-based frame advance found in this layer'
    material['sampler_description_checked_in_this_audit']=False
    material['emitter_extern_pointer_checked_in_this_audit']=False
    material['supplemental_material_audit']='material_link/audit.json'
    save('80FC6A18_texture_logic.json',material)


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    db=sqlite3.connect(f'file:{(DEFAULT_OUT/"package_index.sqlite3").as_posix()}?mode=ro',uri=True)
    engine=engine_evidence()
    program=focused_program()
    textures(db)
    route_evidence(db)
    inventory=candidate_inventory(db)
    summary=dict(mode='source analysis only',runtime_files_written=False,
        scope='Baseline resource audit; current combined evidence is in research_status.json',
        sequence_count=len(inventory['sequences']),particle_count=len(inventory['particles']),
        material_count=len(inventory['materials']),program_count=len(inventory['programs']),
        missing_dependencies=len(inventory['missing_extracted_dependencies']),
        engine_fragments=len(engine['fragments']),
        native_default_rate=program['consumer_confirmed_roles']['rate_per_time_unit']['source_default'],
        native_initial_burst=15,native_capacity=20,
        original_skill_dispatch_verified=False,ready_to_port=False)
    save('summary.json',summary)
    print(json.dumps(summary,ensure_ascii=False,indent=2))


if __name__=='__main__':
    main()
