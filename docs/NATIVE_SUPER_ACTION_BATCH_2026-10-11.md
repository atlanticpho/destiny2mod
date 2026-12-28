# 当前新增：4段超能家族条件动作

本批已提取来源、转换并接入源码；没有编译、打包、Blockbench重播、游戏/多人验证或部署。四元素体系仍未完成。技能效果、原版阶段/事件和独立第一人称继续列缺口，不以动作接线充当技能实现。

游戏资源为 `245048.26.10.05.2202.v500_live.main`，位于 `E:\SteamLibrary\steamapps\common\Destiny 2`。具名目录的Manifest版本单独为 `244213.26.06.29.2000-1-bnet.65864`。

| 职业/元素 | 家族动作 | 当前getter源字段 | 动作键 → 片段 | MC action / tick | 转换范围 |
|---|---|---|---|---|---|
| 猎人/虚空 | 暗影箭矢共享动作 | 80C39E33 instance+1050，429D90 | 6762CAA6 → 80A8AD8A | 66 / 26 | 72主控制，23条身体轨 |
| 术士/虚空 | 新星炸弹共享动作 | 80C368D4 instance+1000，674FE0 | DDA5036A → 80A8AD81 | 67 / 26 | 49控制共享前缀，5条上身轨 |
| 猎人/电弧 | 风起云涌 | 80C3CC7C instance+1000，674FE0 | 515A2E7F → 80A8ABF2 | 68 / 33 | 72主控制，23条身体轨 |
| 猎人/电弧 | 风暴边缘 | 80C34920 instance+1000，继承B810:13/674FE0 | 8880E1D5 → 80A8ACCE | 69 / 34 | 72主控制，23条身体轨 |

引用链保存在 `art/abilities/d2_skills_245048_20261010/super_action_batch_20261011/resolved_run2/super_action_routes.json`：具名物品自己的inventory hash/40字节参数行 → 实际wrapper → 364D动作导出 → 当前注册getter及其真实instance字段读取 → 同一源instance字段的静态动作键 → 80C2FF9C标签/单项选择 → 80C2FF98描述符和一致的handle → 当前包物理Hash64行 → 片段 → 配置AC72/ABDE原骨架主姿态。保存字段偏移、原始字节、版本/源包、SHA、方法汇编及每项条件。

绑定范围为**具名家族的静态条件分支**。getter还存在动态状态分支；本批没有执行原版live activation，也未确认CE03E0条件的游戏含义。此前365C默认值中的AD97/AD80仍是候选，本批没有通过哈希吻合把它们提升为释放动作。AD8A/AD81来自getter实际读取的另一个字段。暗影箭矢的狩猎陷阱/莫比乌斯箭袋、新星炸弹的涡流/灾变共6条目录项，仅共享4个家族动作入口中的前两项；不能说6个变体分别完成。

原版byte181=0的full-weight分支输出internal mode0，byte181=2输出mode4；两者均直接写主输出缓冲区。新增 `current_full_weight_prefix.py` 执行现有受限原版指令块和原版selector，不修改mode/权重或伪造结果。所有已导出主控制仍经原版primary solver，半源帧采样。新星炸弹后23项通道组不匹配当前配置rig，只导出原版selector实际接受的49项共享前缀和5条已选中所属上身轨；不把缺席C8当成新增覆盖。其他三段72主控制均在场，但辅助流、实时完整混合和真正源rig选择仍未证明。

转换沿用源绑定姿态、原父子关系、descriptor→源节点排列及现有正确坐标基矩阵。三段身体动作保留上身与双腿轨；水平根运动从视觉轨移除，本批不创造服务端位移。新星炸弹保持腿部移动叠加。腕部/手指/扭转独立细节、法杖/弓/刀及武器挂点仍受目标骨架与附件缺失限制，不称为完整还原。MC tick=源帧×20/30只是播放器/编辑器适配，不能当成原版时间或释放事件。

可编辑工程：`super_action_batch_20261011/converted_run2/guardian_skill_release_batch.bbmodel`，77段。转换工具检查输入73段逐值保留，模型、骨架、材质和其他工程内容保留；没有覆盖输入工程或用户已批准的A9F9。四个运行JSON安装到MOD已有 `guardian_animations` 目录。

K页超能槽选择，F提交一次动作请求。电弧猎人保留原电弧法杖选项，另外增加风起云涌/风暴边缘动作。虚空猎人/术士各显示一个共享家族动作选项。服务端复用既有动作authority和同一个cast生命周期，检查职业/元素、当前选择、角色/世界实例和忙碌状态，发送本人及追踪者START/STOP，死亡、切换和断线清理接原入口。修正旧NativeMelee入口对所有slot的提前返回，让C近战与F超能可在同一分支独立路由。客户端继续使用现有PlayerAnimator与临时第三人称身体动作策略；独立原版FP为0。

本批没有超能伤害、能量、冷却、射弹、持续攻击、传送或猜测的marker事件。UI明确写“动作 / 效果待接入”；协议源码升24。所有新增条目保留`mod_status=missing`、`runtime_available=false`，另用`animation_only_available=true`表示动作接线。当前43项部分技能效果、390项缺失不变。

可重放命令（输出目录每次使用新名称，拒绝覆盖已有研究）：

```powershell
python -X utf8 -B tools/destiny_skill_assets/latest/collect_super_action_fields.py --exports art/abilities/d2_skills_245048_20261010/melee_source_batch_20261011/super_exports_run1/super_export_candidates.json --out <resolved>
python -X utf8 -B tools/destiny_skill_assets/latest/convert_named_melee_batch.py --routes <resolved>/super_action_routes.json --specs <resolved>/conversion_specs.json --base <preserved-input.bbmodel> --out <converted>
python -X utf8 -B tools/destiny_skill_assets/latest/install_named_super_batch.py --conversion <converted>/output_index.json --out <integrated>
```

`converted_run1`保留原先拒绝结果：旧转换器不接受mode0和不同通道组，0成功/4失败。`converted_run2`补齐分支后4成功/0失败；这只是解码/导出结果，不是游戏验收。安装记录保存转换输入、各输出、源码指纹及工具快照。

当前累计32段条件转换，23段映射源码，其中12段为动作演示入口；17个具名动作家族覆盖25条职业元素目录项。6条新增目录覆盖来自4个共享家族动作，不能混计成6段新动画。另有9段转换候选未分配，14条目录项只有动作无技能效果。原版FP、阶段与关键事件、职业技能/其他超能/持续攻击/手雷/移动/星相主动动作继续接入；全部可接动作批量完成后再统一打包及游戏/多人验证。

转换输出索引复用近战模板，顶层omitted说明误含腿部；三段运行JSON/BB实际已含双腿。`super_action_batch_20261011/conversion_scope_addendum.json`更正该说明并保存原执行工具快照，无重采样、重播或帧数据修改。后续转换器已同步修正。
