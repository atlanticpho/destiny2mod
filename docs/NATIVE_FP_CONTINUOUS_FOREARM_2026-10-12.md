# 第一人称连续前臂与保留道具旋转

用户要求“手腕的分块取消，但是保留武器的旋转”。当前14条已绑定的独立FP统一绘制上臂和连续前臂/手套两段；不再绘制可独立旋转的手部mesh。接受的run6肩臂解剖基准、12px肩距、源姿态及相机depth0保持。原始模型、源NPZ、run6、run9和用户工程均保留。

## 几何与道具

`NativeGuardianFPGeometry.continuousForearm`直接保留原护手lower batch的每个面，减去原肘部绑定原点，不沿手腕剪切、不重复腕平面。当前护甲绘制该完整表面；无甲普通/细臂皮肤将8个下臂纹理行映射到连续6px几何，维持此前总长度。历史分割面仍在几何诊断里可读，但不参与当前绘制。

源Hand的18列schema2采样继续保留。逻辑转换仍含4/4/2参考段；这属于源语义与转换契约，实际显示适配为连续前臂，不表示仍绘制三段。Hand不再驱动可见手部网格，仍决定语义握点朝向和三种手握道具的旋转。飞锤、加重飞刀和飞刀戏法的socket旋转数据未改，不乘第二次Hand旋转。

取消手腕几何旋转后，手掌位置固定于前臂轴：`elbow + lowerR * [0, 1.25 * lowerLength/16, 0]`。语义手socket在此处保留`lowerR * wristR`朝向；手握mesh仍使用`lowerR * socketR`。因此武器绕连续手套的掌点旋转，而不会因被取消的腕关节让握点绕腕端游走。这是明确MC握点适配，未宣称原版动态IK、最终附件或独立自转已恢复。圆盾继续使用原前臂安装分支。

运行代码：`NativeGuardianFirstPersonRenderer.java`、`NativeGuardianFPGeometry.java`、`NativeSkillMeshRenderer.java`。修改前快照保存在`held_grip_camera_20261012/continuous_forearm_run1/previous/`。新BB通过反向运输`inverse(wristR) * lowerPalmOffset`保留Hand父骨和相同道具世界旋转，HandGeometry无可见子网格。

## 本批补接源动作

| MC action | 技能 | 独立FP源 | 绑定证据及范围 |
|---|---|---|---|
| 40 | 连锁闪电 | 80A8A5A4，与电球共享 | item1232050831→80DE1206→wrapper80C30F5D/main80C3280F→typed365C默认73D45398→selector37/type1→bank53→A5A4 |
| 25 | 组合打击 | 80A8A5A3 | item2716335211→80DE1200→wrapper80A5B07E/main80C33B64→typed365C默认A561CF51→selector34/type1→bank48→A5A3 |

两条均枚举被选item的8个局部key及默认参数行，无367D动作覆盖；初始化逻辑合并主/次默认。非item的367D分支保留在报告中，其激活及原游戏实时派发未验证，不把静态绑定升级为完整调度恢复。准确原始引用、版本、包、字段偏移及反汇编在`legacy_fp_routes_run1/inherited_source_run1/reference_index.json`，入口摘要为`static_route_summary.json`。

组合打击已实际解码28源帧／55采样，72个骨架控制的S/R/T均接受，尾4控制仍未接受；按run6同配置转换，保留Hand。连锁复用现有源一致A5A4，不复制另一个看起来像的动作。`legacy_fp_publish_run1/installation_receipt.json`记录新增25/40，14runtime／17profiles；原13条runtime及4条socket字节不变，31mesh／4FP adapter闭包通过。loader追加25/40。

当前MC猎人action25本就供充能组合打击和未充能拳击共用；新源链确认的是组合打击。未充能分支沿用该动作属于既有MC共用策略，不视为已确认原版未充能绑定。基础近战9同时用于泰坦及术士、时长和前置不同，仍缺原版unpowered请求→wrapper/default的选择边，未拿飞锤或电球的默认资源替代。审计在`basic_melee_fp_research_run1/`。

## 编辑工程、复现及验收范围

最新14份可编辑单动作BB：`art/first_person_edit_20261012/run11_final/`，含护手原表面、道具原mesh、MC相机和隐藏躯干参考。`export_index.json`记录源文件、实际运行身份、输出SHA及相机证据范围。14段均使用本次同片段的实际MC hand-pass相机测量，原回执永久归档为`client_continuous_batch_run1/receipt.original.json`。手腕分块取消前的run9和中间run10不覆盖。

```powershell
python -X utf8 -B tools/destiny_skill_assets/latest/export_fp_manual_edit.py --all --receipt art/abilities/d2_skills_245048_20261010/held_grip_camera_20261012/client_continuous_batch_run1/receipt.original.json --out <新的输出目录>
```

此前`client_anatomy_props_run1`的48张FP仅属于取消手腕分块前的三段绘制。此前13FP/15profile的`package_run1`也保留为快照。

本次唯一统一客户端批次正常自动退出，19个FP案例、54/57张PNG、14个独立源片段均实际绘制；新42/40/25三次采样齐。有甲加重飞刀early、陷阱炸弹mid/late三张缺采保留，未单项重跑。原回执字节不改；`receipt.json`仅另加平铺图片路径/SHA便于检查，`archive_receipt.json`保留源/归档对照。不能把原回执与带路径注释副本混用为新的原始证据。

专用checker为`check_fp_continuous_client_receipt.py`，结果在`client_continuous_review_run1/`。严格errors3均来自上述缺采/案例阶段不齐，未抹平为通过。23次实际道具掌点/安装与整矩阵核对无数值错误：掌点最大2.57e−7blocks，整矩阵5.36e−7，旋转1.86e−7rad。132条条件几何记录中，焚烧响指late/right有1处边缘近裁交叉，中心近裁0。源插值、原面重建和矩阵闭合不能替代视觉验收。

root已查看全部54张对应的六张原联系表；按案例/阶段对齐的三表在`by_case/`，缺采保留空格。手套表面连续、锤/刀方向随动作变化；部分刀/盾阶段仍大面积遮挡，护甲/道具普遍偏暗，`visual_pass=false`。图中电弧能量效果属于现有MOD表现，不作为新版原版特效恢复证据。

两段绘制与BB的独立反解核查在`continuous_forearm_run1/independent_review.json`：14BB／28空HandGeometry、原13runtime与4完整socket字节不变，3个握持位置误差≤8.05e−16blocks，世界道具旋转误差≤2.55e−15。此数学审计同样不是原版实机证明。

最终统一生产构建记录在`package_run2/`：本次一次`compileJava processResources verifyGunDataParity jar`成功，无`-PgameTests`；14FP／17profiles／29相关资源与live及输入快照逐字节一致，ZIP CRC、重复项、源码漂移和精确测试入口类排除通过。稳定审阅包为`destiny2mod-1.0.0-review.jar`，1,296,388,778bytes，SHA256 `4700f268cb144025276a14e713a36b6ca58467c6672863a2f5cf5c10a5c55cb1`。旧包备份保留，未安装用户游戏。此包是当前动画改动的审阅交付，不代表四元素或多人完整验收。

尚未解决：基础近战9的原版绑定；上述3张阶段缺采；部分遮挡/暗面与1处边缘近裁；原版最终技能道具附件与独立自转；原版动态相机/IK/辅助混合及手指。总交付状态为`continuous_forearm_run1/delivery_status.json`，未将编译、BB或局部实绘写成全FP/四元素完成。
