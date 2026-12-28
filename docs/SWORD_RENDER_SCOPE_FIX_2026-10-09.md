# 挽歌第三人称绘制与阴影隔离（2026-10-09）

状态：第二轮实际 Photon 客户端 16 阶段 PASS，确认阴影缓存命中、持刀 CPU 瓶颈明显消除，所检查截图未再出现原反馈的完整世界悬空副剑。保留切枪瞬时帧峰与普通玩家动态轮廓的范围边界；不据此声称全部动画和光影时域表现已完全一致。

## 用户现象与已确认原因

- 用户反馈：其他刀剑第三人称性能已改善，挽歌仍明显卡顿；在世界左侧看见悬空的重复剑。光影拖影另由第一人称绘制兼容分支处理。
- 挽歌当前资源 `weapon_3487253372` 包含 36,375 个三角面，其中主体 30,311、独立动态层 1,133、另一主体部件 4,931。所有主体都是刚性网格，不需要逐顶点蒙皮。
- 挽歌有静态发光 surface，因而未能进入原来只覆盖无 surface 网格的 VBO 分支。每次遍历主体和发光层合计提交 218,250 个角点，原 `emit` 每角点还新建一个 `Vector4f` 和一个 `Vector3f`。光影主遍历加阴影遍历会进一步放大 CPU 提交和临时对象分配。此项由当前生产代码和当前网格实际面数确认。
- 原 `NativeLensRenderer.capture` 未拒绝 Iris 阴影遍历。实际安装 Iris 的 `ShadowRenderer` 会切到阴影投影后执行实体绘制；该遍历收集的独立动态层不应加入稍后主场景的 AFTER_LEVEL 队列。现已按真实阴影遍历状态隔离。是否这一项独自造成用户所见悬空副剑，仍需下述实际截图确认，不能仅凭发现风险就宣称全部根因闭合。

## 生产修改

1. `IrisShadowPass` 可选读取实际 Iris 阴影状态；没有安装 Iris 时返回 false，不要求改光影选项。
2. `NativeLensRenderer` 在阴影遍历中拒绝主场景动态层 capture，世界队列事件也不在阴影遍历中切换/提交主场景队列。正常主遍历独立材质不删减，主体仍正常投射阴影。此规则按遍历域生效，覆盖所有武器，并非按挽歌 ID 隐藏材质。
3. `SourceSwordMeshRender` 为每次刀剑 item draw 建立独立命令作用域，捕获当前骨骼的完整 model-view 和 projection；在该 item 作用域结束前提交，主体先于发光。不把命令塞回跨物体的旧全局 DEFERRED。
4. `SourceSwordMeshCache` 保留原始刚性顶点，按光照、overlay、颜色、debug、UV 方向缓存本地 VBO；每网格最多 8 个状态。仍被当前或上层作用域引用的句柄不得驱逐，全部被引用时回退流式路径。资源重载和模型关闭释放拥有的 GPU 句柄。
5. 缓存仅用于实际 Iris `ExtendedShader` 且拥有有效 `ModelViewMat` 的路径。主场景还要求 `NormalMat`；真实阴影 shader 若优化掉 `NormalMat`，只有 linked program 的 `iris_Normal` 和 `Normal` 输入均不活跃时才接受，此检测按 shader 实例缓存。NativeGear/vanilla 的 shader 直接使用 CPU 空间 position/normal，不符合本地顶点 VBO 合同，所以保留其流式路径。半透明、蒙皮、变形、独立动态染料发光层也保留各自原路径。
6. 原 CPU `emit` 改为标量 FMA，不再逐角点分配两个向量，保持原矩阵、法线、UV、debug、光照和颜色计算结果。没有删除网格、动态层、发光层或原版动画；没有修改刀剑操作键。

源代码合同依据保存在 `build/sword-render-repair-20261009/iris-shadow-renderer.javap.txt` 和 `iris-extended-shader.javap.txt`。后者确认实际 `ExtendedShader.updateMatrices` 从 `VertexBuffer.drawWithShader` 设置的 MODEL_VIEW_MATRIX 生成 inverse-transpose `NormalMat`，而不是把本地法线误喂给 NativeGear。

## 已执行的局部验证

| 验证 | 结果 | 范围限制 |
| --- | --- | --- |
| 六个生产 Java 文件，以现有 Minecraft/NeoForge 类路径用 Java 21 编译 | PASS；只有既有弃用警告 | 尚非整包 Gradle 或客户端 |
| `tools/weapon_pipeline/test_source_sword_mesh_scope.py` 执行真实生产类 + GL API double | 1,062 断言；500 热帧；2 冷上传；0 热上传、0 热角点写入 | 验证作用域、句柄归属、缓存、矩阵、body/E 顺序、shader 前置条件与阴影无 normal 输入例外；不是 GPU/FPS |
| `tools/weapon_pipeline/test_source_mesh_vertex_math.py` 提取真实生产 emit 与原 JOML 算法对比 | 100,000 个仿射姿态、1,400,000 断言，最大数值差 0.0，逐角点向量分配 0 | 覆盖旋转、镜像、非均匀缩放、平移、变形数据、debug 0/1/2 和 UV 方向；不是视觉验收 |
| 真实客户端测试 helper、两个 probe mixin 和 witness 的 Java 21 编译 | PASS | 等待统一运行 |

