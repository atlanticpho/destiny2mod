# 新版圣盾投掷第二源条带：研究、转换与生产接入

本记录续接[首批源材质层与自制特效撤出记录](NATIVE_SKILL_VFX_PORT_AND_REMOVAL_2026-10-12.md)，记录本次 `80C3601F` 条带的源研究、转换、生产接入，以及随后统一完成的单集成客户端接线检查与审阅包。首批结尾的 `unsupported 0x5D` 是当时的历史快照；本批已解码该指令的数学语义，不改写首批回执。原版视觉匹配仍未通过。

## 源身份与绑定边界

实际资源版本为 `245048.26.10.05.2202.v500_live.main`。确切配置引用链为：

```text
圣盾投掷 inventory 4220332374 / item 80DE1091
  → wrapper 80A5B1F0
  → component 80A5B1EE（item-owned 配置）
  → entity 80C3114F
  → owned sequencer 80C36022
  → work[3] @6456 / schema 808067B9 / parent 3 / start 0
  → particle 80C3601F
  → program 80C36019 / material 80C3601C
  → VS 80C31145 / PS 80C31147
```

wrapper/component/entity/sequencer 与首批 `80C36016` 共用；两层由不同 work/particle/program/material 配置引用。这里确认的是同技能配置的拥有关系，不是原引擎 live dispatch、实际选择分支、挂点或发射调度。没有用资源名、外观或单个哈希存在认定绑定。

第二材质 `textures=[]`、`native_mip_count=0`：没有自有 VS/PS 贴图或原 mip 需要补出。源 PS 的 `t10` 是外部场景深度，`t11/t13/t20/t21` 属于场景雾资源，不能据此添加替代噪声、贴图或自造粒子。其原颜色、横向形状、纵向门、透明度、HDR×5 和预乘混合来自源程序/材质。

关键源 SHA-256：

| 数据 | SHA-256 |
| --- | --- |
| particle `80C3601F.bin` | `6975c2f33229b6089be4f09b4b09ca147ff3f803aef8466efa1f305b4780e125` |
| program `80C36019.bin` | `3fb148da1d79b6e3d897f22760a7fae0da6d6695a6739d4e8789e7ff62686759` |
| VS DXBC `80C3601C_Vertex.bin` | `1bf70a420b59cc6cf79ba1ccd79c61da150f1bf3eeac2cd687e83f62218aa698` |
| PS DXBC `80C3601C_Pixel.bin` | `97c1bff0886473baa2595a4c64f5d18d351c076ff3567491215f5c5c405f9889` |

源原文件路径、typed 字段、材质 TFX、HLSL/GLSL、冻结清单和其余 SHA 保存在 `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/` 下的 `shield_second_program_run1/` 与 `shield_second_material_run1/`，不替换原始提取文件。

## 五 vec4 点流与源曲线

源几何模式为 2，每点占五个 `float4`，每点两顶点，连续行构成开放条带；没有闭环证据。源 VS 的 base/stride/count/visibility 来自 `cb0[37].x / cb0[38].x / cb0[117].x / cb0[120].x`。

| 字段 | 已确认消费者与语义 | 生产输入/边界 |
| --- | --- | --- |
| `p0.w` | PS 纵向透明度门，VS 输出 `v0.x` | MC 实际弹体累计路径长度；原 host 坐标含义未绑定 |
| `p1.xyz` | 源 frame 变换后的点中心 | MC 实际弹体历史位置 |
| `p1.w` | 归一化年龄/灭活标量；严格 `>0.999000013` 时 VS alpha 为零 | 历史点 elapsed / 源寿命 |
| `p2.xyzw` | 本 VS/PS 不读取 | 未编造新用途 |
| `p3.xyz` | 源线性 RGB | 原 stage4 spline7 → 原常量12/13 lerp |
| `p4.xy` | 源世界轴中的宽度 yaw/pitch，方向为 `(cos(yaw)cos(pitch), sin(yaw)cos(pitch), sin(-pitch))` | 原 producer 未绑定；MC projected world-up 明示适配 |
| `p4.z` | 颜色 fade | 原 stage4 常量 0 |
| `p4.w` | opacity | 原 stage4 spline1/saturate × bank5:0.z 原 cubic/saturate |

