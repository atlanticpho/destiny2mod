# Sunshot 发光帧黑底清理 + 准星卡上下文修正（2026-09-12 十轮）

> **已被取代（2026-09-12 十一轮）**：本文第 3 节「光影下退回 alpha 裁剪」的思路不可接受——
> 裁剪忽略混合，导致开火时枪口火光仍是一大块黑，且因为条件是「任何 Iris 光影包」，问题从 Photon
> 扩散到所有光影包。十一轮的修法见 `GUN_GLOW_PARTICLE_MATERIAL_2026-09-12.md`：发光通道改走
> **粒子程序材质**（保留真正的叠加混合）。
> 本文的**贴图 alpha 清理仍然保留并在用**，但不再承担避免黑板的职责。

## 1. 问题：光影下"透明部分变成不透明黑"

用户截图（19.18.41）：光影开启时，枪身原本透明/发光的部位变成**一整块不透明黑平面**，
枪口附近还有一圈**黑色尖刺**（火焰图案的负形）。第三人称同样可见。

## 2. 根因

发光帧 `assets/destiny2_gunpack/textures/gun/uv/fx/*.png` 的美术格式是：

```
黑底  +  RGB 火焰图案  +  alpha 全 255
```

- **叠加混合**（ADDITIVE = `SRC_ALPHA, ONE`）下，黑色 `rgb = 0`，乘任何 alpha 贡献都是 0 → 不可见。
  所以这套贴图一直"看着没问题"。
- 九轮为兼容光影（Photon 在 `MC_VERSION < 12111` 关闭实体通道 blend），把
  `MeshRenderTypes.emissive()` 在 Iris 下改成 `entityCutoutTriangles`（alpha 裁剪）。
  裁剪**不看混合、只看 alpha**：`alpha=255` 的黑被原样写成不透明黑 → 黑板 + 黑刺。

### 实测数据（2048×2048 采样）

| 贴图 | alpha=0 | alpha≥250 | 其中近黑 |
|---|---|---|---|
| `sunshot_idle.png` | 0 | 16384 | **16384** |
| `sunshot_fire_00.png` | 0 | 16384 | **13193** |
| `sunshot_sight_00.png` | 15856 | 0 | 0 |
| `sunshot_muzzle.png` | 8192 | 35 | 0 |
| `common_muzzle_flash.png` | 2619 | 0 | 0 |

结论：**只有枪身发光帧**是"黑底 + 全不透明"，枪口火光贴图的 alpha 本身是正常的。

## 3. 修复

### 3.1 发光帧 alpha 清理（`tool/emissive_alpha_fix.ps1`）

```
a' = a * clamp(max(r, g, b) / 24, 0, 1)     # RGB 不变
```

- 纯黑 → `alpha = 0`（裁剪丢弃；叠加模式贡献仍是 0，**表现完全不变**）
- 彩色像素 → alpha 保持（叠加观感不变）
- 暗边 → 软过渡，避免裁剪产生硬边

处理 `gun/uv/fx/*.png` 共 49 张，跳过 `heat_mask`（查找表遮罩）与 `white.png`（1×1 常量）。
备份：`backups/sunshot-fx-20260912/`（51 个文件）。

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File tool/emissive_alpha_fix.ps1
# 可选：-Root <dir> -BlackLimit 24 -DryRun
```

### 3.2 准星卡只在第一人称显示

`aim_only_bones`（Sunshot 的 `bone3` 发光卡）在非第一人称上下文（第三人称手、物品实体、GUI 预览）
没有意义，而且那块卡烘焙出来的就是"见光不透明"。新增 `GunSurfaceProfiles.firstPerson`：

- `FirstPersonRenderGunEvent` 渲染第一人称枪时置 `true`（`finally` 恢复）
- `GunItemRenderer.renderByItem()`（第三人称 / 物品实体 / GUI）置 `false`
- `isAimOnlyBone()` 增加 `firstPerson` 条件

### 3.3 第一人称枪械每帧只画一次

旧的 2ms 时间桶在高帧率下会把相邻帧判成同一帧（九轮记录里"同一 tick 渲染 2/3/4 次"实为误报，
时间戳间隔 12~40ms）。新增 `ClientEvent.frameSeq()`（`RenderFrameEvent.Pre` 每帧自增），
用**真实帧号**去重；重复的一次跳过，但仍 `setCanceled(true)`，否则原版会补上另一把物品模型。

### 3.4 幽灵枪探针（诊断）

第一人称渲染后检查模型矩阵距原点/相机的距离，> 3 格时打印
`[GunRender] 第一人称枪械绘制位置异常…` 并附调用栈（最多 3 次）。

## 4. 幽灵枪排查进展

| 假设 | 结论 | 依据 |
|---|---|---|
| `BedrockPolyMesh.DEFERRED` 延迟队列 | **排除** | 只有"无 `.surface.json` 的枪"走 VBO 路径，Sunshot 有 profile，不经该队列 |
| 同一 tick 内重复渲染 | **排除** | 2ms 桶误判（时间戳间隔 12~40ms ≈ 若干帧） |
| 地上的物品实体 | **排除** | 用户确认 F3 无 Targeted Entity；且该物件悬在空中（物品实体有重力） |
| 枪口火光贴图 | **排除** | `sunshot_muzzle.png` / `common_muzzle_flash.png` alpha 正常 |

仍出现时：抓 `[GunRender]` 行（含调用栈），即可定位来源渲染入口。

## 5. 涉及文件

| 文件 | 改动 |
|---|---|
| `tool/emissive_alpha_fix.ps1` | 新增：发光帧黑底 alpha 清理 |
| `assets/destiny2_gunpack/textures/gun/uv/fx/*.png` | 49 张发光帧 alpha 重写 |
| `client/render/GunSurfaceProfiles.java` | 新增 `firstPerson`；`isAimOnlyBone()` 增加该条件 |
| `client/event/ClientEvent.java` | 新增 `frameSeq()`（每渲染帧自增） |
| `client/event/FirstPersonRenderGunEvent.java` | 帧号去重、`firstPerson` 置位、幽灵枪探针 |
| `client/renderer/item/GunItemRenderer.java` | `renderByItem` 置 `firstPerson = false` |

## 6. 验证

- `gradlew build` BUILD SUCCESSFUL；jar 内含重写的发光帧与新编译的类。
- 灰底合成校验截图：`idle / fire_00 / cool_00 / sight_00` 的准星区域只剩火焰图形，黑底完全消失。
- 已部署到 `E:\minecraft\.minecraft\versions\1.21.1-NeoForge_21.1.233\mods\destiny2mod-1.0.0.jar`。

### 待游戏内确认

1. 光影开：黑块与黑色尖刺是否消失；
2. 第三人称 / 物品栏预览：是否干净（无黑板）；
3. 关光影：观感是否与原版一致；
4. 若仍见幽灵枪：提供日志中 `[GunRender]` 开头的行（含调用栈）。

## 7. 回归注意

若重跑 `tools/integrate_sunshot.py` 重新烘焙运行期贴图，**`fx/` 下的发光帧不会被覆盖**
（它们不在烘焙产物里），但 `sunshot.png` 会被覆盖 —— 那需要重跑上一轮的
`tool/sunshot_sight_flame.ps1 -FixBase` 来恢复准星区域的透明。
