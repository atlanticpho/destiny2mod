# 自制技能特效撤出与原版圣盾材质层移植

后续记录：[新版圣盾投掷第二源条带](NATIVE_SHIELD_SOURCE_RIBBON_2026-10-12.md)、[冰影两个源粒子层](NATIVE_SILENCE_SOURCE_LAYERS_2026-10-13.md)、[烈日战锤源粒子层](NATIVE_SOLAR_HAMMER_SOURCE_LAYER_2026-10-13.md)。本文结尾的 `unsupported 0x5D` 是首批历史快照；该指令已在后续批次解码，第二层已转换并接入。原历史回执和本文其余内容保留。

当前继续遵循：全部此前自制技能特效退出运行，星相/碎片暂缓。原版 mesh、纹理、用户修改的动作/BB、武器独立效果和 `art/abilities/d2_pulse_86657/` 研究保留。本批没有增加 Photon/LDLib 依赖；现有原版武器渲染基础已能承载这一层源材质。

## 自制效果撤出

上一批已关闭 Arc/Hunter 光效事件、身体光晕、Blink 残影/镜头缩放、移动/超能尾迹、程序屏障、手雷替代模型/光环/屏闪、裂痕 shader/屏幕层、光球 Snowstorm 和技能原型，以及服务端替代粒子。

本次检查进一步发现并处理三个实际遗漏：

- `/d2native radial` 诊断命令仍可进入全屏径向模糊。现在 start 和 HUD 绘制两处都拒绝启动并清空状态；原 86657 shader 与研究资源保留。
- 职业施法护盾的三参 `MobEffectInstance` 默认带药水粒子。改为隐藏粒子，护盾数值、寿命与 HUD 状态保留。
- 技能冻结通过 `FrozenTicks` 顺带产生 MC 粉雪全屏遮罩。技能明确拥有的 `FreezeSource` 不再写入该字段；冻结玩法仍使用独立 FROZEN/移动/AI 状态。武器及环境来源已有值不改，同时存在的其他来源不会因技能清理而提前解除。

公共 `SnowstormEffects` 在加载、定义查找、draw 和 surface 拒绝全部当前 31 个旧技能效果名称，`VolumetricEffects` 的直接入口也拒绝，避免仅关闭调用者留下绕过路径。独立武器/Walker 路径不共享这些名称。状态 HUD、实际致盲和隐身属于已有玩法状态，没有称为原版特效还原。

可复跑检查：`tools/destiny_skill_assets/latest/audit_skill_fx_runtime_admission.py --out <fresh directory>`。本次 `skill_effects_20261012/native_only_runtime_audit_run3/` 包含 36 项静态调用/门控检查、30 个文件快照、实际 MC 粉雪消费者及药水默认参数摘录。它不是全 GPU 绘制统计或新实机验收。

## 首个新版源材质层

只接入圣盾投掷的一个已确认配置拥有图元：

`4220332374 / 80DE1091 → wrapper 80A5B1F0 → component 80A5B1EE@15176 → entity 80C3114F → sequencer 80C36022 → work1@5304 (808067B9) → particle 80C36016 → program 80C36014 / material 80C36015 → VS 80C3113C / PS 80C3113E → textures 80A683A8 / 80D8A475`。

源版本为实际安装 `245048.26.10.05.2202.v500_live.main`；Manifest 清单仍是此前冻结的 244213，不能混称。同技能配置链各字段、原始文件、typed schema、SHA 和提取版本见下列证据。没有用资源名、外观相似或单个哈希存在认定技能绑定。

保留源 PS 两张贴图的噪声/扭曲、径向 alpha、原颜色常量、HDR×10 和预乘混合，及全部 18 个原 mip、线性/sRGB、wrap、trilinear 与 −0.5 bias。源 stage1 的 size、Generic1/2 曲线作为闭合表达式进入 Java；没有手写相似颜色、光环或额外淡出。

源 VS 是轴向 1:4 矩形：角点先交换 x/y 并应用 `.25,1` 比例，保留原 UV、角度门和 4 源世界单位近距门。它不是普通方形 billboard。所有相机相对位置先用 double 相减再转 float，避免远坐标压塌短边。

MC 适配单独列出：服务器实际存活的同哈希投射物提供位置和存在性，速度方向提供源 frame 的 Z 轴，速度长度×20 供给尚未确认原 host 语义的 bank5:3.y；未暂停的 MC 世界秒供给源 host1，1 源世界单位映射 1 MC 格，局部位置/roll/flag 为零，可见性为一。每个实际投射物每帧仅画一个源 quad，原资料没有证明出生分布或发射率，因此不生成自造尾迹/粒子云。绘制随实体删除/取消结束；曝光采用 1、源场景雾贡献为 0，使用 MC 硬深度。96 格剔除和 Iris 光影包下留空是当前兼容限制。

新 `NativeShieldThrowEffect` 只准入确切技能、源版本、particle/program/material 和三份源 SHA；独立路径不开放旧的全局 native preview 门。`authoredSkillEffectsAllowed()` 与 `nativeSkillEmittersAdmitted()` 仍为 false。

