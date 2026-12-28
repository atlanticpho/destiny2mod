"""Attempt every catalog weapon in a rarity tier; retain each failure and its log."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import json
from pathlib import Path
import sqlite3
import time
import uuid
from .server import App
from .catalog import write,read
from tools.weapon_pipeline.weapon_capabilities import direct_route
from .jobs import require_current_pose_job


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--repo',type=Path,default=_project_path(Path(__file__)).resolve().parents[2])
    p.add_argument('--catalog',type=Path,required=True)
    p.add_argument('--settings',type=Path,required=True)
    p.add_argument('--state',type=Path,required=True)
    p.add_argument('--tier',type=int,default=3)
    p.add_argument('--resume',action='store_true')
    a=p.parse_args()
    require_current_pose_job('direct')
    if a.state.exists() and not a.resume:raise ValueError('Use new batch state or --resume')
    a.state.mkdir(parents=True,exist_ok=True)
    if not (a.state/'catalog.sqlite3').exists():
        with sqlite3.connect(a.catalog.resolve().as_uri()+'?mode=ro',uri=True) as src,sqlite3.connect(a.state/'catalog.sqlite3') as dst:src.backup(dst)
    app=App(a.repo,a.state);app.save_settings(read(a.settings))
    with app.catalog.connect() as db:
        ids=[int(r[0]) for r in db.execute('SELECT hash FROM weapons WHERE tier=? ORDER BY type,hash',(a.tier,))]
    report=read(a.state/'batch_report.json',dict(schema=1,tier=a.tier,total=len(ids),started=time.time(),weapons=[]))
    done={r['inventory_hash'] for r in report['weapons']}
    try:
        for ident in ids:
            if ident in done:continue
            item=app.catalog.get(ident);job=uuid.uuid4().hex[:12]
            row=dict(inventory_hash=ident,name=item['english_name'],type=item['type'],job=job)
            print('START',len(report['weapons'])+1,'/',len(ids),ident,item['english_name'],flush=True)
            if not direct_route(item):
                row.update(status='unsupported',stage='admission',error='MC trigger/munition route not implemented')
            else:
                app.jobs.rows[job]=dict(id=job,kind='direct',weapon=ident,status='queued',stage='等待执行',created=time.time(),logs=[],result=None)
                app.jobs.save(app.jobs.rows[job]);app.jobs.run(job)
                result=app.jobs.rows[job]
                row.update(status=result['status'],stage=result.get('failed_stage',result['stage']),
                    error=result.get('error'),result=result.get('result'),log=str(app.jobs.directory/(job+'.log')))
                if result['status']=='failed':
                    row['error_tail']=result['logs'][-18:]
                work=app.jobs.root(ident)/'runs'/job
                row['run_root']=str(work)
                runtime=read(work/'converted/source_player_runtime_report.json',{})
                exported=read(work/'direct_export_report.json',{})
                row.update(source_animation_ready=runtime.get('mc_scheduler_ready',False),
                    resource_closed=exported.get('resource_closed',False),
                    installed=exported.get('installed',False),build=exported.get('build',False))
            report['weapons'].append(row)
            report['counts']=dict(collections.Counter(r['status'] for r in report['weapons']))
            report['finished']=time.time() if len(report['weapons'])==len(ids) else None
            write(a.state/'batch_report.json',report)
            print('RESULT',ident,row['status'],row.get('stage'),flush=True)
        print(json.dumps(report['counts']),flush=True)
    finally:app.jobs.pool.shutdown(wait=True)

if __name__=='__main__':main()
