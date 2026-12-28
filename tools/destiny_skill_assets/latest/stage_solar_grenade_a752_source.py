"""Preserve the exact A752 terminal feedback resource graph; never execute it.

Current compiler schemas and native row consumers distinguish feedback records
from particles. Inline curve bytecode is retained without borrowing the particle
or material VM instruction namespace. Runtime admission remains closed.
"""
from __future__ import annotations
import argparse
from pathlib import Path
import sqlite3
import struct
import prepare_solar_grenade_field_owner as base
import trace_solar_grenade_geometry_upload as trace
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields

SOURCE = Path('E:/A2/solar_grenade_a752_20261013_run1/raw')
DIRECT = Path('E:/A2/solar_grenade_a752_dependencies_20261013_run1/raw')
MORE = Path('E:/A2/solar_grenade_a752_audio_more_20261013_run1/raw')
FEEDBACK = Path('E:/A2/solar_grenade_a752_animation_20261013_run1/raw')
SCHEMAS = ['80803F70','80803F71','8080211C','8080211E','808097A2','808097A4','808097A5','808097A6',
    '80809A81','80808453','80808451','80808452','808031DE','80803004','80803005',
    '8080300C','808031D8','80803014','808031C2','80803010','8080300F',
    '808031D3','808031C7','80802FF7','80809080','808095CB']


