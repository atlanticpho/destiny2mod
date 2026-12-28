"""Publish all requested identities in one retained resource rollback owner."""
import argparse,json,math
from pathlib import Path
from source_motion import read,write,sha
from package_current_weapon import plan_install
from resource_install import serialized_install,commit,verify_owned_replacements
from managed_research import reserve_backup,finish_backup

def validate_gun_bounds(model, owner):
    for part in model["minecraft:geometry"]:
        description=part["description"]
        bounds=description.get("visible_bounds_offset")
        if not (isinstance(bounds,list) and len(bounds)==3 and all(math.isfinite(v) for v in bounds)):
            raise ValueError(f"{owner} has no valid three-axis visible_bounds_offset")
        for key in ("visible_bounds_width","visible_bounds_height","texture_width","texture_height"):
            if not math.isfinite(description[key]) or description[key]<=0:
                raise ValueError(f"{owner} invalid {key}")

@serialized_install
def install(root,resources):
    root=Path(root);resources=Path(resources);batch=root/'batch-install';shared={};baseline={};copies=[];reports=[];plans=[]
    def merged(path,default):
        if path not in shared:
            payload=path.read_bytes()if path.exists()else None
            baseline[path.resolve()]=sha(payload)if payload is not None else None
            shared[path]=json.loads(payload.decode('utf-8-sig'))if payload else default
        return shared[path]
    for row in read(batch/'weapon-baseline-index.json'):
        ident=row['inventory_hash'];owner=root/str(ident);out=owner/'converted/current_runtime';state=read(owner/'action-preparation.json')if (owner/'action-preparation.json').exists()else{}
        native=(state.get('state')=='assembled' or not state and (out/'current_package.json').exists())
        if native:
            plan=plan_install(owner,resources,shared,baseline);plans.append(plan);copies.extend(plan['copies'])
            reports.append(dict(inventory_hash=ident,mode='current_native_actor',remaining=plan['report'].get('remaining',[])))
        else:
            source=Path(row['resources']);selected=[(p,resources/p.relative_to(source))for p in source.rglob('*')if p.is_file()]
            copies.extend(selected);baseline.update(verify_owned_replacements(selected,[]))
            registry=merged(resources/'assets/destiny2mod/generated_weapons.json',[])
            if any(r['id']==row['id']for r in registry):raise ValueError('Existing weapon must use its owned update route: '+row['id'])
            registered=dict(id=row['id'],gun_id='destiny2_gunpack:'+row['id'],rarity=row['rarity'])
            if row['type']=='sword':registered['type']='sword'
            registry.append(registered)
            for locale,key in [('zh_cn','name'),('en_us','english_name')]:
                language=merged(resources/'assets/destiny2_gunpack/lang'/f'{locale}.json',{})
                language.update({f'destiny2_gunpack.gun.{row["id"]}.name':row[key],f'item.destiny2mod.{row["id"]}_gun':row[key],f'destiny2_gunpack.gun.{row["id"]}.desc':''})
            reports.append(dict(inventory_hash=ident,mode=row['mode'],remaining=row['remaining']))
    for path,target in copies:
        if "geo_models/gun/" in target.as_posix() and target.suffix==".json":
            validate_gun_bounds(read(path),path)
    source=batch/'resources'
    for path in source.rglob('*'):
        if not path.is_file():continue
        target=resources/path.relative_to(source)
        if path.relative_to(source).as_posix()=='assets/destiny2mod/mobility/emote_actions.json':
            existing=merged(target,dict(schema=1,actions=[]));known={a['id']:a for a in existing['actions']}
            for action in read(path)['actions']:
                if action['id'] in known:
                    if known[action['id']]!=action:raise ValueError('Existing emote action changed')
                else:existing['actions'].append(action)
        else:
            copies.append((path,target));baseline.update(verify_owned_replacements([(path,target)],[]))
    catalogue=read(source/'assets/destiny2mod/collections/catalogue.json')
    atlas=merged(resources/'assets/minecraft/atlases/blocks.json',{'sources':[]})
    for resource in sorted({row['icon'].replace(':textures/',':').removesuffix('.png') for row in catalogue}):
        sprite=dict(type='minecraft:single',resource=resource,sprite=resource)
        if sprite not in atlas['sources']:atlas['sources'].append(sprite)
    for locale,key in [('zh_cn','name'),('en_us','englishName')]:
        language=merged(resources/'assets/destiny2mod/lang'/f'{locale}.json',{})
        language.update({f'item.destiny2mod.{r["id"]}':r[key]for r in catalogue})
    # Freeze the concrete plan before reserving the authorized fourth backup.
    report=dict(weapons=reports,collection=read(batch/'collection-package.json'),requested_weapons=len(reports),collection_identities=len(catalogue),runtime_installed=False,client_verified=False)
    write(batch/'installation-plan.json',dict(**report,files=len(copies),shared_files=len(shared)))
    backup=batch/'resource-rollback';token=reserve_backup(backup)
    try:rows=commit(copies,shared,resources,backup,expected_before=baseline)
    finally:
        if backup.exists() and token:
            token[0].complete(token[1],disposable=False);token[0].pin(token[1])
    report.update(runtime_installed=True,backup=str(backup),backup_reservation=token[1] if token else None,transaction=str(backup/'transaction.json'),installed_files=len(rows),native_actor_weapons=sum(r['mode']=='current_native_actor'for r in reports))
    write(batch/'installed.json',report)
    for plan in plans:
        write(plan['out']/'current_install.json',dict(plan['report'],installed=True,backup=str(backup),transaction=str(backup/'transaction.json'),installed_files=[dict(path=str(d),sha256=sha(d.read_bytes()))for _,d in plan['copies']]))
    print('BATCH_INSTALLED',len(reports),len(catalogue),'native actors',report['native_actor_weapons'],'files',len(rows),flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('resources',type=Path);a=p.parse_args();install(a.root,a.resources)
