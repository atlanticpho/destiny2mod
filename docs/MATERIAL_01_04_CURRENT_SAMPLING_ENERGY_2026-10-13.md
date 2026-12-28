# MATERIAL-01 / MATERIAL-04 当前资源与验收（2026-10-13）

本记录对应 Minecraft 1.21.1 / NeoForge 21.1.233 / Java 21。证据根目录为 `build/weapon-six-items-20261013/material14/`，实际客户端各轮回执位于其上一层的独立 label 目录。只使用现行 `tools/weapon_pipeline/charm_bridge.ps1` 与 `DESTINY2_LATEST` 提取；没有重导模型、覆盖用户模型或改用户光影配置。实际客户端由主线程串行执行。本文件不将独立数学对照、源码通过或满能量单状态当作整个条目完成。用户最新要求先完成武器测试，统一 build、核包及安装均延后至元素接入稳定；本轮不更新正式 mods JAR。

## MATERIAL-01：既有隐式 mip 修复重新验证

本次未重写既有生产采样 helper。现行提取入口为 `charm_bridge.ps1 -Action materials -TagList ... -OutputDirectory ... -SharedTextureDirectory ...`。新鲜元数据、原 DXBC/TFX 与完整纹理 mip 位于 `material14/current-source/materials/`、`material14/current-source/shared/`；成功提取日志为 `materials-second.log`。保留此前失败日志。

新增可复跑工具 `tools/weapon_pipeline/check_current_ticuu_sampling.py`：直接执行当前原 `80CF7D29` PS，与生产 GLSL 的同一输入、同一 mip 字节比较。原 PS SHA256 为 `c00e77aae00c82e63f5a7e862708a25b7abe9081aa425d2772be7d9bcf8e83f8`；两张 sRGB8 纹理各 10 级 mip 均与正式资源匹配。采样器保留原 filter 21、repeat UV、LOD bias -0.5、anisotropy 1；没有强制 mip0。

- 12 种尺寸/UV 足迹 × 5 种时间、已知拉弓通道和弹药输入，共 60 案通过。最大归一化误差 `0.0006525447242893279`，阈值仍为 `0.005`。回执 `ticuu-sampling-first.json` 与同名日志。
- 负对照仅将 helper 替换为普通 GL 隐式 `texture(..., bias)`：相同 60 案最大误差 `0.2925022840499878`，回执状态为 `failed`。工具退出 0 表示预期负对照确实失败，不能把它列成视觉通过。回执 `ticuu-sampling-negative.json`。
- 本轮真实 Photon `photon-materials-first` 已由主线程验收：variant48 为 570 draw、3,450,671 深度样本、3604 实际 HDR RGB 像素；variant49 为 263 draw、2,861,818 深度样本、937 像素。截图和 `actual-client-receipt.json` 位于该独立运行目录。未宣称用户最终确认或残影关闭。

独立采样对照的场景曝光/大气是显式中性适配；未知 `D9ED22AC` 保持中性而不是恢复了其原 provider。真实采样修复与 BOW-03 原动态 provider 缺口分别记录。

复跑（使用具备 numpy/moderngl 的项目工具 Python；工具自动加入 `build/weapon-tools/python`）：

```powershell
python tools/weapon_pipeline/check_current_ticuu_sampling.py --current-source build/weapon-six-items-20261013/material14/current-source/materials/materials --out build/weapon-six-items-20261013/material14/ticuu-sampling-new.json
python tools/weapon_pipeline/check_current_ticuu_sampling.py --current-source build/weapon-six-items-20261013/material14/current-source/materials/materials --out build/weapon-six-items-20261013/material14/ticuu-sampling-negative-new.json --implicit-control
```

## MATERIAL-04：采样已修复，完整三状态实际验收仍开放

