# Arc 术士（唤雷）技能参考

录像：`C:\Users\Administrator\Videos\Captures\Destiny 2 2026-09-12 22-48-03.mp4`（2:52.85 / 2560×1440 / 28.35 fps / 363 MB，原视频不复制进资源包）

采样图目录：`art/motion_reference/`；抽帧脚本模板：`tool/_r.ps1`（技能自带 ffmpeg：`~\.codebuddy\tools\ffmpeg\ffmpeg.exe`）。

> 录制约 28.35 fps：逐帧图为 **0.035 秒/格**，4 fps 采样图为 **0.25 秒/格**。时间轴为录像近似，不能反推原游戏精确骨骼角度。

**通用动作要点**：所有技能动作都要做**身体弯曲 + 腿部 + 手臂**三部分（不能只做手臂）。

## 素材索引

| 文件 | 覆盖区间 | 采样 |
|---|---|---|
| `arc_tile_A_000-096.jpg` / `B_096-174` / `C_124-148` / `D_154-166` | 全片 0–172 秒 | 整片缩略拼图 |
| `arc_warlock_00-00-02.jpg` … `00-02-40.jpg`（9 张） | 每 20 秒一张 | 1280 宽 |
| `arc_storm.jpg` | 0:25–0:30 风暴手雷 | 4 fps（0.25 秒/格） |
| `arc_rift.jpg` / `rift_frames.jpg` | 0:36–0:38 治愈裂痕 | 14 fps / 28.35 fps 人物裁切（7×7） |
| `arc_chain.jpg` / `arc_chain_zoom.jpg` | 1:09–1:10 连锁闪电 | 逐帧 / 手部放大 |
| `arc_chaos.jpg` | 2:29–2:45 混沌之触 | 概览 |
| `chaos_1_start.jpg` … `chaos_4_end.jpg` | 混沌之触 起手 / 蓄力 / 发射 / 收势 | 各 8–12 帧 |

## 1. 风暴手雷 0:25–0:30（`arc_storm.jpg`）

| 相对 0:25 | 画面 |
|---|---|
| 0.00–1.00s | 第一人称持枪待机，枪身占画面中下 |
| 约 1.00s | 投掷：手臂前伸、枪下压让位，画面中央偏上出现蓝色能量 |
| 1.25–1.75s | 投掷物飞行、枪回位；远处地面出现亮点 |
| 约 2.00–2.25s | 落地**先一次爆炸**（白光亮起） |
| 2.50s 之后 | 生成蓝色雷电风暴区：**同时**落下 **9–10 道**落雷（不是依次落、也不是分枝电弧铺地），区域被雷击逐块点亮，维持约 2–3 秒 |

> 用户 2026-09-13 更正并定稿：落地后**延迟 500ms（10 tick）先落一道粗闪电**，随后半径 **5 格**内
> **同时**落下 **9–10 道**；**落雷只发生一次**，地面电芒持续到 3 秒结束。
> 实现在 `ArcAbilities.stormBigBolt`／`stormWave`（`STORM_BIG_TICK=10`、`STORM_WAVE_TICK=12`、`STORM_TICKS=60`）。

## 2. 治愈裂痕 0:36–0:38（`arc_rift.jpg` / `rift_frames.jpg`）

> 时间轴按用户逐帧核对后的描述整理。

| 相对 0:36.4 | 画面 |
|---|---|
| 0.00–0.20s | 第三人称站立，身前光域未显形，双臂在胸前（此时仍是持枪姿态） |
| 0.25–0.50s | 腰部微微弯曲，侧身抬手（**左手向右抬过头部**，右手放下为自然姿态），蓝色光点在身前汇聚；腿部弯曲、**开始漂浮** |
| 0.50–0.95s | 全身泛蓝光、光点增强，身前逐渐亮起；**姿态维持不变** |
| 0.98–1.20s | 画面中央一次强烈白闪，角色被白光包裹；**左手从右上挥向左下** |
| 1.23–1.60s | 白／青白光柱自中心升起，地面光域由中心向外展开并稳定持续；**悬浮结束、双腿伸直**，双手从自然垂回胸前恢复持枪姿势 |

