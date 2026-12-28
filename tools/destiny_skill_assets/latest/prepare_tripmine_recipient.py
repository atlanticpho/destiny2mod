"""Re-read only the positively selected Tripmine Guardian response. No client or native code execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys,json,struct,hashlib,copy,argparse
from pathlib import Path
ROOT=_project_path(Path('E:/destiny2mod-template-1.21.10'));sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/p))for p in('tools/weapon_pipeline','tools/destiny_skill_assets/latest','build/weapon-tools/python','build/current_ability_bind_followup')]
import prepare_tripmine_continuation as t
from source_object_channels import component
from hud_transition import decode_scalar_curve
from close_solar_grenade_group_dispatch import predicate
from prepare_thermite_continuation import timeline,emitters
from divinity_current_native_index import CurrentNativeIndex,BASE
S=t.SOURCE/'direct_followup_20261018_run1'
D=_project_path(ROOT/'src/main/resources/assets/destiny2mod');OLD='native_skills/tripmine_full/source_run10/';NEW='native_skills/tripmine_full/source_run11/'
def enc(x):return(json.dumps(x,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
def sha(b):return hashlib.sha256(b).hexdigest()
def pin(p):b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=sha(b))
def require(v,msg):
 if not v:raise ValueError(msg)
def export(out):
 out.mkdir(parents=True,exist_ok=True);b=(S/'selected_target_components/raw/80C3106B.bin').read_bytes();d=t.base.resource(b,24)[1];rt=t.base.resource(b,16)[1]
 require((d,rt)==(2952,208),'Sequence source schema/body differs');require((b[d+0x3A8],b[rt+0x342])==(9,0),'Original automatic start changed')
 nodes=t.base.sequence_nodes(b)
 for index in(2,3):require(b[next(n for n in nodes if n['group']=='group'and n['index']==index)['offset']+30]==1,'Selected recipient original loop changed')
 for n in nodes:
  a=n['offset']
  if n['group']=='work':n.update(kind=b[a+28],flags=f'{t.base.u32(b,a+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',b,a+12)),configured_duration_range=list(struct.unpack_from('<2f',b,a+20)))
  else:require(predicate(b,a,48)is None and predicate(b,a,56)is None,'Recipient acquired a predicate')
 manifest=dict(phases=[dict(mc_phase='GUARDIAN_RECIPIENT_G6',sequences=[dict(sequence='80C3106B',source=pin(S/'selected_target_components/raw/80C3106B.bin'),nodes=nodes)])])
 (out/'recipient_source.json').write_bytes(enc(manifest));timeline(out,'recipient_source.json',t.ITEM);emitters(out,'recipient_source.json',t.ITEM)
 guardian=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/raw');tags=(guardian/'80C3035E.bin').read_bytes();cls,at=t.base.resource(tags,24);require(cls==0x80809775,'Guardian tag definition differs')
 vector=struct.unpack_from('<14I',tags,at+0x68);require(vector==tuple([0]*9+[0x80000000]+[0]*4),'Guardian authored tag vector differs')
 c66=(t.SOURCE/'damage_run1/visual_components/raw/80C31066.bin').read_bytes();require(predicate(c66,12816,48)['offset']==12928,'G6 predicate differs');mask=12956;required=struct.unpack_from('<14I',c66,mask);excluded=struct.unpack_from('<14I',c66,mask+56)
 require(any(x&y for x,y in zip(vector,required))and not any(x&y for x,y in zip(vector,excluded)),'Static Guardian selection no longer positive')
 g=component((guardian/'80C30362.bin').read_bytes(),'80C30362');E=g['channels']['E0862153'];require(E['index']==172 and E['bytecode']=='42004c00'and E['expression']==dict(op='constant',value=[1.,1.,1.,1.]),'Guardian E086 actual producer changed')
 require(any(x['hash']=='E0862153'and x['channel_index']==172 and x['namespace']=='811C9DC5'for x in g['namespace_tables']['local']),'Guardian actual export absent')
 a4=component((S/'selected_target_components/raw/80C310A4.bin').read_bytes(),'80C310A4');F=a4['channels']['414428AF'];require(F['inputs']==['066031AE','E0862153'],'Actual414 inputs differ')
 require(F['bytecode']=='420042014a000203420242034a010302034c00','Actual414 program changed')
 native=CurrentNativeIndex();proof=[]
 for a,want in[(0x10E8781,'mov edx, dword ptr [rdx + 0x2c]'),(0x17244B0,'cmp qword ptr [rdi + 0x10], 0')]:
  i=next(native.md.disasm(native.image[a:a+15],BASE+a,count=1));actual=i.mnemonic+' '+i.op_str;require(actual==want,f'Actual reader {a:X} differs: {actual}');proof.append(dict(rva=f'{a:08X}',instruction=actual,bytes=i.bytes.hex()))
 source=Solar=json.loads((D/'native_skills/solar_full/source_run12/catalog.json').read_bytes());part={x['tag']:x for x in Solar['particles']}
 for tag in('80A5B75A','80A5B774'):
  raw=(S/'selected_target_visuals/raw'/(tag+'.bin')).read_bytes();ref=part[tag]['source'];require(sha(raw)==ref['sha256'],'Shared original particle drift')
  cpu=f'{t.base.u32(raw,0):08X}';require(sha((S/'selected_target_program_materials/raw'/(cpu+'.bin')).read_bytes())==Solar['CPU'][cpu]['source']['sha256'],'Shared original CPU drift')
 contract=dict(schema=1,item=t.ITEM,selected_path=['C38F73/Work2','C3BA57/C31066','G6/Work4 kind16','C3BA81/C3106B'],native_image_sha256=native.sha256,
  source_auto_start=dict(definition_flags=9,mode342=0,readers=['10EE680','10EAF00']),guardian_tags=dict(component='80C3035E',definition_schema='80809775',definition_offset=at,vector=[f'{x:08X}'for x in vector],required=[f'{x:08X}'for x in required],excluded=[f'{x:08X}'for x in excluded],mask_offset=mask,runtime30_68_not_recovered=True),
  E0862153=dict(graph='80C30362',channel=172,export=E['forwarding']['entry'],bytecode=E['bytecode'],value=1),
  window=dict(component='80C31069',getter='4003 mode2 /1724420',parent10='live writer unresolved; not silently attached to MC health',hold_source_bits='3D088889',decay_source_bits='40800000',reader_denominator_bits='3C23D70A',MC_amount='min(1,dHP/maxHP + dGuardianShield/50 + dOvershield/actualPreOvershield) * .01; absent overshield contributes no delta',MC_amount_is_native_damage=False),
  named_inputs=dict(source414_bytecode=F['bytecode'],source414_expression=F['expression'],E0862153='actual Guardian exported constant1',value23F78DB7='C310A4 computed constant1',value9EAFCBCF='MC actual viewer/caster relation; original parent producer unknown',D3583E54='C310A4 literal local initial0; MC emits no receiver update; original dynamic message producer unknown'),
  MC_recipient='Only real ownC2E137 accepted positive actual HP/Guardian shield/overshield decrease on CLASS_CHOSEN ServerPlayer; Pre HIGHEST snapshot then Post LOWEST; never allLiving or a forged Guardian NPC bitvector',MC_response='Real target pose and actual captured rendered Guardian body; original Work clocks/repeat flags preserved inside one explicit MC response window, then stop heads and retain existing original CPU tails; target death/removal/level loss also stops this MC response',
  MC_lifecycle=dict(head_window_source_seconds=5,original_repeating_groups=[2,3],native_component_expiry='Unknown scene5EA770+1BF8 timer0/4/8 producer; original C31069 expiry is not recovered and Work duration is not component lifetime',window_origin='Explicit MC single-response policy, not original native total lifetime',late_receipt='Keep actual cast simulation time; advance original damage window in <=1/60 source steps to actual elapsed, initialize original timeline at actual elapsed; do not replay historical poses or expired MC windows',retirement='Stop source heads at MC response window; existing CPU tails drain before whole cast source_tail_retired'),
  blocked={'C3109E':'remaining dynamic named input gates/typed recipient providers not recovered; not enabled by default','G23':'original NPC tag mapping to Minecraft actors unprovided'},
  native_readers=proof,sources={tag:pin(p)for tag,p in[('80C3106B',S/'selected_target_components/raw/80C3106B.bin'),('80C31066',t.SOURCE/'damage_run1/visual_components/raw/80C31066.bin'),('80C310A4',S/'selected_target_components/raw/80C310A4.bin'),('80C30362',guardian/'80C30362.bin'),('80C3035E',guardian/'80C3035E.bin'),('80C304B0',guardian/'80C304B0.bin')]},orange_world_producer_found=False,visual_acceptance_passed=False,native_full_runtime_restored=False)
 (out/'contract.json').write_bytes(enc(contract))
 # Exact original Work5. This source leaf shares its actual stage7 material with Solar12.
 w=5896;override=(S/'selected_target_visuals/raw/80C3A6F6.bin').read_bytes();strength=decode_scalar_curve(b,w+0x50,'latest',input_names=['age','bound']);require(strength['expression']==dict(op='constant',value=[1.,1.,1.,1.]),'Work5 strength changed');require(not t.base.array(b,w+0x90,16)and not t.base.array(b,w+0xd8,16),'New envelope needs real consumer')
 work5=dict(sequence='80C3106B',work=3,offset=w,override='80C3A6F6',additional_stage7='80C3A6F1',original_work=b[w:w+528].hex(),original_override=override.hex(),strength=strength)
 (out/'work5.json').write_bytes(enc(work5))
 oldcat=json.loads((D/OLD/'catalog.json').read_bytes());files={};cache={}
 private_parameters={x['resource'].split(OLD,1)[1]for k,x in oldcat['parameters'].items()if k.startswith('tripmine_')and x['resource'].startswith('destiny2mod:'+OLD)}
 def store(name,raw):files[name]=raw;return dict(resource='destiny2mod:'+NEW+name,bytes=len(raw),sha256=sha(raw))
 def visit(x):
  if isinstance(x,list):return[visit(v)for v in x]
  if not isinstance(x,dict):return x
  if all(k in x for k in('resource','bytes','sha256'))and x['resource'].startswith('destiny2mod:'+OLD):
   name=x['resource'].split(OLD,1)[1]
   if name not in cache:
    raw=(D/OLD/name).read_bytes();require(len(raw)==x['bytes']and sha(raw)==x['sha256'],'Stale source10 reference')
    # Existing visual/AST/shared parameter payloads stay byte-for-byte frozen. Their
    # catalog descriptors change prefix only; reformatting JSON changes the
    # authenticated AST ABI descriptor and breaks frozen9/4 consumers.
    if name in private_parameters:raw=enc(visit(json.loads(raw)))
    cache[name]=store(name,raw)
   return dict(x,**cache[name])
  return{k:visit(v)for k,v in x.items()}
 cat=visit(oldcat)
 def param(key):ref=cat['parameters'][key];return json.loads(files[ref['resource'].split(NEW,1)[1]])
 tl=param('tripmine_timeline');tl['sequences']+=json.loads((out/'native_timeline_v2.json').read_bytes())['sequences'];cat['parameters']['tripmine_timeline']=store('parameter/timeline.json',enc(tl))
 em=param('tripmine_emitters');em['works']+=json.loads((out/'native_emitters.json').read_bytes())['works'];cat['parameters']['tripmine_emitters']=store('parameter/emitters.json',enc(em))
 aux=param('tripmine_auxiliary')
 for node in nodes:
  if node.get('kind')not in(23,33):continue
  a=node['offset'];kind=node['kind'];tag=f'{t.base.u32(b,a+(0x28 if kind==23 else 0x24)):08X}'
  aux['works'].append(dict(sequence='80C3106B',work=node['index'],kind=kind,offset=a,tag=tag,original_work=b[a:a+(304 if kind==33 else 256)].hex(),original_resource=(S/'selected_target_visuals/raw'/(tag+'.bin')).read_bytes().hex()))
 cat['parameters']['tripmine_auxiliary']=store('parameter/auxiliary.json',enc(aux))
 cat['parameters']['tripmine_recipient_work5']=store('parameter/recipient_work5.json',enc(work5));cat['parameters']['tripmine_recipient_contract']=store('parameter/recipient_contract.json',enc(contract))
 require(all(cat[k]==visit(oldcat[k])for k in('stages','CPU','particles','textures','models','model_buffers','skeletons','scene')),'Changed visual payload rows')
 cat['recipient_existing_resource_catalog']='Solar12 current exact original particle/CPU/GPU/Work5/light/screen payload, not a borrowed visual substitution'
 files['catalog.json']=enc(cat)
 target=out/'source_run11'
 for name,raw in files.items():p=target/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(raw)
 print(dict(output=str(target),catalog_sha256=sha(files['catalog.json']),new_visual_payloads=0,private_files=len(files),orange_world_producer_found=False))
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--out',type=Path,default=t.SOURCE/'recipient_20261018_run1/exports');a=p.parse_args();export(a.out)
