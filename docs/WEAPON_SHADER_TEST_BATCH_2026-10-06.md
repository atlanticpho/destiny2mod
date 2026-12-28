# 2026-10-06 武器导入与着色器测试批次

本批已导入 11 件武器的资源、注册和相应运行配置，并加入两款原版染料 preset。**资源闭合、公式对照、可运行测试和原版观感一致是四项不同验收；本文件不将前三项等同于最后一项。** 最新 8 枪运行回归、4 次染料选择、3 剑运行回归及三枪检视/展示框检查已通过；相机和原场景观感仍有下述未完成项。

## 数据版本与范围

- 源策略：`DESTINY2_LATEST`，从当前安装目录重新提取；Steam 本地安装 build `24238629`，EXE `244257.26.07.15.2000.v500_live.main`，2357 个 package。Steam 本地 public 缓存与安装一致；网络 UpToDateCheck 返回无法获取 app info，**未独立证明网络最新 Steam build**。
- 本轮在线 Bungie Manifest：`244213.26.06.29.2000-1-bnet.65864`；刷新时间和原响应见 [版本收据](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/catalog/source_version_receipt.json)、[API 刷新收据](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/catalog/refresh_receipt.json)。完整物品/槽位选择见 [chosen_items.json](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/catalog/chosen_items.json)。
- 8 把枪的独立源目录：`E:/A1/weapons/workbench/<hash>/runs/latest_20261006_<hash>/source`；3 把剑：`E:/A1/weapons/workbench/<hash>/runs/latest_import_20261006/source`。每份资源报告保留源 tag、SHA 和依赖路径。
- Succession 选择深石组 `2990047042`，未选择另一重发条目 `2731922624`；这属于当前物品版本选择，不是使用旧版 package。

| hash | 武器 | 本批类型 | 已解析普通染料 chart 数 |
| --- | --- | --- | ---: |
| 1594120904 | No Time to Explain／无时辩解 | 脉冲步枪 | 2 |
| 370712896 | Salvation's Grip／救赎之握 | 充能榴弹 | 4 |
| 3487253372 | The Lament／挽歌 | 刀剑 | 2 |
| 2399110176 | Eyes of Tomorrow／明日之眼 | 六弹火箭 | 0 |
| 4248569242 | Heritage／遗产 | 独头霰弹 | 3 |
| 2990047042 | Succession／继承 | 狙击步枪 | 6 |
| 3281285075 | Posterity／后代 | 手炮 | 2 |
| 1392919471 | Trustee／受托 | 斥候步枪 | 6 |
| 4230965989 | Commemoration／纪念 | 重型机枪 | 5 |
| 3366545721 | Bequest／遗赠 | 刀剑 | 1 |
| 1270948323 | Nasreddin／纳斯尔丁 | 剩余绿色刀剑 | 2 |

chart 数是已证明的染料消费者覆盖，**不是武器完整材质数，也不是全武器可任意换色的承诺**。未证明的程序保留原厂四通道；明日之眼普通染料 chart 为 0，其特殊材质由原程序路径保留。三剑与 8 枪均使用 2K 主 atlas。

## 已实现的染料与界面

`NativeDyeSynth` 从中性 albedo、GSTACK、normal、六槽染料分区、原始 UV1 与已证明配方合成；不在已经染色的成品 diffuse 上再次叠色。新编码输出真实原 GBuffer `o0` 颜色、normal、specular、兼容 emission、动态 weights／raw color，以及保存材质索引、连续金属度和 `o2.y` 发光参数的 `_i`。默认和 locked dyes 按原资源处理；未列入已证明 chart 的区域保留原厂。

- [隐秘传承 2357830697](E:/destiny2mod-template-1.21.10/src/main/resources/assets/destiny2_shared/shaders/2357830697.json)、[闪烁轨迹 1781477733](E:/destiny2mod-template-1.21.10/src/main/resources/assets/destiny2_shared/shaders/1781477733.json) 均保留原 Weapon1/2/3 字段、原贴图与原 API 名称/说明/品质。
- 原版 Bungie 96×96 图标已安装；`icon_source` 保留原 URL、原 JPEG SHA 及转换后 PNG 信息，没有重画图标。纹理按内容 SHA 共享。见 [preset 安装收据](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/shader-presets/install_receipt.json)。
- 闪烁轨迹 Weapon1/3 的原 TFX 以 Frame time 写主/副 emissive tint；运行时按帧求值，未烘成静态色。Weapon2 不虚构动态。测试取 `t=.25/.5/.75`，不能用恰好同周期的 `0/1/2` 秒证明没有动态。
- `ClientSkinManager` 使用完整 namespace、武器几何、shader、源 hash、编译版本组成共享缓存键；实际选择属于当前 ItemStack。color／n／s／r／m／emission 独立绑定；资源重载清理缓存，失败不逐帧重试日志；不使用全局“最后一把枪”材质。
- 武器改装页已加入着色器入口和大武器预览：左侧当前槽、悬停展开图标网格、右键预览/结束预览、按住左键应用、恢复原厂、F 本地收藏及排序、Esc 先结束预览再返回。600ms 长按是明确的 MC 交互适配，不是从原游戏解出的常数。预览使用副本，应用包校验当前主手实例身份。
- 使用武器检视 Appearance 的交互参考，未宣称像素级复刻最新 Destiny UI；未套用护甲整页 Appearance 布局。隐秘传承与深石武器自身 factory 染料不是同一 preset；“恢复原厂”不会强制选择隐秘传承。

实现入口：[NativeDyeSynth.java](E:/destiny2mod-template-1.21.10/src/main/java/com/atlanticpho/destiny2mod/client/shader/NativeDyeSynth.java)、[SkinApplier.java](E:/destiny2mod-template-1.21.10/src/main/java/com/atlanticpho/destiny2mod/client/skin/SkinApplier.java)、[GunShaderScreen.java](E:/destiny2mod-template-1.21.10/src/main/java/com/atlanticpho/destiny2mod/client/gui/GunShaderScreen.java)。

## 材质、虹彩与发光

**普通材质的新 PBR 路径已接线，光照仍来自 MC。** 原 `debug_specular_smoothness 80C0D05F` 实际执行确认 `s=length(o1.rgb*2−1)*4−3` 是光滑度：`_s.R=s`，`_r=1−s`，GGX 消费后者。有源 manifest 证明的 LabPBR normal 使用 RG 重建 Z，B 作为 AO；未标记的旧 RGB normal 保留原解释。不能将此前标为 rough 的原半径参数直接当粗糙度。见 [原 smoothness 消费证据](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/catalog/original-smoothness-consumer.json)。

