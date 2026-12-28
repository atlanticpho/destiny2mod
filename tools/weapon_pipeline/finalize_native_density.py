"""Finish a preserved density stage and migrate its importer cache coherently.

No animation, socket, display or gameplay output is overwritten. Source binaries
remain untouched. Previous cache files and resource bytes are backed up locally.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,copy,shutil,json,hashlib
from pathlib import Path
from PIL import Image
from source_motion import read,write,sha
from source_sword_visual import references
from shared_textures import install_references
from rebuild_native_density import remap_geo,remap_layer


def run(stage,source,resources,promote=False):
    stage,source,resources=map(lambda p:_project_path(Path(p)).resolve(),(stage,source,resources))
    receipt=read(stage/'receipt.json');slug=receipt['weapon'];out=stage/'converted/current_runtime'
    plan=read(stage/'converted/material_plan.json');old=read(stage/'before_plan.json')
    if source.name!=slug.removeprefix('weapon_'):raise ValueError('Weapon owner mismatch')
    if any(c['crop'][2:]!=c['rect'][2:] for c in plan['charts']):raise ValueError('Resampled source chart')
    source_plan=source/'converted/material_plan.json'
    if promote and sha(source_plan.read_bytes())!=plan['source_plan_sha256']:
        raise ValueError('Importer plan changed; refusing a second or stale migration before modifying resources')
    changes={str(_project_path(Path(c['path'])).resolve()):c for c in receipt['changes']}
    dye_path=out/'textures/gun/uv'/(slug+'.dye.json');dye=read(dye_path)
    dye['texel_density']='source_crop_1_to_1'
    dye['source_hash']=hashlib.sha256(json.dumps({k:v for k,v in dye.items() if k!='source_hash'},sort_keys=True).encode()).hexdigest()
    write(dye_path,dye)
    dye_target=resources/'assets/destiny2_gunpack'/dye_path.relative_to(out)
    backup=stage/'finalize_before_resources'/dye_target.relative_to(resources);backup.parent.mkdir(parents=True,exist_ok=True)
    if dye_target.exists() and not backup.exists():shutil.copy2(dye_target,backup)
    shutil.copy2(dye_path,dye_target);changes[str(dye_target)]=dict(path=str(dye_target),sha256=sha(dye_target.read_bytes()))
    lens=read(out/'native'/(slug+'_lens.json'))
    deps=list(references([read(stage/'converted/source_dye_materials.json')['shared_textures'],lens]))
    install_references(deps,source.parent/'_shared',resources)
    for p in (out/'textures/gun/uv').glob(slug+'*.png'):
        with Image.open(p) as im:
            if im.size!=(plan['width'],plan['height']):continue
        target=resources/'assets/destiny2_gunpack'/p.relative_to(out);key=str(target)
        if key in changes and sha(target.read_bytes())!=changes[key]['sha256']:
            raise ValueError('Production material changed after density build: '+key)
        digest=sha(p.read_bytes())
        if target.exists() and sha(target.read_bytes())!=digest:
            backup=stage/'finalize_before_resources'/target.relative_to(resources)
            backup.parent.mkdir(parents=True,exist_ok=True)
            if not backup.exists():shutil.copy2(target,backup)
        shutil.copy2(p,target);changes[key]=dict(path=key,sha256=digest)
    for ref in deps:
        p=resources/ref['asset'];changes[str(p)]=dict(path=str(p),sha256=sha(p.read_bytes()))
    receipt['changes']=list(changes.values());receipt['dependencies_finalized']=True
    write(stage/'receipt.json',receipt)
    if not promote:return receipt
    before=stage/'before_cache';manifest=[]
    def put(target,payload):
        relative=target.relative_to(source);backup=before/relative
        previous=sha(target.read_bytes()) if target.exists() else None
        if target.exists() and not backup.exists():backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(target,backup)
        target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(payload)
        manifest.append(dict(path=str(target),before=previous,sha256=sha(payload)))
    def put_json(target,doc):
        import json
        put(target,(json.dumps(doc,ensure_ascii=False,indent=2)+'\n').encode('utf8'))
    # Intermediate geometry stays at its existing scale and hierarchy.
    for base in [source/'converted',source/'converted/runtime_visual']:
        g=base/'geo_models/gun'/(slug+'_geo.json')
        if g.exists():put_json(g,remap_geo(read(g),old,plan))
        p=base/'native'/(slug+'_lens.json')
        if p.exists():
            doc=read(p)
            for layer in doc.get('layers',[])+doc.get('distortions',[]):remap_layer(layer,old,plan)
            put_json(p,doc)
    for p in (stage/'converted/textures/gun/uv').glob(slug+'*.png'):
        with Image.open(p) as im:
            if im.size!=(plan['width'],plan['height']):continue
        put(source/p.relative_to(stage),p.read_bytes())
    visual=source/'converted/runtime_visual'
    if visual.exists():
        for p in (out/'textures/gun/uv').glob(slug+'*'):
            if p.suffix=='.png':
                with Image.open(p) as im:
                    if im.size!=(plan['width'],plan['height']):continue
            if p.is_file():put(visual/'textures/gun/uv'/p.name,p.read_bytes())
    for name in ['material_plan.json','material_report.json','source_color_bake.json','source_dye_materials.json']:
        p=stage/'converted'/name
        if p.exists():put(source/p.relative_to(stage),p.read_bytes())
    # The authoritative runtime includes independent thermal surface repairs.
    for row in receipt['changes']:
        p=_project_path(Path(row['path']));assets=resources/'assets/destiny2_gunpack'
        if not p.is_relative_to(assets):continue
        rel=p.relative_to(assets)
        if not (p.name.startswith(slug) or slug in p.parts):continue
        put(source/'converted/current_runtime'/rel,p.read_bytes())
    for name in ['source_sword_visual.json','source_surface_routes.json']:
        p=source/'converted'/name
        if p.exists():
            doc=read(p)
            if 'texture_size' in doc:doc['texture_size']=[plan['width'],plan['height']]
            for r in doc.get('routes',[]):
                c=next((c for c in plan['charts'] if c['entity']==r['entity'] and c['part']['index']==r['part']),None)
                if c is not None:r['rect']=c['rect']
            put_json(p,doc)
    write(stage/'cache_migration.json',dict(weapon=slug,changes=manifest,source_binaries_modified=False))
    return receipt


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('stage');p.add_argument('source');p.add_argument('resources');p.add_argument('--promote',action='store_true');a=p.parse_args()
    result=run(a.stage,a.source,a.resources,a.promote);print(result['weapon'],len(result['changes']),'files finalized',flush=True)
