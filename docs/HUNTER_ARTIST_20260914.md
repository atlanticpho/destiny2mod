# 猎人手动动画导入 · 2026-09-14

采用用户最后在 **2026-09-14 00:21:33** 保存的 `art/guardian_animations/guardian_hunter_reference_20260913.bbmodel`。这版手动动画取代之前基于截图猜测的翻滚姿态；不再使用第四十五轮骨架标注或生成脚本重建它。

## 已处理

- `gambler_dodge_forward/back/left` 原关键帧、曲线、时间和动画属性完整保留。
- `gambler_dodge_right` 使用 BB 左段的 X 平面镜像：左右手臂/腿/肘/膝交换，位移 X 反号、旋转 Y/Z 反号；胸腰等中轴骨也反射。插值类型与时间一致。
- `hunter_jump` 左腿 position 在 **0.00003 秒** 残留 `(0,0,0)`，夹在 Y=1 和约 0.938 的正常关键帧之间，造成开场突跳。该点改为同一时刻对侧髋部的 `(0,0.999665,0)`；其它跳跃关键帧保留。
- 四段 `marksman_dodge_*` 的整体水平朝向由约 180° 改为约 **89.485°–90°**。以当帧骨盆为中心，对头、躯干和四肢施加共同旋转；局部胸腰、肘、膝曲线保留。对旧欧拉角分支附近的插值细分，防止只改 Y 角导致身体连接点错开。
- 全部 18 段从当前 BB 源重新导入，未更改动作时长和服务器位移/奖励时机。

## BB 左右与游戏输入

BB 源仍使用用户的方向命名。当前源中 BB 左闪向模型 -X 一侧倒下；在游戏角色中这是自身右侧。导入仅交换两个侧向动画的**运行文件名**，骨骼名称和局部坐标不做额外反射。

| BB 编辑动画 | 游戏资源/自身输入 |
|---|---|
| `gambler_dodge_left` | `gambler_dodge_right`，D |
| `gambler_dodge_right` | `gambler_dodge_left`，A |
| `marksman_dodge_left` | `marksman_dodge_right`，D |
| `marksman_dodge_right` | `marksman_dodge_left`，A |
| `*_forward` / `*_back` | 同名，W / S |

运行资源保留 `source_animation` 以追踪侧向片段来源。映射仅针对这个猎人工程及 `--hunter-reference` 导入；泰坦/术士等其它工程不改变。游戏按当前人物朝向选择左右，以上 A/D 指角色自身方向，不是第三人称摄像机画面方向。

后续保存 BB 后，在项目根目录执行：

```powershell
python tools/guardian_blockbench.py import --hunter-reference
```

此命令会使用上表映射，忠实导入保存的左右动画。以后若又修改左段并需要更新镜像，需重新镜像右段；普通导入不会覆盖右段手工修改。`tools/import_hunter_artist_20260914.py` 是本轮专项处理脚本，不是日常导入入口；旧 `build_hunter_reference_20260913.py` / `revise_gambler_ground_roll.py` 不用于当前手调源。

## 文件与验证

- 编辑源：`art/guardian_animations/guardian_hunter_reference_20260913.bbmodel`。外部已更新，**在 Blockbench 重新打开磁盘上的这份文件**再编辑，避免仍打开的旧标签页覆盖镜像结果。
- 原始保存备份：`art/guardian_animations/backups/hunter-artist-20260914-002903/`，含未处理 BB 与改前的 18 份运行 JSON。
- 八方向预览：`art/guardian_animations/preview/hunter_20260914/hunter_dodges.mp4`。
- 侧闪手调/镜像预览：`art/guardian_animations/preview/hunter_20260914/gambler_side_arms.mp4`，含原速与四分之一速度。
- 同目录 PNG 为逐阶段分镜，颜色对应骨骼名称 `leftArm` 蓝、`rightArm` 橙。视频标签使用 BB 源中的方向名。预览为离线方块骨架，不是游戏录制。

`tools/tests/hunter_reference_assets.py` 通过：18 段 BB→运行资源一致、作者三段动作及其它未改片段完整保留、全部骨骼镜像矩阵误差 0、四段射手转向约 90°、相对身体变换最大采样误差约 0.001721、跳跃只改上述一个位置点。旧“必须转 180°”“两边必须同一只手上举”等测试已按本次要求替换，未用旧姿态断言约束用户手调动画。

真实 Java 动画采样器 `HunterRuntimeChecks` 的 38,115 项检查通过。未启动 Minecraft，未生成或部署新 JAR，游戏内视觉效果尚待验收。详细报告见 `build/hunter-reference-checks/artist-20260914/report.json` 与 `validation.json`。
