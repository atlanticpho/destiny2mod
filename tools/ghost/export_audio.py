"""Bind the six verified Ghost clips to their original one-shot Wwise events.

Requires typed tag extraction and wwiser XML in E:/A1/ghost/presentation.
Unknown sequence dispatch is retained in the report, never substituted with audio.
"""
import json, shutil, struct, subprocess, sys, xml.etree.ElementTree as ET
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'weapon_pipeline'))
from bind_mountaintop_audio import clip_events, field, media_branch, read, write, sha
from bind_native_audio import event_root
from inspect_clips import array
import soundfile as sf

REPO=Path(__file__).resolve().parents[2]
ROOT=Path('E:/A1/ghost/presentation'); RAW=ROOT/'raw'
ASSETS=REPO/'src/main/resources/assets/destiny2mod'
VGM=Path('D:/download/Charm_Latest/ThirdParty/vgmstream/vgmstream-cli.exe')
tags=dict(summon='80A8A445',idle='80A8A444',recall='80A8A446',scan_start='80A8A45D',scan_loop='80A8A45E',scan_end='80A8A45F')
links={r['hash64']:r['target'] for r in read(ROOT/'hash64_links.json')}
tree=ET.fromstring('<banks>'+(ROOT/'audio_banks.xml').read_text(encoding='utf-8')+'</banks>')
nodes={Path(b.get('filename')).stem:{field(n,'ulID'):n for n in b.findall('./object[@name="HircChunk"]/list/object')} for b in tree}
definitions={};evidence={};files={};timelines={};sequences=[]
for role,tag in tags.items():
    path=RAW/f'{tag}.bin'
    if not path.exists():path=Path('E:/A1/ghost/source/raw')/f'{tag}.bin'
    data=path.read_bytes();markers=[]
    for event in clip_events(data):
        target=links[event['hash64']];meta=read(RAW/f'{target}.json')['metadata']
        pointer=event['offset']+20;start=pointer+struct.unpack_from('<q',data,pointer)[0]
        name=data[start:data.index(b'\0',start)].decode('utf-8')
        if meta['Reference']['Hash32']!=0x80809738:
            sequences.append(dict(role=role,clip=tag,path=name,target=target,package_class=f"{meta['Reference']['Hash32']:08X}",**event));continue
        sound_id='ghost.native_'+target.lower()
        if sound_id not in definitions:
            source=(RAW/f'{target}.bin').read_bytes();bank=f'{struct.unpack_from("<I",source,24)[0]:08X}'
            wems=[f'{struct.unpack_from("<I",source,o)[0]:08X}' for o in array(source,32,4)]
            media={read(RAW/f'{w}.json')['metadata']['Reference']['Hash32']:w for w in wems}
            root=event_root(nodes[bank]);leaves=media_branch(nodes[bank],root,{})
            entries=[]
            for leaf in leaves:
                wem=media[leaf['media']];output=ASSETS/'sounds/ghost'/f'{wem.lower()}.ogg';output.parent.mkdir(parents=True,exist_ok=True)
                if wem not in files:
                    wave=ROOT/f'{wem}.wav';binary=ROOT/f'{wem}.wem';shutil.copy2(RAW/f'{wem}.bin',binary)
                    subprocess.run([str(VGM),'-i','-o',str(wave),str(binary)],check=True,stdout=subprocess.DEVNULL)
                    samples,rate=sf.read(wave,always_2d=True)
                    # Spatial MC sounds require mono; retain measured source format in provenance.
                    channels=samples.shape[1];sf.write(output,samples.mean(axis=1),rate,format='OGG',subtype='VORBIS')
                    files[wem]=dict(source_sha256=sha(RAW/f'{wem}.bin'),sha256=sha(output),rate=rate,source_channels=channels,frames=len(samples))
                entries.append(dict(name='destiny2mod:ghost/'+wem.lower(),stream=False))
            definitions[sound_id]=dict(sounds=entries,subtitle='subtitle.destiny2mod.ghost.'+('movement' if role in ('summon','recall') else 'mechanical'))
            evidence[sound_id]=dict(source=target,path=name,bank=bank,bank_sha256=sha(RAW/f'{bank}.bin'),root=root,leaves=leaves)
        markers.append(dict(seconds=event['time'],sound='destiny2mod:'+sound_id))
    timelines[role]=markers
existing=read(ASSETS/'sounds.json') if (ASSETS/'sounds.json').exists() else {}
existing={k:v for k,v in existing.items() if not k.startswith('ghost.native_')};existing.update(definitions)
write(ASSETS/'sounds.json',existing);write(ASSETS/'animations/ghost/audio.json',dict(timelines=timelines))
write(REPO/'docs/ghost/audio_manifest.json',dict(events=evidence,files=files,timelines=timelines,unbound_sequences=sequences,
    source_clips={role:sha(Path('E:/A1/ghost/source/raw')/f'{tag}.bin') for role,tag in tags.items()},
    limitations=['Default original Wwise switch branch; equal random media choices retained.',
                 'MC volume, attenuation and mono downmix are adapters; Wwise RTPC, DSP, buses and exact no-repeat policy are not reproduced.',
                 'The arm movement sound is not the Ghost teleport sound; sequence audio remains unbound.']))
print(json.dumps(dict(events=len(evidence),files=len(files),markers=sum(map(len,timelines.values())),unbound_sequences=len(sequences))))
