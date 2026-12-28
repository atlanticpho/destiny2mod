# 烈日手雷完整原几何与主体资源追踪（source-only）

## 2026-10-14 当前入口与装配状态

当前唯一全技能源入口为 `solar_grenade_full_source_closure_run1/runtime_source_manifest_run4/manifest.json`。原递归图 `recursive_owned_work_run20` 含 17 个 sequence、14 个 wrapper、104 个唯一粒子、13 个唯一灯定义、9 个屏幕定义、16 个音效定义、6 个模型与原骨架；依赖队列 `recursive_dependency_queue_run18` 的直接源文件和 typed 提取缺失均为 0。这只说明当前已沿实际拥有关系展开的资源已锁源，不能代替完整 runtime 或穷尽证明。

已生成 103 个唯一 CPU 程序的八阶段 AST/源码、51 个粒子 Compute 与 12 个灯 Compute、129 个 raster 材质的 258 个 VS/PS 阶段，共 192 个材质、321 个 Shader 阶段。43 份参数 AST、57 份原完整压缩纹理 payload、14 对外置 vector4 原数据、全部原模型缓冲/LOD/stage、111 份 WEM 与完整声道 PCM 均有原路径与 SHA。四个 WwiseSilence 源发生器保持发生器身份，没有伪造 WEM。

未注册的 `NativeSolarParticleCpu`、`NativeSolarOwnedParticleRuntime`、`NativeSolarParticleGpuOrder` 与 `NativeSolarOwnedMaterialBindings` 开始装配真实 CPU、GPU 和材质链。当前静态收据 `particle_runtime_assembly_source_run1` 明确保留原 B0 记录、scope80、出生/更新派发次序、原 SRV/UAV 类型与材质静态纹理覆盖顺序。CPU 旧译文中的 lerp 参数、cubic 乘法分组、guarded divide、部分字段读取 shuffle 与 fraction 已按当前原 handler 纠正，旧 run2/run3 保留，新 CPU source 为 run4；仍未执行表达式。

B11F 的旧 `b11f_source_closure_run1` 只保留原字段和 15 条曲线证据，其登记表归属曾因延迟 mov/lea 数据流错移一行。新 `b11f_source_closure_run2` 与 `E:/A2/solar_b11f_lifecycle_closure_20261014_run1/report.json` 纠正为 B11F 的 table2383100/count1 与 3564 的 table2383110/count7。旧 180E890/180E200 不属于 3564，不能据此接入生命周期。

当前重点缺口是完整原粒子 record 分配/流生成、draw-side prepare 调度、实际帧相机/场景 CB、typed SRV/UAV 与 GPU hazard 接线，以及四 MRT、灯 grid、屏幕与 type24 的真实合成/上传设备桥。所有入口仍为 `runtime_admitted=false`、`whole_skill_test_allowed=false`、`complete_skill=false`，没有编译或运行。本页下方 32 粒子、五灯、39 材质等数字是早期历史阶段，不代表当前范围或全技能完成。

本轮锁定 `2216698406 Solar Grenade`，没有启动原生函数、CPU VM、GL、MC、粒子单层效果、预览、Shader 编译或打包。以下是原资源提取、静态消费者追踪与未准入转换结果；不是完整技能还原或实机验收。

原版本为 `245048.26.10.05.2202.v500_live.main`；提取前后核对 `source_lock_extended.json` 的 exe/Tiger SHA、包长度及首 `0x130` 字节 SHA。包指纹不是完整包 SHA。静态 code image 固定为 `current-native-stage3-image.bin`，SHA `215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064`，属于部分 bootstrap snapshot，不能把其未初始化全局零当源默认值。

## 已直接提取并转换的几何

