# 重复枪渲染修复 + 武器 PBR 路径修复 + 术士缓降方向调整（2026-09-12 第三轮）

产物：`build/libs/destiny2mod-1.0.0.jar`（已部署测试实例）。

## 1. 「Sunshot 有时渲染两把枪，一把在世界空间」

### 排查
逐条核对了所有枪模型渲染入口（BEWLR / RenderHandEvent / ItemInHandLayer / GUI / 调试命令），确认三条真实缺陷：

| # | 位置 | 问题 |
|---|---|---|
| 1 | `client/renderer/item/GunItemRenderer.java:76` | 只挡 `FIRST_PERSON_*`，**缺 TACZ 有的 `THIRD_PERSON_LEFT_HAND` 守卫** → 副手路径可能再画一次 |
| 2 | `client/event/FirstPersonRenderGunEvent.java:177` | 无 `event.isCanceled()` 判断 → 高优先级处理器已取消并绘制时仍会重复出图 |
| 3 | `client/bedrock/tacz/BedrockPolyMesh.java`（VBO 延迟队列） | `BedrockModel.render` 的 delegate 阶段在 `flushDeferred` **之后**，且该阶段 `GunSurfaceProfiles.current` 已被置空 → 期间编译的网格进 `DEFERRED` **当帧不刷新**，下一帧用「新视图矩阵 × 旧捕获矩阵」画到不相干位置（"钉死在空间里"的机制） |
| 4 | `client/render/GunSurfaceProfiles.java` | `isAimOnlyBone` 未要求 `current != null` → `aim_only_bones` 会泄漏到 delegate 阶段渲染的其它模型 |

### 修改
1. `GunItemRenderer.renderByItem`：`THIRD_PERSON_LEFT_HAND` 直接 `return`。
2. `FirstPersonRenderGunEvent.onRenderHand`：开头 `if(event.isCanceled())return;`。
3. `BedrockPolyMesh`：新增 `VBO_SUSPENDED` / `setVboSuspended()`，VBO 分支加 `!VBO_SUSPENDED`；`BedrockModel.render` 在 delegate 循环前后 `setVboSuspended(true/false)`。
4. `GunSurfaceProfiles.isAimOnlyBone`：加 `current != null`。

### 复现与验证
- 若仍偶发：临时开 `/d2 mesh vbo` 对比（关掉 VBO 路径），并用第三人称观察是否出现在副手侧（对应 #1）。
- `MuzzleFlashRender` / `ShellRender` 的「捕获矩阵 → 延迟绘制」是同类机制的既有实现，本次未改动。

## 2. 武器 PBR 贴图路径（光影相关）

原代码把后缀拼在扩展名之后：`gunTexture.getPath() + "_n"` → `.../sunshot.png_n`，必然取不到文件；对照 `GunSurfaceProfiles` 处理 `.png` 的写法可见是漏处理。

新增：

```java
public static ResourceLocation siblingTexture(ResourceLocation texture, String suffix) {
    String path = texture.getPath();
    if (path.endsWith(".png")) path = path.substring(0, path.length() - 4);
    return ResourceLocation.fromNamespaceAndPath(texture.getNamespace(), path + suffix);
}
```

`GunItemRenderer` 与 `FirstPersonRenderGunEvent` 的 `MESH_NORMAL/ROUGH/METAL_TEXTURE` 全部改用它。

> 说明：Iris 的光影 labPBR 是**按 RenderType 里绑定的贴图**自行推导 `<base>_n.png` / `<base>_s.png`，与我们的代码无关；工厂三把枪贴图齐全。本次修复的是**自绘 PBR 通道**（`/d2 mesh pbr`，仅无 `.surface.json` 的枪走 VBO 路径）与皮肤贴图的取样路径。

## 3. 术士缓降方向调整

`ability/ArcClassAbilities.java`：

```java
public static final int GLIDE_TICKS = 90;
public static final double GLIDE_ACCEL = .014, GLIDE_DRAG = .994,
    GLIDE_MAX_SPEED = .26, GLIDE_FALL_DRAG = .92, GLIDE_MIN_FALL = -.055;
```

