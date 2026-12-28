# 三一食尸鬼 54/55 原各向异性采样修复

此前两层原 PS `80CFA916` / `80CFA91B` 的 324 案最大归一误差为 `0.1045651212`，未通过既有 `0.005` 门槛。本轮修复生产用 `destiny2_trinity_gear.glsl` 的原 AlbedoPlate、NormalPlate、GStackPlate 采样；原 ANISO4、clamp、bias -0.5、五级 mip、sRGB view 和原纹理字节保持。

## 逐项定位

`tools/weapon_pipeline/check_trinity_sampling_gpu.py` 以独立编译的诊断 HLSL 对照生产 helper。诊断 PS 明确不是完整原 PS 的替代验收。三种原 plate，15 种 footprint，包括裁切、横纵长条、超过 4 的长短轴比、放大、旋转及剪切，共 540 案：

| 中间量 | 最大误差或归一误差 |
|---|---:|
| GPU 实际插值 UV | 0 |
| GPU 实际导数 | 0 |
| 原 unclamped lambda / GL query `.y` | 0 |
| 五个整数 mip 的 SampleLevel / textureLod | 0 |
| 原 Sample / 旧 GL 隐式 ANISO4 | 0.0297423769 |
| 保持原各向异性 footprint 的生产 helper | 0.0000004018 |

两个 API 的输入坐标、原 mip 内容、双线性样本和原 lambda 均相同。差异来自本机 AMD GL 的分数 mip 混合；GL query `.x` 也呈现量化后的级数，不能拿它替换原 lambda。`textureGrad` 仍复现旧差异；缩放导数再混合会改变各向异性 tap footprint，最大误差 `0.0539847352`，明确弃用。

另加零导数 UV 的 36 案，合计 576 案。此退化输入的 raw lambda 使用不同 API sentinel（D3D -64.5，GL 负 FLT_MAX），不列入上述非退化 lambda 等值结论；原采样与生产 helper 的实际放大像素仍严格一致。

生产 helper 读取 query `.y`，保留原导数，只分别增加 `floor(lambda)-lambda` 与 `ceil(lambda)-lambda` 的采样 bias，在两个整数 mip 间显式混合。原 texture sampler 的 -0.5 已在 query 结果中，未再添加一次。两个样本保持原各向异性采样位置；未降低 ANISO、移除 mip 或修改纹理来压低误差。GL getter 对三种实际纹理逐个断言 ANISO=4、bias=-0.5、LINEAR_MIPMAP_LINEAR、clamp、max mip=4。

## 完整原 PS 验收

`tools/weapon_pipeline/check_trinity_gear_gpu.py` 直接执行未改 `Pixel.bin` 对照生产展开 GLSL：

- 原 324 案全部通过，最大归一误差 `0.0001770255`。
- 扩展 1404 案全部通过，最大归一误差 `0.0004714289`；702 案恒定纹理方程、702 案原纹理，包含原视角/控制/弹药/最低反射 LOD 扫描及旋转、剪切、高各向异性、放大 footprint。
- Build-only 负对照仅将 helper 恢复成旧 `texture`，仍用同一完整原 PS、原 sampler、原 mip 和同一 `0.005` 门槛；324 案再次失败于 `0.1045651212`。
- 原 source admission 与新 GPU 证据失效测试共 8 项通过。改变 shader、PS、mip、阈值，移除原纹理样本或提交负对照报告均不能声明通过。

证据位于 `build/trinity-sampling-20261008/`：`diagnostic.json`、`intermediates.npz`、`full-ps-extended.json`、`negative-control/full-ps.json`、`producer-evidence.json`、`freeze-receipt.json`。旧独立完整 PS 报告保留为 `baseline-isolated-full-ps-gpu.json`，生产路径的同一旧误差由本轮负对照重新复现；首轮修复后 324 案保留为 `initial-fixed-production-ps-gpu.json`。

Producer 不再硬编码永远失败或永远成功。`gpu_acceptance` 保留 `prior_baseline`，每次核对完整展开 shader、两个原 PS、原 sampler 元数据、全部 plate/cube mip、factory gear 常量、原 PS 常量及主细节法线 SHA。任一变化或缺少报告都会回到未验证，并记录具体原因。共享 shader 改动后须重新执行 GPU sweep，不能沿用旧成功结论。

## 范围

此修复使已量化的两层原采样差异通过原工程门槛，并未宣称跨 API 逐比特一致。原 scene exposure、ambient、atmosphere 和 screen visibility 仍使用已标明的中性测试输入；未知的原动态输入和 91B 顶点变形由独立 producer 任务处理。本文子任务没有执行 Minecraft 构建、客户端或安装；最终运行绑定与实机验收由主任务归档。
