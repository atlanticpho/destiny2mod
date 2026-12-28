# 原五向量 lit 弹道 GPU 家族

本轮按完整原始 Pixel/Vertex SHA 增加通用 mode10，不按武器 ID 分派。原始来源是 `E:/A1/weapons/workbench/531591352/runs/794de7ba8596/source/projectile_effects` 的 particle `80A6CA1D`、material `80A6CA1C`、program `80A6CA0E`。

|原始资源|SHA256|
|---|---|
|Pixel DXBC|`84ed5865f92a7ea041742ab63989cacab03e4bd4fa3addbf282aeaa381dd8164`|
|Vertex DXBC|`0144c36769d82726e04fa5440886e204b0d1a2b892f5234b1cb34421c66d9291`|
|粒子程序|`117546b435831620699326c7b6377c516a0c5e5e08a4a841c02850b9c03ee0e8`|

`source_projectile_lit.py` 同时校验原 TFX 全字节码、blend、采样器、几何及坐标系。纹理使用源文件的完整 authored mip 链、原 sRGB 标志、wrap、linear trilinear 和 `-.5` LOD bias。新家族只在这些条件满足时进入现有 `source_projectile_effects.py` typed dispatch。

原 VS 的五个 float4 记录中，record3 是两对遮罩 gain/bias；record4.yzw 分别给 PS 的宽度、mask gain、intensity。UV.x 为原世界距离乘 `.0599999987`。原 PS 用 PS101.x `.05` 扭曲 UV，遮罩直接采样，距离淡入为 `saturate((distance-.800000012)*.25)` 的平方。这里没有 kinetic 的额外 `2.2` 次幂或 `.5` 距离系数，也没有 source angular fade。

颜色是源 PS97/98 按 `Generic7.x -> PS16.x` 混合，再执行原阈值/线性转换和 intensity。没有替换成元素色。三个材质 UV 变换仍由原 stage1 闭合表达式逐帧求值。新家族的离线 VM 在每个算式保持 float32 边界，包括 `host_scalar[1] * .1` 后取 fract 和 cubic 的原分组；没有修改其他家族的 VM。

## 明确的跨引擎输入边界

当前 MC 发射器显式提供 `Generic4=[0,1,0,0]`：y 是无遮挡可见适配，z=0 是中性继承控制。`Generic4.z` 的原 provider 语义尚未恢复，不能把它命名为原生 age 或称已经还原 emitter。原 stage1 中从 Generic4.z 到 Generic7.x 的完整表达式保存在 profile 的 `source_colour_provider.stage_1_writes`；`emitter_colour` 保留供未来 producer 接入的入口。

|Generic4.z 算式测试输入|原曲线 blend|线性 RGB|归一 RGB 的蓝色占比|
|---|---:|---|---:|
|0（当前 MC adapter）|0|`.09302369, .07400833, .47097901`|.73819882|
|.5|.21774203|`.13050701, .09399144, .49140429`|.68641210|
|1|1|`.26516923, .16578254, .56478399`|.56720269|

这证明未知输入会改变色相，不能删除该原曲线。`.5/1` 仅是敏感性测试，不是已恢复的游戏输入，也没有装成当前 MC producer。

完整原 PS 的 scene 适配使用可实际送入原 shader 的中性资源：t16/17/18 的 SH 系数均为 `(0,0,0,1)`，得到各方向白色常量响应；direct light RGB 为0；曝光为1；fog 为0；atmosphere t21为0、t20为`(0,0,0,1)`；深度倒数为1000000，使正宽度片元的 soft intersection 为1。没有从原 PS 删除这些步骤来制造通过。MC 保留实际 hard world depth，但没有声称 MC 光照、雾或交界软化等同原引擎。

MC 仍提供不可变世界轨迹、相机朝向的 ribbon 几何和20 Hz births。原 VS 原生细分、native emitter scheduler/provider、最新版 CPU dispatch 及游戏内最终观感均不在这份离线验收范围。

## 最终验证

证据根目录为 `build/projectile-lit-20261008/`，汇总是 `acceptance.json`。

- `native-vm.json`：用固定 SHA `05e100...e26c` 的 SK2999 原始 float4 VM 执行原 source 的 spline4/cubic/lerp_const 算式。8个seed、3个Generic4.z测试输入、64个age，共 **12,504案**，四分量 float32 位全部相等。验证的是原算式及实际 source 系数/输入；没有声称执行最新版 particle dispatch。
- `java-uniforms/report.json`：原文复制并编译实际生产 `NativeParticleUniforms.java`，8个seed、3个clock、3个UV变换，共 **72案**，对源 float32 VM 逐位一致，最大误差 **0**。生产 Java SHA `2b544e84325b29b91be630ae662275acdb470722a4252a62a0d9c051021cbc13`。
- `gpu-linear.json`：未修改完整原 PS DXBC 对实际完整生产 `d2_projectile_effect.fsh`，GL侧使用实际生产 Java 的动态常量及最终 profile 的颜色/控制/遮罩。**2,308案**通过，最大绝对误差 **5.5209733546e-5**。
- `gpu-hardware-srgb.json`：相同覆盖，源纹理以真实 RGBA8/sRGB 硬件格式和 authored mip 送入两端，**2,308案**通过，最大绝对误差 **5.5273063481e-5**。两轮沿用 **2e-4** 门限，未放宽。
- 每轮覆盖8个seed、3个age、3个clock（含28799.5）、4种导数、4种距离/UV、源纹理与独立 gradient；另有 Generic4.z 敏感性案。源纹理680案、gradient702案产生非零像素，时钟变化确实改变像素，包含丢弃路径而非全黑通过。
- 实际生产 fragment SHA `04d109949efd4211b038e3df067c490eaf102bdd5cf588a12980c766c95f50dc`。checker直接读取生产文件，合成 VS 只提供原 PS 插值输入，不代替原 PS。
- 最终 staging profile：`staging/first_person/native/weapon_531591352_projectile_effects.json`，三层为 `80A6C816(mode6)`、`80A6CA44(mode9)`、`80A6CA1D(mode10)`，`omitted=[]`。其 mode10 控制数据与 GPU 输入逐字段一致，仅源节点元数据不同。

本子任务没有安装 profile、运行 Gradle/MC 或替换 JAR。主任务会重新生成全部命中该 pair 的武器 profile，统一编译、安装并做客户端验收。早期仅 PS 验证使用过通用 float64 VM 的临时候选；交付必须使用本目录最终 float32 staging/receipt。
