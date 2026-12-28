# 第三人称持枪衔接与 Bitter End 枪管旋转

## 用户复核后的状态更正

用户明确指出实际测试画面仍看不到转动。下文早期“截图已检查”不能作为枪管可见旋转验收，已撤回该结论。后续 r1/r3 诊断证实实际 mesh draw 输入矩阵随源旋转层改变，但这仍不等于最终像素中的枪管转动已经通过。r8/r9 均未按可见旋转完成安装。

用户随后明确要求沿用 **16 → 38（2.375 倍）**。旧文的 MC16 映射已由 `rescale_renegades_38.py` 迁移到 MC38，Bitter 的源旋转轴、时钟和骨骼身份保持不变；新模型比例的客户端检查单独记录于 `RENEGADES_SCALE_38_2026-10-18.md`。

## 修复

`NativeGuardianGroundPose.context` 原先在射击冷却为正时返回空，导致原生持枪姿势及腕部相对枪械挂点一起退出，切换到旧显示变换；冷却结束又切回。已去掉该条件。瞄准、换弹、近战等原有独立动作边界仍保留；这项修复不能宣称已恢复独立的 D2 第三人称开火全身动作。

Bitter End (`954563454`) 的模型已有枪管骨骼 `native_34632d75`，但没有 `_weapon_layers.json`，所以运行时未创建旋转层。已沿它自己的 `catalog.json → 80CEDE1D → 80CED5BA / 80CEDE1A` 绑定：该所有者和控制／骨架的源字节与既有已解码的共享源控制器一致。不是依照外观借用其他武器动画。保留原始控制流、FK、相位时钟、旋转轴与原参数滤波；映射使用 Bitter End 自身的 **16 单位／米**，未沿用旧样本的 38 单位／米。

MC 的实际成功射击提供 firing 输入，按实际射速和本地扳机状态更新；过热、泄热和换弹会释放 firing 输入，仍沿原始半衰期减速。每个持有者／物品实例／槽位独立，切枪与重载清理沿用已有机制。

## 独立源与实际客户端证据

- `build/renegades-hand-barrel-20261018/bitter-source-binding.json`：所有者、目录、骨架、控制器及共享解码证据的 SHA256 和偏移。
- `bitter-native-layer-fixture.json`：6 组原版组合／FK 参考姿势最大角误差 0°；原 0.450446844 秒半衰期、持续时钟、松手减速及新实例复位通过。
- `client-scoped-proof.json`：冻结客户端 `renegades-client-held-barrel-r1-20261018` 中伏打阴影、Bitter End 完整流程通过；Iris 使用用户的 `iterationRP Alpha 0.8.31.zip`。
- 伏打阴影：486 个实际渲染采样，63 帧处于真实射击冷却，左右手最大相邻帧位移 0.005142 格。
- Bitter End 第三人称：491 个实际渲染采样，18 帧处于射击冷却，最大相邻帧手位移 0.005296 格；旋转相位覆盖 282 个不同值。第一人称覆盖 283 个不同相位。启动、连射、松手减速、最终停止通过，截图已检查。
- 这些手位移是固定观察条件下实际腕部世界位置的连续性检查，不是所有动作／视角的通用误差上限。

## 正式 JAR 回归与安装

候选 r8 由 `renegades-frozen-held-barrel-r1-20261018` 的生产类和资源逐字节打包，排除所有 gametest 类；SHA256：`26ead4494d9de2ed6472507fd7ab4c39765e68f6b6368074761a01a3f7272d00`。单独验证附加模块保留在临时客户端，不进入正式实例。

当前实际 JAR 回归运行于 `renegades-client-held-barrel-jar-r1-20261018`，覆盖 14 把，启用 8 GiB 测试堆、Iris/IterationRP、三异域战斗、热量、GUI、手部连续性、音频环境与资源重载；测试结果和安装状态待该流程结束更新。此前 4 GiB 的 r7 重载失败记录保留。

热量起始截图必须以收据中的热值为准：增加射击衔接测试后，Bitter End 首张 `thermal-third-cold` 在独立 r1 实际为 20.75%，不能称作 0% 冷态。其真正 0% 冷态证据来自此前普通／Iris 热量专项客户端。该标签仅属于验证工具，不影响产品的热量输入。

复现入口：`tools/weapon_pipeline/bind_renegades_rotor.py`、`tests/NativeWeaponLayerCheck.java`、`src/gameTest/java/com/atlanticpho/destiny2mod/gametest/RenegadesHeldContinuityProbe.java`。其他枪体机械与异域原生特效缺口见同目录的热量和 FX/audio 记录，不并入本次完成项。


## 并行正式包合并

测试期间重新读取正式实例，发现已是 SHA256 `c4b4fee5851de8666001c45982cc9bf9d0c6de8d19f7f18ab49376f87543ed14`，不是此前记录的 r4。已保存完整原包 `build/renegades-hand-barrel-20261018/formal-before-merge.jar`，没有覆盖该实例。

以旧 r4 为共同基线，武器候选 r8 有 354 个文件变化，当前正式包另有 565 个文件变化。11 个重叠类经 ASM 去除调试属性后，代码、字段、常量和注解逐字节一致，因此保留当前正式包版本。将其余 343 项武器增量覆盖到当前正式包，保留所有其他当前文件及删除状态，生成 r9。逐 ZIP 条目核对通过；完整条目 SHA256 位于 r9 的 `.receipt.json`。

合并后 r9 SHA256 为 `1f1c7439c85c1a35d24f5f2b8ed9813be971a7f27118a33747d05e438ec89e4a`。实际验收客户端改为 `renegades-client-held-barrel-merged-jar-r1-20261018`，必须用该包通过最终检查后安装。

验证工具修订：高频截图改为专用后台线程保存 PNG，避免阻塞渲染而漏采短冷却窗口；每把保留实际射击和渲染腕部连续性检查，伏打阴影作为慢射速正冷却回归。热量专项开始前真实手动泄热到 0，并断言冷态帧确为 0%。r8 第一次 JAR 测试的采样断言失败及第二次为合并正式包而中止的记录均保留。
