# 新版营业时间的控制动画与音频修复

> 前文保留各阶段的实现和验证历史。当前 RTPC 接通状态与剩余边界以文末“2026-10-09：原 RTPC 真实声道接通与最终双模式证据”为准；早期 `1.38s` 起转与“RTPC 未执行”记录不代表当前实现。

本轮仅使用新版命运 2 的 `weapon_1345867570`，源目录为 `E:/A1/weapons/workbench/1345867570/runs/latest_20261007_1345867570`。没有借用其他枪的动画或音效，没有编造骨骼动作，也没有改成按固定速度播放。

当前已通过实际客户端门槛并完成原控制准入。仓库运行资源、原始制作目录 `converted/first_person` 和 authoring resourcepack 三处现存运行副本的 `source_progressive.runtime_enabled` 都为 `true`，最新发布记录为 `build/sweet-business-repair-20261008/control-final-publish.json`，共发布一把武器。最新实际控制结果保存于 `build/weapon-visual-repair-20261008/sweet-control-final-acceptance.json`，音频结果为同目录 `sweet-audio-acceptance.json`。首轮发布与检查文件保留作历史记录。

最新控制检查实际完成 12 次确认射击、11 帧半 ADS、99 次每帧只推进一次检查，12 次原随机输入调用与射击数相等，换枪清理通过。音频检查实际完成 43 次射击和 43 次原音粒，射击间隔从 `166 ms` 缩短到 `66 ms`，实际起转累计 `1380 ms`，两轮腰射/ADS 声音生命周期通过。

## 已确认的原因

音频源银行 `80D53D9A` 的进入事件 `CB3AE0D0` 同时启动射击主体和起音，伴随事件 `824189BC` 结束对应主体并启动收尾。第一人称主体最终到达 `83619100`，这是连续随机容器，`eTransitionMode=5`（TriggerRate）、`eMode=0`、`eRandomMode=0`、无限循环、`wAvoidRepeatCount=1`。三项原始音粒的节点为 `841768267 / 1024243323 / 285117143`。虽然资源保存了权重数值，但 `_bIsUsingWeight=0`，因此实际为等权。远端视角有两个同类容器 `332159663 / 1018895574`。

旧消费者只从这些媒体随机抽取一次，再让选中的 OGG 按文件自身时长无限循环。这会丢失 TriggerRate 的音粒边界、避免重复语义，也不会跟随武器实际射击提速。

修复后的通用转换器保留原始播放列表和避免重复数，生成独立的单音粒事件。消费者在每次 MC 实际确认射击时抽取并播放一次对应原音粒，起音仅在本次持续射击开始时播放，松开或结束后播放原伴随事件。其他真正连续循环的容器仍保留自己的循环路径。默认音粒音高为原媒体音高；没有通过写死倍率改变音频速度。

这是 MC 射击节奏适配，并未执行 Wwise 原 RTPC、DSP、seek 和全部 mixer。资源继续明确保存这些未执行项，不应据此称为原生混音完全一致。

动画方面，修复前该枪已有七条经过原始解码器检验的控制曲线，但 `source_progressive.runtime_enabled=false`。这使实际状态机仍只消费每次射击的普通主动画，未启用原控制合成层。现在完整控制已经准入启用。HIP 主动画是 `80A8A1CE`，其层为 `80A8A1E0 / 80A8A1E6`；ADS 主动画是 `80A8A1E2`，其层为 `80A8A1E0`。HIP/ADS 待机为 `80A8A1D0 / 80A8A1E1`。独立枪管旋转是已接入的 `80A8B76D`，不把它冒充整套射击控制。

## 已完成的可复核检查

- Python 音频回归：16 项，15 项通过、1 项既有可选 fixture 跳过；覆盖 TriggerRate 模式、权重启用标记、避免重复和不支持的嵌套路径。
- 独立 Java 实际选择器：避免最近两项重复的 1000 次抽样、权重抽样 10000 次及无效随机输入全部通过。
- 生产音频 session、原 firing gate 与服务端通知消费者的独立 Java fixture：6 次确认射击使用 `167→140→100→67→500 ms` 的变化间隔，提速和 perk 降速均未重播起音；HIP/ADS 原 provider 槽位切换、原 firing gate 的连续计数及实际间隔、松手/切换实例和槽位/换弹清理通过；6 个自身服务器回声全部没有重播，远端两组原音粒和枪身/枪口事件保留。测试替身仅提供 MC 时钟、物品、声音引擎和传输，`actual_client_test=false`。
- 重新转换实际新版资源：本地 1 组、远端 2 组，共新增 9 个独立音粒事件。9 个事件均为单独原媒体，OGG 引用闭合。共享 `sounds.json` 其他武器事件逐项比较保持一致。
- 原执行器 compositor + FK + 未舍入 Python mapper：60 个 HIP/ADS/中间瞄准权重、层权重及层时钟样本；原矩阵闭合误差约 `5.42e-15`。
- 实际 Java 控制播放器与上述原执行器对照：60 个样本，最大最终源位置差 `0.000006820479` 模型单位，低于门槛 `0.005`。

