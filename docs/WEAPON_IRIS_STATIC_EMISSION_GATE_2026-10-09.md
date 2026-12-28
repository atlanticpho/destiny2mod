# Iris 静态发光重复提交修复（2026-10-09）

本修复针对已确认的渲染合同冲突：原静态 E 已由生成的 LabPBR S.alpha 进入枪身材质，Iris 路径仍会再次提交同源 EYES 网格。修复将静态与动态发光集成判定分开，并只在真实、现有的 PBR consumer 就绪后停止这次重复提交。它不等于用户所述纪念枪托重影已最终复现或关闭，也不等于完整原动态 E 已恢复。

## 当前来源与问题

- `NativeDyeSynth.shade` 由原 glow 经 `gbuffer` 和 `emissionScalar` 生成 E 贴图；同时把其最大 radiance 编码为 LabPBR S.alpha：有 E 时为 1..254/255，无 E 时为 255/255 哨兵。静态 E 与 S.alpha 来自同一份发光数据，但 LabPBR 的量化、有限范围与原 HDR 并非逐值等价。
- 原动态 dye E 权重路径会清除对应 E 贴图，并将 S.alpha 设为 255；此时 S 并未消费该动态 E，不能随静态层一起跳过。
- 当前柏尔古希亚之夜 `3650581589.json` 的时间输出为 `DetailDiffuseTransform`、`PrimaryMaterialParams`、`PrimaryWornAlbedoTint`，没有时间变化的 `EmissiveTintColorAndIntensityBias` 输出。这不能推导所有其他着色器也没有动态 E。
- 当前 Iris `getRendertypeEntityCutoutShader` 在 hand scope 选择 hand program；`getRendertypeEyesShader` 没有相同 hand 分支，会选择 `ENTITIES_EYES` / `gbuffers_spidereyes`。当前 Photon 1.3a、MC 1.21.1 下两者都落 `gbuffers_all_solid`，使用相同 MV/P 与 TAA jitter，写 packed colortex1/2；`blend.gbuffers_spidereyes=off`，所以重复 EYES 是再次覆盖 G-buffer，不能简单描述为一次正常加法。
- Iris 在 solid hand 前保存 depthtex2、在 solid hand 后保存 depthtex1。EYES 的 COLOR_WRITE 不写新 depth，在 base 已覆盖的像素共享其 hand temporal 分类。未证实存在独立 EYES 投影或整层 hand-depth 错位。只在 EYES 覆盖 base 未写 depth 的像素时，可能借世界 depth 进入另一分类；当前尚未实机归因。
- 独立 `d2_dye_emission` 为自定义 ShaderInstance。当前 `allowUnknownShaders=false` 且 Iris 正在 override 时，它会被 Iris 禁止色深写入。此已存在的动态 E 兼容缺口不在本次静态修复中冒称解决。

Iris 核查对象：`E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/iris-neoforge-1.8.14-beta.1+mc1.21.1.jar`，SHA256 `60d5f8bf52f25e9986440f4a4270a6bd986d9cff994510e1108ac1547063b314`。Photon 的 LabPBR consumer 为 `include/surface/material.glsl:64–66`：`albedo * specular_map.a * float(specular_map.a != 1.0)`。

## 生产变更与门控

仅修改以下三文件，保留原 geometry、骨骼、pose、透明层、动画、动态时钟和用户 shaderpack：

1. `IrisDynamicPbrBridge.hasExistingCompanions(AbstractTexture)` 只读取 `PBRTextureManager.getHolder(colorID)`，不调用 `getOrLoadHolder`。holder 的 N/S 必须是本 `ColorTexture` 的 exact borrowed views，且指向该 owner 的实际 N/S 对象；三个现存 ID 均须有效且 `glIsTexture` 为真。默认 holder、normal-only holder、其他 color 的 holder、已关闭 color、已释放的 companion 一律返回 false。
2. 该查询读取当前 MC 1.21.1 `AbstractTexture.id` 字段，而非调用会在 release 后生成新 ID 的 `getId()`。反射不可用时保守返回 false；没有资源创建、纹理绑定或 ownership 转移。
3. `NativeGearRenderer.integratesStaticEmission(RenderType, ResourceLocation)` 保留既有 native own 集成语义。新增 Iris 分支只针对有 native G-buffer 编码的 managed 动态材质：现有 holder 已就绪，且当前实际 base `GameRenderer.getRendertypeEntityCutoutShader()` 的 linked program 有活跃 `specular` sampler2D，才判定为静态发光已集成。使用 GL31 uniform index/type 查询，不以 pack 名或 shader 程序名白名单代替实际 consumer。
4. 判定按 frame、ShaderInstance identity、program ID、color、实际 texture object 和 publish/close revision 缓存。每帧清空，避免每 mesh 重复 GL 查询；未收到 frame identity 时不缓存。miss 保留原静态 EYES，下一帧可在真实 holder 就绪后重新判断。
5. `BedrockPolyMesh` 只对 opaque surface 应用新的 Iris 静态门。既有 native own 集成条件优先，不因新增 opaque 条件改变原语义。动态分支单独使用 `integratesDynamicEmission`，条件与修复前 native own 门一致；权重 E 的提交、queued 和 flush 路径不变。

这里的活跃 sampler 检查证明编译后的当前 base consumer 确有 specular 输入；exact 现有 holder 检查证明 Iris 已选中本材质的 N/S。当前查验不通过时不猜测 pack 支持情况，也不关闭任何发光层。

