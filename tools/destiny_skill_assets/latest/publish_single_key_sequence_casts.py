"""Install three source-bound sequence casts without promoting gameplay acceptance."""
import argparse
import collections
import copy
import json
from pathlib import Path
import shutil
from collect_named_melee_actions import ROOT, EV, ref, save

PROFILES={2028772231:(74,40),2625980631:(75,45),4260353955:(76,77)}


def need(value,message):
    if not value:raise ValueError(message)


def write(path,value):path.write_text(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf8')


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--conversion',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    out=a.out.resolve();out.mkdir(parents=True,exist_ok=False);d=json.loads(a.conversion.read_bytes());need(len(d['clips'])==3 and not d['failures'],'Sequence conversion incomplete')
    coverage=EV/'coverage.json';matrix=EV/'coverage.md';shutil.copy2(coverage,out/'previous_coverage.json');shutil.copy2(matrix,out/'previous_coverage.md')
    rows=json.loads(coverage.read_bytes());others=copy.deepcopy([r for r in rows if r['inventory_hash']not in PROFILES]);installed=[]
    version=json.loads(Path(d['clips'][0]['runtime']['path']).read_bytes())['source_version']
    for entry in d['clips']:
        source=Path(entry['runtime']['path']);need(ref(source)==entry['runtime'],'Conversion changed');data=json.loads(source.read_bytes());inventory=data['inventory_hash'];action,duration=PROFILES[inventory]
        need(data['source_version']==version and data['target_scope']=='body' and data['source_coverage']['primary_counts']==[72,72,72]and data['length_ticks']==duration,'Unexpected source scope/range')
        target=ROOT/'src/main/resources/assets/destiny2mod/guardian_animations'/source.name
        need(not target.exists()or ref(target)['sha256']==entry['runtime']['sha256'],'Refuse overwriting edited animation');shutil.copy2(source,target)
        row,=[r for r in rows if r['inventory_hash']==inventory];need(row['mod_status']=='missing','Unexpected existing gameplay')
        row.update(native_binding='named_unique_wrapper_typed_sequence_single_actor_action_key',extracted=True,converted=True,integrated=True,
            native_animation_hash=data['source_clip'],native_animation_hashes=[data['source_clip']],integrated_native_animation_hashes=[data['source_clip']],
            animation_requirement='conditional_native_full_body_cast_integrated',animation_only_available=True,configuration_available=True,runtime_available=False,gameplay_implemented=False,
            source_version=version,source_view=None,source_phase=None,target_view='tp',target_scope='body',configured_source_rig_hash='80C3AC72',source_skeleton_hash='80C3ABDE',
            source_binding_evidence=str(Path(entry['source_contract']['path']).relative_to(ROOT)).replace('\\','/'),source_binding_evidence_sha256=entry['source_contract']['sha256'],
            native_graph_activation_verified=False,actual_source_rig_selected=False,complete_native_composition=False,source_events_verified=False,
            independent_FP_extracted=False,independent_FP_converted=False,independent_FP_integrated=False,
            first_person_verified=False,third_person_verified=False,multiplayer_verified=False,game_verified=False,
            batch_record='docs/NATIVE_SEQUENCE_CAST_BATCH_2026-10-12.md',status_updated='2026-10-12',
            mc_adaptation=dict(action_id=action,duration_ticks=duration,upper_body_only=False,damage_created=False,energy_consumed=False,native_release_event_time_verified=False),
            gap='K选择/C或F播放完整72控制域条件身体片段；无伤害、实际位移、超能实体/武器附件或原版事件。当前已确认FP actor中无该键，其他FP/共享机制待查；未实机。')
        installed.append(dict(inventory_hash=inventory,name=entry['name'],action=action,duration=duration,resource=ref(target),source_contract=entry['source_contract']))
    need(others==[r for r in rows if r['inventory_hash']not in PROFILES],'Other skill rows changed');write(coverage,rows)
    counts=collections.Counter(r['mod_status']for r in rows);native=sum(bool(r.get('integrated_native_animation_hashes'))for r in rows);only=sum(r.get('animation_only_available',False)and r['mod_status']=='missing'for r in rows)
    labels={'titan':'泰坦','hunter':'猎人','warlock':'术士','arc':'电弧','solar':'烈日','void':'虚空','stasis':'冰影'};lines=matrix.read_text('utf8').splitlines()
    for i,line in enumerate(lines):
        if line.startswith('当前43项'):lines[i]=f'当前43项部分技能效果、390项效果缺失；其中{only}条只有动作。{native}条目录记录已有条件源动作接线；累计39段技能TP条件转换、30段映射，独立FP12段/14个动作身份。新接战栗打击、沉默狂啸、暮光军火，均只有条件身体动作。没有新增完整技能或本批实机验收。'
        if line.startswith('最新手雷批次见'):lines[i]='最新手雷及序列动作批次见`docs/NATIVE_GRENADE_ACTION_BATCH_2026-10-12.md`、`docs/NATIVE_SEQUENCE_CAST_BATCH_2026-10-12.md`；协议25仍未构建打包或实机。'
        for kind in ('titan','hunter','warlock'):
            for element in ('arc','solar','void','stasis'):
                prefix=f'| {labels[kind]} | {labels[element]} |'
                if line.startswith(prefix):
                    bucket=[r for r in rows if r['character_class']==kind and r['element']==element];partial=sum(r['mod_status']!='missing'for r in bucket);n=sum(bool(r.get('integrated_native_animation_hashes'))for r in bucket)
                    lines[i]=f'{prefix} {partial} | {len(bucket)-partial} | {n} / {n} / {n} / 0 |'
        for inventory in PROFILES:
            if f'`{inventory}`' in line:
                columns=line.split('|');columns[4]=' 缺失（仅动作） ';columns[5]=' K选择/C或F播放 ';columns[6]=' 条件序列绑定 / 已转换 / 已接源码 / 未实机 ';columns[7]=' 当前FP actor无该键；其他来源待查 ';lines[i]='|'.join(columns)
    matrix.write_text('\n'.join(lines)+'\n',encoding='utf8')
    code=['ability/NativeMeleeAnimations.java','ability/NativeSuperAnimations.java','client/animation/GuardianActionDefinitions.java','network/GuardianActionPacket.java','client/gui/GuardianSkillScreen.java']
    paths=[ROOT/'src/main/java/com/atlanticpho/destiny2mod'/p for p in code]+[ROOT/'tools/destiny_skill_assets/latest'/p for p in ('collect_single_key_sequence_casts.py','publish_single_key_sequence_casts.py','convert_named_melee_batch.py')]
    snapshots=[]
    for path in paths:
        dest=out/'source_snapshot'/path.relative_to(ROOT);dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,dest);snapshots.append(dict(source=ref(path),snapshot=ref(dest)))
    record=dict(source_version=version,conversion=ref(a.conversion),installed=installed,source_snapshot=snapshots,blockbench=d['blockbench'],
        counts=dict(new_named_skills=3,new_body_clips=3,new_server_action_ids=3,new_gameplay_skills=0,cumulative_native_animation_rows=native,cumulative_animation_only_rows=only,gameplay_status=dict(counts)),
        entry='K native melee/super slots -> C/F -> shared server Cast authority START/STOP',scope='Three static owned334B graph requests; native gates/stages/FP/gameplay remain open',
        compiled=False,packaged=False,deployed=False,Blockbench_replayed=False,game_verified=False,multiplayer_verified=False,all_skill_actions_complete=False)
    report=out/'integration_record.json';save(report,record)
    for name in ('current_work_index.json','active_sample.json'):
        path=EV/name;shutil.copy2(path,out/('previous_'+name));current=json.loads(path.read_bytes());current['sequence_cast_batch_20261012']=ref(report);current['latest_native_MC_Blockbench']=d['blockbench'];current['all_skill_actions_complete']=False
        if name=='current_work_index.json':
            current['task_status']='remaining_native_skill_actions_in_progress';current['coverage'].update(matrix=ref(matrix),rows=ref(coverage),animation_only_rows_with_missing_gameplay=only)
            stage=current['native_skill_stages'];stage.update(confirmed_static_conditional_skill_clip_binding_sets=21,confirmed_static_conditional_skill_clips=39,
                conditional_primary_target_tp_clips_converted=39,animation_only_native_skill_entries=only,all_native_animation_skill_element_entries=native)
            stage['binding_family_count_scope']='Prior17 named families + one shared grenade action family serving26 definitions + three unique sequence families; not a gameplay completion count.'
            stage['current_batch_counts'].update(unique_named_skill_sets=21,converted_conditional_source_clips=39,unique_source_clips_used_by_real_casts=30,
                animation_only_skill_entries=only,all_native_animation_entries=native,new_unique_sequence_casts=3)
        else:current['active_work']='Continue remaining native class casts, charged melee and roaming-super actions; shared grenade casts plus three unique sequence casts are source-wired, with gameplay/FP/event and game gaps explicit.'
        write(path,current)
    print(json.dumps(record['counts'],ensure_ascii=False))


if __name__=='__main__':main()
