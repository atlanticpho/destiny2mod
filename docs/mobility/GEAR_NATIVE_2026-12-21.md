# 装备效果接入与原件缺口

2026-12-21 · Minecraft 1.21.1 · NeoForge 21.1.233 · Photon v1.3a

## 本版范围

12 个机灵探测模组已执行服务端查询。客户端没有世界探测标记。邪剑守则、粘附弹药、心灵操纵者的野心的攻击型框架与两个起源已接入现有战斗逻辑。费克鲁的朋友们仍只有服务端单位和伤害。没有添加替代模型、动画、粒子或自绘 HUD。

## 机灵探测

本地插槽 2 按已装备机灵选择，按 1 米对应 1 格计算球形距离。每 5 刻在已加载区块查询一次，切换插槽时更新。权限或目标改变后，常规刷新最多相隔 5 刻。

| 类型 | 名称与半径 | 每次保留 |
|---|---|---|
| 宝箱 | 战利品搜寻者 20、战利品追寻者 30、缓存宝箱寻找者 40、宝藏猎人 50、专家追踪者 75 | 最近 3 个 |
| 资源 | 不稳定资源探测器 20、临时资源探测器 30、稳定资源探测器 40、强化资源探测器 50、完美资源探测器 75 | 最近 3 个 |
| 综合 | 综合探测器 40、混合探测器 50 | 两类各 2 个 |

- 新区块生成时记录矿石位置，开采和放置时移除记录。只合并六面相邻的同类露天矿块。旧区块缺失来源记录时跳过自然矿石。地图所有者可登记采集点和玩家可领取条件。
- 容器只读取尚未生成战利品的表引用，合并双箱，另接现有巡逻奖励及登记点。使用世界边界、原版交互权限和登记方条件，没有新增敌人或地图事件。
- 目标保存在服务器玩家实例上。原版标记、距离控件和显隐规则缺失，因此未发送显示数据，旧坐标提示已去掉。

## 战斗逻辑

### 邪剑守则

