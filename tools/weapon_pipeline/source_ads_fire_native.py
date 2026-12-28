"""Export the owned iron_sight_fire action instead of rebasing a hip shot.

E30F60/E2FDD0/E32E10 select this separate action and transfer normalized phase.
Sampling uses the original compatible compositor, including its rig group
filtering. The complete dynamic additive-layer schedule is exported separately.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
from pathlib import Path
import numpy as np
from decode_action_selectors import fnv
from player_motion import conditional_choices
from source_motion import read, write, sha
from inspect_clips import inspect


def selection(root):
    root=_project_path(Path(root))
    paths=list((_project_path(root/'converted/native')).glob('*_player_selectors.json'))
    if len(paths)!=1:raise ValueError('Expected one owned player selector')
    selectors=read(paths[0])
    for field in ('source','bank','registry_source'):
        tag=selectors[field]
        if sha((_project_path(root/'source/player_motion/raw'/(tag+'.bin'))).read_bytes())!=selectors['source_sha256'].get(tag):
            raise ValueError('Changed owned ADS action table '+tag)
    rows=[a for a in selectors['actions'] if a['action_hash']==fnv('iron_sight_fire')]
    if not rows:return dict(status='absent',choices=[],selector_path=str(paths[0]))
    if len(rows)!=1:raise ValueError('Ambiguous iron_sight_fire action')
    registry={int(k):v for k,v in selectors['token_registry'].items()}
    context={int(k):v for k,v in selectors['source_context'].items()}
    variants=conditional_choices(rows[0],context,registry)
    if any(v.get('choices') is None for v in variants):
        raise ValueError('ADS firing has an unresolved source branch; partial selection cannot be published')
    resolved=[v for v in variants if v.get('choices')]
    if not resolved:
        raise ValueError('Owned iron_sight_fire exists but its source conditions do not resolve')
    signatures={tuple((c['clip'],c['weight']) for c in v['choices']) for v in resolved}
    if len(signatures)!=1:
        # Keep the same intact branch as the already compiled hip-fire action.
        # Bow fire/ADS tables, for example, share dimension 19. Its original
        # runtime assignment is opaque; do not rename it charge or magazine.
        # The MC scheduler has an explicit per-action context and both views
        # must consume that same selected context, not choose unrelated poses.
        # Sampling precedes runtime compilation. Export every owned candidate
        # now, and bind the common live context at build(), when the scheduler
        # exists. This also avoids invalidating the sample cache during build.
        choices=[]
        for variant in resolved:
            for choice in variant['choices']:
                if choice not in choices:choices.append(choice)
        return dict(status='resolved',choices=choices,variants=variants,
            action=copy.deepcopy(rows[0]),context=selectors['source_context'],
            selector_path=str(paths[0]),source_sha256=selectors['source_sha256'],
            source_action_hash=fnv('iron_sight_fire'),mc_branch_policy='same opaque context as owning hip-fire action',
            requires_fire_context=True,native_input_assignment_recovered=False)
    # Retain an intact source branch. Current exports have a single distinct
    # outcome; never use a similarly shaped weapon's action as a substitute.
    variant=resolved[0]
    return dict(status='resolved',choices=variant['choices'],variants=variants,
        action=copy.deepcopy(rows[0]),context={**selectors['source_context'],**variant['runtime_conditions']},
        selector_path=str(paths[0]),source_sha256=selectors['source_sha256'],
        source_action_hash=fnv('iron_sight_fire'))


def validate_pose_owner(root,report):
    """A clip hash alone cannot validate samples made using another rig."""
    from source_motion import skeleton_rows
    root=_project_path(Path(root));resources=read(_project_path(root/'converted/player_motion_discovery.json'))['resources']
    control=resources['control']['tag'];skeleton=resources['skeleton']['tag']
    control_bytes=(_project_path(root/'source/player_motion/raw'/(control+'.bin'))).read_bytes()
    skeleton_bytes=(_project_path(root/'source/player_motion/raw'/(skeleton+'.bin'))).read_bytes()
    for row in report['clips']:
        p=row['provenance']['rig_provenance']
        if (p['rig'],p['skeleton'],p['rig_sha256'],p['skeleton_sha256'])!=(control,skeleton,sha(control_bytes),sha(skeleton_bytes)):
            raise ValueError('Source ADS pose cache belongs to changed control/skeleton bytes')
    if report['clips'] and report['skeleton']!=skeleton_rows(skeleton_bytes):
        raise ValueError('Source ADS pose cache skeleton description changed')


def prepare(root,oracle):
    """Cache source poses without modifying any model or existing animation."""
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from decode_latest import LatestRuntime
    from check_source_pose_layers_native import create,adapt_clip
    root=_project_path(Path(root));chosen=selection(root)
    destination=_project_path(root/'animation_research/ads_fire_decoded')
    destination.mkdir(parents=True,exist_ok=True)
    if chosen['status']=='absent':
        report=dict(selection=chosen,clips=[]);write(destination/'report.json',report);return report
    resources=read(_project_path(root/'converted/player_motion_discovery.json'))['resources']
    source=_project_path(root/'source/player_motion')
    rt=LatestRuntime(source,resources['control']['tag'],resources['skeleton']['tag'],_project_path(Path(oracle)))
    tags={c['clip'] for c in chosen['choices']}
    sources={tag:(source/'raw'/(tag+'.bin')).read_bytes() for tag in tags}
    stack=create(rt,(source/'raw'/(resources['control']['tag']+'.bin')).read_bytes(),sources)
    old=read(destination/'report.json') if (destination/'report.json').exists() else {}
    rows=[]
    for tag,data in sources.items():
        header=inspect(data,tag)
        if header['composition_mode_raw']!=0:raise ValueError('ADS base action is not an absolute pose')
        _,end=stack.matching_prefix(adapt_clip(data)[0])
        provenance=dict(source_sha256=sha(data),rig_provenance=rt.provenance,
            original_compositor=stack.provenance,accepted_controls=end+1,total_controls=rt.count)
        previous=next((c for c in old.get('clips',[]) if c['tag']==tag and c.get('provenance')==provenance),None)
        path=destination/(tag+'.npz')
        if previous and path.exists() and sha(path.read_bytes())==previous['samples_sha256']:
            rows.append(previous);continue
        times=np.linspace(0,1,(header['frames']-1)*4+1);poses=[]
        for phase in times:
            stack.begin();stack.append(0,1.,[(tag,float(phase)*(header['frames']-1),1.)]);stack.finalize()
            poses.append(rt.evaluate(stack.evaluate()))
        np.savez_compressed(path,object_poses=np.asarray(poses),normalized_times=times)
        rows.append(dict(tag=tag,frames=header['frames'],samples=len(times),samples_sha256=sha(path.read_bytes()),
                         provenance=provenance))
    report=dict(selection=chosen,clips=rows,skeleton=rt.skeleton_rows,
        source_base_action_only=True,full_dynamic_layers_applied=False)
    write(destination/'report.json',report)
    return report


def prepare_runtime(root,oracle):
    """Apply the existing holding coordinate contract; preserve raw samples."""
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from source_ads_reference import load_reference,prepare_poses
    from decode_latest import LatestRuntime
    from check_source_pose_layers_native import create,adapt_clip
    root=_project_path(Path(root));original=read(_project_path(root/'animation_research/ads_fire_decoded/report.json'))
    validate_pose_owner(root,original)
    reference=load_reference(root)
    adapter_sha=sha(_project_path(Path(__file__)).with_name('source_ads_reference.py').read_bytes())
    destination=_project_path(root/'animation_research/ads_fire_runtime_decoded')
    destination.mkdir(parents=True,exist_ok=True)
    previous=read(destination/'report.json') if (destination/'report.json').exists() else {}
    report=dict(schema=1,reference=reference.evidence,clips=[],mapping_implementation_sha256=adapter_sha,raw_source_samples_modified=False,
                source_base_action_only=True,full_dynamic_layers_applied=False)
    if not reference.requires_mapping:
        report['clips']=[dict(tag=c['tag'],source_samples_sha256=c['samples_sha256'],
                             source_provenance=c['provenance'],identity=True) for c in original['clips']]
        write(destination/'report.json',report);return report
    pending=[]
    for row in original['clips']:
        tag=row['tag'];path=destination/(tag+'.npz')
        old=next((c for c in previous.get('clips',[]) if c['tag']==tag),None)
        if (previous.get('reference')==reference.evidence and previous.get('mapping_implementation_sha256')==adapter_sha and old and
            old.get('source_samples_sha256')==row['samples_sha256'] and
            old.get('source_provenance')==row['provenance'] and path.exists() and
            sha(path.read_bytes())==old.get('runtime_samples_sha256')):
            report['clips'].append(old)
        else:pending.append(row)
    if pending:
        resources=read(_project_path(root/'converted/player_motion_discovery.json'))['resources'];source=_project_path(root/'source/player_motion')
        rt=LatestRuntime(source,resources['control']['tag'],resources['skeleton']['tag'],_project_path(Path(oracle)))
        sources={c['tag']:(source/'raw'/(c['tag']+'.bin')).read_bytes() for c in pending}
        stack=create(rt,(source/'raw'/(resources['control']['tag']+'.bin')).read_bytes(),sources)
        for row in pending:
            tag=row['tag'];data=sources[tag]
            if rt.provenance!=row['provenance']['rig_provenance']:
                raise ValueError('Source ADS evaluator changed; reprepare the original samples first')
            original_compositor=row['provenance']['original_compositor']
            if ({k:v for k,v in stack.provenance.items() if k!='source_sha256'}!=
                {k:v for k,v in original_compositor.items() if k!='source_sha256'}):
                raise ValueError('Source ADS compositor changed; reprepare the original samples first')
            if sha(data)!=row['provenance']['source_sha256']:raise ValueError('Source ADS clip changed before runtime mapping')
            if original_compositor['source_sha256'].get(tag)!=sha(data):raise ValueError('Source ADS compositor clip provenance changed')
            _,end=stack.matching_prefix(adapt_clip(data)[0]);times=np.linspace(0,1,row['samples']);controls=[]
            for phase in times:
                stack.begin();stack.append(0,1.,[(tag,float(phase)*(row['frames']-1),1.)]);stack.finalize()
                controls.append(stack.evaluate())
            poses,evidence=prepare_poses(root,rt,np.asarray(controls),end+1)
            path=destination/(tag+'.npz')
            np.savez_compressed(path,object_poses=poses,normalized_times=times)
            report['clips'].append(dict(tag=tag,source_samples_sha256=row['samples_sha256'],
                source_provenance=row['provenance'],identity=False,runtime_samples_sha256=sha(path.read_bytes()),
                reference_mapping=evidence))
    report['clips'].sort(key=lambda r:r['tag'])
    write(destination/'report.json',report);return report


def runtime_pose_channels(channels,times):
    """Serialize runtime pose numbers without the editor's two-decimal loss.

    Blockbench review serialization remains in export_blockbench/fixed_number.
    Runtime JSON uses numeric eight-decimal runtime_number and unchanged time keys.
    """
    from export_animations import runtime_number
    return {bone:{kind:{f'{times[i]:.7f}':[runtime_number(v)for v in value]
        for i,value in enumerate(values)}for kind,values in kinds.items()}
        for bone,kinds in channels.items()}


def build(root,slug,directory=None):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    from export_animations import local_channels
    from assemble_source_player import resolve_roles
    root=_project_path(Path(root));out=_project_path(Path(directory)) if directory else _project_path(root/'converted/first_person')
    report=read(_project_path(root/'animation_research/ads_fire_decoded/report.json'))
    validate_pose_owner(root,report)
    from source_ads_reference import load_reference
    reference=load_reference(root)
    runtime_report=read(_project_path(root/'animation_research/ads_fire_runtime_decoded/report.json'))
    if runtime_report['reference']!=reference.evidence:raise ValueError('ADS runtime holding reference changed')
    if runtime_report.get('mapping_implementation_sha256')!=sha(_project_path(Path(__file__)).with_name('source_ads_reference.py').read_bytes()):
        raise ValueError('ADS runtime coordinate adapter changed; reprepare its mapped samples')
    chosen=selection(root)
    if chosen!=report['selection']:raise ValueError('Source ADS selection changed after sampling')
    path=out/'native'/f'{slug}_runtime.json';runtime=read(path)
    animation_path=out/'animations'/f'{slug}.animation.json';document=read(animation_path)
    old_targets=set(runtime.get('mc_ads_fire_clips',{}).values())
    rig=read(out/'rig.json');bones=report.get('skeleton',[])
    roles=resolve_roles(bones,rig['source']) if bones else None
    targets=[];proof=[]
    for row in report['clips']:
        tag=row['tag'];sample_path=_project_path(root/'animation_research/ads_fire_decoded'/(tag+'.npz'))
        if sha(sample_path.read_bytes())!=row['samples_sha256']:raise ValueError('Changed source ADS pose cache')
        if sha((_project_path(root/'source/player_motion/raw'/(tag+'.bin'))).read_bytes())!=row['provenance']['source_sha256']:
            raise ValueError('Changed source ADS clip')
        mapped=next(c for c in runtime_report['clips'] if c['tag']==tag)
        if mapped['source_samples_sha256']!=row['samples_sha256'] or mapped['source_provenance']!=row['provenance']:
            raise ValueError('Runtime ADS pose mapping uses stale original samples')
        if not mapped['identity']:
            sample_path=_project_path(root/'animation_research/ads_fire_runtime_decoded'/(tag+'.npz'))
            if sha(sample_path.read_bytes())!=mapped['runtime_samples_sha256']:raise ValueError('Changed runtime ADS pose cache')
        elif reference.requires_mapping:raise ValueError('Required ADS holding reference mapping was omitted')
        poses=np.load(sample_path)['object_poses']
        channels,error,_=local_channels(poses,bones,rig,roles['camera'])
        if error>1e-5:raise ValueError('Source ADS conversion roundtrip failed')
        name='native.'+tag.lower();duration=(row['frames']-1)/30.;times=np.linspace(0,duration,len(poses))
        document['animations'][name]=dict(loop=False,animation_length=duration,
            bones=runtime_pose_channels(channels,times))
        targets.append(name);proof.append(dict(**row,runtime_roundtrip_error=error,runtime_reference=mapped))
    # This compact map is retained for installed-client audit tools. Runtime
    # selection uses the authored weighted ADS selector, not this first choice.
    mapping={('native.'+c['clip'].lower()):targets[0]
             for c in runtime['action_evidence']['shoot']['candidates']} if targets else {}
    if chosen['status']=='resolved':
        actions=runtime['selectors']['actions'];action=copy.deepcopy(chosen['action'])
        action['names']=list(dict.fromkeys(action.get('names',[])+['iron_sight_fire']))
        runtime['selectors']['actions']=[a for a in actions if a['action_hash']!=action['action_hash']]+[action]
        fixed=runtime['context']
        if any(k in fixed and fixed[k]!=v for k,v in chosen['context'].items()):
            raise ValueError('ADS source selection changes fixed weapon context')
        ads_context=chosen['context']
        if chosen.get('requires_fire_context'):
            fire={**fixed,**runtime.get('action_contexts',{}).get('fire',{})}
            compatible=[v for v in chosen['variants'] if v.get('choices')
                and all(fire.get(k)==token for k,token in v['runtime_conditions'].items())]
            signatures={tuple((c['clip'],c['weight']) for c in v['choices']) for v in compatible}
            if len(signatures)!=1:raise ValueError('ADS firing branches do not match the owned hip-fire context')
            ads_context={**fixed,**compatible[0]['runtime_conditions']}
        runtime.setdefault('action_contexts',{})['iron_sight_fire']={k:v for k,v in ads_context.items() if k not in fixed}
    runtime['mc_ads_fire_clips']=mapping
    runtime.pop('mc_ads_static_parts',None);runtime.pop('mc_ads_fire_evidence',None)
    runtime['source_ads_fire_dispatch']=dict(schema=1,action='iron_sight_fire',status=chosen['status'],
        time_policy='normalized_source_action_phase',weight_policy='scope; ordinary action multiplied by 1-scope only after successful replacement',
        native_functions=['00E30F60','00E2FDD0','00F527F0','00E32E10'],
        source_selection=chosen,clips=proof,scope_input='MC shared aiming progress',
        holding_reference=reference.evidence,
        original_ads_action_dispatch_recovered=True,full_dynamic_layers_applied=False)
    required=set(runtime['required_clips'])|set(targets)
    for old in old_targets:
        if old.startswith('mc_ads.'):
            required.discard(old);document['animations'].pop(old,None)
    runtime['required_clips']=sorted(required)
    from source_holding_parts import reconcile_existing_ads_holding
    reconcile_existing_ads_holding(document,runtime,rig)
    write(animation_path,document);write(path,runtime)
    return runtime['source_ads_fire_dispatch']
