"""Package latest owned sword selectors, player tracks and named stat curves.

No gun controller or projectile is borrowed. Original animation bytes remain
unaltered; MC collision, ammo/energy action costs and holding policy are listed
separately from recovered native values.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import shutil
import struct
import urllib.request
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from PIL import Image
from source_motion import read, write, sha, component_body
from inspect_clips import array, inspect
from decode_action_selectors import select
from source_translation_inputs import input_binding
from source_perk_stats import compile_stats
from rarity_damage import TIERS
from shared_textures import install_references


CHANNELS = {'sword_damage': '6A807A1A', 'sword_block': '4CD58604',
            'sword_regen': '5B4C5E8D', 'sword_decay': 'CAB21F44', 'sword_capacity': '90070805'}


def sweep_contacts(clip, geo, damage, units_per_metre=38, energy_tip=None, world_units_per_metre=16):
    """Same articulated MC palm and original socket as SourceSwordPose.heldRoot.
    One target may be hit once per action; this is MC collision, not a decoded
    meaning for native integer event 1 or a source damage-phase multiplier.
    """
    tracks = clip['tracks']; r = lambda key: Rotation.from_euler('xyz', np.array(tracks[key])[:, 1:], degrees=True).as_matrix()
    arm, joint, socket = r('rightArm.rotation'), r('rightArm.joint_rotation'), r('weapon.rotation')
    shoulder = np.array(tracks['rightArm.position'])[:, 1:] + [-5, 2, 0]
    lower = arm @ joint
    grip = shoulder + arm @ np.array([0., 4, 0]) + lower @ np.array([0., 6, 0])
    # mc_palm_grip_v1: original locators are independent weapon controls, not
    # physical MC hands. Match the visible ten-pixel palm mount; their translation
    # would detach the mesh and the damage sweep together.
    vertices = np.array([p for b in geo['minecraft:geometry'][0]['bones'] for p in b.get('poly_mesh', {}).get('positions', [])])
    if not len(vertices): raise ValueError('Sword has no original blade geometry')
    if not 1<=units_per_metre<=256:raise ValueError('Invalid source mesh unit scale')
    tip = (vertices[np.argmax(np.linalg.norm(vertices, axis=1))] if energy_tip is None else np.asarray(energy_tip)) * [1, -1, 1] / units_per_metre * world_units_per_metre
    tip = grip + lower @ socket @ tip
    def world(v): return v / [16, -16, -16] + [0, 1.5, 0]
    grip, tip = world(grip), world(tip)
    # Drop only stationary holding frames, not named event codes. Source-driven
    # movement is measured at the actual tip; the threshold is numerical noise.
    moving = np.linalg.norm(np.diff(tip, axis=0), axis=1) > 1e-5
    contacts = []
    for i in range(1, len(tip)):
        if not moving[i - 1]: continue
        contacts.append(dict(time_seconds=float(tracks['rightArm.rotation'][i][0]) / 20,
            damage=damage, reach_blocks=4, hit_padding_blocks=.2, max_targets=16,
            sweep=np.round([grip[i-1], tip[i-1], grip[i], tip[i]], 7).tolist()))
    if not contacts: raise ValueError('No original blade movement available for MC collision')
    return contacts


def build(root, item, player, output, repo, audio=None, oracle=None):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root, player, output, repo = map(Path, (root, player, output, repo))
    source, converted = _project_path(root / 'source'), _project_path(root / 'converted')
    catalog = read(source / 'catalog.json'); entry = catalog['items'][0]
    if catalog['strategy'] != 'DESTINY2_LATEST' or entry['inventory_hash'] != item['hash'] or item['type'] != 18:
        raise ValueError('Latest source, inventory and sword type must agree')
    slug = 'weapon_' + str(item['hash'])
    owned = {tag: (source / 'raw' / (tag + '.bin')).read_bytes() for tag in entry['resources']}
    types = []
    for tag, raw in owned.items():
        body, schema = component_body(raw)
        if schema != 0x8080356e: continue
        for row in array(raw, body + 0x680, 0x128):
            if struct.unpack_from('<I', raw, row)[0] == int(entry['content_group'], 16):
                types.append(dict(component=tag, offset=row+0x94, token=f'{struct.unpack_from("<I",raw,row+0x94)[0]:08X}', sha256=sha(raw)))
    if len(types) != 1: raise ValueError('Sword animation subtype is ambiguous')
    dispatch = [(tag, raw) for tag, raw in owned.items() if component_body(raw)[1] == 0x808036b6]
    if len(dispatch) != 1: raise ValueError('Missing owned sword melee component')
    tag, raw = dispatch[0]
    actions = {a['action_hash']: a for a in read(player / 'selectors.json')}
    registry = {int(k): v for k, v in read(player / 'registry.json').items()}
    links = {r['hash64']: r['target'] for path in (player / 'resolved64.json', player / 'additional/resolved64.json', player / 'more/resolved64.json') if path.exists() for r in read(path)}
    context = {0: '811C9DC5', 1: '4866DB53', 2: '811C9DC5', 3: types[0]['token'], 10: 'A4C2F6BD', 11: '96B84350'}
    proof = []
    def action(action_hash, require_owned=True):
        offsets = [o for o in range(0, len(raw)-3, 4) if struct.unpack_from('<I', raw, o)[0] == int(action_hash, 16)]
        if require_owned and not offsets: raise ValueError('Action not referenced by owned melee component: ' + action_hash)
        choice = select(actions[action_hash], context, registry)
        if not choice.get('choices') or len(choice['choices']) != 1: raise ValueError('Unresolved source sword choice')
        target = links[choice['choices'][0]['hash64']]
        proof.append(dict(action=action_hash, component=tag, offsets=offsets, **choice, clip=target))
        return target
    light_hashes = ['CE9A511F', 'CE9A511C', 'CE9A511D']
    chosen = {f'light_{i+1}': (h, action(h)) for i, h in enumerate(light_hashes)}
    has_powered = struct.pack('<I', 0x6328dd9c) in raw
    chosen['heavy'] = ('35F9730A', action('35F9730A'))
    if has_powered:
        chosen['powered_heavy'] = ('6328DD9C', action('6328DD9C'))
        for i, h in enumerate(['CE9A511D', 'CE9A511A', 'CE9A511B']): chosen[f'powered_light_{i+1}'] = (h, action(h))
    guard_tokens = [action(h, False) for h in ['2D75B471', '28D3FA45', '03CF0DED']]
    native = read(converted / 'source_gameplay_sword.json')
    channels = {r['channel']: r for r in native['channel_evaluation']}
    for h in CHANNELS.values():
        if channels[h].get('status') != 'evaluated': raise ValueError('Unresolved named sword channel '+h)
    damage = channels[CHANNELS['sword_damage']]['value'] * TIERS[item['tier']][1]
    capacity = round(channels[CHANNELS['sword_capacity']]['value'])
    curves = {}
    for name, channel in CHANNELS.items():
        ch = channels[channel]
        owner = next(o for o in native['owners'] if o['tag'] == ch['component'])
        group = next(g for g in owner['groups'] if g['hash'] == native['selected_group'])
        table = group['tables'][ch['table_index']]
        binding = input_binding(table['input_stat_index'], owner['table_schema'])
        curves[name] = dict(stat=str(binding['stat_hash']), minimum=table['minimum'], maximum=table['maximum'], values=[r[ch['column_index']] for r in table['rows']])
    visual = read(converted / 'source_sword_visual.json'); visual_root = _project_path(Path(visual['output']))
    geo = read(visual_root / 'geo_models/gun' / (slug + '_geo.json'))
    from source_sword_holding import resolve as resolve_holding
    holding=resolve_holding(player,types[0]['token'])
    # Walking samples are nested motion sets, distinct from the six turn rows.
    # Their direction and cycle speed come from the original root stream.
    if oracle is None: raise ValueError('Supply --oracle for original sword locomotion trajectory evidence')
    from source_sword_locomotion import compile as compile_locomotion
    locomotion,locomotion_proof=compile_locomotion(player,holding,oracle)
    locomotion['guard_upper_body_policy']='source_chest_relative_mc_v1'
    movement_tags={r['clip'][7:].upper():r['source_sha256'] for s in locomotion['motion_sets'] for r in s['samples']}
    missing_motion=[]
    for tag,digest in sorted(movement_tags.items()):
        path=output/'assets/destiny2mod/guardian_animations/swords'/(tag.lower()+'.json')
        if not path.exists() or read(path).get('source_sha256')!=digest:missing_motion.append(tag)
    if missing_motion:
        from source_sword_motion import export as export_motion
        export_motion(player,output,missing_motion,oracle)
    idle=holding['standing']['clip']
    idle_asset=output/'assets/destiny2mod/guardian_animations/swords'/(idle.lower()+'.json')
    if not idle_asset.exists() or read(idle_asset).get('source_sha256')!=holding['standing']['sha256']:
        if oracle is None: raise ValueError('Supply --oracle to export original standing clip: '+idle)
        from source_sword_motion import export as export_motion
        export_motion(player,output,[idle],oracle)
    runtime = dict(schema=1, runtime_enabled=True, source_strategy='DESTINY2_LATEST', source_sha256=sha(raw), third_person=True,
                   idle_clip='native.' + idle.lower(),locomotion=locomotion,grip_policy='mc_palm_grip_v1',
                   actions={}, chains=dict(light=['light_1','light_2','light_3'], heavy=['heavy']), combo_reset_seconds=.8)
    if has_powered: runtime['chains'].update(guarded_light=['powered_light_1','powered_light_2','powered_light_3'], guarded_heavy=['powered_heavy'])
    from source_sword_actor import compile_actor
    from decode_latest import LatestRuntime
    actor_decoder=LatestRuntime(player,'80C3AC72','80C3ABDE',_project_path(Path(oracle)));actor_evidence={}
    for key, (action_hash, clip_tag) in chosen.items():
        clip = read(output / 'assets/destiny2mod/guardian_animations/swords' / (clip_tag.lower()+'.json'))
        duration = (inspect((player / 'raw' / (clip_tag + '.bin')).read_bytes(), clip_tag)['frames'] - 1) / 30
        contacts = sweep_contacts(clip, geo, round(damage, 6))
        for contact in contacts: contact['time_seconds'] = min(duration, contact['time_seconds'])
        runtime['actions'][key] = dict(clip='native.'+clip_tag.lower(), source_action=action_hash, duration_seconds=duration,
            ammo_cost=1, energy_cost=0, minimum_energy=0, minimum_guard_seconds=0,
            contacts=contacts, sounds=[])
        action_raw=(player/'raw'/(clip_tag+'.bin')).read_bytes()
        actor_contract,actor_proof=compile_actor(actor_decoder,action_raw,inspect(action_raw,clip_tag))
        actor_evidence[clip_tag]=actor_proof
        if actor_contract is not None:runtime['actions'][key]['actor_trajectory']=actor_contract
        if audio:
            report=read(_project_path(Path(audio))/'source_sword_audio_report.json')
            if report.get('clip_sha256',{}).get(clip_tag) not in (None,sha((player/'raw'/(clip_tag+'.bin')).read_bytes())):
                raise ValueError('Sword audio uses another source clip revision')
            for marker in report['clips'].get(clip_tag,[]):
                local,remote=marker['local_sounds'],marker['remote_sounds']
                for index in range(max(len(local),len(remote))):
                    runtime['actions'][key]['sounds'].append(dict(time_seconds=marker['time_seconds'],
                        local_sound=local[index] if index<len(local) else None,
                        remote_sound=remote[index] if index<len(remote) else None,volume=1,pitch=1))
            runtime['actions'][key]['sounds'].sort(key=lambda s:s['time_seconds'])
    from source_sword_followups import compile_followups, POLICY as FOLLOW_UP_POLICY
    followups, followup_proof = compile_followups(raw, runtime['actions'], runtime['chains'])
    runtime['follow_up_policy'] = FOLLOW_UP_POLICY
    for key, windows in followups.items(): runtime['actions'][key]['follow_ups'] = windows
    def length(clip_tag): return (inspect((player / 'raw' / (clip_tag + '.bin')).read_bytes(), clip_tag)['frames'] - 1) / 30
    runtime['guard'] = dict(clip='native.'+guard_tokens[1].lower(), enter_clip='native.'+guard_tokens[0].lower(),
        exit_clip='native.'+guard_tokens[2].lower(), enter_seconds=length(guard_tokens[0]), exit_seconds=length(guard_tokens[2]),
        damage_retained=1-channels[CHANNELS['sword_block']]['value'], front_dot_minimum=0,
        energy_capacity=1, energy_per_second=channels[CHANNELS['sword_decay']]['value'], energy_per_damage=0,
        recharge_per_second=channels[CHANNELS['sword_regen']]['value'], recharge_delay_seconds=0)
    # Framework-only gun fields are inert for SourceSwordItem. No projectile
    # profile, gun muzzle, ADS/reload clips or gun firing cadence is installed.
    data = dict(element={1:'kinetic',2:'arc',3:'solar',4:'void',6:'stasis',7:'strand'}[item['element']],
        ammo='destiny2_gunpack:heavy_ammo', ammo_amount=capacity, ammo_profile='sword', reserve_ammo=capacity, ammo_per_pickup=15,
        bolt='open_bolt', rpm=1, bullet=dict(life=0, bullet_amount=1, damage=round(damage,6), speed=0),
        reload=dict(type='magazine', feed=dict(empty=0,tactical=0),cooldown=dict(empty=0,tactical=0)),
        draw_time=.2,put_away_time=.1,sprint_time=0,aim_time=0,weight=3,fire_mode=['semi'],recoil=dict(pitch=[],yaw=[]),
        inaccuracy=dict(stand=0,move=0,sneak=0,lie=0,aim=0),source_sword=runtime,
        source_perk_stats=compile_stats(item,native,curves), source_inventory_hash=item['hash'],source_equipment_bucket=item['bucket_hash'],
        damage_conversion=dict(policy='rarity_damage_v1', source_channel=CHANNELS['sword_damage'], source_base=channels[CHANNELS['sword_damage']],
                               multiplier=TIERS[item['tier']][1],native_target_response_decoded=False))
    assets = output / 'assets/destiny2_gunpack'; server = output / 'data/destiny2_gunpack'
    from source_surface_emission import bind as bind_emission
    from source_dye_materials import build as build_dye_materials
    # Sword models keep their original visual root. The common material baker
    # reads fresh neutral plates and preserves independent programs from these
    # source factory assets; no gun geometry or controller is imported.
    dye_root=converted/'first_person/textures/gun/uv'
    dye_root.mkdir(parents=True,exist_ok=True)
    for suffix in ('.png','_n.png','_s.png','_r.png','_m.png','_emission.png'):
        shutil.copy2(visual_root/'textures/gun/uv'/(slug+suffix),dye_root/(slug+suffix))
    dye_materials=build_dye_materials(root,slug,visual['shared_root'],output)
    for suffix in ('.png','_n.png','_s.png','_r.png','_m.png','_emission.png','_i.png','_dye_base.png','.dye.json'):
        shutil.copy2(dye_root/(slug+suffix),visual_root/'textures/gun/uv'/(slug+suffix))
    bind_emission(visual_root/'textures/gun/uv',slug)
    for directory in ['geo_models','textures','native']:
        for path in (visual_root/directory).rglob('*'):
            if path.is_file():
                dest=assets/directory/path.relative_to(visual_root/directory);dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,dest)
    index=dict(name=f'destiny2_gunpack.gun.{slug}.name',display=f'destiny2_gunpack:{slug}_display',data=f'destiny2_gunpack:{slug}_data',
               tooltip=f'destiny2_gunpack.gun.{slug}.desc',type='sword',item_type=slug,sort=18)
    write(assets/'index/guns'/f'{slug}.json',index);write(server/'index/guns'/f'{slug}.json',index)
    # Integrated clients load the common gun contract from the client pack;
    # dedicated servers read the data pack. Both must contain identical data.
    write(server/'data/guns'/f'{slug}_data.json',data)
    write(assets/'data/guns'/f'{slug}_data.json',data)
    write(assets/'display/guns'/f'{slug}_display.json',dict(model=f'destiny2_gunpack:gun/{slug}_geo',texture=f'destiny2_gunpack:gun/uv/{slug}',
        slot=f'destiny2_gunpack:gun/slot/{slug}',hud=f'destiny2_gunpack:gun/slot/{slug}',show_crosshair=False,iron_zoom=1,
        transform=dict(scale=dict(thirdperson=[16/38]*3,ground=[.4]*3,fixed=[.4]*3)),
        animation=f'destiny2_gunpack:{slug}',state_machine='destiny2_gunpack:source_sword_state_machine',sounds={}))
    write(assets/'animations'/f'{slug}.animation.json',dict(format_version='1.8.0',animations={}))
    write(output/'assets/destiny2mod/models/item'/f'{slug}_gun.json',dict(parent='builtin/entity'))
    # API metadata and pooled icons retain shared identity across all weapons.
    from perk_metadata import build as build_perks
    pool, missing, sockets = build_perks(root,assets,item,read(_project_path(repo/'src/main/resources/data/destiny2mod/weapon_perks.json'))['perks'],visual['shared_root'])
    if missing: raise ValueError('Unregistered sword socket plugs: '+str(missing))
    write(server/'weapon_perk_pools'/f'{slug}.json',pool)
    write(assets/'weapon_perk_pools'/f'{slug}.json',pool)
    icon = source/'inventory_icon.png'
    if not icon.exists():
        with urllib.request.urlopen('https://www.bungie.net'+item['icon'],timeout=45) as response: icon.write_bytes(response.read())
    destination=assets/'textures/gun/slot'/f'{slug}.png';destination.parent.mkdir(parents=True,exist_ok=True)
    with Image.open(icon) as image:image.convert('RGBA').save(destination)
    references=visual['shared_textures']+read(assets/'native'/f'{slug}_perk_icons.json')['references']
    install_references(references,visual['shared_root'],output)
    if audio:
        # Shared sounds.json must be merged by the installer, never overwrite
        # other weapons' event definitions when copying this staged directory.
        audio=_project_path(Path(audio))
        for path in (audio/'assets/destiny2_shared/sounds').rglob('*'):
            if path.is_file():
                dest=output/'assets/destiny2_shared/sounds'/path.relative_to(audio/'assets/destiny2_shared/sounds')
                dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,dest)
        write(output/'sound_events_patch.json',read(audio/'assets/destiny2_shared/sounds.json'))
    report=dict(schema=1,inventory_hash=item['hash'],source_strategy='DESTINY2_LATEST',subtype=types[0],dispatch_component=tag,
        dispatch_sha256=sha(raw),selector='80C2FF9C',selector_sha256=sha((player/'raw/80C2FF9C.bin').read_bytes()),actions=proof,
        source_stat_channels=channels,source_socket_bindings=sockets,source_dye_materials=dye_materials,source_holding=holding,
        source_locomotion=locomotion_proof,source_actor_trajectories=actor_evidence,source_followups=followup_proof,runnable_base_combat=True,complete_original_gameplay=False,
        delivery_status='packaged_base_combat_pending_client_acceptance',
        adaptations=dict(collision='source socket and blade tip sweep; .2 MC block padding; each target once per action',
            holding='original standing and nested motion-set cycles; trajectory-derived MC direction/speed scheduling and two-tick source sample transitions; source skeleton/socket retargeted to MC proportions',
            action_cost='one heavy reserve round per accepted action; native per-phase ammo/energy multipliers not recovered',
            combo_reset_seconds=.8,energy='normalized capacity1; original regen/decay curves as per-second rates',
            damage='native damage channel times user rarity factor; no invented powered/heavy damage multiplier',
            missing=['native movement scheduling/timing and full upper-body graph/IK','native per-phase attack costs and damage multipliers','unmapped C1A sound dispatch']))
    if has_powered: report['adaptations']['missing'].append('powered-chain intrinsic stacking damage/resistance parameters; source metadata has no numeric implementation')
    write(output/'reports'/f'{slug}.json',report)
    return dict(registry=dict(id=slug,gun_id=f'destiny2_gunpack:{slug}',rarity={3:'UNCOMMON',5:'LEGENDARY',6:'EXOTIC'}[item['tier']],type='sword'),
        language={f'destiny2_gunpack.gun.{slug}.name':item['name'],f'destiny2_gunpack.gun.{slug}.desc':item.get('description',''),
                  f'item.destiny2mod.{slug}_gun':item['name']},report=report)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('roots',nargs='+',type=Path)
    p.add_argument('--catalog',type=Path,required=True);p.add_argument('--player',type=Path,required=True)
    p.add_argument('--output',type=Path,required=True);p.add_argument('--repo',type=Path,required=True)
    p.add_argument('--audio',type=Path)
    p.add_argument('--oracle',type=Path,help='Native animation backend for source locomotion trajectories and selected clips')
    a=p.parse_args();results=[]
    for root in a.roots:
        hash=read(_project_path(root/'source/catalog.json'))['items'][0]['inventory_hash']
        results.append(build(root,read(a.catalog/f'{hash}.json'),a.player,a.output,a.repo,a.audio,a.oracle));print(hash,'packaged',flush=True)
    write(a.output/'registry_entries.json',[r['registry'] for r in results])
    write(a.output/'language_patch.json',{k:v for r in results for k,v in r['language'].items()})
