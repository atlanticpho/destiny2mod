# 刀剑步态、救赎之握发光与无时辩解采样修复

## 刀剑实际步态

原移动 bank 的 group+32 六段候选，经原 0x60 trajectory 解码确认包含 ±60°、±120° 根旋转，应记为转身候选；此前文档把它们统称“移动片段”不准确。实际方向步态位于 group+48 的四组 motion set：19 段循环、1799 个 pre-IK 姿势，轨迹为四个水平方向，速度约 0.757～8.799 m/s。已接入纳斯雷丁、挽歌、遗赠的资源和 assets/data 双份 profile；原先 15 份动画资源（含 13 段攻击／格挡）保持不变。

MC 实际实体位移选择相邻方向和速度的原样本，按原周期距离推进循环，切换时对原姿势做两个 MC tick 的四元数插值。实体位置与碰撞仍由 MC 控制。这些调度与方向映射明确记为 MC 适配；原动作选择时序／相位算法、完整上半身组合与外部 IK 尚未恢复。原 actor 突进已在下述追加交付中独立解码接通。最新资源由 SK2999 原运算兼容后端处理，`latest_executable_parity_verified=false`、`ik_applied=false`。

数值检查另外发现 JOML Euler 提取不能在当前版本正确逆向还原 `rotationZYX`，已改为归一化四元数的显式 Rz·Ry·Rx 提取。95 个原解码抽样误差为 0；挂点最大回构误差 7.1576e-8 模型像素；生产 Java 对独立 SciPy Slerp 的 285 组／7125 通道检查通过，四元数最大误差 3.3394e-7。19 段重复导出逐字节相同。修正后真实客户端三剑的前后左右移动、冲刺、循环推进、切换、轻击、重击、按住 C 格挡、伤害和耗弹检查通过。

证据：`build/weapon-followup-20261007/sword-locomotion/` 中的 `delivery-summary.json`、`numeric-acceptance.json`、`mix-java.log`、`repeat-export.json`、`client-final.log`。

## 救赎之握实时枪身发光

原 `80D096B8` CB15 与 `80D096BB` CB16 使用同一 TFX 表达式，消费 Frame 1:0 和 object `32CC5402`。武器拥有的组件明确把后者声明为 external engine leaf；现接真实渲染 ItemStack 的弹匣与膛内弹数快照，以及现有 MC 秒时钟适配。缓冲绘制阶段不再读取玩家当前手持的另一把枪。

导出器生成 v2 覆盖图、原始未归一化颜色及原表达式；每帧重新计算原第一 MRT 的颜色和发光编码，再依次执行独立 BB 视角颜色、场景光照与 deferred emission consumer。特殊备用 atlas 继承同一 manifest。Sampler10 未拥有区域保留既有 legacy emission。底色等七类已有 PNG 字节不变，新增 raw/mask 仍为 2K；实际原覆盖发光权重为 460 个 atlas 像素，不把发光颜色应用到整个外壳。

2592 组生产 GLSL、36 组生产 Java 与原 TFX／未修改 DXBC 对照通过，MRT 最大差 1.73e-5，包含权重 16bit 量化。198 组 BB 视角颜色回归及完整 Gear shader 链接通过。空弹原 RGB 为 `[0,14.279999,15]`；有弹时为原红色周期表达式。实际客户端满弹、空弹及“救赎在展示框、玩家手持无时辩解”三个状态共 107 次 shader 样本通过，弹数隔离及周期变化符合源表达式。

仍未接通：global124 辅助场景项及 Iris 兼容路径中的该实时分支。追加的原 DXBC 检查确认，B8 其余未绑定输入影响辅助场景发光或标志位，不影响主体颜色、法线、粗糙度或金属度；此前把它们归为“未知动态 PBR”不准确。原曝光、反射、最终场景外观仍未声称逐像素一致。

证据：`build/weapon-followup-20261007/salvation-emission/` 的 `delivery-summary.json`、`gpu-mrt-check.json`、`atlas-compatibility-audit.json`、`client-final.log`。

