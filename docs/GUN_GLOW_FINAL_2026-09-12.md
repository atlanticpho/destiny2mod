# 枪身发光/枪口火光 光影兼容 最终方案（2026-09-12 十二轮）

> **⚠ 本文方案未被采用（2026-09-12 十三轮已回滚）**
> 用户明确否决：alpha 裁剪虽然能消除黑板，但**观感太差**（失去叠加发光的柔和边缘与亮度，火光变小变暗），
> 不可接受。已回滚到**原生叠加**（`emissiveTriangles` / `RenderType.eyes` / `energySwirl`），
> 贴图也全部还原。**Photon 下的黑板问题保留、不再尝试解决。**
>
> 后续如果要真正解决，请先读 `修改记录.md`「十三轮」里的 Photon 根因存档与仅存的技术方向
> （让绘制落到 Photon 仍有 `colortex13` 规则的程序上）。本文以下内容仅作存档，不要直接照做。
>
> **2026-09-12 十四轮**补记：已改为「**Photon 专用 + 保留原生叠加**」的方案 ——
> 用 `ShaderPackCompat` 判定当前光影包是否关闭了实体通道混合，只在为真时把发光通道换成
> **信标光束程序（`gbuffers_beaconbeam`）+ ADDITIVE_TRANSPARENCY**（该程序不在 Photon 的 blend 关闭名单里），
> 混合方式与观感不变、贴图不动；其它光影包完全走原路径。详见 `修改记录.md`「十四轮」。

## 1. 结论一句话

**光影下发光通道走「实体系 alpha 裁剪」（实体空间 + 正确深度），黑底由贴图层面按亮度重写 alpha 消除。**

- 渲染路径：`MeshRenderTypes.emissive()` → 光影开：`entityCutoutTriangles`；光影关：`emissiveTriangles`（叠加）。
- 贴图：发光帧的黑底必须 **alpha = 0**（`tool/emissive_alpha_fix.ps1`，`LumFloor=96 / LumCeil=144`）。

## 2. 为什么不走粒子材质（十一轮的失败教训）

用户的提示「屏障以前也这样、后来修好了」直接指向 `BarricadeRenderer.lateSurface`，那里写着粒子材质的**使用前提**：

```java
// Iris renders the opaque hand before its translucent particle phase. Submitting
// the pane with opaque entities accumulates transparency before hand depth exists.
if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;   // ① 粒子阶段
// Do not use the world's buffer source here: Iris FullyBufferedMultiBufferSource
// ignores endBatch(RenderType), deferring the pane beyond this render stage.
private static final BufferSource SURFACE_BUFFERS = MultiBufferSource.immediate(...); // ② 私有 immediate buffer
if (rendered) buffers.endBatch();                                             // ③ 当帧立刻 flush
```

十一轮把它用在**手部/实体阶段**且用了世界 `bufferSource`，于是：

- Iris 的 `FullyBufferedMultiBufferSource` **忽略 `endBatch(RenderType)`** → 顶点被推迟到别的阶段刷出；
- 刷出时相机矩阵与深度都不是手部的 → **枪口火光固定在某个方向、不跟随枪口**，且**压在所有物体最上层**。

**枪身发光贴着手部骨骼，无法搬到 `AFTER_PARTICLES`** → 粒子材质对枪身发光不成立。

## 3. 黑底为什么必须从贴图消除

发光贴图是「黑底 + RGB 图案 + **alpha 全 255**」的叠加美术。裁剪**忽略 alpha 的值**，只做
`alpha < 0.1 → discard`，其余一律**完全不透明**写入 → 黑底变成黑板。

逐像素模拟裁剪（`Kept` = alpha≥26 被保留的像素）：

| 贴图 | 修改前 darkKept | 修改后 |
|---|---|---|
| `sunshot_muzzle.png` | 555951 / 843444（65.9%） | **0** |
| `sunshot_fire_00.png` | 66942 / 833408 | **0** |
| `sunshot_fire_06.png` | 218075 / 788578（27.7%） | **0** |
| `sunshot_cool_00.png` | 7831 / 331116 | **0** |
| `sunshot_idle.png` | 整图黑+alpha255 | **0** |
| `riskrunner_fire_00.png` | 62019 / 65536（95%） | **0** |

## 4. 工具

`tool/emissive_alpha_fix.ps1`

```
a' = a * clamp((max(r,g,b) - LumFloor) / (LumCeil - LumFloor), 0, 1)

- 比 LumFloor 还暗   -> alpha 0（裁剪丢弃；叠加下贡献本来就是 0）
- 比 LumCeil 还亮   -> alpha 保持（叠加观感不变）
- 中间              -> 软过渡

-Only <regex>   只处理匹配的文件名
-DryRun         只统计不写盘
自带自检：输出 cutoutKeep / darkKept（darkKept 必须为 0）
```

本轮参数与范围：

| 范围 | 参数 | 数量 |
|---|---|---|
| `destiny2_gunpack/textures/gun/uv/fx/sunshot_{fire,cool}_*.png` | 96 / 144 | 36 |
| `destiny2_gunpack/textures/gun/uv/fx/sunshot_idle.png` | 96 / 144 | 1 |
| `destiny2mod/textures/flash/sunshot_muzzle.png` | 96 / 144 | 1 |
| `destiny2mod/class_weapons/fx/*`（含 riskrunner、1024 版 sunshot 副本） | 96 / 144 | 50 |

**未改动**：`sunshot_sight_*.png`（准星火焰，用户已确认正常，改动会让火焰变瘦）、
`common_muzzle_flash.png`（darkKept 本来就是 0）、`sunshot_heat_mask.png` 与 `white.png`（非精灵图）。

改前备份：`backups/sunshot-fx2-20260912/`、`backups/class-weapons-fx-20260912/`。

## 5. 保留的十一轮成果（实测有效）

| 改动 | 文件 |
|---|---|
| 准星卡仅第一人称显示（`firstPerson` 门槛） | `GunSurfaceProfiles.java`、`GunItemRenderer.java`、`FirstPersonRenderGunEvent.java` |
| 第一人称枪械每帧只画一次（真实帧号去重，`ClientEvent.frameSeq()`） | `ClientEvent.java`、`FirstPersonRenderGunEvent.java` |
| 第一人称取消本地玩家手持层的枪械渲染 → **第二把枪消失** | `mixin/client/ItemInHandLayerMixin.java` |

## 6. 涉及文件（本轮）

| 文件 | 改动 |
|---|---|
| `client/render/MeshRenderTypes.java` | `emissive()` 光影下回到 `entityCutoutTriangles`；删除粒子材质方法并写明原因 |
| `client/bedrock/functional/MuzzleFlashRender.java` | 光影下两处兜底回到 `RenderType.entityCutout` |
| `tool/emissive_alpha_fix.ps1` | 升级为亮度斜坡（`LumFloor/LumCeil` + `-Only` + 自检） |
| 上述 88 张发光/火光贴图 | 按亮度重写 alpha |

## 7. 待游戏内确认（光影开）

1. 开火不再有黑板（枪口火光）；
2. 枪身开火 / 冷却特效不再有黑块；
3. 枪口火光跟随枪口、深度正常（不再压在最上层）；
4. 准星火焰仍正常；
5. 第二把枪仍不出现；其它光影包同样正常。
