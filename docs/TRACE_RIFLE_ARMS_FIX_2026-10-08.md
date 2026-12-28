# 神性、毁灭雕像的原动作与 MC 手臂转换

源选择器与换弹轨没有选错。神性用 `1FA0E1A5 / 80A8A395`，毁灭雕像用 `94AEE2AE / 80A8A43C`。原弹匣存在运动；毁灭雕像的几何没有拉机柄绑定，不能另套其他枪的零件运动。

找到的具体错误是 MC 刚性手臂使用手腕旋转加固定 idle 校正。原版手腕可以弯曲，MC 的整条臂不能承担这段腕部弯曲。换弹期间当前 MC 臂与源肘到接触点的方向最大差：神性左 60.75°、右 35.64°；毁灭雕像左 52.84°、右 44.05°。

两枪原 attachment 23/24 相对自身手腕的位置在全部换弹采样中恒定，最大变化约 `1.5e-7 m`。因此保留原 attachment 端点，只把 MC 臂的轴向改为当前源 elbow→attachment，滚转使用源 forearm。没有套用弓的独立 locator 替换规则，也没有添加动作或 IK。

通用 `hand_binding(..., source_arm_axis=True)` 与 `assemble_source_player` 已使用这项坐标适配。旧调用默认行为保留，弓的 `bind_skeleton` 分支保留。当前 Java `NativeObjectPoseMapper` 无修改，复用已存在的 forearm 与接触轴契约。

本次刷新神性 20、毁灭雕像 18 条原 clip 与各自 12 个动作别名，覆盖换弹、腰射、瞄准、跑动、出收枪等原动作。只替换左右手的 rotation；原 position/scale、所有非手通道、音效标记、时间轴与选择器逐字段保留。运行旋转保存 8 位小数，Blockbench 文件未改。同步位置为 MOD 源资源、对应 workbench `converted/first_person` 和 authoring resourcepack。

验证：全部源采样的接触轴误差 ≤ `1.91e-6°`，端点误差 ≤ `4e-15` 个模型单位。独立编译未修改的 production Java Mapper，114 个源 pose / 228 只手通过，位置差 ≤ `1.78e-14`，旋转差 ≤ `2.42e-6°`。12 个回归测试通过，包括弓原契约。上述是源到运行资源的转换与 Java 数值验证；实际客户端换弹、射击、动作切换由主任务统一运行验证。

可复查记录：

- `build/weapon-visual-repair-20261008/beam/reload-hand-relative-audit.json`：修复前的原接触点与 MC 臂方向。
- `build/weapon-visual-repair-20261008/trace-arms/weapon_4103414242/report.json`、`weapon_1363238943/report.json`：每条 clip 的源 SHA、原映射校验、逐字段保留与发布路径。
- `build/weapon-visual-repair-20261008/trace-arms/java/result.json`：当前 Java Mapper 与源 fixture 对照。
- `tools/weapon_pipeline/refresh_native_hand_axes.py`：可复用的 source pose 审核、staging 与刷新命令；拒绝未匹配的编辑手轨或独立 bind-contact 契约。

实际客户端准入使用新增 `trace_arms` scope。`export_trace_reload_client_fixture.py` 从两枪自己的原 NPZ 和当前 rig 重新计算密集手臂及零件期望值，写入 `build/weapon-visual-repair-20261008/trace-arms/reload-client-fixture.json`，没有从导出动画反抄期望骨骼值。`SourceTraceArmsClientSmoke` 自动执行两枪各战术、空仓换弹，共四案；按实际 runner 时钟取样，通过 `posedModelProbe` 在模型清理前读取最终 MC offset、quaternion、scale，并与独立源期望比较。八个中段阶段、94% 以上尾段、左右臂与弹匣的实际动态范围均为必过条件。该 scope 不注入曲线、不修改时钟或速度。

客户端结果路径为 `build/fallen-client-smoke/source-trace-arms-acceptance.json`。四案完成后还调用当前 `NativeObjectSessionSmoke`，覆盖同实例背包复制、首次渲染前射击、槽位/世界边界以及权威火箭发射队列共 17 项，生成独立 `object-session-isolation.json`。

最终实际客户端四案均通过，归档 `build/weapon-visual-repair-20261008/trace-arms-acceptance.json`：每案 196–199 个最终渲染采样，全部播放到 phase 1；最大位置误差 `0.004941413` 个模型单位、旋转误差 `0.0090764°`。两枪均实际观测到服务端换弹状态开始后回到 `NOT_RELOADING`，同步弹匣补满到神性 194 发、毁灭雕像 94 发，最终主轨退出换弹回到 `native.80a8a422`。同次客户端的 object-session 17 项也全部通过。

首次 fixture 错把 `clientReloading` 本地意图标志当作普通换弹完成信号；该旧标志在两枪普通换弹后仍为 true。修正的是 fixture 的完成观测：要求真实服务端状态结束、同步弹药补满、实际 runner 退出换弹三项联合；没有清标志或跳过换弹。该标志残留已记录，未宣称本轮修复生产标志生命周期。
