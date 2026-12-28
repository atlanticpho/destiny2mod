# 武器原版弹道 VFX 状态（2026-10-08 更新）

本页是弹体／弹道特效状态，不是整把武器交付清单。当前核对 **56 个唯一 gunId**：54 个 generated 条目，以及山巅、野心两个旧入口。旧糖果生意和烈日弹丸 Item 已分别引用 generated gunId，不重复计数。3 把刀剑的近战特效不属于弹体范围。

## 当前交付与边界

已安装 **34 份实体弹体 profile、52 个原效果层**，以及 **2 份追踪 beam profile、12 层**。34 个唯一实体／序列的武器原来有 15 把没有可编译层，本轮已全部得到对应原元素分支。两追踪枪由各 2 层 core 扩展到各 6 层（第一／第三人称各 core 和两个外围层）。纹理和 mip 按原内容去重共享，PS/VS 用完整 SHA 识别，CPU 表达式来自原程序；未以武器外形套模板。

安装后的 src、activepack、存在的主 resourcepack、converted、报告 SHA 已逐份核对：36 份 profile、64 层、1559 个图文件，187 份去重图像内容，最大尺寸 1024，缺失／SHA 不一致／超 2K 均为 0。证据 `build/weapon-followup-20261008/projectile/final-ready.json`。

| 范围 | 数量 | 准确状态 |
|---|---:|---|
| 唯一实体和唯一原序列 | 34 | 52 层已安装；其中仍有 33 个未支持的附加粒子工作项，逐枪保留 omitted |
| 追踪步枪 | 2 | 原 beam 核心和普通外围共 12 层已安装；4 个 prism 工作项未绑定 |
| 手炮／手枪 | 8 | 原实体槽为空；未解自身射击弹道消费路径，不能判定没有原 VFX |
| 霰弹枪 | 4 | 原实体存在但没有直接粒子序列；其他弹道路径未接 |
| 弓 | 3 | 原实体／序列已提取；多序列的原选择与附着调度未接 |
| 旧山巅／野心入口 | 2 | 尚未纳入本批最新 owner 链核对，不借其他榴弹／霰弹特效 |
| 刀剑 | 3 | 弹体特效不适用；不据此宣称近战特效完整 |

以上仍不是完整原发射器还原。世界路径、实体／射击包保活、20 Hz 尾迹出生时机、MC 时钟及部分外部输入均为明确的跨引擎适配；原曲线和材质运算保持来源。无源 profile 的远程武器仍会进入 `ClientTracerStore` 通用弹迹兜底，它不是原版效果，也不计入已完成。

两追踪枪 beam 工作项独立于 muzzle：毁灭雕像 `80CF8778`，神圣裁决 `80CF8685`。普通外围保留各自 4/5/7 vec4 来源，不套用 core 的六向量布局。持续射击使用实际枪口至命中点，0.15 秒保活宽限；原 lifetime=0 的层没有被伪装为“原寿命 1 秒”。MC 连续时间归一化、descriptor 38／51、Generic3.y、Effigy 未写的 Generic3.w 都在 profile 明确标注为适配，未宣称语义全部解出。

Prism 的 `9F03B41A` 已追到两枪共同 owned component `80CEC379` 的 channel[161]、offset 32704：原 bytecode 为空、无输入，parent namespace `811C9DC5` 直接导出同 hash，是未解意义的引擎输入。未用 firing 或 ADS 假代、未强行打开。证明见 `beam/input-provider-audit.json`。

## 实机验收分开记录

上一批原 4 层 beam 已有真实客户端 4 个用例（两枪 × 第一／第三人称）：实际包 39/40/40/40、原层改变 framebuffer、松手停止均通过。上一批 mode 1–4 的 7 把弹体案例也通过：明日之眼、救赎之握、半环 I、春分时节、守夜人、糖果生意、受托。它们只证明当时资源，不能替代本轮新增层验收。

**本轮新增 Arc／Void／细尾迹及 beam 外围的真实客户端验收：等待根任务本次运行结果。** 原 GPU/CPU 数值通过和静态资源闭包不计为实机通过；逐层 framebuffer 探针仍保留。此页也不把逐段 GPU 探针截图视为完整外观等同于命运 2 的证明。

## 最新资源与复用证据

