# Photon 逐部件运动历史接通（开发验收中）

本页是 [残影设计](WEAPON_PHOTON_HAND_MOTION_DESIGN_2026-10-11.md) 的生产实现补充。用户已经确认的 Photon 第一人称弓/手臂残影，以及之后观察到的第三人称刀剑残影，仍按视觉失败处理。当前实现不得据 CPU 检查关闭这些问题；主线程安排实际客户端的 GL、视觉与性能验收。

## 本阶段实际接通

- `SourceSwordMeshCache` 的稳定物理 mesh 身份随 resident draw 进入 `SourceSwordMeshRender`；实际 projection × modelView 保存到 world / owner / slot / weapon UUID / mesh / FP-TP 独立历史。保持静态 VBO，不提交第二遍几何。
- `PlayerRenderer.renderHand` 的两次实际 `ModelPart.render` 分别捕获输入 PoseStack 和原 ModelPart 的 `translateAndRotate`。左右臂、袖有各自 mesh 身份；每个原绘制后分别刷新原 BufferSource。字节码确认两次 `render` 前分别调用 `getBuffer`，不会把已结束的 BufferBuilder 交给后一个袖绘制。带子节点的自定义手臂不准入刚性历史。
- `VertexBuffer._drawWithShader` 中，在真实 `ShaderInstance.apply` 之后、`draw` 之前暂时接入私有 RGBA32F motion 附件；`clear` 之前还原，并用 owned scope 的 finally 处理异常。Iris 的 FBO 选择发生于 apply，因此不提前绑定错误 FBO。
- 对实际 Photon solid 顶点/片元源码做配对识别后，顶点保存当前部件的 previous clip；原片元的 alpha/discard/depth 路径同时决定 motion 可见性。输出 previous UV、实际深度和有效标志。原 TAA 的历史采样、夹取和权重保留。
- `composite4` 的真实 sampler/uniform supplier 读取同帧 motion，匹配 closest 像素与深度；未准入的片元继续既有路径。测试只读计数，不主动调用 supplier。
- 共用 `SourceSkinGpu` 使用同次已经捕获的 palette/pose，在原来的一次 compute dispatch 内同时计算 previous clip，写入独立 vec4 SSBO。历史按 world / owner / slot / 武器实例 UUID / mesh / FP-TP 隔离，不从上一位持有者刚写过的共享 VBO 取 previous。仍只上传骨 palette；没有重算骨架、整枪 CPU 上传、第二次 dispatch 或 GPU 回读。
- GPU 顶点消费只准入实际 sequential TRIANGLES、已核角点数与当前 shader 的唯一新增 storage block。仅在实际 OpenGL 4.3 且 vertex storage 能力存在时准入；Iris 最终已转为 core 的实际配对 stages 对本桥新增 storage block 保持至少 GLSL430。按实际最大 binding 数选择本程序的 binding，保存并还原 indexed buffer/range、generic binding、program block mapping，并逐项核还原计数。
- 同帧同 key 出现不同姿态/palette，或同 key 的后续 prepared draw 未能进入已准入 shader 时，锁存该帧不向 composite 提供 motion；其他后续有效 draw 不能重新启用这一帧。避免之前已经写出的 motion 像素残留被误用。次帧也不能借冲突姿态，随后两个连续无歧义帧恢复。

本实现无枪名或 gunId 白名单。Ticuu 只是复现样本；gunId / 实例 UUID 只作历史隔离身份。

| 共用入口 | 自动适用范围 | 当前边界 |
| --- | --- | --- |
| `SourceSwordMeshRender` + `SourceSwordMeshCache` | 所有准入的第一人称枪、第三人称刀剑和世界枪常驻刚性部件 | 非发光、已识别 Photon solid 契约 |
| `SourceSkinGpu` | 所有使用该 LBS compute 的 GPU 蒙皮 mesh，含三弓实际蒙皮部件及后续同路径模型 | 同上；实际 sequential TRIANGLES / GL43 vertex storage |
| `RenderHelper` + `PlayerRenderer.renderHand` | 共用第一人称枪渲染中的左右标准手臂，各自历史 | 已识别 solid；其他 shader 的透明袖、层级自定义手臂保留开放 |

## 附件与生命周期门禁