原 variant16 `80D0307F` 既有生产层使用原 `80CED329` 图与 `Cb14 = saturate(splat(0F148B54))`，滚动源常量为 Cb10/12。原 PS SHA256 为 `add018456c3decbe71e5f8c1ac5f23aafc8c18c09e15c30d369c26e6af79163f`。当前专门开发 fixture 为 `SourceMaterial14ClientSmoke`，scope `material14`，输出 `material14-runtime/<label>/acceptance.json`，未指定 label 时为 `current`。流程是同 UUID 满能量→真实 C 格挡耗能→松开自然回满，后续有限窗口使用服务端实际接受的轻击来观察原层。测试不直接设置能量、材质通道、动画或冻结时钟；`body-` 探针禁用旧合成 firing/time/ammo 诊断额外绘制。

两轮真实失败均保留：`photon-bequest-energy-first`、`photon-bequest-energy-observer`。满能量 gate=1，GPU Cb14 与消费快照逐位一致，但实际深度通过样本增量和改变像素为 0，因此在第一状态拒绝通过，格挡耗能与回满尚未验收。第二轮仅修改开发观察镜头，未解决该失败；不能继续把它单纯归因于视角。

新增纯开发 `SourceMaterial14DrawWitness` 在实际提交的 `MeshData` 上匹配当前队列记录，保存实际 position/UV、layer UV 变换、骨骼、投影、GPU Cb8–14、三角形面积、真实场景深度和单次 HDR 像素差。同步读回仅存在于开发测试。正式材质仍保持原层、深度测试、透明/发光和当前性能路径。静态只读检查显示 48 个源三角形中 12 个 UV 重心处原 Cb8×Cb9 非零；这只排除“静态资源整个 band 为空”，不是实际像素通过。真实诊断已写入各轮 acceptance 的 `actual_submitted_draw_witness`，该记录不替代严格通过断言。

第三轮 `photon-bequest-submitted-diagnostic` 在编译阶段遇到并行元素类尚未落盘，失败记录保留，未进入游戏。重试 `photon-bequest-submitted-diagnostic-retry` 真实进入 Photon 后仍失败。新 witness 确认原层实际提交、ModelView 为 identity、ProjMat 与捕获投影相同、Cb14 为 1；所记录前 32 个三角形重心全部位于既有 scene depth 后方，差值为 `+0.000061 … +0.00036973`。其中 7 个重心的原 UV band 乘积为正，记录的投影面积合计约 149 像素²。真实 HDR 改变为 0。这证明实际遮挡边界，尚不能仅凭这些点断言遮挡来自正确刀身背面或 CPU 特殊层与主体 GPU 变换不一致；该位置问题继续由独立渲染审查定位。没有关闭深度或挪动模型来取得通过。

### 后续真实 Photon：已见可绘制状态，但整轮仍失败

下表各目录均位于 `build/weapon-six-items-20261013/`，保留 `actual-client-receipt.json`、`run-acceptance.json`、运行日志与截图。各轮总体状态均为 FAIL；表内局部 PASS 仅指通过该状态的实际断言。

| 实际轮次 | 已取得证据 | 最终失败与剩余边界 |
| --- | --- | --- |
| `photon-bequest-original-mips-rear` | 已使用生产原 9 级 mip；满能量 gate=1，实际原层提交 | 满能量仍无通过深度样本；更换开发观察方向并未使该静止姿态可见 |
| `photon-bequest-live-light-energy` | 服务端接受真实轻击后，满能量状态通过，最终屏幕探针改变 7 像素 | stage2 耗能状态的实际深度/可见性断言失败 |
| `photon-bequest-three-energy-actions` | 同 UUID 下，满能量与真实格挡耗能后两个状态各改变 8 个最终屏幕像素，均通过各自实际断言 | 回满状态虽 energy/gate=1、服务端接受真实轻击，原层直接 HDR 改变仍为 0，实际深度断言失败 |
| `photon-bequest-live-action-windows` | 有限真实动作窗口内，满能量第一个样本为 0，第二个样本改变 2 个最终屏幕像素、6 个通过深度样本，满能量局部通过 | stage2 两次记录的耗能样本均为 0 像素/0 深度增量，未在有限服务端真实动作窗口内得到满足全部断言的可见样本；最终失败为 `capture occurs during server-accepted light action`，未进入回满验收 |

