# Photon / Iris 武器手部时间重投影兼容，2026-10-09

## 结论与范围

本项针对玩家报告的“开启 Photon 后所有枪体边缘拖影”。问题不依赖命运 2 染色器换色。已从实际安装的 Iris 与 Photon 找到独立的相机重投影合同冲突，并实现有界的运行时兼容；没有关闭 TAA，没有修改光影包或用户配置。

本文件记录源合同、实现、CPU 检查和主线程最新实机验收。CPU 检查通过不能代替实机验收，也不表示所有光影包或每根变形骨骼已支持。

另一个已确认的问题是整枪因存在枪口火光 profile 被划入 translucent hand pass。那会让不透明枪体错过 opaque / deferred 时序，由共用 hand pass 修复处理。本文件不把该问题与 TAA 重投影合并，也不使用 `depthtex1` 的写入顺序作为 TAA 分类的证据。

## 实际源合同

- Iris：`iris-neoforge-1.8.14-beta.1+mc1.21.1.jar`，SHA-256 `60d5f8bf52f25e9986440f4a4270a6bd986d9cff994510e1108ac1547063b314`。
- 用户 Photon + Clrwl 包：SHA-256 `7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`。
- 开发目录纯 Photon 包：SHA-256 `00047baa38e710314fbfaae33d95eca08f5133a881b77ed51215e8a502d5eee4`。
- 两包 `world0/composite4.fsh` 的本项 include 展开源码一致，展开 SHA-256 `e63e7b65c6e40e8f029877e5341ce568993f364992b60f6b8a60afa88777a6ae`。这里只说明这一个消费程序一致，不代表整包内容一致。

`program/c4_taa_exposure.fsh` 275–297 行，从 `depthtex0` 取五点最近深度，用 `closest.z < hand_depth` 识别手部，按下式读取 `colortex5` 历史：

```glsl
closest_view  = screen_to_view_space(closest, false, is_lod);
closest_scene = view_to_scene_space(closest_view);
hand          = closest.z < hand_depth;
velocity      = closest.xy - reproject_scene_space(closest_scene, hand, is_lod).xy;
previous_uv   = uv - velocity;
```

`include/utility/space_conversion.glsl` 156–172 行，在 `hand=true` 时仅取消相机平移，仍使用上一帧世界相机旋转：

```glsl
camera_offset = hand ? vec3(0.0) : cameraPosition - previousCameraPosition;
previous_pos  = transform(gbufferPreviousModelView, scene_pos + camera_offset);
previous_pos  = project_and_divide(previous_projection_matrix, previous_pos);
```

对跟随相机而保持屏幕姿态的枪体，这个世界相机旋转并不是正确的物体运动。相机固定枪体的前后根矩阵相等时，正确历史位置不应因世界相机 yaw 变化而移动。以 2560×1369、世界垂直 FOV 70°、单帧 yaw 1° 的数值例子，原式预测屏幕中心约 17.06 像素的横向历史偏差；根矩阵重投影为 0。这是公式反例，不是从用户截图测量出的实际拖影宽度。邻域 clipping 会限制最终可见误差。

第一人称枪模另有源 hand FOV、ADS 瞳距、源 root pose；它们也需要参与实际投影。把同一个投影缩放改写成 pose XY 缩放，若最终 clip 像素完全不变，则 TAA 输入也完全不变，不能靠这种等价改写修复错误的历史位置。

## 已实现的有界替代

新增 `IrisWeaponTemporalBridge.capture(stack, posed, model)`，由第一人称真实绘制路径在源 FOV、focus / optic 调整完成后，枪体遍历前调用。

```text
C_current  = P_actual_current * MV_actual_current * pose_current * root_current
C_previous = 前一相邻帧同一武器实例保存的 C_current
H          = C_previous * inverse(C_current)
```

保存矩阵均复制，不能被后续 RenderSystem 或骨骼更新改写。`WeaponHandTemporalState` 要求相邻帧、同世界对象、玩家对象、模型对象、root 对象、选中槽位及武器实例 ID；第一帧、切枪、帧不连续、非有限 / 奇异矩阵均失效。重复捕获相同帧相同姿态不推进历史；不同姿态的同帧重复捕获禁用当帧。

Photon 原生分辨率 TAA 的 `colortex5` 是已经 resolve 的历史，并非上一帧原始 jitter 图。当前原式传 `handle_jitter=false`；手部顶点额外加入 `taa_offset * 0.66`。替代按同一 convention 计算：