## 可重复工具与证据

- 参数编译：`art/abilities/d2_skills_245048_20261010/native_vfx_port_20261012/shield_program_run1/compile_program.py`。同目录 output 的 `shield_throw_source_program.json` 保存链、源树、门控/几何和 804 组采样；`shield_throw_runtime_uniforms.json` 是运行表达式输入。原 VM 与闭合树残差为 0，仅证明转换算术。
- 材质编译：`tools/destiny_skill_assets/latest/export_shield_material_port.py --gpu --out <fresh directory>`。`skill_effects_20261012/native_vfx_port_20261012/shield_material_run1/` 保存 DXBC/HLSL/TFX 指纹、材质、GLSL、原 mip 和实际 GPU 检查。8 组紧凑 GLSL 与逐寄存器 HLSL 直译 GLSL 的最大误差为 0；独立 NumPy 核心算术误差不超过 2.15×10⁻⁶。它是中性场景材质平面检查，不是原 D3D 执行或 MC 技能验收。
- 发布：`tools/destiny_skill_assets/latest/publish_shield_source_layer.py --program <runtime_uniforms.json> --material-dir <material directory> --out <fresh directory> --install`。当前 `publish_run4` 已备份/发布 23 项运行资源；run1/run2 在进入生产复制前因 Windows 长路径失败保留，工具改为扩展路径。run3 的 shader include 使用引号，被 MC 解析为 core 相对路径；run4 修为尖括号的 include 全局路径。全部原 PNG 逐字节复制，没有重采样或生成 mip。
- 运行代码：`client/render/NativeShieldThrowEffect.java`、`NativeParticleUniforms.java`；不参与伤害、能量、碰撞或实际位移。

## 验证边界与剩余项

本批初次统一 `compileJava/processResources` 通过，随后修源 quad 远坐标精度。新 `client_stage_run1` 只验证源材质层：一次真实 C2S 圣盾投掷与一个独立标明的受控服务器弹体夹具，观察实际顶点提交、原资源、删除清理与世界退出。没有重播旧 FP 动作全集。

实际客户端 run1 在 shader 加载期失败，未打开世界、0 用例、0 PNG；虽然 Gradle 返回 0 / BUILD SUCCESSFUL，不能作为客户端通过。`client-run1.log`、`freeze_run1.json`、`shield-source-run1.process.json` 保留失败证据。修正 include 后用 `freeze_run2.json`（SHA256 `56830fc08871388d2efb08fc63e61952e6b241922275950775c524d977c65d79`）重新冻结，复用尚未打开的隔离世界启动 run2，不覆盖失败记录。

run2 的实际两用例完成，`client_stage_run1/review_run2.json` 通过运行接线检查：真实 C2S 施法一次、释放包一次，实际源 quad 提交 20 次；独立受控实体提交 3 次。两项删除后均连续 13 tick 无新提交，退出后计数和活动弹体清零，旧 authored/global preview 门均为 false。实际加载的 profile 和 18 份原 mip 有 SHA；6 张实际截图已逐张查看，during 能看到紫色轴向材质层，before/after 无该层。场景与原 mesh 偏暗、材质层细小，未通过原版视觉匹配。侧面 8m 相机是仅客户端的 QA 观察工具，未改变服务器弹体或施法时点，不覆盖本人 FP 或真实多人。

实际输出完整归档到 `client_actual_run2/`：actual 保存两用例回执与六图，attempt_evidence 保存两轮日志/进程/冻结清单，1331 份冻结输入按 SHA 平铺保存并附原路径索引。归档回执 SHA256 `6c1fd9e81d049c45bdf5882d8b5361d5be1b0639e9d4d8188c71a266fcc52e7d`。归档初次复制的 Windows 路径超长失败另存说明，没有覆盖实际运行证据。

最终统一生产构建 `compileJava processResources verifyGunDataParity jar` 通过，`package_run1/jar_verification.json` 核对 524 项资源、151 个必需编译类与当前源码/构建输出字节一致，精确 QA 类混入为 0；先前 14 FP/17 profiles 的 29 份资源仍与 foundation 冻结版本字节一致。旧 JAR 已备份，审阅包 `package_run1/destiny2mod-1.0.0-native-vfx-review.jar` 大小 1,296,862,483 字节，SHA256 `3d94b9eeadc2ea46bfd873084f88f7a69da9767451a1e2696e78857d0b676259`，未安装到用户游戏目录。协议仍为 27，使用该包需双端更新重启。打包检查不提升视觉或完整体系验收状态。

当前源层状态：已提取、已转换、已接入，单集成客户端实际绘制与删除清理已验证；视觉匹配、原版完整 emitter 和多人未验证。完整原版技能特效验收仍为 0。同 sequencer 的 `80C3601F / 80C36019` 仍遇未支持 `0x5D`，原生挂接、出生分布、完整调度、命中分支、源场景雾/HDR 后处理与真实多人三视角尚未恢复。一个源材质层不能代表完整圣盾效果，更不能代表四元素体系完成。