- `solar_grenade_full_source_closure_run1/known_full_particle_CPU_inventory.json` 保留当前已证实拥有的 32 个粒子声明、31 个唯一 CPU 程序、29 个粒子 raster 材质、9 个粒子 Compute 材质及每条原路径/SHA。32 声明不代表全技能穷尽。
- 五个 geometry1 粒子 `80C32145/80C3214B/80C35700/80C35703/80C35762` 的原 hash64 位于声明 `+40`。前四条经 typed `80806929` 容器 `80D8A118` 指向原模型 `80D8A117`；最后一条经 `80D8A367` 指向 `80D8A366`。原 float8 顶点流、UInt16 索引及独立模型/UV 常量行均保留；各粒子自身 raster 材质覆盖默认模型材质，不混用。
- `A77F` 的主体模型 `80C308CB` 以及 `372C1` 的主体模型 `80C3339B` 已提取。后者有原骨架 `80C3727E`，一个原骨骼 `EB2FACF`。未依据 MC 事件给这两个主体命名为 held、flight、impact 或 field。
- 新工具 `export_solar_grenade_complete_model_buffers.ps1` 遍历四个模型的全部原 part，不使用 MostDetailed 或常规导出阶段过滤：共 18 part、11 个唯一缓冲。完整源文件位于 `E:/A2/solar_grenade_complete_model_buffers_20261013_run1/complete_model_buffers.json`。
- 372C1 原单遍蒙皮流 `80C3A649` 的原 payload 确为 4 字节，原 stride=4；不是补造的空流。当前最高细节使用的 559 顶点 `POSITION.w` 均为 0、导出原权重为骨骼0/255。仍保留全部低细节缓冲和原流，不外推其他 part 的骨骼数据。

## 常规导出遗漏的真实阶段

完整原 part 表确认 A77F 还有 stage9 `LightShaftOcclusion` 材质 `80C308CA`；372C1 还有 stage3 `ShadowGenerate` 材质 `80C3339A`，以及 stage23 `ComputeSkinning` 材质 `80A5B718`。几何1原模型另有默认 `80D8A447` 材质。

五个原模型 raster 材质 `80D8A447/80C308C5/80C308CA/80C33394/80C3339A` 已完整提取 VS/PS/DXBC/常量/TFX/原 blend，均没有原 material texture 引用。这不等于其外部场景资源或 compositor 输入不存在。五个材质的 10 个原阶段及三条动态几何材质的 6 个阶段，均机械转换保留完整运算和所有输出，未编译、未执行。

`80A5B718` raw `80806DAA` 的 Vertex `+112` 与 Pixel `+688` 为 `FFFFFFFF`，Compute `+832` 为 `80C3A74A`。这是模型直接拥有的额外第10个可达 Compute 材质。原 DXBC 已提取，SHA `c91adcff14bedbf04d550e53cb37e0ea3e92f8689a44bbe4a479d562398a8372`：原线程组64/1/1，从 stride4 structured buffer 读取一条 float bit pattern，写入 typed float4 UAV 的四个通道。TFX 的真实 scope 是 `86 VbCopyCompute`：输入SRV的index0、输出UAV的index1、目标偏移scalar index4、数量scalar index5。该 scope 的原生产者与调度仍未闭合，不能采用0/1或固定数量。

旧仅支持 Pixel/Vertex 的提取失败目录 `E:/A2/solar_grenade_all_model_materials_20261013_run1` 原字节保留；分离后的成功新提取为 `...all_model_materials_20261013_run2`、`...all_model_material_raw_20261013_run1` 和 `...entity_compute_20261013_run1`。失败没有计为转换成功。

## 三条真实 t2 历史几何

| 粒子 | CPU | 原材质 | geometry | bank1步长 | center.xyz | next.xyz | distance | angles.xy |
|---|---|---|---:|---:|---|---|---|---|
|80C356FB|80C356F8|80A5BA95|2|6 vec4 /96B|row1|row2|row0.w|未声明此输入|
|80C35709|80C35705|80C35707|4|9 vec4 /144B|row3|row4|row2.w|row5.xy|
|80C3571B|80C35711|80C3571A|4|8 vec4 /128B|row2|row3|row1.w|row5.xy|

原 VS 都声明 `Buffer<float4> t2`，按 vertexID 邻接读取真实段记录。TFX 行37/38分别由 `Particle76/75` 输入驱动，段数分别由 `Particle74` 写入 cb0 的112/110/115行；资源 operand `0x57/66` 消费 Particle0。绑定协议、字段生产者、绘制 ABI 以及 CPU arena 到原 GPU ring SRV 的实际字节传输现已静态闭合；这不是执行或画面验证。

