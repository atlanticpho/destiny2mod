# 原始弓类前向材质：本轮交付与明确缺口

> 2026-10-09：当前四getter/MC生命周期已接，46箭光已恢复；一去不返D9ED的当前0x47已解。本页原“46停用”是历史状态，当前具体层余项见 [BOW_CURRENT_NATIVE_INPUTS_2026-10-09.md](BOW_CURRENT_NATIVE_INPUTS_2026-10-09.md)。

此文保留最初转换时的验证记录。当前 charge、ADS、91B 顶点动态及对象曲线执行进展见 [BOW_DYNAMIC_INPUTS_2026-10-08.md](BOW_DYNAMIC_INPUTS_2026-10-08.md)，以下的初始 neutral / decoder 缺口不是当前交付状态。

本轮独立编译器识别原始完整 PS 算式及 VS 插值接口，不按武器、材质 ID 或程序 SHA 白名单接纳。SHA 仅记录来源。`80CF6A09` 身体/瞄具层共 3 层已由总流水线安装；`80CF63FE` 透明箭矢层保持禁用。生产资源已经冻结，报告整理未修改生产文件。

|武器|已安装 variant 47|未启用 variant 46|
|---|---|---|
|Trinity Ghoul 814876685|身体 `80D0E3DB_24`|箭矢 `80CFD9C3_6`|
|后无退路 720351794|身体 `80CFBD05_23`、瞄具 `80D01263_6`|已选箭矢 `80CFE608_8`|
|缇可预言 3260753130|本材质家族没有对应身体层|箭矢 `80D0758D_8`|

已只读逐层核对生产 `assets/destiny2_gunpack/native/weapon_<hash>_lens.json`：这 3 个 47 层与已验证 staging 完全相等，三把均没有 46 层。`bow-forward-staging.json` 已清除先前实验 46 层，只保留 3 个可安装 47 层；明确拒绝原因存入 `bow-forward-report.json`。

## 已完成的转换与验证

`source_bow_forward.py` 转换两个源 PS 家族的完整主要算式；47 保留源纹理 t4、sRGB、11 级 mip、采样器和原始顶点颜色。UV 分块时从原始未切分顶点开始，同时插值位置、UV、法线和颜色，解决“49 个源颜色对应 105 个分块顶点”的越界及错误着色，未用末颜色重复或截断补洞。

最新 TFX 的 Gradient8Const（opcode 73）转换为两个原始 Gradient4 组相加，保留两个原始控制点组、基色和边界。验证包含随机控制点、重合区间和端点，并与当前 Particle Machine 的独立 Gradient8 求值对比；这不是已经找到原游戏引擎 opcode 执行器的声明。未知 opcode、越界、scratch 冲突和实际生效的除零均继续拒绝。

8 个独立单元测试通过，日志为 `build/requested-weapons-20261007/bow-forward-tests.log`。原始未改动 PS DXBC 与实际生产 GLSL 的 D3D11/OpenGL GPU 对照 **128/128 通过**：46 为 32 组，47 为 96 组，涵盖 mip 缩小、UV 包裹、源顶点颜色混合、多个源参数/时间与非单位插值法线。最大归一误差 **0.002397883916273713**，低于本次跨 API 硬件采样工程容差 0.005；容差不是原始游戏参数。首轮发现 46 PS 入口额外 normalize 法线会改变源点积结果，总流水线已经去除该 normalize，最终重跑通过。

GPU 对照使用受控 VS 提供源插值量，验证原 PS 和转换 PS 的算式/纹理消费，不代表完整原 VS 骨骼变换或实机图像一致。原场景曝光、环境、雾及屏幕可见性在适配器中显式为 1。47 的元素通道 `49FCE899` 采用 API 元素与既有 DAMAGE_CHANNEL；`7AA347DD/F7B1BF03/D9ED22AC/50BC8D0A` 仍显式 neutral 0，没有宣称原生动态输入已贯通。身体在 MC 物品/手持世界视角复用原层，原第三人称可见性 bitmap 未验证。

## 46 的拒绝原因与边界

46 原始公式已经可以翻译并完成 GPU 对照，但原始 `07AA2D14` 运行输入尚不能从 MC 状态得到可靠值。其显式 neutral 0 会把原带宽变为 0，原 TFX 的 `0.2 / width` 由此出现 **实际生效的 0.2/0**。这不是无效通道，可以通过过滤未消费向量 lane 消除的问题。未填默认颜色、默认幅度、默认带宽，未加 epsilon，也未改写源公式绕过这个缺口，所以不启用 46。

本轮短链来源取证已经定位四个引擎 scalar accessor，记录在 `build/requested-weapons-20261007/bow-forward-binding-source/binding-review.json`：

|原通道叶|原 accessor|原 owner selector|
|---|---|---|
|7AA347DD|80CEA494|5|
|8C2B3422|80CEA496|7|
|F7B1BF03|80CEA497|8|
|E0DE5647|80CEA498|9|

四者资源 schema 为 `80809B23`，scalar 接口为 `808098D2/808098D3`，owner 为原生 schema `80802CE8`，definition 为 `80802CE9`。这些描述符证明接口与 selector ID，但没有 getter 名、可执行实现、返回范围或数值语义；不能因此把 `07AA2D14` 命名为拉弓进度。把原生 schema 当资源 FileHash 无法得到实现，缺少 package 0001 也不等于确认存在可导出的对应文件。对象表达式仍有 floor/spline 等执行缺口；补齐表达式与找出四个输入生产者是不同工作。

GPU fixture 明确提供 0.65–0.72 的源控制输入用于算式验证，这些输入不进入生产，不冒充 MC draw 对应关系。其他 Trinity/Ticuu 程序及源 PlayerGear 缺口未扩大研究，也未一并记为完成。

正式结果：`build/requested-weapons-20261007/bow-forward-report.json`、`bow-forward-gpu.json`、`bow-forward-binding-source/binding-review.json`。独立脚本与 include 为 `tools/weapon_pipeline/source_bow_forward.py`、`test_source_bow_forward.py`、`check_bow_forward_gpu.py`、`assets/minecraft/shaders/include/destiny2_bow_forward.glsl`。
