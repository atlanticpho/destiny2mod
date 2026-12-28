# 新版近战动作批次：8个新增动作

当前只完成动作转换及源码接线，四元素体系没有完成。本批没有编译、打包、Blockbench重播、游戏或多人验证。

游戏资源：`245048.26.10.05.2202.v500_live.main`，安装目录 `E:\SteamLibrary\steamapps\common\Destiny 2`；名称清单来自单独记录的Manifest版本 `244213.26.06.29.2000-1-bnet.65864`。不使用86657资源格式推定新版格式。

| 职业 | 元素 | 技能 | Inventory hash | 条件动作键 | 动画 | action / MC动画tick | 状态 |
|---|---|---|---:|---|---|---|---|
| 术士 | 冰影 | 半影冲击 | 2543177538 | 682CAF2F | 80A8AB56 | 58 / 23 | 已提取、转换、动作接线；效果缺失 |
| 泰坦 | 虚空 | 圣盾投掷 | 4220332374 | B1A98944 | 80A8ABCA | 59 / 17 | 同上 |
| 术士 | 虚空 | 口袋奇点 | 2299867342 | A96ED30E | 80A8ABCB | 60 / 20 | 同上 |
| 猎人 | 烈日 | 权衡飞刀 | 4016776975 | B8DD5818 | 80A8AB51 | 61 / 28 | 同上 |
| 猎人 | 烈日 | 飞刀戏法 | 4016776972 | 622694E5 | 80A8AB11 | 62 / 18 | 同上 |
| 泰坦 | 烈日 | 投掷飞锤 | 852252789 | EEF22BA1 | 80A8AB1D | 63 / 18 | 同上 |
| 术士 | 烈日 | 星界之火 | 1470370539 | 0D3663E8 | 80A8AB4D | 64 / 18 | 同上 |
| 术士 | 烈日 | 焚烧响指 | 1470370538 | 41426259 | 80A8ABEF | 65 / 18 | 同上 |

每项引用链均保存于 `art/abilities/d2_skills_245048_20261010/melee_source_batch_20261011/converted_run1/source/<hash>.source_contract.json`：具名物品自身hash/40字节参数行 → 当前selector条件wrapper → 34B1 main和34BA modifier → 精确item参数键的367D动作键对 → wrapper中真实364D嵌套导出及80C36AC1访问器 → 34B1:12动作获取方法 → 80C2FF9C精确标签/单项选择 → 80C2FF98描述符/Hash64 → 当前包的物理Hash64行 → 动画 → AC72有序通道组/ABDE骨架 → 条件主姿态。没有继续寻找弹药/伤害消费入口。

这是可复查的**条件静态动作绑定**；没有执行原版live activation、武器姿态/动作状态选择或完整混合，不能将条件绑定写成实机分支已经确认。八项均为72控制域、S/R/T各61项在场；11项缺席保持原AC72 C8字节，不算额外动作覆盖。复用当前原版shared-prefix选择与primary solver；每半源帧采样。独立辅助流尚未合成。

重定向沿用已有基矩阵 `[[0,1,0],[0,0,-1],[-1,0,0]]` 和绑定姿态相对旋转，保留原父子关系及descriptor→源节点排列；每项输出9条已选中骨骼所属的上身轨。保留术士/泰坦/猎人各自的片段，不镜像或转180度替代来源动作。腿、根运动、手指/腕部独立细节、持械握点和原版第一人称尚未还原。MC动画tick=源帧×20/30是编辑器/播放器适配，不能当成原版实时帧率或事件时点。

可编辑工程：`art/abilities/d2_skills_245048_20261010/melee_source_batch_20261011/converted_run1/guardian_skill_release_batch.bbmodel`，共73个动作，完整保留输入工程65个动作以及模型、骨架、材质和其他工程内容。MOD运行文件位于 `src/main/resources/assets/destiny2mod/guardian_animations/native_245048_*.json`，本批仅新增8个文件。

