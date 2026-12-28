# 挽歌 MC 护盾穿透与特殊重击接段 — 2026-10-11

本次接续已安装 `e9de846958fe1163bbd61a63cb062c269ac0ead7520685fb4163e9fbba3fe7c4` 的刀剑补丁。运行版本仍为 MC 1.21.1 / NeoForge 21.1.233 / Java 21，协议 19。此页所述生产改动已接入工作区，**第五轮服务端 26/26 的历史回执保留；最新 Photon 客户端行为验收通过，安装仍待根线程回执**。各轮结果绑定各自生产 / 开发清单，不混用旧回执。

## 实际生产改动

`SourceSwordDamageSource` 继承已有 `ShotContext.GunDamageSource`，保留原元素 damage type、实际攻击者、武器实例及伤害归属，只为接受时快照为挽歌蓄能攻击的 source 增加 MC `BYPASSES_SHIELD` 判定。公共刀剑接触路径使用该 source，三次独立实例均保留原事件与免疫检查。普通挽歌和另外两剑仍执行标准盾阻挡；不禁用目标持盾动作、不扣额外盾耐久、不额外绕过护甲、抗性、附魔或无敌。

这是 **MC 护盾穿透适配**：原版持盾阻挡和现有公共刀剑格挡有真实 consumer。项目尚无已接入的原冠军屏障 consumer，因此不称冠军反屏障已完成，不把 FallenInfantry 普通元素盾或职业屏障当作冠军。能力只随实际已接受的蓄能攻击快照存在，按住格挡键、旧层数或普通武器本身不会获得它。

特殊重击现增加原 `A640→B000→6250` 的提前后续候选，原目标为 **普通第三轻击**。精确原 float32 曲线为 `0.2329999953508377 / 0.800000011920929 / 1.600000023841858`，不是把首值换算成 `7/30`。本次 MC 条件沿用既有接段选择器：只有输入上下文实际选择 `light`，才可提前接原 `light_3 / native.80a8a90e`。当前 MC 特殊重击已经消费能量与层数，松 C 后此下一动作是普通单实例且不带蓄能护盾穿透。仍按 C 的后续输入选择 `guarded_light`，与原目标链不同，因此拒绝提前并保留现有全长单条队列。不额外扣弹，也不把原普通片段标为蓄能动作。

该分支是显式 MC 动作时钟 / 上下文适配；没有声称恢复原 trait 生命周期或 `+0x578` 命中时钟偏移。其它原地面窗口、时序倍率、接触去重和失败回退保留。原模型、动画、职业元素、常驻 VBO / GPU 蒙皮及网络包结构没有修改。

## 当前资源与修改范围

本轮通过现行 `charm_bridge.ps1` 的 `DESTINY2_LATEST`，重新读取挽歌 inventory `3487253372` 的 31 个拥有者 components，以及女妖之嚎 / 旋转消耗的原 plug。原 melee `80CED68E` SHA256 仍为 `d517a3d815a98bdb91bc3b7cef9f54990eeff35cf3f96bbaa99895a6ca316f65`。本轮窗口直接从这些新鲜 raw 编译，没有运行整枪 / 旧姿态导出。

来源与备份位于 `build/weapon-repair-next-20261011/sword-shield-preparation/`：`current-owner/`、`current-plugs/`、`current-heavy-followup-receipt.json`、`base-sha256.json`、`pre-apply/`。挽歌 assets/data 两份枪 JSON 只新增 `powered_heavy.follow_ups`；现行 `source_sword_followups.py` 接通该候选，整枪 pose gate 没有解锁。

正式 Java 仅 `combat/SourceSwordDamageSource.java`、`combat/SourceSwordCombat.java`、`perk/ExoticSwordEffects.java`。测试仍仅在 `src/gameTest`：新增 `SourceSwordShieldTests`、扩展 `SourceSwordWindowTests` 与 `SourceSwordChainSmoke`，不能进入正式包。

## 验收计划与已保留失败

