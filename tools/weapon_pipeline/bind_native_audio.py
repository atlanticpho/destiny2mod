"""Bind source animation markers using each weapon's own sound resource table.

This stage binds one-shot animation sounds, not the gameplay shot, environment
tails or projectile mixer. Ambiguous Wwise graphs remain explicit unresolved
entries instead of becoming random variants of unrelated layers.
"""
import argparse
import copy
import json
from pathlib import Path
import shutil
import struct
import subprocess
import sys
import uuid
import xml.etree.ElementTree as ET
from bind_mountaintop_audio import clip_events, field, media_branch, read, write, sha
from inspect_clips import array
from native_family import match
from decode_action_selectors import fnv

HERE = Path(__file__).resolve().parent


def event_root(nodes, binding=None):
    if binding is not None:
        ident=int(binding['entry_event'],16)
        event=nodes.get(ident)
        if event is None or event.get('name')!='CAkEvent':
            raise ValueError('Missing referenced animation sound entry event')
        events=[event]
    else:
        events = [n for n in nodes.values() if n.get('name') == 'CAkEvent']
    if len(events) != 1:
        raise ValueError('Ambiguous Wwise event')
    actions = [nodes[int(f.get('value'))] for f in events[0].findall('.//field[@name="ulActionID"]')]
    if len(actions) != 1 or actions[0].get('name') != 'CAkActionPlay':
        raise ValueError('Layered or non-play Wwise action requires an adapter')
    return field(actions[0], 'idExt')


def alias_sources(profile):
    return {alias: row['layer']['clip'] if 'layer' in row else row['candidates'][0]['clip']
            for alias, row in profile['action_evidence'].items()}


def apply_timeline(document, timelines, aliases=None):
    result = copy.deepcopy(document)
    for name, clip in result['animations'].items():
        tag = name.split('.')[-1].upper() if name.startswith('native.') else (aliases or {}).get(name)
        if tag not in timelines:
            raise ValueError('Animation has no verified source mapping: '+name)
        clip.pop('sound_effects', None)
        if timelines[tag]:
            clip['sound_effects'] = copy.deepcopy(timelines[tag])
    return result


def motion_clip_paths(root,native,motion_owner,ownership):
    """Resolve each clip through its owner, including discovered named layers."""
    source=root/'source'/('player_motion' if motion_owner=='player' else '')
    paths={}
    layer_path=root/'converted/source_player_layers_report.json'
    layer=read(layer_path).get('source',{}) if motion_owner=='player' and layer_path.exists() else {}
    for name in native['animations']:
        if not name.startswith('native.'):raise ValueError('Source-only audio requires original clip identity')
        tag=name.split('.')[-1].upper();path=source/'raw'/f'{tag}.bin'
        digest=ownership['source_sha256'].get(tag)
        if not digest and tag==layer.get('tag'):
            from source_player_layers import owned_layer_reference
            from decode_action_selectors import decode_layer_links
            reference=owned_layer_reference(source)
            if reference!=layer.get('source_layer'):raise ValueError('Changed player layer owner')
            folder=root/'source/player_layers';table=folder/'raw'/f"{reference['target']}.bin"
            if sha(table)!=layer.get('source_layer_sha256'):raise ValueError('Changed player layer table')
            links={r['hash64']:r['target'] for r in read(folder/'hash64_links.json')}
            nodes=[n for r in decode_layer_links(table.read_bytes(),links,{}) if r['name_hash']==fnv('sprint')
                   for g in r['groups'] for n in g['nodes']]
            if layer.get('source_node') not in nodes:raise ValueError('Changed player layer clip reference')
            path=folder/'raw'/f'{tag}.bin';digest=layer.get('sha256')
        if not digest or not path.exists() or sha(path)!=digest:
            raise ValueError('Animation bytes differ from discovered source: '+tag)
        paths[tag]=path
    return paths


