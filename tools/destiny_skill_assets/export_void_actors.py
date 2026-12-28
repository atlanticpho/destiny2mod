# Run from project root with the exported actor directory and audio scratch directory.
from pathlib import Path
import sys,struct,re,json,collections,hashlib,pathlib
n=Path(sys.argv[1]).resolve()
app=n.parent/'void-appearance-missing-20261212'
nat=n.parent/'void-native-field-export-20261212'
extra=n.parent/'void-super-routing-20261213/extra'
supplement=n.parent/'void-projectile-lifecycle-20261213/super-work5-surface-assets'
s=Path('src/main/resources/assets/destiny2mod')
prefix='native_skills/void_actors/'
def read(f):return json.loads(f.read_text('utf-8-sig'))
reused={x['tag']:x['file']for x in read(n/'reused-raw-sources.json')}
def raw(tag):return source_path(tag).read_bytes()
def source_path(tag):
 if tag in reused:return Path(reused[tag])
 for direct in (n,app,extra,nat,supplement,supplement.parent,n.parent/'void-and-character-assets-20261212'):
  f=direct/'raw'/(tag+'.bin')
  if f.exists():return f
 raise KeyError(tag)
import numpy as np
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
import convert_barricade_materials as full_tfx
full_tfx.install()
source_tfx=full_tfx.convert.source_tfx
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
 if name.startswith(prefix) or not (s/name).exists():continue
 c=read(s/name)
 if 'CPU' in c and 'stages' in c:catalogs.append(c)
samplers={r['tag']:r for c in catalogs for x in c['stages'] for r in x['material_stage']['samplers'] if 'tag'in r}
T={t:r for c in catalogs for t,r in c['textures'].items()}
existing={(x['material'],x['stage']):x for c in catalogs for x in c['stages']}
cpu={t:r for c in catalogs for t,r in c['CPU'].items()}
installed={x['tag']:x for c in catalogs for x in c['particles']}

graph=collections.defaultdict(list)
for edge in read(n/'rigid-links.json')+read(n/'typed-links.json')+read(n/'links.json'):
 k=edge['target'],edge['field']
 if k not in graph[edge['owner']]:graph[edge['owner']].append(k)
# This is a source binding matrix, not a client preload list.
# Verify hash64 references against the current export before using the mapping.
edges=read(n/'links.json')+read(n/'more.json')
def checkedge(owner,at,target):
 row,=[r for r in edges if r['owner']==owner and r.get('at')==at]
 assert row['target']==target and row['type']=='80809AD8'
 return row
proofs=[]
for record in """
80C368D4 17104 80A5B6E5
80C36992 10168 80A5B7BB
80C36992 10824 80C36B8C
80A5B6DF 4216 80A5B2B7
80C35640 11944 80A5B36E
80A5B756 4856 80A5B7BF
80C36B11 5640 80C36B34
80C36B28 2720 80C36B3A
80C36B11 21752 80A5B80D
80A5B7C8 3256 80A5B811
80C36B79 6456 80C3A420
80C39E33 18960 80C2E7DE
80C2E79B 5592 80C2E9FA
80C2E7A6 18800 80C2E8CD
80C2E9F5 16192 80C2E8CD
80C345B2 20744 80C33393
80C3336B 4432 80C344C4
80C3336B 4568 80C34508
80C39C7B 15840 80C39CBB
80C39CBA 4344 80C384C3
80C39CBA 4632 80A5BC78
80A5BB32 6192 80A5BBE2
80C3B6E8 86312 80C2F560
80C3B6E8 87176 80C2F579
""".strip().splitlines():
 owner,at,target=record.split()
 proofs.append(checkedge(owner,int(at),target))
(n/'selected-refs.json').write_text(json.dumps(proofs,indent=2))

