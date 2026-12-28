"""Publish the supplied Twilight pickup actor into the existing actor catalog.
Run after export_void_actors.py with actor, pickup export and research work directories.
No extraction at runtime. Original compiled shaders are lowered by the existing translator.
"""
import hashlib, json, re, struct, subprocess, sys
from pathlib import Path
import numpy as np
sys.path[:0]=['tools/destiny_skill_assets/latest','tools/weapon_pipeline','tools']
from trace_player import array,resource
from source_object_channels import component
import solar_particle_dxbc_source as dxbc
import convert_barricade_materials as full_tfx
from stage_solar_mc_source_assets import normalize_register_abi
from stage_solar_grenade_full_raster import state_selection
full_tfx.install()
actors,pickup,work=map(Path,sys.argv[1:4])
mat=pickup/'material-80c35a06'
s=Path('src/main/resources/assets/destiny2mod')
base=s/'native_skills/void_actors'
def read(f):return json.loads(f.read_text('utf-8-sig'))
def sha(b):return hashlib.sha256(b).hexdigest()
def packed(obj):return json.dumps(obj,separators=(',',':'),allow_nan=False).encode()+b'\n'
def bits(rows):return np.asarray(rows,dtype='<f4').view('<u4').tolist()
def raw(key):return (actors/'raw'/f'{key}.bin').read_bytes()
def tag(b,i):return '%08X'%struct.unpack_from('<I',b,i)[0]
files={}
def store(name,value):
    b=value if isinstance(value,bytes) else packed(value)
    files[base/name]=b
    return dict(resource='destiny2mod:native_skills/void_actors/'+name,bytes=len(b),sha256=sha(b))
catalog=read(base/'catalog.json')
phases=read(base/'phase_sequences.json')
assert any(edge['owner']=='80C359F9' and edge.get('at')==10520 and edge['target']=='80C35B18' for edge in read(actors/'links.json'))
entity=read(pickup/'models/80C35B18_80C35A08.json')
assert entity['model_parent']=='80C35A0D' and '80C35AF5' in entity['components']
model=entity['model']
assert model=='80C35A08' and bytes.fromhex(model)[::-1] in raw(entity['model_parent'])
blob=raw(model)
mesh,=array(blob,16,136)
assert blob[mesh+98:mesh+122]==bytes([7])*24
buffers=[]
for offset,role,stride in [(0,'vertex0',24),(4,'vertex1',4),(16,'indices',0),(20,'colour',4)]:
    header=tag(blob,mesh+offset)
    body='%08X'%read(actors/f'raw/{header}.json')['metadata']['Reference']['Hash32']
    payload=(pickup/f'raw/{body}.bin').read_bytes()
    assert len(payload)==struct.unpack_from('<I',raw(header),0 if stride else 8)[0]
    if stride:assert struct.unpack_from('<H',raw(header),4)[0]==stride
    if role=='indices':indices=payload
    if role=='vertex0':
        joint,=set(np.frombuffer(payload,'<i2').reshape(-1,12)[:,3])
        skin=tag(blob,mesh+24)
        assert skin=='80C3A649' and 0<=joint<5
        buffers.append(dict(role='single_pass_skinning',tag=skin))
    buffers.append(dict(role=role,tag=header))
    catalog['model_buffers'][header]=dict(stride=stride,
        header=store('model_buffer/'+header.lower()+'_header.bin',raw(header)),
        payload=store('model_buffer/'+header.lower()+'_payload.bin',payload))
parts=[]
for row in entity['parts']:
    index=row['index']
    loc=array(blob,mesh+32,36)[index]
    variant,prim,off,count=struct.unpack_from('<hHII',blob,loc+4)
    assert tag(blob,loc)==row['material'] and variant==-1 and prim==5 and (off+count)*2<=len(indices)
    stage={'GenerateGbuffer':0,'Transparents':7,'Distortion':8}[row['stage']]
    parts.append(dict(part=index,lod=row['lod'],material=row['material'],render_stage=stage,
        variant_shader_index=variant,primitive_type=prim,index_offset=off,index_count=count))
catalog['models'][model]=store('model/'+model.lower()+'.json',dict(model=model,
    source=store('model/'+model.lower()+'.bin',blob),meshes=[dict(parts=parts,buffers=buffers,rigid_joint=int(joint))],
    source_model_scale=struct.unpack_from('<4f',blob,80),source_model_translation=struct.unpack_from('<4f',blob,96),
    source_UV_transform=struct.unpack_from('<4f',blob,112),model_transform_applied=False,UV_flipped=False))
