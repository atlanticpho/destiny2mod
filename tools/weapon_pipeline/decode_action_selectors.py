"""Decode latest player action selectors (80802612), retaining byte evidence.

Latest condition nodes are 36 bytes, not the old 28-byte layout. This is a
resource decoder/selector, not a recovered game input scheduler.
"""
import argparse
import hashlib
import json
import struct
from pathlib import Path
from inspect_clips import array, inspect

KNOWN_WORDS = ('grenade_launcher_2', 'grenade_launcher_2_burst', 'reload_1',
               'idle', 'ready', 'fire', 'fire_1', 'reload_full', 'reload_empty',
               'put_away', 'iron_sight_idle', 'iron_sight_fire', 'jump', 'sprint_enter', 'sprint_exit',
               'sprint_loop', 'land_soft')


def read_tag(root, tag):
    for folder in ('raw', 'action_search/raw'):
        path = root / folder / (tag + '.bin')
        if path.exists():
            return path.read_bytes()
    raise FileNotFoundError(tag)


def decode_bank(data, hash64, read):
    """Latest bank rows are 48 bytes; resolve the row's clip, not pool order."""
    result = []
    for index, offset in enumerate(array(data, 88, 48)):
        key = f'{struct.unpack_from("<Q", data, offset + 32)[0]:016X}'
        tag = hash64[key]
        clip = inspect(read(tag), tag)
        result.append(dict(row=index, bank_offset=offset,
                           name=f'{struct.unpack_from("<I", data, offset + 16)[0]:08X}',
                           hash64=key, clip=tag, frames=clip['frames'], nodes=clip['nodes'],
                           events=clip['embedded_event_paths'],
                           pool=struct.unpack_from('<I', data, offset + 40)[0]))
    return result


def decode_registry(data, words):
    """Decode category -> token ancestry, cross-checked against stored bitsets."""
    groups = array(data, 8, 32)
    dimensions = struct.unpack_from('<24h', data, 24)
    result = {}
    for dimension, index in enumerate(dimensions):
        if index == -1:
            continue
        if not 0 <= index < len(groups):
            raise ValueError('Invalid registry dimension index')
        offset = groups[index]
        entries = [struct.unpack_from('<II', data, q) for q in array(data, offset, 8)]
        packed = {v[6]: v for q in array(data, offset + 16, 32)
                  for v in [struct.unpack_from('<8I', data, q)]}
        tokens = {}
        for i, (token, parent) in enumerate(entries):
            chain, seen, j = [], set(), i
            # Bit 191 is set in every current registry entry, including root.
            bits = 1 << 191
            while j != 65535:
                if j in seen or not 0 <= j < len(entries):
                    raise ValueError('Invalid registry ancestry')
                seen.add(j)
                bits |= 1 << j
                chain.append(f'{entries[j][0]:08X}')
                j = entries[j][1]
            expected = [(bits >> (32 * k)) & 0xffffffff for k in range(6)]
            stored = packed.get(token)
            if stored is None or list(stored[:6]) != expected or stored[7] != i:
                raise ValueError('Registry ancestry disagrees with stored bitset')
            key = f'{token:08X}'
            tokens[key] = dict(index=i, parent=parent, ancestors=chain,
                               names=words.get(key, []), packed_fields=expected)
        result[dimension] = tokens
    return result


def decode_layer_links(data, hash64, words):
    """Extract latest 8080269C layer clip references, without evaluating blends."""
    result = []
    for offset in array(data, 8, 32):
        name = f'{struct.unpack_from("<I", data, offset + 16)[0]:08X}'
        groups = []
        for group in array(data, offset, 16):
            nodes = []
            offsets = array(data, group, 80)
            if offsets and struct.unpack_from('<I', data, offsets[0] - 8)[0] != 0x80802905:
                raise ValueError('Unrecognized layer clip schema')
            for node in offsets:
                key = f'{struct.unpack_from("<Q", data, node + 72)[0]:016X}'
                nodes.append(dict(offset=node, clip_reference_offset=node + 72,
                                  hash64=key, clip=hash64[key]))
            groups.append(dict(offset=group, nodes=nodes))
        result.append(dict(offset=offset, name_hash=name, names=words.get(name, []),
                           groups=groups, blend_evaluation_recovered=False))
    return result


