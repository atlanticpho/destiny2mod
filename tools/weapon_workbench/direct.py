"""Run fresh direct export or isolated source-player completion without HTTP."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
from pathlib import Path
import sqlite3
import time
import uuid
from .server import App
from .catalog import read
from tools.weapon_pipeline.weapon_capabilities import direct_route
from .jobs import require_current_pose_job


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('inventory_hash',type=int)
    parser.add_argument('--repo',type=Path,default=_project_path(Path(__file__)).resolve().parents[2])
    parser.add_argument('--catalog',type=Path,required=True,help='Existing API catalog.sqlite3; read-only input')
    parser.add_argument('--state',type=Path,help='New isolated job state directory')
    parser.add_argument('--settings',type=Path,help='Optional tool paths JSON')
    parser.add_argument('--kind',choices=['direct','source_runtime','source_package'],default='direct')
    parser.add_argument('--prepare-only',action='store_true',help='Fresh strict source conversion only; resume with --resume-bindings to install/build serially')
    parser.add_argument('--resume-prepare',action='store_true',help='Retry early source preparation within the same isolated latest-resource job')
    parser.add_argument('--resume-package',action='store_true',help='Retry failed packaging/install/build in --state; retain this run\'s fresh conversion')
    parser.add_argument('--resume-source',action='store_true',help='Retry source-player completion of a failed fresh direct run, verifying cached source samples')
    parser.add_argument('--resume-bindings',action='store_true',help='Verify existing source runtime, then retry mounts/audio/effects/package/build')
    args=parser.parse_args();job=uuid.uuid4().hex[:12]
    # Includes all resume modes. Reject before creating state, copying catalogs,
    # marking a historical job running, or reusing converted pose caches.
    require_current_pose_job(args.kind)
    if args.prepare_only and (args.kind!='direct' or args.resume_package or args.resume_source or args.resume_bindings or args.resume_prepare):
        raise ValueError('Prepare-only requires a new direct source run')
    state=args.state or _project_path(args.repo/'build/direct-export'/job)
    if args.resume_package or args.resume_source or args.resume_bindings or args.resume_prepare:
        if sum((args.resume_package,args.resume_source,args.resume_bindings,args.resume_prepare))!=1:raise ValueError('Choose one resume stage')
        if args.kind!='direct':raise ValueError('Package resume only applies to direct export')
        if not args.state or not (state/'catalog.sqlite3').is_file():raise ValueError('Resume requires the existing isolated --state')
    else:
        if state.exists():raise ValueError('Use a new state directory')
        state.mkdir(parents=True)
        with sqlite3.connect(args.catalog.resolve().as_uri()+'?mode=ro',uri=True) as source,sqlite3.connect(state/'catalog.sqlite3') as target:source.backup(target)
    app=App(args.repo,state)
    try:
        if args.settings:app.save_settings(json.loads(args.settings.read_text(encoding='utf-8-sig')))
        item=app.catalog.get(args.inventory_hash)
        if args.kind=='direct' and not direct_route(item):raise ValueError('Unsupported trigger/munition category')
        original=app.jobs.log
        def log(job,message):original(job,message);print(message,flush=True)
        app.jobs.log=log
        if args.resume_prepare:
            candidates=[r for r in app.jobs.rows.values() if r['kind']=='direct' and r['weapon']==args.inventory_hash and r['status']=='failed']
            if len(candidates)!=1:raise ValueError('No unique failed preparation in this state')
            row=candidates[0];job=row['id'];row.update(status='running',resumed_at=time.time());app.jobs.save(row)
            try:
                result=app.jobs.source_convert(job,app.jobs.root(args.inventory_hash),item,fresh=True,publish=False,strict=True,resume_prepare=True)
                row.update(status='prepared',stage='原始资源就绪，待装配与构建',result=result,finished=time.time())
                row.pop('error',None);row.pop('failed_stage',None)
            except Exception as error:
                row.update(status='failed',failed_stage=row['stage'],error=str(error),finished=time.time())
            app.jobs.save(row)
        elif args.resume_source or args.resume_bindings:
            if not direct_route(item):raise ValueError('Source resume requires a supported direct route')
            candidates=[r for r in app.jobs.rows.values() if r['kind']=='direct' and r['weapon']==args.inventory_hash and r['status'] in ('failed','prepared')]
            if len(candidates)!=1:raise ValueError('No unique failed source direct run in this state')
            row=candidates[0];job=row['id'];row.update(status='running',resumed_at=time.time());app.jobs.save(row)
            try:
                saved_item=read(app.jobs.root(args.inventory_hash)/'runs'/job/'api_inventory.json')
                if not saved_item or saved_item.get('hash')!=args.inventory_hash:raise ValueError('Source resume inventory identity mismatch')
                result=app.jobs.resume_source_direct(job,app.jobs.root(args.inventory_hash),saved_item,bindings_only=args.resume_bindings)
                row.update(status='completed',stage='完成',result=result,finished=time.time())
                row.pop('error',None);row.pop('failed_stage',None)
            except Exception as error:
                row.update(status='failed',failed_stage=row['stage'],error=str(error),finished=time.time())
            app.jobs.save(row)
        elif args.resume_package:
            candidates=[r for r in app.jobs.rows.values() if r['kind'] in ('direct','source_package') and r['weapon']==args.inventory_hash and r['status']=='failed'
                and r.get('failed_stage') in ('转换公共奔跑准星资源','生成独立资源目录，合并原始准星与共享贴图并检查完整引用','安装本次全新生成的资源目录','构建包含本次直出武器的 MOD')]
            if len(candidates)!=1:raise ValueError('No unique failed direct package job in this state')
            row=candidates[0];job=row['id'];root=app.jobs.root(args.inventory_hash)
            report_name='source_direct_pipeline_report.json'
            result=read(_project_path(root/'runs'/job/'converted'/report_name))
            if not result or result.get('blockers') or not result.get('base_combat_package'):raise ValueError('Missing converted combat package')
            row.update(status='running',resumed_at=time.time());app.jobs.save(row)
            try:
                result=app.jobs.finish_direct(job,root,item,result)
                if result.get('source_package'):app.jobs.publish_source_package(root,result)
                row.update(status='completed',stage='完成',result=result,finished=time.time())
                row.pop('error',None);row.pop('failed_stage',None)
            except Exception as error:
                row.update(status='failed',failed_stage=row['stage'],error=str(error),finished=time.time())
            app.jobs.save(row)
        elif args.prepare_only:
            row=dict(id=job,kind='direct',weapon=args.inventory_hash,status='running',stage='准备原始资源',created=time.time(),logs=[],result=None)
            app.jobs.rows[job]=row;app.jobs.save(row)
            try:
                result=app.jobs.source_convert(job,app.jobs.root(args.inventory_hash),item,fresh=True,publish=False,strict=True)
                row.update(status='prepared',stage='原始资源就绪，待装配与构建',result=result,finished=time.time())
            except Exception as error:
                row.update(status='failed',failed_stage=row['stage'],error=str(error),finished=time.time())
            app.jobs.save(row)
        else:
            app.jobs.rows[job]=dict(id=job,kind=args.kind,weapon=args.inventory_hash,status='queued',stage='等待执行',created=time.time(),logs=[],result=None)
            app.jobs.save(app.jobs.rows[job]);app.jobs.run(job)
        row=app.jobs.rows[job]
        print(json.dumps({k:v for k,v in row.items() if k!='logs'},ensure_ascii=False,indent=2))
        return 0 if row['status'] in ('completed','prepared') else 1
    finally:app.jobs.pool.shutdown(wait=True)


if __name__=='__main__':raise SystemExit(main())
