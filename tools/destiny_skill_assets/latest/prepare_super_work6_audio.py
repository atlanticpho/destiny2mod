"""Export explicitly selected super Work6 events from current source packages.

The spec owns admission. This tool preserves original Work6 routes/parameters,
Wwise entry/companion actions, media and init defaults; it does not run a skill.
Historical indexes only locate named Hash64/media namespaces. Current extracted
metadata and bytes must independently match before anything is published.
"""
from __future__ import annotations

import argparse
import datetime
import hashlib
import json
import re
from pathlib import Path
import sqlite3
import struct
import subprocess
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[3]
sys.path[:0] = [str(ROOT/'tools'), str(ROOT/'tools/weapon_pipeline'),
                'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from workspace_paths import resolve_project_path
from source_hunter_golden_extract import BASE_LOCK, package, sha
from source_hunter_golden_hash64 import verify as verify_hash64
from bind_mountaintop_audio import field
from source_audio_rtpc import decode
from source_motion import component_body
from prepare_solar_grenade_field_owner import array
from audio_encoding import write_vorbis

INDEX = Path('E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010/package_index.sqlite3')
ASSETS = ROOT/'src/main/resources/assets/destiny2mod'


def save(path, value):
    path = Path(path); path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2)+'\n', encoding='utf8')


def register_profile_events(assets, profiles):
    """Publish Minecraft events from the final media paths, including shared OGG references."""
    registry = Path(assets) / 'sounds.json'
    current = json.loads(registry.read_bytes()) if registry.exists() else {}
    additions = {}
    for profile in profiles:
        prefix = profile['sound_event_prefix']
        for row in profile['media']:
            namespace, path = row['resource'].split(':', 1)
            if not path.startswith('sounds/') or not path.endswith('.ogg'):
                raise ValueError('Invalid published sound resource ' + row['resource'])
            event = prefix + row['id'].lower()
            definition = {'sounds': [{'name': namespace + ':' + path[7:-4], 'stream': True}]}
            if event in additions and additions[event] != definition:
                raise ValueError('Conflicting source media for Minecraft event ' + event)
            additions[event] = definition
    if any(current.get(event) != value for event, value in additions.items()):
        current.update(additions)
        registry.write_bytes((json.dumps(current, ensure_ascii=False, separators=(',', ':')) + '\n').encode('utf8'))
    return additions


def pin(path):
    path = Path(path)
    return dict(path=str(path), bytes=path.stat().st_size, sha256=sha(path))


def media_namespace(db, ident):
    """The old index also contains bootflow unpacked tables, not tag namespaces.

    A media-ID match is a hint only. An extractable tag must belong to the
    package ID encoded in that tag; current extraction verifies metadata/bytes.
    Do not select an arbitrary first row when multiple actual namespaces exist.
    """
    candidates = set()
    for tag, source in db.execute(
            'SELECT hash,package FROM entries WHERE type=26 AND subtype=7 AND class=?',
            (int(ident, 16),)):
        match = re.search(r'_([0-9a-f]{4})_(\d+)\.pkg$', Path(source).name, re.I)
        if match and (tag - 0x80800000) >> 13 == int(match[1], 16):
            candidates.add(tag)
    if len(candidates) != 1:
        raise ValueError('Media namespace hint missing/ambiguous '+ident)
    return f'{next(iter(candidates)):08X}'


