"""Reproduce current HOS basic source3. Default: read-only byte verification.

Only exact selected resources are read. Source1/2/3 remain immutable. Export
uses a caller-selected private directory, never production installation.
The inherited frozen visual payloads are authenticated and reused unchanged.

Historical source1 descriptions are preserved as snapshot metadata; no legacy
unknown-gate list is used to decide the current basic selection.

Stage exact HOS basic CONTACT W7/W8 -> C310C8.

Original source1 visual descriptors remain byte-for-byte identical. The four
child particles already belong to the existing Solar12 dependency; they are
not registered twice. Unknown ATTACK E14 and other child branches stay closed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,copy,hashlib,json,re,sqlite3,struct,sys,tempfile
if not __debug__:raise SystemExit('Source verification requires Python without -O')
sys.dont_write_bytecode=True
ROOT=_project_path(Path('E:/destiny2mod-template-1.21.10'))
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(ROOT/'tools/destiny_skill_assets/latest')),str(_project_path(ROOT/'build/weapon-tools/python'))]
import prepare_hammer_of_sol_attack_source as old
import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import timeline,emitters
from source_object_channels import component
from hud_transition import decode_scalar_curve
from divinity_current_native_index import CurrentNativeIndex,BASE
from hammer_of_sol_basic_modifier import build_basic_modifier
from hammer_of_sol_contact_elapsed import build_contact_elapsed

S=old.SOURCE;OUT=None;RT=None;ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
PREFIX='native_skills/hammer_of_sol_attack/source_run2/'

def enc(v):return (json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def save(name,v):
 p=RT/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(enc(v));return p
def read_ref(r):
 b=(ASSETS/r['resource'].split(':',1)[1]).read_bytes();assert len(b)==r['bytes']and hashlib.sha256(b).hexdigest()==r['sha256'];return b
def own_route(tag,path):
 b=path.read_bytes();rt=base.resource(b,16)[1];de=base.resource(b,24)[1];cache=rt+0x260
 gg=[(a,*struct.unpack_from('<4BH',b,a))for a in base.array(b,de+0x230,6)]
 rr=[]
 for a in base.array(b,de+0x240,16):
  kind,start,count,_,flags=struct.unpack_from('<4BH',b,a);name=base.u32(b,a+8);selector=b[a+12];assert kind in[0,1]and selector==255
  rr.append((a,kind,start,count,flags,name,selector))
 pp=[list(struct.unpack_from('<8I',b,a))for a in base.array(b,cache+0x30,32)]
 ff=[struct.unpack_from('<H',b,a)[0]for a in base.array(b,cache+0x40,2)]
 ee=[list(struct.unpack_from('<8I',b,a))for a in base.array(b,cache+0x20,32)]
 def pose(v):return 'pose('+','.join(f'0x{x:08X}'for x in v)+')'
 vals=[','.join('new NativeSolarRoutes.Group('+','.join(map(str,v))+')'for v in gg),','.join('new NativeSolarRoutes.Route('+','.join([str(x)for x in v[:5]]+[f'0x{v[5]:08X}',str(v[6])])+')'for v in rr),','.join(pose(v)for v in pp),','.join(map(str,ff)),','.join(pose(v)for v in ee)]
 return dict(sequence=tag,source=pin(path),socket_component=None,groups=[list(v[1:])for v in gg],route_original16=[b[a:a+16].hex()for a in base.array(b,de+0x240,16)],poses=pp,pose_flags=ff,external=ee),f'new NativeSolarRoutes.Definition(0x{tag},'+','.join('List.of('+v+')'for v in vals)+')'

def fresh_selected_phases(frozen):
 """Read just ATTACK/default FLIGHT/CONTACT/selected C310C8, not all children."""
 declarations={(r['sequence'],r['work']):r for r in frozen['actual_children']};phases=[]
 for label,wrapper,wr,co,selection in old.PHASES[:3]+[old.PHASES[-1]]:
  wp=wr/(wrapper+'.bin');wb=wp.read_bytes();seqs=[]
  for a in base.array(wb,8,12):
   tag=f'{base.u32(wb,a):08X}';path=co/(tag+'.bin');b=path.read_bytes()
   if base.resource(b,24)[0]!=0x80808179 or selection is not None and tag not in selection:continue
   nodes=base.sequence_nodes(b)
   for node in nodes:
    if node['group']!='work':continue
    at=node['offset'];kind=b[at+28];node.update(kind=kind,flags=f'{base.u32(b,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',b,at+12)),configured_duration_range=list(struct.unpack_from('<2f',b,at+20)))
    if kind==16:
     row=copy.deepcopy(declarations[(tag,node['index'])]);assert row['raw272']==b[at:at+272].hex() and row['parent_group']==node['parent'];node['declared_child']=row
   seqs.append(dict(sequence=tag,source=pin(path),nodes=nodes))
  phases.append(dict(mc_phase=label,wrapper=wrapper,source=pin(wp),sequences=seqs))
 assert [r['sequence']for p in phases for r in p['sequences']]==['80C3D644','80C3D65A','80C35DC6','80C3D664','80C3D666','80C3D668']
 return phases

def fresh_particle_rows(tags):
 rows=[]
 for tag in sorted(tags):
  p=old.raw(tag);b=p.read_bytes();assert len(b)==72
  slots=[dict(offset=a,tag=f'{base.u32(b,a):08X}')for a in[0,8,12,20,24]]
  rows.append(dict(particle=tag,source=pin(p),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots))
 return rows

def fresh_auxiliary_edges(phases):
 rows=[]
 for phase in phases:
  for seq in phase['sequences']:
   b=_project_path(Path(seq['source']['path'])).read_bytes()
   for n in seq['nodes']:
    if n['group']=='work' and n['kind']in[23,33,39]:
     at=n['offset'];kind=n['kind'];rows.append(dict(sequence=seq['sequence'],work=n['index'],kind=kind,offset=at,tag=f'{base.u32(b,at+(0x28 if kind==23 else 0x24)):08X}',source=seq['source']))
 return rows

def current_inputs(frozen_catalog):
 """Rebuild exact raw inputs; never call the legacy unknown-gate exporter."""
 from decode_solar_grenade_recursive_particles import required_inputs
 value=json.loads(read_ref(frozen_catalog['parameters']['hammer_of_sol_attack_inputs']))
 value['graphs']=[dict(component(old.raw(t).read_bytes(),t),source=pin(old.raw(t)))for t in['80C3D646','80C3D65C','80C3D665']]
 value['CPU']=[]
 for row in json.loads((RT/'direct_particle_inputs.json').read_bytes())['particles']:
  raw=old.raw(row['program']);decoded=base.decoder.decode(raw.read_bytes())
  value['CPU'].append(dict(particle=row['particle'],CPU=row['program'],source=pin(raw),requirements=required_inputs(decoded)))
 def tree_inputs(tree):
  found=[]
  def walk(v):
   if isinstance(v,dict):
    if v.get('op')=='input' and v.get('kind')in['object_channel','global_channel']:found.append(v)
    for z in v.values():walk(z)
   elif isinstance(v,list):
    for z in v:walk(z)
  walk(tree);return list({old.enc(v):v for v in found}.values())
 materials=set((RT/'material_tags.txt').read_text('ascii').split())|set((RT/'auxiliary_material_tags.txt').read_text('ascii').split());shader=[]
 for folder in ['converted_materials','converted_auxiliary']:
  for row in json.loads((S/folder/'stages.json').read_bytes())['rows']:
   if row['material']not in materials:continue
   # Re-read the actual pinned shader bytes before using its retained TFX AST.
   source=row['source_DXBC'];b=_project_path(Path(source['path'])).read_bytes();assert len(b)==source['bytes'] and hashlib.sha256(b).hexdigest()==source['sha256']
   required=tree_inputs(row['TFX'])
   if required:shader.append(dict(material=row['material'],stage=row['stage'],inputs=required))
 value['shader']=shader
 selection=value['runtime_selection'];selection['particle_works']=[dict(sequence=r['sequence'],work=r['work_index'])for r in json.loads((RT/'native_emitters.json').read_bytes())['works']]
 # D18 is independently supplied by the exact basic reset; E14's peer is still
 # unknown. Preserve the frozen reason text, but never use it to infer D18.
 selection['blocked_groups']=[dict(sequence='80C3D644',group=1,reason='Serial G2 E14DEC17 depends on unresolved D18A18C0 and parent69DBD8FB; neither0 nor .2s path is silently selected')]
 selection['blocked_works']=[]
 save('inputs.json',value)

def verify_selected_native_readers(native):
 checks={0x142DE25:'call 0x1408a1090',0xBE0C16:'movss xmm6, dword ptr [r15 + 0x70]',0xBE0C6B:'movss dword ptr [r14 + 0x110], xmm6',0xBE12DA:'mov edx, dword ptr [rdi + rbp + 0x74]',0xBE12E0:'cmp edx, -1',0xBE12F3:'movss xmm0, dword ptr [rsi + 0x100]',0xBE12FB:'comiss xmm0, dword ptr [rsi + 0x110]',0xBE1302:'setae cl',0xBE1354:'mov word ptr [rsi + 0xc0], 0x102'}
 for at,want in checks.items():
  i=next(native.md.disasm(native.image[at:at+15],BASE+at,count=1));assert i.mnemonic+' '+i.op_str==want,(hex(at),i.mnemonic,i.op_str)

def build_current():
 OUT.mkdir(exist_ok=True);RT.mkdir(exist_ok=True)
 original_raw=old.raw
 def source_raw(tag):
  try:return original_raw(tag)
  except FileNotFoundError:
   assert tag in ['80A5A5A4','80A5A5A5']
   p=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run2/raw'))/(tag+'.bin');assert p.exists();return p
 old.raw=source_raw
 def private_save(path,value):
  assert _project_path(Path(path)).resolve().is_relative_to(OUT.resolve());base.save(path,value)
 old.save=private_save
 base_catalog=json.loads((ASSETS/'native_skills/hammer_of_sol_attack/source_run1/catalog.json').read_bytes())
 full=json.loads(read_ref(base_catalog['parameters']['hammer_of_sol_attack_source_contract']))
 full['phases']=fresh_selected_phases(full)
 phases=copy.deepcopy(full['phases'][:3]);child=next(p for p in full['phases']if p['wrapper']=='80C310C8')
 assert [s['sequence']for s in child['sequences']]==['80C3D666','80C3D668'];phases.append(copy.deepcopy(child))
 source=copy.deepcopy(full);source['phases']=phases;source['conditional_children_not_promoted']=False
 source['basic_contact_selection']={'sequence':'80C3D664','groups':[8,9,10,11],'works':[7,8],'wrapper':'80C310C8','other_children_admitted':False}
 save('source.json',source);timeline(RT,'source.json',old.ITEM);emitters(RT,'source.json',old.ITEM)
 # The exact old direct rows plus the four source-referenced child particles.
 tags={t for ph in phases for sq in ph['sequences']for n in sq['nodes']for t in n.get('particles',[])}
 rows=fresh_particle_rows(tags)
 assert len(rows)==13
 save('direct_particle_inputs.json',dict(item=old.ITEM,particles=rows,programs=sorted({r['program']for r in rows})))
 old.taglist(RT/'material_tags.txt',{v['tag']for r in rows for v in r['direct_slots'][1:]if v['tag']!='FFFFFFFF'})
 allseq={sq['sequence']for ph in phases for sq in ph['sequences']}
 edges=fresh_auxiliary_edges(phases)
 aux=json.loads(read_ref(base_catalog['parameters']['hammer_of_sol_attack_auxiliary']));existing={(r['sequence'],r['work'])for r in aux['works']};am=set();pm=set()
 for e in edges:
  if(e['sequence'],e['work'])in existing:continue
  assert e['sequence']=='80C3D666'and e['work']==1 and e['kind']==33
  b=old.raw(e['tag']).read_bytes();seq=_project_path(Path(e['source']['path'])).read_bytes();at=e['offset']
  r=dict(e,original_work=seq[at:at+304].hex(),original_resource=b.hex(),resource_source=pin(old.raw(e['tag'])))
  r.update(dict(zip(['raster','compute','shading','visibility'],[f'{base.u32(b,a):08X}'for a in[0xD0,0xE0,0xE8,0xEC]])))
  aux['works'].append(r)
 for r in aux['works']:
  if r['kind']==33:am.update([r['raster'],r['compute']]);pm.update([r['shading'],r['visibility']])
  else:am.update(r[k]for k in ['first_material','second_material']if r[k]!='FFFFFFFF');pm.update([r['weight'],r['effect']])
 save('auxiliary.json',aux);old.taglist(RT/'auxiliary_material_tags.txt',am);old.taglist(RT/'auxiliary_parameter_tags.txt',pm)
 old.RUNTIME=RT;current_inputs(base_catalog);old.geometry()
 inp=json.loads((RT/'inputs.json').read_bytes());inp['graphs'].append(dict(component(old.raw('80C3D669').read_bytes(),'80C3D669'),source=pin(old.raw('80C3D669'))))
 selection=inp['runtime_selection'];selection['blocked_groups']=[r for r in selection['blocked_groups']if r['sequence']!='80C3D664']
 selection['blocked_groups'] += [dict(sequence='80C3D664',group=g,reason=reason)for g,reason in[(1,'Basic D18 source reset0; original enhanced D18> .5001 branch not selected'),(6,'Basic D18=0 selects G8/G9; enhanced G6/G7 not selected')]]
 # old.inputs() already reads these four from the newly selected emitters.
 # Keep an exact set, never register the same native Work twice.
 assert sorted(r['work'] for r in selection['particle_works'] if r['sequence']=='80C3D666')==[0,2,3,4]
 inp['MC_policies'].update({'D18A18C0':'MC_BASIC_ITEM_LOCAL_SET: original3832 reset0, no D18 local event dispatched','99C04C89':'MC_BASIC_ITEM_LOCAL_SET: DE110A local35E28CE3 actual3849 assign1','DCF6345E':'MC_NO_PARAMETER_MESSAGES_RETAIN_OWN_875C_BASELINE: independently identified root/attack/flight/contact own instances; later native live writer unknown','790D7C72_child':'MC_SAME_PAID_PARENT_CARRIER_GRAPH: evaluate the actual C3D65C790D graph from its own D216 baseline; original parent namespace authority host remains separate','F4B88D98':'Actual W7 authored creation expression is constant2. It is retained as transport evidence; no selected particle/aux consumer reads it. No permanent source graph value inferred.'})
 save('inputs.json',inp)
 routes=json.loads(read_ref(base_catalog['parameters']['hammer_of_sol_attack_routes']));java=[]
 for t in ['80C3D666','80C3D668']:
  row,text=own_route(t,old.raw(t));routes['sequences'].append(row);java.append(text)
 save('routes.json',routes)
 native=CurrentNativeIndex(_project_path(ROOT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
 b=old.raw('80C3D664').read_bytes();at=14832;d=at+0xC8+struct.unpack_from('<q',b,at+0xC8)[0]
 assert base.u32(b,d-4)==0x80808492 and struct.unpack_from('<hh5f',b,d+0x48)==(4,1,0.0,struct.unpack('<f',bytes.fromhex('368da73f'))[0],1.0,.25,0.0)
 assert native.image[0x1116A30:0x1116A3C].hex()=='0fbf414a0fbf49480fafc1c3'
 creations=[]
 for a in base.array(b,at+0xA0,72):
  creations.append(dict(offset=a,key=f'{base.u32(b,a+64):08X}',original72=b[a:a+72].hex(),expression=decode_scalar_curve(b,a,'latest',input_names=['source_time','bound'])))
 assert [r['key']for r in creations]==['E729F6E8','F4B88D98']and creations[1]['expression']['expression']['value']==[2.]*4
 controller=old.raw('80C310C3').read_bytes();de=base.resource(controller,24)[1]
 assert de==0xF50 and struct.unpack_from('<fIf',controller,de+0x70)==(10.,0xFFFFFFFF,0.)and struct.unpack_from('<f',controller,de+0x180)[0]==1.0 and base.u32(controller,de+0x1D0)==0x80C304BF
 damage_path=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run3/raw/80C304BF.bin'));damage_blob=damage_path.read_bytes();damage_de=base.resource(damage_blob,24)[1]
 assert base.resource(damage_blob,24)[0]==0x80803F70 and struct.unpack_from('<4fI',damage_blob,damage_de+0x10)==(0.,7.,7.,0.,0)
 from source_damage_labels import decode_spec
 labels=decode_spec(damage_blob,damage_de+0x88);assert [r['hash']for r in labels]==['BCC56192','EA1E336D']and not decode_spec(damage_blob,damage_de+0x98)
 proof=build_basic_modifier()
 frozen_contract=json.loads(read_ref(json.loads((ASSETS/'native_skills/hammer_of_sol_attack/source_run3/catalog.json').read_bytes())['parameters']['hammer_of_sol_attack_basic_contact']))
 elapsed_proof=build_contact_elapsed(frozen_contract['contact_elapsed_proof']['tool'])
 verify_selected_native_readers(native)
 with sqlite3.connect((base.SK/'package_index.sqlite3').resolve().as_uri()+'?mode=ro',uri=True)as db:
  def actor(h):
   rows=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',))));assert len(rows)==1 and rows[0][1]==0x80809AD8;return f'{rows[0][0]:08X}'
  for work_at in [14832,15536]:
   direct,flags,h=struct.unpack_from('<IIQ',b,work_at+0x70);assert direct==0xFFFFFFFF and flags==0 and actor(h)=='80C310C8'
  direct,flags,h=struct.unpack_from('<IIQ',controller,de+0x240);assert direct==0xFFFFFFFF and flags==0 and actor(h)=='80C339B8'
 assert elapsed_proof['binding']['key']=='0179D3CE'and elapsed_proof['binding']['compiled_selector']==7
 inp['MC_policies']['0179D3CE']='MC_ACTUAL_PARENT_RELEASE_TO_CONTACT_20HZ: actual same-cast/ordinal/projectile server ticks; native BD1E30 reads first target-state elapsed100. Not DCF and not a contact angle.'
 inp['runtime_selection']['blocked_works'] += [dict(sequence='80C3D668',work=0,reason='Original audio2960 host is not supplied by this selected MC display; no fake sound'),dict(sequence='80C3D664',work=4,reason='Enhanced D18 branch unselected'),dict(sequence='80C3D664',work=5,reason='Enhanced D18 branch unselected'),dict(sequence='80C3D664',work=6,reason='Enhanced D18 branch unselected')]
 save('inputs.json',inp)
 contract=dict(schema=2,item=old.ITEM,selection=dict(sequence='80C3D664',groups=[8,9,10,11],works=[7,8],wrapper='80C310C8',D18=0,_99=1,elapsed_key='0179D3CE',threshold=struct.unpack('<f',bytes.fromhex('a52c333f'))[0],short_work=7,long_work=8),basic_modifier_proof=proof,contact_elapsed_proof=elapsed_proof,
  work=dict(source=pin(old.raw('80C3D664')),offset=at,original272=b[at:at+272].hex(),selector=3,source_route='kind11 count1 actual parent phase frame',displacement_source=[0.,0.,.25,0.],scale=[1.,1.],speed=[6.,10.],creation_inputs=creations),
  distribution=dict(schema='80808492',offset=d,raw96=b[d:d+96].hex(),angular_count=4,radial_count=1,count_reader='1116A30 signed16[48]*[4A]',direction_reader='142DD80->8A1090',field_values=list(struct.unpack_from('<hh5f',b,d+0x48)),MC_seed_policy='per real paid parent contact; original global160E8E0 state not recovered',MC_math_policy='JVM float trigonometry bridge, not original CRT bit identity',draw_order='2 LCG distribution draws, scale1..1 draw, amplitude6..10 draw for each of4'),
  controller=dict(source=pin(old.raw('80C310C3')),definition=de,lifetime_source=10.,tick_limit=-1,gravity_scale=1.,lifetime_reader='BDFF90@BE0C16 source70 ->runtime110; BE0F80 increments100 by actualdt, source74=-1 ->100>=110 ->originalC0 terminal transition',native_authority_lifetime_multiplier_recovered=False),
  MC_physics=dict(host_gravity_source=9.80665,source_units_per_block='NativeSkillMetric',step='20Hz trapezoidal velocity, no guessed air drag',collision='MC_STOP_ON_FIRST_REAL_BLOCK_OR_BODY_CONTACT, continue own source clock to10s; original bounce response remains unknown',clearance_blocks=.05,initial_surface_epsilon_blocks=.001,authority_feature='MC does not instantiate native authority feature; retain absent feature multiplier1',natural_budget_END='Preserve already released real parent carriers and their actual later child births until each own source10s expiry. END is not owner invalidation or child-head stop.',owner_stop='Only actual owner invalidation or explicit STOP stops actual own child heads and drains source CPU tails. A STOP tombstone refuses later callbacks; no END-created births or replay.'),
  input_scope=dict(E729F6E8='actual MC viewer/owner relation',DC44E70B='actual MC owner/local-view identity',_790D7C72='evaluate actual paid parent flight graph from own D216875C baseline',_4DB89B6E='not supplied: no selected C3D666 particle/aux consumer',F4B88D98='W7 constant2 and W8 constant3 retained separately; no chosen VFX consumer, no permanent own parameter value inferred'),
  damage=dict(direct_component='80C304BF',source=pin(damage_path),definition_offset=damage_de,original_definition_hex=damage_blob[damage_de:].hex(),authored_vector_raw=damage_blob[damage_de+0x10:damage_de+0x20].hex(),source_field=de+0x1D0,actual_child_contact_wrapper='80C339B8',contact_works='C3D66A W0/W1 kind29 business only; no visual layer omitted',MC_delivery='FRAGMENT_DIRECT_HEALTH_MAX=4.0f independently selected MC budget, up to4 actual direct collisions per paid parent. Not a conversion of authored7 or7/5 and no unknown AOE.',source_float4_semantics='Authored3F70 vector[0,7,7,0] retained as raw evidence; complete native health conversion not recovered',source_mode=0,primary_labels=labels),
  audio=dict(sequence='80C3D668',work=0,source_only=True,MC_audio_host_not_supplied=True),native_runtime_reimplemented=False,visual_acceptance=False)
 save('basic_contact_contract.json',contract)
 catalog=copy.deepcopy(base_catalog);files={}
 for key,name in [('timeline','native_timeline_v2.json'),('emitters','native_emitters.json'),('source_contract','source.json'),('auxiliary','auxiliary.json'),('geometry','geometry.json'),('inputs','inputs.json'),('routes','routes.json'),('basic_contact','basic_contact_contract.json')]:
  data=(RT/name).read_bytes();rel='parameter/'+name;files[rel]=data;catalog['parameters']['hammer_of_sol_attack_'+key]=dict(resource='destiny2mod:'+PREFIX+rel,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
 # All old visual descriptors are preserved literally, including original paths.
 for section in ['stages','CPU','particles','textures','models','model_buffers','skeletons','scene']:assert catalog[section]==base_catalog[section]
 catalog['scope']='Own default HOS basic CONTACT G8/G9 then actual parent elapsed0179 selects G10/W7 orG11/W8 ->4 actual C310C8 MC carriers. Preserve each F4B2/3 creation input. Own875C and modifier baselines are explicit independent policies. E14 peer/enhanced children remain closed. Child native bounce/audio/business response and native health conversion remain unprovided; MC direct health4 is explicit, no invented orange layer.'
 encoded=enc(catalog);files['catalog.json']=encoded;sha=hashlib.sha256(encoded).hexdigest();dest=OUT/'assets'/PREFIX
 for name,data in files.items():p=dest/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data)
 return files,contract,catalog

PINS={1:'e6f6a83e7149711dd49e7e02f80e9695979fb993cccdfd04678454f22ea18f74',2:'1d03c47f2a5d43c08f12ea351f3b18e2bd6b5dc65b5195c69881393f0de69b0d',3:'64ee7f0198ec6d30eaa404bd8d5424a3f3f2060e2cdd5d31c706db422ebe6523'}
P3='native_skills/hammer_of_sol_attack/source_run3/'
STOP_POLICY='MC_EXPLICIT_STOP_OR_OWNER_INVALID_CLEAR_WHOLE_CAST_IMMEDIATELY'
REMOVED_POLICY='STOP_OWN_CHILD_HEADS_AND_DRAIN_ORIGINAL_CPU_TAILS'

def packaged_refs(value):
 if isinstance(value,dict):
  if all(k in value for k in ['resource','bytes','sha256']):yield value
  for v in value.values():yield from packaged_refs(v)
 elif isinstance(value,list):
  for v in value:yield from packaged_refs(v)

def verify_current_binding():
 folder=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod');pin=(folder/'client/render/NativeHammerOfSolAttackSourceAssetPins.java').read_text('utf8')
 assert P3+'catalog.json'in pin and PINS[3]in pin,'Current source3 pin changed; inspect rather than silently regenerate a new generation'
 inputs=(folder/'client/render/NativeHammerOfSolInputs.java').read_text('utf8')
 assert STOP_POLICY in inputs and REMOVED_POLICY in inputs and '0x0179D3CE'in inputs and '0x3F332CA5'in inputs
 source=(folder/'ability/NativeHammerOfSolFragmentSource.java').read_text('utf8')
 assert 'COUNT=4'in source and 'return work==7?2:3'in source and '0x3F332CA5'in source
 assert 'NativeHammerOfSolSourceMotion.hostAccelerationInSourceUnitsPerSecondSquared()'in source
 events=(folder/'ability/NativeHammerOfSolEvents.java').read_text('utf8')
 ended=next(l for l in events.splitlines()if 'public static void ended(ServerPlayer owner,long cast,boolean invalid)'in l)
 assert 'NativeHammerOfSolFragmentEvents.ownerEnded'not in ended
 assert 'NativeHammerOfSolFragmentEvents.contact'in events and 'NativeHammerOfSolFragmentEvents.ownerEnded(c.owner,c.id)'in events
 for file,token in [('registry/ModRegistry.java','HAMMER_OF_SOL_FRAGMENT'),('network/NetworkHandler.java','HammerOfSolFragmentPacket.TYPE'),('Destiny2ModClient.java','NativeHammerOfSolFragmentRenderer::new')]:assert token in(folder/file).read_text('utf8')
 fixture=(_project_path(ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/HammerOfSolFullFixture.java')).read_text('utf8')
 assert '"long"'in fixture and '"fragment_enemy"'in fixture and 'HammerOfSolFragmentFixtureChecks.check'in fixture

def run(verify=True,export=None):
 global OUT,RT
 # Frozen catalogs are authenticated before their descriptions are reused.
 for generation,sha in PINS.items():
  blob=(ASSETS/f'native_skills/hammer_of_sol_attack/source_run{generation}/catalog.json').read_bytes();assert hashlib.sha256(blob).hexdigest()==sha,('Changed immutable generation',generation)
 verify_current_binding()
 with tempfile.TemporaryDirectory(prefix='hos-basic-source-')as temp:
  OUT=_project_path(Path(temp));RT=OUT/'runtime';files,contract,catalog2=build_current()
  assert hashlib.sha256(files['catalog.json']).hexdigest()==PINS[2],'Fresh selected source2 differs; do not overwrite immutable assets'
  output={PREFIX+name:data for name,data in files.items()}
  contract=copy.deepcopy(contract)
  contract['MC_physics']['owner_stop']='Actual server child entities stop on explicit STOP/actual owner invalidation. The current MC client cancels and immediately clears the whole cast; this path does not claim natural source-tail drainage.'
  contract['MC_physics']['owner_stop_policy']=STOP_POLICY
  contract['MC_physics']['normal_child_REMOVED']='The normal actual child REMOVED event stops only that child source heads, then preserves and drains original CPU tails.'
  contract['MC_physics']['normal_child_REMOVED_policy']=REMOVED_POLICY
  # Source3's frozen serializer used JSON's ASCII default. Its literal bytes
  # remain immutable even though source2 used ensure_ascii=False.
  body=(json.dumps(contract,indent=2)+'\n').encode('utf8');catalog3=copy.deepcopy(catalog2)
  catalog3['parameters']['hammer_of_sol_attack_basic_contact']=dict(resource='destiny2mod:'+P3+'basic_contact.json',bytes=len(body),sha256=hashlib.sha256(body).hexdigest())
  catalog=(json.dumps(catalog3,indent=2)+'\n').encode('utf8');assert hashlib.sha256(catalog).hexdigest()==PINS[3],'Fresh current source3 differs'
  output[P3+'basic_contact.json']=body;output[P3+'catalog.json']=catalog
  for rel,data in output.items():assert(ASSETS/rel).read_bytes()==data,('Immutable runtime bytes differ',rel)
  refs=list(packaged_refs(catalog3))
  for row in refs:read_ref(row)
  # Positive provider reuse: these four source-referenced leaves already belong
  # to Solar12; never duplicate/register their shared CPU/material rows here.
  solar=json.loads((ASSETS/'native_skills/solar_full/source_run12/catalog.json').read_bytes());particles={r['tag']:r for r in solar['particles']}
  for particle,cpu,material in [('80C33EBE','80C33EA4','80C33EBD'),('80C33EAC','80C33EA5','80C33EA7'),('80C33EB3','80C33EAF','80C33EB0'),('80C33EBC','80C33EB8','80C33EB9')]:
   assert particle in particles and cpu in solar['CPU']
   selected=[r for r in solar['stages']if r['material']==material and r['stage']in['Vertex','Pixel']];assert len(selected)==2
   for obj in [particles[particle],solar['CPU'][cpu],*selected]:
    for row in packaged_refs(obj):read_ref(row)
  if export is not None:
   target=_project_path(Path(export)).resolve();assert not target.is_relative_to((_project_path(ROOT/'src')).resolve()),'Export is private only, never source installation'
   for rel,data in output.items():
    p=target/rel
    if p.exists():assert p.read_bytes()==data,('Preserve differing prior export',p)
    else:p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data)
  print(json.dumps(dict(current='source_run3',catalog_sha256=PINS[3],reconstructed_metadata_files=len(output),packaged_ref_checks=len(refs),fresh_selected_sequences=6,fresh_particle_CPUs=13,old_visual_refs_exact=True,source_generations_immutable=[1,2,3],production_modified=False,development_source_check_only=True,paid_or_visual_acceptance=False,export=None if export is None else str(_project_path(Path(export)).resolve()))))

def main(argv=None):
 parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--verify',action='store_true',help='Default: fresh source + exact byte verification, no writes');parser.add_argument('--export',type=Path,help='Also write an identical metadata bundle to a private directory, never production');args=parser.parse_args(argv);run(verify=True,export=args.export)

if __name__=='__main__':main()


