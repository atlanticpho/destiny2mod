# 神射手闪身样例（保留记录）



**最新工作顺序已改为批量接入其他技能释放动作。** 用户明确要求停止重复动作验证和消费入口追踪；本文件保留神射手闪身（inventory `426473316`、片段 `80A8A9F9`）的历史证据与原版缺口，旧单样例锁不再限制后续工作。当前批次见 [技能释放批量接入记录](SKILL_CAST_BATCH_2026-10-11.md)。四元素三职业范围继续保留，不能把本批次当作体系完成。



**用户动作审查通过（2026-10-11）。** 用户确认 `native_80a8a9f9_conditional_tp_primary` 动画没问题。所检查单片段 BB SHA256 为 `225b7e750e60af5fa26d0774f31ae4c525490da09230576710ea9d2fc7ee666f`，与已接入版本相同；本次记录未修改动作。审查记录：`art/abilities/d2_skills_245048_20261010/marksman_single_sample_20261011/user_animation_review_20261011.json`。此确认覆盖所展示目标动作，原版视角、事件时点、未展示变体和完整样例仍按下列缺口继续处理。



**完整原版样例尚未完成。** 条件原资源、条件骨架解码、独立目标转换和单变体 MOD 接入已有实际产物；MC 双客户端最终八场景已实际通过。原版 FP/TP、当次完整姿态组合、世界运动转换、动作生命周期及功能触发阶段仍有缺边。具体弹药消费函数及最终字段写入是可选内部机制审计，不是动作还原或MOD功能接入的必经条件。MC 适配和 MC 实机证据不补写成原版等价。



## 原版来源和条件绑定



- 安装：`E:\SteamLibrary\steamapps\common\Destiny 2`。

- 版本：`245048.26.10.05.2202.v500_live.main`；EXE SHA256 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`。

- 静态链：inventory `426473316` → 当前 item `80DE1228` → selector `44` / slot `9` / key `461BBBF9` → wrapper `80C36BB8` → modifier `80C36BB5` / typed `3446` → selector `DB9D3510` / program `80C3223D` → `3413` row3/mask8 → kind44 initializer `17C8CD0` → 玩家动作 lookup → typed `25DF` → `FF98` → clip。

- 本片段：`B7D06C00`，program `+C8`，request `+34` / state160=4；在已复核的 `80CEC8CF` 配置 row9 `+94=C9EB0270` / override544=`811C9DC5` 条件下，搜索返回 -1，走显式 fallback choice0 / bank1303 → `80A8A9F9`。不是 `FE13412D` 条件直接命中。

- H64：`572450C3E4E40000`；包 `w64_sr_sandbox_anims_0145_2.pkg`；原 H64 record 文件偏移 `57088`。

- 原始 clip：8832 bytes，SHA256 `8a6227c3a79d213bf0f5f50aebf0a4e2334c3cc197d76eaf4034e2bb180d6714`。

- 骨架 `80C3ABDE` / rig `80C3AC72`，72个节点；59个条件主流采样，source frame 0..29。

- 技能名称的 catalog context 来自保留的 manifest `244213.26.06.29.2000-1-bnet.65864`；资源、程序和 EXE 使用上述245048安装。没有把 manifest 版本冒充游戏资源版本。



证据：`build/current-hunter-dodge-source-20261011/marksman_source_binding_contract.json`、`build/current-marksman-a9f9-condition-20261011/run2/a9f9_source_condition_contract.json`。这条链确认具名技能与条件资源的关联，未观察原版当次角色/武器/override实际选择。



本轮还实际重提取了该技能 item、program、clip、skeleton、rig 五个资源，5/5与保留原始字节相同；版本、EXE、Tiger DLL、包头/patch和tag身份由现有提取器检查。记录位于 `art/abilities/d2_skills_245048_20261010/marksman_single_sample_20261011/source_replay/verification.json`。仅这五项，不启动其他技能扫描。复跑到新目录：



```powershell

