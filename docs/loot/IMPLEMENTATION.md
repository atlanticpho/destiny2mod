# 战利品实体与原版模型接入

更新：2026-09-30。运行版本：Minecraft 1.21.1 / NeoForge 21.1.233 / Java 21。

## 已实现行为

- 当前奖励箱入口（巡逻箱及过期后的信标补领）将已锁定的奖励向上、向外喷射。武器护甲显示战利品光球，材料显示原版材料模型，微光显示独立微光实体。
- 领取动作只派发实体；触碰后装备进入主背包，微光进入虚拟钱包。箱内每份奖励只在实体成功生成后移出账本，失败的份额可重试，不重新抽取装备。
- 普通怪物的 D2 武器、护甲及工坊掉落、Walker 战利品沿用原有概率和数量，接入相同地面表现。任务怪仍跳过普通死亡奖励；弹药实体不改。
- 普通 ItemEntity 携带 D2 武器、护甲或工坊材料时也应用模型替换，因此玩家丢出的对应物品不会重新渲染完整枪械。原版普通装备掉落保持原样；奖励箱派发的原版可穿戴装备、剑、弓和三叉戟使用光球。
- 世界实体的服务端载荷始终保留实际 ItemStack，包括 UUID、光等、perk、组件和数量；拾取不重新生成装备。此实现减少地面模型渲染开销，未消除物品组件的同步成本，也未做 FPS 对比测量。
- 满背包不删除奖励，包括创造模式。堆叠材料仅转入可容纳的数量，剩余数量保留地面。微光不占槽位；钱包整数上限之外的余额保留在实体。
- 箱子掉落及原有个人工坊奖励限定玩家拾取者；普通怪物装备保持公共掉落。实体物品沿用原版漏斗、火焰、合并和约五分钟消失规则，不提供邮政回收或永久地面存储。漏斗沿用原版规则，不受玩家拾取归属限制。微光不能进入漏斗，也约五分钟消失。
- 装备掉落进入 LivingDropsEvent 的捕获集合；微光在服务端 tick 末检查事件最终取消状态，再生成实体。尊重 doMobLoot，避免取消死亡掉落后仍发奖励。

任务的“待派发”记录与地面待拾取奖励区分：全部喷出后即可结束该次领取并开始冷却，不因背包满而保留一份可再次领取的副本。正常存档可恢复实体载荷；未实现跨玩家/区块/任务存档的断电事务。

## 原版资源与材质边界

没有自行建模或程序化替代几何。光球和材料来自本机 Destiny 2 packages：实体 `80C31379` → 模型组件 `80A5B709` → 模型 `80A5B704`。微光已改为独立方块簇：实体 `80C31199`（同源实体 `80C311AD`、`80C311E5`）→ 组件 `80C3EA44` → 模型 `80C3EA3F`。完整部件、材质 ID 与运行资源 SHA-256 见 [native_asset_manifest.json](native_asset_manifest.json)。

| 展示 | 原始 permutation / group | 每个实体提交三角形 |
| --- | --- | ---: |
| 白色光球 | grey / 1 | 220 |
| 绿色光球 | green / 6 | 220 |
| 蓝色光球 | blue / 3 | 220 |
| 紫色光球 | purple / 4 | 220 |
| 金色光球 | gold / 0 | 220 |
| 通用材料 | quest / 8 | 80 |
| 微光方块簇 | 独立模型 group 0–5 | 528 / 440 / 264 / 264 / 352 / 352（含原始内外两层） |

沿用原始顶点、三角形绕序、法线、切线及 UV，仅进行 Z-up → MC Y-up 坐标转换，不拉伸或手工重塑模型。微光六种方块簇按实体 UUID 稳定选择，重载不跳变；这是 MC 的选择策略，不声称复原 D2 金额到形状的映射。绘制遵循源模型部件索引顺序：实体壁写深度，透明壳和发光层不写深度；外壳与纹路的先后顺序随原始稀有度分组而异，不再强制全部先纹路后外壳。

用户指出微光应为类方块后，确认此前通用模型的 `glimmer / group 7` 实际导出为碎晶，不能因为 permutation 名字就将其当作最终微光掉落外观。已排除该分组。查找链为 `glimmer` 原始名称哈希 → 组件 `80C3A33A` → 三个实体引用 → 独立方块簇模型；几何预览已核对六种方块簇，其中原始分组 2/3 的名字解出为 `small_01` / `small_02`。证据在 `E:/A1/loot/glimmer-extra-source`、`glimmer-extra-parents`。没有通过给碎晶拉伸或重建方块来替换。

