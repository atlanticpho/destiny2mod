"""Validate the gameplay inputs captured alongside the Void super client smoke."""
from pathlib import Path
import json
import re
import struct
import sys


def word(data, at):
    return struct.unpack_from("<I", data, at)[0]


def array(data, at, stride):
    size, offset = struct.unpack_from("<Qq", data, at)
    start = at + 8 + offset + 16
    assert 0 <= start <= len(data) - size * stride
    return range(start, start + size * stride, stride)


def verify_selectors(folder):
    def raw(key):
        return (folder / "fields" / (key + ".bin")).read_bytes()
    selection = raw("80AA2145")
    lookup = raw("80C0C0E3")
    table = raw("80C0D76F")
    links = {int(i): (int(offset), int(key, 16), owner)
             for i, offset, key, owner in
             (row.split() for row in (folder / "join.tsv").read_text().splitlines())}
    items = [(key, int(at), int(slot)) for key, at, slot, *_ in
             (line.split() for line in (folder / "item-rows.txt").read_text().splitlines())]
    assert sorted(items) == [("80DE1088",1200,63),("80DE1089",1328,40),("80DE10A0",1328,40)]
    for key, at, index in items:
        item = raw(key)
        start = item.index(bytes.fromhex("85738080")) + 8
        assert at in range(start, start + word(item, start-16)*40, 40)
        assert word(item, at) == index
        assert word(item, at+4) == (0x6D699CFD if key == "80DE10A0" else 0x811C9DC5)
    for i, row, owner, modifier, pos, namespace in (
            (63,69,"80C2E6D4",0x80C2E6D1,3160,0x811C9DC5),
            (40,68,"80A5BB07",0x80A5BB04,1864,0x142BFCE9)):
        offset, key, target = links[i]
        slot = array(selection,8,28)[i]
        assert word(selection,slot+4) == key == word(lookup,offset)
        assert owner == target
        entity = raw(owner)
        assert modifier in [word(entity,x) for x in array(entity,8,12)]
        choice = array(table,0xE8,24)[row]
        assert word(selection,slot) == word(table,choice)
        choices = [word(table,at) for at in array(table,choice+8,4)]
        assert choices == ([0xE668EB4C,0x7F4BA6E0] if i==63 else [0xBF81F93C,0x6D699CFD,0x7D635D60])
        event = raw(f"{modifier:08X}")
        assert struct.unpack_from("<II",event,pos+16)==(0x7F4BA6E0,namespace)
    for tag, idx, port, name in (("80C2F435",18,22504,0x6CDEE74E),("80C2F436",19,22544,0xD4F00BC6)):
        assert struct.unpack_from("<II",raw(tag),64)==(0x8080344D,idx)
        component = raw("80C3B5E2")
        assert word(component,port)==name and word(component,port+16)==int(tag,16)
        assert port+8+struct.unpack_from("<q",component,port+8)[0]==18560
    print("Verified slot 40/63 item, entity, modifier, namespace and Nova channels 18/19.")


def verify_samples(log, replay):
    text = log.read_text(encoding="utf8",errors="ignore")
    samples = re.findall(r"VoidNovaSample\] cast=(\d+) frame=(\d+) start=(-?\d+) age=(-?\d+) charge=([\d.E-]+) port19=([\d.E-]+) alias19=([\d.E-]+)",text)
    assert samples and len({s[0] for s in samples})==1
    intervals = []
    last = -1
    for _,frame,start,age,charge,port,alias in samples:
        start,age,charge = int(start),int(age),float(charge)
        assert float(alias)==float(port)
        if start<0:
            assert age==0 and charge==0
        else:
            if last!=start:
                assert last<0
                intervals.append([])
            interval=intervals[-1]
            if interval:
                assert int(frame)>interval[-1][0]
                assert age>=interval[-1][1]
            interval.append((int(frame),age,charge))
        last=start
    assert last==-1 and len(intervals)==2
    peaks=[max(p[2] for p in samples) for samples in intervals]
    assert peaks[0]>=.6999 and .0001<=peaks[1]<.6999
    assert all(any(0<q[2]-p[2]<.05 for p,q in zip(part,part[1:])) for part in intervals)
    shield=[int(i)for i in re.findall(r"sequence=80c37dc2 work=(\d+) kind=",text)]
    assert 1 in shield
    assert [i for i in shield if 3<=i<=5]==([3,4,5] if replay else [])
    print(log.name, "Nova burst peaks", peaks, "slot 19",sorted({p[-2] for p in samples}), "shield",shield)


if __name__=="__main__":
    folder, ordinary, replay=map(Path,sys.argv[1:])
    verify_selectors(folder)
    verify_samples(ordinary,False)
    verify_samples(replay,True)
