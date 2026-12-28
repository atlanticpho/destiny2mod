# 刀剑握持与格挡移动修复：2026-10-10

**2026-10-11后续：** 用户已授权正式安装；协议19最终源码重新通过无光影／Photon各36场景，正式检查、备份及安装完成。10:02:17（UTC+8）最终包SHA256 `261c34b8456d4d2a067ab9977e2ebe0fcd1b6fcdcdcc42065120995a07f0bff8`，含后续共用切枪／perk历史和静态native染色修复；需完全退出重启加载。下文暂缓／未安装叙述保留为历史，原动作图／IK／用户验收边界保持。两阶段安装、实际回归及独立武器续修见 [10月11日交付](WEAPON_SWORD_AND_INDEPENDENT_REPAIRS_2026-10-11.md)。

**后续用户失败反馈优先：** 用户先反馈格挡移动“腿和全身都固定”，后指出三剑静止格挡动作也错误。SWORD-01保持开放，历史开发客户端PASS仅证明当时覆盖范围，不能覆盖新失败。静止格挡已定位到共用底层污染并修改生产路径，结果与边界追加于文末；此前移动反馈跟进的“未新增生产修改”仅指当次跟进，不是本次静止修复。

本轮按用户最新安排只推进 SWORD；无时辩解等待三元素／冰影接入后继续。**生产源码已接通，并完成实际开发客户端验收；正式 build、打包检查、备份与安装等待用户的元素接入稳定后统一执行。当前已安装 JAR 不含本次修复。** 本文不把开发客户端 PASS 当作用户确认关闭。

## 实现与适配范围

共同路径覆盖纳斯尔丁 `1270948323`、挽歌 `3487253372`、遗赠 `3366545721`，同步更新 assets/data 两份枪数据，共三剑十六个攻击动作。没有修改原动画、模型、纹理、动作时长、伤害、弹药费用或攻击取消期限；没有运行旧解码／导出途径。

### SWORD-03：MC 掌心挂载与伤害扫掠

原 `weapon.position` 是相对腕部、能够独立移动的武器 locator，不能直接当作 MC 掌心。原导入采样中，直接叠加此轨道可让握柄与既有 MC 掌心端点分离最大约 22.3448 像素。

新增显式适配策略 `mc_palm_grip_v1`：保持原手臂及 weapon socket 旋转，最终展示姿态混合完成后将武器根挂在既有 10 像素 MC 掌心端点。只对明确启用此策略的刀剑生效；不修改原采样缓存中的输入。没有采用会把肩膀拉离身体的实验 IK 方案。

服务器命中 sweep 同步使用该握持链重算，避免只把画面中的刀挪到手里、实际伤害仍沿旧轨迹。十六个动作仍保持既有“一次动作每目标一次接触”的 MC 规则，不冒称恢复挽歌原多伤害实例。

这是 **MC 掌心挂载适配**，不是命运2原掌心／外部 IK 解码。双手接触、所有皮肤／护甲／动作库、全部人物和远端玩家仍须分别验证。因此 SWORD-03 改为“修复待验收”，不关闭。

生产入口：`SourceSwordGrip`、`SourceSwordPose`、`SourceSwordProfile`；现行共同生成函数 `source_sword_package.sweep_contacts` 同步此规则，后续生成不会重新引入旧偏移。本轮只运行纯扫掠函数与最新自有资源审计，未运行旧导出入口。

### SWORD-01：格挡时保留移动步态

原路径在格挡时停止读取 locomotion，使角色移动时腿部冻结。新增明确的 MC 组合策略 `source_chest_relative_mc_v1`：同步的 guard 进入动作完成、角色在地面上移动时，骨盆和腿使用现有原方向步态采样，原格挡头部与双臂按胸部坐标变换到当前步态，保留相对胸部的格挡姿势，最后应用同一掌心挂载。

沿用已有方向、速度、相位和姿态缓存；不把攻击动作混入走路，不新增整枪逐帧上传。此策略是 **原采样的 MC 分层组合**，没有恢复原引擎完整状态图／层权重。原跳跃／落地、完整转身及状态切换仍开放，SWORD-01 不关闭。

## 本次源码对应的验证

统一证据目录：`build/sword-repair-20261010/`。最终四次实际客户端运行均保存运行前后完整生产 Java／资源 SHA256 清单；回执要求四次使用完全相同源码，且与当前源码一致。运行环境 Minecraft 1.21.1、NeoForge 21.1.233、Java 21。源码协议18来自用户并行元素接入，本刀剑修改没有更改网络协议。

