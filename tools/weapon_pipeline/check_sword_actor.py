"""Independent source/profile/retiming audit for original sword actor movement."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import subprocess
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from source_sword_holding import raw_path
from source_sword_actor import compile_actor
from inspect_clips import inspect


def check(player,output,repo,stage,oracle):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from decode_latest import LatestRuntime
    player,output,repo,stage,oracle=map(Path,(player,output,repo,stage,oracle))
    proof=read(output/'all-action-trajectories.json');runtime=LatestRuntime(player,'80C3AC72','80C3ABDE',oracle)
    count=0;worst=0
    for tag,clip in proof['clips'].items():
        raw=raw_path(player,tag).read_bytes();header=inspect(raw,tag)
        contract,trajectory=compile_actor(runtime,raw,header)
        assert sha(raw)==clip['source_sha256'] and contract==clip['contract']
        if contract:
            count+=trajectory['fractional_native_samples_checked'];worst=max(worst,trajectory['linear_interpolation_max_error_metres'])
        else:assert trajectory['pointer']==0 and header['composition_mode_raw']==2
    resources=[]
    for item in (1270948323,3487253372,3366545721):
        paths=[base/side/'destiny2_gunpack/data/guns'/f'weapon_{item}_data.json' for base in (_project_path(repo/'src/main/resources'),stage) for side in ('assets','data')]
        profiles=[read(path) for path in paths];assert all(p==profiles[0] for p in profiles)
        for key,action in profiles[0]['source_sword']['actions'].items():
            tag=action['clip'][7:].upper();assert action.get('actor_trajectory')==proof['clips'][tag]['contract']
            assert abs(action['duration_seconds']-proof['clips'][tag]['trajectory']['duration_seconds'])<1e-9
        resources.extend(dict(path=str(path),sha256=sha(path.read_bytes())) for path in paths)
    for name,preserved in proof['preserved_animation_resources'].items():
        assert preserved
        p=_project_path(repo/'src/main/resources/assets/destiny2mod/guardian_animations/swords'/name)
        assert p.exists()
        # Original control tracks stay actor-relative. There is no root-motion
        # track for a renderer to accidentally apply a second time.
        tracks=read(p)['tracks'];assert not any(k.startswith('actor.') for k in tracks)
    argfile=_project_path(repo/'build/requested-weapons-20261006/sword-runtime-check/javac.args')
    args=argfile.read_text().splitlines();classpath=args[args.index('-classpath')+1].strip('"')
    java=_project_path(repo/'tools/weapon_pipeline/checks/SourceSwordActorChecks.java')
    sources=[_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/combat/SourceSwordProfile.java'),_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/combat/SourceSwordTimeline.java'),java]
    javac=output/'audit-javac.args';javac.write_text('\n'.join(['-proc:none','-encoding','UTF-8','-classpath','"'+classpath+'"','-d','"'+(output/'audit-classes').as_posix()+'"',*['"'+s.as_posix()+'"' for s in sources]])+'\n')
    subprocess.run(['javac','@'+str(javac)],check=True,cwd=repo)
    run=output/'audit-java.args';run.write_text('\n'.join(['-classpath','"'+(output/'audit-classes').as_posix()+';'+classpath+'"','SourceSwordActorChecks','"'+repo.as_posix()+'"','"'+output.as_posix()+'"'])+'\n')
    subprocess.run(['java','@'+str(run)],check=True,cwd=repo)
    report=dict(status='PASS',original_raw_clips=len(proof['clips']),actor_trajectories=7,absent_additive_trajectories=6,
        native_fractional_samples=count,native_linear_interpolation_max_error_metres=worst,
        retiming=read(output/'java-numeric-audit.json'),resources=resources,
        preserved_animation_resource_count=len(proof['preserved_animation_resources']),
        latest_executable_parity_verified=False,ik_applied=False,actual_client_collision_verified=False)
    write(output/'numeric-acceptance.json',report);print(report['status'],count,'native samples;',report['retiming'])


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ('player','output','repo','stage','oracle'):p.add_argument('--'+name,type=Path,required=True)
    a=p.parse_args();check(a.player,a.output,a.repo,a.stage,a.oracle)
