"""Grenade gameplay packaging after the weapon-owned player animation compiler.

Projectile display uses the weapon's named loading-round geometry. It never
selects player animations or substitutes another weapon's projectile.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from source_motion import read,write
from grenade_family import classify,policy
from assemble_grenade import STAT_KEYS


def gameplay(item,animations,muzzle):
    family=classify(item)
    if not family['gameplay_adapter']:raise ValueError('Unsupported source grenade gameplay: '+family['label'])
    stats={STAT_KEYS[s['hash']]:s['value'] for s in item['stats'] if s['hash'] in STAT_KEYS}
    from source_art_regions import default_zoom
    stats['zoom']=default_zoom(item)['value']
    if stats.get('rpm',0)<=0 or stats.get('magazine',0)<=0:raise ValueError('Missing API rate/capacity')
    duration=lambda k:round(float(animations[k]['animation_length']),2)
    grenade=policy(family['family']);count=grenade['projectiles'];heavy=item['ammo']==3
    grenade.update(muzzle_hip=muzzle['hip'],muzzle_ads=muzzle['ads'])
    data=dict(element={1:'kinetic',2:'arc',3:'solar',4:'void',6:'stasis',7:'strand'}[item['element']],
        ammo='destiny2_gunpack:'+{1:'primary_ammo',2:'special_ammo',3:'heavy_ammo'}[item['ammo']],
        ammo_amount=stats['magazine'],ammo_profile='grenade_launcher',reserve_ammo=24 if heavy else 20,
        ammo_per_pickup=5 if heavy else 4,bolt='open_bolt',rpm=stats['rpm'],grenade=grenade,
        native_camera_relative=True,projectile_muzzle=muzzle,native_fire_recovery_ticks=round(duration('shoot')*20),
        bullet=dict(life=4,bullet_amount=count,damage=(10 if heavy else 8)/count,
            speed=60 if family['family']=='micro_missile' else 35,gravity=grenade['gravity'],friction=0,
            knockback=0,pierce=1,tracer_count_interval=0,extra_damage=dict(head_shot_multiplier=1,armor_ignore=0),
            explosion=dict(explode=True,radius=3.5,damage=(20 if heavy else 16)/count,knockback=True,delay=0,destroy_block=False)),
        reload=dict(type='magazine',feed={k:duration('reload_'+k) for k in ('empty','tactical')},
            cooldown={k:duration('reload_'+k) for k in ('empty','tactical')}),
        draw_time=duration('draw'),put_away_time=duration('put_away'),sprint_time=duration('run_enter'),
        aim_time=.25,weight=3,fire_mode=['semi'],recoil=dict(pitch=[],yaw=[]),
        inaccuracy=dict(stand=0,move=0,sneak=0,lie=0,aim=0),source_stats=stats,
        source_inventory_hash=item['hash'],source_equipment_bucket=item['bucket_hash'])
    from source_charge_grenade import apply as apply_charge_grenade
    apply_charge_grenade(item,data)
    return 'grenade_launcher',data


def projectile(root,slug,out):
    from source_projectile_entity import build as entity_projectile
    entity=entity_projectile(root,slug,out)
    if entity:return entity
    from source_ammo_mesh import loading_round
    rig=read(_project_path(Path(out))/'rig.json')
    geo=read(_project_path(Path(out))/'geo_models/gun'/f'{slug}_geo.json');g=geo['minecraft:geometry'][0]
    mounts=read(_project_path(Path(out))/'native'/f'{slug}_mounts.json')['mounts']
    meshes,evidence=loading_round(g,rig,mounts['muzzle_pos'])
    points=np.array([p for b in meshes for p in b['poly_mesh']['positions']]);origin=(points.min(0)+points.max(0))/2
    for b in meshes:
        b.pop('parent',None);b['pivot']=[0,0,0]
        b['poly_mesh']['positions']=(np.array(b['poly_mesh']['positions'])-origin).round(6).tolist()
    write(_project_path(Path(out))/'models/bedrock'/f'{slug}_grenade.json',dict(format_version=geo['format_version'],
        **{'minecraft:geometry':[dict(description=dict(g['description'],identifier='geometry.'+slug+'_grenade',
            visible_bounds_width=1,visible_bounds_height=1),bones=meshes)]}))
    write(_project_path(Path(root)/'converted/source_projectile_mesh.json'),evidence)
    return evidence
