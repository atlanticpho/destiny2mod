# 技能武器握点与第一人称相机修正

最新进展见 [第一人称肘腕与掌背绑定修正](NATIVE_FP_HAND_BINDING_2026-10-12.md)：12FP已补Hand旋转及统一肘腕骨长，随后确认并修正目标掌背90°轴错配，后者已编译尚未实机图审。新增17case/51图保留失败画面和9项近裁finding；不能称为相机修复通过。下文的5/8、7/8掌心是旧批次状态，已由独立手块/Hand旋转公式取代。

27条掌柄与4条盾挂载保持接入；第一人称0.90格整体前移候选仍为否决/撤回，额外camera depth为0。第一人称遮挡、双臂构图和原版camera绑定尚未修好。原100张候选画面与失败结论保留。

范围是当前原版技能mesh的31条手持绑定（27第三人称、4独立第一人称）和1条持续电棍适配。枪械各自的独立武器动画系统没有因本批被批量更改。四元素技能体系整体仍有原覆盖矩阵中记载的缺口。

## 已查明的问题

原手持路径在弯曲后的前臂坐标系中先走到肩下12像素，再加原版腕到locator的位移。当前经典皮肤/护手手部实际止于肩下10像素，掌心约在9像素处，右/左掌中心分别偏移-1/+1像素；slim皮肤为-.5/+.5像素。把原腕点当作MC掌心，使有正确原版grip矩阵的物品仍能落在手外。

投掷飞锤还存在独立错误：同技能原投射体 `80C38BC4 / 80C34258` 没有grip或equipped_anchor，原配置使用单位mesh_to_locator矩阵。源模型根点不能作为握柄点。本批从同一原mesh中定位32个连续圆柱柄三角面，取两个原柄环中心的中点 `[0,0.198802675,0]` blocks作为显式MC握点，未改原顶点或借用燃烧锻锤的grip。

全批inverse-grip代数闭合后仍发现部分匕首、烈焰战锤和暮光斧有物理脱掌帧。已继续从各自同mesh的柄截面定义MC握点；黎明剑也以本mesh柄段中点适配。选择的是握柄面，检查不靠刀刃/斧头碰到掌块来通过。

第一人称独立骨架与原版动态相机/投影尚未完整恢复。当前MC粗臂和护臂在共同默认眼点下有实际可见三角面跨过近裁剪面；肩部在相机后方本身并不是错误判断标准。没有发现本批坐标轴反向、16倍单位错误或误渲染胸甲。

## 已接入的MC适配

`guardian_skill_grip_adapters.json` 单独保存每条 view/clip/inventory/hand 与原body/socket/mesh SHA。原动画、socket曲线、原mesh、贴图和用户BB保持原文件。新公式为：

```text
T(实际MC掌心) × R(原socket) × T(-meshToLocator(同mesh握点)) × meshToLocator
```

原socket和mesh旋转保留；目标手部比例与缺少独立手掌/手指关节造成的位置差异显式归为MC适配。FP护手和纯皮肤的实际掌心分别位于肘下 `5/8` 与 `7/8` 的下臂长度，不能共用一个腕偏移。持续电棍使用已闭合的原grip同样映到实际掌心。世界投射物不使用这些握持变换。

当前27条绑定启用掌心/柄段适配。另4条盾牌绑定使用独立的 `guardian_skill_shield_mounts.json`：各自原mesh的盾盘中心、法线和厚度映到实际左前臂外侧，保留1/64方块间距。哨兵盾与投掷盾原盘法线相差90度，各用自己的盘坐标。该显示策略明确属于MC前臂挂载，未恢复原版前臂/浮动关系；不消费无确切模型根关系的共享socket旋转与位移，不改原socket文件。世界飞行盾路径不受影响。

