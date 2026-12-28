# 首个新版技能样例的重定向准备审计

2026-10-10，只读检查当前源码和现存工程；本次只新增本文档。没有执行提取、姿态求解、旧 SK2999、PIPE-02 保护入口、Blockbench 导出或导入，没有修改用户模型、动画 JSON、BB 工程或原生探针。与并行 binding/solver 调查分工：本文只核对转换的输入、目标和输出契约，不新增技能资源归属推断。

**当前已绑定并完成新版 FP/TP 重定向的技能样例：0。** 现有手工电弧实机通过不改变该数值。

当前文件统计：`guardian_animations` 顶层58份 JSON；递归共113份（另 swords34、emotes13、sparrow5、ghost3）。`guardian_export_all.main:102` 只 glob 顶层58，而运行时 ResourceManager 递归发现113；这不是113项技能或113项已实机验证动作。

设计来源为 `E:/命运2_Mod_整合设计方案.md:329` 的技能动画/同步要求及 `E:/命运2_Mod_执行流程文档.md:533` 的技能阶段；当前实际实现以以下 Java/Python 文件为准，不能将早期 GeckoLib/AnimDirector/SkillAnimPacket 的设计名当成当前接口。

## 可执行适配顺序

1. 等 binding 研究给出一个精确技能→实际释放状态/动作选择→控制片段→骨架/解算器→事件/变体引用链，保留版本、源包、每项 SHA 与字段偏移。只具名字或哈希命中时拒绝技能导出。
2. 等 solver 输出当前版已验证的 **骨骼对象姿态**、presence/base/additive 组合结果及实际时间轴；现有控制通道 NPZ 不满足这一输入。新建独立 `retarget_profile`，分别声明 TP 和 FP，不在旧武器入口补兼容采样。
3. TP 使用已确认源 bind/object 矩阵与明确的目标 MC bind/pivot 表建立映射，显式记录链压缩、肢长拟合和不能表达的细节；先做静止、单轴、非对称动作与 FK 对照，随后再烘焙片段。
4. FP 单独确认实际视角资源/共享机制、actor camera 消费路径、肩点、左右手和握点。使用自己的相机/目标 profile；不能把 TP 或候选 fp_camera socket 直接认定为完整 FP 动作。
5. 写新暂存目录：原始解算姿态/索引、转换配置/误差、独立 FP/TP bbmodel、Guardian JSON、事件和根运动 sidecar；禁止默认写入现有运行资源。显式选择 `interpolation: linear`，按原时轴和目标运行时重建误差检查；没有单位/时长依据就只保留检查工程。
6. 引用链和数学/目标限制通过后，再接当前服务端技能阶段、对应释放事件与动作定义；最后运行本人 FP/TP、远端观察和取消/死亡/切换回归。原参数与 MC 适配参数分列，不能按总时长百分比生成释放事件。

上述是待实现适配清单，**不是已存在的完整原生转换命令**。当前没有能够安全把任意新版技能 NPZ 一步导入 Guardian 的入口。

## 现有接口：可复用范围与拒绝边界

