"""Trace current Snare's pending-pattern fallback without claiming live selection.

The original serialized handle is unresolved. Its adjacent hash64 resolves to
one current package SPattern, whose real component list is extracted and checked.
Original loader repair, fallback admission, actor and spawn are still missing.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,sqlite3,struct,sys
from pathlib import Path
sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/p)) for p in ('build/weapon-tools/python','tools/weapon_pipeline','tools/destiny_skill_assets/latest')]
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_named_fields import decode_interface_accessor
from trace_player import array,resource
HERE=_project_path(ROOT/'build/current-snare-dispatch-consumer-20261011')
PINS={
 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin':'215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
 'build/current-snare-bomb-source-20261011/raw/80C33B64.bin':'794ca27fb608b83df621c7983fa94a2dc6b94871203e418522cdcbcb2c090d4c',
 'build/current-snare-action-publisher-20261011/nested_accessor_raw/80C36AC1.bin':'db3361e02761a9c0ecb49ed8c7d4fcb897065a7970e70764388a81f83e782dfb',
 'art/abilities/d2_skills_245048_20261010/source_lock_extended.json':'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
 'build/current-snare-dispatch-consumer-20261011/pending2/pending_pattern_getter_inspection.json':'90bbe6a5764ac170ed982faec2f20d613048e4c760e627ba8fe68efc205a9454',
 'build/current-snare-protected-stack-20261011/root_replay/snare_protected_stack_contract.json':'701fcc5c9c4f8ffa5a3db7cd1679d64fb31a8804f0031398f91fe877f3365cb3',
 'build/current-snare-pose-inputs-20261011/correction_run3/read_current_corrections.ps1':'e1d90b8e57e616261e29ec7565b7d034dc58d80750da2e9fff4d47f82ac5b07c',
}
def sha(b):return hashlib.sha256(b).hexdigest()
def need(b,m):
 if not b:raise ValueError(m)
def pin(p):
 b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=sha(b))
def raw(p):
 b=p.read_bytes();need(len(b)>=32 and struct.unpack_from('<Q',b)[0]==len(b) and any(b),'Empty, encrypted or invalid source header: '+str(p));return b
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
 out=p.parse_args().out.resolve();need(not out.exists(),'Refuse existing output')
 deps={}
 for rel,h in PINS.items():
  at=_project_path(ROOT/rel);deps[rel]=pin(at);need(deps[rel]['sha256']==h,'Source evidence drift: '+rel)
 n=CurrentNativeIndex(_project_path(ROOT/list(PINS)[0]),PINS[list(PINS)[0]]);s=CurrentSchemaIndex(n)
 b=raw(_project_path(ROOT/list(PINS)[1]));definition=14816
 need(struct.unpack_from('<IIQ',b,3424)==(0x80C33B64,0x8080381D,definition),'Named nested source identity differs')
 need(struct.unpack_from('<IIQ',b,definition)==(0x80C33B64,0x8080364D,3424),'Source definition reciprocal differs')
 sentinel,flags,h64=struct.unpack_from('<IIQ',b,definition+0x68)
 need((sentinel,flags,h64)==(0xFFFFFFFF,0,0x309A5F1C3D610000),'Fallback source handle/hash64 extent differs')
 lock=json.loads((_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')).read_text('utf8'))
 ep=_project_path(Path(lock['game_path']))/'destiny2.exe';need(sha(ep.read_bytes())==lock['exe_sha256'],'Installed EXE changed')
 dbpath=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/package_index.sqlite3')
 c=sqlite3.connect(f'file:{dbpath.as_posix()}?mode=ro',uri=True)
 result=c.execute('select hash32,class,package,record_offset from hash64 where hash64=?',(f'{h64:016X}',)).fetchall()
 need(len(result)==1 and result[0][0:2]==(0x80C37823,0x80809AD8),'Current source pattern target is not unique/typed')
 tag,cls,pkg,record=result[0];pkg=_project_path(Path(pkg))
 pl=[r for r in lock['package_files'] if _project_path(Path(r['path']))==pkg];need(len(pl)==1,'Current package is outside source lock')
 with pkg.open('rb') as f:
  head=f.read(0x130);need(len(head)==0x130 and sha(head)==pl[0]['header_sha256'] and pkg.stat().st_size==pl[0]['bytes'],'Package header changed')
  count,table=struct.unpack_from('<II',head,0xB8);f.seek(table);h=f.read(0x60)
  start=table+16+struct.unpack_from('<q',h,16)[0]+16
  need(start<=record and record+16<=start+count*16 and (record-start)%16==0,'Hash64 physical record outside table')
  f.seek(record);rec=f.read(16);need(struct.unpack('<QII',rec)==(h64,tag,cls),'Physical hash64 source record differs')
 entity=raw(HERE/'pattern_raw/80C37823.bin');components=[];tags=[]
 erows=c.execute('select class,size,package,entry_index from entries where hash=?',(tag,)).fetchall()
 need(len(erows)==1 and erows[0][0]==0x80809AD8 and erows[0][1]==len(entity),'Target SPattern package entry differs')
 extracts=sorted((HERE/'pattern_raw').glob('extraction_*.json'));need(len(extracts)==1,'Entity extraction receipt ambiguous')
 extract=json.loads(extracts[0].read_text('utf-8-sig'));need(len(extract)==1 and extract[0]['hash']=='80C37823' and extract[0]['status']=='extracted' and extract[0]['sha256']==sha(entity) and extract[0]['package']==erows[0][2] and extract[0]['source_version']==lock['exe_version'],'Target payload extraction provenance differs')
 for ordinal,at in enumerate(array(entity,8,12)):
  t=struct.unpack_from('<I',entity,at)[0];name=f'{t:08X}';tags.append(name)
  rows=c.execute('select class,size,package,entry_index from entries where hash=?',(t,)).fetchall();need(len(rows)==1,'Component package entry is ambiguous')
  f=HERE/'component_raw'/f'{name}.bin';v=raw(f);need(rows[0][0]==0x80809B06 and len(v)==rows[0][1],'Component package type/size differs')
  typed=[]
  for slot in (8,16,24):
   r=resource(v,slot);need(r is not None,'Missing typed source component part')
   row=s.schema(f'{r[0]:08X}');typed.append(dict(pointer_offset=slot,schema=f'{r[0]:08X}',source_offset=r[1],declared_value_size=row['declared_value_size'],base=row['header_type'],metadata_sha256=row['metadata_sha256']))
  components.append(dict(ordinal=ordinal,entity_list_offset=at,hash=name,source=pin(f),package=rows[0][2],entry_index=rows[0][3],package_class='80809B06',typed_resources=typed,gameplay_or_VFX_semantics=None))
 need(len(components)==14 and len(tags)==len(set(tags)),'Current source component list changed')
 source_accessor=(_project_path(ROOT/list(PINS)[2])).read_bytes();decoded=decode_interface_accessor(source_accessor)
 rows=registrations(n,0x6D30BC,0x6D82B9)
 desc=s.schema('8080364D')['native_identities'][0]['descriptor'];owner=[x for x in rows if x['descriptor']==desc]
 need(len(owner)==1,'Current nested owner registry missing')
 row=decoded['entries'][23];method=owner[0]['methods'][row['selector']]
 need(row==dict(offset=616,owner_schema='8080364D',selector=6) and method['callback']=='0x140662b70' and method['signature']=='14D62F33','Pending getter source slot differs')
 expected={
 0x17BFF52:'lea rdx, [r14 + 0x20c]',0x17BFF59:'call 0x1409416e0',
 0x17BFFEF:'lea rbx, [r14 + 0x20c]',0x17BFFFB:'mov rdx, rbx',0x17C0004:'call 0x140941680',
 0x660542:'mov eax, dword ptr [rdx]',0x660544:'mov dword ptr [rcx + 0x264], eax',
 0x660DAB:'cmp eax, -1',0x660DB0:'mov eax, dword ptr [rbx + 0x264]',0x660DBD:'mov dword ptr [rsp + 0xb0], eax',0x660DEF:'lea rdx, [rsp + 0xb0]',
 0x1488D69:'mov eax, dword ptr [rdx]',0x1488D6B:'mov dword ptr [rbp - 0x6c], eax',
 0x662CF5:'mov eax, dword ptr [rbp + 0x68]',0x662D02:'mov dword ptr [rdi], eax',
 0x66423C:'mov eax, dword ptr [rbp - 0x6c]',0x664251:'mov dword ptr [rbp - 0x10], eax',
 0x66426E:'mov byte ptr [rbp - 0xc], 1',0x6642D4:'lea rax, [rbp - 0x10]',0x6642DD:'mov qword ptr [rsp + 0x20], rax',0x6642E2:'call 0x140661fa0',
 0x66212D:'mov rcx, qword ptr [rbp + 0x920]',0x662134:'mov edx, dword ptr [rcx]',0x662191:'mov dword ptr [rbp - 0x80], edx',
 0x66219C:'lea rdx, [rbp - 0x80]',0x6621A4:'call 0x140cd2dc0',0x662751:'call 0x140641d60',
 }
 checks=[]
 for at,text in expected.items():
  ins=next(n.md.disasm(n.image[at:at+15],BASE+at,count=1));need(ins.mnemonic+' '+ins.op_str==text,f'Original instruction changed {at:X}')
  checks.append(dict(rva=f'{at:08X}',raw_hex=ins.bytes.hex(),instruction=text))
 c.close();out.mkdir(parents=True)
 report=dict(status='current_named_Snare_conditional_pending_pattern_source',analysis_tool=pin(_project_path(Path(__file__))),inputs=deps,source_version=lock['exe_version'],source_definition=dict(schema='8080381D',offset=definition,field_offset='68',raw16_hex=b[definition+0x68:definition+0x78].hex(),serialized_handle='FFFFFFFF',adjacent_hash64=f'{h64:016X}',field68_is_not_in_current_declared_property_table=True),current_hash64_target=dict(hash='80C37823',package_class='80809AD8',hash64_table_package=str(pkg),hash64_table_record_offset=record,hash64_table_raw16_hex=rec.hex(),hash64_table_package_header_sha256=sha(head),target_payload_package=erows[0][2],target_payload_entry_index=erows[0][3],extraction_receipt=pin(extracts[0]),source=pin(HERE/'pattern_raw/80C37823.bin')),original_pending_getter=dict(interface_source='80C36AC1',ordinal=23,row=row,method=method),original_instruction_checks=checks,component_count=len(components),components=components,conditional_dataflow='kind28 getter ->state20C ->364D pending264 ->scheduler fallback ->protected RBP-6C ->661FA0 context ->CD2DC0 /641D60',boundary=dict(original_handle_materialization=False,actual_fallback_admission=False,actual_pattern_spawn=False,actual_actor_input=False,source_hash64_target_verified=True,native_loader_hash64_to_field68_repair=False,release_or_damage_event_semantics=False,FP_TP_binding=False,full_skill_sample_verified=False,formal_extraction_count_increment=0,MOD_or_user_models_modified=False))
 dest=out/'snare_pending_pattern_source_contract.json';dest.write_text(json.dumps(report,indent=2)+'\n','utf8')
 print(json.dumps(dict(status=report['status'],receipt=pin(dest),components=len(components),source_pattern='80C37823',actual_spawn=False)))
if __name__=='__main__':main()
