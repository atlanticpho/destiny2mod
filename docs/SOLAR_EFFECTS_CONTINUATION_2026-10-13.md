# 其余七种烈日手雷原资源接续

本批沿各自技能的实际配置字段提取原资源，没有重新启用已退役的 3474F 共享场地绑定，没有借用烈日手雷 A7BD 层，也没有重画贴图、放大原尺寸或延长原寿命。源安装版本仍为 `245048.26.10.05.2202.v500_live.main`；官方名称/中文来自已存 `official_catalog.json` 的 Manifest 244213 记录，MC 实际行为来自当前 `guardian_native_grenade_gameplay.json`，两种证据不混称。

## 已完成的源提取与转换

工具 `tools/destiny_skill_assets/latest/collect_solar_seven_grenade_sources.py` 沿确切 item/property/wrapper/component 读取 `80803647` 主体，并使用已保留 schema 声明的 `03127261 / +1616 / 8080381D` 字段，解析其 `+112/+136` 两个原 hash64 wrapper 引用。只解析这些 wrapper 的直接组件数组及 typed `80808179` 序列；没有全包引用扫描。引用路径、原文件 SHA、偏移、原 work 节点均保存于 `native_vfx_port_20261012/solar_seven_grenade_owner_trace_run1/`。

| 准确技能与哈希 | 直属第一 pattern / typed 序列 | 当前结果 |
| --- | --- | --- |
| 感应手雷 Tripmine / 2946990961 | 80C2E136 / 80C38F6C | 原 CPU/VS/PS/贴图已转换；命名通道 FCE565B9、Generic 出生输入和 geometry2 缓冲未闭合 |
| 铝热手雷 Thermite / 3969294337 | 80C2EF46 / 80C39472 | 独占粒子 80C39471 已接 MC `field_start`，一次出生；原阶段/数量仍未知 |
| 燃烧手雷 Incendiary / 2581086849 | 80A5BA30 / 80C378B4 | 原资源已转换；两条 CPU 原流存在 VS 读取未写入 lane，其他层需 geometry1/2 或动态通道 |
| 蜂群手雷 Swarm / 3199702642 | 80C2F158 / 80C3B09E | 原资源已转换；原 VS 读取未写入 bank1:3.z，其他层需原 mesh/segment 数据 |
| 融合手雷 Fusion / 1013086087 | 80C2F960 / 80C3CABB | 原资源已转换；FF04497C/C4173DA8 等动态通道及 Generic 输入未闭合；第二 pattern 另有四个可闭合流，未接运行 |
| 烈焰手雷 Firebolt / 2202441959 | 80C2FCC0 / 80C358AA | 独占粒子 80C3589B 已接 MC 实际 `impact`，一次出生；原阶段/数量仍未知 |
| 治愈手雷 Healing / 1841016428 | 80A5A7F8 / 80C35DA3；第二 pattern 80A5A889 / 80C34CB1 | 原资源已转换；命名通道、Generic 出生输入、geometry1/2/4 与独占 Compute 仍未闭合 |

共提取 13 个唯一 wrapper、95 个唯一直属组件，确认 9 个 typed 序列、51 个唯一原粒子声明。47/47 CPU 已解码并转成源表达式函数；47 个原材质的 94 份 VS/PS 运算转译并通过独立 OpenGL 语法编译，保留 31 张原纹理、251 个原 mip，生成替代 mip 为 0。材质回执为 `solar_seven_grenade_material_stage_run1/batch_receipt.json`。

严格 CPU 接口检查 `solar_seven_grenade_cpu_closed_run1/batch_receipt.json` 得到 6 个闭合流、23 个 blocked、18 个 excluded。6 个流为 80C39467、80C35891 及第二 pattern 80C3339F/80C333A3/80C333A5/80C333A6。它们的 8 种种子 × 64 样本只是源 VM/属性闭合检查，不是 MC 原发射器、原阶段或 GPU 画面验收。没有给缺失 Generic 或命名通道填零后称已闭合。

## 两个独占原层的生产接入

工具 `publish_solar_other_grenade_source_layers.py` 发布独立 `solar_other_grenade_source_profiles.json`；原有各 profile 不扩散绑定。新增两材质、两 live CPU 流、两绑定，发布清单 29 项，其中 19 份原 mip 与旧资源字节一致，因此新增唯一运行资源为 10 项。原两颗粒子寿命均为 5 秒，不续生。

