"""Freeze the authorized Renegades/Equilibrium roster and extract current source assets.

This entry deliberately does not call the retired whole-weapon conversion or install routes.
API stat ratings and source meshes are not executable heat tuning or accepted game delivery.
"""
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import subprocess
import time

ROSTER = [
    (3146657388, 'renegades', [1872906663]),
    (3146657389, 'renegades', [2462965802]),
    (3984776322, 'renegades', [2023002233]),
    (1419158093, 'renegades', [2770035786]),
    (2819552809, 'renegades', [2659286158]),
    (3210792817, 'renegades_tutorial', [1229624538]),
    (1863583117, 'equilibrium', []),
    (2873508409, 'equilibrium', []),
    (71057630, 'equilibrium', []),
    (4062069077, 'equilibrium', []),
    (954563454, 'equilibrium', []),
    (3049715579, 'renegades_exotic', []),
    (1685137410, 'equilibrium_exotic', []),
    (4284533075, 'renegades_exotic', []),
    (1085743380, 'renegades_sword', []),
]
DYNAMIC = {1442784346, 2331097520, 4108848057, 1406835319, 1611330137}
BALANCED = {3771737927, 1002219198, 2732952950, 2167115920}


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--catalog',type=Path,required=True)
    parser.add_argument('--output',type=Path,required=True)
    parser.add_argument('--extract',action='store_true')
    parser.add_argument('--powershell',default='pwsh')
    args=parser.parse_args();repo=Path(__file__).resolve().parents[2]
    db=sqlite3.connect(args.catalog.resolve().as_uri()+'?mode=ro',uri=True)
    version=dict(db.execute('SELECT key,value FROM metadata'))['manifest_version']
    report={'schema':1,'date':'2026-10-18','manifest_version':version,
        'sources':['https://www.bungie.net/7/en/News/Article/twid_11_06_2025',
                   'https://www.bungie.net/7/en/News/Article/twid_11_26_2025',
                   'https://www.bungie.net/7/en/News/Article/twid_12_11_2025'],
        'weapons':[], 'installed':False,'client_validated':False,
        'blockers':['PIPE-02: whole current clip selection/blend/aux composition unavailable',
                    'Native heat timing, stat curves, battery/perk modifiers and HUD ownership need decoding',
                    'Exotic gameplay and owned animation/effect dispatch not integrated']}
    for ident,origin,aliases in ROSTER:
        row=db.execute('SELECT data FROM weapons WHERE hash=?',(str(ident),)).fetchone()
        if row is None:raise ValueError(f'Missing official definition {ident}')
        item=json.loads(row[0]);selected=[]
        for socket in item['sockets']:
            for plug in socket['plugs']:
                if isinstance(plug,int):
                    raw=db.execute('SELECT data FROM plugs WHERE hash=?',(str(plug),)).fetchone()
                    if raw is None:raise ValueError(f'Missing plug {plug}')
                    plug=json.loads(raw[0])
                if plug['hash']==socket['initial']:selected.append(plug)
            socket['plugs']=[json.loads(db.execute('SELECT data FROM plugs WHERE hash=?',(str(p),)).fetchone()[0]) if isinstance(p,int) else p for p in socket['plugs']]
        frames=[p for p in selected if p['hash'] in DYNAMIC|BALANCED]
        exotic=item['tier']==6
        sword=item['type']==18
        if not exotic and not sword and len(frames)!=1:raise ValueError(f'Not a single selected heat intrinsic: {ident}')
        root=args.output/str(ident);write(root/'api_inventory.json',item)
        entry={'inventory_hash':ident,'name':item['name'],'english_name':item['english_name'],
               'origin':origin,'aliases':aliases,'exotic':exotic,
               'heat_archetype':None if exotic or sword else 'dynamic' if frames[0]['hash'] in DYNAMIC else 'balanced',
               'selected_intrinsics':[p for p in selected if p.get('category')=='intrinsics'],
               'selected_traits':[p for p in selected if p.get('category','').endswith('traits') or p.get('category')=='frames'],
               'source_directory':str(root/'source'),'extracted':False,'converted':False,'installed':False,'client_validated':False}
        report['weapons'].append(entry)
        write(args.output/'roster.json',report)
        if args.extract:
            receipt=root/'extraction_receipt.json'
            if receipt.exists():
                old=json.loads(receipt.read_text(encoding='utf-8'))
                if old.get('success') and all((root/'source'/p).is_file() and hashlib.sha256((root/'source'/p).read_bytes()).hexdigest()==digest for p,digest in old['source_sha256'].items()):
                    entry['extracted']=True;entry['receipt']=str(receipt);continue
                raise ValueError(f'Existing extraction changed; preserve it and choose a fresh output: {root}')
            print(f"EXTRACT {ident} {item['english_name']}",flush=True)
            with (root/'extraction.log').open('w',encoding='utf-8') as log:
                process=subprocess.run([args.powershell,'-NoProfile','-File',str(repo/'tools/weapon_pipeline/charm_bridge.ps1'),
                    '-Action','extract','-InventoryHash',str(ident),'-OutputDirectory',str(root/'source')],
                    cwd=repo,stdout=log,stderr=subprocess.STDOUT)
            files={p.relative_to(root/'source').as_posix():hashlib.sha256(p.read_bytes()).hexdigest()
                   for p in sorted((root/'source').rglob('*')) if p.is_file()}
            success=process.returncode==0 and all(p in files for p in ('catalog.json','models.json','components.json','sounds.json','skeleton.json'))
            write(receipt,{'inventory_hash':ident,'success':success,'exit_code':process.returncode,'time':time.time(),
                           'source_sha256':files,'raw_extraction_only':True,'converted':False,'installed':False})
            entry['extracted']=success;entry['receipt']=str(receipt)
            print(f"RESULT {ident} extracted={success} files={len(files)}",flush=True)
        write(args.output/'roster.json',report)
    write(args.output/'roster.json',report)
    print(f"Roster: {len(report['weapons'])}; heat: 11; exotic: 3; installed: 0",flush=True)


if __name__=='__main__':main()
