"""Freeze actual A7BD/AD9E parameter owners and Work13 actor factory statically.

No original function, object expression, renderer, game, or compiler is run.
Source initialization is distinguished from subsequent instance updates.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, shutil, struct, sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from current_native_schema_index import CurrentSchemaIndex
from source_named_fields import decode_interface_accessor
from source_object_channels import component
from trace_player import array,resource
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def need(v,m):
 if not v:raise ValueError(m)
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();need(not a.out.exists(),'Fresh directory required');a.out.mkdir(parents=True);(a.out/'source').mkdir();(a.out/'native').mkdir()
 pack=EV/'solar_grenade_ff_package_sources_run1';paths={
  '80A5A7BD':pack/'wrappers/80A5A7BD.bin','80A5AD9E':pack/'wrappers/80A5AD9E.bin',
  '80C3576A':_project_path(Path('E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw/80C3576A.bin')),
  '80C3576B':pack/'raw/80C3576B.bin','80C357D9':pack/'raw/80C357D9.bin','80A5A755':pack/'raw/80A5A755.bin','80C3727A':pack/'raw/80C3727A.bin',
  '80C3A659':EV/'solar_grenade_ad9e_input_sources_run1/raw/80C3A659.bin','80C3A6A3':EV/'solar_grenade_ad9e_input_sources_run1/raw/80C3A6A3.bin'}
 sources={};data={}
 for t,p in paths.items():
  q=a.out/'source'/p.name;shutil.copyfile(p,q);data[t]=q.read_bytes();sources[t]=dict(original=pin(p),snapshot=pin(q))
 logs=list((EV/'solar_grenade_ad9e_input_sources_run1/raw').glob('extraction_*.json'));need(len(logs)==1,'Accessor provenance must be unique');provenance=json.loads(logs[0].read_text(encoding='utf-8-sig'));need(all(r['status']=='extracted'for r in provenance),'Accessor extraction failed')
 for r in provenance:need(sources[r['hash']]['snapshot']['sha256']==r['sha256'],'Accessor SHA changed')
 n=CurrentNativeIndex();s=CurrentSchemaIndex(n);reg=[]
 for lo,hi in [(0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),(0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66)]:reg.extend(registrations(n,lo,hi))
 providers=[]
 for key,tag,interface,accessor,runtime_schema,default in [
  ('99B1D826','80A5A755',608,'80C3A659','80808768',[1.0]),('8FB45D39','80A5A755',688,'80C3A659','80808768',[0.0]),
  ('25A3FBC0','80C3727A',880,'80C3A6A3','8080875C',[0.0]*4),('DCF6345E','80C3727A',960,'80C3A6A3','8080875C',[0.0]*4)]:
  b=data[tag];d=interface+struct.unpack_from('<q',b,interface)[0];owner,rt,instance=struct.unpack_from('<IIQ',b,d);pair=struct.unpack_from('<IIQ',b,instance)
  need(owner==int(tag,16) and rt==int(runtime_schema,16) and pair[0]==owner and pair[2]==d,'Original provider pair changed');need(struct.unpack_from('<I',b,interface+32)[0]==int(key,16),'Original provider key changed');need(struct.unpack_from('<I',b,interface+8)[0]==int(accessor,16),'Original provider accessor changed')
  fmt='<f' if len(default)==1 else '<4f';need(list(struct.unpack_from(fmt,b,d+64))==default and list(struct.unpack_from(fmt,b,instance+32))==default,'Original provider initialization changed')
  ac=decode_interface_accessor(data[accessor]);need([(e['owner_schema'],e['selector'])for e in ac['entries']]==[(runtime_schema,1)],'Actual provider selector changed')
  decl=s.schema(runtime_schema);ds={r['descriptor']for r in decl['native_identities']};regs=[r for r in reg if r['descriptor']in ds];need(len(regs)==1,'Provider native registration not unique');cb=[int(m['callback'],16)-BASE for m in regs[0]['methods']];expect=[0x1649BD0,0x16CAD70] if len(default)==1 else [0x1649C30,0x16CADA0];need(cb==expect,'Actual initializer/getter changed')
  bound=[]
  for wt in ['80A5A7BD','80A5AD9E']:
   w=data[wt]
   for off in array(w,24,56):
    endpoints=[struct.unpack_from('<IIQII',w,off+x)for x in [0,24]]
    if endpoints[1][:3]==(owner,0x808098D2,interface):
     need(endpoints[0][1]==0x808095B0,'Original graph interface changed');bound.append(dict(wrapper=wt,offset=off,endpoints=endpoints))
  need(len(bound)==2,'Both actual graph bindings must exist')
  providers.append(dict(key=key,owner=tag,interface=interface,definition=d,instance=instance,definition_schema=f'{pair[1]:08X}',runtime_schema=runtime_schema,accessor=accessor,accessor_declaration=ac,native_registration=regs[0],source_default_offset=d+64,source_default=default,instance_value_offset=instance+32,initializer=f'{cb[0]:08X}',getter=f'{cb[1]:08X}',scalar_broadcast=len(default)==1,bindings=bound,permanent_constant_proven=False))
 graphs={}
 for tag in ['80C3576B','80C357D9']:
  b=data[tag];g=component(b,tag);rt=resource(b,16)[1];de=resource(b,24)[1];vals=array(b,rt+0x50,16);need(struct.unpack_from('<hh',b,de+0x198)==(0,0),'Optional import range changed')
  rows=[dict(hash=r['hash'],index=r['index'],source_value_offset=vals[r['index']],source_value=list(struct.unpack_from('<4f',b,vals[r['index']])),expression_status=r['status'])for r in g['channels'].values()]
  need(all(r['source_value']==[0.0]*4 for r in rows),'Graph template values changed');need([r['hash']for r in g['namespace_tables']['parent']]==['42771EB3'],'Actual optional import changed')
  graphs[tag]=dict(runtime=rt,definition=de,optional_import_range=[0,0],source_values=rows,namespace_tables=g['namespace_tables'])
 b=data['80C3576A'];w=0x4290;de=resource(b,24)[1];selector=struct.unpack_from('<I',b,w+0xB0)[0];selectrows=array(b,de+0x230,6);row=selectrows[selector]
 need(selector==5 and b[row:row+6].hex()=='050105013f00','Actual Work13 transform selector changed');need(struct.unpack_from('<q',b,w+0xC8)[0]==0 and b[w+0x67]==2,'Actual factory branch changed');need(list(struct.unpack_from('<III',b,w+0x100))==[0x811C9DC5]*3,'Actual source namespace keys changed')
 checks=[]
 wanted={
  0x1649C1B:'mov edx, dword ptr [rcx + rax + 0x40]',0x1649C21:'mov dword ptr [r9 + 0x20], edx',0x16CAD70:'movss xmm0, dword ptr [rcx + 0x20]',0x16CAD77:'shufps xmm0, xmm0, 0',
  0x1649C7B:'movups xmm0, xmmword ptr [rcx + rax + 0x40]',0x1649C82:'movups xmmword ptr [r9 + 0x20], xmm0',0x16CADA0:'movups xmm0, xmmword ptr [rcx + 0x20]',
  0xE3126:'call 0x1406d1600',0xE312B:'test al, al',0xE312D:'je 0x1400e3137',0xE3164:'and dword ptr [r9 + r8*4], edx',
  0x142E6EF:'call 0x1410f0060',0xE273EF:'shr al, 4',0xE273F2:'test al, 1',0xE273F6:'movzx r9d, byte ptr [rcx + 1]',0xE273FB:'cmp r9d, dword ptr [rsp + 0x2108]',0xE27407:'cmovg r9d, dword ptr [rsp + 0x2108]',
  0x142EFDF:'je 0x14142f3bf',0x142F403:'mov qword ptr [rsp + 0x48], rdx',0x142F4C6:'call 0x141435b90',
  0x1435BF0:'mov r12, qword ptr [rbp + 0x12a8]',0x1435C14:'call 0x140ccfb00',0x1435ED4:'call 0x140641d60',0x1435EE7:'mov eax, dword ptr [rip + 0x139f247]',0x1435EFB:'mov rax, qword ptr [rbp + 0x12b0]',0x1435F02:'mov r8d, ebx',0x1435F0D:'call 0x1400dab10',
  0xE26CC:'call 0x1400e0800',0xE26DF:'call 0x1400e0710',0xE085D:'movsx ecx, word ptr [rbx + 0x198]',0xE0872:'lea r8, [rbx + 0x178]',0xE0895:'call 0x1400e3450',
 }
 for rva,expected in wanted.items():
  i=next(n.md.disasm(n.image[rva:rva+15],BASE+rva));got=i.mnemonic+' '+i.op_str;need(got==expected,f'Original instruction changed{rva:X}:{got}');checks.append(dict(rva=f'{rva:08X}',instruction=got,bytes=bytes(i.bytes).hex()))
 leaf_ends={0x1649BD0:0x1649C26,0x1649C30:0x1649C88,0x16CAD70:0x16CAD7F,0x16CADA0:0x16CADAA,0x6D1600:0x6D162C};native=[]
 for rva in [*leaf_ends,0x142E3C0,0x1435B90,0x10F0060,0xE272E0,0x459780,0xE2F50,0xE2680,0xE0800,0xE03C0,0x641D60]:
  p=a.out/'native'/f'{rva:08X}.asm'
  if rva in leaf_ends:
   end=leaf_ends[rva];ins=list(n.md.disasm(n.image[rva:end],BASE+rva));need(sum(i.size for i in ins)==end-rva,'Static leaf bounds incomplete');p.write_text('\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n',encoding='utf8');parts=[(rva,end,None)]
  else:parts=n.dump(rva,p)
  native.append(dict(rva=f'{rva:08X}',file=pin(p),parts=parts,code_sha256=[hashlib.sha256(n.image[lo:hi]).hexdigest()for lo,hi,_ in parts]))
 i=next(n.md.disasm(n.image[0x1435EE7:0x1435EF6],BASE+0x1435EE7));slot=i.address+i.size+i.operands[1].mem.disp-BASE;need(slot==0x27D5134 and struct.unpack_from('<I',n.image,slot)[0]==0xD004E927,'Actual mapped namespace changed')
 report=dict(schema=1,inventory_hash=2216698406,source_version='245048.26.10.05.2202.v500_live.main',tool=pin(__file__),image=pin(n.path),source_lock=pin(_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')),sources=sources,accessor_extraction_log=pin(logs[0]),accessor_extraction=provenance,actual_parameter_providers=providers,graphs=graphs,
  creation_context=dict(builder='10E7980 constructs5 append rows',receiver='95B1 initializerE03C0 -> E2680',append_apply='E2680 only callsE0800(importlookup)+E0710; four inlinekeys take localfirst lookup separately',actual_357D9_append_match=['42771EB3'],actual_357D9_append_nonmatch=['99B1D826','8FB45D39','25A3FBC0','DCF6345E'],nonmatching_append_rows_are_ignored_by_this_receiver=True,four_other_keys_have_actual_owned_parameter_providers=True,do_not_confuse_transport_with_application=True),
  actor_factory=dict(actual_work_offset=w,native_kind=16,source_branch67=2,transform_selector=selector,transform_table_offset=de+0x230,selected_row_offset=row,selected_row_hex=b[row:row+6].hex(),cache_refresh='10F0060 ->459780',count_consumer='E272E0 cachedbranch flags3F bit4=1 because incomingflags0; min(row+1,cap25)=1',attempt_count_per_actual_Work13_invocation=1,multiplicity_C8_is_null=True,actual_factory_call='142F4C6 ->1435B90',original_creation_context='142E522 CD2DC0,142E65610E7980; callerarg10 rsp48=>callee rbp12A8=>r12=>CCFB00=>641D60',preconditions=['10F12A0 validowner','10E8400 originalauthority/perspective predicate','79B600 accepts actualpattern','CD2DC0 buildscontext','selectedtransformcountpositive','641D60 creates validactor'],base_skill_every_cast_admission_proven=False),
  actual_scope=dict(call='1435B90@1435F0D ->DAB10',actorA='newactor',namespaceA='Work+100=811C9DC5',actorB='sequencecontext+2C',namespaceB='D004E927',mapped_namespace_slot=f'{slot:08X}',original_source_keys100_104_108=['811C9DC5']*3,optional_named_transform104_is_skipped=True,optional_named_callback108_is_skipped=True,peer_link_does_not_imply_matching_export=True,source_default_namespace_not_wildcard=True),
  instruction_assertions=checks,native_snapshots=native,remaining=['ActualA7BD42771 optionalimport creation/peer value selection remains independent from the four owned parameterproviders.','Later writes to the owning8768/875C instances must preserve actor ownership and dirty propagation; sourceinitialization is not a permanent globalconstant.','ActualA7BD lifecycle admission and recursiveAD9E dependencies remain part of whole-skill closure.'],
  source_only=True,original_callbacks_executed=False,VM_run=False,GL_run=False,MC_run=False,compile_run=False,whole_skill_complete=False,partial_test_allowed=False)
 p=a.out/'receipt.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
