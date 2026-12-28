"""Tripmine14: remove the disproven 9EA relationship bridge; keep selected leaves required.
Source13 visual/source/CPU AST bytes are immutable. Actual CPU/TFX consumers are
re-derived from pinned source descriptors; unknown input is never given a value.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,copy,hashlib,json,re,sys
R=_project_path(Path('E:/destiny2mod-template-1.21.10'));D=_project_path(R/'src/main/resources/assets/destiny2mod');S=_project_path(Path('E:/A2/tripmine_required_input_20261018_run1'))
OLD='native_skills/tripmine_full/source_run13/';NEW='native_skills/tripmine_full/source_run14/';OLD_SHA='319c67b8cd4e43184a52ce766f9135f0945791ca58360df6433ba34fabb57e5b';KEY='9EAFCBCF'
VISUAL=('stages','CPU','particles','textures','models','model_buffers','skeletons','scene')
sha=lambda b:hashlib.sha256(b).hexdigest()

# Generation provenance is the source14 author's exact, ordered 18-pin input
# set, not a discovery of today's families. New unrelated catalogs must not
# change this immutable metadata. Names identify the historical producer set;
# bytes are read from those frozen catalog paths, independently of live pins.
# These are generation provenance, not eighteen runtime dependencies.
SOURCE14_SHA='f1090bb4522d7d5e4a2faf657f918b4953846a2e81141a85378dc989884c3977'
SOURCE_CATALOG_PINS=(
 ('NativeBarricadeSourceAssetPins.java','native_skills/barricade_full/source_run4/catalog.json','b274816e8f4f2b0bcbe3d1db36d538b6daff2ed7e09004db1141d4864f8bd46c'),
 ('NativeBurningMaulHeldSourceAssetPins.java','native_skills/burning_maul_held/source_run1/catalog.json','e6033f83eb8ba90bc26f219db781a8135098da2d0980544096384e3bebeade3d'),
 ('NativeBurningMaulSourceAssetPins.java','native_skills/burning_maul_cast/source_run2/catalog.json','686e94d4f954114cf98bfd6bd284e2f114c01fb36db9146a71fd70a73c73a199'),
 ('NativeFireboltSourceAssetPins.java','native_skills/firebolt_full/source_run4/catalog.json','ea758180ddad051d0be31d295d83a67add29cd802ad52a8345a94eefaad7f9a6'),
 ('NativeFusionSourceAssetPins.java','native_skills/fusion_full/source_run2/catalog.json','12c6df49f0ca45ee08570d97a2914adc95aae021a26255b0ef37f9d742994782'),
 ('NativeHammerOfSolAttackSourceAssetPins.java','native_skills/hammer_of_sol_attack/source_run3/catalog.json','64ee7f0198ec6d30eaa404bd8d5424a3f3f2060e2cdd5d31c706db422ebe6523'),
 ('NativeHammerOfSolCastHeldSourceAssetPins.java','native_skills/hammer_of_sol_cast_held/source_run5/catalog.json','e7b1d7238726de01062b2f498864565d07c8d4f5b045a877651f297ab8c4655a'),
 ('NativeHammerStrikeSourceAssetPins.java','native_skills/hammer_strike_full/source_run2/catalog.json','48ff9e026d0021110843c588e88701b810a7e80b04a9e1b835ab88929d98f69c'),
 ('NativeHealingSourceAssetPins.java','native_skills/healing_full/source_run4/catalog.json','9daf9a309bd194cb6d97d092a28b8e97292507368bafe8147d479ddfc51a188a'),
 ('NativeHunterSolarKnifeSourceAssetPins.java','native_skills/hunter_solar_knives_full/source_run3/catalog.json','6c27e92c0b5f7724c425ab2d4c9db0667010a127dff6c95559f675b370797ee6'),
 ('NativeIncendiarySourceAssetPins.java','native_skills/incendiary_full/source_run1/catalog.json','cda56898e5cdcf19ea88275b29e69e1cbab22de8ef4d0ed8aa34fb1b54a19776'),
 ('NativeProximityKnifeSourceAssetPins.java','native_skills/proximity_knife_full/source_run4/catalog.json','a4eae8d5023d43c689bf817a08b2c079098c673cc7c478fcfe22db6e4d7c1dff'),
 ('NativeSolarSourceAssetPins.java','native_skills/solar_full/source_run12/catalog.json','f79a0005feb60518ad3a3ac56e67589f42b42b47161acf7b14fc6b38baf62318'),
 ('NativeSolarWarlockMeleeSourceAssetPins.java','native_skills/solar_warlock_melee_full/source_run1/catalog.json','873ac6e0891eac6e3bb5e562828b3fd87cfccac8df9165c5b9e6b30ac324778c'),
 ('NativeSwarmSourceAssetPins.java','native_skills/swarm_full/source_run7/catalog.json','3ce7ece40453681f5f9e88d6da4860bb99f0698587c5408fc49305d011a11523'),
 ('NativeThermiteSourceAssetPins.java','native_skills/thermite_full/source_run8/catalog.json','40f9574464c5be6942fbad850cd0834de31056c6484af921bbc1a280635b37ca'),
 ('NativeThrowingHammerSourceAssetPins.java','native_skills/throwing_hammer_full/source_run2/catalog.json','97301a0a37a43b0ebc360707fee42ca750d66db7ea19d0b8989f57d1d26bee8b'),
 ('NativeTripmineSourceAssetPins.java','native_skills/tripmine_full/source_run13/catalog.json','319c67b8cd4e43184a52ce766f9135f0945791ca58360df6433ba34fabb57e5b'),
)
def enc(v):return(json.dumps(v,indent=2,ensure_ascii=False,allow_nan=False)+'\n').encode()
def descriptors(v):
 if isinstance(v,dict):
  if all(k in v for k in ('resource','bytes','sha256')):yield v
  for x in v.values():yield from descriptors(x)
 elif isinstance(v,list):
  for x in v:yield from descriptors(x)
def read(d):
 b=(D/d['resource'].split(':',1)[1]).read_bytes();assert (len(b),sha(b))==(d['bytes'],d['sha256']),d['resource'];return b
def keys(v):
 out=set()
 if isinstance(v,dict):
  if v.get('op')=='channel' or v.get('op')=='input' and v.get('kind')=='object_channel':
   if 'key'in v:out.add(v['key'].upper())
  for x in v.values():out|=keys(x)
 elif isinstance(v,list):
  for x in v:out|=keys(x)
 return out

def build():
 oldraw=(D/OLD/'catalog.json').read_bytes();assert sha(oldraw)==OLD_SHA;old=json.loads(oldraw)
 cpus={};particles={};stages={};catalogs=[]
 assert len(SOURCE_CATALOG_PINS)==18 and len({x[0]for x in SOURCE_CATALOG_PINS})==18
 for pin_name,source_path,source_sha in SOURCE_CATALOG_PINS:
  # This family is always read from its immutable13 predecessor, even after14 installs.
  if pin_name=='NativeTripmineSourceAssetPins.java':
   assert (source_path,source_sha)==(OLD+'catalog.json',OLD_SHA)
   c=old;ref=dict(path=str(D/source_path),sha256=source_sha)
  else:
   b=(D/source_path).read_bytes();assert sha(b)==source_sha;c=json.loads(b);ref=dict(path=str(D/source_path),sha256=source_sha)
  catalogs.append(ref);cpus.update(c.get('CPU',{}));particles.update({v['tag']:v for v in c.get('particles',[])});stages.update({(v['material'],v['stage']):v for v in c.get('stages',[])})
 emitters=json.loads(read(old['parameters']['tripmine_emitters']));requirements=[];consumer=[]
 for work in emitters['works']:
  for p in work['particles']:
   part=particles[p['particle']];cpu=part['slots']['0'];cpuast=json.loads(read(cpus[cpu]['AST']));cpu_keys=keys(cpuast);material_rows=[];required=set(cpu_keys)
   for slot,stage_names in [(8,['Compute']),(12,['Compute']),(20,['Compute']),(24,['Vertex','Pixel'])]:
    tag=part['slots'][str(slot)]
    if tag=='FFFFFFFF':continue
    for stage in stage_names:
     if (tag,stage)not in stages:continue
     row=stages[tag,stage];needed=keys(row['TFX']);required|=needed;material_rows.append(dict(slot=slot,material=tag,stage=stage,object_channel_keys=sorted(needed),TFX_bytecode_sha256=row['TFX']['bytecode_sha256']))
   requirement=dict(sequence=work['sequence'],work=work['work_index'],particle=p['particle'],CPU=cpu,CPU_source=cpus[cpu]['source'],CPU_AST=cpus[cpu]['AST'],CPU_object_channel_keys=sorted(cpu_keys),selected_TFX_stages=material_rows,requires_unprovided_9EA=KEY in required)
   requirements.append(requirement)
   if KEY in required:consumer.append(dict(kind='particle',sequence=work['sequence'],work=work['work_index'],particle=p['particle'],CPU=cpu,stage=1,source_statement_offsets=[40,99]))
 body=json.loads(read(old['parameters']['tripmine_recipient_work5']));bodymat=body['additional_stage7'];body_stages=[]
 for stage in ['Vertex','Pixel']:
  row=stages[bodymat,stage];k=keys(row['TFX']);body_stages.append(dict(material=bodymat,stage=stage,object_channel_keys=sorted(k),TFX_bytecode_sha256=row['TFX']['bytecode_sha256']))
  if KEY in k:consumer.append(dict(kind='material',sequence=body['sequence'],work=body['work'],material=bodymat,stage=stage))
 assert consumer==[dict(kind='particle',sequence='80C3106B',work=4,particle='80A5B774',CPU='80A5B767',stage=1,source_statement_offsets=[40,99]),dict(kind='material',sequence='80C3106B',work=3,material='80C3A6F1',stage='Pixel')],consumer
 files={};cache={};private={r['resource'].split(OLD,1)[1]for k,r in old['parameters'].items()if k.startswith('tripmine_')and r['resource'].startswith('destiny2mod:'+OLD)}
 def store(name,b):files[name]=b;return dict(resource='destiny2mod:'+NEW+name,bytes=len(b),sha256=sha(b))
 def visit(v):
  if isinstance(v,list):return[visit(x)for x in v]
  if not isinstance(v,dict):return v
  if all(k in v for k in('resource','bytes','sha256'))and v['resource'].startswith('destiny2mod:'+OLD):
   name=v['resource'].split(OLD,1)[1]
   if name not in cache:
    b=read(v)
    if name in private:b=enc(visit(json.loads(b)))
    cache[name]=store(name,b)
   return dict(v,**cache[name])
  return{k:visit(x)for k,x in v.items()}
 cat=visit(old);ref=cat['parameters']['tripmine_recipient_contract'];recipient=json.loads(files[ref['resource'].split(NEW,1)[1]])
 recipient['named_inputs']['value9EAFCBCF']='REQUIRED_INPUT_UNAVAILABLE. No value is published: viewer/caster relationship has been disproven as the original selected input semantics. Selected C3106B Work4/A5B774 and Work3/C3A6F1 remain required/incomplete and are withheld; no endpoint, initializer0 or originalOp92 missing fallback is accepted.'
 provider=recipient['original_9EA_provider'];provider['withdrawn_MC_policy']=provider.pop('current_MC_policy');provider['withdrawn_MC_endpoints']=provider.pop('current_MC_endpoints');provider['current_MC_policy']='REQUIRED_INPUT_UNAVAILABLE_NO_CHANNEL_VALUE'
 boundary=recipient['selected_GPU_emission_boundary'];boundary['historical_unproved_MC_endpoint_weights']=boundary.pop('actual_MC_endpoint_weights');boundary['current_MC_result']='REQUIRED_INPUT_UNAVAILABLE_NO_ALLOCATION';boundary['native_visual_layer_optional_proved']=False
 recipient['source14_corrections']=dict(predecessor_source13_catalog_sha256=OLD_SHA,guessed_9EA_relationship_removed=True,missing_originalOp92_zero_must_not_satisfy_selected_readers=True,required_consumers=consumer,strict_full_guardian_GPU_raster_gate_unchanged=True,D358_original_initializer_math_and_reader_proof_retained=True,old_body_visibility_depending_on_guessed9EA_is_not_current_restoration_evidence=True,HEAD_three_leaf_evidence_independent=True,original_visual_payload_changed=False,original_clock_or_TTL_changed=False)
 cat['parameters']['tripmine_recipient_contract']=store('parameter/recipient_contract.json',enc(recipient))
 requirement_contract=dict(schema=1,item=2946990961,blocked_key=KEY,predecessor_source13_catalog_sha256=OLD_SHA,policy='REQUIRED_INPUT_UNAVAILABLE_NO_GUESSED_VALUE',source_9EA_provider_recovered=False,missing_input_is_zero=False,source_visual_payload_changed=False,source_clock_or_TTL_changed=False,selected_consumers=consumer,particle_requirements=requirements,Work5=dict(sequence='80C3106B',work=3,material=bodymat,selected_stages=body_stages),source_catalog_inputs=catalogs,full_Guardian_required_layer_gate_unchanged=True,whole_skill_complete=False,visual_acceptance_passed=False)
 cat['parameters']['tripmine_required_inputs']=store('parameter/required_inputs.json',enc(visit(requirement_contract)));cat['required_input_metadata_revision']=dict(schema=1,revision=14,predecessor_catalog_sha256=OLD_SHA,removed_guessed_input=KEY,original_visual_payload_changed=False,clock_or_TTL_changed=False,full_required_layer_gate_unchanged=True)
 files['catalog.json']=enc(cat)
 assert sha(files['catalog.json'])==SOURCE14_SHA,('Frozen source14 output changed',sha(files['catalog.json']))
 count=0
 for section in VISUAL:
  assert cat[section]==visit(old[section])
  for d in descriptors(cat[section]):
   b=files[d['resource'].split(NEW,1)[1]]if d['resource'].startswith('destiny2mod:'+NEW)else read(d)
   old_d=dict(d,resource=d['resource'].replace(NEW,OLD));assert b==read(old_d);count+=1
 assert count==97
 return files,dict(source13_catalog_sha256=OLD_SHA,source14_catalog_sha256=sha(files['catalog.json']),visual_byte_parity_descriptors=97,source13_immutable=True,consumers=consumer,original_initializer_D358_proof_retained=True,HEAD_payload_and_clock_unchanged=True,not_full_skill_PASS=True)

if __name__=='__main__':
 ap=argparse.ArgumentParser();ap.add_argument('--verify',action='store_true');args=ap.parse_args();files,manifest=build();target=S/'exports/source_run14'
 for name,b in files.items():
  p=target/name
  if args.verify:assert p.read_bytes()==b,('Private staged bytes differ',p)
  else:p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
 manifest['physical_files']=len(files);manifest['producer_sha256']=sha(_project_path(Path(__file__)).read_bytes())
 if not args.verify:(S/'resource_manifest.json').write_bytes(enc(manifest))
 print(json.dumps(manifest,indent=2))
