"""Install the user-authored Sunshot geo/animations without changing source files."""
from pathlib import Path
import json, shutil, hashlib
R=Path(__file__).resolve().parents[1]
J=R/'src/main/java/com/atlanticpho/destiny2mod'
RES=R/'src/main/resources'
SOURCE=Path('E:/命运2模型素材/sunshot')
def edit(path,old,new):
    s=path.read_text(encoding='utf-8');assert old in s,(path,old[:80]);path.write_text(s.replace(old,new),encoding='utf-8')
def write(path,value):
    path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
if __name__=='__main__':
    assets=RES/'assets/destiny2_gunpack';data=RES/'data/destiny2_gunpack'
    for source,dest in [('sunshot.geo.json','geo_models/gun/sunshot_geo.json'),('sunshot.animation.json','animations/sunshot.animation.json')]:
        p=assets/dest;p.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(SOURCE/source,p)
    # Original UVs are preserved; do not upscale the previous 1024 display atlas.
    for source,dest in [('color','sunshot'),('normal','sunshot_n'),('s','sunshot_s'),('emissive','sunshot_emissive'),('metal','sunshot_m'),('rough','sunshot_r'),('alpha','sunshot_alpha')]:
        p=assets/f'textures/gun/uv/{dest}.png';p.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(SOURCE/f'raw/sunshot_{source}.png',p)
    index={'name':'destiny2_gunpack.gun.sunshot.name','display':'destiny2_gunpack:sunshot_display','data':'destiny2_gunpack:sunshot_data','tooltip':'destiny2_gunpack.gun.sunshot.desc','type':'pistol','item_type':'sunshot','sort':3}
    gun={'element':'solar','ammo':'destiny2_gunpack:primary_ammo','ammo_amount':12,'bolt':'open_bolt','rpm':150,
         'bullet':{'life':.8,'bullet_amount':1,'damage':6,'speed':160,'gravity':0,'friction':0,'knockback':.05,'pierce':1,'tracer_count_interval':0,'extra_damage':{'head_shot_multiplier':1.6,'armor_ignore':0,'damage_adjust':[{'distance':30,'damage':6},{'distance':60,'damage':3},{'distance':'infinite','damage':3}]}},
         'reload':{'type':'magazine','feed':{'empty':2.4333,'tactical':2.4333},'cooldown':{'empty':2.4333,'tactical':2.4333}},
         'draw_time':.6333,'put_away_time':.2667,'aim_time':.25,'sprint_time':.18,'weight':2,'fire_mode':['semi'],
         'recoil':{'pitch':[{'time':0,'value':[1.3,1.5]},{'time':.1,'value':[.4,.6]},{'time':.35,'value':[0,0]}],'yaw':[{'time':0,'value':[-.25,.25]},{'time':.3,'value':[0,0]}]},
         'inaccuracy':{'stand':1,'move':2,'sneak':.7,'lie':.5,'aim':.1}}
    pool={'fixed_archetype':'destiny2mod:sunburn','fixed_traits':['destiny2mod:sun_blast'],'archetypes':['destiny2mod:sunburn'],'barrels':['destiny2mod:chambered_compensator'],'magazines':['destiny2mod:accurized_rounds'],'trait1':['destiny2mod:sun_blast'],'trait2':[],'origin':[]}
    for folder in (assets,data):
        write(folder/'index/guns/sunshot.json',index);write(folder/'data/guns/sunshot_data.json',gun);write(folder/'weapon_perk_pools/sunshot.json',pool)
    display={'model':'destiny2_gunpack:gun/sunshot_geo','texture':'destiny2_gunpack:gun/uv/sunshot','hud':'destiny2_gunpack:gun/hud/sunshot','slot':'destiny2_gunpack:gun/slot/sunshot','animation':'destiny2_gunpack:sunshot','use_default_animation':'pistol','third_person_animation':'default','show_crosshair':True,'iron_zoom':1.2,'zoom_model_fov':70,
        'transform':{'scale':{'thirdperson':[.6]*3,'ground':[.6]*3,'fixed':[1]*3}},'muzzle_flash':{'texture':'destiny2mod:flash/sunshot_muzzle','scale':.5},
        'ammo':{'tracer_color':'#FF9E55'},'sounds':{'shoot':'destiny2_gunpack:3516/3516_shoot','shoot_3p':'destiny2_gunpack:3516/3516_shoot','dry_fire':'destiny2_gunpack:3516/empty'}}
    write(assets/'display/guns/sunshot_display.json',display)
    write(RES/'assets/destiny2mod/models/item/sunshot_gun.json',{'parent':'builtin/entity'})
    perksfile=RES/'data/destiny2mod/weapon_perks.json';perks=json.loads(perksfile.read_text());existing={p['id'] for p in perks['perks']}
    for id,name,slot in [('sunburn','烈日灼烧','PERK1'),('sun_blast','烈日爆炸','PERK2')]:
        if id not in existing:perks['perks'].append({'id':id,'name':name,'slot':slot,'type':'EXOTIC','params':{}})
    if 'accurized_rounds' not in existing:
        perks['perks'].append({'id':'accurized_rounds','name':'精确弹药','slot':'PERK2','type':'UTILITY','params':{'range':.1}})
    write(perksfile,perks)
    for locale in ('zh_cn','en_us'):
        f=RES/f'assets/destiny2mod/lang/{locale}.json';lang=json.loads(f.read_text(encoding='utf-8-sig'));lang['item.destiny2mod.sunshot_gun']='烈日弹丸' if locale=='zh_cn' else 'Sunshot';write(f,lang)
        f=assets/f'lang/{locale}.json';lang=json.loads(f.read_text(encoding='utf-8-sig')) if f.exists() else {};lang['destiny2_gunpack.gun.sunshot.name']='烈日弹丸' if locale=='zh_cn' else 'Sunshot';lang['destiny2_gunpack.gun.sunshot.desc']='烈日灼烧：爆炸弹药，高亮受击目标。烈日爆炸：击杀引发烈日连锁爆炸和灼烧。' if locale=='zh_cn' else 'Sunburn: explosive rounds highlight targets. Sun Blast: kills cause Solar explosions and scorch nearby enemies.';write(f,lang)
    for element in ('kinetic','arc','solar','void','stasis','strand'):
        write(RES/f'data/destiny2mod/damage_type/gun_{element}.json',{'message_id':f'destiny2mod.gun_{element}','scaling':'when_caused_by_living_non_player','exhaustion':.1})
    path=RES/'data/minecraft/tags/damage_type/is_projectile.json';tag=json.loads(path.read_text()) if path.exists() else {'replace':False,'values':[]}
    for element in ('kinetic','arc','solar','void','stasis','strand'):
        id='destiny2mod:gun_'+element
        if id not in tag['values']:tag['values'].append(id)
    write(path,tag)
    write(R/'docs/sunshot-import-sources.json',{str(p):hashlib.sha256(p.read_bytes()).hexdigest() for p in SOURCE.rglob('*') if p.is_file()})
    print('Installed Sunshot model, animations, 2048 materials, item, gun data and server combat hooks.')
