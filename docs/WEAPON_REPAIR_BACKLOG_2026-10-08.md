# 武器修复总清单

更新：2026-10-13。本文件汇总本轮实机反馈及之前轮次未完成项，作为后续修复和验收入口。新反馈即使与历史 PASS 重叠，也重新开放；单项源码检查、原资源解码或构建通过均不代表实机问题已关闭。文件名保留登记开始的日期。

### 2026-10-13 六项生产续修与武器测试：统一构建安装按用户要求暂缓

本轮按用户点名推进DIVINITY-01/02、BUSINESS-04、MATERIAL-01/04/06。生产接通神性BA18原颜色位移与同owner输入、隐士605B共用原红色顶点程序、遗赠variant16原mip/sampler；共用Object VM新增正确0x0A比较语义。没有按武器ID或Photon特判生产路径，178份既有武器模型／动画未改。

帝喾原PS/生产GLSL60案、遗赠36案、隐士36案及严格负控通过；神性8项服务端和现有MC球Photon实际交互通过。BA18和605B在实际Photon取得输入、提交顶点及可见像素证据，但两轮四武器运行与首次check/parity的整轮源码冻结被并行元素写入打断，FAIL回执保留。后续营业时间专用循环及check/parity在同一稳定清单65069c46…下通过：173次确认射击、满速/材质输入1、PCM零underrun与重载清理。遗赠完整三能量状态仍FAIL，普通C33发光及其余原未知输入保留开放；不能将局部可见状态拼成完整PASS。没有新增用户确认关闭项，也不覆盖既有残影回归失败。

用户再次明确“仍在接入，先完成武器测试”，因此统一build、核包、备份安装等待元素稳定。正式mods JAR核实仍为 `d117f9e17bc5423454fb371192c8ff0cf7dccf0b425573a11531522b99bfc20f`；当前源码协议28属于并行技能状态，并非已安装包身份。详见 [六项当前测试与剩余边界](WEAPON_SIX_ITEMS_2026-10-13.md)。

### 2026-10-11 用户澄清：残影关闭基线与回归记录更正

用户明确澄清：**10月9日21:34的“GHOST-01 现实机未看到拖影”就是确认关闭，之后重新出现按回归处理。** 此解释优先于下方历史记录中助手自行写入的“仅本次未复现／不关闭”。GHOST-01及同一报告对应的SHADER-02当前仍因10月11日新失败开放，但必须保留“用户确认关闭→后续回归”的状态沿革，不能描述成用户从未确认修复。

已重新定位并查看21:34反馈同条的两张用户图片，以及关闭之后10月9日22:45:28的Photon弓释放截图。后者已有历史弓轮廓，属于关闭后已找到的回归证据，不能反过来否定关闭基线。用户图片HUD包含20:03的原截图时间；19:46安装包`f6ddac8f…`与21:32安装包`b859d61a…`的render/renderer/bedrock/skin及shader资源逐字节相同，期间差异为声音类。磁盘安装与用户运行加载身份分别记录，不声称20:03图片已加载21:32包。

21:34之后、22:45之前发生过共用父矩阵取消MC延迟旋转、透明骨骼分层／常驻准入、发光提交及Iris动态材质接入。当前正在用冻结JAR和相同真实输入场景查回归；此前新运动历史及接口计数通过不构成残影修复或因果排除。定位证据见`build/weapon-pipe02-20261011/temporal-regression-audit/`；未据此回退已确认的性能、模型或原动画修复。

18:57补充：用户再次提供的干净截图已确认是遗产`weapon_4248569242`。旧包`b859`与当前`d117`使用同一纯开发fixture、同设置真实ADS转向；身份／Photon／GL通过，根线程查看两张最终PNG均未见明显枪体或瞄具重复轮廓。保留这项同枪场景的干净结果；弓释放及第三人称刀剑的独立失败仍开放。不能继续用不同弓场景否定用户截图，也未因此认定回归根因。详情见[本次残影排查](WEAPON_PHOTON_BOW_GHOSTING_2026-10-11.md)的遗产对照节。

19:05补充：实际Photon消费阶段的冻结包弓场景像素观察完成。有效运动像素63,024个均通过实际深度核对，按真实五点选择后72,335个输出像素满足运动输入使用条件；同帧截图仍有残影。因此整体未接通／深度全部拒绝不能解释这一帧，前帧坐标正确性与遮挡历史等边界仍待证。开发检查PASS不关闭视觉FAIL；第一轮启动器路径校验FAIL保留。本次没有生产改动或重新安装。

### 2026-10-11 18:06 最新交付：现行转换源行、挽歌穿盾/接段与共用Photon输入

已备份并安装SHA256 **`d117f9e17bc5423454fb371192c8ff0cf7dccf0b425573a11531522b99bfc20f`**，协议19，需完全退出重启。现行转换工具完成主姿态、原名称与辅助源行共用解码，45+16+16项独立检查和344点原指令对照通过；完整活跃mask/运行时混合/IK仍未闭合，PIPE-02保持开放。生产新增挽歌真实MC盾牌穿透与第25个原地面窗口，接段由共用状态机消费原数据。共用刚性/GPU蒙皮/标准臂运动历史与完整dynamicMaterial原shell输入接入实际Photon，无逐枪渲染特判，29份生产文件改动且已有模型/动画未覆盖。

最终同一生产及开发清单下，26项服务端、Photon三剑3连段/3实例/7提前接段/6盾牌、三弓18案、材质8选择通过；`check build verifyGunDataParity`通过。10,506份资源、1,892个生产class核包；开发测试未入包，90份模型/刀剑动画及37份弹体相关profile保持。**三弓最新释放截图仍见残影，GHOST-01/SHADER-02继续视觉失败；行为与接口计数不关闭残影。** 原完整挽歌、SWORD-04、DIVINITY-01、BOW-03及其他开放范围保持；没有新增用户确认关闭项。本轮仅Photon，远端多人未验。详细失败、最终回执、备份及余项见[本轮续修交付](WEAPON_PIPE02_AND_FOLLOWUP_2026-10-11.md)。

### 2026-10-11 11:49 历史交付：PIPE、挽歌三实例、地面提前接段和弓取消时钟

本轮已安装 SHA256 **`e9de846958fe1163bbd61a63cb062c269ac0ead7520685fb4163e9fbba3fe7c4`**，协议19；替换并备份上午 `261c34b8…` 包，需完全重启游戏。PIPE-01工具门禁与35项回归完成；挽歌三个独立MC伤害实例、三剑24个当前原地面窗口的MC接段适配、共用弓取消时钟进入生产。18项服务端与Photon实际连段/伤害/6个提前窗口通过，`check build verifyGunDataParity`通过；10,504资源、1,869生产class逐字节核包，开发测试未入包，90个已有模型/刀剑动画保持。详见 [最新交付与完整回执](WEAPON_PIPE_LAMENT_BOW_DELIVERY_2026-10-11.md)。

Photon六张第三人称刀剑截图中仍可见历史刀刃轮廓，残影视觉继续FAIL，并非仅第一人称弓。此次神性纠正错误候选归属，尚未接通原Judgment球；BOW三项原动态provider与SWORD完整原特殊重击/取消边界保持开放。没有新增用户确认关闭项。用户最新要求后续仅跑Photon；本轮已完成的无光影回执保留，之后未补跑。

### 2026-10-11 用户再次复现 Photon 弓与手臂残影（最新失败）

用户在本轮开发测试端截图中确认 **Photon 第一人称弓和手臂残影**；用户反馈时未测第三人称，后续由本轮刀剑验收新增具体截图证据，见上方更新。GHOST-01从10月9日用户确认关闭恢复为开放，按回归处理；本轮弓18场脚本PASS不能覆盖这次视觉失败。Photon `02-weapon_3260753130-jump_ads-released.png` 中可见弓的历史轮廓，无光影对应场景未见相同残留；两图不是相同动画帧，不能当作严格像素对照。后续真实uniform消费与约17ms帧间隔证据支持优先修时域渲染，不回退用户确认的性能修复。记录见 [本次残影排查](WEAPON_PHOTON_BOW_GHOSTING_2026-10-11.md)。

### 2026-10-11 上午历史交付：SWORD 与非职业／元素武器续修

用户明确要求先安装 SWORD，再推进其他与职业技能、元素无关的问题，解除此前暂缓安装安排。SWORD第一阶段09:08:55已安装；随后完成共用切枪／perk历史和静态native染色输入修复，**最终包于10:02:17（UTC+8）备份安装，SHA256 `261c34b8456d4d2a067ab9977e2ebe0fcd1b6fcdcdcc42065120995a07f0bff8`**，协议19。最终同一生产源码下，无光影／Photon三剑各36场、材质各23场及各4拒绝负例、无光影切枪perk 14场、服务端9项通过；`check build verifyGunDataParity`通过。10,504资源／1,864生产class与JAR逐字节匹配，开发测试未打包，90个既有模型／刀剑动画保持。需完全退出重启游戏加载，SWORD原完整动作／IK／提前取消／特殊重击及用户复测边界不因此关闭。

共用修复已安装：真实切枪保留四项原玩家历史／截止时间，draw前同步原版槽位；静态native染色皮肤回接原view元数据并保留原权重。完整dynamicMaterial回归通过，但其shell输入融合和Photon实时shell消费仍未完成。职业／元素源码未修改，无时辩解继续暂放。详细范围、全部失败记录、最终安装指纹及备份见 [本轮交付](WEAPON_SWORD_AND_INDEPENDENT_REPAIRS_2026-10-11.md)。下方10月10日“未安装”均是历史状态，全部问题ID范围未缩小，未新增用户确认关闭项。

### 2026-10-10 用户追加：三剑静止格挡动作错误（当前优先）

用户指出静止格挡动作也错误，并明确三把都有。此反馈属于三剑共用姿态路径的问题，保留失败，SWORD-01继续开放；不以旧包未安装或此前格挡移动PASS解释掉静止姿态错误。

