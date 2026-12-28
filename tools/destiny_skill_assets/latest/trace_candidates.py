"""Record untyped u32 reference candidates; never promote them to semantic bindings.

Reject known empty/FNV sentinels and schema-class words. Reflection metadata
80809B23 and compressed controls are not scanned as action graphs. Repeated
hash hits, display names, matching bone counts and visual resemblance are not
sufficient to assign a skill, phase, view or event.
"""
import argparse
import collections
import json
from pathlib import Path
import sqlite3
import struct


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    db=sqlite3.connect(a.out/'package_index.sqlite3')
    # Package reference words also contain real file hashes for non-schema
    # entries. Only the schema-class ID range is excluded, never all references.
    classes={int(k,16) for k in json.loads((a.out/'index_summary.json').read_text())['classes'] if 0x80800000<=int(k,16)<0x80810000}
    raw=a.out/'raw';sources=[];excluded=collections.Counter();words={};meta={};edges64=[]
    hash64={}
    if db.execute("SELECT name FROM sqlite_master WHERE name='hash64'").fetchone():
        for h64,h32,cls,package,off in db.execute('SELECT * FROM hash64'):
            hash64.setdefault(int(h64,16),[]).append((h32,cls,package,off))
    for path in sorted(raw.glob('????????.bin')):
        h=int(path.stem,16);m=db.execute('SELECT class,size FROM entries WHERE hash=?',(h,)).fetchall()
        if len(m)!=1:continue
        if m[0][0] in (0x80808BE0,0x80809B23,0x80800000):
            excluded['control_or_reflection_metadata_not_runtime_resource_scanned']+=1
            continue
        data=path.read_bytes()
        if len(data)>20000000:excluded['large_untyped_file_not_scanned']+=1;continue
        sources.append(path.stem)
        for offset in range(0,len(data)-7,4):
            value=struct.unpack_from('<Q',data,offset)[0]
            for target,c,package,record in hash64.get(value,[]):
                edges64.append(dict(source=path.stem,offset=offset,hash64=f'{value:016X}',target=f'{target:08X}',
                    class_id=f'{c:08X}',hash64_map_package=package,hash64_map_record_offset=record,
                    kind='untyped_u64_candidate_with_confirmed_hash64_map',binding_confirmed=False,
                    extracted=(raw/(f'{target:08X}'+'.bin')).exists()))
        for offset in range(0,len(data)-3,4):
            value=struct.unpack_from('<I',data,offset)[0]
            if not 0x80800000<=value<0x90000000:continue
            if value==0x811C9DC5:excluded['empty_fnv_basis']+=1;continue
            if value in classes:excluded['schema_class_word']+=1;continue
            words.setdefault(value,[]).append((path.stem,offset))
    keys=list(words)
    for start in range(0,len(keys),900):
        chunk=keys[start:start+900]
        for h,c,size,package in db.execute('SELECT hash,class,size,package FROM entries WHERE hash IN ('+','.join('?' for _ in chunk)+')',chunk):
            meta.setdefault(h,[]).append((c,size,package))
    edges=[];missing=set()
    for h,refs in words.items():
        if h not in meta:continue
        tag=f'{h:08X}'
        for src,offset in refs:
            for c,size,package in meta[h]:
                edges.append(dict(source=src,offset=offset,target=tag,class_id=f'{c:08X}',bytes=size,package=package,
                                  kind='untyped_u32_candidate',binding_confirmed=False,ambiguous=len(meta[h])!=1,
                                  extracted=(raw/(tag+'.bin')).exists()))
                if not (raw/(tag+'.bin')).exists() and c in (0x80809B06,0x80809AD8,0x80809A81) and size<2000000 and len(meta[h])==1:
                    missing.add(tag)
    report=dict(scanned_sources=sources,excluded=dict(excluded),edges=edges,hash64_edges=edges64,skill_animation_binding_verified=False)
    (a.out/'reference_candidates.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    (a.out/'plan_reference_candidates.txt').write_text('\n'.join(sorted(missing))+'\n')
    native=[r for r in edges+edges64 if r['class_id']=='80808BE0']
    (a.out/'native_control_reference_candidates.json').write_text(json.dumps(native,indent=2)+'\n')
    print('sources',len(sources),'candidate u32 edges',len(edges),'u64 edges',len(edges64),'native control refs',len(native),'missing small entity/component candidates',len(missing))
    print('native ref source classes',dict(collections.Counter(f'{db.execute("SELECT class FROM entries WHERE hash=?",(int(r["source"],16),)).fetchone()[0]:08X}' for r in native)))


if __name__=='__main__':main()
