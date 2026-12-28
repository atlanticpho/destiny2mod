"""Publish owned conditional body clips and explicit MC assignments in one batch.

Assignments are MC presentation choices after a batch pose review. They do not
prove the live native phase, item modifier gate, FP view or gameplay event.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import copy
import json
import shutil
from pathlib import Path
from collect_named_melee_actions import ROOT,EV,ref,save

# Explicit reviewed MC assignments, never graph traversal order. Shared item
# families deliberately share a presentation; native gates remain unresolved.
PRIMARY={
 'Towering Barricade':'E3FADAF7','Rally Barricade':'E3FADAF7',
 'Healing Rift':'FE3A7B48','Empowering Rift':'FE3A7B48',
 "Acrobat's Dodge":'270E8F8D','Phoenix Dive':'5C0ABB85',
 'Glacial Quake':'520F02FD',"Winter's Wrath":'C6A11D39',
 'Spectral Blades':'7D5F686F','Ward of Dawn':'93C50E7E','Sentinel Shield':'E1E50806',
 'Nova Warp':'8BAEDCE2','Golden Gun: Deadshot':'AFA95A4A','Golden Gun: Marksman':'AFA95A4A',
 'Blade Barrage':'F0640B4C','Hammer of Sol':'141000BF','Burning Maul':'334F4A72',
 'Daybreak':'5953385A','Well of Radiance':'62684025','Song of Flame':'E22C218E',
 'Arc Staff':'ABC3E122','Fists of Havoc':'B5EFE5F7','Thundercrash':'39961203',
 # Equipped 80DE11FE sets 62EF4753=1 on the shared graph. Both cast sequences select W7.
 'Stormtrance':'461930FB','Chaos Reach':'FC7E9BEF',
}
LEGACY={489583096,489583097,25156515,25156514,119041299,119041298,3769507633,1081893460}


def need(value,message):
    if not value:raise ValueError(message)


def write(path,value):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf-8')


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    for key in ('routes','conversion','pose-review','out'):ap.add_argument('--'+key,type=Path,required=True)
    a=ap.parse_args();out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    routes=json.loads(a.routes.read_bytes());conversion=json.loads(a.conversion.read_bytes())
    for source in routes['inputs'].values():
        need(ref(source['path'])['sha256']==source['sha256'],'Source input changed: '+source['path'])
    need(ref(routes['source_lock']['path'])==routes['source_lock'],'Source lock changed')
    for key in ('runtime','source_contract','primary'):
        for clip in conversion['clips']:need(ref(clip[key]['path'])==clip[key],'Converted input changed')
    need(ref(conversion['blockbench']['path'])==conversion['blockbench'],'BB changed')
    for i in range(1,5):need((a.pose_review/f'poses_{i:02d}.png').is_file(),'Missing batch assignment sheet')
    # Include failed source identity in numbering so repairing it does not renumber
    # any already published action or confuse a tracking-player packet.
    unique=json.loads(_project_path(Path(conversion['routes']['path'])).read_bytes())['routes']
    ids={r['clip_hash']:77+i for i,r in enumerate(sorted(unique,key=lambda r:r['clip_hash']))}
    by_clip={json.loads(_project_path(Path(c['runtime']['path'])).read_bytes())['source_clip']:c for c in conversion['clips']}
    assets=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations')
    actions=[];installed=[]
    for tag,c in sorted(by_clip.items()):
        source=_project_path(Path(c['runtime']['path']));d=json.loads(source.read_bytes());target=assets/source.name
        need(not target.exists()or ref(target)['sha256']==c['runtime']['sha256'],'Refuse edited runtime '+str(target))
        need(1<=d['length_ticks']<=240,'Source duration exceeds common playback contract')
        actions.append(dict(action=ids[tag],clip=c['name'],duration_ticks=d['length_ticks'],target_scope=d['target_scope'],
            source_clip=tag,source_phase=None,native_phase_verified=False,native_event_time_verified=False))
        installed.append(dict(source=c['runtime'],target=ref(source)|{'path':str(target)},source_contract=c['source_contract'],primary=c['primary']))
    bindings=[];seen=set();missed=[]
    for r in routes['routes']:
        if r['clip_hash']not in by_clip:continue
        for ctx in r['catalog_contexts']:
            sig=(r['inventory_hash'],ctx['character_class'],ctx['element'],ctx['category'],r['action_key'],r['clip_hash'])
            if sig in seen:continue
            seen.add(sig)
            primary=ctx['category']in('class','super')and PRIMARY.get(ctx['name'])==r['action_key']
            bindings.append(dict(character_class=ctx['character_class'],element=ctx['element'],category=ctx['category'],
                inventory_hash=r['inventory_hash'],title=ctx['name_zh'],action=ids[r['clip_hash']],source_key=r['action_key'],
                MC_primary=primary,native_phase_verified=False,item_modifier_phase_selection_verified=False))
    for inventory in {b['inventory_hash']for b in bindings if b['category']in('class','super')}:
        need(sum(b['MC_primary']for b in bindings if b['inventory_hash']==inventory)==1,'Ambiguous MC primary '+str(inventory))
    contract=_project_path(ROOT/'src/main/resources/data/destiny2mod/guardian_native_sequence_actions.json')
    document=dict(schema=1,source_version=routes['source_version'],actions=actions,bindings=bindings,
        source_phase_assignment='Explicit MC presentation adaptation; native phase/gates/event remain unverified.',
        regular_entry='class: V / super: F; legacy Arc preserves its simulation and replaces cast pose',
        extra_entry='K catalogue: independent server-owned animation playback; no gameplay event')
    need(not contract.exists()or json.loads(contract.read_bytes())==document,'Native sequence contract changed; preserve/reconcile explicitly')
    coverage=EV/'coverage.json';matrix=EV/'coverage.md';rows=json.loads(coverage.read_bytes())
    shutil.copy2(coverage,out/'previous_coverage.json');shutil.copy2(matrix,out/'previous_coverage.md')
    old=copy.deepcopy(rows);by_item=collections.defaultdict(list)
    for b in bindings:by_item[(b['character_class'],b['element'],b['category'],b['inventory_hash'])].append(b)
    for row in rows:
        key=(row['character_class'],row['element'],row['category'],row['inventory_hash'])
        own=by_item.get(key)
        if not own:continue
        primary=next((b for b in own if b['MC_primary']),None)
        hashes=sorted({next(a['source_clip']for a in actions if a['action']==b['action'])for b in own})
        row.update(native_binding='exact_item_owned_typed334B_request_conditional',extracted=True,converted=True,integrated=True,
            native_animation_hash=next((a['source_clip']for a in actions if primary and a['action']==primary['action']),hashes[0]),
            native_animation_hashes=hashes,integrated_native_animation_hashes=hashes,
            source_version=routes['source_version'],source_view=None,source_phase=None,target_view='tp',
            native_graph_activation_verified=False,item_modifier_phase_selection_verified=False,complete_native_composition=False,
            source_events_verified=False,independent_FP_extracted=False,independent_FP_converted=False,independent_FP_integrated=False,
            first_person_verified=False,third_person_verified=False,multiplayer_verified=False,game_verified=False,
            batch_record='docs/NATIVE_PRIORITY_ACTION_BATCH_2026-10-12.md',status_updated='2026-10-12',
            animation_only_available=row['mod_status']=='missing',configuration_available=True,
            source_binding_evidence=str(a.routes.resolve().relative_to(ROOT)).replace('\\','/'),
            source_binding_evidence_sha256=ref(a.routes)['sha256'],
            animation_entry='V_or_F'if primary else 'K_catalogue_independent_action',
            source_phase_verified=False,MC_primary_assignment_is_adaptation=bool(primary),
            mc_adaptation=dict(action_ids=sorted({b['action']for b in own}),primary_action=primary['action']if primary else None,
                damage_created=False,energy_consumed=False,server_root_motion_created=False,original_event_time_verified=False),
            gap='原版条件身体动作已接MC源码；独立FP、实时混合、原版阶段/事件及实机待处理。'+
                ('保留原有MC技能逻辑；仅替换身体动作。'if row['inventory_hash']in LEGACY else '新增入口只播动作；效果、能量和实际位移待接入。'))
    need([r['mod_status']for r in rows]==[r['mod_status']for r in old],'Gameplay status promoted')
    # Publish only after every contract and source input has passed the single
    # structural check. This is not a build, animation replay or game test.
    for entry in installed:
        target=_project_path(Path(entry['target']['path']));target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(entry['source']['path'],target)
    write(contract,document);write(coverage,rows)
    mapped=sum(bool(r.get('integrated_native_animation_hashes'))for r in rows)
    only=sum(bool(r.get('animation_only_available'))and r['mod_status']=='missing'for r in rows)
    core=[r for r in rows if r['category']in('class','melee','super','grenade')]
    missing=[r for r in core if not r.get('integrated_native_animation_hashes')]
    labels={'titan':'泰坦','hunter':'猎人','warlock':'术士','arc':'电弧','solar':'烈日','void':'虚空','stasis':'冰影'}
    lines=matrix.read_text('utf-8').splitlines()
    for i,line in enumerate(lines):
        if line.startswith('当前43项'):lines[i]=f'当前43项部分技能效果、390项效果缺失；其中{only}条只有动作。{mapped}条目录记录有条件源身体动作源码接线，其中新批次37条职业技能/超能有V/F入口，5条星相/移动仅K目录独立播放；原版阶段和实机均未验收。核心技能仍有{len(missing)}条缺原版动作接线。'
        if line.startswith('最新手雷及序列'):lines[i]='最新批次见`docs/NATIVE_PRIORITY_ACTION_BATCH_2026-10-12.md`；协议25本批仍未构建、打包或实机。累计片段与各入口口径见该记录。'
        for kind in ('titan','hunter','warlock'):
            for element in ('arc','solar','void','stasis'):
                prefix=f'| {labels[kind]} | {labels[element]} |'
                if line.startswith(prefix):
                    bucket=[r for r in rows if r['character_class']==kind and r['element']==element];partial=sum(r['mod_status']!='missing'for r in bucket);n=sum(bool(r.get('integrated_native_animation_hashes'))for r in bucket)
                    lines[i]=f'{prefix} {partial} | {len(bucket)-partial} | {n} / {n} / {n} / 0 |'
        for key,own in by_item.items():
            if f'`{key[3]}`'in line:
                columns=line.split('|');columns[5]=' V/F 条件动作 'if any(b['MC_primary']for b in own)else' K目录独立动作 ';columns[6]=' 条件请求绑定 / 已转换 / 已接源码 / 未实机 ';columns[7]=' 独立FP待提取 ';lines[i]='|'.join(columns)
    matrix.write_text('\n'.join(lines)+'\n',encoding='utf-8')
    record=dict(source_version=routes['source_version'],routes=ref(a.routes),conversion=ref(a.conversion),contract=ref(contract),
        installed=installed,blockbench=conversion['blockbench'],pose_assignment_sheets=[ref(a.pose_review/f'poses_{i:02d}.png')for i in range(1,5)],
        explicit_MC_primary_by_name=PRIMARY,regular_skill_entries=len({b['inventory_hash']for b in bindings if b['MC_primary']}),
        catalogue_only_entries=len({b['inventory_hash']for b in bindings if not any(x['MC_primary']for x in bindings if x['inventory_hash']==b['inventory_hash'])}),
        counts=dict(converted=len(actions),source_candidates=len(unique),bindings=len(bindings),max_action=max(a['action']for a in actions),
            newly_mapped_rows=len(by_item),all_native_animation_rows=mapped,animation_only_missing_gameplay_rows=only,core_missing=len(missing),new_gameplay=0),
        failures=conversion['failures'],remaining_core_skills=[{k:r[k]for k in('character_class','element','category','inventory_hash','name','name_zh')}for r in missing],
        compiled=False,packaged=False,deployed=False,first_person_game_verified=False,third_person_game_verified=False,multiplayer_verified=False,
        all_skill_actions_complete=False)
    report=out/'integration_record.json';save(report,record)
    for name in ('current_work_index.json','active_sample.json'):
        path=EV/name;shutil.copy2(path,out/('previous_'+name));current=json.loads(path.read_bytes())
        current.update(priority_action_batch_20261012=ref(report),latest_native_MC_Blockbench=conversion['blockbench'],all_skill_actions_complete=False)
        if name=='current_work_index.json':
            current['task_status']='remaining_native_skill_actions_in_progress';current['coverage'].update(matrix=ref(matrix),rows=ref(coverage),animation_only_rows_with_missing_gameplay=only)
            stage=current['native_skill_stages'];stage['priority_batch_counts']=record['counts']
            stage.update(animation_only_native_skill_entries=only,all_native_animation_skill_element_entries=mapped,
                pre_priority_source_count_scope='Flat21/39 source subtotals predate the priority batch; new source counts are separate in priority_batch_counts. No native phase/view/gameplay acceptance is promoted.')
            stage['current_batch_counts'].update(animation_only_skill_entries=only,all_native_animation_entries=mapped,
                priority_body_runtime_identities=len(actions),priority_regular_core_rows=record['regular_skill_entries'],
                priority_catalogue_only_rows=record['catalogue_only_entries'],core_rows_with_native_body_action=len(core)-len(missing),core_rows_without_native_body_action=len(missing))
        else:current['active_work']='Priority body action batch source-wired. Remaining 11 melee + Thruster, original phases/FP/events, roaming attacks and game tests remain open.'
        write(path,current)
    print(json.dumps(record['counts'],ensure_ascii=False))


if __name__=='__main__':main()
