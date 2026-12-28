# 神性世界弱点球：原 FX 来源复核

2026-10-11 最新纠错见 [当前拥有者与神性自身命中路径](DIVINITY_CURRENT_OWNER_AND_HIT_ROUTE_2026-10-11.md)：下文追踪的 `80CEEBD3→80CEFC6B→80CEE25E` 已闭合到牵引器的当前原拥有者，不能当作 Judgment 已选择的球；三个 protected 入口已继续恢复，历史“入口尚不可读”不是当前终点。原弱点球视觉仍开放。

本轮用户指出弱点球贴图/效果不对。该问题成立：当前 `DivinityCageRenderer` 绘制的是 MC 程序球面，贴图为 `destiny2mod:textures/effigy/white.png`，并使用自定 rim 与 Penance pulse。它不是已经恢复的原神性世界球贴图、网格、shader 或 emitter。此前八项服务器和普通/Photon 客户端机制烟测不能证明视觉还原正确。本次源检查没有改战斗、碰撞、注册、共用 HDR 路径或渲染器，视觉请求仍未完成。

独立来源回执：`build/divinity-world-cage-20261008/world-cage-source-audit.json`。工具 `tools/weapon_pipeline/audit_divinity_world_cage_fx.py` 逐项核对最新原文件 SHA，保存材质、贴图槽、shader SHA、粒子 VM 输入、原组层级及有限检索范围，`original_world_cage_chain_closed=false`、`correct_original_cage_renderer_installed=false`。

## 已核对的真实原引用

源为 `latest_20261007_4103414242`，inventory `4103414242`、pattern `80CED382`、content group `A0F15396`。`inspect_divinity_world_fx.ps1` 通过 Charm 原类型读取这个唯一选中组的全部 18 字段，保存 `selected-pattern-fields/selected-pattern-fields.json`。不能把 252 组共享 `80CF2D37/80CF2E98` 的所有相邻实体归给神性。

原选中效果 owner 为 `80A6DCDB`、`81203869`、`80CF8685`。其中 `80CF8685` 确有 beam、prism、impact 分组；组名和资源拥有关系尚不是 Judgment 对目标创建弱点球的实际调用。神性原 barrel 组件 `80CEC377` 的 hash64 外部实体引用只到 `80CEC7B9`，该实体无静态 model，其 `80CEC7B8` 原字段包含 projectile_lifetime/armed/attached/bounce；不能将此弹道配置当作球网格。

枪身 beam/prism 节点 8/9 引用 `80CF77BE/80CF77C4`，VM 需要未恢复的 `9F03B41A`。impact/prism 节点 41–44 引用 `80CF71CB/80CF71D1/80CF71FD/80CF7224`，VM 需要 `9F03B41A` 和 `C891C6DD`；其真实材质依次为 `80CF71BE/80A6CB33/80CF71FA/80CF721A`。本轮已闭合这些候选自身的材质/贴图/VM 引用并保存，但**没有将它们认作世界球**。例如 `80D8A448` 是通用圆光晕，`80D8A2FF` 是碎石图集；贴图确属原文件，不等于其用途是弱点球。没有把这些素材套到 MC 球上。

## siphon/overload 候选及边界

原词典 `siphon_gun_overload` 重算 FNV-1 为 `71801682`。在神性所属包族 `_027[6-9ab]_` 的 29617 个 typed tags 内，它唯一命中组件 `80CF0810@0x90C`；组件 native body 为 `808032E5`。反向查询实际找到 owner 实体 `80CEFF84/80CF0812`，它们无静态 model，并引用同一序列 `80CEBF5F`。该序列实际拥有 `80CEACE1/80CEACED/80CEACFC` 三个 particle。

这条链同时包含原 `strength/weaken_target/time_remaining`、`void_damage_bonus_to_weakened`，序列含 combatants/swarm/head/body 分组，并由另一个 `80CF01E7` 实体共享。因此它目前是共享 weaken 状态候选，**不能仅靠 overload 名字认作原球生产者**。它可能参与神性的目标响应，但该可能性不是已证实的球 FX 分派，也不能凭上述字段排除它的全部参与。此候选没有安装到球渲染器。

检索回执保留了四个有限范围：原 Judgment/Penance 五个 sandbox 身份在 259056 sandbox tags 的直接序列化引用查询为零；八个相关原词典 hash 加 `80CF0810` 的同范围查询为十个资源；两个 owner 实体和序列在 107362 sandbox_weapons tags 的反向查询为七个资源。零结果只描述这些资源范围与精确匹配方式，不说明效果不存在或永久无法恢复。

## 尚未闭合的准确接口

