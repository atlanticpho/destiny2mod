# 刀剑后续输入与挽歌动作分支

## 已修复的运行逻辑

旧 `SourceSwordCombat.attack` 在前一动作 timeline 尚未完成时直接拒绝输入。客户端仅发送按下边沿，动作中点击的下一击没有任何待执行状态。刀剑命中后停止的是 actor 突进，原动作时钟仍继续；在这段时间点击会被拒绝，表现为必须等完全收招后重新按一次。

现在服务器为同一手持实例保存一份后续输入，记录点击时的轻／重击、格挡及空中上下文。新点击替换这一份请求，不累积大量攻击。前一原动作结束的同一 server tick 校验并启动下一段，重新建立原 contact／sound timeline，清理上一击的目标去重和突进停止锁。排队时不消耗弹药或能量，实际执行才消费；切枪、换实例、死亡及其他失效条件取消待执行请求。没有额外的 idle tick。

客户端保留 `KeyMapping.consumeClick` 中已经松开的短按，并在 vanilla 已消耗点击的交互事件处即时派发。按住状态用于防止同一次按下被重复发送。输入仍为左键轻击、右键重击、按住 C 格挡，限制在 `SourceSwordItem`。

挽歌原资源拥有普通重击和女妖之嚎重击两个不同分支。此前只用当帧的 `guardHeld` 选择分支，松 C 后即使连段仍有效也会回到普通重击。现在有效女妖之嚎连段保留其状态，重击消耗状态并选择原充能分支；已排队的格挡重击保留点击时上下文。能量耗尽、连段超时、结束连段或收枪会清掉状态。未充能的右键继续使用挽歌自身的普通重击分支。

## 最新原资源核对

使用 `E:/A1/weapons/workbench/{inventory}/runs/latest_import_20261006/source` 所拥有的 `DESTINY2_LATEST` 资源，重新执行原 selector，而不是按刀剑名称套片段。三剑共 16 个动作均核对了武器 owned dispatch 中的动作引用偏移、subtype、原 selector 选择、raw SHA、原 30 FPS 帧数、已有转换片段的来源 SHA，以及 assets/data 双份 profile 一致性。审计脚本为 `tools/weapon_pipeline/audit_source_sword_followups.py`，记录为 `build/sword-chain-followup-20261008/source-audit.json`。

挽歌 subtype 为 `B0CD72AD / chainsaw_sword`。其 owned melee component `80CED68E` 的 SHA 为 `d517a3d815a98bdb91bc3b7cef9f54990eeff35cf3f96bbaa99895a6ca316f65`：

| 状态 | 原 action selector | 原 clip |
| --- | --- | --- |
| 普通重击 | `35F9730A` | `80A8AA40` |
| 女妖之嚎重击 | `6328DD9C` | `80A8AB7E` |

这两段原 raw 的 SHA 不同。没有新编动画，没有将其他刀剑的动作移给挽歌，也没有改动现有动画资源。

## 时序边界

本次解决的是丢输入、分支状态和动作间额外空档。待执行动作仍在前一原片段的完整时钟结束时开始，例如首段 `80A8A909` 为 `(38 - 1) / 30 = 1.2333333333` 秒，并继续应用已有合法时间倍率。这不是已经恢复原游戏的提前取消／接段窗口。

重新检查了原 sword translator 的带名称字段。挽歌 `standard_rof_channel / A289BFC8` 的当前原求值为 `1.0`，没有闭合的证据说明它是秒数、攻击间隔或取消截止点。`sword_stun_duration_channel / 8B5BFBC8` 为 `2.49`，这是另一独立通道，不能当作挥刀间隔。原 `80808C1A` 事件的帧号和整数保留在审计记录中，`4 / 47` 等整数尚未证明其引擎语义；没有把它们猜成可以接段的信号。原动作图过渡和 native 提前接段时点仍待恢复。

