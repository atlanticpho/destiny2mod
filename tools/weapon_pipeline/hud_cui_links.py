"""Decode CUI property assignments and connections, without inventing state names."""
import argparse
import struct
import math
from pathlib import Path
from hud_graphics import typed, INPUT_NAMES
from hud_program_links import checked_raw
from source_motion import write, sha
from hud_cui_expressions import inline_resources
from hud_cui_groups import decode_groups
from hud_cui_animation_tracks import decode_animation_tracks


def pointer(data, at):
    if at < 0 or at+8 > len(data): raise ValueError('CUI pointer field outside resource')
    dest = at+struct.unpack_from('<q', data, at)[0]
    if dest < 0 or dest >= len(data): raise ValueError('CUI pointer target outside resource')
    return dest


OLD_SCHEMAS = {
    0x80803a29:0x80804607, 0x80803a44:0x80804622, 0x80803a4c:0x8080462a,
    0x80803b0c:0x808046d4, 0x80803ca3:0x80804858, 0x80803b10:0x808046d8,
    0x80803d91:0x80804949, 0x80803abc:0x80804695, 0x80803abb:0x80804694,
    0x80803ab9:0x80804692, 0x8080af04:0x80804690,
    0x80803ab2:0x8080468b,
}
LAYOUT_SCHEMAS={'latest':0x80803c6f,'sk2999':0x80804825}


def path_at(data, at, schema=0x80803d91):
    return [struct.unpack_from('<I', data, p)[0] for p in typed(data, at, 4, schema)]


def connection_converter(data, at, profile='latest'):
    """0135FD30 dereferences the connection's +30 field as a converter.

    This is a nullable relative pointer, not a uint64 event-flags bitmask.
    """
    if at < 0 or at+8 > len(data):
        raise ValueError('CUI converter pointer outside resource')
    relative=struct.unpack_from('<q',data,at)[0]
    if relative==0:return None
    target=pointer(data,at)
    from hud_cui_converters import decode_converter
    return decode_converter(data,target,profile)