新增 6 个真实 GameTest：三剑普通攻击被原版盾阻挡；挽歌蓄能轻击 / 重击分别击穿盾；快照隔离与其它防御 tag 不变；无敌目标仍拒绝三实例；现有刀剑格挡 consumer 的真实正反例。新增 2 个窗口 GameTest：重击接普通第三轻击的资源 / 单实例 / 非蓄能语义，以及按住格挡拒绝提前。连同旧 18 案，本轮应实际运行 **26 案**。

客户端 `sword_chain` 新增 6 个实际输入护盾场景（三剑普通阻挡、蓄能轻 / 重击、特殊重击接普通第三轻击后重新被盾挡），并加入持续格挡拒绝提前的行为断言。新窗口共 **7 案 / 7 张 RenderFrameEvent.Post 截图**。回执记录实际盾举起时长、首次伤害前是否阻挡、成功 / 尝试 / 穿盾次数、弹药、层数、目标生命和实际 camera。按用户最新指示仅要求 Photon；旧无光影结果保留，不额外补跑。上一轮 Photon 刀刃残影视觉 FAIL 保留；本页刀剑战斗改动本身未修改残影路径，共享时序渲染改动须独立验收，不能由行为通过关闭它。

隔离真实依赖 Java 编译已通过 `isolated-compile-fourth.json`，含当前 3 个生产与 3 个开发测试文件；fresh raw 窗口解析 / 错误 schema / 动态曲线 / 非标量与 NaN 拒绝检查见 `heavy-window-source-receipt.json`。它们均不是本轮游戏验收。

失败保留：首轮编译 wrapper 用系统 GBK 写入诊断失败；第二轮实际编译发现测试把 `DamageSource` 静态类型调用 `element()`，已修为实际 `GunDamageSource` 类型，生产未为此改变。首次窗口写入前的严格期望误把原 `.233` 当作 `7/30`，断言拒绝后查明 raw 的精确值，保留 `heavy-followup-first-expectation-fail.json` 及更正诊断；未向资源写入该近似值。

## 本轮真实服务端失败与修正（历史过程）

`build/weapon-pipe02-20261011/lament-server-second.log` 实际执行 26 案，23 通过、3 失败，失败记录保留。不能将 Gradle 编译通过或先前 18 案当作本轮通过。

- 普通三剑盾阻挡：测试只设置了 Zombie 身体 yaw，而 MC `LivingEntity.isDamageSourceBlocked` 实际读取 `getYHeadRot()`。开发夹具已同步设置头与身体朝向，并新增标准伤害源确实被当前盾阻挡的前置断言；原 1 次尝试、0 次成功和生命不变断言保留。
- 刀剑格挡 consumer：NeoForge `FakePlayer.isInvulnerableTo` 恒为 true，且 `canHarmPlayer` 恒为 false，原夹具在真实 `ServerPlayer.hurt` 的入口即拒绝，未到 Incoming 事件。已换为真实生存模式 `ServerPlayer`，仅采用现有开发测试的空网络传输；测试明确去掉新生保护，临时开启实际 PvP 并在 finally 恢复。没有覆盖免疫函数、直接发布伤害事件或修改生产权限逻辑。
- 挽歌蓄能重击穿盾：原失败缺少实际次数，尚不能确认是伤害消费者还是夹具位置 / actor advance 问题。保留严格三实例断言，新增释放格挡前后、手动接触前后的次数、位置、头方向、目标是否加载、hitEntities 与实际 actorMotion，等待下一次真实运行闭合；不先写 PASS。

两份开发文件按 SHA 应用并留原件：`build/weapon-pipe02-20261011/sword-shield-test-fix/apply-receipt.json`。客户端夹具同样显式设置盾目标头朝向，既有 GL / 原接段 / 伤害断言保留。`isolated-compile-fifth-fixture.json` 编译通过仅证明开发代码可编译，本轮生产源码没有因这些夹具错误而改变。

第三轮真实服务端 `lament-server-third.log` 为 **24/26**，继续保留 FAIL。真实防守者已走过两次 Incoming，普通伤害 `0.70000005`、穿盾 `4.0`，两次 hurt 均接受且格挡仍在；特殊重击已观察三次接受、生命 `1000→977.845`，后续 contact 未重复伤害。新失败为轻击接触前已有一次外源伤害，以及普通挽歌靶接触前已有六次尝试 / 一次掉血；旧回执只记录 BYPASSES_SHIELD 布尔，未记录 damage type，不能直接认定全是蓄能伤害或日照。

