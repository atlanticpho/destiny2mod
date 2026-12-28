# 弓类动态输入：本轮接通与剩余 producer

> 2026-10-09更新：本文保留历史研究记录；“后三getter未知、46未启用、D9ED未贯通”的结论已由当前原VM/原getter及MC生命周期证据取代。最新实现、当前opcode0x28/0x47和具体层余项见 [BOW_CURRENT_NATIVE_INPUTS_2026-10-09.md](BOW_CURRENT_NATIVE_INPUTS_2026-10-09.md)。BOW-03仍有独立producer余项，未全部完成。

本轮接通原 `7AA347DD` 在三把弓的实际材质消费者。它使用现有蓄力服务的明确 MC 适配器：本地有效请求的已验证 world/slot/weapon instance 与当前属性、perk 后的蓄力时长；远端复用服务器原有 charge session 的实体、instance、token 和时长。时钟在渲染时取分数，暂停不推进，不根据准星、动画名字或材质颜色猜值。原始词表的名称 `weapon_charge_fraction` 是来源标记，**没有因此宣称原 native getter 已恢复**。

|武器|原实际消费者|本轮变化|
|---|---|---|
|Trinity Ghoul|`80CF6A09`，variant 47，cb8|恢复原 charge-dependent TFX 颜色表达式|
|No Turning Back|`80CF6A09` 的身体、瞄具两层，variant 47，cb8|两层使用相同原表达式，保留各自原顶点颜色与采样|
|Ticuu's Divination|`80CF7D29`，variant 48，cb28|恢复原 charge-dependent 强度表达式|

`source_object_channels.py` 接纳已存在的 MC charge leaf，并保留原元素选择适配器；没有把 sibling `F7B1BF03/D9ED22AC` 等也改为 charge。`refresh_material_object_bindings.py` 从当前 owned proof 的原 TFX 重新绑定运行表达式，保护原几何、UV、采样器、纹理、曲线、零件与动画，不能整枪重编覆盖修好的采样元数据。三把的安装校验 `errors=[]`。原 source chapter 中写“cancel/release clears request”的旧元数据过宽：本地松手会冻结 released fraction，直到对应 discharge 清除；远端松手结束其服务器 charge session。

`NativeChargeAudio.renderFraction` 为表示层只读 getter。它校验 session 所有者实体、世界、实际主手 gun ID 与 instance，再以 tick 已累计时长加当前 render 间隔取 fraction；它不授权射击。源派生通道仍用既有独立实例 State 与原插值，不把每个渲染帧当一次新的 shot。

## 原始 ADS alias 已接通

Trinity 原 owned component `80CECBA9`（SHA `b06cd7e58ce2bba19051f3eebd6c04ab0156daf45eaf42c47ce181c7c1e5f68f`）的 channel 107 `D9C46BC4`，原位置 25728，字节码 **`4a004c00`**，唯一依赖是 channel 145 `79FD498A`，没有插值器。原程序的实际运算是 identity，而不是根据 `iron_sights` 名字猜测为 ADS。原 parent `79FD498A` 已由 MC 的实际瞄准过渡每帧提供。

通用 compiler 现在把这种可证明的无状态路径直接降为已有 render input。带插值、反馈或未知叶的路径继续拒绝。alias 不加入 fixed-clock State，也不新增 Java 不支持的 engine leaf，避免内部读到零或一帧前的 aim。三一 variant 53 / `80CFA91E` 的 cb9 和 variant 55 / `80CFA91B` 的 cb14、cb35、cb18、cb15 现在消费每帧 aim；其 `D9C46BC4` 已从中性及未恢复 producer 列表移除。另两把弓没有这个源消费者，局部刷新保留现有 charge 表达式。

## 验证

- 19 项 object-channel / bow-forward 单元测试通过，覆盖 charge leaf 明确适配、未知 sibling 保持拒绝与中性、原元素适配保留、未绑定输入不偷偷补零、alias-only 不需要 graph、逐帧 aim、不得跳过原插值与反馈，以及原 Gradient8、分块顶点颜色和有效除零保护。
- `build/bow-dynamic-input-20261008/charge-gpu.json`：**210 案通过**。每案分别计算 owned 原 TFX 全常量与安装 profile 的实际动态常量，最大常量误差 **0**；再将原 TFX 常量送入未修改原始 PS DXBC，将运行常量送入生产 GLSL，覆盖 7 个蓄力分数、三种 UV/尺寸、47 的三种原顶点颜色。最大归一误差 **0.0047150627**，低于既有 **0.005** 工程阈值，未放宽容差。
- `build/bow-dynamic-input-20261008/ads/ads-gpu.json`：原 identity 在固定 SHA 的 SK2999 原 VM 中 **135 组 float4** 逐 float32 完全一致，包含非均匀分量与负数；不是执行最新版程序。三一 **42 案** owned 原 TFX → 实际安装 profile 全常量 → 未修改原 53/55 PS DXBC 与生产 GLSL 通过，全常量最大误差 **2.3842×10⁻⁷**（包含既有 LUT 的线性插值舍入）、PS 最大归一误差 **0.0001064490**。测试独立变化 7 个 aim 值与三种 UV/尺寸，未知 sibling 保持现有中性输入，未把未知通道伪造为 aim。
- GPU 使用 `native_glsl.load` 按实际生产 wrapper 展开。variant 48、53 分派 `d2_lens_bow_forward.fsh`（expanded SHA `99bd421c39ca6ae3369970f4bd6776dad78fcc36a30adf5ba7f87f3f998a7212`）；variant 55 分派 `d2_lens_trinity.fsh`（`eb3fac886ee06849e2165c7e769a9b2afc7790b3868eeaf4b5306683a8d45788`）。variant 47 则使用 `d2_lens_radial_cube.fsh`（`47f11eb1b4163891e468c89e056a790f876a880d205461329c46351e139d3e7b`）。这些 wrapper 的宏及入口不同，展开 SHA 应分别记录；本轮共用 core 文件 SHA 为 `761af05121bfb0dee1d12133ed71dddbfcaaae5485de9304f448118f0385c064`。ADS 全常量误差的精确值为 **2.384185791015625e-7**。
- 三弓原几何与所有动画 SHA 保持；profile 及 original proof staging/安装回执位于 `build/bow-dynamic-input-20261008/{inventory}/`。54/55 的 proof 同步独立 sampling 代理的 1404 案接受记录；其采样 payload 没有在本次重建。
- 实际 MC 输入、状态切换和客户端绘制由主任务统一验收；本子任务没有运行 Gradle、启动 MC 或替换正式 JAR。

