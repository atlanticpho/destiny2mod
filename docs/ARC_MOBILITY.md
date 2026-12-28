# 电弧泰坦：弹道猛击与推进器

## 选择与操作

```text
/d2 skill melee ballistic_slam
/d2 skill class thruster
```

弹道猛击：奔跑蓄势后腾空，按 C 朝准星的水平方向向下俯冲。蓄势就绪时短按 C 也触发；未就绪时短按 C 保留基础拳。地面不能使用弹道猛击。起跳前已经蓄势时，腾空后有1.5秒蓄势保留窗口，持续空中奔跑也可维持蓄势。

推进器：在地面按 V，按住 WASD 决定闪避方向，可斜向闪避；没有方向输入时向后闪避。始终保留当前视角，第一人称有短暂倾斜和收枪动作。地形仍阻挡移动，不能穿墙。释放前贴墙且无移动空间时不消耗冷却。

其他选择仍可使用：

```text
/d2 skill melee seismic_strike
/d2 skill melee thunderclap
/d2 skill class towering_barricade
/d2 skill class rally_barricade
```

切换技能保留当前冷却，动作期间不能切换。推进器和两种屏障共用职业技能槽；选项随玩家保存，死亡后保留。技能与星相页面仍等待用户参考。

## Minecraft 参数

- 弹道猛击：3 tick准备、最长40 tick俯冲、10 tick触地收势；水平推进最多8格。实际俯冲后触地才产生爆发，未俯冲就落地或超时不会凭空爆炸。范围4格，24伤害，检查敌我、PVP和遮挡；不额外致盲。每个成功受伤目标提供60 tick超能能量，单次最多180 tick，击杀充能仍沿用原机制。冷却30秒。
- 推进器：8 tick（0.4秒），速度逐渐衰减，主动推进约3格；冷却20秒。仅地面起手，不提供免伤。服务器验证方向输入并归一化，斜向不会更快。
- 两者均与超能、其他施法和滑铲互斥；死亡、异常移动状态、退出或换维度时结束。弹道猛击进行中免除该次俯冲的摔落伤害。

这些是 Minecraft 样板数值。本批包含移动、命中伤害、命中回超能、动作和特效；星相及闪电充能关联机制留待后续技能体系。

机制参考：[Bungie 电弧3.0介绍](https://www.bungie.net/7/en/News/article/51678)。图标采用官方 HUD 图标，原图、下载地址与校验见 [官方图标记录](guardian-skill-icon-sources.json)。

## 可编辑动画与特效

`art/guardian_animations/guardian_arc_mobility_mc_rig.bbmodel` 包含六段动画：`ballistic_slam`、`ballistic_land`、`thruster_forward`、`thruster_back`、`thruster_left`、`thruster_right`。俯冲与收势从用户修改的浩劫之拳工程派生，原有工程未覆盖。

```powershell
python tools/guardian_blockbench.py import --mobility --project art/guardian_animations/guardian_arc_mobility_mc_rig.bbmodel
python tools/build_snowstorm_effects.py
```

新 Snowstorm 原生格式工程：`art/effects/snowstorm/ballistic_impact.particle.json` 和 `thruster_trail.particle.json`。沿用已有 Pixel Composer 电弧图集。世界粒子保留深度测试，人物护甲电弧跟随动作。

本轮第一人称基础拳只在肩部镜头坐标 X 上增加0.3，保留右臂向左出拳。第三人称基础拳未改动。

离线检查包含构建、方向边界、斜向速度、闪避时长与位移、腾空蓄势窗口、编辑器/JAR动作一致性及资源打包。未启动游戏，动作和手感由用户验收。

## 奔跑蓄势修正（2026-09-11）

保持1.5秒蓄势时间。蓄势根据服务端奔跑状态及实际水平位移累计；连续位置包间隔最多容忍6 tick，间隔期间只保留进度，下一次移动确认后才补计时间。静止不能充能，停止移动超过窗口、退出奔跑或进入技能动作时清除进度。位移异常阈值按间隔计算，避免把合并的位置更新误判为瞬移。

近战图标下新增蓄势进度。弹道猛击在地面满蓄势显示“跳跃后按 C”，空中有效窗口显示“按 C”；地震打击满蓄势直接显示“按 C”。长按 C 的请求不再被客户端可能滞后的就绪数据拦截，服务端仍检查蓄势、冷却和状态。地面长按弹道猛击会提示起跳条件。

本批按用户选择完善现有技能，不新增手雷。保持已验收动画和持枪位置。离线验证包含慢速奔跑、批量位置更新、静止不蓄势、同步包往返和现有动画打包；游戏内表现由用户验收。多人客户端和服务端需同时更新本次 JAR（蓄势同步包新增进度字段）。