当前 TFX VM 是 `524B50`，原 dispatch 表 `5277DC` 的0x57→`52718D`，不是沿用86657地址。该 handler 将target拆为stage=target>>5、slot=target&31，原SRV经 `18D4E20` 绑定；66→stage2/slot2→`18D5140`→D3D context vtable+C8，正是 VS t2。160→stage5/slot0→vtable+218，即 CS t0。原 op4A和4D从 `context[scope*8+4008]` 取scalar或SRV指针，与 `527990` 的原scope写入表一致。

当前 raster `38E8C0` 将真实draw count写Particle74(+128)、原descriptor stride byte写Particle75(+12C)、所选原byteOffset有符号/16写Particle76(+130)，`2F9BC0` 返回resource+28原SRV后写Particle0。`773A60` 的per-emitter路径从原+A8读count、+B8读byteOffset；+B8由`3867B0@386CE4`从原render handle offset写入。原buffer view创建链及immutable format表确认 format2=`R32G32B32A32_FLOAT`，128bits/16B。

原 `1912470` 的geometry2调用 `38E890`；geometry4直接读取原CPU program+150并循环。35705与35711的原值都为6：每片写Particle69=i/6与Particle70=(i+1)/6，再进行原材质TFX与draw。`493240` 接受triangle-strip primitiveCount=2N-2，转换后经 `18D3B00` 实际Draw vertexCount=2N、first0；N<=1不draw。primitiveCount与vertexCount不能混淆。上述静态证明在 `raster_t2_closed_binding_run2/report.json`，没有执行这些函数。

静态原消费者 `76F220` 根据 program `+14C <<4` 读原 render stride、按 emitter `0xD0` 记录读取 `+9C` render handle 与 `+A4` count。原 owner `+2A4` bit18 控制 history postpass：下一记录 descriptor6.xyz 复制到当前 descriptor28.xyz，最后一记录按 `current+(current-previous)` 外推；另受原距离分支控制，将 descriptor29 写为前记录原值加原段长。原16KiB chunk overlap与运算顺序保留，不能默认无条件执行。

root 已定位出生 writer `778720@778B0C..778C11`，通过 descriptor37 / program+D2 写 row5.xy。其方向运算来自实际出生 quaternion，按原顺序为 `2*(x*z+y*w),2*(y*z-x*w),2*((w*w-.5)+z*z)`；`22EFF0` 使用 PE 原 import `atan2f` 编码 yaw/pitch，原 VS 的 cos/sin 反向解码与之对应。`.5` 来自原初始化 leaf `39820` 将 immutable `21D61F0` 复制到 `302F9C0`，不能使用 partial snapshot 里的零。原 SSE rsqrt/Newton 与 atan2f 后端精度尚未执行验证，转换接口要求明确提供原后端，没有 Java 数学默认替代。

## 新转换代码及准入

`stage_solar_grenade_complete_geometry_port.py` 最新生成的独立资源位于 `solar_grenade_full_source_closure_run1/port_resources_run2/assets/destiny2mod/native_skills/vfx/solar_grenade_full_source/`。run1原字节保留，run2加入当前TFX/SRV和原6slice绘制证明。其 `gate.json` 记录4模型/18parts/11buffers/5geometry1/3t2/16raster译文/1主体Compute译文；`complete_skill_source_closed=false`、`whole_skill_test_allowed=false`、`runtime_admitted=false`。没有安装到生产资源目录。

新独立 Java 文件 `NativeSolarGrenadeSourceGeometry.java` 实现几何1原缓冲保持、实体 R16_SNORM 属性解码、原 bank1 raw bits 打包、16KiB history adjacency、出生方向编码接口、原t2字段转换与6slice draw列表。没有事件选择、自动注册、渲染器或 GL 调用；完整技能和运行准入为 false。现有生产 renderer、QAfreeze 和旧技能资源未改。没有运行 Java 方法或任何单层效果。

## 继续追踪，尚不能测试

完整技能资源归属/阶段穷尽、实体原 attachment、所有原 TFX 外部输入、原 compositor attachments/resolve，以及新增 ComputeSkinning scope86 生产者仍需逐一闭合。新增非粒子 Work、终止反馈入口和音频也必须纳入，不能用 32 粒子声明替代完整技能覆盖。

