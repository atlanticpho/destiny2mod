# 挽歌独立伤害实例与刀剑提前取消 — 2026-10-11

本轮范围为 SWORD-02 与 SWORD-04。当前 MC 1.21.1 / NeoForge 21.1.233 / Java 21。职业、元素、原模型、原动画资源、常驻 VBO / GPU 蒙皮路径均未由此改动。网络协议没有因本补丁变化。

## 已接入生产，服务端与客户端行为通过，Photon 残影仍失败

挽歌蓄能轻击及特殊重击现由一次不可变 `SourceSwordDamageInstances` 计划处理三次独立 MC `hurt`。三次使用同一已接受的原动画接触时点；这是明确的 **MC 同接触适配**，不是已解出原版三个实例的独立时间。

- 原接触扫掠、目标 / 多部件去重和可见性条件保留。同一动作对同一目标只建立一次接触组，晚 tick 或重复扫掠不会重放三个实例。
- 每个实例单独经过 `LivingEntity.hurt`，只有实际返回成功才调用共用 `WeaponPerkEvents.onHit`。治疗、层数与共用 perk 各消费一次成功实例；死亡会停止后续实例，致死实例自身仍处理一次命中，杀敌归属继续使用原 `ShotContext` / `LivingDeathEvent` 路径。
- 每个实例前核武器 UUID、同一物品栈、快捷栏、维度、玩家可用状态；中途切枪停止后续实例。保留 MC 免疫帧绕过以允许同接触连续实例。
- 轻击参考权重为 539 + 135 + 135；连续轻击 +33% 只分配给主实例。重击为 1054 + 198 + 198。权重归一化到先前已接受的总基础伤害倍率，避免把三个实例当作三倍总伤害。这些值来自现有 Clarity 参考适配，不冒称 native 伤害解码。
- 每次接受攻击仅扣一次弹药 / 能量。重击在消费层数之前捕获倍率，后续 live 层数变化不会改变该次攻击快照。普通三剑仍是一次伤害实例。
- `ExoticSwordEffects.hit` 从单次回调一次性 +3 层 / 三份治疗，改为每个成功实例 +1 层 / 一份治疗。共享 perk 实现未复制。

正式文件：`combat/SourceSwordDamageInstances.java`、`combat/SourceSwordCombat.java`、`perk/ExoticSwordEffects.java`。修改前原件及按 SHA 应用回执位于 `build/weapon-repair-20261011/sword-lament-preparation/pre-apply/`、`apply-receipt.json`。

## 本轮测试状态与失败保留

纯 Java 不可变伤害计划的 17 个边界 / 权重用例已通过，记录位于同一准备目录的 `DamageInstancesCheck.java` 与 `isolated-classes/`。这不等于服务端或客户端验收。

新增开发 GameTest namespace `destiny2mod_lament_instances`，包含 9 案：旧挽歌 trait 回归、三实例和重复接触、Incoming 取消、Pre 零伤害的实际 hurt 返回、主实例致死、第二实例致死、重击层数快照、普通三剑单实例、中途切枪。它调用实际注册武器、攻击接受路径、生产接触与真实 hurt/events；接触射线为确定性测试布置，原接触时序另由客户端验收覆盖。

早期失败保留在 `build/weapon-repair-next-20261011/`：

1. `lament-server-first`：测试 float 参数写为 double，修为 `1.54f`，生产未改。
2. `lament-server-second`：模板字符串被自动加 namespace 后出现双冒号，服务器启动失败。
3. `lament-server-third`：跨模板 namespace 被 enabledGameTestNamespaces 过滤，虽 Gradle exit 0，但 **No test functions were given**，验收拒绝假 PASS。现使用同 namespace 的开发空模板。
4. `lament-server-fourth`：实际 9 案中的 8 案通过、1 案失败。失败测试在无有效连招时硬塞 4 层，被正常 idle 生命周期清除；改为真实蓄能轻击接触得到 4 层，经过完整原动作时间后启动已排队重击。倍率期待仍为 1.54，生产未为测试改变。