- 21 个唯一枪管 owner 及当前实际类型定义重新提取，51/51 有档案武器的 owner SHA、类型 SHA、字段和 body 偏移与最新包一致；不是用目录日期猜源版本。
- 13 个唯一实体及原组件、序列、粒子、材质依赖均提取。源包 fingerprint `2f5461707cb67f5b459e227273b7bab0c60342abec8a88b24af4c6944da08f92`，Steam build 24238629。
- 107 个去重粒子、71 组 PS/VS 是研究清单；并非全已支持。106 个 CPU 程序可解析也不等于可运行。
- 运行时现支持 projectile mode 1–8、beam mode 0–2；必须同时通过元素门控、材质 TFX、原 VM、原采样器与 mip 合同，不凭共享 shader 给某枪判通过。

## 本轮新增原运算验证

- 5 组 Arc／细尾迹／Void PS/VS 家族，240 个未修改原 Pixel DXBC 对生产共用 GLSL 用例，最大误差 `9.536743e-7`。覆盖原 mip、sRGB、mask 与 palette 采样；Void 原 palette 的点 mip 选择保留，未一律改三线性。
- Beam 6 组外围 PS/VS 路径，1168 个原 Pixel DXBC 对 GLSL 用例，最大误差 `4.768372e-7`；原 CPU VM 对闭合 AST 最大误差 0。两种纹理输入均验证非零输出，薄带源贴图增加 UV 覆盖而未修改材质使其变亮。
- 生产 `NativeParticleUniforms` 和 `NativeBeamEffects` 独立 Java 编译通过。2296 例、8848 浮点分量对原 VM 最大误差 `1.9073486e-6`，含 8 个原随机种子与时钟回绕。新增 jitter／gradient4 按原运算顺序，未代换普通平滑噪声。
- mode 7 原角域仅 1°、span=0，保持硬阈值；离轴不可见属于原可见度，不放大角域来通过像素检查。

## 原计算验证

救赎之握 mode 3 使用原粒子 `80CF231F` 的 birth/update/prepare compute DXBC 得到位置、尺寸、寿命与材质输入。8 个种子、每种 64 个时间采样；保留原色图、mask atlas 和噪声纹理。原 PS 与独立 GLSL 的 12 个非零用例误差为 0。其余 3 个冰影分支分别还需要速度朝向几何、原 mesh、带额外输入的 ribbon，未用普通蓝色粒子替代。

`host_scalar 1` 的旧原生运行链已闭合：86657 阶段 1 的上下文填充 → 28,800 秒模周期 → 原时间单位转换 → VM scalar[1] 读取。8 个时间输入含跨周期测试全部逐位相同。最新 `80A6C9FA` 只在阶段 1 用它驱动 UV 相位。报告明确：原二进制验证对象是旧 build；MC 时钟映射仍是跨引擎输入适配，未宣称执行了最新游戏二进制。当前 kinetic 模块已复用这项证据，按每个 source 随机种子导出 3 个保留时钟的 UV 表达式。原 Pixel DXBC 的 96 例最大误差 3.73e-9，生产 Java 的 672 个分量最大误差 1.83e-4（含 28,800 秒回绕）。按实际原链／元素导入 12 把；同实体的海蝎（电）和受托（火）不借用动能层。实机像素验收另计。

mode 3 的中性场景距离可见度为 `saturate(min(distance - 3, 10000 - distance))`；没有 `distance * 2`。光照、原软深度、完整发射器调度和未绑定外部输入仍需明确区分。

80A6CA17 → 80A6CA3B 的原火元素 ribbon 复用已验证 mode 2。新增每 Track 一个 `Generic0` 实时时钟表达式；8 种子 × 7 时间的 56 例与源 VM 数值一致（最大误差 0）。没有更换它的源颜色、纹理或元素分支。

## 当前逐项快照

