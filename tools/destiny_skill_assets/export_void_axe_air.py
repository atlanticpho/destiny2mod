"""Append the unsupported-contact Twilight relic branch after export_void_relic."""
from pathlib import Path
import re,sys,json,struct,hashlib,collections,pathlib,subprocess
n=Path(sys.argv[1]).resolve()
clash=n.name=='branch-80d888d2-245298'
if clash:n=n/'assets'
relic_fx=n.name=='relic-state-assets'
relic_audio=n.name=='void-super-actors-20261213'
drain=n.name=='drain-source'
guard=n.name=='guard-source'
siphon=n.name=='siphon-source'
companion=n.name=='soul-source'
summon=n.name=='summon-source'
work=Path(sys.argv[2]).resolve()/('relic-clash' if clash else 'relic-state-245298' if relic_fx else 'relic-equipped-release' if relic_audio else 'drain-linked' if drain else 'guard-wave-current' if guard else 'siphon-current' if siphon else 'soul-current' if companion else 'summon-current' if summon else 'air-current')
work.mkdir(parents=True,exist_ok=True)
runs=n.parents[3] if clash else n.parent if relic_audio else n.parents[2] if relic_fx else n.parents[1]
base=runs/'void-projectile-lifecycle-20261213'
home=runs.parents[1]
sys.path.append(str(home/'toolchains/research-python/weapon'))
s=Path('src/main/resources/assets/destiny2mod')
prefix='native_skills/void_actors/'
def read(p):return json.loads(p.read_text('utf-8-sig'))
archive={x['tag']:Path(x['file']) for x in read(n/'reused-raw-sources.json')}
if clash:archive.update({x['tag']:Path(x['file']) for x in read(n/'raw-source-closure.json')})
old=n if guard or drain else base/('aspect-root-assets' if siphon else 'old-gods-raw-supplement')
if companion or siphon:archive.update({x['tag']:Path(x['file'])for x in read(old/'raw-source-closure.json')})
act=runs/'arc-integration-20261028/client-check/native-next-20261029/fists-complete-20261030/actions'
def source_path(tag):
 if clash and tag=='80D8282B':return n.parent/'component-80d8282b/raw/80D8282B.bin'
 if tag in archive:return archive[tag]
 if relic_fx or relic_audio:
  current=runs/'void-super-actors-20261213/raw'/(tag+'.bin')
  if current.exists():return current
 extras=(runs/'void-melee-routing-20261213/actor/raw',) if clash else (base/'twilight-equipped-entities-20261214/raw',) if relic_audio else ()
 for d in (n/'raw',*extras,old/'raw',base/'old-gods-raw-supplement/raw',base/'rift-aspect-supplement/raw',home/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/solar_grenade_ff_package_sources_run1/raw',
           act/'direct-action-particles/raw',act/'all-materials/raw',act/'direct-action-CPUs/raw',act/'all-bits/raw',
           runs/'void-super-actors-20261213/raw',runs/'void-super-routing-20261213/raw',runs/'void-appearance-missing-20261212/raw',runs/'void-and-character-assets-20261212/raw'):
  path=d/(tag+'.bin')
  if path.is_file():return path
 raise KeyError(tag)
def raw(tag):return source_path(tag).read_bytes()
import numpy as np
sys.path[:0]=['tools/destiny_skill_assets','tools/destiny_skill_assets/latest','tools/weapon_pipeline']
from solar_cpu_opcode_decoder import decode
import solar_particle_dxbc_source as dxbc
from stage_solar_mc_source_assets import normalize_register_abi
def lower(t,st):
 row=M[t,st];buf=shader_path(row).read_bytes()
 h=hashlib.sha256(buf).hexdigest()
 path=work/(h+'.hlsl')
 if not path.exists():
  f=path.with_suffix('.bin');f.write_bytes(buf)
  tool=home/'toolchains/charm/v3.3.8/runtime/ThirdParty/3dmigoto_shader_decomp.exe'
  subprocess.run([str(tool),'-D','-d',str(f)],cwd=work,check=True,capture_output=True)
 hlsl=path.read_text(encoding='utf-8-sig')
 body,abi=dxbc.lower(dxbc.compute.disassemble(buf),st,hlsl)
 abi=normalize_register_abi(abi)
 return dxbc.source_canvas_wrapper(body,abi,st),abi,body
