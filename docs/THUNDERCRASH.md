# 电弧泰坦：雷霆冲击

## 使用

```text
/d2 skill super thundercrash
/d2 skill super fists_of_havoc
/d2 super ready
```

前两条在雷霆冲击和浩劫之拳之间切换，仅限泰坦本人，保留当前超能能量，动作期间禁止切换。第三条需管理员权限，用于充满能量测试。选项随玩家保存并继承死亡。

按 F 启动所选超能。雷霆冲击起跳后根据视角方向飞行，转向有惯性；后半段逐渐向下弯曲。撞击方块或敌人时产生电弧爆发，随后两次余波。未撞击而到达飞行时间或距离限制时结束，恢复普通下落，不凭空爆炸。飞行期间不能触发浩劫之拳的左键、右键及 C 攻击。

自动第三人称及结束恢复沿用超能相机逻辑；原本第三人称保持原视角。死亡、入水、打开容器、换职业、换维度、退出和服务器关闭时清理状态。临时无重力有恢复标记，异常退出后重新登录也会恢复原值。

## Minecraft 样板参数

| 项目 | 数值 |
|---|---|
| 共用充能 | 与浩劫之拳相同，切换不重置或充满 |
| 起跳 | 12 tick / 0.6秒 |
| 飞行 | 最多60 tick / 3秒，累计行程上限64格 |
| 飞行速度 | 每 tick 从0.65逐渐增至1.15格 |
| 撞击 | 半径6格，60伤害，检查队伍、PVP与遮挡 |
| 余波 | 撞击后第6、12 tick，半径5格、8伤害 |
| 收势 | 16 tick / 0.8秒 |
| 超能防护 | 沿用60%减伤和免摔落伤害 |

飞行检查扫过的人体体积，防止高速穿过薄方块及较小目标；接近未加载区块或世界边界时结束。不破坏地形。这些是 Minecraft 适配数值，并非当前命运2赛季的数值复刻。

机制参考：[Bungie 电弧3.0介绍](https://www.bungie.net/7/en/News/article/51678)。官方 Manifest 的雷霆冲击定义119041298描述其空中导弹式撞击；官方 HUD 图标原件和下载校验见 [图标记录](guardian-skill-icon-sources.json)。

## 本次动画同步

用户原件完整备份：`art/guardian_animations/backups/user-super-20260911-140006/`。

`guardian_fists_mc_rig.bbmodel` 与 `guardian_thunderclap_mc_rig.bbmodel` 保留用户文件原样并重新导出。普通 `seismic_strike` 从用户的 `fists_punch` 同步所有关节姿态、插值及位移，时间由12 tick拉伸为22 tick，保留普通肩撞时长和冷却；未命中仍返还至10秒。

新工程：`art/guardian_animations/guardian_thundercrash_mc_rig.bbmodel`，包含 `thundercrash_cast`、`thundercrash_flight`、`thundercrash_impact`。撞击收势参考用户修改后的 `fists_land`；新起跳和飞行独立制作。飞行衔接不淡回原版站姿，避免切段时闪回站立。

```powershell
python tools/guardian_blockbench.py import --thundercrash --project art/guardian_animations/guardian_thundercrash_mc_rig.bbmodel
```

新特效源：`art/effects/snowstorm/thundercrash_trail.particle.json` 与 `thundercrash_impact.particle.json`，使用此前 Pixel Composer 电弧图集，仍可用 Snowstorm 编辑。尾迹按飞行方向旋转，撞击为球形放电，保留世界深度测试。用 `python tools/build_snowstorm_effects.py` 同步特效。

`build_thundercrash_assets.py` 遇到已有工程只重新导出，不覆盖个人编辑。技能/星相选择页仍等待参考。

## 验证范围

构建、惯性转向和范围边界、超能攻击状态隔离、用户文件原样保留、普通肩撞姿态同步、三段编辑器/JAR一致性、粒子表达式及资源打包。未启动 Minecraft；实际动作、飞行手感、多人及光影效果由用户验收。
