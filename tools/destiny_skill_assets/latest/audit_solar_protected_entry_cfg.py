"""Static symbolic control graph for one protected entry; mutable loads stay symbolic.

This never executes native instructions or a VM. Only stack/address terms in
control thunks are propagated. Every unresolved condition creates both graph
edges, and the first non-thunk instruction ends each path. No frozen mutable
memory value is read as an initialized game value.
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

def graph(n,start,limit=1024,path_limit=16):
    regs={r:('input',r) for r in ['rax','rbx','rcx','rdx','rsi','rdi','rbp','r8','r9','r10','r11','r12','r13','r14','r15']}
    regs['rsp']=0
    queue=[dict(pc=BASE+start,regs=regs,stack={0:('caller_return',)},aliases={'rsp'},rows=[],constraints=[],cmp=None)]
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
                return ('mutable_rip_load',hex(next_pc+op.mem.disp-BASE),op.size)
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
            return False
        for _ in range(limit):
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
            elif ins.mnemonic=='test' and op[0].type==x.X86_OP_REG and op[0].reg==x.X86_REG_RSP and op[1].type==x.X86_OP_IMM and op[1].imm==15:
                state['cmp']=((8+state['regs']['rsp'])&15,0);row['ABI_entry_rsp_mod16_assumption']=8
            elif ins.mnemonic=='cmp':state['cmp']=(value(op[0],pc),value(op[1],pc))
            elif ins.mnemonic.startswith('cmov') or ins.mnemonic in ('je','jne','jl','jge','jg','jle'):
                cond=ins.mnemonic[4:] if ins.mnemonic.startswith('cmov') else ins.mnemonic[1:]
                comp=state['cmp'];taken=None
                if comp and all(isinstance(v,int) for v in comp):
                    va,vb=comp;taken={'e':va==vb,'ne':va!=vb,'l':va<vb,'ge':va>=vb,'g':va>vb,'le':va<=vb}.get(cond)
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
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--start',type=lambda v:int(v,0),required=True);a=ap.parse_args()
    if a.out.exists():raise FileExistsError('Fresh static graph directory required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex(IMAGE,SHA)
    paths=graph(n,a.start)
    report=dict(schema=1,tool=pin(__file__),image=pin(IMAGE),entry_rva=hex(a.start),paths=paths,
        analysis='Static control-thunk graph; both edges of mutable comparisons retained, no mutable values inferred',
        source_only=True,native_code_executed=False,instruction_emulator_used=False,VM_run=False,GPU_run=False,MC_run=False)
    p=a.out/'protected_entry_cfg.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(p),paths=[dict(instructions=len(s['rows']),constraints=s['constraints'],stop=s['rows'][-1],reason=s['stop_reason']) for s in paths])))

if __name__=='__main__':main()
