# 神性、营业时间与材质六项续修 — 2026-10-13

本轮范围为 DIVINITY-01、DIVINITY-02、BUSINESS-04、MATERIAL-01、MATERIAL-04、MATERIAL-06。运行环境仍是 Minecraft 1.21.1 / NeoForge 21.1.233 / Java 21；目录名不是运行版本。用户本轮再次确认“仍在接入，先完成武器测试”，保留此前“等元素接入稳定后，再统一构建并安装”的要求：本轮做开发编译、武器测试及相关检查，统一 `build`、核包及正式安装顺延。

## 生产修复及范围

神性 `80CFBA18` 原顶点位移已接入。该网格有四组位置、UV、法线均重合，但原顶点颜色不同的 quad；原转换器按属性匹配会将它判为颜色歧义。共用转换路径现在只有在完整索引拓扑及全部属性一致时才保留原索引对应关系，歧义或拓扑改变仍拒绝。现有用户模型、动画未重导。

`NativeLensRenderer` 的位移验证允许已验证的 `object_scope` 输出。神性自身 `80CEC379 → 80CF2998` 为 `64590948` 提供原 rise 8 / fall 2.5 插值结果，原输入的精确 parent 边继续使用明确标注的 MC fractional ADS 适配；不是给未知 prism 输入猜值。含该 parent 输入的图区分第一人称／world 状态，其他 firing 图保留原先的单次固定步求值。详细原来源及适配边界见 [神性对象输入](DIVINITY_BODY_SCOPE_AND_OPEN_INPUTS_2026-10-13.md)。

这是现有独立透明部件的 16 顶点位移，没有改为逐帧上传整枪，没有改变常驻 VBO、GPU 蒙皮或用户光影设置。没有为 Photon 或某个 weapon ID 增加生产渲染分支；实际客户端按用户要求仅运行 Photon。

隐士 `80CF605B` 通过共用 `source_vertex_mask` 准入与 variant57 接入。仅在当前原索引和所有顶点颜色均精确为 `[1,0,0,1]` 时折叠原 PS 不可达的 G/B 分支；非红、近似红、缺属性、改拓扑均拒绝。仍消费本枪真实 parent 方向图 `50BC8D0A`，保留原 sRGB 纹理、11 级 mip、sampler3 的 `-0.5` bias 及 alpha=0 的加法发光。没有按武器名删通道。正式 compile→merge 只将原存活 slot11 交给运行时绑定，完整原 TFX 留作证据，避免死分支被错误重绑到另一 owner。

遗赠 `80D0307F` / variant16 发现实际采样缺口：先前固定 mip0，未消费原纹理的 9 级 mip 和原 sampler。共用 shader 及现行转换器现要求完整 mip 尺寸链，接入已有跨 API 三线性采样，保留原 `MaskLod=(-0.5,0,8,1)`；9 张纹理已存在于共享资源库，本轮没有新增或重导模型。这个采样修复与其第三人称实际深度遮挡分别验收。

原 Object VM `0x0A` 新解码为 `not_less_than(top, previous)`，接入共用转换器和两个 Java 求值路径。它与 TFX 同编号比较运算不同，旧路径此前明确拒绝该指令。本轮没有因此给未知 C33 或 prism 输入添加猜测值，也没有改变现有生产对象图。

## 六项状态

