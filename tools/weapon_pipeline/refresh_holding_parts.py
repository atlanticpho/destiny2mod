"""Reapply verified static equipped-part composition to installed source exports."""
import argparse
import copy
from pathlib import Path
from source_motion import read,write,sha
from source_holding_parts import compose


def refresh(resources,index,output,apply=False):
    if apply and (output/'backups.json').exists():raise ValueError('Use a new output directory to preserve backups')
    assets=resources/'assets/destiny2_gunpack';changes={};rows=[]
    def queue(p,v):changes[p]=(sha(p.read_bytes()),v)
    for row in read(index):
        if not row.get('root'):continue
        slug=row['weapon'];root=Path(row['root']);out=root/'converted';cached=out/'first_person'
        if not (cached/'rig.json').exists():continue
        selectors=read(out/'native'/f'{slug}_player_selectors.json');rig=read(cached/'rig.json')
        runtime_path=assets/'native'/f'{slug}_runtime.json'
        if not runtime_path.exists():continue
        runtime=read(runtime_path);proof=[];changed=[];native_digest=None
        for p in [assets/'animations'/f'{slug}.animation.json',cached/'animations'/f'{slug}.animation.json',cached/'animations'/f'{slug}_native.animation.json']:
            if not p.exists():continue
            doc=read(p);anims,corrections=compose(doc['animations'],selectors,rig)
            # Aliases are exported for previews/other consumers. Keep their own
            # roots/arms/events and synchronize only corrected part channels.
            parts={e['bone'] for e in runtime.get('mc_holding_parts',[])}|{e['bone'] for e in corrections}
            for alias,e in runtime.get('action_evidence',{}).items():
                if alias not in anims or not e.get('candidates'):continue
                source='native.'+e['candidates'][0]['clip'].lower()
                for bone in parts:
                    if bone in anims[source]['bones'] and bone in anims[alias]['bones']:
                        anims[alias]['bones'][bone]=copy.deepcopy(anims[source]['bones'][bone])
            if anims==doc['animations']:continue
            doc['animations']=anims;queue(p,doc);changed.append(str(p));proof.extend(corrections)
            if p.name.endswith('_native.animation.json'):
                staged=output/'staged'/slug/p.name;write(staged,doc);native_digest=sha(staged.read_bytes())
        if not changed:continue
        additions={(e['clip'],e['bone']):e for e in proof}
        for p in [runtime_path,cached/'native'/f'{slug}_runtime.json']:
            r=read(p);merged={(e['clip'],e['bone']):e for e in r.get('mc_holding_parts',[])};merged.update(additions)
            r['mc_holding_parts']=list(merged.values())
            if native_digest:r['animation_sha256']=native_digest
            queue(p,r)
        holding=out/'source_holding_parts.json'
        if holding.exists():
            h=read(holding);merged={(e['clip'],e['bone']):e for e in h['corrections']};merged.update(additions)
            h['corrections']=list(merged.values());h['policy']='Owned combat entry or stable terminal consensus; static holding parts only';queue(holding,h)
        rows.append(dict(weapon=slug,corrections=list(additions.values()),animation_files=changed))
    report=dict(weapons=rows,files=len(changes),applied=False);write(output/'report.json',report)
    if apply:
        backups=[]
        for i,(p,(digest,value)) in enumerate(changes.items()):
            if sha(p.read_bytes())!=digest:raise ValueError('Changed during staging '+str(p))
            b=output/'before'/f'{i:04d}.json';b.parent.mkdir(parents=True,exist_ok=True);b.write_bytes(p.read_bytes())
            backups.append(dict(path=str(p),backup=str(b),sha256=digest))
        write(output/'backups.json',backups)
        for p,(_,value) in changes.items():write(p,value)
        report['applied']=True;write(output/'report.json',report)
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('resources','index','output'):p.add_argument('--'+name,type=Path,required=True)
    p.add_argument('--apply',action='store_true');a=p.parse_args()
    r=refresh(a.resources,a.index,a.output,a.apply);print(dict(weapons=len(r['weapons']),files=r['files'],applied=r['applied']))