女妖之嚎“停止按格挡不等于结束有效连段”的状态规则与现有 perk 适配一致，连段超时仍使用已有 MC `combo_reset_seconds=0.8`，不是宣称已解出的原动作图超时常量。原伤害阶段合并和其他已记录的刀剑适配边界继续适用。

## 验证状态

- 已通过：原资源审计，三剑 16 动作原选择／帧数／SHA／双份 profile；局部 Java 21 编译 `SourceSwordCombat`、`ExoticSwordEffects`、`SourceSwordInput` 和独立测试类。
- 已通过真实客户端：主流程运行 `SourceSwordChainSmoke` 的 `sword_chain` scope，`build/weapon-followup-combat-20261008/sword-client.log` 在 **15:50:30** 记录总 `PASS`。真实已松开的短按经过客户端输入和网络 handler，三剑均验证首击时排队，在前一完整原 clip 结束的同一 server tick 启动第二段、弹药只消费两次且剩余18、命中停止锁清理后下一段恢复；收枪取消队列。
- 三剑独立通过记录为 `weapon_1270948323` 的 tick `366786 → 366811`、`weapon_3487253372` 的 `366862 → 366887`、`weapon_3366545721` 的 `366938 → 366963`，均为 `light_1 → light_2`、`stopped/reset true`、`ammo 18`。挽歌还通过排队格挡重击松 C 后选原 `AB7E`、有效女妖连段松 C 后右键仍选 `AB7E`、未充能右键选自身不同的原 `AA40`。
- 这次实机通过确认的是“完整原 clip 完成后同 tick 续段”。原版提前取消／接段窗口仍未解出，不能由排队与同 tick 验收推导为已经还原。Gradle、客户端及最终 JAR 安装仍由主流程统一执行；这里记录的是上述客户端运行的验收结果。

## 原生提前窗口追踪的旧分支结论

**未恢复原版提前取消／续段窗口，未改生产截止时间。** 本轮沿最新原片中的整数事件查找，执行旧原生镜像的 `A600D0`，三剑 16 个动作共 160 次查找均与 raw 事件的 sample index 一致；这只确认解码和查找，不能仅凭事件整数认定语义。记录见 [原生事件查找](<E:/destiny2mod-template-1.21.10/build/animation-deadlines-20261008/sword-event-lookup-native.json>)。

进一步确认的静态链为：原 graph handler lookup `F47780` 的 subtype `0x58` → 对象 `1FD0120` → vtable `1C3F998` → update `10A61A0`。该 update 能调用 `F4B390/F4C620`，前者在已有活动成功选择 clip 后取 `code 4` 的 sample 除以原常量 `30.0`，写入 `state+0x140`。后者在 phase 2 的一条存活分支中比较 `state+0x44 >= state+0x140`，随后经 `BC35B0 → 36B070` 读取原 actor `+0xB60` 的 xyz，只有其长度平方大于原 float32 常量 `0.00009999999747378752` 才在这条分支退出；原 mask 清除 w。前面还存在方向、clip 有效性和推进结果等门槛。

新的 [audit_sword_activity_gate_native.py](<E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/audit_sword_activity_gate_native.py>) 直接执行上述原查找／除法写入和 phase／vector 判定代码，三剑 16 动作、门槛前／当下／之后及 6 种向量共 **288 个局部原生场景通过**。零向量、低于阈值向量和仅 w 非零在门槛之后仍保持活动；达到门槛且 xyz 超阈值才退出。该验证明确供给 clip 指针、已存活 phase 2 状态与向量 fixture，跳过先前门槛，没有模拟完整活动、真实输入或 next-attack 接受。结果和镜像 SHA 见 [局部原生门槛回执](<E:/destiny2mod-template-1.21.10/build/animation-deadlines-20261008/sword-activity-gate-native.json>)。

当前不能移植这条分支，缺口已经限定为：

