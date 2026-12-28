"""Publish the state and release Work6 timelines of the exported Twilight pickup actor."""
from pathlib import Path
import struct, subprocess
from trace_player import array,resource
from source_object_channels import component
from stage_arc_warlock_layers import routes
from void_phase_audio import build_phase_audio
from prepare_super_work6_audio import parse_bank,field,value

SOUNDS={'80C35A29':'axe_state','80C35AF4':'axe_equip','80C35B0D':'axe_release'}
def inputs(raw,keys):
    b=raw('80C35AF5')
    channels=component(b,'80C35AF5')['channels']
    initial=array(b,resource(b,16)[1]+80,16)
    result={}
    for name in sorted(keys-{'E729F6E8','DC44E70B'}):
        entry=channels[name]
        if entry['bytecode']:
            assert entry['bytecode']=='4a004c00' and len(entry['inputs'])==1
            entry=channels[entry['inputs'][0]]
        assert not entry['bytecode']
        result[name]=list(struct.unpack_from('<4f',b,initial[entry['index']]))
    return result

def publish(n,work,home,runs,read,store,source_path,raw,sha,s,prefix,ts):
    inventory=4260353955
    actor=runs/'void-super-actors-20261213'
    refs=read(actor/'links.json')
    owner={e['target'] for e in refs if e['owner']=='80C35B18' and e['field']=='Components'}
    secondary=read(runs/'void-projectile-lifecycle-20261213/twilight-equipped-entities-20261214/typed-links.json')
    assert any(e['owner']=='80C35E5D' and e['field']=='Components' and e['target']=='80C35B0D' for e in secondary)
    assert set(SOUNDS)-owner=={'80C35B0D'}
    mapping={(e['owner'],e['at']):e['target'] for e in refs if e['owner'] in SOUNDS and 'at'in e}
    for e in secondary:
        if e['owner']=='80C35B0D' and e['field'].startswith('serialized.Hash64@'):
            mapping[e['owner'],int(e['field'].split('@')[1])]=e['target']
    decoder=home/'toolchains/charm/v3.3.8/runtime/ThirdParty/vgmstream/vgmstream-cli.exe'
    files,links,clips,rows={},{},{},[]
    def declare(tag):
        files[tag]=dict(file=str(source_path(tag)),sha256=sha(raw(tag)))
    (work/'audio/wav').mkdir(parents=True,exist_ok=True)
    for x in ts:
        seq=x['sequence']
        if seq not in SOUNDS:continue
        declare(seq)
        print(seq,x['bound_keys'],[(a['index'],a['kind']) for a in x['works']])
        for w in x['works']:
            if w['kind']!=6:continue
            off=w['offset']
            sound=mapping[seq,off+88]
            links[seq,w['index']]=sound,off
            declare(sound)
            bank='%08X'%struct.unpack_from('<I',raw(sound),24)[0]
            assert raw(bank)[:4]==b'BKHD'
            declare(bank)
            for at in array(raw(sound),32,4):
                tag='%08X'%struct.unpack_from('<I',raw(sound),at)[0]
                media='%08X'%read(actor/f'raw/{tag}.json')['metadata']['Reference']['Hash32']
                if media in clips:assert clips[media][1]==tag
                declare(tag)
                clips[media]=work,tag
                wem=work/'audio'/(tag+'.wem')
                wav=work/'audio/wav'/(tag+'.wav')
                if not wav.exists() or not wem.exists() or wem.read_bytes()!=raw(tag):
                    wem.write_bytes(raw(tag))
                    subprocess.run([str(decoder),'-i','-o',str(wav),str(wem)],check=True,capture_output=True)
        rows.append(dict(inventory=inventory,inventories=[],phase=SOUNDS[seq],sequence=x,routes=routes(raw(seq),seq),
            auxiliary_works=[],guardian_body=False,constant_particle_slots=[],timing_only=[w['index'] for w in x['works']],
            flight_inputs=inputs(raw,set(x['bound_keys'])),flight_expressions={},root_sockets={},tracked_target_distance=False,
            flight_clock=None,guidance_expression=None,creation_works=[],audio_selector=-1))
    held,=[x for x in ts if x['sequence']=='80C35B17']
    assert [(w['index'],w['kind'])for w in held['works']]==[(0,21),(1,65),(2,2)]
    tag=held['sequence']
    blob=raw(tag)
    from source_object_channels import component
    channels=component(raw('80C35B1E'),'80C35B1E')['channels']
    ports=array(raw('80C35B1E'),resource(raw('80C35B1E'),16)[1]+80,16)
    values={k:list(struct.unpack_from('<4f',raw('80C35B1E'),ports[channels[k]['index']])) for k in held['bound_keys']}
    output,=array(blob,resource(blob,24)[1]+504,56)
    key='%08X'%struct.unpack_from('<I',blob,output+48)[0]
    assert key=='252D7A83'
    at=held['works'][2]['offset']
    writer=dict(index=2,key=key,header=blob[at:at+112].hex(),
            code=bytes(blob[i]for i in array(blob,at+48,1)).hex(),
            constants=[struct.unpack_from('<4f',blob,i)for i in array(blob,at+64,16)])
    control='%08X'%struct.unpack_from('<I',blob,held['works'][1]['offset']+32)[0]
    assert control=='67769F74'
    rows.append(dict(inventory=inventory,inventories=[],phase='axe_held',sequence=held,routes=routes(blob,tag),
        auxiliary_works=[],guardian_body=False,constant_particle_slots=[],timing_only=[],
        flight_inputs=values,flight_expressions={},root_sockets={},tracked_target_distance=False,
        flight_clock=None,guidance_expression=None,creation_works=[],audio_selector=-1,control_tag=control,
        equipped_camera=equipped_camera(runs,raw,sha),controls=equipped_controls(runs,sha,control),local_writes=[writer]))
    assert len(links)==6
    bank=runs/'arc-skills-audio-20261028/export/banks/raw/80A605C4.bin'
    init=parse_bank(bank,work/'init.xml')
    defaults={'%08X'%field(p,'RTPC_ID'):dict(value=value(p,'fValue'),builtin=field(p,'eBindToBuiltInParam'),ramp=field(p,'rampType'))
              for p in init.findall('.//object[@name="RTPCRamping"]')}
    new=build_phase_audio(n,s,rows,read,None,init_defaults=defaults,actor_sources=(files,links,clips))
    assert not new['unresolved'] and all('source_kind' not in clip for clip in new['media'])
    audio=read(s/prefix/'phase_audio.json')
    for key,ident in [('works','sequence'),('sound_definitions','sound'),('media','id')]:
        ids={item[ident]for item in new[key]}
        audio[key]=[item for item in audio[key]if item[ident]not in ids]+new[key]
    audio['original_parameter_defaults'].update(new['original_parameter_defaults'])
    audio['work_count']=len(audio['works'])
    store('phase_audio.json',audio)
    phases=read(s/prefix/'phase_sequences.json')
    phases['rows']=[i for i in phases['rows']if i['sequence']['sequence'] not in {*SOUNDS,'80C35B17'}]+rows
    store('phase_sequences.json',phases)

