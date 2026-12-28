"""Re-decode installed multichannel source voices using the native layout mixer.

Only channel layout changes for MC OpenAL; exact frame count and rate must stay.
The default stages results. --install synchronizes owned caches/packs/resources.
"""
import argparse,subprocess,shutil
from pathlib import Path
from source_motion import read,write,sha
from audio_encoding import write_vorbis


def run(repo,root,out,vgmstream,install=False):
    import soundfile as sf
    repo,root,out=Path(repo),Path(root),Path(out);out.mkdir(parents=True,exist_ok=True)
    report=read(root/'direct_export_report.json');slug=report['weapon']
    installed=repo/'src/main/resources/assets/destiny2_gunpack/sounds'/slug
    rows=[];replacements={}
    for path in sorted(installed.glob('*.ogg')):
        before=sf.info(path)
        if before.channels<=2:continue
        tag=path.stem.upper()
        if len(tag)!=8 or any(c not in '0123456789ABCDEF' for c in tag):
            raise ValueError('Multichannel voice lacks direct source WEM id: '+path.name)
        source=next((p for p in (root/'source/audio'/(tag+'.wem'),root/'source/raw'/(tag+'.bin')) if p.exists()),None)
        if source is None:raise ValueError('Missing original audio '+tag)
        metadata=subprocess.run([str(vgmstream),'-m',str(source)],check=True,capture_output=True,text=True).stdout
        wav=out/(tag+'.wav');proc=subprocess.run([str(vgmstream),'-i','-D','2','-o',str(wav),str(source)],check=True,capture_output=True,text=True)
        samples,rate=sf.read(wav,always_2d=True)
        if samples.shape[1] not in (1,2) or len(samples)!=before.frames or rate!=before.samplerate:
            raise ValueError('Source stereo conversion changed timeline/rate: '+tag)
        staged=out/'staged'/path.name;staged.parent.mkdir(parents=True,exist_ok=True);write_vorbis(staged,samples,rate)
        after=sf.info(staged)
        if after.frames!=before.frames or after.samplerate!=before.samplerate or after.channels!=samples.shape[1]:
            raise ValueError('Vorbis output timeline changed: '+tag)
        bases=[repo/'src/main/resources/assets/destiny2_gunpack/sounds'/slug,
               root/'converted/sounds',root/'converted/first_person/sounds',
               root/'resourcepack/assets/destiny2_gunpack/sounds',
               Path(report['resource_folder'])/'assets/destiny2_gunpack/sounds']
        targets=sorted({p for base in bases if base.exists() for p in base.rglob(path.name)})
        old={str(p):sha(p.read_bytes())for p in targets};new=sha(staged.read_bytes())
        row=dict(source=tag,source_sha256=sha(source.read_bytes()),source_metadata=metadata,decoder=proc.stdout,
                 channels_before=before.channels,channels_after=after.channels,frames=after.frames,rate=rate,
                 staged=str(staged),sha256=new,targets=old,adapter='vgmstream native channel-layout downmix for MC mono/stereo')
        rows.append(row);replacements.update({v:new for v in old.values()})
        if install:
            for p in targets:
                backup=out/'before'/sha(str(p).encode())[:16]/p.name;backup.parent.mkdir(parents=True,exist_ok=True)
                if not backup.exists():shutil.copy2(p,backup)
                shutil.copy2(staged,p)
    if install:
        def update(value):
            if isinstance(value,str):return replacements.get(value,value)
            if isinstance(value,list):return [update(v)for v in value]
            if isinstance(value,dict):
                result={k:update(v)for k,v in value.items()}
                if result.get('sha256') in replacements.values() and result.get('channels',0)>2:
                    result['channels']=2;result['channel_adapter']='vgmstream native-layout downmix; unchanged sample count/rate'
                return result
            return value
        for p in [root/'direct_export_report.json',*[root/'converted'/name for name in ('audio_report.json','native_audio_report.json','player_audio_report.json','source_weapon_audio_report.json')]]:
            if p.exists():write(p,update(read(p)))
        for row in rows:
            for target in row['targets']:
                info=sf.info(target)
                if info.channels>2 or info.frames!=row['frames'] or info.samplerate!=row['rate']:raise ValueError('Installed source audio format changed')
    result=dict(schema=1,weapon=slug,status='installed' if install else 'staged',voices=rows,source_timeline_preserved=True)
    write(out/'receipt.json',result);print(slug,result['status'],len(rows),'voices');return result

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--repo',type=Path,default=Path.cwd());p.add_argument('--root',required=True,type=Path);p.add_argument('--output',required=True,type=Path);p.add_argument('--vgmstream',required=True,type=Path);p.add_argument('--install',action='store_true')
    a=p.parse_args();run(a.repo,a.root,a.output,a.vgmstream,a.install)
