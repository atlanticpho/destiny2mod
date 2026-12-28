"""Static actual primary/A7BD creation-context chain, without VM or FX tests."""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,shutil,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3];sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_object_channels import component,decode
from trace_player import array,resource
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def need(v,m):
 if not v:raise ValueError(m)
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();need(not a.out.exists(),'Fresh evidence required');a.out.mkdir(parents=True);(a.out/'source').mkdir();(a.out/'native').mkdir()
 pack=EV/'solar_grenade_ff_package_sources_run1';paths={
  '80A5A74D':pack/'wrappers/80A5A74D.bin','80C3474B':_project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80C3474B.bin')),'80C34750':pack/'raw/80C34750.bin',
  '80A5A77F':pack/'wrappers/80A5A77F.bin','80A5A754':_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80A5A754.bin')),'80C35726':pack/'raw/80C35726.bin',
  '80A5A7BD':pack/'wrappers/80A5A7BD.bin','80C3576B':pack/'raw/80C3576B.bin','80A5AD9E':pack/'wrappers/80A5AD9E.bin','80C357D9':pack/'raw/80C357D9.bin'}
 sources={};data={}
 for t,p in paths.items():
  q=a.out/'source'/p.name;shutil.copyfile(p,q);data[t]=q.read_bytes();sources[t]=dict(original=pin(p),snapshot=pin(q))
 n=CurrentNativeIndex();s=CurrentSchemaIndex(n);fields={}
 for k in ['8080364D','8080381D','80802DCC','80802AA1','808081B0','808081B1']:
  fields[k]=dict(declaration=s.schema(k),fields=declared_fields(s,s.schema(k)))
 schemas={x['name_hash']:x for x in fields['8080364D']['fields']['fields']};need(schemas['14692965']['byte_offset']==0x1D0 and schemas['14692965']['type_handle']=='808081B0','Actual primary creator field changed')
 schemas={x['name_hash']:x for x in fields['80802DCC']['fields']['fields']};need(schemas['4F12DF5B']['byte_offset']==0x90 and schemas['4F12DF5B']['type_handle']=='808081B0','Actual A7BD creator field changed')
 stages=[]
 for label,tag,instance,defexpected,wrapper,graph,graphiface,keys in [
  ('primary_A77F','80C3474B',0xC30,0x2438,'80A5A74D','80C34750',0x1650,['99B1D826','8FB45D39','FF7B8505','9686D294','42771EB3','25A3FBC0','DCF6345E','8B7D8062']),
  ('pending1_A7BD','80A5A754',0x200,0xF40,'80A5A77F','80C35726',0xBE0,['99B1D826','8FB45D39','42771EB3','25A3FBC0','DCF6345E'])]:
  b=data[tag];need(struct.unpack_from('<IIQ',b,instance)==(int(tag,16),0x808081B1,defexpected),'Actual context field typedref changed');need(struct.unpack_from('<IIQ',b,defexpected)==(int(tag,16),0x808081B0,instance),'Context reciprocal changed')
  w=data[wrapper];g=component(data[graph],graph);rows=[]
  for row in array(b,defexpected+16,120):
   key=f'{struct.unpack_from("<I",b,row+112)[0]:08X}';code=bytes(b[x]for x in array(b,row+32,1));refs=array(b,row+80,40);need(code.hex()=='4a014c00' and len(refs)==1 and not array(b,row+48,16),'Original expression no longer one-ref pass-through')
   at=refs[0];need(struct.unpack_from('<I',b,at+32)[0]==int(key,16),'Actual source key changed');bound=[]
   for off in array(w,24,56):
    e=[struct.unpack_from('<IIQII',w,off+x)for x in [0,24]]
    if e[0][:3]==(int(tag,16),0x80809591,at):bound.append(dict(offset=off,endpoints=e))
   need(len(bound)==1 and bound[0]['endpoints'][1][:3]==(int(graph,16),0x808095CF,graphiface),'Actual context expression graph binding changed')
   rows.append(dict(source_definition_row=row,key=key,bytecode=code.hex(),runtime_expression_ref=struct.unpack_from('<IIQ',b,row),runtime_expression=struct.unpack_from('<IIQ',b,row)[2],bound_interface=at,binding=bound[0],expression=decode(code,[],['reserved_default_seed',key]),source_graph_channel=g['channels'][key]))
  need([r['key']for r in rows]==keys,'Actual creation context keys changed');stages.append(dict(stage=label,owner=tag,runtime81B0=instance,definition81B1=defexpected,source_wrapper=wrapper,source_graph=graph,parameters=rows))
 primary_receiver=component(data['80C35726'],'80C35726');field_receiver=component(data['80C3576B'],'80C3576B');child_receiver=component(data['80C357D9'],'80C357D9')
 need([r['hash']for r in primary_receiver['namespace_tables']['parent']]==['42771EB3','72AC5D68','D2163A00','FF04497C'],'Primary receiver imports changed');need([r['hash']for r in field_receiver['namespace_tables']['parent']]==['42771EB3'] and [r['hash']for r in child_receiver['namespace_tables']['parent']]==['42771EB3'],'Child receiver import changed')
 registrations_=[];ds={r['descriptor']for r in fields['808081B0']['declaration']['native_identities']}
 for lo,hi in [(0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),(0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66)]:registrations_.extend(r for r in registrations(n,lo,hi)if r['descriptor']in ds)
 need(len(registrations_)==1 and int(registrations_[0]['methods'][0]['callback'],16)==BASE+0xDB8C0,'Original81B0 append method changed')
 checks=[]
 for at,want in {
  0x662605:'lea rcx, [r14 + 0x1d0]',0x66260C:'lea rdx, [rbp + 0x50]',0x662610:'call 0x1400db8c0',0x662618:'call 0x1406648f0',0x662620:'je 0x14066264c',0x662647:'call 0x1400db8c0',0x662751:'call 0x140641d60',
  0xBE4BF3:'lea rcx, [r15 + 0x90]',0xBE4BFA:'lea rdx, [rbp - 0x10]',0xBE4BFE:'call 0x1400db8c0',0xBE4E6F:'call 0x140641d60',
  0xDB8D0:'call 0x1400929e0',0xDB92C:'mov ecx, dword ptr [rbp + 0x10]',0xDB994:'mov dword ptr [rdx + 0x20], eax',0xDB9B1:'add rdx, 0x30',0xDB9B5:'call 0x14008c400',0xDB9BA:'add rdi, 0x78',0xDB9BE:'add rbx, 0x50',
  0x8C42D:'mov r9d, 1',0x8C440:'call 0x14008c490',0x8C44A:'movups xmmword ptr [rdi], xmm0',0x8C54F:'mov edi, dword ptr [rsi + 0x20]',0x8C558:'add r10, rax',0x8C5C4:'mov r8, qword ptr [rax + 0x58]',0x8C5CD:'movsxd rdx, dword ptr [r11]',0x8C5DE:'movups xmm0, xmmword ptr [r8]',0x8C5E6:'movdqu xmmword ptr [r10], xmm0',0x8C610:'call 0x140443750',
  0xE26CC:'call 0x1400e0800',0xE26D4:'je 0x1400e26e4',0xE26DF:'call 0x1400e0710',
 }.items():
  i=next(n.md.disasm(n.image[at:at+15],BASE+at));got=i.mnemonic+' '+i.op_str;need(got==want,f'Original instruction changed{at:X}:{got}');checks.append(dict(rva=f'{at:08X}',instruction=got,bytes=bytes(i.bytes).hex()))
 native=[]
 for at in [0x661FA0,0x6648F0,0xBE4500,0xDB8C0,0x8C400,0x8C490,0xE2680,0xE0800,0xE0710]:
  p=a.out/'native'/f'{at:08X}.asm';parts=n.dump(at,p);native.append(dict(rva=f'{at:08X}',parts=parts,file=pin(p),code_sha256=[hashlib.sha256(n.image[lo:hi]).hexdigest()for lo,hi,_ in parts]))
 report=dict(schema=1,inventory_hash=2216698406,tool=pin(__file__),image=pin(n.path),source_lock=pin(_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')),sources=sources,actual_creator_fields=fields,registered81B0_append_method=registrations_[0],stages=stages,
  current_evaluator=dict(call='DB8C0 ->8C400 ->8C490',seed_count=1,bound_values='8C490 reads actual bound graph+58 float4 array at stored channelindex, copies slot1 onward, then invokes original443750',sampling='at original actor creation request; no separate syntheticconstant/update loop',nonfinite='original8C490 postmask retained, not executed'),
  actual42771_chain=['34750 index8 actualA672875C provider','661FA0@662610 DB8C0 owner364D+1D0 row13696/passref14624','95B99 append row ->35726 E2680/E0800/E0710 index11','BE4500@BE4BFE DB8C0 owner2DCC+90 row5696/passref6304','95B99 append row ->3576B E2680/E0800/E0710 index4','3576A Work13 849C row ->10E7980','95B99 append row ->357D9 E2680/E0800/E0710 index9'],
  receiver_filter=dict(primary_actual_authored_row_matches=['42771EB3'],pending1_actual_authored_row_matches=['42771EB3'],remaining_three_primary_imports=['72AC5D68','D2163A00','FF04497C'],those_three_are_not_in_first_primary8rows=True,primary_optional_second_provider='661FA0@6626186648F0 ->onlyaccepted365E selectedrow ->662647DB8C0; original365B default is not365E; lateractualmodifierselection remains conditional',later_scope_can_still_change_imports=True),
  bounds=dict(BE4500_protected_prefix_is_not_claimed_closed=True,actual_pending_actor_admission_from_separate_lifecycle_receipt=True,primary_modifier_selected_row_inputs_not_assumed_absent=True,import_no_provider_template_rules_preserved=True,whole_skill_complete=False),
  upstream_receipts=[pin(EV/'solar_grenade_ad9e_creation_closure_run1/receipt.json'),pin(EV/'solar_grenade_ad9e_inputs_closure_run2/receipt.json'),pin(_project_path(Path('E:/A2/solar_primary_actor_admission_20261013_run1/static_clock_trace.json'))),pin(_project_path(Path('E:/A2/solar_target_entry_continuations_20261013_run1/entry_continuation_contract.json')))],instruction_assertions=checks,native_snapshots=native,source_only=True,original_callbacks_executed=False,VM_run=False,GL_run=False,MC_run=False,compile_run=False,partial_test_allowed=False)
 p=a.out/'receipt.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