- 三把最新剑的 owned dispatch 到原 subtype `0x58` **活动实例的绑定**。表索引只证明 handler 身份，尚未证明它负责剑攻击；其初始化共用 `F44F80`，两个调用方分别传 mode 3／0，不能据此命名为 sword activity。
- `F44F80` 读取的原 component descriptor `2F42B49F / 669AB4AC` 到 owned source 类型的对应，以及 `F51DA0` 将该实时活动解析为所选 clip 的实际生产路径。旧版类型记录 `80809BF9` 是通用编译器记录，不能当作剑类型证据，也未将旧版布局套给最新 source。
- 原 actor `+0xB60` 的 owner／写入生产者和可重现输入条件。现证据不足以把它等同于 Minecraft 移动速度、按键或突进速度；已授权的 pendingInput 不参与这段原判定。
- 该活动存活结果到**下次剑攻击接受**的实际消费者。局部退出不自动等于允许接段，零向量反例也否定了“到 code 4 帧即无条件续段”的解释。

因此本轮保持已实机通过的完整 clip 完成后同 tick 续段，不用 code 4 帧、动画百分比或命名字段猜一个提前窗口。上列缺口是该有界分支的结论，不宣称原资源不存在，也不宣称已完成原游戏活动状态机。

## 最新 owned 候选、正式条件类型与资源容器纠正

**原版提前取消／续段仍未接通；本节增加的是当前原生消费者归属证据，没有修改服务器或客户端的攻击截止时间。** 新路径从三剑自身的 latest entity pattern 出发，未复用旧 `0x58` 活动身份，也未把旧版函数 RVA 平移到当前可执行文件。

