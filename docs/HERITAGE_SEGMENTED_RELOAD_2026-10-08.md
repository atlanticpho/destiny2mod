# 遗产：自有逐发装填接入（2026-10-08）

遗产 `4248569242` 已接入自身原数据的装填起手和逐发循环，原曲线到原 reload setter 的最后接口桥也已闭合。当前资源已升级为 schema2：独立起手 `.5333333611s`、每轮基础 `.7214999795s`、普通补弹点为每轮 `40%`；原 `.5/.9s` 完整动画和声音标记保留，由各阶段时钟重定时。根线程负责本轮 Java 与实际运行验收，以下六场景和旧 JAR 是前一版 schema1 的历史验收，不能替代新时钟验收。其他 47 把整匣时钟不回退，保护的最终原弹药字段 store 仍未恢复。

## 原数据与适配边界

来源：`E:/A1/weapons/workbench/4248569242/runs/latest_20261006_4248569242`。两个动作都通过本枪注册的 shotgun token `0314A289` 显式选择，路径没有 entry fallback。

| 阶段 | 原 action/hash | 原 clip | 帧数/完整时长 | 当前运行语义 |
|---|---|---|---|---|
| 起手 | `reload_enter` / `12CFA0E5` | `80A8A3E8` | 16 / `.5s` | 原独立 gameplay `.5333333611s`，每次装填先播放一次 |
| 逐发 | `reload_continue_empty` / `6C41757C` | `80A8A3BF` | 28 / `.9s` | 原每轮 gameplay 基数 `.7214999795s`，普通 `.4D` 补弹，`D` 才开始下一轮 |
| 结束 | 无已解 owned `reload_exit` | 无 | `0s` | 现有 MC 过渡返回本枪 idle，未自编退出动作 |

每轮一发由本枪原 translation component `80CEB688`、group `1014007F`、raw offset `1940` 的 `rounds_reload_at_a_time=1.0` 证明；原 component SHA256 为 `d42358a91c692ef2f2b12ba5f118aeba455e8e912a53983db1863cc7e6820fb6`。原 `.7214999794960022s` 输出的最终写者、列、输入 ABI、实际批量接口调用和当前原 postload writer 已闭合，详见末节。

上一版 schema1 的 `feed_seconds=.9` 是明确的 **MC 完整循环完成适配**。本轮 schema2 资源改为原普通分支 `feed_seconds=.2885999918`；起手不套用循环动态倍率。原 perk 属性的通用聚合公式已经解出，具体命名 perk 的原数值 producer 未全部恢复，现有 MOD perk 数值仅作为明确的循环适配。取消、射击和切换实例仍保留已补弹药并终止后续循环。

两个 clip 重新用原 x64 compatibility backend 独立解码为 61 / 109 个样本，再通过本枪当前 rig 导出，矩阵往返最大误差 `1.3877787807814457e-15`。未编辑 NPZ 样本，未重建网格、手臂挂点或用户 Blockbench 文件；latest EXE parity / IK 未新增声称。

## 原装弹序列与声音

`80A8A3BF` 的 frame9 / `.3s` 事件 `9B1B79C39DFF0000` 确实引用 `80CEC697`（原路径 `shotgun_01_load_shell.sequence.tft`）。该 entity 自有组件是 `80CEA636`（native `80808159`）及 `80CF2DE4`（`80808179`）。后者只有一个 root group `808091E3`，及 root 下 start0 的一个工作节点 `80802FFD`（raw offset `2608`）。它不是 `80809738` 声音资源；节点到弹药状态/接口写入的消费身份仍未证明，所以 `.3s` **没有被冒充为补弹节点**。

本地和远端均逐阶段绑定原 marker，未截断 `.9s` 循环：

| 阶段时间 | 声源 | 原关系 |
|---|---|---|
| intro `0` | `80A61B52` | clip 原直接 sound 引用 |
| intro `.2` | `80D542E7` | `EB22859A` → 本枪 `sg_raid_500_reload_enter` |
| loop `0` | `80A60E88` | clip 原直接 sound 引用，新解原 bank `80A60E87` 与三份 WEM |
| loop `.2666667` | `80D542EE` | `EB228599` → 本枪 `sg_raid_500_reload` |