- 要点：第三人称**抬手施法** + **白色光柱** + **地面光域**；施法期间角色**悬浮**（屈膝离地 → 双腿伸直落地），左手有**右上 → 左下**的挥动幅度；光域展开后停留原地，不随角色移动。
- **不做全屏白闪**：录像中 0.98–1.20s 的白闪是**特效过亮造成的过曝**，不是技能设计元素，不实现。
- **地面光域用专门贴图**：新增 `textures/particle/rift_field`（见 [GUARDIAN_EFFECTS.md](GUARDIAN_EFFECTS.md)），不再复用 `energy_ring`。

### 已按此动作重做 `rift_cast`（2026-09-13 二十二轮）

`rift_cast` 仍是 **24 tick（1.2 秒）**，保持原服务端时序，把参考的 1.6 秒动作压缩进 24 tick：

| tick | 动作 |
|---|---|
| 0–4 | 站立，手臂交给枪层（clip 手臂为 0，混合即持枪姿态） |
| 4–8 | 腰前倾 10°、身体侧转 32°、**左手上举越过头部偏右**、右手放下放松、屈膝并**开始上浮**（全骨骼模型位移抬升 5 px ≈ 0.31 格） |
| 8–15 | **保持该姿势不变**（蓄力发光） |
| 15–19 | **左手由右上挥向左下**，浮空高度回落到 2 px |
| 19–24 | 落地、双腿伸直、双手回到胸前恢复持枪 |

- 实现：`tools/revise_rift_cast.py` —— 只替换 bbmodel 里的 `rift_cast`，其余 12 段原样保留；改前工程备份在
  `art/guardian_animations/backups/rift-cast-*`。导出用 `python tools/guardian_blockbench.py import` 的同一套
  `import_project`，因此编辑器与运行时 JAR 仍然一致（`tools/tests/arc_class_assets.py` 通过）。
- **必须同时把 `rift_cast` 加入 `GuardianLocomotionAnimation` 的 `castArms`**：否则持枪时手臂旋转会被跳过，
  动作只剩躯干（这也是之前"动作不对"的直接原因之一）。
- 「悬浮」是**模型位移**（`*.position` 轨道），不改变玩家实际位置，也不影响 `onGround`，
  因此服务端「前 16 tick 离地则取消前摇」的规则不变。
- 动作三要素：**腰部弯曲 + 腿部（屈膝 → 漂浮 → 伸直）+ 手臂（左手抬起挥动／右手自然下落）**，不能只做手臂。

## 3. 连锁闪电 1:09–1:10（`arc_chain.jpg` 逐帧 / `arc_chain_zoom.jpg` 手部放大）

时间轴（相对 69.00s）：

1. 0.00–0.25s：枪下压退场，右手抬起进入画面中央偏左，掌心朝前
2. 0.25–0.42s：全屏白蓝色冲击闪光
3. 0.42–0.62s：闪光退去，双手在画面中下部出现，蓝色电弧在两手间跳动汇聚
4. 0.62–0.90s：双手前方生成白色能量球，分枝电弧向外扩散
5. 0.90s 后：球体持续膨胀并保持电弧，随后切镜

- 实现要点：第一人称需**枪下压让位**；电弧用**分枝曲线**（非直线）。

### 已按此动作实现（2026-09-13 三十轮）

- 动作 **40 `chain_lightning`（16 tick）**：收枪沉腰 → 右臂前抬掌心朝前 → 双手身前汇聚 → 前推 → 收回持枪；
  第一人称由 `ArcFirstPersonRenderer` 的 `CHAIN` 帧表绘制 —— **两只手一起往前推**（右手 `renderRightHand`、
  左手 `renderLeftHand` 取镜像，与第三人称一致），枪身按 `castLower` 下压让位。
- 判定（`ArcClassAbilities.chainLightning`）：准星前方 **4.5 格**内最近可见目标 12 伤害（`CHAIN_DAMAGE`）；
  **击杀进入增幅**（8 秒）→ 再从主目标向 6 格内最多 **3（增幅 4）**个目标连锁 6 点（`CHAIN_JUMP_DAMAGE`），
  逐跳做可见性检查；电弧特效沿"起点 → 中点 → 目标"撒点。
