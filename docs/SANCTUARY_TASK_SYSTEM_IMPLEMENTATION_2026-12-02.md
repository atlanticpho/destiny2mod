# 圣城 NPC 任务系统接入记录 · 2026-12-02

> 验收状态修正（2026-12-02）：用户明确指出当前自绘 HUD、图标布局、全屏页面和模型预览不符合原版 NPC 交互。此前功能测试通过不代表原版视觉或交互验收通过。本版尚未实现原版场景摄像机调度、NPC 交互表演与 CUI 状态联动。原版追踪记录位于 `E:/destiny2mod-workspace/research/runs/sanctuary-native-interaction-20261202/findings.json`；当前已定位 CUI 候选入口和高塔表演脚本声明，具体镜头绑定与可重放调度尚未恢复。

## 原版来源与界面依据

本次界面以 Bungie 于 **2021-01-14** 发布的经典商人声望/悬赏界面为视觉依据，承接用户确认的七 NPC 任务设计。它不是对 2026 年当前全部商人玩法的逐项复制。

- [官方文章：This Week At Bungie – 1/14/2021](https://www.bungie.net/7/en/News/article/50006)
- [官方沙克斯商人界面截图](https://www.bungie.net/pubassets/pkgs/148/148338/Reputation_Rewards_Initial_EN.jpg)
- 本地原图：`E:\destiny2mod-workspace\research\runs\sanctuary-vendor-assets-20261202\official_vendor_layout_20210114.jpg`

截图可直接观察到：左侧 NPC 人物，左下角色身份、姓名和说明；右上阵营/等级标志、声望进度及光球库存；右侧按声望奖励、悬赏、精选护甲分组的方形卡片；细分隔线、半透明背景、翻页箭头及页码点。该截图没有显示悬停详情面板，因此不能单凭它证明原版悬停布局。

本次下载的 **当前官方 Manifest** 版本为 `245114.26.10.13.2000-1-bnet.66137`，取回日期为 2026-12-02。它用于核对商人定义与素材绑定，不代表 2021 年截图对应的数据版本，也不证明某个历史悬赏目前仍在销售。Bungie 的 [Year 8 废弃物品说明](https://help.bungie.net/hc/en-us/articles/37986515799188-Items-Being-Deprecated-at-the-Start-of-Year-8) 已列出枪匠悬赏；[9.7.0 更新说明](https://www.bungie.net/7/en/News/Article/destiny_update_9_7_0) 又记录了部分声望轨道的恢复及铁旗活动卡处理。MOD 的经典悬赏、周常与周期长度依用户设计实现。

Manifest 的字段含义参照 [Bungie 官方 DestinyVendorDefinition 文档](https://bungie-net.github.io/multi/schema_Destiny-Definitions-DestinyVendorDefinition.html)。本次**没有提取或解码原版专有 UI 控件实现、原生过渡动画、界面状态机或 UI 着色器逻辑**；已经取得的是公开元数据、Bungie 原版图像，以及官方截图中的可观察布局。

## 2026-12-12 任务与奖励图标

- 任务卡、详情水印和任务日志按任务所属商人读取同一份 `vendor_ui.json` 的 `bounty`。日常、周常共用。萨瓦拉、沙克斯、班西、浪客使用获准的当前额外悬赏图标，霍桑使用当前公会任务图标。萨拉丁没有经核实的当前悬赏图标。艾寇拉只提供学习。
- 固定物品明细使用注册物品自身的 GUI 渲染。礼盒 N07 仅供明确的组合奖励使用。待领光球有多个时也不切换为礼盒。
- 当前萨拉丁的商品记录未绑定旧铁旗光球 3806471180。未使用武器专用光球表示通用传奇护甲。

### 2026-12-15 随机奖励和直接领取

- 服务端向商人页同步待领数量，不发送光球内容、下次升级的装备或随机护甲里程碑的具体物品。固定材料里程碑仍可查看。任务页和日志在领取前只显示随机护甲的类别、数量和阶级。部分领取后只列出仍未发放的奖励。
- 点击声望头部光球，每次免费领取当前商人的一枚，停留在原页。没有可点击光球的页面提供直接领取按钮。背包已满时保留原光球。服务端核验交互对象和距离。
- 本轮指定聚焦测试费用为当前商人的 1 枚未领取光球和 1,000 微光。直接领取和指定聚焦共享同一份余额。任一项不足时均不扣款。已支付的聚焦装备满包时保存，补领不再次收费。单独的随机解码沿用 500 微光。
- 7、13、16 阶的额外奖励独立保存，通过“领取额外奖励”逐份领取，不能用于聚焦。读取旧版混合队列时将强化材料和额外的四阶护甲分离，保留原物品和属性。
- 接取任务时保存职业和随机种子，任务完成或声望升级时由服务端确定装备并保存。班西升级武器从加载时按商人任务配置整理的去重武器池抽取，再生成属性。固定周常物品与随机升级奖励分开处理。
- 满包、部分领取、读档和声望重置均保留尚未发出的原始物品。旧存档的待领队列继续使用，已废弃的展示记录不参与发放。

## 2026-12-02 素材归档

下表保留当日的来源记录，当前客户端使用上节的绑定。

全部图片位于 `src/main/resources/assets/destiny2mod/textures/gui/sprites/sanctuary/`，共 **23 枚、341,410 字节**。表中名称加上 `destiny2mod:sanctuary/` 即 GUI atlas sprite key。所有实际图像 URL、原始/转换 SHA-256、定义 hash 与截图裁切坐标集中记录于 [素材来源 JSON](SANCTUARY_NATIVE_UI_ASSET_SOURCES_2026-12-02.json)。

| Sprite 名称 | 原版来源 | 证据范围 |
| --- | --- | --- |
| `vendor_zavala` | 当前 DestinyVendorDefinition `69482069` 的 `smallTransparentIcon` | 商人符号 |
| `vendor_shaxx` | 当前 DestinyVendorDefinition `3603221665` 的 `smallTransparentIcon` | 商人符号 |
| `vendor_banshee` | 当前 DestinyVendorDefinition `672118013` 的 `smallTransparentIcon` | 商人符号 |
| `vendor_hawthorne` | 当前 DestinyVendorDefinition `3347378076` 的 `smallTransparentIcon` | 商人符号 |
| `vendor_drifter` | 当前 DestinyVendorDefinition `248695599` 的 `smallTransparentIcon` | 商人符号 |
| `vendor_saladin` | 当前 DestinyVendorDefinition `895295461` 的 `smallTransparentIcon` | 商人符号 |
| `vendor_ikora` | 当前 DestinyVendorDefinition `1976548992` 的 `smallTransparentIcon` | 商人符号 |
| `bounty_zavala` | Bungie CDN 历史先锋悬赏图；旧 Manifest 索引仅用于发现原图绑定 | 历史悬赏卡面；无当前在售断言 |
| `bounty_drifter` | Bungie CDN 历史 `Scout Rifle Gamble`，hash `3697234118` | 历史悬赏卡面；无当前在售断言 |
| `bounty_hawthorne` | 当前 InventoryItem `4036455306`，`Dungeon Diving`，Weekly Clan Bounty | 原版公会周常卡面，供 MOD 霍桑任务适配使用 |
| `bounty_shaxx` | 上述官方 1920×1080 截图，精确裁切 `(1120,590)-(1216,686)` | 96×96 截图裁切；截图不能确定具体悬赏名称/hash |
| `currency_glimmer` | 当前 InventoryItem `911043681`，Glimmer | 原版微光图标 |
| `currency_dust` | 当前 InventoryItem `1065442101`，Bright Dust | 原版光尘图标 |
| `reward_core` | 当前 InventoryItem `764251006`，Enhancement Core | 原版强化核心图标 |
| `reward_prism` | 当前 InventoryItem `1569195142`，Enhancement Prism | 原版强化棱镜图标 |
| `reward_engram` | 当前 InventoryItem `1965226112`，Legendary Engram | 原版传说光球图标 |
| `reward_vanilla_materials` | 当前 InventoryItem `3282680891`，Warmhearted Gift；用户选择的 N07 | 红金丝带礼盒原图，按用户决定适配为 MC 原版材料奖励图标 |
| `reward_iron_banner` | 当前 InventoryItem `3806471180`，Iron Engram | 官方定义明确为传奇铁旗武器/护甲光球；使用铁旗专属奖励图，不使用商城铁旗礼包图 |
| `weekly_zavala` | [End the Ritual 历史卡面镜像](https://d2.destinygamewiki.com/wiki/End_the_Ritual) | 萨瓦拉周常原版卡面，社区保存的图像 |
| `weekly_shaxx` | [Thrill of Victory 历史卡面镜像](https://d2.destinygamewiki.com/wiki/Thrill_of_Victory) | 沙克斯周常原版卡面，社区保存的图像 |
| `weekly_banshee44` | [Field Calibration 历史卡面镜像](https://d2.destinygamewiki.com/wiki/Field_Calibration) | 班西周常原版卡面，社区保存的图像 |
| `weekly_drifter` | [Might of the Traveler 历史卡面镜像](https://d2.destinygamewiki.com/wiki/Might_of_the_Traveler) | 浪客周常原版卡面，社区保存的图像 |
| `weekly_saladin` | [An Arsenal of Tricks 历史卡面镜像](https://d2.destinygamewiki.com/wiki/An_Arsenal_of_Tricks) | 萨拉丁铁旗周常原版卡面，社区保存的图像 |

五枚新增 `weekly_*` 已逐图目视核对，与日常卡面分开；它们来自明确标注历史周常任务与商人的**社区镜像**。官方原文件目前无法取回完成字节/哈希对照，因此不宣称是本次从官方 CDN 直接提取，源记录保留 `historical_game_icon_community_mirror`。霍桑的 `weekly` 直接引用已有 `bounty_hawthorne`，其官方类型为 Weekly Clan Bounty，没有再复制一份图片。

班西和萨拉丁的 MOD 日常卡仍省略 `bounty`，由客户端卡框展示已验证的商人符号；其周常则分别使用新增专用卡面。商人符号卡属于 **MC 展示适配**，不能称为已提取的原版日常悬赏卡面。艾寇拉按用户设定承担学习职责，未虚构周常或悬赏卡面。七位 NPC 的中文说明文字及强调色也属于 MOD 适配文案/配色。

字体复用项目 `InspectTheme` 已有的原版字体资源，来源在 `docs/ui-asset-sources.json`，没有再次复制大型字体。轻量元数据为 `assets/destiny2mod/sanctuary/vendor_ui.json`，应随资源重载解析；图片由 MC GUI atlas 在资源重载时发现并上传，绘制时消费已准备资源。原始 Manifest 表、下载缓存和候选图册均留在外部工作区。

## 2026-12-02 宝箱候选与当时的映射

当日曾将 N07 用于 MC 原版材料奖励，并采用独立周常图标。现行规则见 2026-12-12 更新。 对应资源为 `reward_vanilla_materials`、各行独立的 `weekly` 字段，以及 `reward_iron_banner`。本次只从 59 枚宝箱候选中安装 N07，其余 58 枚保留为研究候选。

`E:\destiny2mod-workspace\research\runs\sanctuary-vendor-assets-20261202\reward_chest_candidates_A-L.png` 提供 A–L 共 12 枚原版箱/包裹候选。同名 JSON 记录每枚官方 hash、英文原名、Bungie CDN URL 与图像 SHA-256。

根据用户“再找找，还有很多宝箱图标”的要求，另查 Inventory、Record、Objective、Activity、ActivityGraph、Destination 表及原图，增加 **47 枚**，现合计 **59 枚**。新图册均在 `E:\destiny2mod-workspace\research\runs\sanctuary-chest-expanded-20261202\`：

| 图册文件 | 编号与数量 | 来源与用途边界 |
| --- | --- | --- |
| `reward_chest_candidates_O.png` | O01–O12，12 枚 | 优先比较：O01–04 是深石地窖战利品箱；O05–07 是玻璃宝库石质/发光/强光箱；O08 是 Paraversal Haul 黑金容器。O09 为梦城谜语箱成就符号，O10–12 为机灵宝箱探测模组符号。后四枚不是容器物品图。 |
| `reward_chest_candidates_M.png` | M01–M16，16 枚 | 商店、补给和阵营主题的原版箱/包裹物品图，不能把它们的原始用途描述成突袭或任务掉落。 |
| `reward_chest_candidates_N.png` | N01–N19，19 枚 | N01–12 为礼盒/包裹/物资箱；N13–19 为明确标注的宝箱或礼物题材投影、传送及开箱表情图标，属于外观道具图像。 |

新增来源清单为 `reward_chest_candidates_M-N.json` 与 `reward_chest_candidates_O.json`，包含每枚原始名称、表名/定义 hash、官方图像 URL、PNG 与原图 SHA-256。`activity_chest_search_receipt.json` 记录这轮额外 Manifest 表的版本、URL 和摘要。`selection_validation.json` 验证 59 个候选的像素摘要互异、PNG 摘要一致，记录的是用户选择前尚未安装的历史状态。近似重复礼盒和部分同外观的突袭箱变体也已在目视筛选时剔除。

两轮候选研究产物均已通过 ArtifactStore 完成登记；扩充研究包 token 为 `fd16bddf43a34944a732aef038a11aef`。这 59 枚候选来自官方 Manifest 指向的 Bungie 图片，无 AI 绘图、无重绘；中文名称仅为比较用的描述标签，不声称是官方译名。Manifest 中保留定义不等于其现在仍可购买/掉落，也不代表提取了世界中的 3D 宝箱材质。

选择后的安装收据在 `E:\destiny2mod-workspace\research\runs\sanctuary-weekly-assets-20261202\`：`selected_material_source.json` 对应 N07，`iron_banner_source.json` 对应铁旗光球，`installed_weekly_sources.json` 对应五张历史周常镜像，`weekly_mirror_review.png` 为目视核对图。该研究包 token 为 `adb9111bf2c14dccb637c3d448f52086`；生产目录始终只有实际使用的素材。

## 功能接入

本轮接入现有实体的右键交互。萨瓦拉、沙克斯、班西-44、霍桑、浪客、萨拉丁共用服务端任务引擎；艾寇拉独立提供学习，不发悬赏，也不切换玩家技能。默认 **J** 打开任务日志。圣城地图生成和 NPC 自然生成不在本次修改中；已有 NPC 放置继续有效，开发环境可用 `/summon destiny2mod:npc_zavala`，其余实体 ID 后缀为 `shaxx`、`banshee44`、`hawthorne`、`drifter`、`saladin`、`ikora`。

- 六位任务商人共 40 条定义，其中 3 条正式活动周常保留为未开放。当前可玩的活动是既有先锋巡逻，以及新增荒野战斗评估、野外回收委托和铁卫巡防；后面三项是明确命名的 MC 活动，未冒充完整熔炉、智谋或铁旗比赛。
- 首次交谈开启对应周常；日常最多同时持有 12 条、单商人 4 条。日悬赏换日后已接进度保留；未完成周常换周期更新；已完成奖励跨周期保留。
- 击杀、持盾格挡、自然矿物采集、成熟作物收获与补种使用服务端事件；物资交付由服务端核对并消耗背包物品；照明、道路、小屋、防线通过玩家主动验收。已验收设施记录实际占用坐标；仅挪动一个标记不构成新项目，实质扩建需要保留至少一半旧设施并增加至少 50%（至少 8 格），照明另核对同一验收区域。训练靶不计入战斗任务，已记录的玩家放置矿物不计自然矿物。
- 玩家进度保存于主世界 SavedData `destiny2_sanctuary_quests`，与 NPC 实体 UUID 分开。任务接取时保留定义，完成时确定物品及随机装备结果。满包物品继续保存在原任务或升级奖励中，后续领取不重新发货币或重新抽取装备。
- 常规声望沿用 16 阶、累计 20,000；霍桑为 6 级永久贡献、上限 5,000。常规声望允许满级后主动重置，已取得但未领取的物品保留。6–8 个参与周期是普通主玩量的平衡目标，**不设置默认周声望硬上限**，尚未进行玩家时长实测。
- 升级奖励按商人分开保存。当前真实物品包含 MC 食物、矿物、建材、强化材料，以及已存在的枪械和通用传奇护甲；通用护甲不标成尚未制作的阵营专属套装。当前升级奖励直接领取已确定的物品，未新增独立可交易的阵营光球道具。7 阶追加核心 ×3；13 阶追加通用 T4 护甲（班西为棱镜 ×2）；16 阶追加合金 ×1。4 阶外观/货架、10 阶定向权仍未接入。
- 艾寇拉从已准备的真实技能目录建立学习项。技能、手雷、近战为 3,000 微光，星相、碎片为 1,500；学习只解锁，不改装备。免费起步能力不会被收费。旧存档已配置/已明确保存的选择保留，学习记录跨死亡复制；尚未有运行效果的项目明确显示未开放，禁止扣款。当前被动中只有伊卡洛斯突进有可用实现，其余不宣称已补齐。
- 已有技能页和目录显示已学习/未学习状态，服务端配置与施放入口校验学习所有权。动作预览仍可查看。不会将 UI 按钮禁用当作唯一的权限控制。

**配置与内容**：数据包可覆盖 `data/destiny2mod/sanctuary/settings.json` 的 `calendar.week_days`（默认 7）、`clock`（`game_days` / `played_time` / `real_time`）和 `real_day_seconds`（默认 86400）。任务定义位于 `data/destiny2mod/sanctuary/quests/*.json`。仅在数据加载/重载时解析和校验静态定义；已接任务使用自身保存的版本。更换时钟保持累计日数/周期，重设计时基准；改变周期天数保留本期领取记录，从修改时按新长度倒计时。`sanctuary/activity_rewards.json` 配置既有短巡逻的额外 100 先锋声望，完成收据去重，原巡逻自行拥有其微光和物品结算。

**界面与网络**：左侧复用现有 NPC 模型，右侧显示声望、周常、悬赏、委托，卡片点击查看目标、进度和完整奖励。任务日志可查看进度、验收项目和放弃普通任务；接取、交付和领奖需要对应 NPC。服务端核对存活、距离、实体身份和任务归属；客户端仅发送条目标识与操作，不提交计数、价格或奖励。可见视图随实际数据变化更新，关闭后释放会话，共享静态图像继续归资源版本所有。新增协议版本为 61。

本轮没有接入固定 perk 商店、商品周期轮换、完整竞技/智谋/铁旗活动管理器、圣城生成、卡蒂邮政 UI、全部初稿中的高难活动和阵营专属物品。现有满包任务奖励由各商人保留。

## 验证与未完成项

素材准备阶段已经验证：七个商人 ID 与 registry 约定一致；正式目录共 **23 个 PNG、341,410 字节**，全部可解码，SHA-256 与来源记录一致，全部商人 sprite 引用均能解析。安装验证收据为 `E:/destiny2mod-workspace/research/runs/sanctuary-weekly-assets-20261202/validation.json`，五枚历史周常卡的安装来源收据为同目录 `installed_weekly_sources.json`。宝箱候选中仅已选的 N07 进入生产资源，其余 58 枚未安装。候选图册和正式商人、悬赏、周常素材已逐图目视核对；此处的解码、哈希和引用检查属于素材准备验证，不代替客户端显示与交互验收。

霍桑的日常与周常均引用 `bounty_hawthorne` 这枚原版公会周常鹰图，当前依靠「周常任务」「悬赏任务」分区标题区分，尚无两套不同卡面；不能将复用结果描述为日常与周常图形已分别还原。

服务端验证：`./gradlew.bat runSanctuaryTaskGameTest -PgameTests --no-watch-fs --console=plain` 已完成，**22 项 required GameTest 全部通过**。包含 8 项任务后端、1 项 NPC/网络入口权限、3 项艾寇拉交易与迁移、7 项已有配装回归、3 项虚空手雷实际释放/分裂回归。日志：`E:/destiny2mod-workspace/validation/runs/sanctuary-vendor-system-20261202/gametest.log`。

覆盖的具体行为包括满包待领与重复领取、商人奖励归属、跨周期保留、SavedData 和玩家 NBT 回读、学习真实扣费且不装备、死亡克隆、未学习施放拒绝、免费起步能力、混合猎物每类六只、小屋实际方块验收、移动设施标记拒绝、配置时钟迁移、巡逻收据幂等，以及远离/错商人/无会话/日志越权领取拒绝。存档回读是序列化往返验证，不等同客户端退出并重新进入同一存档。

首轮 5 项失败已定位并修复：验收改用服务器当前姿态射线；旧手雷测试通过真实付费学习准备其指定技能；目录测试核对新增缚丝/棱镜后精确验证 565 个身份，不放宽断言。一次构建曾报告输出资源瞬态缺失，源与输出随后均存在，重新构建通过；未声称对其根因做了修复。

客户端验证已完成。命令为 `./gradlew.bat runSanctuaryVendorSmoke -PgameTests -PplayerAnimatorCompat -PsanctuarySmokeWorld=sanctuary-vendor-smoke-visual --no-watch-fs --console=plain`。使用独立测试目录和专用世界，没有覆盖日常客户端或用户存档。最终日志 `E:/destiny2mod-workspace/validation/runs/sanctuary-vendor-system-20261202/client.log` 记录 `PASS homes=7 captures=16 actual_accept=true actual_claim=true actual_learning=true`，构建退出码为 0。

七位真实 NPC 均通过生产实体交互打开服务器提供的界面。客户端点击正式按钮接取萨瓦拉「边境清剿」；测试夹具生成敌人并调用带玩家归属的实际伤害，30 次死亡事件完成两项目标，没有直接写任务进度。正式领奖请求实际得到 **150 微光、75 声望、熟牛肉 ×4**。随后点击艾寇拉学习闪光手雷，微光 **10,150 → 7,150**，学习记录变为已学习，手雷装备选择仍为原先的 `0`，重复购买按钮禁用。任务日志显示已见过商人的有效周常。

最终证据目录为 `E:/destiny2mod-workspace/validation/runs/sanctuary-vendor-system-20261202/sanctuary-vendor-smoke/vendor-evidence/`，本次前缀为 `sanctuary-vendor-1796222460524`：

- `-report.json`：真实交互、收发包、结算、学习前后状态及 16 张截图的索引。
- `-01-zavala-home.png` 至 `-07-ikora-home.png`：七 NPC 首页；首轮发现的背面朝向和姓名/金线重叠已修正并重新拍摄。
- `-08-banshee-n07-material-reward.png`：N07 红金礼盒用于煤炭材料奖励；`-09-saladin-iron-engram-reward.png`：铁旗周常及专属铁旗光球图标，正式比赛仍明确标记未开放。
- `-10-bounty-details-before.png` 至 `-14-quest-journal.png`：实际悬赏接取、完成、领取与日志；`-15-ikora-learning-before.png`、`-16-ikora-learning-after.png`：学习前后。

最终 01–09 共 9 张、1440×810 截图已经过独立代理逐张目视复核：七位 NPC 均朝前或轻微侧向，脸/头盔正面可见，头肩和沙克斯长角无裁切；姓名与金线分开；N07、周常卡和铁旗光球对应正确；详情没有文字越界或按钮遮挡。左下文字覆盖人物腿部属于当前参考构图，人物没有遮住文字。结论仅覆盖这些截图与分辨率，不能替代用户审美验收。

客户端排障记录保留了两次初始启动失败：缺少项目现有可选 playerAnimator 兼容运行依赖，使用项目已有 `-PplayerAnimatorCompat` 参数解决；GUI 素材发现目录带末尾斜杠触发 ResourceManager 拒绝，已修正为合法目录。首次完整功能通过日志保留为 `client-first-functional-pass.log`。最终补拍检查与用户视觉验收分别记录，尚未进行用户视觉验收。

仍未验证：独立服务器多人联机、客户端退出后重进同一存档、Iris 环境。现有 SavedData/NBT 回读测试不能替代这些实机检查；当前实机战斗用真实死亡事件夹具驱动，不宣称完成了手动武器输入测试。正式竞技、智谋、铁旗比赛以及未开放的技能效果仍按上文边界保留。

## 最终构建产物

`./gradlew.bat jar --no-watch-fs --console=plain` 构建通过。产物为 `E:/destiny2mod-template-1.21.10/build/libs/destiny2mod-1.0.0.jar`，大小 **2,486,050,062 字节**，SHA-256 为 `bcc258b63f376f6d5b2ea5083bbef0ff607e09370e48c2db345d58f8d55597c8`。这是整个现有 MOD 的 JAR 大小；本轮 23 枚 NPC 界面 PNG 合计仅 341,410 字节，不能把总包大小当作任务图标的新增量。

打包检查逐字节核对了 45 个本轮 NPC/任务/学习/界面 class 与 32 份相关资源；23 枚 sprite 全部进入 JAR，GameTest 类没有打包。收据为 `E:/destiny2mod-workspace/validation/runs/sanctuary-vendor-system-20261202/package-receipt.json`，构建日志为同目录 `package.log`。没有复制历史测试 JAR，也没有安装到用户日常客户端。

## 当前任务目录

以下由实际数据定义汇总。原版物品以注册 ID 标明，避免误称尚未接入的阵营物品；具体参数可由数据包覆盖。

| 商人 | 类型 / 状态 | 任务 | 目标 | 奖励 |
| --- | --- | --- | --- | --- |
| 班西-44 | 悬赏 | 自动步枪校准 | 对应武器击杀 ×30 | 声望 75；微光 150；`minecraft:iron_ingot` ×2 |
| 班西-44 | 悬赏 | 手炮校准 | 对应武器击杀 ×20 | 声望 75；微光 150；`minecraft:copper_ingot` ×4 |
| 班西-44 | 悬赏 | 脉冲步枪校准 | 对应武器击杀 ×25 | 声望 75；微光 150；`minecraft:iron_ingot` ×2 |
| 班西-44 | 悬赏 | 斥候步枪校准 | 对应武器击杀 ×20 | 声望 75；微光 150；`minecraft:redstone` ×4 |
| 班西-44 | 悬赏 | 狙击校准 | 对应武器击杀 ×12 | 声望 75；微光 150；`minecraft:copper_ingot` ×4 |
| 班西-44 | 悬赏 | 弓弩校准 | 对应武器击杀 ×20 | 声望 75；微光 150；`minecraft:arrow` ×16 |
| 班西-44 | 悬赏 | 金属试料 | 亲自开采天然铁矿/铜矿 12 个 ×12 | 声望 75；微光 150；`minecraft:coal` ×8 |
| 班西-44 | 周常 | 枪械实践 | 完成枪族悬赏 ×8；覆盖武器家族 ×3 | 声望 500；微光 750；光尘 100；`destiny2mod:enhancement_core` ×4；`destiny2mod:weapon_1946491241_gun` ×1；`minecraft:iron_ingot` ×16；`minecraft:copper_ingot` ×32；`minecraft:redstone` ×32 |
| 浪客 | 悬赏 | 沼泽货物 | 交付黏液球 ×8；交付腐肉 ×16 | 声望 75；微光 150；`minecraft:coal` ×16 |
| 浪客 | 悬赏 | 混合猎物 | 敌对生物击杀 ×18；至少击败6只的敌人种类 ×3 | 声望 75；微光 150；`minecraft:cooked_beef` ×4 |
| 浪客 | 悬赏 | 危险回收 | 开采天然矿石 ×16 | 声望 75；微光 150；`minecraft:gunpowder` ×8 |
| 浪客 | 悬赏 | 带货归来 | 完成野外回收委托 ×1 | 声望 150；微光 300；`minecraft:obsidian` ×4 |
| 浪客 | 委托 | 野外回收委托 | 击败敌对生物 ×20；开采天然矿石 ×12；向浪客交付腐肉 ×16；向浪客交付煤炭 ×16 | 声望 300；微光 500；`minecraft:cooked_beef` ×4 |
| 浪客 | 周常 | 回收作业 | 完成野外回收委托 ×3 | 声望 500；微光 750；光尘 100；`destiny2mod:enhancement_core` ×3；`destiny2mod:weapon_3504336176_gun` ×1；`minecraft:coal` ×32；`minecraft:gunpowder` ×16；`minecraft:obsidian` ×8 |
| 霍桑 | 悬赏 | 农场收成 | 收获成熟作物 ×64；重新种植作物 ×32 | 贡献 100；微光 150；`minecraft:bone_meal` ×8 |
| 霍桑 | 悬赏 | 社区补给 | 交付熟牛肉 ×16；交付橡木原木 ×16 | 贡献 100；微光 150；`minecraft:glass` ×16 |
| 霍桑 | 悬赏 | 夜间照明 | 验收照明设施 ×1 | 贡献 100；微光 150；`minecraft:torch` ×16 |
| 霍桑 | 悬赏 | 连接道路 | 验收道路 ×1 | 贡献 200；微光 300；`minecraft:stone_bricks` ×32 |
| 霍桑 | 悬赏 | 避难设施 | 验收避难小屋 ×1 | 贡献 200；微光 300；`minecraft:glass` ×16 |
| 霍桑 | 周常 | 聚居地支援 | 交付小麦 ×32；交付橡木原木 ×32；验收避难小屋 ×1 | 贡献 400；微光 600；光尘 75；`destiny2mod:enhancement_core` ×2；`minecraft:oak_log` ×64；`minecraft:stone_bricks` ×128；`minecraft:glass` ×32 |
| 萨拉丁 | 悬赏 | 军备筹措 | 交付铁锭 ×12；交付煤炭 ×16 | 声望 75；微光 150；`minecraft:copper_ingot` ×8 |
| 萨拉丁 | 悬赏 | 钢铁近卫 | 近战击杀 ×16 | 声望 75；微光 150；`minecraft:cooked_beef` ×4 |
| 萨拉丁 | 悬赏 | 边境清剿 | 击败敌对生物 ×24 | 声望 75；微光 150；`minecraft:iron_ingot` ×4 |
| 萨拉丁 | 悬赏 | 修筑防线 | 验收防线 ×1 | 声望 150；微光 300；`minecraft:coal` ×16 |
| 萨拉丁 | 委托 | 铁卫巡防 | 交付铁锭 ×8；交付橡木原木 ×16；击败敌对生物 ×24；其中近战击杀 ×8 | 声望 500；微光 600；`minecraft:cooked_beef` ×4 |
| 萨拉丁 | 周常 | 铁卫巡防周常 | 完成铁卫巡防 ×1；验收防线 ×1 | 声望 400；微光 600；光尘 75；`destiny2mod:enhancement_core` ×2；`minecraft:iron_ingot` ×24；`minecraft:copper_ingot` ×32；`minecraft:coal` ×32；通用传奇护甲 ×1 |
| 萨拉丁 | 周常 / 未开放 | 铁旗战绩 | 完成铁旗比赛 ×5 | 声望 500；微光 750；光尘 50；`destiny2mod:enhancement_prism` ×1；通用传奇护甲 ×1 |
| 沙克斯 | 悬赏 | 远距命中 | 至少12格外的远程击杀 ×15 | 声望 75；微光 150；`minecraft:arrow` ×16 |
| 沙克斯 | 悬赏 | 盾牌纪律 | 成功格挡 ×12 | 声望 75；微光 150；`minecraft:iron_ingot` ×2 |
| 沙克斯 | 悬赏 | 近战节奏 | 近战击杀 ×20 | 声望 75；微光 150；`minecraft:cooked_beef` ×4 |
| 沙克斯 | 悬赏 | 完成战斗考核 | 通过荒野战斗考核 ×1 | 声望 150；微光 300；`minecraft:leather` ×4 |
| 沙克斯 | 委托 | 荒野战斗考核 | 击败敌对生物 ×20；至少12格外远程击杀 ×5；盾牌成功格挡 ×8 | 声望 300；微光 500；`minecraft:cooked_beef` ×4 |
| 沙克斯 | 周常 | 战斗训练 | 通过荒野战斗考核 ×3 | 声望 500；微光 750；光尘 100；`destiny2mod:enhancement_core` ×3；`minecraft:arrow` ×64；`minecraft:cooked_beef` ×16；`minecraft:leather` ×8；通用传奇护甲 ×1 |
| 沙克斯 | 周常 / 未开放 | 竞技表现 | 完成竞技比赛 ×3 | 声望 500；微光 1000；光尘 50；`destiny2mod:enhancement_prism` ×1；通用传奇护甲 ×1 |
| 萨瓦拉 | 悬赏 | 边境清剿 | 击败敌对生物 ×30；不同敌人种类 ×2 | 声望 75；微光 150；`minecraft:cooked_beef` ×4 |
| 萨瓦拉 | 悬赏 | 地下扫荡 | 地下击败敌人 ×16；地下放置光源 ×4 | 声望 150；微光 300；`minecraft:torch` ×16 |
| 萨瓦拉 | 悬赏 | 烈日压制 | 烈日击杀 ×20 | 声望 75；微光 150；`minecraft:arrow` ×16 |
| 萨瓦拉 | 悬赏 | 先锋巡逻 | 完成野外巡逻 ×1 | 声望 150；微光 300；`minecraft:iron_ingot` ×4 |
| 萨瓦拉 | 周常 | 先锋勤务 | 完成野外巡逻 ×3 | 声望 500；微光 750；光尘 100；`destiny2mod:enhancement_core` ×3；`minecraft:cooked_beef` ×16；`minecraft:torch` ×32；`minecraft:iron_ingot` ×8；通用传奇护甲 ×1 |
| 萨瓦拉 | 周常 / 未开放 | 日落攻坚 | 完成日落行动 ×1 | 声望 750；微光 1000；光尘 150；`destiny2mod:enhancement_prism` ×2；通用传奇护甲 ×1 |
