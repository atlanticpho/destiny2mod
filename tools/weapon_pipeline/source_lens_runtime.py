"""Compile bytecode-identified lens materials, never weapon-ID templates.

Source math and MC engine inputs are reported separately. Unknown GPU programs
remain gaps, even when all their images were extracted successfully.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
from source_motion import read,write,sha
from reticle_material import decode,evaluate,vector
from source_lens_assets import FACES
from shared_textures import import_texture
from PIL import Image
import numpy as np

PIXEL='ef99052e93204c5ca07dbb80ecfa6470f5426a72a2d7958fffab2e449b71f6ca'
VERTEX='22a6592c3d9bfc96ef6f2aa19a0aa148fe1a77e46429bf1bf79410baa06e3198'
GEAR_PIXEL='101684cf7d697d92958ac4d8ddfaeeacb54f7adfeee975c42de38b84724aaf0c'
GEAR_VERTEX='751225b24009dbd19cdc791645afb78130ea227acbe222ec5137e2beed021942'
ADAPTER=dict(frame_1_8=0,frame_1_8_semantics='unresolved native field; explicit neutral MC value, not time',
             exposure=1,fog_visibility='MC first-person depth test; native atmosphere inputs omitted',
             cube_mips='original per-level mip chain where source metadata exists; legacy exports retain level zero',cube_space='MC world vector (-z,x,y) to Destiny axes',
             output='linear premultiplied source RGB into RGBA16F pass; encoded SDR scene transfer, native exposure and final tone map not reproduced')

def source_uv_transform(plan, chart):
    """Invert chart packing, including independent X/Y downsampling.

    Mesh UVs and crop Y are bottom-origin; the source shader samples top-origin
    UVs. Texture resolution must not change the shape or size of a lens effect.
    """
    x,y,w,h=chart['rect'];cx,cy,cw,ch=chart['crop'];pw,ph=chart['plate_size']
    values=np.asarray([plan['width'],plan['height'],x,y,w,h,cx,cy,cw,ch,pw,ph],float)
    if not np.all(np.isfinite(values)) or min(plan['width'],plan['height'],w,h,cw,ch,pw,ph)<=0:
        raise ValueError('Invalid lens chart dimensions')
    sx=cw/w;sy=ch/h
    return [plan['width']*sx/pw, -plan['height']*sy/ph,
            (cx-x*sx)/pw, 1-(cy+ch)/ph+(plan['height']-y)*sy/ph]


def refresh_object_binding_metadata(layers,proof,gaps,object_graph):
    """Describe current expressions; do not leave an initial neutral gap live.

    Only inputs actually consumed by installed expressions and supplied by the
    admitted object graph may be removed from the unresolved metadata. This
    changes no material constants, expressions, mesh or provider admission.
    """
    if not object_graph:return []
    graph_keys={c['hash'] for c in object_graph['channels']}
    def inputs(node):
        keys={node['key']} if node.get('op')=='input' and node.get('kind')=='object_channel' else set()
        for child in node.get('args',[]):keys|=inputs(child)
        if 'arg' in node:keys|=inputs(node['arg'])
        return keys
    bindings=[];by_material={p['material']:p for p in proof}
    for layer in layers:
        used=set().union(*(inputs(n) for kind in ('object_constants','time_constants') for n in layer.get(kind,{}).values()))
        bound=used&graph_keys
        if not bound:continue
        evidence=by_material[layer['material']];adapter=evidence.setdefault('adapter',{})
        neutral=adapter.get('neutral_object_inputs',[])
        adapter['neutral_object_inputs']=[n for n in neutral if n.get('key') not in bound]
        evidence['runtime_object_adapter']=object_graph['adapter']
        evidence['runtime_bound_object_inputs']=sorted(set(evidence.get('runtime_bound_object_inputs',[]))|bound)
        bindings.append(dict(material=layer['material'],channels=sorted(bound),
            weapon_firing=object_graph['adapter']['weapon_firing'] if '59E4FF8D' in bound else None))
    kept=[]
    for gap in gaps:
        if 'neutral' in gap.get('reason','') and isinstance(gap.get('inputs'),list) and all(isinstance(n,dict) for n in gap['inputs']):
            bound=set(by_material.get(gap.get('material'),{}).get('runtime_bound_object_inputs',[]))
            gap['inputs']=[n for n in gap['inputs'] if n.get('key') not in bound]
            if not gap['inputs']:continue
        kept.append(gap)
    gaps[:]=kept
    return bindings

def build(root,slug,output_directory=None):
    root=_project_path(Path(root));assets=read(_project_path(root/'converted/source_lens_assets.json')) if (_project_path(root/'converted/source_lens_assets.json')).exists() else {}
    out=_project_path(Path(output_directory)) if output_directory else _project_path(root/'converted/first_person')
    folder=_project_path(root/'source/lens_effects/materials')
    rows=read(folder/'materials.json') if (folder/'materials.json').exists() else []
    if isinstance(rows,dict):rows=[rows]
    materials={m['material']:m for m in rows}
    plan=read(_project_path(root/'converted/material_plan.json'))
    geo=read(out/'geo_models/gun'/f'{slug}_geo.json')['minecraft:geometry'][0]
    layers=[];distortions=[];gaps=[];proof=[]
    refs={s['material']:s for s in assets.get('surfaces',[])}
    from source_art_regions import selected_charts
    for chart in selected_charts(root,plan['charts']):
        if chart['part']['render_stage']=='Distortion':
            from source_lens_distortion import compile_layer
            tag=chart['part']['material']
            try:
                prefix=f"mesh_{chart['entity'].lower()}_{chart['part']['index']}_"
                bones=[b['name'] for b in geo['bones'] if b['name'].startswith(prefix) and b.get('poly_mesh')]
                scale=read(out/'rig.json')['units_per_metre']
                distortions.append(compile_layer(materials[tag],folder,bones,scale))
            except (KeyError,ValueError,FileNotFoundError) as e:
                gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],reason=str(e)))
            continue
        tag=chart['part']['material']
        from source_gear_pattern import OPAQUE_PROGRAMS
        if chart['part']['render_stage']!='Transparents':
            p=folder/f'{tag}_Pixel.bin'
            if not p.exists() or sha(p.read_bytes()) not in OPAQUE_PROGRAMS:continue
        try:
            m=materials[tag]
            from source_emissive_mask import compile_layer as compile_emissive
            prefix=f"mesh_{chart['entity'].lower()}_{chart['part']['index']}_"
            bones=[b['name'] for b in geo['bones'] if b['name'].startswith(prefix) and b.get('poly_mesh')]
            from source_current_forward import compile_layer as compile_current
            current=compile_current(root,chart,m,folder,assets.get('shared_root'),bones,source_uv_transform(plan,chart),refs.get(tag,{}),geo,read(out/'rig.json'))
            if current:
                layer,evidence=current;layers.append(layer);proof.append(evidence)
                if evidence['adapter']['neutral_object_inputs']:
                    gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],reason='Original current PS active; MC scene and unresolved object inputs are explicit adapters',inputs=evidence['adapter']['neutral_object_inputs']))
                continue
            from source_divinity_cooldown import compile_layer as compile_cooldown
            cooldown=compile_cooldown(root,chart,m,folder,assets.get('shared_root'),bones,source_uv_transform(plan,chart),refs.get(tag,{}),geo)
            if cooldown:
                layer,evidence=cooldown;layers.append(layer);proof.append(evidence)
                continue
            from source_trinity_transparents import compile_layer as compile_pulse
            from source_trinity_gear import compile_layer as compile_trinity
            trinity=compile_pulse(root,chart,m,folder,assets.get('shared_root'),bones,source_uv_transform(plan,chart),refs.get(tag,{}),geo) or compile_trinity(root,chart,m,folder,assets.get('shared_root'),bones,source_uv_transform(plan,chart),refs.get(tag,{}),geo)
            if trinity:
                layer,evidence=trinity;layers.append(layer);proof.append(evidence)
                neutral=evidence.get('adapter',{}).get('neutral_object_inputs',[])
                if neutral:gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],reason='Original transparent program active; unknown source inputs remain explicit neutral adapters',inputs=neutral))
                if evidence.get('source_vs_deformation',{}).get('remaining'):
                    reason=('Original six-constant G/B vertex execution active; remaining native producer is explicitly neutral'
                        if evidence['source_vs_deformation'].get('runtime_enabled') else
                        'Original six-constant G/B vertex program retained at proven neutral identity; dynamic provider unresolved')
                    gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],reason=reason,inputs=evidence['source_vs_deformation']['remaining']))
                if evidence.get('gpu_acceptance',{}).get('quantified_cross_api_anisotropic_sampling_difference'):
                    gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],reason='Original ANISO4 sampling descriptors preserved; quantified cropped-footprint D3D/GL filtering difference remains; full texture sweep not passed'))
                continue
            from source_gear_pattern import compile_layer as compile_pattern
            pattern=compile_pattern(root,chart,m,folder,assets.get('shared_root'),bones,source_uv_transform(plan,chart),refs.get(tag,{}),geo,rig_override=read(out/'rig.json'))
            if pattern:
                layer,evidence=pattern;layers.append(layer);proof.append(evidence)
                neutral=evidence.get('adapter',{}).get('neutral_object_inputs',[])
                if neutral:gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],
                    reason='Source shader active; unresolved native object inputs use explicit neutral engine adapters',inputs=neutral))
                continue
            from source_vertex_mask import compile_layer as compile_vertex_mask
            vertex_mask=compile_vertex_mask(root,chart,m,folder,assets.get('shared_root'),bones,source_uv_transform(plan,chart),refs.get(tag,{}),geo)
            if vertex_mask:
                layer,evidence=vertex_mask;layers.append(layer);proof.append(evidence);continue
            from source_simple_optics import compile_layer as compile_simple
            simple=compile_simple(root,chart,m,folder,assets.get('shared_root'),bones,source_uv_transform(plan,chart),refs.get(tag,{}),geo)
            if simple:
                layer,evidence=simple;layers.append(layer);proof.append(evidence)
                if evidence['adapter']['neutral_object_inputs']:
                    gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],reason='Source simple optical program active with unresolved inputs explicitly neutral',inputs=evidence['adapter']['neutral_object_inputs']))
                continue
            from source_bow_forward import compile_layer as compile_bow
            bow=compile_bow(root,chart,m,folder,assets.get('shared_root'),bones,source_uv_transform(plan,chart),refs.get(tag,{}),geo)
            if bow:
                layer,evidence=bow;layers.append(layer);proof.append(evidence)
                if evidence['adapter']['neutral_object_inputs']:
                    gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],reason='Source bow forward program active with unresolved inputs explicitly neutral',inputs=evidence['adapter']['neutral_object_inputs']))
                continue
            emissive=compile_emissive(root,chart,m,folder,assets.get('shared_root'),bones,source_uv_transform(plan,chart),geo)
            if emissive:
                layer,evidence=emissive;layers.append(layer);proof.append(evidence)
                gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],
                      reason='Forward mask rendered; source vertex program active with explicit neutral engine inputs' if layer.get('vertex_deformation') else 'Forward mask rendered; neutral object inputs and source vertex-buffer displacement remain MC adapters'))
                continue
            from source_flow_material import compile_layer as compile_flow
            flow=compile_flow(root,chart,m,folder,assets.get('shared_root'),bones,source_uv_transform(plan,chart))
            if flow:
                layer,evidence=flow;layers.append(layer);proof.append(evidence)
                gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],
                    reason='Source flow math active; native frame epoch, boost channel, HDR and fog remain explicit MC adapters'))
                continue
            from source_body_material import compile_layer as compile_body
            body=compile_body(root,chart,m,folder,assets.get('shared_root'),bones,source_uv_transform(plan,chart))
            if body:
                layer,evidence=body;layers.append(layer);proof.append(evidence)
                gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],
                    reason='Source body program active; original object-channel drivers unresolved, explicit neutral inputs used'))
                continue
            pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes());vertex=sha((folder/f'{tag}_Vertex.bin').read_bytes())
            gear=pixel==GEAR_PIXEL and vertex==GEAR_VERTEX
            if not gear and (pixel!=PIXEL or vertex!=VERTEX):
                raise ValueError('Unimplemented GPU program; source texture availability alone is insufficient')
            state=m['render_states'];blend=state['blend']['BlendDesc'][0]
            if not state['blend_enabled'] or any(blend[k]!=v for k,v in dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15).items()):
                raise ValueError('Unverified blend state')
            stage=dict(m['stages']['Pixel']);stage['tfx_bytecode']=stage['bytecode']
            vm=decode(stage)
            if vm['status']!='decoded':raise ValueError(vm.get('reason','TFX decode failed'))
            expected={'6','8','13','14','15','23'} if gear else {'7','32','33','50'}
            if set(vm['outputs'])!=expected:raise ValueError('Unverified dynamic parameter layout')
            texture={i['slot']:i['resource'] for i in refs[tag]['inputs'] if i['stage']=='Pixel'}
            extra={};dynamic={}
            if gear:
                entity=chart['entity'];shared=assets['shared_root']
                paths={name:_project_path(root/'source/textures'/f'{entity}_{name}.png') for name in ('albedo','normal','gstack')}
                # Source PS selects detail normal only when gstack.a >= 40/255.
                # Prove the branch dead over the entire texture, including the
                # filtering footprint. Do not silently ignore dyed variants.
                with Image.open(paths['gstack']) as im:
                    needs_detail=bool(np.asarray(im.convert('RGBA'))[:,:,3].max()>=40)
                normal_path=paths['normal']
                if needs_detail:
                    from source_gear_forward import bake
                    # The original PS applies dyes to the tangent normal only,
                    # not to its RGB optical channel masks. Preserve raw RGB.
                    _,normal_path=bake(root,chart,normal_decode=stage['cbuffer'][4][:2])
                raw=read(_project_path(root/'source/models'/f'{entity}.json'));raw=raw if isinstance(raw,list) else [raw]
                part=next(p for p in raw if p['index']==chart['part']['index'])
                tangents=np.asarray(part.get('tangents',[]),dtype=float)
                if tangents.shape!=(len(part['positions']),4):
                    raise ValueError('Gear lens source tangent stream missing')
                t=tangents[0]
                if abs(np.linalg.norm(t[:3])-1)>.02 or abs(abs(t[3])-1)>1e-5:raise ValueError('Invalid source tangent basis')
                extra=dict(normal=import_texture(normal_path,shared),gstack=import_texture(paths['gstack'],shared),
                           tangent=[t[1],-t[2],-t[0],t[3]],detail_normal_proven_disabled=not needs_detail,
                           source_factory_detail_normal_baked=needs_detail)
                if not np.allclose(tangents,t,atol=1e-5):
                    from source_vertex_deform import map_mesh
                    from convert import split_tiled_uv,rigid_bones
                    rig=read(out/'rig.json')
                    stream=split_tiled_uv(dict(part,colours=part['tangents']),rigid_bones(part,{b['index'] for b in rig['source']}))
                    extra['tangents']={}
                    for bone in geo['bones']:
                        if bone['name'] not in bones:continue
                        values=map_mesh(stream,bone,rig['units_per_metre'],source_uv_transform(plan,chart))['colours']
                        extra['tangents'][bone['name']]=[[v[1],-v[2],-v[0],v[3]] for v in values]
                    if set(extra['tangents'])!=set(bones):raise ValueError('Missing source lens tangent mapping')
                mask=dict(dimension='D2',image=import_texture(paths['albedo'],shared),srgb=True);cube=texture[26]
                for key in ('6','8','14','15','23'):
                    dynamic[key]=[evaluate(vm['outputs'][key]['expression'],{'79FD498A':[i/1000]*4,'1:8:float':ADAPTER['frame_1_8']}) for i in range(1001)]
            else:mask=texture[4];cube=texture[5]
            if mask['dimension']!='D2' or cube['dimension']!='CUBE':raise ValueError('Texture dimension mismatch')
            cb=[vector(v) for v in stage['cbuffer']]
            if gear and needs_detail:cb[4][:2]=[2.,-1.]
            if len(cb)!=(26 if gear else 51):raise ValueError('Parameter buffer length mismatch')
            # Evaluate the decoded ADS curve with an explicit MC external input.
            # Global25 only controls native fog distance, omitted by this adapter.
            gains=[1.]*1001 if gear else [evaluate(vm['outputs']['50']['expression'],{'79FD498A':[i/1000]*4,'1:8:float':ADAPTER['frame_1_8']})[0] for i in range(1001)]
            prefix=f"mesh_{chart['entity'].lower()}_{chart['part']['index']}_"
            bones=[b['name'] for b in geo['bones'] if b['name'].startswith(prefix) and b.get('poly_mesh')]
            if not bones:raise ValueError('Material has no runtime mesh binding')
            uv=source_uv_transform(plan,chart)
            layers.append(dict(program='d2_lens_gear_cube_v1' if gear else 'd2_lens_radial_cube_v1',material=tag,bones=bones,uv_transform=uv,
                cbuffer=cb,ads_gain=gains,mask=mask['image'],mask_srgb=mask['srgb'],
                faces=[cube['faces'][f] for f in FACES],cube_srgb=cube['srgb'],dynamic_constants=dynamic,**extra))
            proof.append(dict(material=tag,pixel_sha256=pixel,vertex_sha256=vertex,tfx=vm,adapter=ADAPTER,
                              gear_ambient='cb8[7].rgb = MC neutral (1,1,1)' if gear else None))
        except (KeyError,ValueError,FileNotFoundError,ArithmeticError) as e:
            gaps.append(dict(material=tag,entity=chart['entity'],part=chart['part']['index'],reason=str(e)))
    from source_optic_anchor import attach
    try:optical_alignment=attach(root,geo,layers)
    except (KeyError,ValueError,FileNotFoundError) as e:
        optical_alignment=[]
        gaps.append(dict(stage='optical_alignment',reason=str(e)))
    from source_vertex_mask import compile_runtime
    object_graph,object_gaps=compile_runtime(root,layers,proof)
    gaps.extend(object_gaps)
    active_objects={l['material'] for l in layers if l.get('object_constants') and l['program']!='d2_lens_gear_pattern_v1'} if object_graph else set()
    for p in proof:
        if p['material'] in active_objects:
            p['runtime_object_adapter']=object_graph['adapter']
            p['adapter'].pop('neutral_object_inputs',None)
            p['unresolved_object_channels']=[]
            p.pop('unresolved_object_program',None)
    for gap in gaps:
        if gap.get('material') in active_objects and gap.get('reason','').startswith(('Source body program active;','Source flow math active;')):
            gap['reason']='Source object graph/rates active via SK2999 compatibility math and MC shot/clock adapters; latest native timing and HDR/fog parity unverified'
    object_bindings=refresh_object_binding_metadata(layers,proof,gaps,object_graph)
    # These original G-buffer charts already belong to the selected held mesh.
    # Their ordinary atlas cells are removed by source_surface_routes; retain
    # the same opaque material in world view, without enabling optical layers.
    held_proof=[]
    for layer in layers:
        if not layer.get('source_opaque'):continue
        members=[b for b in geo['bones'] if b['name'] in layer['bones']]
        if not members or any(not b.get('source_part') or b['source_part'].get('stage')!='GenerateGbuffer' for b in members):
            raise ValueError('Opaque held material lacks original G-buffer part identity')
        layer['held_world']=True
        held_proof.append(dict(material=layer['material'],bones=[dict(bone=b['name'],source_part=b['source_part']) for b in members],
            selection='Same selected source mesh in MC held view; no additional local first-person flag filter',
            visibility_evidence='SK2999 1226B20 / 1188A20; latest part fields',
            native_latest_world_visibility_bitmap_verified=False))
    adapter=dict(ADAPTER,material_object_inputs=object_bindings)
    result=dict(schema=1,layers=layers,distortions=distortions,object_graph=object_graph,gaps=gaps,adapter=adapter,proof=proof,optical_alignment=optical_alignment,
                partial_runtime_ready=bool(layers),native_runtime_complete=False,held_material_proof=held_proof)
    write(_project_path(root/'converted/source_lens_runtime.json'),result)
    write(out/'native'/f'{slug}_lens.json',dict(schema=1,layers=layers,distortions=distortions,object_graph=object_graph,adapter=adapter))
    return result
