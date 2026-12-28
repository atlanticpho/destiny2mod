# 技能释放动作批次：雷霆一击与陷阱炸弹

2026-10-11，按用户最新指令，停止重复验证和内部消费者、时钟、FP 查询扩张，优先把已有具名条件源动作批量接到 Minecraft。神射手闪身 A9F9 的已批准动作及既有实机证据保留，本批没有修改或重验它。本记录取代旧样例文档中“继续扩展前必须等完整原版样例验收”的工作顺序；四元素三职业范围保持不变。

本批 **2 项技能、3 段已提取并转换、2 段分配实际 MC 动作、0 项本批实机验证**。原版阶段、视角及完整姿态组成仍未确认。`runtime_available=true` 只表示能施放当前部分 MC 适配，不能解释为完整技能还原。

## 当前交付状态

| 职业 × 元素 × 技能 | 原 clip / 条件动作键 | 源 primary 覆盖 | 转换产物 | 实际 MC 入口 | 本批实机 |
|---|---|---|---|---|---|
| 泰坦 × 电弧 × 雷霆一击 Thunderclap，inventory `2708585279` | `80A8ABF6` / `607690F8`，graph work6 | 72/72 controls；47 个采样点 | `native_245048_thunderclap_abf6`，23 轨 | action15 的 MC 释放阶段；蓄力 action14 保留既有动作 | 未验证 |
| 猎人 × 虚空 × 陷阱炸弹 Snare Bomb，inventory `1139822081` | `80A8A80A` / `A561CF51` | 12/72 controls（7..18）；55 个采样点 | `native_245048_snare_a80a`，5 轨 | 已转换并随包，只有加载候选；未分配 action 或伪造原版变体选择 | 未验证 |
| 同上；MC UI 亦使用“诱捕炸弹” | `80A8A8D8` / `FC3FDB00` | 42/72 controls（7..48）；57 个采样点 | `native_245048_snare_a8d8`，5 轨 | 虚空猎人 C 键 → 服务端请求 → action49；临时第三人称镜头 | 未验证 |

这里的“条件源绑定”包含具名物品、动作配置、实际 lookup 和 clip 的可复查连接；不表示原游戏当次已经选中该条件，也不把 MC 入口分配当作原版阶段或视角的证据。A80A 与 A8D8 是两份源产物，当前只有 A8D8 接上施法入口。

## 原始来源与转换范围

