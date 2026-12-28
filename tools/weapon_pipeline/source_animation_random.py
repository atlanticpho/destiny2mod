"""Authored sequence children, probabilities and scalar channel writes.

The Minecraft adapter samples the source weights once per selected clip's
sequence event. Native RNG, repeat avoidance and sequence scheduler are not
claimed. A matching property name alone is never sufficient ownership.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import math
from pathlib import Path
import struct
import subprocess
from inspect_clips import array
from source_motion import component_body, read, sha, u32, write
from source_layer_selection import typed_array
from decode_action_selectors import fnv


def decode_sequence(data, tag):
    body,schema=component_body(data)
    if schema==0x80808179:
        profile='latest'; fields=(456,472); group_schema=0x808091E1; work_schema=0x8080847E
        base=0; children_offset=32; weights_offset=64; code_offset=40; constants_offset=56; channel_offset=104
    elif schema==0x808084E9:
        profile='SK2999'; fields=(344,360); group_schema=0x808093D5; work_schema=0x80808879
        base=16; children_offset=56; weights_offset=88; code_offset=56; constants_offset=72; channel_offset=120
    else:raise ValueError('Unsupported sequence layout')
    nodes=[]
    for field in fields:
        found=[]
        for row in array(data,body+field,24):
            at=row+16+struct.unpack_from('<q',data,row+16)[0]
            if at<4 or at+128>len(data):raise ValueError('Sequence node outside resource')
            found.append(at)
        nodes.append(found)
    groups,works=nodes
    if len(groups)!=1:raise ValueError('Only a single authored choice group is admitted')
    group=groups[0]
    if u32(data,group-4)!=group_schema or struct.unpack_from('<h',data,group+base+6)[0]!=-1:
        raise ValueError('Unsupported sequence choice owner')
    children=array(data,group+children_offset,4);weights=array(data,group+weights_offset,4)
    if len(children)!=len(weights) or not children:raise ValueError('Missing source choice weights')
    choices=[];seen=set()
    for child,weight_at in zip(children,weights):
        kind,index=struct.unpack_from('<HH',data,child)
        if kind!=1 or index>=len(works) or index in seen:raise ValueError('Unsupported group child reference')
        seen.add(index);at=works[index]
        if u32(data,at-4)!=work_schema or struct.unpack_from('<h',data,at+base+6)[0]!=0:
            raise ValueError('Child is not an owned channel writer')
        code=bytes(data[p] for p in array(data,at+code_offset,1))
        constants=array(data,at+constants_offset,16)
        expected_code='42004c00' if profile=='latest' else '34003e00'
        if code!=bytes.fromhex(expected_code) or len(constants)!=1:
            raise ValueError('Child does not write exactly one constant')
        vector=struct.unpack_from('<4f',data,constants[0]);weight=struct.unpack_from('<f',data,weight_at)[0]
        if len(set(vector))!=1 or not all(math.isfinite(v) for v in (*vector,weight)) or weight<0:
            raise ValueError('Invalid scalar constant or selection weight')
        choices.append(dict(child_index=index,child_offset=child,writer_offset=at,
            channel=f'{u32(data,at+channel_offset):08X}',bytecode=code.hex(),
            value=vector[0],value_offset=constants[0],weight=weight,weight_offset=weight_at,
            weight_bits=f'{u32(data,weight_at):08X}'))
    if seen!=set(range(len(works))) or len({c['channel'] for c in choices})!=1 or sum(c['weight'] for c in choices)<=0:
        raise ValueError('Sequence contains other work or incompatible outputs')
    return dict(component=tag,sha256=sha(data),profile=profile,group_schema=f'{group_schema:08X}',
        group_offset=group,group_flags_hex=data[group+children_offset-8:group+children_offset].hex(),
        channel=choices[0]['channel'],choices=choices,
        mc_adapter='authored_weighted_channel_choice',
        adapter_policy='Sample authored child weights on the selected clip event and retain its channel output until the next event.',
        native_rng_verified=False,native_repeat_policy_verified=False,native_sequence_scheduler_verified=False)


def clip_events(data,tag):
    """Latest typed event pointer table, without filename / shape matching."""
    result=[]
    for row in typed_array(data,0x160,8,0x80808C08):
        at=row+struct.unpack_from('<q',data,row)[0]
        if at<4 or at+40>len(data):raise ValueError('Clip event out of bounds')
        if u32(data,at-4)!=0x80808C13:continue
        frame,category,flags=struct.unpack_from('<HHI',data,at)
        frames=struct.unpack_from('<H',data,0x140)[0]
        if frame>=frames:raise ValueError('Event exceeds owned clip timeline')
        result.append(dict(clip=tag,clip_sha256=sha(data),row_offset=row,event_offset=at,
            frame=frame,category=category,flags=flags,normalized_time=frame/max(1,frames-1),
            event_schema='80808C13',event_header_hex=data[at:at+16].hex(),
            hash64=f'{struct.unpack_from("<Q",data,at+32)[0]:016X}'))
    return result


def owned_events(root):
    root=_project_path(Path(root))
    routes=read(_project_path(root/'converted/source_action_layer_routes.json'))
    firing_hashes={fnv('fire'),fnv('fire_1'),fnv('iron_sight_fire')}
    clips=sorted({c['clip'] for a in routes['actions'] if a['action_hash'] in firing_hashes
                  or any(n=='fire' or n.startswith('fire_') or n=='iron_sight_fire' for n in a['names'])
                  for v in a['variants'] for c in v['choices'] or []})
    result=[]
    for tag in clips:
        paths=[p for part in ('player_motion','player_layers') if (p:=_project_path(root/'source'/part/'raw'/f'{tag}.bin')).exists()]
        if not paths:raise ValueError('Owned firing clip missing')
        data=paths[0].read_bytes()
        if any(p.read_bytes()!=data for p in paths):raise ValueError('Conflicting clip source')
        result.extend(clip_events(data,tag))
    return result


def bindings(root,sequence_folder):
    folder=_project_path(Path(sequence_folder));links={r['hash64']:r['target'] for r in read(folder/'resolved64.json')}
    result=[];other=[]
    for event in owned_events(root):
            if event['hash64'] not in links:continue
            entity=links[event['hash64']];path=folder/'raw'/f'{entity}.bin';raw=path.read_bytes()
            metadata=read(path.with_suffix('.json'))
            if sha(raw).lower()!=metadata['sha256'].lower():raise ValueError('Entity SHA mismatch')
            if metadata['metadata']['Reference']['Hash32']!=0x80809AD8:continue
            for row in typed_array(raw,8,12,0x80809ACD):
                component=f'{u32(raw,row):08X}';p=folder/'raw'/f'{component}.bin'
                if not p.exists():continue
                source=p.read_bytes()
                if sha(source).lower()!=read(p.with_suffix('.json'))['sha256'].lower():raise ValueError('Sequence SHA mismatch')
                _,schema=component_body(source)
                if schema!=0x80808179:continue
                try:decoded=decode_sequence(source,component)
                except ValueError as error:
                    other.append(dict(**event,entity=entity,component=component,reason=str(error)))
                    continue
                result.append(dict(**event,entity=entity,entity_sha256=sha(raw),component_row=row,sequence=decoded))
    return dict(schema=1,bindings=result,other_event_sequences=other,source_weighted_values_decoded=bool(result),
        mc_rng_adapter=True,native_sequence_scheduler_verified=False,runtime_installed=False)


def export(root,game,charm,powershell):
    """Persistent pipeline entry: owned fire events -> entities -> components.

    Call after source_action_layer_routes.json and its clips are exported.
    Unrelated sound / chambering events are retained or ignored by their type;
    this helper never creates a random binding for an absent source event.
    """
    root=_project_path(Path(root));folder=_project_path(root/'source/player_sequences');folder.mkdir(parents=True,exist_ok=True)
    events=owned_events(root);hashes=sorted({e['hash64'] for e in events})
    def bridge(action,tags):
        request=folder/f'{action}-requested.txt';request.write_text('\n'.join(tags)+'\n',encoding='ascii')
        subprocess.run([str(powershell),'-NoProfile','-File',str(_project_path(Path(__file__)).with_name('charm_bridge.ps1')),
            '-Action',action,'-GameDirectory',str(game),'-CharmDirectory',str(charm),
            '-OutputDirectory',str(folder),'-TagList',str(request)],check=True)
    existing=read(folder/'resolved64.json') if (folder/'resolved64.json').exists() else []
    if not hashes:
        write(folder/'resolved64.json',[])
    elif set(hashes)-{r['hash64'] for r in existing}:
        bridge('resolve64',hashes)
    components=set()
    for target in read(folder/'resolved64.json'):
        path=folder/'raw'/f"{target['target']}.bin";raw=path.read_bytes();meta=read(path.with_suffix('.json'))
        if meta['metadata']['Reference']['Hash32']!=0x80809AD8:continue
        if sha(raw).lower()!=meta['sha256'].lower():raise ValueError('Sequence entity SHA mismatch')
        components.update(f'{u32(raw,p):08X}' for p in typed_array(raw,8,12,0x80809ACD)
                          if u32(raw,p) not in (0,0xFFFFFFFF))
    missing=sorted(tag for tag in components if not (folder/'raw'/f'{tag}.bin').exists())
    if missing:bridge('tags',missing)
    report=bindings(root,folder);write(_project_path(root/'converted/source_animation_random.json'),report)
    return report


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--sequence-folder',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();report=bindings(a.root,a.sequence_folder);write(a.output,report)
    print('Bound',len(report['bindings']),'owned fire clip sequence events')
