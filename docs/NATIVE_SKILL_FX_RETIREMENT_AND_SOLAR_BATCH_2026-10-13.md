# 自制技能特效退役与烈日原版层接入

用户要求移除已加入的全部自制技能特效。本轮将查明的运行时资产逐文件核对 SHA 后归档，再移除源码资源和旧 `processResources` 副本：31 个 Snowstorm 粒子定义、8 张 Pixel Composer 自制图集、21 个旧裂隙/脉冲自绘 shader，共 60 个唯一资产、120 份运行时文件。归档位于 `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/retired_authored_skill_{fx,atlases,shaders}_run1/`，三份 `receipt.json` 保留原路径、字节数和 SHA。

`build.gradle` 同时排除重导出的源码资源和 JAR 中的旧构建资源；移除两组自绘 shader 注册入口，注册方法也保留关闭门。既有技能替代粒子、程序几何、屏幕预览、状态粒子和雪球替代显示继续关闭。服务端技能伤害、状态、位移与生命周期未以替代特效补位。

原版贴图、模型、动作、用户 Blockbench 工程、武器与地行者的独立效果和共享 `geometry_white.png` 保留。历史自制 art 工程只保留为离线归档，不进入运行时。`art/abilities/d2_pulse_86657/` 未修改。旧脉冲贴图有源哈希记录，不能因旧自绘 shader 被移除就一并删除原图。

有限静态调用路径审查为 `native_only_runtime_audit_run8/receipt.json`：52 项通过。它证明本轮所列入口/资源关闭，不等于实际 GPU 全场景普查；此前已安装的旧 JAR 不会随源码修改自动更新。

本轮已统一执行 `compileJava processResources jar`，构建成功。实际 JAR 已逐项确认上述 60 个资产均不在包内、无 `guardian_effects` 目录条目、无隔离 QA 类，118 份本批原版发布资源 SHA 全部一致。不可变审查包为 `native_vfx_port_20261012/solar_cleanup_package_run1/destiny2mod-1.0.0-native-skill-cleanup-review.jar`，1,300,358,098 字节，SHA256 `d8d4b1fd9f0eb4251fb4fb8b760e220adabc0d6addb069ac3383e95853be20f0`。该包早于下述服务端事件时钟修复，不能代表第二轮已测源码；当前尚无与修复及后续修改匹配的新审查包，未安装到用户游戏。

## 本轮原版烈日接入

源安装版本为 `245048.26.10.05.2202.v500_live.main`。本轮批次直接使用原 CPU 流、原 VS/PS 转译运算、原纹理及完整 mip，不生成替代粒子贴图。批量来源与转换工具位于 `tools/destiny_skill_assets/latest/`；原始配置、源哈希和未解字段见 `native_vfx_port_20261012/solar_batch_handoff_run1/` 与 `solar_scene_event_bindings_run1/`。

`solar_cpu_publication_run3/receipt.json` 发布 118 份声明资源、7 个原材质、7 个 CPU 程序、8 条技能事件绑定：

| MC 技能事件 | 原粒子 | 原材质 | 本批范围 |
| --- | --- | --- | --- |
| 巍峨/集结屏障成功生成 | 80C32458 | 80C32454 | 原寿命 0.05 秒的出生闪光；第二分支 80C3249C 未合并 |
| 凤凰俯冲实际落地 | 80C3D8D1 | 80C33996 | 一次原寿命 0.429 秒的颜色层 |
| 光焰之井实际创建 | 80C3BD8F | 80C3BD8C | 一次出生层 |
| 光焰之井实际创建 | 80C3BDA2 | 80C3BD9F | 一次出生层 |
| 光焰之井实际创建 | 80C3BDAA | 80C3BDA5 | 一次出生层 |
| 光焰之井实际创建 | 80C3BDAF | 80C3BDAE | 一次出生层 |
| 光焰之井实际创建 | 80C3BDB5 | 80C3BDB3 | 一次出生层 |

每个选定 MC 事件对应一次原寿命出生，延迟为实际 MC 事件后的 0 秒；源配置 start/duration 单独保留，未当作已确认释放时点。未恢复原发射数量、实时分支或持续发射器，不将这些层称为完整屏障、凤凰俯冲或光焰之井效果。星相、碎片继续暂缓。

`NativeSolarLayerRuntime` 消费已去重的服务端事件，保留服务端开始时间；重复事件不重启出生，field/super 的停止事件清掉对应层，死亡、实体移除、退出世界清理。服务端仅补发真实屏障成功生成事件，落地/场地事件使用既有流程。

