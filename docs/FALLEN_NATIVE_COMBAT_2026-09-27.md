# 堕落者原版动作接入 Minecraft

本轮交付的是可运行的 Minecraft 战斗控制与原版动作资源，不以恢复命运 2 整个 AI 状态机为前置条件。游戏目标、寻路、攻击触发、冷却及打断由 MOD 服务端负责。

## 已接入

- 22 个变种：前、后、左、右方向的慢速和快速步态。
- 7 个近战变种：原版持刃或长杖攻击，包括 DREG 和 WRETCH。
- 15 个远程变种：原版射击动作，动作开始后 2 tick 释放弹丸。
- 22 个变种：命中接受后播放原版受击，取消尚未发生的攻击；硬直有冷却。
- 服务端同步动作与开始时间，客户端按相同时间采样；进入动作使用 4 tick、返回待机使用 6 tick 四元数平滑混合。混合起点是实际显示的姿态，延迟包与中途打断也保持连续。
- 寻路移动判定框，步态保持原地；近战与落地的原版根轨迹由服务端碰撞移动消耗。
- 存档重载不重复攻击事件；运输挂载取消战斗，原有运输和落地流程保留。

R2 运行资源新增 97 个按种族区分的动作，总数 248。只更新 MOD 的动作采样与变种映射，未改 Blockbench 模型几何、贴图、人工修订或预览文件。没有制作模型压缩包。

## 原版与 Minecraft 的职责

`tools/fallen_integration/export_native_combat.py` 使用现有原程序执行器完成源片段解码、组筛选、层应用、控制骨架运算与默认 IK。稀疏曲线没有换成自编插值，肢体动作没有手工补帧。`NativeRig` 只读取绑定元数据，不调用其旧的手写求解器。

加法射击/受击源必须提供原版待机作为基底，导出清单记录源哈希、基底、控制组覆盖、骨架比例和执行函数。Minecraft 采用停步播放这些完整组合姿态的策略。命中阶段目前是 MOD 的攻击长度 45% 规则，射击释放是 2 tick 规则；这两个时点不是已解码的命运 2 事件含义。

R2 修复旧布局尾组被丢弃的问题。`native_layout_adapter.py` 让原程序在源布局内读取并应用完整 69 通道，再按独立原版资源验证的通道对应、绑定空间与缩放关系转换到 Minecraft 骨架。该导出适配不声称恢复了 D2 的 retarget 资源调度。三套骨架的 36 个手指控制与独立原版 `80C0FD9A` 对照，最大旋转差 0.006876 度，平移差小于 0.000016 源单位；前 27 个身体控制保持一致。既有待机、嘲讽、端点握姿的手指轨道也已更新。

DREG 手枪和 WRETCH 长杖的加法动作使用各自当前原版握姿的第 0 帧作为基底，避免切到步枪待机。枪口由最终混合姿态的完整骨骼链求出，不再在两个独立枪口位置之间近似插值。

实机近景还发现切换中武器异常扭转：当前 JOML 1.10.5 的 `getEulerAnglesZYX` 不能正确还原用于模型的 X 角。R2 改为显式求解 `rotationZYX` 的逆变换，并以 1,000 组随机旋转检查混合前后旋转一致。修复后重新捕获 DREG 步枪、手枪及 CAPTAIN 射击的进入/退出连续帧，原先过渡中枪管突然下翻的问题消失。

两个刀具变种属于自定义装备组合：DREG 刀具映射原版 sword 类；WRETCH 刀具在共享骨架上复用 DREG 持刃攻击。此映射记录在资源的 `runtime_notes` 中，不声称存在原版 knife 分支。

## 明确保留的限制

- 动态上下瞄准、外部握持 IK、脚底贴地尚未接入；导出使用中性方向和原版默认 IK 输入。
- 射击/受击目前停步播放，不支持任意移动基底上的实时叠加。
- 原始资源确实缺失的轨道仍遵循基底/默认输入策略；已有手指轨道不会再因旧分组不匹配而整组丢弃。动态武器握持 IK 尚未接入。
- 原先使用参考握姿的变种仍保留该待机，包括 WRETCH 长杖与 CAPTAIN 双剑。没有把共同的步枪待机直接冒充其专用握持。
- 武器弹体复用现有 MOD 弹丸；尚不代表原版每种武器特效、声音和射击行为的完整还原。
- 没有新增死亡动画；没有宣称完整恢复 D2 状态机、全部外部运行输入或全部动画保真度。
- 未做多人延迟、压力、Photon/光影兼容验收。

## 复现

```powershell
# 使用含 numpy/scipy/unicorn 的现有 Python 环境。
python tools/fallen_integration/export_native_combat.py --install
python tools/fallen_integration/check_native_combat.py
python tools/fallen_integration/check_native_layout_adapter.py
./gradlew.bat -PgameTests runFallenCombatGameTest
./gradlew.bat -PgameTests runFallenGripSmoke
./gradlew.bat -PgameTests runFallenCombatSmoke
./gradlew.bat -PgameTests runWalkerGameTest
./gradlew.bat build
```

原程序执行器和原始资源位于 `E:/A1/fallen/blockbench_native_animation` 及相邻提取目录。缓存、安装前备份、生成中间结果在 `build/fallen-native-combat`。运行时不需要 Python、Unicorn 或原程序映像。

本机 Java 21 在短名 `%TEMP%` 下创建 Unix-domain socket 会报 `Invalid argument: connect`。本轮仅给测试进程设置 `JAVA_TOOL_OPTIONS=-Djdk.net.unixdomain.tmpdir=E:/destiny2mod-template-1.21.10/build/java-sockets`，未修改全局系统配置。

## 验证证据

- `tools/fallen_integration/native_combat_validation.json`：280,049 个骨骼样本独立 FK 重建，最大位置误差约 0.000000400 方块。
- `tools/fallen_integration/native_finger_validation.json`：三套控制骨架、独立原版手指参考、身体控制不变、射击稀疏层保留基底手指检查。
- `tools/fallen_integration/native-combat-gametest.log`：5 项新增 GameTest 通过，真实服务端世界内 22 个变种均播放攻击并造成伤害；全部近战变种播放追击步态；检查受击、运输取消与存档重载；新增过渡连续性和骨链枪口测试。多变种并行测试固定每个变种的目标，避免阵营警报互相串场。
- `tools/fallen_integration/native-combat-regression.log`：53 项已有 Walker/堕落者集成测试通过，含运输、落地与根位移重载。
- `tools/fallen_integration/native-combat-client.log`：R2 实际客户端逐个变种加载，22/22 攻击、22/22 受击、17 个移动变种捕获成功；截图抽查 CAPTAIN 射击、DREG 刀具、MARAUDER 双刃、WRETCH 长杖攻击与步态。其余变种在该固定距离场景未产生移动，不把它们算作移动实机覆盖。
- `build/fallen-client-smoke/screenshots/fallen-native-*.png`：本轮动作、步态、受击截图。
- `tools/fallen_integration/native-grip-client.log` 与 `build/fallen-client-smoke/screenshots/fallen-grip-*.png`：三个变种的待机、进入射击和返回待机近景连续帧，结合旋转往返与打断连续性测试检查切换。

自动测试使用 `build` 下独立测试世界。测试不包含在正式 JAR 中。
