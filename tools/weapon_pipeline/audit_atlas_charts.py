"""Read installed chart pixels and source bindings without changing assets.

An equal normal image is not a material identity. Exact pixel candidates retain
their separate runtime binding signature; this tool never merges charts.
"""
import argparse
import collections
import hashlib
import json
import re
from pathlib import Path

import numpy as np
from PIL import Image

from source_motion import read
from source_partial_gear_color import SOURCE_SURFACE_PROGRAMS


CHANNELS={'color':'','normal':'_n','specular':'_s','roughness':'_r','metal':'_m',
          'emission':'_emission','emission_weights':'_dye_weights',
          'native_material':'_i','dye_raw_color':'_dye_base'}
READS=re.compile(r'\bt(\d+)\s*\.\s*(?:Sample\w*|Load|Gather\w*|GetDimensions)\s*\(')


def digest(value):
    if not isinstance(value,bytes):value=json.dumps(value,sort_keys=True,separators=(',',':')).encode()
    return hashlib.sha256(value).hexdigest()


def existing(paths):
    return next((p for p in paths if p.exists()),None)


def rows(path):
    if path is None:return []
    value=read(path)
    return value if isinstance(value,list) else [value]


def layer_owns(layer,chart):
    if layer.get('material')!=chart['part']['material']:return False
    prefix=f"mesh_{chart['entity'].lower()}_{chart['part']['index']}_"
    return any(n.startswith(prefix) for n in layer.get('bones',[]))


def local_layer(layer):
    # Transform values include an atlas rectangle. Retaining them is deliberately
    # conservative: byte-equal factory maps alone cannot prove a live alias safe.
    return {k:v for k,v in layer.items() if k not in ('bones','tangents','source_vertex_normals')}


def groups(charts,key):
    result=collections.defaultdict(list)
    seen=set()
    for c in charts:
        physical=(c['key'].lower(),tuple(c['rect']))
        if physical in seen:continue
        seen.add(physical)
        value=key(c)
        if value is not None:result[value].append(c)
    return [v for v in result.values() if len(v)>1]


def short(chart):
    keys=('key','material','stage','rect','crop','mesh_consumed','main_alpha_pixels','classification','runtime_signature')
    return {k:chart[k] for k in keys if k in chart}


