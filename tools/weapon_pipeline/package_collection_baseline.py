"""Explicit MC base integration while outstanding native bugs are deferred.

Never modifies a complete native package or claims native action fidelity.
Uses each inventory's own geometry/images and identity. Completed current actor
packages take precedence in the batch installer.
"""
import argparse,copy,json,math,shutil,sqlite3,sys
from pathlib import Path
from PIL import Image
REPO=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(REPO/'tools'))
from source_motion import read,write
from assemble_grenade import STAT_KEYS
from weapon_capabilities import PRIMARY_TYPES,SPECIAL_PROJECTILE_TYPES,HEAVY_PROJECTILE_TYPES,BOW_TYPES,TRACE_TYPES
from artifact_store import ArtifactStore

def collection_pool(db,item):
    from perk_metadata import compile_metadata_pool
    expanded=copy.deepcopy(item)
    for socket in expanded['sockets']:
        plugs=[]
        for source in socket['plugs']:
            if isinstance(source,int):
                row=db.execute('SELECT data FROM plugs WHERE hash=?',(str(source),)).fetchone()
                if not row:raise ValueError(f"Missing plug {source} for weapon {item['hash']}")
                plug=json.loads(row[0])
                if int(plug['hash'])!=source:raise ValueError(f"Wrong plug for {source}")
                plugs.append(plug)
            else:plugs.append(source)
        socket['plugs']=plugs
    pool,missing,_=compile_metadata_pool(expanded,[])
    if missing or not pool['source_perks']:
        raise ValueError(f"Incomplete weapon pool {item['hash']} {missing}")
    return pool

def attach_mc_arms(g, sockets, units):
    """Static MC forearms. Keep the palm at this weapon's own bind-space socket."""
    bones={b['name']:b for b in g['bones']}
    for side,role,lateral,roll in [('left','support',-6,-45),('right','grip',6,36)]:
        rows=[r for r in sockets['rows'] if r.get('name')==role]
        if not rows:raise ValueError('No owned '+role)
        points=[[r['object_matrix'][k][3]*units for k in range(3)] for r in rows]
        if any(math.dist(p,q)>.25 for p in points for q in points):
            raise ValueError('Distinct '+role+' positions require a selector')
        # Near-coincident alternatives share the MC palm centre. No selection
        # of a native orientation, muzzle or alternate fire mode is implied.
        x,y,z=[sum(axis)/len(points) for axis in zip(*points)]
        name=side+'hand'
        bones[name].update(parent='root',pivot=[y,z,-x],rotation=[51,0,roll])
        # MC's vanilla arm ends 12 pixels above the functional renderer origin.
        bones[name+'_pos'].update(parent=name,pivot=[y-lateral,z-12,-x])
    return g


def hand_sockets(owner):
    from source_mounts import discover
    return discover(owner,{'source':read(owner/'source/skeleton.json')},
                    roles={'grip','support'},multi_roles={'support'})