源半宽为固定 `±0.449999988`，没有按年龄改宽的源曲线。MC 每段四顶点顺序为 `[2i,2i+1,2i+3,2i+2]`，对应源负侧/正侧及 UV 0/1；没有将条带改成普通 sprite。

寿命为 `0.4000000059604645` 秒，由真实 `Machine.scalar(10)` 读取 descriptor10 → bank6/register3/z 得出。全程序没有 bank6 写者，它是源常量寿命，不是手写 TTL。源角度门为 start 5° / span 10°，距离门为 `saturate(min(distance*0.666666985-0.666666985,10000-distance))`；切线长度不大于 `9.99999975e-6` 时沿用源 `+X` fallback。

stage3 的 `p1.xyz` 来自 bank2:3.xyz → bank2:5 → bank1:1.xyz；`p0.xyz` 来自 bank2:2.xyz → bank2:4 → bank1:0.xyz。旧首次输出中把前者写成 bank2:2、把灭活比较写成 `>=` 的文字已在新 `output_run2` 更正，旧输出保留，不作为当前发布输入。

运行表达式只接收 `skill_input.normalized_age` 与 `skill_input.emitter_strength`。后者进入源 `30x³−61x²+32x`/saturate；生产明确以存活 emitter 1 适配外部 bank5:0.z，没有另加自造 fade。`emission_span_bound=0.0` 不提供发射频率。stage7 原随机值驱动 stage0 descriptor62/bank4:0.x 的 −0.015 至 −0.025 标量，但其消费者未绑定，未据此推断出生间隔。

## 0x5D 解码及验证边界

程序 code 共145字节，八段长度为 `[27,13,8,32,60,0,0,5]`。`0x5D` 位于 stage1 的 code offset `0x25` / file offset `0x255`，没有立即数；消耗两帧和 axis/angle 两个 vec4，共六个 VM vec4，产生一帧、两个 vec4，再由 `4E 03` 写 transform slot3。

```text
42 11 5E  read_transform(slot1)
42 12 5E  read_transform(slot0)
42 13     axis=[0,1,0,0]
42 14     angleTurns=[0.25,0,0,0]
5D
4E 03     write_transform(slot3)
```

当前原图像 `current-metadata-stage2-image.bin` 的 SHA-256 为 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`。粒子 VM entry RVA `00C2B0C0`、dispatch `00C2EA0C`、handler `00C2E68A..00C2E8BB` 已定位。

令 `q1` 为 slot1、`q0` 为 slot0 的 xyzw 四元数。输出位置/尺度逐位保持 slot1；输出旋转为：

```text
q0 * axisAngle(normalize(axis.xyz), angleTurns*6.2831854820251465)
   * (-conjugate(q0)) * q1
