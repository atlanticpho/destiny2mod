"""Original control-layer fixtures and independent Java compositor parity.

Gameplay inputs are explicit probes. This tests the original 8-float control
composition before FK, including partial hip/ADS and unequal matching prefixes.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import json
import struct
import numpy as np
from source_motion import read, write
from source_activity_layers import ActivityAssets
from decode_latest import LatestRuntime
from check_source_pose_layers_native import create, adapt_clip
from inspect_clips import inspect


def expand_native_budget(runtime):
    # Two complete 77-control base sources plus additive sources exceed the
    # primitive oracle's 100k-instruction budget. No instruction is replaced.
    from native_original_oracle import BASE
    from unicorn.x86_const import UC_X86_REG_RSP,UC_X86_REG_RCX,UC_X86_REG_RDX,UC_X86_REG_R8,UC_X86_REG_R9,UC_X86_REG_RIP,UC_X86_REG_RAX
    o=runtime.oracle;u=runtime.u
    def call(rva,rcx,rdx,r8,r9,extra=b'',until=None):
        u.mem_write(o.STACK,struct.pack('<Q',o.STOP))
        if extra:u.mem_write(o.STACK+0x28,extra)
        for reg,value in ((UC_X86_REG_RSP,o.STACK),(UC_X86_REG_RCX,rcx),(UC_X86_REG_RDX,rdx),(UC_X86_REG_R8,r8),(UC_X86_REG_R9,r9)):u.reg_write(reg,value)
        stop=o.STOP if until is None else until
        u.emu_start(BASE+rva,stop,count=2000000,timeout=5000000)
        if u.reg_read(UC_X86_REG_RIP)!=stop:raise RuntimeError('Native compositor instruction budget exhausted')
        return u.reg_read(UC_X86_REG_RAX)
    o._call=call


def decode(runtime, raw, header, phase):
    """Decode stored components only; mask order is scale, quaternion, xyz."""
    runtime.oracle._load_source(raw)
    runtime.u.mem_write(runtime.CHANNELS, np.full((header['channels'], 8), np.nan, dtype='<f4').tobytes())
    masks = [sorted({i for b in header['blocks'] for i in b['channel_masks'][kind]}) for kind in range(3)]
    for block in header['blocks']:
        count = header['frames'] if block['dynamic'] else 1
        c = runtime.oracle.time_context(count, phase if count > 1 else 0.)
        runtime.u.mem_write(runtime.oracle.CONTEXT, struct.pack('<fiiI8f', c['frame_time'], c['first'], c['second'], 0,
            *([c['next_weight']]*4), *([c['first_weight']]*4)))
        for kind, ids in enumerate(block['channel_masks']):
            pointer = runtime.IDS + kind*4096
            if ids: runtime.u.mem_write(pointer, np.asarray(ids, dtype='<u2').tobytes())
            runtime.u.mem_write(runtime.RANGES+kind*24, struct.pack('<iiQQ', 0, len(ids)-1, len(ids), pointer))
        runtime.oracle._call(runtime.CODECS[block['codec']], runtime.oracle.SOURCE+block['offset'],
                            runtime.oracle.CONTEXT, runtime.RANGES, runtime.CHANNELS)
    values = np.frombuffer(runtime.u.mem_read(runtime.CHANNELS, header['channels']*32), dtype='<f4').reshape(-1, 8).copy()
    for kind, cols in enumerate(([7], [0,1,2,3], [4,5,6])):
        if not np.isfinite(values[np.ix_(masks[kind], cols)]).all(): raise ValueError('Declared component unwritten')
    return dict(controls=np.nan_to_num(values).tolist(), masks=masks)


def export(root, oracle, output):
    root = _project_path(Path(root)); assets = ActivityAssets(root); d = assets.discovery
    rt = LatestRuntime(_project_path(root/'source/player_motion'), d['control']['tag'], d['skeleton']['tag'], _project_path(Path(oracle)))
    expand_native_budget(rt)
    tags = ['80A8A16F', '80A8A179', '80A8A16D', '80A8ADCC']
    real_stack_path=_project_path(Path('build/ads-fire-live-blend-20261006/activity-layers/source-dispatched-stack.json'))
    real_stacks=read(real_stack_path)
    extra={s['source'] for e in real_stacks['experiments'] for frame in e['selected'] for l in frame['stack']['layers'] for s in l['sources']}
    raws = {tag: assets.load(tag) for tag in set(tags)|extra}
    stack = create(rt, assets.load(d['control']['tag']), raws)
    headers = {tag: inspect(raw, tag) for tag, raw in raws.items()}
    prefix = {tag: stack.matching_prefix(adapt_clip(raw)[0])[1]+1 for tag,raw in raws.items()}
    samples = {}; cases = []
    def source(tag, phase, weight):
        key = f'{tag}:{phase}'
        if key not in samples:
            samples[key] = dict(tag=tag, phase=phase, composition_mode=headers[tag]['composition_mode_raw'],
                accepted_controls=prefix[tag], **decode(rt, raws[tag], headers[tag], phase))
        return dict(sample=key, weight=weight)
    def check(name, layers):
        stack.begin()
        for l in layers:
            stack.append(l['id'], l['weight'], [(samples[s['sample']]['tag'],
                samples[s['sample']]['phase']*(headers[samples[s['sample']]['tag']]['frames']-1), s['weight']) for s in l['sources']], special=l.get('special',False))
        final = stack.finalize()
        cases.append(dict(name=name, layers=layers, original_finalized=final, expected=stack.evaluate().tolist()))
    for phase in (0., .13, .5, .97, 1.):
        for scope in (0., .1, .25, .5, .75, .9, 1.):
            base = dict(id=0,weight=1.,sources=[source(tags[0],phase,1-scope),source(tags[1],phase,scope)])
            hip, ads = (1-scope)**2, scope**2
            layer = dict(id=15,weight=hip+ads,sources=[source(tags[2],phase,hip),source(tags[3],phase,ads)])
            check(f'hip_ads_{scope}_{phase}', [base,layer])
            check(f'reverse_sources_{scope}_{phase}', [{**base,'sources':list(reversed(base['sources']))},
                {**layer,'sources':list(reversed(layer['sources']))}])
    for weight in (0., .00009, .0001, .00011, .25, .5, .99989, .9999, 1.):
        for mode in (0,1):
            check(f'outer_weight_mode{mode}_{weight}', [dict(id=15,weight=weight,sources=[source(tags[mode*2],.5,1.)])])
    for weights in ([1.,2.,3.],[0.,0.,1.],[1.,0.,0.],[0.,1.,0.],[.00001,.99999,0.]):
        check('sequential_'+str(weights),[dict(id=0,weight=1.,sources=[source(tags[0],p,w) for p,w in zip((0.,.5,1.),weights)])])
    for e in real_stacks['experiments']:
        for frame in e['selected']:
            layers=[]
            for row in frame['stack']['layers']:
                weights=[];remaining=1.
                for s in reversed(row['sources']):
                    weights.append(s['sequential_alpha']*remaining);remaining*=1-s['sequential_alpha']
                sources=[source(s['source'],s['frame_time']/max(1,headers[s['source']]['frames']-1),w)
                         for s,w in zip(row['sources'],reversed(weights))]
                layers.append(dict(id=row['id'],weight=row['weight'],special=bool(row['flags']&4),sources=sources))
            check(f"full_stack_{e['aim_weight_fixture']}_{frame['frame']}",layers)
    document=dict(schema=1,source_provenance=stack.provenance,rest=rt.rest.tolist(),samples=samples,cases=cases,
        native_functions=['10414B0','103F8D0','1043A00','1044FE0','103FBA0','103FCD0'],
        latest_executable_parity_verified=False,gameplay_inputs_are_explicit_probes=True)
    write(output, document); print('Exported',len(cases),'native composition fixtures')
    return document


def export_owned(document, oracle, output):
    """Cover every exported owned base/additive clip, including sparse tails."""
    root=_project_path(Path(document['root']));assets=ActivityAssets(root);d=assets.discovery
    rt=LatestRuntime(_project_path(root/'source/player_motion'),d['control']['tag'],d['skeleton']['tag'],_project_path(Path(oracle)))
    expand_native_budget(rt)
    tags=[c['tag'] for c in document['clips']];raws={t:assets.load(t) for t in tags}
    stack=create(rt,assets.load(d['control']['tag']),raws)
    headers={t:inspect(raw,t) for t,raw in raws.items()}
    prefix={t:stack.matching_prefix(adapt_clip(raw)[0])[1]+1 for t,raw in raws.items()}
    samples={};cases=[]
    def source(tag,phase,weight=1.):
        key=f'{tag}:{phase}'
        if key not in samples:samples[key]=dict(tag=tag,phase=phase,composition_mode=headers[tag]['composition_mode_raw'],
            accepted_controls=prefix[tag],**decode(rt,raws[tag],headers[tag],phase))
        return dict(sample=key,weight=weight)
    def check(name,layers):
        stack.begin()
        for l in layers:
            stack.append(l['id'],l['weight'],[(samples[s['sample']]['tag'],samples[s['sample']]['phase']*(headers[samples[s['sample']]['tag']]['frames']-1),s['weight']) for s in l['sources']])
        final=stack.finalize();cases.append(dict(name=name,layers=layers,original_finalized=final,expected=stack.evaluate().tolist()))
    for t in tags:
        for phase in (0.,.37,1.):
            for weight in (.5,1.):check(f'{t}_{phase}_{weight}',[dict(id=0,weight=weight,sources=[source(t,phase)])])
    for mode in (0,1):
        ts=[t for t in tags if headers[t]['composition_mode_raw']==mode]
        for i,t in enumerate(ts):
            other=ts[(i+1)%len(ts)]
            for weight in (.25,.75):
                check(f'mixed_{t}_{other}_{weight}',[dict(id=15,weight=.625,sources=[source(t,.13,weight),source(other,.77,1-weight)])])
    result=dict(schema=1,weapon=document['weapon'],source_provenance=stack.provenance,rest=rt.rest.tolist(),samples=samples,cases=cases,
        native_functions=['10414B0','103F8D0','1043A00','1044FE0'],latest_executable_parity_verified=False,gameplay_inputs_are_explicit_probes=True)
    write(output,result);return len(cases)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--root',type=Path)
    p.add_argument('--owned',type=Path)
    p.add_argument('--oracle',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args()
    if a.owned:
        print('Exported',export_owned(read(a.owned),a.oracle,a.output),'owned original composition fixtures')
    else:export(a.root,a.oracle,a.output)
