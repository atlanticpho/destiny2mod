
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,hashlib,sys,copy
sys.path.insert(0,'tools/weapon_pipeline')
from source_weapon_layers import validate
root=_project_path(Path('E:/A1/weapons/renegades_20261018/954563454'));shared=_project_path(Path('build/requested-weapons-20261007/sweet-rotation-source'));out=_project_path(Path('build/renegades-hand-barrel-20261018'));out.mkdir(exist_ok=True)
read=lambda p:json.loads(p.read_text(encoding='utf8'))
sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
contract=read(shared/'binding-contract.json')
for name,v in contract['resources'].items():assert sha(shared/name)==v['sha256'],name
profile=read(_project_path(Path('src/main/resources/assets/destiny2_gunpack/native/weapon_1345867570_weapon_layers.json')));validate(profile)
owner=profile['provenance']['owner'];ownerpath=_project_path(root/'source/raw'/(owner['component']+'.bin'))
assert sha(ownerpath)==owner['component_sha256']
b=ownerpath.read_bytes();offset=owner['offset'];assert b[offset:offset+4]==bytes.fromhex(owner['target'])[::-1]
assert b[offset+12:offset+16]==bytes.fromhex('80CEDE1A')[::-1]
cat=read(_project_path(root/'source/catalog.json'))['items'][0];assert cat['name']=='Bitter End' and owner['component'] in cat['resources']
rig=read(_project_path(root/'converted/rig.json'));assert rig['source']==profile['mapping']['weapon_rig']['source']
assert rig['units_per_metre']==38
# Same byte-identical source owner, control rig and clip; use this model's metre basis.
for tag in ('80CED5B0','80CED5B6'):
 a=_project_path(root/'source/raw'/(tag+'.bin'));other=_project_path(Path('E:/A1/weapons/workbench/1345867570/runs/latest_20261007_1345867570/source/raw'))/(tag+'.bin');assert sha(a)==sha(other),tag
profile['weapon']='weapon_954563454';profile['mapping']['weapon_rig']=rig
proof={'inventory_hash':954563454,'catalog':{'path':str(_project_path(root/'source/catalog.json')),'sha256':sha(_project_path(root/'source/catalog.json'))},'owner':{'path':str(ownerpath),'sha256':sha(ownerpath),'offset':offset,'parameter_target':owner['target'],'layer_target':'80CEDE1A'},'shared_source_contract':{'path':str(shared/'binding-contract.json'),'sha256':sha(shared/'binding-contract.json')},'rig':{'path':str(_project_path(root/'converted/rig.json')),'sha256':sha(_project_path(root/'converted/rig.json')),'units_per_metre':38},'native_shared_owner_verified':True,'not_a_visual_family_substitution':True}
profile['provenance']['weapon_binding']=proof
profile['mc_adapter']['weapon_firing']='MC confirmed successful shot, accepted cadence interval, local trigger held and no overheat/vent; source half-life remains active after release.'
validate(profile)
p=_project_path(root/'converted/current_runtime/native/weapon_954563454_weapon_layers.json');p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(profile,separators=(',',':'))+'\n',encoding='utf8')
target=_project_path(Path('src/main/resources/assets/destiny2_gunpack/native'))/p.name;target.write_bytes(p.read_bytes())
(out/'bitter-source-binding.json').write_text(json.dumps(proof,indent=2),encoding='utf8')
print('Bitter source owner, rig and original layer verified; own MC38 mapping installed')
