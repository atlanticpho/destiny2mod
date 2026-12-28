"""Preserve all owned Solar raster outputs/scene inputs in an unregistered port.

No branch deletion, target0-only lowering, opacity/fog substitution, generated
texture/mip, shader compiler, VM, GL or MC execution is permitted here.
"""
from __future__ import annotations
import argparse,re,struct
from pathlib import Path
from collections import Counter
import export_solar_grenade_full_geometry_sources as geometry
from export_solar_batch_materials import translate,make_stage
from export_solar_mc_adapters import live_outputs,dependencies
from stage_solar_grenade_light_compute import source_tfx
import solar_tfx_bindings as tfx

base=geometry.base
SOURCES=[Path('E:/A2')/name for name in (
 'solar_element_materials_20261013_run2','solar_grenade_a7bd_materials_20261013_run1',
 'solar_grenade_field_materials_20261013_run1','solar_seven_grenade_materials_20261013_run1',
 'solar_grenade_all_model_materials_20261013_run2')]
GLOBALS=Path('E:/A2/solar_grenade_render_globals_20261013_run1')
MODELS={'80D8A447','80C308C5','80C308CA','80C33394','80C3339A'}
VOLUME=Path('E:/A2/solar_grenade_light_volume_20261013_run1')


def copy(source,target):
    value=base.raw(source);geometry.write_bytes(target,value)
    assert base.ref(source)['sha256']==base.ref(target)['sha256']
    return dict(original=base.ref(source),staged=base.ref(target))


