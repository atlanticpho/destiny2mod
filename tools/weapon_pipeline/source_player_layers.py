"""Follow the owned Guardian layer component and compose its named sprint layer."""
import argparse
from pathlib import Path
import subprocess
import numpy as np
from source_motion import read,write,sha,component_body,u32,validate_destination,HERE
from decode_action_selectors import decode_layer_links,fnv
from decode_latest import LatestRuntime
from inspect_clips import inspect
from assemble_source_player import resolve_roles
from shared_player_motion import providers,choose_provider,validate_shared_header
from complete_mountaintop_motion import rebase_controls
from player_motion import export_channels


def owned_layer_reference(source):
    result=[]
    for tag in read(source/'catalog.json')['items'][0]['resources']:
        raw=(source/'raw'/f'{tag}.bin').read_bytes();body,schema=component_body(raw)
        if schema!=0x8080263c:continue
        target=f'{u32(raw,body+0x14c):08X}'
        if target not in ('FFFFFFFF','00000000'):
            result.append(dict(component=tag,component_sha256=sha(raw),schema='8080263C',offset=body+0x14c,
                target=target,expected_schema='8080269C'))
    if len(result)!=1:raise ValueError('No unique owned player layer table')
    return result[0]


def discover(root,game,charm,powershell):
    root=Path(root);out=root/'converted';source=root/'source/player_motion';layer_source=root/'source/player_layers'
    layer_source.mkdir(exist_ok=True);reference=owned_layer_reference(source)
    def bridge(action,tags):
        request=layer_source/'requested.txt';request.write_text('\n'.join(tags)+'\n',encoding='ascii')
        subprocess.run([powershell,'-NoProfile','-File',str(HERE/'charm_bridge.ps1'),'-Action',action,
            '-GameDirectory',str(game),'-CharmDirectory',str(charm),'-OutputDirectory',str(layer_source),'-TagList',str(request)],check=True)
    # Drivers in the layer table refer to a separate owned parameter program.
    # Export it with the layer table; object-channel/property indices are not
    # interchangeable with its state/action parameter namespaces.
    from source_animation_parameters import owned_program,decode as decode_parameters,layer_parameter_links
    parameter_owner=owned_program((source/'raw'/f"{reference['component']}.bin").read_bytes(),reference['component'])
    bridge('tags',[reference['target'],parameter_owner['target']]);bridge('links',[reference['target']])
    parameter_data=validate_destination(layer_source,dict(tag=parameter_owner['target'],expected_schema='8080280D'))
    parameter_program=decode_parameters(parameter_data,parameter_owner['target'],parameter_owner)
    raw=validate_destination(layer_source,dict(tag=reference['target'],expected_schema=reference['expected_schema']))
    links={r['hash64']:r['target'] for r in read(layer_source/'hash64_links.json')}
    layers=decode_layer_links(raw,links,{fnv('sprint'):['sprint']})
    parameter_program['layer_links']=layer_parameter_links(raw,layers,parameter_program)
    from source_interface_inputs import export as export_interface_inputs
    interface_inputs=export_interface_inputs(root,game,charm,powershell)
    parameter_program['interface_input_report']='source_interface_inputs.json'
    parameter_program['resolved_weapon_interface_properties']=len(interface_inputs['properties'])
    write(out/'source_animation_parameters.json',parameter_program)
    sprint_layers=[layer for layer in layers if layer['name_hash']==fnv('sprint')]
    matches=[n for layer in sprint_layers for group in layer['groups'] for n in group['nodes']]
    report=dict(reference=reference,source_sha256=sha(raw),layers=layers,
        sprint_layers=sprint_layers,clip_nodes=len(matches),group_selection_recovered=False)
    write(out/'source_player_layer_discovery.json',report)
    from source_layer_selection import select_sprint_node
    selectors=read(out/'native'/('weapon_'+str(read(root/'api_inventory.json')['hash'])+'_player_selectors.json'))
    from source_layer_routes import resolve as resolve_layer_routes
    routes=resolve_layer_routes(raw,layers,selectors,parameter_program)
    write(out/'source_action_layer_routes.json',routes)
    from source_action_channels import describe as describe_channels
    channel_clips={n['clip'] for layer in layers for group in layer['groups'] for n in group['nodes']}
    channel_clips.update(c['clip'] for a in routes['actions'] for v in a['variants'] for c in v['choices'])
    channel_inventory=[]
    for tag in sorted(channel_clips):
        paths=[p for folder in (source,layer_source) if (p:=folder/'raw'/(tag+'.bin')).is_file()]
        try:
            if not paths:raise ValueError('Referenced action clip has not been extracted')
            data=paths[0].read_bytes()
            if any(p.read_bytes()!=data for p in paths[1:]):raise ValueError('Conflicting source action clip')
            channel_inventory.append(dict(**describe_channels(data,tag),status='structure_decoded'))
        except ValueError as error:
            channel_inventory.append(dict(clip=tag,status='unresolved',reason=str(error)))
    write(out/'source_action_channel_inventory.json',dict(clips=channel_inventory,
        runtime_installed=False,curves_sampled=False))
    node,selection=select_sprint_node(raw,layers,selectors)
    report.update(selection=selection,selected_node=node,group_selection_recovered=True)
    write(out/'source_player_layer_discovery.json',report)
    from source_firing_assets import export as export_firing_assets
    export_firing_assets(root,game,charm,powershell)
    return reference,layer_source,raw,node