原 Photon solid 只有 location 0、1 输出。追加 location 7 前，运行时仍必须满足：实际 `GL_MAX_DRAW_BUFFERS` 和 `GL_MAX_COLOR_ATTACHMENTS` 至少 8；真实 draw FBO 非默认且开启深度测试/写入；slot 7 的原附件为空、draw buffer 为空且其他输出未映射它；viewport 与原主目标尺寸一致；接入后 FBO 完整。所有不支持条件保留原绘制。

每次 owned draw 保存并恢复 draw buffer 全表、slot 7 附件、该附件 blend enable 与 color mask，检查读 FBO / read buffer 没有变化。没有改变 blend function/equation 或原 attachment 0/1。清空 motion 使用私有清理 FBO，恢复 DRAW FBO、scissor 和 color mask；不改 READ FBO。纹理每帧首次实际准入时清空，分辨率/世界变化或资源重载时销毁重建并清空历史。

同帧重复相同姿态不推进 previous；不同姿态冲突、帧缺失、实例切换、slot 切换、FP/TP 切换与资源更换均不可借用其他对象历史。实现只上传逐 draw 4×4 矩阵，不进行 GPU 同步回读。

## 已执行检查与当前边界

独立生产 `javac` 已通过。`tools/weapon_pipeline/test_weapon_owned_motion.py` 对实际加载包的完整 include 展开、真实 Iris JCPP、其 bundled GLSL parser 和独立逐部件历史执行 449 条 CPU 断言，通过，包含同帧歧义姿态导致次帧也失效、随后两帧正常姿态才恢复的断言。回执：`build/weapon-repair-20261011/owned-motion-preparation/checks-receipt.json`。单独 JVM 无 NeoForge loader，直接调用完整 Iris transform 的失败保留于编号日志；没有伪造平台 singleton 去获得成功。

GPU 接通后的独立生产 javac 通过；加入最终 GLSL storage 契约后的最新 CPU 回归为 **897 条通过**，含上面 449 条、完整 skin vertex/compute 的真实 bundled AST 解析、跨持有者/实例/mesh/slot/视角隔离、原 LBS influence 前帧投影数学、同帧冲突的全帧锁存和 prepared 后被 shader 拒绝时的恢复。新回执：`build/weapon-repair-20261011/owned-motion-preparation/gpu-final-checks/checks-receipt.json`，先前 889 条回执另存编号文件。GL 链接和视觉仍须实际客户端，不能由 AST 通过推导。

实际来源：`photon_v1.3a + Clrwl_1.0.5.zip`，SHA256 `7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`；Iris `1.8.14-beta.1+mc1.21.1`，SHA256 `60d5f8bf52f25e9986440f4a4270a6bd986d9cff994510e1108ac1547063b314`。没有改光影包或用户配置。

首轮实际 Photon 短场失败记录保留于 `build/weapon-pipe02-20261011/bow-owned-photon-first/runtime.log:5506`：新增 sampler 在 `ProgramBuilder.begin RETURN` 过早分配纹理单元，导致 Iris 随后的默认 sampler 抛出 `Texture unit 0 is already used`，自动退回 VanillaRenderingPipeline。wrapper 已因实际光影未启用拒绝通过；这次不是 Photon 验收成功。修正仅将 motion sampler / available uniform 延至 `ProgramBuilder.build HEAD`，让 Iris 的默认与其他原 sampler 先分配，再用其 `addDynamicSampler` 自动分配剩余单元，不固定猜测 unit。当前实际 Iris 字节码确认此位置早于 `buildUniforms` 和 `samplers.build`；修正后独立 javac 通过，待重跑实机。

第二轮 sampler 修正后实际 Photon 保持启用、私有刚性/臂路径有实际 draw/composite 消费且还原失败为 0；但并行开发测试源码变化使 wrapper 拒绝全清单一致性，保留为诊断而非最终验收。第三轮 GPU 版本在 `bow-owned-photon-third/runtime.log:5521` 遭驱动拒绝 `entities_alpha.vsh:283 unexpected BUFFER`，光影自动关闭，已记录失败。实际 Iris compatibility→core 路由保留 GLSL400；源码的 extension 与 CPU AST 通过不足以证明最终 driver storage 契约。现仅对包含本桥新增 storage block 的完整 program，在 Iris `patchVanilla RETURN` 统一将其配对 stage 保持至少 GLSL430，并移除本桥已不需要的预转换 extension；仍保留原 core/profile 转换、无武器或 program 名称特判。新增 test-only GL source dump 在最终 `GlStateManager.glShaderSource` 只读保存实际字符串，供下一轮解释驱动输入，正式包不包含该 mixin。

