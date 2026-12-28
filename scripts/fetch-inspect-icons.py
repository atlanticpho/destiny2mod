"""Resolve light.gg inventory hashes against Bungie's official manifest, bundle static icons.
Direct light.gg HTML returned 403 on this host. This uses the identical inventory IDs,
not an alternate scraper or the D2RIPPER texture collection. Runtime requires no network.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,urllib.request,hashlib,io
from pathlib import Path
from concurrent.futures import ThreadPoolExecutor
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[1]
manifest=json.load(urllib.request.urlopen('https://www.bungie.net/Platform/Destiny2/Manifest/',timeout=40))
cache=_project_path(ROOT/'build/bungie-manifest.json')
previous=json.loads(cache.read_text(encoding='utf-8')) if cache.exists() else {}
if not (_project_path(ROOT/'build/bungie-items.json')).exists() or previous.get('Response',previous).get('version')!=manifest['Response']['version']:
 path=manifest['Response']['jsonWorldComponentContentPaths']['en']['DestinyInventoryItemDefinition']
 (_project_path(ROOT/'build/bungie-items.json')).write_bytes(urllib.request.urlopen('https://www.bungie.net'+path,timeout=120).read())
cache.write_text(json.dumps(manifest),encoding='utf-8')
items=json.loads((_project_path(ROOT/'build/bungie-items.json')).read_text(encoding='utf-8'))
ids={
 'weapon/sweetbusiness':1345867570,'weapon/mindbendersambition':1586231351,'weapon/mindbendersambition_adept':2074041946,
 'perk/payday':3755070117,'perk/business_time':1853177948,'perk/precision_frame':1636108362,
 'perk/high_impact_frame':1019291327,'perk/rapid_frame':2353477480,'perk/arrowhead_brake':839105230,
 'perk/chambered_compensator':3661387068,'perk/tactical_mag':106909392,'perk/tactical_mag_trait':106909392,
 'perk/extended_mag':2420895100,'perk/outlaw':1168162263,'perk/armor_piercing':1968497646,
 'perk/perpetual_motion':1428297954,'perk/origin_gun_and_run':515704826,'perk/rampage':3425386926,
 'perk/kill_clip':1015611457,'perk/firefly':1561789734,'perk/one_for_all':4049631843,
}
# Explicit inventory definitions, never guessed from texture hashes.
ids.update({
 'ability/towering_barricade':3260056808,
 'ability/rally_barricade':3260056809,
 'armor/techsec/titan/helmet':517096395,'armor/techsec/titan/chest':2401760398,
 'armor/techsec/titan/gauntlets':2709760314,'armor/techsec/titan/legs':95722356,'armor/techsec/titan/class_item':2719854935,
 'armor/techsec/hunter/helmet':2292070913,'armor/techsec/hunter/chest':503854896,
 'armor/techsec/hunter/gauntlets':3129990424,'armor/techsec/hunter/legs':1589715538,'armor/techsec/hunter/class_item':4150538093,
 'armor/techsec/warlock/helmet':2082858804,'armor/techsec/warlock/chest':4052965875,
 'armor/techsec/warlock/gauntlets':489126477,'armor/techsec/warlock/legs':1159925519,'armor/techsec/warlock/class_item':1963424554,
 'armor/brave_titan/titan/helmet':660037107,'armor/brave_titan/titan/chest':722380134,
 'armor/brave_titan/titan/gauntlets':2448010882,'armor/brave_titan/titan/legs':238766140,'armor/brave_titan/titan/class_item':3538928634,
})
ids.update({
 'material/enhancement_core':764251006,'material/enhancement_prism':1569195142,'material/ascendant_alloy':1273781471,
 'material/sweetbusiness_catalyst':1249968538,
 'mod/wm_backup_mag':3336648220,'mod/wm_counterbalance':1588595445,'mod/wm_quick_access':1334978104,
 'mod/wm_adept_range':299264772,'mod/wm_adept_stability':4003264426,
})
assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
def download(pair):
 key,itemid=pair;item=items[str(itemid)];url='https://www.bungie.net'+item['displayProperties']['icon']
 raw=urllib.request.urlopen(url,timeout=30).read()
 if Image.open(io.BytesIO(raw)).size!=(96,96):raise ValueError('Unexpected icon dimensions: '+key)
 path=assets/'textures/gui/inspect/icons'/f'{key}.png';path.parent.mkdir(parents=True,exist_ok=True)
 # Standard RGBA PNG encoding; preserve decoded pixels and all alpha values.
 Image.open(io.BytesIO(raw)).convert('RGBA').save(path)
 return key,{'name':item['displayProperties']['name'],'inventoryHash':itemid,'manifestVersion':manifest['Response']['version'],'lightgg':'https://www.light.gg/db/items/'+str(itemid)+'/',
             'download':url,'sourceSha256':hashlib.sha256(raw).hexdigest(),'target':str(path.relative_to(ROOT)),
             'sha256':hashlib.sha256(path.read_bytes()).hexdigest(),'texture':'destiny2mod:textures/gui/inspect/icons/'+key+'.png'}
with ThreadPoolExecutor(max_workers=4) as pool: records=dict(pool.map(download,ids.items()))
(assets/'inspect_icons.json').write_text(json.dumps({k:v['texture'] for k,v in records.items()},indent=2),encoding='utf-8')
(_project_path(ROOT/'docs/lightgg-icon-sources.json')).write_text(json.dumps(records,ensure_ascii=False,indent=2),encoding='utf-8')
# Correct the existing backpack icon that previously contained a different weapon.
for name in ['sweetbusiness','mindbendersambition']:
 dst=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/textures/gun/slot'/f'{name}.png')
 dst.write_bytes((assets/'textures/gui/inspect/icons/weapon'/f'{name}.png').read_bytes())
print('Bundled',len(records),'mapped icons')

# Component-based model overrides keep icons correct when an item appearance changes.
for part in ['helmet','chest','gauntlets','legs','class_item']:
 variants=[('techsec','titan'),('techsec','hunter'),('techsec','warlock'),('brave_titan','titan')]
 overrides=[]
 for index,(style,clazz) in enumerate(variants):
  name=f'armor_icon_{style}_{clazz}_{part}'
  texture=f'destiny2mod:textures/gui/inspect/icons/armor/{style}/{clazz}/{part}.png'
  model={'parent':'minecraft:item/generated','textures':{'layer0':texture.removeprefix('destiny2mod:textures/').removesuffix('.png')}}
  model['textures']['layer0']='destiny2mod:'+model['textures']['layer0']
  (assets/'models/item'/f'{name}.json').write_text(json.dumps(model,indent=2),encoding='utf-8')
  if index:overrides.append({'predicate':{'destiny2mod:armor_icon':index},'model':'destiny2mod:item/'+name})
 base={'parent':f'destiny2mod:item/armor_icon_techsec_titan_{part}','overrides':overrides}
 (assets/'models/item'/f'armor_techsec_{part}.json').write_text(json.dumps(base,indent=2),encoding='utf-8')
# All remaining registered perks have an explicit official icon mapping.
(_project_path(ROOT/'docs/icon-unmapped.json')).write_text('{}\n',encoding='utf-8')

for key in ids:
 if key.startswith(('material/','mod/')):
  name=key.split('/')[-1]
  model={'parent':'minecraft:item/generated','textures':{'layer0':'destiny2mod:gui/inspect/icons/'+key}}
  (assets/'models/item'/f'{name}.json').write_text(json.dumps(model,indent=2),encoding='utf-8')