def restore_player_timeline(root, slug, document, clip_paths):
    """Reattach decoded markers after pose regeneration, verifying source edges again."""
    root=Path(root);source=root/'source'
    report=read(root/'converted/player_audio_report.json')
    if report.get('weapon')!=slug or report.get('motion_owner')!='player':
        raise ValueError('Audio report belongs to a different source owner')
    links={}
    for folder in (source,source/'player_motion',source/'player_audio_events'):
        if (folder/'hash64_links.json').exists():
            links.update({r['hash64']:r['target'] for r in read(folder/'hash64_links.json')})
    named={}
    for row in read(source/'sounds.json'):
        if row.get('event'):named.setdefault(row['event'],set()).add(row['sound'])
    definitions=read(root/'converted/sounds.json');timelines={};verified_banks=set()
    for tag,path in clip_paths.items():
        timeline=report['timelines'].get(tag,{})
        markers=clip_events(path.read_bytes())
        for time,entry in timeline.items():
            effect=entry['effect'].removeprefix('destiny2_gunpack:')
            evidence=report['events'].get(effect)
            if not evidence or effect not in definitions:raise ValueError('Missing decoded audio event '+effect)
            targets=set()
            for marker in markers:
                if abs(marker['time']-float(time))>1e-6:continue
                if 'hash64' in marker:targets.add(links.get(marker['hash64']))
                else:targets.update(named.get(marker.get('event_hash'),set()))
            if evidence['sound'] not in targets:raise ValueError('Audio marker no longer matches original clip '+tag)
            bank=evidence['bank']
            if bank not in verified_banks:
                files=[folder/'raw'/f'{bank}.bin' for folder in (source/'player_audio_events',source,source/'player_motion')]
                actual=next((p for p in files if p.exists()),None)
                if actual is None or sha(actual)!=evidence['bank_sha256']:raise ValueError('Changed source audio bank '+bank)
                verified_banks.add(bank)
        timelines[tag]=timeline
    return apply_timeline(document,timelines)


def source_timeline_context(root,slug,native,motion_owner='weapon'):
    """A part preview can bind source markers without a player/weapon profile."""
    source=root/'source';out=root/'converted'
    if motion_owner=='player':source=source/'player_motion'
    ownership=read(out/('player_motion_discovery.json' if motion_owner=='player' else 'source_motion_discovery.json'))
    selectors=read(out/'native'/f'{slug}_{"player" if motion_owner=="player" else "owned"}_selectors.json')
    if selectors['source']!=ownership['resources']['selector']['tag']:
        raise ValueError('Selector does not belong to discovered source')
    paths=motion_clip_paths(root,native,motion_owner,ownership)
    return dict(selectors=selectors,action_evidence={},clip_paths=paths)


