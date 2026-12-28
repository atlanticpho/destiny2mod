"""Run latest control streams through the recovered SK2999 layer compositor.

Explicit ABI adaptation, not execution of the latest game. Layer selection,
weights and times are caller inputs; no gameplay scheduler is inferred here.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
from pathlib import Path
from types import SimpleNamespace
import struct
import numpy as np
from inspect_clips import inspect, array
from source_motion import component_body, sha


def adapt_clip(data):
    header = inspect(data, 'fixture')
    if len(data) < 0x182 or data[0x181] not in (0, 1, 2):
        raise ValueError('Unsupported source composition mode')
    result = bytearray(data)
    # Only the frame/node/control/stream tuple moves. Masks, group table and
    # the composition byte stay at their original offsets. No keys change.
    result[0x13c:0x144] = data[0x140:0x148]
    return bytes(result), header


def pose_error(actual, expected):
    # q and -q represent the same rotation. The native layer normalizer may
    # choose the opposite hemisphere even at full weight.
    q=np.minimum(np.max(abs(actual[:,:4]-expected[:,:4]),axis=1),
                 np.max(abs(actual[:,:4]+expected[:,:4]),axis=1))
    return max(float(q.max(initial=0)),float(np.max(abs(actual[:,4:]-expected[:,4:]),initial=0)))


def create(runtime, control_bytes, sources):
    # The caller has loaded the recovered oracle modules through LatestRuntime.
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    from native_original_oracle import BASE
    from probe_original_layer_stack import OriginalLayerStack
    body = component_body(control_bytes)[0]
    groups = [struct.unpack_from('<II', control_bytes, p)
              for p in array(control_bytes, body+0xa8, 8)]
    if sum(n for _, n in groups) != runtime.count:
        raise ValueError('Source rig groups do not cover its control channels')
    registry, page = 0x60051000, 0x60052000
    runtime.u.mem_write(BASE+0x2439c70, struct.pack('<Q', registry))
    runtime.u.mem_write(registry, struct.pack('<Q', page))
    adapter = SimpleNamespace(oracle=runtime.oracle, u=runtime.u,
        PAGE=page, CONTROL=runtime.RIG, rest=runtime.rest, control_count=runtime.count,
        schema=dict(groups=groups, structure_offset=body))

    class LatestStack(OriginalLayerStack):
        def register(self, tag):
            if tag not in self.handles:
                raw, header = adapt_clip(sources[tag])
                if len(raw) > self.STRIDE or len(self.handles) >= 64:
                    raise ValueError('Native clip arena capacity')
                self.matching_prefix(raw)
                index = len(self.handles); handle = 0x6000+index
                self.u.mem_write(self.CLIPS+self.STRIDE*index, raw)
                self.handles[tag] = handle; self.tags[handle] = tag
            return self.handles[tag]

    result = LatestStack(adapter)
    result.provenance = dict(backend=runtime.provenance['backend'],
        backend_sha256=runtime.backend_sha256,
        source_sha256={tag:sha(raw) for tag,raw in sources.items()},
        header_adapter='latest 0x140 tuple -> SK2999 0x13c; original keys unchanged',
        composition_functions=['010414B0','0103F8D0','01043A00','01044FE0'],
        source_composition_byte='0x181',
        latest_executable_parity_verified=False, scheduler_recovered=False,
        runtime_installed=False)
    return result


def audit(root, oracle_directory):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    from decode_latest import LatestRuntime
    from source_motion import read
    root=Path(root); source=root/'source/player_motion'; out=root/'converted'
    resources=read(out/'player_motion_discovery.json')['resources']
    rig=resources['control']['tag']; skeleton=resources['skeleton']['tag']
    routes=read(out/'source_action_layer_routes.json')
    choices=[(a['names'],c) for a in routes['actions']
        if set(a['names']) & {'fire','iron_sight_idle'}
        for v in a['variants'] for c in v['choices']]
    tags={c['clip'] for _,c in choices}
    for _,choice in choices:
        for layer in choice['clip_layers']:
            tags.update(n['clip'] for n in layer['nodes']
                        if n['offset']==layer['selected_node_offset'])
    sources={}
    for tag in tags:
        candidates=[p for folder in ('player_motion','player_layers')
                    if (p:=root/'source'/folder/'raw'/(tag+'.bin')).is_file()]
        if not candidates:raise ValueError('Missing source clip '+tag)
        raws=[p.read_bytes() for p in candidates]
        if any(b!=raws[0] for b in raws):raise ValueError('Conflicting owned clip '+tag)
        sources[tag]=raws[0]
    runtime=LatestRuntime(source,rig,skeleton,Path(oracle_directory))
    stack=create(runtime,(source/'raw'/(rig+'.bin')).read_bytes(),sources)
    checks=[]; skipped=[]
    for names,choice in choices:
        tag=choice['clip']; h=inspect(sources[tag],tag)
        # An independently decoded primitive baseline needs the same rig.
        if h['channels']!=runtime.count or h['nodes']!=runtime.bones:
            skipped.append(dict(action=names,clip=tag,reason='different base rig; no implicit retarget'));continue
        if h['composition_mode_raw']!=0:
            skipped.append(dict(action=names,clip=tag,reason='base is not absolute'));continue
        _,accepted_end=stack.matching_prefix(adapt_clip(sources[tag])[0])
        for fraction in (0.,.37,1.):
            frame=(h['frames']-1)*fraction
            stack.begin();stack.append(0,1.,[(tag,frame,1.)]);stack.finalize()
            actual=stack.evaluate()
            expected=runtime.decode_controls(sources[tag],h,fraction)
            # A primitive codec decodes all stored channels. Original layer
            # application stops at the first mismatching group, even when two
            # rigs happen to have the same total number of controls.
            expected[accepted_end+1:]=runtime.rest[accepted_end+1:]
            error=pose_error(actual,expected)
            if error>1e-5:raise AssertionError((tag,'primitive baseline',error))
            checks.append(dict(clip=tag,kind='absolute_baseline',fraction=fraction,error=error,
                accepted_controls=accepted_end+1,total_controls=runtime.count))
        # Native-normalized baseline for bitwise untouched-tail checks.
        stack.begin();stack.append(0,1.,[(tag,0.,1.)]);stack.finalize();base=stack.evaluate()
        for layer in choice['clip_layers']:
            selected=[n for n in layer['nodes'] if n['offset']==layer['selected_node_offset']]
            if not selected:
                skipped.append(dict(action=names,layer=layer['name_hash'],reason=layer['selection_status']));continue
            node=selected[0]; child=node['clip']; raw=sources[child]; ch=inspect(raw,child)
            # Native group filtering determines the accepted prefix. This test
            # supplies the layer weight/time; it does not infer live inputs.
            _,end=stack.matching_prefix(adapt_clip(raw)[0])
            for weight in (0.,.5,1.):
                stack.begin();stack.append(0,1.,[(tag,0.,1.)])
                stack.append(layer['layer_index']+1,weight,[(child,(ch['frames']-1)*.5,1.)])
                stack.finalize();value=stack.evaluate()
                if not np.isfinite(value).all():raise AssertionError('Nonfinite native composed controls')
                if weight==0. and not np.allclose(value,base,rtol=0,atol=1e-6):
                    raise AssertionError('Zero weight changed the base')
                if not np.array_equal(value[end+1:],base[end+1:]):
                    raise AssertionError('Native layer changed excluded control tail')
                checks.append(dict(clip=child,kind='explicit_layer_fixture',weight=weight,
                    composition_mode=ch['composition_mode_raw'],accepted_controls=end+1,
                    changed_controls=int(np.count_nonzero(np.max(abs(value-base),axis=1)>1e-6))))
    if not checks:raise ValueError('No compatible owned action baseline')
    return dict(provenance=stack.provenance,checks=checks,skipped=skipped,
        fixture_order='base, one selected layer; not the recovered whole action order',
        source_layer_compositor_executed=True,full_animation_playback_verified=False)


if __name__=='__main__':
    import argparse
    from source_motion import read,write
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--inventory',type=Path,required=True)
    p.add_argument('--oracle',type=Path,required=True)
    p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();rows=[]
    for item in read(a.inventory)['weapons']:
        try:
            result=audit(item['root'],a.oracle)
            write(a.output/'weapons'/(item['weapon']+'.json'),result)
            row=dict(weapon=item['weapon'],status='native_compositor_checked',
                     checks=len(result['checks']),skipped=len(result['skipped']))
        except Exception as error:
            row=dict(weapon=item['weapon'],status='unresolved',reason=str(error))
        rows.append(row);print(row,flush=True)
    write(a.output/'summary.json',dict(weapons=rows,runtime_installed=False,
        full_animation_playback_verified=False))
