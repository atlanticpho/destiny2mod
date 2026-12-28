"""Stage all installed weapons' owned ADS actions, preserving other resources."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
from source_motion import read,write,sha
from source_ads_fire_native import build


def refresh(resources,inventory,output,apply=False):
    resources=_project_path(Path(resources));output=_project_path(Path(output));assets=resources/'assets/destiny2_gunpack'
    if apply and (output/'backups.json').exists():raise ValueError('Use a fresh output directory')
    weapons=read(inventory)['weapons'];rows=[];changes={}
    expected={p.stem.removesuffix('_inventory') for p in (assets/'native').glob('*_inventory.json')}
    if {w['weapon'] for w in weapons}!=expected:raise ValueError('Inventory coverage changed')
    for weapon in weapons:
        slug=weapon['weapon'];root=_project_path(Path(weapon['root']))
        cache=_project_path(root/'converted/first_person')
        if not (cache/'rig.json').exists():cache=_project_path(root/'converted')
        for label,base in [('installed',assets),('cache',cache)]:
            stage=output/'stage'/slug/label
            for rel in [f'animations/{slug}.animation.json',f'native/{slug}_runtime.json']:
                write(stage/rel,read(base/rel))
            write(stage/'rig.json',read(cache/'rig.json'))
            evidence=build(root,slug,stage)
            for rel in [f'animations/{slug}.animation.json',f'native/{slug}_runtime.json']:
                target=base/rel
                changes[target]=(sha(target.read_bytes()),(stage/rel).read_bytes())
        rows.append(dict(weapon=slug,source_action=evidence['source_selection'].get('source_action_hash'),
            clips=[c['tag'] for c in evidence['clips']],status=evidence['status'],
            accepted_controls=[c['provenance']['accepted_controls'] for c in evidence['clips']]))
        print(slug,evidence['status'],rows[-1]['clips'],flush=True)
    report=dict(weapons=rows,files=len(changes),applied=False,full_dynamic_layers_applied=False)
    write(output/'report.json',report)
    if apply:
        for path,(digest,_) in changes.items():
            if sha(path.read_bytes())!=digest:raise ValueError('Changed during staging: '+str(path))
        backups=[]
        for i,(path,(digest,data)) in enumerate(changes.items()):
            backup=output/'before'/f'{i:04d}.json';backup.parent.mkdir(parents=True,exist_ok=True)
            backup.write_bytes(path.read_bytes())
            backups.append(dict(path=str(path),backup=str(backup),before_sha256=digest,after_sha256=sha(data)))
        write(output/'backups.json',backups)
        for path,(_,data) in changes.items():path.write_bytes(data)
        report['applied']=True;write(output/'report.json',report)
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('resources','inventory','output'):p.add_argument('--'+name,required=True,type=Path)
    p.add_argument('--apply',action='store_true');a=p.parse_args()
    refresh(a.resources,a.inventory,a.output,a.apply)
