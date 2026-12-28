# Solar Grenade 2216698406 整技能客户端验收准备

2026-10-15更新：用户已撤回完整前禁测限制。允许开发编译、绑定检查、最小运行/画面诊断；本文件下文的“禁止运行/未编译”仅记录旧状态，不再限制开发诊断。完整技能验收要求继续保留。当前阶段和缺口统一维护于`SOLAR_CONTINUATION_2026-10-13.md`顶部阶段表，诊断成功不能标记最终验收通过。用户随后取消录像需求，后续采用真实客户端截图与同次施放阶段记录，不再以提供原作录像作为继续实现的条件。

当前状态：整颗MC路线已完成实际FP/TP施放、同cast远端观察和自然结束/切换清理的开发诊断，`NativeSolarMaterialGl.RUNTIME_ADMITTED`、`WHOLE_SKILL_TEST_ALLOWED` 均已为 `true`。正常路线和诊断覆盖开关独立，正在用 `solarGrenadeNormalRuntime` 复查不依赖诊断覆盖的运行。最终原作视觉保真验收仍未宣称通过。当前固定资源为 `source_run12`，catalog SHA256=`f79a0005feb60518ad3a3ac56e67589f42b42b47161acf7b14fc6b38baf62318`。

下文保留的是2026-10-14的准备记录和扩展场景清单；其中“尚未启动/编译/执行”和旧false门禁不能作为当前事实。每个扩展场景必须按实际证据单独判断，不能将完整FP/TP主流程通过扩展为整张清单通过。

画面复查发现此前共享诊断漏装已有PlayerAnimator运行依赖，TP角色手臂静止；“TP动作完整通过”结论撤回，火场/清理证据继续按其本来范围使用。启动器现默认启用`-PplayerAnimatorCompat`，完整诊断会拒绝缺少动画运行依赖的环境。修正后的同次施放以续接文档中的run69及后续实际画面为准；编译期API和本地存在JAR都不能替代实际加载。

当前已执行：run69正常模式双客户端FP地面/TP墙面，同次施放远端抬臂/前投/收招、本人及敌对材质选择、实际弹体与持续场、到期20ticks无残留均获得记录和所查画面支持；run70/71进一步完成台阶场景TP/FP正常模式复查。下表其他扩展场景仍须各自证据，不随主流程自动通过。

## 实际入口

使用正常客户端 `runClient` 与实际服务端技能请求，进入守护者技能配置，选择烈日元素的烈日手雷（hash `2216698406`），通过 `AbilityClient.GRENADE`（默认 Z，可在设置改键）实际施放。本轮不创建独立 particle/层播放命令，也不直接注入 lifecycle 包替代施放。动作、付费、实际实体、碰撞、场地与停止必须全部来自服务端正常业务。

另已准备 test-only 最小完整流程入口：`nativeSolarGrenadeFullClient` / `nativeSolarGrenadeFullObserver`（两者均需 `-PgameTests`，当前禁止运行）。caster 使用 `SolarCaster` 与独立 `build/solar-grenade-full-client/caster` 目录，加载测试世界 `solar-grenade-full` 后按 vanilla LAN API 发布25596；observer 使用 `SolarObserver` 与独立 observer 目录连接127.0.0.1:25596。caster 等真正 observer 连接并执行 test-only ready 命令后才发正常 `AbilityRequestPacket(1)`，串行完整 FP地面/TP碰撞两次施放；observer 不发能力包，按真实远端 owner/cast 身份检查同两次同步全流程。

QuickPlay 首次加载所需 `level.dat` 已作纯文件准备：`src/gameTest/resources/solar_grenade_full_fixture/level.dat` 和同目录 `level.json` 保留合法1.21.1/DataVersion3955 的世界生成与维度声明，只修改测试名称、出生点、昼夜天气和测试规则，不复制任何 region/chunk、玩家或旧验收结果。已复制至 caster 独立存档目录，SHA256=`333db20212a80a288f219d377bc1dfb071727bbab7d2a5db28b0ba3f9f5560d5`。`tools/destiny_skill_assets/latest/prepare_solar_grenade_full_world.py --prepare-world` 可在新目录重新准备；若现有 `level.dat` 已被游戏改写则拒绝覆盖。只写入了声明文件，尚未加载或运行这个世界。

`SolarGrenadeFullFixture` 只在 gameTest sourceSet 且显式 fixture/harness 属性开启时注册准备命令；它配置技能、清晰场地、三只真实不燃烧尸壳和预算，实际施放仍须走生产服务端支付/释放/碰撞路径。`NativeSolarGrenadeFullClientHarness` 必须看到 CAST→RELEASE→实际tracked projectile→FIELD→100ticks场地→完整退休，捕获最终 `RenderFrameEvent.Post` 的真实截图，保存 `solar-grenade-full-acceptance/{caster|observer}/timeline.jsonl` 与 PNG，包含请求的截图身份及实际拍摄时的 phase。它不修改任何 admission flag、不模拟粒子、不注入 lifecycle packet；最小流程完成日志也明确不等于下表取消/重载等扩展场景全部通过。所有入口目前均未启动或编译。

