"""Recompile all installed source-backed optics with geometry/UV guards."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
from pathlib import Path
import shutil
import numpy as np
from source_motion import read,write
from source_lens_runtime import build
from shared_textures import install_references
from repack_installed_atlas import remap_lens

def references(value):
    if isinstance(value,dict):
        if 'content_sha256' in value:yield value
        else:
            for v in value.values():yield from references(v)
    elif isinstance(value,list):
        for v in value:yield from references(v)

def rebuild(repo, inventory, output, install=False):
    resources=_project_path(repo/'src/main/resources');assets=resources/'assets/destiny2_gunpack';results=[]
    for row in read(inventory):
        slug=row['weapon'];result=dict(weapon=slug,name=row['name'])
        try:
            if not row['root']:
                result['status']='legacy_source_layout';continue
            root=_project_path(Path(row['root']));report=build(root,slug)
            profile=read(_project_path(root/'converted/first_person/native'/f'{slug}_lens.json'))
            before=read(_project_path(root/'converted/first_person/geo_models/gun'/f'{slug}_geo.json'))
            after=read(assets/'geo_models/gun'/f'{slug}_geo.json')
            old={b['name']:b for g in before['minecraft:geometry'] for b in g['bones']}
            new={b['name']:b for g in after['minecraft:geometry'] for b in g['bones']}
            uv_changed=False
            for layer in profile['layers']:
                for name in layer['bones']:
                    a=old[name]['poly_mesh'];b=new[name]['poly_mesh']
                    if a['polys']!=b['polys'] or not np.allclose(a['positions'],b['positions'],atol=1e-5):
                        raise ValueError('Installed optical geometry differs: '+name)
                    uv_changed|=not np.allclose(a['uvs'],b['uvs'],atol=1e-9)
            if uv_changed:profile=remap_lens(profile,before,after)
            staged=output/'profiles'/f'{slug}_lens.json';write(staged,profile)
            if install:
                dst=assets/'native'/staged.name;backup=output/'before'/staged.name
                if dst.exists() and not backup.exists():
                    backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(dst,backup)
                refs=list(references(profile))
                shared=read(_project_path(root/'converted/source_lens_assets.json'))['shared_root'] if refs else None
                if refs:install_references(refs,shared,resources)
                shutil.copy2(staged,dst)
            optics=set(row.get('selected_optics',[]))
            result.update(status='installed' if install else 'staged',layers=len(profile['layers']),
                          variants=sorted({l['gear_variant'] for l in profile['layers'] if 'gear_variant' in l}),
                          anchor=any(l.get('aim_anchor') for l in profile['layers']),uv_remapped=uv_changed,
                          gaps=[g for g in report['gaps'] if g.get('entity') in optics or g.get('stage')=='optical_alignment'])
        except Exception as e:result.update(status='error',error=str(e))
        finally:
            results.append(result);print(json.dumps(result,ensure_ascii=False),flush=True)
            write(output/'report.json',results)
    return results

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--repo',type=Path,default=Path.cwd())
    p.add_argument('--inventory',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    p.add_argument('--install',action='store_true');a=p.parse_args();rebuild(a.repo,a.inventory,a.output,a.install)
