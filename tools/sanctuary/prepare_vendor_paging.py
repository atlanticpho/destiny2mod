"""Publish the current CUI pager's artwork, parameters and state tracks.

Original bytes stay in research. No icons or transition values are authored here.
"""
import hashlib
import json
import shutil
import struct
import sys
from pathlib import Path


def prepare(root, assets):
    target=assets/'sanctuary/native_widgets.json'
    result=json.loads(target.read_bytes())
    graph=json.loads((root/'native-dispatch/composed-selected-child-80C0E3C1.json').read_bytes())
    used=set(range(872,924))|{447,451,464,466,5913,5932,5935,5936}
    for a in graph['assignments']:
        if a['node'] not in used:continue
        v=a['value']
        if v['kind'] not in ('float','float4','boolean','integer32'):continue
        key='/'.join(map(str,[*a['path'],a['port']]))
        result['properties'].setdefault(str(a['node']),{}).setdefault(key,v.get('value',v.get('raw_u32')))
    prior=json.loads((assets/'native_skills/subclass_transitions.json').read_bytes())
    transitions=result['transitions']
    # Separate instances own enabled, hover and selected state. Colours are
    # retained as vectors, including the original disabled alpha 50/255.
    for name,base,event_names in [
        ('pager_hover',871,('711D1AEF','7DB06164')),
        ('pager_enabled',871,('C1A03855','F8CBBF4C')),
        ('pager_selected',909,('6DA9A122','CDFAB424')),
        ('pager_entry',0,('47CE2674','91F37225')),
        ('pager_turn',465,('1E148200','7669B0D3','05C7EC00','1FE86B5F'))]:
        events={};initial={}
        for e in graph['animation_groups']:
            if e['node_base']!=base or e['name_hash'] not in event_names:continue
            tracks=[]
            for node in e['nodes']:
                if name=='pager_entry' and node['node']!=5932:continue
                for t in node['tracks']:
                    assert t['flags_raw']==0
                    keys=[]
                    for k in t['keys']:
                        curve=k['reference']
                        if curve not in transitions['curves']:
                            if curve in prior['curves']:
                                transitions['curves'][curve]=prior['curves'][curve]
                            else:
                                sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'weapon_pipeline'))
                                from hud_transition import decode_scalar_curve
                                raw_curve=(root/'vendor-pager-curves-20261210/raw'/f'{curve}.bin').read_bytes()
                                transitions['curves'][curve]=decode_scalar_curve(raw_curve,8,'latest',input_name='segment_fraction')
                        keys.append(dict(duration=k['time_word'],target=k['value']['value'],curve=curve))
                    kind=t['keys'][0]['value']['kind']
                    tracks.append(dict(node=node['node'],property=t['property_key'],value_kind=kind,flags=0,keys=keys))
                    # Initial state is the source inactive event's terminal
                    # value. No synthetic intro animation is inserted.
                    if e['name_hash']==event_names[0]:
                        initial[(node['node'],t['property_key'])]=keys[0]['target'] if name=='pager_turn' else keys[-1]['target']
            events[e['name_hash']]=tracks
        # Hover-only pulse slots do not occur in the inactive event; take the
        # authored value (zero opacity / zero X) from the same source node.
        for tracks in events.values():
            for t in tracks:
                pair=t['node'],t['property']
                if pair not in initial:
                    prop={'00000000E8D34C93':'517','00000000A50BCB42':'518'}[t['property']]
                    initial[pair]=result['properties'][str(t['node'])].get(prop,0)
        transitions['layouts'][name]=dict(events=events,initial_values=[dict(node=n,property=p,value=v) for (n,p),v in initial.items()])
    src=root/'selected-child-visuals-20261209/textures/80C24531.png'
    shutil.copyfile(src,assets/'textures/gui/sprites/sanctuary/native/page_arrow.png')
    # The three source table rows use the field keys declared by 80803C82.
    # Resolve relative arrays; do not take a coincidentally nearby integer as
    # a pagination threshold. Port 2560+n addresses declaration n.
    raw=(root/'selected-child-page-20261209/raw/80A9F800.bin').read_bytes()
    resource=next(v for v in graph['inline_resources'] if v['source_layout']=='80A9F800' and v['node_base']==409 and v['index']==10)
    start=resource['payload_offset']
    def array(at,stride):
        count=struct.unpack_from('<I',raw,at)[0]
        offset=struct.unpack_from('<q',raw,at+8)[0]
        header=at+8+offset
        assert struct.unpack_from('<I',raw,header)[0]==count
        return [header+16+i*stride for i in range(count)]
    fields=array(start,24);rows=array(start+16,112)
    assert len(fields)==len(rows)==3
    field_keys=[struct.unpack_from('<I',raw,f)[0] for f in fields]
    configurations=[]
    for row in rows:
        values={struct.unpack_from('<I',raw,v+8)[0]:struct.unpack_from('<i',raw,v+24)[0] for v in array(row,32)}
        assert set(values)==set(field_keys)
        configurations.append([values[key] for key in field_keys])
    result['paging']=dict(configurations=configurations,
        source_layout='80A9F800',source_sha256=hashlib.sha256(raw).hexdigest(),
        arrow=dict(container='80A9F615',texture='80C24531',sha256=hashlib.sha256(src.read_bytes()).hexdigest()),
        count='827C60: ceil(collection_count / object+154), at least one; 4EC3A0 -> object+150',
        index='4EF740 -> object+14C; 827C60 decrements/increments after source transition completion',
        image_flip='F77B00 -> object+C0 bit16; F784C0 -> F787E0 swaps U at F78A43',
        home_configuration='464 chooses row0 when 5715 is true; row2 for the headerless MC catalogue without service selection',
        mc_adapter='MC task categories supply the category collection and its item counts; the source thresholds and first-true selector are retained')
    target.write_text(json.dumps(result,ensure_ascii=False,separators=(',',':')),encoding='utf-8')
    print('Prepared native pager:',configurations)