```text
j = current taa_offset * 0.66
q = H * vec4(current_screen * 2 - 1 - vec3(j, 0), 1)
previous_uv_at_closest = (q.xy / q.w + j) * 0.5 + 0.5
```

先去掉当帧 jitter 计算实际根运动，再加回相同当帧 jitter，使静止 root 的 velocity 精确为 0。不能额外加入 previous jitter，因为这里的历史是已 resolve 的图。源五点最近深度、速度扩展、历史采样、pixel age、blend、clipping 与 bloom 均保留。

变换只在源原本判断 `hand=true`、非 LOD，且本 MOD 当前帧捕获有效时使用；其他像素使用原公式。没有独立 MOD coverage attachment，因此实际可见的非空副手保守禁用兼容，避免将原版副手误套枪体根矩阵。若本 MOD 当帧实际取消了 `OFF_HAND RenderHandEvent`，则记录该取消事件的 frame、world、player，允许根重投影继续使用；不凭 `IGun` 类型猜测副手可见性。仍继承 Photon 自己的 hand-depth 分类边界，不声称新增了逐物体 ID mask。

## 可选 Iris 接口及消费时序

两个新可选 `@Pseudo` mixin，不在可链接签名中引用 Iris 类型：

1. `client.IrisWeaponTemporalSourceMixin`：在 `TransformPatcher.patchComposite` HEAD 替换 fragment 字符串。检测实际展开合同，而非文件名、武器 ID 或候选外观。
2. `client.IrisWeaponTemporalUniformMixin`：在 `ProgramBuilder.begin` RETURN、`build()` 前反射注册 `PER_FRAME` bool 与 matrix supplier。

实际 uniform 名为 `d2WeaponHandTemporal` 和 `d2WeaponHandCurrentToPreviousClip`。未匹配源不注入 uniform；反射缺失安全回退原式。两个反射方法已用实际 installed Iris class 验证签名。

已核 installed Iris 字节码：

- `ShaderPack.lambda$new$8` 先 include 展开，再调用 `JcppProcessor.glslPreprocessSource`；到 `patchComposite` 时条件宏已展开。不能要求输入仍含 `#ifdef TAA`。
- `ProgramBuilder.begin` 编译 / link GLSL 后创建 builder；注册 supplier 不执行 supplier。
- `Program.use()` 先绑定实际 program，随后调用 `ProgramUniforms.update()`。
- `ProgramUniforms.update()` 按 `SystemTimeUniforms.COUNTER` 在该程序当帧首次使用时消费 `PER_FRAME`。
- 本 TAA 程序在 `compositeRenderer.renderAll()` 使用，位于 Iris 手部绘制之后。因而正常 TAA 首次消费晚于同帧 gun capture。实际 GPU uniform 值仍应以运行时 witness 验收，不能仅计数 supplier 调用。

## 兼容边界

- 当前只匹配 traced Photon native-resolution TAA 的精确运算合同。TAA 关闭、TAAU、未知 consumer 或公式改变均不 patch，原字符串保持不变。
- LOD 像素保留原路径。
- 无有效 / 未持久化的武器实例 ID、非第一人称、非当前玩家 camera、非本 MOD 枪均不激活。非空副手只在当帧实际取消其渲染、且 world / player 身份一致时允许激活；可见副手、旧帧取消标记和对象改变仍禁止。根历史不再因副手非空直接清除。
- 捕获的是实际刚体 root 运动，包含投影、瞳距、root recoil / idle 等。独立 finger、bolt、护木等子骨骼变形没有逐骨 motion buffer，不能据此宣称完全解决所有动画重影。此项仍需要覆盖缓冲或逐骨历史才能进一步精确处理。
- 56 个当前枪包 geo 已审，所有 cubes / poly_mesh 均从 `root` 继承。52 个模型其他顶层为 `view/camera/positioning`、3 个只有 `root`、1 个其他顶层为 `camera/views/positioning`，均为空 locator；不能用“只允许一个顶层节点”错误排除这些枪。
- 当前不提供统一适用于所有光影包的 motion API。Iris 公共 API 未提供本项逐武器前后矩阵给任意 TAA consumer 的通用接口；这是可选的已知源合同适配。

## 检查与交付证据

执行：`tools/weapon_pipeline/test_weapon_hand_temporal.py`。

当前通过 **264 项 CPU 检查**，包括 installed Iris 实际 JCPP、两个实际包的正例、TAAU / disabled 或改变公式 / 注释伪合同 / 重复 main 等负例；非交换投影与 root 变换的 60 点历史投影验证、jitter 静止零速度、帧 / 对象 / ID 失效与防止外部矩阵改写。新增 14 项实际副手取消标记的当帧 / world / player 时效、可见副手保护和历史保留检查。

