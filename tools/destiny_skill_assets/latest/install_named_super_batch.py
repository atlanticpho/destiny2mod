"""Install four converted family actions, then publish animation-only coverage.

No compile, packaging, UI replay or game run is performed. Existing runtime edits
are preserved by refusing conflicting output files. Gameplay coverage stays missing.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import json
import re
import shutil
from datetime import datetime, timezone
from pathlib import Path
from collect_named_melee_actions import ROOT, EV, ref, save


def write(p,d):
    p.write_text(json.dumps(d,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf8')


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--conversion',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    index=json.loads(a.conversion.read_bytes())
    if index['failures'] or len(index['clips'])!=4:raise ValueError('Incomplete four-action batch')
    profiles=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSuperAnimations.java')
    java=profiles.read_text('utf8');target=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations');installed=[]
    # Check all conflicts and profile references before copying any files.
    for row in index['clips']:
        p=_project_path(Path(row['runtime']['path']));r=json.loads(p.read_bytes())
        if ref(p)!=row['runtime']:raise ValueError('Conversion changed')
        pattern=r'new NativeMeleeAnimations.Entry\('+str(row['inventory_hash'])+r'L,.*?"'+re.escape(row['name'])+r'",\w+,'+str(r['length_ticks'])+r'\)'
        if not re.search(pattern,java):raise ValueError('Profile/clip/duration differs: '+row['name'])
        dst=target/p.name
        if dst.exists() and dst.read_bytes()!=p.read_bytes():raise FileExistsError('Preserve edited runtime: '+str(dst))
    for row in index['clips']:
        p=_project_path(Path(row['runtime']['path']));r=json.loads(p.read_bytes());dst=target/p.name
        if not dst.exists():shutil.copyfile(p,dst)
        installed.append(dict(inventory_hash=row['inventory_hash'],family_inventory_hashes=r['family_inventory_hashes'],skill=row['skill'],runtime=ref(dst),
            source_contract=row['source_contract'],duration_ticks=r['length_ticks'],target_scope=r['target_scope'],tracks=list(r['tracks']),
            binding_scope=r['binding_scope'],integrated=True,gameplay_implemented=False,game_verified=False))
    code_names=['ability/NativeSuperAnimations.java','ability/NativeMeleeAnimations.java','ability/GuardianAbilities.java',
        'ability/GuardianSkillSelection.java','ability/GuardianLoadouts.java','client/gui/GuardianSkillScreen.java',
        'client/SuperClient.java','client/AbilityClient.java','client/GuardianActionClient.java',
        'client/animation/GuardianActionDefinitions.java','network/GuardianActionPacket.java','network/NetworkHandler.java']
    tool_paths=[_project_path(Path(__file__)).resolve(),_project_path(ROOT/'tools/destiny_skill_assets/latest/collect_super_action_fields.py'),
        _project_path(ROOT/'tools/destiny_skill_assets/latest/convert_named_melee_batch.py'),_project_path(ROOT/'tools/destiny_skill_assets/latest/current_full_weight_prefix.py'),
        _project_path(ROOT/'build/current-snare-shared-prefix-20261011/probe_shared_prefix_consumer.py')]
    (out/'tool_snapshots').mkdir()
    for p in tool_paths:shutil.copyfile(p,out/'tool_snapshots'/p.name)
    record=dict(status='four_super_family_actions_integrated_source_only',source_version='245048.26.10.05.2202.v500_live.main',protocol='24',
        tool=ref(__file__),tools=[ref(p) for p in tool_paths],source_lock=ref(EV/'source_lock_extended.json'),conversion=ref(a.conversion),
        installed=installed,code=[ref(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod'/p)) for p in code_names],blockbench=index['blockbench'],
        entry='K super slot0 -> NativeSuperAnimations selection; F -> AbilityRequest3 -> shared server-owned NativeMeleeAnimations.requestAction',
        synchronization='Existing GuardianActionAuthority START/STOP identity and tracking+self delivery; shared cast owner/world/configuration checks and lifecycle cancellation.',
        counts=dict(new_action_families=4,new_named_catalog_rows=6,new_unique_converted_clips=4,new_server_action_ids=4,new_gameplay_skills=0,
            cumulative_converted_clips=32,cumulative_mapped_source_clips=23,cumulative_animation_catalog_rows=25,
            cumulative_named_action_families=17,cumulative_animation_only_catalog_rows=14,preserved_BB_animations=73,total_BB_animations=77),
        adaptation=dict(duration='ceil((source frames-1)*20/30), MC/editor clock only',camera='Existing temporary-third-person body-cast adapter; independent native FP absent',
            motion='Body pose only; horizontal source root removed from visual tracks; no server displacement invented',
            energy_consumed=False,damage_created=False,projectile_created=False,native_events_bound=False),
        checks=dict(conversion_guards=True,base_project_preserved=True,profile_duration_resource_guard=True,compiled=False,packaged=False,
            Blockbench_executed=False,game_executed=False,multiplayer_executed=False,deployed=False),four_element_system_complete=False,
        gaps=['Shadowshot and Nova Bomb are common named-family static getter branches. Individual super modifiers and live branch selection are not decoded.',
            'Nova Bomb only admits the original49-channel prefix and five upper-body tracks; remaining23 controls/groups are not converted.',
            'Three other clips admit72 primary channels and23 body tracks; auxiliary/full composition, source view/phase, FP and original events remain open.',
            'Storms Edge only imports one conditional body clip, without blade/teleport/repeat-cast gameplay or extra phases.',
            'All new skills remain animation-only. Unified build, package and game/multiplayer verification wait until the action batch is complete.'])
    rp=out/'integration_record.json';save(rp,record)
    rows=json.loads((EV/'coverage.json').read_bytes());changed={}
    for entry in installed:
        contract=json.loads(_project_path(Path(entry['source_contract']['path'])).read_bytes());route=contract['route']
        for inventory in entry['family_inventory_hashes']:
            row,=[r for r in rows if r['inventory_hash']==inventory]
            if row['mod_status']!='missing':raise ValueError('Unexpected existing gameplay: '+str(inventory))
            row.update(native_binding='named_family_static_getter_branch',extracted=True,converted=True,integrated=True,
                native_animation_hash=route['clip_hash'],native_animation_hashes=[route['clip_hash']],integrated_native_animation_hashes=[route['clip_hash']],
                animation_requirement='conditional_family_action_integrated',implementation_scope='shared_family_animation_only_no_subtype_or_gameplay',
                animation_only_available=True,configuration_available=True,runtime_available=False,gameplay_implemented=False,
                game_verified=False,first_person_verified=False,third_person_verified=False,multiplayer_verified=False,source_events_verified=False,
                source_version=record['source_version'],source_view=None,source_phase=None,target_view='tp',target_scope=entry['target_scope'],
                actual_source_rig_selected=False,complete_native_composition=False,configured_source_rig_hash='80C3AC72',source_skeleton_hash='80C3ABDE',
                source_binding_evidence=str(_project_path(Path(entry['source_contract']['path'])).relative_to(ROOT)).replace('\\','/'),
                source_binding_evidence_sha256=entry['source_contract']['sha256'],batch_record='docs/NATIVE_SUPER_ACTION_BATCH_2026-10-11.md',
                batch_output_index=str(a.conversion.resolve().relative_to(ROOT)).replace('\\','/'),status_updated='2026-10-11',
                shared_family_inventory_hashes=entry['family_inventory_hashes'],subtype_modifier_selection_verified=False,
                mc_adaptation=dict(entry=record['entry'],duration_ticks=entry['duration_ticks'],upper_body_only=entry['target_scope']=='upper_body',
                    energy_consumed=False,damage_created=False,projectile_created=False,native_release_timing_verified=False),
                gap='K超能槽/F已接条件家族动作；仍无超能效果、能量、持续攻击、原版事件/阶段、独立FP或本批实机验证。共享动作不等于对应超能子类型已完整绑定；新星炸弹仅49通道前缀/5条上身轨。')
            changed[inventory]=entry
    write(EV/'coverage.json',rows)
    md=(EV/'coverage.md').read_text('utf8');start=md.index('当前43项');end=md.index('\n| 职业 |',start)
    md=md[:start]+('当前43项部分技能效果实现、390项技能效果缺失；其中14条目录项已有“仅动作”接线，不计技能效果完成。'
        '当前17个具名动作家族、25条职业元素目录覆盖，23段源片段映射到源码，累计32段条件转换、9段未分配。\n'
        '最新新增暗影箭矢/新星炸弹共享家族动作、风起云涌、风暴边缘四段：K超能槽选择/F播放。'
        '共享家族的6条目录记录不等于6个独立动作；子类型、技能效果、原版阶段/事件及独立FP仍缺失。'
        '协议24未编译打包、预览、实机或多人验证；全部可接动作完成后统一执行。'
        '详见 `docs/NATIVE_SUPER_ACTION_BATCH_2026-10-11.md`；已有四元素四向闪身、空中复用与斜向两轴位移保持。\n')+md[end:]
    lines=md.splitlines()
    for i,line in enumerate(lines):
        for inv in changed:
            if f'`{inv}`' in line:
                columns=line.split('|');columns[4]=' 缺失（仅家族动作已接入） ';columns[5]=' K选超能动作/F播放；无效果 ';columns[6]=' 家族条件分支 / 已转换 / 仅动作接入 / 未验证 ';lines[i]='|'.join(columns)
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
    stamp=datetime.now(timezone.utc).isoformat();p=EV/'current_work_index.json';d=json.loads(p.read_bytes())
    d['updated_utc']=stamp;d['task_status']='batch_action_integration_ongoing_not_complete'
    d['runtime_revision_in_progress'].update(protocol_version_in_source='24',scope='Directional dodges, prior melee adapters, eight melee-only actions and four super family actions',current_revision_build_verified=False,current_revision_in_game_verified=False,deployed_to_user_game=False)
    stage=d['native_skill_stages'];stage.update(confirmed_static_conditional_skill_clip_binding_sets=17,confirmed_static_conditional_skill_clips=32,
        conditional_primary_target_tp_clips_converted=32,animation_only_native_skill_entries=14,all_native_animation_skill_element_entries=25)
    stage['current_batch_counts'].update(unique_named_skill_sets=17,converted_conditional_source_clips=32,unique_source_clips_used_by_real_casts=23,
        animation_only_skill_entries=14,all_native_animation_entries=25,new_super_action_families=4,new_super_catalog_rows=6,
        unique_source_clips_used_by_gameplay_adapters=11,unique_source_clips_used_by_animation_only_requests=12)
    d['coverage'].update(matrix=ref(EV/'coverage.md'),rows=ref(EV/'coverage.json'),animation_only_rows_with_missing_gameplay=14,super_animation_overlay=ref(rp))
    d['super_action_batch_20261011']=dict(record=ref(rp),conversion=ref(a.conversion),blockbench=index['blockbench'],converted=4,integrated_actions=4,
        shared_family_catalog_rows=6,new_gameplay_skills=0,source_FP_clips=0,game_verified=0,all_actions_complete=False)
    d['latest_animation_blockbench']=index['blockbench']
    d['current_gaps']=[s.replace('Current protocol23','Current protocol24') for s in d['current_gaps']]
    d['current_gaps'].append('Four super family clips wired as animation-only. Subtype modifiers, native phase/view/events, Nova remaining23 controls, FP, gameplay and game/LAN acceptance remain open.')
    write(p,d)
    p=EV/'active_sample.json';d=json.loads(p.read_bytes());d['updated_utc']=stamp
    d['active_work']='Continue integrating other source-bound actions in batches; eight melee and four super family clips are now wired. No per-action build/test or complete-system acceptance.'
    d['super_action_batch_20261011']=dict(record=ref(rp),blockbench=index['blockbench'],protocol='24',new_actions=4,family_catalog_rows=6,animation_only=True,compiled=False,game_verified=False)
    d['latest_animation_blockbench']=index['blockbench'];write(p,d)
    print(json.dumps(dict(installed=4,catalog_rows=6,gameplay_status=dict(collections.Counter(r['mod_status'] for r in rows)),BB_animations=77,protocol='24',record=str(rp))))


if __name__=='__main__':main()
