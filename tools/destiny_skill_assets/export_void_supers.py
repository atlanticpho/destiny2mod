# Run from the project root with the prepared source-evidence directory.
from pathlib import Path
import sys,struct,re,json,collections,hashlib,pathlib,subprocess
n=Path(sys.argv[1]).resolve()
app=n.parent/'void-appearance-missing-20261212'
nat=n.parent/'void-native-field-export-20261212'
extra=n.parent/'void-super-routing-20261213/extra'
supplement=n.parent/'void-projectile-lifecycle-20261213/super-work5-surface-assets'
s=Path('src/main/resources/assets/destiny2mod')
prefix='native_skills/void_supers/'
def read(f):return json.loads(f.read_text('utf-8-sig'))
def raw(tag):return source_path(tag).read_bytes()
def source_path(tag):
 for direct in (app,extra,nat,supplement,supplement.parent,n.parent/'void-and-character-assets-20261212'):
  f=direct/'raw'/(tag+'.bin')
  if f.exists():return f
 raise KeyError(tag)
sup=[2722573681, 2722573682, 2722573683, 4260353952, 4260353953, 4260353955, 1656118680, 1656118681, 1656118682]
import csv,struct,re,sys,numpy as np
sys.path[:0]=['tools/destiny_skill_assets','tools/destiny_skill_assets/latest','tools/weapon_pipeline']
from solar_cpu_opcode_decoder import decode
import solar_particle_dxbc_source as dxbc
from stage_solar_mc_source_assets import normalize_register_abi
def lower(t,st):
 row=M[t,st];buf=shader_path(row).read_bytes()
 h=hashlib.sha256(buf).hexdigest()
 path=n/f'shader-source/{h}.hlsl'
 hlsl=path.read_text(encoding='utf-8-sig')
 body,abi=dxbc.lower(dxbc.compute.disassemble(buf),st,hlsl)
 abi=normalize_register_abi(abi)
 return dxbc.source_canvas_wrapper(body,abi,st),abi,body
from stage_solar_grenade_light_compute import source_tfx
from stage_solar_grenade_full_raster import state_selection
def unpack(t):return decode(raw(t))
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
java=pathlib.Path('src/main/java/com/atlanticpho/destiny2mod/client/render')
pins=(java/'NativeSolarSourceAssets.java').read_text(encoding='utf8')+''.join(f.read_text(encoding='utf8') for f in java.glob('*Pins.java'))
catalogs=[]
for name in sorted(set(re.findall(r'native_skills/[\w/]+/catalog.json',pins))):
 if name.startswith((prefix,"native_skills/void_actors/")) or not (s/name).exists():continue
 c=read(s/name)
 if 'CPU' in c and 'stages' in c:catalogs.append(c)
samplers={r['tag']:r for c in catalogs for x in c['stages'] for r in x['material_stage']['samplers'] if 'tag'in r}
T={t:r for c in catalogs for t,r in c['textures'].items()}
existing={(x['material'],x['stage']):x for c in catalogs for x in c['stages']}
cpu={t:r for c in catalogs for t,r in c['CPU'].items()}
installed={x['tag']:x for c in catalogs for x in c['particles']}
links=read(app/'typed-links.json'); graph=collections.defaultdict(list)
for t1 in links:graph[t1['owner']].append((t1['target'],t1['field']))
seqs={t1['component']:t1['nodes']for t1 in read(app/'sequence-nodes.json')}
roots={t1['inventory_hash']:t1['wrapper']for t1 in read(nat/'conditional-key-joins.json') if t1['inventory_hash'] in sup}
from source_fire_effects import sequence_nodes
ss={h:list(dict.fromkeys(x for x,f in graph[h] if f=='Components' and x in seqs and x not in ('80C32113','80C32114'))) for h in dict.fromkeys(roots.values())}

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
  f=next(pt/'raw'/(tag+'.bin') for pt in (app,nat)if (pt/'raw'/(tag+'.bin')).exists())
  actors.append(dict(sequence=tag,source=dict(path=str(f),sha256=hashlib.sha256(buf).hexdigest(),bytes=len(buf)),nodes=nodes))
 (folder/'actors.json').write_text(json.dumps(dict(phases=[dict(mc_phase='super',sequences=actors)])))
 timeline(folder,'actors.json',0)
 emitters(folder,'actors.json',0)
 return read(folder/'native_timeline_v2.json')['sequences'],read(folder/'native_emitters.json')['works']