真实 MC 深度复制到独立同格式纹理，原 PS 的 `1/(depth*y+x)` 系数由实际投影和 GL depthRange 推导。源像素寻址与 GL 深度副本同向，不翻 Y；不支持的场景关闭该层。原 filter20 的线性 texel/nearest mip 与 filter21 的 trilinear 分开缓存，原 anisotropy 被明确传入；不支持原 sampler 的 GPU 不使用替代参数。绘制后恢复 texture、sampler、active texture、program、blend、depth、cull 状态。

MC 场景可见性、环境乘数和曝光为显式单位输入；未绑定的可选 occlusion 分支明确关闭。源固定颜色及原 alpha0 的 `ONE/INV_SRC_ALPHA` 加色保留，不按 alpha0 丢弃。源坐标和 MC 世界帧、单位换算也单独记录。Iris shaderpack 路径仍未建立契约。

另已接入双 MRT 合成辅助代码及 resolve 资源。下述独立新批次已实际绑定光焰之井并读取原双输出；源 metadata 最终消费规则、原版强度/场景和视觉匹配仍有缺口，不能将辅助类编译或实际提交计为完整原版技能恢复。

## 验收边界

本轮新增 7 层已完成一次隔离单客户端的有限接线与生命周期检查，不能据此验收完整技能。原始第二轮回执为 `build/native-solar-cpu-client/solar-cpu-1791854219867/receipt.json`，SHA256 `c0badf7bfedec24ceca5ab811a096ff6b5bea5425d1922b94a11cd5a4bab586c`；`solar_cpu_client_stage_run1/review_run2.json` 实际复核通过。四个用例均经正常 C2S 元素/技能选择及释放请求，没有直接调用技能释放函数或延长原粒子寿命/尺寸：

| 实际 MC 用例 | 原材质实际提交 | 源 age 秒 | 本次检查 |
| --- | --- | --- | --- |
| 巍峨屏障成功生成，第一人称 | 80C32454：1 次 | 0.00703125 | 生成实体、消耗冷却、重复事件不重启、12 tick 静默 |
| 集结屏障成功生成，第三人称 | 80C32454：2 次 | 0.00078125–0.04375 | 生成实体、消耗冷却、重复事件不重启、12 tick 静默 |
| 凤凰俯冲实际落地，侧面摄影机 | 80C33996：40 次 | 0.003125–0.421875 | 空中正常释放并实际落地、冷却、重复/过期后13 tick 静默 |
| 光焰之井实际 field_start，侧面摄影机 | 五个已列材质合计44 次，含第二次死亡子例 | 0.003125–0.16171876 | 消耗超能、真实 C2S 取消及 field_stop 后13 tick 静默；第二次正常施放后真实致死伤害、死亡后12 tick 静默 |

共87 次真实 source draw、8 张原始 PNG；8 次同 identity 的实际 S2C 重放全部被去重，原 serverStart/serverEnd 未重启。退出世界后 source_draws/active_births/accepted active events/dedup tombstones 均清空；两个自制/全局 emitter 门仍为 false。实际资源管理器中31 个旧粒子 JSON、8 张自制图集及21 个旧 shader 全部缺失，60 份保留归档的 SHA 一致。井的寿命自然结束未在该取消/死亡用例单独验证；屏障及落地出生层的原寿命未放大。FP/TP 截图只记录本批环境，没有重验旧动作或旧5 层。

首轮保留为失败：Tower 曾有1 次源 draw（age0.0078125 秒），Rally 的包到达时 client tick257277、serverStart257278；旧 `remaining=duration-max(0,now-serverTick)` 将一 tick impact 提前设为在 start 当刻过期，渲染器未看到该事件。修复为 `remaining=duration-(now-serverTick)` 并拒绝超出1200 tick 的未来起点，保留实际 `serverTick+duration`，原屏障粒子仍为0.05 秒。首轮失败回执 SHA256 `27b08d2c4f56abde3dee9139aa8d9c2be65cfb159b7fbe7c50c164fffd565bb4`，不计为成功。

归档直接位于 `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/solar_cpu_actual_run2/`，`archive_manifest.json` SHA256 `b4d2b7287ab8534e9655c55626d6d6b5f8c014a08953b87332d12260505cecc4`。两轮各1559 个冻结源路径均有完整原字节对象，共1528 个内容对象；首轮旧时钟文件取自既有静态审计的同 SHA 原始快照。原回执、两轮日志/进程/冻结清单、8 张第二轮 PNG、首轮失败及人工观察一并保留。第二轮冻结 SHA256 `efec9dc01ee69f2b4e083dfd3d3ad4894a981f436ce5b38732599daeccc341d0`；后续修改不由该实机证据覆盖。

人工观察仅确认组合表现的有限可见性：Tower 本图无法独立辨认该层；Rally 有蓝白亮点但未隔离来源，不能归于本层；Phoenix during 角色右侧有很淡的橙红曲线/斑块，未逐层隔离；Well during 明确可见白黄核心及橙边，before/after 无该亮层，但不能分别确认五层贡献。before 已有黑地面，不归咎新层；Phoenix after 的两块青色小物体来源未查，不据截图认定为技能 VFX。未进行 D2 同期视觉对照，`visual_match/fullSolar/真实多人` 仍为 false。

