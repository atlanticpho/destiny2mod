# 无时辩解当前原生 FX 消费链

NTTE-01 仍开放。本轮修复了生产抽取器的错误路由与依赖丢失，并将当前源的附加 FX 追到实际 native 创建、host 句柄写入及接口方法；没有把尚未确认的武器附加效果安装为 Time Slip 门户。

## 当前源与复跑

- 安装的 Steam build：`25753312`；package fingerprint：`38ac909dd2b1cf75c4dae79aa134aade89af150111d4348bed81f8b0f09a0f7c`。
- 本轮 fresh raw：`build/ntte-current-20261010/source`、`gameplay/1594120904`、`selected-perks`。使用最新包重新读取，没有复用旧导出途径。
- 当前 native 离线 bootstrap image SHA256：`351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`。这是部分离线快照，不是运行中的游戏状态。
- 结果：`build/ntte-current-20261010/current-portal-source-trace.json`。脚本在执行前重新比较安装版本/package identity，并验证每个使用的 raw SHA、native 注册及关键消费指令。

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline'
python tools/weapon_pipeline/audit_ntte_portal_current.py build/ntte-current-20261010 --out build/ntte-current-20261010/current-portal-source-trace.json
```

结果：7 个 typed bindings、24 个 entity interfaces、8 个当前 native 类型。独立补读 provider accessor 为当前 `80CEA564`；其 metadata 与原始字节在 gameplay raw 目录。

## 已修复的生产抽取缺陷

1. `charm_bridge.ps1` 先前将 `effect-owners` 提前送入 `gameplay-components`，使后面的真正 effect owner action 不可达。现在进入正确的 selected PatternAudio owner 分支。
2. 原 owner 清单只保存 sequence，没有保留精确 source slot 和其他 native component。schema 2 现在保留 selected content-group 行号、原字段、parent/entity-data 字段、全部 entity components；Charm 不识别 native body 的组件也保留。
3. 标准 `extract` 也使用同一个 schema 2 exporter。覆盖 source 目录时 owner action 刷新原 bytes，避免当前 catalog 对应旧 bytes。
4. 原 parent 有 8 个 typed child slots；抽取覆盖 `Unk18/30/48/60/78/90/A8/C0`，与当前 consumer 对齐。

实际 `effect-owners` current 包读取成功，schema 2 输出为 4 个 sequence owners、14 个 component ownership rows。标准全量 model/audio 导出本轮没有重新执行；其调用路径和 PowerShell 语法已检查。

## 已确认的原生消费

当前 selected 路由：

```text
80CF2E98 PatternAudioUnnamed
  content-group 38279321 / row 124
    AudioEntityParent → 80CF35AC
      EntityData → 80CF35AB
        Unk60 → 80D9D48C
          80D8A466 native 80808159 / 80808158
          812037C1 sequence
          812037C2 object graph
```

不是只根据资源引用推测。`80802CF6` 当前注册的 method 2 跳到 `94F100`，调用 `9507D0`，经 `951120` 选择 content-group row，进入 `94F7A0`：

- source parent `+0x60` 交给 `9504E0 → 635870` 创建 child，保存到 native owner `+0xC8`。
- 此 slot 的原 initial flag 为 false；其他七个 child slots 为 true。`10E9E50` 的完整 pause/play 语义尚未确认，因此不将其称作十层事件开关。
- `950CF0` 取实际 child native object，加 `0x2D8`，进入 `10E7CA0`。末端指令是 `mov [rcx+0x34],edx`，所以真实 host handle 写到 child native `+0x30C`。
- host 句柄来自 owner actor 的 kind-8 component `+0x24`。这是原生 host 身份消费；原空间变换和门户 socket 仍未解出。
- cleanup `950320 → 94EE90 → 63C100` 销毁这批 child；不能仅由创建/销毁推导十层 perk dispatch。

`80808158` 不能解释为十层计数器。它在当前 `EB9A8C..EBAC66` 注册组中确有方法：selector 5/6 分别读 `+0x30/+0x34`，由 `63A2F0` 汇总原 descendant/work-item 数量；selector 7/8 分配、释放 `+0x48` 的位租约。这些值不是命中叠层。

还沿真正原输入 `6379397C` 追到 selected weapon_definition 的 `barrel` 字段：`80CEA564` 原 accessor selector 10 → 当前 native `80802A9B` method 10 `6EEE60` → `6EFF30` 原公式。公式的实际状态依赖被保留；没有把它猜作 MC 的伤害、十层叠层或开火布尔值。

## 仍缺的实际边界

当前 `812037C1` 有 1.5 秒父组和 `59E4FF8D`（weapon_firing）标量门；它没有已证实的十次命中 gate。当前 `80CF2EA0` 的 `BBE0B10F` 是原始 identity alias → named-parent leaf `224F5F8B`；附属 graph 的默认 namespace 导入不是一个解出的 actor/socket。

因此不能把 `80D9D48C` 确认为 Time Slip 门户，也不能用外观、工作项计数或位租约补成十层触发。门户缺少的是十层事件到实际 FX 的原 dispatch、host 的原空间变换，以及 `BBE0B10F/224F5F8B` 的真实 provider 语义；`D9ED22AC/Frame1:8` 和独立冰影减速状态也没有由本次结果关闭。

现有 MC 十层玩法不是本轮新增交付。本轮没有修改其位置、伤害、节奏或状态逻辑。Gradle、MC 与安装由主任务统一验收。


## 后续机制接通（2026-10-10）

最新源审计在 `build/weapon-ntte-continuation-20261010/current-portal-source-trace.json`重新通过，原门户视觉边界仍开放。后续生产已补齐独立冰影减速注册/标签与NTTE消费者、到期/身份校验及共用冻结计时修复，普通/Photon真实玩法通过；正常武器/技能slow施加者未新增。见 [本次交付](WEAPON_NTTE_MECHANICS_DELIVERY_2026-10-10.md)。上文“未修改机制/独立状态缺”是该原资源调查阶段的历史结论，不覆盖本节后续实现。
