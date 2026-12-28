# 神性附着弱点球：机制与原始输入边界

最终服务器状态：2026-10-08 16:44:32.908，`All 8 required tests passed`。独立保存日志 `build/divinity-completion-20261008/divinity-eight-tests-164432.log`，SHA256 `dff9ac134b35e051ad9bb0e2434b5e8945e297e98ee92cb090e5d74ddce4d6bf`；结构化回执 `build/divinity-completion-20261008/server-final-8-pass-receipt.json`。下文保留中间失败及确切断点，客户端显示与原 FX/原生 getter 恢复分别验收。

## 已实现及服务器验收

神性实际枪击接受伤害后，按独立持有人、武器实例、目标累计连续命中。PvE 10 次、PvP 5 次，每次间隔至多 0.15 秒；未建立时断束超时或换目标清零。建立后的球附着真实目标，并在最后一次有效命中后保留 1.25 秒；宽限期间一击可续期。不同玩家的未完成进度不能相加，已经建立的多个玩家共享一个球，各自退出不会抹掉其他玩家的有效贡献。

球是服务端权威实体，通过 `SynchedEntityData` 同步宿主 ID、有效期限及 Penance 脉冲。枪械射线按真实球面而非包围盒角落碰撞，实体弹丸通过独立命中转发到宿主。只有命中球的精确伤害武器才应用原射击快照的目标精确伤害并产生精确命中回调；普通宿主身体命中保持原判定。球有硬遮挡，转发仍经过宿主自己的伤害、护盾及免疫路径。

通用伤害获得 15% 易伤，神性自身及 Penance 获得 30%，仅应用一次。每个已建立持有人维护自己的 Penance：首发维持 3.75 秒、之后每 3 秒在下一次真实有效命中触发；PvE/PvP 原单位 1060/520，通过现有 MOD 稀有度换算一次。二次伤害不会递归建立球。

`runDivinityGameTest` 六项真实服务器测试于 2026-10-08 15:48:22 通过，日志：`build/divinity-gametest/logs/latest.log`。覆盖实际 `GunItem.shoot` 建立、断束与换目标、移附、宽限续球与删除、真实墙遮挡、多人进度隔离及独立退出、他枪球精确伤害与身体伤害、15%/30% 不重复、首发与重复 Penance、训练目标零掉落/XP/货币/催化挑战进度。客户端显示验收另由本轮主交付记录汇总，不以服务器通过替代客户端显示验收。

随后客户端实际他枪命中发现球边缘可能被宿主的 MC 辅助瞄准膨胀体积抢先命中，已将存在有效球时的宿主普通碰撞余量设为零；Walker 仍保留其精确动画几何。客户端通过已同步球实体查询有效性，服务端伤害仍查询权威贡献状态。测试新增 `(.48,0,0)` 球边缘的完整 trace 必须先选球，以及包围盒角落的完整 trace 必须 MISS；包含新增断言的六项服务器复验于 16:07:49 全部通过，同一日志记录 `All 6 required tests passed`。

后续独立 review 发现原版穿透箭可能把球与宿主按两个实体 ID 消耗预算，实体子弹的球命中分支也需要保留原 AP 穿透规则。本轮新增两项实际飞行回归：`divinityVanillaPiercingArrowCountsCageAndHostOnce` 与 `divinityArmorPiercingBulletCountsCageAndHostOnce`。通过真实神性枪击建球后，分别发射 Piercing I 原版箭和携带原 AP `1968497646` 快照的 `DestinyBullet`，同轴穿过球/宿主、后方目标、第三目标，断言宿主只伤一次、后方受伤、第三不受伤。`build/weapon-followup-combat-20261008/divinity-final-photon.log` 的 16:21:41 记录为 8 项完成、2 项失败，不能记为 8 项 PASS。详细 `build/divinity-gametest/logs/debug.log` 记录箭失败于第三目标未伤断言，AP 子弹宿主实际 2.2999878 / 预期球精确伤害 3.2199998；两项正在处理，原先六项 PASS 不覆盖它们。

两项测试 fixture 随后增加零护甲头部物品防日晒，并在发射前将三目标的血量/无敌帧/着火状态一并重置；自然飞行日志记录真实 `ProjectileUtil` 所选实体及球/宿主 ID、前后血量。原预算上限、宿主只伤一次、球精确伤害断言均保留，仍须后续实际复验才能提升通过状态。

16:35:42 的 `build/weapon-followup-combat-20261008/divinity-final-server.log` 记录为 8 项完成、1 项失败。仅强制真实飞行路线所在区块、等待 ticket 传播后，箭和子弹均取得自然服务器 tick 与自然 `onHitEntity`；目标无着火。箭的宿主/后方/第三目标血量分别为 1021.7/1022/1024，AP 子弹亦为 1021.7/1022/1024，但 AP 预期球精确伤害仍为 3.2199998。自然首命中均为 Zombie 身体，**没有命中球**，因此箭的原血量预算通过不能证明球与宿主去重已经覆盖。两测现已加入自然首命中必须等于该宿主的球实体 ID 的断言，并在每个真实 tick 只读记录球的世界身份、可命中谓词、搜索候选及球面/身体入射距离；8 项全部通过的状态仍未建立。

16:41:17 的 `build/weapon-followup-combat-20261008/divinity-candidate-walker.log` 在新增首命中断言后如实记录两项失败。球 ID 26/31 均实际进入各自 `ProjectileUtil` 同范围的无谓词与真实可命中谓词查询，世界/宿主身份、alive、pickable、canBeHitByProjectile、canHitEntity、搜索交集全部有效；接触 tick 的球面入射距离约 0.300000012，宿主身体约 0.699999988，却仍自然先选宿主 ID 7/11。该证据将断点限定在原版弹道的候选裁剪/选择接入，不再把失败归因于球过期、缺失、区块不 tick 或射线球面数学。后续修复与实际服务器复验仍待记录。