actors={
 '80C369A6':([1656118681],'flight'),'80C36B09':([1656118682],'flight'),
 '80C36B77':([1656118682],'child'),'80C356CE':([1656118681,1656118682],'contact'),
 '80C39ED5':([2722573681,2722573683],'flight'),'80C3A08A':([2722573681,2722573683],'contact'),
 '80C359C9':([4260353955],'flight'),'80C359F6':([4260353955],'contact'),'80C359F9':([4260353955],'impact_child'),
 '80C37F67':([4260353953],'void_field'),'80C384C2':([4260353953],'ward_base'),
 '80C37DBF':([4260353952],'child'),'80C37DC2':([4260353952],'contact'),
 '80C3B728':([1656118680],'warp_tap'),'80C3B78D':([1656118680],'warp_full')}
tags={k:k for k in actors}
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


ts,works=build(tags,n/'actors')
times={x['sequence']:x for x in ts}
print('dynamic',[(w['sequence'],w['work_index'],x['dynamic_index'])for w in works for x in w['particles']if x['dynamic_index']!=-1])
unavailable=set()
# 80C356CE Work10 is an indirect particle. All four alternatives resolve
# to the same installed tag, with a final unconditional mask.
data=raw('80C356CE')
de=struct.unpack_from('<Q',data,resource(data,16)[1]+0x168)[0]
at,=array(data,de+16,12)
count,first,mask=struct.unpack_from('<hxxihxx',data,at)
choices=array(data,de+80,4)
options=[]
for i in range(count):
 offset=array(data,de+64,8)[mask+i]
 loc=choices[first+i]
 options.append(dict(particle='%08X'%struct.unpack_from('<I',data,loc)[0],mask_offset=offset,mask_raw8=data[offset:offset+8].hex(),particle_offset=loc))
selected_slot,={r['particle']for r in options}
assert selected_slot in installed and struct.unpack_from('<hxxh',data,offset)==(0,0)
for work in works:
 for particle in work['particles']:
  if particle['dynamic_index']<0:continue
  assert (work['sequence'],work['work_index'],particle['dynamic_index'])==('80C356CE',10,0)
  particle['dynamic_selection_proof']=dict(index=0,record_offset=at,candidates=options,last_mask_empty=True,all_candidates_same_resource=True,unique_candidate_resource=selected_slot)
particles=sorted({x['particle'] for w in works for x in w['particles']if x['dynamic_index']<0})
P={k:['%08X'%struct.unpack_from('<I',raw(k),o)[0] for o in (0,8,12,20,24)] for k in particles}
materials={k for l in P.values() for k in l[1:]if k!='FFFFFFFF'}
catalog=dict(format=1,family='void_actors',stages=[],CPU={},particles=[],textures={},parameters={},models={},model_buffers={})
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
catalog['parameters']['void_actor_auxiliary']=store('auxiliary.json',dict(works=aux))

# Main camera LOD0. The entity contains the render-stage selection;
# keep its original packed layout7 streams and mesh part indices.
rigid={}
for seq,entity in [('80C37F67','80C39CBB'),('80C359C9','80C33393'),('80C37DBF','80A5BBE2')]:
 source=read(n/f'models/{entity}.json')
 model=source['model'];data=raw(model)
 mesh,=array(data,16,136)
 assert data[mesh+98:mesh+122]==bytes([7])*24
 joint={}
 buffers=[]
 for off,role,stride in [(0,'vertex0',24),(4,'vertex1',4),(16,'indices',0),(20,'colour',4)]:
  k=tag(data,mesh+off)
  if k=='FFFFFFFF':continue
  headerfile=read(n/f'raw/{k}.json')
  payload=raw('%08X'%headerfile['metadata']['Reference']['Hash32'])
  assert struct.unpack_from('<I',raw(k),8 if stride==0 else 0)[0]==len(payload)
  if stride:assert struct.unpack_from('<H',raw(k),4)[0]==stride
  else:index=payload
  if role=='vertex0' and tag(data,mesh+24)!='FFFFFFFF':
   skin=tag(data,mesh+24)
   assert skin=='80C3A649' and raw('80C3A648')==bytes([255])*4
   bone,=set(np.frombuffer(payload,dtype='<i2').reshape(-1,12)[:,3])
   assert 0<=bone<5
   joint['rigid_joint']=int(bone)
   buffers.append(dict(role='single_pass_skinning',tag=skin))
  buffers.append(dict(role=role,tag=k))
  catalog['model_buffers'][k]=dict(stride=stride,header=store('model_buffer/'+k.lower()+'_header.bin',raw(k)),
    payload=store('model_buffer/'+k.lower()+'_payload.bin',payload))
 parts=[]
 for item in source['parts']:
  at=array(data,mesh+32,36)[item['index']]
  primitive,start,count=struct.unpack_from('<HII',data,at+6)
  assert primitive in (3,5) and 2*(start+count)<=len(index)
  stage={'GenerateGbuffer':0,'Transparents':7,'Distortion':8}[item['stage']]
  parts.append(dict(part=item['index'],lod=item['lod'],material=item['material'],render_stage=stage,variant_shader_index=struct.unpack_from('<h',data,at+4)[0],
           primitive_type=primitive,index_offset=start,index_count=count))
  assert parts[-1]['variant_shader_index']==-1,parts[-1]
 catalog['models'][model]=store('model/'+model.lower()+'.json',dict(model=model,
  source=store('model/'+model.lower()+'.bin',data),meshes=[dict(parts=parts,buffers=buffers,**joint)],
  source_model_scale=struct.unpack_from('<4f',data,80),source_model_translation=struct.unpack_from('<4f',data,96),
  source_UV_transform=struct.unpack_from('<4f',data,112),model_transform_applied=False,UV_flipped=False))
 rigid[seq]=dict(rigid_model=model,rigid_materials=sorted({p['material']for p in parts}),source_opaque_model=any(p['render_stage']==0 for p in parts))
 materials.update(rigid[seq]['rigid_materials'])