五个新生产 Java 文件 plain `javac --release 21 -proc:none` 编译通过，生产编译 classpath 不需要 Iris。检查脚本为运行原 JCPP 才额外加入 installed Iris 与其只读提取的 jcpp 依赖。

证据位于 `build/weapon-hand-temporal-20261009/`：

- `checks-receipt.json`：源文件和实际包 hash、检查结果。
- `checks.log`：检查输出。
- `*.expanded.glsl / *.jcpp.glsl / *.patched.glsl`：实际 source before / after。
- `root-topology.json`：56 个模型拓扑。
- `*.javap.txt`：实际 installed Iris 消费和预处理字节码。

源合同和数值专项只使用 CPU。后续主线程已运行下列 Minecraft 实测；未写用户光影包或配置。

## 主线程实机结果，2026-10-09，副手取消入口接通前

本节保留副手取消入口接通前的实机记录，对应 `build/fallen-client-smoke/weapon-hand-temporal-runtime/fixed-before-offhand-cancellation/acceptance.json`。实际启用的是上述用户 Photon + Clrwl 包，TAA / PBR / POM 开启，`status=PASS`，GL 错误为 0；测试临时配置完整恢复。最新取消入口重跑见文末，不能混用两轮计数。

覆盖六种场景：原厂无时辩解、原厂纪念、原厂烈日弹丸、山巅、纪念安装柏尔古希亚之夜、纪念加原版玻璃副手。

| 场景 | 实际枪体 solid 绘制数 | 实际枪体 late 绘制数 | GPU temporal=true 观察数 | GPU temporal=false 观察数 |
| --- | ---: | ---: | ---: | ---: |
| `weapon_1594120904-factory` | 2572 | 0 | 337 | 1 |
| `weapon_4230965989-factory` | 424 | 0 | 401 | 7 |
| `weapon_2907129557-factory` | 4696 | 0 | 390 | 5 |
| `mountaintop-factory` | 465 | 0 | 404 | 6 |
| `weapon_4230965989-bergusian` | 417 | 0 | 411 | 6 |
| `weapon_4230965989-factory-glass-offhand` | 396 | 0 | 0 | 396 |

GPU witness 在实际 Iris `Program.use()` 返回后，用 GL 查询 active uniform bool / matrix，没有调用 `enabled()` 伪造“已消费”证据。六场景中 stale capture frame、启用状态下 GPU matrix 不匹配、非空副手误启用均为 0。每个场景首个源枪体帧的 GPU bool 均为 false，后续普通场景启用；玻璃副手的 396 次消费全部保持 false，但枪体 solid pass 仍正常。

这证实了三个运行合同：枪体没有继续被整个推入晚手部 pass；新重投影 uniform 真正被 TAA 使用；其值来自当前帧捕获，切换 / 首帧 / 非空副手保护实际生效。

已查看现存 baseline / fixed 的纪念原厂 `tick-044.png`：固定版枪体白色侧板、枪体轮廓和部件边缘更清晰，基线图有更明显的横向模糊 / 重叠边。该对照同时包含 solid pass 修正和 root TAA 修正，不能从这一对截图分离二者各自的改善比例；截图也没有给出完整连续移动的残影时间量化。

因此当前结论为：**本轮共用渲染与 Photon rigid-root TAA 合同修复已实机接通，并观察到边缘改善**。不把全用户报告标记为视觉关闭；receipt 的 `full_user_reported_ghosting_visually_closed` 保持 false。剩余独立骨骼 / 特效运动、其他光影包、TAAU 和非空副手的精确覆盖仍按上面的边界处理。

随后发现本 MOD 在实际 `OFF_HAND RenderHandEvent` 分支已经取消副手绘制，前述“只要非空就禁用”的判断过严。新增 `IrisWeaponTemporalBridge.markOffhandSuppressed()`，仅由该实际取消分支调用；`offhandSuppressedThisFrame()` 与 `offhandSuppressedFrame()` 为只读 witness。该小修生产编译及 264 项 CPU 检查通过。上表保留小修前结果，取消入口的实际事件和 GPU uniform 重跑另列于文末。

## 首轮山巅黑色回归及发光覆盖修复

首轮整枪 solid / temporal GPU 合同虽通过，但山巅原厂 `tick-040.png` 和 `tick-073.png` 的主体变黑，只有灯仍可见，不能把该轮合同通过当作完整材质验收。失败截图和 receipt 已保存在 `build/fallen-client-smoke/weapon-hand-temporal-runtime/fixed-before-source-surface-route/`；后续覆盖修复、取消入口修复和最终隔离重跑分别保存，最终主证据为文末 `fixed-isolated/`。

