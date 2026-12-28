"""Compile selected-art namespace templates into an explicit MC object adapter.

Source object identities, local update indices and interpolation descriptors are
preserved. Unique namespace providers are resolved only in this weapon's owned
pattern and selected art entities. Native handles/registration are not inferred.
"""
import copy
import struct
from pathlib import Path
from source_motion import read,sha
from source_art_regions import selection
from source_damage_labels import typed_rows
from source_object_channels import component,load

ENGINE={'59E4FF8D':'weapon_firing','32CC5402':'rounds_loaded'}
# This exact serialized parent edge is the existing MC ADS adapter. It is
# admitted before local namespace resolution only when no selected-art export
# competes with it; an equal channel hash in another namespace is insufficient.
MC_PARENT_INPUTS={('5F6317D5','43A361CE','79FD498A'):'mc_fp_iron_sight'}

def checked(raw,tag):
    path=Path(raw)/(tag+'.bin');data=path.read_bytes();meta=read(path.with_suffix('.json'))
    if sha(data).lower()!=meta['sha256'].lower():raise ValueError('Object resource SHA mismatch '+tag)
    return data,meta

def source_objects(root):
    root=Path(root);raw=root/'source/raw';catalog=read(root/'source/catalog.json')['items'][0]
    state=selection(root)
    if state is None or state['metadata'].get('unresolved_regions'):raise ValueError('Material object routing requires an unambiguous selected art set')
    result=[]
    for g in load(root):
        if g['component'] not in catalog['resources']:raise ValueError('Object component outside owned pattern')
        result.append(dict(g,id='pattern:'+catalog['pattern']+':'+g['component'],owner=catalog['pattern'],kind='pattern'))
    for entity in sorted(state['selected']):
        data,meta=checked(raw,entity)
        if meta['metadata']['Reference']['Hash32']!=0x80809AD8:raise ValueError('Selected art entity schema')
        tags=[f'{struct.unpack_from("<I",data,p)[0]:08X}'for p in typed_rows(data,8,12,0x80809ACD)]
        if len(tags)!=len(set(tags)):raise ValueError('Repeated selected-art component owner')
        for tag in tags:
            path=raw/(tag+'.bin')
            if not path.exists():raise ValueError('Selected-art component bytes missing; namespace candidate set is incomplete '+tag)
            child,child_meta=checked(raw,tag)
            if len(child)<32:continue
            body=24+struct.unpack_from('<q',child,24)[0]
            if body<4 or body>len(child)or struct.unpack_from('<I',child,body-4)[0]!=0x80809597:continue
            g=component(child,tag)
            result.append(dict(g,id='entity:'+entity+':'+tag,owner=entity,kind='entity',owner_sha256=sha(data)))
    return result,dict(selected_entities=sorted(state['selected']),art_selection=state['metadata'],pattern=catalog['pattern'])

def inputs(node):
    keys={node['key']} if node.get('op')=='input' and node.get('kind')=='object_channel' else set()
    for n in node.get('args',[]):keys|=inputs(n)
    if 'arg'in node:keys|=inputs(node['arg'])
    return keys

