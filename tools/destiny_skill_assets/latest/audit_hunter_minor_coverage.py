"""Record the actual Hunter melee/class/movement consumers, separately from native gaps.

This is a source audit, not an automated declaration of visual acceptance.
"""
import argparse
import hashlib
import json
from collections import Counter
from pathlib import Path


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    args = ap.parse_args()
    root = Path(__file__).resolve().parents[3]
    data = root / 'src/main/resources/data/destiny2mod'
    source = root / 'src/main/java/com/atlanticpho/destiny2mod'
    definitions = json.loads((data / 'guardian_skill_definitions.json').read_bytes())
    owned = [e for e in definitions['entries'] if e['character_class'] == 'hunter'
             and e['category'] in ('melee', 'class', 'movement')]
    profiles = {e['inventory_hash']: e for e in json.loads((data / 'guardian_native_melee_gameplay.json').read_bytes())['entries']}
    base = dict(selection='GuardianSkillDefinitions -> GuardianSkillSelection/GuardianSkillClient: exact inventory hash retained',
                request='AbilityRequestPacket.handle -> GuardianAbilities.request',
                source_verified=False, live_verified_this_round=False, visual_accepted=False)
    rows = []
    for e in owned:
        row = dict(base, inventory_hash=e['inventory_hash'], name=e['name'], name_zh=e['name_zh'],
                   element=e['element'], category=e['category'], catalogue_runtime_available=e.get('runtime_available', False))
        h = e['inventory_hash']
        if e['category'] == 'movement':
            blink = e['name'] == 'Blink'
            row.update(request='GuardianJumpPacket.handle -> GuardianMovementEvents.requestJump -> GuardianMobility.request',
                gameplay=('Actual GuardianMobility Flight/BLINK_READY; accepted action42; collision-swept teleport, explicit MC distance/cooldown adapter'
                          if blink else 'Actual selected High/Strafe/Triple option, charge limit1/2; .72/.52 vertical, Strafe+.18 horizontal explicit MC adapter; NativeHunterSuperMovement grant wrapper'),
                action='GuardianActionAuthority accepted HUNTER_BLINK42' if blink else 'GuardianActionAuthority accepted HUNTER_JUMP34',
                fp='NativeGuardianFPAssets per-actor original FP context where supported; legacy hunter_jump/blink_fp assets are MC-authored, not proof of original binding',
                tp='NativeHunterAirActionClient retains accepted identity; NativeGuardianAirPose selects original held-context air body where profile exists; full native air rig/aux input composition remains open',
                vfx='GuardianElementFx generic impact at actual departure/arrival' if blink else 'No dedicated source jump particle consumer confirmed',
                audio='No dedicated original jump audio consumer confirmed',
                cancel_cleanup='GuardianMobility exact owner/world/class/loadout eligibility + STOP; NativeHunterAirActionClient world/identity ledger; landing restores air charges',
                remaining=['Original Hunter jump/Blink movement kernel not recovered; movement remains explicit MC adapter',
                           'Dedicated original FP/TP jump request and full source VFX/audio are not established by catalogue availability'],
                evidence=['ability/GuardianMobility.java', 'armor/GuardianMovementEvents.java',
                          'client/NativeHunterAirActionClient.java', 'client/animation/NativeGuardianAirPose.java'])
        elif e['category'] == 'class':
            acrobat = e['name'] == "Acrobat's Dodge"
            gambler = e['name'] == "Gambler's Dodge"
            row.update(request=('AbilityRequestPacket slot0 -> NativeClassAnimations.request -> NativeMeleeAnimations.requestAction'
                        if acrobat else 'AbilityClient -> ThrusterRequestPacket real directional keys -> ArcClassAbilities.dodge; slot0 fallback uses same consumer'),
                gameplay=('NativeClassGameplay ACROBAT: release starts owned collision-resolved jump/landing Motion; actual landing grants radiant owner/allies; parameters explicitly MC_adapter'
                    if acrobat else 'ArcClassAbilities.tickNativeDodge consumes original directional displacement and real collision-resolved owner position; '
                    + ('actual nearby-visible-enemy reward restores exactly one selected melee charge through NativeHunterDodgeRewards (fixed this round)'
                       if gambler else 'MarksmanDodgeSample.activate cancels current reload, collects actual nearby ammo pickups, refills equipped weapon slots0..2 from AmmoEconomy')),
                action='NativeSequenceAnimations exact selected Acrobat source actions' if acrobat else 'Native directional47/52/53/54 Marksman or48/55/56/57 Gambler',
                fp='Current action cast-arm bridge; complete original dedicated FP clip binding not established',
                tp=('Original Acrobat sequence source clips; original gameplay release event/physics not recovered'
                    if acrobat else 'Original four-direction body clips A9F9/AD90/AD92/ADC6 or A8D5/A8CA/ADC4/ADC7 plus original displacement'),
                vfx='Actual impact sends GuardianElementFx at landing' if acrobat else 'No dedicated original dodge VFX consumer confirmed',
                audio='Actual landing BEACON_POWER_SELECT vanilla sound' if acrobat else 'No original dodge audio consumer confirmed',
                cancel_cleanup='Exact owner/world/class/loadout eligibility; actual action STOP and owned state cleanup; reward timer/radius remain MC_adapter',
                remaining=['Dedicated original FP/VFX/audio completeness not established',
                           'Actual ability reward/landing timing and movement enhancement still contain explicitly identified MC adapters'],
                evidence=['ability/NativeClassAnimations.java', 'ability/NativeClassGameplay.java'] if acrobat else
                         ['ability/ArcClassAbilities.java', 'ability/MarksmanDodgeSample.java', 'ability/GamblerDodgeMotion.java', 'ability/NativeHunterDodgeRewards.java'])
        else:
            row.update(profile=profiles.get(h), cancel_cleanup='NativeMeleeAnimations cast owner/selected/world identity; NativeMeleeGameplay clears only owned projectiles/dashes/statuses; persistent earned reserve charges survive cancel',
                evidence=['ability/NativeMeleeAnimations.java', 'ability/NativeMeleeGameplay.java', 'ability/NativeMeleeStatuses.java'])
            if h == 2716335211:
                row.update(gameplay='ArcClassAbilities: accepted powered melee, actual target damage; final blow heals and increments combo capped3/400ticks, resets class energy; all numeric gameplay/timing MC_adapter',
                    action='Action25; blank imported clip no longer intercepts actual combination_blow branch (fixed this round)',
                    fp='Existing MC cast-arm bridge', tp='Existing MC combination_blow; native own clip is missing',
                    vfx='ArcVisualPacket kind2 at actual powered melee event', audio='No dedicated original Combination audio consumer confirmed',
                    remaining=['Native own FP/TP source action, source VFX/audio and original damage/release parameters missing'])
            elif h == 1139822081:
                row.update(request='NativeMeleeAnimations.request special-case -> VoidHunterAbilities.request',
                    gameplay='Actual owned trap projectile/impact -> one-shot trigger damage + slow/weaken; no sustained smoke-cloud damage or allied invisibility consumer',
                    action='Accepted49 native_245048_snare_a8d8', fp='MC cast-arm bridge; native FP binding unresolved',
                    tp='Own original A8D8 conditional sparse upper-body import; complete clip/auxiliary/event composition unresolved',
                    vfx='No original smoke effect consumer in VoidHunterAbilities', audio='SNOWBALL_THROW vanilla at actual release',
                    cancel_cleanup='VoidHunterAbilities exact owner/world/action identity, cancel transport/trap and remove owned slow/weaken modifiers',
                    remaining=['Catalogue smoke DOT and nearby ally invisibility are absent', 'Native smoke VFX/audio and full FP/TP action not complete',
                               'Original DOT cadence is unknown; no arbitrary MC cadence has been added'])
                row['evidence'] += ['ability/VoidHunterAbilities.java']
            elif h in (4016776972, 4016776974, 4016776975, 4016776973):
                proximity = h == 4016776973
                own = {4016776972: 'native_245048_knife_trick_ab11',4016776974:'native_245048_snare_a80a',
                       4016776975:'native_245048_weighted_knife_ab51',4016776973:'native_245048_snare_a80a'}[h]
                details = {4016776972:'Three individually owned projectiles and actual contact scorch/damage',
                    4016776974:'Own projectile/contact; explicit MC top-quarter precision region grants radiant',
                    4016776975:'Own projectile/contact; explicit MC precision damage, scorched-target ignition and precision final-blow class-energy reset',
                    4016776973:'Own projectile/actual surface anchor -> arm/trap/proximity burst and source lifecycle'}[h]
                row.update(gameplay=details+'; native lifecycle identity retained, damage/physics and selected release tick are explicitly MC_adapter',
                    action=own, fp='Existing cast-arm bridge plus original held/rigid source prop consumer where available; full original FP actor action is not established',
                    tp='Own original conditional sparse upper-body clip; complete source native action auxiliary/event binding remains partial',
                    vfx='NativeProximityKnifeEvents -> NativeProximityKnifePresentation original sequences/emitter/held/anchor paths' if proximity else
                        'NativeHunterSolarKnifeEvents -> NativeHunterSolarKnifePresentation original cast/release/contact/tail sequences and held/rigid props',
                    audio='Source sound event completeness not established by the particle/prop route; original audio remains partial',
                    remaining=['Full original FP/TP action composition/event semantics and source sound completeness remain unresolved',
                               'Particle integration and finite source checks do not establish live or visual acceptance'])
                prefix='ProximityKnife' if proximity else 'HunterSolarKnife'
                row['evidence'] += ['ability/Native'+prefix+'Events.java', 'client/render/Native'+prefix+'Presentation.java']
            else:
                details={2716335210:'Actual strike and blind target/amplify owner/bolt-charge consumers',
                         1341767667:'Two persistent charges, independently owned tracking/bouncing projectile, slow and same-owner two-hit freeze consumers',
                         1139822080:'Owned dash with once-per-target damage, debuff bonus, per-hit shield and first-kill shield/energy consumers'}[h]
                row.update(gameplay=details+'; all gameplay numbers, release ticks and physical values are explicit MC_adapter',
                    action='Action9; blank imported clip no longer intercepts existing basic_melee branch (fixed this round)',
                    fp='Existing MC cast-arm bridge; own original clip not bound',tp='Existing MC basic_melee; own original clip not bound',
                    vfx='Existing generic element/projectile presentation; own original cast/contact sequence not bound',
                    audio='No dedicated original skill audio consumer confirmed',
                    remaining=['Original own FP/TP action, original VFX/audio and native release/damage/physics not recovered'])
                if h==1139822080: row['remaining'].append('Catalogue opportunistic-mark passive is absent')
                if h==1341767667: row['remaining'].append('Own selected local9A86D6A8 -> nested1704C36C ->80A8AB7C candidate needs actual request edge; unrelated sibling DBF8E420 is excluded')
        rows.append(row)
    assert len(rows)==31 and Counter(r['category'] for r in rows)==Counter({'class':9,'movement':13,'melee':9})
    files={data/'guardian_skill_definitions.json', data/'guardian_native_melee_gameplay.json', Path(__file__)}
    for row in rows:
        files.update(source / p for p in row['evidence'])
    references=[]
    for p in sorted(files):
        if not p.is_file():
            raise FileNotFoundError(p)
        references.append(dict(path=str(p),bytes=p.stat().st_size,sha256=hashlib.sha256(p.read_bytes()).hexdigest()))
    out=args.out.resolve();out.mkdir(parents=True,exist_ok=True)
    receipt=dict(schema=1,scope='Hunter 4 elements, melee/class/movement only; shared grenades excluded',
        classification=dict(audited=len(rows),categories=dict(Counter(r['category'] for r in rows)),
                            catalogue_true_is_completion=False,source_audit_is_live_validation=False),
        actual_fixes=['Empty imported clip no longer intercepts real action9/25 dispatch',
                      'Real Gambler enemy/reward tick now restores exactly one selected reserve charge, including Withering1->2'],
        finite_result=str(out/'finite/result.json'),source_references=references,skills=rows,
        game_started=False,gradle_started=False,visual_acceptance=False)
    (out/'hunter-minor-coverage.json').write_text(json.dumps(receipt,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    text='''猎人小技能核对：31 项（职业9、移动13、近战9），共用手雷由主任务处理。

这轮实际修了两处公共漏调用：
1. 空的导入动作不再抢占普通近战和组合打击。现在恢复的是既有 MC 动作，不代表原版动作已经补齐。
2. 赌徒闪身在已有的实际敌人/时点判定后，补回一个选定近战充能。枯萎之刃还剩一充时也能补到两充，另一格的充能时间不会被乱清。
7 个当前源文件有限编译通过；10 个存档充能状态和8个实际动作分发断言通过。没有启动游戏。

查到的主要缺口：
- 枯萎之刃、迷惑打击、幻影突击和组合打击仍缺自己的原版动作；通用动作恢复不能算这几项完成。
- 陷阱炸弹目前只有一次触发伤害和减速/削弱，没有说明要求的烟雾持续伤害和盟友隐身；原版烟雾特效/音频也没接齐。持续伤害的原节拍未确认，这轮没有随意加一个周期冒充原版。
- 四属性闪身已经共用真实的原版四方向身体动作和位移。奖励时点、半径、充能数值仍有明确的 MC 适配。
- 普通二/三段跳实际走已接受的移动动作，身体可读取当前持物的原版空中资源；起跳物理、完整原版动作组合及专属特效/音频并未全部还原。
- 四种烈日飞刀有自己的持有物、投射物、接触和尾部特效链，不能据此认定原版第一/第三人称动作和全部音频完成。

每一项的实际请求、伤害/奖励、动作、第一/第三人称、特效、音频、取消与清理路径在同目录 hunter-minor-coverage.json。
编译/有限断言、实机表现和用户认可分别记录；本轮没有把任一项新增标成实机通过。
'''
    (out/'README.txt').write_text(text,encoding='utf8')
    print(json.dumps(dict(path=str(out/'hunter-minor-coverage.json'),skills=len(rows),references=len(references))))


if __name__=='__main__':
    main()