def build(root,index):
    store=ArtifactStore();store.depend_on([root/'batch-install',root/'catalog-frozen',index.parent])
    db=sqlite3.connect((root/'catalog-frozen/catalog.sqlite3').resolve().as_uri()+'?mode=ro',uri=True)
    output=root/'batch-install/baseline';reports=[]
    for row in read(index):
        ident=row['inventory_hash'];owner=root/str(ident);slug=f'weapon_{ident}';out=output/str(ident);assets=out/'assets/destiny2_gunpack'
        item=json.loads(db.execute('SELECT data FROM weapons WHERE hash=?',(str(ident),)).fetchone()[0]);source=owner/'source';converted=owner/'converted'
        state=read(owner/'material-preparation.json') if (owner/'material-preparation.json').exists() else {}
        geo=converted/'geo_models/gun'/f'{slug}_geo.json';issues=[]
        def copyfile(src,dest):dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(src,dest)
        texture=assets/'textures/gun/uv'/f'{slug}.png'
        if geo.exists():
            geometry=read(geo)
            baked=converted/'textures/gun/uv'/f'{slug}.png'
            if state.get('state')=='prepared' and baked.exists():
                copyfile(baked,texture)
                for suffix in ('_n','_s','_emission'):
                    p=baked.with_name(slug+suffix+'.png')
                    if p.exists():copyfile(p,texture.with_name(p.name))
            else:
                copyfile(converted/'textures'/f'{slug}_albedo.png',texture)
                copyfile(converted/'textures'/f'{slug}_normal.png',texture.with_name(slug+'_n.png'))
                issues.append('Unbaked original albedo; dye/PBR and original custom materials deferred')
        else:
            # A failed auxiliary surface must not hide the usable original
            # opaque body. Keep every omitted source part in the defect list.
            catalog=read(source/'catalog.json')['items'][0];parts=[];images={}
            for entity in catalog['entities']:
                for part in read(source/'models'/f'{entity}.json'):
                    p=source/'textures'/f'{entity}_albedo.png'
                    if part['render_stage']!='GenerateGbuffer' or not p.exists():
                        issues.append(dict(entity=entity,part=part['index'],material=part['material'],deferred='material/auxiliary surface'));continue
                    images[entity]=Image.open(p).convert('RGBA');parts.append((entity,part))
            if not parts:raise ValueError('No renderable native primary geometry '+slug)
            width=max(im.width for im in images.values());height=sum(im.height for im in images.values());atlas=Image.new('RGBA',(width,height));offset={};y=0
            for entity,im in images.items():offset[entity]=y;atlas.paste(im,(0,y));y+=im.height
            texture.parent.mkdir(parents=True,exist_ok=True);atlas.save(texture)
            bones=[dict(name='root',pivot=[0,0,0])]
            for entity,p in parts:
                lookup={int(v):i for i,v in enumerate(p['vertex_indices'])};im=images[entity]
                mesh=dict(positions=[[v[1]*38,v[2]*38,-v[0]*38] for v in p['positions']],normals=[[v[1],v[2],-v[0]] for v in p['normals']],
                    uvs=[[u*im.width/width,1-(offset[entity]+(1-v)*im.height)/height] for u,v in p['uv']],normalized_uvs=True,
                    polys=[[[lookup[int(i)]]*3 for i in t] for t in p['triangles']])
                bones.append(dict(name=f'mesh_{entity.lower()}_{p["index"]}',parent='root',pivot=[0,0,0],poly_mesh=mesh))
            geometry={'format_version':'1.12.0','minecraft:geometry':[dict(description=dict(identifier='geometry.'+slug,texture_width=width,texture_height=height,visible_bounds_width=4,visible_bounds_height=4,visible_bounds_offset=[0,0,0]),bones=bones)]}
            issues.append('Bind-pose native mesh, authored skin/part animation pending')
        g=geometry['minecraft:geometry'][0];points=[v for b in g['bones'] if b.get('poly_mesh') for v in b['poly_mesh']['positions']]
        lo=[min(p[k] for p in points)for k in range(3)];hi=[max(p[k]for p in points)for k in range(3)];center=[(a+b)/2 for a,b in zip(lo,hi)]
        mounts=dict(idle_view=[center[0]+4,center[1]+3,hi[2]+9],iron_view=[center[0],hi[1]+.5,hi[2]+7],lefthand=[0,0,0],righthand=[0,0,0],lefthand_pos=[0,0,0],righthand_pos=[0,0,0],muzzle_pos=[center[0],center[1],lo[2]],fixed=center,ground=[center[0],lo[1],center[2]],thirdperson_hand=[0,0,0])
        names={b['name']for b in g['bones']}
        g['bones'].extend(dict(name=n,pivot=p,parent='root')for n,p in mounts.items()if n not in names)
        if item['type']!=18:attach_mc_arms(g,hand_sockets(owner),38)
        write(assets/'geo_models/gun'/f'{slug}_geo.json',geometry)
        for suffix,color in [('_n',(128,128,255,255)),('_s',(190,0,0,255))]:
            dest=texture.with_name(slug+suffix+'.png')
            if not dest.exists():Image.new('RGBA',(1,1),color).save(dest)
        # Official source icon from the already exported item; no network.
        delivery=read(Path(row['delivery'])) if 'delivery'in row else {}
        icon=next(r['mips']['levels'][0]['file'] for r in delivery['icon_layers'] if r['layer']['role']=='IconPrimaryContainer')
        copyfile(Path(icon),assets/'textures/gun/slot'/f'{slug}.png')
        stats={STAT_KEYS[s['hash']]:s['value']for s in item['stats']if s['hash']in STAT_KEYS}
        kind,mode=(PRIMARY_TYPES|SPECIAL_PROJECTILE_TYPES|HEAVY_PROJECTILE_TYPES|BOW_TYPES|TRACE_TYPES|{23:('grenade_launcher','semi'),18:('sword','semi'),22:('linear_fusion_rifle','semi')})[item['type']]
        raw={s['hash']:s['value']for s in item['stats']};rpm=stats.get('rpm',0)
        if rpm<=0:
            duration=raw.get(447667954)or raw.get(2961396640)
            rpm=60000/duration if duration and duration>0 else 60
        magazine=1 if kind in ('bow','sword')else max(1,stats.get('magazine',1))
        data=dict(element={1:'kinetic',2:'arc',3:'solar',4:'void',6:'stasis',7:'strand'}[item['element']],ammo='destiny2_gunpack:'+{1:'primary_ammo',2:'special_ammo',3:'heavy_ammo'}[item['ammo']],ammo_amount=magazine,ammo_profile=kind,bolt='open_bolt',rpm=rpm,
            bullet=dict(life=3,bullet_amount=1,damage=900/rpm,speed=160,gravity=0,friction=0,knockback=.05,pierce=1,tracer_count_interval=0,extra_damage=dict(head_shot_multiplier=1.6,armor_ignore=0)),
            reload=dict(type='magazine',feed=dict(empty=2,tactical=2),cooldown=dict(empty=2,tactical=2)),draw_time=.35,put_away_time=.25,sprint_time=.2,aim_time=.25,weight=3,fire_mode=[mode],recoil=dict(pitch=[],yaw=[]),inaccuracy=dict(stand=0,move=0,sneak=0,lie=0,aim=0),source_stats=stats,source_inventory_hash=ident,source_equipment_bucket=item['bucket_hash'],mc_collection_baseline=True)
        if kind in ('grenade_launcher','rocket_launcher'):
            data['bullet'].update(speed=40,life=5,explosion=dict(explode=True,radius=3.5,damage=20,knockback=True,delay=0,destroy_block=False))
        if kind=='bow':data['charge_trigger']=dict(schema=1,duration_ms=raw[447667954],repeat=False,fire_on_release=True)
        if kind=='fusion_rifle':data['charge_trigger']=dict(schema=1,duration_ms=raw.get(2961396640,1000),repeat=True,fire_on_release=False)
        if kind=='linear_fusion_rifle':
            data['charge_trigger']=dict(schema=1,duration_ms=raw[2961396640],repeat=False,fire_on_release=False)
            # 80CF1974 / C37BDE03 columns 0 and 3. Inter-bolt interval follows the MC three-shot adapter.
            if slug=='weapon_1501688142':
                data['timed_volley']=dict(schema=1,projectile_count=3,interval_ms=1000/15)
        if kind=='sword':issues.append('Sword attack/guard profile not yet bound; item/model registration only')
        display=dict(model=f'destiny2_gunpack:gun/{slug}_geo',texture=f'destiny2_gunpack:gun/uv/{slug}',slot=f'destiny2_gunpack:gun/slot/{slug}',hud=f'destiny2_gunpack:gun/slot/{slug}',animation='tacz:rifle_default',use_default_animation='rifle',show_crosshair=True,iron_zoom=1.2,transform=dict(scale=dict(thirdperson=[16/38]*3,ground=[16/38]*3,fixed=[.8]*3)),sounds={})
        write(assets/'display/guns'/f'{slug}_display.json',display)
        write(out/'data/destiny2_gunpack/weapon_perk_pools'/f'{slug}.json',collection_pool(db,item))
        for domain in ['assets','data']:
            base=out/domain/'destiny2_gunpack'
            write(base/'data/guns'/f'{slug}_data.json',data)
            write(base/'index/guns'/f'{slug}.json',dict(name=f'destiny2_gunpack.gun.{slug}.name',display=f'destiny2_gunpack:{slug}_display',data=f'destiny2_gunpack:{slug}_data',tooltip=f'destiny2_gunpack.gun.{slug}.desc',type=kind,item_type=slug,sort=item['type']))
        write(out/'assets/destiny2mod/models/item'/f'{slug}_gun.json',dict(parent='builtin/entity'))
        reports.append(dict(inventory_hash=ident,id=slug,name=item['name'],english_name=item['english_name'],rarity='EXOTIC'if item['tier']==6 else'LEGENDARY',type=kind,resources=str(out),mode='MC_baseline',remaining=issues+['Native action selection, audio, special mechanics and mount/visual calibration deferred; existing MC default actor/timings are explicitly used']))
        print('BASELINE_STAGED',ident,flush=True)
    write(root/'batch-install/weapon-baseline-index.json',reports)

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('index',type=Path);a=p.parse_args();build(a.root,a.index)