glide tick 内：

```java
double hx = v.x * GLIDE_DRAG, hz = v.z * GLIDE_DRAG;
var look = p.getLookAngle();
double flat = Math.sqrt(look.x * look.x + look.z * look.z);
if (flat > 1e-4 && Math.sqrt(hx * hx + hz * hz) < GLIDE_MAX_SPEED) {
    hx += look.x / flat * GLIDE_ACCEL;
    hz += look.z / flat * GLIDE_ACCEL;
}
motion(p, new Vec3(hx, Math.max(GLIDE_MIN_FALL, v.y * GLIDE_FALL_DRAG), hz));
```

- 水平：朝视线方向缓慢加速 + 阻尼 + 速度上限 → 可小范围转向，不会变成飞行。
- 垂直：固定阻尼下坠（`GLIDE_MIN_FALL=-0.055`）。
- 起跳初速 `clamp(.08,.28)` → `clamp(.02,.22)`（去掉过强上顶）；持续时间 60t → 90t。

## 4. 验证

- `gradlew build` BUILD SUCCESSFUL（compileJava / jar 重新执行）；已部署 `1.21.1-NeoForge_21.1.233\mods`。
- **未启动 Minecraft**。待确认：① 是否还会出现第二把枪／世界里多出的物件；② `/d2 mesh pbr` 下枪网格金属/粗糙是否正确；③ 术士缓降能否按视线小范围转向。

## 5. 下一轮待办（已定位到具体接线点）

### 5.1 术士 / 猎人技能动作与特效重做
- 现有资源：`assets/destiny2mod/guardian_animations/` 共 39 段（术士/猎人相关 13 段）；`guardian_effects/` 28 个 `.particle.json`。
- 缺口：
  - 猎人闪身只有单条 `hunter_dodge`（实测是 **0→360° 全身旋转**，无方向结构）→「不同方向不同动作」必须补新片段。
  - 术士滑翔只有 1 条 `warlock_glide`（循环）。
- 新增动作的接线点（缺一不可）：
  1. `assets/destiny2mod/guardian_animations/<name>.json`（源工程 `art/guardian_animations/guardian_hunter_warlock_mc_rig.bbmodel`）
  2. `client/animation/GuardianMotionClips.java` 文件名白名单
  3. `client/GuardianActionClient.java` 的 `clipFor()` action→动画名映射
  4. 服务端 action 号与 `ArcClassAbilities` 分支、`start()` 广播
  5. 需要世界特效时：`client/ArcClassVisuals.NAMES` + `guardian_effects/<name>.particle.json` + `GuardianEffectEvents` 白名单
  6. 需要覆盖手臂时：`compat/playeranimator/animation/GuardianLocomotionAnimation.castArms` 白名单

### 5.2 护甲在光影下的表现
- `ArmorPlayerLayer` / `ArmorFirstPersonRenderer` 只用 `RenderType.entityCutoutNoCull`；`textures/armor/**` 仅 `male.png`/`female.png`/`arc_staff.png`，**没有任何 `_n`/`_s`** → 光影下必然是哑光塑料感。
- 方案：为每套护甲补 labPBR `_s`（R=感知平滑度、G=F0、B=孔隙率、A=自发光）与可选 `_n`；或因护甲是体素风，程序化生成 `_s`（按金属/布料区域分配 F0）即可近似出金属感。

### 5.3 网格 RenderType 与 Iris
- 网格走自定义 RenderType 名（`destiny2mod_mesh_triangles` / `_translucent` / `_emission`），Iris 光影包按 `gbuffers_*` 程序匹配，自定义名不一定被识别（同仓库 `docs/BARRICADE_PHOTON_COMPAT.md` 已记录 `gbuffers_entities_translucent` 在 Photon 下被禁用）。
- 需实机对比后再决定：把网格改为原版语义的 RenderType，或在 Iris 开启时降级为不透明 emissive。
