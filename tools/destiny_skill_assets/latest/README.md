# 新版技能资源研究工具

2026-10-12技能接入继续：四元素26个手雷定义共用4个TP/2个独立FP投掷，另接战栗打击、沉默狂啸、暮光军火3段身体动作。MC编辑工程累计79条；技能TP39段条件转换/30段映射，独立FP12段/14个身份。仍未统一构建、部署或实机验证。工具及来源见`docs/NATIVE_GRENADE_ACTION_BATCH_2026-10-12.md`、`docs/NATIVE_SEQUENCE_CAST_BATCH_2026-10-12.md`；来源中的静态默认、精确参数及未验证激活的条件owner明确区分。

当前MC接入按用户要求精简：`compact_native_mc_actions.py`保留33地面+16空中片段，合并重复职业/持械配置，另存72条MC编辑BB（含现有23个原版技能），完整研究BB不覆盖。未使用的生成运行文件带SHA归档；当前范围及复现见`docs/NATIVE_MC_ACTION_SET_2026-10-12.md`。以下84/42配置和317/386条BB均为精简前研究批次统计；不再继续扩充基础变体来推迟技能接入。

2026-10-12人物基础扩展新增`stage_native_ground_turns.py`、`retarget_native_body_targets.py`、`stage_native_body_targets.py`、`stage_native_air_targets.py`及`collect_native_equipment_actions.py`。原19个已接受身体/端点控制可经明确的MC双骨骼适配补目标关节；原版后53通道/IK不因此成为已解码。当前地面84配置/83循环/24转身，空中42配置/16默认分支，最新317条研究BB；人物最终握点/持械、FP基础和实机仍未完成。批量命令、不可覆盖规则及边界见`docs/NATIVE_BODY_TARGETS_RUNTIME_2026-10-12.md`。`collect_same_layout_rigs.py`现支持显式`--wrapper-size`或`--size-range`/排除区间，负结果仍仅限请求集合。`convert_native_locomotion.py --domain equipment`仍拒绝当前未恢复的组合域，不能绕过guard接ready动作。

2026-10-12独立FP批次新增`collect_native_melee_fp.py`、`current_bounded_prefix.py`、`decode_native_melee_fp.py`、`retarget_native_melee_fp.py`、`stage_native_melee_fp.py`。10份物品自有FP近战沿明确技能键提取，原版前缀仅接受72共享控制；原始primary与MC双段约束分别输出，后者安装并接源码10份。MC约束不等于原版IK，源相机默认不等于完整投影，实机0；见`docs/NATIVE_MELEE_FP_RUNTIME_2026-10-12.md`。`probe_action_context_properties.py`只记录三个明确属性缺少当前方法注册的有界结果，不猜空中分支。

2026-10-12空中批次新增`collect_native_airborne.py`（准备→当前源锁提取→`--finalize`）、`convert_native_locomotion.py --domain airborne --matching-groups-only`和`stage_native_airborne.py`（审计/安装，拒绝不同内容覆盖）。使用角色自有移动动作键，不把地面表的airborne上下文当空中资源；源原始片段、Hash64物理引用、NPZ、执行脚本和188条BB保留。5份源码接线/25份身体资源/26份条件转换不等于实机完成，见`docs/NATIVE_AIRBORNE_RUNTIME_2026-10-12.md`。`collect_same_layout_rigs.py`仅查8032字节wrapper候选，负结果不能外推全安装。

本目录针对当前已确认安装的 `245048.26.10.05.2202.v500_live.main`。不调用旧版 PKG 索引器，不把旧版类号/偏移直接当成新版格式。

在仓库根目录执行：

```powershell
# 已有冻结快照的完整重跑；包含批量提取、控制数据解码、骨架检查导出。
pwsh -NoProfile -File tools/destiny_skill_assets/latest/run_latest.ps1

# 同一已支持版本的新输出目录，首次建立索引与官方清单。
pwsh -NoProfile -File tools/destiny_skill_assets/latest/run_latest.ps1 `
  -OutDir art/abilities/my_245048_snapshot -BuildIndex -RefreshManifest