def surface_layers(raw,x):
    blob=raw(x['sequence'])
    layers={}
    for w in x['works']:
        if w['kind']!=5:continue
        at=w['offset']
        source='%08X'%struct.unpack_from('<I',blob,at+36)[0]
        definition=raw(source)
        # Stage 7, rigid variant. The MC prop has a certified single joint
        # baked into the model matrix and uses CB1[7] for this pass.
        base=struct.unpack_from('<h',definition,16+7*2)[0]
        bundle=array(definition,112,4)
        assert base>=0 and base%5==0 and base+5<=len(bundle)
        material='%08X'%struct.unpack_from('<I',definition,bundle[base])[0]
        for offset in (80,152,224):
            assert bytes(blob[i]for i in array(blob,at+offset,1)).hex()=='42004c00'
            curve,=array(blob,at+offset+16,16)
            strength=struct.unpack_from('<4f',blob,curve)
            assert strength==(1.,)*4
        layers[str(w['index'])]=dict(source=source,material=material,strength=strength[0])
    assert len(layers)==7
    return layers

def publish_effect(read,store,raw,s,prefix,x,aux,auxkeys):
    seq=x['sequence']
    assert seq=='80C35AED'
    blob=raw(seq)
    keys=set(x['bound_keys'])|auxkeys[seq]|{'7E1C9650','63CA69E9'}
    outputs=array(blob,resource(blob,24)[1]+504,56)
    writes=[]
    for node in x['works']:
        if node['kind']!=2:continue
        at=node['offset']
        slot=struct.unpack_from('<I',blob,at+40)[0]
        name='%08X'%struct.unpack_from('<I',blob,outputs[slot]+48)[0]
        keys.add(name)
        writes.append(dict(index=node['index'],key=name,header=blob[at:at+112].hex(),
            code=bytes(blob[i]for i in array(blob,at+48,1)).hex(),
            constants=[struct.unpack_from('<4f',blob,i)for i in array(blob,at+64,16)]))
    assert [(w['index'],w['key']) for w in writes]==[(0,'5F6E9D04'),(3,'E1D79A7C'),(15,'E1D79A7C')]
    socket=raw('80C3334B')
    joint,=[i for i in array(socket,608,48) if struct.unpack_from('<I',socket,i+40)[0]==0x80520E84]
    row=dict(inventory=4260353955,inventories=[],phase='axe_effect',sequence=x,routes=routes(blob,seq),
        auxiliary_works=sorted(a['work'] for a in aux),guardian_body=False,constant_particle_slots=[],
        timing_only=[w['index']for w in x['works'] if w['kind']not in (2,4,5,33)],
        flight_inputs=inputs(raw,keys),flight_expressions={},root_sockets={'80520E84':[struct.unpack_from('<8f',socket,joint)]},
        tracked_target_distance=False,flight_clock=None,guidance_expression=None,creation_works=[],audio_selector=-1,
        relic_surfaces=surface_layers(raw,x),local_writes=writes)
    phases=read(s/prefix/'phase_sequences.json')
    phases['rows']=[i for i in phases['rows']if i['sequence']['sequence']!=seq]+[row]
    store('phase_sequences.json',phases)

