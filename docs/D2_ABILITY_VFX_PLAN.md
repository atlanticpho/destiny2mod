# 技能动画/特效"像命运 2 ≥90%"的落地方案

参考对象：
- `E:\A2\destiny2-mod-1.0.0`（Fabric / Kotlin，`fabric.mod.json` 里写的是 **MC 1.21.1**，不是 1.20.1；依赖 GeckoLib + playeranimator + LDLib2）
- https://github.com/seliaYYDS/ShaderTest（Forge / Java 17，包名 `celia.shadertest`，MIT）
- 本仓库 `destiny2mod`（NeoForge 1.21.1，Java + playeranimator）

---

## 0. 一句话结论

两家参考**都不是靠第三方渲染库**，而是用**原版 core shader**（`assets/<ns>/shaders/core/*.json + .vsh/.fsh`）自己做体积物和屏幕后处理；
我们仓库已经有同样的地基（`client/render/MeshShaders.java`、`MeshRenderTypes.java`、`effects/VolumetricEffects.java`、`SkillVfxPrototypes.java`）。
**缺的不是技术能力，而是"分层结构 + 数据驱动的技能定义"**：把每个技能拆成 动作 / 形体 / 屏幕 / 光照 / 相机 / 音效 六层，各层用统一接口，技能本身只写数据。

---

## 1. "90% 相似"怎么判定（可验收，不靠感觉）

| 维度 | 权重 | 判定方法 |
|---|---|---|
| 节奏（前摇/释放/持续/收招的 tick 长度） | 25% | 与参考视频逐帧对齐：把释放瞬间定为 t=0，比较各阶段时长误差 ≤2 tick |
| 形体与颜色（球的体积感、环的扩散、柱的高度、主色/高光） | 25% | 同一机位截图，取主色直方图 + 轮廓面积偏差 ≤15% |
| 屏幕效果（辉光/扭曲/暗角/闪光） | 20% | 释放帧的屏幕空间差分图（有无后处理各截一张，差值应集中在中心 1/3 屏） |
| 相机与手感（拉近、震动、短促顿帧） | 15% | 记录相机 roll/pitch 曲线与顿帧 tick 数 |
| 音效分层（起手/释放/持续尾音） | 15% | 音频包络与参考对比，三层缺一即扣分 |

> 先把上面这套写成检查表（每技能一行），再动代码；"像不像"就能被量化，也能防止反复返工。

---

## 2. 两个参考各给了什么

### 2.1 `ShaderTest`（Forge，特效原型集）

目录结构就是一套可复用的"特效管线模板"：

```
shaders/core/  black_hole.{json,vsh,fsh}   爆炸魔法阵 explosion_magic_circle.* + explosion_magic_post.*（屏幕后处理）
               sky_beam.* / sky_ring.*     天空光柱 / 圆环
               sky_strike_post.*           天击的屏幕后处理
client/        *ShaderRegistry.java   注册 ShaderInstance
               *RenderType.java       自定义 RenderType（混合/深度/写入）
               *WorldRenderer.java    世界空间绘制（球形/柱形网格 + 自定义 uniform）
               *PostRenderer.java     全屏四边形后处理
entity/item/network/                  触发物 + C2S 包（同步半径/开火）
```

要点：**世界空间特效**与**屏幕后处理**分成两套 registry/renderer；触发通过物品/实体 + 网络包，不碰实体渲染主流程。

### 2.2 `destiny2-mod`（Fabric，命运 2 技能实装）

按"技能 = 若干 shader 组件"组织，每个组件一个 fsh：

| 技能 | shader 组件 |
|---|---|
| 治愈裂痕 | `healing_rift_ground` / `_vortex` / `_screen` |
| 束缚手雷 | `snare_bomb_cloud` / `_ring` |
| 日光手雷 | `solar_grenade_arc` / `_orb` / `_shell` |
| 虚空漩涡 | `void_vortex_mote` / `_ring` / `_sphere` |
| 光耀之井 | `well_radiance_ground` / `_orb` / `_edge_mist` / `_screen` |

`well_radiance_orb.fsh` 的做法值得直接抄：

```glsl
// 解析球求交 -> 视线穿过球体的厚度(depth) -> 厚度/边缘/暗角决定透明度
if (!intersectSphere(rayOrigin, rayDirection, nearT, farT)) discard;
float thickness = farT - nearT;
// 3D FBM 噪声在球面上流动 -> 丝缕感
flowPosition.y += Time * 0.72;  flowPosition.xz += vec2(Time * 0.18, -Time * 0.13);
// 呼吸：uniform Pulse
float breath = Pulse * (0.92 + 0.08 * sin(Time * 3.1));
```

