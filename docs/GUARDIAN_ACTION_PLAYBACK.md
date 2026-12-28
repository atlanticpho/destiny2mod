# Guardian 动作播放约定

## 数据与播放策略

现有 58 个动画 JSON 和 Blockbench 工程保持原样。客户端从
`assets/destiny2mod/guardian_animations/**/*.json` 发现资源，资源包覆盖由
`ResourceManager` 选择。片段继续使用 `length_ticks`、`tracks`、可选混合时间；
省略 `rig` 表示旧模型空间格式，显式 rig 目前只接受 `blockbench_local_v2`。

加载检查骨骼名、通道名、有限数值、非负且严格递增的关键帧时间和长度范围。
长度允许 1–100 tick，因此原有 3 tick 的 `storm_jump_land` 可以正常加载。
`body` 仅允许 `bend`，全模型位移/旋转应写入 `torso`。

可选 `interpolation` 接受 `linear` 或 `smoothstep`。省略时保留现有 smoothstep；
线性烘焙导入应显式选择 `linear`，避免播放器在相邻采样之间再次改变曲线。
`guardian_blockbench.py import --interpolation linear --output <暂存目录>` 会保存该选择，
`guardian_export_all.py` 的编辑工程回读按每个源片段保留选择。既有58份运行资源及
用户工程没有批量改写。此选项仅控制目标通道帧间采样，不证明原版曲线、四元数解码、
FP相机或技能事件已经还原。

`GuardianActionDefinitions` 集中维护动作 ID、片段、镜像和持枪手臂策略。
侧向闪避/推进、持剑屏障以及只属于本地玩家的第一人称连锁闪电变体，
在收到动作时解析一次；同一动作的皮肤与护甲保留同一个片段实例。
资源重载后的新片段用于随后开始的动作。

| 策略 | 片段时间 | 生命周期 |
| --- | --- | --- |
| `ONCE` | 按动作包 duration 缩放到整段片段 | 包 duration |
| `LOOP` | 原速按片段长度取模 | 包 duration |
| `HOLD` | 原速播至末帧后保持 | 包 duration |
| `FISTS_IDLE` | 保留 `2 + elapsed % 35` 呼吸窗口 | 超能激活时可延长 |

`storm_attack_hold`、`arc_staff_idle`、`arc_staff_guard` 使用循环；
`storm_jump` 使用末帧保持。混合权重始终使用动作生命周期，不随循环相位重新淡入，
也不在被保持的片段末尾提前淡出。

## 共享采样与取消

- `GuardianActionClient.motionFrame(entity, partial)` 返回定义、片段和统一采样结果。
- `GuardianActionPlayback.joint(...)` 读取刚性护甲关节。
- `GuardianClipTransform.sample(...)` 将同一个采样结果应用到 PlayerAnimator 皮肤。
- `GuardianActionMotion` 共享取消时间。一般取消使用 3 tick 的 INOUTSINE 淡出；
  原先要求立即卸载的猎人完整翻转动作继续立即停止，避免倒转收招。
- 切换世界或退出时立即卸载动作层并恢复动作相机；后续动作替换滑铲时释放强制碰撞姿态。
- 缺失/非法片段释放旧动作层。未安装 PlayerAnimator 时护甲保持对应的原版骨架。

## 动作包顺序边界

`GuardianActionSequence` 按客户端玩家实例保留最近接受的开始时间和该时间下已接受的动作 ID，
即使动作已结束，也拒绝重复包、更早开始的动作包、已过期包和超出 2 tick 时钟容差的未来包。
例如服务端同 tick 发出 `A(t) → B(t)`，随后到达的 `duplicate A(t)` 不会覆盖 B；
开始时间推进到 `t+1` 后，A 可以作为新动作再次接受。此记录不会只记住最后一个动作 ID。
术士攻击起手的重播保护也保留到起手画面结束之后。

客户端序列、取消淡出和滑行姿态恢复三类弱键记录使用 `WeakIdentityMap`，按对象身份区分玩家，
而不是 `Entity.equals` 的实体 ID。收到同 ID 新玩家的动作时先结束旧对象动作，
新对象有独立序列；旧对象的清理不会删除新对象的淡出或恢复计时。
本地玩家替换/死亡后恢复遗留动作相机；闪身第一人称尾段保留完整26 tick，随后释放 viewer 引用。