```

乘法为 Hamilton product，原代码不归一化输出。负共轭必须保留；单位四元数时它与正共轭版本表示同一空间旋转，但输出符号相反。原可写数学常量通过已定位的原初始化 leaf 恢复，未将未初始化零值或猜测常量当源证据。

| 已执行检查 | 结果 | 不能据此认定的范围 |
| --- | --- | --- |
| 当前原 SSE 尾段128组：64单位、64非单位，含非交换旋转 | 最大误差 `2.384185791015625e-7`；位置/尺度逐位保持 | 完整 opcode 和 CRT sinf/cosf 没有执行；slot0/1 live provider、挂接及发射调度未恢复 |
| 点表达式516组：129年龄 × 4 emitter 输入 | 原 VM 与闭合表达式残差0 | 不等于原 host 输入、MC GPU 或完整 emitter 验证 |
| 独立材质 GPU 9组 | 紧凑 GLSL 对逐寄存器 HLSL 直译 GLSL 最大误差 `2.9802322387695312e-8`；对 NumPy 最大误差 `1.7285346984863281e-6` | 没有执行原 D3D；白色与合成向量仅算术夹具，未进入运行配色 |
| 独立几何 GPU 8组 | 对 CPU 源几何最大误差 `1.0132789611816406e-6` | 不证明原 host 点流、MC 画面或原版视觉匹配 |

128组原尾段证据使用 `native_5d_evidence/run3/opcode_5d_evidence.json`；run1/run2 保留失败的符号假设，不能作为通过记录。材质/几何检查见 `shield_second_material_run1/gpu_validation_receipt.json`。`output_run2` 只是更正文字和审计封装，确认 AST/表达式未变后复用既有516样本，`new_numeric_sample_evaluations=0`。

## 当前生产接入与 MC 适配

`client/render/NativeShieldThrowTrailEffect.java` 独立准入技能4220332374、版本、particle/program/material 及 program/VS/PS 三份源 SHA，通过 `NativeParticleUniforms` 执行闭合曲线。`ribbon_publish_run2/publication_receipt.json` 记录五份资源已备份并发布到 `src/main/resources`；首批23份资源没有被第二层发布覆盖。

生产适配明确如下：

- 每个实际客户端 `GuardianSkillProjectileEntity` 每 MC tick 记录一个同步弹体的 previous-tick 位置，渲染时追加插值 head；没有生成独立假弹体或源未证明的粒子云。点年龄使用未暂停 MC 时间和原0.4秒寿命。
- `p0.w` 取从首次观测点起累计的实际世界路径长度；宽度方向取 world-up 在实际速度垂直平面上的投影。原 longitudinal/yaw/pitch host 含义仍未绑定。1源 shader 世界单位映射1 MC格是明确单位适配。
- `emitter_strength=1` 表示实际存活 emitter，沿用源 cubic；不声称复原源 bank5:0.z 的动态生产者。birth transform3 数学已解，原 frame0/1 仍未绑定，实际 MC history frame 是适配。
- 使用原半宽、颜色、opacity/fade、角距门和严格灭活比较。每段沿源边顺序提交 quad，双面、预乘混合，不写深度；位置先用 double 减相机，再转 float，避免远坐标精度损失。
- MC 主画面深度在绘制前复制到独立目标；逆 MC projection 还原线性深度，供源 `saturate(2*(sceneDepth-clipW))` 相交式。曝光取1、源场景雾贡献取0（neutral fog），不宣称原场景雾/HDR后处理复原。
- `captureDepth()` 已同步主画面 stencil 格式，并在相同尺寸但 late-enable stencil 时重建；分配时保存/恢复 viewport、当前texture binding、depth-test开关、clear color/depth，外层恢复 read/draw FBO。这样避免已有持枪渲染启用 packed depth/stencil 后的格式不匹配。
- 删除、休止、隐形、换世界和登出会清历史；取消后没有独立延迟条带继续运行。每实体最多128点，超过8格/tick的桥段重置，96格绘制剔除；Iris光影包下留空是当前明确兼容限制。

本渲染器不参与技能合法性、能量、伤害、碰撞或服务端位移。`GuardianElementEffects.authoredSkillEffectsAllowed()` 与 `nativeSkillEmittersAdmitted()` 仍返回 false；单独的确证源层接入没有重新打开自制效果或旧 native preview 总门。用户已接受的第一人称连续前臂、道具握持/动画、Blockbench工程及并行 `art/abilities/d2_pulse_86657/` 研究均保留，本次没有修改它们。

## 当前产物与复跑命令

当前发布输入为：

| 产物 | SHA-256/用途 |
| --- | --- |
| `shield_second_program_run1/output_run2/runtime_curves.json` | `3dd64f855f556c1d550cd3faa9ffa7efd5a0e3168b8fb782ae024fa6074e6684`；当前闭合表达式 |
| 同目录 `source_program.json` | `f59c0afb8917d8983e8dc5a04be9227183d83e7049d4bc67a3909d464e6cdc80`；源 AST、指令边界与既有516样本 |
| `shield_second_material_run1/material.json` | `408e1767915a404d4b7809bd2bc3e8389231de4b13260bfe604cfc526c851f98`；原材质与几何证据 |
| `ribbon_publish_run2/publication_receipt.json` | 五份生产资源、前版备份 SHA、输入 SHA；`installed=true`、`minecraft_verified=false` |

以下命令从项目根执行，使用 fresh 输出目录；命令是复跑说明，本记录编写时没有再次执行它们。

```powershell
Set-Location 'E:\destiny2mod-template-1.21.10'
$ribbonRoot = 'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012'
$ribbonProgram = "$ribbonRoot/shield_second_program_run1"