最新版原资源核对：三剑的六个唯一格挡进入／持续／退出片段均为 `composition_mode_raw=2`，骨盆、双大腿、小腿、脚七个控制均未写入；三剑原站立选择均为 `80A8A62E`。现有导入却把轻击首帧的骨盆／腿底层烘入格挡，导致静止格挡继承攻击前倾。生产 `SourceSwordPose` 已将已有显式 MC 胸部相对组合用于格挡进入／持续／退出：静止以原站立为底层，移动以原方向步态为底层，保留各剑格挡头／臂相对胸部的原变化。没有改原动画或用户模型，没有运行旧导出；原完整动作图权重、外部IK仍未恢复。当前新鲜回归与证据见 WEAPON_SWORD_REPAIR_2026-10-10.md 文末，正式构建／安装继续按用户安排暂缓。

本次新鲜验收：无光影／Photon均带用户同版本PlayerAnimator，各36场景PASS；三剑两视角静止格挡共600个不同最终模型绘制tick的骨盆／双腿与原站立底层一致，格挡行走双腿仍连续变化。两模式生产源码清单均为 `a848cd08…`，没有沿用上次清单。`check verifyGunDataParity`及90个现有模型／动画保护核对通过，源码与截图确认这项底层污染已修正；原上身／双手IK、其他状态／人物／远端和用户安装复测仍保留，不关闭SWORD-01。证据 `build/sword-repair-20261010/stationary-guard-acceptance.json`。

### 2026-10-10 用户追加：格挡移动全身固定（此前反馈）

用户明确反馈“格挡移动未修复，依旧还是固定姿态”，并确认**腿和全身都固定**。SWORD-01继续开放；上轮开发客户端PASS不能覆盖此失败。上轮安装按用户要求暂缓，不能假定用户游戏已载入源码中的修复。现重新核实安装包、实际PlayerRenderer最终腿部时序与测试覆盖；原测试只断言locomotion标签，且在测试tick主动预采样，未独立证明最终绘制模型在行走。补充回归须取消测试预采样，并测量实际绘制的双腿随多tick变化；相关记录追加到 WEAPON_SWORD_REPAIR_2026-10-10.md。正式构建／安装继续等待用户元素接入稳定。

补测完成：实际安装包仍为 `6f2d6732…`，三剑profile均缺本次格挡移动组合配置，包内class没有该分支，确实未安装修复。当前源码取消测试主动预采样后，无光影不带动画库、无光影带用户同版本PlayerAnimator、Photon带同版本PlayerAnimator各36场景通过；三剑最终绘制的格挡前进行走腿部共366个不同tick有角度变化，当前源码覆盖场景未复现全身固定。用户新包复测、其他方向/状态/人物/远端仍保留；本轮未继续改生产代码，未正式构建或安装，不宣称用户问题关闭。证据 `build/sword-repair-20261010/guard-feedback-acceptance.json`。

### 2026-10-10 刀剑握持与格挡移动（此前源码修复，用户新反馈优先）

按用户最新安排，无时辩解先暂停，等待三元素／冰影接入稳定后再继续；**本轮不执行正式 build、不替换安装 JAR**。当前已安装包重新核实仍为 `6f2d6732c77c3305de9eac815df2d27f0c9101e9a56fe9727741d077d693382b`／协议17；本轮开发客户端测试源码协议18来自并行元素接入，刀剑修复没有更改协议。详见 [刀剑修复与新鲜回执](WEAPON_SWORD_REPAIR_2026-10-10.md)。

- SWORD-03：三剑共用 MC 掌心挂载 `mc_palm_grip_v1` 已接通，同步十六动作伤害 sweep；保留原手臂／socket旋转、原动画和用户模型。三剑无光影／Photon各36场景及真实伤害／碰撞回归通过，提升为修复待验收。原掌心／外部IK、完整双手、其他人物／护甲／远端与用户新包复测仍保留。
- SWORD-01：补齐地面格挡时原方向步态与胸部相对格挡姿势的 MC 组合；实际地面移动分支已验收。原完整动作图、转身、跳跃／落地和全部视角尚未完成，保持开放。
- SWORD-02／04：实际按键接段、挽歌 AB7E 特殊重击选择与原actor运动重新通过；不等于完整特殊重击事件／效果或原提前取消。保持源码定位／开放，不猜动画百分比或0.2秒窗口。
- SWORD-05／PERF-03：新增本轮两模式持握／攻击／格挡／切换证据，稳定热网格上传0、队列清空、GL错误0；多实体／远端／用户最终复测仍保留。PERF-02及其他用户确认关闭项不重开。
- `check verifyGunDataParity` 通过；最终四次实际客户端与当前同一生产源码核对，90个既有模型／动画无变动。初版测试场景掉出地板的视觉FAIL保留，修正场景并增加地面断言后完整复跑。**未声称正式包或用户运行中的游戏已加载本轮修复。**
- 当前59个唯一ID：开放31、源码定位1、修复待验收14、已关闭13。历史记录中的计数和安装指纹仅对应当时轮次。

### 2026-10-10 无时辩解机制与队友治疗续修（此前已安装基线）

本次安装 SHA256 `6f2d6732c77c3305de9eac815df2d27f0c9101e9a56fe9727741d077d693382b`，协议17，替换此前 `8dfba596…`；需完全退出并重启游戏。本次未改命运2枪包资源、原动画、弹道特效及常驻渲染代码。完整证据和未完成边界见 [本次交付](WEAPON_NTTE_MECHANICS_DELIVERY_2026-10-10.md)。

- NTTE-01：修复到期命中早于Post清理时复用旧十层、选项/武器身份失效；独立冰影减速状态和返弹消费者已接。普通/Photon真实射击均为普通减速身体命中3次不返弹、冰影减速身体命中12次返弹、辅助弹体实际命中、180 tick自然到期清零。**门户原视觉仍未完成；正常武器/技能的冰影减速施加者没有在本轮新增**，不能把命令/标签桥接等同完整冰影技能。
- 共用冰冻：只暂停AI/位移，保留状态、伤害无敌帧和死亡移除计时；救赎之握现有充能/冰晶/破碎/补弹两项真实服务器回归通过。
- PERK-01：无畏充能补齐的是“格挡时接受队友治疗”，不是格挡时治疗别人。裂痕和治疗弹匣贯通实际治疗者，普通/强化既有1/1.5秒、下一挥击1.8倍规则共用；真实格挡键→网络→队友Cure→服务器/客户端状态两模式通过。Flash Counter、原完整范围保真与真正第二客户端仍保留。
- 共9项无时辩解/共享治疗及2项救赎服务器测试通过，双模式最终回执均对应当前同一生产源码清单；失败日志保留。仍为59个唯一ID：开放31、源码定位2、修复待验收13、已关闭13；已确认关闭项未重开。

### 2026-10-10 此前目标标记交付（历史记录）

完整读取正文和历史记录后按问题 ID 去重，共59项：开放31、源码定位2、修复待验收13、已关闭13。用户确认关闭的 UI-01、SHADER-01、UI-03、静态 PBR，以及已确认的弹道/其他刀剑性能继续保持；历史已关闭与用户确认关闭不是同一证据类别。状态列统一为四类，原反馈和历史记录保留。

- TRUTH-02 本轮已实际接入敌人身上的原资源锁定框，普通/Photon均通过；原完整引擎算法保真、第二客户端和用户视觉复测仍分别保留。整轮结束清除及原恢复/自动换弹等待期间不重新获取已接入生产。TRUTH-01六次独立表现和原ADS继承保持。
- PIPE-02完成禁止旧compatibility采样/缓存的保护，缺少最新版采样器时明确拒绝；动作解码迁移本身仍开放。没有运行旧导出作正确性对照。
- NTTE-01门户仍未完成；其余刀剑、弓、营业时间、神性、毁灭雕像、动态输入/材质、perk及链路迁移仍按下表保留。单客户端集成服务器覆盖不能关闭 PERK-08。
- 本轮最终安装 SHA256 `8dfba596a6e5d75ff37ef4340b81ae7969f68e80272d878078dd3af27a0937d4`，协议17；进入本轮核实的 f602c0f8 为先前基线。最终构建、双模式新鲜实际回执、包内容、所有失败和两级备份见 [本轮交付](WEAPON_TARGET_HUD_DELIVERY_2026-10-10.md)。需完全退出并重启游戏加载。

### 2026-10-09 最新用户复测（优先于下方历史回执）

- RETICLE-01、BOW-02、RELOAD-01/03重新开放：枪体转向仍延迟；空中腰射拉弓无动作；换弹实际补弹/可开火节点仍晚于应有节点。以前的采样合同通过不足以关闭这些实机反馈。
- PERF-04剩余山巅手持性能问题，需记录实际 VBO 命中及各层 CPU 提交，不能以其他武器的测试代替。
- GHOST-01本次用户实机未再看到拖影，记为本次未复现，保留历史问题及其他组合的验收边界。
- PBR-01用户确认其他换色材质也能生效；柏尔古希亚之夜不动另归 MATERIAL-07，不能把静态 PBR 有效写成动态完成。
- UI-01、SHADER-01、UI-03用户确认修复。UI-02补充用户实际问题：1/2/3卡槽有武器时，九宫格不能替换武器，装备可替换；着色器页应能直接修改所选背包武器，无须先放主手。
- 本次图片：`codex-clipboard-b6804474-162e-443f-ab10-f4e6cc45ddfe.png`、`codex-clipboard-826de8a6-5372-4109-8e50-d0d0ed1de9ad.png`。此前安装基线 SHA256：`b859d61a45293d029289bb92fe21e3fccec8b52bc9493ce1ca30c13ab4317545`。

### 本轮指定修复范围

- NTTE-01、MATERIAL-02：无时辩解门户与附加效果、镜框各向异性与 moving-mask 采样。MATERIAL-02 已有当前资源数值与普通/Photon实际客户端通过；NTTE-01 原十层事件到门户的 dispatch 与空间附着仍开放，见 `docs/NTTE_CURRENT_FX_CONSUMERS_2026-10-10.md`。
- TRUTH-01/02 的武器名称登记错误，实际均为明日之眼；保留历史 ID 供已有引用追踪。当前 MOD 尚未接入真相，本轮不导入真相。用户进一步明确：一次左键应启动连续六次发射，每枚分别产生发射动作、枪口效果、音效和后坐；一次触发表现再生成六枚弹体不合格。服务器已有分时六枚调度不代表客户端六次完整表现已接通。
- CAMERA-01：绿色火箭筒管家 RS/2 的瞄准眼距仍未修复，重新登记；不能用明日之眼或其他武器的截图校准值替代。

