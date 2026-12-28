"""Inspect an actual JAR against retired skill assets and published source bytes."""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import shutil
from zipfile import ZipFile

ROOT=_project_path(Path(__file__)).resolve().parents[3]
FX=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012')

def sha(path):
    digest=hashlib.sha256()
    with _project_path(Path(path)).open('rb') as stream:
        for block in iter(lambda:stream.read(1024*1024),b''):digest.update(block)
    return digest.hexdigest()

def read(path):return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig'))

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--jar',type=Path,required=True)
    parser.add_argument('--publication',type=Path,required=True,action='append',
                        help='Ordered publication/install receipts; only a pinned profile merge may replace a previous resource SHA')
    parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--contract',type=Path,help='Also pin MC host composition resources from the actual client contract')
    parser.add_argument('--archive',action='store_true')
    args=parser.parse_args();out=args.out.resolve()
    if out.exists():raise SystemExit('Choose fresh package evidence directory')
    out.mkdir(parents=True)
    forbidden=set();retirements=[]
    for name in ('retired_authored_skill_fx_run1','retired_authored_skill_atlases_run1','retired_authored_skill_shaders_run1'):
        path=FX/name/'receipt.json';receipt=read(path)
        retirements.append(dict(path=str(path),sha256=sha(path)))
        for row in receipt['rows']:
            if row['runtime_path'].startswith('src/main/resources/'):
                forbidden.add(row['runtime_path'].removeprefix('src/main/resources/'))
    publications=[];published={};source_only=[];profile_path='assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json'
    for path in args.publication:
        publication=read(path);publications.append(dict(path=str(path.resolve()),sha256=sha(path)))
        rows=publication.get('resources')
        if not isinstance(rows,list):rows=publication.get('files')
        if not isinstance(rows,list):raise ValueError('Receipt has no published resource rows: '+str(path))
        for row in rows:
            relative=row['path']
            if relative.startswith('src/main/java/'):
                actual=sha(_project_path(ROOT/relative))
                if actual!=row['sha256']:raise ValueError('Installed production source differs: '+relative)
                source_only.append(dict(path=relative,expected_sha256=row['sha256'],actual_sha256=actual,scope='source file only; compiled class bytes are not this hash'))
                continue
            if relative.startswith('src/main/resources/'):relative=relative.removeprefix('src/main/resources/')
            if not relative.startswith('assets/'):raise ValueError('Unrecognized published resource path: '+relative)
            row=dict(row,path=relative)
            old=published.get(row['path'])
            if old and old['sha256']!=row['sha256']:
                previous=row.get('previous_sha256',row.get('before_sha256'))
                if row['path']!=profile_path or previous!=old['sha256']:
                    raise ValueError('Unpinned/conflicting resource replacement: '+row['path'])
            published[row['path']]=row
    contract=None
    if args.contract:
        contract=dict(path=str(args.contract.resolve()),sha256=sha(args.contract))
        for row in read(args.contract)['resources']:
            namespace,name=row['resource'].split(':',1);relative='assets/'+namespace+'/'+name
            old=published.get(relative)
            if old and old['sha256']!=row['sha256']:raise ValueError('Client contract differs from publication: '+relative)
            if not old:published[relative]=dict(path=relative,sha256=row['sha256'],role='MC host resource pinned by client contract')
    before=sha(args.jar);checks=[]
    with ZipFile(args.jar) as jar:
        names=set(jar.namelist());present=sorted(forbidden&names)
        authored_folders=sorted(n for n in names if n.startswith('assets/destiny2mod/guardian_effects/'))
        qa=sorted(n for n in names if n.startswith('com/atlanticpho/destiny2mod/gametest/'))
        for row in published.values():
            actual=hashlib.sha256(jar.read(row['path'])).hexdigest() if row['path'] in names else None
            checks.append(dict(path=row['path'],expected_sha256=row['sha256'],actual_sha256=actual,passed=actual==row['sha256']))
    if sha(args.jar)!=before:raise SystemExit('JAR changed during inspection')
    passed=not present and not authored_folders and not qa and all(row['passed'] for row in checks)
    archive=None
    if args.archive and passed:
        target=out/'destiny2mod-1.0.0-native-skill-cleanup-review.jar';shutil.copy2(args.jar,target)
        if sha(target)!=before:raise SystemExit('Archive byte mismatch')
        archive=str(target)
    receipt=dict(schema=1,created_utc=datetime.now(timezone.utc).isoformat(),passed=passed,
                 jar=str(args.jar.resolve()),jar_bytes=args.jar.stat().st_size,jar_sha256=before,archived_jar=archive,
                 retired_unique_assets=len(forbidden),forbidden_present=present,authored_folder_entries=authored_folders,
                 packaged_QA_classes=qa,publications=publications,client_contract=contract,
                 published_resource_checks=checks,publication_source_only_checks=source_only,retirements=retirements,installed=False,MC_verified=False,
                 full_native_element=False)
    (out/'receipt.json').write_text(json.dumps(receipt,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(passed=passed,retired_unique_assets=len(forbidden),source_resources_checked=len(checks),jar_bytes=receipt['jar_bytes'],jar_sha256=before,archived_jar=archive)))
    if not passed:raise SystemExit(1)

if __name__=='__main__':main()
