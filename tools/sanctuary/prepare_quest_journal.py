"""Prepare the current 80C0DA0E bounty branch for the MC quest journal.

No screenshot crops or replacement artwork. The director camera and navigation
shell are separate owners; this file publishes only the resolved inner branch.
"""
import argparse
import hashlib
import json
from PIL import Image
from pathlib import Path


def prepare(root, assets):
    graph_path=root/'native-dispatch/composed-current-quests-80C0DA0E.json'
    graph=json.loads(graph_path.read_bytes())
    replay=json.loads((root/'native-dispatch/current-quest-grid-replay-20261210.json').read_bytes())
    assert replay['passed'] and replay['substituted_calls']==[]
    used={1,2,3,50,51,52,208,209,210,211,212,220,293,294,298,339,359,360,362,
          5026,5027,5028,5029,5030,5031,5047,5080,5081,5082,5083,5084,5090,5091,5095,5096,5097,5099}
    used.update(range(220,240))
    used.update(range(339,359))
    used.update([5020,5022,5023,5024,5025,5041,5100])
    props={str(n):{} for n in used}
    for a in graph['assignments']:
        if a['node'] not in used:continue
        v=a['value']
        if v['kind'] in ('float','float4','boolean','integer32'):
            props[str(a['node'])].setdefault('/'.join(map(str,[*a['path'],a['port']])),v.get('value',v.get('raw_u32')))
    textures=[]
    source=root/'current-quest-layout-refs-20261210/visuals'
    for node,bitmap,texture in [(5026,'80A9F8A2','80C24603'),(5027,'80A9F8A1','80C24601'),(5097,'80A9F79A','80C24585')]:
        import struct
        assert struct.unpack_from('<I',(source/'raw'/f'{bitmap}.bin').read_bytes(),144)[0]==int(texture,16)
        png=source/'textures'/f'{texture}.png';name='quest_'+texture.lower()
        installed=assets/'textures/gui/sprites/sanctuary/native'/f'{name}.png'
        assert installed.read_bytes()==png.read_bytes()
        textures.append(dict(node=node,bitmap=bitmap,texture=texture,sprite='native/'+name,sha256=hashlib.sha256(png.read_bytes()).hexdigest()))
    # Same current Chinese style, verified by source key, never copied from a
    # visually similar label. The resource generation already owns this font.
    key=next(a['value']['hash'] for a in graph['assignments'] if a['node']==209 and a['port']==1035)
    widgets=json.loads((assets/'sanctuary/native_widgets.json').read_bytes())
    font=next(v for v in widgets['fonts'].values() if v['key']==key)
    assert key=='6DFE676D'
    def tag(n):
        return next(a['value']['tag'] for a in graph['assignments'] if a['node']==n and a['port']==1536)
    assert tag(5022)==tag(5023)==tag(5027) and tag(5024)==tag(5025)==tag(5026)
    assert tag(239)==tag(358)=='80A9F4B1' and tag(5100)=='80A9F497'
    arrow=assets/'textures/gui/sprites/native_character/80a9f4b0.png'
    original=root/'selected-child-visuals-20261209/textures/80A9F4B0.png'
    with Image.open(arrow) as a,Image.open(original) as b:
        assert a.size==b.size and a.convert('RGBA').tobytes()==b.convert('RGBA').tobytes()
    # Resolve each embedded instance independently. Their anchors and orientations differ.
    curves=widgets['transitions']['curves']
    transitions=dict(curves={},layouts={})
    for name,base,events in [('left',218,('711D1AEF','7DB06164')),('right',337,('711D1AEF','7DB06164')),
        ('left_enabled',218,('C1A03855','F8CBBF4C')),('right_enabled',337,('C1A03855','F8CBBF4C')),
        ('marker',358,('6DA9A122','CDFAB424')),('background',0,('96A85647','D578562B'))]:
        seq=dict(events={},initial_values=[])
        for event in events:
            group=next(e for e in graph['animation_groups'] if e['node_base']==base and e['name_hash']==event
                and (base or any(n['node']==5020 for n in e['nodes'])))
            tracks=[]
            for n in group['nodes']:
                if not base and n['node']!=5020:continue
                for t in n['tracks']:
                    keys=[]
                    for k in t['keys']:
                        curve=k['reference']
                        transitions['curves'][curve]=curves[curve]
                        keys.append(dict(duration=k['time_word'],target=k['value']['value'],curve=curve))
                    # Parent 5020 has a zero-duration explicit reset, shared by both branches.
                    if not base:assert t['flags_raw']==2 and keys[0]==dict(duration=0,target=0,curve='80A9F491')
                    else:assert t['flags_raw']==0
                    tracks.append(dict(node=n['node'],property=t['property_key'],value_kind=t['keys'][0]['value']['kind'],flags=0,keys=keys))
                    if event==events[0]:
                        seq['initial_values'].append(dict(node=n['node'],property=t['property_key'],value=keys[-1 if base else 0]['target']))
            seq['events'][event]=tracks
        if not base:assert seq['events'][events[0]]==seq['events'][events[1]]
        transitions['layouts'][name]=seq
    result=dict(transitions=transitions,arrow='destiny2mod:native_character/80a9f4b0',source='80C0DA0E',graph_sha256=hashlib.sha256(graph_path.read_bytes()).hexdigest(),
        properties=props,textures=textures,font=font,
        grid_method='821AA0 -> 8237D0 -> 8232F0',
        columns=props['5099']['2565'],capacity=props['5099']['2568'],
        mc_adapter='MC journal entries use the current wide bounty branch; orthographic 1920x1080 presentation. No fabricated director camera or navigation.',
        unresolved=['director shell and camera projection','quest category selection and quest list','5041 tint mask and director entry branch'])
    (assets/'sanctuary/quest_journal.json').write_text(json.dumps(result,ensure_ascii=False,separators=(',',':')),encoding='utf-8')
    print('Prepared current journal bounty branch, three unmodified textures, source font and geometry')


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--research',type=Path,required=True);a=p.parse_args()
    prepare(a.research,Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod')
