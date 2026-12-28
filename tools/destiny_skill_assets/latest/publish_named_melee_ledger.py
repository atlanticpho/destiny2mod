"""Record animation integration separately from the still-missing skill gameplay."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import collections
import argparse
import json
from datetime import datetime, timezone
from pathlib import Path
from collect_named_melee_actions import ROOT, EV, ref


def write(p,d):
    p.write_text(json.dumps(d,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf8')


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--integration',type=Path,required=True)
    args=ap.parse_args()
    batch=EV/'melee_source_batch_20261011'
    integrated=args.integration.resolve();record=json.loads(integrated.read_bytes())
    converted=batch/'converted_run1/output_index.json';index=json.loads(converted.read_bytes())
    rows=json.loads((EV/'coverage.json').read_bytes())
    for entry in record['installed']:
        inv=entry['inventory_hash'];row,=[r for r in rows if r['inventory_hash']==inv]
        contract=json.loads(_project_path(Path(entry['source_contract']['path'])).read_bytes());route=contract['route']
        row.update(native_binding='conditional_static_source_contract_verified',extracted=True,converted=True,integrated=True,
            game_verified=False,first_person_verified=False,third_person_verified=False,multiplayer_verified=False,
            native_animation_hash=route['clip_hash'],native_animation_hashes=[route['clip_hash']],integrated_native_animation_hashes=[route['clip_hash']],
            source_version=record['source_version'],source_view=None,source_phase=None,target_view='tp',actual_source_rig_selected=False,
            complete_native_composition=False,source_skeleton_hash='80C3ABDE',configured_source_rig_hash='80C3AC72',
            animation_requirement='conditional_sparse_primary_overlay_integrated',implementation_scope='animation_only_no_gameplay_implementation',
            animation_only_available=True,configuration_available=True,runtime_available=False,gameplay_implemented=False,
            source_events_verified=False,source_binding_evidence=str(_project_path(Path(entry['source_contract']['path'])).relative_to(ROOT)).replace('\\','/'),
            source_binding_evidence_sha256=entry['source_contract']['sha256'],batch_output_index=str(converted.relative_to(ROOT)).replace('\\','/'),
            batch_record='docs/NATIVE_MELEE_ACTION_BATCH_2026-10-11.md',status_updated='2026-10-11',
            mc_adaptation=dict(entry=record['entry'],duration_ticks=entry['duration_ticks'],camera=record['adaptation']['camera'],
                upper_body_only=True,energy_consumed=False,damage_created=False,projectile_created=False,native_release_timing_verified=False),
            gap='原版条件源动作已转换并接K选择/C播放/START-STOP；当前仅动作，技能伤害、能量、释放事件、状态联动仍缺失。61/72主控制的缺席项保留C8，不计额外覆盖；源视角/阶段、独立FP、附加流/完整混合及本批实机/多人验证未完成。')
        # Keep missing gameplay as missing; animation-only availability must not inflate completed skills.
        if row['mod_status']!='missing':raise ValueError('Unexpected pre-existing gameplay implementation: '+str(inv))
    write(EV/'coverage.json',rows)
    counts=collections.Counter(r['mod_status'] for r in rows)
    md=(EV/'coverage.md').read_text('utf8')
    start=md.index('当前43项');end=md.index('\n| 职业 |',start)
    md=md[:start]+('当前43项部分技能效果实现、390项技能效果缺失；其中8项缺失技能已新增“仅动作”接线，不计入技能效果覆盖。'
        '13种具名技能有19条职业元素动作入口，实际映射19段条件源片段；累计28段条件转换仍有9段未分配。'
        '四元素射手/赌徒共用8段，地面/空中复用原版方向动作，斜向保留两轴位移。\n'
        '本批8项：半影冲击、圣盾投掷、口袋奇点、权衡飞刀、飞刀戏法、投掷飞锤、星界之火、焚烧响指。K选动作/C播放；伤害、充能、原版事件与独立FP仍缺失。'
        '当前协议23未编译打包、预览、实机或多人验证；全部动作接入后统一执行。'
        '见 `docs/NATIVE_MELEE_ACTION_BATCH_2026-10-11.md`；旧A9F9证据保持历史快照。\n')+md[end:]
    lines=md.splitlines()
    for i,line in enumerate(lines):
        for entry in record['installed']:
            if f'`{entry["inventory_hash"]}`' in line:
                columns=line.split('|');columns[4]=' 缺失（仅动作已接入） ';columns[5]=' K选动作/C播放；无技能效果 ';columns[6]=' 条件静态绑定 / 已转换 / 仅动作接入 / 未验证 ';lines[i]='|'.join(columns)
    labels={'titan':'泰坦','hunter':'猎人','warlock':'术士','arc':'电弧','solar':'烈日','void':'虚空','stasis':'冰影'}
    for kind in ('titan','hunter','warlock'):
        for element in ('arc','solar','void','stasis'):
            bucket=[r for r in rows if r['character_class']==kind and r['element']==element]
            partial=sum(r['mod_status']!='missing' for r in bucket);missing=len(bucket)-partial
            native=sum(bool(r.get('integrated_native_animation_hashes')) for r in bucket)
            prefix=f'| {labels[kind]} | {labels[element]} |'
            for i,line in enumerate(lines):
                if line.startswith(prefix):lines[i]=f'{prefix} {partial} | {missing} | {native} / {native} / {native} / 0 |'
    (EV/'coverage.md').write_text('\n'.join(lines)+'\n',encoding='utf8')
    p=EV/'current_work_index.json';d=json.loads(p.read_bytes())
    stamp=datetime.now(timezone.utc).isoformat()
    d['updated_utc']=stamp;d['task_status']='batch_action_integration_ongoing_not_complete'
    stage=d['native_skill_stages']
    stage.update(confirmed_static_conditional_skill_clip_binding_sets=13,confirmed_static_conditional_skill_clips=28,
        conditional_primary_target_tp_clips_converted=28,animation_only_native_skill_entries=8,all_native_animation_skill_element_entries=19,
        partial_MC_adapted_native_clip_skill_entries=11)
    stage['current_batch_counts'].update(unique_named_skill_sets=13,converted_conditional_source_clips=28,unique_source_clips_used_by_real_casts=19,
        partial_MC_native_skill_element_entries=11,animation_only_skill_entries=8,all_native_animation_entries=19,new_melee_actions=8,
        independent_FP_clips=0,new_current_game_verified=0)
    d['runtime_revision_in_progress'].update(protocol_version_in_source='23',scope='Eight original directional dodge clips plus Thunderclap/Snare/Ball adapters and eight further named animation-only melee actions',
        current_revision_build_verified=False,current_revision_in_game_verified=False,deployed_to_user_game=False)
    d['coverage'].update(matrix=ref(EV/'coverage.md'),rows=ref(EV/'coverage.json'),animation_only_rows_with_missing_gameplay=8,melee_animation_overlay=ref(integrated))
    d['melee_source_batch_20261011']=dict(record=ref(integrated),conversion=ref(converted),blockbench=index['blockbench'],
        converted=8,integrated_actions=8,new_gameplay_skills=0,source_FP_clips=0,game_verified=0,all_actions_complete=False)
    d['current_gaps']=[s.replace('Current protocol22','Current protocol23') for s in d['current_gaps']]
    gap='Eight newly integrated melee actions remain animation-only: gameplay, native release events, independent FP and game/LAN acceptance are missing.'
    if gap not in d['current_gaps']:d['current_gaps'].append(gap)
    write(p,d)
    p=EV/'active_sample.json';d=json.loads(p.read_bytes());d['updated_utc']=stamp
    d['active_work']='Continue batch native skill action integration; eight further named melee actions wired, no per-action build/test and no complete-system acceptance.'
    d['melee_source_batch_20261011']=dict(record=ref(integrated),blockbench=index['blockbench'],protocol='23',new_actions=8,animation_only=True,compiled=False,game_verified=False)
    write(p,d)
    print(json.dumps(dict(coverage_rows=len(rows),gameplay_status=dict(counts),new_animation_only=8,current_protocol='23',BB_animations=73)))


if __name__=='__main__':main()
