"""Prepare the current vendor's parent-footer row and original localized labels."""
import argparse
import hashlib
import json
import struct
from pathlib import Path


def prepare(root, assets):
    graph = json.loads((root/'native-dispatch/composed-80C0E3CE.json').read_bytes())
    child = json.loads((root/'native-dispatch/composed-selected-child-80C0E3C1.json').read_bytes())
    raw = (root/'native-ui-selected-imports/raw/80A9F9E1.bin').read_bytes()
    page = next(a['value']['hash'] for a in child['assignments'] if a['node']==0 and a['port']==1024)
    resource = next(v for v in graph['inline_resources'] if v['source_layout']=='80A9F9E1' and v['index']==8)
    def array(at, stride):
        count, relative = struct.unpack_from('<I4xq', raw, at)
        header = at+8+relative
        assert struct.unpack_from('<I', raw, header)[0] == count
        return [header+16+i*stride for i in range(count)]
    fields = array(resource['payload_offset'],24)
    keys = {2560+i:struct.unpack_from('<I',raw,f)[0] for i,f in enumerate(fields)}
    matches=[]
    for index,row in enumerate(array(resource['payload_offset']+16,112)):
        values={struct.unpack_from('<I',raw,v+8)[0]:struct.unpack_from('<I',raw,v+24)[0]
                for offset in (0,64) for v in array(row+offset,32)}
        if values[keys[2583]]==int(page,16):matches.append((index,values))
    assert len(matches)==1
    index,values=matches[0]
    assert values[keys[2575]]==values[keys[2576]]==values[keys[2566]]==1
    used={145,162,164,165,166,167,169,302,377,386,389}
    properties={str(n):{} for n in used}
    for a in graph['assignments']:
        if a['node'] not in used:continue
        v=a['value']
        if v['kind'] not in ('float','float4','integer32','boolean'):continue
        properties[str(a['node'])].setdefault('/'.join(map(str,[*a['path'],a['port']])),v.get('value',v.get('raw_u32')))
    widgets=json.loads((assets/'sanctuary/native_widgets.json').read_bytes())
    transitions=dict(curves={},layouts={})
    for name,layout,names,nodes in [
        ('footer','80A9F919',('06F613E0','29CB104B'),{164,165,167}),
        ('parent','80A9F9E1',('5590E1A5','6D22622C'),{377})]:
        events={};initial={}
        for e in graph['animation_groups']:
            if e['source_layout']!=layout or e['name_hash'] not in names:continue
            tracks=[]
            for n in e['nodes']:
                if n['node'] not in nodes:continue
                for t in n['tracks']:
                    assert t['flags_raw']==0
                    prop=t['property_key'];port={'00000000E8D34C93':'517','00000000B82EAC56':'519'}[prop]
                    initial[(n['node'],prop)]=properties[str(n['node'])][port]
                    keys_out=[]
                    for k in t['keys']:
                        curve=k['reference'];transitions['curves'][curve]=widgets['transitions']['curves'][curve]
                        keys_out.append(dict(duration=k['time_word'],target=k['value']['value'],curve=curve))
                    tracks.append(dict(node=n['node'],property=prop,value_kind='float',flags=0,keys=keys_out))
            events[e['name_hash']]=tracks
        transitions['layouts'][name]=dict(events=events,initial_values=[dict(node=n,property=p,value=v) for (n,p),v in initial.items()])
    localized=json.loads((root/'vendor-current-rewards-20261210/footer-localized-strings.json').read_text(encoding='utf-8-sig'))
    labels={}
    for name,key in [('dismiss','ED69E274'),('character','D5E74B4C')]:
        rows=[v for v in localized if v['hash']==key and v['locale_index']==9]
        assert len(rows)==1
        labels[name]=rows[0]
    result=dict(properties=properties,transitions=transitions,labels=labels,font=widgets['fonts']['1329'],
        source_layout='80A9F9E1',source_sha256=hashlib.sha256(raw).hexdigest(),
        page_key=page,table_row=index,selected_values={str(p):values[k] for p,k in keys.items()},
        selector='128.518 -> 29AD70 reads +D4/+D0, written by 2A2360 at 2A250C/2A2515; 423 lookup column 82509184',
        activation='2575 -> 163.1546 selects 06F613E0; 2576 -> 389.513; 2566 -> 389.1546',
        mc_adapter='Viewport is the host viewport. Dismiss closes the vendor; Open Character uses the existing ArmorInput binding and ArmorOverviewScreen. PC key glyphs come from the existing native symbol font.')
    (assets/'sanctuary/native_footer.json').write_text(json.dumps(result,ensure_ascii=False,separators=(',',':')),encoding='utf-8')
    print('Prepared current vendor footer row',index,'for',page)


if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--research',type=Path,required=True);a=parser.parse_args()
    prepare(a.research,Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod')