现场读取 empty.nbt 的尺寸为 **5×5×5**，原三条测试 lane 的 x 为 1 / 5 / 9，后两条确实超出模板净空；`LivingEntity` 的窒息伤害会每 tick 尝试并绕过盾。僵尸同时存在原版日照点燃路径。本轮只改开发环境：每 fixture 独立真实加载平台与净空，南瓜头饰按原版 Zombie 判定防晒，不提供护甲或免疫；接触前必须无窒息、无火、无任何外源 hurt 且生命严格为 1000。伤害计数绑定测试攻击者和武器实例，所有其它来源仍真实调用 super.hurt 并记录 damage type，不用计数过滤掩盖生命污染。客户端原有隔离平台也换用不可损坏的南瓜防晒并绑定攻击者 UUID。回执为 `sword-shield-environment-fix/apply-receipt.json`；`isolated-compile-sixth-environment.json` 仅编译通过，待第四轮实际运行。

## 第五轮服务端结果与失败保留

以下日志、对应源码清单及回执均保留在 `build/weapon-pipe02-20261011/`，后续 PASS 不覆盖早期 FAIL。

| 运行 | 实际结果 | 原因与处理 |
| --- | --- | --- |
| `lament-server-first` | 编译 FAIL，未运行游戏测试 | 并行材质修改期间，`NativeGearRenderer` 调用了尚未对齐的 `NativeDynamicDyePbr.update(ResourceLocation, InputSnapshot)` 签名。保留原失败；不是刀剑伤害验收。 |
| `lament-server-second` | 23/26，FAIL | 盾目标头朝向、FakePlayer 真实免疫 / PvP 入口不适合该伤害夹具；重击当轮缺少详细计数，未提前归因。仅修开发夹具并增加实际 contact 诊断。 |
| `lament-server-third` | 24/26，FAIL | 轻击 / 普通挽歌在测试接触前已受外源伤害。模板净空和日照风险被隔离，新增外源 damage type、攻击者 / UUID 归属及严格生命前置断言；旧日志不足以断言外源伤害的确切类型。 |
| `lament-server-fourth` | 24/26，FAIL | 无敌案真实盾牌时钟仅 4 tick；蓄能轻击案目标尚未进入实体管理器，时钟为 0。固定等待 6 个 helper tick 不等于真实实体预热。 |
| `lament-server-fifth` | **26/26，PASS** | 全部服务端测试实际完成，日志明确 `All 26 required tests passed`；生产和开发源码在运行前后均一致。 |

第四轮后仅修改 `SourceSwordShieldTests`：取得强制区块后，最多等待 60 个 helper tick，必须同时满足目标实际加载、原版使用时钟至少 5 tick、`isBlocking()` 为真，然后才开始原生产攻击。超时明确 FAIL，不跳过用例，不手动推进实体 / 盾牌时钟。原 HP、外源 hurt、伤害归属、实例、治疗、层数及弹药断言均保留。第五轮日志实际观察到加载不同步的目标等待了 7 个 helper tick，盾牌使用时钟为 5；证明等待条件来自实体而非固定延迟。修复与原件见 `sword-shield-warmup-fix/apply-receipt.json`。

第五轮于 `2026-10-11 17:38:21–17:38:50 +08:00` 执行，实际 26 案完成用时 2.098 秒；验收绑定如下：

- `lament-server-fifth-receipt.json` SHA256：`fcda347ba30290676675afa9f7b9b61fcca5ae7d3f6928d286c392e19670d32d`。
- `lament-server-fifth.log` SHA256：`b3cc888d2300927b64e18430f319cec14fae378ba231d1810d388826eb57ba05`。
- 生产清单 SHA256：`97d4e127edb32c77d17c2321d459637bdfb02f65b127890ee4382ba8e8d446b8`；开发测试清单 SHA256：`d714322162524aad56d73ded7b3d6aba8d1d5e3b685e8a028fb4cada90fba680`。

