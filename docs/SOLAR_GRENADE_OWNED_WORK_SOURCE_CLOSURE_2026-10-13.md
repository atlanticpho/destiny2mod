# Solar Grenade 2216698406：新增 owned Work 27 / 38 / 5 源闭合

本轮遵守整技能资源完整前禁止单层测试的门槛。仅锁源解包、原可执行映像反汇编、语法树解码及保存未注册 Java；没有执行表达式、原回调、VM、Java、GL、MC、Gradle 或编译。所有材料和子实体仍须进入整技能统一闭包，本文不代表技能交付完成。

## 实际 owned 范围

截至 2026-10-14，上游递归图更新到 `solar_grenade_full_source_closure_run1/recursive_owned_work_run20/report.json`。本文这一批是实际 wrapper / sequence 边，非全局 hash 扫描；33 个 kind 27、8 个 kind 38、3 个 kind 5 的每一条源 Work、分组、时钟 bits、原 flags、bound inputs 和表达式均保留。后续新增 Work 类型另入整技能主账本，本文不把这一批当作全部技能。

| 源 sequence | kind 27 | kind 38 | kind 5 |
|---|---:|---:|---:|
| 80C31066，owned by 80C3BA57 | 29 | 3 | 0 |
| 80C3109E，owned by 80C3BA81 / BA83 | 4 | 5 | 0 |
| 80A5B717，owned by 80C3A65F | 0 | 0 | 1 |
| 80C3106B，owned by 80C3BA81 / BA83 | 0 | 0 | 1 |
| 80C310A7，owned by 80C3BA42 | 0 | 0 | 1 |

这些是源声明数；BA81 与 BA83 共用 sequence 时保留各 actor allocation，不能按资源 tag 合并运行态。

## 原注册和时序

- kind 27：10F5C0 注册 start `172AEA0`、stop/end `172ADD0`（表 +10 / +18）、tick `172B050`（+30）。duration override 为 null，使用原 Work clock。不是渲染占位节点。
- kind 38：同 initializer 只注册 start `172BE70`，原表没有 tick/end。
- kind 5：3407E0 在 `B1F3F0()` 且 caller configuration +8 非零时注册；start `343170`，stop/end/另一清理槽 `3414E0`（+10 / +18 / +28）。保留该条件；部分 bootstrap 的零不是合法默认值。

kind 27 的 29 条 BA57 Work 均瞬时：duration / flags 为 0，period +190 为 0，+188 / +189 / +194 / +195 / +196 均为 0。原 clock 安装 runtime +4 / +8 后，start 在有限时钟、duration 精确 0 时发出 weight 1、consumedSpan -1 的一次请求；tick 跳过这类瞬时 Work。

3109E 的另 4 条有真实 delay，两条 flags 8 使用 indefinite 时钟及源 period。`172A490` 累积 delta、除 period、tick 调用原导入 `floorf`，保留余数。向 `172A580` 传入的是 weight = count、consumedSpan = count × period；不能用单个 period 替代批量消耗跨度。stop 在源 +194 为 0 时还会保留不足一个周期的按比例结算。每条 Work 单独持有 accumulator，不能把同组件调用合并。

所有 8 条 kind 38 的 +24..+27 都是 `[0,0,0,1]`。它们只走原关系分支：`D6A30(sequence context +24)` → `799720`，比较 sequence actor +2C 的 entity +4C 与原 resolved owner；相等走 `256F30`，不相等走 `63C100`。duration 字段不推迟 start 回调；仍须先经过各自原 group / Work admission。

## 组件和实际 activation

33 条 kind 27 的 source +30 direct tuples 共引用 16 个组件：`80C3BA46..BA53` 和 `80C3BA7C / BA7D`。它们全部是原 `3F70` definition @E0 ↔ `3F6F` runtime @B0，已锁提源 bytes。

BA46..BA53 的 label `8E2155ED` 与原 A713 registry index 375 / 已编译 bitset 互核，其 211C feedback 数组为空。BA7C / BA7D 的 labels 与 index 4 / 366 互核，各有真实 24-byte 211E row @656；ref @664 的 hash64 `DCA18153219C0000` 在当前 package index 唯一解析为 `80C3A6CF / 808031DE`。A6CF 已锁提并交给反馈 / 资源递归继续展开。

真实调用边为 `172A580` 的 source30 / selected actor / `1723270` 条件 → `EDAE80` 原 type / availability / request construction → `1743100`。后者查询原 actor 或 parent 的 native interface `80804099`，命中走 `845AE0` 的 runtime method 5，失败走 `EDB2A0 / EDD1F0 / EDC220`。这不能直接冒充碰撞的 `84DBC0` receiver。接口查询和实际 receiver admission 仍是整技能明确输入。

## kind 5 的正式材质路径

三条 Work 的 source +24 都是 `80C3A6F6 / 80806CEF`，source +49 = 0；+50 的 9205 和 +90 的 9204 两端源表达式都是原常量 1，已按实际结构分开保存。A6F6 +70 是正式 9BE3 typed array，指向五个 `80806DAA` 材质 `80C3A6F1..A6F5`；+80 指向 `80C3A7A6 / 80806DA1` 的常量通道，+84 原 priority 是 float 2。材质和纹理由共享 effects 分支完整展开。

