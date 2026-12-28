# 明日之眼原生不透明动态层的 Iris 接入

本项对应旧登记 `TRUTH-01/02` 中的明日之眼，未接入的真相不属于此修复范围。无光影路径仍使用现有原程序；Iris 原先只允许 `source_opaque` variant 31，因而丢弃明日之眼 variant 32/34/33 三层。直接放行原 GGX 末端叠加会重复枪体和光照，不能解决材质缺失。

## 当前原资源

重新读取本机 `E:/SteamLibrary/steamapps/common/Destiny 2`，Steam build **25753312**。当前资源链、包目录指纹和库存来源保存在 `build/eyes-lock-20261010/current-source-proof.json`、`target-material-gpu.json`；没有拿旧导出渲染结果充当当前原资源。

| 原材质 | 原程序 variant | 当前 Pixel DXBC SHA256 | 当前输入原 mip 数量 |
| --- | ---: | --- | --- |
| `80CFB2D2` | 32 | `b59ac7a1ca13bfbbc6d0966ffff5cac58e33b7b21f08486abc9b493cc58f7370` | slot 4/5/6 = 9/9/10 |
| `80CFB974` | 34 | `ab8367175ab76f868f6fb46d386c9f7995965fcbbdfdf7b2e60fabbea4938c69` | slot 4/5/6 = 10/9/9 |
| `80CFB975` | 33 | `fe57fd4d6931ea191aabf42505bde796758d17f7e7831cc6821eded84f190142` | slot 4 = 10 |

原程序、原 TFX 和每级原输入 RGBA8 都有硬校验。`80CEDCE5` 对象图消费的 acquisition / launch 等原生枚举及其当前宿主来源，另见 [EYES_TARGET_EFFECTS_LIFECYCLE_2026-10-10.md](EYES_TARGET_EFFECTS_LIFECYCLE_2026-10-10.md)。本项只验证该对象图的实际材质消费，不用材质颜色变化代替生命周期来源证明。

三层当前原 sampler 均为 filter 21（linear min/mag/mip）、bias −0.5、max anisotropy 1；这组原资源没有 ANISO4 未处理分支。

## 生产路径

`SourceOpaquePbrAtlas` 在武器材质选择时建立独立 color / `_n` / `_s` 所有者，通过现有 `IrisDynamicPbrBridge` 将同一组真实 GL ID 交给 Iris。随后在实际骨骼遍历中，读取当前 pose、normal matrix、projection、viewport、原顶点切线/颜色和同一组原 TFX 动态常量，执行原不透明材质方程的私有 UV/MRT pass。

仅实际选中了原 opaque fallback atlas 才准入 producer。单纯安装着色器产生的 dynamic color 不构成准入条件；仅含原 variant 31 数字图的家族保留既有 Iris 实时数字路径，避免不必要分配及改变已经可用的消费路径。

Iris shadow traversal 继续使用已有静态 source，不分配私有动态 atlas；原 capture 本就拒绝 shadow，不能为没有消费者的影子阶段额外分配 owner。

只有该原材质的真实 UV 三角形进入私有 pass。写回原 atlas 的相应 chart 后，现有武器 VBO 进行唯一一次正常场景绘制；不新增整枪场景 draw，也不提交晚期 GGX 叠层。changing discard 前只清除对应 chart，避免动态区域留下旧像素。

原 GBuffer color、normal/smoothness、metal/emission 通过显式适配写成 MC/LabPBR 通道。原 HDR 场景照明、曝光和成像不是 LabPBR 材质转换的等价物，因此不以这一转换声称命运 2 最终场景光照逐像素相同。

原隐式 LOD、ANISO 和 shader 内 AA 的 derivative **不能**采用 atlas 像素尺寸。私有 pass 用当前 posed view position 和原 projection / viewport 的 quotient-rule Jacobian，将 UV 栅格梯度映射回原屏幕梯度。原 screen front-face 由当前 posed triangle 单独传递，UV 镜像不会翻转源材质的正反面判定。

本路径仅准入单骨骼、UV 可分离的原 variant 31–34；本次当前源 GPU 验证覆盖明日之眼 32/34/33。视点相关的 variant 35 仍保留明确的原静态回退，不能据此宣称所有原程序已通用化。输出 DynamicTexture 当前只分配 level 0，原输入全 mip 链照常使用；没有用合成 output mip 冒充原 input mip。

## 缓存、状态与统计