证据目录是 `build/sweet-business-repair-20261008`。其中 `audio-install.json`、`audio-closure.json`、`native-oracle/summary.json`、`native-java-result.json` 和审阅用的 `bundles/weapon_1345867570.json` 可直接复核。审阅 bundle 本身继续保留禁用标记；实际发布器在通过门槛后生成启用的运行资源。Gradle 与实际客户端由主任务执行，原控制已经准入，以下命令保留为可重跑流程。

## 实际客户端与准入命令

本轮以下检查和发布均已执行成功。在仓库根目录可重跑完整控制及原随机输入检查。审阅 bundle 注入仅存在于 gameTest，生产状态机、确认射击输入和渲染均为实际消费者。

```powershell
.\gradlew.bat runSourceWeaponClientSmoke -PgameTests -PsourceSmokeScope=control_progressive -PsourceWeapon=weapon_1345867570 -PsourceControlStage=build/sweet-business-repair-20261008/bundles
```

结果为 `build/fallen-client-smoke/native-control-progressive.json`。必须包括确认射击、半 ADS、原随机事件每次射击调用一次、每渲染帧只推进一次、实际相机响应及切枪清理，不能用纯 JSON 检查替代。

再检查持续腰射、持续 ADS、实际射速提速、两次音频进入/刷新/退出，以及原音粒计数与实际确认射击数一致。

```powershell
.\gradlew.bat runSourceWeaponClientSmoke -PgameTests -PsourceSmokeScope=requested_batch -PsourceWeapon=weapon_1345867570
```

结果为 `build/fallen-client-smoke/requested-batch-acceptance.json`；新增 `original_trigger_rate_grains` 和 `grain_round_cadence`。这是本地实际输入检查；它不单独证明远端多人音频和原版混音听感完全一致。