2026-09-30 用户反馈后修正了首版的几项错误：把反向 GBuffer 壁误当重叠部件省略；微光使用烘焙色并重复提交同一层；没有读取三维贴图的完整深度；只取静态 cbuffer，遗漏蓝/紫光球由 TFX 写入的亮度。当前恢复原始部件，独立 GLSL 消费源纹理和源采样表达式，不使用自行建模。

当前材质包括：原始表面/细节/法线输入；光球 t2 蒙版、t1 点采样噪声、t0 色阶及叠加计算；原 TFX 的 0.35 Hz 细节滚动与 0.333333 Hz 色阶偏移；微光方块材质 `80C3EA3D` 的蒙版、点采样法线、细节法线及底色/发光表达式；外层 `80A5B6C9` 的双遮罩、双色视差与完整 `80D8A478` 64³ 体积噪声。体积纹理按原始镜像寻址和三线性采样处理。

用户反馈透明度/亮度后进一步核对：

- 源材质 `0x30` 的管线位为 `0x88`，对应原版混合表 8：`ONE / INV_SRC_ALPHA`。外壳 RGB 必须预乘源 alpha，不再使用普通非预乘混合；原发光纹路最终输出 alpha 为 0，保留其加法语义，不能凭表 8 就给纹路添加遮挡。
- 纹路材质 `0x32 = 0x81`，对应 rasterizer 1 的 `CullMode=None`；恢复双面绘制。原始几何面序与法线一致，不反转绕序。
- `80A5B6D4` 是独立的材料外壳着色器：法线、表面亮度、最终 alpha 分别读取 cb0[22]、[34]、[35]，不再误套普通光球的 [21]、[33]、[34]。
- 原色纹理 `80C3A566`、`80C3A569` 为 sRGB，在线性计算前解码；法线、蒙版保持 UNORM。加入原引用 `80C3A6E0` 的六个反射面，保留原材质反射颜色、强度与乘加公式。源材质的环境照明仍用 MC 光照适配，反射不是 MC 实时场景捕获。
- 所有可见掉落共用每帧一次的 RGBA16F 缓冲，先按源混合方式合成，再做两次半分辨率辉光滤波和最终色调映射。取消逐层 clamp/gamma，取消微光独立 0.25 系数。阈值 1、曝光 1.25、辉光强度 0.45 和滤波核是明确的 MC 适配值，不标称 D2 原版后处理。根据暗处预览偏暗的反馈，曝光从 0.35 提高至 1.25，辉光从 0.12 提高至 0.45；保持源材质透明度与统一保色调映射。透明缓冲复制世界深度，实心部分深度回写；没有掉落时不执行这些后处理。

依据与回归记录：[render_state_audit.json](render_state_audit.json)、[alpha_hdr_checks.json](alpha_hdr_checks.json)；源纹理格式及六面数据在 `E:/A1/loot/texture_formats.json`、`cubemap.rgba`。

仍是 MC 适配而非原游戏逐像素还原：全局通道驱动的颜色/亮度梯度固定为原始首个值，原版环境光探针、生成/消失溶解、场景深度软交界、完整 D2 曝光/Bloom/雾化没有复原；反射使用导出的六面顶层数据，不声称恢复完整原版 LOD 链。发光不向周围方块提供动态照明。地面旋转/浮动是 MC 展示行为，不标称原版动画。没有原游戏同视角实机对照，不能把源资源核验或客户端通过称为最终原版视觉验收。

源数据保存在 `E:/A1/loot`。`tools/loot/export_source.ps1` 导出原始部件，`inspect_model.ps1` 保留模型分组证据，`export_runtime.py` 将原始几何和材质输入打包到资源目录。运行游戏无需 Charm、外部解码器或原游戏安装。

重建新增依赖：`tools/loot/audit_tfx.ps1` 提取原材质输出表达式到 `E:/A1/loot/tfx.json`；`export_volume.ps1` 提取完整三维纹理；`export_runtime.py` 委托 `export_material_runtime.py` 生成模型和材质定义。采样器原始描述在 `E:/A1/loot/material_inputs.json`。首版的静态烘焙资源不再被运行模型引用。

## 验证

