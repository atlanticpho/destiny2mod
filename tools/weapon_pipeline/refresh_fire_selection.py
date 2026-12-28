"""Refresh installed fire selection from owned branches and the MC trigger input.

Retains geometry, other actions and each export cache's own animation tracks.
Stages all changes and backs up every destination before applying.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
from pathlib import Path
from source_motion import read,write,sha
from source_player_runtime import choose_branch
from decode_action_selectors import select,fnv
from source_ads_fire import build as build_ads


def refresh(resources,index,output,apply=False):
    if apply and (output/'backups.json').exists():raise ValueError('Use a new output directory to preserve backups')
    assets=resources/'assets/destiny2_gunpack';changes={};rows=[]
    def queue(path,value):changes[path]=(sha(path.read_bytes()) if path.exists() else None,value)
    for row in read(index):
        slug=row['weapon'];path=assets/'native'/f'{slug}_runtime.json'
        if not row.get('root') or not path.exists():continue
        runtime=read(path);evidence=runtime.get('action_evidence',{}).get('shoot')
        if not evidence or not evidence.get('alternatives'):continue
        data=read(assets/'data/guns'/f'{slug}_data.json');mode=data['fire_mode'][0]
        variants=[dict(status='selectable',runtime_conditions={k:v for k,v in a['context'].items() if k not in runtime['context']},choices=a['choices']) for a in evidence['alternatives']]
        scores={c['clip']:a['boundary_score'] for a in evidence['alternatives'] for c in a['choices']}
        picked,alternatives=choose_branch('fire',variants,runtime['context'],lambda clip,action:scores[clip],runtime['action_contexts']['idle'],mode)
        if picked['choices']==evidence['candidates']:continue
        previous=copy.deepcopy(evidence['candidates'])
        root=_project_path(Path(row['root']));cached=_project_path(root/'converted/first_person')
        original=next(a for a in runtime['selectors']['actions'] if a['action_hash']==fnv('fire'))
        selected=select(original,{int(k):v for k,v in picked['context'].items()}, {int(k):v for k,v in runtime['selectors']['token_registry'].items()})
        if selected['choices']!=picked['choices']:raise ValueError('Source selector mismatch '+slug)
        runtime['action_contexts']['fire']={k:v for k,v in picked['context'].items() if k not in runtime['context']}
        runtime['action_evidence']['shoot'].update(context=picked['context'],path=selected['path'],candidates=picked['choices'],alternatives=alternatives,
            mc_trigger_mode=mode,input_policy='MC trigger mode / combat / holding-context continuity / source pose boundary')
        names=['native.'+c['clip'].lower() for c in picked['choices']]
        runtime['required_clips']=sorted(set(runtime['required_clips'])|set(names))
        for label,base in [('installed',assets),('cache',cached)]:
            stage=output/'staged'/slug/label
            document=read(base/'animations'/f'{slug}.animation.json')
            document['animations']['shoot']=dict(document['animations'][names[0]],loop=False)
            write(stage/'animations'/f'{slug}.animation.json',document)
            write(stage/'native'/f'{slug}_runtime.json',runtime)
            write(stage/'native'/f'{slug}_mounts.json',read(base/'native'/f'{slug}_mounts.json'))
            write(stage/'rig.json',read(cached/'rig.json'))
            build_ads(root,slug,stage)
            for rel in [f'animations/{slug}.animation.json',f'native/{slug}_runtime.json']:
                queue(base/rel,read(stage/rel))
        seconds=document['animations']['shoot']['animation_length']
        for base in [assets,resources/'data/destiny2_gunpack',cached]:
            p=base/'data/guns'/f'{slug}_data.json'
            if p.exists():
                d=read(p);d['native_fire_recovery_ticks']=round(seconds*20);queue(p,d)
        rows.append(dict(weapon=slug,mode=mode,before=previous,after=picked['choices'],seconds=seconds))
    report=dict(weapons=rows,files=len(changes),applied=False)
    write(output/'report.json',report)
    if apply:
        backups=[]
        for i,(p,(digest,value)) in enumerate(changes.items()):
            if (sha(p.read_bytes()) if p.exists() else None)!=digest:raise ValueError('Changed during staging '+str(p))
            b=output/'before'/f'{i:04d}.json';b.parent.mkdir(parents=True,exist_ok=True)
            if p.exists():b.write_bytes(p.read_bytes())
            backups.append(dict(path=str(p),backup=str(b),sha256=digest))
        write(output/'backups.json',backups)
        for p,(_,value) in changes.items():write(p,value)
        report['applied']=True;write(output/'report.json',report)
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('resources','index','output'):p.add_argument('--'+name,type=Path,required=True)
    p.add_argument('--apply',action='store_true');a=p.parse_args()
    print(refresh(a.resources,a.index,a.output,a.apply))
