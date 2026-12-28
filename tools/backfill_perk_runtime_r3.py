"""Backfill original per-weapon curves without re-exporting models or animations."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,sys
from pathlib import Path
root=_project_path(Path(__file__)).resolve().parents[1]
sys.path.insert(0,str(_project_path(root/'tools/weapon_pipeline')))
from source_perk_stats import compile_stats
from source_reload_timing import compile_timing
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def write(p,d):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
resources=_project_path(root/'src/main/resources')
research=read(_project_path(root/'build/perk-research-20261004/findings.json'))
research['implementation_approved']=True
research['approval']='User: integrate confirmed values; resolve conflicts in favor of players; Business Time range +20%.'
research['decisions']={'business_time_range':.2,'business_time_full_spin_interval':.4,'firefly_radius':7.5,'full_choke_spread':.95,'high_caliber_pvp_flinch':1.1,'enhanced_alloy_empty':.75,'ricochet_mc_adapter':'one terrain bounce, no extra attenuation','absolute_perk_damage':'published PvE/PvP perk-only reference damage multiplied once by the existing user rarity unit policy; community data, not original decode','unknown_parameters':'not invented; preserve existing explicitly MC-adapted behavior or report missing'}
write(_project_path(root/'docs/perk-runtime-20261004.json'),research)
p=resources/'data/destiny2mod/weapon_perks.json';d=read(p)
hashes={'kill_clip':1015611457,'firefly':3824105627,'payday':3755070117,'business_time':1853177948,'precision_frame':1636108362,'high_impact_frame':1019291327,'origin_gun_and_run':515704826,'perpetual_motion':1428297954}
for perk in d['perks']:
 key=perk['id']
 if key in hashes:perk['inventory_hash']=hashes[key]
 if key in ('spike_grenades','rangefinder','precision_frame','high_impact_frame'):perk['params']={}
 if key=='rampage':perk['params'].update(duration_ticks=90)
 if key=='kill_clip':perk['params'].update(damage=.25,reload_window_ticks=72,duration_ticks=100)
 if key=='firefly':perk['params'].update(explosion_radius=7.5)
write(p,d)
for side in ('assets','data'):
 p=resources/side/'destiny2_gunpack/data/guns/sweetbusiness_data.json';d=read(p);d['rpm']=900;d['spin_up'].update(time=1.38,base_rpm=360);write(p,d)
reports=[]
for reportfile in _project_path(Path('E:/A1/weapons/workbench')).rglob('source_gameplay.json'):
 report=read(reportfile);weapon=reportfile.parents[3].name
 inv=resources/'assets/destiny2_gunpack/native'/f'weapon_{weapon}_inventory.json'
 if not inv.exists():continue
 try:
  item=read(inv);stats=compile_stats(item,report);timing=compile_timing(item,report)
  if not stats:continue
  changed=[]
  for side in ('assets','data'):
   p=resources/side/'destiny2_gunpack/data/guns'/f'weapon_{weapon}_data.json'
   if not p.exists():continue
   d=read(p);d['source_perk_stats']=stats
   if timing:d['source_reload_timing']=timing
   write(p,d);changed.append(str(p))
  reports.append(dict(weapon=weapon,source=str(reportfile),curves=list(stats['curves']),files=changed))
 except Exception as e:reports.append(dict(weapon=weapon,error=str(e)))
write(_project_path(root/'build/perk-runtime-r3/curve_backfill.json'),reports)
print(json.dumps(reports,ensure_ascii=False))