源码入口：`GuardianAbilities.request` → `NativeMeleeAnimations.request`。K页近战槽选择当前职业/元素的已导入动作，C一次手势提交一次请求；服务端检查身份、职业/元素、当前动作、抑制及角色合法性，并发布已有START/STOP动作身份。自然结束、死亡、维度/职业/元素切换、失效角色及服务端退出清理沿用现有authority与生命周期。上身覆盖和行走腿部叠加沿用现有PlayerAnimator/盔甲共享动作实例；这些是接线事实，兼容性实测尚未进行。

本批**只播放动作**，不扣能量、不添加冷却、不生成射弹、不造成伤害、不猜marker的原版功能。UI明确写“动作已接入，效果待接入”；官方技能定义的`runtime_available`仍为false。原有雷霆一击、诱捕炸弹、球形闪电和四元素闪身的MC效果入口保持原逻辑。本批本人视角沿用临时第三人称身体动作策略，独立FP片段为0，不宣称完成第一人称还原。

协议源码扩到23（action58–65），当前没有对应的新包，也没有部署。历史编译、A9F9预览及旧LAN记录不能用来验收这8个动作。

重复执行流程（每次使用新输出目录，已有研究输出拒绝覆盖）：

```powershell
python -X utf8 -B tools/destiny_skill_assets/latest/collect_named_melee_actions.py --out <batch> --prepare
& tools/destiny_skill_assets/latest/read_tags.ps1 -TagList <batch>/missing_tags.txt -SourceLock art/abilities/d2_skills_245048_20261010/source_lock_extended.json -OutDir <batch>/raw
python -X utf8 -B tools/destiny_skill_assets/latest/collect_named_melee_actions.py --out <resolved> --resolve
python -X utf8 -B tools/destiny_skill_assets/latest/convert_named_melee_batch.py --routes <resolved>/named_melee_action_routes.json --base <preserved-guardian.bbmodel> --out <converted>
python -X utf8 -B tools/destiny_skill_assets/latest/install_named_melee_batch.py --conversion <converted>/output_index.json --out <integrated>
```

原始包提取依赖当前source lock与Tiger.dll；转换依赖项目已有Python库和当前原生代码镜像。日志、原始字节、输入/输出SHA、动作键、源包、事件原始值、采样NPZ、运行JSON和BB均随批次保存。缺少缓存/原生镜像时应补充这些明确路径，不以旧版工具替换。

23项具名充能近战中，当前有10项经本次367D/364D短链取得动作，其中诱捕炸弹、球形闪电已经接入过；其余13项在这条有界协议中没有精确动作路由，列在 `resolved_run2/named_melee_action_routes.json` 的`gaps`中。这不是原版没有动作的结论；需要继续追踪实际共享动作/其他图路径。屏障/裂痕、超能/持续动作、跳跃与移动、手雷、星相主动动作和独立FP也仍在总清单中，不能以这8项结束任务。

总账仍是433条职业内选项，43项部分技能效果、390项效果缺失；这8项属于390项中的“动作已接入、技能效果缺失”。累计13种具名技能、19条职业元素动作入口、28段条件转换、19段实际源码映射，仍有9段候选未分配。完整原版技能验收及本批实机验收均为0。等所有可接动作完成后统一编译、打包和第一/第三人称、多人验证。

职业技能/超能/移动另批补提取265个当前版本组件；92条具名物品在同一有界协议中没有可接路由。原始字节、包版本和结果保存于 `melee_source_batch_20261011/class_super_source/`。这些组件已提取，未宣称为动作或已接入技能；后续继续其他实际动作图路径。

后续直接导出检查已保存暗影箭、新星炸弹、Gathering Storm、Storm's Edge四组wrapper（6项技能）的364D导出、当前注册方法与365C默认值候选。方法存在动态状态分支，默认值尚未绑定到其实际输出；详见 `melee_source_batch_20261011/super_exports_run1/super_export_candidates.json`，当前只标候选，不新增接入或转换计数。

版本、8个片段的源包/物理Hash64行、285个新提取组件的回执与当前可重放工具快照统一索引于 `melee_source_batch_20261011/source_version_evidence.json`。
