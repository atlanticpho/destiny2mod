"""Prepare the verified rank-header bindings from the composed original CUI.

May run after prepare_vendor_widgets; never runs in the client render path.
"""
import argparse
import hashlib
import json
import struct
import sys
import shutil
from pathlib import Path
from PIL import ImageFont


def bind_hawthorne(root,result):
    # Current catalogue, not the empty scene-interaction vendor.
    source=root/'hawthorne-binding-20261212'
    raw=(source/'raw/80E05585.bin').read_bytes()
    def at(base,index,stride):
        assert index<struct.unpack_from('<I',raw,base)[0]
        return base+24+struct.unpack_from('<q',raw,base+8)[0]+index*stride
    def u32(offset):return struct.unpack_from('<I',raw,offset)[0]
    category=at(0x20,35,24)
    assert u32(category)==1098080168
    node=at(0x50,22,96)
    assert u32(node+4)==0xD255E388 and u32(node+72)==35
    sale=at(0x30,123,216)
    assert u32(sale+124)==35
    item=next(i for i in json.loads((source/'item-links.json').read_bytes().decode('utf-8-sig')) if i['index']==u32(sale+68))
    assert item['inventory_hash']==1076666644 and item['primary']=='80DE3EBC'
    container=(source/'astra/raw'/f"{item['container']}.bin").read_bytes()
    assert struct.unpack_from('<II',container,20)==(int(item['primary'],16),0xFFFFFFFF)
    bitmap=(source/'astra/raw'/f"{item['primary']}.bin").read_bytes()
    texture=f'{struct.unpack_from("<I",bitmap,144)[0]:08X}'
    assert texture=='80DE3EBA'
    header=result['headers']['hawthorne']
    assert header['source_catalog_vendor']==3347378076
    header.update(reward_inventory_hash=item['inventory_hash'],reward_binding_status='current_native_selected_category',
        reward_source=dict(npc='hawthorne',vendor_tag='80E05585',sale=123,category=35,header_category_kind=7,
            inventory_index=item['index'],inventory_hash=item['inventory_hash'],strings=item['strings'],
            image_index=item['icon_index'],image=item['container'],bitmap=item['primary'],texture=texture,
            ui_binding='5960[36].11 -> 5854; 274[1024,26,0].2 -> 287.1540'),
        reward_sprite='native/item_'+item['primary'].lower())


