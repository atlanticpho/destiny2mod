# Dusk Walker 战斗交付说明 · 2026-09-21

目标环境：**Minecraft 1.21.1 / NeoForge 21.1.233 / GeckoLib 4.9.2 / Java 21**。仓库目录名中的 1.21.10 不是本次运行版本。

正式包已构建并校验成功，已复制至 [destiny2mod-1.0.0-dusk-walker-20260921.jar](../build/releases/destiny2mod-1.0.0-dusk-walker-20260921.jar)，大小 **67,917,237 bytes**。正式构建 **BUILD SUCCESSFUL in 7s**，主控执行 `tools/walker_integration/verify-release.py` 校验 **PASS**。

SHA256：`1c90d6082af961ebda25b7598262392f65dbb71f017c50e329e54a530de320ad`。

## 已交付机制

- 服务端主炮实体弹道、预警、爆炸遮挡和不破坏地形；EMP 预警、范围伤害、减速与击退；头部机枪连射。主开发已确认第二轮 2× 实机烟测的主炮、机枪和 EMP 均可见。
- 六条腿各自护甲、破甲硬直、核心限时暴露、恢复及正常死亡移除；破腿不修复。六腿全破仍会结束暴露、恢复行动，可继续通过 BODY 伤害击杀。
- 服务端按当前动画姿态的真实立方体求最近命中；覆盖 ProjectileUtil 实际 wrapper 和外延候选、BODY 遮挡核心、普通实体最近表面遮挡、射线穿模型空隙。移动碰撞仍使用单个 AABB。
- Skiff 投送与落地生命周期、阶段开火限制、NoAI 中断、存档恢复；已发射弹丸不会因射手硬直或死亡凭空消失。
- `/d2walker spawn|drop|elite|boss|drop_elite|drop_boss [position]`，需权限等级 2。精英/BOSS 在入世界前配置 rank，首次光等赋值保留 rank。
- 普通 MINOR 默认无 BOSS 条；精英 MAJOR 条半径 64 格，BOSS 条半径 96 格，按附近有效玩家维护并在死亡/移除时清理。配置本身不附加专属血量倍率。
- 3780 块现有模型使用 4096×4096 Dusk 基础色；核心发光图已由运行渲染层在核心暴露时启用。**body/turret 与腿甲统一棕灰、尾舱盖补色**已由 Dirac 更新，第三轮客户端实测确认棕灰配色生效；此前的橙赭壳体配色不再作为最终目标。配色属于有来源的近似重建。
- 默认模型 SCALE=2，构造阶段即刷新实际移动盒为 12×8×12；真实姿态命中与尺寸同步。EMP 服务端有效半径为 14 格。
- EMP 完整电弧冲击和 Skiff 可见几何已接入；Dusk 腿灯使用独立 12 面（每腿 2 面），`WalkerLegLightLayer` 已注册，不依赖共享腿部 atlas 的整片发光。第二轮实机已确认腿灯、核心、主炮、机枪和 EMP 五项捕获通过。
- 新增落地镜头震动：32 格范围、持续 24 tick（1.2 秒），按距离和时间衰减；遵循无障碍设置 Screen Effects 的强度，设为 0 时无震动。只改变渲染镜头角度，不修改玩家瞄准或运动。第四轮宽景客户端烟测落地触发 1 次，峰值 `peakDegrees=0.175440788`（机位测量值，并非全局最大幅度）。
- 通用代码中的 `WalkerLandingImpactEvent` 承接瞬时落地通知：服务端仅在真实 `FALLING + onGround` 成功转入 LANDING 时广播一次，客户端收到后发布本地事件。保持着地、存档重载和晚加入跟踪不会补播；再次真实投送落地可以再次触发。
- 新增 `WalkerImpactPayload` S2C 命中通知并注册于 `NetworkHandler`：依次编码 X/Y/Z 三个 double 和 kind int（主炮=0、机枪=1），向同世界 64 格内玩家发送，跳过 FakePlayer。接收后在主线程通过 NeoForge 事件总线发布 `WalkerProjectileImpactEvent(position, kind)`，通用网络代码不直接引用客户端类；实体消失不影响命中位置传递。第三轮已验证客户端事件收集与命中几何完整链路，收到主炮命中包 2 次、机枪命中包 12 次。

