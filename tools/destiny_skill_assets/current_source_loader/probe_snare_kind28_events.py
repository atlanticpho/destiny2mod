"""Current named-source kind28 marker thresholds and dispatch arming chain.

Only the closed original marker lookup executes, on two exact source clips.
Kind28/update/interface/pending-dispatch connections are static evidence.
Neither actual clip selection nor projectile release is claimed.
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
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline'))]
import unicorn as uc
from unicorn import x86_const as x
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from source_named_fields import decode_interface_accessor

IMAGE='build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
PINS={
 'build/current-snare-action-publisher-20261011/run3/snare_action_publisher_contract.json':'0d14070a19962ce98557f24ef920f006d0391481b1936b2543b5cb3d53d4b8dc',
 'build/current-snare-animation-references-20261011/root_replay/snare_animation_references_contract.json':'9afee7cb1d71219676a482e5fb4c1956a9a103915c87fa30213af188215836d1',
 'build/current-snare-bomb-source-20261011/raw/80C33B64.bin':'794ca27fb608b83df621c7983fa94a2dc6b94871203e418522cdcbcb2c090d4c',
 'build/current-snare-action-publisher-20261011/nested_accessor_raw/80C36AC1.bin':'db3361e02761a9c0ecb49ed8c7d4fcb897065a7970e70764388a81f83e782dfb',
 'art/abilities/d2_skills_245048_20261010/raw/80A8A80A.bin':'ac03900fe302ecb6cdaf09374b08adf8cba466b7176cde1ebef3fb142481bcee',
 'art/abilities/d2_skills_245048_20261010/raw/80A8A8D8.bin':'d195b37f48cb8aece2b47b4794fc06d149161a864244dc9d46922ea43569a05a',
 'build/current-clip-event-followup-20261010/current_clip_event_structure_probe.json':'37f1d4aad8536ab72b4755a1251e5d1af56a3eefe3c8c38d0d2ce8efe4542fb3',
 'build/current-marker-lookup-20261010/marker_lookup_probe.json':'bad2d93b057427a4d5f01600c3638e6964472883e0ce0d831be1dc8e24653553',
}
def sha(b):return hashlib.sha256(b).hexdigest()
def need(v,m):
 if not v:raise ValueError(m)

def run(out):
 need(not out.exists(),'Use a fresh output directory')
 data={p:(_project_path(ROOT/p)).read_bytes() for p in PINS}
 for p,h in PINS.items():need(sha(data[p])==h,'Input drift: '+p)
 n=CurrentNativeIndex(_project_path(ROOT/IMAGE),IMAGE_SHA)
 source=data['build/current-snare-bomb-source-20261011/raw/80C33B64.bin']
 need(struct.unpack_from('<H',source,14816+0x10)[0]==28,'Named source kind differs')
 pointer_checks=[]
 for a,q in ((0x2891240,BASE+0x2891DD0),(0x2891DD0,BASE+0x223E278),(0x223E288,BASE+0x17BC050),(0x223E2B0,BASE+0xBFDE30)):
  need(struct.unpack_from('<Q',n.image,a)[0]==q,'Original kind28 dispatch pointer differs')
  pointer_checks.append(dict(rva=f'{a:08X}',value=hex(q),raw8_hex=n.image[a:a+8].hex()))
 need(0x2891240==0x2891160+28*8,'Kind28 index formula differs')
 regs=[r for r in registrations(n,0x6D30BC,0x6D82B9) if r['descriptor']=='0x143eb8170']
 need(len(regs)==1 and len(regs[0]['methods'])==43,'364D registry differs')
 ac=decode_interface_accessor(data['build/current-snare-action-publisher-20261011/nested_accessor_raw/80C36AC1.bin'])
 need((ac['definition_interface'],ac['instance_interface'],len(ac['entries']))==('80802BC0','80802BBF',31),'Actual source interface differs')
 joins=[]
 for ordinal,selector,callback,signature in ((0,13,0x660510,'E8760A78'),(4,17,0x660B10,'82A3BD20'),(23,6,0x662B70,'14D62F33')):
  row=ac['entries'][ordinal];method=regs[0]['methods'][selector]
  need(row['owner_schema']=='8080364D' and row['selector']==selector and int(method['callback'],16)==BASE+callback and method['signature']==signature,'Source interface consumer differs')
  joins.append(dict(source_ordinal=ordinal,source_row=row,native_method=method))
 expected={
  0x17BC0B0:'mov r15, r9',0x17BC8EC:'lea rsi, [r15 + 0x50]',0x17BC8F8:'call 0x1400b26c0',
  0x17BCCD8:'lea rcx, [r15 + 0x50]',0x17BCCDC:'call 0x1400b3250',
  0x17BCCED:'mov r8d, 1',0x17BCCFB:'call 0x140d78d70',
  0x17BCD00:'mov r8d, 0x18',0x17BCD14:'call 0x140d78d70',
  0x17BCD2C:'mov r8d, 5',0x17BCD32:'call 0x140d78d70',
  0x17BCD51:'divss xmm9, xmm0',0x17BCD56:'mulss xmm9, xmm6',
  0x17BCD74:'divss xmm8, xmm0',0x17BCD79:'mulss xmm8, xmm6',
  0x17BCD94:'divss xmm7, xmm0',0x17BCD98:'mulss xmm7, xmm6',
  0x17BCDA9:'call 0x1410d22e0',0x17BCDB1:'mov qword ptr [r15 + 0x2a0], rcx',
  0x17BCDC6:'call 0x1410d22e0',0x17BCDCE:'mov qword ptr [r15 + 0x298], rcx',
  0x17BCDE4:'call 0x1410d22e0',0x17BCDEC:'mov qword ptr [r15 + 0x2a8], rcx',
  0xBFDE76:'add qword ptr [rsi + 0x288], rax',
  0xBFE2A8:'mov rcx, qword ptr [rsi + 0x298]',0xBFE2AF:'cmp qword ptr [rsi + 0x288], rcx',
  0xBFE2B6:'jb 0x140bfe328',0xBFE2BB:'call 0x1417bfec0',
  0x17BFF59:'call 0x1409416e0',0x17C0004:'call 0x140941680',
  0x660535:'mov dword ptr [rcx + 0x27c], esi',0x66053B:'mov byte ptr [rcx + 0x260], 1',
  0x660544:'mov dword ptr [rcx + 0x264], eax',0x660599:'mov qword ptr [rbx + 0x268], rax',
  0x660C0C:'movzx eax, byte ptr [rcx + 0x260]',0x660C95:'mov byte ptr [rbx + 0x260], 0',
  0x660CA9:'addss xmm6, dword ptr [rbp + 8]',0x660D60:'movss xmm0, dword ptr [rdi - 4]',
  0x660D65:'comiss xmm0, xmm7',0x660D6E:'comiss xmm6, xmm0',0x660DE7:'lea r8, [rdi - 0x14]',
  0x660E19:'call 0x140662f20',0x660E25:'mov byte ptr [rbx + 0x260], 1',
  0x660EB9:'movss dword ptr [rbx + 0x27c], xmm6',
 }
 checked=[]
 for at,text in expected.items():
  e=n.entry(at);need(e is not None,'Unowned original instruction')
  owned={i.address-BASE:i for a,z,u in n.groups[n.owners[e[0]]] for i in n.md.disasm(n.image[a:z],BASE+a)}
  i=owned[at];need(i.mnemonic+' '+i.op_str==text,f'Instruction differs: {at:08X}')
  checked.append(dict(rva=f'{at:08X}',raw_hex=i.bytes.hex(),instruction=text,owner=f'{n.owners[e[0]]:08X}'))
 leaf=list(n.md.disasm(n.image[0x941680:0x9416AB],BASE+0x941680))
 need(leaf[-1].address+leaf[-1].size==BASE+0x9416AB and leaf[-1].mnemonic=='jmp','Wrapper leaf is not closed')
 for i in leaf:
  if i.mnemonic in ('je','jmp') and i.operands[0].type==2:need(BASE+0x941680<=i.operands[0].imm<BASE+0x9416AB,'Wrapper local branch escapes')
 need(leaf[4].op_str=='r10, 0x30' and leaf[-1].op_str=='qword ptr [r10]','Source ordinal0 dispatch differs')
 out.mkdir(parents=True);functions=[]
 for entry in (0x17BC050,0xBFDE30,0x17BFEC0,0x660510,0x660C00,0xB3250,0xD78D70):
  p=out/f'{entry:08X}.asm';parts=n.dump(entry,p)
  functions.append(dict(entry=f'{entry:08X}',parts=[dict(start=f'{a:08X}',end=f'{z:08X}',sha256=sha(n.image[a:z])) for a,z,u in parts],assembly_sha256=sha(p.read_bytes())))
 (out/'00941680_leaf.asm').write_text('\n'.join(f'{i.address-BASE:08X}: {i.bytes.hex()} {i.mnemonic} {i.op_str}' for i in leaf)+'\n')
 # Execute only exact current marker helper instructions and raw clip data.
 vm=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64);instructions={};pages=set()
 for a,z,u in n.groups[0xD78D70]:
  for i in n.md.disasm(n.image[a:z],BASE+a):
   need(i.mnemonic!='call','Original marker helper is not a leaf');instructions[i.address]=i
  pages.update(range((BASE+a)&~4095,(BASE+z+4095)&~4095,4096))
 for p in pages:vm.mem_map(p,4096);vm.mem_write(p,n.image[p-BASE:p-BASE+4096]);vm.mem_protect(p,4096,uc.UC_PROT_READ|uc.UC_PROT_EXEC)
 src=0x200000000;stk=0x210000000;dest=0x220000000;stop=0x230000000
 vm.mem_map(src,0x4000,uc.UC_PROT_READ)
 for a in (stk,dest,stop):vm.mem_map(a,4096)
 source_length=0;execs=Counter()
 def code(v,a,size,_):need(a in instructions,'Marker helper escaped');execs[f'{a-BASE:08X}']+=1
 def memory(v,access,a,size,value,_):
  writable=(stk<=a<a+size<=stk+4096 or dest<=a<a+size<=dest+8)
  need(writable or access==uc.UC_MEM_READ and src<=a<a+size<=src+source_length,'Marker helper unknown ABI memory')
 vm.hook_add(uc.UC_HOOK_CODE,code);vm.hook_add(uc.UC_HOOK_MEM_READ|uc.UC_HOOK_MEM_WRITE,memory)
 inv=json.loads(data['build/current-clip-event-followup-20261010/current_clip_event_structure_probe.json'])
 sources=[]
 for tag in ('80A8A80A','80A8A8D8'):
  path='art/abilities/d2_skills_245048_20261010/raw/'+tag+'.bin';raw=data[path]
  row,=[r for r in inv['clips'] if r['hash']==tag];need(row['source_sha256']==sha(raw),'Clip event inventory differs')
  markers={}
  for e in row['events']:
   at=e['object_offset'];need(raw[at-4:at+e['declared_value_bytes']].hex()==e['raw_class_and_value_hex'],'Event bytes differ')
   if raw[at+2]==2:markers.setdefault(struct.unpack_from('<b',raw,at+4)[0],[]).append(struct.unpack_from('<h',raw,at)[0])
  source_length=len(raw);vm.mem_write(src,raw);queries=[]
  for marker in (1,0x18,5):
   vm.mem_write(stk+0x800,struct.pack('<Q',stop));vm.reg_write(x.UC_X86_REG_RSP,stk+0x800)
   for reg,val in ((x.UC_X86_REG_RCX,src),(x.UC_X86_REG_RDX,dest),(x.UC_X86_REG_R8,marker)):vm.reg_write(reg,val)
   vm.emu_start(BASE+0xD78D70,stop,count=10000)
   need(vm.reg_read(x.UC_X86_REG_RIP)==stop and vm.reg_read(x.UC_X86_REG_RAX)==dest,'Marker helper did not return')
   result=struct.unpack('<q',vm.mem_read(dest,8))[0];expected_frame=markers[marker][0] if marker in markers else -1
   need(result==expected_frame,'Marker source/query differs')
   queries.append(dict(marker=marker,original_return_frame=result,source_frames=markers.get(marker,[])))
  sources.append(dict(hash=tag,bytes=len(raw),sha256=sha(raw),queries=queries,actual_selected_clip=False))
 report=dict(status='current_named_source_conditional_marker_to_dispatch_arming_chain',tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),pins=PINS,image=dict(path=IMAGE,sha256=IMAGE_SHA),kind28_pointer_checks=pointer_checks,source_interface_joins=joins,checked_owned_instructions=checked,closed_wrapper_leaf=dict(start='00941680',end='009416AB',sha256=sha(n.image[0x941680:0x9416AB])),functions=functions,original_marker_queries=sources,original_marker_instructions=sum(execs.values()),
  conditional_chain=dict(initializer='kind28/17BC050 marker1 ->state298; marker18 ->state2A8; marker5 ->state2A0. Original float frame/30*conditional scalar converted by10D22E0.',
   update='same kind28 vtable+38/BFDE30 accumulates caller delta into state288; one raw phase branch uses288>=298 ->17BFEC0, with original interface guard.',
   source_callback='17BFEC0 ->941680 ->source36AC1 ordinal0 ->364D method13/660510 sets pending260, reset27C, saves264/268 and vector220; no callee is executed by this static chain.',
   following_scheduler='364D method4/660C00 checks pending260, applies delta[8] to27C, and conditionally dispatches aggregate32B records through662F20; known raw times remain unit-unassigned.',
   gameplay_semantics='dispatch arming/source scheduling connection only; not proven projectile spawn, damage, ammo, view or complete release timing'),
  boundaries=dict(original_closed_marker_helper_executed=True,original_full_kind28_or_callback_or_scheduler_executed=False,actual_materialized_receiver_or_clip_selection_observed=False,actual_game_delta_or_interface_rate_observed=False,marker1_named_release=False,source_time_units_assigned=False,FP_TP_binding=False,complete_native_skill_binding_count_increment=0,MOD_or_user_assets_modified=False))
 p=out/'snare_kind28_event_contract.json';p.write_text(json.dumps(report,indent=2)+'\n')
 print(json.dumps(dict(receipt=str(p),sha256=sha(p.read_bytes()),owned_instructions=len(checked),original_marker_queries=sources,marker_VM_instructions=report['original_marker_instructions']),indent=2))

if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);run(p.parse_args().out.resolve())