def extract(tags, out, scope):
    """Named tags only; all package patch headers and current executable pinned."""
    out = Path(out)
    if out.exists():
        record = json.loads((out/'verification.json').read_text('utf8'))
        if not set(tags).issubset(record['tags']) or not record['before_after_source_unchanged']:
            raise ValueError('Existing extraction has another scope')
        for r in record['records']:
            if sha(out/'raw'/(r['tag']+'.bin')) != r['sha256']:
                raise ValueError('Existing extracted bytes changed')
        return out/'raw'
    baseline = json.loads(BASE_LOCK.read_text('utf8'))
    game = Path(baseline['game_path']); tiger = Path(baseline['tiger_path'])
    exe = game/'destiny2.exe'
    if sha(exe) != baseline['exe_sha256'] or sha(tiger) != baseline['tiger_sha256']:
        raise ValueError('Current source/tool differs from verified baseline')
    packages = []
    for pid in sorted({(int(t, 16)-0x80800000) >> 13 for t in tags}):
        paths = sorted((game/'packages').glob(f'*_{pid:04x}_*.pkg'))
        if not paths or len({p.name.rsplit('_', 1)[0] for p in paths}) != 1:
            raise ValueError('Missing or ambiguous current namespace '+f'{pid:04X}')
        packages.extend(package(p) for p in paths)
    out.mkdir(parents=True)
    lock = dict(schema=1, created_utc=datetime.datetime.now(datetime.timezone.utc).isoformat(),
        scope=scope, tags=tags, game_path=str(game), exe_version=baseline['exe_version'],
        exe_sha256=baseline['exe_sha256'], tiger_path=str(tiger), tiger_sha256=baseline['tiger_sha256'],
        package_files=packages, previous_lock=pin(BASE_LOCK))
    save(out/'source_lock.json', lock)
    (out/'tags.txt').write_text('\n'.join(tags)+'\n', encoding='ascii')
    reader = ROOT/'tools/destiny_skill_assets/latest/read_tags.ps1'
    with (out/'extract.log').open('w', encoding='utf8') as log:
        run = subprocess.run(['pwsh', '-NoProfile', '-File', str(reader), '-TagList', str(out/'tags.txt'),
            '-SourceLock', str(out/'source_lock.json'), '-OutDir', str(out/'raw'), '-CharmDir', str(tiger.parent)],
            stdout=log, stderr=subprocess.STDOUT)
    unchanged = sha(exe) == lock['exe_sha256'] and sha(tiger) == lock['tiger_sha256'] and all(
        package(Path(r['path'])) == r for r in packages)
    records = [dict(tag=t, **pin(out/'raw'/(t+'.bin'))) for t in tags if (out/'raw'/(t+'.bin')).exists()]
    save(out/'verification.json', dict(tags=tags, records=records, extraction_returncode=run.returncode,
        before_after_source_unchanged=unchanged, source_lock=pin(out/'source_lock.json')))
    if run.returncode or not unchanged or len(records) != len(tags):
        raise RuntimeError('Current selected extraction failed: '+str(out/'extract.log'))
    return out/'raw'


def value(node, name, default=0):
    f = node.find('.//field[@name="'+name+'"]')
    return default if f is None else float(f.get('value'))


def props(node, path):
    result = {}
    for row in node.findall(path):
        f = row.find('.//field[@name="pValue"]')
        if f is not None: result[str(field(row, 'pID'))] = float(f.get('value'))
    return result


def parse_bank(raw, out):
    out = Path(out)
    if not out.exists():
        parser = resolve_project_path(ROOT/'build/weapon-tools/wwiser/wwiser.py')
        run = subprocess.run([sys.executable, str(parser), '-d', 'xml', '-dn', str(out.with_suffix('')), str(raw)],
            capture_output=True, text=True)
        if run.returncode or not out.exists(): raise RuntimeError('Original bank parse failed '+str(raw)+run.stderr)
    return ET.parse(out).getroot()


