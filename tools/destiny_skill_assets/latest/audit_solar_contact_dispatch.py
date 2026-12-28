"""Static source contact selectors, reverse dispatch order and A752 reference receipt."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline'))]
from divinity_current_native_index import CurrentNativeIndex,BASE

def pin(p):
    p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    if a.out.exists():raise FileExistsError('Fresh source receipt directory required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex();artifacts=[];checks=[]
    for rva in (0xBCA7F0,0xBDF300,0xBD6290,0xBD8690,0xBDE460,0xBD3950,0xBD6D80,0xBE8950):
        p=a.out/'asm'/f'{rva:08x}.asm';n.dump(rva,p);artifacts.append(pin(p))
    expected={
        0xBCA8F5:'mov r9d, dword ptr [rcx + 8]',0xBCA8F9:'cmp dword ptr [rax + 8], r9d',
        0xBCAA06:'mov r8d, dword ptr [rax + 0xc]',0xBCAA0E:'jne 0x140bca830',
        0xBDF5D5:'sub r12d, 1',0xBDF7CE:'sub r12d, 1',
        0xBD6491:'sub eax, 1',0xBD6BD1:'sub eax, 1',
        0xBD8B74:'sub r14d, 1',0xBD8BCA:'call 0x140bde460',0xBD8BD3:'sub r14d, 1',
        0xBDE577:'call 0x140bd3950',0xBDE541:'call 0x140bdbaa0',
        0xBDE62D:'call 0x140bd6d80',0xBDEBF8:'call 0x140be8950',
        0xBD3A1B:'cmp r12d, -1',0xBD3A40:'mov r12d, dword ptr [rdi + r13 + 0x1d0]',
        0xBD4603:'call 0x140cd25f0',0xBD462B:'call 0x140641d60',
    }
    for rva,text in expected.items():
        ins=next(n.md.disasm(n.image[rva:rva+15],BASE+rva,count=1));actual=ins.mnemonic+' '+ins.op_str
        if actual!=text:raise ValueError(f'Frozen instruction mismatch at {rva:X}: {actual}')
        checks.append(dict(rva=hex(rva),bytes=ins.bytes.hex(),instruction=actual))
    raw=_project_path(Path('E:/A2/solar_contact_type_refs_20261013_run1/extracted/raw'));types=[]
    for tag in ('80C3A721','80C3A49A','80C3A19C'):
        p=raw/(tag+'.bin');b=p.read_bytes();metadata=json.loads(p.with_suffix('.json').read_text(encoding='utf-8-sig'))
        if metadata['metadata']['Reference']['Hash32']!=0x8080873D or len(b)!=224 or struct.unpack_from('<Q',b)[0]!=224:
            raise ValueError('Original contact type schema/size changed')
        types.append(dict(source_tag=tag,source=pin(p),name8=f'{struct.unpack_from("<I",b,8)[0]:08X}',parent_source_tag12=f'{struct.unpack_from("<I",b,12)[0]:08X}'))
    p=_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80A5A754.bin'));b=p.read_bytes();definition=3312
    if struct.unpack_from('<I',b,definition+0x1D0)[0]!=0x80A5A752:raise ValueError('Original kind9 reference changed')
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarContactSelection.java')
    refs=[str(p.relative_to(ROOT)) for p in (_project_path(ROOT/'src')).rglob('*.java') if 'NativeSolarContactSelection' in p.read_text(encoding='utf8')]
    if refs!=[str(java.relative_to(ROOT))]:raise ValueError('Unexpected source helper registration/reference')
    report=dict(schema=1,tool=pin(__file__),image=pin(n.path),source=pin(p),definition_offset=definition,
        source_freeze=pin(raw.parent/'source_freeze_tags.json'),original_type_resources=types,
        selected_source=pin('E:/A2/solar_contact_action_predicate_20261013_run3/collision_source_consumers.json'),
        owned_default_group_order=[dict(group_source_offset=6656,selector='80C3A19C',action_source_offsets_in_order=[8528]),dict(group_source_offset=6560,selector='80C3A721',action_source_offsets_in_order=[7384,6832])],
        original_terminal_dispatch_order=[dict(action=8528,kinds=[9,17]),dict(action=7384,kinds=[9,10]),dict(action=6832,kinds=[9,4])],
        terminal9=dict(payload_offsets=[8176,8424,9832],payload8_cache_handle=-1,payload8_hash64=0,fallback_definition_offset='0x1D0',source_reference=b[definition+0x1D0:definition+0x1E0].hex(),original_target='80A5A752',source_name_not_relabelled_as_event=True),
        implementation=pin(java),implementation_references=refs,exact_instruction_checks=checks,artifacts=artifacts,
        unresolved=['Protected BD3950 entry must be closed before claiming full A752 reachability',
            'Protected BD7680,BD8690,BDE460 and BE76B0 entry conditions remain original gaps',
            'Native contact-record inputs and modifiers remain required inputs to unregistered helpers'],
        source_only=True,native_code_executed=False,instruction_emulator_used=False,VM_run=False,GPU_run=False,MC_run=False,individual_effect_test_run=False,compiled=False,packaged=False)
    dest=a.out/'contact_dispatch_contract.json';dest.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(dest),implementation=pin(java))))

if __name__=='__main__':main()
