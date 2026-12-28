"""Bounded Burning Maul CAST119 export; never installs or modifies other families."""
from __future__ import annotations
import argparse,copy,hashlib,json,re,sqlite3,struct,sys
from pathlib import Path
ROOT=Path('E:/destiny2mod-template-1.21.10');S=Path('E:/A2/solar_burning_maul_20261018_run1')
sys.path[:0]=[str(ROOT/'tools/destiny_skill_assets/latest'),str(ROOT/'tools/weapon_pipeline')]
import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import timeline,emitters
from stage_solar_grenade_light_inputs import parameters
from hud_transition import decode_scalar_curve
O=S/'cast_stage1';P=ROOT/'src/main/resources/assets/destiny2mod';ITEM=2747500760
PREFIX='native_skills/burning_maul_cast/source_run1/'
def enc(v):return json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n'
def save(p,v):
 p=Path(p);p.parent.mkdir(parents=True,exist_ok=True);p.write_text(v if isinstance(v,str)else enc(v),encoding='utf8',newline='\n')
def tags(p,v):save(p,'\n'.join(sorted(set(v)))+'\n')
def catalogs():
 result=[]
 for pin in sorted((ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render').glob('Native*SourceAssetPins.java')):
  if pin.stem=='NativeBurningMaulSourceAssetPins':continue
  t=pin.read_text('utf8');loc=re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"',t);sha=re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',t)
  if not loc or not sha:continue
  b=(P/loc[1]).read_bytes();assert hashlib.sha256(b).hexdigest()==sha[1],pin
  result.append((pin.stem,sha[1],json.loads(b)))
 return result
def pinned(r):
 p=P/r['resource'].split(':',1)[1];b=p.read_bytes();assert len(b)==r['bytes']and hashlib.sha256(b).hexdigest()==r['sha256'];return p
def raw(tag):
 for folder in [S/'cast_inputs/raw',S/'cast_aux_inputs',S/'cast_aux_parameters',Path('E:/A2/solar_element_inputs_20261013_run1/raw'),Path('E:/A2/solar_element_particles_20261013_run1/raw'),Path('E:/A2/solar_element_owners_20261013_run1/raw'),base.SK/'priority_actions_20261012/owned_run1/raw',base.SK/'remaining_actions_mesh_20261012/mesh/props_run3/raw']:
  p=folder/(tag+'.bin')
  if p.is_file():return p
 for _,_,cat in catalogs():
  for kind in ['CPU','particles']:
   row=next((r for r in cat.get(kind,[])if r['tag']==tag),None)if kind=='particles'else cat.get(kind,{}).get(tag)
   if row:return pinned(row['source'])
 raise FileNotFoundError('Required exact CAST source '+tag)
def plan():
 scope=base.read(S/'direct_stage1/cast_no_predicate_scope.json');candidate=base.read(S/'direct_stage1/source_timeline_input.json')
 phase=copy.deepcopy(candidate['phases'][0]);phase['sequences']=[r for r in phase['sequences']if r['sequence']=='80C3B374'];phase['mc_phase']='CAST'
 save(O/'source.json',dict(item=ITEM,phases=[phase],actual_action=119,request_key='334F4A72',scope=scope))
 timeline(O,'source.json',ITEM);emitters(O,'source.json',ITEM)
 e=base.read(O/'native_emitters.json');e['works']=[r for r in e['works']if r['work_index']in scope['unconditional_particle_work_indices']];save(O/'selected_emitters.json',e)
 assert len(e['works'])==23
 rows=[];inputs=set();mats=set();aux=[]
 for tag in scope['selected_particles']:
  p=raw(tag);b=p.read_bytes();slots=[dict(offset=a,tag=f'{base.u32(b,a):08X}')for a in(0,8,12,20,24)]
  rows.append(dict(particle=tag,source=base.ref(p),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots))
  inputs.update(r['tag']for r in slots if r['tag']!='FFFFFFFF');mats.update(r['tag']for r in slots[1:]if r['tag']!='FFFFFFFF')
 save(O/'direct_particle_inputs.json',dict(item=ITEM,particles=rows,programs=sorted({r['program']for r in rows})))
 known=catalogs();known_cpu={t for _,_,c in known for t in c.get('CPU',{})};known_mat={r['material']for _,_,c in known for r in c.get('stages',[])}
 tags(O/'new_material_tags.txt',mats-known_mat);tags(O/'new_input_tags.txt',inputs-known_cpu-known_mat)
 source=raw('80C3B374');b=source.read_bytes();runtime=base.resource(b,16)[1]
 for n in phase['sequences'][0]['nodes']:
  if n['group']!='work'or n['index']not in [8,13,14,18,19]:continue
  at=n['offset'];kind=n['kind'];pointer=base.array(b,runtime+0xD0,48)[n['index']]+32;state=pointer+struct.unpack_from('<q',b,pointer)[0]
  row=dict(sequence='80C3B374',work=n['index'],kind=kind,offset=at,tag=f'{base.u32(b,at+(0x28 if kind==23 else 0x24)):08X}',source=base.ref(source),original_work=b[at:at+{23:256,33:304,39:64}[kind]].hex(),original_runtime=b[state:state+(96 if kind==39 else 40)].hex())
  if kind==39:
   curves=[]
   for relative in (0x40,0x88,0xD0):
    a=at+relative;curve=decode_scalar_curve(b,a,'latest',input_names=['age','bound']);code=bytes(b[x]for x in base.array(b,a,1));bits=[list(struct.unpack_from('<4I',b,x))for x in base.array(b,a+16,16)];refs=[base.u32(b,x)for x in base.array(b,a+48,4)]
    curves.append(dict(relative_offset=relative,source_offset=a,source_raw72=b[a:a+72].hex(),bytecode=code.hex(),constant_bits=[[f'{v:08X}'for v in r]for r in bits],bound_references=refs,expression=curve['expression']))
   assert all(c['expression']==dict(op='constant',value=[1.0]*4)for c in curves)
   row['owned_frame_opacity_contract']=dict(schema=1,policy='SOURCE_WORK39_CONSTANT_CURVES',value=1.0,constant_bits='3F800000',source_sequence='80C3B374',source_work=n['index'],definition_offset=at,curve_offsets=[64,136,208],curves=curves,fade_offsets=[128,200],fade_bits=[f'{base.u32(b,at+x):08X}'for x in(128,200)],source_flags_bits=f'{base.u32(b,at+8):08X}')
  aux.append(row)
 save(O/'auxiliary_edges.json',dict(item=ITEM,works=aux));tags(O/'auxiliary_tags.txt',{r['tag']for r in aux})
 for tag in sorted({r['program']for r in rows}):
  p=raw(tag);ast=base.decoder.decode(p.read_bytes());save(O/'cpu'/tag/'decoded.json',ast)
 save(O/'selection.json',dict(item=ITEM,MC_selection='ACTUAL_PAID_ACTION119_REQUEST334F4A72_OWN_C3B374',source_action_is_not_primary_or_secondary=True,unconditional_particle_work_indices=scope['unconditional_particle_work_indices'],withheld_conditional_groups=[3,14,18,24,25,26],required_missing_input_is_zero=False,super_lifetime='Keep cast association until actual END/STOP plus source tails; CAST_END does not mean super END',business_kinds=[2,6,13,14,18,19,21],native_business_host_recovered=False,visual_acceptance_passed=False))
 print(dict(particles=len(rows),new_materials=sorted(mats-known_mat),auxiliary_tags=sorted({r['tag']for r in aux})))
def auxiliary():
 rows=[];mats=set();params=set();luts=set()
 for edge in base.read(O/'auxiliary_edges.json')['works']:
  row=copy.deepcopy(edge);p=raw(row['tag']);b=p.read_bytes();row.update(original_resource=b.hex(),resource_source=base.ref(p))
  if row['kind']==33:
   v=[f'{base.u32(b,a):08X}'for a in(0xD0,0xE0,0xE8,0xEC)];mats.update(v[:2]);params.update(v[2:]);row.update(raster=v[0],compute=v[1],shading=v[2],visibility=v[3])
  elif row['kind']==23:
   v=[f'{base.u32(b,a):08X}'for a in(0x40,0x44)];params.update(v);row.update(weight=v[0],effect=v[1]);row.update(first_material=f'{base.u32(b,0x34):08X}',second_material=f'{base.u32(b,0x38):08X}');mats.update(row[x]for x in('first_material','second_material'));luts.update(f'{base.u32(b,a):08X}'for a in(0x2C,0x30))
  elif row['kind']==39:
   main=f'{base.u32(b,0x18):08X}';params.add(main);elements=[]
   for at in base.array(b,0x20,12):
    mat=f'{base.u32(b,at):08X}';parameter=f'{base.u32(b,at+4):08X}';mats.add(mat);params.add(parameter);elements.append(dict(material=mat,parameters=parameter,flags=base.u32(b,at+8)))
   row.update(main_parameters=main,elements=elements)
  rows.append(row)
 mats.discard('FFFFFFFF');params.discard('FFFFFFFF');luts.discard('FFFFFFFF');known=catalogs();knownmat={r['material']for _,_,c in known for r in c['stages']}
 save(O/'auxiliary.json',dict(item=ITEM,works=rows));tags(O/'auxiliary_parameter_tags.txt',params);tags(O/'auxiliary_material_tags.txt',mats);tags(O/'new_auxiliary_material_tags.txt',mats-knownmat);tags(O/'auxiliary_input_tags.txt',mats|params);tags(O/'screen_lut_tags.txt',luts)
 print(dict(auxiliary=len(rows),new_materials=sorted(mats-knownmat),parameters=sorted(params),screen_luts=sorted(luts)))
def runtime():
 source=raw('80C3B374');b=source.read_bytes();rt=base.resource(b,16)[1];de=base.resource(b,24)[1];cache=rt+0x260
 row=dict(sequence='80C3B374',source=base.ref(source),groups=[dict(offset=a,fields=list(struct.unpack_from('<4BH',b,a)))for a in base.array(b,de+0x230,6)],routes=[dict(offset=a,kind=b[a],start=b[a+1],count=b[a+2],flags=struct.unpack_from('<H',b,a+4)[0],name=f'{base.u32(b,a+8):08X}',actor=b[a+12])for a in base.array(b,de+0x240,16)],poses=[list(struct.unpack_from('<8I',b,a))for a in base.array(b,cache+0x30,32)],flags=[struct.unpack_from('<H',b,a)[0]for a in base.array(b,cache+0x40,2)],external=[list(struct.unpack_from('<8I',b,a))for a in base.array(b,cache+0x20,32)])
 save(O/'routes.json',dict(sequences=[row]));known=catalogs();conversion=base.read(S/'cast_converted1/stages.json')['rows'];allstages=conversion+[r for _,_,c in known for r in c['stages']]
 parts=base.read(O/'direct_particle_inputs.json')['particles'];workrows=[];geometries={};containers=set()
 for w in base.read(O/'selected_emitters.json')['works']:
  names=set();runtime_inputs=[]
  for p in w['particles']:
   r=next(r for r in parts if r['particle']==p['particle']);cpu=raw(r['program']).read_bytes();geometries[p['particle']]=cpu[0x154]
   mats={x['tag']for x in r['direct_slots'][1:]if x['tag']!='FFFFFFFF'};stack=[base.read(O/'cpu'/r['program']/'decoded.json')]+[s['TFX']for s in allstages if s['material']in mats]
   while stack:
    v=stack.pop()
    if isinstance(v,dict):
     if v.get('op')=='channel'or v.get('kind')=='object_channel':names.add(v['key'])
     if v.get('kind')in('float','vec4','texture','uav')and 'extern'in v:runtime_inputs.append(v)
     stack.extend(v.values())
    elif isinstance(v,list):stack.extend(v)
   if cpu[0x154]==1:
    with sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:
     h=f'{struct.unpack_from("<Q",raw(p['particle']).read_bytes(),40)[0]:016X}';targets=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(h,))));assert len(targets)==1 and targets[0][1]==0x80806929
     containers.add(f'{targets[0][0]:08X}')
  workrows.append(dict(work=w['work_index'],particles=[p['particle']for p in w['particles']],required_named_inputs=sorted(names),withheld_for_missing_named_inputs=bool(names),source_location_selectors=[p['selectors']for p in w['particles']],runtime_extern_consumers=list({enc(x):x for x in runtime_inputs}.values())))
 save(O/'work_inputs.json',dict(item=ITEM,works=workrows,boundary='No unknown object-channel fallback. Shared frame externs are actual renderer interfaces, not inferred native live values. Geometry and poses remain individually required.'))
 tags(O/'particle_container_tags.txt',containers)
 at=32680;assert b[at+28]==5;tags(O/'body_override_tags.txt',[f'{base.u32(b,at+0x24):08X}'])
 print(dict(executable_named_input_closure=sum(not r['withheld_for_missing_named_inputs']for r in workrows),required_missing=[r for r in workrows if r['withheld_for_missing_named_inputs']],geometry=geometries,containers=sorted(containers),missing_aux_params=[t for t in(O/'auxiliary_parameter_tags.txt').read_text().split()if not any(t in c['parameters']for _,_,c in known)],missing_LUTs=[t for t in(O/'screen_lut_tags.txt').read_text().split()if not any(t in c['textures']for _,_,c in known)]))
