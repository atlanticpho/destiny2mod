# 猎人运行时接入 · 2026-09-13

本轮接入主线最新 18 段猎人动作，完成 Java 动作控制、技能选择、服务端释放及对应视觉。实际目标是 NeoForge 1.21.1。开始前已阅读 `修改记录.md` 第四十一轮；视频、Blockbench 源及模型预览见 [HUNTER_VIDEO_REFERENCE_20260913.md](HUNTER_VIDEO_REFERENCE_20260913.md)。

没有启动 Minecraft，没有写入 bbmodel、guardian 动画 JSON、`GuardianMotionClips.java`、`tools/guardian_blockbench.py`、总修改记录或枪械渲染类。术士/泰坦动画源和动作时序未更改。主线更新的注册表与 Iris 手部兼容类只作为当前源文件一起编译。

## 已接入的片段与时序

所有时间以动作开始为 tick 0。`HunterActionRules` 是猎人服务端与客户端共用的时序约定。

| 片段 | Action | 长度 | 释放/回放规则 |
|---|---:|---:|---|
| `gambler_dodge_forward/back/left/right` | 23 | 各 24 | 赌徒；第 12 tick 检查近敌并恢复近战，隐藏枪械 |
| `marksman_dodge_forward/back/left/right` | 41 | 各 20 | 射手；第 10 tick 换弹，低身 180° 旋身，保留枪械 |
| `hunter_jump` | 34 | 14 | 每次空中跳播放一次，脚下电弧；不循环踩腿 |
| `hunter_blink` | 42 | 14 | 第 6 tick 瞬移；第三人称在 [6,11) 隐藏 |
| `hunter_blink_fp` | 42 的 FP 视图 | 14 | 直接采样源文件的 tick；1.5 峰值、5 起隐藏手，独立 26 tick 枪械恢复窗口 |
| `skip_throw` | 43 | 20 | 第 8 tick 生成服务端手雷 |
| `arc_staff_cast` | 27 | 30 | 第 13 tick 蓝色落点效果 |
| `arc_staff_idle` | 28 | 40 | 按片段自身长度循环 |
| `arc_staff_sweep` | 29 / 46 | 18 | 第 8 tick 命中；46 交换左右骨骼并镜像该片段 |
| `arc_staff_heavy` | 30 | 24 | 第 6 tick 命中，之后完成收招 |
| `arc_staff_guard` | 44 | 40 | 持续按住使用键时循环 |
| `arc_staff_air_slam` | 45 | 24 | 第 5 tick 后下冲；第 16 tick 起、动作结束前首次落地命中 |

新 action 常量统一放在 `GuardianActionPacket`。本轮用了 41–46，47–49 保留。18 段均已支持，不需要新增反向横扫资源。

## 动作与输入

- 闪身读取技能选择中的射手/赌徒，使用开始时身体朝向将世界移动向量转换为 local forward/strafe，选对应四方向片段。闪身期间固定初始身体朝向基准，既不把人物 yaw 转向位移，也不另外叠加 180°，旋身与翻滚由 BB 骨骼完成。
- 新猎人片段启用 `castArms`，BB 手臂覆盖枪械 pose。射手保留握枪，赌徒翻滚隐藏武器。
- 新猎人动作结束直接移除动画层；不进行旧的 3 tick Euler 淡出。连续 ±360° 末帧不会被插值回 0 而倒转。其他动作的结束策略保持原样。
- 基础高跳/控制跳允许一次空中跳；三段跳允许两次空中跳，加上普通地面起跳共三段。Blink 是猎人跳跃选项 index 3。超能待机/格挡允许空中跳，跳跃片段播放期间不会被待机循环立即覆盖。
- 神行沿用攻击/使用键：左键轻击且交替左右；右键持续格挡；同时按左右键为重击；空中攻击为下劈。服务端锁定完整 18/24 tick 动作，避免旧短冷却提前打断。
- 格挡仅防正面伤害，心跳间隔 5 tick、15 tick 未续报自动结束；右键释放即发停止。背后/环境伤害不走格挡减伤。
- 法杖绘制先应用实际右臂和肘部动作，再在腕部握点转棍；不在旧的世界静态位置独立旋转。

## Blink 与弹跳手雷

