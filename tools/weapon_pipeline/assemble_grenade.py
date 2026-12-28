"""Package a structurally verified grenade without weapon-name branches or authored motion.

The package distinguishes runnable MC base combat from complete Destiny parity.
Unsupported original perks/audio/shaders remain explicit in its report.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
import shutil
from pathlib import Path
from managed_research import reserve_backup,finish_backup,snapshot_copy
from grenade_family import classify, policy
from native_family import match, verify

def read(p,default=None):
    return json.loads(_project_path(Path(p)).read_text(encoding='utf-8-sig')) if _project_path(Path(p)).exists() else default
def write(p,x):
    p=_project_path(Path(p));p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(x,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')

STAT_KEYS={4284893193:'rpm',3614673599:'blast_radius',2523465841:'velocity',155624089:'stability',
           3871231066:'magazine',4188031367:'reload',943549884:'handling',1345609583:'aim_assistance',
           2715839340:'recoil_direction',2714457168:'airborne_effectiveness',3555269338:'zoom'}

def assemble(root,slug,item,repo):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(root,slug,_project_path(Path(repo)/'src/main/resources'),'Legacy grenade assembly')
    import numpy as np
    family=classify(item);out=_project_path(root/'converted')
    if not family['gameplay_adapter']:raise ValueError('未实现的榴弹玩法：'+family['label'])
    profile=match(_project_path(root/'source'))
    if not profile or profile['id']!='gl02_native':raise ValueError('缺少经过验证的机构挂点规则；不复用另一把枪的骨骼')
    verify(root)
    runtime=read(out/'native_runtime_report.json',{})
    if not runtime.get('source_bytes_verified'):raise ValueError('原始动画选择资源尚未验证')
    material=read(out/'material_report.json',{})
    if not material.get('complete') or material.get('custom_surfaces'):raise ValueError('材质包含尚未转换的特殊表面')
    audio=read(out/'native_audio_report.json',{})
    if not audio.get('weapon_audio_ready'):raise ValueError('本武器发射/装填声音未绑定')
    source_item=read(_project_path(root/'source/catalog.json'))['items'][0]
    if source_item['inventory_hash']!=item['hash']:raise ValueError('API 与提取资源的武器 hash 不一致')
    geo_path=out/'geo_models/gun'/f'{slug}_geo.json';geo=read(geo_path);geometry=geo['minecraft:geometry'][0];bones=geometry['bones']
    rig=read(out/'rig.json');names={b['name']:b for b in bones}
    # GL02 binds the loading round to bone 2 and the barrel to bone 1.
    # These indices are valid only after full skeleton/pattern fingerprint matching above.
    round_parent=rig['bone_names']['2'];barrel=rig['bone_names']['1']
    rounds=[b for b in bones if b.get('parent')==round_parent and b.get('poly_mesh')]
    if not rounds:raise ValueError('原始装填弹体 mesh 未找到')
    gun_points=np.array([p for b in bones if b.get('poly_mesh') and b not in rounds for p in b['poly_mesh']['positions']])
    minimum=gun_points.min(axis=0);maximum=gun_points.max(axis=0);center=(minimum+maximum)/2
    scale=rig['units_per_metre'];source_barrel=rig['source'][1]
    muzzle=np.array([source_barrel['position'][1]*scale,source_barrel['position'][2]*scale,minimum[2]])
    idle=names['idle_view']
    # The shared ADS clip is rebased around its holding pose; placement belongs to
    # iron_view. Pick the uppermost compact barrel attachment as a geometric sight
    # candidate. This is a MC placement heuristic, NOT decoded D2 optical metadata.
    sight_candidates=[]
    for b in bones:
        if b.get('parent')!=barrel or not b.get('poly_mesh'):continue
        pts=np.array(b['poly_mesh']['positions']);lo=pts.min(axis=0);hi=pts.max(axis=0)
        if hi[0]-lo[0]<4 and hi[2]-lo[2]<8 and lo[1]>muzzle[1]:sight_candidates.append((float(hi[1]),b,lo,hi))
    if not sight_candidates:raise ValueError('无法从本武器几何识别独立瞄具；需要光学适配规则')
    _,sight,sight_min,sight_max=max(sight_candidates,key=lambda x:x[0]);sight_center=(sight_min+sight_max)/2
    eye=np.array([sight_center[0],sight_center[1],idle['pivot'][2]-4])
    mounts={
        'iron_view':dict(parent='view',pivot=eye.tolist(),rotation=[0,0,0]),
        'positioning':dict(pivot=[0,0,0]),
        'fixed':dict(parent='positioning',pivot=center.tolist(),rotation=[0,90,0]),
        'ground':dict(parent='positioning',pivot=[center[0],minimum[1],center[2]]),
        'thirdperson_hand':dict(parent='positioning',pivot=[0,0,0]),
        'muzzle_flash':dict(parent=barrel,pivot=muzzle.tolist()),
        'muzzle_pos':dict(parent=barrel,pivot=muzzle.tolist()),
    }
    for name,data in mounts.items():
        if name in names:names[name].update(data)
        else:bones.append(dict(name=name,**data))
    write(geo_path,geo)
    # Patch generated mount groups only; retain all original animation/sound keys.
    bbpath=out/f'{slug}_native.bbmodel'
    if bbpath.exists():
        import uuid
        bb=read(bbpath);groups={}
        def collect(rows):
            for group in rows:
                if isinstance(group,dict):groups[group['name']]=group;collect(group.get('children',[]))
        collect(bb['outliner'])
        for name,mount in mounts.items():
            position=mount['pivot'];rotation=mount.get('rotation',[0,0,0])
            if name not in groups:
                group=dict(name=name,uuid=str(uuid.uuid5(uuid.NAMESPACE_URL,'destiny2/'+slug+'/'+name)),children=[],export=True,visibility=True,isOpen=False)
                (groups[mount['parent']]['children'] if mount.get('parent') else bb['outliner']).append(group);groups[name]=group
            groups[name].update(origin=[-position[0],position[1],position[2]],rotation=[-rotation[0],-rotation[1],rotation[2]])
        write(bbpath,bb)
    # Projectiles are the actual model's original round meshes, never MountainTop geometry.
    meshes=copy.deepcopy(rounds);points=np.array([p for b in meshes for p in b['poly_mesh']['positions']]);origin=(points.min(axis=0)+points.max(axis=0))/2
    for b in meshes:
        b.pop('parent',None);b['pivot']=[0,0,0]
        b['poly_mesh']['positions']=(np.array(b['poly_mesh']['positions'])-origin).round(6).tolist()
    write(out/'models/bedrock'/f'{slug}_grenade.json',{'format_version':geo['format_version'],'minecraft:geometry':[
        dict(description=dict(geometry['description'],identifier='geometry.'+slug+'_grenade',visible_bounds_width=1,visible_bounds_height=1),bones=meshes)]})
    fragment=read(out/'native'/f'{slug}_display_fragment.json')
    import urllib.request
    icon_path=out/'textures/gun/slot'/f'{slug}.png'
    if not icon_path.exists():
        if not item.get('icon','').startswith('/common/'):raise ValueError('API 武器图标路径无效')
        icon_path.parent.mkdir(parents=True,exist_ok=True)
        with urllib.request.urlopen('https://www.bungie.net'+item['icon'],timeout=45) as response:raw=response.read()
        import io
        from PIL import Image
        with Image.open(io.BytesIO(raw)) as icon:
            if icon.width>1024 or icon.height>1024:raise ValueError('Unexpected API icon dimensions')
            icon.convert('RGBA').save(icon_path)
    display=dict(model=f'destiny2_gunpack:gun/{slug}_geo',texture=f'destiny2_gunpack:gun/uv/{slug}',show_crosshair=True,
                 slot=f'destiny2_gunpack:gun/slot/{slug}',hud=f'destiny2_gunpack:gun/slot/{slug}',
                 iron_zoom=1.2,zoom_model_fov=70,transform=dict(scale=dict(thirdperson=[.6]*3,ground=[.6]*3,fixed=[1]*3)),**fragment)
    display.setdefault('crosshairs',{}).setdefault('ads',dict(hide=True))
    from source_camera import build as camera_build, apply as camera_apply
    camera_apply(display,camera_build(root,slug,out))
    write(out/'display/guns'/f'{slug}_display.json',display)
    animations=read(out/'animations'/f'{slug}.animation.json')['animations']
    reload=animations['reload_empty']['animation_length']
    stats={STAT_KEYS[s['hash']]:s['value'] for s in item['stats'] if s['hash'] in STAT_KEYS}
    grenade=policy(family['family'])
    audio_runtime=read(out/'native'/f'{slug}_audio_runtime.json',{})
    projectile_audio=audio_runtime.get('projectile',{})
    if projectile_audio.get('ready'):
        grenade.update(flight_sound=projectile_audio['flight_sound'],impact_sounds=projectile_audio['impact_sounds'])
    # Neutral source muzzle -> camera frame. FP uses fresh animated capture; server fallback uses this measurement.
    from muzzle_anchors import neutral_profile
    muzzle_profile=neutral_profile(rig,muzzle,eye)
    grenade.update(muzzle_hip=muzzle_profile['hip'],muzzle_ads=muzzle_profile['ads'])
    # Explicit MC balancing, API investment values retained separately (not damage constants).
    heavy=item['ammo']==3;micro=family['family']=='micro_missile';count=grenade['projectiles']
    data=dict(element={1:'kinetic',2:'arc',3:'solar',4:'void',6:'stasis',7:'strand'}[item['element']],
        ammo='destiny2_gunpack:'+{1:'primary_ammo',2:'special_ammo',3:'heavy_ammo'}[item['ammo']],
        ammo_amount=stats['magazine'],ammo_profile='grenade_launcher',reserve_ammo=24 if heavy else 20,ammo_per_pickup=5 if heavy else 4,
        bolt='open_bolt',rpm=stats['rpm'],grenade=grenade,native_camera_relative=True,
        projectile_muzzle=muzzle_profile,
        native_fire_recovery_ticks=round(animations['shoot']['animation_length']*20),
        bullet=dict(life=4,bullet_amount=count,damage=(10 if heavy else 8)/count,speed=60 if micro else 35,
            gravity=grenade['gravity'],friction=0,knockback=0,pierce=1,tracer_count_interval=0,
            explosion=dict(explode=True,radius=3.5,damage=(20 if heavy else 16)/count,knockback=True,delay=0,destroy_block=False),
            extra_damage=dict(head_shot_multiplier=1,armor_ignore=0)),
        reload=dict(type='magazine',feed=dict(empty=reload,tactical=reload),cooldown=dict(empty=reload,tactical=reload)),
        draw_time=.97,put_away_time=.2,aim_time=.25,sprint_time=.18,weight=3,fire_mode=['semi'],
        recoil=dict(pitch=[dict(time=0,value=[2,2.5]),dict(time=.3,value=[0,0])],yaw=[dict(time=0,value=[-.2,.2]),dict(time=.3,value=[0,0])]),
        inaccuracy=dict(stand=0,move=0,sneak=0,lie=0,aim=0),source_stats=stats,source_inventory_hash=item['hash'],source_equipment_bucket=item['bucket_hash'])
    write(out/'data/guns'/f'{slug}_data.json',data)
    write(out/'index/guns'/f'{slug}.json',dict(name=f'destiny2_gunpack.gun.{slug}.name',display=f'destiny2_gunpack:{slug}_display',
        data=f'destiny2_gunpack:{slug}_data',tooltip=f'destiny2_gunpack.gun.{slug}.desc',type='grenade_launcher',item_type=slug,sort=5))
    from perk_pools import compile_pool,report_scope
    from perk_metadata import build as build_perk_metadata,shared_root
    pool,missing,socket_bindings=build_perk_metadata(root,out,item,read(_project_path(repo/'src/main/resources/data/destiny2mod/weapon_perks.json'))['perks'],shared_root(root))
    write(out/'weapon_perk_pools'/f'{slug}.json',pool)
    write(out/'native'/f'{slug}_inventory.json',item)
    report=dict(schema=1,id=slug,inventory_hash=item['hash'],family=family,runnable_base_combat=True,complete_conversion=False,
        projectile_audio_ready=projectile_audio.get('ready',False),collision_radius=grenade['collision_radius'],
        missing_perks=missing,**report_scope(missing),source_socket_bindings=socket_bindings,remaining=(['original perk metadata registration and socket pool binding'] if missing else [])+['source RTPC/DSP and original projectile VFX dispatch',
            'in-game optical and multiplayer acceptance'],source_round_bones=[b['name'] for b in rounds],
        optics=dict(method='uppermost compact barrel-attached mesh bounds; MC heuristic, not decoded source optics',
                    sight_mesh=sight['name'],eye=eye.tolist(),visual_acceptance=False),
        mc_balance='explicit adapter policy, not decoded Destiny constants')
    write(out/'grenade_package.json',report)
    return report

def install(root,slug,item,resources,converted_directory=None,report_filename='grenade_package.json'):
    # The source package reuses file staging, but not legacy regeneration.
    if report_filename=='grenade_package.json':
        from source_export_guards import require_legacy_export_safe
        require_legacy_export_safe(root,slug,resources,'Legacy grenade install')
    else:
        from source_export_guards import require_current_pose_decoder
        require_current_pose_decoder()
    out=_project_path(Path(converted_directory)) if converted_directory else _project_path(root/'converted');report=read(out/report_filename)
    if not report or not report.get('runnable_base_combat') or report['inventory_hash']!=item['hash'] or report['id']!=slug:
        raise ValueError('Missing validated grenade package')
    icons=read(out/'native'/f'{slug}_perk_icons.json',{})
    if icons:
        from shared_textures import install_references
        from perk_metadata import shared_root
        install_references(icons['references'],icons.get('shared_root',shared_root(root)),resources)
    assets=resources/'assets/destiny2_gunpack';data=resources/'data/destiny2_gunpack'
    # Compute file set first. Back up overwritten files, not entire multi-GB gun packs.
    copies=[]
    runtime=read(out/'native'/f'{slug}_runtime.json',{})
    from source_progressive_control_runtime import resource_copies
    copies+=resource_copies(runtime,out,assets)
    for folder in ('geo_models/gun','display/guns','animations','native','native_material_firing','textures/gun/uv','textures/gun/slot','models/bedrock','data/guns','index/guns'):
        for src in (out/folder).glob(slug+'*'):
            if folder=='textures/gun/uv' and (src.name.startswith(slug+'_baked_') or src.name==slug+'_base_normal.png'):
                continue  # Bake intermediates stay in the run, outside the shipped runtime assets.
            if src.is_file():copies.append((src,assets/folder/src.name))
    for folder in ('data/guns','index/guns','weapon_perk_pools'):
        for src in (out/folder).glob(slug+'*.json'):copies.append((src,data/folder/src.name))
    for src in (out/'sounds'/slug).glob('*.ogg'):copies.append((src,assets/'sounds'/slug/src.name))
    shared={}
    sounds=read(assets/'sounds.json',{});sounds.update({k:v for k,v in read(out/'sounds.json',{}).items() if k.startswith(slug+'.')});shared[assets/'sounds.json']=sounds
    registry_path=resources/'assets/destiny2mod/generated_weapons.json';registry=read(registry_path,[])
    registry=[r for r in registry if r['id']!=slug]+[dict(id=slug,gun_id='destiny2_gunpack:'+slug,
        rarity={2:'COMMON',3:'UNCOMMON',4:'RARE',5:'LEGENDARY',6:'EXOTIC'}[item['tier']])]
    shared[registry_path]=registry
    shared[resources/'assets/destiny2mod/models/item'/f'{slug}_gun.json']={'parent':'builtin/entity'}
    for locale,name in [('zh_cn',item['name']),('en_us',item['english_name'])]:
        path=assets/'lang'/f'{locale}.json';lang=read(path,{})
        lang.update({f'destiny2_gunpack.gun.{slug}.name':name,f'item.destiny2mod.{slug}_gun':name,f'destiny2_gunpack.gun.{slug}.desc':item.get('flavor','')});shared[path]=lang
    import uuid
    backup=_project_path(root/'install_backups'/uuid.uuid4().hex[:12]);manifest=[]
    backup_reservation=reserve_backup(backup)
    for dest in [d for _,d in copies]+list(shared):
        rel=dest.relative_to(resources);manifest.append(dict(path=str(rel),existed=dest.exists()))
        if dest.exists():
            target=backup/rel;target.parent.mkdir(parents=True,exist_ok=True);snapshot_copy(dest,target)
    write(backup/'manifest.json',manifest)
    finish_backup(backup_reservation)
    for src,dest in copies:dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(src,dest)
    for dest,value in shared.items():write(dest,value)
    return dict(installed=True,base_combat_only=True,files=len(copies)+len(shared),backup=str(backup),remaining=report['remaining'])

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--weapon',required=True);p.add_argument('--inventory',type=Path,required=True)
    p.add_argument('--repo',type=Path,default=_project_path(Path(__file__)).resolve().parents[2]);p.add_argument('--install',action='store_true')
    a=p.parse_args();item=read(a.inventory)
    result=install(a.root,a.weapon,item,a.repo/'src/main/resources') if a.install else assemble(a.root,a.weapon,item,a.repo)
    print(json.dumps(result,ensure_ascii=False))