## 执行约束与状态

- 资源基准：最新版命运2及现行转换链。旧导出逻辑停止作为对照组，旧导出途径停止使用；旧入口的停用和现有导入产物的来源清理列为 PIPE-01。
- 先登记问题，再修改。修复覆盖共同消费路径和所有受影响武器；个别示例不缩小排查范围。
- 动作使用原版数据；资源引用、解码、MC 适配和实际游戏验收分别记录。
- 不制作额外分发压缩包。原始源文件和用户手改模型保持可追溯。
- 状态仅使用：开放、源码定位、修复待验收、已关闭。关闭须补充最终 JAR、测试场景和证据，原有问题描述保留。
- 本轮登记基线是此前安装回执 `build/weapon-native-live-20261008/install-acceptance.json`：JAR SHA256 `c4334f83f300ecc24a261d671aca44030db4f7c35ad5b196811b459ed11a5689`。这是上一轮安装记录，不是本轮这些问题已通过验收的证明。

## 本轮实机反馈

| ID | 状态 | 问题与影响范围 | 必须满足的验收条件 |
|---|---|---|---|
| PERF-04 | 修复待验收 | 手持性能：此前刚性/GPU蒙皮VBO已接；本次用户剩余山巅仍掉帧。山巅原全枪translucent导致主体缓存被拒，非Iris普通材质也缺常驻shader | 新增通用逐骨骼透明分层和普通MC材质常驻shader，透明瞄具不删除。山巅无光影/Photon各4场120帧通过，主体18次resident draw/帧、热几何上传0；静止手持主路径5.312→0.472ms、10.141→0.483ms，ADS保留384透明顶点/帧。实际GPU骨骼uniform误差0；法线SNORM8顺序亮度误差边界约1.17%。待用户复测；不承诺全局FPS、不关闭拖影。`docs/WEAPON_USER_RETEST_FIXES_2026-10-09.md`；此前加权网格证据保留 `WEAPON_GPU_SKINNING_2026-10-09.md` |
| PERF-01 | 已关闭 | 所有特效弹道造成严重性能问题，同时间多发出现帧率骤降；2026-10-09共用修复已交付，用户明确确认“弹道性能问题已测试修复” | 用户实机确认及无光影／Photon各21实际场景通过；34弹道profile＋2射线profile GPU保真通过。安装JAR SHA256 62defb1a1d84e80c66602498ef56b23ef04814eec8e8d922e2ed562f74fbc34b；证据见 PROJECTILE_EFFECT_PERFORMANCE_FIX_2026-10-09.md。此结论不扩展到手持枪械或拖影 |
| PERF-02 | 已关闭 | 所有刀剑第三人称造成严重性能问题；2026-10-09用户实测确认其他刀剑已修复，挽歌例外单列 PERF-03 | 按用户当前实测关闭其他刀剑范围；不把此结论扩展到挽歌或未经测量的多人压力场景 |
| PERF-03 | 修复待验收 | 挽歌第三人称仍有严重性能问题（2026-10-09截图反馈） | 2026-10-10三剑无光影/Photon各36场景，稳定热网格上传0、队列清空、GL错误0，原缓存保持；CPU提交测量不冒称GPU时间或全局FPS。当前源码未安装，用户实测及多人压力仍待验收。见 WEAPON_SWORD_REPAIR_2026-10-10.md，不回退PERF-02用户确认结论 |
| SWORD-05 | 修复待验收 | 挽歌第三人称在世界左侧出现悬空重复模型（2026-10-09截图反馈） | 2026-10-10双模式三剑各12阶段重新验证正常持握、攻击、格挡、切枪/视角与帧末队列，无本地跨帧残留；多实体/远端及用户最终复测仍保留，不能据单个本地玩家关闭。见 WEAPON_SWORD_REPAIR_2026-10-10.md |
| GHOST-01 | 开放 | 2026-10-11用户确认Photon第一人称弓和手臂残影；本轮第三人称刀剑截图亦见历史刀刃轮廓，其他人物/武器组合继续保留 | 本轮共用rigid常驻网格、GPU蒙皮前帧顶点和标准双臂已接实际Photon solid→composite接口，保留原一次compute、VBO、TAA和全部原层。最终final-second三弓18场同生产/开发源码行为、GL与GPU数据路径验收通过，三张释放截图仍均见历史轮廓，visual FAIL_OPEN；composite supplier计数不证明逐像素depth/previousUV命中。最终三张释放图已重新查看并保留FAIL证据；透明/发光层、自定义手臂、远端和完整像素历史边界仍开放，不回退性能修复。本轮新包已备份安装、需重启，本轮源码/最终验证安装见WEAPON_PIPE02_AND_FOLLOWUP_2026-10-11.md及WEAPON_OWNED_MOTION_IMPLEMENTATION_2026-10-11.md |
| SWORD-01 | 开放 | 持刀移动动作错误；用户追加格挡移动全身固定、三剑静止格挡动作错误 | 新反馈优先。静止格挡错误继承轻击骨盆/腿底层已在共用路径修正，进入/持续/退出使用原站立或方向步态底层；明确MC组合，非恢复原层权重。最终PlayerRenderer静止底层及移动双腿时序检查、无光影/Photon新鲜回执见刀剑交付文末。原完整方向/转身/跳跃落地状态图、外部IK、全部视角及用户新包复测保留；2026-10-11已安装，仍不关闭。见 WEAPON_SWORD_AND_INDEPENDENT_REPAIRS_2026-10-11.md |
| SWORD-02 | 开放 | 挽歌完整特殊重击 | 此前已安装蓄能轻击/特殊重击三次独立hurt、逐成功实例治疗/加层、死亡截断及重击层数快照，仍明确MC同接触适配；历史18项合并服务端与双模式行为证据保留。本轮源码新增真实MC盾牌穿透，保留伤害归属/原事件和其它防御，普通挽歌及另两剑不获得穿盾能力；当前原25窗口包含特殊重击退普通第三轻击，完整验收/新包安装待本轮最终回执。原独立实例时序、完整空中分支、攻击减伤和冠军屏障consumer仍缺，不称完整完成。专项WEAPON_LAMENT_SHIELD_AND_HEAVY_EXIT_2026-10-11.md；本轮源码/最终安装见WEAPON_PIPE02_AND_FOLLOWUP_2026-10-11.md |
| SWORD-03 | 修复待验收 | 刀不在手的位置，手部定位不在掌心 | 三剑共用mc_palm_grip_v1与十六动作命中扫掠已接通；无光影/Photon各36场实际renderer掌心矩阵、静止/移动/格挡/轻重击回归通过。明确MC适配而非原palm/IK，保留完整双手/皮肤/护甲/远端/视角及用户新包复测。2026-10-11正式包已安装。见 WEAPON_SWORD_AND_INDEPENDENT_REPAIRS_2026-10-11.md |
| BOW-01 | 已关闭 | 瞄准射箭后先回腰射，再开镜、再拉弓 | 补齐原 ADS 补箭80A8A20B，持续真实ADS不回腰射；三弓无光影/Photon各18场验收通过，包含连续射箭。`docs/BOW_BUSINESS_REPAIR_2026-10-09.md` |
| BOW-02 | 修复待验收 | 飞行或跳跃状态没有拉弓动作 | 最新复测查明jump20D/21E是增量层，旧测试仅证明其被求值，未证明实际拉弦。现保留同枪原14号hold、30号draw底层及原25号jump，45个离线几何场景、无光影/Photon各18个真实输入场景通过，空中腰射长满弦相对root右手位移至少1.1249方块。待用户新JAR复测。`docs/BOW_AIRBORNE_DRAW_REOPEN_2026-10-09.md` |
| BUSINESS-01 | 已关闭 | Sweet Business 动画、音效整体不完整，缺转轮停止动画 | 恢复原独立rotor时钟及.450446844s下降半衰期，松手减速并停在最终角度，未编造停止片段。当前原控制60案/480骨骼及最终无光影/Photon完整实机通过；完整Wwise边界归BUSINESS-04。`docs/BOW_BUSINESS_REPAIR_2026-10-09.md` |
| BUSINESS-02 | 已关闭 | 缺满射速动态效果及满速音频 | 恢复六个原BF74材质输出、原四组条件声音、原1.75s加速及RPM曲线；最终两条实机均173次服务器确认射击、fraction达1、原全速/热量门槛及真实SoundManager声音通过。900RPM额外modifier仍归BUSINESS-04开放。`docs/BOW_BUSINESS_REPAIR_2026-10-09.md` |
| BUSINESS-03 | 已关闭 | 缺转子旋转音效等持续层 | 原机械声与真实firing/low-ammo/heat/spin输入贯通；HIP/ADS连续时钟、松手、补弹、切枪/重新装备、离屏远端、移除及活跃声音资源重载均实机通过。profile缓存一次读取，GL错误0。`docs/BOW_BUSINESS_REPAIR_2026-10-09.md` |
| PBR-01 | 已关闭 | 应用命运2着色器后，光影下的PBR不生效；2026-10-09用户确认原厂材质开启光影反射/高光后可生效 | 已接通统一Iris动态PBR加载桥，纪念/受托×隐秘传承/柏尔古希亚之夜在实际Photon下绑定、像素及重载验收通过；仍须其他预设/武器及光影包最终视觉验收。不能再把问题表述成所有原厂PBR均失效 |
| RELOAD-01 | 修复待验收 | 榴弹换弹动作基本完成时开火会判为打断，导致没有装弹 | 最新原指令追踪分离feed/ready/full三个节点，45普通整匣按本枪原content行（含内嵌默认分支）生成，不用统一动画百分比。山巅24/43/68 tick，实际就绪短按在完整动画前得到服务器确认；6个真实客户端场景、1080个实际生产方法回归通过。待用户复测。`docs/WEAPON_NATIVE_RELOAD_COMPLETION_2026-10-09.md` |
| RELOAD-02 | 已关闭 | 弓射出后立即再按射击会打断补箭，需再按一次或持续长按才恢复 | 弓与其他空仓武器共用一次输入边沿缓存，绑定gunId/slot/UUID，实际补弹后交原charge路径，仅射一次；切枪/GUI等显式撤销。三弓两模式各18案及后无退路单短按补箭回归通过；原动画未重编。`docs/WEAPON_RELOAD_INPUT_CONTRACT_2026-10-09.md` |
| RELOAD-03 | 修复待验收 | 重新梳理全部换弹逻辑 | 统一输入准入、实际feed、独立revision/intent/装备周期和ACK起始tick，提前ready不再等视觉结束。45普通整匣更新，4逐发/3弓/3刀保持分支；服务器5项及山巅/纪念各3个真实客户端场景通过。此前协议15记录为历史，本轮为所选武器换色升级16。原最终store与全部命名perk producer仍未冒称完整恢复。 |
| CAMERA-01 | 修复待验收 | 绿色火箭筒管家 RS/2 瞄准眼距过远 | 已解当前25753312原消费者6F7640→59D8C0→D70FD0，腰射/ADS继承77°/15°，替换旧77°/77°回退；两把火箭普通/Photon实际客户端均消费8.47056°竖直手持视场。原scope位置、38倍尺寸、世界倍率不变，明日之眼截图校准退出；已安装f602c0f8构建，待用户复测。`docs/ROCKET_NATIVE_FOV_2026-10-10.md` |
| TRUTH-01 | 修复待验收 | 明日之眼缺动态特效与六次连续发射表现（历史 ID 误标） | 本枪原动态材质/targeting/count/firing输入已接；普通/Photon实机均为request1、耗弹1、动画/原音效/后坐/火光/枪口socket各6次，missing0，原firing材质51帧，不再只触发一次表现；切槽/UUID/真实重载及VBO零热上传保持通过。已安装f602c0f8构建，待用户复测，远端仅生产dispatcher离线验证。敌方标记仍单列TRUTH-02。`docs/WEAPON_NTTE_EYES_DELIVERY_2026-10-10.md` |
| TRUTH-02 | 修复待验收 | 明日之眼缺敌人锁定特效（历史 ID 误标），包括敌方身上的锁定效果 | 当前原29节点/20轨道/2曲线和贴图已接生产；服务器逐目标UUID/独立进度，材质计数与HUD共用身份校验。普通/Photon实际两目标获取、保持、LOS丢失、移动/离屏、整轮发射后清理、切槽/换实例/F3T通过，六次独立发射保持。MC投影/布局/时钟/离屏角与清理适配明确标注；原完整CUI布局/调度及第二客户端仍未验证，待用户视觉复测。已安装本轮协议17包；见 `docs/WEAPON_TARGET_HUD_DELIVERY_2026-10-10.md`。 |
| UI-01 | 已关闭 | 武器详情页无法切换 perk | 当前实例的候选池、按钮、服务端权限与写回贯通；切换后立即更新属性/表现，原固定 perk 保持固定 |
| RETICLE-01 | 修复待验收 | 准星移动时枪体移动有延迟（2026-10-09追加） | 旧修复漏掉MC在RenderHandEvent之前乘入的延迟look旋转。现共用原生枪入口按逆序取消上游两旋转；无光影/Photon各4枪实际父矩阵、快速转向、±180°跨界、原镜头及世界模型隔离通过，矩阵误差<5e-7。待用户复测；不借此关闭TAA历史问题。`docs/WEAPON_USER_RETEST_FIXES_2026-10-09.md` |
| SHADER-01 | 已关闭 | “蜘蛛隐士”着色器不生效（2026-10-09追加，保留用户原称） | 核实际武器/着色器身份、允许换色品质、选择组件、原染色槽、材质变体与绑定缓存；确认选择写回和最终颜色/材质确实改变，开/关光影分别验证；未定位前不改名或默认是品质限制 |
| SHADER-02 | 开放 | 柏尔古希亚之夜安装后有透明层，转动视角/移动时该层晃动，但不跟随枪托晃动（2026-10-09追加）；用户最新确认所有枪及人物仍拖影，非染色问题，统一关联 GHOST-01 | 保留已验证的枪械绘制阶段修复，继续核共享时域消费和世界实体运动，不能再缩小为染色预设或仅枪械hand；原材质、透明与发光层保持完整，实机通过后联合关闭 |
| SHADER-03 | 已关闭 | 已安装着色器的武器重进存档后显示原厂，需再进着色器页才恢复（2026-10-09追加） | 真正退出/重进同一存档，不打开着色器页；持久化GUN_SKIN/UUID/物品槽保持，正常渲染自动选择并加载对应完整材质；涵盖缓存清理、异步任务代际及失败重试，不以UI补加载 |
| UI-02 | 修复待验收 | 1/2/3武器槽有枪时九宫格不能换枪；所选背包武器换色要求主手 | 装备CAS只忽略每tick变化的PERK_ACTIVE，交换实际当前栈；永久组件仍严格比较。初次进入选中槽复用原来源初始化后再同步，避免下个tick改变来源使首个事务失效。换色以所选i/r/v源、UUID、一次性token写回，不改无关主手，协议16。当前服务端17项通过；客户端完整UI结果见本轮交付文档。`docs/ARMORY_SELECTED_WEAPON_FIX_2026-10-09.md` |
| UI-03 | 已关闭 | 本轮直接进入武器详情页时预览渲染崩溃 | `GlStateManager._bindTexture`发生`Index 15 out of bounds for length 12`；专有shader保留全部16个输入，额外4个纹理单元独立绑定/归还，不隐藏预览。直接详情页客户端复测已通过，仍需完整背包/光影组合验收。崩溃回执：`build/ghost-client-smoke/crash-reports/crash-2026-10-09_00.25.10-client.txt` |
| PIPE-01 | 修复待验收 | 停止旧导出途径及旧对照逻辑 | 2026-10-11工具实现与入口验收完成：旧命令、缓存重导/对照、整枪续跑/安装旁路统一前置拒绝；当前分析/材质/准星重新提取，历史报告不再解锁安装。56枪导入来源与指纹保留，src/main零改动，35项测试和真实HTTP/详情验证通过。等待用户确认；PIPE-02动作解码迁移仍开放。见 WEAPON_PIPELINE_RETIREMENT_2026-10-11.md |