## 实际纹理单元冲突

独立审查发现 `NativeGearRenderer` 的 shader state 先绑定 unit1 覆盖图，随后原版 `OVERLAY` state 又把该单元覆盖成 16×16 overlay 纹理。这解释了“配置和计数通过，但原覆盖分支未正确作用到像素”的情况，之前的 view-colour 计数验收不能证明覆盖图被实际消费。

专用 Gear shader 不采样原版 overlay，RenderType 现使用 `NO_OVERLAY`。新增客户端检查在完整 CompositeState 执行后验证 unit1 仍为实际原覆盖图、unit10 仍为 raw 图，三个状态均通过。上传计数与截图仍不被当作原游戏场景视觉保真的证明。

## 无时辩解透明层采样

variant22 恢复原 clamp／trilinear／LOD bias −0.5／9 级 mip；variant23 恢复原 repeat／trilinear／LOD bias −0.5／4 级 mip。原来两分支固定采样 mip0 并 clamp。运行时每层还会重置 FlowWrap1，避免旧 manifest 读取前一层遗留值。该修改按原程序与采样描述执行，三层源位置、UV0、法线和既有动画保持不变。

40 组实际源纹理的 DXBC／生产 GLSL 对照中，运行 CB 与原 TFX 差为 0；最大绝对误差 0.0413475、最大归一误差 0.003878446，原 gain=50 会产生 HDR 大值。归一指标 `abs(GL−D3D)/(1+abs(D3D))` 的 0.005 门槛是跨 API 采样工程容差。旧 mip0/clamp 控制组归一误差为 1.07622027。没有把工程容差写成原版常数或完全相等。

`D9ED22AC` 的玩家 namespace 别名已找到，但原生产者语义仍未知；Frame1:8 保持明确的零值适配。无时辩解完整独立效果选择和全部特效仍未完成。

证据：`build/weapon-followup-20261007/ntte-effects/handoff.json`、`forward-native.json`、`forward-native-legacy-control.json`、`source-input-audit.json`。

统一运行 54 项染料、资源闭包、发光、镜片、LabPBR、采样与 object graph 单元检查通过。最终实际客户端完成无时辩解／救赎之握的持枪、ADS、第三人称、正常详情页和展示框路径；地面掉落按既有 MOD 规则呈现稀有度光球，不计为武器网格绘制验收。NTTE 的 ADS 截图仍有测试展示框基座出现在视野，不能作为无遮挡瞄具外观的证据。救赎详情页／展示框分别有 88／99 次 Gear 绘制，原 view-colour 配置在 ADS 前累计 438 次；独立 shell 验收另外验证完整 CompositeState 后的实际纹理绑定。

## 发布安装

`build`、`verifyGunDataParity`、`check` 通过，已安装至 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`。SHA-256：`e2cfb92e2613ce60e3f9db165e167b80bc2b99cea6d3e71a7c34893e7f363ea8`，969421932 字节。303 份资源与 35 个运行类已与当前输出逐字节核对，发布包 GameTest 类为 0；相对已安装前版变化 57 个条目，全部处于本轮预期清单，没有额外条目变化。

前版已备份到 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/backups/destiny2mod-before-locomotion-emission-9f94aa7a00ad.jar`。收据、条目校验、两份最终客户端 acceptance 与 45 张截图位于 `build/weapon-followup-20261007/locomotion-emission-release/`。此次未制作额外 ZIP。

## 追加交付：独立攻击轨迹与细节 UV

刀剑原 raw 的 `+0x60` 累计轨迹是独立于 control-bone root 的流。13 段攻击／格挡资源中，7 段包含 actor 移动，另外 6 段 additive 格挡／过渡的指针为 0；已将前者接入三剑 16 个攻击动作。七个原端点距离分别为 2.984242、4.229385、3.852680、3.344116、2.700141、4.586707、6.783605 米。没有依据微小骨骼根位移排除突进，也没有添加固定冲刺速度或距离。

