# 装备模组与 perk 交付记录 · 2026-12-20

[正式 JAR](../../build/libs/destiny2mod-1.0.0.jar) 共 3,696,586,548 字节。SHA-256 为 `d526676fe1d99769ec7abf24bed372316a9ea787b91bc85778e01dc13e719bdc`。基于上一版正式包增量构建，未安装到个人客户端。最终版已核实服务端与包内来源，未完成 Photon 画面复测。

## 已移除的内容

旧版 30 个护甲模组均能匹配原始物品哈希，保留。已删除护甲插槽的自编物料费、旧绕过入口及 5 个旧武器 wm_* 注册、配方、模型、贴图、语言键、图标映射、物品返还和存档别名。原版模组使用独立来源 ID，占一个通用槽。旧存档中已持有的自制物品可能消失，无迁移和退款。未编辑个人存档。自制机灵文字按钮页、武器工坊文字按钮页及旧跳转已撤下，原工坊页的催化剂和锻造台操作不再从该页面提供。

## 已接入范围

- 护甲共 102 项，含原有 30 项与新增 72 项。科技安保、已注册的传说和异域护甲可用。按部位和能量校验。护甲充能、虹吸、职业技能、近战及手雷支付、拾球与涌动共用服务端事件。快速启动使用 PvE 数值，未区分独立 PvP 模式。
- 武器共 56 个可选来源 ID。51 个原始清单武器池加上 2 个旧 ID 的同名版本交集。普通、专家和强化共用槽位。全自动改造复用射击请求和原有射速限制。爆炸光能支持收起时拾球，满层后不再以该 perk 为由消耗能量球。
- 机灵共 36 项。7 个机壳的原始四槽顺序由库存表 80DFC182 的 SingleInitialItemIndex 核对。开放经验、追踪、经济三槽。一般机壳没有这组插槽，服务端拒装，原配置保存在玩家身上并暂停加成。经验对应 MC 经验，微光只覆盖已接入的拾取和任务路径。探测只检查已加载容器、巡逻箱和矿物宝石掉落。护甲定向使用约二分之一概率的 MC 适配。
- 新增 167 个原始主图绑定和 72 个护甲紧凑图绑定，共 236 个不同 PNG，均核过打包字节。源包位于 [用户工作区交付](E:/destiny2mod-workspace/research/runs/equipment-icons-239-20261220/delivery.json)。护甲紧凑图沿用 tools/inspection_sockets.py 的原有主图容器字段 20、列表 1、纹理 0。武器和机灵共用原版模组页网格、提示卡和选中动画。机灵独立页面坐标、专属角标动态绑定未核实。没有补绘图标。
- 在模组自定义页选择护甲或武器。武器详情的模组槽也可以进入。角色页右键有插槽的机壳进入机灵模组，左键保留机灵预览。超出原版 6×4 区域的选项在网格内滚动，点空槽移除。

## 验证范围和缺口

[服务端日志](file:///E:/destiny2mod-workspace/validation/runs/equipment-perk-20261220/originalserver.log) 显示 87 项必需测试通过。包含 102 个护甲定义的插槽和能量计费测试，以及武器替换、重放、阶级、NBT、虹吸、充能、涌动、手雷快速启动、机灵拒装、经验、微光、定向抽样和爆炸光能上限。覆盖的测试用例数与独立模组数不同。最终包核实 1642 个文件的摘要，另查旧物品残留、缺漏、图标像素文件和测试类误入包。未对全包逐项实机验收。

早期 Photon 回归画面发生在撤销自制页之前，不能代表当前版本。带原图复测期间系统可用提交量降至 1.54 GB，保护程序停止了本轮隐藏测试客户端。按用户选择先交付，三个页面的画面、交互、滚动和实际切换待复测。没有使用 Computer Use 或控制系统指针。

[逐项表](equipment-audit-20261220.csv) 覆盖本批所查候选。尚未接入的 48 个护甲、20 个武器、3 个机灵条目及一个机灵活动空槽均有原件，仍缺玩法、触发证据或可靠数值。部分候选属于赛季或活动条件，不能视为常驻可用。[发送到导出对话的原始请求](equipment-missing-20261220.csv) 记录当时缺图的范围。

[武器属性静态核对](equipment-weapon-curves-20261220.csv) 含 1,194 个武器与可选模组组合，537 条在 source_perk_stats 中全部找到动态曲线，203 条只找到部分，282 条在该字段没有对应动态曲线，172 条使用事件或倍率。未计入单独的装填计算、其他表达式及外部属性读取路径。命中曲线不保证最终数值发生改变。未将所有属性效果列为完成。

## 依据

物品名和插槽取自项目中的 [Bungie 清单](https://www.bungie.net/Platform/Destiny2/Manifest/) 版本 245114.26.10.13.2000-1-bnet.66137，交付图层来源版本 245298。以下链接用于触发条件、数值或适配选择的交叉核对，社区测量未当作原版程序执行证据。

[火力](https://www.light.gg/db/items/965934024/firepower/)、[时间延长](https://www.light.gg/db/items/1755737153/time-dilation/)、[装填器](https://www.light.gg/db/items/1079896271/solar-loader/)、[灵巧](https://www.light.gg/db/items/531665167/solar-dexterity/)、[瞄准](https://www.light.gg/db/items/331268185/solar-targeting/)、[抗抖动](https://www.light.gg/db/items/1019574576/unflinching-solar-aim/)、[武器防抖](https://www.light.gg/db/items/3159358855/anti-flinch/)、[快速切换](https://www.light.gg/db/items/1334978104/quick-access-sling/)、[收割者](https://www.light.gg/db/items/40751621/reaper/)、[泉源](https://www.light.gg/db/items/1130820873/super-font/)、[枪套](https://www.light.gg/db/items/3675553168/solar-holster/)、[弹药生成](https://www.light.gg/db/items/450381139/arc-ammo-generation/)、[恢复能量球](https://www.light.gg/db/items/3791691774/orbs-of-restoration)、[强力吸引](https://www.light.gg/db/items/11126525/powerful-attraction/)、[虹吸](https://www.light.gg/db/items/3832366019/harmonic-siphon/)、[涌动](https://www.light.gg/db/items/2319885414/solar-weapon-surge/)、[徒手握把](https://www.light.gg/db/items/736000386/freehand-grip/)、[护甲定向](https://www.bungie.net/7/en/News/Article/destiny_update_9_7_0)、[手雷快速启动](https://www.light.gg/db/items/4182064480/grenade-kickstart/)、[近战快速启动](https://www.light.gg/db/items/1763780622/melee-kickstart/)、[职业快速启动](https://www.light.gg/db/items/3160387771/utility-kickstart/)、[全自动改造](https://www.light.gg/db/items/3564974257/full-auto-retrofit/)。
