"""Lower owned conditional sound work nodes; never select banks by weapon name.

The MC host supplies explicitly named leaves. Original ranges, expressions,
interpolators, entry/companion identities and playlists remain source data.
Bound voice gain/pitch curves use the current native converter. Wwise buses,
unbound inputs and DSP are preserved gaps. Strictly admitted mode4 playlists
use an explicit MC PCM concatenation adapter, not the native scheduler.
"""
import argparse
import math
import re
import struct
import shutil
import subprocess
import xml.etree.ElementTree as ET
from pathlib import Path
from source_motion import read, write, sha
from bind_mountaintop_audio import field
from source_object_channels import load
from native_audio_runtime import layers
from source_audio_rtpc import decode as decode_rtpc
from source_audio_listener_inputs import HOST_INPUTS as LISTENER_INPUTS, global_channel, relation_binding

HOST_INPUTS = {
    '32CC5402': 'MC current rounds loaded',
    '59E4FF8D': 'MC accepted-shot cadence and trigger/reload lifecycle',
    '6A1C27EE': 'MC exact held weapon instance',
    '9F7F13A9': 'MC effective magazine capacity (existing material host adapter)',
    'BF74EA1A': 'Owned current-native +1318 fraction writer and source rise/fall clock; MC actual firing phase adapter',
    '79FD498A': 'MC actual ADS progress adapter, shared with source material parent.fp_iron_sight; native parent getter not recovered',
    **LISTENER_INPUTS,
}
VIEWS = {'local': 4242892217, 'remote': 2369155019}
PERSPECTIVE = 3264262460


def bind_sample_accurate(profile, definitions):
    """Bind only uniform-mix mode4 single-file choices to the MC PCM queue.

    The original transition descriptor is retained. In particular its 1000ms
    field is not repurposed as a fixed trigger interval or invented crossfade.
    """
    identifier = re.compile(r'^[a-z0-9_.-]+:[a-z0-9/._-]+$')

    def resource(event):
        if not isinstance(event, str) or not identifier.fullmatch(event):
            raise ValueError('Invalid or non-namespaced sound event identifier')
        definition = definitions.get(event.split(':', 1)[1])
        if not isinstance(definition, dict):
            raise ValueError('Missing sound event definition: '+event)
        sounds = definition.get('sounds')
        if not isinstance(sounds, list) or len(sounds) != 1:
            raise ValueError('Sound event must contain exactly one file: '+event)
        entry = sounds[0]
        if isinstance(entry, str):
            name = entry
        elif isinstance(entry, dict):
            if set(entry)-{'name', 'type', 'volume', 'pitch', 'stream', 'preload', 'weight'}:
                raise ValueError('Unsupported sound file properties: '+event)
            if entry.get('type', 'file') != 'file':
                raise ValueError('Sound event indirection is not a PCM file: '+event)
            for property in ('volume', 'pitch'):
                value = entry.get(property, 1)
                if not isinstance(value, (int, float)) or not math.isfinite(value) or value != 1:
                    raise ValueError('Non-default sound file '+property+': '+event)
            name = entry.get('name')
        else:
            raise ValueError('Unsupported sound file entry: '+event)
        if not isinstance(name, str):
            raise ValueError('Missing PCM file name: '+event)
        name = name if ':' in name else 'minecraft:'+name
        if not identifier.fullmatch(name):
            raise ValueError('Invalid sound resource identifier: '+name)
        namespace, path = name.split(':', 1)
        if any(part in ('', '.', '..') for part in path.split('/')) or path.endswith('.ogg'):
            raise ValueError('Sound file name must be a canonical sound path without extension')
        return namespace+':sounds/'+path+'.ogg'

    for role in profile.get('voices', []):
        for view in role.get('views', {}).values():
            for voice in view.get('entry', [])+view.get('exit', []):
                if voice.get('kind') != 'playlist':
                    continue
                voice['sample_accurate'] = False
                voice['source_native_scheduler_executed'] = False
                voice.pop('sample_accurate_unexecuted_reason', None)
                for choice in voice.get('choices', []):
                    choice.pop('resource', None)
                try:
                    if voice.get('source_transition', {}).get('mode') != 4:
                        raise ValueError('Original playlist is not mode4 SampleAccurate')
                    choices = voice.get('choices')
                    if not isinstance(choices, list) or not choices:
                        raise ValueError('SampleAccurate playlist has no choices')
                    if not isinstance(choices[0].get('mix'), dict):
                        raise ValueError('SampleAccurate playlist lacks its original voice mix')
                    if any(choice.get('mix') != choices[0]['mix'] for choice in choices[1:]):
                        raise ValueError('Per-choice voice mixes differ; PCM concatenation cannot share one voice mix')
                    resources = [resource(choice.get('sound')) for choice in choices]
                    for choice, location in zip(choices, resources):
                        choice['resource'] = location
                    voice['sample_accurate'] = True
                    voice['adapter'] = ('Original mode4 SampleAccurate random/avoid selection; '
                        'MC PCM concatenation with a shared original voice mix; '
                        'native scheduler, bus and DSP are not executed')
                except ValueError as error:
                    voice['sample_accurate_unexecuted_reason'] = str(error)
                    voice['adapter'] = ('Original playlist preserved; MC voice-end scheduling; '
                        'PCM concatenation not admitted: '+str(error))
    return profile


