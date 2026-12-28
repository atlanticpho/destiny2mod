# 三弓手臂接触与轴向修复（2026-10-08）

范围：Trinity Ghoul `814876685`、Ticuu's Divination `3260753130`、No Turning Back `720351794`。这里修复 MC 刚性手臂的重定向，不声称恢复命运2原外部 IK，也没有编写、改动或插补原动作。

## 已证实根因

原 `CAA7BCC3` / `EF4BAB19` 接触节点属于武器挂点，不能直接作为两只实际手掌。Trinity idle 原左右挂点间距只有 `1.4057727071303816e-7 m`，但两只原腕骨位置不同。旧转换将两只 MC 手臂终端拉到同一武器挂点；腕骨的屈伸还被当成了整条 MC 手臂的旋转，换箭动作可产生约 97° 的臂轴错误。

新约定先取源 bind 骨架中相应腕骨到接触挂点的局部偏移，再由该腕骨自己的原动画变换携带此偏移。MC 手臂 Y 轴跟随原肘部到该接触点的方向，前臂旋转决定 roll。MC 刚性手臂尺寸和 `_pos` 肩膀语义保持原契约。相应字段是 `source_contact_bind_local`、`source_rotation_bone`、`source_arm_axis_from_elbow_contact`，仅弓类型主动使用；旧武器映射不变。

离线导出 `export_animations.local_channels` 与运行时充能层 `NativeObjectPoseMapper` 实现同一约定。运行时 JSON 使用 8 位小数；Blockbench 编辑文件仍保留两位小数规则，避免将两位小数的编辑显示需求施加到动画运行精度。

## 已验证并安装

每把 18 段原动作、2722 个源姿态、5444 个双手姿态样本；三弓原骨架与动作共用，因此以下每把的最大值相同。

| 指标 | 修复前 | 修复后 |
| --- | ---: | ---: |
| 接触点最大误差 | 1.1400422970 m | 8.36007914e-9 模型像素 |
| 臂轴最大误差 | 97.08788233° | 2.09130979e-6° |
| idle 两手接触间距 | 1.40577271e-7 m | 0.2447496412 m |

独立 Python 回归 19 项通过。实际原控制曲线 → 原 compositor → FK → Java 映射器的 90 个测试、2430 个骨姿态通过，矩阵最大误差 `2.3096865785e-5`。

安装只合并两手通道及 runtime 中的 `hands` 契约。共 36 个目标，覆盖源码资源、各导出根的 `converted/first_person`、原 resourcepack 与登记的 pack；每份保留完整安装前备份及前后 SHA。断言所有非手动画通道、声音标记与时间轴元数据完全未变。未动几何、Blockbench 或原解码姿态样本。

证据：

- `build/weapon-visual-repair-20261008/bow-hands/staging/weapon_*/hand-contact-audit.json`
- `build/weapon-visual-repair-20261008/bow-hands/java-oracle/report.json`
- `build/weapon-visual-repair-20261008/bow-hands/installed/installation-receipt.json`

## 实际客户端验收

`RequestedWeaponClientSmoke` 接入 `BowHandClientProbe`。它从真正完成姿态计算后的 model 读取两手终端与臂轴，和相同播放时刻的最终源控制层通道比对；不是只检查 `phase > 0`。要求站立、腰射蓄力、换箭、ADS 站立、ADS 蓄力、ADS 换箭六种状态覆盖，记录接触/轴向消费误差、逐渲染帧步长、两手间距与实际源 clip。原动作 crossfade 帧不参与单动作通道相等断言，仍需查看截图确认空间接触和动作观感。

这里的源接触目标是明确的 MC 刚性手臂适配器，不是未知的命运2外部 IK 求解器。root 已统一运行三弓实际客户端，证据为 `build/weapon-visual-repair-20261008/bow-acceptance.json`：各 1148 个实际手通道样本，六状态全覆盖，终端消费误差 0、臂轴误差约 2.3e-5°。已查看六张 HIP/ADS held 截图，HIP 左手恢复在握把处，ADS 双臂主要在画面外，不能仅凭截图宣称整条右手拉弦路径与原版一致。

连续同 runner witness 进一步证明 1.0345 方块大跳是运行生命周期错误：`native.80a8a21c` 右手在 tick 140→141、约 20ms 内，旧动作仍播放而充能输入从 1 清到 0。原 `LocalPlayerShoot` 在延迟首发真正切换动作前提前 discharged；旧 FrozenPose 又保留 live charge sampler，退休姿态会被新输入重新采样。该现象不能靠补动画修复。

现在清相位和实际 render-thread 首发动作切换在同一 dispatch 中完成，只清当前 request token。充能 sampler 在 crossfade 退休时捕获一次原相位；默认 ADS/progressive sampler 继续 live，不新增曲线或时间平滑。单项 latest-phase 缓存令 81 通道只计算一次完整原骨架，旧 FrozenPose 自持旧 snapshot，不无限累积。排队后取消、GUI、物品/槽位/世界变化会在射击副作用前拒绝旧 token；queue generation 防止过期 callback 解锁新队列。

`bow-handoff-acceptance.json` 三弓实机通过：最大终端步长从 1.0345 降为约 0.498/0.457/0.413 方块，最坏 witness 已变为原换箭 `80A8A22E`。保留源 0.4687→0.4865 秒约 21.83° 的快速换箭，不对真实原曲线套任意平滑阈值。最终 fixture 增加 `old_idle_same_runner_charge_reset_count==0` 与 `charge_handoff_accepted`；最终统一客户端结果由根任务归档。

独立证据：`bow-handoff/report.json`，36 snapshot / 8748 通道，最大旧 snapshot 误差 1.1920929e-7；`bow-handoff-review/actual-queue/report.json` 执行生产 doShoot→timer→render callback，证明过期 charged/uncharged 队列不解锁新请求；reviewer 回归验证单 phase 完整 FK 一次、128 phase 有界和旧 snapshot 隔离。

## 材质交付与剩余边界

已接入的 47 (`80CF6A09`) 与 49 不能代表全部弓特效已完成。46 箭矢层的 `07AA2D14` 原 producer 仍未知，原中性零输入会实际产生 `0.2/0`，不加猜测 epsilon、颜色或 draw-phase 绑定。

52 (`80CF6A0F`) 与 48 (`80CF7D29`) 的 dependent implicit-LOD 问题已定位并修复，原始 PS 对照分别纳入 224 案总集、12 案独立集，全部通过；已安装 Trinity 两个 52 层、Ticuu 一个 48 层。关键原因是 AMD GLSL150 的扩展预处理宏未定义，运行 helper 实际走了 log2 fallback，而直接调用的诊断 query 路径与源 LOD 一致。生产采用独立按能力注册的 `minecraft:d2_lens_bow_forward`，使用原 mip 的 sRGB 硬件双线性，再明确混合两级 mip，源 bias 只应用一次。详见 `BOW_DEPENDENT_MIP_REPAIR_2026-10-08.md`。

Trinity `80D0E227` 的透明 parts 0/2/4（PS `80CFA916/80CFA91B/80CFA91E`，54/55/53）本轮已按原程序接入；原 ANISO cropped 采样差异、91B 原 VS 未知 provider 和三弓 46 箭矢层仍未完成。47/48/49/52 中未知对象 producer 继续显式 neutral 并保留缺口。材质 PS 对照、实际像素和完整游戏外观分开验收。
