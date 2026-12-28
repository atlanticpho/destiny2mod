"""Weapon-owned mode-6 beam material/CPU-program compiler.

An accepted MC shot supplies the world path and explicitly labelled engine
inputs. The original VM expressions, six-vec4 layout, PS and texture mip chains
are preserved; this is not a reconstructed native emitter scheduler.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import shutil
from pathlib import Path
from source_motion import read, write, sha, u32
from particle_curves import decode, FIELDS
from source_lens_assets import native_mips
from shared_textures import import_texture, install_references

# Presentation is explicit MC adaptation. Source resource/VM admission does
# not establish the native gameplay scheduler or authorize client-side damage.
RENDER_FRAME_ADAPTER={
    'geometry':'Local continuous rays use the actual render-frame projection/view center ray and a read-only client collision trace; remote rays retain confirmed packet endpoints. Source 4/5/6/7-vec4 contracts remain unchanged; native point distribution is unresolved',
    'attachment':'First-person drawing requires the same frame animated source muzzle and AFTER_LEVEL in either order. Vanilla late hand uses saved world depth then restores the hand-cleared depth; Iris early hand is queued to AFTER_LEVEL and uses the existing shared scene/hand depth without clearing it. Third-person uses the current world socket or confirmed packet origin fallback. Projectile world paths are never reattached',
    'authority':'Accepted server packets authorize beam existence/refresh; local endpoint prediction changes only presentation. Server hit/damage and remote confirmed endpoints remain authoritative',
}

FAMILIES={
 ('a7272e87662270c1863a5fd1b8c94053049a88c457d2f088597190aa36ba9815',
  '51a4c0c6c3a20edaa7e915b264c9adac657db20d4f4c3b7a2fd11a516dca8a59'):(5,1),
 ('d3dccd044be66e5749ef5bd77fb97dd1c743e7a974dae41ef823f9c3357d0415',
  'c27abf618dbdf1beca71a2cc34048893edcc4de3add40458e9c6cef13214aa9c'):(4,2),
}

def constant(value):
    return dict(op='constant',value=[float(value)]*4)

def select(value,component):
    if value['op']=='constant':return constant(value['value'][component])
    return dict(op='select',arg=copy.deepcopy(value),components=[component],splat=True)

def vector(lanes):
    if len(lanes)!=4:raise ValueError('A source vector must have four lanes')
    if all(v['op']=='constant' for v in lanes):
        return dict(op='constant',value=[v['value'][0] for v in lanes])
    result=lanes[3]
    for lane in reversed(lanes[:3]):result=dict(op='merge13',args=[lane,result])
    return result

def expressions(program,width_register,width_component):
    """Symbolically execute source writes; every external lane is explicit.

    Dead/unread engine lanes are retained as errors, not blanket zero-filled
    banks. Partial writes and splatted reads follow the particle VM's ABI.
    """
    banks={(6,r,c):constant(v) for r,row in enumerate(program['defaults']) for c,v in enumerate(row)}
    def input_value(key):return dict(op='beam_input',key=key)
    banks[1,3,3]=input_value('age')
    banks[1,1,3]=input_value('longitudinal')
    banks[1,2,3]=input_value('longitudinal')
    banks[5,3,1]=input_value('beam_length')
    # Explicit MC neutral values for unresolved hash channels. These are not
    # claimed native defaults; their original expressions stay in the source.
    channels={'D9C46BC4':input_value('aim'),'E154A1E6':constant(0),'C99C4386':constant(0)}
    def lane(b,r,c):return copy.deepcopy(banks.get((b,r,c),dict(op='unbound',address=[b,r,c])))
    def resolve(node):
        op=node['op']
        if op=='read':
            b,r,f=node['address'];components=FIELDS[f]
            if f>=4:return lane(b,r,components[0])
            return vector([lane(b,r,c) for c in components]+[constant(0)]*(4-len(components)))
        if op=='channel':
            if node['key'] not in channels:raise ValueError('Unsupported source beam channel '+node['key'])
            return copy.deepcopy(channels[node['key']])
        if op=='random':raise ValueError('Random beam program needs its original variation contract')
        n=copy.deepcopy(node)
        if 'arg' in n:n['arg']=resolve(n['arg'])
        if 'args' in n:n['args']=[resolve(a) for a in n['args']]
        return n
    for stage in (7,0,1,6,2,3,4,5):
        for row in program['stages'][stage]:
            if 'target' not in row:raise ValueError('Unsupported source beam external transform write')
            b,r,f=row['target'];value=resolve(row['expression'])
            for i,c in enumerate(FIELDS[f]):banks[b,r,c]=select(value,i)
    result=dict(uv=vector([lane(5,0,c) for c in range(4)]),
        width=lane(5,width_register,width_component),
        color=vector([lane(1,3,c) for c in range(3)]+[constant(0)]),
        mask_bias=lane(1,4,2),mask_gain=lane(1,4,3),intensity=lane(1,5,0))
    def check(n):
        if n['op'] in ('read','channel','random','unbound'):raise ValueError('Unclosed source beam expression '+str(n))
        if n['op']=='host_scalar' and n['index'] not in (0,1):raise ValueError('Unknown beam host scalar')
        if 'arg' in n:check(n['arg'])
        for a in n.get('args',[]):check(a)
    for value in result.values():check(value)
    return result

def compile_layer(folder,node,tag,materials,shared):
    raw=(folder/'raw'/f'{tag}.bin').read_bytes()
    metadata=read(folder/'raw'/f'{tag}.json')['metadata']['Reference']['Hash32']
    if len(raw)!=72 or metadata!=0x80806920:raise ValueError('Invalid typed source particle')
    material=f'{u32(raw,24):08X}';pt=f'{u32(raw,0):08X}'
    pair=tuple(sha((folder/'materials'/f'{material}_{stage}.bin').read_bytes()) for stage in ('Pixel','Vertex'))
    from source_beam_outer import find as find_outer,compile_layer as compile_outer
    if find_outer(pair):return compile_outer(folder,node,tag,materials,shared)
    if pair not in FAMILIES:raise ValueError('Unimplemented original beam GPU pair '+ '/'.join(pair))
    register,component=FAMILIES[pair];mat=materials[material]
    ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    target=9+register
    if ps['bytecode']!=[91,0,88,33,91,1,88,34,75,26,0,82,9,75,26,register,82,target]:
        raise ValueError('Original beam pixel material routing changed')
    if vs['bytecode']!=[77,27,0,87,66,75,26,register,82,target,74,27,76,82,37,74,27,75,82,38,74,27,74,82,110,74,27,77,82,113]:
        raise ValueError('Original beam vertex material routing changed')
    blend=mat['render_states']['blend']['BlendDesc'][0]
    if not mat['render_states']['blend_enabled'] or any(blend[k]!=v for k,v in {'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'RenderTargetWriteMask':15}.items()):
        raise ValueError('Original beam blend changed')
    texture=next(t for t in ps['textures'] if t['slot']==0)
    sampler=next(s for s in ps['samplers'] if s['index']==0)
    if texture['dimension']!='D2' or max(texture['width'],texture['height'])>2048:raise ValueError('Unsupported beam texture')
    if sampler['filter']!=21 or sampler['address_u']!=1 or sampler['address_v']!=1:raise ValueError('Unsupported source beam sampler')
    ref=import_texture(texture['file'],shared);mips=native_mips(texture,shared)
    if not mips or mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('Beam native mip chain missing or stale')
    ref.update(mips=mips,srgb=texture['srgb'],wrap=[True,True],lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),1.])
    program=decode((folder/'raw'/f'{pt}.bin').read_bytes())
    if program['geometry_mode']!=6 or (program['birth_transform'],program['render_transform'])!=(1,0):raise ValueError('Unsupported beam record/frame contract')
    return dict(mode=0,perspective='first_person' if '1st' in node['path_labels'] else 'third_person',
        node=node['index'],particle=tag,material=material,program=pt,program_sha256=program['source_sha256'],
        pixel_sha256=pair[0],vertex_sha256=pair[1],texture=ref,mask_mix=ps['cbuffer'][97][0],
        source_lifetime=program['defaults'][4][1],source_record_vec4s=6,
        expressions=expressions(program,register,component),
        source_binding=dict(width_cb=[0,target,component],uv_cb=[0,9],record_color=[3,'rgb'],record_mask=[4,'zw'],record_intensity=[5,'x']))

def build(root,slug,ledger,shared,output=None):
    root,ledger,shared=_project_path(Path(root)),_project_path(Path(ledger)),_project_path(Path(shared));proof=read(ledger)
    folder=ledger.parent/'entity_sources';materials={m['material']:m for m in read(folder/'materials/materials.json')}
    candidates=[x for x in proof['weapon_firing_ballistic_candidates'] if x['weapon']==slug and 'beam' in x['node']['path_labels']]
    if not candidates:raise ValueError('No weapon-owned named beam source chain')
    layers=[];omitted=[];sources={}
    for candidate in candidates:
        node=candidate['node'];owner=candidate['component'];ownerpath=_project_path(root/'source/raw'/f'{owner}.bin')
        raw=ownerpath.read_bytes();sources[owner]=dict(file=str(ownerpath),sha256=sha(raw))
        for field in node['particle_ref_fields']:
            if f"{u32(raw,field['particle_field']):08X}"!=field['particle']:raise ValueError('Beam typed reference changed')
        for tag in node['particles']:
            try:
                if 'prism' in node['path_labels']:raise ValueError('Original optional prism activation 9F03B41A has no recovered engine publisher; layer remains disabled')
                layer=compile_layer(folder,node,tag,materials,shared);layer['source_component']=owner
                layer['source_node_offset']=node['offset'];layer['source_group_path']=node['ancestor_indices'];layers.append(layer)
            except (ValueError,KeyError,FileNotFoundError,StopIteration) as e:
                omitted.append(dict(node=node['index'],particle=tag,path=node['path_labels'],reason=str(e)))
    result=dict(schema=1,source='weapon_owned_firing_beam',weapon=slug,
        units_per_metre=read(_project_path(root/'converted/first_person/rig.json'))['units_per_metre'],world_metres_per_source_metre=1,
        layers=layers,omitted=omitted,source_components=sources,packages_fingerprint=proof['packages_fingerprint'],
        refresh_timeout_seconds=.15,
        adapter={'refresh_timeout_seconds':'MC network grace, not a native lifetime',
          'geometry':RENDER_FRAME_ADAPTER['geometry'],
          'units':'Original VS transforms center positions with cb1 then adds normalized world-space side * widthCB, independently of weapon rig scale; one source world metre maps to one MC block',
          'attachment':RENDER_FRAME_ADAPTER['attachment'],
          'authority':RENDER_FRAME_ADAPTER['authority'],
          'axial_singularity':'Finite perpendicular world basis only when camera/ray cross product is zero; explicit MC geometry adapter',
          'longitudinal':'normalized MC position along span (source descriptor35); also supplied to descriptor38 whose native meaning is unresolved',
          'beam_length':'MC visual line length in source world metres; supplied to unresolved Generic3.y and descriptor51 where read by the original program',
          'uv_x':'MC cumulative source-space distance, not a recovered native descriptor29 producer',
          'age':'MC elapsed firing time modulo one second; per-layer native lifetime fields are retained and native birth/refresh scheduling is not recovered',
          'external_visibility':'Only the recorded source-family external_bindings may supply MC visibility=1 to an unwritten Generic3.w; the original provider is not recovered',
          'clock':'MC unpaused seconds modulo28800 for host scalar0/1',
          'aim':'MC actual ADS input for original D9C46BC4 iron_sights',
          'remaining_original_inputs':'Optional prism 9F03B41A engine publisher; beam descriptors29/38/51, Generic3.y and original birth/refresh scheduling remain unresolved MC adapters. This does not mean the admitted gun-body firing lifecycle or cooldown layer is unbound.',
          'scene':'neutral native exposure/atmosphere; MC hard depth, no native soft-depth reconstruction'},
        unknown_inputs={'E154A1E6':{'value':0,'native_semantics':'unresolved; explicit neutral MC adapter'},
                        'C99C4386':{'value':0,'native_semantics':'unresolved; explicit neutral MC adapter'}},
        native_emitter_complete=False,native_sequence_execution=False,partial_effect=True,visual_acceptance=False)
    if not layers:raise ValueError('No supported beam layers: '+str(omitted))
    output=_project_path(Path(output)) if output else _project_path(root/'converted/first_person/native'/f'{slug}_beam_effects.json')
    write(output,result);return result

def references(profile):
    result={}
    for layer in profile.get('layers',[]):
        for t in layer.get('textures') or [layer['texture']]:
            for r in (t,*t.get('mips',[])):result[r['texture']]=r
    return list(result.values())

def install(profile,shared,destinations):
    profile=_project_path(Path(profile));j=read(profile)
    for dest in destinations:
        target=_project_path(Path(dest))/'assets/destiny2_gunpack/native'/profile.name;target.parent.mkdir(parents=True,exist_ok=True)
        shutil.copy2(profile,target);install_references(references(j),_project_path(Path(shared)),_project_path(Path(dest)))

if __name__=='__main__':
    ap=argparse.ArgumentParser();ap.add_argument('--root',required=True);ap.add_argument('--slug',required=True)
    ap.add_argument('--ledger',required=True);ap.add_argument('--shared',required=True);ap.add_argument('--output')
    a=ap.parse_args();j=build(a.root,a.slug,a.ledger,a.shared,a.output);print({'layers':len(j['layers']),'omitted':len(j['omitted'])})
