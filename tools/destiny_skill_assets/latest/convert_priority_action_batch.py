"""Parallel independent native conversions, followed by one preserved BB merge.

Workers never edit runtime assets or the supplied user project. A stopped partial
conversion may be reused only when its source contract matches the exact route.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import json
import os
import subprocess
import sys
import time
from pathlib import Path
from collect_named_melee_actions import ROOT, ref, save


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    for name in ('routes','specs','base','out'):ap.add_argument('--'+name,type=Path,required=True)
    ap.add_argument('--reuse-partial',type=Path);ap.add_argument('--workers',type=int,default=4)
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    routes=json.loads(a.routes.read_bytes());base=json.loads(a.base.read_bytes());reused=[];done=set()
    if a.reuse_partial:
        for p in sorted((a.reuse_partial/'runtime').glob('*.json')):
            try:
                d=json.loads(p.read_bytes());contract=_project_path(Path(d['source_contract']['path']))
                if ref(contract)!=d['source_contract']:raise ValueError('Edited partial source contract')
                c=json.loads(contract.read_bytes());original=c['route']
                row,=[r for r in routes['routes'] if r['clip_hash']==d['source_clip']]
                if original!=row:raise ValueError('Partial conversion route differs')
                reused.append(dict(name=p.stem,inventory_hash=d['inventory_hash'],skill=d['skill'],runtime=ref(p),source_contract=ref(contract),
                    primary=c['primary'],samples=(c['source_frames']-1)*2+1,tracks=len(d['tracks']),metrics=None,reused_complete_runtime_from_stopped_batch=True))
                done.add(d['source_clip'])
            except Exception as e:
                print(json.dumps(dict(partial_not_reused=str(p),reason=str(e))),flush=True)
    pending=[r for r in routes['routes'] if r['clip_hash'] not in done]
    specs=json.loads(a.specs.read_bytes());processes=[]
    for i in range(max(1,min(a.workers,len(pending)))):
        folder=out/f'worker_{i:02d}';folder.mkdir();chunk=pending[i::a.workers]
        save(folder/'routes.json',dict(source_version=routes['source_version'],routes=chunk))
        save(folder/'specs.json',{str(r['inventory_hash']):specs[str(r['inventory_hash'])] for r in chunk})
        cmd=[sys.executable,'-X','utf8','-B',str(_project_path(ROOT/'tools/destiny_skill_assets/latest/convert_named_melee_batch.py')),
             '--routes',str(folder/'routes.json'),'--specs',str(folder/'specs.json'),'--base',str(a.base.resolve()),'--out',str(folder/'conversion')]
        log=(folder/'conversion.log').open('w',encoding='utf8')
        proc=subprocess.Popen(cmd,cwd=ROOT,stdout=log,stderr=subprocess.STDOUT,creationflags=getattr(subprocess,'CREATE_NO_WINDOW',0))
        processes.append((proc,folder,log))
    save(out/'running_workers.json',dict(pids=[p.pid for p,f,l in processes],routes=ref(a.routes),base=ref(a.base),reused=reused))
    print(json.dumps(dict(started_workers=len(processes),reused=len(reused),pending=len(pending))),flush=True)
    while any(p.poll() is None for p,f,l in processes):
        time.sleep(10)
        n=len(reused)+sum(len(list((f/'conversion/runtime').glob('*.json'))) for p,f,l in processes)
        print(json.dumps(dict(converted_files=n,total=len(routes['routes']))),flush=True)
    clips=list(reused);failures=[];worker_refs=[]
    for p,f,log in processes:
        log.close();index=f/'conversion/output_index.json'
        if p.returncode!=0 or not index.is_file():raise RuntimeError('Worker failed: '+str(f))
        d=json.loads(index.read_bytes());clips.extend(d['clips']);failures.extend(d['failures']);worker_refs.append(ref(index))
    sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline'))]
    import retarget_current_marksman_tp_candidate as body
    groups=body.target_groups(base,allow_weapon_socket=True);model=copy.deepcopy(base);seen=set()
    for entry in clips:
        if entry['name'] in seen:raise ValueError('Duplicate animation name')
        seen.add(entry['name']);d=json.loads(_project_path(Path(entry['runtime']['path'])).read_bytes())
        model['animations'].append(body.blockbench_animation(entry['name'],d,groups))
    bb=out/'guardian_skill_release_batch.bbmodel';save(bb,model)
    save(out/'output_index.json',dict(status='batch_converted_with_explicit_gaps' if failures else 'batch_converted',tool=ref(__file__),routes=ref(a.routes),base=ref(a.base),
        worker_indexes=worker_refs,clips=clips,failures=failures,blockbench=ref(bb),preserved_animations=len(base['animations']),total_animations=len(model['animations']),
        compiled=False,packaged=False,game_executed=False,Blockbench_executed=False))
    print(json.dumps(dict(converted=len(clips),failures=len(failures),blockbench=str(bb))),flush=True)


if __name__=='__main__':main()
