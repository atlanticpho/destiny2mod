"""Hammer Strike selected3427/38D8/20E3 action and owned source scene.

Only exact item-local edges are followed. Generic shared melee trees are not
admitted as substitutes, and optional runtime744 inputs remain explicit.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,sqlite3,struct,re
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import timeline,emitters
from divinity_current_native_index import CurrentNativeIndex,BASE
from trace_action_graph import typed
from trace_player import pointer
from hud_transition import decode_scalar_curve

SOURCE=_project_path(Path('E:/A2/hammer_strike_source_20261017_run1'))
OWNED=_project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw'))
ITEM=852252788
def save(path,value):base.save(path,value)
def tags(path,values):path.parent.mkdir(parents=True,exist_ok=True);path.write_text('\n'.join(sorted(set(values)))+'\n','ascii')
def db():return sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
def target(raw,at,expected_class=0x80809AD8):
 direct,flags,h=struct.unpack_from('<IIQ',raw,at)
 if flags&1:return None if direct==0xffffffff else f'{direct:08X}'
 with db()as conn:rows=sorted(set(conn.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',))))
 assert len(rows)==1 and rows[0][1]==expected_class,(hex(at),rows)
 return f'{rows[0][0]:08X}'

def selection():
 p=OWNED/'80C37AB6.bin';raw=p.read_bytes();cl,de=base.resource(raw,24);assert cl==0x80803420
 selected=[]
 for ordinal,at in enumerate(base.array(raw,de+0xa8,56)):
  if base.u32(raw,at+16)==0x6be476ee:
   schema,v=base.resource(raw,at+48);selected.append(dict(ordinal=ordinal,offset=at,schema=f'{schema:08X}',value=v,original=raw[at:at+56].hex()))
 assert[(r['schema'],r['value'])for r in selected]==[('80803849',13856),('80803849',14048),('80803433',17440),('80803427',18176)]
 actions=[]
 for field,expected in[(16,'80C37E20'),(24,'80C37FE2')]:
  schema,definition=base.resource(raw,18176+field);assert schema==0x808038D8
  rows=base.array(raw,definition+72,384);assert len(rows)==1
  at=rows[0];assert target(raw,at+0xd8)==expected and target(raw,at+0xf0)is None and base.u32(raw,at+0x150)==0
  actions.append(dict(field=field,definition=definition,row_offset=at,action_keys=[f'{base.u32(raw,at+x):08X}'for x in(0,4)],wrapper=expected,original384=raw[at:at+384].hex(),range_pairs=[list(struct.unpack_from('<2f',raw,at+x))for x in(0x40,0x48,0x50,0x58)]))
 native=CurrentNativeIndex();checks={0x1136F52:'mov edx, dword ptr [rbx + 0xb38]',0x1136F98:'mov r8, qword ptr [rbx + 0xb40]',0x1136FB6:'mov ecx, dword ptr [rbx + 0xb28]',0x1136FC8:'mov r8, qword ptr [rbx + 0xb30]',0x112C43B:'mov rdi, qword ptr [rcx + 0x8c0]',0x112C4CF:'mov rdi, qword ptr [r11 + 0x8c8]',0x17F31C7:'mov rbp, qword ptr [rdx + 0x10]',0x17F323B:'mov rbp, qword ptr [rdx + 0x18]',0xCDC840:'movzx eax, byte ptr [rcx + 0x1e9]'}
 instructions=[]
 for at,expected in checks.items():
  ins=next(native.md.disasm(native.image[at:at+16],BASE+at));assert ins.mnemonic+' '+ins.op_str==expected,(hex(at),ins.mnemonic,ins.op_str)
  instructions.append(dict(rva=f'{at:X}',original=ins.bytes.hex(),instruction=expected))
 value=dict(item=ITEM,item_source='80DE1113',wrapper='80C37AB7',local_parameter='6BE476EE',modifier=base.ref(p),selected_modifiers=selected,actions=actions,native_image=base.ref(native.path),instructions=instructions,
  native_dispatch='1134AC0 ->112C410 builds B28/B38 from own source8C0/8C8; B040C0 admits selected341F modifier;17F2EA0 copies selected3427 +10/+18 into runtime first/second typed references.3696method18/1136E80 selects second only with actual744 receiver and CDC840 flagfalse; otherwise first fallback.',
  MC_selection='ACTUAL_ABSENT_NATIVE_744_INTERFACE: MC has no original744 scene receiver. Preserve native first fallback C37E20; never call second an end effect or invent CDC840 flag.',
  conditions_boundary='Native744 admission/provider and CDC840+1E9 semantic writer are unresolved. This does not claim the second branch never runs in Destiny.',
  action_key_scope='0B87F952 from selected20E3; generic source7F4 quartet is a different action message and is not used as Hammer Strike.',source_clock='MC body clock sourceframe*20/30 only; release5/dash6/MC health8+5 stay current adapters',native_runtime_ported=False,visual_acceptance_passed=False)
 save(SOURCE/'closed/selection.json',value)
 lookup=(base.SK/'raw/80C2FF9C.bin').read_bytes();bank=(base.SK/'raw/80C2FF98.bin').read_bytes();labels={base.u32(lookup,a):base.u32(lookup,a+4)for a in typed(lookup,8,8,0x808025DB)};defs=typed(lookup,24,16,0x808025DC);descriptors=typed(bank,88,48,0x80808BDE)
 key=int(actions[0]['action_keys'][0],16);d=defs[labels[key]];assert base.u32(lookup,d)==1
 choices=typed(lookup,pointer(lookup,d+8),8,0x808025E6);assert len(choices)==1;bi=base.u32(lookup,choices[0]);bd=descriptors[bi];h=struct.unpack_from('<Q',bank,bd+32)[0]
 with db()as conn:rows=sorted(set(conn.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',))))
 assert rows==[(0x80A8A8F0,0x80808BE0)]
 route=dict(inventory_hash=ITEM,catalog_contexts=[dict(character_class='titan',element='solar',category='melee',name='Hammer Strike',name_zh='战锤打击')],item_hash='80DE1113',modifier_hash='80C37AB6',modifier_offset=11328,value_offset=18176,action_key=f'{key:08X}',clip_hash='80A8A8F0',clip_source=base.ref(SOURCE/'actions/raw/80A8A8F0.bin'),binding_scope='Actual selected3427 first38D8 single20E3 row, native3696 absent744 fallback. MC actual scene interface absence; independent native FP remains unproved.',source_selection=base.ref(SOURCE/'closed/selection.json'))
 save(SOURCE/'closed/action_routes.json',dict(source_version='245048.26.10.05.2202.v500_live.main',routes=[route]));save(SOURCE/'closed/action_specs.json',{str(ITEM):dict(slug='hammer_strike',scope='auto',group_policy='original_shared_prefix')})
 print(dict(selected_wrapper=actions[0]['wrapper'],action='80A8A8F0',conditional_wrapper=actions[1]['wrapper']))

def scene():
 phase=[];particles=set();children=[];aux=[]
 for name,wrapper,tag,folder in [('ACTION','80C37E20','80C32D85','action_components'),('HAMMER_ATTACH','80D90706','80D91E05','child_components'),('DASH_CHILD','80D906C9','80D91D4E','child_components')]:
  path=SOURCE/folder/'raw'/(tag+'.bin')
  if not path.exists():continue
  raw=path.read_bytes();nodes=base.sequence_nodes(raw)
  for n in nodes:
   if n['group']!='work':continue
   at=n['offset'];kind=raw[at+28];n.update(kind=kind,flags=f'{base.u32(raw,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',raw,at+12)),configured_duration_range=list(struct.unpack_from('<2f',raw,at+20)))
   particles.update(n.get('particles',[]))
   if kind==16:children.append(dict(sequence=tag,work=n['index'],offset=at,creation_kind=raw[at+0x67],wrapper=target(raw,at+0x70),original=raw[at:at+272].hex()))
   if kind in(23,33,39):aux.append(dict(sequence=tag,work=n['index'],offset=at,kind=kind,tag=f'{base.u32(raw,at+(0x28 if kind==23 else 0x24)):08X}',source=base.ref(path)))
  phase.append(dict(mc_phase=name,wrapper=wrapper,sequences=[dict(sequence=tag,source=base.ref(path),nodes=nodes)]))
 save(SOURCE/'closed/source.json',dict(item=ITEM,format=1,phases=phase,declared_particles=sorted(particles),children=children,visual_acceptance_passed=False));timeline(SOURCE/'closed','source.json',ITEM);emitters(SOURCE/'closed','source.json',ITEM)
 save(SOURCE/'closed/auxiliary_edges.json',dict(works=aux));tags(SOURCE/'child_tags.txt',[r['wrapper']for r in children]);tags(SOURCE/'particle_tags.txt',particles);print(dict(sequences=len(phase),children=children,particles=len(particles)))

def derive():
 rows=[];inputs=set();mats=set()
 for tag in (SOURCE/'particle_tags.txt').read_text('ascii').splitlines():
  p=SOURCE/'particles/raw'/(tag+'.bin');raw=p.read_bytes();assert len(raw)==72
  slots=[dict(offset=o,tag=f'{base.u32(raw,o):08X}')for o in(0,8,12,20,24)]
  rows.append(dict(particle=tag,source=base.ref(p),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots));inputs.update(r['tag']for r in slots if r['tag']!='FFFFFFFF');mats.update(r['tag']for r in slots[1:]if r['tag']!='FFFFFFFF')
 save(SOURCE/'closed/direct_particle_inputs.json',dict(item=ITEM,particles=rows,programs=sorted({r['program']for r in rows}),raster_materials=sorted({r['raster_material']for r in rows}),compute_materials=sorted(mats-{r['raster_material']for r in rows})))
 tags(SOURCE/'input_tags.txt',inputs);tags(SOURCE/'material_tags.txt',mats);tags(SOURCE/'aux_tags.txt',['80D906DF','80D906E1','80D906F7','80D906FD','80D90703']);print(dict(particles=len(rows),programs=len({r['program']for r in rows}),materials=len(mats)))

def predecessors():
 import stage_solar_warlock_melee_mc_assets as st
 names=st.PINS+['NativeSolarWarlockMeleeSourceAssetPins'];catalogs=[];pins={}
 for name in names:
  text=(st.JAVA/(name+'.java')).read_text('utf8');resource=re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"',text).group(1);sha=re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',text).group(1);raw=(st.ASSETS/resource).read_bytes();assert hashlib.sha256(raw).hexdigest()==sha;catalogs.append(json.loads(raw));pins[name]=sha
 return catalogs,pins

def new_textures():
 cats,_=predecessors();known={k for c in cats for k in c['textures']};selected=set()
 for folder in ['converted','override_converted']:
  p=SOURCE/folder/'stages.json'
  if p.exists():selected.update(t['tag']for r in base.read(p)['rows']for t in r['material_stage']['textures'])
 tags(SOURCE/'new_texture_tags.txt',selected-known);print(dict(selected=len(selected),new=sorted(selected-known)))

def runtime():
 from stage_solar_grenade_light_inputs import parameters
 source=base.read(SOURCE/'closed/source.json');routes=[];overrides=[];aux=[]
 for phase in source['phases']:
  for seq in phase['sequences']:
   raw=base.raw(seq['source']['path']);rt=base.resource(raw,16)[1];de=base.resource(raw,24)[1];cache=rt+0x260
   routes.append(dict(sequence=seq['sequence'],groups=[dict(offset=a,fields=list(struct.unpack_from('<4BH',raw,a)))for a in base.array(raw,de+0x230,6)],routes=[dict(offset=a,kind=raw[a],start=raw[a+1],count=raw[a+2],flags=struct.unpack_from('<H',raw,a+4)[0],name=f'{base.u32(raw,a+8):08X}',actor=raw[a+12])for a in base.array(raw,de+0x240,16)],poses=[list(struct.unpack_from('<8I',raw,a))for a in base.array(raw,cache+0x30,32)],flags=[struct.unpack_from('<H',raw,a)[0]for a in base.array(raw,cache+0x40,2)],external=[list(struct.unpack_from('<8I',raw,a))for a in base.array(raw,cache+0x20,32)]))
   for work in seq['nodes']:
    if work['group']!='work' or work['kind']!=5:continue
    at=work['offset'];tag=f'{base.u32(raw,at+0x24):08X}';b=(SOURCE/'aux_sources/raw'/(tag+'.bin')).read_bytes();add=list(struct.unpack_from('<24h',b,0x10));replace=list(struct.unpack_from('<24h',b,0x40));assert add[7]==0 and all(x==-1 for i,x in enumerate(add)if i!=7)and all(x==-1 for x in replace)
    strength=decode_scalar_curve(raw,at+0x50,'latest',input_names=['age','bound']);assert strength['expression']==dict(op='constant',value=[1.,1.,1.,1.])and base.u32(raw,at+0x90)==base.u32(raw,at+0xd8)==0
    param=f'{base.u32(b,0x80):08X}';v=parameters(param,SOURCE/'aux_inputs/raw');v['tag']=param;save(SOURCE/'closed/parameters'/(param+'.json'),v)
    overrides.append(dict(sequence=seq['sequence'],work=work['index'],offset=at,resource=tag,original=raw[at:at+304].hex(),source=b.hex(),mask8=base.u32(b,8),maskC=base.u32(b,12),additional=add,replacement=replace,material=f'{base.u32(b,base.array(b,0x70,4)[0]):08X}',parameters=param,priority=struct.unpack_from('<f',b,0x84)[0],strength=strength))
 for e in base.read(SOURCE/'closed/auxiliary_edges.json')['works']:
  raw=base.raw(e['source']['path']);at=e['offset'];r=(SOURCE/'aux_sources/raw'/(e['tag']+'.bin')).read_bytes();row=dict(e,original_work=raw[at:at+256].hex(),original_resource=r.hex());aux.append(row)
  for o in(0x40,0x44):
   tag=f'{base.u32(r,o):08X}';v=parameters(tag,SOURCE/'aux_inputs/raw');v['tag']=tag;save(SOURCE/'closed/parameters'/(tag+'.json'),v)
 save(SOURCE/'closed/routes.json',dict(sequences=routes));save(SOURCE/'closed/body_overrides.json',dict(works=overrides));save(SOURCE/'closed/auxiliary.json',dict(works=aux))
 save(SOURCE/'closed/MC_inputs.json',dict(item=ITEM,values={'414428AF':dict(policy='VISIBLE_MC_ACTION',value=1,consumer='D8FD0A CPU; inherited source writer unknown',native_producer_recovered=False),'87847466':dict(policy='ACTUAL_MC_TICK_DISPLACEMENT_SOURCE_SPACE',consumer='D906F2/F8/FE Vertex negateXYZ * original age curve *.5 adds to posed surface position',native_producer_recovered=False),'E729F6E8':dict(policy='ACTUAL_VIEWER_RELATIONSHIP',consumer='C32D85 source action sequence',native_producer_recovered=False)},source_runtime_not_ported=True))
 print(dict(route_tables=len(routes),overrides=len(overrides),auxiliary=len(aux)))

def stage(verify=False):
 # Re-read the actual selected index0 VS; never infer ABI from sibling skin variants.
 for tag in ['80D906F2','80D906F8','80D906FE']:
  asm=(SOURCE/'override_converted'/(tag+'_Vertex.asm')).read_text(encoding='utf8')
  assert dict((int(k),int(n))for k,n in re.findall(r'dcl_constantbuffer CB(\d+)\[(\d+)\]',asm))=={0:8,12:15,1:7}
  assert re.findall(r'^dcl_input.*$',asm,re.M)==['dcl_input v0.xyz','dcl_input v1.xyz','dcl_input v2.xyzw','dcl_input v3.xy']
  assert sorted(set(map(int,re.findall(r'cb1\[(\d+)\]',asm))))==list(range(7))
 cats,pins=predecessors();assets=base.ROOT/'src/main/resources/assets/destiny2mod';prefix='native_skills/hammer_strike_full/source_run1/';out=assets/prefix;files={}
 def enc(v):return(json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8')
 def store(name,raw):
  name=name.lower();assert name not in files or files[name]==raw;files[name]=raw;return dict(resource='destiny2mod:'+prefix+name,bytes=len(raw),sha256=hashlib.sha256(raw).hexdigest())
 cat=dict(item=ITEM,format=1,stages=[],CPU={},particles=[],parameters={},textures={},models={},model_buffers={},skeletons={},scene={},dependencies=pins,source_only=True,runtime_admitted=False,whole_skill_test_allowed=False,scope='Selected Hammer Strike3427 first38D8 single20E3 C37E20/A8A8F0; original direct Work16 D90706/D906C9; original CPU/material/mesh sources. Native744 interface absent in current MC bridge; second branch C37FE2 stays unselected. MC sprint/dash/health/query and two explicitly named unknown inherited inputs remain adapters. No user visual acceptance.')
 for folder in ['converted','override_converted']:
  converted=base.read(SOURCE/folder/'stages.json');assert converted['errors']==[]and converted['converted']==converted['stage_count']
  for r in converted['rows']:
   prior=[p for c in cats for p in c['stages']if(p['material'],p['stage'])==(r['material'],r['stage'])]
   if prior:
    for p in prior:
     assert p['source_DXBC']['sha256']==r['source_DXBC']['sha256'],('Changed shared original DXBC',r['material'],r['stage'])
     assert p['TFX']==r['TFX'] and p['original_metadata']==r['original_metadata'],('Changed selected shared material inputs',r['material'],r['stage'])
     # New lowerer adds only empty UAV/thread/immediate diagnostics to these
     # ordinary raster stages. Never allow changed declarations/instructions.
     added={'original_UAV_out_of_range_store_discarded':True,'original_immediate_constant_bits':[],'original_thread_group':None,'original_typed_UAV_loads':{},'original_typed_UAVs':{}}
     assert all(k in r['ABI'] and r['ABI'][k]==v for k,v in p['ABI'].items())
     assert all(k in p['ABI'] or k in added and v==added[k] for k,v in r['ABI'].items())
     def portable(value):
      if isinstance(value,list):return[portable(x)for x in value]
      if isinstance(value,dict):return{k:(_project_path(Path(v)).name if k=='file' and isinstance(v,str)else portable(v))for k,v in value.items()if not(k=='tfx_constants_u32' and v==[])}
      return value
     assert portable(p['material_stage'])==portable(r['material_stage']),('Changed source texture/material binding',r['material'],r['stage'])
     previous=(assets/p['wrapper']['resource'].split(':',1)[1]).read_text(encoding='utf8')
     assert previous==_project_path(Path(r['wrapper']['path'])).read_text(encoding='utf8'),('Changed executable shared wrapper',r['material'],r['stage'])
     if p['body_sha256']!=r['translated_body']['sha256']:print(dict(reusing_frozen_shared_shader=(r['material'],r['stage']),same_original_DXBC=True,TFX_and_actual_ABI_equal=True,executable_wrapper_text_equal=True))
    continue
   cat['stages'].append(dict(material=r['material'],stage=r['stage'],material_stage=r['material_stage'],TFX=r['TFX'],ABI=r['ABI'],original_metadata=r['original_metadata'],source_DXBC=r['source_DXBC'],body_sha256=r['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store('shader/'+r['material']+'_'+r['stage']+'.glsl',base.raw(r['wrapper']['path']))))
 direct=base.read(SOURCE/'closed/direct_particle_inputs.json')
 for tag in direct['programs']:
  raw=(SOURCE/'inputs/raw'/(tag+'.bin')).read_bytes();ast=(SOURCE/'closed/cpu'/tag/'decoded.json').read_bytes();assert json.loads(ast)['source_sha256']==hashlib.sha256(raw).hexdigest()
  prior=[c['CPU'][tag]for c in cats if tag in c['CPU']]
  if prior:assert all(p['source']['sha256']==hashlib.sha256(raw).hexdigest()for p in prior);continue
  cat['CPU'][tag]=dict(source=store('cpu/'+tag+'.bin',raw),AST=store('cpu/'+tag+'.json',ast))
 for r in direct['particles']:
  prior=[p for c in cats for p in c['particles']if p['tag']==r['particle']]
  if prior:assert all(p['source']['sha256']==r['source']['sha256']for p in prior);continue
  cat['particles'].append(dict(tag=r['particle'],source=store('particle/'+r['particle']+'.bin',base.raw(r['source']['path'])),slots={str(s['offset']):s['tag']for s in r['direct_slots']}))
 for name,file in [('timeline','native_timeline_v2.json'),('emitters','native_emitters.json'),('routes','routes.json'),('selection','selection.json'),('MC_inputs','MC_inputs.json'),('body_overrides','body_overrides.json'),('auxiliary','auxiliary.json'),('source','source.json')]:cat['parameters']['hammer_strike_'+name]=store('parameter/'+file,(SOURCE/'closed'/file).read_bytes())
 for p in(SOURCE/'closed/parameters').glob('80*.json'):
  prior=[c['parameters'][p.stem]for c in cats if p.stem in c['parameters']]
  if prior:
   assert all(base.read(assets/x['resource'].split(':',1)[1])['AST']==base.read(p)['AST']for x in prior);continue
  cat['parameters'][p.stem]=store('parameter/'+p.name,p.read_bytes())
 geometry={r['particle']:r['model']for r in base.read(SOURCE/'particle_models/particle_models/models.json')};assert geometry=={'80D91D4D':'80D8A0B6','80D91DEE':'80D8A059'}
 assert all(any(t in c['models']for c in cats)for t in geometry.values());cat['parameters']['hammer_strike_geometry']=store('parameter/geometry.json',enc(dict(particle_models=geometry)))
 # Every mesh source is freshly reread above, then compared to the frozen
 # shared registration; a shared tag alone is not proof of equivalent bytes.
 for row in base.read(SOURCE/'model_buffers/complete_model_buffers.json')['models']:
  known=[c['models'][row['model']]for c in cats if row['model']in c['models']];assert known
  for ref in known:assert base.read(assets/ref['resource'].split(':',1)[1])['model_sha256']==row['model_sha256']
 textures={k for c in cats for k in c['textures']}
 for r in cat['stages']:
  for t in r['material_stage']['textures']:assert t['tag']in textures,t['tag']
 raw=enc(cat);store('catalog.json',raw)
 if out.exists()and not verify:raise FileExistsError('Preserve existing Hammer Strike source snapshot')
 for name,value in files.items():
  p=out/name
  if verify:assert p.read_bytes()==value,name
  else:p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(value)
 if verify:assert {p.relative_to(out).as_posix()for p in out.rglob('*')if p.is_file()}==set(files)
 digest=hashlib.sha256(raw).hexdigest()
 if not verify:
  java=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeHammerStrikeSourceAssetPins.java';assert not java.exists();java.write_text('package com.atlanticpho.destiny2mod.client.render;\n\n/** Source selection admission, never user visual acceptance. */\nfinal class NativeHammerStrikeSourceAssetPins {\n    static final String CATALOG="destiny2mod:'+prefix+'catalog.json";\n    static final String SHA256="'+digest+'";\n    static final boolean RUNTIME_ADMITTED=true;\n    private NativeHammerStrikeSourceAssetPins(){}\n}\n','utf8')
 print(dict(files=len(files),stages=len(cat['stages']),CPU=len(cat['CPU']),particles=len(cat['particles']),SHA256=digest))

def repair_timeline(verify=False):
 # Correct the first actual paid-cast reader failure without rewriting any
 # frozen CPU, material, particle or geometry payload from source_run1.
 import copy
 assets=base.ROOT/'src/main/resources/assets/destiny2mod';old=assets/'native_skills/hammer_strike_full/source_run1';prefix='native_skills/hammer_strike_full/source_run2/';out=assets/prefix
 cat=base.read(old/'catalog.json');assert hashlib.sha256((old/'catalog.json').read_bytes()).hexdigest()=='9d23bf703cd98a3b61e584e4ac30afe0dc4adae801a26fa58304ecdd06c65053'
 source=base.read(old/'parameter/source.json');parsed={};count=0
 for phase in source['phases']:
  for seq in phase['sequences']:
   raw=base.raw(seq['source']['path']);assert hashlib.sha256(raw).hexdigest()==seq['source']['sha256'];nodes={n['index']:n for n in seq['nodes']if n['group']=='work'}
   for node in nodes.values():
    at=node['offset'];assert raw[at+28]==node['kind']and list(struct.unpack_from('<2f',raw,at+20))==node['configured_duration_range']
    node.update(flags=f'{base.u32(raw,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',raw,at+12)));count+=1
   parsed[seq['sequence']]=nodes
 timeline_data=base.read(old/'parameter/native_timeline_v2.json')
 for seq in timeline_data['sequences']:
  for work in seq['works']:
   original=parsed[seq['sequence']][work['index']];assert original['offset']==work['offset']and original['kind']==work['kind']
   work.update(flags=original['flags'],configured_delay_range=original['configured_delay_range'])
 files={}
 def enc(v):return(json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode('utf8')
 def store(name,value):
  files[name]=enc(value);return dict(resource='destiny2mod:'+prefix+name,bytes=len(files[name]),sha256=hashlib.sha256(files[name]).hexdigest())
 cat=copy.deepcopy(cat);cat['parameters']['hammer_strike_source']=store('parameter/source.json',source);cat['parameters']['hammer_strike_timeline']=store('parameter/native_timeline_v2.json',timeline_data)
 cat['timeline_reader_correction']=dict(previous_catalog_sha256='9d23bf703cd98a3b61e584e4ac30afe0dc4adae801a26fa58304ecdd06c65053',reason='First actual paid cast reached strict NativeThermiteSourceTimeline Work constructor: original flags and delay fields had been omitted by the source1 producer',exact_original_fields=['Work+08 u32 flags','Work+0C/+10 float delay range'],works=count,visual_payloads_unchanged=True,development_verified=False,visual_acceptance_passed=False)
 files['catalog.json']=enc(cat)
 if out.exists()and not verify:raise FileExistsError('Preserve current source2 timeline repair')
 for name,value in files.items():
  path=out/name
  if verify:assert path.read_bytes()==value,name
  else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(value)
 if verify:assert{p.relative_to(out).as_posix()for p in out.rglob('*')if p.is_file()}==set(files)
 digest=hashlib.sha256(files['catalog.json']).hexdigest();java=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeHammerStrikeSourceAssetPins.java'
 text=java.read_text('utf8');expected=re.sub(r'CATALOG="destiny2mod:[^"]+"','CATALOG="destiny2mod:'+prefix+'catalog.json"',text);expected=re.sub(r'SHA256="[0-9a-f]{64}"','SHA256="'+digest+'"',expected)
 if verify:assert text==expected
 else:java.write_text(expected,'utf8')
 print(dict(files=len(files),corrected_original_work_rows=count,SHA256=digest,visual_payloads_unchanged=True))

if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('action',choices=['selection','scene','derive','new_textures','runtime','stage','repair_timeline']);p.add_argument('--verify-current',action='store_true');a=p.parse_args();globals()[a.action](a.verify_current)if a.action in('stage','repair_timeline')else globals()[a.action]()