& 'C:\Users\Administrator\.cache\codex-runtimes\codex-primary-runtime\dependencies\native\powershell\pwsh.exe' -NoProfile -File tools/destiny_skill_assets/latest/read_tags.ps1 -TagList art/abilities/d2_skills_245048_20261010/marksman_single_sample_20261011/source_replay/tags.txt -SourceLock art/abilities/d2_skills_245048_20261010/source_lock_extended.json -OutDir art/abilities/d2_skills_245048_20261010/marksman_single_sample_20261011/source_replay/NEW_RUN

```



## 可编辑工程及可重复转换



源姿态：`art/abilities/d2_skills_245048_20261010/current_primary_solver_followup/80A8A9F9.conditional_primary_source_poses.npz`，SHA256 `53b2f4edcccad11cf3c6b21fff997e4ca81bfe2ea5ddab755e638f4e7a9a78ef`。这是默认根分支的 primary-only 条件求解，不是完整原版最终姿态。



原骨架检查工程：`art/abilities/d2_skills_245048_20261010/marksman_primary_blockbench/marksman_primary_source.bbmodel`。单片段 MC 目标工程：`art/abilities/d2_skills_245048_20261010/marksman_tp_candidate/single_a9f9_20261011_run1/marksman_conditional_target_tp.bbmodel`。



单片段复跑（输出目录必须不存在）：



```powershell

& 'C:\Users\Administrator\AppData\Local\Programs\Python\Python312\python.exe' -X utf8 -B tools/destiny_skill_assets/latest/retarget_current_marksman_tp_candidate.py --clip 80A8A9F9 --out art/abilities/d2_skills_245048_20261010/marksman_tp_candidate/NEW_A9F9_RUN

