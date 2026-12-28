# PIPE-02 与武器续修 — 2026-10-11

本轮从实际安装 SHA256 `e9de846958fe1163bbd61a63cb062c269ac0ead7520685fb4163e9fbba3fe7c4` 接续。工作区开始清单为 `build/weapon-pipe02-20261011/workspace-start.json`。运行版本为 Minecraft 1.21.1 / NeoForge 21.1.233 / Java 21；按用户最新要求只跑 Photon。无时辩解、职业技能和元素接入继续暂停。本轮已于18:06:30（UTC+8）完成正式构建、核包、备份和安装；实际测试与仍未完成边界分别记录如下。游戏需要完全退出重启，未声称运行中的会话已加载新包。

## PIPE-02：主姿态、原名称及辅助源行已迁移，完整转换仍开放

`tools/weapon_pipeline/decode_latest.py` 中旧兼容 oracle / 解码实现已移除，仅保留当前元数据解析所需的纯相对指针 helper；旧 `LatestRuntime` 和 CLI 继续在接触输入或目标目录前拒绝。没有为旧 batch、resume、HTTP 或整枪安装重新开门。

新正式工具入口为 `tools/weapon_pipeline/current_pose_decoder.py`。它复用现行独立 codec 1/2/3，并用当前原指令 DC9D80、原 root/mask 初始化与严格内存范围执行 primary 控制骨架数学。代码和数据都来自当前版本；没有加载旧 EXE、旧 DLL、兼容缓存或历史姿态对照。实际节点数取 typed rig/skeleton，限定 1–128；clip 与 rig 的全部有序 group 必须逐项相同，不能只比较总数。完整 S/R/T、目标 permutation、原 source frame 范围及输出全部写入/有限值/毒值独立性均执行验证。

