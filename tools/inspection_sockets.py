from pathlib import Path
import json,hashlib,sys

def read(p):
    return json.loads(p.read_text('utf-8-sig'))

def generate(repo,controls,export,slots,armor,armor_icons,secondary_icons,hud):
    meta=repo/'src/main/resources/assets/destiny2mod/native_skills/character_scene/inspection_layout.json'
    layout=read(meta)
    layers={}
    delivery=slots.parent/'remaining-missing-assets-20261214'
    manifest=read(delivery/'ui-delivery.json')
    effects=slots.parent/'combat-flair-icons-20261214'
    assert read(effects/'resource-version.json')['version']==manifest['version']
    textures={r['tag']:(key,root,r) for key,root in [('delivery',delivery),('effects',effects)]
              for r in read(root/'texture-locations.json')}
    ornament_items={r['inventory_hash']:r for r in read(delivery/'inventory-bindings.json')}
    models={r['tag']:r for r in read(delivery/'model-locations.json')}
    assert read(delivery/'validation.json')['source_version']['version']==manifest['version']
    def bind(key,root,path,source):
        layers[key]=dict(root=root,file=path.relative_to(dict(controls=controls,plugs=export,slots=slots,armor=armor_icons,secondary=secondary_icons,hud=hud,delivery=delivery,effects=effects)[root]).as_posix(),
                         sha256=hashlib.sha256(path.read_bytes()).hexdigest(),source=source)
    # Import a bitmap only through the widget that reads it. Offsets are
    # local to each layout; imported and root node numbers are not interchangeable.
    def widget(tag):
        return read(controls/'widgets/layouts'/((tag if len(tag)==8 else '80A9'+tag)+'.json'))
    def prop(tag,node,port):
        value,=[a['value'] for a in widget(tag)['assignments']
                if (a['node'],a['port'])==(node,port) and not a['path']]
        return value
    def dimension(tag,node,port=520):
        return round(1080*prop(tag,node,port)['value'])
    def collection(tag,node,roles):
        bitmap=prop(tag,node,1536)['tag']
        raw=(controls/'raw'/(bitmap+'.bin')).read_bytes()
        count=int.from_bytes(raw[128:132],'little')
        assert count==len(roles),(bitmap,count)
        for i,role in enumerate(roles):
            if not role: continue
            offset=144+4*i
            texture=int.from_bytes(raw[offset:offset+4],'little')
            bind(role,'controls',controls/'textures'/f'{texture:08X}.png',
                 f'80A9{tag}:{node}/{bitmap}+0x{offset:x}')
    for tag,owner,image in [('F66D',1,11),('F68E',44,50)]:
        ports={(c['source']['port'],c['target']['port']) for c in widget(tag)['connections']
               if c['source']['node']==owner and c['target']['node']==image}
        assert {(0,7),(512,8),(1,9),(2,11)} <= ports
    layout.update(socket=dimension('F68E',51,1536),ring=dimension('F66D',8),fillSize=dimension('F66F',23),
                  focus=dimension('F66D',15),glyph=dimension('F66D',12,1536),
                  labelIcon=dimension('F6BE',4),ammoWidth=dimension('F6BE',18),ammoHeight=dimension('F6BE',18,521))
    for role,node in [('fill',7),('rim',8),('focus',15)]:
        collection('F66D',node,[role])
    collection('F66F',44,['divider'])
    collection('F6BE',4,[None,'solar','arc','void',None,'stasis','strand'])
    collection('F6BE',18,['primary','special','heavy'])
    overview=widget('FE33')
    edges={(i['source']['node'],i['source']['port'],i['target']['node'],i['target']['port'])
           for i in overview['connections']}
    assert {(6289,0,6290,513),(6289,2,6290,1540),(6290,513,6291,513)} <= edges
    collection('FE33',6291,['overview_slot'])
    # FE34 is the parenting tree for the FE33 mod customizer. The imported
    # F5A2 page is centered within 6175. Its three children inherit this origin.
    tree=read(controls/'widgets/trees/80A9FE34.json')
    assert tree['layout']=='80A9FE33'
    parent={edge['node']:edge['parent'] for edge in tree['edges']}
    assert [parent[x] for x in (6176,3,2,1,6175,6173)]==[3,2,1,6175,6173,0]
    assert widget('FE33')['imports'][0]['layout']=='80A9F5A2'
    def axis(offset,length):
        page=prop('FE33',6175,offset)['value']
        page+=(prop('FE33',6175,length)['value']-prop('F5A2',1,length)['value'])/2
        return page+prop('FE33',6176,offset)['value']
    cx,cy=axis(518,1536),axis(519,1537)
    rings=[]
    for edge in tree['edges']:
        if edge['parent']!=6176:continue
        layer=edge['node']
        node,=[k for k,v in parent.items() if v==layer]
        role='overview_'+str(node)
        collection('FE33',node,[role])
        size=dimension('FE33',node)
        assert size==dimension('FE33',node,521)
        rings.append(dict(sprite='layer/'+role,x=round(cx*1080)+dimension('FE33',node,518),
            y=round(cy*1080)+dimension('FE33',node,519),size=size,alpha=prop('FE33',layer,517)['value']))
    assert len(rings)==3
    layout['overviewBackdrop']=rings
    # FE33 imports the gear row list at +638. 108 supplies the list index,
    # 123 queries 167's first column, and 120 consumes the image collection.
    import struct
    src='80C0E327'
    rows=widget(src)
    assert any(i['layout']==src and i['node_base']==638 for i in widget('FE33')['imports'])
    assert prop(src,123,514)['node']==167
    def wire(t,node,port):
        link,=[c for c in t['connections'] if c['target']['node']==node and c['target']['port']==port]
        return link
    assert wire(rows,120,1536)['source']['node']==123 and wire(rows,123,513)['source']['node']==108
    raw=(hud/'ui_graph/raw'/(src+'.bin')).read_bytes()
    assert hashlib.sha256(raw).hexdigest()==rows['source_sha256']
    table=rows['inline_resources'][prop(src,167,514)['index']]
    assert table['schema']=='80803C7F'
    start=table['payload_offset']
    def word(buf,i):return struct.unpack_from('<I',buf,i)[0]
    assert word(raw,start)==1 and word(raw,start+16)==6
    records=start+24+word(raw,start+24)+16
    parts=[]
    for i in range(6):
        row=records+i*112
        field=row+88
        cell=field+word(raw,field)+16
        assert word(raw,cell-8)==0x8080AF08
        bitmap='%08X'%word(raw,cell+24)
        if i==0:
            assert bitmap=='FFFFFFFF'
            continue
        tex=(hud/'ui_graph/raw'/(bitmap+'.bin')).read_bytes()
        assert word(tex,128)==1
        name='overview_part_'+str(i)
        parts.append('layer/'+name)
        bind(name,'hud',hud/'textures'/('%08X.png'%word(tex,144)),f'{src}:167/{i}->123->120/{bitmap}')
    def margin(tag,node,port):
        a,=[a for a in widget(tag)['assignments'] if a['node']==node and a['port']==port and a['path']==[529,2]]
        return round(a['value']['value']*1080)
    assert all(prop(src,n,1536)['tag']==prop('F693',309,1536)['tag'] for n in (122,130,166))
    budget_bg=prop(src,144,1536)['tag']
    budget_tex=(controls/'raw'/(budget_bg+'.bin')).read_bytes()
    assert word(budget_tex,128)==1 and wire(rows,145,1030)['source']['node']==150
    bind('rail_budget','controls',controls/'textures'/('%08X.png'%word(budget_tex,144)),f'{src}:143/144/{budget_bg}')
    layout['rail']=dict(budgetWidth=dimension(src,143,1536),budgetHeight=dimension(src,143,1537),
         budgetRight=margin(src,143,2),budgetBottom=margin(src,143,3),textRight=margin(src,145,2),
         budgetAlpha=prop(src,144,517)['value'],focusFill=prop(src,135,517)['value'],icons=parts,left=margin(src,118,0),side=dimension(src,120),
         iconRight=margin(src,119,2),armX=margin(src,122,0),armY=margin(src,122,1),
         joint=margin(src,128,0),spine=margin(src,166,0),stroke=dimension(src,166),
         alpha=prop(src,166,517)['value'],lead=dimension(src,116,521),pitch=dimension(src,117,521),
         home=dimension('FE33',799))
    # F534: tier provider 124 selects both the header material and pips.
    card=widget('F534')
    assert wire(card,83,514)['converter']['constant']==5 and wire(card,82,1536)['source']['node']==83
    assert wire(card,135,1536)['source']['node']==125
    def pick(node,port,role):
        tag=prop('F534',node,port)['tag']
        group=(controls/'raw'/(tag+'.bin')).read_bytes()
        assert word(group,128)==1
        bind(role,'controls',controls/'textures'/('%08X.png'%word(group,144)),f'80A9F534:{node}.{port}/{tag}')
        return 'layer/'+role
    tint={tuple(a['path']):a['value']['value']for a in card['assignments'] if a['node']==126 and a['value']['kind']=='float4'}
    layout['tierStyle']=dict(four=pick(83,516,'tier_four'),five=pick(83,515,'tier_five'),
        pip=pick(125,516,'tier_low'),highPip=pick(125,515,'tier_high'),
        normal=tint[()],legend=tint[(65538,)],gold=tint[(2,)],size=dimension('F534',135),
        inset=dimension('F534',115,8),step=dimension('F534',134,521),right=margin('F534',131,2),top=margin('F534',133,1))

    # DC78F0 reads global settings 3D0..3E4 for fields without a page override.
    # The skill tree's 1583 and 1584 do not apply to these two screen roots.
    common=read(meta.parent.parent/'skill_tooltip_layout.json')['placement']
    settings=layout['popupSettings']['fields']
    for screen,field in [('80A9FE33','overviewPopup'),('80A9FE36','characterPopup'),('80C0E4B1','detailPopup')]:
        root=read(controls/'widgets/layouts'/(screen+'.json'))
        ports={p['port']:p['value']['value'] for p in root['assignments']
               if not p['path'] and p['node']==0 and 1577<=p['port']<=1585 and 'value' in p['value']}
        layout[field]=dict(referenceWidth=common['reference_width'],referenceHeight=common['reference_height'],
            cursorWidth=common['cursor_width'],cursorHeight=common['cursor_height'],cursorRound=common['cursor_round'],
            marginsRound=common['margin_round'],**dict(zip(('left','top','right','bottom'),common['margins'])),
            thresholdX=ports.get(1582,settings[0]),thresholdY=ports.get(1583,settings[1]),
            hysteresisX=ports.get(1584,settings[2]),reverseX=ports.get(1577,True),reverseY=ports.get(1578,True),
            verticalFit=ports.get(1579,True),cursorAnchor=common['cursor_anchor_flag'],
            paddingX=common['padding'][0],paddingY=common['padding'][1],acceleration=settings[4],maximumSpeed=settings[5])
    layout.update(overviewSize=dimension('FE33',6291),overviewAlpha=prop('FE33',6291,517)['value'],
                  overviewPitch=dimension('FE33',6284),columnPitch=dimension('F693',318),
                  overviewWidth=dimension('FE33',809,1536))
    # F693 289→294/295 is the energy layout formula. 311 uses the
    # same image for edge and corner, 309 supplies the occupied fill.
    energy=widget('F693')
    def expr(node):
        tree=energy['inline_resources'][prop('F693',node,523)['index']]['expression']
        def unwrap(t):
            if t['op']=='input':return t['index']
            return (t['op'],*(unwrap(arg) for arg in t['args']))
        return unwrap(tree)
    step=('divide',('add',0,2),1)
    assert expr(294)==step and expr(295)==('subtract',step,2)
    edge=prop('F693',309,1536)['tag']
    assert all(prop('F693',311,port)['tag']==edge for port in (1024,1025,1026))
    collection('F693',309,['energy'])
    layout['budget']=dict(width=dimension('F693',289,1536),height=dimension('F693',289,1537),
        gap=dimension('F693',296,8),stroke=dimension('F693',311,1027),
        color=prop('F693',311,524)['value'],slotsY=dimension('F693',316,519),
        counts=[prop('F693',291,p)['raw_u32'] for p in (516,515)])
    # Inventory card F72A imports F716 at node 922. Its image has a
    # different bitmap from the 96-unit inspection row.
    assert any(i['node_base']==922 and i['layout']=='80A9F716' for i in widget('F72A')['imports'])
    collection('F716',75,['card_rim'])
    collection('F716',76,['card_fill'])
    layout['cardCell']=dict(step=dimension('F716',73,1536),height=dimension('F716',73,1537),
        diameter=dimension('F716',76),glyph=dimension('F716',78),
        color=prop('F716',76,524)['value'],fillAlpha=prop('F716',76,517)['value'],
        rimAlpha=prop('F716',75,517)['value'],offAlpha=prop('F716',74,516)['value'],
        ammoOffset=dimension('F6BE',19,518))
    # Shared armor selector F693 node 344 is overridden by its overview host.
    assert any(i['layout']=='80A9F693' and i['node_base']==949 for i in overview['imports'])
    assert prop('FE33',1293,514)['value'] is True
    collection('F693',330,['choice_grid'])
    assert prop('F693',325,1024)['tag']==prop('F693',309,1536)['tag']
    costEdges={(c['source']['node'],c['source']['port'],c['target']['node'],c['target']['port'])
               for c in widget('F68E')['connections']}
    assert {(50,34,88,513),(50,7,92,0),(92,1,89,513),(89,520,90,1030)} <= costEdges
    assert prop('F68E',90,1035)['hash']==read(meta.with_name('information.json'))['stats']['value']['style']
    # FE33 imports F693 at 949. 343 and 344 supply the two grid axes,
    # not the number of currently populated slots.
    host=widget('FE33')
    assert any(i['layout']=='80A9F693' and i['node_base']==949 for i in host['imports'])
    rows=next(c for c in host['connections'] if c['target']['node']==1292 and c['target']['port']==514)
    assert (rows['source']['node'],rows['source']['path'],rows['source']['port'])==(6214,[1024,26,2],19)
    assert rows['converter']['operation']=='eq'
    assert set(read(armor.with_name('armor-types.json')).values())=={rows['converter']['constant']}
    for node in (345,350,351):
        expr=energy['inline_resources'][prop('F693',node,523)['index']]['expression']
        assert expr['op']=='multiply'
    layout['grid']=dict(rows=prop('FE33',1292,516)['raw_u32'],columns=prop('FE33',1293,515)['raw_u32'],tile=dimension('F693',338),
        alpha=prop('F693',330,517)['value'],focusSize=dimension('F693',325),
        stroke=dimension('F693',325,1027),costRight=dimension('F68E',90),
        costTop=dimension('F68E',90,519))
    bitmap='80A9F611'
    tag=int.from_bytes((controls/'raw'/(bitmap+'.bin')).read_bytes()[144:148],'little')
    bind('customize','controls',controls/'textures'/f'{tag:08X}.png',f'80A9FE36/80A9FE35/80A9F612:1930/{bitmap}+0x90')
    if armor:
        records=read(armor)
        secondary=armor.with_name('secondary-bindings.json')
        records.extend(read(secondary))
        index={str(x['inventory_hash']):x['texture'].lower() for x in records}
        assert len(index)==len(records) and all(x['width']==x['height']==96 for x in records)
        layout['armorIcons']=index
        # Category 590099826 is distinct from 1926152773 (appearance)
        # and 2518356196 (legacy intrinsic). Preserve duplicate socket IDs.
        definitions=read(meta.with_name('item_tooltips.json'))['items']
        inventory=read(armor.with_name('armor-set-slots.json'))
        assert {k for k in definitions if k.startswith('armor/')}==set(inventory)
        profiles={}
        for key,r in inventory.items():
            assert r['hash']==definitions[key]['inventory_hash']
            socket_ids=r['groups'].get('590099826',[])
            assert all(str(i) in index for i in socket_ids)
            profiles[key]=dict(sockets=socket_ids,traits=r['groups'].get('2518356196',[]))
        layout['armorProfiles']=profiles
        states=read(armor.with_name('armor-plug-states.json'))
        stat_names={'2996146975':'WEAPONS','392767087':'HEALTH','1943323491':'CLASS',
                    '1735777505':'GRENADE','144602215':'SUPER','4244567218':'MELEE'}
        tuning={}
        for state in states:
            if state['position']!=11:continue
            stats=state['stats']
            if not stats:
                assert state['name']=='Balanced Tuning'
                key='balance'
            else:
                target,=[stat_names[k] for k,x in stats.items() if x==5]
                donor,=[stat_names[k] for k,x in stats.items() if x==-5]
                key=donor+'>'+target
            assert key not in tuning
            tuning[key]=state['hash']
        assert len(tuning)==31
        layout['tuningIcons']=tuning
        # Masterwork plug changes with tier & rank but the primary is identical.
        assert len({index[str(s['hash'])] for s in states if s['position']==5})==1
    bindings={x['inventory_hash']:x for x in read(export/'native-bindings.json')}
    detail={x['inventory_hash']:x for x in read(slots/'native-bindings.json')}
    labels={}
    visible={}
    for f in sorted((repo/'src/main/resources/data/destiny2_gunpack/weapon_perk_pools').glob('weapon_*.json')):
        entries=[]
        for slot in read(f).get('source_sockets',[]):
            if not slot['visible']:continue
            plug=next((p for p in slot['plugs'] if p['hash']==slot['initial']),None)
            if not plug:continue
            kind={'v400.weapon.mod_empty':'mod','v400.plugs.weapons.masterworks.trackers':'tracker',
                  'weapon_tiering.plugs.mods.enhancers':'enhancer'}.get(plug['category'])
            stat=None
            if plug['hash'] in detail:
                if plug['category'].startswith('v400.plugs.weapons.masterworks.stat.'):
                    kind='masterwork'
                    stat=plug['category'].split('.')[-1]
                    if stat=='damage':stat='impact'
                else:
                    kind='catalyst'
            if not kind:continue
            key=str(plug['hash'])
            entries.append(key)
            row=detail.get(plug['hash']) or bindings.get(plug['hash'])
            sprite=None
            if row:
                assert row['source_icon_url']==plug['icon']
                sprite=row['texture_tag'].lower()
                src='slots' if plug['hash'] in detail else 'plugs'
                bind(sprite,src,(slots if src=='slots' else export)/'native-mips'/Path(row['native_png']).name,row['primary_container'])
            labels[key]=dict(kind=kind,stat=stat,name=plug['name'],description=plug['description'],sprite=sprite,
                             english=row['native_en_name'] if row else None)
        if entries:visible['weapon/'+f.stem]=entries
    if armor:
        read_stats=read(armor.with_name("inventory-check.json"))
        # Bind project-supplied external sprites by container field, list and
        # texture index. Keep encoded image bytes outside the mod and the JAR.
        assert armor_icons.parent==secondary_icons.parent==slots.parent
        layout['adjacentPacks']={'armor':armor_icons.name,'secondary':secondary_icons.name,'delivery':delivery.name,'effects':effects.name}
        small={}
        overlays={}
        verified=set()
        for name,folder in [('armor',armor_icons),('secondary',secondary_icons)]:
            rows={x['inventory_hash']:x for x in read(folder/'native-bindings.json')}
            for b in read(folder/'icon-layer-bindings.json'):
                inv=b['inventory_hash']
                field=b['container_field_offset']
                key=str(inv)
                if b['texture_index']!=0:continue
                tag=b['texture_tag'].lower()
                assert rows[inv]['icon_container']==b['icon_container']
                if field==20 and b['list_index']==0:
                    assert index[key]==tag
                    verified.add(key)
                elif field==20 and b['list_index']==1 and b['role']=='IconPrimaryContainer':
                    if not read_stats[key][2].startswith('enhancements.v2_') or not read_stats[key][3]:continue
                    small[key]=tag
                elif field==36 and b['list_index']==0 and b['role']=='IconOverlayContainer':
                    overlays[key]=tag
                else: continue
                if tag in layers:continue
                png=Path(b['png'])
                root={folder:name,export:'plugs',slots:'slots'}[png.parents[1]]
                assert png.parent.name=='native-mips'
                assert png.name.startswith(tag.upper()+'_') and png.name.endswith('_m0.png')
                bind(tag,root,png,f"{b['icon_container']}+{field}/{b['layer_container']}[{b['list_index']}][0]")
        # 2600899007 reuses the existing original binding from the detail pack.
        for key in set(index)-verified:
            assert index[key] in layers, key
        layout['compactIcons']=small
        # Every matching masterwork rank variant has exactly the same overlay.
        ranks={}
        for s in states:
            if s['position']!=5:continue
            values=read_stats[str(s['hash'])][5]
            level=max((i['value'] for i in values if i['isConditionallyActive']),default=0)
            sprite=overlays.get(str(s['hash']))
            assert (sprite is None)==(level==0)
            if sprite:
                assert ranks.setdefault(str(level),sprite)==sprite
        assert len(ranks)==5
        layout['rankIcons']=ranks
        text_files=list(slots.parent.glob('*/localized-strings.json'))
        refs=read(armor.with_name('armor-text-index.json'))
        requested={(f[0],f[1]) for row in refs for role,f in row['fields'].items() if role!='type'}
        candidates=[]
        for file in text_files:
            lines=read(file)
            if isinstance(lines,list) and requested<=set((r['bank_index'],r['string_hash']) for r in lines):
                candidates.append(file)
        if len(candidates)!=1:raise ValueError(('armor text source',candidates))
        text_file=candidates[0]
        checked=read(text_file.with_name('checked-references.json'))
        valid={(int(r['inventory_hash']),r['field'],r['tag'],r['offset'],r['bank_index'],r['string_hash']) for r in checked}
        terms={}
        for line in (controls/'texts/all-native-texts.tsv').read_text('utf-8-sig').splitlines():
            cols=line.split('\t',7)
            if len(cols)!=8 or cols[6]!='resolved' or cols[2] not in ('en','zh-chs'):continue
            terms.setdefault((cols[0],cols[5]),{})[cols[2]]=cols[7]
        metadata={}
        tiers=read(armor.with_name('armor-tier.json'))
        for row in refs:
            key=row['inventory_hash']; record=dict(rarity=tiers[str(key)]-2)
            for role,(bank,h,offset) in row['fields'].items():
                if role=='type' and (key,role,row['itemstrings'],offset,bank,h) not in valid:
                    matches=[(tag,labels) for (tag,word),labels in terms.items() if word==h and
                             (bank!=4796 or tag=='80A68E72')]
                    assert len(matches)==1 and len(matches[0][1])==2,(bank,h,matches)
                    tag,locale=matches[0]
                    record[role]=dict(bank=tag,hash=h,en=locale['en'],zh=locale['zh-chs'])
                else:
                    assert (key,role,row['itemstrings'],offset,bank,h) in valid
                    record[role]=str(bank)+'/'+h
            metadata[str(key)]=record
        # Legacy and modern empty sockets share name and description references,
        # but their type labels point into different banks.
        for file in slots.parent.glob('*/texts/native-texts.json'):
            extra=read(file)
            for row in extra:
                key=str(row['inventory_hash'])
                if key not in index or row['status']!='resolved' or not row['text']:continue
                record=metadata.setdefault(key,dict(rarity=tiers[key]-2))
                ref=(row['bank_index'],row['string_hash'])
                if ref in requested:
                    record[row['field']]=str(ref[0])+'/'+ref[1]
                elif row['field']=='type':
                    tag=row['bank']
                    locale=terms[(tag,ref[1])]
                    record['type']=dict(bank=tag,hash=ref[1],en=locale['en'],zh=locale['zh-chs'])
        assert set(metadata)==set(index) and all('name' in row for row in metadata.values())
        # Keep the inventory association separate from the localized perk table.
        # The inventory index supplies the perk hash. Table 80AA2143 supplies the text.
        requested_perks={str(x['inventory_hash']):x['perks'] for x in read(armor.with_name('missing-mod-perk-strings.json'))}
        sources=[text_file]
        for path in slots.parent.glob('*/perk-texts.json'):
            entries=read(path)
            if not isinstance(entries,list):continue
            by_hash={row['perk_hash']:row for row in entries}
            if not all(len(ids)==1 and ids[0] in by_hash for ids in requested_perks.values()):continue
            for item,ids in requested_perks.items():
                row=by_hash[ids[0]]
                raw=bytes.fromhex(row['row_raw40_hex'])
                assert row['table_tag']=='80AA2143' and len(raw)==40 and int.from_bytes(raw[:4],'little')==ids[0]
                assert int.from_bytes(raw[16:20],'little')==row['bank_index']
                assert int.from_bytes(raw[20:24],'little')==int(row['string_hash'],16)
                assert {l['language'] for l in row['locales'] if l['status']=='resolved'}=={'en','zh-chs'}
                metadata[item]['description']=str(row['bank_index'])+'/'+row['string_hash']
                metadata[item]['perk']=ids[0]
            sources.append(path)
        assert len(sources)==2
        layout['armorText']=dict(sources=[dict(folder=p.parent.name,file=p.name,
            sha256=hashlib.sha256(p.read_bytes()).hexdigest()) for p in sources],items=metadata)
        # 185 + 36: the host overrides the generic "Energy" string.
        host=widget('F72A')
        assert any(i['layout']=='80A9F6BE' and i['node_base']==185 for i in host['imports'])
        assert prop('F6BE',36,1029)['hash']=='4D5E7105'
        keyword=prop('F72A',221,1029)['hash']
        source=controls.parent/'sanctuary-npc-page-assets-20261212/texts/all-native-texts.tsv'
        titles={}
        for line in source.read_text('utf-8-sig').splitlines():
            cols=line.split('\t',7)
            if len(cols)==8 and cols[5]==keyword and cols[6]=='resolved':
                assert cols[0]=='80A5E005'
                titles[cols[2]]=cols[7]
        assert prop('F6BE',35,1035)['hash']=='E9F7F169' and prop('F6BE',36,1035)['hash']=='6DFE676D'
        # F72A imports F715 at 888. The perk row, not the inventory
        # IconIndex, supplies the image. Spot-check both primary references.
        assert any(x['node_base']==888 and x['layout']=='80A9F715' for x in host['imports'])
        assert wire(widget('F715'),13,1540)['source']['node']==4
        variant=prop('F715',13,1543)['raw_u32']
        # 1972AF6..1972B97: no equipment data at item +18, ordinary
        # unset category becomes 6. F534 expression 2 selects node 15
        # for categories 4/6 without a forced title. Its no-element branch
        # uses 139.516 -> 138 -> 140, not the equipment rarity palette.
        header=widget('F534')
        expr=header['inline_resources'][2]['expression']
        assert expr['op']=='and' and expr['args'][1]['op']=='not'
        categories=[i['args'][1]['value'] for i in expr['args'][0]['args']]
        assert categories==[4,6]
        # The icon request can share a texture (including empty sockets).
        # Classify each inventory tag itself, never its image donor.
        inventories=[armor_icons,secondary_icons]
        inventories.extend(p.parent for p in slots.parent.glob('*/static-labels.json'))
        for binding in records:
            key=str(binding['inventory_hash'])
            payloads={file.read_bytes() for folder in inventories
                     if (file:=folder/'raw'/(binding['inventory_tag']+'.bin')).is_file()}
            assert len(payloads)==1,(key,'missing or conflicting inventory tag')
            raw=payloads.pop()
            assert len(raw)>=32 and int.from_bytes(raw[24:32],'little')==0,key
            metadata[key]['category']=6
        # 80C0E4B1/581 -> F72D/1216 -> F72C: socket widgets 50
        # and 97 name the same popup owner, which mounts F72A at 83.
        assert prop('F68E',50,537)['hash']==prop('F68E',97,537)['hash']==widget('F72C')['source_name_table'][0]['hash']
        assert any(i['node_base']==83 and i['layout']=='80A9F72A' for i in widget('F72C')['imports'])
        title=prop('F534',139,516)['value']
        assert title==prop('F534',140,524)['value']
        margin,=[a['value']['value'] for a in header['assignments']
                 if a['node']==145 and a['path']==[529,2] and a['port']==0]
        x=round(margin*1080)
        top=dimension('F534',145,519)
        layout['armorText']['socketHeader']=dict(categories=categories,header=title,
            alpha=prop('F534',140,517)['value'],width=dimension('F534',140),
            fill=dimension('F534',140,521),height=dimension('F534',141,1537),
            x=x,nameY=top+dimension('F534',146,519),nameWidth=dimension('F534',146),
            typeY=top+dimension('F534',147,519),typeWidth=dimension('F534',151),
            typeAlpha=prop('F534',151,517)['value'])
        refs=read(armor.with_name('perk-icon-links.json'))
        assert set(refs)==set(requested_perks)
        for key,ref in refs.items():
            r=by_hash[ref['perk']]
            assert metadata[key]['perk']==ref['perk']
            assert int.from_bytes(bytes.fromhex(r['row_raw40_hex'])[24:28],'little')==ref['index']
            assert ref['textures'][0].lower()==index[key] and ref['textures'][variant].lower()==small[key]
        layout['plugCost']=dict(perkX=dimension('F715',13,518),perkY=dimension('F715',13,519),
                                perkSize=dimension('F715',13),textX=dimension('F715',14,518),
                                textY=dimension('F715',14,519),textWidth=dimension('F715',15),
                                rowHeight=dimension('F715',11,1537),rowAlpha=prop('F715',2,517)['value'],
                                rankAlpha=prop('F4FE',14,517)['value'],actionAlpha=prop('F6A2',2,517)['value'],
                                en=titles['en'],zh=titles['zh-chs'],nameHash=keyword,
                                alpha=prop('F6BE',36,517)['value'],
                                amountX=dimension('F6BE',35,518),amountY=dimension('F6BE',35,519),
                                # The auto-width amount owns the first cell. The
                                # label follows its measured width + 529.2.x.
                                labelGap=round(1080*next(a['value']['value'] for a in widget('F6BE')['assignments']
                                    if a['node']==36 and a['path']==[529,2] and a['port']==0)),
                                height=dimension('F6BE',1,1537),
                                textColor=sum(round(255*c)<<s for c,s in zip(prop('F715',32,516)['value'],[16,8,0,24]))-(1<<32))
    assert prop('F66D',7,1536)['tag']==prop('F66D',16,1536)['tag']
    layout['perkStyle']=dict(color=prop('F66D',7,524)['value'],rim=prop('F66D',8,517)['value'],
                            overlay=dimension('F66D',16))
    curves=read(meta.parent.parent/'subclass_transitions.json')['curves']
    linear=read(controls/'widgets/curves/80A9F4A9.json')
    assert linear['expression']==dict(op='input',hash='source_fraction')
    curves['80A9F4A9']=dict(sha256=hashlib.sha256((controls/'raw/80A9F4A9.bin').read_bytes()).hexdigest(),
                            expression=dict(op='input',hash='segment_fraction'))
    motions={}
    refs=set()
    for role,src,node,on,off in [('rail','80C0E327',(108,119,122,130,134),'8803E48B','B1AC8748'),
                                ('grid','F693',326,'457440A3','061EE501'),
                                ('select','F693',325,'8803E48B','B1AC8748'),
                                ('perk','F66D',(13,15,16),'01E4E6D8','CAFCD803'),
                                ('equipped','F66D',7,'97480ACD','EA92557A'),
                                ('popup','F72A',1,'8803E48B','B1AC8748')]:
        events={}
        for group in widget(src)['animation_tracks']['groups']:
            name=group['name_hash']
            if name not in (on,off):continue
            for target in group['nodes']:
                if target['node'] not in (node if isinstance(node,tuple) else (node,)):continue
                for track in target['tracks']:
                    keys=[]
                    for key in track['keys']:
                        value=key['value']['value']
                        refs.add(key['reference'])
                        keys.append(dict(duration=key['time_word'],target=int(value) if isinstance(value,bool) else value,curve=key['reference']))
                    events.setdefault(name,[]).append(dict(node=target['node'],property=track['property_key'],
                        value_kind=track['keys'][0]['value']['kind'],flags=track['flags_raw'],keys=keys))
        assert set(events)=={on,off},(role,events)
        motions[role]=dict(source=src if len(src)==8 else '80A9'+src,active_event=on,inactive_event=off,events=events)
    layout['transitions']=dict(curves={k:curves[k] for k in sorted(refs)},layouts=motions)
    # The 80A9F534 type field is ItemStrings +140. The same hash
    # can mean a different type in another bank. Resolve by inventory id.
    if armor:
        types={}
        for entry in read(armor.with_name('tooltip-types.json')):
            assert entry['field']=='type' and entry['offset']==140
            if entry['status']=='absent':
                assert entry['bank_index']==65535 or entry['string_hash'] in ('00000000','FFFFFFFF')
                continue
            assert entry['status']=='resolved'
            local={i['language']:i['text'] for i in entry['locales']}
            types[str(entry['inventory'])]=dict(english=local['en'],chinese=local['zh-chs'])
        layout['weaponTypes']=types
        def supplied_primary(image):
            tag=image['texture_tag']
            if tag.lower() not in layers:
                root_key,root_path,src=textures[tag]
                assert (src['width'],src['height'])==(image['width'],image['height'])
                assert src['header_sha256']==image['header_sha256']
                level,=[r for r in src['levels'] if r['mip']==0]
                png=Path(level['file'])
                assert png.is_relative_to(root_path) and png.read_bytes()[16:24]==src['width'].to_bytes(4,'big')+src['height'].to_bytes(4,'big')
                bind(tag.lower(),root_key,png,f"{image['icon_container']}+20/{image['layer_container']}[{image['list_index']}][{image['texture_index']}]")
            return 'layer/'+tag.lower()

        # The cost is an investment stat, not the plate of the selected mod.
        # Join the source row, stat identity, native image collection and size.
        stats={s['id']:s for s in read(armor.with_name('stat-image-index.json'))}
        cost_rows={}
        for record in read(armor):
            key=str(record['inventory_hash'])
            cost=read_stats[key][3]
            if not cost:continue
            raw=(armor_icons/'raw'/(record['inventory_tag']+'.bin')).read_bytes()
            off=raw.index(bytes.fromhex('86738080'))+8
            stat=stats[int.from_bytes(raw[off:off+4],'little')]
            assert cost==int.from_bytes(raw[off+4:off+8],'little')
            assert any(s['statTypeHash']==int(stat['hash'],16) and s['value']==cost for s in read_stats[key][5])
            cost_rows[key]=stat['hash']
        stat_hash,=set(cost_rows.values())
        stat,=[s for s in stats.values() if s['hash']==stat_hash]
        selectors={ (edge['source']['node'],edge['source']['port'],edge['target']['node'],edge['target']['port'])
                    for edge in widget('F72A')['connections'] }
        assert {(1,7,1449,0),(1449,3,219,1540),(1449,4,211,1540)}<=selectors
        size=dimension('F6BE',34)
        assert size==dimension('F6BE',26)==dimension('F6BE',34,521)
        image,=[l for l in stat['layers'] if l['role']=='IconPrimaryContainer'
                and l['width']==l['height']==size and l['texture_index']==prop('F6BE',34,1544)['raw_u32']]
        layout['plugCost'].update(iconSize=size,texture=image['texture_tag'],stat=stat_hash,sprite=supplied_primary(image))
        # 80A9F72A:1.[2053,26,11] -> F6BE.15 (image), .16 (title).
        # Inventory strings name at +132 and icon index at +120 belong to
        # the same row. Reject the similarly named category table.
        family_labels={(x['bank_index'],x['string_hash']):{s['language']:s['text'] for s in x['locales']}
                for x in read(armor.with_name('archetype-label-refs.json'))}
        users={x['tag']:x for x in read(armor.with_name('archetype-label-users.json')) if x['offset']==132}
        side=dimension('F6BE',15)
        assert side==dimension('F6BE',15,521)
        families={}
        for item in read(armor.with_name('archetype-image-index.json')):
            if item['offset']!=132:continue
            fields=users[item['source']]['fields']
            assert item['index']==int(fields[5],16) and item['nameHash']==fields[8]
            name=family_labels[int(fields[7],16),fields[8]]
            image,=[l for l in item['layers'] if l['role']=='IconPrimaryContainer'
                    and l['list_index']==l['texture_index']==0 and l['width']==l['height']==side]
            tag=image['texture_tag']
            families[name['en'].lower()]=dict(name=dict(english=name['en'],chinese=name['zh-chs']),
                texture=tag,sprite=supplied_primary(image))
        assert len(families)==12
        layout['archetypes']=dict(side=side,captionX=dimension('F6BE',16,518),entries=families)
    # E4B1 imports F5FF at 89. Name 99 is the downward page selector.
    # Use only preset resources referenced by a visible reusable plug set.
    refs=read(controls.parents[1]/'reports/armor-mod-appearance-references-20261214/appearance-items-current.json')
    defaults={x['inventory_hash']:x for x in refs}
    def localized(fields):
        return dict(english=fields.get('en',''),chinese=fields.get('zh-chs',''))
    title=prop('80C0E4B1',99,1029)['hash']
    names={}
    for line in (controls.parent/'sanctuary-npc-page-assets-20261212/texts/all-native-texts.tsv').read_text('utf-8-sig').splitlines():
        t=line.split('\t',7)
        if len(t)==8 and t[0]=='80A5E005' and t[5]==title and t[6]=='resolved':names[t[2]]=t[7]
    assert names['en']=='Appearance' and names['zh-chs']
    assets=repo/'src/main/resources/assets'
    dye_types={int(x['id']):x for x in read(armor.with_name('dye-types.json'))} if armor else {}
    shaders={}
    for f in sorted(assets.glob('*/shaders/*.json')):
        preset=read(f)
        if not preset.get('icon_resource') or not preset.get('inventory_hash'):continue
        ns,icon=preset['icon_resource'].split(':')
        if not (assets/ns/icon).is_file():continue
        assert icon.startswith('textures/') and icon.endswith('.png')
        key=preset['inventory_hash']
        dye=dye_types.get(key)
        if not dye:continue
        assert dye['kind']['offset']==140 and dye['desc']['offset']==148
        def dye_text(field):
            return localized({x['language']:x['text'] for x in dye[field]['locales']})
        shaders[key]=dict(id=f.parent.parent.name+':'+f.stem,type=dye_text('kind'),
            name=dict(chinese=preset['name'],english=preset['english_name']),
            description=dye_text('desc'),
            sprite=ns+':'+icon[9:-4])
    # The item supplies category and order. A plug describes a choice within
    # a socket. It never creates a section of its own.
    socket_data=read(armor.with_name('appearance-categories.json'))
    group,=[c for c in socket_data['categories'] if c['check']=='WEAPON COSMETICS']
    assert group['style']=='Consumable' and group['name']['status']=='resolved'
    category_name=localized({s['language']:s['text'] for s in group['name']['locales']})
    cosmetic_rows={x['weapon']:[r for r in x['sockets'] if r['cat']==group['index']] for x in socket_data['items']}
    flair={x['inventory_hash']:x for x in read(effects/'inventory-bindings.json')}
    assert all(x['category_context']==group['hash'] for x in read(effects/'bindings.json'))
    def choice(key,source,identity):
        texts={q['field']:localized({s['language']:s['text'] for s in q['locales']}) for q in source['texts']}
        icon,=[i for i in source['layers'] if i['role']=='IconPrimaryContainer' and i['list_index']==i['texture_index']==0]
        entries[str(key)]=dict(id=identity,name=texts['name'],type=texts['type'],
            description=texts['description'],sourceTexture=icon['texture_tag'],sprite=supplied_primary(icon))
    appearance={};entries={};model_refs={}
    for f in sorted((repo/'src/main/resources/data/destiny2_gunpack/weapon_perk_pools').glob('weapon_*.json')):
        cells=[]
        pool=read(f)
        by_index={s['index']:s for s in pool.get('source_sockets',[])}
        for binding in cosmetic_rows.get(pool['source_inventory_hash'],[]):
            slot=by_index[binding['i']]
            origin=slot.get('initial')
            assert origin==binding['initial'] and slot['type_hash']==binding['type']
            if not slot.get('visible'):continue
            is_shader=next(p for p in slot['plugs'] if p['hash']==origin)['category']=='shader'
            choice(origin,flair[origin] if origin in flair else defaults[origin],'factory' if is_shader else str(origin))
            choices=[]
            for option in slot['plugs']:
                key=option['hash']
                if key==origin:continue
                if origin in flair:
                    choice(key,flair[key],str(key))
                    choices.append(str(key))
                elif not is_shader:
                    actual=ornament_items[key]
                    resolved=actual['art_regions']
                    tags=[e['tag'] for e in actual['entities']]
                    assert any(models[tag]['parts'] for tag in tags) and all(Path(models[tag]['file']).is_file() for tag in tags)
                    choice(key,actual,str(key))
                    choices.append(str(key))
                    model_refs.setdefault(str(key),dict(name=option['name'],model_for=[],models=tags,empty=[t for t in tags if not models[t]['parts']],
                        unresolved=resolved['unresolved_regions'],regions=resolved['regions']))['model_for'].append(f.stem)
                elif key in shaders and option.get('currently_available_in_definition',True):
                    entries[str(key)]=shaders[key]
                    choices.append(str(key))
            cells.append(dict(index=slot['index'],shader=is_shader,flair=origin in flair,initial=str(origin),choices=choices))
        if cells:appearance['weapon/'+f.stem]=cells
    # E4B1/581 -> F72D/151 -> F693. 316 is the socket row, 327 is
    # the expanded panel, and 346 supplies the tile pitch.
    assert any(t['node_base']==581 and t['layout']=='80A9F72D' for t in widget('80C0E4B1')['imports'])
    assert any(t['node_base']==151 and t['layout']=='80A9F693' for t in widget('F72D')['imports'])
    pitch=dimension('F693',346)
    assert pitch==dimension('F693',318)==dimension('F693',346,521)
    assert dimension('F693',327,1536)%pitch==dimension('F693',327,1537)%pitch==0
    # E4B1 overrides the nested F693 row count. The page selector writes both
    # grid capacity (345) and height (350), so 327's serialized rectangle is
    # not the live popup size. Use the same page comparison as the socket list.
    host=widget('80C0E4B1')
    edges=host['connections']
    page,=[e for e in edges if e['source']['node']==6020 and e['source']['port']==28 and e['target']['node']==6021]
    rule,=[e for e in edges if e['target']['node']==6035 and e['source']==page['source']]
    assert page['converter']['operation']==rule['converter']['operation']=='eq'
    assert page['converter']['constant']==rule['converter']['constant']
    count,=[a['value']['raw_u32'] for a in host['assignments'] if a['node']==6035
            and a['port']==1 and a['path']==rule['target']['path']]
    assert {e['target']['node'] for e in edges if e['source']['node']==6035 and e['source']['port']==4}=={
        581+151+n for n in (330,345,350)}
    columns=prop('F693',344,515)['raw_u32']
    assert columns==dimension('F693',327,1536)//pitch
    assert all(len(slot['choices'])<count*columns for slots in appearance.values() for slot in slots)
    layout['appearance']=dict(title=localized(names),section=category_name,category=group['hash'],
        rowY=dimension('F693',316,519),dropY=dimension('F693',327,519),pitch=pitch,
        cols=columns,rows=count,
        labelWidth=dimension('F5FF',10),
        labelHeight=dimension('F5FF',10,521),alpha=prop('F5FF',10,517)['value'],
        bottom=-dimension('F5FF',9,519),hitHeight=dimension('F5FF',18,521),
        entries=entries,weapons=appearance)
    atlasFile=assets/'minecraft/atlases/gui.json'
    atlas=read(atlasFile)
    present={i.get('resource')for i in atlas['sources'] if i.get('type')=='minecraft:single'}
    sprites={i['sprite']for i in entries.values()if ':' in i['sprite']}
    if sprites-present:
        atlas['sources'].extend(dict(type='minecraft:single',resource=i)for i in sorted(sprites-present))
        atlasFile.write_text(json.dumps(atlas,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    if armor:
        armor.with_name('appearance-model-references.json').write_text(json.dumps(model_refs,ensure_ascii=False,indent=2),encoding='utf8')
    assert all(key==key.lower() for key in layers)
    layout.update(layers=layers,plugs=labels,visible=visible)
    meta.write_bytes((json.dumps(layout,ensure_ascii=False,indent=2)+'\n').encode())
    print(len(visible),'weapons',len(layers),'layers',len(labels),'plugs',sum(not p['sprite'] for p in labels.values()),'missing plug sprites')
    if armor:
        unresolved={r['texture'] for r in [layout['plugCost'],*families.values()] if not r['sprite']}
        print('missing cost/archetype textures:',sorted(unresolved),'ornament references:',len(model_refs))

if __name__=='__main__':
    generate(Path(__file__).resolve().parents[1],Path(sys.argv[1]),Path(sys.argv[2]),Path(sys.argv[3]),Path(sys.argv[4]),Path(sys.argv[5]),Path(sys.argv[6]),Path(sys.argv[7]))