| 当前绑定 | 原资源链 | 明确的 MC 适配 |
| --- | --- | --- |
| 铝热 3969294337 / `field_start` | 80C39471 → CPU80C39467 / raster80C3946C | 实际 MC 投掷接触后创建场地时单次出生；原 5 秒寿命保留，真实 `field_stop` 可提前清掉。MC 场地本身为 80 tick，未改成长 5 秒 |
| 烈焰 2202441959 / `impact` | 80C3589B → CPU80C35891 / raster80C35899 | 实际 MC 玩法释放光束的 `visual/impact` 事件单次出生；原 5 秒寿命保留，取消作用域由服务端显式事件维护 |

保留单 COLOR0、原非零 alpha、`ONE / INV_SRC_ALPHA / ADD` 混合、原 CPU 颜色/尺寸/运动/时钟方程、所有原 mip 和 sampler。源 PS 不读 t11/t13，加色环境块没有移除或替代；可选场景遮挡仍按现有明确 MC 适配关闭，实际 MC 深度由既有深度桥供应。两个最终 MC shader wrapper 已实际独立链接通过。它们仍经现有 MC 色彩目标，原版后处理、视觉匹配及原阶段均未恢复。

`NativeSolarLayerRuntime.java` 新增独立 bundle 准入和原 PS SHA/混合校验。旧 `published_bindings=18` 与 `published_source_event_bindings=8` 不变；新增独立 `published_other_grenade_bindings=2`。所有新增出生都不通过旧 authored/global emitter 门。

初次接入发生可避免的名称错误：按枚举顺序误把 3969294337 标为 Incendiary、2202441959 标为 Tripmine，并据错名反选事件。原 owner/particle/CPU/material 链没有串技能，但 run1 的 MC event 映射错误，保留为不适用证据。现发布工具在写入前同时按哈希断言 `official_catalog` 名称及 MC gameplay behaviour；当前正确为 Thermite/field_start 与 Firebolt/impact。run2 的旧 exact-copy helper 拒绝替换已有 profile，旧 profile 未被破坏；run3 使用全 SHA 预检、完整备份和原子替换成功，未覆盖旧回执。

当前安装回执 `solar_other_grenade_installation_run3/receipt.json`。纠正后 profile SHA256 `010a7034f099b8144f28b1289929fbe2a26f1cc9a5d40015cea0ecdf4e45f06f`；旧错误 profile SHA `35439c23e33ff543c80c8010bbf22806152b4f7d3cde97201135c5df00a25698` 保留在 run3/before。

## 加载失败与最小 schema 修正

根代理首轮第九层客户端加载新 profile 时，在 `NativeSkillLiveFieldUniforms.validateRows` 拒绝空 `generic_rows`，尚未运行任何技能用例。这两个原材质只要求 Particle77，不读取任何 Generic，8 种种子的 render_rows 均非空且 generic_rows 均为 `[]`，没有缺失已消费参数。

最小修正仅允许非 null 的空 Generic 数组，render 仍必须非空并走原范围/AST/有效 lane 校验；空 Generic 不产生任何 shader provider，不添加虚假零行。提案、diff、原两材质无 Generic 消费的证明及前后源码 SHA 保存在 `solar_other_grenade_empty_generic_schema_fix_run1/{receipt,installation_receipt}.json`。修后 `NativeSkillLiveFieldUniforms.java` SHA `41bf705174b40a56a0f025d3de62d282322ec421809825e14421d743954f6605`；全部资源 SHA 不变。失败首轮保持 0 技能用例，不能记为运行通过。

## 独立客户端 QA 准备与边界

`solar_other_grenade_client_stage_run1/` 已准备两例、六图夹具，独立 buildDirectory/gameDirectory，不重播旧动作基线，也未由本子任务启动 Gradle 或 MC。它从根代理新的第九层 contract union 保留每项旧 SHA，只按已安装回执追加资源；任何旧资源字节变化都会拒绝准备。

Firebolt 首次正常 C2S 选择/付费施放检查原 5 秒寿命自然结束，第二次付费施放（仅隔离 QA 重置冷却）通过真实 SOLAR→ARC C2S 请求检查 `impact_stop`、清零及 12 tick 静默。Thermite 通过真实 C2S 更换手雷选择检查 `field_stop`，另一次付费施放后真实致死伤害检查死亡清理。每个技能保留 before/during/after，最后检查退出世界计数与 tombstone 清零。实际运行和人工逐图结果由后续独立回执补充。