def compose(root,slug,cache,oracle,game,charm,powershell):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root=Path(root);out=root/'converted';source=root/'source/player_motion'
    reference,layer_source,raw,node=discover(root,game,charm,powershell)
    tag=node['clip'];data=validate_destination(layer_source,dict(tag=tag,expected_schema='80808BE0'))
    header=inspect(data,tag)
    discovery=read(out/'player_motion_discovery.json')['resources'];target_tag=discovery['control']['tag'];skel=discovery['skeleton']['tag']
    dst=LatestRuntime(source,target_tag,skel,oracle);bones=dst.skeleton_rows;model=read(out/'rig.json')['source'];roles=resolve_roles(bones,model)
    prefix=roles['weapon_indices'][next(b['index'] for b in model if b['parent']==-1)]+1
    target_bytes=(source/'raw'/f'{target_tag}.bin').read_bytes()
    dynamic_tail=any(block['dynamic'] and any(i>=prefix for mask in block['channel_masks'] for i in mask)
        for block in header['blocks'])
    if dynamic_tail:
        # An owned machine-gun sprint also animates its ammunition belt. These
        # are not foreign controls: retain the whole tail only when the native
        # group matcher accepts the complete owning rig and channel counts agree.
        from check_source_pose_layers_native import create,adapt_clip
        stack=create(dst,target_bytes,{tag:data})
        accepted=stack.matching_prefix(adapt_clip(data)[0])[1]+1
        if header['nodes']!=len(bones) or header['channels']!=dst.count or accepted!=dst.count:
            raise ValueError('Dynamic sprint weapon tail does not match the complete owning rig')
        prefix=dst.count;src=dst
        provider=dict(folder=str(source),rig=target_tag,skeleton=skel,rig_sha256=sha(target_bytes),
            skeleton_sha256=sha((source/'raw'/f'{skel}.bin').read_bytes()),
            owned_dynamic_weapon_tail=True,accepted_controls=accepted,group_compositor=stack.provenance)
    else:
        provider=choose_provider(providers(cache),target_bytes,bones,prefix,header['nodes'],header['channels'],header)
        src=LatestRuntime(Path(provider['folder']),provider['rig'],provider['skeleton'],oracle)
    validate_shared_header(header,prefix)
    selectors=read(out/'native'/f'{slug}_player_selectors.json')
    holds={c['clip'] for e in selectors['evaluations'] if e['action_hash']==fnv('sprint_loop')
        for v in e['variants'] for c in v.get('choices') or []}
    decoded=root/'animation_research/player_decoded';report=read(decoded/'decode_report.json')
    if len(holds)!=1:raise ValueError('No unique source sprint holding pose')
    hold_tag=next(iter(holds));hold_file=decoded/f'{hold_tag}.npz'
    if not hold_file.exists():raise ValueError('Source sprint hold is not decoded')
    hold=np.load(hold_file)['controls'][0];base=src.decode_controls(data,header,0.)[:prefix]
    times=np.linspace(0,1,(header['frames']-1)*4+1);controls=[];poses=[];originals=[]
    for time in times:
        original=src.decode_controls(data,header,float(time));values=hold.copy()
        values[:prefix]=rebase_controls(original[:prefix],base,hold[:prefix])
        controls.append(values);poses.append(dst.evaluate(values));originals.append(original)
    np.savez_compressed(decoded/f'{tag}.npz',normalized_times=times,controls=np.asarray(controls),object_poses=np.asarray(poses),
        shared_original_controls=np.asarray(originals),source_base_controls=base,target_base_controls=hold[:prefix])
    row=dict(tag=tag,frames=header['frames'],samples=len(times),samples_per_frame=4,mode_raw=0,sha256=sha(data),
        sample_sha256=sha((decoded/f'{tag}.npz').read_bytes()),shared_control_transfer=True,
        source_layer=reference,source_layer_sha256=sha(raw),source_node=node,source_hold_clip=hold_tag,
        source_layer_selection=read(out/'source_player_layer_discovery.json')['selection'],
        common_controls=prefix,provider=provider,retarget_policy='source sprint hold * inverse(layer start) * source layer',
        original_pose_layer_program_recovered=False,embedded_event_paths=header['embedded_event_paths'])
    report['clips']=[c for c in report['clips'] if c['tag']!=tag]+[row];write(decoded/'decode_report.json',report)
    export_channels(root,slug,bones,decoded,read(out/'native'/f'{slug}_player_rig.json').get('names',{}))
    result=dict(schema=1,sprint_clip='native.'+tag.lower(),source=row,original_scheduler_recovered=False)
    write(out/'source_player_layers_report.json',result);print(result);return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--cache',type=Path,required=True);p.add_argument('--oracle',type=Path,required=True)
    p.add_argument('--game',required=True);p.add_argument('--charm',required=True);p.add_argument('--powershell',default='pwsh')
    p.add_argument('--allow-incomplete',action='store_true')
    p.add_argument('--inspect-only',action='store_true',help='Validate the owned layer topology before expensive baking/sampling')
    a=p.parse_args()
    try:
        if a.inspect_only:
            from player_motion import validate_runtime_action_inputs
            from source_action_contract import inspect as inspect_contract
            selectors=read(a.root/'converted/native'/f'{a.weapon}_player_selectors.json')
            write(a.root/'converted/source_action_contract.json',inspect_contract(selectors))
            validate_runtime_action_inputs(selectors)
            discover(a.root,a.game,a.charm,a.powershell)
        else:compose(a.root,a.weapon,a.cache,a.oracle,a.game,a.charm,a.powershell)
    except ValueError as exc:
        write(a.root/'converted/source_player_layers_report.json',dict(status='unsupported',reason=str(exc),sprint_clip=None))
        if not a.allow_incomplete:raise
        print('Source layer incomplete: '+str(exc))
