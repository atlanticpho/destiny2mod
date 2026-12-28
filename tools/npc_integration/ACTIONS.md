# B4 商人动作库

在仓库根目录运行。制作需要原件导出的骨架、动作图、采样数据、附件网格、贴图及当前角色的 B4 geo。客户端只读取成品。旧 export_idle.py 提供坐标系与骨骼标识，独立运行该脚本不会更新动作库。

```powershell
$workspace='E:/destiny2mod-workspace'
$source="$workspace/research/runs/npc-action-decode-20261220"
$run="$workspace/validation/runs/npc-actions-live-20261220"
python tools/npc_integration/verify_actions.py $run
```

重新制作请在新工作目录中准备本次 run/in 的制作输入，保留原始验证记录。下列调用从仓库根目录运行，覆盖正式资源，输出工作目录中的 index.json 和 verification.json。另需 source 同级的 npc-action-audit-20261220/evidence.json，以及 export_idle 的 NumPy、SciPy 环境。in 中的 txt 是按材质分组的 p/v/f 流，另有附件原始标记表、序列和 PNG。

```powershell
./tools/npc_integration/build_prop_atlas.ps1 -RunDirectory $newRun
python tools/npc_integration/bake_actions.py $newRun $source
python tools/npc_integration/verify_actions.py $newRun
```

每个 sanctuary/actions/<角色>.bin 以大端 4E504302 开始。骨骼名按 16 个目标排列，后接附件网格、世界分支。每分支含序列号、4 个触发时间、片段表和 5 个索引组（工作、接待、进入、返回、商店）。每帧根位移 XYZ 以模型像素计，其余为局部 XYZW。附件位姿在角色坐标系中，包含根位移。每段可有不同的事件时刻和解锁时刻，时刻可晚于动作末帧。蒙皮比例、动作首尾过渡、附件偏移、分支选择和状态机的具体执行是 MC 适配。详见本次 run/README.md。

验证时请用项目的独立客户端流程，结合 run/src 中记录的测试步骤与 capture 时刻检查。仅运行 verify_actions.py 不会启动 MC。