for h,l in ss.items():build(l,n/h)
times={x['sequence']:x for h in ss for x in read(n/h/'native_timeline_v2.json')['sequences']}
works=[x for h in ss for x in read(n/h/'native_emitters.json')['works']]

# Parallel copies contain different conditional actions. Take a single cast
# actor per wrapper, retaining native group indices and all serial timings.
tags={h:l[0]for h,l in ss.items()}
assert set(roots)==set(sup) and len(tags)==7
assert set(tags.values())=={'80C39E81','80C391CC','80C39CA1','80C37CBA','80C34620','80C3B6E8','80C3692A'}
works=[w for w in works if w['sequence'] in tags.values()]
assert all(x['dynamic_index']==-1 for w in works for x in w['particles'])
# 80C3B5EB uses CPU opcode 59. Keep this work on its original clock only.
unavailable={('80C3B6E8',18)}
works=[w for w in works if (w['sequence'],w['work_index'])not in unavailable]
particles=sorted({x['particle'] for w in works for x in w['particles']})
P={k:['%08X'%struct.unpack_from('<I',raw(k),o)[0] for o in (0,8,12,20,24)] for k in particles}
materials={k for l in P.values() for k in l[1:]if k!='FFFFFFFF'}
catalog=dict(format=1,family='void_supers',stages=[],CPU={},particles=[],textures={},parameters={},models={},model_buffers={})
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
flares={x['source']['tag']:x for x in read(supplement/'lens-flare-definitions.json')}
aux=[];auxkeys=collections.defaultdict(set)
def tag(buf,i):return '%08X'%struct.unpack_from('<I',buf,i)[0]
for t in tags.values():
 seq=times[t]
 b=raw(t)
 for node in seq['works']:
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
print('auxiliary',len(aux),[(t,sorted(keys))for t,keys in auxkeys.items()if keys])
catalog['parameters']['void_super_auxiliary']=store('auxiliary.json',dict(works=aux))
from hud_transition import decode_scalar_curve
surfaces=[]
actor_surfaces=collections.defaultdict(set)
for seq in tags.values():
 data=raw(seq)
 for work in times[seq]['works']:
  if work['kind']!=5:continue
  at=work['offset'];rec=data[at:at+288]
  overlay='%08X'%struct.unpack_from('<I',rec,36)[0]
  definition=raw(overlay)
  bundle=['%08X'%struct.unpack_from('<I',definition,k)[0]for k in array(definition,0x70,4)]
  assert set(range(0,len(bundle),5))==set(struct.unpack_from('<48h',definition,16))-{-1}
  materials.update(bundle)
  curves=[]
  for delta in (0x50,0x98,0xe0):
   curve=decode_scalar_curve(data,at+delta,'latest',input_names=['age','bound'])
   node=curve['expression']
   assert node['op']=='constant'
   curves.append(dict(bytecode=bytes(curve['bytecode']).hex(),bound_indices=[],
                    ast=dict(op=node['op'],bits=np.asarray(node['value'],dtype='<f4').view('<u4').tolist())))
  surfaces.append(dict(sequence=seq,work=work['index'],source_resource=overlay,original_definition=definition.hex(),
              original_work=rec.hex(),work_source=dict(offset=at,sha256=sha(rec)),bundle=bundle,curves=curves))
  actor_surfaces[seq].add(work['index'])