**原颜色与发光现在连到原 GBuffer 消费者。** 源 `80C0D035` 使用 `o0.rgb` 作为受光颜色，并以同一颜色乘解码后的 `o2.y` 强度得到发光；raw base 与 raw emission 简单相加不等价。生成器、`NativeDyeSynth` 和特殊 opaque 路径已改为原编码/消费；`_i.R/G/B/A` 分别保存材质代码、连续金属度、原 `o2.y`、编码有效标志。运行时同时要求 manifest 的 `output_encoding="native_gbuffer_o0_o2_v1"` 和像素有效标志，不能仅凭存在 `_i` 就解释旧 `_i.B=0`。旧/未转换区域保留兼容 emission 路径；整批普通资源刷新和最终安装状态见末尾主任务记录。

- 原生 `IridescenceLookup` 由命名 render-global 引用自动提取：本版本纹理 `80C0CF5B`，64×128，`RGBA16F`，运行时保留原半浮点 bytes，不经 sRGB PNG 或 RGBA8 截断。源 deferred/debug 消费者为 `80C0D035/80C0D058`，按视线/法线夹角和原材质索引寻址；不是任意彩虹公式。通用 `source_render_globals.py` 依据安装 package 指纹寻链，未写死此次 tag 作为工具入口。
- 原 LUT、连续金属度和角度响应已接 `NativeIridescenceTexture`／`d2_gear_surface`。MC 光照、环境反射、曝光、HDR 显示和原游戏场景光照不是本次公式等价验证范围；原 GBuffer 目标的实际储存格式仍未证明。
- 新版普通材质在同一 `d2_gear_surface` pass 内完成受光和原发光消费。闪烁轨迹的六槽权重、raw color 与原 TFX 时间色先重建当帧 `o0/o2`，再照常受光/发光；不再在旧颜色上另加动态 E。主路径关闭重复的静态/动态 E pass，categorical weight texture 仍用 nearest。兼容/Iris 分支保留独立 emission 适配，不将其等同于原场景光照或已验证光影支持。
- 8 枪 25 个特殊层已补原 mip 链；源 `GetRawBytes(true)` 为 mip-major，mip0 与原导出 PNG 像素一致。`NativeLensComposite` 在 RGBA16F 中将 MC gamma 场景转线性、执行原 premultiplied 混合，再编码显示；中间保留 HDR，并复制深度。后续透明层的遮蔽不再依赖错误的 gamma 混合。
- 纳斯尔丁/挽歌的 variant15 forward 材质也接源染料，共 3 个 forward dye profile；遗赠 variant16 滚动层保留自己的原程序。挽歌普通 opaque GSTACK 没有达到源染色阈值的区域，两 preset 的该部分色差为零是源分区限制。
- 明日之眼/救赎之握已接原 firing acceleration 的已解输入；明日之眼 `1067404C/7B8F8685` 和救赎 `7AA347DD` 仍使用明确的中性值。明日之眼外层 `CF0637C7`／targeting-state scalar enum 尚未解码，状态为 `blocked_source_gate`；射击输入存在不等于该动态层已正常激活。
- 5 个特殊 opaque 原程序为 `80CFE61B/80CFB2D2/80CFB975/80CFB974/80D096B7`。原 `o0/o1/o2` 经过原发光消费者后进入与普通 Gear 共用的 PBR、法线、光滑度、金属度、原 LUT 路径，使用实际 MC lightmap。第三人称只补源 `GenerateGbuffer` chart，在 `AFTER_ENTITIES` 绘制并接 MC 雾；透明层保留 `AFTER_LEVEL`，第一人称光学层不扩散到第三人称。texture units 0–11 保存/恢复，opaque 的 slot10 lightmap 与其他 body 的 hand-depth 按 pass 区分。最终状态和限制见 [special-opaque-final-state.json](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/catalog/special-opaque-final-state.json)。
- **三枪的非持枪视图备用资源已实现并安装：** 救赎之握、明日之眼、纪念新增独立 2K atlas／PBR／染料 manifest。由上述原特殊程序、纹理、mip、CB 求静态 `o0/o2`，仅在没有实时 sourceOpaque 上下文时选择，用于检视 `FIXED`、掉落物 `GROUND`、展示框 `FIXED` 及 Iris 兼容分支；正常 FP/TP 保持实时路径。特殊像素 `_i.A=255`，普通区域七通道逐字节保持本轮工厂输出，几何未变。动态输入/弹数固定为导出初值、反射视角为法线方向，不宣称这些视图保留原实时动态。检视和展示框已通过 r9；实际掉落走既有记忆水晶渲染，未将其误报为枪模备用图测试。见 [v2 安装和闭包收据](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/opaque-fallback/install-receipt.json) 和 [UV 合同核对](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/opaque-fallback/uv-contract.json)。

证据：[LUT 源链](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/iridescence/source_lut_report.json)、[144 项原 DXBC／生产 GLSL 对照](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/iridescence/native-consumer-gpu-report.json)、[透明合成 GPU 测试](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/catalog/lens-composite-gpu.json)、[特殊层原 PS 对照](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/catalog/scan-native-ps.json)、[原 firing acceleration 描述](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/catalog/object-acceleration-source.json)。

## 已有验证与最终待验

| 验证 | 当前证据 | 能证明什么 |
| --- | --- | --- |
| 普通 PlayerGear 六槽数值 | 最新 96 项，最大误差 `5.7841e-6`；执行未修改的原 `80CF5F7B Pixel.bin`，直接对比实际 Java／Python 的 `o0/o2` | 源染料、磨损、normal/smoothness/metal、原颜色和发光编码；不是在测试端补公式，也不是场景观感 |
| 5 个特殊 opaque MRT | 18 项原 DXBC 对生产 GLSL；`o1/o2` 最大 `4.7088e-6`，`o0` 最大约 `.0049` | 原 producer 数值；救赎高度梯度/陡 Fresnel 存量化采样差异 |
| 原 deferred 发光消费者 | 36 项，最大误差 0；执行 `80C0D035` | 由原 `o0/o2.y` 重建发光；曝光固定为 1、场景光照隔离，不证明原场景还原 |
| 原半浮点 LUT 消费 | 144 项，D3D／生产 GL 最大误差 0 | 原 bytes、寻址、滤波、角度响应；不含整套光照 |
| 透明线性合成 | 256 灰阶往返逐值一致；半白为 188；HDR/深度测试通过 | 生产合成片段与 RGBA16F 行为 |
| 特殊扫描层原 PS | 9 项，最大约 `.025902`、平均小于 `8e-6` | 采样实现差异有量化记录，不能写成完全零误差 |
| 三剑实际客户端 r3 | 三 ITEM、13 原 Guardian clip、轻击/格挡/C 重击、源 socket、耗弹能量、伤害、切换恢复通过 | 基础运行链；不等于完整原特性/材质视觉通过 |
| 救赎服务器 GameTest | 2 项 required tests 通过，真实 partial/full release、耗弹、实体与旧请求隔离 | MC 充能/冰晶适配运行，不证明原充能时间和冰晶数值 |
| 最终静止相机 r11 | 两火箭和继承均无换弹、满弹、ADS=1；清除旧测试掉落物和热键槽残留后记录 | 正确复现问题；不是问题已解决 |
| 特殊 opaque 客户端 r7（最终颜色修正前） | 已有 4 枪运行记录，救赎原 firing 参数产生 2146 个变化像素 | 运行输入与可见响应；不能替代之后 `o0/o2` 消费修正的回归 |
| 三枪静态备用资源 | 3 包闭包通过；23 项 direct-package 测试通过；5 层 UV 误差小于 `8e-16`；全部备用 PNG ≤2K | 原资源闭合、坐标和通道合同，不是三视图实机已通过 |
| 最终染料 UI r8 | 受托/遗产 × 两 preset，4 项通过 | 实际鼠标预览、短按取消、按住应用、Esc、服务器保存、独立副本与恢复原厂 |
| 最终全 8 枪 r8 | 8 项运行检查通过；救赎同姿态射击参数造成 263 个像素变化 | 包含最新 o0/o2、LUT、PBR 与线性合成；明日之眼门控仍未验证 |
| 最终三枪备用视图 r9 | 检视 43–47 次、展示框 49–50 次实际 fallback 选择；截图完成 | 掉落武器按已有规则显示原记忆水晶，未绕过该规则强行显示枪模；Iris 未验 |