远端 `remote_reload_stages` 包含 intro2 / loop2 条 marker，现有调度对每个实际循环重新安排全部 marker。仅追加本枪八条本地/远端 sound 定义与缺失 OGG，旧 sound 定义全部保持。

根线程另修共享 `NativeWeaponAudio`：远端阶段应用 `withPerks(announcedWeapon)`，并使实际声音播放速率随装填时钟缩放。这属于共用音频修复，实际验收结果以 evidence 为准，不等同于原 Wwise RTPC/DSP 恢复。

真实客户端还暴露共享入口 `LocalPlayerMixin.icp$shoot` 在检查空弹前无条件取消换弹的问题。根线程修为逐发武器由 `LocalPlayerShoot` 根据是否已有弹药决定取消/射击；其他整匣保留既有入口行为。下述实机前五场景均经过真正的该输入/网络入口，空枪攻击已确认不会取消装填。

## 回归与重验

安装器：`tools/weapon_pipeline/install_owned_segmented_reload.py`。正的原 `rounds_reload_at_a_time` 在 player export 白名单和 runtime library 之前选用 segmented aliases；其他枪仅有通用 `reload_enter/continue` 名称不足以改变其装填合同。

独立只读隔离审计 `audit_owned_segmented_reload.py` 已 PASS。两份 server/assets data 同步；只追加自身两段原 clip 并替换 reload aliases；非 reload 动画、射击音频、其余 data、旧 sounds 定义均不变。首次实机检查揭示导出器按普通 action candidates 重算 `required_clips` 会遗漏已有 ADS 合成声明；现已改为保留原 14 条完整声明再追加 2 段，独立回归保留 ADS、progressive 和 sprint 层，未改 Java 校验绕过问题。

Python 共 18 项 PASS。实际 `SegmentedReloadTests` 两项于 `19:36:08` PASS：保留原 fixture，新增直接加载已安装遗产资源的七场景，覆盖 empty/partial、逐轮一发、备弹限制、取消、实际射击、同型号不同 UUID 切换和大师杰作改速。新测试没有反射替换 definition。

根线程实际客户端六场景于 `19:52:43` 全部 PASS（前五场景重验）：普通三发 `3200ms`，大师杰作三发 `2900ms`；首发后真正射击消耗已装一发并取消后续；同型号切实例时原枪保留 `ammo1/reserve2`，新枪保持 `ammo2/reserve7`；原池 Dual Loader 三发仅需两轮、`2300ms`。各场景均看到自身原 intro/loop、空枪攻击阻止且装填继续、逐轮弹药同步。远端实际 PlaySound 声音实例数为 `8/8/5/6/6`，声音速率与时钟一致；另外纪念整匣 remote 原尾段保留/voice 改速检查 PASS。客户端 receipt 原样保存在 `docs/evidence/heritage-client-acceptance-20261008.json`。

新增第六场景通过 vanilla PlayerInfo 更新包构造真实 `RemotePlayer`，其 `abilities.instabuild=false`、备弹为零，而同步的 tab game mode 为 creative。远端按完整六发 `5900ms` 安排并实际发声 `14/14` 个 marker。生产判断优先使用远端 `PlayerInfo`；本地或缺少该信息时回落 abilities，非 Player 保持现有逻辑。实际 voice 速率与时钟的本轮验证范围是 `[.5,2]`，这是 vanilla 声音引擎的 pitch clamp 范围，未声称恢复超出范围的 Wwise 调速。

该枪 `converted/first_person` 的 data/runtime/audio/两份动画、原 object-space 动画、player selector 与 marker report 也已同步；两个原 NPZ 与独立解码 SHA 相同，仅补齐原 decode manifest，没有替换样本或编辑 BB。同步后两阶段 direct/named 声音原边重新验证通过。

根线程已于 `19:54:44 UTC+8` 完成 check/build/parity 并安装最终 JAR，SHA256 `9d406b8bd032ca0cdd964299f74ae9a76abf3ae3b93d8ae0eddd52a5bbebbce8`，`1,259,901,075` bytes；安装审计验证 74 个生产类和 458 份资源，开发测试类排除。安装凭据为 `build/weapon-unfinished-followup-20261008/install-acceptance.json`。本项 source/tool/Java/log/resource SHA 保存在 `docs/evidence/heritage-segmented-reload-20261008.json`。

