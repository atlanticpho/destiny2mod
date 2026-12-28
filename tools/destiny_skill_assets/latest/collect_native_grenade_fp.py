"""Trace the confirmed grenade key on the independently owned current FP actor."""
import argparse
import json
import sqlite3
import struct
from pathlib import Path
from collect_named_melee_actions import ROOT, EV, ref, save
from trace_player import resource, u32
from trace_action_graph import typed
from decode_action_selectors import decode, fnv


def need(value,message):
    if not value:raise ValueError(message)


def collect(read, ownership):
    actor=read(ownership['entity']);members={f'{u32(actor,o):08X}':o for o in typed(actor,8,12,0x80809ACD)}
    item=read(ownership['component']);at=ownership['field_offset']
    need(item[at:at+16].hex()==ownership['raw16_hex'],'Inventory-owned FP actor field changed')
    components=ownership['components']
    for role in ('actions','skeleton','control'):
        row=components[role];data=read(row['tag']);need(row['tag']in members and resource(data,24)==(int(row['schema'],16),row['body_offset']),'FP actor component differs')
    actions=read(components['actions']['tag']);origin=resource(actions,24)[1]
    need([u32(actions,origin+o)for o in (0xA8,0xAC,0xB4)]==[int(components[k]['tag'],16)for k in ('bank','registry','selector')],'FP action links differ')
    bank=read(components['bank']['tag']);descriptors=typed(bank,88,48,0x80808BDE);handles=typed(bank,8,16,0x80808BDF)
    rows=decode(read(components['selector']['tag']),[{}for _ in descriptors],{})
    row,=[r for r in rows if r['action_hash']=='8079804B']
    need(row['type']==2 and row['links']==[[20,0]] and len(row['choices'])==3,'Independent grenade class selector changed')
    # Exact class branches, including the shared generic guardian branch. These
    # are recorded source choices; original live selector input is not claimed.
    need([n['name_hash']for n in row['conditions']]==[fnv('warlock'),'050F2FB4',fnv('hunter')],'FP class condition identities differ')
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True);routes={}
    for branch,ids in enumerate(([72,73],[70,71],[70,71])):
        choice,=row['choices'][branch];o=descriptors[choice['bank_row']];h=handles[u32(bank,o+40)]
        need(bank[o+24:o+40]==bank[h:h+16],'FP handle differs')
        key=f'{struct.unpack_from("<Q",bank,o+32)[0]:016X}'
        physical=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(key,)).fetchall()
        need(len({(p[0],p[1])for p in physical})==1 and physical[0][1]==0x80808BE0,'FP physical animation differs')
        tag=f'{physical[0][0]:08X}'
        entry=routes.setdefault(tag,dict(candidate=dict(clip=tag),source_view='inventory_owned_first_person',action_key='8079804B',action_ids=ids,branches=[]))
        need(entry['action_ids']==ids,'Inconsistent FP MC action mapping')
        entry['branches'].append(dict(branch=branch,source_condition=row['conditions'][branch],choice=choice,hash64=key,
            descriptor_raw48_hex=bank[o:o+48].hex(),physical_reference=[dict(package=p[2],offset=p[3])for p in physical]))
    return list(routes.values()),row


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--body-routes',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--finalize',action='store_true');a=ap.parse_args()
    body=json.loads(a.body_routes.read_bytes());need({r['action_key']for r in body['routes']}=={'8079804B'},'Different skill-key scope')
    oldpath=EV/'native_melee_fp_20261012/reference_index.json';old=json.loads(oldpath.read_bytes());ownership=old['ownership'];out=a.out.resolve();inputs={}
    if not a.finalize:
        out.mkdir(parents=True,exist_ok=False)
        def read(tag):
            p=oldpath.parent/'raw'/(tag+'.bin');inputs[tag]=ref(p);need(inputs[tag]['sha256']==old['inputs'][tag]['sha256'],'Original owned source differs');return p.read_bytes()
        routes,selector=collect(read,ownership);tags=sorted(set(inputs)|{r['candidate']['clip']for r in routes})
        (out/'tags.txt').write_text('\n'.join(tags)+'\n',encoding='ascii')
        save(out/'prepare.json',dict(ownership_reference=ref(oldpath),body_routes=ref(a.body_routes),ownership=ownership,inputs=inputs,requested_tags=tags,routes=routes,selector=selector))
        print(json.dumps(dict(clips=len(routes),tags=len(tags))));return
    prepared=json.loads((out/'prepare.json').read_bytes());need(prepared['body_routes']==ref(a.body_routes),'Body binding changed')
    logs=list((out/'raw').glob('extraction_*.json'));need(len(logs)==1,'One fresh FP extraction required')
    records={r['hash']:r for r in json.loads(logs[0].read_text('utf-8-sig'))};need(set(records)==set(prepared['requested_tags']),'FP extraction extent differs')
    def read(tag):
        p=out/'raw'/(tag+'.bin');row=records[tag];need(row['status']=='extracted' and row['source_version']==body['source_version'] and ref(p)['sha256']==row['sha256'],'FP extracted source differs')
        inputs[tag]=dict(**ref(p),package=row['package'],schema=row['class']);return p.read_bytes()
    routes,selector=collect(read,ownership)
    for row in routes:read(row['candidate']['clip'])
    save(out/'reference_index.json',dict(status='native_owned_fp_skill_extracted',source_version=body['source_version'],source_lock=ref(EV/'source_lock_extended.json'),
        body_routes=ref(a.body_routes),ownership_reference=ref(oldpath),ownership=ownership,inputs=inputs,routes=routes,selector=selector,
        tool=ref(__file__),extraction_receipt=ref(logs[0]),native_live_selection_verified=False,game_verified=False))
    save(out/'action_map.json',{r['candidate']['clip']:r['action_ids']for r in routes})
    print(json.dumps(dict(clips=len(routes),actions=4)))


if __name__=='__main__':main()