for row in read(mat/'mip-tail-audit.json'):
    root=s/'native_skills/arc/storms_edge_held' if row['array_size']==6 else base
    texture=(root/f"texture/{row['tag'].lower()}.bin").read_bytes()
    assert sha(texture)==row['full_pixel_sha256']
material=parts[0]['material']
catalog['stages']=[st for st in catalog['stages'] if st['material']!=material]
for st in read(mat/'material-stages.json'):
    stage=st['stage']
    assert st['material']==material and tag(raw(material),112 if stage=='Vertex' else 688)==st['shader']
    program=mat/st['program'];buf=program.read_bytes()
    digest=sha(buf)
    f=work/(digest+'.bin');f.write_bytes(buf)
    if not f.with_suffix('.hlsl').exists():
        tool=actors.parents[2]/'toolchains/charm/v3.3.8/runtime/ThirdParty/3dmigoto_shader_decomp.exe'
        subprocess.run([str(tool),'-D','-d',str(f)],cwd=work,check=True,capture_output=True)
    body,abi=dxbc.lower(dxbc.compute.disassemble(buf),stage,f.with_suffix('.hlsl').read_text('utf-8-sig'))
    abi=normalize_register_abi(abi)
    wrapper=dxbc.source_canvas_wrapper(body,abi,stage)
    shared=next(q['material_stage'] for q in catalog['stages'] if q['material']=='80C35987' and q['stage']==stage)
    assert shared['textures']==st['textures']
    assert [x['tag'] for x in shared['samplers']]==[x['tag'] for x in read(mat/'samplers.json') if x['stage']==stage]
    decl=dict(buffer_slot=0,tile_inputs=shared['tile_inputs'],bytecode=st['tfx'],textures=st['textures'],
        cbuffer=st['constants'],tfx_constants=st['tfx_constants'],shader=st['shader'],samplers=shared['samplers'],
        cbuffer_u32=bits(st['constants']),tfx_constants_u32=bits(st['tfx_constants']))
    state=struct.unpack_from('<I',raw(material),48)[0]
    tfx=full_tfx.convert.source_tfx(decl)
    print(stage,[(x.get('kind'),x.get('key')) for x in tfx.get('inputs',[])])
    catalog['stages'].append(dict(material=material,stage=stage,material_stage=decl,TFX=tfx,ABI=abi,
        original_metadata=dict(render_states=dict(raw=state,blend=(st.get('render_states') or {}).get('Blend')),original_state_selectors=state_selection(state)),
        source_DXBC=dict(path=str(program),bytes=len(buf),sha256=digest),body_sha256=sha(body.encode()),exact_material_bits_present=True,
        wrapper=store(f'shader/{material.lower()}_{stage.lower()}.glsl',wrapper.encode())))
channel=raw('80C35AF5')
ports=component(channel,'80C35AF5')['channels']
values=array(channel,resource(channel,16)[1]+0x50,16)
initial,expressions={},{}
def resolve(key):
    if key in initial or key in expressions:return
    port=ports[key]
    if port['bytecode']:
        for src in port['inputs']:resolve(src)
        expressions[key]={k:port[k] for k in ('bytecode','constants','inputs')}
    else:initial[key]=struct.unpack_from('<4f',channel,values[port['index']])
required={x['key'] for st in catalog['stages'] if st['material'] in {part['material'] for part in parts}
          for x in st['TFX']['inputs'] if x['kind']=='object_channel'}
for key in sorted(required):resolve(key)
assert required<=initial.keys()|expressions.keys()
row,=[r for r in phases['rows'] if r['sequence']['sequence']=='80C359C9']
row['relic']=dict(entity=entity['tag'],model=model,materials=sorted({part['material'] for part in parts}),inputs=initial,expressions=expressions)
receipt=store('catalog.json',catalog)
store('phase_sequences.json',phases)
loader=Path('src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSourceAssets.java')
changed,count=re.subn(rb'(void_actors/catalog.json"\),\s*")[a-f0-9]{64}(")',lambda m:m[1]+receipt['sha256'].encode()+m[2],loader.read_bytes())
assert count==1
for path,content in files.items():
    if not path.exists() or path.read_bytes()!=content:path.write_bytes(content)
if loader.read_bytes()!=changed:loader.write_bytes(changed)
print(model,parts,receipt)