此前盾投、沉默狂啸、战锤的 5 层有各自有限客户端记录；这些旧记录不能覆盖本轮代码、完整技能或真实多人。

完整原版技能特效验收数仍为 0，完整烈日和四元素验收均未完成。剩余包括持续材质/mesh、发射调度、未闭合 CPU 输入、Compute ABI、共享分支选择、视角及多人实际可见性；不能用 265/265 CPU 解码、着色器语法通过、编译或这一批资源发布代替验收。


## 新增原版层及独立四用例检查

保留上述七个颜色层，另接两种源材质：烈日手雷 `2216698406` 的 `80C32132 / 80C3212F / 80C32130` 映射到真实落地 `field_start` 一次；星界之火 `1470370539` 与焚烧响指 `1470370538` 的共有 `80C328A5 / 80C3289D / 80C328A4` 映射到各自弹体的真实服务端扫掠碰撞，包含墙面及屏障。碰撞事件不以伤害成功为前提。两者事件传输窗口为明确的 MC 12 tick，原粒子仍按源 0.5 秒寿命退出。没有叠加同组未选分支或标记为第一人称的 `80C328AB`。

光焰之井另接源 `80A5B6AA / 80A5B6A2 / 80A5B6A5` 的原双 MRT 输出，通过独立 MC 合成器解释正负 XY 偏移。原第二输出保留；其消费语义未绑定，当前空间下不能称为视空间深度。强度、法线基及一次出生是明确的 MC 适配，原版选择分支、阶段、发射数量与视觉匹配未确认。其余三套已发布 MRT 材质仍无运行绑定。

该次冻结时统一 profile 为 13 种材质、13 份 CPU 流和 12 条技能事件绑定；其中 9 种颜色材质及 1 种 MRT 材质有绑定。三份发布/安装链分别位于 `solar_cpu_publication_run3`、`solar_mrt_installation_run1` 和 `solar_next_cpu_installation_run1`。下述新四例独立于旧七层检查，不能覆盖其后新增的飞刀/烈日之歌；当前源码仍处于下一批修改中。此前审查包早于时钟修复和这批扩展，尚未部署。

新四例实际回执为 `build/native-solar-event-mrt-client/solar-event-mrt-1791856389327/receipt.json`，SHA256 `e43c528c7e06f00c07042990f056647b39210102cf5f9a214c198cc57ff9cacc`；`solar_event_mrt_client_stage_run1/review_run1.json` 通过。正常 C2S 选择及释放后由真实投掷/扫掠碰撞产生事件，没有直接调用 impact/sourceBirth，没有放大原尺寸或寿命。此批未重测旧七层、旧动作或旧 Compute，也未重放去重用例。

| 本次真实 MC 用例 | 新源材质提交次数 | 实际源 age 秒 | 本次有限检查 |
| --- | --- | --- | --- |
| 烈日手雷实际落地 `field_start` | 80C32130：88 | 0.01171875–0.79296875 | 一枚真实 MC 弹体、接地点 y80.025、冷却消耗、原0.8秒源寿命退出后13 tick静默 |
| 星界之火真实墙面扫掠 `impact` | 80C328A4：159 | 0.00625–0.49296874 | 三枚真实 MC 弹体分别碰撞 z5.975；冷却消耗、原0.5秒源寿命退出后12 tick静默 |
| 焚烧响指真实墙面扫掠 `impact` | 80C328A4：283 | 0.003125–0.4921875 | 五枚真实 MC 弹体分别碰撞 z5.975；冷却消耗、原0.5秒源寿命退出后12 tick静默 |
| 光焰之井实际 `field_start` 与新双 MRT | 80A5B6A5：88，含第二次死亡子例 | 0–1.1492188 | 88次 composed=true、各6个原源顶点；真实 C2S取消/field_stop后13 tick静默，第二次正常释放后真实致死伤害、死亡后12 tick静默 |

合计618 次新增源 draw，8 张 PNG。表中一/三/五枚是 Minecraft 技能弹体数，不是已恢复的原粒子发射数。源 age 与实际 S2C `serverStart` 对齐；退出世界后新 source/MRT draws、active_births、活动事件与 tombstones 均为0。两个自制/全局 emitter 门仍为 false。实际资源管理器核对179份源/resolve资源的原SHA，60项退役资源全部缺失。井原源寿命2秒保留，本次检查取消/死亡清理，没有单独验收自然满寿命结束或原调度。

