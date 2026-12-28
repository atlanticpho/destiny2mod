# BOW-02 空中腰射拉弓重新打开及修复

用户实机反馈重新打开 BOW-02。之前的 `jump` witness 通过不能证明可见拉弓：原 `80A8A20D` 和 25 号层 `80A8A21E` 的 `composition_mode_raw` 都是 1，后者以 `1:99` 为权重、`0:64` 为跳跃时间，属于充能状态下的跳跃差分。它并非 30 号实际拉弓层 `80A8A205`，也不包含 14 号满弦保持 `80A8A202`。旧空中计划移除了这两个已验证的原层。

修复保留本枪原 `jump` 选择和 25 号层，把同一已选 `idle` 的原 14/30 描述符、原稀疏曲线和原时钟保持在该增量响应下。原控层仍在 FK 前按原 ID 14→25→30 合成；当前 jump 成品已由既有 `source_locomotion_basis` 转换为装备保持坐标，原动画值不变。此调度是明确的 MC 活动适配，不宣称恢复了原游戏活动生产者。生成入口为 `source_charge_controls.retain_airborne_charge_layers`，不会在下次直出丢失。

三把弓的生产源 JSON 及当前作者资源副本共 11 份更新，几何、贴图、UV 和动画值未修改。`build/bow-air-draw-reopen-20261009/source-update.json` 记录前后指纹；本子任务没有构建、启动客户端或安装 JAR。

## 验证范围

新增 `check_bow_airborne_draw.py` 使用真实成品 animation JSON、生产 Bedrock 加载器、原 profile 选择器、`NativeChargeControls` 和真正 `ObjectAnimationRunner.hold()`。三弓 5 个跳跃时间 × 3 个拉弦阶段，共 45 个真实通道案例通过；旧方案在跳跃终点的满弦右手变化最多仅 **0.0031168 方块**，修复后 held runner 的最小变化为 **1.1264765 方块**，并实际消费满弦 hold 权重 1。旧方案作为缺陷回归的内存变体，不执行旧资源导出。

原交接回归也重新通过：126 个快照、30,618 个通道、288 个独立 hold 帧、6 个 ADS 补箭计划；快照最大误差 `1.1920929e-7`，时钟误差 0。证据为 `build/bow-air-draw-reopen-20261009/java/report.json` 及 `build/bow-state-repair-20261009/java/report.json`。

此前离线与客户端 `SourceBowCycleClientSmoke` 仅检查 witness 的 action 为 jump、charge > 0，未断言真实骨骼位移。因而 `BOW_BUSINESS_REPAIR_2026-10-09.md` 中“空中原拉弓层通过”的关闭依据无效。**本次生产源修复和离线几何回归已完成；BOW-02 实机重新验收仍待根任务执行，不能沿用旧 smoke 结果关闭。**

客户端 fixture 已补齐真实几何验收：在 `NativeFirstPersonFrame.neutralHandParentProbe` 的已求值、未清理时点，从当前 `TimelessAPI.getGunDisplay` 模型读取完整骨骼层级，计算左右手相对 root 的 FK 坐标；先等待实际未拉弦基线，再操作正常射击输入。`air_hip` 要求空中超过 60 ticks 后至少 8 个满弦渲染帧保持右手位移 > 0.15 方块，并记录两手最大位移和长 hold 最小位移。14 号独立 hold 的时钟推进现在也必须在 air_hip 通过。

## 根任务实际客户端与安装结果

`feedback-bow-actual-vanilla` 和 `feedback-bow-actual-photon` 均通过3把弓各6模式，共36场景。涵盖空中腰射、空中ADS、拉弓后起跳、连续ADS补箭、长满弦和GUI取消。实际空中腰射长满弦的右手相对root位移至少1.1249方块，原hold持续推进；正常输入的实际服务器发射、后续补箭通过，GL错误0。不能沿用旧只检查witness的验收来替代本次骨骼检查。

回执 `build/bow-business-repair-20261009/feedback-bow-actual-{vanilla,photon}/actual-client-receipt.json`。正式构建及安装指纹见 `WEAPON_USER_RETEST_FIXES_2026-10-09.md`。BOW-02本轮修复待用户加载新JAR复测；BOW-03未知动态输入未因此关闭。
