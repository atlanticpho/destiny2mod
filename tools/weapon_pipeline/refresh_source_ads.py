"""Refresh installed named eyes using their own validated source ADS samples.

Stage only the view mount and ADS shot composition. Preserve installed mesh,
other animations, materials, gameplay and hand-edited source files.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
from pathlib import Path
from source_motion import read,write,sha
from source_mounts import source_ads_camera,mounts_from_source
from source_ads_fire import build as compose_shot


def refresh(resources,workbench,output,apply=False):
    resources=_project_path(Path(resources));workbench=_project_path(Path(workbench));output=_project_path(Path(output))
    assets=resources/'assets/destiny2_gunpack';changes={};rows=[]
    for path in sorted((assets/'native').glob('weapon_*_mounts.json')):
        original=read(path);source=original.get('source',{})
        if source.get('native_ads_camera') or not any(r.get('name')=='iron_sight' for r in source.get('rows',[])):continue
        slug=path.stem.removesuffix('_mounts');ident=slug.removeprefix('weapon_')
        pointer=workbench/ident/'latest_source_package.json'
        if not pointer.exists():pointer=workbench/ident/'latest.json'
        root=_project_path(Path(read(pointer)['root']));stage=output/slug
        if not root.resolve().is_relative_to((workbench/ident).resolve()):raise ValueError('Source root outside owner')
        if read(_project_path(root/'api_inventory.json'))['hash']!=int(ident):raise ValueError('Source owner mismatch')
        out=_project_path(root/'converted/first_person');rig=read(out/'rig.json')
        runtime_path=assets/'native'/f'{slug}_runtime.json';runtime=read(runtime_path)
        anim_path=assets/'animations'/f'{slug}.animation.json';anim=read(anim_path)
        prior=read(out/'animations'/f'{slug}.animation.json')
        for c in runtime['action_evidence']['shoot']['candidates']:
            name='native.'+c['clip'].lower()
            if anim['animations'][name]!=prior['animations'][name]:raise ValueError('Installed source fire changed: '+slug)
        write(stage/'rig.json',rig);write(stage/'native'/runtime_path.name,runtime)
        write(stage/'animations'/anim_path.name,anim)
        evidence=copy.deepcopy(source);evidence['native_ads_camera']=source_ads_camera(root,stage,slug,rig)
        geo_path=assets/'geo_models/gun'/f'{slug}_geo.json';geo=read(geo_path)
        mounts,profile=mounts_from_source(geo,rig,evidence)
        bone=next(b for b in geo['minecraft:geometry'][0]['bones'] if b['name']=='iron_view')
        before=copy.deepcopy(bone);bone.update(mounts['iron_view'])
        updated=copy.deepcopy(original);updated['source']=evidence;updated['mounts']['iron_view']=mounts['iron_view']
        updated['projectile_muzzle']=profile;updated['ads_role']='source iron_sight composed with source ADS pose'
        write(stage/'native'/path.name,updated)
        compose_shot(root,slug,stage)
        for target,value in [(path,updated),(geo_path,geo),(runtime_path,read(stage/'native'/runtime_path.name)),
                             (anim_path,read(stage/'animations'/anim_path.name))]:
            changes[target]=(sha(target.read_bytes()),value)
        rows.append(dict(weapon=slug,root=str(root),before=before,after=bone,source=evidence['native_ads_camera']))
    report=dict(weapons=rows,files=len(changes),applied=False,visual_acceptance=False)
    write(output/'report.json',report)
    if apply:
        for path,(digest,_) in changes.items():
            if sha(path.read_bytes())!=digest:raise ValueError('Installed resources changed during staging')
        for path in changes:
            backup=output/'backup'/path.relative_to(resources);backup.parent.mkdir(parents=True,exist_ok=True)
            if backup.exists():raise ValueError('Use a fresh refresh output directory')
            backup.write_bytes(path.read_bytes())
        for path,(_,value) in changes.items():write(path,value)
        report['applied']=True;write(output/'report.json',report)
    print(dict(weapons=len(rows),files=len(changes),applied=report['applied']))
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for k in ('resources','workbench','output'):p.add_argument('--'+k,type=Path,required=True)
    p.add_argument('--apply',action='store_true');a=p.parse_args()
    refresh(a.resources,a.workbench,a.output,a.apply)
