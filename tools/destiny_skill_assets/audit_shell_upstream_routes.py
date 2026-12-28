"""Bounded source-only reverse-reference audit for build-86657 shell candidates.

Only writes analysis/shell_routes. Package metadata is not a reverse-reference
index. Literal matches are classified separately from checked typed structures.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import hashlib
import json
import sqlite3
import struct
from pathlib import Path

from grenade_vfx import ROOT, OUT, DEFAULT_OUT, array, ptr, sequence, u32

SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
DEST = SOURCE / 'analysis/shell_routes'
FOLDERS = (DEST/'raw', SOURCE/'raw', OUT/'raw', DEFAULT_OUT/'raw',
           SOURCE/'analysis/selected_entities/raw', SOURCE/'analysis/native_selection/raw')
TARGETS = ('80BC051A', '80FC707E')
OWNERS = ('80B80DE1','80B81AC8','80C191F8','80C1940D','81A698C4')
INPUTS = {}


def sha(data): return hashlib.sha256(data).hexdigest()


def write(name, value):
    (DEST/name).write_text(json.dumps(value, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')


def database():
    path=DEFAULT_OUT/'package_index.sqlite3'
    db=sqlite3.connect(f'file:{path.as_posix()}?mode=ro', uri=True)
    entries={f'{r[0]:08X}':dict(tag=f'{r[0]:08X}', package_class=f'{r[1]:08X}',
        type=r[2], subtype=r[3], bytes=r[4], package=r[5], entry_index=r[6])
        for r in db.execute('select hash,class,type,subtype,size,package,entry_index from entries')}
    return db,entries


def inventory(entries):
    files={}
    for folder in FOLDERS:
        for path in sorted(folder.glob('????????.bin')):
            tag=path.stem.upper()
            if tag in entries: files.setdefault(tag, []).append(path)
    return files


def classify(data, meta, offset, target):
    if target==meta['tag']:
        return dict(role='same-resource owner/header literal', typed_reference_verified=False)
    if meta['package_class']=='80809C0F':
        try:
            rows=list(array(data, 0x10, 12, 0x80809C04))
            if offset in rows:
                return dict(role='entity typed resource array member', typed_reference_verified=True,
                    array_field_offset=0x10, array_schema='80809C04', stride=12,
                    array_index=rows.index(offset), pointer_field=0x18,
                    array_header_offset=ptr(data, 0x18))
        except (ValueError, struct.error): pass
    if meta['package_class']=='80809C36':
        try:
            graph=sequence(meta['tag'],data,{})
            if graph:
                for node in graph['work']:
                    for particle in node['particle_systems']:
                        if particle['offset']==offset and particle['tag']==target:
                            return dict(role='sequence typed particle-array member',
                                typed_reference_verified=True, work_index=node['index'],
                                node_offset=node['node_offset'], node_class=node['node_class'],
                                array_field_offset=node['node_offset']+0x40,
                                array_schema='80806CC8', stride=24)
        except (ValueError, struct.error): pass
    if meta['package_class']=='80808BCD':
        try:
            for field in (0x80,0x98,0xB0):
                for category in array(data,field,24,0x80808BD5):
                    for material in array(data,category+8,32,0x80808BD7):
                        rows=list(array(data,material+8,4,0x80800014))
                        if offset in rows:
                            return dict(role='effect table typed tag-list member',
                                typed_reference_verified=True,root_field=field,
                                category_row=category,category_raw=u32(data,category),
                                material_row=material,material_key=f'{u32(data,material):08X}',
                                suppress_material_defaults=data[material+0x18],
                                array_schema='80800014',array_field_offset=material+8,
                                array_index=rows.index(offset))
        except (ValueError, struct.error): pass
    if meta['package_class']=='80808BCB':
        try:
            for field in (0x30,0x48,0x60):
                for category in array(data,field,24,0x80808BDB):
                    rows=list(array(data,category+8,4,0x80800014))
                    if offset in rows:
                        return dict(role='material default typed tag-list member',
                            typed_reference_verified=True,root_field=field,
                            category_row=category,category_raw=u32(data,category),
                            array_schema='80800014',array_field_offset=category+8,
                            array_index=rows.index(offset))
        except (ValueError, struct.error): pass
    return dict(role='unclassified literal; not accepted as a binding',typed_reference_verified=False)


def scan(targets,name):
    DEST.mkdir(parents=True,exist_ok=True)
    db,entries=database(); files=inventory(entries)
    patterns={tag:bytes.fromhex(tag)[::-1] for tag in targets}
    matches=[]; manifest=[]; counts=collections.Counter()
    for tag,paths in sorted(files.items()):
        data=paths[0].read_bytes(); digest=sha(data); meta=entries[tag]
        if len(data)!=meta['bytes']: raise ValueError(f'{tag}: indexed size differs')
        for duplicate in paths[1:]:
            if sha(duplicate.read_bytes())!=digest: raise ValueError(f'{tag}: source copies differ')
        manifest.append(dict(tag=tag,sha256=digest,bytes=len(data),
            package_class=meta['package_class'],paths=[p.relative_to(ROOT).as_posix() for p in paths]))
        counts[meta['package_class']]+=1
        for target,pattern in patterns.items():
            start=0
            while (offset:=data.find(pattern,start))>=0:
                start=offset+1
                matches.append(dict(source=tag,target=target,offset=offset,aligned4=offset%4==0,
                    source_sha256=digest,source_path=paths[0].relative_to(ROOT).as_posix(),
                    source_metadata=meta,context_offset=max(0,offset-16),
                    context_hex=data[max(0,offset-16):offset+20].hex(),
                    **classify(data,meta,offset,target)))
    # Full selected-path digest manifest makes the negative scan scope reviewable.
    manifest_name=name+'_sources.json'
    write(manifest_name,manifest)
    result=dict(build=86657,targets=targets,scope_folders=[p.relative_to(ROOT).as_posix() for p in FOLDERS],
        distinct_tag_count=len(files),scanned_bytes=sum(r['bytes'] for r in manifest),
        class_counts=dict(counts),matches=matches,
        manifest_path=manifest_name,manifest_sha256=sha((DEST/manifest_name).read_bytes()),
        package_index=dict(path=(DEFAULT_OUT/'package_index.sqlite3').relative_to(ROOT).as_posix(),
            sha256=sha((DEFAULT_OUT/'package_index.sqlite3').read_bytes()),
            contains_reference_index=False),
        actual_skill_event_verified=False,ready_to_port=False)
    write(name+'.json',result)
    print(json.dumps(dict(scanned=len(files),bytes=result['scanned_bytes'],matches=len(matches),
        nonself=[{k:r[k] for k in ('source','target','offset','role','typed_reference_verified')}
                 for r in matches if r['source']!=r['target'] and r['role']!='unclassified literal; not accepted as a binding']),ensure_ascii=False))


def plan_tables():
    DEST.mkdir(parents=True,exist_ok=True)
    db,entries=database();existing=inventory(entries)
    tables=[row for row in entries.values() if row['package_class']=='80808BCD']
    assert len(tables)==438 and sum(r['bytes'] for r in tables)==1311956
    missing=sorted(r['tag'] for r in tables if r['tag'] not in existing)
    (DEST/'plan_effect_tables.txt').write_text('\n'.join(missing)+'\n',encoding='ascii')
    write('effect_table_index_scope.json',dict(package_class='80808BCD',
        scope='All 438 metadata-indexed old-build effect selection tables; no whole-package payload scan.',
        indexed_tables=sorted(tables,key=lambda r:r['tag']),existing_tables=len(tables)-len(missing),
        missing_tables=missing,total_bytes=sum(r['bytes'] for r in tables)))
    print(json.dumps(dict(effect_tables=len(tables),missing=len(missing),bytes=sum(r['bytes'] for r in tables))))


def raw(tag,entries):
    for folder in FOLDERS:
        path=folder/(tag+'.bin')
        if path.exists():
            data=path.read_bytes()
            assert len(data)==entries[tag]['bytes']
            INPUTS[tag]=dict(path=path.relative_to(ROOT).as_posix(),sha256=sha(data),
                bytes=len(data),metadata=entries[tag])
            return data
    raise FileNotFoundError(tag)


def table(data,field,stride,schema):
    rows=list(array(data,field,stride,schema))
    return dict(field_offset=field,count=len(rows),stride=stride,schema=f'{schema:08X}',
        header_offset=ptr(data,field+8) if rows else None,rows=rows)


def component_pair(tag,entries):
    data=raw(tag,entries)
    assert entries[tag]['package_class']=='80809C36'
    assert struct.unpack_from('<Q',data)[0]==len(data)
    instance,definition=ptr(data,16),ptr(data,24)
    def prefix(offset):
        assert u32(data,offset)==int(tag,16)
        return dict(offset=offset,allocation_marker=f'{u32(data,offset-4):08X}',
            header_type=f'{u32(data,offset+4):08X}',
            paired_object_offset=struct.unpack_from('<Q',data,offset+8)[0],
            bytes_with_allocation_marker=data[offset-4:offset+16].hex())
    i,d=prefix(instance),prefix(definition)
    assert i['paired_object_offset']==definition and d['paired_object_offset']==instance
    assert i['allocation_marker']==d['header_type'] and d['allocation_marker']==i['header_type']
    return dict(tag=tag,instance=i,definition=d,reciprocal_object_offsets_verified=True)


def fixed_component_field(tag,target,offset,enclosing,entries):
    data=raw(tag,entries);pair=component_pair(tag,entries)
    assert u32(data,offset)==int(target,16) and u32(data,enclosing)==int(tag,16)
    peer=struct.unpack_from('<Q',data,enclosing+8)[0]
    assert 0<=peer<len(data)-16 and u32(data,peer)==int(tag,16)
    assert struct.unpack_from('<Q',data,peer+8)[0]==enclosing
    return dict(source=tag,target=target,source_offset=offset,
        target_metadata=entries[target],source_sha256=sha(data),component_pair=pair,
        enclosing_object=dict(offset=enclosing,header_type=f'{u32(data,enclosing+4):08X}',
            paired_object_offset=peer,paired_header_type=f'{u32(data,peer+4):08X}'),
        field_relative_to_enclosing=offset-enclosing,
        field_relative_to_root_definition=offset-pair['definition']['offset'],
        reference_hex=data[offset:offset+4].hex(),
        context_offset=offset-16,context_hex=data[offset-16:offset+20].hex(),
        stored_reference_bytes_and_enclosing_object_verified=True,
        native_field_consumer_checked_in_this_audit=False,
        actual_event_applicability_verified=False)


def entity(tag,entries):
    data=raw(tag,entries);assert entries[tag]['package_class']=='80809C0F'
    assert struct.unpack_from('<Q',data)[0]==len(data)
    array_info=table(data,16,12,0x80809C04)
    resources=[]
    for index,offset in enumerate(array_info['rows']):
        target=f'{u32(data,offset):08X}'
        assert entries[target]['package_class']=='80809C36'
        resources.append(dict(index=index,offset=offset,target=target,metadata=entries[target],
            reference_hex=data[offset:offset+4].hex(),typed_resource_array_member_verified=True))
    return dict(tag=tag,metadata=entries[tag],sha256=sha(data),name_hash=f'{u32(data,8):08X}',
        resource_array=array_info,resources=resources,actual_entity_creation_verified=False)


def selection_tables(entries,owners):
    summaries=[];matches=[];totals=collections.Counter()
    for meta in sorted(entries.values(),key=lambda r:r['tag']):
        if meta['package_class'] not in ('80808BCD','80808BCB'):continue
        tag=meta['tag'];data=raw(tag,entries)
        assert struct.unpack_from('<Q',data)[0]==len(data)
        effect=meta['package_class']=='80808BCD'
        roots=[]
        for field in ((0x80,0x98,0xB0) if effect else (0x30,0x48,0x60)):
            categories=table(data,field,24,0x80808BD5 if effect else 0x80808BDB)
            category_rows=[]
            for category in categories['rows']:
                materials=table(data,category+8,32,0x80808BD7)['rows'] if effect else [category]
                material_rows=[]
                for material in materials:
                    tags=table(data,material+8,4,0x80800014)
                    row=dict(offset=material,tag_array=tags,
                        ordered_tags=[f'{u32(data,o):08X}' for o in tags['rows']])
                    if effect:
                        row.update(material_key=f'{u32(data,material):08X}',
                            suppress_material_defaults_byte=data[material+0x18])
                    for index,offset in enumerate(tags['rows']):
                        target=f'{u32(data,offset):08X}'
                        if target in owners:
                            matches.append(dict(table=tag,package_class=meta['package_class'],
                                source_sha256=sha(data),root_field=field,category_row=category,
                                category_byte=data[category],category_raw_u32=u32(data,category),
                                material_row=material if effect else None,
                                material_key=f'{u32(data,material):08X}' if effect else None,
                                tag_list=tags,target_index=index,target_offset=offset,target=target,
                                ordered_tags=[f'{u32(data,o):08X}' for o in tags['rows']],
                                typed_list_member_verified=True,actual_skill_event_verified=False))
                    totals[('effect' if effect else 'material')+'_tag_slots']+=len(tags['rows'])
                    material_rows.append(row)
                category_rows.append(dict(offset=category,category_byte=data[category],
                    category_raw_u32=u32(data,category),material_rows=material_rows))
            roots.append(dict(**categories,categories=category_rows))
        summaries.append(dict(tag=tag,metadata=meta,source_sha256=sha(data),roots=roots))
        totals['effect_tables' if effect else 'material_defaults']+=1
    assert totals['effect_tables']==438 and totals['material_defaults']==102
    return dict(scope='All indexed 80808BCD tables, all three roots; all 80808BCB material defaults, all three roots.',
        checked_owners=list(owners),counts=dict(totals),tables=summaries,matches=matches,
        native_selection_executed_in_this_audit=False,actual_live_inputs_verified=False)


def audit():
    db,entries=database()
    final=json.loads((DEST/'final_scan.json').read_text(encoding='utf-8'))
    manifest=(DEST/final['manifest_path']).read_bytes()
    assert sha(manifest)==final['manifest_sha256']
    source_manifest=json.loads(manifest)
    known_sources={r['tag']:r for r in source_manifest}
    # Refresh the source bytes of every literal hit used by the canonical scan.
    for match in final['matches']:
        data=raw(match['source'],entries)
        assert sha(data)==match['source_sha256']
        assert data[match['offset']:match['offset']+4]==struct.pack('<I',int(match['target'],16))
    particle_links=[r for r in final['matches'] if r['target']=='80FC707E' and
        r['role']=='sequence typed particle-array member']
    assert len(particle_links)==6
    graphs=[]
    for link in particle_links:
        tag=link['source'];data=raw(tag,entries);graph=sequence(tag,data,{})
        node=graph['work'][link['work_index']]
        assert any(r['tag']=='80FC707E' and r['offset']==link['offset'] for r in node['particle_systems'])
        graphs.append(dict(tag=tag,component_pair=component_pair(tag,entries),
            shell_work=node,flow=graph['flow'],work_count=len(graph['work']),
            stored_timing_is_not_particle_lifetime=True,native_scheduling_checked_in_this_audit=False))
    candidate_path=SOURCE/'analysis/candidate_reference_inventory.json'
    candidates=json.loads(candidate_path.read_text(encoding='utf-8'))['sequences']
    assert len(candidates)==20
    candidate_checks=[]
    for item in candidates:
        data=raw(item['tag'],entries);assert sha(data)==item['sha256']
        graph=sequence(item['tag'],data,{})
        links=[dict(work=n['index'],offset=p['offset'],target=p['tag']) for n in graph['work']
            for p in n['particle_systems'] if p['tag']=='80FC707E']
        candidate_checks.append(dict(tag=item['tag'],sha256=sha(data),shell_particle_links=links))
    fields=[fixed_component_field('80BC3136','80B80DC5',0x19D8,0x1970,entries),
        fixed_component_field('80BC3146','80B80DE1',0xC10,0xA90,entries),
        fixed_component_field('80BC3146','80BFB0ED',0xC70,0xC38,entries)]
    assert fields[1]['field_relative_to_root_definition']==0x180
    owners=list(OWNERS)
    extra_path=DEST/'extra_sequence_scan.json'
    if extra_path.exists():
        extra=json.loads(extra_path.read_text(encoding='utf-8'))
        assert sha((DEST/extra['manifest_path']).read_bytes())==extra['manifest_sha256']
        extra_entities=[r for r in extra['matches'] if r['target']=='80B8101A' and
            r['role']=='entity typed resource array member']
        for match in extra_entities:
            data=raw(match['source'],entries)
            assert sha(data)==match['source_sha256']
            assert u32(data,match['offset'])==0x80B8101A
            assert match['offset'] in array(data,16,12,0x80809C04)
        owners.extend(r['source'] for r in extra_entities)
    else:extra_entities=[]
    owners=list(dict.fromkeys(owners))
    entities=[entity(tag,entries) for tag in ('80B80DB4','80B80DC5',*owners)]
    tables=selection_tables(entries,owners)
    write('selection_table_coverage.json',tables)
    extra_metadata=[]
    for path in sorted((DEST/'raw').glob('*.json')):
        blob=path.read_bytes();record=json.loads(blob.decode('utf-8-sig'))
        meta=entries[path.stem];original=record['metadata']
        assert record['hash']==path.stem and original['Hash']['Hash32']==int(path.stem,16)
        assert original['Reference']['Hash32']==int(meta['package_class'],16)
        assert record['bytes']==original['Size']==meta['bytes']
        assert original['FileIndex']==meta['entry_index']
        assert (original['Type'],original['SubType'])==(meta['type'],meta['subtype'])
        assert _project_path(Path(record['package'])).resolve()==_project_path(Path(meta['package'])).resolve()
        extra_metadata.append(dict(path=path.relative_to(ROOT).as_posix(),sha256=sha(blob),
            metadata_identity_class_size_package_verified=True))
    assert len(extra_metadata)==429
    for tag,record in INPUTS.items():
        assert record['sha256']==known_sources[tag]['sha256']
    result=dict(schema_version=1,build=86657,scope='Source-only bounded upstream audit; canonical reverse scan and typed field validation.',
        canonical_scan=dict(path='final_scan.json',sha256=sha((DEST/'final_scan.json').read_bytes()),
            distinct_tag_count=final['distinct_tag_count'],scanned_bytes=final['scanned_bytes'],
            class_coverage={k:dict(scanned=final['class_counts'].get(k,0),
                indexed=sum(r['package_class']==k for r in entries.values()))
                for k in ('80809C0F','80809C36','80808BCD','80808BCB')}),
        twenty_candidate_sequences=dict(source=candidate_path.relative_to(ROOT).as_posix(),
            source_sha256=sha(candidate_path.read_bytes()),checked=candidate_checks),
        entities=entities,fixed_component_fields=fields,particle_reuse=graphs,
        extra_sequence_entity_owners=extra_entities,
        verified_typed_edges=[r for r in final['matches'] if r['typed_reference_verified']],
        selection_table_coverage=dict(path='selection_table_coverage.json',
            sha256=sha((DEST/'selection_table_coverage.json').read_bytes()),
            checked_owners=owners,counts=tables['counts'],owner_matches=tables['matches']),
        boundary=dict(literal_match_is_not_typed_reference=True,
            resource_owner_is_not_skill_trigger=True,
            fixed_component_field_consumer_verified=False,
            protected_original_consumer_gap_not_filled_with_assumptions=True,
            extra_owner_80B8101B_reverse_scan_beyond_typed_selection_tables_performed=False,
            full_gameplay_package_components_scanned=False,
            actual_skill_event_verified=False,native_game_execution_performed=False,
            minecraft_runtime_files_written=False,ready_to_port=False),
        unresolved=['80BC3146 definition+0x180 field native consumer and actual input/event.',
            'Upstream protected code may provide runtime values; stored pointers do not close this gap.',
            'Resource reuse owners are not an enumeration of live grenade effects.',
            'No reverse-reference claim outside the explicit raw/metadata class scopes.'])
    write('audit.json',result)
    write('source_manifest.json',dict(script=dict(path=_project_path(Path(__file__)).relative_to(ROOT).as_posix(),
        sha256=sha(_project_path(Path(__file__)).read_bytes())),
        helper_scripts=[dict(path=p.relative_to(ROOT).as_posix(),sha256=sha(p.read_bytes()))
            for p in (_project_path(ROOT/'tools/destiny_skill_assets/grenade_vfx.py'),_project_path(ROOT/'tools/destiny_skill_assets/read_tags.ps1'))],
        package_index=final['package_index'],
        extraction_metadata=extra_metadata,focused_sources=INPUTS,
        scanned_source_manifest=dict(path=final['manifest_path'],sha256=final['manifest_sha256'])))
    reuse_lines=[]
    for graph in graphs:
        tag=graph['tag'];node=graph['shell_work']
        owner_edges=[r for r in final['matches']+extra_entities if r['target']==tag and
            r['role']=='entity typed resource array member']
        owner_text='、'.join(f"`{r['source']}+0x{r['offset']:X}`" for r in owner_edges) or '本范围未查得'
        reuse_lines.append(f"| `{tag}` | {node['index']} | `0x{next(p['offset'] for p in node['particle_systems'] if p['tag']=='80FC707E'):X}` | {owner_text} |")
    report=f'''# 球壳候选：上游实体、效果表与技能绑定边界

## 本轮结论

原始资源精确连接：`80B80DC5 +0xE4 → 80BC3146`；该组件 root definition `0xA90 +0x180 = 0xC10` 存储实体 `80B80DE1`；后者 `80809C04` 资源数组第 2 项 `+0xD8 → 80BC051A`；序列 `work2` 的 `80806CC8` 粒子数组 `+0x2BC0 → 80FC707E`。第一条及后两条为类型化数组；`80BC3146+0xC10` 为已验证所属对象和原字节的固定字段，其原消费者及真实技能事件仍未闭合。

`80BC3146` definition `0xA90` 的 **allocation_marker**（`-4`）是 `8080388F`，**header_type**（`+4`）是 `80803B73`；instance `0x130` 相反。两者的配对对象偏移互相指向，未将 allocation_marker 混称 header_type。

同组件 `+0xC70 → 80BFB0ED` 属于另一嵌入对象 `0xC38/header_type 80809BD8`。球壳实体固定字段与该效果选择表是两条不同存储路径，不能用选中表内的三个同列实体替代 `+0xC10`，也不能由字段并列推出运行顺序。

## 精确复用范围

| 序列 | work | 粒子引用偏移 | 类型化实体所有者引用 |
|---|---:|---|---|
{chr(10).join(reuse_lines)}

以上 6 个序列复用同一粒子资源。表内 work 的存储 start/duration 不等于粒子生命周期；本轮没有运行序列调度器。`81A698C2` 同时包含 `80F2F00E`，这仍只是共列资源。已有 20 个候选序列均重新从 raw 解码且 SHA 与旧清单逐一一致；其中仅 `80BC051A` 精确引用 `80FC707E`。另外 5 条复用路径来自有界 raw 反查，不据此加入已证手雷效果集合。

## 效果选择表与材质默认表

按只读包索引定向选出全部 **438** 个 `80808BCD` 表，共 **1,311,956** 字节，已有 9 个，本轮提取 429 个至 `raw/`。全部解析 `+0x80 / +0x98 / +0xB0` 三根：`80808BD5` 分类数组 → `80808BD7` 材质数组 → `80800014` tag 列表；记录分类原字节、材质键、抑制标志、完整列表顺序及偏移。

同时解析全部 **102** 个 `80808BCB` 材质默认表，共 **41,324** 字节，检查 `+0x30 / +0x48 / +0x60` 三根的 `80808BDB → 80800014`。目标实体集合为 {', '.join(f'`{t}`' for t in owners)}；精确 typed 列表命中 **{len(tables['matches'])}** 条。这个结论只覆盖这些原类型的选择/默认列表，不排除组件固定字段、其它 schema 或运行时 producer 提供实体。

## 有界检索与复查

最终反查固定 6 个 raw 目录，共 **{final['distinct_tag_count']:,}** 个去重 tag、**{final['scanned_bytes']:,}** 字节；所有副本 SHA 一致、长度与只读索引一致。全量路径/类型/SHA 见 `final_scan_sources.json`，精确字节命中见 `final_scan.json`，结构化结果见 `audit.json`。包索引只有 metadata/name，没有反向引用表，因此没有把索引当作资源引用证据。新增提取 metadata 的 SHA 见 `source_manifest.json`。

原包全局实体/组件数分别为 {result['canonical_scan']['class_coverage']['80809C0F']['indexed']:,} / {result['canonical_scan']['class_coverage']['80809C36']['indexed']:,}，本轮已有 raw 覆盖 {result['canonical_scan']['class_coverage']['80809C0F']['scanned']:,} / {result['canonical_scan']['class_coverage']['80809C36']['scanned']:,}；没有宣称扫描所有 gameplay 组件。438/102 仅指上述两种表类，不是游戏全部材质。`80B8101B` 的补查止于实体所有权和这两类表，其其它上游组件固定字段未反查。完整游戏技能绑定仍未证明。

复跑：先 `--plan-tables`（只生成当前缺失清单），用 `read_tags.ps1` 提取清单；按 `final_scan.json.targets` 运行 `--targets ... --name final_scan`，另以 `--targets 80B8101A --name extra_sequence_scan` 核对其所有者，最后 `--audit`。本工具只写 `analysis/shell_routes/`。

## 尚未证明

- 固定字段 `80BC3146 definition+0x180` 的原生消费者及真实输入事件。原代码保护缺口不能由 raw 引用代替。
- 这些实体实际被创建的场合、球壳与中心电弧的现场时序、空间变换及脉冲触发条件。
- `actual_skill_event_verified=false`、`ready_to_port=false`；未启动游戏、未修改 MOD src/运行时资源、未构建 JAR。
'''
    (DEST/'球壳上游实体与效果表.md').write_text(report,encoding='utf-8')
    print(json.dumps(dict(status='passed',candidate_sequences=20,shell_reuse_sequences=len(graphs),
        owners=owners,selection_tables=tables['counts'],owner_matches=len(tables['matches']),
        actual_skill_event_verified=False),ensure_ascii=False))


if __name__=='__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('--targets',nargs='+',default=list(TARGETS))
    parser.add_argument('--name',default='literal_scan')
    parser.add_argument('--plan-tables',action='store_true')
    parser.add_argument('--audit',action='store_true')
    args=parser.parse_args()
    if args.plan_tables:plan_tables()
    elif args.audit:audit()
    else:scan([t.upper() for t in args.targets],args.name)
