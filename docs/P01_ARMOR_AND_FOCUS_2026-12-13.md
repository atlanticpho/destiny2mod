# P01 ｜ 护甲收藏、旧档兼容与萨瓦拉聚焦

2026-12-13 · [制作计划](PVE_EXPANSION_PLAN_2026-12-12.md) · [P00 样本说明](P00_BASELINE_2026-12-12.md)

## 玩家与存档

使用主世界已有的 `destiny2_sanctuary_quests.dat`。每位玩家的 Accounts 记录按 Player UUID 隔离。单人保存到本世界，多人保存到对应服务器世界，换维度、死亡或换职业沿用原账户。未引入全局玩家目录或自动跨档合并。

| 概念 | 稳定键与保存位置 | 写入规则 |
|---|---|---|
| 装备实例 | 物品组件 armor_instance 中的 UUID，armor_data 保存实际属性，armor_appearance 保存显示款式 | 新生成的护甲分配 UUID。旧物品保持既有组件，缺实例号仍由现有工坊查询流程补齐。预览不生成随机实例 |
| 装备身份 | 按物品 ID、职业、套装标识与槽位核对，规范键为职业款式的注册 ID | 旧 armor_techsec_helmet 携带 hunter 时归入 destiny2mod:armor_techsec_hunter_helmet。旧栈不改名。体型、染色和当前幻化不参与身份 |
| 首获 | ArmorProgress.Acquired | 从真实玩家物品的发现流程登记。登录核对背包、有效装备和已存军械库。接收奖励时以背包实际入账为准 |
| 基础收藏 | ArmorProgress.Collection | 实物首获同时记入，之后不依赖实物。历史 discovered_items、已接任务、预览、待领、商人声望不推导永久外观或特殊资格 |
| 永久幻化 | ArmorProgress.Permanent | 同职业同部位共享男女体型。仅普通护甲可调用一次性解锁接口，扣料回调成功后写入，重复调用不再次扣料。艾达材料和实际应用留给后续阶段 |
| 专属发光 | ArmorProgress.Achievements | 独立成就 ID，永久保存，不随装备领取或幻化自动解锁。放逐的正式事件触发与开关尚未接入 |
| 特殊聚焦 | ArmorProgress.Focus | 来源 ID 与规范装备 ID 成对保存。需已有实物取得记录并由相应活动授予。普通池可直接选择，特殊池未开放 |
| 活动与成员 | 巡逻 Sites.Id、Tasks.Id、Owner、Site、Members、Counted 和圣所活动回执 | 复用已有 UUID。活动实例和站点分离，成员与已计数成员分别持久化。新公共事件波次和领地逻辑在 P02 实现 |
| 旧任务和声望 | Tasks.Id、Definition、ArmorSeed、Pending、CurrencyPaid；RankRewards、EarnedEquipment | 既有任务继续按旧种子和原承诺生成。缺种子沿用旧任务 UUID 规则。新接护甲任务额外固定 ArmorClass。已生成物品按原栈读取，绝不重抽或塞入聚焦队列 |
| 聚焦待领 | 每个账户的 FocusOrders 下按商人保存 Version、Id、Source、Price、Tier、Item | 已支付时锁定物品及属性，满包保留一笔未领订单，领取前不接受下一笔。同一订单再次领取不会扣款。物品定义暂缺时保留原始 NBT |

旧账户没有 ArmorProgress 时从空记录开始，现有实际物品可补登。Version 1 使用按字典序保存的字符串列表。未来版本的记录原样保留，旧逻辑不解锁其内容。普通幻化共享码导入与跨服务器授权留给后续阶段。

## 数据包作者

[单一战利品表](../src/main/resources/data/destiny2mod/loot_table/rewards/npc/armor.json) 为 `destiny2mod:rewards/npc/armor`。P01 提供 [萨瓦拉普通池标签](../src/main/resources/data/destiny2mod/tags/item/rewards/npc/zavala/regular.json)。每职业五个科技安保部位。直接在整合包的同名标签文件中追加已注册物品即可。

```json
{
  "replace": false,
  "values": ["example:scout_helmet"]
}
```

示例中的物品需来自自有 MOD。可选依赖用 `{"id":"example:scout_helmet","required":false}`。外部普通物品按原物品发放，不赋予 Armor 3.0 属性、职业、幻化或套装加成。现有 D2 护甲按职业筛选。标签决定成员，重复项去重，空池无可用交易。新增普通来源的标签路径须符合 `destiny2mod:rewards/npc/<商人>/regular`，并在同一战利品表新增独立池。仅向具备任务服务的商人展示，未绑定的特殊来源不会发布。

**可枚举格式**　每池 rolls 为 1，唯一入口为 expand=true 的 minecraft:tag，来源从标签路径解析。服务端在启动及数据包全量同步时，从已加载的战利品表和标签构建目录。基于同一份目录展示并结算，不遍历其他战利品表，不在每次交互时读取文件。不支持的条件、函数、权重或多入口结构会关闭该目录并记录错误，防止绕过限制。当前随机解码仅覆盖可枚举的合规普通池。

## 交易与页面

