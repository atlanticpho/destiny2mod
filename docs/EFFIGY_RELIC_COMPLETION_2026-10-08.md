# 毁灭雕像蜕变球：运行闭环、来源及剩余边界

本轮把毁灭雕像的主 perk 接到真实服务端射线击杀和独立蜕变球物品。实现与原版资产复原分开验收：产球、拾取、轻击、重击、吸取护罩使用可执行的 MC 适配；新增的三维球体和护罩明确是 MC 可视适配，不是命运 2 原球体、原粒子或原动作。

## 身份与数值来源

- 当前武器 ID `1363238943`，最新原资源 run：`E:/A1/weapons/workbench/1363238943/runs/latest_20261007_1363238943`，策略 `DESTINY2_LATEST`。inventory `80E0AA73`，pattern `80CED382`；当前所选 art entities 为 `80D0081D / 80D0B0E2 / 80CF8A72 / 80D034EE`，content group `8DBD9819`，selectors `0/1/17/3`。
- 原始固定 perk 为蜕变 `1657401727`、进化 `798520364`。[Bungie 原始说明](https://www.bungie.net/en/Explore/Detail/DestinyInventoryItemDefinition/1363238943) 明确最终一击产球，以及本人/队友拾取、轻击、压制重击和格挡吸取。Manifest 版本为 `244213.26.06.29.2000-1-bnet.65864`；说明本身不提供全部数值。
- 当前数值资料采用作者发布的 [Clarity 固定版本](https://raw.githubusercontent.com/Database-Clarity/Live-Clarity-Database/5d5b7e31685a851d9cd5e04634193876c61bb5c9/descriptions/clarity.json)，提交时间 `2026-10-07T21:07:28Z`，SHA256 `34b75650581f55e474530540af6a43af844279447d123016ca3d7eed2715e415`。下载回执为 `build/perk-completion-20261008/source-receipt.json`。这属于用户已授权的最新公开数值，不能称为原始运行算法解码。

|条件|采用值|MC 消费|
|---|---|---|
|产球间隔|5 秒|成功产球后记录服务器 deadline，取消死亡/训练靶不产生球也不占冷却|
|地面存在时间 / 拾取能量|30 秒 / 30|ItemStack 保存来源、实例 ID、地面到期时间和能量；实体存档重载不依赖全局来源表|
|自然消耗|每秒 1|持有球服务器 tick；丢弃或收起结束球|
|轻击|270 PvE / 150 PvP，每秒最多 2 次，消耗 1；空中伤害 ×0.75|沿玩家视线接触，最大 3m 是 MC 近战触及适配；原触及曲线未解出|
|重击|1350 PvE / 300 PvP，5m、无衰减，消耗整球并压制|服务器球形筛选+方块/屏障遮蔽，成功受伤才施加当前标准 Suppress；立即接触时机是 MC 适配|
|护罩吸取|5m，28 PvE / 12 PvP，每 0.3s；命中回血 5HP|每 6 tick 服务器处理，D2 的 5/200 血量比例转为当前玩家 maxHealth；不是每目标另加一次回血|
|护罩减伤/击退|PvE 80% / PvP 50%，免击退|实际伤害事件与击退事件按持有实例、存活、非忙碌、真实 C 按住状态判断|
|护罩消耗|每 0.25s 1 能量，3 能量时减慢|正常每 5 tick；首次按下排程后再扣能量，心跳不能延迟排程。低能量减速暂以自然消耗节奏 20 tick 适配，原减速精确函数未提供|
|最新催化剂 `1206010521`|球击杀，或伤害 Champion/Miniboss/Boss 后 7s，枪伤害 PvE +30% / PvP +15%|仅已安装且激活的原毁灭雕像实例；实际击中 Player 取 PvP，其余取 PvE。当前 MOD 用 ULTRA 表达 miniboss、BOSS 表达 boss；没有已登记冠军类型，MAJOR 不冒充冠军|

伤害统一沿用户已确定的稀有度换算：异域数值 ×0.7。原始枪体基础列 `2BBA0838` 的 15 不能证明是否已包含异域对 PvE 的 40%；本轮不额外叠加 ×1.4，避免重复加成。蜕变球归属于当前持有者的通用虚空武器伤害，不继承原射线枪的 perk 列；`batch_exotic_secondary` 阻止球再次产球，同时保留其他携带武器明确的“任意武器击杀”消费者。

## 已接运行路径

1. 真实 `GunItem.shoot` 射线造成 `GunDamageSource` 最终一击；校验 shooter UUID、实际蜕变身份后生成 `ItemEntity`。共享 perk bus 与固定身份适配双入口通过被击杀实体标记去重。旧库存缺失 perk 组件时，仅当前原武器 ID 的已登记固定 intrinsic 可恢复身份，其他枪不会获得该效果。`D2RangeTarget` 在 death listener 和产球入口双重排除。
2. 拾取检查延迟、视线、存活、队伍、超能/忙碌及有效地面寿命。球直接临时占据当前手持槽，即使背包已满；被替换武器完整保存在球的持久数据中。
3. 左键轻击、右键重击、C 按住吸取沿现有 `SourceSwordPackets.Input` 校验槽和实例后分发。离开球、死亡、打开容器、拖到物品栏光标、丢弃或耗尽，均结束球并只恢复一次原手持物。普通枪的 C 近战入口不变。
4. `guardVisual(LivingEntity)` 读同步的 `effigy_guarding / effigy_guard_until`；`energyFraction(ItemStack)` 供独立格挡技能图标显示实际剩余能量。客户端几何只显示这些真实状态，不决定伤害、半径或能量。

催化剂完整记录已在本地同一 Clarity 固定版本找到：`build/perk-completion-20261008/clarity.json` 共 **1711** 条；此前回执 `count=93` 仅是候选池筛选数量，并非完整源文件只有 93 条。独立摘录为 `build/effigy-completion-20261008/clarity-catalyst-1206010521.json`，条目 `lastUpload=1768684436352`、作者 Hawkmoona，明确提供 7 秒与 30% / 15%。[Bungie 9.5.0 更新](https://static01.bungie.net/7/en/News/Article/destiny_update_9_5_0) 给出同一新触发方式与 30% 增伤；不再采用旧版“被球伤害目标易伤”的实现。

`SourceEffigyCatalyst` 以球保存的 creator UUID 和 `effigy_source_weapon` 查找唯一原枪，包括临时保存在球里的原枪和携带/储存实例；歧义副本不触发。本人/盟友拾取不会把增伤转移到另一个武器实例。短时窗口按世界、所有者、实例隔离；接受发射时经 `ExoticWeaponEffects.fired` 写入枪状态再由 `ShotContext` 捕获，命中事件按实际目标选 PvE/PvP；球自身 secondary 伤害不吃射线枪增伤。死亡、退出和换维度清理窗口，正常拿球/重击还枪不抹掉窗口。该所有权和 ULTRA 映射属于 MC 调用适配，非原生引擎调度已恢复。

原有 `WeaponPerkEvents.onKill` 的枪实例查找不会遍历球内 `effigy_stowed`，且球没有枪 perk pool；因此已专门补上球击杀挑战进度。仅对唯一来源毁灭雕像的已安装未激活催化剂 +1，库存、Armory、球内保存的原枪各按自身位置持久写回；死亡标记防止重复回调双计。没有借机给球运行原枪的其他击杀 perk。动作/吸取旧数据副本在同 tick 保存时保留刚提交的 nested 原枪进度，重击/收起还枪后不丢失。挑战目标与材料配方沿用现有 MOD Workshop 规则，是 MC 获取适配；不声称原生解锁流程已恢复。

## 可视适配与未恢复原资源

`SourceEffigyOrbRenderer` 让球成为三维物体，手持/掉落显示统一球体；护罩显示实际 5m 范围。GUI 保留原进化图标。颜色、32×16 球面和低 alpha 轮廓是独立 MC 呈现选择；使用深度测试、无深度写入的透明发光 RenderType，不是屏幕覆盖 HUD。原始射线与枪口特效仍由原有 trace VFX 消费者处理，本轮没有用这个球体替换枪口层。

本轮重新从最新资源导出两个 perk inventory tag 与 sandbox map，命令及原二进制在 `build/effigy-completion-20261008/source/plugs/`，解码报告为同目录上级 `plug-reference-report.json`：

```powershell
& ./tools/weapon_pipeline/charm_bridge.ps1 -Action gameplay-plugs `
  -TagList E:/destiny2mod-template-1.21.10/build/effigy-completion-20261008/source/plug_ids.txt `
  -OutputDirectory E:/destiny2mod-template-1.21.10/build/effigy-completion-20261008/source/plugs
```

按 `manifest.json` 校验三个 raw 的 SHA 后，对各 inventory 的 `stats_perks_offset=784` 调用现有 `tools/weapon_pipeline/source_gameplay_plugs.py:decode(data, at, table)`；该解码器会校验 inventory 大小、`80807381 / 80807387` 数组 schema、sandbox map schema 和索引边界。

|原文件|SHA256|恢复的关系|
|---|---|---|
|蜕变 `80DE0CB7`|`5137444F3A7444E974A0BBA6D096D170252C3D71FCD1EDB4157EC2CA6B4AA44F`|perk indices 2717/2719/4766 → sandbox identities 3954714927 / 1669774180 / 2917776374|
|进化 `80DE0CBD`|`B33CE08F9A35C85CA2DD6159741E309E552537CE80FC58F4D170E0207F84F9BE`|perk index 2718 → sandbox identity 1669774183|
|sandbox map `80DDF861`|`D736C64466A471C9EB21F7F3704D285B5460B463F15806FA69EEB696A5551A22`|上述索引与 gameplay 身份、damage index 的映射|

这些 sandbox 值是 gameplay 身份，不能当作资源 FileHash。各 inventory 行剩余 28 字节均为零，没有提供原球体 renderentity/mesh/material 或动作入口。最新武器的 effect owners `80CEA322→80A6DCDB`、`80D9D409→81203770`、`80CF412C→80CF8778`、`80D9D462→81203796` 是当前武器发射特效所有者，没有证据把其中一个当作蜕变球生成消费者。

具体缺口仍为：sandbox gameplay 消费者→原球体实体的生成 dispatch、球 mesh/material、持有/站立/轻击/重击/格挡原动作、吸取/压制的原 FX dispatch。不能把独立 MC 球面算作这些原资源已恢复。

数值还有三个未量化项：离开接触后的 disorient 持续时间、3 能量附近准确减速函数、末弹自伤的起始量与递增公式。公开最新资料只确定末弹每 0.7s 逐增致死，未提供数额。未拿其他 perk 的 disorient 时长代替；当前只有轻击 10 tick / 护罩 6 tick 接触窗抑制 AI 选敌，明确为 MC 接触适配。末弹暂不允许继续免费格挡，不伪造自伤递增公式；催化剂也不借用过去“攻击目标易伤”的已过时规则。

## 验证入口

新增 `SourceEffigyRelicTests` 的 holder 为 `destiny2mod_effigy`，结构为该 namespace 下复制的 `empty`。统一集成者负责运行 `effigyRelicGameTest`：

- `effigyRealBeamKillCooldownAndSerializedSphere`：真正射线击杀、旧库存固定 intrinsic、训练目标不产球、不消耗冷却、成功击杀唯一产球、实体存档重载、5 秒再产球。
- `effigyFullInventoryPickupLightDrainHeavyAndRestore`：满背包实际拾取、轻击接触和节奏、护罩伤害/回血/减伤/击退、首次与心跳消耗节奏、释放、重击压制与恢复原枪、不可递归产球。
- `effigyAlliedPickupSuperBlockStowAndLifetime`：超能拒绝、盟友拾取、收起恢复、持久寿命、物品栏光标恢复不丢失/复制武器。
- `effigyCatalystWorkshopInstanceAndSevenSecondDamage`：真实 Workshop 拒绝糖果生意材料、只消耗毁灭雕像材料并激活；实际球轻击击杀未激活不增伤、来源催化剂进度 +1（重复回调仍 1、另一实例 0、还枪后保留）、普通目标存活不触发、护罩伤害 ULTRA 后还枪实际射线精确 ×1.30、PvP 伤害入口 ×1.15、其他实例和 shooter 隔离、140 tick 到期。

统一集成最终于 15:20:05 执行 **All 4 required tests passed**（`build/effigy-relic-server-20261008.log:788`，BUILD SUCCESSFUL），包含 draw 清理回归和第四项催化剂测试，以及追加的球击杀挑战进度：nested=1、重复回调=1、另一实例=0、还枪后=1。由统一集成运行，本代理没有另启 Gradle/客户端；服务器结果与下述 Photon 可视回执分开记录。

客户端独立 scope `effigy_relic` 的 `SourceEffigyClientSmoke.tick(mc)` 在可丢弃测试世界真正射线击杀产球、调用实际拾取、按住 C 走客户端按键与网络、释放后按右键重击。它要求地面和持有物体的真实三维绘制计数、同步护罩和场绘制、实际 HUD Effigy 分支计数、专用图标和下降的真实能量，再检查重击后恢复原枪/图标复原。输出为该运行目录 `effigy-relic/acceptance.json` 及 `ground / held / guard / released.png`。这些截图验收 MC 呈现适配，不把它们写成原球体材质或动画已经恢复。

客户端验收期间额外修复了两条不同路径：通用 `WeaponPerkEvents.clear` 在切枪 draw 时误回收刚拿起的球，现由球体专属死亡/登录/退出/换维度事件管理强制结束；新增真实 `IGunOperator.draw` 回归。后一次日志 15:04:28 的 `input→heavy→finish` 则是测试脚本主动右键重击已经成功后，还在下一 tick 要求必须拿着球，故误报 `relic item network equip` 超时；现仅重击前要求持球，重击后继续检验原枪恢复，不改变超时或生产动作。该处修正后统一 Photon 运行通过，详见下段。

Photon 最终实际客户端已于 15:10:47 **PASS**：`build/effigy-relic-photon-client-20261008.log` 与 `build/fallen-client-smoke/effigy-relic/acceptance.json`，地面三维球提交 80、手持提交 80、护罩提交 98、真实 HUD 分支 141 帧、实际能量 0.8。真实射线击杀、拾取、C 按住与释放、右键重击后原枪/图标复原均通过。已打开 `held.png / guard.png` 检查：手持球在右下可见；第一人称在护罩内部时边界很弱，不能仅凭提交计数称护罩视觉完整，也不能称原球特效已复原。该验证是 MC 可运行闭环和光影兼容基础证据。

第四项首次比例断言暴露的是测试目标护甲：Zombie 默认 ARMOR=2，原版 `CombatRules` 按输入伤害计算有效护甲，所以 0.9 经护甲为 0.8442，1.17 经护甲为 1.103778；日志的血量差 0.84417725 / 1.1037598 与之吻合，并非增伤倍率变成 1.307。仅对倍率对照的两个目标设置 ARMOR=0，保留精确 ×1.30 断言和原容差；其他球伤害/压制测试不变，最终第四项已于 15:20:05 与另外三项一起通过。

首次统一执行暴露的 template 问题已处理：GameTest 自动加 holder namespace，改为专用 namespace 下 `empty`。测试目标随后改为 ZOMBIE 并固定击退抗性，但这并未解决重击断言；此前把 COW 类型当作标准 Suppress 拒绝原因的判断不成立（`MeleeCombat.enemy` 也接受它）。实际源码根因为 fixture 的血量：MC `Attributes.MAX_HEALTH` 上限为1024，`LivingEntity.setHealth` 夹到当前最大血量；设成2000的目标实际只有1024，经轻击与吸取后会被945重击杀死，不能再对死亡目标施加 Suppress。测试改为记录真实轻击前血量、给重击创建新1024血量目标，分别断言伤害、存活与压制，同时保留位置/半径/遮挡/冷却/能量诊断。生产 Suppress 没有放宽。断言改为 GameTestAssertException，失败会报告为测试失败，不再使整个服务器崩溃。最终四项已在 15:20:05 全部通过。

## 后续原动作与自伤源检查

本日后续已继续扩查原球入口，详见 [原动作与末能量新增检查](EFFIGY_NATIVE_ACTIONS_2026-10-08.md) 及 [持久 SHA/选择器回执](evidence/effigy-native-actions-20261008.json)。已重新导出七个携物候选 clip，并从第三人称原 bank/registry/selector 字节校验、遍历 953 个 action selectors；剑轻重击/护罩的 18 次类型 fallback 全部拒绝。新增活动/装备/启动/FX/战斗对象包检查 542235 个受支持文件也未找到球 consumer；原球类型分配、重击/护罩调度与自伤初值/递增式仍未证实，未写入运行。此处是新源检查的明确冻结结果，不是把上面的 MC 运行 PASS 改称原动作或公式完成。
