# 沉默狂啸两个原版粒子层

本批保留自制技能效果关闭，转换同一原版实体配置直接拥有的两个粒子层。它们尚不能称为完整的沉默狂啸效果。星相、碎片继续暂缓。

## 来源与绑定边界

资源版本为 `245048.26.10.05.2202.v500_live.main`；清单中文名称对应冻结的 `244213` catalog，不能把 catalog 版本写成当前资源版本。

`2625980631 / 80DE0C00 → 80C38CF2 → 80C314D4@70696 → entity80C392BD owner@332 → sequence80C31EB3`。

| 原配置 work | 粒子 | 程序 | 材质 | 本批转换 |
|---|---|---|---|---|
| 2 / @6360 / parent2 | 80C31E9E | 80C31E99 | 80C31E9B | 原 GPU 粒子流、纹理图集烟雾材质 |
| 6 / @8728 / parent4 | 80C31EB2 | 80C31EAC | 80C31EB1 | 原透明度样条、程序生成径向材质 |

上表证明配置所有权。原序列 start0 不等于已经确认的技能释放或命中事件。`80C392BD` / `80C392C8` 对应哪一把镰刀、哪一个阶段仍未绑定；不得按资源名或枚举顺序认定。

源链、源包、类型、SHA 与原文件见 `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/next_source_layers_run1/candidate_layers.json`。原始提取仍保留在各 `particle_run1`、`program_run1`、`material_run1` 目录。

## 转换结果

烟雾层并非 CPU 默认寿命60秒。该粒子直接引用三个 Compute 材质：`80C3128B`、`80C31291`、`80C31E9A`。本次补提取并直接通过已有 D3D11 `NativeCompute` 执行当前原 DXBC，得到8组出生种子 × 64个年龄采样 × 10 vec4。实际 GPU 出生寿命约1.043至1.360秒。使用 `silence_program_run1/output_run2`，早期 `output` 留作历史，不是本批默认输入。

- `v3.xyz/w`：原局部中心 / 归一化年龄。
- `v7.x/y/z/w`：原半尺寸 / 透明度 / tint阶跃 / 寿命。
- `v8.x` 与 `v5.y`：原 roll RNG 与旋转角，按原 VS `v8.x*6.28200006+v5.y` 使用。
- `v5.z`：原粒子序号，不是时间；`v2.w` 才是经过秒数。距离门仍读取序号。
- `v7.z` 在年龄 `0.354999989` 处从5变1；Java保持离散门，不将它插值为渐变。
- 保留三张原贴图及全部29级 mip、sRGB/linear 区别、repeat/trilinear 与原 mip bias。

径向层没有独立贴图；原像素着色器本身生成形状。这不同于自制径向替代贴图。原 CPU 寿命6秒、半尺寸0.5及透明度样条保留，外部 roll 在 MC 明确适配为0。

可重复工具：

- `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/silence_program_run1/compile_programs.py`（命令见同目录 `README.md`）。
- `tools/destiny_skill_assets/latest/export_silence_material_port.py`。
- `tools/destiny_skill_assets/latest/export_silence_radial_material.py`。
- `tools/destiny_skill_assets/latest/publish_silence_source_layers.py`。

独立材质运算检查仅证明 GLSL 对源 HLSL 运算和原纹理读取的转换结果，不是原游戏视觉对比或 MC 实机验收。烟雾原 probe、fog、双深度、4 MRT 完整代码留在转换参考中，MC 场景适配没有冒充这些系统的复原。

## MC 接线

`NativeSilenceSquallEffect` 将每个已有服务端沉默狂啸弹体出生映射为一次两个源层的出生，不额外循环、不生成自制粒子云。此数量与挂接阶段是明确的 MC 适配；未证明原版发射数量或调度。源寿命结束停止绘制，实体移除、静止、隐藏、退出世界时不保留独立残影。

弹体新增服务端同步的 `birthGameTime`。客户端中途开始跟踪时读取实际出生时间，不能从收到实体的时刻重新播放。同步协议变为28，双端须使用同一构建。

MC 适配包括：实际弹体中心和速度坐标系；一原单位映射一方块；8组已执行原种子的确定性选择；64采样的连续量插值；原离散 tint 门；真实 MC lightmap 的天空光/方块光；主场景深度副本及逆投影线性深度。原曝光1、无原 fog、禁用未恢复的方向光项属于明确场景适配。烟雾仅写原 MRT target0，未宣称4 MRT或原 probe 系统在 MC 完整运行。

原烟雾近距离不可见门保留，未为了截图或第一人称强行缩小。Iris shader pack 路径仍不支持；无自制 fallback。

## 验证与未完成项

