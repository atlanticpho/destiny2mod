# 快雀与初始表情首版

2026-10-02 更新：用户已接受 MC 驱动的可玩完整流程，当前扫描/传送/尾焰/动态骑乘与上下车实现见 [表现接入记录](PRESENTATION_2026-10-02.md)。本文件后续内容保留为首版历史记录。

用户确认：无指定型号或动作，使用初始快雀和动作；沿用命运 2 原版模型和动画。

## 已接入

- 初始载具采用 Wayfarer Zero（238898903）原版网格、UV、PlayerGear 染色材质、法线、LabPBR 和发光层。角色页“快雀”打开真实模型预览。
- Tab 唤出机灵后按 **E（交互键）** 召唤并骑乘；瞄准扫描点、奖励箱或信标时优先处理目标。X 现在仅用于收回快雀，可重绑。机灵导航显示服务端检查得到的空间、状态、冷却原因。
- 鼠标朝向控制车头；W/S 前进、减速和倒车；A/D 横移、双击侧闪；使用/瞄准键（默认右键）持续推进，攻击键（默认左键）制动，制动优先于推进；跳跃键下车，潜行下车也保留。提示跟随实际绑定。自动切第三人称，结束时恢复原视角，保留玩家手动改变的视角。
- 服务端模拟载具运动。客户端只能提交限幅方向、推进、制动和侧闪输入，朝向读取服务端玩家视角；仅主人能驾驶。侧闪由服务端限速，输入超时制动，打开菜单停止驾驶输入。检查地面、骑乘空间、世界边界、完整碰撞路径的区块、水和岩浆；下车 5 秒收回。死亡、退出、跨维度清理，不保存实体、不产生背包物品。
- 使用原版 MC 的扫掠碰撞与 1.05 格最大越阶，支持半砖、楼梯、一格落差上行；空中无地面支持时不会攀墙。碰撞高度包含骑手（玩家碰撞高度 1.8 格 + 座位偏移 0.1 格），低顶棚与高墙仍阻挡；悬崖处自然下落，不吸附远处地面。召唤按实际碰撞形状寻找地面高度，允许半砖停靠。客户端与服务端使用相同车身包围盒。
- 暂定 MC 参数：普通速度 0.6 方块/tick、加速 1.0 方块/tick、召唤冷却 60 ticks；均位于同步配置的 `sparrow` 组。载具生命 40。参数属于 MC 接入实现，不声称是 D2 原版物理。
- **B** 打开表情选择，可点击或用 1 挥手、2 坐下；角色页也有“表情”入口。首批两种可用动作，未伪造额外可用动作。
- 挥手采用 Hunter Wave 原版初始动作，作为三职业通用首批挥手。坐下使用各自职业的进入、循环和起身原版动作。坐下循环直到主动结束或被打断；完整坐下后主动结束播放起身，进入阶段取消则立即恢复。
- 表情状态、职业分支和开始时间由服务端确认，向自己与跟踪该玩家的客户端同步；新进入跟踪范围发送当前状态。移动、跳跃、攻击、使用物品、受击、施法繁忙/超能、骑乘、打开容器、死亡、退出和换维度结束动作。唤出机灵也结束表情。
- 表情/骑乘隐藏手持物品显示，不移动或销毁背包物品。服务端射击结束表情；骑乘时禁止枪械开火。
- 有 PlayerAnimator 时使用优先级 120 的原版动作适配层；没有它时通过 HumanoidModel 同一采样覆盖姿态并在下一次渲染前恢复。原有 D2 护甲关节使用同一弯曲数据。没有 PlayerAnimator 时，从现有 MC 皮肤立方体提取原 UV/顶点并在肘膝处分段弯曲，同时处理袖子、裤腿及 slim 手臂；不生成替代 D2 模型。带额外子骨架的第三方皮肤由其原渲染器处理。

## 原版资源证据与转换