def resolve(objects,consumer,keys,selection_proof=None):
    """Pure resolver, also used by rejection fixtures. No global hash union."""
    by_id={g['id']:g for g in objects}
    if len(by_id)!=len(objects):raise ValueError('Duplicate scoped object identity')
    owners=[g for g in objects if g['owner']==consumer and set(keys)<=set(g['channels'])]
    if len(owners)!=1:raise ValueError('Missing or ambiguous material consumer object')
    consumer_object=owners[0];needed={};imports={};engines={};edges=set();proof=[]
    def collect(g,key):
        oid=g['id'];table=needed.setdefault(oid,{})
        if key in table:return
        if key not in g['channels']:raise ValueError('Absent local object channel '+oid+':'+key)
        row=g['channels'][key];table[key]=row
        if row['status']=='decoded':
            for dependency in inputs(row['expression']):collect(g,dependency)
        elif row['status']=='engine_leaf':
            parents=[e for e in g['namespace_tables']['parent']if e['target_hash']==key]
            external=[e for e in g['namespace_tables']['external']if e['target_hash']==key]
            if parents:
                if len(parents)!=1 or external:raise ValueError('Ambiguous scoped parent/extern leaf '+oid+':'+key)
                parent=parents[0]
                candidates=[(other,e)for other in objects if other['id']!=oid
                    for e in other['namespace_tables']['local']
                    if (e['namespace'],e['hash'])==(parent['namespace'],parent['hash'])]
                adapter=MC_PARENT_INPUTS.get((parent['namespace'],parent['hash'],key))
                if adapter is not None and g.get('kind')=='pattern':
                    if candidates:raise ValueError('Native namespace export conflicts with MC parent adapter '+oid+':'+key)
                    engines.setdefault(oid,{})[key]=adapter
                    proof.append(dict(consumer=oid,consumer_entry=parent,policy='existing MC fractional ADS adapter; native parent handle not reconstructed',adapter=adapter))
                    return
                if len(candidates)!=1:raise ValueError('Missing or ambiguous namespace producer '+parent['namespace']+':'+parent['hash'])
                source,export=candidates[0];collect(source,export['target_hash'])
                edge=dict(source_object=source['id'],source_hash=export['target_hash'],target_hash=key,namespace=parent['namespace'])
                imports.setdefault(oid,[]).append(edge);edges.add((source['id'],oid))
                proof.append(dict(producer=source['id'],consumer=oid,producer_entry=export,consumer_entry=parent,policy='unique selected-art namespace MC adapter'))
            elif len(external)==1 and external[0]['hash']==key and key in ENGINE:
                engines.setdefault(oid,{})[key]=ENGINE[key]
            else:raise ValueError('Unbound scoped engine leaf '+oid+':'+key)
        else:raise ValueError('Unsupported scoped expression '+oid+':'+key)
    for key in sorted(keys):collect(consumer_object,key)
    remaining=set(needed);order=[]
    while remaining:
        available=sorted(o for o in remaining if not any(b==o and a in remaining for a,b in edges))
        if not available:raise ValueError('Cross-object dependency cycle')
        order.extend(available);remaining-=set(available)
    programs=[]
    for oid in order:
        g=by_id[oid];channels=[]
        for row in sorted(needed[oid].values(),key=lambda c:c['index']):
            c={k:copy.deepcopy(row[k])for k in ('index','hash','status','expression','interpolation')if k in row}
            if c.get('interpolation',{}).get('decode_gap'):raise ValueError('Unresolved scoped interpolation')
            if c.get('interpolation')and not c['interpolation'].get('spec'):raise ValueError('Missing original scoped interpolation descriptor')
            channels.append(c)
        programs.append(dict(id=oid,owner=g['owner'],component=g['component'],sha256=g['sha256'],
            channels=channels,imports=imports.get(oid,[]),engine_inputs=engines.get(oid,{})))
    result=dict(schema=1,objects=programs,bindings={k:dict(object=consumer_object['id'],hash=k)for k in sorted(keys)},
        native_handles_recovered=False,native_cross_object_order_verified=False,
        adapter=dict(kind='unique_selected_art_namespace_topology_v1',object_storage='per object and weapon instance; hashes never merge globally',
            local_order='original ascending channel indices, immediate commit and previous local feedback preserved',
            cross_object_order='MC dependency topology, producer before consumer; native live handles and registration order not recovered',
            weapon_firing='admitted original barrel lifecycle consumes actual MC held/release, accepted dispatch, scheduled rate and forced stop',
            clock='MC fixed 60 Hz, shared monotonic instance clock'),
        source_evidence=dict(selection=selection_proof,namespace_edges=proof))
    if any('mc_fp_iron_sight' in p['engine_inputs'].values() for p in programs):
        result['adapter']['fp_iron_sight']='Actual MC fractional ADS supplies only the exact parent 5F6317D5:43A361CE -> 79FD498A edge; source interpolation is retained, not replaced by an ADS alias or constant.'
    return result

def compile_scope(root,consumer,keys):
    objects,evidence=source_objects(root)
    return resolve(objects,consumer,keys,evidence)