本轮按用户要求只跑 Photon：使用原 `bow_cycle` 的 Ticuu `jump_ads`；无光影未补跑，不沿用历史回执作本次验收。随后按实际结果核三弓/刀剑、重载/resize、模型 resident upload、palette/compute 与帧耗时。`SourceBowCycleClientSmoke` 的 `owned_motion` / `owned_motion_delta` 包含配对 shader 名、真实 arm/FP/world draw 与 valid draw、真实 composite 消费、附件还原失败数。必须实际确认 `restores_failed=0`、GL 错误为 0，并看截图，不能由行为断言代替。

GPU skin 的 previous vertex 路径已接入，实际覆盖必须由 `skin_draws` / `valid_skin_draws` / 原 dispatch 与 palette、previous palette、resident upload、CPU deformation、readback 计数和截图核实；下述第四轮已确认实际 GL/数据通路，但视觉仍失败。尚未覆盖 CPU 变形网格、透明/发光枪层、采用其他 shader 的袖、层级自定义手臂、TAAU 或未识别 shaderpack。第二客户端/公网多人尚未验收。

第三轮实际短场 `build/weapon-pipe02-20261011/bow-owned-photon-third/` 保留 **FAIL**：最终 Iris/Mojang GL 编译的 `entities_alpha.vsh` 在 283 行拒绝新增 `buffer` 声明，Iris 自动关闭光影。行为脚本随后结束不等于 Photon 成功，wrapper 因实际未启用 Photon 拒绝；本轮生产／开发源码均未漂移，用户配置未修改且测试配置精确恢复。需要修正真实最终 shader 的版本／storage 契约并重新验收，不能仅凭 JCPP/AST 检查推断驱动编译通过。


## 第四轮真实 GPU 短场：数据通路通过，残影视觉仍开放

`build/weapon-pipe02-20261011/bow-owned-photon-fourth/` 对应最新 897 条 CPU 回归和冻结源码。实际保留 Photon、GL 错误为 0；最终 GL source dump 的 storage stage 为 `#version 430 core`，实际驱动接受新增 SSBO。Ticuu `jump_ads` 行为 PASS，但 `02-weapon_3260753130-jump_ads-released.png` 仍可见弓左侧淡历史轮廓，**视觉 FAIL_OPEN，不能关闭 GHOST**。该反馈优先于行为 PASS。

实际增量：`skin_draws=49`、`valid_skin_draws=47`、`gpu_dispatches=49`、`gpu_palette_uploads=49`、`gpu_previous_palette_uploads=47`、previous palette 24064 bytes、previous vertices 72756、GPU readback 0；`valid_arm_draws=1644`、`valid_fp_mesh_draws=3334`（包含 skin，不能全部称 rigid）、owned draws/附件恢复均 5005、恢复失败 0、CPU deformation 0。实际 composite supplier 有效调用 411 次。帧间隔 p50 16.7882 ms、p95 20.2023 ms、p99 43.8251 ms、max 210.4464 ms；不能据单个长帧判定残影原因。原日志、截图、temporal JSON 和失败轮记录均保留。

stage2 ADS 267 个观察帧的 GPU dispatch/valid skin 增量为 0，并非现已证实的缓存旁路：当前 `SourceSwordMeshCache.queue` 命中缓存仍携带 preparation，实际 draw 每次调用 prepare。该样本唯一 `mesh_80d05ef8_0_skin` 有 382 positions/1548 corners，为原 `source_part_flags=16385 (0x4001)` 的弦部件，原 ADS bit4 准入会隐藏它；实际大块弓体和两臂段为 `0x4005` rigid 部件。必须保持原可见性，不为增加 GPU 计数强行显示隐藏部件。这个样本事实不是生产武器特判。

