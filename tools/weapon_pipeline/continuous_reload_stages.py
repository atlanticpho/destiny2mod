"""Compile owned continuous reload phases with final investment writers."""
import math
import struct
import numpy as np
from source_motion import read,sha,skeleton_rows
from source_gameplay import inspect
from source_translation_expressions import lower,evaluate
from export_animations import local_channels,runtime_number
from source_action_contract import compile_segmented_timing


def phase_definition(folder, source):
    """Match the reciprocal definition/instance, even inside a compound owner."""
    candidates=[]
    for tag in read(folder/'catalog.json')['items'][0]['resources']:
        path=folder/'raw'/(tag+'.bin')
        if not path.is_file():continue
        data=path.read_bytes()
        stamp=struct.pack('<II',int(tag,16),0x80802A47)
        pos=data.find(stamp)
        while pos>=0:
            body=struct.unpack_from('<Q',data,pos+8)[0]
            if body+324<=len(data) and struct.unpack_from('<IIQ',data,body)==(int(tag,16),0x80802A46,pos):
                candidates.append(dict(component=tag,sha256=sha(data),definition=body,
                    instance=pos,intro=struct.unpack_from('<f',data,body+320)[0]))
            pos=data.find(stamp,pos+8)
    phase,=candidates
    buf=(folder/'raw'/(source['component']+'.bin')).read_bytes()
    if (sha(buf)!=source['sha256'] or source['feed_offset']!=source['row_offset']+448
            or struct.unpack_from('<f',buf,source['feed_offset'])[0]!=source['feed_fraction']
            or not 0<source['feed_fraction']<=1 or not .05<=phase['intro']<=10):
        raise ValueError('Unverified continuous reload timing')
    return phase


def bind_chamber_stage(profile, timeline, state):
    """Mode 3 of 80802A46 uses chamber_1. Confirm the actual selection
    shares the same row before reusing a converted reload_exit clip."""
    if 'reload_end' not in timeline['actions']:
        return
    if timeline['actions']['reload_end']!='reload_exit':
        raise ValueError('Unsupported continuous end action')
    actions=profile['selectors']['actions']
    reload,=[r for r in actions if r['action_hash']=='BA850479']
    chamber,=[r for r in actions if r['action_hash']=='FACB2E5D']
    if ('chamber_1' not in chamber['names'] or 'reload_exit' not in reload['names']
            or any(chamber[k]!=reload[k] for k in ('selector_index','payload_offset','choices'))):
        raise ValueError('A distinct chamber animation needs its own conversion')
    chosen,=profile['action_evidence']['reload_end']['candidates']
    if not any(c['bank_row']==chosen['bank_row'] and c['clip']==chosen['clip']
               for group in chamber['choices'] for c in group):
        raise ValueError('Unowned chamber clip')
    frames=chosen['frames']
    if frames<=1 or abs((frames-1)/30-timeline['source_end_seconds'])>1e-6:
        raise ValueError('Chamber clock differs from the owned clip')
    # Only the first bulk output can override the mode-3 clock. The loop
    # scalar and the magazine-ready fraction do not drive this stage.
    override=state.get((3,0,-1,'811C9DC5',0))
    if override is not None and (override.get('op')!='constant' or
            not (override['value']==0 or .05<=override['value']<=10)):
        raise ValueError('Unresolved dynamic chamber duration')
    duration=override['value'] if override else None
    timeline['end_seconds']=duration or (frames-1)/30
    timeline['actions']['reload_end']='chamber_1'
    timeline['exit_policy']='Mode 3, actor state 4. MC uses authored time when no translated override is present.'
    timeline['exit_clock']=dict(action_hash='FACB2E5D',source_clip=chosen['clip'],frames=frames,
        property_offset=0xe0,translated_override=duration,live_property_verified=False)
    profile['action_contexts']['chamber_1']=profile['action_contexts'].pop('reload_exit')
    profile['action_evidence']['reload_end']['action']='chamber_1'


