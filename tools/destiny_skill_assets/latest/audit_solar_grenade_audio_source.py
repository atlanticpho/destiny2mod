"""Preserve the owned Solar audio graph without flattening its continuous mix.

Only frozen resource bytes and wwiser's static XML are read. No audio is played,
no original VM/callback executes, and no live runtime is registered or tested.
"""
from __future__ import annotations
import argparse
from pathlib import Path
import shutil
import struct
import xml.etree.ElementTree as ET
import prepare_solar_grenade_field_owner as base
from bind_mountaintop_audio import field
from source_sound_events import decode

RAW = Path('E:/A2/solar_grenade_a752_audio_more_20261013_run1/raw')
SOUND = Path('E:/A2/solar_grenade_audio_20261013_run1/raw')
XML = Path('E:/A2/solar_grenade_audio_selection_20261013_run1/bank.xml')


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    if a.out.exists():
        raise FileExistsError('Fresh audio evidence output required')
    a.out.mkdir(parents=True)
    root = ET.fromstring('<banks>'+base.raw(XML).decode('utf8')+'</banks>')
    nodes = {field(x, 'ulID'): x for x in root.findall('.//object[@name="HircChunk"]/list/object')}
    bank = RAW/'80D4B158.bin'
    sound = SOUND/'80D4B159.bin'
    binding = decode(base.raw(sound), base.read(sound.with_suffix('.json')), nodes, '80D4B158')
    assert binding['entry_event'] == 'A4367BC2' and binding['companion_event'] == '04C1553A'
    event_rows = []
    for role in binding['references']:
        actions = []
        for f in nodes[int(role['event'], 16)].findall('.//field[@name="ulActionID"]'):
            ident = int(f.get('value')); node = nodes[ident]
            actions.append(dict(id=f'{ident:08X}', kind=node.get('name'),
                                target=f'{field(node,"idExt"):08X}',
                                exact_xml=ET.tostring(node, encoding='unicode')))
        event_rows.append(dict(**role, actions=actions))
    assert [x['kind'] for x in event_rows[0]['actions']] == ['CAkActionPlay', 'CAkActionSeek']
    assert [x['kind'] for x in event_rows[1]['actions']] == ['CAkActionStop']
    assert {x['target'] for r in event_rows for x in r['actions']} == {'1E56B3ED'}
    container = nodes[0x1E56B3ED]
    assert container.get('name') == 'CAkRanSeqCntr'
    children = [int(x.get('value')) for x in container.findall('.//object[@name="Children"]/field[@name="ulChildID"]')]
    playlist = [dict(sound=f'{field(x,"ulPlayID"):08X}', weight=field(x,'weight'))
                for x in container.findall('.//object[@name="CAkPlayList"]/list/object')]
    parameters = {k: field(container, k) for k in ['sLoopCount', 'sLoopModMin', 'sLoopModMax',
        'wAvoidRepeatCount', 'eTransitionMode', 'eRandomMode', 'eMode', '_bIsUsingWeight',
        'bResetPlayListAtEachPlay', 'bIsContinuous', 'bIsGlobal']}
    assert parameters['bIsContinuous'] == 1 and parameters['eMode'] == 0
    # Preserve exact float strings; no random choices, seeks, or DSP are evaluated.
    float_parameters = {k: container.find(f'.//field[@name="{k}"]').get('value')
                        for k in ['fTransitionTime','fTransitionTimeModMin','fTransitionTimeModMax']}
    target = a.out/'assets/destiny2mod/native_skills/vfx/solar_grenade_full_audio'
    target.mkdir(parents=True)
    media = []
    for ident in children:
        node = nodes[ident]
        assert node.get('name') == 'CAkSound'
        source = field(node, 'sourceID')
        matches = []
        for meta in RAW.glob('80D64D1*.json'):
            m = base.read(meta)
            if m['metadata']['Reference']['Hash32'] == source:
                matches.append(meta.with_suffix('.bin'))
        assert len(matches) == 1
        original = matches[0]
        destination = target/(original.stem+'.wem')
        shutil.copyfile(original, destination)
        assert base.ref(original)['sha256'] == base.ref(destination)['sha256']
        media.append(dict(sound=f'{ident:08X}', source_id=f'{source:08X}',
            source=base.ref(original), copied_wem=base.ref(destination),
            exact_sound_xml=ET.tostring(node, encoding='unicode')))
    parents = []; current = field(container, 'DirectParentID'); seen = set()
    while current:
        assert current not in seen and current in nodes
        seen.add(current); node = nodes[current]
        parents.append(dict(id=f'{current:08X}', kind=node.get('name'),
                            exact_xml=ET.tostring(node, encoding='unicode')))
        current = field(node, 'DirectParentID')
    shared = []
    for ident, node in nodes.items():
        for f in node.findall('.//field'):
            name = f.get('name')
            if name in ['OverrideBusId','auxID','RTPCID','ulStateGroupID'] and int(f.get('value')):
                shared.append(dict(owner=f'{ident:08X}', input=name, id=f'{int(f.get("value")):08X}',
                    role='shared_audio_engine_input_not_synthesized'))
    contract = dict(schema=1, item=2216698406, source_version='245048.26.10.05.2202.v500_live.main',
        sound=base.ref(sound), bank=base.ref(bank), parsed_xml=base.ref(XML),
        sound_binding=binding, events=event_rows, container='1E56B3ED',
        parameters=parameters, float_parameters=float_parameters, playlist=playlist,
        exact_container_xml=ET.tostring(container, encoding='unicode'),
        media=media, parent_chain=parents, shared_audio_inputs=shared,
        owned_entry_companion_media_selection_static_closed=True,
        native_shuffle_rng_seek_dsp_and_work_dispatch_runtime_closed=False,
        playback_executed=False, VM_run=False, GL_run=False, MC_run=False,
        compiled=False, runtime_admitted=False, complete_skill=False)
    base.save(target/'source_contract.json', contract)
    base.save(a.out/'receipt.json', dict(tool=base.ref(__file__), contract=base.ref(target/'source_contract.json'),
        media_count=len(media), HIRC_nodes=len(nodes), owned_audio_static_selection_closed=True,
        source_only=True, playback_executed=False, VM_run=False, GL_run=False, MC_run=False,
        runtime_admitted=False, complete_skill=False))
    print(dict(out=str(a.out), media=len(media), event_actions=[[(x['kind'],x['target'])for x in r['actions']]for r in event_rows]))


if __name__ == '__main__':
    main()