import convert_barricade_materials as full_tfx
full_tfx.install()
source_tfx=full_tfx.convert.source_tfx
from stage_solar_grenade_full_raster import state_selection
def unpack(t):return decode(raw(t))
def sha(b):return hashlib.sha256(b).hexdigest()
def pin(p):
 b=p.read_bytes()
 return dict(path=str(p),bytes=len(b),sha256=sha(b))
pending={}
def store(path,value):
 b=value if isinstance(value,bytes) else (json.dumps(value,separators=(',',':'),allow_nan=False)+'\n').encode()
 p=s/prefix/path
 p.parent.mkdir(parents=True,exist_ok=True)
 if relic_fx or clash:pending[p]=b
 elif not p.exists() or p.read_bytes()!=b:p.write_bytes(b)
 return dict(resource='destiny2mod:'+prefix+path,bytes=len(b),sha256=sha(b))
java=pathlib.Path('src/main/java/com/atlanticpho/destiny2mod/client/render')
pins=(java/'NativeSolarSourceAssets.java').read_text(encoding='utf8')+''.join(f.read_text(encoding='utf8') for f in java.glob('*Pins.java'))
catalog=read(s/prefix/'catalog.json')
catalogs=[catalog]
for name in sorted(set(re.findall(r'native_skills/[\w/]+/catalog.json',pins))):
 if name.startswith(prefix) or not (s/name).exists():continue
 c=read(s/name)
 if 'CPU' in c and 'stages' in c:catalogs.append(c)
samplers={r['tag']:r for c in catalogs for x in c['stages'] for r in x['material_stage']['samplers'] if 'tag'in r}
T={t:r for c in catalogs for t,r in c['textures'].items()}
existing={(x['material'],x['stage']):x for c in catalogs for x in c['stages']}
cpu={t:r for c in catalogs for t,r in c['CPU'].items()}
installed={x['tag']:x for c in catalogs for x in c['particles']}

from source_fire_effects import sequence_nodes
from prepare_thermite_continuation import timeline,emitters
from stage_arc_warlock_layers import routes
from trace_player import array, resource
def build(tags,folder):
 folder.mkdir(exist_ok=True)
 actors=[]
 for tag in tags:
  buf=raw(tag)
  nodes=sequence_nodes(buf)
  for node in nodes:
   at=node['offset'];node.update(kind_byte=buf[at+28],configured_duration_range=list(struct.unpack_from('<2f',buf,at+20)),runtime_selection_verified=False)
   if node['group']=='work':
    node.update(kind=buf[at+28],flags='%08X'%struct.unpack_from('<I',buf,at+8)[0],raw_base48_hex=buf[at:at+48].hex(),
             configured_delay_range=list(struct.unpack_from('<2f',buf,at+12)),configured_duration=node['configured_duration_range'][0])
  f=source_path(tag)
  actors.append(dict(sequence=tag,source=dict(path=str(f),sha256=hashlib.sha256(buf).hexdigest(),bytes=len(buf)),nodes=nodes))
 (folder/'actors.json').write_text(json.dumps(dict(phases=[dict(mc_phase='super',sequences=actors)])))
 timeline(folder,'actors.json',0)
 emitters(folder,'actors.json',0)
 return read(folder/'native_timeline_v2.json')['sequences'],read(folder/'native_emitters.json')['works']



seq='80D91B18' if summon else '80C35B4A'
roles={'80C334FF':'soul_appear','80C33513':'soul_spark','80C33538':'soul_exit','80C33557':'soul_fade','80C33575':'soul_wait','80C3400A':'soul_flight'}
if siphon:roles={'80C3C588':'siphon','80C3C58F':'siphon_view'}
if guard:roles={'80C316AC':'guard_hands','80C316B1':'guard_cast','80C31A59':'guard_hit','80C31A64':'guard_body','80C31A65':'guard_end','80C31E20':'guard_wave'}
if drain:roles={'80C3404C':'soul_arrive','80C340AE':'soul_drain','80C340BC':'soul_end',
                '80C3411C':'soul_link','80C34122':'soul_target','80C336EB':'soul_mark','80C3C684':'siphon_link'}
tags=roles if drain or guard or companion or siphon else {seq:seq}
if relic_audio:
 from export_void_relic_state import SOUNDS,publish
 ts,works=build([*SOUNDS,'80C35B17'],work)
 publish(n,work,home,runs,read,store,source_path,raw,sha,s,prefix,ts)
 sys.exit(0)