配套 `well_radiance_orb.json` 声明属性 `[Position, Color]` 与 uniform：`ModelViewMat / ProjMat / ColorModulator / CameraPos / Time / Pulse`。
—— 也就是说：**几何只是"触发范围"，体积感全部在 fragment shader 里算**（球体做 raymarch、地面环做极坐标噪声、屏幕层做全屏四边形）。

### 2.3 我们已有的地基（别重造）

| 文件 | 能力 | 缺口 |
|---|---|---|
| `client/render/MeshShaders.java` | 自定义 `destiny_mesh` PBR shader 注册 + **Iris 启用检测**（`isIrisShaderPackInUse`） | 只有 PBR 一种 shader；没有"特效"类 shader 组 |
| `client/render/MeshRenderTypes.java` | 自定义 RenderType | 需要为体积物补 blend/深度写入配置（不写深度、按距离排序） |
| `client/effects/VolumetricEffects.java`、`SkillVfxPrototypes.java`、`SnowstormEffects.java` | 已有的体积/技能特效雏形 | 没有统一的"技能定义 → 时间轴 → 各层事件"驱动 |
| playeranimator rig + `guardian_animations/*.json` | 骨骼动画（1/20 秒精度、可 loop/hold） | 缺"事件点"（在某个 tick 触发特效/音效/相机）|
| `client/render/armor/ArcFirstPersonRenderer.java` | 第一人称手臂（帧表 + 片段驱动） | 需要同样的事件点驱动（例如第三帧出球） |

---

## 3. 差距清单（现在 vs 命运 2）

1. **节奏结构**：我们是"一段 clip 播完"，D2 是"前摇 → 释放帧 → 持续（可循环）→ 收招"，且**释放帧要精确到 1 tick**。
2. **形体语言**：D2 每个技能有明确的三件套：**落地物（球/柱/井）+ 扩散环 + 地面贴花**；我们现在多半只有粒子。
3. **屏幕反馈**：没有释放闪光/暗角/屏幕扭曲（`*_post` 那类）。
4. **光照**：自发光物体会被 Iris 覆盖（我们已有检测，但没利用它做回退）。
5. **音效分层**：起手嗡鸣 / 释放爆音 / 持续尾音没有分开绑定时间轴。
6. **相机**：缺"释放瞬间拉近 + 短促顿帧 + 轻微 roll"。
7. **数据驱动**：新技能要写代码；D2 侧是数据（每技能一份定义）。

---

## 4. 目标架构（六层，全部围绕"一份技能定义"）

```jsonc
// assets/destiny2mod/abilities/<skill>.json   —— 策划面，只写数据
{
  "timeline_ticks": 40,
  "phases": { "windup": 8, "release": 1, "sustain": 24, "recover": 7 },
  "animation": { "clip": "storm_cast", "hold_after": 0 },
  "volumes": [                                   // 世界空间体积物
    { "shader": "d2_orb",     "at": "release", "radius": 1.4, "color": "#ff7a2a", "life": 24 },
    { "shader": "d2_ground_ring", "at": "release", "radius": 5, "grow_tps": 4, "life": 30 }
  ],
  "screen": [ { "shader": "d2_blast_post", "at": "release", "strength": 0.8, "life": 6 } ],
  "camera": [ { "at": "release", "kick_pitch": -3, "roll": 2, "hitstop_ticks": 2 } ],
  "sound": [ { "at": "windup", "id": "d2.arc.charge" },
             { "at": "release", "id": "d2.arc.blast" },
             { "at": "sustain", "id": "d2.arc.loop", "loop": true } ]
}
```

