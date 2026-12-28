"""Assemble an independently closed MC resource folder and install exactly it.

Resource closure is not a claim of full original game parity or visual acceptance.
The destination never supplies missing model, animation, texture or sound files.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import shutil
import uuid
import math
import os
from pathlib import Path
from managed_research import reserve_backup,finish_backup,snapshot_copy
from assemble_grenade import install as stage_grenade,read,write
from source_motion import sha
from reticle_pack import build as reticle_pack,resource_path
from shared_textures import install_references
from perk_pools import report_scope
from hud_mc_reticles import apply_report as apply_hud_reticles


def strings(value):
    if isinstance(value,str):yield value
    elif isinstance(value,list):
        for child in value:yield from strings(child)
    elif isinstance(value,dict):
        for child in value.values():yield from strings(child)


def typed_texture_references(value):
    """Walk typed texture records once, while retaining every native mip dependency."""
    seen=set()
    def walk(value):
        if isinstance(value,dict):
            if isinstance(value.get('texture'),str):
                location=value['texture']
                if location not in seen:
                    seen.add(location);yield value
            for child in value.values():yield from walk(child)
        elif isinstance(value,list):
            for child in value:yield from walk(child)
    yield from walk(value)


def lens_texture_references(lens):
    yield from typed_texture_references(lens.get('layers',[]))


def effect_texture_references(layers):
    """Only texture-bearing effect fields; source evidence is not a resource edge."""
    yield from typed_texture_references([
        layer[key] for layer in layers
        for key in ('texture','palette','palette_input','atlas','distortion') if key in layer])


def install_effect_textures(layers,shared,pack):
    return install_references([r for r in effect_texture_references(layers)
                               if r['texture'].startswith('destiny2_shared:')],shared,pack)


def validate(resources,slug):
    """Resolve the actual client/server resource graph in this folder only."""
    resources=_project_path(Path(resources)).resolve();errors=[];checked=set()
    def file(location,folder,extension='.json',domain='assets'):
        path=resource_path(resources,location,folder,extension,domain)
        checked.add(path.relative_to(resources).as_posix())
        if not path.is_file():errors.append('Missing '+path.relative_to(resources).as_posix());return None
        return path
    def doc(location,folder,domain='assets',extension='.json'):
        path=file(location,folder,domain=domain,extension=extension)
        return read(path) if path else {}
    ident='destiny2_gunpack:'+slug
    index=doc(ident,'index/guns');server_index=doc(ident,'index/guns','data')
    if index!=server_index:errors.append('Client/server index mismatch')
    if not index:return dict(resource_closed=False,errors=errors,checked=sorted(checked))
    display=doc(index['display'],'display/guns')
    data=doc(index['data'],'data/guns');server_data=doc(index['data'],'data/guns','data')
    if data!=server_data:errors.append('Client/server gun data mismatch')
    if data.get('source_spin_up_native'):
        spin=data['source_spin_up_native'];firing=doc(ident,'native_material_firing')
        if (spin.get('kind')!='native_barrel_spinup' or not spin.get('native_producer_recovered')
                or firing.get('kind')!='native_material_firing_input'
                or firing.get('inventory_hash')!=data.get('source_inventory_hash')
                or firing.get('trigger',{}).get('component')!=spin.get('source_component')):
            errors.append('Native spin producer lacks its owned source firing phase dependency')
        providers=firing.get('providers',{})
        if (set(providers.get('required_slots',[]))!={4,5,22,23,24,25,28,29}
                or not providers.get('java_ready') or providers.get('blocked_slots')
                or providers.get('required_native_conditions')):
            errors.append('Native spin producer firing providers are unavailable')
    if data.get('source_rocket_volley'):
        inventory_path=resource_path(resources,ident+'_inventory','native','.json')
        if inventory_path.exists():
            inventory=doc(ident+'_inventory','native')
            selected={p.get('hash') for s in inventory.get('sockets',[]) for p in s.get('plugs',[])
                      if p.get('hash')==s.get('initial')}
            from source_rocket_tracking import INTRINSIC as MULTITARGET_INTRINSIC
            if MULTITARGET_INTRINSIC in selected and not data.get('source_rocket_tracking'):
                errors.append('Selected multitarget rocket intrinsic lacks its source tracking profile')
    speed=data.get('bullet',{}).get('speed',5.0)  # Same omitted-field default as BulletData.
    if index.get('type')!='trace_rifle' and (not isinstance(speed,(int,float)) or not math.isfinite(speed) or speed<=0):
        errors.append('Non-trace weapon requires a positive projectile speed')
    if index.get('type')=='rocket_launcher':
        explosive=data.get('grenade',{})
        if (not explosive or not data.get('bullet',{}).get('explosion',{}).get('explode')
                or data.get('ammo')!='destiny2_gunpack:heavy_ammo'):
            errors.append('Rocket requires heavy ammo and an explosive projectile profile')
    pattern=data.get('source_shot_pattern')
    if index.get('type')=='shotgun':
        if not pattern or pattern.get('inventory_hash')!=data.get('source_inventory_hash'):
            errors.append('Shotgun lacks owned projectile distribution')
        elif (pattern.get('projectile_count')!=data.get('bullet',{}).get('bullet_amount')
              or not valid_source_projectile_count(pattern)):
            errors.append('Shotgun projectile distribution/count mismatch')
    geometry=doc(display['model'],'geo_models').get('minecraft:geometry',[{}])[0]
    bones={b['name']:b for b in geometry.get('bones',[])}
    for bone in bones.values():
        if bone.get('parent') and bone['parent'] not in bones:errors.append('Missing parent '+bone['parent'])
        mesh=bone.get('poly_mesh',{});skin=mesh.get('skinning')
        if skin:
            if skin.get('schema')!=1 or skin.get('space')!='json_model_pixels' or skin.get('bind_axes')!='flat_object_bind_axes':
                errors.append('Unsupported source skinning contract '+bone['name'])
            palette=skin.get('bones',[]);inverse=skin.get('inverse_bind',[]);weights=skin.get('weights',[])
            if not palette or len(palette)!=len(inverse) or len(weights)!=len(mesh.get('positions',[])):
                errors.append('Incomplete source skinning palette '+bone['name'])
            if set(palette)-bones.keys():errors.append('Unbound source skinning bones '+bone['name'])
            if any(len(matrix)!=16 or not all(isinstance(v,(int,float)) and math.isfinite(v) for v in matrix) for matrix in inverse):
                errors.append('Invalid source inverse bind '+bone['name'])
            for row in weights:
                if (not row or any(len(pair)!=2 or not isinstance(pair[0],int) or not 0<=pair[0]<len(palette)
                                  or not isinstance(pair[1],(int,float)) or not math.isfinite(pair[1]) or pair[1]<=0 for pair in row)
                        or not math.isclose(sum(pair[1] for pair in row),1,abs_tol=1e-5)):
                    errors.append('Invalid source vertex weights '+bone['name']);break
    for name in ('idle_view','iron_view','lefthand','righthand','lefthand_pos','righthand_pos','muzzle_pos','fixed','ground'):
        if name not in bones:errors.append('Missing mount '+name)
    for key in ('texture','slot','hud'):
        if key in display:file(display[key],'textures','.png')
    for suffix in ('_n','_s'):file(display['texture']+suffix,'textures','.png')
    surface_path=resource_path(resources,display['texture'],'textures','.surface.json')
    if surface_path.exists():
        surface=doc(display['texture'],'textures',extension='.surface.json')
        for location in surface_texture_references(surface):
            file(location.replace(':textures/',':')[:-4],'textures','.png')
    dye_path=resource_path(resources,display['texture'],'textures','.dye.json')
    if dye_path.exists():
        dye=doc(display['texture'],'textures',extension='.dye.json')
        if dye.get('schema')!='destiny_native_dye_v1':errors.append('Unsupported native dye manifest')
        for location in set(strings(dye)):
            if ':textures/' in location and location.endswith('.png'):
                file(location.replace(':textures/',':')[:-4],'textures','.png')
    fallback_path=resource_path(resources,display['texture'],'textures','.opaque_fallback.json')
    if fallback_path.exists():
        fallback=doc(display['texture'],'textures',extension='.opaque_fallback.json')
        if fallback.get('schema')!=1 or not fallback.get('layers'):errors.append('Invalid opaque fallback manifest')
        location=fallback.get('texture','')
        if not location.startswith('destiny2_gunpack:textures/') or not location.endswith('.png'):
            errors.append('Invalid opaque fallback texture')
        else:
            base=location.replace(':textures/',':')[:-4]
            for suffix in ('','_n','_s','_r','_m','_i','_emission'):file(base+suffix,'textures','.png')
            fdye_path=resource_path(resources,base,'textures','.dye.json')
            if fdye_path.exists():
                fdye=doc(base,'textures',extension='.dye.json')
                for value in set(strings(fdye)):
                    if ':textures/' in value and value.endswith('.png'):file(value.replace(':textures/',':')[:-4],'textures','.png')
            fsurface_path=resource_path(resources,base,'textures','.surface.json')
            if fsurface_path.exists():
                fsurface=doc(base,'textures',extension='.surface.json')
                for value in surface_texture_references(fsurface):file(value.replace(':textures/',':')[:-4],'textures','.png')
    flash_path=resource_path(resources,ident+'_muzzle_flash','native','.json')
    if flash_path.exists():
        flash=doc(ident+'_muzzle_flash','native')
        for reference in effect_texture_references(flash.get('layers',[])):
            file(reference['texture'],'textures','.png')
        for layer in flash.get('layers',[]):
            if layer.get('anchor','muzzle_flash') not in bones:errors.append('Missing flash socket '+layer.get('anchor','muzzle_flash'))
    effects_path=resource_path(resources,ident+'_world_effects','native','.json')
    if effects_path.exists():
        effects=doc(ident+'_world_effects','native')
        for reference in effect_texture_references(effects.get('smoke',[])+effects.get('casings',[])):
            file(reference['texture'],'textures','.png')
        if effects.get('casings') and 'source_ejection' not in bones:errors.append('Missing source ejection socket')
    projectile_path=resource_path(resources,ident+'_projectile_effects','native','.json')
    if projectile_path.exists():
        projectile=doc(ident+'_projectile_effects','native')
        if projectile.get('schema')!=1 or projectile.get('source')!='barrel_owned_projectile_entity':errors.append('Invalid original projectile effect owner')
        for reference in typed_texture_references([l.get('textures',[]) for l in projectile.get('layers',[])]):
            file(reference['texture'],'textures','.png')
    beam_path=resource_path(resources,ident+'_beam_effects','native','.json')
    if beam_path.exists():
        beam=doc(ident+'_beam_effects','native')
        if beam.get('schema')!=1 or beam.get('source')!='weapon_owned_firing_beam':errors.append('Invalid original beam effect owner')
        for reference in effect_texture_references(beam.get('layers',[])):
            file(reference['texture'],'textures','.png')
    weapon_layer_path=resource_path(resources,ident+'_weapon_layers','native','.json')
    if weapon_layer_path.exists():
        from source_weapon_layers import validate as validate_weapon_layer
        try:
            weapon_layer=validate_weapon_layer(doc(ident+'_weapon_layers','native'))
            for bone in weapon_layer['rotation_bones']:
                if bone not in bones:errors.append('Missing original owned-layer bone '+bone)
        except (ValueError,KeyError,TypeError) as failure:errors.append('Invalid owned weapon layer: '+str(failure))
    lens_path=resource_path(resources,ident+'_lens','native','.json')
    if lens_path.exists():
        lens=doc(ident+'_lens','native')
        from source_material_firing import requires_firing_profile,profile_errors
        if requires_firing_profile(lens.get('object_graph')):
            errors.extend(profile_errors(doc(ident,'native_material_firing'),data.get('source_inventory_hash')))
        for reference in lens_texture_references(lens):file(reference['texture'],'textures','.png')
        for layer in lens.get('layers',[]):
            if layer.get('dye_base'):
                location=layer['dye_base']['texture']
                file(location,'textures','.png')
                manifest=doc(location,'textures',extension='.dye.json')
                if manifest.get('schema')!='destiny_native_dye_v1' or layer.get('gear_variant')!=15:
                    errors.append('Invalid forward dye consumer '+location)
                for value in set(strings(manifest)):
                    if ':textures/' in value and value.endswith('.png'):
                        file(value.replace(':textures/',':')[:-4],'textures','.png')
            for bone in layer['bones']:
                if bone not in bones:errors.append('Missing lens mesh '+bone)
            anchor=layer.get('aim_anchor')
            for slot,curve in layer.get('rounds_loaded_constants',{}).items():
                if (not slot.isdecimal() or not 4<=int(slot)<len(layer.get('cbuffer',[]))
                    or slot in layer.get('dynamic_constants',{}) or len(curve)!=257
                    or any(len(row)!=4 or not all(isinstance(v,(int,float)) and math.isfinite(v) for v in row) for row in curve)):
                    errors.append('Invalid source rounds-loaded constant '+slot)
            if anchor:
                point=anchor.get('point',[])
                if anchor.get('bone') not in layer['bones'] or len(point)!=3 or not all(isinstance(v,(int,float)) and math.isfinite(v) for v in point):
                    errors.append('Invalid source optical anchor '+str(anchor.get('bone')))
    for style in display.get('crosshairs',{}).values():
        if 'source_program_ref' in style:
            if 'source_program' in style:errors.append('Ambiguous inline/shared reticle program')
            program=doc(style['source_program_ref'],'reticle_programs')
            if program and (program.get('adapter')!='mc_three_state_v1' or not program.get('primitives') or not program.get('expressions')):
                errors.append('Invalid shared reticle program '+style['source_program_ref'])
            for primitive in program.get('primitives',[]):
                if primitive.get('texture'):file(primitive['texture'],'textures','.png')
        for location in strings({k:v for k,v in style.items() if k!='source_program_ref'}):
            if location.startswith('destiny2_shared:'):file(location,'textures','.png')
    animations=doc(display['animation'],'animations',extension='.animation.json').get('animations',{})
    profile=doc(display['state_machine_param']['native_profile']+'_runtime','native')
    from source_progressive_control_runtime import resource_copies
    try:
        for source,_ in resource_copies(profile,resources/'assets/destiny2_gunpack',resources/'assets/destiny2_gunpack'):
            checked.add(source.relative_to(resources).as_posix())
    except ValueError as exc:
        errors.append(str(exc))
    audio=doc(ident+'_audio_runtime','native')
    required=['idle','draw','shoot','put_away','idle_aim','jump','run_enter','run_exit','land']
    segmented=data.get('segmented_reload')
    if segmented:
        if segmented!=profile.get('segmented_reload'):errors.append('Segmented reload server/runtime mismatch')
        actions=segmented.get('actions',{})
        required+=['reload_intro','reload_loop']
        if 'reload_end' in actions:required.append('reload_end')
        elif segmented.get('end_seconds',0)!=0:errors.append('Segmented reload exit duration without owned exit action')
        for name in ('reload_intro','reload_loop'):
            if not actions.get(name):errors.append('Missing segmented source action '+name)
        if segmented.get('rounds_per_loop',0)<1 or segmented.get('loop_seconds',0)<=0:
            errors.append('Invalid segmented reload feed contract')
    else:
        required+=['reload_empty','reload_tactical']
    for name in required:
        if name not in animations:errors.append('Missing action '+name)
    for name,animation in animations.items():
        missing=set(animation.get('bones',{}))-bones.keys()
        if missing:errors.append('Unbound animation bones '+name+': '+str(sorted(missing)))
    for clip in profile.get('required_clips',[]):
        # Required clips are source IDs, not the MC aliases.
        name=clip.lower() if clip.lower().startswith(('native.','mc_ads.')) else 'native.'+clip.lower()
        if name not in animations:errors.append('Missing runtime clip '+name)
    sounds=read(resources/'assets/destiny2_gunpack/sounds.json',{})
    def event(location):
        namespace,name=location.split(':',1)
        if namespace!='destiny2_gunpack' or name not in sounds:errors.append('Missing sound event '+location)
    for location in strings(display.get('sounds',{})):event(location)
    for location in strings(audio):
        if location.startswith('destiny2_gunpack:') and location!=ident:event(location)
    for animation in animations.values():
        for marker in animation.get('sound_effects',{}).values():
            for location in strings(marker):
                if location.startswith('destiny2_gunpack:'):event(location)
    for definition in sounds.values():
        for sound in definition.get('sounds',[]):
            if isinstance(sound,str):name=sound;kind='file'
            else:name=sound['name'];kind=sound.get('type','file')
            if ':' not in name:name='destiny2_gunpack:'+name
            if kind=='event':event(name)
            else:file(name,'sounds','.ogg')
    if data.get('grenade'):
        file(ident+'_grenade','models/bedrock')
        for texture in [data['grenade'].get('projectile_texture'),*data['grenade'].get('projectile_texture_frames',[])]:
            if texture:
                if ':textures/' not in texture or not texture.endswith('.png'):errors.append('Invalid projectile texture '+texture)
                else:file(texture.replace(':textures/',':')[:-4],'textures','.png')
    pool=doc(ident,'weapon_perk_pools','data')
    for perk in (pool or {}).get('source_perks',[]):
        if perk.get('type')!='SOURCE_METADATA' or perk.get('params'):
            errors.append('Generated perk unexpectedly enables gameplay '+str(perk.get('id')))
        icon=perk.get('icon','')
        if ':textures/' not in icon or not icon.endswith('.png'):errors.append('Missing generated perk icon '+str(perk.get('id')))
        else:file(icon.replace(':textures/',':')[:-4],'textures','.png')
    registry=read(resources/'assets/destiny2mod/generated_weapons.json',[])
    if not any(r.get('gun_id')==ident and r.get('id')==slug for r in registry):errors.append('Missing ITEM registration')
    file('destiny2mod:'+slug+'_gun','models/item')
    return dict(resource_closed=not errors,errors=sorted(set(errors)),checked=sorted(checked),
        animation_count=len(animations),sound_events=len(sounds),bones=len(bones))


def surface_texture_references(profile):
    """Only the texture-bearing runtime fields, excluding report provenance."""
    for key,value in profile.items():
        if key in ('color','emission'):
            for location in strings(value):
                if ':textures/' not in location or not location.endswith('.png'):
                    raise ValueError('Invalid gun surface texture '+location)
                yield location
        elif key in ('idle','firing','cooling','powered','sight') and isinstance(value,dict):
            yield from surface_texture_references(value)


def valid_source_projectile_count(pattern):
    total=sum(r.get('count',0) for r in pattern.get('distribution',[]))
    if not pattern.get('single_slug'):
        return total==pattern.get('projectile_count')
    slug=pattern['single_slug']
    # The base barrel still carries its pellet table. A selected intrinsic and
    # the owned unit damage divisor establish the single-slug override.
    return (pattern.get('projectile_count')==1
        and total==pattern.get('base_distribution_projectile_count')
        and slug.get('damage_division',{}).get('divisor')==1
        and bool(slug.get('intrinsic',{}).get('plug_hash')))


def has_reticle_surfaces(root,item):
    root=_project_path(Path(root))
    reticle_manifest=read(_project_path(root/'converted/reticles.json'))
    source_reticles=read(_project_path(root/'source/reticles/reticle_surfaces.json'))
    if (not reticle_manifest or not source_reticles or source_reticles.get('inventory_hash')!=item['hash']
            or reticle_manifest.get('inventory_hash')!=item['hash'] or source_reticles.get('errors')
            or reticle_manifest.get('source_manifest_sha256')!=sha((_project_path(root/'source/reticles/reticle_surfaces.json')).read_bytes())):
        raise ValueError('Missing, changed or failed reticle extraction')
    return bool(reticle_manifest['surfaces'] or source_reticles['parts'])


def build(root,slug,item,repo,shared):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root=_project_path(Path(root));pack=_project_path(root/'resourcepack')
    if pack.exists():pack=_project_path(root/'package_attempts'/uuid.uuid4().hex[:12]/'resourcepack')
    source_package=read(_project_path(root/'converted/source_weapon_package.json'))
    package=source_package or read(_project_path(root/'converted/grenade_package.json'))
    if not package:raise ValueError('No base combat package')
    has_reticles=has_reticle_surfaces(root,item)
    # Stage into EMPTY resources. No installed gun pack is consulted for assets.
    if source_package:
        from source_surface_emission import bind as bind_surface_emission
        dye_source=read(_project_path(root/'source/dyes.json'),[])
        if (_project_path(root/'converted/material_plan.json')).exists() and dye_source and all('locked' in r for r in dye_source):
            from source_dye_materials import build as build_dye_materials
            build_dye_materials(root,slug,shared,pack)
        # Native dye synthesis replaces the factory emission atlas. Bind its
        # resulting coverage, not the pre-dye image that may have been empty.
        bind_surface_emission(_project_path(root/'converted/first_person/textures/gun/uv'),slug)
        from source_opaque_fallback import build as build_opaque_fallback
        build_opaque_fallback(root,slug)
        stage_grenade(root,slug,item,pack,_project_path(root/'converted/first_person'),'source_weapon_package.json')
    else:stage_grenade(root,slug,item,pack)
    if (_project_path(root/'source/projectile_effects/source_chain_audit.json')).exists():
        from source_projectile_effects import install as install_projectile_effects
        install_projectile_effects(root,slug,shared,[pack])
    beam_profile=_project_path(root/'converted/first_person/native'/f'{slug}_beam_effects.json')
    if beam_profile.exists():
        from source_beam_effects import install as install_beam_effects
        install_beam_effects(beam_profile,shared,[pack])
    weapon_layer_profile=_project_path(root/'converted/first_person/native'/f'{slug}_weapon_layers.json')
    if weapon_layer_profile.exists():
        from source_weapon_layers import install as install_weapon_layer
        install_weapon_layer(weapon_layer_profile,[pack])
    write(pack/'pack.mcmeta',read(_project_path(repo/'src/main/resources/pack.mcmeta')))
    perk_icons=read(pack/'assets/destiny2_gunpack/native'/f'{slug}_perk_icons.json',{})
    if perk_icons:install_references(perk_icons['references'],shared,pack)
    flash=read(_project_path(root/'converted/source_muzzle_flash.json'),{})
    if flash:install_effect_textures(flash.get('layers',[]),shared,pack)
    effects=read(_project_path(root/'converted/source_world_effects.json'),{})
    if effects:install_effect_textures(effects.get('smoke',[])+effects.get('casings',[]),shared,pack)
    lens=read(_project_path(root/'converted/source_lens_runtime.json'),{})
    if lens:
        install_references([r for r in lens_texture_references(lens) if r['texture'].startswith('destiny2_shared:')],shared,pack)
    from source_forward_dye import install as install_forward_dyes
    install_forward_dyes(root,shared,pack)
    projection=pack.parent/(pack.name+'_reticle_overlay')
    if not has_reticles:
        # A successful empty extraction is not an unsupported shader. It also
        # does NOT prove that HUD reticles are absent from other source owners.
        reticles=dict(unique_textures=0,status='no_weapon_owned_reticle_surfaces',original_hud_binding=False)
    else:
        reticles=reticle_pack(_project_path(root/'converted'),pack,shared,projection)
        for src in (projection/'assets').rglob('*'):
            if src.is_file():
                dst=pack/src.relative_to(projection);dst.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(src,dst)
    hud_source=read(_project_path(root/'converted/hud_program_links.json'),{})
    if not hud_source:
        hud_source=dict(inventory_hash=item['hash'],graphics_programs=[],program_overrides=[])
    hud=apply_hud_reticles(hud_source,pack,shared)
    # Rebind after sight/material overlays, which may clone source meshes.
    from source_part_visibility import apply_file, rows_for_source
    visibility=apply_file(pack/'assets/destiny2_gunpack/geo_models/gun'/f'{slug}_geo.json',rows_for_source(_project_path(root/'source')))
    from source_art_regions import apply_file as apply_art_regions
    art_regions=apply_art_regions(root,pack/'assets/destiny2_gunpack/geo_models/gun'/f'{slug}_geo.json')
    art=read(_project_path(root/'source/catalog.json'),{}).get('items',[{}])[0].get('art_regions')
    if art:
        write(pack/'assets/destiny2_gunpack/native'/f'{slug}_art_regions.json',dict(
            inventory_hash=item['hash'],source=art,selection_policy='default equipped plugs at export time',
            runtime_perk_switching=False))
    report=validate(pack,slug)
    missing=package.get('missing_perks',[])
    # Older cached packages conflated unregistered plug data with effect code.
    remaining=[r for r in package['remaining'] if r not in ('unimplemented original perks',
        'original hip/sprint HUD state bindings','original hip/sprint reticle state binding')]
    if missing and 'original perk metadata registration and socket pool binding' not in remaining:
        remaining.append('original perk metadata registration and socket pool binding')
    if art_regions.get('unresolved_regions'):
        remaining.append('source art regions unresolved: '+str(art_regions['unresolved_regions']))
    unresolved_path=_project_path(root/'source/unresolved_surface_policy.json')
    unresolved=read(unresolved_path) if unresolved_path.exists() else None
    if unresolved:
        write(pack/'assets/destiny2_gunpack/native'/f'{slug}_unresolved_surfaces.json',unresolved)
        remaining.append('Original geometry retained offline; unresolved texture surfaces explicitly omitted from this usable preview')
    report.update(schema=1,inventory_hash=item['hash'],weapon=slug,resource_folder=str(pack),
        shared_reticle_textures=reticles['unique_textures'],reticle_binding=reticles,installed=False,build=False,
        hud_reticle_binding=hud,
        source_part_visibility=visibility,source_art_regions=art_regions,
        unresolved_surfaces=unresolved,
        complete_conversion=False,game_acceptance=False,
        remaining=remaining+[state+' original HUD binding: '+hud.get('states',{}).get(state,{}).get('status','not_extracted')
            for state in ('hip','sprint') if not hud.get('states',{}).get(state,{}).get('complete_geometry')],
        missing_perks=missing,**report_scope(missing),
        visual_readiness=package.get('visual_readiness',{}),
        excluded_effects=package.get('excluded_effects',[]),
        material_gaps=package.get('material_gaps',[]),
        files={p.relative_to(pack).as_posix():sha(p.read_bytes()) for p in sorted(pack.rglob('*')) if p.is_file()})
    write(_project_path(root/'direct_export_report.json'),report)
    return report


def install(root,repo):
    # Isolated conversion jobs can finish together. Serialize the merge of
    # shared sounds, localization and ITEM registration to avoid lost entries.
    checked_package(root)  # Reject tampering before creating anything in the destination.
    lock=_project_path(Path(repo)/'build/weapon-resource-install.lock');lock.parent.mkdir(parents=True,exist_ok=True)
    with lock.open('a+b') as handle:
        if handle.tell()==0:handle.write(b'0');handle.flush()
        handle.seek(0)
        if os.name=='nt':
            import msvcrt
            msvcrt.locking(handle.fileno(),msvcrt.LK_LOCK,1)
        else:
            import fcntl
            fcntl.flock(handle.fileno(),fcntl.LOCK_EX)
        try:return install_locked(root,repo)
        finally:
            handle.seek(0)
            if os.name=='nt':msvcrt.locking(handle.fileno(),msvcrt.LK_UNLCK,1)
            else:fcntl.flock(handle.fileno(),fcntl.LOCK_UN)


def checked_package(root):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root=_project_path(Path(root)).resolve();report=read(_project_path(root/'direct_export_report.json'))
    if not report or not report.get('resource_closed'):raise ValueError('Resource folder has not passed closure validation')
    if report.get('source_art_regions',{}).get('unresolved_regions'):
        raise ValueError('Source art region selection unresolved; retain preview without installing stacked alternatives')
    pack=_project_path(Path(report.get('resource_folder',root/'resourcepack'))).resolve()
    if not pack.is_relative_to(root):raise ValueError('Resource folder escapes this run')
    actual={p.relative_to(pack).as_posix():sha(p.read_bytes()) for p in pack.rglob('*') if p.is_file()}
    if actual!=report['files']:raise ValueError('Resource folder changed after validation')
    check=validate(pack,report['weapon'])
    if not check['resource_closed']:raise ValueError(str(check['errors']))
    return root,pack,actual,report


def install_locked(root,repo):
    root,pack,actual,report=checked_package(root)
    resources=_project_path(Path(repo)/'src/main/resources');writes={};backup=_project_path(root/'install_backups'/uuid.uuid4().hex[:12])
    backup_reservation=reserve_backup(backup)
    for relative in actual:
        if relative=='pack.mcmeta':continue
        dst=resources/relative;src=pack/relative
        if relative.endswith('/sounds.json') or '/lang/' in relative:
            value=read(dst,{});value.update(read(src));payload=(json.dumps(value,ensure_ascii=False,indent=2)+'\n').encode('utf-8')
        elif relative.endswith('/generated_weapons.json'):
            entries=read(src);ids={r['id'] for r in entries}
            value=[r for r in read(dst,[]) if r['id'] not in ids]+entries
            payload=(json.dumps(value,ensure_ascii=False,indent=2)+'\n').encode('utf-8')
        else:payload=src.read_bytes()
        writes[dst]=payload
    manifest=[]
    for dst in writes:
        relative=dst.relative_to(resources);manifest.append(dict(path=relative.as_posix(),existed=dst.exists()))
        if dst.exists():
            saved=backup/relative;saved.parent.mkdir(parents=True,exist_ok=True);snapshot_copy(dst,saved)
    write(backup/'manifest.json',manifest)
    finish_backup(backup_reservation)
    touched=[]
    try:
        for dst,payload in writes.items():
            touched.append(dst);dst.parent.mkdir(parents=True,exist_ok=True);dst.write_bytes(payload)
    except Exception:
        for dst in reversed(touched):
            saved=backup/dst.relative_to(resources)
            if saved.exists():shutil.copy2(saved,dst)
            elif dst.exists():dst.unlink()
        raise
    report.update(installed=True,backup=str(backup));write(_project_path(root/'direct_export_report.json'),report)
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--inventory',type=Path,required=True);p.add_argument('--repo',type=Path,required=True)
    p.add_argument('--shared-root',type=Path,required=True);p.add_argument('--install',action='store_true')
    a=p.parse_args();r=install(a.root,a.repo) if a.install else build(a.root,a.weapon,read(a.inventory),a.repo,a.shared_root)
    print(json.dumps({k:r[k] for k in ('resource_closed','errors','animation_count','sound_events','complete_conversion')},ensure_ascii=False))
    if not r['resource_closed']:raise SystemExit(1)
