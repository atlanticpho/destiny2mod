"""Apply the approved rarity policy to installed guns with owned source bases.

Only damage fields and conversion provenance change. Converted workbench copies
are kept in sync so reinstalling the same weapon cannot restore old MC values.
"""
import argparse
import json
from pathlib import Path
import uuid

from rarity_damage import apply
from source_gameplay import inspect


def read(path):
    return json.loads(Path(path).read_text(encoding='utf-8-sig'))


def encoded(data):
    return json.dumps(data,ensure_ascii=False,indent=2,allow_nan=False)+'\n'


def update(data, report, item):
    result=apply(report,item,data)
    if result['installed'] and 'source_gameplay' in data:
        provenance=data['source_gameplay']
        provenance['damage_conversion']=result
        provenance['damage_provenance']='user_rarity_policy_on_native_base'
        fields=provenance.setdefault('installed_fields',[])
        for name in ('bullet.damage',*(['bullet.extra_damage.head_shot_multiplier']
                    if result['precision_source']=='native_scalar' else [])):
            if name not in fields:fields.append(name)
    return result


def install(resources,workbench,output):
    resources,workbench,output=map(Path,(resources,workbench,output))
    edits={};rows=[];cache={}
    for path in sorted((resources/'data/destiny2_gunpack/data/guns').glob('*_data.json')):
        data=read(path);ident=data.get('source_inventory_hash');latest=workbench/str(ident)/'latest.json'
        if ident is None or not latest.exists():
            rows.append(dict(gun=path.stem,status='missing_source_identity',installed=False));continue
        if ident not in cache:
            root=Path(read(latest)['root']);item=read(root/'api_inventory.json')
            if item['hash']!=ident:raise ValueError('Workbench inventory identity mismatch')
            cache[ident]=(root,item,inspect(root,item))
        root,item,report=cache[ident]
        before=data['bullet']['damage'];result=update(data,report,item)
        rows.append(dict(gun=path.stem,source_inventory_hash=ident,before=before,**result))
        if not result['installed']:continue
        destinations=[path,resources/'assets/destiny2_gunpack/data/guns'/path.name,
                      root/'converted/first_person/data/guns'/path.name,
                      root/'converted/data/guns'/path.name]
        for dest in destinations:
            if not dest.exists():continue
            current=read(dest)
            if current.get('source_inventory_hash')!=ident:raise ValueError('Gun data identity mismatch: '+str(dest))
            update(current,report,item);edits[dest]=encoded(current)
        report_path=root/'converted/source_gameplay.json'
        if report_path.exists():
            current=read(report_path);current['damage_conversion']=result
            fields=current.setdefault('installed_fields',[])
            for field in data.get('source_gameplay',{}).get('installed_fields',[]):
                if field not in fields:fields.append(field)
            current['remaining']=[r for r in current.get('remaining',[]) if r!='PvE/PvP target damage and scaling']
            edits[report_path]=encoded(current)
    # Validate all inputs before the first edit and save exact previous bytes.
    output.mkdir(parents=True,exist_ok=True)
    backup=output/('backup_'+uuid.uuid4().hex[:12]);backup.mkdir()
    manifest=[]
    for index,(path,text) in enumerate(edits.items()):
        stored=backup/f'{index:03d}.json';stored.write_bytes(path.read_bytes())
        manifest.append(dict(path=str(path.resolve()),backup=str(stored.resolve())))
    (backup/'manifest.json').write_text(encoded(manifest),encoding='utf-8')
    for path,text in edits.items():path.write_text(text,encoding='utf-8')
    result=dict(policy='rarity_damage_v1',installed=sum(r['installed'] for r in rows),
                unchanged=sum(not r['installed'] for r in rows),files=len(edits),backup=str(backup),guns=rows)
    (output/'installation.json').write_text(encoded(result),encoding='utf-8')
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for key in ('resources','workbench','output'):p.add_argument('--'+key,type=Path,required=True)
    a=p.parse_args();r=install(a.resources,a.workbench,a.output)
    print(json.dumps({k:v for k,v in r.items() if k!='guns'},ensure_ascii=False))
