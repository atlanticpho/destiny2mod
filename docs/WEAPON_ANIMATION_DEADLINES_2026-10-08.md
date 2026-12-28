# 原换弹玩法截止与完整动作尾段（2026-10-08）

当前 **47 份武器数据已进入最终发行 JAR 并安装**，已将补弹／恢复射击截止与完整原换弹动画尾段分开：**32 份命名原表、15 份有独立声明及最终写入者证据的匿名原输出**，源码资源与对应 workbench 同步。独立原数据审计 94 个空仓／战术 clip 案例通过，其中 84 个玩法截止早于片尾、10 个晚于片尾；生产时钟 376 个局部场景通过。

真实服务器 **47 个唯一来源／188 个唯一边界、49 个注册物品／196 个边界于 18:54:57 PASS**；纪念、辛多尼亚-AR1、强音-15、真言者、半影 GSm 共 **5 把代表武器、10 个真实客户端流程通过，并非 47 把都已实机播放验收**。最终 `runReloadDeadlineGameTest check build verifyGunDataParity` 全部通过，构建耗时 58 秒。root 于 **18:56:18（UTC+8）** 核验 70 个生产 class、349 项资源后完成安装，发行源文件与安装文件 SHA256 均为 `1eeafa1a468c68134e91b75b08a005e92f3927374b660991bbd0b33746860359`，见 [主安装回执](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/install-acceptance.json>)。此前 18:14:21 安装记录属于已被替换的历史 27 来源版本。

## 原数据依据和覆盖

只接受拥有原 SHA、inventory hash、stat hash、schema、group 与 table offset 的 `source_reload_timing`。32 份命名表从 `E:/A1/weapons/workbench/{inventory}/runs/.../source/raw` 重解，字段为 `reload_table.reload_empty_duration_column` 与 `reload_table.reload_duration_column`，按原初始 investment 插值后与当前玩法数据对照。

另 15 份 table／column 的原 debug name 为空，保持原来的 `null`，不伪造字段名。其 `final_ordered_original_reload_output` 归属由两份独立命名 class 的原最终 COPY 声明恢复：empty 输出 `(3,2)`、tactical 输出 `(3,1)`；再重验各自 owner 的 definition／instance 同名 reload slot 互反引用、input-stat ABI、原程序最终写入者与曲线。这些证据说明原玩法装填时长，**不是已解出的原 clip feed 事件**。

原动作依然由武器自己的 owned selector 选择，raw SHA 与原帧数独立校验，片长仍为 `(frames-1)/30`。当前 94 个空仓／战术动作案例为 **84 早、10 晚**。较晚的五份原来源为 `1393021133, 1393021134, 1946491241, 2605790034, 3246523829`，每份各有 empty／tactical 两案；其玩法截止不会随片尾提前解锁，运行时保留末帧等待服务器。

32 份命名表来源为：`1310413524, 1310413525, 1345867570, 1392919471, 1594120904, 2037589099, 2213848862, 2213848863, 2399110176, 2605790032, 2605790033, 2605790034, 2694044460, 2694044461, 2694044462, 2907129557, 2990047042, 3185293912, 3185293913, 3185293914, 3185293915, 3281285075, 3354242550, 3361694400, 3361694401, 3361694402, 3361694403, 3504336176, 3627718344, 4230965989, 531591352, 531591353`。新增五表曾被无关的 fire-table readiness 条件挡住，现按自身原 reload 证据独立启用。

15 份原最终输出来源为：`1363238943, 1393021133, 1393021134, 1393021135, 1946491241, 2936850734, 2936850735, 3246523828, 3246523829, 3246523831, 3260753130, 370712896, 4103414242, 720351794, 814876685`。

独立 [原表与 clip 审计](<E:/destiny2mod-template-1.21.10/build/animation-deadlines-20261008/source-reload-deadlines.json>) 包含逐武器原 owner／definition、SHA、表偏移、插值、原 clip 路径／SHA／帧数与差值，以及匿名来源的原 interface、ABI、声明和 terminal writer；脚本为 [audit_source_reload_deadlines.py](<E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/audit_source_reload_deadlines.py>)。新增来源安装清单见 [五份命名表](<E:/destiny2mod-template-1.21.10/build/animation-deadlines-20261008/five-reload-install/manifest.json>) 和 [十五份匿名输出](<E:/destiny2mod-template-1.21.10/build/animation-deadlines-20261008/anonymous-reload-install/manifest.json>)。

