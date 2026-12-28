# 当前独立接入流程（2026-12-18）

完整 MC 动作求值、组装和安装已通过独立的 `current_weapon_motion.py`、
`assemble_current_weapon.py`、`package_current_weapon.py` 接通。材质和声音分别由
`bind_current_materials.py`、`bind_current_weapon_audio.py` 提供。刀剑沿用身体动作和专用打包路径。

`source_export_guards.py` 的旧工作台 source/direct 限制仅针对这些入口。
独立动作后端默认绑定 245048 的指令与摘要，245298 新素材仍需核对兼容证据。
不能只修改版本常量来绕过校验。下面 2026-10-11 的记录保留为历史阶段说明。

当前安装器会在跨进程锁内解析目标共享表，验证引用纹理，准备全部候选文件和旧内容，
再提交。可捕获的提交失败会恢复已写文件并保留事务记录。进程被强制终止或断电时，
应根据安装备份目录中的 transaction.json 恢复，文件系统不提供整批原子替换。

# 历史可用范围（2026-10-11）

旧 batch、山巅专用动作/组装/安装、家族动作重建和旧采样预览已停用（PIPE-01）。
全新、续跑、批量、HTTP、直接 Python 调用遵循同一限制，旧报告不能恢复安装权限。
`source/source_actions/source_runtime/source_package/direct` 仍受 PIPE-02 限制：完整混合、
辅助流和组合契约尚未接通，不能重用 SK2999 兼容缓存或历史整枪包继续转换和安装。
`decode_latest.py` 的旧兼容实现已移除；新 `current_pose_decoder.py` 已接当前独立
codec 和当前原指令 DC9D80 骨架数学，只输出明确标记的 primary 数据，不解锁整枪安装。
原始资源提取、源关系分析、静态模型、材质与准星工具仍保留；既有模型、动画、用户手改
及导入来源保留为历史，不作为当前转换正确性对照。详细入口与验证见
[本次停用回执](../../docs/WEAPON_PIPELINE_RETIREMENT_2026-10-11.md)。

当前主通道入口需先用现行 `read_tags.ps1` 从本机当前包新提取 clip、rig 和 skeleton，
再运行下列命令；`raw`、提取回执和标签均填写本次实际结果，输出目录必须全新。

```powershell
python tools/weapon_pipeline/current_pose_decoder.py --raw <本次raw目录> --rig <自有rig标签> --skeleton <自有skeleton标签> --extraction-receipt <本次extraction回执> --clips <片段标签> --output <全新输出目录> --samples-per-frame 2
```

时间保留源frame，不猜FPS；非完整S/R/T、不同有序group、未知类型、加法组合和
越界时间会拒绝。辅助流只登记为未应用，输出名为 `.current_primary.npz`，不作为
旧 `.npz` 缓存或完整动作包。既有模型、动画、用户手改文件不被重导。

可加 `--include-named-channels`，将当前原 `51A9D0` 名称绑定及 `60F270 / 60DD60 / 60F770`
支持的源标量/vec4 同时解入独立 `.current_primary_named.npz`。每点执行原指令与独立数学、
两组输出/请求padding毒值核验。不把名称哈希猜成骨骼、ADS、firing或draw；未支持的格式拒绝。
这项具名源通道解码仍不解锁完整混合、辅助pose组合或整枪安装。

以下为历史说明和命令记录；其中“可直出/可安装”及旧 buildid 不代表当前能力或当前版本。

# 当前执行约束（2026-10-09）

仅使用最新版命运2资源。旧 `batch.py`、山巅专用 rebuild/install、旧 grenade 包及
native/actions/audio 家族重建入口已停用，空目录也不会放行；旧导出产物不再作为
正确性对照。工作台使用 `source → source_runtime → source_package` 或 `direct`。
历史命令保留供追溯，不能照旧执行。现行 source 链中残留的 SK2999 兼容采样依赖
仍须迁出，不得把它标成“最新版可执行程序验证”。详细余项见
`docs/WEAPON_REPAIR_BACKLOG_2026-10-08.md`。

# 命运 2 武器导出与转换工具

当前样本：**经典熔炉版山巅**，inventory hash `3993415705`。
读取本机 `DESTINY2_LATEST` 资源，已核对 Steam 本地 build `24238629`。
这不等同于已核实公开发行版本是最新版本。

## 火箭发射器与拆分伤害接入（2026-10-04）

管家 RS/2 已安装并通过客户端基础战斗测试，绿色武器累计 **27/37**。
交付 JAR SHA256：`7cea2c685a83928adb25f3db55a31dd054741b8faaddc3d30641bff71b65208e`。
109 项 Python 测试、12 组新旧准星 GPU 对照、4 项服务器测试通过。

