# 神性部件原动态输入接通与仍开放的 Judgment / prism — 2026-10-13

本轮接通的是 **MATERIAL-06 的神性 80CFBA18 部件原动态位移输入**。DIVINITY-01 原 Judgment 世界球、DIVINITY-02 prism 8/9 的 `9F03B41A` 仍开放。原白色 MC precision-volume 球没有改称原 Judgment；`80CEEBD3 → 80CEFC6B → 80CEE25E` 已确认属于牵引器（拖拉机火炮）的链也未借用。

本轮 BA18 第一人称实际 Photon 绘制已通过下面记录的输入、顶点和 HDR 像素验证；Judgment 球与 prism 的原视觉未因此通过。最终构建安装由主交付记录汇总，这份回执不表示运行中的游戏已加载新包。

## 此次实际生产改变

当前神性自身 `80CEC379` 的 channel 94 `64590948` 是读取 channel 145 `79FD498A` 的 identity expression，并保留原 `808095B9` mode 2 插值：初值 0、rise 8、fall 2.5。根图从 namespace `811C9DC5` 导出该值，selected-art entity `80D0E8D5` 的 `80CF2998` index 0 从同 namespace 输入它。该接点由原所有者和序列化边决定，没有按其它枪的同 hash 合并。

`79FD498A` 的实际输入边为 `parent[5F6317D5]:43A361CE → 79FD498A`。生产延用既有 **MC fractional ADS 适配**：该边接收当前实际瞄准过渡值；不宣称恢复了原 actor handle／更新注册。原 8/2.5 插值在 graph 的局部顺序里执行，结果经显式 namespace 边复制到部件。它不再被部件层原来的固定 1 覆盖。

- `tools/weapon_pipeline/source_material_object_scope.py` 只在上述完整三元边、pattern owner 且没有竞争原 exporter 时准入 `mc_fp_iron_sight`。未知 namespace、其它 key、子实体冒用 parent 或双 producer 均拒绝。共用规则没有 weapon ID 名单。
- `NativeMaterialObjectScope` 为该显式 parent 输入消费实际 `aim`，不把 ammo/firing 代入。只依赖 ADS 的图无需额外调用 firing producer。
- 含此 parent 输入的 graph 按实际 first-person/world render context 分开保持状态。同一实体、同 UUID、同 tick 先画 FP 再画 world，不会将 FP 插值借给 world。其它已有 firing scope 仍共用原来的单次固定步状态，避免重复求值。
- 实例身份、选槽和世界变化沿原生命周期重建 State；死亡、卸载及不再持有时仍沿既有 cleanup 清理。
- MATERIAL-06 支路负责把这个 scope 与原 BA18 顶点色驱动位移同时写入资源，并在实际 `NativeLensRenderer` 调用传入 `firstPerson`。没有改动用户模型坐标、动画、职业或元素实现。

源图候选与原输入记录：

- `build/weapon-six-items-20261013/divinity/divinity-body-ads-scope.json`，SHA256 `d4dcc6d929ece24e1ee3daf9055de1a2ec69b441656d068e4320763d1eda5a91`。
- `build/weapon-six-items-20261013/divinity/body-ads-source-receipt.json`。其中 `latest_20261007` 路径表示当前工作链已存在的 raw 被本日重新解析、核 sidecar SHA；**不是**本日重新从包提取的路径。候选解析由下一份本日包重读回执确认，不能单独当作 fresh 提取证明。
- `build/weapon-six-items-20261013/business-material6/fresh-scope-binding-receipt.json`，SHA256 `09ae63648ad876ad48aa5588854a6131547642f310d57634952ee35cf4d72818`：实际 `DESTINY2_LATEST` 2458 包、Steam build `25753312`，包集合指纹 `38ac909dd2b1cf75c4dae79aa134aade89af150111d4348bed81f8b0f09a0f7c`。本日重新提取的 `80CEC379`、`80CF2998`、`80D0E8D5` 与候选逐字节及表达式／完整插值字段一致，SHA256 分别为 `5a112d5ed10102175a1c3c3aabeb70f10019eec2934f791f928c6d9183596f35`、`52fd59e1a567f7ddc7c1ee1235c6b167294a5ada123b5d4d26a0907e0ec36d33`、`af35f3d9f5282b940878e2174d5e6bfb0f52045e947359e8ca75693e21c847a4`。
- `build/weapon-six-items-20261013/divinity/scope-freeze.json` 保存本支路的生产／测试／工具指纹。