`photon-bequest-three-energy-actions` 的实例始终为 `5099fed3-62b3-4b0c-9e85-5f2cb3637a99`：energy/gate 从 1 降至 `0.43739998` 后自然回到 1，三次对应的服务端动作均为 `light_1`、同 action instance。满能量与耗能的 GPU Cb14 分别为四 lane 1 与四 lane `0.43739998`，与实际消费快照一致；实际提交 witness 的直接 HDR 改变分别为 12、13、0 像素。该数值与最终屏幕探针的 8、8 属于不同观测位置，不能混为一个计数。它证实原层可以绘制、同实例能量来源及回满仍存在，但没有完成同实例三状态可见性通过。

最新 `photon-bequest-live-action-windows` 仍保持失败，不以之前耗能状态的局部 PASS 覆盖它。后四轮均确认实际 Photon 已开启、记录的 GL 错误为 0，运行期间生产和开发源码未变；对应生产 manifest 为 `ad3696a09698a9c1d494677146b0432d280e2aed27e9628cfd4b200eb038fe94`。这些是当前本地真实客户端范围，不扩写为远端/多人覆盖，也不宣布用户最终视觉确认。

### 独立几何审查的结论与 CPU 边界

`material14/readonly-geometry-review/projection-depth-receipt.json` 状态为 `CPU_ANALYSIS_COMPLETE_NOT_VISUAL_PASS`，输入模型和 atlas SHA 与该真实诊断运行一致。审查使用该帧捕获的矩阵及当前生产几何重建投影：主体 part0 和特殊 part8 同属 `native_4a0810c4`，两者无蒙皮字段；part8 重建位置与真实 submitted 位置的最大差为 `3.3583247213338554e-7`。part8 是原本较小的刀身下部部件，屏幕顶原点边界约 x626–635、y368–387，落在该观察角度的角色头部附近；截图上方较长青色刀刃不是这一整块特殊层的范围。

32 个已记录位置中，CPU 九点网格检查有 27 个没有主体刀几何覆盖，另外 5 个的主体刀深度也比实际 scene depth 更远（差 `0.00012096 … 0.00024396`）。因此主体刀本身不能解释这些更近的实际遮挡；截图支持角色自身遮挡。48 个 part8 三角 UV 重心在当前主体 atlas 的最近 alpha 样本均为 0，也没有证明重复不透明绘制遮住了整层。这里**未证明共用 pose 损坏，也未证明整层不可绘制**，后续真实轻击得到非零像素已进一步排除后者。

该审查是 CPU 重建，不是实际 Iris 主体 draw 的顶点/对象 ID 捕获；仅分析 witness 保存的 32 个重心及各自离散 3×3 网格，不是完整连续光栅化。Photon 抖动、实际主体 shader 位移/顶点 uniform、过滤后的 alpha 覆盖和驱动光栅边界未逐像素捕获。因此不能据此关闭 MATERIAL-04，不能据此认定或修改全局刀剑握持/姿态；没有移动生产部件、删层或关闭深度来掩盖遮挡。

### 新定位并修复的 variant16 真实采样缺口

新鲜原 `80CFBFD2` 纹理包含 9 级 mip，原 t4/s3 由 TFX 绑定 sampler index2，filter21、repeat UV、bias -0.5。旧生产 variant16 使用单层 `sampleRepeat` 固定 mip0。用新鲜原 DXBC、实际纹理、4 种 UV/尺寸 × 3 时间 × 3 能量（0、0.5、1）的 36 案严格比较，原生产最大归一化误差 `14.953727722167969`，未满足 `0.005`，回执 `bequest-fresh-pixels-second.json`/日志保留 FAIL。第一轮开发工具误取 Frame extern1:1，实际原表明确为1:0，失败日志 `bequest-fresh-pixels-first.log` 也保留。

