# 独立原版第一人称近战批次

任务仍在进行。本页保留最初10近战FP批次的提取/转换记录；后续加入两份手雷FP，最新12份Hand旋转、统一肘腕骨长与掌背绑定见 [第一人称肘腕与掌背绑定修正](NATIVE_FP_HAND_BINDING_2026-10-12.md)。12FP已有统一实际画面捕获，视觉未通过；最新掌背修正尚未实机图审。下文“实机0”“手腕未呈现”和旧玩法计数均为初始批次历史，不能作为当前覆盖数量。完整原版组合、第一人称投影和四元素体系仍未验收。

## 当前源与视角归属

源安装为`E:\SteamLibrary\steamapps\common\Destiny 2`，EXE为`245048.26.10.05.2202.v500_live.main`，继续使用冻结`source_lock_extended.json`。官方清单标签版本仍为244213，不能当成EXE资源版本。

沿既有`upper_body_audit_20261011/view_audit.json`的明确物品第一人称字段追踪：物品2990047042 → content group135AF408 → 80CEC382记录11280的WeaponSkeletonEntityD2字段11440 → Hash64 B2BA54B601EA0000 → FP实体80C34923 → 自有骨架80C3491B、控制rig80C3491C、动作组件80C3E65E、选择表80C3E653、动作bank80C3E647 → 技能键 → Hash64/源包/记录偏移 → 独立FP片段。

23份资源由`native_melee_fp_20261012/raw/extraction_20261011T175153041.json`重新提取并核对SHA；10项技能与此前身体动作使用同一明确技能键，但片段不同。该静态对应确认的是当前物品拥有的FP资源，其他武器上下文、实际运行选择和独占视角消费仍未执行。不能仅凭fp_melee音效路径判定视角。

| 职业 | 元素 | 技能 | 身体动作 | 独立FP动作 | MC动作ID |
|---|---|---|---|---|---:|
| 术士 | 冰影 | 半影冲击 | AB56 | A606 | 58 |
| 猎人 | 虚空 | 陷阱烟雾 | A8D8 | A5A6 | 49 |
| 泰坦 | 虚空 | 圣盾投掷 | ABCA | A5B8 | 59 |
| 术士 | 虚空 | 口袋奇点 | ABCB | A602 | 60 |
| 猎人 | 烈日 | 权衡飞刀 | AB51 | A5B6 | 61 |
| 猎人 | 烈日 | 飞刀戏法 | AB11 | A5C3 | 62 |
| 泰坦 | 烈日 | 投掷飞锤 | AB1D | A5B3 | 63 |
| 术士 | 烈日 | 星界之火 | AB4D | A600 | 64 |
| 术士 | 烈日 | 焚烧响指 | ABEF | A5BC | 65 |
| 术士 | 电弧 | 雷电球 | A926 | A5A4 | 26 |

表中动画哈希均以80A8为前缀；全部10项均是条件姿态及MC适配，不能称完整原版技能实现。动作40的手写连锁闪电没有因名称相似被替换成雷电球。

## 解码与原版约束缺口

FP rig为76控制；9份片段为76控制，圣盾投掷为78控制。原版1414290/51B34E前缀选择实际接受相同的前72控制，后4/6个武器组不匹配。所有接受字段均已解码；目标rig的4个尾控制保留原始C8。没有改组哈希，也没有把尾部默认值算成解码成功。

`decoded_run2`保存10份NPZ、全部控制/输出置换、源绑定姿态、父子层级、选择mask、原始前缀视图、源时间与原版DC9D80求解回执。完整姿态采样只执行这一批；此前`decoded_run1`在父级假设检查处停止，没有采样。FP的控制2/5/6父级有意不同于骨架层级，原始两套数组均保留交给原版求解，没有强行改成TP的父子关系。

原版primary中的手腕是独立目标，不能把肘到手腕变化直接当成可伸缩前臂。`converted_run1`保留该原始primary的端点研究BB和可读JSON，不安装。`converted_mc_run1`是运行转接：以源肩点、手腕目标和源肘方向为约束，以这套FP骨架的绑定骨长求解MC双段手臂。长度保持约4.363/4.071像素；少数不可达目标夹到臂展，逐帧残差及肘点调整保存在转换索引。这是MC重定向约束，**原版外部IK尚未恢复**。不修改原始NPZ，不把适配后的肘点说成原版解算结果。

## 坐标、工程与相机边界

源坐标+X前/+Y左/+Z上 → 手部视图+X右/+Y上/+Z后，矩阵为`[[0,-1,0],[0,0,1],[-1,0,0]]`，行列式+1；每源单位16像素。肩点位移、上臂方向、前臂方向各自转换。没有整个模型转180度或关键帧取反镜像。

