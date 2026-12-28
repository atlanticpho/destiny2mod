# 旧版 Destiny 2 技能与动作提取工具

目标构建：`86657.20.08.23.1800.d2_rc`；已核验本机 `E:/OLDD2/111/destiny2.exe`。
这些脚本读取 PKG，使用本机 Charm 的 Tiger 库解压，输出到 `art/guardian_animations/d2_original_20260921`。
PKG 提取只读文件。2026-09-23 的引擎数学核验曾启动本机离线游戏，读取其已加载模块的代码与常量，随后正常关闭；未注入或修改游戏程序。Minecraft 实机验证使用 `build/native-grenade-client` 内的独立测试世界。

## 已完成与边界

- 2,202 个 PKG 文件，选择 528 个包 ID 的最新可用版本，索引 2,923,749 条记录。
- 从 sandbox/globals 的 243 个动作库提取 8,158 个有效、去重后的片段；库中的 `FFFFFFFF` 是空引用。
- 8,151 个片段导出为 NPZ 控制曲线，共 455,441 帧。剩余 7 个片段因推断插值的四元数范数异常保留在 `decoded_controls/unresolved.json`，没有放宽检查来冒充成功。
- 提取九个职业分支的 socket/pool 表：226 条池记录，105 个非空定义哈希。**记录包括被动、链接和互斥选项，不等于 105 个独立技能。**
- 解析 sandbox 中的 302 份骨架，另提取两份 globals 人形骨架。`trace.py` 的实体→资源列表使用明确结构；原始 32 位值扫描输出明确称为候选关联。
- 当前 MOD 的 58 份角色 JSON 另有 Blockbench 出口，见 `../guardian_export_all.py`；它们与原版游戏的控制数据分开保存。

**原版动作仍未完成骨骼求解；七层手雷材质已接入可选的 MOD 联调路径并通过实机生命周期检查。** 详见 `art/abilities/d2_grenades_86657/README.md`。NPZ 是原生控制通道，不是完成求解的骨骼局部姿态。部分关节通过 IK、控制模式和叠加层求解。技能名称与某个动画/特效标签的完整对应关系也尚未验证。

## 依赖

- PowerShell 7 / .NET，已安装的 `D:/download/Charm_Latest/Tiger.dll` 及其同目录依赖。
- Python 3，numpy、scipy；预览脚本额外使用 Pillow。
- 已验证的 Python：`C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe`。
- 名称候选来自本机 `D:/download/Charm_Latest/wordlist.txt.gz` 的 FNV-1 匹配。32 位哈希会碰撞，匹配单词不自动成为已确认语义。

## 从头提取

在 MOD 仓库根目录执行，以下 `python` 指上述解释器。

```powershell
python tools/destiny_skill_assets/catalog.py index
```

按顺序对 `bootstrap`、`tables`、`sockets`、`pools`、`clips`、`resources` 六个阶段重复：

```powershell
python tools/destiny_skill_assets/prepare.py bootstrap
./tools/destiny_skill_assets/read_tags.ps1 `
  -TagList art/guardian_animations/d2_original_20260921/plan_bootstrap.txt `
  -OutputDirectory E:/destiny2mod-template-1.21.10/art/guardian_animations/d2_original_20260921/raw
```

然后：

```powershell
python tools/destiny_skill_assets/abilities.py
python tools/destiny_skill_assets/trace.py
python tools/destiny_skill_assets/resolve_names.py
python tools/destiny_skill_assets/abilities.py
python tools/destiny_skill_assets/decode_clips.py
python tools/guardian_export_all.py --variants
python tools/destiny_skill_assets/validate_exports.py
```

`prepare.py` 与能力表解析目前针对已核验构建，不是跨版本通用工具。默认输出固定日期目录，重复运行会重新生成该目录内的同名产物。
`decode_clips.py --tags FILE` 只处理指定集合，并重写该输出目录的 catalog/summary；要保留完整目录，应使用默认全集。

## 控制曲线格式

每段 `.npz`：

| 字段 | 形状 | 含义 |
|---|---|---|
| `scale` | 帧数 × 通道数 × 1 | 原始控制缩放 |
| `rotation_xyzw` | 帧数 × 通道数 × 4 | 归一化控制四元数 |
| `translation` | 帧数 × 通道数 × 3 | 原始控制位移 |
| `scale_present` / `rotation_present` / `translation_present` | 通道数 | 此片段实际写入的通道 |

**必须使用 presence mask。** 未写入通道的数组占位值不能作为该骨骼的绑定姿态。
catalog 保留来源包、源文件 SHA-256、原始 flags、模型骨骼数、控制通道数、根运动端点、codec 诊断。
FPS 留空，根运动未应用，`rig_binding_verified=false`。不能把帧数除以 30 得到的猜测时长直接覆盖服务器技能时序。

Codec 0 的两段 float4 流通过数量/边界/范数检查；codec 1 的 signed-square Hermite 插值来自项目现有地行者研究，仍属逆向推断。
数量、有限值、四元数范数检查不等于与原游戏逐帧一致。

## 后续接入的实际缺口

1. 根据技能 socket 选项与定义哈希，确认触发资源中的匹配字段语义，再追到动作事件和 VFX 子资源。`resource_reference_candidates.json` 仅是定位入口。
2. 人形候选链已找到：实体 `80BAB778` → 动作库 `80C0CA92`（1,467 段），骨架 `80C22410`（72 骨），控制资源 `80BFCB38`（66 通道）。这条结构链成立，但尚未证明它就是玩家指定技能的执行分支。
3. 该人形控制器缺少直接膝、肘、第二段脊椎和第二段颈部轨道；还存在 rotation mode 1/6。控制器默认姿态与骨架绑定姿态不同，不能套用地行者的控制模式求解后直接用于玩家。
4. 姿态求解经原游戏对照后，再转换 Minecraft 骨架、单位、根运动及左右方向，写入 `GuardianMotionClips` 格式。当前没有修改 Java、技能绑定或 JAR。
5. VFX 需要逐项提取贴图、材质、发射器和事件时序，并重建 Minecraft 渲染实现。Sunrise/Dawn 调用技能哈希的机制依赖原游戏引擎，不能移入 MOD 后自动调用原引擎。

## 源码依据

- [Sunrise](https://github.com/stanuwu/Sunrise/tree/4ffc11346e86058fc22daaef2f9929b5487bcae3)：本地路径 `research/Sunrise/Sunrise/src/middleware/content/packages/tables/ability_pool_reader.cpp`，以及 `definition_index_table.cpp`。
- [Dawn](https://github.com/isinternets/Dawn/tree/57808bbc4aca5db9f4e04644b4b76803feb9c96b)：`Dawn/src/client/content/items/packages/package_subclass_build.cpp` 给出九个职业表与技能选项入口；动作库结构参照其 native animation 研究。
- 已有本地逆向代码：`art/enemies/fallen_walker/animation_research_20260920/decode_all_clips.py` 和 Charm schema。通用 decoder 已独立整理为本工具目录的 `native_codec.py`，未修改地行者研究产物。