重验入口（不执行 Gradle 的源审计）：

```powershell
$env:PYTHONPATH='tools/weapon_pipeline;build/weapon-tools/python'
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' -m unittest tools/weapon_pipeline/test_source_action_contract.py tools/weapon_pipeline/test_source_player_runtime.py tools/weapon_pipeline/test_owned_segmented_reload.py -v
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_owned_segmented_reload.py --repo E:/destiny2mod-template-1.21.10 --scratch build/heritage-segmented-20261008
```

独立 raw / decode / bank / isolated install 证据均在 `build/heritage-segmented-20261008`，包括 `installed.json`、`isolation-audit.json`、`decoded/decode_report.json`、`load-shell-sequence.json` 和 `event-links/raw`。

后续原程序只读入口：`build/heritage-segmented-20261008/source-followup-entries.json` 保存 `.7215` 最终写者、接口列与原 raw SHA，以及 `80CEC697`→`80CF2DE4` 的自有 reload slot `80809A9F@656`↔`80809A9E@2312`、work `80802FFD@2608`、common `808091F1@1296`↔`808091F0@2576`。当前仍需由最新版 type/function 证据闭合实际补弹写入及阶段起算，原 `.3s` 序列事件和 `.9s` clip 时长均不替代该消费证明。

## 原程序消费审计（各层独立证明）