两个实际客户端检查完成后，使用已有严格发布器启用控制。发布器会再次核验 bundle SHA、原控制资源 SHA、原执行器结果、原随机事件调用次数和客户端结果，不允许未经验证直接把标记改为 true。

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline'
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/publish_source_controls.py --repo . --bundles build/sweet-business-repair-20261008/bundles --resources E:/A1/weapons/workbench/1345867570/runs/latest_20261007_1345867570/resourcepack --client build/weapon-visual-repair-20261008/sweet-control-final-acceptance.json --native build/sweet-business-repair-20261008/native-java-final-result.json --inventory build/sweet-business-repair-20261008/roots.json --receipt build/sweet-business-repair-20261008/control-final-publish.json
```

纯 Java 对照使用已有 `NativeControlPosePlayerSmoke` main；如共享 mapper 后续变更，应重新导出原执行器 fixture 并复跑 Java 对照，不能沿用旧实现的通过记录。

## 连续射击和枪械数据隔离复核

`NativeSourceStateMachine` 首次射击保留原片段起音，后续每次实际射击从当前姿态过渡到新一轮原片段；完整控制器保留同一武器实例的原参数状态，并在渲染更新中读取当前实际射击间隔。HIP 与 ADS 在同一射击相位合成，切换瞄准不会重新创建音频会话。`SourceAnimationProviders` 每次从当前选中 perk/槽位重新求值；动画时长不作为射击冷却来源。松手与换枪的清理边界由 MC 输入适配器负责。

持续音频的宽限时间改为每次确认射击重新读取 `GunData.getShootInterval(owner, mode)`；此前只缓存基础 RPM 的 `fireRateTicks`，可能使低速起转或降低射速的 perk 在下一发前提前结束声音。该读取不修改武器数据。

`ServerMessageGunShoot` 正常发送路径已排除射手自身；其消息只携带用于展示的武器栈，没有弹药同步等服务端专属状态。消费者增加了自身通知的忽略检查，因为本地确认分支已经完成动画选择、枪身事件、声音及原 firing gate 通知。远端事件仍照原路径处理。

音频转换只写对应音频定义、音频运行资源和 display 声音片段；本轮安装仅合并该枪的声音事件。`gun-data-isolation.json` 记录音频修复后的四个原有枪械数据/perk/索引资源 manifest 哈希未变，安装副本与源 pack 一致：自动射击模式、`base_rpm=360`、最终基础 `rpm=900`、`spin_up.time=1.38` 以及三个 perk 列保留。此隔离检查在原控制准入前执行；当前启用状态见 `post-admission-audit.json`。

上述可重跑 fixture 是 `tools/weapon_pipeline/check_sustained_audio_dispatch_java.py`，实际结果为 `build/sweet-business-repair-20261008/java-dispatch/result.json`。fixture 的 firing provider 值是明确的操作输入探针，不作为本枪原参数的新来源；本枪原控制合成与 FK 对照使用前述原资源 oracle。

## 准入后的实现哈希复核

已逐项核验最新发布记录中 18 个动画相关实现 SHA，全部与当前源码相符。当前共有 `NativeObjectPoseMapper.java` 的 SHA-256 为 `10699fee33e5e4c2b6a5eaf7d806fcc61a479ffd272fc12b9850adb47579c1dd`，与最新发布记录一致。Mapper 注释变更和后续共有 `ObjectAnimation` / `ObjectAnimationChannel` 动作交接修复后，均重新执行 Java/native 对照、实际控制客户端与严格发布，没有直接修改准入标记。当前客户端记录为 12 次确认射击、12 次原随机调用、11 个半 ADS 帧、91 次每渲染帧唯一推进检查；峰值相机响应约 3.90147°，切枪清理通过。最新发布记录引用的实际客户端结果与原 Java/native 结果文件 SHA 均逐项核验。

另用当前共有 Mapper 和当前控制播放器重新独立编译 Java，再对该枪现有契约重跑 60 个原执行器样本，没有重导枪体。最新结果 `native-java-final-result.json` 与首轮 `native-java-result.json` 完全一致，最大源位置差仍为 `0.000006820479` 模型单位。三处现存运行副本的启用状态、18 个实现哈希、最新证明文件哈希和两项实际客户端摘要统一保存于重新生成的 `post-admission-audit.json`。本枪没有 `converted/native/weapon_1345867570_runtime.json` 副本；发布器仅同步存在且语义匹配的源副本，并已包括 authoring resourcepack，避免后续安装覆盖准入结果。

这些证据证明控制播放、动态射击节奏和音频分派已在当前 MC 客户端贯通；没有把尚未执行的 Wwise RTPC/DSP 或与命运 2 的逐帧视觉/听感完全一致当作已验证结论。

## 2026-10-09：BUSINESS-01～04 继续贯通

新版源仍是 `E:/A1/weapons/workbench/1345867570/runs/latest_20261007_1345867570`，本轮没有使用旧导出途径。本轮发现此前 `immediate_root` 音频筛选保留了主要射击容器，却跳过 `80CF753E` 的条件工作节点。新增 `source_sequence_audio.py` 从原类型节点、祖先范围、原 sound descriptor 的 entry/companion、银行媒体及原随机列表编译 `sequence_gates`；标准 `source_weapon_audio.py` 持续武器流程也调用它，避免后续导出丢掉此次修复。

| 原 sound 资源 | 原条件（均还有 equipped 门槛） | 本轮消费者 |
|---|---|---|
| `80D53DA1` | `weapon_firing > .9998999834` | 机械单媒体循环、四项随机连续列表、原伴随收尾 |
| `80D53D9E` | `(0.3 * magazine_capacity - rounds_loaded) * equipped > 1.0001000166` | 原低弹量声音进入/退出；源祖先没有 firing 门槛，停火不强行关闭 |
| `80D53DA4` | `heat_up > .5001000166` | 原持续热量层；热量原 cubic 表达式、rise `.05/s`、fall `.085/s` |
| `80D53DA7` | `spin_fraction > .9799000025` | 越过原满速门槛时播放原单次媒体，退出后可再次进入 |

另一个 `80D48628` 条件节点仅调用原 `SetAkProp`，仍记录为未执行的 property dispatcher；不将它改造成猜测的声音事件。共输出并安装 42 个原 OGG（含远端单声道副本），资源继续保留所有未执行 RTPC 的原 XML 和缺失伴随目标证据。

`NativeWeaponSequenceAudio` 与 `NativeSequenceAudioState` 现在实际执行源表达式、插值、范围及 descriptor 生命周期。会话归属于世界、实体、槽位和武器实例，远端每次确认射击更新通知中的物品快照，本地每帧读取当前手持物品，避免首发弹量和 perk 快照冻结。完成的单次声音释放引用，播放列表只在实际声源曾启动且结束后选下一项，避免异步加载时每帧重播。切枪、实体移除和换世界停止所属声音；换弹入口仅中断 firing phase，保留同实例原热量状态，按原 `.085/s` 下降，不瞬间归零。`voices(owner)` 同时公开真实 `SoundManager.isActive` 证据，不能仅根据 gate 激活就声称声音已播出。

独立枪管 `80A8B76D` 的原控制、映射和 `.45044684410095215s` 下降半衰期保持原值。`NativeWeaponLayers` 的时钟改为独立帧调度；枪体未绘制、第三人称或离屏时仍衰减并停在最终角度，渲染只取当前姿态。已确认射击消耗最后一发子弹后，不再被“剩余弹量为零”提前掐断本发原旋转输入。每次实际射击不重建或归零该枪管时钟。

满速材质已找到实际源消费：两块 mesh 使用 `80CF6829`、`gear_variant=41`，原 TFX outputs `6 / 10 / 12` 引用 `BF74EA1A`，之前被 neutral 0 替代。本轮通过 `source_spin_inputs.py` 与 `source_spin_materials.py` 恢复这六个原 AST 消费，保留原贴图、几何和表达式。输出 6/10 在停转时是灰色 `.783238`，满速时分别为原橙色 `[1,.24861103,.021126986]`、`[1,.257461,.035211027]`；输出 12 为 `0→1`。这是原始材质运算，并非另外设计的颜色动画。

声音、材质和实际射速共同使用同一实例的原 `BF74EA1A` producer。当前版本 `80CEDE09+0x53C0` 的声明关联 `80CEA566` accessor、`80802A9B` owner、selector 12；getter `006EDCA0` 读取实例 `+0x1318`，writer `006EE150` 根据 barrel phase 更新该标量。原定义恢复出 rise `1.75s`、fall scale `1.5`，即 fall duration `1.75/1.5s`。只有原 phase 1 上升，其他 phase 下降。getter 的 valid 返回值在 0/1 为 false，但 float4 输出始终写 0/1；满速没有被误清零。

`SourceSpinUpMath` 保留原 float32 算术次序：rise 为 `f+dt/rise`，fall 为 `f-dt/(rise/fall_scale)`。`006EFF30` 的原 Spline4、saturate、阈值和属性插值已接入 `GunData.getShootInterval`，并贯通精准度、爆炸弹间隔、射程及催化 flinch 的满速消费者。原 selected translator 将基础属性写为 `6/s`；原最大射速 perk modifier writer 仍未恢复，因此最终 `15/s` 仍明确来自此前用户允许的补充值。该数值没有用于反推原曲线。原资源默认 property 0/1 均为 `10/s`，selected translator 未加后续 modifier 时二者均为 `6/s`；这两项证据与运行补充上限分开保存。

MC 的实际确认射击、扳机、换弹／空仓／收枪权限映射为 phase 输入，未声称移植完整原触发 scheduler。客户端消费现有 owned firing-input phase，远端使用服务器校验的 trigger 与 accepted-shot 通知；服务器用自身实际 trigger／eligibility 推进同一原算术。射击冷却本身不会切断 phase。原生 profile 不再每发累计或断档归零，松手保留连续下降，换实例、draw、世界／资源生命周期清理。客户端采用无 28800 秒取模的双精度持续时间，旧 shader 时间消费者归到同一 firing epoch；服务端显式处理 logout。原独立 rotor 的 `.4504468441s` 半衰期保持分离。`source_spin_materials.py` 同时生成 GunData 与原材质 graph 的 profile，标准新导出在写当前 gun data 后自动刷新，两类消费者不再保留不同的 clock。

## 2026-10-09 本轮验证与边界

独立 Java 使用实际 Minecraft/NeoForge API classpath 编译通过。`build/business-completion-20261009/sequence-state-check.json` 验证四类 gate、原热量插值（12s 为 `.5999995`，松手 2s 为 `.429999`）、100 次原 avoid-repeat 选择、最新弹量/容量读取及缺输入 fail-fast；`spin-material-check.json` 验证两个原 chart 的六个原材质槽均实际响应共享 spin 输入。

主任务随后在实际 MC 客户端执行了 `business_cycle`，记录在 `build/bow-business-repair-20261009/business-diagnostic/actual-client-receipt.json`：157 次服务端确认射击、1959 个渲染帧、四类原 gate 均触发、17 类事件实际进入声音引擎；中途松手、重启、满速切 ADS、停转、补满弹量退出低弹量门槛和切枪清理通过。已有服务器 tracking 消息驱动离屏远端 owner，119 帧原时钟推进及实体移除清理通过，GL 错误为 0。该次未启用光影；其 `reload_requests=0`，因此只作为补满弹量和切枪证据，不冒称真实换弹请求已覆盖。材质共享 producer 合入后的最终光影实机结果由主任务另行记录。

随后恢复原 producer 的证据在 `build/business-native-getter-review-20261009/oracle`。当前原代码执行通过 8 个 getter、514 个真实 scalar VM、108 个 rise/fall 算术、771 个原 rate consumer 和 2700 个持续 clock 帧；仅 stub security cookie。`native-spin-source-check.json` 对当前生产 Java 再核验全部 108 clock／771 rate，float bits 完全一致。六项材质槽和四类音频门槛也用新 profile 重跑通过。上面的实际客户端记录是恢复 producer 前的 baseline，最终双模式实机由主任务另记，不能拿 baseline 冒称新时钟已验收。

尚未证明或未执行的是：原最大射速 perk modifier writer、完整原触发 scheduler，其他仍标 host adapter 的 engine getters、Wwise RTPC 缩放与总线/DSP/seek/完整 mixer、原 sequence flags VM，以及多个媒体之间的原 sample-accurate crossfade。四项连续随机容器目前保存原列表与 avoid 规则，用 MC 实际 voice-end 调度；这与原逐采样无缝调度仍有边界。静态原 volume dB 和 pitch cents 每个实际 voice 只应用一次；未重复执行总线混音。实际 tracking 消费验证不等于真实多人听感或命运 2 逐帧画面/混音完全一致。

本轮最后生命周期复核补上资源热重载和快速切枪：`RegisterShadersEvent` 的既有统一重置显式停止序列声音并清共享 spin producer，不能仅比较可能复用的 ResourceManager 对象。`LocalPlayerDraw.resetData` 和真实 `ServerMessageGunDraw.handle` 都重置该 owner 的共享 spin 及序列声音；mismatch、死亡、removed 的采样也立即移除 producer 会话，防止切空槽后快速回到同一实例沿用远端旧累计。该五个生产文件的独立 javac 已通过；最后实际重载用例由主任务另记结果。

主任务修改通用 mode 3 原控制合成后，本分支重新编译当前 `NativeControlPosePlayer` 与原控制／FK／mapper 相关源码，并用该枪最新版资源的既有原执行器 oracle 重跑 60 cases／480 bones，全部通过，未使用旧导出作为对照。当前源码 SHA256 为 `2C1F5C032F56F84B2691C9DE58095DE43CC6E80402FDD5C70461E3BECC794ECC`，原 oracle SHA256 为 `F088F6ADB9179791E504F68A7F92774792C0954EDC973F9C1ABC43B018C6077D`。delta 最大误差 `5.71763636e-6`，应用姿态最大误差 `6.60739689e-6`，完整原控制位置差 `6.82047926e-6` 模型单位。结果和源码指纹保存在 `build/business-completion-20261009/current-original-control-{result,sources,fixture}.json`。

性能复核发现原先 `NativeWeaponAudio.config` 每发都会打开并解析 profile，而本轮新增源数据后该文件为 203063 字节。现按资源 id 缓存原解析结果，包括 missing／failed 的负缓存，首次失败保留校验日志，之后直到资源重载不重复读取或刷日志；同一 `RegisterShadersEvent` 重置显式清缓存。`NativeAudioCacheCheck` 直接使用生产缓存和实际安装的 profile，验证 900 次成功调用只有一次读取、missing／failed 各 100 次也只有一次读取，clear 后加载新源对象且原 JSON 未被修改；结果 `build/business-completion-20261009/audio-cache-check.json`。该检查证明消除了重复解析，未作为 CPU／帧率提升数值的实测报告。

最终严格客户端第一次运行在零发射时立即发现 `source_spin_up_native` 未加载：安装时只更新了 datapack 的 GunData，`CommonAssetsManager` 真实读取的 assets-side 副本仍旧。已同步实际 assets／data 两份及 authoring resourcepack，两类路径写入纳入通用 installer。`native-profile-parity.json` 验证整个仓库 56 对 GunData 字节一致、缺失 0、差异 0；native profile 在当前生产、converted 与 resourcepack 的枪数据／材质／音频中保持一致。未删除严格运行断言，也未把这次失败作为成功记录。

后续实机还捕获两个真实接口问题并修复：该枪未安装 `native_material_firing`，现在从本枪原 barrel／translator 导出全部 8 槽 provider，转换、安装和资源闭合验证均强制携带这个依赖；当前完整资源闭合检查 4886 项通过。集成服的 `ServerPlayer` 与 `LocalPlayer` 共用数值 entity ID，MC 的 Entity equality 会让 common 静态 WeakHashMap 跨端替换会话，出现服务端 spin 恒 0、客户端只升一帧的结果。`SourceSpinUpRuntime` 现按逻辑侧分为独立 CLIENT／SERVER 存储，tick、accepted、采样和生命周期均访问对应侧，资源重载只清客户端，logout 清所属服务器会话。严格原满速与射速断言保持不变，失败运行由主任务保存后重跑。

最终采用原 producer 的实际客户端已双模式通过：`build/bow-business-repair-20261009/business-source-vanilla-delivery/actual-client-receipt.json` 与 `business-source-photon-delivery/actual-client-receipt.json` 各 173 次服务端确认射击，分别 2706／2651 个实际渲染帧，client／server fraction 均达到 1，服务端实际消费原 rate curve 从 `6/s` 到运行上限 `15/s`。四个原声音 gate、实际 SoundManager 声源、离屏远端时钟、draw／实例清理及 F3T 活跃会话清理均通过，GL 错误 0。实际音频 profile 整场只有一次加载、超过 200 次缓存命中，重载后缓存条目为 0。该结果验证 MC 消费贯通，不解除上述原最大 rate modifier 和完整 Wwise mixer 的未实现边界。

## 2026-10-09：原 RTPC 真实声道接通与最终双模式证据

本节更新前文的阶段性边界：本枪有可靠 producer 的原 voice 音量／音高 RTPC 已实际执行，不能继续将这些 RTPC 或其缩放算法全部列为未实现。当前转换器从本枪 owned 图绑定了 **42 条 RTPC 曲线消费**，输入为 `59E4FF8D`、`BF74EA1A`、`2D540D41`、`DC11C6CF`、`D9C46BC4`；相同原曲线在不同声源上的消费分别保留，不把 42 说成 42 个不同 producer。原 bank version 为 150，ParamID 0／1 分别按 Volume／Pitch 处理，未沿用旧版 wwiser 将 ParamID 1 标为 LFE 的解释。转换记录为 `build/business-native-audio-20261009/conversion-report.json`。

`NativeAudioCurve` 按当前原程序的 float32 次序执行原曲线建表、插值及 linear-muting dB 缩放，`NativeAudioRtpcMix` 将原静态 volume dB／pitch cents 与各条已绑定曲线按原 accumulation 合成。每个实际 voice 保留自己的 mix，播放后仍随本武器实例输入更新；`GunSoundInstance` 与 `NativeSoundParametersMixin` 将动态 gain／pitch 交给 Minecraft 实际声道，并保留游戏声音分类和距离衰减。参数未变时不重复提交，单次声音结束后释放跟踪，切枪／死亡／换世界／资源重载停止所属声源。

当前版本原建表与 converter 对照的 **1675 个样本全部 float bits 一致**，结果为 `build/business-native-audio-20261009/current-curves/java-acceptance.json`，原 fixture 为同目录 `fixtures.json`，对应 current image SHA256 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`。这证明生产曲线数值与当前原程序一致；该数值检查的 `actual_game_producers_executed=false`，不能据此声称所有输入 producer 或完整 Wwise 混音器已恢复。

