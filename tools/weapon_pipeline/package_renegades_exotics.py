"""Apply reviewed MC exotic gameplay to each weapon's complete owned package."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
from source_motion import read,write,sha

def apply(root):
    root=_project_path(Path(root));slug='weapon_'+root.name;out=_project_path(root/'converted/current_runtime')
    path=out/'data/guns'/(slug+'_data.json');data=read(path)
    if data['source_inventory_hash']!=int(root.name):raise ValueError('Exotic package owner mismatch')
    if root.name=='1685137410':
        motion=_project_path(root/'current_complete_motion/charge_v1/report.json')
        runtime=read(out/'native'/(slug+'_runtime.json'))
        if runtime['current_aim_charge']['source_report_sha256']!=sha(motion.read_bytes()):raise ValueError('Complete charge poses not bound')
        muzzle=data['projectile_muzzle']
        data['grenade']=dict(mode='impact',gravity=0,drag=1,restitution=0,remote_release=False,
            arming_ticks=0,self_damage_scale=.25,self_knockback=.2,player_direct_scale=1,
            projectiles=1,collision_radius=.1,spread_degrees=0,muzzle_hip=muzzle['hip'],muzzle_ads=muzzle['ads'])
        data['bullet'].update(life=4,speed=70,gravity=0,friction=0,
            extra_damage=dict(head_shot_multiplier=1,armor_ignore=0),
            explosion=dict(explode=True,radius=2.5,damage=24,knockback=True,delay=0,destroy_block=False))
        adapter=dict(gameplay='ADS automatically charges the next accepted explosive bolt; three tiers, overheat and stagger',
            ads_charge_ticks=60,tier_damage=[1,1.35,1.7,2.1],tier_radius=[1,1.2,1.4,1.6],
            tier_extra_heat=[1,1.25,1.5,1.75],base_blast_damage=24,base_blast_radius=2.5,
            original_base_heat_curve=True,current_complete_charge_pose_report=sha(motion.read_bytes()),
            source_parameter_producer_recovered=False)
    elif root.name=='4284533075':
        adapter=dict(gameplay='Hostile hits build healing charge; hip-fire wounded allies heals and refills from reserve; rapid heals grant damage buff and threadlings; kills create nests',
            hit_charge=5,heal_cost=25,heal_fraction=.3,rapid_heals=3,rapid_window_ticks=120,
            damage_buff=1.3,buff_ticks=200,nest_lifetime_ticks=200,nest_spawn_interval_ticks=40,
            threadling_damage=4,maximum_nests=3,maximum_threadlings=24)
    else:raise ValueError('Unsupported exotic gun')
    data.pop('charge_trigger',None)
    write(path,data);write(out/'native'/(slug+'_exotic_adapter.json'),dict(schema=1,inventory_hash=int(root.name),
        provenance='Bungie owned intrinsic descriptions; explicit MC balance and state scheduling',**adapter))
    return adapter

if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('root');a=p.parse_args();print(apply(a.root))