该 PASS 覆盖当轮服务端 MC 护盾消费者、伤害实例和动作窗口测试；它本身不证明客户端、视觉或安装通过，也不建立远端多人覆盖。后续客户端使用下文独立回执。

## Photon 客户端首轮失败：测试生命上限

`build/weapon-pipe02-20261011/sword-owned-photon-final/runtime.log` 保留为 FAIL。本轮已实际通过三剑原队列、挽歌轻 / 重击三实例与致死截断、前六个提前接段场景；首个普通持盾场景在“生命不变且扣一发”的联合断言失败，不能据这些局部结果写客户端整体 PASS。

只读核对当前 MC 1.21.1 源码后确认夹具错误：`Attributes.MAX_HEALTH` 上限为 1024，`LivingEntity.setHealth` 会限制到实际 `getMaxHealth()`；客户端却给耐久靶设置 10000 并断言生命必须等于 10000。实际失败后保存的带 `D2SwordChainSmoke` 标签目标位于 `(0.5,80,-0.35)`，NBT 生命为 **1024.0**；玩家当次刀剑 `weapon_1270948323` 的实例为 `0a0c73cc-c743-48f7-a536-455453c66f74`，实际储弹为 **19**。此前严格的 1 次尝试 / 0 次接受 / 0 次穿盾断言已通过。这是无法满足的测试初始生命预期，不是普通刀剑穿盾或重复扣弹。

仅修 `SourceSwordChainSmoke`：耐久靶改为合法 1000，出生前明确断言真实初始生命与最大生命；普通攻击后仍严格要求生命 1000、弹药 19。补充实际初始 / 当前生命、盾牌时钟、加载状态、朝向和外源 hurt 类型 / 攻击者 / 武器实例记录，并拒绝被外源伤害污染的护盾用例。生产伤害与其它测试文件未修改。失败日志、复制的实体 / 玩家 NBT 及各自 SHA、修改前后文件 SHA 均见 `build/weapon-pipe02-20261011/sword-client-health-fix/apply-receipt.json`。开发文件 SHA256 为 `46167451c504ce6448e1a7d1dba668aed9f6f90e03451de76061cf8205da17b8`；隔离编译结果与下文实际客户端结果分开记录，第五轮服务端回执仍按其原开发清单保留。

## Photon 修后实际客户端通过

`build/weapon-pipe02-20261011/sword-owned-photon-final-second/` 的 wrapper 与实际客户端回执均为 **PASS**。运行前后生产与开发源码完全一致，实际 `actual_shaderpack_enabled=true`、`actual_player_animator_installed=true`，不是光影加载失败后的无光影回退。生产清单与上轮失败相同，修复来自上述开发夹具合法生命值及诊断，未改变生产伤害来满足测试。

- 三剑原连段 **3 案**通过：真实点击、原片段完成 tick、阻挡后下一动作位移状态重置和两次攻击只扣两发。
- 挽歌实例 **3 案**通过：蓄能轻击 3 次接受 / 4 层 / 弹药 19；后续特殊重击累计 6 次接受 / 0 层 / 弹药 18；首实例致死后只接受 1 次、死亡 1 次，Tireless Blade 单次返弹使 19→20，后续实例停止。
- 原窗口 MC 接段 **7 案行为通过**，7 张真实 `RenderFrameEvent.Post` 截图齐备。新增特殊重击 `powered_heavy→light_3` 在 tick `623609` 按预约界切换，旧接触样本只消费 `96/180`，普通第三轻击使用 `native.80a8a90e`；持续按格挡的对应提前分支被拒绝，仍按全长排队。
- MC 护盾 **6 案**通过：普通三剑各 1 次尝试 / 0 接受 / 0 穿盾，生命严格保持 1000、弹药 19；挽歌蓄能轻击 3/3、后续重击累计 6/6；特殊重击转普通第三轻击为 4 次尝试 / 3 接受 / 3 穿盾，普通下一击重新被盾挡。全部目标真实初始 / 最大生命为 1000、已加载、首击前盾牌时钟至少 28 tick，外源伤害列表为空。

