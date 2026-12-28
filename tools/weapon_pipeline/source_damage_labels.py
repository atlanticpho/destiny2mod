"""Latest damage label storage. No target-response coefficients are inferred.

80809787 stores 32-byte label records, not packed hashes. 80809781 stores
fourteen uint32 bit words. Registry ordinals can be verified against the
authored hashes without assigning gameplay meaning to consumer mode flags.
"""
import hashlib
from pathlib import Path
import struct


def typed_rows(data,at,width,schema):
    if at<0 or at+16>len(data):raise ValueError('Label array outside resource')
    count,relative=struct.unpack_from('<Qq',data,at)
    if count==0:return []
    head=at+8+relative
    if count>65536 or head<4 or head+16+count*width>len(data):
        raise ValueError('Label array pointer/count outside resource')
    marker=struct.unpack_from('<I',data,head-4)[0]
    stored,element=struct.unpack_from('<QI',data,head)
    if marker!=0x80809FB8 or stored!=count or element!=schema:
        raise ValueError('Unsupported label array layout')
    return list(range(head+16,head+16+count*width,width))


def decode_spec(data,at):
    rows=[]
    for p in typed_rows(data,at,32,0x80809787):
        key,a,b,c,registry,kind,d,e=struct.unpack_from('<8I',data,p)
        if (a,b,c,kind,d,e)!=(0,0,0,1,0,0) or registry==0xffffffff:
            raise ValueError('Unsupported damage label reference encoding')
        rows.append(dict(hash=f'{key:08X}',offset=p,registry=f'{registry:08X}',
                         registry_offset=p+16,reference_kind=kind))
    return rows


def registry_labels(data):
    if len(data)<24 or struct.unpack_from('<Q',data)[0]!=len(data):
        raise ValueError('Invalid label registry size')
    rows=typed_rows(data,8,4,0x80800070)
    labels=[dict(index=i,hash=f'{struct.unpack_from("<I",data,p)[0]:08X}',offset=p)
            for i,p in enumerate(rows)]
    if len({x['hash'] for x in labels})!=len(labels):raise ValueError('Ambiguous registry label')
    return labels


def registry_groups(data):
    groups=[]
    for p in typed_rows(data,24,60,0x808097AC):
        bits=int.from_bytes(data[p+4:p+60],'little')
        groups.append(dict(hash=f'{struct.unpack_from("<I",data,p)[0]:08X}',offset=p,
                           indices=[i for i in range(448) if bits>>i&1]))
    if len({x['hash'] for x in groups})!=len(groups):raise ValueError('Ambiguous registry group')
    return groups


def resolve(rows,raw):
    cache={};result=[];missing=set()
    for row in rows:
        tag=row['registry'];path=Path(raw)/(tag+'.bin')
        if not path.exists():missing.add(tag);continue
        if tag not in cache:
            data=path.read_bytes()
            atoms={x['hash']:x['index'] for x in registry_labels(data)}
            groups={x['hash']:x['indices'] for x in registry_groups(data)}
            if atoms.keys()&groups.keys():raise ValueError('Registry atom/group overlap')
            cache[tag]=(atoms,groups,hashlib.sha256(data).hexdigest())
        indices,groups,digest=cache[tag]
        if row['hash'] in indices:
            index=indices[row['hash']];result.append(dict(**row,index=index,indices=[index],kind='atom',registry_sha256=digest))
        elif row['hash'] in groups:
            result.append(dict(**row,index=None,indices=groups[row['hash']],kind='group',registry_sha256=digest))
        else:raise ValueError('Label absent from its own registry')
    return result,sorted(missing)


def verify_compiled(data,at,rows,raw,encoding='bitset'):
    resolved,missing=resolve(rows,raw)
    if missing:return dict(status='missing_registries',missing=missing)
    if encoding=='bitset':
        if at<0 or at+56>len(data):raise ValueError('Compiled label bitset outside resource')
        expected=sorted({i for x in resolved for i in x['indices']})
        if any(i>=448 for i in expected):raise ValueError('Registry index exceeds label bitset')
        actual=[i for i in range(448) if data[at+i//8]>>(i%8)&1]
    elif encoding=='indices':
        actual=[struct.unpack_from('<I',data,p)[0] for p in typed_rows(data,at,4,0x80809784)]
        expected=[x['index'] for x in resolved]
        if len(actual)!=len(expected):raise ValueError('Compiled label index count mismatch')
        unresolved=[dict(position=i,label=resolved[i],stored_index=a)
                    for i,a in enumerate(actual) if expected[i] is None]
        if any(e is not None and a!=e for a,e in zip(actual,expected)):
            raise ValueError('Authored atomic labels disagree with compiled indices')
        if unresolved:return dict(status='partially_verified',encoding=encoding,offset=at,indices=actual,
                                   labels=resolved,unresolved_groups=unresolved)
    else:raise ValueError('Unknown compiled label encoding')
    if actual!=expected:raise ValueError('Authored labels disagree with compiled '+encoding)
    return dict(status='verified',encoding=encoding,offset=at,indices=actual,labels=resolved)


def decode_3f70(data,body,raw):
    if struct.unpack_from('<I',data,body-4)[0]!=0x80803F70:
        raise ValueError('Unsupported damage label consumer layout')
    first=decode_spec(data,body+0x88);second=decode_spec(data,body+0x98)
    return dict(primary=verify_compiled(data,body+0x24,first,raw),
                secondary=verify_compiled(data,body+0x60,second,raw,'indices'),
                mode_word=struct.unpack_from('<I',data,body+0x20)[0],
                predicate_semantics_verified=False,target_response_resolved=False)
