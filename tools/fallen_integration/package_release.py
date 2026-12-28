"""Package only after current source/resources, real BB loader and game checks pass."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib,json,shutil,zipfile,re
HERE=_project_path(Path(__file__)).resolve().parent;REPO=HERE.parents[1];FALLEN=_project_path(Path('E:/A1/fallen'));NATIVE=FALLEN/'blockbench_native_animation';V4=FALLEN/'blockbench_revision4';OUT=FALLEN/'minecraft_integration';RES=_project_path(REPO/'src/main/resources')
read=lambda p:json.loads(p.read_text(encoding='utf8'))
sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
def main():
 rows=read(NATIVE/'variant_manifest.json');bbqa=read(NATIVE/'qa/native_blockbench_loader_report.json');assert bbqa['status']=='passed' and len(bbqa['files'])==22
 bypath={_project_path(Path(x['file'])):x for x in bbqa['files']}
 for row in rows:assert sha(_project_path(Path(row['file'])))==row['sha256']==bypath[_project_path(Path(row['file']))]['sha256']
 assert read(HERE/'asset_validation.json')['status']=='PASS'
 log=(HERE/'final-validation.log').read_text(encoding='utf8',errors='replace');assert 'All 47 required tests passed' in log and 'BUILD SUCCESSFUL' in log and 'DETAIL COMPLETE' in log
 combat=(HERE/'client-smoke.log').read_text(encoding='utf8',errors='replace');assert 'COMPLETE variants=22 damagedTargets=3' in combat
 jar=_project_path(REPO/'build/libs/destiny2mod-1.0.0.jar');resources={}
 paths=list((RES/'assets/destiny2mod/geo/fallen').glob('*.json'))+list((RES/'assets/destiny2mod/textures/entity/fallen').glob('*.png'))+list((RES/'data/destiny2mod/fallen').glob('*'))+list((RES/'assets/destiny2mod/models/item').glob('fallen_*_spawn_egg.json'))+[RES/'assets/destiny2mod/animations/fallen_static.animation.json',RES/'assets/destiny2mod/lang/en_us.json',RES/'assets/destiny2mod/lang/zh_cn.json']
 with zipfile.ZipFile(jar) as z:
  assert not any('/gametest/' in n.lower() or 'FallenClientSmoke' in n for n in z.namelist())
  for p in paths:
   name=p.relative_to(RES).as_posix();assert hashlib.sha256(z.read(name)).hexdigest()==sha(p),name;resources[name]=sha(p)
  for name in ['enemy/fallen/FallenInfantryEntity','enemy/fallen/FallenPortalEntity','enemy/fallen/FallenRegistry','enemy/fallen/FallenCommands','client/render/enemy/FallenInfantryRenderer','client/render/enemy/FallenPortalRenderer']:
   assert 'com/atlanticpho/destiny2mod/'+name+'.class' in z.namelist()
 OUT.mkdir(parents=True,exist_ok=True)
 delivered=OUT/'destiny2mod-1.0.0-fallen-integration-test.jar';shutil.copy2(jar,delivered)
 modelzip=OUT/'Fallen_CaptainV4_22_Variants_Blockbench.zip'
 with zipfile.ZipFile(modelzip,'w',zipfile.ZIP_DEFLATED,compresslevel=6) as z:
  for row in rows:
   p=_project_path(Path(row['file']));z.write(p,'models/'+row['unit']+'/'+p.name);z.write(p.with_suffix('.json'),'models/'+row['unit']+'/'+p.with_suffix('.json').name)
  for unit in ['captain','dreg','marauder','vandal','wretch']:z.write(NATIVE/f'models/{unit}/rig_binding.json',f'models/{unit}/rig_binding.json')
  for p in [V4/'models/captain/fallen_captain.bbmodel',V4/'components/captain/captain_fur_chest.bbmodel',V4/'models/captain/manifest.json']:z.write(p,'captain_v4/'+p.name)
  z.write(NATIVE/'variant_manifest.json','variant_manifest.json')
  for p in [NATIVE/'qa/native_blockbench_loader_report.json',NATIVE/'qa/native_review_integrity.json',HERE/'asset_manifest.json',HERE/'asset_validation.json']:z.write(p,'qa/'+p.name)
 with zipfile.ZipFile(modelzip) as z:assert z.testzip() is None
 preview=OUT/'preview';preview.mkdir(exist_ok=True)
 for name in ['fallen-detail-captain-chest.png','fallen-detail-captain-fur.png','fallen-detail-portal.png','fallen-detail-ship-355.png','fallen-detail-native-attack-194.png','fallen-combat-ranged.png']:
  shutil.copy2(_project_path(REPO/'build/fallen-client-smoke/screenshots'/name),preview/name)
 for name in ['front','back','three_quarter','left']:
  for state in ['before','after','source']:shutil.copy2(V4/f'preview/details/captain_fur_chest/{name}_{state}.png',preview/f'captain_{name}_{state}.png')
 report=dict(status='PASS',minecraft='1.21.1',neoforge='21.1.233',geckolib='4.9.2',java=21,jar=dict(file=str(delivered),sha256=sha(delivered),bytes=delivered.stat().st_size),blockbench=dict(file=str(modelzip),sha256=sha(modelzip),bytes=modelzip.stat().st_size),variants=22,spawn_eggs=25,server_tests=47,real_blockbench_models=22,client_variant_renders=22,client_delivery_members=6,combat_targets_damaged=3,verified_jar_resources=resources,complete_native_animation=False,limitations=['Original locomotion curve codec not yet verified; native source poses are held while pathfinding','Full Dreg/Wretch and knife attack curves remain unconverted','Only 3 sword variants currently play a verified original melee clip','Finger layers, additive aim and firing/reload/death composition remain unresolved','Most muzzle sockets inferred from canonical geometry; corrected rocket uses source locator','Infantry uses ordinary entity collision/hit AABB, not Walker OBB weakpoints','Photon, multiplayer and load performance not tested'])
 (OUT/'release_manifest.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf8')
 print(json.dumps({k:v for k,v in report.items() if k!='verified_jar_resources'},ensure_ascii=False,indent=2))
if __name__=='__main__':main()
