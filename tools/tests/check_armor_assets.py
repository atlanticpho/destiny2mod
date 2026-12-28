
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,hashlib,math

r=_project_path(Path(__file__)).resolve().parents[2];report={}
old=json.loads((_project_path(r/'art/armor_final_manifest.json')).read_text(encoding='utf-8'))['files']
assert all(hashlib.sha256((r/p).read_bytes()).hexdigest()==h for p,h in old.items())
report['accepted_models_unchanged']=len(old)
for style in ('wise_warlock','daring_hunter','actium_war_rig'):
 for sex in ('male','female'):
  folder=_project_path(r/'art'/style/('cube_v3' if style=='actium_war_rig' else 'cube_v2')/sex)
  d=json.loads((folder/f'{style}_{sex}.bbmodel').read_text(encoding='utf-8'))
  assert all(e['type']=='cube' for e in d['elements'])
  parts=[json.loads(p.read_text(encoding='utf-8')) for p in (folder/'parts').glob('*.bbmodel')]
  assert sum(len(p['elements']) for p in parts)==len(d['elements'])
  report[style+'/'+sex]={'cubes':len(d['elements']),'parts':len(parts)}
for p in (r/'src/main/resources/assets/destiny2mod/armor_models').rglob('*.json'):
 d=json.loads(p.read_text(encoding='utf-8'))
 assert (r/'src/main/resources/assets'/d['texture'].replace(':','/')).exists(),p
 for b in d['batches']:
  assert len(b['vertices'])%32==0 and all(math.isfinite(n) for n in b['vertices']),p
  if 'weights' in b:
   assert len(b['weights'])==len(b['vertices'])/2
   assert all(abs(sum(b['weights'][i:i+4])-1)<1e-6 for i in range(0,len(b['weights']),4))
icons=json.loads((r/'docs/armor-icon-sources.json').read_text(encoding='utf-8'));assert len(icons)==16
for key in icons:
 style,slot=key.split('/')
 model=json.loads((r/f'src/main/resources/assets/destiny2mod/models/item/armor_{style}_{slot}.json').read_text())
 namespace,texture=model['textures']['layer0'].split(':')
 assert (r/'src/main/resources/assets'/namespace/'textures'/(texture+'.png')).exists(),key
recipes={}
for p in (r/'src/main/resources/data/destiny2mod/recipe').glob('armor_*.json'):
 if not any(x in p.name for x in ('brave_titan','wise_warlock','daring_hunter')):continue
 d=json.loads(p.read_text());pattern=tuple(tuple(d['key'][c]['item'] if c!=' ' else ' ' for c in row) for row in d['pattern'])
 mirror=tuple(tuple(reversed(row)) for row in pattern)
 assert pattern not in recipes and mirror not in recipes,(p,recipes.get(pattern,recipes.get(mirror)))
 recipes[pattern]=str(p)
assert len(recipes)==15;report.update(icons=16,unique_recipes=15,model_assets='valid')
(_project_path(r/'build/armor-checks/assets.json')).write_text(json.dumps(report,indent=2),encoding='utf-8')
print('PASS assets:',report)