| 当前接口 | 确实提供的能力 | 新版技能不能直接继承的部分 |
|---|---|---|
| `latest/export_skeleton.py:19` `matrix(q,t)`；`:37` `main` | 四元数/平移/均匀缩放矩阵；层级、互逆 bind、矩阵共轭和 FK 重建检查 | 仅 bind；未解算动作、未确认物理单位/FP 轴；BB 检查工程没有保留局部旋转 |
| `weapon_pipeline/export_animations.py:20` `continuous_euler` | 选择连续 XYZ 等价分支，包含 Y≈90° 的耦合分支；重建矩阵断言 | 纯数学可抽取；不能因此证明来源姿态、源旋转顺序或技能绑定 |
| 同文件 `:67` `transform` / `:72` `local_channels` | 已解算 `object_poses`→bind 逆变换→目标 pivot→父局部；shear 拒绝与重建误差；可选手接触点/旋转骨 | `RUNTIME_BASIS`、`JSON_REFLECTION`、flat object-bind 武器轴属于 Bedrock 运行器，不是 Guardian 通用轴；默认 camera index2 不可作为技能 FP 证据 |
| 同文件 `:151` CLI | 源匿名 `native.<hash>` 动画及 provenance；显式 FPS；不擅自生成动作别名 | FPS 是 preview setting；additive 直接跳过而非完整组合；不承诺可运行；不能调用受保护的上游兼容姿态后端 |
| `weapon_pipeline/export_blockbench.py:13` | Bedrock 几何/骨树/数字关键帧→BB；原始姿态期望文件，手接触点对照；静态模式明确不合成动画 | 武器/手代理目标，镜像/UV/轴规则专属武器；两位小数 editor 精度与八位 runtime 精度不同；不是 Guardian 72骨→玩家适配器 |
| `guardian_blockbench.py:68` `bake_keys` | numeric linear/Catmull-Rom，半 tick 烘焙，拒绝重复时刻、split pre/post 和其它插值 | 不能解码 native 四元数或程序控制器；0.5 tick 固定采样不保证足以保留原曲线 |
| 同文件 `:160` `import_project` | 已知 MC 局部目标 BB→`blockbench_local_v2`；保留刚性 joint_rotation，同时推导 skin swing | 不读源骨架/父层级/静态 bind，不验证技能/视角/事件；未知骨会 skip，因此必须有新的严格前置适配层 |
| `guardian_export_all.py:142` `import_edited` | 仅既有已命名 local TP 片段，强制暂存输出、保留各源 interpolation | 拒绝 `_fp` 与 legacy；要求已有源 JSON，不能注册一个全新原生技能；后缀分类不是视角证据 |
| `GuardianMotionClips.parse:31` | 数字轨、局部 rig、时间/数值/通道校验；linear 或 smoothstep | 只检查目标播放结构，不检查来源与引用链；没有原生事件、世界根运动或元数据绑定验证 |

PIPE-02 位于 `weapon_pipeline/source_export_guards.py:33`：当前明确在兼容采样及重用旧缓存前拒绝；不能用低层数学导出器绕过后端验证。`source_motion.convert:143` 和 `player_motion.convert:183` 是受此边界约束的流程，不是本次可执行技能导出指令。

## 原生 bind 检查产物的实际等级

当前 `art/abilities/d2_skills_245048_20261010/source_skeleton/conversion_config.json`：source component **80C3ABDE**，原始 SHA `42d7fb1cccf93d1141fb5ecbd1e64bb4320656d25a1b280d9824cff8373a8afc`，72骨。候选基变换为

```text
C_axes = [[0,1,0], [0,0,1], [-1,0,0]], determinant = -1
source(+Y left,+Z up,+X forward) -> display(+X left,+Y up,-Z forward)
display_units_per_source_unit = 16  [仅候选显示比例]
H_i = C G_i C^-1; L_i = inverse(H_parent) H_i
```

该配置明确 `physical_units_verified=false`、`fp_retarget_verified=false`、`tp_retarget_verified=false`、`animations_exported=0`。`validation.json` 的 bind inverse 最大误差约 `3.93e-7`、converted FK 约 `7.11e-15`、坐标往返0，证明这些矩阵操作；不证明解剖轴在游戏中正确。`native_72_bind.gltf` 保留完整 local matrices；`native_72_bind_inspection.bbmodel` 只保留关节点/父子关系、group rotation 全0、animations 空。它不能作为完整 native bind rotation 的回读来源，也未声称 Blockbench 实际打开验证。

镜像只解析7对左右源骨，执行 `M H_(swap(i)) M`、`M=diag(-1,1,1,1)` 并检查二次恢复。该数学往返不证明完整侧别表、技能左右手或所有控制器语义；必须补齐实际用到的骨/接触点/事件侧别后才可称该片段的镜像通过。

`latest/decode_controls.py:30-56,74-76` 输出 scale/rotation_xyzw/translation 与各 presence mask；catalog 当前仍标 `fps=null`、`duration_seconds=null`、`rig_binding_verified=false`、`skill_binding_verified=false`、view/phase/variant/skeleton/event_times=null、`conversion_status=decoded_controls_not_solved_bone_pose`。未写入通道的占位默认值不是可直接导入的骨架姿态。

## TP 目标骨架、轴与层级

