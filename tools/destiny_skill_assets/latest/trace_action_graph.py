"""Validate current typed pool descriptors and graph-like index structures.

The selector -> descriptor -> handle equality is exact. Group index/value
lists and opaque control handles are retained separately: their execution,
blending, event and skill semantics have not been established.
"""
import argparse
import hashlib
import json
import math
from pathlib import Path
import sqlite3
import struct
from trace_player import array, resource, u32


def typed(b,head,stride,cls):
    rows=array(b,head,stride)
    if rows and u32(b,rows[0]-8)!=cls:raise ValueError(f'Unexpected array class @{head:X}')
    return rows


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--report',type=Path,help='Write a new report without replacing the historical root snapshot')
    a=p.parse_args()
    db=sqlite3.connect(a.out/'package_index.sqlite3');sources=[]
    def load(tag,cls):
        meta=db.execute('SELECT class,size,package FROM entries WHERE hash=?',(int(tag,16),)).fetchall()
        if len(meta)!=1 or meta[0][0]!=cls:raise ValueError('Unexpected source class or ambiguous source')
        b=(a.out/'raw'/(tag+'.bin')).read_bytes()
        if len(b)!=meta[0][1] or struct.unpack_from('<Q',b)[0]!=len(b):raise ValueError('Source size mismatch')
        sources.append(dict(hash=tag,class_id=f'{cls:08X}',package=meta[0][2],bytes=len(b),sha256=hashlib.sha256(b).hexdigest()))
        return b
    def targets(h):return [dict(hash=f'{tag:08X}',class_id=f'{cls:08X}') for tag,cls in db.execute('SELECT DISTINCT hash32,class FROM hash64 WHERE hash64=?',(f'{h:016X}',))]
    pool=load('80C2FF98',0x8080289F);handles=typed(pool,8,16,0x80808BDF);descriptors=[]
    for i,off in enumerate(typed(pool,0x58,48,0x80808BDE)):
        index=u32(pool,off+40);h64=struct.unpack_from('<Q',pool,off+32)[0]
        if index>=len(handles) or pool[off+24:off+40]!=pool[handles[index]:handles[index]+16]:raise ValueError('Descriptor/handle index identity mismatch')
        if any(pool[off:off+16]) or u32(pool,off+44)!=0:raise ValueError('Unobserved descriptor reserved data')
        value=struct.unpack_from('<f',pool,off+20)[0]
        if not math.isfinite(value):raise ValueError('Nonfinite descriptor scalar')
        descriptors.append(dict(index=i,offset=off,name_hash=f'{u32(pool,off+16):08X}',scalar=value,scalar_semantics_verified=False,
            handle_index_offset=off+40,handle_index=index,hash64=f'{h64:016X}',targets=targets(h64),skill=None,view=None,phase=None,event_times=None))
    names=[dict(index=i,offset=off,name_hash=f'{u32(pool,off):08X}') for i,off in enumerate(typed(pool,0x48,4,0x80808AEA))]
    graph=load('80C2FF9D',0x8080260C);selectors=[];keys=set()
    for off in typed(graph,8,48,0x80802539):
        key=u32(graph,off);direct,flag,h64=struct.unpack_from('<IIQ',graph,off+8)
        if key in keys or key>=len(descriptors) or f'{h64:016X}'!=descriptors[key]['hash64']:raise ValueError('Selector/descriptor identity mismatch')
        if direct!=0xFFFFFFFF or flag!=0 or u32(graph,off+4)!=0 or any(graph[off+24:off+48]):raise ValueError('Unobserved selector representation')
        keys.add(key);selectors.append(dict(offset=off,key=key,descriptor_index=key,hash64=f'{h64:016X}',descriptor_handle_equality_verified=True))
    layered=load('80C2FFB7',0x8080269C)
    mapping=[struct.unpack_from('<H',layered,off)[0] for off in typed(layered,0x28,2,0x80800006)]
    # Each route owns two 16-byte array headers: primary and secondary.
    # A 16-byte stride interleaves the previous route's secondary list and
    # silently associates it with an unrelated action descriptor.
    nodes=typed(layered,0x38,32,0x808026A0)
    if len(mapping)!=len(descriptors) or sorted(x for x in mapping if x!=65535)!=list(range(len(nodes))):raise ValueError('Descriptor-index/node-index bijection changed')
    node_records=[]
    inverse={value:index for index,value in enumerate(mapping) if value!=65535}
    for i,off in enumerate(nodes):
        # Current 808026A2 is four bytes (two ushort indices), not eight.
        # Reading eight bytes per term paired adjacent edges and then consumed
        # the following array's padding/header as another edge.
        terms=[dict(offset=o,raw_u16=list(struct.unpack_from('<2H',layered,o)),
                    raw4_hex=layered[o:o+4].hex()) for o in typed(layered,off,4,0x808026A2)]
        secondary_terms=[dict(offset=o,raw_u16=list(struct.unpack_from('<2H',layered,o)),
                    raw4_hex=layered[o:o+4].hex()) for o in typed(layered,off+16,4,0x808026A2)]
        node_records.append(dict(index=i,offset=off,candidate_descriptor_index=inverse[i],terms=terms,
            secondary_terms=secondary_terms,term_semantics_verified=False))
    groups=[]
    for head,stride,group_cls,case_cls,record_cls,record_stride,handle_off in (
        (8,32,0x808028F9,0x80802903,0x80802905,80,64),
        (0x18,24,0x808028F6,0x808028FE,0x80802900,72,56)):
        for group_off in typed(layered,head,stride,group_cls):
            records=[]
            for case_index,case_off in enumerate(typed(layered,group_off,16,case_cls)):
                for off in typed(layered,case_off,record_stride,record_cls):
                    conditions=[dict(offset=o,raw_u32=list(struct.unpack_from('<II',layered,o))) for o in typed(layered,off,8,0x8080290B)]
                    choices=[]
                    for o in typed(layered,off+16,8,0x8080290C):
                        index,value=struct.unpack_from('<If',layered,o)
                        if index>=len(descriptors) or not math.isfinite(value):raise ValueError('Group index/value invalid')
                        choices.append(dict(offset=o,index=index,value=value,index_semantics_verified=False,value_semantics_verified=False))
                    direct,flag,h64=struct.unpack_from('<IIQ',layered,off+handle_off)
                    if direct!=0xFFFFFFFF or flag!=0:raise ValueError('Unobserved group handle representation')
                    records.append(dict(case_index=case_index,offset=off,conditions=conditions,index_values=choices,
                        opaque_fields_hex=layered[off+32:off+handle_off].hex(),hash64=f'{h64:016X}',targets=targets(h64),
                        handle_role_verified=False,skill_binding_verified=False,event_times=None))
            groups.append(dict(offset=group_off,class_id=f'{group_cls:08X}',name_hash=f'{u32(layered,group_off+16):08X}',
                raw_flags=u32(layered,group_off+20),records=records,execution_semantics_verified=False))
    # Verify current bytes for the old schema's fixed tag-field block without
    # claiming its member names or execution roles are known for this build.
    owner=load('80C2FFB0',0x80809B06);payload=resource(owner,24)
    if not payload or payload[0]!=0x808025F8:raise ValueError('Owner payload changed')
    owner_fields=[]
    for i in range(33):
        off=payload[1]+0xA8+i*4;tag=u32(owner,off)
        if tag in (0xFFFFFFFF,0x811C9DC5):continue
        meta=db.execute('SELECT class FROM entries WHERE hash=?',(tag,)).fetchall()
        if len(meta)!=1:raise ValueError('Owner field target missing or ambiguous')
        owner_fields.append(dict(index=i,offset=off,target=f'{tag:08X}',target_class=f'{meta[0][0]:08X}',member_semantics_verified=False))
    if owner_fields[0]['target']!='80C2FF98' or not any(r['index']==9 and r['target']=='80C2FF9D' for r in owner_fields):raise ValueError('Owner pool/selector fields changed')
    result=dict(sources=sources,pool_descriptors=descriptors,pool_group_names=names,selectors=selectors,
        selector_descriptor_handle_identity_verified=True,owner_tag_fields=owner_fields,owner_field_semantics_verified=False,
        raw_u16_index_map=mapping,nodes=node_records,term_record_stride=4,groups=groups,index_map_bijection_verified=True,
        descriptor_index_space_association_verified=False,
        state_execution_verified=False,original_event_timing_verified=False,skill_animation_bindings_confirmed=0,
        note='Typed structural links only. Names, scalar 1.0, conditions and index/value lists do not establish skill, phase, playback rate or event time.')
    destination=a.report or a.out/'native_action_graph_structure.json'
    with destination.open('x' if a.report else 'w',encoding='utf8') as stream:
        json.dump(result,stream,indent=2);stream.write('\n')
    print('descriptors',len(descriptors),'exact selectors',len(selectors),'node map',len(nodes),'groups',len(groups),'records',sum(len(r['records']) for r in groups),'skill bindings 0')


if __name__=='__main__':main()
