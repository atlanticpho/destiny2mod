"""Refresh equipped scope eyes without touching meshes, animations or BB files.

The index supplies each installed weapon's existing export root. Stage all
changes and retain byte backups before applying; no weapon-ID dispatch rules.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,copy
from pathlib import Path
from source_motion import read,write,sha
from source_mounts import mounts_from_source,selected_scope_eye,source_ads_camera
from source_camera import build as camera_build,apply as camera_apply


def refresh(resources,index,output,apply=False,include_dolly=False):
    resources=_project_path(Path(resources));output=_project_path(Path(output));assets=resources/'assets/destiny2_gunpack'
    changes={};rows=[];deferred=[]
    def queue(path,value):
        if not path.exists():raise ValueError('Missing installed/cache file '+str(path))
        changes[path]=(sha(path.read_bytes()),value)
    for entry in read(index):
        if not entry.get('root'):continue
        root=_project_path(Path(entry['root']));slug=entry['weapon'];out=_project_path(root/'converted/first_person')
        rig=read(out/'rig.json');mp=_project_path(Path('native'))/f'{slug}_mounts.json'
        original=read(assets/mp);updated=copy.deepcopy(original);evidence=updated['source']
        selected,selection=selected_scope_eye(_project_path(root/'source'),rig,allow_dolly=include_dolly)
        if selected is None:
            deferred.append(dict(weapon=slug,**selection));continue
        evidence['scope_eye_selection']=selection
        if rig['source'][selected['parent_index']]['parent']!=-1:
            evidence['native_ads_camera']=source_ads_camera(root,out,slug,rig)
        evidence['selected_scope_eye']=dict(selected,adapter='selected scope marker overrides pattern eye; composed with source ADS pose; dynamic provider execution remains unverified')
        gp=_project_path(Path('geo_models/gun'))/f'{slug}_geo.json';geo=read(assets/gp)
        mounts,projectile=mounts_from_source(geo,rig,evidence)
        eye=next(b for b in geo['minecraft:geometry'][0]['bones'] if b['name']=='iron_view')
        before=copy.deepcopy(eye);eye.update(mounts['iron_view'])
        updated['mounts']['iron_view']=mounts['iron_view'];updated['projectile_muzzle']=projectile
        updated['ads_role']='selected scope eye overrides pattern fallback; composed with source ADS pose'
        stage=output/'staged'/slug
        write(stage/'rig.json',rig);write(stage/gp,geo);write(stage/mp,updated)
        camera=camera_build(root,slug,stage)
        if camera.get('scope_marker_audit',{}).get('status')=='unresolved':
            raise ValueError('Camera refresh unresolved '+slug+': '+str(camera['scope_marker_audit']))
        if selection['dolly_metres']>0 and not camera.get('dolly_runtime',{}).get('focus_binding',{}).get('reference_matrix'):
            raise ValueError('Selected dolly eye requires source-frame focus: '+slug)
        cp=_project_path(Path('native'))/f'{slug}_camera.json';dp=_project_path(Path('display/guns'))/f'{slug}_display.json'
        for rel,value in ((gp,geo),(mp,updated),(cp,camera),(dp,camera_apply(read(assets/dp),camera))):
            queue(assets/rel,value)
            if (out/rel).exists():
                cached=value
                if rel==gp:
                    # Installed and cached meshes may intentionally differ.
                    # Update only the cached eye, never copy installed mesh art.
                    cached=read(out/rel)
                    next(b for b in cached['minecraft:geometry'][0]['bones'] if b['name']=='iron_view').update(mounts['iron_view'])
                queue(out/rel,cached)
        lp=_project_path(Path('native'))/f'{slug}_lens.json'
        if (assets/lp).exists():
            lens=read(assets/lp)
            for layer in lens['layers']:
                if layer.get('aim_anchor'):layer['eye_aligned']=True
            queue(assets/lp,lens)
            if (out/lp).exists():queue(out/lp,lens)
        for path in (assets/'data/guns'/f'{slug}_data.json',resources/'data/destiny2_gunpack/data/guns'/f'{slug}_data.json',out/'data/guns'/f'{slug}_data.json'):
            if path.exists():
                value=read(path);value['projectile_muzzle']=projectile;queue(path,value)
        rows.append(dict(weapon=slug,component=selected['source_component'],before=before,after=eye,
                         previous_scope_eye=bool(original['source'].get('selected_scope_eye')),
                         dolly=camera.get('dolly_runtime')))
    report=dict(weapons=rows,deferred=deferred,files=len(changes),applied=False,meshes_and_animations_changed=False,bb_modified=False)
    write(output/'report.json',report)
    if apply:
        backups=[]
        for i,(path,(digest,value)) in enumerate(changes.items()):
            if sha(path.read_bytes())!=digest:raise ValueError('Resource changed during staging '+str(path))
            backup=output/'before'/f'{i:04d}.json'
            if backup.exists():raise ValueError('Use a fresh output directory')
            backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(path.read_bytes())
            backups.append(dict(path=str(path),backup=str(backup),sha256=digest))
        write(output/'backups.json',backups)
        for path,(_,value) in changes.items():write(path,value)
        report['applied']=True;write(output/'report.json',report)
    print(dict(weapons=len(rows),files=len(changes),applied=apply))
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('resources','index','output'):p.add_argument('--'+name,type=Path,required=True)
    p.add_argument('--apply',action='store_true');p.add_argument('--include-dolly',action='store_true');a=p.parse_args()
    refresh(a.resources,a.index,a.output,a.apply,a.include_dolly)
