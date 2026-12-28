"""Resolve Ikora preview data from the current CUI and linked subvendors.
Run after prepare_ikora_navigation. No imagery is extracted from recordings.
"""
import argparse
import json
import hashlib
import struct
import sys
from pathlib import Path

sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'weapon_pipeline'))
from hud_cui_links import decode_layout
from hud_cui_node_tree import decode_node_tree


def prepare(root,assets,nav=None):
    folder=root/'learning-preview-20261212/raw'
    def raw(tag):return (folder/(tag+'.bin')).read_bytes()
    def read(p):return json.loads(p.read_bytes())
    def properties(q):
        result={}
        for a in q['assignments']:
            v=a['value']
            key='/'.join(map(str,[*a['path'],a['port']]))
            value=v.get('value',v.get('raw_u32',v.get('hash',v.get('tag'))))
            if value is not None:result.setdefault(a['node'],{}).setdefault(key,value)
        return result
    tree=decode_node_tree(raw('80C0E4AA'))
    assert tree['layout']=='80C0E4A9'
    parents={e['node']:e['parent'] for e in tree['edges']}
    assert [parents[k] for k in (4196,4197,4217,4221,4222,4223,4224,4226,4231)]==[4195,4196,4197,4196,4221,4195,39,4225,4226]
    layout=decode_layout(raw(tree['layout']))
    props=properties(layout)
    for tag in ('80A9F235','80A9FA95','80C14206'):
        assert properties(decode_layout(raw(tag)))==props
    links={(c['source']['node'],tuple(c['source']['path']),c['source']['port'],c['target']['node'],c['target']['port']) for c in layout['connections']}
    assert {(4198,(1024,26,0),2,4217,1540),(4236,(7,),0,4219,1031),(4236,(7,),1,4222,1031),
            (4144,(),32,4224,2569),(4225,(2053,),2,4231,2569)}<=links
    imports={i['node_base']:i['layout'] for i in layout['imports']}
    assert imports[14]=='80A9F5F9' and imports[39]=='80A9F7F2' and imports[473]=='80A9F799'
    bg=properties(decode_layout(raw(imports[14])))
    assert bg[18]['1536']==bg[19]['1536']=='80A9F5F8' and bg[19]['1539']
    assert struct.unpack_from('<I',raw('80A9F5F8'),144)[0]==0x80C2452E
    texture=assets/'textures/gui/sprites/native_character/80c2452e.png'
    assert hashlib.sha256(texture.read_bytes()).hexdigest()==read(assets/'native_skills/character_scene/backdrop.json')['provenance']['background']['file_sha256']
    widgets=read(assets/'sanctuary/native_widgets.json')
    assert props[4219]['1035']==widgets['fonts']['5699']['key']
    family=read(assets/'font/native_vendor_c2f66bbd_16.json')
    size=props[4219]['1056']
    for provider in family['providers']:
        provider['size']=size
        # Minecraft FontTexture uses a 256x256 glyph sheet.
        provider['oversample']=min(provider['oversample'],256//size)
    font='native_vendor_c2f66bbd_'+str(size)
    (assets/'font'/(font+'.json')).write_text(json.dumps(family,separators=(',',':')),encoding='utf-8')
    assert props[4222]['1035']==widgets['fonts']['870']['key']
    navfile=assets/'sanctuary/ikora_navigation.json'
    if nav is None:nav=read(navfile)
    vendors=read(root/'vendor-api-20261210/zh-chs-DestinyVendorDefinition.json')
    def header(item):
        v=vendors[str(item['vendor'])]
        d=v['displayProperties']
        item.update(title=d['name'],description=d['description'],labels=[c['displayProperties']['name'] for c in v['displayCategories']])
        return v
    ids=set()
    for b in nav['branches']:
        v=header(b)
        for c in b['categories']:
            row=next(x for x in v['itemList'] if x['itemHash']==c['item'])
            assert row['displayCategoryIndex']==c['group']
            sub=header(c)
            c['sales']=list(dict.fromkeys(x['itemHash'] for x in sub['itemList']))
            ids.update(c['sales'])
    assert ids==set(map(int,read(assets/'sanctuary/learning_item_images.json')['items']))
    master=vendors[str(nav['root_vendor'])]
    groups={s['displayCategoryIndex'] for s in master['itemList'] if s['itemHash'] in {b['item'] for b in nav['branches']}}
    assert len(groups)==1
    nav['root_label']=master['displayCategories'][groups.pop()]['displayProperties']['name']
    def px(n,key):return round(props[n][key]*1080)
    nav['preview']=dict(layout=tree['layout'],tree='80C0E4AA',source_sha256=hashlib.sha256(raw(tree['layout'])).hexdigest(),
        background='destiny2mod:native_character/80c2452e',background_rect=[round(bg[16][k]*1080) for k in ('518','519')]+[round(bg[18][k]*1080) for k in ('520','521')],
        x=px(4195,'518'),y=px(4195,'519'),width=px(4223,'1536'),height=px(4195,'1537'),columns=props[4231]['2565'],
        header=px(4197,'1537'),gap=px(4196,'529/2/3'),title_gap=px(4217,'529/2/2'),title_top=px(4218,'529/2/1'),
        title_size=size,title_font='destiny2mod:'+font,description_height=px(4222,'521'),description_width=px(4222,'520'),
        description_alpha=props[4222]['517'],group_gap=px(4226,'1543'))
    navfile.write_text(json.dumps(nav,ensure_ascii=False,separators=(',',':')),encoding='utf-8')
    print('Verified',len(nav['branches']),'branches and',len(ids),'current lessons',nav['preview'])


if __name__=='__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('--research',type=Path,required=True)
    prepare(parser.parse_args().research,Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod')
