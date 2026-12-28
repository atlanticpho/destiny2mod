# Solar Grenade 2216698406 原命名输入追踪

本轮只做 245048 原始资源及当前 EXE 的静态研究。没有执行原生 VM、GL、Minecraft、单层效果测试，没有改生产资源或 QA 源码。整技能仍未达到测试条件。

2026-10-14 更新：下文按研究批次保留历史。当前 source-only 结果已扩至 12 graphs / 173 channels、52 条实际 sequence 绑定及 175 个组；A77F 本次基础施放的三条 parent811 输入已完成 owned 调用固定点审查。最新结论及收据在文末，替代旧批次中同一边的“仍未闭合”状态。未注册候选 Java 的保存与原技能生产接入、运行时验收是不同状态。

主回执：`art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/solar_grenade_named_inputs_closure_run4/receipt.json`，SHA256 `c03be9694bffa8cc55015af5ce321ef5f302f8c16be1e494c19d454b77b7beff`。生成工具为 `tools/destiny_skill_assets/latest/close_solar_grenade_named_inputs.py`。回执包含 8 个资源快照、源提取 provenance、当前方法注册、原函数字节 SHA，以及仅静态生成、未执行的表达式和 MC 适配候选。旧 run1/2/3 保留当时未闭合边界，不能代替 run4。

当前 EXE 版本为 `245048.26.10.05.2202.v500_live.main`，EXE SHA256 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`。静态 mapped image SHA256 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`；该图像是部分离线 bootstrap，运行时全局的零不能当作原引擎初始化值。

## 已闭合：D2163A00 的原 getter 与实际写者

`80A5A74D` 的真实 binding 表项 `2544` 将 `80C34750:808095B0@1900` 接到所属组件 `80C3474B:808098D2@24B8`。接口引用 handle 为 `2380`，其 reciprocal 指向 native instance row `A60`，schema 为 `8080364D` / `8080381D`。

原 accessor `80C36ABF` 明确是 `8080364D:41`。其当前提取 receipt 标记版本 245048、package `w64_sr_sandbox_021b_4.pkg`、entry 2751，BIN SHA256 `8a1f275babd196007628bb800f4e3869f3eabb1e60da880d6a95cdd59fa93507`。

当前 native 方法表将 selector 41 接到 `6646F0`：它调用 `661A10`，以全局 `2A7F120` 指向的 descriptor `143EB7FD0` 检查 `80803657` 状态对象，再读取同对象 `+124`，broadcast 四 lane。返回布尔值由该标量是否大于零决定。

当前 `8080364D` method 30 是 `664410`，它解析同一个状态对象并把原 `xmm1 dt`、原 phase 枚举和 action 对象交给 `1807FE0`。后者仅在 phase 枚举 `4` 且状态 `+120` 激活时，于 `180816E/180817F` 执行 `+124 += dt`，并更新 `+50` 的原 timer。未激活时还需 `+20` timer 条件满足，才调用 `665D50` 激活 `+120`。

清零写者至少有 `65EDA5`、`664BDE`、`665EB7`。这条链闭合的是原 charge duration getter 和写入行为；phase 4、原 timer 与 Minecraft 动作阶段的等价映射仍需完整技能接入时保留，不能直接宣称 MC 按键经过时间等于原激活时长。

## 已闭合：B0A4D3F0 初始化、事件赋值与原 setter

`80A5A74D` binding `3272` 将 `34750:808095B0@1AA0` 接到 `80A5A672:808098D2@890`。引用 handle `880` 指向 native instance row `300`，schema 是 `8080875C` / `8080875D`；accessor `80C3A6A3` 指向 selector 1。

当前 initializer `1649C30` 把原 definition `+40` 的四个 `1` 拷到 instance `+20`，即源文件 `8C0 → 320`。当前 getter `16CADA0` 读取该 instance `+20`。它属于 `80808760` 参数组件的 secondary 数组，准确索引为 `5`。

这不是永久常量。`80A5A74B` root definition `1C18` 的 `+B8` 字段引用 11 项 typed `8080384B` 表。其基类 `80803833` 对该字段的声明是 `F316AC51 / 8080384A`。第 3 项 `3E90` 是 `(B0A4D3F0, 1.0, 0.6000000238418579, mode=0)`。相邻 `80803865` 不拥有这张表，已通过原 pointer 排除空间相邻的误归属。

typed `8080386B` node 5 位于 `1E38`，事件 hash / namespace 是 `F6F1C6C2 / 811C9DC5`；`+18` 是 signed 条件 byte `-1`、`+1C` 是 DWORD 状态槽索引 `1`、`+20` 是另一个 byte `FF`。这三个字段不是三个阶段枚举。其 `+30` pointer 指到 `2790` 的 `80803849`，原 range 为 `(2,2)`，覆盖 B0 行。

当前 `2C6B30` 消费 root `+B8`，逐项按 key 调 `8D800` 查询本地参数索引，未找到才走全局参数 fallback。`2C60E0` 通过全局 `2A7E4F8 → 143EB4CB0` 识别 `80803849` 事件。mode 0 在 `2C6738` 分支、`2C6752` 读取 row `+8`，broadcast 该值后调用 `8D920`。非零 mode 才先加当前参数值。

`8D920` 保留原 authority bit 检查；通过后 `8D3B0` 写同一参数值，secondary 值逐 lane 夹在原 `[-100,100]` 范围，移除该索引尚在排队的插值，再发 dirty。不能省略 authority、把参数组件共享到所有技能，或把它合并成某个全局常量。

row `+4=1.0` 的实际 baseline 用途也已找到：`366D` 继承的 `80803832` selector 1 当前注册到 `2C6D70`。该回调清节点状态，调用 `2C6B30` 重建参数索引，再在 `2C6F8E` 读取 row `+4`，broadcast 后于 `2C6FA3` 通过同一个本地 setter 恢复 baseline；全局参数走 `29C410`。因此应保存“原初始化/状态重置为 1、特定 3849 事件赋 0.6”两条独立路径。

仍待闭合的是 node 5 的原父事件调度、MC 触发映射，以及运行时选择所属参数组件的完整生命周期。当前回执保留原 hash 与 raw flags，没有用猜测的动作名字替换。

