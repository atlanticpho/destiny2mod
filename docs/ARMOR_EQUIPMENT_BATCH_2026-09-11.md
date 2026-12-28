# 护甲装备与布料修订交付

适用 Minecraft NeoForge **1.21.1**。最终构建位于 `build/libs/destiny2mod-1.0.0.jar`。本批只做构建、资源和逻辑检查，不启动 Minecraft；实机视觉、手感及多人联机由用户验收。

## 装备与模型

Brave Titan 现在有五件独立普通装备，可合成、掉落、用指令领取和装备。旧 Techsec 上使用 Brave 外观的物品仍保留原来的 Techsec 属性，不会自动变成新装备。

| 模型 | 最新目录 | 每个性别的 Cube 数 | 部件 |
|---|---|---:|---|
| Wise Warlock | `art/wise_warlock/cube_v2/{male,female}` | 295 | 头盔、胸袍、护手、腿甲、臂环 |
| Daring Hunter | `art/daring_hunter/cube_v2/{male,female}` | 288 | 头盔、胸甲、护手、腿甲、兜帽斗篷 |
| Actium War Rig | `art/actium_war_rig/cube_v2/{male,female}` | 245 | 异域胸甲 |

每个目录包含整套 `.bbmodel`、Bedrock `.geo.json`、PNG 贴图与预览；`parts` 中为独立装备的 `.bbmodel`。所有最终工程均为 Cube，未使用原始 OBJ 网格充当最终几何。OBJ 仅在 Blockbench 参考工程中观察。

本次修改前模型和脚本另存于 `art/new_armor/backups/before_cloth_v2`，原 `cube_v1` 也保留。已验收 Brave V8、Techsec final 的文件哈希未变。

### 造型修订

- Wise 的腰部过渡与袍摆重叠连接，袍摆前、侧、后围成连续外轮廓。下摆由 12 列、5 层 Cube 面片构成，共用 72 个物理节点。
- Daring 增加头罩下缘至领口的柔性连接，头部转动时连接处混合跟随头和躯干。斗篷纵向 8 层、横向 6 片，共用 63 个节点，保留背部三角披肩、蛇纹和青色纵纹。
- Actium 完全重建：胸背多边形包边、双斜向绿壳黄铜弹药排、侧面弹药架、肩带、背部三角支撑框、弧形供弹带以及不对称腰部弹匣袋。
- 新三套女性版分别调整胸部前凸、下缘收拢、腰宽、胯部外扩和肩部轮廓；保持原玩家骨架、原手臂长度。Actium 原始资源只提供一份胸甲，女性版是据其结构制作的适配外形。

### 游戏内布料

`ClothSimulation` 为共享节点的 Verlet/距离约束布料：60 Hz 固定步长、重力、惯性、阻尼、邻接与斜向约束。节点锚定到实际渲染姿态，包含 PlayerAnimator 的根节点转动和身体弯曲；骨骼之间用旋转插值处理快速转身。

碰撞使用实际大腿、小腿和躯干姿态的胶囊近似，落地时限制低于脚下平面的节点。模型面片按共同节点权重变形，接缝不会因为每块独立摆动而拉开。重绘和阴影等同一时间的重复渲染不重复积分。传送、长期离屏和资源重载会重置物理状态。48 格以外及背包人物预览使用静态模型。

这是有惯性与身体避让的轻量布料，尚非逐三角形自碰撞或任意地形堆叠模拟。极端翻滚、第三方动作、不同光影组合仍需实机观察；Blockbench 默认预览不会执行游戏端物理。

## 领取与切换

```mcfunction
/d2 armor give brave_titan
/d2 armor give wise_warlock
/d2 armor give daring_hunter
/d2 armor give actium_war_rig
/d2 armor give wise_warlock 5
/d2 armor appearance wise_warlock female
/d2 armor appearance daring_hunter female
/d2 armor appearance actium_war_rig female
```

`give` 可指定 Tier 1–5；Actium 固定 Tier 5。需要管理权限。外观命令影响已装备及主手的对应职业护甲，`male` 切回男性版。

职业限制照常生效：泰坦穿 Brave/Actium，术士穿 Wise，猎人穿 Daring。需先卸下当前护甲，再用 `/d2 class titan|warlock|hunter` 切换。护手和职业物品使用 Curios 对应槽。

三套普通装备共 15 个配方。普通敌人有 5% 护甲掉落机会，常规敌人 Tier 1–2，高生命敌人 Tier 1–3；既有 Boss 来源掉落 Tier 4–5，泰坦有机会获得 Actium。

## Tooltip、Tier 和消费交互

护甲沿用枪械的标题、稀有度配色、星级和大师杰作边框风格，显示职业/槽位、光等、Tier、六维基础及生效值、大师杰作、模组、调谐与特性。Brave/Wise/Daring 为普通；Actium 为异域。护甲异域限制与异域武器限制分别计算。

按 **H** 打开护甲总览，选择装备进入“养成”，或选择主手护甲。费用和前后属性先预览，点击“支付并应用”才消费。服务端校验装备身份、版本、余额、材料、位置及前置条件，防止重复请求反复扣费或跨物品应用。