- 材质所有权按稳定武器 UUID、gunId/item、源 color 和视图分别复用。网络 ammo/perk 同步替换 ItemStack 对象不会重建三张 atlas；无 UUID 预览只按对象复用，不猜测实例身份。ClientLevel 切换、reload generation 失效和 1200 帧未使用项会释放；弱对象索引只用于查找加速。
- `ClientSkinManager.clear/clearAll` 同时派发 render-thread producer 清理，先删私有 FBO/VAO，再释放纹理，避免 logout 后 FBO attachment 仍保留已删除纹理的 GPU storage。1200 帧清理只作用于长期未 select 的项；当前 held draw 在入队前同帧已刷新 used。
- UV VAO/VBO/EBO 只在真实数组对象变化时上传。每 owner/view/material/frame 实计成功更新次数，并阻止重复更新。
- 原 GL read/draw FBO、program、VAO/array buffer、viewport、scissor box、纹理/sampler、indexed blend/color mask、depth/cull/sRGB/discard 等状态完整保存恢复。不调用 RenderTarget.bind，避免破坏 Iris 的主目标缓存。
- 生产热路径无 CPU 图像重建或 GPU 回读。测试模式才使用非阻塞 `GL_TIME_ELAPSED` 查询；CPU 统计包含状态查询及最终恢复，hot 均值剔除各 owner/view/material 的首次更新。
- 独立 atlas 有额外内存成本：三个 RGBA8、2K 通道约 **48 MiB GPU + 48 MiB NativeImage**，按 owner/view 分配。CPU 图像目前保留以满足动态染色 color 尺寸及 DynamicTexture 的标准生命周期；MC 1.21.1 `setPixels(null)` 后普通 `DynamicTexture.close()` 不再释放 GL ID，故本项没有直接丢弃 pixels。本次不能用离线小平面的耗时断言实际 MC 性能已验收。

## 离线验收

`tools/weapon_pipeline/check_source_opaque_pbr_gpu.py` 在同一 RX 9070 XT 上执行当前未修改的原 Pixel DXBC 和实际生产 GLSL。

| 检查 | 范围 | 最大归一误差 / 结果 |
| --- | --- | --- |
| 原 GBuffer 方程 | 三原材质 × 五组实际 TFX 值，共 15 例 | color `1.78814e-7`；normal/material `5.96046e-8` |
| 原 GBuffer → LabPBR 适配 | 实际生产 VS/GS/FS 三 MRT | `8.94070e-7` |
| 原全 mip 输入与原屏幕 footprint | 18 例，135/45/27/15 方形及 45×15 / 15×45 | `2.02824e-5`，门槛 `1e-4` |
| 错用 atlas derivative 的负控 | 同一原输入 | 最大 `0.971484`，如预期明显错误 |
| 冻结 TFX 负控 | acquisition / launch / time | 实际 CB 改变画面；冻结 CB 变化像素均为 0 |
| 当前 pose/projection Jacobian | 正交、旋转/斜切、透视；1920×1080 | 最大梯度误差 `1.22188e-8` |
| 共享 Trinity PS 回归 | 当前展开 shader，1404 例 | 另见 `full-ps-extended.json` |

原 DXBC 代数比较使用常量纹理隔离采样误差；真实 mip 和 footprint 另有独立检查，不混为同一个证明。离线 96×96 同步 draw 热中位约 142 µs，仅为本机小平面参考。回执在 `build/eyes-opaque-pbr-20261010/gpu.json`。20 项共享采样/资源 Python 单测及五个生产 Java 类的定向 Java 21 编译通过。

## 实际客户端验收要求

由总任务统一运行 `rocket_lock` 的关闭光影 / Photon 模式；本项不另开 MC。调用 `SourceOpaquePbrAtlas.snapshotForTest()`，保存原始 receipt：

1. 关闭光影 `owners=0`，现有原程序与实际六枚发射及对象输入 fixture 仍通过。
2. Photon `failed=false`，三原材质均有实际 `updates>0`，`maximum_updates_per_frame=1`，`hot_updates>0`、`hot_geometry_uploads=0`；每材质应有三个正数且互异的 companion IDs。
3. 记录 `hot_cpu_mean_ns`、`hot_gpu_mean_ns` / samples，以及实际原基础 VBO draw 数和热 geometry_upload delta。六次实际发射前后 `created_owners` 应不增加；`reused_replacement_stacks` 量化同步替换复用，`created_by_weapon_instance` 保留 UUID 分配记录。不能以 `scene_geometry_draws=0` 的实现声明替代真实 VBO 计数，也不能把统计常量当作每帧测量。
4. 保存实际 framebuffer、更新时对象常量指纹、真实 acquisition / launch 切换、reload 后重建及 GL/Iris 状态证据。数值与动态层进入 framebuffer 都通过后才关闭实际客户端缺口。

