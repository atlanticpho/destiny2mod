# 枪械 GPU 蒙皮与常驻 VBO（2026-10-09）

本轮在刚性缓存之上接入加权网格的 GPU 蒙皮。范围是现行枪械 mesh 渲染器；不把这项扩展为人物/GeckoLib 全部渲染器，也不视为光影拖影修复。

## 数据与运行路径

当前 56 份枪械模型中，Ticuu's Divination、No Turning Back、Trinity Ghoul 三把弓含六份加权网格，共 47,586 个源顶点、50,667 个实际三角形。数据最多使用三个骨骼影响，但实现及合成测试保留原合同的每点 16 个影响上限，不删权重、不合并骨骼、不减少几何。

- 原顶点、UV、骨骼索引、权重只在冷态上传；每次实际绘制捕获并上传该对象自己的骨骼矩阵。
- 计算着色器先完成原线性混合蒙皮和法线逆转置，再应用当次 host pose。输出直接写现有 VBO，以 identity pose 交给现有 NativeGear/Iris shader，避免二次变换。
- 按实际 Iris `NormalHelper.computeTangentSmooth` 算法，使用变形后位置和已量化法线重算切线；没有把原切线原封不动套在变形模型上。
- 从实际 vertex format 查询属性偏移，覆盖普通 36 字节和 Iris 54 字节布局。每个工作项处理两个三角形，避免打包字节跨 word 写入竞争；奇数尾部在冷态通过 GPU 复制补齐，不读回顶点。
- 每个 Draw 保存独立 palette/pose/normal，在真正 draw 前才运行 compute。没有在排队时覆盖共享 VBO，因此多个对象和同一 VBO 的多姿态互不串位。
- 恢复 GL program、generic/indexed SSBO 及原 range；设置计算/顶点消费屏障，资源重载释放缓存与计算程序。

OpenGL 4.3、支持的顶点布局和绘制阶段是 GPU 路径的能力条件；不支持时继续原 CPU 蒙皮。透明、独立动态层及 CPU 镜片几何消费者保留原路径，并按需要懒计算；延期镜片几何保存独立快照。当前三把弓的六个加权骨均没有被镜片层引用。

## 原资源可见性

Ticuu 的唯一加权骨 `mesh_80d05ef8_0_skin` 标记为 `16385 / 0x4001`：包含腰射 bit 0，不包含机瞄 bit 2。完全 ADS 时原逻辑隐藏它，另有八个刚性网格可见。因此该状态既不执行 CPU 蒙皮，也不执行 GPU 蒙皮。其他两把弓按各自的 `0x4001 / 0x4005` 标记过滤；没有为了让测试计数非零而改变原可见性。

## 数值验证

真实 RX 9070 XT / OpenGL 4.6 驱动下，无光影及 Photon 各 29 个案例全部通过，共对照 1,216,062 个角顶点。参考值来自原 CPU 蒙皮与实际 MC/Iris BufferBuilder；GPU 顶点回读只存在于测试夹具，生产路径没有回读。

| 核对项目 | 最终结果 |
|---|---|
| 最大顶点位置绝对差 | 4.768371582e-7 |
| packed normal 差 / 最大方向差 | 1 个量化单位 / 0.401947° |
| Photon packed tangent 差 / 最大方向差 | 1 个量化单位 / 0.629856° |
| 切线手性、UV、颜色、光照、overlay、实体属性 | 无不符 |
| 混合权重、16 影响、UV 分裂、根变换抵消、非均匀缩放 | 通过 |
| 奇数三角形尾部、非零 SSBO range 与 generic binding 恢复 | 通过 |
| 热态 rest 上传、生产顶点回读、GL 错误 | 均为零 |

证据：`build/gpu-skinning-20261009/numerical-receipt-audit.json`、`source-contract-inventory.json`。首轮测试假定动画名 `fire` 导致失败，已保留失败回执；最终使用当前资源实际的 `draw` 和 `shoot` 片段重新核对。

## 实机验收与交付

