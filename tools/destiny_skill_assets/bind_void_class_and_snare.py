"""Rebuild Void class ownership and Snare Bomb modifier inputs from the local skill export."""
import argparse, json, struct
from pathlib import Path

def read(path):
    return json.loads(path.read_text('utf-8-sig'))

def publish(path, data):
    text=json.dumps(data,ensure_ascii=False,separators=(',',':'))+'\n'
    if path.read_bytes()!=text.encode():
        path.write_bytes(text.encode())

def properties(art):
    by_item={}
    for row in read(art/'native_item_property_candidates.json')['records']:
        inv=row['inventory_hash']
        if inv not in owners and inv not in owners.values() and inv!=1139822081:
            continue
        item=(art/'raw'/(row['source_hash']+'.bin')).read_bytes()
        at=row['offset']
        prop=struct.unpack_from('<10I',item,at)
        assert list(prop)==row['raw_u32']
        by_item.setdefault(inv,[]).append(prop)
    return by_item

def snare(component, items):
    raw=component.read_bytes()
    def pointer(at):
        return at+struct.unpack_from('<q',raw,at)[0]
    def word(at):
        return struct.unpack_from('<I',raw,at)[0]
    root=pointer(24)
    assert word(root-4)==0x808034BA
    first=pointer(root+0xa8+8)+16
    props=pointer(root+0xb8+8)+16
    assert word(first-8)==0x8080386B and word(root+0xa8)==47
    keys=[f'{v[1]:08X}' for v in items if v[0]==87 and v[2]==2]
    writes={}
    for i in range(word(root+0xa8)):
        row=first+i*56
        value=pointer(row+48)
        if word(value-4)!=0x80803849:continue
        start,count=struct.unpack_from('<II',raw,value+32)
        assert start+count<=word(root+0xb8)
        for index in range(start,start+count):
            name,base,event,mode=struct.unpack_from('<IffI',raw,props+16*index)
            if name not in (0x2748AA34,0x3DDD50F8):continue
            guard=pointer(row+40)
            assert word(guard-4)==0x8080387A and word(row+16)==name and raw[row+24]==255
            assert mode==0 and name not in writes
            writes[name]=dict(event=f'{word(row+16):08X}',link=f'{word(guard):08X}',property=index,base=base,value=event)
    assert set(writes)=={0x2748AA34,0x3DDD50F8}
    return dict(inventory=1139822081,keys=keys,writes=list(writes.values()))

owners={426473316:2816982784,426473317:2816982785,489583096:2722641740,489583097:2722641741,
        25156514:2209081648,25156515:2209081649}

def bind_snare_flight(rows,runs):
    # 80C34D14, typed port 80C34D08:5848. Decode the serialized 2DCC
    # instance, including its relocated 29B5 table (not a guidance list).
    actor=runs/'void-melee-routing-20261213/actor/raw'
    data=(actor/'80C34D08.bin').read_bytes()
    routes=(actor/'80C34D14.bin').read_bytes()
    link=struct.unpack_from('<IIQIIIIQ',routes,3008)
    assert link[0:3]==(0x80C3DD3C,0x808095B0,3952)
    assert link[5:8]==(0x80C34D08,0x808098D2,5848)
    assert struct.unpack_from('<I',data,5848+8)[0]==0x80C3A88D
    assert struct.unpack_from('<I',data,5848+32)[0]==0xFCE565B9
    def word(at):return struct.unpack_from('<I',data,at)[0]
    def relative(at):return at+struct.unpack_from('<q',data,at)[0]
    runtime=relative(16)
    assert word(runtime-4)==0x80802DCC
    array=relative(runtime+0x200)
    assert word(array+8)==0x808029B5
    count=data[runtime+0x220]
    assert count<=word(array)==word(runtime+0x1f8)
    row,=[v for v in rows if v['inventory']==1139822081 and v['phase']=='flight']
    assert row['sequence']['sequence']=='80C3DD33'
    row['snare_flight']=dict(count=count,reference=struct.unpack_from('<i',data,runtime+0x138)[0],
                             firstFlags=word(array+16+0x160) if count else 0)

def snare_from_export(runs):
    source=runs/'void-appearance-missing-20261212/raw/80C30F9F.bin'
    item=(runs/'void-and-character-assets-20261212/raw/80DE108E.bin').read_bytes()
    table=item.index(struct.pack('<I',0x80807385))
    count=struct.unpack_from('<I',item,table-8)[0]
    assert count==3
    return snare(source,[struct.unpack_from('<10I',item,table+8+i*40) for i in range(count)])

def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('workspace',type=Path)
    args=ap.parse_args()
    root=Path(__file__).resolve().parents[2]/'src/main/resources'
    skills=root/'assets/destiny2mod/native_skills'
    items=properties(args.workspace/'art/abilities/d2_skills_245048_20261010')
    for prev,nxt in owners.items():
        assert len(items[prev])==1 and items[nxt]==items[prev]
    barriers={v['inventory_hash']:v for v in read(root/'data/destiny2mod/guardian_native_barricade_sources.json')['items']}
    move=skills/'arc/small_abilities/movement/phase_sequences.json'
    doc=read(move)
    for row in doc['rows']:
        if row['inventory'] not in (426473316,426473317):continue
        ids=row.setdefault('inventories',[row['inventory']] if row['phase']=='paid_body' else [])
        for h in [row['inventory'],*ids]:
            if h in owners and owners[h] not in ids:ids.append(owners[h])
    publish(move,doc)
    for tag in ('gambler','marksman','towering','rally','rift_80c32bee','rift_80c32c70'):
        path=skills/'arc'/(tag+'_audio.json')
        profile=read(path)
        work=profile['works'][0]
        inv=work['inventory_hash']
        if inv in barriers:
            assert barriers[inv]['sequence']==barriers[owners[inv]]['sequence']==work['sequence']
        if tag in ('gambler','marksman'):
            row,=[r for r in doc['rows'] if r['inventory']==inv and r['phase']=='paid_body']
            assert row['sequence']['sequence']==work['sequence']
        schedule=profile['host_policy']
        ids=schedule.setdefault('owner_items',[inv])
        if owners[inv] not in ids:ids.append(owners[inv])
        publish(path,profile)
    source=args.workspace/'research/runs/void-appearance-missing-20261212/raw/80C30F9F.bin'
    payload=snare(source,items[1139822081])
    assert payload==snare_from_export(args.workspace/"research/runs")
    path=skills/'void_grenades/phase_sequences.json'
    doc=read(path)
    doc['item_modifiers']=[payload]
    bind_snare_flight(doc['rows'],args.workspace/'research/runs')
    publish(path,doc)
    print(payload)

if __name__=='__main__':
    main()