`frame_upload_closed_run2/report.json` 现确认 `771800→213950→390E80` 使用同一 `graphics view+40628` frame record；`3917D0` 以注册 handle `297CEA4` 派发 `38D5D0`。work queue `E6EFC0→5B8080→E6F360→E6F890` 保留 callback/context 后调用原消费者。该消费者把当前 arena index `29875C0` 写 record+20，把 `2987560[index*32]+0` 当前 used bytes 写 record+24。`29875C4/C8` 是 previous index/remaining bytes，不能误用为当前上传来源。

`2139E0→393690` 读取上述 record，经 `AF6240(index)` 取原 arena data pointer，Map WRITE_DISCARD 后精确复制 `[0,actualUsedBytes)`，再 Unmap；原两槽 GPU ring 的 typed SRV 延续到 Particle0 与 VS t2。partial snapshot 的全局值没有作为实际帧数据使用。run1 的 leaf 无 unwind 导致的静态提取失败保留，run2 才是闭合收据。

## 完整 raster、五灯及附加原资源

`full_raster_port_run3/receipt.json` 保留 39 材质、78 个完整 VS/PS 阶段、26 个唯一原纹理：29 粒子 raster、5 主体/默认 raster、5 原灯 raster。三粒子材质 `3213D/32150/35747` 的四目标输出、两个模型材质的三目标输出、五灯的双目标输出均保留，没有沿用只保留 target0、改 clip.w、删除环境分支或禁用 fog 的旧 adapter。25 原 2D 纹理全部原 mip 与 `D8A31F` 64³ BC4_UNORM 体纹理全部 7 个原压缩 mip 均保留。新 TFX 原运算次序纠正后，必须保留旧 run 并另行静态重生成，不能把旧译文直接准入。

五个原 Work33 灯为 `36AE2/36B1E/A5A75A/372A9/372BC`，每个直接拥有原 raster、Compute 和两份 6DA1 参数。`light_compute_port_run2` 保留五 Compute 材质、三个唯一 CS，完整 8×8×1 线程与三个 uint3D UAV 的原 atomic_iadd。`light_inputs_port_run1` 又保留十份 6DA1 的原 AST：源+E8 写 output5/7/2，源+EC 写 output0；其输入为 DeferredLight4 scalar68/70、Frame0/7，A77F 灯还读原对象通道 `FF04497C/72AC5D68`，没有补默认值。

当前原派发为 render kind17 的 `F6C390 callback+70→20EFB0→20D460`；native pass/category5 经 `18F0AA0→1B0420→190000A0` 选择灯定义+E0 Compute 材质并调用 `18D5290`。初始化 `4F740→F6DCD0` 的真正 callback 表已从原 lea/mov 指令解析，没有使用 partial snapshot 中全零表。scope67 三 UAV 来自真实 scene graph resource object+58，SRV 来自 object+50；其 row14 初始零由原 `19009C9` 写入，另一原分支由 `110C290` 写真实 bounds/tile offset。仍需原完整 float math、实际维度/格式及 MC 三 UAV resolve 桥，不能据此开始单灯测试。

终止9另有独立 `A752` 入口；`a752_source_port_run3` 保留 A752、C3A810/713/44C 与六个反馈资源共十份原文件、两个 36B 反馈 row 和十五个由当前 schema 字段确认的 curve buffer。`C3A44C/808031DE` 的 row+4/+8/+C/+14 分别进 `A03060/9FFD00/580080/E89C10`，不能命名为第33个粒子。31D8 builtin 布局、反馈 curve opcode namespace 和 A752 实际调用链继续开放，未套用 material/particle VM。

`audio_source_port_run1` 保留 A77F sound `D4B159` 的原 bank `D4B158`、四个原媒体及完整父混音 XML。入口 `A4367BC2` 是 Play+Seek，同伴 `04C1553A` 是 Stop，均指向连续 Shuffle 容器 `1E56B3ED`。四媒体等权、avoidRepeat=2，原随机相对 seek 和 DSP/RTPC/State 均保留；没有改为四声同时或普通 one-shot，没有试听。

原 91CF Work 的实际消费者是径向屏幕处理，相关 `solar_grenade_screen_effect_closure_run3` 由根代理维护；不能依据直接声明的 LUT texture 把实际路径称为 LUT 色彩映射。根代理另已固定全部原 blend/depth/raster source 表 `solar_render_states_closure_run1`。本代理继续四附件映射/resolve，全部资源和实现仍保持未注册、未编译、未执行。
