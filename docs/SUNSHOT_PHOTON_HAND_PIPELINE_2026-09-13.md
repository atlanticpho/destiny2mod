# Sunshot / Photon 手持绘制排查与最小修复

日期：2026-09-13。先读了 `修改记录.md` 顶部第四十一轮及 `docs/PENDING_FIXES.md`。

本轮只改武器绘制、一个可选 Iris mixin、离线检查工具；动作、动画资源、材质贴图、总修改记录、Minecraft 实例均未改动。**没有启动 Minecraft，也没有生成或部署新整包 JAR。**

## 结论及验证边界

已修复源码中两个可确认的管线问题：

1. 第一人称枪械、配件和枪口等绘制错误地写入世界缓冲，无法保证在手部矩阵有效期间刷出。
2. Sunshot 透明材质被当作不透明手持物调度，因而在 Photon 的 `gbuffers_hand` 中失去正确透明合成。

这两点与用户报告的幽灵枪及透明部件异常吻合。**只能报告代码级修复和离线验证通过，不能据此宣称实机视觉问题已全部消失。**

原有 `eyes` 开火／冷却／瞄具叠加发光是第三个问题：Iris 的 eyes shader override 不识别手部阶段，仍选择 `ENTITIES_EYES → gbuffers_spidereyes`。本轮保留该通道及原贴图，没有改成 cutout、信标或全局禁用发光。其 Photon 亮度、黑底、合成顺序仍需后续独立处理；**透明底色进入正确阶段不等于 eyes 发光已修复。**

## 实际依赖证据

实际实例：`E:\minecraft\.minecraft\versions\1.21.1-NeoForge_21.1.233`。

- Iris：`mods/iris-neoforge-1.8.14-beta.1+mc1.21.1.jar`，SHA-256 `60d5f8bf52f25e9986440f4a4270a6bd986d9cff994510e1108ac1547063b314`。
- Photon：`shaderpacks/photon_v1.3a.zip`，SHA-256 `00047baa38e710314fbfaae33d95eca08f5133a881b77ed51215e8a502d5eee4`。
- 只读查看实例配置也确认 `enableShaders=true`、`shaderPack=photon_v1.3a.zip`。**运行时代码不读取这些配置，不根据包名选择路径。**
- NeoForge 21.1.233 合并源码：`build/moddev/artifacts/neoforge-21.1.233-sources.jar`。

使用 `javap -c -p` 检查实际 JAR，并用本地 Vineflower 阅读对应类。可复现证据工具：`tools/audit_photon_hand_pipeline.py`；输出在 `build/photon-audit/evidence/`，包含类字节码、Photon 程序和来源哈希。

| 实际代码 | 事实与影响 |
|---|---|
| Iris `HandRenderer.setupGlState` | 建立手部投影，包含 Z×0.125，并设置独立手部 ModelView；离开阶段恢复世界投影。 |
| `HandRenderer.renderSolid` / `renderTranslucent` | 给 `ItemInHandRenderer` 传入自己的 `FullyBufferedMultiBufferSource`，与 Minecraft 世界缓冲不是同一对象。 |
| `FullyBufferedMultiBufferSource.endBatch(RenderType)` | 字节码只有 `return`。原有按材质 flush 不能刷新 Iris 世界缓冲里的枪械。 |
| NeoForge `ItemInHandRenderer.renderHandsWithItems` | 先调用 `ClientHooks.renderSpecificFirstPersonHand` 发事件，之后才调用 `renderArmWithItem`。 |
| Iris `MixinItemInHandRenderer.iris$skipTranslucentHands` | 过滤发生在 `renderArmWithItem`。自定义枪械在之前的事件里已绘制并取消原版，因此绕过了 Iris 的阶段过滤。 |
| `HandRenderer.isHandTranslucent` | 原实现只检查 `BlockItem` 的方块 RenderType；非方块枪械始终 false，和 Sunshot 的 `surface.translucent=true` 无关。 |
| Iris `MixinGameRenderer.iris$overrideEntityTranslucentShader` | 活跃手部阶段中，solid 选择 `HAND_CUTOUT_DIFFUSE`，translucent 才选择 `HAND_WATER_DIFFUSE`。仅声明透明 RenderType 并不够。 |
| Iris `MixinLevelRenderer` | solid hand 在 `beginTranslucents` 前；translucent hand 在世界渲染尾部、`finalizeLevelRendering` 前。 |
| Photon `shaders.properties` | `blend.gbuffers_hand=off`，但 `blend.gbuffers_hand_water.colortex13=ONE ONE_MINUS_SRC_ALPHA ONE ONE_MINUS_SRC_ALPHA`。单看全局 `blend=off` 会漏掉逐附件混合配置。 |
| Photon `gbuffers_all_translucent.fsh` | 非水面分支输出 `RENDERTARGETS: 13`，使用透明合成。它自身有 alpha<0.1 discard；本修复没有新增 alpha 裁剪，也不把发光换成 cutout。 |
| Iris `MixinGameRenderer.iris$overrideEntityEyesShader` | 不检查 `HandRenderer.isActive`，选择 `ENTITIES_EYES`，是尚未解决的独立发光问题。 |