当前共用 variant16 路径已改用既有 `sourceLinearMip`，实际走 `bowForwardShader` 的原隐式 lambda、逐整数 mip 硬件双线性及原三线性权重。使用原 9 级纹理与 `MaskLod=[-0.5,0,8,1]`；不改变原色彩/alpha、band、时间或能量表达式。共用转换器 `blade_mask_sampler` 按实际 TFX 绑定取 sampler，拒绝缺少/截断/错尺寸 mip 链和不兼容过滤。当前仓内全部 variant16 消费者为遗赠这一个 profile；实现未按 weapon ID 特判。

- build 候选 36 案最大误差 `2.0201159713906236e-6`；随后对**已应用的正式 shader 展开与正式 profile**重新执行相同 36 案，结果相同，回执 `bequest-fresh-pixels-production.json`，`candidate_source_sampler=false`，executed/production GLSL SHA 相等。
- 36 案中所有能量 0 在原 PS 和生产两侧均为 0 像素；所有 0.5/1 双侧均有非零像素。因此该独立采样结果不能代替上述实际场景遮挡失败。
- 正式 profile 只增加 `layers[0].mask.mips` 与 `layers[0].mask_lod`；移除这两个字段后精确复原修改前 SHA256 `977e28c61ec093cc0709ba58594a3f0100354ee7f83d2699ac75377bc003a363`。证明位于 `mip-profile-exact-delta.json`。9 张 mip 均已有相同内容地址的共享资源，本次新增 PNG 为 0；所有骨骼、用户模型、图、UV 和动画原样保留。
- `tools/weapon_pipeline/test_blade_source_sampler.py` 三项测试含当前原绑定正例及 9 个坏链/绑定/采样负例，日志 `blade-source-sampler-unittest.log`。14 个本轮相关生产/工具/开发文件 SHA 清单为 `material14-production-freeze.json`。

此采样修复已获得上述真实 Photon 满能量/耗能局部像素证据，但完整三状态整轮验收仍未通过，普通动态发光仍不在本次新增准入范围。独立 GPU 复跑入口：`python build/weapon-six-items-20261013/material14/check_bequest_fresh_pixels.py --out <新回执路径>`；默认严格执行当前正式源码和 profile。`--candidate` 是旧候选实验入口，不是生产验收命令。

## 普通动态发光：原所有权新闭合与真实缺口

`80D0307C` 输出 17 依赖 `49FCE899` 与 `90DE3A24`。`49FCE899` 的原名为 `damage_type`，已有显式 MC inventory element palette 适配；本轮没有新增/猜测元素语义。`90DE3A24` 使用 C33EAB31 阈值，并保留原插值 mode2、rise2、fall999。原 C33 getter 已具体定位，不再笼统写“图空所以不存在 provider”：

1. 当前遗赠 inventory 的 `80CEB992` definition `808034B2 @ 0x1A10` 与 runtime `808034B1 @ 0xC0` 相互引用。
2. 自有 property `0x1F20` 引用 `80CEBE23`，标签 `C33EAB31 @ 0x1F40`。该 accessor 为 float4 interface `808098D2/808098D3`，owner `80802E05`、selector 8。
3. 当前继承链为 `808034B1 → 808034C5 → 80802E05 → 80802EA9`。注册 `FA4421…FA6168`、descriptor `143ED0050`、record `143ED4710`、table `142393EF0` 将 selector8 绑定 `B049B0`。
4. `B049B0 → FA3340` 读取此 runtime 的 `+0x2C0` 编码数值，调用 protected key `953D386` 解码后 splat float4；dirty byte 为 `+0x963`。setter `AFBAB0` 在 `AFBDD1` 写回编码值。已保留 36 个具体 caller 和源指令。