相机基点来自当前身体实体明确拥有的80C3ACBF中fp_camera记录2176，父级root0，源默认高度1.6600000858。身体实体/相机组件/骨架另外重新提取3份并验证所属关系。该默认值仅作为MC转接相机原点；FP实体本身没有自有8080819D组件，尚未恢复其实时provider选择、FOV、镜头动作和武器投影。没有用b_utility动画抵消相机，也没有用当前MOD持械姿势校准。

两个独立双臂BB各10条；运行版本为：

`art/abilities/d2_skills_245048_20261010/native_melee_fp_20261012/converted_mc_run1/guardian_native_independent_fp_melee.bbmodel`

原始primary端点研究版本位于相邻`converted_run1`。它们与既有身体BB188条、技能BB77条、用户FP工程及A9F9分别保存。BB分设肩枢轴、肘枢轴与几何缩放节点，几何缩放不传给下一关节。运行时用四元数插值；BB编辑器为半源帧烘焙的Euler线性键，键间曲线不能宣称与原版完全等价。

目标只有MC双段块状手臂：原始手腕旋转、手指、扭转辅助骨和原版手部网格未呈现。皮肤分段生成新的肘部截面，UV切分不是原版手部材质还原。

## 源码接线与服务器边界

10份运行资源安装到`guardian_animations/fp/`，契约`guardian_fp_profiles.json`。`NativeGuardianFPAssets`沿用资源重载系统及GuardianMotionClips格式校验，另读取独立FP肩点、四元数及固定骨长，不把这些轨道用到第三人称身体。

`ArcFirstPersonRenderer`的现有手部入口优先调用`NativeGuardianFirstPersonRenderer`。它读取现有服务器确认的动作身份、开始tick、duration与世界资格，用归一化进度采样独立FP。主手绘制整对手臂，副手及物品绘制被取消；沿用Iris实体手部pass过滤。装备护手与皮肤回退分别绘制上下段，并从实际绘制变换发布肩/手挂点。取消、到期、死亡、切换世界或动作后立即失去播放资格，不存新的动作/历史姿态缓存。

没有新增网络包、动画侧技能事件或伤害/能量/位移逻辑。已有纯动作入口仍然只是动作入口。新FP时长不决定原版命中或释放时点；这些原版事件仍缺证据。取消与装备切换规则、Shader/Iris、皮肤/护手、本人1P/3P和远端多人均待统一实机验证。

本批只集中做一次4个Java/6个Python源码语法检查，未做Java类型分析、编译、打包、部署、BB重播或游戏验证。该检查不计作技能验收。

## 重复执行

所有输出使用新目录。先collector生成tags.txt，使用当前read_tags.ps1及冻结源锁提取，然后finalize。相机额外提取80C304B0/80C3ACBF/80C3ABDE；转换器验证实体自有关系及记录结构。

```powershell
python -X utf8 -B tools/destiny_skill_assets/latest/collect_native_melee_fp.py --out <新FP目录>
# read_tags.ps1 -TagList <新FP目录>/tags.txt -SourceLock <冻结锁> -OutDir <新FP目录>/raw
python -X utf8 -B tools/destiny_skill_assets/latest/collect_native_melee_fp.py --out <新FP目录> --finalize
python -X utf8 -B tools/destiny_skill_assets/latest/decode_native_melee_fp.py --references <新FP目录>/reference_index.json --out <新解码目录>
python -X utf8 -B tools/destiny_skill_assets/latest/retarget_native_melee_fp.py --decoded <解码目录>/output_index.json --camera-raw <相机提取目录>/raw --out <新转换目录> --arm-constraint mc_two_bone
python -X utf8 -B tools/destiny_skill_assets/latest/stage_native_melee_fp.py --conversion <转换目录>/output_index.json --out <新整理目录> --install
```

源解码依赖已冻结的current stage2镜像、项目现有原版codec/primary VM及`current_bounded_prefix.py`，执行脚本、依赖SHA与输入证据随解码/集成回执保存。重定向只读缓存，不重跑原版解码。整理器在写任何文件前检查整个安装集合，拒绝覆盖不同内容。

## 未完成事项

本批已提取10、条件primary已解码10、MC转接已转换10、源码已接10；实机0、完整原版组合0。原版IK/辅助层、武器尾控制及完整握点、其他FP技能/超能/移动、实时相机/投影、技能释放事件和玩法均有缺口。

地面28循环、空中5段保持既有源码接线；空中20份未绑定/18份组不匹配/AABB身体不完整未改变。三个动作组件属性的有界检查记录在`native_airborne_20261012/action_context_properties_20261012.json`，只得到方法序号，没有找到解释注册上下文0的当前记录；没有因此替换选择分支或扩大无关入口搜索。非弓legacy53、基础起跳/落地和完整持械组合继续开放。
