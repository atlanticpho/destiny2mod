"""Package Void grenade actor sequences and the dependencies reachable from their Work4 rows.
Run from the project root with the supplied projectile lifecycle export directory.
"""
import json, pathlib, collections, hashlib, tempfile, argparse
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('source',type=pathlib.Path)
parser.add_argument('--character-source',type=pathlib.Path,help='Character export containing the original player locators')
parser.add_argument('--wall-shader-source',type=pathlib.Path,help='SHA256-named HLSL directory for the wall placement export')
args=parser.parse_args()
v=args.source
melee_dir=v.parent/'void-melee-routing-20261213'/'actor'
s=pathlib.Path('src/main/resources/assets/destiny2mod')
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
import csv,struct,re,sys,numpy as np
sys.path[:0]=['tools/destiny_skill_assets','tools/destiny_skill_assets/latest','tools/weapon_pipeline']
from solar_cpu_opcode_decoder import decode
rawfiles={x['tag']:pathlib.Path(x['file']) for x in read(v/'reused-raw-sources.json')}
supp=v/'work23-work39-supplement'
for x in read(supp/'reused-raw-sources.json'):rawfiles[x['tag']]=pathlib.Path(x['file'])
for f in (supp/'raw').glob('*.bin'):rawfiles[f.stem]=f
character=args.character_source or v.parent/'void-and-character-assets-20261212'
rawfiles['80C3ACBF']=character/'raw/80C3ACBF.bin'
def raw(t):
 p=v/f'raw/{t}.bin'
 return (p if p.exists() else rawfiles[t]).read_bytes()
def unpack(t):
 return decode(raw(t))
P={x['particle']:[d['tag'] for d in x['dependencies']] for x in read(v/'particle-inputs.json')}
M={(x['material'],x['stage']):x for x in read(v/'material-stages.json')}
P.update({x['particle']:[d['tag'] for d in x['dependencies']] for x in read(supp/'particle-inputs.json')})
M.update({(x['material'],x['stage']):x for x in read(supp/'material-stages.json')})
def shader_path(row):
 p=v/row['program']
 return next(q/row['program'] for q in (v,supp,jet,contacts,melee_dir) if (q/row['program']).exists())
S={x['component']:x['nodes'] for x in read(v/'actor-owned-sequences.json')}
r=read(v/'typed-links.json')+read(supp/'typed-links.json')
g=collections.defaultdict(list)
for x in r:g[x['owner']].append((x["target"],x["field"]))
import solar_particle_dxbc_source as dxbc
from stage_solar_mc_source_assets import normalize_register_abi
def lower(t,st):
 row=M[t,st];buf=shader_path(row).read_bytes()
 h=hashlib.sha256(buf).hexdigest()
 path=shader_path(row).parent.parent/f'shader-source/{h}.hlsl'
 if args.wall_shader_source and shader_path(row).is_relative_to(jet):path=args.wall_shader_source/path.name
 hlsl=path.read_text(encoding='utf-8-sig')
 body,abi=dxbc.lower(dxbc.compute.disassemble(buf),st,hlsl)
 abi=normalize_register_abi(abi)
 return dxbc.source_canvas_wrapper(body,abi,st),abi,body
from stage_solar_grenade_light_compute import source_tfx
root=s/'native_skills'

from prepare_thermite_continuation import timeline,emitters
from stage_arc_warlock_layers import routes
from stage_solar_grenade_full_raster import state_selection
prefix='native_skills/void_grenades/'
def sha(b):return hashlib.sha256(b).hexdigest()
def pin(p):
 b=p.read_bytes()
 return dict(path=str(p),bytes=len(b),sha256=sha(b))
def store(path,value):
 b=value if isinstance(value,bytes) else (json.dumps(value,separators=(',',':'),allow_nan=False)+'\n').encode()
 p=s/prefix/path
 p.parent.mkdir(parents=True,exist_ok=True)
 if not p.exists() or p.read_bytes()!=b:p.write_bytes(b)
 return dict(resource='destiny2mod:'+prefix+path,bytes=len(b),sha256=sha(b))
# Inventory -> (projectile, field, impact, derived projectile, derived impact).
bindings={
 0:dict(void_hand='80C34C4B',void_hit='80A5B9A5'),
 1255073825:dict(void_spike_view='80C36470',flight='80C363B3',field='80C3646B',end='80C36474'),
 2809141585:dict(flight='80C36308',contact='80C36362',wall_edge='80C3638B'),
 2265076177:dict(flight='80C3580F',impact='80C35817'),
 1016030582:dict(flight='80C36494',contact='80C364C9',field='80C3652A',end='80C36549'),
 1514173218:dict(flight='80C365D2',contact='80C366FA',child='80C36721',child_normal='80C3673A',child_guided='80C3673D'),
 1547656727:dict(flight='80C35836',contact='80C3585C',impact='80C3588D'),
 3232422679:dict(flight='80C36787',contact='80C36794')}
jet=v/'spike-jet-wall-placement'
for x in read(jet/'reused-raw-sources.json'):rawfiles.setdefault(x['tag'],pathlib.Path(x['file']))
for f in (jet/'raw').glob('*.bin'):rawfiles.setdefault(f.stem,f)
for x in read(jet/'typed-links.json'):
 edge=(x['target'],x['field'])
 if edge not in g[x['owner']]:g[x['owner']].append(edge)
for x in read(jet/'material-stages.json'):M.setdefault((x['material'],x['stage']),x)
from source_fire_effects import sequence_nodes
contacts=v/'contact-assets'
for x in read(contacts/'reused-raw-sources.json'):rawfiles.setdefault(x['tag'],pathlib.Path(x['file']))
for f in (contacts/'raw').glob('*.bin'):rawfiles.setdefault(f.stem,f)
for x in read(melee_dir/'raw-assets.json'):rawfiles.setdefault(x['tag'],melee_dir/x['file'])
for x in read(contacts/'typed-links.json')+read(melee_dir/'typed-links.json'):
 edge=(x['target'],x['field'])
 if edge not in g[x['owner']]:g[x['owner']].append(edge)
def add_sequence(t):
 buf=raw(t)
 S[t]=sequence_nodes(buf)
 for n in S[t]:
  a=n['offset']
  n.update(kind_byte=buf[a+28],configured_duration_range=list(struct.unpack_from('<2f',buf,a+20)),runtime_selection_verified=False)
  for k in n.get('particles',[]):
   deps=['%08X'%struct.unpack_from('<I',raw(k),offset)[0] for offset in (0,8,12,20,24)]
   assert P.setdefault(k,deps)==deps