1. 玩家在 NPC 附近交谈，服务端核验存活状态、NPC 实体 ID、UUID、商人身份、维度和距离。日志页不能远程聚焦。
2. 每次打开页面创建独立会话。服务端报价绑定玩家、商人、职业、目录版本、阶级及一次性请求 UUID。客户端只能选择本次报价中的物品或随机解码，不能指定数值、价格或产物。
3. 确认时复查报价和余额。随机解码在职业筛选后等概率抽取。选定部位只生成一次属性。保存结果后扣款并尝试入包，领取和关闭重开都不重新随机。旧报价在重载、换职业、跨阶级、成功支付或关闭后失效。
4. **试调值**　普通池随机解码 500 微光，指定物品 1,000 微光。按当前有效光等和上限的较低者取值。低于 500 发 T1，500–999 发 T2，1,000 起发 T3，1,500、1,580 仍封顶 T3。仅供 P01 验证，未作为最终经济平衡。没有将奖励挂钩 PvP。
5. 在萨瓦拉的「聚焦破译」分类中，右键头盔图块进入「护甲」。按套装排布商品，Esc 返回。随机解码沿用声望奖励的先锋记忆水晶格。两种付费操作均在原商品格再次点选确认，不经过悬赏详情。

## 原版页面证据

[录像](E:/A1/剪辑_1,797,071,755,090.mp4) 在 00:06.7 展示右键详细信息，在 00:08.1 展示按套装分行的预览商人页。[本地资料](E:/destiny2mod-workspace/research/runs/p00-material-handoff-20261213/) 中，萨瓦拉 69482069 对应 80DFC359。护甲入口 2879441669 对应 812C4077，指向预览商人 439609089。此前查到的 Focused Decoding 4052393863 指向另一预览商人 1009334327，已从护甲接入依据中排除。

[萨瓦拉初版](P01_NATIVE_ARMOR_VENDOR_2026-12-13.md)与[多商人控件复查](P01_VENDOR_FOCUS_CONTROLS_2026-12-13.md) 列出了使用的资源、已验证操作和仍待核对的部分。

## 初版交易验证记录（改用原版入口之前）

| 检查 | 实测 |
|---|---|
| NeoForge GameTest | [最终运行日志][log] 中，destiny2mod_quests 的 13 个必测项全部通过。涵盖原有悬赏、声望、商人交互及 [新增 4 项](../src/gameTest/java/com/atlanticpho/destiny2mod/sanctuary/quest/ArmorFocusTests.java) |
| 兼容性 | 逐一校验 P00 的 11 个样本文件哈希。用游戏真实注册表读取其中 7 份巡逻／圣所 SavedData，往返保存 19 个站点、12 个任务、1 件萨瓦拉 T3 英勇泰坦护腿。另构造在途巡逻及三职业 × 五槽的旧通用科技安保 |
| 权限与交易 | 跨职业选择、余额不足、目录失效、满包多次请求、重读后同一实物领取、领后旧请求重放、随机解码、账户和世界隔离、永久记录写脏、价格阶级边界、外部物品去重与空池检查 |
| 离线检查 | [护甲与巡逻日志][offline] 包含 1,800 组生成／存读／成长链与 22 项巡逻检查 |
| 集成客户端 | 独立单人世界副本，实际点击萨瓦拉的头盔聚焦、外部测试物品和随机解码。10,000 → 9,000 → 8,000 → 7,500 微光。验证两件科技安保含指定头盔，外部物品已入包，待领队列为空。移除标签中的外部物品并实际重载数据包，已打开的页面移除该选项 |
| 测试夹具 | 测试源码在外部 probe 下，临时注册 example:scout_helmet。数据包在隔离世界内追加标签。第一次检查发现测试物品未带模型，补入测试专用模型和本地化后重跑。正式标签仅有 15 个科技安保 ID，未引入测试物品或新测试 JAR |
| 中间异常 | 一次读写比较发现集合顺序不稳定，已对 AnyOf、AllOf 和去重进度排序写出，并核对任务定义与完整 NBT。另一次并行构建时共享输出缺失 MOD 元数据，该次未加载 MOD，停止后重新核实输出并复跑。只采用加载成功且明确报告通过的结果 |

**复查入口**　[测试目录][run] 下有运行配置、客户端夹具、原始日志和校验脚本。初版客户端 [报告][report]、[商品目录][catalog]、[头盔确认][helmet]、[外部物品][external]、[解码确认][decode]。这些截图只记录改版前的交易验证，当前页面见上方接入记录。

**未测与后续**　没有进行真实双人联网、强制断电回滚、跨端重连或专用原版控件的视觉验收。重复请求防护基于当前会话、已封存订单及正常存档过程，玩家附件与世界 SavedData 没有跨文件崩溃事务。未测试正式特殊来源、艾达的实际扣料、专属发光和收藏共享码。未安装客户端发布包。

[run]: E:/destiny2mod-workspace/validation/runs/pve-p01-20261213
[log]: E:/destiny2mod-workspace/validation/runs/pve-p01-20261213/checked.log
[offline]: E:/destiny2mod-workspace/validation/runs/pve-p01-20261213/offline.log
[report]: E:/destiny2mod-workspace/validation/runs/pve-p01-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797092603717-report.json
[catalog]: E:/destiny2mod-workspace/validation/runs/pve-p01-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797092603717-focus-catalog.png
[helmet]: E:/destiny2mod-workspace/validation/runs/pve-p01-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797092603717-focus-helmet.png
[external]: E:/destiny2mod-workspace/validation/runs/pve-p01-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797092603717-external-tagged-item.png
[decode]: E:/destiny2mod-workspace/validation/runs/pve-p01-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797092603717-focus-decode.png
