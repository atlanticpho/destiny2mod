"""Publish the current vendor Build tooltip branch, never the subclass popup.

80A9F583.537 -> 3BFD3F80 -> 80A9F799 -> main stack 80A9F72A.
The numbered properties below are from that main stack, not its comparison copy.
"""
import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path
from PIL import ImageFont


def prepare(root, assets, styles_path):
    graph_path = root / 'native-dispatch/composed-selected-child-80C0E3C1.json'
    graph = json.loads(graph_path.read_bytes())
    used = {3390, 3404, 3406, 3529, 3530, 3534, 3535, 3536, 3540,
            3728, 3729, 3730, 3727, 3734, 3735, 3736, 4271, 4272, 4273, 4274,
            4275, 4284, 4286, 4287, 4291, 4295, 4298, 4726, 4729, 4730, 4731, 4732, 4733, 4734, 4740, 4741, 4743}
    props = {str(n): {} for n in used}
    sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'weapon_pipeline'))
    from hud_cui_node_tree import decode_node_tree
    tree=decode_node_tree((root/'native-ui-property-dependencies-20261209/raw/80C0E3C2.bin').read_bytes())
    parents={e['node']:e['parent'] for e in tree['edges']}
    assert [parents[n] for n in [4730,4731,4732,4733]]==[4729,4730,4731,4731]
    font_keys = {}
    for a in graph['assignments']:
        n = str(a['node'])
        if a['node'] not in used:
            continue
        v = a['value']
        if a['port'] == 1035 and v['kind'] == 'name_hash':
            font_keys.setdefault(n, v['hash'])
        if v['kind'] in ('float', 'float4', 'boolean', 'integer32'):
            props[n].setdefault('/'.join(map(str, [*a['path'], a['port']])),
                                v.get('value', v.get('raw_u32')))
    # Context 27 is written from TooltipStyle.Build by 65E790/66E380.
    # Main stack 3472/3473 selects the Build header; its default override is false.
    raw = (root / 'selected-child-page-20261209/raw/80A9F534.bin').read_bytes()
    resource = next(r for r in graph['inline_resources']
                    if r['source_layout'] == '80A9F534' and r['index'] == 0)
    def array(at, stride):
        count, rel = struct.unpack_from('<I4xq', raw, at)
        start = at + 8 + rel + 16
        return [start + i * stride for i in range(count)]
    fields = array(resource['payload_offset'] + 40, 48)
    boolean_rows = array(resource['payload_offset'] + 72, 32)
    booleans = {struct.unpack_from('<Q', raw, p + 8)[0]: bool(raw[p + 24]) for p in boolean_rows}
    override_key = struct.unpack_from('<Q', raw, fields[4])[0]
    assert booleans[override_key] is False
    # Build header has no element trait glyph for any of the published leaves.
    requests = json.loads((root/'vendor-current-rewards-20261210/learning-leaf-requests.json').read_bytes())
    leaves = json.loads((root/'current-learning-ui-20261210/current-learning-icons.json').read_text(encoding='utf-8-sig'))
    assert len(leaves) == len(requests) == 198
    trait_raw=(root/'current-learning-ui-20261210/traits/raw/80DDF866.bin').read_bytes()
    count,rel=struct.unpack_from('<I4xq',trait_raw,8)
    trait_start=16+rel+16
    trait_ids={struct.unpack_from('<I',trait_raw,trait_start+8*i)[0]:i for i in range(count)}
    queried={trait_ids[h] for h in (0x1CC51A62,0xC02AB94A,0xE3B388C9)}
    assert queried=={59,60,61}
    # The vendor and subclass consume the same localized item fields and
    # perk list. Only the vendor stack owns these rows and font overrides.
    links = {(c['source']['node'],tuple(c['source']['path']),c['source']['port'],
              c['target']['node'],c['target']['port']) for c in graph['connections']}
    assert {(3740,(2053,26,0),1,3730,1031), (3740,(2053,26,2),42,3736,1031),
            (3386,(2053,26),10,4276,2569), (4277,(2053,2),1,4291,1031),
            (4277,(2053,2),2,4286,1540), (4888,(),514,4291,513)} <= links
    tips = {r['inventory_hash']: r for r in json.loads((assets/'native_skills/skill_tooltips.json').read_bytes())['entries']}
    hide_icon = {c['converter']['constant'] for c in graph['connections'] if c['target']['node']==4301}
    counts = dict(description=0,flavor=0,perk=0)
    for leaf in leaves:
        item=(root/'current-learning-ui-20261210/raw'/f"{leaf['item']}.bin").read_bytes()
        strings=(root/'current-learning-ui-20261210/raw'/f"{leaf['strings']}.bin").read_bytes()
        assert struct.unpack_from('<I',strings,0xd0)[0]==0xC3C96257
        tip=tips[leaf['inventory_hash']]
        assert tip['sections']
        for section in tip['sections']:
            kind=section['kind']
            counts[kind]+=1
            if kind=='perk':
                assert section['source_hash'] not in hide_icon and section.get('icon_sprite')
            else:
                # StringIndexReference stores its hash in the second DWORD.
                field={'description':0x94,'flavor':0xa4}[kind]
                assert struct.unpack_from('<I',strings,field+4)[0]==section['source_hash']
        count,rel=struct.unpack_from('<I4xq',item,0xd8)
        traits=set(struct.unpack_from('<'+'h'*count,item,0xf0+rel))
        assert not traits.intersection(queried),leaf['inventory_hash']
    styles = json.loads(styles_path.read_bytes())['variants'][0]
    font_raw = (root/'vendor-font-current-20261209/raw/80A02005.bin').read_bytes()
    assert hashlib.sha256(font_raw).hexdigest() == styles['sha256']
    records = {e['key']: e for e in next(c for c in styles['contexts'] if c['header_offset'] == 648)['entries']}
    faces = {'NotoSansSC-Regular.otf':'inspect_sc.ttf', 'NotoSansSC-Medium.otf':'native_sc_medium.ttf',
             'NotoSansSC-Bold.otf':'native_sc_bold.ttf', 'Destiny_Symbols_Common.otf':'native_symbols_common.ttf',
             'Destiny_Symbols_PC.otf':'native_symbols_pc.ttf', 'HaasGrotText55Roman.otf':'inspect_roman.ttf',
             'HaasGrotText65Medium.otf':'native_text_medium.ttf', 'HaasGrotDisp75Bold.otf':'inspect_bold.ttf',
             'HaasGrotText56Italic.otf':'native_text_italic.ttf'}
    fonts = {}
    for n, key in font_keys.items():
        record = records[key]; size = props[n].get('1056', record['value']['size']) or record['value']['size']
        files = [faces[f] for f in record['value']['faces'][:4]]
        name = f'native_vendor_{key.lower()}_{int(size)}'
        providers = [dict(type='ttf', file='destiny2mod:'+f, shift=[0,0], size=size, oversample=4) for f in files]
        (assets/'font'/f'{name}.json').write_text(json.dumps(dict(providers=providers), separators=(',',':')))
        metric = ImageFont.truetype(str(assets/'font'/files[0]), size=int(size))
        spacing = round(struct.unpack_from('<f', font_raw, record['offset']+0x74)[0])+props[n].get('1057',0)
        fonts[n] = dict(font='destiny2mod:'+name, size=size, line_advance=metric.font.height+spacing)
    parent = json.loads((root/'native-dispatch/composed-80C0E3CE.json').read_bytes())
    def value(node, port, path=(), default=0):
        return next((a['value'].get('value',a['value'].get('raw_u32')) for a in parent['assignments']
                     if a['node']==node and a['port']==port and a['path']==list(path)), default)
    settings = (root/'current-learning-ui-20261210/settings/raw/80A9F934.bin').read_bytes()
    global_values = struct.unpack_from('<12f', settings, 0x3d0)
    placement = dict(reference_width=1920, reference_height=1080,
                     cursor_width=value(359,520)*1080, cursor_height=value(359,521)*1080,
                     cursor_round=True, margins=[value(413,i,(529,2))*1080 for i in range(4)],
                     margin_round=True, threshold=list(global_values[:2]), hysteresis=list(global_values[2:4]),
                     reverse=[True,True], vertical_fit=True, cursor_anchor_flag=True,
                     padding=list(global_values[8:10]), acceleration=global_values[4], maximum_speed=global_values[5])
    assert placement['padding'] == [0,0]
    result = dict(source_layout='80A9F799', main_stack=3386,
                  graph_sha256=hashlib.sha256(graph_path.read_bytes()).hexdigest(), properties=props, fonts=fonts,
                  placement=placement, build_body_rgba=next(a['value']['value'] for a in graph['assignments']
                      if a['node']==3727 and a['port']==515),
                  proof=dict(section_counts=counts, flavor='65F86B -> 65F88A -> common+108 -> 2BC380 -> 3740[2053,26,2].42 -> 3736',
                      perks='3386[2053,26].10 -> 4276; 4277[2053,2].1/.2 -> 4291/4286',
                      header_override=False, override_field=f'{override_key:016X}',
                      learning_items_verified=len(leaves), element_trait_ordinals=sorted(queried), element_traits_present=False,
                      context_category='65E790 ->66E380; 2B1F70 ->2D3730 ->2B7DB0 ->2B1A60',
                      current_position='DA0B10 ->DA5CF0 selects settings; DA8E50 ->DA4EC0 ->DA3FE0',
                      current_position_replay='current-vendor-tooltip-position-replay-20261210.json',
                      ctor='195FD00 +4F0=00010101', settings_sha256=hashlib.sha256(settings).hexdigest(),
                      boundary='MC supplies text measurement and purchase prices; no subclass-popup colours or artwork.'))
    (assets/'sanctuary/vendor_learning_tooltip.json').write_text(json.dumps(result,ensure_ascii=False,separators=(',',':')),encoding='utf-8')
    print('Published current vendor Build tooltip definition and',len(fonts),'font bindings')


if __name__ == '__main__':
    p=argparse.ArgumentParser();p.add_argument('--research',type=Path,required=True)
    p.add_argument('--assets',type=Path,required=True);p.add_argument('--font-styles',type=Path,required=True)
    a=p.parse_args();prepare(a.research,a.assets,a.font_styles)