仍缺 **Judgment 在目标上创建 critical volume → 原世界 FX entity/sequence 的实际分派**，以及该效果的目标附着、状态输入和 emitter 时序。当前没有一个可据此认定为原球的独立 material/texture/mesh/emitter 组合，不能通过近似调色、原枪管 prism 或准星贴图补足这条缺口。

下一步应从当前版本 native action/status/critical-volume 分派恢复实际资源入口，再沿实际引用解码效果。当前本机 Steam 安装 `Destiny 2/destiny2.exe` 已确认存在，版本 `245048.26.10.05.2202.v500_live.main`，SHA256 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`；已有 PE 只读检查尚未恢复相应 getter/dispatch，不能误称机器只有旧 SK2999 image，也不能将 getter 尚未恢复说成永远无法恢复。详见 `docs/NATIVE_WEAPON_INPUT_PRODUCER_AUDIT_2026-10-08.md` 与 `build/divinity-completion-20261008/native-leaves/current-installed-executable-receipt.json`。

复跑选中组字段检查：

```powershell
pwsh -NoProfile -File tools/weapon_pipeline/inspect_divinity_world_fx.ps1
```

复跑源 SHA、候选链和范围回执校验（使用本地原资源依赖路径）：

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline;E:/A1/fallen/blockbench_native_animation/recipe'
python tools/weapon_pipeline/audit_divinity_world_cage_fx.py
```

没有运行 Gradle/MC、安装 JAR 或提升原球 FX 完成状态。现有八项服务器机制通过记录保持原范围。

## 目标响应族的有界续查：真实球面生成已经找到，用途仍未接到 Judgment

本节是源文件检查阶段的记录；其中“尚未运行 GPU/恢复当前 native”的状态已被后文实际离线恢复和预览覆盖，Judgment 选择仍未证实。

本次沿上述 overload 目标响应的实际 incoming/child 引用续查，没有重查武器选中组 18 字段，也没有从贴图颜色或 `geometry_mode=0` 判断用途。新增统一回执为 `build/divinity-world-cage-20261008/target-response-fx-closure.json`，复跑工具 `audit_divinity_target_response_fx.py` 已通过，包含 9 个粒子声明、9 个 VM program、9 组 raster 材质和 6 个原 compute shader 的原引用/SHA。**这些进展证明原资源中有球面生成路径，仍未证明哪一层由神性 Judgment 选择。球贴图修复尚未交付。**

`80CEE25E` 是实际 `80808179` 序列。三个 `80803F24` work 的 `+0x160` 不是就近猜测关系：它们的 `80803F2A` typed array、每行 `+88` relative pointer，确实分别指向 `80803F31` entity records 或 `80803F33` damage records。实际创建引用为 `80CF0812`、`80C3A30F`、`80C3A420`、`80CF086E`，damage definitions 为 `80CEFC65/80CEFC67`。这些实体及实际子实体 `80C3A2FF` 均无静态 model；此范围内没有找到可照搬的原球网格，不能将 MC sphere 标成原 mesh。

该序列唯一实际实体 owner 为 `80CEFC6B`。对这个 owner 的精确 incoming 查询，在限定的 107362 个 `sandbox_weapons` typed tags 中只找到 `812EEF2C` global-name 表和 native 配置 `80CEEBD3`。后者 `80802AA1` body 为 `0x9A0`，`0xBE8` 的原 hash64 指向 owner；原字段包含 `distance_absolute/distance_fraction/armed/attached/bounce/bounce_count_anywhere/projectile_lifetime`。这是已选目标响应族的一条实际投射物配置入口，**不是已经证实的 Judgment critical-volume 调用**。没有据此继续扩大包内候选搜索。

资源角色必须分开：`80CF0812` 的 `80CEE26D` 包含 `weaken_target`，`80C3A30F` 的 `80A5B8B7` 包含 `ability_suppress/suppress`；它们属于可共享的目标状态响应。点发射三层与旧 weaken 三层的 PS、VS、TFX、cbuffer 完全相同，是共享材质的肯定证据。不能仅凭 `siphon_gun_overload` 标签将整个响应族改称神性球，也不能凭共享性排除所有可能参与。当前排除的是“将它们直接选作已还原 Judgment 球”的交付结论，而非声称这些资源永远不会被神性调用。

### CPU 与 GPU 的实际位置运算

独立 CPU 回执 `emitter-review/emitter-source-review.json` 校了原声明/program/sequence SHA，以及旧 build86657 五段实际 CPU consumer 的 SHA。最新三层 selector 为 `2/3`，与旧原 CPU 的 sphere helper/径向速度 consumer 在结构上同源；本轮没有恢复最新 executable 的 CPU ABI，因此保留这个版本边界。`geometry_mode=0` 只描述每个粒子的渲染几何，**不排除许多 sprite 构成球壳/体积**。