## 局部验证与实机边界

证据目录：`build/weapon-layer-frame-20261009/static-emission/`。

- `javac.args`：使用现有 MC 1.21.1 / NeoForge / LWJGL 编译依赖，只编译上述三个当前生产文件，`--release 21 -proc:none`。退出 0，仅已有 EventBusSubscriber 弃用警告；未运行 Gradle、MC 或安装 JAR。
- `fixture/BridgeExistingHolderCheck.java` 与 `fixture-classes/`：对实际生产 `IrisDynamicPbrBridge.java` 编译并执行的独立测试。MC/GL/Iris API 是最小状态桩，不是 GPU 测试。
- `fixture.log`：PASS 119 assertions。包含 default/normal-only/foreign owner 负例、borrowed close/release 不释放 owner、target release 后旧 ID 被复用、100 次重复失效查询不分配、publish 驱逐后不加载、close revision 与 null/unmanaged 负例。查询阶段纹理分配和 holder load 均为零。
- `receipt.json`：记录生产源 SHA、实际编译及上述状态桩边界。

复跑编译：`javac @build/weapon-layer-frame-20261009/static-emission/javac.args`。fixture 可将该目录内的 Java 与实际生产桥接类一并 javac 后运行 `BridgeExistingHolderCheck`；它不需要游戏或 GL context。

根任务仍须验证真实 Iris 程序和 exact holder 下 static gate 返回 true，SPECULAR_MAPPING 未形成活跃输入时返回 false，动态分支仍提交，并核查重进与运动图像。不能由这次局部编译、状态桩或此前 lens snapshot PASS 推导用户可见问题已经完全解决。

纪念 `80CFE620` 的原 ADS fixed E 在 dye manifest 中仍采用有来源的 factory neutral snapshot，live view 程序另存于 view v2；当前 Iris 的这项动态恢复边界没有随本修复自动闭合。

## 统一构建后的实际 Photon 回归

`check build verifyGunDataParity` 通过。实际 Photon 六实例、12 个重进前后用例通过，其中 12 例具有静态 E：全部由实际 `BedrockPolyMesh` 枪身绘制调用门控并返回已集成，测试 helper 没有直接调用 consumer gate。总计观察 24454 次实际枪身门控，正例 1320 次。每例的颜色、UUID、槽位和代际均对应实际当前枪；已有 N/S holder 指向真实且 live 的 companion。整轮 GL error 为 0，退出/重进未打开外观页，测试配置逐字节恢复。

回执：`build/fallen-client-smoke/skin-relogin-runtime/iris/acceptance.json`；日志：`build/weapon-repair-20261009/skin-rejoin-iris-static-emission.log`。无静态 E 的用例明确记为不适用，不能当作 gate 正例。此前尚无此实际 observer 的 PASS 保留为 `build/weapon-repair-20261009/skin-rejoin-iris-before-static-emission-fix.json`。

这证明修复进入当前 Photon 的真实枪身绘制路径，不证明所有 shaderpack 的 specular alpha 语义一致，也不等同于用户可见透明层错动或原动态 E 已完整解决。SHADER-02、MATERIAL-07 保持开放。已安装 JAR SHA256 `c2e8af71bd034fdc068c5a5e0ab890c41ee6bde5220a0aa83db9f9cdd98a9166`。

## 剩余动态材质的具体分支

柏尔古希亚之夜当前的时间输出触发 `NativeDyeFields.requiresMaterial`，生成的是完整 `dynamicMaterial`，不是独立 `emissionWeights`；对应 `dynamicEmission` 为 null。因此不能把该预设当前的问题直接归因于 `d2_dye_emission` 被禁写。禁写缺口适用于实际走独立动态 E 的其他分支。

纪念 `80CFE620` 的原 ADS 动态另有 `.view.v2` 程序；当前 `NativeGearRenderer.select` 在 Iris 启用时提前返回 fallback，尚未执行 `NativeGearViewColor.InputSnapshot.capture` 或 `configure`。当前材质快照的静态发光被正确消费，不代表原武器视角输入已恢复。这与着色器染色时间输出是两条不同的生产路径。

无 Iris 换皮也不能反向宣称此原 view 动态已贯通：当前 view loader 仅接受 `.png` 并同名查找 view metadata，生成的 `d2skin` color 没有该后缀，也未解析回 `MaterialSet.request.base`。后续 producer 必须显式从原 base 解析 metadata，并以实际 stack 输入快照作为 draw key。纪念该程序的真实 provider 是 ADS `79FD498A`，表达式不读取弹量；不能用通用 adapter 中存在 rounds 字段推导这层受弹量驱动。

只读调查得到的后续实现方向是：在私有 RenderTarget/FBO 内生成原动态材质的 color/N/S，更新已有 ColorTexture 的 companion 内容，再由 Iris 原 hand/entity PBR consumer 消费。现有 Iris RenderTarget state tracking 在非 main 目标关闭 shader override，具备生产入口；但当前尚未实现，必须核查 framebuffer、viewport、色深 mask、绑定缓存和同帧输入的恢复。不能用每帧 CPU 重算 2K 贴图作为热路径，也不能直接换成 Photon EYES 冒称等价：当前 EYES 会重写 packed MRT，并有 full-emissive/HARDCODED_EMISSION 语义。