| 层 | 实现位置 | 说明 |
|---|---|---|
| **L1 动作** | 现有 rig/clip 管线 | 补 `phases` 时间戳；release 帧与动画的关键帧对齐（本仓库已有 `ArcAbilityRules` 里的 tick 常量，直接复用） |
| **L2 形体** | `shaders/core/d2_orb|d2_ground_ring|d2_pillar|d2_wall|d2_rift` + `MeshRenderTypes` | 抄 `well_radiance_orb` 的"解析球 + FBM 流动 + 厚度/边缘"；地面环用极坐标噪声 + 扩散半径 uniform |
| **L3 屏幕** | `shaders/core/d2_*_post`（全屏四边形，参考 `explosion_magic_post`）+ `ClientTickEvent` 驱动 | 扭曲用屏幕 UV 偏移，辉光用亮部提取 + 模糊 |
| **L4 光照** | 体积物自身 emissive + 邻近方块/实体染色；Iris 开启时回退（`MeshShaders.isIrisShaderPackInUse()`） | 不做真实动态光也能拿到 90% 观感 |
| **L5 相机** | `ViewportEvent.ComputeCameraAngles`（项目里已在用：`GuardianActionClient.thrustCamera`） | 复用现有事件，按定义注入 kick/roll/hitstop |
| **L6 音效** | 现有 `playSound` 分层 + `SoundSource.PLAYERS` | 三层绑定时间轴；持续音用循环实例并在收招时淡出 |

---

## 5. 里程碑（每步都能进游戏验收）

| 里程碑 | 内容 | 验收 |
|---|---|---|
| **M1** | 打通一条端到端：选**虚空漩涡**或**治愈裂痕**（两个参考里都有现成 fsh 可对照），实现 L2+L3 两层 + 释放帧顿帧 | 按第 1 节表格打分 ≥85%；`run_arc_checks` 全绿 |
| **M2** | 抽成通用件：`d2_orb` / `d2_ground_ring` / `d2_pillar` 三个 shader + `AbilityVolume` 渲染器 | 三个不同技能复用同一 shader，只改 uniform |
| **M3** | 接上 L1 时间轴事件点（释放帧精确到 tick）、L5 相机、L6 音效 | 阶段时长误差 ≤2 tick；相机/音效三层齐全 |
| **M4** | 全部技能改数据驱动（`assets/destiny2mod/abilities/*.json`），补 M1 打分表 | 新技能只加 JSON，不改 Java |

---

## 6. 已知的坑（提前规避）

1. **1.21.1 的 `ShaderInstance` 程序默认从 `minecraft` 命名空间取 `vsh/fsh`**（本仓库 `MeshShaders` 注释里已记录）→ 自定义 shader 要么放 `assets/minecraft/shaders/core/`，要么显式传 namespace；json 与 vsh/fsh 必须同域。
2. **透明排序**：体积物必须 `writeDepth=false` + 由远到近排序，否则和水的排序会闪；地面贴花用 `polygonOffset`。
3. **Iris/光影**：core shader 会被光影包重写 → 保留现有 `isIrisShaderPackInUse()` 回退（关掉体积物，只留粒子），避免"开了光影技能就没了"。
4. **性能**：raymarch 只允许在**网格包围体**内跑（像 `well_radiance_orb` 那样 `discard` 掉球外像素），单帧采样数写死上限（`for(i<4)`），不要把 FBM 放到全屏后处理里。
5. **顿帧**：`hitstop` 只冻结渲染插值或短 tick，不要真停服务器 tick（多人会不同步）。
6. **多人同步**：特效由服务端广播"技能 id + 起始 tick + 位置"，客户端本地用 `Time`/`Pulse` 推进；不要每个 tick 发包。
7. **Blend 模式**：加色（`glow`）用于能量、普通 alpha 用于烟尘；同一技能混用时要分两次 draw call。

---

## 7. 参考索引

| 用途 | 路径 |
|---|---|
| 世界空间体积物示例（解析球 + FBM + 厚度） | `E:\A2\destiny2-mod-1.0.0\assets\destiny2-mod\shaders\core\well_radiance_orb.{fsh,json}` |
| 地面/屏幕/云/环等其它组件（共 15 个 fsh） | `E:\A2\destiny2-mod-1.0.0\assets\destiny2-mod\shaders\core\` |
| 世界特效 + 屏幕后处理的工程结构 | `ShaderTest: src/main/java/celia/shadertest/client/*`、`assets/shadertest/shaders/core/*` |
| 我们的 shader 注册与 Iris 检测 | `src/main/java/com/atlanticpho/destiny2mod/client/render/MeshShaders.java` |
| 我们的 RenderType / 体积特效 | `client/render/MeshRenderTypes.java`、`client/effects/VolumetricEffects.java` |
| 相机注入的现成例子 | `client/GuardianActionClient.thrustCamera`（`ViewportEvent.ComputeCameraAngles`） |
| 技能 tick 常量（释放帧对齐用） | `ability/ArcAbilityRules.java`、`ability/ArcClassAbilities.java` |