if clash:tags={'80D8282B':'axe_clash'}
if relic_fx:tags={'80C35AED':'axe_effect'}
ts,works=build(tags,work)
if clash:print('Clash',ts[0]['bound_keys'],[(w['index'],w['kind']) for w in ts[0]['works']])
if relic_fx:print('Relic',ts[0]['bound_keys'])
times={x['sequence']:x for x in ts}
assert all(q['dynamic_index']==-1 for w in works for q in w['particles'])
particles=sorted({x['particle'] for w in works for x in w['particles']if x['dynamic_index']<0})
P={k:['%08X'%struct.unpack_from('<I',raw(k),o)[0] for o in (0,8,12,20,24)] for k in particles}
materials={k for l in P.values() for k in l[1:]if k!='FFFFFFFF'}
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
  # no external locations are opened by the game
 file=source_path(t)
 value=dict(source=pin(file),arrays=arrays,AST=ast,values_evaluated=False,tag=t)
 catalog['parameters'][t]=store('parameter/'+t.lower()+'.json',value)
 return value
flares={}
aux=[];auxkeys=collections.defaultdict(set)
def tag(buf,i):return '%08X'%struct.unpack_from('<I',buf,i)[0]
for t in tags:
 timeline_record=times[t]
 b=raw(t)
 for node in timeline_record['works']:
  at=node['offset'];kind=node['kind']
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
   rt=array(b,resource(b,16)[1]+0xd0,48)[node['index']]+32
   rt+=struct.unpack_from('<q',b,rt)[0]
   aux.append(dict(sequence=t,work=node['index'],kind=kind,tag=h,offset=at,original_work=b[at:at+248].hex(),
      original_resource=data.hex(),original_runtime=b[rt:rt+96].hex(),main_parameters=p[0],parameter_tags=p,material_tags=m,
      elements=[dict(material=int(x['material'],16),parameters=int(x['parameter'],16),flags=x['value_u32'])for x in info['entries']]))
   continue
  p=[tag(data,i) for i in ((64,68) if kind==23 else (232,236))]
  m=[tag(data,i) for i in ((52,56) if kind==23 else (208,224)) if tag(data,i)!='FFFFFFFF']
  for key in p:
   auxkeys[t].update(i['key'] for i in parameter(key)['AST']['inputs'] if i['kind']=='object_channel')
  materials.update(m)
  aux.append(dict(sequence=t,work=node['index'],kind=kind,tag=h,offset=at,original_work=b[at:at+{23:256,33:304}[kind]].hex(),
                  original_resource=data.hex(),parameter_tags=p,material_tags=m))

for name,additions in [('auxiliary',aux),('emitters',works)]:
 doc=read(s/prefix/(name+'.json'))
 doc['works']=[w for w in doc['works'] if w['sequence'] not in tags]+additions
 if name=='emitters':
  # Tagged model containers at +40, unique source model at +64.
  for particle in particles:
   data=raw(particle)
   if data[36]:continue
   source=struct.unpack_from('<Q',data,40)[0]
   container,model={0x887CFB46AC7F0000:('80D8A2E9','80D8A2E8'),0x28A417B72B6D0000:('80D89909','80D89908'),0x05F7E3C7773B0000:('80D8A118','80D8A117'),
                    0xFF80026D35250000:('80D8D8ED','80D8D8EC'),0x68565B066EEE0000:('80D8A37E','80D8A37D'),
                    0x32A4F30AFC930000:('80D8DA60','80D8DA5F'),0xF374B8F83FF50000:('80D8A367','80D8A366'),0x426B5780ACE30000:('80D8A05A','80D8A059'),0x983013B8641B0000:('80D8A0B7','80D8A0B6')}[source]
   blob=raw(container)
   pos,=array(blob,16,4)
   assert tag(blob,pos)==model
   doc['particle_models'][particle]=model
 catalog['parameters']['void_actor_'+name]=store(name+'.json',doc)
