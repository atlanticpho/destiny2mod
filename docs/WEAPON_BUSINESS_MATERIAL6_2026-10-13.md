# BUSINESS-04 / MATERIAL-06 当前资源与生产接入记录

本专题只记录营业时间、隐士、神性剩余特殊材质和营业时间原射速输入。职业/元素代码、用户模型和动画未修改。总清单问题没有因本专题局部通过而自动关闭。

## 当前来源

- `DESTINY2_LATEST`，Steam build `25753312`，2458 个包。当前包指纹 `38ac909dd2b1cf75c4dae79aa134aade89af150111d4348bed81f8b0f09a0f7c`。
- 当前 EXE SHA256 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`。
- 本次材料、模型和组件重新从当前包读取：`build/weapon-six-items-20261013/business-material6/current-source/`。提取使用现行 Charm bridge；没有运行旧导出或拿旧图片做正确性参照。
- 先前“七材质批次漏纹理”的判断已撤回：复核原文件的 Pixel stage，`80CF605B` 已含 slot 4、5。该文件 SHA256 `6a95ee303aeaf1dcbc9b891c36d7f1bfc48a2d4b92e95d730295a3d1347bac5b` 与最初 BA18 来源回执相同。单材质重新读取及原 tag64 核对作为独立确认保留；没有证据证明当前提取器发生漏绑定，不能把分析摘要中的空值当作原始资源状态。

## 神性 BA18：已生产接通，实际像素已观测，整轮稳定来源复验待完成

原 VS `d3a5d1336b90e46525f35e1c77054e4077e21031922eea668c8c9a5292902777` 以原颜色 R/G/B 分别选择 X 方向的三组 clamp 位移。当前来源是 16 个顶点组成的四个重叠四边形，位置/UV 相同而颜色不同。原转换的模糊位置匹配无法区分这些顶点。新增共用准入仅在完整索引拓扑、每个位置、法线、UV 都与保留模型一致时使用原索引；手改几何或不匹配属性仍拒绝。

输入来自同一神性拥有者的 `80CEC379`：index 94 `64590948` 从 index 145 `79FD498A` 取值，保留原 `808095B9` mode 2、rise 8 / fall 2.5；再由 `811C9DC5:64590948` 导出到已选择的 `80D0E8D5 / 80CF2998`。父 ADS 叶采用已明确的 MC ADS fraction 适配，未冒称原连续输入发布时序已恢复。第一人称/世界状态隔离，避免世界视图借用第一人称的插值状态。

最初另一份 ADS 研究回执只是本日重解析既有 raw，不足以证明当日重新读取包。已补当前包重读组件和逐字段对应：`fresh-scope-binding-receipt.json` SHA256 `09ae63648ad876ad48aa5588854a6131547642f310d57634952ee35cf4d72818`。本结论以补充回执为准。

生产模型 SHA256 保持 `7d1f481be281bad56b407156558046cfedb1445260f97ac3d3d9e6d4c71e0d33`。BA18 仅增加 `vertex_deformation` 与 `object_scope`，不替换模型和动画。来源/变更回执位于 `business-material6/apply-receipt.json`。

独立数值检查 `numeric-second`：7 项映射准入测试、1164 条原算术与实际 Java 断言通过。`numeric-first` 的独立 javac 缺少 Minecraft 依赖失败保留；第二轮使用现行解析出的真实依赖，不使用假类。命令：

```text
python tools/weapon_pipeline/check_current_colour_clamp.py --out build/weapon-six-items-20261013/business-material6/numeric-final
```

本轮 Photon 已观测到真实提交顶点的位移与 HDR 像素贡献，详见后文首轮实机记录。该轮因并行元素源码变化被整体判为 FAIL，不能作为全源码稳定验收通过。

## 隐士 605B：第二批已接通，实际像素已观测，整轮稳定来源复验待完成

当前 PS `db355f8e293b76929ff4194271d01944a3d8063eda78e7927bce0bf406c73231` 与 VS `138b3da49e7a2edfd002eec8b48dd68690467d4c6d8e8d7171dbb69aecabd0f3`。当前 `80D0D131 / 812EBF93` 的该部件全部 8 个源顶点为 `[1,0,0,1]`，原 VS 将颜色送到 PS。故 G 阈值与 B 数字分支对这个实际部件贡献严格为零；不是把未知输入设置为零。

红色分支仍必须消费真实 `50BC8D0A.x`，控制 `cb11.z = 0.5 + 0.5 * x / 3.14159`。已从隐士自己的 selected-art 图 `80CFDFFC` 恢复父边 `5F6317D5:369E2D86 → 50BC8D0A`，并重新提取 17 个当前 tag，校验 15 个正向 actor/binder 依赖。详见 `divinity/recluse-parent-direction/fresh-direction-receipt.json`，SHA256 `53fb27138db64100afceca3756ce85084bd932571801d42ca794f319f57436f6`。MC 使用当前持枪者的真实视向，原 live parent/actor override 选择仍是适配边界。

生产共用 variant 57 根据原 PS/VS 与属性能力准入，无武器 ID 分支。使用原 slot 4 的 11 级 mip、原 s3 实际 sampler（MIN_MAG_MIP_LINEAR，bias -0.5，wrap），RGB 为 `mask * cb9 * cb17` 后乘 `cb18.x` 并预乘 alpha；输出 alpha 保持原值 0。原 G/B 输出寄存器保留在证据中，不进入运行时。现有 Frame 8 = 0、曝光/大气/可见度中性适配仍明确保留，不宣称原渲染场景恢复。

候选阶段的 `recluse-candidate/native-receipt.json`：36 个实际原 DXBC / GLSL 对比（6 足迹 × 6 方向），最大 normalized 误差 `2.562450447385345e-7`。36 次改变 G/B 寄存器的原 PS 测试保持逐像素相同，另 3 个非红选择器原 PS 产生不同图像，证明不能泛化成任意颜色。首次 oracle 因 Python 对最终未使用向量 lane 的 `0/0` 抛异常；第二次按源 swizzle/merge 的实际使用 lane 裁剪后通过。失败日志未删除。正式应用后已对生产展开 shader 完成同样 36 场景 / 39 控制验证，生产回执见后文。

准入负控覆盖绿色/蓝色/近似红色/缺色、手改模型拒绝、blend 变化、实时方向未被冻结、错误父 namespace、不同 owner 图冲突，以及缺失/过期当前正向来源证据。

## 明确保留的开放边界

- BUSINESS-04：监听者、敌我、双阶段 tail DSP 和已交付 MC 15 Hz 补充不重做。原 barrel `80802A9B` selector 29/30（slot 12/13）与 `+1310` 已定位，但所选营业时间实际 effect/perk 对 setter 的 magnitude 尚未闭合；不能由 6 Hz 基数猜 2.5。`native_max_rate_recovered=false` 保留。
- 营业时间 `80D08C3E` 的原 TFX 81、`80D08C44` 的深度 MAX blend 和真实动态输入、`80CF6835` 的原 TFX 31 与 render-global 通道仍未完成。`BF74EA1A` 已实现的原旋转输出保留。
- 隐士 `80CF9530` 的原 TFX 31 与动态 render-global 通道仍未完成。`80CF61B0` 原程序实际读取整数屏幕缓冲的 bit 3 选择信息；当前没有该 MC 消费者，不能替换成固定轮廓。
- 神性 BA18 的本次位移不代表完整神性材质、9F03 冷却输入或原世界 FX 都已恢复。
- 本次专题没有远端多人验收或最终安装回执；不得把独立数值测试当成实机关闭。


## 第二批正式应用与来源冻结

605B 已在现有文件 SHA 前置核对后应用，原件备份位于 `recluse-candidate/production-before/`；`apply-receipt.json` SHA256 `5efc83d12d944219499d4304ac9d045b76fd436198d3720a5ed42802502709d4`。本批为 `NativeLensRenderer`、共用 lens core / simple optics 两个 include、`source_lens_runtime.py`、新增 `source_vertex_mask.py`、隐士 lens 配置以及 11 级纹理引用闭包。隐士模型 SHA256 保持 `2a66e5b2241e2344a2eeb9dd9d5d6302a93e24cdf3e776e855e77fdc1d774808`，未触模型或动画。

已对实际生产展开 shader 重跑原 DXBC 对比：`native-production-receipt.json`，36 场景 / 39 控制全部通过，展开 GLSL SHA256 `c36718cd9d184a5ca94c0ddbe41e8d4199c65051c2ac7670a6be1eaf5c32ddf0`。这是独立 GPU 算术/采样验证，不是 Photon 实机验收。

14 项新准入测试通过。另 28 项现行共享工具测试通过，范围为 lens runtime/assets、material inputs、vertex mapping、actor camera refresh、material scope。第一轮共享测试因独立 Python 路径缺 scipy 未加载 actor camera 测试，失败日志 `shared-source-regression.log` 保留；第二轮补现成 `build/weapon-tools/python` 后运行实际 28 项通过，日志 `shared-source-regression-second.log`。

正式重导接点增加严格当前正向来源门禁：读取本枪 catalog.game 重新计算包身份，核原方向 proof 的当前指纹、报告文件 SHA、报告内部指纹、依赖集合及每个 raw SHA。缺失、过期、错误父 namespace 均拒绝。已预绑定层从通用 binder 的再次扫描中排除，避免证明材料中保留的死 G/B 分支重新引入另一个 pattern owner；其 raw VM 完整保留。多个实际活跃 owner 冲突仍显式拒绝，不做全局同 hash 借值。

Photon 首轮四武器检查已完成，实际像素证据与来源稳定性失败分别记录如下。本专题不宣称安装或 MATERIAL-06 全部关闭。


正式 `compile_runtime → generic binder → merge` 入口已用新鲜最小原输入复验：重新从当前包读取 `80CED3F0`、`80CEC4E3` 以及这张图实际绑定的 6 个 shaped endpoint 组件，不使用旧产物证明。负控沿旧未过滤路径确实重新绑定 `10/15/16` 并产生 `80CEC4E3` owner 冲突；正式路径输出仅 `80CFDFFC / slot 11`、无 gaps，原层未变、完整 raw proof 仍含死分支。回执 `recluse-candidate/fresh-flow-receipt.json` SHA256 `f826f7737d1aa1e9f0676a6d204588058bdc3a060f26713c1933283fea30c2eb`。这是最小当前资源编译链验证，不等于完整目录重导或游戏验收。

## Photon 首轮实际记录：四武器完成，整轮来源稳定性 FAIL

`photon-materials-integrated-first` 于 2026-10-13 12:46:38–12:50:01（UTC+8）执行神性、提库乌、营业时间、隐士四武器检查，实际完成 4 案，Gradle 退出码 0。实际启用 `photon_v1.3a + Clrwl_1.0.5.zip`，包 SHA256 `7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`。开发 witness 记录实际提交 buffer 与该层 HDR RGB 像素贡献，没有注入材质输入。

| 本专题层 | 真实生产 draw | 实际输入与过渡 | HDR RGB 像素贡献 | GL 错误 |
| --- | ---: | --- | ---: | ---: |
| 神性 BA18 | 598 | 输入 0→1→0；31 次过渡 draw；实际源顶点最大位移 2.85 | 327 | 0 |
| 隐士 605B | 718 | HIP / ADS / released 三阶段；真实视向 x 范围 `[-0.02070874, 0.32108137]` | 508 | 0 |

两层观测的待提交队列与实际顶点 buffer 一致。范围为本地集成服第一人称；没有第三人称或远端多人验收，不能推及完整神性/隐士材质或残影问题。

**该轮 wrapper 总状态为 FAIL。** 运行期间两个 Solar 元素源码文件发生变化，`production_sources_unchanged_during_run=false`，失败原因是 `Production sources changed during actual client execution`；测试源码保持不变。上述完成案与像素记录保留，但不能据此宣布全源码稳定 PASS。根线程将重跑同一四武器批次。临时配置已精确恢复，用户配置未修改。

回执位于 `build/weapon-six-items-20261013/photon-materials-integrated-first/`：

- `run-acceptance.json` SHA256 `00859e6a77cc27a79a0bb435c8cf2e1f51304325981e3764d0deacca37466855`，保留整轮 FAIL。
- `actual-client-receipt.json` SHA256 `ff2e003e3054d43fdb746a36190fc37be73d0a510dd4c6410dea7fb9853c20b8`。
- `diagnostics/six-item-ba18-draw-witness.json` SHA256 `80a54636616e156c7cb9f2e4abc56672e33e0488201678f301e2e625039f0de3`。
- `diagnostics/six-item-605b-draw-witness.json` SHA256 `e639f7a2b257dbb16bdec0aa0c12229de781aa2343ebee4b265c30b80e89623b`。

最终四武器复验 `photon-materials-integrated-final` 再次完成实际检查：605B为714个实际draw、567个HDR像素、真实方向x范围-0.01236772～0.36201948，三阶段均有像素且GL0；BA18为608个实际draw、32个过渡、327个HDR像素、原输入0～1及位移2.85。根线程查看最终神性与隐士ADS截图。该轮期间元素新增技能HDR文件并改动Solar运行层，wrapper仍因生产来源变化判FAIL；不能把这些部件可见证据写成当前全工作区稳定验收。精确清单见主记录及 `concurrent-source-drift.json`。

`business-cycle-photon-current` 随后以稳定生产清单 `65069c46c2cc5b101fb1f1f40aae4d28e3cdbe769072619ce2eb6ab68d20e175` 实际通过专用Photon循环：173次服务端确认射击、2656渲染帧、服务器原spin／转轮／实际材质输入最大1、射速6→15次/秒、音频实际pitch最高1.7817974、PCM underrun0、GL0；真实换弹补弹、切枪、原距离尾音旁通／两阶段DSP、同流跨阈值、迟到异实例消息及持射时资源重载清理均通过。远端部分是集成服实际tracking通知与画外ArmorStand的呈现／音频生命周期，未覆盖独立远端客户端。这个通过不恢复原15Hz额外modifier的未知caller/magnitude，也不关闭BUSINESS-04。

用户的元素接入仍在并行。按用户要求，统一 `build`、正式核包与安装等待元素接入稳定；本轮只执行武器测试、开发编译和 `check verifyGunDataParity`，结果与来源冻结分别见主记录，未声称统一交付包已安装。