原资源/离线 GPU/定向编译均已通过；实际客户端验收结果见下节。NTTE-01 门户触发和附着尚未解出的来源不由本项代替。

独立 gameTest helper `SourceOpaquePbrRuntimeWitness` 已提供 `beginWarm/finishWarm`，采集实际 `SourceSwordMeshRender` 的 base drawWithShader/upload/cache 逐帧差值及末 15 帧稳态、六枚间 owner 分配差值、真实 private UV hot CPU/GPU 均值与 Iris holder exact n/s 借用证明。其 `requestReload/verifyRebuilt` 触发真正资源 reload，检查所有旧 FBO/mesh/material、旧 Texture 对象 GL ID 及 NativeImage 释放后再观察实际新绘制重建；合法 GL name 重用不作为失败依据。这个 helper 的定向编译通过，不代表运行已经通过。

客户端采样分为两个独立实际视图窗口：`ads_volley` 只要求原 ADS 可见的 `80CFB975` 成功消费；`hip_steady` 在退出瞄准且稳定后要求三层均有真实 hot CPU/GPU 样本。每个窗口仍记录全部三层，零更新层标为 `INACTIVE_NO_UPDATE`，不把它记作消费通过，也不强迫原本隐藏的源骨骼绘制。首次 Photon 窗口失败的完整 start/end 诊断已经证明 ADS 下另外两层没有更新，而此前 HIP 两层有正 GPU 计时；因此没有修改材质可见性或绕过 GPU 断言。

资源 reload 的完成回调可能晚于首个恢复绘制，且 MC 1.21.1 在已执行的主线程任务内调用 `Minecraft.execute` 时会继续排队纹理释放。因此测试 mixin 在首次真实 `SourceOpaquePbrAtlas.clear RETURN` 入口立即撤销观察标志并持久化首次证据：该瞬间严格要求 `owners=0`、旧 FBO 及全部 UV VAO/VBO/EBO 的 `glIs*` 为 false、旧材质登记移除；精确旧 Texture 对象的非分配式 ID 与 NativeImage 状态先如实记录。

唯一测试 barrier 排在生产释放任务之后，严格要求全部精确旧 Texture 对象 ID 已释放且 NativeImage 为 null，并将实际执行结果补入首次证据。reload 完成回调必须等待这个 barrier 成功，再次检查精确旧对象保持释放且旧 owner 身份未复活，允许真正的新绘制已经重建不同资源身份。后续第二次 clear 不能覆盖首次证据。阶段诊断写入 `source-opaque-pbr-reload-diagnostic.json`；这保留所有释放断言，只在真实完成边界验证异步纹理释放。对应 MC 排队语义已由当前客户端 `BlockableEventLoop`、`ReentrantBlockableEventLoop`、`TextureManager` 与 `DynamicTexture` 字节码核对，保存在 `build/eyes-opaque-pbr-20261010/java/`。

实际 GL 状态另由独立测试配置 `-PsourceSmokeMixin=destiny2mod.source-opaque-pbr-smoke.mixins.json` 注册 `SourceOpaquePbrProducerProbe`，在真实 `update` HEAD/RETURN 调用 `SourceOpaquePbrStateWitness`。热窗口结束后至 reload 之前，每原材质最多采两次成功更新，逐项比较 raw GL（read/draw FBO、VAO/array/EBO、program、viewport/scissor、indexed masks/blend、sampler/texture units 等）、Mojang texture cache / RenderSystem sampler及矩阵、Iris program/FBO cache / isMainBound。结果写入 reload 回执的 `actual_producer_gl_mojang_iris_state`。测试采样明确排除首次 lazy texture 上传和 reload，不把离线状态恢复审阅当成实际 MC 已验证；未安装该 mixin 或缺少真实样本会直接失败。

## 实际 Photon 验收

2026-10-10 的 `eyes-phase-photon-release` 实际客户端及 Gradle exit 0，完整 `rocket_lock` fixture **PASS**。回执和截图分别保存在 `build/ntte-eyes-rocket-20261009/eyes-phase-photon-release/actual-client-receipt.json`、`diagnostics/`、`screenshots/`；光影包 SHA256 为 `7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`。此次观察到 327 帧原对象与 opaque 材质消费、六枚实际发射 packet、原 firing getter 的两个源 step 帧。此为真实 MC 消费证据，不只离线原 shader 测试。