def equipped_controls(runs,sha,control):
    source=(runs/'void-aspect-consumers-20261213/carry-context/80C0D77F.bin').read_bytes()
    assert sha(source)=='6f3015a314cc9505db08d4f1342dad7a689d4b7158a813214e7e66efec74e00f'
    def ptr(i):return i+struct.unpack_from('<q',source,i)[0]
    def name(i):return source[ptr(i):].split(bytes(1),1)[0].decode('ascii')
    def settings(i):return {struct.unpack_from('<I',source,p)[0]:ptr(p+8) for p in array(source,i,16) if ptr(p+8)!=p+8}
    assert name(33696)=='sword_equipped_PC' and name(33704)=='third_person_PC'
    assert int(control,16)==struct.unpack_from('<I',source,33720)[0]
    base=settings(32240+56)
    sword=settings(33696+56)
    actions=settings(36832+72)
    assert sword==settings(32352+56) and len(sword)==30
    assert all(base[k]==sword[k] for k in base.keys()&sword.keys())
    # Shared actions keep the user's host bindings. Emit only the actual delta.
    return dict(context=name(33696),inherited=len(base.keys()&sword.keys()),
                removed=sorted(base.keys()-sword.keys()),
                routes=[dict(id=k,action=name(actions[k]),output=name(sword[k]))
                        for k in sorted(sword.keys()-base.keys())])

