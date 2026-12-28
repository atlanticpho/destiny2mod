"""Package Praxic's current complete body outputs with explicit MC input policy."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,shutil,urllib.request,io
from PIL import Image
from pathlib import Path
from current_actor_trajectory import CurrentActorTrajectory,np
from source_motion import read,write,sha
from source_sword_package import CHANNELS,sweep_contacts
from source_translation_inputs import input_binding
from source_perk_stats import compile_stats
from rarity_damage import TIERS
from source_dye_materials import build as dyes
from source_surface_emission import bind as emission
from perk_metadata import compile_metadata_pool
from source_sword_visual import references
from shared_textures import install_references

def run(root,resources=None):
    root=_project_path(Path(root));slug='weapon_'+root.name;item=read(_project_path(root/'api_inventory.json'));out=_project_path(root/'converted/current_runtime')
    visual=read(_project_path(root/'converted/source_sword_visual.json'));visual_root=_project_path(Path(visual['output']))
    holding=read(_project_path(root/'converted/current_body_holding.json'));discovery=read(_project_path(root/'converted/body_motion_discovery.json'))
    praxic=item['hash']==3049715579
    if item['type']!=18 or item['ammo']!=(2 if praxic else 3):raise ValueError('Sword ammo ownership mismatch')
    clip_reports={};sources={};body=out/'guardian_animations/swords'
    for version in ('runtime_v3','holding_v3'):
        base=_project_path(root/'current_complete_body'/version);report=read(base/'decode_report.json')
        if report['backend']!='current_native_MC_body_actor_v1' or report['failures']:raise ValueError('Current complete body conversion required')
        for row in report['clips']:
            path=base/'guardian_animations/swords'/(row['tag'].lower()+'.json')
            if sha(path.read_bytes())!=row['runtime_sha256']:raise ValueError('Body output changed')
            body.mkdir(parents=True,exist_ok=True);shutil.copy2(path,body/path.name)
            clip_reports[row['tag']]=row;sources[version]=sha((base/'decode_report.json').read_bytes())
    for folder in ('geo_models','textures','native'):shutil.copytree(visual_root/folder,out/folder,dirs_exist_ok=True)
    shutil.copy2(visual_root/'rig.json',out/'rig.json')
    dye=dyes(root,slug,visual['shared_root'],None,output_directory=out);emission(out/'textures/gun/uv',slug)
    # Admit an independent body material by its exact program, not sword type.
    from source_thermal_body import PROGRAMS as BODY_PROGRAMS,build as body_materials
    owned_materials=read(_project_path(root/'source/materials/materials.json'))
    factory=[m['material'] for m in owned_materials if BODY_PROGRAMS.get(sha((_project_path(root/'source/materials'/(m['material']+'_Pixel.bin'))).read_bytes()),{}).get('visible_cb') is not None]
    if factory:
        body_materials(item['hash'],asset_root=out,source_root=root,report_root=out/'material_proofs',include_materials=factory)
    geo=read(out/'geo_models/gun'/(slug+'_geo.json'));rig=read(out/'rig.json');units=rig['units_per_metre'];world_units=rig.get('world_units_per_metre',16)
    native=read(_project_path(root/'converted/source_gameplay_sword.json'));channels={r['channel']:r for r in native['channel_evaluation']}
    curves={}
    for name,key in CHANNELS.items():
        row=channels[key]
        if row['status']!='evaluated':raise ValueError('Unbound sword stat '+name)
        owner=next(o for o in native['owners'] if o['tag']==row['component']);group=next(g for g in owner['groups'] if g['hash']==native['selected_group'])
        table=group['tables'][row['table_index']];binding=input_binding(table['input_stat_index'],owner['table_schema'])
        curves[name]=dict(stat=str(binding['stat_hash']),minimum=table['minimum'],maximum=table['maximum'],values=[r[row['column_index']] for r in table['rows']])
    value=lambda name:channels[CHANNELS[name]]['value'];damage=value('sword_damage')*TIERS[item['tier']][1]
    selected={a['action_hash']:next(c['clip'] for v in a['variants'] for c in v['choices']) for a in discovery['actions'] if any(v.get('choices') for v in a['variants'])}
    # The source action names are unresolved. These explicit host mappings use
    # this weapon's selected body clips and remain separately reviewable.
    mapping={'light_1':'CE9A511F','light_2':'CE9A511C','light_3':'CE9A511D',
        'heavy':'DA8E1604','throw_tracking':'07D3DB03','throw_charged':'E9D650B6',
        'air_light_1':'568D98A1','air_light_2':'0F97DB3E','air_heavy':'EA1F6BD0'}
    if not praxic:mapping={'light_1':'CE9A511F','light_2':'CE9A511C','light_3':'CE9A511D','heavy':'35F9730A'}
    actor=CurrentActorTrajectory();locomotion,locomotion_proof=actor.locomotion(_project_path(root/'source/body_motion/raw'),holding['holding'])
    runtime=dict(schema=1,runtime_enabled=True,source_strategy='DESTINY2_LATEST',source_sha256=discovery['melee_sha256'],third_person=True,
        idle_clip='native.'+holding['holding']['standing']['clip'].lower(),locomotion=locomotion,grip_policy='mc_palm_grip_v1',
        model_units_per_metre=units,world_units_per_metre=world_units,actions={},chains=dict(light=['light_1','light_2','light_3'],heavy=['heavy'],air_light=['air_light_1','air_light_2'],air_heavy=['air_heavy']),combo_reset_seconds=2.5)
    if praxic:
        energy=read(out/'native'/(slug+'_energy.json'))
        blade_tip=[energy['anchor'][0],energy['anchor'][1]+energy['length']*16,energy['anchor'][2]]
    else:
        blade_tip=None
        runtime['chains']={k:v for k,v in runtime['chains'].items() if not k.startswith('air_')}
    trajectories={}
    audio=read(_project_path(root/'converted/current_audio/source_sword_audio_report.json'))
    for key,action in mapping.items():
        tag=selected[action];record=clip_reports[tag];duration=(record['frames']-1)/30
        projectile=key.startswith('throw_');clip=read(body/(tag.lower()+'.json'))
        contract,proof=actor.action((_project_path(root/'source/body_motion/raw'/(tag+'.bin'))).read_bytes());trajectories[tag]=proof
        contacts=[] if projectile else sweep_contacts(clip,geo,round(damage,6),units,blade_tip,world_units)
        for contact in contacts:
            if contact['time_seconds']>duration+1e-6:raise ValueError('Blade contact exceeds source clip')
            contact['time_seconds']=min(contact['time_seconds'],duration)
        runtime['actions'][key]=dict(clip='native.'+tag.lower(),source_action=action,duration_seconds=duration,
            ammo_cost=0 if praxic and key=='heavy' else 1,energy_cost=.5 if projectile else 0,minimum_energy=.5 if projectile else 0,minimum_guard_seconds=0,
            projectile_action=projectile,contacts=contacts,sounds=[])
        if contract is not None:runtime['actions'][key]['actor_trajectory']=contract
        if audio['clip_sha256'].get(tag)!=sha((_project_path(root/'source/body_motion/raw'/(tag+'.bin'))).read_bytes()):
            raise ValueError('Sword clip/audio revision mismatch')
        for marker in audio['clips'].get(tag,[]):
            local,remote=marker['local_sounds'],marker['remote_sounds']
            for i in range(max(len(local),len(remote))):
                runtime['actions'][key]['sounds'].append(dict(time_seconds=marker['time_seconds'],
                    local_sound=local[i] if i<len(local) else None,remote_sound=remote[i] if i<len(remote) else None,volume=1,pitch=1))
        runtime['actions'][key]['sounds'].sort(key=lambda s:s['time_seconds'])
    guard={r['action_hash']:r['clip'] for r in holding['guard']}
    runtime['guard']=dict(clip='native.'+guard['28D3FA45'].lower(),enter_clip='native.'+guard['2D75B471'].lower(),exit_clip='native.'+guard['03CF0DED'].lower(),
        enter_seconds=(clip_reports[guard['2D75B471']]['frames']-1)/30,exit_seconds=(clip_reports[guard['03CF0DED']]['frames']-1)/30,
        damage_retained=1-value('sword_block'),front_dot_minimum=0,energy_capacity=1,energy_per_second=value('sword_decay'),energy_per_damage=0,
        recharge_per_second=value('sword_regen'),recharge_delay_seconds=0)
    capacity=round(value('sword_capacity'))
    data=dict(element={1:'kinetic',2:'arc',3:'solar',4:'void',6:'stasis',7:'strand'}[item['element']],ammo='destiny2_gunpack:'+('special_ammo' if praxic else 'heavy_ammo'),ammo_amount=capacity,ammo_profile='sword',reserve_ammo=capacity,ammo_per_pickup=15,
        bolt='open_bolt',rpm=1,bullet=dict(life=0,bullet_amount=1,damage=round(damage,6),speed=0),
        reload=dict(type='magazine',feed=dict(empty=0,tactical=0),cooldown=dict(empty=0,tactical=0)),
        draw_time=.2,put_away_time=.1,sprint_time=0,aim_time=0,weight=3,fire_mode=['semi'],recoil=dict(pitch=[],yaw=[]),
        inaccuracy=dict(stand=0,move=0,sneak=0,lie=0,aim=0),source_sword=runtime,source_perk_stats=compile_stats(item,native,curves),
        source_inventory_hash=item['hash'],source_equipment_bucket=item['bucket_hash'],
        damage_conversion=dict(policy='rarity_damage_v1',source_channel=CHANNELS['sword_damage'],source_base=channels[CHANNELS['sword_damage']],multiplier=TIERS[item['tier']][1],native_target_response_decoded=False))
    write(out/'data/guns'/(slug+'_data.json'),data)
    write(out/'index/guns'/(slug+'.json'),dict(name=f'destiny2_gunpack.gun.{slug}.name',display=f'destiny2_gunpack:{slug}_display',data=f'destiny2_gunpack:{slug}_data',tooltip=f'destiny2_gunpack.gun.{slug}.desc',type='sword',item_type=slug,sort=18))
    write(out/'display/guns'/(slug+'_display.json'),dict(model=f'destiny2_gunpack:gun/{slug}_geo',texture=f'destiny2_gunpack:gun/uv/{slug}',slot=f'destiny2_gunpack:gun/slot/{slug}',hud=f'destiny2_gunpack:gun/slot/{slug}',show_crosshair=False,iron_zoom=1,
        transform=dict(scale=dict(thirdperson=[world_units/units]*3,ground=[.8]*3,fixed=[1]*3)),animation=f'destiny2_gunpack:{slug}',state_machine='destiny2_gunpack:source_sword_state_machine',sounds={}))
    write(out/'animations'/(slug+'.animation.json'),dict(format_version='1.8.0',animations={}))
    pool,missing,_=compile_metadata_pool(item,[])
    if missing:raise ValueError('Missing sword perk metadata')
    write(out/'weapon_perk_pools'/(slug+'.json'),pool)
    icon=out/'textures/gun/slot'/(slug+'.png');icon.parent.mkdir(parents=True,exist_ok=True)
    if not icon.exists():
        with urllib.request.urlopen('https://www.bungie.net'+item['icon'],timeout=45) as response:payload=response.read()
        with Image.open(io.BytesIO(payload)) as image:image.convert('RGBA').save(icon,format='PNG')
    else:
        with Image.open(icon) as image:
            if image.format!='PNG':image.convert('RGBA').save(icon,format='PNG')
    write(out/'current_materials.json',dict(shared_root=visual['shared_root'],visual=visual,dyes=dye))
    shutil.copytree(_project_path(root/'converted/current_audio/assets'),out/'assets',dirs_exist_ok=True)
    report=dict(schema=1,inventory_hash=item['hash'],runnable_base_combat=True,installed=False,client_verified=False,source_pose_backend='current_native_MC_body_actor_v1',
        current_complete_reports=sources,source_actions=mapping,source_action_names_recovered=False,locomotion=locomotion_proof,actor_trajectories=trajectories,
        mc_adapter=dict(input='three light attacks then heavy finisher; tap tracking throw; hold straight throw; release recall',action_mapping='owned source clips selected explicitly for MC input; native graph conditions not reproduced',costs='one special reserve round per light/throw, free chained finisher, normalized half-energy throws',release='35 percent of source throw clip',shader_global_7='zero neutral MC scene style',unbound_source_color='default source gradient input zero'))
    write(out/'current_package.json',report)
    if not praxic:
        from source_sword_followups import compile_followups,POLICY
        raw=(_project_path(root/'source/raw'/(discovery['melee_component']+'.bin'))).read_bytes()
        followups,proof=compile_followups(raw,runtime['actions'],runtime['chains'],retain_unmapped=True)
        runtime['follow_up_policy']=POLICY
        for key,windows in followups.items():runtime['actions'][key]['follow_ups']=windows
        write(out/'data/guns'/(slug+'_data.json'),data)
        report['source_followups']=proof
        report['mc_adapter']=dict(input='owned light combo, heavy and guard',costs='one heavy reserve round per accepted action; native per-phase multipliers unresolved',collision='owned body/socket and mesh blade sweep',unmapped_requests=sorted(set(selected)-set(mapping.values())))
        write(out/'current_package.json',report)
    if resources:install(root,_project_path(Path(resources)))
    print('CURRENT_PRAXIC_PACKAGE',len(clip_reports),len(runtime['actions']),flush=True)
    return report

def install(root,resources):
    root=_project_path(Path(root));out=_project_path(root/'converted/current_runtime');slug='weapon_'+root.name;item=read(_project_path(root/'api_inventory.json'))
    from package_current_weapon import install as gun_install
    # Reuse the backed-up installer, which separately validates body receipts.
    gun_install(root,resources)

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--install',type=Path);a=p.parse_args();run(a.root,a.install)
