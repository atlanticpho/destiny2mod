"""Bounded exact-size rig search beyond the already inventoried body package.

8032 is the observed current 72-control wrapper size, not a schema guarantee.
Every result is type-checked; a negative result excludes only this size cohort.
"""
import argparse
import collections
import json
import sqlite3
import struct
from pathlib import Path
from collect_named_melee_actions import EV, ref, save
from trace_player import resource, u32
from trace_action_graph import typed


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--finalize',action='store_true')
    p.add_argument('--wrapper-size',type=int,default=8032,help='Explicit bounded size cohort; not a schema guarantee')
    p.add_argument('--size-range',type=int,nargs=2,metavar=('MIN','MAX'),help='Explicit bounded inclusive size range')
    p.add_argument('--exclude-sizes',type=int,nargs='*',default=[])
    p.add_argument('--exclude-range',type=int,nargs=2,metavar=('MIN','MAX'))
    a=p.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=True)
    if not a.finalize:
        db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
        if a.wrapper_size<32:raise ValueError('Invalid wrapper size')
        low,high=a.size_range or (a.wrapper_size,a.wrapper_size)
        if not 32<=low<=high:raise ValueError('Invalid wrapper range')
        rows=db.execute('SELECT hash,package_id,package,size FROM entries WHERE class=? AND size BETWEEN ? AND ? AND package_id!=? ORDER BY package_id,hash',(0x80809B06,low,high,0x21D)).fetchall()
        rows=[r for r in rows if r[3] not in a.exclude_sizes]
        if a.exclude_range:rows=[r for r in rows if not a.exclude_range[0]<=r[3]<=a.exclude_range[1]]
        save(out/'request_index.json',dict(status='exact_observed_wrapper_size_candidates',source_lock=ref(EV/'source_lock_extended.json'),
            tool=ref(__file__),filter=dict(schema='80809B06',bytes=a.wrapper_size if low==high else None,size_range=[low,high],excluded_sizes=a.exclude_sizes,excluded_range=a.exclude_range,excluded_previously_inventoried_package='021D'),
            rows=[dict(hash=f'{h:08X}',package_id=pid,package=package,bytes=size) for h,pid,package,size in rows]))
        (out/'tags.txt').write_text('\n'.join(f'{r[0]:08X}' for r in rows)+'\n',encoding='ascii')
        print(json.dumps(dict(requested=len(rows),tags=str(out/'tags.txt'))));return
    plan=json.loads((out/'request_index.json').read_bytes());logs=list((out/'raw').glob('extraction_*.json'))
    if len(logs)!=1:raise ValueError('One fresh extraction required')
    receipts={r['hash']:r for r in json.loads(logs[0].read_text(encoding='utf-8-sig'))}
    if set(receipts)!={r['hash'] for r in plan['rows']}:raise ValueError('Set differs')
    rigs=[];types=collections.Counter();failed=[]
    for tag,r in receipts.items():
        path=out/'raw'/(tag+'.bin')
        if r['status']!='extracted':failed.append(r);continue
        if r['status']!='extracted' or r['source_version']!='245048.26.10.05.2202.v500_live.main' or r['class']!='80809B06' or r['sha256']!=ref(path)['sha256']:raise ValueError('Current source differs')
        b=path.read_bytes();payload=resource(b,24);types[f'{payload[0]:08X}' if payload else 'none']+=1
        if not payload or payload[0]!=0x80808B5F:continue
        o=payload[1];gs=typed(b,o+0xA8,8,0x80808C5F)
        ds=typed(b,o+0xB8,52,0x80808C56);defaults=typed(b,o+0xC8,32,0x80809F4F)
        if len(ds)!=len(defaults) or sum(u32(b,g+4) for g in gs)!=len(ds):raise ValueError('Control count differs')
        rigs.append(dict(hash=tag,source=ref(path),package=r['package'],payload_offset=o,controls=len(ds),
            groups=[dict(hash=f'{u32(b,g):08X}',count=u32(b,g+4),offset=g) for g in gs],
            descriptors=[dict(offset=d,name=f'{u32(b,d):08X}',parent=struct.unpack_from('<h',b,d+4)[0],output=struct.unpack_from('<h',b,d+0x2C)[0]) for d in ds]))
    matches=[r['hash'] for r in rigs if [(g['hash'],g['count']) for g in r['groups']]==[('FFCA31D7',19),('D2D27965',53)]]
    save(out/'rig_index.json',dict(status='exact_size_cohort_inventoried',request=ref(out/'request_index.json'),extraction=ref(logs[0]),tool=ref(__file__),
        requested=len(receipts),extraction_failures=failed,payload_types=dict(types),rigs=rigs,legacy_group_matches=matches,
        limitations=[f"Only the explicit wrapper size cohort {plan['filter']} outside package021D; not all installed rigs.",
            'Group equality alone does not establish descriptor-to-skeleton compatibility or permit conversion.']))
    print(json.dumps(dict(requested=len(receipts),rigs=len(rigs),extraction_failed=len(failed),legacy_group_matches=matches)))


if __name__=='__main__':main()