`guardian_blockbench.export_project:104-128` 的 MC 目标是 head、torso、两臂、两腿；弯曲 helper 为 `body__bend`、`left/rightArm__bend`、`left/rightLeg__bend`。编辑坐标以站立脚底为0，head/torso pivot y24、臂 `(±5,22,0)`、腿 `(±1.9,12,0)`；helper 分别 y18/18/6。头、躯干和四肢在这个目标中各自为顶层，不能照抄源72骨的局部父子变换。

运行时 `GuardianClipTransform:25-43` 使用 model pixels，位置的 local rig 基准为 arm `(±5,2,0)`、leg `(±1.9,12,0)`；度转换为弧度。`body` 非 BEND 透传；全模型视觉偏移写 torso，**不等于服务端实体位移**。本地 rotation 是目标 ModelPart 的 ZYX（矩阵 `Rz Ry Rx`）约定，不能从 native Euler 名称直接推断。

`guardian_blockbench.swing:53` 从完整肘/膝 rotation 推导 PlayerAnimator 的两参数 bend；`.joint_rotation` 给刚性护甲和持物使用完整旋转。`GuardianActionPlayback.joint:16` 与 `ArmorAnimatorBridge:61-94` 在固定关节 pivot 应用 full quaternion，并校正 PlayerAnimator 已施加的皮肤弯曲。源多段脊椎、肩胛、前臂 twist、腕、手指/脚趾、布料/IK 不可能在这个目标中逐骨无损表达；应列压缩/丢失表与端点/方向误差，不能以关节数量相近称完整还原。

`GuardianActionDefinitions`/`GuardianActionComposition` 控制每动作的 mask 和下层蹲伏等混合。action6 pulse_throw 的特殊上半身策略不能自动推广给新片段。`GuardianLocomotionAnimation:48-60` 按同一个 motion/sample 送 PlayerAnimator，皮肤/护甲同步；未安装可选 PlayerAnimator 的原版骨架边界仍存在。

## FP 是至少两种现存目标契约

| 现有入口 | 真正的位置/旋转解释 | 新片段必须补充 |
|---|---|---|
| `ArcFirstPersonRenderer:193-224` chain_lightning_fp | 两侧 arm.position 是 camera-space pixels，除16直接 translate；再依次 yaw→pitch→roll，做 ModelPart 轴变换与肩点 anchor。时间被映射到现有16tick动作 | 独立 FP 相机 basis、左右手、完整 FOV/持械时镜头与握点、目标时间映射；不能把 TP Euler 直接放入 |
| `HunterFirstPersonPose:8-16` | 仅 leftArm，要求 position/rotation/joint_rotation；camera anchor `(-.48+p.x/16,-.30-p.y/16,-.40-p.z/16)`；rotationZYX；手臂/肘关节分开 | 肩点局部 profile 与锚点校准；省轨会返回null，不能当完整双手/手指目标 |
| `ArcFirstPersonRenderer:43-49,85-114` pulse_throw | FP来自手写 ARM 表，按 camera肩点+Ry Rx Rz绘制；**不是 TP pulse_throw JSON 的同一转换** | 新版 FP 动作绑定/求解尚无输出，不能用该表冒充原版 FP |

现有 `guardian_first_person_mc_rig.bbmodel` 实际只有 chain_lightning_fp；其它带 `_fp` 的片段也不能仅凭后缀证明原版视角。`GuardianPoseSockets.capture:129` 可复用为实际绘制后的手/武器端点证据，必须连同实际手 projection 与每帧时点记录。最近真实投掷专项显示70°手投影虽已保留，晚段手仍出画，故 FP 全程构图/握点仍不能标完成。

武器 `source_fp_camera.local_camera:18` 要求 owned actor/provider default 并验证刚性矩阵，`sampling_camera:37` 才选择相机；但此模块保存的固定 consumer 地址/默认语义和 `dynamic_provider_execution_verified=false` 不能直接当当前新版技能的相机执行证明。当前 native camera 的逐版本证据由并行原生研究负责；没有确认执行路径时不能换用 b_utility 或索引2来填空。

## 旧作者工程根变换与镜像的边界

只读现存11份顶层 BB：多份现有作者工程有 `rig.rotation=[180,0,0]`；`guardian_export_all.frame_geometry:42-58` 先按 `P=diag(1,-1,-1)` 翻几何再包静态根，目的是保留既有作者局部曲线的工程显示。本文不运行它，也不据此改变原工程。

