"""Expand owned Solar Work references with an explicit static-handler frontier.

Every edge records its real field and native handler contract. Unknown kinds,
custom component layouts and missing bytes remain open; arbitrary aligned file
hashes are never treated as owned children. No effect/VM/renderer is executed.
"""
import argparse,sqlite3,struct
from collections import Counter,deque
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from source_fire_effects import sequence_nodes

FULL=base.EV/'solar_grenade_full_source_closure_run1'
FF=base.EV/'solar_grenade_ff_package_sources_run1'
ROOT_SEQUENCES=[Path(x)for x in (
    'E:/A2/solar_element_owners_20261013_run1/raw/80C3474F.bin',
    'E:/A2/solar_grenade_field_owner_20261013_run1/raw/80C35721.bin',
    'E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw/80C3576A.bin',
    'E:/A2/solar_grenade_full_entities_20261013_run1/raw/80C333C1.bin')]
ROOT_WRAPPERS=['80A5A74D','80A5A77F','80A5A7BD','80C372C1']
LOOKUP=[FF/'raw',FF/'wrappers',Path('E:/A2/solar_grenade_full_entities_20261013_run1/raw'),
    Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw')]

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--extra-raw',type=Path,action='append',default=[])
    p.add_argument('--extra-wrapper',action='append',default=[]);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh recursive ownership frontier required')
    a.out.mkdir(parents=True);roots=LOOKUP+a.extra_raw
    database=sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    queue=deque([('sequence',x.stem,x)for x in ROOT_SEQUENCES]);seen=set();rows=[];edges=[];frontier=[];missing=set();particles=set();defs={}
    dynamic_proof_path=base.EV/'solar_dynamic_particle_source_run1/report.json'
    dynamic_proof=base.read(dynamic_proof_path)if dynamic_proof_path.exists()else None
    dynamic_rows={(r['sequence'],r['work'],r['particle_row']):r for r in dynamic_proof['dynamic_rows']}if dynamic_proof else {}
    dynamic_sources={r['sequence']:r['source']for r in dynamic_proof['sources']}if dynamic_proof else {}
    def locate(tag):
        return next((folder/(tag+'.bin')for folder in reversed(roots)if Path(base.wp(folder/(tag+'.bin'))).exists()),None)
    def edge(source,field,target,role,proof,expected_schema=None):
        if target in ('FFFFFFFF','00000000'):return
        edges.append(dict(source=source,field=field,target=target,role=role,native_source_proof=proof,expected_schema=expected_schema))
        path=locate(target)
        if path is None:missing.add(target);frontier.append(dict(kind='missing_source',target=target,source=source,field=field,role=role))
        if role=='child_wrapper'and path:queue.append(('wrapper',target,path))
        elif role=='particle':particles.add(target)
        elif role in ('light_definition','screen_definition','sound_definition','model_override_definition','work_feedback_definition','work_condition_definition'):defs[target]=role
    def ref64(data,at):
        direct,flags,h=struct.unpack_from('<IIQ',data,at)
        if flags&1:return f'{direct:08X}',None
        if not h:return None,None
        matches=sorted(set(database.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',)).fetchall()))
        if len(matches)!=1:raise ValueError(f'Nonunique typed reference{h:016X}:{matches}')
        return f'{matches[0][0]:08X}',f'{matches[0][1]:08X}'
    def work29_children(source,data,field,depth=0):
        if depth>32:raise ValueError('Actual Work29 child tree exceeds bounded source depth')
        proof=base.ref(FULL/'work29_consumer_closure_run3/report.json')
        for row in base.array(data,field,96):
            schema,at=base.resource(data,row+88)
            if schema==0x8080211B:
                work29_children(source+f'/211B@{at}',data,at+48,depth+1)
            elif schema in (0x80803F31,0x80803F32):
                target,expected=ref64(data,at+8)
                if target:edge(source,f'3F2Arow{row}+58 ->{schema:08X}@{at} reference8',target,'child_wrapper',proof,expected)
            elif schema in (0x80803F34,0x80803F33):
                edge(source,f'3F2Arow{row}+58 ->{schema:08X}@{at}+8',f'{base.u32(data,at+8):08X}',
                    'target_response_component',proof,'80809B06')
            else:frontier.append(dict(kind='work29_actual_child_layout_unexpanded',source=source,child_schema=f'{schema:08X}',offset=at))
    for tag in ROOT_WRAPPERS+a.extra_wrapper:
        path=locate(tag)
        if path is None:missing.add(tag);frontier.append(dict(kind='missing_explicit_root_wrapper',target=tag))
        else:queue.append(('wrapper',tag,path))
    while queue:
        role,tag,path=queue.popleft()
        if (role,tag)in seen:continue
        seen.add((role,tag));blob=base.raw(path)
        if role=='wrapper':
            components=[]
            for at in base.array(blob,8,12):
                component=f'{base.u32(blob,at):08X}';cp=locate(component)
                edges.append(dict(source=tag,field=at,target=component,role='wrapper_component',native_source_proof='typed9AD8 component array8/stride12'))
                if cp is None:
                    missing.add(component);frontier.append(dict(kind='missing_component',source=tag,target=component));continue
                data=base.raw(cp)
                try:schema,offset=base.resource(data,24)
                except Exception:schema,offset=0,0
                components.append(dict(tag=component,source=base.ref(cp),body_schema=f'{schema:08X}',body_offset=offset))
                if schema==0x80808179:queue.append(('sequence',component,cp))
                elif schema not in (0x80809597,0x808081DE,0x80808766,0x80803F64,0x80808757):
                    frontier.append(dict(kind='component_layout_or_ownership_unexpanded',source=tag,target=component,body_schema=f'{schema:08X}',body_offset=offset))
            rows.append(dict(role=role,tag=tag,source=base.ref(path),components=components));continue
        nodes=sequence_nodes(blob);works=[]
        for node in nodes:
            if node['group']!='work':continue
            at=node['offset'];kind=blob[at+28];record=dict(node,kind=kind,
                flags=base.u32(blob,at+8),duration_range=list(struct.unpack_from('<2f',blob,at+20)))
            source=f'{tag}:work{node["index"]}@{at}'
            if kind==4:
                for particle in node['particles']:edge(source,'array40 stride24 row+16',particle,'particle','774200 ->38C1F0 ->18FC410 typed particle array', '80806920')
                for particle_row in base.array(blob,at+0x28,24):
                    index=struct.unpack_from('<i',blob,particle_row+20)[0]
                    if index==-1:continue
                    selected=dynamic_rows.get((tag,node['index'],particle_row))
                    if selected is None:
                        frontier.append(dict(kind='actual_dynamic_particle_selector_unexpanded',source=source,
                            row=particle_row,index=index,consumer='38C1F0 owner198 table+1AC+index*8'))
                        continue
                    if dynamic_sources[tag]['sha256']!=base.ref(path)['sha256']or selected['dynamic_index']!=index:
                        raise ValueError('Actual dynamic-particle proof differs from owned sequence bytes')
                    proof=base.ref(dynamic_proof_path)
                    edge(source,f'array40 row{particle_row}+14 ->6D92 owner198 slot{index}',selected['proven_resource'],
                        'particle',proof,'80806920')
                    record.setdefault('actual_dynamic_particle_rows',[]).append(dict(selected,proof=proof))
            elif kind==16:
                target,schema=ref64(blob,at+0x70);record['pattern_reference_raw']=blob[at+0x70:at+0x80].hex()
                if target:edge(source,'reference70/hash64at78',target,'child_wrapper','142E3C0 ->10E7980 native creation reference70',schema)
            elif kind==33:edge(source,'24',f'{base.u32(blob,at+0x24):08X}','light_definition','190FEF0 rdi+24 ->190FAF0 ->F6D340', '80806C71')
            elif kind==23:edge(source,'28',f'{base.u32(blob,at+0x28):08X}','screen_definition','76DD80/76E860 native91CF source resource+28')
            elif kind==6:
                target,schema=ref64(blob,at+0x50)
                if target:edge(source,'reference50/hash64at58',target,'sound_definition','6640 source sound reference50',schema)
            elif kind==39:
                edge(source,'24',f'{base.u32(blob,at+0x24):08X}','render_resource_type24',
                    '18FA1D0 source definition+24 ->F6D340 type24 ->18FA300; parent-owned native receipt pending pin')
                frontier.append(dict(kind='render_type24_dependency_layout_unexpanded',source=source,target=f'{base.u32(blob,at+0x24):08X}'))
            elif kind==29:
                work29_children(source,blob,at+0x160)
                record['actual_original_child_dispatch_proof']=base.ref(FULL/'work29_consumer_closure_run3/report.json')
                # Actual1726180 post-query path separately validates the typed
                # reference at+1D8. It is not the empty+1B8 optional reference.
                target,schema=ref64(blob,at+0x1E0)
                if target:
                    edge(source,'reference1D8/direct1E0',target,'work_feedback_definition',
                        '1726180 post-query ->9FE520 reference1D8 ->1727134; consumer formal receipt pending',schema or '808031DE')
                    record['post_query_feedback_reference_raw']=blob[at+0x1D8:at+0x1F0].hex()
                    record['post_query_feedback_consumer_receipt_pending']=True
                # 91B3 inline+30 owns a typed91B7 array at+8. Each row+8
                # relative resource is a91B0 whose own+8 is the tag reference.
                for predicate_row in base.array(blob,at+0x38,16):
                    child=base.resource(blob,predicate_row+8)
                    if child is None:continue
                    schema,predicate=child
                    if schema==0x808091B0:
                        target,expected=ref64(blob,predicate+8)
                        if target:edge(source,f'91B3+30/91B7row{predicate_row}+8 ->91B0@{predicate}+8',
                            target,'work_condition_definition',
                            '1727134 ->BA38E0 source30 ->28AD20/28B0C0; consumer formal receipt pending',expected or '808091B2')
                    elif schema!=0x808042CB:
                        frontier.append(dict(kind='work29_condition_layout_unexpanded',source=source,
                            child_schema=f'{schema:08X}',offset=predicate))
            elif kind in (27,38,5):
                proof=base.ref(base.EV/'solar_grenade_owned_work27_38_5_closure_run6/report.json')
                record['actual_original_handler_proof']=proof
                record['handler_reference_layout_static_closed']=True
                record['actor_or_model_runtime_bridge_integrated']=False
                if kind==27:edge(source,'30',f'{base.u32(blob,at+0x30):08X}','native_target_component',proof,'80809B06')
                elif kind==5:edge(source,'24',f'{base.u32(blob,at+0x24):08X}','model_override_definition',proof,'80806CEF')
            elif kind==75:
                record['actual_original_message_producer_proof']=base.ref(base.EV/'solar_work75_closure_run1/report.json')
                record['native_selector_20']=blob[at+0x20]
                record['source_message_hash_24']=f'{base.u32(blob,at+0x24):08X}'
                frontier.append(dict(kind='typed_message_receiver_runtime_bridge_open',source=source,native_kind=kind,
                    resource_reference_layout_static_closed=True,source_message_hash=record['source_message_hash_24']))
            elif kind not in (0,2):
                frontier.append(dict(kind='work_handler_reference_layout_unexpanded',source=source,schema=node['schema'],native_kind=kind))
            works.append(record)
        rows.append(dict(role=role,tag=tag,source=base.ref(path),works=works,nodes=nodes))
    # Custom class/header referenced by AD9E model components needs bytes before
    # interpreting model fields; preserve the direct typed identifiers separately.
    if any(x['tag']=='80A5AD9E'for x in rows):
        for tag in ('80C3A250','80C3A24F'):
            if locate(tag)is None:missing.add(tag);frontier.append(dict(kind='custom_condition_volume_schema_bytes',target=tag,source='3576C/3576D typed component body/header'))
    work_counts=Counter(w['kind']for r in rows for w in r.get('works',[]))
    base.save(a.out/'report.json',dict(schema=1,item=2216698406,tool=base.ref(__file__),roots=[base.ref(x)for x in ROOT_SEQUENCES],
        root_wrapper_tags=ROOT_WRAPPERS,additional_proven_wrapper_entries=a.extra_wrapper,
        source_lookup_directories=[str(path)for path in roots],expanded=rows,edges=edges,work_kind_counts=dict(work_counts),particle_references=sorted(particles),definitions=defs,
        frontier=frontier,missing_source_tags=sorted(missing),recursive_owned_resource_frontier_empty=not frontier,
        arbitrary_aligned_hashes_followed=False,source_only=True,complete_skill=False,whole_skill_test_allowed=False,
        VM_run=False,GL_run=False,MC_run=False,shader_compiled=False,registered=False,runtime_admitted=False))
    (a.out/'missing_tags.txt').write_text('\n'.join(sorted(missing))+'\n',encoding='ascii')
    print(dict(expanded=len(rows),unique_particles=len(particles),missing=len(missing),open_frontier=len(frontier),work_kind_counts=dict(work_counts)))

if __name__=='__main__':main()
