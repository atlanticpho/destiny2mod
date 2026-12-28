# 人物基础层：原版目标控制与 MC 关节适配

本批继续人物动作，**人物持械和四元素技能仍未完成**。源码接线、条件转换、编译和实机状态分别记录。当前资源版本保持 `245048.26.10.05.2202.v500_live.main`；没有切换到旧版资源。

## 当前数量与边界

| 项目 | 本批当前状态 |
|---|---|
| 地面原始片段 | 111 份已提取、条件 primary 已采样；本次追加原先未采样的 26 份 |
| 地面原版身体 owner 资源 | 45 份原有运行文件保留 |
| 地面 MC 关节适配 | 66 份；公共 19 控制已接受，原版后 53 控制及 IK 未恢复 |
| 地面源码播放 | 84 份配置：14 类上下文 × 站/蹲 × 三职业；83 个唯一循环、24 个唯一转身 |
| 地面未绑定 | 4 个非循环移动候选；没有猜成起步或停止 |
| 空中原始片段 | 44 份已提取、条件 primary 已采样；本次追加原先未采样的 18 份 |
| 空中原版身体 owner 资源 | 25 份原有运行文件保留 |
| 空中 MC 关节适配 | 19 份：18 份组尾不匹配，AABB 为当前组下仅创作 19 控制，两种原因分开记录 |
| 空中源码播放 | 42 份配置：14 类上下文 × 三职业；五个已命名动作键共 16 个唯一默认分支片段 |
| 空中未绑定 | 28 份运行资源；包含未命名动作键、其他 context0 分支和 land_hard；未猜消费者或着地阈值 |
| BB | 最新 317 条研究工程；原 188 条、后续原始 primary 及新增 MC 适配分别保留，不替换用户工程 |
| 独立 FP 近战 | 前一批 10 份条件转换/源码接线保持；没有将本批 TP 基础姿态用于 FP |
| 构建与游戏 | 本批不打包、不部署；本人 FP/TP、远端、多人验证均未进行 |

地面配置按真实静态选择保留职业差异：站立持火箭筒时，泰坦选择源 group5，猎人/术士选择 group4。两性别在各职业配置内一致。已注册上下文为 unarmed、rifle、sniper_rifle、pistol、sidearm、shotgun、fusion_rifle、rocket_launcher、machine_gun、smg、bow、sword、glaive、grenade_launcher。具体原版实时 context 生产者仍未恢复。

MOD 枪械分类更细：auto/pulse/scout/trace_rifle 映射 rifle，hand_cannon 映射 pistol，sniper 映射 sniper_rifle；这是明确的 MC 分类适配，不当成已解出的原版分类生产逻辑。已有 SourceSwordPose 仍优先，不被通用剑基础配置替换。瞄准、射击、换弹、拉栓、拔枪等暂时交还既有武器层，**因此最终命运2持械尚未完成**。

## 公共 19 控制能提供什么

当前原版前缀明确接受骨盆、胸、头、上臂、大腿、手腕和脚目标等 19 个控制。前臂/小腿所在控制 62/63、58/59 未被接受，不能拿 C8 默认输出冒充它们的动画。

新增 `retarget_native_body_targets.py` 只读这些已保存 primary，使用原版 bind 的两段骨长、已接受上关节的方向/扭转参照和已接受的手腕/脚目标，求 MC 的双骨骼约束。未接受的中间关节不提供运动 pole。原始 primary 不修改，缺失源组不改名，不重跑已采样片段。不可达目标夹取残差逐帧保存；地面两臂最大残差为 0，双腿最大残差约为绑定总长的 0.924% / 0.655%。

这不是原版 IK。原版肘膝限制、地面接触调整、下关节扭转、手腕/脚朝向及手指仍有缺口。MC 胳膊 4/8、腿 6/6 的分段比例与原版绑定比例不同，保留源方向不等于精确恢复 MC 手腕/脚的世界位置；工程中也没有宣称完整原版还原。

原有 45/25 份身体 owner 齐全的文件保持不变，新增适配放在独立 `guardian_animations/ground_mc/`、`airborne_mc/` 下。契约与加载器分别接受 `native_accepted_body_roles` 或 `mc_accepted_targets_constraint`，后者必须带已接受端点及约束策略标记，不将其身体 owner 齐全字段改成 true。

## 播放和组合

