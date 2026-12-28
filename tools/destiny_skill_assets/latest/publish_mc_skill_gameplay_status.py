"""Overlay explicit MC gameplay profiles onto retained source-animation evidence.

Never regenerate native binding/FP/TP/game verification from gameplay flags.
The output snapshot is immutable; use a new --out directory for every run.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import datetime
import hashlib
import json
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
BASE = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
DATA = _project_path(ROOT / 'src/main/resources/data/destiny2mod')
CLASSES = {'titan': '泰坦', 'hunter': '猎人', 'warlock': '术士'}
ELEMENTS = {'arc': '电弧', 'solar': '烈日', 'void': '虚空', 'stasis': '冰影'}
CATEGORIES = {'grenade': '手雷', 'melee': '充能近战', 'class': '职业技能', 'movement': '跳跃/移动', 'super': '超能', 'aspect': '星相', 'fragment': '碎片'}


def read(path):
    return json.loads(path.read_text('utf-8'))


def write(path, value):
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def receipt(path):
    return {'path': str(path), 'bytes': path.stat().st_size, 'sha256': hashlib.sha256(path.read_bytes()).hexdigest()}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    out = args.out.resolve()
    if out.exists():
        raise SystemExit('Refusing to overwrite evidence snapshot: ' + str(out))
    out.mkdir(parents=True)
    rows = read(_project_path(BASE / 'coverage.json'))
    for name in ('coverage.json', 'coverage.md', 'current_work_index.json'):
        (out / ('previous_' + name)).write_bytes((_project_path(BASE / name)).read_bytes())
    profiles = {}
    sources = []
    for category in ('melee', 'grenade', 'class', 'super'):
        path = DATA / f'guardian_native_{category}_gameplay.json'
        value = read(path)
        assert value['parameter_origin'] == 'MC_adapter' and value['native_release_timing_confirmed'] is False
        sources.append(receipt(path))
        for p in value['entries']:
            key = (category, p['inventory_hash'])
            assert key not in profiles
            profiles[key] = (p, path.relative_to(ROOT).as_posix())
    path=DATA/'guardian_native_roaming_supers.json'
    value=read(path)
    assert value['parameter_origin']=='MC_adapter' and value['native_release_timing_confirmed'] is False
    sources.append(receipt(path))
    for p in value['entries']:
        key=('super',p['inventory_hash'])
        assert key not in profiles
        profiles[key]=(p,path.relative_to(ROOT).as_posix())
    mobility=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/GuardianMobility.java')
    sources.append(receipt(mobility))
    movement_names={'High Jump','Strafe Jump','Triple Jump','Catapult Lift','High Lift','Strafe Lift','Burst Glide','Strafe Glide','Balanced Glide','Blink'}
    for r in read(DATA/'guardian_skill_definitions.json')['entries']:
        if r['category']=='movement':
            assert r['name'] in movement_names
            profiles[('movement',r['inventory_hash'])]=({'inventory_hash':r['inventory_hash'],'character_class':r['character_class'],
                'element':r['element'],'release_tick':0,'remaining':['MC movement transport; native per-variant controllers/camera not decoded.']},mobility.relative_to(ROOT).as_posix())
    changed = []
    for r in rows:
        pair = profiles.get((r['category'], r['inventory_hash']))
        if pair is None:
            continue
        p, evidence = pair
        assert p['element'] == r['element']
        assert p.get('character_class', r['character_class']) == r['character_class']
        before = dict(r)
        r.update(mod_status='partial_mc_gameplay_adapter', runtime_available=True,
                 gameplay_implemented=True, configuration_available=True,
                 animation_only_available=False, implementation_scope='partial_MC_gameplay_adapter; source_body_status_preserved',
                 gameplay_parameters_origin='MC_adapter', native_release_timing_confirmed=False,
                 gameplay_profile=evidence, status_updated='2026-10-12',
                 gameplay_game_verified=False, full_skill_acceptance=False)
        r.setdefault('gap_before_mc_gameplay_20261012', before.get('gap'))
        r['gap'] = ('MC基础玩法已接服务端固定释放时点、能量/冷却、碰撞及清理；数值与时点为MC适配。'
                    '原版完整阶段/事件、独立FP差异、完整特效、被动联动及逐技能三视角/多人实机仍待完成。')
        limits = p.get('remaining', p.get('limits', []))
        if limits:
            r['mc_gameplay_limits'] = limits
        r.setdefault('mc_adaptation_before_effects_20261012', before.get('mc_adaptation'))
        r['mc_gameplay_20261012'] = dict(release_tick=p['release_tick'],
            energy_consumed=r['category']!='movement', server_owned=True, preview_has_gameplay=False,
            native_event=False, profile=evidence, full_native_fidelity=False)
        changed.append({'character_class': r['character_class'], 'element': r['element'],
                        'category': r['category'], 'inventory_hash': r['inventory_hash'],
                        'name_zh': r['name_zh'], 'before': before['mod_status'],
                        'native_binding_unchanged': r['native_binding'], 'profile': evidence})
    assert all(any(c['category'] == cat and c['inventory_hash'] == h for c in changed) for cat, h in profiles)
    write(_project_path(BASE / 'coverage.json'), rows)
    partial = lambda r: r['mod_status'].startswith('partial')
    stats = dict(class_option_rows=len(rows), partial_gameplay_rows=sum(map(partial, rows)),
                 missing_gameplay_rows=sum(r['mod_status'] == 'missing' for r in rows),
                 mc_profile_unique_skills=len(profiles), mc_profile_class_rows=len(changed),
                 newly_nonmissing_class_rows=sum(c['before'] == 'missing' for c in changed),
                 source_body_rows=sum(bool(r.get('integrated')) for r in rows),
                 animation_only_rows=sum(bool(r.get('integrated')) and not partial(r) for r in rows),
                 core_rows=sum(r['category'] in ('grenade', 'melee', 'class', 'super') for r in rows),
                 core_partial_rows=sum(partial(r) and r['category'] in ('grenade', 'melee', 'class', 'super') for r in rows),
                 core_missing_rows=sum(r['mod_status'] == 'missing' and r['category'] in ('grenade', 'melee', 'class', 'super') for r in rows),
                 passive_effect_rows=sum(bool(r.get('passive_effect_implemented')) for r in rows),
                 basic_rows=sum(r['category'] not in ('aspect','fragment') for r in rows),
                 basic_partial_rows=sum(partial(r) and r['category'] not in ('aspect','fragment') for r in rows),
                 aspects_fragments_deferred=True, substitute_skill_vfx_enabled=False,
                 full_skill_acceptance_rows=0)
    lines = ['# 四元素三职业覆盖矩阵（当前源码核对）', '',
             '语义Manifest：`244213.26.06.29.2000-1-bnet.65864`；动画/模型资源：`245048.26.10.05.2202.v500_live.main`。两者版本独立。', '',
             f"433条职业内选项：{stats['partial_gameplay_rows']}项部分玩法，{stats['missing_gameplay_rows']}项玩法缺失。不是独立动画数量。",
             f"核心主动技能{stats['core_partial_rows']}/{stats['core_rows']}有部分MC玩法；连同移动{stats['basic_partial_rows']}/{stats['basic_rows']}有基础接线。目录源身体接线{stats['source_body_rows']}条，新增玩法不补原版动画证据。",
             '“部分”不是完整原版技能验收。MC释放tick、伤害、范围、冷却与原版事件/数值分开记录；未升级任何原版事件或实机字段。',
             '原版mesh注册31条（27 TP、4独立FP），实际使用15套手持资源；模型库21套加1套原组件派生。世界投射物方向/旋转仍为明确MC适配。',
             '当前报告：`docs/NATIVE_SKILL_GAMEPLAY_EFFECTS_2026-10-12.md`；原版VFX研究：`docs/NATIVE_SKILL_EFFECTS_245048_2026-10-12.md`。', '',
             '| 职业 | 元素 | 部分玩法 | 玩法缺失 | 源身体提取/转换/接线 | 完整验收 |', '|---|---|---:|---:|---|---:|']
    for cls in CLASSES:
        for el in ELEMENTS:
            subset = [r for r in rows if r['character_class'] == cls and r['element'] == el]
            lines.append(f"| {CLASSES[cls]} | {ELEMENTS[el]} | {sum(map(partial, subset))} | {sum(r['mod_status']=='missing' for r in subset)} | {sum(bool(r.get('extracted')) for r in subset)} / {sum(bool(r.get('converted')) for r in subset)} / {sum(bool(r.get('integrated')) for r in subset)} | 0 |")
    for cls in CLASSES:
        for el in ELEMENTS:
            lines += ['', f'## {CLASSES[cls]} × {ELEMENTS[el]}', '',
                      '| 类别 | 技能 | Inventory hash | 玩法 | 源身体 | 原版事件 | 完整实机 |', '|---|---|---|---|---|---|---|']
            for r in rows:
                if r['character_class'] != cls or r['element'] != el:
                    continue
                label = 'MC基础部分' if r.get('gameplay_profile') else '已有部分' if partial(r) else '缺失'
                body = '已接源码' if r.get('integrated') else '未绑定'
                lines.append(f"| {CATEGORIES[r['category']]} | {r['name_zh']} / {r['name']} | `{r['inventory_hash']}` | {label} | {body} | {'已证实' if r.get('source_events_verified') else '未证实'} | 未验收 |")
    lines += ['', '## 保留缺口', '',
              '- 11项近战源动作未绑定；共享默认动作不能证明命名技能选择。',
              '- 原版粒子16项声明已提取，14项可解表达式；两个program含未支持0x5D。发射/host bank/调度/材质运行时未恢复，完整原版粒子接入0。',
              '- 星相/碎片效果按用户要求暂缓；保存配置不计效果实现。持续超能、输入阶段及部分技能特有语义仍有细节缺口。',
              '- 用户要求移除全部自制技能特效；当前原版VFX未解出的部分留空，不再使用MC粒子/程序面片替代。',
              '- 服务端GameTest、真实客户端同步检查及完整逐技能三视角实机验收分别记录，不互相替代。',
              '- 用户已批准K页扩展、冰影暂时默认解锁；保留用户模型和旧脉冲特效研究。']
    (_project_path(BASE / 'coverage.md')).write_text('\n'.join(lines) + '\n', encoding='utf-8')
    runtime = read(DATA / 'guardian_skill_definitions.json')
    for r in runtime['entries']:
        if (r['category'], r['inventory_hash']) in profiles:
            r['runtime_available'] = True
            r['runtime_scope'] = 'partial_MC_gameplay_adapter; native_event_and_full_VFX_unverified'
    write(DATA / 'guardian_skill_definitions.json', runtime)
    catalog_path = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/skill_catalog.json')
    catalog = read(catalog_path)
    status = {(r['character_class'], r['element'], r['category'], r['inventory_hash']): r['mod_status'] for r in rows}
    for r in catalog['entries']:
        r['mod_status'] = status[r['character_class'], r['element'], r['category'], r['inventory_hash']]
    write(catalog_path, catalog)
    record = dict(schema=1, generated_utc=datetime.datetime.now(datetime.timezone.utc).isoformat(),
                  original_source_status_preserved=True, full_acceptance=False, counts=stats,
                  profiles=sources, changed=changed,
                  outputs=[receipt(_project_path(BASE / 'coverage.json')), receipt(_project_path(BASE / 'coverage.md')), receipt(DATA / 'guardian_skill_definitions.json'), receipt(catalog_path)])
    write(out / 'gameplay_status_receipt.json', record)
    print(json.dumps(stats))


if __name__ == '__main__':
    main()