| 实际视图窗口 / 材质 | 显示帧 | hot updates / 已返回 GPU samples | CPU 均值 µs | GPU 均值 µs |
| --- | ---: | ---: | ---: | ---: |
| ADS volley / `80CFB975` | 42 | 38 / 38 | 168.729 | 29.000 |
| HIP steady / `80CFB2D2` | 105 | 69 / 69 | 149.458 | 98.773 |
| HIP steady / `80CFB974` | 105 | 69 / 69 | 104.816 | 46.136 |
| HIP steady / `80CFB975` | 105 | 69 / 69 | 49.851 | 28.305 |

CPU 均值包含状态查询与恢复；GPU 查询非阻塞，表内是该窗口实际返回的样本。HIP 窗口等待权威换弹完成后再稳定采样。ADS 另外两层如原可见性所示为零更新并单列 `INACTIVE_NO_UPDATE`，没有强行绘制。各层实际每 owner/view/material/frame 更新峰值均为 1，所有 hot UV geometry upload 均为 0。

ADS 窗口原基础 VBO 真实 draw/cache hit 为 588/588；HIP 为 2415/2415；两者 uploaded meshes / vertices 均为 0，末 15 帧分别为 210、345 次 draw 且同样零上传。这些计数包含该独立 fixture 的正常世界/影子消费者，不将其误称为单个 draw。私有 producer 没有新增整枪场景提交。

两窗口 owner 新分配均为 0；六枚期间总创建数保持 2，ItemStack 替换复用从 109 增至 126。两个当时驻留 owner 的实际 color/n/s ID 分别为 `[135,131,137]` 与 `[107,101,104]`，Iris existing holder 精确借用其已上传 n/s，不另外生成 PBR 纹理。

实际 GL/Mojang/Iris 状态六次 entry/return 严格逐项比较 **PASS**，覆盖三层各两次成功更新。资源 reload 的首次 clear 保存 frame 1317、generation 3：全部旧 owner/材质登记、FBO 与九个 UV mesh 对象按真实边界清理；唯一后续 barrier 在同一显示帧执行，九个精确旧 Texture 对象全部 ID `-1`、NativeImage 为空。generation 进入 4 后回调与恢复绘制检查均 **PASS**；合法新 owner 已出现，旧身份未复活。

随后独立 `eyes-phase-vanilla-release` 实际客户端与 Gradle exit 0，同一 fixture **PASS**；回执保存在对应 label 的 `actual-client-receipt.json`。关闭光影时 producer 在 ADS、HIP 和 reload 后始终 `owners=0`、`created_owners=0`，没有静默分配 Iris 私有 atlas，原基础 VBO 热窗口均零上传。

上述回执关闭了本项材质接入、实际热更新、状态及资源释放缺口。总任务仍在检查 firing phase 的完整显示时序：Photon 当前回执只有一个非零消费帧及两个原 step 帧，实际首射显示帧卡顿约 922 ms，跨过了约 833 ms 的齐射区间；没有证据表明中途 reload/interrupt 清除了源 phase，后五个 packet 在恢复显示后集中接收。

该运行还混入了其他 scope 的同步像素验收：`runtime.log` 首射约 5843–5881 行记录 `SourceProjectile DRAW/PIXELS mode=1` 与 `HDR_BLOOM_PASS`。`NativeProjectileEffects` 的测试分支在首次成功模式执行前后整屏截图、同步 `GL_SAMPLES_PASSED` 查询、逐像素比较及两张 PNG 写出；`NativeProjectileHdr` 同帧另执行前后整屏截图、逐像素比较及两张 PNG 写出。另有首次原纹理 mip 上传，当前日志没有各冷路径独立耗时，不能将整段 922 ms 全归于其中一项。普通运行未开启这些像素测试。

现在两处测试分支统一调用 `NativeProjectileEffects.pixelProbeEnabled()`：总 smoke 开关开启且 scope **不是** `rocket_lock` 时保留原像素验收，只有 `rocket_lock` 排除这两处整屏同步探针；普通运行与其他弹道／性能 scope 保持原行为，原弹道 GPU 验收没有删除。两文件定向 `javac --release 21 -proc:none` 已通过；正式客户端回执仍需记录 gate 的实际 false 断言及 `full_screen_projectile_pixel_probe_excluded=true`，保留真正预热齐射后再验收热时序。这属于测试隔离，不能宣称为生产性能优化或以六枚服务器发射完成替代完整原动态显示。