地面仍按观察到的实体位移推进周期，相邻原版方向/速度混合，随后从四元数和共同骨盆重建连接点。斜向使用原版相邻方向，不旋转前移来冒充侧移。上半身技能继续在同一骨盆参照上组合，皮肤、护甲和持械关节入口共享姿态。

24 个转身的正负方向和 60°/120° 转角来自独立根旋转。源 +Z 正 yaw 转向人物左方，MC 实体正 yaw 转向右方，所以渲染朝向取相反符号；没有增加整模型 180° 补丁。源 loop=1 的转身在 MC 静止视线/身体偏差达到 30° 时播放一次；选择最接近的源角度，视线变化达到 9°/tick 时选快 120° 变体。阈值、选择和一次播放都是 MC 调度。移动、反向输入、资源重载、死亡、换世界或离开支持状态会取消/重置。根平移不作用于实体，朝向仅在渲染范围内临时应用。

空中只沿既有静态 default context0 分支，不替换成其他外观相似分支。既有 HUNTER_JUMP、普通术士 action38/action39 的服务端身份和寿命保持；二段跳/收招归一化到已有窗口，滑翔起手后进入持续，非循环源动作保持末帧。循环首尾不一致时增加一源帧时长的 MC 四元数闭合段，不修改源键。空中姿态的真实原版输入参数、阶段消费者和事件时间仍未恢复。

## 证据与复现

证据根目录为 `art/abilities/d2_skills_245048_20261010/`。

- 地面拥有关系/静态选择：`native_locomotion_extended_20261012/reference_index.json`；111 份资源的原提取回执保留。
- 追加公共目标 primary：`native_locomotion_extended_20261012/legacy_targets_run1/output_index.json`、`native_airborne_20261012/legacy_targets_run1/output_index.json`；分别 26 / 18，失败 0。
- MC 地面转换/安装：`native_body_targets_20261012/converted_run1/output_index.json`、`staged_run3/installation.json`。
- MC 空中转换/安装：`native_airborne_20261012/mc_targets_run1/output_index.json`、`targets_staged_run1/installation.json`。
- 最新 BB：`native_airborne_20261012/mc_targets_run1/guardian_native_body_targets_research.bbmodel`，317 条；原始 primary、MC 适配均有独立名称。
- 转身初批：`native_ground_turns_20261012/staged_run1/turn_binding.json`；其 12 个弓转身已由当前完整地面契约保留并扩展为 24 个唯一片段。

所有工具要求新输出目录。提取仍用源锁和 `read_tags.ps1`；转换器的 `--skip-tags-from` 保留既有采样，不能重跑改名。`retarget_native_body_targets.py --conversions ... --base ... --out ... [--domain airborne]` 只做目标转换。`stage_native_body_targets.py` / `stage_native_air_targets.py` 接原始转换、MC 转换及引用索引，安装只允许新增相应资源；生成契约更新须携带现有 SHA，先备份再替换，用户改过的文件拒绝覆盖。

## 未完成的来源与接入

扩大 rig 有界检查本次请求 43,698 份 wrapper，43,617 份可读取、392 个已解出控制 rig，未找到 legacy53 组；另 81 份初始化最新 Tiger 后仍返回无效/全零结构，明确拒绝。此前 8032 大小集合另有记录。此结果仅覆盖请求的 6000..14000 字节、排除既有身体包及已查大小的集合，**不是全安装不存在的证明**。记录分别在 `two_group_size_rigs_run1`、`variable_layout_rigs_run1`、`remaining_body_size_rigs_run1`、`unread_cohort_retry_run1`，没有继续盲找接口。

原版持械 ready/put_away 新提取 13 份片段、336 个静态探针，保留于 `native_equipment_20261012/`。当前绝对 primary 入口没有接入它们：两份匹配组的弓片段因源组合域被拒绝，其余 11 份先在组匹配条件处跳过；不能把 ready 末帧直接伪称原版 idle。须恢复对应组合及 TP 真实武器挂点，再接最终持械。

还缺：完整 FP 基础动作、原版握点/持械/瞄准/射击/换弹组合、未命名空中/着地状态、原版外部 IK/辅助层、四元素技能剩余动作与玩法、统一编译和本人 FP/TP/远端/多人实机验收。四元素覆盖清单及既有技能玩法数量没有因本批人物基础研究增加。人物基础层不能据此标记完成；后续顺序仍是人物持械与基础组合，再接剩余技能动画。
