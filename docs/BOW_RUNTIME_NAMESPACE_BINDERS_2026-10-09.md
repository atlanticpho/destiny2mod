# 弓 BOW-03：当前原生 namespace binder 与玩家 identity 桥核查

本轮继续追 Ticuu 的 `DC11C6CF` 和 Trinity Ghoul 的 `3592477A`。两者的实际 owned publisher **仍未恢复**。本记录新增了原注册表与实例范围的明确结论，没有为未知输入填零、套用其他武器同 hash 曲线或修改生产资源。

## 当前证据范围

- 当前映像：`build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin`，SHA256 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`。
- 当前 Ticuu：`E:/A1/weapons/workbench/3260753130/runs/latest_20261007_3260753130`。
- 当前 Trinity Ghoul：`E:/A1/weapons/workbench/814876685/runs/latest_20261007_814876685`。
- 可复跑审查：`tools/weapon_pipeline/audit_bow_namespace_typed_binders_current.py`。
- 结果：`build/bow-owned-provider-20261009/typed-namespace-binders/report.json`，三个 runtime 注册身份、十二个玩家 namespace、398 个已导 raw 记录 SHA 核验通过。

执行命令（仓库根目录，bundled Python，`PYTHONPATH=build/weapon-tools/python;tools/weapon_pipeline`）：

```powershell
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_bow_namespace_typed_binders_current.py 'E:/A1/weapons/workbench/3260753130/runs/latest_20261007_3260753130' 'E:/A1/weapons/workbench/814876685/runs/latest_20261007_814876685' --out build/bow-owned-provider-20261009/typed-namespace-binders
```

## 原 registration 实际锁定的类型

通过原 method table 的 callback、当前编译器 schema index 的 name hash，以及 immutable identity row 做相等连接，得到下表。这里恢复的是 **runtime class**，不能把它误报为配置 definition schema。

| 原 namespace helper | 实际注册 wrapper | runtime schema | native descriptor | helper 读取的配置偏移 |
| --- | --- | --- | --- | --- |
| `00083C90` | `000833F0`、`000856B0` | `808032AB` | `143EC0EB0` | `+4E8`、`+4EC` |
| `00D84290` | `00D840B0` | `8080B769` | `143ED1290` | `+4C`、`+50` |
| `0050C120`、`0050C2E0` | `0050C190`、`0050C4D0` | `8080B4B5` | `143EBEE90` | 玩家 identity 槽及原 namespace 表 |

`83C90` 在配置 `+4EC == 811C9DC5` 时跳过关联；`D84290` 分别检查 `+4C/+50`，各自等于空 namespace 时跳过对应方向的关联。它们的非空配置可以建立 actor namespace 关系，但原通用函数存在并不证明这两把弓实际实例化了这些组件。

本轮在两把弓现有 `source/raw` 全部 398 个记录中，要求 resource owner 相同、runtime schema 精确相同、另一端 backlink 精确回指，查找三类 reciprocal 组件记录，命中 **0**。因此没有可读取并归属于这两把弓的 `+4E8/+4EC` 或 `+4C/+50` 配置值；具体 definition schema 也仍不能据实例配对确定。不得用相邻 schema 号、相近 payload 大小或另一个武器的同 hash 代替这一步。

这仅限定当前已导闭包。尚未执行原受保护游戏的实际 actor factory，所以不推论原游戏运行时不存在该类关联或缺失输入恒为零。

## 十二个 identity 槽是玩家桥

当前原表 RVA `0289A460` 的十二个值，逐项精确等于同版本 FNV 对 `player_0` 到 `player_11` 的计算结果：

| 槽 | namespace |
| --- | --- |
| 0 | `A506E863` |
| 1 | `A506E862` |
| 2 | `A506E861` |
| 3 | `A506E860` |
| 4 | `A506E867` |
| 5 | `A506E866` |
| 6 | `A506E865` |
| 7 | `A506E864` |
| 8 | `A506E86B` |
| 9 | `A506E86A` |
| 10 | `2BDFD276` |
| 11 | `2BDFD277` |

`0050C4D0` 枚举原全局玩家 pool；`0050C190` 从 runtime `+30` 开始、步长 16 的 identity 槽调用原 `01611E00`，取得对应 player record，再读取 `+78` 的 actor handle。`0050C120/2E0` 根据匹配槽选择上述 `player_i` namespace，调用 `000DAB10`。

只有 identity 未匹配这十二槽时，才选 `811C9DC5` fallback。正常玩家槽全部是具名 `player_i`，且表中没有 `811C9DC5`。因此这条桥不是武器的十二个部件、perk 或材质槽，不能将其视为本枪默认 namespace 的已恢复 provider。

## default 与原动态关联的边界

- `811C9DC5` 是空字符串 namespace；`5F6317D5` 才是 `parent`。原 graph 的 import 表不能统一按“父对象参数”解释。
- `000DAB10` 使用调用者传入的两个实际 actor handle 和 namespace 建立关联；反向 namespace 为 `811C9DC5` 时跳过反向登记。
- `006E87F0`、`0066279F` 这些原创建调用使用具名 `creator`（`D004E927`）配空反向 namespace。创建了投射物/附属 actor 不等于它会自动发布主枪默认 namespace 的 `DC11C6CF/3592477A`。
- 同 actor peer graph、已验证第一人称 actor graph 和原 loader 范围的既有排除证据仍见 `BOW_DEFAULT_NAMESPACE_OWNER_AUDIT_2026-10-09.md`；本轮没有重复同区域 hash 负扫。

尚缺的是：这两把弓运行中将额外 gameplay/perk/网络组件连到具体消费 actor 的实际 factory/namespace 关联，以及该组件对精确 export hash 的发布记录。原 typed binder 现在已锁住 runtime 类，但还没有落到当前弓的实例配置，因此这两个输入保持“未恢复”，不能报为 BOW-03 全部完成。

本轮仅新增静态审查脚本、报告和本文；未运行 MC/Gradle，未修改共享 Java、转换资源或已验收弓动画。静态审查通过不代表原游戏动态工厂或像素表现通过。