基础数值为本 MOD 的暂定平衡：600 HP、六腿各 80 护甲；BODY ×0.2、开放 CORE ×2.0。落地/硬直/暴露/恢复/死亡分别为 175/79/160/60/132 tick（20 tick=1 秒）。主炮预警 40 tick、爆炸半径 3.5 格；EMP 伤害 8、减速 II 50 tick；机枪每轮 4 发、单发基础伤害 3，保留原版受伤无敌帧。难度、光等和其他伤害事件可能改变最终结果。完整数值见 [WALKER_COMBAT_MECHANICS](../tools/walker_integration/WALKER_COMBAT_MECHANICS.md)。

## 奖励归属与数量

`WalkerRewards` 只新增一份共享物理材料掉落，不按贡献人数复制，不另发弹药、微光、枪或护甲。

| 材料 | 普通 MINOR | 精英 MAJOR / BOSS 共用档 |
| --- | --- | --- |
| 铁锭 | 2–4 | 6–10 |
| 铜锭 | 1–3 | 3–6 |
| 红石 | 1–3 | 4–8 |
| 强化核心 `enhancement_core` | 10% 概率 1 个 | 1–2 个 |

- `AmmoEconomy` 管理特殊/重型弹药及保底计数；`WorkshopLoot` 管理微光；`ArmorLoot`、`MonsterDropHandler` 保留现有装备池。四处均已接入仅针对 Walker 的 `allowsSharedRewards` gate。
- Walker 三种 rank 均走现有 `killGlimmer`，**默认 10 微光**，可由 `config/destiny2mod-workshop.json` 修改。BOSS rank 不触发现有仅凋零/末影龙使用的 `bossGlimmer`（默认 250）或 Adept 奖励。
- `MonsterDropHandler` 的装备抽取概率为普通 15%、精英/BOSS 30%，Walker 按显式 rank 判定，不以命名冒充精英。这是该 handler 的概率，不是所有装备池合计概率。
- 仅服务端结算。真实合法玩家首发致命一击可直接归因；普通贡献记录上限 64 人、有效期 1200 tick、有效距离 96 格。环境终结仅可用近期且仍有效的贡献者归属材料，现有共享奖励仍要求直接玩家击杀。
- `doMobLoot=false`、debug/清理伤害及不合格玩家来源不发奖励；死亡入口防重入，存档结算标记避免重复 `die`/重载补发。材料进入正常掉落捕获，可受 `LivingDropsEvent` 取消；之后取消掉落不会回滚较早死亡事件已发的微光。标记不提供崩溃时的跨库存/世界事务保证。

## 当前验收状态与边界

- **服务端回归已通过：默认 2×、首次入世界尺寸、外延射线、EMP 14 格范围，以及机枪在 1×/2× 下由真实调度器发射并命中铁傀儡。**外延夹具自动读取 worldPose 和移动包围盒，保留尺寸及真实外部候选断言。
- **第二轮 2× 客户端烟测已由主开发确认通过**：腿灯、核心、主炮、机枪、EMP 完整电弧五项均可见，原机枪未观察到的问题已关闭。
- **第三轮 01:05:00 与第四轮宽景客户端烟测均完整通过，当前功能与视觉验收完成**：八项画面全部捕获，命中 payload、落地震动、实际棕灰配色和 EMP 均已确认。第四轮仅调整测试镜头位置 `(16,91,29)`、朝向 `(0,82,8)`，未修改生产代码，清楚展示 EMP 全圈 28 格直径。
- EMP 旧范围偏小的根因已明确：**Geo 默认渲染层没有带上 `nativeScale`，旧代码仍将半径 14 除以 2，实际只绘出半径 7 格**，并非仅由 fade/展开阶段造成。现于模型渲染恢复后的世界坐标栈直接绘制 14 格半径，并提前达到全范围。
- 机枪/主炮原版粒子已清除，弹道及命中特效使用自定义几何；生产 `enemy/walker` 包检索 `ParticleTypes`、`sendParticles`、`addParticle` 无匹配。**未测试 Photon/其他光影包兼容性，也未进行多人性能压测**，本轮验收不覆盖这些场景。
- 正式发布包已完成构建、复制与产物校验，发布路径见文首；本轮功能、视觉及打包验收完成。
- 侧火箭未交付；`sideRocketLauncher` 仅配置预留。特殊破坏残骸缺已校验的损坏/分离部件资产和渲染，`RARE_WRECK` 明确拒绝，不使用完整模型充数。未交付公共事件、自然循环刷怪或多人活动奖励箱。
- 涂装不是原版 Dusk shader/dye 完整复原；金属/粗糙度辅助图未自动启用。腿灯现采用独立表面渲染解决共享 atlas 无法安全定位的问题；该实现不代表原版腿部动态蓝电弧材质完整还原。资产依据和共享 UV 限制见 [涂装 README](../art/enemies/fallen_walker/dusk_paint_20260921/README.md)，其早期“腿灯未发布”记录不代表当前独立渲染层状态。