必须区分两种停止协议：

- `STOP_SLIDE` 的时间是原滑铲的 `start`，只停止当前同一玩家实例、同一开始时间的滑铲。
  接收器同时保留已停止滑铲的时间上界（tombstone），即使停包先于起手包到达，
  之后的同时间或更早滑铲也不会复活；该记录不拦截同 tick 的其他动作，
  旧滑铲停包也不会终止开始时间更新的滑铲。
- 通用 `STOP` 的非零时间目前来自术士取消滑翔，发送的是停止事件的 `now`，
  不是被取消动作的 `start`。它排除更早开始的后续到达动作，允许同 tick 新动作。
  来源：`ArcClassAbilities.jump` 的滑翔取消分支。

旧服务端路径还会发送 `STOP(start=0)`，其语义仍是无条件停止当前动作，保持兼容。
零时间戳无法识别过期停止包；非零通用停止事件也不携带被停止动作的实例身份。
同 tick 不同动作之间的任意乱序、同一动作 ID 在同 tick 的两次合法实例，
都不能仅凭现有字段完整区分。以上防护覆盖明确的重复与滑铲停包场景，
不表示任意乱序已经解决。当前不增加协议字段；进一步区分需新增服务端序列号或动作实例 ID。

### 追踪补发与屏障施法归属

`ArcMobility`、`FistsAbilities` 和 `ArcClassAbilities` 在实际发送每个动作阶段时记录
原始 `actionStart`；`GuardianAbilities` 的屏障施法保存原始动作包。
`StartTracking` 补发使用这些原始值，不再由补发时刻和阶段计数反推开始时间。
同一 tick 内切换阶段仍分别记录各阶段实际发送值，重复追踪不会重新起算动画。
这些时间是 MOD 服务端动作时间；当前释放事件仍使用现有 MOD 适配值，
不代表已确认原版动画事件时点。

各技能共用 `GuardianPlayerInstances` 登记当前玩家对象，优先核对服务端 `PlayerList` 的真实连接对象；
替换玩家先退休旧对象并清理旧技能，再建立自己的新状态。退休成员使用 `WeakIdentitySet` 按对象身份比较，
不使用 `Entity.equals`：Minecraft 重生会复用实体 ID，按实体 ID 比较的弱集合会误拦新对象。
五个技能子系统的独立取消、退出和 tick 均保留对象归属检查，退休对象不能删除新对象的记录，
也不发送可作用于同实体 ID 新对象的 STOP0 或状态同步包。

屏障进行中的施法记录同时绑定 `ServerPlayer` 对象与 `ServerLevel`，
不能仅凭同 UUID 或 `ABILITY_CAST > 0` 继续释放。接管时清理旧对象的施法计数和已部署屏障；
新对象建立状态后，旧取消回调不再按 UUID 扫描并删除新屏障。当前对象的取消与接管阶段清理会检查服务器各世界
已加载的屏障实体，按 owner UUID 清理，不受玩家当前位置、64 格或切换后所属世界限制，也不为此加载区块。
死亡、退出、重生及切换维度仍走当前对象的取消清理，
服务器停止时清空瞬态记录和实例登记。
没有有效归属记录的遗留或复制施法计数会取消并归零，不会触发迟到屏障部署，
也不会新增一次施法消耗；已有冷却按原有规则计时。