本轮使用 Divinity 审计冻结的最新版 metadata image，SHA256 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`；它是部分离线 bootstrap 快照，第一段原代码与 compiler metadata 已恢复，保护入口和动态资源初始化并未全部恢复，不能当作已运行的原游戏。没有复用旧版函数地址代替当前身份。

自有 pattern `80CED3CF` 的原 binding row `0x2298` 把 `80CEB688` 的 `80809A9F@1528` 接至 `80CEB645` 的 `80802D27@0x6D20`。后者的 relative `-232` 回到本枪 reload definition `0x6C38`，getter 是 `80CEB644`。本枪 class 的 `reloader` 字段独立声明 definition `80802A47` 与 runtime `80802A46`；原互反引用为 definition `0x6C38` → runtime `0x2E20`，runtime → definition，不能把首个引用的目标 schema 当作当前对象 schema。当前 `80802A46` 与其 base `80802A48` 的身份均由 explicit compiler section、identity row 和当前 registry initializer `93F740` 闭合。

| 已证层 | 本枪原字段 | 当前原消费 |
|---|---|---|
| mode1 时长 | `80CEB645` definition-relative `+0x140` / raw `0x6D78` = `0.5333333611488342` | `70CB50:70D1CC` 读取并返回；零值才使用调用者 fallback。它与原起手 clip 完整跨度 `.5s` 是两份不同数据 |
| mode2 循环属性 | runtime-relative `+0x118`（有弹）/`+0x150`（空弹） | `70B300` 以 mode2 调用 `70CB50`；`70CE66..70CE7D` 按当前弹数选择并求值属性，在 `70CE97` 读取激活时刻 |
| 本枪 content 行选择 | `80CEB67F` 的 `80802CF4+0x318` 数组，62 个 `8080B773/0x2A8` 行；`57E4BD8E` 唯一第37行，raw `0xC0C8` | `950950` 扫描 row`+0x10` 匹配传入 group、写 runtime`+0xAC`；`951120` 按该 index 取相同行。weapon runtime`+0xAC0` 的原调用者为 `6F5920` |
| 普通循环内节点比例 | 该行 `+0x1C0` / raw `0xC288` = `0.4000000059604645`；另 `+0x1C8/+0x1CC` 均 `.7` | `94EA10` 读取 `.4`；`70CB50` 写 `+0x198` 的调用截止点。特殊标志可经 `17F0620` 覆盖普通比例，未泛化为所有状态 |
| 节点的弹药消费 | 实际 mode2 duration 与上述 fraction | `70B980` 比较 now 与 `+0x198`，到点调用 `700C50`。其可读体计算容量/备弹/每次装填量的 min，调用 `A3A5C0(newAmmo-oldAmmo)` 与 `A39BA0(newAmmo)→700FA0` |

普通 mode2 可读分支的公式是：完整截止点 `now + convert(max(0,1-elapsedFraction) × duration)`；调用补弹 setter 的截止点 `now + convert(clamp(fraction-elapsedFraction,0,1) × duration)`。`convert` 为当前 `10D22E0`，每个输入单位乘 `673200` 后截断为内部整数时钟。这里的 `duration` 是当前原属性的求值结果；**本轮未将其替换为 `.7215`，也未宣称已恢复原 perk 对各阶段的独立改速公式**。

该份消费审计仍把翻译最终输出 `(component3,index1/2,selector-1)` 到 `80802D26` property getter 的实际调用标为未闭合；输出 index 不能当 accessor method ordinal。当前原 getter `93F4C0` 确实按 `dl` 返回 `self+(4+index)×0x38`，但尚缺翻译调用端把该 index 传入的证据。原动作 caller 的新增独立结论见下一节，生成行的 postload writer 仍由共用接口审计核对。`700C50` 和 `700FA0` 的入口分别进入受保护 VM（`44DBC944` / `7CB50FE`），最终弹数字段 store 仍未在可读入口闭合；已证的是 deadline 与 setter 的调用层，不能声称完整原补弹回调已恢复。

`80CEC697` 的 `.3s` load-shell 序列只读追到 work subtype `0x0D`：当前注册器 `A02B80→10F0340`、begin `1811BE0→1811F50` 读取 `80CEC695`（`808031DE`），再进 `E88E70`。其 `80CEC695→80CEC694`（`808031D3`）分支现在可由 Divinity 的同一当前 consumer 分类：`191B090` 的原 `80803005` row`+C` 经 `580080→1936AA0→577A00→13F03D0→13EF390→B269B0`，最终由 `B264E0` 加载的 `XInputSetState` 输出控制器震动。它不构成弹药 feed 证据；`.3s` 事件没有被用来推断补弹时间。共享只读凭据为 `build/divinity-world-cage-20261008/current-effect-consumer/current-damage-feedback-receipt.json`。

因此最终安装包仍是上节实测六场景通过的 explicit MC `.5s` 起手、`.9s` 完整循环补弹适配；没有单独安装 `.53333336` 或 `.4` 来混用半条原时钟。独立证据：`docs/evidence/heritage-current-native-reload-consumer-20261008.json`，包含9份原资源 SHA、两类当前 metadata SHA、12个当前函数的 unwind 分段字节 SHA、35条精确指令校验与各层缺口。重验入口：

```powershell
$env:PYTHONPATH='tools/weapon_pipeline;build/weapon-tools/python'
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_heritage_reload_consumer_current.py
```

## 当前原动作 dispatch 与各阶段速率（source-only，未安装）

新增独立审计直接读取当前原 action hash，未将 mode 名称当作动作映射：`17D1AD0` 两次读取 `12CFA0E5/reload_enter`，先经 `17D15D0` 解析自身 clip，再调用 `2333B0` 取得阶段时长；`17D1C90` 两次读取 `6C41757C/reload_continue_empty`，以相同方式解析 clip 后调用 `2340F0`。二者都把返回的同一时长交给 `B37A0` 调整动画速率、`17D16F0→DBF7E0` 播放同一个 action，并转为 actor`+0x40` 的阶段倒计时。

`2333B0` 与 `2340F0` 使用 metadata`+0x18` 的相对表和 `+0xD8/+0xF0` 回调槽。本枪原 getter `80CEB644` 的相对值恰为 `0x18`，两个地址分别是原 `80809B25` row7`+8`、row8`+8`；其声明分别为 `80802A46/method4`、`80802A48/method11`，当前 registry 中分别对应 mode1 wrapper `BCCE60`、mode2 wrapper `70B300`。这项审计保存精确地址算术和原行内容，**不单靠该算术宣称 postload 写入桥已证明**；实际 row`+8` 写者由根线程的共用生成接口审计负责。

当前原数学叶函数已经使用冻结 image 的原指令实际执行，没有 hook：`D78E20` 从原 clip`+0x140` 读 signed frame count，以 `(frames−1)×f32(1/30)` 得到完整跨度；本枪结果为 `.5` 和 `.9000000357627869`。`B37A0` 写入的播放率是 `max(0,sourceClipDuration/gameplayPhaseDuration)`。使用原起手字段 `.5333333611` 得 `.9374999404`；用原翻译输出 `.7214999795` 作数学测试输入得循环播放率 `1.2474013567`，后一个测试不替代翻译输出到 mode2 属性的接口证明。

实际 caller 进一步限定阶段合同：起手 state2 倒计时归零后才调用 `17D1C90`；每轮 caller 都传 elapsed fraction `0`、special flag `false`，并重新读取当前弹数以选择空弹或有弹时长属性，动作仍为同一个 `reload_continue_empty`。循环中的提前结束查询 `233530/+0x2D0` 对应本枪原 row28，声明 `80802A48/method33`；当前该方法 `29BC50` 恒返回 false。continuous 查询 `6D2BF0/+0x270` 对应 row24，声明 `80802A46/method0`，当前 `29BCB0` 恒 true；这两条映射同样等待 row postload writer 的共用证明。接口桥闭合后，普通轮内 feed `fraction×Dloop` 和完整循环结束 `Dloop` 应分别保留，不能把 feed 当作下一轮起点。

原独立改速边界目前可明确到消费层：起手直接读 definition`+0x140`，仅零值回落本枪 clip；循环直接读当前 encoded runtime property`+0x150/+0x118`，仅零值回落本枪 loop clip。两个实际动作 caller 都没有额外的统一装填倍率；因此不能把当前 MC 的 `perkReloadTicks`、大师杰作及装备倍率统一乘到两段后称为原生公式。每个 perk 数值属性的原写者尚未恢复，现有 MC perk 若继续用于循环，应明确标作适配。每阶段动画和声音 marker 则各按本阶段 gameplay/source 比率调整，保留原 source 时间，不先改写为 MC tick 量化值。

证据：`docs/evidence/heritage-current-native-reload-dispatch-20261008.json`，包含 46 条当前原指令、4 处实际 action hash 引用、当前 metadata/registry 与函数字节 SHA、两份原 clip SHA 和两次原生数学叶函数执行。未修改 Java 或运行资源，已安装的 `.5/.9` MC 合同保持不变。重验入口：

```powershell
$env:PYTHONPATH='tools/weapon_pipeline;build/weapon-tools/python'
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_heritage_reload_dispatch_current.py
```

## 原曲线到阶段时钟的最后接口桥（本轮闭合）

`audit_heritage_reload_translation_current.py` 独立验证 50 条当前原指令。自有 runtime class `80CEB638` 声明 `translate_stats` 为 `80802AD3/method1`；当前 explicit compiler identity 和 registry 将它接到 `FD53E0`。该函数实际执行 `FD7700→FD9560→FD9830` 有序程序，原 COPY 操作在 `FD9A4A` 写入目的地址。已知的 tactical/empty 最终原记录分别为 raw `38144/38256`，目的 component3/index1、2。

实际目的解析器 `17FE100` 的 component3 分支计算 `context+(0x71+index)*4`，因此两个最终值进入 `context+0x1C8/+0x1CC`。`FD6030` 读取本枪 translator 的 reload 接口缓存 `+0x1F0`，把 `context+0x1C4` 交给 `29CD00`。该 wrapper 的 `+0x90` 槽就是 getter `80CEB644` row4`+8`，声明 `80802A48/method4`，当前 callback 为 `93F6E0`。这个原批量 setter 将连续三份 float 通过 `2E68D0` 顺次写到 reload property `+0xE0/+0x118/+0x150`。因此 index1/2 确实进入有弹/空弹循环基数，不需要猜测单值 setter 的 `dl` 参数。

共享正式 writer 证明已独立执行：schema `80809B23` 的 phase4 postload `160D2C0→1418B10→10F1610` 按原 owner/selector 查询 16 字节方法表，写入 24 字节 accessor row 的 `+8` callback。冻结副本 `docs/evidence/heritage-interface-postload-writer-20261008.json` 包含本枪全部 29 行，以及本枪 row4/7/8/24/28 的签名、原指令回填和精确 callback；无原函数 stub。最小资源 cache fixture 的分配、ordinal、salt、residency 是明确适配，不等同于完成原游戏资源或 actor 初始化。前两节独立审计中保留的“最后桥未知”是各自当时的边界，已由此后续证明闭合。

动态属性原公式为 `Postprocess((curve(R)+A)*M)`：`2E5EB0` 初始化 `A=0/M=1`，经 `2E6220` 聚合有效 modifier；kind0 加 `configuredValue×runtimeWeight`，kind1 乘 `1+(configuredValue−1)×runtimeWeight`。随后先加 A 再乘 M，`2E6B20` 执行配置条件下的 clamp/rounding，最终 derived value 写 property`+4`，循环由 `845F10` 读取。没有证据支持统一额外倍率作用于原起手常量；本轮未冒称所有命名 perk 的 numeric producer 已恢复。

完整普通合同为起手 `Dintro=.5333333611488342`，每轮激活 elapsed0/specialfalse；`Dloop` 取当时有弹/空弹动态属性，feed deadline 为激活时刻加 `.4Dloop`，完整阶段 deadline 为激活时刻加 `Dloop`。本枪 early-loop predicate 恒 false，不能在 feed 时开始下一轮。各阶段原动画播放率分别为 `sourceClipSeconds / phaseGameplaySeconds`，声音 marker 使用相同比例；特殊 flags 对 fraction 的原覆盖分支单独保留，不把普通 `.4` 宣称为所有分支值。

专用可重跑安装器 `install_heritage_native_reload.py` 已安装 4 份生产 JSON 和 3 份 source package 副本；`source_reload_timing` 继续使用合法原曲线/socket schema1，另标 `scope=native_segmented_loop_only`。通用整匣 compiler 的逐发排除 guard 保持，公共 `compile_curve_slots` 仅复用曲线/slot 解码。只读新隔离审计和原 clip 隔离审计均 PASS：仅变更 segmented contract、gun 原 loop 曲线、gun feed/cooldown 摘要和 remote reload length；原动画、声明闭包、marker、声音及其余所有 JSON 值不变。原专用 clip exporter 再跑也保留已经证明的 schema2 时钟，不回退到 clip 时长。Python 19 项 PASS；本轮实际 server/client/JAR 结果等待根线程填入。

当前 Java schema2 已接入生产入口，正在根线程 server/client 验收。只读核对未见曲线或 perk 双乘：服务器从原基数计算 socket/live-stat 曲线比例和现有 perk duration scalar；精确循环秒数随 reload packet 同步，客户端直接覆盖预测值，不再次乘算。起手保持独立常量，各阶段动画和远端声音分别重定时。当前一次 reload session 的循环时长、perks 和每轮弹数在启动时取快照；buff 或 ammo-dependent scalar 中途变化的逐轮重算尚未移植。原 caller 的“每轮重新求属性”与该 MC session 快照边界明确分开，不能将这次接入称为完成全部原生动态 perk 公式。

后续运行验收已完成（2026-10-08，UTC+8 21:30）：服务端两个 segmented GameTest 及一个 whole-magazine GameTest PASS；后者覆盖 49 个已注册物品的 196 个边界。新的 Heritage 服务端断言核对原 40% feed、循环剩余阶段、起手不随 modifier/总 tick 量化缩放，以及真实网络 codec 保留未量化的 loop 秒数；同时检查有限备弹、同型不同实例切换、取消与真实射击打断。

真实客户端六场景 PASS：普通三发 2700ms、大师杰作三发 2500ms、双重装填三发 2000ms、第一发补入后射击、第一发补入后切枪、远端创造模式零备弹装六发 4900ms。客户端检查了实际原动画 runner 的独立阶段播放率；声音检查在引擎 resolve 后读取实际 voice pitch，起手与循环具有不同正确速度，创造远端 14 个实际 voice 全部通过。客户端测试未开启光影；这是阶段时钟/声音验收，不作为视觉材质验收。

`check build verifyGunDataParity` PASS。最终 JAR 已替换到 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`，SHA256 `6ffa49a68a2edddaaf2dd650ac1ad9b1847c149e3baa3fea86448c2a8da46d33`。74 份生产 class、458 份资源逐份与构建输出校验一致，开发测试类未打入 JAR。验收及安装回执位于 `build/heritage-segmented-20261008/native-clock-install/` 和 `build/weapon-native-completion-20261008/`；旧 19:52 的 schema1 验收不作为本次证据。