def attach(root,decoded,rig,profile,animations,data):
    proof=read(decoded/'selection.json')
    report=read(decoded/'decoded/decode_report.json')
    if report['failures']:raise ValueError('Incomplete stage conversion')
    source=root/'source'
    tag=read(root/'converted/player_motion_discovery.json')['resources']['skeleton']['tag']
    bones=skeleton_rows((source/'player_motion/raw'/(tag+'.bin')).read_bytes())
    evidence={}
    for alias,selection in proof.items():
        candidate,=selection['candidates']
        clip=candidate['clip']
        row,=[r for r in report['clips'] if r['tag']==clip]
        path=decoded/'decoded'/(clip+'.npz')
        if not (row['whole_clip_decoded'] and row['native_ik_applied'] and row['channels']==len(bones)
                and sha(path.read_bytes())==row['output_sha256']
                and sha((source/'player_motion/raw'/(clip+'.bin')).read_bytes())==row['sha256']
                and profile['context']==selection['context']):
            raise ValueError('Stage ownership or sample mismatch '+clip)
        with np.load(path) as z:
            channels,error,_=local_channels(z['object_poses'],bones,rig,rig['source_roles']['camera'])
        if not error<1e-5:raise ValueError('Stage coordinate error')
        times=np.arange(row['frames'])/30.
        animation=dict(loop=False,animation_length=float(times[-1]),
            bones={bone:{kind:{f'{times[i]:.7f}':[runtime_number(v) for v in value] for i,value in enumerate(samples)}
                for kind,samples in kinds.items()} for bone,kinds in channels.items()})
        key='native.'+clip.lower()
        animations[key]=animations[alias]=animation
        profile['action_contexts'][selection['action']]={}
        profile['required_clips']=sorted(set(profile['required_clips'])|{key})
        profile['action_evidence'][alias]=selection
        evidence[alias]=dict(tag=clip,frames=row['frames'],channels=row['channels'],error=float(error),
                             sha256=row['sha256'],decoded=row['output_sha256'])
    for action in ['reload_empty','reload_full']:profile['action_contexts'].pop(action,None)
    for alias in ['reload_empty','reload_tactical']:
        profile['action_evidence'].pop(alias,None)
        animations.pop(alias,None)
    timing=data['source_reload_timing']
    provenance=timing['source']
    completion=timing.pop('completion')
    phase=phase_definition(source,completion)
    owner,=[o for o in inspect(root,read(root/'api_inventory.json'))['owners'] if o['tag']==provenance['component']]
    group,=[g for g in owner['groups'] if g['hash']==provenance['group']]
    if not owner['reload_interface']['reciprocal_reference_verified'] or owner['sha256']!=provenance['sha256']:
        raise ValueError('Reload translation mismatch')
    state,writers=lower(owner,group)
    count=(1,3,-1,'811C9DC5',0)
    rounds=state[count]
    if rounds['op']!='constant' or not 1<=rounds['value']<=8 or not float(rounds['value']).is_integer():
        raise ValueError('Unsupported per-phase feed')
    evidence.update(round_writer=writers[count],phase=phase,content=completion)
    investment=timing['base']+sum(s['values'][s['initial']] for s in timing['slots'])
    for kind,index in [('empty',2),('tactical',1)]:
        key=(3,index,-1,'811C9DC5',0)
        expr=state[key]
        curve=expr
        if expr['op']=='multiply':
            curve,multiplier=expr['args']
            if multiplier['op']!='constant':raise ValueError('Dynamic loop multiplier')
        if (curve['op']!='curve' or curve['stat']!='4188031367' or 'fixed_input' in curve
                or curve['values']!=timing[kind] or curve['minimum']!=timing['minimum'] or curve['maximum']!=timing['maximum']):
            raise ValueError('Cannot fold reload expression')
        timing[kind]=[evaluate(expr,{'4188031367':curve['minimum']+j*(curve['maximum']-curve['minimum'])/(len(curve['values'])-1)})
                      for j in range(len(curve['values']))]
        evidence[kind]=dict(expression=expr,writer=writers[key],seconds=evaluate(expr,{'4188031367':investment}))
    if timing['empty']!=timing['tactical']:raise ValueError('Separate loop modes required')
    timeline=compile_segmented_timing(proof,animations)
    loop=evidence['empty']['seconds']
    timeline.update(schema=2,rounds_per_loop=int(rounds['value']),source_intro_seconds=timeline['intro_seconds'],
        source_loop_seconds=timeline['loop_seconds'],source_end_seconds=timeline['end_seconds'],
        intro_seconds=phase['intro'],loop_seconds=loop,feed_fraction=completion['feed_fraction'],
        feed_seconds=completion['feed_fraction']*loop,phase_clock='native_independent',
        feed_policy='MC server uses original loop fraction and final round output',
        exit_policy='MC adapter uses authored exit clip length when present',
        rounds_source=dict(component=owner['tag'],group=group['hash'],sha256=owner['sha256'],
            inventory_hash=provenance['inventory_hash'],offset=writers[count]['offset']))
    timing['policy']='final translated continuous-loop seconds with equipped socket investments'
    profile['segmented_reload']=data['segmented_reload']=timeline
    bind_chamber_stage(profile,timeline,state)
    full=timeline['intro_seconds']+math.ceil(data['ammo_amount']/timeline['rounds_per_loop'])*loop+timeline['end_seconds']
    for k in ('feed','cooldown'):data['reload'][k]=dict(empty=full,tactical=full)
    evidence['timeline']=timeline
    return evidence