def audit_weapon(record,final,resources,*,all_channels=True):
    slug=record['slug'];assets=resources/'assets/destiny2_gunpack'
    plan_path=Path(final.get('current_plan') or record.get('material_plan') or '')
    if not plan_path.is_file():return dict(slug=slug,status='no_owned_source_plan',charts=[])
    plan=read(plan_path);stage=plan_path.parent.parent
    roots=[stage]+[Path(record[k]) for k in ('source_root','original_source_root') if record.get(k)]
    roots=list(dict.fromkeys(roots));source_folders=[r/'source' for r in roots]
    material_indices={}
    for folder in source_folders:
        for m in rows(existing([folder/'materials/materials.json'])):
            material_indices.setdefault(m['material'],m)
    lens_path=assets/'native'/(slug+'_lens.json')
    profile=read(lens_path) if lens_path.exists() else {}
    dye_path=assets/'textures/gun/uv'/(slug+'.dye.json')
    dye=read(dye_path) if dye_path.exists() else {}
    main_path=assets/'textures/gun/uv'/(slug+'.png')
    if not main_path.exists():return dict(slug=slug,status='main_image_missing',charts=[])
    result=dict(slug=slug,status='read',plan=str(plan_path),source_roots=[str(r) for r in roots],
                plan_size=[plan['width'],plan['height']],encoding=dye.get('output_encoding','legacy'),
                channels={},channel_extent_mismatches=[],charts=[],source_gaps=[])
    cache={}
    geometry_path=Path(record['installed_geo'])
    geometry=read(geometry_path) if geometry_path.exists() else {}
    mesh_parts=set();mesh_keys=set()
    for geo in geometry.get('minecraft:geometry',[]):
        for bone in geo.get('bones',[]):
            if not bone.get('poly_mesh'):continue
            identity=bone.get('source_part',{})
            if identity:mesh_parts.add((identity.get('entity'),identity.get('part'),identity.get('material'),identity.get('stage')))
            elif bone['name'].startswith('mesh_'):mesh_keys.add(bone['name'][5:].rsplit('_',1)[0].lower())
    for chart in plan['charts']:
        part=chart['part'];tag=part['material']
        if tag not in cache:
            binary=existing([f/'materials'/(tag+'_Pixel.bin') for f in source_folders])
            hlsl=existing([f/'materials'/(tag+'_Pixel.hlsl') for f in source_folders])
            text=hlsl.read_text(encoding='utf-8-sig') if hlsl else None
            material=material_indices.get(tag);ps=(material or {}).get('stages',{}).get('Pixel',{})
            cache[tag]=dict(program=digest(binary.read_bytes()) if binary else None,
                source_reads=sorted(set(map(int,READS.findall(text)))) if text is not None else None,
                pixel_hlsl=str(hlsl) if hlsl else None,material_metadata=material,
                texture_bindings=[dict(slot=t['slot'],tag=t.get('tag'),srgb=t.get('srgb')) for t in ps.get('textures',[])])
        info=cache[tag]
        layers=[l for l in profile.get('layers',[]) if layer_owns(l,chart)]
        dye_charts=[c for c in dye.get('charts',[]) if c.get('rect')==chart['rect']]
        signature=dict(source_program=info['program'],part_texture_bindings=part.get('textures'),
            colour_slots=sorted({tuple(c) for c in part.get('colour_slots',[])}),dye_index=part.get('dye_index'),
            uv1=part.get('uv1'),surface_kind=chart.get('surface_kind'),
            source_material=info['material_metadata'],live_layers=[local_layer(l) for l in layers],dye_charts=dye_charts)
        row=dict(key=chart['key'],entity=chart['entity'],material=tag,stage=part['render_stage'],
                 crop=chart['crop'],rect=chart['rect'],plate_size=chart['plate_size'],
                 surface_kind=chart.get('surface_kind'),source_program=info['program'],
                 source_reads=info['source_reads'],pixel_hlsl=info['pixel_hlsl'],
                 texture_bindings=info['texture_bindings'],native_layers=len(layers),
                 native_opaque=any(l.get('source_opaque') for l in layers),
                 mesh_consumed=((chart['entity'],part['index'],tag,part['render_stage']) in mesh_parts or chart['key'].lower() in mesh_keys),
                 runtime_signature=digest(signature),channel_hashes={})
        if info['program'] is None or info['source_reads'] is None or info['material_metadata'] is None:
            result['source_gaps'].append(dict(key=chart['key'],material=tag,
                missing=[k for k,v in (('Pixel.bin',info['program']),('Pixel.hlsl',info['source_reads']),
                                       ('material_metadata',info['material_metadata'])) if v is None]))
        result['charts'].append(row)
    wanted=CHANNELS if all_channels else {'color':''}
    for name,suffix in wanted.items():
        path=assets/'textures/gun/uv'/(slug+suffix+'.png')
        if not path.exists():continue
        with Image.open(path) as opened:
            result['channels'][name]=list(opened.size)
            if opened.size!=(plan['width'],plan['height']):
                result['channel_extent_mismatches'].append(dict(channel=name,actual=list(opened.size)))
                continue
            image=opened.convert('RGBA')
        for chart in result['charts']:
            x,y,w,h=chart['rect'];tile=image.crop((x,y,x+w,y+h));data=np.asarray(tile)
            chart['channel_hashes'][name]=digest(tile.tobytes())
            if name=='color':
                chart['main_alpha_pixels']=int(np.count_nonzero(data[...,3]))
                chart['main_rgb_pixels']=int(np.count_nonzero(data[...,:3].max(-1)))
                chart['color_uniform']=all(lo==hi for lo,hi in tile.getextrema())
            tile.close()
        image.close()
    for chart in result['charts']:
        stage_name=chart['stage'];reads=chart['source_reads'];visible=chart.get('main_alpha_pixels',0)>0
        own=chart['surface_kind'] in ('source_procedural','texture_free_procedural','texture_free_cold')
        if not visible:
            label='native_layer_main_cleared' if chart['native_layers'] else 'main_invisible'
        elif own:label='own_source_surface'
        elif stage_name!='GenerateGbuffer':label='visible_entity_plate_placeholder'
        elif chart['source_program'] in SOURCE_SURFACE_PROGRAMS:
            label='registered_source_surface_requires_receipt_check'
        elif reads is not None and not ({0,1,2}&set(reads)) and not chart['native_opaque']:
            label='independent_opaque_requires_source_owner_check'
        else:label='textured_or_owned_opaque'
        chart['classification']=label
    if all_channels:
        visible=[c for c in result['charts'] if c.get('main_alpha_pixels',0)>0]
        exact=groups(visible,lambda c:(tuple(c['rect'][2:]),tuple(sorted(c['channel_hashes'].items()))))
        result['all_channel_equal_groups']=[dict(charts=[short(c) for c in group],
            runtime_inputs_equal=len({c['runtime_signature'] for c in group})==1) for group in exact]
        same_crop=groups(visible,lambda c:(c['entity'],tuple(c['crop']),tuple(c['rect'][2:])))
        result['same_crop_different_channels']=[dict(charts=[short(c) for c in group],
            differing_channels=[n for n in result['channels'] if len({c['channel_hashes'].get(n) for c in group})>1])
            for group in same_crop if len({digest(c['channel_hashes']) for c in group})>1]
        normal=groups(visible,lambda c:(tuple(c['rect'][2:]),c['channel_hashes'].get('normal')) if c['channel_hashes'].get('normal') else None)
        result['same_normal_different_channels']=[dict(charts=[short(c) for c in group],
            differing_channels=[n for n in result['channels'] if len({c['channel_hashes'].get(n) for c in group})>1])
            for group in normal if len({digest(c['channel_hashes']) for c in group})>1]
    return result


