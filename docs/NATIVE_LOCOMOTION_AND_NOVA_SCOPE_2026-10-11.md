# AD81身体范围纠正与命运2基础移动重构

> 10月12日后续：B51C/B51E的42控制是原版稀疏创作，缺席的是30个手指控制，前臂/小腿及MC身体owner齐全。扩展至111份源片段、85份条件姿态后，已安装45份身体资源、28个循环进入基础层，包括弓站/蹲四向；尚未编译/实机。本页后文「生产0」只记录run2转换时点。最新接入范围、组合方式与未完成列表见`docs/NATIVE_GROUND_RUNTIME_2026-10-12.md`。

## AD81的Y位移确实会暴露旧遮罩问题

`native_245048_nova_bomb_shared_ad81`原先被标为上半身覆盖，运行时保留腿部下层姿态；但导出躯干位置和旋转包含条件源骨盆运动。它的`torso.position` Y范围为约−2.931到+0.517模型像素。只移动躯干、保持腿根固定会使腰腿连接错开。按当前目标比例计算，旧固定腿根与应有腿根的最大距离左侧约3.738、右侧约4.560像素；这是目标FK数值，尚非游戏截图测量。

当前已解码的49/72主控制包含骨盆、双侧大腿和脚部控制，并非原版上半身专用动作的证据。前臂、小腿等余下23主控制尚未接受，仍依赖原始C8参照。不能把这些参照算成额外解码覆盖，也不能据此宣称原版完整身体动作已还原。

已有primary输出中，骨盆位移、双侧大腿旋转和双侧脚部控制均随片段变化，腿部不只是静态C8。逐项变化范围及源NPZ指纹另存 `nova_body_scope_20261011/run1/source_scope_review.json`，没有为此重跑原版VM、BB或游戏。

本次实际修改：

- `NativeSuperAnimations.upperBodyOnly`不再把AD81归入局部动作。释放期间身体轨一起覆盖，避免程序化腿部步态与它的骨盆各用一套姿态。
- AD81运行JSON由10条变为23条目标轨；原10条逐项保留，补回两侧腿根及条件身体姿态所需轨。保留源Y位移，不旋转模型180度，不钳制高度。
- 双腿根位置与躯干采用同一个骨盆FK；79个采样点最大连接误差约5.33e−15像素。这仅检查条件目标内部连接，不证明缺失关节、原版混合或实机效果。
- 另存77段技能BB副本，只替换AD81，其余76段不变。生产JSON经原SHA匹配后备份更新；用户模型、骨架、已认可A9F9及脉冲研究保留。

最新技能BB：`art/abilities/d2_skills_245048_20261010/nova_body_scope_20261011/run1/guardian_skill_release_batch.bbmodel`。源NPZ、原运行文件、安装备份、轨道范围和数值结果见同目录`repair_record.json`。可重复工具为 `tools/destiny_skill_assets/latest/repair_nova_body_scope.py`。

## 当前移动基础与重构范围

常规`GuardianGaitAnimation`仍读取Minecraft `walkAnimation`相位，并使用程序化屈膝、倾身、着地修正；它不是命运2原始移动动作。枪械上身还叠加现有持械/瞄准层。`GuardianLocomotionAnimation`名称虽然含locomotion，实际承担技能动作层，不能据此认为基础移动已经原版化。

项目另有剑专用`SourceSwordPose`轨迹选段与姿态混合路径，可参考缓存、循环和四元数采样机制；它只覆盖特定剑配置，不等于普通枪械/徒手基础层已完成。旧武器姿态后端当前停用，本次不通过它解码新版片段。

用户已要求基础移动和最终持械都以命运2为准。重构不修改用户模型/骨架，也不以当前MOD持械姿势为起手对齐目标。顺序为：

1. 同一骨盆/根参照下恢复原版站立、蹲伏、方向与速度移动循环；方向依据轨迹，不依据动作表顺序。
2. 恢复实际存在的起跳、空中、下落、着地状态及切换。已有闪身继续地面/空中复用原版四向，斜向保留规范化两轴位移。
3. 持械、瞄准、射击、换弹与技能使用同一基础姿态；真实上半身覆盖保留下身，含骨盆运动的身体动作采用完整身体范围。不能把“解码前缀不完整”等同于“上半身动作”。
4. 独立第一人称手臂、摄像机和握点另行转换；第三人称皮肤/护甲、本人和远端玩家共享一致的目标关节变换。服务端继续负责真实位移，源视觉轨迹不能直接驱动客户端实体位置。

沿用现有PlayerAnimator和刚性关节/四元数轨道能力，当前没有增加依赖的依据。原版仍未解出的层混合不能以近似动作冒充还原。

## 当前新版移动资源链

安装与版本：`E:\SteamLibrary\steamapps\common\Destiny 2`，`245048.26.10.05.2202.v500_live.main`。提取器仍校验EXE、Tiger.dll和冻结源包头。

引用链：身体实体`80C304B0`真实拥有`80C2FFB0`组件→`808025F8`载荷第2296字节→`+CC`字段（文件2500）移动bank `80C2FF9D / 8080260C`，`+D0`字段（2504）选择表`80C2FF9E / 80802625`。注册表为`80C2FF9B`。控制rig `80C3AC72`与骨架`80C3ABDE`也属于同一实体。

