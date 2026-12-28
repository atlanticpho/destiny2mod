"""Additional original trail GPU families. No weapon-name routing.

Four/six/eight float4 records retain native particle curves and material clocks.
Only position/history, firing births, scene lighting and host time are MC adapters.
"""
import copy
from pathlib import Path
import numpy as np
from source_motion import read, sha, u32
from particle_curves import decode, Machine
from source_prism_flash import uniform_expressions
from shared_textures import import_texture
from source_lens_assets import native_mips

SEEDS=(123,456,789,1357,2468,31415,27182,65535)
DAMAGE_CHANNEL={1:0,2:2,3:1,4:3,6:5,7:6}
REGISTRY=Path(__file__).parent/'profiles/projectile_ribbon_families.json'

def families():
    return read(REGISTRY)['families']

def find(pair):
    return next((r for r in families() if tuple(r['pair'])==tuple(pair)),None)

def machine(program,seed,element,seconds=0):
    m=Machine(program,{'49FCE899':DAMAGE_CHANNEL[element]},seed,
        host_scalars={1:seconds%28800},transforms={0:np.array([[0,0,0,0],[0,0,0,1]],np.float32)})
    for bank in (2,5):
        for i in range(16):m.banks[bank,i]=np.zeros(4)
    return m

def sample(program,family,seed,element):
    mode=family['mode']; registers=[0] if mode==5 else []
    expressions=uniform_expressions(program,registers,seed) if registers else []
    # For these exact admitted programs, only material register 0 has a live
    # host clock. Do not silently freeze future particle writes at time zero.
    def terms(n):
        if isinstance(n,dict):
            yield n
            for v in n.values():yield from terms(v)
        elif isinstance(n,list):
            for v in n:yield from terms(v)
    for si,stage in enumerate(program['stages']):
        for w in stage:
            if any(n.get('op')=='host_scalar' for n in terms(w)) and (mode!=5 or si!=1):
                raise ValueError('Unbound original trail clock')
    for stage in program['stages'][2:]:
        if any(w.get('target',[])[:2] in [[5,i] for i in registers] for w in stage):
            raise ValueError('Material uniform changed outside source stage 1')
    m=machine(program,seed,element)
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<=5:raise ValueError('Invalid original ribbon lifetime')
    rows=[]
    for age in np.linspace(0,.999,64):
        b,i=program['descriptors'][0];m.banks[b,i//4][i%4]=age;m.stage(4)
        p=lambda i:m.banks[1,i];g=lambda i:m.banks[5,i]
        if mode==5:
            width=p(6)[0];tint=p(4)[:3];control=[p(6)[3],p(6)[2],p(6)[1],p(5)[3]]
            uv=g(0);mask=p(0);visible=float(p(2)[3]<=.999)
        elif mode==6:
            width=p(5)[0];tint=g(1)[:3];control=[p(5)[1],1,0,0]
            uv=p(0);mask=[0]*4;visible=float(p(2)[3]<=.999)
        elif mode==7:
            width=p(3)[1];tint=g(1)[:3];control=[p(3)[2],family['mask_multiplier'],0,0]
            uv=mask=[0]*4;visible=float(p(1)[3]<=.999)
        else:
            width=p(5)[2];tint=g(0)[:3];control=[p(6)[0],p(5)[3],p(5)[0],p(5)[1]]
            uv=p(0);mask=[0]*4;visible=float(p(2)[3]<=.999)
        row=[life*age,width,0,*tint,*control,*uv,visible,1,*mask]
        if len(row)!=20 or not np.isfinite(row).all() or not 0<=width<5:
            raise ValueError('Invalid original ribbon stream')
        rows.append([round(float(v),7) for v in row])
    return dict(seed=seed,lifetime=float(life),samples=rows,uniform_expressions=expressions)

def compile_layer(folder,node,ancestry,tag,materials,shared,element):
    folder=Path(folder);raw=(folder/'raw'/f'{tag}.bin').read_bytes()
    if len(raw)!=72 or read(folder/'raw'/f'{tag}.json')['metadata']['Reference']['Hash32']!=0x80806920:
        raise ValueError('Invalid native ribbon particle')
    mt=f'{u32(raw,24):08X}';mat=materials[mt]
    pair=tuple(sha((folder/'materials'/f'{mt}_{s}.bin').read_bytes()) for s in ('Pixel','Vertex'))
    family=find(pair)
    if not family:raise ValueError('Unknown native ribbon family')
    family=copy.deepcopy(family);ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    if ps['bytecode']!=family['pixel_tfx'] or vs['bytecode']!=family['vertex_tfx']:
        raise ValueError('Native ribbon material routing changed')
    blend=mat['render_states']['blend']['BlendDesc'][0]
    if not mat['render_states']['blend_enabled'] or any(blend[k]!=v for k,v in
            {'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'RenderTargetWriteMask':15}.items()):
        raise ValueError('Native ribbon blend changed')
    sampler=next(s for s in ps['samplers'] if s['index']==family['sampler'])
    if sampler['filter']!=21 or sampler['address_u']!=1 or sampler['address_v']!=1:
        raise ValueError('Native ribbon sampler changed')
    refs=[]
    for slot in range(family['texture_count']):
        selected=next(s for s in ps['samplers'] if s['index']==5) if family['mode']==8 and slot==1 else sampler
        if selected['filter']!=(20 if family['mode']==8 and slot==1 else 21) or selected['mip_bias']!=-.5:
            raise ValueError('Native ribbon filter changed')
        t=next(t for t in ps['textures'] if t['slot']==slot)
        if t['dimension']!='D2' or max(t['width'],t['height'])>2048:
            raise ValueError('Invalid native ribbon texture')
        ref=import_texture(t['file'],shared);mips=native_mips(t,shared)
        if not mips or mips[0]['content_sha256']!=ref['content_sha256']:
            raise ValueError('Native ribbon mip mismatch')
        ref.update(mips=mips,srgb=t['srgb'],wrap=[selected['address_u']==1,selected['address_v']==1],
            lod=[selected['mip_bias'],selected['min_lod'],min(selected['max_lod'],len(mips)-1),1.],
            native_filter=selected['filter'],point_mip_in_shader=selected['filter']==20)
        refs.append(ref)
    pt=f'{u32(raw,0):08X}';program=decode((folder/'raw'/f'{pt}.bin').read_bytes())
    if program['geometry_mode']!=2 or (program['birth_transform'],program['render_transform'])!=(0,1):
        raise ValueError('Native ribbon geometry/frame changed')
    mode=family['mode'];family['mask_multiplier']=ps['cbuffer'][111][0] if mode==7 else 1
    return dict(mode=mode,node=node['index'],particle=tag,material=mt,
        source_group_path=[r['index'] for r in ancestry],pixel_sha256=pair[0],vertex_sha256=pair[1],
        program=pt,program_sha256=program['source_sha256'],textures=refs,
        mask_exponent=1/ps['cbuffer'][family['exponent_cb']][0] if mode!=7 else 1,
        source_uv_scale=family['uv_scale'],source_distance_fade=mode!=7,source_angular_fade=mode!=8,
        angle_start=vs['cbuffer'][family['angle_cb']][0] if mode!=8 else 0,angle_span=vs['cbuffer'][family['angle_cb']+1][0] if mode!=8 else 0,
        variants=[sample(program,family,seed,element) for seed in SEEDS],
        uniform_bindings=['UVTransform'] if mode==5 else [],
        source_trail_record_vectors=family['record_vectors'],
        clock_adapter='MC unpaused seconds modulo 28800 -> source host_scalar[1]',
        geometry_adapter='MC immutable world history and camera-facing ribbons; original record controls',
        scene_light_adapter='neutral exposure/fog/soft depth; MC hard depth remains',
        scheduling_adapter='MC projectile birth/update scheduling; original dispatcher unresolved',
        native_emitter_complete=False,visual_acceptance=False)
