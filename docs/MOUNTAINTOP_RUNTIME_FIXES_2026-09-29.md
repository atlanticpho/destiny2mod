# 山巅运行修正与 LabPBR

本轮已接通第 1 项奔跑运动循环；此前修正的第 2–7 项保留。未编写替代运动曲线。

## 已修正

- 发光片：原始 `80A6832B` 黑底光斑恢复到发光图 RGB。旧版本 RGB 全白、仅 alpha 保存光斑；ONE+ONE 发光混合不使用 alpha 衰减 RGB，因此产生白色方片。
- 待机：固定采用原始普通持枪呼吸循环 `80A8A10B`。此前随机选到小概率整理手部片段 `80A8A0F5` 后无限循环，左手持续调整。源片段保留用于查看。
- 跳跃：`80A8A116` 的初始控制位于零点附近，不是装备后的完整持枪姿态。以原始换弹持枪姿态重新定义基准，保留全部原始控制增量。
- 瞄准：`80A8A0EB` 以其自己的起始持枪姿态为源基准。MC `iron_view` 负责瞄准位置，避免叠加另一遍原版绝对举枪位置。山巅不再额外应用枪包的程序化跳跃/射击偏移和约束补偿。
- 射击：原始 `80A8A133` 入口不再以 120 ms 过渡吃掉后坐峰值。服务器在 19 tick 后才启动单发自动换弹（源导出播放长度 28/30 秒）；换弹计时和远端音效同步后移，切枪或死亡取消待执行换弹。
- UI：重新生成中文字体子集，同时解析 JSON 转义字符串，补齐“山”等字形，避免同一标题内回落到 Minecraft 小字体。按钮文字保持固定字号，图标按钮预留 26 单位左边距；模组页统一字体。

## LabPBR

生成工具：`tools/weapon_pipeline/export_labpbr.py`，已接入 `batch.py`。

贴图输出与安装位置：

- `E:/A1/weapons/mountaintop/converted/textures/gun/uv/mountaintop_n.png`
- `E:/A1/weapons/mountaintop/converted/textures/gun/uv/mountaintop_s.png`
- `src/main/resources/assets/destiny2_gunpack/textures/gun/uv/` 下的同名文件。

两图均为 4096×8192，与模型 atlas UV 一致。遵循 [LabPBR 1.3](https://shaderlabs.org/wiki/LabPBR_Material_Standard)：

- `_n` RG：原始 DirectX XY 法线；B=255（AO 已烘焙进颜色，不重复压暗）；A=255（没有高度源，不伪造凹凸深度）。
- `_s` R：1 − 原材质烘焙的感知粗糙度；G：金属掩码阈值 0.5 → 通用金属码 255，否则 F0≈0.04 → 10；不把连续金属度误写为各个金属材质编号。
- `_s` B=0（无孔隙/透光来源）；A 使用线性发光强度 1–254，非发光区域使用合法保留值 255。之前使用 0 同样符合编码规范，但普通 RGBA 图片预览会把粗糙度/金属通道隐藏。已修正预览不可见的问题，R/G 与源烘焙通道逐像素核对。
- 模型有效区域含 219 个光滑度级别、2,050,732 个金属像素、2,169,615 个非金属像素；另输出 `converted/textures/mountaintop_s_channels_preview.png` 供查看通道。
- 保留 `_r`、`_m` 原始标量图。材质烘焙沿用已有社区 PlayerGear 重建结果，原始场景反射、目标高亮及 HDR bloom 不等同于 Minecraft 光影实现。
- 山巅加入现有 Iris 半透明手部通道分类；实际 PBR 取决于光影包启用 LabPBR 材质支持。

## 验证

- NeoForge 客户端两次实际运行，第二次关闭测试玩家遗留飞行状态并使用中文语言。截图位于 `build/fallen-client-smoke/screenshots/mountaintop-*.png`。
- 实际射击从 tick 201 起播放 `80A8A133`，约 0.93 秒后转入 `80A8A126`，不再立即被覆盖。
- 已查看中文检视、perk/模组布局、腰射、瞄准与跳跃截图。瞄准位于画面中心，跳跃不再从枪底仰视。
- 7 项服务器 GameTest 全部通过，包括新增自动换弹等待后坐结束、切枪取消等待。
- 11 项导出管线检查、4 项持枪基准/原始增量检查、1492 组 Java/Python 动作选择对照通过。
- JAR 内 `_n`、`_s`、发光贴图与安装文件逐字节一致；开发测试类未进入 JAR。
- 后续实际启用 Iris 1.8.14-beta.1、Sodium 0.8.13、Photon v1.3a，开启 `NORMAL_MAPPING` 和 `SPECULAR_MAPPING`。从 Iris 已加载的 PBR holder 检查 `_n`/`_s` GPU 贴图均为 4096×8192，非默认空贴图；查看了光影下截图。使用的是独立开发测试目录，未修改用户游戏实例配置。

## 原版奔跑运动已接通

`80A8A109` 是静态奔跑持枪姿态。动态曲线实际在层资源 `80C3E6AE` 的 sprint 节点（节点偏移 576，引用偏移 648）指向的 `80A8A111`，另一资源 `80C3E720` 也指向该片段。

已使用原始解码后端导出 20 帧、77 个子帧采样，将其控制增量叠在原始 109 持枪基准上，再通过原控制骨架求值并转换为 GL02。前 73 个控制描述、静态姿态及骨架绑定逐项核对。111 的所有原始局部控制增量保留，首尾闭合，起点匹配 112 进入奔跑末帧；退出 0F1 的源起点属于不同相位，由运行时过渡处理，没有重写源曲线。

运行链路：实际地面水平移动 + sprint → 112 进入 → 111 循环；停跑 → 0F1 退出 → 10B 待机。循环由 MC `walkDist` 驱动，2 个 walkDist 单位为一个周期；这是 MC 适配参数，不声称恢复了命运2原状态机的步频常量。瞄准、跳跃、射击、换弹可以中断奔跑，切枪时重发当前移动状态。

验证：1492 组原始选择器对照及状态转换/运动相位测试通过；原始增量、进入衔接、循环闭合等 5 项检查通过；LabPBR 通道校验通过。无光影实际客户端记录 37 个运动循环样本并通过停跑回到待机断言。日志 `build/weapon-tools/mountaintop-motion-client.log`；Iris/Photon 日志 `build/weapon-tools/mountaintop-pbr-client.log`。

最终产物：`build/libs/destiny2mod-1.0.0.jar`。最新构建哈希记录在 `build/weapon-tools/mountaintop-motion-release.json`。
