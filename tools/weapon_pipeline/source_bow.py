"""Bow input adapter from this inventory's draw stat and authored nock clip.

Draw Time is 447667954 in milliseconds. The similarly displayed Charge Time
2961396640 on bows is an investment score and must never become milliseconds.
Projectile physics and exotic split/mark behavior are separate consumers.
"""
import math

DRAW_TIME=447667954


def compile_profile(item,animations):
    if item.get('type')!=31 or item.get('ammo')!=1:return None
    values=[s['value'] for s in item.get('stats',[]) if s['hash']==DRAW_TIME]
    if len(values)!=1 or not math.isfinite(values[0]) or not 1<=values[0]<=10000:
        raise ValueError('Bow lacks its own API Draw Time in milliseconds')
    times=[float(animations[name]['animation_length']) for name in ('reload_empty','reload_tactical')]
    if not all(math.isfinite(v) and 0<v<=30 for v in times):raise ValueError('Bow lacks an owned nock clip')
    return dict(schema=1,inventory_hash=item['hash'],draw_time_ms=values[0],
        nock_time_seconds=times[0],projectiles=1,
        source=dict(draw_time=dict(stat_hash=DRAW_TIME,value=values[0],units='milliseconds',
                                  manifest_version=item.get('manifest_version')),
                    nock=dict(empty_action='reload_empty',full_action='reload_full',seconds=times)),
        projectile_physics_source='minecraft_adapter',
        animation_binding_ready=False,native_scheduler_recovered=False,
        remaining=['owned draw/hold/release action consumer', 'native arrow physics and exotic split/mark dispatch'])


def apply(item,data,animations):
    profile=compile_profile(item,animations)
    if profile is None:return None
    data['source_bow']=profile
    data['charge_trigger']=dict(schema=1,duration_ms=profile['draw_time_ms'],repeat=False,fire_on_release=True,
        parameter_source='Bungie Manifest Draw Time',source_stat_hash=DRAW_TIME)
    data['fire_mode']=['semi']
    data['bullet_type']='projectile'
    return profile