21:38 追加的原 socket 服务端检查同样 PASS：原候选弹匣 `106909392` 的装填投资 `+10` 实际缩短循环、`2420895100` 的投资 `−20` 实际延长循环；两者均通过正式 perk registry、当前实例组件和新原曲线求值路径，起手常量保持不变。Heritage 服务端场景由七项增至九项，日志 `native-clock-install/socket-tests.log`。这次只扩展开发测试，生产源码和已安装 JAR 没有再次改动。

```powershell
$env:PYTHONPATH='tools/weapon_pipeline;build/weapon-tools/python'
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_heritage_reload_translation_current.py
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/install_heritage_native_reload.py --repo E:/destiny2mod-template-1.21.10
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_heritage_native_reload_install.py
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' -m unittest tools/weapon_pipeline/test_heritage_native_reload.py tools/weapon_pipeline/test_owned_segmented_reload.py tools/weapon_pipeline/test_source_reload_timing.py tools/weapon_pipeline/test_source_reload_outputs.py
```

## 本轮逐轮动态读取语义复核（仅原程序证据）

根线程正在将 schema2 的循环改为逐轮读取当前实例和 perk 状态；本节只补原 consumer 语义，不将上节已验收的 session 快照版本当作新动态版本验收。新工具 `audit_heritage_reload_loop_semantics_current.py` 不重跑 writer 或 translation，固定核对当前 image 的 70 条精确指令，并实际执行两段无 call 的原补弹 min 运算，6 组输入全部通过。证据为 `docs/evidence/heritage-current-native-loop-semantics-20261008.json`，SHA256 `792c12352086aca3f3d8c431516fc283e73c863d58ac71a78aab4a12b90af5cc`。