截至本文件写入：source 已提取，源程序/材质/纹理已转换，两独占局部层已接入；新两层 MC 用例、可见像素、真实多人和完整原版视觉均尚未验收。其余五雷和三种猎人飞刀的动态生产者/原分支缺口保持开放。本批不把 47 个 CPU 解码、94 份 shader 编译、29 项发布资源或两个局部绑定称为全部烈日技能完成。

### 独立两例 QA 的首轮格式失败

首轮原始回执 `build/native-solar-other-grenade-client/solar-other-grenade-1791877549447/receipt.json` 明确 `passed_layer_wiring_checks=false`，在 phase0、case0、截图0 时因 `UnsupportedOperationException: JsonObject` 退出；Gradle 的完成信息不构成运行通过。原因是沿用旧 event_mrt 夹具对 `retired_absent` 直接 `getAsString()`，而当前 union 的条目为 `{resource: ...}` 对象。此时生产 profile 已加载且 `published_other_grenade_bindings=2/rejected_layers=0`，但还没有技能用例。

新 `solar_other_grenade_client_stage_run2` 只修 QA 为严格读取 `object.resource`，并在 contract 准备时提前验证 60 个对象形状。原失败 raw/log/freeze/contract 均逐 SHA 保存于新 stage 的 `failed_run1_evidence`，没有覆盖。新 build/game 目录为 `native-solar-other-grenade-{build2,client2}`；按根代理第九层 stage2 的原 union SHA 冻结 524 资源和 2029 输入，freeze SHA `e952965cd27d4d77f8553ea472d979dda2dbc6233e2984a0a6316f2c52da4bcf`。本次准备没有修改生产，也没有启动 Gradle/MC；新两例运行结果仍待原始回执确认。

### 第二轮合法取消时点失败与第三轮 QA

第二轮原始回执 `build/native-solar-other-grenade-client2/solar-other-grenade-1791878023210/receipt.json` 的整体验收仍为 false：Firebolt 的原 5 秒自然结束、实际 ARC 切换/impact_stop 子例完成，Thermite 已有真实出生和 during 图，但在 phase10 等待取消选择失败，共完成1例/5图。原记录为 Thermite during 后服务器 tick257468、busy2；选择请求在线路观察 tick257469 发出，最终选择仍为 Thermite，实际 field_stop 到服务器 tick257540 才出现。

`GuardianSkillSelection.select` 在 ARC_BUSY 或 ABILITY_CAST 非零时会同步状态并拒绝选择，因此这些证据支持“QA 在正常收招忙碌期过早发请求”的推论；原回执未记录服务端处理瞬间的 busy 值，不能把那个瞬间当作直接观测。生产合法性规则未改。根代理人工查看5图，仅记录 Firebolt 小橙黄点、Thermite 很淡橙斑的局部可见性；场景原有青色平板/NPC 没有本层归属证据。

第三轮只改 QA：取消前等待最新服务器 state 的 busy0/abilityCast0，确认原 field_start 与 source birth 仍活跃，然后发送一次真实选择请求；回执保存取消前状态，要求实际 field_stop 在该状态之后0–12服务器tick出现。复用隔离 builddir2、独立 gameDir3。第二轮 raw/log/freeze/contract 和5张原图逐 SHA 归档到 `solar_other_grenade_client_stage_run3/failed_run2_evidence`。第三轮冻结仍为524资源/2029输入，freeze SHA `121dbbc5979bb44adf1c3400730d526c4e6109e98cd38f4ec8d71ea7a4691be3`；生产源码和资源没有变化，最终第三轮原回执仍待确认。


## 根代理最终实机补充

最终solar_other_grenade_client_stage_run3真实客户端两例通过，raw SHA7b86636f5cfa01f4aff36490cbb68625d34a579ace63e7e569512e3b028d7420。524资源SHA一致、60退役缺失；烈焰原5秒寿命、真实ARC切换impact_stop，铝热合法可切换阶段后的同id field_stop、死亡及退出清理均通过，652次源draw、6原PNG。逐图只见烈焰小橙黄亮点和铝热淡橙斑，完整光束/火墙未恢复；原调度、原阶段、D2视觉匹配和真实多人仍未验收。

首轮对象清单读取错误为0case/0PNG；第二轮QA过早发出忙碌阶段的铝热选择请求，批次保持失败（1完成case/5PNG）。第三轮只改QA等待busy0/abilityCast0且场地源仍活跃再发一次C2S，原生产合法性、源粒子、贴图和寿命均保持不变。完整原字节分别存solar_other_grenade_actual_run1/2/3。审查包与全部续接范围见 [主记录](SOLAR_CONTINUATION_2026-10-13.md)。
