"""Stage Tripmine13 selected-provider corrections and the exact D358 initializer.
Source12 visual bytes stay immutable; runtime edits are separately base-guarded.
"""
from pathlib import Path
import argparse,copy,json,hashlib,struct,sys,runpy,contextlib,io
ROOT=Path('E:/destiny2mod-template-1.21.10')
STAGE=Path('E:/A2/tripmine_recipient_provider_20261018_run1')
D=ROOT/'src/main/resources/assets/destiny2mod'
OLD='native_skills/tripmine_full/source_run12/';NEW='native_skills/tripmine_full/source_run13/'
OLD_SHA='fbc7a2e0b737591871e5bac5fe55de18608159ac8f232e0700b4f93186d87976'
PROOF=Path('E:/A2/tripmine_source_20261016_run1/recipient_20261018_run1/parent_9ea_stage')
VISUAL=('stages','CPU','particles','textures','models','model_buffers','skeletons','scene')
sha=lambda b:hashlib.sha256(b).hexdigest()
def enc(x):return(json.dumps(x,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
def require(x,m):
 if not x:raise ValueError(m)
def descriptors(x):
 if isinstance(x,dict):
  if all(k in x for k in('resource','bytes','sha256')):yield x
  for v in x.values():yield from descriptors(v)
 elif isinstance(x,list):
  for v in x:yield from descriptors(v)
def source(r):
 b=(D/r['resource'].split(':',1)[1]).read_bytes();require((len(b),sha(b))==(r['bytes'],r['sha256']),'Frozen descriptor changed '+r['resource']);return b
def export(out):
 out=out.resolve();require(out.is_relative_to(STAGE),'Output must remain in dedicated A2 staging')
 with contextlib.redirect_stdout(io.StringIO()):runpy.run_path(str(PROOF/'inspect_parent_9ea_provider.py'),run_name='__main__')
 proof=json.loads((PROOF/'selected_provider_proof.json').read_bytes())
 with contextlib.redirect_stdout(io.StringIO()):runpy.run_path(str(STAGE/'inspect_d358_initializer.py'),run_name='__main__')
 random_proof=json.loads((STAGE/'d358_initializer_proof.json').read_bytes())
 with contextlib.redirect_stdout(io.StringIO()):em=runpy.run_path(str(PROOF.parent/'emission_probe/inspect_selected_emission.py'))
 require(em['values']=={'0.0':0.0,'1.0':0.0},'Source8spline endpoints changed')
 oldbytes=(D/OLD/'catalog.json').read_bytes();require(sha(oldbytes)==OLD_SHA,'Frozen source12 catalog changed');old=json.loads(oldbytes)
 private={r['resource'].split(OLD,1)[1]for k,r in old['parameters'].items()if k.startswith('tripmine_')and r['resource'].startswith('destiny2mod:'+OLD)}
 files={};cache={}
 def store(name,b):files[name]=b;return dict(resource='destiny2mod:'+NEW+name,bytes=len(b),sha256=sha(b))
 def visit(x):
  if isinstance(x,list):return[visit(v)for v in x]
  if not isinstance(x,dict):return x
  if all(k in x for k in('resource','bytes','sha256'))and x['resource'].startswith('destiny2mod:'+OLD):
   name=x['resource'].split(OLD,1)[1]
   if name not in cache:
    b=source(x)
    if name in private:b=enc(visit(json.loads(b)))
    cache[name]=store(name,b)
   return dict(x,**cache[name])
  return{k:visit(v)for k,v in x.items()}
 cat=visit(old)
 def param(k):r=cat['parameters'][k];return json.loads(files[r['resource'].split(NEW,1)[1]])
 recipient=param('tripmine_recipient_contract')
 require(recipient['window']['parent10']=='live writer unresolved; not silently attached to MC health','Unexpected source12 parent10')
 recipient['window']['parent10']='Original4004 serialized relative outer headers3024/3056/3088 resolve C31069 own component root224; root outer0. This is not an actor parent or a substituted MC health provider. Source window mutation and MC damage adapter remain separate.'
 recipient['window']['original_outer_root']=proof['serialized_getter_outer_chain']
 raw=Path(proof['serialized_getter_outer_chain']['component']['path']).read_bytes()
 for row in recipient['window']['original_outer_root']['headers']:
  a=row['configuration_offset'];row['original_header32']=raw[a:a+32].hex()
 recipient['named_inputs']['value9EAFCBCF']='UNKNOWN original default-namespace import C310A4 channel24/row9224. Current explicit MC viewer/caster endpoints0/1 suppress original A5B767 rate; relationship is not its recovered semantic. W4 remains selected and incomplete.'
 require('D3583E54'in recipient['named_inputs'],'Missing original source12 D358 contract')
 recipient['named_inputs']['D3583E54']='C310A4 registered95B1 initializer E2A60 overwrites serialized local zero: actual recipient target entity+2C -> u32 LCG upper16 -> original float scale0x37800080 -> four equal lanes. MC explicitly maps targetId; native entity ID pool and later message writers are not restored.'
 recipient['original_D358_initializer']=random_proof
 recipient['original_9EA_provider']=dict(graph='80C310A4',channel=24,import_offset=9224,import_key='9EAFCBCF',namespace='811C9DC5',namespace_semantics='EMPTY_DEFAULT_NAMESPACE_NOT_PARENT_ACTOR',source_table_label='parent',original_authored_baseline_proved=False,original_live_provider_recovered=False,current_MC_policy='MC_VIEWER_CASTER_RELATION_ENDPOINTS_NOT_NATIVE_PROVIDER',current_MC_endpoints=[0,1],actual_named_interface=proof['actual_named_interface'],direct_wrapper_providers=proof['directly_selected_wrapper_providers'],upstream_related_creation=proof['upstream_related_creation'],work16_creation=proof['creation_context'],remaining=proof['remaining_exact_boundary'])
 recipient['selected_GPU_emission_boundary']=dict(sequence='80C3106B',work=4,work_offset=6424,particle='80A5B774',CPU='80A5B767',GPU_birth='80A5B76C',GPU_update='80A5B76D',GPU_prepare='80A5B76E',raster='80A5B773',original_work_selected=True,original_group_has_no_predicate=True,CPU_source_sha256=em['ref']['source']['sha256'],CPU_AST_sha256=em['ref']['AST']['sha256'],source_burst_descriptor=[6,1],source_burst_initial=0,source_rate_descriptor=[2,3],source_rate_statement_offset=99,rate_expression=em['rate']['expression'],source_spline8_constants=em['coeff'],actual_MC_endpoint_weights=[em['source_spline8'](0),em['source_spline8'](1)],distance_birth_absent_raw_EA=255,source_CPU128_tail_upper_seconds=struct.unpack_from('<f',em['raw'],0x128)[0],CPU128_is_particle_lifetime=False,current_MC_result='NO_GPU_RECORDS_BEFORE_VS_OR_PS',native_visual_layer_optional_proved=False,reason='Selected Work can allocate while its source emission rate is zero; unknown9EA is not repaired by forcing births, body pose or pixel coverage.')
 recipient['source13_corrections']=dict(frozen_source12_catalog_sha256=OLD_SHA,previous_parent10_live_unknown_withdrawn=True,withdrawal_scope='Only original4004 outer/root lookup; this does not close native hit mutation or9EA dynamic namespace provider',namespace_parent_actor_inference_withdrawn=True,source_9EA_mapping_restored=False,original_visual_payload_changed=False,original_Work_clock_changed=False,runtime_input_changed=True,runtime_input_change_scope=['D3583E54_SELECTED_ORIGINAL_INITIALIZER_USING_ACTUAL_MC_RECIPIENT_ID'],serialized_D358_zero_conclusion_withdrawn=True,strict_guardian_GPU_failure_retained=True)
 cat['parameters']['tripmine_recipient_contract']=store('parameter/recipient_contract.json',enc(recipient))
 cat['recipient_provider_metadata_revision']=dict(schema=1,predecessor_catalog_sha256=OLD_SHA,revision=13,original_9EA_provider_recovered=False,original_D358_initializer_recovered=True,visual_payload_changed=False,source_clock_changed=False,runtime_input_changed=True,runtime_input_change_scope=['D3583E54_SELECTED_ORIGINAL_INITIALIZER_USING_ACTUAL_MC_RECIPIENT_ID'])
 files['catalog.json']=enc(cat);target=out/'source_run13'
 for name,b in files.items():p=target/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
 visual=0
 for k in VISUAL:
  require(cat[k]==visit(old[k]),'Changed visual descriptor '+k)
  for r in descriptors(cat[k]):
   b=files[r['resource'].split(NEW,1)[1]]if r['resource'].startswith('destiny2mod:'+NEW)else source(r)
   require(b==source({**r,'resource':r['resource'].replace(NEW,OLD)}),'Original visual/AST changed');visual+=1
 require(visual==97,'Original97 visual set changed')
 allrefs=list(descriptors(cat))
 for r in cat['parameters'].values():
  b=files[r['resource'].split(NEW,1)[1]]if r['resource'].startswith('destiny2mod:'+NEW)else source(r)
  allrefs+=list(descriptors(json.loads(b)))
 for r in allrefs:
  b=files[r['resource'].split(NEW,1)[1]]if r['resource'].startswith('destiny2mod:'+NEW)else source(r)
  require((len(b),sha(b))==(r['bytes'],r['sha256']),'Staged closure changed '+r['resource'])
 physical=sorted(p for p in target.rglob('*')if p.is_file());require(len(physical)==149,'Frozen149 physical file set changed')
 pin=('package com.atlanticpho.destiny2mod.client.render;\n/** Development admission is independent from user visual acceptance. */\nfinal class NativeTripmineSourceAssetPins {\n    static final String CATALOG="destiny2mod:native_skills/tripmine_full/source_run13/catalog.json";\n    static final String SHA256="'+sha(files['catalog.json'])+'";\n    static final boolean RUNTIME_ADMITTED=true;\n    private NativeTripmineSourceAssetPins(){}\n}\n')
 staged=STAGE/'staged/src/main/java/com/atlanticpho/destiny2mod/client/render/NativeTripmineSourceAssetPins.java';staged.parent.mkdir(parents=True,exist_ok=True);staged.write_text(pin,encoding='utf-8')
 livepin=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeTripmineSourceAssetPins.java'
 require('source_run12/catalog.json'in livepin.read_text()or 'source_run13/catalog.json'in livepin.read_text(),'Newer production pin requires a new source revision')
 producer=STAGE/'prepare_tripmine_recipient_provider.py'
 require(producer.read_bytes()==Path(__file__).read_bytes(),'Staged and invoked producer differ')
 manifest=dict(schema=1,source12_catalog_sha256=OLD_SHA,source13_catalog_sha256=sha(files['catalog.json']),production_installed=False,physical_file_count=len(physical),unique_descriptor_strings=len({r['resource']for r in allrefs}),source12_visual_byte_parity_count=visual,unchanged_runtime_numeric_inputs=False,runtime_input_change_scope=['D3583E54_SELECTED_ORIGINAL_INITIALIZER_USING_ACTUAL_MC_RECIPIENT_ID'],unrecovered_9EA_preserved=True,files=[dict(path=str(p.relative_to(target)).replace('\\','/'),bytes=p.stat().st_size,sha256=sha(p.read_bytes()))for p in physical],pin=dict(path=str(staged),sha256=sha(staged.read_bytes()),base_production_sha256=sha(livepin.read_bytes())),producer=dict(stage_path=str(producer),destination='tools/destiny_skill_assets/latest/prepare_tripmine_recipient_provider.py',sha256=sha(producer.read_bytes())),baseline_source12_physical_sha256={str(p.relative_to(D/OLD)).replace('\\','/'):sha(p.read_bytes())for p in(D/OLD).rglob('*')if p.is_file()})
 (STAGE/'resource_manifest.json').write_bytes(enc(manifest))
 expected=dict(current_status='DEVELOPMENT_STRICT_FAIL_A5B773_UNRECOVERED9EA',mandatory_original_work_selected=True,require_actual_source_input_and_rate_provenance=True,force_unknown_input_allowed=False,strict_Guardian_GPU_raster_check_retained=True,source12_HEAD_current_actual_raster_materials=['80C31072','80C31075','80C3107A'],D358_expected_seed='ACTUAL_RECIPIENT_TARGET_ENTITY_ID_NOT_PHASE_ACTOR',D358_original_float_scale_bits='37800080',D358_actual_material_four_lanes_must_match=True,visual_acceptance_passed=False)
 (STAGE/'expected_receipts.json').write_bytes(enc(expected))
 print(json.dumps({k:manifest[k]for k in('source13_catalog_sha256','physical_file_count','unique_descriptor_strings','source12_visual_byte_parity_count','production_installed')},indent=2))
if __name__=='__main__':
 a=argparse.ArgumentParser();a.add_argument('--out',type=Path,default=STAGE/'exports');export(a.parse_args().out)