| 验证 | 新鲜结果与证据 |
|---|---|
| 掌心／格挡几何 | `grip-geometry/receipt.json`：34原片段、3698姿态，最终掌心挂载和刀刃方向误差0；7396次格挡／步态组合，胸部相对位置误差最大约 `3.02e-6` 像素、方向轴误差约 `2.96e-5`。属于数学回归，不是原 IK 保真证明。 |
| 姿态缓存与数据验证 | `pose-cache-final/receipt.json`：34片段、850轨道、636900标量比较，最大误差 `3.0517578125e-5`；缓存上限、显式重验、失败清标记及重载验证保持。 |
| 最新自有原资源核对 | `owned-source-audit-final.json`：三剑十六动作的原分派／selector／raw指纹／时长保持，挽歌普通 AA40 和特殊 AB7E 区分；不执行旧导出或旧采样作为对照。 |
| 实际伤害／位移／碰撞 | `sword-gameplay/run-acceptance.json` 与 `actual-client-receipt.json` PASS。真实库存／按键／网络／格挡、轻重击耗弹与伤害、原 actor 位移、墙体阻挡、切枪取消；三剑各8类共24个敌方接触案例保留于 `entity-contact-cases.jsonl`，含刀刃触及、致死停止、移动、最近目标、队友不伤害、输入及半砖。 |
| 实际接段 | `sword-chain/actual-client-receipt.json` PASS。真实按键→网络→服务端，三剑轻击接轻击在完整原片段完成的同 tick 启动，单个排队请求、两次耗弹、无空闲 tick／多余第三击，停止锁重置，切枪撤销。挽歌松开格挡后保留的排队特殊重击选择 `native.80a8ab7e`，普通重击 `native.80a8aa40`。不等于原提前取消恢复。 |
| 无光影实际渲染 | `sword-vanilla-final-v2/run-acceptance.json`、`actual-client-receipt.json` PASS：三剑各12阶段共36场景；格挡移动另断言角色在地面且实际模式为 `guard_locomotion`。 |
| Photon 实际渲染 | `sword-photon-final/run-acceptance.json`、`actual-client-receipt.json` PASS：同样36场景；实际包 `photon_v1.3a + Clrwl_1.0.5.zip`，SHA256 `7c82e97fad55a51ef49f7b088fca4a2b0d0559216c75985c034d43783f0a6214`，沿用用户实际选项。 |
| Gradle | `check-parity.log`：本轮 `check verifyGunDataParity` BUILD SUCCESSFUL。未执行正式 `build`。 |
| 保留已有工作 | `preservation-and-deferred-install.json`、`preserved-models-animations.json` PASS：已有非本轮源码未被更改，90个原模型／动画文件逐个核对无变动；枪数据修改仅接触扫掠及上述显式策略。 |

每种渲染模式的12阶段为静止、移动、轻击、重击、格挡、特殊格挡重击、视角与切枪、切回静止、正面握持、正面格挡握持、正面重击握持、格挡移动。实际 renderer 挂载探针比较 MC 掌心矩阵和真实 mesh 根；Photon累计11296样本，最大误差约 `5.36e-7` 方块。最终两模式稳定场景热 GPU 网格上传均0、帧末刚性队列清空、GL错误0，保留常驻 VBO／GPU 蒙皮与阴影队列隔离。

CPU提交采样不能当作GPU时间或通用FPS承诺。例如 Photon 静止挽歌 main/shadow item 平均约0.273/0.183ms，仅代表本地本场景。PERF-02继续保持用户确认关闭；PERF-03、SWORD-05仅增加新鲜本地证据，保持修复待验收。

实际覆盖为一个本地真实玩家与集成服务器。包含从第一人称装备后自动转入持刀第三人称、切枪／视角切换及回收；不宣称新增独立第一人称刀剑 renderer，也没有第二个真实客户端的多人验收。截图确认当前测试角色与武器的握持／格挡和地面移动；不据此关闭所有人物、护甲、动作库或光影组合。

开发探针仅放在 `src/gameTest`，独立数值回归在 tools；正式生产源没有测试钩子。当前旧安装包检查无这些开发类；本次新正式包的排除检查随未来正式构建执行，不能提前称为新包检查通过。

## 失败与中间结果保留