## 之前轮次明确保留的未完成项

以下按当前 docs 和最新验收回执补充、去重。历史文档中的某个早期阻塞若已有后续关闭证据，不直接重新开放。原算法未解与 MC 功能未完成分别记录，不将二者混为同一阻塞。

| ID | 状态 | 未完成项 | 当前边界/证据入口 |
|---|---|---|---|
| SWORD-04 | 开放 | 原版刀剑提前取消与下一段攻击接受窗口 | 此前已安装三剑24个当前原地面窗口的MC时钟适配，保留实际收包点/原中间时点、挽歌蓄能2↔3、双处资源校验、失败回退和窗口外全长队列。本轮源码新增原A640→B000→6250特殊重击退普通第三轻击，原float32窗口.233/.8/1.6使总数25；松开格挡按现有MC上下文选择普通轻击，继续格挡拒绝提前候选。此前18项服务端与双模式各6次提前接段是历史证据，本轮最终验证/新包安装尚待回执。原命中事件偏移、运动取消、完整空中片段与完整trait消费仍缺，Photon残影视觉FAIL独立保留。专项WEAPON_LAMENT_SHIELD_AND_HEAVY_EXIT_2026-10-11.md；本轮源码/最终安装见WEAPON_PIPE02_AND_FOLLOWUP_2026-10-11.md |
| DIVINITY-01 | 开放／源码定位 | 神性 Judgment 原版弱点球视觉 | MC命中累计、附着、共享弱点碰撞、穿透预算和生命周期已有生产实现；缺神性自身accepted-hit/perk→critical-volume→所选原world FX的闭合调用。80CEEBD3/80CEFC6B/80CEE25E已证属于拖拉机火炮，不借用；本轮BA18枪身位移不关闭原球问题。见 DIVINITY_BODY_SCOPE_AND_OPEN_INPUTS_2026-10-13.md |
| NATIVE-01 | 开放 | 全部命名 perk 的原动态输入数值和生产顺序 | 遗产逐轮消费已接入；原 derived 属性消费者与 MC 数值适配分开，未解所有命名 producer。`docs/HERITAGE_SEGMENTED_RELOAD_2026-10-08.md`、`build/weapon-native-live-20261008/delivery-status.json` |
| NATIVE-02 | 开放 | 全部武器原生动态/稀疏输入与 MC 生命周期最终一致性 | 2026-10-11已修并安装共用切枪历史清理及draw早于原版槽位同步；14场无光影真实客户端覆盖重复draw、自然到期、空手和同型号不同UUID，9项服务端回归通过。另静态native皮肤view输入已接入并有双模式兼容/实际GPU证据。完整动态/稀疏输入、神性/毁灭雕像等余项仍开放；不把局部PASS当整体关闭。见WEAPON_SWORD_AND_INDEPENDENT_REPAIRS_2026-10-11.md |

### 动作、特效和游戏机制余项

