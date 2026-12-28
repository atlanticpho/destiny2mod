"""Compile the Work6 graphs reachable from the active Void grenade phases."""
from pathlib import Path
import hashlib
import json
import re
import struct
import tempfile
import soundfile as sf
from prepare_super_work6_audio import array, parse_bank, selected_nodes, register_profile_events, write_vorbis


def render_woosh(bank, xml):
    # MC offline approximation of SoundSeed Air Woosh. No WEM is present.
    import numpy as np
    import xml.etree.ElementTree as ET
    preset=ET.fromstring(xml)
    gap=preset.find('.//field[@name="pParamBlock"]')
    at,length=int(gap.get('offset')),int(gap.get('value'))
    data=bank[at:at+length]
    assert length==429 and len(data)==length
    duration, = struct.unpack_from('<f',data)
    def points(offset,count):
        return np.array([struct.unpack_from('<ffI',data,offset+i*12) for i in range(count)])
    filters=points(79,struct.unpack_from('<H',data,77)[0])
    speed=points(135,struct.unpack_from('<H',data,133)[0])
    path=np.array([struct.unpack_from('<fff',data,309+i*12) for i in range(struct.unpack_from('<H',data,303)[0])])
    assert len(filters)==4 and len(speed)==14 and len(path)==10 and duration==speed[-1,0]
    assert (speed[:,2]==4).all() and (np.diff(speed[:,0])>0).all()
    # Use the preset's speed envelope, four resonant bands and trajectory.
    # Excitation, transfer function, panning and headroom are MC DSP choices.
    size=round(duration*48000)
    t=np.arange(size)/48000
    noise=np.random.default_rng(int.from_bytes(hashlib.sha256(data).digest()[:8],'little')).standard_normal(size)
    f=np.fft.rfftfreq(size,1/48000)
    response=sum((1j*f*hz/q)/(hz*hz-f*f+1j*f*hz/q) for hz,q,_ in filters)
    mono=np.fft.irfft(np.fft.rfft(noise)*response,n=size)
    gain=np.interp(t,*speed[:,:2].T)/100
    x,y=np.array([np.interp(t/duration*path[-1,0],path[:,0],axis) for axis in path[:,1:].T])
    pan=np.clip(x/np.hypot(x,y).clip(min=.25),-1,1)
    mono*=gain/(1+np.hypot(x,y))
    mono*=.72/max(abs(mono))
    return (mono[:,None]*np.sqrt(np.stack((1-pan,1+pan),axis=1)*.5)).astype('float32'),data

