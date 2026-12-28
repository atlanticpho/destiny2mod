# P01-2c ｜ 商人购买、费用和聚焦页过渡

2026-12-13 · [制作计划](PVE_EXPANSION_PLAN_2026-12-12.md) · [商人目录与隐藏规则](P01_VENDOR_FOCUS_CONTROLS_2026-12-13.md)

## 原版包体核对

使用本机 Destiny 2 安装目录的 packages，重新读取商人索引、显示表、商品格、预览页、提示模板、字符串及关联物品。11 个关键文件与已有提取件逐字节一致。[对应结果][match]、[字段检查][raw]及[生成脚本](../tools/sanctuary/prepare_focus_state.py)可供复核。

| 核对对象 | 实测与边界 |
|---|---|
| 商品行动字段 | 从 80AA2000 定位 80DFC359、80DFCB1C、80DFCB1D。80804EB9 每条 184 字节。将类别、动作标记和时长分别与本机商人清单的同序字段核对，萨瓦拉 64 条、护甲 525 条、武器 162 条全部匹配。萨瓦拉第 52、53 号行时长均为 4 秒，其他行时长均为 0 |
| 科技安保 | 护甲商人 439609089 的第 3 组有 75 条记录，覆盖 15 个物品哈希。动作时长均为 0。这说明条目不另设时长。通用购买输入仍可能由运行时决定 |
| 输入提示 | 80A5E005 的 Purchase 文本 1FB27DE9 引用 C91F0CB2。两个 Confirm 文本分别引用 CC517DBE、CED69A4E。在[已检查的 386 个本地界面依赖][links]中未追到这些输入与本商品之间的直接绑定。不能据此认定单击、长按或二次确认是原版规则 |
| 费用 | 科技安保各行有两条费用引用。本地清单关联先锋记忆水晶 835088240 和微光 3159615086。本机包体分别解析到 80E0FDFA 和 80E06218。未从静态数据确认当前账号实际费率。MOD 沿用指定 1,000 微光、随机 500 微光，未加入额外扣费 |
| 余额样式 | 80A9F6A4 的 4736 分支选择 407978BA 和 8589BCEC。读取字符串数据 80BD0D54 的首个占位符样式，余额充足时为 #57BF5C，短缺时为 #BF5757。分隔符和应付数量沿用原色。录像 02:42.5 的班西费用行与此相符 |
| 页面过渡 | 80C0E4AA 层级指向 80C0E4A9。4197 为标题容器，4221 为说明容器。869E4B9F 初始化为透明，B5FE16A5 使用 80A9F491 曲线分别在 170 毫秒到达不透明。只接入这两个可追溯的轨道 |

## 长按聚焦与兑换条件

用户确认聚焦通过长按获取，未单独设定动作时长时按通用填充轨道的 1,000 毫秒执行。该规则适用于当前指定聚焦和随机解码。短按、连续点击、提前松开、移出、换页、报价刷新、切走窗口和关闭页面均不得触发兑换。进度由当前界面的一次按压持有，填满时释放按压并发送一次交易。已付款待领的装备沿用直接领取。

### 控件来源

从本机包体复核商人界面 80C0E3C1、商品格 80A9F583、提示框 80A9F799、主堆栈 80A9F72A、操作栏 80A9F72B、背景 80A9F4F4 与已有界面图的哈希。[提取记录及轨道][holddata]保留来源，构建前运行[资源准备脚本](../tools/sanctuary/prepare_focus_state.py)时将 `--package` 指向[本轮目录][holdrun]。

| 绑定 | 实现和证据边界 |
|---|---|
| 主堆栈到操作栏 | 节点 3386 的端口 2053 连接 5125。费用和操作栏共享父节点 4829。5125 的字段 16 至 19 控制可见性、进度和配色。商品格里的 770 是另一项独立的物品进度控件 |
| 填充 | 80A9F72B 本地节点 160 对应 5131。其子节点 5135 在事件 5EC663C9 中按曲线 80A9F491 将宽度从 0 增至 510，设计高度 39，时间轴 1,000 毫秒。用户指定此轨道作为通用计时依据。未独立测得线上购买的实际倍率 |
| 透明度 | 事件 F463098E 分别对 5134 和 5135 循环播放 0.4、0.8、0.4，后两段各 250 毫秒。循环不参与发货判断 |
| 配色 | 5132 的内嵌表 80803C7F 经 5133 给出两组颜色。获取使用第二组蓝色。原版运行时字段 19 对本商品的具体取值尚未独立验证 |
| 资源与实例 | 轨道、尺寸及颜色在资源准备阶段解析，复用 NativeSubclassTransitions 和已有白色位图。只在按住期间显示这一行，不新增文字 |

### 科技安保兑换核对

- 原版护甲商人 439609089 的第 3 组含索引 225 至 299，15 个物品哈希共 75 行。两项费用在本地中文商人清单中分别为先锋记忆水晶 835088240、微光 3159615086，两个数量字段均为 1。包体 80DFCB1C 对应的两个费用槽为 0xFFFF，无法据此推断玩家在线结算时的金额。
- 该组没有引用收藏解锁的失败索引，许可哈希和最低、最高等级字段均为 0。第 0 组引用了收藏限制，不把这一条件套给第 3 组。静态表不足以排除在线账号条件。
- 用户决定本轮保持现有扣费。指定聚焦 1,000 微光，随机解码 500 微光。未引入先锋记忆水晶余额、额外扣款或首获门槛。这次核实的第 3 组条件仅对应指定商品。

