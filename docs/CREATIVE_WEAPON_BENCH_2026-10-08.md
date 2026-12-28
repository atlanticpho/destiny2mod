# 创造武器定制台（2026-10-08）

## 已实现

注册 ID：`destiny2mod:creative_weapon_bench`（方块、物品、菜单）。在创造物品栏取得并放置，右键打开。左上槽放入一把枪；选择 T1–T5、枪管/弹匣/特性一/特性二/起源列，在原池列表中选择候选并激活，最后点击“应用定制”。候选多于四项时可翻页。Shift 点击支持放入和取回；关台返还同一把枪。

这是创造测试工具，直接开放本枪原候选池，不要求该实例先获得候选。生存整备、重塑和经济规则仍由原服务负责。没有配方、材料或微光消耗，也不发放额外弹药。T1/2 默认每特性一项、T3/4 两项、T5 三项，遵守各枪原池的 `trait_candidates` 覆盖；枪管/弹匣各一项，起源最多两项。异域保留固定框架与固定身份，不允许把其他原池特性塞入异域身份列。

服务端校验创造权限、存活/非旁观、当前菜单与所有者、台方块和八格距离、菜单会话 token、武器 UUID 唯一性、revision、换弹状态、合法 Tier、每列原池、候选数量、重复候选和激活项。事务在副本验证完成后一次替换台槽，成功只推进一次 revision。

保留武器 UUID、来源、光等、着色器、Adept、催化进度、名称、大师杰作成长及模组。弹匣缩小时把已装填溢出返还同枪储备。旧 `PERK_ACTIVE` 必须在台槽副本显式删除，因为台槽不属于 `AmmoEconomy.carriedWeapons`；同时清玩家旧触发与临时移动属性，再由正常玩法重新产生新触发。

独立生产入口：

- `creativebench/CreativeWeaponBenchRegistry`：专用注册。
- `CreativeWeaponBenchBlock` / `CreativeWeaponBenchItem`：创造放置、交互权限。
- `CreativeWeaponBenchMenu`：一枪临时容器、传输、关闭返还和状态快照。
- `CreativeWeaponBenchService`：服务端原池、候选上限和完整校验事务。
- `CreativeWeaponBenchRequest` / `CreativeWeaponBenchState`：请求与服务端快照。
- `client/gui/CreativeWeaponBenchScreen`：236 像素高的实际选择界面。

## 验证

2026-10-08 17:57:21，`build/creative-weapon-bench-gametest/logs/latest.log` 记录 **All 13 required tests passed**。测试 namespace 为 `destiny2mod_creative_bench`，入口 `runCreativeWeaponBenchGameTest`。覆盖真实菜单 Shift 传输、原池中尚未获得的候选/激活、撤销创造权限、跨枪池、陈旧 revision、非法 Tier/候选数量、切枪和 UUID 重复、错误菜单/token/距离/方块/换弹、永久组件与无消耗、重复候选/未选激活、异域身份、弹药守恒、旧 rampage/kill clip/rapid hit 状态清理以及关闭返还。清理回归还实际确认三层 rampage 的伤害倍率从大于 1.3 回到 1，而相同 perk 身份和永久投资保持。

客户端 helper 为 `SourceCreativeBenchClientSmoke`，scope `creative_bench`。它使用真实方块 `useItemOn`、菜单 click packet、Screen 鼠标按钮和应用 packet，不直接调用生产 apply 服务代替客户端交互。提交后核对服务器实例/候选/Tier/revision/完整组件，再真实取回关台。可选 `-Ddestiny2mod.creativeBenchConfigSmoke=true` 追加标准 NeoForge `ConfigurationScreen` 的稀有度伤害倍率可见截图，且断言五值没有被修改。

2026-10-08 17:57:51，`build/weapon-customization-20261008/bench-reload-acceptance.log` 记录 **CreativeBenchClientSmoke PASS**，并生成 `build/fallen-client-smoke/creative-bench-client-acceptance.json`。实际验证 T1→T5、从原池新增此前没有的 armor_piercing 候选并激活、真实应用/服务器同步、同 UUID 取回、ammo/成长/着色器/来源保留。236 高界面在 1280×720、GUI3、427×240 逻辑画布内完整可见，中文文本与按钮没有重叠；六张 `creative-bench-*.png` 包括空台、候选草稿、应用后、取回后、配置入口和五倍率配置。

逐组件诊断曾确认唯一返回时差异为正常 inventory tick 重建 `destiny2mod:perk_active` 的实时 batch/stat/time 字段。验收没有改变生产 tick：台槽提交后强制要求该组件不存在；取回后允许这一个临时组件重新计算，但单独要求 rampage/rapid 叠层、rampage_until/rapid_until/kill_until/kill_ready 旧触发全零。比较副本仅删除这一临时组件后，仍对所有永久组件执行完整 `ItemStack.matches`，不忽略 ammo、来源、shader 或成长。

标准 NeoForge 配置 UI 也已实际打开并点击稀有度类别；五项均可见，截图值为白 0.1 / 绿 0.2 / 蓝 0.3 / 紫 0.5 / 金 0.7，打开前后完全一致。服务端与客户端最新日志、源码和截图 SHA256 分别保存在 `docs/evidence/creative-bench-server-20261008.json` 与 `docs/evidence/creative-bench-client-20261008.json`。本轮合并运行日志里的其他 reload namespace 失败独立处理，不影响这两条真实 bench PASS 事实。

语言片段：`docs/evidence/creative-weapon-bench-lang-20261008.json`（zh_cn/en_us）。所有源和运行验证由主线程统一构建/安装；本子任务没有自行运行 Gradle 或替换发行 JAR。
