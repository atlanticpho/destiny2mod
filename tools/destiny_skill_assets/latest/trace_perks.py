"""Join explicit Manifest perk references to current native perk tables.

This validates only definition identities. Native item runtime-perk resource
layouts and ability/state graph semantics remain undecoded; no byte-pattern
match is promoted to a runtime selection or animation binding.
"""
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
from trace_player import array, u32


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out',type=Path,required=True)
    p.add_argument('--plan',action='store_true')
    a=p.parse_args();db=sqlite3.connect(a.out/'package_index.sqlite3')
    tables=[]
    for cls,element,stride in ((0x808076AA,0x808076AE,12),(0x8080542D,0x80805433,40)):
        matches=db.execute('SELECT hash,size,package FROM entries WHERE class=?',(cls,)).fetchall()
        if len(matches)!=1:raise ValueError('Native perk table missing or ambiguous')
        h,size,package=matches[0];tag=f'{h:08X}'
        tables.append(dict(hash=tag,class_id=f'{cls:08X}',element_class=f'{element:08X}',stride=stride,bytes=size,package=package))
    (a.out/'plan_native_perk_tables.txt').write_text('\n'.join(t['hash'] for t in tables)+'\n')
    if a.plan:return
    indexed=[]
    for table in tables:
        b=(a.out/'raw'/(table['hash']+'.bin')).read_bytes()
        if len(b)!=table['bytes'] or struct.unpack_from('<Q',b)[0]!=len(b):raise ValueError('Perk table length mismatch')
        offsets=array(b,8,table['stride'])
        if not offsets or f'{u32(b,offsets[0]-8):08X}'!=table['element_class']:raise ValueError('Unexpected perk table element class')
        if offsets[-1]+table['stride']!=len(b):raise ValueError('Perk table stride does not consume current table')
        indexed.append([(u32(b,o),o) for o in offsets])
        table.update(array_header_offset=8,records=len(offsets),sha256=hashlib.sha256(b).hexdigest())
    if [h for h,_ in indexed[0]]!=[h for h,_ in indexed[1]]:raise ValueError('Perk identity arrays no longer correspond by index')
    by_hash={}
    for i,((h,o1),(_,o2)) in enumerate(zip(*indexed)):
        if h in by_hash:raise ValueError('Duplicate native perk hash')
        by_hash[h]=dict(perk_hash=h,native_index=i,map_record_offset=o1,display_record_offset=o2)
    manifest=json.loads((a.out/'manifest/en_DestinyInventoryItemDefinition.json').read_text('utf-8'))
    definitions=json.loads((a.out/'manifest/en_DestinySandboxPerkDefinition.json').read_text('utf-8'))
    hashes=sorted({r['inventory_hash'] for r in json.loads((a.out/'official_catalog.json').read_text('utf-8'))})
    rows=[];missing=[]
    for h in hashes:
        refs=[]
        for index,perk in enumerate(manifest[str(h)].get('perks',[])):
            ph=perk['perkHash'];native=by_hash.get(ph)
            ref=dict(manifest_path=f'DestinyInventoryItemDefinition/{h}/perks/{index}/perkHash',
                     perk_hash=ph,definition_confirmed=native is not None and str(ph) in definitions,
                     native_identity=native,runtime_item_binding_verified=False,animation_binding_verified=False)
            if not ref['definition_confirmed']:missing.append(ref)
            refs.append(ref)
        rows.append(dict(inventory_hash=h,manifest_perk_references=refs,
            runtime_selection_binding_verified=False,skill_animation_binding_verified=False))
    result=dict(tables=tables,native_table_records=len(indexed[0]),
        manifest_version=json.loads((a.out/'manifest/manifest.json').read_text('utf-8'))['Response']['version'],
        referenced_unique_perk_hashes=len({r['perk_hash'] for row in rows for r in row['manifest_perk_references']}),
        records=rows,unresolved=missing,runtime_item_perk_layout_verified=False,
        note='Explicit API perkHash to native definition identity only; no native runtime index semantics or action ownership inferred.')
    (a.out/'native_perk_definitions.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print('native perk records',len(indexed[0]),'referenced unique perk hashes',result['referenced_unique_perk_hashes'],
          'unresolved explicit refs',len(missing),'runtime/animation bindings',0)


if __name__=='__main__':main()
