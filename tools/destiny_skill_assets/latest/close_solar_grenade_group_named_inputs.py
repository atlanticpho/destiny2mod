"""Read exact Solar sequence group inputs and original getters; no execution."""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, struct, sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from divinity_current_native_index import BASE,CurrentNativeIndex,registrations
from current_native_schema_index import CurrentSchemaIndex
from source_named_fields import decode_interface_accessor
from source_object_channels import component
from trace_player import resource,array
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')

def pin(p):
 b=_project_path(Path(p)).read_bytes();return dict(path=str(_project_path(Path(p)).resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def need(v,m):
 if not v:raise ValueError(m)
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();need(not a.out.exists(),'Fresh output required');a.out.mkdir(parents=True)
 n=CurrentNativeIndex();s=CurrentSchemaIndex(n);rows=[];sources={}
 for seq,wrapper,graph,folder,at,index,key,graph_interface in [
  ('80C3474F','80A5A74D','80C34750','E:/A2/solar_element_owners_20261013_run1/raw',5888,1,'3C7695DB',0x1650),
  ('80C35721','80A5A77F','80C35726','E:/A2/solar_grenade_field_owner_20261013_run1/raw',4704,0,'1AACA139',0xBE0)]:
  blobs={t:(_project_path(Path(folder))/(t+'.bin')).read_bytes()for t in [seq,wrapper,graph]};sources.update({t:pin(_project_path(Path(folder))/(t+'.bin'))for t in blobs})
  b=blobs[seq];runtime=resource(b,16)[1];bound=array(b,runtime+0x100,48);r=bound[index];definition=struct.unpack_from('<Q',b,r+8)[0]
  need(b[at+0x1C]==6 and b[at+0x1F]==0xFF,'Original direct kind6 predicate differs')
  need(struct.unpack_from('<I',b,definition+0x20)[0]==int(key,16),'Bound sequence interface key differs')
  lo,hi,got_index,got_hash=struct.unpack_from('<ffII',b,at+0x40);need((got_index,got_hash)==(index,int(key,16)),'Source group inputs differ')
  binding=[]
  for p in array(blobs[wrapper],24,56):
   endpoints=[struct.unpack_from('<IIQII',blobs[wrapper],p+x)for x in [0,24]]
   if endpoints[0][:3]==(int(seq,16),0x80809591,definition):binding.append(dict(offset=p,endpoints=endpoints))
  need(len(binding)==1 and binding[0]['endpoints'][1][:3]==(int(graph,16),0x808095CF,graph_interface),'Exact source wrapper binding differs')
  g=component(blobs[graph],graph);rows.append(dict(sequence=seq,wrapper=wrapper,group_offset=at,group_raw_hex=b[at:at+0x52].hex(),
   kind=6,source_1F=0xFF,minimum=lo,maximum_exclusive=hi,source_48_bound_index=index,source_4C_hash=key,
   source_50=b[at+0x50],source_51=b[at+0x51],sequence_runtime_body=runtime,bound_channel_row=r,bound_channel_definition=definition,
   binding=binding[0],graph=graph,channel=g['channels'][key],namespace_entries={name:[e for e in es if e['hash']==key]for name,es in g['namespace_tables'].items()},
   native_consumer='10ED290 kind6 ->10ED3F9 ->1647370, minimum<=value.x<maximum; source1F=FF selects the boundvec4 directly'))
 accessor=EV/'solar_grenade_group_named_inputs_run1/raw/80C3A895.bin';decoded=decode_interface_accessor(accessor.read_bytes());need([(r['owner_schema'],r['selector'])for r in decoded['entries']]==[('80802DCC',24)],'Source actual accessor differs')
 des={r['descriptor']for r in s.schema('80802DCC')['native_identities']};reg=[]
 for start,end in [(0x6D30BC,0x6D82B9),(0xFA4421,0xFA6168)]:reg += [r for r in registrations(n,start,end)if r['descriptor']in des]
 need(len(reg)==1 and reg[0]['methods'][24]['callback']=='0x140bde350','Current getter differs')
 effect=_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80A5A754.bin'));b=effect.read_bytes();need(struct.unpack_from('<I',b,0x1278+0x20)[0]==0x1AACA139 and struct.unpack_from('<I',b,0x1278+8)[0]==0x80C3A895,'Exact effect named input changed')
 code=a.out/'00BDE350.asm';parts=n.dump(0xBDE350,code)
 checks=[]
 for at,expected in {0xBDE363:'cmp byte ptr [rcx + 0x220], 0',0xBDE373:'mov rax, qword ptr [rcx + 0x200]',0xBDE3B3:'test al, 1',0xBDE3E4:'movss xmm0, dword ptr [r10]',0xBDE3E9:'shufps xmm1, xmm1, 0xaa',0xBDE3ED:'comiss xmm0, xmm1',0xBDE400:'movdqu xmmword ptr [r8], xmm0',0xBDE444:'xorps xmm0, xmm0'}.items():
  i=next(n.md.disasm(n.image[at:at+15],BASE+at,count=1));need(i.mnemonic+' '+i.op_str==expected,'Original getter instruction differs');checks.append(dict(rva=f'{at:08X}',instruction=expected,raw_hex=i.bytes.hex()))
 producer=dict(source=pin(effect),source_binding_offset=0x820,source_interface=0x1278,accessor=pin(accessor),decoded_accessor=decoded,method=reg[0]['methods'][24],disassembly=pin(code),
  semantics='First current target only: require owner targetCount(+220)>0, targetFlags(+160)bit13, and targetScalar(+19C)>targetPosition(+30).z. Then broadcast1 and returntrue; otherwise broadcast0 and returnfalse.',
  target_state_lifecycle_semantics_named=False,no_FF_distance_provider_assumed=True)
 labels={'E729F6E8':'faction_relationship','DC44E70B':'damage_owner_is_local_player'}
 report=dict(schema=1,inventory_hash=2216698406,source_version='245048.26.10.05.2202.v500_live.main',tool=pin(__file__),image=pin(n.path),sources=sources,kind6_groups=rows,field_group1_producer=producer,checks=checks,
  source_wordlist_labels_only=labels,main_group3_parent_provider_closed=False,
  parent_source_search=pin(EV/'solar_grenade_group_named_inputs_run1/group3_parent_hash_sources.json'),
  notes=['3C7695DB is a real34750 parent import; no local exporter was found in the bounded13663-tag source search. Preserve that unresolved provider and original default behavior.',
         '1AACA139 is a distinct2DCC target predicate, not FF04497C. Current getter false/zero semantics remain separate from the sequence bound channel success path.'],
  native_code_executed=False,VM_GL_MC_run=False,individual_effect_test_run=False,production_or_QA_modified=False)
 p=a.out/'receipt.json';p.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8');print(json.dumps(dict(receipt=pin(p),kind6_groups=2,VM_GL_MC_run=False)))
if __name__=='__main__':main()