def bind_rank_background(root, result, graph):
    """Resolve 5784 first-true colour selection. Only metadata is published."""
    sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'weapon_pipeline'))
    from hud_cui_node_tree import decode_node_tree
    tree=decode_node_tree((root/'native-ui-property-dependencies-20261209/raw/80C0E3C2.bin').read_bytes())
    assert tree['layout']=='80C0E3C1'
    parents={e['node']:e['parent'] for e in tree['edges']}
    assert [parents[n] for n in [5718,5719,5727,5728,5729,5730,5731,5732,5733,5904]]==[
        5717,5718,5719,5719,5728,5728,5719,5719,5719,5713]
    def links(n):
        return [(c['target']['path'],c['target']['port'],c['source']['node'],c['source']['path'],c['source']['port'])
                for c in graph['connections'] if c['target']['node']==n]
    assert links(5727)==[([],524,5784,[],4)]
    assert links(5784)==[([2],0,5848,[],514),([2],1,5971,[1536,0],7),
                         ([65538],0,5839,[1536,0],11),([65538],1,5839,[1536,0],7)]
    raw=root/'selected-child-visuals-20261209/raw'
    def assigned(n,port):
        return next(a['value'] for a in graph['assignments'] if a['node']==n and a['port']==port)
    assert assigned(5845,1024)['tag']=='80C128F7' and assigned(5846,515)['hash']=='F4411400'
    table=(raw/'80C128F7.bin').read_bytes()
    def u(offset):return struct.unpack_from('<I',table,offset)[0]
    def start(offset):return offset+24+struct.unpack_from('<q',table,offset+8)[0]
    field=next(u(pos) for i in range(u(40)) if u((pos:=start(40)+24*i)+16)==0xF4411400)
    special=[]
    for i in range(u(56)):
        col=start(56)+112*i+64
        special.append(next(u(pos+16) for j in range(u(col)) if u(pos:=start(col)+8+32*j)==field))
    assert special==[0x26245628,0x8B7450EC,0x7F5B2238]
    for n,tag in [(5727,'80A9F497'),(5729,'80A9FB1C'),(5731,'80A9FB1C'),(5732,'80A9F497')]:
        assert assigned(n,1536)['tag']==tag
    assert assigned(5730,520)['tag']=='80A9F636'
    assert struct.unpack_from('<I',(raw/'80A9FB1C.bin').read_bytes(),144)[0]==0x80A9FB1A
    for h in result['headers'].values():
        if 'source_progression' not in h:continue
        # 5846 column match -> 5848 would require 5971 instead of the faction image.
        assert h['source_progression'] not in special
        image=h['backplate_source']
        data=(root/'vendor-faction-images-20261209/raw'/(image['image']+'.bin')).read_bytes()
        # 10EEA00 -> 22E4918 + 40*field. 10EF0B0 reads +93 written
        # at DF228B after testing the selected image, 10EC690 -> DF2020
        # returns colour 0 at +50 populated by DF22E0.
        assert struct.unpack_from('<I',data,20)[0]==int(image['container'],16)!=0xffffffff
        colour=[max(0,c)**0.45454543828964233 for c in struct.unpack_from('<3f',data,48)]
        assert colour==h['tint'][:3]
        h['background_source']=dict(selector=5784,source=5839,bitmap=image['container'],colour_port=7,valid_port=11)
    result['rank_background']=dict(table='80C128F7',column='F4411400',special=special,
        tint=5727,separator=5732,dots='80A9FB1C',texture='80A9FB1A',mask='80A9F636')


