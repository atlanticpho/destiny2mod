# 动作系统完善与小规模技能特效验证

日期：2026-09-15。项目：`E:\destiny2mod-template-1.21.10`。
实际运行目标为 **Minecraft 1.21.1 / NeoForge 21.1.233 / Java 21**。

已按要求先完成动作系统并通过整体编译和八组离线检查，再接入三个技能特效原型。
最终 `build`、枪械客户端/服务端资源一致性检查和 **14 组独立检查全部通过**。
当前交付包含可构建代码、JAR、检查记录与实际几何导出图。游戏内观感、多人联机和 Iris 光影组合尚未实机验收。

## 使用

构建产物：`build/libs/destiny2mod-1.0.0.jar`，52,388,416 字节。

动作系统随新代码生效；三个特效原型默认关闭。在客户端聊天框执行：

```text
/d2anim status
/d2anim sockets true
/d2vfx prototypes true
/d2vfx status
```

- `d2anim status`：当前动作 ID、时间、PlayerAnimator 和落地片段加载情况。
- `d2anim sockets true`：第三人称手、脚、肩、法杖两端的实际挂点，红/绿/蓝对应世界 X/Y/Z 轴。
- `d2vfx prototypes true`：下一次释放时启用雷霆一击、连锁闪电和法杖轻击原型。
- `d2vfx status`：原型状态、最近绘制帧实例与顶点数量。

关闭对比：`/d2vfx prototypes false`；关闭挂点：`/d2anim sockets false`。
这些是本地客户端命令，退出连接后开关恢复关闭。连锁路径需要服务端也安装新构建；原型通道只向已协商支持的客户端发送。

## 1. 动作系统

| 部分 | 本轮行为 |
| --- | --- |
| 基础步态 | 速度、冲刺、侧移、转向、腾空和落地响应按客户端 tick 平滑，渲染插值；有限胸部倾斜、肘膝弯曲与落地缓冲 |
| 分层保护 | 持枪、用物和挥手保护上肢；技能、超能、滑铲及恢复期优先；基础世界根节点、位置与缩放透传 |
| 播放定义 | 集中维护 45 个网络动作 ID 的片段、方向变体、镜像和手臂策略 |
| 共享时钟 | 皮肤与护甲关节共用片段实例、时间和混合权重；循环持续可见，保持动作停在末帧，取消共用三 tick 淡出 |
| 资源加载 | 自动发现动画资源，严格校验骨骼/通道/时间/有限数值；修复三 tick 的 `storm_jump_land` 被旧下限拒绝的问题 |
| 播放清理 | 重复与过期开始包、世界切换、死亡、缺片段和特殊动作取消均有明确处理 |
| 真实挂点 | 第三人称手脚肩跟随最终模型与关节；法杖两端来自实际网格边界；第一人称技能手掌在实际手臂绘制后捕获 |
| 连续性 | 挂点按实体实例、世界、视角和当前帧校验；隐身、断帧、异常位移、重载会断开拖尾历史 |

核对审计时保存的 SHA-256：**58 个动画 JSON + 11 个 Blockbench 工程共 69 个文件全部一致**。
本轮步态是当前 Minecraft 骨架上的程序化改进；D1 审计未发现可直接导入的原版动画或骨骼资产。
现有骨架的粒度仍是手臂/肘关节，未新增手指动画系统。

播放协议的实际限制：通用 `STOP` 多数使用零时间戳，唯一非零用法传停止事件时间；同 tick 事件无法只靠这个字段区分先后。
当前保持已有有序连接语义，专用 `STOP_SLIDE` 严格匹配原滑铲开始时间。

详细设计见 `GUARDIAN_ACTION_PLAYBACK.md`、`GUARDIAN_GAIT_SYSTEM_2026-09-15.md`。

## 2. 三个特效技术原型

| 技能 | 实现与验证 | 规模 |
| --- | --- | --- |
| 雷霆一击 | 用实际释放原点、完整视线方向与蓄力范围生成半角 45° 的球截锥波前；3–7 格范围，4 tick 内展开；检查网格顶点及三角形内部满足实际锥形规则 | 14 tick 寿命；默认 216 四边形，最多 272；预算不足时保留原载体 |
| 连锁闪电 | 服务端在现有结算循环采集命中中心与顺序；客户端生成端点固定、内部随种子和时间平滑变化的电弧；第三人称首段来自真实手掌 | 1–5 个命中点；路径包最多 160 字节；10 tick 寿命；实际每段 12 节、白芯和蓝色外层 |
| 法杖轻击 | A29/A46 使用最终武器矩阵的两端，生成两条连续拖尾；镜像挥击、动作更换、断帧、跳点和离开视野会清理历史 | 历史最多 12 点加当前端点；按 1/3 tick 采样，保留最多 4 tick |

原型每帧总预算：**8 个实例、8192 个新增顶点、0 次新增 FBO 拷贝**。
这是代码内上限，未测游戏 FPS；原有粒子和回退效果不计入这个新增预算。
旧载体只有在完整替代路径已实际提交时才隐藏，缺少真实挂点或路径数据时保留已有反馈。
连锁目标位置使用命中瞬间的快照。

### 第一人称对齐与遮挡边界

Minecraft 的世界和手臂使用不同投影。当前实现保存本帧世界矩阵，逐只手验证实际掌心，将世界目标转换到当前手部投影：

```text
手部空间终点 = inverse(手投影) × 世界投影 × 世界视图 × (目标 − 相机)
```