def fnv(text):
    value=2166136261
    for c in text.encode():value=((value*16777619)&0xffffffff)^c
    return f'{value:08X}'


def decode(data,bank,words):
    if struct.unpack_from('<Q',data)[0] != len(data):
        raise ValueError('Selector declared size differs from file')
    selectors=array(data,24,16);out=[]
    def choices(p):
        result=[]
        for offset in array(data,p,8):
            row,weight=struct.unpack_from('<If',data,offset)
            if row>=len(bank):raise ValueError('Selector references absent bank row')
            result.append(dict(offset=offset,bank_row=row,weight=weight,**{k:v for k,v in bank[row].items() if k not in ('row',)}))
        return result
    for offset in array(data,8,8):
        name,index=struct.unpack_from('<II',data,offset)
        if index>=len(selectors):raise ValueError('Invalid selector index')
        o=selectors[index];kind=struct.unpack_from('<I',data,o)[0]
        p=o+8+struct.unpack_from('<q',data,o+8)[0]
        row=dict(action_hash=f'{name:08X}',names=words.get(f'{name:08X}',[]),name_offset=offset,
                 selector_index=index,selector_offset=o,payload_offset=p,type=kind)
        if kind==1:row.update(choices=[choices(p)],conditions=[],links=[])
        elif kind==2:
            nodes=[]
            offsets=array(data,p+32,36)
            if offsets and struct.unpack_from('<I',data,offsets[0]-8)[0]!=0x8080262A:
                raise ValueError('Unrecognized latest condition schema')
            groups=[choices(q) for q in array(data,p,16)]
            links=[list(struct.unpack_from('<hh',data,q)) for q in array(data,p+48,4)]
            for q in offsets:
                v=struct.unpack_from('<7I3hH',data,q);h=f'{v[6]:08X}'
                nodes.append(dict(offset=q,packed_fields=list(v[:6]),name_hash=h,names=words.get(h,[]),
                                  greater=v[7],less=v[8],result=v[9],flags=v[10]))
                if any(i < -1 or i>=len(offsets) for i in v[7:9]):raise ValueError('Condition child exceeds array')
                if v[9]<0 and -v[9]-1>=len(groups):raise ValueError('Condition leaf exceeds choices')
                if v[9]==0 or (v[9]>0 and v[9]-1>=len(links)):raise ValueError('Condition link exceeds array')
            for dimension, entry in links:
                if not 0 <= dimension < 24 or not 0 <= entry < len(nodes):
                    raise ValueError('Invalid condition entry link')
            row.update(choices=groups,conditions=nodes,links=links)
        else:raise ValueError(f'Unimplemented selector type {kind}')
        out.append(row)
    return out


