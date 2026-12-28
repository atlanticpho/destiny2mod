# 隐士当前源染色程序（2026-10-09）

本项核对对象是 API `3354242550 / The Recluse / 隐士`。用户称呼“蜘蛛隐士”的实际物品身份尚未独立确认，不把这两个名字直接等同。本项没有使用历史导出图作为参考，也没有运行旧全枪导出入口。

## 已确认原因

当前 `weapon_3354242550.dye.json` 没有主体 chart。当前主体 `80CF83A7 / GenerateGbuffer` 的 Pixel DXBC SHA 为 `21c53f2ff2ab6884465becb51d9a4e638cbdc47d916e2cdb73a7bc3d2ff53c58`，当时没有对应的已验证程序 recipe，因此被保留为独立未知程序。运行时合成器复制原厂图后循环空 chart，选择着色器可以保存组件，但不能改变这些主体像素。

该枪的最新源包含三组未锁定的 Weapon1/2/3 染色字段；当前注册品级为 LEGENDARY，已有 `WeaponShaderService.supports` 允许它使用着色器。不存在需要扩大品级或绕过权限的问题。

源目录为 `E:/A1/weapons/workbench/3354242550/runs/latest_20261007_3354242550/source`。五个主体的原 model 字段与当前几何的 chart 放置记录逐字段相等：vertex indices、triangles、colour slots、UV0/UV1、UV1 provenance、material、source part。对应实体为 `80D0D648 / 80D0AB2F / 80D03EF5 / 80CFBB0B / 80D0DE44`，合计 15,172 个三角面，原槽集合为 0、1、2、4。

当前原 VS `80CEC489` 将 `int(normal.w*32767.0996)&7` 输出为 `o2.w=slot+.1`；PS `80CEC1C2` 读取 `uint(v2.w)`，以 9-row stride 选择六组 Primary/Secondary 字段。没有根据物品名、底色或区域大小猜槽。

## 源公式与通用接入

独立执行最新未修改 DXBC 后，主体染色 RGB、wear、detail normal、smoothness、发光与通用 PlayerGear 公式一致。未染区域的金属度拥有自己的原字段：

`native metal = gstack.A * cb0[2].x + cb0[2].y = 10*A - 0.225`

当前源 JSON 保留原 float 数值文本 `[10,-0.225]`，GPU 装载为 float32。TFX 解码实际写入 7、8、9、11、12、13、14，不写金属度 2、材质索引 3、发光增益 15 或法线解码 16，故这些静态字段不会被误当作运行时值。通用源码只为该字节码 recipe 声明 `base_metallic_cb_index=2`，并检查原 `t2.Sample` 的 A→CB affine 消费表达式和 TFX 写入集合。

每个 chart 增加可选 `base_metallic_scale_bias`。CPU、Python 烘焙和完整 GPU dye producer 都使用它；缺省仍为 `[7.96875,0]`，其他已安装武器没有重导。GPU recipe 从 3 个 vec4 扩为 4 个，保留旧三参数 producer 重载和相同默认值。`NativeDyeSynth.VERSION=9` 使旧合成缓存不再遮蔽新源契约。

新有界 stager 只读取最新源 model/plate/dye 字段，沿当前已安装几何的 atlas 放置生成五个主体 chart。独立透明与贴花区域保持各自的原程序边界；没有把整个枪硬涂成统一颜色。配套资源已安装到源码资源目录：21 个引用文件中 14 个发生内容变化，包括染色 manifest、8 张 atlas、3 张新 neutral plate，以及配套 GLSL/JSON；另外 7 个内容寻址引用原本已相同。

## 独立验证与真实游戏边界

- `audit_recluse_current_dye.py`：真实 D3D11 执行未修改的当前 Pixel DXBC，六槽 × 十一个 alpha（含未染与阈值边界）× 两组 AO，共 132 例。修复前唯一显著误差为金属度 0.16914062；原颜色等公式误差不超过 3.44e-7。
- `check_recluse_current_dye_adapters.py`：实际生产 Java CPU 与配套 GPU producer 对相同最新 DXBC 输出全部 PASS；最大数值误差约 3.12e-7，金属度与材质索引编码误差为 0 byte。显式默认与旧重载的 GPU 结果在 132 例逐 bit 相同。这验证默认兼容，不代替其他武器实机验收。
- `audit_recluse_current_dye_source.py`：最新自身模型归属、5 chart/15,172 三角面、原字段及安装的 21 个引用完整性 PASS。

数值测试使用受控常量贴图隔离材质方程，原 CB14=0，因此 scene auxiliary glow 保持中性；没有声称恢复 Destiny 场景曝光、光照或全部动态场景输入。原负值与 -1 sentinel 只在 Minecraft UNORM/PBR 适配边界夹取。当前 shaderpack 的实际 PBR、UI 选取、第一/第三人称和另外两把默认武器回归由 root 运行，本文尚不记录其 PASS。

## 可重跑入口与收据

在仓库根设置 `PYTHONPATH=tools/weapon_pipeline;build/weapon-tools/python`，使用配置的 Python：

```text
python tools/weapon_pipeline/audit_recluse_current_dye.py --check-adapter
python tools/weapon_pipeline/check_recluse_current_dye_adapters.py
python tools/weapon_pipeline/recluse_current_dye_resources.py --output build/recluse-dye-current-20261009/resources --material
python tools/weapon_pipeline/recluse_current_dye_resources.py --output build/recluse-dye-current-20261009/resources --install
python tools/weapon_pipeline/audit_recluse_current_dye_source.py
```

stager 不自动改生产资源；安装显式分步执行，逐文件检查 stage SHA 和生产文件的原/目标 SHA，拒绝覆盖并发变化。全部精确引用和 SHA 在 `build/recluse-dye-current-20261009/resource-stage.json`；安装记录为 `resource-install.json`，最新源归属为 `source-closure.json`，数值为 `numeric/report.json`、`numeric/adapter-report.json`。此处没有执行 Gradle、Minecraft 或安装 JAR。

## 集成后的实际客户端验证（2026-10-09 01:48）

无光影真实客户端已运行：隐士的五个 chart 被正常第一人称 renderer 使用，隐秘传承与柏尔古希亚之夜各有 1225950 个实际 GPU 颜色像素与当前原厂不同，两种染色彼此哈希也不同。真实退出/重进同一存档后，不打开着色器页即可恢复，且两种染色分别保持重进前的像素哈希。同期纪念、受托的选择恢复及 GL 生命周期通过。

回执：`build/ghost-client-smoke/skin-relogin-runtime/vanilla/acceptance.json`。本项确认当前 The Recluse（3354242550）恢复换色，不据此替用户确认“蜘蛛隐士”一词指向同一个武器/外观；也不把颜色发生变化称作全部原版场景视觉相等。

### Photon 集成回归

Photon 下隐士两种染色同样由正常 renderer 自动加载，真实退出/重进后保持实际 GPU 颜色哈希；当前 MaterialSet 的真实 N/S GL ID 与已经加载的 Iris holder 对应，三通道 live。纪念、受托的两种染色在同一运行也通过。没有用旧导出对照、没有打开外观页预热。回执：`build/fallen-client-smoke/skin-relogin-runtime/iris/acceptance.json`。这不代表全部原版场景视觉相等或用户“蜘蛛隐士”身份已确认。