node 5 的 range `(2,2)` 还覆盖 row 2 `F6F1C6C2`，原 `(baseline=0,event=1,mode=0)`。该节点一次将 F6 设为 1、B0 设为 0.6；reset 将 F6 恢复为 0、B0 恢复为 1。F6 的实际 binding 是 A74D `C58`：`34750:95B0@1A60 → A672:98D2@750 /80C3A6A3`，并非凭 hash 把它当作某个已知星相或 MC 动作。

同表 row 9 `3EF0` 是 `(3C7695DB, baseline=0,event=1,mode=0)`。node 32 `2420` 的原事件身份为 `3C7695DB /811C9DC5`，其条件 byte / DWORD 状态槽 / 另 byte 也分别是 `-1 /1 /FF`。其 `+30` 指到 `3748` 的 `3849`，range `(9,1)` 仅覆盖这行。当前原消费者和 reset 路径与 B0 相同；若本地 `8D800` 未找到，则 `DC0D20` 经所属 actor 的 `95CE` graph 接口查询 import index，`29C410` 经同接口写入。此前“registry”的笼统措辞已由后文实际 `2C6010/DECF0/A7FD` 链纠正，不能误写成世界共享参数或未知外部 parent。3C 的实际事件调度仍需继续闭合。

## 已闭合：72AC5D68 的 opcode 04

`34750` 的该行 bytecode 是 `4a004a010429002a2a290045002a29004c00`，输入依次为 `D2163A00`、`B0A4D3F0`，没有附加 interpolator。原始五组 spline constants 在回执逐位保留。

当前 object VM opcode 04 handler 是 `443A24`。正常分支按 lane 执行前值除以栈顶值；判定条件是 `max(-denominator, denominator) > float32(1e-19)`。极小分母分支用原 bit mask 选择分子符号，再乘正无穷。零和 NaN 行为不能擅自改成零 fallback。

该操作依赖的原全局初始化已从 immutable source 与原 copy leaf 核实：

| initializer | immutable source | runtime target | 原值 |
| --- | --- | --- | --- |
| `397E0` | `21DE1D0` | `302F980` | 四 lane `-1.0` |
| `398B0` | `21DE310` | `302F910` | 四 lane `9.999999682655225e-20` |
| `39820` | `21D61F0` | `302F9C0` | 四 lane `0.5` |

最后一项已同步给几何研究，用于原 quaternion 相关数学。全部为静态指令与常量读取，没有运行 initializer。

## 已闭合的 FF 源表达式、接口与 optional parent 行为

`35726` 的 `D2163A00 / FF04497C / 72AC5D68` 都导入 `811C9DC5` 父 namespace。`34750` 有 D216 和 72AC 的本地 export，缺少 FF。这个事实不能推出原值应该填零。

当前建立链接路径为 `E0E10 → E2D30 / E17A0 → E08F0`。`E17A0` 读取候选 parent definition `+168` 本地表，按 child 的 parent-entry key 搜索，命中后连接；`E0E10` 还沿 peer 表和 ancestor 链继续查找。`E1AA0 / E1480 / E21E0` 涉及断开和清理，不能仅凭链遍历把它误作初始化绑定证明。

最新独立回执为 `solar_grenade_ff_source_interface_closure_run2/receipt.json`，SHA256 `f5c817120cb25cea80e939e1c363e0d7c3aea015d108ad29984feba0c6c56d16`。工具是 `tools/destiny_skill_assets/latest/close_solar_grenade_ff_source_interface.py`。原源码、锁源提取日志、当前 native 方法注册、逐条指令和原 immutable initializer 均保留；没有执行原代码、VM、GL、MC 或单层效果测试。

声明的 secondary pattern `80C372C1` 实际拥有 `80C333C5`。生命周期研究已补出 `668E60 →180A360` 将原 `381D+80` 复制到 `main+D20+150 =main+E70` 的 writer；不能再把 constructor 的 `-1` 哨兵当作该原 pattern 缺失的证据。它仍须经过真实 secondary admission 条件。重新按完整 namespace 表解码后，`333C5` 的 FF 是 **local export**，不是 parent import：index `1`、row `B10`，bytecode `42004c00`，原常量四个 `1`；插值器位于 `EF8`，schema `808095B8`、mode `3`、state index `1`、初始四个 `0`、acceleration `4`，reset-opposing-velocity 字节为 `0`。当前原 `D5290` 的 mode dispatch table `D58A0` 将 mode 3 指到 `D54BB`，`D5524` 读取原 `+1C` acceleration，`D5558` 调当前 `2309C0`。没有跳过原插值状态或把输出直接设成常量 1。`333C5` 真正的 parent 项是 namespace `5F6317D5` 下的 72AC、D216 和 E729 别名。

此前“333C5 的 FF 也是父导入”的文字汇总有误；本段以实际源 row 与 namespace 表纠正。旧回执仍保留供审计，最新回执明确断言 FF 在 `333C5` 是 local、在 `35726` 是 parent。

此外锁源解出 Solar 所在 `012D / 021A / 021B` 三包的 `3292` 个 generic 组件（18,720,455 字节）和 `1154` 个 wrapper（6,798,008 字节），全部提取成功。FF 的共享 native 接口确实存在于 `80802960` 定义：比较 owner Healing `80A5A7F8` binding `B30` 将 graph `80C35DA4@F70` 接到 `80A5A7C4` interface `630`。FF key 在 interface `+20 =650`，accessor 在 `638 =80C3A1AA`，对应 `80802D47` selector `14`、当前 getter `B98D0`。getter 先输出零，仅 `+16E` 非零且 `B7BC0` 接受原 target handle 时广播 `+164`；当前 `B7CA0 / BA7B0` 通过目标位置与当前位置 XYZ 差的原长度运算写该字段。相邻 `80C3A1AB` selector `15` 读取 `+160` 累计状态，已明确排除。此比较 owner 用于解原 ABI，不能当作 Solar owner。

