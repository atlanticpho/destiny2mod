"""Convert original standard Sparrow Wwise media; retain independent play layers.

Source event identity is checked against the bank header. Wwise RTPC/DSP is
preserved as evidence, not claimed to execute in Minecraft's positional mixer.
"""
import json,sys,shutil,subprocess,hashlib,xml.etree.ElementTree as ET
from pathlib import Path
import soundfile as sf
REPO=Path(__file__).resolve().parents[2];sys.path.insert(0,str(REPO/'tools/weapon_pipeline'))
from bind_mountaintop_audio import field
from native_audio_runtime import layers
ROOT=Path('E:/A1/mobility/sparrow/presentation/engine')
ASSETS=REPO/'src/main/resources/assets/destiny2mod'
ROLES={'engine':'80D49C83','boost_engine':'80D49C77','idle_jet':'80D49C86','cruise_jet':'80D49C89','boost_jet':'80D49C74'}
def main():
    sources={s['sound']:s for s in json.loads((ROOT/'sources.json').read_text())}
    tree=ET.fromstring('<banks>'+(ROOT/'banks.xml').read_text()+'</banks>')
    banks={Path(b.get('filename')).stem:{field(n,'ulID'):n for n in b.findall('./object[@name="HircChunk"]/list/object')} for b in tree}
    definitions={};runtime={};evidence={};files={}
    for role,tag in ROLES.items():
        source=sources[tag];nodes=banks[source['bank']];event=nodes[int(source['event'],16)]
        plays=[];resets=[]
        for action in event.findall('.//field[@name="ulActionID"]'):
            n=nodes[int(action.get('value'))]
            if n.get('name')=='CAkActionSetAkProp' and field(n,'ulActionType')==0x0903:
                resets.append(field(n,'idExt'));continue # voices start at neutral pitch
            if n.get('name')!='CAkActionPlay':raise ValueError('Expected play event, got '+n.get('name'))
            plays.append(field(n,'idExt'))
        switches={field(n,'ulGroupID'):field(n,'ulDefaultSwitch') for n in nodes.values() if n.get('name')=='CAkSwitchCntr'}
        media={json.loads((ROOT/'raw'/f'{w}.json').read_text(encoding='utf-8-sig'))['metadata']['Reference']['Hash32']:w for w in source['wems']}
        runtime[role]=[];voices=[]
        for root in plays:
            for leaf,selection in layers(nodes,root,switches,allow_continuous=True):
                key=f'sparrow.{role}_{leaf}';sounds=[]
                for choice in selection:
                    wem=media[choice['media']];out=ASSETS/'sounds/sparrow'/f'{wem.lower()}.ogg';out.parent.mkdir(parents=True,exist_ok=True)
                    if wem not in files:
                        shutil.copyfile(ROOT/'raw'/f'{wem}.bin',ROOT/f'{wem}.wem')
                        subprocess.run(['D:/download/Charm_Latest/ThirdParty/vgmstream/vgmstream-cli.exe','-i','-o',str(ROOT/f'{wem}.wav'),str(ROOT/f'{wem}.wem')],check=True,stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
                        samples,rate=sf.read(ROOT/f'{wem}.wav',always_2d=True)
                        # libsndfile's Windows Vorbis encoder exhausts the native
                        # stack with a whole long loop in one write. Bound chunks.
                        with sf.SoundFile(out,'w',rate,1,format='OGG',subtype='VORBIS') as dest:
                            for offset in range(0,len(samples),4096):
                                dest.write(samples[offset:offset+4096].mean(axis=1))
                        files[wem]=dict(source_sha256=hashlib.sha256((ROOT/'raw'/f'{wem}.bin').read_bytes()).hexdigest(),rate=rate,frames=len(samples),source_channels=samples.shape[1],output_sha256=hashlib.sha256(out.read_bytes()).hexdigest())
                    sounds.append(dict(name='destiny2mod:sparrow/'+wem.lower(),stream=False))
                definitions[key]=dict(sounds=sounds,subtitle='subtitle.destiny2mod.sparrow.engine');runtime[role].append('destiny2mod:'+key)
                voices.append(dict(root=root,leaf=leaf,selection=selection))
        evidence[role]=dict(**source,switch_defaults=switches,reset_pitch_targets=resets,voices=voices,bank_sha256=hashlib.sha256((ROOT/'raw'/f"{source['bank']}.bin").read_bytes()).hexdigest())
    path=ASSETS/'sounds.json';sounds=json.loads(path.read_text());sounds.update(definitions);path.write_text(json.dumps(sounds,ensure_ascii=False,indent=2)+'\n')
    out=ASSETS/'mobility';out.mkdir(parents=True,exist_ok=True);(out/'sparrow_audio.json').write_text(json.dumps(runtime,indent=2))
    (REPO/'docs/mobility/engine-audio-source.json').write_text(json.dumps(dict(roles=evidence,files=files,mc_adapter='Positional mono downmix, mount/boost/speed dispatch and short gain crossfades. Wwise switch defaults retained; original RTPC/DSP and random no-repeat are not executed.'),indent=2))
    print('Exported',len(files),'original audio media and',len(definitions),'independent voices')
if __name__=='__main__':main()