assert len(surfaces)==16
for row in read(supplement/'samplers.json'):
 edge=(row['tag'],f"80806DAA.{row['stage']}.Value.Samplers[{row['array_index']}].SamplerBL.Hash")
 if edge not in graph[row['material']]:graph[row['material']].append(edge)
M={(row['material'],row['stage']):dict(row,program=str(supplement.parent/row['program']))
   for row in read(supplement.parent/'light-only-material-stages.json') if row['material'] in materials}
for folder in (app,extra,supplement):
 for f in folder.glob('material-stages*.json'):
  for x in read(f):
   if x['material'] in materials:M[x['material'],x['stage']]=dict(x,program=str(folder/x['program']))
def shader_path(row):return Path(row['program'])
missing=materials-{k for k,st in M}-{k for k,st in existing}
print('missing stages',missing)
assert not missing
(n/'material-stages.json').write_text(json.dumps([x for k,x in M.items()if k not in existing]))
subprocess.run([sys.executable,str(n/'decompile_shaders.py')],check=True)
g=graph
models={x['tag']:read(app/x['file'])['model']for x in read(app/'model-index.json') if x['kind']=='particle' and x['tag'] in particles}
assert not set(models.values())-{k for cat in catalogs for k in cat.get('models',{})}
for work in surfaces:
 bundle=work.pop('bundle')
 keys=sorted({q['key'] for material in bundle for stage in ('Vertex','Pixel') for row in [M[material,stage]]
      for q in source_tfx(dict(bytecode=row['tfx'],tfx_constants=row['tfx_constants']))['inputs'] if q['kind']=='object_channel'})
 work['required_object_channel_keys']=keys
 print(work['sequence'],work['work'],keys)
catalog['parameters']['void_super_body_materials']=store('surfaces.json',dict(works=surfaces))
catalog['parameters']['void_super_emitters']=store('emitters.json',dict(format=1,works=works,particle_models=models,body_materials='void_super_body_materials'))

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

full_textures={row['tag']:row for row in read(supplement/'texture-sources.json')}
def header(tag):
 if tag in full_textures:return supplement/full_textures[tag]['header_file']
 return app/f'encoded-textures/{tag}.header.bin'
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
 states=[];tiles={}
 if st=='Compute' and not g[t] and struct.pack('<I',0x8080013F) in raw(t):
  # Compute sampler references are the 8080013F array in the material,
  # absent from the supplementary stage table.
  data=raw(t)
  start=data.index(struct.pack('<I',0x8080013F))-8
  count=struct.unpack_from('<I',data,start)[0]
  for i in range(count):
   sampler=tag(data,start+16+i*16)
   g[t].append((sampler,f'80806DAA.Compute.Value.Samplers[{i}].SamplerBL.Hash'))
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
 for binding in tfx['bindings']:
  expr=binding['expression']
  if expr['op']=='sampler':assert expr['index'] in {r['index']for r in states},(t,st,expr)
 catalog['stages'].append(dict(material=t,stage=st,material_stage=decl,TFX=tfx,ABI=abi,
    original_metadata=dict(render_states=dict(raw=state,blend=(x.get("render_states") or {}).get("Blend")),original_state_selectors=state_selection(state)),
    source_DXBC=src,body_sha256=sha(body.encode()),exact_material_bits_present=True,
    wrapper=store(f'shader/{t.lower()}_{st.lower()}.glsl',wrapper.encode())))
