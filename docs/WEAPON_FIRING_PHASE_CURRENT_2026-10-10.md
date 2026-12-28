# 当前原生 weapon_firing 持续窗口

来源为 Steam build 25753312（245048.26.10.05.2202.v500_live.main）。当前映像 SHA256 为 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`。这是离线部分 bootstrap 映像，不能称作已初始化的命运 2 游戏运行。

## 实际 provider 和 native 消费

明日之眼当前 `80CEDCE3` / 声明 `80CEA147` 的 `59E4FF8D`（weapon_firing）原接口由 `80CEA563` accessor selector 9 提供。实体原 body 为 14800，property 为 22168，interface 为 22136；owner 为原 barrel runtime `80802A9B` / definition `8080BD8B`。当前注册 descriptor `143EDA170` 的 method 9 为 `6EB710`。

Getter 读取 barrel runtime `+0x12F9`，写出四个相同的 0 或 1 浮点数；有效性取 `+0x1228` bit 5。

实际写者 `6EE6C0` 在 authority 和 handle 检查通过后计算：

```text
weapon_firing = (eventFlags & 3) != 0
             || (phase == 1 && (phaseRemaining != 0 || phaseShotCount != 0))
```

对应原字段为 phase `+0x1A29`、remaining `+0x1A2C`、shot count `+0x1A40`。值改变后原程序调用 `79BBD0` 通知。`6E6B90` 同时复制 `+0x12F9`，是状态复制路径，不能当作另一套开火规则。

`6E5990` 的 phase dispatcher 进入 `6EE150`，将 remaining 按原 dt 更新为 `max(remaining - dt, 0)`。phase 1 的 `6EA890` 成功开火后，经 `6E5470 → 6EFF30` 取得原射速倒数并写回 remaining。结束连发时，`6EEF60` 根据原 recovery fraction 进入 phase 2/3 或 phase 4。`6E9340` 消费原 recovery provider 和 fraction，不能用手写固定持续时长代替。

所以原输入并非每发弹药一个 60 Hz 脉冲。只在内部 simulation step 观察到 1，无法证明最终 render frame 仍消费到 1；材质验收必须另看真实渲染消费。

## 可复跑证据及边界

脚本：`tools/weapon_pipeline/audit_weapon_firing_phase_current.py`。

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline'
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_weapon_firing_phase_current.py
```

冻结收据：`build/ntte-current-20261010/firing-getter/current-phase-execution.json`。原 source bytes 和 metadata SHA、当前 native image SHA、provider owner、正式类型和方法注册均由脚本检查。

执行通过 864 组原指令 fixture：phase 0–5、timer 0/0.125/NaN、shot count 0/1/6、event flags 0–7、之前状态 false/true。writer 执行区间 `6EE7EE..6EE863`，getter `6EB723..6EB763`；没有替换 writer/getter 的 stub。fixture 从 authority/handle 检查后开始，在通知调用前停止；getter 不执行 prologue、cookie 和 return plumbing。dt 更新和射速倒数回填由当前原指令与 SHA 断言确认，并未全量模拟整套 scheduling。

这份收据不证明 GPU、Photon 或真实命运 2 实机等效。主任务负责生产桥接与实际 render frame 验收。NTTE-01 的十层事件 → 门户 dispatch / 空间挂点仍未解出；此 firing provider 结果不关闭 NTTE-01。

## 直出依赖生成

此前 `source_weapon_package.py` 只随转轮 producer 导出材质用发射 profile，明日之眼这类没有转轮的原材质因此缺少依赖。现行 `source_material_firing.py` 按原 object graph 是否消费 `59E4FF8D` 自动导出本武器的八个 barrel providers，不按武器名称、外观或类型模板选择。

当前标准转换与 `refresh_source_rocket.py` 均带出该 profile；资源闭包检查同时拒绝缺文件、跨武器 provider、trigger/barrel SHA 不同、未解参数或条件。新增 profile 也进入所选直出资源包的 hash 清单。28 项 direct-package 检查通过，含不带转轮的任意测试武器及上述负控。

使用本轮 fresh 原资源目录 `build/eyes-lock-20261010/firing-current` 实际运行同一通用入口，输出与当前安装到源码资源中的明日之眼 profile 完全一致，见 `build/ntte-eyes-rocket-20261009/material-firing-fresh-export.json`。此检查不靠已有安装资源补缺文件，也不代替实际客户端显示和生命周期验收。
