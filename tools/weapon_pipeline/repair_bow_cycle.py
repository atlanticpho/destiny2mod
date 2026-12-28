"""Locally add owned ADS nock and source charge/hold/airborne consumers.

Current mesh, UVs, textures, existing animations and hand contacts are immutable.
The two native input producers remain explicit MC lifecycle adapters.
"""
import argparse,copy,json
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from source_charge_controls import compile_bundle,CHARGE_ACTIONS
from source_activity_layers import ActivityAssets
from decode_latest import LatestRuntime
from inspect_clips import inspect
from source_progressive_controls import instruction_limited_calls
from export_animations import local_channels,runtime_number
from runtime_animation_provenance import synchronize


def prepare(summary,resources,destination,oracle):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    summary=read(summary);resources=Path(resources);destination=Path(destination);rows=[]
    for item in summary['weapons']:
        root=Path(item['root']);slug=item['weapon'];assets=resources/'assets/destiny2_gunpack';out=destination/slug
        runtime=read(assets/'native'/f'{slug}_runtime.json');rig=runtime['source_charge_controls']['weapon_rig']
        if rig!=read(root/'converted/first_person/rig.json'):raise ValueError('Current installed bow rig differs from owned workbench')
        write(out/'rig.json',rig);write(out/'native'/f'{slug}_runtime.json',runtime)
        bundle=compile_bundle(root,slug,out,summary)
        if set(p['action'] for p in bundle['plans'])!=set(CHARGE_ACTIONS):raise ValueError('Incomplete owned bow cycle routes')
        # These two names are recovered in the selector table. Resolve the
        # actual selected clip from the exported action plan, not from a weapon ID.
        pairs={}
        for action in ('reload_full','reload_empty'):
            hip=[p for p in bundle['plans'] if p['action']==action]
            ads=[p for p in bundle['plans'] if p['action']=='iron_sight_'+action]
            if len(hip)!=1 or len(ads)!=1:raise ValueError('Ambiguous owned bow nock action')
            old=pairs.setdefault(hip[0]['base_clip'],ads[0]['base_clip'])
            if old!=ads[0]['base_clip']:raise ValueError('Distinct ADS clips require action-scoped mapping')
        source=ActivityAssets(root);discovery=source.discovery
        decoder=LatestRuntime(root/'source/player_motion',discovery['control']['tag'],discovery['skeleton']['tag'],Path(oracle))
        instruction_limited_calls(decoder);new={};proof=[]
        for tag in sorted(set(pairs.values())):
            raw=source.load(tag);header=inspect(raw,tag)
            if header['composition_mode_raw']!=0:raise ValueError('ADS nock is not an owned absolute action')
            axis=np.asarray(next(read(c['path'])['phase_axis'] for c in item['clips'] if c['tag']==tag))
            poses=np.asarray([decoder.decode(raw,header,float(t))[1] for t in axis])
            channels,error,_=local_channels(poses,bundle['source_rig']['skeleton'],rig,bundle['camera_index'])
            if error>1e-5:raise ValueError('ADS nock source-to-runtime mapping changed source pose')
            duration=(header['frames']-1)/30.;times=axis*duration
            bones={bone:{kind:{f'{times[i]:.7f}':[runtime_number(v) for v in value] for i,value in enumerate(values)}
                for kind,values in kinds.items()} for bone,kinds in channels.items()}
            name='native.'+tag.lower();new[name]=dict(loop=False,animation_length=duration,bones=bones)
            proof.append(dict(tag=tag,raw_sha256=sha(raw),samples=len(axis),duration_seconds=duration,
                maximum_mapping_error=error,native_backend=decoder.provenance,
                hand_contract='current source bind contact on original animated wrist; _pos is MC shoulder'))
        runtime['source_charge_controls']=bundle
        runtime['mc_ads_reload_clips']={'native.'+hip.lower():'native.'+ads.lower() for hip,ads in pairs.items()}
        runtime['required_clips']=sorted(set(runtime['required_clips'])|set(new))
        for action in ('iron_sight_reload_full','iron_sight_reload_empty'):runtime['action_contexts'][action]={}
        runtime['source_bow_cycle']=dict(schema=1,source_strategy='DESTINY2_LATEST',
            source_table_sha256=sha(source.table),actions=CHARGE_ACTIONS,new_owned_animations=proof,
            mc_scheduler='live ADS normalized source phase across release/nock; original airborne charge layer; separate full-draw hold lifecycle input',
            native_input_producers_recovered=False)
        write(out/'native'/f'{slug}_runtime.json',runtime)
        write(out/'new-animations.json',new)
        rows.append(dict(root=str(root),weapon=slug,proof=proof,required_new_clips=sorted(new)))
    report=dict(schema=1,weapons=rows,geometry_modified=False,existing_source_animations_modified=False,
        native_input_producers_recovered=False)
    write(destination/'summary.json',report);return report


