"""Append owned per-round stages without rebuilding any mesh, BB source or other gun.

The installed package remains authoritative for unrelated actions and data. A
positive owned rounds constant and explicit stage selector edges are required.
Feeding at the full loop boundary is the default labelled MC adapter. A later
independently proved native phase contract is preserved on bounded re-export;
an unassigned gameplay duration is never guessed into either stage.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
from pathlib import Path
import shutil
import struct
import subprocess
import sys
import xml.etree.ElementTree as ET
import numpy as np
from source_motion import read,write,sha
from source_action_contract import qualify_source_reload,runtime_aliases,compile_segmented_timing,bind_segmented_rounds
from decode_action_selectors import select,fnv
from export_animations import local_channels,runtime_number
from inspect_clips import inspect,array
from bind_mountaintop_audio import field,clip_events,media_branch
from bind_native_audio import event_root
from source_sound_events import decode as decode_sound
from audio_encoding import write_vorbis


def extend_required(profile,stage_tags):
    """Source candidates are not the complete ADS/progressive declaration set."""
    return sorted(set(profile['required_clips'])|{'native.'+tag.lower() for tag in stage_tags.values()})


def sync_converted(root,slug,repo,scratch):
    """Keep this weapon's staged package and future source rebuild consistent."""
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    root,repo,scratch=map(Path,(root,repo,scratch));out=_project_path(root/'converted');fp=out/'first_person'
    assets=_project_path(repo/'src/main/resources/assets/destiny2_gunpack');receipt=read(scratch/'installed.json')
    rows=read(scratch/'decoded/decode_report.json')['clips']
    decoded=_project_path(root/'animation_research/player_decoded');manifest=read(decoded/'decode_report.json')
    known={r['tag']:r for r in manifest['clips']}
    for row in rows:
        tag=row['tag'];sample=decoded/(tag+'.npz')
        if sha(sample.read_bytes())!=row['sample_sha256']:raise ValueError('Existing decoded sample differs; do not replace user/source cache')
        known[tag]=row
    manifest['clips']=list(known.values());write(decoded/'decode_report.json',manifest)
    native=read(assets/'animations'/f'{slug}_native.animation.json')
    player_path=out/'animations'/f'{slug}_player.animation.json';player=read(player_path)
    source_rig=read(out/'native'/f'{slug}_player_rig.json');bones=source_rig['source']
    for row in rows:
        tag=row['tag'];poses=np.load(decoded/(tag+'.npz'))['object_poses']
        channels,error,_=local_channels(poses,bones,source_rig,None)
        if error>1e-5:raise ValueError('Object-space source export roundtrip failed')
        times=np.linspace(0,(row['frames']-1)/30,len(poses))
        player['animations']['native.'+tag.lower()]=dict(loop=False,animation_length=(row['frames']-1)/30,
            bones={bone:{kind:{f'{times[i]:.7f}':[runtime_number(v) for v in values] for i,values in enumerate(samples)}
                for kind,samples in kinds.items()} for bone,kinds in channels.items()},
            sound_effects=native['animations']['native.'+tag.lower()]['sound_effects'])
    write(player_path,player)
    events=receipt['audio'];sounds=read(assets/'sounds.json')
    for folder in (out,fp):
        path=folder/'sounds.json';definitions=read(path)
        definitions.update({event:sounds[event] for event in events});write(path,definitions)
        for event in events:
            for row in sounds[event]['sounds']:
                name=row['name'].removeprefix('destiny2_gunpack:')+'.ogg';dest=folder/'sounds'/name
                dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(assets/'sounds'/name,dest)
    audio=read(out/'player_audio_report.json')
    for alias,proof in receipt['stages'].items():
        tag=proof['candidates'][0]['clip'];audio['timelines'][tag]=native['animations']['native.'+tag.lower()]['sound_effects']
    for key,value in events.items():
        audio['events'][key]=dict(sound=value['sound'],bank=value['bank'],bank_sha256=value['bank_sha256'],
            root=value['root'],media=value['leaves'],mono=value['mono'],sound_event_binding=value['binding'])
    write(out/'player_audio_report.json',audio)
    research=_project_path(root/'source/player_audio_events');links={r['hash64']:r for r in read(research/'hash64_links.json')}
    for row in read(scratch/'event-links/hash64_links.json'):links[row['hash64']]=row
    write(research/'hash64_links.json',list(links.values()))
    for file in (scratch/'event-links/raw').iterdir():
        if file.suffix in ('.bin','.json'):shutil.copy2(file,research/'raw'/file.name)
    for relative in [f'animations/{slug}_native.animation.json',f'animations/{slug}.animation.json',
                     f'native/{slug}_runtime.json',f'native/{slug}_audio_runtime.json',
                     f'native/{slug}_player_selectors.json',f'data/guns/{slug}_data.json']:
        dest=fp/relative;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(assets/relative,dest)
    shutil.copy2(assets/'native'/f'{slug}_player_selectors.json',out/'native'/f'{slug}_player_selectors.json')
    write(scratch/'source-sync.json',dict(weapon=slug,decoded_stages=[r['tag'] for r in rows],
        source_package=str(fp),samples_replaced=False,bb_sources_modified=False))
    print(dict(source_package_synced=str(fp),stages=[r['tag'] for r in rows]))


