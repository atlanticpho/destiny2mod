# 特效弹道共用性能修复（2026-10-09）

2026-10-09 用户实机确认：“弹道性能问题已测试修复”。PERF-01按该反馈关闭。新反馈的手持枪械性能问题独立记为PERF-04；本报告的弹道压力场景没有覆盖持枪渲染，不用于否定该反馈。

## 范围与原问题

本轮处理当前新版资源的普通原生弹道、HDR 发光，以及神性／毁灭雕像射线的共用渲染路径。人物、枪械的光影拖影仍开放，不能以本轮性能测试通过将 GHOST-01／SHADER-02 关闭。

实际基线显示，64 条活动路径时普通弹道每帧最多约 1027 次 VBO 绘制，射线每帧 512 次；部分源表达式在每个轨迹点或细分段重复递归计算，射线临时分配约 18 MiB／帧。HDR 还重复生成及上传同一批几何，并对整屏复制深度、模糊、复合。

## 已接入的共用修复

- `NativeProjectileBatch`／`NativeBeamBatch` 只合并连续相同材质层，不跨层全局重排。每个粒子／射线段通过 RGBA32F 参数纹理携带完整 float32 源参数；实际 UV1 整数索引与 `texelFetch` 相连。批次 VBO 和参数缓冲复用。
- 普通弹道的颜色与 HDR 复用同一份已上传几何。原来 `endBatch` 对单粒子内部 quad 的距离排序也保留，避免合批改变透明混合。
- 普通弹道的同帧、同 track 时钟表达式只计算一次。射线只缓存经 AST 证明不依赖纵向位置的表达式，按 beam／layer／frame 失效；纵向动态输入继续使用原运算器及原采样点。
- HDR 只读借用主深度，特殊目标保留复制回退；有可靠投影时仅处理包含全部几何、扩张 32 像素的区域。清除前后帧区域并集，包括两个模糊中间目标，避免移动／收缩留下旧光。
- 参数上传保存、隔离并恢复 `GL_UNPACK_*`／PBO 状态。第一版漏掉此隔离导致部分特效消失，已拒绝该结果并修复；最终验收要求所有可见案例实际产生 FBO 像素，完整遮挡案例为零。

没有减少原生层、源粒子预算、quad 数或采样 mip，也没有修改源 fragment 的材质计算体。512 源绘制预算、路径上限、出生时序、碰撞路径均延续原实现；64 活动路径不等于取消既有预算后同时画出所有路径的全部层。

## 验证与指标

客户端运行于 MC 1.21.1／NeoForge 21.1.233／Java 21。无光影和实际 Photon＋Clrwl 各运行修复前后相同的 21 个场景：6 个代表性 profile × 1／16／64 活动路径，空载，以及两项完整石墙遮挡。通过实际包入口向当前生产渲染器送入可控压力，不声称这是单把武器的自然射速。

测量绕过预热截图／读回阶段，记录实际渲染线程提交耗时、ThreadMXBean 分配与真实 VBO 绘制。**这些 CPU 指标不是 GPU timestamp，也不是 FPS 提升倍数**。所有可见探针必须非零，两项完全遮挡探针必须为零，GL 错误必须为零。用户光影包、用户配置未修改，测试仅临时使用并精确恢复独立测试目录配置，未关闭 TAA 隐藏拖影。

64 路可控并发的原生特效提交均值（单位 ms／帧）：

| 资源族／武器 | 无光影 CPU 原→现 | Photon CPU 原→现 | Photon 实际绘制 原→现 | Photon 分配 MiB 原→现 |
|---|---:|---:|---:|---:|
| 普通 ribbon／billboard | 5.08 → 0.97 | 4.53 → 1.17 | 1027.0 → 105.4 | 2.49 → 1.22 |
| 救赎之握 atlas | 3.88 → 0.40 | 3.93 → 0.56 | 1027.0 → 5.0 | 2.34 → 0.88 |
| 无时辩解 | 15.45 → 1.51 | 14.28 → 1.61 | 1027.0 → 80.8 | 17.28 → 1.77 |
| 纪念 | 12.94 → 1.48 | 12.43 → 1.80 | 1021.8 → 139.7 | 13.49 → 1.80 |
| 神性射线 | 17.24 → 3.06 | 17.66 → 3.18 | 512.0 → 10.0 | 18.57 → 3.40 |
| 毁灭雕像射线 | 17.52 → 3.59 | 17.04 → 3.73 | 512.0 → 10.0 | 18.28 → 4.08 |

