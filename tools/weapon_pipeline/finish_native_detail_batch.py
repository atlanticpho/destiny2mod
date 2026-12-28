"""Compile dependent native materials and install a guarded detail-UV batch.

This intentionally does not regenerate mesh geometry, animations, mount points,
display data, or combat profiles. Live optical membership must stay identical.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import shutil
from pathlib import Path
import numpy as np
from source_motion import read, write, sha
from source_lens_runtime import build as build_lens
from source_opaque_fallback import build as build_fallback
from source_surface_emission import bind
from source_forward_dye import install as install_forward
from shared_textures import install_references
from direct_package import lens_texture_references


def differences(a,b,path=''):
    if type(a)!=type(b):return [path]
    if isinstance(a,dict):
        return [p for k in sorted(set(a)|set(b)) for p in
                ([path+'/'+k] if k not in a or k not in b else differences(a[k],b[k],path+'/'+k))]
    if isinstance(a,list):
        if len(a)!=len(b):return [path]
        return [p for i,(x,y) in enumerate(zip(a,b)) for p in differences(x,y,path+'/'+str(i))]
    return [] if a==b else [path]


def identity(layer):
    return (layer['material'],layer['program'],layer.get('gear_variant'),tuple(layer['bones']))


def finish(entry,repo,shared,out):
    root=_project_path(Path(entry['root']));slug='weapon_'+str(entry['inventory'])
    live=_project_path(root/'converted/first_person');work=out/str(entry['inventory']);work.mkdir(parents=True,exist_ok=True)
    resources=_project_path(repo/'src/main/resources');installed=resources/'assets/destiny2_gunpack'
    geometry=live/'geo_models/gun'/f'{slug}_geo.json'
    protected=[p for folder in ('geo_models','animations','source_control_export') for p in (live/folder).rglob('*') if p.is_file()]
    protected+=list(live.glob('*.bbmodel'))
    hashes={str(p):sha(p.read_bytes()) for p in protected}
    profile=live/'native'/f'{slug}_lens.json';lens=None;changes=[]
    if profile.exists() and read(profile).get('layers'):
        before=read(profile);backup=work/'before'/profile.name
        if not backup.exists():shutil.copy2(profile,backup)
        # The newly compiled UVs address this exact original packed mesh.
        old={b['name']:b for g in read(geometry)['minecraft:geometry'] for b in g['bones']}
        new={b['name']:b for g in read(installed/'geo_models/gun'/geometry.name)['minecraft:geometry'] for b in g['bones']}
        for layer in before['layers']:
            for name in layer['bones']:
                a=old[name]['poly_mesh'];b=new[name]['poly_mesh']
                if a['polys']!=b['polys'] or not np.allclose(a['positions'],b['positions'],atol=1e-8) or not np.allclose(a['uvs'],b['uvs'],atol=1e-9):
                    raise ValueError('Installed material geometry/UV differs: '+name)
        build_lens(root,slug);lens=read(profile)
        if [identity(l) for l in before['layers']]!=[identity(l) for l in lens['layers']]:
            raise ValueError('Source optical membership changed: '+slug)
        changes=differences(before,lens)
    fallback=build_fallback(root,slug)
    emission=bind(live/'textures/gun/uv',slug)
    installed_paths=[]
    targets=[resources]
    if (_project_path(root/'resourcepack')).exists():targets.append(_project_path(root/'resourcepack'))
    dye=read(_project_path(root/'converted/source_dye_materials.json'))
    for target in targets:
        dest=target/'assets/destiny2_gunpack/textures/gun/uv';dest.mkdir(parents=True,exist_ok=True)
        for source in (live/'textures/gun/uv').glob(slug+'*'):
            if not source.is_file():continue
            p=dest/source.name;shutil.copy2(source,p)
            if target==resources:installed_paths.append(p.relative_to(resources).as_posix())
        installed_paths.extend(install_references(dye['shared_textures'],shared,target) if target==resources else [])
        if target!=resources:install_references(dye['shared_textures'],shared,target)
        if lens:
            dest=target/'assets/destiny2_gunpack/native'/profile.name;dest.parent.mkdir(parents=True,exist_ok=True)
            shutil.copy2(profile,dest)
            refs=[r for r in lens_texture_references(lens) if r['texture'].startswith('destiny2_shared:')]
            deps=install_references(refs,shared,target)
            if target==resources:installed_paths+=deps+[dest.relative_to(resources).as_posix()]
        install_forward(root,shared,target)
    for path,digest in hashes.items():
        if sha(_project_path(Path(path)).read_bytes())!=digest:raise ValueError('Protected geometry/animation/Blockbench changed: '+path)
    result=dict(inventory=entry['inventory'],status='installed_to_source_resources',
                lens_layers=len(lens['layers']) if lens else 0,lens_changed_fields=changes,
                fallback=fallback,emission=emission,installed_paths=sorted(set(installed_paths)),
                geometry_animation_blockbench_unchanged=True)
    write(work/'installed-materials.json',result)
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for key in ('roots','repo','shared','out'):p.add_argument('--'+key,type=Path,required=True)
    a=p.parse_args();rows=[]
    for entry in read(a.roots):
        row=finish(entry,a.repo,a.shared,a.out);rows.append(row)
        write(a.out/'batch-installed.json',rows)
        print(json.dumps(dict(inventory=row['inventory'],layers=row['lens_layers'],lens_changed_fields=len(row['lens_changed_fields']),installed=len(row['installed_paths']))),flush=True)