- `runPatrolGameTest -PgameTests`：23/23。覆盖光等/perk 精确保存、存档恢复、满创造背包、部分堆叠拾取、归属/距离/延迟、微光恢复与晚取消事件。
- `runWalkerGameTest -PgameTests`：53/53。
- `runGameTestServer -PgameTests`：57/58；仅 `FourthBatchTests.fourPlusOneAndMixedSets` 的 `4+1` 失败，与 [此前记录](../AMMO_VALIDATION_2026-09-23.md) 相同。本轮未修改对应护甲身份校验和该测试。三组日志：`build/loot-regression.log`。
- 本次仅改客户端资产/渲染，未重复运行上述完整服务端套件；上述结果属于首次掉落系统实现。
- 本次 `runLootClientSmoke -PgameTests`：十二个模型变体与新着色器加载、七种掉落角色通过 HDR 缓冲渲染；窗口缩放后缓冲尺寸匹配；资源包重载后重新渲染；真实 E 输入、喷射、满包保留、微光碰撞入账及原装备 roll 不变。日志 `build/loot-alpha-client.log`。六种微光网格均核对源数据，游戏截图呈现选中的一种，不声称六种均做游戏内截图验收。
- `check_materials.py`：逐顶点/法线/UV/三角形核对源数据；GPU 方块微光线性表达式误差小于 0.0013，三维镜像/插值误差小于 0.00078。`check_alpha_hdr.py` 验证源混合位、双面位、材料参数槽，以及半浮点缓冲保留大于 1 的亮度并在最终合成中保留色相。
- 截图：`loot-native-dark.png`、`loot-native-lit.png`、`loot-material-glimmer-close.png`、`loot-chest-ejection.png`、`loot-depth-resized.png`、`loot-resource-reload.png`，位于 `build/ghost-client-smoke/screenshots`。已查看石墙遮挡截图：材料/微光没有穿墙，左侧未遮挡光球保持可见。仅使用隔离世界 `build/ghost-client-smoke/saves/ghost-preview`。

未验证两台真实客户端联机、第三方自动拾取/背包模组、Iris/Photon、实体密集场景性能。原版装备显示、原版拾取钩子和漏斗路径保持现有接口，不把保留接口表述为所有 MOD 兼容验收。

## 构建

通过 `scripts/build-windows.ps1 -Tasks build` 生成正式 JAR，不启用 gameTests 源集。构建与资源完整性检查见 [build_verification.json](build_verification.json)。

## 2026-09-30：Iris 光影下战利品不可见

核对本机 Iris NeoForge `1.8.14-beta.1+mc1.21.1` 实际字节码：默认 `allowUnknownShaders=false` 时，世界管线会跳过不属于 Iris 的自定义 ShaderInstance；原先 `AFTER_PARTICLES` 向主画面合成的颜色也可能被光影最终输出覆盖。问题在执行阶段与帧缓冲归属，不是源模型缺失，不能靠增大亮度修复。

光影启用时，将源材质的浮点累积与辉光合成整体推迟到 `AFTER_LEVEL`。NeoForge 在 `GameRenderer` 中于 `LevelRenderer.renderLevel` 返回后派发该事件，此时 Iris 已完成世界最终输出，且尚未清除第一人称手持层深度。明确恢复事件提供的世界观察／投影矩阵，复制世界深度、绘制原始模型和透明材质，再将结果合成到最终画面；完成后恢复矩阵、shader、纹理和渲染状态。Iris 阴影遍历不收集重复绘制。无光影仍在 `AFTER_PARTICLES` 执行。

不修改用户 `allowUnknownShaders`，不换成替代模型或静态烘焙贴图。原有源透明通道、RGBA16F 累积、曝光和辉光参数保持。作为光影最终输出之后的合成，战利品不再经过该光影包的色调映射／景深／体积雾；这是当前兼容边界，不声称完整参与光影包全部后处理。

隔离实例 `build/loot-shader-smoke` 使用本机 Iris／Sodium，分别启用 Photon `1.3a` 与 Complementary Unbound `5.7.1`，保持 `allowUnknownShaders=false`。两者均通过七种掉落角色、E 奖励箱喷射、满包保留、微光碰撞入账、原装备 roll 保持、窗口缩放和资源重载。日志：`build/loot-iris-photon.log`、`build/loot-iris-complementary.log`。实际截图已确认光球、四棱锥和微光方块可见，石墙正确遮挡；Photon 截图在 `build/loot-shader-smoke/photon-captures`，Complementary 在该实例 `screenshots`。

`LootClientSmoke` 增加实际帧缓冲像素检查：近景的光球、材料、微光所在三个区域分别必须有可见亮像素，避免“绘制方法执行过”被误判为输出可见。该检查已在 Complementary 客户端运行通过。未逐个验收用户目录中的全部光影包、Colorwheel 扩展组合、两台客户端联机或海量掉落性能。

完整无光影回归位于 `build/ghost-loot-fixes-client.log`，三个区域像素数 `[11315, 5443, 16005]`；Complementary 像素数 `[9334, 3160, 15571]` 位于 `build/ghost-loot-client-regression.log`。后一个组合启动曾因另一客户端并发打开同一测试世界而中止该客户端，不能用该次 Gradle 最终状态作为整组通过证据；其光影客户端已独立完成全部检查。已为相关任务增加串行依赖，后续完整串行回归成功。
