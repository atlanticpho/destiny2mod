"""Check only Thermite's selected host readers and reciprocal source inputs.

This is a development source-binding diagnostic, never a visual acceptance.
No directory/package scan, native execution, renderer or resource report runs.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import sqlite3
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'build/weapon-tools/python')), str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent)]
import prepare_solar_grenade_field_owner as source
from divinity_current_native_index import BASE, CurrentNativeIndex
from trace_solar_grenade_geometry_upload import IMAGE, IMAGE_SHA
from source_barrel_recoil import owned_pair
from source_named_fields import decode_interface_accessor
from source_object_channels import component
from hud_transition import decode_scalar_curve


def main():
    directory = _project_path(Path('E:/A2/thermite_source_20261015_run1'))
    payload = (directory/'child_components/raw/80C2EFA5.bin').read_bytes()
    assert hashlib.sha256(payload).hexdigest() == 'd1d610adb67fb6efdf28dc19062d5ea2b92abe3effdef6ee2f0cc5f4ff93c170'
    assert source.resource(payload,16) == (0x80802D53,192)
    assert source.resource(payload,24) == (0x80802D63,1392)
    definition = 1392
    curves = []
    for offset, expected in ((0x78,22.5),(0xF0,0.0)):
        pair = owned_pair(payload,definition+offset,'80C2EFA5',0x8080862F,0x80808630)
        curve = decode_scalar_curve(payload,pair['offset']+16,'latest')
        assert curve['bytecode'] == [0x42,0,0x4C,0]
        assert curve['constants'] == [[expected]*4]
        curves.append(expected)
    assert payload[definition+0x68] & 0xC != 0xC
    distance, = struct.unpack_from('<f',payload,definition+0x168)
    assert distance == 22.5
    native = CurrentNativeIndex(IMAGE,IMAGE_SHA)

    def instruction(rva, expected):
        row = next(native.md.disasm(native.image[rva:rva+15],BASE+rva,count=1))
        actual = row.mnemonic+' '+row.op_str
        assert actual == expected, (hex(rva),actual,expected)
        return row

    #Follow the selected branch, its output distance, accumulator and limit.
    instruction(0x9561AA,'call 0x140955360')
    instruction(0x955400,'mulss xmm7, xmm10')
    instruction(0x955929,'movups xmmword ptr [rax], xmm7')
    instruction(0x956568,'movss xmm6, dword ptr [rbp - 0x80]')
    instruction(0x9565CC,'addss xmm6, dword ptr [r14 + 0x214]')
    instruction(0x9565DE,'movss xmm0, dword ptr [r13 + 0x168]')
    instruction(0x9565C0,'call 0x140953050')
    instruction(0x956548,'call 0x14008c7f0')
    instruction(0x956553,'call 0x140956680')
    instruction(0x9566E2,'movss dword ptr [rbx + 0x240], xmm6')

    wrapper = (directory/'child_wrapper/raw/80C2EFA8.bin').read_bytes()
    assert 1232 in source.array(wrapper,24,56)
    assert struct.unpack_from('<IIQII',wrapper,1232) == (0x80C394DF,0x808095B0,0xBE0,0x811C9DC5,10)
    assert struct.unpack_from('<IIQII',wrapper,1256) == (0x80C2EFA5,0x808098D2,0x760,0x811C9DC5,2)
    assert struct.unpack_from('<I',payload,0x780)[0] == 0x414428AF
    assert struct.unpack_from('<I',payload,0x768)[0] == 0x80C3A936
    accessor = decode_interface_accessor((directory/'host_selected_inputs/raw/80C3A936.bin').read_bytes())
    assert [(r['owner_schema'],r['selector'])for r in accessor['entries']] == [('80802D53',13)]
    assert struct.unpack_from('<Q',native.image,0x238FBE0+13*16)[0] == BASE+0x957A90
    getter = instruction(0x957AA3,'movss xmm0, dword ptr [rip + 0x1830efd]')
    moving, = struct.unpack_from('<f',native.image,getter.address-BASE+getter.size+getter.operands[1].mem.disp)
    assert moving == 1000
    instruction(0x953F10,'add rcx, 0x90')
    instruction(0x953F26,'movss dword ptr [rbx + 0x220], xmm0')
    instruction(0x955D1B,'subss xmm0, dword ptr [rbp + 8]')
    instruction(0x957A99,'movss xmm0, dword ptr [rcx + 0x220]')

    events = source.array(payload,definition+0x178,64)
    assert [struct.unpack_from('<f',payload,p)[0]for p in events] == [3.5,6.5,9.5,12.5,15.5,18.5,21.5]
    with sqlite3.connect((source.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True) as db:
        targets = []
        for p in events:
            assert struct.unpack_from('<II',payload,p+40) == (0xFFFFFFFF,0)
            value = struct.unpack_from('<Q',payload,p+48)[0]
            rows = sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{value:016X}',))))
            assert len(rows) == 1 and rows[0][1] == 0x80809AD8
            targets.append(f'{rows[0][0]:08X}')
    assert targets == ['80C3042C']*6+['80C30421']
    assert all(struct.unpack_from('<f',payload,p+24)[0]==1 for p in events)
    #The selected event has actual surface projections. A sequence lacking
    #Work4 is not evidence that it has no visible consequence.
    visual=(directory/'spatial_components/raw/80C394E9.bin').read_bytes()
    nodes=source.sequence_nodes(visual)
    works=[r for r in nodes if r['group']=='work']
    assert [visual[r['offset']+28]for r in works]==[29,34,34]
    for work,tag,length,duration in [(works[1],0x80C30423,2.5,2),(works[2],0x80C30429,2,1.25)]:
        at=work['offset'];assert struct.unpack_from('<II',visual,at+32)==(tag,1)
        data=(directory/'selected_work34/raw'/f'{tag:08X}.bin').read_bytes()
        assert len(data)==112 and data[0x5e:0x60]==bytes(2)
        assert struct.unpack_from('<3f',data,0x30)==(length,6,struct.unpack('<f',bytes.fromhex('cdcc4c3e'))[0])
        assert struct.unpack_from('<4f',data,0x40)==(0,0,-1,0)
        assert struct.unpack_from('<2f',data,0x50)==(duration,0)
    instruction(0x1AC13D,'mov ecx, 0x22')
    instruction(0x190461D,'mov r14d, dword ptr [rdi + 0x20]')
    instruction(0x190469F,'call 0x1401aedb0')
    instruction(0x1AEE9F,'mulss xmm0, dword ptr [rdi + 0x30]')
    instruction(0x1AEEB2,'mulss xmm1, dword ptr [rdi + 0x34]')
    instruction(0x1AEEBC,'mulss xmm2, dword ptr [rdi + 0x38]')
    instruction(0x1AEAF3,'movss xmm1, dword ptr [rcx + 0x78]')
    graph=component((directory/'spatial_components/raw/80C394E3.bin').read_bytes(),'80C394E3')
    assert any(r['hash']=='2DD6E239'for r in graph['namespace_tables']['parent'])
    assert not any(r['hash']=='2DD6E239'for r in graph['namespace_tables']['local'])
    collision=(_project_path(Path('E:/A2/solar_seven_grenade_components_20261013_run1/raw/80C2EF34.bin'))).read_bytes()
    assert collision[source.resource(collision,24)[1]+0x231]==0
    instruction(0xBE46D4,'movzx edx, byte ptr [rcx + rax + 0x231]')
    instruction(0xBE46DE,'je 0x140be4bdb')
    #The hand import is not a generic cast-active flag. The exact source
    #predicate gates a separate sequence containing the literal cyan program.
    hand=_project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw'))
    graph=component((hand/'80C39456.bin').read_bytes(),'80C39456')
    assert any(r['hash']=='3C7695DB'for r in graph['namespace_tables']['parent'])
    sequence=(hand/'80C39453.bin').read_bytes()
    assert struct.unpack_from('<IffI',sequence,5816)==(0,struct.unpack('<f',bytes.fromhex('8e06003f'))[0],struct.unpack('<f',bytes.fromhex('ffff7f7f'))[0],0)
    dxbc=_project_path(Path('E:/A2/solar_element_materials_20261013_run2/materials/80C32130_Pixel.bin')).read_bytes()
    assert hashlib.sha256(dxbc).hexdigest()=='1b08f61731ab1374d43cac5b0d17cb60024725f11a4bd4569472df72b999b745'
    assert struct.unpack_from('<2I',dxbc,2060)==(0x3e6a5daf,0x3f17bc2c)
    print('PASS selected 2D53: constant speed=22.5; distance limit=22.5; unobstructed traversal=1s; moving414428AF=1000; stop tail=0.')
    print('PASS seven spatial event targets: six C3042C wrappers, then C30421 continuation wrapper. Target identity alone does not establish visible content or finality.')
    print('PASS selected C3042C Work34 surface extents, offsets and duration fields; Work34 native registration/readers. C394E2 continuation is parent-input gated, not unconditional.')
    print('MC range and player-relative footprint remain explicit adaptations. Source arithmetic/binding checks do not prove visible fidelity.')
    print('PASS C39453 source3C parent import/predicate and C32130 literal cyan DXBC; the original enabling producer remains unknown, not MC cast-active.')


if __name__ == '__main__':
    main()