| ID | 本轮状态 | 仍需保留的边界 |
|---|---|---|
| DIVINITY-01 | 开放，源码定位 | 缺神性自身 accepted-hit/perk → critical-volume → 所选原 world FX 的闭合调用。现有 MC 球不是原 Judgment，未借用已证属于拖拉机火炮的效果。 |
| DIVINITY-02 | 开放，源码定位 | prism 8/9 的 `9F03B41A` 同实例 publisher 未闭合。此次 `64590948` 位移不关闭该问题。 |
| BUSINESS-04 | 开放，保留已完成音频／加速路径 | 原 selector 30 的实际 perk/effect caller 与倍率仍缺；15 Hz 上限仍是获准 MC 值。既有 rotor、PCM、监听者、敌我及尾音 DSP 不重新列为待做。 |
| MATERIAL-01 | 既有修复重新实机验证，待用户验收 | 当前隐式 mip 采样已通过新鲜原 PS 与生产 GLSL 对照及 Photon 真实像素验证。未知动画／对象 provider 与整个命运2场景保真不属于本采样结论。 |
| MATERIAL-04 | 采样已修复；部分实机场景可见，整体开放 | 原采样36案通过。真实轻击中满能量和格挡耗能后均取得像素，但完整同实例三状态客户端仍FAIL，回满及稳定可见窗口未完成；普通 `80D0307C` 的C33单位及writer时序仍缺。 |
| MATERIAL-06 | 部分生产接通并实机验证，整体开放 | 神性BA18及隐士605B已取得Photon真实输入、提交几何及像素证据；四武器整轮来源冻结因并行元素修改未通过。营业时间3E/44/6835、隐士9530/61B0的原TFX、图形全局或屏幕缓冲消费者仍缺；BF74既有六输出保留。 |

## 已完成的当前验证

证据根目录为 `build/weapon-six-items-20261013/`，所有失败记录保留。生产源码及测试源码均保存逐文件 SHA 清单；运行开始、结束再次核对。

- `material14/ticuu-sampling-first.json`：本日当前资源重新提取，未改原 PS DXBC，60 个实际隐式采样 GPU 案通过，最大归一化误差 `0.0006525447242893279`，原门槛 `0.005` 未变。`ticuu-sampling-negative.json` 去掉修正后最大误差 `0.292502284`，明确失败；没有以固定 LOD 代替实际采样。
- `business-material6/numeric-final/receipt.json`：7 个颜色／拓扑映射及拒绝用例、实际 Java 生产运算 1164 项通过。`divinity/java-scope-final/receipt.json`：316 项 actual Java scope 验证，最大误差 `2.384185791015625e-7`。9 项原 namespace 准入／拒绝用例通过。
- `business-material6/fresh-scope-binding-receipt.json`：3 个关键 scope owner 从本日当前 Destiny2 包重新提取、原字节及解码字段与生产候选一致。早先 `latest_20261007` 缓存重新解析的回执本身不冒称当天新提取。
- `photon-materials-first/run-acceptance.json`：三把武器当前源码实际 Photon 通过，运行期间生产和开发源码均未变。神性 64 次实际射击、帝喾 2 次、营业时间 50 次；原射击动画和连续音频生命周期通过。营业时间实际间隔 `167 → 67 ms`、加速累计 `1750 ms`。
- 神性 BA18：579 个实际提交 draw，30 个过渡 draw，原输入 `0 → 1 → 0`、最大实际顶点变化 `2.85` 模型单位；开镜状态实际 HDR RGB 改变 356 像素，HIP／释放后归零，GL 错误 0。开发 Mixin 只观察已提交顶点并将原 draw 调用执行一次；未注入材质输入、冻结时间或替换 shader。
- 帝喾 variant48：570 draw / 3,450,671 深度样本 / 3604 实际 HDR RGB 像素；variant49 为 263 draw / 2,861,818 深度样本 / 937 像素。最终截图人工查看与数值回执分别保留，不能据此关闭历史残影问题。
- `business-material6/recluse-candidate/`：605B 原 DXBC 与最终展开的生产 GLSL 36 案通过，最大误差 `2.562450447385345e-7`；39 项分支控制、14 项严格准入及28项共享回归通过。`fresh-flow-receipt.json` 用当天重新提取的原资源执行真实 compile→merge，正例无 gaps，旧错误重绑定负控明确失败。早期摘要误读七材质批次的空纹理结论已撤回：原批次 Pixel stage 本就含 slot4/5，没有证据证明提取器缺纹理。
- `material14/bequest-fresh-pixels-production.json`：最终生产 shader 与原 DXBC 的36案通过，最大误差 `2.02011597e-6`，门槛仍为 `0.005`。修复前 `bequest-fresh-pixels-second.json` 最大误差 `14.9537` 明确 FAIL；能量0、0.5、1分别比较，不能将非零像素当采样保真通过。
- `material14/object-compare-current-checks/receipt.json` 与 `object-compare-java-final/report.json`：937组当前原指令向量、两套真实Java求值器逐lane通过；错误TFX比较及反转操作数均有反例。普通遗赠发光的动态provider仍未启用。