`35726` 的原 source instance `95B1@560` 的值数组 `+50/+58` 有 12 项，FF index `9` 的真实 source vector 位于 `9A0`，16 字节全零；其 parent link row 初值为四个 `FFFFFFFF`。`E17A0` 查询 `E3450` 失败时，`E1941` 直接跳 `E1953`，跳过 `E08F0 / E0710`，不会制造新值。`35726` 的 FF 没有 bytecode 和 interpolator，`E3560` 在 `E395B` 读取保留值，再按原 `[-1e9,1e9]` 范围夹值。该范围从 `3BEC0` 的 immutable `21E21C0` 与 `3BED0` 的负值 initializer 静态核实，未使用 partial bootstrap 的零全局值。因此 **未连接 provider 时保留源码零是原行为**。

断开已连接 parent 时也有明确原恢复路径：`E1480` 沿 definition 的 reciprocal reference 解析原 template instance，`E16D7` 读取 template 的值数组，`E16FD → E0710` 恢复该 source vector。不能把“首次未绑定保留初值”和“已绑定后取消恢复原 template”合并成永久零。

仍未闭合的是 `372C1 / 333C5` 的 local FF export 是否通过实际 phase/actor scope 成为 `A77F / 35726` 的祖先或 peer provider。当前已证明源表达式、原消费者和无 provider 分支，尚未证明这个运行时 scope 连接的选择结果；不会以场地半径、碰撞距离或固定零覆盖这项选择。

本报告不构成整技能完成、原版 GPU 一致或运行时验收凭证。

## 原 sequence kind6 分组的真实输入

独立回执 `solar_grenade_group_named_inputs_closure_run1/receipt.json` 的 SHA256 为 `a25f3c4345a452aff38c477b0750c7f0c9bfe1d476f7a79f15f8fd71aa7d4323`，由 `close_solar_grenade_group_named_inputs.py` 只读生成。

| 原 sequence / group | `+40` 下界 | `+44` 不含上界 | `+48` binding index | `+4C` alias | `+50/+51` |
| --- | ---: | ---: | ---: | --- | --- |
| `3474F /3 @5888` | `0.5001000166` | `maxFloat` | `1` | `3C7695DB` | `0/0` |
| `35721 /1 @4704` | `-0.0001` | `0.9998999834` | `0` | `1AACA139` | `0/0` |

两项的原 `+1F` 都是 `FF`，因此当前 kind6 consumer 直接使用所绑定 vec4。第一项通过 A74D `670` 的实际 binding 接到 `34750` 的 parent `3C7695DB`；第二项通过 A77F `580` 接到 `35726` 的 external `1AACA139`。

`1AACA139` 的实际来源是 A77F `820` binding：`35726:95B0@D70 → A754:98D2@1278 /80C3A895`。锁源 accessor 为 `80802DCC` selector `24`，当前注册到 `BDE350`。它只检查第一个 current target：要求 owner `+220` count 非零、target `+160` flags bit 13 已置位，且 target `+19C` 标量大于 target `+30` position 的 z，成立时输出四个 1 并成功返回；否则输出四个 0 并返回 false。尚未给这组 target 状态强加人类阶段名称。它与 FF04497C 是不同输入。

## 实际 scope 写者与动作事件入口

新回执 `solar_grenade_scope_event_routes_closure_run3/receipt.json`，SHA256 `88925a694008b2cabb393d171de7b91f82794733d671e6ada1a78b50cd14473a`，由 `close_solar_grenade_scope_event_routes.py` 读取 9 个源快照和当前原指令生成。run1/2 是静态断言拼写纠正前的未完成目录，不是成功回执。没有执行原代码或效果测试。

`DAB10` 是真正的命名 scope 接线入口。它将 actor A/B 分别经 `D78D0` 的 `95CE` 接口解析为 graph，调用 `E3BD0` 写入以 namespace 为 key 的 peer record，并维护 `+B0/+B4` 反向链。`E2D30` 对 parent namespace 精确匹配；`811C9DC5` 不是任意 namespace 的 wildcard。当前原 `E29F0` 还保留容量检查和 namespace 重复检查。

主创建 `661FA0@66279F` 的接线分支受所选 generic `381D` definition `+15` 控制。Solar 的实际 `364D@A60 ↔381D@2380` 中 `+15` 原字节为零，因此该分支被跳过。它与单独的 `main+D20` phase runtime 不同，不能拿另一份 `365C +15=FF` 的声明替换。

后续 `2DCC` 更新 `BDD7E0` 在 `BDD846` 从当前 entity record `+3C` 读取另一个 actor ID，非 `-1` 时在 `BDDD3E` 调用 `DAB10(current actor,811C9DC5,other actor,5F6317D5)`。这条接线独立于主创建的 gate；但 namespace `5F6317D5` 本身不匹配 `35726` 的 parent `811C9DC5`。`17BF410` 的 secondary 创建后接线使用 `DAB10(owner actor,5F6317D5,created actor,8A6E000D)`，只在对应 secondary 真实选择并创建后成立。

`E3D80` 的自动连接只枚举同 actor 的其他 `95CE` graph，跳过自身 component。其 `E40C0` leaf 按 definition `+198/+19A` 的 optional parent range 调 `E17A0`；`34750` 的原范围为 `0..11`、`35726` 为 `0..3`、`333C5` 为 `-1/-1`。这证明自动连接的范围，尚不证明 A77F 同 actor 中存在第二个 graph 提供者。A77F 目前实际 owned graph 只有 `35726`。

上述 namespace 全局 `28957F0=5F6317D5`、`2891E74=8A6E000D` 来自 SHA 锁定的已解密 mapped `.data`，并通过真实 source namespace 和调用参数互证。安装 EXE 的 raw `.data` 仍是保护字节，不能与已解密值直接比较，也不能因此声称源漂移；未初始化 BSS 全零仍不能推原默认。

动作事件入口也已找到实际 source binding：A74D `360` 将 `3474B:9A9F@22E0` 接到 `A74B:3883@1C60`。前者 reciprocal runtime 是 `930`，后者 accessor `80C36A9F` 明确声明 `3883/3882` 接口，12 项 `3832` selector 顺序为 `[1,2,3,4,5,10,11,6,7,8,9,12]`。

