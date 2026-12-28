"""Execute current662F20 protected entry up to its first receiver read.

The R8 ABI points at an explicit source-derived reference model. Receiver,
actor and provider inputs are unavailable. This only tests preservation of that
argument through original protection/prologue code, not gameplay dispatch.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys
sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline'))]
import unicorn as uc
from unicorn import x86_const as x
from divinity_current_native_index import CurrentNativeIndex,BASE

IMAGE='build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
PINS={
 'build/current-snare-bomb-source-20261011/raw/80C30F9F.bin':'df87882c3727b1186b1d019ba29eaca0e0b2a76c644b51512fe68b075725389f',
 'build/current-snare-expression-caller-20261011/root_replay/snare_expression_caller_contract.json':'faba326247db284bebde4be4663f514d45e99c3a7a1e48dcf20b3f67e8f7bb65',
 'build/current-native-win32-model-20261011/tls1-srw/system-time.bin':'7e25af7402fef07075916b327f8ad8588774c1bfcbdb14f45b0ac9580c3eebdc',
 'build/current-native-win32-model-20261011/tls1-srw/probe.json':'a685fea94af0fb195accb955cb5cfb7f40bee76ec08d6b6ebf069413ab2d81b7',
}

def sha(b):return hashlib.sha256(b).hexdigest()
def need(v,msg):
 if not v:raise ValueError(msg)

def run(out):
 need(not out.exists(),'Choose a fresh output directory')
 data={}
 for p,h in PINS.items():
  data[p]=(_project_path(ROOT/p)).read_bytes();need(sha(data[p])==h,'Source drift: '+p)
 n=CurrentNativeIndex(_project_path(ROOT/IMAGE),IMAGE_SHA)
 raw=data[next(iter(PINS))]
 source=0x400000000;stack=0x200000000;stop=0x300000000;models=0x410000000
 # Source+38 is an8B relative ResourcePointer. This explicit16B reference
 # input uses the original96B850 output formula for a source-indexed mapping:
 # handle=source hash, type=target[-4], offset=target-sourcebase. The original
 # builder/cache are NOT executed or claimed initialized in this probe.
 refs=(10360+0x38,11000+0x38)
 for a,target in zip(refs,(10432,11072)):
  need(a+struct.unpack_from('<q',raw,a)[0]==target and struct.unpack_from('<I',raw,target-4)[0]==0x80803653,'Snare relative source target differs')
 need(n.image[0x96B89A:0x96B89D].hex()=='418913','Original reference owner store differs')
 need(n.image[0x96B8A3:0x96B8A7].hex()=='45894b04','Original reference type store differs')
 need(n.image[0x96B8B2:0x96B8B6].hex()=='49895308','Original reference offset store differs')
 entry=0x662F20;checkpoint=0x1488D48
 need(n.image[entry:entry+5].hex()=='e953c8ec05','Original protection jump differs')
 need(n.image[checkpoint:checkpoint+6].hex()=='8bb170020000','First receiver read differs')
 need(n.image[0x1488D45:checkpoint].hex()=='498bd8','Original R8 preservation instruction differs')
 out.mkdir(parents=True);runs=[]
 for ordinal,ref in enumerate(refs):
  u=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64)
  u.mem_map(BASE,(len(n.image)+4095)&~4095);u.mem_write(BASE,n.image)
  u.mem_map(source,(len(raw)+4095)&~4095);u.mem_write(source,raw);u.mem_protect(source,(len(raw)+4095)&~4095,uc.UC_PROT_READ)
  target=ref+struct.unpack_from('<q',raw,ref)[0]
  reference=struct.pack('<IIQ',0x80C30F9F,struct.unpack_from('<I',raw,target-4)[0],target)
  u.mem_map(models,4096);u.mem_write(models,reference);u.mem_protect(models,4096,uc.UC_PROT_READ)
  u.mem_map(stack,0x100000);u.mem_write(stack,b'\xA5'*0x100000)
  u.mem_map(stop,4096);u.mem_protect(stop,4096,uc.UC_PROT_READ|uc.UC_PROT_EXEC)
  u.mem_map(0x7FFE0000,4096);u.mem_write(0x7FFE0014,data['build/current-native-win32-model-20261011/tls1-srw/system-time.bin']);u.mem_protect(0x7FFE0000,4096,uc.UC_PROT_READ)
  rsp=stack+0x80008;u.mem_write(rsp,struct.pack('<Q',stop))
  registers=dict(RCX=0x500000000,RDX=0x510000000,R8=models,R9=0x520000000)
  for name in ('RAX','RBX','RCX','RDX','RSI','RDI','RBP','R8','R9','R10','R11','R12','R13','R14','R15'):u.reg_write(getattr(x,'UC_X86_REG_'+name),registers.get(name,0))
  u.reg_write(x.UC_X86_REG_RSP,rsp);u.reg_write(x.UC_X86_REG_EFLAGS,0x202)
  trace=[];image_writes=[];stack_writes=[];refusals=[];invalid=[];reached=[]
  def code(v,a,size,_):
   if a==BASE+checkpoint:
    rbp=v.reg_read(x.UC_X86_REG_RBP)
    reached.append(dict(RIP=hex(a),RBP=hex(rbp),preserved_RBX=hex(v.reg_read(x.UC_X86_REG_RBX)),next_unavailable_input='receiver+270/4B; receiver not synthesized'))
    v.emu_stop();return
   if not BASE<=a<a+size<=BASE+len(n.image):
    refusals.append(dict(reason='Unknown code target',address=hex(a)));v.emu_stop();return
   b=bytes(v.mem_read(a,size));i=next(n.md.disasm(b,a),None)
   trace.append(dict(rva=f'{a-BASE:08X}',raw_hex=b.hex(),instruction=i.mnemonic+' '+i.op_str if i else None))
  def read(v,access,a,size,value,_):
   allowed=(BASE<=a<a+size<=BASE+len(n.image) or stack<=a<a+size<=stack+0x100000 or source<=a<a+size<=source+len(raw) or models<=a<a+size<=models+16 or 0x7FFE0014<=a<a+size<=0x7FFE0020)
   if not allowed:refusals.append(dict(reason='Input bytes unavailable',address=hex(a),size=size,RIP=hex(v.reg_read(x.UC_X86_REG_RIP))));v.emu_stop()
  def write(v,access,a,size,value,_):
   row=dict(address=hex(a),size=size,value=value,RIP=hex(v.reg_read(x.UC_X86_REG_RIP)))
   if stack<=a<a+size<=stack+0x100000:stack_writes.append(row)
   elif BASE<=a<a+size<=BASE+len(n.image):
    image_writes.append(dict(rva=f'{a-BASE:08X}',prior_hex=bytes(v.mem_read(a,size)).hex(),**row))
    if len(image_writes)>128:refusals.append(dict(reason='Protection write bound'));v.emu_stop()
   else:refusals.append(dict(reason='Unexpected write',**row));v.emu_stop()
  def bad(v,access,a,size,value,_):
   invalid.append(dict(access=access,address=hex(a),size=size,RIP=hex(v.reg_read(x.UC_X86_REG_RIP))));return False
  u.hook_add(uc.UC_HOOK_CODE,code);u.hook_add(uc.UC_HOOK_MEM_READ,read);u.hook_add(uc.UC_HOOK_MEM_WRITE,write);u.hook_add(uc.UC_HOOK_MEM_INVALID,bad)
  error=None
  try:u.emu_start(BASE+entry,stop,count=20000)
  except uc.UcError as e:error=str(e)
  tp=out/f'entry_{ordinal}_trace.json';tp.write_text(json.dumps(trace,indent=2)+'\n')
  saved_ok=len(reached)==1 and int(reached[0]['preserved_RBX'],16)==models
  runs.append(dict(source_relative_pointer_offset=ref,source_target_offset=target,explicit_reference_model_raw16_hex=reference.hex(),reference_builder_executed=False,controlled_ABI={k:hex(v) for k,v in registers.items()},instruction_count=len(trace),checkpoint=reached,source_pointer_preserved=saved_ok,error=error,refusals=refusals,invalid_accesses=invalid,image_writes=image_writes,stack_writes=stack_writes,trace=dict(path=str(tp),sha256=sha(tp.read_bytes())),final_RIP=hex(u.reg_read(x.UC_X86_REG_RIP))))
 report=dict(status='original_protected_entry_to_first_receiver_read',tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),image=dict(path=IMAGE,sha256=IMAGE_SHA),pins=PINS,runs=runs,
  confirmed=dict(original_entry_executed=True,original_entryR8_to_RBX_verified=all(r['source_pointer_preserved'] for r in runs),source_reference_pointer_to_localRBP60_verified=False,source_reference_guard_reached=False,actual_receiver_or_actor_inputs_supplied=False),
  boundaries=dict(no_API_or_callee_return_stubs=True,no_resource_cache_created=True,reference_bytes_are_explicit_source_backed_model=True,reference_builder_or_live_typed_guard_not_executed=True,no_source_or_type_global_patched=True,isolated_original_protection_writes_recorded=True,host_SystemTime_is_not_game_clock=True,actual_skill_activation_or_release=False,source_disk_unchanged=sha((_project_path(ROOT/IMAGE)).read_bytes())==IMAGE_SHA,MOD_or_user_assets_modified=False))
 p=out/'snare_protected_entry_contract.json';p.write_text(json.dumps(report,indent=2)+'\n')
 print(json.dumps(dict(receipt=str(p),sha256=sha(p.read_bytes()),confirmed=report['confirmed'],runs=[{k:v for k,v in r.items() if k in ('instruction_count','source_pointer_preserved','final_RIP','error','invalid_accesses','refusals')} for r in runs]),indent=2))

if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);run(p.parse_args().out.resolve())