数值报告：[普通染料](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/dye-numeric/report.json)、[特殊 MRT](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/catalog/special-opaque-mrt.json)、[36 项发光消费者](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/catalog/deferred-emission-consumer.json)。基础运行报告：[三剑](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/sword-install/acceptance_report.json)、[救赎](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/charge_grenade_runtime_status.json)、[颜色修正前 r7](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/opaque-four-r7-acceptance.json)。不得沿用早期染料测试累计像素数来声称每把枪均可见动态发光。

**遗产的可见动态发光例外：** 闪烁轨迹权重共 110 个像素，14 个落在真实小面、96 个是 gutter；小面原尺寸约 1.3mm，原 HIP 参考相机下 14/14 发光采样点被主枪身遮挡。可见主枪身原式为固定青色 emission。该枪不能以“动态像素必须非零”为通过条件；当前集成路径验证受托的真实时间输入与截图；未沿用旧独立发光 pass 的像素计数。此结论仅覆盖已检查的原参考视角，不声称所有动画视角都不可见。见 [独立射线/UV 审计](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/heritage-dye-visibility.json)。

## 确认未完成的边界

1. **两把火箭相机尚未修复：** 全部已导入火箭为 `2037589099` 与 `2399110176`。它们源 hand FOV 为 0；旧版已证明该值触发全局继承。现已通过最新命名 `client_startup_globals 80C0C046` 的类型化键 `FNV(camera_globals)=CF483E25`，提取实际目标 `80C0C041 / schema 80805E15`，不再是“最新全局资源未找到”。通用导出已按 package 指纹缓存原始字节，并在 camera 报告保留完整绑定及 SHA；首次实际提取、缓存复用和 8 项相机测试均通过。**该原生结构的成员语义及最新版 hip/ADS 消费者仍未解码**，不能把其中 `+0x20/+0x24` 的 72°/77°直接命名为腰射/瞄准值，也不能沿用旧版成员偏移。当前有效 77° 仍来自旧版 builtin fallback，存在版本不匹配风险。77° horizontal→48.210607° vertical 的换算已执行；不能再次换算或按 world zoom 猜除数。本轮只增加来源追踪，未改变 camera/pose/animation 行为，火箭过远的问题仍存在。见 [最新全局链及阻塞证据](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/camera-latest-owned/latest-camera-findings.json)。
2. **继承的机瞄观感仍未确认还原：** 原 ADS FOV 7.5° horizontal→4.222872° vertical，源眼点已 ×38、dolly=0；两绿框是源贴图轮廓，原镜片 PS 的最低 coverage 为 0.5。已修线性合成，但不以删除原层或缩框掩盖问题。r11 静止截图已复核：无换弹、满弹、ADS=1，当前仍是占满画面的双轮廓镜片；没有原版同状态对照，不能宣称机瞄问题解决。
3. **模型 38 倍与 MC `/16` 是不同单位转换：** 当前模型与眼点均已按 38 units/m 导出；不能把已有眼点再乘 38/16。详见 [相机审计](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/camera-audit/report.json)。
4. **特殊机制不冒充源全还原：** 明日之眼六弹一次扣弹已实现；跟踪范围/角度/锁定/转向是集中标注的 MC adapter，四击杀退弹阈值来自 API，未知增伤倍率未填写。救赎充能释放/冰晶/冻结可运行，但充能时间、晶体数量/寿命/伤害等仍是 MC adapter；原晶体几何/VFX 和充能音画分发未完整恢复。见 [明日之眼边界](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/eyes_tracking_mc_adapter.json) 与救赎报告。
5. **三剑音频不完整：** 仅挽歌原 `80A8AB7E` 在 `.1s` 的基础挥动/thermal 三声部分支已绑定，local/remote 使用各自原 Perspective。纳斯尔丁/遗赠所选 C13 只有 trail/粒子引用，未编造挥动声；常规挥动、撞击、格挡的 C1A 引擎音频分发，以及 equip flags32/33 生命周期仍未恢复。见 [原音频报告](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/sword-audio/compiled/source_sword_audio_report.json)。
6. **明日之眼特殊动态门控尚未完成：** 原 targeting-state scalar enum／外层 `CF0637C7` 的取值条件未解，仍是 `blocked_source_gate`，不把已有加速度输入或 firing clip 当作该特效已激活。最终 shader math、mip、材质显示的通过不能覆盖此运行输入缺口。


## 资源闭合、2K 与旧基线

只读检查程序：[audit_shader_batch_resources.py](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/audit_shader_batch_resources.py)；结果：[shader-batch-resource-audit.json](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/shader-batch-resource-audit.json)。8 枪使用现有 typed firearm graph；3 剑按独立 Guardian clip／source_sword 合约检查，不能套用枪械 `state_machine_param`。

- **最终完整材质安装后的审计：11/11 武器资源闭合，两 preset 引用闭合，缺失引用 0。** 初检发现救赎 `pattern_aux.mips` 的 11 张共享 PNG 未安装；已补实际资源，并由 `lens_texture_references` 递归遍历 aux/mip 统一修正安装与验证，相关 22 项 direct-package 和 4 项 lens-assets 回归通过。三剑使用其真实 Guardian 运行合约，不虚构枪械 alias 来绕过验证。
- 最终检查 **582 张实际引用 PNG 均不超过 2048**，11 主 atlas 均为 2048×2048；共享原 mip 逐级变小。64×128 原 LUT 单独以 RGBA16F 储存，不能按 PNG 缩图规则改色量化。清单及字节总量保留于审计 JSON。
- 本轮开始的 [baseline.json](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/baseline.json) 保存 928 个旧资源 hash；最终静态比对 **928 项无变化**。这不代表共享 Java/GLSL 行为没变化；新 PBR 路径通过源 manifest 门控，旧未标记材质保留原路径，仍须回归。
- 资源审计保存的是安装前 JAR 基线；最终安装收据见下。本轮不制作额外压缩包。

