"""Classify every GL by API intrinsic hash; never infer a rig or exotic behavior from its name."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import json
import sqlite3
from pathlib import Path

# Bungie intrinsic item IDs. Physics are explicitly Minecraft adapter policies.
FRAMES = {
    474269988: ('breach', '轻质后膛', True),
    3758615625: ('micro_missile', '微型导弹', True),
    1759472859: ('double_fire', '双重火力', True),
    2353477480: ('drum', '快速开火弹鼓', True),
    1294026524: ('drum', '适配弹鼓', True),
    4130495068: ('drum', '高能弹鼓', True),
    1395789926: ('wave', '波形', False),
    2571259936: ('heavy_wave', '压缩波形', False),
    385138649: ('area_denial', '区域封锁', False),
    3063320916: ('witherhoard', '异域持续伤害', False),
    1315870387: ('salvations_grip', '异域冰影蓄力', True),
    2733244971: ('dead_messenger', '异域三路波形', False),
    1174163613: ('parasite', '异域蠕虫', False),
    425960662: ('fighting_lion', '异域白弹后膛', False),
    2977709078: ('prospector', '异域粘附引爆', False),
    3913463509: ('colony', '异域追踪虫群', False),
    389268985: ('anarchy', '异域电弧连接', False),
    3183537623: ('ex_diris', '异域飞蛾', False),
    470163129: ('alethonym', '异域弹药生成', False),
}

def classify(item):
    if item.get('type') != 23:
        raise ValueError('此流程只接受 API itemSubType=23 的榴弹武器')
    # Locate an intrinsic slot, do not assume socket index zero for future definitions.
    candidates=[(s,p) for s in item.get('sockets',[]) for p in s.get('plugs',[])
                if isinstance(p,dict) and p.get('hash')==s.get('initial') and p.get('category')=='intrinsics']
    if len(candidates)!=1:
        return dict(family='unknown',label='无法唯一识别原始框架',intrinsic=None,gameplay_adapter=False)
    _,plug=candidates[0]
    family,label,ready=FRAMES.get(plug['hash'],('unknown','未登记框架',False))
    return dict(family=family,label=label,intrinsic=plug['hash'],gameplay_adapter=ready,
                evidence='Bungie Manifest initial intrinsic plug hash',
                motion_adapter='Weapon-owned player selectors and rig compile to the shared MC scheduler; projectile ownership is validated separately')

def policy(family):
    if family not in ('breach','micro_missile','double_fire','drum','salvations_grip'):
        raise ValueError('No implemented grenade gameplay adapter: '+family)
    micro=family=='micro_missile';breach=family in ('breach','double_fire')
    return dict(collision_radius=.3,mode='bounce' if breach else 'impact',gravity=0 if micro else .04,
                drag=1 if micro else .99,restitution=.65,remote_release=breach,arming_ticks=10,
                self_damage_scale=.1 if micro else 1,self_knockback=1.2 if micro else .35,
                player_direct_scale=.6 if micro else 1,projectiles=2 if family=='double_fire' else 1,
                spread_degrees=3 if family=='double_fire' else 0,flight_sound='',impact_sounds=[])

def audit(catalog):
    rows=[]
    with catalog.connect() as db:
        hashes=[r[0] for r in db.execute('SELECT hash FROM weapons WHERE type=23 ORDER BY hash')]
    for h in hashes:
        item=catalog.get(h);rows.append(dict(hash=item['hash'],name=item['name'],**classify(item)))
    return dict(total=len(rows),families=dict(collections.Counter(r['family'] for r in rows)),
                gameplay_policy_candidates=sum(r['gameplay_adapter'] for r in rows),
                full_conversion_verified=False,weapons=rows,
                note='Gameplay coverage is not animation/material/perk coverage; each weapon must pass source validation')

if __name__=='__main__':
    import sys
    sys.path.insert(0,str(_project_path(Path(__file__)).resolve().parents[2]))
    from tools.weapon_workbench.catalog import Catalog,write
    p=argparse.ArgumentParser();p.add_argument('--repo',type=Path,default=_project_path(Path(__file__)).resolve().parents[2]);p.add_argument('--state',type=Path);p.add_argument('--out',type=Path,required=True)
    a=p.parse_args();result=audit(Catalog(a.repo,a.state or _project_path(a.repo/'build/weapon-workbench-v04')));write(a.out,result)
    print(json.dumps({k:v for k,v in result.items() if k!='weapons'},ensure_ascii=False))
