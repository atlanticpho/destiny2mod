"""Freeze one combined A7BD client check against controlled prior changes."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import datetime
import importlib.util
import json
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
spec=importlib.util.spec_from_file_location('prior_contract',EV/'solar_grenade_primary_hdr_client_stage_run1/prepare_contract.py')
base=importlib.util.module_from_spec(spec);spec.loader.exec_module(base)
MATERIALS=['80C3572B','80C35740','80C35747','80C330C8','80C35764','80C3575F']

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--stage',type=Path,required=True);a=ap.parse_args()
    stage=a.stage.resolve();contract=stage/'expected_resources.json';freeze=stage/'freeze.json'
    if contract.exists() or freeze.exists():raise FileExistsError('Fresh stage contract required')
    if not list(stage.rglob('*.java')) or not (stage/'run_client.ps1').exists():raise ValueError('Fixture is not ready')
    c=json.loads(base.raw(EV/'solar_grenade_primary_hdr_client_stage_run1/expected_resources.json'))
    rows={r['resource']:r for r in c['resources']};publications=[]
    for receipt_path in [EV/'solar_grenade_unverified_field_retirement_run1/receipt.json',EV/'solar_grenade_a7bd_install_run1/receipt.json']:
        receipt=json.loads(base.raw(receipt_path));publications.append(base.pin(receipt_path))
        for row in receipt['files']:
            rel=_project_path(Path(row['path'])).relative_to('src/main/resources/assets').as_posix();ns,name=rel.split('/',1);resource=ns+':'+name
            path=base.source(resource)
            if base.sha(path)!=row['sha256']:raise ValueError('Installed bytes differ: '+resource)
            old=rows.get(resource)
            if old and old['sha256']!=row['sha256'] and row.get('before_sha256')!=old['sha256']:raise ValueError('Uncontrolled baseline replacement: '+resource)
            rows[resource]=dict(resource=resource,sha256=row['sha256'],bytes=len(base.raw(path)))
    for name,row in rows.items():
        if base.sha(base.source(name))!=row['sha256']:raise ValueError('Prior source changed: '+name)
    c.update(created_utc=datetime.datetime.now(datetime.timezone.utc).isoformat(),resources=list(rows.values()),
      publications=c['publications']+publications,materials=MATERIALS,source_publication_resource_count=len(rows)-c['MC_composition_resource_count'],
      scope='One paid C2S Solar Grenade,8single-birth original CPU particles including own mesh,4screenshots,all old unproven repeats/Compute disabled,source-local delays and original lifetimes; native phase/fidelity/full skill acceptance remain unverified')
    contract.write_text(json.dumps(c,indent=2)+'\n',encoding='utf8')
    files={_project_path(ROOT/'build.gradle'),_project_path(ROOT/'gradle.properties'),contract,_project_path(Path(__file__)).resolve()}
    files.update(p for p in base.walkfiles(_project_path(ROOT/'src/main/java'))if p.suffix=='.java')
    for folder in ['destiny2mod/native_skills/vfx','destiny2mod/textures/native_skills/vfx','destiny2mod/shaders','minecraft/shaders/core','minecraft/shaders/include']:
        files.update(base.walkfiles(base.ASSETS/folder))
    files.update(p for p in base.walkfiles(_project_path(ROOT/'src/main/resources/data/destiny2mod'))if p.name.startswith('guardian_')and p.suffix=='.json')
    files.update(p for p in base.walkfiles(stage)if p.suffix in ('.java','.py','.ps1','.gradle')or p.name=='README.md')
    for row in c['publications']+c['preserved_archives']:files.add(_project_path(Path(row['path'])))
    # Pin the newly used source programs/materials and original mesh proof.
    for folder in ['solar_grenade_a7bd_candidate_run1/runtime_candidate_run3','solar_grenade_a7bd_candidate_run1/mesh_runtime_candidate_run1']:
        files.add(EV/folder/'receipt.json')
        files.update(base.walkfiles(EV/folder/'source'))
    files.add(EV/'solar_grenade_a7bd_candidate_run1/mesh_native_reference.json')
    f=dict(schema=1,expected_cases=1,expected_png=4,expected_materials=MATERIALS,expected_bindings=26,expected_new_bindings=8,removal_quiet_ticks=12,
      files=[base.pin(p)for p in sorted(files)],client_started=False,scope=c['scope'])
    freeze.write_text(json.dumps(f,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(contract=base.pin(contract),freeze=base.pin(freeze),resources=len(rows),files=len(f['files']))))

if __name__=='__main__':main()
