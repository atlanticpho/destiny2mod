"""Publish used original CUI widget data and textures, without drawing substitutes."""
import argparse, hashlib, json, shutil, sys, struct
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'weapon_pipeline'))
from hud_transition import decode_scalar_curve

def main():
    parser=argparse.ArgumentParser();parser.add_argument('--research',type=Path,required=True)
    parser.add_argument('--font-styles',type=Path,required=True)
    args=parser.parse_args();root=args.research
    assets=Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod'
    graph=json.loads((root/'native-dispatch/composed-selected-child-80C0E3C1.json').read_text())
    # Preserve original property paths, including vertical/horizontal alignment.
    used=set(range(4,31))|{99,101,102,107,108,121,136,5683,5688,5695,5697,5698,5699,5703,5704,5706,5710,5711,5712,5717,5719,5733,5747,5764,5766,5775,5776,5833,5839,5840,5904,5905,5913,1346,1364}
    used|={538,539,851,853,855,856,858,864,870,5713,5923,1329,1338}|set(range(1346,1394))
    used|={5685,5689,762,767,5754,5755,5756,5757,5758}
    props={str(n):{} for n in used}
    for a in graph['assignments']:
        if a['node'] not in used:continue
        v=a['value'];key='/'.join(map(str,[*a['path'],a['port']]))
        if v['kind'] in ['float','float4','boolean','integer32']:
            # Composition lists parent overrides before imported defaults.
            props[str(a['node'])].setdefault(key,v.get('value',v.get('raw_u32')))
    # Exact current Chinese style table, including source family and line metric.
    from PIL import ImageFont
    styles=json.loads(args.font_styles.read_bytes())['variants'][0]
    raw=(root/'vendor-font-current-20261209/raw/80A02005.bin').read_bytes()
    assert hashlib.sha256(raw).hexdigest()==styles['sha256']
    records={e['key']:e for e in next(c for c in styles['contexts'] if c['header_offset']==648)['entries']}
    faces={'NotoSansSC-Regular.otf':'inspect_sc.ttf','NotoSansSC-Medium.otf':'native_sc_medium.ttf','NotoSansSC-Bold.otf':'native_sc_bold.ttf',
           'Destiny_Symbols_Common.otf':'native_symbols_common.ttf','Destiny_Symbols_PC.otf':'native_symbols_pc.ttf',
           'HaasGrotText55Roman.otf':'inspect_roman.ttf','HaasGrotText65Medium.otf':'native_text_medium.ttf',
           'HaasGrotDisp75Bold.otf':'inspect_bold.ttf','HaasGrotText56Italic.otf':'native_text_italic.ttf'}
    fonts={}
    for a in graph['assignments']:
        n=str(a['node'])
        if a['node'] not in used or a['port']!=1035 or a['value']['kind']!='name_hash' or n in fonts:continue
        key=a['value']['hash'];record=records[key];size=props[n].get('1056',record['value']['size'])
        if not size:size=record['value']['size']
        files=[faces[f] for f in record['value']['faces'][:4]]
        for f in files:assert (assets/'font'/f).exists(),f
        name='native_vendor_'+key.lower()+'_'+str(int(size))
        definition=dict(providers=[dict(type='ttf',file='destiny2mod:'+f,shift=[0,0],size=size,oversample=4) for f in files])
        (assets/'font'/f'{name}.json').write_text(json.dumps(definition,separators=(',',':')),encoding='utf-8')
        metric=ImageFont.truetype(str(assets/'font'/files[0]),size=int(size))
        spacing=round(struct.unpack_from('<f',raw,record['offset']+0x74)[0])+props[n].get('1057',0)
        fonts[n]=dict(font='destiny2mod:'+name,key=key,size=size,line_advance=metric.font.height+spacing,source_record_offset=record['offset'])
    prior=json.loads((assets/'native_skills/subclass_transitions.json').read_text())
    events={};initial={};curves={}
    for event in graph['animation_groups']:
        if event['source_layout']!='80C0E927' or event['name_hash'] not in ['2F87E7DD','8D4646A2']:continue
        tracks=[]
        for node in event['nodes']:
            for track in node['tracks']:
                assert track['flags_raw']==0
                prop=track['property_key'];port={'00000000E8D34C93':'517','00000000A50BCB42':'518'}[prop]
                initial[(node['node'],prop)]=props[str(node['node'])].get(port,1 if port=='517' else 0)
                keys=[]
                for k in track['keys']:
                    curve=k['reference']
                    if curve not in curves:
                        if curve in prior['curves']:curves[curve]=prior['curves'][curve]
                        else:
                            raw=(root/'vendor-backdrop-curves-20261209/raw'/f'{curve}.bin').read_bytes()
                            curves[curve]=decode_scalar_curve(raw,8,'latest',input_name='segment_fraction')
                    keys.append(dict(duration=k['time_word'],target=k['value']['value'],curve=curve))
                tracks.append(dict(node=node['node'],property=prop,value_kind='float',flags=0,keys=keys))
        events[event['name_hash']]=tracks
    transitions=dict(curves=curves,layouts={'backdrop':dict(events=events,initial_values=[dict(node=n,property=p,value=v) for (n,p),v in initial.items()])})
    # Original rank ornament entry, without inventing a rotation/loop owner.
    ornament=[];ornament_initial=[]
    entry=next(e for e in graph['animation_groups'] if e['source_layout']=='80C0E3C1' and e['name_hash']=='1A9CD12E')
    for node in entry['nodes']:
        if node['node'] not in (5755,5757):continue
        for track in node['tracks']:
            assert track['flags_raw']==0
            keys=[]
            for key in track['keys']:
                curve=key['reference']
                if curve not in curves:curves[curve]=prior['curves'][curve]
                keys.append(dict(duration=key['time_word'],target=key['value']['value'],curve=curve))
            prop=track['property_key']
            ornament.append(dict(node=node['node'],property=prop,value_kind='float',flags=0,keys=keys))
            ornament_initial.append(dict(node=node['node'],property=prop,value=0 if prop=='00000000E8D34C93' else 1))
    transitions['layouts']['rank_ornament']=dict(events={'1A9CD12E':ornament},initial_values=ornament_initial)
    textures={'white':'80A9F496','card_frame':'80A9F555','complete':'80A9F580','lock':'80A9F4FC','separator':'80A9F4A6'}
    receipts=[];target=assets/'textures/gui/sprites/sanctuary/native';target.mkdir(parents=True,exist_ok=True)
    for name,tag in textures.items():
        src=root/'selected-child-visuals-20261209/textures'/f'{tag}.png'
        shutil.copyfile(src,target/f'{name}.png')
        receipts.append(dict(name=name,tag=tag,sha256=hashlib.sha256(src.read_bytes()).hexdigest()))
    for name,tag in [('rank_ring_outer','80C24837'),('rank_ring_inner','80C24839')]:
        src=root/'selected-child-visuals-20261209/textures'/f'{tag}.png'
        shutil.copyfile(src,target/f'{name}.png')
        receipts.append(dict(name=name,tag=tag,sha256=hashlib.sha256(src.read_bytes()).hexdigest()))
    # The current catalogue records use display type 1, unlike their scene
    # actor records (type 0). Native expression 32 selects the current rank
    # image for types 1/2. 1544 is bitmap frame, not resource image variant:
    # 10EE280 -> scalar 13 -> 10F32F5 -> 19B2F50 selects pixel-table frame 1.
    resolved={v['hash64']:v['target'] for v in json.loads((root/'vendor-progression-resolved-20261209/resolved64.json').read_bytes())}
    pixel_rows=json.loads((root/'vendor-progression-containers-20261209/textures.json').read_bytes())
    rank_rows=json.loads((root/'vendor-progression-20261209/progression-images.json').read_bytes())
    headers={}
    for row in json.loads((root/'vendor-investment-20261209/vendor-records.json').read_bytes()):
        npc=row['npc'];header=dict(backplate=None,ranks=[],source_scene_vendor=row['vendor_hash'])
        if npc!='saladin':
            faction_resolved=json.loads((root/'vendor-faction-images-20261209/resolved64.json').read_bytes())
            image=next(v['target'] for v in faction_resolved if v['hash64']==row['faction_image_hash64'])
            raw=(root/'vendor-faction-images-20261209/raw'/f'{image}.bin').read_bytes()
            container=f'{struct.unpack_from("<I",raw,20)[0]:08X}'
            sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'weapon_pipeline'))
            from hud_program_links import image_texture_references
            tex=image_texture_references((root/'vendor-faction-images-20261209/raw'/f'{container}.bin').read_bytes())[0]['tag']
            name=f'header_{npc}_backplate';src=root/'vendor-faction-images-20261209/textures'/f'{tex}.png'
            shutil.copyfile(src,target/f'{name}.png');header['backplate']=name
            header['tint']=[max(0,c)**0.45454543828964233 for c in struct.unpack_from('<3f',raw,48)]+[1]
            header['backplate_source']=dict(image=image,container=container,frame=0,texture=tex)
        for rank in [v for v in rank_rows if v['npc']==npc]:
            image=resolved[rank['hash64']];raw=(root/'vendor-progression-resolved-20261209/raw'/f'{image}.bin').read_bytes()
            container=f'{struct.unpack_from("<I",raw,20)[0]:08X}'
            pixels=[p for p in pixel_rows if p['container']==container]
            assert len(pixels)==2
            tex=pixels[1]['tag'];name=f'header_{npc}_rank_{rank["rank"]}'
            shutil.copyfile(root/'vendor-progression-textures-20261209/textures'/f'{tex}.png',target/f'{name}.png')
            header['ranks'].append(name)
        headers[npc]=header
    headers['saladin']['source_absence']='Vendor 895295461 has faction index -1; no faction/rank image. Do not substitute its inventory reward icon.'
    headers['shaxx']['source_catalog_vendor']=3603221665
    for npc,h in [('zavala',69482069),('banshee44',672118013),('hawthorne',3347378076),('drifter',248695599)]:headers[npc]['source_catalog_vendor']=h
    result=dict(source_layout='80C0E3C1',source_component='80C0E927',source_sha256=hashlib.sha256((root/'native-dispatch/composed-selected-child-80C0E3C1.json').read_bytes()).hexdigest(),
        properties=props,transitions=transitions,textures=receipts,fonts=fonts,
        headers=headers,
        catalogue_proof=dict(measure='821AA0 -> vtable+128 = 8237D0',arrange='8237D0 -> 8232F0',columns='port 2565 -> 83FCB0 -> object+24C',wrap_mode='port 2561 -> 829F70 -> object+248',direction='port 2562 -> 829E70 -> object+249',cross_direction='port 2563 -> 829F30 -> object+24A'),
        scope='Original backdrop, header and nested category/item measurements. MC supplies task groups and populated currency slot; conditional native services remain separate.')
    (assets/'sanctuary/native_widgets.json').write_text(json.dumps(result,ensure_ascii=False,separators=(',',':')),encoding='utf-8')
    from prepare_vendor_header import prepare
    prepare(root,assets)
    from prepare_vendor_paging import prepare as prepare_paging
    prepare_paging(root,assets)
    from prepare_vendor_wallet import prepare as prepare_wallet
    prepare_wallet(root,assets)
    from prepare_vendor_footer import prepare as prepare_footer
    prepare_footer(root,assets)
    print('Published original backdrop tracks, widget properties and',len(textures),'used textures')

if __name__=='__main__':main()