当前 main `B040C0` 遍历实际传入 taglist：先以 `6D2F30` 调接口 slot 1，即 `3832:2 /2C5590` 的条件状态查询；再按原次数以 `6D2F70` 调 slot 2，即 `3832:3 /2C5B90` 的事件应用。后者先比较 node key；`+18` 为非负时才检查 `+1C` 状态槽，`-1` 无此条件。原 namespace、查询/应用两遍顺序、事件次数和 receiver 的生命周期均不能用“每 tick 自行设置 F6”替换。仍待证明实际 taglist 何时包含 F6 或 3C。

截至 scope/event run3，这一批原命名输入剩余边为以下三组，均为本技能实际消费项；后文新增的 AD9E 实际 owned 分支及创建上下文继续扩展同一整技能清单，不能把这三项或旧 32 粒子清单当作穷尽：

- `35726 /parent811` 的实际 actor scope 提供者选择：`42771EB3 /72AC5D68 /D2163A00 /FF04497C` 共用一条缺边。前 3 项在 `34750` 的生产与 export 已有证据，但 export 存在不等于 field 已连接。
- `34750 /parent811 /3C7695DB` 的实际 provider/export 连接；A74B 的 actor-scoped 3849 参数写者已找到。
- A74B node 5 /32 的实际 taglist 触发：`F6F1C6C2 /3C7695DB`；源事件身份、条件字段、接收接口、赋值和 reset 已闭合，输入 tag 的实际生产尚未闭合。

这份回执不改变整技能未完成、未测试的状态。

## 实际 taglist 构造与 reset 调用者

新增 `solar_grenade_action_taglist_closure_run1/receipt.json`，SHA256 `05f50a97353fcc02775ae1060ce8df5f061901bc0d7f6b1f69371d94e511cfda`，由 `close_solar_grenade_action_taglist.py` 生成。它保留 8 个实际源快照、原方法注册、逐条指令断言、9 个完整函数和 3 个有界 leaf。此次另以版本锁新提取 A74D 的 19 个实际 main accessor，全部成功；提取收据在 `solar_grenade_action_tags_source_run2/raw`。

实际 public 调用从 A74D `1AF8 →3474B@20E8 /80C38CFC` 闭合：`2E35/2E60` 的 ordinal 19 是 `2E05:35 /B03920`。`B0A430@B0AD3F →6D2760` 正调用这个槽，传入旧 configuration 的 `RDX+1470+i*98` 和新 configuration 的 `R8+1470+i*98`。`B03920` 保留新列表，在旧列表的 key 已不在新列表时调用 `6D2EF0` stop，随后 `B03CD3 →AFE2B0` 取自己的 private interface，`B03CDE →6D1D20` 以新列表进行 reset。

private source 路径也已确证：A74D `1670 →3474B@2108 /80C38CFD`；`2108 =3647 definition1D30 +3D8`，其原 relative owner 返回本 definition。`2E07/2E06` ordinal 17 是 `3648:4 /668B70`，由此进入已闭合的 `660130 /B040C0`。`AFE2B0` 在此解析的是 private `2E06` 自接口；main `870` 的 `9A9F` action bundle 和 `8A0/8A8/8B0` 私有缓存是另一路，不再将两者混称。

`6D1D20` 是按接口 slot 17 跳转的通用 veneer，其他 caller 可在 `2E60` 上调用 bool 方法；必须结合本技能实际 `38CFD` 才能认定它调用 `668B70`。旧 ability-manager `update_actions /B0B0D0 →6D24F0` 实为 `2E60` ordinal 11、`2E05:27 /B02E10` 的控制输入处理，不能接作 modifier taglist。

生产端 `1924900@1925129 →57F550` 从 selected source slot `+4` 读 16 个 local keys，并从 source configuration `+8D0` 读 32 个 shared keys。`2C7280` 只接纳实际 modifier definition 中存在的 node key，最多 16 个不同 key；新 key 写原次数 1 和 node 的条件次数字节，重复 key 递增原次数。这些结果写入 `3905+1470+i*98`，其布局为 pattern reference `+0`、selector byte `+10`、count `+14`、8 字节 key/count/conditional-count entries `+18`。因此剩余事件边已缩为上述原 local/shared keys 的写者与选择条件。

实际 Solar item `80DE111A@1112` 的非默认 local parameter 是 `12FD5473`，selector byte 为 24；原 selector table `80AA2145@720` 的第一 DWORD 为 `D45542F0`，第二 DWORD `5D19BA7E` 通过真实 lookup 指到 A74D。全局 authored `80C0D76F` 的第 45 行也有第一 DWORD `D45542F0`，但第二 DWORD 是不同的 `7EDE3222`；其 modifiers 包含 F6。此处保留为**第一 DWORD 相等的候选**，尚未证明该 authored key 的原消费者和本次实例选择，不将它写成已触发 F6。109 行的真实 modifier 数组中没有 3C；此有限范围不能排除动态写者。

另在 `solar_grenade_action_tags_source_run3/0161DBC0_complete_leaf.asm` 保存 current 原 constructor `161DBC0..161DE3A`：它显式将 17 个 slot 的 16 local keys 和 `7642+4D8..554` 的 32 shared keys 初始化为 `811C9DC5`。该 constructor 之后 `10B3960` 仍拷贝原 default stream 缓存并进入原配置构造，不能把 constructor 初始值当作最终选择，也不能用未初始化 BSS 的零代替。

scope 旁路新增限定：`D84290` 的唯一 direct caller 为 `D840B0`，其 immutable `238C910 /7D43DDC0` 对应 `8080B769` ordinal 2；该 owner 按 definition `+48` 选择 actor，再按 `+4C/+50` 接 namespace。A74D/A77F 的实际 direct owned component 中没有 B769，不能把这条泛用路径外推为 Solar provider。`17728E0 →1774460 →1774590 →DAB10` 是另一条按两类 actor selector 和两个 namespace 分派的静态路径，尚未找到其实际 Solar source owner。相关完整原函数与有界调用扫描在 `solar_grenade_ff_scope_run11/12`；没有执行这些函数。

本轮只有源提取、静态解析和报告更新；没有编译、原 VM、GL、MC 或部分效果测试，整技能源闭合状态继续保持未完成。

## 空命名空间与真实创建输入