山巅现存源 E 贴图为 2048×2048，包含 **2,507,014 个 RGB 为零、alpha 非零的像素**。这些像素承担了原基色覆盖，不能作为独立发光表面的覆盖。Iris 的 EYES 路由使用 Photon `gbuffers_spidereyes`，其 blend / alphaTest 配置均为 off；默认 `USE_SEPARATE_ENTITY_DRAWS` 分支使用 `gbuffers_all_translucent.fsh`，输出到 **colortex13 色彩附件**。因此原发光贴图的黑色覆盖会进入光影颜色合成，不能依赖 Minecraft 原始 additive blending 自动忽略黑色。

这里不把 colortex13 描述为 packed GBuffer，也不从两个 GL framebuffer ID 不同直接推断附件语义。另一个未启用 separate-entity 的源分支才使用 all-solid 的 packed GBuffer 路径。实际源码两条分支均有片元 alpha discard：all-translucent 在 `fragment_color.a < 0.1` 时 discard；all-solid 在 `base_color.a < 0.1` 时 discard。修复利用这个共同合同，让没有发光颜色的像素不产生独立发光覆盖。

新增 `EmissionCoverageTextures`，仅在 **本 MOD 第一人称绘制 + Iris active + solid hand pass** 为静态资源 E 贴图创建运行时派生贴图。只把 RGB 全零像素改为零覆盖；有颜色像素的 RGBA 逐位保留，没有把整枪发光层关闭，也没有修改源材质、PBR 或光影包文件。运行时动态 E 贴图、晚手部效果、第三人称和世界刀剑路径不改。

派生过程在后台解码一次，render thread 只上传已完成的图像。首次等待使用自有透明占位，避免阻塞热帧或先画一帧黑色覆盖；LRU、reload、未完成任务关闭和 texture release 均只管理自有资源，不释放源 E。`MeshRenderTypes.emissive()` 通过上述有界入口选择覆盖纹理。

`tools/weapon_pipeline/test_emission_coverage.py` 已通过实际生产像素函数、原 E 全部 **4,194,304 像素** 和 10 个边界样本：2,507,014 个黑色非零覆盖被去除；44,559 个有色像素保持完全一致；1,642,731 个原透明黑色像素保持不变。实际 Photon 两条 alpha discard 分支和 blend-off 合同均检查通过，源贴图 / 光影包 SHA 保持不变。两个生产文件 plain javac 通过；专项 receipt 在 `build/weapon-hand-temporal-20261009/coverage/checks-receipt.json`。

发光覆盖修复后的六场景重跑为 PASS、GL 0，已保存到 `fixed-before-offhand-cancellation/`。直接查看该轮山巅原厂腰射 `03-mountaintop-factory-tick-040.png` 和瞄准 `03-mountaintop-factory-tick-073.png`：白红主体、白色灯、红色瞄准发光准星均恢复可见，整枪没有退回 late pass。此处确认黑色回归已消除，并保留前述完整拖影视觉尚未关闭的界限。

## 副手实际取消重跑历史，2026-10-09，GPU / stage 有效但截图有限

本节保留 `build/fallen-client-smoke/weapon-hand-temporal-runtime/fixed/acceptance.json` 的历史结果。六场景 GPU / stage 合同均 PASS，实际用户 Photon + Clrwl、TAA / normal / specular / POM 仍开启，GL 0，临时测试配置完整恢复；没有用关闭 TAA 隐藏缺陷。独立复核随后发现：该轮没有等待异步染色成品实际选中，柏尔古希亚之夜截图仍可能是原厂材质，玻璃副手 `tick-076` 还受超能状态污染。因此该目录仅作为有效的 GPU / pass / 取消事件证据，不能作为完整染色及第一人称视觉验收；最终隔离证据见下一节。

| 场景 | 实际枪体 solid 绘制数 | 实际枪体 late 绘制数 | GPU temporal=true 观察数 | GPU temporal=false 观察数 |
| --- | ---: | ---: | ---: | ---: |
| `weapon_1594120904-factory` | 2549 | 0 | 333 | 5 |
| `weapon_4230965989-factory` | 461 | 0 | 425 | 6 |
| `weapon_2907129557-factory` | 4720 | 0 | 392 | 5 |
| `mountaintop-factory` | 463 | 0 | 402 | 6 |
| `weapon_4230965989-bergusian` | 420 | 0 | 414 | 6 |
| `weapon_4230965989-factory-glass-offhand` | 397 | 0 | 393 | 5 |