| 武器 | gunId | 本批生产资源 |
|---|---|---|
| 野心 | mindbendersambition | 旧入口；本批最新源链未覆盖 |
| 山巅 | mountaintop | 旧入口；本批最新源链未覆盖 |
| 纳斯尔丁 | weapon_1270948323 | 近战刀剑，弹体不适用 |
| 独奏会-17 | weapon_1310413524 | 原实体空槽；自身弹道 dispatch 未解 |
| 胜利SI2 | weapon_1310413525 | 原实体空槽；自身弹道 dispatch 未解 |
| 糖果生意 | weapon_1345867570 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| 毁灭雕像 | weapon_1363238943 | beam 6 层；mode 0,2；附加未支持 2 项；本轮实机另计 |
| 受托 | weapon_1392919471 | projectile 2 层；mode 2,6；附加未支持 1 项；本轮实机另计 |
| 春分时节 | weapon_1393021133 | projectile 1 层；mode 2；附加未支持 2 项；本轮实机另计 |
| 黑夜梦想II | weapon_1393021134 | projectile 1 层；mode 5；附加未支持 2 项；本轮实机另计 |
| 黑夜花萼II | weapon_1393021135 | projectile 1 层；mode 8；附加未支持 2 项；本轮实机另计 |
| 无时辩解 | weapon_1594120904 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| 真言者 | weapon_1946491241 | projectile 1 层；mode 8；附加未支持 1 项；本轮实机另计 |
| 管家RS/2 | weapon_2037589099 | projectile 1 层；mode 5；附加未支持 3 项；本轮实机另计 |
| 傲立之影 | weapon_2213848862 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| Ψ猛鲑II | weapon_2213848863 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| 明日之眼 | weapon_2399110176 | projectile 2 层；mode 1,2；附加未支持 2 项；本轮实机另计 |
| 吟游诗人 | weapon_2605790032 | projectile 2 层；mode 2,7；附加未支持 1 项；本轮实机另计 |
| 无主卢娜II | weapon_2605790033 | projectile 1 层；mode 7；附加未支持 2 项；本轮实机另计 |
| 特隆赫姆-LR2 | weapon_2605790034 | projectile 2 层；mode 5,7；附加未支持 1 项；本轮实机另计 |
| 再踏归途 | weapon_2694044460 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| 辛多尼亚-AR1 | weapon_2694044461 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| SUROS返祖 | weapon_2694044462 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| 烈日弹丸 | weapon_2907129557 | 原实体空槽；自身弹道 dispatch 未解 |
| 加雷斯-C | weapon_2936850734 | projectile 1 层；mode 8；附加未支持 1 项；本轮实机另计 |
| 半影GSm | weapon_2936850735 | projectile 1 层；mode 5；附加未支持 1 项；本轮实机另计 |
| 继承 | weapon_2990047042 | projectile 1 层；mode 7；附加未支持 1 项；本轮实机另计 |
| 凌霄II | weapon_3185293912 | 原实体空槽；自身弹道 dispatch 未解 |
| 一个地球 | weapon_3185293913 | 原实体空槽；自身弹道 dispatch 未解 |
| 小步舞-12 | weapon_3185293914 | 原实体空槽；自身弹道 dispatch 未解 |
| 五分币Mk.33 | weapon_3185293915 | 原实体空槽；自身弹道 dispatch 未解 |
| 哈德良-A | weapon_3246523828 | projectile 1 层；mode 5；附加未支持 1 项；本轮实机另计 |
| 强韧之民 | weapon_3246523829 | projectile 1 层；mode 8；附加未支持 1 项；本轮实机另计 |
| 半环I | weapon_3246523831 | projectile 1 层；mode 2；附加未支持 1 项；本轮实机另计 |
| 帝喾预言 | weapon_3260753130 | 原多序列选择／附着未接 |
| 后代 | weapon_3281285075 | 原实体空槽；自身弹道 dispatch 未解 |
| 隐士 | weapon_3354242550 | projectile 1 层；mode 6；附加未支持 2 项；本轮实机另计 |
| 魔鬼阿尔达II | weapon_3361694400 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| 一期一会 | weapon_3361694401 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| 海蝎-1sr | weapon_3361694402 | projectile 2 层；mode 5,6；附加未支持 1 项；本轮实机另计 |
| 因弗内斯-SR2 | weapon_3361694403 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| 遗赠 | weapon_3366545721 | 近战刀剑，弹体不适用 |
| 挽歌 | weapon_3487253372 | 近战刀剑，弹体不适用 |
| 守夜人 | weapon_3504336176 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| 凯旋DX-PR | weapon_3627718344 | projectile 2 层；mode 4,6；附加未支持 0 项；本轮实机另计 |
| 救赎之握 | weapon_370712896 | projectile 1 层；mode 3；附加未支持 3 项；本轮实机另计 |
| 神圣裁决 | weapon_4103414242 | beam 6 层；mode 0,1；附加未支持 2 项；本轮实机另计 |
| 携手 | weapon_4138415948 | 原实体无直接序列；其他路径未解 |
| 德·头脑II | weapon_4138415949 | 原实体无直接序列；其他路径未解 |
| 德·森林II | weapon_4138415950 | 原实体无直接序列；其他路径未解 |
| 纪念 | weapon_4230965989 | projectile 1 层；mode 6；附加未支持 1 项；本轮实机另计 |
| 遗产 | weapon_4248569242 | 原实体无直接序列；其他路径未解 |
| 强音-15 | weapon_531591352 | projectile 1 层；mode 6；附加未支持 2 项；本轮实机另计 |
| 昼星SMG2 | weapon_531591353 | projectile 2 层；mode 2,6；附加未支持 1 项；本轮实机另计 |
| 后无退路 | weapon_720351794 | 原多序列选择／附着未接 |
| 三体坐观者 | weapon_814876685 | 原多序列选择／附着未接 |

