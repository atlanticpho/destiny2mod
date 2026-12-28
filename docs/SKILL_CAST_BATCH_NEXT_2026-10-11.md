# 下一批技能释放动作：赌徒闪身与球形闪电

2026-10-11。沿用已批准的源动作批量接入顺序，不等待原版内部 gameplay 消费者全部恢复，也不将 MC 适配参数当作原版事件。神射手闪身 A9F9、第一批雷霆一击和陷阱炸弹的资源与记录保留。

本批已实际完成 **2 项技能、5 段转换、2 段分配实际 MC 施放入口、0 项本批实机验证**。第一批3段转换/2段实际施法与本批累计为8段转换/4段实际施法；这个新增批次计数不包含已批准的 A9F9。已转换和已接入依据实际输出、生产资源及映射核对，打包结果另记。

## 动作与交付状态

| 职业 × 元素 × 技能 | 源 clip / 独立动作键 | 已生成目标产物 | 生产分配 | 本批实机 |
|---|---|---|---|---|
| 猎人 × 电弧 × 赌徒闪身，inventory `426473317` | `80A8A8D5` / `D3244049` | 61 个源点、23 轨、runtime 长20 tick | action48；仅地面纯向前的 MC 选择条件 | 未验证 |
| 同上 | `80A8A8CA` / `C6E7A28D` | 61 个源点、23 轨、runtime 长20 tick | 已复制为可加载候选，未分配动作或原版方向 | 未验证 |
| 同上 | `80A8ADC4` / `E753B31F` | 61 个源点、23 轨、runtime 长20 tick | 已复制为可加载候选，未分配动作或原版方向 | 未验证 |
| 同上 | `80A8ADC7` / `0DAEB222` | 61 个源点、23 轨、runtime 长20 tick | 已复制为可加载候选，未分配动作或原版方向 | 未验证 |
| 术士 × 电弧 × 球形闪电，inventory `1232050830` | `80A8A926` / `73D45398` | 51 个源点、9条上身轨、runtime 长17 tick | action26；上身覆盖，原MC球体调度保留 | 未验证 |

四段赌徒闪身分别来自四个独立动作键和单 choice，不能把 `state160=4/3/1/2` 改写成前后左右。当前仅选择 A8D5 作为地面纯向前 MC 动作是接入策略，源方向、源视角和源阶段仍未知。其他方向仍走已有作者动作 action23；没有用其他三段编造原版变体条件。

## 来源、转换及损失