新增离线检查 `GuardianActionOrderingChecks` 覆盖同 tick 重复与滑铲停止场景，并包含新动作可正常接受的正向对照。
`GuardianWeakIdentityChecks` 另覆盖相等实体 ID、不同对象以及实体 ID 改变后的退休成员识别。
独立服务端测试入口 `runGuardianActionSyncGameTest` 在 `GuardianActionSyncGameTests` 与
`GuardianOwnershipGameTests` 中共注册 13 项测试，覆盖原始开始时间、阶段切换、屏障实例替换、无记录计数，
以及同 UUID/同实体 ID 的旧取消、tick、独立退出回调和跨技能接管。
正向对照包含真实屏障/手雷实体、推进位移、超能能量、猎人服务器投射物模拟与当前对象自行取消；
屏障部署要求实体恰好增加 1 个且冷却开始。维度与死亡检查在另一 `ServerLevel` 建立实际已加载屏障，
调用服务端事件处理器后验证同 owner 跨世界清理与其他 owner 保留；测试准备外国区块和生产清理不加载区块分开处理。
不构成真人跨维度或多人观察视角验收。
2026-10-10正式运行的 `build/guardian-action-sync-build.log` 记录原技能回归7/7、
上述动作同步及归属13/13均通过。跨世界夹具最初只准备中心区块导致超时，
修正为测试专用region ticket及5×5 FULL邻域后重新通过；生产清理仍不请求区块。
另一独立试跑遗漏 `-PgameTests`，虽显示BUILD SUCCESSFUL但没有测试函数，未计入通过证据。
这些是服务端逻辑测试，不构成真实多人画面或真人跨维度验收。

## 离线回归

构建后运行：

```text
python tools/tests/run_animation_system_checks.py GuardianActionPlaybackChecks GuardianActionOrderingChecks GuardianMovementChecks HunterRuntimeChecks GuardianWeakIdentityChecks
```

测试覆盖全部 58 个片段、非法资源、各播放策略、镜像后的皮肤/关节一致采样、
共享取消淡出、重复/过期动作及停止事件同 tick 后合法的新动作。
本轮5组均通过：播放2994项、顺序23项、移动规则、猎人38115项、弱身份23项。
另 `guardian_interpolation_assets.py` 暂存导入/回读10项通过，69份既有工程与片段SHA不变。
这些测试不替代游戏内第三人称、第一人称切换和多人观察视角的视觉验收。

## 实际双客户端的有限回归

`tools/tests/run_guardian_action_clients.ps1` 通过既有 `-PplayerAnimatorCompat` 启动两个独立测试客户端，使用项目已有 PlayerAnimator 2.0.4+1.21.1。它们在复制的测试世界内通过生产 C2S 请求释放电弧脉冲手雷和屏障；Netty 只读记录实际解码的动作包，不注入 S2C。正式 run 为 `action-1791629409973`，两端各8张截图、5条实际动作包，日志位于 `build/guardian-action-client-smoke/run-20261010-184930/`，独立核验报告为 `art/abilities/d2_skills_245048_20261010/existing_arc_two_client_validation.json`。

核对了两端相同 entity/action/start/duration、中段有效动作层、实际 RenderPlayerEvent.Post 模型角度和结束后恢复。本人投掷 FP、本人投掷 TP、远端投掷 TP、远端屏障前倾及取消后中立姿态已经查看实际截图。屏障按现有设置在施法时切到第三人称，结束后恢复第一人称，此相机行为也保留在快照中。FP截图只是投掷中段手臂变化，不构成完整手部朝向、握点、视野或全程质量验收。

两次正常投掷各使真实服务端目标 HP 200→180；投掷后立即切分支的独立场景等待140 tick仍为200、无手雷，剩余冷却未清零。实际屏障由1个变0个，等待70 tick无残留且冷却保留。每个独立场景间夹具明确重置预算，这些重置不证明自然冷却恢复；取消场景中的预算保持单独核对。

首次2GB及后续3GB试跑发生内存不足，日志保留。4GB试跑清理专属复制世界的既有持枪NPC后稳定运行，但第一轮截图过早；后续白昼中段轮发现未启用可选 PlayerAnimator，虽包/逻辑通过，第三人称皮肤仍是站姿。两轮均不计作正式动作视觉证据。正式轮加入两端 animator 已加载、实际动作层 active 和模型渲染角度断言后重跑，生产动作渲染及原工程未修改。

此回归只覆盖已有手工电弧投掷/屏障、可靠有序连接和这几个取消场景。移动、瞄准、射击、换弹、死亡、跨维度、追踪重入、任意乱序及其他技能没有因此全部通过。新版原生动作绑定、源释放事件、FP/TP重定向及首个新版完整样例仍为false；后续生命周期检查单独记录，不改写本轮冻结证据。