`guardian_fp_camera.json` 保存显式MC camera-space试验参数。0.90候选曾将两臂、道具和掌心socket共用父空间向前负Z平移；它消除了采样近裁交线，却将实际48/48肩中心推入视口，也使两臂投影靠拢。该候选已撤回，当前额外depth为0，恢复本批前的源相对放置；这是回退，不是修好相机。世界摄像机、服务器位移、原曲线和尺寸未改。进一步增大前移和简单拉开肩距的提议也已撤下。

当前源相机桥接来自body actor `80C304B0` 拥有的 `80C3ACBF` 默认值，不是已经绑定的独立FP实时camera。独立FP `80C34923` 的76节点/控制中未找到已证camera节点，`b_utility` 也没有camera绑定证据，不能沿用旧武器工具的约定强认。需要纠正第一人称相机/组合与目标两骨重定向的关系，不能把共同Z平移当成完整解法。

## 检查与证据

根目录：`art/abilities/d2_skills_245048_20261010/held_grip_camera_20261012/`。

- `grip_audit_run1/held_grip_audit.json`：31+1项的原状态与初步目标掌心几何审计，记录全部源键、各皮肤掌体、inverse-grip闭合及实际三角接触。初稿有待补的柄点，不能当最终候选。
- `grip_audit_run1/guardian_skill_grip_adapters.candidate_run2.json`：当前27条适配候选；`geometric_handle_contact_run2.json` 对新增/修正9条逐帧检查选中原柄面接触，在armor/classic/slim三类掌体均覆盖全帧。
- `grip_audit_run1/*_MC_handle_evidence.json`：各柄点的原mesh导出、原三角/顶点索引与截面边插值。飞锤独立证据为 `throwing_hammer_same_mesh_shaft_evidence.json`。
- `grip_audit_run1/shield_mount_stage_run1/`：4条盾盘挂载、各自原盘中心与法线、三种皮肤和8套男女护手的分离下界及工具输出指纹；属于离线几何证据。
- `fp_camera_run1/final_depth/fp_camera_measurement.json`：12个源clip、12种皮肤/男女护臂几何、源间隔4细分、VFOV110离线近面扫描，0.90候选可见近面交线为0。它是几何检查，不是实机通过。
- `world_mesh_contract_run1.json`：31条源body/socket/mesh/texture pin及原世界mesh角色保持原合同。
- `compile_after_camera_rollback.log`：撤回错误camera候选后的主源码、staged GameTest源码及资源统一编译通过。
- `client_batch_run1`：真实集成服务器生产预览35case、100张PNG，实际绘制30/31绑定。缺哨兵盾 `3f66d6ad/a94f` 三阶段；未伪造补图。记录属于0.90候选，不能当回退后的实机证明。
- `client_review_run1`：实际attachment矩阵、原FP曲线插值、真实hand投影及图审。世界FOV70/90时手部实际投影均约70度。近裁未见交线但camera构图被否决；飞刀与粗护手存在实际遮挡。独立FPcamera名字/组件的单轮有界检查也在此目录。
- `integrated_run1/integration_record.json`：当前source快照、全部100张图SHA、回退与未解决项。其完整技能验收标志仍为false。

复现工具：`audit_skill_held_grips.py`、`stage_mc_geometric_skill_grips.py`、`stage_mc_shield_forearm_mounts.py`、`measure_native_fp_camera.py`、`check_skill_grip_camera_receipt.py`、`record_skill_grip_camera_batch.py` 位于 `tools/destiny_skill_assets/latest/`。本批未改 `d2_pulse_86657` 研究，不重新声明原版释放时点或完整原版粒子。

## 当前边界

原版手指闭合、手部IK、动态相机、投影、完整材质及源可见性调度尚未完整恢复。方块掌体与柄面接触只是必要条件，不等于原版完整握持姿势。此次画面预览也不等于真实技能释放或多人验收；上一批飞锤真实双客户端释放与伤害证据仍单独保留。

本批当前未打包、未安装，未将四元素体系或所有武器位置标为完成。
