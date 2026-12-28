# 射手闪身：原骨架方向与四向接入

## 当前结论

原始绑定骨架已能确定角色局部方向：+X 为前、+Y 为左、+Z 为上。依据来自已保存的原骨架绑定位置，不依赖 MC 转换矩阵或运行时世界坐标接口。

- 两眼中点相对头骨：`[+0.090632, 0, +0.055054]`；投影到水平面指向 +X。
- 双脚趾中点相对双脚踝中点：`[+0.1409155, 0, -0.094664]`；另一处独立解剖标志也指向 +X。
- 左上臂相对右上臂：`[0, +0.371476, +0.000003]`；双侧骨骼区分左右。
- 头骨相对骨盆高度为正，原 Z 为上。

这些点保留原始坐标；名称以 FNV 哈希对应，父子层级与双侧位置保留。来源为 `current_primary_solver_followup/80A8A9F9.conditional_primary_source_poses.npz` 内的原 object bind，骨架 `80C3ABDE`。

同组 branch0 的独立 `raw+60` 已解码位移与此坐标直接对应：

| 相对原绑定骨架方向 | 片段 | 源位移终点（源单位） | MC 动作 |
|---|---|---|---:|
| 前 | `80A8A9F9` | `[+6.9942822456, 0, 0]` | 47 |
| 后 | `80A8AD90` | `[-7.0202431679, 0, 0]` | 52 |
| 左 | `80A8AD92` | `[0, +7.0202431679, 0]` | 53 |
| 右 | `80A8ADC6` | `[0, -7.0202431679, 0]` | 54 |

四条曲线起点均为0，旋转为恒等的等价四元数。A9F9 有59点，其余各61点。原骨架和四条曲线的直接对照图为 `art/abilities/d2_skills_245048_20261010/marksman_anatomical_directions/run1/source_anatomical_directions.png`，数值、骨骼哈希、输入及工具指纹见同目录 `anatomical_direction_record.json`。

此前将“缺少实际角色到世界变换”当作无法判断人物局部前后左右的理由，范围混淆。`batch_next/marksman_direction_status.json` 保留当时撤回未证实映射的历史；本记录以原始解剖方向与实际曲线补上依据。原世界变换、相机和完整混合仍可独立研究，不是这次局部方向分类的前置条件。

## 当前 MC 接法

四元素猎人射手闪身入口共用这四个原版方向片段；无方向输入沿项目既有规则选择后退。地面和空中按输入方向复用同一套片段，斜向保留前后与左右两个位移分量并归一化。片段按已解析主轴规则选择，等幅斜向选前/后片段；不生成自制斜向或空中片段。空中、斜向的这一组合方式是用户指定的 MC 适配，不宣称已恢复原版空中/斜向混合图。

`MarksmanDodgeSample` 对四个动作分别读取自己的独立曲线。后/左/右曲线先投影到对应原骨架方向，取得正向行程，再使用既有 MC 比例和20tick适配，由服务端固定释放时的世界方向、执行碰撞位移并同步。没有复用 A9F9 曲线替代三向源数据。A9F9 原动画及原位移 JSON 字节保留。

`GuardianActionClient` 对四向统一禁止客户端额外水平输入，使用动作实例的开始时间与各自动作资源。包中新增释放时冻结的 `facing`，人物面朝方向独立于水平位移向量，斜向不再从位移反推身体角度。取消、瞬移、死亡、切换和收招继续使用当前生命周期；装填/拾弹仍在服务端接纳释放时调用一次。

当前源码协议为22，客户端与服务端须一起更新；50/51继续作为控制消息。旧自制闪身23/41从可播放动作范围排除，旧工程与文件保留。赌徒四向及四元素共同入口见 `docs/DODGE_SOURCE_BATCH_2026-10-11.md`。

## 工程与重放

原模型、骨架、53段用户动画、已批准A9F9及已接入批次保持。新的合并工程为：

`art/abilities/d2_skills_245048_20261010/marksman_anatomical_directions/combined_run2/guardian_skill_release_batch.bbmodel`

共65段：之前62段加AD90/AD92/ADC6三段。三段直接取自已冻结的 run4 BB 动画，不重解码或重定向。直接合并第一次仅因 `destiny_research` 注释范围不同而拒绝，记录保留在 `combined_run1`；载体工具确认所有模型/骨架/工程字段相同，保留当前工程注释并单独保存原注释，再完成合并。

复跑命令须给全新输出目录：

```powershell
python -X utf8 -B tools/destiny_skill_assets/latest/integrate_marksman_cardinal_assets.py --out <新资源目录>
python -X utf8 -B tools/destiny_skill_assets/latest/stage_marksman_cardinal_bb.py --base art/abilities/d2_skills_245048_20261010/batch_next/combined/run1/guardian_skill_release_batch.bbmodel --source art/abilities/d2_skills_245048_20261010/marksman_tp_candidate/run4/marksman_conditional_target_tp.bbmodel --out <新载体目录>
python -X utf8 -B tools/destiny_skill_assets/latest/merge_current_skill_batch_projects.py --base art/abilities/d2_skills_245048_20261010/batch_next/combined/run1/guardian_skill_release_batch.bbmodel --append <新载体目录>/marksman_cardinal_append.bbmodel --out <新合并目录>
```

资源工具默认只生成；`--install` 才复制三段运行时和三份曲线到MOD。它拒绝覆盖不同内容，保留A9F9。三条命令本轮分别实际执行；没有运行编排器、Blockbench或游戏。

## 打包和未完成范围

本次新增三段既有转换资源的实际方向入口，尚未进行这三向的实机/多人验收，不继承旧A9F9 LAN回执为本次通过。独立第一人称、原版阶段/事件和相机、完整原始混合仍有缺口；原单位与MC比例、原时钟与MC20tick分别记录。

用户要求停止逐项打包和验证。此前协议21的进程已在停止请求前完成（退出0），日志为 `marksman_anatomical_directions/final_build.log`；它不包含当前协议22、空中/斜向及四元素共享接线。当前源码尚未编译打包、实机或多人验证，统一留到动作批次完成后执行，未部署到用户客户端。其他技能的批量接入保留，四元素三职业体系尚未完成。