第 5 轮 9 案已实际全部通过，回执为 `build/weapon-repair-next-20261011/lament-server-fifth-receipt.json`。之后的两个客户端失败也保留：`lament-chain-nosha` 把挽歌固定 Tireless Blade 的首杀返弹误当重复伤害；新增独立计数后，`lament-chain-photon` 已观测首伤前 19、首伤后 20、一次 Tireless kill，但普通测试靶随机弹药掉落随后使最终数变为 35。测试原先只设置 scoreboard tag `D2RangeTarget`，与 `RangeService.training` 的 persistent-data 标志不同，未抑制掉落。修复只取消测试靶的 `LivingDropsEvent`、在测试局部区域清旧掉落实体，保留真实死亡、杀敌与返弹。没有改生产掉落或放宽最终 20 发断言。

新增下述提前接段后，旧 9 案和新窗口 9 案共 **18 案**已对应新源码重跑通过；真实 `sword_chain` 无光影 / Photon 的行为断言也通过，Photon 截图仍显示历史刀刃轮廓，残影视觉验收失败。开发代码及空模板仅在 `src/gameTest`，不能进入正式 JAR。

`SourceSwordChainSmoke` 已增加真实按键 / 网络后的耐久目标轻击与特殊重击、1 HP 目标致死截断，用实际 hurt 计数、治疗、层数和扣弹检查完整路径。它仍保留三剑原链、收刀、完整原时钟与普通动作的既有回归。

## SWORD-02 仍开放的原保真 / 功能边界

三实例 MC 接通 **不等于完整原版特殊重击完成**。仍需：原各伤害实例的独立事件与时间；独立蓄能攻击减伤的原值及开始 / 结束事件；空中分支的当前原动画解码；真实冠军屏障消费者与能力接通。

现有 FallenInfantry 普通 40 点盾属于普通敌人盾，不能当作冠军屏障证据。未把职业屏障、普通元素盾或一个 capability 标记称为已经实现反屏障。

原空中候选已知 `06B623AD -> 80A8A927`、`054A16BE -> 80A8A90C`、`FB07839B -> 80A8ABB0`。运动接触枚举的真实生产链已追至当前 collision / slope 检查，但部分枚举语义及当前动画解码仍待闭合；生产不使用旧导出补齐。

## SWORD-04 最新原链与原保真边界

本轮只读使用新的当前原映像 `build/weapon-repair-20261011/divinity-preparation/bootstrap/synthetic-image.bin`，SHA256 `215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064`。它是部分 bootstrap 后的离线快照，不是实际 live actor；未知导入不会被 stub 成成功。

### 动作表与原窗口的实际 consumer

已闭合 `67AEA0 -> 6D1A70 -> 2A16D0 -> 2A1720` 的输入选择，返回的是源行 `row + 8`。`1845360` 的 request60 分支把该结构 `+0x60` 候选数组经 `B27360` 编为 handle / relative offset，写到 request `+0x50`；`17C9420` 将 request `+0x30` 传入 `B31AD0 -> F3DF50`，拷入活动 runtime `+0x5A0`。因此 runtime `+0x5C0/+0x5C8` 确是此源动作表，不是借用了另一把武器的常量。

`B337D0` 在活动 phase 7 / 8 调用 `B39280`，其使用 runtime `+0x6AC` 的选中动作索引，读取原 action schema `808020E3` 的 `+0x150` typed window 数组，元素 schema `808020DE`、stride `0xF0`。每窗依次检查运动接触枚举、下一动作条件、输入位、活动属性条件、三条原曲线；选中后写窗口索引 `+0x6B0` 和过渡时间 `+0x690`。`B337D0` 比较原活动时钟 `+0x680`，再执行 `B2C9A0` 结束旧活动及 `B31AD0` 开始下一活动。