实际 Photon 包为 `photon_v1.3a + Clrwl_1.0.5.zip`，SHA256 `7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`。用户 Iris / 光影配置未改，临时测试端的Iris及光影选项配置恢复原字节。神性本次为第一人称；CPU view 状态隔离不等于远端多人实际验收。

## 四武器新增材质的最终实际运行记录

`photon-materials-integrated-final` 完成4个实际检查，开发测试源码未变，根线程查看了最终神性和隐士ADS截图：

| 武器／层 | 实际运行证据 |
|---|---|
| 神性 BA18 | 66次真实射击；608个匹配实际提交的draw、32个过渡draw、输入0→1→0、位移2.85、327个HDR像素、GL0。 |
| 帝喾48／49 | 2次实际发射；48为569 draw／3,466,682深度样本／3616 HDR像素，49为261 draw／2,843,042深度样本／951 HDR像素。 |
| 隐士605B | 42次真实射击；714个匹配实际提交的draw、567个HDR像素，原方向x实际覆盖-0.01236772～0.36201948；HIP／ADS／释放均有像素、GL0，输入未注入。 |
| 营业时间 | 42次实际射击及原grain消费；此轮仅记录到167→75ms、累计1357ms，不以此作满速验收；后续专用循环已通过，见下方。 |

**该整轮wrapper仍FAIL。** 测试期间元素接入修改了 `NativeSolarLayerRuntime` 并新增 `NativeSkillHdrColor` 与对应shader；不能以这4个实际检查替代整个当前工作区的稳定来源验收。随后 `check verifyGunDataParity` 的Gradle任务执行成功（退出0），但其运行期间继续写入烈日profile/shader/纹理，来源冻结门禁仍FAIL。`concurrent-source-drift.json` 保存三个执行清单与记录时当前源码的精确差异及SHA，不把并行元素改动当成本轮已验收内容。没有反复覆盖失败回执或降低来源门禁。

## 失败与待补证

`material-integration-compile` 首轮开发 fixture 访问非 public 的 profile 方法导致编译失败，改为开发端反射读取实际 profile 后第二轮编译通过，没有扩大生产 API。首轮还检测到并行元素资源更新；未将它记为稳定来源下通过。

`photon-bequest-energy-first` 与 `photon-bequest-energy-observer` 两轮真实满能量 gate 达到1，但深度及实际像素均为0，判 FAIL；不能仅凭首轮刀刃侧视断定根因。第三个 `photon-bequest-submitted-diagnostic` 在进入客户端前因并行元素代码暂缺 `NativeSolarGrenadeCompute` 编译失败；未改动该并行工作，类到位后使用新标签重跑。

`photon-bequest-submitted-diagnostic-retry` 真正进入 Photon，仍 FAIL。只读开发观察确认实际提交顶点与生产队列一致，GPU CB14全1、投影一致，32个被观察三角形重心全部被真实 sceneDepth 遮挡，其中7个原 UV band 非零。独立投影将原 part8 定位在画面玩家头部，而可见刀尖属于另一个基础网格；这不证明整枪矩阵错位，也不允许用深度bias、禁用深度或移动模型来让测试通过。全部失败截图及日志保留。