验收范围为 **Photon、本地集成服、真实客户端输入与服务端行为**；提前接段画面为本地第三人称，不能扩为第一人称完整视觉或远端多人验收。回执 `gl_errors=0`、`restores_failed=0`，实际第三人称有效 motion draw 为 10397、composite 读取 3439；这次刀剑路径 `skin_draws=0`，不将其计作 GPU 蒙皮路径实机覆盖，也不凭这些计数关闭残影视觉问题。

本次验收指纹：

- `run-acceptance.json` SHA256：`e7f7aa342cec5b867ff9a30b1e6f4f3f00f596c907f715397ff90e1608be3ef3`。
- `actual-client-receipt.json` SHA256：`d874544ebee996db29220efbc3e7c3062c436f922e8a58594e48d84b7fcc246c`；`runtime.log`：`ea3c860b4debc25946f36834688a9a3949775c292fd8bee1c6589bb3af2ab6a2`。
- 生产清单：`e3be72573682869b02fa988f6fce5c331ea0751b87e851979c8c4311c2df5cca`；开发测试清单：`93cb90790c1c6faa370ce2848014b17d6dc4ab13b3154a59c6512b3c2112d217`。
- 实际 Photon 包：`7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`。临时测试配置已原样恢复，用户配置未修改。本页尚无本次安装回执。

## 仍开放

独立蓄能减伤没有已证原比例及开始 / 结束事件；不猜 20%。空中三片 `80A8A927 / 80A8A90C / 80A8ABB0` 的当前 primary S/R/T 与部分 aux 来源行已有独立解码进展，但 runtime active mask、最终组合与骨骼绑定尚未闭合；不将来源行采样冒称 whole clip / 原空中动作已完成。原三伤害实例独立时间、冠军屏障 consumer、原移动取消和命中时钟修正继续开放。客户端回执明确 `mc_same_contact_instance_adapter=true`、`champion_barrier_verified=false`、`original_independent_instance_timing_recovered=false`、`original_early_cancel_window_recovered=false`；完整 SWORD-02 / SWORD-04 原保真问题不由此局部 MC 功能关闭。

## 最终同源码服务端复核：第六轮

`build/weapon-pipe02-20261011/lament-server-sixth-receipt.json` 已实际 **PASS 26/26**，运行时间为 `2026-10-11 18:03:57–18:04:25 +08:00`。日志第 848–849 行记录 26 案完成用时 2.308 秒及 `All 26 required tests passed`；Gradle 退出码为 0，生产与开发源码在运行前后均未变化。

第六轮生产清单 SHA256 为 `e3be72573682869b02fa988f6fce5c331ea0751b87e851979c8c4311c2df5cca`，开发测试清单为 `93cb90790c1c6faa370ce2848014b17d6dc4ab13b3154a59c6512b3c2112d217`，**两者均与 `sword-owned-photon-final-second` 完全一致**。第五轮使用先前的生产 `97d4e127…` / 开发 `d7143221…` 清单，仅作历史证据，不能替代本次最终组合的服务端验收。

- 第六轮回执 SHA256：`2d0d61f9b0bd2920ad574014362ea415f47827f079f683c003d58804a8cfb4f6`。
- 第六轮 `lament-server-sixth.log` SHA256：`a8be32214f6240200e9fd4ad7bb434861d2339e639e589d63ac130bc923c59c1`。

本条只关联同源码的服务端与 Photon 本地集成服验收，不扩大视觉 / 远端多人范围，不关闭上述原版还原边界。**本次安装尚未发生**，没有声称用户正在运行的游戏已加载此工作区新包。

## 本轮正式安装回执

2026-10-11 18:06:30（UTC+8）已备份安装正式包 `d117f9e17bc5423454fb371192c8ff0cf7dccf0b425573a11531522b99bfc20f`，协议19；本页最终实机范围与未完成边界保持。正式 check build verifyGunDataParity、逐字节核包与安装见 [本轮续修交付](WEAPON_PIPE02_AND_FOLLOWUP_2026-10-11.md) 及 `build/weapon-pipe02-20261011/install-acceptance.json`。需完全退出并重启游戏；未声称运行中会话已加载。