[普通](https://www.light.gg/db/items/31345821/sword-logic/)和[强化](https://www.light.gg/db/items/639190697/sword-logic/)共用最高档计时。按敌人等级 MINOR、MAJOR、ULTRA、BOSS 依次增伤 15%、25%、35%、50%，普通时长依次为 110、150、210、310 刻，强化各加 20 刻。低档击杀刷新当前高档。武器实例记录持有者，盟友、训练靶及同一发的重复死亡回调不叠加。普通玩家和开启超能的玩家分别按二档和三档处理，对玩家增伤统一封顶 15% 属于 MC 适配。

### 粘附弹药

[普通](https://www.light.gg/db/items/3252937884/adhesive-ordnance/)和[强化](https://www.light.gg/db/items/122204356/adhesive-ordnance/)使用现有拾弹与开火入口。拾弹武装下一发，同发多弹体共用一次附着。方块保留命中点，实体记录相对位置，16 刻后结算动能范围伤害，半径 6 格，边缘为中心一半。目标已移除或跨世界时使用原命中点，不加载缺失区块。普通和强化沿用工程伤害换算输入 95 和 110，对玩家系数 0.5，均为 MC 取值。与问题解决者共用[疲惫](https://www.destiny.wiki/wiki/Exhaust)，目标造成的伤害在 100 刻内降低 10%。

### 心灵操纵者的野心

普通版 951529995，清单 a62a569d4434d64b 的属性 4284893193 为 55 RPM，服务端和客户端基础值均从 75 改为 55。[上一版插槽表](EQUIPMENT_LOGIC_2026-12-21.md)沿用，未重掷旧物品。随机发放仍选普通起源，强化版在已装上对应哈希时生效。

| 效果 | 可核实部分 | MC 处理和未决项 |
|---|---|---|
| [攻击型框架](https://www.bungie.net/7/en/News/article/destiny2_update_630) | 击杀后提高射速 | 100 刻内射击间隔乘 0.8，未证实原版倍率与时长 |
| [问题解决者](https://www.light.gg/db/items/3454102905/problem-solver/) | 持续直击，间隔最多 5 秒，施加疲惫并提升操控、装填 10 秒 | 同一 ULTRA 或 BOSS 连续命中 3 发，同发霰弹只计一次。两项各加 50，社区也标有疑问。缺少原生曲线时改用装填时间乘 0.75、举枪和瞄准时间乘 0.8。强化持续 12 秒。尚无勇士实体入口 |
| [先锋决心](https://www.light.gg/db/items/3846229553/vanguard-determination/) | 使用职业技能后 20 秒内武器击杀，减伤 2%、4%、6%，共享三层，持续 10 秒 | 强化 12 秒为适配值 |

## 待导出与待核实

[10 项待导出清单](gear-missing-native-20261221.csv)按优先级列出 5 项迷你变异体、2 项模组数值和 3 项机灵标记。以下索引只能用来找原件，尚不能证明触发路径。

- 费克鲁的朋友们 2483028035，245298 包物品 80DE5700，PerkIndex 1785，无直连实体。按 rl_mini_screebs_submunition_spawner 找到候选 80C3B21B，经 80C3B22D、80C3B22C 指向生成器链。另有 80C3B28D 和 80C3B33D 上的四条粒子记录。[74 条候选引用](mini-screeb-refs-20261221.csv)保留源标签、行号与偏移。需先证明模组与生成器的关联，再核验网格、骨骼、动作选择、事件和粒子。现有服务端召唤数、移动及接触判定仍是适配。
- [满溢枪套](https://www.light.gg/db/items/2483028033/overflowing-holster/)确认收枪后自动装填并能超过弹匣容量。80DE56FE 的 PerkIndex 为 1783。首跳时间、周期、转入量和上限未查实，保留每 50 刻尝试转入全部有限备弹的旧值。
- [碎裂箭杆官方说明](https://static01.bungie.net/7/en/News/Article/twid_1_15_2026)确认短距离后分裂。[社区记录](https://boosting-ground.com/Destiny2/guides/event-guides/renegades-arms-week)支持共三支，[演示](https://www.youtube.com/watch?v=AVt-aAHa32U)支持多次命中。保留主箭及 3 格后左右各偏转 0.085 弧度、各半伤的 MC 参数。80DE56FB 的 PerkIndex 为 1780，[82 条候选引用](shattershafts-refs-20261221.csv)包括 80C3DA56 的两个入口 80C3DBE6 和 80C3DC01，未取得实际选择条件和参数。

## 验证与交付

- [服务端日志](E:/destiny2mod-workspace/validation/runs/gear-native-20261221/server2.log)中 94 项必测全部通过。包括矿石来源、未开箱、四档与强化、单发去重、职业技能窗口和粘附延迟。
- [Photon 报告](E:/destiny2mod-workspace/validation/runs/gear-native-20261221/photon/report.json)记录 325 帧，隐藏、无焦点，未用 Computer Use。测试通过游戏内接口设置物品、调用事件和碰撞，检查服务端状态、武器同步与渲染。[心灵操纵者的野心](E:/destiny2mod-workspace/validation/runs/gear-native-20261221/photon/screenshots/mindbender.png)和[粘附弹药测试](E:/destiny2mod-workspace/validation/runs/gear-native-20261221/photon/screenshots/adhesive.png)两张截图可见持枪模型，第二张的悬空僵尸为测试中移动的无重力目标。没有覆盖自然掉落到玩家操作的完整流程，未验收缺失的 HUD 与迷你变异体画面。
- 使用上述测试的正式类和两份武器资源增量更新 [JAR](E:/destiny2mod-template-1.21.10/build/libs/destiny2mod-1.0.0.jar)。[逐条核对记录](E:/destiny2mod-workspace/validation/runs/gear-native-20261221/verified.json)包含 24 项变更。52,700 个归档条目全量解压 CRC 通过，未包含本轮测试类。Photon 运行的是打包前同一批编译输出。未替换私人客户端。
- 大小 3,697,207,892 字节。SHA-256 为 ce45fb6e44ab1869499b7fd18df48b592a031d0dfce1ee6b478e6eb137e34a78。
