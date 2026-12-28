# 上半身动作视角归属与肩部变换修正

> 后续纠正：AD81已从这批“上半身覆盖”中移出。它实际接受的49个主控制包含骨盆、双侧大腿和脚部控制；丢弃腿轨会使腿根不跟随骨盆。当前修正为条件身体动作，保留Y位移和共同骨盆变换。下面12项肩点修正及数值检查仅为历史范围，不能据此认定AD81腰腿连接通过。最新77段技能BB、备份和腰腿检查见 `nova_body_scope_20261011/run1/repair_record.json`；基础移动重构见 `docs/NATIVE_LOCOMOTION_AND_NOVA_SCOPE_2026-10-11.md`。

当前这10项具名近战有两条不同的动作资源路线：身体实体的局部动作，以及武器物品明确拥有的第一人称骨架动作。MOD第三人称使用前者作为上半身覆盖；本人双臂应当使用后者另行转换。不能因为没有腿部轨道，就把当前BB当成只供第一人称渲染的动作并忽略肩部错位。

用户本轮明确：现有MOD持械姿势不正确，最终姿势必须以命运2为准。本轮转换没有读取或对齐现有MOD持械姿势，没有修改原始帧或手写起手姿势。原版完整持械、移动与局部动作混合尚未恢复，保留C8仅是条件采样参照，不能冒充原版运行时的完整基础姿态。

## 当前版本和引用证据

资源安装：`E:\SteamLibrary\steamapps\common\Destiny 2`。重新提取时检查游戏EXE版本、SHA、Tiger.dll和冻结包头：`245048.26.10.05.2202.v500_live.main`。本轮34个资源全部成功提取；清单、源包、大小与SHA保存在 `art/abilities/d2_skills_245048_20261010/upper_body_audit_20261011/raw/extraction_20261011T143405623.json`。

身体路线：具名技能物品→精确367D动作键/364D导出→身体实体`80C304B0`拥有的`80C2FFB0`→`80C2FF9C`选择表→`80C2FF98`→当前Hash64物理表→身体片段。引用具名技能的原始绑定证据仍在 `melee_source_batch_20261011/resolved_run2/named_melee_action_routes.json`。

第一人称对照使用当前武器物品2990047042的精确content group `135AF408`：组件`80CEC382`的`8080356E/8080319B`第11280字节行，`WeaponSkeletonEntityD2`字段偏移11440，Hash64 `B2BA54B601EA0000`→实体`80C34923`→实体拥有的骨架`80C3491B`/控制rig`80C3491C`/动作组件`80C3E65E`→选择表`80C3E653`/bank`80C3E647`→**同一个技能动作键**→另一个原版片段。旧武器导出仅用于定位；上述组件、表和片段均已重新从245048包提取核对。

| 技能 | 精确动作键 | 当前身体片段 | 独立第一人称片段 |
|---|---|---|---|
| 半影冲击 | 682CAF2F | 80A8AB56 | 80A8A606 |
| 陷阱炸弹 | FC3FDB00 | 80A8A8D8 | 80A8A5A6 |
| 圣盾投掷 | B1A98944 | 80A8ABCA | 80A8A5B8 |
| 口袋奇点 | A96ED30E | 80A8ABCB | 80A8A602 |
| 权衡飞刀 | B8DD5818 | 80A8AB51 | 80A8A5B6 |
| 飞刀戏法 | 622694E5 | 80A8AB11 | 80A8A5C3 |
| 投掷飞锤 | EEF22BA1 | 80A8AB1D | 80A8A5B3 |
| 星界之火 | 0D3663E8 | 80A8AB4D | 80A8A600 |
| 焚烧响指 | 41426259 | 80A8ABEF | 80A8A5BC |
| 球形闪电 | 73D45398 | 80A8A926 | 80A8A5A4 |

每项选择行、bank行、Hash64物理引用、骨架拥有关系、源包与SHA在 `upper_body_audit_20261011/view_audit.json`。这是当前版本的静态类型引用链；未执行原版运行时视角消费者，不能据此宣称排他TP用途或各武器变体等价。部分身体片段也使用`fp_melee`音效路径，因此音效文件名同样不能判定视角。