M={(x['material'],x['stage']):dict(x,program=str(n/x['program'])) for x in read(n/'material-stages.json') if x['material']in materials}
missing=materials-{k for k,st in M}-{k for k,st in existing}
print('missing stages',missing)
assert not missing
g=graph
def shader_path(row):return Path(row['program'])
models={x['tag']:read(n/x['file'])['model']for x in read(n/'model-index.json') if x['kind']=='particle' and x['tag'] in particles}
shared_models={k for cat in catalogs for k in cat.get('models',{})}
storage={k:'%08X'%read(n/'raw'/(k+'.json'))['metadata']['Reference']['Hash32'] for k in ['80D91269','80D9126A']}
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


catalog['parameters']['void_actor_emitters']=store('emitters.json',dict(format=1,works=works,particle_models=models))
full_textures={}
def header(tag):return n/f'encoded-textures/{tag}.header.bin'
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
 p=n/f'encoded-textures/{t}.pixels.bin'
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
loader=java/'NativeSolarSourceAssets.java'
before=loader.read_bytes()
pattern=rb'(void_actors/catalog.json"\),\s*")[a-f0-9]{64}(")'
changed,count=re.subn(pattern,lambda m:m[1]+receipt['sha256'].encode()+m[2],before)
assert count==1
if changed!=before:loader.write_bytes(changed)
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
   else:expressions[key]={k:port[k] for k in ('bytecode','constants','inputs')}
  else:initial[key]=value
 for key in sorted(inputs):visit(key)
 return initial,expressions

def locators(seq,route):
 result={}
 for entry in route['routes']:
  if entry['kind']!=2:continue
  name=entry['name']
  result[name]=[]
  # Local 819D component on the referenced entity, no copied grenade locator.
  actor=read(n/'seq.json')[seq]
  for target,field in graph[actor]:
   if field!='Components':continue
   blob=raw(target)
   if resource(blob,24)[0]!=0x8080819D:continue
   for match in re.finditer(re.escape(bytes.fromhex(name)[::-1]),blob):
    offset=match.start()-40
    if offset<0 or offset+48>len(blob):continue
    row=struct.unpack_from('<8f4I',blob,offset)
    if row[8:10]==(0,0)and np.isclose(np.linalg.norm(row[:4]),1):
     result[name].append(list(row[:8]))
 return result
rows=[]