parts=[]
if guard or relic_fx:
 meta={x['tag']:x for x in read(n/('reused-raw-sources.json' if relic_fx else 'raw-assets.json'))}
 for model in (('80D8A2E8',) if relic_fx else ('80D8A37D','80D8D8EC','80D8DA5F')):
  data=raw(model)
  # Reuse the installed descriptor, including its full mesh metadata. A
  # second reduced descriptor for the same source breaks shared model loading.
  shared=next((cat for cat in catalogs[1:] if model in cat.get('models',{})),None)
  if shared:
   origin=read(s/shared['models'][model]['resource'].split(':',1)[1])
   assert origin['source']['sha256']==sha(data)
   for m in origin['meshes']:
    for buffer in m['buffers']:
     k=buffer['tag']
     entry=shared['model_buffers'][k]
     assert entry['header']['sha256']==sha(raw(k))
     assert entry['payload']['sha256']==sha(raw('%08X'%meta[k]['metadata']['Reference']['Hash32']))
     catalog['model_buffers'].pop(k,None)
   catalog['models'].pop(model,None)
   continue
  mesh,=array(data,16,136)
  assert data[mesh+98:mesh+122]==bytes([12])*24
  buffers=[]
  for off,role,stride in [(0,'vertex0',32),(16,'indices',0)]:
   k=tag(data,mesh+off)
   payload=raw('%08X'%meta[k]['metadata']['Reference']['Hash32'])
   assert struct.unpack_from('<I',raw(k),8 if stride==0 else 0)[0]==len(payload)
   if stride:assert struct.unpack_from('<H',raw(k),4)[0]==stride
   buffers.append(dict(role=role,tag=k))
   catalog['model_buffers'][k]=dict(stride=stride,header=store('model_buffer/'+k.lower()+'_header.bin',raw(k)),
     payload=store('model_buffer/'+k.lower()+'_payload.bin',payload))
  subsets=[]
  starts=struct.unpack_from('<25H',data,mesh+48)
  assert starts[:5]==(0,1,1,1,2)
  for i,at in enumerate(array(data,mesh+32,36)):
   variant,primitive,start,count=struct.unpack_from('<hHII',data,at+4)
   assert variant==-1 and primitive==3 and (start+count)*2<=len(payload) and data[at+29]==2
   subsets.append(dict(part=i,lod='Stickers0',material=tag(data,at),render_stage=(0,3)[i],variant_shader_index=variant,
                       primitive_type=primitive,index_offset=start,index_count=count))
  catalog['models'][model]=store('model/'+model.lower()+'.json',dict(model=model,
   source=store('model/'+model.lower()+'.bin',data),meshes=[dict(parts=subsets,buffers=buffers,input_layout_per_stage=list(data[mesh+98:mesh+122]),render_stage_part_ranges=starts)],
   source_model_scale=struct.unpack_from('<4f',data,80),source_model_translation=struct.unpack_from('<4f',data,96),
   source_UV_transform=struct.unpack_from('<4f',data,112),model_transform_applied=False,UV_flipped=False))
if companion or guard or drain:
 model='80C3402A' if drain else '80C31A15' if guard else '80C334DD'
 data=raw(model)
 mesh,=array(data,16,136)
 assert data[mesh+98:mesh+122]==bytes([7])*24
 buffers=[]
 for off,role,stride,back in ([(0,'vertex0',24,'80C38A61'),(4,'vertex1',4,'80C38A63'),(16,'indices',0,'80C38A65')] if drain else [(0,'vertex0',24,'80C396C7'),(4,'vertex1',4,'80C396C9'),(16,'indices',0,'80C396CB')] if guard else [(0,'vertex0',24,'80C37C3F'),(4,'vertex1',4,'80C37C42'),(16,'indices',0,'80C37C44')]):
  k=tag(data,mesh+off)
  assert any(x['tag']==k and '%08X'%x['metadata']['Reference']['Hash32']==back for x in read(old/'raw-assets.json'))
  payload=raw(back)
  assert struct.unpack_from('<I',raw(k),8 if stride==0 else 0)[0]==len(payload)
  if stride:assert struct.unpack_from('<H',raw(k),4)[0]==stride
  else:index=payload
  buffers.append(dict(role=role,tag=k))
  catalog['model_buffers'][k]=dict(stride=stride,header=store('model_buffer/'+k.lower()+'_header.bin',raw(k)),
    payload=store('model_buffer/'+k.lower()+'_payload.bin',payload))
 parts=[]
 starts=struct.unpack_from('<25H',data,mesh+48)
 assert starts[:10]==(0,)*8+((10,10) if drain else (8,8))
 for idx,at in enumerate(array(data,mesh+32,36)):
  if not starts[7]<=idx<starts[8] or data[at+29]!=(0 if guard else 1):continue
  variant,primitive,start,count=struct.unpack_from('<hHII',data,at+4)
  assert variant==-1 and primitive==(5 if guard else 3) and (start+count)*2<=len(index)
  parts.append(dict(part=idx,lod='MainGeom0',material=tag(data,at),render_stage=7,variant_shader_index=variant,
                    primitive_type=primitive,index_offset=start,index_count=count))
 assert len(parts)==(5 if drain else 3 if guard else 4)
 joint={}
 if guard:
  assert tag(data,mesh+24)=='80C3A649' and raw('80C3A648')==bytes([255])*4
  assert not np.frombuffer(raw('80C396C7'),'<i2').reshape(-1,12)[:,3].any()
  buffers.append(dict(role='single_pass_skinning',tag='80C3A649'))
  joint['rigid_joint']=0
 materials.update(p['material']for p in parts)
 catalog['models'][model]=store('model/'+model.lower()+'.json',dict(model=model,
  source=store('model/'+model.lower()+'.bin',data),meshes=[dict(parts=parts,buffers=buffers,**joint)],
  source_model_scale=struct.unpack_from('<4f',data,80),source_model_translation=struct.unpack_from('<4f',data,96),
  source_UV_transform=struct.unpack_from('<4f',data,112),model_transform_applied=False,UV_flipped=False))
