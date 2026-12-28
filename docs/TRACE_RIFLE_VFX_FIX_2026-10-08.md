# 神性 / 毁灭雕像 VFX 核验（2026-10-08）

资源基准：两枪 `latest_20261007_<inventory hash>`，package fingerprint `2f5461707cb67f5b459e227273b7bab0c60342abec8a88b24af4c6944da08f92`。本记录区分原资源、MC 接入与实机结果；找到资源或看到像素都不代表外观已完整复刻。

## 已修正

- 连续射线从当前渲染枪口开始，保留服务器接受的射线终点。枪口移动后遇到新墙只缩短显示射线。原 beam VS 在世界坐标中展开宽度，故 1 原世界米 = 1 MC 方块，不乘骨架的 38/16 模型比例。
- 神性三处原 Fresnel 透明反射面（80CFFE94 两处、80CFFE91 一处）接入专用 variant 51，保留原 cube mip、采样偏置、法线与视向。未给未知 object channel 填常量。
- 两枪枪口由之前的空原材质层补为神性 5 层、毁灭雕像 7 层。材质以完整原 PS/VS SHA 配对准入，保留原纹理、原 mip、sRGB、sampler、stage 4 与 stage 5 曲线和第一/第三人称归属。
- 毁灭雕像针状层原 VS 的两条基是 `side = view × axis`、`second = side × view`。已纠正曾出现的横向镜像，并把实际生产几何提取为 `NativeTraceMuzzleGeometry`，通过原顶点字节码直接对照。
- 连续附着枪口使用新鲜、同武器、同视角的实际 socket。第一人称映射到当前相机，方向基也随相机转动；不会继续沿用某次射击的旧世界起点。

| 武器 | 原节点 | 视图 | 原材质 | 生产家族 |
| --- | --- | --- | --- | --- |
| 神性 4103414242 | 12 / 16 | 第一 / 第三 | 80CF857A | 1 原圆形遮罩 |
| 神性 | 13 | 第一 | 80CF859C | 4 三纹理扭曲光晕 |
| 神性 | 17 | 第三 | 80CF3E57 | 5 三纹理扭曲光晕 |
| 神性 | 15 | 第三 | 80CF85C7 | 6 四纹理色板/atlas |
| 毁灭雕像 1363238943 | 10 / 14 | 第一 / 第三 | 80CF7ABB | 3 原时钟噪声遮罩 |
| 毁灭雕像 | 12 / 17 | 第一 / 第三 | 80CF873E | 2 两个原空间采样点、视向展开针状 |
| 毁灭雕像 | 11 / 15 | 第一 / 第三 | 80CF7A98 / 80CF7AE1 | 7 方向轴条/atlas |
| 毁灭雕像 | 16 | 第三 | 80CF7AEF | 8 方向轴条/atlas/距离淡出 |

原透明材质的 ONE / INV_SRC_ALPHA 混合保留，不能用通用 SRC_ALPHA additive 或圆片代替。原角度门控可让方向轴条在某些视角完全不可见；实机记录分别统计提交、源可见性、深度通过与实际像素。

## 可复核验证

证据目录：`build/weapon-visual-repair-20261008/beam/`。

- `divinity-cube-original-ps-gpu.json`：原 DXBC 与完整生产 GLSL，108 例，最大 RGB 误差 0.0001774，alpha 误差小于 0.000001。
- 共享 core 合入最终 53/54/55 后已重跑这 108 例，结果保持通过。该报告现在分别记录 wrapper、共享 `destiny2_lens_core.glsl` 和实际展开编译源码的 SHA，并确认运行前后源码未改变；最终指纹与 proof SHA 已同步 `trace-source-delivery-audit.json`。
- `trace-muzzle-original-ps-gpu.json`：圆形、噪声及针状 PS，192 例，最大误差 0.000000954。
- `trace-muzzle-extended-original-ps-gpu.json`：其余光晕、色板与轴条 PS，72 例，最大误差 0.000001193。
- `trace-muzzle-original-vertex-fixtures.json` / `trace-muzzle-production-vertices.json`：直接执行原 Vertex DXBC，以 D3D11 stream output 读取 SV_POSITION，再对照实际生产 Java helper。120 例、480 个顶点；最大世界米误差 0.0000000404。覆盖不同年龄、相机、旋转及非等比源变换。
- `SourceBeamClientSmoke` 已由主代理运行两枪第一/第三人称，共 4 视图通过。逐帧检查实际枪口、原米宽度与墙/接受终点。
- 针状几何修正后的 `SourceTraceMuzzleClientSmoke` 已由主代理重跑，`trace_muzzle` scope 两枪 hip、ADS、third 共 6 案全部通过。结果 `../trace-muzzle-acceptance.json`：307 次成功射击、17 个视图/节点实例；每实例至少 181 次真实提交且都有实际像素/深度通过。当前起点误差最大 8.89e-16 米，源米比例误差 0，使用的 socket 最老 0.13534 秒。修正前的 JVM 仅作诊断，未计入最终验收。
- 本代理仅运行独立 Python / GPU / javac / Java 核验；Gradle、客户端与最终安装由主代理统一执行。