## 最终回归与交付记录

- [8 枪 r8](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/all-eight-r8-acceptance.json)：均实际产生 gameplay recoil；8 份透明材质探针有非零像素变化。这证明绘制生效，不证明原版透明度/相机观感正确。明日之眼的 `source_shot_material_gate_unresolved=true`，其第一人称火光未捕获到可见深度样本，不能据 profile 存在宣称该视角火光已通过。
- [染料 r8](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/dye-r8-acceptance.json)：4 项界面/物品状态通过；闪烁轨迹两枪各有 35/36 次实际 Gear 动态绑定，时间色最大差为 .272834/.190648。新版集成路径没有继续使用旧独立发光 pass 的像素计数；`same_pose_pixel_verification=false`。动态方程另有 96 项原 DXBC/生产 GLSL 对照，最大误差 1.11e-6。
- [视图 r9](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/material-views-r9-acceptance.json)：明日之眼、救赎之握、纪念的检视和展示框调用了完整备用 atlas。首次测试错误地要求掉落武器绘制枪模，已根据 `LootItemRendererMixin` 的记忆水晶规则修正测试；生产掉落规则未变。
- [三剑 r9 日志](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/swords-client-r9.log)：更新材质后，三实体的实际持剑姿势、轻击、重击、格挡、伤害/能量与切换恢复再次通过。
- 45 项导出/相机源链/染料/镜片资源/发光绑定单元检查通过。额外 6 项完整生产 Gear GPU 用例确认旧格式不重复发光、新格式正确消费 B、无效覆盖保留旧 E，最大误差 3.20e-7。
- [最终材质审计](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/catalog/native-gbuffer-installed-audit.json)：11 武器、99 文件 src/转换目录 SHA 一致。11/11 资源闭合，582 张引用 PNG 均≤2K，928 个旧资源哈希无变化。工厂生成后再绑定发光，修正了下次直出读取旧发光图的顺序问题；当前活动包已同步，历史导出不篡改。
- 新工厂图的 NTTE 发光通道全黑，对应旧空发光绑定已停用。其他 6 份既有绑定仅刷新源图 SHA/像素统计，行为未改。
- 这些检查不构成与 Destiny 实景的配色/反射/曝光逐像素一致证明。最新版两火箭相机继承、继承瞄准观感、明日之眼特殊门控仍按上文未完成项处理。