收据分别为 `build/sword-render-repair-20261009/contract/receipt.json`、`vertex-math/receipt.json`，编译参数及日志在同目录。这里的 Java/GL double 验证不替代下列实际客户端检查。

## 首次实际客户端结果及继续修复

完整首次截图与 FAIL 收据保留在 `build/sword-render-repair-20261009/before-shadow-cache/`。实际用户 Photon+Clrwl，TAA/NORMAL/SPECULAR/POM 全开，GL 错误 0，配置已恢复。

- 挽歌 8 个阶段均已运行，实际主 item 绘制 CPU 均值约 0.096–0.173 ms，稳定段热上传 0；每次阴影 capture 都未向主队列追加，帧尾没有遗留命令。
- 但实际阴影 item 绘制仍约 6.94–7.20 ms，遗赠对照只有约 0.039 ms；挽歌整帧约 9.3–10.7 ms，遗赠站立约 1.57 ms。因此不能把首次结果描述为“挽歌性能问题修复完成”。
- 首次任务最终 FAIL 的断言来自对照遗赠：遗赠已走原有无 surface VBO 路径，不进入新缓存，因此新缓存 draw 计数为 0。已修测试断言，对照要求实际第三人称 renderer 观察存在；挽歌仍严格要求新缓存 draw。
- 实际 pack `program/shadow.vsh` 对实体仅用 `gl_ModelViewMatrix` 变换位置，完全不消费 normal。Iris 会把 `NormalMat` 优化掉，先前要求该 uniform 导致阴影回退 CPU。补丁现在检测 linked program 的实际 normal 输入均不活跃，才允许该阴影 VBO 分支；没有删除阴影或放宽主场景法线合同。相关实际 Iris 变换字节码在 `iris-vanilla-transformer.javap.txt`。
- 真实测试增加逐阶段 shader class/program/MV/NormalMat/normal attribute 收据，以确认实际命中的合同。第二轮仍必须量化阴影 CPU 与热上传，不能只检验任务 PASS。
- 已查看首次站立、轻击、重击、格挡、切枪截图，未见用户原截图左侧的完整独立悬空剑。重击 075 有贴近玩家体块的极淡矩形轮廓；单帧不足以归因于刀剑独立层，也没有据此标记完整视觉保真。复测继续检查，不能当作不存在。

## 第二轮实际客户端验收

`build/fallen-client-smoke/source-sword-render-runtime/acceptance.json` 为第二轮实际收据：PASS，挽歌与遗赠共 16 阶段完成，GL 错误 0，开发测试配置精确恢复。pack SHA 为 `7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`，四个 TAA/PBR 选项仍开启。

实际 shader witness 确认：阴影是 Iris `ExtendedShader` program 500，`ModelViewMat=true`、`NormalMat=false`、`iris_Normal=-1`、`Normal=-1`；主场景 program 398/404 的 MV 与 NormalMat 均存在，normal 输入活跃。补丁没有通过落到无光影渲染来换取性能。

| 实际阶段 | 第一次阴影 item CPU 均值 | 第二次阴影 item CPU 均值 | 第二次阴影 p99 | 第一次整帧均值 | 第二次整帧均值 |
| --- | --- | --- | --- | --- | --- |
| 挽歌站立 | 7.062 ms | 0.093 ms | 0.161 ms | 10.668 ms | 2.864 ms |
| 挽歌移动 | 6.943 ms | 0.075 ms | 0.158 ms | 9.819 ms | 2.285 ms |
| 挽歌轻击 | 7.035 ms | 0.065 ms | 0.225 ms | 9.823 ms | 1.825 ms |
| 挽歌重击 | 6.993 ms | 0.058 ms | 0.113 ms | 9.549 ms | 1.697 ms |
| 挽歌格挡 | 6.979 ms | 0.064 ms | 0.131 ms | 9.570 ms | 2.149 ms |
| 挽歌格挡后重击 | 7.000 ms | 0.053 ms | 0.117 ms | 9.357 ms | 1.629 ms |
| 挽歌切回后站立 | 6.971 ms | 0.058 ms | 0.115 ms | 9.304 ms | 1.712 ms |
| 遗赠站立对照 | 0.039 ms | 0.032 ms | 0.084 ms | 1.567 ms | 1.237 ms |

