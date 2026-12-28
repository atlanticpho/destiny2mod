# 待修复清单（PENDING FIXES）

> 记录**已定位但暂不修**的问题：现象、根因、已验证的正确方向、已否决的方向、涉及文件与复现方式。
> 仓库根的 `修改记录.md` 只记"已做的改动"，未做的挂在这里。

---

## 1. 枪身发光通道在光影下的表现（2026-09-12 记录）

**2026-09-13 更新：**用户已重新要求调查。已修复第一人称枪械/配件写进世界缓冲，以及 Sunshot 没有进入 Iris 透明手持阶段两处代码问题，详见 [实际管线排查](SUNSHOT_PHOTON_HAND_PIPELINE_2026-09-13.md)。下面的早期“全局 blend=off”解释不完整：Photon 的 `gbuffers_hand_water.colortex13` 有独立混合配置。不要据早期概括否定透明手持阶段。

`eyes` 开火/冷却叠加仍未解决：Iris 选择 eyes shader 时不区分手部阶段，且本实例 Photon 的 1.21.1 路径没有独立实体发光绘制。代码级缓冲与透明阶段修复已通过离线检查，**尚未实机确认**。后续可评估表面热辉光使用材质发光、软光使用独立合成；单独延后 eyes、换 cutout 或全局关闭发光均不能算完成修复。

**现象**

- **其它光影包**（Complementary 等）：发光特效**被枪身整块遮挡**，空间关系不对（用户说明不是新问题）。
- **Photon**：常态（idle）曾经是整块黑板；现在 idle 已在数据层去掉发光通道（`"idle": {}`），
  但**开火 / 冷却等中间态仍会被画成暗色 / 黑色**。

**根因（两个，都在绘制阶段 / 管线层面，与贴图内容无关）**

1. **被实体通道遮挡**：本通道写在**实体渲染阶段**，而 Iris 光影包对实体做**延迟光照 / 半透明分阶段合成**，
   实体阶段写入的颜色随后被光照结果覆盖 → 特效被枪身整块盖住。
2. **Photon 变黑**：Photon 在 `shaders/shaders.properties` 里无条件关掉了约 20 个 gbuffers 程序的混合
   （`blend.gbuffers_entities = off`、`hand / particles / textured / spidereyes / basic / block / line /
   terrain / skytextured / weather / water / shadow` 等），并在 `#if MC_VERSION < 12111`
   （1.21.1 = 12101 命中）时禁用 `gbuffers_{entities,block,particles}_translucent`。
   叠加混合失效后片元被**原样写入**，而原版 `assets/minecraft/shaders/core/rendertype_eyes.fsh`
   **没有 alpha 剔除**（只做 `texture * vertexColor`）→ 贴图里"不透明黑"的底被画成黑块。
   开火 / 冷却帧在 UV 采样区域是**明亮火焰图案**，所以那些状态看起来正常（"正常窗口"的来源）。

**已验证的正确方向**

把这类半透明绘制搬到**光照之后的半透明阶段**，项目里屏障就是这么修好的：

```
RenderLevelStageEvent.Stage.AFTER_PARTICLES
+ 私有 MultiBufferSource.immediate(new ByteBufferBuilder(262144))   // 世界 bufferSource 会被 Iris 忽略 endBatch
+ 当帧 endBatch()                                                     // 在世界投影/深度仍有效时刷出
+ 手写顶点（PARTICLE 顶点格式只写 Position/Color/UV/Light）
```

参考实现：`client/render/BarricadeRenderer.lateSurface`、`client/render/BarricadeRenderTypes.PARTICLE`；
另见 `PulseGrenadeRenderer`（`PARTICLES_TARGET` 与 `MAIN_TARGET` 两种输出目标）。

**难点**：枪身发光贴着**手部骨骼**，需要在该阶段重放 —— 即在绘制时捕获顶点与矩阵，
再以"相机相对"空间重放（屏障是按实体世界坐标现算的，枪这个要在手部渲染时抓取）。

**已否决的方向（不要再试）**

| 方向 | 否决原因 |
|---|---|
| alpha 裁剪（`entityCutout`） | 失去叠加发光的柔和边缘与亮度，观感太差 |
| 粒子程序材质（`PARTICLE` + `getParticleShader`）用在手部/实体阶段 | 丢相机空间与深度：火光固定方向、压在所有物体最上层 |
| 换程序（信标光束等） | Photon 下只能拿到普通 alpha 混合 → 半透明块 + 遮挡错 |
| 光影包内容判定（读 `iris.properties` + 包内 `shaders.properties`） | 关光影/切包时误命中，导致其它情形也"更透明" |
| 全局"不画发光" | 会丢掉**关光影**时有效的开火/冷却发光（实测平均贡献 35/255） |

**涉及文件**：`client/render/MeshRenderTypes.java`、`client/bedrock/tacz/BedrockPolyMesh.java`、
`client/bedrock/BedrockModel.java`、`client/bedrock/functional/MuzzleFlashRender.java`、
`assets/destiny2_gunpack/textures/gun/uv/sunshot.surface.json`。

**当前状态**：通道**照常绘制**（用户决定保留），本问题仅登记、暂不修。

---

## 2. Riskrunner 的 idle 发光帧（同类隐患，未处理）

`assets/destiny2mod/class_weapons/riskrunner_color.surface.json` 仍引用 `riskrunner_idle.png`
（实测 maxRGB=45、平均贡献 0.57/255 ≈ 0.2%、8.7% 为"不透明黑"）→ Photon 下同样会被画成暗色块。
处理方式与 Sunshot 相同：删掉该 `emission`（叠加模式下贡献可忽略）。

