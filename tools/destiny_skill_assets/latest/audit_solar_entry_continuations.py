"""Bounded static def-use graph for existing Solar protected entry snapshots.

Only symbolic terms are propagated; no memory image is modified. Mutable image
loads are never materialized as values. Arithmetic retains expression terms,
both unknown branches are retained, and native calls/unknown indirect control
stop. Known original business prologues are explicit terminal boundaries.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, copy, hashlib, json, sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline'))]
from divinity_current_native_index import BASE,CurrentNativeIndex
from capstone import x86 as x
IMAGE=_project_path(ROOT/'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin')
SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'

def pin(p):
    b=_project_path(Path(p)).read_bytes();return dict(path=str(_project_path(Path(p)).resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def canonical(name):
    aliases={'eax':'rax','ebx':'rbx','ecx':'rcx','edx':'rdx','esi':'rsi','edi':'rdi','ebp':'rbp','esp':'rsp'}
    if name in aliases:return aliases[name]
    if name.startswith('r') and name.endswith('d') and name[1:-1].isdigit():return name[:-1]
    return name

BUSINESS_PROLOGUES={0x7109A9B,0x8E215D6,0x147E085,0x4E125D8,0xBDE46E,0xBDE47D}

def graph(n,start,limit=4096,path_limit=32):
    regs={r:('input',r) for r in ['rax','rbx','rcx','rdx','rsi','rdi','rbp','r8','r9','r10','r11','r12','r13','r14','r15']}
    regs['rsp']=0
    queue=[dict(pc=BASE+start,regs=regs,stack={0:('caller_return',)},rip_terms={},aliases={'rsp'},rows=[],constraints=[],cmp=None)]
    paths=[]
    while queue:
        state=queue.pop(0); seen=set(); reason='instruction_limit'
        def key(op):
            if op.type==x.X86_OP_MEM and op.mem.index==0:
                name=canonical(n.md.reg_name(op.mem.base))
                if name in state['aliases']:return state['regs'][name]+op.mem.disp
            return None
        def value(op,next_pc):
            if op.type==x.X86_OP_IMM:return op.imm
            if op.type==x.X86_OP_REG:
                name=canonical(n.md.reg_name(op.reg));v=state['regs'].get(name,('input',name))
                if name in state['aliases']:return ('stack_address',v)
                return v & ((1<<(op.size*8))-1) if isinstance(v,int) else v
            if op.type==x.X86_OP_MEM and op.mem.base==x.X86_REG_RIP:
                addr=hex(next_pc+op.mem.disp-BASE)
                return state['rip_terms'].get(addr,('mutable_rip_load',addr,op.size))
            k=key(op)
            return state['stack'].get(k,('unknown_stack',k)) if k is not None else ('nonstack_load',)
        def put(op,v):
            if op.type==x.X86_OP_REG:
                name=canonical(n.md.reg_name(op.reg))
                if isinstance(v,tuple) and v[0]=='stack_address':state['regs'][name]=v[1];state['aliases'].add(name)
                else:state['regs'][name]=v;state['aliases'].discard(name)
                return True
            k=key(op)
            if k is not None:state['stack'][k]=v;return True
            if op.type==x.X86_OP_MEM and op.mem.base==x.X86_REG_RIP:
                state['rip_terms'][hex(pc+op.mem.disp-BASE)]=v;return True
            return False
        for _ in range(limit):
            if state['pc']-BASE in BUSINESS_PROLOGUES:
                reason='original_business_prologue_boundary';break
            sig=(state['pc'],str(state['regs']),str(state['stack']),str(state['cmp']))
            if sig in seen:reason='static_control_cycle';break
            seen.add(sig)
            ins=next(n.md.disasm(n.image[state['pc']-BASE:state['pc']-BASE+15],state['pc'],count=1),None)
            if ins is None:reason='undecodable';break
            pc=state['pc']+ins.size;op=ins.operands
            row=dict(rva=hex(ins.address-BASE),bytes=ins.bytes.hex(),instruction=ins.mnemonic+' '+ins.op_str)
            state['rows'].append(row);state['pc']=pc
            if ins.mnemonic in ('mov','movabs','movupd','movups','movaps','movdqa','movdqu'):
                v=value(op[1],pc)
                if v==('nonstack_load',) or not put(op[0],v):reason='nonstack_business_memory';break
            elif ins.mnemonic=='lea':
                m=op[1].mem;name=canonical(n.md.reg_name(m.base));q=state['regs'].get(name)
                if m.base==x.X86_REG_RIP:v=pc+m.disp
                elif not m.index and isinstance(q,int):v=('stack_address',q+m.disp) if name in state['aliases'] else q+m.disp
                else:reason='nonconstant_address';break
                put(op[0],v)
            elif ins.mnemonic=='push':
                v=value(op[0],pc);state['regs']['rsp']-=8;state['stack'][state['regs']['rsp']]=v
            elif ins.mnemonic=='pop':
                put(op[0],state['stack'].get(state['regs']['rsp'],('unknown_stack',state['regs']['rsp'])));state['regs']['rsp']+=8
            elif ins.mnemonic=='xchg':
                va,vb=value(op[0],pc),value(op[1],pc)
                if not put(op[0],vb) or not put(op[1],va):reason='nonstack_exchange';break
            elif ins.mnemonic in ('add','sub') and op[0].type==x.X86_OP_REG and canonical(n.md.reg_name(op[0].reg))=='rsp' and op[1].type==x.X86_OP_IMM:
                state['regs']['rsp']+=op[1].imm*(1 if ins.mnemonic=='add' else -1)
            elif ins.mnemonic=='xor' and op[0].type==x.X86_OP_REG and op[1].type==x.X86_OP_REG:
                va,vb=value(op[0],pc),value(op[1],pc)
                put(op[0],0 if op[0].reg==op[1].reg else ('xor',va,vb))
                state['cmp']=None
            elif ins.mnemonic in ('imul','add','sub','xor','and','or','shl','shr','sar') and len(op)==2:
                va,vb=value(op[0],pc),value(op[1],pc)
                if va==('nonstack_load',) or vb==('nonstack_load',) or not put(op[0],(ins.mnemonic,va,vb)):
                    reason='nonstack_protection_dataflow';break
                state['cmp']=None
            elif ins.mnemonic=='neg' and len(op)==1:
                if not put(op[0],('neg',value(op[0],pc))):reason='nonstack_protection_dataflow';break
                state['cmp']=None
            elif ins.mnemonic=='div' and len(op)==1:
                numerator=(state['regs']['rdx'],state['regs']['rax']);denominator=value(op[0],pc)
                state['regs']['rax']=('quotient',numerator,denominator)
                state['regs']['rdx']=('remainder',numerator,denominator)
                state['cmp']=None
            elif ins.mnemonic=='test' and op[0].type==x.X86_OP_REG and op[0].reg==x.X86_REG_RSP and op[1].type==x.X86_OP_IMM and op[1].imm==15:
                state['cmp']=((8+state['regs']['rsp'])&15,0);row['ABI_entry_rsp_mod16_assumption']=8
            elif ins.mnemonic=='test' and op[0].type==x.X86_OP_REG and op[1].type==x.X86_OP_REG and op[0].reg==op[1].reg:
                state['cmp']=(value(op[0],pc),0)
            elif ins.mnemonic=='cmp':state['cmp']=(value(op[0],pc),value(op[1],pc))
            elif ins.mnemonic.startswith('cmov') or ins.mnemonic in ('je','jne','jl','jge','jg','jle','ja','jae','jb','jbe'):
                cond=ins.mnemonic[4:] if ins.mnemonic.startswith('cmov') else ins.mnemonic[1:]
                comp=state['cmp'];taken=None
                if comp and all(isinstance(v,int) for v in comp):
                    va,vb=comp;taken={'e':va==vb,'ne':va!=vb,'l':va<vb,'ge':va>=vb,'g':va>vb,'le':va<=vb,'a':va>vb,'ae':va>=vb,'b':va<vb,'be':va<=vb}.get(cond)
                if taken is None:
                    if len(paths)+len(queue)>=path_limit:reason='path_limit';break
                    other=copy.deepcopy(state);other['constraints'].append(dict(comparison=comp,condition=cond,taken=False))
                    state['constraints'].append(dict(comparison=comp,condition=cond,taken=True));queue.append(other);taken=True
                    row['symbolic_condition_fork']=True
                if taken:
                    if ins.mnemonic.startswith('cmov'):put(op[0],value(op[1],pc))
                    else:state['pc']=op[0].imm
                row['condition_taken']=taken
            elif ins.mnemonic in ('jmp','ret'):
                if ins.mnemonic=='jmp':v=value(op[0],pc)
                else:v=state['stack'].get(state['regs']['rsp'],('unknown_return',));state['regs']['rsp']+=8
                if not isinstance(v,int):reason='unknown_control';break
                if not BASE<=v<BASE+len(n.image):reason='outside_image';break
                row['resolved_target_rva']=hex(v-BASE);state['pc']=v
            elif ins.mnemonic in ('nop','endbr64'):pass
            else:reason='non_thunk_instruction';break
        state['stop_reason']=reason;state['next_pc']=hex(state.pop('pc')-BASE)
        state['aliases']=sorted(state['aliases']);paths.append(state)
    return paths

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    if a.out.exists():raise FileExistsError('Fresh static graph directory required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex(IMAGE,SHA);stage2=CurrentNativeIndex()
    recovery=_project_path(ROOT/'build/divinity-world-cage-20261008/current-native-review/current-native-recovery-receipt.json')
    provenance=_project_path(ROOT/'build/current-native-bootstrap-followup-20261011/bootstrap_followup_receipt.json')
    first=json.loads(recovery.read_text(encoding='utf-8-sig'));continued=json.loads(provenance.read_text(encoding='utf-8-sig'))
    if continued['executable_sha256']!=first['executable_sha256'] or continued['initial_image_sha256']!=stage2.sha256 or continued['continued_image_sha256']!=n.sha256:
        raise ValueError('Existing snapshot provenance mismatch')
    entries=[]
    for start in (0xBD3950,0xBD7680,0xBD8690,0xBDE460,0xBE76B0):
        paths=graph(n,start)
        for s in paths:
            stop=int(s['rows'][-1]['rva'],16)
            s['unfollowed_stop_window']=[dict(rva=hex(i.address-BASE),bytes=i.bytes.hex(),instruction=i.mnemonic+' '+i.op_str)for i in n.md.disasm(n.image[stop:stop+128],BASE+stop)]
        entries.append(dict(entry_rva=hex(start),paths=paths))
    artifacts=[];prologues=[]
    for name,start,end,continuation in (
        ('BD3950',0x7109A9B,0x7109B3C,0xBD39EC),
        ('BD7680',0x8E215D6,0x8E21697,0xBD773C),
        ('BD8690',0x147E085,0x147E14E,0xBD8750),
        ('BE76B0',0x4E125D8,0x4E12626,0xBE76F9)):
        rows=list(n.md.disasm(n.image[start:end],BASE+start));p=a.out/'asm'/f'{name}-original-business-prologue.asm';p.parent.mkdir(exist_ok=True)
        p.write_text('\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}'for i in rows)+'\n',encoding='utf8')
        artifacts.append(pin(p));prologues.append(dict(function=name,start_rva=hex(start),end_rva_exclusive=hex(end),
            sha256=hashlib.sha256(n.image[start:end]).hexdigest(),stage2_bytes_equal=stage2.image[start:end]==n.image[start:end],
            original_code_continuation=hex(continuation),protected_entry_reachability_proven=False))
    for rva in (0xBE76B0,0xBDA0E0,0xBE4500,0xBD3950,0xBDE460):
        p=a.out/'asm'/f'stage2-{rva:08x}.asm';stage2.dump(rva,p);artifacts.append(pin(p))
    raw=_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80A5A754.bin'));blob=raw.read_bytes();definition=3312
    java=[_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability'/name) for name in ('NativeSolarTargetClock.java','NativeSolarLifecycleReferences.java')]
    report=dict(schema=1,tool=pin(__file__),primary_image=pin(stage2.path),existing_continued_image=pin(IMAGE),
        provenance_receipts=[pin(recovery),pin(provenance)],executable_sha256=first['executable_sha256'],file_version=first['file_version'],
        existing_snapshot_uninitialized=not continued['current_game_initialized'],new_snapshot_generated=False,
        source=pin(raw),definition_offset=definition,
        raw_terminal9_definition1D0=blob[definition+0x1D0:definition+0x1E0].hex(),
        raw_pending1_definition240=blob[definition+0x240:definition+0x250].hex(),
        hash64_resolution_receipt=pin('E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/a77f_direct_reference_findings.json'),
        recovered_business_prologues=prologues,
        business_abi={
            'BD3950':{'rcx':'owner','rdx':'target','r8':'terminal9 payload','r9':'original contact action context','stack_argument5':'caller context at original rsp+28'},
            'BD7680':{'rcx':'owner','rdx':'target','r8':'original contact/result input','r9':'original extra caller input'},
            'BD8690':{'rcx':'owner','rdx':'output dispatch mask','r8':'target','r9':'original contact record','stack_argument5':'selected action29CF','stack_argument6':'extra original caller input'},
            'BE76B0':{'rcx':'owner','rdx':'target','r8d':'caller handle','pending1':'BE7855/BDA9A0 gate','pending2':'BE7A39 finish','pending3':'BE770B special owner branch','other':'original return true'}},
        distinct_source_paths={
            'terminal9_A752':'BD8690 reverse list -> BDE460 kind9 target358 bit2-mask4 gate -> BD3950 payload8 handle==-1 -> definition1D0 -> original downstream calls',
            'pending1_A7BD':'BE0F80 flags160 bit19 and nonzeroC0 -> BE76B0 pending1 -> BDA9A0 -> owner authority -> choose targetF0 or definition240 -> optional valid D0 override -> BDA0E0 flags160 bit8/authority gate -> BE4500 -> original reference/owner checks -> CD2DC0 -> CCFB00 -> BE4E6F call641D60',
            'pending2':'BE76B0 pending2 goes to BE7A39 and does not enter its definition240 selection branch'},
        implementations=[pin(p)for p in java],entries=entries,artifacts=artifacts,
        analysis='Bounded static def-use graph only. Unknown predicates and arithmetic remain symbolic. Potential paths are not feasibility proofs. No mutable snapshot value is treated as an initialized game value.',
        unresolved=['Five protected entry prefixes are not proven to reach their original business bodies; BDE460 relocated prefix remains unfound.',
            'BE4500 protected prefix and complete actor publication inputs remain open.',
            'Original targetF0 initializer, owner authority, contact producer, modifier predicates and creation success are required runtime inputs.'],
        source_only=True,native_code_executed=False,instruction_emulator_used=False,VM_run=False,GPU_run=False,MC_run=False,individual_effect_test_run=False,compiled=False,packaged=False)
    p=a.out/'entry_continuation_contract.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(p),business_prologues=prologues,entries=[dict(rva=e['entry_rva'],paths=len(e['paths']),stops=[s['stop_reason']for s in e['paths']])for e in entries])))

if __name__=='__main__':main()
