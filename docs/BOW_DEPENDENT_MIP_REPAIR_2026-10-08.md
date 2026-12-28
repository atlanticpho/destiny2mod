# 弓类 dependent mip 采样修复

> 2026-10-09：本页采样证据继续有效。原动态输入的新进展及47/49/52/54/55未恢复来源单列于 [BOW_CURRENT_NATIVE_INPUTS_2026-10-09.md](BOW_CURRENT_NATIVE_INPUTS_2026-10-09.md)，不能将采样一致等同于全部原producer贯通。

## 本轮交付

在此前 47/49 层之外，正式接入三条原透明发光层：Trinity Ghoul 的 `80D0E3DB` parts 27/31，共用原 PS `80CF6A0F`（variant 52）；Ticuu's Divination 的 `80D05EF8` part 24，原 PS `80CF7D29`（variant 48）。无武器 ID 专用颜色、时间曲线、补画贴图或自编动作。

52 按完整原 PS 算术和 VS 插值接口识别，保留三个原贴图 t4/t5/t6、原 sRGB view、完整原 mip 链、TFX sampler3、source vertex color 与 UV 分块后插值颜色。48 按原程序身份及完整已验证常量接口接纳，保留两个原贴图与原动态求值。两类均要求原 MIN_MAG_MIP_LINEAR 过滤契约。

## 已证实的采样原因

1. 本机 AMD GL 的硬件 trilinear 会改变分数 mip 混合。例如常色 mip ramp 在 LOD 1.7630344 时，原 D3D 输出 0.176171884，GL `textureLod` 输出 0.182421878；整数 LOD 及 1.5 的同图采样则相等。该诊断排除了 UV、颜色、sRGB 和源常量差异。
2. `textureQueryLOD(...).y` 的原 lambda 与 D3D `CalculateLevelOfDetail` 对照一致；手算 log2 与源量化不一致，且 dependent UV 会放大差异。
3. 先前 helper 虽然写了 query 分支，AMD GLSL150 中 `#extension GL_ARB_texture_query_lod : enable` 并没有令 `#ifdef GL_ARB_texture_query_lod` 为真。实测预处理输出为 false，helper 仍在走 fallback；直接调用的诊断却走了正确 query，造成“诊断已匹配、生产仍不匹配”。nested 常色 mip ramp 进一步量化到约 0.493 级差。
4. 修复为专用 shader 明确 require 该扩展，直接调用 query，不用扩展宏猜能力；两次整数 LOD 的硬件双线性采样再显式 mix，避免 GL trilinear 分数优化。手动量化 bilinear 仍有阈值附近误差，因此保留两个 API 已对照通过的硬件双线性。

`NativeLensRenderer` 按 GL capability 可选注册 `minecraft:d2_lens_bow_forward`。48/52 使用此 shader；旧 `minecraft:d2_lens_radial_cube` 继续编译、消费其他材质，不因本特效增加 GL 扩展依赖。共享主体在 `destiny2_lens_core.glsl`，每个 GPU 报告的 `production_shader_sha256` 覆盖展开后的完整 shader，包括所有 include。

运行绑定给这些层单独创建原 RGBA8/SRGB8 mip 纹理对象，硬件 sRGB 在每级过滤前解码。纹理对象 bias 为零；原 bias/min/max 由 shader lambda 只应用一次。不能复用原 atlas 的 sampler 状态，也不能同时在纹理和 shader 上加 bias。

## 验证与安装

- `build/weapon-visual-repair-20261008/bow-flow/gpu-final.json`：`status=passed`，原始未改 PS DXBC 对生产专用 GLSL，224 案总集；原导出 RGBA8、硬件 SRGB8、原 mip/sampler、多个 UV/尺寸/控制/时间/作者颜色/法线；最大归一误差 0.002397883916273713，低于既有 0.005 工程阈值，未放宽容差。
- `build/weapon-visual-repair-20261008/bow-flow/ticuu48-final.json`：`status=passed`，48 原 PS 独立 12 案，实际 RGBA8/SRGB8 原 mip，最大归一误差 1.4852926710773318e-7。
- 安装回执 `build/weapon-visual-repair-20261008/bow-flow/installed/install-814876685.json`、`install-3260753130.json`、`install-720351794.json`：`errors=[]`；只安装 lens profile 与递归贴图闭包，原几何及动画 SHA 保护断言通过，旧 profile 备份保留在相同目录 `before/`。
- 原 8 项 bow-forward 回归通过。之前三弓手轨 19 项回归、90 案 Java 原控制层/映射器对照及三弓实际 6 状态消费结果见 `BOW_HAND_CONTACT_REPAIR_2026-10-08.md`。