Blink 以惯性方向为主，低速时使用视线方向；第 6 tick 执行最长 6 格的服务端碰撞体扫掠，检查墙、低顶、世界边界、已加载区块及屏障。保留 yaw/pitch，清除摔落距离。起点/终点有电弧粒子和短残影：残影使用上一帧已摆姿势的皮肤/护甲表面快照，不额外渲染玩家实体。没有可用表面快照时仍播放粒子。移动不占用 `ARC_BUSY`，保留空中释放其他技能的支持。

弹跳手雷新增猎人选择 index 4。第 8 tick 抛出，撞击表面后分裂为 5 枚电弧子弹，按服务端位置跳跃、转向追踪可见敌人；检查方块、屏障、实体及敌友关系。每枚最多存在 60 tick、反弹 10 次，命中后消失并使用手雷属性伤害。每枚独立伤害避免被原版受伤无敌时间吞掉。轨迹与命中使用现有电弧效果资源。

`HunterActionTimeline` 负责单次释放与收招：延迟 tick 只释放一次，取消后不再抛雷/瞬移，过期不会迟到释放，时钟回退直接结束。技能状态按玩家实例和维度隔离，死亡/失效、离线和服务器停止清理；子弹也有寿命和区块边界。

6 格距离、32 tick Blink 间隔、子弹 4 点基础伤害、格挡减伤/能量消耗等是本 MOD 当前平衡参数，并非从视频测得的原作数值。

## 第一人称与 Iris review 收尾

`hunter_blink_fp`、`skip_throw` 都经 `HunterFirstPersonPose` 读取 `leftArm.position`、`leftArm.rotation`、`leftArm.joint_rotation`。相机提供固定左肩锚点，BB 提供位移和上臂/肘部旋转。两段按实际 tick 直接采样；新 Blink 源已经在 1.5 tick 伸手，删除了旧的运行时前段加速重映射。

Skip 第一人称已接 BB，只有片段/必要轨道缺失才回退旧 ARM 表。护手下臂应用 BB 肘部旋转，持有的手雷也经过相同肘部握点变换，第 8 tick 脱手。裸手使用原版整段网格：上臂姿势有效，但没有新增可弯曲裸手网格；肘弯在分段护手上表现。

Blink 的第三人称片段结束后，第一人称恢复计时仍持续到 26 tick。手在第 5 tick 起隐藏，24–26 tick 交回枪械恢复。第 6–17 tick 使用轻微 FOV 脉冲表示视觉扰动；**没有实现真正的屏幕折射 shader**。

Blink/投掷确认接管且 `event.setCanceled(true)` 后，调用现有 `IrisGunHandCompat.skipCurrentPass(ItemStack.EMPTY)`，只在 solid 手部阶段提交私有 BUFFERS。未在 `renderHand` 入口拦截，因此正常 Sunshot 透明手部晚阶段仍可进入原枪械管线。本轮没有修改该兼容类及其他枪械类。

## 代码清单

以下 21 个运行时 Java 文件，路径相对于 `src/main/java/com/atlanticpho/destiny2mod/`：

| 文件 | 本轮用途 |
|---|---|
| `network/GuardianActionPacket.java` | 新动作常量及预留范围 |
| `ability/HunterActionRules.java`（新） | 时长、方向、结束和循环规则 |
| `ability/HunterActionTimeline.java`（新） | 单次释放和取消生命周期 |
| `ability/HunterSkills.java`（新） | Blink 与 Skip 服务端模拟 |
| `ability/ArcClassAbilities.java` | 闪身、空中跳、神行状态与命中 |
| `ability/ArcAbilities.java` | Skip 投掷入口 |
| `ability/ArcLoadout.java` | Skip 类型及猎人选择范围 |
| `ability/GuardianSkillSelection.java` | 猎人新增跳跃/手雷选项验证 |
| `client/GuardianActionClient.java` | 片段分派、隐藏、相机及结束 |
| `client/HunterVisuals.java`（新） | 残影、足底/弹跳粒子、FP 视觉计时 |
| `client/ArcClassVisuals.java` | 猎人效果包入口 |
| `client/AbilityClient.java` | 神行操作说明 |
| `client/SuperClient.java` | 左右攻击/格挡输入与续报 |
| `client/gui/GuardianSkillScreen.java` | Blink/Skip 选择及说明 |
| `client/animation/HunterFirstPersonPose.java`（新） | 可离线验证的 FP BB 采样/投影 |
| `client/render/armor/ArcFirstPersonRenderer.java` | FP Blink/Skip 与 Iris 阶段过滤 |
| `client/render/armor/ArmorFirstPersonRenderer.java` | FP 护手肘部变换 |
| `client/render/armor/ArcBodyAura.java` | 捕获实际动作表面供残影使用 |
| `client/render/armor/ArmorPlayerLayer.java` | 法杖随手腕/肘部及格挡转棍 |
| `compat/playeranimator/GuardianAnimationBridge.java` | 立即结束接口 |
| `compat/playeranimator/animation/GuardianLocomotionAnimation.java` | castArms、镜像、循环、无回卷卸载 |

