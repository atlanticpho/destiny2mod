"""Audit source forward layers, UV ownership and unresolved property routes.

This records selected resource ownership without inferring an engine producer
from an abstract property name, a namespace alias or a material response.
"""
from pathlib import Path
import argparse
import shutil
from source_motion import read,write,sha,component_body
from source_object_channels import load,component
from source_art_regions import selected_charts
from source_vertex_deform import map_mesh
from source_interface_inputs import discover
from convert import split_tiled_uv,rigid_bones
from direct_package import lens_texture_references
from shared_textures import install_references

REPO=Path(__file__).resolve().parents[2]


def checked(path):
    data=path.read_bytes()
    if sha(data).lower()!=read(path.with_suffix('.json'))['sha256'].lower():
        raise ValueError('Changed source bytes: '+str(path))
    return data


def run(root,out,install=False):
    root=Path(root);out=Path(out);item=read(root/'api_inventory.json')
    slug='weapon_'+str(item['hash']);native=root/'converted/first_person/native'/f'{slug}_lens.json'
    runtime=read(root/'converted/source_lens_runtime.json');profile=read(native)
    plan=read(root/'converted/material_plan.json');rig=read(root/'converted/first_person/rig.json')
    geo_path=root/'converted/first_person/geo_models/gun'/f'{slug}_geo.json'
    geo=read(geo_path)['minecraft:geometry'][0]
    charts=selected_charts(root,plan['charts']);uv_rows=[]
    for layer in runtime['layers']:
        candidates=[c for c in charts if c['part']['material']==layer['material']]
        if len(candidates)!=1:raise ValueError('Forward material does not have one selected chart')
        chart=candidates[0]
        if chart['part']['render_stage']!='Transparents':raise ValueError('Unexpected forward chart stage')
        parts=read(root/'source/models'/f"{chart['entity']}.json")
        parts=parts if isinstance(parts,list) else [parts]
        part=next(p for p in parts if p['index']==chart['part']['index'])
        part=dict(part,colours=[[0,0,0,0] for _ in part['positions']])
        part=split_tiled_uv(part,rigid_bones(part,{b['index'] for b in rig['source']}))
        rows=[]
        for bone in geo['bones']:
            if bone['name'] not in layer['bones']:continue
            matched=map_mesh(part,bone,rig['units_per_metre'],layer['uv_transform'])
            rows.append(dict(bone=bone['name'],matched_source_corners=len(matched['positions'])))
        if {r['bone'] for r in rows}!=set(layer['bones']):raise ValueError('Source UV audit missed a layer bone')
        uv_rows.append(dict(material=layer['material'],entity=chart['entity'],part=chart['part']['index'],
            stage=chart['part']['render_stage'],source_position_uv0_normal_matched=True,bones=rows))
    weapon=load(root);player=[]
    catalog=read(root/'source/player_motion/catalog.json')['items']
    if len(catalog)!=1 or catalog[0]['inventory_hash']!=item['hash']:raise ValueError('Wrong player pattern ownership')
    for tag in catalog[0]['resources']:
        path=root/'source/player_motion/raw'/f'{tag}.bin';blob=checked(path)
        if component_body(blob)[1]==0x80809597:player.append(component(blob,tag))
    unknown={v['key'] for p in runtime['proof'] for v in p.get('adapter',{}).get('neutral_object_inputs',[])
             if v.get('kind')=='object_channel'}
    routes=[]
    for key in sorted(unknown):
        row=dict(property_hash=key,weapon_channel_owners=[g['component'] for g in weapon if key in g['channels']],
            selected_player_pattern=catalog[0]['pattern'],player_routes=[],runtime_input_bound=False)
        for graph in player:
            for scope,entries in graph['namespace_tables'].items():
                for edge in entries:
                    if edge['hash']==key:
                        target=graph['channels'][edge['target_hash']]
                        row['player_routes'].append(dict(component=graph['component'],sha256=graph['sha256'],
                            scope=scope,namespace_edge=edge,target=target))
        row['examined_owned_scalar_interfaces']=discover(root/'source',keys=(key,))
        row['status']='source_namespace_route_only; engine producer and scalar meaning unresolved'
        routes.append(row)
    protected=[geo_path,*list((root/'converted/first_person/animations').rglob('*')),
               *list((REPO/'src/main/resources/assets/destiny2_gunpack/geo_models/gun').glob(slug+'*'))]
    before={str(p):sha(p.read_bytes()) for p in protected if p.is_file()}
    installed=[]
    if install:
        refs=list(lens_texture_references(profile));shared=read(root/'converted/source_lens_assets.json')['shared_root']
        for resources in [REPO/'src/main/resources',root/'resourcepack']:
            installed_geo=read(resources/'assets/destiny2_gunpack/geo_models/gun'/f'{slug}_geo.json')['minecraft:geometry'][0]
            by_name={b['name']:b for b in installed_geo['bones']}
            for layer in profile['layers']:
                for name in layer['bones']:
                    original=next(b for b in geo['bones'] if b['name']==name)['poly_mesh']
                    actual=by_name[name]['poly_mesh']
                    for key in ('positions','uvs','polys'):
                        if original[key]!=actual[key]:raise ValueError('Installed optical geometry/UV differs: '+name)
            target=resources/'assets/destiny2_gunpack/native'/native.name
            backup=out/'before'/('src-' if resources==REPO/'src/main/resources' else 'resourcepack-')/native.name
            backup.parent.mkdir(parents=True,exist_ok=True)
            if target.exists() and not backup.exists():shutil.copy2(target,backup)
            texture_paths=install_references(refs,shared,resources)
            shutil.copy2(native,target)
            installed.append(dict(profile=str(target),sha256=sha(target.read_bytes()),texture_reference_count=len(texture_paths)))
    if any(sha(Path(p).read_bytes())!=h for p,h in before.items()):raise ValueError('Protected geometry or animations changed')
    result=dict(status='source_audited',inventory_hash=item['hash'],layers=uv_rows,unresolved_properties=routes,
        source_sampler_proof=[dict(material=p['material'],source_mask_sampler=p.get('source_mask_sampler')) for p in runtime['proof']],
        frame_1_8=dict(runtime_value=0,producer_decoded=False,source_expression_retained=True),
        complete_original_effect_selection=False,unknown_property_enabled=False,
        geometry_and_animations_unchanged=True,protected_sha256=before,installed=installed)
    write(out/'source-input-audit.json',result)
    print('NTTE_EFFECT_SOURCE_AUDIT',len(uv_rows),len(routes),'installed',len(installed))
    return result


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root',type=Path);parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--install',action='store_true');args=parser.parse_args()
    run(args.root,args.out,args.install)
