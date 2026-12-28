"""Current group-prefix and empty mapping experiments; never a typed rig bridge.

Only original 245048 instructions at 1414290 / 14143B0 execute. The former
receives the count/absolute-pointer pair D80F70 constructs from its rig getter.
Here that pair is explicitly built from the independently extracted B5F+A8
source array; this does not prove the game's getter returned that source type.
The latter receives a real clip+150 header and its rig's real, empty map+8.
No resource cache, game, host DLL, old decoder, or animation export is used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
import sys
from collections import defaultdict, Counter

PROJECT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
import capstone
import unicorn
from unicorn import x86_const as ux
from divinity_current_native_index import BASE, CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import resource
from trace_action_graph import typed

OUT = _project_path(Path(__file__)).resolve().parent
ROOT = _project_path(PROJECT / 'art/abilities/d2_skills_245048_20261010')
IMAGE = _project_path(PROJECT / 'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin')
FUNCTIONS = (0x1414290, 0x14143B0, 0xA55D80, 0xA4E750, 0x518D30, 0x519B40, 0x51D730)
SOURCE, RIG, MAP, CONTEXT, STACK, STOP = (0x200000000, 0x210000000, 0x220000000, 0x230000000, 0x240000000, 0x250000000)
EXPECTED = {
 0xD81249:'mov rax, qword ptr [r14 + 0xb0]', 0xD81255:'lea rcx, [rax + 0xc0]',
 0xD8125C:'add rcx, r14', 0xD81263:'movsxd rax, dword ptr [r14 + 0xa8]',
 0xD8126A:'mov qword ptr [rsp + 0x70], rax', 0xD81273:'mov qword ptr [rsp + 0x78], rcx',
 0xD812A9:'lea rdx, [rsp + 0x70]', 0xD812C2:'call 0x14051d730',
 0x51D79A:'mov qword ptr [rsp + 0x28], rdx', 0x51D7A5:'call 0x14051ad70',
 0x51ADA9:'mov rax, qword ptr [rbp + 0x10428]', 0x51ADE1:'mov qword ptr [rbp + 0x70], rax',
 0x51B34E:'mov r8, qword ptr [rbp + 0x70]', 0x51B360:'mov r9, rbx',
 0x51B379:'call 0x140a55d80', 0xA55D84:'call 0x141414290',
 0x519BAB:'mov qword ptr [rcx + 0x50], r8', 0x518EA2:'mov rcx, qword ptr [r13 + 0x50]',
 0x518EB4:'call 0x140a4e750', 0xA4E76E:'cmp dword ptr [rcx + 0xe8], -1',
 0xA4E7A8:'mov r8d, dword ptr [r14 + 0xe8]', 0xA4E80A:'lea rdx, [rdi + 8]',
 0xA4E82E:'add rcx, 0x150', 0xA4E835:'call 0x1414143b0',
 0xA4E855:'imul rdx, rax, 0x38', 0x14143BA:'mov r14d, dword ptr [rdx]',
 0x14143C9:'jle 0x1414144b5', 0x14144B5:'mov eax, 0xffffffff',
 0x1414296:'mov rax, qword ptr [r9 + 0x178]', 0x14142A0:'movsxd rcx, dword ptr [r9 + 0x170]',
 0x14142E2:'mov ecx, dword ptr [rax + rcx*8]', 0x14142E5:'cmp dword ptr [r9 + rdx*8], ecx',
 0x14142EB:'movsx ecx, word ptr [r9 + rdx*8 + 4]', 0x14142F4:'add r10d, ecx',
 0x1414304:'lea ecx, [rsi + 1]', 0x141430F:'cmovle r10d, ecx',
}


def sha(data): return hashlib.sha256(data).hexdigest()


class LeafVM:
 def __init__(self, n, rig, map_bytes):
  self.n=n; self.u=unicorn.Uc(unicorn.UC_ARCH_X86,unicorn.UC_MODE_64)
  self.ins={};pages=set();self.total=0;self.count=0;self.reads=Counter();self.allowed=[]
  for f in (0x1414290,0x14143B0):
   for a,b,_ in n.groups[f]:
    pages.update(range((BASE+a)&~4095,(BASE+b+4095)&~4095,4096))
    for i in n.md.disasm(n.image[a:b],BASE+a):self.ins[i.address]=i
  for page in sorted(pages):
   self.u.mem_map(page,4096,unicorn.UC_PROT_ALL);self.u.mem_write(page,n.image[page-BASE:page-BASE+4096]);self.u.mem_protect(page,4096,unicorn.UC_PROT_READ|unicorn.UC_PROT_EXEC)
  for at,size in ((SOURCE,0x100000),(RIG,(len(rig)+4095)&~4095),(MAP,4096),(CONTEXT,4096),(STACK,0x10000),(STOP,4096)):self.u.mem_map(at,size)
  self.u.mem_write(RIG,rig);self.u.mem_write(MAP,map_bytes)
  self.u.mem_protect(RIG,(len(rig)+4095)&~4095,unicorn.UC_PROT_READ);self.u.mem_protect(MAP,4096,unicorn.UC_PROT_READ)
  self.u.hook_add(unicorn.UC_HOOK_CODE,self.code);self.u.hook_add(unicorn.UC_HOOK_MEM_READ|unicorn.UC_HOOK_MEM_WRITE,self.memory)
 def code(self,u,at,size,_):
  if at==STOP:u.emu_stop();return
  if at not in self.ins:raise ValueError(f'Unadmitted current instruction {at-BASE:X}')
  self.total+=1;self.count+=1
 def memory(self,u,access,at,size,value,_):
  write=access==unicorn.UC_MEM_WRITE
  if STACK<=at<at+size<=STACK+0x10000:return
  if not write and any(a<=at<at+size<=b for a,b in self.allowed):self.reads[f'{at:X}+{size}']+=1;return
  raise ValueError(f'Unadmitted {"write" if write else "read"} {at:X}+{size} at {u.reg_read(ux.UC_X86_REG_RIP)-BASE:X}')
 def call(self,f,clip,regs,allowed):
  if len(clip)>0x100000:raise ValueError('Clip exceeds admitted scratch source map')
  self.u.mem_write(SOURCE,clip);self.u.mem_write(STACK,bytes(0x10000));self.count=0;self.reads=Counter();self.allowed=allowed
  for name in ('RAX','RBX','RCX','RDX','RSI','RDI','RBP',*('R'+str(i) for i in range(8,16))):self.u.reg_write(getattr(ux,'UC_X86_REG_'+name),0)
  rsp=STACK+0xF008;self.u.reg_write(ux.UC_X86_REG_RSP,rsp);self.u.mem_write(rsp,struct.pack('<Q',STOP))
  for name,value in regs.items():self.u.reg_write(getattr(ux,'UC_X86_REG_'+name),value)
  self.u.emu_start(BASE+f,STOP,count=20000)
  if self.u.reg_read(ux.UC_X86_REG_RIP)!=STOP:raise ValueError('Original current leaf did not return within bound')
  result=self.u.reg_read(ux.UC_X86_REG_EAX)
  return dict(result_signed_i32=result if result<0x80000000 else result-0x100000000,instruction_count=self.count,read_addresses=dict(sorted(self.reads.items())))


def main():
 global ROOT, OUT
 parser=argparse.ArgumentParser(description=__doc__)
 parser.add_argument('--out',type=Path,required=True,help='Existing extracted current bundle root')
 args=parser.parse_args();ROOT=args.out.resolve();OUT=_project_path(ROOT/'current_source_groups_followup');OUT.mkdir(parents=True,exist_ok=True)
 n=CurrentNativeIndex(IMAGE);s=CurrentSchemaIndex(n)
 inputs={_project_path(ROOT/'source_lock_extended.json'):'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
  _project_path(ROOT/'current_control_rig_probe.json'):'e6f57f3c8febd144fadea612ea9a616e030819cccaf61e0376a340da745f6e17',
  _project_path(ROOT/'raw/80C3AC72.bin'):'16bd0c418d04074380d6dfe59e6f1bfcabe6a60067eea5cbe7683e5666721048',
  _project_path(ROOT/'raw/80C3A79C.bin'):'96a3042a3c919c2a0f0a9c00cdf9593dc4e9d6af972950d914ff3ebbc01e9a70'}
 for path,digest in inputs.items():
  if sha(path.read_bytes())!=digest:raise ValueError('Current frozen evidence differs '+str(path))
 functions=[];instructions={};artifacts=[];asm=OUT/'asm';asm.mkdir(exist_ok=True)
 for f in (*FUNCTIONS,0xD80F70,0x51AD70):
  parts=n.groups[f];lines=[]
  for a,b,u in parts:
   code_end=0x51CB7C if (f,a,b)==(0x51AD70,0x51CB5B,0x51CB94) else b
   decoded=list(n.md.disasm(n.image[a:code_end],BASE+a))
   if not decoded or decoded[-1].address+decoded[-1].size!=BASE+code_end:raise ValueError('Incomplete current code disassembly')
   instructions.update((i.address-BASE,i) for i in decoded)
   lines.append(f'; Original RVA {a:08X}..{b:08X}, SHA256 {sha(n.image[a:b])}')
   lines.extend(f'{i.address-BASE:08X}: {bytes(i.bytes).hex()} {i.mnemonic} {i.op_str}' for i in decoded if f not in (0xD80F70,0x51AD70) or i.address-BASE in EXPECTED)
  path=asm/f'{f:08X}.asm';path.write_text('\n'.join(lines)+'\n',encoding='utf-8');artifacts.append(dict(path=str(path.relative_to(PROJECT)),sha256=sha(path.read_bytes())))
  functions.append(dict(rva=f'{f:08X}',parts=[dict(start=f'{a:08X}',end=f'{b:08X}',unwind=f'{u:08X}',sha256=sha(n.image[a:b])) for a,b,u in parts]))
 assertions=[]
 for rva,text in EXPECTED.items():
  i=instructions[rva]
  if i.mnemonic+' '+i.op_str!=text:raise ValueError(f'Original current instruction differs {rva:X}')
  assertions.append(dict(rva=f'{rva:08X}',raw_hex=bytes(i.bytes).hex(),instruction=text))
 rig=(_project_path(ROOT/'raw/80C3AC72.bin')).read_bytes();payload=resource(rig,24)
 if payload[0]!=0x80808B5F:raise ValueError('Unexpected rig source payload')
 origin=payload[1];group_offsets=typed(rig,origin+0xA8,8,0x80808C5F)
 rig_groups=[struct.unpack_from('<IhH',rig,o) for o in group_offsets]
 map_hash=struct.unpack_from('<I',rig,origin+0xE8)[0]
 if map_hash!=0x80C3A79C:raise ValueError('Rig source raw E8 reference changed')
 map_bytes=(_project_path(ROOT/'raw/80C3A79C.bin')).read_bytes()
 if len(map_bytes)!=24 or struct.unpack_from('<QQ',map_bytes,8)!=(0,0):raise ValueError('Expected actual empty mapping source changed')
 db=sqlite3.connect(f'file:{_project_path(ROOT / "package_index.sqlite3")}?mode=ro',uri=True)
 query_rows=db.execute('SELECT * FROM entries WHERE hash=?',(map_hash,)).fetchall()
 class_rows=db.execute('SELECT class FROM entries WHERE hash=?',(map_hash,)).fetchall()
 if class_rows!=[(0x80808C51,)]:raise ValueError('Mapping package type is ambiguous')
 pool_path=_project_path(ROOT/'player_control_pool.json');pool=json.loads(pool_path.read_text('utf-8'));layouts=defaultdict(list);source_rows=[]
 tags=sorted({r.get('source_hash') or t['hash'] for r in pool['records'] for t in r['targets'] if t['class_id']=='80808BE0'})
 for tag in tags:
  path=_project_path(ROOT/'raw'/f'{tag}.bin');data=path.read_bytes();offsets=typed(data,0x170,8,0x80808C5F);groups=tuple(struct.unpack_from('<IhH',data,o) for o in offsets)
  if any(count<0 for _,count,_ in groups):raise ValueError('Negative source group count')
  layouts[groups].append(tag);source_rows.append(dict(hash=tag,sha256=sha(data),bytes=len(data),groups=[dict(hash=f'{h:08X}',signed_i16_count=c,flags_u16=flags,offset=o) for (h,c,flags),o in zip(groups,offsets)]))
 vm=LeafVM(n,rig,map_bytes);vm.u.mem_write(CONTEXT,struct.pack('<QQ',len(group_offsets),RIG+group_offsets[0]))
 rows=[]
 for groups,members in sorted(layouts.items(),key=lambda item:(-len(item[1]),item[0])):
  tag=members[0];clip=(_project_path(ROOT/'raw'/f'{tag}.bin')).read_bytes();clip_offsets=typed(clip,0x170,8,0x80808C5F)
  prefix=0;prefix_groups=0
  for target,source in zip(rig_groups,groups):
   if target[0]!=source[0]:break
   prefix+=source[1];prefix_groups+=1
  cases=[]
  for end in (0,18,48,57,71,1022):
   result=vm.call(0x1414290,clip,dict(R9=SOURCE,R8=CONTEXT,RDX=end),[(SOURCE+0x170,SOURCE+0x180),(SOURCE+clip_offsets[0],SOURCE+clip_offsets[-1]+8),(CONTEXT,CONTEXT+16),(RIG+group_offsets[0],RIG+group_offsets[-1]+8)])
   expected=min(end+1,prefix)
   if result['result_signed_i32']!=expected:raise ValueError('Actual current group-prefix leaf differs from explicit formula')
   cases.append(dict(end_channel_inclusive=end,reference_prefix_min=expected,exact_match=True,**result))
  empty=vm.call(0x14143B0,clip,dict(RCX=SOURCE+0x150,RDX=MAP+8),[(MAP+8,MAP+12),(SOURCE+0x150,SOURCE+0x160)])
  if empty['result_signed_i32']!=-1:raise ValueError('Actual current empty mapping lookup unexpectedly accepted an entry')
  rows.append(dict(source_groups=[dict(hash=f'{h:08X}',signed_i16_count=c,flags_u16=f) for h,c,f in groups],pool_sources=len(members),example_source_hash=tag,example_source_sha256=sha(clip),matching_hash_prefix_groups=prefix_groups,matching_hash_prefix_control_count=prefix,prefix_leaf_cases=cases,actual_empty_map_lookup=empty,group_hashes_do_not_identify_skill=True))
 schemas=[]
 for tag in (0x80808B5F,0x80808BE0,0x80808C51,0x80808C52,0x80808C53,0x80808C54,0x80808C55,0x80809F78):
  row=s.schema(tag);schemas.append(dict(**row,declared_fields=declared_fields(s,row)))
 report=dict(analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),current_image=dict(path=str(IMAGE.relative_to(PROJECT)),sha256=n.sha256),probe_checks_passed=True,
  evidence_inputs={str(path.relative_to(PROJECT)):digest for path,digest in inputs.items()},dependencies={str((_project_path(PROJECT/p)).relative_to(PROJECT)):sha((_project_path(PROJECT/p)).read_bytes()) for p in ('tools/weapon_pipeline/divinity_current_native_index.py','tools/weapon_pipeline/current_native_schema_index.py','tools/destiny_skill_assets/latest/probe_current_native_schemas.py','tools/destiny_skill_assets/latest/trace_player.py','tools/destiny_skill_assets/latest/trace_action_graph.py')},
  versions=dict(unicorn=unicorn.__version__,capstone=capstone.__version__),functions=functions,asserted_instructions=assertions,asm_artifacts=artifacts,schemas=schemas,
  rig_group_source=dict(hash='80C3AC72',payload_type='80808B5F',payload_offset=origin,field_offset=0xA8,element_class='80808C5F',groups=[dict(hash=f'{h:08X}',signed_i16_count=c,flags_u16=f,offset=o) for (h,c,f),o in zip(rig_groups,group_offsets)],runtime_header_harness_note='Explicit count+absolute-pointer pair derived from D81249..D81273; actual getter/source typed bridge not proven'),
  mapping_source=dict(hash=f'{map_hash:08X}',rig_raw_field_offset=origin+0xE8,raw_reference_hex=rig[origin+0xE8:origin+0xE8+8].hex(),class_id='80808C51',package_index_query_columns=[r[1] for r in db.execute('PRAGMA table_info(entries)')],package_index_query_rows=query_rows,bytes=len(map_bytes),raw_hex=map_bytes.hex(),entry_count=0,relative_pointer=0,source_E8_reflected_field_type_verified=False),
  pool_input=dict(path=str(pool_path.relative_to(PROJECT)),sha256=sha(pool_path.read_bytes()),unique_sources=len(tags),layout_count=len(layouts)),layouts=rows,source_inputs=source_rows,original_instruction_count=vm.total,
  boundaries=dict(scope='Current-byte isolated source-array mathematics and static buffer dataflow only',runtime_resource_cache_executed=False,runtime_resource_cache_invented=False,host_dll_or_game_executed=False,whole_codec_equivalence_verified=False,nonempty_mapping_entry_semantics_verified=False),
  rejected=[dict(hypothesis='72 controls imply every source group is accepted by current rig-prefix function',reason='Actual current function stops on first hash mismatch; native pool layout counts accepted here are 72, 19, 49, 0'),dict(hypothesis='Existing rig mapping resource supplies a merged-group remap',reason='Actual rig+E8 source 80C3A79C is empty and current 14143B0 returns -1 for every tested real source layout'),dict(hypothesis='Source-array math establishes runtime getter return type',reason='Harness reads actual source bytes through explicit ABI; no typed source acceptance or runtime cache executed')],
  confirmed=dict(current_group_prefix_leaf_executed=True,current_empty_map_lookup_leaf_executed=True,current_source_group_hash_prefix_formula_verified=True,current_nonempty_remap_verified=False,actual_runtime_rig_getter_returned_source_B5F_verified=False,source_to_runtime_typed_acceptance_verified=False,actual_clip_channel_to_descriptor_mapping_verified=False,control_pose_solver_verified=False,skill_animation_binding_verified=False,fp_retarget_verified=False,tp_retarget_verified=False))
 path=OUT/'source_group_probe.json';path.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
 print(json.dumps(dict(output=str(path.relative_to(PROJECT)),sha256=sha(path.read_bytes()),pool_sources=len(tags),layouts=len(rows),leaf_cases=sum(len(r['prefix_leaf_cases'])+1 for r in rows),instructions=vm.total,accepted_prefix_control_counts=[r['matching_hash_prefix_control_count'] for r in rows],solver=False,typed_bridge=False),ensure_ascii=False))


if __name__=='__main__':main()
