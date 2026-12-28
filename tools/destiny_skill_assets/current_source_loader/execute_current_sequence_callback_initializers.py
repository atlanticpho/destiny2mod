"""Execute original AF7D90 and its closed copy leaf in an isolated current VM.

This initializes five sequence callback records using the complete legal entry,
not invented table entries. It does not execute a game sequence or activation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
import hashlib,json,struct,sys
from pathlib import Path
sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(ROOT/'build/weapon-tools/python'))]
import unicorn as u
import unicorn.x86_const as ux
from divinity_current_native_index import CurrentNativeIndex,BASE
IMAGE='build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
PRIOR='build/current-thunderclap-sequence-20261011/root_replay/thunderclap_sequence_contract.json'
PRIOR_SHA='986c115f7102b6055bb05318d1a92556d2602e94ec01a878d973c560d1635656'
TABLE=0x32AA5A0
KINDS=(0x12,0x13,0x14,0x35,0x4A)
STACK,STOP=0x220000000,0x230000000

def need(c,m):
    if not c:raise ValueError(m)

def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def pin(p):return dict(path=str(p.resolve()),bytes=p.stat().st_size,sha256=sha(p))
def inside(a,size,lo,hi):return lo<=a<a+size<=hi

def execute(n,fill):
    e=n.entry(0xAF7D90);need(e is not None and n.owners[e[0]]==0xAF7D90,'Initializer ownership differs')
    parts=n.groups[0xAF7D90]
    need(parts==[(0xAF7D90,0xAF7F1C,0x2599BD4)],'Full original initializer extent differs')
    leaf=list(n.md.disasm(n.image[0x10F0340:0x10F038E],BASE+0x10F0340))
    need(leaf and leaf[-1].address+leaf[-1].size==BASE+0x10F038E and leaf[-1].mnemonic=='ret','Copy leaf closure differs')
    need(all(not i.mnemonic.startswith('j') and i.mnemonic!='call' for i in leaf),'Unexpected copy-leaf control flow')
    instructions={i.address:i for a,z,_ in parts for i in n.md.disasm(n.image[a:z],BASE+a)}
    instructions.update({i.address:i for i in leaf})
    calls=[i for i in instructions.values() if i.mnemonic=='call']
    need(len(calls)==5 and all(i.op_str=='0x1410f0340' for i in calls),'Unexpected initializer callee')
    vm=u.Uc(u.UC_ARCH_X86,u.UC_MODE_64)
    code_pages={a&~4095 for a in instructions}
    targets=[(BASE+TABLE+k*104,BASE+TABLE+(k+1)*104) for k in KINDS]
    data_pages={page for a,z in targets for page in range(a&~4095,(z+4095)&~4095,4096)}
    need(not code_pages&data_pages,'Code and table pages overlap')
    for page in sorted(code_pages|data_pages):
        vm.mem_map(page,4096);vm.mem_write(page,n.image[page-BASE:page-BASE+4096])
        vm.mem_protect(page,4096,u.UC_PROT_READ|(u.UC_PROT_EXEC if page in code_pages else u.UC_PROT_WRITE))
    vm.mem_map(STACK,0x10000);vm.mem_write(STACK,bytes([fill])*0x10000)
    vm.mem_map(STOP,4096,u.UC_PROT_READ|u.UC_PROT_EXEC)
    rsp=STACK+0x8000-8;vm.mem_write(rsp,struct.pack('<Q',STOP))
    known=set(range(rsp,rsp+8));written=set();reads=[];writes=[];counts=Counter()
    for register in (ux.UC_X86_REG_RBX,ux.UC_X86_REG_RBP):vm.reg_write(register,int.from_bytes(bytes([fill])*8,'little'))
    vm.reg_write(ux.UC_X86_REG_RSP,rsp)
    def code(v,a,size,_):
        need(a in instructions and instructions[a].size==size,'Unknown executed instruction')
        counts[f'{a-BASE:08X}']+=1
    def memory(v,access,a,size,value,_):
        write=access==u.UC_MEM_WRITE
        row=dict(rva=f'{v.reg_read(ux.UC_X86_REG_RIP)-BASE:08X}',address=f'{a:X}',bytes=size)
        if inside(a,size,STACK,STACK+0x10000):
            if write:known.update(range(a,a+size))
            else:need(all(q in known for q in range(a,a+size)),'Uninitialized stack read rejected')
        else:
            need(write and any(inside(a,size,lo,hi) for lo,hi in targets),'Unexpected nonstack memory read/write')
            written.update(range(a,a+size));writes.append(row)
        if not write:reads.append(row)
    vm.hook_add(u.UC_HOOK_CODE,code);vm.hook_add(u.UC_HOOK_MEM_READ|u.UC_HOOK_MEM_WRITE,memory)
    vm.emu_start(BASE+0xAF7D90,STOP,count=10000)
    need(vm.reg_read(ux.UC_X86_REG_RIP)==STOP,'Full original initializer did not return')
    records=[]
    for kind,(a,z) in zip(KINDS,targets):
        need(all(q in written for q in range(a,z)),'Callback record not completely written')
        raw=bytes(vm.mem_read(a,104))
        values=struct.unpack('<13Q',raw)
        records.append(dict(kind=kind,table_offset=kind*104,raw104_hex=raw.hex(),
            qwords={f'{i*8:02X}':f'{v:016X}' for i,v in enumerate(values)},sha256=hashlib.sha256(raw).hexdigest()))
    return dict(stack_fill_hex=f'{fill:02X}',returned=True,original_instructions=sum(counts.values()),
        instruction_counts=dict(counts),stack_read_count=len(reads),output_writes=writes,records=records,
        read_before_write_stack_reads=0,host_callbacks_or_adapted_callees=[])

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',required=True,type=Path)
    out=ap.parse_args().out.resolve();need(not out.exists(),'Preserve existing output')
    need(sha(_project_path(ROOT/PRIOR))==PRIOR_SHA,'Current sequence source contract differs')
    n=CurrentNativeIndex(_project_path(ROOT/IMAGE),IMAGE_SHA)
    runs=[execute(n,fill) for fill in (0xA5,0x5A)]
    need([r['raw104_hex'] for r in runs[0]['records']]==[r['raw104_hex'] for r in runs[1]['records']],
        'Output depends on initial ABI filler')
    kind12=runs[0]['records'][0]
    expected={0x08:0x17EB4E0,0x10:0x17EB4D0,0x18:0x17EB480,0x30:0x17EB530,0x38:0x10F0E20}
    for off,rva in expected.items():need(int(kind12['qwords'][f'{off:02X}'],16)==BASE+rva,'Original callback target differs')
    out.mkdir(parents=True)
    n.dump(0xAF7D90,out/'00AF7D90.asm')
    leaf=list(n.md.disasm(n.image[0x10F0340:0x10F038E],BASE+0x10F0340))
    (out/'010F0340_closed_leaf.asm').write_text('\n'.join(f'{i.address-BASE:08X}: {i.bytes.hex()} {i.mnemonic} {i.op_str}' for i in leaf)+'\n','utf-8')
    result=dict(status='current_original_five_sequence_callback_records_initialized',tool=pin(_project_path(Path(__file__))),
        inputs={IMAGE:pin(_project_path(ROOT/IMAGE)),PRIOR:pin(_project_path(ROOT/PRIOR))},source_version='245048.26.10.05.2202.v500_live.main',
        original_entry='00AF7D90',whole_entry_through_return=True,copy_leaf='010F0340..010F038E',
        table_rva=f'{TABLE:08X}',record_bytes=104,kinds=list(KINDS),runs=runs,
        A5_5A_outputs_byte_equal=True,original_table_snapshot_cold_bytes_preserved=True,
        boundary=dict(complete_sequence_or_work_start_or_update_executed=False,actual_activation=False,
            actual_view_or_release_or_damage_or_time_units=False,game_cache_or_live_actor_filled=False,
            MOD_or_user_assets_modified=False,formal_acceptance_count_increment=0))
    p=out/'sequence_callback_initializer_contract.json';p.write_text(json.dumps(result,indent=2)+'\n','utf-8')
    print(json.dumps(dict(receipt=pin(p),kinds=list(KINDS),instructions_per_run=[r['original_instructions'] for r in runs],full_sequence_executed=False)))

if __name__=='__main__':main()
