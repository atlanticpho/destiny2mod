# Photon 第一人称逐部件运动历史：实现接点审查

状态：**只读设计补充，未实现、未验收，不能据此关闭残影**。本轮已按用户新反馈复现 Photon 弓和手臂残影；实际失败、截图与时域计数以 [根排查记录](WEAPON_PHOTON_BOW_GHOSTING_2026-10-11.md) 为准。为保持当前 SWORD/挽歌交付稳定，本设计未修改任何生产渲染代码，也未改变 TAA、光影或透明/发光层。

## 现有补偿已运行，但覆盖范围不足

短场景 `bow-temporal-photon` 的实际 `composite4` 已绑定桥接矩阵 supplier：patched/registration累计值=1/1，当前案例开始前已完成注册，案例增量为0/0；frame428的released截图时capture=383、实际有效uniform读取381，最终写回JSON的frame429累计值为384/382。观察279帧的 capture frame 与 render frame 全部相同。常规帧间隔 p50=17.1463 ms、p95=19.8243 ms，released 截图仍有多重弓轮廓。不能再以“整个补丁未启用”解释本次失败，也不能由包含测试截图停顿的帧间隔统计宣称 GPU 性能是唯一根因。

`FirstPersonRenderGunEvent` 在 `gunModel.render()` 前调用 `IrisWeaponTemporalBridge.capture()`，只保存实际 hand pose × root 的 clip 矩阵。`WeaponHandTemporalState` 对相邻帧保存 `previousClip × inverse(currentClip)`，这能描述同一个刚体坐标系的变化，却没有逐子骨/蒙皮历史。

当前缇可模型的主体多数刚性网格位于 `root → native_4a0810c4`，左右手是独立 root 子骨，另有挂 root 的加权网格。当前 `weapon_3260753130_native.animation.json` 的19条原动画全部包含主体子骨及左右手的位移/旋转/缩放，root 通道数为0。因此缺口包含原动画内整把弓的运动，并不限于细小弓弦形变。第三人称本次未实测。

## 实际 Iris 与 Photon API 证据

核查对象为本次测试实际安装的 `build/fallen-client-smoke/mods/iris-neoforge-1.8.14-beta.1+mc1.21.1.jar`，SHA256 `60d5f8bf52f25e9986440f4a4270a6bd986d9cff994510e1108ac1547063b314`。以下来自该 JAR 的当前 `javap` 与 class 常量审查，不依赖历史反编译输出：

- `IrisVertexFormats.ENTITY` 提供现行 position/color/UV/light/normal、entity ID、midUV、tangent。没有现成 `previousPosition`/`at_velocity` 属性；`MatrixUniforms.Previous` 是相机矩阵历史，不能视为逐实体、逐骨骼速度接口。对该 JAR 的相关字符串检查也未发现独立实体速度 ABI；此结论只限当前 Iris 版本。
- `TransformPatcher.patchVanilla(...)` 是现有 entity/hand 顶点、片元源的变换入口。若增加输出，应在匹配的实际源上保留严格结构准入，不按文件名假定任意光影兼容。
- `CommonUniforms.addDynamicUniforms(DynamicUniformHolder, FogMode)` 可沿真实 holder 注册动态输入。`DynamicUniformHolder.uniformMatrix(String, Supplier<Matrix4fc>, ValueUpdateNotifier)` 可供逐 draw 数据使用；实际 `ProgramUniforms.update()` 每次 apply 都先更新 dynamic 列表，之后才按 tick/frame 门控。不能把逐 mesh 变化误放进 `PER_FRAME`，否则同帧后续部件可能沿用第一部件的矩阵。
- `ProgramBuilder.addDynamicSampler(IntSupplier, String...)` 和 `ProgramSamplers.Builder` 是现成 sampler 接口，纹理单元应由 Iris 分配，不能硬编码占用用户光影单元。`ExtendedShader` 构造时实际创建 `ProgramUniforms.Builder`、`ProgramSamplers.Builder`，执行传入的 uniform/sampler consumer 后再 build。
- `GlFramebuffer` 现有 `addColorAttachment(int,int)`、`drawBuffers(int[])`、`getColorAttachment(int)`、`getId()`。这些 API 只提供接点，不替代对实际附件/绘制目标/viewport/独立 blend 状态和恢复顺序的验证。

当前测试实际加载的是 **`photon_v1.3a + Clrwl_1.0.5.zip`**，由短案 `actual_iris_program_metadata.shaderpack` 直接观察，ZIP SHA256 `7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`。不能用测试退出后恢复的 `iris.properties` 推断该轮实际包。本设计初稿曾据恢复配置误记为基础包，现已撤回并对实际加载 ZIP 重读相关源字节。

实际 Clrwl 包中 `gbuffers_hand` 为 GLSL400；共享 solid fragment 的输出 location 为0、1，RENDERTARGETS 为1或1,2。`composite4` 的原 TAA 从 closest depth 与相机重投影推导 velocity，并从 colortex5 读取历史。当前整枪根补丁只更换这一重投影坐标来源。相关源 SHA256：

