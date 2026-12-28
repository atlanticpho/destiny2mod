# run6标准的第一人称整批修正

当前追加状态：用户要求取消手腕分块后，可见几何改为上臂＋连续前臂/手套两段，源Hand仍保留供语义握点和道具旋转使用。补接连锁闪电40与组合打击25后，当前14个独立FP／17个action；最新编辑工程为`art/first_person_edit_20261012/run11_final/`。本页下文13FP、run9、48张实测及`package_run1`描述的是取消手腕分块之前的保留快照，不能作为当前两段几何实机通过证据。当前补充与验证边界见`docs/NATIVE_FP_CONTINUOUS_FOREARM_2026-10-12.md`。

用户接受`art/first_person_edit_20261012/run6/`的手臂，授权以此修复全部第一人称并补道具旋转。本批已将现有12个独立FP片段整批修正，另提取/转换/接入闪现1条，当前13个独立FP覆盖15个action；本页持续单列旧入口及尚未确认的原版附件，不能据此声明所有第一人称或四元素体系完成。原用户工程、原NPZ、run6、旧挂点和旧失败画面均保留。

## 身体与手

采用源解剖绑定构造上/下臂几何基准，修复外肩朝内的约180°错配。源绑定肩宽适配为MC的12px中心距，偏移按源胸部旋转运输，给8px身体保留空间。保留源Hand世界朝向，新的前臂局部关系为`inverse(newLower) * worldHand`；手面仅补目标护手几何的左右90°轴适配。没有整模型翻180°、把左右骨骼交换或为了遮挡整体推远相机。

10条近战转换为`held_grip_camera_20261012/anatomical_retarget_run1/melee/`，2条站/蹲共享手雷为同级`grenade/`。目标仍为4px上臂、4px前臂、2px刚性手，源手指没有逐指移植。MC两骨长度约束的源腕误差另记：盾投左侧最大0.298807px、奇点左侧0.167803px、飞刀戏法右侧1.006077px，不能称原端点全帧完全还原。

| 源片段 | 当前技能/共享动作 | action |
|---|---|---|
| 80A8A606 | 半影冲击 | 58 |
| 80A8A5A6 | 陷阱炸弹 | 49 |
| 80A8A5B8 | 圆盾投掷 | 59 |
| 80A8A602 | 口袋奇点 | 60 |
| 80A8A5B6 | 加重飞刀 | 61 |
| 80A8A5C3 | 飞刀戏法 | 62 |
| 80A8A5B3 | 投掷飞锤 | 63 |
| 80A8A600 | 天火 | 64 |
| 80A8A5BC | 焚烧响指 | 65 |
| 80A8A5A4 | 球形闪电 | 26 |
| 80A8A59C | 站姿共享手雷 | 72/73 |
| 80A8A59B | 蹲姿共享手雷 | 70/71 |
| 80A8A59E | 闪现（猎人/术士共享） | 42 |

## 道具旋转

此前BB确有rotation关键帧，但使用通用武器contact24世界旋转，反向抵消了实际Hand的旋转。补找到本版真实control rig80C3C239/80C3C247及所属actor/skeleton，以原prefix及solver完整解码四条76/78控制片段；尾骨的局部R/T均恒定，世界R仍等同通用contact，不是缺少旋转关键帧。真实主武器尾骨不能升级为技能锤/刀最终附件。

原动作selector中B3/B6各只有一个primary候选，原刀/锤实体有静态locator但无自身control/action组件。暂未恢复原版最终技能附件、独立自转、辅助层或显隐调度。证据为`held_grip_camera_20261012/prop_rotation_decode_run1/attachment_boundary_run1/`，完整解码为`decoded_full_run1/`，独立公式核对为`adapter_crosscheck_run1/`。

三种实际手握道具使用明确MC静态握持适配：`worldProp = E * sourceHand(t) * inverse(sourceHandBind) * sourceContactBind * markerLocal * inverse(C)`，然后存为新前臂相对旋转。绑定Hand/contact旋转相同，无额外人工扭转；每帧保留源Hand的真实旋转，避免旧contact抵消。飞锤、加重飞刀、飞刀戏法的最大世界转角分别165.625654°、148.477706°、138.391642°，Hand相对握持关系误差≤2.56e−15。三项`native_prop_rotation_recovered`及`native_FP_prop_attachment_verified`均为false；恢复源Hand驱动不等于原道具独立自转恢复。

