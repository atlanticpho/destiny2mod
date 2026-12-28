"""Assemble the two Child actors separately from the rift summoning cue."""
import subprocess, struct
from trace_player import resource, array
from stage_arc_warlock_layers import routes
from prepare_super_work6_audio import parse_bank,field,value
from void_phase_audio import build_phase_audio
from source_object_channels import component

def publish(n,work,home,runs,old,read,store,source_path,raw,sha,s,prefix,ts,aux,roles,parts,auxkeys):
    sounds={0xB235ABAA1D6B0000:'80D4AF21',0x1A829FF8F9E70000:'80D4AF27',
            0x3BFDF0E9DEB10000:'80D4AF24',0x745699C2AC860000:'80D4AFC6'}
    drain='80C340AE' in roles
    if drain:
        sounds={0xE9DA50699F770000:'80D4AFE7',0x2FDBF31551BC0000:'80D4AFE4',
                0x66B94F6F71520000:'80D4AFED',0x65EC726D0CDB0000:'80D4AFF0'}
    guard='80C31A64' in roles
    if guard:
        sounds={0x72754604E9390000:'80D4AC92',0x9CD8C6BA26AA0000:'80D4AC95',0x7FE350AB36C50000:'80D4AC98',
                0xA5858914CAEA0000:'80A61C46',0x0C7F6B54CF470000:'80D4AD08',0x81E999C792F30000:'80D4AD14',
                0x42E8AA41C9B40000:'80D4AD0E',0xE9EE2EC326650000:'80D4AD11',0xD11B20AB64E80000:'80D4AD0B'}
    siphon='80C3C588' in roles
    if siphon:
        sounds.update({0x15DCD484D5C70000:'80D62427',0x147FCC1CB1E50000:'80D62C55',
                       0xAFB375F39C380000:'80D63C3A',0x79C8B521C8970000:'80D652C8'})
    if siphon:
        # The two 80C35403 routes own the FP skeleton, never a body clip.
        import json
        decoded=work.parent/'fp-pull'
        contract=s/'guardian_fp_profiles.json'
        profiles=read(contract)
        bank=profiles.setdefault('aspect_actions',{})
        for tag,action in [('80A8BA6B','B4C403C5'),('80A8BA69','EFD62965')]:
            motion='fp/native_245048_fp_'+tag.lower()
            clip=read(decoded/'converted/runtime'/(motion.split('/')[1]+'.json'))
            source=read(decoded/(tag+'.receipt.json'))
            assert source['route']['key']==action and clip['source_clip']==tag
            assert source['primary']['sha256']==clip['source_primary_sha256']
            assert source['source']['sha256']==sha((home/'art/abilities/d2_skills_245048_20261010/raw'/(tag+'.bin')).read_bytes())
            assert source['accepted_primary_counts']==[72]*3
            # Retarget the shared translation to the animated eye-height node.
            # The static fp_camera origin alone leaves the chest passing through the MC camera.
            import numpy as np
            primary=decoded/(tag+'.conditional_fp_primary.npz')
            assert sha(primary.read_bytes())==clip['source_primary_sha256']
            with np.load(primary) as batch:
                eye=np.flatnonzero(batch['name_hashes']==0x9EF0E980).item()
                control=np.flatnonzero(batch['descriptor_output_targets']==eye).item()
                assert batch['selected_primary_presence_scale_rotation_translation'][:,control].all()
                frame=batch['conditional_object_poses'][:,eye].astype(float)
                assert np.max(np.abs(frame[:,:3]))<1e-6 and np.min(np.abs(frame[:,3]))>.999
                x,y,z=frame[:,4:7].T
                delta=np.stack((-y,z-1.6600000858306885,-x),axis=1)*16
            for side,segments in clip['segment_frames'].items():
                for pose,position,shift in zip(segments,clip['tracks'][side+'.position'],delta,strict=True):
                    pose[1:4]=position[1:4]=(np.asarray(pose[1:4])-shift).tolist()
            clip.update(action_hash=action,source_sha256=source['source']['sha256'],
                        camera_policy='MC adapter relative to animated 9EF0E980 translation; native camera dispatch unverified.')
            dest=s/'native_skills/void_actors'/(motion+'.json')
            dest.parent.mkdir(parents=True,exist_ok=True)
            dest.write_text(json.dumps(clip,separators=(',',':'),allow_nan=False)+'\n','utf8',newline='\n')
            bank[action]=dict(clip=motion,source_clip=tag,source_end_ticks=clip['source_end_ticks'])
        contract.write_text(json.dumps(profiles,indent=2,ensure_ascii=False)+'\n','utf8',newline='\n')
    if guard:
        path=work.parent/'guard-body'/'export/guardian_animations/weapons'
        missing={'80A8ACCB','80A8ACAF','80A8ACAE'}
        for motion in sorted(path.glob('body_*.json')):
            if 'reference' in motion.name:continue
            clip=read(motion)
            tag=clip.get('source_clip')
            if tag not in missing:continue
            assert sha((home/'art/abilities/d2_skills_245048_20261010/raw'/(tag+'.bin')).read_bytes())==clip['source_sha256']
            dest=s/'guardian_animations/void_roaming'/(tag.lower()+'.json')
            if not dest.exists() or dest.read_bytes()!=motion.read_bytes():dest.write_bytes(motion.read_bytes())
            missing.remove(tag)
        assert not missing,missing
    meta={r['tag']:r for r in read(old/'raw-assets.json')+([] if guard or drain else read(old/'raw-source-closure.json'))}
    decoder=home/'toolchains/charm/v3.3.8/runtime/ThirdParty/vgmstream/vgmstream-cli.exe'
    (work/'audio/wav').mkdir(parents=True,exist_ok=True)
    files={};links={};clips={};rows=[]
    def bind(k):
        files[k]=dict(file=str(source_path(k)),sha256=sha(raw(k)))
        return raw(k)
    for x in ts:
        seq=x['sequence']
        flight=seq=='80C3400A'
        blob=bind(seq)
        placement=routes(blob,seq)
        locators={}
        for route in placement['routes']:
            if siphon or seq=='80C316AC' or route['kind']!=2:continue
            assert route['name']=='D477036D'
            locator=raw('80C38AEA' if drain else '80C39747' if guard else '80C37D2B')
            values=struct.unpack_from('<8f4I',locator,816 if drain else 864)
            assert values[10]==0xD477036D
            locators['D477036D']=[list(values[:8])]
        ports='80C3C590' if siphon else '80C3400D' if flight else '80C3358B'
        if guard:ports={'80C316AC':'80C316B0','80C316B1':'80C316B3','80C31E20':'80C31E22'}.get(seq,'80C31A66')
        if drain:
            ports={'80C3411C':'80C3411D','80C34122':'80C34126','80C336EB':'80C34126','80C3C684':'80C3C685'}.get(seq,'80C340BE')
        channels=raw(ports)
        record=component(channels,ports)['channels']
        initial={};expressions={}
        def channel(key):
            if key in initial or key in expressions or key=='E729F6E8':return
            port=record[key]
            if port['bytecode']:
                if drain and key=='6CD426DE':
                    assert port['bytecode']=='4a0042004a0029001d2a2900134c00'
                    channel('444EB030')
                    # At allocation both endpoints of this source lerp are zero.
                    assert initial['444EB030']==port['constants'][0]==[0.]*4
                    initial[key]=initial['444EB030']
                    return
                if guard or drain:
                    for name in port['inputs']:channel(name)
                    expressions[key]={k:port[k] for k in ('bytecode','constants','inputs')}
                    return
                if key=='B80927B5':
                    assert port['bytecode']=='4a004a01014c00' and port['inputs']==['BF54EA70','EE373A6A']
                    for name in port['inputs']:channel(name)
                    expressions[key]=dict(op='add',args=[dict(op='input',kind='object_channel',key=name)for name in port['inputs']])
                    return
                assert port['bytecode']=='4a004c00' and port['inputs']==['C4450C81']
                channel(port['inputs'][0])
                expressions[key]=dict(op='input',kind='object_channel',key=port['inputs'][0])
            else:
                off=array(channels,resource(channels,16)[1]+80,16)[port['index']]
                initial[key]=list(struct.unpack_from('<4f',channels,off))
        if guard or seq=='80C3C684':auxkeys[seq].update(record)
        for key in sorted(set(x['bound_keys'])|auxkeys[seq]|set({
                '80C3C588':['29BA1F3B','BF54EA70'],'80C33538':['3AD25823'],'80C33575':['A3459959','8D33935D'],
                '80C3400A':['8D33935D','3AD25823']}.get(seq,[]))):channel(key)
        row=dict(inventory=2209081649,inventories=[2209081648],phase=roles[seq],sequence=x,routes=placement,
                 auxiliary_works=sorted(o['work']for o in aux if o['sequence']==seq),constant_particle_slots=[],
                 timing_only=[w['index']for w in x['works']if w['kind'] not in (4,23,33,39)],
                 flight_inputs=initial,flight_expressions=expressions,root_sockets=locators,
                 tracked_target_distance=False,flight_clock=None,guidance_expression=None,creation_works=[])
        if siphon:
            row.update(inventory=2321824286,inventories=[],guardian_body=True)
        if guard:
            row.update(inventory=1602994571,inventories=[],guardian_body=seq=='80C316AC')
            if seq=='80C31A64':
                row['local_writes']=[]
                for index,name in [(0,'F660F33F'),(12,'02A34552')]:
                    node=x['works'][index]
                    at=node['offset']
                    assert node['kind']==2 and blob[at:at+4][::-1].hex().upper()==name
                    row['local_writes'].append(dict(index=index,key=name,header=blob[at:at+112].hex(),
                        code=bytes(blob[i]for i in array(blob,at+48,1)).hex(),
                        constants=[struct.unpack_from('<4f',blob,i)for i in array(blob,at+64,16)]))
                    row['timing_only'].remove(index)
                row.update(rigid_model='80C31A15',rigid_materials=sorted({p['material'] for p in parts}),source_opaque_model=False)
        if seq=='80C340AE':
            row.update(rigid_model='80C3402A',rigid_materials=sorted({p['material'] for p in parts}),source_opaque_model=False)
        if seq=='80C3C684':
            row.update(inventory=2321824286,inventories=[])
            node=x['works'][2]
            at=node['offset']
            assert node['kind']==2 and blob[at:at+4][::-1].hex().upper()=='6507EFB7'
            row['local_writes']=[dict(index=2,key='6507EFB7',header=blob[at:at+112].hex(),
                code=bytes(blob[i] for i in array(blob,at+48,1)).hex(),
                constants=[struct.unpack_from('<4f',blob,i)for i in array(blob,at+64,16)])]
            row['timing_only'].remove(2)
        if seq in ('80C33575','80C3400A'):
            row.update(rigid_model='80C334DD',rigid_materials=sorted(p['material']for p in parts),source_opaque_model=False)
        for w in x['works']:
            if w['kind']!=6:continue
            off=w['offset'];ref=struct.unpack_from('<Q',blob,off+88)[0]
            if seq=='80C31E20':
                assert ref==0xB46946B0F02C0000 and w['index']==23
                hit,=[i for i in read(runs/'void-projectile-lifecycle-20261213/aspect-root-assets/recursive-hash64-matches.json')
                      if i['owner']==seq and i['offset']==off+88]
                assert hit['target']=='FFFFFFFF' and hit['hash64']=='%016X'%ref
                continue
            if not ref:
                assert seq=='80C33513'
                continue
            sound=sounds[ref]
            links[seq,w['index']]=(sound,off)
            row['audio_selector']=blob[off+104]
            desc=bind(sound)
            bank=desc[24:28][::-1].hex().upper()
            bind(bank)
            for at in array(desc,32,4):
                name=desc[at:at+4][::-1].hex().upper()
                media='%08X'%meta[name]['metadata']['Reference']['Hash32']
                clips[media]=work,name
                wem=work/'audio'/(name+'.wem')
                pcm=work/'audio/wav'/(name+'.wav')
                source=bind(name)
                if not wem.exists() or not pcm.exists() or wem.read_bytes()!=source:
                    wem.write_bytes(source)
                    subprocess.run([str(decoder),'-i','-o',str(pcm),str(wem)],check=True,capture_output=True)
        rows.append(row)
    bank=runs/'arc-skills-audio-20261028/export/banks/raw/80A605C4.bin'
    init=parse_bank(bank,work/'init.xml')
    defaults={'%08X'%field(p,'RTPC_ID'):dict(value=value(p,'fValue'),builtin=field(p,'eBindToBuiltInParam'),ramp=field(p,'rampType'))
              for p in init.findall('.//object[@name="RTPCRamping"]')}
    new=build_phase_audio(n,s,rows,read,None,init_defaults=defaults,actor_sources=(files,links,clips),
                          pending_audio={('80C33513',0),('80C31E20',23)})
    audio=read(s/prefix/'phase_audio.json')
    for key,ident in [('works','sequence'),('sound_definitions','sound'),('media','id')]:
        ids={item[ident]for item in new[key]}
        audio[key]=[item for item in audio[key]if item[ident]not in ids]+new[key]
    audio['original_parameter_defaults'].update(new['original_parameter_defaults'])
    audio['work_count']=len(audio['works'])
    store('phase_audio.json',audio)
    phases=read(s/prefix/'phase_sequences.json')
    phases['rows']=[i for i in phases['rows']if i['sequence']['sequence'] not in roles]+rows
    store('phase_sequences.json',phases)