`811C9DC5` 是合法的空/default namespace，不是 actor 的人类名称，也不是 invalid handle。当前原 hash 函数 `1D67D60` 在 `1D67D81` 设置 seed `811C9DC5`；非 null 的空字符串直接保留该 seed 并输出。非空字符串先乘 `01000193`、再 XOR 经 ASCII case-fold 的字节，属于原 case-folded FNV-1；不是 FNV-1a。null 字符串另走 hash 0；`FFFFFFFF` 另为 invalid。完整原静态函数保存于 `solar_grenade_empty_namespace_run1/01D67D60.asm`。解码工具把 definition `+178` 表命名为 `parent`，只表示 import 表，不证明它必须来自一个名叫 `parent` 的 actor。实际命名 parent hash 仍为 `5F6317D5`。同时 `E2D30` 仍按 namespace 精确匹配，不能把合法 default 改成 wildcard。

`95B1` initializer `E03C0` 从原 spawn context 查询 typed `80809599`，再调用 `E2680`。原 builder `10E7980` 消费 72 字节 `8080849C` 行，最多追加 32 项 `(key,float4)`；`10EF890` 为表达式保留 slot 0，按调用者传入的 `arg5=1` 将实际 sequence bound refs 装到 slot 1 开始。`E2680` 的 append rows 仅经 `E0800` 的 optional-import lookup 后交 `E0710`；四个 inline keys 则另走 local-first lookup。**参数已进入创建上下文，不等于每个 graph 都接纳全部参数。**

`E0800` 的真实搜索范围是 definition `+198/+19A`，表为 `+178`。因此 `35726` 的四项 optional import 可被实际创建参数覆盖，不能再把 DAB peer 认作唯一可能 writer。`19064D0` 的唯一 direct caller 为 `1906040`，其原注册 `1E3040 →10F0340` 的 kind 是 37；它不在已盘的原四条 sequence 中，不能充作 Solar Work13 的实际创建者。

## 新增实际 owned 分支：A7BD Work13 到 AD9E

`solar_grenade_ad9e_creation_closure_run1/receipt.json` 的 SHA256 为 `ef69f411dc58a5072606f84dbfb9b59b1e7f6c73dbc51513ad4fc007b7265e63`，由 `close_solar_grenade_ad9e_creation.py` 生成。7 个原源快照、11 个原函数及逐条指令断言均保留。

`80C3576A` Work13 位于 `4290`，schema `80808485`、kind 16、flags 与四个时钟 float 均为 0，原 `+67=2`。其 pattern hash64 `ADBE39385EF50000` 经当前 package index 唯一映射到 `80A5AD9E`。祖先 group 5/2/1/0 是 kind 0/1，没有另一个 kind6 predicate；group5 先执行 Work12，再执行 Work13。这里没有识别出独立星相/碎片 gate，不能据增强外观删掉它，也不能据默认引用宣称每次基础施放都 admitted。A754 的 `2AA1+240/+248` 原默认是 A7BD；实际 pending、collision/action 和 authority admission 由生命周期报告继续保留。

Work13 的五个 849C 参数 bytecode 均为 `4a014c00`，分别传递 `99B1D826 /8FB45D39 /42771EB3 /25A3FBC0 /DCF6345E` 的真实 bound 输入，不能把 slot 1 当成 refs 第二项。AD9E 的 owned sequence `357D6` 有 84 个 node、49 个 work，包含后续 actor、screen、粒子、renderer 等分支。其完整递归由效果研究继续展开；旧 32 粒子清单已经不能代表全技能依赖。

`3576C/3576D` 的 body 类型为 `80C3A250/80C3A24F`。原 class metadata 已由独立研究解析为 `abilities.ability_components.c_condition_volume_component_definition/instance`，应归条件体积，不能按空间邻近或外观称为动态模型。AD9E 的真实模型组件另为 `3564A/6D8F`。

## AD9E 创建数量、实际 scope 与四个原发布组件

最新 `solar_grenade_ad9e_inputs_closure_run2/receipt.json` 的 SHA256 为 `633741641206d5aeb7e165170963e25d94b0718648db1f797d9a6710af276551`，由 `close_solar_grenade_ad9e_inputs.py` 生成，包含 9 个源快照、两份新锁源 accessor 的提取 provenance、当前原方法注册、32 条指令断言和 15 个原函数/leaf SHA。run1 与 run2 的行为和证据相同；run2 只修正工具中的空白警告并重新锁定工具 SHA。

`+B0=5` 选择 `3576A` definition `+230` 的第 5 项 6 字节 transform 行 `050105013F00`。原 `10F0060 →459780` 刷新 cache，`E272E0` 在 incoming flags 0、原 word flags `3F` 的 bit4 置位时走 cached 分支，数量为 `min(row+1=1,cap25)=1`。原 Work `+C8` 为 null，因此没有额外 multiplicity，走 `142F3BF →142F4C6 →1435B90`：每次该 Work 真正执行时尝试创建一个 AD9E。它仍保留 `10F12A0` owner、`10E8400`、`79B600`、`CD2DC0`、合法 transform 和实际 actor 创建成功条件；不是每次基础手雷必生成的运行时结论。

原创建上下文由 caller `rsp+48` 作为参数 10 传入 factory，callee `rbp+12A8 →r12 →CCFB00 →641D60` 保留同一 context。actor 成功创建后，`1435B90@1435F0D` 实际调用 `DAB10(newActor,811C9DC5,sequenceOwner+2C,D004E927)`。最后一个 namespace 来自 SHA 锁定 mapped `.data` `27D5134`，不能与未解密安装 EXE 的 raw `.data` 作相等假设。Work `+100/+104/+108` 原值都是 `811C9DC5`；`+104/+108` 的可选命名 transform/callback 分支被跳过。这条 owned scope 调用已闭合，但 peer 存在仍不等于对方有匹配 export。

| key | 实际原发布 owner/interface | 原 initializer →getter | 原 source 初值 |
| --- | --- | --- | --- |
| `99B1D826` | `A755:98D2@608`，`8769@592 ↔8768@304` | `1649BD0 →16CAD70`，标量广播 | `1` |
| `8FB45D39` | `A755:98D2@688`，`8769@672 ↔8768@352` | `1649BD0 →16CAD70`，标量广播 | `0` |
| `25A3FBC0` | `3727A:98D2@880`，`875D@864 ↔875C@528` | `1649C30 →16CADA0`，float4 | 四个 `0` |
| `DCF6345E` | `3727A:98D2@960`，`875D@944 ↔875C@576` | `1649C30 →16CADA0`，float4 | 四个 `0` |