- [快雀来源与产物哈希](sparrow-source.json)：原版 pattern `80C304B8`、骨架 `80C3E4BE`，三个网格实体；17,648 顶点、27,230 三角形。坐标 D2 XYZ → MC YZX；原尺寸保留。
- 染色槽必须依次为 **SparrowUpper / SparrowLower / SparrowEngine**，不能按名称字母排序。沿用现有 PlayerGear 六通道烘焙管线；发光贴图黑色区域 alpha 清零。
- `tools/mobility/export_sparrow.ps1` 导出资源；`tools/weapon_pipeline/material_pipeline.py` prepare → Blender `blender_materials.py` → pack；`tools/mobility/package_sparrow.py E:/A1/mobility/sparrow/material_work` 重建运行时网格并安装材质。重建结果与先前网格的顶点、三角形和 UV 已逐项一致。
- [表情来源、绑定、曲线与解码记录](emote-source.json)：库存物品 → art arrangement → `80AA2147` assignment → `80806FA3` parent → **`80806429` 表情定义** → hash64 动画引用。表情定义不是 Entity；直接用实体模型导出器会得到空结果。
- `tools/mobility/emote_bindings.ps1` 记录绑定与原始字段偏移，生成 `bound_emote_tags.txt`。现有 charm_bridge `tags`、`links` 可继续导出定义与曲线。
- `80C3ABDE` 是 72 骨 Guardian 骨架，`80C3AC72` 是其 72 通道控制 rig；骨骼身份、父子关系及 bind 与现有 Guardian 公共骨架一致。控制描述符与第一人称 rig 不同，不能截取第一人称 rig 解码。
- `decode_latest.py` 使用已恢复的 SK2999 兼容后端；本轮 10 个绝对动作按每原帧 2 个采样点解码。不是当前游戏 EXE/IK 完全复现。
- `tools/mobility/export_emote_tracks.py` 保留原版采样与时序，只做 MC 骨轴、肢体比例及弯曲适配；生成 `guardian_animations/emotes/*.json`。不手工编造挥手/坐姿曲线。

## 验证与边界

- `runMobilityGameTest -PgameTests`：21 项服务端测试，覆盖上述 6 项原有行为，以及整块/半砖/楼梯越阶、低顶棚拒绝越阶、视角转向/横移/右键独立推进/制动优先/侧闪冷却、悬崖下落、半砖召唤。测试结构扩大到 32×10×32，避免不同用例的墙和地形互相覆盖。
- `runMobilitySmoke -PgameTests`：使用 `build/ghost-client-smoke` 独立测试存档，验证真实模型预览、机灵入口、网络召唤/驾驶/收回、视角恢复、表情菜单、挥手和坐姿进入循环退出。三职业坐姿、受击和移动打断及服务端清理也已验证；截图位于该目录的 `screenshots`。
- 正式构建不带 `-PgameTests`；测试夹具不会装入交付 JAR。
- 未宣称验证：真实双客户端网络延迟、Iris/第三方光影、同时大量载具性能、所有第三方角色渲染 MOD。
- 尚未还原：快雀原版骑手俯身动作、引擎透明特效/尾焰/音效、完整 D2 载具物理。当前骑手为 MC 骑乘姿态及座垫位置适配。
- Titan Wave、Warlock Wave 为 additive 流，尚缺原版叠加基底契约；本版使用明确标注来源的 Hunter Wave 通用动作。四个可配置表情位、更多动作/快雀、收藏解锁尚未接入；没有把这些标成已完成。

## 首版交付（下列哈希为修正前的历史构建）

- 正式包：`build/libs/destiny2mod-1.0.0.jar`，325,354,091 字节。
- SHA-256：`3a954ff7731bbda5fcbce3d27a22dc49a8cce0751b726569074f736f91db7d0f`。
- `build/mobility-tests.log`：6 项全部通过；`build/mobility-client.log`：最后一轮客户端 PASS；`build/mobility-build.log`：正式 build 成功。
- 已检查正式包包含快雀网格/材质、10 个表情片段及运行时代码，不含 GameTest 类或测试结构。


## 本轮驾驶与地形修正（2026-09-30）

