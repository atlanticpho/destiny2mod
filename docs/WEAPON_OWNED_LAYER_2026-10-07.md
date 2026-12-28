# 独立武器骨骼层：甜蜜生意

2026-10-08 完成源数据、运行接入、原运算对照及第一／第三人称实际客户端验收。

原玩家动作中的枪管是静态的。实际转管来自武器所有的独立层：`80CEDE1D +4624 → 80CED5BA` 参数，`+4636 → 80CEDE1A` 动作层，层 0 引用 `80A8B76D`。它使用 6 控制量的武器 rig `80CED5B6`，第 1 个控制量对应 `b_barrel / native_34632d75`，不是玩家 rig 的第 1 个控制量。

- 原曲线：16 帧、30 FPS、时长 0.5 秒；不是严格线性旋转。158 个未见采样的原 codec 对照最大旋转误差 0.00617476°，小于 0.02°限值。
- 原参数：`1:0 ← 1:1 ← 59E4FF8D (weapon_firing)`，mode 7 上升半衰期 0、下降半衰期 0.4504468441 秒。
- 原时钟：mode 3 持续积分参数速度，单次增量限制为半个时长，绝对增量不大于 0.0001 时保留旧时间，按原时长取模。每发子弹不会重置它。
- 原组合：基础 `80A8B76C` + additive `80A8B76D`，经过原控制组合、6 骨 FK 和同一导出坐标映射。源局部 +Z 对应模型局部 −Z。Java 消费实际曲线，没有按枪名写死转速或轴。

`NativeWeaponLayerPlayer` 复用现有源控制组合、rig、坐标映射、参数插值和时钟。`NativeWeaponLayers` 在第一／第三人称枪口与透明材质捕获前临时应用姿态，退出作用域立即恢复，不污染 GUI 或下一把枪。状态以持有者、世界、武器实例和槽位隔离；换枪、退出世界和资源重载时清理。

`weapon_firing` 的最新原接口已追到 barrel selector 9，但其生产公式未解。本次明确采用 MC 实際成功射击及实际射击间隔输入，增加一个 20 Hz tick 的网络时间宽限；本地松手、空弹和换弹将输入置零，由原半衰期衰减。迟到的其他武器实例射击消息不会驱动新实例。此输入与完整原游戏调度不是同一项恢复成果。另一个有条件 spring 层仍未接入。

通用导出模块为 `tools/weapon_pipeline/source_weapon_layers.py`：校验原文件 SHA 和采样证明，输出自含控制、参数和 rig 的 `converted/first_person/native/<slug>_weapon_layers.json`。`direct_package` 自动携带和校验该 profile 及目标骨名，不需要再把转管烘进七个人物动作。当前仅开放已验证的常量权重 additive 固定枢轴旋转与 mode 3 时钟；未证明的层不会被猜测转换。

验证文件：

- `build/requested-weapons-20261007/sweet-rotation-source/binding-contract.json`：最新原 owner/引用及文件 SHA。
- `barrel-original-composition.json`：旧原二进制兼容后端执行最新曲线、组合、FK 的六组 fixture；未宣称执行最新原 EXE。
- `build/requested-weapons-20261007/sweet-rotation-runtime/java-fixture.json`：六组映射旋转误差 0°；半衰期、持续时钟、松手惯性与实例重置通过。
- `package-validation.json`：当前资源包闭包无错误；同一源证据重复生成 profile 字节完全一致。
- `test_direct_package`：27 项检查通过。

实机入口：`runSourceWeaponClientSmoke -PgameTests -PsourceSmokeScope=weapon_layer -PsourceWeapon=weapon_1345867570`。检查第一／第三人称实际射击、连续相位、松手衰减、ADS、换弹和切换重置；2026-10-08 02:29:15 实际客户端两视角均通过（Gradle exit 0）：第一人称 13 次实际确认射击、150 次原层渲染更新，释放后速度 0.77744615；第三人称 17 次、163 次、释放后速度 0.79738104。两例连续相位、ADS 保持旋转、换弹衰减、切换与重持重置均通过。报告 `build/fallen-client-smoke/source-weapon-layer-acceptance.json`，日志 `build/requested-weapons-20261007/weapon-layer-client.log`。已查看 `screenshots/source-weapon-layer-0-held-a.png`、`0-held-b.png` 与 `1-held-a.png`；第一人称管组可见，第三人称枪持于手中。第三人称截图距离较远，不能单凭该图判断原版视觉等同；实际旋转与状态变化由运行数据及原运算 fixture 同时验证。
