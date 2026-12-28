"""Audit the three stored category1/default entities, without executing them.

Writes only analysis/selected_entities. Extract missing tags with read_tags.ps1
using the saved plan files. A serialized field/list is not a live skill event.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import sqlite3
import struct
from pathlib import Path

from grenade_vfx import ROOT, OUT, DEFAULT_OUT, array, ptr, u32, sequence

SOURCE=_project_path(ROOT/'art/abilities/d2_pulse_86657')
DEST=SOURCE/'analysis/selected_entities'
FOLDERS=(DEST/'raw',SOURCE/'raw',OUT/'raw',DEFAULT_OUT/'raw')
INPUTS={}
SELECTED=('80BFB150','80C660D3','80B3AC18')


def sha(data):return hashlib.sha256(data).hexdigest()


def save(name,data):
    (DEST/name).write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')


def raw(tag):
    for folder in FOLDERS:
        path=folder/(tag+'.bin')
        if path.exists():
            data=path.read_bytes()
            INPUTS[tag]=dict(path=path.relative_to(ROOT).as_posix(),bytes=len(data),sha256=sha(data))
            return data
    raise FileNotFoundError(f'{tag}: extract into {DEST / "raw"}')


def entry(db,tag):
    row=db.execute('select class,type,subtype,size,package,entry_index from entries where hash=?',(int(tag,16),)).fetchone()
    assert row,tag
    return dict(tag=tag,package_class=f'{row[0]:08X}',type=row[1],subtype=row[2],bytes=row[3],package=row[4],entry_index=row[5])


def tagged_field(db,data,offset,role,layout_verified=False):
    tag=f'{u32(data,offset):08X}'
    return dict(offset=offset,raw_hex=data[offset:offset+4].hex(),role=role,
        serialized_field_layout_verified=layout_verified,native_consumer_checked_in_this_audit=False,**entry(db,tag))


def typed_table(data,field,stride,schema):
    rows=list(array(data,field,stride,schema))
    header=ptr(data,field+8) if rows else None
    return dict(field_offset=field,count=len(rows),stride=stride,schema=f'{schema:08X}',
        header_offset=header,header_hex=data[header-4:header+16].hex() if header is not None else None,rows=rows)


def component(db,tag):
    data=raw(tag);meta=entry(db,tag)
    assert meta['package_class']=='80809C36' and meta['bytes']==len(data)==struct.unpack_from('<Q',data)[0]
    instance,definition=ptr(data,16),ptr(data,24)
    assert u32(data,instance)==u32(data,definition)==int(tag,16)
    assert struct.unpack_from('<Q',data,instance+8)[0]==definition
    assert struct.unpack_from('<Q',data,definition+8)[0]==instance
    assert u32(data,instance+4)==u32(data,definition-4)
    assert u32(data,definition+4)==u32(data,instance-4)
    pairs=[]
    for offset in range(0,len(data)-15,4):
        if u32(data,offset)!=int(tag,16) or u32(data,offset+4)&0xffff0000!=0x80800000:continue
        peer=struct.unpack_from('<Q',data,offset+8)[0]
        if peer>=len(data)-15 or u32(data,peer)!=int(tag,16):continue
        if struct.unpack_from('<Q',data,peer+8)[0]!=offset:continue
        if offset<peer:
            pairs.append(dict(offset=offset,prefix_class=f'{u32(data,offset+4):08X}',peer_offset=peer,
                peer_prefix_class=f'{u32(data,peer+4):08X}',mutual_peer_offsets_verified=True,
                prefix_hex=data[offset:offset+16].hex(),peer_prefix_hex=data[peer:peer+16].hex()))
    result=dict(**meta,sha256=sha(data),instance=dict(offset=instance,serialized_type=f'{u32(data,instance-4):08X}'),
        definition=dict(offset=definition,serialized_type=f'{u32(data,definition-4):08X}'),
        mutually_linked_object_prefix_pairs=pairs,recognized_effect_sequence=False,
        component_engine_semantics_verified=False)
    graph=sequence(tag,data,dict(package=meta['package'],package_class=meta['package_class']))
    if graph is not None:
        result['recognized_effect_sequence']=True
        graph['source']=INPUTS[tag]
        graph['flow_consumer_and_real_scheduling_verified_in_this_audit']=False
        result['sequence']=graph
    if tag=='80C709E8':
        result['typed_tables']=[typed_table(data,0x78,8,0x8080389F),
            typed_table(data,0xF8,4,0x80800070),typed_table(data,0x1E0,16,0x808038AA),
            typed_table(data,0x30,16,0x808091A4)]
        assert (result['instance']['serialized_type'],result['definition']['serialized_type'])==('808038A3','808038A1')
    if tag=='80C70C0E':
        result['typed_tables']=[typed_table(data,0x30,16,0x808091A4)]
        assert (result['instance']['serialized_type'],result['definition']['serialized_type'])==('80804C7A','80804AF6')
        assert any(p['prefix_class']=='80809BD9' and p['peer_prefix_class']=='80809BD8' for p in pairs)
    return result


def entity(db,tag):
    data=raw(tag);meta=entry(db,tag)
    assert meta['package_class']=='80809C0F' and meta['bytes']==len(data)==struct.unpack_from('<Q',data)[0]
    table=typed_table(data,16,12,0x80809C04)
    resources=[]
    for offset in table['rows']:
        record=tagged_field(db,data,offset,'entity resource-array member')
        assert record['package_class']=='80809C36'
        record['component']=component(db,record['tag'])
        resources.append(record)
    return dict(**meta,sha256=sha(data),name_hash=f'{u32(data,8):08X}',resource_array=table,
        resources=resources,actual_entity_creation_or_live_skill_trigger_verified=False)


def work_dependencies(db,graph):
    data=raw(graph['tag']);records=[]
    for node in graph['work']:
        record=dict(sequence=graph['tag'],work_index=node['index'],node_class=node['node_class'],
            node_offset=node['node_offset'],stored_start_seconds=node['start_seconds'],
            stored_duration_seconds=node['duration_seconds'],references=[])
        if node['node_class']=='80806E50':
            record['references']=[tagged_field(db,data,node['node_offset']+0x38,'fixed work field (+38) to 80806E53 resource')]
            assert record['references'][0]['package_class']=='80806E53'
            record['field_schema_scope']='Same field/class pairing observed independently in 80FEC02A and 80B3AB66; native field consumer not executed.'
        elif node['node_class']=='80808880':
            record['references']=[tagged_field(db,data,node['node_offset']+0x74,'fixed work field (+74) to entity resource')]
            assert record['references'][0]['package_class']=='80809C0F'
            record['field_schema_scope']='Indexed entity tag in the typed work object; entity-creation consumer and actual spawning not verified.'
        for particle in node['particle_systems']:
            if not particle['empty']:
                dependency=tagged_field(db,data,particle['offset'],'80806CC8 particle-array member',True)
                assert dependency['package_class']=='80806E28'
                record['references'].append(dependency)
        if 'screen_effect' in node:
            dependency=tagged_field(db,data,node['screen_effect']['offset'],'808093C1 fixed screen-resource field')
            assert dependency['package_class']=='8080707E'
            record['references'].append(dependency)
        records.append(record)
    return records


def effect_parameters(db,tag):
    data=raw(tag);meta=entry(db,tag)
    assert meta['package_class']=='80806E53' and len(data)==112
    fields=[tagged_field(db,data,o,role) for o,role in [(4,'material-class reference'),(8,'808072A2 reference'),(0x24,'type32/subtype4 header reference')]]
    assert fields[0]['package_class']=='808071E8' and fields[1]['package_class']=='808072A2'
    assert (fields[2]['type'],fields[2]['subtype'])==(32,4)
    return dict(**meta,sha256=sha(data),raw_hex=data.hex(),word0=u32(data,0),references=fields,
        layout_scope='Bounded same-layout comparison for 80FEC027 and 80FDBFB7; native consumer/visual role not verified.')


def material(db,tag):
    data=raw(tag);meta=entry(db,tag)
    assert meta['package_class']=='808071E8'
    stages=[]
    for stage,shader,textures in [('vs',0x48,0x50),('ps',0x2C8,0x2D0)]:
        header=tagged_field(db,data,shader,f'{stage} shader header')
        assert header['type']==33
        table=typed_table(data,textures,8,0x80807211)
        rows=[]
        for offset in table['rows']:
            row=dict(slot=u32(data,offset),**tagged_field(db,data,offset+4,f'{stage} file texture'))
            assert row['type']==32
            rows.append(row)
        stages.append(dict(stage=stage,shader=header,texture_table=table,textures=rows))
    return dict(**meta,sha256=sha(data),raw_pipeline_state=f'{u32(data,0x20):08X}',stages=stages,
        gpu_binding_or_rendered_visual_verified=False)


def selection_context(db):
    tag='80BFB0ED';data=raw(tag);groups=[]
    for field in (0x80,0x98):
        categories=typed_table(data,field,24,0x80808BD5)
        for cat in categories['rows']:
            if u32(data,cat)!=1:continue
            for row in array(data,cat+8,32,0x80808BD7):
                if u32(data,row)!=0x54FC684B:continue
                table=typed_table(data,row+8,4,0x80800014)
                groups.append(dict(root_field=field,category_row=cat,category=1,material_row=row,
                    material_key='54FC684B',list=table,targets=[tagged_field(db,data,o,'source selection table list member') for o in table['rows']]))
    assert [[r['tag'] for r in g['targets']] for g in groups]==[['80BF4EB2'],list(SELECTED)]
    summary_path=SOURCE/'analysis/native_selection/summary.json'
    summary_data=summary_path.read_bytes()
    return dict(source_table=tag,sha256=sha(data),groups=groups,
        supplemental_native_selection=dict(path=summary_path.relative_to(ROOT).as_posix(),sha256=sha(summary_data),
            scope='Prior native audit establishes ordered callbacks for supplied table/category/material. This tool only rechecks serialized contents.'),
        actual_live_grenade_inputs_or_trigger_verified=False)


def audio_context(db):
    data=raw('80BF4EB2');meta=entry(db,'80BF4EB2')
    table=typed_table(data,0x18,4,0x80800014)
    media=[tagged_field(db,data,o,'audio-root resource typed tag-list member') for o in table['rows']]
    assert len(media)==29 and all((x['type'],x['subtype'])==(26,6) for x in media)
    bank_ref=tagged_field(db,data,0x14,'type26/subtype5 bank payload')
    assert bank_ref['tag']=='80BF4EB1' and (bank_ref['type'],bank_ref['subtype'])==(26,5)
    bank=raw(bank_ref['tag']);sections=[];offset=0;objects=[]
    while offset<len(bank):
        marker=bank[offset:offset+4];size=u32(bank,offset+4)
        assert offset+8+size<=len(bank)
        sections.append(dict(offset=offset,marker=marker.decode('ascii'),bytes=size))
        if marker==b'HIRC':
            count=u32(bank,offset+8);position=offset+12
            for index in range(count):
                kind=bank[position];length=u32(bank,position+1)
                assert length>=4 and position+5+length<=offset+8+size
                objects.append(dict(index=index,offset=position,raw_kind=kind,bytes=length,id=f'{u32(bank,position+5):08X}'))
                position+=5+length
            assert position==offset+8+size
        offset+=8+size
    assert sections[0]['marker']=='BKHD' and offset==len(bank)
    bank_id=u32(bank,12)
    assert bank_id==u32(data,8)==int(bank_ref['package_class'],16)
    return dict(**meta,sha256=sha(data),source_scope='Separate root+80/category1/default audio list; not owned by the three root+98 entities',
        bank=bank_ref,bank_sha256=sha(bank),bank_id=f'{bank_id:08X}',bank_format_version=u32(bank,8),
        bank_sections=sections,hirc_objects=objects,media_array=table,media_references=media,
        event_media_selection_or_playback_verified=False,
        entity_owned_audio_references_verified=False,
        scope='Only bank signatures, framed object records and typed media-tag list are decoded; HIRC kind semantics, actual event/voice selection and sound playback are outside this audit.')


def comparison(db,entities,work,materials):
    selected_particles={r['tag'] for row in work for r in row['references'] if r['package_class']=='80806E28'}
    all_dependencies=[]
    for tag in sorted(selected_particles):
        data=raw(tag);assert entry(db,tag)['package_class']=='80806E28'
        dependencies=[]
        for offset,role,expected in [(0,'particle_program','80806E2C'),(0x14,'raster_material','808071E8'),(0x18,'particle_layout',None)]:
            value=u32(data,offset)
            if value in (0,0xFFFFFFFF):continue
            record=tagged_field(db,data,offset,role,True)
            if expected is not None:assert record['package_class']==expected,(tag,record)
            dependencies.append(record)
        all_dependencies.append(dict(particle_system=tag,sha256=sha(data),references=dependencies))
    shell=sequence('80BC051A',raw('80BC051A'),{})
    shell_node=shell['work'][2]
    assert shell_node['particle_systems'][0]['tag']=='80FC707E'
    shell_data=raw('80FC707E')
    baseline=dict(sequence='80BC051A',work_index=2,particle_system='80FC707E',
        program=f'{u32(shell_data,0):08X}',material=f'{u32(shell_data,0x14):08X}',layout=f'{u32(shell_data,0x18):08X}')
    assert baseline['program']=='80BFB111' and baseline['material']=='80FC7095'
    assert baseline['layout']=='80FDBE61'
    selected_resource_tags={r['tag'] for entity in entities for r in entity['resources']}
    selected_dependency_tags={r['tag'] for row in all_dependencies for r in row['references']}
    matching={role:baseline[role] in selected_dependency_tags for role in ('program','material','layout')}
    matching['particle_system']=baseline['particle_system'] in selected_particles
    matching['sequence']=baseline['sequence'] in selected_resource_tags
    selected_materials={m['tag'] for m in materials}
    selected_textures={r['tag'] for m in materials for stage in m['stages'] for r in stage['textures']}
    shell_mat=raw('80FC7095')
    shell_textures={f'{u32(shell_mat,o+4):08X}' for o in array(shell_mat,0x2D0,8,0x80807211)}
    return dict(shell_baseline=baseline,shell_exact_matches_in_decoded_route=matching,
        non_particle_work_material_tags=sorted(selected_materials),
        shared_file_texture_tags_with_shell=sorted(shell_textures & selected_textures),
        shared_texture_scope='Shared global texture identity alone does not associate the work/producer/model/layer or prove the shell executes.',
        existing_lightning_candidate=dict(entity='80BFB150',sequence='80F2F014',work=2,particle='80F2F00E',
            exact_owned_sequence_and_work_reference_verified=True,actual_skill_trigger_verified=False),
        selected_particle_dependencies=all_dependencies,
        negative_scope='No exact shell sequence/system/program/material/layout reference in the decoded bounded route. This does not rule out dynamic/native references or other undiscovered branches.')


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    db=sqlite3.connect(f'file:{(DEFAULT_OUT/"package_index.sqlite3").as_posix()}?mode=ro',uri=True)
    context=selection_context(db)
    entities=[entity(db,tag) for tag in SELECTED]
    assert [[r['tag'] for r in e['resources']] for e in entities]==[
        ['80C70B84','80F2F014','815B8A7A','80C709E8'],
        ['80C70B84','80FEC02A','80C709E8'],['80C70B84','80F81C6F','80C70C0E']]
    nested=entity(db,'80B3AB67')
    graphs=[r['component']['sequence'] for e in entities+[nested] for r in e['resources'] if r['component']['recognized_effect_sequence']]
    assert [(g['tag'],len(g['flow']),len(g['work'])) for g in graphs]==[
        ('80F2F014',7,24),('80FEC02A',5,2),('80F81C6F',1,1),('80B3AB66',1,2)]
    work=[row for graph in graphs for row in work_dependencies(db,graph)]
    params=[effect_parameters(db,tag) for tag in ('80FEC027','80FDBFB7')]
    mats=[material(db,p['references'][0]['tag']) for p in params]
    audio=audio_context(db)
    compare=comparison(db,entities,work,mats)
    assert not any(compare['shell_exact_matches_in_decoded_route'].values())
    assert compare['shared_file_texture_tags_with_shell']==['80C70DC5']
    result=dict(build='86657.20.08.23.1800.d2_rc',scope='Source contents of selected category1/default entities, one nested entity and two 80806E53 branches; no game launch/native spawning/GPU execution',
        selection_context=context,ordered_entities=entities,bounded_nested_entity=nested,
        sequences=graphs,work_dependencies=work,effect_parameter_resources=params,materials=mats,
        separate_selection_audio=audio,candidate_comparison=compare,
        unresolved=['80806E50 +38 and 80808880 +74 native field consumers and runtime effect/entity creation',
            '38A3/38A1 and 4C7A/4AF6 component semantics and callbacks',
            'Flow/work consumer, stored time fields versus actual scheduling',
            '808093C3 work bytecode semantics; other work classes without decoded references',
            'Audio HIRC event/voice/media selection and actual playback',
            'Actual grenade supplies this table/category/material and triggers these resources'],
        actual_skill_dispatch_verified=False,ready_to_port=False)
    save('audit.json',result)
    index_path=DEFAULT_OUT/'package_index.sqlite3'
    save('source_manifest.json',dict(tags=INPUTS,tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),
        package_index=dict(path=index_path.relative_to(ROOT).as_posix(),sha256=sha(index_path.read_bytes())),
        new_extractions=sorted(p.stem for p in (DEST/'raw').glob('*.bin')),
        original_resources_modified=False,mod_source_modified=False,game_started=False))
    (DEST/'plan_all_new_extractions.txt').write_text('\n'.join(sorted(p.stem for p in (DEST/'raw').glob('*.bin')))+'\n',encoding='ascii')
    report='''# 同列效果实体内容核对（86657）

范围：只核对 `80BFB0ED / category 原值1 / default材质键54FC684B` 的三项实体及一层嵌套实体。原选择器的有序回调证据见 `../native_selection/`；本工具未创建实体、执行 work、启动游戏或改 MOD。**回调顺序不等于真实手雷已触发**。

## 实体与组件

| 顺序 | 实体 | 有类型资源数组（存储顺序） | 效果序列 |
|---|---|---|---|
| 0 | 80BFB150 | 80C70B84、80F2F014、815B8A7A、80C709E8 | 80F2F014：7 flow / 24 work |
| 1 | 80C660D3 | 80C70B84、80FEC02A、80C709E8 | 80FEC02A：5 flow / 2 work |
| 2 | 80B3AC18 | 80C70B84、80F81C6F、80C70C0E | 80F81C6F：1 flow / 1 work |

所有数组均核对 `80809C04` 类型头、数量、指针和边界；所有组件均核对 owner、definition/instance 类型和双向 peer 偏移。每个资源的完整配对表保存在 audit.json。

新提取的 **80C709E8** 为 `808038A3 / 808038A1` 实例/定义对，且由前两个实体共用；另有 `8080389F / 80800070 / 808038AA / 808091A4` 有类型表。**80C70C0E** 为 `80804C7A / 80804AF6`，含 `80809BD9 / 80809BD8` 的互指嵌入对象。两者均不是已识别的 `808084D7 / 808084E9` 效果序列。组件引擎作用尚未确认，不为其添加声音、粒子或视觉名称。

## 第二项 80C660D3

序列 80FEC02A：

- work0：class `80806CC5`，存储 start=0、duration约0.0001；唯一 `80806CC8` 粒子项为 `FFFFFFFF` 空引用。
- work1：class `80806E50`，存储 start约0.01、duration=0；节点 `+38` 指向 **80FEC027 / 80806E53**。
- 80FEC027 的 `+04 → 815BC14F / 808071E8`（材质），`+08 → 80C70F04 / 808072A2`，`+24 → 80C70F02`（type32/subtype4 头）。
- 材质815BC14F：VS815BC14D、PS815B8E9F；PS 文件纹理 t2→80C23E14。

这是固定字段及目标 package class 的证据；尚未验证 `80806E50` 的原消费者，因此不把该分支称作电弧、球壳、贴花或声音。

## 第三项 80B3AC18

序列80F81C6F只有一个 work，class `80808880`、start=duration=0，其节点 `+74 → 80B3AB67 / 80809C0F`。该字段的实体创建消费者尚未执行；目前称为**序列中的实体 tag 引用**。

嵌套实体80B3AB67资源数组为 `[815B8EAA,80C70B84,80B3AB66,815B8EA9]`。序列80B3AB66有1 flow / 2 work：

- work0：class `808093C3`，start=0、duration=3.5；保留原字节与类型数据，未解释其 VM 行为。
- work1：class `80806E50`，start=duration=0，节点 `+38 → 80FDBFB7 / 80806E53`。
- 80FDBFB7 的 `+04 → 815B8EAB / 808071E8`、`+08 → 80C70F04`、`+24 → 80C70F02`，与前一分支的112字节结构一致；首 word 分别为6与1，语义未确认。
- 材质815B8EAB：VS815B8EAE、PS815B8EAC；PS纹理 t2→80C2293C、t3→80C22939、t4→80C70DC5、t5→80C70F17。

本轮在这一层停止，未把引用当作已经执行的派生实体。

## 与现有候选的关系

- 80BFB150确实拥有80F2F014，work2确实引用80F2F00E，与此前已审计的候选链一致；这仍不证明真实技能启动它。
- 在本轮解出的资源、粒子程序/材质/layout中，未找到球壳候选 `80BC051A/work2 → 80FC707E → 80BFB111 / 80FC7095 / 80FDBE61` 的相同引用。
- 815B8EAB 的 t4 与球壳材质共用文件纹理 **80C70DC5**；这只证明全局纹理复用，不能把两个 work、几何、发射器或技能事件合并。
- 负结论只适用于已解的有限静态路径，未排除动态参数、未解组件或其他分支。

## 声音应单独记录

同一 category/default 在来源表另一根 `+80` 选择 **80BF4EB2**，而三个实体来自 `+98`。这条音频路径由此前原回调审计识别，**不是三个实体的资源成员**。

本轮读取80BF4EB2：`+14 → 80BF4EB1`（type26/subtype5）。payload 有原 `BKHD / HIRC` 签名，BKHD bank ID与外部资源 word8及 package reference一致；HIRC保存71个有边界的对象记录。`+18` 的 `80800014` 列表有29项，目标全部为type26/subtype6。已保留对象原kind/ID、media tag和偏移，不解释具体声音，也未播放、解码或声称29个文件会同时播放。

## 复跑与边界

`python tools/destiny_skill_assets/audit_selected_effect_entities.py` 重新生成 audit.json、source_manifest.json 和本报告。新资源原始文件与提取元数据位于 raw/；plan_all_new_extractions.txt可配合既有read_tags.ps1重新提取。工具只使用本地原始资源与SQLite package index，保留SHA及源偏移。

尚未确认：两类新work字段的原消费者、组件语义、flow/work实际调度、真实手雷的表/category/material输入、完整动态引用与音频事件选择。**未改src、未构建JAR、未安装或运行移植特效。**
'''
    (DEST/'同列效果实体内容.md').write_text(report,encoding='utf-8')
    print(json.dumps(dict(entities=len(entities),nested_entities=1,sequences=len(graphs),work=len(work),new_extractions=len(list((DEST/'raw').glob('*.bin'))),ready_to_port=False)))


if __name__=='__main__':main()