- 用户明确要求按命运 2 操作逻辑，替换初版 A/D 转向、冲刺加速。控制参考：[Sparrow 控制说明](https://www.destinypedia.com/Sparrow)、[Bungie 论坛关于 A/D 双击侧闪的原始问答](https://www.bungie.net/en/Forums/Post/239744825)。这两处用于确认操作，不作为原版物理数值或动画来源。
- 保留原版 Wayfarer Zero 网格与材质；本轮没有新建替代模型或编造原版驾驶动画。
- 鼠标朝向通过已有玩家旋转同步到服务器，车头每 tick 最多调整 6°；侧闪脉冲 0.55 格/tick、16 tick 冷却，客户端双击窗口 6 ticks。这些都是 MC 适配参数，不是提取出的 D2 原始常量。
- 右键可单独推进，不要求同时按 W；左键制动优先，不能同时开枪或使用手持物品。S 先减速再倒车；松油门滑行减速。跳跃下车后保留无人载具 5 秒的原有清理规则。
- 控制包增加制动、侧闪与下车请求，网络协议版本由 5 升为 6；联机客户端与服务端需使用同一版包。
- `build/mobility-revision-tests.log` 为本轮服务端回归；`build/mobility-revision-client.log` 为客户端回归。客户端测试增加真实右键推进、跨一格地形和左键制动，同时保留机灵入口、收回、视角和表情回归。

### 修正版交付

- 正式包 `build/libs/destiny2mod-1.0.0.jar`：325,357,595 字节。
- SHA-256：`fc0d8917707378f14b2778dbec5748ad7224a60ee9b9ca710351312a772d3f0b`。
- 13 项 GameTest、快雀/表情客户端回归、角色页/九宫格/保险库 GUI 2/3 回归均通过；正式 `build` 成功。
- 已检查正式包不包含 GameTest 类与结构，包含快雀运行时代码和原版来源网格。
- 当前仅验证本机集成服务器，未以真实双客户端或光影包复验本轮驾驶。


## Tab → E 与停车流程（2026-09-30）

- E 沿用 `GhostClient.INTERACT`，不注册第二个冲突的 E 键映射；服务端 `GhostService` 对同一次交互按顺序处理巡逻目标、瞄准的本人停靠快雀、机灵内召唤。目标不可用时显示其原因，不回退为误召唤。
- 收回中的机灵、未结束的扫描、技能施放、超能、换弹与开火状态不允许召唤；召唤位置与玩家之间增加视线检查，不能隔墙生成。
- 下车立即制动；停靠五秒内可瞄准快雀按 E 重乘。服务端重新检查所有权、距离、遮挡、地面及骑乘空间；沿用原实体与耐久，不绕过冷却生成新车或免费修复。X 仍可收回本人快雀。
- 下车搜索车身两侧、前后及角落的有支撑位置，检查站立净空、世界边界、液体和遮挡；找不到合适落点则保留骑手当前位置，禁止传送穿屋顶。
- HUD 显示服务端同步的实际地面速度、耐久条和推进状态；骑乘时隐藏步行技能 HUD，客户端不发送技能/超能按键请求，避免驾驶时出现奔跑蓄势提示。
- 网络协议为 7，新增快雀耐久/速度同步字段；联机双方使用同版包。
- 本轮仍使用已有原版 Wayfarer Zero 网格、UV 和材质。当前资源目录为网格、染色、材质及原始标签；未拿到可直接接入并验证的完整原版骑手动画绑定。骑手俯身动画、原版引擎尾焰/声音和完整 D2 物理仍未完成。
- 测试记录：`build/sparrow-context-tests.log`（21 项载具测试）、`build/sparrow-context-patrol.log`（25 项机灵/巡逻/奖励回归）、`build/sparrow-context-client.log`（Tab→E、右键推进、越阶、制动、空格下车、E 原车重乘、75% 耐久同步、视角恢复与表情回归）。
- 巡逻套件中两条旧战利品断言原先只检查 MC 物品栏，本轮更新为已确定的随身武器栏/保险库接收规则；保留所有权、全满不吞物品、实例组件完整性检查，未修改生产战利品分配逻辑。
- 新截图：`sparrow-navigation.png`、`sparrow-parked.png`、`sparrow-remount.png`，位于 `build/ghost-client-smoke/screenshots`。

### Tab → E 交付

- 正式包 `build/libs/destiny2mod-1.0.0.jar`：325,729,018 字节；SHA-256 `88876d9e42b72e584adabc0a4e6bb7ff552b3f0f063bcb3c0eaa4f37c225bba9`。
- 21 项载具测试和 25 项巡逻/奖励测试通过；扫描保护同时覆盖召唤与停车重乘。最终客户端回归 PASS，截图已确认速度、75% 耐久及步行技能 HUD 隐藏。
- `build/sparrow-context-build.log`：正式 `build` 成功；检查 JAR 包含新速度/耐久同步和下车逻辑，不包含 GameTest 夹具。

## 骑手与声音接入（2026-09-30，本轮范围）

- 已接入原版 `sparrow_driver` 动作分支的稳定俯身样本，骑乘时应用、下车立即释放，并复用皮肤/装备/PlayerAnimator 的现有姿态通路。它是原版来源的**基础姿态**，不是完整驾驶动画状态机。
- 来源：座位组件 `80C455EF`，玩家选择器 `80C2FF9C`、动画表 `80C2FF98` 的第 743 行，原始片段 `80A8A830` 第一个样本，72 骨骼 `80C3ABDE` / 控制绑定 `80C3AC72`。完整来源和哈希见 `rider-source.json`。
- 原始解码的肘/膝仍是 IK 前数据，不能直接作为关节位置使用。本轮以原版手脚目标、上肢/大腿方向作为输入，按 MC 手臂 4+6 像素、腿部 6+6 像素求解双骨骼姿态。座位平移及上车两 tick 混合是 MC 适配；未执行原版 IK，尚未验证所有体型与护甲的握把接触。
- 已找到 `vehicle_boost` 层及其片段 `80A8ACAC`，但原版层权重与组合方式未解出。直接叠加的试验造成偏扭，已从运行时移除。推进时保持稳定骑姿，不把试验叠加称为原版推进动作；转向倾斜、完整上下车动作仍未完成。
- 已提取 13 个原版 Wwise 音频媒体，保留 7 个独立播放声部：普通/推进引擎、怠速/行驶/推进喷口。变速状态切换有短淡变，低速喷口带阈值回差；下车、收回、实体消失、换世界、资源重载清理声音。服务端驾驶和网络协议不变。
- 音频按原始播放事件和默认 switch 选择素材，ResetPitch 对应新声部中性音高。单声道定位、状态调度、音量淡变是 MC 适配；Wwise RTPC、DSP、原版空间混音与随机防重复没有执行。来源和文件哈希见 `engine-audio-source.json`。
- 导出工具：`tools/mobility/export_rider.py`、`tools/mobility/export_engine_audio.py`。长 Vorbis 音频采用 4096 帧分块写入，避免本机 libsndfile 原生栈溢出。

### 尾焰：研究已保存，运行时未接入

- 找到读取 `fx_engine` 参数的原版粒子程序，反查出序列、粒子及材质引用：例如 `80C2F17A` → `80C2F0EB` → 程序 `80C2F0E3` / 材质 `80C2F0EA`；`flames_sm` 分支引用 `80C2F12D` → 程序 `80C2F11F` / 材质 `80C2F12B`。
- 另一组候选为 `80C45750` / `80C45774`，对应程序 `80C4574E` / `80C4576E`。共有 19 个候选序列引用这组标准快雀资源；不能仅凭名称选定初始快雀的实际运行分支。
- 还缺 Wayfarer Zero 的效果选择与喷口挂点、粒子发射/更新程序、材质外部参数和透明/发光通道适配。详见 `exhaust-source-audit.json`，其 `runtime_ready` 与 `wayfarer_binding_verified` 均为 false。没有安装自制火焰模型或 MC 火焰替代效果。
- 原始证据存于 `E:/A1/mobility/sparrow/presentation/`：`player`、`decoded`、`base_decoded`、`engine`、`exhaust`、`exhaust-parent`、`exhaust-owner`。`trace_presentation.ps1` 的图是对齐引用候选图，包含可能的数值碰撞，不能当作运行时调度证明。

### 验证范围

- 21 项载具 GameTest 通过：`build/sparrow-presentation-tests.log`。
- 客户端回归：`build/sparrow-presentation-client.log`，检查骑姿资源、声音管理器实际播放原版引擎声音、推进期间姿态保持、下车释放姿态/声音、E 重乘、收回与表情回归；已检查驾驶截图。
- 13 个 OGG 文件逐个解码验证为 48 kHz 单声道、非静音、有限采样；16 条骑姿轨道均通过有限值验证。
- 未进行双客户端、所有护甲体型、真实耳听混音和光影包的本轮验收。尾焰及完整原版骑手动画不能标记完成。
- 本轮正式 `build` 成功（`build/sparrow-presentation-build.log`）。JAR：`build/libs/destiny2mod-1.0.0.jar`，326,522,798 字节，SHA-256 `85a5329c915bfed276a6bc6c57942b3dcc254fd4d8d9d979cb83191b629ce8b8`。已检查骑姿、五类音效及全部媒体均在包中，未混入 GameTest 夹具。

## 骑手部件分离修复（2026-09-30）

- 上一版“截图已确认”的验收不充分：只检查资源可用与姿态存在，没有检查 MC 部件的连接关系。原版独立关节位置减去站姿基准，不适用于 MC 的平级刚性头、躯干和四肢，导致俯身后模型分离。
- 重新导出骑姿：将 MC 的 12 像素躯干固定在座位髋中心，保留原版躯干旋转；颈部、肩部、髋部位置统一从该躯干变换计算。手脚目标继续来自原版动作，IK 从修正后的 MC 肩/髋连接点开始求解。
- 取消原有两 tick 的独立位置/欧拉角混合，避免过渡帧再次破坏关节连接。当前基础骑姿即时应用；完整上下车动作仍需要逐帧保持连接的动作轨道。
- `MobilitySmoke` 新增实际渲染 `PlayerModel` 的颈、双肩、双髋及 jacket 连接断言（误差小于 0.05 像素），并在推进中复查。截图增加隐藏 HUD 的皮肤正面，以及穿戴 Brave Titan 护甲后的重乘画面。此前只有“姿态不为空”的断言无法发现本问题。
- 裸皮肤回归日志：`build/sparrow-rider-joints-client.log`；护甲回归日志：`build/sparrow-rider-joints-armor-client.log`。没有改动表情动作资源、快雀驾驶物理及音效。
- 两轮客户端回归最终 PASS，已查看 `sparrow-rider-connected-front.png` 和 `sparrow-rider-connected-armor.png`；后者确认 Brave Titan 实际装备与渲染成功。护甲套件使用显式下车请求，避免键盘测试跨骑乘状态持续按住空格而触发泰坦跳跃；游戏操作未改动。本轮未加载可选 PlayerAnimator，也未逐一检查所有护甲套装。
- 正式构建通过：`build/sparrow-rider-joints-build.log`。修复包 `build/releases/destiny2mod-1.0.0-sparrow-rider-fix.jar`，326,526,417 字节；SHA-256 `ee5bf52446df593dae88151f82c1aecde09898fc4aa1e960175e9eb6f88fb7d4`。包内骑姿逐字节匹配通过验收的资源，且不含 GameTest 夹具。

## 用户 BB 骑姿接入（2026-10-01）

- 当前姿态以用户保存的 `art/mobility/sparrow_rider_waist_20261001/sparrow_rider_waist.bbmodel` 为准，SHA-256 `35e7d40c9b65a19c0262a1d741b0ec244623188d80b91956f588ef26f3bf75c8`。接入前后哈希一致，未重写用户模型。不要再运行原始 `export_rider.py` 覆盖这份手调运行时姿态。
- 通过实际 Blockbench 5.2.1 加载并提取 `rider_hold` 第 0 秒世界变换，处理 BB 4/5 保存格式的动画轴转换、完整父子层级与用户平移。`tools/mobility/import_rider_bb.py` 展开为 MC 平级 ModelPart，并转换髋轴心至 MC 颈轴心。来源及产物哈希见 `rider-bb-import.json`。
- 接入独立腰关节 `body__bend`，保持用户的头、肩、髋和肘膝调整。内置皮肤渲染在腰部切分，胸部及外套上半部绕腰弯曲；肘膝使用完整关节旋转，保留手调扭转。护甲及挂点采用同一关节变换，已展开的头和手臂不再重复叠加腰部弯曲。
- `RiderPoseChecks` 与实际 BB 输出比较：6 个 ModelPart 的位置/旋转、5 个护甲关节的位置/旋转、胸腹皮肤顶点及外套。保留用户有意添加的头部/躯干平移，不再强制旧版“所有部件严格落在单一刚性躯干上”的断言。
- `build/sparrow-user-bb-client.log`：客户端 PASS，覆盖裸皮肤、Brave Titan 装备、推进、下车清理、重乘与原有表情回归。已查看 `sparrow-rider-connected-front.png`、`sparrow-rider-connected-armor.png` 游戏截图。
- `build/sparrow-user-bb-build.log`：正式 build 成功。交付包 `build/releases/destiny2mod-1.0.0-sparrow-user-pose.jar`；已核对包内骑姿逐字节一致，且不含 GameTest 夹具或期望姿态文件。
- 本轮仍为第 0 秒基础驾驶姿态；未新增时间线动作、尾焰。测试环境未安装可选 PlayerAnimator，未验证该插件下的皮肤弯曲、所有护甲体型、光影或双客户端。

## 原版快雀方向手势（2026-10-01）

新增四段原版骑乘手势，默认使用方向键左／右／上／下，均可在 MC 按键设置修改；只在骑乘快雀且没有打开菜单时消费动作请求。服务端验证本人、载具及动作范围，播放中忽略重入；动作编号与起始 tick 通过实体数据同步，晚加入观察者按同一时钟播放；下车与销毁清理姿态。

动作来源通过名称 FNV、`80C2FF9C` 选择器及 dimension 2 的 `sparrow_driver` 分支验证：`driver_emote_left / 80A8A832`、`driver_emote_right / 80A8A830`、`driver_emote_front / 80A8A834`、`driver_emote_back / 80A8A833`。此前基础骑姿使用的 `80A8A830` 第 0 帧实际上是向右示意的静止端点，并非已恢复完整原版驾驶待机状态机。

`tools/mobility/export_driver_gestures.py` 保留源片段的时序、绝对旋转变化和骨盆位移，以用户 BB 静止姿态为基准重定向；每个采样重新计算腰、肩、髋连接，保留腰／肘／膝的完整关节旋转。源文件和 `rider.json` 均未改写。四段首末帧准确回到用户姿态，来源与误差见 `driver-gestures-source.json`。这属于 MC 比例适配，不是原版 IK 或 `vehicle_boost` 的混合算法。

验证一次合并执行：22 项载具服务端测试全通过，包含新增动作越界、非本人请求、播放中重入、结束和下车清理。客户端四个真实改键入口、服务端同步、动画时间推进、每 1/8 tick 插值的连接检查（误差小于 0.04 像素）、实际渲染模型回到 BB、音频／推进／跨方块／停靠重乘／护甲／表情回归通过。日志：`build/ghost-sparrow-presentation-tests.log`（服务端）、`build/ghost-sparrow-presentation-client-verified.log`（客户端）。旧客户端测试的停靠重乘已同步为 Tab → E。截图为 `build/ghost-client-smoke/screenshots/sparrow-gesture-0.png` 至 `sparrow-gesture-3.png`。

完整快雀原版表现仍未完成：动态驾驶／加速层、完整上下车与传送、尾焰、Wwise RTPC/DSP、双客户端和 Iris 验收仍缺少已验证接入。`fx_engine` 名称确实出现在 Wayfarer 的 `80C455F6` 组件属性中，但名字出现不足以确认具体粒子分支和喷口挂点。没有启用未确认的标准快雀尾焰候选，更没有添加手写火焰替代。


## 快雀引擎通道核对（2026-10-01）

`tools/mobility/audit_engine_channels.py` 解码 Wayfarer 自有 `80C455F6` 组件的 181 个通道／30 个提供者。最新布局中通道数组在定义 `+0x148`，`+0x138` 是提供者数组；不能套用旧公开布局。`fx_engine` 位于 24016，是依赖索引 26 与 21 的标量表达式，不是尾焰资源引用；21 名为 `vehicle_boost_output_power`，26 的输入来源尚未确认。`anim_jet_steering` 依赖 30 与 26。12 个相关通道的字节码、常量、索引、源 SHA 和未解释描述符见 `engine-channel-audit.json`。尚未从这些通道证明选中的尾焰分支和喷口变换，因此未据此添加运行时火焰。


## 原版表现绑定续查（2026-10-01）

本轮只修改提取、解析与证据工具；没有修改游戏运行时，没有生成新的安装包。机灵扫描／传送特效、快雀尾焰和完整动态骑乘／上下车仍未完成，不能按“原版完整表现”验收。

- 补查 Wayfarer Zero 的外观组件，找到此前主体追踪遗漏的引擎实体 `80C4FAE9`。其 `80809ACD` 类型数组在偏移 224 直接引用 `80C457F5` 特效图，包含 10 个流程节点、14 个工作节点，7 个非空粒子资源。`80C45750` 与 `80C45774` 现已证实属于该外观组件；这不等于其条件分支、喷口变换已经执行验证。
- 机灵原始动画 `80A8A460` 的零帧事件引用传入包装 `80CEBD2C`，其中图组件为 `80CF155E`；`80A8A45B`、`80A8A461` 的零帧事件引用传出包装 `80CEBD45`，图组件为 `80CF1527`。已核对事件类型、Hash64、源路径、类型化依赖和源 SHA。它们与当前 MC 召出／收回的调度关系仍须独立确认。
- 新定位的传送和尾焰共 12 个粒子资源，其程序与材质指针均按字段类型核对；9 个程序能通过现有结构解码，3 个仍分别停在 0x46、0x51 指令。结构解码成功仍不代表宿主输入、粒子发射和材质参数可运行。
- `vehicle_steering` 在原始动画层表 `80C2FFB7` 中引用 `80A8ACF4`。片段已解出 49 个采样，但它是姿态层，不能作为完整绝对人物动作直接播放；输入区间、车辆分支与原版组合方式尚未核实，因此未安装。
- 排除了 7 个不能证明属于初始快雀的通用驾驶动作。左右上车片段明确带有 Skimmer 音频路径，不能将其错误命名为 Sparrow 原版上车。其余下车／闪避／跳离片段也没有 `sparrow_driver` 条件证明，且需要非绝对动画模式的组合依据。
- `decode_sequences.py` 现在保留 `808091D9` 条件流程的子节点与原始条件字段，明确标为未执行；不将所有子节点视为同时播放。保留空粒子条目的字节证据，同时从资源请求中排除 `FFFFFFFF`／`00000000`。
- 4 项解析回归通过，覆盖条件节点保留、空资源过滤、未知类型拒绝、越界子节点拒绝。另对原有 4 个扫描图比较，既有节点、时序和资源引用未改变。用户 BB 的 SHA 仍为 `35e7d40c9b65a19c0262a1d741b0ec244623188d80b91956f588ef26f3bf75c8`。

可重跑入口：`tools/mobility/audit_owned_presentation.py`；完整证据与未解项：`docs/mobility/owned-presentation-audit-2026-10-01.json`。原始新提取数据在 `E:/A1/ghost/transmat`、`E:/A1/mobility/sparrow/presentation/wayfarer-exhaust`、`E:/A1/mobility/sparrow/presentation/steering`、`E:/A1/mobility/native-presentation-20261001`。本轮没有视觉、光影或多人运行时验收结果。

## 原版粒子曲线补全（2026-10-01，仍未完成运行时表现）

- `particle_curves.py` 新增 spline8、gradient4、jitter、按输入索引生成的随机噪声，以及必须显式提供的宿主标量。宿主标量和命名通道分开；缺失输入继续报错，不能默认用零或把 bank 6 默认值当作粒子出生状态。
- `check_particle_curves_native.py` 在 Unicorn 中执行既有 86657 内存快照里的四个原始数学函数，与 Python 结果对照 4,800 组输入（包括负值、端点、退化区间、非一致向量分量），有限结果最大误差为零。Spline8 保留源 SSE 的按位异或归并；Gradient4 使用原始 0.0001 区间阈值。此验证只证明数学函数，不证明最新版分派、宿主输入或发射行为。
- 9 项工具单元回归通过。传送／尾焰的 12 个程序现均可结构解码；扫描程序中 `80CF1441` 仍停在 0x5e，`80CF149F` 仍停在 0x47。审计输出新增所需宿主标量索引和命名通道，保留 `runtime_ready=false`。
- 已将传送与尾焰引用的材质、原始着色器、常量、纹理槽和采样器导出到 `E:/A1/mobility/native-presentation-20261001`；`material_inputs.json` 保存实际纹理槽，不能因 `materials.json` 的纹理列表为空就认定没有贴图。
- 未启用未验证的尾焰条件分支、喷口变换、Ghost 传送调度或 Skimmer 动作。没有改动生产运行时、没有生成新 JAR；用户 BB 和已接入的静止骑姿保持原 SHA。机灵扫描／传送、快雀尾焰、动态骑乘和上下车四项请求仍不能标记完成。