四项都通过 A7BD 和 AD9E 的实际 wrapper binding 接到 graph `95B0`，不是未知外部 ancestor。scalar accessor `80C3A659` 明确为 `8768:1`；vector accessor `80C3A6A3` 明确为 `875C:1`。原 initializer 从各自 definition `+40` 写 instance `+20`，当前 getter 从 `+20` 读取。原 `E2F50 →6D1600` 将所属 provider 输出写入对应 graph channel；getter 返回 false 时仍已写输出，并清除该项 polling bit。此处只恢复实际 source 初值与所属原 publisher，不把可变参数提升成永久世界常量。

两份 graph 的唯一 optional import 都是 default namespace 下 `42771EB3`。所以 Work13 五个 append 参数到 `357D9` 的 `E2680` 只有该 key 匹配；另外四项由上述各自 owned publisher 提供，不应声称都经 append override 写 graph。`A7BD3576B` 的 index 4 通过原 Work 表达式进入 AD9E 的 index 9；真正上游创建/peer 取值仍待闭合。AD9E 新增 `414428AF` 已由 wrapper 指向 `3576D` 内嵌 `2EA3/2EA4 self_destruction` 的实际 accessor，独立生命周期研究继续跟进其原剩余时间 getter；不能把外层 condition-volume class 或最初零值套成永久 false。

本次没有执行原函数、表达式 VM、GL、Minecraft、编译或任何部分效果测试。整技能依赖、原输入和生命周期仍继续闭合。

## 42771EB3 的完整实际创建传递

继续沿原创建调用后，`42771EB3` 的上游创建输入已闭合，不再保留为“需要未知 ancestor”的泛化缺口。新回执 `solar_grenade_creation_input_chain_closure_run1/receipt.json` 的 SHA256 为 `f21bc691681b5cfa9d77547ab8bd5fa13ce331732114d6c19e57d580b9d70695`，由 `close_solar_grenade_creation_input_chain.py` 生成；包含 10 个原源快照、13 项实际参数、当前 `81B0` 注册、31 条原指令断言和 9 个原函数快照。

真正的第一创建入口是 `661FA0@662605/662610`：它把 generic `364D+1D0` 的 `81B0` 交给 `DB8C0`，写入即将用于创建 A77F 的同一个 context。Solar 实际位置为 `3474B@C30`，reciprocal definition 是 `381D+B8 =2438` 的 `81B1`。八个 120 字节原参数行的 key 依次为 `99B1D826 /8FB45D39 /FF7B8505 /9686D294 /42771EB3 /25A3FBC0 /DCF6345E /8B7D8062`，全部原 bytecode `4a014c00`。它们通过 A74D 的真实 binding 表 `920..1312` 接到 `34750:95CF@1650`。其中 `42771EB3` row `13696`、bound reference `14624`、wrapper binding `1144`，不是从另一个手雷借来的同 hash。

第二创建入口是 pending1 实际路径中的 `BE4500@BE4BF3/BE4BFE`：`2DCC+90` 的 `81B0` 交同一 `DB8C0`，写入创建 A7BD 的 context。Solar 实际位置为 A754 `200`，其 definition 为 `2AA1+250 =F40` 的 `81B1`。五个原参数正是此前 Work13 的五 key；`42771EB3` row `5696`、bound reference `6304` 经 A77F binding `1072` 接到 `35726:95CF@BE0`。

`81B0` 原 ordinal 0 注册到 `DB8C0`。该函数通过 `929E0` 获取创建 `95B99`，保留最多 32 行的原容量检查，以 120 字节 source 行和 80 字节 runtime 表达式行同步推进。`DB9B5 →8C400 →8C490` 每次在创建请求处读取实际 bound graph 当前值；`8C400` 保留 slot 0 seed、`r9d=1`，`8C490` 从每个 bound graph `+58` 的值数组按存储 index 读取，填入 slot 1 开始，再交原 `443750`。原末尾的 nonfinite mask 也保留在静态快照中。本轮没有求值、运行 VM 或用任意初值代替这些当前值。

因此原创建链为：

1. A74D 实际 `34750 index8`，由 A672 `875C` 发布，source baseline 零，A74B row7 的实际事件可赋 1。
2. primary `661FA0 →DB8C0` 采样这项，`95B99 →35726 E2680/E0800/E0710` 写入 index 11。
3. pending1 `BE4500 →DB8C0` 采样该 index 11，`95B99 →3576B E2680/E0800/E0710` 写入 index 4。
4. A7BD Work13 的原表达式采样 index 4，`10E7980 →95B99 →357D9 E2680/E0800/E0710` 写入 index 9。

此链恢复的是**每次实际创建时的值传递**，没有把它改成永远读取 root、跳过原采样时点、或合并不同 actor 的状态。后续真正接通或断开的 scope 仍须遵守原 import/template 规则。

primary `661FA0@662618` 还查询 `6648F0`，仅在返回合法 `365E` 时才于 `662647` 追加其所选行。独立原 modifier 收据已证明 baseline provider `365B@7376 ↔365C@12368` 与 `365E` 是 sibling，原 default 不通过该类型条件；后续真实 modifier 仍可能选择不同 provider，不能假定所有配置都没有第二次追加。

最新输入缺边缩为：`35726` 的 `72AC5D68 /D2163A00 /FF04497C` 原 scope/provider 选择；`34750` 的 `3C7695DB` 实际 import/provider；A74B 对 `F6F1C6C2 /3C7695DB /42771EB3` 等原 modifier tag 的实际配置选择/事件生产。`42771EB3` 的创建传递与四个 A7BD/AD9E owned 参数 publisher 已有实际源边，不再重复列为未知外部系统。BE4500 的保护前缀和完整生命周期准入由原静态研究继续保存边界，不能以已读 suffix 冒充整入口已恢复。

所有本轮输出继续为 source-only。没有编译、原 VM、GL、MC、任何部分效果测试或整技能完成宣称。