```

Python 需要 NumPy；当前指令探针还使用项目已有的 Capstone 5.0.7 / Unicorn 2.1.4。可通过 `-Python` 指定解释器。`-GamePath`、`-CharmDir` 可指定现有安装及工具目录。不同 EXE/PKG/Manifest 版本必须使用新输出目录并重新验证结构；流程不会自动把本版本种子用于新版本。`-WriteRuntimeCatalog` 只更新 MOD 的技能目录资源，不能导入技能动作或开放未实现技能。

各阶段可单独重跑，均支持 `--help` 或 PowerShell 参数帮助：

| 工具 | 输入与输出 | 证据边界 |
|---|---|---|
| index.py | 安装 → source_lock / SQLite 包表 | 标准包头、长度、文件边界；排除文件有单独名单 |
| index_supplemental.py | 3个明确列名的unp1包 → 增量索引及extended锁 | 保留原始锁；按当前头部ID/边界验证，并核验整包SHA256 |
| collect_tool_evidence.py | 已安装提取器、Havok工具、参考源码 → 指纹和commit | 提取器二进制与参考源码版本分开；不假定二者来自同一次构建 |
| probe_weapon_export_routes.py | 当前工作台配置、两次既有武器导出和采样入口 → 路径/版本/后端证据 | 新版资源路径与旧兼容采样分开；不重导出、不执行后端、不以局部版本回执证明整次导出版本 |
| probe_exe_reflection.py | 锁定EXE → PE节表、固定签名/名称探测记录 | 只读磁盘；当前未恢复静态类型，不推断运行内存中不存在数据 |
| probe_current_native_schemas.py | 武器研究已保存的当前版部分映像/类型索引 → 50个有界静态类型及原始声明 | 严格核对245048 EXE和映像SHA；静态读取25988行编译器源表，不执行VM，不宣称完整初始化或姿态解算 |
| manifest_catalog.py | 官方 API → 五张冻结定义表、433条职业内选项 | Manifest 与 EXE 使用不同版本标识；描述可通过显式 perkHash 引用取得 |
| read_tags.ps1 | tag 列表 → raw / 每项 SHA256 与提取日志 | 检查工具、EXE、所属包各补丁；未知/失败不静默跳过 |
| trace_inventory.py | 物品映射 → native_definitions | 253个不同选项均核验自身哈希、plug 类和分类哈希；不证明动作绑定 |
| trace_perks.py | 显式API perkHash → 两张原生perk表 | 同序逐项核验定义身份；物品内定义索引另由trace_native_selections核验，运行语义未确认 |
| trace_subclasses.py | 十二分支socket owner → 原生分支根定义 | 核验自身哈希及资源指针；不推断动作归属 |
| trace_native_selections.py | 原生156槽、16选项表、265物品perk列表 → API对照 | 当前槽步长96、plug步长88；确认定义索引，不确认运行状态选择 |
| trace_item_properties.py | 265物品 → 263条不透明修饰记录 | 保留全部原始字段；数值不作为伤害、冷却或动作ID |
| trace_runtime_schemas.py | 当前sandbox/startup定义及组件显式type指针 → 动态声明/字面字符串 | 仅随包发布的动态类型，不声称解码EXE静态类型或执行脚本 |
| probe_ability_manager.py | 当前命名成员表 → 字段/方法分表、manager默认模板及反射路径 | 189份严格通过、14份拒绝；105条独立声明对照。默认容器不证明具体技能调度 |
| probe_current_ability_links.py | 当前owner/selector及原生注册表 → 92具名方法、29反射路径、原生109×24配置声明 | 20反射行有独立接口签名对照；12槽动作分派和Titan属性连接有原指令，具体技能/事件仍未绑定 |
| probe_current_ability_input.py | 原生注册与接口查询/写入/读取 → 80805F8D选择80808636的40字节接口 | 6D24F0被不同接口复用；203动态类型、64组件和精确class查询未定位具体实例，不认定为技能manager |
| probe_activity_schemas.py | 单个明确活动包的835份动态定义 → 字面类型与关键词证据 | 835声明/733命名解析；比赛事件与元素名不是玩家技能/动作绑定 |
| trace_sandbox_configuration.py | 当前动态类型的abilities字段 → 109配置行 | 190条带名修饰记录中187条存在配置值匹配；状态与动画语义未确认 |
| trace_player.py | 实体 → 组件 → 72骨绑定数据 | 仅结构链；不确认具体职业/技能/视角 |
| repair_nova_body_scope.py | AD81既有原版primary + 77段BB → 条件身体轨和可选生产安装 | 原10轨保留，腿根跟随同一骨盆；仍49/72主控制，数值连接检查不代替实机 |
| collect_native_locomotion.py | 当前角色拥有的移动bank/selector → 静态上下文、物理引用、提取索引；`--weapons`扩展注册上下文、`--core-dir`复用锁定核心 | 类型行/Hash64逐条核验；上下文静态解释不等于原版实时状态选择，行序不当方向 |
| convert_native_locomotion.py | 提取索引 + 当前rig/骨架 + 用户BB副本 → 条件身体姿态、独立轨迹和研究BB | 使用当前原版shared-prefix/primary solver；未接受组尾保留C8并记缺失，研究输出不自动替换生产步态 |
| stage_native_ground.py | 既有源maps/primary masks/目标body owners及可选`--extension` → 缺口审计、循环契约与基础层资源 | 区分未创作手指与未接受源尾；只将源循环片段放入移动set；全MC身体owner匹配才可接，非实机验收 |
| decode_controls.py | 80808BE0 → 数组、存在掩码、未解码列表 | 不把控制通道当骨骼，不猜 FPS；codec 1 插值仍是推断 |
| plan_auxiliary.py | 本版本动画包 → 有界候选提取列表 | 包位置仅定位线索，不是技能身份 |
| index_hash64.py | 当前 PKG Hash64 表 → 映射与记录偏移 | 校验相对数组；保留 FFFFFFFF 和多目标映射问题 |
| trace_candidates.py | 已提取文件 → u32/u64 引用候选 | 排除空 FNV、反射元数据和压缩流；字节匹配不是字段语义 |
| trace_semantic_candidates.py | 清单内技能/perk哈希 → 已提取运行候选中的位置 | 排除已知身份定义表；数值命中仍不能证明运行选择或动作绑定 |
| trace_control_pool.py | 2171个池句柄 → 控制文件 | 2168个唯一结构目标；3个 Hash64 有多个目标，仍不选边 |
| trace_action_graph.py | 2354描述记录、923选择记录、1477节点、57组/716记录 → 结构证据 | 923组索引/句柄逐项一致；另一索引表只有形状核验，索引空间关联及条件/标量语义未确认 |
| trace_control_rig.py | 当前72控制描述/绑定、69名称索引 → 原始字段与映射检查 | 简单同索引/置换未完整匹配骨骼绑定；不把控制流直接套到72骨上 |
| probe_rig_mapping.py | 描述目标/父节点、互逆表、4种控制分组 → 逐项证据与有界数值对照 | 已证实描述索引对应源骨层级；合并组、动画通道映射、旋转解算及姿态求解仍未确认 |
| probe_current_control_rig.py | 当前部分映像 → 7函数/70固定指令、调用者数据流、3分发表及72行源描述对照 | 原指令和条件布局对应已核验；输入对象类型桥接、codec来源、姿态解算和技能绑定未确认，不执行VM |
| probe_current_rig_getter.py | 原生getter注册表/编译器身份 → 808028B1 methods32/33，28条原指令 | 注册owner已确认；实际调用者类型、返回B5F类型和源rig运行桥接仍未知 |
| probe_current_clip_codec.py / current_codec_primitives.py | 当前原始旋转短函数/区段 → 2478对照、12端点、6切线 | 原字节离线Unicorn执行，最大分量误差约1.8e−7；完整wrapper/decoder、骨架求解及技能绑定仍false |
| probe_current_failed_rotations.py | 5份旧范数拒绝 → 8轨669次当前曲线及归一化对照 | 85个原生归一化前样本≤0.8；保留旧断言/NPZ，未称完整文件解码已通过 |
| current_control_codec.py | `parse_clip(bytes)` / `evaluate_clip(clip, source_frame_time)` → 当前主控制数组 | 当前已验证 codec 范围内的控制数据入口；源帧参数不是技能墙钟，不执行完整姿态混合或技能事件 |
| solve_current_primary_controls.py | 冻结的12片段采样输入及原指令 → 72骨条件 primary 姿态 | 原 solver 和 root 初始化离线执行；不替代实际 root/权重/correction/辅助流选择 |
| decode_current_auxiliary_motion.py | 当前片段独立曲线 → 旋转/位移数组及条件消费者对照 | 独立流尚未加入骨架或服务端位移；不把差值直接当世界位移 |
| export_primary_source_blockbench.py | 条件源姿态 → 原坐标系可编辑骨架工程 | 保留输入采样范围，源视角和完整混合未确认 |
| retarget_current_marksman_tp_candidate.py | 条件源姿态及已保存玩家工程 → MC TP候选工程/运行时JSON | 只转换当前目标可表达的身体子集；不作为FP结果，不写入MOD资产 |
| probe_action_lookup.py | 当前953名称索引/632定义/registry/演员socket → 独立结构核验 | 复用已有结构解码器；不执行旧selector oracle、不猜运行输入、不分配FP/TP |
| trace_name_candidates.py | 固定字典 → 精确FNV1候选、全部冲突 | 名称只作定位线索；保留与骨骼语境不符的候选，不能单凭名字绑定技能 |
| inspect_pool_aliases.py | 3组Hash64多目标 → 6份控制数组对照 | 数组/掩码相同不证明包优先级，保留全部目标 |
| export_skeleton.py | 绑定矩阵 → glTF、Blockbench检查工程、数学检查 | BBMODEL只保留关节点/层级，glTF保留完整局部矩阵；均不含技能动画 |
| build_coverage.py | 官方清单 + 人工源码核对 → 覆盖矩阵 | 现有手工适配与新版动作的状态分开 |
| trace_shared_marksman_binding.py | 四元素物品定义、真实修饰记录及冻结动作证明 → 共享动作路由 | 重读 map/ownhash/typed7385 和共享程序原字节；四条物品路由只有一组条件动作，不增加完整技能验收数量 |
| validate_bundle.py | 已有提取记录、回归日志、客户端截图和JAR → 证据摘要 | 重新核验SHA和实际产物；明确保留未验收状态，不代替游戏验证 |

所有 raw 文件有 SHA256；标准包指纹是头部 `0x130` 字节和文件长度，**不是整包哈希**；新增3个特殊包另有整包SHA256。相同路径的新内容会被拒绝覆盖。源模型和既有 Blockbench 工程不在输出路径内。

可选辅助候选提取中的单项失败写入逐项日志，并继续其他研究阶段；必需的定义表/骨架输入失败会停止依赖它的流程。控制解码逐文件继续，失败保留在unresolved.json，不通过关闭断言绕过。

坐标转换使用齐次矩阵共轭，骨骼局部矩阵从父骨对象矩阵求逆获得。镜像检查使用反射共轭和已核验的左右配对，不能以关键帧取反替代。当前只解析7对左右骨，不能声称完整镜像；16显示单位/源单位及解剖轴基仍需实机校准。没有增加180度模型补丁。

控制流目录每条都保留帧数、原始 loop/additive 字节、codec 元数据、来源哈希及包；职业、元素、技能、视角、阶段、变体、FPS、时长和事件时间未确认时明确为 null。推断插值通过数学检查不等于原游戏解码器等价。禁止以 `python -O` 运行，原数学核的断言属于校验流程。

当前缺的关键连接是原生物品定义/技能选择 → 实际释放状态或动作图 → 控制池项 → 控制骨架解算与事件。该连接打通前，没有一个片段具备首个完整技能样例的接入资格。

后续具名来源进展以 `docs/CURRENT_NATIVE_SKILL_SAMPLE_PROGRESS_2026-10-10.md` 和源目录的 `current_work_index.json` 为准。射手闪身已有一组静态条件动作绑定与12份条件 primary 转换，完整混合、实际视角和技能事件仍未闭合。四元素物品的共享路由可单独复跑；输出目录必须尚不存在：

```powershell
python tools/destiny_skill_assets/latest/trace_shared_marksman_binding.py `
  --out art/abilities/d2_skills_245048_20261010/shared_marksman_source/new-run
```

