"""Stage the full owned named-input graph contract; no production or runtime entry."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,shutil,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3];sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from source_object_channels import component
from trace_player import resource,array
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--recursive-report',type=Path);a=ap.parse_args()
 if a.out.exists():raise FileExistsError('Fresh source-only integration directory required')
 a.out.mkdir(parents=True);(a.out/'source').mkdir()
 paths={
  'root':'solar_grenade_named_inputs_closure_run4/receipt.json',
  'creation':'solar_grenade_creation_input_chain_closure_run1/receipt.json',
  'child':'solar_grenade_ad9e_creation_closure_run1/receipt.json',
  'publishers':'solar_grenade_ad9e_inputs_closure_run2/receipt.json',
  'action_fallback':'solar_grenade_action_graph_fallback_closure_run2/receipt.json',
  'FF':'solar_grenade_ff_source_interface_closure_run2/receipt.json',
  'tags':'solar_grenade_action_taglist_closure_run1/receipt.json'}
 receipts={k:json.loads((EV/p).read_text(encoding='utf8'))for k,p in paths.items()};graphs={};pack=EV/'solar_grenade_ff_package_sources_run1'
 graph_paths={};graph_owners={}
 for tag in ['80C34750','80C35726','80C3576B','80C357D9','80C333C5']:
  p=pack/'raw'/f'{tag}.bin'
  if tag=='80C333C5':p=_project_path(Path('E:/A2/solar_grenade_full_entities_20261013_run1/raw/80C333C5.bin'))
  graph_paths[tag]=p
 if a.recursive_report:
  recursive=json.loads(a.recursive_report.read_text(encoding='utf8'))
  for owner in recursive['expanded']:
   if owner['role']!='wrapper':continue
   for row in owner['components']:
    if row.get('body_schema')!='80809597':continue
    tag=row['tag'];p=_project_path(Path(row['source']['path']))
    if pin(p)['sha256']!=row['source']['sha256']:raise ValueError('Owned recursive graph source drift')
    if tag in graph_paths and pin(graph_paths[tag])['sha256']!=row['source']['sha256']:raise ValueError('Conflicting owned graph')
    graph_paths[tag]=p;graph_owners.setdefault(tag,[]).append(owner['tag'])
 for tag,p in graph_paths.items():
  q=a.out/'source'/p.name;shutil.copyfile(p,q);b=q.read_bytes();g=component(b,tag);rt=resource(b,16)[1];de=resource(b,24)[1];values=array(b,rt+0x50,16)
  for row in g['channels'].values():
   at=values[row['index']];row['source_initial_value']=list(struct.unpack_from('<4f',b,at));row['source_initial_bits']=[f'{v:08X}'for v in struct.unpack_from('<4I',b,at)];row['source_initial_offset']=at
  peers=array(b,rt+0xB8,24);peer_header=rt+0xC0+struct.unpack_from('<q',b,rt+0xC0)[0]
  if (struct.unpack_from('<I',b,peer_header+8)[0]!=0x808095A3 or struct.unpack_from('<hh',b,rt+0xC8)!=(0,0)
      or any(struct.unpack_from('<IIQQ',b,x)!=(0xFFFFFFFF,0x811C9DC5,0xFFFFFFFFFFFFFFFF,0xFFFFFFFFFFFFFFFF)for x in peers)):
   raise ValueError('Original peer source layout or initializer differs')
  graphs[tag]=dict(source=pin(p),snapshot=pin(q),graph=g,owned_wrappers=graph_owners.get(tag,[]),optional_import_range=list(struct.unpack_from('<hh',b,de+0x198)),peer_storage=dict(runtime_body=rt,capacity=len(peers),active_count=0,high_water_count=0,row_schema='808095A3',rows=[dict(offset=x,raw_hex=b[x:x+24].hex())for x in peers]),namespace_table_names=dict(local='exports',parent='imports, not a human actor name',external='property namespace aliases'))
 java={}
 for name,folder in [('NativeSolarSourceInputs','client/render'),('NativeSolarSourceGroup','client/render'),('NativeSolarWorkClock','client/render'),('NativeSolarActiveNodes','client/render'),('NativeSolarSourceEmitter','client/render'),('NativeSolarGrenadePhaseClock','ability'),('NativeSolarPhaseProvider','ability'),('NativeSolarLifecycleReferences','ability')]:
  p=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod'/folder/(name+'.java'));java[name]=pin(p)
 spec=dict(schema=1,inventory_hash=2216698406,source_version='245048.26.10.05.2202.v500_live.main',tool=pin(__file__),source_lock=pin(_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')),upstream_receipts={k:pin(EV/p)for k,p in paths.items()},source_graphs=graphs,current_unregistered_java_inputs=java,
  static_integration=dict(
   state_owner='one actual actor/owned graph instance; never key solely by effect hash or world-global hash',
   namespace='811C9DC5 is legitimate empty/default namespace, exact match;FFFFFFFF remains invalid; declared import/local alias preserved',
   initialize='copy each original source template value, retain graph dirty bits/import links/interpolator state; do not read uninitialized bootstrap globals as values',
   scalar_vector_publishers='retain exact owned8768/875C/364D/2DCC bindings and original initializer/getter; sourceinitial values are not permanent constants',
   action_application='actual admitted taglist ->A74B2C5B90/2C60E0; local parameter setter first, actual95CE import lookup+E0710 fallback; reset restores baseline; preserve query/apply two passes and original counts',
   first_actor_creation='sample34750 actual8 expressions through81B0 DB8C0, append95B99, instantiateA77F thenE03C0/E2680 import filter',
   pending_actor_creation='originalA754 pending/authority/reference gates ->BE4500 actual5 expressions through81B0 DB8C0, instantiateA7BD thenimport filter',
   child_actor_creation='A7BD Work13 actual5 expressions through10E7980/10EF890, create1AD9E per admittedWork invocation thenimport filter',
   sampling='creation values are snapshots at original requests; later parent scope bindings and unlink template restore stay separate; no perpetual live root alias',
   evaluation='original float32 object AST/opcodes and feedback/interpolation; D216 owned activephase duration;72 guardeddivision+spline;FF333C5 acceleration4 state, not immediate1',
   group_bridge='NativeSolarSourceGroup consumes exact graph query at originalgroup stage; unknown/currentlyunbound import follows original source/link rules, not manufacturedGeneric vectors',
   emitter_bridge='NativeSolarSourceInputs only supplies descriptor/view/scene inputs; it does not own named graph state;NativeSolarSourceEmitter remains downstream of actualWork/phase and graph providers',
   phase_bridge='NativeSolarPhaseProvider retains source365Bvs365E distinction and caller-resolvedruntime references;NativeSolarLifecycleReferences selects originalpatterns only afteractualadmission',
   lifecycle='each actual actor graph retains its own allocation and originalclear/unlink; childAD9E andC304C9 cannot become an ancestor provider by equalhash alone'),
  actual_creation_expressions=receipts['creation']['stages'],actual_child_creation_expressions=receipts['child']['creation_inputs'],actual_owned_parameter_publishers=receipts['publishers']['actual_parameter_providers'],actual_action_graph_fallback=receipts['action_fallback']['actual3C'],
  root_original_getters=receipts['root']['source_bindings'],
  remaining=[dict(owner='80A5A74B',keys=['F6F1C6C2','3C7695DB','42771EB3'],edge='actual selectedlocal/shared modifier tags and admission; writer/target/reset known'),dict(owner='whole Solar Grenade',edge='actual frame graph stage/property/peer forwarding, actor tags/flags/completion and whole-skill recursive owned effects remain explicit business owners')],
  eligibility=dict(source_only=True,whole_skill_complete=False,runtime_registration_allowed=False,partial_effect_test_allowed=False,compilation_allowed=False,VM_execution_allowed=False,GL_MC_execution_allowed=False),production_modified=False,QA_modified=False,original_callbacks_executed=False)
 if a.recursive_report:spec['actual_owned_recursive_source']=pin(a.recursive_report)
 scope_proof=EV/'solar_grenade_actor_scope_owned_admission_run1/report.json'
 if scope_proof.exists():spec['basic_cast_35726_parent811_template_admission']=pin(scope_proof)
 spec['source_graph_count']=len(graphs);spec['source_channel_count']=sum(len(x['graph']['channels'])for x in graphs.values())
 p=a.out/'integration_spec.json';p.write_text(json.dumps(spec,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