时长与弹数的读取点并不相同：

| 值 | 实际原读取点 | 普通循环中途变化的边界 |
|---|---|---|
| 起手时长 | `70D1CC` 直接读本枪 definition`+0x140`，非零值 `.5333333611` | 起手不读循环 property，不随循环装填倍率变化 |
| 每轮时长 D | 每次 `17D1C90→2340F0→70CB50:70CE7D`；按当前弹数选 reload property`+0x150/+0x118` | 本轮已生成的 feed/full deadline、actor`+0x40` 倒计时及动画速率保持；之后的 property 更新由下一轮进入时读取 |
| 每次补弹量 | 实际 feed 调用 `70B980:70BC3B→700C50`，`700EBA/700EC3` 读取 weapon property`+0x188` | 若 derived property 已在 feed 前更新，这次补弹使用新值；并非在 loop 起点锁定 rounds |
| 容量和有限备弹 | 同一个 `700C50` feed 内，`700E72/700E79` 读容量，`700EB5` 读备弹 | 当场计算 `min(capacity,oldAmmo+min(reserve,trunc(rounds)))`；两发属性遇剩一备弹或一个空位仍只转移一发 |

`845F10:845F14` 先读取 property`+4` 的 derived 缓存，再进行原解码；其可读体没有调用 modifier 聚合器。已证聚合写者是 `2E5EB0:2E60E8`。因此准确说法是“每轮/每次 feed 读取最新已聚合属性”，不能称 getter 会现场执行全部命名 perk 公式。命名 perk producer 的更新时间、同 tick 内 producer 与 consumer 的先后仍未知。`70CB50` 的 reloader`+0x188` 是 mode state；它与 `700C50` 的 weapon`+0x188` 是不同对象，不能用相同 offset 推断 rounds 在起轮时被写入快照。