井在源 age0.20078126 与0.9078125 秒的 post-compose observer 中立即读回双输出，共四份960×640、每份9,830,400字节的 little-endian RGBA32F 原始数据。原 target0 为 RGBA16F 编码正负偏移，读为 float；原 target1 为 RGBA32F metadata。四份均 finite且非零，非零像素数依次282429、282159、286139、285790。metadata仍不解释为视空间深度；这证明原PS输出与MC合成路径实际执行，不等于最终扭曲独立可见或原版视觉匹配。

root人工查看全部8图后的有限观察保存在归档 `manual_visual_review.json`：烈日手雷 during 相对 before 在地面中央出现浅蓝暗晕，after较弱或消失，未呈完整燃烧球；星界之火/焚烧响指墙面图没有可明确辨认的亮色撞击层。井 during 在0.9秒后截取，旧CPU首段白黄爆发已结束；能见背景与模型，但不足以独立确认扭曲。井 after 的两个平板及远端人影没有本层归属证据，不定为残留，也不据此归因为bug。未作D2同期视觉对照；`visual_match/fullnative/fullSolar/真实多人/FP动作` 均未验收。

完整字节归档位于 `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/solar_event_mrt_actual_run1/`，`archive_manifest.json` SHA256 `2045800506022a714d000b3b8d369978d8424ee8ac30f06018078867ef553e72`。冻结 SHA256 `a7f8254ae0d8a8e07c3aed0cfadc6f2f9dcb073b6cb02570909da7be78183211`，1622个源路径按SHA保存为1586个内容对象；原回执、8PNG、4份MRT原数据、review、process、contract及人工观察均逐字节复核。保存客户端 `latest.log`/`debug.log`，没有独立Gradle完整stdout文件，`stdout_archive_available=false`；process保留exit0及起止时间。该实机范围仅属于冻结时13/13/12版本，不覆盖后续15/15/14刀/烈日之歌修改，也不代表当前新包或部署完成。


### 后续六绑定合并批（实机运行中）

已接入爆炸飞刀 4016776973 的真实陷阱生成事件，以及黄金枪两分支 375052469/375052468、燃烧锻锤 2747500760、黎明 2274196886、烈焰之歌 2274196884 的成功付费超能开始事件。新增五个原版材质；黎明复用已有 CPU 80C34808，因此当前运行配置为 18 材质、17 唯一程序、18 绑定，三材质仍未绑定。另五层历史独立渲染器单列，共 20 个已绑定原版局部材质层，不等于 20 个完整技能。

烈焰之歌保留原非零 alpha 与 ONE/INV_SRC_ALPHA/ADD；其余本批为原 alpha0 颜色层。原 GLSL、原贴图 mip、CPU 寿命保持；ShaderInstance JSON 为等价宿主配置，不声称原字节。黄金枪原片段约 .35 秒，燃烧锻锤约 .93 秒、黎明约 .659 秒、飞刀与烈焰之歌各 1 秒，未为预览放大或延寿。一次出生和零适配延迟是 MC 调度选择，原版阶段、分支选中、视角及发射率仍未确认。

本次六例统一客户端检查读取 241 份资源契约，保留 60 项自制资源缺失检查；原四例与动作不重复。实机通过前仍标尚未验证，后续统一打包。


### 六例实机与当前检查包结果

六例真实 C2S 施放、付费、trap/super事件、正常取消、死亡及退出清理通过；源资源 241 份逐 SHA 一致，60 项退役资源在 ResourceManager 中缺失。原始回执 SHA `44d10558b3757e05e3db44d721f0e8376198f08862cb0dafcf3cf0af8d6ac12c`，归档 `skill_effects_20261012/solar_six_event_actual_run1/` 保存 1690 冻结路径和 18 张截图。

**视觉缺口仍在：**18 图逐张查看后，六例新增粒子贡献均不能独立辨认。飞刀 during/after 图 SHA 完全相同；黄金枪与烈焰之歌仅能确认姿态变化；锻锤的锤和黎明的剑是已有道具模型，不能当作新增粒子可见证据。图中青色地板物和远处命名实体亦不能直接归为本批源层或残留。事件 draw 回执通过不等于技能效果可见或还原通过；继续检查原层像素输出、附着点及原尺度下的场景深度关系，不以自制替代。

当前生产 JAR 构建成功，SHA `2e03b13c43036bbad55c668dc67771af24be6ac87ecd1c27a6cac121d6f1e9d2`，大小 1,302,570,810 字节。先核 238 原发布资源，再补齐客户端契约中的 3 个 MC 合成器资源，共 241 个 JAR 条目 SHA 均匹配；60 个自制资源全部缺失，未打入 QA 类。检查包存于 `native_vfx_port_20261012/solar_six_event_package_run1/`，补齐审计存于 `solar_six_event_package_run2/`；没有安装到用户正式游戏。当前包证明移除与资源接入，完整烈日、原版视觉匹配和真实多人仍未通过。