## 3C7695DB 是实际同 actor graph 写入

`solar_grenade_action_graph_fallback_closure_run2/receipt.json` 的 SHA256 为 `575595be4aa0e10cfcebf490b33bef3487a0e7676ab280bf6885423426785816`，由 `close_solar_grenade_action_graph_fallback.py` 生成。它锁定 A74D、A74B、34750 和新提取的 `80C3A7FD`，并保留当前原方法注册、17 条指令断言及 12 个原函数/有界 veneer；run1 在有界 leaf 尚未单列时停止，未形成成功回执。

A74D 实际 owned 表同时包含 A74B action bundle 与 34750 graph。`3832:0 /2C6010@2C60AD` 明确以 descriptor `95CE` 查询当前 actor 的 graph 接口：`DECF0` 从 receiver `+24` 的所属 component handle 取得当前 actor interface registry，再由 `DBB40 /1677AC0` 输出实际引用，存于 `3832+80`，其 resolved cache 位于 `+90`。这与泛指的世界参数 registry 不同。

新锁源 accessor `80C3A7FD` 明确声明 `95CF/95CE`，八项 selector 顺序为 `95B1:[8,9,10,11,12,13,14,15]`。原接口方法项 stride 是 24 字节：method0 在 `+30`、method1 在 `+48`、method2 在 `+60`、method5 在 `+A8`；已与原 modifier 查询/应用 veneer `6D2F30/6D2F70` 的实际 slot1/2 交叉。

因此 `DC0D20` 的 `+A8` 调用是接口 slot5，即 `95B1:13 /E0800` 的 optional-import lookup；`29C410` 的 `+60` 调用是接口 slot2，即 `95B1:10 /E0710` 的 float4 setter。不能按 class 方法注册的 16 字节行间距，去解释这个 24 字节 interface veneer。

`3C7695DB` 即使在 `34750` 的 import 表，仍能由本 actor 的 A74B 直接设置：`2C6B30` 先试本地参数 `8D800`，未找到才通过实际 `95CE` 取 import index；事件 `2C60E0` 将 row9 的 `1` 广播并写同一 graph index，reset `2C6D70` 写回 baseline `0`。这条写入路径不要求另一个 parent export。真正剩余的是配置/taglist 是否准入 node32，以及后续原 scope 是否覆盖该 index，而不是一个凭空新增的外部系统。

最新基础输入边界：42771 的 A672 publisher、三次创建采样传递，3C 的 A74B 同 actor graph setter，以及 A7BD/AD9E 四项 owned publisher 均已找到实际源边。`72AC5D68 /D2163A00 /FF04497C` 到 35726 的真实 scope 选择、原 incoming modifier tags 和整技能递归仍继续研究。没有运行任何原函数、VM、编译或效果测试。

## 现有 Java 契约的静态接入盘点

未改现有生产 Java。`solar_grenade_named_input_integration_run1/integration_spec.json`，SHA256 `4d5be9de7a86cc1cd5c11c514f03d8322c38bfa0f8e5f82e5fa0c12fbd843426`，由 `stage_solar_grenade_named_input_integration.py` 只读生成。该候选保留 5 份实际 graph、每个 channel 的 source 初值与 float32 bits、原 AST/interpolator/namespace、13 项原创建表达式、5 项 Work13 表达式、实际 publisher/写者，以及当前 8 个未注册 Java 契约的文件 SHA。

现有 `NativeSolarSourceInputs` 只负责原 descriptor、view distance、scene cell 和 normalized age；它没有 named object graph 的 actor 状态，不能把这些 hash 塞进 Generic3 来接通。`NativeSolarPhaseProvider` 保留 caller-resolved runtime reference 与 `365B/365E` 选择；`NativeSolarLifecycleReferences` 保留通过实际 pending/authority 条件之后的 source pattern 选择。它们可复用，仍应由整技能的 owner/graph 创建流程供应输入。

候选要求每个实际 actor/owned graph 分别拥有 template 值、dirty mask、import link 与 interpolation state；原 A74B query/apply 两遍、原次数、local 参数优先、graph fallback、reset baseline均保留。三次创建在原请求点采样并过滤 import，后续 scope 绑定/取消恢复 template 另行处理，不改成根值的永久 live alias。`NativeSolarSourceGroup` 只消费该阶段的真实 graph query；`NativeSolarWorkClock/SourceEmitter` 在实际 Work 准入后继续原 emitter 调度；descriptor/view/scene 供应与 named graph 保持各自原 owner。

该候选明确保持 `runtime_registration_allowed=false /partial_effect_test_allowed=false /whole_skill_complete=false`。未把当时的部分 bootstrap 值当默认，也未产生 Java 编译、VM、GL、MC 或单层结果。

## 独立未注册 Java 状态与源定义

按根任务明确授权，新增 `ability/NativeSolarNamedGraph.java` 与 `NativeSolarNamedInputSources.java`，没有改生产路由。源生成回执 `solar_grenade_named_graph_java_run3/receipt.json` 的 SHA256 为 `7c6b5e8509a919c997cb60f9790a179d42ee0202354bccfada2ed3279da186a5`；工具 `stage_solar_grenade_named_graph_java.py` 保存两份 Java 快照、5 个 graph 源锁，以及 `E0710 /E0C20 /E3560 /E1480` 的原静态字节证据。Java 未编译、未执行。

`NativeSolarNamedGraph` 按独立 actor allocation 与 graph tag 保存值、import links、原 dependency OR 与 publication slot，使用原 float32 bits 传递 template 和采样值。95B99 容量 32、整个 batch 超容量不追加、append 的 optional-import filter、四项 inline 的 local-first 分支、A74B 本地参数 authority setter 优先、95CE graph fallback、baseline reset 均分开。bind 由已经通过原容量/重复/方向准入的 caller 显式调用；namespace 精确匹配，缺 export 保留旧值。unlink 可按精确 provider allocation 与 namespace 解除，只恢复其原 template，不清除同 owner 的其他 scope/lifetime。