def state_selection(raw):
    # Original four independent byte selectors. An unset high bit inherits the
    # pass state; it is neither blend disabled nor a license to invent a state.
    return {name:dict(selected=bool((raw>>(8*i))&0x80),
            index=((raw>>(8*i))&0x7f) if (raw>>(8*i))&0x80 else None,
            inherited_from_original_pass=not bool((raw>>(8*i))&0x80))
            for i,name in enumerate(('blend','depth_stencil','rasterizer','depth_bias'))}


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--extra-source',type=Path,action='append',default=[])
    parser.add_argument('--volume-source',type=Path,action='append',default=[])
    parser.add_argument('--recursive-particles',type=Path)
    parser.add_argument('--material-tags',type=Path)
    args=parser.parse_args()
    if args.out.exists():raise FileExistsError('Fresh original complete-raster staging required')
    args.out.mkdir(parents=True)
    asset=args.out/'assets/destiny2mod/native_skills/vfx/solar_grenade_full_raster'
    asset.mkdir(parents=True)
    inventory=base.read(geometry.FULL/'known_full_particle_CPU_inventory.json')
    if args.recursive_particles:
        source=base.read(args.recursive_particles)
        inventory=dict(rows=[dict(particle=r['particle'],material=r['source_slots']['24']) for r in source['rows']])
    needed={r['material'] for r in inventory['rows']}|MODELS
    selected=set(base.raw(args.material_tags).decode().split()) if args.material_tags else None
    candidates={}
    sources=SOURCES+args.extra_source
    for source in sources:
        freeze=base.read(source/'source_freeze_materials.json')
        assert freeze['before_after_frozen'] and freeze['source_version']==base.cpu.SOURCE_VERSION
        for row in base.read(source/'materials/materials.json'):
            tag=row['material']
            if tag in needed or (source in args.extra_source and (selected is None or tag in selected)):
                candidates.setdefault(tag,(row,source))
    assert needed<=candidates.keys(),sorted(needed-candidates.keys())
    globals=base.read(GLOBALS/'render_globals.json')
    assert base.read(GLOBALS/'source_freeze_render_globals.json')['before_after_frozen']
    scopes={s['name']:s for s in globals['scopes']}
    assert scopes['transparent']['tag']=='80C0CFBE'
    scope_contracts={}
    for name in ('frame','view','skinning','rigid_model','transparent','transparent_advanced',
                 'particle_transforms','particle_location_metadata'):
        s=scopes[name]
        scope_contracts[name]=dict(tag=s['tag'],stages={stage:dict(source=r,TFX=tfx.decode(r))
            for stage,r in s['stages'].items()},native_dynamic_producers_closed=False)
    transparent=tfx.decode(scopes['transparent']['stages']['Pixel'])
    bindings={b['encoded_target']&31:b['expression'] for b in transparent['bindings'] if b['kind']=='texture'}
    assert {k:(v['extern'],v['index']) for k,v in bindings.items()}=={
        10:(3,15),**{i+11:(40,i) for i in range(13)}}
    # Exact source scope values, without treating sampled float4 inputs as a
    # single-channel depth buffer or filling absent lanes with0/1.
    base.save(asset/'original_shared_scopes.json',dict(rows=scope_contracts,
        source=base.ref(GLOBALS/'render_globals.json'),source_freeze=base.ref(GLOBALS/'source_freeze_render_globals.json'),
        PS_texture_sources={str(k):v for k,v in bindings.items()},source_only=True,runtime_admitted=False))
    texture_cache={};materials=[];target_histogram=Counter();scene_inputs=Counter()
    volumes={}
    for folder in [VOLUME]+args.volume_source:
        proof=base.read(folder/'receipt.json')
        assert proof['passed']and proof['before_after_source_lock_verified']
        volumes[proof['texture_tag']]=folder
    for tag,(m,source) in sorted(candidates.items()):
        stages={}
        for name,r in m['stages'].items():
            hlsl=source/'materials'/f'{tag}_{name}.hlsl'
            dxbc=source/'materials'/f'{tag}_{name}.bin'
            code,abi=translate(base.raw(hlsl).decode(),name)
            ast=source_tfx(r)
            reads,dynamic=geometry.source_cb_reads(code,abi)
            outputs,required=live_outputs(dict(r,stage_name=name),ast,reads)
            def preserve_transform_inputs(node):
                if not isinstance(node,dict):return
                if node.get('op')=='transform_vec4':
                    matrix,vector=node['args'];required[tfx.input_key(matrix)]=list(range(16))
                    req={};dependencies(vector,list(range(4)),req)
                    for key,lanes in req.items():required[key]=sorted(set(required.get(key,[]))|lanes)
                for value in node.values():
                    if isinstance(value,dict):preserve_transform_inputs(value)
                    elif isinstance(value,list):
                        for child in value:preserve_transform_inputs(child)
            for output in outputs:preserve_transform_inputs(output)
            translated=asset/'shaders'/f'{tag}_{name}_body.glsl'
            geometry.write_bytes(translated,code.encode())
            wrapped=asset/'shaders'/f'{tag}_{name}_unadmitted.glsl'
            geometry.write_bytes(wrapped,make_stage(code,abi,name).encode())
            expected=[x['semantic'] for x in abi['signature'] if x['output']]
            targets=[int(re.search(r'\d+$',v)[0]) for v in expected if v.startswith('SV_TARGET')]
            if name=='Pixel':target_histogram[str(targets)]+=1
            owned_slots={f"t{x['slot']}":x for x in r.get('textures',[])}
            shader_inputs=[]
            for item in abi['texture_sampler_pairs']+abi['texture_loads']:
                slot=item['source_texture'];index=int(slot[1:])
                row=dict(item,shader_stage=name,owned_material_texture=owned_slots.get(slot))
                if slot in owned_slots:row['provider']='owned_original_texture'
                elif name=='Pixel' and index in bindings:
                    row.update(provider='original_shared_transparent_scope',source_input=bindings[index],
                        native_resource_producer_closed=False,MC_scene_provider_bound=False)
                    scene_inputs[f"{name}:{slot}:{bindings[index]['extern']}:{bindings[index]['index']}"]+=1
                elif name=='Vertex' and slot=='t2' and tag in {'80A5BA95','80C35707','80C3571A'}:
                    row.update(provider='original_render_arena_ring_SRV',
                        source_proof=base.ref(geometry.FULL/'frame_upload_closed_run2/report.json'),
                        source_static_closed=True,MC_scene_provider_bound=False)
                else:row.update(provider='original_shared_draw_scope_or_stage',
                    native_resource_producer_closed=False,MC_scene_provider_bound=False)
                shader_inputs.append(row)
            textures=[]
            for texture in r.get('textures',[]):
                native=texture.get('native_mips')
                volume=texture.get('dimension')=='D3'
                if volume:
                    if texture['tag']not in volumes:raise ValueError('Missing locked full native volume '+texture['tag'])
                    volume_source=volumes[texture['tag']]
                    header=base.read(volume_source/'texture/header.json')
                    raw_path=volume_source/'texture'/(texture['tag']+'_native.raw')
                    raw=base.raw(raw_path)
                    ident=(texture['tag'],base.ref(raw_path)['sha256'])
                else:ident=(texture['tag'],(native or {}).get('source_sha256'))
                if ident not in texture_cache:
                    if volume:
                        # Preserve actual native DXGI compressed blocks, including
                        # each original3D mip. Do not turn a newly owned volume
                        # into an old BC4 texture or regenerate its mips.
                        block_bytes={70:8,71:8,72:8,73:16,74:16,75:16,76:16,77:16,78:16,
                            79:8,80:8,81:8,82:16,83:16,84:16,94:16,95:16,96:16,97:16,98:16,99:16}
                        if header['format']not in block_bytes:raise ValueError('Unclosed native volume format '+str(header['format']))
                        block=block_bytes[header['format']]
                        levels=[];offset=0
                        for mip in range(header['mip_count']):
                            w=max(1,header['width']>>mip);h=max(1,header['height']>>mip);d=max(1,header['depth']>>mip)
                            size=((w+3)//4)*((h+3)//4)*block*d
                            target=asset/'textures'/texture['tag']/f'native_mip{mip}.dxgi{header["format"]}'
                            geometry.write_bytes(target,raw[offset:offset+size])
                            assert base.ref(target)['bytes']==size
                            levels.append(dict(mip=mip,width=w,height=h,depth=d,original_byte_offset=offset,
                                original_bytes=size,original_DXGI_format=header['format'],native_compressed_block_bytes=block,staged=base.ref(target)))
                            offset+=size
                        assert offset==len(raw)==header['data_size']
                        texture_cache[ident]=dict(source_texture_record=texture,source_header=header,
                            native_full_bytes=copy(raw_path,asset/'textures'/texture['tag']/'native_full.raw'),
                            source_receipt=base.ref(volume_source/'receipt.json'),levels=levels,source_srgb=texture['srgb'],
                            mips_generated=False,all_original_native_mips_preserved=True,
                            compressed_source_mips_split_without_pixel_modification=True,all_mips_decompressed=False)
                        textures.append(dict(slot=texture['slot'],texture_key=list(ident)))
                        continue
                    if not native or texture.get('native_mips_error'):
                        raise ValueError(f'Missing exact original native mips for{tag}:{texture["tag"]}')
                    levels=[]
                    assert len(native['levels'])==native['native_mip_count']
                    for level in native['levels']:
                        files=[]
                        if level.get('file'):files.append(dict(face=None,file=level['file']))
                        files.extend(level.get('faces',[]))
                        levels.append(dict(level,staged_files=[dict(face=f.get('face'),
                            **copy(f['file'],asset/'textures'/texture['tag']/Path(f['file']).name)) for f in files]))
                    texture_cache[ident]=dict(source_texture_record=texture,levels=levels,
                        source_srgb=texture['srgb'],mips_generated=False,all_original_native_mips_preserved=True)
                textures.append(dict(slot=texture['slot'],texture_key=list(ident)))
            stages[name]=dict(shader=r['shader'],source_hlsl=copy(hlsl,asset/'source'/hlsl.name),
                source_dxbc=copy(dxbc,asset/'source'/dxbc.name),full_translation=base.ref(translated),
                unadmitted_GL_wrapper=base.ref(wrapped),ABI=abi,all_source_outputs=expected,
                source_targets=targets,source_static_CB=r['cbuffer'],material_TFX=ast,
                shader_CB_reads=reads,dynamic_CB_liveness=dynamic,live_TFX_outputs=outputs,
                required_material_inputs=required,complete_sample_and_load_inputs=shader_inputs,
                source_sampler_records=r.get('samplers',[]),owned_textures=textures,
                all_branches_retained=True,environment_branch_removed=False,fog_disabled=False,
                depth_sample_modified=False,zero_alpha_reinterpreted=False,shader_compiled=False,executed=False)
        row=dict(material=tag,particle_owners=[r['particle'] for r in inventory['rows'] if r['material']==tag],
            model_default_or_entity=tag in MODELS,source_render_states=m['render_states'],
            original_state_selectors=state_selection(m['render_states']['raw']),stages=stages,
            source_freeze=base.ref(source/'source_freeze_materials.json'),
            original_pass_blend_depth_MRT_attachment_mapping_closed=False,runtime_admitted=False)
        base.save(asset/'materials'/f'{tag}.json',row);materials.append(row)
    base.save(asset/'textures.json',dict(rows=list(texture_cache.values()),source_only=True))
    receipt=dict(schema=1,inventory_hash=2216698406,source_version=base.cpu.SOURCE_VERSION,
        tool=base.ref(__file__),known_particle_declarations=len(inventory['rows']),
        recursive_particle_source=base.ref(args.recursive_particles) if args.recursive_particles else None,
        source_material_count=len(materials),mechanically_translated_full_raster_stages=sum(len(x['stages']) for x in materials),
        original_texture_count=len(texture_cache),source_target_histogram=dict(target_histogram),
        scene_input_consumption=dict(scene_inputs),materials=materials,
        shared_scopes=base.ref(asset/'original_shared_scopes.json'),textures=base.ref(asset/'textures.json'),
        original_sample_and_all_target_outputs_preserved=True,original_environment_and_fog_branches_preserved=True,
        unknowns=['NativeDeferred15 float4 producer/encoding/resolve for fullt10.xyzw',
            'NativeTransparent0..12 original providers, including environmentt11/t13 and visibilityt20/t21',
            'Inherited original render-pass blend/depth/stencil and MRT attachment/resolve mapping',
            'Actual MC scene equivalents and full skill resource/phase coverage, including nonparticleWork'],
        complete_skill_source_closed=False,whole_skill_test_allowed=False,runtime_admitted=False,
        source_only=True,production_modified=False,registered=False,shader_compiled=False,VM_run=False,GL_run=False,MC_run=False)
    base.save(asset/'gate.json',receipt);base.save(args.out/'receipt.json',receipt)
    print({k:receipt[k] for k in ('source_material_count','mechanically_translated_full_raster_stages',
        'original_texture_count','source_target_histogram','whole_skill_test_allowed','VM_run','GL_run','MC_run')})


if __name__=='__main__':main()
