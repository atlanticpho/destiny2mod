"""Source smoke curves/atlas and source casing geometry; explicit MC host physics.

Roles come from the weapon's shot sequence, algorithms from GPU fingerprints.
No weapon IDs or geometric templates choose these effects. Native emission
counts, collision, scene lighting and branch execution remain MC adapters.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from source_motion import read,write,sha,u32
from decode_action_selectors import fnv
from particle_curves import decode,Machine
from shared_textures import import_texture

SMOKE=('4c9ab8b00eacb9589c6293e22ef166831c0bfcc35200241a79cfa206fdee9922','f3c0c8ffaaedba084acbbff1e847068c8e5a3926c218a84f986803875b03f1d9')
DISTORTED_SMOKE=('3ffe7a71d068afc7ebdb4037685bf7467285e5bfe9212da50e5844602e95222e','60966f0602263e4fe2e8db20e23b972884b761e0c66460a47fb5eb7f7e77c1bc')
CASING_PIXELS={'edda82df2cbd69a2759d98b281392eb172b05b78fdc2cc637443ec26418f0423','fda8ac25b7dfb76bd3ce512df35a34d9f65394fff993dc9078386a37907ad47d'}
SEEDS=(123,456,789,1357,2468,31415,27182,65535)
# Explicit MC element-to-palette adapter. This is not a decoded native activity
# branch/attribute evaluator; API damage enums must not be passed through as-is.
DAMAGE_CHANNEL={1:0,2:2,3:1,4:3,6:5,7:6}

def smoke_bindings(pixel,distorted):
    """Resolve admitted shader inputs through material TFX, not sampler order."""
    widths={91:1,88:1,97:2,98:2,75:2,82:1,93:1,41:1,31:0,66:1,1:0,85:1,3:0,40:0,84:1,4:0,32:0,12:0}
    code=pixel['bytecode'];ops=[];at=0
    while at<len(code):
        op=code[at];at+=1
        if op not in widths or at+widths[op]>len(code):raise ValueError('Unsupported smoke material TFX')
        ops.append((op,code[at:at+widths[op]]));at+=widths[op]
    targets={}
    for i,(op,args) in enumerate(ops):
        if op==82:
            if args[0] in targets:raise ValueError('Repeated smoke constant target')
            targets[args[0]]=ops[i-1] if i else None
    colour,scale,offset,count=(10,119,120,123) if distorted else (11,110,111,114)
    op,args=targets[colour]
    if op!=75 or args[0]!=26:raise ValueError('Smoke colour not bound to Generic extern')
    register=args[1];headers=[]
    for target,expected,swizzle in ((scale,97,17),(offset,97,187),(count,98,0)):
        op,args=targets[target]
        if op!=expected or args[1]!=swizzle:raise ValueError('Unsupported smoke tile binding')
        headers.append(pixel['tile_inputs'][str(args[0])])
    return register,headers

def smoke_samples(program,aim,seed,damage_type,distorted=False,colour_register=None):
    m=Machine(program,{'D9C46BC4':aim,'49FCE899':damage_type},seed)
    for i in range(8):m.banks[5,i]=np.zeros(4)
    for i in range(7):m.banks[2,i]=np.zeros(4)
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<5:raise ValueError('Unsupported smoke lifetime')
    records=[]
    for age in np.linspace(0,.999,64):
        bank,index=program['descriptors'][0];m.banks[bank,index//4][index%4]=age;m.stage(4)
        p={i:m.banks[1,i] for i in (4,5,6)}
        dark=1-max(.001,p[5][3])**2.2
        register=colour_register if colour_register is not None else (1 if distorted else 2)
        color=m.banks[5,register][:3] if distorted else m.banks[5,register][:3]*max(0,dark/max(1e-5,dark))
        # Source VS v6.x radius, v6.w turn + v4.x angle. PS v7.y
        # mask gain, v7.z brightness, v6.z (= particle v5.z) atlas phase.
        row=[life*age,p[6][0],p[6][3]*6.282+p[4][0],*color,p[6][2],p[6][1],0,p[5][2]]
        # Distorted source PS: p5.y is noise strength, p5.w black level;
        # source VS passes p0.xyzw to the colour texture UV transform.
        if distorted:row.extend([p[5][1],p[5][3],*m.banks[1,0]])
        if not np.all(np.isfinite(row)) or not 0<=row[1]<5:raise ValueError('Invalid smoke samples')
        records.append([round(float(v),7) for v in row])
    return dict(lifetime=float(life),samples=records)

def build(root,slug,shared,item):
    root=_project_path(Path(root));folder=_project_path(root/'source/fire_effects');out=_project_path(root/'converted/first_person')
    report=read(_project_path(root/'converted/source_fire_effects.json'))
    manifest=folder/'materials/materials.json'
    materials={m['material']:m for m in read(manifest)} if manifest.exists() else {}
    models=read(folder/'particle_models/models.json') if (folder/'particle_models/models.json').exists() else []
    groups={n['index']:n for n in report['nodes'] if n['group']=='group'}
    geo=read(out/'geo_models/gun'/f'{slug}_geo.json')
    has_ejection=any(b['name']=='source_ejection' for g in geo['minecraft:geometry'] for b in g['bones'])
    smoke=[];casings=[];omitted=[]
    for node in report['nodes']:
        if node.get('name_hash') not in (fnv('smoke'),fnv('bullet_ejection')) or not node.get('particles'):continue
        try:
            from source_fire_effects import view_ancestry
            view,_=view_ancestry(node,groups)
            if view is None or node['start']!=0 or len(node['particles'])!=1:raise ValueError('Unsupported view/delay/multiple particles')
            tag=node['particles'][0];raw=(folder/'raw'/f'{tag}.bin').read_bytes();material=f'{u32(raw,24):08X}'
            mat=materials[material];pixel=mat['stages']['Pixel']
            pair=tuple(sha((folder/'materials'/f'{material}_{s}.bin').read_bytes()) for s in ('Pixel','Vertex'))
            base=dict(node=node['index'],particle=tag,material=material,view=view,pixel_sha256=pair[0],vertex_sha256=pair[1])
            if node['name_hash']==fnv('smoke'):
                if pair not in (SMOKE,DISTORTED_SMOKE):raise ValueError('Unsupported smoke GPU program')
                distorted=pair==DISTORTED_SMOKE
                textures={t['slot']:t for t in pixel['textures']}
                colour_register,(a,b,c)=smoke_bindings(pixel,distorted)
                if len({v['tag'] for v in (a,b,c)})!=1 or a['tag']!=textures[1]['tag'] or c['tile_count']<1:
                    raise ValueError('Unresolved source smoke atlas inputs')
                program_tag=f'{u32(raw,0):08X}';program=decode((folder/'raw'/f'{program_tag}.bin').read_bytes())
                extra=dict(smoke_mode=2,distortion=import_texture(textures[2]['file'],shared),distortion_srgb=textures[2]['srgb']) if distorted else dict(smoke_mode=1)
                smoke.append(dict(**base,**extra,smoke=True,texture=import_texture(textures[0]['file'],shared),
                    atlas=import_texture(textures[1]['file'],shared),texture_srgb=textures[0]['srgb'],mask_gamma=2.2,
                    tile_scale=a['scale_offset'][:2],tile_offset=b['scale_offset'][2:],tile_count=c['tile_count'],
                    program=program_tag,program_sha256=program['source_sha256'],
                    colour_generic_register=colour_register,
                    damage_type_input=DAMAGE_CHANNEL[item['element']],damage_type_mapping='explicit MC palette adapter; native attribute dispatch unresolved',
                    aim_steps=[[smoke_samples(program,aim,seed,DAMAGE_CHANNEL[item['element']],distorted,colour_register) for seed in SEEDS] for aim in np.linspace(0,1,11)]))
            else:
                if not has_ejection:
                    raise ValueError('Source casing retained in extraction; no decoded ejection mount, so casing emission is not installed')
                if pair[0] not in CASING_PIXELS:raise ValueError('Unsupported casing pixel program')
                matches=[m for m in models if m['particle']==tag]
                if len(matches)!=1:raise ValueError('Particle ModelContainer not exported uniquely')
                parts=[]
                for mesh in matches[0]['parts']:
                    positions=mesh['positions'];lookup={v:i for i,v in enumerate(mesh['vertex_indices'])}
                    indices=[[lookup[i] for i in tri] for tri in mesh['triangles']]
                    if not positions or len(positions)!=len(mesh['uv']) or len(positions)!=len(mesh['normals']):raise ValueError('Invalid casing mesh')
                    parts.append(dict(positions=positions,normals=mesh['normals'],uv=mesh['uv'],triangles=indices))
                tex=next(t for t in pixel['textures'] if t['slot']==0)
                casings.append(dict(**base,texture=import_texture(tex['file'],shared),model=matches[0]['model'],parts=parts))
        except (ValueError,KeyError,FileNotFoundError,StopIteration) as error:
            omitted.append(dict(node=node['index'],reason=str(error)))
    result=dict(schema=1,units_per_metre=read(out/'rig.json')['units_per_metre'],smoke=smoke,casings=casings,omitted=omitted,
        source_sequence=report['component'],native_emitter_complete=False,
        adapter='MC one puff/casing per confirmed shot; explicit element-to-palette channel adapter; source curves and tile headers; MC world light/depth after shader-pack resolve (SDR); smoke drift and casing gravity/collision are MC physics, not native emitter execution',
        physics=dict(smoke_forward_speed=.18,smoke_up_speed=.12,casing_lifetime=2,casing_speed=1.5,casing_up_speed=.7,gravity=9.81))
    write(out/'native'/f'{slug}_world_effects.json',result);write(_project_path(root/'converted/source_world_effects.json'),result)
    return result