def stage(verify=False):
 known=catalogs();used=set();files={}
 def provided(kind,tag):
  for i,(_,_,cat)in enumerate(known):
   present=any(r['tag']==tag for r in cat.get(kind,[]))if kind=='particles'else any(r['material']==tag for r in cat.get('stages',[]))if kind=='stages'else tag in cat.get(kind,{})
   if present:used.add(i);return True
  return False
 def store(name,b):
  if isinstance(b,str):b=b.encode('utf8')
  name=name.lower();assert name not in files or files[name]==b;files[name]=b
  return dict(resource='destiny2mod:'+PREFIX+name,bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
 conversion=base.read(S/'cast_converted1/stages.json');assert conversion['stage_count']==conversion['converted']==8 and not conversion['errors']
 body=base.read(S/'body_converted2/stages.json');assert body['stage_count']==body['converted']==4 and not body['errors']
 conversion['rows']+=body['rows']
 stages=[]
 for r in conversion['rows']:
  stages.append(dict(material=r['material'],stage=r['stage'],material_stage=r['material_stage'],TFX=r['TFX'],ABI=r['ABI'],original_metadata=r['original_metadata'],source_DXBC=r['source_DXBC'],body_sha256=r['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store(f'shader/{r["material"]}_{r["stage"]}.glsl',Path(r['wrapper']['path']).read_bytes())))
 local_mats={r['material']for r in stages};cpus={};particles=[]
 for r in base.read(O/'direct_particle_inputs.json')['particles']:
  tag=r['particle'];cpu=r['program']
  if not provided('particles',tag):particles.append(dict(tag=tag,source=store('particle/'+tag+'.bin',raw(tag).read_bytes()),slots={str(x['offset']):x['tag']for x in r['direct_slots']}))
  if not provided('CPU',cpu):
   b=raw(cpu).read_bytes();ast=(O/'cpu'/cpu/'decoded.json').read_bytes();assert json.loads(ast)['source_sha256']==hashlib.sha256(b).hexdigest();cpus[cpu]=dict(source=store('cpu/'+cpu+'.bin',b),AST=store('cpu/'+cpu+'.json',ast))
  for slot in r['direct_slots'][1:]:
   if slot['tag']!='FFFFFFFF'and slot['tag']not in local_mats:assert provided('stages',slot['tag']),('Missing actual slot material',tag,slot)
 params={}
 for tag in(O/'auxiliary_parameter_tags.txt').read_text().split():assert provided('parameters',tag),('Missing actual auxiliary parameter',tag)
 for tag in(O/'auxiliary_material_tags.txt').read_text().split():assert provided('stages',tag),('Missing actual auxiliary shader',tag)
 for tag in(O/'screen_lut_tags.txt').read_text().split():assert provided('textures',tag),('Missing actual screen LUT',tag)
 source=raw('80C3B374');b=source.read_bytes();at=32680;override=S/'body_override/80A5A8D8.bin';ob=override.read_bytes()
 assert b[at+28]==5 and base.u32(b,at+36)==0x80A5A8D8
 add=list(struct.unpack_from('<24h',ob,16));replace=list(struct.unpack_from('<24h',ob,64));assert add==[-1]*7+[0,5]+[-1]*15 and replace==[-1]*24 and base.u32(ob,8)==0x180 and base.u32(ob,12)==0
 materials=[f'{base.u32(ob,a):08X}'for a in base.array(ob,112,4)];assert materials[0]=='80A5A8D3'and materials[5]=='80C36A7B'
 strength=decode_scalar_curve(b,at+0x50,'latest',input_names=['age','bound']);assert strength['expression']==dict(op='constant',value=[1.0]*4) and base.u32(b,at+0x90)==base.u32(b,at+0xD8)==0
 parameter=f'{base.u32(ob,0x80):08X}';assert provided('parameters',parameter)
 bodycontract=dict(item=ITEM,works=[dict(sequence='80C3B374',work=30,offset=at,source=base.ref(source),original_work=b[at:at+304].hex(),resource='80A5A8D8',resource_source=base.ref(override),original_resource=ob.hex(),additional=add,replacement=replace,materials=materials,shader_parameter=parameter,strength=strength,source_fade_times_bits=['00000000','00000000'],selected=[dict(stage=7,index=0,material=materials[0]),dict(stage=8,index=5,material=materials[5])],MC_surface_policy='Actual captured posed body/FP hand. Original additional0/5 materials; no native9436 model equivalence claim',distortion='Source stage8 encoded signed-pair RGBA8 at half size with actual3:15 depth; never scene-colour or white replacement',original_strength_reader='Native3434E0 same actual Work selectedDuration/remaining and authored constant1 curve')])
 save(O/'body_overrides.json',bodycontract)
 # Actual selected shader texture object expressions must be supplied through
 # shared extern contracts or immutable texture providers. No fake images.
 for r in conversion['rows']:
  for texture in r['material_stage'].get('textures',[]):assert provided('textures',texture['tag']),('Actual selected material texture missing',r['material'],r['stage'],texture['tag'])
  stack=[r['TFX']]
  while stack:
   v=stack.pop()
   if isinstance(v,dict):
    if v.get('op')=='texture':assert provided('textures',v['tag'])
    stack.extend(v.values())
   elif isinstance(v,list):stack.extend(v)
 geom={};evidence=[];modes={}
 for r in base.read(O/'direct_particle_inputs.json')['particles']:
  cpu=raw(r['program']).read_bytes();mode=cpu[0x154];modes[r['particle']]=mode
  if mode!=1:continue
  b=raw(r['particle']).read_bytes();h=f'{struct.unpack_from("<Q",b,40)[0]:016X}'
  with sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:targets=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(h,))))
  assert len(targets)==1 and targets[0][1]==0x80806929;container=f'{targets[0][0]:08X}';p=S/'particle_containers'/(container+'.bin');cb=p.read_bytes();rows=base.array(cb,16,4);assert len(rows)==1;model=f'{base.u32(cb,rows[0]):08X}';assert provided('models',model)
  geom[r['particle']]=model;evidence.append(dict(particle=r['particle'],CPU=r['program'],source=base.ref(raw(r['particle'])),mode=1,container=container,container_source=base.ref(p),model=model))
 save(O/'geometry.json',dict(item=ITEM,particle_models=geom,actual_geometry_modes=modes,source_mesh_bindings=evidence,segments=[],existing_segment='80C3478A has exact existing shared C34782/C34785 mode4 ABI; no inferred layout'))
 policy=base.read(O/'selection.json');policy['MC_host_inputs']=dict(spatial_bounds='Each actual pose centre plus circumsphere radius of actual MC owner AABB, converted once through common Metric; source FX authored bounds producer unknown',creation_flags='MC creation envelope0: no MC native-pool/compound merge feature; allocator separately copies original CPU44 bits19/21 and geometry adjacency',registry='MC actual paid actor with source suppression bits clear; local IDs not original entity handles',owner_view_mask='MC mask255/current FP-or-TP view class; no source owner native runtime recovered',origin='Actual MC interpolated owner root for source owner routes; original named C3ACBF rows composed with same-cast119 final hand/chest frames; missing capture is absent',rng='MC deterministic per-paid-cast shared LCG seed, native global RNG sequence not recovered')
 save(O/'selection.json',policy)
 for key,name in [('source_contract','source.json'),('timeline','native_timeline_v2.json'),('emitters','selected_emitters.json'),('selection','selection.json'),('work_inputs','work_inputs.json'),('routes','routes.json'),('auxiliary','auxiliary.json'),('geometry','geometry.json'),('body_overrides','body_overrides.json')]:params['burning_maul_'+key]=store('parameter/'+key+'.json',(O/name).read_bytes())
 deps={known[i][0]:known[i][1]for i in sorted(used)}
 cat=dict(item=ITEM,format=1,stages=stages,CPU=cpus,particles=particles,parameters=params,textures={},models={},model_buffers={},skeletons={},scene={},dependencies=deps,source_only=True,runtime_admitted=True,whole_skill_test_allowed=False,visual_acceptance_passed=False,scope='Own accepted119 C3B374 CAST.23 unconditional particles,21 named-input closed; W32/33 and conditional groups remain individually withheld. Own held family is separate. No primary/heavy semantic substitution.')
 content=enc(cat);store('catalog.json',content);out=S/'runtime_assets'/PREFIX
 for name,b in files.items():
  path=out/name
  if verify:assert path.read_bytes()==b,('Stale staged output',path)
  else:
   if path.is_file()and path.read_bytes()!=b:assert not(P/PREFIX/'catalog.json').exists(),('Immutable installed bundle',path)
   path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(b)
 sha=hashlib.sha256(content.encode()).hexdigest()
 pin='package com.atlanticpho.destiny2mod.client.render;\n/** Exact own Maul CAST resources; not visual acceptance. */\nfinal class NativeBurningMaulSourceAssetPins {\n static final String CATALOG="destiny2mod:'+PREFIX+'catalog.json";\n static final String SHA256="'+sha+'";\n static final boolean RUNTIME_ADMITTED=true;\n private NativeBurningMaulSourceAssetPins(){}\n}\n'
 if verify:assert(P/PREFIX/'catalog.json').read_text('utf8')==content,('Installed immutable source1 catalog differs',PREFIX)
 else:save(S/'stagedJava/NativeBurningMaulSourceAssetPins.java',pin);save(S/'cast_bundle_receipt.json',dict(item=ITEM,catalog_sha256=sha,files=len(files),stages=len(stages),CPU=len(cpus),particles=len(particles),parameters=len(params),dependencies=deps,bundle=str(out),tool=base.ref(__file__),production_written=False))
 print(dict(catalog_sha256=sha,files=len(files),dependencies=deps,verified=verify))
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('action',choices=['plan','auxiliary','runtime','stage']);p.add_argument('--verify',action='store_true');p.add_argument('--legacy-source1',action='store_true');a=p.parse_args()
 if a.action=='stage' and not a.legacy_source1:
  # Source2 retains the exact source1 visual references and adds the actual
  # Work3 writer. Never regenerate the superseded source1 pin over this pin.
  stage(True)
  import subprocess
  subprocess.run([sys.executable,str(Path(__file__).with_name('prepare_burning_maul_cast_parameters.py')),'--verify'],check=True)
 else:stage(a.verify)if a.action=='stage'else globals()[a.action]()
