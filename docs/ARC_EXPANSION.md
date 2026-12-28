# 电弧泰坦扩展与动作修正

## 操作与选择

选择暂用下列指令，技能页和星相页等待用户参考。选项保存至玩家数据，切换保留当前冷却，施法过程中不能切换。

| 指令 | 选择 | 操作 |
|---|---|---|
| `/d2 skill grenade pulse_grenade` | 脉冲手雷 | Z 投掷，六次半球脉冲 |
| `/d2 skill grenade flashbang_grenade` | 闪光手雷 | Z 投掷，碰撞反弹，1.6 秒引信后爆炸致盲 |
| `/d2 skill grenade lightning_grenade` | 闪电手雷 | Z 投掷，附着碰撞表面，沿表面法线向外放电 |
| `/d2 skill melee seismic_strike` | 地震打击 | 奔跑蓄势后 C 肩撞；未蓄势时短按 C 基础拳 |
| `/d2 skill melee thunderclap` | 雷霆一击 | 地面长按 C 蓄力，松开释放；蓄满 2 秒自动释放，短按仍是基础拳 |

雷霆一击从按住 C 达到 0.3 秒开始蓄力，期间站定，离地取消。伤害随蓄力从 10 增至 32，范围从 3 增至 7 格，朝向锥体半角 45°。手雷冷却分别为 45、45、50 秒。以上是 Minecraft 样板数值，并非声称复刻当前命运2平衡数值。e

## 冷却与滑铲蓄势

普通地震打击命中冷却 30 秒，未命中保留返还，结算为 **10 秒**。不是取消返还。超能左键肩撞仍独立使用 200ms 间隔，不读取或修改 C 技能冷却；超能 C 肩撞为 15 秒。

进入滑铲前已蓄势就绪时，滑铲前 500ms（10 tick）保留就绪状态。有效窗口内 C 肩撞结束滑铲并转入肩撞；超过窗口清除蓄势。未蓄势进入滑铲不会凭空获得蓄势，头顶空间不足以站起时不会启动肩撞。

## 动作

修改前备份：`art/guardian_animations/backups/arc-expansion-20260911-095502/`。后续补充修改另有 `arc-expansion-20260911-101159/` 备份。

- 基础拳先分析 Mindbender `melee_stock` 的右手轨迹：下沉回收 → 向内、向前、向上击出并转动前臂 → 下落收回。以 Minecraft 肩肘重新制作，没有复制其绝对坐标或手部 1.5 倍缩放。命中点改为第 6 tick。
- 肩撞增加髋部和腿部随上身转动，右腿移至左腿右前方；超能快速肩撞同步此变化。
- 超能开启砸地与右键砸地加入髋部下沉、屈膝、前压和双拳触地。右键下落为 `fists_slam`，实际服务端触地后接 `fists_land`，结束恢复待机。
- `guardian_fists_mc_rig.bbmodel` 包含六段动作；`guardian_thunderclap_mc_rig.bbmodel` 包含蓄力与释放两段。均用独立骨组与辅助弯曲骨，不向人物世界根节点写入模型位移。

编辑后同步：

```powershell
python tools/guardian_blockbench.py import --arc --project art/guardian_animations/guardian_arc_mc_rig.bbmodel
python tools/guardian_blockbench.py import --combat --project art/guardian_animations/guardian_fists_mc_rig.bbmodel
python tools/guardian_blockbench.py import --thunderclap --project art/guardian_animations/guardian_thunderclap_mc_rig.bbmodel
```

`revise_arc_expansion_animations.py` 是本次一次性制作脚本，不应在用户编辑后重复生成；普通编辑用上述导入命令。旧 `build_fists_animations.py` 检测到现有工程时仅重新导出，避免覆盖个人动作。

## 特效、模型与官方图标

沿用 Pixel Composer 已导出的电弧图集，新增四个可编辑 Snowstorm 格式发射器：`flash_burst`、`lightning_cone`、`thunder_wave`、`super_body_pulse`。源文件位于 `art/effects/snowstorm/`，用 `python tools/build_snowstorm_effects.py` 同步。

超能身体每 1.2 秒产生一次球形电弧，单次扩张 0.45 秒，属于视觉效果；不增加被动伤害。雷霆一击特效随蓄力缩放，方向与命中锥体一致。新手雷 Cube 工程位于 `art/abilities/flashbang_grenade.bbmodel` 和 `lightning_grenade.bbmodel`。

八个技能图标换为 Bungie 官方 HUD 序列图标。原始文件在 `art/abilities/official_icons/`；下载地址、Manifest 定义编号、原图及运行时图的 SHA256 见 [图标来源记录](guardian-skill-icon-sources.json)。运行时仅做透明 PNG 转换和统一尺寸，没有重新绘制图形。

## 验证

构建、滑铲 500ms 边界、命中/未命中冷却、锥体方向与蓄力上限、Snowstorm 表达式和透明度、拳脚触地、Blockbench 与 JAR 动作一致性、图标来源和模型资源打包检查。游戏观感由用户自行验收。
