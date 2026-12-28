"""Install shared native grenade tracks and publish their scoped evidence/coverage."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import copy
import json
from pathlib import Path
import shutil
from collect_named_melee_actions import ROOT, EV, ref, save


def need(value,message):
    if not value:raise ValueError(message)


def write(path,value):
    path.write_text(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf8')


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--bindings',type=Path,required=True);ap.add_argument('--tp',type=Path,required=True);ap.add_argument('--fp',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    binding=json.loads(a.bindings.read_bytes());tp=json.loads(a.tp.read_bytes());fp=json.loads(a.fp.read_bytes())
    need(len(tp['clips'])==4 and not tp['failures'] and len(fp['clips'])==2,'Incomplete shared grenade conversion')
    need({r['clip_hash']for r in binding['routes']}=={json.loads(_project_path(Path(c['runtime']['path'])).read_bytes())['source_clip']for c in tp['clips']},'Final binding/converted body set differs')
    assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod');installed=[]
    for view,index in (('tp',tp),('fp',fp)):
        for clip in index['clips']:
            source=_project_path(Path(clip['runtime']['path']));need(ref(source)==clip['runtime'],'Converted source changed')
            target=assets/'guardian_animations'/('fp' if view=='fp' else '')/source.name
            need(not target.exists() or ref(target)['sha256']==clip['runtime']['sha256'],'Refuse overwriting an edited production animation')
            target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(source,target)
            installed.append(dict(view=view,resource=ref(target),conversion=clip['runtime']))
    contract_path=assets/'guardian_fp_profiles.json';shutil.copy2(contract_path,out/'previous_guardian_fp_profiles.json')
    contract=json.loads(contract_path.read_bytes());additional=json.loads(_project_path(Path(fp['contract']['path'])).read_bytes());by_action={r['action']:r for r in contract['profiles']}
    for row in additional['profiles']:
        need(row['action'] not in by_action or by_action[row['action']]==row,'Existing FP action mapping differs')
        if row['action']not in by_action:contract['profiles'].append(row)
    need({r['action']for r in additional['profiles']}=={70,71,72,73},'Unexpected new FP identities');write(contract_path,contract)
    fp_by_action={r['action']:r for r in additional['profiles']}
    rows_path=EV/'coverage.json';md_path=EV/'coverage.md';shutil.copy2(rows_path,out/'previous_coverage.json');shutil.copy2(md_path,out/'previous_coverage.md')
    rows=json.loads(rows_path.read_bytes());old_others=copy.deepcopy([r for r in rows if r['category']!='grenade']);mapping=[]
    for row in rows:
        if row['category']!='grenade':continue
        matches=[r for r in binding['routes']if r['inventory_hash']==row['inventory_hash'] and r['MC_context']['character_class']==row['character_class']]
        need(matches,'Missing named grenade configuration')
        body_hashes=sorted({r['clip_hash']for r in matches});ids=[72,73]if row['character_class']=='warlock'else[70,71];fp_hash=fp_by_action[ids[0]]['source_clip']
        evidence=next((r.get('producer') for r in matches if r.get('producer')),None)
        level=evidence['kind']if evidence else 'exact_item_parameter367D'
        only_animation=row['mod_status']=='missing'
        row.update(extracted=True,converted=True,integrated=True,native_binding='static_'+level,
            native_animation_hash=next(r['clip_hash']for r in matches if r['MC_context']['stance']=='stand'),
            native_animation_hashes=body_hashes,integrated_native_animation_hashes=body_hashes,
            animation_requirement='shared_native_grenade_cast_integrated',animation_only_available=only_animation,
            configuration_available=True,source_version=binding['source_version'],source_phase=None,source_events_verified=False,
            source_binding_evidence=str(a.bindings.resolve().relative_to(ROOT)).replace('\\','/'),source_binding_evidence_sha256=ref(a.bindings)['sha256'],
            source_binding_grade=level,native_live_activation_verified=False,source_skeleton_hash='80C3ABDE',configured_source_rig_hash='80C3AC72',
            target_view='tp',target_scope='upper_body',complete_native_composition=False,actual_source_rig_selected=False,
            independent_FP_extracted=True,independent_FP_converted=True,independent_FP_integrated=True,independent_FP_animation_hashes=[fp_hash],
            independent_FP_source_scope='Current inventory-owned actor80C34923; other original weapon actors/live view selection not verified',
            first_person_verified=False,third_person_verified=False,multiplayer_verified=False,game_verified=False,
            batch_record='docs/NATIVE_GRENADE_ACTION_BATCH_2026-10-12.md',status_updated='2026-10-12',
            mc_adaptation=dict(action_ids=ids,cast_phase='same normalized server Cast phase over actual FP/TP authored ranges',upper_body_only=True,
                existing_effects_preserved=not only_animation,native_release_event_time_verified=False,animation_only=only_animation),
            gap='共享投掷已接K选择/Z、独立FP/身体上身及START-STOP。原版投出事件、实时参数/完整混合、其他FP武器actor与实机未验证。'+('手雷效果/能量/冷却仍缺失。'if only_animation else'现有MC效果与释放时点保留，未称原版调度。'))
        # Gameplay status and runtime_available are intentionally retained.
        mapping.append(dict(character_class=row['character_class'],element=row['element'],inventory_hash=row['inventory_hash'],name=row['name'],
            body_clips=body_hashes,FP_clip=fp_hash,action_ids=ids,binding_grade=level,animation_only=only_animation))
    need(len(mapping)==78 and len({r['inventory_hash']for r in mapping})==26,'Expected26 shared definitions across3 classes')
    need(old_others==[r for r in rows if r['category']!='grenade'],'Other skill rows changed');write(rows_path,rows)
    counts=collections.Counter(r['mod_status']for r in rows);native_rows=sum(bool(r.get('integrated_native_animation_hashes'))for r in rows);only_rows=sum(r.get('animation_only_available',False)and r['mod_status']=='missing'for r in rows)
    labels={'titan':'泰坦','hunter':'猎人','warlock':'术士','arc':'电弧','solar':'烈日','void':'虚空','stasis':'冰影'};lines=md_path.read_text('utf8').splitlines();section=None
    for i,line in enumerate(lines):
        if line.startswith('当前43项'):
            lines[i]=f'当前43项部分技能效果、390项效果缺失；其中{only_rows}条只有动作。共{native_rows}条目录记录已有条件源动作接线。最新手雷26个物品定义/78条职业内记录共用4个TP、2个独立FP片段；累计36段技能TP条件转换、27段映射，独立FP12段/14个动作身份。没有新增完整技能或本批实机验收。'
        if line.startswith('最新新增暗影箭矢'):
            lines[i]='最新手雷批次见`docs/NATIVE_GRENADE_ACTION_BATCH_2026-10-12.md`；协议25未构建打包或实机。原超能/近战批次回执保留，所有动作接入后统一验证。'
        for kind in ('titan','hunter','warlock'):
            for element in ('arc','solar','void','stasis'):
                prefix=f'| {labels[kind]} | {labels[element]} |'
                if line.startswith(prefix):
                    bucket=[r for r in rows if r['character_class']==kind and r['element']==element];partial=sum(r['mod_status']!='missing'for r in bucket);n=sum(bool(r.get('integrated_native_animation_hashes'))for r in bucket)
                    lines[i]=f'{prefix} {partial} | {len(bucket)-partial} | {n} / {n} / {n} / 0 |'
        if line.startswith('## '):section=line
        if line.startswith('| 手雷 |'):
            columns=line.split('|');inv=int(columns[3].strip().strip('`'));match=next(r for r in mapping if r['inventory_hash']==inv and labels[r['character_class']]in section and labels[r['element']]in section)
            columns[4]=' 缺失（仅动作） 'if match['animation_only']else' 部分 ';columns[5]=' K选择/Z播放 'if match['animation_only']else' K选择/Z投掷；原MC效果 ';columns[6]=' 静态默认/条件绑定 / 已转换 / 已接源码 / 未实机 ';columns[7]=' 独立FP已转换/接源码；未实机 ';lines[i]='|'.join(columns)
    md_path.write_text('\n'.join(lines)+'\n',encoding='utf8')
    source_files=['ability/NativeGrenadeAnimations.java','ability/NativeMeleeAnimations.java','ability/GuardianAbilities.java','ability/ArcAbilities.java','ability/HunterSkills.java',
        'ability/GuardianSkillSelection.java','ability/GuardianLoadouts.java','client/AbilityClient.java','client/GuardianActionClient.java','client/gui/GuardianSkillScreen.java',
        'client/animation/GuardianActionDefinitions.java','client/animation/GuardianMotionClips.java','client/animation/GuardianActionPlayback.java','client/animation/GuardianGlideOverlayState.java',
        'client/animation/NativeGuardianFPAssets.java','network/GuardianActionPacket.java','network/NetworkHandler.java']
    paths=[_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod'/p) for p in source_files]
    paths += [_project_path(ROOT/'tools/destiny_skill_assets/latest'/n) for n in ('collect_native_grenade_actions.py','collect_native_grenade_followup.py','collect_native_grenade_fp.py',
        'convert_named_melee_batch.py','retarget_current_marksman_tp_candidate.py','decode_native_melee_fp.py','retarget_native_melee_fp.py','publish_native_grenade_batch.py')]
    archive=[]
    for path in paths:
        dest=_project_path(out/'source_snapshot'/path.relative_to(ROOT));dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,dest);archive.append(dict(source=ref(path),snapshot=ref(dest)))
    record=dict(source_version=binding['source_version'],body_bindings=ref(a.bindings),TP_conversion=ref(a.tp),FP_conversion=ref(a.fp),installed=installed,FP_contract=ref(contract_path),
        source_snapshot=archive,mapping=mapping,counts=dict(named_grenades=26,catalog_rows=78,new_TP_clips=4,new_FP_clips=2,new_action_ids=4,existing_gameplay_rows_preserved=13,animation_only_rows=65,
            cumulative_native_animation_catalog_rows=native_rows,cumulative_animation_only_rows=only_rows,gameplay_status=dict(counts)),
        blockbench=tp['blockbench'],FP_blockbench=fp['blockbench'],protocol_in_source='25',scope='static source animation integration; effects and original event timing remain separate',
        compiled=False,packaged=False,deployed=False,Blockbench_replayed=False,game_verified=False,multiplayer_verified=False,four_element_system_complete=False)
    report=out/'integration_record.json';save(report,record)
    for name in ('current_work_index.json','active_sample.json'):
        path=EV/name;shutil.copy2(path,out/('previous_'+name));d=json.loads(path.read_bytes());first='grenade_action_batch_20261012'not in d
        d['grenade_action_batch_20261012']=ref(report);d['latest_native_MC_Blockbench']=tp['blockbench'];d['latest_native_grenade_FP_Blockbench']=fp['blockbench'];d['all_skill_actions_complete']=False
        if name=='current_work_index.json':
            d['task_status']='native_skill_action_batch_integration_in_progress';d['coverage'].update(matrix=ref(md_path),rows=ref(rows_path),animation_only_rows_with_missing_gameplay=only_rows)
            d['runtime_revision_in_progress'].update(protocol_version_in_source='25',current_revision_build_verified=False,current_revision_in_game_verified=False,deployed_to_user_game=False)
            stage=d['native_skill_stages'];stage['conditional_primary_target_tp_clips_converted']=36;stage['independent_FP_clips_converted']=stage['independent_FP_clips_source_wired']=12
            stage['animation_only_native_skill_entries']=only_rows;stage['all_native_animation_skill_element_entries']=native_rows
            stage['current_batch_counts'].update(converted_conditional_source_clips=36,unique_source_clips_used_by_real_casts=27,independent_FP_clips=12,independent_FP_clips_source_wired=12,
                animation_only_skill_entries=only_rows,all_native_animation_entries=native_rows,new_grenade_TP=4,new_grenade_FP=2,grenade_definition_count=26,grenade_catalog_rows=78)
            d['next_order']=['Continue source-bound class casts, remaining charged melee and super/roaming attacks; keep unresolved branches explicit. No expansion of base pose variants or ammo-consumer gate.',
                'After all usable skill actions are integrated, perform one unified build/package and localFP/localTP/tracked-player game acceptance.']
        else:d['active_work']='Remaining native class/melee/super actions; all26 grenade definitions now have scoped shared native cast wiring, without claiming grenade effects complete.'
        write(path,d)
    print(json.dumps(record['counts'],ensure_ascii=False))


if __name__=='__main__':main()