`rig_frame_fix.py` 的注释把它描述为 Y 手性反射，但实际 P determinant=+1，是180° X旋转；注释本身不能作为手系/轴正确的证据。这套历史 authoring frame 不能用于掩盖新版转换前后颠倒；新版 profile 应从源/目标矩阵明确标定，独立记录 authoring frame，禁止额外转180°“修正外观”。

`guardian_export_all.reflected:16` 和 `GuardianClipTransform:45-57` 对**已适配的目标骨架**做左右骨交换及目标分量规则；它们不能代替原生矩阵反射与完整源侧别映射。新转换须先执行 source/object 或目标 rigid matrix 的反射共轭，再按明确骨映射交换左右，最后分解成目标轨，并用非对称姿态、双次镜像、手端点/方向和实际画面对照。事件附着手与根运动方向也要同步变换。

## 严格输入与输出契约（待新增，当前接口未实现）

输入应包含：

- source lock（EXE/build、包名/patch、source SHA、工具 SHA），逐项引用链证据与绑定等级。
- class/element/skill inventory hash、view、phase、真实 variant/左右手/武器姿态；未知保留null，阻止技能身份导出。
- 已求解 `object_poses[sample,bone,(quat_xyzw,pos_xyz,scale)]` 或等价矩阵、原骨 hash/index/parent、object/inverse bind、presence、base/additive/程序层说明；不能只交控制数组。
- 来源可验证 `sample_times_seconds` / timebase、loop边界、单位和轴证据；frame count 本身不足以确定时长。
- 每个事件的源字段/资源/offset、原始时间和语义证据；根运动独立序列和坐标定义。
- FP/TP 分别的 target profile（目标 skeleton SHA、目标 pivots、basis/unit/alignment、映射/不可表达项、相机/握点）；镜像所用完整侧别交换表。

输出应同时保留：不可变原始数据、配置/日志/索引、各阶段/变体状态、独立 FP/TP bbmodel 与目标 JSON、root-motion/event sidecar、source-vs-target误差报告及实机尚未验证标记。

必须在写任何技能目标动画前拒绝：未绑定来源；未验证控制→骨姿态；未确认时间基准；缺父链/重复hash/不匹配bind；不支持shear/负或不明缩放；未知骨默默丢弃；未声明的目标信息损失；源事件和输出时间轴失联；未验证FP视角/相机；来源锁变化；目标输出路径覆盖用户工程。

## 现有导入/播放的具体缺口

1. `guardian_blockbench.import_project:183-188` 会打印 skip 未知目标骨；不读取 groups/outliner/pivot/静态 rotation。新native适配层应在调用它之前严格白名单/映射，不能让72骨被静默压成空姿势。
2. 导入器只接受 position/rotation/bend；helper转换出joint_rotation。运行时虽接受 scale 和 weapon.position/rotation，现有 BB 导入器没有对应完整出口；scale/武器轨不能悄悄丢失。还会强制 body.bend 为0，需针对明确目标结构核对。
3. `bake_keys` 不支持 native quaternion/Hermite/Bezier或split keys。可复用数字烘焙，但应先解算四元数并做误差驱动采样，连续化后显式 linear；运行时仅逐分量插值，不提供源 quaternion 曲线语义。
4. `GuardianMotionClips` 长度严格整数1..100tick；更长动作需独立阶段/loop/hold设计，不能截断或缩短冒充原时长。`GuardianActionPlayback:32` 的 ONCE 按动作包duration重定时，LOOP/HOLD不按同一比例；必须与原事件时间映射一起检查。
5. `GuardianMotionClips` 没有读取事件列表；在JSON里附加events不会自动触发技能。原生事件需显式映射服务端合法性/释放/伤害/位移与客户端表现。现有 release7等仍是MC适配值。
6. body.position/rotation 被拒绝，torso只是视觉。原生 root-motion 应独立保留，由服务端按碰撞与合法性执行实际位移并同步；不得在客户端骨架上制造服务端未发生的位移。
7. 武器 `player_motion.export_channels:161` 的38单位和30fps、`export_animations.main:177` 的显式preview FPS，不是本次技能单位/原始时长；不能复制成“新版原参数”。