2026-12-15 费用更新见[任务系统的直接领取与聚焦规则](SANCTUARY_TASK_SYSTEM_IMPLEMENTATION_2026-12-02.md)。指定聚焦本轮测试消耗对应商人 1 枚光球和 1,000 微光。下方记录描述 12 月 13 日的测试版本。

### 长按实机记录

[指定聚焦对照](E:/destiny2mod-workspace/validation/runs/pve-focus-hold-20261213/purchase-states.png) · [随机解码对照](E:/destiny2mod-workspace/validation/runs/pve-focus-hold-20261213/decode-states.png) · [12 帧实机报告](E:/destiny2mod-workspace/validation/runs/pve-focus-hold-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797098767335-report.json) · [构建日志](E:/destiny2mod-workspace/validation/runs/pve-focus-hold-20261213/check.log)

- 13 项服务端 GameTest 通过。隔离单人客户端以泰坦访问萨瓦拉。999 微光不能启动指定聚焦。1,000 微光时双击、直接调用按钮、提前松开、拖出再移回均未扣费。长按过程中刷新至 10,000 微光后本次操作取消。
- 重新长按，满 1,000 毫秒后无需松开即扣至 9,000。保持按住超过下一周期未重复扣款。随机解码双击无效，长按后余额 8,500。服务端检查共两件装备，含指定头盔。两次交易的消息字段均为空。
- 像素检查确认进度行仅出现在按住期间。多人、切出窗口、其他职业和其他商人本轮未实测。未安装测试 JAR。

[holdrun]: E:/destiny2mod-workspace/validation/runs/pve-focus-hold-20261213
[holddata]: E:/destiny2mod-workspace/validation/runs/pve-focus-hold-20261213/verified.json

## MOD 行为

聚焦界面只使用有原版依据的提示。入口说明直接取本地中文商人定义的首段，原文为空时留空。护甲的第二段写有当前 MOD 不支持的 5 阶上限，暂不显示。商品保留名称、类型、实际阶级和费用，余额通过费用行颜色区分。选择、扣费、解码和待领取均不附加操作说明或交易消息。

仍以服务端实时商品、资格及余额为准。余额不足时商品可查看，不能选中付款。余额变化沿现有钱包写入通知更新打开的商人页面，刷新时清除旧的购买选择。当前沿用上文的长按获取规则，待领物品不重复扣费。没有引入新页面或额外确认按钮。

费用格式和动画轨道由构建前的资源准备脚本生成。运行时在资源重载阶段读取，界面实例只持有自己的进度和选择状态。运行脚本时 `--package` 指向[此次本地提取和验证目录][run]，`--research` 指向[既有控件研究目录](E:/destiny2mod-workspace/research/runs/sanctuary-native-dispatch-20261203)。重建商人控件或学习提示后需再次运行该脚本。

## 旧版二次确认验证记录

移除自写提示后，服务端 13 项测试通过。萨瓦拉单人实机记录 11 帧，余额恰好足够时，悬停与选中后的商品提示框逐像素一致。指定购买和随机解码均未返回额外提示。其余商人仅核对入口配置。

[移除提示后的费用对照](E:/destiny2mod-workspace/validation/runs/pve-focus-text-20261213/cost-states.png) · [入口及随机解码](E:/destiny2mod-workspace/validation/runs/pve-focus-text-20261213/entry-states.png) · [实机报告](E:/destiny2mod-workspace/validation/runs/pve-focus-text-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797097817301-report.json)

### 移除提示前的验证记录

[费用对照][cost] · [11 帧实机报告][evidence] · [测试日志][test]

- 服务端 13 项 GameTest 通过。单人隔离存档使用泰坦，萨瓦拉的五件护甲仍为唯一一页。
- 余额 999 时禁止确认，补至 1,000 时可以选择。选中后将测试余额设为 10,000，旧选择被清除。再次选择并确认后剩余 9,000，随机解码后剩余 8,500。服务端核实背包共两件，含指定头盔。
- 11 个采样点的镜头位置、方向和视野一致，关闭商人后释放会话。验证的是 MOD 镜头生命周期。原版过渡的逐帧对应、具体购买手势、默认按住时长、线上扣费数量和多人实机仍未验证。没有安装测试 JAR。

[run]: E:/destiny2mod-workspace/validation/runs/pve-focus-input-20261213
[raw]: E:/destiny2mod-workspace/validation/runs/pve-focus-input-20261213/verified.json
[links]: E:/destiny2mod-workspace/validation/runs/pve-focus-input-20261213/input-links.json
[match]: E:/destiny2mod-workspace/validation/runs/pve-focus-input-20261213/match.json
[cost]: E:/destiny2mod-workspace/validation/runs/pve-focus-input-20261213/cost-states.png
[evidence]: E:/destiny2mod-workspace/validation/runs/pve-focus-input-20261213/sanctuary-vendor-smoke/vendor-evidence/sanctuary-vendor-1797097059761-report.json
[test]: E:/destiny2mod-workspace/validation/runs/pve-focus-input-20261213/check.log