### 原始显示窗口与烈焰之歌方向修正（待实机）

六例旧检查在首次提交后约0.05–0.08秒就取消。燃烧锻锤原显示门约0.483–0.892秒，黎明约0.342–0.632秒，因此这两例没有走到实际显示窗口。旧回执保留为事件/清理证据，不证明自然寿命或粒子可见性。

烈焰之歌原VS会归一化出生方向，而旧流该方向XYZ全零，会产生无效几何。现按明确的MC主人水平朝向帧输入局部`[1,0,0]`；这是宿主方向适配，尚未恢复原版出生ABI。512组样本逐float32检查只有`bank1:1.x`由0变1，其余有效通道、种子、年龄、尺寸及原1秒寿命不变，原着色器和贴图不变。源链与单流重导出在`solar_song_birth_direction_run1/`，安装回执在`solar_song_birth_direction_installation_run1/`。旧零方向流留存但不再引用；新流SHA为`49cf1c6dc69ac7f01de31990e453d66d16ae3493ad4b607113b28f8019848c49`，新profile SHA为`82fd3d8f68e37835c7dfcfd6ce5cd1a6c77f56829beeeffcf148e03dc024d680`。

18材质/17唯一程序/18绑定数量不变。上述六例实机和检查JAR属于修正前冻结版本，不能覆盖新方向流。下一次仅对锻锤、黄金枪、烈焰之歌检查原显示峰窗及完整源寿命；自制资源仍保持移除，完整烈日验收仍未完成。

### 三例原显示窗口检查结果

`solar_source_window_actual_run4/` 保存最终三例：锻锤age0.76875秒、黄金枪0.12578125秒、烈焰之歌0.35625秒。9张原始PNG全部查看，分别可辨稀疏橙白弧片、腿后橙黄弧火、身侧竖向火焰；before/after均无这些亮片。锻锤同原着色器独立RGBA32F读回254个非零RGB像素、0个非有限值，原alpha0保留；这个隔离重播不计入生产draw。完整原粒子寿命后退出，正常取消及退出世界清理通过。242资源SHA匹配，60自制资源在实际ResourceManager中缺失，60份退役档案SHA一致。

最终实际回执SHA `49f8ae43d2de95727cbd6ae42b37dbba158559e11a0382e6030a880e4a55f6d9`；冻结SHA `91edbf6ff3fce1f85e775dcf090a36a0f456fee2d42734361ee8a1b1fdf30878`，1687个输入路径完整归档。归档manifest SHA `92829be849ec9320e8eb8fb207f98d4bca4929ebd58f4f8633f6b29e970de5b9`。

此前三次失败也保留：前两次分别为清单形状和启动脚本固定旧路径，均0技能用例/0截图；第三次已有锻锤两图及320非零RGB像素，但同步读回后客户端追赶tick，检查在下一次渲染清理前过早断言自然消失。最终只改夹具为等待渲染所属清理，未改生产生命周期。这些失败不计为通过。

本次解决局部可见性，不证明原版附着/发射率/阶段或完整效果。当前中心取MC脚底，锻锤约半片低于地面；黄金枪火层也偏低，不能称为已还原手部点火。烈焰之歌方向属于明确MC适配。其后青色地板物和远处命名实体暂未归属于这些亮片，不作为原层残留证据。FP动画、真实多人、D2同期视觉匹配和完整烈日仍未验收。检查包仍是修正前版本，没有部署。

### 刀锋弹幕原层接入（新版本待批量实机）

真实服务端`NativeSuperGameplay.impact`在owner、cast、世界、区块和碰撞去重成功后，针对375052471发送实际碰撞点及launchDirection的原层事件。接入源粒子80C38B19、CPU80C31589、材质80C38B18；保留原VS/PS、22个贴图mip、原0.758000016秒寿命及尺寸。原插值显示门约0.39358–0.72696秒，原距离门在4源单位内关闭、4–8渐入；没有删门或放大原层。

一次出生和12tick传输窗口为明确MC适配，后者不是原寿命/释放时点。安装回执为`solar_blade_barrage_install_run2/installation_receipt.json`，SHA `87929370dfdef097b2416bdd31397c227906e94d1bf0dce881e3d83be5e1748a`；当前profile为19材质/18唯一CPU/19绑定，SHA `de852f1618176728cdf1661393beb4f32312329242605cf9dceed9bd7984521e`。前次安装器写入进度文件失败已完整保留；仅两个SHA匹配的新增文件经归档后移除，原28项基线恢复，再修正受控覆盖并从fresh候选安装成功。

此改动晚于三例冻结实机证据，当前构建、实机与检查包标记已重置为待验证。原版阶段/分支选中/附着/发射率和完整视觉匹配仍未确认。烈日手雷的同源球形mesh正在导出，不用同父出生flash代替持续球体。