def audit(sources,status,resources,output=None,*,all_channels=True):
    source_data=read(sources);final_data=read(status)
    current={r['slug']:r for r in final_data['inventory']};weapons=[]
    for n,record in enumerate(source_data['records'],1):
        weapon=audit_weapon(record,current.get(record['slug'],{}),resources,all_channels=all_channels)
        weapons.append(weapon)
        print(f"AUDIT {n}/{len(source_data['records'])} {record['slug']} {len(weapon['charts'])}",flush=True)
    charts=[c for w in weapons for c in w['charts']]
    summary=dict(weapons=len(weapons),charts=len(charts),stages=dict(collections.Counter(c['stage'] for c in charts)),
        classifications=dict(collections.Counter(c['classification'] for c in charts)),
        transparent_classes=dict(collections.Counter(c['classification'] for c in charts if c['stage']=='Transparents')),
        consumed_transparent_classes=dict(collections.Counter(c['classification'] for c in charts if c['stage']=='Transparents' and c['mesh_consumed'])),
        consumed_decal_classes=dict(collections.Counter(c['classification'] for c in charts if c['stage']=='Decals' and c['mesh_consumed'])),
        unused_chart_count=sum(not c['mesh_consumed'] for c in charts),
        no_owned_source_plan=[w['slug'] for w in weapons if w['status']=='no_owned_source_plan'],
        source_gap_charts=sum(len(w.get('source_gaps',[])) for w in weapons),
        channel_extent_mismatches=[dict(slug=w['slug'],channels=w['channel_extent_mismatches']) for w in weapons if w.get('channel_extent_mismatches')],
        all_channel_equal_groups=sum(len(w.get('all_channel_equal_groups',[])) for w in weapons),
        all_channel_and_runtime_equal_groups=sum(sum(g['runtime_inputs_equal'] for g in w.get('all_channel_equal_groups',[])) for w in weapons),
        same_crop_different_channel_groups=sum(len(w.get('same_crop_different_channels',[])) for w in weapons),
        same_normal_different_channel_groups=sum(len(w.get('same_normal_different_channels',[])) for w in weapons))
    result=dict(schema=1,sources=str(sources),final_status=str(status),all_channel_pixels_read=all_channels,
        scope='Installed atlas chart rectangles only; no merging, rebake, geometry edits or client execution',
        limits=['A visible non-Gbuffer chart is an entity-plate placeholder in the existing prepare/pack route unless an explicit source producer is recorded; inspect its source before replacing it',
                'An independent opaque read-slot warning requires its current producer check before claiming wrong pixels',
                'Exact factory pixels are candidates only; distinct live inputs or UV transforms prevent automatic aliasing',
                'Charts outside a corresponding owned source plan are not inferred from image appearance'],
        summary=summary,weapons=weapons)
    if output:
        output.parent.mkdir(parents=True,exist_ok=True);output.write_text(json.dumps(result,indent=2),encoding='utf-8')
    print(json.dumps(summary,ensure_ascii=False),flush=True)
    return result


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--sources',type=Path,required=True);parser.add_argument('--status',type=Path,required=True)
    parser.add_argument('--resources',type=Path,default=Path('src/main/resources'));parser.add_argument('--output',type=Path)
    parser.add_argument('--metadata-only',action='store_true')
    args=parser.parse_args();audit(args.sources,args.status,args.resources,args.output,all_channels=not args.metadata_only)
