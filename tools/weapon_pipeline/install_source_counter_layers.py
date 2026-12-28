"""Add bytecode-identified numerical surfaces to already installed weapons.

The input is an exact selected-chart audit, not a weapon-ID template.  Existing
profiles, source charts, and immutable shared images are retained.  Refuse a
source run whose mesh/packed UVs differ from the installed model; never replace
a weapon's base/dye textures with an older conversion merely to add a counter.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, copy, json, shutil
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import read,write,sha
from source_gear_pattern import compile_layer,NUMERICAL_VARIANTS
from source_lens_runtime import source_uv_transform
from source_lens_assets import build as asset_build
from source_art_regions import selected_charts
from shared_textures import install_references
from direct_package import lens_texture_references


def install(audit, fresh, resources, shared, output):
    rows=read(audit)['rows'];materials={m['material']:m for m in read(fresh/'materials.json')}
    assets=resources/'assets/destiny2_gunpack';proof=[]
    for row in rows:
        slug=row['weapon'];tag=row['material'];root=_project_path(Path(row['root']))
        geometry=read(assets/f'geo_models/gun/{slug}_geo.json')['minecraft:geometry'][0]
        source=read(_project_path(root/f'converted/first_person/geo_models/gun/{slug}_geo.json'))['minecraft:geometry'][0]
        by_name={b['name']:b for b in source['bones']}
        bones=[b['name'] for b in geometry['bones'] if b.get('poly_mesh') and b.get('source_part',{}).get('material')==tag]
        if not bones:raise ValueError('Missing installed selected source chart '+slug+' '+tag)
        for bone in geometry['bones']:
            if bone['name'] not in bones:continue
            old=by_name[bone['name']]
            for key in ('positions','uvs','polys'):
                if bone['poly_mesh'][key]!=old['poly_mesh'][key]:
                    raise ValueError(f'Installed/source mesh mismatch: {slug} {tag} {key}')
            if bone['source_part']!=old['source_part']:raise ValueError('Source chart identity changed')
        plan=read(_project_path(root/'converted/material_plan.json'))
        charts=[c for c in selected_charts(root,plan['charts']) if c['part']['material']==tag]
        if len(charts)!=1:raise ValueError('Ambiguous selected counter chart '+slug+' '+tag)
        chart=charts[0]
        # Every transparent chart is already routed out of the static gun
        # atlas. Prove it before activating its live numerical material.
        display=read(assets/f'display/guns/{slug}_display.json')
        base=resources/'assets'/display['texture'].replace(':','/textures/');base=base.with_suffix('.png')
        with Image.open(base) as im:
            alpha=np.asarray(im.convert('RGBA'))[:,:,3]
            x,y,w,h=chart['rect'];crop=alpha[y:y+h,x:x+w]
            # Chart rectangles use image origin, matching source_surface_routes.
            if crop.size!=w*h or np.any(crop):raise ValueError('Static numerical chart was not cleared: '+str(base)+' '+tag)
        folder=_project_path(root/'source/lens_effects/materials');folder.mkdir(parents=True,exist_ok=True)
        old=read(folder/'materials.json') if (folder/'materials.json').exists() else []
        if isinstance(old,dict):old=[old]
        old=[m for m in old if m['material']!=tag]+[materials[tag]]
        write(folder/'materials.json',old)
        for stage in ('Pixel','Vertex'):
            for extension in ('bin','hlsl'):
                name=f'{tag}_{stage}.{extension}'
                shutil.copy2(fresh/name,folder/name)
        refs=asset_build(root,shared)
        ref=next(s for s in refs['surfaces'] if s['material']==tag)
        result=compile_layer(root,chart,materials[tag],folder,shared,bones,
                             source_uv_transform(plan,chart),ref,geometry)
        if result is None or result[0]['gear_variant'] not in NUMERICAL_VARIANTS:
            raise ValueError('Selected program is not a supported numerical source glyph')
        layer,evidence=result
        # Preserve profile metadata and every independently maintained layer.
        profile_path=assets/f'native/{slug}_lens.json'
        profile=read(profile_path);untouched=[copy.deepcopy(l) for l in profile['layers'] if l.get('material')!=tag]
        profile['layers']=[l for l in profile['layers'] if l.get('material')!=tag]+[layer]
        if [l for l in profile['layers'] if l.get('material')!=tag]!=untouched:raise AssertionError('Unrelated layers changed')
        write(profile_path,profile)
        target=_project_path(root/f'converted/first_person/native/{slug}_lens.json')
        if target.exists():
            local=read(target);local['layers']=[l for l in local['layers'] if l.get('material')!=tag]+[layer];write(target,local)
        installed=install_references(list(lens_texture_references(dict(layers=[layer]))),shared,resources)
        evidence.update(weapon=slug,root=str(root),source_part=next(b['source_part'] for b in geometry['bones'] if b['name'] in bones),
                        packed_uv_mesh_matches_installed=True,static_chart_alpha_zero=True,installed_shared=installed,
                        live_counter_engine_adapter='Existing MC magazine+chamber/capacity inputs; original native channel producers unresolved',
                        original_sampler_mips=len(layer['mask'].get('mips',[])) or 1)
        proof.append(evidence)
        print(slug,tag,'variant',layer['gear_variant'],'native_mips',evidence['original_sampler_mips'],flush=True)
    write(output,dict(schema=1,source_audit=str(audit),fresh_materials=str(fresh),layers=proof,
        production_numbers_not_baked=True,unrelated_material_layers_preserved=True,
        source_visibility_flags_preserved=True,runtime_visual_acceptance=False))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for key in ('audit','fresh','resources','shared','output'):p.add_argument('--'+key,type=Path,required=True)
    a=p.parse_args();install(a.audit,a.fresh,a.resources,a.shared,a.output)