def compile_roles(root, sequences, banks, nodes, bindings, emit):
    graphs = load(root)
    selected = {}
    excluded = []
    voices = []
    producer_bindings = {}
    global_index = max(c['index'] for g in graphs for c in g['channels'].values())+1

    def collect(key, pending=None):
        pending = set() if pending is None else pending
        if key in pending: raise ValueError('Conditional audio channel feedback requires its own scheduler')
        owners = [g for g in graphs if key in g['channels']]
        if not owners:
            global_input = global_channel(key, global_index)
            if global_input is not None:
                selected[key] = global_input
                return
        if len(owners) != 1: raise ValueError('No unique owned object audio input ' + key)
        graph = owners[0]
        channel = graph['channels'][key]
        if channel['status'] == 'engine_leaf':
            if key not in HOST_INPUTS: raise ValueError('Unbound conditional audio input ' + key)
            if key == 'D6FA8024': producer_bindings[key] = relation_binding(graph)
        elif channel['status'] == 'decoded':
            for dependency in channel['inputs']: collect(dependency, pending | {key})
        else: raise ValueError('Unsupported conditional audio expression ' + key)
        selected[key] = dict(channel, component=graph['component'], component_sha256=graph['sha256'])

    def action_targets(ns, event):
        plays = []; stops = []; unsupported = []
        for ref in ns[int(event, 16)].findall('.//field[@name="ulActionID"]'):
            action = ns[int(ref.get('value'))]
            target = field(action, 'idExt')
            if action.get('name') == 'CAkActionPlay': plays.append(target)
            elif action.get('name') in ('CAkActionStop', 'CAkActionBreak'): stops.append(target)
            else: unsupported.append(dict(kind=action.get('name'), target=target,
                source_xml=ET.tostring(action, encoding='unicode')))
        return plays, stops, unsupported

    def mix(ns, root_id, leaf_id, version):
        volume = 0.; pitch = 0.; rtpcs = []; curves = []; visited = set(); ident = leaf_id
        while ident in ns and ident not in visited:
            visited.add(ident); node = ns[ident]
            for prop in node.findall('.//object[@name="NodeInitialParams"]/object/list[@name="pProps"]/object'):
                value_field = prop.find('.//field[@name="pValue"]')
                if value_field is None: continue
                key = field(prop, 'pID'); value = float(value_field.get('value'))
                if key == 0: volume += value
                elif key == 1: pitch += value
            for rtpc in node.findall('.//object[@name="RTPC"]'):
                rtpcs.append(dict(node=ident, source_xml=ET.tostring(rtpc, encoding='unicode')))
                try:
                    curve = decode_rtpc(rtpc, int(node.get('_bank_version', version)))
                    if curve['parameter_type'] != 0 or curve['property'] not in (0, 1, 42):
                        raise ValueError('RTPC does not target a supported voice gain/pitch/position property')
                    if curve['property'] == 42 and (curve['parameter'] != '39FD3B24'
                            or curve['scaling'] != 0 or curve['accumulation'] != 1
                            or any(p['y'] not in (0.,100.) for p in curve['points'])):
                        raise ValueError('Host positioning admits only original listener-owner binary type blend')
                    if curve['accumulation'] not in (1, 2, 3, 5) or curve['scaling'] not in (0, 2):
                        raise ValueError('RTPC requires an unsupported accumulation or scaling')
                    collect(curve['parameter'])
                    curves.append(dict(curve, node=ident, bound=True))
                except (ValueError, KeyError) as error:
                    rtpcs[-1]['unexecuted_reason'] = str(error)
            if ident == root_id: break
            parent = node.find('.//field[@name="DirectParentID"]')
            if parent is None: break
            ident = int(parent.get('value'))
        return dict(volume_db=volume, pitch_cents=pitch, rtpc=rtpcs, rtpc_curves=curves,
                    original_rtpc_bus_dsp_executed=False)

    def voice(sound, root_id, view, suffix):
        ns = nodes[banks[sound]]
        version = int(ns[next(iter(ns))].get('_bank_version', '0'))
        output = []
        for ident, selection in layers(ns, root_id, {PERSPECTIVE: VIEWS[view]}, allow_continuous=True, allow_silence=True):
            node = ns[ident]; continuous = bool(field(node, 'bIsContinuous')) if node.get('name') == 'CAkRanSeqCntr' else False
            playlist = node.findall('.//object[@name="AkPlaylistItem"]')
            if continuous and len(selection) > 1:
                if (field(node, 'eTransitionMode') != 4 or field(node, 'eMode') != 0 or field(node, 'eRandomMode') != 0
                        or field(node, 'sLoopCount') != 0 or field(node, 'sLoopModMin') or field(node, 'sLoopModMax')):
                    raise ValueError('Unsupported conditional continuous playlist')
                weighted = bool(field(node, '_bIsUsingWeight')); choices = []
                for child in playlist:
                    child_id = field(child, 'ulPlayID')
                    if ns[child_id].get('name') != 'CAkSound': raise ValueError('Nested conditional playlist')
                    events = emit(suffix + '_' + view, sound, child_id, {PERSPECTIVE: VIEWS[view]}, view == 'remote', False)
                    if len(events) != 1: raise ValueError('Non-unique conditional playlist media')
                    choices.append(dict(sound=events[0], weight=field(child, 'weight') if weighted else 1,
                                        source_node=child_id, mix=mix(ns, ident, child_id, version)))
                output.append(dict(kind='playlist', source_node=ident, avoid_repeat=field(node, 'wAvoidRepeatCount'),
                    choices=choices, sample_accurate=False,
                    source_transition=dict(mode=field(node,'eTransitionMode'),
                        time_ms=float(node.find('.//field[@name="fTransitionTime"]').get('value')),
                        minimum_ms=float(node.find('.//field[@name="fTransitionTimeModMin"]').get('value')),
                        maximum_ms=float(node.find('.//field[@name="fTransitionTimeModMax"]').get('value'))),
                    adapter='Original mode4 SampleAccurate random/avoid selection; MC voice-end scheduling, no sample-accurate queue'))
            else:
                events = emit(suffix + '_' + view, sound, ident, {PERSPECTIVE: VIEWS[view]}, view == 'remote', True)
                if len(events) != 1: raise ValueError('Non-unique conditional audio voice')
                leaf = selection[0]['node'] if 'node' in selection[0] else ident
                # Selection carries media, while a singleton playlist owns the
                # exact source child. Keep its static voice properties too.
                if len(playlist) == 1: leaf = field(playlist[0], 'ulPlayID')
                output.append(dict(kind='loop' if continuous else 'once', sound=events[0], source_node=ident,
                                   mix=mix(ns, ident, leaf, version)))
        return output

    for component, rows in sequences.items():
        raw = root / 'source/raw' / (component + '.bin')
        data = raw.read_bytes()
        for row in rows:
            if row['immediate_root']: continue
            role = dict(component=component, component_sha256=sha(data), node=row,
                        sound=row['sound'], bank=banks[row['sound']])
            try:
                gates = []
                for parent in reversed(row['parent_chain']):
                    if parent['start'] != 0: raise ValueError('Conditional audio timed ancestor')
                    if parent['schema'] == '808091E3': continue
                    if parent['schema'] != '808091D9': raise ValueError('Conditional audio flow schema ' + parent['schema'])
                    at = parent['offset']
                    if any(data[at+48:at+64]): raise ValueError('Additional audio gate expression')
                    low, high, index, key = struct.unpack_from('<ffII', data, at+64)
                    key = f'{key:08X}'; collect(key)
                    gates.append(dict(key=key, minimum=low, maximum=high, offset=at, input_index=index))
                if not gates or row['start'] != 0: raise ValueError('No admitted immediate conditional range')
                binding = bindings[row['sound']]; ns = nodes[role['bank']]
                plays, stops, unsupported = action_targets(ns, binding['entry_event'])
                if unsupported or not plays: raise ValueError('Conditional entry requires native property/seek dispatcher')
                role.update(gates=gates, source_binding=binding, source_stop_targets=stops, views={})
                tail_plays = []; tail_stops = []; tail_gaps = []
                if binding.get('companion_event'):
                    tail_plays, tail_stops, tail_gaps = action_targets(ns, binding['companion_event'])
                role['source_companion_stop_targets'] = tail_stops
                role['source_companion_gaps'] = tail_gaps
                for view in VIEWS:
                    entry = [voice_item for target in plays for voice_item in voice(row['sound'], target, view, 'sequence_enter')]
                    tails = []
                    for target in tail_plays:
                        try: tails.extend(voice(row['sound'], target, view, 'sequence_exit'))
                        except (ValueError, KeyError) as error:
                            role['source_companion_gaps'].append(dict(target=target, view=view, reason=str(error)))
                    if any(item['kind'] != 'once' for item in tails): raise ValueError('Conditional companion has continuous tail')
                    role['views'][view] = dict(entry=entry, exit=tails)
                voices.append(role)
            except (ValueError, KeyError) as error:
                excluded.append(dict(**role, reason=str(error)))
    if not voices:
        raise ValueError('No conditional audio admitted: '+str([(role['sound'],role['reason']) for role in excluded]))
    needed = set()
    def need(key):
        if key in needed: return
        needed.add(key)
        for dependency in selected[key]['inputs']: need(dependency)
    for role in voices:
        for gate in role['gates']: need(gate['key'])
        def rtpc_dependencies(obj):
            if isinstance(obj, dict):
                for curve in obj.get('rtpc_curves', []): need(curve['parameter'])
                for key, value in obj.items():
                    if key != 'source_xml': rtpc_dependencies(value)
            elif isinstance(obj, list):
                for value in obj: rtpc_dependencies(value)
        rtpc_dependencies(role['views'])
    from source_spin_inputs import native_profile
    spin=native_profile(root) if 'BF74EA1A' in needed else None
    if 'BF74EA1A' in needed and spin is None:raise ValueError('Conditional audio requires its owned native spin producer')
    return dict(schema=1, channels=sorted([selected[key] for key in needed], key=lambda c:c['index']),
        inputs={key:HOST_INPUTS[key] for key in needed if key in HOST_INPUTS}, voices=voices, excluded=excluded,
        spin_input=spin,
        audio_producer_bindings=producer_bindings,
        source_native_spin_producer_decoded=bool(spin),
        source_native_producers_decoded=False, source_rtpc_bus_dsp_executed=False,
        native_sequence_flags_executed=False,
        dispatch='MC explicit inputs execute owned expression/interpolation/ranges; gate entry/exit owns the descriptor events')


