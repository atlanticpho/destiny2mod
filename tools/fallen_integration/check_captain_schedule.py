"""Read the 245298 Captain schedule from the exported controller and tree.

Run from the repo with python tools/fallen_integration/check_captain_schedule.py.
Prints evidence to stdout only. The optional census cross-checks field types
on other local controllers, without treating them as Captain configuration.
"""
import argparse
from collections import Counter
from hashlib import sha256
import json
from pathlib import Path
import struct
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from workspace_paths import WORKSPACE_ROOT

ROOT = WORKSPACE_ROOT / 'validation/runs/captain-tactics-20261223'
DIGESTS = {
    '80E13E59': 'ad100b4d93716beca48b9ad0b5d49c523045e4f56a2f477a05a7b7b604e37824',
    '80E13E53': 'e959e18734a86f47cd2dda3470c234b662593bbc23a23c6590477d85c8bcc431',
    '80E10C09': '74478b195a512264cf946c2995de84ec81ca44bd685ae176c21a08fd33bf506c',
}


def source(tag):
    b = (ROOT / 'current/raw' / (tag + '.bin')).read_bytes()
    if sha256(b).hexdigest() != DIGESTS[tag]:
        raise ValueError(f'Changed {tag}, recheck schema before using this reader')
    return b


def label(name):
    h = 2166136261
    for c in name.encode('ascii'):
        h = ((h * 16777619) & 0xffffffff) ^ c
    return h


def uint(b, at):
    return struct.unpack_from('<I', b, at)[0]


def table(b, offset, stride):
    size, delta = struct.unpack_from('<Qq', b, offset)
    base = offset + 24 + delta
    if base < 16 or base + size * stride > len(b) or uint(b, base-16) != size:
        raise ValueError(f'Invalid array at {offset}')
    return range(base, base + size * stride, stride)


def controller(b):
    keys = {uint(b, q): q for q in table(b, 16, 8)}
    return {k: uint(b, q+4) for k, q in keys.items()}


def census():
    hits = set()
    counts = Counter()
    for row in (ROOT / 'routes.tsv').read_text(encoding='utf8').splitlines():
        fields = row.split()
        if len(fields) != 7 or fields[2] != '80807FA1' or fields[1] in hits:
            continue
        hits.add(fields[1])
        f = ROOT / 'hits' / (fields[1] + '.bin')
        if not f.is_file():
            continue
        b = f.read_bytes()
        keys = controller(b)
        if label('staged_firing_name') not in keys:
            continue
        name = uint(b, table(b,32,4)[keys[label('staged_firing_name')]])
        flags = tuple(keys[label(k)] for k in ('hold_staged_firing','hold_staged_firing_ultra'))
        assert all(x in (0,1) for x in flags)
        counts[(f'{name:08X}', *flags)] += 1
    return counts.most_common()


def weapon_patterns(actor):
    b = source('80E13E59')
    assert uint(b,55632) == uint(actor,5088) == 0x91DB37F6
    entries = table(b,55640,24)
    groups = [(104,64,60), (136,80,72), (152,92,88), (120,64,60)]
    slots = [table(b,offset,stride) for offset,stride,_ in groups]
    patterns = slots[2]
    assert len(patterns) == 259
    # Check adjacent numeric bounds across the entire pattern table. The last
    # two words are a binary field and a family tag, not floating-point times.
    starts = [0,8,16,24,32,44,52,60,68]
    def bounds(row,offset):
        return struct.unpack_from('<ff',b,row+offset)
    for row in patterns:
        for offset in starts:
            lo,hi = bounds(row,offset)
            assert 0 <= lo <= hi
        assert uint(b,row+84) in (0,1)
    selected = {}
    for weapon,meta in json.loads((ROOT / 'evidence.json').read_text(encoding='utf-8'))['shoot'].items():
        at = meta['matchAt']
        assert at in entries and uint(b,at) == int(meta['subtype'],16)
        indices = struct.unpack_from('<4I',b,at+8)
        tags = [f'{uint(b,slots[i][index]+groups[i][2]):08X}' for i,index in enumerate(indices)]
        pattern = patterns[indices[2]]
        selected[weapon] = dict(indices=indices, tableTags=tags, patternOffset=pattern,
            ranges={offset:[round(x,6) for x in bounds(pattern,offset)] for offset in starts},
            field84=uint(b,pattern+84))
    return dict(patternCount=len(patterns), selected=selected,
                note='Cross-table tags are independent of stage name. Ordered pairs alone do not identify burst duration, count or clock units.')