### 刀锋弹幕与烈日手雷原网格合批实机（视觉仍不合格）

原球面模型80D8A117的559个float8顶点和2880个UInt16索引已接入，保留未变换位置、未翻转UV、float3法线及原cb1模型行。主粒子80C32145 / CPU80C32141 / 材质80C32143挂真实field_start；独立profile为2材质/2程序/1绑定，80C3214B仅准备资源、未同播。原每颗寿命0.9240000248秒，MC采用原寿命循环直到真实场地停止；动态场地秒数和粒子归一年龄独立，原纹理、尺寸曲线与颜色式保留。现有19/18/19配置不变，源调度与原版分支选中仍未知。

2026-10-13统一客户端构建55秒完成；实际运行只做刀锋弹幕和烈日手雷两次C2S、6张截图。265资源SHA一致，60自制资源缺失及其60份档案SHA再次由实际ResourceManager确认。刀锋弹幕12真实弹体/碰撞、1002层提交；手雷580次原网格提交、周期0到5，真实field_stop后无残留，退出清空。源输入1713路径归档于solar_blade_grenade_actual_run1，archive SHA592dd9aa02423362851cea985d6b04101d9e6b0b63f39a3b5f0cc282331edb5b。原始回执SHAfb6a8b3d17aa9c47d70805f7bec9d83e7b6a354f9e80bdfb60daa8fd78546f01。

逐张人工查看：刀锋弹幕仅有暗红小点，手雷中心仅有很小的暗红弧；未形成可读的爆炸或持续火球。故本轮只通过事件、几何提交、续播与清理，视觉效果不合格，完整烈日仍为0。继续查宿主尺度/深度输入和手雷自有主Compute层，不放大或自制替代后声称还原。正式游戏未部署；先前检查JAR仍旧，不代表本轮版本。

后续窄诊断纠正了早期候选中的尺寸说明：80C32143原VS使用`v7.y=0.0689999983`缩放模型，而不是候选中标为size的`v6.w`。本次实际源age0.22912498秒，世界直径约0.15格，能解释小红弧；运行时没有再次缩小。原TFX强度乘数为100、visibility为1，无额外零乘数。GL片段坐标与同向复制的深度均为左下原点，未发现Y翻转问题；未额外读取深度纹理数值。短诊断见`native_vfx_port_20261012/solar_blade_grenade_actual_diagnosis_run1/diagnosis.json`，SHA `1acd79f0d1b8bed7dc0cf1b737c3d79d9f9eec23dcc0f6c9477dd4c9e6f23e92`。该小球目前只能称局部层，原完整主体仍待补齐。


### 烈日手雷原 GPU 火星层实机

同技能自属粒子80C3212A、CPU80C3211C、原birth80C3211F/update80C32124/prepare80C32126和raster80C32128已转换接入。新增24项资源包含原GPU程序、原材质、17张mip及独立profile；最终安装run3仅修正schema字段，原程序和参数保留。原随机数位模式、年龄/寿命、速度、尺寸与颜色方程不改。64槽、固定1/60步长、到期补生、世界向上发射帧和未知Generic2单位输入是明确MC适配；已闭合的Generic3.X仍为原frac(fieldclock)。

一次正常C2S烈日手雷施放通过实际编译和GPU执行；1.15秒时64活粒子、累计99次出生，最终1171次Compute派发/578次原raster绘制。真实field_stop后13tick无活粒子，退出后计数与事件清零。289资源SHA匹配，60自制资源缺失、60退役档案保留。实际回执SHA fa27e078dfa7b7c72b33b19578b980b766de214d6a0085565545abd2b12d9e0e；完整源/日志/3PNG归档solar_grenade_compute_actual_run1，manifest SHA62095a8c1ea18e72afd8ee169e0640b43412de61e258a86c1e823a3129631105。

人工查看全部三图：during有细小橙红火星竖列，before/after无该列；仍无完整明亮球体或持续火焰体积。保留这种局部可见性，完整视觉不通过。没有隔离各层像素，也未重复旧动作/旧技能或进行多人验收。当前包仍旧、未部署，完整烈日仍未完成。


### 烈日手雷两原光核合批实机

已接80C32158/53/56与80C32160/5D/5E，两颗原寿命均0.3959999979秒；动态UV时钟、原尺寸、发光RGB、alpha、深度及年龄可见门保留。当前两个粒子按MC同场地组合/续生，原分支同时选择和发射率并未证明。t11/t13的独立环境加项关闭并保存原块，不制作替代纹理。53的transform1出生offset[0,-.025,-.03]不等于render_transform0；当前MC出生中心0未恢复这段原输入，render offset0不重复套用出生偏移。

