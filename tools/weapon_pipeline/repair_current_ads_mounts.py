"""Rebind neutral eye sockets after the complete shared holding pose changes."""
import argparse,copy,shutil
from pathlib import Path
from source_motion import read,write,sha
from package_current_weapon import mounts

def run(roster,resources,output):
    output=Path(output);output.mkdir(parents=True,exist_ok=False);changes=[];rows=[]
    for root in sorted(Path(roster).iterdir()):
        if not root.name.isdecimal():continue
        slug='weapon_'+root.name;stage=root/'converted/current_runtime';runtime=stage/'native'/(slug+'_runtime.json')
        if not runtime.exists() or not read(runtime).get('current_complete_pose',{}).get('shared_hold_retarget'):continue
        scratch=output/root.name/'staged'
        for relative in ['rig.json','native/'+slug+'_runtime.json','geo_models/gun/'+slug+'_geo.json','display/guns/'+slug+'_display.json']:
            target=scratch/relative;target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(stage/relative,target)
        rebuilt=mounts(root,scratch,slug)
        for namespace in [stage,Path(resources)/'assets/destiny2_gunpack']:
            geo=namespace/'geo_models/gun'/(slug+'_geo.json');value=read(geo)
            bone=next(b for b in value['minecraft:geometry'][0]['bones'] if b['name']=='iron_view')
            before=copy.deepcopy(bone);bone.update(rebuilt['mounts']['iron_view']);changes.append((geo,value))
            path=namespace/'native'/(slug+'_mounts.json');value=read(path)
            value['source']['native_ads_camera']=rebuilt['source']['native_ads_camera']
            value['mounts']['iron_view']=rebuilt['mounts']['iron_view'];value['projectile_muzzle']=rebuilt['projectile_muzzle']
            changes.append((path,value))
            path=namespace/'data/guns'/(slug+'_data.json');value=read(path);value['projectile_muzzle']=rebuilt['projectile_muzzle'];changes.append((path,value))
        server=Path(resources)/'data/destiny2_gunpack/data/guns'/(slug+'_data.json')
        if server.exists():
            value=read(server);value['projectile_muzzle']=rebuilt['projectile_muzzle'];changes.append((server,value))
        rows.append(dict(weapon=slug,before=before,after=rebuilt['mounts']['iron_view'],candidates=rebuilt['source']['native_ads_camera']['candidates']))
    receipt=dict(weapons=rows,files=[],actual_client_verified=False)
    for i,(path,value) in enumerate(changes):
        backup=output/'before'/f'{i:03d}.json';backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(path.read_bytes())
        receipt['files'].append(dict(path=str(path.resolve()),backup=str(backup.resolve()),before=sha(path.read_bytes())))
    write(output/'receipt.json',receipt)
    for row,(path,value) in zip(receipt['files'],changes):write(path,value);row['after']=sha(path.read_bytes())
    write(output/'receipt.json',receipt);print('ADS_REBOUND',len(rows),'weapons;',len(changes),'files')

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('roster');p.add_argument('--resources',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();run(a.roster,a.resources,a.output)