当前bank有59组，选择表有293个类型条件与216个类型链接。以当前注册表实际存在的站立/蹲伏、徒手/rifle/sniper_rifle、三职业与两性别共36个显式上下文做静态解释，获得4组、81条引用，去重44个实际片段。条件标签来自当前注册哈希的精确FNV原像；尚未恢复原版运行时输入调度，不能把此静态解释当作运行时分支已验证。

| 静态上下文 | bank组 | 站立片段 | 转身候选引用 | 移动采样引用 |
|---|---:|---|---:|---:|
| 站立 rifle/sniper_rifle | 0 | 80A8A62E | 6 | 19 |
| 蹲伏 rifle/sniper_rifle | 8 | 80A8A621 | 6 | 8 |
| 蹲伏 unarmed | 9 | 80A8A621 | 6 | 8 |
| 站立 unarmed | 27 | 80A8A963 | 6 | 18 |

81条引用共享44个片段，不能宣称三职业分别有44套动作。移动set内部方向loader字段为原始数据；本次没有按其零值或行序命名前后左右。空中/着地及其他拥有的bank/selector对尚未按状态归属。

原始证据均位于 `art/abilities/d2_skills_245048_20261010/native_locomotion_20261011/`：

- `raw/extraction_20261011T145305679.json`：7个当前实体、组件、bank、选择表、注册表与rig/骨架文件。
- `reference_index.json`：类型数组偏移、原始行字节、显式上下文和逐条Hash64物理包引用。
- `clips_raw/extraction_20261011T150116988.json`：44个原始片段，全部成功提取，记录包、大小与SHA。
- `extraction_index.json`：实际片段头与引用反向索引；其中旧API的`mode`指0x146头字段，不是0x181混合模式。转换记录分别保存两者，避免混淆。

提取、转换和接入是不同状态。原始片段集合已取得；条件姿态转换输出由 `convert_native_locomotion.py` 另存，当前不替换生产步态。未接受的组尾保持C8依赖并列缺口；完整primary覆盖也不等于原版所有辅助控制与运行时混合完成。

本批最终输出在`native_locomotion_20261011/converted_run2/`：44段条件姿态/运行格式文件及121段研究BB，保留此前77段技能与模型骨架。40段仅接受19/72主控制，两段B51C/B51E接受42/72；只有徒手站立A963与前移AA6F达到72/72主控制，二者也未恢复完整原版辅助/实时混合。不能把121段工程或44个文件计为完整基础移动接入。

移动方向分别从每个片段的raw+60独立位移解码：四组的四个移动set均为`[+1,0] / [−1,0] / [0,+1] / [0,−1]`，对应骨架局部前、后、左、右。各set不同片段的轨迹方向一致；速度仅按源单位/帧排序，未赋予已验证的物理秒/米。可重复生成的对应关系及逐样本primary覆盖见`converted_run2/ground_profiles.json`；转身行仍只作候选，未按行序命名。

首次目标导出时A963因110 tick超过旧读取上限100而失败，但其原版primary NPZ已保存。随后复用所有44份既有primary数据另存run2，未重跑原版VM；保留run1失败记录。A963在run1中没有写出完整选择视图回执，run2明确记录这一元数据缺口。读取器改为最高1200 tick，动作转换默认仍限100，移动循环导出显式允许1200；保留A963原110 tick/166帧周期，不截短或加速。服务端动作时限规则没有因此改变。

## 可重复流程与验收边界

使用Python312，提取目录须包含一套新核心提取记录，转换目录须为新目录：

```powershell
python -X utf8 -B tools/destiny_skill_assets/latest/collect_native_locomotion.py --out art/abilities/d2_skills_245048_20261010/native_locomotion_20261011
pwsh -NoProfile -File tools/destiny_skill_assets/latest/read_tags.ps1 -TagList art/abilities/d2_skills_245048_20261010/native_locomotion_20261011/clip_tags.txt -SourceLock art/abilities/d2_skills_245048_20261010/source_lock_extended.json -OutDir art/abilities/d2_skills_245048_20261010/native_locomotion_20261011/clips_raw
python -X utf8 -B tools/destiny_skill_assets/latest/collect_native_locomotion.py --out art/abilities/d2_skills_245048_20261010/native_locomotion_20261011 --finalize
python -X utf8 -B tools/destiny_skill_assets/latest/convert_native_locomotion.py --index art/abilities/d2_skills_245048_20261010/native_locomotion_20261011/extraction_index.json --base art/abilities/d2_skills_245048_20261010/nova_body_scope_20261011/run1/guardian_skill_release_batch.bbmodel --out build/native-ground-conversion-new
```

上面已存在的调查目录只供查阅；完整复现请使用新的调查目录，并先用`core_tags.txt`和同一冻结源锁提取核心文件。工具拒绝覆盖已有输出。

本轮没有逐项编译、打包、BB重播、实机、多人或部署。基础移动整体重构、完整技能体系及原版1P/3P验收都尚未完成。继续以批次完成动作接入和缺口记录，再统一执行构建与实机验证。