新增离线测试：`tools/tests/HunterRuntimeChecks.java`。本文件为独立交付记录。

## 验证与结果

**独立 JDK 21 javac 编译通过**，使用项目本地已有依赖，输出隔离于 `build/hunter-runtime/classes`。清单为 `build/hunter-runtime/javac.args`，包括上述 21 文件，以及只读的当前 `GuardianMotionClips.java`、`ArcAbilityRules.java`、`IrisGunHandCompat.java`；没有拿旧注册表 class 代替主线源文件。编译只有已有 API 弃用提示。

`HunterRuntimeChecks` 最终通过 **38115 项断言**（大部分为轨道密集采样点，不代表同等数量独立场景）：

- 加载本地最新 18 个 JSON，使用真实 `GuardianMotionClips.parse/sample`；时长逐一对应共享服务端常量，所有轨道以 0.25 tick 间隔检查有限采样值。
- 5 个朝向 × 四方向 × 两类闪身的 local 选段、位移包络、空中跳次数、Blink 隐藏/恢复窗口、格挡超时、攻击释放点。
- 单次释放、取消、延迟、过期和时钟回退生命周期。
- 实际 `ModifierLayer` 装入 +360°、-360° 末姿态，再执行运行时相同的 `finishLayer`；后续 4 tick 不再采样旧动画、输出回到底层姿态、层不活跃，没有 3 tick 反向淡出。
- 最新 FP Blink 第 1.5 tick 与 Skip 第 8 tick 上臂/肘部采样、相机肩锚映射；模拟修改 BB 位移轨道可改变 FP 结果；缺片段能回退。

同轮此前运行的 6 组既有回归全部通过：`ArcAbilityChecks`、`ArcExpansionChecks`、`ArcMobilityChecks`、`FistsChecks`、`GuardianMovementChecks`、`ThundercrashChecks`。最后仅重跑本次变动对应的猎人验证，没有扩张回归范围。结果记录：`build/hunter-runtime/results.json`。

可重复的独立编译命令（项目根目录 PowerShell）：

```powershell
& 'C:\Program Files\Eclipse Adoptium\jdk-21.0.12.8-hotspot\bin\javac.exe' '@build/hunter-runtime/javac.args'
& 'C:\Program Files\Eclipse Adoptium\jdk-21.0.12.8-hotspot\bin\java.exe' '@build/hunter-runtime/final-tests.args'
```

完整 Gradle 被本机 `Unable to establish loopback connection` 阻断；主线确认后没有继续重试。以上是离线编译、数据采样和状态规则验证，**未运行游戏、未验收 Photon/Iris 实际画面，未部署 JAR**。

## 主线整合注意

- 主线已补齐 `textures/gui/inspect/icons/ability/blink.png`：Bungie 官方猎人电弧 Blink（95544329），保持原生 96×96 像素；来源与哈希写入 `arc-class-icon-sources.json`。`skip_grenade.png` 沿用已有官方资源。
- Shader 屏幕折射、无护手裸臂的肘部网格弯曲、实际 FP 构图和 Photon 双阶段画面需要后续对应资源/实机验证；本轮只确认 Java 分支与离线数学采样。
- 大高度空中下劈若 24 tick 内仍未落地，不会提前在空中释放地面伤害；当前动作按约定长度结束。
- 保持新 18 段资源为最终导入结果，避免旧猎人/术士共用 BB 导出覆盖同名猎人片段。