当前计数证明 shared rigid/arm/GPU draw、sampler 和资源还原已经接通，**composite supplier 调用不证明任何特定像素的 depth match 或最终 previousUV 消费**。下一闭合点是仅开发期捕获真实 composite program 绑定的 motion/depth 和实际分支结果，区分本帧 owned 像素的投影/深度问题，以及旧武器让出后背景像素的 disocclusion 历史。当前没有前帧 owned 覆盖/深度的显露区域拒绝，仍保留 Photon 原历史夹取与权重；这只是明确覆盖边界，尚未凭像素数据证明它就是截图根因。不得因此放宽 depth witness、关闭 TAA 或删透明层。


## 下一次共用像素见证的最小开发实现（设计，尚未执行）

本批保持生产与开发测试源码冻结，先完成既定三弓、三剑、材质和统一安装。以下是保留的具体入口，不是新的验收或根因结论。

1. 仅在 `src/gameTest` 增加专用 witness/mixin 与显式测试 JVM property；正式 jar 审计必须同时排除类和 mixin JSON。沿用原 `bow_cycle` 输入，在释放前后各捕获指定相邻帧；开发捕获帧单独标注并排除正常性能分布。不能按 gunId 控制生产逻辑，测试武器只作为复现样本。
2. 实际 Iris `Program.use()` 字节码顺序为 `glUseProgram → uniforms.update → samplers.update → images.update`，RETURN 可读取真实已绑定 sampler unit 和 texture id。`CompositeRenderer` 先绑定 pass FBO，再 `Program.use`，再应用 blend/customUniforms，最后调用 `net.irisshaders.iris.pathways.FullScreenQuadRenderer.renderQuad()`。因此临时 MRT 的最终接入/恢复应在该实际 `renderQuad` 的 HEAD/RETURN（并确保异常 finally），而不是依赖全局 `Program.unbind`；后者不是每个 pass 结束都调用。
3. 在现有 test-only 最终 `GlStateManager.glShaderSource` 入口，仅识别实际包含本桥完整 consumer 的 composite fragment，并保存改前/改后字节 SHA。新增临时诊断输出保存 `d2WeaponHandHistoryUv` 的**实际执行分支与返回 previousUV**：owned 深度匹配 / root fallback / native fallback。保留原 result、bloom、history sampling、夹取、alpha/TAA 权重、原 draw 和纹理，不增加第二次武器绘制。必须确认新增 location 在原 shader 输出、真实 FBO 附件及 drawBuffers 都为空，能力不足则测试明确拒绝，不抢占槽位。
4. 指定帧的原 composite draw 执行后，将诊断 RGBA32F、实际绑定的私有 motion RGBA32F 和真实 `depthtex0` 复制到开发专用 pixel-pack buffer；必要时同点保存真实已解析 history color，用于核背景残留来源。保存并逐项恢复 FBO、drawBuffers、每附件 blend/mask、active texture/原绑定、pack buffer 与 pack 参数。用 fence 后续零超时轮询，完成后再 map/落盘；禁止 `glFinish`、同步等待或每帧抓取。生产继续零 GPU readback。
5. 离线报告每个捕获帧的原 frame/stage/age、viewport、Photon/Iris SHA、最终 source SHA、program/FBO、available 实际 uniform、sampler unit/texture id、owned 有效像素数、最近深度匹配数、真实 owned 分支像素数、previousUV 有限/越界数及前后图。对比本帧 owned 区和前帧 owned 让出的背景区，才能分辨 motion/深度契约与 disocclusion 问题。当前 supplier 次数不得作为实际分支数，截图也不得单独决定新增 history rejection。

以上见证的目的仅为定位。无论哪一分支被确认有缺口，后续修复仍必须作用于共用 owner/mesh/arm/GPU 契约；不能改成逐枪例外、随意扩大深度容差，或改变用户 TAA/光影配置来得到通过截图。


## 最终三弓 18 场 Photon：只读数据审计与保留失败边界

最终运行目录 `build/weapon-pipe02-20261011/bow-owned-photon-final/`：三弓各 6 个原输入场景，18/18 行为 PASS，实际 Photon 开启、GL 错误 0、生产和开发测试文件在运行期间均未变化，用户配置未改且 disposable 配置精确还原。对应生产清单 SHA256 为 `e3be72573682869b02fa988f6fce5c331ea0751b87e851979c8c4311c2df5cca`；测试清单 SHA256 为 `feb653c011f3427b5de19248e0af04ff9107d3e6692abd2bc41b40afc29f0fb4`。此轮没有补跑无光影。