- `80A5B984 →80A5B97D`：stage6 随机值 `R` 驱动 stage2 的 radius=`0.15−0.1R`、speed=`0.1+0.4R`、lifetime=`1.5+R`；axis descriptor 的原值是 `[1,3,1]`。在已核旧 CPU 模型下，本地位置为 `normalize(randomCube)*radius*[1,3,1]`，是椭球面采样；速度沿生成位置向外。没有把 bank6 默认向量当作粒子初始位置，也没有把这些本地数值直接认作 MC 世界半径。
- `80A5B993 →80A5B985`：声明 `+08/+0C/+14` 实际引用 `80A5B98D/80A5B98E/80A5B98F` 三个 compute material。原 birth DXBC 明确生成 `normalize(randomCube)*0.25` 并给径向速度 `2`；update 对目标变换点施加半径 `0.25+0.5*原出生随机值` 的径向修正，再叠加 turbulence/场景外力。因此 GPU 路径确有球壳形成能力，不能因为 CPU descriptor 为 `255` 将它填零或排除。
- `80A5B9A4 →80A5B994`：实际 compute 为 `80A5B996/80A5B997/80A5B99A`；birth 位置为 `normalize(randomCube)*1`、径向速度 `2`，update 同样含随机半径壳修正。该修正不是硬半径边界，仍依赖原场景输入。

六个 compute DXBC/HLSL 与 TFX 已保存在 `target-compute/compute`。专用提取工具 `inspect_divinity_target_compute.ps1` 只读取上述六个明确引用，避免通用 Pixel/Vertex exporter 对 compute 空 shader 的错误假设；`audit_divinity_target_compute.py` 已通过并生成 `target-compute-source-review.json`。HLSL 是保留 UAV/thread 未支持声明的反编译检查文本，没有把它改成猜测的可执行 shader，也没有运行该 GPU 效果或将其接到 renderer。

### 附着与准确剩余缺口

球三层由 `80A5B9A5` 的 work `2/4/5` 实际拥有，均 parent group1 `C32B1E2B` →group0。根内部 `80809530/80809531` 的 reciprocal ownership 和 `953B/9539/9538` typed 表可复核；其原名表确有 `body/center_of_mass/world_space`。这比仅看到标签更窄，但 `9539` 的 kind/index 到实际 particle transform consumer 的 native 语义尚未恢复，不能把 kind9/index63直接写成“目标质心已绑定”。`414428AF` 的 VM channel 与原目标剩余状态、GPU `cb9` frame、`cb0[25..28]` 场景变换及场景力纹理也尚未在这条执行路径上绑定。

完整附着回执 `emitter-review/placement-review.json` 已保存并严格解析通过；它还双向核对了三个 work 的 parent 和 group children 数组。名表与原始 accessor kind/index 的对应为 `body→2/60`、`center_of_mass→9/63`、`world_space→1/95`；这些数值保留为源字段，尚未赋予未恢复的 native 消费语义。

另一个实际子实体 `80CF086E` 的 native `8080BDB5/BDB6` 与 accessor `8080BDB8/BDB7` reciprocal 引用已核实，但 native 类型身份尚未知，**不能先称它为 critical-volume producer**。它配置的 `80CFD327` 是 `80803F70` damage definition；其外部引用包含 sound-event schema `80809738`，尚未提供可确认的原 cage FX handle。

因此此轮精确缺口为：**当前版本 Judgment critical-volume 的实际 native producer/调用点 →所选 FX handle**，以及该 handle 的 target/root accessor consumer 和 native emitter/scene inputs。当前 Steam exe 已存在且版本/SHA 已核；下一步是从当前 image 恢复这条 native 接口，不能继续以资源 parent 猜测补齐分派，也不能将未恢复说成永远无法恢复。没有已闭合的 Judgment 层可安全安装，故本轮保持 renderer、战斗、碰撞、八测通过范围与现有 JAR 不变。

## 当前程序离线恢复与独立原程序预览

本轮已对上述本机 `245048.26.10.05.2202.v500_live.main` 实际执行离线 TLS bootstrap；不是继续只看旧 SK2999 synthetic image。新工具 `probe_divinity_current_native_image.py` 解析该确切 SHA 的 PE、导入表及 TLS callbacks，仅在 Unicorn 虚拟 CPU/内存中执行原指令；没有启动 Destiny 2 进程、加载游戏 DLL、注入、联网或把未知调用替换为成功。允许的 OS 模型只有实际只读 `GetSystemInfo` 与明确的 synthetic-image `VirtualQuery/VirtualProtect`；未知导入、未知地址和 syscall/sysenter 均停。恢复中的 image、stack、CPU context 和逐批 SHA 日志保存在 `current-native-review/bootstrap`，不能将中间 image 称为可运行原 EXE。