重弹火箭发射器（API subtype 10 / ammo 3）可进入同一源玩家转换流程；
界面和队列共享能力判断，不绕过自己的动作、枪口、材质、声音和资源完整性检查。
弹体沿当前模型的 `b_ammo` 取得，复用服务器权威的实体爆炸弹道和当前武器贴图。
历史实体及资源后缀仍叫 `mountaintop_grenade` / `_grenade`，它们是兼容名称，
不代表复制山巅弹体。原版部件缺失或归属不清仍阻止打包。

`rarity_damage.py` 在当前原始分组同时提供 `impact_damage_column` 和
`detonation_damage_column` 时分别换算直击／爆炸伤害；缺少任一基数、分组未绑定
或有阻塞时保留现有数值，不从总伤害猜测拆分比例，也不重复应用倍率。
火箭当前使用 MC 直线碰炸适配（60 格/秒、5 秒寿命、3.5 格范围），不是原版
推进及爆炸形状程序。原版飞行／命中特效和音频调度仍有缺口，不能视为完整还原。
声音转换不再强制存在独立环境尾音：仅当本枪本地／远端射击的实际引用树
完整、可发声且无需环境输入时允许尾音列表为空；外部节点未解析、未知开关和
循环仍拒绝。证据限定于该射击事件，不等于已还原原引擎混响。
最终交付及游戏验证结果记录在 `build/uncommon-rocket-delivery-20261004/`。
相机支持原版近零角度的全局默认继承（SK2999 `CBCA60 → 12D5300`），
以及已选瞄具的非负角度覆盖。全局默认角度尚未解出时使用 MC 手持默认视场
70 度，报告明确列出兼容值及受影响的腰射／瞄准通道，不冒充原版默认角度。
原版准星像素程序 `80CF6833` 的 RGB 线性颜色映射、蓝通道透明度、
低覆盖度丢弃和 ADS 控制曲线已加入同一材质转换器；按字节码身份选择规则，
共享贴图不重烘焙、不按武器名称分支。远端换弹同时支持命名事件和动画中的
直接 hash64 声音引用，沿本枪原始资源解析，不再漏掉后一类时间标记。

以下是上一批的历史交付记录。

## 霰弹枪通用接入与新式属性输入（2026-10-04，后续更新）

工作台允许特殊弹药霰弹枪进入公共流程。`source_shot_pattern.py` 从每把武器
声明的 `barrel/8080BD8B`，沿相对指针读取 `8080848E` 散布结构与
`80808490` 分布数组；总数必须等于各组数量之和。没有自己的源结构、类型不符、
双轴角度不同或数量矛盾均拒绝装配，不使用霰弹枪类别默认弹丸数。
携手源结构为 12 颗、分组 1+4+7。MC 保留现有均匀圆盘采样；原版分布权重和
随机采样算法未恢复，`native_sampling_verified=false`，不能视为散布完全还原。

`native_translation_inputs.json` 记录同一最新 `80802BDF` 表格式的原始属性索引
声明证据，含组件、类型、源摘要和表偏移。仅至少两个不同类型声明一致的索引
可用于无调试名称的表；未知格式仍不绑定，当前武器的命名声明与索引冲突时报错。
复用的是格式定义，曲线样本、初始插槽加成和原始投资值仍来自当前武器。
原始 `standard_rof_channel` / `standard_burst_count_channel` 可接入现有玩法检查。
四个枪管射速通道和四个连发计数通道均为直接赋值、无后续覆盖且计数为 1 时，
使用自身源射速生成 MC RPM（整数量化），不因 API 显示值的取整或未计入初始
弹匣加成而拒绝。复杂运算或多次写入仍不套用此规则。
霰弹整发 `damage_channel` 还须与枪管弹丸数及源程序的每弹伤害除数一致，才可
生成 `damage_per_shot_column`。按用户稀有度规则换算整发伤害，Java 发射时只
均分一次；不把整发伤害误标为每弹伤害，也不冒充原版 PvE/PvP 响应公式。

资源检查按实际装填方式检查。逐发装填要求源前段、循环段与客户端/服务器相同
的补弹配置；有退出动作时检查该动作，否则退出时长必须为零。
不强制生成不存在的 reload_empty/reload_tactical。失败的 source_package
现在可用 `--resume-package` 复用同一次已完成转换，保留失败产物。

携手已通过服务器实体弹丸/单发耗弹检查和客户端 `segmented` 动作检查
（原版前段、循环、射击及 6 次独立补弹）。视觉还原和完整原版公式仍未验收。

本批最终接入携手、德·头脑 II、德·森林 II；每把保留 19 段原始片段及 2K
颜色／法线／LabPBR 材质图集，分别验证 6、7、5 次逐发装填。106 项 Python
检查、33 把枪的服务器实体弹丸检查和三把新枪客户端动作检查通过。
绿色武器当前为 26/37，剩余 11 把未接入，未宣称全量完成。
最终 JAR、资源内容和部署摘要见 `build/uncommon-shotgun-delivery-20261004/`。
全新转换现在先提取玩法分组与装填常量，再生成动作调度，避免依赖旧任务已存在的缓存。

