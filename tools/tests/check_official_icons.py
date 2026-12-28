"""Verify every packaged icon against the downloaded official inventory definitions."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json, hashlib
from PIL import Image
root=_project_path(Path(__file__)).resolve().parents[2]
items=json.loads((_project_path(root/'build/bungie-items.json')).read_text(encoding='utf-8'))
records=json.loads((_project_path(root/'docs/lightgg-icon-sources.json')).read_text(encoding='utf-8'))
for key,record in records.items():
    item=items[str(record['inventoryHash'])]
    assert record['name']==item['displayProperties']['name'],key
    assert record['download']=='https://www.bungie.net'+item['displayProperties']['icon'],key
    p=_project_path(root/record['target'])
    assert hashlib.sha256(p.read_bytes()).hexdigest()==record['sha256'],key
    assert Image.open(p).size==(96,96),key
    assert Image.open(p).mode=='RGBA',key
    if key.startswith(('material/','mod/')):
        model=json.loads((_project_path(root/f"src/main/resources/assets/destiny2mod/models/item/{key.split('/')[-1]}.json")).read_text(encoding='utf-8'))
        assert model['textures']['layer0']=='destiny2mod:gui/inspect/icons/'+key,key
    if key.startswith('armor/'):
        clazz={'titan':0,'hunter':1,'warlock':2}[key.split('/')[2]]
        assert item['classType']==clazz,key
        assert ('Brave Titan' if 'brave_titan' in key else 'Techsec') in record['name'],key
missing=json.loads((_project_path(root/'docs/icon-unmapped.json')).read_text(encoding='utf-8'))
perks=json.loads((_project_path(root/'src/main/resources/data/destiny2mod/weapon_perks.json')).read_text(encoding='utf-8'))['perks']
assert all('perk/'+p['id'] in records or 'perk/'+p['id'] in missing for p in perks)
assert not set(records)&set(missing)
atlas=json.loads((_project_path(root/'src/main/resources/assets/minecraft/atlases/blocks.json')).read_text(encoding='utf-8'))
# Only directories used by item layers belong to the block atlas.
item_dirs={s['source'] for s in atlas['sources'] if s.get('type')=='minecraft:directory' and s['source'].startswith('gui/inspect/icons')}
assert item_dirs=={'gui/inspect/icons/armor','gui/inspect/icons/material'}
for part in ['helmet','chest','gauntlets','legs','class_item']:
    p=_project_path(root/f'src/main/resources/assets/destiny2mod/models/item/armor_techsec_{part}.json')
    model=json.loads(p.read_text(encoding='utf-8'))
    assert [v['predicate']['destiny2mod:armor_icon'] for v in model['overrides']]==[1,2,3]
print(f'PASS: {len(records)} official icons, all armor class/appearance models, explicit custom-perk exceptions')