真实客户端证据如下，两份 `run-acceptance.json` 均为 PASS，临时测试配置已精确恢复，没有改动用户配置。

| 运行记录 | 服务端确认射击 | 实际渲染帧 | 真实声道证据 |
|---|---:|---:|---|
| `build/bow-business-repair-20261009/business-rtpc-vanilla-final/actual-client-receipt.json` | 173 | 2701 | 最高 applied pitch `1.7817974`；单 voice 最多 280 次实际声道参数更新 |
| `build/bow-business-repair-20261009/business-rtpc-photon-final/actual-client-receipt.json` | 171 | 2635 | 光影实际启用；最高 applied pitch `1.7817974`；单 voice 最多 132 次实际声道参数更新 |

两模式均实际观察到四类源 gate、17 类已进入 SoundManager 的事件，以及六类携带已绑定 RTPC 的实际 voice；记录包含 `soundManagerActive`、`boundRtpcCurves`、`sourceGain`、`sourcePitch`、`appliedChannelPitch`、`appliedChannelVolume` 与声道更新计数，不以 gate 激活代替真实声道执行。最低原 voice pitch 分别约为 `.9450628`／`.94503975`，已随原输入连续变化。client／server spin 均到 1，服务端 rate 从 `6/s` 到当前运行上限 `15/s`；材质实际共享 spin 达到 1，GL 错误均为 0。两模式还通过离屏远端 119 帧时钟、实体移除、实际 reload state／补弹、切枪及 F3T 活跃会话清理；profile 首次加载后为缓存命中，F3T 后缓存条目清零。记录仍有 `reload_requests=0`，因此不将其称为完整真实按键换弹请求覆盖。离屏 tracking owner 的展示验证也不等于多人听感一致。

