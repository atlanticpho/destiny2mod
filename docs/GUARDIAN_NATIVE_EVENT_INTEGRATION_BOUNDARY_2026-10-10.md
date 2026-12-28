# 真实动作图/事件样例的接入边界（只读）

2026-10-10。本报告遵照用户最新调整：停止继续扩写手工技能时序，保留当前两个 glide 修订文件；不再修改生产、运行新的游戏/构建或补 formal。以下建议是接入边界评估，未实现、未当成新的获批技能设计。新版已绑定并验收的技能动画样例仍为 **0**。

## 已完成动作专项的最小收尾

现存自然结束 LAN：`glide-restore-after-1791643558929`，本人和观察端实际退出码均 0。完整路径、现存日志/回执/6 张 PNG 的 SHA、当前源文件指纹和验证边界已保存 `build/guardian-glide-restore-closeout-20261010.json`（SHA256 `2ce8c47e36c930bd761373940cd2e704f7869bf26b2c98b2478875b4caed17fa`）。

- 日志：`build/guardian-glide-restore-client-probe/run-20261010-224521/{host,observer}.log`；实际重定向 launcher：`build/guardian-glide-restore-launcher-20261010-natural.log`。
- 回执：`build/guardian-glide-restore-{host,observer}/overlay-evidence/glide-restore-after-1791643558929-{host,observer}.json`。
- 本人投掷自然结束后，在 gameTime257977 恢复 action38；新进入追踪范围观察者在257986得到38。二者 start257943/duration90，与服务端保留包相同；不是从结束投掷时重启90tick。已实际查看本人 TP/远端 after-throw 原图，滑翔双臂与弯腿可见；这不是本人 FP 验证。
- 43 项独立离线检查已执行，只说明有限 helper/真实 Sequence 状态边界。未为两个新生产文件执行新的全量41项/`check`/JAR formal；旧 current41 属于历史生产版本。此次自然 LAN 未另建独立 after validator/formal collector；不能把夹具自报成功提高为全部生命周期验收。
- 死亡/真实重生、跨世界、被覆盖基础动作 STOP/CLEAR 的新实机扩展均未实施。停止前已启动的独立 cancel 游戏恰已自行结束（`glide-cancel-after-1791643943512`，双端exit0）；只保留现存材料，不在停止后扩验或升为formal。此夹具明确通过测试端调用生产 `ArcAbilities.cancel`，不是新增或已存在的单投掷 C2S 取消按钮证明。
- 进程审计未发现仍活跃的自己 restore/cancel 客户端或 runner；没有终止用户进程。旧冻结材料未覆盖。

保留生产源：`client/GuardianActionClient.java` SHA `b83c0fe86d2725b95112c62b5cee811efefa487a33cf8fc6a8f92a9fde2d66ba`；新增 `client/animation/GuardianGlideOverlayState.java` SHA `894f84266c4b2879ed3456ee194b5e6a6a8d397a79bf6b347a1bfc815bb6492f`。仅正常38↔6恢复特判；持续超能、落地39优先级、投掷期间完整下层滑翔、所有动作/持枪组合仍未解决。

## 可直接保留的基础接口

下表路径均相对 `src/main/java/com/atlanticpho/destiny2mod/`，行号为本次当前源码。

