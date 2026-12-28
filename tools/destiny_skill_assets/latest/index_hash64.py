"""Index validated current-package Hash64 -> file-tag definitions.

The installed table contains an array header at table+0x50 and real records
at table+0x60 (relative pointer + array header). The older Charm direct
table+0x50 read is not copied: it would index the header and omit the last row.
"""
import argparse
import hashlib
import json
from pathlib import Path
import re
import sqlite3
import struct


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--source-lock',type=Path);a=p.parse_args()
    source=a.source_lock or a.out/'source_lock.json';lock=json.loads(source.read_text('utf-8'));chosen={}
    if 'base_source_lock_sha256' in lock:
        base=a.out/'source_lock.json';supplement=a.out/'supplemental_packages.json'
        if hashlib.sha256(base.read_bytes()).hexdigest()!=lock['base_source_lock_sha256'] or hashlib.sha256(supplement.read_bytes()).hexdigest()!=lock['supplemental_lock_sha256']:
            raise ValueError('Extended source lock no longer derives from frozen evidence')
        if lock['package_files']!=json.loads(base.read_text('utf-8'))['package_files']+json.loads(supplement.read_text('utf-8'))['packages']:
            raise ValueError('Extended package scope changed')
    for r in lock['package_files']:
        key=re.sub(r'_\d+\.pkg$','',r['path'])
        if key not in chosen or r['patch']>chosen[key]['patch']:chosen[key]=r
    db=sqlite3.connect(a.out/'package_index.sqlite3')
    db.executescript('DROP TABLE IF EXISTS hash64; CREATE TABLE hash64(hash64 TEXT,hash32 INTEGER,class INTEGER,package TEXT,record_offset INTEGER); CREATE INDEX by_hash64 ON hash64(hash64); CREATE INDEX hash64_by_tag ON hash64(hash32);')
    count=0;tables=[];unresolved=[]
    for r in chosen.values():
        path=Path(r['path'])
        with path.open('rb') as f:
            h=f.read(0x130)
            if path.stat().st_size!=r['bytes'] or hashlib.sha256(h).hexdigest()!=r['header_sha256']:raise ValueError('Package source changed')
            if 'full_sha256' in r:
                digest=hashlib.sha256();f.seek(0)
                while chunk:=f.read(1024*1024):digest.update(chunk)
                if digest.hexdigest()!=r['full_sha256']:raise ValueError('Supplemental full package SHA changed')
            n,off=struct.unpack_from('<II',h,0xB8)
            if n==0:continue
            if n>1000000 or off+0x60+n*16>r['bytes']:raise ValueError('Hash64 table bounds invalid')
            f.seek(off);header=f.read(0x60)
            size=struct.unpack_from('<Q',header)[0]
            arr_count=struct.unpack_from('<Q',header,8)[0]
            start=off+16+struct.unpack_from('<q',header,16)[0]+16
            if arr_count!=n or start!=off+0x60 or size<0x60+n*16 or off+size>r['bytes']:
                raise ValueError('Current Hash64 container/relative array mismatch')
            if struct.unpack_from('<QI',header,0x50)!=(n,0x80809EC2):raise ValueError('Hash64 element array header mismatch')
            f.seek(start);raw=f.read(n*16)
        rows=[]
        for i in range(n):
            h64,h32,cls=struct.unpack_from('<QII',raw,i*16)
            if h32==0xFFFFFFFF:
                unresolved.append(dict(hash64=f'{h64:016X}',class_id=f'{cls:08X}',package=str(path),record_offset=start+i*16,
                                       reason='FFFFFFFF_file_tag_unresolved_not_assumed_deleted'))
                continue
            if not 0x80800000<=h32<0x90000000:raise ValueError('Hash64 record contains invalid file tag')
            rows.append((f'{h64:016X}',h32,cls,str(path),start+i*16))
        db.executemany('INSERT INTO hash64 VALUES (?,?,?,?,?)',rows);count+=n
        tables.append(dict(package=str(path),count=n,array_offset=start,sha256=hashlib.sha256(raw).hexdigest()))
    db.commit()
    summary=dict(records=count,usable_records=db.execute('SELECT COUNT(*) FROM hash64').fetchone()[0],
        source_lock=str(source),source_lock_sha256=hashlib.sha256(source.read_bytes()).hexdigest(),
        package_namespaces_checked=len(chosen),supplemental_scope_included='base_source_lock_sha256' in lock,
        unresolved=unresolved,tables=tables,record_layout='QII little endian',table_offset='header[0xBC]',
        array_data_offset='relative pointer at table+0x10 plus 16-byte array header',semantic_bindings_verified=False)
    (a.out/'hash64_index.json').write_text(json.dumps(summary,indent=2)+'\n')
    print('hash64 records',count,'validated package tables',len(tables))


if __name__=='__main__':main()