| 实际加载 ZIP 内文件 | SHA256 |
| --- | --- |
| `shaders/world0/gbuffers_hand.vsh` | `ca902f79e75c53e7e02fad79966cd250f9d3c0867493a0cd18ea41e7c80baaf2` |
| `shaders/world0/gbuffers_hand.fsh` | `9585a5cac7e9c76f05b7835fd8a918c4c985066ccf7f79eaeec44f2b33d6db5c` |
| `shaders/program/gbuffers_all_solid.vsh` | `7e83813943d9b1fdc35af8abf1e1d6956db2913d35a30168516facdadef7d41b` |
| `shaders/program/gbuffers_all_solid.fsh` | `9ff3f873baf0d651b15aad100af3275b1a745d11fe6aeb37aad6aa94b97285da` |
| `shaders/program/c4_taa_exposure.fsh` | `4d6eae868403a472776a1c393b98a9161fb5aae781bbd3cc1e843f836fd1cba6` |

核查回执 `build/bow-current-20261011/temporal-diagnostic/loaded-shaderpack-source-audit.json` 保存实际包身份与上述路径字节。五个文件与未加载基础包恰好相同，因此这些明确输出/重投影语句的结论保持；该比对不证明完整 include 展开、配置或两包所有功能相同。

## 最小共同实现路径（尚未生产接入）

建议让原有 hand draw 在同一次深度/alpha 测试中写入独立 motion MRT 纹理，在 TAA 的 closest 位置读取同帧实际部件的 previous UV。保留原历史夹取、权重与 TAA；不以删除图层或关闭 TAA 代替正确运动历史。

| 对象 | 已有接点 | 需要补充的历史 |
| --- | --- | --- |
| 刚性网格 | `SourceSwordMeshCache.queue()` → `SourceSwordMeshRender.enqueue()/Draw/draw()` 已保存实际逐 mesh pose、modelView、projection | 用稳定 mesh/cache 身份及实际武器实例保存相邻帧矩阵；不能用随 light/材质缓存状态变动的 VBO ID 当唯一物理身份。保留常驻顶点，只更新逐 draw 矩阵 |
| GPU 蒙皮 | `BedrockPolyMesh.queueSkin()` → `SourceSkinGpu.update()` → `source_skin.comp` 已有一次 GPU 预处理与真实 bone palette | GPU 端保存前一帧实际 posed positions，双 history buffer 按物理 mesh/owner/帧只换一次；本次原 compute 同时写当前 history，顶点阶段读取 previous 数据。CPU 仍只上传 palette；不得逐帧上传整枪，也不得同步读回顶点 |
| 左右手臂 | `LeftHandRender`/`RightHandRender` → `RenderHelper.renderFirstPersonArm()`，每臂已有真实 `GunHandRenderContext.buffers().endBatch()` | 每臂独立历史，并在各自实际 flush 期间提供对应矩阵；需核 vanilla ModelPart 内部变换，必要时在最终 ModelPart 消费处捕获，不能用弓主体矩阵代表手臂 |
| TAA 消费 | 既有 `PhotonHandTemporalPatch`/`IrisWeaponTemporalUniformMixin` 识别的 `composite4` | 新 sampler 读取同帧 motion，匹配实际 closest 像素、hand depth、jitter/历史 UV 约定后替换坐标来源；保留原 TAA 算法 |

MRT 应增加专用 texture，不能偷用现有 colortex 或修改用户光影文件。必须核实可用 output location/附件、尺寸变化、shader reload、owner scope、深度与每附件 blend 状态；不能只因当前源有两个输出便宣称所有模式都有可用位置。只在真实 owned hand draw 生命周期内写入，其他对象不得复用上一件武器的 motion。

不能把 `imageStore` 当作免附件的等价捷径：没有额外严格同步与可见性协议时，晚深度测试拒绝的遮挡片元仍可能污染 motion；强行 early fragment tests 也可能改变原 alpha/discard 深度语义。同一次 MRT 深度/alpha 通过的 fragment 输出更符合现有消费者的可见性要求。

## 尚需解决与验收的边界

GPU previous 数据如何以附加属性/缓冲输入接入当前 Iris shader、实际 MRT 准入与还原、CPU 蒙皮/不支持格式的回退、独立手臂内部姿态、透明且在 Iris finalize 后绘制的动态层，均尚未实现。不能以仅修刚性弓主体宣布全手臂与所有图层完成。

历史必须按 world/player/weapon UUID/slot/model/mesh 身份管理，在资源重载、维度/视角切换、销毁、非连续帧或不一致重复 draw 时失效。同帧 emission 与 body 的重复使用不能把“本帧”错误覆盖成“上帧”。

正式接入后需要无光影/Photon 实际输入回归、独立视觉验收，以及常驻 VBO 上传量、GPU palette/compute 次数、重复动画求值与帧耗时回归。实际诊断不能主动调用 `enabled()` 伪造消费计数；不能仅以行为断言 PASS 宣布无残影。当前第三人称、第二客户端和公网延迟仍未覆盖。