玻璃副手场景的 **796 次非空 OFF_HAND RenderHandEvent 全部实际 canceled**，solid 和 translucent 两个回调的取消均由 `LOWEST_receiveCanceled` 观察者记录。对应 **393 次 GPU temporal=true 均有同帧实际取消证据**；`unconfirmed_nonempty_offhand_enabled_observations=0`，即 unsafe 启用为 0。测试同时核对生产只读取消标记的帧号，没有以非空副手物品类型代替实际渲染事件。

该场景不再强制全程 false，因为本轮证明确实没有副手表面被画到屏幕上；可见的非空副手仍保守禁止，隔帧、换 world / player 的取消标记仍不能复用。当前运行场景验证的是“确实取消则可启用”；实际可见副手的保护另由生产条件和 CPU 负例覆盖，不能把本取消场景当作已绘制玻璃表面的视觉测试。

六场景的 enabled stale capture、enabled GPU matrix mismatch、未经取消证实的非空副手启用均为 0，各场景首个源枪体帧仍为 false。已复看该轮 `fixed/03-mountaintop-factory-tick-040.png`，白红主体和灯恢复可见，没有重现首轮整枪黑色回归；这一局部观察不消除上述染色及超能截图污染的限制。

该轮 receipt 保持 `full_user_reported_ghosting_visually_closed=false`，历史截图和保护证据全部保留。

## 最终隔离重跑与已安装交付，2026-10-09

最终主证据：`build/fallen-client-smoke/weapon-hand-temporal-runtime/fixed-isolated/acceptance.json`，已读取确认为 **PASS、GL 0**。本轮仅调整测试 harness：服务器取消超能、清空超能充能并同步；染色场景等待实际 `SourceOpaqueFallback.textureFor` 选中预期 `ClientSkinManager` 成品，校验其 shader 一致后再截图。生产代码没有因重跑改变，TAA 和既有 PBR 设置仍开启。

| 场景 | 实际枪体 solid 绘制数 | 实际枪体 late 绘制数 | GPU temporal=true 观察数 | GPU temporal=false 观察数 |
| --- | ---: | ---: | ---: | ---: |
| `weapon_1594120904-factory` | 2734 | 0 | 361 | 1 |
| `weapon_4230965989-factory` | 451 | 0 | 415 | 6 |
| `weapon_2907129557-factory` | 4636 | 0 | 384 | 12 |
| `mountaintop-factory` | 460 | 0 | 399 | 6 |
| `weapon_4230965989-bergusian` | 1084 | 0 | 1078 | 6 |
| `weapon_4230965989-factory-glass-offhand` | 436 | 0 | 433 | 3 |

六场景共 **3,070 次 GPU temporal=true**。玻璃副手 **872 次实际 OFF_HAND 事件全部取消，433 次 GPU=true 均有同帧取消确认，unsafe=0**；enabled stale capture 和 enabled GPU matrix mismatch 仍为 0。可见副手保护与首帧失效边界不变。

**20 个截图帧**均记录 `actual_super=0`、camera 为 `FIRST_PERSON`、`intended_material_ready=true`。柏尔古希亚之夜的三个截图帧均为 `actual_shader=3650581589`，且派生材质已实际烘焙并被渲染选择，排除了“页面已选但枪体仍原厂”的旧截图问题。

主线程及独立审阅者已查看本轮山巅 `tick-040/073`、柏尔古希亚之夜纪念 `tick-040/073`、玻璃副手纪念 `tick-073`：山巅白红枪体和发光准星恢复，柏尔古希亚之夜实际呈紫色，玻璃副手场景枪体恢复；这些是隔离了超能与染色异步等待后的有限视觉验收。此前黑色回归、保护轮和受污染的历史截图均保留，没有覆盖为成功证据。

主线程报告已安装最终 JAR，SHA-256 为 `fb045cccd44742fa84c7a5203f29cb272970ea2fdbfcc1d24f189e8d8a393cb8`；交付核对包含 479 个资源、180 个 class，总清单 57 个武器 ID。本专项本次仅更新文档，没有改生产或启动新验证。

最终 receipt 仍明确 **`full_user_reported_ghosting_visually_closed=false`**。本轮确认共用 hand pass、实际当前帧根矩阵、实际取消副手、染色成品选择及黑色回归修复已贯通；不扩写为独立子骨骼、所有光影包、TAAU 或全部连续移动残影已完全关闭，前述支持边界继续有效。