使用离线执行当前本机原 EXE 的 TLS bootstrap 后冻结的 mapped image：`build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin`，SHA256 为 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`，image base 为 `0x140000000`。该快照包含已恢复的 native 主体和 compiler metadata，但不是已经完成资源 postload、actor 初始化的运行中游戏。以下地址均为该镜像的 **RVA**。

[audit_sword_next_attack_current.py](<E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/audit_sword_next_attack_current.py>) 已复跑通过三把剑的源文件 SHA、definition／instance 互反引用、pattern component ordinal、typed binding、原 getter 声明和当前 native 注册表核对；完整记录为 [current-owned-next-attack-audit.json](<E:/destiny2mod-template-1.21.10/build/sword-acceptance-20261008/current-owned-next-attack-audit.json>)。这里的 `PASS` 仅指这些静态归属和原指令边界核对，回执明确保留 `original_next_attack_acceptance_clock_verified=false`、`production_contract_enabled=false`。

| 武器 inventory | 自有 melee component | 自有 pattern | 指向资源容器的 definition slot |
| --- | --- | --- | --- |
| `1270948323` | `80CEB9B7` | `80CED4AB` | `0x12C8` |
| `3366545721` | `80CEB9B7` | `80CED4AB` | `0x12C8` |
| 挽歌 `3487253372` | `80CED68E` | `80CED6B7` | `0x13A0` |

三剑原 melee pair 均为 `808036B6 → 808036F2`。当前 compiler 的显式 class section 将 runtime `808036F2` 连接到 descriptor `143EB5D10`，当前注册表共有 39 个方法。原生 ordinal 12 的实际 callback `2A16D0` 将输入转换为 mask，再调用 `2A1720`：后者按原上下文选择 definition 的 `+0x688 / +0x698` 候选数组，检查输入 mask、候选 prerequisite token 和 `B28160` 条件结果，最后选择接受的候选。审计保留了每个候选的 selection hash、action hash、prerequisite token 和原条件 payload，没有将它们压成每把剑一个通用取消秒数。两把普通剑各核对 4 行／9 个候选，挽歌核对 4 行／17 个候选；这是两个原数组的本地范围，不声称已经枚举所有嵌套连段或重建原输入状态机。

三把自身 pattern 的 `0x1628` binding 均将 melee 的 runtime `+0x720` 对应 slot 连接到 **`80CEB9C7 + 0x490`**。该 producer 自身原 reciprocal pair 为 `80801F74 → 80802EBA`，property 指向原 getter `80CEBB71`，其接口为 `80802BBD → 80802C3F`。26 条 getter 记录声明的 native method ordinal 均已与当前 `80802EBA` 的 33 方法注册表逐项匹配。

**此前把这个 `2EBA` 分支称为攻击计时器的解释已否定。** 三剑自己的原带名 translator `80CEB9C2`／definition `80CEB988` 声明了 `weapon_magazine_component_slot`；pattern 的 `0x1858` 行将该字段原 offset `0xF0`（资源位置 `0x5B8`）唯一连接到上述 `80CEB9C7 + 0x490`。直接执行当前原 property 默认值 reader `1847BA0`，三剑均读得 `[50, 50, 50, 0, 0, 1, 1]`。这条链证明其角色是弹药／资源容器，不能将其当前量、容量或比值称为攻击经过时间，也不能将候选中的 `1.0` 当作一秒取消点。

其值运算仍准确保留：`1231B0` 读取 `state+0x238` 的保护 float；`123890` 以同一个值除以自身 `+0x68` 求值属性，分母非正则返回零；`123FD0` 将新标量限制在零至该属性之间，并推进事件范围及写回；`185FDC0` 先加传入增量再调用 setter。`123690` 使用选中速率属性与 update context `+8` 相乘后推进。共用 `14953D386` 与 xor／rotate 是保护 float 的编解码，没有套用旧版本 key。**数值运算成立不等于动作时钟语义成立；本轮停止沿该资源容器寻找提前取消秒数。**

正式条件类型已通过当前原 compiler container 闭合。新工具 [current_native_schema_index.py](<E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/current_native_schema_index.py>) 按原 postloader `1404CF0` 读取 root `0x444D000`，从 `0x444D060` 的 25988 条原 `<relative, package, index>` entry 恢复 serialized schema，再按 metadata name hash 与原 descriptor 注册行连接。它对其他 immutable 注册组保留所有匹配，不把 primary 3423 条注册组误称为全部 descriptor，也不把 25988 条结构检查称为所有类型已完成 postload。

| 原 serialized 条件 | package／index | 当前 metadata | 当前 name hash／descriptor | 原 reader 分支 |
| --- | --- | --- | --- | --- |
| `808038CA` | `1 / 0x18CA` | `0x47895E8` | `80F0BBFE / 143EB6B10` | 按 signed child selector 取子项标量 |
| `808038CB` | `1 / 0x18CB` | `0x47D5BF8` | `E9EF3D51 / 143EB6AF0` | 当前标量与 threshold 比较 |

这里的对应来自原 entry 的 package／index、原 metadata 的 name hash 和原注册／写入指令，未用 payload 大小猜配。原声明值大小分别为 CA 16、CB 12；三剑本次候选数组中全部 CA 的 signed child selector 均为 **2**。此前对 selector 或 CA／CB 身份的猜测不作为证据保留。

[check_sword_condition_current.py](<E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/check_sword_condition_current.py>) 实际执行当前原初始化 `1A94E40 → 1A892E0 → 14052E0`、source entry decode 与 name hash writer 的限定原指令块，并验证两个错误 hash 拒绝、CA／CB 正确写入及显式 class 对照。三剑主候选数组的 35 个原条件共 **102 个局部 predicate 场景通过**：CB 23 个条件的相邻 float32 前／等／后三点运行完整 `B28160` 和原 cookie check；CA 12 个条件运行原 invalid-parent guard，7 个正 threshold 的前／等／后三点只运行原比较尾段。后者没有伪造实际 child getter。原默认值读取、资源归属及具体 fixture 边界见 [current-condition-native-check.json](<E:/destiny2mod-template-1.21.10/build/sword-acceptance-20261008/current-condition-native-check.json>)；它明确保留 `original_child_provider_bound=false`、`clock_units_bound=false`、`production_cancel_enabled=false`。

目前真正剩余的取消连接为：

- **攻击请求发布到实际接受的 consumer、活动 begin／end 与 next-input gate。** 下节已闭合真实 input caller 和请求发布；剩余是 `0C5810` 从 actor `+0x650` 解析的具体接口 callback，以及它如何接受请求、开始／结束活动和再次接受输入。发布请求不自动等于活动已开始或当前攻击可提前取消。
- **CA 的真正 child provider。** 当前 melee 初始化 `2A2A80` 在 `2A2CFD` 通过 `635DF0(actor, 4, melee+0x900)` 填入 CA 的 parent context；这是 actor property index 4，和上述 magazine 接口不同。`FA4080` 使用该 parent metadata 的相对表 `+0x108` 取 selector 2 子项，`232F50` 使用返回子项自己的相对表 `+0x3A8` 读标量。原 magazine getter `80CEBB71` 仅有 26 行，不能据此给另一个 child family 的 `+0x3A8` 强行配 ordinal。尚缺具体 actor property row／child interface callback 和真实活动标量的 writer／单位。
- **原取消／恢复事件到 next-attack 接受的实际消费者。** 正式 CA／CB 身份与比较行为已验证，但上述 parent／child 输入未闭合，不能把 `.01`、`.1`、`1.0` 换算成秒数或进度，也没有将其写入生产截止时间。

## 当前真实输入 ABI、请求元数据与安装包核对

[audit_sword_input_acceptance_current.py](<E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/audit_sword_input_acceptance_current.py>) 已在同一冻结 current image 上复跑通过，记录为 [owned-input-acceptance.json](<E:/destiny2mod-template-1.21.10/build/sword-acceptance-20261008/input-current/owned-input-acceptance.json>)。它只执行有明确边界的原指令，未 stub 未知的候选或活动消费者；**此 PASS 不代表提前取消已实现**。

三剑自己的 translator 中，原命名 `melee_weapon_component_slot` 经 pattern typed binding 连接到 melee 的 `80802BCB / 80802BCA` 接口，原 getter 均为 `80CEBBFD`。其 row 7 声明 owner `808036F2`、native ordinal 12、signature `596E761E`。先执行已独立验证的原 postload `160D2C0 → 1418B10 → 10F1610`，将当前真实 callback `2A16D0` 写入该原行，再运行真正匹配的 wrapper `6D1A70`。它保留 RDX，`2A16D0` 实际读取 **DL**，构造字节 mask 后调用 `2A1720`。8 种输入 `0/1/2/7/8/31/32/255` 均以污染 RDX 高位验证，得到原 x64 位移行为对应的 mask；执行停在真实 `2A1720` 入口前，没有替换完整候选选择。先前其他同偏移 wrapper 的 ABI 不能用于排除这条已证输入路径。

当前实际调用链为：`67AEA0` 从 controller `+0xC30` 的 melee 接口取得候选，传递 DL 输入，经 `6D1A70 → 2A16D0 → 2A1720` 返回；`679100` 再将所选指针传给 `1845360` 构造请求，最终经 `0C5810 → C3C220` 发布给 actor `+0x650` 的接口。这些关键边和字段复制均保存为原指令及 SHA，并逐条复核。另对 12 条源行执行原选择／返回指令块，确认被传入构造器的是 **row + 8**，不是内部某个 condition entry；该测试也没有伪造整次选择成功。

正式 schema `808036BD` 的原成员声明在 row `+8` 嵌入 `808038D8` 动作元数据，大小为 120 字节。三剑这 12 行均保留原元数据全文及 SHA。当前构造器 `1845360` 实际复制元数据 `+0x30` 和 `+0x58`，原值分别全为 **0.0 与 −1.0**，另将 action／condition 资源引用放入请求。这只证明原值及复制路径；尚无后续消费者赋予它们“恢复秒数”含义，不能用动画百分比补值。请求里的 `0x60 / 0x63` 也没有按整数相同硬接到 activity handler subtype。

已纠正输入 gate 的另一处误读：`666FD0` 的 `state+0x1210` 为 **true 时走 `65F030` 队列路径，false 时才调用 `679100` 发布请求**，不能称为无条件“允许攻击”。`B02C80` 对 `state+0x2C0` 的保护标量减去属性求值与倍率的乘积，再作整数化和范围限制，写入 `+0x2C4`；没有证明它是动画时钟，因此 `+0x1200 / +0x1204` 的比较范围也未作为取消窗口使用。

此分支剩余的精确边界为：**actor `+0x650` 的实际 concrete callback → 接受请求的活动消费者 → 当前动作 begin／end、恢复条件与 next-input 再接受**。另有上节 CA selector 2 的实际 child provider／writer 未闭合。现有源数组和请求构造本身不足以给出每动作到下一候选的取消时点，本轮没有进一步扩大到完整 actor 初始化，也没有更改生产截止时间。

同时对 **21:30 安装的实际 JAR** 做了只读核对：SHA256 `6ffa49a68a2edddaaf2dd650ac1ad9b1847c149e3baa3fea86448c2a8da46d33`，与 [主安装回执](<E:/destiny2mod-template-1.21.10/build/weapon-native-completion-20261008/install-acceptance.json>) 一致。三剑 assets／data 共六份 gun data 与仓库 `src/main/resources` 原字节相同；16 动作的 `minimum_energy`、`minimum_guard_seconds`、`energy_cost` 全部为零。审计还以 AST 核对 `source_sword_package.py` 唯一生成点直接写这三个零值，没有从 CA／CB／2EBA 导出。**此前资源容器角色误解只影响研究说明，没有污染这些生产字段，无须因此重建 JAR。** 这些既有零默认值及 `ExoticSwordEffects` 的独立 MC perk 能量适配，仍不能称为已经恢复原能量门槛。

可复跑命令如下（在仓库根目录，依赖已有冻结镜像与原 getter 提取）：

```powershell
$env:PYTHONPATH='E:/destiny2mod-template-1.21.10/build/mobility-python'
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_sword_next_attack_current.py --accessors build/sword-acceptance-20261008/current-provider/raw --output build/sword-acceptance-20261008/current-owned-next-attack-audit.json
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/check_sword_condition_current.py
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_sword_input_acceptance_current.py --installation build/weapon-native-completion-20261008/install-acceptance.json
```

本轮只增加审计工具、原指令 dump 和本文；没有新增生产取消契约，也没有将此静态 `PASS` 称为提前取消客户端通过。现有三剑实机验收仍是上文的 **完整原 clip 结束后同 tick 执行已排队输入**。

## 当前请求接收者已闭合，原恢复窗口仍未完成

**本轮闭合了上节的请求接口接收者缺口，仍未取得可安装的原版提前取消／续段契约。** 新审计 [audit_sword_request_receiver_current.py](<E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/audit_sword_request_receiver_current.py>) 使用同一 SHA `351483e7…6031` 的 current 冻结镜像，以及本机最新包重新抽取的原资源。只运行 Python／限定原指令，未修改 Java、生产资源或安装包，未运行 Gradle／Minecraft。

### 原 source 到实际请求接口

沿 `0C5810` 的真实请求路径，当前原注册表将初始化 callback `BCE90` 正式连接到 **`80802E74`**。最新包的 `80802C28 → 80802E74` 原互反引用共核对 **65 个 component**，其同名字段 hash `FDC5C16A` 在 definition 为 `+0x3E0 / 80809A9F`，在 runtime 为 `+0x620 / 80809A9E`。该 slot 自己声明的请求接口为 **`80806492`**。

这里纠正两个容易混淆的偏移：`0C2390` 为 `0DF490` 收集的十二个 **definition** 字段包含 `+0x650`，它是另一条 scalar property，不是 `0C5810` 读取的 **runtime** `+0x650`。先前因相同偏移查到的 `2E05 / 918B / 918F` component 是负例，不能用于本请求口。runtime `+0x650` 位于上述 slot 的 `+0x30`，也是 decoded provider 结果内部的字段，不能单独称为一个 callback pointer。

限定两次最新 source 引用查询分别检查 259056 个 sandbox tag，原精确匹配数为 486 和 419。审计按真实 pattern component ordinal 和 typed endpoint 解出 **174 条精确请求 slot binding**：117 条有 provider，57 条明确未绑定。后者由原 optional flag 允许，不代表已找到接收者。**这些是通用 actor pattern 数量，不是玩家数，也不代表三剑已实机执行 174 个 actor。**

117 条绑定共有 11 个具体 provider component，原 pair 全为 **`8080646E → 8080653A`**。例如 pattern `81318C1B` 的 row `0x648` 将 `80A5A33B` 的原 definition `0xF98 + 0x3E0 = 0x1378`，连接到 `80A5B3CD + 0xD10` 的 `80806493` provider。该 provider 的 relative pointer 回自身 definition body，原 getter 是 `80C3A2DB`；另一组原 getter 为 `80A6D92E`。两者均有五条原行，声明 owner `8080653A`、selectors **7–11**。

当前注册表 `CE9641…CEAD70` 将 concrete `8080653A` 的 ordinal 7 正式绑定到 **`BA81B0`**，signature `2EACF798` 与 `80806492` 接口第零方法相同。本轮不是仅凭这个签名推测接收者：原 source binding、provider 回指、getter owner／selector、当前注册表及原 getter postload 均独立核对。

原 `9A9F` loader 的小桥由 [audit_sword_receiver_slot_binding_current.py](<E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/audit_sword_receiver_slot_binding_current.py>) 验证，见 [binder-mode-review/receipt.json](<E:/destiny2mod-template-1.21.10/build/sword-acceptance-20261008/request-current/binder-mode-review/receipt.json>)。`9A9F +0x10 = 1` 是 **second provider 未绑定时允许通过的 optional flag**，不是 mode；endpoint 自己的 byte `+0x16` 才用于 mode 分支。普通 binder 把 decoded second provider 写至 runtime slot `+0x20`；输出中的 target `+8` 拷贝落在 slot `+0x30`，resolved pair 从 slot `+0x38` 开始。`233ED0` callback 校验是另一 `9A9D` 特殊分支，不能泛用到本 slot。

新主审计实际执行原 `160D2C0 → 1418B10 → 10F1610`，对两个 getter 共 **10 行原 postload 写入与 10 次原单行 copy 通过**。再执行真实 `C3C220` 的间接尾跳，四个限定案例都抵达 `BA81B0`，保留原 RCX receiver、RDX request 和 R8 type 参数。执行停在真实接收者入口，没有伪造其返回、活动状态或世界对象。该测试使用明确的 scratch cache／pair adapter，不称为真实运行中的 actor 初始化。

### 原队列、活动存活和恢复的实际方向

接收者 `BA81B0` 将请求放入自身 `+0x90` 队列，真实 drain 为 `BA93F0 → 17AEA70 → BA8230 → BA7E90`。本轮直接执行 `A25290` 所读的当前 handler table：原请求 kinds `0x60 / 0x63` 都指向对象 `28920E0`、vtable `223F718`。这是实际请求消费路径的索引结果，没有按数字相同套旧活动 subtype。

| 实际入口 | 当前原 callback | 已证行为 |
| --- | --- | --- |
| handler `+0x68` | `F40190` | `BA8230` 先要求 active kind 与 incoming kind 相同；incoming `0x60` 返回 bit 0，移除该临时 pending，保留 active；`0x63` 返回零。该 leaf 不读取时间。bit 1 才会走终止 active 分支，本 handler 不置 bit 1。 |
| handler `+0x38` | `F40320` | 调 `B337D0`；返回值为 **状态不等于 1**。true 保留 active；状态 1 返回 false，`BA93F0` 才调 `+0x20` end，并经 `BB9570 / A267E0` 移除 active／timer。状态 3 另发布 kind `0x68`，仍保留 active。 |
| handler `+0x10` | `17C9420` | 经原 `808037D2` actor property 查询取得目标，调用 `B319B0 / B31AD0` 尝试 begin。`B31AD0` 看到目标当前 phase 为 7／8 时直接返回 false。 |

其中七个 incoming kind 的原 `F40190` leaf 案例、两个 phase 7／8 的真实 begin 拒绝分支均已运行通过。begin 测试停在原 cookie cleanup 前，没有 stub cache／动画 helper。另一 agent 对 41 条当前原指令及 handler 指针做了独立 [交叉复核](<E:/destiny2mod-template-1.21.10/build/sword-acceptance-20261008/request-current/cross-review/handler-contract-review.json>)，确认上述 bit 方向与存活／移除方向。

**`F40190` 没有时钟，不等于整个恢复 consumer 没有时钟。** `B337D0` 内确实含原动画、float、状态和实际对象条件。`B31AD0` 会清零目标 `+0x680 / +0x684`，`B30C60` 用传入 update float 推进 `+0x680`，一条分支还应用动画速率。begin 将 `+0x6CC` 写为原 `1.0f`；更新尾段含 `max(6CC − update_float / 0.2f, 0)`，其中原 float32 除数为 `0.20000000298023224`。**这些真实运算没有被换算成取消秒数**：尚未证明各剑所选 clip 的 phase／活动输入和该尾段分支条件，不能把该常量当作 0.2 秒接段窗口。

`B337D0` 的状态 1 尾段还可受 `B31870` 影响。该函数在 phase 7 且 `+0x628 > 0` 时先返回 false；否则查询 animation state `+0x360` 或 `+0x430` 的 **flag `0x2F`**，并读取目标 `+0x338 → 0C7880` 的原向量，与原 epsilon 比较。这里已经找到实际 consumer，但 **尚未证明这个 flag 就是 clip raw 的整数事件 47，也未证明该向量等同 Minecraft 移动速度或 pendingInput**。不能把到某一帧或按下一次攻击直接代替上述条件。

### 本轮剩余边界和验收范围

当前需要闭合的具体边界已收窄为：原 `808037D2` 查询返回的实际目标 component；其 `B31AD0 / B337D0` 使用的所选动作数据 `+0x5C0 / +0x5C8` 与三剑 owned clip 的对应；phase 7／8 的转换、`6DB020 / 6DD550 / CCAAE0` 的真实 clip 存活结果如何使状态变为 1；以及 `B31870` 所查 flag／向量的真实 producer。另保留 CA 的 actor property 4 → selector 2 child → `232F50 +0x3A8` 标量 callback、writer 和单位缺口。没有恢复每段当前动作到 next candidate 的接受边界。

完整 [receiver-audit/receipt.json](<E:/destiny2mod-template-1.21.10/build/sword-acceptance-20261008/request-current/receiver-audit/receipt.json>) 为 **PASS：source／注册／postload／限定原指令验证通过**，明确保留 `original_cancel_window_restored=false`、`production_contract_enabled=false` 和 `per_sword_action_acceptance_boundaries_verified=false`。可复跑：

```powershell
$env:PYTHONPATH='E:/destiny2mod-template-1.21.10/build/mobility-python'
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_sword_request_receiver_current.py
```

本轮未增加提前取消的服务器／客户端实现，也没有新刀剑实机验收。上文已通过的三剑行为仍准确限定为 **完整原 clip 完成后，同 tick 启动已排队下一段**。

## 2026-10-10 后续生产修复与实际回归

最新状态见 [刀剑握持与格挡移动修复](WEAPON_SWORD_REPAIR_2026-10-10.md)。三剑已接通显式MC掌心挂载、同步十六动作命中扫掠及地面格挡移动组合；原动画与模型未改，无光影／Photon各36场景、实际伤害／碰撞和真实按键接段重新通过。本轮更新发生在元素并行接入的当前源码，按用户安排等待统一正式构建／安装，不能把旧已安装JAR当作包含这些修复。

本轮接段新鲜回执 `build/sword-repair-20261010/sword-chain/actual-client-receipt.json` 仍证明 **完整原clip结束后同tick执行下一段**，没有提前取消。挽歌实际特殊AB7E选择保留，原多伤害实例／完整事件效果／空中分支仍未完成；上文原恢复边界研究未被MC握持适配替代。
