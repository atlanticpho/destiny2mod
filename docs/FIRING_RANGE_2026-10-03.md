# 独立靶场维度

> 当前实现已更新为 [v3 结构、材质和显示层纠错](FIRING_RANGE_RUNTIME_V3.md)。下文保留旧版历史，不再代表当前建筑尺寸或外观。

> 2026-10-03 修正：本页记录的建筑比例与 Minecraft 原版外观被用户否决。已直接提取本机当前《命运2》靶场源几何，见 [原场景审计](FIRING_RANGE_SOURCE_AUDIT_2026-10-03.md)。当前 JAR 仍是本页旧建筑，不能视作修正版。

## 入口与地图

- Minecraft 1.21.1 / NeoForge 21.1.233，维度 `destiny2mod:firing_range`。
- `/d2range enter`：首次生成建筑，保存原维度、位置和朝向后传送进入。
- `/d2range panel`：打开控制界面；也可空手右键场内控制终端、面板或生成基座。
- `/d2range leave`：返回原位置。入口返回信标也能执行返回。
- `/d2range reset` 重置计数；`/d2range clear` 直接清除目标。
- 首次生成后用世界 SavedData 标记，不在每次进入时重建，保留后续玩家建筑调整。
- 玩家在场时加载靶区区块；实体尚未读完时暂缓生成，防止同位重复。最后一名玩家离开后清理目标并释放区块。清场批次和显示牌代次均持久化，迟到的旧实体不能重新出现。
- 主体范围 X=-34..34、Z=-24..126；射击线 Z=12；目标距离为 10、25、50、75、100 格，每排 3 位，最多 15 个主体目标。
- 入口整备厅、悬挂总屏、六个个人屏、近距离侧台与副屏、检修走道、护栏、管线、嵌灯和露天长距离靶区。

## 新增方块

| ID | 名称 / 功能 |
|---|---|
| range_console | 靶场控制终端：打开实体选择与控制界面 |
| range_damage_panel | 伤害面板：打开统计界面；地图悬挂屏通过持久化 TextDisplay 展示实时数值 |
| range_spawn_pad | 目标生成基座，使用矮碰撞体 |
| range_rally | 弹药、手雷、近战、职业技能、超能补给，个人 3 秒冷却 |
| range_exit | 返回进入前的位置 |
| range_metal | 工业金属板 |
| range_metal_slab | 工业金属台阶 |
| range_metal_stairs | 工业金属楼梯 |
| range_light | 发光嵌板 |
| range_grate | 通风格栅 |
| range_hazard | 警戒面板 |

使用原版材质组合与原生方块模型，无新增位图素材依赖。方块加入创造模式功能方块页，支持 `/give destiny2mod:<ID>`。

## 运行时敌对实体目录

读取 ENTITY_TYPE 注册表，可召唤且属于 MONSTER 分类的类型自动入列；其他分类通过未加入世界的实例检查 Enemy 标记接口。不存在写死的可生成实体 ID 清单。界面支持名称与 `modid:entity` 搜索、翻页，服务端按真实目录验证请求。

选择实体后，单体生成或一次生成 5 个；依次寻找最近的空基座，并检查实体体积与地形碰撞。超大实体可能无可用位置，会给出提示。实体仅应用其标准 COMMAND 初始化逻辑，保留该 MOD 的默认变体，不额外伪造种族或武器。

AI 与攻击分开设置：关闭 AI 会关闭攻击；开启攻击会开启 AI。静止目标每 tick 回到基座。关闭攻击会清理目标锁定和目标发出的标准 Projectile，并在伤害入口阻止已标记目标伤害。自定义 Boss 若完全绕过标准 Mob AI 或伤害来源接口，需要专项适配，不能据此宣称所有第三方 MOD 已验证。

## 统计口径