## 可复核文件与命令

- [安装后 56 gunId 覆盖及全部资源闭包](../build/weapon-followup-20261008/projectile/final-ready.json)
- [34 份 projectile 安装记录](../build/weapon-followup-20261008/projectile/install-receipt.json)
- [两份 12 层 beam 安装记录](../build/weapon-followup-20261008/beam/install-receipt.json)
- [新增 projectile 原 GPU 240 例](../build/weapon-followup-20261008/projectile/ribbon-gpu.json)
- [外围 beam 原 GPU／CPU](../build/weapon-followup-20261008/beam/outer-gpu.json)
- [外围 beam 生产 Java／VM](../build/weapon-followup-20261008/beam/uniform-java.json)
- [原 prism 输入源追踪](../build/weapon-followup-20261008/beam/input-provider-audit.json)
- [全部原始 owner／实体／非 muzzle 候选](../build/weapon-followup-20261007/eyes/all-projectile-chains/source-ledger.json)
- [最新包 owner SHA 核对](../build/weapon-followup-20261007/eyes/all-projectile-chains/current-owner-verification.json)

只读闭包复核：`python tools/weapon_pipeline/audit_projectile_coverage.py`。安装入口分别为本批 `projectile/install_ready.py`、`beam/install_ready.py`，根任务已执行；无需重烘。后续导出仍走 `source_projectile_effects.py`／`source_beam_effects.py` 与 direct_package 原引用安装，不依赖手工复制旧贴图。

## 10月8日实际客户端收尾

海蝎、真言者和纪念经真实射击通过 mode 5/6/8 世界像素检查；路径分别接收5/1/10次射击，原材质改变真实世界像素，仍启用深度。神性与毁灭雕像的第一、第三人称四个连续射击案例通过，两份六层配置的每个适用层均有原材质像素，松开扳机后清除。回执在 `build/weapon-completion-20261008/client/projectile-acceptance.json` 和 `beam-acceptance.json`；最终日志分别为 `projectile-client-final.log`、`beam-client-final.log`。这不把抽样实机检查扩写成34把逐枪全部视觉一致，也不把MC发射节奏称为原发射器执行。

实机揭示了通用加载故障：合法原单mip被两个加载器的“至少2层”条件拒绝。海蝎原80D8EA0B为512×16、header mip_count=1、4096原压缩字节，并非缺失导出；其原mip0与安装图解码像素一致。现由NativeEffectSampler统一检查非空mip、base/mip0一致、有限且不越界的LOD；没有添加伪mip。36份配置140个sampler（含28个单层）和14类无效输入拒绝验证通过。原实机断言另纠正了形状分类：仅mode1/3计billboard，其余计ribbon，与生产渲染计数一致；逐模式实际像素断言保留。

1559个引用图文件对应187份共享内容，最大1024，无缺失/SHA错误。仍有17个gunId未闭合其自身原弹道派发，使用既有MC后备效果；另外33个附加节点和4个prism层未接。原调度、未知外部输入与完整原生视觉一致性继续标为未完成。