| ID | 状态 | 去重后的余项 | 边界和历史证据入口 |
|---|---|---|---|
| BOW-03 | 开放 | 原动态 getter 与箭光 | 2026-10-11共用取消表现时钟修正微小余量造成的巨大超调；2016个生产Java边界样例、三弓无光影/Photon各18项实际行为通过，Photon弓/手臂视觉FAIL独立保留。当前真实callback创建表已核14实例，该表均空，未得到8B后续writer或DC/359同实例provider；不猜draw/ADS。已接的50BC方向、8B typed初始化/完整AST保持。见 BOW_CANCEL_CLOCK_DELIVERY_2026-10-11.md |
| BOW-04 | 已关闭 | 独立 hold 和完整 phase 调度 | 恢复原14号层HIP A202/ADS A206 mode3各自时钟及冻结交接，charge plan含补箭和jump。288 hold帧数值、36实机场景通过，含超过7秒的原后续阶段。MC满弦入口与完整原状态机身份仍分开记录。`docs/BOW_BUSINESS_REPAIR_2026-10-09.md` |
| BUSINESS-04 | 开放／已交付功能保留 | 原加速/减速曲线及音频调度 | 原加减速、rotor、连续PCM、监听者／敌我、距离旁通和两阶段尾音DSP已接通；2026-10-13稳定来源Photon专用循环173次确认射击、原spin／材质输入1、6→15Hz、PCM零underrun、换弹/切枪/尾音及重载清理通过。真正剩余为所选perk/effect→本枪barrel slot13／selector30的原magnitude，15Hz仍是获准MC值，不宣称完整Wwise保真。见 WEAPON_BUSINESS_MATERIAL6_2026-10-13.md |
| DIVINITY-02 | 开放／源码定位 | 神性 prism8/9动态输入 | `9F03B41A` 同实例actor/graph、exporter/value writer及生命周期未闭合；identity消费者不是publisher，不能猜成ADS或firing。本轮`64590948`原scope→BA18位移属MATERIAL-06，不关闭本项。见 DIVINITY_BODY_SCOPE_AND_OPEN_INPUTS_2026-10-13.md |
| EFFIGY-01 | 开放 | 毁灭雕像原球外观与动作 | 原 mesh/material/独立FX，持握、站立、轻重击、护罩 dispatch未恢复；现 MC 产球/碰撞/护罩功能另算。`docs/EFFIGY_NATIVE_ACTIONS_2026-10-08.md:14` |
| EFFIGY-02 | 开放 | 末能量自伤与精确时序 | 自伤初值/递增公式、低能量精确减速、disorient linger、触及曲线待解；催化剂 Champion 条件缺实际实体类型，不能以普通精英替代。`docs/EFFIGY_RELIC_COMPLETION_2026-10-08.md:16`、`docs/WEAPON_FOLLOWUP_DELIVERY_2026-10-08.md:48` |
| NTTE-01 | 开放 | 无时辩解门户与附加效果 | Time Slip十层玩法已有普通/Photon真实命中/返弹/辅助弹体/180tick到期证据；独立冰影减速状态与NTTE消费者本轮已接，但正常武器/技能slow producer未新增。门户原dispatch、挂点/host、`D9ED22AC/Frame1:8`、`BBE0B10F→224F5F8B`仍未全部贯通。见 `docs/WEAPON_NTTE_MECHANICS_DELIVERY_2026-10-10.md`。`docs/WEAPON_LOCOMOTION_EMISSION_FIX_2026-10-07.md:109`、`docs/PERK_BATCH_COVERAGE_2026-10-08.md:15` |
| VFX-01 | 开放 | 原 emitter/scene 输入完整性 | scheduler、软深度、曝光/大气、ribbon点分布、Generic4.z来源及全量弹道 dispatch仍缺。旧记录的17枪/33节点/4prism是历史范围，不能当当前验收数。`docs/BEAM_PROJECTILE_RENDER_FRAME_FIX_2026-10-08.md:105`、`docs/WEAPON_PROJECTILE_VFX_2026-10-07.md:138` |
| MOTION-01 | 开放 | 完整动作图、原 player/camera输入与外部IK | 已选 clip 的数值恢复不等于完整状态图；现代229候选和旧两枪各5候选的历史记录需按最新资源重新判定。当前刀剑source转换还声明 latest parity=false、IK=false。`docs/RUNTIME_MOTION_COMPLETION_2026-10-08.md:32` |
| RELOAD-04 | 开放 | 遗产原生语义的保真边界 | schema2逐轮消费已接，但命名perk producer数值/更新次序、同tick先后、protected ammo store/原 once-feed守卫未全解；MC setter/量化/once-feed适配不冒称原执行。`docs/HERITAGE_SEGMENTED_RELOAD_2026-10-08.md:174` |
| PIPE-02 | 开放 | 现行转换中的旧兼容采样依赖迁移 | 本轮已移除旧兼容实现，接入当前独立codec 1/2/3、原主骨架数学、原名称标量/vec4及typed辅助源行。当前8份重新提取资源、四片344采样与45项工具回归通过；名称模块16项、辅助源行模块另16项/344点对照通过，统一按typed布局分派，不猜ADS/firing/draw或把ordinal当骨骼。辅助active mask、runtime collection/外部权重、最终owner/骨骼绑定与primary组合、混合调度、runtime rig/view及外部IK仍缺；source_auxiliary_rows_applied_to_primary、whole_clip_decoded、整枪导出安装均为false，既有模型/动画未重导。原解码进展不等于MC新包已安装；本轮源码/最终验证安装见WEAPON_PIPE02_AND_FOLLOWUP_2026-10-11.md |

### 材质和采样：历史余项，待新途径重验

这些是没有找到后续关闭证据的历史记录，不能直接宣称当前游戏中全部仍有缺陷；重新验收禁止使用旧导出作对照。

| ID | 状态 | 待重验项 | 证据入口 |
|---|---|---|---|
| MATERIAL-01 | 修复待用户验收 | 帝喾`80CF7D29`实际隐式mip跨API严格采样 | 既有采样修复经2026-10-13当前原PS／生产GLSL的60案真实采样足迹对照通过，去掉修正的负控明确失败；Photon实际深度及HDR像素通过。早期“仅固定LOD通过”已过时，未知provider／残影不随本项关闭。见 MATERIAL_01_04_CURRENT_SAMPLING_ENERGY_2026-10-13.md |
| MATERIAL-02 | 修复待验收 | 无时辩解镜框各向异性与moving-mask各mip | 当前25753312重新提取PS/纹理并修复GL小数mip混合，镜框264例最大1.17e-6、moving-mask252例最大1.61e-6，保持原0.008/2e-4门槛；负控均失败。普通/Photon实际客户端通过，镜框全部5级和moving-mask全部29级GPU像素零差异。已安装f602c0f8构建，待用户复测。`docs/NTTE_MATERIAL_SAMPLING_FIX_2026-10-10.md` |
| MATERIAL-03 | 开放 | 地窖数字UV/mip、皮肤扩展名、省略状态下的Iris绑定 | 此前已安装静态native皮肤原view元数据/染色RGB选择并保留B/A权重，双模式15案/4负例及染色回归保留为历史。本轮完整dynamicMaterial的原shell输入已接实际Photon GPU PBR producer：8选择通过，其中4完整动态案验证双身份、同帧HIP→ADS→HIP、world隔离及原companion复用，原raw_color_uses_dye=true/false两分支均通过，最大像素误差≤0.001840605（门槛2/255）。该测试门槛不替代旧2e-4采样要求；Photon静态仍为fallback、静态实时shell和原view-dependent color未恢复，80CF6CAD两数字层可见性仍须重验，80CF7455腰射数字已有证据不重开。此轮仅Photon，未补无光影；新包已备份安装、需重启。本轮源码/最终验证安装见WEAPON_PIPE02_AND_FOLLOWUP_2026-10-11.md；原边界见WEAPON_LOCOMOTION_EMISSION_FIX_2026-10-07.md:132/134/136 |
| MATERIAL-04 | 部分修复／完整实机仍失败 | 遗赠variant16满能量与普通动态发光 | 共用variant16已修原9级mip／sampler，原PS与生产GLSL36案通过。真实轻击中满能量和格挡耗能后可见，但完整同UUID三状态仍FAIL；原part8存在角色遮挡，未改深度或模型掩盖。普通80D0307C的C33单位及writer时序仍缺，比较opcode解码不关闭该层。见 MATERIAL_01_04_CURRENT_SAMPLING_ENERGY_2026-10-13.md |
| MATERIAL-05 | 开放 | 明日之眼、救赎之握辅助状态/scene输入 | 明日之眼已解当前原`1067404C`的0/.5/1状态及`7B8F8685`的实际标记目标列表计数，`CF0637C7`保持原相加表达式；原发射阶段和Iris动态材质已通过普通/Photon实际客户端并安装，不能再记为全部中性。敌方锁定FX仍按TRUTH-02独立验收；救赎`7AA347DD`等其余原生输入没有由本轮关闭。`docs/WEAPON_SHADER_TEST_BATCH_2026-10-06.md:244`、`docs/EYES_OPAQUE_PBR_FIX_2026-10-10.md` |
| MATERIAL-06 | 部分生产接通／整体开放 | 营业时间、隐士、神性特殊材质剩余通道 | 神性BA18原位移、隐士605B共用variant57已生产接通，并取得第一人称Photon实际输入、顶点及HDR像素证据；整轮源码冻结因并行元素修改仍FAIL。营业时间3E/44/6835的TFX、深度及render-global依赖，以及隐士9530/61B0消费者仍缺；BF74六输出已有交付，不重新开放。见 WEAPON_BUSINESS_MATERIAL6_2026-10-13.md |
| MATERIAL-07 | 开放 | 原场景光照、GBuffer、Iris动态材质最终表现 | 柏尔古希亚之夜完整dynamicMaterial已接私有GPU生产→原贴图ID→Iris PBR消费，受托/纪念Photon各120更新帧、精确状态恢复、同ID重建与F3T通过，GPU均值0.20–0.22ms。该子项待用户复测。独立dynamicEmission和原场景输入仍未闭合，不以此动态PBR修复或用户静态PBR确认关闭全部范围。`docs/IRIS_DYNAMIC_DYE_PBR_2026-10-09.md`；其余边界保留 `docs/WEAPON_IRIS_STATIC_EMISSION_GATE_2026-10-09.md` |

### Perk：共用实现去重，不能把登记率当效果完成率

逐条原表见 `docs/PERK_BATCH_PENDING_2026-10-07.md:11`及`docs/PERK_BATCH_COVERAGE_2026-10-08.md`。50语义族/93hash是当时盘点范围，不是所有原版perk的覆盖声明。