前次实机 52 为 1192 draw / 148654 depth samples，48 为 598 draw / 3321285 depth samples。这些计数不能证明 RGB 可见。最终 fixture 已增加真实绑定 RGBA16F FBO 前后 RGB 像素差，并覆盖三弓所有已接入 47/48/49/52/53/54/55。在原腰射充能≥.9 或 ADS≥.999 稳态每阶段最多三次，非零后停止，不修改未知输入或曝光。最终统一客户端结果由根任务归档。

## 明确保留的未完成项

|武器|未启用的源层|原因|
|---|---|---|
|Trinity Ghoul|`80CFD9C3_6`，PS `80CF63FE`/46|`07AA2D14` 原 producer 未知，中性零输入实际生效 `0.2/0`|
|Ticuu's Divination|`80D0758D_8`，同 46|同上|
|No Turning Back|`80CFE608_8`，同 46|同上|

47 的 `7AA347DD/F7B1BF03/D9ED22AC/50BC8D0A`、52 的 `D9ED22AC/F7B1BF03/8F1C92AD`、48 的 `D9ED22AC/7AA347DD`、49 的 `DC11C6CF/288241AE/F7B1BF03/D9ED22AC`，原 live producer 仍未验证；生产保持显式 neutral 输入并保留 runtime gap。48 的原 VS `D9ED22AC` 轴向位移仅采用已证明为 identity 的 neutral，未声称恢复原顶点动态。原场景曝光、雾、环境及最终 tone map 仍是明确 MC 适配器，GPU fixture 不证明完整命运2渲染器一致。

## Trinity 三层原程序追加

`80D0E227` parts 0/2/4 已接入原 PS `80CFA916`→54、`80CFA91B`→55、`80CFA91E`→53。保留 AlbedoPlate 三通道原 mask，不能套普通 gear 染色烘焙；原 NormalPlate/GStackPlate 五级 mip、ANISO4/clamp/bias -0.5、factory detail normal 与 cb7 UV/强度/磨损字段均保留。源 UV1 与 top-origin UV0 最大误差 2.4e-8，因此使用恢复原 UV 后的 texCoord，不再次翻转。

54/55 使用专用 `minecraft:d2_lens_trinity`，需要 query LOD 与 coarse derivative 扩展。`NativeBowCubeTexture` 在 unit 12 上传原六面及各 mip 为真实 SRGB8 cube，保留 seamless filtering；原 CalculateLOD 与 SampleLevel 双 bias 明确执行。detail normal 目前仅有原 mip0，maxLOD 明确 0。91B 原六常量 G/B VS 未知输入取 0 时位移严格 0；保留静态原几何，未把未知输入伪造为 ADS/charge/fire。

53 保留原 zero-border noise / sampler / TFX。元素采用现有明确 MC palette adapter，native attribute dispatch 未验证；Frame8 和未知对象输入保持明示 neutral。

- `trinity-pulse/gpu.json`：30 案未改原 PS 对生产展开 shader，passed，最大归一误差 7.51972e-5。
- `trinitygear/production-ps-gpu.json`：当前生产 shader 原 PS 324 案；162 恒定纹理方程、真实 square/wide 全部通过，最大约 2e-7。整体 status=failed：cropped footprint 原 ANISO4 第一处采样跨 API 差异被 HDR 发光放大，最大 0.104565，平均绝对误差 0.000357、p99 0.008087。未抬 .005 阈值，未声明全部纹素一致。sampling-audit.json 独立隔离到原 t0/t1/t2.Sample，并验证 GL 描述符与原 ANISO4/-0.5/五级 mip 一致。
- `trinitygear/production-binding-review.json`：独立只读实际安装绑定复核 PASS。
- `trinity-transparent-installed/install-814876685.json`：六层安装、errors=[]，保护几何/动画 SHA 保持，旧 profile 有备份。

以上相对证据路径均位于 `build/weapon-visual-repair-20261008/`。完整场景输入、91B 动态 VS producer、46 箭矢 provider 仍明确未贯通；原材质方程、实际像素与完整原版外观一致分别验收。

## Trinity 54/55 采样差异后续修复

上述 ANISO4 `0.104565` 是修复前基线。本轮补齐逐 Sample、UV、导数、LOD 与 mip 对照后，改为保留原各向异性 footprint 的 bias-only 整数 mip 显式混合，原 ANISO4/-0.5/五级 mip 与 `0.005` 阈值保持。未改原 PS 对生产 GLSL 的原 324 案最大误差降至 `0.0001770255`；扩展 1404 案通过，最大 `0.0004714289`。仅恢复旧采样 helper 的负对照再次失败于原 `0.104565`。完整证据、producer SHA 失效规则与边界见 [TRINITY_ANISOTROPIC_MIP_REPAIR_2026-10-08.md](TRINITY_ANISOTROPIC_MIP_REPAIR_2026-10-08.md)。此结论只解决已量化采样差异，不等同于原动态 producer 或完整场景恢复。
