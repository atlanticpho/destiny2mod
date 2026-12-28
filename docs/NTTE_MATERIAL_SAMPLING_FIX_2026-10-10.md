# MATERIAL-02 无时辩解原采样修复

本轮修复的是镜框的 ANISO4 小数 mip 混合，以及第三人称射击 node21 的 moving-mask 原 mip 采样。没有把射击 node21 当作 Time Slip 门户，也没有推定 `D9ED22AC` 或 `Frame1:8` 的原游戏生产者。

## 当前资源

直接重新读取本机 Destiny 2 安装包，Steam `buildid` / `TargetBuildID` 为 **25753312**。未用上一轮导出的渲染结果充当正确答案，也没有查询线上版本。

- 当前库存 `1594120904` → pattern `80CED354` / content group `38279321` → 原厂实体 `80D04A0E`、`80CFEB43`、`80D0B63B`。
- 重新读取实体 61 条原 part 元数据，镜框实体 `80D0B63B` 的 part 2/3 原透明材质为 `80D023E7`。
- 镜框原 Pixel DXBC SHA256：`bbe40d1ae7e17d79dbdb4c21db736806524ca7929c40106c92f63d0cc2165128`。
- 射击节点原材质 `80CF6CF1` Pixel DXBC SHA256：`e3c0818144dd0b1dbf5e9ad50714cf1059c68842ea1262463e8bbcf33c5e9979`。当前 typed FX owner 链另由 NTTE-01 调查记录保留。
- 镜框原 albedo / gstack 每图 **5** 级 mip；moving-mask 颜色 / mask / noise 分别 **10 / 10 / 9** 级。新导出的每级 RGBA8 像素必须与现行 MOD 资产一致，测试遇到内容变化立即失败。

两支原 Pixel 程序、采样描述和本轮所用原 mip 内容与已导入资产一致，因此无需重复打包一套纹理；问题在取样阶段。新资源证据为 `build/material-02-repair-20261009/current-source/resource-provenance.json`，包含安装清单、当前库存链、part、原程序、TFX、sampler 及 plate 元数据指纹。

## 原因和实现

源纹理与 sampler 已保留，GL 硬件隐式 trilinear 的小数 mip 权重与同卡 D3D11 原 sampler 不一致。直接 `texture(...)` 的镜框重新复现出 **0.0342271** 的归一误差，超过原有 **0.008** 门槛。

共用 `destiny2_source_sampling.glsl` 读取绑定 sampler 的 unclamped lambda，然后在同一 UV、同一原始 derivative / ANISO footprint 下，以 bias 取相邻整数 mip 并显式混合。没有改成固定 mip0、缩放 derivative、取消 ANISO4、放宽阈值或改动原 DXBC。

`d2_lens_radial_cube.fsh` 的原 authored plate 分支消费此函数。`d2_world_effect.fsh` 的 moving-mask 分支用同一函数消费三原贴图。sRGB、原地址模式、原 −0.5 bias、原 mip 链和原方程继续保留；其余 world-effect 分支保持原取样路径。生产代码没有增加顶点提交或 GPU 回读。

## 离线 GPU 验收

原始 Pixel DXBC 在 D3D11 执行，现行 GLSL 在同一 RX 9070 XT 的 GL 执行；两者接收当前重新导出的相同原纹理内容。中性曝光、遮挡等场景输入明确给定，不代表完整命运 2 实机最终画面。

| 范围 | 用例 | 最大归一误差 | 保持原门槛 | 结果 |
| --- | ---: | ---: | ---: | --- |
| 镜框原 5 mip，magnification、全部 LOD、小数级、宽窄 footprint、旋转、斜切、4 组原 TFX 输入 | 264 | 0.00000117245 | 0.008 | 通过 |
| 相同当前源，仅撤掉显式 mip 混合的镜框负控 | 264 | 0.0508627 | 0.008 | 如预期失败 |
| moving-mask 原 10/10/9 mip，2–256 像素、UV 域 1/4/16、多生命周期 | 252 | 0.00000160933 | 0.0002 | 通过 |
| 相同当前源，仅撤掉显式 mip 混合的 moving-mask 负控 | 252 | 0.948516 | 0.0002 | 如预期失败 |
| Trinity 现行完整 PS 回归，旋转/斜切/原纹理及中性场景合同 | 1404 | 0.000471429 | 0.005 | 通过 |

证据：`build/material-02-repair-20261009/plate-current-full.json`、`moving-current-full.json`、两个 `*-negative-control.json`。Trinity 的新展开 shader 指纹报告已重生成到 `build/trinity-sampling-20261008/full-ps-extended.json`；原 PS 和实际编译分支未改。

新增/扩展的命令行测试为 `tools/weapon_pipeline/check_ntte_plate_native.py` 和 `check_ntte_moving_mask_current.py`。当前资源验证对库存链、Pixel 程序和每级原 mip 内容有硬校验，不能靠读取陈旧成功文件过关。

## 实际客户端验收入口

`runSourceWeaponClientSmoke -PgameTests -PsourceWeapon=weapon_1594120904 -PsourceSmokeScope=ntte_material` 应分别以关闭光影和 Photon 运行；固定输出在 `build/weapon-followup-20261007/ntte-repair-runtime`，每次必须按新时间戳归档。

本轮扩展 `SourceNtteMaterialClientSmoke`：镜框 mask / gstack 不再只查 mip0/4，改为逐级检查全部 5 级 GPU 原始 RGBA8；真实第三人称射击 node21 已绘制后，通过 `SourceMaterialMipWitness` 检查三贴图全部 **29** 级 GPU 像素、颜色空间、尺寸和 sampler。证据字段为 `actual_gpu_sampler_contracts.moving_mask_all_mips`，也进入第三人称 / 远端实际射击记录。回读只在测试模式执行。

两份测试类的独立 Java 21 编译已通过。实际 MC 普通渲染及用户配置的 `photon_v1.3a + Clrwl_1.0.5.zip` 已运行通过，回执分别归档在 `build/ntte-eyes-rocket-20261009/ntte-mips-vanilla`、`ntte-mips-photon`，均包含最终 framebuffer、全 mip GPU 读回及实际客户端/服务端射击派发记录。Photon 的第三人称真实射击改变 638 个画面像素，原 node21 深度样本 181；仅证明该射击层参与实际绘制，不把它当 Time Slip 门户。

两个运行的开发配置均逐字节恢复，用户配置未改。最终构建与安装由本轮总交付记录补充。NTTE-01 的门户附着及未解析动态输入仍独立保留，不能由本轮采样结果关闭。