- `gradlew --no-daemon build` 成功，包含 `verifyGunDataParity` 和 `check`。
- 新 JAR 已安装：`E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`。
- SHA-256：`aca13d6e70b35374caf4039fc4cfbf64204e742028601443208ffef78d5100f8`；大小 931779646 字节。
- 原 JAR 保存在 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/backups/destiny2mod-before-native-material-20261006-003e91d4a9d4.jar`。
- 打包内 144 份关键资源与当前源码 SHA 一致，release JAR 不包含 GameTest 类。
- [安装收据](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/install-receipt.json)、[JAR 内容核对](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/jar-content-check.json)、[最终构建日志](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/final-build.log)。

相机最终干净场景证据：[r11 数值](E:/destiny2mod-template-1.21.10/build/requested-weapons-20261006/camera-r11-acceptance.json)、[继承 ADS](E:/destiny2mod-template-1.21.10/build/fallen-client-smoke/screenshots/source-camera/weapon_2990047042-ads.png)。额外修正仅涉及 GameTest 的掉落物清理和本地选中槽同步，不包含在 release JAR。


## 后续修正：刀剑格挡专用技能图标

用户确认原技能图 `80A9EE97` 为刀剑格挡图标。已从 `DESTINY2_LATEST` 重新导出，PNG 与先前展示的资源 SHA 相同；以原 74×74 像素直接复制，HUD 按实际纹理尺寸采样。来源记录在 `docs/guardian-skill-icon-sources.json` 的 `sword_guard`。原资源容器 `80A9EE9B`、图表 `80A9EFC0` 及键 `4A152937` 已留档；图标身份来自用户目视确认，未声称完整解码原 HUD 语义绑定。

仅持有带格挡配置的刀剑时，近战技能槽显示此专用图标与刀剑能量；切回枪械后恢复职业近战图标。输入以本节为准：左键轻击、右键重击、按住 C 格挡；枪械仍沿用原瞄准／职业近战输入。此前段落中的“C 重击”属于旧实现，已经替换。

实机三剑 `1270948323`、`3487253372`、`3366545721` 全部通过专用图标资源与尺寸、轻击、右键重击、按住／松开 C、耗弹／能量、实际伤害、原动作播放与切回受托恢复检查。日志：`build/weapon-followup-20261006/swords-dedicated-icon-client.log`；截图：`build/fallen-client-smoke/screenshots/source-swords/*-guard.png`。

可选染色权限已限制为 RARE／LEGENDARY；初始化会清除其他品质遗留的可选染色组件，所有武器的原厂染色继续保留。实际服务器检查 8 把允许、39 把拒绝，遗留组件清除通过，见 `dyes-client.log` 的 `RARITY_PASS`。此检查不等于所有材质外观已修正。

柏尔古希亚之夜、新时代黑色军械库的最新原资源已经导出，但本轮客户端发现 `DetailDiffuseTransform`、`PrimaryMaterialParams`、`PrimaryWornAlbedoTint` 尚不能通过现有仅动态发光的运行管线。两份新 preset 已原样留在 `build/weapon-followup-20261006/pending-native-shaders/`，安装哈希和缺口记于 `pending-shaders.json`；未完成运行支持前不纳入发布可选列表。受托 UV、纪念／受托透明层、救赎配色、无时辩解缺层及原刀剑 actor 位移仍未解决，本次图标与按键测试不覆盖这些项。

本次 `gradlew --no-daemon build` 成功（含数据 parity 与 check），已安装到用户指定 mods 目录。SHA-256：`d60628e4e147a65c901f88ddc6ac5b25886f02d57fa5f32a12c175cc1d8178fc`；JAR 内专用图标与源码 SHA 一致、GameTest 类 0、两份未完成新 preset 不包含在发布包。安装及原 JAR 备份记录：`build/weapon-followup-20261006/install-receipt.json`。


## 后续修正：完整动态染料与两款新增着色器

本节更新上一节两款 preset 的待接入状态。柏尔古希亚之夜 `3650581589`、新时代黑色军械库 `3650581584` 已恢复到发布资源，使用导出的原 TFX、染料字段、贴图和 Bungie 图标。没有另写武器专用配色。所有 21 个 float4 字段按 Weapon1/2/3 通道运行，除发光外，细节 UV 变换、材质参数、磨损染色也会随原表达式更新。Frame 1:0 与 1:1 使用 MC 秒时钟适配；尚未声称解出了原引擎两种时间输入的独立单位语义。

原始 UV1、六槽及配方索引一次生成浮点对应图；每帧更新小型原表达式与 GPU uniforms，不逐帧重烘 2K 贴图。原 detail 资源仍按原身份共享，不为每把武器复制。未有已证明配方的区域使用原厂备用通道。

生产 GPU 的颜色、发光、法线、光滑度、连续金属度、AO、归一化材质索引与 96 组未修改原 Gear DXBC 输出对照通过，最大误差 `2.253806488106136e-7`；8 项 preset 源链检查通过。真实客户端受托 `1392919471`、遗产 `4248569242` 各测试四款着色器，共 8 次预览／应用／恢复原厂，通过服务器选择、独立 ItemStack、品级权限及新增着色器实际渲染绑定和字段时间变化检查。证据：`build/weapon-followup-20261006/full-dye-gpu.json`、`full-dye-client-acceptance.json`、`full-dyes-client.log`。这不证明与 Destiny 原场景光照逐像素一致。

当前完整动态材质仅在无光影包的原生 Gear 路径验证；Iris 兼容分支仍使用静态初值备用图，不能宣称该分支完整动态已接通。受托 UV、纪念／受托透明层、救赎配色、无时辩解缺层及刀剑 actor 位移仍按独立未完成项处理。此次染料验证不覆盖这些问题。最终构建和安装记录：`build/weapon-followup-20261006/full-dye-install-receipt.json`。

本次发布 JAR SHA-256：`72398aaf736f70f37b5aff2690df4fab911d72b146171076b43be8049f7ee930`；原 JAR 已备份，release 内不包含 GameTest 类。

本次继续调查的结论（未作视觉修复）：受托、纪念的 variant19 已保留原七级反射 mip、原 premultiplied blend 以及现有源 UV 反变换；没有证据支持改混合系数或翻转反射轴。纪念原 TFX 写常量 55 时消费 Frame float 1:8，仍采用已标注的零值适配，原字段语义未知，不能称为已解曝光。无时辩解的原 opaque `80D049FD/80D04A00` 还有普通烘焙不覆盖的附加公式，不能把全黑备用 E 当作原版无发光的证据；是否对应用户缺失的特效仍需消费链证明。刀剑当前已解样本中骨架根节点水平移动最大仅约 0.0032 MC 方块，不足以生成突进；未用它或自编速度替代尚未贯通的动作运动驱动。

## 后续修正：救赎之握主体原始颜色公式

原程序 `80D096B8` 的未染色分支会使用 `saturate(GSTACK.B * 7.96875)`，混合原 CB19 与 CB18 的底色系数；此前通用烘焙没有消费这一步。已按原 Pixel DXBC 的 SHA 识别程序，使用原 albedo、GStack、UV0/UV1、六槽、染料字段和 CB 重建该分支及原染色分支。规则位于 `tools/weapon_pipeline/source_partial_gear_color.py`，由 `source_dye_materials.py` 自动执行，不按武器名称选择。

救赎两个主体 chart 的持枪图与检视备用图已更新，共改变 361591 个 RGB 像素。输出仍为 2048×2048；原 alpha、其他通道及两个 chart 和 gutter 以外的像素保持不变。重复执行逐像素一致，不会累积染色。原 DXBC 与实际 Python 颜色公式 144 项对照通过，最大误差 `2.850357061490172e-8`。证据：`build/weapon-followup-20261006/partial-gear-color-native.json`、`salvation-color/color-report.json`、`salvation-color/installation.json`。

真实客户端持枪、ADS、第三人称、检视备用选择和展示框路径检查通过；本次有 413 次 Native Gear 绘制、1 次检视备用选择、49 次展示框备用选择。检视计数只证明路径被调用，本次截图没有单独证明检视页面最终外观；掉落仍使用既有记忆水晶规则。记录及截图已独立保存至 `build/weapon-followup-20261006/salvation-color/client-acceptance.json` 与 `salvation-color/screenshots/`。

这次仅补原冻结发光初值下的 RGB。附加 t10 法线、特殊 PBR、场景辅助发光与实时 CB15 输入仍未完整恢复，manifest 继续标记不完整；不将这一处修复称作救赎全部颜色／材质／特效还原，也不开放异域可选着色器。

本次包含上述颜色修正的发布构建通过 `build`、数据 parity 与 `check`，已安装到用户指定 mods 目录。SHA-256：`fb902e51ca98cd426350354e4c7ce5be1eefe99a9d9276615364adaa32878f2b`；大小 933767806 字节。9 份关键资源与源码逐字节一致，发布包不包含 GameTest 类。上一版 JAR 已备份，见 `build/weapon-followup-20261006/material-followup-install-receipt.json`。

受托额外核对：安装模型的 29435 个顶点均能按原位置与 38 倍单位转换对应到源 part，源 UV0 经原 chart crop/packing 后与安装 UV 一致，最大误差 2.22e-16；普通运行路径翻转 V 一次。未发现可支持重排 UV0 的错误，没有改几何或贴图布局。该结果不能排除源 UV1／detail／材质分支问题，也不能替代原场景观感，受托视觉问题仍未标为完成。记录：`build/weapon-followup-20261006/trustee-uv0-audit.json`。

## 本轮修正：细节 UV、遗漏的外壳底色和刀剑挂点位置

用户指出受托是贴图/UV 错误，不是相机造成的视觉错位。本轮独立读取原 Vertex 程序与辅助顶点缓冲，确认 Charm 的 `TransformTexcoords` 给 UV1.Y 使用了固定 `-0.65` 预览偏移。原程序则以 packed normal.w 选取辅助缓冲中的 half2，再乘原生 UV0。新 `source_detail_uv.ps1` 按这个来源恢复原 D3D 顶部起算 UV1；坐标约定写入 manifest，由 Python 工厂、Java 静态合成、GPU 动态染色和镜片法线烘焙共同消费。旧包未刷新 UV1 的 manifest 继续使用旧坐标约定，避免只改全局翻转而破坏现有资源。

受托、救赎之握的 source/plan、工厂图、染色对应图与透明层法线已经重建。受托 18 个源 part、救赎 12 个源 part 完成更新；几何位置和 UV0 保持不变。此次修的是已证实的 UV1 导出错误，不将它描述成任意重排 UV0。证据：`build/weapon-followup-20261006/uv-native/TransformTexcoords.il`、`source_detail_uv.json` 及两导出目录的 `converted/source_detail_uv_report.json`。独立 D3D 顶部起算双线性/环绕采样参考与生产 GLSL 的 1920 项测试通过，最大误差 2.26486e-5；覆盖实际 UV1、非平凡缩放/平移、sRGB 采样与新旧约定。96 项完整染料代数对照和 22 项相关单元检查通过。

救赎之握还遗漏了另一个外壳程序 `80D096BB` 的原始底色分支。现按原程序 SHA 识别，消费原 CB19/CB21、CB20 remap 和 GStack.A。它与此前 `80D096B8` 的底色分支合计 288 组原 DXBC 对照通过，最大误差 5.96046e-8；BB 对照显式将独立 Fresnel 颜色项 CB13 置零，以隔离底色。新颜色图 SHA 为 `4a260d1344575705a68b979dc904704279ad5a7ee79493fd6cb1dbe0976a4d6d`，备用视图也重烘。附加 t10 法线、特殊 PBR、BB Fresnel 和实时发光输入仍未完整恢复，不能称为全部外壳颜色、材质和特效已还原。

真实客户端：救赎持枪/ADS/第三人称及备用 atlas 选择通过；检视阶段截图仍落在持枪画面，本次只证明 fallback 被调用，不把它当成检视最终外观证据。受托/遗产四款着色器共 8 次预览、应用、恢复原厂与动态材质绑定通过。记录为 `native-uv-shell-client.log`、`native-uv-dyes-client.log`；相关 acceptance 和截图保存在本轮 `native-uv-runtime` 目录。它们证明上传和绘制路径正常，不证明与 Destiny 实景逐像素一致。

刀剑问题扩大为完整姿态/状态缺失是正确的：此前 runtime 在 idle 冻结轻击首帧，缺少站立、走跑与完整衔接；仅有输入、伤害或动作推进的测试不能证明动作正确。本轮修复已证实的另一处转换遗漏：原 `EF4BAB19` 挂点相对手腕的动画位置被丢掉，只使用了旋转。13 段原动作的 1125 个样本补回 `weapon.position`，在 MC 前臂坐标中恢复原手腕到挂点的偏移；渲染与服务器刀刃 sweep 使用同一偏移。全部既有身体轨迹、原片段 SHA 和伤害单位保持不变。数值回构误差均小于 1e-6 模型像素，见 `sword-sockets/acceptance.json`。

已找到原移动链 `80C2FFB0 -> 80C2FF9D/80C2FF9E`；`combat_sword` 的 selector 落在 bank group 15，基础静止片段为 `80A8A62E`，另有六个共享移动片段。共享基础片段并不等于完整刀剑握持姿态，当前尚未恢复它与上半身握持/IK 层的组合；没有把共用步态、ready 结束帧或另一个攻击帧伪称为正确刀剑站立。本轮不将刀剑完整站立/走跑、动作衔接和原突进驱动标为完成。

补充：轻型刀剑 subtype `4D46A6D5` 的实际移动选择为 group 37、基础静止片段 `80A8A923`；普通刀剑与链锯 subtype 为 group 15。三类实际 selector 路径、clip SHA 与未解决握持层标记已保存到 `build/weapon-followup-20261006/sword-sockets/native-movement-chain.json`，不能将普通刀剑分支泛化成全部刀剑。

发布 `build`、`verifyGunDataParity`、`check` 通过。三剑挂点/输入/伤害回归通过；不覆盖完整站立和步态保真。新 JAR 已安装到 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`，SHA-256 为 `3a8faeceb371edbf3c6b96e3c2a8da6d0de6b1e257ad3135dcc2df874593f426`，956992631 字节。包内 322 份资源与当前源码 SHA 一致，5 个关键运行类与编译输出一致，GameTest 类为 0。原 JAR 已备份到版本目录的 `backups/destiny2mod-before-native-uv-socket-fb902e51ca98.jar`。安装收据为 `build/weapon-followup-20261006/native-uv-socket-install-receipt.json`。仍未完成的全部刀剑姿态/状态与救赎附加材质明确保留，不将本次交付标为三项全部完成。


## 2026-10-07：受托主体发黑的实际根因与修复

用户补充的原版外观图确认：机匣与外壳主体应为白色，原 MOD 却大面积为黑色。上一节的 UV1 修正以及 UV0 导出/打包自洽检查，没有覆盖染色分区图与底色图分辨率不同这一情况，不能据此判断该问题已解决。

实际错误位于 `source_dye_materials.py`：`material_plan.crop/plate_size` 使用底色图像素单位，代码直接用相同像素框裁剪染色分区图。受托主体 `80CFAC16` 的底色为 2048×2048，而 dyemap 为 1024×1024；`80D00D99`、`80D0B136` 分别为 1024×1024 与 512×512。裁剪越界会补黑，其余区域也采样错位；原 PS `80CF5F7B` 中 t3 选择染色槽，错误分区因而选择 Weapon1.Primary 的黑色，而非 Weapon2.Primary 的白色。原 shader 的 t0/t3 使用同一归一化 UV，不能共享像素坐标。

已加入 `plate_chart`，先将底色像素框转换为归一化 UV，再按每张源纹理自身尺寸采样，保留小数像素框与 V 方向；同尺寸路径保持原结果。该修正进入通用转换器，没有对受托写死白色，也未修改原始染料向量、模型位置、UV0/UV1、动画或材质分区定义。已安装原生染料 manifest 中，受托是唯一包含 texture-selection charts 的武器，共 5 个相关 chart；其他武器的输入未重烘。

受托原厂颜色、法线、LabPBR、发光、材质编码、共享槽位图已重新生成并同步到活动 first_person、resourcepack 和 MOD 资源；Blockbench 源只更新嵌入颜色图，保留几何与动画。独立参考直接按归一化 UV 双线性采样原始 dyemap，在避开分类阈值量化边界的 2701047 个 chart 样本中，旧图 1541076 处选错槽，修正后 0 处；这一检查验证实际原资源绑定，不再只是比较导出坐标是否自洽。见 `build/weapon-followup-20261006/trustee-color/native-dyemap-binding-audit.json` 与 `input-preservation.json`。

40 项染料、直出闭包与发光绑定检查通过，新增用例覆盖半分辨率分区图、上下方向、小数像素框和独立归一化采样参考。真实客户端完成受托与遗产 × 四款着色器共 8 次预览、应用、实际 Gear 绘制和恢复原厂；受托原厂持枪截图确认主体白色，隐秘传承预览也保持对应白色机匣/外壳与青色配件。证据保存在 `trustee-color/client-acceptance.json`、`client-dyes.log` 和 `screenshots/`。该结论针对主体配色错位，不扩大为原游戏场景光照、反射或全部特效已经逐像素还原。

发布构建 `build`（含 `verifyGunDataParity` 与 `check`）通过；已替换测试 mods 中 JAR，SHA-256 为 `5e3ddb5226553806ad754433fc6303b8b8539a1dfb6acaa9dcf3e14b1c11049e`，957739305 字节。包内 49 份受托及共享依赖与源码 SHA 一致；相对上一版只变化 10 份受托材质资源和 1 张共享槽位图，未发现其他条目变化，GameTest 类为 0。旧 JAR 已备份为 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/backups/destiny2mod-before-trustee-dyemap-3a8faeceb371.jar`。收据及条目列表：`build/weapon-followup-20261006/trustee-color/install-receipt.json`、`jar-check.json`。

## 2026-10-07：救赎之握外壳法线、PBR 与视角颜色

此前 `80D096B8`、`80D096BB` 只恢复了隔离后的底色分支，不能据此称外壳材质完整。继续读取最新源材质后确认：两个程序的 t10 都直接绑定 `80A88000`（256×256、非 sRGB），并非缺失的引擎全局纹理；先前导出的 `materials.json` 因未指定贴图导出目录没有记录该表，但每个原 mesh part 的 `textures` 已保留 slot 10 引用。重新经 Charm 读取的材质绑定、原贴图导出及字段记录保存在 `build/weapon-followup-20261007/salvation-material/source-bindings.json`；新导出的 PNG 与既有原图 SHA 一致。

通用转换器新增 `source_gear_shell.py`，按原 Pixel DXBC SHA 分派，不按武器 ID 特调颜色。原染色区域继续使用六槽染料与 UV1；未染色区域使用各自原 CB 的底色/光滑度系数、`GStack.A * 50 - 1.225` 连续金属度、t10 附加法线及其 35/25 倍 UV 变换。BB 的 `GStack.G * CB3.y + CB3.x` 也应用到原染色光滑度分支，不能沿用普通 Gear 的未经变换 G。重新生成颜色、法线/AO、LabPBR、连续粗糙度/金属度和原 MRT 材质索引、发光编码；透明覆盖保持生成前原样，PNG 均不超过 2K。

BB 独立的第二次颜色归一化与视角颜色项保持实时执行：转换器生成 chart 覆盖图与六个原参数向量，`NativeGearViewColor` 在原生 Gear 绘制中绑定；GLSL 在法线映射之后、场景光照之前，按实际 N/V 点积平方计算原双曲线颜色项。普通枪械每次绘制显式禁用该分支，避免上把武器的 uniform 残留。特殊不透明材质的备用 atlas 继承同一 view manifest，普通外壳区域在详情页/第三人称/展示框仍能运行；特殊材质自己的反射、时间等既有冻结限制没有因此解除。Iris 光影包接管时仍走其兼容材质路径，本次未验证该路径中的实时视角颜色。

672 组未修改原 DXBC 执行对照通过，最大误差 `9.5367431640625e-7`。比较包括 o0 RGBA、o1 法线/光滑度打包、o2 金属度与发光编码；保留实际非零 BB 视角颜色常量，另外覆盖六槽、染色阈值、磨损、额外法线与合成非零发光输入。该数值检查没有把缺失的原 object/global 发光输入当成已接通。生产 GLSL include 的 198 组 GPU 用例覆盖 33 个视角、有效/无效覆盖与禁用状态，最大误差 `5.3323863880017086e-8`。证据为 `native-mrt-check.json`、`live-view-gpu.json`；40 项染料/直出/发光绑定单元检查通过。

Blockbench first_person 源仅更新嵌入颜色图，几何、UV、层级和动画不变。重建资源同步到活动转换目录、活动 resourcepack 与 MOD；二次烘焙的七类材质像素变化数为 0。验收脚本改用所有枪械均可进入的 `GunRefitScreen`，并检查页面仍打开，避免异域武器不能换色而自动关闭着色器页后误截持枪画面。受托没有特殊 opaque fallback，验收按资源声明分别要求普通 Gear 或特殊备用图实际绘制；初次跨武器回归的错误断言已记录在 `client-final.log`，不是发布运行代码崩溃。

仍未完成：B8/BB 原 object/global-channel 发光运行输入、救赎与原场景反射/曝光逐像素一致；刀剑完整站立/走跑/衔接及原 actor 突进；无时辩解额外缺层、其他武器此前未完成的光学/特效项。本轮不将这些项目标为完成。

最终客户端回归通过：救赎之握与受托各完成干净腰射/ADS、第三人称、正常武器详情页、展示框检查；地面掉落按 MOD 现有规则呈现稀有度光球，没有把它当成武器网格渲染通过。救赎 ADS 前累计 407 次新增 view-colour 配置，详情页 42 次特殊备用图选择、84 次 Gear 绘制，展示框 49/99 次；受托详情页/展示框分别 120/101 次普通 Gear 绘制，特殊备用图调用为 0，符合其资源声明。数值与最终截图在 `salvation-material/client-acceptance.json`、`screenshots/`，日志为 `client-final-r2.log`。已人工检查两把武器的最终详情页截图；这仍不构成 Destiny 场景光照/曝光逐像素一致证明。

发布 `build`、`verifyGunDataParity`、`check` 通过，新 JAR 已安装到 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`，SHA-256 `f8058432d3d39cae1cc4f89a6f1c67110bf2a8ecbe7e66559f4f68d5ad2f7b25`，957776432 字节。98 份关键资源和 3 个运行类与当前输出 SHA 一致，GameTest 类为 0；相对上一版只有 17 份救赎材质资源、3 份 Gear 着色器资源、3 个 Gear 运行类发生变化，其他 JAR 条目无变化。旧 JAR 备份为版本目录下 `backups/destiny2mod-before-salvation-shell-5e3ddb522655.jar`。完整收据与资源校验见 `build/weapon-followup-20261007/salvation-material/install-receipt.json`、`jar-check.json`。未生成额外 ZIP 压缩包。

## 2026-10-07：原站立基础循环与无时辩解外壳材质

刀剑之前在 idle 冻结轻攻击首帧，这个替代规则已移除。新增 `source_sword_holding.py` 从原移动组件 `80C2FFB0` 的 bank/selector 引用、36 字节条件树、武器拥有的 subtype 和原 registry 解析站立基础片段；读取 bank 的 32 字节站立条目并验证单一 weight=1、absolute、原 loop 标志。普通刀剑与链锯选择 group 15 的 `80A8A62E`，轻型分支选择 group 37 的 `80A8A923`。三类 subtype × 三职业 × 两性别的 18 条原选择路径已经保存，当前三个已安装实体均落在 group 15。没有按物品名称写死站立片段。

两片段由原解码/控制骨架/层合成兼容后端导出，共 774 个 pre-IK 样本，首尾 72 骨姿态逐项相同；保留身体轨迹及原手腕到 `EF4BAB19` 挂点的位置/旋转。相对骨架 bind 的上臂旋转发生变化，证明这个基础片段包含手臂姿态，而非只有腿部通道；这仍不能证明完整上半身/外部 IK 组合已恢复。`SourceSwordPose` 修正无动作状态下 elapsed 始终为 0 的问题，独立站立循环现会推进。打包器按源 subtype 选择基础循环，缺少已导出片段时可通过 `--oracle` 自动导出；不再退回攻击帧。

三个实体实际客户端的独立站立/时钟推进、轻击、重击、按住 C 格挡、源挂点绘制、服务器刀刃伤害、耗弹/能量及切枪恢复检查通过，见 `build/weapon-followup-20261007/sword-holding/client-final.log`、`client-acceptance.log`、`standing-acceptance.json` 和 `all-standing-selectors.json`。原 13 段攻击/格挡资源保持不变。站立截图中测试场景仍有先前留下的目标实体，不能把截图当作无遮挡的完整姿态保真验收。最新资源字节由 SK2999 原运算兼容后端处理，`latest_executable_parity_verified=false`、`ik_applied=false` 继续明确保留。完整走跑、上下半身组合/IK、动作过渡与原 actor 突进仍未完成。

无时辩解 `80D049FD`、`80D04A00` 原程序的未染色分支此前未完整参与工厂烘焙。按原 DXBC SHA 识别后恢复原 dye 分支、独立未染色金属度、材料索引、法线/光滑度与发光编码。A00 的原 t10 附加法线只进入未染色区域，UV 使用 `cb0[16].xx`，不是 `.xy`；新空间采样用例明确覆盖不同 X/Y、环绕及非中心点，避免常量纹理验证漏掉这个错误。独立 view-colour 规则仍只在实际存在对应程序时生成，不为普通材质写空 manifest。

另从最新版原辅助顶点缓冲读取无时辩解三个实体的 6 个 part，更新旧 Charm 预览 UV1 偏移；原几何位置和 UV0 保持不变。重新生成并同步 2K 颜色、法线/AO、LabPBR、连续粗糙度/金属度和 MRT 材质图，Blockbench 仅替换嵌入颜色图，保留几何、UV0、层级及动画。无时辩解原 DXBC 的 681 组 MRT/空间采样对照通过，最大误差 `5.960464477539063e-8`；救赎两个程序的 672 组回归仍通过，最大误差 `9.5367431640625e-7`。43 项染料、资源闭包、发光、镜片和 LabPBR 单元检查通过。重建第二次的 17 份输出文件逐字节相同。

实际客户端无时辩解腰射、ADS、第三人称、正常详情页和展示框路径通过，ADS 前累计 405 次 Gear 绘制，详情页与展示框分别 116/99 次。该材质没有独立 view-colour 程序，因此相应绘制数为 0，符合资源声明。证据与最终截图在 `build/weapon-followup-20261007/ntte-material/client-acceptance.json`、`screenshots/`；原资料、数值测试、重复生成与输入保留记录也在该目录。两块不透明外壳在当前原厂输入下可见发光输出为 0，没有人为涂亮；独立透明/动态效果的未知 object 输入及完整效果选择仍未完成，不把这次修复称为无时辩解全部特效还原。其他此前未完成的武器光学、透明层、特殊材质项目也未因此标记完成。

发布 `build`、`verifyGunDataParity`、`check` 通过并安装到用户指定 mods 目录。SHA-256 `9f94aa7a00ad2d5c0ca43d523290dd70cffc982038dbf9d743dfe2b7b75c56e6`，967809269 字节；94 份资源与 1 个运行类逐字节核对通过，发布包 GameTest 类为 0。相对前版仅 27 个与本轮材质、共享输入及刀剑站立有关的条目变化，其他条目无变化。旧 JAR 备份为 `backups/destiny2mod-before-ntte-standing-f8058432d3d3.jar`，收据为 `build/weapon-followup-20261007/ntte-material/install-receipt.json`。未制作 ZIP。


## 2026-10-07：实际刀剑步态、枪身实时发光与采样修复

已接入三剑的 19 段实际原步态与 MC 原姿势过渡，修复过渡旋转换算；救赎之握主外壳发光接实际渲染堆叠的弹数与时间；无时辩解两个透明程序恢复原 wrap、mip、LOD 采样。此前所谓六个“移动片段”实为转身候选，此处更正。

独立审查另发现原版 OVERLAY 在 shader state 后覆盖 unit1 的实际错误。专用 Gear RenderType 已改 NO_OVERLAY，客户端现检查完整 CompositeState 后的覆盖图与 raw 图绑定；此前仅上传／绘制计数通过不能证明原像素分支执行。完整细节、数值证据和剩余限制见 [本轮修复记录](WEAPON_LOCOMOTION_EMISSION_FIX_2026-10-07.md)。

54 项单元检查、三剑最终客户端、两枪最终材质视图及满弹／空弹／展示框异枪弹数隔离检查通过；发布 build、数据 parity 和 check 通过。测试 mods JAR 已更新，SHA-256 为 `e2cfb92e2613ce60e3f9db165e167b80bc2b99cea6d3e71a7c34893e7f363ea8`；303 资源／35 类核对、57 预期变化、0 非预期变化、0 GameTest 类。安装收据位于 `build/weapon-followup-20261007/locomotion-emission-release/install-receipt.json`。

原完整 motion-set 时序、外部 IK、actor 突进，无时辩解未知 object/Frame1:8，救赎其他 global/PBR 输入及 Iris 实时材质路径仍未完成。此次未把它们记为全部完成，也未制作 ZIP。

## 2026-10-07：追加原攻击突进与全批细节 UV

原 actor 累计轨迹现已独立解码并接入三剑 16 个攻击动作，实际客户端自由距离、撞墙、切枪中断、挽歌原 6.783605 米蓄能重击通过；34 份已有动画资源不变。本批八把其余武器的 56 个原 part 统一纠正细节 UV，六把法线／粗糙度成图变化，底色与几何保留。救赎之握实际 shader 覆盖像素检查通过；原 DXBC 已确认其余未知输入属于辅助场景发光／标志，不是主体 PBR。因此上一段 actor／PBR 未完成范围已有此处更正。

五把 native 枪的完整资源引用和实际多视图、三剑最终客户端、31 项单元检查、5280 组 GPU UV 采样及发布 build 通过。已安装 JAR SHA-256：`0dfcd02f414cccd6f8f0908f628cdd9e6302086ea3d5db266517bbed81ed2854`；676 资源／18 类核对，83 预期变化，0 非预期变化、0 GameTest 类。详细证据、真实剩余项与收据见 [修复记录](WEAPON_LOCOMOTION_EMISSION_FIX_2026-10-07.md) 追加部分及 `build/weapon-followup-20261007/native-trajectory-detail-release/`。无时辩解额外效果仍缺生产者／触发／挂点，外部 IK、原完整动作图、Iris 实时路径未记为完成。未制作 ZIP。
