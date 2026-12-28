"""Bind exported Void actor Work6 records by hash64, never by playback order."""
from pathlib import Path
import sys, json, hashlib, struct, subprocess

def read(f):return json.loads(f.read_text('utf-8-sig'))

def bind(rows,run,assets,output):
    sys.path.append(str(run.parents[2]/'toolchains/research-python/weapon'))
    from void_phase_audio import build_phase_audio
    from prepare_super_work6_audio import array,parse_bank,field,value
    files={};routes={};clips={}
    archive={i['tag']:i for i in read(run/'reused-raw-sources.json')}
    links={(i['owner'],i['at']):i['target'] for i in read(run/'links.json') if i['field']=='hash64' and i['type']=='80809738'}
    def source(tag):
        if tag not in files:
            if tag in archive:
                rec=archive[tag]
            else:
                f=run/'raw'/f'{tag}.bin'
                meta=f.with_suffix('.json')
                rec=dict(read(meta),file=str(f)) if meta.is_file() else dict(file=str(f),sha256=hashlib.sha256(f.read_bytes()).hexdigest())
            data=Path(rec['file']).read_bytes()
            assert hashlib.sha256(data).hexdigest()==rec['sha256'].lower(),tag
            files[tag]=dict(rec,sha256=rec['sha256'].lower())
        return Path(files[tag]['file'])
    wav=output/'audio/wav'
    wav.mkdir(parents=True,exist_ok=True)
    decoder=run.parents[2]/'toolchains/charm/v3.3.8/runtime/ThirdParty/vgmstream/vgmstream-cli.exe'
    for row in rows:
        seq=row['sequence']['sequence']
        blob=source(seq).read_bytes()
        if seq=='80C3A08A':
            writes={}
            for tag in (seq,'80C3A1C6'):
                data=source(tag).read_bytes()
                assert struct.unpack_from('<I',data,54400)[0]==0xBCBE4D73
                assert data[18592:18596]==bytes(4) and data[18688:18692]==bytes.fromhex('42004c00')
                writes[tag],=set(struct.unpack_from('<4f',data,18720))
            assert list(writes.values())==[0.,1.]
            row['contact_writes']=writes
            if 1 in row['timing_only']:row['timing_only'].remove(1)
        selectors=set()
        for work in row['sequence']['works']:
            if work['kind']!=6:continue
            at=work['offset']
            if work['index'] not in row['timing_only']:row['timing_only'].append(work['index'])
            sound=links[seq,at+88]
            routes[seq,work['index']]=sound,at
            selectors.add(blob[at+104])
            data=source(sound).read_bytes()
            source(data[24:28][::-1].hex().upper())
            for p in array(data,32,4):
                tag=data[p:p+4][::-1].hex().upper()
                path=source(tag)
                meta=files[tag]['metadata']
                assert (meta['Type'],meta['SubType'])==(26,7)
                media='%08X'%meta['Reference']['Hash32']
                if media in clips:
                    assert clips[media][1]==tag
                    continue
                clips[media]=output,tag
                wem=wav.parent/f'{tag}.wem'
                pcm=wav/f'{tag}.wav'
                if not pcm.exists() or not wem.exists() or wem.read_bytes()!=path.read_bytes():
                    wem.write_bytes(path.read_bytes())
                    subprocess.run([str(decoder),'-i','-o',str(pcm),str(wem)],check=True,capture_output=True)
        if selectors:
            row['audio_selector'],=selectors
    assert len(routes)==13 and len(clips)==55
    init_tag,=[i for i in read(run.parent/'void-projectile-lifecycle-20261213/ward-node-3a2a3200-audio/other-audio-entries.json') if i['tag']=='80A0084E']
    bank=run.parent/'arc-skills-audio-20261028/export/banks/raw/80A605C4.bin'
    assert hashlib.sha256(bank.read_bytes()).hexdigest()==init_tag['sha256']
    init=parse_bank(bank,output/'init.xml')
    defaults={'%08X'%field(p,'RTPC_ID'):dict(value=value(p,'fValue'),builtin=field(p,'eBindToBuiltInParam'),ramp=field(p,'rampType'))
               for p in init.findall('.//object[@name="RTPCRamping"]')}
    profile=build_phase_audio(run,assets,rows,read,None,init_defaults=defaults,actor_sources=(files,routes,clips))
    assert len(profile['works'])==13 and len(profile['media'])==55
    return profile

if __name__=='__main__':
    sys.path[:0]=['tools/destiny_skill_assets/latest','tools/weapon_pipeline']
    assets=Path('src/main/resources/assets/destiny2mod')
    folder=assets/'native_skills/void_actors'
    phases=read(folder/'phase_sequences.json')
    profile=bind(phases['rows'],Path(sys.argv[1]).resolve(),assets,Path(sys.argv[2]).resolve())
    for name,obj in [('phase_audio',profile),('phase_sequences',phases)]:
        (folder/(name+'.json')).write_bytes((json.dumps(obj,separators=(',',':'),allow_nan=False)+'\n').encode())