当前挽歌自有 `80CED68E`（SHA256 `d517a3d815a98bdb91bc3b7cef9f54990eeff35cf3f96bbaa99895a6ca316f65`）例子：正常第一轻击 node `0x5F50` 有原 window `0x8DC0` 及 `0x8EB0`；特殊重击 node `0xA640` 有 window `0xB000`；普通重击 node `0xA7C0` 的该数组为空。曲线常量的存在不直接成为 MC 取消秒数。

### 输入、活动时钟和命中事件修正

`679400` 从实际主攻击 word 的选中位生成输入 bit7；另一输入 bit22选择 input0 原候选。`A33AB0` 将输入结构 flags 写到 actor `+0xB10`，将输入结构 `+0x140` 的向量写入 actor `+0xB6C`。这是新增的实际 writer 证据；该向量到 MC 输入语义还需最终绑定，不能假设为人物世界速度。

`B30C60` 使用更新 delta 及活动 clip 倍率累加 `+0x680`。`B39280` 的曲线时钟还减去 runtime `+0x578` 事件体 `+0x39` 的 signed frame / 30 偏移。该事件真实生产为 `1721730` 识别 schema `80803F76` 后调用 `B306C0`，同时可按事件 `+0x38` 清已选窗口。三剑当前收集的 raw 中未找到此 schema **不证明运行时没有该事件**，不能因此直接把偏移写 0。

本轮进一步核定事件数组 owner：当前 `10F5C0` 将 `172A1D0` 注册到 sequence work opcode `0x1D` 的 record+8；真实 `10E7D40` 从 definition+`0x1C` 读取 signed opcode，以 `0x68` stride 索引当前表并调用 +8，随后 `172A1D0→1726180` 消费 work definition+`0x1C8`。当前 typed `80803F24` 的正式大小为 `0x520`，已核源实例的 opcode 也是 `0x1D`，不能把该偏移误套到大小仅 `0x130` 的 `80803F70`。18 条当前指令 / 源绑定检查通过，见 `sword-lament-preparation/audit_current_damage_work_owner.py` 与 `current-damage-work-owner-receipt.json`。此次结构样本来自神性自身新鲜 sequence，事件槽为空，**只证明共享 work 类型 / consumer 关系**；挽歌自身选中的 work、有效 payload 和原 hit-clock 修正仍未恢复，没有借用神性样本作挽歌行为。

移动恢复为独立路径 `B31870`：phase7 且 `+0x628 > 0` 时拒绝；随后要求当前 clip flag47 与 `+0xB6C` 非零输入向量。`0C7880 -> 10D3B30` 只是读取 xyz / 清第四分量，不是解密。clip flag47 的当前原事件解析有 140 个边界执行样例，结果在 `current-clip-flags.json`；此 flag 不是单独的取消时间。

### 当前生产边界

原动作表 producer / consumer、输入 writer、clip flag 以及命中事件修正已分别缩小缺口。当前自有根候选的 startup 字段均为 `ffffffff010000000000000000000000`，原初始化直接进入 phase 8。完整输入桥接、原 hit event 是否存在及其时钟修正仍属于原保真缺口；不使用动画百分比、固定 0.2 秒或角色速度代替。

## 已接入并通过行为验收的 SWORD-04 MC 地面接段适配

`source_ground_attack_window_mc_v1` 已接入三剑公共路径与现行 `source_sword_package`。2026-10-11 再次通过当前 `charm_bridge.ps1 -Action gameplay-components`、`DESTINY2_LATEST` 读取实际游戏包中三个 inventory → pattern → melee component，`80CEB9B7` 与 `80CED68E` 的新鲜原始 SHA 和窗口审计完全一致。原目录日期没有被当作当前版本证明。回执为 `build/weapon-repair-20261011/sword-window-preparation/current-source-and-windows.json`，本次资源直接从该 fresh raw 编译。

三曲线 consumer 的意义已独立闭合：`B399E6` 比较活动时间不小于首值，`B399F0` 比较不大于末值；`B39BCB` 把第二值写进 runtime `+0x690`，`B34246` 到时才结束旧活动并开始新活动。因此为包含两端的输入接受范围与动作内最早过渡时点，第二值不是输入后的延迟。当前原常量 VM 的 120 案、44 个自有动作节点保留在 `current-owned-windows.json`。