此前 21 份未绑定数据中，20 份现已纳入，剩余 **遗产 `4248569242` 一份 per-round 阶段保留旧 fallback**。其原 `rounds_reload_at_a_time=1.0`（owner `80CEB688`、offset 1940）；原选择器有 `reload_enter→80A8A3E8`（16 帧／0.5 秒）与 `reload_continue_empty→80A8A3BF`（28 帧／0.9 秒），没有 `reload_exit`。原约 0.7215 秒是逐发阶段 generic reload 输出，未证明相对 intro／loop 的起算点或原补弹 callback，不能当整匣截止，也没有据此猜填 `feed_seconds`。现生产仍保留已有通用整匣回退；没有启用这两段的新播放协议。详见 [遗产阶段边界](<E:/destiny2mod-template-1.21.10/build/animation-deadlines-20261008/heritage-reload-stage-boundary.json>) 与 [原 selector 资格重验](<E:/destiny2mod-template-1.21.10/build/animation-deadlines-20261008/anonymous-reload-selector-eligibility.json>)；其他既有分段换弹沿用自己的已记录阶段协议。

## 已实现行为

- 补弹、备弹消耗与攻击许可由服务器实际换弹 deadline 决定，沿用 socket／perk／大师／护甲修正与 50ms tick 量化。
- 客户端在装填开始前快照空仓／战术原时长，以 `原玩法时长 / 实际服务器时长` 作为原 clip 播放速率。收到实际 duration ACK 只更新速率，不重启动作或重置相位。
- 服务器完成只清本地装填意图，完整 raw clip 的尾段继续自然播放；新的已接受动作可以取消尾段。原音频 marker 以同一速率播放，远端音频寿命同时覆盖玩法截止与完整原片。
- 原玩法截止比 clip 晚时保留末帧与服务器锁。未补弹前的真实左键仍按既有输入设计取消换弹，取消不补弹、不耗备弹；未把这一主动取消误认为玩法完成。

没有改原动画资源，没有压缩全片到 feed 时长，也没有声称恢复未知的原引擎 feed-event 编号。主要生产文件为 [SourceReloadClock.java](<E:/destiny2mod-template-1.21.10/src/main/java/com/atlanticpho/destiny2mod/combat/SourceReloadClock.java>)、[SourceReloadTiming.java](<E:/destiny2mod-template-1.21.10/src/main/java/com/atlanticpho/destiny2mod/perk/SourceReloadTiming.java>)、[GunDataAccess.java](<E:/destiny2mod-template-1.21.10/src/main/java/com/atlanticpho/destiny2mod/item/GunDataAccess.java>)、[NativeSourceStateMachine.java](<E:/destiny2mod-template-1.21.10/src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine/NativeSourceStateMachine.java>) 和 [NativeWeaponAudio.java](<E:/destiny2mod-template-1.21.10/src/main/java/com/atlanticpho/destiny2mod/client/sound/NativeWeaponAudio.java>)。

## 已验证与边界

局部 Java 21 编译通过；生产 `SourceReloadClock/SourceReloadTiming` 对独立原审计的 **376 个空仓／战术／速率场景通过**，包含 ACK 改速不改相位、marker 同速及缺失／错误 provenance 拒绝。另六项原输出负测分别篡改 terminal writer order、destination、input ABI、独立命名声明 SHA、自身 instance SHA 和匿名 curve，均被只读审计拒绝，正例也通过。详见 [47 来源独立回执](<E:/destiny2mod-template-1.21.10/build/animation-deadlines-20261008/reload-expanded-47-source-clock-receipt.json>)。

最终真实服务器与构建日志 [final-expanded-build.log](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/final-expanded-build.log>) 于 18:54:57 通过 **47 唯一来源／188 唯一边界、49 注册项／196 边界**。逐来源集合严格断言，注册别名仍分别遍历；别名来自甜蜜生意 `1345867570` 与烈日弹丸 `2907129557` 的两份注册物品。每案真实执行 `GunItem.reload/tickReload`，断言截止前不补弹、截止 tick 补满、备弹只消费缺发数、重复 tick 不重复扣弹及实际大师换弹加速。PRIMARY 的无限备弹规则独立断言，未把它错当有限 SPECIAL/HEAVY 储备。纪念实际攻击在截止前返回 `IS_RELOADING`，截止后接受并耗一发。该日志还确认 `check/build/verifyGunDataParity` 全部通过及 `BUILD SUCCESSFUL in 58s`。

前序 32 来源／34 注册项／136 边界 [reload-expanded-server.log](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/reload-expanded-server.log>) 和 27 来源／29 注册项／116 边界 [reload-final-acceptance.log](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/reload-final-acceptance.log>) 保留为历史阶段证据。