for seq,(inv,role) in actors.items():
 x=times[seq]
 inputs=set(x['bound_keys'])|auxkeys[seq]
 for material in rigid.get(seq,{}).get('rigid_materials',[]):
  for stage in ('Vertex','Pixel'):
   record=M[material,stage]
   inputs.update(i['key']for i in source_tfx(dict(bytecode=record['tfx'],tfx_constants=record['tfx_constants']))['inputs']if i['kind']=='object_channel')
 for w in works:
  if seq!=w['sequence']:continue
  for k in w['particles']:
   if k['dynamic_index']>=0:
    ast=read(s/cpu[installed[selected_slot]['slots']['0']]['AST']['resource'].split(':')[1])
    inputs.update(re.findall('"op": "channel", "key": "(........)"',json.dumps(ast)))
    continue
   inputs.update(re.findall('"op": "channel", "key": "(........)"',json.dumps(unpack(P[k['particle']][0]))))
 inputs.difference_update(['E729F6E8','DC44E70B','3557489A','1AACA139'])
 initial,expressions=channels_for(seq,inputs)

 print(seq,role,len(initial),list(expressions))
 rows.append(dict(**rigid.get(seq,{}),constant_particle_slots=[selected_slot] if seq=='80C356CE' else [],inventory=inv[0],inventories=inv[1:],phase=role,sequence=x,routes=routes(raw(seq),seq),
     auxiliary_works=sorted(o['work'] for o in aux if o['sequence']==seq),
     timing_only=[w['index']for w in x['works']if w['kind'] not in (4,23,33,39) or (seq,w['index']) in unavailable],flight_inputs=initial,flight_expressions=expressions,
     root_sockets=locators(seq,routes(raw(seq),seq)),tracked_target_distance='FF04497C' in initial and role in ('flight','child'),flight_clock=None,guidance_expression=None,creation_works=[]))
ward,=[r for r in rows if r['sequence']['sequence']=='80C37F67']
blob=raw('80C37F67')
at=ward['sequence']['works'][0]['offset']
channel,=array(blob,resource(blob,24)[1]+0x1f8,56)
assert tag(blob,channel+48)=='7E7164D0' and tag(blob,at+40)=='00000000'
assert bytes(blob[i]for i in array(blob,at+48,1)).hex()=='4a0029002a290042000f2a29004c00'
assert struct.unpack_from('<4f',blob,array(blob,at+64,16)[0])==(0.,0.,1.,0.)
ward['local_progress']=blob[at:at+112].hex()
ward['timing_only'].remove(0)
from export_void_actor_audio import bind
print(store('phase_audio.json',bind(rows,n,s,Path(sys.argv[2]).resolve())))
print(store('phase_sequences.json',dict(rows=rows)))
import subprocess
subprocess.run([sys.executable,'-B',str(Path(__file__).with_name('export_void_relic.py')),str(n),
                str(supplement.parent/'twilight-pickup-missing-assets'),str(Path(sys.argv[2]).resolve())],check=True)
subprocess.run([sys.executable,'-B',str(Path(__file__).with_name('export_void_axe_air.py')),
                str(supplement.parent/'axe-air-assets'),str(Path(sys.argv[2]).resolve())],check=True)
subprocess.run([sys.executable,'-B',str(Path(__file__).with_name('export_void_axe_air.py')),
                str(n.parent/'void-aspect-consumers-20261213/summon-source'),str(Path(sys.argv[2]).resolve())],check=True)
subprocess.run([sys.executable,'-B',str(Path(__file__).with_name('export_void_axe_air.py')),
                str(n.parent/'void-aspect-consumers-20261213/soul-source'),str(Path(sys.argv[2]).resolve())],check=True)
subprocess.run([sys.executable,'-B',str(Path(__file__).with_name('export_void_axe_air.py')),
                str(n.parent/'void-aspect-consumers-20261213/siphon-source'),str(Path(sys.argv[2]).resolve())],check=True)
subprocess.run([sys.executable,'-B',str(Path(__file__).with_name('export_void_axe_air.py')),
                str(n.parent/'void-aspect-consumers-20261213/guard-source'),str(Path(sys.argv[2]).resolve())],check=True)
subprocess.run([sys.executable,'-B',str(Path(__file__).with_name('export_void_axe_air.py')),
                str(n.parent/'void-aspect-consumers-20261213/drain-source'),str(Path(sys.argv[2]).resolve())],check=True)
