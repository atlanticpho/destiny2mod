# SWORD 正式安装与独立武器问题续修：2026-10-11

用户本次明确要求先把 SWORD 修复接入 MOD，再推进与职业技能、元素无关的可修复项。这一新指令解除此前等待元素稳定后才安装的安排。无时辩解仍暂放；职业技能与元素源文件不在本次修改范围。

## SWORD 第一阶段安装已完成

2026-10-11 09:08:55（UTC+8）已备份并替换 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`。

- 新包 SHA256：`1e53499e5debe2b6887bb48aff9b21393b4e6bd1269e29ec8ad1b4f64c42ac26`，1,275,027,893 字节。
- 前一安装包 SHA256：`6f2d6732c77c3305de9eac815df2d27f0c9101e9a56fe9727741d077d693382b`；备份为 `build/weapon-repair-20261011/before-sword-20261011T010851Z.jar`。
- 主网络协议19来自现有职业系统后续接入，本次刀剑修复没有升级协议；SWORD 自有 payload 版本仍为1。正式包包含当前工作区已有并行成果，没有重置或回退。
- `check build verifyGunDataParity` 通过；10,504份生产资源、1,863个生产class与JAR逐字节匹配，开发测试class／mixin和Blockbench项目文件未打包。
- 三剑客户端／服务端共6份profile、掌心／格挡／缓存生产class均核对；56个枪geo模型和34个原刀剑人物动画共90文件未改，37份弹体／射线／尾音DSP profile保持。
- 安装回执：`build/weapon-repair-20261011/sword-install-acceptance.json`；正式构建日志：`sword-formal-build.log`。

当前源码重新跑无光影和Photon，各三剑×12阶段，共72实际场景通过，均启用与用户相同版本的PlayerAnimator。实际最终人物模型的静止格挡底层、格挡行走双腿时序、掌心挂载、普通／特殊重击、切枪、视角、常驻GPU路径均按现有测试观察；GL错误0、稳定热网格上传0。两次源码清单均为 `edd351a983dad615e7ced38bbb028023958b0a8a78f110f8e2cf821d8ee69511`，源码与开发测试在运行期间未变。回执为 `sword-install-vanilla/`、`sword-install-photon/`。已打开本次无光影挽歌和Photon纳斯尔丁的静止格挡截图核对站立底层。

此次覆盖仍为本地一个真实客户端和集成服务器。原完整动作图／上身权重／双手IK、提前取消、挽歌完整特殊重击、多人物／远端与用户复测保持原边界，SWORD-01/02/04不关闭，SWORD-03仍修复待验收。持刀同时施放职业技能不在本轮范围。**安装成功不等于运行中的游戏已加载；完全退出并重启后生效。**

## 后续独立修复范围

1. 真实切枪误删跨武器玩家记录：Discord机会、刺客利刃移动截止时间、狂乱／浮空战斗历史；只保留明确的四个玩家记录，其余单枪和生命周期清理保持。
2. 静态native染色皮肤因动态资源后缀跳过原view.v2输入：从已发布材质找到原base，按原字段区分染色RGB与原权重。完整dynamicMaterial和Iris动态消费分别保留边界。

这两项在SWORD安装完成后才开始修改生产源码；后续实际验证及最终包回执追加于此，不以准备草稿／离线检查宣称交付完成。

### 共用路径实现与保留边界

切枪新增 `WeaponPerkEvents.weaponChanged`：只在存活、非旁观玩家换武器时保留原击杀武器实例、击杀时刻、刺客利刃移动截止时刻和最近战斗时刻四个玩家记录；原完整清理仍执行，再原值恢复这四项，不重算时间或延长窗口。真实 draw 与装备实例变化兜底调用此入口；死亡、登录、退出、换维度与重配仍走完整清理。Discord、刺客利刃、狂乱和浮空的既有共用消费者及参数未复制或改写。

真实客户端又发现共用消息顺序缺陷：原版 `gameMode.tick()` 的槽位同步早于快捷栏按键处理，MOD在随后发送draw，服务端仍按旧槽拔枪。失败诊断证明双方已经手持新实例、Discord消费者均为0.75，而服务端draw记录仍是旧实例。修正在 `LocalPlayerDraw` 发消息前通过client-only Invoker调用原版 `ensureHasSentCarriedItem`，复用其缓存去重；没有新协议字段、手发重复槽包或服务端猜槽。

静态 native 染色材质从当前已发布 owner 找到原 base 的 view 元数据，只缓存资源元数据；原 `raw_color_uses_dye` 决定哪些程序借用皮肤 RGB，原 coverage.B 与 raw.A 继续提供权重。生成皮肤的 alpha 不替换原权重。完整 dynamicMaterial 的16采样器路径被明确排除；Photon仍使用既有fallback，**没有在本轮恢复Photon的实时shell ADS/time输入**。新增生产代码没有整图／整枪逐帧上传或同步GPU回读，读回只在开发测试探针中。

936项独立GPU算例对应用后的生产shader通过，最大误差 `1.1480277006814532e-7`；这是GPU接线和原表达式计算证据，不是原场景视觉完全一致的证据。回执 `material-preparation/shell-skin-raw-gpu.json`。

### 本轮失败记录（保留）

- `perk-switch-server-first.log`：PowerShell将 `-I` 识别为歧义参数，未进入Gradle；后续使用显式参数数组。
- `perk-switch-server-second.log`、`third.log`：新增开发客户端类缺少 EventBusSubscriber／LogicalSide import；生产编译已过，补齐后开发源码编译通过。
- `perk-switch-server-fourth.log`：9项GameTest中8通过，死亡案失败。NeoForge FakePlayer本身永久免伤且die为空；改用真正ServerPlayer配测试空网络连接，仍检查真实hurt／死亡事件与迟到draw的清理，不修改生产死亡逻辑。
- `perk-switch-server-fifth.log`：修正测试载体后9项全部通过。
- `perk-switch-client/`、`perk-switch-client-diagnostic/`：真实快捷栏切枪到Discord后等待draw实例超时；后者保存双方手持新实例而server draw为旧实例的完整值，已据此修复共用消息顺序。
- `shell-skin-vanilla/`：14个真实渲染案已写回执，随后错误地尝试给异域救赎之握套普通皮肤而超时。修正测试入选规则，生产白名单不变；最终矩阵为14个渲染案、1个清理重建、另4个明确拒绝选择的负例。代码审阅发现owner重建应按对象身份而非record值相等检查，也一并修正测试。
- `perk-switch-client-fixed/`：旧测试存档停在槽1，初始化只改服务端槽0，客户端未同步，stage1超时。测试改为开始时真实按一次槽0键，保留三方实例一致断言；没有为此修改生产。

### 最终源码实际验收（随通过回执追加）

主生产源码清单 SHA256：`5b2621efe66189f63c2d9ed6738a3caef4eaf77bea679dba0122fc710a8c284d`。本轮共10个生产增改文件（6个切枪／perk、4个材质），没有修改职业／元素逻辑或原模型动画。

- `perk-switch-client-final/`：14场检查通过，11次实际快捷栏按键、12次客户端与13次服务端draw事件、1次真实枪械归因击杀、6次真实持续战斗命中。涵盖Discord机会内真收起／拔出、同槽重复draw不续期、无效draw拒绝、刺客利刃移动自然到期、机会到期后不能重新激活、狂乱在收起期间蓄积再切出、枪→空手→同型号另一UUID→原UUID。459个实际客户端测试tick；不是第二客户端／外网延迟测试。
- `shell-skin-vanilla-fixed/`：15个实际渲染案通过，另4个异域皮肤选择被真实API拒绝。两把传说武器factory／两种现行预设×HIP／ADS，救赎之握factory HIP／ADS，另1次真实owner清理重建；原RGB／染色RGB选择、原coverage.B和raw.A权重由实际生产shader像素探针检查。

- `shell-skin-photon/`：同样15个渲染／重建案和4个拒绝通过；每案均保持原Iris fallback，native shell配置增量为0，明确没有恢复Photon实时shell输入。两模式各检查4个旧owner退役和新owner重建。已审阅关键截图，未见缺纹理、透明层矩形遮挡或几何丢失；不据此声明原场景视觉完全一致。

扩展回归 `dynamic-dye-vanilla/` 的第6案失败记录仍保留。前5案通过，第6案旧测试按预设索引强制要求动态Tint绑定；实际纪念原kind=dye的277×263 gstack区域A全0、B最高32，不满足原公式A≥40且B>40，缓存权重alpha严格为0，生产因此正确不发布动态Tint。其余固定／shell发光层不属于此染料程序，不能强套；两枪染料均未锁定。后续测试分别验证正覆盖路径和这个零覆盖拒绝绑定分支，不改原材质或删除图层。

- `dynamic-dye-vanilla-fixed/`：两枪×4种现行预设，共8案通过。受托动态Tint原资源贡献上界4,869 texels、实际CPU／GPU权重覆盖同为3,680，真实绑定后两时刻颜色delta约0.14327；纪念相同预设的原资源贡献上界与实际覆盖均0，确认无错误动态绑定。4个完整dynamicMaterial案例均有真实材质提交与字段变化，4个静态native案例分别核对原贡献与当前owner。UI预览、短按取消、长按应用、同型号独立实例和恢复默认亦保持。已查看受托完整动态材质与纪念零Tint贡献的实际截图，未见缺纹理／丢失几何；没有声明整场景原版像素保真。
- `continuation-sword-vanilla/`：最终生产源码的三剑36场景通过，实际PlayerAnimator参与；GL错误0，稳定热网格上传0。格挡静止底层与行走腿部时序、掌心挂载等沿用上述明确覆盖范围。
- `dynamic-dye-photon/`：同一生产清单的8案通过。受托动态Tint由既有Iris additive消费者实际提交，颜色delta约0.35065；静态native材质保持既有fallback及真实PBR companions。4个完整dynamicMaterial案例保留相同GPU纹理ID、借用同一当前owner，颜色纹理CRC实际变化，字段delta约0.00464–0.03303；不是CPU换图。该8案矩阵未重跑仅`dyePbrOnly`范围才执行的完整F3T压力步骤，不覆盖所有光影／所有染色预设。已查看两枪对应Photon截图；保留原配置，不关闭TAA或光影。
- `continuation-sword-photon/`：最终生产源码的三剑36场景通过；实际Photon包SHA256 `7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`，设置SHA256 `58e0078086d29b70003d97c782079e91b2b7c05563efac18bc9b1848d2781e36`，和本轮材质Photon测试一致。GL错误0、稳定热网格上传0、帧末无遗留命令。已查看最终正面格挡截图；仍不据局部站立底层和挂载检查关闭用户三剑动作反馈。

## 最终构建、核包与安装

2026-10-11 **10:02:17（UTC+8）** 已将以上共用修复与SWORD一并安装至 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`。