当前原 EXE SHA256 为 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`，原指令映像 SHA256 为 `215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064`，版本 `245048.26.10.05.2202.v500_live.main` / Steam build 25753312。入口每次核实际安装 EXE、映像和新提取回执的版本、标签、长度与 SHA，不把本页指纹当永久有效。

本轮用现行 `read_tags.ps1` 重新读取 8 个实际资源，回执为 `build/weapon-pipe02-20261011/current-source/raw/extraction_20261011T090237323.json`。明日之眼 `80A8A19D` 与自有 rig/skeleton `80C3492F / 80C3492E` 完成 193 个采样；挽歌空中三片 `80A8A927 / 80A8A90C / 80A8ABB0` 与 `80C3AC72 / 80C3ABDE` 完成 151 个。合计 **344 个当前主姿态、原骨架数学、原名称通道及辅助源行采样点**，最终 CLI 输出分别为 `eyes-primary-named-aux-final/`、`lament-air-primary-named-aux-final/`。首次主姿态采样执行第二毒值比较；原名称与辅助源行的每个采样均执行两组输出和请求 padding 毒值比较。独立数学对当前原指令的名称通道最大误差为 0，辅助源行最大误差为 `1.1920928955078125e-7`（门槛 `2e-7`），不能把这一误差称为完整片段或运行时组合误差。

原 stream mode 位于 `0x146`，composition byte 位于 `0x181`，二者分开；不再把空中片段的 stream mode 1 错当加法组合。当前只接有完整显式 primary S/R/T 的 composition 0；稀疏通道、层组合、未知类别和越界时间直接拒绝，不猜 identity、默认姿态、FPS 或动作别名。默认主通道输出为 `.current_primary.npz` / `current_primary_pose_v1`；显式 `--include-named-channels` 输出为 `.current_primary_named.npz` / `current_primary_and_named_channels_v1`，保持兼容。再显式加入 `--include-auxiliary-source-rows` 时使用独立的 `.current_primary_named_aux_sources.npz` / `current_primary_named_and_auxiliary_sources_v1`，状态为 `PASS_CURRENT_PRIMARY_NAMED_AND_AUXILIARY_SOURCES`。这些输出均不可被旧整枪缓存当作完整片段；全部输入先校验再创建输出目录。

新增共用 `current_auxiliary_channels.py`，从当前 `51A9D0` 的名称数组及标量／向量 mask 绑定到原 source ordinal，沿实际 `51CBA0` 分发复原 type 1/2 标量和 vec4 通道。原名称哈希完整保留，不把哈希猜成 ADS、firing、draw 或骨骼。该模块 16/16 检查通过，证据 `named-auxiliary-source-final/receipt.json`；首轮负例测试改错 schema 偏移的 FAIL 保留。工具统一按资源类别与实际布局分派，没有为本次四片资源增加标签特判。

新增共用 `current_auxiliary_pose.py` 独立导出 raw `+30` 的 typed `80808B2A / 80808B2D` 源行、原 signed mask bit、raw `+38 / +40` 两路权重与 `+48` S/R/T，按源行 ordinal 对齐，未把 ordinal 当骨骼索引。严格核 typed 类别、1–16 行、0–1023 mask 范围、完整 S/R/T、有限值和曲线存储边界；沿当前 `D79980 / D79870 / D79960 / D798B0` getter、type 1/2 消费者与 `1751455..17514C1` 四元数归一化指令逐采样对照。独立 16/16 检查及 344 点回执为 `auxiliary-source-rows-first/receipt.json`，与最终联合 CLI 关联同一源 SHA、提取回执、原指令映像和实际 NPZ 数组。四片分别有 2 / 1 / 2 / 2 个源行；`80A8A927` 第一行虽 raw38 权重为 0，其真实动态 S/R/T 仍完整导出，没有把零源权重猜成最终禁用。type 1 原对照使用当前序列化 starts 快照，不宣称恢复其运行时初始化。

**仍未完成**：原辅助流的实际 active mask 选择、运行时 collection/外部权重、最终通道绑定与 primary 组合、完整混合调度、实际运行时 rig/view 选择和外部 IK。源权重 clamp 与运行时权重乘法明确未应用。输出明确 `source_auxiliary_rows_applied_to_primary=false`、`whole_clip_decoded=false`、`whole_weapon_export_allowed=false`，辅助子报告的 active mask、runtime collection、physical owner、bone assignment 和 primary combination 也全部为 false，辅助资源登记 `applied=false`。因此整枪 source/direct 安装仍关闭，空中原动作没有仅凭 primary 或辅助源行输出进入 MOD，PIPE-02 不标完成；这与本轮现有武器 MC 功能修复分别验收。

最终工具源码的 45 项测试通过，覆盖旧入口/缓存门禁和 10 项当前源准入/真实数学检查（含三时刻联合辅助源行与输出前拒绝），证据 `tool-tests-final-third-receipt.json`，测试期间源码未变；独立名称 16 项与辅助源行 16 项另保留各自回执，不由工具 45 项代替。首轮组合测试因子进程 GBK/UTF-8 诊断流不一致失败，日志 `tool-tests-first.log` 保留；后续 runner 设置 `PYTHONUTF8=1`，没有放宽生产断言。更早的 primary-only、named-only 输出和回执保留为历史，不作最新工具的最终交付证据。

## 挽歌与提前接段

本轮在已有三实例机制上加入真实 MC 盾牌穿透，保留归属、原伤害事件和其它防御；普通挽歌及另两剑不会获得穿盾能力。特殊重击新增当前原 `A640→B000→6250` 普通第三轻击候选，使用原 float32 窗口 `.233 / .8 / 1.6`。松开格挡才按现有 MC 上下文选择普通轻击；继续按格挡拒绝该提前候选，保持全长队列。原地面窗口现合计 25 个。详情与未完成的独立伤害时刻、空中完整片段、蓄能减伤及冠军 consumer 见 [挽歌专项](WEAPON_LAMENT_SHIELD_AND_HEAVY_EXIT_2026-10-11.md)。

## Photon 运动历史

共用刚性网格、GPU 蒙皮和第一人称原版手臂的上一帧姿态接入实际 Photon solid 绘制与 composite。GPU 蒙皮复用原一次 compute，额外输出上一帧 clip，不重复求骨架、不添加第二次 dispatch。实现不追加几何 pass、不逐帧重传整枪、不作生产 GPU 回读；原透明裁剪、深度和 TAA 保留。所有路径按实际 renderer、网格与 shader 能力准入；枪号及 UUID 只隔离历史身份，不用于逐枪特判。29 个本轮生产改动中检查了 20 个共用渲染文件，无武器型号字面分支，模型和动画改动为 0；证据 `shared-path-scope-audit-final.json`。字面扫描是共用调用流代码审查的补充，不代替视觉验收。透明／发光层、自定义手臂及远端人物不由其它路径的计数推定通过。实现与最终实机结论见 [运动历史专项](WEAPON_OWNED_MOTION_IMPLEMENTATION_2026-10-11.md)。本轮三弓释放截图仍见历史轮廓，GHOST-01明确保持视觉失败；实际路径消费通过不能关闭残影。

## Photon 完整动态材质的原 shell 输入

共用 `dynamicMaterial` 的原 shell 发光输入已接入实际 Photon PBR producer：绘制选择只冻结输入快照，在真正 batch setup 时消费；同一颜色纹理的两个武器身份可在同一帧按 HIP→ADS→HIP 重算并恢复，世界绘制不借用第一人称 ADS。原 raw RGB 与原 u16 发光权重分别保留，没有把未知 view 输入猜成已恢复。该路径不新增生产同步 GPU 回读或逐帧整枪上传；像素回读仅在开发 fixture 中进行。

新鲜实际回执为 `build/weapon-pipe02-20261011/dye-shell-photon-final/actual-client-receipt.json` 与同目录 `run-acceptance.json`，**8 个选择全部通过**，测试期间生产及开发源码未变、临时配置已精确恢复。其中 4 个完整动态材质选择均验证真实 GPU PBR 更新、原 companion 纹理复用、双身份、同帧 HIP→ADS→HIP 和 world 输入。每案读取原 program 的 4 阶段像素，原 CPU/GPU 最大误差不超过 `0.001840605`（门槛 `2/255`），ADS 实际改变 2–3 个颜色通道。`weapon_1392919471` 的原 `raw_color_uses_dye=true`，两个选择分别覆盖 63,507 个应染色 shell texel；`weapon_4230965989` 的原标志为 false，两个选择应染色 texel 均为 0，继续使用原 raw RGB。后者实际 PBR recipe 有效并不意味着 raw RGB 应染色；安装门禁按当前元数据逐 program 验证这两个分支，不按武器 ID 特判。

其余 4 个静态材质选择保留现有 Iris fallback 与 PBR companion；一案继续覆盖已有动态 Tint，三案严格记录原源贡献为零且没有动态绑定。**仍开放的边界**：本轮按用户要求仅验 Photon；无光影不新增验收结论。Photon 静态材质的实时 shell 输入仍未恢复，原 view-dependent color 仍明确为 false；本轮完整动态材质通过不能关闭所有 MATERIAL-03 场景或其它未恢复的原动态输入。

## 游戏验证、正式构建与安装

最终生产清单 SHA256 为 `e3be72573682869b02fa988f6fce5c331ea0751b87e851979c8c4311c2df5cca`，开发测试清单为 `93cb90790c1c6faa370ce2848014b17d6dc4ab13b3154a59c6512b3c2112d217`。下列最终回执均核实际当前源码逐项一致，测试期间未改源码；客户端实际 Photon / PlayerAnimator 已启用，GL错误0，临时配置精确恢复且用户配置未修改。本轮按用户要求没有补跑无光影，也未覆盖第二真实客户端或远端多人。

| 验证 | 新鲜证据（相对 build/weapon-pipe02-20261011/） | 结果和边界 |
| --- | --- | --- |
| 当前转换链 | tool-tests-final-third-receipt.json；named-auxiliary-source-final/receipt.json；auxiliary-source-rows-first/receipt.json；eyes-primary-named-aux-final/；lament-air-primary-named-aux-final/ | 45项工具、16项原名称、16项辅助源行独立检查；四片344点当前原指令/两毒值对照。完整组合仍false |
| 共用运动数学/实际Photon扩展源码 | ../weapon-repair-20261011/owned-motion-preparation/gpu-final-checks/checks-receipt.json | 897项断言、冻结22份实现文件；不是实机视觉验收 |
| 挽歌服务端最终 | lament-server-sixth-receipt.json / .log | 26/26；对应上述生产及开发清单 |
| 三剑实际客户端 | sword-owned-photon-final-second/actual-client-receipt.json / run-acceptance.json | 3连段、3实例场景、7提前接段及7截图、6真实MC盾牌场景；按住格挡拒绝普通提前接段 |
| 三弓实际客户端 | bow-owned-photon-final-second/actual-client-receipt.json / read-only-motion-audit.json | 三弓×6状态18案通过；有效GPU前帧绘制13420、前帧顶点559404249，153383次附件恢复全成功，生产回读与CPU变形计数0；每案常驻稳定段至少80帧，无连续整网格上传增长 |
| 三弓实际截图 | bow-owned-photon-final-second/visual-review-final.json | 主线程查看三张新释放截图仍见历史轮廓，visual FAIL_OPEN；不宣布手臂、全人物或所有层无残影 |
| 原shell动态材质 | dye-shell-photon-final/actual-client-receipt.json / run-acceptance.json | 8选择通过，含4完整动态材质；原dyed/raw两分支、双身份及实际像素核对通过，view-dependent color仍false |
| 正式构建 | formal-build-receipt.json / .log | check build verifyGunDataParity全部通过；Gradle test为NO-SOURCE，独立Python/真实GameTest/客户端回执另列，不冒称常规单测覆盖 |
| 正式包与安装 | package-audit.json；install-acceptance.json | 1,892个生产class、10,506份资源逐字节核包；开发测试/开发mixin未入包，90份已有模型/刀剑动画及37份弹体/射线/tail profile保持 |

失败记录完整保留：工具诊断GBK编码、原名称负例偏移写错、服务端第一轮并行接口编译及后续fixture碰撞/加载/格挡等待问题、旧sampler单元冲突、GLSL400 storage block编译拒绝、旧刀剑10000生命值超过MC上限、早期材质诊断缺dev mixin等。旧PASS及旧清单不替代本表最终回执。旧弓最终边界门禁拒绝也保留；只读helper验证最后detail多一帧的严格前缀和原计数，不改写实际回执。材质门禁早期对所有原raw分支要求染色texel>0的错误已按原flag修正，11种篡改仍全部拒绝，无武器ID例外，见installer-material-branches-readonly-check.json。

安装位置：`E:\minecraft\.minecraft\versions\1.21.1-NeoForge_21.1.233\mods\destiny2mod-1.0.0.jar`。时间：`2026-10-11T18:06:30.557636+08:00`。SHA256：**`d117f9e17bc5423454fb371192c8ff0cf7dccf0b425573a11531522b99bfc20f`**；1,275,142,268字节，协议19。旧包SHA256：`e9de846958fe1163bbd61a63cb062c269ac0ead7520685fb4163e9fbba3fe7c4`；备份：`E:\destiny2mod-template-1.21.10\build\weapon-pipe02-20261011\before-pipe02-20261011T180627+0800.jar`。核包工具自身SHA256为`351cbfc6018f63e94ba67647a5f0275b5091f908382c49b5913371ef79e08882`。未制作分发压缩包。

**必须完全退出并重启游戏才能加载新包；没有声称当前运行的游戏已加载。** 本轮完成的是可交付的共用路径与具体MC功能；PIPE-02完整组合、挽歌完整原特殊重击、SWORD-04原完整取消、DIVINITY-01、BOW-03原provider及GHOST-01残影视觉仍开放。NTTE及职业/元素继续按用户要求暂放；不新增用户确认关闭项。
