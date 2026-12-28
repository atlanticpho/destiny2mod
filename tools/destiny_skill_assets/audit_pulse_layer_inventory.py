"""Recheck source candidate layers and serialized flow reachability.

Writes only analysis/layer_inventory. This is not a dispatch or GPU execution
audit. A serialized root path does not prove simultaneous work execution.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import collections
import hashlib
import json
import sqlite3
import struct
from pathlib import Path

from grenade_vfx import ROOT, DEFAULT_OUT, OUT, array, ptr, sequence, u32

SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
DEST = SOURCE / 'analysis/layer_inventory'
FOLDERS = (SOURCE / 'raw', SOURCE / 'analysis/selected_entities/raw',
           OUT / 'raw', DEFAULT_OUT / 'raw')
INPUTS = {}
PRIMARY = ('80F2F014', '80BC051A')


def sha(b):
    return hashlib.sha256(b).hexdigest()


def raw(tag):
    for folder in FOLDERS:
        path = folder / (tag + '.bin')
        if path.exists():
            b = path.read_bytes()
            INPUTS[tag] = dict(path=path.relative_to(ROOT).as_posix(),
                              bytes=len(b), sha256=sha(b))
            return b
    raise FileNotFoundError(tag)


def metadata(db, tag):
    r = db.execute('select class,type,subtype,size,package,entry_index from entries where hash=?',
                   (int(tag, 16),)).fetchone()
    assert r, tag
    return dict(tag=tag, package_class=f'{r[0]:08X}', type=r[1], subtype=r[2],
                bytes=r[3], package=r[4], entry_index=r[5])


def typed_ref(db, b, offset, role, target_class=None):
    tag = f'{u32(b, offset):08X}'
    r = dict(offset=offset, role=role, raw_hex=b[offset:offset+4].hex(),
             **metadata(db, tag))
    if target_class is not None:
        assert r['package_class'] == target_class, (tag, role)
    return r


def material(db, tag):
    b = raw(tag)
    assert metadata(db, tag)['package_class'] == '808071E8'
    stages = {}
    for name, sh, tex, const, sampler in [
        ('vs', 0x48, 0x50, 0x98, 0x88),
        ('ps', 0x2c8, 0x2d0, 0x318, 0x308),
        ('cs', 0x368, 0x370, 0x3b8, 0x3a8),
    ]:
        shader_tag = f'{u32(b,sh):08X}'
        if shader_tag in ('FFFFFFFF', '00000000'):
            continue
        shader = typed_ref(db,b,sh,'shader header')
        assert shader['type'] == 33
        payload_tag=shader['package_class']
        try:
            shader_data=raw(shader_tag)
            shader['header_sha256']=sha(shader_data)
            payload=raw(payload_tag)
            assert payload[:4]==b'DXBC' and u32(payload,24)==len(payload)
            shader.update(payload=payload_tag,payload_sha256=sha(payload))
        except FileNotFoundError as exc:
            shader.update(payload=payload_tag,dependency_not_extracted=str(exc))
        textures=[]
        for o in array(b,tex,8,0x80807211):
            r=typed_ref(db,b,o+4,'material file texture')
            assert r['type']==32
            r['slot']=u32(b,o)
            try:
                h=raw(r['tag'])
                assert struct.unpack_from('<H',h,12)[0]==0xcafe
                r.update(dxgi=u32(h,4),width=struct.unpack_from('<H',h,14)[0],
                         height=struct.unpack_from('<H',h,16)[0],
                         depth=struct.unpack_from('<H',h,18)[0],
                         layers=struct.unpack_from('<H',h,20)[0],header_sha256=sha(h))
            except FileNotFoundError as exc:
                r['dependency_not_extracted']=str(exc)
            textures.append(r)
        stages[name]=dict(shader=shader,textures=textures,
            constants=[dict(offset=o,bits=b[o:o+16].hex(),value=list(struct.unpack_from('<4f',b,o)))
                       for o in array(b,const,16,0x80800090)],
            samplers=[typed_ref(db,b,o,'material sampler')
                      for o in array(b,sampler,16,0x808073f3)])
    return dict(tag=tag,sha256=sha(b),raw_pipeline_state=f'{u32(b,0x20):08X}',
                stages=stages,original_live_render_pass_or_blend_verified=False)


def program(db,tag):
    b=raw(tag)
    assert metadata(db,tag)['package_class']=='80806E2C'
    defaults=[list(struct.unpack_from('<4f',b,o)) for o in array(b,8,16,0x80800090)]
    flat=[x for row in defaults for x in row]
    descriptors={}
    for name,offset in [('normalized_age',0),('lifetime',0x0a),('rate',0x14),
                        ('shape_parameter',0x1a),('speed',0x1e),('burst',0x20),
                        ('capacity',0x22),('age_accumulator',0x54)]:
        bank,scalar=b[0x80+offset:0x82+offset]
        descriptors[name]=dict(program_offset=0x80+offset,bank=bank,scalar=scalar,
            register=scalar//4,lane='xyzw'[scalar%4],
            static_default=flat[scalar] if bank==6 and scalar<len(flat) else None)
    return dict(tag=tag,sha256=sha(b),stage_byte_counts=list(struct.unpack_from('<8H',b,0x70)),
        position_selector=b[0x115],velocity_selector=b[0x116],descriptors=descriptors,
        defaults_are_not_evaluated_emitter_or_particle_inputs=True,
        original_vm_executed_in_this_audit=False)


def particle(db,tag):
    b=raw(tag)
    assert metadata(db,tag)['package_class']=='80806E28'
    refs={}
    for role,o in [('program',0),('compute_04',4),('compute_08',8),('compute_10',16),
                   ('material',20),('layout',24)]:
        target=f'{u32(b,o):08X}'
        if target in ('FFFFFFFF','00000000'):
            refs[role]=dict(tag=target,offset=o,empty=True)
        else:
            refs[role]=typed_ref(db,b,o,role)
            refs[role]['empty']=False
    result=dict(tag=tag,sha256=sha(b),references=refs,
        has_compute_shader_references=any(not refs[k]['empty'] for k in ('compute_04','compute_08','compute_10')))
    result['program']=program(db,refs['program']['tag'])
    result['material']=material(db,refs['material']['tag'])
    return result


def graph_paths(g):
    """Enumerate serialized child paths, without inferring scheduler semantics."""
    paths=collections.defaultdict(list)
    def visit(kind,index,path):
        key=('flow' if kind==0 else 'work',index)
        assert key not in path, ('cycle',g['tag'],key)
        p=path+[key]
        if kind==1:
            paths[index].append([dict(group=x,index=y) for x,y in p])
            return
        for child in g['flow'][index]['children']:
            visit(child['kind'],child['index'],p)
    if g['flow']:
        visit(0,0,[])
    return paths


def sequence_record(db,tag,include_layers=True):
    b=raw(tag)
    assert metadata(db,tag)['package_class']=='80809C36'
    g=sequence(tag,b,metadata(db,tag))
    assert g is not None
    paths=graph_paths(g)
    groups=[]
    for n in g['flow']:
        # These bytes expose all observed fixed-prefix values. The unknown words
        # and the common node class do not prove parallel or mutually exclusive execution.
        start=n['node_offset']
        groups.append(dict(**n,fixed_prefix_hex=b[start:start+0x68].hex(),
            interpretation='Serialized child list only; branch/simultaneity consumer not executed'))
    works=[]
    for n in g['work']:
        r=dict(**n,root_paths=paths.get(n['index'],[]),
            serialized_root_reachable=bool(paths.get(n['index'])),particles=[],
            fixed_prefix_hex=b[n['node_offset']:n['node_offset']+0x80].hex(),
            additional_references=[])
        if n['node_class']=='80806E50':
            ref=typed_ref(db,b,n['node_offset']+0x38,
                'observed fixed work field +38','80806E53')
            target=raw(ref['tag'])
            assert len(target)==112
            ref.update(source_sha256=sha(target),raw_hex=target.hex(),
                       native_consumer_or_visual_role_verified=False)
            ref['parameter_resource_references']=[typed_ref(db,target,o,role)
                for o,role in [(4,'material'),(8,'808072A2'),(0x24,'type32/subtype4')]]
            ref['material']=material(db,ref['parameter_resource_references'][0]['tag'])
            r['additional_references'].append(ref)
        if n['node_class']=='80808880':
            ref=typed_ref(db,b,n['node_offset']+0x74,
                'observed fixed work field +74','80809C0F')
            ref['actual_entity_creation_verified']=False
            r['additional_references'].append(ref)
        for p in n['particle_systems']:
            if p['empty']:
                continue
            assert u32(b,p['offset'])==int(p['tag'],16)
            pr=particle(db,p['tag']) if include_layers else dict(tag=p['tag'])
            r['particles'].append(dict(sequence_reference_offset=p['offset'],**pr))
        works.append(r)
    counts=dict(flow=len(groups),work=len(works),particle_work=sum(bool(n['particles']) for n in works),
        particle_references=sum(len(n['particles']) for n in works),
        screen_work=sum('screen_effect' in n for n in works),
        light_class_work=sum(n['node_class']=='80806F48' for n in works),
        serialized_root_reachable_work=sum(n['serialized_root_reachable'] for n in works))
    return dict(tag=tag,sha256=sha(b),definition_offset=g['definition_offset'],
        flow=groups,work=works,counts=counts,root_index=0,
        root_index_is_structural_audit_entry=True,original_entry_index_consumer_executed=False,
        mutual_exclusion_or_simultaneity_verified=False,
        original_skill_event_or_live_execution_verified=False)


def entity_owned_sequence(db,entity_tag,sequence_tag):
    b=raw(entity_tag)
    assert metadata(db,entity_tag)['package_class']=='80809C0F'
    rows=list(array(b,16,12,0x80809C04))
    matches=[o for o in rows if u32(b,o)==int(sequence_tag,16)]
    assert len(matches)==1
    return dict(entity=entity_tag,entity_sha256=sha(b),resource_array_field=16,
        resource_reference_offset=matches[0],sequence=sequence_tag,
        typed_ownership_verified=True,actual_instance_creation_verified=False)


def priority_layers(records):
    """Names are evidence labels, deliberately not asserted Destiny layer names."""
    choices=[('80F2F014',3,'core-sheet candidate',
        'Material 80FDA820 matches the separately inventoried additive core-sheet material; current program is 80F2F000, not shared-sequence 80C23FD5.'),
        ('80F2F014',0,'burst-particle candidate',
        'Separate particle system under the same particles flow as work2; source program has burst descriptor bank2 scalar19 and shape selector2.'),
        ('80F2F014',5,'electric-sheet candidate',
        'Separate original particle/program/material; four texture slots include 80C23F9F and 80C23FC1. Visual identity requires source shader rendering.'),
        ('80F2F014',1,'long-lived particle candidate',
        'Same particles flow, stored start .01 and duration2; distinct particle/program/material, not a second instance of work2.'),
        ('80F2F014',8,'volume-material candidate',
        'Source material 80FEA2EA; graphics/scene inputs require further shader audit.'),
        ('80F2F014',9,'multi-target-material candidate',
        'Source material 80FEA761 corresponds to separately audited four-MRT shader family; final composition not established.'),
        ('80BC051A',3,'shell-sequence companion candidate',
        'Same serialized flow1 child list as shell work2, distinct quad layout80C70B97 and material80FC7092.'),
        ('80BC051A',4,'shell-sequence GPU-particle candidate',
        'Same serialized flow1 list as shell work2, delayed stored start .033; three compute shader references require GPU simulation.')]
    result=[]
    for tag,index,label,note in choices:
        rec=records[tag]['work'][index]
        result.append(dict(sequence=tag,work_index=index,evidence_label=label,note=note,
            root_paths=rec['root_paths'],stored_start=rec['start_seconds'],stored_duration=rec['duration_seconds'],
            particle_program_material=[dict(particle=p['tag'],program=p['references']['program']['tag'],
                material=p['references']['material']['tag'],layout=p['references']['layout']['tag'],
                has_compute_shader_references=p['has_compute_shader_references']) for p in rec['particles']],
            original_visual_role_verified=False,original_live_work_activation_verified=False))
    return result


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    db=sqlite3.connect(f'file:{(DEFAULT_OUT/"package_index.sqlite3").as_posix()}?mode=ro',uri=True)
    records={tag:sequence_record(db,tag) for tag in PRIMARY}
    existing=json.loads((SOURCE/'analysis/candidate_reference_inventory.json').read_text('utf-8'))
    pool=[sequence_record(db,g['tag'],include_layers=False) for g in existing['sequences']]
    # The complete stored root selected entity list is context, not an extra particle layer count.
    sibling_entities=[entity_owned_sequence(db,e,s) for e,s in [
        ('80BFB150','80F2F014'),('80C660D3','80FEC02A'),('80B3AC18','80F81C6F'),
        ('80B3AB67','80B3AB66')]]
    sibling_sequences=[sequence_record(db,tag,include_layers=False) for tag in ('80FEC02A','80F81C6F','80B3AB66')]
    priorities=priority_layers(records)
    result=dict(schema_version=1,build='86657.20.08.23.1800.d2_rc',
        scope='Rechecked source byte references and serialized child paths; no original dispatch or GPU execution.',
        current_html_selected_layers=[dict(sequence='80F2F014',work_index=2,particle='80F2F00E'),
                                      dict(sequence='80BC051A',work_index=2,particle='80FC707E')],
        primary_sequences=records,priority_missing_candidates=priorities,
        candidate_pool=[dict(tag=g['tag'],sha256=g['sha256'],counts=g['counts'],
            all_work_reachable_from_serialized_root=g['counts']['serialized_root_reachable_work']==g['counts']['work']) for g in pool],
        selected_entity_ownership=sibling_entities,sibling_sequences=sibling_sequences,
        composition_boundaries=dict(
            same_flow_sibling_reference_does_not_prove_simultaneous_execution=True,
            no_serialized_work_is_called_mutually_exclusive_without_consumer_evidence=True,
            primary_sequences_are_not_merged_into_one_original_event=True,
            all_candidate_pool_sequences_are_not_grenade_layers=True,
            original_skill_dispatch_verified=False,original_visual_role_verified=False,
            original_pulse_timing_verified=False,minecraft_runtime_export_performed=False),
        tool=dict(path=_project_path(Path(__file__)).relative_to(ROOT).as_posix(),sha256=sha(_project_path(Path(__file__)).read_bytes())))
    observed=[]
    for texture,shape,sequence_tag,work in [
        ('80C709F4','Visible source PNG shows multiple narrow branching lightning strokes.', '80F2F014',3),
        ('80C23F9F','Visible source PNG shows a dense branching electrical/cloud-like network.', '80F2F014',5)]:
        path=SOURCE/'textures'/f'{texture}.png'
        observed.append(dict(texture=texture,source_preview=path.relative_to(ROOT).as_posix(),
            png_sha256=sha(path.read_bytes()),sequence=sequence_tag,work_index=work,
            observation=shape,observation_method='Direct visual inspection of existing original texture preview',
            original_final_visual_role_or_attachment_verified=False))
    result['texture_morphology_observations']=observed
    (DEST/'inventory.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    (DEST/'source_manifest.json').write_text(json.dumps(INPUTS,indent=2)+'\n',encoding='utf-8')
    make_report(result)
    print(json.dumps(dict(primary_counts={k:v['counts'] for k,v in records.items()},source_files=len(INPUTS),
                          priority_candidates=len(priorities),runtime_export_performed=False),indent=2))


def make_report(result):
    lines=['# 原版候选层与 flow 连通盘点（86657）','',
        '现 HTML 只选择了两项粒子系统，不能代表原版完整爆炸。此报告重新读取源字节、校验 package class、数组头与引用偏移；没有执行原技能、调度器或 GPU 粒子程序。','',
        '## 组合边界','',
        '- 80F2F014：root flow0 存储 flow1（particles）、flow2（screen）、flow3→flow4（misc）、flow5→flow6（light）的引用。flow1 下 work0–14 共有17个粒子引用，flow4 下 work17–21另有5个。','- 80BC051A：root flow0 存储 work0/1 与 flow1；flow1 下 work2（现球壳）、work3、work4为同一个有类型 children 数组的成员。','- 同一 root 可达和同一 children 数组只证明序列结构；尚不能证明同时激活、并行、顺序或互斥。所有 flow 的 node class均为808093D6，不足以推定调度。','- 两个主序列之间的真实共同事件尚未确认，不能把两者的层数直接宣称为原手雷每次脉冲的层数。20个已提取候选序列包含共享/其他分支，不能全部叠加。','',
        '## 优先补充候选','',
        '|序列/work|particle|program|material|证据标签|','|---|---|---|---|---|']
    for r in result['priority_missing_candidates']:
        for p in r['particle_program_material']:
            lines.append(f"|{r['sequence']}/{r['work_index']}|{p['particle']}|{p['program']}|{p['material']}|{r['evidence_label']}|")
    lines+=['','这些标签用于排序研究任务，均不是已经确认的原版视觉名称。work3的核心薄片标签来自材质复用，必须使用本序列程序80F2F000；不能复用早期共享序列80C23FD5的宿主参数。','',
        '## 两个主序列完整 work 清单','',
        '|序列/work|类型|根路径|存储 start/duration|particle → program → material|','|---|---|---|---|---|']
    for tag,g in result['primary_sequences'].items():
        for w in g['work']:
            paths=[' → '.join(('F' if k['group']=='flow' else 'W')+str(k['index']) for k in p) for p in w['root_paths']]
            refs=[' → '.join([p['tag'],p['references']['program']['tag'],p['references']['material']['tag']])+(' [compute]' if p['has_compute_shader_references'] else '') for p in w['particles']]
            if 'screen_effect' in w:refs.append('screen '+w['screen_effect']['tag'])
            lines.append(f"|{tag}/{w['index']}|{w['node_class']}|{'<br>'.join(paths)}|{w['start_seconds']:.8g}/{w['duration_seconds']:.8g}|{'<br>'.join(refs) or '未命名工作项'}|")
    lines+=['','## 同列实体与另一路径','',
        '80BFB0ED/category1/default54FC684B的原列表另有80C660D3与80B3AC18。它们分别拥有80FEC02A与80F81C6F；后者工作项另存80B3AB67实体引用，而80B3AB67拥有80B3AB66。已校验这四组实体资源数组中的序列所有权。','',
        '80FEC02A与80B3AB66的80806E50 work不是80806CC5粒子工作项；先前审计见 [同列效果实体内容](../selected_entities/同列效果实体内容.md)。本轮不把它们命名为闪电、贴花或另一球壳。','',
        '## 机器清单与复跑','',
        '- [inventory.json](inventory.json)：每条 root 路径、全部 work、每项粒子 program/material/layout、compute引用、材质VS/PS/CS及贴图槽、原始程序描述符。','- [source_manifest.json](source_manifest.json)：所有读取文件的路径、字节数与SHA256。','- 复跑：`python tools/destiny_skill_assets/audit_pulse_layer_inventory.py`。','',
        '所有输出仅在analysis/layer_inventory。原HTML冻结目录、src、JAR及Minecraft资源未修改。原技能触发、真实work组合/脉冲时序、附着/世界变换、完整渲染合成及第一人称后处理仍未确认。','']
    (DEST/'原版候选层完整清单.md').write_text('\n'.join(lines),encoding='utf-8')


if __name__=='__main__':
    main()
