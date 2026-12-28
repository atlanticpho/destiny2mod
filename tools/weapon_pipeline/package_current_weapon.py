"""Stage current-native MC actor output with owned sockets and heat contracts.

Independent of retired whole-clip exporters. The receipt records uncompleted
audio/material/gameplay work; staging is never a claim of client acceptance.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,copy,json,math,io,shutil,urllib.request,uuid
from pathlib import Path
from managed_research import reserve_backup,finish_backup,snapshot_copy
from current_weapon_motion import np
from source_motion import read,write,sha
from export_animations import transform
from source_fp_camera import sampling_camera
from source_mounts import discover,mounts_from_source,selected_scope_eye
from source_optics import discover as optical_axis
from weapon_capabilities import PRIMARY_TYPES,SPECIAL_PROJECTILE_TYPES,HEAVY_PROJECTILE_TYPES,BOW_TYPES
from assemble_grenade import STAT_KEYS
from source_art_regions import default_zoom,zoom_profile
from prepare_renegades import DYNAMIC
from resource_install import serialized_install,commit as commit_resources,verify_owned_replacements

def merge_heat_stats(data,heat):
    """Heat adds its owned curves without replacing recoil/action bindings."""
    stats=data.get('source_perk_stats')
    if not stats:raise ValueError('Heat packaging requires the complete owned investment table')
    source=heat['source_perk_stats']
    if stats['base']!=source['base'] or stats['slots']!=source['slots']:
        raise ValueError('Heat and gameplay investment owners differ')
    for key in set(heat['rates'])|{'active_vent_seconds'}:
        stats['curves'][key]=source['curves'][key]

def current_pose_record(root,runtime,tag):
    """Resolve repaired clips and their hashes before dependent mount export."""
    directories=[]
    repair=runtime.get('current_complete_pose',{}).get('shared_hold_retarget')
    if repair:
        directory=_project_path(Path(repair['pose_directory']));report=directory/'decode_report.json'
        if sha(report.read_bytes())!=repair['report_sha256']:raise ValueError('Shared holding pose receipt changed')
        directories.append(directory)
    directories.append(_project_path(root/'current_complete_motion/runtime_v2'))
    for directory in directories:
        report=read(directory/'decode_report.json')
        row=next((r for r in report['clips'] if r['tag']==tag),None)
        if row is None:continue
        path=directory/(tag+'.npz')
        if sha(path.read_bytes())!=row['output_sha256']:raise ValueError('Current ADS pose changed')
        return path,row,report
    raise ValueError('Missing complete pose '+tag)

def held_rest_pose(out,slug):
    """World items retain the owned internal hold, without FP root/camera/hands."""
    rig=read(out/'rig.json');runtime=read(out/'native'/(slug+'_runtime.json'))
    tag=runtime['action_evidence']['idle']['candidates'][0]['clip']
    animation_path=out/'animations'/(slug+'.animation.json')
    channels=read(animation_path)['animations']['native.'+tag.lower()]['bones']
    def first(value):return value[min(value,key=float)] if isinstance(value,dict) else value
    parts=[]
    for bone in rig['source']:
        if bone['parent']<0:continue
        name=rig['bone_names'][str(bone['index'])];values=channels[name]
        parts.append(dict(bone=name,position=first(values['position']),rotation=first(values['rotation']),scale=first(values['scale'])))
    result=dict(schema=1,weapon=slug,parts=parts,source_clip=tag,source_animation_sha256=sha(animation_path.read_bytes()),
        policy='first owned continuous idle sample, internal child bones only; preserve world placement and scoped dynamic layers',client_verified=False)
    write(out/'native'/(slug+'_held_rest_pose.json'),result);return result

def owned_support(root,runtime,rig,evidence):
    rows=[r for r in evidence['rows'] if r.get('name')=='support']
    if len(rows)!=1:raise ValueError('Missing or ambiguous owned support locator')
    row=rows[0];tag=runtime['action_evidence']['idle']['candidates'][0]['clip']
    path,record,_=current_pose_record(root,runtime,tag);pose=np.load(path)['object_poses'][0]
    roles=rig['source_roles']['weapon_indices'];rootbone=next(b['index'] for b in rig['source'] if b['parent']<0)
    matrix=lambda index:transform(pose[index,:4],pose[index,4:7],pose[index,7])
    m=np.linalg.inv(matrix(roles[str(rootbone)]))@matrix(roles[str(row['parent_index'])])@np.asarray(row['local_matrix'])
    x,y,z=m[:3,3];units=rig['units_per_metre']
    return dict(policy='owned_idle_internal_hold',name_hash=row['name_hash'],parent_hash=row['parent_hash'],
        source_clip=tag,source_pose_sha256=record['output_sha256'],sample=0,
        render_pixels=[float(y*units),float(-z*units),float(-x*units)],
        adapter='MC palm/limb constraint; owned internal hold matches world mesh, source root motion excluded')


def current_ads_camera(root,runtime,rig):
    roles=rig['source_roles'];camera=roles['camera']
    weapon=roles['weapon_indices'][str(next(b['index'] for b in rig['source'] if b['parent']==-1))]
    matrices=[];proof=[];camera_bones={}
    if not runtime['action_evidence']['idle_aim']['candidates']:
        raise ValueError('No current ADS pose candidates')
    for tag in sorted({c['clip'] for c in runtime['action_evidence']['idle_aim']['candidates']}):
        path,row,report=current_pose_record(root,runtime,tag)
        with np.load(path) as sample:pose=sample['object_poses'][0]
        matrix=lambda i:transform(pose[i,:4],pose[i,4:7],pose[i,7])
        inverse=np.linalg.inv(sampling_camera(pose,rig,camera));matrices.append(inverse@matrix(weapon))
        for bone,index in roles['weapon_indices'].items():camera_bones.setdefault(bone,[]).append((inverse@matrix(index)).tolist())
        proof.append(dict(clip=tag,output_sha256=row['output_sha256'],sample=0))
    if any(not np.allclose(m,matrices[0],atol=1e-4,rtol=0) for m in matrices[1:]):raise ValueError('Distinct ADS neutral branches')
    return dict(camera_gun=matrices[0].tolist(),camera_bones=camera_bones,candidates=proof,
        camera_bone=camera,weapon_bone=weapon,camera_basis='actor_fp_camera_local',policy=report['actor_policy'],
        mc_preserve_actor_eye_relief=True)


def mounts(root,out,slug):
    rig=read(out/'rig.json');runtime=read(out/'native'/f'{slug}_runtime.json')
    camera=current_ads_camera(root,runtime,rig)
    evidence=discover(root,rig)
    evidence['native_ads_camera']=camera
    eye,selection=selected_scope_eye(_project_path(root/'source'),rig)
    evidence['scope_eye_selection']=selection
    if eye is not None:evidence['selected_scope_eye']=eye
    evidence['optical_axis']=optical_axis(root)
    path=out/'geo_models/gun'/f'{slug}_geo.json';geo=read(path)
    bound,projectile=mounts_from_source(geo,rig,evidence,True)
    bones=geo['minecraft:geometry'][0]['bones'];by={b['name']:b for b in bones}
    for name,mount in bound.items():
        if name in by:by[name].update(mount)
        else:bones.append(dict(name=name,**mount))
    write(path,geo)
    parts=[b['source_part']for b in bones if b.get('source_part')and 'flags'in b['source_part']]
    opaque=[p for p in parts if p.get('stage')=='GenerateGbuffer']
    scope_hides_hands=bool(opaque)and not any(p['flags']&4 for p in opaque)and any(p['flags']&4 for p in parts)
    display_path=out/'display/guns'/f'{slug}_display.json'
    if display_path.exists():
        display=read(display_path);display['native_scope_hides_hands']=scope_hides_hands;write(display_path,display)
    result=dict(schema=1,weapon=slug,source=evidence,mounts=bound,projectile_muzzle=projectile,
        model_units_per_metre=rig['units_per_metre'],world_units_per_metre=rig.get('world_units_per_metre',16),
        thirdperson_scale=rig.get('world_units_per_metre',16)/rig['units_per_metre'],scope_hides_hands=scope_hides_hands,
        grip_binding='owned_socket_at_mc_palm',
        owned_support=owned_support(root,runtime,rig,evidence),
        hand_visibility_adapter='MC arms follow the source opaque-body ADS visibility; all source opaque parts must exclude ADS and a source ADS mesh must exist')
    write(out/'native'/f'{slug}_mounts.json',result);return result

def package(root):
    from PIL import Image
    from source_gameplay import apply as apply_gameplay
    from source_camera import build as camera_build,apply as camera_apply
    from perk_metadata import compile_metadata_pool
    root=_project_path(Path(root));out=_project_path(root/'converted/current_runtime');slug='weapon_'+root.name;item=read(_project_path(root/'api_inventory.json'))
    assembly=read(out/'assembly_report.json');runtime=read(out/'native'/f'{slug}_runtime.json')
    if assembly['source_pose_backend']!='current_native_MC_action_actor_v1':raise ValueError('Current complete pose required')
    bound=mounts(root,out,slug);held_rest_pose(out,slug);animations=read(out/'animations'/f'{slug}.animation.json')['animations']
    kind,mode=(PRIMARY_TYPES|SPECIAL_PROJECTILE_TYPES|HEAVY_PROJECTILE_TYPES|BOW_TYPES)[item['type']]
    stats={STAT_KEYS[s['hash']]:s['value'] for s in item['stats'] if s['hash'] in STAT_KEYS}
    stats['zoom']=default_zoom(item)['value'];heat=read(_project_path(root/'native_heat_parameters.json')) if (_project_path(root/'native_heat_parameters.json')).exists() else None
    if bool(heat)!=bool(runtime.get('heat_vent')):raise ValueError('Heat data/action owner mismatch')
    if stats.get('rpm',0)<=0:raise ValueError('Missing source RPM')
    length=lambda key:float(animations[key]['animation_length'])
    if heat:
        capacity=0;empty=tactical=0
    elif runtime.get('segmented_reload'):
        capacity=stats['magazine'];stage=runtime['segmented_reload']
        empty=tactical=stage['intro_seconds']+math.ceil(capacity/stage['rounds_per_loop'])*stage['loop_seconds']+stage['end_seconds']
    else:
        capacity=stats['magazine'];empty=length('reload_empty');tactical=length('reload_tactical')
    data=dict(element={1:'kinetic',2:'arc',3:'solar',4:'void',6:'stasis',7:'strand'}[item['element']],
        ammo='destiny2_gunpack:'+{1:'primary_ammo',2:'special_ammo',3:'heavy_ammo'}[item['ammo']],
        ammo_amount=capacity,ammo_profile=kind,bolt='open_bolt',rpm=stats['rpm'],native_camera_relative=True,
        projectile_muzzle=bound['projectile_muzzle'],native_fire_recovery_ticks=round(length('shoot')*20),
        bullet=dict(life=1,bullet_amount=1,damage=round(900/stats['rpm'],2),speed=160,gravity=0,friction=0,
            knockback=.05,pierce=1,tracer_count_interval=0,extra_damage=dict(head_shot_multiplier=1.6,armor_ignore=0)),
        reload=dict(type='magazine',feed=dict(empty=empty,tactical=tactical),cooldown=dict(empty=empty,tactical=tactical)),
        draw_time=length('draw'),put_away_time=length('put_away'),sprint_time=length('run_enter'),aim_time=.25,weight=3,
        fire_mode=[mode],recoil=dict(pitch=[],yaw=[]),inaccuracy=dict(stand=0,move=0,sneak=0,lie=0,aim=0),
        source_stats=stats,source_inventory_hash=item['hash'],source_equipment_bucket=item['bucket_hash'])
    if runtime.get('segmented_reload'):data['segmented_reload']=copy.deepcopy(runtime['segmented_reload'])
    gameplay=apply_gameplay(root,item,data)
    if heat:
        # Active rates are source investment curves. Windows/rewards are the
        # declared MC intrinsic adapter until the corresponding writer is bound.
        actions=runtime['heat_vent'];dynamic=any(s['initial'] in DYNAMIC for s in item['sockets'])
        data['heat_weapon']=dict(schema=1,archetype='dynamic' if dynamic else 'balanced',parameter_source='minecraft_adapter',
            heat_per_shot=heat['rates']['heat_per_shot']['value'],passive_per_tick=heat['rates']['cooling_per_second']['value']/20,
            vent_per_tick=1/(20*heat['active_vent']['value']),cooling_delay_ticks=10,
            perfect_vent_threshold=.9,perfect_vent_multiplier=4,limiter_threshold=.125,limiter_ticks=100,limiter_heat_multiplier=.5,
            vent_enter_ticks=math.ceil(actions['vent_enter_seconds']*20-1e-5),
            vent_exit_ticks=math.ceil(actions['vent_exit_seconds']*20-1e-5),overheat_release_threshold=.15,
            use_source_heat_curves=True,use_source_vent_curve=True)
        merge_heat_stats(data,heat);data.pop('source_reload_timing',None)
        data['reload']=dict(type='magazine',feed=dict(empty=0,tactical=0),cooldown=dict(empty=0,tactical=0))
        write(out/'native'/f'{slug}_heat_binding.json',dict(source=heat,actions=actions,
            mc_adapter_fields=['cooling_delay_ticks','perfect_vent_threshold','perfect_vent_multiplier','limiter_threshold','limiter_ticks','limiter_heat_multiplier'],
            entry_exit_policy='authored full source clip duration, quantized up to server ticks'))
    fragment=dict(animation=f'destiny2_gunpack:{slug}',state_machine='destiny2_gunpack:native_source_state_machine',
        state_machine_param={'native_profile':f'destiny2_gunpack:{slug}'})
    write(out/'native'/f'{slug}_display_fragment.json',fragment)
    display_path=out/'display/guns'/f'{slug}_display.json'
    previous_display=read(display_path) if display_path.exists() else {}
    display=dict(model=f'destiny2_gunpack:gun/{slug}_geo',texture=f'destiny2_gunpack:gun/uv/{slug}',
        slot=f'destiny2_gunpack:gun/slot/{slug}',hud=f'destiny2_gunpack:gun/slot/{slug}',show_crosshair=True,
        iron_zoom=max(1,stats['zoom']/10),source_zoom=zoom_profile(item),zoom_model_fov=70,native_scope_hides_hands=bound['scope_hides_hands'],
        crosshairs=copy.deepcopy(previous_display.get('crosshairs',dict(ads=dict(hide=True)))),
        transform=dict(scale=dict(thirdperson=[bound['thirdperson_scale']]*3,ground=[.6]*3,fixed=[1]*3)),**fragment)
    camera_apply(display,camera_build(root,slug,out))
    icon=out/'textures/gun/slot'/f'{slug}.png';icon.parent.mkdir(parents=True,exist_ok=True)
    if not icon.exists():
        if not item['icon'].startswith('/common/'):raise ValueError('Invalid official icon')
        with urllib.request.urlopen('https://www.bungie.net'+item['icon'],timeout=45) as response:raw=response.read()
        with Image.open(io.BytesIO(raw)) as im:im.convert('RGBA').save(icon)
    pool,missing,_=compile_metadata_pool(item,[])
    if missing:raise ValueError('Unregistered source perk metadata')
    write(out/'weapon_perk_pools'/f'{slug}.json',pool)
    write(display_path,display);write(out/'data/guns'/f'{slug}_data.json',data)
    # Repackaging must retain owned HUD states and refresh the actual Reticle
    # stage before installation, rather than resetting ADS to hide=True.
    reticle_manifest=root/'source/reticles/reticle_surfaces.json'
    reticles=None
    if reticle_manifest.exists():
        from bind_current_reticles import bind as bind_reticles
        reticles=bind_reticles(root)
    else:
        raise ValueError('Owned reticle extraction is required before packaging the display')
    write(out/'index/guns'/f'{slug}.json',dict(name=f'destiny2_gunpack.gun.{slug}.name',display=f'destiny2_gunpack:{slug}_display',
        data=f'destiny2_gunpack:{slug}_data',tooltip=f'destiny2_gunpack.gun.{slug}.desc',type=kind,item_type=slug,sort=5))
    result=dict(schema=1,inventory_hash=item['hash'],id=slug,runnable_base_combat=True,heat=bool(heat),
        installed=False,client_verified=False,source_reticle_binding=reticles,
        remaining=['owned audio runtime','custom material runtime','exotic gameplay' if item['tier']==6 else 'intrinsic verification','real client verification'])
    from compact_weapon_atlas import finalize_export
    compacted=finalize_export(root,out,slug)
    result['atlas_compaction']={key:compacted[key] for key in
        ('status','before_atlas','atlas','charts','packed_charts','empty_forward_charts','shared_charts','source_uv_error') if key in compacted}
    write(out/'current_package.json',result);print('CURRENT_PACKAGE',result,flush=True);return result

def material_dependencies(out,slug):
    from source_sword_visual import references
    documents=[]
    for path in [out/'current_materials.json',out/'native'/(slug+'_lens.json'),out/'textures/gun/uv'/(slug+'.dye.json')]:
        if path.exists():documents.append(read(path))
    return {r['content_sha256']:r for r in references(documents)}


def runtime_texture_files(out,documents=(),base_textures=()):
    """Select images through runtime references, retaining source bakes in place.

    Use the existing resource-location and typed-content readers. The companion
    atlas channels below are actual NativeGearRenderer/SkinApplier/LabPBR reads,
    not a filename cleanup rule. Forward/effect/reticle manifests remain roots.
    """
    from direct_package import strings
    from reticle_pack import resource_path
    from source_sword_visual import references
    out=Path(out).resolve();available={};selected={};dependencies={};pending=list(documents);seen=set()
    roots=[('destiny2_gunpack',out/'textures')]
    roots.extend((p.name,p/'textures') for p in (out/'assets').glob('*') if p.is_dir())
    for namespace,folder in roots:
        for path in folder.rglob('*'):
            if not path.is_file():continue
            logical=out/'assets'/namespace/'textures'/path.relative_to(folder)
            available[logical.resolve()]=path
    retired=[]
    for logical,path in available.items():
        ending='.opaque_fallback.json'
        if not path.name.endswith(ending):continue
        metadata=read(path)
        if not metadata.get('merged_into_main'):continue
        slug=path.name[:-len(ending)]
        expected=logical.with_name(slug+'.png')
        location=metadata.get('texture','')
        if ':textures/' in location and location.endswith('.png'):
            location=location.replace(':textures/',':',1)[:-4]
        if resource_path(out,location,'textures','.png')!=expected:
            raise ValueError('Merged source opaque metadata does not select its primary atlas: '+str(path))
        retired.append((logical.parent,slug+'_opaque_static'))
    def retired_family(path):
        return any(path.parent==folder and (path.name==stem+'.png' or
                   path.name.startswith(stem+'_') or path.name.startswith(stem+'.'))
                   for folder,stem in retired)
    for logical,path in available.items():
        # Merged snapshots retire only this exact old generated family. It may
        # survive in converted as historical output, but cannot root itself in
        # a fresh package. Current explicit references below are a conflict.
        if path.suffix.lower()!='.png' and not retired_family(logical):
            selected[logical]=path
            if path.suffix.lower()=='.json':pending.append(read(path))
    def location_path(location):
        if ':textures/' in location and location.endswith('.png'):
            location=location.replace(':textures/',':',1)[:-4]
        try:return resource_path(out,location,'textures','.png')
        except ValueError:return None
    def include(path,required=False):
        if retired_family(path):raise ValueError('Current runtime reference selects a retired source opaque atlas: '+str(path))
        source=available.get(path)
        if source is None:
            if required:raise ValueError('Runtime texture is missing from the staged output: '+str(path))
            return
        selected[path]=source
        # Renderer channels have implicit reads beyond JSON references. Native
        # dye synthesis rebuilds rawColor rather than consuming factory rawColor;
        # preserve that static companion only for the legacy synthesis path.
        stem=path.with_suffix('')
        companions=['_n','_s','_r','_m','_i','_emission','_dye_weights','_dye_base']
        profile=available.get(stem.with_suffix('.dye.json'))
        if profile is not None and read(profile).get('output_encoding')=='native_gbuffer_o0_o2_v1':
            companions.remove('_dye_base')
        for suffix in companions:
            sibling=stem.with_name(stem.name+suffix).with_suffix('.png')
            if sibling in available:selected[sibling]=available[sibling]
        # SkinApplier's legacy branch requires these source maps explicitly
        # (not material companions). Preserve them when supplied by the pack.
        for suffix in ('_gstack','_regions'):
            legacy_input=stem.with_name(stem.name+suffix).with_suffix('.png')
            if legacy_input in available:selected[legacy_input]=available[legacy_input]
    for location in base_textures:
        path=location_path(location)
        if path is None:raise ValueError('Invalid runtime base texture: '+str(location))
        include(path,required=True)
    while pending:
        document=pending.pop()
        for reference in references(document):dependencies[reference['content_sha256']]=reference
        for location in strings(document):
            if location in seen:continue
            seen.add(location);path=location_path(location)
            if path is None:continue
            if retired_family(path):raise ValueError('Current runtime reference selects a retired source opaque atlas: '+location)
            if path in available:include(path)
            elif location.startswith('destiny2_shared:'):
                digest=path.stem
                if len(digest)==64 and all(c in '0123456789abcdef' for c in digest):
                    dependencies.setdefault(digest,dict(content_sha256=digest))
            elif ':textures/' in location and location.endswith('.png'):
                # Explicit owned texture inputs may not silently resolve only
                # because an older installation happens to contain the file.
                if location.startswith('destiny2_gunpack:textures/'):
                    raise ValueError('Referenced runtime texture is missing from the staged output: '+location)
    return [(source,logical.relative_to(out.resolve())) for logical,source in sorted(selected.items())],dependencies


def plan_install(root,resources,shared=None,baseline=None):
    root=_project_path(Path(root));resources=_project_path(Path(resources));out=_project_path(root/'converted/current_runtime');item=read(_project_path(root/'api_inventory.json'));slug='weapon_'+root.name
    report=read(out/'current_package.json')
    if not report['runnable_base_combat'] or report['inventory_hash']!=item['hash']:raise ValueError('Package identity mismatch')
    sword=item['type']==18
    if sword:
        for version,digest in report['current_complete_reports'].items():
            decoded=_project_path(root/'current_complete_body'/version/'decode_report.json')
            if sha(decoded.read_bytes())!=digest or read(decoded)['failures']:raise ValueError('Complete body receipt changed')
    else:
        decoded=_project_path(root/'current_complete_motion/runtime_v2/decode_report.json');runtime=read(out/'native'/f'{slug}_runtime.json')
        if runtime['current_complete_pose']['report_sha256']!=sha(decoded.read_bytes()) or read(decoded)['failures']:raise ValueError('Complete pose receipt changed')
    assets=resources/'assets/destiny2_gunpack';data=resources/'data/destiny2_gunpack';copies=[]
    shared={} if shared is None else shared
    baseline={} if baseline is None else baseline
    def shared_value(path,default):
        if path in shared:return shared[path]
        if not path.exists():baseline[path.resolve()]=None;return copy.deepcopy(default)
        payload=path.read_bytes();baseline[path.resolve()]=sha(payload)
        return json.loads(payload.decode('utf-8-sig'))
    display_path=out/'display/guns'/f'{slug}_display.json'
    installed_display=assets/'display/guns'/f'{slug}_display.json'
    if installed_display.exists():
        installed_data=data/'data/guns'/f'{slug}_data.json'
        if not installed_data.exists():installed_data=assets/'data/guns'/f'{slug}_data.json'
        if not installed_data.exists() or read(installed_data).get('source_inventory_hash')!=item['hash']:
            raise ValueError('Installed display has no matching inventory owner: '+str(installed_display))
        display=read(display_path);previous=copy.deepcopy(display)
        refreshed_ads=(report.get('source_reticle_binding') or {}).get('status')=='source_mesh_mc_projection_adapter'
        for state,style in read(installed_display).get('crosshairs',{}).items():
            if state!='ads' or not refreshed_ads:
                display.setdefault('crosshairs',{})[state]=copy.deepcopy(style)
        # HUD programs can be bound independently after the original install.
        # Preserve those same-owner states unless this package refreshed them.
        if display!=previous:write(display_path,display)
    for folder in ('geo_models/gun','display/guns','animations','native','data/guns','index/guns','models/bedrock'):
        copies.extend((p,assets/folder/p.relative_to(out/folder)) for p in (out/folder).rglob('*') if p.is_file())
    for folder in ('data/guns','index/guns','weapon_perk_pools'):
        copies.extend((p,data/folder/p.name) for p in (out/folder).glob(slug+'*.json'))
    copies.extend((p,assets/'sounds'/p.relative_to(out/'sounds')) for p in (out/'sounds').rglob('*') if p.is_file())
    if sword:copies.extend((p,resources/'assets/destiny2mod/guardian_animations'/p.relative_to(out/'guardian_animations')) for p in (out/'guardian_animations').rglob('*.json'))
    sound_file=out/'sounds.json'
    if sound_file.exists():
        path=assets/'sounds.json';definitions=shared_value(path,{})
        definitions.update(read(sound_file));shared[path]=definitions
    for namespace in (out/'assets').glob('*'):
        if not namespace.is_dir():continue
        for path in namespace.rglob('*'):
            if not path.is_file():continue
            dest=resources/'assets'/namespace.name/path.relative_to(namespace)
            if path.relative_to(namespace).as_posix()=='sounds.json':
                definitions=shared_value(dest,{});definitions.update(read(path));shared[dest]=definitions
            elif path.relative_to(namespace).parts[0]!='textures':copies.append((path,dest))
    display=read(out/'display/guns'/f'{slug}_display.json')
    texture_copies,texture_dependencies=runtime_texture_files(out,
        [read(source) for source,_ in copies if source.suffix.lower()=='.json'],
        [display[key] for key in ('texture','slot','hud') if key in display])
    copies.extend((source,resources/relative) for source,relative in texture_copies)
    path=resources/'assets/destiny2mod/generated_weapons.json';registry=shared_value(path,[])
    entry=dict(id=slug,gun_id='destiny2_gunpack:'+slug,rarity='EXOTIC' if item['tier']==6 else 'LEGENDARY')
    if sword:entry['type']='sword'
    shared[path]=[r for r in registry if r['id']!=slug]+[entry]
    item_model=resources/'assets/destiny2mod/models/item'/f'{slug}_gun.json'
    existing_model=shared_value(item_model,{'parent':'builtin/entity'})
    if existing_model!={'parent':'builtin/entity'}:raise ValueError('Existing item model has independent edits: '+str(item_model))
    shared[item_model]=existing_model
    for locale,name in [('zh_cn',item['name']),('en_us',item['english_name'])]:
        path=assets/'lang'/f'{locale}.json';lang=shared_value(path,{})
        lang.update({f'destiny2_gunpack.gun.{slug}.name':name,f'item.destiny2mod.{slug}_gun':name,f'destiny2_gunpack.gun.{slug}.desc':item.get('flavor','')});shared[path]=lang
    previous_install=read(out/'current_install.json') if (out/'current_install.json').exists() else {}
    delivered={str(dest.resolve()) for _,dest in copies}
    stale=[row for row in previous_install.get('installed_files',[])
           if str(Path(row['path']).resolve()) not in delivered
           and Path(row['path']).resolve().is_relative_to(resources.resolve())]
    materials=out/'current_materials.json'
    from shared_textures import image_content
    deps=material_dependencies(out,slug);deps.update(texture_dependencies)
    shared_root=Path(read(materials)['shared_root']) if materials.exists() else root.parent/'_shared'
    for digest,reference in deps.items():
        if len(digest)!=64 or any(c not in '0123456789abcdef' for c in digest):raise ValueError('Invalid texture identity')
        installed=resources/'assets/destiny2_shared/textures/by_content'/(digest+'.png')
        source=shared_root/'assets/destiny2_shared/textures/by_content'/(digest+'.png')
        if installed.exists():
            if image_content(installed)[1]!=digest:raise ValueError('Installed shared texture content changed: '+str(installed))
        else:
            if image_content(source)[1]!=digest:raise ValueError('Shared texture content changed: '+str(source))
            copies.append((source,installed))
    basis_path=out/'installation_input_baseline.json'
    basis=read(basis_path) if basis_path.exists() else {}
    baseline.update(verify_owned_replacements(copies,previous_install.get('installed_files',[]),basis.get('files',[])))
    return dict(root=root,out=out,item=item,report=report,copies=copies,shared=shared,baseline=baseline,stale=stale)


@serialized_install
def install(root,resources):
    return _install_batch([root],resources)


@serialized_install
def install_batch(roots,resources):
    """One rollback owner and one merged publication for the concrete batch."""
    return _install_batch(roots,resources)


def _install_batch(roots,resources):
    roots=[_project_path(Path(root)) for root in roots]
    if not roots or len(set(roots))!=len(roots):raise ValueError('Expected unique package roots')
    resources=_project_path(Path(resources));shared={};baseline={}
    plans=[plan_install(root,resources,shared,baseline) for root in roots]
    copies=[pair for plan in plans for pair in plan['copies']]
    backup=roots[0]/'install_backups'/uuid.uuid4().hex[:12]
    backup_reservation=reserve_backup(backup)
    try:
        installed_rows=commit_resources(copies,shared,resources,backup,expected_before=baseline)
    finally:
        if backup.exists():finish_backup(backup_reservation)
    for plan in plans:
        report=plan['report']
        report.update(installed=True,backup=str(backup),installed_files=[dict(path=str(d),sha256=sha(d.read_bytes())) for _,d in plan['copies']],
            shared_files=[dict(path=row['path'],sha256=row['after']) for row in installed_rows if Path(row['path']) in shared],
            transaction=str(backup/'transaction.json'),batch_inventory_hashes=[p['item']['hash'] for p in plans],
            previous_generated_files_not_in_current_delivery=plan['stale'],previous_generated_files_deleted=False)
        write(plan['out']/'current_install.json',report);print('CURRENT_STAGED',plan['item']['hash'],len(plan['copies']),flush=True)
    return [p['report'] for p in plans]

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--install',type=Path);a=p.parse_args()
    package(a.root)
    if a.install:install(a.root,a.install)
