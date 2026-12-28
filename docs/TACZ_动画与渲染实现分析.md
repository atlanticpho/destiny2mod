# TACZ 动画与渲染实现分析

> 调研对象：[MCModderAnchor/TACZ](https://github.com/MCModderAnchor/TACZ)（Timeless and Classics Guns Zero），分支 `1.20.1`。
>
> 目的：理解 TACZ 第一/第三人称枪械动画、状态机、view-bone 锚点等关键机制，为 `destiny2mod` 的 Phase 6/7 提供参考。
>
> 调研日期：2026-08-23

---

## 0. 与我们项目的关键差异（先看这里）

| 维度 | TACZ | 我们的 destiny2mod |
|---|---|---|
| 模型动画库 | 自研 **Bedrock Animation**（`BedrockGunModel` / `BedrockPart` + Lua 状态机） | **GeckoLib 4.9**（GeoModel + AnimationController） |
| 模型来源 | Bedrock `geo.json`（基岩版，**+Y 朝下，整体上下颠倒**） | Bedrock `geo.json`（同上） |
| 第一人称注入 | **Forge `BeforeRenderHandEvent` 事件**（独立渲染，不走 `ItemInHandRenderer`） | 之前走了 `ItemInHandRenderer` mixin 弯路 |
| view-bone 锚点 | `idle_view` / `iron_view` 骨 → 通过 `FirstPersonRenderGunEvent` 计算反向变换 | 我们尝试过但因 Z 方向与 root 裁剪问题失败 |
| 第三人称 | `PlayerAnimator` mod（可选）+ 兜底 `ThirdPersonManager`（`animateGunHold` / `animateGunAim` 调 `ModelPart` 旋转） | 需自研 |
| 状态机 | Lua 脚本驱动的状态机（输入：`shoot`/`reload`/`draw`/`put_away`…） | GeckoLib `AnimationController` |
| 模型自带手臂 | 有（`righthand`/`lefthand` 等），但 `setRenderHand(false)` 关闭，由原版/PlayerAnimator 手臂负责 | 同思路（已实现） |

> **最关键启示**：TACZ 的第一人称渲染**不依赖 `ItemInHandRenderer` mixin**，而是通过 Forge 的 `BeforeRenderHandEvent` 事件在手持渲染之前注入独立的枪械模型渲染。我们的 mixin 方案方向不对。

---

## 1. 项目结构（关键目录）

```
src/main/java/com/tacz/guns/
├── client/
│   ├── animation/
│   │   ├── statemachine/   # 状态机核心
│   │   │   ├── GunAnimationConstant.java       # 输入常量（shoot/reload/draw/...）
│   │   │   ├── GunAnimationStateContext.java   # Lua ↔ Java 桥接（17KB）
│   │   │   ├── ItemAnimationStateContext.java   # 物品基类
│   │   │   └── ThrowableAnimationStateContext.java
│   │   ├── third/          # 第三人称动画
│   │   │   └── InnerThirdPersonManager.java
│   │   └── screen/         # 屏幕/改装界面动画（RefitTransform）
│   ├── renderer/
│   │   ├── item/
│   │   │   ├── AnimateGeoItemRenderer.java     # BEWLR 基类（15KB）
│   │   │   ├── GunItemRendererWrapper.java     # 枪械核心（17KB）
│   │   │   ├── AmmoItemRenderer.java
│   │   │   ├── AttachmentItemRenderer.java
│   │   │   └── GunSmithTableItemRenderer.java
│   │   ├── other/
│   │   │   ├── GunHurtBobTweak.java
│   │   │   └── HumanoidOffhandRender.java      # 副手渲染
│   │   ├── entity/          # 子弹/靶车
│   │   └── crosshair/
│   ├── event/               # 客户端事件（FirstPersonRenderGunEvent 等）
│   └── model/               # BedrockGunModel / BedrockPart
└── api/                     # 公共 API（IGun / TimelessAPI / 事件定义）
```

---

## 2. 第一人称渲染实现（核心）

### 2.1 注入方式
TACZ **不修改 `ItemInHandRenderer`**，而是在 Forge 的 `BeforeRenderHandEvent` 中触发 `FirstPersonRenderGunEvent`，由 `GunItemRendererWrapper.renderFirstPerson` 独立完成第一人称枪械渲染。这避免了与原版手持物品渲染的耦合。

### 2.2 `GunItemRendererWrapper.renderFirstPerson` 完整流程

```java
public void renderFirstPerson(LocalPlayer player, ItemStack stack, ItemDisplayContext ctx,
                              PoseStack poseStack, MultiBufferSource bufferSource,
                              int light, float partialTick) {
    TimelessAPI.getGunDisplay(stack).ifPresent(display -> {
        BedrockGunModel gunModel = display.getGunModel();
        var animationStateMachine = display.getAnimationStateMachine();
        if (gunModel == null) return;

        // 1) 推进状态机（让动画数据写入模型）
        if (animationStateMachine != null) {
            animationStateMachine.processContextIfExist(ctx2 -> updateContext(ctx2, stack, player, partialTick));
            animationStateMachine.update();
        }

        poseStack.pushPose();

        // 2) 视角"反向延滞"：从原版手部延滞里把信息拿回来，写到模型上
        float xRotOffset = Mth.lerp(partialTick, player.xBobO, player.xBob);
        float yRotOffset = Mth.lerp(partialTick, player.yBobO, player.yBob);
        float xRot = player.getViewXRot(partialTick) - xRotOffset;
        float yRot = player.getViewYRot(partialTick) - yRotOffset;
        poseStack.mulPose(Axis.XP.rotationDegrees(xRot * -0.1F));   // 把视角延滞"反向"施加
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot * -0.1F));

        // 3) 把视角摆动补偿写入根骨（不是 poseStack）
        BedrockPart rootNode = gunModel.getRootNode();
        if (rootNode != null) {
            xRot = (float) Math.tanh(xRot / 25) * 25;   // 限制最大摆动
            yRot = (float) Math.tanh(yRot / 25) * 25;
            rootNode.offsetX += yRot * 0.1F / 16F / 3F;
            rootNode.offsetY += -xRot * 0.1F / 16F / 3F;
            rootNode.additionalQuaternion.mul(Axis.XP.rotationDegrees(xRot * 0.05F));
            rootNode.additionalQuaternion.mul(Axis.YP.rotationDegrees(yRot * 0.05F));
        }

        // 4) 基岩版模型上下颠倒，需要翻转
        poseStack.translate(0, 1.5f, 0);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180f));

        // 5) 应用第一人称摄像机定位变换（view-bone 锚点核心）
        FirstPersonRenderGunEvent.applyFirstPersonGunTransform(player, stack, poseStack, gunModel, partialTick);

        // 6) 启用第一人称弹壳/枪口火焰渲染
        MuzzleFlashRender.isSelf = true;
        ShellRender.isSelf = true;

        // 7) 改装界面打开时关闭手臂渲染
        boolean renderHand = gunModel.getRenderHand();
        if (RefitTransform.getOpeningProgress() != 0) {
            gunModel.setRenderHand(false);
        }

        // 8) 渲染
        RenderType renderType = display.enablesTransparency()
            ? RenderType.entityTranslucent(display.getModelTexture())
            : RenderType.entityCutout(display.getModelTexture());
        gunModel.render(poseStack, stack, ctx, renderType, light, OverlayTexture.NO_OVERLAY);

        // 9) 缓存枪口位置（第一人称曳光弹）
        cacheMuzzlePosition(poseStack, gunModel);

        // 10) 恢复
        gunModel.setRenderHand(renderHand);
        poseStack.popPose();
        gunModel.cleanAnimationTransform();
        MuzzleFlashRender.isSelf = false;
        ShellRender.isSelf = false;
    });
}
```

### 2.3 关键步骤拆解

| 步骤 | 作用 | 对我们 |
|---|---|---|
| 1 状态机 update | 让 Lua 状态机把动画数据写入模型 bone | GeckoLib 用 `AnimationController` 替代 |
| 2 视角延滞反向 | 玩家转头时，原版手会"延滞"跟；TACZ 把延滞量算出来反向施加回 poseStack | 我们应让枪在屏幕前**固定**（不延滞），不需此步 |
| 3 tanh + rootNode offset | 头部摆动时的"惯性"补偿，写入根骨而非 poseStack | GeckoLib 模型可用类似手法在 `static_idle` 动画里做 |
| 4 **基岩版模型翻转** | `translate(0,1.5,0)` + `ZP rotation 180` | **GeckoLib 渲染 GeoItem 时是否已处理？若没，需手动加** |
| 5 `FirstPersonRenderGunEvent` | **view-bone 锚点**：读取 `idle_view`/`iron_view` 骨的世界变换，构造反向矩阵把该骨对齐到屏幕锚点 | 这是 TACZ 的核心机制 |
| 7 `setRenderHand(false)` | 模型自带手但不渲染 | 我们 `GunItemRenderer` 已做 |
| 9 缓存枪口位置 | 给曳光弹用 | 我们暂无此需求 |

### 2.4 第一人称摄像机变换（`FirstPersonRenderGunEvent`）

`AnimateGeoItemRenderer.applyFirstPersonPositioningTransform`（被 `applyFirstPersonGunTransform` 调用）使用模型的**定位组（positioning）反向矩阵**，让模型在第一人称下正确摆放。

核心是 `getPositioningNodeInverse()`：从模型根找到 `idle_view` / `iron_view` 所在的定位组（node path），对其应用反向位移/旋转，使该骨的世界位置 = 屏幕锚点。

---

## 3. 第三人称动画实现

### 3.1 入口与双轨制

`InnerThirdPersonManager.setRotationAnglesHead(entity, rightArm, leftArm, body, head, limbSwingAmount)` 在玩家模型 `setRotationAngles` 时被调用：

```java
if (entityIn instanceof IGunOperator operator) {
    ItemStack mainHandItem = entityIn.getMainHandItem();
    IGun iGun = IGun.getIGunOrNull(mainHandItem);
    if (iGun == null) { PlayerAnimatorCompat.stopAllAnimation(entityIn); return; }

    // 睡眠/攀爬/游泳/鞘翅飞行：不播放第三人称动画
    if (entityIn.getPose() == Pose.SLEEPING || entityIn.onClimbable()
        || entityIn.isSwimming() || entityIn.getPose() == Pose.FALL_FLYING) {
        PlayerAnimatorCompat.stopAllAnimation(entityIn);
        return;
    }

    TimelessAPI.getGunDisplay(mainHandItem).ifPresent(display -> {
        // 优先用 PlayerAnimator mod（提供骨骼层动画）
        if (PlayerAnimatorCompat.hasPlayerAnimator3rd(entityIn, display)) {
            PlayerAnimatorCompat.playAnimation(entityIn, display, limbSwingAmount);
        } else {
            // 兜底：调 ModelPart 旋转（animateGunHold/aim）
            playVanillaAnimation(entityIn, rightArm, leftArm, body, head, operator, display);
        }
    });
}
```

### 3.2 兜底动画（无 PlayerAnimator）

```java
private static void playVanillaAnimation(..., GunDisplayInstance display) {
    String animation = display.getThirdPersonAnimation();
    float aimingProgress = operator.getSynAimingProgress();
    if (aimingProgress <= 0) {
        ThirdPersonManager.getAnimation(animation).animateGunHold(entityIn, rightArm, leftArm, body, head);
    } else {
        ThirdPersonManager.getAnimation(animation).animateGunAim(entityIn, rightArm, leftArm, body, head, aimingProgress);
    }
}
```

> `ThirdPersonManager` 是注册表（`ThirdPersonManager.getAnimation(id)`），由 `tacz:default` 等内置动画通过 `animateGunHold/aim` 直接调 `ModelPart` 的 `xRot/yRot/zRot` 来摆臂/躯干/头。

### 3.3 关键点

1. **优先 PlayerAnimator**：如果安装了 `playerAnimator` mod 且 display 声明了第三人称动画，播放骨骼层动画（更精细）。
2. **无 mod 兜底**：直接调 `ModelPart` 旋转，模拟持枪姿态（臂抬起/放下、瞄准缩近）。
3. **姿态过滤**：睡眠/攀爬/游泳/鞘翅时不播放，避免冲突。
4. **`getSynAimingProgress`**：从服务端同步的瞄准进度（0~1），用于在持枪/瞄准姿态间插值。

---

## 4. 状态机与输入

### 4.1 `GunAnimationConstant`（输入常量）

```java
public static final String INPUT_BOLT = "blot";        // 注：源码拼写为 "blot"（疑似笔误）
public static final String INPUT_DRAW = "draw";
public static final String INPUT_PUT_AWAY = "put_away";
public static final String INPUT_FIRE_SELECT = "fire_select";
public static final String INPUT_INSPECT = "inspect";
public static final String INPUT_BAYONET_MUZZLE = "bayonet_muzzle";
public static final String INPUT_BAYONET_STOCK = "bayonet_stock";
public static final String INPUT_BAYONET_PUSH = "bayonet_push";
public static final String INPUT_RELOAD = "reload";
public static final String INPUT_CANCEL_RELOAD = "cancel_reload";
public static final String INPUT_SHOOT = "shoot";
public static final String INPUT_WALK = "walk";
public static final String INPUT_RUN = "run";
public static final String INPUT_IDLE = "idle";
```

### 4.2 `GunAnimationStateContext`（Lua ↔ Java 桥接，17KB）

**作用**：把 Java 的游戏/枪械状态（弹药、瞄准、按键、过热等）**安全地**暴露给 Lua 动画脚本。

**核心字段**：
- `currentGunItem: ItemStack`
- `iGun: IGun`
- `display: GunDisplayInstance`（display 资源：模型、抛壳、状态机参数）
- `gunData: GunData`（射速、弹容、bolt 类型等）
- `walkDistAnchor: float`
- `nbtUtil: LuaNbtAccessor`

**主要方法分类**（均带空安全，默认值兜底）：

| 分类 | 方法 | 说明 |
|---|---|---|
| 弹药 | `hasBulletInBarrel` / `getAmmoCount` / `getMaxAmmoCount` / `hasAmmoToConsume` / `getReloadStateType` | OPEN_BOLT 时膛内无弹 |
| 射击 | `getShootInterval` / `getLastShootTimestamp` / `getCurrentTimestamp` / `adjustClientShootInterval` / `getShootCoolDown` / `getFireMode` | BURST 返回点射间隔 |
| 过热/蓄力 | `isOverHeat` / `getHeatProgress` / `getChargeProgress` / `getMaxCharge` / `getChargeThreshold` / `isCharging` | 蓄力阈值仅 hold 模式 |
| 瞄准/移动 | `getAimingProgress` / `isAiming` / `isInputUp/Down/Left/Right/Jumping` / `isCrawl` / `isOnGround` / `isCrouching` / `shouldSlide` / `anchorWalkDist` / `getWalkDist` | `shouldSlide` = 蹲伏 + 枪支持 canSlide |
| 配件 | `getMagExtentLevel` / `getAttachment` / `getStateMachineParams` / `getNbtAccessor` | 扩容 0~3 |
| 特效 | `popShellFrom(index)` | 抛壳 |

**4 个 process* 辅助方法**是空安全链：
- `processGunData` — iGun + display 非空
- `processGunOperator` — 本地玩家 + `IClientPlayerGunOperator`
- `processRemoteGunOperator` — 相机实体（第三人称看其他玩家时）
- `processCameraEntity`

---

## 5. 物品/槽位/其他视角渲染（`GunItemRendererWrapper.renderByItem`）

`renderByItem` 不会被第一人称调用（第一人称由 `renderFirstPerson` 独立完成），分支如下：

| `ItemDisplayContext` | 行为 |
|---|---|
| `FIRST_PERSON_LEFT_HAND` / `FIRST_PERSON_RIGHT_HAND` | **直接 return**（第一人称交给 `renderFirstPerson`） |
| `THIRD_PERSON_LEFT_HAND` | return（副手不渲染） |
| `GUI` | `renderSlotTexture`（用槽位专用贴图，单独简单模型） |
| 其他（THIRD_PERSON_RIGHT_HAND / FIXED / GROUND / 掉落物等） | 翻转模型 + 应用定位组 + 渲染 |

非第一人称非 GUI 路径核心：
```java
// 移动到模型原点
poseStack.translate(0.5, 2, 0.5);
// 反转模型（基岩版上下颠倒）
poseStack.scale(-1, -1, 1);
// 应用定位组变换（positioning 骨反向）
applyPositioningTransform(transformType, gunIndex.getTransform().getScale(), gunModel, poseStack);
// 应用 display 缩放
applyScaleTransform(transformType, gunIndex.getTransform().getScale(), poseStack);
// 渲染
gunModel.render(poseStack, stack, transformType, renderType, light, overlay);
```

`applyPositioningNodeTransform` 从定位组路径（如 `thirdPersonHandOriginPath`）反推：逆向遍历 node 链，应用反向旋转和反向位移/16，使定位组落到 poseStack 原点。

---

## 6. 摄像机动画（FOV 缩放 + 视角旋转）

### 6.1 视角级（`applyLevelCameraAnimation`）

`ViewportEvent.ComputeCameraAngles` 事件中：
```java
float aimingProgress = clientPlayerGunOperator.getClientAimingProgress(partialTicks);
float zoom = iGun.getAimingZoom(stack);
float multiplier = 1 - aimingProgress + aimingProgress / (float) Math.sqrt(zoom);
this.applyLevelCameraAnimation(event, stack, multiplier);  // 基类实现：把状态机 camera rotation 乘 multiplier 加到 event
```

效果：开镜时玩家视角整体"拉近"（缩放），配合状态机里记录的摄像机旋转。

### 6.2 手持级（`applyItemInHandCameraAnimation`）

`BeforeRenderHandEvent` 中：
```java
Quaternionf quaternion = MathUtil.multiplyQuaternion(model.getCameraAnimationObject().rotationQuaternion, multiplier);
poseStack.mulPose(quaternion);
model.cleanCameraAnimationTransform();
```

效果：把状态机累积的摄像机旋转叠加到手部渲染的 poseStack（让枪在屏幕里也能"动"）。

---

## 7. 对我们项目的具体落地建议

### 7.1 第一人称正确路线（**不要再 mixin ItemInHandRenderer**）

TACZ 的正确做法：
1. 监听 NeoForge 的 **`RenderHandEvent` / `RenderHand` 事件**（NeoForge 等价 Forge `BeforeRenderHandEvent`），在原版手持渲染**之前**注入。
2. 或直接**保留原版路径**（BEWLR 接管 ItemRenderer 渲染），但**在 `GunItemRenderer.renderByItem` 中**：
   - 推进 GeckoLib 动画
   - **应用 Z 翻转 180° + translate(0,1.5,0)**（基岩版模型上下颠倒）
   - **应用 view-bone 锚点反向变换**（用 GeckoLib 提供的 bone `getWorldPosition()`，在 super 渲染前手动获取需要先 tick 模型）
   - 隐藏模型手臂 bones（已做）

### 7.2 view-bone 锚点（核心机制）

```
- 读取 GeoBone idle_view / iron_view 的 worldPosition() / worldRotation()
- 反向平移：poseStack.translate(ANCHOR.x - view.x, ANCHOR.y - view.y, ANCHOR.z - view.z)
- 反向旋转：poseStack.mulPose(view.worldRotation().invert())
- 渲染：super.renderByItem(...) — bone 的动画 transform 自然应用，view 骨落在屏幕锚点
```

**获取 bone world 位置**：在 `super.renderByItem` 之前**手动让模型计算**：
```java
// 推进 animatable 动画 + 让 model 计算 bone
this.animatable.geoBoneProgress...  // 触发 animation controller
this.geoModel.calculateWorldBones(); // 或 GeoModel.recalculate
GeoBone view = this.geoModel.getBone("idle_view").get();
Vector3f pos = view.getModelSpacePosition();  // 或 worldPosition
```

### 7.3 第三人称动画

短期（无 PlayerAnimator mod）：
- mixin `HumanoidModel` 或 `PlayerRenderer` 的 `setRotationAngles`
- 调 `ModelPart` 的 `xRot/yRot/zRot`：右臂抬起、左臂托枪（视动画）、躯干微倾
- 按 `IGunOperator.getSynAimingProgress()` 在持枪/瞄准间插值

长期：等用户装 PlayerAnimator，再做 mod 兼容层（类似 `PlayerAnimatorCompat`）。

### 7.4 Z 翻转（基岩版模型）

**关键**：`poseStack.translate(0, 1.5, 0)` + `poseStack.mulPose(Axis.ZP.rotationDegrees(180f))`（第一人称）/ `poseStack.scale(-1, -1, 1)`（其他视角）。如果 GeckoLib 4.9 没自动处理，必须手动加。

判断方法：第三人称看枪管朝向——若枪口朝上（反了），需加翻转。

### 7.5 视角补偿

```java
float xRot = player.getViewXRot(partialTick) - Mth.lerp(partialTick, player.xBobO, player.xBob);
float yRot = player.getViewYRot(partialTick) - Mth.lerp(partialTick, player.yBobO, player.yBob);
// 限制最大摆动
xRot = (float) Math.tanh(xRot / 25) * 25;
yRot = (float) Math.tanh(yRot / 25) * 25;
// 写入根骨或 poseStack 微调
```

---

## 8. 文件清单（本次抓取）

- `client/animation/statemachine/GunAnimationConstant.java`
- `client/animation/statemachine/GunAnimationStateContext.java`
- `client/animation/third/InnerThirdPersonManager.java`
- `client/renderer/item/AnimateGeoItemRenderer.java`（基类概述）
- `client/renderer/item/GunItemRendererWrapper.java`（含完整 `renderFirstPerson` 源码）

> 未抓取：`FirstPersonRenderGunEvent.java`、`BedrockGunModel.java`（核心渲染）、`model/functional/MuzzleFlashRender.java`、`compat/playeranimator/PlayerAnimatorCompat.java`——后续按需取。

---

## 9. 一句话总结

> TACZ 的第一人称 = **`BeforeRenderHandEvent` 事件注入** + **view-bone 锚点反向变换** + **基岩版模型 Z 翻转 180°** + **状态机驱动动画** + **`setRenderHand(false)` 关闭模型手**。第三人称 = `PlayerAnimator` mod 优先 + 无则调 `ModelPart` 旋转兜底。