## 新式属性通道求值（2026-10-04，前阶段记录）

后续补齐：`source_translation_program.py` 读取此前漏掉的分组 `+16` 标量记录
（`80802BE7`，112 字节）与 `+32` 多输入／输出记录（`80802BE2`，40 字节）。
两段按源 order 合并，保留全部目标标识、操作数字段、原始运算码（包括 258）及
表列消费者。`source_gameplay.inspect()` 输出所选组件的 `selected_program`，
并保留源摘要；全局 runtime_logic 为空不再被当作分组也没有运算程序。
另解出全局与分组原始属性覆盖数组 `80802AD8`。同一索引覆盖值确定时可直接
驱动通道，两个范围冲突时保持未解析，尚未声称原版覆盖优先级已恢复。

当前 28 份源资源检查中，26 份能选中分组并读取程序；另 2 份没有选中分组，
不计作成功。携手为 67+3 条记录，春分时节为 80+6 条。
证据见 `build/source-channel-program-20261004/audit.json` 及同目录两份完整源报告。
运算码执行含义、目标接口映射和 MC 发射配置接入仍未完成；程序报告明确保留
`operation_semantics_verified=false`、`runtime_installed=false`。

`source_gameplay.inspect()` 增加 `channel_evaluation` 和
`unresolved_channel_inputs`。求值沿当前武器所选翻译组的通道句柄进行，
仅使用同一组件、同一分组内已命名属性表提供的输入绑定；整列相同的原始常量
无需属性输入。未知输入不会用 API 显示值反推，也不会从别的武器继承索引含义。
报告保留源摘要、通道成员、绑定偏移、表偏移、输入索引及求值状态。

当前实物资源检查：携手的 `inv_channel` 可由自身 inventory 表求得 32，
`standard_burst_count_channel` 为常量 1；春分时节的 `standard_rof_channel`
为常量 1.25。它们只是源通道值：尚未证明的弹丸数、蓄力及发射时序不会因此
被标为已接入，`channel_evaluation` 不直接写入 MC 枪械字段。
本次没有新增武器安装或发布 JAR，绿色武器安装数量仍为 23/37。

## 原始摄像机参数接入（2026-10-02，视觉还原未完成）

`source_camera.py` 沿武器组件自己的 BScript 类型声明读取
`first_person_render_fov`、`aim_down_sights_render_fov`、
`aim_down_sights_dolly_zoom_distance` 和 9 路 ADS 曲线，保留成员偏移和源摘要。
装配器输出 `native/<id>_camera.json` 与 display 的 `native_hand_fov`；
Java 运行时独立处理手持模型投影和 API 世界倍率。没有该字段的旧枪包保留原行为。
原始值为 16:9 参考水平弧度，MC 使用换算后的垂直角。旧版程序 `12D6520` 与 `11D7890`
已离线执行验证该换算；`audit_native_camera_math.py` 保留可重跑的原指令检查。
hip 的 0 值作为默认值标记处理，当前继承 MC 的 70°，并非解出的原版默认角度。
过渡以 MC 开镜进度作为输入，读取每把武器自己的第 3 路 `m_first_person_zoom_curve`，
先插值源角度再换算投影；不再对正切倒数插值。非空函数覆盖会报错，不静默使用曲线。

12 把现有资源的声明值分为约 50°（榴弹）、35°（斥候）、72°（手炮/手枪），
实际按类型声明读取，不按分类或武器 ID 写死这些数值。相应 MC 垂直角约为 29.39°、20.11°、44.46°。
山巅、守夜人及 Mos Ultima II 的真实客户端测试已确认独立 FOV 参数生效。
这不是画面还原验收：山巅镜圈占比仍明显不足，守夜人眼距/镜内圆环问题仍存在。

`source_scope.py` 另沿所选实体组件 `80802B93` 的实例表读取
`iron_sight` / `aim_down_sights_focus` 提供器默认值，报告在 camera 文件中。
它们与武器默认 socket 不同，但最终空间合成及 provider mode 语义未恢复，
因此不自动替换眼点，也不把 focus 当摄像机。多瞄具默认值冲突会单独报告，
不会按数组首项猜选装瞄具。当前 `native_camera_program_recovered` 和
`visual_parity_verified` 都保持 false。

## 全新转换与独立资源目录（工作台 0.10）

工作台新增「全新转换、安装并 Build」。与旧分阶段流程不同，这个入口不复制历史
旧的完整转换目录，每次都从本地游戏包重新提取。只有源字节、骨架、解码器、后端及采样密度完全一致时才复用原始采样。
当前公共入口支持六类主弹药直射武器（含源连发参数齐全的脉冲步枪）与榴弹的源玩家动作转换；榴弹的玩家动作不再受 GL02 机构匹配限制，弹体网格归属仍单独检查。多分组奔跑层的选择/混合等未支持结构会在烘焙前报告失败，并不保证这些类型的每把武器都能整枪直出。2K 材质图集、原始准星表达式与全稀有度批处理的当前说明见 `../weapon_workbench/README.md`；以下旧版本内容作为历史记录保留。