def decode_layout(data, profile='latest'):
    if profile not in LAYOUT_SCHEMAS:raise ValueError('Unknown CUI layout profile')
    old=profile=='sk2999'
    def t(at,width,schema):return typed(data,at,width,OLD_SCHEMAS[schema] if old else schema)
    def path(at):return path_at(data,at,0x80804949 if old else 0x80803d91)
    if len(data)<0x170 or struct.unpack_from('<Q',data)[0]!=len(data): raise ValueError('Invalid CUI layout length')
    imports=[]
    for at in t(0x8,12,0x80803a29):
        tag,base,count,other_base,other_count=struct.unpack_from('<I4H',data,at)
        imports.append(dict(offset=at,layout=f'{tag:08X}',node_base=base,node_count=count,
                            secondary_base=other_base,secondary_count=other_count))
    nodes=[]
    for at in t(0x38,16,0x80803a44):
        kind,flags,reserved=struct.unpack_from('<QII',data,at)
        nodes.append(dict(offset=at,type_hash=f'{kind:016X}',node=flags>>16,flags=flags&65535,reserved=reserved))
    resources=inline_resources(data,profile)
    values={r['offset']:dict(kind='inline_resource',offset=r['offset'],index=r['index'],
                            resource_kind=r['kind'],schema=r['schema']) for r in resources}
    tables=[(0xa8,8,0x80803abc,'identifier64'),
                                    (0xb8,4,0x80803abb,'float'),(0xc8,4,0x80803abb,'float'),
                                    (0xe8,4,0x80803ab9,'name_hash'),(0x108,4 if old else 16,0x8080af04,'tag_reference'),
                                    (0x118,2,0x80803ab2,'node_reference')]
    # Current compiler metadata declares sizes 1/4/16 respectively. In
    # particular, a colour key is a float4, never a four-byte scalar fallback.
    # Keep these current-only until the older schemas are independently read.
    if not old:
        tables += [(0x88,1,0x80803ab4,'boolean'),
                   (0x98,4,0x80803abd,'integer32'),
                   (0xd8,16,0x80803aba,'float4')]
    for header,width,schema,kind in tables:
        for at in t(header,width,schema):
            row=dict(offset=at,kind=kind,schema=f'{OLD_SCHEMAS[schema] if old else schema:08X}')
            if kind in ('float','float4'):
                lanes=list(struct.unpack_from('<4f' if kind=='float4' else '<f',data,at))
                if not all(math.isfinite(v) for v in lanes):
                    raise ValueError('Nonfinite CUI property value')
                row['value']=lanes if kind=='float4' else lanes[0]
            elif kind=='boolean':
                word=data[at]
                if word not in (0,1):raise ValueError('Noncanonical CUI boolean value')
                row.update(value=bool(word),raw_u8=word)
            elif kind=='integer32':row['raw_u32']=struct.unpack_from('<I',data,at)[0]
            elif kind=='identifier64':row['hash64']=f'{struct.unpack_from("<Q",data,at)[0]:016X}'
            elif kind=='node_reference':row['node']=struct.unpack_from('<H',data,at)[0]
            elif kind=='name_hash':
                key=f'{struct.unpack_from("<I",data,at)[0]:08X}'
                row.update(hash=key,name=INPUT_NAMES.get(key))
            else:
                if old:row['tag']=f'{struct.unpack_from("<I",data,at)[0]:08X}'
                else:
                    tag,flags,key=struct.unpack_from('<IIQ',data,at)
                    row.update(tag=f'{tag:08X}',flags=flags,hash64=f'{key:016X}')
            values[at]=row
    assignments=[]
    for group in t(0x48,64,0x80803a4c):
        for owner in t(group+32,24,0x80803b0c):
            node=struct.unpack_from('<I',data,owner)[0]
            for at in t(owner+8,24,0x80803ca3):
                context=pointer(data,at);dest=pointer(data,at+16)
                assignments.append(dict(group_offset=group,offset=at,node=node,
                    path=path(context),port=struct.unpack_from('<I',data,at+8)[0],
                    value=values.get(dest,dict(kind='uninterpreted',offset=dest,raw_hex=data[dest:dest+4].hex()))))
    links=[]
    for at in t(0x58,56,0x80803b10):
        endpoints=[]
        for delta in (0,24):
            p=at+delta;node,raw_node=struct.unpack_from('<HH',data,p)
            endpoints.append(dict(node=node,raw_node=raw_node,path=path(pointer(data,p+8)),
                                  port=struct.unpack_from('<I',data,p+16)[0]))
        links.append(dict(offset=at,source=endpoints[0],target=endpoints[1],
                          converter=connection_converter(data,at+48,profile)))
    groups=decode_groups(data,profile)
    names=[] if old else [dict(offset=at,hash=f'{struct.unpack_from("<I",data,at)[0]:08X}')
                          for at in t(0x18,4,0x80803a3a)]
    # The enclosing layout can rename an imported node. These rows are
    # separate from the names of its own nodes (0x18); dropping them loses
    # runtime name lookups such as a skill control's tooltip property 537.
    name_overrides=[] if old else [dict(offset=at,node=struct.unpack_from('<I',data,at)[0],
                                       hash=f'{struct.unpack_from("<I",data,at+4)[0]:08X}')
                                   for at in t(0x28,8,0x80803a36)]
    return dict(profile=profile,source_sha256=sha(data),imports=imports,nodes=nodes,assignments=assignments,connections=links,
                source_name_table=names,source_name_overrides=name_overrides,
                property_values=sorted(values.values(),key=lambda v:v['offset']),
                inline_resources=resources,property_groups=groups,
                animation_tracks=decode_animation_tracks(data,groups,values,profile),state_semantics_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('source',type=Path);p.add_argument('layout')
    p.add_argument('--profile',choices=LAYOUT_SCHEMAS,default='latest')
    p.add_argument('--output',type=Path,required=True);a=p.parse_args()
    data=checked_raw(a.source,a.layout,LAYOUT_SCHEMAS[a.profile])
    if data is None:raise ValueError('Extract layout and metadata first')
    result=dict(layout=a.layout,**decode_layout(data,a.profile));write(a.output,result)
    print(dict(layout=a.layout,nodes=len(result['nodes']),connections=len(result['connections']),assignments=len(result['assignments'])))
