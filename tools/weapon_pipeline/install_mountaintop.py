"""Install the converted Mountaintop and its original round mesh. No archive output.

Combat numbers are Minecraft balance parameters, not values decoded from Destiny.
Existing other weapons and language keys are preserved.
"""
import argparse
import copy
import json
import shutil
from pathlib import Path


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def install(root, resources):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(root, 'mountaintop', resources, 'Legacy Mountaintop install')
    converted = root / 'converted'
    assets = resources / 'assets/destiny2_gunpack'
    # Install only the weapon's own generated files, never whole directories.
    for folder in ('geo_models/gun', 'display/guns', 'animations', 'native', 'textures/gun/uv'):
        for src in (converted / folder).glob('mountaintop*'):
            if src.is_file() and 'provenance' not in src.name:
                dst = assets / folder / src.name
                dst.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(src, dst)

    geo = json.loads((converted / 'geo_models/gun/mountaintop_geo.json').read_text(encoding='utf-8'))
    geometry = geo['minecraft:geometry'][0]
    round_bone = copy.deepcopy(next(b for b in geometry['bones'] if b['name'] == 'mesh_80d06802_0_2'))
    positions = round_bone['poly_mesh']['positions']
    center = [(min(p[i] for p in positions) + max(p[i] for p in positions)) / 2 for i in range(3)]
    round_bone.pop('parent', None)
    round_bone['name'] = 'projectile'
    round_bone['pivot'] = [0, 0, 0]
    round_bone['poly_mesh']['positions'] = [[round(p[i] - center[i], 6) for i in range(3)] for p in positions]
    description = dict(geometry['description'], identifier='geometry.mountaintop_grenade', visible_bounds_width=1, visible_bounds_height=1)
    projectile = {'format_version': geo['format_version'], 'minecraft:geometry': [{'description': description, 'bones': [round_bone]}]}
    write(converted / 'models/bedrock/mountaintop_grenade.json', projectile)
    write(assets / 'models/bedrock/mountaintop_grenade.json', projectile)

    from muzzle_anchors import neutral_profile
    rig=json.loads((converted/'rig.json').read_text(encoding='utf-8-sig'))
    mounts={b['name']:b for b in geometry['bones']}
    muzzle_profile=neutral_profile(rig,mounts['muzzle_flash']['pivot'],mounts['iron_view']['pivot'])
    data = {
        'projectile_muzzle': muzzle_profile,
        'element': 'kinetic', 'ammo': 'destiny2_gunpack:special_ammo', 'ammo_amount': 1,
        'ammo_profile': 'grenade_launcher', 'reserve_ammo': 20, 'ammo_per_pickup': 4,
        'bolt': 'open_bolt', 'rpm': 90,
        'bullet': {'life': 4, 'bullet_amount': 1, 'damage': 8, 'speed': 60,
                   'gravity': 0, 'friction': 0, 'knockback': 0, 'pierce': 1,
                   'tracer_count_interval': 0,
                   'explosion': {'explode': True, 'radius': 3.5, 'damage': 16, 'knockback': True, 'delay': 0, 'destroy_block': False},
                   'extra_damage': {'head_shot_multiplier': 1, 'armor_ignore': 0}},
        'reload': {'type': 'magazine', 'feed': {'empty': 2.9333333, 'tactical': 2.9333333},
                   'cooldown': {'empty': 2.9333333, 'tactical': 2.9333333}},
        'draw_time': 0.97, 'put_away_time': 0.2, 'aim_time': 0.25, 'sprint_time': 0.18,
        'weight': 3, 'fire_mode': ['semi'],
        'recoil': {'pitch': [{'time': 0, 'value': [2, 2.5]}, {'time': 0.3, 'value': [0, 0]}],
                   'yaw': [{'time': 0, 'value': [-0.2, 0.2]}, {'time': 0.3, 'value': [0, 0]}]},
        'inaccuracy': {'stand': 0, 'move': 0, 'sneak': 0, 'lie': 0, 'aim': 0}}
    index = {'name': 'destiny2_gunpack.gun.mountaintop.name', 'display': 'destiny2_gunpack:mountaintop_display',
             'data': 'destiny2_gunpack:mountaintop_data', 'tooltip': 'destiny2_gunpack.gun.mountaintop.desc',
             'type': 'grenade_launcher', 'item_type': 'mountaintop', 'sort': 4}
    for base in (assets, resources / 'data/destiny2_gunpack'):
        path=base / 'data/guns/mountaintop_data.json'
        if path.exists():
            previous=json.loads(path.read_text(encoding='utf-8'))
            for key in ('source_stats','source_inventory_hash','source_equipment_bucket','movement_speed'):
                if key in previous:data[key]=previous[key]
        write(path, data)
        write(base / 'index/guns/mountaintop.json', index)
    write(resources / 'assets/destiny2mod/models/item/mountaintop_gun.json', {'parent': 'builtin/entity'})
    for locale, name, description in (
        ('zh_cn', '山巅', '微型导弹：高速直线飞行，碰撞引爆；可利用爆炸冲量跳跃。'),
        ('en_us', 'The Mountaintop', 'Micro-Missile: fast, straight flight; impact detonation and explosive jumps.')):
        path = assets / 'lang' / (locale + '.json')
        language = json.loads(path.read_text(encoding='utf-8')) if path.exists() else {}
        language.update({'destiny2_gunpack.gun.mountaintop.name': name, 'destiny2_gunpack.gun.mountaintop.desc': description,
                         'item.destiny2mod.mountaintop_gun': name})
        write(path, language)
    report = {'projectile_source_bone': 'mesh_80d06802_0_2', 'vertices': len(positions),
              'center_removed': center, 'minecraft_balance': data['bullet'],
              'note': 'Original round mesh and UV preserved; no native projectile VFX dispatch claim.'}
    write(converted / 'minecraft_integration_report.json', report)
    status_path = root / 'pipeline_status.json'
    status = json.loads(status_path.read_text(encoding='utf-8')) if status_path.exists() else {}
    status.update(installed=True, playable_weapon_ready=False,
                  installation=str(resources.resolve()),
                  remaining=['Original scheduler timing and continuous layers; native finger IK',
                             'Rear-sight detail UV, lens reflection and target-reactive inputs',
                             'Wwise DSP/RTPC and remote draw timing; native projectile VFX dispatch',
                             'Minecraft GameTest, visual and two-client audio validation'])
    status.setdefault('audio_binding', {}).update(events=29, files=102, environment_tails=True, remote_reload=True,
                                                in_game_listening_verified=False)
    status['projectile'] = dict(server_authoritative=True, original_mesh=True, gameplay_implemented=True,
                                minecraft_in_game_verified=False, report=str(converted / 'minecraft_integration_report.json'))
    write(status_path, status)
    print(json.dumps(report))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('weapon', type=Path)
    parser.add_argument('resources', type=Path)
    args = parser.parse_args()
    install(args.weapon, args.resources)
