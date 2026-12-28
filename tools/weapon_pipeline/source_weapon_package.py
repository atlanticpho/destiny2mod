"""Package source-player motion and owned sockets/audio as MC projectile combat.

Owned translation tables supply supported gameplay values; remaining trigger
and intrinsic overrides are explicitly reported by source_gameplay.
Source custom materials/perks remain explicit gaps in the base-combat package.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import io
from pathlib import Path
import urllib.request
from PIL import Image
from source_motion import read,write
from assemble_grenade import STAT_KEYS
from source_mounts import build as build_mounts
from perk_pools import compile_pool,report_scope
from source_surface_routes import build as route_surfaces
from source_fire_effects import build as inspect_fire_effects
from source_muzzle_flash import build as build_muzzle_flash
from source_lens_runtime import build as build_lens_runtime
from source_world_effects import build as build_world_effects

from weapon_capabilities import PRIMARY_TYPES,SPECIAL_PROJECTILE_TYPES,HEAVY_PROJECTILE_TYPES,TRACE_TYPES,BOW_TYPES,source_projectile,source_trace,source_bow
from source_art_regions import default_zoom,zoom_profile


def gameplay(item,animations,muzzle,segmented=None,shot_pattern=None,charge=None):
    if item.get('type')==23:
        if segmented:raise ValueError('Segmented grenade reload requires an explicit projectile-package adapter')
        from source_grenade_package import gameplay as grenade_gameplay
        return grenade_gameplay(item,animations,muzzle)
    if not (source_projectile(item) or source_trace(item) or source_bow(item)):
        raise ValueError('Unsupported MC projectile trigger/munition category; do not substitute another weapon')
    kind,mode=(PRIMARY_TYPES | SPECIAL_PROJECTILE_TYPES | HEAVY_PROJECTILE_TYPES | TRACE_TYPES | BOW_TYPES)[item['type']]
    stats={STAT_KEYS[s['hash']]:s['value'] for s in item['stats'] if s['hash'] in STAT_KEYS}
    stats['zoom']=default_zoom(item)['value']
    if source_bow(item):
        from source_bow import compile_profile
        bow=compile_profile(item,animations)
        stats.update(draw_time_ms=bow['draw_time_ms'],magazine=1,
            rpm=60000/bow['draw_time_ms'])
    if item.get('type')==11:
        if not charge or charge.get('inventory_hash')!=item['hash'] or not charge.get('candidate_volley_profile'):
            raise ValueError('Fusion requires its own decoded charge/count/cadence relation')
        stats['rpm']=charge.get('native_cycle_rate_per_second',0)*60
    if stats.get('rpm',0)<=0 or stats.get('magazine',0)<=0:raise ValueError('Missing API rate/capacity')
    length=lambda name:round(float(animations[name]['animation_length']),2)
    if segmented:
        if segmented.get('rounds_source',{}).get('inventory_hash')!=item['hash']:
            raise ValueError('Segmented reload lacks owned native rounds binding')
        import math
        empty=tactical=round(segmented['intro_seconds']+math.ceil(stats['magazine']/segmented['rounds_per_loop'])*segmented['loop_seconds']+segmented['end_seconds'],4)
    else:
        empty=length('reload_empty');tactical=length('reload_tactical')
    if empty<=0 or tactical<=0:raise ValueError('Source reload timing is empty')
    # An explicit common MC balance policy, not claimed Destiny damage constants.
    damage=round(900/stats['rpm'],2)
    data=dict(element={1:'kinetic',2:'arc',3:'solar',4:'void',6:'stasis',7:'strand'}[item['element']],
        ammo='destiny2_gunpack:'+{1:'primary_ammo',2:'special_ammo',3:'heavy_ammo'}[item['ammo']],ammo_amount=stats['magazine'],ammo_profile=kind,
        bolt='open_bolt',rpm=stats['rpm'],native_camera_relative=True,projectile_muzzle=muzzle,
        native_fire_recovery_ticks=round(length('shoot')*20),
        bullet=dict(life=1,bullet_amount=1,damage=damage,speed=160,gravity=0,friction=0,knockback=.05,pierce=1,
            tracer_count_interval=0,extra_damage=dict(head_shot_multiplier=1.6,armor_ignore=0)),
        reload=dict(type='magazine',feed=dict(empty=empty,tactical=tactical),cooldown=dict(empty=empty,tactical=tactical)),
        draw_time=length('draw'),put_away_time=length('put_away'),sprint_time=length('run_enter'),aim_time=.25,weight=3,
        fire_mode=[mode],recoil=dict(pitch=[],yaw=[]),inaccuracy=dict(stand=0,move=0,sneak=0,lie=0,aim=0),
        source_stats=stats,source_inventory_hash=item['hash'],source_equipment_bucket=item['bucket_hash'])
    if segmented:data['segmented_reload']=segmented
    if source_trace(item):
        data['bullet_type']='hitscan'
        data['source_trace']=dict(schema=1,inventory_hash=item['hash'],
            source=dict(type=item['type'],ammo=item['ammo'],rpm_stat=4284893193),
            adapter='MC continuous held trigger; source rate and owned audio/animation/material resources',
            native_beam_dispatch_recovered=False)
    if source_bow(item):
        from source_bow import apply as apply_bow
        apply_bow(item,data,animations)
    if item.get('type')==11:
        data['charge_trigger']=charge['candidate_profile']
        data['timed_volley']=charge['candidate_volley_profile']
    if item.get('type')==7:
        from source_shot_pattern import apply as apply_shot_pattern
        apply_shot_pattern(item,data,shot_pattern)
    if item.get('type')==10:
        # The shared explosive entity also supports straight impact projectiles.
        # Physics and fallback damage are explicit MC policies, not source constants.
        data.update(grenade=dict(mode='impact',gravity=0,drag=1,restitution=0,remote_release=False,
                arming_ticks=0,projectiles=1,spread_degrees=0,muzzle_hip=muzzle['hip'],muzzle_ads=muzzle['ads']))
        data['bullet'].update(life=5,damage=10,speed=60,gravity=0,knockback=0,
            extra_damage=dict(head_shot_multiplier=1,armor_ignore=0),
            explosion=dict(explode=True,radius=3.5,damage=20,knockback=True,delay=0,destroy_block=False))
        data['projectile_adapter']=dict(kind='straight_impact_explosive',native_physics_recovered=False,
            policy='MC straight flight at 60 blocks/second, 5 seconds; 3.5 block blast; source loading-round mesh and owned muzzle',
            fallback_damage='existing heavy explosive MC policy: direct 10, blast 20; replace only with both owned source bases')
    return kind,data


def build(root,slug,item,repo,oracle=None):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root=_project_path(Path(root));out=_project_path(root/'converted/first_person')
    if read(_project_path(root/'source/catalog.json'))['items'][0]['inventory_hash']!=item['hash'] or slug!='weapon_'+str(item['hash']):
        raise ValueError('Source/API/package identity mismatch')
    runtime=read(_project_path(root/'converted/source_player_runtime_report.json'))
    if not runtime.get('mc_scheduler_ready'):raise ValueError('Source player runtime incomplete')
    audio=read(_project_path(root/'converted/source_weapon_audio_report.json'))
    if not audio.get('weapon_audio_ready'):raise ValueError('Source weapon audio incomplete')
    from source_tail_dsp import build as bind_tail_dsp
    bind_tail_dsp(root,slug,out)
    from source_art_regions import apply_file as apply_art_regions
    art_regions=apply_art_regions(root,out/'geo_models/gun'/f'{slug}_geo.json')
    mounts=build_mounts(root,slug,out)
    from source_part_visibility import apply_file, rows_for_source
    visibility=apply_file(out/'geo_models/gun'/f'{slug}_geo.json',rows_for_source(_project_path(root/'source')))
    from source_ads_fire import build as bind_ads_fire
    bind_ads_fire(root,slug)
    lens_runtime=build_lens_runtime(root,slug)
    surfaces=route_surfaces(root,slug,lens_runtime)
    fire_effects=inspect_fire_effects(root)
    muzzle_flash=build_muzzle_flash(root,slug,_project_path(Path(read(root/'converted/reticles.json')['shared_root'])),item)
    world_effects=build_world_effects(root,slug,_project_path(Path(read(root/'converted/reticles.json')['shared_root'])),item)
    from source_effect_coverage import build as audit_effect_coverage
    audit_effect_coverage(root)
    lens_assets=read(_project_path(root/'converted/source_lens_assets.json')) if (_project_path(root/'converted/source_lens_assets.json')).exists() else None
    animations=read(out/'animations'/f'{slug}.animation.json')['animations']
    native=read(out/'native'/f'{slug}_runtime.json')
    shot_pattern=None
    if item.get('type')==7:
        from source_shot_pattern import inspect as inspect_shot_pattern
        shot_pattern=inspect_shot_pattern(root)
        write(_project_path(root/'converted/source_shot_pattern.json'),shot_pattern)
    charge=None
    if item.get('type')==11:
        charge=read(_project_path(root/'converted/source_charge_trigger.json'))
        source_audio=read(out/'native'/f'{slug}_audio_runtime.json')
        if not source_audio.get('charge'):raise ValueError('Fusion charge sound gates unavailable')
    kind,data=gameplay(item,animations,mounts['projectile_muzzle'],native.get('segmented_reload'),shot_pattern,charge)
    if source_projectile(item) or source_trace(item) or source_bow(item) or item.get('type')==23:
        from source_gameplay import apply as apply_source_gameplay
        apply_source_gameplay(root,item,data)
        if item.get('type')==13 and (data.get('fire_mode')!=['burst'] or not data.get('burst_data')):
            raise ValueError('Pulse rifle requires its own decoded burst count and cadence; no class-default burst is installed')
    from source_input_provenance import trace as trace_inputs
    vertex_inputs={key for layer in lens_runtime['layers']
        for key in layer.get('vertex_deformation',{}).get('neutral_inputs',{})}
    input_provenance=trace_inputs(root,vertex_inputs,data) if vertex_inputs else None
    if input_provenance:
        write(_project_path(root/'converted/source_input_provenance.json'),input_provenance)
    if item.get('type') in (10,23):
        from source_grenade_package import projectile
        projectile_report=projectile(root,slug,out)
        if projectile_report.get('texture'):
            data['grenade']['projectile_texture']=projectile_report['texture']
            data['grenade']['projectile_texture_frames']=projectile_report.get('texture_frames',[])
    icon=out/'textures/gun/slot'/f'{slug}.png';icon.parent.mkdir(parents=True,exist_ok=True)
    if not icon.exists():
        if not item.get('icon','').startswith('/common/'):raise ValueError('Invalid API icon path')
        with urllib.request.urlopen('https://www.bungie.net'+item['icon'],timeout=45) as response:raw=response.read()
        with Image.open(io.BytesIO(raw)) as im:
            if im.width>1024 or im.height>1024:raise ValueError('Unexpected API icon dimensions')
            im.convert('RGBA').save(icon)
    fragment=read(out/'native'/f'{slug}_display_fragment.json')
    display=dict(model=f'destiny2_gunpack:gun/{slug}_geo',texture=f'destiny2_gunpack:gun/uv/{slug}',
        slot=f'destiny2_gunpack:gun/slot/{slug}',hud=f'destiny2_gunpack:gun/slot/{slug}',show_crosshair=True,
        iron_zoom=max(1,data['source_stats'].get('zoom',10)/10),
        source_zoom=zoom_profile(item),
        zoom_model_fov=70,transform=dict(scale=dict(thirdperson=[mounts['thirdperson_scale']]*3,ground=[.6]*3,fixed=[1]*3)),**fragment)
    # An optic is installed by the owned Reticle material converter. The HUD
    # ironsights row alone does not establish that its geometry is visible in
    # MC ADS (it can be a generic hip widget behind native visibility control).
    display.setdefault('crosshairs',{}).setdefault('ads',dict(hide=True))
    from source_camera import build as camera_build, apply as camera_apply
    camera_report=camera_build(root,slug,out)
    camera_apply(display,camera_report)
    write(out/'display/guns'/f'{slug}_display.json',display)
    write(out/'data/guns'/f'{slug}_data.json',data)
    # The source interface and selected gameplay writers must both exist before
    # binding the original persistent spin producer. Refresh the material graph
    # after writing this package's new gun data, never against an older export.
    if data.get('source_spin_up'):
        from source_spin_materials import install as bind_source_spin
        bound_spin=bind_source_spin(root,slug)
        if bound_spin:
            data=read(out/'data/guns'/f'{slug}_data.json')
            lens_runtime=read(_project_path(root/'converted/source_lens_runtime.json'))
    # Every admitted weapon_firing consumer needs its own barrel lifecycle,
    # including multi-bolt weapons without a spin-up producer.
    from source_material_firing import export_for_graph
    material_firing=export_for_graph(root,slug,out/'data/guns'/f'{slug}_data.json',
        lens_runtime.get('object_graph'))
    if charge:
        charge.update(ready_to_install=True,remaining=[],
            native_sequence_scheduler_verified=False,
            runtime_adapter='MC server charge clock, original sound gates, native fire/reload clips, timed physical volley')
        write(_project_path(root/'converted/source_charge_trigger.json'),charge)
    write(out/'index/guns'/f'{slug}.json',dict(name=f'destiny2_gunpack.gun.{slug}.name',display=f'destiny2_gunpack:{slug}_display',
        data=f'destiny2_gunpack:{slug}_data',tooltip=f'destiny2_gunpack.gun.{slug}.desc',type=kind,item_type=slug,sort=5))
    from perk_metadata import build as build_perk_metadata
    pool,missing,sockets=build_perk_metadata(root,out,item,read(_project_path(Path(repo)/'src/main/resources/data/destiny2mod/weapon_perks.json'))['perks'],read(_project_path(root/'converted/reticles.json'))['shared_root'])
    write(out/'weapon_perk_pools'/f'{slug}.json',pool);write(out/'native'/f'{slug}_inventory.json',item)
    from source_progressive_control_runtime import build as build_source_controls
    control_runtime=build_source_controls(root,slug,out,oracle,allow_unimplemented=True)
    from source_charge_controls import build as build_charge_controls
    charge_controls=build_charge_controls(root,slug,out,oracle)
    material=read(_project_path(root/'converted/material_report.json'))
    from source_surface_emission import bind as bind_surface_emission
    emission_binding=bind_surface_emission(out/'textures/gun/uv',slug)
    report=dict(schema=1,id=slug,inventory_hash=item['hash'],weapon_type=kind,runnable_base_combat=True,
        complete_conversion=False,material_complete=material['complete'],material_gaps=material['custom_surfaces'],
        missing_perks=missing,**report_scope(missing),source_socket_bindings=sockets,mount_source=mounts['source']['component'],
        surface_routes=surfaces,
        source_emission_binding=emission_binding,
        source_part_visibility=visibility,source_art_regions=art_regions,
        source_control_runtime=control_runtime,
        source_charge_controls=charge_controls,
        excluded_effects=muzzle_flash.get('excluded',[]),
        source_lens_assets=lens_assets,
        source_lens_runtime=lens_runtime,
        source_material_firing=material_firing,
        source_input_provenance=input_provenance,
        source_world_effects=world_effects,
        optical_alignment=mounts['source'].get('optical_axis'),
        zoom_policy=dict(api_zoom=data['source_stats'].get('zoom'),iron_zoom=display['iron_zoom'],
            initial_socket_contributions=default_zoom(item),
            mapping='MC world magnification = max(1, (base Zoom + initial plug contributions) / 10); independent source hand FOV',
            native_camera_program_recovered=False),
        camera_projection=camera_report,
        visual_readiness=dict(native_muzzle_flash=False,source_billboard_flash_layers=len(muzzle_flash['layers']),
            source_remote_flash_layers=sum(l.get('view')=='third' for l in muzzle_flash['layers']),
            source_axial_flash_layers=sum(l.get('axial',False) for l in muzzle_flash['layers']),
            source_brake_ports=sum(l.get('brake',False) for l in muzzle_flash['layers']),
            source_smoke_layers=len(world_effects['smoke']),source_casing_views=len(world_effects['casings']),
            partial_lens_runtime=lens_runtime['partial_runtime_ready'],source_lens_layers=len(lens_runtime['layers']),
            partial_muzzle_flash=bool(muzzle_flash['layers']),source_forward_surfaces=not bool(surfaces['routes']),
            source_fire_sequence=fire_effects['component'],source_particle_count=fire_effects['particle_count']),
        remaining=['source custom material reflection/view inputs'] if not material['complete'] else [])
    report['remaining']+=['original muzzle-flash sequence/emitter/material runtime']
    if control_runtime['status']=='blocked_source_controls':
        report['remaining'].append('Source progressive controls not installed: '+control_runtime['reason'])
    if input_provenance:
        missing_inputs=[key for key,row in input_provenance['inputs'].items() if not row['runtime_binding_available']]
        if missing_inputs:
            report['remaining'].append('source vertex engine inputs unbound: '+', '.join(missing_inputs))
    if missing:report['remaining'].append('original perk metadata registration and socket pool binding')
    report['remaining']+=['original hip/sprint HUD state bindings','original dynamic socket/sequence programs and Wwise RTPC/DSP','in-game and multiplayer acceptance']
    if data.get('projectile_adapter'):
        report['projectile_adapter']=data['projectile_adapter']
        report['remaining']+=['original projectile physics, explosion radius and flight/impact VFX/audio dispatch']
    report['mc_balance']='MC damage/projectile policy, API rate/capacity and source action timing; not decoded Destiny damage'
    unresolved=_project_path(root/'source/unresolved_surface_policy.json')
    if unresolved.exists():
        report['unresolved_surfaces']=read(unresolved)
        report['material_complete']=False
        report['material_gaps']+=[dict(row,omitted_from_preview=True) for row in report['unresolved_surfaces']['surfaces']]
        report['remaining'].append('Explicit unresolved source texture surfaces omitted from usable preview; original geometry is preserved offline')
    write(out/'source_weapon_package.json',report);write(_project_path(root/'converted/source_weapon_package.json'),report)
    print(dict(runnable_base_combat=True,type=kind,material_gaps=len(report['material_gaps']),missing_perks=len(missing)))
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--inventory',type=Path,required=True);p.add_argument('--repo',type=Path,required=True)
    p.add_argument('--oracle-directory',type=Path,required=True)
    a=p.parse_args();build(a.root,a.weapon,read(a.inventory),a.repo,a.oracle_directory)