不启动 HTTP 服务也可使用同一执行路径：

```powershell
python -m tools.weapon_workbench.direct 1946491241 --catalog build/weapon-workbench-v08/catalog.sqlite3
```

可用 `--settings paths.json` 指定工作台现有路径设置，`--state` 指定新的隔离任务目录。
若当前 run 在装配、安装或 Build 阶段失败，可给出它的 `--state` 并增加 `--resume-package`。
仅允许续跑该隔离状态中的唯一失败直出任务；不借用其他 run 的成品，旧装配尝试保留在原处。
目录数据库仅作只读输入；用工作台同步 API 后可换成更新的数据库。
输出为该武器新 run 下的 `resourcepack/` 文件夹（无压缩包）、Blockbench 预览和
`direct_export_report.json`。文件夹包括独立物品注册、模型、动作、原始选择器/Java 调度配置、
音效、LabPBR、弹体、API 数据/已实现 perk 池和 ADS 准星。相同准星贴图按内容只保存一份。

`direct_package.py` 在空目录中组装并检查客户端/服务器配置、骨骼挂点、必需动画、
声音事件/OGG、纹理及共享准星引用；不会从 MOD 已安装的旧武器补齐缺失文件。
通过后生成文件 SHA256 清单，安装前再次核验，备份修改文件并合并共享注册表。
写入失败会回滚已触及的文件；Build 失败保留安装备份和失败日志，不更新 latest。

`resource_closed` 仅表示该资源目录引用闭合。`complete_conversion` 与 `game_acceptance`
分别表示原版功能覆盖和实际游戏验收，不能由 Build 成功推断。
perk 元数据与槽位会接入，perk 效果按当前范围留待后续批量实现，不作为直出阻塞。
hip/sprint 准星按本次实际解析结果报告；已恢复原始图形表达式的动态准星仍使用显式 MC bloom 输入，
不能视作原版动态输入程序已完整解码。RTPC/DSP、弹体 VFX 和实际游戏验收仍须分别报告覆盖情况。
成功提取但没有武器自有 Reticle 表面的武器，不强制安装不存在的 ADS 网格；报告标记
`no_weapon_owned_reticle_surfaces`，这不表示原版 HUD 绑定已完成。提取报错、来源摘要不符或
存在未支持的 Reticle 表面仍会阻止安装。

本次空目录重建发现旧奔跑组合调用与解码器保护不兼容：`80A8A109` 的 `mode_raw=2`，
不能走 `decode()` 的完整姿态接口。现在通过显式指定缺失通道基准的 `decode_controls()`
读取层控制量，再由已声明的共享握持适配规则组合并求骨骼；没有取消完整姿态入口的保护。
`perk_pools.py` 也取消了“取前五个 socket 依次分列”，改用 API plug category 与源 socket
顺序确定列，保留 origin 和 initial plug；没有已注册 inventory hash 的效果仍报告未实现。

## 通用枪口发射（2026-09-30）

实际客户端复现了旧算法的问题：将手部投影的 NDC 深度直接反投影到世界，
开启 Iris 的现有测试环境中会把山巅约 1.82 格的枪口压缩到眼前 0.11 格。
`ProjectileMuzzleProjection` 现在只用投影匹配屏幕 X/Y，并保留骨骼实际视空间深度。
不修改枪械模型、源动画，也不按武器名字修偏移。

`GunItem` 的普通实体子弹（含霰弹所有弹丸）、射线武器和原有榴弹入口均读取最近有效渲染帧的真实枪口采样。
摄像机选择目标，碰撞从枪口开始；眼点与枪口之间的墙体、生物和屏障会先被检查。
`projectile_muzzle.hip/ads` 是可选的武器自身中性回退位置：`muzzle_anchors.py` 使用转换后挂点、缩放、源相机生成，
不把山巅的坐标作为其他枪的默认值。转换器的几何挂点仍属于 MC 装配数据，不能宣称已解码原版枪口 socket。
无有效实时采样且没有本武器回退数据时保留眼点降级，客户端会限频记录 `[WeaponMuzzle]` 原因；
第三人称正/背面视角现已从角色持枪层的最终模型矩阵采样，包含手臂姿势、模型挂点和第三人称缩放。
第三人称使用实际世界坐标换算为射手眼点相对量，不使用第一人称投影补偿；界面预览和其他玩家模型不会覆盖本地采样。
切换视角、武器、槽位或世界后不会复用不匹配的样本。