表中第一次是已经完成主场景缓存但尚未补阴影缓存的内部版本，不是用户旧 JAR 的直接对照。CPU 时间是实际 renderer inclusive 提交时间与 RenderFrame 前后差值，不是 GPU timestamp，不将其换算成保证的 FPS。

所有第二轮阶段热 GPU 上传与热角点上传均为 0；挽歌稳定阶段每帧主+阴影共 12 次缓存 draw，全部阴影 capture 前后主队列增量为 0，帧尾命令/观察器无残留。实际服务器状态涵盖轻击三段、重击、格挡与挽歌 powered_heavy；保留原动画和独立动态材质。

第二轮已查看挽歌 standing075、heavy075、guarded-heavy075、switch075，以及遗赠 heavy075。未见用户原图左侧完整独立悬空剑；阴影错误队列通路已被实际观察证明隔离。极淡玩家矩形轮廓在遗赠 heavy075 也同样存在，不能归为挽歌独立材质重复绘制，仍不声称所有普通玩家时域残留已修复。

切枪/视角切换阶段包含切到纪念的第一人称加载，挽歌整帧 p99 为 63.969 ms；该段的刀剑 item 主/阴影均值仍为 0.106/0.071 ms。保留此瞬时帧峰记录，不把它隐藏进稳定段或误称挽歌持续提交瓶颈。该峰本轮未继续扩展修复。

## 真实客户端验收入口

`runSourceSwordRenderClientSmoke -PgameTests`，仅使用 `build/fallen-client-smoke` 的可丢弃测试存档。其他客户端检查完成后统一独占运行，避免两个客户端占用同一测试目录。

- 实际复制用户的 `photon_v1.3a + Clrwl_1.0.5.zip`；用户原文件只读。保持 TAA、NORMAL_MAPPING、SPECULAR_MAPPING、POM 开启，记录 pack SHA 和实际选项；测试结束恢复开发测试目录配置的原始字节。
- 挽歌与遗赠对照均执行：站立、移动、左键轻击、右键重击、按住 C 格挡、C+右键的格挡后重击、前后视角及切枪、切回后站立。C 仅是刀剑格挡，不将 C 改成重击；攻击通过正常输入和服务器状态确认。
- 每阶段预热 30 tick，再测 60 tick。记录实际每帧 CPU 均值/p95/p99/max、第三人称 item 主/阴影遍历 inclusive CPU、实际 GPU 上传/角点/缓存命中/draw、帧尾未提交命令和 GL 错误。
- 实际 shadow capture 观察器要求每次阴影 capture 前后主队列大小变化为 0；记录实际主场景动态层，不能通过删特效达到空队列。
- 稳定站立要求实际缓存 draw 存在且热 GPU 上传为 0。攻击和移动段报告实际分布，不用“draw 大于 0”来替代性能评估。
- 每段保存两张实际截图，必须查看第三人称世界空间副剑是否消失、握持和独立动态层是否保留。计数本身不证明截图正确。

结果目录：`build/fallen-client-smoke/source-sword-render-runtime/`，主收据 `acceptance.json`。测试明确保留 `reported_world_duplicate_visually_closed=false` 和 `complete_performance_issue_closed=false`，由实际截图与时间分布审阅后才能更新验收结论。绝对 FPS 会受 GPU、光影和测试环境影响；这里首先确认减少了真实热上传和 CPU 提交，并检查挽歌相对遗赠的阶段开销。

## 冻结源码校验

生产提交统一编译前的 SHA-256：

| 文件 | SHA-256 |
| --- | --- |
| `client/compat/IrisShadowPass.java` | `1e1a4296cb0c7894c483057b2867ad3b685786c984d5d008a6cdec6144fb66cf` |
| `client/render/NativeLensRenderer.java` | `0ecc419f14bd527f000b8cde25d9fc3ce394547645ae6046ba478615f154ffeb` |
| `client/render/SourceSwordMeshRender.java` | `16d8701439532ae72096738f13b383fee2b6baa2ec14321e4cbccc7d328577d8` |
| `client/bedrock/tacz/SourceSwordMeshCache.java` | `22ccccb0b3d7241544add165251739bd3decf3d251cef0b2f7ac7e707d2f0270` |
| `client/bedrock/tacz/BedrockPolyMesh.java` | `96aa9976fee2ee165a74536401e177cb9796f6e419e63560765b7d7baa1ccb36` |
| `client/renderer/item/GunItemRenderer.java` | `c8f5ae64797049395080b7dfb92c1c29abd6870cf611b3025a19dbe5e1f8401c` |

若统一客户端发现失败，应保留原收据和截图，从真实 shader、输入或绘制证据修复；不得关 TAA/PBR、删除动态材质或用自编动画绕开问题。
