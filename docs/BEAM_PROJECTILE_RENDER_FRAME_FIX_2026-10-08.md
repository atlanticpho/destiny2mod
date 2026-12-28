# 射线与纪念实体弹道：渲染帧修复交付

本轮修复的是 MC 展示输入、渲染时序和缺失的原始弹道材质层。原始粒子 VM、贴图、材质公式保留；本轮没有恢复命运 2 的原生发射器调度器，也没有把客户端视觉预测变成伤害判定。

## 已定位原因和修改

1. 连续射线的旧末端来自最近的服务端射击包，只有 20 Hz 更新。旋转视角期间，它会落后于当前画面。现在服务端包只负责确认射线存在和续期；本地玩家的显示末端按当前渲染帧的 `projection * view` 中心射线重新做只读碰撞查询，包含当帧相机/后坐/投影输入。远端玩家仍使用服务端确认末端。服务端命中与伤害路径没有修改。
2. 普通 `GameRenderer` 的 `AFTER_LEVEL` 在本帧手持模型渲染之前，原来此阶段读取的是上一帧手持枪口。普通客户端在 `AFTER_LEVEL` 保存真实世界深度，等本帧动画后的 `muzzle_flash` 挂点捕获后绘制第一人称射线，再恢复手部的清空深度；枪模随后绘制并遮挡射线。Iris 的手部顺序相反，当前帧捕获暂存到 `AFTER_LEVEL`，然后用已包含本帧枪模的真实共享深度绘制，不执行清空深度。两条路径都要求 render/world/capture 帧号相等。第三人称维持世界渲染阶段的当前挂点。
3. 原始 ribbon VS 先变换中心，再用**归一化的世界侧向量 × 原始宽度**展开；不能把 38/16 的枪械模型转换倍率再乘一次宽度或世界 UV 距离。现有 ribbon 统一按一原始世界米对应一 MC 方块处理。
4. 纪念的 160 blocks/s 弹体会在一个 20 Hz 间隔走 8 方块。只有固定出生点时，渲染头部会落后整段；只在段起点计算距离淡出还可能把整段误隐藏。现在追加不产生粒子的渲染头部顶点，并把原来的段细分几何，在每段中点计算源淡出。出生时间、原始寿命和曲线不变。
5. 沿视线的 ribbon 叉积会退化；现在只在退化时构造有限的垂直基向量。**没有**放宽原始角度可见性。纪念原有细尾迹仍保留源 `1°..2°` 淡出。

主要实现：`NativeBeamEffects.java`、`NativeProjectileEffects.java`、纯几何 helper `ProjectileVisualGeometry.java`。`NativeWeaponEffects.java` 仅增加当前帧入口及 beam profile 挂点捕获。`ClientTracerStore` 的服务端确认弹体起点保持不可变，转动摄像机不会重新挂接已发射的弹体或拖尾。

## 纪念遗漏的原始资源层

资源来自最新已安装源包快照，指纹 `2f5461707cb67f5b459e227273b7bab0c60342abec8a88b24af4c6944da08f92`：

`weapon_4230965989 / barrel 80CF0FB5 -> entity 80A6C234 -> sequence 80CF1128`

| 原始节点 | 粒子 | 材质 | 程序 | 生产模式 |
|---|---|---|---|---|
| 0 | 80A6C816 | 80A6CA6F | 源程序保持原值 | 原 mode6 细尾迹 |
| 4 | 80A6CA44 | 80A6CA41 | 80A6CA3E | 新 mode9 核心 |

旧 producer 把第二层当作未知 PS/VS 家族遗漏。新 `source_projectile_void_core.py` 通过原始 PS/VS SHA、TFX、混合状态、粒子 schema、六条 float4 记录和 sampler 描述准入，同一源家族可由其他武器直接复用；没有根据武器名称生成仿造弹道。

核心层使用噪声、两个 mask 和 palette，原本没有细尾迹的角度门控。四个源图分别保留 8 / 10 / 10 / 1 个 mip，原 wrap/clamp、sRGB 和 `LOD bias=-0.5` 保留；palette 是源单 mip。8 个源随机种子寿命为约 0.348–0.418 秒，没有乘 MC tick 或模型缩放倍率。

已安装到仓库资源及该武器实际工作台的 `converted/first_person`、`resourcepack`、`package_attempts/eaeca38b458e/resourcepack`，现在两层且 `omitted=[]`。producer 与已安装 beam 描述同时注明本地渲染预测、远端确认末端和原始调度器未解出的边界。

## GPU 采样修复与可复现负对照

本轮检查使用未修改的原始 `80A6CA41_Pixel.bin`，与**实际完整生产** `d2_projectile_effect.fsh` 对照；不是另写近似 shader 自证。

最初扩展梯度测试发现两个具体问题：

