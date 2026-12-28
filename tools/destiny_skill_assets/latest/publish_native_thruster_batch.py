"""Publish four source-anatomical Thruster clips; keep existing MC movement."""
import argparse
import collections
import json
import shutil
from pathlib import Path
from collect_named_melee_actions import ROOT,EV,ref,save


def need(value,message):
    if not value:raise ValueError(message)


def write(p,value):p.write_text(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf-8')


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--directions',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    out=a.out.resolve();out.mkdir(parents=True,exist_ok=False);directions=json.loads(a.directions.read_bytes())
    need(directions['status']=='native_thruster_four_anatomical_directions_resolved','Directions not confirmed')
    variants=directions['variants'];need({r['MC_direction']for r in variants}=={'forward','back','left','right'}and{r['action']for r in variants}=={174,175,176,177},'Source direction extent differs')
    routes=json.loads(Path(directions['routes']['path']).read_bytes());conversion=json.loads(Path(directions['conversion']['path']).read_bytes())
    need(ref(directions['routes']['path'])==directions['routes']and ref(directions['conversion']['path'])==directions['conversion'],'Source receipts changed')
    need(not conversion['failures']and len(conversion['clips'])==4,'Thruster conversion incomplete')
    common=ROOT/'src/main/resources/data/destiny2mod/guardian_native_sequence_actions.json';data=json.loads(common.read_bytes())
    shutil.copy2(common,out/'previous_sequence_actions.json');installed=[]
    for v in variants:
        for key in('runtime','source_contract','curve'):need(ref(v[key]['path'])==v[key],'Thruster source input changed')
        runtime=json.loads(Path(v['runtime']['path']).read_bytes())
        need(runtime['source_version']==directions['source_version']and runtime['source_clip']==v['source_clip']and runtime['target_scope']=='body','Thruster source scope differs')
        target=ROOT/'src/main/resources/assets/destiny2mod/guardian_animations'/(v['runtime_name']+'.json')
        need(not target.exists()or ref(target)['sha256']==v['runtime']['sha256'],'Refuse overwriting modified Thruster resource')
        action=dict(action=v['action'],clip=v['runtime_name'],duration_ticks=v['duration_ticks'],target_scope=runtime['target_scope'],source_clip=v['source_clip'],source_phase=None,native_phase_verified=False,native_event_time_verified=False)
        binding=dict(character_class='titan',element='arc',category='class',inventory_hash=489583098,title='推进器',action=v['action'],source_key=v['source_key'],MC_primary=False,MC_direction=v['MC_direction'],native_phase_verified=False,item_modifier_phase_selection_verified=False,source_anatomical_direction_confirmed=True)
        old=[r for r in data['actions']if r['action']==v['action']];need(not old or old==[action],'Existing action identity differs')
        if not old:data['actions'].append(action)
        old=[r for r in data['bindings']if r['inventory_hash']==489583098 and r.get('MC_direction')==v['MC_direction']];need(not old or old==[binding],'Existing directional binding differs')
        if not old:data['bindings'].append(binding)
        shutil.copy2(v['runtime']['path'],target);installed.append(ref(target))
    data['directional_entry']='Arc Titan V -> existing server action22; four source clips selected by actual server world direction. Preview identities174..177 are separate.'
    write(common,data)
    coverage=EV/'coverage.json';matrix=EV/'coverage.md';shutil.copy2(coverage,out/'previous_coverage.json');shutil.copy2(matrix,out/'previous_coverage.md');rows=json.loads(coverage.read_bytes())
    row,=[r for r in rows if r['inventory_hash']==489583098];old_status=row['mod_status']
    row.update(native_binding='exact_owned_340E_360B_default_3413_directional_request',extracted=True,converted=True,integrated=True,
        native_animation_hash=variants[0]['source_clip'],native_animation_hashes=[v['source_clip']for v in variants],integrated_native_animation_hashes=[v['source_clip']for v in variants],
        source_version=directions['source_version'],source_view=None,source_phase=None,target_view='tp',target_scope='body',
        source_binding_evidence=str(Path(directions['routes']['path']).relative_to(ROOT)).replace('\\','/'),source_binding_evidence_sha256=directions['routes']['sha256'],
        source_direction_evidence=str(a.directions.resolve().relative_to(ROOT)).replace('\\','/'),source_anatomical_directions_confirmed=True,
        configuration_available=True,animation_entry='existing_V_action22_directional_native_body',animation_only_available=False,
        first_person_verified=False,third_person_verified=False,multiplayer_verified=False,game_verified=False,source_events_verified=False,
        independent_FP_extracted=False,independent_FP_converted=False,independent_FP_integrated=False,
        batch_record='docs/NATIVE_REMAINING_ACTIONS_AND_MESH_2026-10-12.md',
        mc_adaptation=dict(server_action=22,preview_actions=[174,175,176,177],source_preview_duration_ticks=10,server_movement='Existing ArcMobility/Rules unchanged; native root displacement not applied a second time',native_clock_verified=False),
        gap='四方向原版身体动作接现有V推进器；服务端实际位移/冷却沿用MC适配。独立FP、原版事件和三视角实机仍未验收。')
    need(row['mod_status']==old_status,'Gameplay status changed');write(coverage,rows)
    mapped=sum(bool(r.get('integrated_native_animation_hashes'))for r in rows);core=[r for r in rows if r['category']in('class','melee','super','grenade')];missing=[r for r in core if not r.get('integrated_native_animation_hashes')]
    lines=matrix.read_text('utf-8').splitlines()
    for i,line in enumerate(lines):
        if line.startswith('当前43项'):lines[i]=f'当前43项部分技能效果、390项效果缺失；其中115条只有动作。{mapped}条目录记录有条件源身体动作接线。核心技能{len(core)-len(missing)}/{len(core)}有至少一段身体动作，仍缺{len(missing)}项近战；完整阶段、独立FP、原版事件和实机不由此计数验收。'
        if line.startswith('最新批次见'):lines[i]='最新批次见`docs/NATIVE_REMAINING_ACTIONS_AND_MESH_2026-10-12.md`；动作与原版mesh的提取、接线和实机分别记录，协议25尚未发布。'
        if line.startswith('| 泰坦 | 电弧 |'):
            bucket=[r for r in rows if r['character_class']=='titan'and r['element']=='arc'];partial=sum(r['mod_status']!='missing'for r in bucket);n=sum(bool(r.get('integrated_native_animation_hashes'))for r in bucket)
            lines[i]=f'| 泰坦 | 电弧 | {partial} | {len(bucket)-partial} | {n} / {n} / {n} / 0 |'
        if '`489583098`'in line:
            columns=line.split('|');columns[5]=' 原V/服务端动作22 ';columns[6]=' 四方向源绑定 / 已转换 / 已接源码 / 未实机 ';columns[7]=' 独立FP待提取 ';lines[i]='|'.join(columns)
    matrix.write_text('\n'.join(lines)+'\n',encoding='utf-8')
    report=out/'integration_record.json';save(report,dict(tool=ref(__file__),directions=ref(a.directions),source_routes=directions['routes'],conversion=directions['conversion'],
        installed=installed,common_contract=ref(common),blockbench=conversion['blockbench'],counts=dict(new_clips=4,core_mapped=len(core)-len(missing),core_missing=len(missing),catalogue_native_mapped=mapped),
        server_movement_changed=False,server_cooldown_changed=False,native_source_root_applied_to_server=False,
        compiled=False,packaged=False,deployed=False,game_verified=False,multiplayer_verified=False))
    for name in('current_work_index.json','active_sample.json'):
        p=EV/name;x=json.loads(p.read_bytes());x['native_thruster_20261012']=ref(report);x['latest_native_MC_Blockbench']=conversion['blockbench'];x['all_skill_actions_complete']=False
        if name=='current_work_index.json':
            x['coverage'].update(rows=ref(coverage),matrix=ref(matrix));x['priority_remaining_core_skills_20261012']=[{k:r[k]for k in('character_class','element','category','inventory_hash','name','name_zh')}for r in missing]
            s=x['native_skill_stages'];s['all_native_animation_skill_element_entries']=mapped;s['current_batch_counts'].update(all_native_animation_entries=mapped,core_rows_with_native_body_action=len(core)-len(missing),core_rows_without_native_body_action=len(missing))
        write(p,x)
    print(json.dumps(dict(clips=4,core_mapped=len(core)-len(missing),core_missing=len(missing),all_mapped=mapped)))


if __name__=='__main__':main()