| ID | 状态 | 未完成范围 |
|---|---|---|
| PERK-01 | 开放 | Flash Counter的cone/范围/衰减/PvP失明；Valiant Charge已补齐接受队友治疗的归属/实际格挡/普通与强化窗口，原完整范围保真和真正第二客户端仍待验收，生产治疗半径/LOS沿用各自现有路径。见 `WEAPON_NTTE_MECHANICS_DELIVERY_2026-10-10.md`。 |
| PERK-02 | 开放 | 精度锥增长、精确辅助锥/距离、原visualShake基础消费（Dynamic Sway/Eye/Keep Away/Opening/Offhand/Zen）；公开growth/falloff/shake API尚无完整下游。Gutshot碰撞适配已有，不重开整个效果。 |
| PERK-03 | 开放 | 框架/武器类型例外：Adaptive Munitions融合/Champion、Box Breathing狙击、High-Impact侵略线融、Jolting Feedback融合/火箭手枪、Pugilist偃月、Trickle Charge热量。 |
| PERK-04 | 开放 | 原参数/强化增量：Burning Ambition首次量/窗口、En Garde重复ready、Meganeura PvP2/3层、Shot Swap操控、Slideways/Under Pressure稳定、Relentless快速门槛、强化无倦概率及强化快速命中/腰射握把。 |
| PERK-05 | 开放 | 原状态/职业接口：Osmosis动能被动移除、Incandescent碎片、未知职业chunk/非ARC技能、Aggregate/Repulsor减益全集、Genesis勇士屏障。 |
| PERK-06 | 开放 | 原FX：Chain Reaction/Dragonfly/Incandescent/Repulsor/Rolling Storm/Voltshot；Trinity闪电、帝喾标记爆炸/完美拉弦、NTTE门户、挽歌多伤害实例/反屏障/减伤独立时序。 |
| PERK-07 | 开放 | 原算法保真：ready/kill/reload窗口、HP/罩换算、职业chunk冷却、恢复、移动/队伍/20Hz、Scorch PvP节点插值与81–99钳制目前仍有MC适配。2026-10-11已修并安装四项跨武器玩家历史被切枪误清和槽位/draw顺序，复用既有消费者/截止时间；14场真实客户端及9项服务端回归通过，原参数保真和第二真实客户端边界不据此关闭。见WEAPON_SWORD_AND_INDEPENDENT_REPAIRS_2026-10-11.md |
| PERK-08 | 开放 | StartTracking gatherAll入口已接，但真正晚加入的第二客户端完整收包/表现尚未实机验收。 |

### 已关闭的历史项，不重复开放

- 91B六常量G/B执行和D9ED/07AA Floor/Spline表达式已完成；仍缺 producer，与此分开。
- 三一54/55采样及矩形mip分配已完成后续验收，不照抄早期失败记录。
- 山巅/真言者旧布局精度已关闭。
- 遗产旧整匣fallback、仅loop-end、整session快照已被schema2逐轮实现替代；本轮新换弹反馈仍按 RELOAD-01～03重新开放。
- 神性球面碰撞/穿透预算已验证；原球视觉未完成另列。
- 三剑基础站立/步态、救赎主体PBR等已有历史关闭；本轮移动、性能与新材质反馈仍独立登记，不以旧PASS否定反馈。

完整去重时所用路径和行号保存在 `build/weapon-unfinished-ledger-20261009/prior-round-open-items.md`；上述关键余项已合并到本文件，后续不依赖临时清单才能找到问题。

## 本轮排查与修复记录

所有问题已先登记再修改。目前原因及修复范围如下，构建/测试结果见下一节。未达到实机验收标准的条目保持开放。

- **弹道性能**：`NativeProjectileEffects`每birth×layer立即提交并重复HDR几何；512限制计提交而非真实细分quad。`NativeBeamEffects`每segment独立uniform/提交和表达式求值。没有证据说每弹创建FBO，FBO只在尺寸变化重建。已缓存原sampler解析、减少临时分配、增加真实quad/提交统计；uniform因逐段不同，不能简单删除`endBatch`。完整合批/GPU剖析仍开放。
- **刀剑性能/移动**：同帧0↔partial姿态查询会击穿单样本缓存并反复前进locomotion phase；每次取profile还完整遍历动作/步态/接触/声音并重复编译正则。修复采用整tick提交、partial只读、双样本缓存和轨道索引，每解析profile首次验证（显式validate仍强制重验，失败清标记，重载新实例重新验证）。挽歌原mesh约36375 polygons且没有LOD，这部分GPU/网格成本仍须测量。当前四向步态是MC位移适配，蹲伏/空中/奔跑/转身完整原状态未全接，不能宣称移动已还原。
- **挽歌/握持**：最新raw选支确认自身AA40和rev状态AB7E，不能据此关闭特殊重击；第三人称controller不播放独立武器mesh动作，三剑weapon animation为空，三原伤害instance当前合成单MC接触，air分支仍回落grounded。手部使用固定MC手臂端点与源wrist相对偏移，缺独立最新版palm/grip frame验证；修正还须同步伤害sweep握持链。
- **换弹共同入口**：移除`LocalPlayerMixin.icp$shoot`在准入前无条件取消换弹。`LocalPlayerShoot`统一以已装弹药判定：空弹保留必需feed，已装弹可取消后续装填/尾段，删除manual专属400ms猜测。服务端开火/取消前先推进到期feed，保留已装弹且once-only。该修复不猜测未知源完成时间；全部数据的完成节点、输入缓存、连射/弓/网络组合仍按RELOAD-03验收。
- **PBR原因**：无光影生产`NativeGearRenderer`使用`d2_gear_surface`，GGX/Schlick、两MC方向光和常数环境×lightmap，消费法线/AO/rough/metal/原材质索引/染色/发光；无原场景IBL/GI。Iris启用后退回shaderpack；修复前动态皮肤用`DynamicTexture`，已安装Iris按exact class找PBR loader，默认只注册`SimpleTexture/TextureAtlas`，缺动态皮肤loader。Photon默认关闭NORMAL_MAPPING/SPECULAR_MAPPING是此前配置快照，用户已确认开启反射/高光后原厂PBR生效；本轮针对着色器合成后的动态材质绑定修复，不能继续归因于用户没有开启设置，也不能仅给_s/_n命名就当接通。
- **动态PBR修复**：新增`IrisDynamicPbrBridge`，只为本MOD统一合成的专有颜色类注册loader，借用同一MaterialSet的真实N/S通道，保留TextureManager所有权。全部通道上传后精确失效该颜色的holder缓存，删除/重载不误释放共享纹理；无Iris保持原动态材质路径。没有武器/着色器白名单，没有额外GPU纹理副本，没有改用户光影设置。
- **Perk详情**：候选UI硬截前三项；Armory perk切换用全组件CAS，被每tick变化的`PERK_ACTIVE`临时状态拒绝。已显示全部实例候选并仅对perk来源比较忽略此临时组件，永久属性、物品/数量/UUID及其他存取CAS保持严格。
- **原生染色预览崩溃**：`d2_gear_surface`标准sampler列表有16项，`ShaderInstance.apply/clear`按列表序号分配物理纹理单元，而MC缓存只有12项。`NativeGearShader`保留12项标准绑定，另外4项使用独立GL绑定并归还原纹理、sampler对象、活动单元；不修改全局缓存，不删除材质输入，不改变GLSL/染色公式。视觉检查还修正候选翻页按钮过窄导致箭头被裁切的问题。
- **旧导出**：旧batch及工作台grenade/rebuild/install_build/native/actions/audio阶段在入队和执行前拒绝；旧assemble/install/rebind guard包括空目录一律拒绝，UI移除这些入口。现行source兼容采样依赖仍列PIPE-02，不以旧导出比较或伪造latest parity。

## 本轮验证边界（2026-10-09）

- 服务端：perk事务8项、整匣完成节点2项、逐发装填3项通过；涵盖50把弹匣武器取消时的到期feed和196个已登记装填边界。日志：`build/weapon-repair-20261009/reload-final.log`及`server-tests-2.log`中的refit测试组。后者早期换弹fixture失败另有记录，不能将整份早期运行日志标成全通过。
- 实际客户端换弹：纪念空弹开火保留装填、完成feed后在视觉尾段开火两场景通过，含服务端弹药写回与改速ACK；这不代表所有弓/榴弹的源完成时间、连续输入和网络组合已验完。回执：`build/fallen-client-smoke/source-reload-deadline-acceptance.json`。
- 武器详情客户端：旧军械库装备步骤失败保留为UI-02。UI-03采样器越界修复后，实际模型预览、21候选的7页鼠标点击、绝对第4候选选择、服务端写回、其他永久组件及无关主手保持均通过。回执：`build/ghost-client-smoke/refit-client-acceptance.json`；截图：同目录`screenshots/refit-owned-page2-gui3.png`。这是直接详情页用例，不能冒称旧军械库装备步骤也通过。
- 性能局部检查：sampler缓存200万次热查询无新增分配；刀剑缓存/轨道检查675150次通过。没有完成实际帧耗时、GPU或多人同屏测量，因此弹道和刀剑严重掉帧反馈保持开放。
- 旧导出入口拦截5项测试通过，包括空目标目录与队列任务；本轮没有执行旧导出，也没有用旧导出数据作正确性对照。现行兼容采样的迁移仍是PIPE-02。
- 动态PBR桥实际客户端：纪念/受托×隐秘传承/柏尔古希亚之夜共4例，Photon实际启用法线和高光且无fallback；实际生产选择的材质颜色/N/S为2048²，Iris holder指向正确生成通道，GPU逐像素零差异。Iris holder清理、单base释放/重建、实际资源reload后的重建均通过，开发配置逐字节恢复，用户配置未修改。回执：`build/fallen-client-smoke/dynamic-pbr-runtime/acceptance.json`。无Iris详情页客户端在加入桥后也复测通过。
- 完整原生动态输入、挽歌特殊重击、弓的ADS/空中状态、营业时间声音/转速、明日之眼锁定（当时误记为真相），以及新追加准星枪体延迟和“蜘蛛隐士”着色器问题均未在该轮关闭。动态PBR已证明绑定和生命周期，但全预设/全武器与原版场景的最终视觉保真未全验收。

**上次已安装构建（2026-10-09 00:56:00，UTC+8）**：`E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`已替换为SHA256 `4d85cb663033aa37f30a6a0c702553d442b8b3580d5d92428122c8b14d0c48ad`，包含共同换弹、候选perk、缓存、预览崩溃修复及通用动态PBR桥。`check build verifyGunDataParity`及无Iris详情页复测通过，包内459个资源、127个生产class与当前源码构建产物核对，开发测试class未打包。动态PBR共比较75497472个GPU像素，零差异（4组材质及2次重建的颜色/N/S）。完整回执：`build/weapon-repair-20261009/delivery-status.json`及`install-acceptance.json`。当前清单共52个唯一ID；仍开放的条目没有因构建通过而关闭。运行中的游戏需重启后使用这个JAR。

