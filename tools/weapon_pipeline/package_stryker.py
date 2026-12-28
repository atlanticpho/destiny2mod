"""Assemble the owned aggressive sword from verified collection conversion outputs."""
import argparse
import hashlib
from pathlib import Path
from source_motion import read, write
from source_sword_package import sweep_contacts
from source_sword_followups import compile_followups, POLICY
from rarity_damage import TIERS


def package(root, evidence, output, resources):
    item = read(root / 'api_inventory.json')
    if item['hash'] != 2490460292 or item['type'] != 18:
        raise ValueError('Unexpected sword owner')
    slug = 'weapon_' + str(item['hash'])
    native = read(evidence / 'gameplay.json')
    if native['inventory_hash'] != item['hash'] or native['selected_group'] != '71FE1567':
        raise ValueError('Wrong sword translation group')
    channels = {row['channel']: row for row in native['channel_evaluation']}
    def value(channel):
        row = channels[channel]
        if row['status'] != 'evaluated':
            raise ValueError('Missing sword input ' + channel)
        return row['value']
    damage = round(value('6A807A1A') * TIERS[item['tier']][1], 6)
    capacity = round(value('90070805'))
    raw = (root / 'source/raw/80CED700.bin').read_bytes()
    if '80CED700' not in read(root / 'source/catalog.json')['items'][0]['resources']:
        raise ValueError('Unowned melee component')
    profile = dict(schema=1, runtime_enabled=True, source_strategy='DESTINY2_LATEST',
                   source_sha256=hashlib.sha256(raw).hexdigest(), third_person=True,
                   grip_policy='mc_palm_grip_v1', model_units_per_metre=38, world_units_per_metre=16,
                   follow_up_policy=POLICY, combo_reset_seconds=.8, actions={},
                   chains=dict(light=['light_1','light_2'], heavy=['heavy'], air_light=['air_light'],
                               air_heavy=['air_heavy'], empty_light=['empty'], empty_heavy=['empty'],
                               air_empty_light=['air_empty'], air_empty_heavy=['air_empty']))
    source = resources / 'assets/destiny2_gunpack'
    geo = read(source / 'geo_models/gun' / (slug+'_geo.json'))
    # The generic gun baker adds view/muzzle helpers which do not belong to the sword.
    bones = geo['minecraft:geometry'][0]['bones']
    bones[:] = [b for b in bones if b['name']=='root' or b['name'].startswith(('native_', 'mesh_'))]
    if any(b.get('parent') and b['parent'] not in {p['name'] for p in bones} for b in bones):
        raise ValueError('Sword mesh parent lost')
    write(output/'assets/destiny2_gunpack/geo_models/gun'/(slug+'_geo.json'),geo)
    clips = {}
    for filename, path in [('sword','poses/2490460292/current_complete_body/runtime_v3'),
                           ('guard','composed/2490460292/current_complete_body/holding_v3')]:
        report = read(evidence/path/'decode_report.json')
        if report['failures'] or report['inventory_hash']!=item['hash']:
            raise ValueError('Incomplete actor conversion')
        for row in read(evidence/(filename+'.json'))['entries'][0]['variants'][0]['action_originals']:
            tag = row['tag']
            meta = next(x for x in report['clips'] if x['tag']==tag)
            rel = Path('guardian_animations/swords') / (tag.lower()+'.json')
            clip = read(evidence/path/rel)
            if not meta['whole_clip_decoded'] or clip['source_sha256'] != row['sha256']:
                raise ValueError('Clip mismatch '+tag)
            existing = resources/'assets/destiny2mod'/rel
            if existing.exists():
                clip = read(existing)
                if clip['source_sha256'] != row['sha256']:
                    raise ValueError('Existing shared clip differs '+tag)
            else:
                write(output/'assets/destiny2mod'/rel,clip)
            clips[row['action']] = ('native.'+tag.lower(), (meta['frames']-1)/30, clip)
    # Explicit MC stance and additive basis, using this item's light opening frame.
    profile.update(idle_clip=clips['CE9A511F'][0], idle_pose_seconds=0)
    for key, action in [('light_1','CE9A511F'),('light_2','CE9A511C'),('heavy','35F9730A'),
                        ('air_light','06B623AD'),('air_heavy','7843564F'),('empty','E9D650B6'),('air_empty','06B623AD')]:
        clip_id, duration, clip = clips[action]
        # Empty swings use the MC unarmed base, not full powered sword damage.
        empty = key in ('empty','air_empty')
        contacts = sweep_contacts(clip, geo, 1.0 if empty else damage)
        for contact in contacts:
            contact['time_seconds'] = min(duration, contact['time_seconds'])
        profile['actions'][key] = dict(clip=clip_id,source_action=action,duration_seconds=duration,
            ammo_cost=0 if empty else 1,contacts=contacts,sounds=[])
    ground = {k:profile['actions'][k] for k in ('light_1','light_2','heavy')}
    windows, proof = compile_followups(raw,ground,profile['chains'])
    if len(proof['windows'])!=4:
        raise ValueError('Missing sword transition')
    for key, rows in windows.items():
        ground[key]['follow_ups'] = rows
    # No guard plug investment in this item. MC uses the base rows of the
    # owned block and decay curves. No assertion about native heavy energy.
    group = next(g for owner in native['owners'] for g in owner['groups'] if g['hash']==native['selected_group'])
    def base_row(channel):
        binding = channels[channel]
        if binding['status']=='evaluated':
            return binding['value']
        if binding['status']!='missing_investment_value':
            raise ValueError('Invalid guard curve')
        return group['tables'][binding['table_index']]['rows'][0][binding['column_index']]
    profile['guard']=dict(clip=clips['28D3FA45'][0],enter_clip=clips['2D75B471'][0],exit_clip=clips['03CF0DED'][0],
        enter_seconds=clips['2D75B471'][1],exit_seconds=clips['03CF0DED'][1],damage_retained=1-base_row('4CD58604'),
        front_dot_minimum=0,energy_capacity=1,energy_per_second=base_row('CAB21F44'),energy_per_damage=0,
        recharge_per_second=value('5B4C5E8D'),recharge_delay_seconds=0)
    data = read(source/'data/guns'/(slug+'_data.json'))
    data.pop('mc_collection_baseline',None)
    data.update(ammo_amount=capacity,reserve_ammo=capacity,ammo_per_pickup=15,rpm=1,
                bullet=dict(life=0,bullet_amount=1,damage=damage,speed=0),draw_time=.2,put_away_time=.1,
                sprint_time=0,aim_time=0,weight=3,source_sword=profile,
                reload=dict(type='magazine',feed=dict(empty=0,tactical=0),cooldown=dict(empty=0,tactical=0)))
    for namespace in ('assets','data'):
        write(output/namespace/'destiny2_gunpack/data/guns'/(slug+'_data.json'),data)
    display=read(source/'display/guns'/(slug+'_display.json'))
    display.pop('use_default_animation',None)
    display.update(animation='destiny2_gunpack:'+slug,state_machine='destiny2_gunpack:source_sword_state_machine',
                   show_crosshair=False,iron_zoom=1)
    write(output/'assets/destiny2_gunpack/display/guns'/(slug+'_display.json'),display)
    write(output/'assets/destiny2_gunpack/animations'/(slug+'.animation.json'),dict(format_version='1.8.0',animations={}))
    write(evidence/'sword-window-proof.json',proof)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    for name in ('root','evidence','output','resources'):
        parser.add_argument(name,type=Path)
    package(**vars(parser.parse_args()))