```



`--clip` 可重复；省略仍保留旧批处理行为。当前任务只使用 A9F9。原有53段动画、几何、绑定、层级、纹理和静态根均保持，独立副本仅追加1段。单片段实际复跑退出0，runtime与既有 run4 的对应文件逐字节相同：SHA256 `850df011875e50261a9ba455fce14720058c4970b1e3f4d06ce3f49e95cdf1fe`。核对记录在同目录 `single_clip_replay_verification.json`。



转换器不执行或导入 `source_sword_motion.py`。该文件只是历史数学参考，当前内容已变化且旧字节未找到；配置与索引保留旧期望 SHA，明确记录不匹配、未执行和旧字节不可用。没有换成新 SHA 宣称旧依赖相同。真正的姿态、骨架、绑定合同、用户模板、当前读取器及 Blockbench codec 输入锁仍校验。



目标 basis为 `[[0,1,0],[0,0,-1],[-1,0,0]]`，以矩阵处理 object bind、局部层级和旋转，未增加整模180度转向。原模板已有的静态根保持。单位为 `12 / source pelvis bind Z` 模型像素/源单位，只是既有 MC 比例适配，不能称原版米。



转换时间轴按 `float32(source_frame * float32(1/30)) * 20` 映射到MC tick；这是明确的转换策略，原生宿主实际墙钟与阶段输入的单位仍未证明。



这份目标是 MC 第三人称身体适配。手指、独立腕/趾、原版蒙皮、多个脊柱/扭转节点和未经绑定的武器 socket 没有完整表达。没有独立 FP 手臂转换，也没有把 TP 文件命名成已确认原版 TP。



run4 的实际 Blockbench 5.2.1 加载/FK与当前 Java reader 执行证据保留在 `art/abilities/d2_skills_245048_20261010/marksman_tp_candidate/run4/verification_record.json`；新单片段核对证明其动画与预期矩阵相同，没有伪称又运行了一次编辑器验证。



## 事件依据和 Minecraft 适配



[Bungie Update 9.1.5（2025-10-07）](https://www.bungie.net/7/en/News/Article/destiny_update_9_1_5) 明确将神射手闪身改为激活时拾取附近弹药、激活时装填所有武器。这是行为依据，不是245048内部事件消费者或精确帧证据。



原片段事件容器为空。缺 marker13 的80% fallback已接到运动混合门槛，不能用作换弹时点。新增初始化 kind7C 位于动画子对象创建前，但实际接收者尚未绑定弹药。旧结束 kind5D 的 mode1 property 链与独立 Heritage 当前 `barrel_reference` 实现取得严格条件类型对照，尚未证明 Marksman 当次武器/T身份；不能将其宣称为弹匣写入。见 `build/current-marksman-ammo-source-bridge-20261011/run2/marksman_activation_ammo_boundary.json`。



MOD 在服务端合法接纳一次释放后、START广播前执行一次激活事务：终止已有换弹，按当前弹药经济收取附近可拾取弹药，再使用各武器备弹装填项目规定的快捷栏0..2三个已装备武器。背包枪不在该装填范围。取消/死亡/切元素不触发第二次装填，不退还已发生的激活事件或已消耗冷却。

当前代码另行核对确认：`ArcClassAbilities.dodge`先校验合法性/冷却，再调用`MarksmanDodgeSample.activate`完成服务端拾弹和弹数变更，然后`start/classVisual`广播动作。`GuardianActionPacket`注册为playToClient；客户端`GuardianActionClient.receive`才选择动作/相机并调用播放桥，射手闪身没有动画成功或结束的C2S确认作为补弹条件。因此当前MOD的补弹不依赖客户端实际播出该动画；这里是代码路径结论，本次未另做“禁用动画”实机实验。取消只停止剩余动作/位移，不撤销已提交的激活事务。此策略是已标明的MC实现，不反向证明245048原生引擎内部结构。

原版可能在技能释放/效果系统内完成弹药处理，而动作系统只消费同一次激活状态；动作图没有补弹标记也可与这种结构相容。当前未确认实际原生机制，后续不再要求动作图直接关联补弹，也不把动画播放成功当成功能生效的前提。动作生命周期和服务端功能阶段分别取证，用同一次技能的身份/时间同步。



[Bungie Update 9.5.0（2025-12-02）](https://www.bungie.net/7/en/News/Article/destiny_update_9_5_0) 后续公布神射手闪身的弹药拾取半径从10米提升至15米。此公开参数已另存 `build/current-marksman-public-reference-20261011/run3/marksman_published_pickup_parameter.json`；尚未在245048原生消费者中核得，也尚未闭合米到MC世界单位的转换。当前3格是受测样例沿用现有拾取接口的临时上限，属于未完成的参数映射，未作为已批准的最终平衡值。后续必须用源证据确认/替换该适配。



以下是明确的 MC 规则，不宣称原版参数：拾取半径3格、球形距离和现有视线/拾取延迟检查、先拾取再装填、20 tick动作、最后0.666666 tick保持、既有360 tick职业技能冷却。



`raw+60` 独立位移曲线已保留，其末值为源 `[6.9942822456,0,0]`。源+X到最终世界/角色方向的保护消费者未闭合。当前唯一接入把它明确适配到 MC 初始前方，按比例得到5.0710803961148185格；不是已确认原版前闪方向或原版米数。59点曲线来源和适配在 `build/current-marksman-a9f9-direction-20261011/run1/`。



## MOD接入范围



- 新动作47 / `native_245048_marksman_a9f9`；仅猎人、电弧、神射手选择、初始在地面且请求正前方时启用该原资源适配。

- 服务端共用 accepted start tick推进曲线；每tick从上次碰撞后的授权位置推进，消除普通C2S行走在曲线上的叠加，阻挡的曲线进度不在后续补走。`MoverType.SELF`处理碰撞，校正本人位置并重置连接位置基线。客户端只在动作47有效期内过滤水平输入，保留原始按键及垂直规则，结束/取消后自然恢复；不独立施加该曲线速度。

- 沿用 `GuardianActionAuthority` identity、S2C动作广播、现有 PlayerAnimator / `GuardianMotionClips`、清理与取消接口。

- 本人初始FP时沿用 MOD 闪身期间切TP、结束恢复FP的规则；初始TP则恢复TP。该规则的 MC 实机检查与原版切镜头是否如此分开。

- 本人与其他玩家使用相同动作实例和起始时间。持械可见；骨架无法表达的握点细节尚未验收。

- 用户原始 Blockbench 工程及53动画未覆盖；脉冲手雷研究未修改；没有构建或安装发布JAR。



主要代码：`MarksmanDodgeSample.java`、`ArcClassAbilities.java`、`AmmoPickupEntity.java`、`GuardianActionDefinitions.java`、`GuardianActionClient.java`、`GuardianActionPacket.java`。新增资源位于 `assets/destiny2mod/guardian_animations/native_245048_marksman_a9f9.json` 与 `data/destiny2mod/abilities/native_245048_marksman_a9f9_motion.json`。



开发验证：



```powershell