射击包绑定 gun ID、热键槽和武器实例 ID。客户端主线程按顺序发送 vanilla 位置/朝向包与射击包，
服务器仍使用其已验证的位置和视角，并拒绝换枪后延迟到达的旧包。第三人称允许低垂手臂位置，仍受 3 格范围和近墙碰撞约束。
协议版本已提升至 5，联机客户端和服务器需要更新为同一构建。

验证：5 把实际枪（山巅、真言者、烈日弹丸、甜蜜生意、心灵操控师），90 个第一人称/第三人称正背面、腰射/瞄准、朝向/俯仰/FOV 客户端采样；
720 个投影用例包含手部深度压缩和不同枪长；24 项服务器 GameTest 覆盖普通枪弹/霰弹出生位置与近墙阻挡、射线命中、榴弹行为、包编解码和延迟换枪保护。
真实客户端到本地服务器已通过 5 把枪 x 2 种投影模式的射击包与弹体出生位置检查（15 次开火，含第三人称正背面）。
客户端试验使用现有一次性预览世界，不表示已验证独立服务器延迟或全部光影包；
远端旁观者看到的第三人称枪身与射手第一人称枪身比例不同，其显示补偿尚未接入。

## 已生成的实际文件

输出根目录：`E:/A1/weapons/mountaintop`。

| 文件 | 内容 |
|---|---|
| `converted/geo_models/gun/mountaintop_geo.json` | 当前枪包 Bedrock `poly_mesh`；22493 顶点、27652 三角形、11 网格部件，保留 4 个武器骨骼 |
| `converted/textures/` | 原始材质图集和五通道染色材质烘焙；图集 4096×8192 |
| `converted/animations/mountaintop_native.animation.json` | 17 个源标签片段、707 源帧、2777 个子帧姿态；包含原始 sprint 运动层；4 个武器骨骼和左右手挂点 |
| `converted/mountaintop_native.bbmodel` | 含 mesh、嵌入贴图、全部 7 个动画及相机/展示/手部挂点的可编辑文件 |
| `converted/display/guns/mountaintop_display.json` | 当前枪包的模型、动画、贴图引用及缩放设置 |
| `converted/textures/gun/uv/` | 最终颜色、透明、发光图及 surface 配置，供当前枪包使用 |
| `converted/assembly_report.json` | 相机/手部校准、准星及枪身发光件的原始材质来源和适配边界 |
| `converted/animations/mountaintop_native.animation.provenance.json` | 数据来源、兼容后端、帧率假设和坐标往返误差 |
| `converted/sounds/native/` | 12 个关联资源组中的 126 个 OGG；含共享资源，不是 126 个已确认的山巅专属事件 |
| `converted/audio_report.json` | WEM/OGG 校验值、时长与原始事件分组 |
| `review/mountaintop_source_review.blend` | 原始几何及染色材质检查场景 |
| `review/80A8A126/` | 原始换弹片段的 6 帧第一人称检查图；不包含手部 IK |

Java 适配器位于 MOD 的 `client/animation/statemachine/`：
`NativeWeaponGunAnimationStateMachine.java` 和 `NativeWeaponActionPolicy.java`。
注册 ID：`destiny2_gunpack:native_weapon_state_machine`。
它用 Minecraft 输入驱动导入动画，支持射击重触发、换弹取消、收枪保持、动作结束混合回待机。
它不是命运 2 的原版状态程序，也没有把未确认动作冒充为 `shoot`、`draw` 等角色。

## 执行

需要 PowerShell 7、现有 Charm、vgmstream，以及带 Pillow/numpy/scipy/unicorn/capstone 的 Python。
OGG 编码使用配置中的独立 soundfile 依赖目录。所有路径可在清单中修改。
本地独立依赖目录也可放 scipy；批处理会将 `python_dependencies` 传入子进程。
染色烘焙仍是独立的 Blender 阶段；已有 `bake_report.json` 时批处理会组装材质和挂点并导出 BB 文件。

```powershell
$py = 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe'
& $py E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/batch.py E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/mountaintop.json --assets-only
```

已有源文件时增加 `--skip-extract`。退出码：0 表示请求的资源阶段完成，1 表示阶段执行失败，2 表示仍不满足完整武器要求。
`--assets-only` 的 0 **不表示可玩武器完成**。此工具当前只向 staging 输出，不自动安装游戏资源或生成压缩包。

`weapons` 数组支持批量条目。模型按各条目的 inventory hash 导出，禁止错用同名 BRAVE 外观。
`native_preview` 是每把武器显式指定的原始骨架和片段；不能把山巅的标签复制给另一把武器。
未提供它时仅导出模型及关联音效。新版标签可能随游戏更新改变，必须重新解析。

## 动画后端的实际边界

新版 `80808BE0` 的帧/骨骼/控制数头在 `0x140`；它与旧版 `0x13C` 不同。
`decode_latest.py` 读取最新容器和控制骨架，再调用本地恢复的 **SK2999 原生 x64 兼容后端**。
没有手编动作，也没有把旧版山巅动画数据当新版资源。
但尚未对照新版可执行程序验证动态运算一致性，因此产物标记为兼容预览。

