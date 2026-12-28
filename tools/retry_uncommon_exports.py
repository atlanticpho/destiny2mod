"""Retry missing uncommon exports in isolated copies of the best source run."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import shutil
import sqlite3
import time
import uuid
from pathlib import Path
from tools.weapon_workbench.server import App
from tools.weapon_workbench.catalog import read, write
from tools.weapon_pipeline.weapon_capabilities import direct_route


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--state', type=Path, required=True)
    p.add_argument('--catalog', type=Path, required=True)
    p.add_argument('--settings', type=Path, required=True)
    p.add_argument('--hashes', type=int, nargs='+', required=True)
    p.add_argument('--resume-source', action='store_true', help='Resume decoding from a preserved source run that has no runtime yet')
    p.add_argument('--resume-assembly', action='store_true', help='Resume from verified source samples, composed layers and bound audio')
    p.add_argument('--include-installed', action='store_true', help='Rebuild explicitly listed installed weapons in isolated runs after a shared converter fix')
    a = p.parse_args()
    repo = _project_path(Path(__file__)).resolve().parents[1]
    a.state.mkdir(parents=True, exist_ok=False)
    with sqlite3.connect(a.catalog.resolve().as_uri()+'?mode=ro', uri=True) as src, sqlite3.connect(a.state/'catalog.sqlite3') as dst:
        src.backup(dst)
    app = App(repo, a.state)
    app.save_settings(read(a.settings))
    results = []
    try:
        for ident in a.hashes:
            installed=(_project_path(repo/f'src/main/resources/data/destiny2_gunpack/index/guns/weapon_{ident}.json')).exists()
            if installed and not a.include_installed:
                results.append(dict(hash=ident, status='already_installed'))
                continue
            item = app.catalog.get(ident)
            job = uuid.uuid4().hex[:12]
            row = dict(id=job, kind='direct', weapon=ident, status='running', stage='isolated source copy', created=time.time(), logs=[], result=None)
            app.jobs.rows[job] = row
            app.jobs.save(row)
            print(f"START {ident} {item['name']} {job}", flush=True)
            try:
                if not direct_route(item):
                    raise ValueError('Unsupported source trigger/munition route')
                root = app.jobs.root(ident)
                candidates = [r for r in (_project_path(root/'runs')).glob('*') if (r/'converted/source_player_runtime_report.json').exists()
                              and read(r/'converted/source_player_runtime_report.json').get('mc_scheduler_ready')]
                if not candidates and (a.resume_source or a.resume_assembly):
                    candidates=[r for r in (_project_path(root/'runs')).glob('*') if (r/'animation_research/player_decoded/decode_report.json').exists()
                                and (r/'converted/material_report.json').exists()]
                if candidates:
                    published=read(_project_path(root/'latest.json'),{})
                    current=_project_path(Path(published['root'])) if published.get('root') else None
                    prior = current if installed and current in candidates else max(candidates, key=lambda r: (r/'converted').stat().st_mtime)
                    work = _project_path(root/'runs'/job)
                    for folder in ('source', 'converted', 'animation_research'):
                        if (prior/folder).exists():
                            shutil.copytree(prior/folder, work/folder)
                    write(work/'api_inventory.json', item)
                    result = app.jobs.resume_source_direct(job, root, item, bindings_only=not (a.resume_source or a.resume_assembly),assembly_only=a.resume_assembly)
                    row.update(status='completed', stage='完成', result=result)
                else:
                    row['status'] = 'queued'
                    app.jobs.run(job)
            except Exception as error:
                row.update(status='failed', failed_stage=row['stage'], error=str(error))
            row['finished'] = time.time()
            app.jobs.save(row)
            results.append({k:v for k,v in row.items() if k!='logs'})
            write(a.state/'results.json', results)
            print(f"END {ident} {row['status']} {row.get('error','')}", flush=True)
    finally:
        app.jobs.pool.shutdown(wait=True)


if __name__ == '__main__':
    main()