独立只读回执：`build/weapon-pipe02-20261011/bow-owned-photon-final/read-only-motion-audit.json`，SHA256 `07d3cdbd4a7ec80fd402a4647366b7e29a7481797a865c15cd077094f7ce03bf`。审计通过 AST 只加载安装脚本的 `sha/read/audit_bow_gpu` 函数定义，没有执行其顶层构建/安装代码，也未修改 src、tests、installer 或 tools。

| 实际样本 | 行为场景 | 有效 GPU skin draw | 前帧顶点数 | 初次/切换常驻上传 | 最短实际稳定窗口 |
| --- | ---: | ---: | ---: | ---: | ---: |
| weapon_3260753130 | 6 | 700 | 1,083,600 | 10 | 81 帧 |
| weapon_720351794 | 6 | 4,486 | 284,478,222 | 9 | 81 帧 |
| weapon_814876685 | 6 | 8,284 | 274,625,376 | 13 | 81 帧 |

18 案 summary 增量合计：原 compute dispatch / 原 palette upload 均 13,528；前帧 palette upload 13,470、15,806,592 bytes；前帧顶点 560,187,198。有效 arm draw 45,316，有效 FP mesh draw 107,722（含 13,470 skin，刚性余项 94,252）；world mesh 本轮为 0。owned draw 与实际附件恢复均为 153,314，恢复失败和 GPU readback 均 0，实际记录 CPU deformation 0。常驻上传共 32 次、269,289 顶点；所有场景 stage2 age≥8 的观察段均找到至少 81 帧完全不增加 resident uploads/vertices 的连续窗口，这些段的连续上传增长帧数均为 0。它证明被测稳定段没有逐帧整枪上传，不延伸为所有模型/所有材质路径的性能保证。

原安装函数的 exact-delta 门禁有一条真实审计失败，保留于独立回执：最后 `weapon_814876685 / overdraw_ads` 的 case summary 在 frame 11411 / stage3 age6，最终 detail 顶层在 frame 11412 / stage0 age0 重写，多出一个实际渲染帧。detail 的最后观察帧仍是 11411，其完整累计 motion counters 与 summary **逐项相同**，两份 summary 的 counter 基线也完全相同；607 帧/606 间隔数组未变。当前 fixture 在 case 完成后 `next(0) / write(RUNNING)`，结束时 `write(PASS)` 又更新 detail 顶层，造成该差异。不能悄悄改原记录使其相等。本次独立审计记录了原函数 17 PASS / 1 timestamp mismatch，并独立核实第18案已保存观察帧中的 GPU/稳定窗口通过；最终安装门禁如何严格接纳这个尾帧需由主线程审计处理。

主线程查看的三张 `jump_ads-released` 仍均有历史轮廓，继续 **visual FAIL_OPEN**，记录指纹如下：

- `02-weapon_3260753130-jump_ads-released.png`：`4c41539c53d7d9f6cca8a868d7209156bb3095f7545535a7401945a0709cfeed`
- `08-weapon_720351794-jump_ads-released.png`：`1e526c281cbb1e7d49739c95ad1a6ffb542172d786e1c92d13c92c6ae4f6c868`
- `14-weapon_814876685-jump_ads-released.png`：`2e4327372d2cb3e1f806fea19c24c38afbc9fc7898037d570ec6d0158e08c534`

PNG 路径均在该最终目录的 `screenshots/`。这里不声称手臂所有层残影已清除，不声称已测远端玩家或公网延迟；真实 composite supplier 调用 11,329 次仍只是 supplier 次数，不是像素 depth-match 或 previousUV 分支见证。前述像素级定位计划继续开放，不能用 18 场行为通过覆盖用户视觉失败。