SHA512 长阶段没有用旧地址直接跳过：先按旧 prologue 作为搜索线索，在当前程序唯一定位 RVA `0x6BE1D25`，再用当前原指令对零、全 FF 与随机 state/block 共 32 组执行。全部 216 context bytes、返回值和 callee-saved registers 一致，写入限定为 context 与 synthetic stack，才启用等价的标准 OpenSSL compression 加速。工具 `verify_divinity_current_bootstrap_sha512.py` 和 `current-bootstrap-sha512-equivalence.json` 保留该当前版本验证。此结果只证明 bootstrap compression，不证明游戏 getter、CPU emitter ABI 或类型身份。

独立预览工具 `preview_divinity_target_native_layers.py` 已实际运行两条 GPU 层的原 birth/update/prepare DXBC、原 VS/PS、完整原 texture mip、sRGB 和原 `ONE / INV_SRC_ALPHA` blend。`native-layer-preview/receipt.json` 保存各源 SHA、局部 state 范围、9 个时刻输出及输入契约；`original-target-gpu-layers.png` 可直接审查。两条 GPU 出生半径分别以实际输出核对为 `.25` 和 `1`，误差要求 `<1e-5`。另一个 CPU 层执行原 VM 的所有非空 stage 和原 raster shader；其 scratch banks、旧 86657 sphere helper、线性年龄/位置积分明确标为 **CPU adapter**，没有宣称当前 emitter ABI 已恢复。

这份预览使用本地原点、identity emitter frame、相机 `(0,0,10)`、明确 view basis/正交投影、单位曝光及隔离场景。原 `80D8A478` 噪声没有在此恢复，输入为明确的中性 `.5` volume（源 shader 减 `.5` 后为零）；场景力使用零纹理，`414428AF` 与可见性使用明确的预览值。前两行是在这些输入下稀疏的蓝紫点，第三行是 CPU adapter 的 VM 输出；**它们不是原游戏中神性球的视觉验收，也不证明 Judgment 选择了这些层**。正式 `DivinityCageRenderer` 没有冒接这些候选。

复跑独立预览无需 Gradle/MC：

```powershell
$env:PYTHONPATH='build/weapon-tools/python'
python tools/weapon_pipeline/preview_divinity_target_native_layers.py
```

### 当前 typed native join 的实际结果