已完成一次隔离 MC 客户端双层批量运行，进程退出码0，运行回执及独立审核通过接线和生命周期检查。真实 Hunter 冰影超级技能由 C2S 请求释放，记录1次请求、1次释放及实际超能消耗；另一组是明确分开的服务器零伤受控弹体，不能当作原技能调度验证。

| 实际场景 | 烟雾提交 | 径向提交 | 移除后静默 |
|---|---:|---:|---|
| 真实 C2S 超级技能，busy0 后实际切换元素取消 | 66 | 78 | 13 ticks，无新增提交 |
| 服务器零伤受控弹体，观察源寿命后 discard | 32 | 55 | 13 ticks，无新增提交 |

受控场景还连续观察12 ticks：烟雾源寿命结束后新增烟雾提交0，径向层继续提交18次，新增伤害0。逐 Draw 保存源粒子/材质、年龄、实际寿命、半尺寸、源透明度、场景深度、实体出生时间和客户端世界时间；已采样的服务端/客户端出生时间一致，绘制年龄遵循实际 `worldTime + partialTick - birthGameTime`。退出世界后两层提交计数和活动实体清零；两个旧自制技能特效开关保持关闭，替代特效绘制数0。

本次每组 before/during/after 共6张实际截图，20米侧面 QA 摄影机和实际 FOV20 保留原近距离门。人工逐图检查由 root 完成：during 可见淡烟雾，before/after 未见烟雾残留；径向层有实际提交记录，但在本组图片中尚不能独立辨认。没有命运2同期同视角逐帧对照，仍不接受原版视觉匹配或完整效果还原。

原29级 mip 和两个运行资源包由实际资源管理器读取并核 SHA。Lightmap 证据限于实际 MC 缓存贴图ID与天空光/方块光输入，未在绘制内部采集 GPU sampler 绑定；Draw 的透明度是源准备流标量，不能代替最终像素中叠加图集、距离门与深度后的 alpha。

原始实际回执为 [receipt.json](E:/destiny2mod-template-1.21.10/build/native-silence-source-client/silence-source-1791824134872/receipt.json)，SHA `808c9e84c3f8afef5969332f0a38bb9847d2e8516866f0c95b589c554302902a`。归档 [archive_manifest.json](E:/destiny2mod-template-1.21.10/art/abilities/d2_skills_245048_20261010/skill_effects_20261012/silence_actual_run1/archive_manifest.json) 保存 raw receipt、6PNG、review、log、process、world environment及全部1363个冻结源文件，采用1359个独立 SHA 对象和完整原路径索引；1379条复制记录全部逐字节复核，原运行与旧归档保留不变。归档清单 SHA为 `8567611f5fcd1d4d79886e67f06449ca75df598408c83a07046301d59dd982ea`；人工观察边界另见 [manual_visual_review.json](E:/destiny2mod-template-1.21.10/art/abilities/d2_skills_245048_20261010/skill_effects_20261012/silence_actual_run1/manual_visual_review.json)。归档过程未新增 MC 或材质测试。

本批已统一编译、打包及核对：552个资源与冻结源相同，165个必需生产类存在，禁止打包的 QA 类为0；构建、输入快照、JAR 验证和归档各退出码均为0。既有14个第一人称片段、17份 profile、29份相关资源保持原包字节，此事实不表示本轮重测了第一人称。

审查包 [destiny2mod-1.0.0-silence-source-review.jar](E:/destiny2mod-template-1.21.10/art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/silence_package_run1/destiny2mod-1.0.0-silence-source-review.jar)，大小1,297,541,404字节，SHA `cd7075fe2ffda8e1cc54965ee09895d84c41466774a2a262f302af1cd8edcec6`。打包记录见 [archive_receipt.json](E:/destiny2mod-template-1.21.10/art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/silence_package_run1/archive_receipt.json)。尚未安装；协议28要求服务端与客户端使用同一构建。编译和包内核对不扩大上面的实机验收范围。

未完成：原版实际激活阶段、两把镰刀的资源角色、原发射数量/节奏、完整风暴和命中层、原场景光照/后处理、与命运2画面对照、第一人称及真实远端多人验证。现有技能基础逻辑与动画不得因本批材质检查被升级为完整验收。

## 同轮圣盾范围修正

`shield_impact_refs_run1` 只补提取了两个直接引用。work `80806A52` 的引用符合既有 light/ExpensiveLight 配置布局；work `808066AD` 的目标含5个材质引用。不能继续笼统说所有其余 work 都是非视觉节点，但也不能把它们说成已确认命中特效。当前仍仅两个已接入原粒子层；没有确认 impact/death/event → effect 边。