每个场景使用服务端实际发布的 cast ID。两客户端均确认同一颗手雷完全退休且 PNG 写入后，才向 test-only 服务端屏障报完成；caster 必须等待双方 `CASE_ACK` 后才能开始下一场，避免观察者较慢导致身份串场。活动阶段 PNG 必须匹配新的 completed-frame serial、当前 gameTick 和同 cast；退休 PNG 必须匹配新的无 cast 完成帧，文件名含该 serial，不接受上一颗手雷的旧帧回执。

自动流程还要求同一 cast、严格同一 completed-frame serial 的粒子 Collector 实际 CPU births/updates、GPU birth/update/prepare dispatches、raster draws 与实际源 tag；持续场20/60ticks期间均需真实粒子 raster 提交。只有实际选中了 GPU source 时才要求其三类命令，声明候选不强行同次全部播放。最终日志为 `FULL_FLOW_COMMAND_AND_RECORD_EVIDENCE_COMPLETE_REVIEW_PNG`；这只证明整个实际流程、记录推进、命令提交与截图屏障完成，仍需检查真实截图，GPU 命令提交数不能证明像素正确。当前这些接口仅已写入源码，未编译或执行。

`nativeGrenadeSmoke` Gradle 配置只设置旧 `destiny2mod.nativeGrenadeSmoke` 属性。`NativeGrenadeSmoke` 类的注释明确为 Work63 单深度诊断，使用固定一秒寿命、固定随机数和单层 draw，入口来自 `NativeGrenadeExplosionPreview` 的脉冲爆炸候选。它不覆盖本次烈日整颗技能，不能作为整技能验收入口或完成证据。旧 `/d2native explosion`、分层 preview、A7BD 单粒子 harness 均不用于此验收。

## 必须一次覆盖的完整流程

| 场景 | 实际操作 | 必须记录的结果 |
|---|---|---|
| 本地第一人称 | 完整施放→实际松手/投出→地面碰撞→持续场100MCticks→消失 | 同一个 cast identity 的 CAST/RELEASE/FIELD/CAST_END/STOP、动作和手腕已接受姿态、源粒子/灯/屏幕/声音/材质覆盖及最终清理；不能只录爆炸帧 |
| 本地第三人称 | F5 后重复完整流程，前/后视角各一轮 | 原技能挂点实际跟随身体；仅按可达原分支触发资源，不要求条件候选同时播放 |
| 远端完整同步 | 两客户端，观察者从施放前就在附近 | 观察者看到真实投掷轨迹/碰撞/持续场/停止，不能另造本地 cast 或重新付费 |
| 晚进入观察 | 观察者分别在投出后、场已开始后进入追踪 | 服务器原始时间戳回放；不得重播已经结束的施放，不复活过期场；缺失 tracked projectile 时保存创建快照 |
| 本次收招 | 松手成功后正常动作结束 | CAST scope 退休，合法 projectile/field 继续至实际服务端终态；source95B99 拷贝发生在旧 scope 清理之前 |
| 本次取消 | 施放释放前取消；释放后切元素/死亡/换维度各一轮 | 释放前无合法 projectile/field；明确业务清理停止本 cast；无迟到包复活、残音错误跟踪其他分配或残留屏幕 |
| 多目标与遮挡 | 持续场中放多个目标，另有墙后目标 | 服务端现有伤害/灼烧仍权威；Work27/29 筛选与 presentation 对应真实目标/LOS，同一实际 target 身份不重复制造 |
| 多 cast | 两玩家同场分别施放，另录重叠与不同位置两种 | 每颗 cast 的 Registry/源空间/随机/Work/音频/模型槽独立；全屏后处理最终共同 camera-space 合成 |
| 第一人称手覆盖 | 实际 NativeGuardianFP 技能手臂与随后 vanilla 持手状态 | 本帧实际顶点捕获，hand projection/depth 与 draw 一致；`renderLevel` 尾统一后处理也覆盖本帧手，不使用前帧缓存 |
| 不显示手 | 隐藏界面/第三人称完整流程 | 整帧 finish 仍执行，不能因为没有 hand draw 而跳过屏幕、声音或清理 |
| 空间与环境 | 近墙、贴地、坡面、不同天空/雾、不同距离与较大世界坐标 | 同 cast 相对源空间，实际相机/depth/MRT/天空雾输入，无固定世界原点或 actor-position socket 替代 |
| 资源生命周期 | 活跃场时资源重载、离开世界/重连 | 同实例释放、无重复注册/残留 jobs；重载若失败应整技能拒绝，不能回退旧单层效果 |

当前 MC 数据适配为释放 tick7、伤害2、半径3、持续100ticks、间隔10ticks、灼烧10、冷却900ticks；它们是 MOD 数据，不宣称原游戏原始战斗参数。画面检查要保留源材质透明/裁剪分支：33394/3339A 默认 cutoff0 对阈值.5、32A9B 默认 alpha0 经实际材质默认复制与其 TFX 输出后仍 discard；不能为“看到模型”强行置1。Work5 可达追加程序按四槽真实选择为 A6F1，其他四材质仍为声明候选，不能同时播放充数。

每场景的回执保存客户端与服务端日志、版本/源码与资源 SHA、cast 身份和时间线、FP/TP实际截图及终态资源计数。开发诊断允许针对明确假设运行最小场景；当前执行状态见续接文档，不再要求录像。