- 旧 projectile 独立 checker 把 sampler 的 MaxLOD 错填为 0，常量 UV 无法揭示这个问题。本轮直接按源 sampler 描述打包完整状态，保留全部原始 mip。
- 仅把 D3D 结果读回后翻行，虽然常量 UV 对齐，却改变了 2×2 quad 的粗导数锚点。现在在 D3D fixture VS 中翻 clip-Y，同屏幕位置的 UV 和 quad 均对齐。

逐 Sample 诊断进一步确认 palette 采样一致，主要误差从噪声隐式 trilinear 开始，经过 warp 放大到两个 mask 的导数与 LOD。生产 mode9 增加 `sourceProjectileLinearSample`，按报告 lambda 明确混合原始相邻 mip，并抵消明确准入的 `-0.5` sampler bias 在显式级读取中的重复影响；没有删除 mip、降低各向异性或修改验收阈值。

| 验证 | cases | 最大绝对误差 | 固定阈值 | 结果 |
|---|---:|---:|---:|---|
| 原 mips、预解码线性 float/sRGB + 独立 gradient | 1728 | 7.1525574e-7 | 0.0002 | PASS |
| 生产等同 RGBA8 / 硬件 sRGB 格式 + 独立 gradient | 1728 | 1.9073486e-6 | 0.0002 | PASS |
| 正确 fixture、完整原 mip，撤掉新 helper 的旧隐式采样负对照 | 1728 | 0.08261150 | 0.0002 | FAIL，符合预期 |

8 个种子 × 3 个年龄 × 3 个时钟 × 3 个距离/UV × 4 种梯度 × 2 套图。原贴图有 269 个非零样本，独立 gradient 有 609 个；不是全透明通过。证据在 `build/projectile-frame-repair-20261008/commemoration/void-core-{gpu,hardware-gpu,implicit-baseline}.json`，逐 Sample 诊断在相邻 `diagnostic*` 目录。