原 start 先分配 12-byte entry，保存 A6F6、sequence context +24、Work index；它通过 10F1190 独立选择目标 actor，再查询 `9436` provider。stop 先从相应 provider 解绑当前 handle，再释放并令 runtime +18 = -1。不同 owner / Work 的 handle 不混合清理。

当前原 native interface entries 从 +30 开始，stride 24：`DBF7B0 +48` 是 **method 1**，`29C5B0 +60` 是 **method 2**。早期 work run4 的文字“slot 0”已由后续收据明确修正，原 bytes 未变。

actual `80C3564A` 的 runtime 是 **6D8A**（不是口头误称的 6D8E），继承 9432；definition 6D8F 继承 9433。9436 的三个 abstract signatures 与 9432 的 registered implementations 逐项对应：getter `DCBB0`、append `1448F80`、remove `DCB70`。四个 slot 的源 handles 均为 FFFFFFFF。append 先选空 slot；满时只允许按 `18D7870` 的源 priority 替换符合条件的 slot；remove 仅移除第一个相同 handle，保留其他来源。

原实际 draw consumer 是 `3434E0` / `18DDB40`。它按 model +9C slots 和 mask 选择 A6F6 的原材质索引，找回实际 Work，读取原 clock / runtime +1C，计算年龄与强度；将 A7A6、sequence +390 及 +1A0 object channels 经 `19107B0` 填到原 0x90-byte override block。无 provider 或原索引 -1 时不制造新材质。

## 命名通道和候选代码

31067 的 12 个 channels、真实初值 bits、811 namespace、wrapper bindings 已入收据。kind 38 的三个 group 分别绑定 785EC41D / 520E036D / 9757632B，range 为原 `[0.4999, maxFloat)`，均是 optional imports。未绑定时保留原模板，不强制触发或跳过。559A5DC4 的 object opcode 13 已在本版 VM dispatch `446690[13] → 4440D4` 确证为 `a + (b - a) × c`；只解语法树，没有运行 VM。

未注册 `NativeSolarNamedInputSources` 当前保存实际 owned 的 **12 graphs / 173 channels**。除旧 5 graphs / 96 channels 外，已纳入 30E65、31067、A5B716、310A4、33ECE、31161、D8E5E7。完整保存源 bytecode、namespace、依赖、插值描述和各实例 raw state；不会将 unsupported 表达式替为默认值。每个 actor allocation 单独构造；12 图的原 peer capacity 均为 8，源码 active/high-water 为 0。

新未注册 `NativeSolarOwnedWorkCallbacks` 保存上述 27 / 38 / 5 的明确时序。原 actor query、组件 request admission、模型 provider 是显式 bridge；未接生产入口，未编译或运行。它与资源完整、整技能接入、游戏验证是独立状态。

## 冻结证据

- `solar_grenade_owned_work27_38_5_closure_run6/report.json`：SHA `975d9e854fecf6d98b1bbf9f89d9fb3d34429d03a4e5e74f6b367843f08b34c6`，完整 33 / 8 / 3 源行与源资源、原注册、语法树及候选 Java 快照。
- `solar_grenade_kind5_model_provider_closure_run3/report.json`：SHA `f76f70bb9e523b14c086bb2674d6b792b0fb05cf6651d41dd45156c0a152f971`，原 native inheritance / signature / draw consumers / floorf import / Java 快照。
- `solar_grenade_named_input_integration_run4/integration_spec.json`：SHA `bdf92a5caf9614994af26577ffe63bbb3d8009b16989c28fd119a06719254ead`，12 / 173 及 literal peer 存储。
- `solar_grenade_named_graph_java_run7/receipt.json`：SHA `49d4d9889aedda646945aa284b47ba4f23b3c5cb51fa2b07e04ff53b832aa3c5`，新增原 E2680 创建快照构造入口及 property activation。
- `solar_grenade_sequence_graph_bindings_run4/report.json`：SHA `1afbe6f13916779d1a28e016e27dc21939c101e0abdcd50a60f8b6eff7392057`，最新递归图 52 条 bound-index 到实际 wrapper / graph 通道，0 条未解析。
- `solar_grenade_owned_group_bindings_run3/report.json`：SHA `97216765089919036970b7da9e03f2252564e373aa1d6456c590804a83dad73a`，17 个 sequence 的 175 组、55 range / 4 tag predicates、13 kind6 gates。
- `solar_grenade_actor_graph_bridge_run1/report.json`：SHA `24f5c8ae6f8cbeef67aaa61cdfbeaaa13893bc9da1f24369cc8084029f193552`，实际 Work2 / 414428AF ports、MC actor/frame 候选桥及 12 份候选 Java 快照。

以上目录均位于 `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012`。原阶段 2 / 3 image、EXE、package 版本和源 SHA 锁保留；失败的早期静态解析目录保留，不覆盖成功收据。

这些源闭合还须与其他分支的反馈、材质、actor 生命周期及整技能阶段统一接合。A77F 的 72AC5D68 / D2163A00 / FF04497C 在本次基础施放中保留原模板值已有 16 个 owned 组件 / 259 callbacks / 443 个原直接调用函数的固定点证据；不再把任意未来引擎事件扩成这一施放的资源缺口。未来真实 namespace admission 端口仍保留。图阶段 / E2370 forwarding、真实 actor tags 与整体生产接线是候选桥的明确 owner 输入；没有据此宣布全技能源完整或解除测试禁令。