修复前后两种模式各 21 场景通过严格可见／遮挡检查，最终 GL 错误均为 0。当前测试分辨率 1280×720；单卡场景均值不代表所有 GPU、分辨率或近距离高覆盖率的帧率保证。
射线与 atlas 的高并发 quad 数均维持每帧 512；ribbon 的帧均 quad 受真实帧采样相位影响，精确源几何和原单粒子内部排序未减少。

独立保真检查：

- 当前 34 个 projectile profiles、64 层、mode 1–10、136 个 GPU 场景，真实参数纹理／batch VS 与同一当前材质的 uniform 传参版本最大绝对误差 `1.907e-6`；包括 8 变种、时钟、年龄、混合顺序、源 PNG mip 和不透明深度。
- 两个 beam profiles、12 层、mode 0–2、20 个 GPU 场景，最大 HDR 绝对误差 `3.052e-5`，约一个 float32 ULP，满足逐像素绝对／相对容差；包含距离、导数／LOD、参数行、叠加顺序与遮挡。
- 真实 Java 源表达式缓存合同：68 个原变体，815,616 个浮点分量逐位一致；203,904 次调用中 161,568 次命中，跨帧失效通过。
- HDR 区域合同：576 连续移动／收缩／屏外／奇数尺寸帧，11,695,959 个分量零差异、零残留。该项是区域数学与 Java helper 检查，不能替代上述实际客户端测试。

未使用旧导出途径或旧导出资产作对照。GPU uniform 版本只用于同一当前 fragment 的传参保真检查，并非第二套运行时导出逻辑。

## 测试中发现并修复的独立计时问题

`SuperClient.remaining` 原先直接从权威剩余值减去客户端时间差。MC `ClientPacketListener.handleSetTime` 可以回调本地世界时间；当权威剩余值为 0、时间回退时，原公式反而返回正值，使已结束的超能临时显示为激活。现在权威零值始终为零，正值倒计时限制在最后同步值内，并避免长时间差的 int 截断溢出。真实客户端准备阶段执行 11 项该生产函数的反射合同，仍保留全程中性超能断言。未关闭生产技能或放宽场景验收。

## 回执与重现

- 对照：`build/projectile-perf-20261009/{photon,vanilla}-comparison.json`。
- 实际客户端：`build/fallen-client-smoke/source-projectile-perf-runtime/{baseline,fixed}-{photon,vanilla}/acceptance.json`；各目录含截图与 FBO 前后探针。
- GPU：`build/projectile-perf-20261009/native-{projectile,beam}-batch-gpu.json`。
- Java／区域：`beam-uniform-cache-contract.json`、`hdr-region-contract/receipt.json`。
- 安装：`build/projectile-perf-20261009/install-acceptance.json`；构建与目标 JAR 校验 SHA，旧安装 JAR 保留备份，开发测试类／mixin 不进入交付 JAR。

真实客户端命令：`./gradlew.bat runSourceProjectilePerfClientSmoke -PgameTests -PprojectilePerfLabel=fixed -PprojectilePerfIris`；移除 `-PprojectilePerfIris` 运行无光影场景。比较工具为 `tools/test/compare_source_projectile_perf.py`，两套 GPU 工具为 `tools/test/check_native_{projectile,beam}_batch_gpu.py`。

## 仍未关闭的拖影

目前 Photon TAA 缺少前帧深度一致性拒绝，也未消费人物对象／骨骼速度；现有第一人称枪体 root 修正无法覆盖第三人称人物。源码发现可复用 `colortex14` 另一物理 backing 中的前帧半分辨率不透明深度，避免新建整屏拷贝，但它包含 hand 哨兵，不能冒充完整前帧 `depthtex0`；同深度骨骼和透明层运动仍需要额外信号。

这属于源码诊断与待实现方案，**本轮没有将其打包成已修拖影**。具体接点和限制见 `build/actor-temporal-diagnostic-20261009/SHARED_TEMPORAL_REPAIR_PLAN.md`。当前磁盘配置的运动模糊默认关闭，不能将它当作全部残影的解释。仍需人物与枪械的同帧 TAA 前后及真实运动输入验收。