| 操作 | 消费 / 条件 |
|---|---|
| 大师杰作升至第 n 级（1–5） | 500n 微光、n 核心；第 3–5 级另需 1 棱镜；第 5 级另需 1 合金；锻造台 4 格内 |
| 安装或替换六维 +10 模组 | 500 微光、1 核心；单槽，不叠加旧模组 |
| 调谐 +5 / −5 | Tier 5、大师杰作 5；1000 微光、1 棱镜；目标属性由装备固定，转出属性自选且必须足够 |
| 均衡：最低三项各 +1 | 同上；1000 微光、1 棱镜 |
| 拆模组 / 取消调谐 | 免费，不返还此前材料；无变化不会收费 |

Tier 是掉落质量，不通过普通升级改变。Tier 1–5 的基础总点数范围为 52–57、58–63、64–69、70–75、75；大师杰作和模组不改写基础点数。`/d2 workshop kit` 可领取现有工作台测试物资和微光。

## 六维效果（本模组平衡值）

| 属性 | 0–100 | 100–200 |
|---|---|---|
| 武器 | 装填及开镜时间最多缩短 30% | 枪械伤害最多 +15% |
| 手雷 | 冷却恢复速率最多提高至 2 倍 | 手雷伤害最多 +65% |
| 近战 | 冷却恢复速率最多提高至 2 倍 | 近战伤害最多 +30% |
| 职业 | 冷却恢复速率最多提高至 2 倍 | 成功释放职业技能获得最多 4 点吸收盾，持续 5 秒 |
| 超能 | 外部超能能量获取最多 +50% | 超能伤害最多 +45% |
| 生命 | 拾取光球最多恢复 10 点生命 | 护盾恢复等待最多缩短 25%，恢复速率最多提高至 2 倍 |

数值有边界；超过 200 不继续放大。自然超能计时没有套用额外的外部能量获取倍率。这些是 Minecraft 内的实现参数，不是声称 Bungie 使用相同公式。

## 光球和套装

光球是独立实体，不是经验球。技能击杀、5 秒内枪械双杀可生成，生成有 1 秒间隔。普通光球基础恢复 4% 超能，超能产生的光球恢复 7%；每次超能最多产生 7 个。存在 30 秒，生成后 0.5 秒可拾取。

同队玩家各自拾取一次，分别记录与隐藏；别人拾取不会让本人的机会消失。普通光球允许生成者拾取，超能光球不允许生成者拾取。处于超能期间、旁观模式和未选职业者不可拾取。满超能且不需要生命恢复时保留光球。拾取记录存入实体存档，重新追踪不会重复领取。

Techsec 的官方套装特性已核对：2 件 **Wrecker**；4 件 **Concussive Rounds**，两档累计生效。当前映射为动能对屏障造物/生物吸收盾伤害增加 50%；动能击破吸收盾或击杀高生命敌人时产生 4 格致盲冲击。车辆与冰晶等尚未有完整实体系统，因此没有冒充已实现全部原版目标类型。

Brave/Wise/Daring 普通入门套装不附加杜撰的 2/4 件特性。旧套装的 2/4 件累计计算也已修正。

## Actium 异域胸甲

接入官方 **Auto-Loading Link** 定义所述的自动补弹、击杀后的枪械收益和空中精度。当前游戏平衡：每 1.5 秒从对应备弹取出最多 10% 弹匣容量，不能超出弹匣或无中生有；装填期间不抢占手动装填。适用武器击杀后 6 秒内伤害 +10%、后坐力及散布减少 20%，并补给少量对应弹药；空中散布另减少 15%。

适用枪械由 `data/destiny2mod/tags/item/actium_weapons.json` 管理，目前包括 Sweet Business，排除 Mindbender。新增自动步枪/机枪时再扩展标签，不把所有内部 rifle 类武器一概当作自动步枪。

图标均取自官方 Bungie Manifest。物品哈希、名称及图标 URL 见 `docs/armor-icon-sources.json`；Techsec 套装与 sandbox perk 哈希见 `docs/armor-set-sources.json`。

## 检查与工程入口

- Gradle `build`、`verifyGunDataParity`。
- `ArmorSystemsChecks`：1800 组护甲随机生成/存档/成长，调谐前置与锁定、消费规则、弹药守恒、属性边界、多人拾取资格、套装累计、请求编解码。
- `ClothChecks`：四组真实布料网格，6000 帧移动/转向/翻滚输入、锚点连续、重复渲染、胶囊碰撞、传送重置。
- `SnowstormChecks`：17 个原生粒子定义、球壳几何、透明度、UV、表达式。
- 资源检查：22 个新部件、纹理路径、有限顶点/权重、Cube 类型、已验收模型哈希。

以上为离线逻辑与资源检查，不等于 Actium 已完成实机联机验收。

模型制作：`art/new_armor/tools/design_v2.py`、`build_v2.py`（通过 Blockbench MCP）、`package_v2.py`。运行时布料：`client/render/armor/ClothSimulation.java`、`ArmorClothRenderer.java`、`ArmorArtAssets.java`。消费规则：`armor/ArmorGrowth.java` 和 `ArmorWorkshop.java`。