| 接口 | 可复用的实际职责 | 接入原生样例的边界 |
|---|---|---|
| `network/AbilityRequestPacket.java:12` → `ability/GuardianAbilities.request:51` | 真实 C2S 进入服务端；按职业/元素分发、校验已有预算/状态 | 客户端仍只能请求意图；不能发“已经到释放帧”让服务端执行伤害。现有 slot/action 路由只覆盖当前手工实现 |
| `ability/GuardianLoadouts.java:24` `selectElement`；`GuardianLoadout.CODEC:25`；`GuardianSkillDefinitions.find:44` | typed 存档、元素/职业、2星相槽、容量、分支切换取消；显式 runtimeAvailable | inventory hash/选项目录不是动作绑定；不能把可配置项自动放行成可施放技能 |
| `ability/GuardianPlayerInstances.java:14,20` `canPublish/claim` | 精确 Player 对象/当前连接归属、退休旧实例 | 查询追踪必须只读，不能在 StartTracking 抢占尚未登记的新Player。原生调度仍复用这一合法性边界 |
| `ability/GuardianActionAuthority.java:28,34,48,60,68` `begin/phase/stop/clear/trackingPackets` | 服务器 cast/publication 身份、同cast阶段、针对停止、生命周期屏障、原始 start/packet 补发 | 它不决定某技能应播放哪个源状态、何时释放。适合作为可信调度器的输出，不替代动作图 |
| `network/GuardianActionPacket.java:10`；`client/animation/GuardianActionSequence.java:14,28,36,43` | 7字段 wire、实例/发布顺序、停止 tombstone/CLEAR屏障和受限重入 | 目前 action 是固定整数，包没有 inventory hash/原生状态/事件表/视角资源ID；不能凭 action6 名称认定新版片段已绑定。需要确定的配置映射才能复用现有包 |
| `client/animation/GuardianMotionClips.java:31` `parse`、`:18` `sample`；`GuardianActionMotion.java:25` | 已重定向目标轨道校验、线性/平滑插值、不可变原时钟、皮肤/护甲共同采样 | 支持目标数据，不处理 native control→骨姿态解算。须按独立 retarget 审计满足 rig/轴/单位/父层级；不从NPZ presence默认值造骨姿态 |
| `compat/playeranimator/GuardianAnimationBridge.java:5`；`animation/GuardianLocomotionAnimation.java:27,49,51` | 可选 PlayerAnimator 层，读取同一 Motion 并送模型/护甲 | 没装 PlayerAnimator 的 TP边界保留；播放成功不证明源绑定或事件一致。已有本地/远端渲染通路可作为验证宿主 |
| `ability/MeleeCombat.java:12,13,17`；`armor/ArmorEffects.hurt` | 服务端敌我/遮挡/碰撞及实际伤害入口 | 可复用执行能力；伤害/射程/速度/位移仍须保留MC适配数值身份，不能当作原版参数 |
| `ability/GuardianAbilities.java:124,149` `cancel` 与死亡/重生/离线/维度入口 | 集中停止、已加载屏障清理、身份/世界保护 | 新事件调度器应挂同一取消生命周期，先失效待执行事件，再发停止/屏障。不会凭客户端视觉结束去撤销已合法产生的物体 |

## 必须与手写时序分开的耦合点

