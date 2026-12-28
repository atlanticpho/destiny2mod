"""Replay this fixed three-converter skill batch and merge its editable projects.

Each invocation requires a new output root. Commands run sequentially, retain
their own outputs and logs, and stop on the first failure. This is conversion
orchestration, never Minecraft/Blockbench execution or completed-skill acceptance.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from datetime import datetime, timezone
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
SOURCE = 'art/abilities/d2_skills_245048_20261010'
FIRST = 'tools/destiny_skill_assets/latest/retarget_current_skill_batch.py'
GAMBLER = 'tools/destiny_skill_assets/latest/convert_current_gambler_casts.py'
BALL = SOURCE+'/batch_next/ball_lightning/convert_ball_lightning.py'
MERGE = 'tools/destiny_skill_assets/latest/merge_current_skill_batch_projects.py'
FIRST_RECIPE = SOURCE+'/batch_casts_20261011/run2/conversion_recipe.json'
CANONICAL_TEMPLATE = SOURCE+'/batch_casts_20261011/run2/conditional_skill_batch.bbmodel'
PINS = {
    FIRST:'c9859b5f4ed516c7a1dbd81a7d9fd2a9a32d04d7def1130d3dd7270f2a40cf04',
    GAMBLER:'3daeab1aa73eb64e37baf5b6d79829fb972a8d08ee5bb44bdc38b01785f37a7f',
    BALL:'5ac78bc289d0de5b1604d1b041b718b83f2e0f5caeb8270885e4ff04bddd9c4e',
    MERGE:'af223e751f10bcec94187eb5ec1ffb525b82af48e2dbed9b580d62a269ec1e53',
    FIRST_RECIPE:'1f87d8fff93c7d036929beba1c030662b77555a33cb7e435edd53bae0941ed4c',
    CANONICAL_TEMPLATE:'57fe81619b08b41118eb1707a09c035d9cd67e9fc1dad431a3f648d1f6fbb8bb',
    SOURCE+'/batch_next/ball_lightning/input_locks.json':'4da39f7d5570e92ebf903119b24f9026f67bc09f8067ad2c50910ccc4348c97b',
    SOURCE+'/source_lock_extended.json':'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
}


def now():
    return datetime.now(timezone.utc).isoformat()


def reference(path):
    path=_project_path(Path(path)).resolve()
    data=path.read_bytes()
    return dict(path=str(path),bytes=len(data),sha256=hashlib.sha256(data).hexdigest())


def write_index(path,record):
    # This is the sole evolving receipt inside the newly allocated output root.
    path.write_text(json.dumps(record,ensure_ascii=False,allow_nan=False,indent=2)+'\n',encoding='utf-8')


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',required=True,type=Path,help='Entirely new output root; existing directories are refused.')
    args=parser.parse_args()
    out=args.out.resolve()
    if out.exists():
        raise FileExistsError('Preserve existing output: '+str(out))
    out.mkdir(parents=True)
    index=out/'replay_index.json'
    logs=out/'logs'
    logs.mkdir()
    record=dict(status='started',started_utc=now(),tool=reference(__file__),python=sys.executable,
        source_version='245048.26.10.05.2202.v500_live.main',inputs=[],steps=[],
        Minecraft_executed=False,Blockbench_application_executed=False,production_modified=False,
        acceptance_completed=False,
        scope='Only the three fixed current source converters and project merge. Their conditional-source/coverage limits remain unchanged.',
        template_dependency=dict(canonical_template=str(_project_path(ROOT/CANONICAL_TEMPLATE)),
            rule='Gambler and Ball converters read their frozen canonical first-batch template. The fresh first-batch replay is a separate output; its path is not substituted into either frozen converter.'),
        limits=['No skill logic, native event timing, FP/TP binding or in-game validation is established by this replay.',
            'A80A and the three unassigned Gambler clips remain candidates; conversion does not approve variant selection.',
            'Converter source/default-context/auxiliary-stream limits and sparse coverage are preserved.',
            'Gambler/Ball may execute their bounded original offline math; no game or Blockbench application is launched.'])
    write_index(index,record)
    try:
        for relative,expected in PINS.items():
            actual=reference(_project_path(ROOT/relative))
            if actual['sha256']!=expected:
                raise ValueError('Frozen replay input differs: '+relative)
            record['inputs'].append(actual)
        first_out=out/'first_batch'
        gambler_out=out/'gambler'
        ball_out=out/'ball_lightning'
        merge_out=out/'merged'
        python=[sys.executable,'-X','utf8','-B']
        steps=[
            ('01_first_batch',FIRST,first_out,
                ['--recipe',str(_project_path(ROOT/FIRST_RECIPE)),'--out',str(first_out)],
                first_out/'output_index.json'),
            ('02_gambler',GAMBLER,gambler_out,['--out',str(gambler_out)],
                gambler_out/'output_index.json'),
            ('03_ball_lightning',BALL,ball_out,['--out',str(ball_out)],
                ball_out/'output_index.json'),
            ('04_merge',MERGE,merge_out,
                ['--base',str(gambler_out/'gambler_conditional_target_tp.bbmodel'),
                 '--append',str(ball_out/'ball_lightning_conditional_target_tp.bbmodel'),
                 '--out',str(merge_out)],merge_out/'merge_index.json'),
        ]
        env=os.environ.copy()
        env['PYTHONIOENCODING']='utf-8'
        for name,tool,child_out,arguments,child_index in steps:
            if child_out.exists():
                raise FileExistsError('Refuse to overwrite child output: '+str(child_out))
            command=python+[str(_project_path(ROOT/tool))]+arguments
            log=logs/(name+'.log')
            exit_path=logs/(name+'.exitcode.txt')
            step=dict(name=name,status='running',started_utc=now(),command=command,cwd=str(ROOT),
                tool=reference(_project_path(ROOT/tool)),output_directory=str(child_out),log=str(log),exitcode_file=str(exit_path))
            record['steps'].append(step)
            write_index(index,record)
            print(name,flush=True)
            try:
                with log.open('xb') as output:
                    result=subprocess.run(command,cwd=ROOT,env=env,stdout=output,stderr=subprocess.STDOUT,check=False)
                step['exit_code']=result.returncode
                with exit_path.open('x',encoding='ascii') as output:
                    output.write(str(result.returncode)+'\n')
            except Exception as error:
                step.update(status='launch_failed',exit_code=None,error=type(error).__name__+': '+str(error),ended_utc=now())
                if not exit_path.exists():
                    with exit_path.open('x',encoding='ascii') as output:
                        output.write('not_started\n')
                raise
            step.update(status='completed' if result.returncode==0 else 'failed',ended_utc=now(),log_receipt=reference(log))
            if child_index.is_file():
                step['child_index']=reference(child_index)
            write_index(index,record)
            if result.returncode!=0:
                record.update(status='stopped_after_failed_child',failed_step=name)
                raise RuntimeError(name+' returned '+str(result.returncode)+'; outputs/logs retained')
        record.update(status='fixed_conversion_replay_completed_not_acceptance',ended_utc=now(),
            first_batch_index=str(first_out/'output_index.json'),gambler_index=str(gambler_out/'output_index.json'),
            ball_lightning_index=str(ball_out/'output_index.json'),merge_index=str(merge_out/'merge_index.json'),
            merged_project=reference(merge_out/'guardian_skill_release_batch.bbmodel'),completed_commands=4)
    except Exception as error:
        if record['status']=='started':
            record['status']='rejected_or_stopped'
        record.update(error=type(error).__name__+': '+str(error),ended_utc=now())
        raise
    finally:
        write_index(index,record)
    print(json.dumps(dict(index=str(index),status=record['status'],
        project=record['merged_project']['path'],acceptance_completed=False)),flush=True)


if __name__=='__main__':
    main()