def build_phase_audio(source, assets, rows, read, melee_dir, *, pending_audio=(), init_defaults=None, actor_sources=None):
    files, routes, clips = {}, {}, {}
    if actor_sources is not None:files,routes,clips=actor_sources
    for folder in (() if actor_sources is not None else (source,) if melee_dir is None else (source, source/'contact-assets', melee_dir)):
        for row in read(folder/'raw-assets.json'):
            files.setdefault(row['tag'], row)
            meta = row.get('metadata', {})
            if (meta.get('Type'), meta.get('SubType')) == (26, 7):
                if (folder/f"audio/wav/{row['tag']}.wav").is_file():
                    clips.setdefault('%08X' % meta['Reference']['Hash32'], (folder, row['tag']))
        for x in read(folder/'typed-links.json'):
            match = re.fullmatch(r'component.body.Array2\[(\d+)\].Unk10@(\d+).Sound.Hash', x['field'])
            if match:
                routes[x['owner'], int(match[1])] = (x['target'], int(match[2]))

    def original(tag):
        p = source/files[tag]['file']
        assert hashlib.sha256(p.read_bytes()).hexdigest() == files[tag]['sha256']
        return p

    generated = {}
    definitions, works, inputs, media, unresolved = {}, {}, set(), set(), []
    with tempfile.TemporaryDirectory() as tmp:
        for row in rows:
            seq = row['sequence']['sequence']
            for w in row['sequence']['works']:
                if w['kind'] != 6:
                    continue
                key = seq, w['index']
                if key in pending_audio:continue
                sound, offset = routes[key]
                assert offset == w['offset']
                if sound not in definitions:
                    desc = original(sound).read_bytes()
                    entry, end = struct.unpack_from('<II', desc, 8)
                    bank = '%08X' % struct.unpack_from('<I', desc, 24)[0]
                    nodes, params, leaves = selected_nodes(parse_bank(original(bank), Path(tmp)/(bank+'.xml')), entry, end, grenade_playback=True, void_actor=init_defaults is not None)
                    for node in nodes.values():
                        plugin=node.get('source_plugin')
                        if not plugin or node['silence']:continue
                        assert plugin['id']=='00780002'
                        ident=plugin['preset']
                        samples,raw=render_woosh(original(bank).read_bytes(),plugin['definition'])
                        generated[ident]=(samples,raw,bank)
                        plugin.update(preset_hex=raw.hex(),renderer='mc_offline_woosh_v1')
                        node['media']=ident
                        leaves.add(ident)
                    inputs.update(params)
                    media.update(leaves)
                    definitions[sound] = dict(sound=sound, bank_version=150, bank_sha256=files[bank]['sha256'],
                        binding=dict(entry_event='%08X' % entry, companion_event=None if end == 0x811C9DC5 else '%08X' % end, bank=bank),
                        nodes=nodes)
                row['timing_only'].remove(w['index'])
                if key in works:
                    assert works[key]['inventory_hash'] == row['inventory']
                    continue
                b = original(seq).read_bytes()
                rec = b[offset:offset+112]
                assert rec[28] == 6 and not any(rec[96:104]) and not array(b, offset+40, 8)
                group = row['routes']['groups'][rec[104]]['fields']
                route = row['routes']['routes'][group[2]]
                assert group[3] == 1
                assert (route['kind'],route['name'])==((2,'6DFE676D') if row['phase']=='void_hit' or seq=='80C34620' else (2,'0D55F166') if seq=='80C36B77' else (9,'811C9DC5') if seq in ('80C32D58','80C359F6','80C33538') else (0,'811C9DC5')),(seq,route)
                names = ['%08X' % struct.unpack_from('<I', b, i+8)[0] for i in range(0,len(b)-12,4)
                         if b[i:i+4] == bytes.fromhex('ce958080')]
                params = []
                for p in array(b, offset+56, 72):
                    idx, = array(b, p+56, 4)
                    index = struct.unpack_from('<I', b, idx)[0]
                    name = '%08X' % struct.unpack_from('<I', b, p+48)[0]
                    assert names[index] == name and not b[p+52] and not any(b[p:p+4])
                    if name == '3414B3E4':
                        assert name not in str(definitions[sound]['nodes'])
                        continue
                    if (seq,w['index']) in {('80C391CC',9),('80C37CBA',45),('80C3B6E8',29),('80C3B6E8',34)}:
                        assert name in ('E729F6E8','5033FF29','BBE0B10F','5C6FEDF6','1C64EE8B','0C02B92B'),(seq,name)
                    elif seq in ('80C35A29','80C35AF4','80C35B0D'):assert name in ('E729F6E8','DC44E70B','6530DAFC','CAD1A544','6A1C27EE')
                    elif seq=='80C340AE':assert name in ('05CF52A3','E729F6E8','DC44E70B')
                    elif seq=='80C31A64' and 18<=w['index']<=21:assert name=='2750200B'
                    else:assert name in ('E729F6E8', 'DC44E70B','414428AF','FF04497C'),(seq,name)
                    params.append(dict(offset=p, name=name, bound_input=index))
                bind = definitions[sound]['binding']
                works[key] = dict(inventory_hash=row['inventory'], sequence=seq, work=w['index'], offset=offset,
                    original112=rec.hex(), sound=sound, entry_event=bind['entry_event'], companion_event=bind['companion_event'] or '811C9DC5',
                    bound_keys=names, routes=[dict(offset=route['offset'], kind=route['kind'], socket_name=route['name'])], parameters=params)
                if 'inventories' in row:
                    works[key]['inventory_hashes'] = list(dict.fromkeys([row['inventory'],*row['inventories']]))
    defaults = {}
    if init_defaults is not None:
        defaults.update({k:init_defaults[k]for k in inputs})
    for p in (() if init_defaults is not None else (assets/'native_skills').rglob('*audio*.json')):
        if p.parent.name == 'void_grenades':
            continue
        catalog = read(p)
        if isinstance(catalog, dict):
            for name, value in catalog.get('original_parameter_defaults', {}).items():
                if name in inputs:
                    item = {k: value[k] for k in ('value', 'builtin', 'ramp')}
                    assert defaults.setdefault(name, item) == item
    assert set(defaults) == inputs, inputs-set(defaults)
    known = {}
    for family in ('void_grenades','void_supers','void_actors'):
        prior = assets/'native_skills'/family/'phase_audio.json'
        if prior.exists():
            known.update({x['id']:x for x in read(prior)['media']})
    outputs = []
    for ident in sorted(media):
        if ident in generated:
            samples, preset, tag=generated[ident]
            rate=48000
        else:
            d, tag = clips[ident]
            src = original(tag)
            assert src.read_bytes() == (d/f'audio/{tag}.wem').read_bytes()
            samples, rate = sf.read(d/f'audio/wav/{tag}.wav', always_2d=True)
        if samples.shape[1]==4:
            # Wwise standard channel config 0x603 (front and side L/R).
            assert struct.unpack_from('<I',src.read_bytes(),40)[0]==0x603104
            samples=(samples[:,:2]+samples[:,2:]*2**-.5)/(1+2**-.5)
        assert rate == 48000 and samples.shape[1] in (1,2)
        path = assets/'sounds/native_skills/void/phases'/(ident.lower()+'.ogg')
        path.parent.mkdir(parents=True, exist_ok=True)
        existing = known.get(ident, {})
        # Vorbis serial numbers change on every encode. Reuse a verified
        # output only while both the preset and its rendered PCM match.
        synth = {}
        if ident in generated:
            synth = dict(source_kind='mc_offline_woosh_v1', preset_sha256=hashlib.sha256(preset).hexdigest(),
                         rendered_pcm_sha256=hashlib.sha256(samples.astype('<f4', copy=False).tobytes()).hexdigest())
        if (any(existing.get(k) != v for k,v in synth.items()) or not path.exists() or existing.get('source_sha256') != files[tag]['sha256'] or
                existing.get('ogg_sha256') != hashlib.sha256(path.read_bytes()).hexdigest()):
            write_vorbis(path, samples, rate)
        info = sf.info(path)
        assert (info.samplerate, info.frames, info.channels) == (rate, len(samples), samples.shape[1])
        outputs.append(dict(id=ident, resource='destiny2mod:'+path.relative_to(assets).as_posix(),
                            original_tag=tag, source_sha256=files[tag]['sha256'], ogg_sha256=hashlib.sha256(path.read_bytes()).hexdigest(), **synth))
    profile = dict(schema=1, work_count=len(works), sound_event_prefix='native_skills.void.phases.', output_channels=2,
                   host_policy=dict(prepare_media=True, void_sequence_audio=True), native_DSP_complete=False,
                   works=list(works.values()), sound_definitions=list(definitions.values()), media=outputs,
                   original_parameter_defaults=defaults, unresolved=unresolved)
    register_profile_events(assets, [profile])
    print('Work6', len(works), 'media', len(outputs), 'unresolved', len(unresolved))
    return profile