for x in read(contacts/'material-stages.json')+read(melee_dir/'material-stages.json'):M.setdefault((x['material'],x['stage']),x)
# 80802AA1 has an independent contact actor (+1b8) and terminal actor (+240).
# Preserve the original Hash64 and verify the owner, record and actor membership.
def actor_link(owner,delta,key,entity,seq):
 b=raw(owner)
 base=24+struct.unpack_from('<q',b,24)[0]
 assert struct.unpack_from('<IIQ',b,base+delta)==(0xffffffff,0,int(key,16)),owner
 assert (seq,'Components') in g[entity]
actor_link('80C2F9BB',0x1b8,'20E5EC0444A60000','80C2F9D4','80C363C1')
for owner in ('80C2EE2F','80C367D2'):
 actor_link(owner,0x1b8,'00CC22DE4EB30000','80C2EE46','80C36794')
for offset in (0x16b8,0x1968):
 actor_link('80A5A685',offset,'AFCD87184E420000','80A5A6D4','80C3585C')
spike=raw('80C363C1')
spike_nodes={(n['group'],n['index']):n for n in sequence_nodes(spike)}
gate=spike_nodes['group',1]['offset']
serial=spike_nodes['group',2]
creation=spike_nodes['work',0]
spawn=creation['offset']
# Contact is the MC adapter for the original adhesion predicate. Validate
# the gated creation branch independently from the projectile's end event.
assert spike[gate+28]==6 and struct.unpack_from('<I',spike,gate+76)[0]==0x0179D3CE
assert abs(struct.unpack_from('<f',spike,gate+64)[0]-.7001)<1e-6
assert serial['parent']==1 and spike[serial['offset']+28]==0 and creation['parent']==2
assert spike[spawn+28]==16 and struct.unpack_from('<Q',spike,spawn+120)[0]==0xEFBD202E5FF10000
assert ('80C2FA40',f'80808485.work[0].reference16@{spawn+112}') in g['80C363C1']
assert ('80C3646B','Components') in g['80C2FA40']
for t in ('80C3646B','80C36794','80C3585C','80A5B9A5','80C36470'):add_sequence(t)
events=read(jet/'declared-placement-event-references.json')
wall=[]
assert len(events)==5 and ('80C2EDC1','Components') in g['80C2EDD5']
for i,event in enumerate(events):
 b=raw(event['owner']);at=event['event_offset']
 assert event['event_index']==i and event['owner']=='80C2EDC1' and sha(b)==event['source_sha256']
 assert struct.unpack_from('<Q',b,at+48)[0]==int(event['hash64'],16)
 threshold=struct.unpack_from('<f',b,at)[0]
 assert abs(threshold-event['threshold'])<1e-6
 phase='void_step' if i+1<len(events) else 'void_tip'
 assert (event['entity'],f'80802D63.0384DA5B.event[{i}].reference16@{at+40}')in g[event['owner']]
 t,=[child for child,f in g[event['entity']]if f=='Components' and any(k.endswith('ParticleSystem.Hash') for _,k in g[child])]
 assert bindings[2809141585].setdefault(phase,t)==t
 wall.append(dict(phase=phase,threshold=threshold,entity=event['entity']))
 if t in S:continue
 add_sequence(t)
assert ('80C2EDBE','80808485.work[8].reference16@12224')in g[bindings[2809141585]['void_step']]
rigid={'80C36721':('80C3671C','80C3671A'),'80C363B3':('80C44B17','80C32C7A'),'80C36308':('80C358E6','80C358DD'),
       '80C35836':('80C35822','80C3581E'),'80C36494':('80C308CB','80C308C5'),'80C36787':('80C308CB','80C308C5')}