恢复已越过“只有密文/无 metadata”的阶段。冻结只读 `current-metadata-stage2-image.bin` 的 SHA 为 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`；第一 `.text`、`.rdata`、`.data`、`.vmp0` metadata 已由当前原指令恢复。剩余 bootstrap 停在第二 `.text` 保护器段，RIP `0x147AD8987`、原因 `instruction_or_time_limit`，image/stack/context 已保存于 checkpoint；没有继续运行中的 bootstrap。静态 C++ 注册未执行，此处只做原初始化指令的完整静态读取，不能把中间型记录当成完整可运行原 EXE。

`80CF086E` 的 actual runtime `8080BDB5` 已接到当前 compiler record `0x46D1038`（SHA `27fcbb1e2fab0c07b2f0794a4263ee46b623c651eb1c90d16bbcafe9a1fdea33`）、name hash `9176F0B0`、identity row `0x238CD40`、descriptor `0x143ED1350`。descriptor 的实际 `.data` 指针槽 `0x2A90458` 被 `0xFA5152` 读取；原 initializer mov/lea 区间 `0xFA4421..0xFA6168` 完整解析，BDB5 registry 在 `0x143ED4AE8`，实际三个 callback 为 `D7DF30/17E7F60/D7E0C0`，不是从旧版本猜出的对应地址。

source accessor `80CF0869` 的 selector2 因而已接到当前 method2 `D7E0C0`。随后实际执行原 getter 的三个控制例纠正了最初的 `+0x90` 语义：它经资源 cache 和 definition handle/offset，读取 **definition `0x128+0x90`，即原 `80CF086C` 文件 `0x1B8` 的配置伤害资源 `80CFD327`**。保持原源文件时返回 `80CFD327`；只改 event payload 仍返回同值；只改该配置字段才返回控制值。所有写入仅为四字节输出。它不是 live cage/state scalar，不是 shader/material handle，也不能改称武器 `9F03B41A`。源 cache 布局是明确的隔离 fixture，未声称重建真实目标 actor。

统一可复跑回执 `current-native-recovery-receipt.json` 与 `audit_divinity_current_native_recovery.py` 已验证 SHA、compiler→descriptor→initializer→callback、getter 最后三条指令；`BDB5` 子目录保存完整初始化、方法与动态接口 assembly。现已可以继续跟当前原程序的实际 native caller，不能再说“本机只有旧镜像”或“没有可 join 的当前 metadata”。当前仍未取得已证的 Judgment FX handle，正式球视觉修复未完成。

### Receiver 的实际桥与本轮终点

BDB5 method0 `D7DF30` 调用 `644A00→DBB40→DBA80→16778C0`，按运行时 key 查询 actor/context resource 的 property table；`DBA70→1677AC0` 将实际 property row 拷到 `state+0x30`。该 copy 的原指令读取 row `+0x10..+0x27` 的 24 字节，结果 `+0x18` 为 query data/resource handle、`+0x1C` 为 row `+0xC`、`+0x20` 为 row `+4` 的有符号偏移。这里没有读取材质贴图或创建粒子。

查询类型也已实际 join：pointer slot `0x286F9E0` →descriptor `0x1432CC430` →identity row `0x2227840`、name hash `22602D90` →compiler `0x44EB890`，原声明大小 `0x28`。当前 initializer 完整区间 `0xEB9A8C..0xEBAC66` 中的五个声明 callback 地址均为零。它们不是五个可直接执行的 receiver 实现；**零声明地址也不代表具体 receiver 没有实现**。对这一个 pointer slot 的八个实际 RIP 引用已穷尽，未另开材质/形状候选搜索。

method0 将配置伤害 `80CFD327` 和 owner entity 转交 `29CD60`；该原 tail dispatcher 从 `pair[0]` metadata 的 `+0x18` 读取相对 calltable，再跳到 `metadata + relative +0x78`，`RCX` 改为 `pair[1]` data pointer。method1 `17E7F60` 经 `29CD00` 同样进入 `+0x90`。三项原指令控制均通过：40 字节 row copy、`+0x78` dispatch、`+0x90` dispatch。后两项使用明确的 synthetic stop 地址验证参数/槽位，**没有伪造具体 receiver 或执行一个假 native callee**。

所以本轮精确终点是：**真实目标 actor/context 的 property row →其 receiver metadata/data tuple →metadata `+0x18` 的 concrete calltable**。冻结快照尚未执行 C++/资源 cache/目标 actor 初始化，没有这条实际运行时 row，无法选定具体 callee。现有证据足以将 accessor 分类为配置伤害返回/转交，但不足以把 BDB5 整类定名为 critical-volume、Penance 或“只做 damage modifier”，也不足以断言下一 receiver 会或不会创建 FX。

源侧 `80CFD327`（damage body `80803F70`）在文件 `0x4A0` 的 hash64 `1F302188784A0000` 实际引用 `80C3A817`（package schema `808031DE`）；源 SHA 与该 edge 已再次校验。这是此前已有的**源资源引用**，本轮新增的是当前 BDB5 getter 确实返回此 damage hash。尚未进入这条 edge 的 native effect-spawner consumer，不能把它升级成 Judgment 已执行的原球分派。

本轮总回执为 `build/divinity-world-cage-20261008/current-native-delivery-boundary.json`：包含原 EXE/冻结 image SHA、可续 checkpoint、32 组 compression 验证、三个 getter 控制、三个 receiver 控制，以及三层九个原程序预览输出/坐标和 adapter 输入。九个输出是 **两条原 GPU compute 层各三帧，加一条原 CPU VM + 显式旧 shape/integration adapter 层三帧**，不能统称九个原 GPU emitter 恢复。原 Judgment 选择、目标附着输入和当前 CPU ABI 仍未证实，正式 renderer 保持未修复状态；未改战斗/碰撞，未运行 Gradle/MC 或安装 JAR。

复跑本轮总检查（复跑 getter/receiver 原指令控制，校验已经执行过的 32-vector proof 和九个输出；不重跑游戏、bootstrap 或 GPU）：

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline'
python tools/weapon_pipeline/audit_divinity_current_delivery_boundary.py
```

如需独立重做 compression 验证或原程序预览，分别运行 `verify_divinity_current_bootstrap_sha512.py`、`preview_divinity_target_native_layers.py`。可续 bootstrap 命令和未知 API 即停的边界同样保存在总回执中；当前 typed join 的复现不需要重跑该长阶段。

### 后续：实际 damage edge 的当前反馈消费者

本次继续的是已核实的 `80CFD327→80C3A817`，没有重做形状候选搜索，也没有重跑已通过的 32-vector/getter/receiver 控制。上节“尚未进入 native effect consumer”是该次恢复前的边界；现在已沿这一个源资源的实际三个子引用读到当前消费者，但 **BDB5 的真实 receiver 是否调用此入口仍未证实**。

