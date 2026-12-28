# 武器运行 root 精度恢复（2026-10-08）

后续补齐已完成：山巅、真言者旧布局及 50 把现代武器其余已选动作的最终范围、客户端和安装证据见 [RUNTIME_MOTION_COMPLETION_2026-10-08.md](RUNTIME_MOTION_COMPLETION_2026-10-08.md)。本文 50 把及旧布局例外为第一阶段历史范围。

当前注册 56 件武器。50 件拥有完整本枪 player assembly 来源的武器已完成本轮 root 精度恢复：实际 `display.animation` 消费的 280 段原动作、840 条 position/rotation/scale 通道全部通过本枪源等价守门，0 条实际消费通道被拒绝。其中 269 段、592 条通道实际发生数值精度更新；其余已经精确或为不变值。

这项修复针对运行 JSON 的量化台阶：编辑器要求的两位显示精度曾进入运行数据，使微小位置/旋转连续若干采样不变、跨过 0.01 后突变。运行数值恢复到 8 位小数；Blockbench 文件保留原两位展示要求。没有插入自编平滑曲线、动作或类型模板。

## 实际消费路径与旁路副本

逐枪读取 `display/guns/{slug}_display.json` 的 `animation` 字段，再对照 `GunDisplayInstance.checkAnimation` 和 `BedrockAnimationManager`。这 50 件全部引用 `{slug}.animation.json`。其原 ADS clip 也在此主文件中；38 段 ADS clip 原本不在 `_native.animation.json`，不应把这个旁路文件当作实际播放清单。

`_native.animation.json` 与原 authoring 旁路仍保留 16 枪、32 段 clip、35 条不等价通道：32 条 position、3 条 rotation。它们不在当前 display 消费路径，因此不能把这 35 条解释为本轮实际主动画仍有 35 条拒绝。未将不同 MC 坐标映射强行覆写为原 pose。

## 守门与保护

- 仅处理 `idle`、`idle_aim`、`shoot`/`fire`、`iron_sight_fire` 对应的本枪原 clip。
- 校验原 clip、控制 rig、skeleton 和已有 NPZ 的记录 SHA。`player_composed` 保留既有组成；ADS 按 `ads_fire_runtime_decoded/report.json` 的 identity 或原 holding-reference 映射选择样本。
- 归一化原采样时间乘原动作时长，必须与现有时间键一致；必须逐通道等于原数值的既有两位舍入或已经精确的数值，才能恢复精度。
- 仅 root 通道更新；300 个动画副本完整比对确认手、零件、声音标记、时轴、其他动作与各副本自身内容保留。
- 别名仅在指定动作范围、相同原轨与时长且唯一精确结果下更新；不同原轨被两位舍入成同一轨时拒绝含混别名。
- 各副本单独写入，动画 SHA 按其本身更新，原控制准入与其他 profile 字段保留。

最大更新后源误差：`4.999911366876386e-9`。另一个代理独立核验了 68 份分阶段报告、300 个动画副本、280 个来源 NPZ 和重点五枪 417 通道/98,085 采样，结果见独立报告。

## 保留的旁路通道

| 武器 | 标识 | 未强制覆盖的旁路 clip.channel |
|---|---|---|
| 独奏会-17 | weapon_1310413524 | 80a8a579.position, 80a8a55f.position |
| 胜利SI2 | weapon_1310413525 | 80a8a579.position, 80a8a55f.position |
| 无时辩解 | weapon_1594120904 | 80a8a32e.position |
| 烈日弹丸 | weapon_2907129557 | 80a8a575.position, 80a8a579.position |
| 加雷斯-C | weapon_2936850734 | 80a8a10b.position, 80a8a0eb.position, 80a8a10a.position |
| 半影GSm | weapon_2936850735 | 80a8a10b.position, 80a8a0eb.position, 80a8a10a.position |
| 凌霄II | weapon_3185293912 | 80a8a575.position, 80a8a579.position |
| 一个地球 | weapon_3185293913 | 80a8a575.position, 80a8a579.position |
| 小步舞-12 | weapon_3185293914 | 80a8a575.position, 80a8a579.position |
| 五分币Mk.33 | weapon_3185293915 | 80a8a575.position, 80a8a579.position |
| 哈德良-A | weapon_3246523828 | 80a8a10b.position, 80a8a0eb.position, 80a8a10a.position |
| 强韧之民 | weapon_3246523829 | 80a8a10b.position, 80a8a133.position |
| 半环I | weapon_3246523831 | 80a8a10b.position, 80a8a0eb.position, 80a8a10a.position |
| 携手 | weapon_4138415948 | 80a8a3be.position, 80a8a3be.rotation |
| 德·头脑II | weapon_4138415949 | 80a8a3be.position, 80a8a3be.rotation |
| 德·森林II | weapon_4138415950 | 80a8a3be.position, 80a8a3be.rotation |