## 本次追加：91B 原顶点动态与对象曲线

`80CFA91B` 的六常量 G/B 顶点程序已接入 `NativeVertexDeformation.colour_gb_clamp_v1`。编译器按完整原 Pixel/Vertex 算式合同识别，保留原 t0 `R8G8B8A8_UNORM` G/B 顶点颜色、原夹限、源米制坐标和位移先于骨骼变换的顺序，再换算为现有 38 倍模型空间。原 `1C433B39` 插值消费当前实际持有适配器；原 `D9C46BC4` identity 消费逐帧 ADS。`D9ED22AC` 仍独立显式 neutral，未把它改名为蓄力或瞄准。

`source_trinity_vertices.py --install` 已局部安装源码资源、工作台和 resourcepack，6 层检查 `errors=[]`。只增加第 55 层顶点执行；现有几何、UV、动画、像素采样 payload 及 54/55 的 sampling receipt 均受深度相等/文件 SHA 保护。未构建或安装正式 JAR，客户端由主任务统一验收。

- `build/bow-vertex-input-20261008/oracle/original-vs-java.json`：执行未修改原 91B VS DXBC，**315 案 / 4410 顶点**，覆盖原 G/B 颜色、7 个 equipped 值、5 个 ADS 值、3 个算式测试用未知值和 3 个骨变换。原 VS 误差不超过 `1e-6`；实际生产 Java helper 与原文提取的生产 Expression 最大模型误差 **2.3841858e-6**，阈值 `1e-5`。共享 mesh 不变、实例间不串值；源 VS、源 mesh、顶点 payload、生产 Java 和 Expression 的 SHA 改变均拒绝旧 receipt。未知值 sweep 只证明算式，不证明 producer。
- `build/bow-vertex-input-20261008/source-channel-vm.json`：原 `D9ED22AC` 与 `07AA2D14` 的 Floor/Spline4/Spline8 表达式已解码。固定 SHA 的 SK2999 原 VM 对照 **706 案**，误差 **0**；另有 **387 个非均匀 float4 曲线案**及 **129 个有符号 Floor 案**。实际生产 Java Expression 原文编译对照 **1222 案**通过。原曲线 handler 为 `(c3*x+c2)*(x*x)+(c1*x+c0)`，按原 mask 对所选 float bits 做 XOR；旧 Java 的重新分组与求和已修正。非均匀任意向量可能产生原 XOR 非有限值，生产仍拒绝，不把算式测试向量当游戏输入。
- `python -m unittest test_source_object_channels test_source_bow_forward -v`：**20 项**通过。新测试证明 Floor/Spline8 解码后仍按实际未知叶拒绝，不因解码成功而绕过 producer。

这次消除了“91B 无六常量执行器”及“D9ED/07AA 对象曲线尚不能解码”两项；剩下的是原 native 返回值语义，不再把这些问题混为动画或材质算式缺失。

## 未接通部分的具体边界

46 仍不启用。原 `07AA2D14` 需要 **全部四个**叶 `7AA347DD / 8C2B3422 / F7B1BF03 / E0DE5647`；只接通 charge 不足以令原 `0.2 / width` 安全执行。后三个返回值 producer 仍未恢复，不能设为任意常量、epsilon 或复制充能进度。已存在的 accessor 仍证明 native owner `80802CE8` 的 selector `5 / 7 / 8 / 9`，没有证明其 getter 返回语义。

52 的 `D9ED22AC/F7B1BF03/8F1C92AD`，49 的 `DC11C6CF/288241AE/F7B1BF03/D9ED22AC`，以及 53 的 `D9ED22AC` 仍未接通。91B VS 的六常量执行已完成，剩余 `D9ED22AC` 原 producer。其原表达式只依赖 `7AA347DD/E0DE5647`，前者已有明确 MC 蓄力适配，后者返回值仍未知。47 中除 `7AA347DD` 外的未知输入同样继续明确中性。`8F1C92AD` 的源 identity 指向 `8B1CAF28`，该叶仍无可靠返回值；解出 identity 本身不产生新的运行输入。已有 `1C433B39 ← saturate(6A1C27EE)` 的原 equipped-intro 插值可消费实际持有输入，但不能把未知 `D9ED22AC` 等改名为 ADS 或充能。因此本轮结果是明确的源消费者贯通，**不是所有弓动态层全部完成**。

额外有界原程序检查找到固定 SHA 的 SK2999 映像内 `80802CE8` / `80802CE9` 原编译元数据，identity 行分别位于 `01D02D10` / `01D015C0`，metadata 位于 `038A3DD0` / `038514E0`。这证明旧映像也存在这些 schema 标识；没有由此恢复 selectors 5/7/8/9 的实现，不将相同 schema 号当作最新版 getter 行为已验证。要继续闭合，需要实际 getter 或其状态写入点及字段值语义，而不是再找另一张效果贴图。
