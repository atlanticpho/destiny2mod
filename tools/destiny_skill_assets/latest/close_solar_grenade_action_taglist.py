"""Freeze the current Solar ability taglist dispatch, by static source joins only.

This does not execute the original VM, a native callback, a renderer, or Minecraft.
The authored global configuration row is retained as a candidate until its key
consumer and the selected configuration are proved independently.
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
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_named_fields import decode_interface_accessor
from trace_player import array

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')


def pin(path):
    path = _project_path(Path(path)); b = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())


def require(ok, reason):
    if not ok: raise ValueError(reason)


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True); a = ap.parse_args()
    require(not a.out.exists(), 'Fresh output directory required')
    a.out.mkdir(parents=True); (a.out/'source').mkdir(); (a.out/'native').mkdir()
    inputs = {
        '80A5A74D': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80A5A74D.bin')),
        '80C3474B': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80C3474B.bin')),
        '80A5A74B': _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80A5A74B.bin')),
        '80C38CFC': EV/'solar_grenade_action_tags_source_run2/raw/80C38CFC.bin',
        '80C38CFD': EV/'solar_grenade_action_tags_source_run2/raw/80C38CFD.bin',
        '80C0D76F': _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/raw/80C0D76F.bin'),
        '80DE111A': _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/raw/80DE111A.bin'),
        '80AA2145': _project_path(ROOT/'build/current_ability_bind_followup/selector_table_raw/80AA2145.bin'),
    }
    sources = {}; data = {}
    for tag, path in inputs.items():
        dest = a.out/'source'/path.name; shutil.copyfile(path, dest)
        data[tag] = dest.read_bytes(); sources[tag] = dict(original=pin(path), snapshot=pin(dest))
    accessors = {tag: decode_interface_accessor(data[tag]) for tag in ('80C38CFC','80C38CFD')}
    require((accessors['80C38CFC']['definition_interface'], accessors['80C38CFC']['instance_interface']) == ('80802E35','80802E60'), 'Main public interface changed')
    require(accessors['80C38CFC']['entries'][19]['owner_schema'] == '80802E05' and accessors['80C38CFC']['entries'][19]['selector'] == 35, 'Public tag update slot changed')
    require((accessors['80C38CFD']['definition_interface'], accessors['80C38CFD']['instance_interface']) == ('80802E07','80802E06'), 'Main private interface changed')
    require(accessors['80C38CFD']['entries'][17]['owner_schema'] == '80803648' and accessors['80C38CFD']['entries'][17]['selector'] == 4, 'Private Solar reset slot changed')
    wrapper = data['80A5A74D']; declarations = []
    for p, target, tag in ((0x1AF8,0x20E8,0x80C38CFC),(0x1670,0x2108,0x80C38CFD)):
        require(p in array(wrapper,0x50,40), 'Source accessor outside declaration table')
        require(struct.unpack_from('<IIQI',wrapper,p+16) == (0x80C3474B,0x80809B1F,target,tag), 'Actual main accessor declaration changed')
        declarations.append(dict(wrapper_offset=p,target_offset=target,accessor=f'{tag:08X}',raw40_hex=wrapper[p:p+40].hex()))
    main = data['80C3474B']; definition = 0x1D30
    require(struct.unpack_from('<IIQ',main,0xC0)==(0x80C3474B,0x80803647,definition), 'Main reciprocal definition changed')
    require(0x2108 == definition+0x3D8 and 0x2108+struct.unpack_from('<q',main,0x2108)[0] == definition, 'Private source accessor owner changed')
    require(struct.unpack_from('<I',main,0x2110)[0] == 0x80C38CFD, 'Private source accessor changed')
    # The property source and selector row are concrete Solar inputs. Their
    # conditions are not treated as selected by a live game instance.
    item = data['80DE111A']; selector = data['80AA2145']
    require(item[1112:1152].hex() == '180000007354fd120000000000000000010100003b08000000000000000000000000000000000000', 'Solar item parameter changed')
    require(struct.unpack_from('<II',selector,720) == (0xD45542F0,0x5D19BA7E), 'Solar selector source row changed')
    conf = data['80C0D76F']; rows = array(conf,0xE8,24); configuration=[]
    require(len(rows)==109, 'Authored configuration row count changed')
    for i,p in enumerate(rows):
        keys = [struct.unpack_from('<I',conf,q)[0] for q in array(conf,p+8,4)]
        if 0xF6F1C6C2 in keys or struct.unpack_from('<I',conf,p)[0] == 0xD45542F0:
            configuration.append(dict(index=i,offset=p,key=f'{struct.unpack_from("<I",conf,p)[0]:08X}',secondary=f'{struct.unpack_from("<I",conf,p+4)[0]:08X}',keys=[f'{x:08X}' for x in keys],raw24_hex=conf[p:p+24].hex()))
    candidate = next(r for r in configuration if r['index']==45)
    require(candidate['key']=='D45542F0' and candidate['secondary']=='7EDE3222' and candidate['keys']==['BDA0ACD6','7BC2406C','F6F1C6C2','AB5FA4D9','B5C4E5C9','42771EB3','0A064D6F'], 'Authored F6 candidate changed')
    require(not any(struct.pack('<I',0x3C7695DB) in conf[p:p+24] or any(struct.unpack_from('<I',conf,q)[0]==0x3C7695DB for q in array(conf,p+8,4)) for p in rows), '3C appears in bounded authored configuration')
    n=CurrentNativeIndex(); checks=[]
    for rva, expected in {
        0xB0AD3F:'call 0x1406d2760', 0xB0AD39:'add r8, r12',
        0xB0AD3C:'mov rdx, r12', 0xB0AC56:'lea r12, [rax + 0x1470]',
        0x6D2770:'add rax, 0x1f8', 0xB03964:'mov rsi, r8',
        0xB03CB5:'call 0x1406d2ef0', 0xB03CD3:'call 0x140afe2b0',
        0xB03CDB:'mov rdx, rsi', 0xB03CDE:'call 0x1406d1d20',
        0x6D1D30:'add rax, 0x1c8', 0xAFE32C:'add r8, 0x3d8',
        0x668C62:'call 0x140b040c0', 0xB041D9:'call 0x1406d2f30',
        0xB04239:'call 0x1406d2f70', 0x57F6A6:'call 0x1402c7280',
        0x57F6D9:'call 0x1402c7280', 0x2C72D5:'cmp dword ptr [r9 + 0x10], r10d',
        0x2C7314:'cmp r8d, 0x10', 0x2C7332:'mov byte ptr [rsi + r8*8 + 0x1c], 1',
        0x2C7338:'mov byte ptr [rsi + r8*8 + 0x1d], cl',
        0x2C7344:'inc byte ptr [rcx + 0x1c]',
        0x1925122:'lea rcx, [r13 + 0x8d0]', 0x1925129:'call 0x14057f550',
        0xB0B254:'call 0x1406d24f0', 0xB02E42:'mov rbx, r8',
    }.items():
        i=next(n.md.disasm(n.image[rva:rva+15],BASE+rva));actual=i.mnemonic+' '+i.op_str
        require(actual==expected,f'Original instruction changed {rva:X}: {actual}')
        checks.append(dict(rva=f'{rva:08X}',instruction=actual,raw_hex=bytes(i.bytes).hex()))
    regs=[]
    for x,y in ((0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),(0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66)):
        regs += registrations(n,x,y)
    joins=[]
    for descriptor,ordinal,callback,signature in (('0x143ed0050',35,'0x140b03920','2D3DBA24'),('0x143eb8210',4,'0x140668b70','328ABD87')):
        r=next(x for x in regs if x['descriptor']==descriptor);m=r['methods'][ordinal]
        require((m['callback'],m['signature'])==(callback,signature),'Current registered callback changed')
        joins.append(dict(descriptor=descriptor,**m))
    functions=[]
    for rva in (0xB0A430,0xB03920,0xAFE2B0,0x668B70,0xB040C0,0xB02E10,0x57F550,0x1924900,0x16781D0):
        p=a.out/'native'/f'{rva:08X}.asm';parts=n.dump(rva,p);functions.append(dict(rva=f'{rva:08X}',parts=parts,artifact=pin(p)))
    leaves=[]
    for begin,end in ((0x6D1D20,0x6D1D48),(0x6D2760,0x6D2788),(0x2C7280,0x2C735E)):
        p=a.out/'native'/f'{begin:08X}_bounded_leaf.asm'
        instructions=list(n.md.disasm(n.image[begin:end],BASE+begin));require(sum(x.size for x in instructions)==end-begin,'Leaf byte coverage incomplete')
        p.write_text('; bounded static original bytes; not executed\n'+'\n'.join(f'{x.address:X}: {x.mnemonic} {x.op_str}' for x in instructions)+'\n',encoding='utf8')
        leaves.append(dict(begin=f'{begin:08X}',end_exclusive=f'{end:08X}',artifact=pin(p)))
    receipt=dict(tool=pin(__file__),image=pin(n.path),source_lock=pin(_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')),sources=sources,
        accessors=accessors,declarations=declarations,native_method_joins=joins,instruction_assertions=checks,functions=functions,bounded_leaves=leaves,
        dispatch=dict(public='2E60 ordinal19 ->2E05 selector35 B03920',private='2E06 ordinal17 ->3648 selector4 668B70',manager_call='B0A430@B0AD3F ->6D2760',old_argument='incoming RDX+1470+i*98',new_argument='incoming R8+1470+i*98',stop_missing_old_tags='B03920@B03CB5 ->6D2EF0',reset_new_tags='B03920@B03CDE ->6D1D20 ->668B70',list_layout=dict(pattern_reference=0,selector_byte=0x10,count=0x14,entries=0x18,stride=8,maximum=16),entry_layout=dict(hash=0,apply_count=4,conditional_count=5)),
        construction=dict(builder='1924900@1925129 ->57F550',source_slot='player source configuration+408+index*48',shared_keys='source configuration+8D0,32 DWORD keys',local_keys='selected source slot+4,16 DWORD keys',destination='3905+1470+index*98',append='2C7280 matches an actual modifier node key, max16, increments existing count and retains source conditional byte'),
        authored_configuration_F6_candidates=configuration,authored_Solar_selector=dict(offset=720,key='D45542F0',wrapper_lookup='5D19BA7E'),
        remaining=['Authored configuration first-DWORD D45542F0 equality is a candidate; its consumer and actual current selector/keys remain to be proved.','No3C occurs in this109-row authored configuration; dynamic source key writers and actor graph export are not excluded.','35726 parent811 scope peer selection for42771/72AC/D216/FF remains independent.'],
        excluded=dict(update_actions='B0B0D0/6D24F0 ->2E60 ordinal11 ->2E05 selector27 B02E10, control input, not the reset taglist',generic_veneer='6D1D20 is also used with2E60 ordinal17 bool; only source38CFD/2E06 proves the Solar reset callback'),
        admission=dict(source_only=True,original_callbacks_executed=False,VM_executed=False,GL_executed=False,MC_executed=False,partial_effect_test=False,whole_skill_complete=False))
    p=a.out/'receipt.json';p.write_text(json.dumps(receipt,ensure_ascii=False,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))


if __name__=='__main__':main()