for t in sorted(textures):

 if t in T:continue
 head=header(t)
 p=app/f'encoded-textures/{t}.pixels.bin'
 if t in full_textures:p=supplement/full_textures[t]['pixels_file']
 if (n/'luts'/(t+'.full.bin')).exists() or (extra/(t+'.full.bin')).exists():
  full=next(pt/(t+'.full.bin')for pt in (n/'luts',extra) if (pt/(t+'.full.bin')).exists())
  assert full.read_bytes().startswith(p.read_bytes())
  p=full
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
receipt=store('catalog.json',catalog)
print(receipt)
loader=java/'NativeSolarSourceAssets.java'
data=loader.read_bytes()
pattern=rb'(void_supers/catalog.json"\),\s*")[a-f0-9]{64}(")'
changed,count=re.subn(pattern,lambda m:m[1]+receipt['sha256'].encode()+m[2],data)
assert count==1
if changed!=data:loader.write_bytes(changed)
from source_object_channels import component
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
   args=[dict(op='input',kind='object_channel',key=k) for k in port['inputs']]
   if port['bytecode']=='42004a004a01014201420216024c00':
    assert port['constants']==[[1.]*4,[0.]*4,[1.]*4]
    expressions[key]=dict(op='subtract',args=[dict(op='constant',value=port['constants'][0]),dict(op='saturate',arg=dict(op='add',args=args))])
   elif port['bytecode']=='4a0042004201164c00':
    assert port['constants']==[[0.]*4,[1.]*4]
    expressions[key]=dict(op='saturate',arg=args[0])
   else:expressions[key]=port['expression']
  else:initial[key]=value
 for key in sorted(inputs):visit(key)
 return initial,expressions

rows=[]
for h,seq in tags.items():
 inv=sorted(i for i,owner in roots.items()if owner==h)
 x=times[seq]
 inputs=set(x['bound_keys'])|auxkeys[seq]
 for surface in surfaces:
  if surface['sequence']==seq:
   inputs.update(set(surface['required_object_channel_keys'])-{'98553192','A7A7FE43','B2EBA402','5033FF29'})
 for w in works:
  if seq!=w['sequence']:continue
  for k in w['particles']:
   inputs.update(re.findall('"op": "channel", "key": "(........)"',json.dumps(unpack(P[k['particle']][0]))))
 inputs.difference_update(['E729F6E8','DC44E70B','3557489A','1AACA139'])
 initial,expressions=channels_for(seq,inputs)
 print(inv,seq,len(initial),list(expressions))
 rows.append(dict(inventory=inv[0],inventories=inv,phase='paid_body',guardian_body=True,sequence=x,routes=routes(raw(seq),seq),
     caster_surface=True,audio_chest=seq=='80C34620',auxiliary_works=sorted(o['work'] for o in aux if o['sequence']==seq),
     timing_only=[w['index']for w in x['works']if w['kind'] not in (4,5,23,33,39) or (seq,w['index']) in unavailable],flight_inputs=initial,flight_expressions=expressions,
     root_sockets={},tracked_target_distance=False,flight_clock=None,guidance_expression=None,creation_works=[]))
sys.path.append(str(n.parents[2]/'toolchains/research-python/weapon'))
from void_phase_audio import build_phase_audio
# Leave unsupported consumers on the original clock. A new Work6 is
# decoded through the normal sound-bank pipeline, never silently dropped.
pending_audio={}
# Recover defaults from the init bank, verifying the payload against this
# version's type 26 subtype 5 scan. The package tag changed between builds.
from prepare_super_work6_audio import parse_bank, field, value
init_row,=[x for x in read(supplement.parent/'ward-node-3a2a3200-audio/other-audio-entries.json') if x['tag']=='80A0084E']
bank=n.parent/'arc-skills-audio-20261028/export/banks/raw/80A605C4.bin'
assert sha(bank.read_bytes())==init_row['sha256']
init=parse_bank(bank,n/'80A0084E.xml')
init_defaults={'%08X'%field(p,'RTPC_ID'):dict(value=value(p,'fValue'),builtin=field(p,'eBindToBuiltInParam'),ramp=field(p,'rampType'))
               for p in init.findall('.//object[@name="RTPCRamping"]')}