def selected_nodes(tree, entry, companion, *, source_inventory_only=False, grenade_playback=False, void_actor=False, nested_events=False):
    version = int(tree.get('version'))
    if version != 150: raise ValueError('Selected super audio bank version changed')
    raw = {field(n, 'ulID'): n for n in tree.findall('.//object[@name="HircChunk"]/list/object')}
    selected = {}; parameters = set(); media = set(); edges = {}; expanded = set()
    def expand(ident):
        if ident in expanded:return
        expanded.add(ident)
        node=selected[ident]
        if node['kind']=='CAkSound' and not node['silence'] and 'source_plugin' not in node:media.add(node['media'])
        for child in edges[ident]:visit(child)
    def visit(ident, playable=True):
        if ident in (0, 0xffffffff, 0x811c9dc5): return
        if ident in selected:
            if playable:expand(ident)
            return
        if ident not in raw: raise ValueError('Referenced external audio node needs its real source '+f'{ident:08X}')
        n = raw[ident]; kind = n.get('name')
        r = dict(id=f'{ident:08X}', kind=kind, parent=f'{int(value(n,"DirectParentID")):08X}',
                 properties=props(n, './/object[@name="NodeInitialParams"]/object/list[@name="pProps"]/object'))
        curves = [decode(c, version) for c in n.findall('.//object[@name="RTPC"]')]
        r['voice_curves'] = [c for c in curves if c['property'] in (0,1,42) and c['accumulation'] in (1,2,3,5) and c['scaling'] in (0,2)]
        r['other_source_properties'] = [c for c in curves if c not in r['voice_curves']]
        # Output-bus gain and initial delay read RTPCs even when the voice itself
        # has no curve on that parameter. Export their original Init-bank values.
        rendered_curves = r['voice_curves'] + [c for c in r['other_source_properties'] if c['property'] in (13, 34)]
        for c in rendered_curves:
            target=raw.get(int(c['parameter'],16))
            if target is not None and target.get('name')=='CAkTimeModulator':
                rtpc=next(row for row in n.findall('.//object[@name="RTPC"]') if field(row,'RTPCID')==int(c['parameter'],16))
                if field(rtpc,'rtpcType')!=4:raise ValueError('Time modulator has a different RTPC type')
                if not (source_inventory_only or void_actor):
                    raise ValueError('Time-modulated voice requires an event-clock consumer')
                c['time_modulator']=dict(id=c['parameter'],properties=props(target,'./object[@name="ModulatorInitialValues"]/object/list[@name="pProps"]/object'),
                         source=ET.tostring(target,encoding='unicode'))
            elif nested_events and target is not None and target.get('name')=='CAkLFOModulator':
                if (version,c['parameter_type'],c['property'],c['accumulation'])!=(150,4,0,2):
                    raise ValueError('Unsupported LFO destination')
                controls=[decode(a,version) for a in target.findall('.//object[@name="RTPC"]')]
                p=props(target,'./object[@name="ModulatorInitialValues"]/object/list[@name="pProps"]/object')
                if not p:raise ValueError('Missing LFO properties')
                c['lfo']=dict(properties=p,controls=controls)
                parameters.update(a['parameter'] for a in controls)
            else:parameters.add(c['parameter'])
        children = []
        if kind == 'CAkEvent':
            r['actions'] = [f'{int(f.get("value")):08X}' for f in n.findall('.//field[@name="ulActionID"]')]; children += r['actions']
        elif nested_events and kind=='CAkActionPlayEvent':
            target=field(n,'idExt')
            if field(n,'ulActionType')!=0x2103 or target not in raw or raw[target].get('name')!='CAkEvent':
                raise ValueError('Unsupported nested playback target')
            delay=props(n,'./object[@name="ActionInitialValues"]/object/list[@name="pProps"]/object')
            if set(delay)-{'58'}:raise ValueError('Unexpected nested event properties')
            r.update(target=f'{target:08X}',action_properties=delay)
            children.append(r['target'])
        elif kind in ('CAkActionPlay','CAkActionStop','CAkActionBreak','CAkActionSeek'):
            r.update(target=f'{field(n,"idExt"):08X}', action_properties=props(n, './object[@name="ActionInitialValues"]/object/list[@name="pProps"]/object'), fade_curve=int(value(n,'eFadeCurve',4)))
            # v150 action property 60 is the float chance of executing this play.
            if nested_events and kind=='CAkActionPlay' and version==150 and '60' in r['action_properties']:
                chance=float(r['action_properties'].pop('60'))
                if not 0<=chance<=100:raise ValueError('Invalid action probability')
                r['play_percent']=chance
            if set(r['action_properties'])-{'58','59'}: raise ValueError('Unconverted original action properties')
            if grenade_playback and kind=='CAkActionBreak':r['finish_current']=True
            if kind == 'CAkActionSeek':
                r.update(seek_relative=bool(field(n,'bIsSeekRelativeToDuration')), seek=value(n,'fSeekValue'), seek_min=value(n,'fSeekValueMin'), seek_max=value(n,'fSeekValueMax'), snap=field(n,'bSnapToNearestMarker'))
            if kind in ('CAkActionStop','CAkActionBreak') and int(r['target'],16) not in raw:
                r['external_stop_target'] = True
            else: children.append(r['target'])
        elif void_actor and kind=='CAkActionSetGameParameter':
            assert (ident,field(n,'ulActionType'),field(n,'idExt'),field(n,'eValueMeaning'),value(n,'base'),value(n,'min'),value(n,'max')) in (
                (0x11C72CD5,0x1403,0xBBE0B10F,1,0,0,0),
                (0x0AA4B05F,0x1302,0x440199A0,1,1,0,0),
                (0x22A00070,0x1403,0x440199A0,1,0,0,0))
            parameters.add('%08X'%field(n,'idExt'))
            r.update(target=f'{field(n,"idExt"):08X}',absolute_value=value(n,'base'),
                     action_properties=props(n,'./object[@name="ActionInitialValues"]/object/list[@name="pProps"]/object'),fade_curve=field(n,'eFadeCurve'))
            assert r['action_properties']==({'58':380.,'59':100.} if ident==0x22A00070 else {'59':100.}) and r['fade_curve']==4
        elif grenade_playback and kind=='CAkActionSetAkProp':
            if (field(n,'ulActionType'),field(n,'eValueMeaning'),value(n,'min'),value(n,'max'),field(n,'bIsBus')) not in ((0x0a03,2,0,0,0),(0x0803,2,0,0,0),(0x0903,1,0,0,0)):
                raise ValueError('Unowned voice property action')
            r.update(target=f'{field(n,"idExt"):08X}', action_properties=props(n,'./object[@name="ActionInitialValues"]/object/list[@name="pProps"]/object'),
                     fade_curve=field(n,'eFadeCurve'),property_type=field(n,'ulActionType'),amount=value(n,'base'))
            children.append(r['target'])
        elif kind == 'CAkSound':
            source=field(n,'sourceID')
            plugin=field(n,'ulPluginID')
            r.update(media=f'{source:08X}', silence=plugin==0x00650002)
            preset=raw.get(source)
            if preset is not None and preset.get('name')=='CAkFxCustom' and (plugin&15)==2 and field(preset,'fxID')==plugin:
                parent=raw.get(int(r['parent'],16))
                # A switch dispatches its selected children independently. A terminal Silence voice
                # owns no PCM and cannot advance a sibling or a serial playlist.
                terminal_silence=(r['silence'] and parent is not None and parent.get('name')=='CAkSwitchCntr'
                                  and preset.find('.//object[@name="AkFXSrcSilenceParams"]') is not None)
                if not source_inventory_only and not terminal_silence and not (grenade_playback and plugin==0x00780002):
                    raise ValueError(f'Wwise source plugin {plugin:08X} preset {source:08X} needs a playback implementation')
                del r['media']
                r['source_plugin']=dict(id=f'{plugin:08X}',preset=f'{source:08X}',definition=ET.tostring(preset,encoding='unicode'))
        elif kind == 'CAkSwitchCntr':
            r.update(group=f'{field(n,"ulGroupID"):08X}', default=f'{field(n,"ulDefaultSwitch"):08X}', switches={})
            for c in n.findall('.//object[@name="CAkSwitchPackage"]'):
                branch = [f'{int(f.get("value")):08X}' for f in c.findall('.//field[@name="NodeID"]')]
                if void_actor and ident==0x250ED230 and field(c,'ulSwitchID')==0x8D366FCB:
                    # A dangling reference in the third-person branch only. Preserve
                    # both real children and separately report the absent layer.
                    declared={int(x.get('value'))for x in n.findall('.//field[@name="ulChildID"]')}
                    assert 0x3A2A3200 not in declared and 0x3A2A3200 not in raw
                    assert branch==['3A2A3200','2631255B','3E94EBD6'],branch
                    r['unresolved_switch_children']={'8D366FCB':branch[:1]}
                    branch=branch[1:]
                r['switches'][f'{field(c,"ulSwitchID"):08X}'] = branch; children += branch
        elif kind == 'CAkRanSeqCntr':
            r.update(mode=field(n,'eMode'), random_mode=field(n,'eRandomMode'), continuous=bool(field(n,'bIsContinuous')), loops=field(n,'sLoopCount'), avoid=field(n,'wAvoidRepeatCount'), transition_mode=field(n,'eTransitionMode'), transition_ms=value(n,'fTransitionTime'), choices=[dict(node=f'{field(c,"ulPlayID"):08X}',weight=field(c,'weight')) for c in n.findall('.//object[@name="AkPlaylistItem"]')])
            # Step playlists select one child per play. A transition between consecutive children only exists in continuous mode.
            fixed_trigger_sequence=(r['transition_mode']==5 and r['mode']==1 and r['loops']==1
                and r['transition_ms']>0 and value(n,'fTransitionTimeModMin')==0 and value(n,'fTransitionTimeModMax')==0)
            grenade_transition=False
            if grenade_playback and r['continuous']:
                lo,hi=value(n,'fTransitionTimeModMin'),value(n,'fTransitionTimeModMax')
                if r['transition_mode'] in (1,2) and lo==hi==0 and r['transition_ms']>0:
                    grenade_transition=True
                elif r['transition_mode']==5 and r['mode']==0 and r['transition_ms']+lo>0 and lo<=hi:
                    r.update(trigger_min_ms=lo,trigger_max_ms=hi)
                    grenade_transition=True
            if (r['continuous'] and r['transition_mode'] not in (0,4) and not fixed_trigger_sequence and not grenade_transition) or r['mode'] not in (0,1) or r['random_mode'] not in (0,1) or field(n,'sLoopModMin') or field(n,'sLoopModMax'):
                raise ValueError(f'Unsupported playlist {ident:08X}: mode={r["mode"]} continuous={r["continuous"]} transition={r["transition_mode"]} loop_mods={field(n,"sLoopModMin")},{field(n,"sLoopModMax")}')
            children += [c['node'] for c in r['choices']]
        elif kind in ('CAkActorMixer','CAkLayerCntr'):
            r['children'] = [f'{int(f.get("value")):08X}' for f in n.findall('.//object[@name="Children"]/field[@name="ulChildID"]')]; children += r['children']
        else: raise ValueError('Unconverted original super audio node '+kind)
        selected[ident] = r
        edges[ident] = [int(key,16) for key in children]
        if playable:expand(ident)
        parent = int(r['parent'],16)
        # A parent contributes inherited mix/RTPC values. Its other children
        # are siblings, not sounds requested by this event. A later actual
        # event targeting that parent upgrades it through expand above.
        if parent in raw: visit(parent,False)
    visit(entry); visit(companion)
    if nested_events:
        # Reject cyclic event dispatch, including delayed cycles, before publishing a profile.
        from graphlib import TopologicalSorter
        graph=TopologicalSorter()
        for ident,node in selected.items():
            if node['kind']=='CAkEvent':
                for action in node['actions']:
                    child=selected[int(action,16)]
                    if child['kind']=='CAkActionPlayEvent':
                        graph.add(ident,int(child['target'],16))
        graph.prepare()
    if void_actor:
        # RTPCs nested below CAkLayer affect the associated direct children.
        # Flattening them onto CAkLayerCntr multiplies unrelated layers together.
        for ident,parent in selected.items():
            if parent['kind']!='CAkLayerCntr':continue
            for layer in raw[ident].findall('.//object[@name="CAkLayer"]'):
                associated=[int(f.get('value')) for f in layer.findall('.//field[@name="ulAssociatedChildID"]')]
                for source in layer.findall('.//object[@name="RTPC"]'):
                    spec=decode(source,version)
                    curves=parent['voice_curves']
                    if spec['property'] not in (0,1,42):continue
                    record,=[v for v in curves if v['curve']==spec['curve'] and v['parameter']==spec['parameter']]
                    assert associated and all(f'{child:08X}' in parent['children'] for child in associated)
                    curves.remove(record)
                    for child in associated:
                        if child in selected:
                            selected[child]['voice_curves'].append(dict(record,source_layer='%08X'%field(layer,'ulLayerID')))

    return {f'{k:08X}':v for k,v in selected.items()}, parameters, media