def prepare(root, assets):
    output = assets / 'sanctuary/native_widgets.json'
    result = json.loads(output.read_bytes())
    graph = json.loads((root / 'native-dispatch/composed-selected-child-80C0E3C1.json').read_bytes())
    used = set(range(5717, 5733)) | set(range(5759, 5764)) | set(range(5773, 5811)) | set(range(5850, 5895))
    for a in graph['assignments']:
        if a['node'] not in used:
            continue
        value = a['value']
        if value['kind'] in ('float', 'float4', 'boolean', 'integer32'):
            key = '/'.join(map(str, [*a['path'], a['port']]))
            result['properties'].setdefault(str(a['node']), {}).setdefault(key, value.get('value', value.get('raw_u32')))
    transitions = result['transitions']
    prior = json.loads((assets / 'native_skills/subclass_transitions.json').read_bytes())
    events = {}
    initial = {}
    for event in graph['animation_groups']:
        if event['source_layout'] != '80C0E3C1' or event['name_hash'] not in ('08CE970D', 'BC4A30B4'):
            continue
        tracks = []
        for node in event['nodes']:
            for track in node['tracks']:
                assert track['flags_raw'] == 0
                keys = []
                for key in track['keys']:
                    curve = key['reference']
                    transitions['curves'][curve] = prior['curves'][curve]
                    keys.append(dict(duration=key['time_word'], target=key['value']['value'], curve=curve))
                prop = track['property_key']
                initial[(node['node'], prop)] = result['properties'][str(node['node'])]['521']
                tracks.append(dict(node=node['node'], property=prop, value_kind='float', flags=0, keys=keys))
        events[event['name_hash']] = tracks
    transitions['layouts']['rank_height'] = dict(events=events, initial_values=[dict(node=n, property=p, value=v) for (n,p),v in initial.items()])
    count_events={};count_initial={}
    for event in graph['animation_groups']:
        if event['source_layout']!='80C0E3C1' or event['name_hash'] not in ('5D3A9A34','07AAEE60'):continue
        tracks=[]
        for node in event['nodes']:
            for track in node['tracks']:
                assert track['flags_raw']==0
                keys=[]
                for key in track['keys']:
                    curve=key['reference'];transitions['curves'][curve]=prior['curves'][curve]
                    keys.append(dict(duration=key['time_word'],target=key['value']['value'],curve=curve))
                prop=track['property_key'];count_initial[(node['node'],prop)]=0 if prop=='00000000E8D34C93' else 1.5
                tracks.append(dict(node=node['node'],property=prop,value_kind='float',flags=0,keys=keys))
        count_events[event['name_hash']]=tracks
    transitions['layouts']['reward_count']=dict(events=count_events,initial_values=[dict(node=n,property=p,value=v) for (n,p),v in count_initial.items()])
    # The entry event overwrites authored opacity/height. Preserve its source
    # tracks instead of treating editor defaults as the final visible values.
    entry_nodes={5718,5728,5731,5759,5764,5773,5774,5775,5776,5777,5791,5793,5795,5799,5839,5840,5850}
    entry=next(e for e in graph['animation_groups'] if e['source_layout']=='80C0E3C1' and e['name_hash']=='1A9CD12E')
    entry_tracks=[];entry_initial=[]
    for node in entry['nodes']:
        if node['node'] not in entry_nodes:continue
        for track in node['tracks']:
            assert track['flags_raw']==0
            keys=[]
            for key in track['keys']:
                curve=key['reference'];transitions['curves'][curve]=prior['curves'][curve]
                keys.append(dict(duration=key['time_word'],target=key['value']['value'],curve=curve))
            assert keys[0]['duration']==0
            entry_initial.append(dict(node=node['node'],property=track['property_key'],value=keys[0]['target']))
            entry_tracks.append(dict(node=node['node'],property=track['property_key'],value_kind='float',flags=0,keys=keys))
    transitions['layouts']['rank_entry']=dict(events={'1A9CD12E':entry_tracks},initial_values=entry_initial)

    # Both styles resolve to the SAME original Chinese family pointer. Reuse
    # that verified family, retaining each style's own source spacing/size.
    raw = (root / 'vendor-font-current-20261209/raw/80A02005.bin').read_bytes()
    assert hashlib.sha256(raw).hexdigest() == 'de6c9bdd46ec9c27f6da9b5f8a7ee5a5bfc761ac5d0c888cf701c7923107cda9'
    family = json.loads((assets / 'font/native_vendor_6dfe676d_18.json').read_bytes())
    for node, key, offset in [(5806, 'DCE0E62D', 26064), (5809, '6DFE676D', 26320), (5889,'6DFE676D',26320)]:
        assert struct.unpack_from('<I', raw, offset)[0] == int(key,16)
        assert offset + 8 + struct.unpack_from('<q', raw, offset+8)[0] == 24392
        size = result['properties'][str(node)]['1056']
        name = f'native_vendor_{key.lower()}_{size}'
        font = json.loads(json.dumps(family))
        for provider in font['providers']:
            provider['size'] = size
        (assets / 'font' / f'{name}.json').write_text(json.dumps(font,separators=(',',':')),encoding='utf-8')
        face = font['providers'][0]['file'].split(':')[1]
        metric = ImageFont.truetype(str(assets/'font'/face), size=size)
        spacing = round(struct.unpack_from('<f',raw,offset+0x74)[0])
        result['fonts'][str(node)] = dict(font='destiny2mod:'+name,key=key,size=size,line_advance=metric.font.height+spacing,source_record_offset=offset)

    api = root / 'vendor-api-20261210'
    vendors = json.loads((api/'zh-chs-DestinyVendorDefinition.json').read_bytes())
    factions = json.loads((api/'zh-chs-DestinyFactionDefinition.json').read_bytes())
    progressions = json.loads((api/'zh-chs-DestinyProgressionDefinition.json').read_bytes())
    for npc, header in result['headers'].items():
        if npc=='saladin':continue  # Current record has no faction binding; do not restore an archived one.
        if 'source_catalog_vendor' not in header:
            continue
        vendor = vendors[str(header['source_catalog_vendor'])]
        faction = factions[str(vendor['factionHash'])]
        progression = progressions[str(faction['progressionHash'])]
        header['title'] = faction['displayProperties']['name']
        header['description'] = faction['displayProperties'].get('description','')
        header['rank_names'] = [v.get('stepName','') for v in progression['steps']]
        header['source_faction'] = vendor['factionHash']
        header['source_progression'] = faction['progressionHash']
    # Historical Manifest images are research evidence, not evidence of the
    # currently selected Iron Banner page. Also undo a previous generated
    # override when this supplemental preparation is run independently.
    result['headers']['saladin']=dict(backplate=None,ranks=[],source_catalog_vendor=895295461,
        source_absence='Current vendor has faction index -1; Iron Banner page binding remains unresolved. Archived art is not substituted.')
    result['headers']['shaxx']['description']=factions['697030790']['displayProperties']['description']
    # 5854 consumes 5960[36].11, not DestinyFactionDefinition.rewardItemHash.
    # Keep the missing binding explicit until its current native item view is
    # resolved. Do not turn a genuine inventory image into a guessed header.
    for header in result['headers'].values():
        header.pop('reward_source',None)
        header.pop('reward_sprite',None)
        header.pop('reward_inventory_hash',None)
        header['reward_binding_status']='unresolved: 113FB40 -> 11574F0 -> 1158760 -> 11577E0; selected-view +108'
    # Current installed vendor category -> sale -> inventory strings +78 ->
    # image map +928. This is the actual 274[1024,26,0].2 -> 287.1540 path,
    # independently of the historical faction rewardItemHash.
    from prepare_vendor_rewards import prepare_current_rewards
    for binding in prepare_current_rewards(root, assets):
        if binding.get('header_category_kind') != 7:
            continue
        header = result['headers'][binding['npc']]
        header['reward_sprite'] = binding['sprite']
        header['reward_inventory_hash'] = binding['inventory_hash']
        header['reward_binding_status'] = 'current_native_selected_category'
        header['reward_source'] = binding
    bind_hawthorne(root,result)
    bind_rank_background(root,result,graph)
    result['rank_height_proof'] = dict(provider='5960 E95C1279EB6CD34A', getter='113FB40 -> 115A160 -> object+F8 bit0', writer='113FBA0: kind7..9 clears bit0; regular selection sets bit0', selector='5720 FA8240 selects first true pair', height='5722.521 -> 5720.4 -> 5719.1537 -> 5717.1537', events=['08CE970D','BC4A30B4'], mc_adapter='task detail maps to regular selection; catalogue maps to reputation selection; no native inventory service is emulated')
    # 5777's image container 80A9F625 resolves to transparent 80A9F523;
    # 80A9F497 resolves to opaque white 80A9F496. 585C30 emits eight
    # perimeter quads through 585A30: vertical, corner, horizontal, ...
    src=root/'selected-child-visuals-20261209/textures/80A9F523.png'
    shutil.copyfile(src,assets/'textures/gui/sprites/sanctuary/native/rank_frame_vertical.png')
    shutil.copyfile(root/'selected-child-visuals-20261209/textures/80A9F5FA.png',assets/'textures/gui/sprites/sanctuary/native/rank_left_gradient.png')
    for name, texture in [('rank_left_quadrant','80C2483B'),('rank_reward_quadrant','80C245A4')]:
        shutil.copyfile(root/'selected-child-visuals-20261209/textures'/f'{texture}.png',assets/'textures/gui/sprites/sanctuary/native'/f'{name}.png')
    result['rank_frame_proof']=dict(type='D6AF778D87CC706A',factory='19CBB20',vtable='22E6020',render_slot='F8',render='585C30 -> 585A30',vertical='80A9F625 -> 80A9F523',horizontal='80A9F497 -> 80A9F496',corner='80A9F497 -> 80A9F496',texture_sha256=hashlib.sha256(src.read_bytes()).hexdigest())
    output.write_text(json.dumps(result,ensure_ascii=False,separators=(',',':')),encoding='utf-8')
    print('Prepared original header height tracks, text styles and faction metadata')


if __name__ == '__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('--research',required=True,type=Path)
    args=parser.parse_args()
    prepare(args.research,Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod')