def array_contract(data, offset, stride, expected_type):
    rows = base.array(data, offset, stride)
    if not rows:
        return dict(field_offset=offset, count=0, empty_authored_array=True,
                    header=None, type=None, stride=stride, rows=[])
    header = offset+8+struct.unpack_from('<q', data, offset+8)[0]
    assert base.u32(data, header-4) == 0x80809FB8
    assert base.u32(data, header+8) == expected_type
    assert struct.unpack_from('<Q', data, header)[0] == len(rows)
    return dict(field_offset=offset, header=header, type=f'{expected_type:08X}', stride=stride, rows=rows)


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    if a.out.exists(): raise FileExistsError('Fresh A752 evidence required')
    a.out.mkdir(parents=True)
    native = trace.CurrentNativeIndex(trace.IMAGE, trace.IMAGE_SHA)
    schemas = CurrentSchemaIndex(native)
    declarations = {}
    for tag in SCHEMAS:
        row = schemas.schema(tag); row['declarations'] = declared_fields(schemas, row)
        declarations[tag] = row
    data = base.raw(SOURCE/'80A5A752.bin')
    assert base.resource(data, 24) == (0x80803F70,224)
    assert base.u32(data,132) == 0x80C3A810 and base.u32(data,576) == 0x80C3A713
    # 3F71 is inline and empty in this source. The feedback reference belongs to
    # the separately declared 211C field at body+C0 and its typed211E array.
    assert data[224+272:224+288] == bytes(16)
    reference_array=array_contract(data,224+0xC0+0x20,24,0x8080211E)
    assert reference_array['rows']==[720]
    assert 720+16==736
    h64 = f'{struct.unpack_from("<Q",data,736)[0]:016X}'
    database = sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    resolution = database.execute('select hash32,class,package,record_offset from hash64 where hash64=?',(h64,)).fetchall()
    assert {(x[0],x[1])for x in resolution} == {(0x80C3A44C,0x808031DE)}
    effect = base.raw(MORE/'80C3A44C.bin')
    array = array_contract(effect,8,36,0x80803005)
    assert len(array['rows']) == 2
    rows = []
    for i,at in enumerate(array['rows']):
        slots = {str(off):f'{base.u32(effect,at+off):08X}' for off in (4,8,12,16,20,28)}
        assert effect[at] == i and effect[at+1] == 2
        assert slots == {'4':'80C3A447','8':['80C3A448','80C3A44B'][i],
            '12':['80C3A449','80C3A4E1'][i],'16':'FFFFFFFF','20':'80C3A44A','28':'FFFFFFFF'}
        rows.append(dict(offset=at, mode_byte=effect[at], flags_byte=effect[at+1],
            raw_bytes=effect[at:at+36].hex(), slots=slots))
    feedback = []
    for tag,schema in [('80C3A447','808031D8'),('80C3A448','808031C2'),('80C3A449','808031D3'),
                       ('80C3A44A','808031C7'),('80C3A44B','808031C2'),('80C3A4E1','808031D3')]:
        path = FEEDBACK/(tag+'.bin'); metadata = base.read(path.with_suffix('.json'))
        assert metadata['metadata']['Reference']['Hash32'] == int(schema,16)
        assert metadata['sha256'].lower() == base.ref(path)['sha256']
        feedback.append(dict(tag=tag,schema=schema,source=base.ref(path)))
    # Exact fields with known declaration structure, not a guessed opcode VM.
    curve_buffers = []
    declared_curve_slots = {'80C3A44C':[40,88], '80C3A448':[24,104], '80C3A44B':[24,104],
                            '80C3A449':[16,72,128,184], '80C3A4E1':[16,72,128,184], '80C3A44A':[24],
                            # Builtin3014 has no named declarations but owns
                            # eighteen9080 curves. NativeA05330 andA059E0 use
                            # six0xA0-spaced triples; no fields is not no data.
                            '80C3A447':[0x18,0x48,0x80,0xB8,0xE8,0x120,0x158,0x188,0x1C0,
                                        0x200,0x230,0x268,0x2A0,0x2D0,0x308,0x340,0x370,0x3A8]}
    for tag, offsets in declared_curve_slots.items():
        source = MORE/(tag+'.bin') if tag=='80C3A44C' else FEEDBACK/(tag+'.bin')
        blob = base.raw(source)
        for at in offsets:
            code = array_contract(blob,at,1,0x80800009)
            floats = array_contract(blob,at+16,16,0x80800090)
            curve_buffers.append(dict(resource=tag, offset=at,
                bytecode=[blob[x]for x in code['rows']], bytecode_array=code,
                constants_raw_u32=[list(struct.unpack_from('<4I',blob,x))for x in floats['rows']],
                constant_array=floats, raw_header=blob[at:at+48].hex(),
                opcode_namespace_closed=False, bytecode_executed=False))
    target = Path(base.wp(a.out/'assets/destiny2mod/native_skills/vfx/solar_grenade_terminal_feedback_source'))
    target.mkdir(parents=True)
    copied = []
    files=[SOURCE/'80A5A752.bin', DIRECT/'80C3A810.bin',DIRECT/'80C3A713.bin',MORE/'80C3A44C.bin']
    files += [FEEDBACK/(r['tag']+'.bin')for r in feedback]
    for source in files:
        dest=target/source.name;dest.write_bytes(base.raw(source))
        assert base.ref(dest)['sha256']==base.ref(source)['sha256']
        copied.append(dict(original=base.ref(source),staged=base.ref(dest)))
    checks={0x191B2A0:'imul rcx, rcx, 0x24',0x191C346:'call 0x140580080',
        0x191C4F5:'call 0x140a03060',0x191C6CD:'call 0x140e89c10',0x191CC0C:'call 0x1409ffd00'}
    for rva,expected in checks.items():
        ins=next(native.md.disasm(native.image[rva:rva+15],trace.BASE+rva))
        assert ins.mnemonic+' '+ins.op_str==expected
    contract=dict(schema=1,item=2216698406,source_version='245048.26.10.05.2202.v500_live.main',
        source_image=base.ref(trace.IMAGE),compiler_declarations=declarations,
        terminal_component=base.ref(SOURCE/'80A5A752.bin'), body_schema='80803F70',body_offset=224,
        source_feedback_activation=base.ref('E:/A2/solar_a752_dispatch_contract_20261013_run4/a752_dispatch_contract.json'),
        source_feedback_curve_namespace_and_clocks=base.ref('E:/A2/solar_a752_feedback_curves_20261013_run2/feedback_curves_contract.json'),
        declared_3F71=dict(body_offset=272,file_offset=496,raw_bytes=data[496:512].hex(),
            authored_inline_zero=True,feedback_reference=False),
        declared_211C_reference=dict(body_field_offset=0xC0,inline_file_offset=416,
            reference_array=reference_array,reference_file_offset=728,hash64_file_offset=736,
            hash64=h64,target='80C3A44C',schema='808031DE',
            exact_hash64_resolution_rows=resolution),
        feedback_array=array, feedback_rows=rows, feedback_resources=feedback,
        inline_curve_buffers=curve_buffers, exact_copies=copied,
        row_consumers={'4':'191C4F5 -> A03060', '8':'191CC0C -> 9FFD00',
            '12':'191C346 -> 580080', '20':'191C6CD -> E89C10'},
        current_native_instruction_checks={f'{k:08X}':v for k,v in checks.items()},
        remaining=['Source receiver predicate and same-tick aggregation are preserved by phase-owner run4; port binding remains gated',
            'Original33 feedback ASTs/clock/scales now pinned to separate feedback VM; actual engine/scene bridge remains gated',
            '97A2 event-name/member tables and 9A81 instance semantics'],
        known_owned_dependency_bytes_preserved=True,full_skill_owned_graph_exhaustive=False,
        feedback_runtime_complete=False,source_only=True,VM_run=False,GL_run=False,MC_run=False,
        compiled=False,runtime_admitted=False,complete_skill=False)
    base.save(target/'source_contract.json',contract)
    base.save(a.out/'receipt.json',dict(tool=base.ref(__file__),contract=base.ref(target/'source_contract.json'),
        preserved_resource_files=len(copied),feedback_rows=2,typed_curve_buffers=len(curve_buffers),
        source_only=True,VM_run=False,GL_run=False,MC_run=False,compiled=False,runtime_admitted=False,complete_skill=False))
    print(dict(out=str(a.out),resources=len(copied),feedback_rows=2,typed_curve_buffers=len(curve_buffers)))


if __name__=='__main__':main()