- `grip-first.log`、`grip-second.log`、`grip-witness.log` 及 `grip-roundtrip.log` 保留早期数值失败／实验。后来即使 roundtrip 数学通过，IK 方案也因肩部不可达被放弃，未交付。
- `palm-vanilla`、`palm-photon-final` 是只有握持修复的中间版本，不作为最终格挡移动验收。
- `sword-vanilla-final` 自动测试曾 PASS，但截图发现测试角色走出有限地板并下落；`visual-review.json` 明确记录 **FAIL**，不是生产 bug 的定论。随后修正场景起点、限制移动时间并增加 onGround 断言，最终 `sword-vanilla-final-v2` 完整复跑通过。失败记录不删除。
- 最终视觉复核见 `final-visual-review.json`；最终源码、安装未变与去重状态汇总见 `delivery-acceptance.json`。

## 仍须继续的 SWORD 边界

| ID | 当前状态与真实剩余 |
|---|---|
| SWORD-01 | 开放：本轮补齐地面格挡移动；原完整方向／转身／跳跃落地状态图及所有视角仍未完成。 |
| SWORD-02 | 源码定位：实际特殊重击 AB7E 的选择、队列与原 actor 位移已经回归；原多伤害实例、完整事件／效果、空中分支及相关反屏障／减伤独立时序仍未实现，不能关闭。 |
| SWORD-03 | 修复待验收：三剑 MC 掌心挂载／扫掠已生产接通并有双模式实机证据；原 palm／IK、完整双手支持、多人物／皮肤／护甲／远端与用户新包复测仍保留。 |
| SWORD-04 | 开放：原 phase／活动／clip 存活、flag／向量 producer 到逐剑提前接受边界尚未闭合；本轮没有猜百分比或把0.2秒常量当窗口，保持完整片段结束后的排队接段。详见 `SWORD_CHAIN_AND_LAMENT_2026-10-08.md`。 |
| SWORD-05、PERF-03 | 修复待验收：本轮两模式三剑正常持握／攻击／转向／切换、队列及上传回归通过；挽歌所有多实体、远端和用户实际场景仍未关闭。 |

按总清单规范去重后仍59个问题ID：开放31、源码定位1、修复待验收14、已关闭13。本轮仅将 SWORD-03 从源码定位提升为修复待验收，没有新增用户确认关闭项。

## 安装安排

用户明确选择“等元素接入稳定后，再统一构建并安装”。因此没有生成分发压缩包，没有构建／替换正式 JAR，也没有把并行元素接入状态冒称最终交付。