服务器按原累计差值分片执行 MC 实体碰撞，再同步实际碰撞后的坐标并重置连接位置。动作时长继续消费现有原属性／perk 时间倍率，累计距离不随倍率变化；方向映射固定在动作开始的 MC 朝向，不宣称恢复原游戏目标吸附、转向或 warping。受阻段当次消耗，不积攒后续补冲；切枪和失效状态立即取消。原轨迹不重复加进骨骼姿态。

实际测试发现 `Entity.move` 忽略平方长度不超过 `1e-7` 的极小碰撞结果，导致挽歌末尾的原微位移丢失。仅在该阈值下且普通 move 未位移时，使用原 block/entity/world-border collider 的裁剪结果更新实体，保留原累计距离。另修正 contact 前端使用前次真实 contact 的实体位置和朝向，避免跨 tick 的 sweep 漏段。

独立 1031 个 native 分数帧样本最大差 2.99e-7 米；生产 Java profile/timeline 的 512 组时间倍率、方向、普通／迟到时钟共消费 73216 个 contact，端点最大差 3.56e-10 米。34 份已有动画资源逐字节不变。最终实际客户端三剑站立、四向步态、冲刺、轻重击、按住 C 格挡、伤害／耗弹／能量、不同朝向的自由突进、撞墙和切枪中断均通过；挽歌 powered-heavy 实测 6.78360509874122 米，对应原 6.783605099 米。证据在 `sword-trajectory-runtime/client-delivery.log`、`numeric-acceptance.json`、`java-numeric-audit.json`。

本批其余八把武器的 25 个原 entity、56 个 part 已统一迁移为原 auxiliary buffer 的 native D3D detail UV：明日之眼、遗产、继承、后世、纪念、挽歌、遗赠、纳斯雷丁。原 positions、UV0、层级、几何、挂点、动画和 dye 锁定标记保留。六把的法线／粗糙度输出实际改变；明日之眼与挽歌的现有成图字节不变，不将本次迁移记成这两把外观颜色修复。全部底色 PNG 字节不变，仍使用 2K 及内容寻址共享纹理。

`refresh_source_detail_uv.py` 增加全批预检及重复 part／顶点、缺失 UV 拒绝；`rebuild_native_detail_batch.py` 和 `finish_native_detail_batch.py` 贯通材质重建、既有透明层成员保护、备用材质、共享依赖和安装。前备份保留；批处理不是事务，若中途失败需按备份恢复，内容寻址的新共享图可安全保留。Heritage／Succession 的原拥有 object graph 也经同一 exporter 更新，组件和通道 SHA 已核对。

独立 5280 组真实 UV 与生产 GPU 采样检查通过，最大差 3.6732e-5；31 项染料、镜片、发光、LabPBR 与共享资源单元检查通过。五把 native 枪完整引用验证通过，并在实际客户端完成腰射、ADS、第三人称、详情页、展示框。三把刀剑已在最终实际客户端验证；旧刀剑资源格式不套用枪械 native validator。证据在 `batch-detail-uv/` 的 `batch-rebuild.json`、`batch-installed.json`、`gpu-sampling.json`、`resource-closure.json`、`client-acceptance.json`、`screenshots/`。

## 追加检查：真实发光像素与未知输入范围

救赎之握满弹、空弹、展示框异枪三个实际客户端状态，现额外使用未修改的生产 Gear shader、真实 atlas texel、真实纹理和同一时钟，只有 `ShellEmissionCount` 在原分支和关闭间切换。两个原程序共 384 个覆盖像素改变，192 个未拥有控制像素完全不变；93 次普通 shader 弹数／周期样本通过，完整 CompositeState 的 mask/raw 绑定及探针渲染状态恢复也通过。这个检查证明分支实际影响像素，仍不等于整枪可见范围或原版最终场景视觉保真。

48 组未修改原 DXBC 检查确认：B8 的 CB7/8/9/11/12/14 与 BB 的 CB15 只影响辅助场景发光 `o2.y`；B8 CB13 只影响标志 `o2.w`。主体颜色、法线、粗糙度、金属度相关输出逐位不变。global124 及外部叶生产者仍未绑定，不以猜值填补。证据在 `salvation-live-inputs/scene-scope-dxbc.json`、`client-acceptance.json`。

