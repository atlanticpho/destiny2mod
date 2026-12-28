"""Replay current Snare typed record body and its scheduler comparison block.

Synthetic source-pointer cache and destination storage are explicit fixtures.
The native type guard, allocator, actor queries and behavior dispatch are not
executed. Unknown reads, writes and instruction targets are rejected.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, struct, sys
from pathlib import Path
sys.dont_write_bytecode = True
P = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(P / x) for x in ('build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
import unicorn as uc
from unicorn import x86_const as x
from divinity_current_native_index import CurrentNativeIndex, BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields

IMAGE = 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
PINS = {
 'build/current-snare-bomb-source-20261011/raw/80C30F9F.bin': 'df87882c3727b1186b1d019ba29eaca0e0b2a76c644b51512fe68b075725389f',
 'build/current-snare-bomb-source-20261011/run1/snare_bomb_source_contract.json': '7b7830af3b467fa942e16888057206c255a26f7aaae6e39d75cbe433e2c3c46e',
 'build/current-snare-receiver-owner-20261011/inspect2/018836A0.asm': '63bd6f0ee5fedca31dd4b8d43cb5b34b655eb516d0bf57bebf12cf0c9bee61ee',
}

def sha(b): return hashlib.sha256(b).hexdigest()
def need(v, msg):
 if not v: raise ValueError(msg)
def inside(a, z, ranges): return any(lo <= a < a + z <= hi for lo, hi in ranges)
def parts(h):
 a = ((h if h < 0x80000000 else h - 0x100000000) >> 13) & 0xFFFFFFFF
 return (((a | 0x0FFC0000) >> 18) & (a & 0xFFFF), h & 0x1FFF)

def run(out):
 need(not out.exists(), 'Refuse an existing output directory')
 inputs = {}; data = {}
 for name, digest in PINS.items():
  b = (P/name).read_bytes(); need(sha(b) == digest, 'Input changed: ' + name)
  data[name] = b; inputs[name] = dict(sha256=digest, bytes=len(b))
 n = CurrentNativeIndex(P/IMAGE, IMAGE_SHA); s = CurrentSchemaIndex(n)
 raw = data[next(iter(PINS))]; source_contract = json.loads(data[list(PINS)[1]])
 schemas = {}
 for tag, size, base in (('80803685',64,'8080368A'), ('80803686',8,'80800012'), ('80803653',176,'80803690')):
  r = s.schema(tag); need(r['declared_value_size'] == size and r['header_type'] == base, 'Schema drift: ' + tag)
  need(r['metadata_sha256'] == source_contract['native_schemas'][tag]['metadata_sha256'], 'Schema differs from named source contract')
  at = int(r['metadata_rva'],16)
  schemas[tag] = dict(r, declaration=declared_fields(s,r), metadata_raw_hex=n.image[at:at+r['metadata_size']].hex())
 need({f['byte_offset']:f['type_handle'] for f in schemas['80803685']['declaration']['fields']} == {56:'80803686'}, 'Source behavior pointer declaration differs')
 descriptor = struct.unpack_from('<Q',n.image,0x2A7EF78)[0]
 need(descriptor == 0x143EB7930 and any(int(i['descriptor'],16) == descriptor for i in schemas['80803685']['native_identities']), 'Branch global is not strict current3685 identity')
 need(n.image[0x188390B:0x1883917].hex() == '488b0566b61f01443b007566', 'Actual typed branch instructions differ')
 body_owner = n.owners[n.entry(0x1883917)[0]]
 helper = n.entry(0x96B850); need(helper[:2] == (0x96B850,0x96B8B7), 'Original reference builder bounds differ')
 body = list(n.md.disasm(n.image[0x1883917:0x1883978],BASE+0x1883917))
 need(body[-1].address-BASE == 0x1883973 and body[-1].op_str == hex(BASE+0x96B850), 'Actual body direct-call target differs')
 selected = source_contract['direct_typed3685_configurations']
 need([(q['source_offset'],q['behavior_offset']) for q in selected] == [(10360,10432),(11000,11072)], 'Named source selection differs')
 source_rows = []
 for q in selected:
  at, target = q['source_offset'], q['behavior_offset']
  need(raw[at:at+64].hex() == q['raw64_hex'], 'Actual source row drift')
  need(struct.unpack_from('<I',raw,at-4)[0] == 0x80803685 and struct.unpack_from('<I',raw,target-4)[0] == 0x80803653, 'Actual dynamic source prefixes differ')
  need(at+0x38+struct.unpack_from('<q',raw,at+0x38)[0] == target, 'Actual relative pointer differs')
  need(raw[at+0x10:at+0x14].hex() == '9565083d', 'Raw unassigned time differs')
  source_rows.append(dict(modifier_ordinal=q['modifier_ordinal'],parameter_key=q['parameter_key'],source_offset=at,target_offset=target,raw64_hex=q['raw64_hex'],source_time_raw4_hex='9565083d',source_time_float32=struct.unpack_from('<f',raw,at+0x10)[0],source_time_units=None))
 out.mkdir(parents=True)
 probe_copy = out/'probe-source.py'; probe_copy.write_bytes(_project_path(Path(__file__)).read_bytes())
 asm = []
 for entry in (0x18836A0,0x96B850,0x660C00):
  p = out/f'{entry:08X}.asm'; owned = n.dump(entry,p)
  asm.append(dict(path=str(p.relative_to(P)),sha256=sha(p.read_bytes()),owned_parts=owned))
 heap, source, aggregate, input_ref, cache, tables, entries = 0x400000000,0x400020000,0x400030000,0x400031000,0x400040000,0x400041000,0x400080000
 stack, sentinel = 0x200000000,0x300000000
 group, ordinal = parts(0x80C30F9F); cell = tables+group*64; row = entries+ordinal*16
 u = uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64)
 u.mem_map(BASE,(len(n.image)+4095)&~4095); u.mem_write(BASE,n.image)
 u.mem_map(heap,0x100000); u.mem_map(stack,0x100000); u.mem_map(sentinel,4096)
 u.mem_write(source,raw); u.mem_write(aggregate,b'\xA5'*0x150); u.mem_write(aggregate+0x48,struct.pack('<I',0))
 u.mem_write(input_ref,struct.pack('<I',0x80C30F9F))
 u.mem_write(BASE+0x3019600,struct.pack('<Q',cache));u.mem_write(cache,struct.pack('<Q',tables))
 u.mem_write(cell+8,struct.pack('<Q',entries));u.mem_write(cell+0x30,struct.pack('<Ii',16,-1))
 u.mem_write(row+8,struct.pack('<Q',(row-source)&0xFFFFFFFFFFFFFFFF))
 cache_reads = [(BASE+0x3019600,BASE+0x3019608),(cache,cache+8),(cell+8,cell+16),(cell+0x30,cell+0x38),(row+8,row+16)]
 active = {}; trace = []; reads = []; writes = []; refused = []; invalid = []; checkpoints = []
 def code(v,a,z,_):
  if a in active['stops']:
   checkpoints.append(hex(a));v.emu_stop();return
  if not inside(a,z,active['code']):
   refused.append(dict(reason='Unknown instruction target',address=hex(a)));v.emu_stop();return
  b = bytes(v.mem_read(a,z)); ins = next(n.md.disasm(b,a),None)
  trace.append(dict(rva=f'{a-BASE:08X}',raw_hex=b.hex(),instruction=ins.mnemonic+' '+ins.op_str if ins else None))
 def read(v,access,a,z,value,_):
  reads.append(dict(address=hex(a),bytes=z,rva=f'{v.reg_read(x.UC_X86_REG_RIP)-BASE:08X}'))
  if not inside(a,z,active['reads']):
   refused.append(dict(reason='Unknown input bytes',address=hex(a),bytes=z,RIP=hex(v.reg_read(x.UC_X86_REG_RIP))));v.emu_stop()
 def write(v,access,a,z,value,_):
  w=dict(address=hex(a),bytes=z,value=value,RIP=hex(v.reg_read(x.UC_X86_REG_RIP)));writes.append(w)
  if not inside(a,z,active['writes']):
   refused.append(dict(reason='Unexpected write',**w));v.emu_stop()
 def bad(v,access,a,z,value,_):
  invalid.append(dict(access=access,address=hex(a),bytes=z,RIP=hex(v.reg_read(x.UC_X86_REG_RIP))));return False
 u.hook_add(uc.UC_HOOK_CODE,code);u.hook_add(uc.UC_HOOK_MEM_READ,read);u.hook_add(uc.UC_HOOK_MEM_WRITE,write);u.hook_add(uc.UC_HOOK_MEM_INVALID,bad)
 def execute(entry,config,registers):
  nonlocal active,trace,reads,writes,refused,invalid,checkpoints
  active=config;trace=[];reads=[];writes=[];refused=[];invalid=[];checkpoints=[]
  for name in ('RAX','RBX','RCX','RDX','RSI','RDI','RBP','R8','R9','R10','R11','R12','R13','R14','R15'):
   u.reg_write(getattr(x,'UC_X86_REG_'+name),registers.get(name,0))
  u.reg_write(x.UC_X86_REG_RSP,stack+0x80000);u.reg_write(x.UC_X86_REG_EFLAGS,0x202)
  for i in range(16):u.reg_write(getattr(x,'UC_X86_REG_XMM'+str(i)),registers.get('XMM'+str(i),0))
  error=None
  try:u.emu_start(BASE+entry,sentinel,count=1000)
  except uc.UcError as e:error=str(e)
  return dict(instruction_count=len(trace),final_RIP=hex(u.reg_read(x.UC_X86_REG_RIP)),checkpoints=checkpoints,trace=list(trace),reads=list(reads),writes=list(writes),refused=list(refused),invalid_accesses=list(invalid),error=error)
 built=[]
 for index,q in enumerate(source_rows):
  at,target=q['source_offset'],q['target_offset']; rec=aggregate+0x50+index*32
  sr=[(source+at+off,source+at+off+z) for off,z in ((0x10,4),(0x20,4),(0x30,4),(0x38,8))]+[(source+target-4,source+target)]
  config=dict(code=[(BASE+0x1883917,BASE+0x1883978),(BASE+helper[0],BASE+helper[1])],stops={BASE+0x1883978},reads=cache_reads+sr+[(aggregate+0x48,aggregate+0x4C),(input_ref,input_ref+4),(stack,stack+0x100000)],writes=[(aggregate+0x48,aggregate+0x4C),(rec,rec+32),(stack,stack+0x100000)])
  result=execute(0x1883917,config,dict(RBX=aggregate,R11=source+at,RSI=input_ref))
  need(result['checkpoints']==[hex(BASE+0x1883978)] and not result['error'] and not result['refused'] and not result['invalid_accesses'],'Original typed record body did not reach declared checkpoint')
  output=bytes(u.mem_read(rec,32));count=struct.unpack('<I',u.mem_read(aggregate+0x48,4))[0]
  expect=struct.pack('<I',struct.unpack_from('<I',raw,at+0x20)[0])+b'\xA5'*4+struct.pack('<IIQ',0x80C30F9F,0x80803653,target)+raw[at+0x10:at+0x14]+raw[at+0x30:at+0x34]
  need(output==expect and count==index+1,'Original output differs from independently source-derived field formula')
  p=out/f'record_{index}_trace.json';p.write_text(json.dumps(result,indent=2)+'\n')
  built.append(dict(source=q,record_index=index,aggregate_count_after=count,record_raw32_hex=output.hex(),record_relative_offset=0x50+index*32,reference_raw16_hex=output[8:24].hex(),reference_fields=dict(explicit_source_indexed_handle='80C30F9F',target_type='80803653',target_source_offset=target),unwritten_record_bytes=[4,5,6,7],unwritten_fixture_byte='A5',instruction_count=result['instruction_count'],trace=dict(path=str(p.relative_to(P)),sha256=sha(p.read_bytes())),native_type_guard_executed=False))
 b=bytes(u.mem_read(aggregate+0x50,64));(out/'aggregate_records.bin').write_bytes(b)
 scheduler=[]; tb=struct.unpack('<I',bytes.fromhex('9565083d'))[0]
 cases=[('crosses_record',0,tb+1,True),('old_equals_record',tb,tb+1,True),('new_equals_record',0,tb,False),('old_after_record',tb+1,tb+2,False)]
 pending=heap+0x32000
 for record_index in range(2):
  for label,oldbits,newbits,hit in cases:
   u.mem_write(pending+0x260,b'\x00'); rec=aggregate+0x50+record_index*32
   config=dict(code=[(BASE+0x660D60,BASE+0x660D77),(BASE+0x660E20,BASE+0x660E2C)],stops={BASE+0x660D77,BASE+0x660E2C},reads=[(rec+0x18,rec+0x1C)],writes=[(pending+0x260,pending+0x261)])
   result=execute(0x660D60,config,dict(RDI=rec+0x1C,RBX=pending,XMM7=oldbits,XMM6=newbits))
   selected_path=result['final_RIP']==hex(BASE+0x660D77)
   need(selected_path==hit and result['checkpoints'] and not result['error'] and not result['refused'] and not result['invalid_accesses'],'Original scheduler comparison block differs')
   p=out/f'window_{record_index}_{label}.json';p.write_text(json.dumps(result,indent=2)+'\n')
   scheduler.append(dict(record_index=record_index,case=label,old_raw4_hex=struct.pack('<I',oldbits).hex(),new_raw4_hex=struct.pack('<I',newbits).hex(),old_float32=struct.unpack('<f',struct.pack('<I',oldbits))[0],new_float32=struct.unpack('<f',struct.pack('<I',newbits))[0],reaches_actor_query_gate=selected_path,pending260_after=u.mem_read(pending+0x260,1)[0],trace=dict(path=str(p.relative_to(P)),sha256=sha(p.read_bytes())),instruction_count=result['instruction_count']))
 report=dict(status='actual_source_typed_record_body_and_scheduler_comparison_executed',analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),analysis_tool_artifact=str(probe_copy.relative_to(P)),current_image=dict(path=IMAGE,sha256=IMAGE_SHA),evidence_inputs=inputs,dependency_sha256={v:sha((P/v).read_bytes()) for v in ('tools/weapon_pipeline/divinity_current_native_index.py','tools/weapon_pipeline/current_native_schema_index.py','tools/destiny_skill_assets/latest/probe_current_native_schemas.py')},schemas=schemas,typed_branch_identity=dict(global_rva='02A7EF78',descriptor=hex(descriptor),schema='80803685',owner_rva=f'{body_owner:08X}',branch_raw12_hex=n.image[0x188390B:0x1883917].hex(),type_guard_executed=False),asm_artifacts=asm,source_model=dict(source_hash='80C30F9F',source_address=hex(source),synthetic_cache_address=hex(cache),synthetic_tables_address=hex(tables),source_pointer_entry_stride=16,source_pointer_entry_address=hex(row),source_pointer_delta_hex=f'{(row-source)&0xFFFFFFFFFFFFFFFF:016X}',cache_reads=[dict(start=hex(a),end_exclusive=hex(z)) for a,z in cache_reads],original_cache_materialization_executed=False,actual_live_cache=False),builder=dict(entry='01883917',stop_before='01883978',original_reference_builder='0096B850',reference_builder_owned_end='0096B8B7',destination_initial_count=0,destination_unwritten_bytes_are_explicit_A5_fixture=True,records=built,aggregate_records_artifact=dict(path=str((out/'aggregate_records.bin').relative_to(P)),sha256=sha(b),bytes=len(b))),scheduler=dict(entry_block='00660D60',hit_stop_before='00660D77',skip_stop_before='00660E2C',predicate_for_finite_inputs='old <= record_time < new',cases=scheduler,full660C00_executed=False,missing_before_full_entry='660C85->664C20 obtains actual aggregate from receiver+1B8; not executed or replaced',missing_after_selected_window='660D77/7A->6648F0 actor/context query, followed by optional66F290 key filter and294C60 actorhandle resolution before662F20; not executed or replaced'),confirmed=dict(original_record_builder_executed=True,original96B850_executed=True,exact_source_behavior_references_constructed=True,original_scheduler_comparison_block_executed=True,native_typed_guard_or_full_scheduler_executed=False,actual_skill_activation=False,behavior_dispatch_executed=False,release_or_damage_event_semantics_verified=False,clock_units_verified=False,MOD_changed=False),boundaries=dict(no_API_stubs=True,no_callee_return_stubs=True,unknown_reads_writes_code_targets_rejected=True,explicit_source_cache_is_not_game_cache=True,no_receiver270_or_actor_defaults_supplied=True,no_expression_VM_executed=True,no_type_descriptor_patched=True,source_disk_unchanged=sha((P/next(iter(PINS))).read_bytes())==PINS[next(iter(PINS))],image_disk_unchanged=sha((P/IMAGE).read_bytes())==IMAGE_SHA))
 report['builder']['distinct_parameter_rows_sequential_fixture_only'] = True
 report['builder']['actual_rows_coactivation_or_aggregate_publication_verified'] = False
 report['boundaries']['controlled_old_new_values_are_not_recovered_game_clock'] = True
 path=out/'snare_record_builder_contract.json';path.write_text(json.dumps(report,indent=2)+'\n')
 print(json.dumps(dict(report=str(path),sha256=sha(path.read_bytes()),tool_sha256=report['analysis_tool_sha256'],records=built,scheduler_cases=scheduler,confirmed=report['confirmed']),indent=2))

if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',required=True,type=Path);run(p.parse_args().out.resolve())