## 2026-10-09 后续着色器修复与当前交付

- **重进存档恢复**：修复请求失败永久阻断、旧代际票据拦截及会话缓存；上传回滚只释放自身拥有对象。纪念/受托/隐士 × 隐秘传承/柏尔古希亚之夜，实际无光影与 Photon 各 12 例重进前后通过，全程不打开着色器页、不由测试预热材质，UUID/槽位/选择保持。两模式均 0 GL error；Photon 12 例的实际 Iris holder 均指向当前 N/S。SHADER-03 在此范围关闭，其余武器/光影包未全验。
- **额外 sampler 生命周期**：真实重进测试曾发现旧材质释放后仍借用原 GL ID；每次材质配置现在重建绑定合同。修复后的实际无光影运行检查 144712 个已存在 sampler ID、5968 次 apply，已释放 ID 为 0。保留失败日志，没有过滤 GL 错误。
- **当前隐士染色**：最新原程序对应的五个主体 chart 原先全被转换器遗漏；补齐源字段并通用支持原基础金属参数。132 例最新 DXBC 数值对照通过；实际两染色的 GPU 颜色不同，且真正重进后保持。未重导其他枪。用户“蜘蛛隐士”身份仍未确认，因此 SHADER-01 保持修复待验收。
- **透明层**：修复延期绘制误读 global world/time/camera 输入；移动场景两模式 capture→Draw 合同通过。没有证据证明这就是用户错动的唯一原因；最终 GPU 对齐、原 flow/reflection 内部运动与可见网格错位尚未完全分离，SHADER-02 和 RETICLE-01 保持开放。
- **静态发光重复提交**：确认生成的 LabPBR S.alpha 已包含同源静态 E，旧 Iris 路径又以 EYES 覆盖枪身 G-buffer。现在仅在已有 exact N/S holder 与当前活跃 specular consumer 就绪时停止这次重复提交，真正的动态 E 分支保留。实际 Photon 12 个适用用例均观察到正常枪身调用并消费修复；独立 ownership 状态桩 119 断言通过。完整原动态 E 的 Iris 兼容仍属 MATERIAL-07，不随静态修复关闭。
- **集成检查**：`check build verifyGunDataParity` 通过；新版共享 shader 的实际动态 PBR 像素/重载回归通过。测试 helper 与测试 mixin 没有打入主 JAR；旧导出未执行、用户光影配置未修改、未创建压缩包。

**此前已安装构建（2026-10-09 02:24:30，UTC+8）**：`E:\minecraft\.minecraft\versions\1.21.1-NeoForge_21.1.233\mods\destiny2mod-1.0.0.jar`，SHA256 `c2e8af71bd034fdc068c5a5e0ab890c41ee6bde5220a0aa83db9f9cdd98a9166`。包内 479 个资源、152 个生产 class 与当前构建产物逐项匹配，原安装包保留为回执中的 backup。清单共 54 个唯一 ID；其余未完成项保持原状态。当前运行的游戏需重启加载本 JAR。

完整回执：`build/weapon-repair-20261009/delivery-status.json`、`install-acceptance.json`；专项证据见 `WEAPON_SHADER_SESSION_RESTORE_2026-10-09.md`、`WEAPON_GEAR_SAMPLER_LIFETIME_FIX_2026-10-09.md`、`RECLUSE_CURRENT_DYE_2026-10-09.md`、`WEAPON_LAYER_FRAME_INPUT_AUDIT_2026-10-09.md`、`WEAPON_IRIS_STATIC_EMISSION_GATE_2026-10-09.md`。

## 2026-10-09 通用光影拖影与挽歌专项交付

- **范围更正**：按用户实机反馈，拖影属于所有枪共用的光影绘制路径，原厂材质也有；不再缩小为命运2染色预设问题。其他刀剑的性能按用户反馈关闭，挽歌独立修复。
- **枪械共用路径**：枪身在 solid hand 提交，只有枪口火光保留独立 late callback；玻璃副手不再导致枪身漏绘。实际 Photon TAA 以当帧与前帧枪体 root/FOV/姿态修正历史采样，保留 TAA、不修改用户光影包或配置。副手保护改为实际OFF_HAND取消事件的当帧证据，游戏已隐藏的副手不再错误禁用修正；可见或未经确认隐藏的副手仍保留原重投影。6 用例真实 GPU 通过，全部主体 late/outside/cross-frame 为 0；有效 uniform 消费 3070 次，无旧帧或矩阵不匹配，GL 0。
- **山巅回归**：首次改阶段的版本虽通过阶段/GPU合同，却在截图中出现黑枪；已保留失败视觉证据。原静态 E 贴图 RGB 为黑但 alpha 非零，实际 EYES 分支在禁用混合时覆盖颜色附件，阶段变化使其合成结果显现；并非已证明写入主体的 packed GBuffer。现在仅在 Iris solid hand 为文件 E 派生零贡献透明覆盖，保留彩色像素和动态 E。异步解码、有界缓存、资源重载释放，原文件不修改。最新截图已确认白红主体与灯保留。
- **挽歌性能**：主画面和实际阴影 shader 均使用有界刚性网格缓存，保留阴影、材质和原动画。首次实测遗留的阴影瓶颈补齐后，切回站立 shadow item CPU 6.971→0.058 ms，整帧 CPU 9.304→1.712 ms。挽歌与遗赠共16阶段通过，稳定阶段热上传0、GL0；这是同客户端CPU测量，不是硬件无关FPS保证。
- **悬空副剑**：阴影 capture 不再进入主场景特效队列，逐物品绘制结束即清空本物品命令。站立、移动、轻/重击、格挡、视角/切枪截图未再见原反馈的完整世界副剑。两剑重击均有极淡玩家体块时域轮廓，未将它冒称为挽歌副剑或已解决的全玩家 TAA。
- **当时的验证边界（已被下方新反馈重新开放）**：该轮仅验证已核实的 Photon 原生 TAA 第一人称枪体root修正，TAAU/其他消费合同保持原样；可见或未经确认隐藏的副手保守禁用矩阵修正，独立骨骼无逐像素速度。已保存帧只能说明所测场景改善，不能替代连续60FPS验收，也不覆盖第三人称人物。切枪仍有瞬时加载帧峰，多人压力未测。其余历史未完成项没有随此构建关闭。

**此前已安装构建（2026-10-09 08:58:26，UTC+8）**：`E:\minecraft\.minecraft\versions\1.21.1-NeoForge_21.1.233\mods\destiny2mod-1.0.0.jar`，SHA256 `fb045cccd44742fa84c7a5203f29cb272970ea2fdbfcc1d24f189e8d8a393cb8`。`check build verifyGunDataParity`通过；479个资源、180个生产class与包内产物逐项匹配。测试类/测试mixin未打包，原安装JAR备份保留。当前清单57个唯一ID；运行中的游戏需要重启加载。

实机回执：`build/fallen-client-smoke/weapon-hand-temporal-runtime/fixed-isolated/acceptance.json`、`build/fallen-client-smoke/source-sword-render-runtime/acceptance.json`。最新枪械回执的20张截图均验证无超能、第一人称、预期材质已完成加载；柏尔古希亚之夜实际成品已选中并在截图中呈紫色。旧fixed保留真实GPU/阶段证据，但部分截图有超能或染色未加载的测试污染，未用其冒充最终视觉验收。视觉审阅、安装及综合交付：`build/weapon-repair-20261009/render-visual-review.json`、`install-acceptance.json`、`delivery-status.json`。专项记录：`WEAPON_HAND_TAA_COMPAT_2026-10-09.md`、`SWORD_RENDER_SCOPE_FIX_2026-10-09.md`。旧导出未执行，未创建压缩包。

## 2026-10-09 最新反馈：拖影重新开放，范围包含人物

- **实机结论**：用户明确反馈“拖影问题仍未修复，不只是枪械，人物也是”。本次第三人称截图在人物后方仍有异常残留；证据为 `C:/Users/ADMINI~1/AppData/Local/Temp/codex-clipboard-20c37989-71ab-4aa1-a88c-964a77fcfd38.png`。GHOST-01/SHADER-02恢复为“开放（未解决）”，不以之前阶段、uniform或静态截图PASS覆盖此次失败。人物后方的具体残留由哪个后处理或透明特效层产生，单张图不能判定。
- **源码确证的覆盖缺口**：`IrisWeaponTemporalBridge.capture/enabled`要求第一人称和本地玩家相机；`PhotonHandTemporalPatch`也仅替换`hand`像素的历史UV。此修复没有接通第三人称人物/装备/骨骼前帧运动，不能作为人物拖影修复。有效的solid hand主体提交、late枪口火光隔离及静态发光覆盖修复保留，不撤回已成立的合同。
- **实际光影包的消费事实**：已只读核对本地实际`photon_v1.3a + Clrwl_1.0.5.zip`。其`program/c4_taa_exposure.fsh:287-302`从当帧`depthtex0`恢复位置，以`reproject_scene_space`计算历史UV，再消费`colortex5`历史颜色/年龄；`include/utility/space_conversion.glsl:156-172`使用前帧相机矩阵和相机位置差。这条实际TAA调用没有消费人物/骨骼前帧速度。文件虽另有接收`velocity_sampler`的重载，当前TAA调用未使用，不能把辅助函数存在当作已接通实体运动。此为静态消费证据，不等于已量化本次残影的唯一根因。
- **另一条必须分离的路径**：同包`program/c16_motion_blur.fsh:56-84`独立按深度与相机重投影做20次颜色采样；`shaders.properties:164`以`MOTION_BLUR`控制主世界`composite15`。本次反馈时该分支是否实际启用尚未取证，不能把运动模糊、TAA历史残留及真实延迟透明绘制混为一个已定位原因，也不能凭截图直接修改用户设置。
- **后续共用检查路径（待实施）**：先在同帧分别记录世界实体颜色/深度、hand颜色/深度、TAA前后及运动模糊前后，定位残留首次出现的阶段；人物按对象与骨骼保存真正的前帧变换，核实际速度消费者、历史深度/对象不匹配拒绝，区分相机运动、实体平移和骨骼变形。再覆盖第一/第三人称、站立/移动/攻击/切视角，验证枪械与人物是否共享同一缺口。逐像素运动或拒绝历史是待验证方向，不在本轮宣称已实现；本轮优先处理PERF-01特效弹道性能。

