# 护甲 labPBR 生成 + 网格发光通道光影兼容（2026-09-12 第四轮）

产物：`build/libs/destiny2mod-1.0.0.jar`（已部署测试实例）。

## A. 护甲 labPBR `_s`

### 现状
护甲渲染链路：`ArmorPlayerLayer` / `ArmorFirstPersonRenderer` → 只用 `RenderType.entityCutoutNoCull(art.texture())`。
贴图目录 `assets/destiny2mod/textures/armor/` 只有 11 张基础贴图（`techsec` / `brave_titan` / `wise_warlock` / `daring_hunter` / `actium_war_rig` × `male|female`，加 `arc_staff.png`），**没有任何 `_n`/`_s`**。
→ 光影（Iris/Photon）下护甲只能拿到统一体素光照，金属与布料没有区别，观感是哑光塑料。

### 做法
新增 `tool/make_armor_pbr.ps1`，读取每张护甲贴图，逐像素生成同目录 `<base>_s.png`（labPBR 规范，Iris 按 `<base>_s.png` 自动加载）。

通道：`R = 感知平滑度(255-粗糙度)`、`G = F0（230 表示金属，用 albedo 当 F0）`、`B = 孔隙率`、`A = 自发光（255=不发光）`。

这些贴图是**体素调色板条带**（每种材质一列），不是照片表面，所以金属度由亮度推导并做两处修正：

```
m = clamp((lum - 0.42) / 0.38)                     // 亮度驱动
if (皮革: r>g>b && r-b>45 && 非金色)  m *= 0.40     // 暖色中间调拉回介电
if (金色: r>=150 && b<=0.45r && g>=0.70r) m = max(m, 0.90)   // 金/黄铜强制金属
if (max<=12) m = 0                                  // 极暗=布/黑
R = clamp(60 + 155m + 25(lum-0.5), 25, 240)
G = m>=0.5 ? 230 : clamp(12+28m, 8, 40)
B = 0
A = 255  (arc_staff: A = 255 - 170*clamp((lum-0.55)/0.45)，亮核心发光)
```

生成结果（金属 / 介电像素占比）：

| 贴图 | 金属 | 介电 |
|---|---|---|
| arc_staff | 12288 | 4096 |
| daring_hunter (男/女) | 9992 | 6392 |
| wise_warlock (男/女) | 6402 | 9982 |
| brave_titan (男/女) | 4354 | 12030 |
| actium_war_rig (男/女) | 4160 | 12224 |
| techsec (男/女) | 2818 | 13566 |

**未生成 `_n`**：护甲是 128×128 体素调色板条带，没有可用高度信息，程序化法线只会产生噪点；`_s`（金属 + 粗糙）已提供观感上的主要差异。若以后需要法线，建议在 Blockbench/Blender 里按几何导出。

### 复现
```
powershell -ExecutionPolicy Bypass -File tool/make_armor_pbr.ps1
```

## C. 网格发光通道光影兼容

### 现状
网格（poly_mesh）发光通道原本自建：

```java
RenderType.create("destiny2mod_mesh_emission", NEW_ENTITY, Mode.TRIANGLES, 256, false, false,
    ... RENDERTYPE_EYES_SHADER + ADDITIVE_TRANSPARENCY + NO_CULL + COLOR_WRITE ...)
```

光影包按**已知 RenderType** 映射 `gbuffers_*` 程序；自定义名字有落到兜底分支的风险（同仓库 `docs/BARRICADE_PHOTON_COMPAT.md` 已记录 Photon 对 `gbuffers_entities_translucent` 的处理差异）。

### 做法
1. `MeshRenderTypes` 新增 `emissive(texture)` → 直接返回原版 `RenderType.eyes(texture)`。
   原版 `eyes` 与自建版本**参数等价**（同为 EYES shader + 叠加混合 + 只写颜色 + 不用光照贴图），差别只有：顶点组装为 QUADS、且是光影包认识的原版名字。
2. `BedrockPolyMesh` 新增 `emitGlow(...)`：每个三角形补写一次第 3 个顶点凑成退化四边形后写入 QUADS 批次（与 VBO 路径 `paddedIndices` 同思路）。基础色通道与枪口/准星发光两个调用点都改用它。
3. `BedrockModel.render` 的 `endBatch` 改用新的 `emissive(...)`。
4. 两份 `sunshot*.surface.json`：`"translucent": true → false`。
   - 基岩枪身整体会走 `entityTranslucent`，而 Photon 在 `MC_VERSION < 12111`（1.21.1 = 12101）**禁用 `gbuffers_entities_translucent`**；
   - 且准星卡片基础色 alpha 已全为 0（cutout 直接丢弃），准星火焰与枪身发光由叠加通道负责；
   - 因此不再需要半透明通道，改走原版 `entityCutout` 更稳且更省。

### 回退方式
- 若发光件在光影下反而异常：把 `MeshRenderTypes.emissive()` 改回返回 `emissiveTriangles(texture)`，并把 `BedrockPolyMesh.emitGlow` 的第 4 次 `emit` 删掉。
- 若 Sunshot 枪身出现破洞/异常不透明：把 surface json 的 `translucent` 改回 `true`。

## 验证与边界
- `gradlew build` BUILD SUCCESSFUL；jar 内确认含 11 个 `textures/armor/**/*_s.png`；两份 surface JSON 语法通过；已部署。
- **未启动 Minecraft**。待确认：① 开/关光影对比护甲金属与布料的区分；② 枪身发光件（Sunshot 火焰、其它枪的发光）在光影下是否变成纯白/纯黑块；③ Sunshot 枪身是否出现破洞或异常不透明。
- 网格**基础色**通道仍用自建 `destiny2mod_mesh_triangles` / `_translucent`；本次只改了发光通道。若实机发现基础色也有光影异常，可按同样思路换成原版 QUADS RenderType。
