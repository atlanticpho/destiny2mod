"""Read shipped current-build dynamic definitions in a bounded source scope.

Package class 80800000 contains script/type metadata, including literal source
names and declared member offsets. This does not decode static EXE schemas,
execute script methods or establish a skill-to-animation binding.
"""
import argparse
import hashlib
import json
from pathlib import Path
import re
import sqlite3
import struct
from trace_player import pointer,u32,resource
from export_skeleton import fnv1
from probe_ability_manager import parse_named_members


def parse(b):
    if len(b)<88 or struct.unpack_from('<Q',b)[0]!=len(b):raise ValueError('Dynamic schema size/header mismatch')
    size=u32(b,20);properties=[];sections=[];base=None
    relative=struct.unpack_from('<q',b,80)[0]
    if relative:
        pos=pointer(b,80)
        if pos<4 or pos+24>len(b) or u32(b,pos-4)!=0x8080012F:raise ValueError('Unexpected current declared-property section')
        count=struct.unpack_from('<Q',b,pos)[0]
        if count>10000 or pos+24+count*12>len(b):raise ValueError('Property section out of bounds')
        name,typ,off=struct.unpack_from('<III',b,pos+8);base=dict(name_hash=f'{name:08X}',type_handle=f'{typ:08X}',byte_offset=off)
        for i in range(count):
            row=pos+24+i*12;name,typ,off=struct.unpack_from('<III',b,row)
            if off>=size:raise ValueError('Declared property outside struct')
            properties.append(dict(record_offset=row,name_hash=f'{name:08X}',type_handle=f'{typ:08X}',byte_offset=off))
        sections.append(dict(pointer_offset=80,body_offset=pos,class_id='8080012F',count=count,stride=12))
    literals=[dict(offset=m.start(),text=m.group().decode('ascii')) for m in re.finditer(rb'[A-Za-z_][A-Za-z0-9_.:]{3,}',b)]
    for prop in properties:
        prop['same_file_name_candidates']=[r for r in literals if fnv1(r['text'])==prop['name_hash']]
    try:
        named=parse_named_members(b)
        for prop in properties:
            matches=[r for r in named['fields'] if r['name_hash']==prop['name_hash'] and r['type_handle']==prop['type_handle'] and r['byte_offset']==prop['byte_offset']]
            if len(matches)!=1:raise ValueError('Named/declared property identity mismatch')
        named_status=dict(decoded=True,data=named,independent_declared_property_checks=len(properties))
    except (ValueError,struct.error) as e:
        named_status=dict(decoded=False,error=str(e))
    return dict(struct_size=size,base_type_handle=f'{u32(b,16):08X}',properties=properties,declared_base=base,
        named_members=named_status,
        sections=sections,literal_strings=literals,static_codec_and_script_execution_verified=False)


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);p.add_argument('--plan',action='store_true');a=p.parse_args()
    db=sqlite3.connect(a.out/'package_index.sqlite3')
    metas=db.execute('SELECT hash,size,package FROM entries WHERE class=? AND (package LIKE ? OR package LIKE ?) ORDER BY hash',
        (0x80800000,'%sr_sandbox_%','%startup%')).fetchall()
    initial={h for h,_,_ in metas};explicit_refs=[];extra={}
    for path in sorted((a.out/'raw').glob('????????.bin')):
        if db.execute('SELECT class FROM entries WHERE hash=?',(int(path.stem,16),)).fetchall()!=[(0x80809B06,)]:continue
        data=path.read_bytes()
        for offset in (16,24):
            r=resource(data,offset)
            if not r or r[0]<0x80810000:continue
            info=db.execute('SELECT class,size,package FROM entries WHERE hash=?',(r[0],)).fetchall()
            if len(info)!=1 or info[0][0]!=0x80800000 or r[0] in initial:continue
            extra[r[0]]=(r[0],info[0][1],info[0][2]);explicit_refs.append(dict(source=path.stem,pointer_offset=offset,payload_offset=r[1],type_handle=f'{r[0]:08X}'))
    metas=sorted(metas+list(extra.values()))
    if len(metas)>512 or sum(n for _,n,_ in metas)>5000000:raise ValueError('Current bounded schema scope changed')
    (a.out/'plan_runtime_schemas.txt').write_text('\n'.join(f'{h:08X}' for h,_,_ in metas)+'\n')
    if a.plan:print('bounded dynamic definition files',len(metas),'bytes',sum(n for _,n,_ in metas));return
    rows=[];missing=[];unresolved=[]
    for h,n,package in metas:
        tag=f'{h:08X}';path=a.out/'raw'/(tag+'.bin')
        if not path.exists():missing.append(tag);continue
        b=path.read_bytes()
        try:
            if len(b)!=n:raise ValueError('Dynamic schema package size mismatch')
            rows.append(dict(hash=tag,package=package,sha256=hashlib.sha256(b).hexdigest(),**parse(b)))
        except (ValueError,struct.error) as e:unresolved.append(dict(hash=tag,error=str(e)))
    report=dict(scope='current package class 80800000 in sr_sandbox/startup plus explicit generic-component type pointers',expected_files=len(metas),
        additional_typed_component_references=explicit_refs,
        records=rows,missing=missing,unresolved=unresolved,static_EXE_schemas_decoded=False,skill_animation_bindings_confirmed=0)
    (a.out/'native_runtime_schemas.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print('dynamic definition files',len(rows),'missing',len(missing),'unresolved',len(unresolved),'declared members',sum(len(r['properties']) for r in rows),
        'named schemas',sum(r['named_members']['decoded'] for r in rows),'skill bindings 0')


if __name__=='__main__':main()