无时辩解本枪三层透明枪身材质均已存在，未找到第四枪身透明材质。四个 selected 序列的 52 粒子闭包已审计；新增 glow 的本枪 `BBE0B10F → 224F5F8B` 仍为未解 engine leaf，还依赖 host scalar、触发和挂点，父组原延迟为 1.5 秒，因此没有冒充常驻枪身效果或传送门。D9 生产者及 Frame1:8 仍未恢复；本次审计未改该枪生产资源。证据在 `ntte-owned-effects/SUMMARY.md`、`owned-effect-audit.json`。

剩余真实范围：原完整动作图、目标转向／warping、外部 IK、latest executable parity、未拥有的额外 NTTE 效果触发、global124 辅助场景项、Iris 实时材质兼容，以及高延迟多人／空中突进验收。它们未被记为已经完成。

## 追加发布安装

最终 `build`、`verifyGunDataParity`、`check` 通过并替换测试 mods JAR。SHA-256：`0dfcd02f414cccd6f8f0908f628cdd9e6302086ea3d5db266517bbed81ed2854`，1018281880 字节。676 份资源、18 个运行类与构建输出逐字节核对；相对上一安装版仅 83 个预期条目变化、0 个非预期变化、0 个 GameTest 类。备份：`backups/destiny2mod-before-native-trajectory-detail-e2cfb92e2613.jar`。收据、校验、实际客户端与独立原运算证据统一整理到 `build/weapon-followup-20261007/native-trajectory-detail-release/`。未制作 ZIP。

## 追加修复：刀剑攻击命中敌方后停止

MC 普通生物默认仅支持推挤，`Entity.move` 的实体碰撞集合不会将它们当作实心障碍。原 actor 轨迹虽能撞墙，仍会穿过普通敌人；此前的方块碰撞验收不覆盖这一行为。

攻击期间在 MC 世界碰撞结果上增加玩家身体 AABB 的连续扫掠，选取最近的有效敌方接触点；刀刃原 sweep 命中时也停止该次 actor 轨迹。停止在伤害执行前锁存，目标死亡、被击退或消失都不会恢复剩余突进。未执行的轨迹差值仍按原时间消费，原姿势、声音、contact、伤害和耗弹继续执行，不暂停整个动作。新攻击独立重置停止状态。按住前进键产生的额外水平移动同样逐段检查，允许向外或侧向离开；常规非攻击行走不受此规则影响。

敌方资格复用现有近战判定，并补充对方到玩家的盟友判断；支持通用实体查询及 multipart 父体去重，不依赖固定敌人或刀剑 ID。实际伤害仍交给命中的部位。友方不挡、不受伤；这属于 MC 适配，不声称恢复命运2原目标吸附或 warping。

MC 台阶路径可能先升高再前进，其最终位移的比例截点可能落进半砖。截点再次检查世界碰撞，不安全时停在该原采样前的合法位置；因此台阶边缘可能稍提前停止，不会积攒后续补冲。玩家输入截点同时检查世界和敌方内部重叠，依次尝试同高的上次 X/Z、完整上次位置；若移动场景已使这些点全部失效，保留当前 MC 接受的位置并停止动作，不盲目传回旧点。敌方主动挤入玩家和高延迟多人尚不在本轮实机验收范围内。

独立几何验收：26 个固定场景、150000 个随机参考场景及 2048 个采样／二分场景通过，最大位移误差 1.31378e-8 米。证据：`sword-entity-stop/geometry-audit.json`。实际客户端与安装结果见本节后续记录。

纳斯雷丁、挽歌、遗赠实际客户端 24/24 案通过：每剑分别覆盖身体阻挡、刀刃先命中、一击击杀后保持停止、敌人移动进路径、较远候选先注册时仍选最近敌人、友方放行、持续前进输入，以及半砖台阶安全回退。三次台阶案均实际产生 0.5 米升高候选并触发一次不安全截点回退，最终世界碰撞为空、身体未穿敌，原 1.233333 秒攻击时钟走完。原站立／19 段方向步态、轻重击、按住 C 格挡、伤害／耗弹／能量、四次自由突进、三次撞墙、三次切枪中断及挽歌 6.78360509874122 米 powered-heavy 继续通过。

