# 守护者技能特效：Pixel Composer → Snowstorm → NeoForge

本轮重制覆盖脉冲手雷、地震打击、火箭跳跃、屏障边缘和浩劫之拳。武器与护甲模型、已验收的滑铲持枪姿态、屏障主体的半透明深度渲染保持原方案。未启动 Minecraft；游戏内观感及光影兼容性由用户验收。

## 可编辑源文件

- `art/effects/pixel_composer/guardian_arc.pxc`：Pixel Composer 原生工程，114 个节点。八帧分叉电弧，256×128 图集，每帧64×64，四列两行。由 Pixel Composer 实际渲染并导出 `guardian_arc.png`；不是将其他工具生成的图直接塞进工程。
- `art/effects/snowstorm/*.particle.json`：**三十一个** Snowstorm 原生粒子工程。脉冲工程在 Snowstorm 中导入图集、调整为220粒子、将材质改为 Blend 后下载保存；其余工程使用同一格式制作不同轨迹和时序。新增的 `chain_flash`／`storm_bolt`／`storm_field` 由同一格式手写（无对应 .pxc 工程），只用现有图集。
- `art/effects/snowstorm/guardian_arc.png`：Snowstorm 编辑时加载的同一张图集。
- `art/effects/pixel_composer/rift_field.png`：**裂痕地面光域专用图集**，256×128、8 帧 64×64（4 列 2 行、行优先）。由 `tool/make_rift_field.ps1` **确定性生成并可随时重跑**（贴形在 alpha，RGB 近白偏蓝，颜色由粒子 tint 决定：治疗＝青白、强能＝紫白）。可用 Pixel Composer 工程替换，但**尺寸与帧序必须保持一致**。
- `art/effects/pixel_composer/storm_bolt.png`：**风暴手雷专用雷电图集**，同样 256×128、8 帧 64×64、行优先。
  由 `tools/make_storm_bolt.py`（PIL）**确定性生成、可随时重跑**：每帧一条近似竖直的锯齿主干 + 最多 1–2 条短叉，
  亮核 + 蓝色柔光；形状在 alpha、RGB 近白偏蓝。只用共用 `guardian_arc`（每帧都是多叉）会"分叉太多、像一堆圆圈"，
  所以单独做这一张。切图必须**行优先**（`base_UV=[0,0]`），否则 `SnowstormDefinition` 会抛
  `Use row-major flipbook step`。
- `art/effects/source_templates/`：Pixel Composer 节点模板；不依赖临时 build 目录。

| 工程 | 游戏用途 | 时序/形状 |
|---|---|---|
| `pulse_shell.particle.json` | 手雷六次周期爆炸 | 每秒一次，0.65秒扩张至半径3格的半球，再淡出 |
| `grenade_core.particle.json` | 飞行中的手雷及爆炸中心 | 紧贴核心的循环小电弧 |
| `shoulder_impact.particle.json` | 普通/超能肩撞命中 | 0.35秒向外放电 |
| `arc_body.particle.json` | 肩撞和超能全身包覆、超能启动蓄能 | 帧动画贴合实际护甲与皮肤关节表面 |
| `rocket_trail.particle.json` | 双脚推进和肩撞尾迹 | 0.18秒发射间隔，0.35秒寿命 |
| `barrier_edge.particle.json` | 全身/半身屏障边缘 | 沿边界循环，映射到现有弧面及中间低两侧高的轮廓 |
| `super_body_pulse.particle.json` | 超能身体周期放电 | 每1.2秒扩张一次球形电弧，纯视觉 |
| `flash_burst.particle.json` | 闪光手雷 | 球形闪爆与淡出 |
| `lightning_cone.particle.json` | 闪电手雷 | 沿附着表面法线向外放电 |
| `thunder_wave.particle.json` | 雷霆一击 | 前向锥体，按蓄力缩放范围 |
| `super_slam.particle.json` | 超能启动、触地爆发、余震 | 0.8秒扩张至半径5格 |
| `healing_rift.particle.json` / `empowering_rift.particle.json` | 术士治疗／强能裂痕的地面光域 | 贴地（`emitter_transform_xz`），0.6 秒一次、寿命 0.6 秒；贴图 `textures/particle/rift_field`，两者仅 tint 不同（青白／紫白）|
| `chain_flash.particle.json` | 连锁闪电命中处的白蓝冲击（**局部**，非全屏闪） | 18 片 1.1 格**分叉电弧**（`guardian_arc`）向外炸开，0.4 秒淡出 |
| `storm_bolt.particle.json` | 风暴手雷的**单道落雷** | 10 片 **0.5×2.4** 的 `storm_bolt` 精灵沿 0–5.2 格叠成竖直电弧柱（主干近似竖直、每帧 0–1 条短叉），每片 ±13° 随机旋转，0.2 秒淡出 |
| `storm_impact.particle.json` | 风暴手雷的**地面冲击光斑**（落雷前与落雷时） | 30 片白色细长电弧从落点**放射**（垂直方向压扁 0.6，贴地观感），0.35 秒淡出；落地时播一次长时长版本，每道落雷再各配一个 |