def install_extracted(root, slug, destination, vgmstream):
    """Recompile the latest already-extracted source, without another exporter."""
    import soundfile as sf
    from source_sound_events import decode
    from audio_encoding import write_vorbis
    root = Path(root); destination = Path(destination); source = root / 'source'; out = root / 'converted/first_person'
    discovery = read(root / 'converted/source_audio_event_discovery.json')
    for tag,digest in discovery['source_sequence_sha256'].items():
        if sha((source/'raw'/(tag+'.bin')).read_bytes())!=digest:
            raise ValueError('Changed latest source sequence '+tag)
    sequences = {}; banks = {}; bindings = {}
    for item in discovery['sequences']:
        sequences.setdefault(item['component'], []).append(item['node']); banks[item['node']['sound']] = item['bank']
    tree = ET.fromstring('<banks>' + (source/'audio_sequences/runtime_banks.xml').read_text(encoding='utf-8') + '</banks>')
    nodes = {Path(bank.get('filename')).stem:{field(n,'ulID'):n for n in bank.findall('./object[@name="HircChunk"]/list/object')} for bank in tree}
    for bank in tree:
        for node in nodes[Path(bank.get('filename')).stem].values(): node.set('_bank_version', bank.get('version'))
    def rawfile(tag):
        return next(path for path in (source/'raw'/(tag+'.bin'), source/'audio_sequences/raw'/(tag+'.bin')) if path.exists())
    for sound, bank in banks.items():
        path = rawfile(sound); bindings[sound] = decode(path.read_bytes(), read(path.with_suffix('.json')), nodes[bank], bank)
    media = {}
    for path in (source/'raw').glob('*.json'):
        meta = read(path); ref = meta.get('metadata',{}).get('Reference',{}).get('Hash32')
        if ref is not None: media[ref] = path.stem
    definitions = read(out/'sounds.json'); files = {}
    def emit(name, sound, start, switches, remote, allow_continuous=False):
        events = []
        for ident, selection in layers(nodes[banks[sound]], start, switches, allow_continuous=allow_continuous, allow_silence=True):
            entries = []
            for leaf in selection:
                wem = media[leaf['media']]; filename = wem.lower() + ('_mono' if remote else '')
                path = out/'sounds'/slug/(filename+'.ogg'); path.parent.mkdir(parents=True, exist_ok=True)
                if filename not in files:
                    cached = root/'converted/sounds/native'/(wem.lower()+'.ogg')
                    if cached.exists(): samples, rate = sf.read(cached, always_2d=True)
                    else:
                        wave = root/'source/audio_sequences'/(wem+'.sequence.wav')
                        subprocess.run([vgmstream,'-i','-D','2','-o',str(wave),str(rawfile(wem))],check=True,stdout=subprocess.DEVNULL)
                        samples, rate = sf.read(wave, always_2d=True)
                    write_vorbis(path, samples.mean(axis=1) if remote else samples, rate)
                    files[filename] = dict(source=wem, source_sha256=sha(rawfile(wem).read_bytes()), sha256=sha(path.read_bytes()))
                entries.append(dict(name='destiny2_gunpack:'+slug+'/'+filename, stream=False))
            name = slug+'.runtime_'+name+'_'+str(ident); definitions[name] = dict(sounds=entries)
            events.append('destiny2_gunpack:'+name)
        return events
    profile = compile_roles(root, sequences, banks, nodes, bindings, emit)
    if profile is None: raise ValueError('No conditional audio admitted from source')
    bind_sample_accurate(profile, definitions)
    runtime_path = out/'native'/(slug+'_audio_runtime.json'); runtime = read(runtime_path); runtime['sequence_gates'] = profile
    write(runtime_path,runtime); write(out/'sounds.json',definitions)
    # Keep the current authoring pack synchronized too, so a later installation
    # cannot replace this source compilation with its earlier runtime profile.
    destinations = [destination]
    authoring = root/'resourcepack/assets/destiny2_gunpack'
    if authoring.is_dir() and authoring.resolve()!=destination.resolve(): destinations.append(authoring)
    for target_root in destinations:
        installed = read(target_root/'sounds.json') if (target_root/'sounds.json').exists() else {}
        installed.update({key:value for key,value in definitions.items() if key.startswith(slug+'.runtime_sequence_')})
        write(target_root/'sounds.json',installed)
        (target_root/'native').mkdir(parents=True,exist_ok=True)
        shutil.copy2(runtime_path,target_root/'native'/runtime_path.name)
        for filename in files:
            target = target_root/'sounds'/slug/(filename+'.ogg'); target.parent.mkdir(parents=True,exist_ok=True)
            shutil.copy2(out/'sounds'/slug/(filename+'.ogg'),target)
    report = dict(profile=profile,files=files,source_latest_root=str(root),old_exporter_used=False,
                  installed_roots=[str(path) for path in destinations])
    write(root/'converted/source_sequence_audio_report.json',report)
    return report


if __name__ == '__main__':
    parser=argparse.ArgumentParser(description=__doc__); parser.add_argument('root',type=Path)
    parser.add_argument('--weapon',required=True); parser.add_argument('--destination',type=Path,required=True)
    parser.add_argument('--vgmstream',required=True); parser.add_argument('--report',type=Path)
    args=parser.parse_args(); result=install_extracted(args.root,args.weapon,args.destination,args.vgmstream)
    if args.report: write(args.report,result)
    print(dict(voices=len(result['profile']['voices']),excluded=len(result['profile']['excluded']),files=len(result['files'])))