## 保留的 MC 输入与未闭合内容

发射时机采用 MC 成功射击事件，附着到当前动画枪口。源 birth forward、零 emitter 平移/相位及未被 VM 写入的 visibility 使用明确 MC 输入；场景 exposure/atmosphere/ambient 为中性输入，软深度适配为 MC 实际硬深度。源曲线按 11 档 ADS、8 个原随机种子、64 个年龄样本导出，运行时插值。世界射线/枪口的最终显示、原 HDR 色调映射与全局曝光没有同画面对照验收。这些是接入约束，不能宣称原 emitter 的条件分发或场景后处理完全一致。

59E4FF8D 有现有原命名及 MC 消费者证据，绑定成功射击 birth 的 weapon_firing。C891C6DD 在两枪共享的 80CEC379 中是无字节码、无 inputs 的 engine leaf（index 58，offset 21168，namespace 811C9DC5 entry 100），本地没有可执行 producer。神性节点 10/11/14/19/20 仍依赖它，未强填 1，仍列为遗漏。可选 9F03B41A prism 的 owned activation 也未闭合。

神性 80CFFE7E 的 1BB3068B 已解出完整局部 producer：80CEC379 中 F273304A / A61C 反馈，80CFDDE0 → 80D23497 的 local cooldown writer，以及 80CFFE88 → 80D0AEE0 的 parent consumer。两份原插值描述符经适配后在旧原入口实际执行 112 例通过；旧 scheduler 的局部更新顺序也已核对。仍缺两 renderentity 的真实 parent 注册、对象间传播时序及完整本地/远端 barrel lifecycle 接入，因此该层保持关闭。两枪 8-slot 生命周期配置已独立导出，原开火谓词对照与现有 Java gate 复用通过，没有新增未接线生产类。证据与边界见 [DIVINITY_COOLDOWN_SCOPE_AUDIT_2026-10-08.md](DIVINITY_COOLDOWN_SCOPE_AUDIT_2026-10-08.md)。

## 换弹与毁灭雕像灰白外观

手部修正前的 `reload-three-way-audit.json` 直接读取用户 JAR、repo、latest converted，三方两枪动画/runtime 身份一致：神性 1FA0E1A5 → 80A8A395；毁灭雕像 94AEE2AE → 80A8A43C。此结论只排除 selector/打包错配。后续已找到 MC 整臂 idle correction 导致换弹腕肘朝向偏差，修复与实机核验见 `TRACE_RIFLE_ARMS_FIX_2026-10-08.md`；后续手轨修复的动画 SHA 按该文档记录，不能与旧 JAR 快照混为同一版本。

`effigy-material-alpha-audit.json` 核对实际 mesh 归属与 atlas 三角内样本：全部 6 组 opaque mesh 未被 lens 接管，5 组 alpha255 为 100%，主枪身为 99.9992%；剩余 0.0008% 是边缘 cutout。普通枪身选用 NO_TRANSPARENCY。两个 lens 仅绑定原 Transparents 网格，其原 PS 与 installed CB3.x 都为 0，且源 TFX/动态/时钟/object 都不写 CB3，alpha0 additive 为源行为。它们不会通过 alpha 降低底层 opaque RGB 的混合权重。当前没有 alpha 路由证据解释“全枪透明”；源颜色、光照与显示亮度仍需原画面对比，未任意改 alpha 或曝光常数。