## 来源布局例外

- `mountaintop`：已定位本枪原工作目录 `E:/A1/weapons/workbench/3993415705/runs/c9cd61ebf1cf`。
- `weapon_1946491241`：本枪目录 `E:/A1/weapons/workbench/1946491241/runs/93444c4c059c`。
这两件仍使用旧 `converted/rig.json` + `animation_research/decoded` 布局，没有当前工具要求的 player assembly rig/skeleton 契约，部分缓存也没有记录 sample SHA。本轮保留原资源，不另起来源重建或强制换参考系。

另 4 件没有该 native runtime：`mindbendersambition`、刀剑 `weapon_1270948323`、`weapon_3366545721`、`weapon_3487253372`。这些不计入 50 件已恢复。其他动作（如换弹、奔跑、落地）的两位 root 通道另列在 coverage-after 的 `outside_requested_idle_fire_scope`，不声称已全部重导。

## 冻结与验收边界

资源已冻结。后续 granular 回补在独奏会两枪与无时辩解中只更新了未引用 `_native` 副本，实际 display 主动画 SHA 没变，因而不使先前根代理的主动画实机快照失效。

本报告对应离线资源等价和保护审计；根代理负责 Gradle、实际客户端、JAR 构建与安装。后坐 camera 消费、准星随动和最终实际射击证据由根代理的本轮运行报告记录，不拿离线等价检查替代实机。

证据：

- `build/runtime-precision-all-20261008/final-report.json`：实际主文件 280/840 统计、全部最终 SHA、旁路例外和来源例外。
- `build/runtime-precision-all-20261008/coverage-after.json`：按实际 display 消费的全注册武器清单。
- `build/runtime-precision-all-20261008/independent-review.json`：独立复核。
- `applied/`、`priority/`、`channel-pass/`：逐副本来源、前后 SHA、备份和拒绝原因。

可重复的只读/fixture 回归：

```powershell
$env:PYTHONPATH='tools/weapon_pipeline;build/weapon-tools/python'
python -m unittest test_refresh_idle_precision -v
python tools/weapon_pipeline/audit_runtime_precision.py --output build/runtime-precision-all-20261008/coverage-after.json
python build/runtime-precision-all-20261008/final_audit.py
```

6 项 fixture 覆盖：各副本手/音频/其他动作保护、单个不等价副本不阻止其他安全副本、同样本数但不同时间网格拒绝、不同原映射拒绝、ADS identity/映射及 SHA、别名量化碰撞拒绝。

## 防止重新导出回退

`source_ads_fire_native.build` 原先用 `float(fixed_number(v))` 写 ADS 运行 pose，已改为独立 `runtime_pose_channels` 调用现有 `runtime_number`。该函数保持 8 位小数、数值 JSON、负零归零与非有限值拒绝；原时轴仍为 7 位。Blockbench 的 `fixed_number` 两位字符串与无指数规则未改。此收尾没有重新导出或改写已冻结资源/JAR。

主 `export_animations` 和 `assemble_source_player` 已使用 `runtime_number`。后续继续修复时，`refresh_actor_camera.rebase_animation` 的旧迁移入口也改为八位运行输出，分别接受已核对的旧两位或精确源轨；现有非等价映射守门、音频及时间键保留。四项回归通过，包括真实矩阵转换的细微运动、两种精度输入及错误映射/样本数拒绝。此处没有实际运行相机迁移或修改相机位置。`export_animations` 来源说明同步改为运行八位、编辑器两位。`source_holding_parts` 的两位数用于静止零件共识参考，跳过 root；`audit_final_native_ads_resources` 是历史快照审计预期，不是运行写入入口。

新增 `python -m unittest test_source_ads_fire_runtime_precision -v`：3 项通过，覆盖亚像素位移/旋转与 JSON/时轴、负零及 NaN、编辑器两位无指数规则。