profile=build_phase_audio(app,s,rows,read,None,pending_audio=pending_audio,init_defaults=init_defaults)
print(store('phase_audio.json',profile))
def expand_item_writes(rows,nat):
    # Keep one emitter/audio table. Resolve per-item 3849 writes before
    # loading the per-cast channel template, without changing the parent actor.
    import copy
    joins=json.loads((nat/'conditional-key-joins.json').read_text('utf-8-sig'))
    match,=[e for e in joins if e['inventory_hash']==2722573681 and e['parameter_key']=='8136C08E']
    assert not any(e['parameter_key']=='8136C08E' and e['inventory_hash']==2722573683 for e in joins)
    entry,=[x for x in match['matches'] if x['owner']=='80C2E79B' and x['offset']==4080]
    data=raw(entry['owner'])
    def ptr(offset):return offset+struct.unpack_from('<q',data,offset)[0]
    def word(offset):return struct.unpack_from('<I',data,offset)[0]
    event=entry['offset']
    assert word(event+16)==0x8136C08E and word(event+20)==0x811C9DC5
    assert not any(data[event+40:event+48])
    action=ptr(event+48)
    assert word(action-4)==0x80803849
    first,count=struct.unpack_from('<II',data,action+32)
    table=ptr(ptr(24)+0xb8+8)+16
    assert word(table-8)==0x8080384B
    values=[struct.unpack_from('<IffI',data,table+16*i) for i in range(first,first+count)]
    value,=[v for v in values if v[0]==0x8136C08E]
    assert value[1:]==(0.,2.,0)
    source,=[x for x in rows if x['sequence']['sequence']=='80C39E81']
    assert source['inventories']==[2722573681,2722573683]
    assert source['flight_inputs']['8136C08E']==[value[1]]*4
    trap=copy.deepcopy(source)
    trap.update(inventory=2722573683,inventories=[2722573683])
    source.update(inventories=[2722573681])
    source['flight_inputs']['8136C08E']=[value[2]]*4
    rows.append(trap)

expand_item_writes(rows,nat)
def bind_nova_writers(rows,nat):
    # 808095CE names the destination. Work3 +40 / +56 are its TFX and constants.
    row,=[r for r in rows if r['sequence']['sequence']=='80C3B6E8']
    source=raw('80C3B6E8');writes={}
    for w in row['sequence']['works']:
        if w['kind']!=3:continue
        at=w['offset'];idx=w['index']
        bytecode=bytes(source[i]for i in array(source,at+40,1))
        constant,=array(source,at+56,16)
        value,=set(struct.unpack_from('<4f',source,constant))
        assert bytecode==bytes.fromhex('42004c00')
        writes[str(idx)]=dict(key=tag(source,at+104),value=value,offset=at,constant=constant,group=w['parent'])
    assert {i:(x['key'],x['value'])for i,x in writes.items()}=={
        '10':('CD022767',0),'30':('4A505223',0),'35':('4A505223',2),'60':('CD022767',1),'79':('CD022767',0)}
    row.update(channel_writes=writes)
    row['timing_only']=[i for i in row['timing_only'] if str(i)not in writes and i not in (74,77)]
    # Check both modifier writes AND the entity refs selected by these items.
    links=read(nat/'conditional-key-joins.json')
    modifier=raw('80C36992')
    def ptr(at):return at+struct.unpack_from('<q',modifier,at)[0]
    table=ptr(ptr(24)+0xb8+8)+16
    nova,=[r for r in rows if r['sequence']['sequence']=='80C3692A']
    nova['item_writes']={}
    for inv in nova['inventories']:
        rec,=[i for i in links if i['inventory_hash']==inv]
        action,=[ptr(i['offset']+48) for i in rec['matches']if i['owner']=='80C36992' and tag(modifier,ptr(i['offset']+48)-4)=='80803849']
        start,count=struct.unpack_from('<II',modifier,action+32)
        selected={tag(modifier,table+i*16):struct.unpack_from('<f',modifier,table+i*16+8)[0]for i in range(start,start+count)}
        assert selected=={rec['parameter_key']:1,'6316D761':3}and '80357449'not in selected
        nova['item_writes'][str(inv)]=selected

bind_nova_writers(rows,nat)
print(store('phase_sequences.json',dict(rows=rows)))
