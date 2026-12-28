"""Compile any decoded player action table for the shared Java selector runtime.

No weapon family, clip ID, fixed dimension defaults or fixed required action list.
This exports an executable selection library, not an invented complete scheduler.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
from pathlib import Path
from source_motion import read,write,sha
from player_motion import conditional_choices


def compile_library(selectors,animations):
    context={int(k):v for k,v in selectors['source_context'].items()}
    registry={int(k):v for k,v in selectors['token_registry'].items()}
    available=set(animations);actions=[];cases=[];seen=set()
    for action in selectors['actions']:
        key=action['action_hash']
        if key in seen:raise ValueError('Duplicate source action '+key)
        seen.add(key)
        variants=[]
        for variant in conditional_choices(action,context,registry):
            choices=variant.get('choices')
            missing=sorted({'native.'+c['clip'].lower() for c in choices or []}-available)
            status='unresolved_condition' if choices is None else 'source_empty' if not choices else 'missing_clips' if missing else 'selectable'
            variants.append(dict(**variant,status=status,missing_clips=missing))
            cases.append(dict(action_hash=key,context={**{str(k):v for k,v in context.items()},**variant['runtime_conditions']},
                choices=choices,missing_clips=missing,status=status))
        actions.append(dict(action_hash=key,names=action.get('names',[]),variants=variants))
    library=dict(schema=1,contract='source_action_library_v1',
        selectors={k:copy.deepcopy(selectors[k]) for k in ('actions','token_registry')},
        source_context={str(k):v for k,v in context.items()},available_clips=sorted(available),
        selection_only=True,original_scheduler_recovered=False)
    counts={status:sum(v['status']==status for a in actions for v in a['variants'])
            for status in ('selectable','missing_clips','source_empty','unresolved_condition')}
    report=dict(schema=1,actions=actions,action_count=len(actions),branches=sum(counts.values()),branch_counts=counts,
        conditional_dimensions=sorted({k for a in actions for v in a['variants'] for k in v['runtime_conditions']},key=int),
        weapon_family_required=False,runtime_input_defaults_invented=False,
        runtime_scheduler_ready=False,playable_weapon_ready=False,
        remaining=['MC event to source action and runtime dimension bindings',
                   'Shared/additive source clips and complete candidate groups',
                   'State timing, interruption and in-game validation'])
    return library,report,cases


def build(root,slug):
    root=_project_path(Path(root));out=_project_path(root/'converted')
    path=out/'native'/f'{slug}_player_selectors.json';selectors=read(path)
    fingerprints={}
    for field in ('source','bank','registry_source'):
        tag=selectors[field];raw=_project_path(root/'source/player_motion/raw'/f'{tag}.bin')
        if not raw.is_file() or sha(raw.read_bytes())!=selectors['source_sha256'].get(tag):
            raise ValueError('Source action bytes missing or changed: '+tag)
        fingerprints[tag]=sha(raw.read_bytes())
    animation=out/'first_person/animations'/f'{slug}_native.animation.json'
    assembly=read(out/'player_assembly_report.json')
    available=read(animation)['animations'] if assembly.get('mc_arm_proxies') and animation.exists() else {}
    library,report,cases=compile_library(selectors,available)
    library.update(source_sha256=fingerprints,selector_manifest_sha256=sha(path.read_bytes()),
                   animation_sha256=sha(animation.read_bytes()) if available else None)
    report.update(source_bytes_verified=True,available_clips=len(available))
    destination=out/'first_person/native'
    write(destination/f'{slug}_action_library.json',library)
    write(destination/f'{slug}_action_cases.json',cases)
    write(out/'source_action_library_report.json',report)
    print({k:report[k] for k in ('action_count','branches','branch_counts','available_clips','runtime_scheduler_ready')})
    return report


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('root',type=Path);parser.add_argument('--weapon',required=True)
    args=parser.parse_args();build(args.root,args.weapon)