def install(root,slug,repo,scratch,vgmstream):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    import soundfile as sf
    root,repo,scratch=map(Path,(root,repo,scratch));out=_project_path(root/'converted')
    source=_project_path(root/'source');assets=_project_path(repo/'src/main/resources/assets/destiny2_gunpack')
    report=__import__('source_gameplay').inspect(root,read(_project_path(root/'api_inventory.json')))
    selectors=qualify_source_reload(read(out/'native'/f'{slug}_player_selectors.json'),report)
    if not selectors.get('source_reload_contract'):raise ValueError('No owned per-round constant')
    aliases={k:v for k,v in runtime_aliases(selectors).items() if k.startswith('reload_')}
    if set(aliases)!={'reload_intro','reload_loop'}:raise ValueError('This bounded installer requires owned intro/loop, no exit')
    profile_path=assets/'native'/f'{slug}_runtime.json';profile=read(profile_path)
    native_path=assets/'animations'/f'{slug}_native.animation.json';native=read(native_path)
    final_path=assets/'animations'/f'{slug}.animation.json';final=read(final_path)
    original_native=copy.deepcopy(native);original_final=copy.deepcopy(final);original_profile=copy.deepcopy(profile)
    gameplay_outputs=__import__('source_reload_outputs').resolve(report)
    rig=read(out/'first_person/rig.json');bones=read(out/'native'/f'{slug}_player_rig.json')['source']
    decoded=read(scratch/'decoded/decode_report.json');decoded_rows={c['tag']:c for c in decoded['clips']}
    source_context={int(k):v for k,v in selectors['source_context'].items()}
    registry={int(k):v for k,v in selectors['token_registry'].items()}
    stage_tags={};stage_proof={};pose_proof={}
    # Every stage must have one complete compatible original branch. No generic
    # entry fallback or clip resemblance is accepted as stage ownership.
    for alias,action in aliases.items():
        row=next(r for r in selectors['evaluations'] if r['action_hash']==fnv(action))
        variants=[v for v in row['variants'] if v.get('choices')]
        if len(variants)!=1 or len(variants[0]['choices'])!=1:raise ValueError('Stage requires explicit branch/weight adapter')
        context={**source_context,**{int(k):v for k,v in variants[0]['runtime_conditions'].items()}}
        original=next(r for r in selectors['actions'] if r['action_hash']==fnv(action))
        chosen=select(original,context,registry)
        if any(p.get('entry_fallback') for p in chosen['path']):raise ValueError('Stage uses generic entry fallback')
        tag=chosen['choices'][0]['clip'];stage_tags[alias]=tag
        raw=(source/'player_motion/raw'/f'{tag}.bin').read_bytes();header=inspect(raw,tag)
        row=decoded_rows[tag];npz=scratch/'decoded'/f'{tag}.npz'
        if header['sha256']!=selectors['source_sha256'][tag] or row['sha256']!=header['sha256'] or sha(npz.read_bytes())!=row['sample_sha256']:
            raise ValueError('Source clip or decoded sample provenance mismatch')
        poses=np.load(npz)['object_poses'];channels,error,_=local_channels(poses,bones,rig,rig['source_roles']['camera'])
        if error>1e-5:raise ValueError('Stage matrix roundtrip mismatch')
        seconds=(header['frames']-1)/30;times=np.linspace(0,seconds,len(poses))
        anim=dict(loop=False,animation_length=seconds,bones={bone:{kind:{f'{times[i]:.7f}':[runtime_number(v) for v in sample]
            for i,sample in enumerate(samples)} for kind,samples in kinds.items()} for bone,kinds in channels.items()})
        name='native.'+tag.lower();native['animations'][name]=anim
        stage_proof[alias]=dict(action=action,context={str(k):v for k,v in context.items()},path=chosen['path'],
            candidates=chosen['choices'],alternatives=[dict(context=context,choices=chosen['choices'])],
            input_policy='owned explicit shotgun stage branch; positive original rounds_reload_at_a_time',native_input_assignment_recovered=False)
        pose_proof[tag]=dict(source_sha256=header['sha256'],samples_sha256=sha(npz.read_bytes()),frames=header['frames'],samples=len(poses),
            full_seconds=seconds,matrix_roundtrip_error=error,decoder=decoded)
    timeline=bind_segmented_rounds(compile_segmented_timing(stage_proof,native['animations']),report)
    existing_clock=original_profile.get('segmented_reload',{})
    if existing_clock.get('schema')==2 and existing_clock.get('phase_clock')=='native_independent':
        # A source clip append must not regress a separately installed native
        # gameplay clock back to its presentation duration.
        if (timeline['intro_seconds'],timeline['loop_seconds'],timeline['end_seconds']) != (
                existing_clock['source_intro_seconds'],existing_clock['source_loop_seconds'],existing_clock['source_end_seconds']):
            raise ValueError('Owned source clip spans changed; re-audit native clock')
        timeline=copy.deepcopy(existing_clock)
    else:
        timeline['native_gameplay_duration_policy']='Original per-round output remains unassigned to intro/continue; MC full-loop completion adapter'
    # Original marker targets, named sound table, and bank entry events are
    # resolved independently; the load-shell sequence is retained as non-audio.
    research=scratch/'event-links';audio_report=read(out/'player_audio_report.json')
    sounds_path=assets/'sounds.json';sounds=read(sounds_path);original_sounds=copy.deepcopy(sounds)
    links={}
    for folder in (source,source/'player_motion',source/'player_audio_events',research):
        if (folder/'hash64_links.json').exists():links.update({r['hash64']:r['target'] for r in read(folder/'hash64_links.json')})
    named={r['event']:r['sound'] for r in read(source/'sounds.json') if r.get('event')}
    def rawfile(tag):
        return next((folder/'raw'/f'{tag}.bin' for folder in (research,source/'player_audio_events',source/'player_motion',source)
            if (folder/'raw'/f'{tag}.bin').exists()))
    extra_xml=research/'loop-bank.xml'
    banks_xml=source/'player_audio_events/animation_banks.xml'
    tree=ET.fromstring('<banks>'+banks_xml.read_text(encoding='utf-8')+extra_xml.read_text(encoding='utf-8')+'</banks>')
    bank_nodes={_project_path(Path(b.get('filename'))).stem.upper():{field(n,'ulID'):n for n in b.findall('./object[@name="HircChunk"]/list/object')} for b in tree}
    # XML filename may carry .bin instead of .bnk; its stem stays the original tag.
    staged_files={};events={};stage_audio={};excluded=[]
    def emit(sound,remote):
        data=rawfile(sound).read_bytes();bank=f'{struct.unpack_from("<I",data,24)[0]:08X}'
        ns=bank_nodes[bank];binding=decode_sound(data,read(rawfile(sound).with_suffix('.json')),ns,bank)
        start=event_root(ns,binding)
        from native_audio_runtime import layers
        from source_weapon_audio import PERSPECTIVE,VIEWS
        choices=layers(ns,start,{PERSPECTIVE:VIEWS['remote' if remote else 'local']})
        if len(choices)!=1:raise ValueError('Layered stage voice requires explicit adapter')
        leaf,selection=choices[0]
        media={read(rawfile(f'{struct.unpack_from("<I",data,at)[0]:08X}').with_suffix('.json'))['metadata']['Reference']['Hash32']:
            f'{struct.unpack_from("<I",data,at)[0]:08X}' for at in array(data,32,4)}
        event=f'{slug}.segmented_{"remote" if remote else "local"}_{sound.lower()}_{leaf}'
        entries=[]
        for selected in selection:
            wem=media[selected['media']];ident=wem.lower()+('_mono' if remote else '')
            path=scratch/'sounds'/slug/(ident+'.ogg');path.parent.mkdir(parents=True,exist_ok=True)
            existing=assets/'sounds'/slug/(ident+'.ogg')
            if existing.exists():shutil.copy2(existing,path)
            else:
                local=assets/'sounds'/slug/(wem.lower()+'.ogg')
                if local.exists():values,rate=sf.read(local,always_2d=True)
                else:
                    wav=scratch/(wem+'.wav');binary=scratch/(wem+'.wem');shutil.copy2(rawfile(wem),binary)
                    subprocess.run([str(vgmstream),'-i','-D','2','-o',str(wav),str(binary)],check=True,stdout=subprocess.DEVNULL)
                    values,rate=sf.read(wav,always_2d=True)
                write_vorbis(path,values.mean(axis=1) if remote else values,rate)
            staged_files[assets/'sounds'/slug/(ident+'.ogg')]=path
            entries.append(dict(name=f'destiny2_gunpack:{slug}/{ident}',stream=False))
        sounds[event]=dict(sounds=entries)
        events[event]=dict(sound=sound,bank=bank,bank_sha256=sha(rawfile(bank).read_bytes()),binding=binding,root=start,
            leaves=selection,perspective='remote' if remote else 'local',mono=remote)
        return 'destiny2_gunpack:'+event
    for alias,tag in stage_tags.items():
        local={};remote=[]
        for marker in clip_events((source/'player_motion/raw'/f'{tag}.bin').read_bytes()):
            sound=links.get(marker.get('hash64')) if 'hash64' in marker else named.get(marker.get('event_hash'))
            if sound is None:raise ValueError('Unresolved owned stage marker')
            schema=read(rawfile(sound).with_suffix('.json'))['metadata']['Reference']['Hash32']
            if schema!=0x80809738:excluded.append(dict(stage=alias,clip=tag,target=sound,**marker,reason='Typed sequence entity; no verified ammo feed callback'));continue
            local[str(marker['time'])]=dict(effect=emit(sound,False));remote.append(dict(time=marker['time'],effect=emit(sound,True)))
        native['animations']['native.'+tag.lower()]['sound_effects']=local;stage_audio[alias]=remote
        final['animations']['native.'+tag.lower()]=copy.deepcopy(native['animations']['native.'+tag.lower()])
        final['animations'][alias]=copy.deepcopy(native['animations']['native.'+tag.lower()])
    for alias in ('reload_empty','reload_tactical','reload_end'):final['animations'].pop(alias,None);profile['action_evidence'].pop(alias,None)
    for action in ('reload_empty','reload_full','reload_exit'):profile['action_contexts'].pop(action,None)
    profile['action_evidence'].update(stage_proof)
    profile['action_contexts'].update({v['action']:{k:t for k,t in v['context'].items() if k not in profile['context']} for v in stage_proof.values()})
    # Existing required entries also declare independently composed ADS fire
    # and progressive-control clips. Source candidate lists do not enumerate
    # those outputs, so this bounded append must retain the original closure.
    profile['required_clips']=extend_required(original_profile,stage_tags)
    profile.update(segmented_reload=timeline,source_reload_contract=selectors['source_reload_contract'])
    audio_path=assets/'native'/f'{slug}_audio_runtime.json';audio=read(audio_path)
    audio.update(segmented_reload=timeline,remote_reload_stages=stage_audio,remote_reload=[],reload_length=timeline['intro_seconds'],
        remote_reload_complete=True,unresolved_remote_reload=[],segmented_source_events=events)
    data_paths=[assets/'data/guns'/f'{slug}_data.json',_project_path(repo/'src/main/resources/data/destiny2_gunpack/data/guns'/f'{slug}_data.json')]
    mutations={native_path:native,final_path:final,profile_path:profile,audio_path:audio,sounds_path:sounds,
        assets/'native'/f'{slug}_player_selectors.json':selectors}
    for path in data_paths:
        data=read(path);data['segmented_reload']=timeline
        capacity=int(data['ammo_amount']);seconds=timeline['intro_seconds']+capacity*timeline['loop_seconds']
        for key in ('empty','tactical'):
            data['reload']['feed'][key]=seconds;data['reload']['cooldown'][key]=seconds
        mutations[path]=data
    # Unrelated installed action/data/sound entries must remain byte-for-byte
    # equivalent as JSON values; no full player assembly or audio rebuild occurs.
    for name,anim in original_native['animations'].items():assert native['animations'][name]==anim
    for name,anim in original_final['animations'].items():
        if not name.startswith('reload_'):assert final['animations'][name]==anim
    for key,value in original_sounds.items():assert sounds[key]==value
    for key,value in original_profile.items():
        if key not in ('action_evidence','action_contexts','required_clips','animation_sha256','segmented_reload','source_reload_contract'):assert profile[key]==value
    # Serialize native before binding its digest, then preflight all writes.
    preview=scratch/'native-animation.json';write(preview,native);profile['animation_sha256']=sha(preview.read_bytes())
    backup=scratch/'backup';changed=[]
    for path,value in mutations.items():
        saved=_project_path(backup/path.relative_to(repo));saved.parent.mkdir(parents=True,exist_ok=True)
        if not saved.exists():shutil.copy2(path,saved)
        write(path,value);changed.append(dict(path=str(path),sha256=sha(path.read_bytes())))
    for target,path in staged_files.items():
        if not target.exists():target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,target);changed.append(dict(path=str(target),sha256=sha(target.read_bytes())))
    evidence=dict(schema=1,weapon=slug,root=str(root),timeline=timeline,stages=stage_proof,poses=pose_proof,
        audio=events,excluded_sequence_markers=excluded,resources=changed,
        original_gameplay_output=gameplay_outputs,
        scope=('Own 2 source clips and marker audio; preserve separately proved native independent phase contract'
            if timeline.get('phase_clock')=='native_independent' else
            'Own 2 source clips and their marker audio; explicit existing MC full-loop feed adapter; no native feed callback claim'))
    write(scratch/'installed.json',evidence);print(dict(installed=len(changed),stages=stage_tags,timeline=timeline))
    return evidence


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--repo',type=Path,required=True);p.add_argument('--scratch',type=Path,required=True);p.add_argument('--vgmstream',type=Path,required=True)
    p.add_argument('--sync-source-only',action='store_true')
    a=p.parse_args()
    if a.sync_source_only:sync_converted(a.root,a.weapon,a.repo,a.scratch)
    else:install(a.root,a.weapon,a.repo,a.scratch,a.vgmstream)
