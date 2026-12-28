
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json
items=json.loads(_project_path(Path('build/bungie-items.json')).read_text(encoding='utf-8'))
names={'Arc Staff','Stormtrance','Combination Blow','Ball Lightning',"Marksman’s Dodge","Gambler’s Dodge","Marksman's Dodge","Gambler's Dodge",'Healing Rift','Empowering Rift','High Jump','Strafe Jump','Triple Jump','Strafe Glide','Catapult Lift',
 'Blink','Burst Glide','Balanced Glide','Chain Lightning','Storm Grenade','Arcbolt Grenade','Skip Grenade','Chaos Reach'}
found={}
for k,v in items.items():
 n=v.get('displayProperties',{}).get('name','')
 if n in names and v.get('displayProperties',{}).get('icon'):found.setdefault(n,[]).append((k,v['displayProperties']['icon'],v.get('itemTypeDisplayName'),v.get('plug',{}).get('plugCategoryIdentifier')))
print(json.dumps(found,ensure_ascii=False,indent=1))
_project_path(Path('build/arc-icon-candidates.json')).write_text(json.dumps(found),encoding='utf-8')