“双手持遍数”本身是 Iris 正常流程，不能无条件跳过第二次调用。现在在旧的 `FP_DRAWN_FRAME` 去重之前按真实 Iris `isActive/isRenderingSolid` 过滤，Sunshot 的第一次 solid 事件只取消原版、不消费帧号，允许随后 translucent 事件绘制一次。其它枪在 solid 绘制，副手透明物品触发的额外 translucent 事件不会再画它。

## 改动文件

- `client/render/GunHandRenderContext.java`：私有手部 BufferSource，模型和全部 delegate 共享；退出 scope 前 flush。每个 RenderType 有自己的 ByteBufferBuilder，避免网格/发光切换时关闭仍被立方体持有的 consumer。底层内存按同帧峰值复用，避免纹理动画／资源重载使缓存无界增长。
- `client/render/IrisGunHandCompat.java`：只读真实 Iris 手持状态；不缓存启用状态、不读配置文件。Sunshot 按精确枪械 ID 识别，避免扩大到所有实体和物品。
- `mixin/client/IrisGunHandRendererMixin.java` + `destiny2mod.mixins.json`：可选 `@Pseudo` mixin，让 Iris 把 Sunshot 识别为透明手持物。没有安装 Iris 时目标不存在，普通路径保留。
- `client/event/FirstPersonRenderGunEvent.java`：错误阶段在帧号去重前返回；枪械渲染包在私有 buffer scope 内，矩阵和枪械全局状态恢复前完成 flush。
- 下列文件仅把原来的世界 `bufferSource()` 获取替换为 `GunHandRenderContext.buffers()`：
  `BedrockModel`、`BedrockAttachmentModel`、`BedrockPolyMesh`、`MuzzleFlashRender`、`AttachmentRender`、`LeftHandRender`、`RightHandRender`、`TextShowRender`、`RenderHelper.renderFirstPersonArm`。
  scope 外仍返回原世界 buffer，所以第三人称、掉落物和 GUI 的原有路径不受此替换影响。

Java 文件均位于 `src/main/java/com/atlanticpho/destiny2mod/`。

## 离线验证

运行：

```powershell
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/audit_photon_hand_pipeline.py
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/tests/run_photon_hand_checks.py
```

- 实际 Iris 方法签名、世界单材质 flush no-op、NeoForge 事件顺序、Photon 透明附件混合检查：PASS。
- 13 个武器相关 Java 文件使用项目现有编译依赖、JDK21 独立编译：PASS。输出隔离在 `build/photon-audit/checks`，不混入生产构建。
- `GunHandBufferChecks`：真实 `MultiBufferSource` / `BufferBuilder` / `ByteBufferBuilder` + 生产 `GunHandRenderContext`；仅 RenderType 静态游戏注册边界和 GPU draw 用隔离 fixture 替代。验证材质切换后旧 consumer 仍可写、嵌套 delegate 不提前 flush、每帧恰好提交一次、内存跨帧复用、delegate 抛错后不残留 scope/几何：PASS。
- 修改范围 `git diff --check`：PASS。
- Gradle `compileJava --offline` 在编译任务前失败：本机 JDK `PipeImpl` 创建回环连接时报 `Invalid argument: connect / Unable to establish loopback connection`。这是构建进程连接失败，不是 Java 编译错误；本轮未声称 Gradle build 成功。

## 下次允许实机验证时

验证 Photon 开/关及切换、Sunshot 腰射/ADS/射击/冷却/换弹、高低帧率转身、切枪、F3+T；另外验证副手拿透明方块时 Sunshot 与其它枪都只出现一次。观察玻璃/瞄具底色与发光分别是否正确。完整测试需包含 Complementary、无光影及第三人称，尤其检查 Sunshot 整枪进入 late hand 后的深度和运动表现。

eyes 叠加通道保留未决项。不要把这份文档或测试结果改写成“所有 Photon 特效已修复”。