实际弓静止、转向、拉弓、ADS 拉弓，以及纪念/无时辩解的刚性缓存回归，分别检查无光影/Photon和第一/第三人称。四组各 15 个场景全部通过，每场景实际测量 120 帧，共 7,200 帧；没有用离线调用次数代替实际显示帧。

- 可见加权网格实际执行 GPU 蒙皮；被原视图 flags 隐藏的网格不执行 CPU/GPU 蒙皮。拉弓场景实际 charge 均为 1.0。
- 四组 GPU 场景的 CPU 蒙皮、热态 rest 上传、缓存几何上传、生产顶点回读均为零。实际 draw 矩阵合同没有丢失、未消费、非有限值或不符；GL 错误及 GPU query 丢失/积压均为零。
- Photon 使用用户当前 `photon_v1.3a + Clrwl_1.0.5.zip`，TAA、法线、高光及 POM 保持开启；没有更改用户配置，开发副本的配置精确恢复。
- 独立抽查截图仍能看到弓体、透明准星和发光层。第三人称主要是正后方视角，部分弓被人物遮挡，不能由这些截图认定完整掌心对齐、攻击/换弹外观均已验收。

实际实渲回执位于 `build/fallen-client-smoke/held-weapon-perf-runtime/`：`gpu-skin-vanilla-first-final`、`gpu-skin-vanilla-third-final`、`gpu-skin-photon-first-final`、`gpu-skin-photon-third-final`。

保留透明及其他非加权层的流式提交；尤其 Photon 第三人称仍有原非加权层开销。此项交付只把支持的加权网格搬到 GPU，不代表整个渲染器零流式，也没有关闭人物/枪械拖影条目。数值对照、draw 合同与静态截图不能代替拖影的连续运动验收。

## 同资源 CPU / GPU 性能对照

额外使用相同当前资源、相同运行任务，仅由开发测试 gate 关闭 `SourceSkinGpu.supported()`，各测无光影及 Photon 第一人称 15 场景、每场景 120 帧，共 3,600 帧。没有调用旧导出或使用旧资源作为对照。两组均通过；CPU 对照的可见加权网格 CPU 蒙皮计数大于零，GPU compute 为零，对应 GPU 场景相反。

| 主手 CPU 渲染区间 | CPU 蒙皮 | GPU 蒙皮 |
|---|---:|---:|
| No Turning Back 静止，无光影 | 4.181 ms | 1.161 ms |
| No Turning Back 静止，Photon | 5.473 ms | 0.356 ms |

两把复杂加权弓 No Turning Back、Trinity Ghoul 所测状态的主手 CPU 区间，无光影下降 62.9–74.5%，Photon 下降 93.5–95.4%。Ticuu 的加权网格小，无光影收益波动在 -4.3% 至 +18.9%，其中转向场景约慢 4.3%；Photon 为 5.8–16.8%。部分 GPU 命令区间增加约 0.1–0.2 ms，符合把工作从 CPU 搬到 GPU 的成本。这里报告局部测时，没有把它换算为全局 FPS 提升，也没有宣称所有武器或所有场景都更快。

完整逐场景比较及独立审计：`build/gpu-skinning-20261009/performance-ab-audit.json`。审计前后 30 个当前模型、动画、display、lens、data 资源的源码/构建副本 SHA 一致；三模型还匹配数值夹具实际 ResourceManager 记录的 SHA。Held 夹具自身没有逐 run 资源 SHA 字段，不能将这项间接证据写成它直接记录了该字段。

## 构建安装

`check build verifyGunDataParity` 标准构建通过。2026-10-09 14:01:47（UTC+8）已安装到：

`E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`

SHA256：`c27b25687ed706c2b150dc4e7c7f3f5f996ca69eba626d0a65c21a68b6195042`。

安装前核对 492 份包内资源与 204 个生产 class 和当前源码/编译产物一致；开发测试 class、测试 mixin 未打包。弹道/射线 profile 保持前次用户确认版本，用户配置没有修改。前一安装 JAR 已保存至本轮 build 目录，未制作压缩包。完整回执：`build/gpu-skinning-20261009/install-acceptance.json`。运行中的客户端需重启后加载新 JAR；人物与枪械拖影继续保持开放。