def bind(root, slug, wwiser, vgmstream, game, charm, powershell, timeline_only=False,motion_owner='weapon'):
    import soundfile as sf
    if motion_owner=='player' and not timeline_only:raise ValueError('Player-only motion requires timeline-only mode')
    source=root/'source';out=root/'converted';research=source/('player_audio_events' if motion_owner=='player' else 'audio_events');raw=research/'raw'
    motion_source=source/'player_motion' if motion_owner=='player' else source
    raw.mkdir(parents=True,exist_ok=True)
    profile={} if timeline_only else match(source)
    if not timeline_only and not profile:raise ValueError('No verified native family for animation audio')
    native_path=out/'animations'/f'{slug}_{"player" if motion_owner=="player" else "native"}.animation.json';native=read(native_path)
    if timeline_only:
        runtime=source_timeline_context(root,slug,native,motion_owner)
    else:runtime=read(out/'native'/f'{slug}_runtime.json')
    clip_paths=runtime.get('clip_paths') or {n.split('.')[-1].upper():motion_source/'raw'/f'{n.split(".")[-1].upper()}.bin'
                                           for n in native['animations']}
    markers={tag:clip_events(path.read_bytes()) for tag,path in clip_paths.items()}
    def extract(tags, action='tags'):
        tags=sorted(set(tags))
        if not tags:return
        request=research/'requested.txt';request.write_text('\n'.join(tags)+'\n',encoding='ascii')
        subprocess.run([powershell,'-NoProfile','-File',str(HERE/'charm_bridge.ps1'),'-Action',action,
                        '-GameDirectory',game,'-CharmDirectory',charm,'-TagList',str(request),
                        '-OutputDirectory',str(research)],check=True)
    def rawfile(tag):
        return next((p for p in (raw/f'{tag}.bin',source/'raw'/f'{tag}.bin',motion_source/'raw'/f'{tag}.bin') if p.exists()),raw/f'{tag}.bin')
    links={}
    for path in (source/'hash64_links.json',motion_source/'hash64_links.json',research/'hash64_links.json'):
        if path.exists():links.update({r['hash64']:r['target'] for r in read(path)})
    wanted={e['hash64'] for events in markers.values() for e in events if 'hash64' in e}
    if wanted-links.keys():
        for tag in markers:shutil.copy2(clip_paths[tag],raw/f'{tag}.bin')
        extract(markers,'links');links.update({r['hash64']:r['target'] for r in read(research/'hash64_links.json')})
    direct={links[h] for h in wanted if h in links}
    extract(t for t in direct if not rawfile(t).with_suffix('.json').exists())
    rows=read(source/'sounds.json')
    non_audio=set()
    for tag in sorted(direct):
        if read(rawfile(tag).with_suffix('.json'))['metadata']['Reference']['Hash32']!=0x80809738:
            non_audio.add(tag);continue
        data=rawfile(tag).read_bytes()
        rows.append(dict(sound=tag,source_kind='direct_clip_event',
                         wems=[f'{struct.unpack_from("<I",data,o)[0]:08X}' for o in array(data,32,4)]))
    banks={r['sound']:f'{struct.unpack_from("<I",rawfile(r["sound"]).read_bytes(),24)[0]:08X}' for r in rows}
    extract(t for t in {*banks.values(),*(w for r in rows for w in r['wems'])} if not rawfile(t).exists())
    for bank in set(banks.values()):shutil.copy2(rawfile(bank),research/f'{bank}.bnk')
    xml=research/'animation_banks.xml'
    subprocess.run([sys.executable,str(wwiser),'-d','xml','-dn',str(xml.with_suffix('')),
                    *[str(research/f'{b}.bnk') for b in sorted(set(banks.values()))]],check=True)
    tree=ET.fromstring('<banks>'+xml.read_text(encoding='utf-8')+'</banks>')
    nodes={Path(b.get('filename')).stem:{field(n,'ulID'):n for n in b.findall('./object[@name="HircChunk"]/list/object')} for b in tree}
    media={read(rawfile(w).with_suffix('.json'))['metadata']['Reference']['Hash32']:w for r in rows for w in r['wems']}
    switches={int(k):v for k,v in profile.get('audio_attached_switches',{}).items()}
    definitions={};events={};by_hash={};by_sound={};failures={};files={};sound_bindings={}
    def add_event(name,tag,start,leaves,mono=False):
        event_id=slug+('.player_source_' if motion_owner=='player' else '.source_')+name
        if not leaves:raise ValueError('Empty media branch')
        tags=[media[leaf['media']] for leaf in leaves]
        entries=[]
        for wem in tags:
            file_id=wem.lower()+('_mono' if mono else '')
            target=out/'sounds'/slug/(file_id+'.ogg');target.parent.mkdir(parents=True,exist_ok=True)
            cached=out/'sounds/native'/(wem.lower()+'.ogg')
            if cached.exists() and sf.info(cached).channels <= 2:shutil.copy2(cached,target)
            else:
                wave=research/(wem+'.wav');binary=research/(wem+'.wem');shutil.copy2(rawfile(wem),binary)
                subprocess.run([str(vgmstream),'-i','-D','2','-o',str(wave),str(binary)],check=True,stdout=subprocess.DEVNULL)
                from audio_encoding import write_vorbis
                samples,rate=sf.read(wave);write_vorbis(target,samples,rate)
            if mono:
                from audio_encoding import write_vorbis
                samples,rate=sf.read(target,always_2d=True);write_vorbis(target,samples.mean(axis=1),rate)
            info=sf.info(target)
            files[file_id]=dict(path=str(target),sha256=sha(target),source_sha256=sha(rawfile(wem)),
                            frames=info.frames,sample_rate=info.samplerate,channels=info.channels)
            entries.append(dict(name=f'destiny2_gunpack:{slug}/{file_id}',stream=False))
        definitions[event_id]=dict(sounds=entries);effect='destiny2_gunpack:'+event_id
        events[event_id]=dict(sound=tag,bank=banks[tag],bank_sha256=sha(rawfile(banks[tag])),
                             root=start,media=leaves,mono=mono)
        if tag in sound_bindings:events[event_id]['sound_event_binding']=sound_bindings[tag]
        return effect
    for row in rows:
        if not row.get('event') and row.get('source_kind')!='direct_clip_event':continue
        tag=row['sound']
        try:
            from source_sound_events import decode as decode_sound_events
            banknodes=nodes[banks[tag]]
            sound_bindings[tag]=decode_sound_events(rawfile(tag).read_bytes(),
                read(rawfile(tag).with_suffix('.json')),banknodes,banks[tag])
            start=event_root(banknodes,sound_bindings[tag])
            effect=add_event(tag.lower(),tag,start,media_branch(banknodes,start,switches))
        except (ValueError,KeyError,StopIteration) as exc:
            failures[tag]=type(exc).__name__+': '+str(exc);continue
        by_sound[tag]=effect
        if row.get('event'):
            if row['event'] in by_hash and by_hash[row['event']]!=effect:raise ValueError('Ambiguous animation sound event')
            by_hash[row['event']]=effect
    # Classification comes from the decoded original selector, not a guessed hash name.
    action_names={a['action_hash']:a.get('names',[]) for a in runtime['selectors']['actions']}
    timelines={};unresolved=[];excluded=[]
    for tag,markers_in_clip in markers.items():
        effects={};simultaneous=set()
        for marker in markers_in_clip:
            linked=links.get(marker.get('hash64'));effect=by_sound.get(linked) if 'hash64' in marker else by_hash.get(marker.get('event_hash'))
            if marker.get('event_hash')==fnv('fire_1'):
                excluded.append(dict(clip=tag,**marker,reason='Gameplay-confirmed shot; not animation-triggered'));continue
            if linked in non_audio:
                excluded.append(dict(clip=tag,**marker,reason='Typed reference is not a sound'));continue
            if not effect and marker.get('event_hash') in action_names:
                names=action_names[marker['event_hash']]
                if not names and marker['event_hash']==fnv('mantling'):names=['mantling']
                excluded.append(dict(clip=tag,**marker,reason='Source action marker',names=names));continue
            if not effect:
                unresolved.append(dict(clip=tag,**marker,reason=failures.get(linked,'No unique source sound binding')));continue
            time=str(marker['time'])
            if time in effects or time in simultaneous:
                effects.pop(time,None);simultaneous.add(time)
                unresolved.append(dict(clip=tag,**marker,reason='Simultaneous voices require layered playback'));continue
            effects[time]=dict(effect=effect)
        timelines[tag]=effects
    audio_runtime={}
    if not timeline_only:
        from native_audio_runtime import compile_runtime
        audio_runtime=compile_runtime(slug,profile,rows,banks,nodes,lambda bank:sha(rawfile(bank)),
                                      add_event,markers,alias_sources(runtime),native['animations'])
        write(out/'native'/f'{slug}_audio_runtime.json',audio_runtime)
        display_fragment=out/'native'/f'{slug}_display_fragment.json'
        display=read(display_fragment);display['sounds']=dict(shoot=audio_runtime['local_shot'][0],dry_fire=audio_runtime['dry_fire']['local'][0])
        write(display_fragment,display)
    write(native_path,apply_timeline(native,timelines))
    final_path=out/'animations'/f'{slug}.animation.json'
    if not timeline_only:write(final_path,apply_timeline(read(final_path),timelines,alias_sources(runtime)))
    sounds=read(out/'sounds.json') if (out/'sounds.json').exists() else {}
    prefix=slug+('.player_source_' if motion_owner=='player' else '.source_')
    sounds={k:v for k,v in sounds.items() if not k.startswith(prefix)};sounds.update(definitions);write(out/'sounds.json',sounds)
    bbpath=out/f'{slug}_{"player" if motion_owner=="player" else "native"}.bbmodel'
    if bbpath.exists():
        bb=read(bbpath)
        for anim in bb['animations']:
            tag=anim['name'].split('.')[-1].upper()
            effect=anim.setdefault('animators',{}).setdefault('effects',dict(name='effects',type='effect',keyframes=[]))
            effect['keyframes']=[k for k in effect['keyframes'] if not k.get('weapon_pipeline_audio')]
            for time,value in timelines[tag].items():
                sound=value['effect'];media_path=definitions[sound.split(':')[1]]['sounds'][0]['name'].split(':')[1]
                effect['keyframes'].append(dict(channel='sound',time=float(time),weapon_pipeline_audio=True,
                    uuid=str(uuid.uuid5(uuid.NAMESPACE_URL,slug+'/'+tag+'/'+time+'/'+sound)),
                    data_points=[dict(effect=sound,file=str(out/'sounds'/(media_path+'.ogg')))]))
        write(bbpath,bb)
    report=dict(adapter_revision=2,weapon=slug,motion_owner=motion_owner,events=events,files=files,timelines=timelines,
        bound_markers=sum(map(len,timelines.values())),unresolved_source_markers=unresolved,
        excluded_markers=excluded,unsupported_banks=failures,
        animation_audio_complete=not unresolved,source_marker_count=sum(map(len,markers.values())),
        weapon_audio_ready=not timeline_only,full_audio_runtime_ready=False,fps=30,
        source_timeline_only=timeline_only,switch_selection='source bank defaults for preview' if timeline_only else 'explicit runtime adapter',
        projectile_audio_ready=audio_runtime.get('projectile_audio_ready',False),projectile=audio_runtime.get('projectile',{}),
        variants='Source equal weights; Minecraft random, Wwise avoid-repeat not emulated',
        remaining=['unmatched source markers','source RTPC/DSP execution','original projectile VFX dispatch and continuous ambience timing','in-game listening']
            +([] if audio_runtime.get('projectile_audio_ready') else ['projectile audio'])
            +(['runtime perspective/environment switches and confirmed-shot events'] if timeline_only else []))
    write(out/('player_audio_report.json' if motion_owner=='player' else 'native_audio_report.json'),report)
    print(json.dumps(dict(events=len(events),files=len(files),markers=report['bound_markers'],unresolved=len(unresolved))))
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    for name in ('wwiser','vgmstream','game','charm'):p.add_argument('--'+name,required=True)
    p.add_argument('--powershell',default='pwsh');p.add_argument('--timeline-only',action='store_true')
    p.add_argument('--motion-owner',choices=['weapon','player'],default='weapon');a=p.parse_args()
    bind(a.root,a.weapon,Path(a.wwiser),Path(a.vgmstream),a.game,a.charm,a.powershell,a.timeline_only,a.motion_owner)
