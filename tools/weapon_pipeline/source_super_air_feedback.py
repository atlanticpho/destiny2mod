"""Convert actual Solar held-category air choices with their own TP holds.

Input selection is the retained current actor bank's explicit category path.
The held sockets use the existing, explicitly labelled MC contact adapter.
No FP body or replacement animation keys are admitted.
"""
import argparse,json,shutil,sqlite3,struct,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline')]
from export_catalog_body_actions import Exporter
from catalog_body_actions import EV,ASSETS,read,write,digest
from inspect_clips import inspect
from decode_action_selectors import decode,decode_registry,fnv,select
from trace_action_graph import typed
from trace_player import u32

def sex_selections(bindings):
    raw=EV/'raw';bank=(raw/'80C2FF98.bin').read_bytes();rows=[]
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    for i,o in enumerate(typed(bank,0x58,48,0x80808BDE)):
        key=f'{struct.unpack_from("<Q",bank,o+32)[0]:016X}'
        found=set(db.execute('SELECT hash32,class FROM hash64 WHERE hash64=?',(key,)))
        tag,kind=next(iter(found)) if len(found)==1 else (0,0)
        rows.append(dict(row=i,bank_offset=o,hash64=key,clip=f'{tag:08X}' if kind==0x80808BE0 else None))
    registry=decode_registry((raw/'80C2FF9B.bin').read_bytes(),{})
    selectors={r['action_hash']:r for r in decode((raw/'80C2FF9C.bin').read_bytes(),rows,{})}
    proof={}
    for p in bindings:
        inputs={int(k):v for k,v in p['source_context'].items()};out={}
        for sex in ('male','female'):
            context={**inputs,21:fnv(sex)}
            out[sex]={name:select(selectors[fnv(name)],context,registry) for name in p['actions']}
        for name,selection in p['actions'].items():
            if not out['male'][name]['choices']==out['female'][name]['choices']==selection['choices']:
                raise ValueError('Sex-dependent super air choice '+p['context']+':'+name)
        proof[p['context']]=out
    return proof

def run(out,image,bootstrap):
    bindings=read(out/'super_air_bindings.json');ground=read(out/'super_ground_bindings.json')
    variants=sex_selections(bindings);write(out/'super_air_sex_selection.json',variants)
    bases={p['context']:p['standing'] for p in ground if not p['context'].endswith('_crouch')}
    wanted={c['clip'] for p in bindings for a in p['actions'].values() for c in a['choices']}
    receipts={r['hash'].upper():r for r in read(out/'extraction_receipt.json')}
    for folder in (EV/'raw',EV/'native_locomotion_extended_20261012/clips_raw',EV/'native_locomotion_20261011/clips_raw',EV/'native_equipment_20261012/raw'):
        for manifest in folder.glob('extraction_*.json'):
            for r in read(manifest):
                tag=r.get('hash','').upper();path=folder/(tag+'.bin')
                if tag in wanted and path.exists() and r.get('status')=='extracted':
                    if digest(path)!=r['sha256']:raise ValueError('Original source receipt changed '+tag)
                    shutil.copyfile(path,out/'raw'/(tag+'.bin'));receipts[tag]=r
    if wanted-set(receipts):raise ValueError('Missing original super air sources '+','.join(wanted-set(receipts)))
    write(out/'extraction_receipt.json',list(receipts.values()))
    exporter=Exporter(out,image,bootstrap);profiles=[]
    for p in bindings:
        actions={};context=p['context'];base=bases[context]
        inventory=next(g['inventory_hash'] for g in ground if g['context']==context)
        for name,selection in p['actions'].items():
            if len(selection['choices'])!=1:raise ValueError('Ambiguous original super air choice')
            tag=selection['choices'][0]['clip'];header=inspect((out/'raw'/(tag+'.bin')).read_bytes(),tag)
            converted=exporter.convert('super_'+str(inventory),base,tag)
            clip='airborne_super/native_245048_super_air_'+tag.lower()+'_'+str(inventory)
            write(ASSETS/'guardian_animations'/(clip+'.json'),read(ASSETS/'guardian_animations'/(converted['clip']+'.json')))
            actions[name]=dict(clip=clip,source_end_ticks=converted['end'],source_loop_raw=header['loop_raw'],
                loop_closure_ticks=20/30 if header['loop_raw']==1 else 0,native_composition=True,source_actor='80C304B0',
                source_clip=tag,source_sha256=digest(out/'raw'/(tag+'.bin')),source_base=base)
        profiles.append(dict(context=context,sex_static_probes_agree=True,actions=actions,source_binding=p,sex_source_selections=variants[context],
            target_policy='MC accepted held-actor contacts; original TP compositor and auxiliary IK'))
    target=ASSETS/'guardian_airborne_profiles.json';manifest=read(target);keys={p['context'] for p in profiles}
    manifest['profiles']=[p for p in manifest['profiles'] if p['context'] not in keys]+profiles;write(target,manifest)
    write(out/'super_air_runtime_export.json',dict(profiles=profiles,tests_run=False,game_launched=False))
    print(json.dumps(dict(profiles=len(profiles),clips=len(exporter.finished),tests_run=False)))

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--out',type=Path,required=True);p.add_argument('--image',type=Path,required=True);p.add_argument('--bootstrap',type=Path,required=True)
    a=p.parse_args();run(a.out,a.image,a.bootstrap)