## 后续真实生命周期检查与重生缺陷修复

独立双客户端 `lifecycle-1791630923879` 实际执行六个场景：投掷中死亡并按原版死亡页重生、重生后再次投掷、屏障部署前死亡并再次原版重生、重生后再次部署屏障、已有屏障时在投掷中实际进入下界、返回主世界后观察者离开追踪范围并在屏障动作中重入。夹具发出的实际 `PERFORM_RESPAWN` C2S、两次服务端/客户端对象替换、真实事件顺序、两端动作包、12份服务端快照和20张PNG均保留。正式日志位于 `build/guardian-lifecycle-client-smoke/run-20261010-191449/`；独立核验为 `art/abilities/d2_skills_245048_20261010/existing_arc_lifecycle_validation.json`，核验工具是 `tools/tests/verify_guardian_lifecycle_clients.py`。

第二次试跑真实暴露一个此前人工接管测试遗漏的顺序：原版先把新玩家加入世界并触发 StartTracking，之后才替换 PlayerList 的 UUID 对象，最后触发 PlayerRespawnEvent。原 `trackingAction → cast → claim` 把这一合法新对象提前退休，导致重生后请求被拒绝、冷却不再递减。失败 run `lifecycle-1791630429664` 原样保留。修复使 `GuardianAbilities.trackingAction` 只读已有 cast 并核验确切 owner/世界，不在追踪查询中抢占或退休玩家；正式 PlayerTick/生命周期入口负责接管。

新增服务端回归重现真实事件总线的提前 StartTracking 顺序，再验证新对象冷却继续递减和正向释放；它本身是回调顺序模型。随后真正的两个客户端重生重跑通过，才补齐该模型的实机边界。最新统一服务端回归为7项原技能、14项同步/归属/重生、7项配置，共28项，记录在 `build/guardian-loadout-build.log`；六套离线检查记录在 `build/guardian-respawn-fix-offline.log`。

正式实机回执中，重生后手雷使目标HP200→180；新屏障实际部署。死亡/维度取消均无迟到手雷或屏障、无迟到伤害，已经消耗的预算继续递减。跨维度清理计数检查所有已加载服务端世界。追踪重入收到相同原始start=262591的补发，远端模型按原阶段显示，没有从起手重播。最后一个屏障是正向部署用例，保留1个实体符合该场景。检查条目含每tick重复采样，不能把209条observer记录当作209个独立场景。

原启动包装脚本exit=1的原因另有记录：Windows PowerShell重定向后的Process.ExitCode丢失为null。两游戏的PASS回执与BUILD SUCCESSFUL日志均存在；不能宣称原wrapper或未知child exit为0。修复runner保留Handle的最小进程实验通过，未为该包装修复重复启动游戏。完整限制见同run的 `launcher-reconciliation.json`。

这些是现有手工电弧动作的有限多人生命周期回归。原生技能绑定、原生事件调度、独立FP/TP重定向、任意网络乱序、持枪叠加及完整四元素体系仍未通过。后续移动对照已发现投掷零值腿轨覆盖下层姿态，失败回执独立保留；其修复与实测另记，不把上述生命周期通过扩展为移动兼容通过。

## 后续已修复的空手移动叠加

真实反例 `movement-1791631743836` 中，投掷中段双腿归零，空中和蹲伏仍有真实服务端位移，但渲染腿/蹲伏姿态被覆盖。运行时只为action6且clip为pulse_throw增加明确上半身策略；skin和armor共同透传腿/root，上半身保留下层蹲伏枢轴与torso倾角，gait仅补下肢。通用全身采样与用户JSON/Blockbench均保留。

修复后正式 `movement-1791632508252` 的空手行走、正常跳跃、蹲行控制/投掷六场景完成，两个客户端各12PNG、3条相同原始start动作包。独立129项数值检查通过，实际远端空中弯腿/蹲行弯腰图和本人FP收招底边手臂图已查看；它们不构成FP完整握点/构图质量验收。首轮缺陷与中间捕获边界不通过的回执均保留。