# 原图像/SSE尾段128组：fresh证据，不覆盖run3
python -X utf8 -B "$ribbonProgram/native_5d_evidence/probe_5d.py" --out "$ribbonProgram/native_5d_evidence/reproduce_run4"

# 完整程序解码/闭合曲线与516组算术采样
python -X utf8 -B "$ribbonProgram/compile_second_program.py" --out "$ribbonProgram/reproduce_program_run3" --native-proof "$ribbonProgram/native_5d_evidence/reproduce_run4/opcode_5d_evidence.json"

# 无贴图材质、源几何、独立GPU9+8组
python -X utf8 -B tools/destiny_skill_assets/latest/export_shield_second_material_port.py --gpu --out "$ribbonRoot/shield_second_material_reproduce_run2"

# staged发布预览；没有--install时不写生产资源
python -X utf8 -B tools/destiny_skill_assets/latest/publish_shield_ribbon_layer.py --program "$ribbonProgram/reproduce_program_run3/runtime_curves.json" --material-dir "$ribbonRoot/shield_second_material_reproduce_run2" --out "$ribbonRoot/ribbon_publish_reproduce_stage3"
```

本次 `output_run2` 采用的文字更正复跑方式如下：只有确认 AST/表达式未变时才复用旧样本；目录必须另起，不覆盖当前输出。

```powershell
python -X utf8 -B "$ribbonProgram/compile_second_program.py" --out "$ribbonProgram/reproduce_metadata_run3" --native-proof "$ribbonProgram/native_5d_evidence/run3/opcode_5d_evidence.json" --reuse-render-samples "$ribbonProgram/output/source_program.json"
```

实际生产发布的等价命令如下。它会备份既有目标文件，必须使用新的输出目录；当前已安装回执仍为 `ribbon_publish_run2`，不是下面尚未执行的新目录。

```powershell
python -X utf8 -B tools/destiny_skill_assets/latest/publish_shield_ribbon_layer.py --program "$ribbonProgram/output_run2/runtime_curves.json" --material-dir "$ribbonRoot/shield_second_material_run1" --out "$ribbonRoot/ribbon_publish_reproduce_install3" --install
```

## 本批统一实际客户端记录

本次统一实跑使用 `ribbon_client_stage_run1/freeze_run1.json` 冻结1337份文件，SHA-256 为 `fb0ede1bcbe1d5263846d34b29cc7793de6532b5d20eb27c22cf94eb64beec39`。实际回执为 `build/native-shield-ribbon-client/shield-ribbon-1791818043671/receipt.json`，SHA-256 为 `d2b84a3cb8e4e0e2bc72fb8c9252be551634c314efb85b168f5fff052f145ef0`；`ribbon_client_stage_run1/review_run1.json` 的运行接线状态为 `passed`，没有 gaps 或 observer errors。

| 实际用例 | 第一层源 quad | 第二层 ribbon draw / segment | grown 截图时实际历史 |
| --- | --- | --- | --- |
| 生产真实 C2S 圣盾施法，request 1 / release packet 1 | 19 | 19 / 110 | elapsed tick12，8点/7段 |
| 明示的受控服务器弹体夹具 | 15 | 14 / 68 | elapsed tick12，9点/8段 |

两项删除后各观察14 tick，无新的 quad/ribbon/segment 提交，`active_projectiles=0`、`history_points=0`；实际断开世界后计数与历史清零。旧 authored 与 global native emitter 两门实际仍为 false，legacy 替代效果提交为0。夹具不表示原技能调度，侧面8米、上方1.5米的跟随相机只用于客户端观察，服务器位移没有修改，未重跑 FP 动作全集。

深度格式实测覆盖了本次修复：case0 为 `main/copied=6402/6402`；case1 在相同 `960×640` 尺寸下实际经历 `main stencil false→true`，复制目标重建为 `36013/36013`，texture binding 恢复检查为 true。这里是实际 MC 的 late-enable 和相交深度接线检查，不是由编译或源码推断的通过。

实际目录保存六张 PNG：两个用例分别为 `before/grown/after`。主任务已逐张图审：grown 能看到紫色三条带状层与头部材质，before/after 无残留；原 mesh 仍偏暗，没有原版逐帧对照。故仍保持 `visual_match_accepted=false`、`native_emitter_schedule_verified=false`、`real_multiplayer_verified=false`，不能把这次运行接线通过记为原版完整视觉还原。

完整实际证据归档在 `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/ribbon_actual_run1/`，位于 `skill_effects_20261012` 父层，未搬入 `native_vfx_port_20261012`。其 `archive_receipt.json` SHA-256 为 `0c147d4433538d41bb0e19d92da7b286f14423f281f0278e577b3816efb2df7a`，记录1337份冻结输入按 SHA 平铺为1333个独立对象并附完整原路径索引，六图、回执、日志及人工观察全部保存；原始文件未修改。归档工具为同父层 `ribbon_actual_run1_tools/archive_ribbon_client.py`。归档只证明证据字节保存，不是新的实机或包验收。

## 本批统一生产审阅包

本批 `ribbon_package_run1/process_receipt.json` 记录统一生产 `compileJava processResources verifyGunDataParity jar`、snapshot、verify 和 archive 均 exit0；生产构建没有启用 `-PgameTests`。这属于构建与包闭合检查，没有新增实机或多人结论。

`ribbon_package_run1/jar_verification.json` 状态为 `passed`：529份资源与冻结源码/构建输出一致，158个必需编译类存在，源漂移、ZIP CRC错误、重复 ZIP条目及精确 QA类混入均为0。QA排除按扫描所得的确切 outer FQN 及其内部类进行，没有按 `Smoke` 名称模糊删除；生产 `NativeGrenadeSmoke` 保留。既有524份资源未改变，14个独立 FP clip / 17 profiles 对应的29份已接受资源仍与此前 foundation 包逐字节一致。

新审阅 JAR 为 `ribbon_package_run1/destiny2mod-1.0.0-shield-ribbon-review.jar`，大小 `1,296,888,078` 字节，SHA-256 `827b8697acd3208d2c30573039f9a40a2daa0aab1044c8af8892722198538663`；归档与本次 build JAR 逐字节一致，见 `archive_receipt.json`。旧包及回执保留，没有安装到用户游戏目录。网络协议仍为27，使用该包需要客户端与服务端双方更新并重启。

## 状态与剩余边界

本层已提取、已转换、已生产接入，单集成客户端的实际绘制、深度格式重建和清理已验证；`0x5D` 数学不再是未支持项。原 slot0/1 provider、live选择/挂接、原出生分布与完整调度、命中分支、原场景雾/后处理，以及本人第一人称、第三人称和真实多人视觉仍没有被本研究证明。MC history/length/world-up等效实现已明确为适配，不将其改写为原 host 行为。

当前保留 `native_emitter_complete=false`、`native_sequence_execution=false`、`visual_acceptance=false` 和 `full_skill_acceptance=false`，原版视觉匹配仍待验收。本次源算术与生产接入不能计为完整圣盾特效、四元素体系或原版视觉验收完成；旧首批实机/审阅包记录也不自动覆盖这个新增条带。

本批实机与打包记录已按统一运行回执追加；它们不提升原版视觉匹配、完整 emitter 或四元素体系验收状态。
