# 枪管余热、枪口效果与姿态交接

按用户新参考调整 Sunshot：保留弹巢既有闪动；枪管外层特效只在开火瞬间出现，不再维持原来的斑点火纹；余热使用内枪管独立 UV 区域（源部件 `80CF6E63_Group0_Index8_2_MainGeom0`），以红色发光逐渐冷却。开火序列 12 帧，随后 24 个冷却帧，每帧 2 tick。Riskrunner 枪身发光帧生成算法保持不变。

两枪枪口由实心锥体改为柔边亮核、暖/冷色边缘和不规则放射火星。属于依据参考重建的近似效果，尚未游戏内验收。

三职业当前姿态、护甲和手持武器导出至 `art/class_selection_poses/20260912/`，全部贴图内嵌；上臂、前臂和武器分别分组，武器跟随右前臂。人物动作参数未修改。导出工具为 `tools/export_selection_poses.py`，结构验证为 `tools/tests/selection_pose_checks.py`。

验证：Gradle build、动态贴图引用/衰减检查、Blockbench 文件拓扑/贴图/父子关系检查；离线查看 Sunshot 发射与冷却材质。未启动 Minecraft，也未在 Blockbench 桌面中打开模型。两把枪的特效仍处于职业页展示预览，实战定义尚未接入。