只统计训练目标的服务端 LivingDamageEvent.Post 生命伤害，含过量伤害，归因于 DamageSource 中的 ServerPlayer。不把武器面板伤害当作实测值；不统计被取消的攻击。自定义护盾、腿甲等在 LivingEntity 生命伤害之前独立消耗的数值不计入。

首次命中开始计时，DPS 的最小分母为 1 秒。连续 5 秒无伤害后冻结时钟；新一轮对比应重置计数。界面与大屏每 10 tick 更新。团队总数包含所有玩家；六个个人屏显示伤害排名前六名。计数在服务器重启后清空，设置与建筑状态保留。

“受伤后恢复生命”在结算后恢复目标生命，不使用无敌状态，故仍能测到实际减伤后的伤害。自定义实体绕过标准生命结算的独立机制不在此保证内。

## 训练隔离

- 训练实体标记持久化；靶场内敌对实体及标准分类的召唤子体也视作训练目标。
- 标准 LivingEntity 死亡入口改为直接移除，跳过正常死亡、掉落、击杀奖励回调；清场直接 discard。
- LivingDropsEvent、LivingExperienceDropEvent 再次阻断训练目标掉落与经验。
- 标准 Entity.spawnAtLocation 也不允许训练目标直接掉落；靶场拒绝 ExperienceOrb 实体加入，覆盖标准 Boss 延迟经验路径。玩家手动丢物不受目标掉落钩子影响。
- PlayerAdvancements.award 在靶场维度内不写入任何 criterion，包括部分进度；ServerPlayer.awardStat 不增加统计。
- 由标准死亡事件驱动的击杀类 perk、光球、击杀计数也不会触发。这是当前严格隔离的明确限制。
- 地形不受爆炸与标准生物破坏影响；训练目标不允许跨维度。
- 玩家在靶场内致死时恢复生命并回入口，避免训练死亡掉落装备。
- 不更改服务器全局 gamerule。第三方 MOD 私有任务系统、直接写玩家数据或自定义掉落协议仍需逐 MOD 验证，通用接口无法承诺覆盖其任意代码。

## 参考与对应关系

建筑参考高塔新版工业靶场，非原地图资源导出或精确复刻。最新核实的相关官方补丁是 [Destiny 2 Update 9.7.0（2026-06-09）](https://www.bungie.net/7/en/News/Article/destiny_update_9_7_0)：最近空位生成、满员反馈、个人补给冷却、近距离测试副屏。原版的红/黄固定靶在此地图仅保留侧台装饰与扩展空间，不冒充已接入的独立精准伤害测试系统。

## 验证入口

```powershell
& .\scripts\build-windows.ps1 -Tasks @('runRangeGameTest','-PgameTests')
& .\scripts\build-windows.ps1 -Tasks @('runRangeClientSmoke','-PgameTests')
```

GameTest 使用测试专用 flat 预设加载附加维度，因为 Minecraft GameTestServer 自身不会合并数据包维度。此覆盖仅位于 gameTest 资源，不进入正式 JAR。客户端检查只使用 `build/range-client-smoke/saves/range-preview` 的独立测试存档。

## 本轮验证结果

- 服务端集成测试通过：目录发现、单体/批量生成、15 目标上限、AI/攻击状态、结算计数、生命恢复、掉落/直接掉落/经验球阻断、criterion 阻断、清场及旧存档实体晚加载隔离。
- 客户端实测通过：进入独立维度、注册表生成 5 个 Fallen、计数大屏、控制界面、真实 ServerPlayer 统计阻断、返回原维度和原位置；当前测试环境目录共 45 种。
- `build` 与资源一致性检查通过；正式 JAR 已核对包含靶场类和维度数据，不含测试类及 flat 测试预设。
- 实景截图：`build/range-client-smoke/screenshots/01-firing-platform.png`、`02-range-overview.png`、`03-range-controls.png`。
- 未逐个验证全部 45 种实体、外部敌人 MOD 的私有 AI/任务系统，也未进行多人联机或大规模压力测试。