---

## 3. 素材 / 参考（待办）

**Arc 术士（电术士 / Stormcaller「唤雷」）录像参考**

- 文件：`C:\Users\Administrator\Videos\Captures\Destiny 2 2026-09-12 22-48-03.mp4`
  （363 MB，2026-09-12 22:48–22:50 录制；**2:52.85 / 2560×1440 / 28.35 fps**；原视频不复制进资源包）
- 观测：arc_storm 风暴手雷=地面蓝色雷暴区;arc_rift 治愈裂痕=第三人称白柱;arc_chain 连锁闪电=第一人称抬手+白闪+电弧;arc_chaos 混沌之触=第三人称蓝雷+双手光束;抽帧 可用（`~/.codebuddy/tools/ffmpeg/ffmpeg.exe`，技能自带）。
  已抽全片采样图 9 张：`art/motion_reference/arc_warlock_00-00-02.jpg` … `arc_warlock_00-02-40.jpg`
  （每 20 秒一张，1280 宽）。
- 用途：Arc 术士**技能文案/图标/绑定/冷却数值**与**第一/第三人称动作、技能特效**的参考
- 已识别的段落（初筛）：

| 时间 | 内容 |
|---|---|
| 0:25–0:30 | **风暴手雷**演示（Storm Grenade） |
| 0:36–0:38 | **治愈裂痕**释放演示（Healing Rift） |
| 1:09–1:10 | **连锁闪电**演示（Chain Lightning，电弧近战） |
| 2:29–2:45 | **混沌之触**演示（Chaos Reach / 超能；名称见 `ARC_WARLOCK_ABILITY_REFERENCE.md` §8） |
| 0:00–约 0:20 | **技能界面**：分支职业「唤雷」；技能行与星相；属性 力量 68 / 恢复 35 / 纪律 22；选中「连锁闪电」（电弧近战）——描述"可震颤目标并向附近目标施放连锁闪电；增幅状态下多放出一串"，**绑定：按下**，**基础冷却 2:12**；增幅/震颤 说明文案 |
| 约 1:00 | **第一人称**持枪战斗（HAKKE 自动步枪；Warlock 蓝色手套）；HUD 显示**增幅计时 0:14** |
| 约 2:00 | 第一人称战斗 + 敌方爆炸特效；提示 **"生成了 1 个能量球"**（对应本模组的 Orb of Power）；增益 **肾上腺成瘾 x3** |
| 2:40 | 片尾 |

**已完成（2026-09-12 二十轮）**：按 `docs/VIDEO_REFERENCE_MOTION_2026-09-10.md` 的既有流程，
对四个技能施放区间抽了人物裁切图并写成动作时间轴，全部记录在
[`docs/ARC_WARLOCK_ABILITY_REFERENCE.md`](ARC_WARLOCK_ABILITY_REFERENCE.md)：
- 逐区间素材：`arc_storm.jpg`（4 fps）、`arc_rift.jpg` / `rift_frames.jpg`（14 / 28.35 fps 裁切）、
  `arc_chain.jpg` + `arc_chain_zoom.jpg`（逐帧 + 手部放大）、`chaos_1_start` … `chaos_4_end.jpg`（四段）。
- 文档同时给出**与现有实现（`ArcClassAbilities` / `ArcClassVisuals`）的逐技能对照**，
  标出现有裂痕缺白闪／白柱、超能为近战连锁、近战为球形闪电等与录像不一致处。

**下一步（实现排期时）**：按该文档 §6「实现清单」新增/修正技能，
先做与录像差异最大、现有实现复用度最高的项（裂痕第三人称抬手 + 白柱）。

**2026-09-13 进度**：
- 裂痕动作（侧身抬手 + 悬浮屈膝 → 双腿伸直 + 左手右上→左下）已重做完成，地面光域改用专用贴图
  `textures/particle/rift_field`；裂痕仍缺**白色光柱**。
- 技能页的**名称与图标**已按官方 Manifest 全部核对并补齐（见该文档 §8）。
- **连锁闪电**（动作 40，16 tick，4.5 格 + 12 伤害 + 连锁 6×3／增幅 4）与**风暴手雷**
  （手雷第 4 项，落地 3 秒雷暴区、每 10 tick 落雷）已实现并放上技能页（三十轮）。
- 仍未实现：**混沌之触**（Chaos Reach，只有官方图标 `chaos_reach.png`，未进入技能页）。

---

## 4. 屏障两张图标的来源记录与文件不一致（既有问题，2026-09-13 发现）

**现象**：`tools/tests/check_official_icons.py` 报 `AssertionError: ability/towering_barricade`
（`ability/rally_barricade` 同）。

**根因**：`docs/lightgg-icon-sources.json` 里这两条记录的 `sha256` 与运行时
`textures/gui/inspect/icons/ability/{towering,rally}_barricade.png` 不符——
两张图在 2026-09-11 23:27 被替换过（半身屏障变体那一轮），记录没同步。
其它 50 条记录全部校验通过；`build/bungie-items.json` 里的名称与下载地址都对得上，只有文件哈希对不上。

**处理方向**（二选一，未做）：把记录更新为当前文件的 `sha256`，或按记录重新下载官方弧光屏障图标覆盖运行时文件。
本轮（二十九轮）没有改这两张图，也没有改这份记录，**保持原状只登记**。
