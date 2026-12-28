"""Cross-check current subclass sockets and item perk indices against frozen API.

This confirms definition/selection data, not executable state transitions. All
offsets below are checked against current identities; old struct sizes differ.
"""
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
from trace_player import array, resource, u32


def read(p):return json.loads(p.read_text('utf-8'))


def typed(b,head,stride,cls):
    rows=array(b,head,stride)
    if rows and u32(b,rows[0]-8)!=cls:raise ValueError('Unexpected current array element class')
    return rows


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);p.add_argument('--plan',action='store_true');a=p.parse_args()
    db=sqlite3.connect(a.out/'package_index.sqlite3')
    metas=db.execute('SELECT hash,size,package FROM entries WHERE class=?',(0x808077CD,)).fetchall()
    if len(metas)!=1:raise ValueError('Plug-set table missing or ambiguous')
    tag=f'{metas[0][0]:08X}';(a.out/'plan_native_plugsets.txt').write_text(tag+'\n')
    if a.plan:return
    b=(a.out/'raw'/(tag+'.bin')).read_bytes()
    if len(b)!=metas[0][1]:raise ValueError('Plug-set table size mismatch')
    plugsets=typed(b,8,24,0x808077D3)
    inventory=read(a.out/'manifest/en_DestinyInventoryItemDefinition.json')
    api_plugsets=read(a.out/'manifest/en_DestinyPlugSetDefinition.json')
    inventory_table=read(a.out/'native_definitions.json')['map_hash']
    mapping=(a.out/'raw'/(inventory_table+'.bin')).read_bytes();item_rows=typed(mapping,8,32,0x8080799B)
    item_hashes=[u32(mapping,o) for o in item_rows]
    def item(index):
        if not 0<=index<len(item_hashes):raise ValueError('Inventory index out of bounds')
        return item_hashes[index]
    def plugs(data,head):
        result=[]
        for off in typed(data,head,88,0x808077D5):
            index=u32(data,off+32);result.append(dict(offset=off,item_index_offset=off+32,native_inventory_index=index,inventory_hash=item(index)))
        return result
    roots=read(a.out/'native_subclass_roots.json')['records'];sockets=[];sets={}
    for root in roots:
        data=(a.out/'raw'/(root['native_definition_hash']+'.bin')).read_bytes();r=resource(data,96)
        if not r or r[0]!=0x808077C0:raise ValueError('Unexpected current socket resource')
        rows=typed(data,r[1],96,0x808077C3);expected=inventory[str(root['subclass_hash'])]['sockets']['socketEntries']
        if len(rows)!=len(expected):raise ValueError('Native/API socket count mismatch')
        for i,(off,api) in enumerate(zip(rows,expected)):
            index=u32(data,off+8);initial=0 if index==0xFFFFFFFF else item(index)
            if initial!=api['singleInitialItemHash']:raise ValueError('Native/API socket initial item mismatch')
            inline=plugs(data,off+80)
            set_hash=api.get('reusablePlugSetHash')
            # API can expose native embedded choices as a generated plug-set.
            # Retain the actual native representation instead of requiring the
            # API's normalized table representation to be byte-identical.
            expected_choices=api_plugsets[str(set_hash)]['reusablePlugItems'] if set_hash is not None else api['reusablePlugItems']
            set_index=int.from_bytes(data[off+20:off+22],'little')
            embedded=set_index==65535
            if embedded and [r['inventory_hash'] for r in inline]!=[r['plugItemHash'] for r in expected_choices]:raise ValueError('Native/API embedded socket choices mismatch')
            record=dict(subclass_hash=root['subclass_hash'],character_class=root['character_class'],element=root['element'],
                source_hash=root['native_definition_hash'],socket_index=i,offset=off,initial_item_index_offset=off+8,
                native_initial_item_index=index,initial_inventory_hash=initial,inline_plug_array_header=off+80,inline_plugs=inline,
                api_path=f"DestinyInventoryItemDefinition/{root['subclass_hash']}/sockets/socketEntries/{i}",selection_definition_verified=True,
                runtime_selection_verified=False,skill_animation_binding_verified=False)
            record.update(native_representation='embedded_choices' if embedded else 'indexed_plugset',api_plugset_hash=set_hash)
            if not embedded:
                if set_hash is None or inline:raise ValueError('Unobserved native/API plug-set representation')
                if set_index>=len(plugsets):raise ValueError('Plug-set index out of bounds')
                set_off=plugsets[set_index]
                if u32(b,set_off)!=set_hash:raise ValueError('Native/API plug-set identity mismatch')
                choices=plugs(b,set_off+8);api_choices=api_plugsets[str(set_hash)]['reusablePlugItems']
                if [r['inventory_hash'] for r in choices]!=[r['plugItemHash'] for r in api_choices]:raise ValueError('Native/API plug-set choices mismatch')
                record.update(plugset_index_offset=off+20,native_plugset_index=set_index,plugset_hash=set_hash)
                sets[set_hash]=dict(plugset_hash=set_hash,native_index=set_index,source_hash=tag,offset=set_off,choices=choices)
            sockets.append(record)
    perk_meta=read(a.out/'native_perk_definitions.json')['tables'][0];perk_data=(a.out/'raw'/(perk_meta['hash']+'.bin')).read_bytes()
    perk_offsets=typed(perk_data,8,12,0x808076AE);perk_hashes=[u32(perk_data,o) for o in perk_offsets];perks=[]
    inputs=[dict(inventory_hash=r['inventory_hash'],source_hash=r['native_definition_hash']) for r in read(a.out/'native_definitions.json')['records']]
    inputs += [dict(inventory_hash=r['subclass_hash'],source_hash=r['native_definition_hash']) for r in roots]
    for row in inputs:
        data=(a.out/'raw'/(row['source_hash']+'.bin')).read_bytes();r=resource(data,104);refs=[]
        if r:
            if r[0]!=0x80807381:raise ValueError('Unexpected current stat/perk resource')
            for off in typed(data,r[1]+16,32,0x80807387):
                index=u32(data,off)
                if index>=len(perk_hashes):raise ValueError('Perk index out of bounds')
                refs.append(dict(offset=off,native_perk_index=index,perk_hash=perk_hashes[index],native_map_hash=perk_meta['hash'],map_offset=perk_offsets[index]))
        if [ref['perk_hash'] for ref in refs]!=[ref['perkHash'] for ref in inventory[str(row['inventory_hash'])].get('perks',[])]:raise ValueError('Native/API item perk indices mismatch')
        perks.append(dict(**row,references=refs,definition_indices_verified=True,runtime_state_or_animation_verified=False))
    result=dict(socket_resource=dict(class_id='808077C0',pointer_offset=96,element_class='808077C3',stride=96,initial_index_offset=8,plugset_index_offset=20,inline_array_offset=80),
        plugset_table=dict(hash=tag,package=metas[0][2],sha256=hashlib.sha256(b).hexdigest(),records=len(plugsets),element_class='808077D3',stride=24,plug_element_class='808077D5',plug_stride=88),
        sockets=sockets,plugsets=list(sets.values()),item_perks=perks,native_item_perk_definition_indices_verified=True,
        runtime_selection_verified=False,skill_animation_bindings_confirmed=0)
    (a.out/'native_selection_definitions.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print('native/API sockets',len(sockets),'plug sets',len(sets),'item perk lists',len(perks),'matched; runtime/animation bindings 0')


if __name__=='__main__':main()