def export(spec_path, out, profile_resource, event_prefix):
    import soundfile as sf
    spec = json.loads(Path(spec_path).read_text('utf8')); out = Path(out); out.mkdir(parents=True, exist_ok=True)
    rows = spec['works']; sequences = sorted({r['sequence'] for r in rows})
    source = extract(sequences, out/'sequences', 'Explicit super Work6 owners; no unrelated package content')
    work_rows = []; hash_keys = []
    for row in rows:
        sequence = row['sequence']; blob = (source/(sequence+'.bin')).read_bytes(); at = row['offset']; record = blob[at:at+112]
        if row.get('expected_sequence_sha256') and hashlib.sha256(blob).hexdigest()!=row['expected_sequence_sha256']:
            raise ValueError('Current Work6 owner differs from its bound timeline '+sequence)
        if len(record) != 112 or blob[at-4:at].hex() != '40668080' or record[0x1c] != 6: raise ValueError('Actual Work6 schema/index mismatch')
        if any(record[0x60:0x68]) or array(blob,at+0x28,8): raise ValueError('Additional source audio switch/range behavior')
        direct,flags,h64 = struct.unpack_from('<IIQ',record,0x50)
        body,_ = component_body(blob); route_at = body+0x248+struct.unpack_from('<q',blob,body+0x238)[0]+record[0x68]*6
        routing = blob[route_at:route_at+6]; route_base = body+0x258+struct.unpack_from('<q',blob,body+0x248)[0]
        routes = [dict(offset=p,kind=blob[p],socket_name=f'{struct.unpack_from("<I",blob,p+8)[0]:08X}',raw=blob[p:p+16].hex()) for i in range(routing[2],routing[2]+routing[3]) for p in [route_base+i*16]]
        params = []
        for p in array(blob,at+0x38,72):
            indices = array(blob,p+0x38,4)
            if struct.unpack_from('<i',blob,p)[0] or blob[p+0x34] or len(indices) != 1: raise ValueError('Additional source audio parameter expression')
            params.append(dict(offset=p,name=f'{struct.unpack_from("<I",blob,p+0x30)[0]:08X}',bound_input=struct.unpack_from('<I',blob,indices[0])[0],raw72=blob[p:p+72].hex()))
        item = dict(**row,source=pin(source/(sequence+'.bin')),original112=record.hex(),routes=routes,parameters=params,
                    sound=None if not flags&1 else f'{direct:08X}',hash64=f'{h64:016X}')
        work_rows.append(item)
        if not flags&1: hash_keys.append(item['hash64'])
    if hash_keys:
        links = verify_hash64(sorted(set(hash_keys)),out/'current-hash64.json')
        by_key = {r['requested_hash64']:r['target'] for r in links['records']}
        for w in work_rows:
            if w['sound'] is None:w['sound'] = by_key[w['hash64']]
    sound_tags = sorted({r['sound'] for r in work_rows})
    return export_sound_profile(sound_tags,work_rows,spec_path,out,profile_resource,event_prefix)


