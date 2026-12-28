"""Compile sword clip sound/effect references without borrowing gun or relic audio.

Only C13 targets reached by a selected sword clip are admitted. Effect sequence
groups support zero-time parallel groups and source damage-type range gates;
other schedulers remain explicit gaps. The source bank's descriptor chooses its
event, and Wwise perspective branches remain separate local/remote voices.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import shutil
import struct
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

from bind_mountaintop_audio import clip_events, field
from inspect_clips import array
from native_audio_runtime import layers
from source_motion import HERE, component_body, read, sha, write
from source_object_channels import component as object_component
from source_sound_events import decode as sound_binding
from source_weapon_audio import PERSPECTIVE, VIEWS, action_graph, sequence_sounds
from source_world_effects import DAMAGE_CHANNEL


def compile_audio(root, clips, extracted, out, settings):
    import soundfile as sf
    root, clips, extracted, out = map(Path, (root, clips, extracted, out))
    item=read(_project_path(root/'api_inventory.json')); raw_folders=sorted(p for p in extracted.rglob('raw') if p.is_dir())
    raw_folders += [extracted/'audio_dependencies/raw']
    def raw(tag):
        found=[p/f'{tag}.bin' for p in raw_folders if (p/f'{tag}.bin').exists()]
        if not found: raise FileNotFoundError('Missing original sword sound dependency '+tag)
        path=found[0]; data=path.read_bytes(); meta=read(path.with_suffix('.json'))
        if sha(data).lower()!=meta['sha256'].lower():raise ValueError('Changed source '+tag)
        return path
    def bridge(action, tags):
        missing=sorted(set(tags))
        if not missing:return
        request=extracted/(action+'_compile.txt');request.write_text('\n'.join(missing)+'\n')
        subprocess.run([settings['powershell'],'-NoProfile','-File',str(HERE/'charm_bridge.ps1'),
            '-Action',action,'-TagList',str(request),'-OutputDirectory',str(extracted),
            '-GameDirectory',settings['game_directory'],'-CharmDirectory',settings['charm_directory']],check=True)
    links={}
    for p in sorted([*extracted.rglob('resolved64.json'),*extracted.rglob('hash64_links.json')]):
        if p.exists():links.update({x['hash64']:x['target'] for x in read(p)})
    selected=read(clips)
    tags=[r['tag'] for r in selected['clips']]
    clip_data={}
    for tag in tags:
        candidates=list(_project_path(Path(settings['clip_source'])).rglob(tag+'.bin')) if settings.get('clip_source') else list(clips.parent.parent.joinpath('sword-player').rglob(tag+'.bin'))
        if not candidates:raise FileNotFoundError('Missing selected source clip '+tag)
        clip_data[tag]=candidates[0].read_bytes()
    markers={t:clip_events(b) for t,b in clip_data.items()}
    references={}; gaps=[]; non_audio=[]
    for tag, rows in markers.items():
        references[tag]=[]
        for m in rows:
            if 'hash64' not in m:
                gaps.append(dict(clip=tag,marker=m,reason='Named clip event lacks an owned sword sound table'));continue
            if not int(m['hash64'],16):continue
            target=links.get(m['hash64'])
            if not target:
                gaps.append(dict(clip=tag,marker=m,reason='Unresolved C13 hash64'));continue
            path=raw(target);data=path.read_bytes();kind=read(path.with_suffix('.json'))['metadata']['Reference']['Hash32']
            if kind==0x80809738:
                references[tag].append(dict(time_seconds=m['time'],sound=target,marker=m));continue
            if kind!=0x80809ad8:
                non_audio.append(dict(clip=tag,marker=m,target=target,schema=f'{kind:08X}'));continue
            components=[f'{struct.unpack_from("<I",data,a)[0]:08X}' for a in array(data,8,12)]
            graphs=[];sequences=[]
            for c in components:
                b=raw(c).read_bytes();_,sc=component_body(b)
                if sc==0x80809597:graphs.append(object_component(b,c))
                if sc==0x80808179:sequences.append((c,b))
            count=0
            for c,b in sequences:
                for node in sequence_sounds(b,links):
                    start=m['time']+node['start'];gates=[];admitted=True
                    for parent in node['parent_chain']:
                        start+=parent['start'];sc=parent['schema']
                        if parent.get('start_predicate') or parent.get('finish_predicate'):
                            admitted=False;break
                        if sc=='808091E3':continue
                        if sc!='808091D9':admitted=False;break
                        at=parent['offset'];low,high,index,key=struct.unpack_from('<ffII',b,at+64)
                        key=f'{key:08X}'
                        alias=[e for g in graphs for e in g['namespace_tables']['parent']
                               if e['target_hash']==key and e['hash']=='49FCE899']
                        if len(alias)!=1 or any(b[at+48:at+64]):admitted=False;break
                        value=DAMAGE_CHANNEL[item['element']]
                        gates.append(dict(source=parent,input_key=key,alias=alias[0],minimum=low,
                            maximum=high,value=value,passes=low<=value<high,
                            adapter='MC inventory element to native damage-type channel palette'))
                    if not admitted:
                        gaps.append(dict(clip=tag,marker=m,sequence=c,node=node,reason='Unsupported effect scheduler/gate'));continue
                    if any(not g['passes'] for g in gates):continue
                    references[tag].append(dict(time_seconds=round(start,7),sound=node['sound'],
                        marker=m,entity=target,sequence=c,sequence_sha256=sha(b),node=node,gates=gates));count+=1
            if not count:non_audio.append(dict(clip=tag,marker=m,target=target,
                reason='Reached effect has no admitted sound nodes',sequence_components=[s[0] for s in sequences]))
    sounds={r['sound'] for rows in references.values() for r in rows};banks={};wem_tags=set()
    for s in sounds:
        b=raw(s).read_bytes();banks[s]=f'{struct.unpack_from("<I",b,24)[0]:08X}'
        wem_tags.update(f'{struct.unpack_from("<I",b,a)[0]:08X}' for a in array(b,32,4))
    missing=[]
    for t in set(banks.values())|wem_tags:
        try:raw(t)
        except FileNotFoundError:missing.append(t)
    bridge('tags',missing)
    out.mkdir(parents=True,exist_ok=True);research=out/'evidence';research.mkdir(exist_ok=True)
    for bank in set(banks.values()):shutil.copy2(raw(bank),research/(bank+'.bnk'))
    nodes={}
    if banks:
        xml=research/'banks.xml'
        subprocess.run([sys.executable,str(_project_path(HERE.parent.parent/'build/weapon-tools/wwiser/wwiser.py')),
            '-d','xml','-dn',str(xml.with_suffix('')),*[str(research/(b+'.bnk')) for b in sorted(set(banks.values()))]],check=True)
        tree=ET.fromstring('<banks>'+xml.read_text(encoding='utf-8')+'</banks>')
        nodes={_project_path(Path(b.get('filename'))).stem:{field(n,'ulID'):n for n in b.findall('./object[@name="HircChunk"]/list/object')} for b in tree}
    from source_audio_dependencies import Dependencies
    deps=Dependencies(extracted,nodes,raw,settings['game_directory'],settings['charm_directory'],
        settings['powershell'],_project_path(HERE.parent.parent/'build/weapon-tools/wwiser/wwiser.py'))
    media={read(raw(w).with_suffix('.json'))['metadata']['Reference']['Hash32']:w for w in wem_tags}
    definitions={};files={};bound={};proof=[]
    for s,bank in sorted(banks.items()):
        ns=deps.view(bank);binding=sound_binding(raw(s).read_bytes(),read(raw(s).with_suffix('.json')),ns,bank)
        graph=action_graph(ns,ns[int(binding['entry_event'],16)])
        if graph['stop'] or graph['breaks'] or graph['properties']:raise ValueError('Sword audio requires lifecycle processing')
        bound[s]={}
        for view,value in VIEWS.items():
            events=[]
            for start in graph['play']:
                for voice,selection in layers(ns,start,{PERSPECTIVE:value},allow_silence=True):
                    deps.resolve_media({leaf['media'] for leaf in selection},media);entries=[]
                    for leaf in selection:
                        wem=media[leaf['media']];source=deps.path(wem);key=sha(source.read_bytes())+('_mono' if view=='remote' else '')
                        wav=research/(wem+'.wav');dest=out/'assets/destiny2_shared/sounds/by_content'/(key+'.ogg')
                        if key not in files:
                            if not wav.exists() or sf.info(wav).channels > 2:
                                binary=research/(wem+'.wem');shutil.copy2(source,binary)
                                subprocess.run([settings['vgmstream'],'-i','-D','2','-o',str(wav),str(binary)],check=True,stdout=subprocess.DEVNULL)
                            samples,rate=sf.read(wav,always_2d=True);dest.parent.mkdir(parents=True,exist_ok=True)
                            sf.write(dest,samples.mean(axis=1) if view=='remote' else samples,rate,format='OGG',subtype='VORBIS')
                            files[key]=dict(source=wem,source_sha256=sha(source.read_bytes()),output_sha256=sha(dest.read_bytes()),
                                sample_rate=rate,channels=1 if view=='remote' else samples.shape[1],duration_seconds=len(samples)/rate)
                        entries.append(dict(name='destiny2_shared:by_content/'+key,stream=False))
                    name=f'source_sword.{s.lower()}.{view}.{voice}'
                    definitions[name]=dict(sounds=entries);events.append('destiny2_shared:'+name)
                    proof.append(dict(sound=s,bank=bank,binding=binding,view=view,root=start,voice=voice,leaves=selection))
            bound[s][view]=events
    compiled={}
    for tag,rows in references.items():
        compiled[tag]=[dict(r,local_sounds=bound[r['sound']]['local'],remote_sounds=bound[r['sound']]['remote']) for r in rows]
    report=dict(schema=1,source_strategy='DESTINY2_LATEST',inventory_hash=item['hash'],
        clips=compiled,source_references=references,non_audio_markers=non_audio,gaps=gaps,
        clip_sha256={k:sha(v) for k,v in clip_data.items()},voices=proof,files=files,dependencies=deps.report(),
        audio_marker_binding_complete=not gaps,all_sword_combat_audio_recovered=False,
        unresolved_scope='C1A engine combat notifications and weapon impact/guard sound dispatch are not decoded',
        timing='Original C13 frame/30 plus sequence starts; host retimes with the same action speed',
        mixing='Source simultaneous voices/random alternatives/perspective branches; MC attenuation, native RTPC/DSP not executed')
    write(out/'assets/destiny2_shared/sounds.json',definitions);write(out/'source_sword_audio_report.json',report)
    print(dict(clips=len(compiled),markers=sum(map(len,compiled.values())),files=len(files),gaps=len(gaps)))
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--root',required=True);p.add_argument('--clips',required=True)
    p.add_argument('--extracted',required=True);p.add_argument('--out',required=True);p.add_argument('--settings',required=True)
    a=p.parse_args();compile_audio(a.root,a.clips,a.extracted,a.out,read(a.settings))
