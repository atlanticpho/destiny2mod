# 电弧猎人、术士与美术更新（2026-09-11）

本批交付为可编译的首版实现，未启动 Minecraft，游戏内手感、光影兼容和多人同步仍需实测。

> **名称更正（2026-09-13，按官方 Manifest `zh-chs`）**：本文里的「球状闪电」官方中文名是**球形闪电**；
> 「风暴之拳」官方中文名是**雷霆万钧**（Stormtrance，即本项目实现的近战连锁超能）；
> 录像里的远程光束超能叫**混沌之触**（Chaos Reach）。完整对照与定义编号见
> [ARC_WARLOCK_ABILITY_REFERENCE.md §8](ARC_WARLOCK_ABILITY_REFERENCE.md)。

## 操作

| 按键 | 功能 |
| --- | --- |
| K | 技能选择，点击当前槽位展开可选技能 |
| V | 猎人闪身 / 术士裂痕 |
| Z | 当前手雷 |
| C | 近战，按现有短按/充能输入规则处理 |
| F | 能量充满后释放超能 |
| 空中再次按空格 | 猎人二段/三段跳，术士开启滑翔；术士再次按下取消滑翔 |
| 电弧法杖期间左键 / 右键 | 横扫 / 重击 |
| 风暴之拳期间左键 | 闪电攻击与附近目标连锁伤害 |

技能选择由服务端校验职业、选项和忙碌状态，选择不会刷新已有冷却或超能能量。

## 已实现

- 猎人：神射手闪身、赌徒闪身、高跳/平衡方向的空中跳跃/三段跳、组合打击、电弧法杖超能。
- 术士：滑翔、治疗/强能裂痕、球状闪电、风暴之拳超能。
- 两职业超能持续 18 秒，接入现有超能减伤、速度与跳跃加成、身体电弧表现。
- 13 个独立可编辑动作，第一人称近战与释放动作接入，取消滑翔和落地时终止空中姿势。
- 技能页参考提供的截图安排超能菱形、四类技能槽、展开选择和说明，使用官方技能图标。
- Actium 男女模型 V3：前八边、后六边胸背甲；正面弹药从中间向两侧向下排列；缩短后供弹接口、加宽并连接弹带。
- Wise 袍子与 Daring 斗篷增加阻尼、约束和位移上限，降低风力及动作干涉；固定步长处理减少帧率差异。
- Pixel Composer 分别制作光核、能量环、冲击火花、上升流光四张动画图集；Snowstorm 定义接入光球、裂痕、球状闪电、超能与移动特效。光球使用独立核心和光晕。

## 原生工程

- 新动作：`art/guardian_animations/guardian_hunter_warlock_mc_rig.bbmodel`
- 法杖：`art/arc_staff/guardian_arc_staff.bbmodel`
- Actium：`art/actium_war_rig/cube_v3/male/`、`female/`
- Pixel Composer：`art/effects/pixel_composer/{light_core,energy_ring,impact_sparks,lift_wisp}.pxc`
- Snowstorm：`art/effects/snowstorm/*.particle.json`
- 图标来源：`docs/arc-class-icon-sources.json`

动作工程已在 Blockbench 识别全部 13 个动画，并检查法杖重击、裂痕与猎人翻滚中段。翻滚高度在原生工程中按实际模型包围盒修正。后续应以 bbmodel 为编辑源，通过 `guardian_blockbench.import_project` 导出；初始生成器不能覆盖后续编辑。

旧版 Actium 与本批修改前备份保留在 `art/new_armor/backups/before_actium_v3/`。已验收的 Brave、Techsec 与用户泰坦动作继续保留。

## 验证与剩余工作

完整 Gradle build、枪械数据一致性检查通过。离线检查覆盖护甲消费/保存/弹药/光球链路、30/60/144 FPS 布料稳定性、28 个特效定义、四个新图集、13 个动作的编辑器导出与 JAR 一致性，以及既有泰坦动作回归。

原生预览检查了 Actium 前后外形、法杖分色、新动作关键姿势；Snowstorm 原生页面载入了光球与光核图集。

星相和碎片只有明确标注未实装的区域，没有可生效选项。职业选择、完整角色装备/物品栏页面尚未按这批参考全面重做；技能页也尚未加入截图中的背景角色展示。新技能数值和动画为首版，需游戏内验收后继续调整。
