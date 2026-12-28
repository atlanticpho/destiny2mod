"""Freeze original Solar graph scope and action-event routes, without execution.

The source and instruction assertions below are a static admission receipt,
not an original VM run, a renderer test, or a claim that the remaining actor
scope and incoming action tags have been selected by a live game instance.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, shutil, struct, sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent),
               str(_project_path(ROOT/'build/weapon-tools/python'))]
from divinity_current_native_index import BASE, CurrentNativeIndex
from source_named_fields import decode_interface_accessor
from source_object_channels import component
from trace_player import array

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')


def pin(path):
    path = _project_path(Path(path)); data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data),
                sha256=hashlib.sha256(data).hexdigest())


def require(ok, message):
    if not ok: raise ValueError(message)


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    a = ap.parse_args()
    require(not a.out.exists(), 'Fresh evidence directory required')
    a.out.mkdir(parents=True); (a.out/'source').mkdir(); (a.out/'native').mkdir()
    native = CurrentNativeIndex()
    paths = {
        '80A5A74D': EV/'solar_grenade_ff_package_sources_run1/wrappers/80A5A74D.bin',
        '80A5A77F': EV/'solar_grenade_ff_package_sources_run1/wrappers/80A5A77F.bin',
        '80A5A74B': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80A5A74B.bin')),
        '80C3474B': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80C3474B.bin')),
        '80C34750': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80C34750.bin')),
        '80C35726': _project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80C35726.bin')),
        '80C333C5': _project_path(Path('E:/A2/solar_grenade_full_entities_20261013_run1/raw/80C333C5.bin')),
        '80C36A9F': EV/'solar_grenade_b0_source_event_run2/raw/80C36A9F.bin',
        '80C36AC2': EV/'solar_grenade_b0_source_event_run1/raw/80C36AC2.bin',
    }
    sources = {}; data = {}
    for tag, path in paths.items():
        dest = a.out/'source'/path.name; shutil.copyfile(path, dest)
        data[tag] = dest.read_bytes()
        sources[tag] = dict(original=pin(path), snapshot=pin(dest))
    graphs = {}
    for tag in ('80C34750', '80C35726', '80C333C5'):
        b = data[tag]; definition = 24+struct.unpack_from('<q', b, 24)[0]
        g = component(b, tag)
        graphs[tag] = dict(definition_offset=definition,
            same_actor_optional_parent_range=struct.unpack_from('<hh', b, definition+0x198),
            namespace_tables=g['namespace_tables'])
    require(graphs['80C35726']['same_actor_optional_parent_range'] == (0,3), 'Field optional range changed')
    require(graphs['80C333C5']['same_actor_optional_parent_range'] == (-1,-1), 'Secondary optional range changed')
    require([r['hash'] for r in graphs['80C35726']['namespace_tables']['parent']] ==
            ['42771EB3','72AC5D68','D2163A00','FF04497C'], 'Field parent imports changed')
    require(all(r['namespace']=='811C9DC5' for r in graphs['80C35726']['namespace_tables']['parent']), 'Field parent namespace changed')
    b = data['80A5A74D']; at = 0x360
    require(at in array(b, 24, 56), 'Action bundle outside wrapper binding table')
    endpoints = [struct.unpack_from('<IIQII', b, at+d) for d in (0,24)]
    require(endpoints == [(0x80C3474B,0x80809A9F,0x22E0,0x811C9DC5,0),
                         (0x80A5A74B,0x80803883,0x1C60,0x811C9DC5,3)], 'Action bundle source binding changed')
    b = data['80C3474B']
    require(struct.unpack_from('<IIQ', b, 0x22E0) == (0x80C3474B,0x80809A9E,0x930), 'Action bundle definition reference changed')
    require(struct.unpack_from('<IIQ', b, 0x930) == (0x80C3474B,0x80809A9F,0x22E0), 'Action bundle reciprocal instance changed')
    require(struct.unpack_from('<IIQ', b, 0x2380) == (0x80C3474B,0x8080364D,0xA60), 'Primary definition reference changed')
    require(b[0x2380+0x15] == 0, 'Actual Solar primary namespace gate changed')
    accessor = decode_interface_accessor(data['80C36A9F'])
    require((accessor['definition_interface'],accessor['instance_interface']) == ('80803883','80803882'), 'Action bundle signature changed')
    require([r['selector'] for r in accessor['entries']] == [1,2,3,4,5,10,11,6,7,8,9,12], 'Action bundle selector order changed')
    nodes=[]; b=data['80A5A74B']
    for index, p, key in ((5,0x1E38,0xF6F1C6C2),(32,0x2420,0x3C7695DB)):
        owner, kind, runtime = struct.unpack_from('<IIQ', b, p)
        require((owner,kind)==(0x80A5A74B,0x8080386A), 'Event node reciprocal type changed')
        require(struct.unpack_from('<II',b,p+0x10)==(key,0x811C9DC5), 'Event node named identity changed')
        require(struct.unpack_from('<IIQ',b,runtime)==(owner,0x8080386B,p), 'Event node runtime reciprocal changed')
        modifier=p+0x30+struct.unpack_from('<q',b,p+0x30)[0]
        nodes.append(dict(index=index,definition_offset=p,runtime_offset=runtime,
            event_key=f'{key:08X}',namespace='811C9DC5',
            signed_condition=struct.unpack_from('<b',b,p+0x18)[0],
            condition_state_slot=struct.unpack_from('<I',b,p+0x1C)[0],
            other_byte20=b[p+0x20],modifier_offset=modifier,
            modifier_schema=f'{struct.unpack_from("<I",b,modifier-4)[0]:08X}',
            raw_hex=b[p:p+56].hex()))
    checks=[]
    for rva, expected in {
        0xE1941:'je 0x1400e1953', 0xE3C80:'mov eax, dword ptr [r14]',
        0xE3C83:'mov dword ptr [r10 + 4], eax',
        0xE2DEB:'cmp r8d, dword ptr [rdi + r11*4]',
        0x662779:'cmp byte ptr [rbx + rax + 0x15], 0',
        0xBDD846:'mov esi, dword ptr [rcx + 0x3c]',
        0xBDDD3E:'call 0x1400dab10',
        0xB041D9:'call 0x1406d2f30', 0xB04239:'call 0x1406d2f70',
        0x6D2F40:'add r10, 0x48', 0x6D2F80:'add r10, 0x60',
        0x2C5C54:'movsx edx, byte ptr [rdi + 0x18]',
        0x2C5C68:'movsxd rax, dword ptr [rdi + 0x1c]',
    }.items():
        ins=next(native.md.disasm(native.image[rva:rva+15],BASE+rva))
        actual=ins.mnemonic+' '+ins.op_str
        require(actual==expected, f'Instruction changed at {rva:X}: {actual}')
        checks.append(dict(rva=f'{rva:08X}',instruction=actual,bytes=ins.bytes.hex()))
    functions=[]
    for rva in (0xDAB10,0xE3BD0,0xE0E10,0xE2D30,0xE17A0,0xBDD7E0,
                0x661FA0,0x17BF410,0xB040C0,0x6D2F30,0x6D2F70,
                0x2C5590,0x2C5B90):
        path=a.out/'native'/f'{rva:08X}.asm'; parts=native.dump(rva,path)
        functions.append(dict(disassembly=pin(path),parts=[dict(start=f'{x:08X}',end=f'{y:08X}',
            sha256=hashlib.sha256(native.image[x:y]).hexdigest()) for x,y,_ in parts]))
    for lo,hi in ((0xE29F0,0xE2A53),(0xE40C0,0xE4146)):
        instructions=list(native.md.disasm(native.image[lo:hi],BASE+lo))
        require(instructions[-1].mnemonic=='ret' and instructions[-1].address+instructions[-1].size==BASE+hi, 'Bounded leaf endpoint changed')
        path=a.out/'native'/f'{lo:08X}-leaf.asm'
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n',encoding='utf8')
        functions.append(dict(disassembly=pin(path),start=f'{lo:08X}',end=f'{hi:08X}',sha256=hashlib.sha256(native.image[lo:hi]).hexdigest()))
    report=dict(schema=1,inventory_hash=2216698406,source_version='245048.26.10.05.2202.v500_live.main',
        tool=pin(__file__),image=dict(path=str(native.path.resolve()),sha256=native.sha256,
            state='Existing partial decoded mapped image; protected installed .data raw bytes are not a direct value comparison'),
        source_lock=pin(_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')),
        sources=sources,graphs=graphs,action_bundle=dict(wrapper_binding_offset=at,endpoints=endpoints,accessor=accessor),
        event_nodes=nodes,verified_instructions=checks,functions=functions,
        mapped_namespace_constants=[dict(rva='028957F0',value=f'{struct.unpack_from("<I",native.image,0x28957F0)[0]:08X}',
            classification='Decoded mapped .data, cross-joined with actual333C5 source parent namespace'),
            dict(rva='02891E74',value=f'{struct.unpack_from("<I",native.image,0x2891E74)[0]:08X}',classification='Decoded mapped .data, secondary call argument; no live actor selection claim')],
        closed=dict(scope_writer='DAB10 -> E3BD0, exact namespace-keyed peer records and backlink list',
            primary_source_gate='actual381D+15=0 skips661FA0 DAB10 branch',
            later_owner_link='BDD7E0 callsDAB10(current actor,811,parentRecord3C,5F), distinct from primary branch',
            same_actor_link='E3D80 skips self component; E40C0 binds only declared optional default-namespace range',
            event_route='ActualA74D@360 ->3883/36A9F ->3832 selectors2/3; mainB040C0 does query pass then apply pass'),
        remaining=[dict(edge='A77F/35726 parent811 actual actor-scope provider selection',
            hashes=['42771EB3','72AC5D68','D2163A00','FF04497C'],
            boundary='34750 exports first three; FF333C5 is only a declared conditional secondary candidate; fallback/source values remain original until a real provider is selected'),
            dict(edge='34750 parent811 actual3C7695DB provider',hashes=['3C7695DB'],
                boundary='A74B3849 actor-scoped parameter writer exists; graph-parent export link is not yet proven'),
            dict(edge='Actual current action taglist enteringA74B node5/node32',hashes=['F6F1C6C2','3C7695DB'],
                boundary='Source event identities, conditions, receiver bundle, assignment and reset closed; caller tag production still open')],
        native_executed=False,GL_MC_run=False,individual_effect_test=False,production_or_QA_modified=False,
        full_skill_complete=False)
    path=a.out/'receipt.json';path.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(receipt=pin(path),sources=len(sources),nodes=len(nodes),native_executed=False)))


if __name__=='__main__': main()
