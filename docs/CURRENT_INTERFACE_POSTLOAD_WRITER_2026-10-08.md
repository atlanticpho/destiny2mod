# 当前原 getter callback 回填证据

本轮已定位当前 `245048` 原程序中的实际 writer，解决了源 `80809B25` callback 为零、运行时何处回填的问题。原机器码控制已通过；这不是完整游戏或 actor 初始化，也不是神性原球视觉修复。

使用同一冻结 image `build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin`，SHA256 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`，base `0x140000000`。工具首先校验 SHA，再通过 formal source-schema index、immutable identity 和当前 mov/lea initializer 读出真实 native method tables。

## Writer 与源行契约

`160D2C0` 仅在 phase `4` 调 `1418B10`。后者按 `getter+0x28 + qword(getter+0x18) + row*24` 遍历源行，清空行 `+8/+0x10`，经 `1AAD4A0` 验证 owner 后调 `10F1610`。`1418B73` 读取已选 method entry，**`1418B76` 写入 row+8 callback**。单行 copy `5243A0` 的 `5243D9` 执行同一回填。

`10F1610` 的实际路径为 source owner schema →`143FF00` native pool ordinal，`1AAD550` residency 检查，再读 `27DBB30` pool 的 `+0x18/+0x2C/+0x30/+0x34/+0x44` 构造资源 handle，经 `3019600` cache 解引用 method table，最后加原 selector×`0x10`。控制中原 lookup、有效性和 bitmap 检查全部执行，没有 stub。

注册身份由原地址关联：`16C5771/16C5778` 将静态 template `&27CB450` 写到 `80809B23` descriptor `1432BAAD0+0x18`；`160CED0` 的 `160CF49` 读同一 holder，`160CF65/160CF7B` 以 field/index `0x10`、callback `160D2C0` 调 `1403A20`。冻结 holder 为 `(0, C0000020)`；本轮没有声称已经执行 live hook-table 安装。

## 原源行执行结果

| 原 getter | interface | 行数 | 当前 method signature | 原 postload / copy |
|---|---|---:|---:|---:|
| `80CEBB71` | `80802BBD / 80802C3F` | 26 | 26/26 | 26/26、26/26 |
| `80CEB644` | `80802D27 / 80802D26` | 29 | 29/29 | 29/29、29/29 |
| `80CEBBFD` | `80802BCB / 80802BCA` | 10 | 10/10 | 10/10、10/10 |

共 **65 个原 source owner+selector、65 个 interface/native signature、65 次原 postload 写入及 65 次原单行 copy 全部通过**。另有 9 个非 phase4 守卫，原源字节保持不变。每次检查只允许 stack、明确 row callback/reserved 和 output status 写入；任何未知 callee 或越界写入即失败。原 source owner/selector 和其它 payload 均保持不变。

遗产 row4 (`0xA0`，`80802A48/4`) 的 callback 为 `93F6E0`，signature **`AEC82F25`**；row7/8/24/28 包含在逐行回执中。三剑 `80CEBBFD` 的原 selectors 是 `2,3,4,5,6,10,11,12,13,14`；row7 对应 `36F2/12→2A16D0`、signature `596E761E`。这不允许直接套用会改写 `DL` 的无参数 `D8` wrapper。

## 明确的夹具边界与复跑

最小资源 cache 的分配地址、native allocation ordinal、零 salt/record adjustment 及 source residency bitmap 是显式 scratch 输入，只有原 source owner 的 residency 位被设置。实际源字节、owner/selector、当前原 method table/callback/signature 均未替换。没有执行回调本体、操作系统 API、游戏 cache 加载或 actor 构造。

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline'
python tools/weapon_pipeline/audit_current_interface_postload_writer.py
```

正式工具：`tools/weapon_pipeline/audit_current_interface_postload_writer.py`。正式回执：`build/weapon-interface-20261008/postload-writer/receipt.json`，包含原 source SHA、每行 callback/signature、实际指令计数、允许写入、phase 守卫和完整原函数 assembly。此成果解决 callback 回填桥，**并未证明神性 Judgment 的具体 receiver、world FX handle 或 emitter**。正式神性 renderer 没有因此改动。
