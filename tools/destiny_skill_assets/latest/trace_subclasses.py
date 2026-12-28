"""Trace the twelve subclass roots from official socket owners to native items.

Resource pointers are recorded by current offset/class without assigning old
block semantics. The root identity is confirmed; animation ownership is not.
"""
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
from trace_player import array, resource, u32


def read(p):return json.loads(p.read_text('utf-8'))


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);p.add_argument('--plan',action='store_true');a=p.parse_args()
    db=sqlite3.connect(a.out/'package_index.sqlite3');wanted={}
    for row in read(a.out/'official_catalog.json'):
        for ref in row['reference_paths']:
            h=ref['subclass_hash'];identity=dict(character_class=row['character_class'],element=row['element'])
            if h in wanted and wanted[h]!=identity:raise ValueError('Subclass owner identity conflict')
            wanted[h]=identity
    if len(wanted)!=12:raise ValueError('Current four-element subclass roots changed')
    mapping=read(a.out/'native_definitions.json')['map_hash'];b=(a.out/'raw'/(mapping+'.bin')).read_bytes();matches={}
    for o in array(b,8,32):
        h=u32(b,o)
        if h not in wanted:continue
        if h in matches:raise ValueError('Duplicate subclass root mapping')
        matches[h]=(f'{u32(b,o+16):08X}',o)
    if set(matches)!=set(wanted):raise ValueError('Native subclass identity missing')
    (a.out/'plan_subclass_roots.txt').write_text('\n'.join(sorted(t for t,_ in matches.values()))+'\n')
    if a.plan:return
    rows=[];missing=[]
    for h,identity in sorted(wanted.items()):
        tag,map_offset=matches[h];path=a.out/'raw'/(tag+'.bin')
        meta=db.execute('SELECT class,size,package FROM entries WHERE hash=?',(int(tag,16),)).fetchall()
        if len(meta)!=1 or meta[0][0]!=0x8080799D:raise ValueError('Unexpected subclass definition class')
        row=dict(subclass_hash=h,**identity,native_definition_hash=tag,map_hash=mapping,map_record_offset=map_offset,
            map_pointer_offset=map_offset+16,package=meta[0][2],definition_confirmed=False,resources=[],skill_animation_binding_verified=False)
        if not path.exists():missing.append(tag);rows.append(row);continue
        data=path.read_bytes()
        if len(data)!=meta[0][1] or struct.unpack_from('<Q',data)[0]!=len(data) or u32(data,0x88)!=h:raise ValueError('Subclass size or own-hash mismatch')
        for o in range(8,0x88,8):
            r=resource(data,o)
            if r:
                c,start=r
                if not 0x80800000<=c<0x80810000:raise ValueError('Unexpected item resource pointer representation')
                row['resources'].append(dict(pointer_offset=o,class_id=f'{c:08X}',payload_offset=start,semantic_verified=False))
        row.update(definition_confirmed=True,own_hash_offset=0x88,sha256=hashlib.sha256(data).hexdigest(),bytes=len(data));rows.append(row)
    (a.out/'native_subclass_roots.json').write_text(json.dumps(dict(records=rows,missing=missing,skill_animation_bindings_confirmed=0),indent=2)+'\n')
    print('subclass roots',len(rows),'confirmed',sum(r['definition_confirmed'] for r in rows),'missing',len(missing))


if __name__=='__main__':main()
