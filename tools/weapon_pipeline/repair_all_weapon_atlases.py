"""One installed-weapon pass for material charts, duplication and UV consumers."""
from __future__ import annotations
import argparse
import hashlib
import json
from pathlib import Path
import shutil

from compact_weapon_atlas import compact, read, write
from related_atlas_models import canonical


def sha(path):
    with Path(path).open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def model_hash(path):
    return hashlib.sha256(json.dumps(canonical(read(path)), sort_keys=True).encode()).hexdigest()


def baseline(resources, prior, work):
    previous = read(prior / 'baseline.json')
    result = dict(models={name: model_hash(resources / name) for name in previous['models']},
                  protected={name: sha(resources / name) for name in previous['protected']})
    for path in (resources / 'assets/destiny2_gunpack/models/bedrock').glob('*_grenade.json'):
        result['models'][path.relative_to(resources).as_posix()] = model_hash(path)
    write(work / 'baseline.json', result)


def run(resources, prior, work, slugs=None):
    resources, prior, work = Path(resources).resolve(), Path(prior).resolve(), Path(work).resolve()
    if not (work / 'baseline.json').exists():
        baseline(resources, prior, work)
    rows = read(prior / 'final_status.json')['inventory']
    sources = {r['slug']: r for r in read(prior / 'sources.json')['records']}
    assets = resources / 'assets/destiny2_gunpack'
    results = []
    for row in rows:
        slug = row['slug']
        if slugs and slug not in slugs:
            continue
        folder = work / 'weapons' / slug
        if (folder / 'receipt.json').exists():
            results.append(read(folder / 'receipt.json')); continue
        if not row.get('current_plan'):
            # These legacy atlases do not use the defective per-part exporter.
            # Mountaintop already shares overlapping source crops; Mindbender
            # has one supplied authored atlas, not copied material plates.
            result = dict(slug=slug, status='legacy_existing_single_atlas',
                          source_plan=None, fallback_copies=len(list((assets/'textures/gun/uv').glob(slug+'_opaque_static*'))))
            folder.mkdir(parents=True, exist_ok=True); write(folder/'receipt.json',result)
            results.append(result); print(slug, result['status'], flush=True); continue
        old = read(row['current_plan']); source = Path(sources[slug]['source_root'])
        geometry = read(assets/'geo_models/gun'/(slug+'_geo.json'))
        extent = geometry['minecraft:geometry'][0]['description']
        if [extent['texture_width'], extent['texture_height']] != [old['width'], old['height']]:
            raise ValueError('Installed atlas no longer matches input plan: '+slug)
        tiles = {}
        if any(c['part']['render_stage']=='Decals' for c in old['charts']):
            from source_decal_surface import replacement_tiles
            tiles = replacement_tiles(source/'source',old,material_source=work/'decal-materials/source',native=True)
        output = folder/'resources/assets/destiny2_gunpack'
        new, result = compact(assets,output,slug,old,resources=resources,source=source/'source',decal_tiles=tiles)
        for channels in tiles.values():
            for image in channels.values():image.close()
        (folder/'material_plan.json').write_text(json.dumps(new,ensure_ascii=False,separators=(',',':')),encoding='utf8')
        result.update(status='staged',source_plan=row['current_plan'],source_root=str(source),
                      current_plan=str(folder/'material_plan.json'))
        result['changes'] = [dict(staged=str(p),target=str(resources/p.relative_to(folder/'resources')),
                                  before=sha(resources/p.relative_to(folder/'resources')) if (resources/p.relative_to(folder/'resources')).exists() else None,
                                  sha256=sha(p)) for p in dict.fromkeys(map(Path,result['files']))]
        result['retired'] = [dict(path=p,sha256=sha(p),bytes=Path(p).stat().st_size) for p in result['retired'] if Path(p).is_file()]
        write(folder/'receipt.json',result); results.append(result)
        print(slug, result['before_atlas'], '->', result['atlas'], 'charts',result['charts'],'->',result['packed_charts'],
              'decals',len(result['corrected_decals']),'merged',result['merged_opaque'],flush=True)
    complete=[]
    for row in rows:
        path=work/'weapons'/row['slug']/'receipt.json'
        if path.exists():complete.append(read(path))
    write(work/'staged.json',complete)
    return results


def install(resources, work):
    resources, work = Path(resources).resolve(), Path(work).resolve()
    results = read(work/'staged.json'); seen = set(); changes=[]; retired=[]
    # Validate all source identities once before the first write. A partially
    # staged pass cannot overwrite edits from another task.
    for row in results:
        for change in row.get('changes',[]):
            path=Path(change['target'])
            if str(path) in seen:continue
            seen.add(str(path))
            if not path.is_relative_to(resources):raise ValueError('Destination outside resources')
            if (sha(path) if path.exists() else None)!=change['before']:
                raise ValueError('Concurrent resource edit: '+str(path))
            changes.append(change)
        for item in row.get('retired',[]):
            path=Path(item['path']).resolve()
            if not path.is_relative_to(resources/'assets/destiny2_gunpack/textures/gun/uv'):
                raise ValueError('Retired atlas outside exact UV directory')
            if sha(path)!=item['sha256']:raise ValueError('Retired atlas changed')
            retired.append(item)
    for change in changes:
        target=Path(change['target']);target.parent.mkdir(parents=True,exist_ok=True)
        shutil.copy2(change['staged'],target)
    build=resources.parents[2]/'build/resources/main'
    for item in retired:
        path=Path(item['path']);path.unlink()
        counterpart=build/path.relative_to(resources)
        if counterpart.exists():
            resolved=counterpart.resolve()
            if not resolved.is_relative_to(build.resolve()) or counterpart.is_symlink():raise ValueError('Build atlas path escaped')
            counterpart.unlink()
    before=read(work/'baseline.json')
    errors=[]
    for name, expected in before['models'].items():
        if model_hash(resources/name)!=expected:errors.append(name)
    for name, expected in before['protected'].items():
        if sha(resources/name)!=expected:errors.append(name)
    if errors:raise ValueError('Model/action preservation failed: '+str(errors))
    result=dict(weapons=len(results),changed_resources=len(changes),retired_files=len(retired),
                retired_bytes=sum(r['bytes'] for r in retired),preserved_models=len(before['models']),
                preserved_animation_and_mount_files=len(before['protected']),client_test_run=False)
    write(work/'installed.json',result); print(json.dumps(result),flush=True)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('action',choices=['stage','install'])
    p.add_argument('--resources',type=Path,required=True);p.add_argument('--prior',type=Path)
    p.add_argument('--work',type=Path,required=True);p.add_argument('--slug',action='append')
    args=p.parse_args()
    if args.action=='stage':run(args.resources,args.prior,args.work,args.slug)
    else:install(args.resources,args.work)
