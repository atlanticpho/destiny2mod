"""Refresh decoded camera curves/focus bindings; never changes meshes or animations."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
from source_motion import read,write,sha
from source_camera import build,apply


def refresh(resources,index,output,install=False):
    assets=_project_path(Path(resources))/'assets/destiny2_gunpack';output=_project_path(Path(output))
    changes={};rows=[]
    for entry in read(index):
        if not entry.get('root'):continue
        root=_project_path(Path(entry['root']));slug=entry['weapon'];out=_project_path(root/'converted/first_person');stage=output/'staged'/slug
        gp=_project_path(Path('geo_models/gun'))/f'{slug}_geo.json';cp=_project_path(Path('native'))/f'{slug}_camera.json';dp=_project_path(Path('display/guns'))/f'{slug}_display.json'
        write(stage/'rig.json',read(out/'rig.json'));write(stage/gp,read(assets/gp))
        report=build(root,slug,stage)
        if report.get('scope_marker_audit',{}).get('status')=='unresolved':
            raise ValueError(slug+': '+str(report['scope_marker_audit']))
        display=apply(read(assets/dp),report)
        for rel,value in ((cp,report),(dp,display)):
            for base in (assets,out):
                path=base/rel
                if not path.exists():raise ValueError('Missing profile '+str(path))
                changes[path]=(sha(path.read_bytes()),value)
        dolly=report.get('dolly_runtime')
        rows.append(dict(weapon=slug,pose_curve=report['camera_pose_curve']['consumer_rva'],
                         dynamic_focus=dolly.get('focus_binding') if dolly else None))
    result=dict(weapons=rows,files=len(changes),applied=False,meshes_changed=False,animations_changed=False)
    write(output/'report.json',result)
    if install:
        backups=[]
        for i,(path,(digest,value)) in enumerate(changes.items()):
            if sha(path.read_bytes())!=digest:raise ValueError('Concurrent change '+str(path))
            backup=output/'before'/f'{i:04d}.json'
            if backup.exists():raise ValueError('Choose a fresh output folder')
            backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(path.read_bytes())
            backups.append(dict(path=str(path),backup=str(backup),sha256=digest))
        write(output/'backups.json',backups)
        for path,(_,value) in changes.items():write(path,value)
        result['applied']=True;write(output/'report.json',result)
    print(dict(weapons=len(rows),dynamic_focus=sum(r['dynamic_focus'] is not None for r in rows),applied=install))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('resources','index','output'):p.add_argument('--'+name,required=True,type=Path)
    p.add_argument('--apply',action='store_true');a=p.parse_args()
    refresh(a.resources,a.index,a.output,a.apply)
