"""Restore owned recoil curves erased by the heat packaging assignment.

Reuse each weapon's retained source program, never another weapon's profile.
All resources are staged and checked before writes; original files are kept.
"""
import argparse,copy
from pathlib import Path
from source_motion import read,write,sha
from source_recoil_runtime import compile_motion
from package_current_weapon import merge_heat_stats

def required_curves(profile):
    keys={'recoil'}|set(profile.get('extra_scale_curves',[]))
    keys|={f'recoil_{axis}_{end}' for axis in ('yaw','pitch','radial_yaw','radial_pitch') for end in ('min','max')}
    def visit(value):
        if isinstance(value,dict):
            if value.get('op')=='curve':keys.add(value['curve'])
            for child in value.values():visit(child)
        elif isinstance(value,list):
            for child in value:visit(child)
    visit(profile['angular_motion']);return keys

def run(roster,resources,output):
    output=Path(output);output.mkdir(parents=True,exist_ok=False)
    changes=[];report=dict(weapons=[],files=[],actual_client_verified=False)
    for root in sorted(Path(roster).iterdir()):
        if not root.name.isdecimal() or not (root/'native_heat_parameters.json').exists():continue
        slug='weapon_'+root.name;stage=root/'converted/current_runtime'
        path=Path(resources)/'assets/destiny2_gunpack/data/guns'/(slug+'_data.json')
        data=read(path);profile=data.get('source_recoil')
        if not profile:
            report['weapons'].append(dict(weapon=slug,status='no owned recoil program; unresolved'));continue
        owner=profile['source'];raw=root/'source/raw'/(owner['component']+'.bin')
        if sha(raw.read_bytes())!=owner['sha256']:raise ValueError('Recoil owner changed: '+slug)
        updated=copy.deepcopy(data);curves=updated['source_perk_stats']['curves']
        missing=sorted(required_curves(profile)-curves.keys())
        curves.update(profile['program_binding']['curves'])
        updated['source_recoil']['angular_motion']=compile_motion(profile['decoded_angular_parameters'],curves)
        merge_heat_stats(updated,read(root/'native_heat_parameters.json'))
        if required_curves(updated['source_recoil'])-curves.keys():raise ValueError('Incomplete recoil curve closure')
        assert all(curves[k]==v for k,v in data['source_perk_stats']['curves'].items() if not k.startswith('recoil'))
        for target in [path,stage/'data/guns'/path.name,Path(resources)/'data/destiny2_gunpack/data/guns'/path.name]:
            if not target.exists():continue
            if read(target)!=data:raise ValueError('Recoil data drift: '+str(target))
            changes.append((target,updated))
        report['weapons'].append(dict(weapon=slug,status='owned curves restored',previously_missing=missing,
            required_curves=sorted(required_curves(updated['source_recoil'])),source=owner))
    for i,(path,data) in enumerate(changes):
        backup=output/'before'/f'{i:03d}.json';backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(path.read_bytes())
        report['files'].append(dict(path=str(path.resolve()),before=sha(path.read_bytes()),backup=str(backup.resolve())))
    write(output/'receipt.json',report)
    for row,(path,data) in zip(report['files'],changes):write(path,data);row['after']=sha(path.read_bytes())
    write(output/'receipt.json',report)
    print('RESTORED',len(changes),'files;',sum(r['status']=='owned curves restored' for r in report['weapons']),'weapons')

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('roster');p.add_argument('--resources',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();run(a.roster,a.resources,a.output)