1. **服务端释放和命中。** `ArcAbilityRules.java:6` 是 `THROW_TICKS=26/RELEASE_TICK=7` 的MC样例值；`ArcAbilities.tick:198-221` 自增elapsed，在 action6+elapsed7创建手雷并播放音效，在26结束busy。`:211` 的 `.85` 发射速度、`.12` 竖直分量也为手工适配。`GuardianAbilities.tick:110` 按 `CAST=30/DEPLOY_TICK=14` 部署屏障；`ArcClassAbilities.java:320-335` 把裂痕16、近战6、球形闪电7、超能打击等散列为 action+tick 条件。不能仅替换动画JSON而保留这些常量并称事件还原。
2. **动作图和持续阶段。** `ArcClassAbilities.java:26,182-185` 将普通滑翔设90tick并复用手工 `storm_jump`；`:262-297`、`:335` 管跳跃/落地/保持等倒计时；`GuardianActionDefinitions.resolve:24` 根据固定action/剑/本地FP选择命名片段，`:82` 指定 LOOP/HOLD。它们不是从当前原生 controller/condition/event 解码产生的状态机。
3. **时轴再映射。** `GuardianActionPlayback.sample:32` 将 ONCE 的 elapsed/duration 线性缩放到 clip.length；`:35-36` 的 FISTS_IDLE 有专用2tick起点/35tick循环。`GuardianMotionClips.parse:35` 只接受1..100整数length_ticks，Sequence只接受1..240duration。要保留原始时间，必须先有原始时间单位/FPS证据和明确MC映射；不得把未知frame直接当20Hz。只提供 `interpolation: linear` 不能解决时轴、组合或event缺失。
4. **第一人称手和持械窗口。** `client/render/armor/ArcFirstPersonRenderer.java:21` 起有手写 camera-space ARM/PUNCH/CAST帧表；`:85-111` 对6按手投影/隐藏武器/释放常量绘制；`:196` 将独立 chain_lightning_fp 轨映射到16tick。`client/render/NativeGunFov.java:18` 的 action6 3≤t<23 接管窗口也是现有手工策略。TP替换不会自动替换这些路径；需要有证据的独立FP profile、手/武器/相机轨和事件契约。
5. **混合与恢复。** `GuardianActionDefinitions.Definition.upperBodyOnly:11` 是 action6/pulse_throw 特判，当前 `GuardianGlideOverlayState` 又只保留普通38被独立6覆盖。原生图若有更广的层/混合/程序动作，须记录真实机制并用明确策略替换，不能不断叠加action数字特判。此处不建议在源图未知时开发通用优先级栈。
6. **资源及事件没有共同注册契约。** 当前 Clip只有轨道/长度/插值/混合，不包含可信技能绑定、阶段、事件或服务端根运动；客户端assets reload也不是服务端事件表。共同 inventory目录的runtimeAvailable只能声明现有能力。当前不存在可直接填入 native marker 来驱动技能事件的注册入口。

## 首个真实样例的最小可替换边界（建议，未实现）

先保留现有网络身份、Player归属、冷却/选项、伤害执行与渲染宿主。新增的第一层应是一个**仅接收已确认绑定证据的样例profile**：精确技能/职业/元素、版本与SHA、控制器/条件→实际片段→rig/solver证据，FP/TP各自变体与目标轨道、原始时间单位、明确事件位置/身份，以及单独的MC适配值。未知字段保持未知并拒绝对应可运行能力；候选哈希/名称/marker数字不得补猜成释放事件。

服务端最窄的替换点是将该技能 `tick` 中的“action==N && elapsed==常量 → 生成物体/伤害/进入下一阶段”搬到该可信profile的**事件调度**。调度必须先核exact-owner/world/合法状态，按 cast+阶段+事件序号只执行一次；跨tick消费区间和MC取整误差明确记录；取消先使待触发事件失效。保留当前事件处理函数/实体/伤害接口，但它们只消费服务端调度出的已验证语义事件。图中无法确认的事件不能沿用手工常量冒充native。

客户端则让已确认“技能+阶段+变体+视角”映射选择重定向clip/原始时钟，不把 clip总时长百分比用来反推服务端释放。若首例只有固定映射且现有action足够，可先沿已分配action与7字段包输出；若必须动态选择多源资源/多层状态，先明确需要携带的profile/phase/variant身份，再评估协议，不能在动作名中暗藏新同步语义。FP与TP的时间映射分别核验，相机/根运动有消费者证据后才进入各自通路。

这样首例可以替换一项已证实的调度和片段，而不重做存档/选择/所有权；其余手工技能保持明确标注，等待各自引用链。共享、程序驱动或混合机制本身也属于有效结果，无独立片段时不制造片段。

本次读取源指纹：`build/guardian-native-event-boundary-source-audit-20261010.json`。该文件仅证明本次只读审查字节，不是编译/JAR或新实机凭据。完整目标骨架、轴/单位、FP/TP导出限制继续以先前冻结 `docs/GUARDIAN_RETARGET_READINESS_2026-10-10.md` 为边界；本次没有重跑其研究工具。