- 最终SHA256：`261c34b8456d4d2a067ab9977e2ebe0fcd1b6fcdcdcc42065120995a07f0bff8`，1,275,029,959字节，主协议19，SWORD payload版本1。
- 被替换的SWORD第一阶段包SHA256：`1e53499e5debe2b6887bb48aff9b21393b4e6bd1269e29ec8ad1b4f64c42ac26`；备份：`build/weapon-repair-20261011/before-independent-20261011T020213Z.jar`。
- `perk-switch-server-final`：9项真实GameTest全部通过。正式 `check build verifyGunDataParity` 退出码0；命令、起止时间、日志SHA、同一生产清单和期间源码未变均写入各自 `-receipt.json`，没有用历史PASS代替本轮运行。标准 `test` 源集为NO-SOURCE；实际9项位于独立gameTest源集。
- 10,504份生产资源、1,864个生产class与正式JAR逐字节匹配；client-only槽位Invoker及mixin已入包。所有已编译gameTest class、开发mixin和Blockbench项目文件均未进入正式包。
- 90份原枪模／刀剑动画、37份原弹体／射线／尾音profile保留；全部生产文件重新枚举，10个增改路径之外无生产变化。原构建模板指纹不变，职业／元素源码未改。既有工作区并行成果仍在包中，没有重置。
- 最终安装回执：`build/weapon-repair-20261011/continuation-install-acceptance.json`，含每份资源／class指纹、7组客户端回执指纹、备份和实际目标包指纹。未制作分发压缩包。

