"""Read all current catalog items' declared property records, without binding actions."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import struct
import sys
sys.dont_write_bytecode = True
PROJECT = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(PROJECT / p)) for p in ('build/weapon-tools/python', 'tools/weapon_pipeline', 'tools/destiny_skill_assets/latest')]
from divinity_current_native_index import CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import resource, array

def digest(p):
 return hashlib.sha256(p.read_bytes()).hexdigest()
def need(ok,text):
 if not ok:raise ValueError(text)
def rec(p):
 return dict(path=str(p.resolve()),bytes=p.stat().st_size,sha256=digest(p))
def main():
 parser=argparse.ArgumentParser(description=__doc__)
 parser.add_argument('--source',type=Path,required=True)
 parser.add_argument('--out',type=Path,required=True)
 args=parser.parse_args();source=args.source.resolve();out=args.out.resolve()
 need(out.is_relative_to(_project_path(PROJECT/'build')) and not out.exists(),'Use a new project build output directory')
 defs_path=source/'native_definitions.json';coverage_path=source/'coverage.json'
 defs=json.loads(defs_path.read_text('utf-8'));coverage=json.loads(coverage_path.read_text('utf-8'))
 need(len(defs['records'])==253 and len(coverage)==433 and defs['missing']==[],'Current complete catalog dimensions changed')
 native=CurrentNativeIndex(_project_path(PROJECT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
 schemas=CurrentSchemaIndex(native)
 schema_rows={}
 for tag in ['8080799B','80807381','80807385','808073A1','8080ADE1','8080ADE4','8080ADE5']:
  x=schemas.schema(tag);x['declared_fields']=declared_fields(schemas,x);schema_rows[tag]=x
 need(any(f['byte_offset']==16 and f['type_handle']=='8080ADE1' for f in schema_rows['80807385']['declared_fields']['fields']),'Current7385 value declaration changed')
 ade_fields=schema_rows['8080ADE1']['declared_fields']['fields']
 need({f['byte_offset'] for f in ade_fields}=={8,16},'Current ADE1 pointer declaration changed')
 plug_value_fields=[f for f in schema_rows['808073A1']['declared_fields']['fields'] if f['type_handle']=='8080ADE1']
 map_path=source/'raw'/f"{defs['map_hash']}.bin";map_bytes=map_path.read_bytes()
 need(digest(map_path)==defs['map_sha256']=='d873353cc1b42fbe378c974155523616bdb074e0cd2f903d2637310aa63ffc7a','Current inventory map SHA changed')
 map_rows=set(array(map_bytes,8,32))
 need(map_rows and struct.unpack_from('<I',map_bytes,min(map_rows)-8)[0]==0x8080799B,'Current inventory map row class changed')
 rows=[];hist=Counter();keys=Counter();targets=Counter();refusals=[];leads=[]
 def nested_values(b,origin,owner,ordinal):
  values=[]
  for field in ade_fields:
   at=origin+field['byte_offset'];relative=struct.unpack_from('<q',b,at)[0]
   value=dict(owner_type=owner,row_ordinal=ordinal,value_origin=origin,declaration=field,pointer_offset=at,raw_i64=relative,raw8_hex=b[at:at+8].hex(),target=None)
   if relative:
    ty,payload=resource(b,at);tag=f'{ty:08X}'
    need(tag in schema_rows and tag in {'8080ADE4','8080ADE5'},'New typed ADE1 target requires separate admitted schema')
    size=schema_rows[tag]['declared_value_size'];need(payload+size<=len(b),'Typed ADE1 target exceeds original item')
    value['target']=dict(type=tag,payload_offset=payload,raw_hex=b[payload:payload+size].hex(),bytes=size)
    targets[tag]+=1
   values.append(value)
  return values
 for item in defs['records']:
  p=source/'raw'/f"{item['native_definition_hash']}.bin";b=p.read_bytes();inv=item['inventory_hash']
  need(digest(p)==item['sha256'] and len(b)==item['expected_bytes'] and struct.unpack_from('<Q',b)[0]==len(b) and struct.unpack_from('<I',b,136)[0]==inv,'Native item SHA/size/ownhash changed')
  map_at=item['map_record_offset'];need(map_at in map_rows and struct.unpack_from('<I',map_bytes,map_at)[0]==inv and struct.unpack_from('<I',map_bytes,map_at+16)[0]==int(item['native_definition_hash'],16),'Actual map row does not bind this item')
  ty,origin=resource(b,104);need(ty==0x80807381,'Current item property container changed')
  props=array(b,origin+32,40);need(len(props)<=4,'Unexpected current item property count')
  if props:need(struct.unpack_from('<I',b,props[0]-8)[0]==0x80807385,'Current property row class changed')
  prop_records=[]
  for ordinal,at in enumerate(props):
   raw_u32=list(struct.unpack_from('<10I',b,at));keys[raw_u32[1]]+=1
   prop_records.append(dict(ordinal=ordinal,source_offset=at,raw40_hex=b[at:at+40].hex(),raw_u32=raw_u32,nested_ade1=nested_values(b,at+16,'80807385',ordinal),field_semantics_assigned=False))
   if raw_u32[1]==0xB5C2BC88:
    leads.append(dict(inventory_hash=inv,source=item['native_definition_hash'],row_offset=at,raw40_hex=b[at:at+40].hex(),raw_u32=raw_u32,relation='Exact equality with a source child-state property key only; not evidence of skill-to-state/clip execution.'))
  pty,porigin=resource(b,64);need(pty==0x808073A1 and porigin==item['plug_payload_offset'],'Current source plug type/offset changed')
  plug_values=[]
  for field in plug_value_fields:
   origin2=porigin+field['byte_offset'];need(origin2+24<=len(b),'Declared plug ADE1 exceeds source')
   plug_values.append(dict(declaration=field,source_offset=origin2,raw24_hex=b[origin2:origin2+24].hex(),nested_ade1=nested_values(b,origin2,'808073A1',None)))
  contexts=[dict(character_class=c['character_class'],element=c['element'],category=c['category'],name=c['name'],name_zh=c['name_zh'],manifest_version=c['manifest_version']) for c in coverage if c['inventory_hash']==inv]
  need(contexts,'Native source has no current catalog context')
  hist[len(props)]+=1
  rows.append(dict(inventory_hash=inv,source_hash=item['native_definition_hash'],source=rec(p),catalog_contexts=contexts,map_record_offset=map_at,map_record_raw32_hex=map_bytes[map_at:map_at+32].hex(),definition_binding_verified=True,property_container_offset=origin,properties=prop_records,plug_values=plug_values,skill_state_binding_verified=False,animation_binding_verified=False))
 for lead in leads:lead['catalog_contexts']=next(r['catalog_contexts'] for r in rows if r['inventory_hash']==lead['inventory_hash'])
 need(len(rows)==253 and not refusals,'Complete typed property source pass failed')
 out.mkdir()
 report=dict(schema_version=1,generated_utc=datetime.now(timezone.utc).isoformat(),analysis_tool_sha256=digest(_project_path(Path(__file__))),current_image=dict(path=str(native.path),sha256=native.sha256),inputs=[rec(defs_path),rec(coverage_path),rec(map_path)],
  dependencies={str(_project_path(Path(m.__file__))):digest(_project_path(Path(m.__file__))) for m in [sys.modules['divinity_current_native_index'],sys.modules['current_native_schema_index'],sys.modules['probe_current_native_schemas'],sys.modules['trace_player']]},
  schemas=schema_rows,records=rows,summary=dict(items=len(rows),catalog_rows=len(coverage),property_count_histogram=dict(hist),property_rows=sum(k*v for k,v in hist.items()),raw_property_u32_at4_counts={f'{k:08X}':v for k,v in keys.items()},nested_typed_target_counts=dict(targets),refused_items=len(refusals)),
  exact_child_key_equality_leads=leads,refusals=refusals,confirmed=dict(native_item_map_and_ownhash=True,typed_property_sources=True,property_field_runtime_semantics=False,item_to_activated_state=False,named_skill_animation_bindings=0),
  boundaries=dict(static_only=True,old_decoder_executed=False,host_game_or_dll_executed=False,VM_executed=False,source_modified=False,resource_cache_constructed=False,runtime_animation_exports=0,native_skill_sample_verified=False),
  unresolved=['Property row names/values retain raw types; they are not assigned skill index, parameter type or animation semantics.','Exact B5C2BC88 equality to a child-state key is a lead requiring a real consumer and activation path.','Empty property arrays do not prove shared/programmatic skill animation; that requires separate native evidence.'])
 path=out/'current_skill_item_property_probe.json';path.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n','utf-8')
 print(json.dumps(dict(status='PASS',report=str(path),sha256=digest(path),summary=report['summary'],native_skill_sample_verified=False)))
if __name__=='__main__':main()