if relic_fx:print('Auxiliary',auxkeys,len(materials),len(particles))
M={(x['material'],x['stage']):x for x in read(n/'material-stages.json')}
surface_materials=set()
if relic_fx:
 from export_void_relic_state import surface_layers
 surface_root=n.parent/'relic-surface-assets'
 surface_materials={layer['material']for layer in surface_layers(raw,ts[0]).values()}
 materials.update(surface_materials)
 M.update({(x['material'],x['stage']):x for x in read(surface_root/'material-stages.json') if x['material']in surface_materials})
 assert all((mat,stage)in M for mat in surface_materials for stage in ('Vertex','Pixel'))
def shader_root(t):return surface_root if t in surface_materials else n
def shader_path(x):return shader_root(x['material'])/x['program']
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

# Work23 declares colour/radial LUTs outside the material texture table.
textures={tag(bytes.fromhex(w['original_resource']),offset)
          for w in aux if w['kind']==23 for offset in (44,48)}-{'FFFFFFFF'}
for (t,st),x in M.items():
 if t not in materials:continue
 src=pin(shader_path(x))
 if (t,st) in existing:
  assert src['sha256']==existing[t,st]['source_DXBC']['sha256'],(t,st)
  continue
 textures.update(z['tag'] for z in x['textures'])

 source_dir=shader_root(t)
 states=[dict(samplers[row['tag']],index=row['array_index']) for row in read(source_dir/'samplers.json') if (row['material'],row['stage'])==(t,st)]
 tiles={}
 for link in read(source_dir/'typed-links.json'):
  if link['owner']!=t or not link['field'].startswith(st+'.Samplers['):continue
  h=link['target']
  header=next((source_dir/e['header_file'] for e in read(source_dir/'mip-tail-audit.json') if e['tag']==h),source_dir/f'encoded-textures/{h}.header.bin')
  if not header.exists():continue
  b=header.read_bytes()
  i=int(link['field'].split('[')[1].split(']')[0])
  tiles[str(i)]=dict(tag=h,scale_offset=struct.unpack_from('<4f',b,16),tile_count=struct.unpack_from('<H',b,42)[0],array_size=struct.unpack_from('<H',b,40)[0])
  if not any(item['index']==i for item in states):states.append(dict(index=i,tag=h))
 decl=dict(buffer_slot=0,tile_inputs=tiles,bytecode=x['tfx'],textures=x['textures'],cbuffer=x['constants'],
    tfx_constants=x['tfx_constants'],shader=x['shader'],samplers=sorted(states,key=lambda a:a['index']),
    cbuffer_u32=bits(x['constants']),tfx_constants_u32=bits(x['tfx_constants']))
 state=struct.unpack_from('<I',raw(t),48)[0]
 wrapper,abi,body=lower(t,st)
 tfx=source_tfx(decl)
 for binding in tfx['bindings']:
  expr=binding['expression']
  if expr['op']=='sampler':assert expr['index'] in {r['index']for r in states},(t,st,expr)
 catalog['stages'].append(dict(material=t,stage=st,material_stage=decl,TFX=tfx,ABI=abi,
    original_metadata=dict(render_states=dict(raw=state,blend=(x.get("render_states") or {}).get("Blend")),original_state_selectors=state_selection(state)),
    source_DXBC=src,body_sha256=sha(body.encode()),exact_material_bits_present=True,
    wrapper=store(f'shader/{t.lower()}_{st.lower()}.glsl',wrapper.encode())))