当前剩余边界限定为：

- `39FD3B24` 与 `D6FA8024` 的实际动态 producer 尚未恢复，对应曲线保留原 XML 与缺失原因，没有猜值或用其他枪的同 hash 输入补齐。总线／aux／DSP、未支持的 RTPC property 与完整 Wwise mixer 仍未执行。
- 本枪实际使用的 **18 个 action 没有 Seek**，证据为 `build/business-rate-modifier-20261009/audio-consumers.json`；Seek 不再作为本枪已经发现的缺失动作。`80D48628` 对应的是原 **ResetVolume_O**，目标 `976020148`，不会创建新 voice；其关系保存在同目录 `reset-volume-target.json`，尚未移植完整动态 property dispatcher，不能伪造成额外音效。
- 条件连续列表的原 mode 4 是 **SampleAccurate**，其 `fTransitionTime=1000` 不是 1 秒固定 timer，也不能直接解释成交叉渐变。现有消费者保留原列表／权重／avoid 规则，用 MC 实际 voice-end 调度，尚未实现原逐采样排队与无缝衔接。mode 5 的 TriggerRate 按实际确认射击调度，属于另一条原路径。
- 原 `900 RPM` 上限所需的 perk modifier writer 仍未恢复；`15/s` 保留此前获准的补充值，原基础 `6/s`、原 rate curve 和原 `1.75s`／`1.75÷1.5s` rise／fall 时钟分开记录。完整原 trigger scheduler、sequence flags VM 及仍标明 MC adapter 的运行输入也未宣称恢复。

上述缺失不影响已经验证的 42 条已绑定曲线在真实声道上的连续调节，但当前证据仍不等于命运 2 的逐采样声音输出、完整 mixer 或逐帧视听完全一致。后续迟到异实例消息回归与最终安装 JAR 指纹由主任务追加交付记录。

后续生命周期修复的最终 Photon 回执为 `build/bow-business-repair-20261009/business-rtpc-photon-lifecycle-final/actual-client-receipt.json`：173 次服务端确认射击、2630 render 帧、单 voice 最多 136 次真实声道参数更新，最高 applied pitch 1.7817974，GL 错误 0。实际同型号异实例的直接 interrupt 与真实 tracking reload 包都不能改变当前 session serial；远端停止后时钟仍推进 119 帧，实体移除和 F3T 清理通过。当前 source/runtime converter 及 authoring resourcepack 已同步原 mode 4 SampleAccurate 元数据与未执行原因，后续安装不会覆盖成此前的静态 mix。正式安装结果见 `build/business-native-audio-20261009/install-acceptance.json` 和 `BOW_BUSINESS_REPAIR_2026-10-09.md` 的最终追加。
