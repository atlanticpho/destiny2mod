"""Upgrade an existing owned player-motion run without rebuilding its mesh.

The old specialized export is not a substitute for a source player selector.
Check-only validates the real source inputs and performs no writes or decoding.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
from source_motion import read,sha


def plan(root,slug,directory=None,bind=False):
    root=_project_path(Path(root))
    metadata=_project_path(root/'converted/player_motion_discovery.json')
    selectors=list((_project_path(root/'converted/native')).glob('*_player_selectors.json'))
    if not metadata.is_file() or len(selectors)!=1:
        raise ValueError('Existing export lacks owned player source metadata; run the source motion stage first (先运行原始玩家动作阶段)')
    from source_ads_fire_native import selection
    from source_ads_reference import load_reference
    chosen=selection(root);reference=load_reference(root)
    clips=[]
    for choice in chosen.get('choices',[]):
        path=_project_path(root/'source/player_motion/raw'/f"{choice['clip']}.bin")
        if not path.is_file():raise ValueError('Missing original ADS clip; run the source motion stage first: '+str(path))
        digest=sha(path.read_bytes())
        if digest!=chosen['source_sha256'].get(choice['clip']):raise ValueError('Changed owned ADS clip: '+str(path))
        clips.append(dict(tag=choice['clip'],sha256=digest))
    out=_project_path(Path(directory)) if directory else _project_path(root/'converted/first_person')
    if directory is None and not (out/'rig.json').exists():out=_project_path(root/'converted')
    if bind:
        for path in (out/'rig.json',out/'animations'/f'{slug}.animation.json',out/'native'/f'{slug}_runtime.json'):
            if not path.is_file():raise ValueError('Source ADS binding needs the assembled player runtime: '+str(path))
    return dict(schema=1,root=str(root),weapon=slug,source_ready=True,source_selection_status=chosen['status'],
        source_clips=clips,reference_policy=reference.evidence['policy'],converted_directory=str(out),
        metadata_files=[str(metadata),str(selectors[0])],bind=bind,model_and_blockbench_modified=False)


def resume(root,slug,oracle,directory=None,bind=False,check_only=False):
    result=plan(root,slug,directory,bind)
    if check_only:return dict(result,check_only=True,decoded=False,bound=False)
    if oracle is None:raise ValueError('Source ADS resume needs --oracle-directory')
    from source_ads_fire_native import prepare,prepare_runtime,build
    prepare(root,oracle);prepare_runtime(root,oracle)
    result.update(check_only=False,decoded=True,bound=False)
    if bind:
        report=build(root,slug,_project_path(Path(result['converted_directory'])))
        result.update(bound=True,source_dispatch_status=report['status'])
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path)
    p.add_argument('--weapon',required=True);p.add_argument('--oracle-directory',type=Path)
    p.add_argument('--converted-directory',type=Path);p.add_argument('--bind',action='store_true')
    p.add_argument('--check-only',action='store_true');a=p.parse_args()
    import json
    print(json.dumps(resume(a.root,a.weapon,a.oracle_directory,a.converted_directory,a.bind,a.check_only),ensure_ascii=False,indent=2))