对本轮 Mixin 实际导出类的反汇编进一步确认，旧 `BarricadeProjectileMixin` 的裸方法名只包住 `getEntityHitResult` 的 double 重载，而真实箭/实体子弹所经 float 重载仍直接调用 `AABB.clip`。保存证据 `build/weapon-followup-combat-20261008/ProjectileUtil-before-descriptor-fix.javap.txt` 第 172 行为 double 的 wrapper 调用，第 279 行起为 float 重载、第 308 行 bytecode 63 为未包装的 `AABB.clip`。裁剪钩子现明确列出两个重载完整 descriptor 并要求两处注入，`contains` 则明确限定 double 重载；该修复仍须实际复验才能声明八项通过。

该修复后的最终真实服务器复验于 16:44:32.908 记录 `All 8 required tests passed`。自然 `onHitEntity` 首碰撞分别为箭命中球 26（逻辑宿主 7）和 AP 子弹命中球 27（逻辑宿主 11）。箭宿主/后方/第三目标健康为 1021.7/1022/1024，子弹为 1020.78/1022/1024：箭球转发一次 2×1.15，AP 子弹球精确伤害一次 3.22，各自保留原额外目标预算且不伤第三目标。首命中真实球 ID、自然服务器 tick、真实 AP 快照、宿主只伤一次与两种原预算限制均实际通过，没有直接调用命中或手动推进弹体 tick。最终独立日志第 261/267 行记录自然首球命中，第 313–320 行记录健康与自然弹体删除，第 432 行记录八项通过；该结论仅覆盖服务器机制，不恢复原神性世界球 FX 或未解的 prism 输入。

修复后实际变换类另存 `build/weapon-followup-combat-20261008/ProjectileUtil-after-descriptor-fix.javap.txt`：第 279 行为 float 方法头，第 323 行 bytecode 98 已调用 clip wrapper 桥并通过 `aload 11` 传入当前候选，该重载不再直接调用 `AABB.clip`；double 重载第 172/193 行仍保留 clip/contains wrapper。此前候选有效却先中宿主的失败链已由变换码和真实首球命中共同闭合。

## 数值与原资源证据

使用完整最新 Clarity 1711 条缓存：commit `5d5b7e31685a851d9cd5e04634193876c61bb5c9`，2026-10-07T21:07:28Z，SHA256 `34b75650581f55e474530540af6a43af844279447d123016ca3d7eed2715e415`。规则来自 Judgment `1797707170` 与 Penance `1185480639`，不是从旧 Java 命中模板推断。

最新武器源包 `latest_20261007_4103414242` 的原库存 plug 为 `80DE09C5` / `80DE09CF`，通过原 `80DDF861` sandbox map 解码身份。原引用和已发表观测分别存储，不将引用存在等同于原可执行特效分派恢复。复跑证据：`tools/weapon_pipeline/audit_divinity_combat_sources.py`，输出 `build/divinity-completion-20261008/combat-rule-source.json`。

[Bungie 9.7.0](https://www.bungie.net/7/en/News/Article/destiny_update_9_7_0) 说明 Penance 伤害增加 20%、一般激活 4→3 秒、球建立 14→10 次。更晚 Clarity 记录明确区分首发 3.75 秒与后续 3 秒，本实现保留该区分；观测的 1060/520 不能再叠加一次 20%。[9.7.0.3](https://www.bungie.net/7/en/News/Article/destiny_2_update_9_7_0_3) 的相关后续修复限定 Insurrection Prime 遭遇禁用球伤害；MOD 没有该实体或遭遇，不把其他地行者猜作它。

## 明确的 MC 适配与未恢复范围

用户后续指出当前弱点球贴图/效果不对；本轮复核确认现有程序球只是机制占位，视觉请求尚未完成。新的原世界球 FX 专项来源、排除的错误替代与确切缺口见 `docs/DIVINITY_WORLD_CAGE_FX_SOURCE_2026-10-08.md`；不得用此前机制测试通过提升原 FX 还原状态。

球使用半径 0.7 方块、目标包围盒中心的程序球面及发光外壳，是 MC 可交互弱点体积；白纹理来自已有 MOD 基础纹理。它**不是原世界球网格、原球贴图、原 shader、原粒子调度或原动作**。命中时长按 MC tick 和实际射击接受节奏推进，不声称与原引擎的亚 tick 更新周期一致。

枪身既有原动态层和射线既有原材质层保留各自证据。prism 节点 8/9（`80CF77BE` / `80CF77C4`）所需 `9F03B41A` 的原 publisher 仍在单独追踪；本次新球状态没有冒充这个输入。枪上 prism 发射层也不能当作宿主世界球 FX。原球独立材质/网格/调度、原神性引擎输入完整恢复与过载勇士专用实体眩晕尚未声明完成。

本轮原 producer 最终边界见 `docs/NATIVE_WEAPON_INPUT_PRODUCER_AUDIT_2026-10-08.md`：weapon raw 内 barrel 子对象的原曲线继续读取同名 exposed property，未找到其实际值生产者，prism 输入保持 unbound。

武器池的 Judgment/Penance 原元数据继续保留 `effect_implemented=false`，分别新增 `combat_implemented=true` / `native_fx_implemented=false` 和范围说明。该区分只记录已验收战斗机制，不将原 FX 或完整 perk 原生还原状态提升为完成。