`export_animations.py` 按骨骼哈希匹配武器与第一人称骨架，去除原始 camera_control 变换，
处理原生绑定旋转与当前枪包的平移 Y 翻转、XYZ 欧拉旋转和父子轴心。
缺失的绝对通道使用原控制骨架默认姿态，避免无枪管通道的片段把铰链归零。
`80A8A128` 的内部绑定轴心与本枪不符，已隔离；骨骼数量相同不能证明绑定相同。
17 个片段共有 707 源帧。每个源帧区间由兼容后端采样 4 次，共 2777 个姿态。既有 BB 保留，新增运动层先输出到运行 JSON；下方 BB 的 16 段加载验证是此前记录。
换弹旋转采用连续的等价欧拉角分支，不手编曲线或把下折动作抹平。
位移、旋转、缩放导出为最多两位小数，极小值及负零写为 0；时间保留 7 位以免合并子帧。
BB 字符串始终使用十进制：真实 Blockbench 会把 `-7e-07` 等表达式误读成约 `-7`，造成抖动。
主动画 JSON 使用数值常量；MOD 解析器也支持有限的常数数字字符串，不执行任意 Molang。
这验证格式/坐标转换，不能证明原版 IK 或动作选择。
30 FPS 是显式预览设置；尚未恢复原版状态机的动作播放速度。
子帧采样之间仍由目标播放器线性插值，未声称与原生连续求值完全一致。

## 本轮模型修正