当前可推进的是严格retarget输入profile与隔离暂存适配器设计；真实片段输出要等并行binding/solver满足前置。本文没有把数学可复用、BB可编辑、片段能加载、编译或历史实机当成新版完整样例通过。

## 本次读取文件指纹

以下 SHA256 为本次审计的源文件/当前检查产物观测，不代替运行或编译证据。

| 文件（相对repo） | SHA256 |
|---|---|
| `tools/destiny_skill_assets/latest/export_skeleton.py` | `7b81113a0353c1ec24ed3392d13d9cfebc7a6a8c8bb63c9d4832f8f44cd6a224` |
| `tools/destiny_skill_assets/latest/decode_controls.py` | `bd417faac84429ed9c6f5a0c87286f2caa1b301ef0bda3444e07b29220ed9a2d` |
| `tools/weapon_pipeline/export_animations.py` | `3907314c854874793762cd8b8a42250c41eee043525fa3cff3bb4c915c7515f5` |
| `tools/weapon_pipeline/export_blockbench.py` | `9b8887a06d1660eaee9245e45365b22d21a5b152194fd9d54b2aaa1ff1908447` |
| `tools/weapon_pipeline/source_export_guards.py` | `ee96a7d54728bdb291ba5992c2b12130d47622eaeeb1f7b9a6d9ad732849e04b` |
| `tools/weapon_pipeline/source_fp_camera.py` | `6408b73e52348e4ab7d7d186e70780e3dae476c4b5bcc680d66e8a8dd1b73685` |
| `tools/weapon_pipeline/player_motion.py` | `e3cdff94cfe86cb029d8e457456263b59532fc319e19ba8dbfad26abf312d649` |
| `tools/guardian_blockbench.py` | `234e3e8e8c84003c6389a7912571a3047cf07bf444636911e01255a186698df6` |
| `tools/guardian_export_all.py` | `a7b10d0832828ecacbdeb9481f22b4f5ccd727973be94043c0c71c669dbae827` |
| `tools/rig_frame_fix.py` | `a6cf3a127d0cb624b68d70208d9844f9bd3652b66b23c2c19b42faa3160ba047` |
| `src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianMotionClips.java` | `7fbbb1216f54c53410ed75ecfa6bfccd09a77dbf94dd3068f5b12ccb90cf872d` |
| `src/main/java/com/atlanticpho/destiny2mod/client/animation/GuardianActionPlayback.java` | `ccfdf88cedf698661fde05c7420a70460918c78c98a754aeb8ec3524479b9ae2` |
| `src/main/java/com/atlanticpho/destiny2mod/client/animation/HunterFirstPersonPose.java` | `83aab90021d3e6de60329f2e46f958684732d011664dcd7598c8acf0d60a4536` |
| `src/main/java/com/atlanticpho/destiny2mod/compat/playeranimator/animation/GuardianClipTransform.java` | `abaacb159b6986c5e6656df13540198e1a4e03d47e1a88265331b8f79f8b8202` |
| `src/main/java/com/atlanticpho/destiny2mod/client/render/armor/ArcFirstPersonRenderer.java` | `ae455e4b1a8243eb7c447a51f18bc3df652a67a7db48893438d57b4bee771e3c` |
| `art/abilities/d2_skills_245048_20261010/source_skeleton/conversion_config.json` | `141ba61354ac7ba7d37316bdbecbaca97be8ee0bca9120c6590e30eea86b1403` |
| `art/abilities/d2_skills_245048_20261010/source_skeleton/validation.json` | `811f896056baa3d05e1e97c5c889b694c643e4c612828bf51e68182769ee37dc` |
| `art/guardian_animations/guardian_arc_mc_rig.bbmodel` | `fbf332d3220baa02e3f78345a7a8ea296b5ca3989429620f5be9416aa976cbea` |
| `art/guardian_animations/guardian_first_person_mc_rig.bbmodel` | `1901f9bd8d2b40c6d4d5031676ba1f74cfd929f93061344191738981aa84d434` |
| `art/guardian_animations/guardian_hunter_warlock_mc_rig.bbmodel` | `a8e58c93a1d784e3c3296f259aeda15e5016be23d9c558a0ca0e2fa28cb34076` |
