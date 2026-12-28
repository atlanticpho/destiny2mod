# 发光通道改走粒子程序材质 + 第二把枪（2026-09-12 十一轮）

> **已被取代（2026-09-12 十二轮）**：实测失败——枪口火光固定在某个方向、不跟随枪口；特效压在所有物体最上层。
> 原因见 `BarricadeRenderer.lateSurface` 的注释：粒子材质**必须**在 `AFTER_PARTICLES` 阶段、
> 用**私有 `MultiBufferSource.immediate`**、并在当帧 flush。用在手部/实体阶段时，Iris 的
> `FullyBufferedMultiBufferSource` 会忽略 `endBatch(renderType)`，顶点被推迟到别的阶段才刷出，
> 此时相机矩阵与深度都不对。枪身发光贴着手部骨骼，搬不到粒子阶段 → 该路线对枪身发光不成立。
>
> 最终方案见 `修改记录.md`「十二轮」：光影下回到 **实体系 `entityCutoutTriangles`**（实体空间 + 正确深度），
> 黑底由 `tool/emissive_alpha_fix.ps1` 在**贴图层面**按亮度重写 alpha 消除（`LumFloor=96 / LumCeil=144`，
> 复核 `darkKept = 0`）。本文以下内容仅作「为什么不能用粒子材质」的存档。

> 本文取代 `SUNSHOT_EMISSIVE_ALPHA_2026-09-12.md` 中「光影下退回 alpha 裁剪」的思路。
> 那份文档里的**贴图 alpha 清理仍然保留**，但**不再**承担避免黑板的职责。

## 1. 用户反馈

十轮之后：

1. 常态没黑底了，但**一开火黑底依旧**；
2. 原来只有 Photon 有这个毛病，现在**所有光影包**都有了 → 方案不可接受。

## 2. 根因

九轮为兼容 Photon，把发光通道在光影下改成了 **alpha 裁剪**：

```java
// MeshRenderTypes.emissive()
if (isIrisShaderPackInUse()) return entityCutoutTriangles(texture);
```

裁剪的两个致命点：

- **忽略混合、只看 alpha**：alpha ≥ 0.1 的像素一律按**完全不透明**写入。发光贴图是
  「黑底 + RGB 图案」的叠加美术（黑底 `alpha = 255`），于是黑底被原样画成不透明黑。
- 判断条件是 `isIrisShaderPackInUse()`，**对任何光影包都成立** → 问题从 Photon 扩散到所有光影包。

### 实测（逐像素模拟裁剪，`Kept` = alpha ≥ 26 被保留的像素）

| 贴图 | Kept | 其中近黑 | 近黑占比 |
|---|---|---|---|
| `sunshot_muzzle.png` | 843444 | 555951 | **65.9%** ← 开火黑底主因 |
| `sunshot_fire_06.png` | 788578 | 218075 | 27.7% |
| `sunshot_fire_00.png` | 833408 | 66942 | 8.0% |
| `sunshot_cool_00.png` | 331116 | 7831 | 2.4% |
| `sunshot_idle.png` | 全图 alpha=255 且近黑 | — | 整块黑 |
| `common_muzzle_flash.png` | 49458 | 0 | 0% |

## 3. 修改

### 3.1 发光通道改走「粒子程序材质」

`client/render/MeshRenderTypes.java` 新增：

```java
glowTriangles(texture)  // 多边形网格发光（TRIANGLES）
glowQuads(texture)      // 枪口火光这类 cube/plane（QUADS）
```

材质构成：

| 项 | 取值 | 理由 |
|---|---|---|
| 顶点格式 | `DefaultVertexFormat.PARTICLE` | 粒子程序的属性集合 |
| 着色器 | `GameRenderer::getParticleShader` | Iris 把它映射到粒子程序，**任何光影包都保留混合** |
| 混合 | `ADDITIVE_TRANSPARENCY` | 保持原来的叠加发光观感 |
| 剔除 | `NO_CULL` | 卡片/网格双面可见 |
| 写掩码 | `COLOR_WRITE` | 不写深度，避免与枪身共面 z-fighting |