圆盾沿实际MC前臂安装分支转动，未强改为手掌握持。新BB按同一前臂位置、旋转及真实护手外侧导出；原运行安装参数不变，仅更新身体/挂点哈希。

## 发布、BB与复现

`tools/destiny_skill_assets/latest/stage_native_fp_anatomy.py`预检全12条原NPZ、时间、源Hand和肩位、run6对照；冻结审计输入，备份后用逐文件`os.replace`写入，异常可回滚。不是多文件全局原子提交。`anatomical_publish_run1`为旧contact保持的暂存；实际安装为`anatomical_publish_run2`，19文件：12身体、4新挂点、3注册/握点文件，安装后与候选逐字节一致。回执`installation_20261012T111208424357Z.json`。服务端事件、能量、位移和伤害没有因此改动。

三握持旋转生产工具为`export_fp_hand_driven_skill_props.py`，已执行输入/输出为`hand_prop_rotation_run2/override_index.json`。保持原版未确认状态，发布器不会把它升级为完整原旋转。

闪现新增链为已确认family inventory95544329/1237488984→334B→key18057C7B→独立FP actor80C34923 selector#10/type1→bank#10@3552/hash64 C2B34B1327670000→A59E；不是把TP A6D5复制成FP。fresh9资源、原prefix/solver解码71采样，手臂/Hand的72控制完整接受，尾4未接受，完整组合仍未恢复。输入及转换为`blink_fp_run1/`。`stage_native_blink_fp.py`接1 runtime及profile42、同步注册依赖共5文件，复用已验证的drift/rollback；原12runtime和4socket逐字节未变，闭包31mesh/4FP adapter通过。`blink_fp_publish_run1/installation_receipt.json`记录当前13FP/15action；loader明确admit HUNTER_BLINK，沿现有服务端动作时间，无新事件。Blink未实机。

最终13份自含纹理、单动作、带MC相机及当前护手的编辑BB为`art/first_person_edit_20261012/run9_batch/`。新批次飞锤/飞刀保留run6手臂，补新握持旋转；完整文件名、原资源及执行工具快照见`export_index.json`。`export_fp_manual_edit.py --all --allow-shared-camera-measurement --receipt art/abilities/d2_skills_245048_20261010/held_grip_camera_20261012/client_anatomy_props_run1/receipt.json --out <新目录>`可复现，`--conversion`可重复指定。Blink共用其他12段实测的MC hand-pass相机，索引明确`camera_sample_same_clip=false`，不伪称A59E已采集。BB载入/数学一致不代表实机视觉通过。

## 实机与未完成范围

一次统一客户端实际结束，17case共50PNG保存在`held_grip_camera_20261012/client_anatomy_props_run1/`。12个独立FP加4个无甲道具case共48PNG，起/中/后三阶段齐；额外TP Sentinel只有2/3，缺early原样保留，严格checker仍返回两项缺口。原回执不改，平铺归档路径通过`screenshot_path_mapping.json`映射并逐图SHA核对。`client_anatomy_props_review_run2/scope_FP_complete.json`只证明本次FP采集范围完整。此前`client_hand_batch_run1`仍是旧版本的失败画面，不作为此次通过证据。

24个实际握点/盾安装检查误差最大3.04e−7blocks；120个臂采样中A5BC late/right有1个可见近裁三角、中心近裁为0。实际共同camera parent=I、depth0、手投影70°。这些数值不是视觉通过。六张联系表已图审：道具方向随手动作变化，手臂/道具普遍偏暗，B6/C3/B8、A5BC/A59B部分阶段仍有明显遮挡，记录于`VISUAL_OBSERVATIONS.md`，`visual_pass=false`。

实际发包中普通手雷旧action6、跳雷43均已转70–73，走本批独立FP。旧闪现42已被新增A59E接管，保留旧文件作历史/缺资源回退；仍活跃的旧入口为连锁闪电40、基础近战9、组合打击25。三项尚无同技能已解码独立FP，不能把其他动作硬套进去。已有`fp_base`研究11候选尚未运行绑定，枪械专用动画也属其现有渲染入口。本页未将这些范围算作已修复。

完整原版技能道具附件/独立自转、原版动态相机/IK/辅助混合、手指，以及本人FP全部阶段遮挡验收仍开放；多人和服务端此前验证没有因本次数学检查自动升级。