本次明确的 MC 策略：服务器实际收到后续点击时，只有地面、同一武器身份 / 动作且在原窗口内，才预约提前接段；窗口外保留原有全长单条排队。三剑普通 `light1 → light2`、`light2 → light3`、`light3 → light1` 以及轻击转普通重击共每剑 6 窗；挽歌增加蓄能轻击共 6 窗，其中原 `powered2 ↔ powered3` 循环代替 modulo 返回第一段。下一原节点必须与现行 MC guard / Banshee 条件选出的链一致；普通轻击过程中新增格挡而产生的蓄能请求继续保留原全长队列，不将普通原节点强制当作蓄能动作。

- 点击时和实际过渡时分别核地面、可用状态、武器 UUID / 栈 / 槽 / 维度、弹药、能量、最小格挡条件；实际接触回调后再次核验。松开格挡后已接受的 Banshee 连招语义保留。
- 只在过渡实际开始时扣弹、扣能量并捕获新伤害计划。提前输入不收费；仍只保留一个待执行请求。
- 原 sound / contact / actor 仅消费到选中的过渡边界；晚 tick 不会先执行旧动画尾部全部接触。输入晚于最早时点时以实际接收时点为界，不回退已经发生的伤害。新动作重置 actor / hit 去重状态。
- 若执行前条件失败，提前预约失效而原全长队列保留；若旧接触回调后条件变化导致新动作失败，继续消费旧动作的剩余到期样本，不丢接触、不扣新弹药。
- 已解三曲线映射使用 MC 动作时钟和 MC 地面判定，**不表示原 `+0x578` 命中事件偏移为零或已恢复**。原移动取消、空中分支及蓄能重击转普通第三轻击的 trait 生命周期仍不启用提前分支；SWORD-04 原算法完整还原仍开放。

变更前 SHA 与备份见 `sword-window-preparation/apply-receipt.json` / `pre-apply/`。仅 2 个公共刀剑 Java、6 份一致的 client/server 枪数据、现行转换接通及开发测试变化；没有改原模型 / 动画、职业元素或网络协议。候选真实依赖隔离编译与 270 个窗口边界 / 资源 / timeline 检查通过，`isolated-receipt.json` 记录最新候选指纹。这些离线检查不是游戏通过证明。

新服务端 9 案覆盖三剑提前接段、窗口外全长、晚 tick、点击与执行资源不足、空中 / 收刀、普通攻击内新格挡上下文、挽歌松格挡后 2↔3、真实旧伤害回调使弹药失效后的继续路径。真实客户端另外增加 6 个三剑 / 挽歌 early 输入场景，独立按资源和实际服务器收包 tick 算 deadline，核 client action / 原 clip / 旧接触截断；截图在 `RenderFrameEvent.Post` 核同动作后保存，回执要求实际 Iris / PlayerAnimator 模式以及 6 张完成。范围为本地集成服；本轮视觉证据只覆盖显式设置为第三人称后的 6 个提前接段场景，伤害 / 原链为实际输入行为验收。回执静态 `actual_coverage` 中的 `FP/TP` 文字没有逐案 camera 记录，不能据此认定本轮两个视角都完成视觉验收；上午已有 FP / TP 基线另行保留，不合并冒称本次覆盖。未做远端多人验收。

窗口服务端早期失败继续保留：`sword-window-server-first` 的 fake player 放在空模板中却仅设置 `onGround=true`，原 actor 的真实 `move` 后因脚下无碰撞回到空中，地面窗口正确拒绝；测试同时把 `AssertionError` 逃出调度，导致服务器结束。已改为独立实际平台和 floor probe，期间不反复强制 ground，断言使用框架可记录的 `GameTestAssertException`。`sword-window-server-second` 实际完成 18 案、17 通过，剩余 contact callback 案未通过实际 hurt 计数。其独立平台在 GameTest 默认强制区外，创建地板不保证 entity section 可查询；修复为平台区块在测试生命周期内强制加载、提前一个物理 tick 创建目标、核对 `addFreshEntity` 与实际实体枚举，并添加 before / after 详细记录。断言没有放宽，生产没有为这两次夹具失败改变。