启动时曾出现一次测试站立时钟失败：物品包和 idle 状态包分别同步，旧测试可能跨越两个计时起点。测试现等待当前武器实例的 idle 状态、站立混合完成及五个实际游戏 tick，再执行原时钟推进断言；没有改生产站立动画或放宽原姿势断言。最终三次时钟检查通过。失败日志和首次平地 21 案证据保留，最终证据为 `sword-entity-stop/client-acceptance.json`、`client.log`、`client-cases.jsonl` 及 24 张截图；multipart 仅完成代码资格和路由审查，未计为实机覆盖。

发布 `build`、`verifyGunDataParity`、`check` 通过，已替换测试 mods 中 `destiny2mod-1.0.0.jar`。SHA-256：`4aad0bc23dfe16d03c20d59fbb068fcc74950d79111ef866d2c5709a32656c73`，1018286903 字节。相对上一安装版只改变 `SourceSwordCombat`、`SourceSwordEntityCollision` 及其内部类共六个条目，六个运行类与构建字节一致；0 个非预期变化、0 份资源变化、0 个 GameTest 类，原模型／动画／贴图保持不变。备份为 `backups/destiny2mod-before-sword-entity-stop-0dfcd02f414c.jar`；收据及条目检查为 `sword-entity-stop/install-receipt.json`、`jar-check.json`。未制作额外压缩包。

## 追加：无时辩解实际绘制、原 mip 与曲线解码

最新原资源来源仍为 Steam build 24238629、DESTINY2_LATEST，包指纹 `2f5461707cb67f5b459e227273b7bab0c60342abec8a88b24af4c6944da08f92`。本轮没有修改骨架、UV0、原几何或动画。枪身三透明层为 80CFB67A、80D0B631、80D023E7；第二层是原三位数弹药字形，第一层是枪侧小条，不是正面大面板。

修复详情页／展示框取错主手物品以及 GUI 清深度前未完成透明层的问题；仅枪身层显式允许这些 MC 视图，光学层保持原范围。恢复 80D0B630 纹理板原 5 级 albedo／normal／gstack mip，其中 mip0 与旧图完全一致；albedo 用硬件 sRGB，gstack 用线性纹理，原 bias -0.5、clamp、各向异性 4。不同材质不再继承前层 sampler。

新补 0x47 Spline8ConstChain 解码，解决四个原序列粒子 43/52 → 48/52，原 812037C1 的六粒子现均能解码。原算法算术验证使用旧 executable helper，5304 个 native 案及 5735 个 Java 案逐位一致；最新原资源按该已知规则解码，不宣称对最新版 executable 完成逐指令核验。剩余四项是其他 opcode，详见 `ntte-repair/SUMMARY.md`。

原射击序列 80CF6CB8 的第三人称 node21 已接入。moving-mask 材质直接在世界 billboard 消费原三贴图、原 mip、原 size／offset／distance fade，不使用固定烘焙尺寸替代世界 LOD。真实客户端第一人称三发、第三人称三发均有实际服务端 GunShootEvent 和实体子弹；原 node21 在第一人称被排除，第三人称改变 637 像素，远端跟踪包路径改变 160 像素。旧 SourceMovingMask=0 分支与上次安装 shader 的 648 组真实纹理／低 alpha／dither GPU 对照逐位一致。

关闭光影的完整客户端验证：真实未持有详情页／展示框枪身层分别改变 17／5 像素；ADS 弹药 24→9 字形改变，镜框透明层也实际影响画面。39 项相关 Python 单元检查和 `build verifyGunDataParity check` 通过。证据在 `ntte-repair-runtime/client-acceptance.json`、`client-material-runtime.json`、`actual-shoot-dispatch-cases.json`、`actual-gpu-sampler-contracts.json`。