第一次最终安装预检因初始清单多包含 `src/main/templates/META-INF/neoforge.mods.toml` 而失败，发生在备份／替换之前；该模板实际未变。已统一Java／resource清单口径，并额外枚举全部main输入、独立核对模板原指纹，再完整通过预检。失败记录为 `install-preflight-inventory-failure.json`，未通过删除模板或忽略未知新增文件绕开检查。

实际客户端合计：SWORD72场、切枪perk14场、材质46场，另8个异域皮肤选择拒绝负例；均对应同一生产清单 `5b2621efe66189f63c2d9ed6738a3caef4eaf77bea679dba0122fc710a8c284d`。范围是本地真实客户端／集成服务器及独立GameTest服务器，没有第二真实客户端或外网延迟验收；perk客户端检查没有单独跑Photon矩阵。

**需完全退出并重启游戏才能加载。没有声称当前运行中的游戏已加载新包。** SWORD原完整图／IK／取消窗口／挽歌完整特殊重击、多人远端／多人物、静态材质Photon实时shell与完整dynamicMaterial的shell输入融合、原材质及perk其他保真边界继续开放；NTTE继续暂放。总清单仍59个去重ID：开放31、源码定位1、修复待验收14、已关闭13，本轮没有把局部PASS提升成用户确认关闭。