原 value 的实际名称、单位和实时 writer 时序仍未闭合；本轮没有把它猜成 ammo、ADS、firing、draw 或 MC sword energy。现有 `2814F006` 能量属性是独立 `80CEB9C7 +0x688 → 80CEBB74` 链，不能作为 C33 的替代证明。普通动态发光仍未生产启用。

所有权回执：`current-native/bequest-current-provider-receipt.json`，可复跑脚本 `audit_bequest_current_provider.py`。当前 EXE SHA256 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`；恢复映像 SHA256 `215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064`。该映像不是已初始化真实游戏；getter 未冒充实际执行通过。对象图 SHA256 `1e0fa374b09a1242bbba15d24d6ee684289dba60180e7d982bef4901c32e10e7`，当前 source sidecar 和 inventory/component/accessor provenance 均在 `current-source/`。

## 已生产接通的共用修正：object VM 比较运算

当前 object VM `443750` 的 opcode `0x0A` 跳到 `443BEA`，原指令以 `cmpltps top,previous` 后 `andnps one` 执行 **not(top < previous)**，等于边界必须为 1。这与 TFX 的 opcode `0x0A / less_than` 是不同表。此前 object 解码器明确拒绝该运算；本次补全，不将 TFX 表改成另一语义。

共用 AST `not_less_than` 已接入 `source_object_channels.py`、`reticle_material.py`、正式 Java `NativeObjectChannels.Expression` 与 `NativeMaterialTime.Expression`。没有按武器 tag 特判，没有改已有生产 profile 或自动放行缺 provider 的图。

新鲜 14 个自有图覆盖现有 16 个 profile，82 个原通道因此可解码。全部 owner/channel/profile 及 SHA 列于 `object-compare-final-checks/receipt.json`。281 组含边界、符号零、极值和非同值 lane 的比较，另加 82×8=656 组当前真实原 bytecode，合计 937 案与未修改当前 VM 的四 lane float32 位完全相等。负控包括 TFX 错误语义 45 案、反转栈序 236 案、3 种坏 bytecode；未知 C33 依旧抛出 `Unbound engine leaf C33EAB31`。

当前两 Java 求值器从正式源码原文提取，经独立 javac 后执行全部 937×2×4 lane，回执 `object-compare-java-final/report.json`；16 项 Python 单元通过，日志 `object-comparison-unittest.log`。这些是共用运算实现验收，不是普通动态发光视觉通过。

正式可复跑入口为 `tools/weapon_pipeline/check_current_object_comparison.py`。负对照旧解码器位于 `object-compare-before/source_object_channels.py`，严格校验原 SHA `c57cee27bdaecae4fd426fef69808a63e10a7b9bf8c2907189f1d745f2c40187`；只用于证明原 unsupported 边界，正确性 oracle 始终是当前原指令。早期 build 入口原文本另存 historical；不能把当前生产代码再次当旧 unsupported 基线。

```powershell
python tools/weapon_pipeline/check_current_object_comparison.py --out build/weapon-six-items-20261013/material14/object-compare-new
python tools/weapon_pipeline/test_bow_current_object_java.py build/weapon-six-items-20261013/material14/object-compare-new/production-fixtures.json --out build/weapon-six-items-20261013/material14/object-compare-java-new
```

截至本记录：MATERIAL-01 为既有修复的新鲜严格采样与 Photon 通过，待用户验收；MATERIAL-04 原 mip 采样修复已生产接入并通过正式 GLSL/原 DXBC 36 案，真实 Photon 已有满能量和耗能局部通过，但最新有限动作窗口仍失败、完整同实例三状态可见性及普通 provider 均保持开放。按用户最新要求，当前先做武器测试，统一 build、核包和安装等待元素接入稳定；未安装，也未宣布运行中的游戏已加载新正式包。