def export_sound_profile(sound_tags,work_rows,spec_path,out,profile_resource,event_prefix):
    """Shared source bank/media export. The caller retains its Work6 or 873F contract."""
    import soundfile as sf
    spec=json.loads(Path(spec_path).read_text('utf8'));out=Path(out);out.mkdir(parents=True,exist_ok=True)
    sounds = extract(sound_tags,out/'sounds','Only explicitly selected source sound descriptors')
    banks = sorted({f'{struct.unpack_from("<I",(sounds/(t+".bin")).read_bytes(),24)[0]:08X}' for t in sound_tags}|{'80A605C4'})
    bank_raw = extract(banks,out/'banks','Only referenced Work6 Wwise banks and original init defaults')
    definitions = []; params = set(); media_ids = set()
    for sound in sound_tags:
        blob = (sounds/(sound+'.bin')).read_bytes(); entry,companion = struct.unpack_from('<II',blob,8); bank = f'{struct.unpack_from("<I",blob,24)[0]:08X}'
        nodes,p,m = selected_nodes(parse_bank(bank_raw/(bank+'.bin'),out/(bank+'.xml')),entry,companion,**({'source_inventory_only':True} if spec.get('source_inventory_only') else {}))
        definitions.append(dict(sound=sound,bank_version=150,binding=dict(entry_event=f'{entry:08X}',companion_event=None if companion==0x811c9dc5 else f'{companion:08X}',bank=bank),nodes=nodes))
        params.update(p); media_ids.update(m)
        for row in work_rows:
            if row['sound']==sound: row.update(entry_event=f'{entry:08X}',companion_event=f'{companion:08X}')
    init = parse_bank(bank_raw/'80A605C4.bin',out/'80A605C4.xml'); defaults={}
    for p in init.findall('.//object[@name="RTPCRamping"]'):
        key=f'{field(p,"RTPC_ID"):08X}'
        if key in params: defaults[key]=dict(value=value(p,'fValue'),builtin=field(p,'eBindToBuiltInParam'),ramp=field(p,'rampType'))
    missing_defaults=sorted(params-set(defaults))
    if missing_defaults and not spec.get('source_inventory_only',False):
        raise ValueError('Original init bank missing selected voice parameter '+str(missing_defaults))
    db=sqlite3.connect(INDEX.as_uri()+'?mode=ro',uri=True); by_id={}
    for ident in sorted(media_ids):
        by_id[ident]=media_namespace(db,ident)
    raw_media=extract(sorted(set(by_id.values())),out/'media','Only reachable entry/companion source media') if by_id else None
    media_metadata = {} if raw_media is None else {r['hash']:r for r in json.loads(next(raw_media.glob('extraction_*.json')).read_text('utf-8-sig'))}
    profile_target=ASSETS/profile_resource
    prior_media={} if not profile_target.exists() else {m['id']:m for m in json.loads(profile_target.read_text('utf8'))['media']}
    media=[]; audio_dir=ASSETS/'sounds'/event_prefix.rstrip('.').replace('.','/'); audio_dir.mkdir(parents=True,exist_ok=True)
    decoder=Path('E:/destiny2mod-workspace/toolchains/charm/v3.3.8/runtime/ThirdParty/vgmstream/vgmstream-cli.exe')
    for ident,tag in by_id.items():
        src=raw_media/(tag+'.bin'); meta=media_metadata[tag]
        if (meta['type'],meta['subtype'],meta['class'])!=(26,7,ident): raise ValueError('Current media metadata differs from hint '+ident)
        target=audio_dir/(ident.lower()+'.ogg')
        if target.exists():
            prior=prior_media.get(ident)
            current_source=pin(src)
            if prior is None or any(current_source[k]!=prior['original_WEM'][k] for k in ('bytes','sha256')) or pin(target)!=prior['converted_OGG']:
                raise ValueError('Preserve changed existing source media '+ident)
            info=sf.info(target);frames=info.frames;channels=info.channels;rate=info.samplerate
        else:
            wem=out/(ident+'.wem'); wem.write_bytes(src.read_bytes()); wav=out/(ident+'.wav')
            run=subprocess.run([str(decoder),'-i','-D','2','-o',str(wav),str(wem)],capture_output=True,text=True)
            if run.returncode: raise RuntimeError('Source media decode failed '+ident+run.stderr)
            samples,rate=sf.read(wav,always_2d=True)
            if rate!=48000 or samples.shape[1] not in (1,2): raise ValueError('Unexpected source media output layout')
            write_vorbis(target,samples,rate);frames=len(samples);channels=samples.shape[1]
        resource='destiny2mod:'+target.relative_to(ASSETS).as_posix()
        media.append(dict(id=ident,resource=resource,original_WEM=pin(src),converted_OGG=pin(target),frames=frames,channels=channels,sample_rate=rate))
    target=ASSETS/profile_resource
    profile=dict(schema=1,work_count=len(work_rows),sound_event_prefix=event_prefix,output_channels=2,sound_definitions=definitions,
        media=media,original_parameter_defaults=defaults,works=work_rows,source_version=json.loads(BASE_LOCK.read_text('utf8'))['exe_version'],
        native_DSP_complete=False,host_policy=spec.get('host_policy',{}))
    if spec.get('source_inventory_only',False):
        profile.update(runtime_admitted=False, missing_original_parameter_defaults=missing_defaults)
    if spec.get('origin')=='original_873F_SurfaceResponse_BC7B_sound9738':
        if work_rows:raise ValueError('A surface request must not fabricate Work6 definitions')
        profile.update(origin=spec['origin'],not_a_Work6_definition=True,source_selection=spec['source_selection'])
    save(target,profile)
    save(out/'sound_entries.json',register_profile_events(ASSETS,[profile]))
    save(out/'report.json',dict(tool=pin(__file__),spec=pin(spec_path),profile=pin(target),works=len(work_rows),sounds=len(definitions),media=len(media),
        source_only=True,MC_run=False,visual_acceptance=False,compiled=False,sound_entries=pin(out/'sound_entries.json')))
    print(json.dumps(dict(profile=str(target),works=len(work_rows),sounds=len(definitions),media=len(media))))
    return profile


if __name__=='__main__':
    if sys.argv[1:2] == ['register-profiles']:
        p=argparse.ArgumentParser(description='Merge events from published Work6 or surface audio profiles.')
        p.add_argument('profiles',type=Path,nargs='+');p.add_argument('--assets',type=Path,default=ASSETS)
        a=p.parse_args(sys.argv[2:])
        print(len(register_profile_events(a.assets,[json.loads(f.read_bytes()) for f in a.profiles])))
        sys.exit(0)
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--spec',type=Path,required=True);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--profile-resource',required=True);p.add_argument('--event-prefix',required=True)
    a=p.parse_args();export(a.spec,a.out,a.profile_resource,a.event_prefix)