buffers={x['owner']:x['target']for x in read(v/'buffer-storage-references.json')}
for row in read(s/'guardian_grenade_projectiles.json')['bindings']:
 if 'void_reference' not in row:continue
 k=row['model']
 q=read(v/f"models/{row['entity']}.json")['parts'][0]
 sc,off,st=np.frombuffer(raw(k),dtype='<f4',count=12,offset=80).reshape(-1,4)
 def vertices(index):
  tag,=[h for h,f in g[k] if f.endswith(f'.Vertices{index}.Hash')]
  stride=struct.unpack_from('<I',raw(tag),4)[0]
  return np.frombuffer(raw(buffers[tag]),dtype='<i2').reshape(-1,stride//2)[q['vertex_indices']]/32767
 xyz=vertices(1)[:,:3]*sc[:3]+off[:3]
 uv=vertices(2)[:,:2]*st[:2]+st[2:]
 # Charm emits (u,1-v). NativeSkillMeshRenderer converts those UVs back.
 error=np.max(abs(xyz-q['positions']))
 uv_error=np.max(abs(uv-(np.asarray(q['uv'])*[1,-1]+[0,1])))
 assert error<1e-6 and uv_error<1e-6,(k,error,uv_error)
 print(k,'source XYZ extents',np.ptp(xyz,axis=0),'max vertex/UV error',error,uv_error)

melee={
 2299867342:dict(flight='80C39DF8'),
 4220332374:dict(flight='80C36022'),
 4220332375:dict(impact='80D91DD8',void_bash='80C32D58'),
 1139822081:dict(flight='80C3DD33',contact='80C3DD43',void_trap='80C3DD74',field='80C3DDB6'),
 1139822080:dict(impact='80C3E1DA')}
for phases in melee.values():
 for seq in phases.values():add_sequence(seq)
contact_fx=[n['particles'] for n in S['80C3DD43'] if n.get('particles')]
assert contact_fx==[['80C3DD42']] and P['80C3DD42'][0]=='80C3DD40'
assert sha(raw('80C3DD40'))=='4c2ea2ec9575ea5f50dafbe1fb54549a7d660add37d2f2d71a65b5e5afe8075f'
bindings.update(melee)
seqs=[]
for inv,phases in bindings.items():
 for phase,t in phases.items():
  b=raw(t)
  nodes=[]
  for node in S[t]:
   n=node.copy()
   if n['group']=='work':
    at=n['offset']
    n.update(kind=b[at+28],flags='%08X'%struct.unpack_from('<I',b,at+8)[0],raw_base48_hex=b[at:at+48].hex(),
             configured_delay_range=list(struct.unpack_from('<2f',b,at+12)),configured_duration=n['configured_duration_range'][0])
   nodes.append(n)
  file=v/f'raw/{t}.bin'
  seqs.append(dict(sequence=t,source=pin(file if file.exists() else rawfiles[t]),nodes=nodes))
with tempfile.TemporaryDirectory() as tmp:
 out=pathlib.Path(tmp)
 (out/'actors.json').write_text(json.dumps(dict(phases=[dict(mc_phase='grenade',sequences=seqs)])))
 timeline(out,'actors.json',0)
 emitters(out,'actors.json',0)
 times={x['sequence']:x for x in read(out/'native_timeline_v2.json')['sequences']}
 works=read(out/'native_emitters.json')['works']
from hud_transition import decode_scalar_curve
from source_object_channels import component
from trace_player import array,resource
# Typed membership, not the proximity of a hash in another grenade's graph.
assert all((t,'Components') in g['80A5A742'] for t in ('80C34C4B','80C31829','80C372BE'))
assert all((t,'Components') in g['80C3A420'] for t in ('80A5B9A5','80A5B9AC','80A5B9B2'))
# FNV-1 spelling checks identify the parent names. The source package
# does not establish a spelling or an active writer for EE02C835.
def channel_hash(name):
 h=2166136261
 for byte in name.encode('ascii'):h=(h*16777619^byte)&0xffffffff
 return '%08X'%h
names={'F6F1C6C2':'enable_grenade_charge','EFB7A789':'enable_grenade_charge_blast',
       '72AC5D68':'grenade_charged','F2213A7F':'charging_grenade','B7090D60':'enable_grenade_consume',
       '31F2C947':'consume_begin','CD02893F':'consuming_grenade','D477036D':'fx_center',
       '98DA9A6B':'fx_left_hand','414428AF':'time_remaining'}
assert all(channel_hash(name)==key for key,name in names.items())
hand=component(raw('80C31829'),'80C31829')
ports={r['target_hash']:r['hash'] for r in hand['namespace_tables']['parent'] if r['namespace']=='5F6317D5'}
assert hand['channels']['72AC5D68']['inputs']==['2D8F0944']
ports['72AC5D68']=ports['2D8F0944']
gates={r['index']:r['channel_gate'] for r in times['80C34C4B']['groups'] if r['channel_gate']}
assert {i:ports[x['key']] for i,x in gates.items()}=={
 1:'F6F1C6C2',2:'EE02C835',3:'F2213A7F',7:'72AC5D68',13:'B7090D60',
 14:'31F2C947',17:'CD02893F',22:'EFB7A789',23:'F2213A7F',27:'72AC5D68'}
assert all(abs(x['maximum_exclusive' if i==2 else 'minimum']-.9999)<1e-6 for i,x in gates.items())
# 819C stores the transform BEFORE the joint/name. Reading name+8
# crosses into the next row (DECA4D7E instead of fx_center).
def locator(tag,offset,joint,key):
 row=struct.unpack_from('<8f4I',raw(tag),offset)
 assert row[8:11]==(0,joint,key) and np.isclose(np.linalg.norm(row[:4]),1)
 return list(row[:8])
center=locator('80C372BE',912,0,0xD477036D)
assert hashlib.sha256(raw('80C3ACBF')).hexdigest()=='a99e9cdd5e9009e3b27440bb16006117a9dc2ed63a0ee7f1342317650dc6e0a9'
left_hand=locator('80C3ACBF',2224,21,0x98DA9A6B)
assert np.allclose(center[4:7],[-.044492282,.047945548,0])
assert np.allclose(left_hand,[0,0,0,1,0,0,0,1])
controllers_by_flight={
 '80C39DF8':[('80C39DFF',0,0x10)],
 '80C363B3':[('80C3646B',23,0x91)],'80C36308':[('80C36391',0,0x91)],
 '80C36787':[('80C36796',1,0x91),('80C367D8',1,0x91)],
 '80C3580F':[('80C35817',1,0x91)],'80C35836':[('80C35844',1,0x90),('80C3588D',7,0x90)]}
for group in controllers_by_flight.values():
 for owner,idx,mask in group:
  b=raw(owner)
  work,=[x for x in sequence_nodes(b) if x['group']=='work' and x['index']==idx]
  assert b[work['offset']+28]==29
  targets=[]
  for offset in array(b,work['offset']+0x160,96):
   child=offset+88+struct.unpack_from('<q',b,offset+88)[0]
   if struct.unpack_from('<I',b,child-4)[0]!=0x80803F31:continue
   if struct.unpack_from('<IIQ',b,child+8)==(0xffffffff,0,0x6BC1D11AF76F0000):targets.append(b[child+24])
  assert targets==[mask],(owner,idx,targets)
timer=decode_scalar_curve(raw('80A5B9AC'),1272+0x3b0+16,'latest',input_name='original_object_input0')['expression']
assert timer['op']=='constant' and timer['value'][0]==1.25
selectors={}
# A conditional slot is constant only when every candidate agrees AND
# its final mask accepts any selector input. Retain the native slot order.
for phases in melee.values():
 for seq in phases.values():
  data=raw(seq)
  nested=resource(data,16)[1]+0x160
  owner,schema,de=struct.unpack_from('<IIQ',data,nested)
  assert (owner,schema)==(int(seq,16),0x80806D93)
  assert struct.unpack_from('<II',data,de)==(owner,0x80806D92)
  slots=[]
  for at in array(data,de+16,12):
   count,first,mask=struct.unpack_from('<hxxihxx',data,at)
   assert count>0 and min(first,mask)>=0
   choices=array(data,de+80,4)
   tags={'%08X'%struct.unpack_from('<I',data,choices[first+i])[0] for i in range(count)}
   last=array(data,de+64,8)[mask+count-1]
   assert len(tags)==1 and struct.unpack_from('<hxxh',data,last)==(0,0)
   k=tags.pop()
   deps=['%08X'%struct.unpack_from('<I',raw(k),off)[0] for off in (0,8,12,20,24)]
   assert P.setdefault(k,deps)==deps
   slots.append(k)
   candidates=[]
   for i in range(count):
    offset=array(data,de+64,8)[mask+i]
    candidates.append(dict(particle=k,mask_offset=offset,mask_raw8=data[offset:offset+8].hex(),
                           particle_offset=choices[first+i]))
   for work in works:
    if work['sequence']!=seq:continue
    for particle in work['particles']:
     if particle['dynamic_index']==len(slots)-1:
      particle['dynamic_selection_proof']=dict(index=len(slots)-1,record_offset=at,candidates=candidates,
          last_mask_empty=True,all_candidates_same_resource=True,unique_candidate_resource=k)
  if slots:selectors[seq]=slots
for selector in read(supp/'dynamic-particle-selectors.json'):
 for use in selector['dynamic_uses']:
  t=selector['sequence'];entry=use['entry']
  assert entry['last_mask_empty'] and entry['all_candidates_same_resource']
  r,=[r for r in works if r['sequence']==t and r['work_index']==use['work']]
  particle=r['particles'][use['particle_ordinal']]
  assert particle['dynamic_index']==entry['index'] and particle['source_offset']==use['particle_row_offset']
  particle['dynamic_selection_proof']=entry
  selectors[t]=[entry['unique_candidate_resource']]
particles=sorted({p['particle'] for x in works for p in x['particles'] if p['particle']!='FFFFFFFF'}|{p for tags in selectors.values() for p in tags})
print([(x['sequence'],x['work_index'],p['dynamic_index']) for x in works for p in x['particles'] if p['dynamic_index']!=-1])
materials={k for t in particles for k in P[t][1:] if k!='FFFFFFFF'}
print('closure',len(particles),len(materials))
catalog=dict(format=1,family='void_grenades',stages=[],CPU={},particles=[],textures={},parameters={},models={},model_buffers={})
models={x['tag']:read(v/x['file'])['model'] for x in read(v/'model-index.json') if x['kind']=='particle' and x['tag'] in particles}
for directory in (contacts,melee_dir):
 for x in read(directory/'model-index.json'):
  if x['kind']=='particle' and x['tag'] in particles:
   model=read(directory/x['file'])['model']
   assert models.setdefault(x['tag'],model)==model
# Check the model and vertex input contract proven for the jet's mode 5.
assert all(models[x]=='80D89AD8' for x in ('80C36411','80C36418'))
assert models['80C44B86']=='80D8A366'
jet_program=unpack(P['80C36427'][0])
assert jet_program['geometry_mode']==5 and jet_program['descriptors'][35]==[1,3]
assert [x['target'] for x in jet_program['stages'][5]]==[[1,2,6],[1,2,7],[1,3,5]]
# The selected target owns Work5 for the same timer as the three Work4 rows.
body=raw('80A5B9A5')
at=times['80A5B9A5']['works'][1]['offset']
overlay='%08X'%struct.unpack_from('<I',body,at+36)[0]
assert overlay=='80C3A3F0'
definition=raw(overlay)
bundle=['%08X'%struct.unpack_from('<I',definition,k)[0]for k in array(definition,0x70,4)]
assert len(bundle)==5 and struct.unpack_from('<II',definition,8)==(128,0)
materials.update(bundle)
curves=[]
for delta in (0x50,0x98,0xe0):
 curve=decode_scalar_curve(body,at+delta,'latest',input_names=['age','bound'])
 node=curve['expression']
 assert node['op']=='constant'
 curves.append(dict(bytecode=bytes(curve['bytecode']).hex(),bound_indices=[],
                    ast=dict(op=node['op'],bits=np.asarray(node['value'],dtype='<f4').view('<u4').tolist())))
keys=sorted({q['key'] for t in bundle for stage in ('Vertex','Pixel') for row in [M[t,stage]]
       for q in source_tfx(dict(bytecode=row['tfx'],tfx_constants=row['tfx_constants']))['inputs'] if q['kind']=='object_channel'})
assert keys==['270E8F60','414428AF','D3583E54']
rec=body[at:at+288]
surface=dict(sequence='80A5B9A5',work=1,source_resource=overlay,original_definition=definition.hex(),
             original_work=rec.hex(),work_source=dict(offset=at,sha256=sha(rec)),selected_recipient=True,
             required_object_channel_keys=keys,curves=curves)
surfaces=[surface]
actor_surfaces=collections.defaultdict(set)
for seq in ('80D91DD8','80C3E1DA'):
 data=raw(seq)
 for work in times[seq]['works']:
  if work['kind']!=5:continue
  at=work['offset'];rec=data[at:at+288]
  overlay='%08X'%struct.unpack_from('<I',rec,36)[0]
  definition=raw(overlay)
  bundle=['%08X'%struct.unpack_from('<I',definition,k)[0]for k in array(definition,0x70,4)]
  assert len(bundle)==5 and definition[8:16]==bytes([128])+bytes(7)
  materials.update(bundle)
  curves=[]
  for delta in (0x50,0x98,0xe0):
   curve=decode_scalar_curve(data,at+delta,'latest',input_names=['age','bound'])
   node=curve['expression']
   assert node['op']=='constant'
   curves.append(dict(bytecode=bytes(curve['bytecode']).hex(),bound_indices=[],
                    ast=dict(op=node['op'],bits=np.asarray(node['value'],dtype='<f4').view('<u4').tolist())))
  keys=sorted({q['key'] for tag0 in bundle for stage in ('Vertex','Pixel') for row in [M[tag0,stage]]
       for q in source_tfx(dict(bytecode=row['tfx'],tfx_constants=row['tfx_constants']))['inputs'] if q['kind']=='object_channel'})
  assert keys==(['87847466'] if seq=='80D91DD8' else ['6A1BA590'])
  surfaces.append(dict(sequence=seq,work=work['index'],source_resource=overlay,original_definition=definition.hex(),
             original_work=rec.hex(),work_source=dict(offset=at,sha256=sha(rec)),required_object_channel_keys=keys,curves=curves))
  actor_surfaces[seq].add(work['index'])
assert len(surfaces)==7
catalog['parameters']['void_recipient_body_materials']=store('recipient_materials.json',dict(works=surfaces))
catalog['parameters']['void_grenade_emitters']=store('emitters.json',dict(format=1,works=works,particle_models=models,body_materials='void_recipient_body_materials'))
java=pathlib.Path('src/main/java/com/atlanticpho/destiny2mod/client/render')
pins=(java/'NativeSolarSourceAssets.java').read_text(encoding='utf8')+''.join(f.read_text(encoding='utf8') for f in java.glob('*Pins.java'))
catalogs=[]
for name in sorted(set(re.findall(r'native_skills/[\w/]+/catalog.json',pins))):
 if name.startswith(prefix) or not (s/name).exists():continue
 c=read(s/name)
 if 'CPU' in c and 'stages' in c:catalogs.append(c)
# Register geometry through the same generation as its emitter. Both the
# model transforms and the packed GPU streams come from the current files.
shared_models={k for c in catalogs for k in c.get('models',{})}
storage={x['owner']:x['target'] for x in read(melee_dir/'buffer-storage-references.json')}
for x in read(melee_dir/'reused-raw-sources.json'):rawfiles.setdefault(x['tag'],pathlib.Path(x['file']))
for model in sorted(set(models.values())-shared_models):
 data=raw(model)
 mesh,=array(data,16,136)
 assert data[mesh+98:mesh+122]==bytes([12])*24
 vb,ib=('%08X'%struct.unpack_from('<I',data,i)[0] for i in (mesh,mesh+16))
 vertex,index=raw(storage[vb]),raw(storage[ib])
 assert struct.unpack_from('<II',raw(vb))==(len(vertex),32)
 assert struct.unpack_from('<I',raw(ib),8)[0]==len(index)
 parts=[]
 for at in array(data,mesh+32,36):
  primitive,start,count=struct.unpack_from('<HII',data,at+6)
  assert primitive==3 and 2*(start+count)<=len(index)
  assert max(np.frombuffer(index,dtype='<u2',count=count,offset=2*start))<len(vertex)//32
  parts.append(dict(primitive_type=primitive,index_offset=start,index_count=count))
 for k,stride,payload in [(vb,32,vertex),(ib,0,index)]:
  catalog['model_buffers'][k]=dict(stride=stride,header=store('model_buffer/'+k.lower()+'_header.bin',raw(k)),
                                  payload=store('model_buffer/'+k.lower()+'_payload.bin',payload))
 catalog['models'][model]=store('model/'+model.lower()+'.json',dict(model=model,
  source=store('model/'+model.lower()+'.bin',data),meshes=[dict(parts=parts,
   buffers=[dict(role='vertex0',tag=vb),dict(role='indices',tag=ib)])],
  source_model_scale=struct.unpack_from('<4f',data,80),source_model_translation=struct.unpack_from('<4f',data,96),
  source_UV_transform=struct.unpack_from('<4f',data,112),model_transform_applied=False,UV_flipped=False))
samplers={r['tag']:r for c in catalogs for x in c['stages'] for r in x['material_stage']['samplers'] if 'tag'in r}
T={t:r for c in catalogs for t,r in c['textures'].items()}
existing={(x['material'],x['stage']):x for c in catalogs for x in c['stages']}
cpu={t:r for c in catalogs for t,r in c['CPU'].items()}
installed={x['tag']:x for c in catalogs for x in c['particles']}
from trace_player import array,resource
params={t:r for c in catalogs for t,r in c['parameters'].items()}
def parameter(t):
 if t in params:return read(s/params[t]['resource'].split(':')[1])
 data=raw(t);arrays={}
 for name,at,stride in [('bytecode',48,1),('constants',64,16),('defaults',96,16)]:
  offsets=array(data,at,stride)
  values=[data[i] if stride==1 else struct.unpack_from('<4f',data,i) for i in offsets]
  arrays[name]=dict(field_offset=at,stride=stride,count=len(offsets),offsets=offsets,values=values,
                    raw_bytes=[data[i:i+stride].hex() for i in offsets])
 ast=source_tfx(dict(bytecode=arrays['bytecode']['values'],tfx_constants=arrays['constants']['values']))
 file=v/f'raw/{t}.bin'
 value=dict(source=pin(file if file.exists() else rawfiles[t]),arrays=arrays,AST=ast,values_evaluated=False,tag=t)
 catalog['parameters'][t]=store('parameter/'+t.lower()+'.json',value)
 return value
flares={x['source']['tag']:x for x in read(supp/'lens-flare-definitions.json')}
aux=[];auxkeys=collections.defaultdict(set)
def tag(buf,i):return '%08X'%struct.unpack_from('<I',buf,i)[0]
for t,seq in times.items():
 b=raw(t)
 for n in seq['works']:
  at=n['offset'];kind=n['kind']
  if kind not in (23,33,39):continue
  h=tag(b,at+(40 if kind==23 else 36))
  data=raw(h)
  if kind==39:
   if h in flares:info=flares[h]
   else:
    entries=[dict(material=tag(data,i),parameter=tag(data,i+4),value_u32=struct.unpack_from('<I',data,i+8)[0]) for i in array(data,32,12)]
    info=dict(main_parameter=tag(data,24),entries=entries)
   p=[info['main_parameter']]+[x['parameter'] for x in info['entries']]
   m=[x['material'] for x in info['entries']]
   for key in p:auxkeys[t].update(i['key'] for i in parameter(key)['AST']['inputs'] if i['kind']=='object_channel')
   materials.update(m)
   rt=array(b,resource(b,16)[1]+0xd0,48)[n['index']]+32
   rt+=struct.unpack_from('<q',b,rt)[0]
   aux.append(dict(sequence=t,work=n['index'],kind=kind,tag=h,offset=at,original_work=b[at:at+248].hex(),
      original_resource=data.hex(),original_runtime=b[rt:rt+96].hex(),main_parameters=p[0],parameter_tags=p,material_tags=m,
      elements=[dict(material=int(x['material'],16),parameters=int(x['parameter'],16),flags=x['value_u32'])for x in info['entries']]))
   continue
  p=[tag(data,i) for i in ((64,68) if kind==23 else (232,236))]
  m=[tag(data,i) for i in ((52,56) if kind==23 else (208,224)) if tag(data,i)!='FFFFFFFF']
  missing=[key for key in p if key not in params and not (v/f'raw/{key}.bin').exists() and key not in rawfiles]
  if missing:
   raise ValueError((h,missing))
  for key in p:
   auxkeys[t].update(i['key'] for i in parameter(key)['AST']['inputs'] if i['kind']=='object_channel')
  materials.update(m)
  aux.append(dict(sequence=t,work=n['index'],kind=kind,tag=h,offset=at,original_work=b[at:at+{23:256,33:304}[kind]].hex(),
                  original_resource=data.hex(),parameter_tags=p,material_tags=m))
print('auxiliary',len(aux),[(t,sorted(keys))for t,keys in auxkeys.items()if keys])
catalog['parameters']['void_grenade_auxiliary']=store('auxiliary.json',dict(works=aux))
for t in particles:
 h=P[t][0]
 if t in installed:
  assert installed[t]['source']['sha256']==sha(raw(t))
 else:catalog['particles'].append(dict(tag=t,slots=dict(zip(['0','8','12','20','24'],P[t])),source=store(f'particle/{t.lower()}.bin',raw(t))))
 if h in cpu:
  assert cpu[h]['source']['sha256']==sha(raw(h))
 elif h not in catalog['CPU']:
  catalog['CPU'][h]=dict(source=store(f'cpu/{h.lower()}.bin',raw(h)),AST=store(f'cpu/{h.lower()}.json',unpack(h)))
def bits(values):return np.asarray(values,dtype='<f4').view('<u4').tolist()
mip_table={x['tag']:x for x in read(supp/'mip-tail-audit.json')}
for x in read(supp/'lut-mip-completion/mip-tail-audit.json'):
 for name in ('header_file','full_pixel_file'):
  x[name]=str(supp.resolve()/'lut-mip-completion'/x[name])
 mip_table[x['tag']]=x
for x in read(jet/'mip-tail-audit.json'):
 for name in ('header_file','full_pixel_file'):
  x[name]=str(jet.resolve()/x[name])
 if not (v/f"encoded-textures/{x['tag']}.pixels.bin").exists():mip_table.setdefault(x['tag'],x)
for directory in (contacts,melee_dir):
 for x in read(directory/'mip-tail-audit.json'):
  for name in ('header_file','full_pixel_file'):
   x[name]=str(directory.resolve()/x[name])
  if not (v/f"encoded-textures/{x['tag']}.pixels.bin").exists():mip_table.setdefault(x['tag'],x)
def header(tag):
 if tag in mip_table:return supp/mip_table[tag]['header_file']
 return v/f'encoded-textures/{tag}.header.bin'
textures={tag(bytes.fromhex(x['original_resource']),i) for x in aux if x['kind']==23 for i in (44,48)}
textures.discard('FFFFFFFF')
for (t,st),x in M.items():
 if t not in materials:continue
 src=pin(shader_path(x))
 if (t,st) in existing:
  assert src['sha256']==existing[t,st]['source_DXBC']['sha256'],(t,st)
  continue
 textures.update(z['tag'] for z in x['textures'])
 states=[];tiles={}
 for target,field in g[t]:
  if f'.{st}.Value.Samplers[' not in field:continue
  i=int(field.split('Samplers[')[1].split(']')[0])
  if not header(target).exists():states.append(dict(samplers[target],index=i))
  else:
   b=header(target).read_bytes()
   tiles[str(i)]=dict(tag=target,scale_offset=struct.unpack_from('<4f',b,16),tile_count=struct.unpack_from('<H',b,42)[0],array_size=struct.unpack_from('<H',b,40)[0])
   states.append(dict(samplers.get(target,{}),index=i,tag=target))
 decl=dict(buffer_slot=0,tile_inputs=tiles,bytecode=x['tfx'],textures=x['textures'],cbuffer=x['constants'],
    tfx_constants=x['tfx_constants'],shader=x['shader'],samplers=sorted(states,key=lambda a:a['index']),
    cbuffer_u32=bits(x['constants']),tfx_constants_u32=bits(x['tfx_constants']))
 state=struct.unpack_from('<I',raw(t),48)[0]
 wrapper,abi,body=lower(t,st)
 try:tfx=source_tfx(decl)
 except Exception:
  print(t,st,tiles,[(k,f)for k,f in g[t]if 'Samplers' in f]);raise
 catalog['stages'].append(dict(material=t,stage=st,material_stage=decl,TFX=tfx,ABI=abi,
    original_metadata=dict(render_states=dict(raw=state),original_state_selectors=state_selection(state)),
    source_DXBC=src,body_sha256=sha(body.encode()),exact_material_bits_present=True,
    wrapper=store(f'shader/{t.lower()}_{st.lower()}.glsl',wrapper.encode())))
for t in sorted(textures):
 p=v/f'encoded-textures/{t}.pixels.bin'
 if t in mip_table:
  p=supp/mip_table[t]['full_pixel_file']
  assert sha(p.read_bytes())==mip_table[t]['full_pixel_sha256']
 head=header(t)
 if not head.exists() and t in T:
  assert T[t]['source_header']['sha256']==sha(raw(t))
  assert T[t]['original_native_payload']['sha256']==sha((s/T[t]['upload_payload']['resource'].split(':')[1]).read_bytes())
  continue
 if not head.exists() and t in rawfiles:
  path=rawfiles[t].parents[1]/'encoded-textures'
  head=path/f'{t}.header.bin'
  p=path/f'{t}.pixels.bin'
  assert head.read_bytes()==raw(t)
 b=head.read_bytes();data=p.read_bytes()
 if t in T:
  installed_bytes=(s/T[t]['upload_payload']['resource'].split(':')[1]).read_bytes()
  assert T[t]['original_native_payload']['sha256']==sha(data) or installed_bytes.startswith(data) or installed_bytes.endswith(data),t
  continue
 w,h,z=struct.unpack_from('<HHH',b,34)
 fmt=b[4];levels=b[45];mips=[];offset=0
 for i in range(levels):

  a,c,e=[max(1,n>>i) for n in (w,h,z)]
  size=(a*c*4 if fmt in (28,29) else ((a+3)//4)*((c+3)//4)*{71:8,72:8,80:8,83:16,98:16,99:16}[fmt])*e
  mips.append(dict(level=i,width=a,height=c,depth=e,native_offset=offset,native_bytes=size,upload_offset=offset,upload_bytes=size))
  offset+=size
 assert offset==len(data),(t,fmt,w,h,z,levels,offset,len(data))
 catalog['textures'][t]=dict(tag=t,width=w,height=h,depth=z,original_DXGI_format=fmt,original_mip_count=len(mips),declared_levels=levels,mips=mips,
    source_header=pin(head),original_native_payload=pin(p),upload_storage='original_native',source_Canvas_row0_is_GL_row0=True,
    no_vertical_flip=True,generated_mips=False,all_original_mips_preserved=len(mips)==levels,
    upload_payload=store(f'texture/{t.lower()}.bin',data),source_header_payload=store(f'texture/{t.lower()}_header.bin',b))
print(store('catalog.json',catalog))

# 80802AA1 is the projectile controller. Actor membership is checked through
# typed component edges, so the two inline references cannot be interchanged.
controllers={x['owner']:x for x in read(v/'actor-continuation-references.json') if x['schema']=='80802AA1'}
clocks={}
for link in read(v/'grenade-inline-entity-references.json'):
 inv=link['inventory_hash'];members={u for u,f in g[link['entity']] if f=='Components'}
 if bindings[inv]['flight'] not in members:continue
 h,=members&controllers.keys()
 at=controllers[h]['body_offset'];b=raw(h)
 lo,hi=struct.unpack_from('<ff',b,at+0x64)
 clocks[inv]=dict(controller=h,minimum=lo,maximum=hi,retain_at_attachment=b[at+0x52]==1)
assert set(clocks)==set(bindings)-{0}-set(melee)
from source_object_channels import component
from trace_player import resource
def channels_for(seq,inputs):
 # Resolve only the referenced ports. Import the original channel buffer at
 # allocation or evaluate the actor's own expression when one is connected.
 bindings={}
 for entity,links in g.items():
  if (seq,'Components') not in links:continue
  for tag,field in links:
   if field!='Components':continue
   data=raw(tag)
   if resource(data,24)[0]!=0x80809597:continue
   ports=component(data,tag)['channels']
   for key,port in ports.items():
    index=port['index']
    at=array(data,resource(data,16)[1]+0x50,16)[index]
    bindings[key]=(list(struct.unpack_from('<4f',data,at)),port)
 initial={};expressions={}
 def visit(key):
  if key in initial or key in expressions:return
  value,port=bindings[key]
  if port['bytecode']:
   for src in port['inputs']:visit(src)
   expressions[key]=port['expression']
  else:initial[key]=value
 for key in sorted(inputs):visit(key)
 return initial,expressions
rows=[]
# Shared grenade locators are tied to the model. Quaternions and translations
# come from the original F8414052 attachment, before the MC basis conversion.
sockets={'80C3580F':[0,0,-1,6.397578431460715e-7,5.9604645663569045e-9,0,-.014960957691073418,.9999998807907104],
         '80C35836':[0,0,1,1.235804234056559e-6,0,0,0,.9999998807907104]}
for inv,phases in bindings.items():
 for phase,t in phases.items():
  seq=times[t]
  emit={r['work_index'] for r in works if r['sequence']==t}
  auxiliary={r['work'] for r in aux if r['sequence']==t}
  # The only consumer of E2D3AFB7 is a parallel Work16 creation branch.
  # MC creates each scatter child on the server and binds its real entity
  # separately. Keep all visual work and the original serial timings.
  if t=='80C366FA':
   groups=seq['groups']
   assert groups[0]['kind']==1 and groups[8]['children']==[9<<16]
   assert groups[9]['children']==[(i<<16)|1 for i in (21,22,23)]
   assert [seq['works'][i]['kind'] for i in (21,22,23)]==[16,0,16]
   groups[0]['children'].remove(8<<16)
  # Storage for uncharged, untargeted flight. Field time, viewer relationship
  # and camera distance are provided by the client host for each instance.
  inputs=set(auxkeys[t])
  for n in seq['works']:
   for k in n.get('particles',[]):
    inputs.update(re.findall('"op": "channel", "key": "(........)"',json.dumps(unpack(P[k][0]))))
  inputs.update(x['channel_gate']['key']for x in seq['groups']if x['channel_gate'])
  inputs.difference_update(['E729F6E8','DC44E70B','3557489A','1AACA139'])
  if inv not in melee:inputs.discard('414428AF')
  if inv in melee:
   for group in seq['groups']:
    for field in ('start_predicate','finish_predicate'):
     pred=group.get(field)
     if pred and pred['kind']==0:inputs.add(seq['bound_keys'][pred['source_channel_index']])
   # Work6 may be the sole reader of a port (shield flight distance).
   data=raw(t)
   for work in seq['works']:
    if work['kind']==6:
     for at in array(data,work['offset']+56,72):
      key=tag(data,at+48)
      if key=='FF04497C':inputs.add(key)
  if t in rigid:
   model,material=rigid[t]
   inputs.update(i['key']for (tag,_),stage in existing.items() if tag==material
                 for i in stage['TFX']['inputs']if i['kind']=='object_channel')
  if phase in ('flight','child') or inv in melee:
   initial,expressions=channels_for(t,inputs)
  else:
   assert inputs <= ({'B71F848E','9405A3D1','9A1662C3','72AC5D68','937C38FC','3C584D93','3D728E83','89A94D7D'} if phase=='void_hand' else {'72AC5D68'}),(t,inputs)
   if phase=='void_hand':
    initial,expressions=channels_for(t,inputs)
    assert expressions=={'72AC5D68':{'op':'input','kind':'object_channel','key':'2D8F0944'}}
    assert initial['9405A3D1']==[0.]*4 and ports['9405A3D1']=='EE02C835'
   else:initial={k:[0.]*4 for k in inputs};expressions={}
  role={'impact':'detonation','child_normal':'impact_child','child_guided':'child_terminal','field':'void_field','wall_edge':'void_edge','end':'void_end'}.get(phase,phase)
  row=dict(inventory=inv,phase=role,sequence=seq,routes=routes(raw(t),t),
      timing_only=[n['index']for n in seq['works']if n['index'] not in emit|auxiliary],
      auxiliary_works=sorted(auxiliary),flight_inputs=initial,
      flight_expressions=expressions,root_sockets={'F8414052':[sockets[t]]} if t in sockets else {},
      tracked_target_distance=t=='80C39DF8',flight_clock=None,guidance_expression=None,creation_works=[])
  if t in actor_surfaces:
   row['timing_only']=[i for i in row['timing_only'] if i not in actor_surfaces[t]]
   row['caster_surface']=True
  if phase=='void_bash':
   # The audio parent has a repeating Work18. Bound its MC lifecycle to
   # the parent contact's own Work21, independent of the child particles.
   parent=seq['works'][3]
   assert parent['kind']==21 and parent['configured_duration']>0
   row['lifetime_seconds']=parent['configured_duration']
  if t=='80C36022':
   assert ('80C3C0AA','Components')in g['80C3114F']
   row['root_sockets']={'D477036D':[locator('80C3C0AA',768,0,0xD477036D)]}
  if t in ('80D91DD8','80C3E1DA'):
   # Detached MC hits have no character skeleton. Declare zero socket
   # matches so the native route clears its valid bit for those selectors.
   row['root_sockets']={z['name']:[] for z in row['routes']['routes'] if z['kind']in(2,3,4)}
  if phase=='void_hand':
   row['inventories']=sorted(clocks)
   row['root_sockets']={'D477036D':[center],'98DA9A6B':[left_hand]}
  if phase=='void_hit':
   row['inventories']=sorted({inv for inv,links in bindings.items() if links.get('flight') in controllers_by_flight}|{2722573681,2722573683,1656118680,1656118681,1656118682})
   row['timing_only'].remove(1)
   row['recipient_imports']={'270E8F60':['270E8F60']}
   row['flight_inputs'],row['flight_expressions']=channels_for(t,{'270E8F60'})
   row.update(audio_chest=True,root_sockets={'6DFE676D':[]},lifetime_seconds=timer['value'][0])
  if t=='80C3646B':
   # The emitter actor has no model component. Its kind-2 request therefore
   # returns zero joints. Keep the invalid flag instead of inventing a joint.
   joint,=[route for route in row['routes']['routes'] if route['kind']==2]
   assert joint['name']=='DECA4D7E' and joint['flags']&1==0
   row['root_sockets'][joint['name']]=[]
  if phase=='void_spike_view':
   assert ('80C363C8','Components') in g['80C2FA40'] and (t,'Components') in g['80C2FA48']
   assert struct.unpack_from('<IIQ',raw('80C363C8'),3976)==(0xffffffff,0,0x1D01F9F6BDC90000)
   assert [w['kind'] for w in seq['works']]==[6,23,27,0]
   assert tag(raw(t),seq['works'][1]['offset']+40)=='80C2FA44'
  if t in selectors:row['constant_particle_slots']=selectors[t]
  if t=='80C363B3':
   from hud_transition import decode_scalar_curve
   work,=[n for n in seq['works'] if n['kind']==5]
   at=work['offset'];overlay=raw(tag(raw(t),at+36))
   mask,replace=struct.unpack_from('<II',overlay,8)
   stages={i:tag(overlay,array(overlay,0x70,4)[idx])for i,idx in enumerate(struct.unpack_from('<24h',overlay,16))if idx>=0}
   assert mask==128 and replace==0 and stages=={7:'80C3722D'}
   strength=decode_scalar_curve(raw(t),at+0x50,'latest',input_names=['age','bound'])['expression']
   assert strength['op']=='constant'
   row.update(rigid_overlay=dict(work=work['index'],stages=stages,strength=strength['value'][0]))
   row['timing_only'].remove(work['index'])
  if phase=='flight' and inv in clocks and clocks[inv]['retain_at_attachment']:row['flight_clock']=clocks[inv]
  if t in rigid:row.update(rigid_model=rigid[t][0],rigid_materials=[rigid[t][1]]+list(row.get('rigid_overlay',{}).get('stages',{}).values()))
  if phase=='wall_edge':
   curve,=[x['curve']['expression']for x in read(jet/'wall-controller-curves.json')if x['field_offset']==120]
   assert curve['op']=='constant' and curve['value'][0]>0
   row.update(placement_events=wall,placement_rate=curve['value'][0])
  rows.append(row)
  # The Axion continuation spawns a second carrier exposing the same
  # projectile component. Its MC entity and lifetime are independent.
  if t=='80C36794':rows.append(dict(row,phase='impact_child',timing_only=row['timing_only'].copy()))
  if t=='80C36787':
   assert (t,'Components') in g['80C367D7']
   rows.append(dict(row,phase='child',timing_only=row['timing_only'].copy()))
enum=(java/'NativeArcGrenadePhases.java').read_text(encoding='utf8').split('enum Role {',1)[1].split('}',1)[0]
assert {r['phase'].upper()for r in rows} <= {q.strip()for q in enum.split(',')}
from void_phase_audio import build_phase_audio
print(store('phase_audio.json',build_phase_audio(v,s,rows,read,melee_dir)))
from bind_void_class_and_snare import snare_from_export,bind_snare_flight
bind_snare_flight(rows,v.parent)
print(store('phase_sequences.json',dict(format=1,rows=rows,item_modifiers=[snare_from_export(v.parent)])))

# Keep one row per system, including repeated uses in different charge groups.
with pathlib.Path('docs/VOID_GRENADE_BINDINGS.csv').open('w',encoding='utf-8-sig',newline='') as file:
 report=csv.writer(file)
 report.writerow(['粒子','CPU','光栅材质','序列与工作项','接入范围'])
 references=collections.defaultdict(list)
 for t,nodes in S.items():
  for n in nodes:
   for k in n.get('particles',[]):
    references[k].append(f"{t}/{n['index']}")
 for work in works:
  if work['sequence'] in {seq for phases in melee.values() for seq in phases.values()}:
   for part in work['particles']:
    if part['dynamic_index']>=0:
     references[part['dynamic_selection_proof']['unique_candidate_resource']].append(f"{work['sequence']}/{work['work_index']}[dynamic]")
 for sel in read(supp/'dynamic-particle-selectors.json'):
  for use in sel['dynamic_uses']:
   references[use['entry']['unique_candidate_resource']].append(f"{sel['sequence']}/{use['work']}[dynamic]")
 assert {x['particle'] for x in read(contacts/'particle-inputs.json')}<=set(particles)
 assert set(P)==set(particles)
 for particle,slots in sorted(P.items()):
  conditions=set()
  for ref in references[particle]:
   seq,index=ref.split('/')
   if seq=='80C34C4B':
    group=times[seq]['works'][int(index)]['parent']
    chain=[]
    while group:
     if group in gates:
      key=gates[group]['key']
      chain.append(ports[key]+('<0.9999' if group==2 else '>=0.9999'))
     group=times[seq]['groups'][group]['parent']
    conditions.add(' & '.join(reversed(chain)))
   if seq=='80A5B9A5':conditions.add('80C3A420 / Work29 3F31 / 目标 1.25s')
  status=' | '.join(sorted(conditions)) or '已绑定，是否执行取决于分支'
  report.writerow([particle,slots[0],slots[-1],' | '.join(references[particle]),status])
