"""Statically fold constant stack/jump thunks from the existing frozen stage3 image.

No instruction emulator, original native function, game, or GPU is executed.
Only immutable instruction bytes and symbolic register/stack terms are read.
Runtime loads, conditional branches, calls and unknown control edges remain open.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline'))]
from divinity_current_native_index import BASE,CurrentNativeIndex
from capstone import x86 as x
IMAGE=_project_path(ROOT/'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin')
SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
def pin(p):
 b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def fold(n,start,limit=1024,entry_rsp_mod16=None):
 regs={r:r+'_input' for r in ['rax','rbx','rcx','rdx','rsi','rdi','rbp','r8','r9','r10','r11','r12','r13','r14','r15']}
 regs['rsp']=0;stack_aliases={'rsp'};stack={0:'caller_return'};pc=BASE+start;rows=[];reason='instruction_limit';seen=set();known_zero=None
 def key(op):
  if op.type==x.X86_OP_MEM and op.mem.index==0:
   name=n.md.reg_name(op.mem.base)
   if name in stack_aliases:return regs[name]+op.mem.disp
  return None
 def value(op):
  if op.type==x.X86_OP_IMM:return op.imm
  if op.type==x.X86_OP_REG:
   name=n.md.reg_name(op.reg);v=regs.get(name,name+'_unknown')
   return ('stack_address',v)if name in stack_aliases else v
  k=key(op)
  return stack.get(k,'stack_'+str(k)+'_unknown') if k is not None else 'runtime_memory'
 def put(op,v):
  if op.type==x.X86_OP_REG:
   name=n.md.reg_name(op.reg)
   if isinstance(v,tuple)and v[0]=='stack_address':regs[name]=v[1];stack_aliases.add(name)
   else:regs[name]=v;stack_aliases.discard(name)
   return True
  k=key(op)
  if k is not None:stack[k]=v;return True
  return False
 for _ in range(limit):
  signature=(pc,regs['rsp'],tuple(sorted((k,str(v))for k,v in stack.items())))
  if signature in seen:reason='constant_control_cycle';break
  seen.add(signature)
  ins=next(n.md.disasm(n.image[pc-BASE:pc-BASE+15],pc,count=1),None)
  if ins is None:reason='undecodable';break
  op=ins.operands;row=dict(rva=hex(pc-BASE),bytes=ins.bytes.hex(),instruction=ins.mnemonic+' '+ins.op_str,abstract_rsp=regs['rsp']);rows.append(row);pc+=ins.size
  if ins.mnemonic in ['mov','movabs','movupd','movups','movaps','movdqa','movdqu']:
   v=value(op[1])
   if v=='runtime_memory' or not put(op[0],v):reason='runtime_memory_instruction';break
  elif ins.mnemonic=='lea':
   m=op[1].mem;v=None
   if m.base==x.X86_REG_RIP:v=pc+m.disp
   elif m.index==0:
    name=n.md.reg_name(m.base);q=regs.get(name);v=q+m.disp if isinstance(q,int)else None
    if v is not None and name in stack_aliases:v=('stack_address',v)
   if v is None:reason='nonconstant_lea';break
   put(op[0],v)
  elif ins.mnemonic=='push':
   v=value(op[0]);regs['rsp']-=8;stack[regs['rsp']]=v
  elif ins.mnemonic=='pop':
   v=stack.get(regs['rsp'],'stack_unknown');put(op[0],v);regs['rsp']+=8
  elif ins.mnemonic=='xchg':
   a,b=value(op[0]),value(op[1])
   if not put(op[0],b)or not put(op[1],a):reason='nonstack_exchange';break
  elif ins.mnemonic in ['add','sub'] and op[0].type==x.X86_OP_REG and op[0].reg==x.X86_REG_RSP and op[1].type==x.X86_OP_IMM:
   regs['rsp']+=op[1].imm*(1 if ins.mnemonic=='add'else -1)
  elif ins.mnemonic=='test' and op[0].type==x.X86_OP_REG and op[0].reg==x.X86_REG_RSP and op[1].type==x.X86_OP_IMM and op[1].imm==15 and entry_rsp_mod16 is not None:
   known_zero=((entry_rsp_mod16+regs['rsp'])&15)==0;row['constant_abi_alignment_zero']=known_zero
  elif ins.mnemonic=='cmp' and isinstance(value(op[0]),int)and isinstance(value(op[1]),int):
   known_zero=value(op[0])==value(op[1]);row['constant_comparison_equal']=known_zero
  elif ins.mnemonic in ['cmove','cmovne']and known_zero is not None:
   taken=known_zero if ins.mnemonic=='cmove'else not known_zero;row['constant_conditional_move_taken']=taken
   if taken:put(op[0],value(op[1]))
  elif ins.mnemonic in ['je','jne'] and known_zero is not None and op[0].type==x.X86_OP_IMM:
   taken=known_zero if ins.mnemonic=='je'else not known_zero;row['constant_abi_branch_taken']=taken
   if taken:pc=op[0].imm
   known_zero=None
  elif ins.mnemonic=='jmp':
   v=value(op[0]);row['resolved_target']=hex(v-BASE)if isinstance(v,int)else v
   if not isinstance(v,int):reason='unresolved_indirect_control';break
   if not BASE<=v<BASE+len(n.image):reason='target_outside_image';break
   pc=v
  elif ins.mnemonic=='ret':
   v=stack.get(regs['rsp'],'stack_unknown');regs['rsp']+=8;row['resolved_target']=hex(v-BASE)if isinstance(v,int)else v
   if not isinstance(v,int):reason='runtime_return';break
   pc=v
  elif ins.mnemonic in ['nop','endbr64']:pass
  else:reason='non_thunk_instruction';break
 return dict(start_rva=hex(start),instructions=rows,stop_reason=reason,stop_rva=rows[-1]['rva']if rows else None,abstract_registers=regs,abstract_stack={str(k):v for k,v in stack.items()})
def main():
 a=argparse.ArgumentParser(description=__doc__);a.add_argument('--out',type=Path,required=True);a.add_argument('--start',action='append',required=True,type=lambda s:int(s,0));a.add_argument('--entry-rsp-mod16',type=int,choices=[0,8]);o=a.parse_args()
 if o.out.exists():raise ValueError('Fresh output required')
 n=CurrentNativeIndex(IMAGE,SHA);o.out.mkdir(parents=True)
 result=dict(schema=1,tool=pin(_project_path(Path(__file__))),image=pin(IMAGE),analysis='constant control thunk folding only',entry_rsp_mod16_assumption=o.entry_rsp_mod16,native_code_executed=False,instruction_emulator_used=False,MC_run=False,GPU_run=False,traces=[fold(n,s,entry_rsp_mod16=o.entry_rsp_mod16)for s in o.start])
 for t in result['traces']:
  at=int(t['stop_rva'],16);t['unfollowed_stop_window']=[dict(rva=hex(i.address-BASE),bytes=i.bytes.hex(),instruction=i.mnemonic+' '+i.op_str)for i in n.md.disasm(n.image[at:at+256],BASE+at)]
 p=o.out/'static_control.json';p.write_text(json.dumps(result,indent=2)+'\n',encoding='utf8')
 for t in result['traces']:
  p=o.out/(t['start_rva']+'.asm');p.write_text('\n'.join(r['rva']+': '+r['instruction']+(' ; constant edge '+r['resolved_target']if 'resolved_target'in r else'')for r in t['instructions'])+'\n',encoding='utf8')
 print(json.dumps(dict(report=pin(o.out/'static_control.json'),traces=[dict(start=t['start_rva'],instructions=len(t['instructions']),stop=t['stop_reason'],at=t['stop_rva'])for t in result['traces']])))
if __name__=='__main__':main()