首轮在施放前因共享gameTest编译目录消失而NoClassDefFoundError，0截图/0技能验收，失败归档solar_grenade_color_actual_failed_run1，manifest3e6af61ecba0658e6737daaa3ec6c183fe07898d4c911db356397d2689136d73。第二轮只隔离完整Gradle buildDirectory，复用隔离世界，未改特效参数。真实一次C2S、327资源SHA、每光核557次draw、field_stop/退出清理通过；原3PNG及1778源路径归档solar_grenade_color_actual_run2，manifest1f297219818b95c95c4a1f89f326ef6231bf4ff1298c6c6c53091515672e0b85，实际回执3ff28b66114028a69df61d67c2047f56fbd31b602ea111a19429c77ddcba039b。

人工查看：仅有约30像素的白/浅粉亮环与橙红火星，结束后均消失；完整火球仍缺。当前MC RenderTarget.createBuffers的字节码明确使用GL_RGBA8(32856)，原高动态发光值进入此目标会夹白；后续需单独MC HDR颜色合成适配，不能改原色值后称还原。60自制资源仍缺失，档案保留；正式游戏未部署，完整烈日/多人/原版视觉均未验收。


### 烈日手雷四原颜色层与 MC HDR 实机：阶段归属仍需纠正

新增3F/3D与51/50，两原PS四输出保留，MC仅取COLOR0；原blend_index=-1保持未知，MC合成单独记录。烈日手雷独占RGBA32F累积目标，借主场景深度且不写深度；颜色以max-channel Reinhard映射后预乘alpha合成。这是MC适配，不是命运2原版后处理。原材质、贴图与曲线未重画。

一次真实施放、358资源SHA与60自制资源缺失通过，四颜色层每层565次draw，HDR565次，原Compute1154次dispatch。真实field_stop后13tick无残留、退出归零。1811源路径与原始3PNG归档solar_grenade_primary_hdr_actual_run1，manifest SHA9a86f27f5f1957794d2fb573354b5e227649deb856e2011deda347ee57d57e26；实际回执SHA35a28dadbe85f43d37b2bda5543853b593de184475ed5fdd32a5fe0c92dae65e。

人工逐张检查仍只有小粉色环与橙红火星，没有持续火球主体，视觉不合格。此前把80C3474F所属小层按原单颗寿命重复，只是MC调度，并未证明它们属于持续阶段；同序列多数work发射时间约0.0001秒、原尺寸极小，继续循环无法补齐主体。当前从同技能3474B直接引用找到80A5A77F/80C35721，其work包含三项5秒和四项1秒持续配置，转向这一组查阶段与转换。音频3474C已排除。完整烈日仍未完成，未实测多人，未部署正式游戏。


### 后续纠正：撤销未经证实的烈日手雷场地绑定

3474F所属的短促小粒子不能作为持续球体阶段证据。已受控撤销其全部7个field_start绑定：common32一次出生、mesh45、四光核，以及Compute2A。原shader/贴图/mesh/CPU/Compute资源全部保留，其他烈日技能不改。回执solar_grenade_unverified_field_retirement_run1/receipt.json，SHA29dca22be0b1be386a680f76982d5681e1f5b34989ce88fa81c674cc9a743cc0。此前实机记录仅对原冻结版本有效，当前源码已重新标为未构建/未实机检查。

同时修复5E移植中误删的两行UV乘视口/整数化转换；此前深度texelFetch几乎总采(0,0)，可能错误裁掉橙色层。粉色并不是RGB通道交换：56原CPU曲线在实际截图年龄本来为粉紫，MC HDR同标量映射没有改色相。修复的是原坐标运算，不添加新颜色或贴图。

新A77F/35721含5秒work仍不足以认定场地。它位于8080381D的pending-pattern引用位置；同属35726从父命名空间导入charge_duration、distance_to_target等参数，初始零值不是已确认的动态输入。7个CPU/14个原shader阶段/120原mip已存为source-only候选，bindings为空，禁止当成可运行field bundle安装。geometry2/4原VS要求segment缓冲，不当作quad填零。3D实体模型30922→80C308CB也只有约.145格球直径，原无贴图、静态颜色为零，不能上色放大冒充主体。继续沿同属2AA1组件直接指向的A7BD实体引用定位下一段，未宣称此候选为原版地面持续火球。


### A7BD 原粒子合批接入与实机（完整持续场地仍缺）

确切路径为技能2216698406→A74D/3474B→A77F→A754的配置effect句柄+0x248→A7BD→3576A。它直属9粒子均已解码；8个CPU粒子现以独立source_event profile接入，共6原材质、115资源，包含35762→原球面模型80D8A366的559顶点/960三角形。GPU粒子3575D只有源程序转换，运行输入未闭合，保持未绑定。A77F的7个候选亦未借用为场地。

