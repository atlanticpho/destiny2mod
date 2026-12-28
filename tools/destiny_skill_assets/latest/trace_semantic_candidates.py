"""Find untyped inventory/perk hash candidates outside known identity tables.

Matches are localization leads, never ability bindings: a numeric word can be
an unrelated value. Preserve source offsets and all possible identities.
"""
import argparse
import collections
import hashlib
import json
from pathlib import Path
import sqlite3
import struct


def read(path):return json.loads(path.read_text('utf-8'))


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    db=sqlite3.connect(a.out/'package_index.sqlite3');catalog=read(a.out/'official_catalog.json')
    defs=read(a.out/'native_definitions.json');perks=read(a.out/'native_perk_definitions.json')
    identities={};excluded={defs['map_hash']}|{r['native_definition_hash'] for r in defs['records']}|{t['hash'] for t in perks['tables']}
    for row in catalog:
        h=row['inventory_hash'];identity=dict(kind='inventory_hash',inventory_hash=h,character_class=row['character_class'],element=row['element'],category=row['category'],name=row['name'])
        if identity not in identities.setdefault(h,[]):identities[h].append(identity)
    by_inventory={r['inventory_hash']:r for r in perks['records']}
    for row in catalog:
        for ref in by_inventory[row['inventory_hash']]['manifest_perk_references']:
            identity=dict(kind='manifest_referenced_perk_hash',perk_hash=ref['perk_hash'],inventory_hash=row['inventory_hash'],
                character_class=row['character_class'],element=row['element'],category=row['category'],name=row['name'])
            if identity not in identities.setdefault(ref['perk_hash'],[]):identities[ref['perk_hash']].append(identity)
    roots=read(a.out/'native_subclass_roots.json')['records'];selections=read(a.out/'native_selection_definitions.json')
    excluded.add(selections['plugset_table']['hash'])
    by_root={r['inventory_hash']:r for r in selections['item_perks']}
    for row in roots:
        excluded.add(row['native_definition_hash']);h=row['subclass_hash']
        identity=dict(kind='subclass_inventory_hash',inventory_hash=h,character_class=row['character_class'],element=row['element'])
        if identity not in identities.setdefault(h,[]):identities[h].append(identity)
        for ref in by_root[h]['references']:
            identity=dict(kind='subclass_referenced_perk_hash',perk_hash=ref['perk_hash'],subclass_hash=h,
                character_class=row['character_class'],element=row['element'])
            if identity not in identities.setdefault(ref['perk_hash'],[]):identities[ref['perk_hash']].append(identity)
    properties=read(a.out/'native_item_property_candidates.json')['records'];property_hashes=set()
    for row in properties:
        h=int(row['candidate_name_hash'],16)
        if h==0x811C9DC5:continue
        property_hashes.add(h)
        identity=dict(kind='opaque_native_modifier_hash',inventory_hash=row['inventory_hash'],source_hash=row['source_hash'],
            source_offset=row['offset']+4,property_member_semantics_verified=False)
        if identity not in identities.setdefault(h,[]):identities[h].append(identity)
    hits=[];sources=[];counts=collections.Counter();skipped=collections.Counter();scanned=0;scanned_bytes=0
    for path in sorted((a.out/'raw').glob('????????.bin')):
        tag=path.stem
        if tag in excluded:skipped['known_identity_table_or_definition']+=1;continue
        rows=db.execute('SELECT class,size,package FROM entries WHERE hash=?',(int(tag,16),)).fetchall()
        if len(rows)!=1:skipped['missing_or_ambiguous_source']+=1;continue
        c,size,package=rows[0]
        if c==0x80800000:skipped['dynamic_type_declaration_not_runtime_data']+=1;continue
        if c in (0x80808BE0,0x80809B23) or size>20000000:skipped['compressed_control_reflection_or_large_untyped_file']+=1;continue
        data=path.read_bytes();local=[];scanned+=1;scanned_bytes+=len(data)
        for off in range(0,len(data)-3,4):
            value=struct.unpack_from('<I',data,off)[0]
            if value not in identities:continue
            local.append(dict(source=tag,class_id=f'{c:08X}',offset=off,value_u32=value,
                identities=identities[value],kind='untyped_u32_semantic_hash_candidate',binding_confirmed=False,
                context_offset=max(0,off-16),context_hex=data[max(0,off-16):off+20].hex()))
        if local:
            hits.extend(local);counts[f'{c:08X}']+=len(local)
            sources.append(dict(hash=tag,class_id=f'{c:08X}',bytes=len(data),sha256=hashlib.sha256(data).hexdigest(),package=package,hits=len(local)))
    result=dict(scanned_source_count=scanned,scanned_bytes=scanned_bytes,identity_hashes_checked=len(identities),subclass_roots_included=len(roots),
        opaque_modifier_hashes_checked=len(property_hashes),
        excluded_identity_files=sorted(excluded),skipped=dict(skipped),source_classes=dict(counts),sources=sources,hits=hits,
        all_bindings_unverified=True,note='Exact integer matches outside known identity definitions are candidates, not typed runtime references or animation ownership.')
    (a.out/'semantic_hash_candidates.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print('scanned sources',scanned,'semantic hash candidate hits',len(hits),'matching sources',len(sources),'source classes',dict(counts),'confirmed bindings',0)


if __name__=='__main__':main()