已添加 `idle_view`、`iron_view`、`camera`、`fixed`、`ground`、左右手骨骼及 `_pos` 渲染挂点。
`lefthand_pos` / `righthand_pos` 各带一个与现有枪械相同的 4×12×4 手臂预览方块；
BB 中用两种纯色区分左右手，并随已有腕骨动画运动。游戏功能渲染器会用玩家手臂替换这些方块。
山巅清单 `model_scale: 38` 表示原模型坐标乘 38；枪体长度约 29.6336 BB 单位。
顶点、轴心、相机、挂点和原始动画位移使用同一比例；标准手臂方块不跟随放大。
MC 手臂尺寸和 hand_pos 安装方式沿用枪包；左右 hand pivot 改为接触端点 (-6,20,0)/(6,20,0)，两个 hand_pos 为 (0,8,0)。
动画按标准手臂的末端平面中心重定向到原始握持挂点，包含旋转绕固定 pivot 引起的位移，不能仅缩放旧位移关键帧。
手部位置跟随原始握持挂点 23/24，旋转来自腕骨 21/22，并应用 Minecraft 刚性手臂安装校准；没有导出原版手指 IK。
准星来自 `80CF79CD` 的 RGB 掩码图和 `80CF79CE` 材质；RGB 是颜色区域掩码，不能作为成品颜色。
其 TFX 用常量 12/13 的插值写入 `cb0[13]`。静态 ADS 使用源常量 12 和可见增益 1，
恢复中心刻线；没有把初始值为零的 cbuffer 当作最终材质。目标响应色、环境反射仍未移植。
TFX 指令语义参考 [Alkahest 原始实现](https://github.com/cohaereo/alkahest/blob/main/crates/render/src/tfx/expression_vm/interpreter.rs)，具体常量来自本机资源。
`80D085CB` 第 15 部件是枪身发光件，其 `80A6832B` 贴图单独映射并保留发光；不再误标为瞄准镜准星。

## 未完成项

- 原版切换时序、额外换弹条件、共享待机/举枪/收枪的骨架适配。射击及换弹分支已从资源表定位，见下文；原片段仍保留原标签名。
- 手部挂点的 Minecraft 实机验收，以及原版手指和外部 IK。
- 射击音效层、随机变体及换弹事件的触发时间；未把未命名共享音效组随便绑定为开火声。
- 镜片环境反射、目标高亮和动态颜色输入；已提供源图案的静态发光准星。
- 后瞄具 293 个无效细节 UV 顶点；检查材质临时使用主 UV，原始导出不覆盖。
- 武器数据/物品/弹体接入和 Minecraft 实机检查。

因此当前不是完整、可玩的山巅，也不是已经完成的全自动武器制作器。
安装检查要求五个必需动作有非空曲线、存在模型骨骼、对应源文件和选择证据。
不会使用默认步枪动作、空动画或单帧占位来通过检查。

## 检查

```powershell
& $py E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/test_pipeline.py
```

11 项检查已通过，覆盖源几何/尺度、曲线、音频、动作策略、缺失通道默认姿态、
欧拉角分支、两位小数、相机/手部挂点和准星中心颜色。
真实 Blockbench 5.2.1 加载 11 个网格、2 个手臂方块、31 个组、4096×8192 贴图及 16 个动画，
验证 5432 个世界骨骼姿态及 2716 个手部接触点位置。38 倍两位小数版相对源采样的最大位置偏差 0.009874 模型单位，
最大旋转矩阵分量偏差 0.000246；不能把舍入后的误差写成解码本身的误差。
手部接触点最大偏差 0.005000 BB 单位。
检查图 `idle_view_blockbench.png`、`iron_view_blockbench.png` 使用相机挂点；
`iron_detail_blockbench.png` 仅为缩小 FOV 的材质检查图，不是游戏瞄准倍率。
实际 MOD 反序列化器定向 javac 编译通过，145800 个输出数值读取一致。
本轮完整 Gradle 构建被本机 Windows loopback / UnixDomainSockets 错误阻断；未进行 Minecraft 实机验证。

## 原始动作选择资源解码

`decode_action_selectors.py` 读取最新 `80802612` 选择表、48 字节动画库行、36 字节条件节点和类型父链。
默认读取本次玩家资源；可通过 `--selector`、`--bank`、`--registry`、`--output` 指定其他已提取资源。
`--action` 和 `--context` 支持显式输入求值；未知或缺失输入保持未解决。
`report_mountaintop_actions.py` 汇总三套动作表与两套层资源，并核对源 SHA256。
源提取标签因版本而变，未把这些山巅标签当作所有武器共用的自动发现规则。

本次已读取 251 个动作入口。经典山巅的类型 `grenade_launcher_2` 继承普通射击 `80A8A133`；
`80A8A125` 是 `grenade_launcher_2_burst` 分支，其首帧转换参考不等于待机。
`126` / `136` 是额外维度条件下的换弹分支，`reload_full` 与 `reload_empty` 共用选择器。
`127` 来自 `progressive` 层；`12C` 对应名称未解出的入口 `2D375B36`。
独立枪体表使用 `80A8B718` 待机/射击以及 `80A8B71A` 换弹，需要正确组合枪体与手臂资源。
这不构成完整原版状态机，也没有自动更改 Java 绑定或现有 BB 曲线。

证据与七段动画说明：`E:/A1/weapons/mountaintop/animation_research/ACTION_DECODING.md`。
`python tools/weapon_pipeline/test_action_selectors.py` 运行新增的 9 项真实资源解码检查。

## 当前原始动作 Java 接入

新增 `complete_mountaintop_motion.py` 与 `bind_mountaintop_actions.py`，已接入山巅批处理清单。
`MountaintopSourceStateMachine` 读取 `NativeActionSelector` 的原始条件树、父链和权重，注册为 `destiny2_gunpack:mountaintop_source_state_machine`。
17 段 native 动画及 12 个兼容别名输出到 `mountaintop.animation.json`，显示配置已绑定；武器通过下面的安装步骤接入。
Java 原始选择的 1492 组对照通过，受控 MC 输入的状态切换测试通过；原版调度时序尚未完整恢复，过渡为显式 MC 参数。
冲刺使用原始 109 静态持枪基准与层资源 `80C3E6AE` 的 111 动态曲线合成；112 进入后转入 111，以玩家实际移动距离驱动相位，停跑进入 0F1。`mc_sprint_cycle_distance` 默认 2，是 MC 适配参数。已验证无光影及 Iris/Photon 实际移动与停跑；详见 `docs/MOUNTAINTOP_RUNTIME_FIXES_2026-09-29.md`。

### 共享动作衔接修正

公共控制结构一致不等于共享持枪姿态一致。共享动画现以原始持枪基准转换相对控制运动，再应用到山巅原始换弹持枪姿态；落地使用其收尾中性姿态作为参考。没有新增手编运动，源控制相对变换逐样本检查通过。
`lefthand_pos` / `righthand_pos` 是 MC 肩部挂点；hand 控制点跟随握持接触点。新增 `test_shared_base_pose.py` 检查跨动作衔接，避免只验证导出到错误输入的往返一致性。详细结果见 `animation_research/hold_alignment_report.json`。


## Source audio binding
`bind_mountaintop_audio.py ROOT --wwiser PATH/wwiser.py --vgmstream PATH/vgmstream-cli.exe`
reads the typed source clip event array and Wwise HIRC media graph, writes native/alias
sound_effects, preserves model/bone keys, and patches BB sound preview keys. The batch
manifest runs this after action binding. Requires soundfile and bnnm/wwiser (the exact
Git revision is recorded in audio_binding_report.json). Missing source banks/media are
extracted read-only through charm_bridge. Current asset profile is classic Mountaintop.
`--install-audio ASSETS/destiny2_gunpack` merges only the weapon's event definitions,
OGG files and animation resource into the MOD. It does not register a weapon item.
The first-person shot uses the verified gl_field_forged attached body branch; dry fire
uses pw_empty. Layered/environment containers are never flattened into random clips.
The export includes original indoor/outdoor tails (two simultaneous local layers and
one remote layer each), two remote shot-body layers, five timed remote reload events,
and projectile-associated flight/impact media. Remote/projectile OGG files are mono.
Minecraft enclosure rays choose the environment. Wwise DSP/RTPC and remote draw timing
are not reproduced. Projectile transient media are MC impact bindings; original VFX
dispatch was not decoded, and the continuous B91C branch is deliberately not a one-shot.
GunSoundInstance now uses the configured ordinary sound event when available; the
legacy generic-event fallback remains. Absent optional action sounds are silent.
Run VerifyWeaponAudio with the actual compiled mod classes to check JSON loading,
exact marker boundaries, wrap past the final sound marker, loop zero and paused time.

## Minecraft 安装、环境音和榴弹实体

先执行上面的 `bind_mountaintop_audio.py ROOT --install-audio ASSETS/destiny2_gunpack`，
再执行 `python tools/weapon_pipeline/install_mountaintop.py E:/A1/weapons/mountaintop src/main/resources`。
安装脚本复制该武器的模型、材质、动作和选择器，建立双方枪包数据、物品索引、语言与独立榴弹网格；不生成压缩包。
山巅已注册为 `destiny2mod:mountaintop_gun`，可在创造物品栏或 `/give @s destiny2mod:mountaintop_gun` 获取。

`MountaintopAudio` 用射手位置的 5 条 12 格碰撞射线选择室内/室外；顶上有遮挡且至少 3 条命中为室内。
远端换弹使用服务器时长缩放原版 5 个声音时点；手动/自动换弹共用一次广播。
取消、切枪、射击、实体卸载后停止；远端消息不触发本地第一人称动画。
协议升为 2，客户端和服务端应使用同一构建。声音随射手移动更新位置与距离衰减。

`MountaintopGrenade` 使用原始 `mesh_80d06802_0_2` 的 922 顶点网格及 UV，消除 Bedrock 根节点的 24 像素偏移。
服务器沿每 tick 完整线段检测方块/实体，碰撞立即引爆，只结算一次直接+范围伤害；墙体遮挡爆炸，不破坏地形。
保留发射时武器快照、perk 命中入口、队友/PvP 检查、寿命、区块边界及自伤减免/爆炸跳跃。
60 格/秒、3.5 格范围、8 直接+16 范围伤害等是 MC 平衡配置，非原版解出的常数。
飞行/爆炸使用相关原版音频；烟迹和爆炸粒子为 MC 表现，未移植原版 VFX 程序。
直线高速和爆炸跳跃的玩法依据：
https://www.bungie.net/7/en/News/article/dev_insight_brave_arsenal

定向 javac 编译、VerifyWeaponAudio 和 VerifyMountaintopIntegration 已通过。
后者实际加载 GunData 和 BedrockModel，检查直接/范围/自伤/PvP/距离衰减及环境声音引用。
`./scripts/build-windows.ps1 -Tasks runMountaintopGameTest,-PgameTests` 运行 5 项服务器测试：高速碰撞、墙体遮挡/地形保护、直线飞行/寿命、API 物品/perk 配置、粘性榴弹近敌引爆。
5 项测试已在真实 NeoForge GameTestServer 通过。双客户端试听与客户端视觉验收仍未进行。

## API 物品元数据与构建

`import_mountaintop_inventory.py E:/A1/weapons/mountaintop` 从实时 Bungie Manifest API 解析经典版 `3993415705`。
需 Pillow；本机使用 bundled Python 并设置 `PYTHONPATH=build/weapon-tools/python`。
读取英语/简中 InventoryItem、PlugSet、Stat、InventoryBucket 定义，版本匹配时复用缓存。
输出官方 slot/hud/检视/perk 图标、中文名称/说明、原版属性、动能标签、特殊弹药、实际五列插槽和弹速大师杰作；不混入 BRAVE 版候选池。
创造栏及 `/give` 初始配置使用 API 的 initial plug；掉落/重塑使用 API 候选池。
源信息记录在 `source/api_inventory.json` 与 `docs/mountaintop-api-import.json`。
导入器保留既有狂暴运行规则；新增尖刺直接伤害、粘性附着/近敌引爆、瞄准弹速/变焦、枪管修正与框架持枪移速。
API 未给出运行时伤害/速度换算系数，`POLICIES` 与游戏参数为明确的 MC 适配，不声称来自 API。
安装顺序：转换 → install_mountaintop.py → import_mountaintop_inventory.py → build。

`./scripts/build-windows.ps1` 执行完整离线 build，产物为 `build/libs/destiny2mod-1.0.0.jar`。
本机 JDK 21 的 AF_UNIX bind 成功而 connect 失败；该脚本临时将 socket 专用目录指向既存普通文件，
使 JDK PipeImpl 的 bind 失败后走内置 TCP fallback。不会修改 JDK、全局环境、系统网络或防火墙，进程结束恢复变量。
此配置已使完整 Gradle build 和 GameTest 恢复成功。