之后的 `photon-bequest-original-mips-rear` 改为反侧观察仍在静止状态遮挡。`photon-bequest-live-light-energy` 通过真实左键、服务器接受的原轻击让该部件离开身体，满能量取得7个探针像素，但静止格挡阶段失败。`photon-bequest-three-energy-actions` 在同一UUID的真实动作中，满能量1.0和实际格挡耗能后的0.4374分别取得8个像素，GPU Cb14与消费快照逐lane一致；回满到1.0时选中帧被遮挡，整轮FAIL。后续 `photon-bequest-live-action-windows` 保留每个零像素样本、限定同一自然动作窗口，仍在耗能状态窗口结束前未取到可见贡献，整轮FAIL。不同运行中的局部可见结果不能拼成一次完整三状态PASS；动作、能量和深度测试均未替换或冻结。

`material14/readonly-geometry-review/projection-depth-receipt.json` 保留输入SHA、32个观察点及CPU重建边界。27点附近基础剑体无覆盖，另外5点基础剑体比真实场景更远，支持角色遮挡该原部件；它不是实际Iris基础draw抓取，不能据此宣布整体握持姿态正确或归因某次历史回归。

`photon-materials-integrated-first` 的四武器实际检查完成，但期间并行元素任务修改 `NativeSolarGrenadeCompute.java` 和 `NativeSolarLayerRuntime.java`，整轮来源一致性门禁FAIL；武器和开发测试文件未变。未将它伪记为全源码稳定PASS。神性服务端首个wrapper预期字符串漏写“required”也判FAIL；原日志确为8项全部通过、退出0且来源稳定，另存 `divinity-combat-server-final-reviewed.json` 纠正结果，不覆盖原失败回执。

## 神性现有战斗功能的当前验收

`runDivinityGameTest -PgameTests` 的8项实际服务端测试通过：真实命中累计与续球/到期、多拥有者隔离、精确伤害与减益、Penance首次/重复周期、训练目标零奖励、原版穿透箭和AP弹自然飞行去重。

`divinity-cage-photon-final-first` 在同一稳定生产清单 `ad3696a09698a9c1d494677146b0432d280e2aed27e9628cfd4b200eb038fe94` 下通过。实际Iris确认Photon开启，同时载入player-animation-lib。13次接受命中后捕获可见球，目标移动0.60009765625格，客户端绘制66帧；另一把实际武器经球体向宿主转发1次精确伤害32.87298，并在原截止tick635523删除。根线程查看最终附着截图。该回执只证明现有MC交互球；原Judgment shader/网格/emitter及prism输入仍未恢复。客户端为本地集成服，未覆盖远端客户端。

## 构建与安装

营业时间 `business-cycle-photon-current` 专项完整PASS，运行期间生产／开发源码均未变，生产清单 `65069c46c2cc5b101fb1f1f40aae4d28e3cdbe769072619ce2eb6ab68d20e175`：173次服务器确认射击、2656实际渲染帧、原spin／rotor／材质输入最高1、服务器射速6→15次/秒，实际音频pitch最高1.7817974、PCM underrun0、GL0。真实换弹补弹、切枪、迟到异实例tracking消息、持续持射时资源重载清理、两阶段原尾音DSP及同流跨距离旁通通过。所谓远端是集成服tracking消息及画外ArmorStand呈现／音频，不是独立远端客户端实测。原15Hz额外倍率来源仍开放。

`weapon-check-parity-after-business-receipt.json` 随后在与上述营业时间完全相同的生产清单及开发清单下执行 `check verifyGunDataParity`，退出0，来源冻结与Gradle检查均PASS。第一次检查的来源变化FAIL保留；这个后续通过也不将早先四武器整轮或遗赠失败改写为PASS。`build`及正式核包仍按用户要求留待统一窗口。

`preservation-receipt.json` 再次验证178份既有武器模型／动画逐字节未变，正式安装包仍为 `d117f9e17bc5423454fb371192c8ff0cf7dccf0b425573a11531522b99bfc20f`。当前工作区协议28来自并行技能接入，不能沿用旧包协议19。本轮没有统一构建新交付JAR、核包或安装回执，也没有制作分发压缩包。开发观察器位于 `src/gameTest`；待元素稳定后的统一构建仍须核包确认测试代码不进入正式JAR、备份安装并记录指纹，完全重启后才会加载新包。
