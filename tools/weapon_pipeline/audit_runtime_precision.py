"""Read-only registry-wide runtime quantization and owned-source coverage audit."""
import argparse,collections,json,re
from pathlib import Path
import numpy as np
from source_motion import read,write
from refresh_idle_precision import desired_clips


def strings(value):
    if isinstance(value,str):yield value
    elif isinstance(value,dict):
        for v in value.values():yield from strings(v)
    elif isinstance(value,list):
        for v in value:yield from strings(v)


def root_candidates(profile,slug):
    roots=collections.Counter()
    for text in strings(profile):
        value=text.replace('\\','/')
        match=re.match(r'(E:/A1/weapons/workbench/([^/]+)/runs/[^/]+)(?:/|$)',value,re.I)
        if match and slug=='weapon_'+match[2]:roots[match[1]]+=1
        if slug=='mountaintop'and value.lower().startswith('e:/a1/weapons/mountaintop/'):roots['E:/A1/weapons/mountaintop']+=1
    return [Path(p)for p,_ in roots.most_common()]


def statistics(track):
    result={}
    for kind,keys in track.items():
        if kind not in ('position','rotation','scale')or not isinstance(keys,dict):continue
        try:a=np.asarray([keys[k]for k in sorted(keys,key=float)],float)
        except (ValueError,TypeError):continue
        if a.ndim!=2 or not len(a):continue
        steps=np.diff(a,axis=0)
        result[kind]=dict(samples=len(a),all_values_at_two_decimals=bool(np.max(abs(a-np.round(a,2)))<1e-9),
            varying=bool(np.ptp(a,axis=0).max()>1e-10),maximum_step=float(abs(steps).max())if len(steps)else 0,
            unchanged_fraction=float(np.mean(np.all(abs(steps)<1e-10,axis=1)))if len(steps)else 1)
    return result


def audit(resources,output):
    asset=Path(resources)/'assets/destiny2_gunpack';rows=[]
    for index in sorted((asset/'index/guns').glob('*.json')):
        slug=index.stem;row=dict(weapon=slug,type=read(index).get('type'))
        path=asset/'native'/f'{slug}_runtime.json'
        if not path.exists():row['status']='manual_or_legacy_no_native_runtime';rows.append(row);continue
        profile=read(path);roots=root_candidates(profile,slug);row['owned_source_roots']=[str(r)for r in roots]
        root=next((r for r in roots if (r/'converted/first_person/rig.json').exists()and(r/'converted/native'/f'{slug}_player_rig.json').exists()),None)
        if root is None:
            row['status']='legacy_layout_not_refreshed'
            rig=profile.get('source_progressive',{}).get('weapon_rig')
            if not rig:row['status']='no_complete_owned_player_source';rows.append(row);continue
        else:rig=read(root/'converted/first_person/rig.json')
        bone=rig['bone_names'][str(next(b['index']for b in rig['source']if b['parent']==-1))]
        row.update(bone=bone,tracks=[],stationary_source_clips=[])
        if root is not None:row['source_root']=str(root)
        display=read(asset/'display/guns'/f'{slug}_display.json')
        namespace,location=display['animation'].split(':',1)
        animation_path=Path(resources)/'assets'/namespace/'animations'/(location+'.animation.json')
        row['actual_animation_resource']=display['animation'];row['actual_animation_path']=str(animation_path)
        animations=read(animation_path)['animations']
        for name,actions in desired_clips(profile).items():
            a=animations.get(name);tag=name[7:].upper()
            available=root is not None and any((root/'animation_research'/folder/f'{tag}.npz').exists()for folder in ('player_decoded','player_composed','ads_fire_decoded','ads_fire_runtime_decoded'))
            for action in sorted(actions):
                record=dict(action=action,clip=name,source_available=available)
                if a and bone in a.get('bones',{}):record['root_channels']=statistics(a['bones'][bone])
                else:record['missing_runtime_track']=True
                row['tracks'].append(record)
                if action in ('idle','idle_aim'):row['stationary_source_clips'].append(dict(action=action,clip=tag,source_available=available))
        covered=set(desired_clips(profile));outside=[]
        for name,a in animations.items():
            if name in covered or not name.startswith('native.')or bone not in a.get('bones',{}):continue
            stats=statistics(a['bones'][bone]);quantized=[k for k,v in stats.items()if v['all_values_at_two_decimals']and v['varying']]
            if quantized:outside.append(dict(clip=name,quantized_root_channels=quantized))
        row['outside_requested_idle_fire_scope']=outside
        if root is not None:row['status']='owned_stationary_source_available'if row['stationary_source_clips']and all(c['source_available']for c in row['stationary_source_clips'])else 'incomplete_stationary_source'
        rows.append(row)
    result=dict(registered_weapons=len(rows),status_counts=dict(collections.Counter(r['status']for r in rows)),weapons=rows,
        root_precision_risk='Two-decimal runtime tracks quantize native small rotations/translations before interpolation; zero steps then nonzero jumps can appear as stepping. This audit alone does not prove all recoil complaints have this cause.',
        allowed_repair_scope='Owned-source-equivalent root idle/idle_aim/shoot/fire/iron_sight_fire only; per-copy hands/parts/sounds/time keys and Blockbench untouched; unmatched source channels preserved')
    write(output,result);return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--resources',type=Path,default=Path('src/main/resources'));p.add_argument('--output',type=Path,required=True);a=p.parse_args()
    r=audit(a.resources,a.output);print(json.dumps({k:v for k,v in r.items()if k!='weapons'}))
