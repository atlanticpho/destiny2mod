"""Verify explicit current Hash64 links in their hinted package namespaces.

The old index chooses where to look; only current package bytes supply the
accepted target. This reads named metadata tables, not package asset payloads.
"""
import argparse
import hashlib
import json
from pathlib import Path
import re
import sqlite3
import struct
import sys

ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(ROOT/'tools/weapon_pipeline'))
from source_hunter_golden_extract import BASE_LOCK,package,save,sha


def verify(keys,out):
    baseline=json.loads(BASE_LOCK.read_text('utf8'))
    game=Path(baseline['game_path'])
    exe=game/'destiny2.exe';tiger=Path(baseline['tiger_path'])
    if sha(exe)!=baseline['exe_sha256']or sha(tiger)!=baseline['tiger_sha256']:
        raise ValueError('Current Golden source/tool changed')
    db=sqlite3.connect('file:E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010/package_index.sqlite3?mode=ro',uri=True)
    wanted={}
    for requested in keys:
        if not re.fullmatch('[0-9A-Fa-f]{16}',requested):raise ValueError('Only explicit Hash64 keys')
        canonical=f'{int(requested,16)&~65535:016X}'
        rows=set(db.execute('SELECT hash32,class,package FROM hash64 WHERE hash64=?',(canonical,)))
        if len(rows)!=1:raise ValueError('No unique historical namespace hint '+requested)
        old_target,old_class,path=next(iter(rows))
        namespace=Path(path).name.rsplit('_',1)[0]
        wanted.setdefault(namespace,[]).append(dict(requested=requested.upper(),canonical=canonical,
            old_target=old_target,old_class=old_class))
    evidence=[];accepted=[];before=[]
    for namespace,requests in wanted.items():
        paths=sorted((game/'packages').glob(namespace+'_*.pkg'))
        if not paths:raise ValueError('Current hinted namespace missing '+namespace)
        frozen=[package(path)for path in paths]
        before.extend(frozen)
        latest=max(frozen,key=lambda row:row['patch'])
        path=Path(latest['path'])
        with path.open('rb')as stream:
            header=stream.read(0x130)
            count,table=struct.unpack_from('<II',header,0xB8)
            if count>1000000 or table+24>path.stat().st_size:raise ValueError('Current Hash64 header bounds differ')
            stream.seek(table+16)
            relative=struct.unpack('<q',stream.read(8))[0]
            start=table+32+relative
            if not 0<=start or start+16*count>path.stat().st_size:raise ValueError('Current Hash64 rows outside package')
            stream.seek(start)
            data=stream.read(16*count)
        hits={int(row['canonical'],16):[]for row in requests}
        for index,(key,target,kind)in enumerate(struct.iter_unpack('<QII',data)):
            if key in hits:hits[key].append(dict(hash64=f'{key:016X}',target=f'{target:08X}',
                schema=f'{kind:08X}',record_offset=start+16*index))
        for row in requests:
            matches=hits[int(row['canonical'],16)]
            if len(matches)!=1:raise ValueError('Current named Hash64 absent or ambiguous '+row['canonical'])
            current=matches[0]
            if (current['target'],current['schema'])!=(f'{row["old_target"]:08X}',f'{row["old_class"]:08X}'):
                raise ValueError('Current Hash64 target drifted '+row['canonical'])
            accepted.append(dict(requested_hash64=row['requested'],canonical_hash64=row['canonical'],
                **current,current_package=str(path),namespace_hint_only_from_old_index=True,
                current_target_verified=True))
        evidence.append(dict(path=str(path),package_header=latest,table_offset=table,
            records_offset=start,count=count,bytes=len(data),sha256=hashlib.sha256(data).hexdigest()))
    if sha(exe)!=baseline['exe_sha256']or sha(tiger)!=baseline['tiger_sha256']or any(package(Path(row['path']))!=row for row in before):
        raise ValueError('Current source changed while checking Hash64 metadata')
    report=dict(schema=1,source_version=baseline['exe_version'],exe_sha256=baseline['exe_sha256'],
        tiger_sha256=baseline['tiger_sha256'],layout='Tiger v3.3.8 PackageHeader3402.GetHash64Definitions',
        layout_contract='u32 count@B8/table@BC; relative i64@table+16; records@table+32+relative; QII stride16',
        records=accepted,metadata_tables=evidence,before_after_source_unchanged=True,
        historical_index_role='Namespace hint and expected identity only; current metadata records independently matched')
    out=Path(out);out.parent.mkdir(parents=True,exist_ok=True);save(out,report)
    print(json.dumps(dict(current_links_verified=len(accepted),metadata_namespaces=len(wanted),out=str(out))))
    return report


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--keys',nargs='+',required=True)
    parser.add_argument('--out',type=Path,required=True)
    args=parser.parse_args();verify(args.keys,args.out)
