# 第一人称肘腕与掌背绑定修正（仍在进行）

最新状态：已按run6标准整批接入肩臂，补连锁/组合后当前14片段/17action。按用户追加要求，手腕可见分块已取消，手套并入连续前臂；源Hand及锤/刀旋转保留，盾仍随前臂。最新连续前臂工程在`art/first_person_edit_20261012/run11_final/`，当前范围与验证以`NATIVE_FP_CONTINUOUS_FOREARM_2026-10-12.md`为准。此前13份run9、48张FP实测与package_run1均为三段几何快照，不能验收当前两段几何。基础近战9仍缺原版绑定；以下“未回接”等属于此前历史，不能作为当前状态。

2026-10-12用户接受run6手臂动作，随后指出锤、刀只有明显位移。核查确认道具rotation轨道存在，但当前候选contact24的世界旋转仅约16°，反向抵消Hand的大幅旋转；道具实际attachment及未接受武器尾控制仍未解码绑定，当前单骨mesh没有独立自转轨道。因此“已保留旧socket世界R”只证明导出一致，不证明原道具完整旋转正确。已认可手臂不改，后续单独修道具驱动；未回接MC、未补人工自转。

2026-10-12后续修正：本页以下12份运行资源仍为此前发布批次，随后确认上/下臂解剖绑定基准遗漏和MC肩宽错配。新转换在`held_grip_camera_20261012/anatomical_retarget_run1/melee/`；本次飞锤/飞刀编辑工程为`art/first_person_edit_20261012/run6/`，已重算手部/道具相对旋转，尚未覆盖运行资源。原同构检查不能证明旧外肩朝向正确，详情见该目录说明与独立源审计。不能把这次BB修正记为MC实机通过。

当前已接入12个独立FP片段的源Hand旋转与统一目标骨长。用户指出掌背后，又确认了目标模型与源手坐标之间的90°轴错配，已修正源码与新BB。该掌背修正已编译，尚未实机图审通过；遮挡、相机和完整原版组合仍有缺口。

## 源与目标分别确认

源骨架用腕与四个指根拟合掌平面，由绑定姿态中中指、无名指、小指的弯曲方向确定掌侧符号，再用拇指位置确认左右。12个缓存片段两侧Hand控制及命名指根均已接受。不能用镜头朝向或资源名字确定掌背，也不能根据每帧伸指/收指重新翻转掌侧。

源掌侧在本次Hand语义坐标中约为−Z，与精确−Z差约2.02°；拇指为左+X、右−X，+Y沿腕到中指根。指根中心跨度约1.034px，不等于原网格表面宽度；当前没有已绑定的原FP臂网格，未据此擅自缩窄手臂。

现有8套男女护手另有直接模型证据：右手hand_back/knuckle在−X外侧，左手在+X外侧；掌垫在相反内侧，双手thumb在−Z。四指/指节装甲沿模型Z排列。新源Hand坐标的指横向是X，直接乘源Hand旋转会把模型掌背接错90°。

保持+Y纵轴并同时匹配掌侧和拇指时，唯一的proper rotation为：右手模型绕Y+90°，左手绕Y−90°，行列式均+1。该变换只用于目标手块几何；源Hand旋转、武器socket旋转与相机位置均不因此改变。普通皮肤缺少显式拇指/掌垫结构，按MC身体内侧面作为掌面的适配约定处理，不宣称任意自定义皮肤图案均有人体语义。

证据根目录为 `art/abilities/d2_skills_245048_20261010/held_grip_camera_20261012/`：源侧见 `fp_retarget_audit_run1/source_palmar_dorsal_audit.json`；目标侧见 `client_batch_run1/arm_bind_geometry_audit_run1/`。源姿态是条件primary，完整原版辅助混合与IK仍未恢复。

## 肘腕、手块与握点

旧FP绘制将护甲肘到腕4px按8px缩放，护甲腕部仅到源肘腕距离的一半。皮肤另造8px下臂，两者比例不同。新目标统一为上臂4px、前臂4px、独立手块2px：上臂按源upperLength/4缩放，前臂与手块按源lowerLength/4缩放。源肩、重定向肘、重定向腕的轨迹和两骨约束不变。

护甲原inner-edge枢轴与FP中心轴不同，三段运行时顶点分别减去原局部[±1,0,0]、[±1,4,0]、[±1,8,0]px。原Art、JSON和用户BB不改。Brave/Techsec掌块原Y7.94..10，跨腕的四侧面属于完整palm cube，按其六面精确签名整体归手，保留闭合；未知跨面才走通用剪切。

Hand世界朝向为 `E Rhand(t) inverse(Rhand(bind)) E^T Bhand(bind)`；运行数据存 `inverse(currentLower) worldHand`。掌心为重定向腕加Hand旋转后的[0,lowerLength/64,0]blocks。手臂、实际绘制pose socket、道具握点使用同一端点与时钟。武器保持 `lower * 原socket R`，原socket已经折入Hand/contact旋转，不能再次乘Hand R。

新18列schema2转换/可编辑BB位于 `hand_retarget_run2/melee/` 与 `hand_retarget_run2/grenade/`；旧研究、旧BB和原NPZ均保留。运行资源在 `guardian_animations/fp/`。12份运行资源与新BB批次对应JSON逐字节相同；只有BB手几何绑定增加左右四分之一转。四条FP道具曲线另存 `_hand_v2` 元数据重绑副本，原曲线帧完全不改，旧socket文件保留。

复现工具为 `retarget_native_melee_fp.py --hand-articulation`、`stage_native_fp_hands.py`、`audit_native_fp_palmar_side.py`、`audit_native_fp_hand_dimensions.py`。输出必须用新目录。发布器先校验整批原资源与独立审计，备份原资源，再更新body/socket/握点pin；未来运行会冻结审计输入副本。

## 实机状态和未通过项

`client_hand_batch_run1`保存一次17case、51张实际PNG：12独立FP、四个无甲持械case、上次漏拍的哨兵盾变体；三阶段捕获完整，gaps为0。`client_hand_review_run1/receipt_check.json`仅证明源姿态和实际绘制矩阵接线，不能作为视觉通过。圆盾变体已实际绘制，上一批漏拍来自测试准备时序，本轮采用配置与释放分离的测试流程，生产逻辑未因此改动。

这51张图拍于掌背四分之一转修正前，属于已保留的失败画面证据。FP仍有9项近裁finding，飞刀部分阶段严重遮挡；当前depth=0，未重新采用整rig前移或肩距猜测。不能把这些PNG作为新掌背绑定的实机证明。

最新掌背修正的Java/GameTest源码统一编译通过，日志 `compile_after_hand_anatomy.log`；没有再按单技能打包、重播或重复网络测试。尚待新掌背图审、FP构图/遮挡修正、Shader/Iris与多人范围验证。无新服务端技能事件、能量、位移或伤害改动；四元素覆盖缺口不因本批减少。

发布回执 `hand_stage_run2/installation.json`记录的原审计文件后来被审计任务更新，旧审计SHA当前不可重取；回执保持原样，不改hash。12份发布前资源均保存在 `hand_stage_run2/previous/`，最新来源复核单独记录。该证据管理缺口与动画源NPZ/原资源是否保留分别报告。

本批未打包、未安装，未宣称第一人称修复或四元素体系完成。