边界必须保留：原镜框各向异性跨 API 非整数 footprint 最大归一误差 0.034227，严格 0.008 门槛失败；moving-mask 全 mip 跨 API 采样严格门槛也失败（同卡 D3D/GL 实际 LOD 差异已隔离），只 mip0 数学对照通过。实际 MC 可见与事件通过不等于原游戏最终场景完全一致。D9ED22AC 原生产者仍未恢复，Time Slip 的六原粒子已可解码，但十层触发及附着输入仍未贯通；当前没有用射击 node21 冒充传送门完成。

本次安装 SHA-256 `589e96b48a01a2309fb990124a3571eabf7f5e248809f888c407b50c5c297024`，1020095602 字节。与前版相比 62 条目变化（46 资源），0 非预期变化、0 GameTest 类，刀剑碰撞修复保持逐字节一致；收据 `ntte-repair-runtime/install-receipt.json`。用户新增报告的光影下计数不可见及地窖屏幕／边框发光缺失尚在后续复现，不纳入这一版本的已完成验收。
## 追加：地窖屏框发光与数字屏逐层检查

本次以已安装 `589e96b48a01a2309fb990124a3571eabf7f5e248809f888c407b50c5c297024` 为发布基线。用户已实机确认无时辩解的计数可见，检查范围转向其它数字屏及地窖系列屏框。

已修正两项共同导出问题。首先，材质数据图 gstack 的 A 是材质控制值，不能在缩放时作为透明度预乘 RGB；四通道现分别缩放，保留低 A 区域的原 B 发光遮罩。其次，纪念与受托的普通屏框材质采用动态固定发光，原导出器因 `dynamic=true` 跳过发光。新 producer 从已解出的原 CB16/CB17 表达式生成 `.view` 及 ADS=0 工厂快照，未知输入仍保留缺口。

六把地窖武器的材质图、共享原输入及纪念静态 fallback 已重建；纪念对应屏框从零恢复 43,936 个发光像素，受托对应框恢复 63,507 个。没有修改模型位置、UV0、骨骼或动画；应用前后 23 份现有模型/动画资源 SHA 一致。独立 GPU 原材质线性采样对照验证四通道缩放；29 项 Python 回归通过。生产 Java 对六份真实清单的 710 个 texel 最大误差为 `4.44e-16`，已知快照与显式静态结果相同，35 个未解动态仍无发光。受托、纪念与四款测试着色器的发光配方保留检查通过。

完整客户端 A→单层排除 B→完整恢复 C 检查保留原 sourceOpaque 层，八个目标的 A/C 最终帧逐像素一致。已测状态的正贡献为遗产 5,183、后世 26 层 82、纪念 26 层 40,804、受托 28,493 个像素。纪念完整截图另外确认普通屏幕底光及两侧/下方框线恢复，原动态表达式在 ADS=1 上传 `[0.02,2,1.06148]`。这不把全 pass 的像素数当作单个普通屏框的贡献数。

其它零值按原状态区分：继承 27 层原 flags=`0x4011`，不在 ADS 提交；后世 28/29 层原 RGB 门为 `1−ADS`，完全瞄准时关闭。已完成的额外腰射 A/B/C 案中，继承贡献 5,796 像素，后世 26/28/29 层分别贡献 518/166/1,267 像素，四案 A/C 均逐像素一致。证据保留在 `dsc-material-targeted-runtime/dsc-before-clock-fix.json`，发布仅采用其中四个已完成枪械案，不把整轮标为通过。

遗赠 16 层受真实刀剑能量及原插值状态控制。追加满能量案未完成：一次冻结时钟回退重置了插值，后续同步补测又未能取得稳定冻结确认；失败日志原样保留，本轮不据此推断生产动画或能量逻辑故障，也不宣称其满能量发光验收成功。遗赠普通材质 `80D0307C` 是独立的 `49→90→C33` 输入链，尚不能恢复其动态发光，不用固定亮度替代。