本次仅更正状态与补充只读调查，未修改光影包/用户配置，未撤销既有生产修复，未新增问题ID；清单仍为57个唯一ID。

## 2026-10-09 手持 VBO 与 GPU 蒙皮交付

共用刚性 VBO 首轮已覆盖 NativeGear/Iris、第一及第三人称；随后本轮在同一当前资源链路接通加权网格 GPU 蒙皮，保留原权重及法线/切线语义。当前 56 个枪械模型中的三把加权弓、六份网格均已覆盖。58 个实际 GPU 数值案例、60 个实际实渲场景及额外 30 个同资源 CPU 对照场景通过，详见 `WEAPON_GPU_SKINNING_2026-10-09.md`。PERF-04 保持待用户复测；透明等其他层仍可能流式提交，人物/GeckoLib不在此渲染器范围内。GHOST-01/SHADER-02继续开放，PERF-01维持用户已确认修复，不以本轮性能结果替代拖影验收。

**当前已安装构建（2026-10-09 14:01:47，UTC+8）**：`E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`，SHA256 `c27b25687ed706c2b150dc4e7c7f3f5f996ca69eba626d0a65c21a68b6195042`。标准 `check build verifyGunDataParity`通过，492份资源及204个生产class与当前构建逐项匹配，开发测试类/mixin未打包；弹道/射线profile维持前次确认版本。用户配置未修改，原JAR已备份，未制作压缩包。安装回执：`build/gpu-skinning-20261009/install-acceptance.json`；性能独立审计：`performance-ab-audit.json`。运行中的游戏需重启加载。本次没有新增问题ID，清单仍为57个唯一ID。

## 2026-10-09 弓与糖果生意后续贯通

BOW-01、02、04 与 BUSINESS-01、02、03 的此前修复保留。本轮 BOW-03 进一步接通 `50BC8D0A` 的原父角色方向 getter、实际 MC 方向输入和逐 render 无状态后继；当前原数值 519 案与生产 State 共享 DAG 回归通过。三弓无光影/Photon 各 18 个真实场景通过，GL 错误 0。仍开放的三个独立 producer 是三一 52 的 `8B1CAF28`、缇可 49 的 `DC11C6CF`、三一 54/55 的 `3592477A`，不按同 hash 跨 owner 填值。

BUSINESS-04 进一步接入 42 条原 voice RTPC 曲线的实际音量/音高连续消费，当前原 converter 的 1675 个数值样本与 Java 逐位一致。无光影与 Photon 实际声音通道验证通过，最高 pitch 1.7817974；新增迟到异实例换弹消息隔离也由真实 tracking 消息通过验证。仍开放的两项声音输入、其他 property/总线/DSP、mode 4 原逐采样队列及最大 RPM modifier 保持明确记录，不能以这些本轮已接通的曲线关闭整个 BUSINESS-04。

详细实现、回执和失败保留见 `BOW_BUSINESS_REPAIR_2026-10-09.md`，正式新安装以 `build/business-native-audio-20261009/install-acceptance.json` 为准。未新增问题 ID，人物/枪械拖影与其他历史开放项不随本轮验证关闭；先前已由用户确认的弹道性能修复继续保留。

**最新已安装构建（2026-10-09 17:22:37，UTC+8）**：上述测试 mods 目录的 `destiny2mod-1.0.0.jar`，SHA256 `1fc6e5605be43e5e97acd02ec4fce99ab976b2ce4de523d3cdbbf627bd5cdb50`。标准 `check build verifyGunDataParity` 通过，全部 10,485 个当前资源、1,767 个生产 class 与 JAR 逐字节一致，开发测试类/mixin 未打包。旧 JAR 备份保留在安装回执，既有弹体/射线 profile 指纹保持；用户配置未修改，未使用旧导出，没有制作分发压缩包。三弓双模式共 36 场、真实 RTPC 双模式声道和迟到消息回归通过；上述两个开放 ID 保持开放。重启游戏后加载新 JAR。

## 2026-10-09 18:01 连续音频交付

BUSINESS-04 本次进一步接通糖果生意实际 mode4 同 mix 列表的 MC 连续 PCM 衔接，取代逐帧观察声音结束的续播；两转换入口使用同一原资源准入规则。生产 PCM 比较 3,963,408 字节一致，15 项回归通过；无光影/Photon 各 172 次实际确认射击，单声音完成 9/10 段，实际本地/远端 underrun=0、GL 错误=0，动态 RTPC、补弹、切枪、迟到消息和活动声音重载保持通过。八个 PCM 资源共享缓存，F3T 后清空。

原 Wwise scheduler/PRNG、未绑定输入、其余 property/bus/DSP 及最大 RPM modifier 没有因此恢复；BUSINESS-04 仍开放。BOW-03 本轮仅纠正标量 setter 与玩家 namespace bridge 的证据，三项未知 publisher 未猜值，生产弓逻辑保持，条目仍开放。其他历史开放项不随本次关闭，清单仍 57 个唯一 ID。

**当前最新安装（2026-10-09 18:01:58，UTC+8）**：测试 mods 目录同名 JAR，SHA256 `204cb9e15148d49ee95f6e14b1cc2da1cbf6b011f493708823335a165bc09731`。标准构建通过，全部 10,485 个资源和 1,774 个生产 class 核对；弓/RTPC 既有 class 与此前已验包逐字节相同，弹体/射线 profile 保持，开发测试未打包。安装、备份与回执：`build/business-gapless-20261009/install-acceptance.json`；实现细节：`docs/SWEET_BUSINESS_SAMPLE_ACCURATE_AUDIO_2026-10-09.md`。用户配置未修改，未使用旧导出，没有压缩包。重启游戏后加载。

## 2026-10-09 六项最终集成

RELOAD-01、02、03 与 RETICLE-01 已经完成本轮生产修复、实际验收及正式安装。BOW-03、BUSINESS-04 继续部分完成/开放，未将原初始化或通用接口当作已恢复的本枪动态事件。完整回执与安装指纹见 `WEAPON_FRAME_AND_RELOAD_FIXES_2026-10-09.md`；其余历史开放项不随本轮关闭。

## 2026-10-09 原尾音 DSP 交付及当前边界

无光影 `business-tail-dynamic-vanilla-final3` 与 Photon `business-tail-dynamic-photon-final3` 分别完成 173／173 次服务器确认射击，GL 错误与 PCM underrun 均为零。实际同一个远端 PCM 流包含处理帧和旁通帧，并经过原 Reset 边沿；本地 owner 距离为零，只有旁通帧。全部已打开效果流在收尾时关闭，资源重载时持续按住开火也确认清理了旧 sustained session／DSP profile，临时测试配置逐字节恢复，用户光影配置未修改。回执位于 `build/bow-business-repair-20261009/business-tail-dynamic-{vanilla,photon}-final3/`。

安装时间：2026-10-09 21:32:15（UTC+8）。正式 JAR：`E:\minecraft\.minecraft\versions\1.21.1-NeoForge_21.1.233\mods\destiny2mod-1.0.0.jar`。SHA-256：`b859d61a45293d029289bb92fe21e3fccec8b52bc9493ce1ca30c13ab4317545`；1274737444 字节，协议 15。全部 10,486 份生产资源和 1,798 个生产 class 与 JAR 逐字节一致。开发测试类未打包，既有弹体／射线 profile 指纹保持，旧 JAR 及前次安装回执已备份。

BOW-03 仍缺三一 8B 后续动态 writer，以及缇可 DC／三一 359 的同实例 provider／创建配置；BUSINESS-04 仍缺选中 perk／effect 到实际 barrel setter 的原调用参数，15Hz 保留为获准补充值。当前映像的未初始化缓存没有这些运行值，不据此宣称原游戏不存在对应数据。已贯通的监听者、敌我、距离旁通和本枪两阶段尾音 DSP 不再列为剩余缺口；没有移植整个 Wwise 引擎的声明。

RELOAD-01／02／03、RETICLE-01 的此前已关闭状态保持。清单仍为 58 个唯一 ID，其余历史开放项不随本次关闭。完整安装与备份回执：`build/business-native-audio-20261009/tail-dsp-next/install-acceptance.json`。重启游戏后加载。

## 2026-10-09 23:00 用户复测修复交付（当前最新）

本次用户复测优先于上述历史关闭记录。RETICLE-01修复漏掉的MC上游延迟旋转；PERF-04补山巅透明分层及普通材质常驻VBO；BOW-02保留原jump增量下的实际draw/hold；RELOAD-01/03分离45枪原feed/ready/full；UI-02修复满槽九宫格及所选背包/储备库换色；MATERIAL-07中的柏尔古希亚之夜dynamicMaterial接入Photon实际生产。新客户端各项和17+5服务端回归通过，条目保留修复待用户复测。用户确认的UI-01、SHADER-01、UI-03、静态PBR关闭；GHOST-01记录本次未复现，其他组合与历史余项不扩大关闭。

已安装测试mods目录，2026-10-09 23:00:26（UTC+8），SHA256 `56a8c4a4456b84b2fecae0dcf173b5327c10b23f14518e92b40668e68e99c75a`，协议16。10,493份生产资源/1,803个class逐字节核对，开发测试未打包，36份弹体/射线profile、108份原动画及原尾音DSP保持。此前JAR已备份。实现、实际验收及安装回执入口：`docs/WEAPON_USER_RETEST_FIXES_2026-10-09.md`、`build/user-feedback-20261009/install-acceptance.json`。重启游戏加载，未制作额外压缩包。


## 2026-10-11 PIPE-01 实际收口（后续于上午MOD交付）

先完成旧入口/默认分支/历史验收资格清理，再继续挽歌、SWORD-04、DIVINITY-01与BOW-03。详细来源登记、执行测试和剩余PIPE-02边界见 [停用回执](WEAPON_PIPELINE_RETIREMENT_2026-10-11.md)。没有重导或覆盖既有模型，不以本项测试关闭其他武器问题。
