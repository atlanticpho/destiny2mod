"""Preserve owned stationary ADS sight deployment in installed fire clips."""
import argparse
from pathlib import Path
from source_motion import read,write,sha
from source_ads_fire import preserve_ads_static_parts,repair_static_part_timelines


def refresh(resources,index,output,apply=False):
    if apply and (output/'backups.json').exists():raise ValueError('Use a new output directory to preserve backups')
    assets=resources/'assets/destiny2_gunpack';changes={};rows=[]
    for row in read(index):
        if not row.get('root'):continue
        slug=row['weapon'];cache=Path(row['root'])/'converted/first_person'
        if not (cache/'rig.json').exists():continue
        rig=read(cache/'rig.json');parts=[rig['bone_names'][str(b['index'])] for b in rig['source'] if b['parent']!=-1]
        for base in [assets,cache]:
            rp=base/'native'/f'{slug}_runtime.json'
            if not rp.exists():continue
            r=read(rp)
            if not r.get('mc_ads_fire_clips'):continue
            ap=base/'animations'/f'{slug}.animation.json';doc=read(ap);a=doc['animations']
            timeline_changes=repair_static_part_timelines(doc,r)
            ads='native.'+r['action_evidence']['idle_aim']['candidates'][0]['clip'].lower();proof=[]
            for name in r['mc_ads_fire_clips'].values():
                preserved=preserve_ads_static_parts(a[name],a[ads],parts)
                if preserved:proof.append(dict(animation=name,holding=ads,parts=preserved))
            if proof:
                r['mc_ads_static_parts']=proof
                for path,value in [(ap,doc),(rp,r)]:changes[path]=(sha(path.read_bytes()),value)
            elif timeline_changes:
                changes[ap]=(sha(ap.read_bytes()),doc)
            if proof or timeline_changes:
                rows.append(dict(weapon=slug,base=str(base),clips=proof,timeline_repairs=timeline_changes))
    report=dict(changes=rows,files=len(changes),applied=False);write(output/'report.json',report)
    if apply:
        backups=[]
        for i,(path,(digest,value)) in enumerate(changes.items()):
            if sha(path.read_bytes())!=digest:raise ValueError('Changed during staging '+str(path))
            backup=output/'before'/f'{i:04d}.json';backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(path.read_bytes())
            backups.append(dict(path=str(path),backup=str(backup),sha256=digest))
        write(output/'backups.json',backups)
        for path,(_,value) in changes.items():write(path,value)
        report['applied']=True;write(output/'report.json',report)
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('resources','index','output'):p.add_argument('--'+name,type=Path,required=True)
    p.add_argument('--apply',action='store_true');a=p.parse_args()
    r=refresh(a.resources,a.index,a.output,a.apply);print(dict(files=r['files'],applied=r['applied']))