原每通道 dependency mask 原样保留，`publishOriginal` 依 `E0710 →E0C20` 写值及原通知槽并 OR 对应 dependency bits；未用“该 index dirty”替代原 mask。插值 state 从各 source instance `+60/+68` 的真实 16 字节数组提取，不凭 partial bootstrap 全零或自行构造 velocity。原表达式求值、clamp/interpolator kernel 与输出传播仍由显式 original stage consumer 接入；此类没有自行 tick 或把 unknown expression 当 identity。

`NativeSolarNamedInputSources` 保存 5 份 graph 的 96 个 channel、原初值 bits、bytecode、constants、dependency indices/masks、namespace、forwarding 和 interpolation descriptor。另提供准确的 primary 8 项、pending 5 项、Work13 5 项 pass-through 创建 helper，调用时采样对应 owned graph 当前数组，保留三次 snapshot 时点。它们不会创建 actor、触发技能或注册 renderer。

该历史批次的 Java SHA256 分别为 `af83685c277fa464ada435a7cf8ed8d3550fcd22e5b5858d21a3cde35cb194e2` 和 `25374263537218b8c9cf07a3c56b4015a4803637d7ca9aa19ffb3a3b12736c71`。这是当时已闭合输入运输/状态部分的独立候选；后续变更以如下新快照为准。

## 2026-10-14：基础施放 scope、实际组输入与 actor/frame 桥

`solar_grenade_actor_scope_owned_admission_run1/report.json`，SHA `f252ee68f1e01c4e1525823bb278d7727d229d91f02036b684bfde6ef2b7534d`，从 A77F 实际 16 个 owned 组件的 259 个 callbacks 出发，对 443 个原直接调用函数做无深度截断的固定点审查。只留下三种 DAB 方向：BDD7E0 导入 parent namespace5F6317D5；sequence actor publication 因实际 source actorrefs 数量为零在 10ECFC0 提前退出；ECF400 在创建反馈子 actor 后接单向子链接。均不能成为本次 A77F 的 parent811 提供者。主创建381D+15=0 跳过接线，同 actor 自动图查询也没有第二个 graph。因此本次基本施放中 35726 的72AC5D68/D2163A00/FF04497C 保留原模板零有实际业务链证据；不把任意未来引擎入口继续列作这一施放的资源缺口。三条端口仍保留以后真实 namespace admission，不能全局强制零。

`NativeSolarActorScope` 保存原 E29F0 容量、namespace 唯一性、高水位及孔洞语义。DAB(A,namespaceA,B,namespaceB) 让 A 在 namespaceB 导入 B，只有 namespaceA 不等于811时才反接。811是合法空 FNV-1 namespace，不能当 wildcard 或 invalid。unlink 按真实 allocation 与 namespace 精确清理，普通动作收招不销毁已释放 actor。

`solar_grenade_named_input_integration_run4/integration_spec.json`（SHA `bdf92a5caf9614994af26577ffe63bbb3d8009b16989c28fd119a06719254ead`）及 `solar_grenade_named_graph_java_run7/receipt.json`（SHA `49d4d9889aedda646945aa284b47ba4f23b3c5cb51fa2b07e04ff53b832aa3c5`）保存12 graphs /173 channels、literal8项 peer capacity、原 active/high-water0 和 source bits。`createAtOriginalE2680` 在实际 allocation 构造原图后应用调用者的创建快照；不会把父图当前值变为永久live alias。

以最新 `recursive_owned_work_run20/report.json` 重新按实际 wrapper 接线，`solar_grenade_sequence_graph_bindings_run4/report.json`（SHA `1afbe6f13916779d1a28e016e27dc21939c101e0abdcd50a60f8b6eff7392057`）共52条，0条未解析。新增3474C的F6/3C/E729绑定也已入表。bound index 与 graph channel index 分开；查询在原分支处读取当前数组，缺 graph 返回 absent，合法 source0 返回 present。

`solar_grenade_owned_group_bindings_run3/report.json`（SHA `97216765089919036970b7da9e03f2252564e373aa1d6456c590804a83dad73a`）及未注册 `NativeSolarSequenceGroupSources` 保存17个实际 sequence 的175组：121 parallel、41 serial、13 channel gates。55个 kind0 predicate 保留 min/max/bound index；13个 kind6 均 source1F=FF、51=0，直接读对应bound getter。另4个 kind3 predicate 的91FD声明为24B，+16相对指针指到976E的116B掩码；旧截16B候选不用于构建。

原0941E0先检查actor2C==-1并返回false；有效actor才查询977A。0940F0将component+30、component+68、definition+68三个14-word buffer OR，查询失败明确使用原零tags。093D20 mode0要求前14words任意交集（除非+70跳过）且后14words无交集（除非+71跳过）。3109E的两条是bit326的互补条件；31066保留原宽掩码，不按人类tag名字猜测。所有掩码/指令都静态保存，没有执行条件。

`solar_grenade_actor_graph_bridge_run1/report.json`（SHA `24f5c8ae6f8cbeef67aaa61cdfbeaaa13893bc9da1f24369cc8084029f193552`）保存12份候选Java、当前原指令及三个Work2实际port。357D6 Work21/35分别发布EE8493A1/FD7DE602，3115E Work4发布A8A38D1E，源接口与真实wrapper逐byte一致。E01B0→DFF00→1448EB0→E04B0只启用依赖，不写当前值；16473E0总是拷贝本地值，以active refs>0维持polling；自然end仅减引用，最终getter false仍写值。414428AF通过独立AD9E self_destruction getter B80960供给，原寿命是2*42771EB3+(3.5+8FB45D39)，sourceB1=1，不能用group初始0判永久不启动。

`NativeSolarMcActorGraphBridge` 保存真实MC carrier/camera/frame与独立source actor allocation；子actor必须提供其实际source pose，坐标位置/速度/方向分别转换，source clock由整个技能owner传入。descriptor32/51使用该帧真实converted camera与实际emitter bounds/原view scale。候选已适配全部group谓词及Work2输入，但run1仍通过显式owner接口等待图阶段/队列/E2370 forwarding、真实actor977A/644930与完成策略接线；这些实际业务consumer正继续闭合，不将其伪装为已接入生产。

以上全部source-only、未注册、未编译、未执行表达式/VM/GL/MC，整技能完成和测试准入仍为false。
