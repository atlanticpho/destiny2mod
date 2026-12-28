# 剩余技能动作与原版 mesh 接入（2026-10-12）

本轮继续接入245048动作及技能道具。当前统计以 `art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/` 的合并回执和源码注册表为准；此前文档是各批次快照，不覆盖本轮结果。四元素体系尚未完成。

游戏目录为 `E:/SteamLibrary/steamapps/common/Destiny 2`，EXE版本 `245048.26.10.05.2202.v500_live.main`，SHA256 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`。目录Manifest仍是独立的 `244213.26.06.29.2000-1-bnet.65864`，不是安装版本。未使用旧版86657格式假设。

## 身体动作覆盖

下表是“至少一段原版条件身体动作已接源码”的技能项数，不是独立动画数量，也不代表完整阶段、独立FP或玩法验收。手雷共享26个定义/三职业78条目录项。

| 职业 | 元素 | 手雷 | 充能近战 | 职业技能 | 超能 |
|---|---|---:|---:|---:|---:|
| 泰坦 | 电弧 | 7/7 | 1/3 | 3/3 | 2/2 |
| 泰坦 | 烈日 | 8/8 | 1/2 | 2/2 | 2/2 |
| 泰坦 | 虚空 | 7/7 | 1/2 | 2/2 | 3/3 |
| 泰坦 | 冰影 | 4/4 | 1/1 | 2/2 | 1/1 |
| 猎人 | 电弧 | 7/7 | 0/2 | 2/2 | 3/3 |
| 猎人 | 烈日 | 8/8 | 2/4 | 3/3 | 3/3 |
| 猎人 | 虚空 | 7/7 | 1/2 | 2/2 | 3/3 |
| 猎人 | 冰影 | 4/4 | 0/1 | 2/2 | 1/1 |
| 术士 | 电弧 | 7/7 | 1/2 | 2/2 | 2/2 |
| 术士 | 烈日 | 8/8 | 2/2 | 3/3 | 3/3 |
| 术士 | 虚空 | 7/7 | 1/1 | 2/2 | 3/3 |
| 术士 | 冰影 | 4/4 | 1/1 | 2/2 | 1/1 |
| 合计 | | 78/78 | 12/23 | 27/27 | 27/27 |

核心155项中144项有身体片段接线，仍缺11项。433条完整目录中149条有此类接线，包含5条仅K目录播放的星相/移动条目。玩法仍是43项部分实现、390项缺失，不能用动作接线数量替代。

推进器新增四方向：前 `52086F6E→80A8AC15`、后 `55C7FD0C→80A8AC1F`、左 `478E8886→80A8AC16`、右 `F8217445→80A8AC1B`。方向依据原骨架眼、脚尖、肩轴及各自根轨迹确认，源坐标+X前、+Y左、+Z上。接入既有V/action22方向选择及174–177目录入口；保持服务端现有位移、冷却，不把根运动再叠加到实体。16个源帧对应10 MC ticks是时间适配，未称为原版实时调度。

新增4段后，可编辑工程为 `actions/thruster_converted_run1/guardian_skill_release_batch.bbmodel`，共179条，保留之前175条及用户模型、骨架、定位数据。原版事件仅保存marker/帧，不赋予未经确认的伤害或位移语义。

## 原版技能道具

运行入口是 `assets/destiny2mod/guardian_skill_meshes.json`。最终注册表29条绑定：26条TP、3条独立FP，使用14个原版mesh，覆盖14个技能定义；另有1条MC电棍持续持械适配，不计成新增原版动作。累计转换/安装21个mesh JSON和21张源材质颜色输出，来自19个不同源model；7套只转换未绑定。实体变体、源model、导出文件、动作绑定分别计数。实读汇总为 `mesh/BATCH_CURRENT_20261012.json`。

| 技能道具 | 源实体 | 当前已接阶段/来源边界 |
|---|---|---|
| 烈日之锤 | `80C2FAAB` | 2个身体释放片段；原版primary equipped-anchor和grip |
| 烈焰战锤 | `80C2F2E9` | 2个身体释放片段；原版primary equipped-anchor和grip |
| 哨兵圣盾 | `80A5BB42` | 2个身体释放片段；原版secondary equipped-anchor；源无grip，显式使用源rig root |
| 幽灵利刃 | `80C2E1C2` | 2个身体片段；已找到一个原版刀mesh，不编造另一只手的选择链 |
| 电弧法杖 | `80C2EAD8` | 2个身体片段；现有MC持续阶段也改用同一原版mesh，独立静态bind适配 |
| 凛冬之怒冰杖 | `80C393B8` | 2个身体释放片段；原版primary equipped-anchor和grip |
| 沉默与狂啸冰镰刀 | `80C392C8 / 80C392BD` | 同一身体释放双手；同技能原版投射物mesh/grip用于MC手持显示，未证明原版手持实体调度 |
| 权衡飞刀 / 飞刀戏法 | `80CEC971` | 各1个TP、1个独立FP片段；当前item modifier确切拥有原版道具，MC手槽分配 |
| 风起云涌电棍 | `80C34DEB` | 1个身体释放；同技能原版投射物mesh/grip用于MC手持显示 |
| 利刃弹幕刀扇 | `80CECD75` | 5个身体释放变体；一个含三把刀的原版mesh，不是人工复制三把匕首 |
| 圣盾投掷 | `80C3114F` | 1个TP、1个独立FP；当前技能确切引用的原版投射物mesh，源无grip，显式左手MC适配 |
| 破晓剑 | `80A5AA11` | 2个TP释放片段；原版primary equipped-anchor，源无grip，使用确证rig root |
| 暮光军火斧 | `80C33393` | 1个TP释放片段；同技能原版投射物mesh/grip用于MC主手，显式object-bind快照，原版内部动画未恢复 |

冰镰刀、风起云涌、利刃弹幕、圣盾投掷与暮光斧使用确切同技能投射物mesh作MC手持展示；没有把这些几何称为已恢复的原版手持实体调度。

模型从精确item selector → 所属wrapper → typed component ownership → 原始hash64实体字面引用 → model/stream/payload提取。默认只接原生无蒙皮或identity root刚性几何。几何保留原版poly_mesh，没有另造方块锤、圆盾、法杖。

暮光有明确例外：两源斧实体的全部顶点100%绑bone1；源object bind与inverse数组互逆，矩阵最大误差8.43e-8。原顶点已经在object bind空间，运行bind palette为identity，不再重复应用bone1的90度旋转。转换工具必须显式使用 `--allow-twilight-object-bind-snapshot`，且只允许这两个已审计实体。geometry、证据及binding均标记 `MC_static_object_bind_snapshot`、`native_internal_mesh_animation_verified=false`。内部EntitySequencer尚未解码，不称完整静态原模型；备用 `80C3334E` 仅转换，未重叠绑定或擅自安排双手。原始权重、骨层级、bind/inverse、grip与组件字节在 `mesh/twilight_limits_run1/` 保留。

材质仅移植已确认的原始输入及可解码GBuffer公式。部分颜色是原版纹理按源shader公式烘焙，并非每张PNG都是原包位图。火焰/冰影程序材质、动态视角项、部分Transparents/Distortion仍缺；全部 `native_material_complete=false`。不使用已有电弧贴图或自制发光冒充原版效果。

## 坐标、握点、时钟与生命周期

第三人称socket从身体actor自有locator、实际接受的源contact/wrist姿态和已约束MC前臂逐帧导出。source-to-MC基为 `[y,-z,-x]`；Bedrock导出及运行时Y反射合起来保持此基。1源米对应1 MC block；MC腕端是4+8像素分段手臂。原版mesh grip使用逆矩阵消除，不对齐旧MOD持械姿势，也不整体旋转人物180度。

第一人称飞刀使用独立FP actor资源 `80A8A5B6 / 80A8A5C3`，圣盾投掷使用 `80A8A5B8`，分别由实际FP contact与wrist姿态导出；不共用TP曲线。前两项为右腕22/contact24，圣盾为左腕21/contact23。FP相机基 `[−y,z,−x]` 与mesh基分别处理。FP actor自身未拥有该locator组件，common body marker的局部帧是明确的MC适配，不称原版FP locator归属已确认。手指、完整手腕扭转、原版IK、实时相机投影仍有目标骨架/解码差异。

释放props使用现有服务端START/STOP对应的客户端动作与相位，没有另开动画或伤害计时器。TP只在实际身体clip匹配时显示，FP只进入独立FP双臂pass。普通手持物仅在原版mesh有可绘制批次时抑制。STOP立即结束释放prop；死亡、隐身、实体替换、切世界及资源重载清理，皮肤的取消淡出不延长prop生命。释放片段可见全长是显式MC适配，原版显隐事件未确认。

电棍持续阶段另用 `guardian_skill_mesh_adapters.json`，由现有服务端同步的 `SuperClient selection=2/remaining>0` 控制，动作白名单 `[0,28,29,30,44,45,46]` 含阶段间持械。socket从原版object bind及primary_weapon marker独立计算，未采样/循环cast曲线，也未参考旧MOD持械。原版释放绑定优先；取消/超能到期依据服务端同步寿命结束。旧手工电棍绘制入口及guard人工旋转移除，原资源保留。既有MC特效端点随原版几何端点变化，仍标为MC特效。

电棍idle、sweep、reverse、heavy、guard及air slam身体动画仍是现有MC动作，没有因此变成原版动作。其他持续超能的idle、移动、攻击、格挡、空中攻击、结束等源动作/socket亦未全齐；不得把道具几何替换称为整套持续超能还原。

## 剩余缺口

| 职业/元素 | 仍未确认具名释放动作 |
|---|---|
| 猎人电弧 | 迷失一击 `2716335210`、组合打击 `2716335211` |
| 猎人烈日 | 感应爆炸飞刀 `4016776973`、轻质飞刀 `4016776974` |
| 猎人虚空 | 鬼灵激涌 `1139822080` |
| 猎人冰影 | 枯萎之刃 `1341767667` |
| 泰坦电弧 | 弹道猛击 `2708585276`、地震打击 `2708585277` |
| 泰坦烈日 | 战锤打击 `852252788` |
| 泰坦虚空 | 圣盾强袭 `4220332375` |
| 术士电弧 | 连锁闪电 `1232050831` |

共享近战默认的初始化链已查清，但未确认上述item实际选择它们。已将确切缺边保存在 `actions/REMAINING_BOUNDARIES.md`；不拿默认命中、资源名字或相似动作补齐具名技能。新星折跃/雷霆万钧共享片段 `80A8A6F7`仍未解码，原数据及失败日志保留，两技能其他身体片段不代表该片段成功。

除两项飞刀及圣盾投掷外，本批道具尚无独立FP绑定；未列入当前表的道具不自动算已接。星相主动阶段、跳跃选项差异、持续超能各阶段、射击/瞄准/换弹组合、事件语义、能量伤害状态及完整四元素玩法仍有缺口。被动能力不要求虚构独立动画。

## 复现与验证边界

工具位于 `tools/destiny_skill_assets/latest/`：

- 推进器：`probe_remaining_action_modules.py`、`collect_native_thruster_actions.py`、`classify_native_thruster_directions.py`、现有批量converter、`publish_native_thruster_batch.py`；精确参数以各回执tool/inputs为准。
- 原版道具：`export_skill_mesh_assets.ps1`、`describe_skill_mesh_source_parts.py`、`convert_skill_mesh_props.py`、`publish_skill_mesh_bindings.py`。新增批次只stage，不覆盖已有FP记录。
- 握点：`export_native_skill_sockets.py`、`export_native_skill_fp_mesh_sockets.py`。
- 电棍持续几何：`export_arc_staff_rest_mesh_adapter.py --out <fresh directory> --install`；与释放注册表分开。
- 合并：`merge_native_skill_mesh_bindings.py --additions <new_bindings.json> --out <fresh receipt directory>`；核对已安装body/mesh/texture/socket SHA并保留合并前注册表。

源证据有 `mesh/locked_source_proof.json`、`additional_locked_source_proof.json`、各 `source_parts.json`、`props_run4/source_freeze_receipt.json`。前两批合计535个唯一锁定tag，原始文件、DXBC和贴图输入指纹分别核对；包锁中header/length与全包SHA范围区别记录，不夸大为全部包全量SHA。

最终追加模型与持续电棍代码后的 `compileJava processResources` 已通过，记录为 `compile_and_resources_run6.log`。之前run5及资源run1是中间快照。本轮未进行BB动作重播、打包、安装、本人FP/TP或多人游戏验证。静态合同复查与Gradle成功均不作为完整技能验收。

原A9F9、用户模型/骨架/动画工程及 `art/abilities/d2_pulse_86657/` 保留；脉冲HTML研究仍不代表真实技能调度、完整特效或FP后处理还原。