- **不做全屏白闪**：录像 0.25–0.42s 的全屏白与裂痕那次同理是**过曝**；命中处改为局部白蓝冲击（`chain_flash`）。
- 震颤＝本模组的"连锁"本身（Bungie 的 Jolt 定义也是"受击后向周围放电"），没有单独的异常状态。
- 冷却沿用本模组的充能近战 600 tick（录像里的"基础冷却 2:12"是 D2 面板值，本模组不追求逐值一致）。

## 4. 混沌之触（Chaos Reach）2:29–2:45（第三人称）

> 名称更正（2026-09-13，按官方 Manifest zh-chs）：录像里这个**远程光束**超能的官方中文名是
> **混沌之触**（Chaos Reach）；**雷霆万钧**（Stormtrance）是另一个术士电弧超能——
> 也就是本项目**已经实现**的那套「手中放电弧 + 连锁」。两者同在超能槽，勿混。

### 实现规格（2026-09-13 用户确认，尚未实现）

- **悬浮是实际位移**：释放时人物先**真正飞到半空约 6 格**（碰撞箱一起上去，不是只播动画）。
- 上升动作**先参考 `storm_jump`**（含 hold 语义，到顶点停在末帧）；引导姿态**先参考 `storm_attack_hold`**。
- **固定约 6 秒引导**；引导中**再按超能键可提前取消，并退还剩余超能能量**。
- **视角按命运2原版**：超能一律**强制第三人称**（与裂痕同一套 `castCamera` 写法）。
- **光束几何单独做特效**，**蓝白能量球也单独做特效**（两个独立粒子工程，不复用别人）。
- 落地/收势：引导结束后落下，落地时脚下蓝白冲击环 + 雷电消散（见本表 §4 的收势一行）。

| 段落 | 素材 | 可见动作 |
|---|---|---|
| 起手 | `chaos_1_start.jpg` | 持枪 → 全身蓝雷包裹 → 一次青白全屏闪 → 抬升悬浮 |
| 蓄力 | `chaos_2_charge.jpg` | 悬停空中，抬臂在身前聚出蓝白能量球，电弧缠绕手臂 |
| 发射 | `chaos_3_fire.jpg` | 双臂前伸，向前射出蓝白光束（光束出现在该段中后部），身体随光束方向微转 |
| 收势 | `chaos_4_end.jpg` | 光束结束 → 悬浮放电 → 落地时脚下蓝白冲击环 → 雷电消散 |

## 5. 与现有实现对照（2026-09-12 代码核对）

