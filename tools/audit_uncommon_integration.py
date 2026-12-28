"""Audit every green API weapon against the exact deployable MOD artifact."""
import argparse
import hashlib
import io
import json
import math
import re
from pathlib import Path
import sqlite3
import zipfile
from PIL import Image


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--jar',type=Path,required=True)
    parser.add_argument('--previous-jar',type=Path,required=True)
    parser.add_argument('--catalog',type=Path,required=True)
    parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--updated-weapons',type=int,nargs='*',default=[],
                        help='Explicit existing weapon resources allowed to change after source reconversion')
    args=parser.parse_args()
    updated={f'weapon_{ident}' for ident in args.updated_weapons}
    def is_updated(name):
        return any(re.search(r'(?:^|[./])'+re.escape(slug)+r'(?:[._/]|$)',name) for slug in updated)
    with sqlite3.connect(args.catalog.resolve().as_uri()+'?mode=ro',uri=True) as db:
        catalog=[dict(hash=int(h),name=n,type=t) for h,n,t in db.execute('SELECT hash,name,type FROM weapons WHERE tier=3 ORDER BY type,hash')]
    with zipfile.ZipFile(args.previous_jar) as previous:
        old=set(previous.namelist())
        preserved={name:hashlib.sha256(previous.read(name)).hexdigest() for name in old
                   if name.startswith(('assets/destiny2_gunpack/','data/destiny2_gunpack/','com/atlanticpho/destiny2mod/perk/'))}
        merged={name:json.loads(previous.read(name)) for name in (
            'assets/destiny2_gunpack/lang/en_us.json','assets/destiny2_gunpack/lang/zh_cn.json',
            'assets/destiny2_gunpack/sounds.json','assets/destiny2mod/generated_weapons.json') if name in old}
        for slug in updated:
            assert f'data/destiny2_gunpack/index/guns/{slug}.json' in old,('Update is not an existing weapon',slug)
    rows=[]
    with zipfile.ZipFile(args.jar) as artifact:
        names=set(artifact.namelist())
        doc=lambda p:json.loads(artifact.read(p))
        registry={r['id']:r for r in doc('assets/destiny2mod/generated_weapons.json')}
        for row in catalog:
            slug=f"weapon_{row['hash']}";index=f'data/destiny2_gunpack/index/guns/{slug}.json'
            if index not in names:
                reason='No installed artifact; use this weapon conversion report for the current blocker'
                rows.append(dict(row,installed=False,reason=reason));continue
            assert slug in registry and registry[slug]['rarity']=='UNCOMMON',slug
            assert doc(index)==doc('assets/'+index[5:]),slug
            index_data=doc(index);data_name=index_data['data'].split(':')[1]
            data_path=f'data/destiny2_gunpack/data/guns/{data_name}.json'
            data=doc(data_path);assert data==doc('assets/'+data_path[5:]),slug
            if index_data['type']!='trace_rifle':
                speed=data.get('bullet',{}).get('speed',5.0)
                assert isinstance(speed,(int,float)) and math.isfinite(speed) and speed>0,(slug,'projectile speed',speed)
            assert data['source_inventory_hash']==row['hash'],slug
            for suffix in ('.png','_n.png','_s.png'):
                path=f'assets/destiny2_gunpack/textures/gun/uv/{slug}{suffix}'
                with Image.open(io.BytesIO(artifact.read(path))) as image:
                    assert max(image.size)<=2048,(slug,image.size)
            runtime=doc(f'assets/destiny2_gunpack/native/{slug}_runtime.json')
            clips=doc(f'assets/destiny2_gunpack/animations/{slug}.animation.json')['animations']
            assert all(c in clips for c in runtime['required_clips']),slug
            reload_aliases=({'reload_intro','reload_loop'} if runtime.get('segmented_reload') else {'reload_empty','reload_tactical'})
            assert {'shoot','run',*reload_aliases}<=clips.keys(),slug
            if runtime.get('segmented_reload'):
                assert data.get('segmented_reload')==runtime['segmented_reload'],slug
            pool=f'data/destiny2_gunpack/weapon_perk_pools/{slug}.json'
            assert pool in names,slug
            audio=doc(f'assets/destiny2_gunpack/native/{slug}_audio_runtime.json')
            assert audio['weapon_audio_ready'] and audio['local_shot'] and audio['remote_shot'],slug
            if row['type']==13:
                assert data['fire_mode']==['burst'] and data['burst_data']['count']>1,slug
                assert 'burst_data' in data['source_gameplay']['installed_fields'],slug
            rows.append(dict(row,installed=True,new=index not in old,item_id=f'destiny2mod:{slug}_gun',rpm=data['rpm'],magazine=data['ammo_amount'],
                fire_mode=data['fire_mode'],source_clips=len(runtime['required_clips']),
                burst_data=data.get('burst_data'),
                source_stat_curves=bool(data.get('source_perk_stats')),remote_reload_complete=audio.get('remote_reload_complete',True),
                audio_mixer_complete=audio.get('source_mixer_complete',False)))
        for name in ('SharedPerkEffects','PerkBallistics','NativePerkStats','SourceReloadTiming'):
            assert f'com/atlanticpho/destiny2mod/perk/{name}.class' in names,name
        # Preserve the explicit Business Time range decision and spin-up data.
        sweet=doc('data/destiny2_gunpack/data/guns/sweetbusiness_data.json')
        assert sweet['rpm']==900 and sweet['spin_up']==dict(time=1.38,base_rpm=360)
        changed=[]
        for name,digest in preserved.items():
            assert name in names,('Removed existing resource',name)
            if hashlib.sha256(artifact.read(name)).hexdigest()!=digest:
                changed.append(name)
                assert name in merged or is_updated(name),('Changed unrelated weapon/perk resource',name)
        for name,value in merged.items():
            current=doc(name)
            if isinstance(value,list):
                by_id={row['id']:row for row in current}
                assert all(row['id'] in by_id and (is_updated(row['id']) or by_id[row['id']]==row) for row in value),name
            else:assert all(key in current and (is_updated(key) or current[key]==entry) for key,entry in value.items()),name
    result=dict(jar=str(args.jar.resolve()),sha256=hashlib.sha256(args.jar.read_bytes()).hexdigest(),bytes=args.jar.stat().st_size,
        catalog_total=len(rows),installed=sum(r['installed'] for r in rows),new=sum(r.get('new',False) for r in rows),
        missing=sum(not r['installed'] for r in rows),weapons=rows,client_visual_test=False,
        preservation=dict(checked_existing_files=len(preserved),changed_merge_files=[n for n in changed if n in merged],
            updated_weapons=sorted(updated),updated_weapon_files=[n for n in changed if n not in merged],
            unrelated_weapon_resources_and_perks_preserved=True,
            existing_weapon_resources_and_perks_preserved=not updated))
    args.out.parent.mkdir(parents=True,exist_ok=True)
    args.out.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps({k:v for k,v in result.items() if k!='weapons'},ensure_ascii=False))


if __name__=='__main__':main()