尾帧边界另已提取为仅 build 中的无顶层副作用纯函数 `build/weapon-pipe02-20261011/bow_temporal_boundary_audit.py`（SHA256 `a2958e1d158cfc5c63b18374b6a4939a81066a1994b2317827413acbf5c7af9e`）。`temporal-boundary-readonly-checks.json` 对真实18案得到17项精确一致、1项严格结束尾帧，并拒绝11种无效边界，包括非最终案、跨两帧、阶段/年龄错误、最后观察counter不等、baseline漂移、计数回退、帧统计变化、shader元数据变化、新GL恢复失败或GPU回读。这份独立校验不是安装执行，也没有替换原18案或失败日志。后续若仅开发测试变化导致整份测试清单更新，应使用新的最终18标签和对应指纹重新验收；本节旧清单证据保留，不自动迁移为新源码通过。


## 最终第二轮三弓 18 场：当前开发测试清单重新验收

`build/weapon-pipe02-20261011/bow-owned-photon-final-second/` 已完成新一轮三弓各6案：18/18行为 PASS、实际 Photon 保持启用、GL错误0。生产清单仍为 `e3be72573682869b02fa988f6fce5c331ea0751b87e851979c8c4311c2df5cca`；本轮开发测试清单为 `93cb90790c1c6faa370ce2848014b17d6dc4ab13b3154a59c6512b3c2112d217`，只读审计逐项核对当前273个src/gameTest文件与该清单完全一致。运行期间生产和测试源码未变，临时配置精确恢复，用户配置未修改。旧final轮目录及所有失败记录保留。

新独立回执为该目录 `read-only-motion-audit.json`，SHA256 `69100352c3db7b575dc298b0cd4b854cda9e39b9c2522c9632501b3ecedfb100`。逐案调用固定SHA `a2958e1d158cfc5c63b18374b6a4939a81066a1994b2317827413acbf5c7af9e` 的只读boundary helper，结果17案精确counter一致、最后1案满足前述严格最终write(PASS)晚一帧边界；未修改原回执、源码、测试、安装器或工具，也未运行Gradle。

18案累计实际GPU dispatch与原palette upload均13,471，前帧palette upload/有效skin draw均13,420，previous palette共15,769,088 bytes、previous vertices共559,404,249。有效标准arm draw45,352；有效FP mesh draw107,744，包含skin13,420，刚性余项94,324。owned draw和附件恢复均153,383、恢复失败0，GPU回读0、实际记录CPU deformation0。常驻上传累计72次/440,559顶点，但18案的stage2 age≥8观察段均找到至少80帧resident upload/vertices不增长的连续窗口，连续上传增长帧数均0。初次/换光照等缓存建立不能等同逐帧上传，也不能由一个稳定窗口扩展为所有未测模型保证。

真实composite supplier有效调用11,338次，仍不是逐像素depth-match/previousUV分支证明。该轮证据说明当前同一生产与开发测试清单下的行为和共用GPU/rigid/arm接口通路通过，**不覆盖此前已确认的三弓残影视觉FAIL_OPEN，不宣布手臂所有层已清、不宣布远端/公网或无光影已验收**。新三张`jump_ads-released`位于本轮`screenshots/`，供主线程再次视觉核验；本次只读数据审计没有以行为PASS替换视觉结论：

- `02-weapon_3260753130-jump_ads-released.png`：`839fb29b6a905a795867b393ac6329d07c13f5c933d1e213d2db1e3c06420a11`
- `08-weapon_720351794-jump_ads-released.png`：`b281bdfd20e3524540af1466c4627a5fa40fdcd03f70f79bf7e591556a2f6743`
- `14-weapon_814876685-jump_ads-released.png`：`86f7685c6f9e70ebc31c3604a6597249a755297e0894c6a27f900c1a1e5bc636`

此处仅登记验收回执；正式构建、包内容验证与最终安装仍由续修交付文档记录，不能从本段推断新包已安装或运行中的游戏已加载。

## 本轮正式安装回执

2026-10-11 18:06:30（UTC+8）已备份安装正式包 `d117f9e17bc5423454fb371192c8ff0cf7dccf0b425573a11531522b99bfc20f`，协议19；本页最终实机范围与未完成边界保持。正式 check build verifyGunDataParity、逐字节核包与安装见 [本轮续修交付](WEAPON_PIPE02_AND_FOLLOWUP_2026-10-11.md) 及 `build/weapon-pipe02-20261011/install-acceptance.json`。需完全退出并重启游戏；未声称运行中会话已加载。