`emissive()` 在光影下改为 `glowTriangles`；`MuzzleFlashRender` 的两处 `entityCutout` 兜底
（Sunshot 分支、其它枪的亮层）改为 `glowQuads`。

**为什么粒子程序可行**：粒子的混合是所有光影包必须保留的（雨水、烟雾粒子），而实体通道会被部分包
（Photon 在 `MC_VERSION < 12111`）强制 `blend=off` 并回退 `gbuffers_all_solid`。
本工程屏障 / 脉冲手雷 / 护甲特效已经在用同一路径（`BarricadeRenderTypes.PARTICLE`、
`SnowstormEffects.material`、`PulseGrenadeRenderer`）。

**顶点侧安全性（已查 MC 源码确认）**：`com/mojang/blaze3d/vertex/BufferBuilder.java`

```java
private long beginElement(VertexFormatElement element) {
    int i = this.elementsToFill;
    int j = i & ~element.mask();
    if (j == i) {
        return -1L;          // 格式里没有这个属性 → 返回 -1
    }
    ...
}
// 所有 setter 都是：
public VertexConsumer setNormal(float x, float y, float z) {
    long i = this.beginElement(VertexFormatElement.NORMAL);
    if (i != -1L) { ... }    // -1 时静默忽略
    return this;
}
```

PARTICLE 的 POSITION / COLOR / UV0 / UV2 恰好覆盖模型写入的全部**有效**属性
（`BedrockPolyMesh.emit` 与 `SlotModel.renderToBuffer` 的 `setNormal` / `setOverlay` 被忽略），
`endLastVertex` 的 "Missing elements" 检查也不会触发。

### 3.2 贴图 alpha 清理保留

`tool/emissive_alpha_fix.ps1` 处理的 49 张发光帧保持现状：叠加路径下让边缘更干净，
不再是避免黑板的手段。

### 3.3 第二把枪

- 证据：`latest.log` 里 `[GunRender] renderByItem … ctx=THIRD_PERSON_RIGHT_HAND`，调用栈为
  `LivingEntityRenderer.render → ItemInHandLayer.render → ItemRenderer.renderStatic`，
  且与第一人称渲染在同一秒内并发。
- 该层用 `ItemRenderer.renderStatic` 的**固定物品位姿**（mixin 内原有注释已记下它会把火光
  "钉死在空间里"形成第二团火光），在第一人称下会把整把枪连同装饰件再画一遍到世界里的错误位置。
- `mixin/client/ItemInHandLayerMixin.java`：第一人称下取消**本地玩家**手持物品层的枪械渲染
  （其它玩家与第三人称不受影响），并打印一次调用栈用于确认。

## 4. 涉及文件

| 文件 | 改动 |
|---|---|
| `client/render/MeshRenderTypes.java` | 新增 `glowTriangles/glowQuads`；`emissive()` 光影下改走粒子材质 |
| `client/bedrock/functional/MuzzleFlashRender.java` | 光影下两处 `entityCutout` → `glowQuads` |
| `mixin/client/ItemInHandLayerMixin.java` | 第一人称取消本地玩家手持层的枪械渲染 |

## 5. 验证与待确认

- `gradlew build` BUILD SUCCESSFUL；jar 内含 `MeshRenderTypes` / `MuzzleFlashRender` / `ItemInHandLayerMixin`。
- 已部署到 `E:\minecraft\.minecraft\versions\1.21.1-NeoForge_21.1.233\mods\destiny2mod-1.0.0.jar`。

**待游戏内确认（光影开）**：

1. 常态无黑板；
2. **开火无黑板**（本轮重点）；
3. 换其它光影包同样正常（不再只有 Photon 专属）；
4. 世界里不再出现第二把枪；若仍出现，抓 `[GunRender]` 开头的行（含调用栈）。