def equipped_camera(runs,raw,sha):
    """80C35E54 -> 80C35B17 Work21. Resolve the variable 6073 array at +216."""
    import math,ast
    import numpy as np
    actor=raw('80C35B17')
    assert sha(actor)=='77d27cd362f475070c058e48e002f51d3f3f6c7729ba0ac248223dc7969d2aa5'
    from source_fire_effects import sequence_nodes
    work,=[x['offset'] for x in sequence_nodes(actor) if x['group']=='work' and actor[x['offset']+28]==21]
    entry,=array(actor,work+32+216,24)
    assert struct.unpack_from('<I',actor,entry-8)[0]==0x80806073
    tag,selector=struct.unpack_from('<II',actor,entry+8)
    assert (tag,selector)==(0x80C3B209,1)
    # Legacy export, rechecked against 245298 in equipped-check.log.
    track=(runs/'solar-super-feedback-20261025/continuation-20261026c/camera/tracks'/('%08X.bin'%tag)).read_bytes()
    assert sha(track)=='5ed0cef2f9c1006c2fce9331441810d2cffc86c3984a2cf0ff80a9cd74b2d46b'
    offsets=array(track,8,32)
    assert len(offsets)==16 and struct.unpack_from('<I',track,offsets[0]-8)[0]==0x80806076
    control=np.array([struct.unpack_from('<8f',track,i) for i in offsets],dtype=np.float32)
    source=runs/'arc-integration-20261028/client-check/native-next-20261029/user-feedback-20261030/vfx-next-20261030/camera-route/freeze_camera_tracks.py'
    scope={'np':np,'f':np.float32,'math':math}
    methods=[x for x in ast.parse(source.read_text('utf8')).body if isinstance(x,ast.FunctionDef) and x.name in {'cubic','direction_rows','normalize','sample'}]
    assert len(methods)==4
    exec(compile(ast.Module(body=methods,type_ignores=[]),str(source),'exec'),scope)
    samples=[scope['sample'](control,-90+i*.25,np.float32(.5))[0] for i in range(721)]
    # Link 20E3+0xe0 of each throw to the writer, not to the airborne/sprint input.
    folder=runs/'void-aspect-consumers-20261213/carry-context'
    def record(name,digest):
        data=(folder/(name+'.bin')).read_bytes()
        assert sha(data)==digest
        return data
    attack=record('80C35A30','2a96b2e64f99367fc908fd99074389577f4ea8c02549082583e287724aa31af0')
    host=record('80C35E79','db4fd79445fcbc1aab13d5fb68fdcc6a639f1c8753d157de9c9196781beb0894')
    writer=record('80C35B1F','b543cf28f7d47402e02f3c6f47c7191140de83c38df6adcd9edb82ae6700f41d')
    assert all(struct.unpack_from('<Q',attack,p+224)[0]==0x6CA7AC52F2860000 for p in (6928,13056))
    assert struct.unpack_from('<I',host,188)[0]==0x80C35B1F
    def expression(data,at,code):
        assert bytes(data[i] for i in array(data,at,1)).hex()==code
        return [list(struct.unpack_from('<4f',data,i)) for i in array(data,at+16,16)]
    drive=expression(writer,5496,'42004a0029002a290042010f2a2900034c00')
    lens=expression(actor,work+280,'4a0129004200032a2a290045012a290043064c00')
    assert drive==[[.5]*4,[0,0,1,0]] and lens[1]==lens[2]==[0]*4 and lens[4]==[0,1,1,1]
    assert struct.unpack_from('<I',actor,array(actor,work+328,4)[0])[0]==0
    assert actor[8944:8948]==writer[5448:5452]==writer[5984:5988]==bytes.fromhex('ebd45f2d')
    fov=dict(writer='80C35B1F',channel='2D5FD4EB',seconds=struct.unpack_from('<f',writer,5468)[0],
             amplitude=drive[0][0],scale=lens[0][0],slope=lens[3][0],knot=lens[5][1],start=lens[6][0],end=lens[7][0])
    return dict(fov=fov,owner='80C35E54',sequence='80C35B17',work=0,track='%08X'%tag,sha256=sha(track),
        transition=struct.unpack_from('<f',actor,work+32+40)[0],pitch_min=-90,pitch_step=.25,samples=samples)