`80C3A817/808031DE` 的 `80803005` 数组有两行，实际位置 `0xA0/0xC4`、步长 `0x24`。两行 `+0xC` 均为 `80C3A814/808031D3`；`+0x8` 分别为 `80C3A815/808031C2` 与 `80C3A816/808031C2`。两行 `+4/+0x10/+0x14/+0x1C` 均为 `FFFFFFFF`。原 mode 为 `0/1`、flags 为 `2`；没有给这些 mode 擅自命名第一/第三人称。当前通用入口 `E88E70→1919FF0→191B090` 按相同步长解析行；`+0xC` 调 `580080`，`+0x8` 经 `D0F730` 检查后调 `9FFD00`。后一槽受原 flags bit1 与 caller 的实际 `stack+0x348` 参数共同门控，不能假设源条目存在就总会执行。

`80C3A814` 已确认是**控制器震动反馈**：当前 `580080` 写入 16 个定时槽，`1936AA0` 消费原 `31D3` 的四条曲线并夹到四个 `0..1` 通道；`577A00→13F03D0` 写本地设备的四通道缓冲；`13F04A0→13EF390→B269B0` 的末端函数指针来自 `B264E0`，实际原字符串为 `xinput1_4.dll / XInputGetState / XInputSetState`（RVA `21DBF00/10/20`），`XInputSetState` 指针写到 `301DEE8`。这条语义依据是当前实际设备 consumer，不能把 `814` 当世界球贴图或 emitter。新增两个隔离控制实际执行原 `13F03D0`，分别核对 buffer/device 索引和四通道写入，仅写四个 float；没有执行 XInput、加载 DLL 或创建游戏状态。

`815/816` 的当前事实也已收窄：`9FFD00` 写四个 `0x50` 定时槽，`A01A60` 消费 source `+0x18/+0x68` 的向量曲线及 `+0x48..+0x5C` 参数，写入本地 view aggregate `+0xAD60` 的四个 `0x60` 条目。其实际下游为 `B14540→B14900/B14CE0` 与 `113F8D0→76DC70` runtime pool，包含位置/曲线处理。当前 `19E4ED0` factory 分配 `0x3C0` 对象并写入 vtable `22F1170`，其 `+0xA8` 为实际 `B14540` callback；原 internal record 是 key `9A4616E270E8DA78`、index `0x4E`。`B14BA0→334910` 按 key `EA6A2533476DECA0` 查 context template 并写入对象 `+0x150`；该 key 的原 internal index 为 `0x46`、factory 为 `B1C0F0`、对象大小 `0x1E0`。这些是当前 C++ internal 类型记录，不是 serialized `31C2` compiler descriptor；`29CD1F8` 的第一 qword 是 key64，不能误当指针。`B14900→B195E0→C35660` 使用实际 context 选定的子组件。**当前缺实际 context template 实例及其 effect component/shader 身份**；没有仅凭 curve 或没有直接 texture handle 就断言它一定不参与原动态效果，也没有把它命名为已证 Judgment 球层。