| 参考技能 | 现有实现 | 差异 / 待办 |
|---|---|---|
| 滑翔 | **爆发滑翔**（Burst Glide）：动作 38 `storm_jump` 起跳 + 39 `storm_jump_land` 落地，`GLIDE_TICKS=90`；`BURST_TICKS=16` 视线驱动爆发（起爆＝当前速度 ×1.7，夹 `[0.45,1.2]`），随后 `GLIDE_*` 缓降 | 录像未单独抽帧；方向已在 2026-09-13 改为**视线驱动**（抬头爬升／平视平飞，下落不加速下滑） |
| 治愈／强能裂痕 | 动作 24 `rift_cast`，**已强制第三人称镜头**（`GuardianActionClient.castCamera`），24 tick；tick 16 在原坐标生成裂痕，`riftTicks=240`，每 10 tick 刷 `healing_rift`／`empowering_rift`（地面光域已改用专门贴图 `textures/particle/rift_field`），每次治疗 1.5 或给 15 tick 强能；**动作已按 §2 重做**（侧身抬手 → 悬浮持姿 → 左手右上至左下挥动 → 落地回持枪），并加入 `castArms` 使持枪时也播放手臂 | 仍缺**白色光柱**几何；参考为 1.6 秒、本实现压缩到 1.2 秒；裂痕在 tick 16 生成（参考约在挥动手之后） |
| 球形闪电 | 动作 26 `ball_lightning`（术士**充能近战**）：tick 7 投出 `s.ball`，命中／超时 `blast(2.5, 12)` + `arc_detonation` | 保留；与连锁闪电在技能页近战槽**并存**（`choice(p,"melee")` 0／1） |
| 连锁闪电 | 动作 **40 `chain_lightning`**（16 tick，tick 9 结算）：4.5 格内最近可见目标 12 伤害，击杀进入增幅（8 秒），再向 6 格内最多 3（增幅 4）个目标连锁 6 点 | **已实现**；震颤＝连锁本身（无独立异常状态） |
| 雷霆万钧（超能，Stormtrance）| 动作 31／32／33（`storm_cast`／`storm_idle`／`storm_attack`，另有 36／37 按住与收招），`storm_chain` 连锁 12／6 伤害，持续 360 tick（18 秒）| 已实现，且名称与官方一致；与录像那套**混沌之触**是两个超能，不是同一个 |
| 风暴手雷 | 手雷第 4 项（`ArcLoadout.Grenade.STORM`，视觉样式 7）：落地生成 3 秒雷暴区，每 10 tick 区内随机落雷（8 伤害 / 1.6 格），`storm_field` + `storm_bolt` 特效 | **已实现**，与录像一致（落雷而非铺地分枝电弧）|
| 连锁闪电 | 无独立近战（超能内 33 号连锁不算） | 需新增：电弧近战 + 增幅下多放一串；官方图标已就位（`chain_lightning.png`） |
| 混沌之触（Chaos Reach）| 无 | 需新增：四段动作 + 悬浮 + 光束；官方图标已就位（`chaos_reach.png`） |

## 6. 实现清单（待排期）

1. ~~风暴手雷：投掷物 + 落地生成持续雷暴区（区内落雷 + 周期放电音／伤）~~ **已完成（三十轮）**
2. 治愈裂痕：动作已按 §2 重做（侧身抬手 + 悬浮屈膝 → 双腿伸直 + 左手右上 → 左下挥动）；**还缺白色光柱几何**；地面光域用专门贴图 `textures/particle/rift_field`，冷却与持续时间待定；**不做全屏白闪**
3. ~~连锁闪电：第一人称近战动作（枪让位 + 抬手）+ 全屏冲击闪 + 双手电弧 + 前方能量球~~ **已完成（三十轮）**：
   动作 40（16 tick）+ 第一人称 `CHAIN` 帧表 + `chain_flash`／`ball_lightning`／`storm_chain` 特效；**全屏闪按过曝处理，改为局部冲击**
4. 混沌之触（超能 / Chaos Reach）：第三人称四段动作（起手／蓄力／发射／收势）+ 悬浮 + 光束 + 电弧环绕
5. 技能界面文案参考：连锁闪电「震颤目标并向附近目标连锁，增幅下多放一串」，绑定 **按下**，基础冷却 **2:12** + 手掌抬起占画面中下部；冲击闪光单独一层；电弧用分枝曲线（非直线）
   - 三十轮已落地：技能页近战槽可选「球形闪电／连锁闪电」，文案按官方描述写入；绑定仍是**按下**
     （`MeleeInput.TAP`→`AbilityRequestPacket(4)`）；冲击闪光只做**局部**一层；电弧沿路径撒点近似分枝。
     冷却未照抄 2:12（本模组充能近战统一 600 tick＝30 秒）。

## 7. 技能界面观测（0:00–0:20）

- 分支职业「唤雷」；技能行与星相；属性 **力量 68 / 恢复 35 / 纪律 22**
- 选中「连锁闪电」（电弧近战）：描述「可震颤目标并向附近目标施放连锁闪电；增幅状态下多放出一串」；绑定 **按下**；**基础冷却 2:12**
- 界面同时给出**增幅**与**震颤**说明文案
- 约 1:00 第一人称持枪战斗（HAKKE 自动步枪、术士蓝色手套），HUD 显示**增幅计时 0:14**
- 约 2:00 第一人称战斗 + 敌方爆炸特效；提示「生成了 1 个能量球」（对应本模组 Orb of Power）；增益「肾上腺成瘾 x3」