源版本 `245048.26.10.05.2202.v500_live.main`，EXE SHA256 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`。Manifest `244213.26.06.29.2000-1-bnet.65864` 是覆盖清单来源，不替代实际 PKG/EXE 版本。

赌徒闪身具名链为 inventory `426473317` → item `80DE1229` → key `3192B8D4` → wrapper `80C36BB8` / modifier `80C36BB5` row19 typed `3446` → program `967CE249` row1 → 四独立动作键 → `80C2FF9C` / typed `25E1` 单 choice → `80C2FF98` / Hash64 物理记录 → 四段 clip。完整原字段与输入指纹见 `art/abilities/d2_skills_245048_20261010/batch_next/gambler/run2/gambler_source_contract.json`，SHA256 `f5a3f053a0f4d6f61daa2b3d44d5e166c96530f4fd21135b781701183d6794a4`。这是条件静态源链，未观察原游戏当次激活。

球形闪电具名链为 inventory `1232050830` → item `80DE1205` → selector91 / slot2 / key `9C33629B` → wrapper `80C30F5D` / main `80C3280F` / modifier `80C30F5B` → exact row16 typed `367D@9120` 与 main 默认 `365C@22960` 的 key `73D45398` → lookup definition121 / bank910 / handle892 → Hash64 `37915EF54A1C0000` → `80A8A926`。嵌套 getter/accessor 的条件签名连接也保留；实际源方法当次调用、profile 与 clip 选中未观察。合同 `art/abilities/d2_skills_245048_20261010/batch_next/ball_lightning/run3/ball_lightning_source_contract.json`，SHA256 `63013b71d8363a762f954210363c927c44f50fb7e501e7fbb4d351b48a87fe85`。

赌徒四段 primary 具完整72通道 presence，按配置 `80C3AC72` / `80C3ABDE` 的实际 ordered groups 与 descriptor `+2C` 非同序映射求解。31 个源帧按半帧取61点，保留源 pose NPZ；当前原 `DC9D80` 求解采用条件默认 root，不能称为完整角色姿态组成。source `mode_raw=1` 保留原值，不据此命名 additive；每段 raw+28 named stream 与 raw+60 `8B42` 附加流未组合，世界根运动、武器握点和手指未移植。

目标是当前 MC 身体 reader，`source_view=null`、`source_phase=null`、`target_view=tp`。时间使用 `mc_tick=source_frame*20/30` 编辑/播放适配，最后键为20 tick；这不等于已证明原 gameplay 秒数或事件时点。当前 runtime 使用 linear 插值，静态目标模型、骨架及绑定姿态沿用模板，不新增镜像或整模180度修补。目标不能表达的原脊柱、肩胛、腕和手指细节继续列为损失。

球形闪电原 source 的 raw `0x181/0x182=02/00` 对应当前单 constituent weight1 的 internal mode4；raw+146 的独立 u16 原值0另行保留，不把两组字段混同。run1 实际为 `ValueError: not enough values to unpack`（386B键/指针位置的guard），run2 实际为 `ValueError: Nested definition changed`（内嵌381D头的guard）；两次源结构解析guard拒绝记录保留。原0x181的十进制偏移误读另行纠正，未改变源字节；run3 为有效非零产物。26个源帧按半帧取51点，S/R/T 各61/72，缺 `[0..6,58,59,64,65]`；这些位置保留配置 rig 的原 C8，不标 present，也不算额外源覆盖。

A926 只导出 `torso.joint_rotation`、`torso.bend`、`head.rotation`、双臂 rotation，以及双前臂对应的 joint_rotation/bend，共9轨。源 frame0..25 对应最后键16.666666666666668 tick、runtime 取整长17 tick；省略 pelvis/腿/全部 position、腕/手指/独立扭转、世界根运动、源 gameplay 事件与附加流。它不是完整全身恢复。marker1 存在于源 frame4，功能未知，未与 MC tick7 生成球体绑定。

## 可编辑工程、运行时文件及复跑

赌徒转换器 `tools/destiny_skill_assets/latest/convert_current_gambler_casts.py`，SHA256 `3daeab1aa73eb64e37baf5b6d79829fb972a8d08ee5bb44bdc38b01785f37a7f`；实际成功输出为 `art/abilities/d2_skills_245048_20261010/batch_next/gambler/run2/`。

| 文件 | SHA256 / 用途 |
|---|---|
| `gambler/run2/output_index.json` | `27d5872ff47b0ecfb498155a6f0955bbbcf4863b93a1bd58274a2dc40bef8741`；四段输入、原求解及转换产物 |
| `gambler/run2/gambler_conditional_target_tp.bbmodel` | `726249297cfe4e820c748c1ab9bca7daeb74fee4beb64f5621574497c3e98d5d`；保留原57段并追加四段，共61段 |
| `gambler/run2/runtime/native_245048_gambler_a8d5.json` | `2f557939200b725028146ca6ad060b55f7837a36ca78f872aef065eaa113d824` |
| `gambler/run2/runtime/native_245048_gambler_a8ca.json` | `2a841085e8cde90c9113650f47cd8732d304b86ce3aa0af1a9766aa521506a14` |
| `gambler/run2/runtime/native_245048_gambler_adc4.json` | `d79c1799ea2c204a049fbbeecfd2558826cc9ae85a7091c1d414978e906a460b` |
| `gambler/run2/runtime/native_245048_gambler_adc7.json` | `2e7265f914ed3c436f99acd986ebf0cdc6f6716df65b5784dfc45e655196ce50` |
| `ball_lightning/run3/output_index.json` | `13b177aa20c34f7ddaf5ccaf04eeddb02cb41ddd21c4aba5bc286114750af715`；A926来源、presence、条件求解及转换产物 |
| `ball_lightning/run3/runtime/native_245048_ball_lightning_a926.json` | `49465038acff3ca579bd82198bc5da1b2efbd0a910753c953e08bf9e80b30733` |
| `ball_lightning/run3/ball_lightning_conditional_target_tp.bbmodel` | `919aaae579a461dca8343c1d8cdfce7cd37e394cf5af2415c4bb1490ecf7fa6e`；原57段+1，共58段的独立工程 |
| `combined/run1/guardian_skill_release_batch.bbmodel` | `9ef21d445912cfe68b07d4d48126bf6fb7d5ac813695d7b81110ce551456e439`；实际合并62段，模型/骨架不变 |
| `combined/run1/merge_index.json` | `14c838b0949d77e4703e24722d28235c0028368467517d04c71007796fbb5554`；61段Gambler工程+Ball1段 |

上述 runtime 与工程路径均相对 `art/abilities/d2_skills_245048_20261010/batch_next/`。五份 runtime 已与 `src/main/resources/assets/destiny2mod/guardian_animations/` 同名生产文件指纹对应。工具报告的 `MOD_integrated=0` 表示转换器只生成资源，实际生产映射另在本记录核对；不会改写冻结转换报告。Gambler首轮把数组 data header 当 pointer head 的拒绝记录保留，run2 已按已核字段读取。

Ball 转换器 `art/abilities/d2_skills_245048_20261010/batch_next/ball_lightning/convert_ball_lightning.py`，SHA256 `5ac78bc289d0de5b1604d1b041b718b83f2e0f5caeb8270885e4ff04bddd9c4e`；有效输出 run3。合并工具 `tools/destiny_skill_assets/latest/merge_current_skill_batch_projects.py`，SHA256 `af223e751f10bcec94187eb5ec1ffb525b82af48e2dbed9b580d62a269ec1e53`。合并只追加动画，保留原内容；没有执行 Blockbench 应用验收。

批量编排入口为 `tools/destiny_skill_assets/latest/replay_current_skill_release_batch.py --out <全新目录>`，SHA256 `f69ed54ec8d0abd7290c6b05d26444bd1fe2c535c9b32fdb4f7c3039f572a870`。编排器本身本轮未执行；第一批、Gambler、Ball 子转换及合并各自已实际执行，不能把它们的结果写成编排器端到端复跑记录。

从项目根目录对全新输出目录复跑，拒绝覆盖既有材料；本次文档任务没有重跑转换、Blockbench 应用或游戏：

```powershell
& 'C:\Users\Administrator\AppData\Local\Programs\Python\Python312\python.exe' -X utf8 -B tools/destiny_skill_assets/latest/convert_current_gambler_casts.py --out art/abilities/d2_skills_245048_20261010/batch_next/gambler/replay_new
& 'C:\Users\Administrator\AppData\Local\Programs\Python\Python312\python.exe' -X utf8 -B art/abilities/d2_skills_245048_20261010/batch_next/ball_lightning/convert_ball_lightning.py --out art/abilities/d2_skills_245048_20261010/batch_next/ball_lightning/replay_new
```

## MC 功能与原数据的边界

赌徒沿 `ArcClassAbilities.dodge(ServerPlayer,int,int)`，仍由服务端资格、冷却和既有位移逻辑接纳。仅 gambler 分支、起手在地面、forward>0 且 strafe==0 分配 action48 → `native_245048_gambler_a8d5`；动作包保留实例归属与现有追踪同步。临时第三人称和藏持物是 MC 表现策略，未被当作源 FP/TP 证据。

`NetworkHandler.PROTOCOL_VERSION` 本批由19升至20，新增 action48/49 和动作资源要求客户端与服务端一起更新。旧协议19的 LAN 回执继续保留历史来源，不能当作本批新包或新动作的多人验证。

赌徒 MC 行为保持：施法24 tick、tick12 检查8格内敌对且 LOS 可见目标后清近战冷却、职业技能冷却440 tick、原 `HunterActionRules.dodgeSpeed` 位移。runtime 长20 tick 与 MC 施法24 tick 分开记录；没有为动画更换推导原版奖励时点、能量增益或根位移。当前官方描述含近战属性与附近敌人增益，完整参数等价性未完成。

球形闪电仍使用 `ArcClassAbilities.request` 的充能近战 action26，已引用实际生产文件 `native_245048_ball_lightning_a926`；原 MC 第7 tick 生成球体、14 tick 施法、600 tick 近战冷却保持。`GuardianActionDefinitions` 对 A926 使用上身覆盖，`GuardianActionClient` 使用临时第三人称镜头；这些 MC 选择不改称原事件或源视角。

## 缺口、计数及打包

四元素三职业433条范围保持，部分实现37、缺失396不变：赌徒与球形闪电原本就有作者 MC 适配。本批新增源动作不等于新增完整技能或四元素完成。当前不增加 `game_verified/first_person_verified/third_person_verified/multiplayer_verified`，原版视角、阶段、完整混合、附加流、FP持械、事件功能时点仍有缺口。

地震打击 inventory `2708585277` 当前仍未取得可分配动作：具名 item `80DE1202` → slot2/key `54FFACD1` → wrapper `80C30FFA` → modifier `80C3D7E6` exact row0 typed `3861` / raw `29451408`，尚缺该配置到具体动作请求/动作键的源边；不能共享 wrapper 后拿雷霆一击 ABF6 代替。slot4/key `0DABCB37` → wrapper `80C37AB7` / 新实提 `80C37AB6` 的具体源也保留。小合同 `art/abilities/d2_skills_245048_20261010/batch_next/seismic_strike/run1/seismic_strike_source_contract.json`，SHA256 `6421cecbbe800ccb4cb95598af439bde3f1b9495237a6a408df5636ad2722062`。本批不转换或接入它。

独立合并工程已实际生成62段：模板原54段（含已批准 A9F9）+第一批3段+本批5段，模型和骨架保持。第一批的3转换/2实际施法和其构建收据保持历史，新增两批累计8转换/4实际施法；编译、文件生成和动作分配不增加实机计数。

最终 `compileJava processResources jar` 已实际 exit0，协议20。日志为 `art/abilities/d2_skills_245048_20261010/batch_next/final_build.log`，构建指纹与实际接入明细分别见同目录 `build_receipt.json`、`integration_record.json`；产物 `build/libs/destiny2mod-1.0.0.jar`。本批未运行游戏、动作或多人验收，未部署到用户客户端；实机仍0。此次打包不替代原版阶段、视角和事件的来源证明。
