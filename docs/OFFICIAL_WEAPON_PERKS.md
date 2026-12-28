# 官方武器 perk 核对与占位清理

2026-09-10。来源为 Bungie 官方 Manifest 中的 DestinyInventoryItemDefinition 与 DestinyPlugSetDefinition；版本 `244213.26.06.29.2000-1-bnet.65864`。

官方入口：https://www.bungie.net/Platform/Destiny2/Manifest/

## 本次清理

删除 `resurrection_ritual`（苏生仪式）和 `nanotech`（纳米科技）的注册定义，并清空图标缺失清单。两项均未被当前两个武器池引用，因此没有一对一替换，也不会改变这两个池的新掉落结果。通用治疗/换弹效果处理器不等同于这两个占位定义，仍保留供其他合法 perk 使用。

## 甜蜜生意 / Sweet Business

当前项目采用 inventoryHash `1345867570`。官方固定配置：

| 槽位 | 官方 perk | Hash |
| --- | --- | --- |
| 固有特性 | Payday | 3755070117 |
| 枪管 | Polygonal Rifling | 1392496348 |
| 弹药 | Armor-Piercing Rounds | 1968497646 |
| 异域特性 | Business Time | 1853177948 |
| 枪托 | Composite Stock | 3465198467 |

这不是从通用传说枪池随机选择 Outlaw、Rampage 等特性的武器。

## 魑魅野心 / Mindbender's Ambition

项目采用普通版 `1586231351`、Adept 版 `2074041946`。以下是这两个具体发行版本的官方池，不能与更早发行版本混用：

| 槽位 | 官方配置 |
| --- | --- |
| 框架 | Aggressive Frame（3983457027） |
| 枪管 | Rifled Barrel、Smoothbore、Smallbore、Barrel Shroud、Corkscrew Rifling、Full Choke |
| 弹匣 | Assault Mag、Appended Mag、Tactical Mag、Extended Mag、Steady Rounds、Accurized Rounds、Light Mag、Flared Magwell |
| 特性一 | Slideways、Snapshot Sights、Threat Detector、Pugilist、Perfect Float、Surplus |
| 特性二 | Steady Hands、Swashbuckler、One-Two Punch、Fragile Focus、Incandescent、Vorpal Weapon |
| 起源特性 | Stunning Recovery（1281216113）、Vanguard's Vindication（744217850） |

枪管、弹匣的官方 plug set 中存在同名不同 hash 的条目，上表按名称去重；原始 hash 与描述完整保存在 [official-weapon-perk-audit.json](official-weapon-perk-audit.json)。

## 与现有实现的差距

本次删除两个无引用占位并完成官方核对，没有将尚未实现的官方效果直接注册成可用 perk：

- 魑魅野心现有池的 Precision Frame、起源 Gun and Run，以及通用特性组合与上述版本不符。
- 甜蜜生意的 Payday / Business Time 已存在，但其池中仍混有通用传说枪的候选；固定枪管、弹药与枪托还需按槽位结构接入。
- 下一轮完整换池需同步实现实际效果、图标、槽位规则及旧装备数据迁移，不能只换名称后继续沿用旧效果。

本文件中的官方核对结果不表示全部 perk 机制已经完成。