普通活动 tick `17D11E0` 减少已经保存的 actor`+0x40`，本枪提前结束 callback `29BC50` 恒 false，完整倒计时归零后才重入 `17D1C90`。因此 `.4D` feed 不应缩短本轮剩余尾段，也不应现场重算动画或声音速度。上述结论限定普通分支；特殊 flags 和外部中断路径不在本次范围。

另一个未闭合边界需单独保留：feed 后 `70BB67` 把 timestamp`+0x198` 写为 `10D1D20` 返回的 `-1`，但 `70B980` 自身对 `-1` 会进入 feed 分支。这一写入**不能独立证明外层只调用一次**；原外层 feed 调用/状态守卫尚未在本审计恢复。MC 协议应保留现有每轮 once-feed 守卫，不能把它宣称为该原 guard 已移植。受保护的最终弹数字段 store 同样仍未执行。

建议根线程的新动态回归覆盖：intro 中变更 buff（起手不变、首轮用新 D）；loop entry 前后分别变更时长（本轮截止点和 rate 不变、下一轮变化）；feed 前变更 rounds（本次量变化且受备弹/容量限制）；feed 后变更 rounds（MC 不重复补入、下次 feed 用新量）；ammo-dependent duration 在前轮补弹后影响下一轮而不缩短当前尾段。服务端 packet、本地 runner、远端 marker/voice 应使用同一轮捕获的精确 D。本节没有运行 Gradle、Minecraft 或声称这些新运行测试已经 PASS。