if textures-T.keys():
 audit={rec['tag']:rec for rec in read(n/'mip-tail-audit.json')}
 for t in sorted(textures-T.keys()):
  owner=n
  if drain and t=='80D8A31F':
   owner=base/'old-gods-raw-supplement'
   rec,=[m for m in read(owner/'mip-tail-audit.json') if m['tag']==t]
   assert rec['dimension']=='D3' and rec['format']==80
  elif relic_fx and t not in audit:
   owner=surface_root
   rec,=[m for m in read(owner/'mip-tail-audit.json') if m['tag']==t]
  else:rec=audit[t]
  head=owner/rec['header_file'];p=owner/rec['full_pixel_file']
  assert sha(p.read_bytes())==rec['full_pixel_sha256']
 
  b=head.read_bytes();data=p.read_bytes()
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

assert materials<={st['material'] for cat in catalogs for st in cat['stages']}
receipt=store('catalog.json',catalog)
loader=java/'NativeSolarSourceAssets.java'
before=loader.read_bytes()
pattern=rb'(void_actors/catalog.json"\),\s*")[a-f0-9]{64}(")'
changed,count=re.subn(pattern,lambda m:m[1]+receipt['sha256'].encode()+m[2],before)
assert count==1
if clash:
 seq='80D8282B'
 x,=ts
 assert len(aux)==2 and len(works)==11,auxkeys
 assert set(x['bound_keys'])<={'E729F6E8','DC44E70B'}
 row=dict(inventory=4260353955,inventories=[],phase='axe_clash',sequence=x,routes=routes(raw(seq),seq),
          auxiliary_works=[w["work"] for w in aux],guardian_body=True,constant_particle_slots=[],
          timing_only=[w['index'] for w in x['works'] if w['kind'] not in (4,23)],
          flight_inputs={},flight_expressions={},root_sockets={},tracked_target_distance=False,
          flight_clock=None,guidance_expression=None,creation_works=[],audio_selector=-1)
 phases=read(s/prefix/'phase_sequences.json')
 phases['rows']=[i for i in phases['rows']if i['sequence']['sequence']!=seq]+[row]
 store('phase_sequences.json',phases)
 clip,=[q for q in (runs/'void-aspect-playback-20261213/motion/export/guardian_animations/weapons').glob('body_*.json') if read(q).get('source_clip')=='80A8A8FC']
 assert sha((runs/'void-aspect-playback-20261213/motion/raw/80A8A8FC.bin').read_bytes())==read(clip)['source_sha256']
 pending[s/'guardian_animations/void_roaming/80a8a8fc.json']=clip.read_bytes()
if relic_fx:
 from export_void_relic_state import publish_effect
 publish_effect(read,store,raw,s,prefix,ts[0],aux,auxkeys)
if clash or relic_fx:
 for path,content in pending.items():
  if not path.exists() or path.read_bytes()!=content:path.write_bytes(content)
 if changed!=before:loader.write_bytes(changed)
 sys.exit(0)
if changed!=before:loader.write_bytes(changed)

if drain or guard or companion or siphon:
 from export_void_companion import publish
 publish(n,work,home,runs,old,read,store,source_path,raw,sha,s,prefix,ts,aux,roles,parts,auxkeys)
 sys.exit(0)
seq='80D91B18' if summon else '80C35B4A'
x=ts[0]
assert set(x['bound_keys'])|auxkeys[seq] <= {'E729F6E8','DC44E70B','3557489A'}
row=dict(inventory=2209081649 if summon else 4260353955,inventories=[2209081648] if summon else [],phase='soul_cast' if summon else 'axe_air',sequence=x,routes=routes(raw(seq),seq),
 auxiliary_works=sorted(o['work'] for o in aux),guardian_body=True,constant_particle_slots=[],
 timing_only=[w['index'] for w in x['works'] if w['kind'] not in (4,23,33,39)],
 flight_inputs={'4A505223':[0.]*4} if summon else {},flight_expressions={},root_sockets={},tracked_target_distance=False,
 flight_clock=None,guidance_expression=None,creation_works=[],audio_selector=raw(seq)[(5976 if summon else 12248)+104])