def inspect():
    ai = source('80E13E53')
    actor = source('80E10C09')
    keys = controller(actor)
    names = table(actor, 32, 4)
    floats = table(actor, 64, 4)
    refs = table(ai, 184, 4)
    values = table(ai, 216, 4)
    types = table(ai, 232, 1)
    expr = table(ai, 56, 8)
    vm = table(ai, 72, 8)
    defs = table(ai, 88, 36)
    tree = table(ai, 248, 8)

    def arg(q, kind, name=None):
        assert ai[types[q]] == kind
        ident = uint(ai, refs[uint(ai, values[q])])
        if name is not None:
            assert ident == label(name), name
        ix = keys[ident]
        if kind == 12:
            value = ix
        elif kind == 13:
            value = f'{uint(actor, names[ix]):08X}'
        elif kind == 14:
            value = struct.unpack_from('<f',actor,floats[ix])[0]
        else:
            raise ValueError(kind)
        return dict(id=f'{ident:08X}', argument=q, index=ix, value=value)

    def ops(i):
        off, count = struct.unpack_from('<IB',ai,expr[i])
        for j in range(off, off + count):
            base, indirect = struct.unpack_from('<II',ai,vm[j])
            if indirect:
                yield -1, base
            else:
                q, op = struct.unpack_from('<II',ai,vm[base])
                yield op, q

    def children(i):
        index = struct.unpack_from('<h',ai,tree[i]+2)[0]
        while index >= 0:
            yield struct.unpack_from('<H',ai,tree[index])[0]
            index = struct.unpack_from('<h',ai,tree[index]+4)[0]

    assert struct.unpack_from('<H',ai,tree[1402])[0] == 1258
    assert list(children(1402))[:3] == [1259,1260,1261]
    assert uint(ai,defs[1258]+12) == 3595 and (-1,1764) in ops(3595)
    assert uint(ai,defs[1261]+20) == 3624 and uint(ai,defs[1261]+28) == 1772
    assert (67,1244) in ops(3624) and (67,1244) in ops(3625)
    assert all((2,q) in ops(i) for i,q in [(3603,6904),(3605,6906)])
    assert all((-1,i) in ops(3606) for i in [3603,3605])
    assert (-1,3606) in ops(3607) and (-1,3607) in ops(3608)
    assert (-1,3608) in ops(3609) and (14,6908) in ops(3608)
    assert (14,6901) in ops(3600)
    chosen = arg(1244,13,'staged_firing_name')
    assert chosen['value'] == f"{label('default_staged_firing'):08X}"
    out = {'controller':'80E10C09', 'tree':'80E13E53', 'stageName':chosen,
           'nameCandidate':'default_staged_firing',
           'switches':{k:arg(q,12,k) for k,q in
                       [('hold_staged_firing',6904),('hold_staged_firing_ultra',6906)]},
           'guardTimers':{}}
    for key,reader,writer in [('staged_firing_cooldown',1743,2131),('ability_timeout',1661,1761)]:
        assert (8,reader) in ops(1764) and (27,writer) in ops(1772)
        assert uint(ai,values[reader]) == uint(ai,values[writer])
        out['guardTimers'][key] = dict(state=f'{uint(ai,refs[uint(ai,values[reader])]):08X}',
            bounds=[arg(writer+i,14,key+suffix) for i,suffix in [(1,'_min'),(2,'_max')]])
    out['exitDelay'] = [arg(6908+i,14,'staged_firing_exit_delay_'+s)
                        for i,s in enumerate(['min','max'])]
    out['unidentifiedPair'] = [arg(q,14) for q in [6901,6902]]
    # 3624 and 3625 have a shared prefix. These are separate typed operands,
    # not alternative labels for the same name slot.
    assert list(ops(3624))[:4] == list(ops(3625))
    assert (92,3355) in ops(3623)
    assert uint(ai,defs[1261]+12) == 3623
    assert uint(ai,values[3355]) == uint(ai,values[3339])
    assert uint(ai,defs[1258]+20) == 3610
    labels = {f'{label(k):08X}':k for k in ('default','staged_firing','tenacious','default_staged_firing')}
    def named(op, q):
        slot = arg(q,13)
        return dict(opcode=op, **slot, candidate=labels.get(slot['value']))
    out['parentNameInputs'] = [named(op,q) for op,q in ops(3610) if ai[types[q]] == 13]
    out['childNameInputs'] = [named(op,q) for op,q in ops(3624) if ai[types[q]] == 13]
    assert [item['candidate'] for item in out['childNameInputs'][:3]] == [
        'staged_firing','tenacious','default_staged_firing']
    # Sibling paths under the same parent, in stored order. The VM's policy
    # for choosing between them cannot be read from sibling order alone.
    siblings = list(children(1382))
    assert siblings[siblings.index(1256)+1] == 1258
    assert list(children(1402)) == [1259,1260,1261,1263]
    assert [uint(ai,defs[1256]+q) for q in [12,20,24,28]] == [3576,3580,3581,3582]
    assert [uint(ai,defs[1263]+q) for q in [12,20,28]] == [1,3625,1772]

    def direct(i, op, name):
        for code, q in ops(i):
            if code == op and ai[types[q]] == 7 and uint(ai,refs[uint(ai,values[q])]) == label(name):
                return dict(expression=i, opcode=op, argument=q, label=name)
        raise ValueError((i,op,name))

    movement = [direct(3580,97,'move_and_fire'), direct(3581,7,'move_and_fire_enter'),
                direct(3582,7,'move_and_fire_exit')]
    shared = set(ops(3576)).intersection(ops(3595))
    triggers = [direct(i,op,name) for i,op,name in [(498,23,'evade'),(875,23,'avoid'),
                 (3574,9,'temper_combat_no_fire')]]
    assert all((-1,row['expression']) in shared for row in triggers)
    assert (-1,1764) not in ops(3576) and not any(op == 67 for op,_ in ops(3580))
    out['branches'] = dict(parentRow=1382, sharedGuardReferences=triggers,
        moveAndFire=dict(definition=1256, guard=3576, labels=movement,
                         names=[named(op,q) for op,q in ops(3580) if ai[types[q]] == 13]),
        stagedFiring=dict(definition=1258, guard=3595, label=direct(3610,90,'staged_firing'),
                          timerGuard=1764, childrenWithSameTimerWriter=[1261,1263],
                          childExpressions=[3624,3625], timerWriter=1772))
    out['weapons'] = weapon_patterns(actor)
    out['limits'] = 'Static IDs and controller parameters only. No live branch order, time units or weapon trigger duration inferred.'
    return out


if __name__ == '__main__':
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument('--census', action='store_true')
    result = inspect()
    if cli.parse_args().census:
        result['profilesByNameAndFlags'] = census()
    print(json.dumps(result, indent=2))