```powershell
$env:PYTHONPATH='tools/weapon_pipeline;build/weapon-tools/python'
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_heritage_reload_loop_semantics_current.py
```

## 逐轮动态输入已接入并验收（UTC+8 22:53）

生产 `GunItem.tickNativeSegmentedReload` 现在在固定 intro 完整结束、每轮完整结束时重新读取当前 loop 属性，锁定本轮的 `feed_at` 与 `phase_end`。feed 时重新读取当前 rounds-per-feed，执行当前容量和备弹的 min；每轮单次补弹守卫保留为 MC 适配。fractional 阶段起点累积后再量化到 MC tick，不为每个循环额外舍入一次。先前“整次换弹取快照”的限制现已解除；原命名 perk producer 更新次序及全部数值公式仍未完整恢复。

协议升级为12。初始 ACK 携带 session tick；新的 `ServerMessageGunReloadStage` 逐段发送 session、递增 loop index、精确阶段起点和秒数。本地在初始 ACK 前后都不自行播放未确认循环；同 session 的重复、旧序号，以及其他 session 均拒绝。服务端拒绝换弹（包括真实 `GunReloadEvent` 取消）明确回传取消，解除预测动画与本地攻击锁。迟到阶段使用 `seekWithSoundCatchup` 保留已跨原声音 marker；正常播放、声音单独更新与 catchup 统一使用实际 playback rate。远端初始只排 intro，每轮只追加已确认循环，不重放旧 intro 或尚在结束的声音。

最终服务端4个 GameTest PASS：3个 segmented 测试覆盖9项已安装 Heritage 场景、5项旧 schema1 场景和6项动态场景；另一个整匣测试覆盖49个已注册物品的196个边界。动态场景验证 intro 中增益、循环内增益取得/消失、本轮截止点不变、feed 前后两发量变更、备弹耗尽、弹药守恒及真实阶段 codec。

真实客户端原6项回归和新增4项全部 PASS。新增场景包括：中途改装填投资后正式网络阶段切速，本地原声音完整8次；延迟初始 ACK、阶段 seek 与重复/旧 session，完整4次；实际服务端事件拒绝释放预测；远端只有两个已确认循环且中途切速，实际6个 voice。所有声音均在 SoundEngine resolve 后检查真实 pitch。新增远端分支以明确构造的远端实体调用正式音频调度入口，本地分支使用真实客户端/服务端数据包；没有声称运行了第二个联网客户端。测试未开启光影，也不作为材质视觉验收。

`check build verifyGunDataParity` PASS。JAR 已替换至测试 mods 目录，SHA256 `c4334f83f300ecc24a261d671aca44030db4f7c35ad5b196811b459ed11a5689`，`1,259,920,157` bytes。81个生产 class、458份资源逐项与构建输出校验，开发测试类排除。无新分发 ZIP。

本次验收、源码/日志 SHA 和安装回执：`build/weapon-native-live-20261008/delivery-status.json`、`install-acceptance.json`、`client-live-acceptance.json`、`client-regression-acceptance.json`。服务端与客户端原日志位于 `build/heritage-segmented-20261008/live-clock-final-build.log`、`live-clock-client-expanded.log`。此逐轮阶段路径当前接入 schema2 Heritage；整匣与 schema1 保持各自已验证的时钟。