## 验证与复现

最新统一服务端验证：`build/walker-combat-gametest.log` **01:03:17：All 42 required tests passed；BUILD SUCCESSFUL in 24s，无 ERROR**。本次已编译完整命中 payload、落地事件及 CannonTarget 新代码。覆盖默认 2× 尺寸和真实射线、1×/2× 机枪调度器命中真实铁傀儡、EMP 14 格范围，以及 FakePlayer 世界成员/BOSS 条、join 后 rank、首击致命与重复死亡、实际 `doMobLoot=false` 死亡抑制共享微光等。该记录取代此前 00:48:30 的 40 项通过记录。

新增服务端回归 `landingImpactOnlyOnTouchdownNotReloadOrTracking` 已随本次统一运行通过：真实落地只广播一次、连续着地不重复、重载/晚跟踪不补播、再次投送可触发新落地。

主开发确认第三轮客户端 **01:05:00 完整通过**，第四轮宽景复跑同样通过，实际八项画面为 `[emp-wave, emp-pulse, projectile-MACHINE_GUN, impact-1, emp-warning, impact-0, projectile-CANNON, combat-core]`。两轮命中包均为 `kind 0=2 / kind 1=12`、落地均 1 次；第三轮峰值角度 `0.406211853`，第四轮宽景为 `0.175440788`，符合不同机位下的衰减表现。实际棕灰配色、独立腿灯/核心与 EMP 全圈已确认；Photon 兼容及多人性能不在本轮测试范围内。

正式包校验 `verify-release.py` **PASS**：核对 geometry/animation/data 的 SHA、当前涂装与灯图、loot 数据、impact 与 camera 类；确认无 GameTest 内容混入、GeckoLib 为必需依赖，原始 BB 文件未被改写。发布文件已核实存在，大小与主控记录一致。

在仓库根目录按顺序执行；与主开发协调，同一时间仅一份 Gradle。脚本仅使用进程局部 JVM 参数解决本机启动问题。

```powershell
pwsh -NoProfile -File ./tools/walker_integration/gradle-local.ps1 compileJava compileGameTestJava
pwsh -NoProfile -File ./tools/walker_integration/gradle-local.ps1 -PgameTests runWalkerGameTest
pwsh -NoProfile -File ./tools/walker_integration/gradle-local.ps1 -PgameTests runWalkerClientSmoke
# 复现正式打包（仍需协调 Gradle 使用）：
pwsh -NoProfile -File ./tools/walker_integration/gradle-local.ps1 build
```

GameTest 使用 `build/walker-gametest`，客户端烟测使用 `build/walker-client-smoke`。复跑时检查上述八项捕获集合、命中包及落地计数，并人工检查独立腿灯与震动画面；进程正常退出不等于视觉覆盖完整。发布 JAR 已由主控完成复制与校验，《修改记录》仍由主开发单独维护，本说明不代改。
