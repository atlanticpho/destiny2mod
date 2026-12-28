"""Trace the second Snare definition pattern and its actual source override.

The source field+80 is not automatically selected. The original source-bound
override leaf is executed; the surrounding caller is checked statically.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python','tools/weapon_pipeline','tools/destiny_skill_assets/latest')]
import unicorn as u
from unicorn import x86_const as ux
from divinity_current_native_index import CurrentNativeIndex, BASE, registrations
from source_named_fields import decode_interface_accessor

IMAGE = 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
MAIN = 'build/current-snare-bomb-source-20261011/raw/80C33B64.bin'
ACCESSOR = 'build/current-snare-action-publisher-20261011/nested_accessor_raw/80C36AC1.bin'
REFS = 'build/current-snare-dispatch-consumer-20261011/external_refs_contract2/snare_external_reference_table_contract.json'
PINS = {
    IMAGE: '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
    MAIN: '794ca27fb608b83df621c7983fa94a2dc6b94871203e418522cdcbcb2c090d4c',
    ACCESSOR: 'db3361e02761a9c0ecb49ed8c7d4fcb897065a7970e70764388a81f83e782dfb',
    REFS: '223b6ce707cd61ebc5bafac70308b96fda619ae77909ef1b826ffa97e5360428',
}


def need(v, message):
    if not v:
        raise ValueError(message)


def pin(p):
    b=p.read_bytes()
    return dict(path=str(p.resolve()), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    args = ap.parse_args(); out=args.out.resolve()
    need(not out.exists(), 'Preserve existing evidence')
    inputs = {p: pin(_project_path(ROOT/p)) for p in PINS}
    for p,h in PINS.items():
        need(inputs[p]['sha256']==h, 'Input drift: '+p)
    n=CurrentNativeIndex(_project_path(ROOT/IMAGE),PINS[IMAGE]); b=(_project_path(ROOT/MAIN)).read_bytes()
    need(struct.unpack_from('<Q', b)[0]==len(b), 'Invalid actual source header')
    need(struct.unpack_from('<IIQ', b,3424)==(0x80C33B64,0x8080381D,14816), 'Nested reciprocal identity differs')
    need(struct.unpack_from('<IIQ', b,14816)==(0x80C33B64,0x8080364D,3424), 'Definition reciprocal identity differs')
    accessor=decode_interface_accessor((_project_path(ROOT/ACCESSOR)).read_bytes())
    need(accessor['entries'][24]==dict(offset=640,owner_schema='8080364D',selector=7), 'Actual source ordinal24 differs')
    regs=registrations(n,0x6D30BC,0x6D82B9)
    nested,=[r for r in regs if r['descriptor']=='0x143eb8170']
    owner,=[r for r in regs if r['descriptor']=='0x143ebb610']
    need(nested['methods'][7]['callback']=='0x140660290' and nested['methods'][7]['signature']=='14D62F33', 'Second definition getter registry differs')
    method_ref=struct.unpack_from('<IIIIQ', b,3424+0x98)
    need(method_ref==(0x808034B1,20,0x80C33B64,0x808034B1,192), 'Actual source override methodref differs')
    need(owner['methods'][20]['callback']=='0x140666d20' and owner['methods'][20]['signature']=='7B5A1972', 'Source override registry differs')
    refs=json.loads((_project_path(ROOT/REFS)).read_text('utf-8'))
    target,=[r for r in refs['references'] if r['ordinal']==15]
    need(target['target_source_offset']==14944 and target['hash64']=='46D7778542D50000' and
         target['current_hash64_targets'][0]['hash']=='80C37834', 'Second source reference differs')
    need(struct.unpack_from('<I',b,192+0x1170)[0]==0xFFFFFFFF, 'Source initial mutable field differs')
    expected={
        0x6602A0:'add rcx, 0x98',0x6602B6:'call 0x1406d2e30',
        0x6602BB:'test al, al',0x6602BD:'jne 0x140660310',
        0x660307:'mov edx, dword ptr [rcx + rax + 0x80]',0x66030E:'mov dword ptr [rdi], edx',
        0x6D2E48:'call 0x1405243a0',0x6D2E9C:'call qword ptr [rsp + 0x28]',
        0xBFE30D:'mov rcx, qword ptr [rsi + 0x290]',0xBFE314:'cmp qword ptr [rsi + 0x288], rcx',
        0xBFE31B:'jb 0x140bfe328',0xBFE323:'call 0x1417bf360',
        0x17BF393:'call 0x141646e70',0x17BF3A2:'call 0x140941710',
        0x17BF3A7:'mov eax, dword ptr [rsp + 0x20]',0x17BF3D3:'mov dword ptr [rsp + 0x28], eax',
        0x17BF3D7:'mov byte ptr [rsp + 0x2c], 1',0x17BF3DC:'call 0x1417bf410',
        0x17BF3EA:'call 0x140941620',
        0x17BF46D:'mov edx, dword ptr [rbx]',0x17BF475:'cmp edx, -1',
        0x17BF478:'jne 0x1417bf49f',0x17BF47A:'cmp byte ptr [rbx + 4], r13b',
        0x17BF47E:'jne 0x1417bf486',0x17BF486:'mov r13b, 1',
        0x17BF492:'mov dword ptr [r12], 0xffffffff',0x17BF49A:'jmp 0x1417bfaf3',
    }
    checked=[]
    for a,text in expected.items():
        i=next(n.md.disasm(n.image[a:a+15],BASE+a,count=1))
        need(i.mnemonic+' '+i.op_str==text, f'Original instruction differs {a:X}')
        checked.append(dict(rva=f'{a:08X}',raw_hex=i.bytes.hex(),instruction=text))
    leaf=list(n.md.disasm(n.image[0x666D20:0x666D2B],BASE+0x666D20))
    need([(i.mnemonic,i.op_str) for i in leaf]==[
        ('mov','eax, dword ptr [rcx + 0x1170]'),('mov','dword ptr [rdx], eax'),('mov','al, 1'),('ret','')],
        'Original override leaf changed')
    thunk=list(n.md.disasm(n.image[0x941710:0x941738],BASE+0x941710))
    need(thunk[-1].address+thunk[-1].size==BASE+0x941738 and thunk[-1].mnemonic=='jmp', 'Original thunk extent changed')
    need(any(i.mnemonic=='add' and i.op_str=='rax, 0x270' for i in thunk), 'Original source thunk slot differs')
    def execute(unknown_source=False):
        vm=u.Uc(u.UC_ARCH_X86,u.UC_MODE_64)
        source, dest, stack, stop=0x200000000,0x210000000,0x220000000,0x230000000
        vm.mem_map(BASE+0x666000,4096,u.UC_PROT_READ|u.UC_PROT_EXEC)
        vm.mem_write(BASE+0x666000,n.image[0x666000:0x667000])
        for a,size in ((source,0x10000),(dest,4096),(stack,4096),(stop,4096)):
            vm.mem_map(a,size)
        vm.mem_write(source,b);vm.mem_protect(source,0x10000,u.UC_PROT_READ)
        vm.mem_write(dest,b'\xA5'*16);vm.mem_write(stack+0x800,struct.pack('<Q',stop))
        for reg,val in ((ux.UC_X86_REG_RSP,stack+0x800),(ux.UC_X86_REG_RCX,source+192),(ux.UC_X86_REG_RDX,dest)):
            vm.reg_write(reg,val)
        counts=Counter(); accesses=[]; errors=[]
        def code(v,a,size,_):
            need(any(a==i.address and size==i.size for i in leaf),'Executed outside closed original leaf')
            counts[f'{a-BASE:08X}']+=1
        def memory(v,access,a,size,value,_):
            write=access==u.UC_MEM_WRITE
            known=(not write and a==stack+0x800 and size==8) or (write and a==dest and size==4)
            known=known or (not unknown_source and not write and a==source+192+0x1170 and size==4)
            if not known:
                errors.append(dict(rva=f'{v.reg_read(ux.UC_X86_REG_RIP)-BASE:08X}',address=hex(a),bytes=size,reason='Unknown source field rejected'))
                raise ValueError('Unknown source field rejected')
            accesses.append(dict(rva=f'{v.reg_read(ux.UC_X86_REG_RIP)-BASE:08X}',address=hex(a),bytes=size,write=write))
        vm.hook_add(u.UC_HOOK_CODE,code);vm.hook_add(u.UC_HOOK_MEM_READ|u.UC_HOOK_MEM_WRITE,memory)
        error=None
        try:
            vm.emu_start(BASE+0x666D20,stop,count=20)
        except Exception as e:
            error=str(e)
        done=vm.reg_read(ux.UC_X86_REG_RIP)==stop
        return dict(unknown_source=unknown_source,returned=done,instructions=dict(counts),memory=accesses,refusals=errors,
                    AL=vm.reg_read(ux.UC_X86_REG_RAX)&255,output_hex=bytes(vm.mem_read(dest,4)).hex(),error=error)
    positive=execute();negative=execute(True)
    need(positive['returned'] and positive['AL']==1 and positive['output_hex']=='ffffffff','Original source-bound override result differs')
    need(not negative['returned'] and negative['refusals'] and negative['output_hex']=='a5a5a5a5','Unknown source field bypassed')
    out.mkdir(parents=True); asm=[]
    for fn in (0x660290,0x6D2E30,0x17BF360,0x17BF410,0xBFDE30):
        p=out/f'{fn:08X}.asm';parts=n.dump(fn,p);asm.append(dict(parts=parts,source=pin(p)))
    for name,instructions in (('00666D20_leaf.asm',leaf),('00941710_thunk.asm',thunk)):
        p=out/name;p.write_text('\n'.join(f'{i.address-BASE:08X}: {i.bytes.hex()} {i.mnemonic} {i.op_str}' for i in instructions)+'\n','utf-8');asm.append(dict(source=pin(p)))
    report=dict(status='current_source_secondary_pattern_override_checked',tool=pin(_project_path(Path(__file__))),inputs=inputs,
                original_source_ref=target,source_interface_ordinal=24,nested_method=nested['methods'][7],
                actual_override_source=dict(offset=3424+0x98,raw24_hex=b[3424+0x98:3424+0x98+24].hex(),
                    owner='808034B1',selector=20,receiver_source_offset=192,method=owner['methods'][20],
                    initial_mutable_field_offset=4656,initial_mutable_field_raw4_hex='ffffffff'),
                original_instructions=checked,leaf_positive=positive,leaf_unknown_source_negative=negative,asm=asm,
                static_caller='kind28 BFDE30 current>=state290 ->17BF360 ->941710 ->source ordinal24 ->364D:7',
                static_packet='17BF360 uses queried word plus flag1; 17BF410 wordFFFFFFFF/flag1 branch returns no actor',
                boundaries=dict(original_leaf_executed=True,whole_getter_or_registry_resolver_or_dispatch_executed=False,
                    source_override_takes_precedence_if_original_dispatch_succeeds=True,
                    source_initial_sentinel_not_actual_runtime_value=True,
                    definition80_or80C37834_actual_selected=False,source_290_time_units_or_phase_meaning=False,
                    actual_spawn_or_release_or_damage_or_view=False,formal_acceptance_count_increment=0,
                    MOD_or_user_art_modified=False))
    p=out/'snare_secondary_pattern_source_contract.json';p.write_text(json.dumps(report,indent=2)+'\n','utf-8')
    print(json.dumps(dict(receipt=pin(p),original_leaf_output='FFFFFFFF',original_leaf_AL=1,
                         actual_secondary_pattern_selection=False,complete_skill_sample_verified=False)))


if __name__=='__main__':
    main()