四元素进入共享程序不证明最终行为相同；星相、碎片及元素状态联动仍需独立核实。本工具不修改覆盖矩阵的已接入/实机计数，也不生成新的动画或 MOD 文件。

现有 `tools/weapon_pipeline/source_export_guards.py` 已明确停用旧 SK2999 姿态采样后端。本流程没有解除该边界或执行旧 EXE；`decode_controls.py` 的推断数组仍不能当作已验证的新版骨骼姿态。已有武器流程中的30fps、38单位及MC分支选取规则也不自动成为本次技能的原版参数。

武器工作台的 `DESTINY2_LATEST` 路径确实指向当前 Steam 安装。抽查三一与神性的两次既有导出，资源入口为新版路径，动作采样回执则引用旧兼容映像；不能因此说资源来自旧版，也不能把它计为当前版原生姿态解算已验证。10月10日修改后的落盘入口会阻止新的兼容姿态采样，已有产物保持不动；本流程未重启工作台，不能据此判断已运行服务加载了哪个版本。配置、原始回执、入口顺序和修改时间线见 `weapon_export_route_probe.json`；mtime仅作修改线索，不是服务重载证明。

武器研究另有当前245048版的部分恢复映像 `build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin`。本流程已实际复用它的静态类型索引，确认运动外层/嵌套元素分别为64/112字节，debug预设元素为1740字节；预设内容、字段消费者、动作调度仍未确认。`probe_exe_reflection.py` 的磁盘签名无命中仅代表该项探测，不代表这些已有研究产物不存在。当前部分映像尚不具备已验证的完整初始化或姿态采样后端能力。

