"""Validate official inventory hashes against this build's native definitions.

This establishes the definition end of the chain, not an animation binding.
The current 0x88 own-hash and 0x40 plug pointer are verified for every matched
record; Charm's older 0xA8/0x48 offsets do not apply to these files.
"""
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
from trace_player import array, resource, u32


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out',type=Path,required=True);p.add_argument('--plan',action='store_true')
    a=p.parse_args();db=sqlite3.connect(a.out/'package_index.sqlite3')
    maps=db.execute('SELECT hash FROM entries WHERE class=?',(0x80807997,)).fetchall()
    if len(maps)!=1:raise ValueError('Inventory map is missing or ambiguous')
    tag=f'{maps[0][0]:08X}';path=a.out/'raw'/(tag+'.bin')
    if a.plan:
        (a.out/'plan_inventory_map.txt').write_text(tag+'\n');return
    b=path.read_bytes()
    if struct.unpack_from('<Q',b)[0]!=len(b):raise ValueError('Inventory map size mismatch')
    wanted={r['inventory_hash'] for r in json.loads((a.out/'official_catalog.json').read_text('utf-8'))}
    manifest=json.loads((a.out/'manifest/en_DestinyInventoryItemDefinition.json').read_bytes())
    rows=[];missing=[];plan=[]
    for off in array(b,8,32):
        h=u32(b,off)
        if h not in wanted:continue
        target=u32(b,off+16);target_tag=f'{target:08X}'
        meta=db.execute('SELECT class,size,package FROM entries WHERE hash=?',(target,)).fetchall()
        if len(meta)!=1 or meta[0][0]!=0x8080799D:raise ValueError('Native item pointer has wrong class/ambiguity')
        row=dict(inventory_hash=h,native_definition_hash=target_tag,map_hash=tag,map_record_offset=off,
                 pointer_offset=off+16,package=meta[0][2],expected_bytes=meta[0][1],
                 definition_binding_confirmed=False,skill_animation_binding_verified=False)
        item_path=a.out/'raw'/(target_tag+'.bin')
        if not item_path.exists():missing.append(target_tag);plan.append(target_tag)
        else:
            data=item_path.read_bytes()
            if len(data)!=meta[0][1] or struct.unpack_from('<Q',data)[0]!=len(data):raise ValueError('Native item size mismatch')
            if u32(data,0x88)!=h:raise ValueError('Current own-hash offset no longer matches')
            plug=resource(data,0x40)
            if not plug or plug[0]!=0x808073A1:raise ValueError('Unexpected native plug resource')
            category_hash=manifest[str(h)]['plug']['plugCategoryHash']
            if u32(data,plug[1])!=category_hash:raise ValueError('Manifest/native plug category mismatch')
            row.update(definition_binding_confirmed=True,own_hash_offset=0x88,plug_pointer_offset=0x40,
                       plug_payload_offset=plug[1],plug_class='808073A1',plug_category_hash=category_hash,
                       sha256=hashlib.sha256(data).hexdigest())
        rows.append(row)
    if {r['inventory_hash'] for r in rows}!=wanted or len(rows)!=len(wanted):
        raise ValueError('Missing/duplicate official-to-native definitions')
    result=dict(map_hash=tag,map_sha256=hashlib.sha256(b).hexdigest(),map_class='80807997',
                manifest_version=json.loads((a.out/'manifest/manifest.json').read_bytes())['Response']['version'],
                records=rows,missing=missing,animation_binding_confirmed_count=0)
    (a.out/'native_definitions.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    (a.out/'plan_inventory_items.txt').write_text('\n'.join(plan)+'\n')
    print('official unique options',len(wanted),'native confirmed',sum(r['definition_binding_confirmed'] for r in rows),'missing raw',len(missing))


if __name__=='__main__':main()