本轮重新核实的安装位置仍为 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`，SHA256仍是 `6f2d6732c77c3305de9eac815df2d27f0c9101e9a56fe9727741d077d693382b`，已安装协议17；它不含 `SourceSwordGrip.class`，不含本轮修复。当前测试源码协议18。未来统一运行 `check build verifyGunDataParity`，核对正式包资源／class与开发测试排除、备份后更新JAR并记录新指纹；之后需完全退出重启游戏才会加载新包。

## 用户追加全身固定反馈后的复核

用户明确反馈腿和全身仍固定。**此反馈保留为失败，SWORD-01继续开放，不能用上述历史PASS覆盖。** 本次没有声称用户正在运行的游戏已载入新修复，也没有绕过用户等待元素接入稳定的安装安排。

重新逐项检查已安装JAR：SHA256仍为 `6f2d6732…`；三剑实际包内profile均没有 `grip_policy` 和 `guard_upper_body_policy`，包内 `SourceSwordPose.class` 也没有 `guard_locomotion` 分支。证据 `guard-render-feedback-installed-contents.json`、`guard-render-feedback-install-state.json`。因此现有mods包确实没有上轮的地面格挡移动修复；当前游戏不能据此验收新版。是否有其他场景的问题仍须新版用户复测，不能单凭旧包指纹排除。

上轮测试存在覆盖缺口：主动调用 `SourceSwordPose.sample(player,0)` 后只断言分支标签，未独立断言最终绘制模型真的变化。这次移除测试主动预采样，新增仅位于 `src/gameTest` 的实际 `PlayerRenderer.render` 返回观察，过滤本地玩家、地面、同步guard、主相机，保存逐tick的最终双腿旋转。每剑须至少12个不同绘制tick、角度变化大于0.05弧度才通过，记录实际变化而不只检查debug模式。

本次新增最终模型时序检查的格挡移动场景是**地面前进行走**，不把它扩展为全部方向、跳跃落地、转身、所有人物／护甲或远端已验收。测试类只观察渲染结果，不改变生产姿态或给腿额外添加程序摆动。

同时发现用户装有 PlayerAnimator 2.0.4，而上轮测试未启用。补测使用与用户JAR SHA256完全相同的 `dbe5de45f5cd60c0e5e47af14e6d564534a98456e973cf670cb881f6938eee92`，启动后断言实际已加载；没有修改用户mods或配置。

| 本次新回归 | 最终人物模型结果 |
|---|---|
| 无光影、不启用PlayerAnimator | `guard-render-feedback-vanilla`：36实际场景PASS；三剑各42个实际格挡行走绘制tick，腿部角度变化0.9214／0.9809／0.9214弧度（挽歌／遗赠／纳斯尔丁）。 |
| 无光影、用户同版本PlayerAnimator | `guard-render-feedback-animator-vanilla`：36实际场景PASS；三剑各42tick，腿部角度变化0.9501／0.9497／0.9499弧度。格挡移动第45与55tick截图可见前后脚交换。 |
| Photon、用户同版本PlayerAnimator | `guard-render-feedback-animator-photon`：36实际场景PASS；三剑各38tick，腿部角度变化1.1186／1.1389／1.3886弧度，GL错误0、格挡移动稳定网格上传0、帧末队列清空。 |

三次运行合计108个实际场景，其中三剑×三种组合的格挡移动最终模型共366个不同绘制tick。均未主动预采样；使用相同的当前生产源码清单 `3d6906ba50d9017240f87577945934f8a900529a75b89bb25d670e6c0892f3e3`，各自运行前后源码未变、用户配置未改，开发配置恢复。此清单对应用户并行元素接入后的当前源码，不把上轮旧清单当永久当前值。Photon回执额外保存开发测试源码清单，确保测试自身在运行期间未变。

实际连续图：[Photon格挡移动45tick](../build/sword-repair-20261010/guard-render-feedback-animator-photon/screenshots/0-weapon_3487253372-guard-moving-045.png)、[55tick](../build/sword-repair-20261010/guard-render-feedback-animator-photon/screenshots/0-weapon_3487253372-guard-moving-055.png)。无光影同样保留45／55tick序列。最终汇总 `build/sword-repair-20261010/guard-feedback-acceptance.json`，本次 `check verifyGunDataParity` 回执 `guard-feedback-check-parity.log`。

本次反馈跟进未在上述当前源码场景复现全身固定，没有新增生产代码修改；已补齐有缺口的开发回归及实际安装核对。原掌心／IK、原完整动作图、提前取消及挽歌完整特殊重击边界保持。正式构建／安装仍按用户安排暂缓，**用户现有安装包中的问题尚未交付修复，SWORD-01不关闭**。

## 用户追加三剑静止格挡错误：共用底层修复

用户指出“三把一样”，确认静止格挡错误影响全部三剑。此失败独立保留；此前旧安装包缺修复不能解释掉当前源码中的静止问题，历史移动PASS也不能覆盖它。

### 原资源证据与错误路径

新增只读检查 `tools/weapon_pipeline/audit_sword_guard_base.py`，从最新版原文件读取控制掩码、描述符骨骼映射、selector／bank／registry及站立选择，不调用解码后端、不导出、不以旧NPZ作为正确性对照。输出 `build/sword-repair-20261010/stationary-guard-source-audit.json`，三剑九个绑定通过：

- 原动作哈希为 `sword_guard_enter=2D75B471`、`guard_idle=28D3FA45`、`sword_guard_exit=03CF0DED`，实际进入／持续／退出绑定无倒置。
- 纳斯尔丁／遗赠使用 `80A8A90D／80A8A7B1／80A8A919`，挽歌使用 `80A8AB7F／80A8AB83／80A8AB80`。六个唯一片段均为 `composition_mode_raw=2`；scale／quat／translation的常量及动态掩码都没有骨盆、双大腿、小腿、脚七个控制。
- 三剑当前原站立选择均为 `80A8A62E`。现有格挡导入轨道却带有轻击 `80A8A909` 首帧的未写入下肢底层：例如骨盆X旋转44.9387°，站立首帧为8.6958°。这些数值用于说明已存在的底层污染，**没有用它们设置新的姿态角度**。早期导入脚本／报告只读用于定位错误，未重新执行旧转换途径。

### 生产改动与保真边界

只修改三剑共用 `SourceSwordPose` 的格挡组合选择，把已有明确标注的 `source_chest_relative_mc_v1` 从“移动中的格挡持续”扩展到格挡进入／持续／退出：静止采样当前原站立的骨盆和腿，移动采样原方向步态；原格挡头／臂相对胸部的变化与各剑weapon旋转保留。既有掌心适配仍在最终姿态混合之后执行。

这是**MC分层适配修复**，不是原D2动作图／权重／外部IK已恢复。原上身控制底层与完整双手接触仍有保真边界，不能仅凭不再前倾宣布完整静止格挡视觉等价或用户确认。没有改动作时长、攻击／取消窗口、伤害扫掠、弹药、协议、元素源码、用户模型、原动画、透明／动态／发光层、常驻VBO或用户配置。

开发回归新增实际 `PlayerRenderer.render` 返回观察：静止格挡须至少12个不同绘制tick；最终骨盆／双腿的旋转Y轴与位置须与同时间的原站立采样一致，容差分别为0.002和0.01像素。这些是数值验证容差，不是猜测原姿态参数。仍不主动预采样，不以测试代码改变生产姿态；既有实际格挡行走双腿时序检查继续执行。开发观察代码仅位于 `src/gameTest`。

### 本次最终回执

| 新鲜回归 | 实际结果 |
|---|---|
| 无光影＋用户同版本PlayerAnimator | `stationary-guard-vanilla`：三剑各12阶段，共36场景PASS。每剑“格挡／正面格挡”各52个不同最终模型绘制tick；骨盆／双腿与对应原站立采样的旋转Y轴及位置误差均0。格挡前进行走每剑42tick，腿部角度变化0.9492／0.9494／0.9198弧度。 |
| Photon＋用户同版本PlayerAnimator | `stationary-guard-photon`：同样36场景PASS。每剑两个静止格挡场景各48tick，底层误差均0。格挡前进行走每剑38tick，腿部变化0.9227／0.9211／0.9234弧度。Photon实际包及选项与前述用户设置一致。 |
| 保留缓存／性能路径 | 两模式稳定阶段热网格上传均0、帧末刚性队列清空、GL错误0；真实mesh掌心挂载误差保持小于1e-4方块。`stationary-guard-cache/receipt.json`：34个现有片段、850轨道、636900标量比较PASS；这是现行生产采样回归，不代表原完整动作图恢复。 |
| 构建检查／保护 | `stationary-guard-check-parity.log`：`check verifyGunDataParity` BUILD SUCCESSFUL。重新逐个核对56个现有枪geo模型和34个刀剑人物动画，共90文件无变动；未执行正式build或安装。 |

两次实际运行生产源码清单一致，SHA256为 `a848cd0817ef4e752f1cc0d6a414c8aff774353012589f42bca649af5a9524e4`；开发测试源码清单均为 `eeebc9273c9e53dca7dab21f61ea30dfa1a2155859c46efdecd87b3c0132f9bd`，各自运行前后未变。两次共72场景、12个静止格挡场景共600个不同绘制tick。原先错误导入／用户失败及此前测试失败记录均保留，历史回执不覆盖本次新问题。

已实际打开检查两模式三剑的正面静止格挡截图：旧版的攻击前倾／屈腿底层消失，原举刀变化保留。此截图复核只确认这项可见变化，**不确认原双手接触、完整上身权重或原版视觉等价**。截图与文件指纹记录 `stationary-guard-visual-review.json`。本轮Photon截图：[挽歌](../build/sword-repair-20261010/stationary-guard-photon/screenshots/0-weapon_3487253372-front-guard-grip-045.png)、[遗赠](../build/sword-repair-20261010/stationary-guard-photon/screenshots/1-weapon_3366545721-front-guard-grip-045.png)、[纳斯尔丁](../build/sword-repair-20261010/stationary-guard-photon/screenshots/2-weapon_1270948323-front-guard-grip-045.png)。

最终汇总 `build/sword-repair-20261010/stationary-guard-acceptance.json`。实际覆盖仍为本地一个玩家／集成服务器及当前人物、地面前进行走，未验收第二真实客户端或所有皮肤／护甲／方向／空中状态。**SWORD-01仍开放，用户静止格挡失败未标记关闭**；原动作图、双手IK、提前取消和挽歌完整特殊重击边界继续保留。

安装文件重新核对仍为 `6f2d6732c77c3305de9eac815df2d27f0c9101e9a56fe9727741d077d693382b`，本次未替换。继续执行用户“等元素接入稳定后，再统一构建并安装”的安排；届时正式构建／包内容核对、备份／安装及重启后用户复测才是后续交付步骤，不能声称当前运行游戏已经加载这项修复。