MOD 回归命令：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.12.8-hotspot'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
# 此环境的 Windows AF_UNIX connect 失败；不存在的路径使 JDK 走自带 TCP fallback。
# 只作用于本次 PowerShell 进程及其子进程，不更改系统/JDK/仓库属性。
$env:JAVA_TOOL_OPTIONS = '-Djdk.net.unixdomain.tmpdir=E:\destiny2mod-template-1.21.10\build\disabled-af-unix-socket-directory'
.\gradlew.bat --no-daemon classes writeGuardianCheckClasspath check jar runGuardianSkillGameTest runGuardianActionSyncGameTest -PgameTests --console=plain *> build/guardian-action-sync-build.log
if($LASTEXITCODE -ne 0){throw 'Guardian build or server regression failed; inspect the log.'}
# 仅在需要重新检查目录页时运行；不会启动世界。
.\gradlew.bat --no-daemon runGuardianCatalogClientSmoke -PgameTests --console=plain
# 动画播放、包顺序、移动与实例身份检查。
python tools/tests/run_animation_system_checks.py GuardianActionPlaybackChecks GuardianActionOrderingChecks GuardianMovementChecks HunterRuntimeChecks GuardianWeakIdentityChecks
python tools/tests/guardian_interpolation_assets.py
```

客户端目录检查的16张截图只证明页面渲染/筛选/滚动；服务端GameTests和离线播放检查也不替代第一/第三人称技能或多人视觉验收。没有把构建 JAR 部署到用户现有存档/启动器。

构建后可运行 `python tools/destiny_skill_assets/latest/validate_bundle.py --out art/abilities/d2_skills_245048_20261010` 核对证据包。该步骤要求上述真实回归日志与产物存在，研究批处理本身不生成测试通过记录。

当前构建、7项原服务端回归及13项动作同步/归属测试日志为 `build/guardian-action-sync-build.log`；历史7项原日志保留为 `build/guardian-skill-lifecycle-build.log`。16张目录截图仍引用此前的 `build/guardian-skill-final-build.log`，未将旧截图当成本次新增实机检查。
# 当前人物持械与独立FP补充（2026-10-12）

最新范围见 `docs/NATIVE_BODY_HOLDING_PROGRESS_2026-10-12.md` 和 `native_body_socket_20261012/progress_run1/progress.json`。`export_native_body_sockets.py` 沿角色自有具名 `primary_weapon`，给155份不可变身体primary生成独立定位轨道；当前123个基础片段引用已接源码，32个未绑定。`collect_native_body_pose_bank.py` 的42份姿态全部条件转换，27份另作MC约束，用途未确定、接入0。独立FP基础使用 `collect_native_fp_base.py` → 当前源锁提取 → `--finalize` → `decode_native_melee_fp.py` → `retarget_native_melee_fp.py --arm-constraint mc_two_bone`：15源片段、11转换、4组合1未解码、接入0。FP base与melee契约分开，不启用完整武器导出guard。记录工具 `record_native_body_holding_progress.py` 归档执行版本、旧/新prefix与进度；不构建或重播动作。最新身体BB386条与独立FP基础BB11条分开保存，人物动作、持械及实机尚未完成。