独立回执为 `current-effect-consumer/current-damage-feedback-receipt.json`，保存两行源字段、三个原资源 SHA、当前完整 unwind assembly、精确指令校验、原 XInput 初始化字符串以及两个新控制。复跑只读取同一 frozen image 并执行这一新叶函数控制，不重跑旧长阶段：

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline'
python tools/weapon_pipeline/audit_divinity_current_damage_feedback.py
```

当前仍缺**真实目标 actor/context property row→concrete receiver calltable→Judgment 选择的 world FX handle**。本次已确认的震动反馈不能填补此缺口；正式 renderer 没有更换，原弱点球视觉仍未修好。战斗/碰撞/八测与现有 JAR 范围不变；本次没有 Java、Gradle、MC 或安装改动。

### 当前 getter writer 与 receiver 输入槽的后续证据

当前原 getter 的 callback 回填已实际恢复：`160D2C0` phase4→`1418B10`→`10F1610`，`1418B76` 将真实 owner+selector 所选 native callback 写到原 `80809B25` row+8。`80CEBB71/80CEB644/80CEBBFD` 共65行签名、65次原回填、65次原单行 copy及9个非phase4守卫全部通过；没有 stub 原 lookup/有效性检查。它解决了通用原接口回填机制，不能自动选定神性具体 receiver。完整工具/边界见 `docs/CURRENT_INTERFACE_POSTLOAD_WRITER_2026-10-08.md` 和 `build/weapon-interface-20261008/postload-writer/receipt.json`。

本轮 formal compiler source index 将 BDB5 查询的 name `22602D90` 精确 join 到 **`80808607`**（metadata `44EB890`、descriptor `1432CC430`）。现有原神性组件 `80CF2D35` 的 `0x4B0` 确有此字面量，但归属必须通过原字段边界判断：definition `80808646` 的实际 `8080012F` 表包含四个 `80809A9F` 字段，offset `0x48/68/88/A8`；字段大小为 `0x20`。`4B0` 属于第三字段 `498..4B8` 的 `+0x18`，其 reciprocal pair 是 **`498↔1D0`**。后方第四字段 `4B8↔220` 的 `+0x18` 为 `808085EA`，不能因邻接将其错配给 `8607`。这些原 metadata、源 SHA、字段边界和反例已进入可复跑回执。

原 pattern `80CED382` 的 `80809A8F` row `0x298` 将 first endpoint 指向该第三槽，second endpoint 为 `FFFFFFFF`。当前实际 `B9EFE0` 解码两个 endpoint，再经 `16467F0`：有 second 时由 `16461E0` 将 provider 写给 first，因此 first 是输入槽；无 second 时原分支仅检查 field `+0x10` 的 optional 标志。本源标志为 `1`，原分支通过；只改该标志为 `0` 的负例失败。18条原指令核对与两次原分支执行通过，没有 hooks 或假 callee。**可选输入未连线不表示整个 actor 的 `8607` property 不存在**；field `+0x18` 字面量的实际 native type 转换消费者仍未证明。相邻 `80CEA5C9` getter 已确认是另一接口 `9399/9398→916A/4`，也不属于此查询。

方向/guard 工具为 `audit_divinity_input_slot_current.py`，回执 `current-effect-consumer/receiver-source/input-slot-direction-receipt.json`；字段与查询统一工具为 `audit_divinity_current_receiver_source.py`，回执同目录 `receiver-source-receipt.json`。这些仅证明原 source 输入契约，未建立目标 actor 实例、未调用具体 receiver，也未把它命名为 Judgment 视觉 consumer。

### 本轮视觉选择的准确终点

不再将“缺 live classresource/property row”当成整个球视觉移植必须先完成的游戏初始化。它只是当前 **BDB5 配置伤害转交支路**的精确断点：`actor+4C` resource 的 `+4` class handle→`561970`→class resource `+38` property table→`DBA80/16778C0`→具体 receiver tuple/calltable。现在尚未证明这条支路是弱点球视觉消费的必要路径，故不继续完整 actor cache 初始化。

已有 `80CEE25E` source dispatch 证明的是 overload 目标响应族及其真实子实体；尚没有证据将其升级为 Judgment 已激活的世界球选择。已经沿实际 `80CFD327→80C3A817/31DE` 引用读到震动和本地 view 曲线消费者，但仍没有得到 Judgment critical-volume producer 所选的 world FX handle。为了限定最后检查，`audit_divinity_current_judgment_selection.py` 仅核已有五个原 Judgment/Penance sandbox 身份 `B6E41F52/58223C8A/58223C89/58223C88/CF36B756`：同 SHA frozen image 字面量与已解第一 `.text` 的真实 operand 均未命中。回执 `current-effect-consumer/current-judgment-selection-receipt.json` 明确保留第二 protected `.text` 未恢复及间接枚举不一定有 u32 字面量的边界；零命中不能证明原分派不存在。

本轮没有可证为 Judgment 所选、可安装的原球层。准确未完成项仍是 **Judgment actual critical-volume activation→所选世界 FX entity/sequence/material/emitter handle**；不会用共享球预览、枪管 prism、相邻接口或配置伤害反馈替代。正式 renderer 未修改，球视觉修复仍未交付；本轮没有 Java、Gradle、MC 或安装改动。

### 后续：overload 标签的真实当前消费者已分类

本次没有重复 getter、形状搜索或 actor cache 初始化。`audit_divinity_overload_modifier_current.py` 复核原 `80CF0810` SHA `4d6572404c9311437dd63a879f487fd85d75717100e6fefb829ce29cdf1f831f`，通过当前 compiler index 将 definition `808032E5` 与实际 instance `808032E4` join。后者 name `AB0D2613`、descriptor `143EBFE70`，当前 `6D30BC..6D82B9` 注册三个方法：`1844710/5071E0/5072E0`，最后一个 signature 为 `6F009C93`。

当前生命周期已可分类：`5071E0→ED27C0` 将24字节 binding 注册到 receiver `+538/+540` 的最多16项数组；`1844710→ED7CC0` 移除同一 binding。`5072E0` 输出 `+4` float 乘值（初始1）、`+8` float 加值（初始0）及 `+0/+1` 分类 flags；`EDA110/EDA450→1A7F9D0→5243A0→row callback` 实际聚合这些值，`84EA40` 与 `16ECAD0` 是已核对的当前调用点。它是已确认的标量修正 callback 契约，不能因所在实体拥有粒子而将它命名为弱点球生成器。

更关键的源位置已闭合：`siphon_gun_overload=71801682` 位于第二条 `808032E9` 修正行 `508`，该行 `+48` 条件表 `550` 的第二个 `808091B7` 条件 `670`；其 relative `+8=294` 指向 `808042CD` payload `90C`，原 condition inversion 为1。它是**反向 named-state 条件，不是序列化 FX handle**。当前 `17C87B0@17C8907/17C8910` 将此条件类型与 vtable `223F340` 关联，`+8` callback `C517C0→C50EB0` 枚举 actor property，通过 `29CB80` 的 relative calltable `+48` 传入原32位 name并取 bool；`BA1F90@BA23DB/BA23E7` 应用原反向标志。此链未取得 Judgment 激活入口。

该查询接口正式是 `80802DC4`（name `869D3CFE`、descriptor `143ED0A30`），14个原声明 callback 全为0；这是 interface 声明，不能解释为14个默认 false 实现，也不能由 `48/8` 猜 method ordinal。独立 `audit_divinity_condition_interface_current.py` 已核对25条指令、14个声明及已有252个源文件边界；没有在这批已缓存 source 中绑定具体 provider，不代表全游戏 actor 缺此 provider。当前 frozen snapshot 的 condition registry 指针 `322B0C8` 与 descriptor type index 仍为0，未冒充已初始化运行态。

本次可复跑回执：`current-effect-consumer/perk-activation/overload-modifier-receipt.json`（55条当前指令检查，SHA `c4b53e52979a64875140c919e9768f886eac85b5358e33fa30412b4f404a85a0`）及 `current-effect-consumer/condition-interface/receipt.json`（SHA `057df9f332080664bcd124a005339639a5c462917bc33875fca0cbaedeb04484`）。这些是源/metadata/原指令检查，本次执行的原 native callback 数量为0，没有假 callee。

### 后续：既有目标效果入边的当前 handle/context 契约

仅沿既有 `80CEEBD3→80CEFC6B` 入边续查。原 definition `80802AA1` body `9A0` 的 reciprocal pair **实际为 `80802DCC@170`**；相邻 `80802AA0` 是另一 interface，不能按数字相邻代入实例。当前 `2DCC` metadata `4784558`、name `7AF12263`、descriptor `143ED09D0`，`FA4D63` 注册64个方法，其中 ordinal54 为 `BE6690` / signature `3088896A`。原 source `BE0..BF0` 的16字节 handle中，`BE8` hash64 `003D7D5F3C0B0000` 指向 `80CEFC6B`，后者实际拥有 `80CEE25E`；这些源 edge 与 SHA再次严格核对。

可读当前 suffix 有实质消费证据：`BE6700..BE676E` 拷贝 `RBX+240..250` 后调用 `BDA0E0`；另一调用路径 `BEDCAA..BEDD37` 从输入 `+3C` 的 runtime handle 解析实例，再通过实例的 definition handle/offset取得配置，`BEDD53..BEDDBA` 拷贝 configuration `+240..250`。随后 `BDA0E0@BDA215→BE4500@BE460B→CD2DC0` 构造 context；`BE4BEE→CD2640` 向其 payload 复制32字节，两组源向量读取自状态 `+210/+220`，还有 `79BD20/797750` 调用。这里尚未给这些向量擅自命名为目标附着位置、半径或完整 emitter frame。

精确停点是三个 protected 入口：`BE6690→8F08478`、`BEDC30→8CF50DC`、`BE4500→5A487E2`。本次没有跨过它们执行原 callback，尚未将 `BE6690` 的 `RBX` 入口来源证明为此 owned definition，也未建立 source handle 的实际 postload cache、Judgment 选择此组件的激活条件或该组件创建 critical volume 的身份。原 handle 首字段是 `FFFFFFFF`，直接把 raw payload 塞给 `CD2DC0` 会跳过解析分支，不能用这种夹具宣称真实 entity 已创建。

工具为 `audit_divinity_target_effect_consumer_current.py`，回执 `current-effect-consumer/target-projectile/target-effect-consumer-receipt.json`，44条当前指令检查通过，SHA `4a265d3d173b496b76cee4439faa6294d7446fb42779cdcf3f21e849d61a3054`。新增成果是当前类型与具体 handle/context 消费契约，**不是 Judgment sphere 选择已闭合**。没有可据此安装的已证原球层，正式 renderer、生产资源、战斗和碰撞保持原状态；本次未运行 Java/Gradle/MC。
