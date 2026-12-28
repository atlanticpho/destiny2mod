# 第二批：电弧泰坦手雷与充能近战

## 使用

泰坦默认获得脉冲手雷和地震打击；Z 投掷手雷，C 释放充能近战，V 仍为屏障。可在 Minecraft 控制设置中重新绑定。地震打击需持续奔跑1.5秒，HUD 显示就绪后按 C；停下会清除蓄势。

当前为 Minecraft 样板数值，不等同于命运2的实时平衡：

| 技能 | 冷却 | 行为 |
|---|---|---|
| 脉冲手雷 | 45秒 | 左手投掷动作第7 tick释放；抛物线飞行，碰到方块或屏障后在落点产生6次脉冲，每秒一次，半径3格，每次4伤害 |
| 地震打击 | 命中30秒，未命中4.5秒 | 奔跑蓄势30 tick，肩撞最多8 tick，每tick速度0.65格；主目标10伤害，周围2.5格目标4伤害，致盲3秒 |
| 屏障 | 30秒 | 保留上一批已验收的透明渲染 |

手雷采用服务端轨迹模拟和独立联网模型；碰撞使用逐tick扫射，最长飞行3秒后空爆。脉冲不破坏方块。地震打击采用玩家实际位移扫掠判定，不通过传送跨越方块。技能伤害检查方块、屏障遮挡，排除自身、队友和禁止PVP的玩家。致盲对玩家使用失明效果，对怪物额外清除并阻止重新获取攻击目标。

冷却分别持久化并继承死亡；离线不恢复。释放开始占用充能，取消不返还；未命中的地震打击结束后改为15%冷却。死亡、登出、切职业、换维度清理临时动作及已投掷手雷。打开菜单取消尚未完成的动作，但已释放手雷继续存在。投掷/肩撞期间拒绝射击、滑铲和屏障并发释放。

## 动作与素材

新动作位于 `src/main/resources/assets/destiny2mod/guardian_animations/pulse_throw.json` 和 `seismic_strike.json`，由现有 PlayerAnimator 通道播放。2026-09-11 按用户录像重新制作：手雷动作26 tick，收枪、左手前甩、跟随下落、恢复持枪；第一人称手臂沿用已穿戴护手的渲染。肩撞动作22 tick，先收手转体，再以右肩领头突进，结束推力后继续低姿收势和起身。第2 tick开始推力，推力仍限制为8 tick；命中不会提前切断收势。肩部及身后附带电弧粒子。肩撞期间自动切至第三人称，完整动作结束恢复原视角。

可编辑工程为 `art/guardian_animations/guardian_arc_mc_rig.bbmodel`，直接在 Blockbench 打开。使用与已验收屏障相同的局部关节坐标转换，含肘、膝与腰部辅助骨。修改后执行以下命令导入游戏资源，再构建：

```text
python tools/guardian_blockbench.py import --arc --project art/guardian_animations/guardian_arc_mc_rig.bbmodel
```

修改前动作和屏障参考工程已备份到 `art/guardian_animations/backups/20260911-arc-before-video/`；已验收屏障工程保持原版。第一人称投掷手臂的镜头位置单独定义在 `ArcFirstPersonRenderer.java`，不受第三人称工程的位置轨道控制。

### 录像修订：肩撞无法蓄势、预览姿势和手雷效果

- 蓄势改为 `SprintCharge` 保存相邻服务端 tick 的真实 X/Z 位置。原来的 `p.xo/p.zo` 在玩家 tick 中被重置，不能可靠测量网络玩家速度。奔跑位移达到0.015格/tick即可累计，允许两 tick 的移动包间隔；连续三 tick 停住、取消奔跑、滑铲、其他技能占用或传送会清除蓄势。仍需累计30 tick，Z/C键和冷却不变。
- 肩撞的上肢参考已验收屏障姿势，沿左右平面镜像到右肩，并将蓄势、前顶和收势重排到22 tick。突进时以髋部为支点将整个身体向前倾斜，最大52°；大腿向后、膝盖收起，右肩领在两膝之前。推力结束后双腿才回到落地承重姿势。整体变换烘焙到六个局部骨组，不移动游戏世界根节点。投掷的头部、肩部位置按胸部旋转烘焙，避免胸部动而肩部留在原点。预览工程与游戏 JSON 使用同一组轨道。此轮覆盖前的文件在 `backups/arc-revision-20260911-020034/`，整体前倾修改前另存于 `backups/arc-revision-20260911-020731/`。
- 手雷模型：`art/abilities/pulse_grenade.bbmodel`；运行时几何：`src/main/resources/assets/destiny2mod/models/effect/pulse_grenade.json`。12个旋转 cube 构成蓝白核心、导体与端部；出手前在左手显示，飞行中自转，落地转为发光核心。
- 爆炸/脉冲：`PulseAppearance.java` 定义周期、半径与淡出；`PulseGrenadeRenderer.java` 绘制落地爆闪、向外分叉的电弧、扩散波环与间歇细丝。每次伤害脉冲同步启动一次波环，视觉半径最大3格；独立缓冲在世界粒子阶段提交，并保留深度测试。模型主体细节是基于录像可见发光轮廓制作的 Minecraft 版本。
- `PulseGrenadeEntity` 只负责同步位置及起爆时间，伤害仍由服务端统一计算。死亡、换职业、换维度、登出和生命周期结束会清理模型实体。

滑铲提前松键修正：停止服务端逐帧向本人发送重复速度包，避免迟到的滑铲速度覆盖恢复奔跑后的速度；结束消息携带该次滑铲开始时间，旧消息不会取消新动作。客户端对重复结束消息只收尾一次，避免重新启动动画淡出。

官方图标来自 Bungie Manifest 的 Pulse Grenade（1713935764）和 Seismic Strike（2708585277），来源、版本及哈希见 `arc-ability-icon-sources.json`。本批不附带雷霆之触强化、离子轨迹或增幅分支。

行为参考：[Bungie 电弧3.0说明](https://www.bungie.net/7/en/News/Article/51678)、[肩撞未命中消耗15%能量的更新说明](https://www.bungie.net/7/en/News/article/season-deep-update-7-1-0)。

本轮附带滑铲持枪参数：X=0.6、Y=-0.75、Z=0、上扬20°、向左15°，保留原侧倾。

## 验证范围

执行构建、既有技能检查和 ArcAbilityChecks；检查新增动作JSON与图标打包。未启动游戏，实际动画、多人延迟及光影观感由用户验收。


## 2026-09-11 特效与判定修订

水中可投掷手雷；蓄势就绪短按C可肩撞；屏障成功生成后才进入冷却。七类技能特效切换至 Pixel Composer / Snowstorm 工程，详见 [GUARDIAN_EFFECTS.md](GUARDIAN_EFFECTS.md)。