def install(staging,resources,output):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    staging,resources,output=Path(staging),Path(resources),Path(output);summary=read(staging/'summary.json');changes={};native_paths={}
    def change(path,data,kind):
        path=path.resolve()
        if path in changes and changes[path][1]!=data:raise ValueError('Conflicting bow cycle target')
        changes[path]=(sha(path.read_bytes()) if path.exists() else None,data,kind)
    for row in summary['weapons']:
        root=Path(row['root']);slug=row['weapon'];stage=staging/slug
        source_runtime=read(stage/'native'/f'{slug}_runtime.json');new=read(stage/'new-animations.json')
        report=read(root/'direct_export_report.json')
        bases=[resources/'assets/destiny2_gunpack',root/'converted/first_person',
            root/'resourcepack/assets/destiny2_gunpack',Path(report['resource_folder'])/'assets/destiny2_gunpack']
        for asset in dict.fromkeys(p.resolve() for p in bases):
            path=asset/'native'/f'{slug}_runtime.json';runtime=read(path)
            for key in ('source_charge_controls','mc_ads_reload_clips','source_bow_cycle'):
                runtime[key]=copy.deepcopy(source_runtime[key])
            runtime['required_clips']=sorted(set(runtime['required_clips'])|set(new))
            runtime['action_contexts'].update({k:{} for k in ('iron_sight_reload_full','iron_sight_reload_empty')})
            for filename in (f'{slug}_native.animation.json',f'{slug}.animation.json'):
                target=asset/'animations'/filename;document=read(target);before=copy.deepcopy(document)
                for name,animation in new.items():
                    if name in document['animations'] and document['animations'][name]!=animation:
                        raise ValueError('Refuse replacing an existing edited animation '+name)
                    document['animations'][name]=copy.deepcopy(animation)
                assert all(document['animations'][name]==value for name,value in before['animations'].items())
                change(target,document,'append_owned_ads_nock_only')
            change(path,runtime,'source_bow_cycle_runtime')
            native_paths[path.resolve()]=(asset/'animations'/f'{slug}_native.animation.json').resolve()
            for control in source_runtime['source_charge_controls']['clips']:
                relative=control['resource'].split(':',1)[1];target=asset/relative;data=(stage/relative).read_bytes()
                if sha(data)!=control['resource_sha256']:raise ValueError('Changed staged original control payload')
                if target.exists() and target.read_bytes()==data:continue
                change(target,data,'verified_owned_control_curve')
    for path,(digest,_,_) in changes.items():
        if (sha(path.read_bytes()) if path.exists() else None)!=digest:raise ValueError('Concurrent target edit '+str(path))
    files=[]
    for i,(path,(before,data,kind)) in enumerate(changes.items()):
        backup=None
        if path.exists():
            backup=output/'before'/f'{i:03d}-{path.name}';backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(path.read_bytes())
        if isinstance(data,bytes):path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        else:
            if path in native_paths:synchronize(data,native_paths[path])
            write(path,data)
        files.append(dict(path=str(path),before_sha256=before,after_sha256=sha(path.read_bytes()),kind=kind,backup=str(backup) if backup else None))
    receipt=dict(schema=1,files=files,weapons=summary['weapons'],geometry_modified=False,
        uv_texture_and_skin_weights_modified=False,existing_animation_values_modified=False,
        original_decoder_compatibility_explicit=True,native_input_producers_recovered=False)
    write(output/'installation-receipt.json',receipt);return receipt


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--summary',required=True);p.add_argument('--resources',required=True)
    p.add_argument('--staging',required=True);p.add_argument('--oracle',required=True);p.add_argument('--install',action='store_true');p.add_argument('--output',required=True)
    a=p.parse_args();prepare(a.summary,a.resources,a.staging,a.oracle)
    if a.install:print('BOW_CYCLE_INSTALL',len(install(a.staging,a.resources,a.output)['files']))