## 已完成验证与原算法边界

9 项 Python 准入与负例通过：精确 parent 边、错 namespace、错 named key、错 target key、非 pattern 冒用、竞争 exporter、重复 producer、插值未被 alias 折叠、原 parent 缺失。旧神性 cooldown 原 scope 的 5 项拒绝用例与 360 步 held/release 反馈复验通过，图内容没有因新 ADS adapter 改变。

`check_material_scope_java.py` 独立编译并执行实际生产 State：**316 项通过**，最大误差 `2.384185791015625e-7`。包括 rise/fall、fractional ADS、非 firing/ammo 替代、当步 namespace 复制、返回结果／快照不可污染状态、新实例初值、实际 FP/world session key 分离、旧 firing scope 保持同 key。回执 `divinity/java-scope/receipt.json`；这是 CPU 行为验证，不能冒充实际 Minecraft 绘制。

进一步沿当前原注册与 scheduler `E1740/E2A60 → E3560:E39FE → D5290`，确认 mode 2 的原跳表 `D58A4 → D543C`，直接读取 descriptor `+0x18/+0x1C` 并调用 `22B030`。使用本日确认仍为 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3` 的当前 EXE 对应恢复映像 `215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064`，未改原指令、未 stub、未调用旧 EXE／旧导出／NPZ：125 个当前原 mode-2 算术样本，113 条实际原指令，误差 0。

这个回执有明确限制：私有离线 partial bootstrap 的 completion epsilon 全局 `0302F920` 仍是 16 字节零；尚未恢复它的实际游戏初始化。首次把既有 MC epsilon 当作当前原值的近目标用例失败，保留为 `divinity/current-mode2/initial-fixture-fail.json`。后续用真实冻结值执行并标注为 `passed_current_arithmetic_with_frozen_global_boundary`，没有向原映像补猜值，没有据此更改生产 epsilon，也没有把算术验证升级为整个原 scheduler 或 native parent handle 的恢复。最终原指令回执为 `divinity/current-mode2/current-mode2-receipt.json`。

## 本次实际 Photon 绘制回执

`build/weapon-six-items-20261013/photon-materials-first/run-acceptance.json` 为实际 `requested_batch` 的 3 案 PASS；运行于 `2026-10-13 12:05:55.952513–12:07:44.401390 +08:00`。本节仅引用其中神性的 BA18 案，不将另两案或其它神性特效混入验收范围。源码清单 SHA256 为 `da9cf5b5bb7ab12e604c1f2c31757f447172741ef2b6a1a714c319391e1d6dde`，生产与开发测试源码在整轮中均保持不变。实际光影为 `photon_v1.3a + Clrwl_1.0.5.zip`（SHA256 `7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`），options SHA256 `58e0078086d29b70003d97c782079e91b2b7c05563efac18bc9b1848d2781e36`。临时配置精确还原，未改用户配置。

- 实际按键 HIP→ADS→HIP、64 次真实客户端射击；输入没有由开发测试注入。生产 draw witness 在原 `NativeLensRenderer` 提交路径读取已生成顶点，照常绘制。
- `64590948` 实际覆盖 `0→1→0`；ADS 采样时 `aim=0.9935332`、该 scope 输入也为 `0.9935332`。共 579 次 BA18 生产 draw、30 次过渡 draw。
- 每次 16 个原唯一顶点对应实际提交的 24 顶点，队列与实际 vertex buffer 相符；最大原位移 2.85，ADS 阶段实际 HDR RGB 改变 356 像素，GL 错误 0。
- 详细回执 `photon-materials-first/diagnostics/six-item-ba18-draw-witness.json`，SHA256 `ac55562ad55f6bf7c7794715d417c9cbc6af3059a90294ce4436be5512bcd40d`；总实际客户端回执 `actual-client-receipt.json`，SHA256 `727e5e3702cd1b5dc5dc9bfe77751d4e85707e95c0c17f1449cb47e42c254120`。
- 截图在该轮 `screenshots/weapon_4103414242-{hip,held,ads,ads-held,released}.png`。本回执证明原 BA18 位移输入接通及该层实际像素贡献，不证明整把神性的原视觉一致或没有残影。

**覆盖限制：本轮 draw witness 为第一人称，三个阶段 `world_draw` 均为 false。** FP/world 状态隔离已通过上述 CPU 断言，但未由这轮客户端覆盖世界绘制、第三人称或第二客户端／公网远端；无光影亦尚未在本轮补跑，不能写成双模式实机通过。

## 两项仍真正开放的边界

2026-10-13补充当前功能验收：8项 `runDivinityGameTest` 全部通过，原日志为 `All 8 required tests passed :)`；首个包装器预期文本漏写required而误判FAIL，原回执保留，人工按日志SHA与稳定来源复核另存 `divinity-combat-server-final-reviewed.json`。Photon＋player-animation-lib的 `divinity-cage-photon-final-first` 实际通过：13次接受命中后捕获附着球、目标移动0.60009765625格、绘制66帧、另一把实际枪通过球体向宿主造成1次精确伤害32.87298、在原截止tick635523删除；实际Iris状态及Photon名称均写入回执。两轮对应生产清单 `ad3696a09698a9c1d494677146b0432d280e2aed27e9628cfd4b200eb038fe94`，各自执行期间源码未变。客户端仅本地集成服，没有远端客户端覆盖；现有MC球交互通过不证明原Judgment视觉已恢复。

- **DIVINITY-01**：MC 命中积累、target 附着、共享 precision volume 与碰撞已有实现；缺的是神性自身 accepted-hit/perk 激活 → 实际 critical-volume 创建 → 所选原世界 FX handle，随后才能接原几何、材质、附着与发射时序。本轮没有将别的武器效果、枪身部件或默认白球当原 Judgment 交付。
- **DIVINITY-02**：`9F03B41A` 在根 `80CEC379` 仍为 index 161 的 default-namespace import；原 barrel 的 B3/B4 identity expression 回读它，并非新的值 writer。`64590948` 这条已闭合路径不赋予 `9F03` ADS、firing 或 cage-active 含义，prism 8/9 没有被猜值启用。

此次进一步记录当前 `808095CE` 的真实 descriptor cell `02879C70` 的 33 个原指令调用点，见 `divinity/named-interface-dispatch.json`；它们包括查询／绑定／命名导出的通用入口，尚未形成 `9F03` 的同实例 live publisher。对 5 个当前 sandbox ordinal 及 `9F03` 的 exact immediate 检查保留为 `divinity/native-dispatch-candidates.json`，零匹配不是“原功能不存在”的证明。下一步应从同实例的实际 caller/context 选定发布者，不能再用全包形状／颜色相似或已撤回的牵引器归属补链。

本日还对 `E0E10` 的 6 处原调用／入参指令做了新映像逐条确认，回执 `divinity/9f-specific-caller-boundary.json`：runtime graph `+0x2C` actor handle 经 `D78D0` 取关联容器，`E2D30` 按实际关联 namespace 选择 import 范围，`E17A0` 只向已选 producer graph 的 local export 表查 key 并建立绑定。这是具体 caller 的边界，不是新 publisher。真正还缺的是**神性该运行实例的关联 tuple 所选 actor/graph，以及那个同实例 producer 的 `9F03B41A` exporter/value writer**；原数组当前初值、同名 barrel identity 行都不能代替这两个输入。没有把这段静态调用证明变成已执行原实例或新的生产值。