## 8. 官方名称对照（Bungie Manifest `zh-chs`，2026-09-13 核对）

来源：`https://www.bungie.net/Platform/Destiny2/Manifest/` →
`mobileWorldContentPaths['zh-chs']`（SQLite 世界内容）中的 `DestinyInventoryItemDefinition.displayProperties.name`；
图标同一张表的 `displayProperties.icon`，从 `https://www.bungie.net` + 该路径下载（无需 API Key 的静态 CDN）。
括号内为 `plugCategoryIdentifier`，用于区分同一技能在不同分支下的不同图标。

| 槽位 | 官方中文名 | 英文 | 定义 |
|---|---|---|---|
| 分支职业 | 强袭 / 神行 / 唤雷 | Striker / Arcstrider / Stormcaller | — |
| 超能 | 浩劫之拳 / 雷霆冲击 | Fists of Havoc / Thundercrash | 119041299 / 119041298（`titan.arc.supers`）|
| 超能 | 电弧法杖 | Arc Staff | 3769507633（`hunter.arc.supers`）|
| 超能 | **雷霆万钧**（已实现） / **混沌之触**（未实现） | Stormtrance / Chaos Reach | 1081893460 / 1081893461（`warlock.arc.supers`）|
| 职业技能 | 治愈裂痕 / 强能裂痕 | Healing Rift / Empowering Rift | 25156515 / 25156514（`warlock.arc.class_abilities`）|
| 职业技能 | 巍峨屏障 / 集结屏障 / 推进器 | Towering / Rally Barricade / Thruster | 489583096 / 489583097 / 489583098 |
| 职业技能 | 射手闪身 / 赌徒闪身 | Marksman's / Gambler's Dodge | 426473316 / 426473317 |
| 移动 | **爆发滑翔**（已实现） / 均衡滑翔 / 专注滑翔 | Burst / Balanced / Strafe Glide | 4154539168 / 4154539171 / 4154539169（`warlock.arc.movement`）|
| 移动 | 二段跳 / 二段控制 / 三段跳 / 瞬移 | High / Strafe / Triple Jump, Blink | 95544330 / 95544331 / 95544328 / 95544329 |
| 移动 | 弹射跃升 / 高跳跃升 / 专注跃升 | Catapult / High / Strafe Lift | 1698387812 / 1698387814 / 1698387815 |
| 近战 | 地震打击 / 雷霆一击 / 弹道猛击 | Seismic Strike / Thunderclap / Ballistic Slam | 2708585277 / 2708585279 / 2708585276 |
| 近战 | 组合打击 / 迷失一击 | Combination Blow / Disorienting Blow | 2716335211 / 2716335210 |
| 近战 | **球形闪电**（已实现） / 连锁闪电（未实现） | Ball Lightning / Chain Lightning | 1232050830 / 1232050831（`warlock.arc.melee`）|
| 手雷 | 脉冲 / 闪光 / 闪电 / 风暴 / 电光 / 弹跳 | Pulse / Flashbang / Lightning / Storm / Arcbolt / Skip Grenade | 1713935764 / 2909720723 / 2994412667 / 2481624867 / 1582574009 / 146194908（`shared.arc.grenades`）|

> 生成脚本：`tools/find_arc_icons.py` → `tools/fetch_arc_class_icons.py`；
> 来源记录：`docs/arc-class-icon-sources.json`（含 `plugCategory`、`sourceSha256`、`resourceSha256`）。
> 官方中文名查询：Manifest 的 `zh-chs` 世界内容是 SQLite（`build/world_sql_zh.content`，约 38 MB，zip 包），
> 解出后按 `DestinyInventoryItemDefinition.id = <hash>`（**大于 2^31 的哈希要用有符号值**：`hash - 2^32`）取 `json` 列的
> `displayProperties.name`。解包一行命令：
> `python -c "import zipfile,pathlib;z=zipfile.ZipFile('build/world_sql_zh.content');pathlib.Path('build/world_sql_zh.sqlite3').write_bytes(z.read(z.namelist()[0]))"`