投影检查覆盖 FOV、视角、bob、近平面和非有限输入；绘制只使用同帧挂点。
第一人称首段要求相机和手掌到目标均在 12 格内且当前方块射线无遮挡。
后续目标之间的链段留在世界渲染阶段。

**手部渲染前，原版已经清空世界深度。** 当前射线检查是整段可见性约束，不能提供电弧每个像素与世界完全一致的遮挡。
场景中移动遮挡物、曲线旁的细柱、Iris 不同 pass 的合成需要实机检查；完整逐像素遮挡需另行验证世界深度采样方案。

### ShaderTest 的应用范围

本轮借鉴固定提交 `7307c74e9d87d44967e06888d34124da38b9c9be` 中的归一化半径、亮边分层与展开/衰减组织，独立实现 CPU 几何。
使用现有 Minecraft particle shader 着色。ShaderTest 的 fBm、全屏扭曲、后处理或 FBO 系统尚未移植；本次先验证动作挂点、几何、路径数据与渲染入口。
原项目与 D1 的来源审计见 `ANIMATION_AND_SKILL_VFX_AUDIT_2026-09-15.md`。

## 3. 检查记录

| 检查 | 结果 |
| --- | --- |
| Gradle `build writeGuardianCheckClasspath` | PASS；包含编译、JAR 与 `verifyGunDataParity` |
| GuardianActionPlaybackChecks | PASS；2983 项，58 片段、共享时间、取消与包顺序 |
| GuardianGaitChecks | PASS；21450 项，方向、起停、转角、起落、异常输入 |
| GuardianSocketChecks / GuardianProjectionChecks | PASS；24 / 26 项，矩阵、帧、世界、实体、相机与投影 |
| GuardianMovementChecks / HunterRuntimeChecks | PASS；滑铲、根节点保护、18 个手调猎人片段等；猎人检查 38115 项 |
| ThundercrashChecks / FistsChecks | PASS；既有冲刺、能量、输入与状态边界 |
| SnowstormChecks | PASS；31 个发射器、贴图集与表达式 |
| ArcAbilityChecks / ArcExpansionChecks | PASS；技能门控、冷却、雷霆范围与锥形判定 |
| SkillPrototypeGeometryChecks | PASS；1321186 次断言，采样生成顶点、缩放、寿命与确定性 |
| ChainLightningPathPacketChecks | PASS；391 项，实际 codec、不可变列表、长度界限及每个截断位置 |
| StaffTrailChecks | PASS；4276 项，30/60/144/240 FPS 的历史时长、连续性与清理 |
| 作者资产 SHA-256 对比 | PASS；69/69 文件一致 |

断言数量主要来自几何采样循环，不代表同等数量的独立实机场景。
Gradle 的 JUnit `test` 是 `NO-SOURCE`；上表 Java 检查由独立 runner 实际编译和运行。
日志与机器可读结果位于 `build/animation-system-checks/`，归档摘要位于 `research/2026-09-15/implementation-checks.json`。

当前 Windows 环境 Gradle 所用 JVM 需要较短的 TEMP 路径。可复跑：

```powershell
$animationTemp = Join-Path (Get-Location) 'build\java-temp'
New-Item -ItemType Directory -Path $animationTemp -Force | Out-Null
$env:TEMP = $animationTemp
$env:TMP = $animationTemp
.\gradlew.bat -g .gradle-user build writeGuardianCheckClasspath --no-daemon --console=plain
python tools/tests/run_animation_system_checks.py GuardianActionPlaybackChecks GuardianGaitChecks GuardianSocketChecks GuardianProjectionChecks GuardianMovementChecks HunterRuntimeChecks ThundercrashChecks FistsChecks SnowstormChecks ArcAbilityChecks ArcExpansionChecks SkillPrototypeGeometryChecks ChainLightningPathPacketChecks StaffTrailChecks
python tools/preview_skill_vfx_prototypes.py
```

构建仍有 NeoForge 弃用 API 提示；无编译错误。没有启动游戏或改写已安装客户端的 mods 目录。

## 4. 离线几何与实机验收项

![实际导出顶点的离线预览](images/skill-vfx-prototypes-geometry.png)

预览由 `SkillPrototypeGeometryChecks` 导出的生产几何生成，不包含游戏 shader、雾、真实光照或性能测量。
图中的链样例采用可配置的 8 tick 几何寿命，实际网络原型寿命为 10 tick；图内已标明 SAMPLE。
法杖拖尾依赖游戏内最终武器矩阵，本轮只对历史算法做离线检查，没有伪造其动作截图。

建议实机按以下顺序验收：

1. 开启挂点，检查走/跑/后退/侧移/转身、跳跃落地、持枪与技能切换，确认皮肤和盔甲一致。
2. 检查护盾、滑铲、猎人翻转、术士 hold→收招、三 tick 落地，以及切视角/死亡/跨世界后是否有残留。
3. 开启原型，比较雷霆未蓄力/满蓄力、向上/向下施放；边缘与方向应一致。
4. 连锁闪电测试单目标、普通/增幅多目标、无目标、障碍物、第一/第三人称；第一段必须从可用掌心起始。
5. 法杖左右轻击交替、打断、移动挥击、隐身/离开视野；拖尾应连续且不跨动作连成直线。
6. 原版渲染与实际使用的 Iris 光影包分别检查，记录帧率和透明物体遮挡后，再决定是否扩大到其他技能或加入局部 shader 材质。