资源版本为 `245048.26.10.05.2202.v500_live.main`，当前 EXE SHA256 为 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`。覆盖清单的官方 Manifest `244213.26.06.29.2000-1-bnet.65864` 是另一版本标识。源包、raw、配置与解码输入指纹保留在各源 pipeline 及本批 `source_evidence_index.json`，不以 Manifest 号替代 PKG 版本。

- 雷霆一击：item `80DE1204` → selector79 / wrapper `80C30FFA` → graph `80C39361` 的 work6 → 当前 `334B` 消费者 → `CCE410` → `B3420/B3250` / 玩家 lookup → key `607690F8` → Hash64 `6CFB160D36E10000` → `80A8ABF6`。源合同为 `art/abilities/d2_skills_245048_20261010/source_authoring/thunderclap_work6_conditional_primary_20261011/action_reference/thunderclap_action_clip_contract.json`，SHA256 `81db3c6698d3e3856eadd11d39dc21ba0d132d9a4b4368f06d39abefce127351`。
- 陷阱炸弹：item `80DE108E` → selector87 / wrapper `80C30FA1`。main `80C33B64` 的默认 `365C` key `A561CF51` 条件连接 A80A（Hash64 `081862AA20E90000`）；modifier `80C30F9F` 的 `367D` key `FC3FDB00` 条件连接 A8D8（Hash64 `88141D3A4A4E0000`）。源发布合同为 `build/current-snare-action-publisher-20261011/root_replay/snare_action_publisher_contract.json`，SHA256 `907db4ba0affe6e4f7cc5b5a86cb44ad6381ad572391e5563dee7d0ee53f6edf`。

两项均使用已记录的配置 rig `80C3AC72` 与源 skeleton `80C3ABDE`，按 ordered control → descriptor `+2C` → source node 的映射转换，不能把 control 序号直接当骨骼序号。实际源 rig/profile 选择与源 FP/TP 归属仍未确认。目标是当前 MC 第三人称身体 reader，`source_view=null`、`source_phase=null`、`target_view=tp`；没有新增第一人称转换。

ABF6 导出 23 条身体轨道。两段 Snare 均只导出 `torso.joint_rotation`、`torso.bend`、`head.rotation`、`leftArm.rotation`、`rightArm.rotation` 五轨；不导出 pelvis/腿/位置/肘 joint 或 bend/手指。用于求方向的保留 C8 pelvis、forearm 是条件参考输入，不算额外动画覆盖，也没有用绑定姿态或零轨补成完整全身动作。目标没有独立源脊柱、肩胛、腕、手指槽，相关细节不称完整还原。

目标模型内容、静态绑定姿态和既有 root 保留原样。新独立 Blockbench 工程保留 53 段旧动画与已批准 A9F9 共 54 段，追加本批 3 段，共 57 段。单位、basis、目标身体比例和时间映射是 MC 编辑/播放适配；没有新增整模 180° 修补或镜像处理。

## 产物与可重复命令

转换器：`tools/destiny_skill_assets/latest/retarget_current_skill_batch.py`，SHA256 `c9859b5f4ed516c7a1dbd81a7d9fd2a9a32d04d7def1130d3dd7270f2a40cf04`。冻结产物目录为 `art/abilities/d2_skills_245048_20261010/batch_casts_20261011/run2/`。

| 文件 | SHA256 / 用途 |
|---|---|
| `output_index.json` | `142aa803001a757d700c71f55408e5d4dbd030a565ef23430d13eb362ad41292`；三段转换、输入及输出指纹 |
| `conditional_skill_batch.bbmodel` | `57fe81619b08b41118eb1707a09c035d9cd67e9fc1dad431a3f648d1f6fbb8bb`；独立可编辑工程 |
| `runtime/native_245048_thunderclap_abf6.json` | `c40dffbb970f8a91ba20619ed6da154494f32c7157f271b5ac9fe136544f94ae` |
| `runtime/native_245048_snare_a80a.json` | `eb48d1e10b84f196a1c816fff9ce670f19eb650074f6122b209c4340d6f8910d` |
| `runtime/native_245048_snare_a8d8.json` | `628cf1931e3eeee3709881094ed457ac3cbe4b60dffa939b2e315f6b3ab0b118` |
| `coverage_index.json`、`mapping.json`、`losses_and_limits.json` | 保存逐轨覆盖、缺席控制及目标损失 |
| `source_root_and_time_sidecar.json` | 保存原源帧坐标与 root 数据；不是服务端位移曲线或 gameplay 时钟 |
| `conversion_recipe.json`、`source_evidence_index.json` | 可重跑配置与来源指纹 |

三个 runtime 文件已复制到 `src/main/resources/assets/destiny2mod/guardian_animations/`。转换工具自己的 `MOD_integrated=0` 表示它只生成产物；本记录另外记录主线程完成的生产接入，不回写或改造冻结转换报告。

从项目根目录对全新输出目录重跑，拒绝覆盖既有目录。本批文档任务没有再次执行此命令：

```powershell
& 'C:\Users\Administrator\AppData\Local\Programs\Python\Python312\python.exe' -X utf8 -B tools/destiny_skill_assets/latest/retarget_current_skill_batch.py --recipe art/abilities/d2_skills_245048_20261010/batch_casts_20261011/run2/conversion_recipe.json --out art/abilities/d2_skills_245048_20261010/batch_casts_20261011/replay_new
```

首轮旧 Blockbench 安装包指纹 guard 的拒绝记录仍保留于批次根目录。run2 使用已批准 A9F9 所固定的序列化证据；本批没有执行 Blockbench 应用或 MC，因此不能把生成工程称为已在 BB/游戏验收。

## MC 接入及暂定参数

`GuardianActionDefinitions` 已将 action15 指向 ABF6、action49 指向 A8D8，并将 action49 限定为上身覆盖。`GuardianActionClient` 对 action49 使用临时第三人称镜头及已有动作同步。A80A 只存在于可加载资源中，未分配生产动作。

雷霆一击仍从现有电弧泰坦技能选择及 `ArcAbilities.releaseThunder` 进入；action14 蓄力动作沿用现有作者动画。释放动作更换不改已有伤害适配：最大蓄力 40 tick、释放阶段 14 tick、命中 tick2。**把 work6/ABF6 放到 MC 释放阶段是适配决定，原版 work6 阶段并未命名。** 源 ABF6 的 frame0 声音 Play 配置不作为伤害或释放事件。

虚空猎人的唯一充能近战经 `AbilityClient` C 键 → `GuardianAbilities.request` → `VoidHunterAbilities.request(ServerPlayer,int)`；仅接受该分支 slots2/4。K 页和 HUD 暴露这一项部分实现，其他非电弧主动槽位未据此宣称可用。服务端负责资格、冷却、投射物、碰撞、伤害及状态，客户端接同步动作。

| Snare MC 适配项 | 当前值 / 范围 |
|---|---|
| 施法 / 投射时点 / 冷却 | 20 tick / tick6 / 600 tick |
| 投射物 / 地面陷阱存续 | 60 tick / 120 tick |
| 投掷速度 / 触发半径 | 0.85 / 3 格（速度按 MC 当前实现） |
| 伤害 | 基础4，沿用 MELEE 护甲倍率 |
| 减速 / 削弱 | 移速减15%；承伤倍率1.15；各100 tick |
| 命中与触发 | 服务端碰撞、敌对目标及 LOS；范围单次消耗 |
| 临时表现 | vanilla snowball、smoke 和投掷声音；不是原版 D2 特效 |
| 清理 | cancel、死亡、维度/元素切换、logout 清本人施法/投射物/陷阱/debuff，保留已消耗冷却；这是当前代码路径，未经本批实机验收 |
| 尚未实现的官方效果 | 持续烟云伤害、盟友隐身、原版特效；原版全部元素联动未完成 |

上述值全部是暂定 MC 调度/平衡适配，未拿来补写源 gameplay 参数或事件语义。Snare 原 marker1 位于 A80A 的 frame5、A8D8 的 frame8，存在源事件及 pending 调度证据；它们没有被等同于 MC tick6 投射，也未确认为完整技能伤害/释放功能。

转换源时间坐标分别为 ABF6 `0..23`、A80A `0..27`、A8D8 `0..28`，半帧采样。编辑/运行时关键帧用 `mc_tick = source_frame * 20 / 30`：最后键分别为 `15.333333333333334`、`18`、`18.666666666666668` tick，runtime 长度取整分别为16、18、19。MC 实际 action 时长14/20 tick 是另一项适配，不代表这些数值是已经绑定的原版技能物理秒或释放时钟。

## 当前缺口与覆盖口径

本批已提取、已转换和已接入与已实机验证分开记录：源视角、源阶段、实际 runtime profile/分支选中、完整姿态叠加、FP 手部/持械、原版根运动和 gameplay 事件功能时点仍有缺口；没有用 MC 时长、预览或编译替代它们。两技能 `game_verified/first_person_verified/third_person_verified/multiplayer_verified` 均保持 false，本任务不运行验证或游戏。

覆盖表仍为四元素 × 三职业的433条职业内选项。Snare 从“缺失”变为“部分 MC 适配”，因此当前部分实现37、缺失396；Thunderclap仍为部分实现。仅增加2项本批具名条件源覆盖与3段转换，不能称四元素技能体系完成。旧神射手闪身证据继续独立保存，不改变其用户审批或既有验收记录。

## 编译与打包记录

最终 `compileJava processResources jar` 已成功，日志见 `art/abilities/d2_skills_245048_20261010/batch_casts_20261011/final_build.log`，构建指纹见同目录 `build_receipt.json`，接入状态见 `integration_record.json`。产物为 `build/libs/destiny2mod-1.0.0.jar`。本机既有 JDK Unix-domain pipe 问题通过当前构建进程的 `JAVA_TOOL_OPTIONS` 避开，未修改全局环境。

本批没有运行游戏、动作验收或多人测试，也没有替换当前运行客户端的 MOD；编译打包不增加任何实机或完整还原计数。