本批将真实MC field_start映射到原资源的单次播放，保留work局部延迟和每颗0.5–1.2秒原寿命，不续生。原RGB、alpha、尺寸、UV方程、网格及mip保留；host时钟/可见性输入、35747仅取target0及未绑定环境加项的关闭均单列为MC适配，不宣称原阶段/发射率已恢复。安装回执位于solar_grenade_a7bd_install_run1/receipt.json。

一次合批实机已完成：真实付费C2S施放/S2C释放各一次，455资源SHA一致，8原粒子均绘制；原球面559顶点/2880索引。最大原寿命1.200000048秒，1.35秒时已自然结束，MC场地仍活跃时12tick未重生；真实field_stop后14tick及退出清理通过。原始回执SHA `b3126dbeafd4650615a061cd1f3477d5d327940ecf31189e03aa1b7093920228`，1966源路径、4原PNG和日志已冻结在 `solar_grenade_a7bd_actual_run1`，archive SHA `7b9683ccf14efdcbb86e27fd7b2ee10a998b26a3fbfb691ea0c952a9640b2b38`。

逐张查看显示橙色火焰柱及展开的纹理球面，结束后消失；球面下半部被地面截去。该结果仅通过这8层的组合可见性、时钟与清理，未逐层隔离像素，也没有恢复完整5秒持续场地。真实多人、原版阶段/发射率及正式部署仍未验收。60已退役自制技能资源缺失及60档案SHA再次由实际ResourceManager确认，未增加替代贴图。第9粒子的后续接入见下节；本次冻结实机不覆盖后续修改。


### A7BD 第9粒子：原体纹理与GPU接入，尚未MC验证

80C3575D / CPU3574F / birth35755 / update35758 / prepare35759 / raster3575A已接入独立运行类 `NativeSolarA7bdCompute`，与原8层进入同一HDR合成阶段。新17资源采用原3vec4状态、4vec4绘制数据，原64³体纹理80D8A478由当前版本重新提取。源为BC7、7mips，原程序SampleLevel0，本批只上传原mip0 RGBA8；完整原RAW/DDS/header及sampler均保留在 `E:/A2/solar_grenade_a7bd_volume_20261013_run2/receipt.json`。没有制作替代噪声图。

MC适配明确为真实field_start单次64粒子，固定1/60更新、固定Generic3=[1,0,1,0]、identity外部附着帧。原CPU推导Generic4=[1,.25,0,.75]及Generic5=[5,60,0,0]，寿命.75秒；原调度/数量和Generic3动态生产者仍未知。原出生、更新、尺寸、颜色、体纹理运动方程保留；到期删除GPU缓冲并保留事件去重标记，field_stop、死亡和退出清理。

首次独立GL执行仅通过编译/有限值/计数，随后坐标审阅发现百万量级位移。原因是转换器把D3D整数取负错误实现为浮点取负，bool位型0xffffffff变成0x7fffffff。已修复为uint32补码取负，未修改原运动参数或缩放。旧run1保留并加coordinate_review纠正其验收范围。修复后的run2一次92次GPU派发通过：64出生，.75秒寿命结束活粒子0，原状态/绘制数据有限且坐标约5格内。该检查在独立GL43环境完成，不是Minecraft或视觉验收。

`solar_grenade_a7bd_gpu_install_run2/receipt.json`记录17资源安装及旧错误字节归档，5个既有profile保持SHA不变。当前 `compileJava processResources` 统一通过（42秒）；没有为这一层另启MC、打包或部署。当前9层源码的完整实机验收保持待验证，历史8层实机仍只适用于其冻结版本。完整持续火场、原调度和多人仍未完成。


### 本聊天后续烈日整系续接（2026-10-13）

第九层已补单客户端有限实机验证，原三维纹理与64颗GPU粒子的有限坐标、原寿命、停止和退出清理通过；4PNG组合可见橙焰与球面，未逐层隔离新增GPU贡献，完整持续火场仍缺。另从七种手雷直属资源转换47CPU/94shader阶段/251原mip，接入铝热3969294337的field_start及烈焰2202441959的impact两局部原层，最终两例真实C2S、切换/死亡/退出清理与6PNG检查通过，完整火墙/光束未恢复。

本轮补41官方图标并实际核对57选择项、修正烈日玩法与impact_stop终态，最终44项服务端GameTest通过，网络协议29。原自制60资产继续缺失。生产审查包已核524资源/2120主类/7数据，SHA5003616480d48c246d251826a1a895329f26f386b5d9d1f45be5e6be94c24c31，未安装正式实例。前述“第9层尚未MC验证/尚未打包”仅属于旧冻结阶段，新的范围和失败记录见 [烈日续接主记录](SOLAR_CONTINUATION_2026-10-13.md)。完整烈日/原版调度/视觉匹配/多人仍未验收。
