"""Original outer beam records, closed source VM expressions and GPU contracts."""
import copy
from pathlib import Path
from particle_curves import decode,FIELDS,Machine
from source_motion import read,sha,u32
from source_beam_effects import constant,select,vector
from source_lens_assets import native_mips
from shared_textures import import_texture

REGISTRY=Path(__file__).parent/'profiles/beam_outer_families.json'
SEEDS=(123,456,789,1357,2468,31415,27182,65535)

def find(pair):return next((r for r in read(REGISTRY)['families'] if tuple(r['pair'])==tuple(pair)),None)

def symbolic(program,seed,external_bindings=()):
    banks={(6,r,c):constant(v) for r,row in enumerate(program['defaults']) for c,v in enumerate(row)}
    def input_value(key):return dict(op='beam_input',key=key)
    for descriptor,key in [(0,'age'),(35,'longitudinal'),(38,'longitudinal'),(51,'beam_length')]:
        b,index=program['descriptors'][descriptor]
        if b!=255:banks[b,index//4,index%4]=input_value(key)
    banks[5,3,1]=input_value('beam_length')
    for binding in external_bindings:banks[tuple(binding['address'])]=constant(binding['value'])
    channels={'D9C46BC4':input_value('aim'),'E154A1E6':constant(0),'C99C4386':constant(0),'9F03B41A':constant(0)}
    rng=Machine(program,{},seed)
    def lane(b,r,c):return copy.deepcopy(banks.get((b,r,c),dict(op='unbound',address=[b,r,c])))
    def resolve(node):
        if node['op']=='read':
            b,r,f=node['address'];cs=FIELDS[f]
            return lane(b,r,cs[0]) if f>=4 else vector([lane(b,r,c) for c in cs]+[constant(0)]*(4-len(cs)))
        if node['op']=='channel':
            if node['key'] not in channels:raise ValueError('Unbound beam channel '+node['key'])
            return copy.deepcopy(channels[node['key']])
        if node['op']=='random':return dict(op='constant',value=rng.evaluate(node).tolist())
        n=copy.deepcopy(node)
        if 'arg' in n:n['arg']=resolve(n['arg'])
        if 'args' in n:n['args']=[resolve(v) for v in n['args']]
        return n
    for stage in (7,0,1,6,2,3,4,5):
        for row in program['stages'][stage]:
            if 'target' not in row:raise ValueError('Unbound beam transform')
            b,r,f=row['target'];value=resolve(row['expression'])
            for i,c in enumerate(FIELDS[f]):banks[b,r,c]=select(value,i)
    def vec(b,r):return vector([lane(b,r,c) for c in range(4)])
    return lane,vec

def expressions(program,family,seed):
    lane,vec=symbolic(program,seed,family.get('external_bindings',[]))
    def source(binding):
        if isinstance(binding,(int,float)):return constant(binding)
        if len(binding)==4:return dict(op='constant',value=binding)
        if len(binding)==2:return vec(*binding)
        return lane(*binding)
    result={k:source(v) for k,v in family['bindings'].items()}
    if len(family['bindings']['color'])==2:
        b,r=family['bindings']['color'];result['color']=vector([lane(b,r,c) for c in range(3)]+[constant(0)])
    def check(n):
        if n['op'] in ('unbound','read','random','channel'):raise ValueError('Unbound beam expression '+str(n))
        if 'arg' in n:check(n['arg'])
        for child in n.get('args',[]):check(child)
    for n in result.values():check(n)
    return result

def compile_layer(folder,node,tag,materials,shared):
    raw=(folder/'raw'/f'{tag}.bin').read_bytes();mt=f'{u32(raw,24):08X}';pt=f'{u32(raw,0):08X}';mat=materials[mt]
    if len(raw)!=72 or read(folder/'raw'/f'{tag}.json')['metadata']['Reference']['Hash32']!=0x80806920:
        raise ValueError('Invalid typed outer beam particle')
    pair=tuple(sha((folder/'materials'/f'{mt}_{s}.bin').read_bytes()) for s in ('Pixel','Vertex'));family=find(pair)
    if family is None:raise ValueError('Unknown outer beam GPU family')
    ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    if ps['bytecode']!=family['pixel_tfx'] or vs['bytecode']!=family['vertex_tfx']:raise ValueError('Beam material routing changed')
    blend=mat['render_states']['blend']['BlendDesc'][0]
    if not mat['render_states']['blend_enabled'] or any(blend[k]!=v for k,v in {'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'RenderTargetWriteMask':15}.items()):
        raise ValueError('Original outer beam blend changed')
    refs=[]
    for slot in range(family['texture_count']):
        t=next(t for t in ps['textures'] if t['slot']==slot);s=next(s for s in ps['samplers'] if s['index']==family['samplers'][slot])
        expected_point=family['mode']==2 and slot==2
        if s['filter']!=(20 if expected_point else 21) or s['address_u']!=(3 if expected_point else 1) or s['address_v']!=(3 if expected_point else 1):raise ValueError('Unimplemented outer beam sampler')
        if t['dimension']!='D2' or max(t['width'],t['height'])>2048:raise ValueError('Invalid outer beam image')
        ref=import_texture(t['file'],shared);mips=native_mips(t,shared)
        if not mips or mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('Stale beam mip source')
        ref.update(mips=mips,srgb=t['srgb'],wrap=[not expected_point,not expected_point],lod=[s['mip_bias'],s['min_lod'],min(s['max_lod'],len(mips)-1),1.],point_mip_in_shader=expected_point);refs.append(ref)
    program=decode((folder/'raw'/f'{pt}.bin').read_bytes())
    if program['geometry_mode']!=6 or (program['birth_transform'],program['render_transform'])!=(1,0):raise ValueError('Invalid outer beam frame')
    b,i=program['descriptors'][10]
    if b!=6:raise ValueError('Unsupported beam lifetime channel')
    variants=[expressions(program,family,seed) for seed in SEEDS]
    return dict(mode=family['mode'],node=node['index'],particle=tag,material=mt,program=pt,
        program_sha256=program['source_sha256'],pixel_sha256=pair[0],vertex_sha256=pair[1],
        perspective='first_person' if '1st' in node['path_labels'] else 'third_person',
        texture=refs[0],textures=refs,mask_mix=ps['cbuffer'][97][0],
        source_lifetime=program['defaults'][i//4][i%4],source_record_vec4s=family['records'],
        expressions=variants[0],expression_variants=variants,source_bindings=family['bindings'],
        external_bindings=family.get('external_bindings',[]),
        random_adapter='8 deterministic variations evaluated in original VM stage order')
