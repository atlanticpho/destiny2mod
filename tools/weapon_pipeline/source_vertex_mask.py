"""Native colour-selected mask: admit only the proven all-red source surface.

The G/B source branches remain decoded evidence, but their products are exactly
zero on these source vertices. The live red-mask actor input is never frozen.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
from pathlib import Path
from source_motion import read, sha
from reticle_material import decode, vector, prune_vector_lanes
from source_material_inputs import compile_outputs
from source_gear_pattern import mask_sampler, body_view_adapter
from source_vertex_deform import map_mesh

PIXEL='db355f8e293b76929ff4194271d01944a3d8063eda78e7927bce0bf406c73231'
VERTEX='138b3da49e7a2edfd002eec8b48dd68690467d4c6d8e8d7171dbb69aecabd0f3'

def require_current_direction(root, actor):
    from source_render_globals import package_identity
    current=package_identity(read(_project_path(Path(root)/'source/catalog.json'))['game'])
    evidence=actor.get('current_positive_dependency_revalidation')
    if not evidence or evidence.get('current_package_fingerprint')!=current['packages_fingerprint']:
        raise ValueError('Missing or stale current positive actor direction evidence')
    report=_project_path(Path(evidence['report']))
    if not report.is_absolute():report=_project_path(Path(root)/report)
    if sha(report.read_bytes())!=evidence['report_sha256']:
        raise ValueError('Current actor direction receipt changed')
    recorded=read(report)
    recorded_fingerprint=recorded.get('current_package_fingerprint',recorded.get('current_package_identity',{}).get('packages_fingerprint'))
    if recorded_fingerprint!=current['packages_fingerprint']:
        raise ValueError('Current actor direction receipt package differs')
    declared={(r['tag'],r['sha256'])for r in recorded['dependencies']}
    if declared!={(r['tag'],r['sha256'])for r in evidence['dependencies']}:
        raise ValueError('Current actor direction receipt dependency set differs')
    for row in evidence['dependencies']:
        path=_project_path(Path(row['path'])) if 'path'in row else report.parent/'raw'/(row['tag']+'.bin')
        if sha(path.read_bytes())!=row['sha256']:
            raise ValueError('Current actor direction dependency changed '+row['tag'])

def selected_direction(root, entity):
    from source_material_object_scope import source_objects
    from source_bow_actor_direction import discover
    objects,selection=source_objects(root)
    owners=[g for g in objects if g['kind']=='entity' and g['owner']==entity and '50BC8D0A' in g['channels']]
    if len(owners)!=1:raise ValueError('Unique selected-art direction consumer required')
    owner=owners[0];actor=discover(root,[owner])
    if not actor:raise ValueError('Current typed actor direction binder is missing')
    require_current_direction(root,actor)
    leaf=owner['channels']['50BC8D0A']
    if leaf['status']!='engine_leaf':raise ValueError('Changed selected-art direction leaf')
    return dict(component=owner['component'],sha256=owner['sha256'],channels=[leaf],actor_direction=actor,
        adapter=dict(clock_hz=60,latest_native_execution_verified=False,
            actor_direction='MC current owner view; original typed getter and selected-art parent edge; native live parent selection remains host-owned'))

def build(material, folder, part, bones, geo, scale, uv, mask, direction):
    tag=material['material'];folder=_project_path(Path(folder))
    if sha((folder/f'{tag}_Pixel.bin').read_bytes())!=PIXEL or sha((folder/f'{tag}_Vertex.bin').read_bytes())!=VERTEX:
        raise ValueError('Unverified colour-selected mask program pair')
    colours=part.get('colours',[])
    if len(colours)!=len(part['positions']) or not colours or any(c!=[1.,0.,0.,1.] for c in colours):
        raise ValueError('Only exact all-red source colour selectors admit branch elimination')
    mapped={b['name']:map_mesh(part,b,scale,uv) for b in geo['bones'] if b['name'] in bones}
    if set(mapped)!=set(bones) or any(c!=[1.,0.,0.,1.] for m in mapped.values() for c in m['colours']):
        raise ValueError('Preserved geometry source selector mapping differs')
    blend=material['render_states']
    expected=dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15)
    if not blend['blend_enabled'] or any(blend['blend']['BlendDesc'][0][k]!=v for k,v in expected.items()):
        raise ValueError('Unverified native premultiplied alpha-zero blend')
    vs=material['stages']['Vertex']
    if vs['cbuffer'] or vs['bytecode']:raise ValueError('Changed native colour passthrough VS')
    ps=material['stages']['Pixel'];cb=[vector(v) for v in ps['cbuffer']]
    vm=decode(dict(ps,tfx_bytecode=ps['bytecode']))
    if len(cb)!=19 or vm['status']!='decoded':raise ValueError('Changed source mask constants')
    if direction.get('actor_direction',{}).get('channel')!='50BC8D0A' or [c['hash']for c in direction['channels']]!=['50BC8D0A']:
        raise ValueError('Exact selected-art direction profile required')
    wrap,lod,sampler=mask_sampler(ps,vm,3,mask)
    if sampler['descriptor']['filter']!=21:raise ValueError('Source mask trilinear filter required')
    # Compile only live red-branch registers. G/B registers stay in proof and
    # are not evaluated into made-up inputs. Frame 8 retains the already
    # declared neutral MC exposure-context adapter; it is not a new producer.
    pruned=copy.deepcopy(vm);pruned['outputs']={k:v for k,v in vm['outputs'].items() if k in ('7','11','17')}
    curves,times,objects,neutral=compile_outputs(pruned,cb)
    expression=prune_vector_lanes(vm['outputs']['11']['expression'])
    curves.pop('11',None);objects['11']=expression
    neutral=[n for n in neutral if n.get('key')!='50BC8D0A']
    if neutral:raise ValueError('Unbound live source mask input')
    layer=dict(program='d2_lens_gear_pattern_v1',gear_variant=57,material=tag,bones=bones,uv_transform=uv,
        cbuffer=cb+[[0.]*4 for _ in range(51-len(cb))],ads_gain=[1.]*1001,dynamic_constants=curves,
        time_constants=times,object_constants=objects,mask=mask,mask_srgb=True,mask_lod=lod,pattern_wrap=wrap,
        tangent=[1.,0.,0.,1.],faces=[],cube_srgb=False)
    proof=dict(material=tag,pixel_sha256=PIXEL,vertex_sha256=VERTEX,variant=57,tfx=vm,
        source_selector=dict(vertices=len(colours),mapped_vertices=sum(len(m['colours'])for m in mapped.values()),
            value=[1,0,0,1],dead_branches='G threshold and B numerical glyph are multiplied by exact zero; no unknown value assigned'),
        samplers=dict(mask=sampler),runtime_object_graph=direction,
        adapter=dict(exposure=1,atmosphere=1,screen_visibility=1,frame8=0,neutral_object_inputs=[],
            frame8_boundary='Existing MC frame-context adapter; native exposure-context publication is not restored'),native_runtime_complete=False)
    return layer,proof

def compile_layer(root,chart,material,folder,shared,bones,uv,reference,geo):
    if sha((_project_path(Path(folder))/f"{material['material']}_Pixel.bin").read_bytes())!=PIXEL:return None
    root=_project_path(Path(root));parts=read(_project_path(root/'source/models'/f"{chart['entity']}.json"))
    parts=parts if isinstance(parts,list) else [parts]
    part=next(p for p in parts if p['index']==chart['part']['index'])
    textures={i['slot']:i['resource']for i in reference.get('inputs',[])if i['stage']=='Pixel'}
    if 4 not in textures or textures[4]['dimension']!='D2' or not textures[4]['srgb']:
        raise ValueError('Complete current red-mask source texture required')
    layer,proof=build(material,folder,part,bones,geo,read(_project_path(root/'converted/first_person/rig.json'))['units_per_metre'],
        uv,textures[4]['image'],selected_direction(root,chart['entity']))
    bone=next(b for b in geo['bones']if b['name']in bones)
    body=body_view_adapter(root,chart,dict(render_stage=chart['part']['render_stage'],source_part=bone.get('source_part',{})),layer)
    if body:layer['body_views']=True;proof['body_view_adapter']=body
    return layer,proof

def merge_bound_graph(existing,proofs):
    result=existing
    for proof in proofs:
        graph=proof.get('runtime_object_graph')
        if not graph:continue
        if result is not None and result!=graph:raise ValueError('Competing material graph requires an explicit multi-owner runtime scope')
        result=graph
    return result

def compile_runtime(root,layers,proofs):
    # A fully admitted special-layer binding owns its live-register closure.
    # Do not feed its complete original proof VM back to the generic binder:
    # dead source branches can belong to another object and are not consumers.
    from source_object_channels import compile_runtime as compile_generic
    prebound={p['material']for p in proofs if p.get('runtime_object_graph')or p.get('material_parameters_prebound')}
    graph,gaps=compile_generic(root,[l for l in layers if l['material']not in prebound],
        [p for p in proofs if p['material']not in prebound])
    return merge_bound_graph(graph,proofs),gaps