复现入口（项目根目录，当前 Python 依赖环境）：

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline'
$env:PYTHONIOENCODING='utf-8'
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/check_projectile_void_core_gpu.py --folder E:/A1/weapons/workbench/4230965989/runs/latest_20261006_4230965989/source/projectile_effects --profile build/projectile-frame-repair-20261008/commemoration/layer_9.json --output build/projectile-frame-repair-20261008/commemoration/void-core-hardware-gpu.json --hardware-srgb
```

加 `--baseline` 可重做旧隐式采样负对照；加 `--diagnostic noise` / `mask_a` / `mask_b` / `palette` 可重做单独采样。诊断 shader 用于定位，完整原 PS 对照才是准入证据。

## Java 几何与真实客户端验收

`tools/weapon_pipeline/check_projectile_frame_geometry.py` 直接编译并运行生产纯 helper，不启动 Gradle 或游戏。2844 帧覆盖 30/60/144/240 FPS 与 10/20 Hz 包输入：当前中心射线最大世界误差 1.21e-5 方块；旧包端点最多落后 11.23 方块；退化基向量有限且垂直；源角度门控保持；8 方块段的 16 个细分中有 15 个通过源距离可见性。证据：`build/projectile-frame-repair-20261008/geometry/receipt.json`。

真实测试入口为 `NativeTraceTrajectorySmoke.tick(mc)`，由 `SourceWeaponClientSmoke` 的 `trace_trajectory` scope 调用。两个追踪步枪使用每渲染帧的转向输入，在同一次持续射击中腰射转瞄准；纪念分开测第一人称腰射和瞄准。断言实际 source-pass FBO 前后像素改变，不以 draw call 代替显示验收。

首轮真实客户端已 PASS，证据：`build/trace-trajectory-client-20261008.log`、`build/fallen-client-smoke/trace-trajectory-acceptance.json`。

| case | 同帧枪口/实时瞄向帧 | 最远旧包端点偏差 | 实际显示证据 |
|---|---:|---:|---|
| 神性，转向 hip→ADS | 52 / 52 | 1.396 方块 | 源层 FBO 有变化，52 帧真实墙截断 |
| 毁灭雕像，转向 hip→ADS | 87 / 87 | 0.957 方块 | 源层 FBO 有变化，87 帧真实墙截断 |
| 纪念，hip | 11 条真实弹体路径 | 不重新挂接起点 | mode9 改变 33 像素 |
| 纪念，ADS | 15 条真实弹体路径 | 不重新挂接起点 | mode9 改变 754 像素 |

报告包含每个实际渲染样本的 render/world/capture 帧 ID、eye/muzzle/endpoint/wanted/currentRay；同帧 ID 全等，挂点误差及末端越墙误差在浮点精度内。图像保存在 `build/fallen-client-smoke/screenshots/trace-trajectory/`。

### Photon 补验发现的实际时序故障

Photon 首轮实际补验中，服务端射击及动画正常，而第一把神性 `SmokeMetrics.frames=0`，所有显示指标为零。这是实际补验失败，不能用上面的普通客户端通过代替。同名运行日志已被下面的第二次补验覆盖，不把当前文件当作首轮零帧的原始日志。

已检查该客户端实际 Iris `1.8.14-beta.1+mc1.21.1` 类：`MixinLevelRenderer.iris$endLevelRender` 在 `renderLevel RETURN` 前依次调用 `HandRenderer.renderTranslucent`、`finalizeLevelRendering`。因此枪口 capture 先到、NeoForge `AFTER_LEVEL` 后到，旧入口当 `worldFrame==null` 时丢弃捕获，之后又在世界阶段跳过第一人称，造成整条射线零帧。反编译证据位于 `build/photon-audit/decompiled/MixinLevelRenderer.java`（161–163 行）。

`RenderTargets` 接收主目标的 depth texture 并给 Iris FBO 绑定同一纹理；`FinalPassRenderer.renderFinalPass` 关闭 depth 写入，只将最终颜色写入主颜色目标，最后重新绑定主目标。早捕获路径因此保留现有 scene/hand depth，以 `LEQUAL` / color-only 写入绘制射线，不复制或清空已完成的手部深度。相关实际类也保存在同一反编译目录。此结论限定于当前已检查的 Iris 版本，最终显示仍由真实 Photon 补验决定。

生产 `BeamFrameRouting` 同时处理 world→hand 和 hand→world，不以包、上一帧挂点或伪造帧号补齐。直接编译生产 helper 的 `check_beam_frame_routing.py` 已通过 1500 帧 / 3600 次断言，包含两种顺序、重复 capture/stage、缺失手部、跨帧遗留；证据为 `build/projectile-frame-repair-20261008/frame-routing/receipt.json`。真实 smoke 保留全部原断言，并新增 `actual_frame_routing` 统计，要求每个展示帧恰好消费一次当前捕获。修复后的两种模式已完成，结果见下方最终整合状态。

第二次 Photon 实际运行已经通过入口并产生原始层像素：神性三个第一人称节点改变 140 / 583 / 1060 像素；毁灭雕像三个节点改变 8 / 6 / 2 像素。该次运行在第二把毁灭雕像的固定 45-tick 开火窗口失败（同名日志已被最终通过运行替换）：只积累 7 个显示帧、7 次绘制，7 帧挂点/瞄向/碰撞误差均在浮点精度内，未满足原先至少 20 帧的要求。15 次 capture 调用不等于 15 个独立画面，故不能直接据此声称漏绘 8 帧。

本次只延长 fixture 的真实观察窗口：原 45 ticks 完成后继续旋转、真实开火，直到积累 24 帧（给原 20 帧标准留余量），最多延长 1200 个真实 ticks。弹匣不足时使用真实换弹及四弹匣的有限测试备弹；不增加单弹匣容量、不制造包/帧。所有原来的至少 20 帧、像素、同帧、碰撞及释放验收保持。报告新增实际输入 FPS、延长 ticks、独立 capture 帧和世界阶段包超期清理次数，用于区分低 FPS 与入口丢帧；生产超期策略没有为测试放宽。最终保持原阈值通过；实际样本计数见下段。

### 最终整合状态

最终生产 helper 的完整原 PS GPU 验证、普通客户端和 Photon 客户端四项验收均通过。两种模式的枪口/捕获/世界帧一致，实际源层改变 FBO 像素，碰撞终点不越墙；没有降低原来的至少 20 帧门槛。

| 模式 | 神性实时射线帧 | 毁灭雕像实时射线帧 | 纪念腰射核心像素 | 纪念开镜核心像素 |
|---|---:|---:|---:|---:|
| 无光影 | 67 | 88 | 34 | 428 |
| Photon | 49 | 26 | 304 | 504 |

最终回执和截图分别保存在 `build/weapon-followup-delivery-20261008/trace-trajectory-vanilla-acceptance.json`、`trace-trajectory-photon-acceptance.json` 及同名前缀图像目录。Photon 毁灭雕像记录 33 个独立提前捕获帧，其中 7 帧在世界阶段前确认包超期，展示 26 帧；属于原生产包时限，未通过放宽时限掩盖。

`check build verifyGunDataParity` 通过。最终 JAR 验证 113 项实际资源和 14 个运行类，已安装到用户 MC mods 目录，SHA256 `7b7b0430e1f62375c78dfdbf55e801cde966e4f14150fa1df3171b247a4bdded`；旧 JAR 保留备份，最终安装回执为 `build/weapon-followup-delivery-20261008/install-receipt.json`。

保留的边界：原始 emitter scheduler、原软深度场景/完整曝光大气、原 ribbon 点分布未恢复；本地射线端点是明确的 MC 视觉预测；物理弹体与伤害仍由服务端权威推进。以上证据不宣称所有原始射线/弹体程序或全部武器已完成。