数字屏审计覆盖 51 把已安装武器中有 source_part 的 48 把、279 个选中材质。21 个缺失原材质引用已由最新版 Charm 补导出，覆盖表 missing/ambiguous 为零；共发现七把、八个第一人称数字层。另五层原 flags=`0x4010`，未强行开启。三个手工模型 Mindbender's Ambition、Sunshot、Sweet Business 缺少 source_part，未作原材质覆盖保证；Sweet Business 旧 `text_show` 没有对应模型 anchor，不能算已接入物理数字屏。

除无时辩解和纪念外，新接入强音-15、辛多尼亚-AR1、SUROS 返祖、魔鬼阿尔达 II、因弗内斯-SR2 的六个原数字层，保留原指数取位、atlas RGBA/tint/反相/alpha 数学以及四级 mip、repeat 与 −0.5 bias。数字消费真实弹匣加膛内弹量，未烘焙固定数字。强音原缺 global25 允许项和错误 clamp/mip0 采样也已修正。纪念在 Iris 下只对纯原 cutout 数字家族启用实时原数字绘制，其它不兼容 opaque 材质保留 fallback。

88 组实际客户端检查包含关闭光影/Photon、完整腰射/瞄准、24/9 发与逐原材质诊断。数字变化以模型数字 ROI 验证，不用 HUD 或静态图片证明。原版未提交、状态关闭或几何遮挡的层保留零值，不记作可见性通过。

最终确认六把有可见实时计数证据：无时辩解、纪念、强音-15、辛多尼亚-AR1、SUROS 返祖、因弗内斯-SR2。前四把验证瞄准视图，SUROS 与因弗内斯确认腰射视图；均含无光影和 Photon。因弗内斯 `80CF7455` 腰射有实际深度样本及 `024→009` 数字变化，旧报告把它的 ADS 零值误写为全部不可见，现仅更正状态说明。其跨弹量截图有约 1 像素位置变化，ROI 数值不冒充严格同帧隔离字形面积，详见 `inverness-hip-numeral-change-analysis.json`。

仍未验收可见的是魔鬼阿尔达 II、因弗内斯-SR2 共用的两个 `80CF6CAD` 数字层；当前腰射/ADS 真实深度样本为零。原转换几何一致且射线有主体遮挡证据，但原游戏相机链尚未完全恢复，不能据此断言原版也应不可见。

边界保留：换色后的扩展名省略皮肤及 Iris 普通材质目前采用已知 ADS=0 发光快照，不能宣称该路径已接入动态 ADS 发光。原 DXBC 与生产 GLSL 的数字公式/字形格中心检查通过，但连续 UV/硬件 mip 采样仍未通过既定 `2e-4` 严格门槛，最大归一误差约 2.24%；未提高阈值或宣称完整跨 API 场景一致。无时辩解 D9 生产者及十层 Time Slip 触发/附着也仍是既有未完成项。

证据：`build/weapon-followup-20261007/dsc-emission/`、`dsc-material-runtime/`、`counter-iris-runtime/`、`counter-source-review/`。发布收据位于 `dsc-counter-release/`；其中实际安装 SHA、变更条目与验收边界以最终收据为准。

本轮 `build verifyGunDataParity check` 通过，已安装到 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`。SHA-256：`8886a56f103a8b4327abab88ef1449a6520bfbe6ad51abedfc5ebd5ea6226409`，1,061,544,883 字节。对基线共 104 个预期条目变化（88 资源），35 个运行类与构建逐字节一致，0 个非预期变化、0 个 GameTest 类；刀剑碰撞类、已有几何与动画保持一致。`SkinApplier` 源码未改，其 class 只因内联缓存版本 7→8 发生五处常量变化，已独立核对反汇编。

原 JAR 已保留到 `backups/destiny2mod-before-dsc-counters-589e96b48a01.jar`；安装收据为 `dsc-counter-release/install-receipt.json`。六个导出根目录、五个活动包的共享依赖与未变化工厂贴图也已补齐，434 项闭包检查通过。发布验收明确保留上述未完成项，未制作额外 ZIP。
