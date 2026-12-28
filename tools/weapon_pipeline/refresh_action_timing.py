"""Surgical installed action-time refresh; never rerun geometry/material export."""
import argparse
from pathlib import Path
from source_motion import read,write,sha
from source_gameplay import inspect
from source_action_timing import apply

ROOT=Path(__file__).resolve().parents[2]

def owned_run(slug,data,workbench):
    parent=workbench/slug.removeprefix('weapon_');expected=data.get('source_perk_stats',{}).get('source',{})
    candidates=[]
    latest=parent/'latest.json'
    if latest.is_file():candidates.append(Path(read(latest)['root']))
    runs=parent/'runs'
    if runs.is_dir():candidates.extend(sorted(runs.iterdir(),reverse=True))
    for path in dict.fromkeys(candidates):
        item=path/'api_inventory.json'
        if not item.is_file() or not (path/'source/components.json').is_file():continue
        if str(read(item)['hash'])!=slug.removeprefix('weapon_'):continue
        if expected:
            raw=path/'source/raw'/(expected['component']+'.bin')
            if not raw.is_file() or sha(raw.read_bytes())!=expected['sha256']:continue
        return path
    return None

def run(output,workbench,install=False):
    rows=[];output.mkdir(parents=True,exist_ok=True)
    for path in sorted((ROOT/'src/main/resources/data/destiny2_gunpack/data/guns').glob('weapon_*_data.json')):
        data=read(path);slug=path.stem.removesuffix('_data')
        if data.get('source_sword'):continue
        root=owned_run(slug,data,workbench)
        if root is None:rows.append(dict(weapon=slug,status='missing_owned_run'));continue
        item=read(root/'api_inventory.json');report=inspect(root,item)
        expected=data.get('source_perk_stats',{}).get('source',{})
        if expected and report.get('selected_group')!=expected.get('group'):
            raise ValueError('Installed action timing group differs from current owned source: '+slug)
        original=dict(data);before=data.get('aim_time');result=apply(report,data,item)
        row=dict(weapon=slug,root=str(root),before_seconds=before,
                 after_seconds=data.get('aim_time'),status='installed' if result and result['actions'] else 'unresolved')
        if result and result['actions']:
            row['actions']={key:r['seconds'] for key,r in result['actions'].items()}
            row['source']=result['source']
            allowed={'aim_time','draw_time','put_away_time','source_perk_stats','source_action_timing'}
            assert {k:v for k,v in data.items() if k not in allowed}=={k:v for k,v in original.items() if k not in allowed}
            variants=[path,ROOT/f'src/main/resources/assets/destiny2_gunpack/data/guns/{slug}_data.json',
                root/f'converted/first_person/data/guns/{slug}_data.json',root/f'resourcepack/data/destiny2_gunpack/data/guns/{slug}_data.json',
                root/f'resourcepack/assets/destiny2_gunpack/data/guns/{slug}_data.json']
            row['updated_paths']=[]
            if install:
                for target in dict.fromkeys(variants):
                    if target.exists():
                        previous=read(target)
                        for key in allowed:previous[key]=data[key]
                        write(target,previous);row['updated_paths'].append(str(target))
            write(output/(slug+'.json'),result)
        rows.append(row)
    receipt=dict(schema=1,installed=install,weapons=rows,counts={status:sum(r['status']==status for r in rows) for status in set(r['status'] for r in rows)})
    write(output/'audit.json',receipt);return receipt

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--output',type=Path,required=True)
    parser.add_argument('--workbench',type=Path,default=Path('E:/A1/weapons/workbench'));parser.add_argument('--install',action='store_true')
    args=parser.parse_args();receipt=run(args.output,args.workbench,args.install);print(receipt['counts'])
