"""Bind source audio markers and Wwise media branches to the Minecraft sound engine.

Wwise's attached branch supplies first-person media. Environment tails, RTPCs,
DSP and unrelated projectile banks are deliberately not flattened into variants.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import struct
import subprocess
import sys
import uuid
import xml.etree.ElementTree as ET
from inspect_clips import array

HERE = _project_path(Path(__file__)).resolve().parent
REPO = HERE.parents[1]


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2), encoding='utf-8')


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def clip_events(data, fps=30):
    """80808BE0 -> typed event pointer array; never scan compressed payload bytes."""
    frames = struct.unpack_from('<H', data, 0x140)[0]
    result = []
    for pointer in array(data, 0x160, 8):
        offset = pointer + struct.unpack_from('<q', data, pointer)[0] - 4
        kind, frame, category, flags = struct.unpack_from('<IHHI', data, offset)
        if frame >= frames:
            raise ValueError('Source event frame exceeds clip')
        event = dict(offset=offset, type=f'{kind:08X}', frame=frame,
                     time=round(frame / fps, 7), flags=flags)
        if kind == 0x80808C11:
            event['event_hash'] = f'{struct.unpack_from("<I", data, offset+12)[0]:08X}'
        elif kind == 0x80808C13:
            event['hash64'] = f'{struct.unpack_from("<Q", data, offset+36)[0]:016X}'
        else:
            continue
        result.append(event)
    return result


def field(node, name):
    value = node.find(f'.//field[@name="{name}"]')
    if value is None:
        raise ValueError('Missing Wwise field ' + name)
    return int(value.get('value'))


def media_branch(nodes, node_id, switches, stack=(), allow_continuous=False):
    """Resolve an explicitly chosen random/switch branch, refusing layered mixing."""
    if node_id in stack:
        raise ValueError('Wwise cycle')
    node = nodes[node_id]
    kind = node.get('name')
    if kind == 'CAkSound':
        return [dict(media=field(node, 'sourceID'), path=[node_id])]
    if kind == 'CAkSwitchCntr':
        group = field(node, 'ulGroupID')
        value = switches.get(group, field(node, 'ulDefaultSwitch'))
        branch = next(n for n in node.findall('.//object[@name="CAkSwitchPackage"]')
                      if field(n, 'ulSwitchID') == value)
        children = [int(n.get('value')) for n in branch.findall('.//field[@name="NodeID"]')]
        if hasattr(nodes,'selected_switch_children'):
            children=nodes.selected_switch_children(node_id,children,switches,(*stack,node_id))
        if len(children) != 1:
            raise ValueError('Layered switch requires mixing, not random variants')
    elif kind == 'CAkRanSeqCntr':
        if field(node, 'eMode') != 0:
            raise ValueError('Sequence cannot be converted to random variants')
        if field(node, 'bIsContinuous') and not allow_continuous:
            raise ValueError('Continuous container cannot be converted to a one-shot event')
        weights = {int(f.get('value')) for f in node.findall('.//field[@name="weight"]')}
        using_weight = node.find('.//field[@name="_bIsUsingWeight"]')
        if len(weights) > 1 and (using_weight is None or int(using_weight.get('value'))):
            raise ValueError('Unequal Wwise variant weights need explicit conversion')
        children = [int(n.get('value')) for n in node.findall('.//field[@name="ulChildID"]')]
    else:
        raise ValueError('Unsupported media branch ' + str(kind))
    result = []
    for child in children:
        for leaf in media_branch(nodes, child, switches, (*stack, node_id), allow_continuous):
            result.append(dict(leaf, path=[node_id, *leaf['path']]))
    return result


def bind(root, wwiser, vgmstream, install=None):
    from source_export_guards import require_legacy_export_safe
    # Native ADS alternatives only own pose sampling; the primary hip action
    # retains the firing timeline. This legacy rebinder cannot reassign its
    # events to the new alternatives and must not remove the existing sounds.
    resources = _project_path(Path(install)).parents[1] if install is not None else None
    require_legacy_export_safe(root, 'mountaintop', resources, 'Legacy Mountaintop audio rebind')
    import soundfile as sf
    source = _project_path(root/'source')
    out = _project_path(root/'converted')
    research = source/'audio_events'
    research.mkdir(exist_ok=True)
    raw = research/'raw'
    raw.mkdir(exist_ok=True)
    native_path = out/'animations/mountaintop_native.animation.json'
    native = read(native_path)
    clips = {name.split('.')[1].upper(): clip for name, clip in native['animations'].items()}
    markers = {tag: clip_events((source/'raw'/f'{tag}.bin').read_bytes()) for tag in clips}
    wanted64 = {e['hash64'] for events in markers.values() for e in events if 'hash64' in e}
    links = {}
    for path in (source/'hash64_links.json', research/'hash64_links.json'):
        if path.exists():
            for row in read(path):
                links[row['hash64']] = row['target']

    def extract(tags, action='tags'):
        tagfile = research/'requested.txt'
        tagfile.write_text('\n'.join(sorted(set(tags)))+'\n')
        subprocess.run(['pwsh', '-NoProfile', '-File', str(HERE/'charm_bridge.ps1'),
                        '-Action', action, '-TagList', str(tagfile), '-OutputDirectory', str(research)], check=True)

    if wanted64 - links.keys():
        for tag in clips:
            shutil.copy2(source/'raw'/f'{tag}.bin', raw/f'{tag}.bin')
        extract(clips, 'links')
        links.update({r['hash64']: r['target'] for r in read(research/'hash64_links.json')})

    def rawfile(tag):
        return next((p for p in [raw/f'{tag}.bin', source/'raw'/f'{tag}.bin'] if p.exists()), raw/f'{tag}.bin')

    rows = read(source/'sounds.json')
    for tag in sorted({links[h] for h in wanted64 if h in links}):
        meta = rawfile(tag).with_suffix('.json')
        if not meta.exists() or read(meta)['metadata']['Reference']['Hash32'] != 0x80809738:
            continue  # sequence/VFX reference, not a direct sound
        b = rawfile(tag).read_bytes()
        rows.append(dict(sound=tag, wems=[f'{struct.unpack_from("<I",b,o)[0]:08X}'
                                        for o in array(b, 32, 4)], source_kind='direct_clip_event'))
    banks = {row['sound']: f'{struct.unpack_from("<I",rawfile(row["sound"]).read_bytes(),24)[0]:08X}'
             for row in rows}
    missing = {tag for tag in [*banks.values(), *(w for r in rows for w in r['wems'])]
               if not rawfile(tag).exists()}
    if missing:
        extract(missing)
    for bank in set(banks.values()):
        shutil.copy2(rawfile(bank), research/f'{bank}.bnk')
    xml = research/'audio_banks.xml'
    subprocess.run([sys.executable, str(wwiser), '-d', 'xml', '-dn', str(xml.with_suffix('')),
                    *[str(research/f'{b}.bnk') for b in sorted(set(banks.values()))]], check=True)
    roots = ET.fromstring('<banks>'+xml.read_text(encoding='utf-8')+'</banks>')
    bank_nodes = {}
    for bank in roots:
        bank_nodes[_project_path(Path(bank.get('filename'))).stem] = {
            field(n, 'ulID'): n for n in bank.findall('./object[@name="HircChunk"]/list/object')}
    media = {}
    for row in rows:
        for tag in row['wems']:
            meta = read(rawfile(tag).with_suffix('.json'))
            media[meta['metadata']['Reference']['Hash32']] = tag
    source_events = {}
    definitions = {}
    reports = {}
    files = {}
    switches = {3264262460: 4242892217}  # source attached vs detached switch

    def add_event(name, sound, node_id=None, selected_switches=None, mono=False, loop=False):
        nodes = bank_nodes[banks[sound]]
        if node_id is None:
            events = [n for n in nodes.values() if n.get('name') == 'CAkEvent']
            if len(events) != 1:
                raise ValueError('Need explicit event selection for '+sound)
            actions = [nodes[int(f.get('value'))] for f in events[0].findall('.//field[@name="ulActionID"]')]
            plays = [n for n in actions if n.get('name') == 'CAkActionPlay']
            if len(plays) != 1:
                raise ValueError('Need explicit layered action selection for '+sound)
            node_id = field(plays[0], 'idExt')
        selection = selected_switches or switches
        leaves = media_branch(nodes, node_id, selection, allow_continuous=loop)
        entries = []
        for leaf in leaves:
            tag = media[leaf['media']]
            file_id = tag.lower()+('_mono' if mono else '')
            target = out/'sounds/mountaintop'/f'{file_id}.ogg'
            target.parent.mkdir(parents=True, exist_ok=True)
            cached = out/'sounds/native'/f'{tag.lower()}.ogg'
            if cached.exists() and sf.info(cached).channels <= 2:
                shutil.copy2(cached, target)
            else:
                wav = research/f'{tag}.wav'
                wem = research/f'{tag}.wem'
                shutil.copy2(rawfile(tag), wem)
                subprocess.run([str(vgmstream), '-i', '-D', '2', '-o', str(wav), str(wem)],
                               check=True, stdout=subprocess.DEVNULL)
                samples, rate = sf.read(wav)
                sf.write(target, samples, rate, format='OGG', subtype='VORBIS')
            if mono:
                samples, rate = sf.read(target, always_2d=True)
                sf.write(target, samples.mean(axis=1), rate, format='OGG', subtype='VORBIS')
            info = sf.info(target)
            files[file_id] = dict(file=str(target), sha256=sha(target), source_sha256=sha(rawfile(tag)),
                              frames=info.frames, sample_rate=info.samplerate, channels=info.channels)
            entries.append(dict(name='destiny2_gunpack:mountaintop/'+file_id, stream=False))
        event_id = 'mountaintop.'+name
        definitions[event_id] = dict(sounds=entries)
        reports[event_id] = dict(sound=sound, bank=banks[sound], bank_sha256=sha(rawfile(banks[sound])),
                                 root=node_id, switches=selection, media=leaves, mono=mono)
        source_events[sound] = 'destiny2_gunpack:'+event_id
        return source_events[sound]

    by_hash = {}
    for row in rows:
        if row.get('event'):
            name = row['name'].split('\\')[-1].split('.')[0].removeprefix('gl_field_forged_')
            by_hash[row['event']] = add_event(name, row['sound'])
        elif row.get('source_kind') == 'direct_clip_event':
            add_event('movement_'+row['sound'].lower(), row['sound'])
    # Verified gl_field_forged Play(576974784) -> attached/detached body container.
    # Its separate environment-switch action is not interchangeable with the body.
    firing_nodes = bank_nodes[banks['80D4BC79']]
    event = firing_nodes[0xB47A9D17]  # FNV1("gl_field_forged")
    action_ids = [int(f.get('value')) for f in event.findall('.//field[@name="ulActionID"]')]
    if 576974784 not in action_ids or field(firing_nodes[576974784], 'idExt') != 567552282:
        raise ValueError('Firing bank relation changed; do not substitute an unrelated media branch')
    shoot = add_event('shoot', '80D4BC79', 567552282)
    dry = add_event('dry_fire', '80D48B31')
    unresolved = []
    timeline = {}
    for tag, clip in clips.items():
        effects = {}
        for event in markers[tag]:
            sound = by_hash.get(event.get('event_hash'))
            if 'hash64' in event:
                sound = source_events.get(links.get(event['hash64']))
            if sound:
                key = str(event['time'])
                if key in effects:
                    raise ValueError('Multiple simultaneous voices require a layered event')
                effects[key] = dict(effect=sound)
            elif event.get('event_hash') == '425966ED':
                continue  # fire_1 is played by confirmed shot gameplay event, not the animation
            else:
                unresolved.append(dict(clip=tag, **event))
        clip.pop('sound_effects', None)
        if effects:
            clip['sound_effects'] = effects
        timeline[tag] = effects
    # Each Wwise switch node may select simultaneous random containers. Keep layers
    # separate so MC plays one variation from EACH layer, never one from the union.
    def switch_children(node_id, selected):
        node=firing_nodes[node_id]
        value=selected[field(node,'ulGroupID')]
        branch=next(n for n in node.findall('.//object[@name="CAkSwitchPackage"]')
                    if field(n,'ulSwitchID')==value)
        return [int(f.get('value')) for f in branch.findall('.//field[@name="NodeID"]')]
    remote_switch={3264262460:2369155019}
    acoustics={}
    for environment, value in [('inside',3553349781),('outside',438105790)]:
        acoustics[environment]={}
        for view, attached in [('local',4242892217),('remote',2369155019)]:
            selected={3264262460:attached,3932398587:value}
            container=switch_children(976020148,selected)[0]
            layers=switch_children(container,selected)
            acoustics[environment][view]=[add_event(f'tail_{environment}_{view}_{i}',
                '80D4BC79',node,selected,mono=view=='remote') for i,node in enumerate(layers)]
    remote_body=[add_event('shoot_remote_'+str(i),'80D4BC79',node,remote_switch,True)
                 for i,node in enumerate([722366040,787374456])]
    remote_hash={}
    for row in rows:
        if row.get('event'):
            name=row['name'].split('\\')[-1].split('.')[0].removeprefix('gl_field_forged_')
            remote_hash[row['event']]=add_event(name+'_remote',row['sound'],
                                              selected_switches=remote_switch,mono=True)
    remote_timeline=[]
    for event in markers['80A8A126']:
        if event.get('event_hash') in remote_hash:
            remote_timeline.append(dict(time=event['time'],effect=remote_hash[event['event_hash']]))
    # Projectile-associated banks. MC uses these two transient containers at impact;
    # their exact native VFX/event dispatch is not decoded. Do not include B91C's infinite layer.
    flight=add_event('projectile_flight','80D48F43',189625459,mono=True,loop=True)
    impacts=[add_event('projectile_impact_0','80D4B91C',992951099,mono=True),
             add_event('projectile_impact_1','80D4B913',229941401,mono=True)]
    runtime=dict(gun_id='destiny2_gunpack:mountaintop',environment=acoustics,
                 remote_shot=remote_body,remote_reload=remote_timeline,
                 reload_length=clips['80A8A126']['animation_length'],
                 projectile_flight=flight,projectile_impact=impacts,
                 environment_rule='MC: upward and horizontal collider rays at shooter; source inside/outside media',
                 mixing='MC levels/attenuation; source Wwise DSP and custom RTPC parameters not emulated')
    write(out/'native/mountaintop_audio_runtime.json',runtime)
    write(native_path, native)
    final_path = out/'animations/mountaintop.animation.json'
    final = read(final_path)
    provenance_path = final_path.with_suffix('.provenance.json')
    provenance = read(provenance_path)
    for name, clip in final['animations'].items():
        tag = name.split('.')[1].upper() if name.startswith('native.') else provenance['actions'][name]['source_clip']
        clip.pop('sound_effects', None)
        if timeline[tag]:
            clip['sound_effects'] = timeline[tag]
    write(final_path, final)
    provenance['animation_sha256'] = sha(final_path)
    provenance['audio_binding'] = 'audio_binding_report.json; native event frame / explicit 30 fps preview'
    write(provenance_path, provenance)
    display_path = out/'display/guns/mountaintop_display.json'
    display = read(display_path)
    display.setdefault('sounds', {}).update(shoot=shoot, shoot_3p=shoot, dry_fire=dry)
    # Local action audio follows clip progress/cancellation; no second full-length track.
    for name in ('reload_empty', 'reload_tactical', 'draw', 'put_away'):
        display['sounds'].pop(name, None)
    write(display_path, display)
    sounds_path = out/'sounds.json'
    sounds = read(sounds_path) if sounds_path.exists() else {}
    sounds.update(definitions)
    write(sounds_path, sounds)

    # Preserve all geometry/user keyframes: patch only generated effect keyframes.
    bbpath = out/'mountaintop_native.bbmodel'
    if bbpath.exists():
        bb = read(bbpath)
        for animation in bb['animations']:
            tag = animation['name'].split('.')[-1].upper()
            effects = dict(timeline.get(tag, {}))
            if tag == '80A8A133':
                effects = dict(effects)
                # BB sound channel supports multiple keyframes at the same time.
                effects['0.0000000'] = dict(effect=shoot)
            animator = animation.setdefault('animators', {}).setdefault('effects',
                dict(name='effects', type='effect', keyframes=[]))
            owned = {str(uuid.uuid5(uuid.NAMESPACE_URL, tag+time+effect['effect'].split(':')[1]))
                     for time,effect in effects.items()}
            animator['keyframes'] = [k for k in animator['keyframes']
                                    if not k.get('weapon_pipeline_audio') and k.get('uuid') not in owned]
            for time, effect in effects.items():
                event = effect['effect'].split(':')[1]
                media_id = definitions[event]['sounds'][0]['name'].split(':')[1]
                animator['keyframes'].append(dict(channel='sound', time=float(time),
                    data_points=[dict(effect=effect['effect'], file=str(out/'sounds'/(media_id+'.ogg')))],
                    uuid=str(uuid.uuid5(uuid.NAMESPACE_URL, tag+time+event)), weapon_pipeline_audio=True))
        write(bbpath, bb)
    report = dict(events=reports, timelines=timeline, files=files, unresolved_source_markers=unresolved,
                  firing_trigger='Minecraft confirmed shot; no shot sound in game animation timeline',
                  variants='Minecraft weighted random, source bank media branches; Wwise avoid-repeat not emulated',
                  limits=['Wwise custom RTPC and DSP not ported; environment branch chosen by MC enclosure rays',
                          'Put-away source clip has no sound marker; no fabricated marker',
                          'In-game listening not performed'], fps=30,
                  wwiser_source='https://github.com/bnnm/wwiser',
                  wwiser_revision=subprocess.check_output(['git','-C',str(wwiser.parent),'rev-parse','HEAD'],text=True).strip())
    write(out/'audio_binding_report.json', report)
    if install:
        installed = read(install/'sounds.json') if (install/'sounds.json').exists() else {}
        installed.update(definitions)
        write(install/'sounds.json', installed)
        for entry in files.values():
            file = _project_path(Path(entry['file'])); target = install/'sounds/mountaintop'/file.name
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(file, target)
        for relative in ('animations/mountaintop.animation.json', 'native/mountaintop_audio_binding.json'):
            target = install/relative
            target.parent.mkdir(parents=True, exist_ok=True)
            if relative.startswith('animations/'):
                shutil.copy2(final_path, target)
            else:
                write(target, report)
        write(install/'native/mountaintop_audio_runtime.json',runtime)
    print(json.dumps(dict(events=len(definitions), files=len(files),
                          markers=sum(map(len,timeline.values())), unresolved=len(unresolved))))


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('root', type=Path)
    p.add_argument('--wwiser', type=Path, default=_project_path(REPO/'build/weapon-tools/wwiser/wwiser.py'))
    p.add_argument('--vgmstream', type=Path, default=_project_path(Path('D:/download/Charm_Latest/ThirdParty/vgmstream/vgmstream-cli.exe')))
    p.add_argument('--install-audio', type=Path)
    args = p.parse_args()
    bind(args.root, args.wwiser, args.vgmstream, args.install_audio)


if __name__ == '__main__':
    main()
