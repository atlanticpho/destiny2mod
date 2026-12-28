# P01 ｜ 萨瓦拉的护甲聚焦控件

2026-12-13 · [制作计划](PVE_EXPANSION_PLAN_2026-12-12.md) · [交易与存档](P01_ARMOR_AND_FOCUS_2026-12-13.md)

> **初版记录**　这里的单套截图和控件检查范围已由[多商人聚焦复查](P01_VENDOR_FOCUS_CONTROLS_2026-12-13.md)更新。当前仅显示已接入商品，科技安保直接显示在萨瓦拉护甲首页。

## 对照与接入

[玩家录像](E:/A1/剪辑_1,797,071,755,090.mp4) 约 00:06.7 的「聚焦破译」使用横向头盔图块，右键查看详细信息。约 00:08.1 的「护甲」页按套装分行，每行从头盔到职业物品。当前萨瓦拉普通池仅有科技安保，显示当前职业的五件装备。录像中其他套装未加入奖励池。

| 位置 | 依据 | MOD 行为 |
|---|---|---|
| 商人首页 | 萨瓦拉 69482069，护甲 2879441669，预览商人 439609089 | 原导航格显示 [80DFF2AA](../src/main/resources/assets/destiny2mod/textures/gui/sprites/sanctuary/native/80dff2aa.png) 原图，246 × 108。右键进入，保留左键兼容 |
| 护甲页 | 80C0E4AA → 80C0E4A9，背景 80A9F5F9 | 复用现有商人预览页与返回控件，Esc 回到商人。按套装、部位排序 |
| 商品及翻页 | 商品格 80A9F583，翻页 80A9F800 | 商品数据由 ArmorOffers 单独提供，悬赏 Entries 继续走原流程。多行时按预览页内容区计算容量 |
| 费用与领取 | 复用现有商人提示及 80C0E3C2 价格行 | 同一商品格首次选中，再次点击扣款。待领物品直接领取。移除独立确认按钮 |
| 随机解码 | 声望奖励的先锋记忆水晶位置 | 沿用 MOD 随机解码规则，在记忆水晶格操作 |

[路由](../src/main/resources/assets/destiny2mod/sanctuary/armor_navigation.json) 在资源准备阶段读取并检查商人、图块和奖励图绑定。当前屏幕持有翻页与确认状态。资源版本更新时重新绑定，服务端刷新报价时清空上一次选择。贴图来自本地包，录像仅用于对照。

## 复查

- [自动化报告][report] · [商人首页][home] · [护甲页][armor] · [商品提示][tip] · [扣款后][paid]
- [运行目录][run] 保留隔离存档副本、测试夹具、原版参考帧和日志。第二轮见 checked.log。服务端 13 项 GameTest 通过。
- 客户端通过真实 NPC 交互，右键打开护甲页，首次选择头盔余额保持 10,000 微光，确认后 9,000。Esc 返回，随机解码后 8,500。服务端核实两件科技安保入包，包含指定头盔。
- 验证范围限于隔离单人客户端与服务端测试。录像未显示购买过程。同格二次点击、记忆水晶的随机解码绑定、T3 上限与价格均为 MOD 现有规则或适配选择。尚未核实原版购买确认事件、完整 CUI 状态及转场镜头。单套数据未实测多页翻动。

[run]: E:/destiny2mod-workspace/validation/runs/pve-native-focus-20261213
[home]: E:/destiny2mod-workspace/validation/runs/pve-native-focus-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797094077379-01-zavala.png
[armor]: E:/destiny2mod-workspace/validation/runs/pve-native-focus-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797094077379-02-armor.png
[tip]: E:/destiny2mod-workspace/validation/runs/pve-native-focus-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797094077379-03-tooltip.png
[paid]: E:/destiny2mod-workspace/validation/runs/pve-native-focus-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797094077379-04-purchased.png
[report]: E:/destiny2mod-workspace/validation/runs/pve-native-focus-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797094077379-report.json