## 两个导出问题

1. 目标双臂/头部与躯干是并列节点。完整身体转换已算出肩点位置，但局部动作过滤器只保留旋转，丢弃所有position轨道；肩点因而无法跟随胸部扭动。这是导出错误，独立于源片段的视角用途。
2. 胸部导出的是相对骨盆旋转，手臂导出的是物体空间旋转。8个新近战的缺席骨盆保持源C8参照，首帧欧拉角约`[8.703,29.348,-1.306]`度；旧导出却删掉了骨盆参照旋转，胸部和双臂参照不一致。不能靠移动首帧手臂或对齐当前MOD持械姿势掩盖。

本轮从已有原版primary采样重新生成派生目标变换，补回`torso.position/rotation`、`head.position`、`leftArm.position`、`rightArm.position`，使胸部与肩点使用同一源骨盆/胸部FK。原先5/9条源所有者轨逐项保留，未新增腿部轨道，也不把C8参照计为新增原版动作覆盖。原始采样、原模型骨架、原77段BB、已批准A9F9及脉冲特效研究未覆盖。

修正覆盖12个局部导出：10项上述近战、A80A候选和新星炸弹AD81。**AD81只有49个通道共享前缀成功接受；这属于解码不完整，不能归类为原版确实只有上半身的完整动画。** A80A仍没有变体绑定，未提升为实际释放入口。

新的独立BB副本仍为77段，只替换其中12个有问题的生成动作；其余65段内容不变。12个匹配原生成SHA的源码运行JSON同步更新并逐文件备份，11个对应现有动作入口，A80A仍仅候选。后续`convert_named_melee_batch.py`复用`upper_body_target.py`，防止新批次继续丢失参照轨道。旧工具快照及旧转换文件保留为历史证据。

## 状态与验证边界

- 已提取：10个独立FP片段及当前拥有关系/选择表证据。
- 已转换/源码接入：12个现有局部输出的肩点与胸部参照修正，源动作覆盖数量不增加。
- 已做必要数值检查：所有烘焙帧（含首帧）的肩点/头部位置与同一胸部FK一致；源所有者轨没有改变，无腿部轨道新增，原BB骨架与其余65段不变。
- 尚未完成：FP解码/重定向/渲染接入、原版完整持械和移动基础混合、独立肩胛/手腕/手指/扭转细节、AD81余下通道、原版阶段/事件时点。
- 本轮未编译、打包、启动Blockbench、实机、多人验收或部署；数值检查不能代替这些验收。四元素完整体系仍有缺口。

修正副本：`art/abilities/d2_skills_245048_20261010/upper_body_audit_20261011/repaired_run3/guardian_skill_release_batch.bbmodel`。安装备份、输入哈希和数值结果：同目录`repair_record.json`。

## 可重复流程

使用Python312，所有输出目录须为新目录。第一次安装前可加`--install`；再次复现不要覆盖已有生成或用户编辑后的运行文件。

```powershell
python -X utf8 -B tools/destiny_skill_assets/latest/audit_upper_body_view.py --weapon-root E:/A1/weapons/workbench/2990047042/runs/latest_20261006_2990047042 --out build/upper-body-view-new --prepare
pwsh -NoProfile -File tools/destiny_skill_assets/latest/read_tags.ps1 -TagList build/upper-body-view-new/tags.txt -SourceLock art/abilities/d2_skills_245048_20261010/source_lock_extended.json -OutDir build/upper-body-view-new/raw
python -X utf8 -B tools/destiny_skill_assets/latest/audit_upper_body_view.py --weapon-root E:/A1/weapons/workbench/2990047042/runs/latest_20261006_2990047042 --out build/upper-body-view-new --audit
python -X utf8 -B tools/destiny_skill_assets/latest/repair_upper_body_batch.py --base art/abilities/d2_skills_245048_20261010/super_action_batch_20261011/converted_run2/guardian_skill_release_batch.bbmodel --out build/upper-body-repair-new --view-audit build/upper-body-view-new/view_audit.json
```