from void_phase_audio import build_phase_audio
from prepare_super_work6_audio import parse_bank,field,value
if summon:
 from source_object_channels import component
 owner=raw('80D91B1A')
 port=component(owner,'80D91B1A')['channels']['4A505223']
 at=array(owner,resource(owner,16)[1]+80,16)[port['index']]
 assert not port['bytecode'] and owner[at:at+16]==bytes(16)
 assert struct.unpack_from('<Q',raw(seq),6064)[0]==0xFE00EEDE7E550000
 assert struct.unpack_from('<I',raw('80D4AD91'),8)[0]==0x37DFB5AF
 sound,banktag,index,offset='80D4AD91','80D4AD90',0,5976
 meta={r['tag']:r for r in read(n/'raw-assets.json')}
 decoder=home/'toolchains/charm/v3.3.8/runtime/ThirdParty/vgmstream/vgmstream-cli.exe'
 clips={}
 (work/'audio/wav').mkdir(parents=True,exist_ok=True)
 for at in array(raw(sound),32,4):
  name=tag(raw(sound),at)
  media='%08X'%meta[name]['metadata']['Reference']['Hash32']
  clips[media]=work,name
  wem=work/'audio'/(name+'.wem')
  pcm=work/'audio/wav'/(name+'.wav')
  if not wem.exists() or not pcm.exists() or wem.read_bytes()!=raw(name):
   wem.write_bytes(raw(name))
   subprocess.run([str(decoder),'-i','-o',str(pcm),str(wem)],check=True,capture_output=True)
else:
 ad=base/'rift-aspect-supplement/addition-3'
 clips={'%08X'%m['media_id']:(ad,m['tag']) for m in read(ad/'sound-assets.json')['media']}
 assert struct.unpack_from('<Q',raw(seq),12336)[0]==0x82AA59BACD960000
 assert struct.unpack_from('<I',raw('80D4C30C'),8)[0]==0x864ECB3E
 sound,banktag,index,offset='80D4C30C','80D4C30B',9,12248
files={k:dict(file=str(source_path(k)),sha256=sha(raw(k))) for k in [seq,sound,banktag,*(v[1]for v in clips.values())]}
bank=runs/'arc-skills-audio-20261028/export/banks/raw/80A605C4.bin'
init=parse_bank(bank,work/'init.xml')
defaults={'%08X'%field(p,'RTPC_ID'):dict(value=value(p,'fValue'),builtin=field(p,'eBindToBuiltInParam'),ramp=field(p,'rampType'))
          for p in init.findall('.//object[@name="RTPCRamping"]')}
new=build_phase_audio(n,s,[row],read,None,init_defaults=defaults,actor_sources=(files,{(seq,index):(sound,offset)},clips))
audio=read(s/prefix/'phase_audio.json')
for key,ident in [('works','sequence'),('sound_definitions','sound'),('media','id')]:
 ids={item[ident]for item in new[key]}
 audio[key]=[item for item in audio[key]if item[ident]not in ids]+new[key]
audio['original_parameter_defaults'].update(new['original_parameter_defaults'])
audio['work_count']=len(audio['works'])
store('phase_audio.json',audio)
phases=read(s/prefix/'phase_sequences.json')
phases['rows']=[i for i in phases['rows']if i['sequence']['sequence']!=seq]+[row]
store('phase_sequences.json',phases)

if summon:sys.exit(0)
missing={'80A8A79D','80A8AC99','80A8ACCF'}
for path in (runs/'void-aspect-playback-20261213/motion/export/guardian_animations/weapons').glob('body_*.json'):
 clip=read(path)
 tag=clip.get('source_clip')
 if tag not in missing:continue
 assert sha((home/'art/abilities/d2_skills_245048_20261010/raw'/(tag+'.bin')).read_bytes())==clip['source_sha256']
 target=s/'guardian_animations/void_roaming'/(tag.lower()+'.json')
 if not target.exists() or target.read_bytes()!=path.read_bytes():target.write_bytes(path.read_bytes())
 missing.remove(tag)
assert not missing,missing
