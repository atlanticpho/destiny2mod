"""Freeze a completed explicit-source event QA stage without running it."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,datetime,hashlib,json,os
ROOT=_project_path(Path(__file__)).resolve().parents[3]
ASSETS=_project_path(ROOT/'src/main/resources/assets')
def raw(path):
    value=str(_project_path(Path(path)).resolve())
    if os.name=='nt' and not value.startswith('\\\\?\\'):value='\\\\?\\'+value
    with open(value,'rb') as handle:return handle.read()
def sha(path):return hashlib.sha256(raw(path)).hexdigest()
def main():
    p=argparse.ArgumentParser();p.add_argument('--stage',type=Path,required=True);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError(a.out)
    contract=a.stage/'expected_resources.json';c=json.loads(raw(contract))
    for row in c['resources']:
        ns,name=row['resource'].split(':',1)
        if sha(ASSETS/ns/name)!=row['sha256']:raise ValueError('Source contract changed '+row['resource'])
    files={_project_path(ROOT/'build.gradle'),_project_path(ROOT/'gradle.properties'),contract,a.stage/'README.md',_project_path(Path(__file__)),_project_path(Path(__file__)).with_name('prepare_solar_event_contract.py')}
    files.update((_project_path(ROOT/'src/main/java')).rglob('*.java'))
    for folder in ['destiny2mod/native_skills/vfx','destiny2mod/textures/native_skills/vfx','destiny2mod/shaders','minecraft/shaders/core','minecraft/shaders/include']:
        files.update(p for p in (ASSETS/folder).rglob('*') if p.is_file())
    files.update((_project_path(ROOT/'src/main/resources/data/destiny2mod')).glob('guardian_*.json'))
    for suffix in ['*.java','*.py','*.ps1','*.gradle']:files.update(a.stage.rglob(suffix))
    for row in c['preserved_archives']+c['publications']:files.add(_project_path(Path(row['path'])))
    entries=[dict(path=str(p.resolve()),bytes=len(raw(p)),sha256=sha(p)) for p in sorted(files)]
    count=len(c['observed_bindings'])
    value=dict(schema=1,created_utc=datetime.datetime.now(datetime.timezone.utc).isoformat(),expected_cases=count,expected_png=count*3,
        removal_quiet_ticks=12,expected_materials=c['materials'],expected_bindings=c['profile_counts']['bindings'],
        expected_new_bindings=count,expected_profile_counts=c['profile_counts'],retired_resource_count=len(c['retired_absent']),files=entries,
        client_started=False,packaged=False,scope=c['scope'])
    a.out.parent.mkdir(parents=True,exist_ok=True);a.out.write_text(json.dumps(value,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(path=str(a.out.resolve()),files=len(entries),sha256=sha(a.out))))
if __name__=='__main__':main()