真实客户端五把代表武器、十个 PASS 场景，分别有 [纪念日志](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/reload-client-final.log>)／[receipt](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/source-reload-deadline-acceptance.json>)、[辛多尼亚日志](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/reload-syndonia-client-final.log>)／[receipt](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/reload-syndonia-client-acceptance.json>)、[强音-15 日志](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/reload-forte-client-final.log>)／[receipt](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/reload-forte-client-acceptance.json>)、[真言者日志](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/reload-truthteller-late-client.log>)／[receipt](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/reload-truthteller-late-client-acceptance.json>)、[半影 GSm 日志](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/reload-penumbra-client-final.log>)／[receipt](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/reload-penumbra-client-acceptance.json>)：

|流程|服务器实际时长|补弹观测原相位／完整片长|后续行为|
|---|---:|---:|---|
|纪念空仓、无大师|5000ms|5.0524246 / 5.9666667 秒|自然尾段继续 19 tick 后回 idle|
|纪念战术、10级换弹大师|4500ms|5.037487668 / 5.9666667 秒|尾段中真实射击排队，实际 fire 动作和服务器 57→56 发均确认|
|辛多尼亚-AR1 空仓、无大师|2050ms|2.11116974 / 3.4666667 秒|自然尾段继续 28 tick 后回 idle|
|辛多尼亚-AR1 战术、10级换弹大师|1850ms|2.127501046 / 3.4666667 秒|真实射击获准，实际 fire 动作和服务器耗弹确认|
|强音-15 空仓、无大师|2500ms|2.596391681 / 3.0 秒|自然尾段继续 9 tick 后回 idle|
|强音-15 战术、10级换弹大师|2250ms|2.572073811 / 3.0 秒|真实射击获准，实际 fire 动作和服务器耗弹确认|
|真言者空仓、无大师|3250ms|2.933333397 / 2.9333333 秒|原片结束后保持末帧，未补弹前仍锁定，截止后自然回 idle|
|真言者空仓、10级换弹大师|2950ms|2.933333397 / 2.9333333 秒|保持末帧直到截止，截止后真实射击与服务器耗弹确认|
|半影 GSm 空仓、无大师|3400ms|3.467569612 / 4.7 秒|自然尾段继续 25 tick 后回 idle|
|半影 GSm 战术、10级换弹大师|3050ms|3.474087049 / 4.7 秒|真实射击获准，实际 fire 动作和服务器耗弹确认|

十场景均先通过真实提前左键取消、确认无补弹／无备弹消耗，再用真实 reload packet 重启；未注入动画相位、全局时间或虚构服务器时长。客户端相位为渲染时观测值，服务器补弹断言依靠实际 deadline／ammo receipt；它不是宣称渲染帧与服务器 tick 零延迟。真言者的原玩法时长约 3.2634 秒长于自身 2.9333 秒原片，18:53:10 的 PASS 明确观测补弹前保持原末帧、截止后可射击；半影 GSm 18:54:17 的 PASS 验证匿名输出的正常尾段。**客户端覆盖为这五把代表，不将来源审计或服务器遍历等同于 47 把逐一实机动画验收。**

本轮源码、原审计、十个客户端流程与最终服务器日志的 [SHA 回执](<E:/destiny2mod-template-1.21.10/build/animation-deadlines-20261008/reload-delivery-receipt.json>) 已刷新最终快照。[主流程安装回执](<E:/destiny2mod-template-1.21.10/build/weapon-customization-20261008/install-acceptance.json>) 确认最终 47 来源发行版本的 70 个生产 class、349 项资源、开发测试类排除与实际安装 SHA；历史 27 来源版本的 255 项资源核对仅作为历史记录保留。

刀剑仍已保证完整原 clip 完成后同 tick 排队续段；原版提前取消／续段节点未恢复。本轮已对 code 4 的活动分支执行 288 个局部原生场景，但缺少 subtype `0x58` 到三剑的实例绑定、原向量生产者及 next-attack 消费者，未启用猜测窗口。准确结论与前序实机结果见 [刀剑专项](<E:/destiny2mod-template-1.21.10/docs/SWORD_CHAIN_AND_LAMENT_2026-10-08.md>)；本日其他战斗与 VFX 的已完成／未完成范围见 [本轮总交付](<E:/destiny2mod-template-1.21.10/docs/WEAPON_COMBAT_DELIVERY_2026-10-08.md>)。