def select(row,context,registry=None):
    """Interpret the authored tree, including its explicit entry fallback.

    SK2999 F67190 searches exact tokens / mask subsets in authored child order;
    F67330 evaluates the link entry when that search returns no result. Latest
    masks widen from four to six words. Missing host inputs remain unresolved.
    """
    if row['type']==1:return dict(choices=row['choices'][0],path=[])
    nodes=row['conditions']
    def visit(link,seen,path):
        if link in seen:raise ValueError('Selector cycle')
        dim,entry=row['links'][link]
        if dim not in context:return dict(choices=None,path=path,missing_dimension=dim,missing_link=link)
        token=context[dim].upper();tokens=(registry or {}).get(dim)
        if tokens is not None and token not in tokens:
            return dict(choices=None,path=path,unknown_token=token,dimension=dim)
        input_row=tokens[token] if tokens is not None else None
        lineage=input_row['ancestors'] if input_row else [token]
        def evaluate(index,fallback=False):
            n=nodes[index]
            trace=path+[dict(dimension=dim,node=index,input_token=token,
                            token=n['name_hash'],names=n['names'],entry_fallback=fallback)]
            result=n['result']
            if result==0:raise ValueError('Invalid selector link')
            return dict(choices=row['choices'][-result-1],path=trace) if result<0 else visit(result-1,seen|{link},trace)
        def subset(n):
            packed=n.get('packed_fields');other=input_row.get('packed_fields') if input_row else None
            if packed is not None and other is not None:
                return bool(packed[-1]&other[-1]&0x80000000) and all(a&~b==0 for a,b in zip(packed,other))
            return n['name_hash'] in lineage
        def search(index,visited):
            chosen=None
            while index>=0:
                if index in visited:raise ValueError('Condition cycle')
                visited=visited|{index};n=nodes[index]
                if n['name_hash']==token:return evaluate(index)
                if subset(n):
                    child=search(n['greater'],visited)
                    if child is None:return evaluate(index)
                    chosen=child
                index=n['less']
            return chosen
        found=search(entry,set())
        return evaluate(entry,True) if found is None else found
    return visit(0,set(),[])


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path)
    p.add_argument('--selector',default='80C3E6A2');p.add_argument('--bank',default='80C3E6A1')
    p.add_argument('--registry',default='80C3C18B');p.add_argument('--output',type=Path)
    p.add_argument('--action',help='Resolve an action name or eight-digit FNV hash')
    p.add_argument('--context',default='{}',help='JSON object: explicit dimension numbers to token hashes')
    args=p.parse_args();r=args.root/'source'
    dictionary=r/'action_word_matches.json'
    words=json.loads(dictionary.read_text())['matches'] if dictionary.exists() else {}
    # Independently recompute every manually supplied dictionary entry.
    for text in KNOWN_WORDS:
        words[fnv(text)]=list(dict.fromkeys(words.get(fnv(text),[])+[text]))
    data=read_tag(r,args.selector)
    hash64={x['hash64']:x['target'] for path in [r/'hash64_links.json',r/'action_search/hash64_links.json']
            if path.exists() for x in json.loads(path.read_text(encoding='utf-8-sig'))}
    bank_data=read_tag(r,args.bank)
    bank=decode_bank(bank_data,hash64,lambda tag:read_tag(r,tag))
    registry_data=read_tag(r,args.registry)
    registry=decode_registry(registry_data,words)
    rows=decode(data,bank,words)
    result=dict(source=args.selector,sha256=hashlib.sha256(data).hexdigest(),bank=args.bank,
                bank_sha256=hashlib.sha256(bank_data).hexdigest(),bank_rows=bank,
                registry_source=args.registry,registry_sha256=hashlib.sha256(registry_data).hexdigest(),
                token_registry=registry,
                schema='80802612',condition_schema='8080262A',condition_stride=36,actions=rows,
                complete_state_machine=False)
    if args.action:
        action_hash=args.action.upper() if len(args.action)==8 and all(c in '0123456789abcdefABCDEF' for c in args.action) else fnv(args.action)
        matches=[row for row in rows if row['action_hash']==action_hash]
        if len(matches)!=1:raise ValueError('Action not found or ambiguous')
        context={int(k):v for k,v in json.loads(args.context).items()}
        result['selection']=select(matches[0],context,registry)
    out=args.output or args.root/'animation_research/action_selectors.json'
    out.parent.mkdir(parents=True,exist_ok=True)
    out.write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf-8')
    for row in rows:
        if any(n in ('fire','reload_full','reload_empty','jump','idle','ready','put_away') for n in row['names']):
            print(row['names'], [[c['clip'] for c in group] for group in row['choices']],row['links'])
    print(out)
    if args.action:print(json.dumps(result['selection'],ensure_ascii=False))

if __name__=='__main__':main()