& 'C:\Users\Administrator\.cache\codex-runtimes\codex-primary-runtime\dependencies\native\powershell\pwsh.exe' -NoProfile -ExecutionPolicy Bypass -File tools/tests/run_guardian_native_marksman_clients.ps1

```



此命令在 build 内复制隔离存档，用两名真实客户端与LAN服务端、真实 C2S/S2C、实际枪械堆栈、PlayerAnimator层和渲染帧验证。没有访问或替换用户游玩存档。三个装备槽使用同一轻量实际枪的三个独立UUID实例；这不代表合法D2武器类别搭配已测。



## 实机状态



首轮 `native-marksman-1791702565609`：host87、observer27断言通过，各10张实际渲染PNG。两个自然结束的最终位移为5.071080396114816格；取消/切元素后水平位置范围为0。已确认一次激活拾弹并装填3槽、重复C2S只产生1个动作实例、本人FP入口/TP入口及远端实际动作。



首轮死亡夹具的“entityId必须变化”判据错误：MC复活可复用ID。虽然实际新ServerPlayer已出现，原断言没有执行、死亡clean截图也未正确返场，故不以该首轮收据宣称完整复活验证。



第二轮 `native-marksman-1791703036535` **实际失败**于持续按前进键：20tick服务端位移6.806800572582148格，比原曲线多1.7357201764673293格；raw键与实际输入全过程为真。这个失败证明普通行走曾叠加到服务端增量位移。测试没有放宽阈值，墙阶段尚未执行。



第二轮的真实复活对象替换断言已执行，允许entityId复用并正确返场。随后针对上述实际移动失败修复了授权位置推进与客户端水平输入过滤；又补上动作47期间真实`/tp`取消，避免旧锚点拉回。第三轮观察客户端在进入世界前因securejarhandler启动异常退出，host在stage0超时，0次实际释放；该轮不计技能验证，没有补造观察端收据。



第四轮 `native-marksman-1791703832518` 已实际通过：host165、observer45检查，各16张渲染PNG；双方退出0，21项源码/资源/夹具指纹在启动前后相同。场景为本人初始FP、本人初始TP、取消、真实元素切换C2S、死亡及实际复活C2S、持续前进、前墙、真实`/tp`。每场景两次释放C2S只产生1个47动作，双方8组动作实例/start/duration/direction一致。



- 自然场景1/2与持续W场景6的21个服务端采样均匹配原适配曲线，最大误差 `2.6645352591003757e-15` 格，20tick终点5.071080396114816格；阈值仍为0.002。

- 场景6：raw KeyUp/forward20帧持续为真，动作中filtered水平输入为0；动作后继续持键5帧，raw=filtered=1，服务端恢复普通走动约0.90193格，然后松键归零。没有靠松开W通过位移检查。

- 场景7：前墙z6，服务端停在玩家碰撞面z5.699999988079071，实际移动2.199999988079071格；没有穿墙或补走被阻挡的位移。

- 场景8：实际执行 `tp @s 0.5 80 12.5` 后busy立即为0，目的地保持且水平range为0；取消/切元素同样停止位移，无迟发补弹，冷却保留。

- 场景5：真实ServerPlayer对象identity由64758322换为550041851，允许entityId6复用，返场后拍摄clean图。



最终原始收据：`build/guardian-native-marksman-client-smoke/host/marksman-evidence/native-marksman-1791703832518-host.json`、observer同目录对应文件。日志与源码快照：`build/guardian-native-marksman-client-smoke/run-20261011-153001-036/`。冻结汇总位于 `art/abilities/d2_skills_245048_20261010/marksman_single_sample_20261011/integration_record.json`。



人工查看了本人FP入口/恢复、TP、远端持续前进、墙/传送/复活的截图。场景偏暗，侧面拾弹视线墙遮挡部分画面；这只确认实际渲染、相机恢复和姿态清理，不能称握点或逐骨细节验收。墙clean画面贴墙，碰撞距离引用服务端轨迹，不以黑色截图代替测量。



`/tp`采用本机NeoForge `EntityTeleportEvent.TeleportCommand`窄处理；不会拦截传送本身，自用`connection.teleport`也不派发该事件。其它MOD直接调用低层位置API的传送未因此自动获得验证。



## 本次动作确认后的源链补查



已核清本技能 kind2C 的实际 tick 槽 `vtable+38 → F3E610 → context+48 → 6DAB60 / 10D2220 → B3580`。原整数输入转 float32 后除以原常量673200，再受播放倍率与选中view缩放；这没有证明整数输入的物理频率。最小缺口是 `BA93F0.RDX` 输入record首QWORD的生产者/频率，不能把当前20 tick适配升级为原版实测秒数。



后续只针对该 method5 入口的有界查询已实际执行：两个PE执行节的精确直接 CALL / tail-JMP 没有命中，唯一绝对回调指针是653A method5注册行234F190 / 签名28CC0BD4。它仍可被间接调用，因此该检查没有恢复输入record生产者，也不证明方法未运行。证据：`build/current-marksman-a9f9-clock-input-20261011/run1/ba93f0_input_origin_boundary.json`。



另对已与该技能队列相关的当前6492接口作了严格替代入口检查：真实 `80C3A2DB` 仅导出653A方法7..11，五个签名逐序匹配，完全不含 method5/BA93F0 的签名28CC0BD4。`B049E0@B04B1B..32` 的 typed6492 查询确实写 `main+798`，但只能约束队列接口，不能提供独立更新回调的RDX时钟record。实际 Marksman sender 对该provider的选择亦未观察。记录：`build/current-marksman-6492-clock-boundary-20261011/run1/marksman_6492_clock_boundary.json`，工具 `probe_6492_clock_boundary.py --out <全新目录>`。此支收束，最小缺口仍是实际间接宿主更新提供的首QWORD生产者/频率。



勘误：历史 `build/current-marksman-runtime-stages-20261011/marksman_runtime_stage_notes.json` 的 `/time_contract/initial_time` 将成功播放初值也写成了 `-FLT_MAX`。实际 `B26C0@B27D6/B27DA` 在成功选择后将 current/previous/step 清零，入口默认及失败重置才使用哨兵。历史文件保持，当前以 `build/current-marksman-a9f9-clock-20261011/run1/a9f9_playback_clock_contract.json` 为准。`state+15C` 是 request2E/marker13 条件阈值，既不是自然结束比较，也未绑定弹药/释放事件。



这次补查只改变源证据和上述勘误；用户确认的目标动作、已接入资源和生产代码均未改。



## 仍缺的原版证据



完整样例仍为false。相机最短缺边已再次复核：field25 → AED6 / AEDC → `entry+30` → resolved `resource+44` handler。FF3C定义的两个count为0，69个entry+30均为pending；FF37/83B570需要外部16字节wrapper的+8对象，该实际对象的+A0/+300行未取得。不能将定义模板的空值解释成游戏运行时没有FP。



见 `build/current-marksman-a9f9-field25-boundary-20261011/run1/a9f9_field25_source_boundary.json`。下一步限定为取得该动作实际有来源身份的非pending entry，继续核相机启动/恢复；不转去扫描其他技能或泛用actor池。



此前精确回调查询仅取得 FF37→AEDC selector0→83B570 的注册表23862B0/签名74F78CCD；6D3557是注册initializer。该旧限定查询保留于 `build/current-marksman-ff37-call-input-20261011/run1/ff37_call_input_contract.json`。



本轮进一步取得当前91A7接口的具体 typed 调用 `16423D0 → 16D75B0 → callback`，以及原 `10F1600` 构造16B `{zeroExtend(EDX), R8 pointer}` 的指令来源。精确调用点 `1A29595 → 16423D0` 的第5参数来自 caller R14D。caller入口跳入保护代码；最初63条局部确定指令停在 `0149268D: TEST RSP,0xF`，该中间记录保持。



后续保留入口栈对齐的两种条件，不预设原调用者的ABI余数；两路都通过原镜像只读节中有指纹的固定字节继续，总计234条有界静态指令（共享前缀计一次），均停在 `07AFA6BB: mov eax,dword ptr[rax]`。此时地址由两个原镜像QWORD算得 `-0x657C389D + 0xE57A38B1 = 0x7FFE0014`，已在镜像外；未读取、注入或模拟该外部值，未执行游戏。R14仍为入口未知值，尚未到达原owned body。R14来源、query是否选中FF37、refpair实际对象及相机消费者均未闭合。这个保护前缀的外部输入也没有与技能播放时钟建立关联，不能当作原版秒数依据。



两路与最终停点证据：`build/current-marksman-query-owner-alignment-20261011/run7/query_owner_alignment_contract.json`、`build/current-marksman-query-owner-alignment-20261011/image_run5/query_owner_image_prefix_contract.json`。工具分别是同目录 `probe_query_owner_alignment.py`、`probe_query_owner_image_prefix.py`，使用 `--out <全新目录>`；最后一支在真实外部输入边界收束，不继续泛用OS/保护代码扩展。



新证据：`build/current-marksman-ff37-typed-input-20261011/run1/ff37_typed_input_contract.json`、`build/current-marksman-ff37-query-owner-20261011/run1/ff37_query_owner_contract.json`、`build/current-marksman-query-owner-prefix-20261011/stack_run2/query_owner_stack_prefix_contract.json`。各工具使用 `--out <全新目录>` 复跑。



此外，实际原版完整姿态发布/混合、初始角色与武器的分支选择、最终世界运动变换、独立FP是否存在、握点/镜头/原版视觉及高延迟和出地面行为仍未验收。具体原生弹药消费者仍未知，作为可选内部机制审计保留，不作上述动作验收的必经条件。



## 本次激活开关与参数通知补查

只继续用户确认的A9F9动作。当前245048安装又实际重提取了13项直接相关资源，全部与保留原字节相同；原包、patch、版本、资源哈希、工具、日志和独立复跑报告已集中保留于 `art/abilities/d2_skills_245048_20261010/marksman_single_sample_20261011/activation_followup_20261011/source_followup_record.json`。其中`evidence_files`使用短索引文件名，清单逐项对应原路径、长度和SHA256，避免Windows长路径限制；原镜像、游戏EXE和已批准的大型BB工程列为有指纹的外部输入，未复制或覆盖。复跑各工具需原仓库依赖与这些输入。首次长路径复制失败的未完成目录与工具版本保留，未用于宣称归档成功。

批量复跑这些静态源合同：`python -X utf8 -B tools/destiny_skill_assets/latest/replay_marksman_source_evidence.py --run-probes`。默认先核对所有冻结输入；输出到build下全新目录。若build小文件已被清理，可加`--restore-missing`从保留副本恢复缺失文件；已有文件哈希不同时停止，不覆盖。大文件、游戏安装及Python依赖须仍可用。只运行源分析，不启动游戏，不构成技能验收。

原先位于动作初始化前的kind7C由`main+235 &1`控制，不是无条件释放事件。已补出3870元数据的真实注册写入桥，并解出92B默认操作流：原消费者将单个73操作解释为memcpy，本轮静态翻译出向aggregate+30复制60B的写集，条件默认+45=0，未执行构造器或memcpy。先前仅依据初始化清零就称最终开关为0的run1结论已撤回；这次有独立默认流证据，但仍未观察动态修饰后的实际main+235。

同一物品的三项修饰中，3446选择原A9F9程序；3861条件写expected3870输出对象+40..43；3849选择两个参数键`461BBBF9/45C6B607`。它们经本技能wrapper的8761查询命中32240/8760的索引1/4，配置值1被广播为四个float1。95CE/E0710是查找失败时的备用路径，不能当作这两键的实际配置主路。原08D3B0写入公式与875C实例576/720的+20向量位置608/752对应，A6A3 getter确实读取该向量。

3861的实际u32是C579B652，不能按名称、外观或数值给它装填/释放语义。另核出B027B0把main+1F0与3870类型交B040C0、96B850组成引用；随后6D2F30/6D2F70仍是动态callback，尚未证明该引用就是3861当次写入的输出对象。FA3550与条件B02C20读main+230，仅是候选消费者；B02C20的一层17EA4A0转交也没有补上同对象或具体弹药语义。不越过这条缺边把C579B652接成事件。

上述是条件源链。2C6B30先要求modifier+98有效；08D920还要求运行时032A3680对应bit为1。该位图槽位索引来自receiver+2C低13位，原DA1F0将创建输入ECX写入+2C，不能用8760 compiler类型ID替代，也不是源参数索引1/4。当前源模板FFFFFFFF和离线镜像的冷值均不是实际游戏值。未执行原版注册、cache、actor创建或写入。

写入后的typed98D2/A6A3引用可继续到E01B0/DFF00，再条件接本wrapper的95CE ordinal4/95B1:12/1448EB0，尾部为E04B0。真实connection11/17把两getter连接到95B1观察器0/6；E04B0要求95AF的两条运行引用精确匹配才通知。其实际引用发布尚未接上。该主组件8760与kind7C的2E08组件不同；共享79BBD0只证明组件通知接口，参数索引1/4也不是通知bit索引。

E04B0后续的E0C20按95A9行0/6的源掩码1/64合并运行更新位图，并在CE为0时进入DF760的95C5关联通知路径；DF760内部仍有观察器匹配及变化条件，实际匹配、排队和调用未验证。这不是直接恢复弹药。95A9是28×112B计算表，与10×32B的95B0输入表分开。独立复核纠正了首份dirty报告将后一表步长写为48的错误，原工具/报告保留，新v2目录重新运行；没有用编译成功掩盖格式错误。

另补出时钟相关的真实typed接口桥：玩家pattern80C304B0与猎人80C304B9都在95C5查询的row499指向30000/653A/A2D9，其唯一owner是653A:5/BA93F0；95B1的A7FE也确属95C6/95C5。两者不是仅因方法签名相同就关联，但parent范围不同：技能wrapper36BB8的95C5配置是8760、95B1和340E，没有653A。故仍不能称DF760已调用BA93F0，也不能由此给动作补上实际秒数；具体回调选择与BA93F0首QWORD时钟记录仍未闭合。

仅再读DF760的两个直接owned callee：640EC0条件更新parent-holder+1F20位表；63F3C0条件建立typed80809444的8B记录，写DWORD+0=EDX、byte+4=R8B。本条E0C20路由传入0/0。两函数体均不直接生成callback pair或BA93F0时钟首QWORD；没有继续扩展后续分配器、helper或dispatcher，也未把记录建立当作实际派发。

本次未改用户批准的BB、运行时动画、原始53动画、生产代码或测试夹具；此前实机八场景的21项来源指纹仍一致。本轮是源链解码及独立复跑，没有新增游戏验收。原生拾弹/全武器装填消费者、实际释放时点、原版FP/镜头/完整姿态与世界单位仍有缺口，完整样例继续保持false。

上述批量入口已实际执行退出0：14项静态源报告均与冻结报告一致（仅输出路径不同），未恢复或覆盖任何文件。收据已逐字节保留为`activation_followup_20261011/batch_replay_receipt.json`。这是复跑工具验证；本轮未启动游戏，未新增实机验收。


## 可选的装填消费者交叉检查与停止条件

用户纠正后的范围：下面只检验“闪身是否连接到这四个已知弹药目标”这一假设。它不是技能动作样例的前置条件。闪身动作资源可能只负责动作和生命周期；请求、状态或效果层可能由其他系统处理装填。这些是允许存在的架构可能性，当前没有确认本技能实际采用哪一种。不能因四目标没有连接就否定技能事件，也不能要求一定补出最终弹数字段store才能继续动画工作。

本次再次核对[Bungie Update 9.1.5](https://www.bungie.net/7/en/News/Article/destiny_update_9_1_5)的Hunter/Class Ability说明，公开行为是激活时拾取附近弹药并装填所有武器。这足以标明公开的功能触发阶段，但不提供245048内部函数、精确帧或回调身份。MOD可据此使用明确标记的服务端激活事务，与动作同步；不能把它写成已经恢复了原版内部事件链。具体动作时钟、FP/镜头、姿态组合、位移及中断仍须各自验证。

停止从kind7C、dirty和95C5通用入口逐层外扩。先使用现有武器补弹研究作为可识别的消费者参照：700C50计算容量、当前弹数、备弹和每次装填量的min，A3A5C0接收转移量，A39BA0将新弹数交700FA0。这些原函数分段已逐字节核对当前stage3映像，与保留的武器研究一致。最终受保护弹数字段store仍未恢复，不能称完整原生补弹已经执行。

若要声称某函数确实执行补弹，识别标准才是同武器、同实例及实际数值连接；这不是识别动作激活或结束事件的通用必要条件。当前普通换弹参照在700F5A向A3A5C0传入ECX=R12D的32位实例标识、EDX=newAmmo-oldAmmo；700F68向A39BA0传入同一实例和signExtend16(newAmmo)，后者可见的后续调用是700FA0。实例标识不能替换成未定类型的对象指针。700C50的R14入口建立、A39BA0的入口参数保持及700FA0最终store仍受保护，当前只认计算和调用点证据。普通换弹是识别参照，不要求即时闪身经过其时钟/动画流程；共享签名、组件类型或通用通知也不能直接获得补弹语义。

两端的有界交叉检查已经执行：冻结既有闪身回调/候选集合，只反查这四个弹药目标。当前partial stage3镜像的两个PE执行段内，8条经PDATA原指令边界确认的直接调用属于7个owner，与冻结闪身源集合没有直接交集；这7组owner中也没有4个已知闪身标识的立即数命中。无PDATA的16F7DA跳转只保留为拒绝项，没有继续追踪。

补充覆盖同四目标的另一组引用形式：非执行PE段内8字节对齐的绝对VA指针为0；两个执行段内经owned原指令确认的RIP相对内存/地址引用为0。数值上命中的9个rel32候选实际是上述8条直接CALL及1条无PDATA JMP，不能当作RIP引用。此结论仅限这些明确的编码形式和当前离线部分镜像，不排除动态、编码、间接或尚未恢复的路径。

因此这条可选分支收束为“现有源集合未连接到四个已知弹药目标”。它既不证明事件不存在，也不把功能触发阶段重新归为完全未知：公开行为仍是激活时；内部精确帧和机制未确认。后续若重新检验这四目标假设，须先有直接相关的新证据，不沿新队列、注册器、未选定callback或保护入口自动扩展；其他动作生命周期和功能阶段证据可独立推进。冻结工具、依赖、小型证据副本、独立复跑及严格比较差异保留在`art/abilities/d2_skills_245048_20261010/marksman_single_sample_20261011/ammo_join_20261011/ammo_join_record.json`。冻结报告及README的重开条件仅适用于该实验，不作为样例整体门槛；范围纠正另存`marksman_single_sample_20261011/ammo_consumer_scope_correction_20261011.json`，原报告未重写。原解释器与独立环境的版本差异单独记录，不删除字段来伪造逐字节一致。

本轮只改变研究工具、证据和工作状态。已批准BB/运行时动画及此前实机来源文件保持指纹一致，没有新增实机验证。具体原生补弹机制/精确帧继续列为未知，四目标查询不再阻塞动作工作；FP/镜头、完整姿态、时钟/世界单位及剩余动作场景仍有缺口，完整样例保持false；四元素体系也未完成。