来源审计、每类组合规则与缺口见 `GUARDIAN_ACTION_MOVEMENT_AUDIT_2026-10-10.md`。正式收集报告为 `existing_arc_movement_validation.json`，三张实际画面的人工查看记录另存 `existing_arc_movement_visual_review.json`。新增319条skin/armor及正反对照检查已纳入七套Java离线回归，统一check/jar与28项服务端测试再次通过。日志为 `build/guardian-movement-mask-offline.log` 和 `build/guardian-loadout-build.log`；此阶段JAR SHA256为 `f89f2571073d32859df2840e9897d8f6c5128e76b6c4f77931ede529c760b47e`，未部署。

这些结果仅覆盖所测三个空手组合。奔跑、职业二段跳/高处下落、MOD实枪ADS/射击/换弹、其它动作及原生技能还原均需继续；不能把此阶段构建或数值检查当作四元素任务结束。

## 投掷投影与升空停止消息的后续修复

持实枪的四项旧电弧专项已实际测试瞄准射击、正常换弹、busy拒绝及投掷前后接受的换弹。127项检查、16张PNG见 `existing_arc_weapon_action_validation.json`；它发生在后述投影修复之前，且观察到的换弹并发不是已批准的职业设计。

投掷接管手部渲染时，原 `NativeGunFov` 仍套用隐藏枪械的窄视野。只让action6第3至23tick之前保留进入手部pass的镜头投影，并让renderer使用同一接管条件；未改手臂关键帧或用户工程。独立162项实际前后投影检查及六组空手/枪械腰射/ADS、skin/armor的30张修复后PNG见 `existing_arc_throw_projection_validation.json`。ADS护甲起手可见顶点由0/960变为681/960；11tick下沿裁切和16tick完全出框仍存在，不能称完整握点或构图还原。

新增真实顺序反例：泰坦升空action5后同tick接受投掷action6，落地的全局STOP0错误结束客户端投掷，而服务端仍在第7tick生成手雷。修复把升空停止改为STOP_LIFT=50，携带原升空start；客户端仅停止相同start的action5，并记录已停止升空，拒绝它的迟到START。包仍为6字段、协议18，其它STOP0的全局归属问题尚未解决。详情为 `GUARDIAN_STOP_OWNERSHIP_AUDIT_2026-10-10.md`。

失败前2项/修复后3项真实生产处理器与客户端顺序状态机回归见 `existing_arc_lift_stop_validation.json`。20:38统一构建包含7项技能、14项同步/归属、7项配置及3项升空停止，共31项；七套离线回归通过。当前JAR SHA256为 `029f993f6d82de772deb026efebc097ffbb8ac2acf381e8dcc937a22956e3bf2`，未部署。真实双客户端升空后投掷专项另行执行，不能用服务端测试替代其画面验收。

历史移动回执中的 `GuardianActionClient.java` 保留旧SHA；后续校验仅通过明确冻结的修复前快照核对旧字节，同时严格核对当前修复后SHA。旧回执不是当前源码的重测证明。新版技能动作绑定、转换、接入、实机仍均为0，不能以这些现有手工电弧修复结束主任务。

后续正式双客户端 `lift-throw-1791636752783` 已执行：本人FP/TP两种镜头、旁观者远端动作共12张PNG，独立147项检查通过。两个客户端收到相同START5→START6→STOP50六字段消息；自然落地后同一投掷start保持，目标HP200→164，动作/实体正常结束且预算保留。首轮三项截图时序缺陷及失败核验保留，没有更改生产代码来通过夹具。

详细原日志与源前后指纹见 `GUARDIAN_LIFT_THROW_CLIENT_VALIDATION_2026-10-10.md`；独立再次收集见 `existing_arc_lift_throw_validation.json`。root另人工查看三张最终FP起手、本人TP落地、旁观者落地原图，记录为 `existing_arc_lift_throw_visual_review.json`；FP中段出画缺口依旧，低天花板导致画面偏暗。启动器文件是工具stdout返回的明确转录，两端原Gradle日志均保留，不能把转录称作原重定向日志。这只通过所测正常有序LAN场景，任意乱序/其它STOP0/其它武器/新版原生样例不包含在内。
