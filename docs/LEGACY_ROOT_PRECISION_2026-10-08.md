# 旧布局榴弹 root 运行精度恢复（2026-10-08）

山巅 `mountaintop` 与真言者 `weapon_1946491241` 已完成当前接入游戏的待机、瞄准待机、腰射、原 ADS 射击、拔枪、收枪、两类换弹、跃起、奔跑进入/循环/退出与落地 root 数值精度恢复。两阶段合计实际 display 主文件 26 段原动作、78 条 position/rotation/scale 通道全部通过原来源等价；其中 54 条通道发生精度更新，0 条拒绝。

源工作目录分别为 `E:/A1/weapons/workbench/3993415705/runs/c9cd61ebf1cf` 与 `E:/A1/weapons/workbench/1946491241/runs/93444c4c059c`。两者仍使用 `converted/rig.json` + `animation_research/decoded` 旧布局，不要求伪造 player assembly 契约。

## 旧缓存的来源守门

旧 idle/HIP NPZ 没有记录 sample SHA，因此适配器没有仅补一个现状 hash 就予以放行。它用本枪目录的原始 clip、control rig、skeleton 与现有 GL02 holding 规则重新执行兼容原生解码器，逐值比较每个样本的原始 controls、已组成 controls 与 object poses：

- `80A8A10B`：每把 385 个样本。
- `80A8A0F5`：每把 169 个样本。
- `80A8A0EB`：每把 385 个样本。
- `80A8A133`：每把 113 个样本。

合计 2,104 个样本均逐值一致，最大误差 0。共享控制描述字节、rest、骨架绑定、source hold、target hold 也逐项核对；没有跨枪借用缓存。

movement 阶段新增当前 `action_evidence` 与 `sprint_loop` override 选中的 `0FA/126/0EA/116/112/0F1/10F/111`，每把 960 个样本，共 1,920 个样本同样逐值一致。两阶段共 4,024 个原生重放样本，最大误差 0。`116` 完整复现既有 source jump start → target reload hold 映射；`111` 依既有 original109 hold、original111 start、显式 shared rig rest 组成后才求骨架；没有给稀疏层擅加新默认值。

`80A8A106` ADS 每把另有 89 个样本，沿已登记原 clip/rig/skeleton/sample SHA 及 runtime holding 映射读取。没有重新选参考系或用 HIP 动作代替 ADS。

## 更新与保护

使用原有 `local_channels`、utility camera index 2、38 单位缩放及 `reference_camera_gun`。现有通道必须与同一源通过既有两位舍入规则完全等价，时间网格也必须匹配，才恢复到 8 位运行精度。友好动作别名仅在原轨和时长唯一相同时更新。

共更新同 10 份主/旁路/源缓存动画副本，两阶段各有独立字节备份与 SHA 链。逐阶段完整 JSON 对比确认 root 以外的手、零件、音频、时轴、其他动作保留；Blockbench 文件未写入。source progressive 原控制执行配置保持原样。

未消费的旧候选 `125/127/12C/136/108` 保留原数值，不计入已恢复动作。适配器 `--actions` 只选择当前动作证据和 sprint override；默认仍只恢复 idle/fire，明确指定 movement scope 时也不会顺带改 idle 别名或调度参数。

主文件最终 SHA256：

- `mountaintop.animation.json`：`396269f9e3c87cfda37ba7f288d2cec0b6ff4f20ea5ea51ab295f7484aaef9d1`
- `weapon_1946491241.animation.json`：`d6d9213365c48ecbe512410a838851658e1c54e610663a6f2ee2e9957d8c2c72`

`converted/animations/*.provenance.json` 的历史 animation SHA 在本次修改前已经与原文件不符；没有把旧快照改写成新的完整来源证明。此次应用报告保存精确的修改前后 SHA、原字节备份与重新重放证据。

## 验证与边界

6 项 fixture 回归通过：单个 float ULP 缓存变化拒绝；每副本手/零件/音频/时轴/其他状态保护；实际主文件 mapping 不匹配整批拒绝且不写入；相同样本数但时间网格不同拒绝；display 引用不同资源时拒绝；明确 movement scope 保留 idle 别名。

可重复审计入口：

```powershell
$env:PYTHONPATH='tools/weapon_pipeline;build/weapon-tools/python'
python -m unittest test_refresh_legacy_root_precision -v
python tools/weapon_pipeline/audit_legacy_root_precision.py --reports build/legacy-root-precision-20261008/applied/mountaintop/report.json build/legacy-root-precision-20261008/applied/weapon_1946491241/report.json build/legacy-root-precision-20261008/movement/mountaintop/report.json build/legacy-root-precision-20261008/movement/weapon_1946491241/report.json --output build/runtime-motion-completion-20261008/legacy/all-phase-audit.json
```

合并离线证据及 before → idle/fire after → movement after 主文件 SHA 链在 `build/runtime-motion-completion-20261008/legacy/final-report.json`；`legacy/summary.json` 保留第一阶段范围，movement 单阶段证据在 `legacy-movement/summary.json`。本子任务没有执行 Gradle、客户端或安装；这些由根任务统一处理。数值精度恢复不等于已经证明与原版游戏最终画面完全一致。