`sword-window-server-third` 于 2026-10-11 11:41–11:42 实际执行 **18 / 18 PASS**。日志中的 callback 案在推进前枚举到目标 1 个，推进后成功 `hurt=1`、弹药 0、旧接触消费数 78、动作仍为 `light_1`、提前窗口预约已清除；实际验证接触回调导致过渡失败后仍继续原动作且不重复伤害。运行前后生产及测试清单均未变化，生产清单 SHA256 `23674e4eb1bbd3a38212b7cc753fee917877df3d4a90e4da1027c5593715a3ef`，测试清单 SHA256 `fb80cdbba9e0317d7096386a6257ba820eea357d4f12d0d78cbbeabdfc7120be`。证据为 `build/weapon-repair-next-20261011/sword-window-server-third-receipt.json` 与同名 `.log`；这不代替随后真实输入双模式客户端验收。

`sword-window-nosha` 已在同一生产 / 测试清单下实际通过：Iris 实际关闭、PlayerAnimator 实际安装；三剑窗口外原全长链、挽歌三实例 / 致死截断及 6 次真实提前输入全部通过。普通三剑轻击均消费旧接触 55 / 148 后转原第二段；挽歌蓄能分别消费 60 / 144、60 / 148、60 / 136，按原 next node 执行 1→2→3→2，六案实际执行 tick 均等于独立计算的 deadline。6 张 `RenderFrameEvent.Post` 截图及实际原 clip 已保存。致死案为一次成功 hurt / 一次死亡 / 2 层 / 首伤扣弹后 19 / Tireless 一次返弹后 20；仅测试靶的一次掉落事件被取消，开场清理 1 个旧弹药掉落。证据为 `build/weapon-repair-next-20261011/sword-window-nosha/{run-acceptance.json,actual-client-receipt.json,screenshots/}`。此轮无光影验收已自然完成并保留；按用户最新要求，后续渲染验收只需 Photon，不额外补跑无光影。

`sword-window-photon` 在同一生产 / 测试清单下的实际输入、伤害、原 clip、精确提前 deadline、旧 contact 截断与扣弹断言也通过，Iris 实际开启、PlayerAnimator 实际安装，6 张 Post 截图均完成。Photon 包 SHA256 `7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`，测试选项 SHA256 `58e0078086d29b70003d97c782079e91b2b7c05563efac18bc9b1848d2781e36`；用户配置未改且测试配置已恢复。**自动行为 PASS 不覆盖视觉失败**：普通三剑 `light1→light2` 截图中刀刃右上方仍可见淡的历史刀刃轮廓，例如 `screenshots/source-sword-chain-weapon_3366545721_light1_to_light2.png`。本轮增加了本地第三人称刀剑的 Photon 残影失败证据；不据此推断第三人称弓或全部人物 / 武器 / 光影组合，也不关闭拖影问题。证据保存在 `build/weapon-repair-next-20261011/sword-window-photon/`，统一 GHOST / 交付回执继续记录截图 SHA 与视觉失败。

2026-10-11 11:49:05（UTC+8）已完成 `check build verifyGunDataParity`、正式包审计、旧包备份和安装；最终 JAR SHA256 为 `e9de846958fe1163bbd61a63cb062c269ac0ead7520685fb4163e9fbba3fe7c4`。开发测试未入正式包，完整安装位置、备份及回执见 [统一交付记录](WEAPON_PIPE_LAMENT_BOW_DELIVERY_2026-10-11.md)。须完全退出并重启游戏；不能声称运行中的客户端已加载新包。完整原特殊重击、取消算法及 Photon 残影仍开放。
