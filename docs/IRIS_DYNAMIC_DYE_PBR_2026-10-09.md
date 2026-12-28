# Iris 原动态染色材质生产链

柏尔古希亚之夜在 Iris 下静止的原因是 `NativeGearRenderer.select` 在 shader pack 分支直接返回原 RenderType。已上传的 `MaterialSet.dynamicMaterial` 只有非 Iris 的原 Gear shader 消费，Iris 只能拿到首次 CPU 合成的颜色／法线／材质快照。该着色器的已解原时间输出包括 `DetailDiffuseTransform`、`PrimaryMaterialParams`、`PrimaryWornAlbedoTint`；它不是仅发光颜色变化，不能用 additive/EYES 层替代。

## 本轮生产修复

- 新 `NativeDynamicDyePbr` 在 Iris 材质选择前运行原 63 个 float4 scope 和原 recipes。私有 FBO 三输出写入同一已发布颜色、`_n`、`_s` GL texture ID；只提交一个全屏三角形，不再次提交枪械顶点。最终 hand/entity 渲染、光照和光影 PBR 仍由 Iris 执行。
- MRT shader 复用原 `destiny2_native_dye.glsl` 与 `destiny2_native_gbuffer.glsl`，包括原细节采样、磨损、材质和发光打包。未覆盖图块逐字节保留初次合成的颜色、法线和 `_s`；`SkinApplier` 上传三个不可变 fallback，避免输出附件成为输入采样器。
- 每个唯一 MaterialSet 同帧只生产一次，原 fields 未变时跳过。无 CPU 逐帧 2K 合成、无每帧纹理分配、无贴图 ID 或 Iris holder 重建。纹理自身没有 mip 时不额外分配；若实际已有 level 1／mip 链，更新 level 0 后刷新该链。
- 所有 TextureManager 输入／输出 ID 先解析再进入 raw GL scope，避免懒加载破坏纹理状态缓存。生产器保存并恢复读／写 FBO、program、VAO、viewport、逐附件 blend/mask、depth/cull/scissor/sRGB/discard、texture/sampler bindings 等；不调用 RenderTarget.bindWrite，因此不改变 Iris main-bound 标记。
- 同名新 MaterialSet 或输出 GL ID 变化时不接受旧 frame/fields 命中。纹理释放前删私有 FBO；资源重载重置 producer program/entries。

## 已执行验证与边界

`tools/weapon_pipeline/check_dynamic_dye_pbr_gpu.py` 在真实 GPU 上编译当前生产 MRT shader，比较 96 组已保存的原始 DXBC 输出；RGBA8 颜色、法线、材质字节最大误差 **0**，未覆盖区域字节误差 **0**。同一组输出 GL IDs 下，原 Java 时间表达式以 0、0.25、0.5、1、2 秒驱动柏尔古希亚之夜，颜色输出发生变化，未凭空要求其法线或 `_s` 也变化。报告 `build/dynamic-dye-pbr-20261009/gpu-report.json`。

定向 javac 编译生产五类与两份客户端 fixture 通过。没有在本子任务执行 Gradle、Minecraft 或安装 JAR。

客户端入口沿用 `sourceSmokeScope=dyes`，加 `-Ddestiny2mod.dyePbrOnly=true`，只检查受托／纪念的柏尔古希亚之夜原 UI 安装及实际 renderer。Iris 模式断言原时间 fields 与 GPU 贴图 CRC 都变化、三贴图 IDs 稳定，以及现存 Iris holder 借用的确为这两个 `_n/_s`。同步贴图回读仅存在于 gameTest；生产无 readback。该实机测试、资源重载后的消费者验证和性能数据仍待根任务执行，不能用离线 GPU 结果冒充 Iris 实机验收。

测试 ID 复审纠正：`1392919471` 是受托，原 fixture 的 `4248569242` 实际是遗产；本轮改为 `4230965989`（纪念）。此前以第二个 ID 记录的运行结果不能声称覆盖纪念。

追加 `destiny2mod.source-dye-pbr-smoke.mixins.json` 测试包围实际 `update`，运行参数为 `-PdyePbrOnly -PsourceSmokeScope=dyes -PsourceSmokeMixin=destiny2mod.source-dye-pbr-smoke.mixins.json`。两个实际武器各取 120 帧真正更新，记录 CPU 提交耗时和非阻塞 GL timestamp GPU 区间的 mean／p50／p95／max。全部贴图 CRC 回读均在采样前；GL 和缓存状态快照也在计时外，不能把该烟测的整帧 FPS 当作无观测开销的生产 FPS。

每个计时更新同时逐项比较读／写 FBO、GL program、VAO、viewport、polygon mode、depth/cull/scissor/sRGB/discard、三附件 blend/mask、16 单元 texture/sampler，以及 Mojang `TEXTURES` 缓存、RenderSystem sampler、Iris 注入的 program/FBO 缓存和实际 pipeline `isMainBound`。首枪另执行保留三贴图 ID 的 producer clear／实际渲染重建，再调用一次 `Minecraft.reloadResourcePacks()`（F3T 对应入口），要求同原资源 key 的新 MaterialSet 与实际更新、正确现存 Iris companions。追加三份 test-only Java 编译通过，结果仍待根任务运行填写；没有改动已冻结生产路径。

独立 `dynamicEmission`、未解原 view 输入、其他枪身动态特效不归并到本修复完成范围；本轮只接通 `dynamicMaterial` 的原数据生产路径。

## 根任务实际客户端与安装结果

Photon实际运行 `feedback-bergusia-photon` 已通过受托和纪念两案。每案120次真正更新，240次GL/Mojang/Iris状态完全恢复；颜色与材质GPU CRC随原时间fields变化，三贴图ID不变，实际Iris holder借用正确的n/s。受托CPU mean/p95为0.118/0.175ms、GPU为0.222/0.249ms；纪念CPU为0.058/0.083ms、GPU为0.201/0.255ms。贴图回读和状态检查不计入计时区间。

实际保留贴图ID的生产器重建及F3T资源重载后，同原资源key重新合成并由Iris正确消费。客户端回执 `build/bow-business-repair-20261009/feedback-bergusia-photon/actual-client-receipt.json`；正式构建、安装指纹见 `WEAPON_USER_RETEST_FIXES_2026-10-09.md`。上文子任务“待根任务”现已由这次实际验收补齐，不代表与命运2所有场景像素完全等价。