全身包覆的游戏附件会将图集贴到已经变换后的护甲四边形上，因此 Snowstorm 中的独立发射器预览不能显示玩家骨骼贴附。屏障边缘同样由游戏按实际屏障尺寸和曲面进行映射。

## 编辑及同步

1. 用 Pixel Composer 打开 `.pxc`。编辑电弧节点后，选中图集 Composite 预览，通过预览的保存当前帧导出 `art/effects/pixel_composer/guardian_arc.png`，保持256×128。
2. Snowstorm 的 File → Import 导入对应 `.particle.json`，在 Texture 标签加载 `guardian_arc.png`。材质使用 **Blend**。修改后 File → Download，并将下载文件放回 `art/effects/snowstorm/` 同名文件。
3. 执行 `python tools/build_snowstorm_effects.py`，将工程和纹理同步至运行时资源目录（含 `rift_field.png`）。默认保留现有工程；`--reset` 会重建默认工程，应先备份个人修改。
   - 只有 `rift_field.png` 与 `storm_bolt.png` 走另一条生成路径：
     改 `tool/make_rift_field.ps1` 后运行
     `powershell -ExecutionPolicy Bypass -File tool/make_rift_field.ps1`；
     改 `tools/make_storm_bolt.py` 后运行
     `python tools/make_storm_bolt.py`。
     两个脚本都同时写入 `art/effects/pixel_composer/`、`art/effects/snowstorm/` 与运行时 `textures/particle/`。
4. 构建 JAR。资源包也可覆盖 `assets/destiny2mod/guardian_effects/` 与对应纹理；客户端资源重载会重新读取。

运行时入口：`client/effects/SnowstormEffects.java`、`SnowstormDefinition.java`、`ParticleExpression.java`、`GuardianEffectEvents.java`。手雷及屏障已有渲染入口调用它们。所有世界特效继续在 AFTER_PARTICLES 阶段使用独立缓冲、粒子输出目标和 LEQUAL 深度测试，不作为 HUD 顶层覆盖。

## 支持的 Snowstorm 格式

这是本模组的有限粒子格式适配器，不是完整 Bedrock 粒子引擎。支持本批工程使用的 Instant 发射、循环寿命、Point 起点、Parametric 位置/旋转、Look at XYZ 广告牌、RGBA 表达式、按行排列的 Flipbook。

表达式支持四则运算、括号、粒子年龄/寿命、四个粒子随机变量以及 `math.sin/cos/sqrt/abs/floor/min/max/pow`；三角函数使用角度。其他行为（事件脚本、碰撞、实体绑定查询、自定义材质等）需要另外接入，不能直接假设导入后有效。粒子参数、尺寸、数量、纹理和表达式在加载时检查，失败写入日志。

模型关节动画仍用 `art/guardian_animations/*.bbmodel` 编辑。Snowstorm 工程可交给支持 Bedrock 粒子编辑的 Blockbench 插件使用，但它不是人物骨骼动画，不能当作人物动画 JSON 导入。

格式参考：[Minecraft 粒子组件文档](https://learn.microsoft.com/en-us/minecraft/creator/reference/content/particlesreference/particlecomponentlist?view=minecraft-bedrock-stable)。

## 本轮技能逻辑

- 屏障只有成功生成实体后消耗冷却；开始前或部署时被挡住都不消耗。
- 水中允许投掷手雷，投掷过程中入水也不会取消；肩撞的水中限制独立保留。
- 地震打击蓄势就绪且不在冷却时，短按 C 也释放肩撞；未就绪时短按仍是基础拳。
- 浩劫之拳期间普通伤害乘0.4，移动速度增加30%，跳跃力度属性增加0.2；结束时移除这两个临时加成。
- 左键为右肩肩撞，200ms（4游戏tick）触发间隔，不读取或修改 C 键技能冷却。C 键独立检查冷却，在超能中释放后冷却300tick（平时600tick）。
- 右键朝准星方向跃起砸下，目标及下一步水平推进限制在5格内；实际地形碰撞仍生效。未触地不产生砸地伤害。
- 超能快速肩撞使用单独12tick动作，取自已有右肩前顶姿态并压缩准备时间。修改前工程备份在 `art/guardian_animations/backups/super-shoulder-*`。

## 离线检查

`tools/tests/SnowstormChecks.java` 检查**三十一个**原生工程、半球半径、屏障边界、透明淡出、图集换行及表达式错误（用 `tools/tests/run_arc_checks.py` 或 `run_armor_checks.py` 跑）。`FistsChecks.java` 检查独立冷却、200ms边界、减伤与不同朝向的五格范围。其余既有动作导入/资源打包检查继续运行。没有进行游戏内验收。

本次扩展的选择指令、10秒未命中返还、滑铲蓄势窗口与动作工程见 [ARC_EXPANSION.md](ARC_EXPANSION.md)。
