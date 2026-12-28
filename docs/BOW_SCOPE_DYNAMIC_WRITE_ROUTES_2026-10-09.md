# BOW-03：DC／359 实际写槽路径

本次只沿当前映像 `E0710` 的实际 CALL 集合及两弓源闭包追查。没有接入推测的 draw、ADS 或 perk 值；BOW-03 仍开放，`dynamic_writer_recovered=false`。

已确认的 22 处直接写槽调用分为四组：

| 原调用归属 | 实际用途 | 对缇可 DC11C6CF／三一 3592477A 的结论 |
| --- | --- | --- |
| E08F0、E1480、E2370、E4150 | 复制、绑定发布、传播、解除已有 namespace provider | 不生成独立游戏输入；还缺同实例 provider 关联 |
| E2680 | 应用创建参数 | 初始化不是动态 writer |
| 40F8E0、411B40、177C990、177F090 | 经 177EA60 查找七个具名 attachment 槽 | 原始七键全部不命中两个目标槽 |
| BEF340 | 读取实际定义 +B0 的 hash，runtime +64 bit4 决定全1／0，E0800 查槽后 E0710 写值 | 写槽算法已明确，但两弓实际配置 owner 未恢复 |

177EA60 的七键由原 RIP 指令读取，依次为 `C2AA02EE / 860CE71F / E3D183F7 / D4786BF1 / D8187438 / 494979BE / 12944834`。对当前实际两张 scope graph 执行未修改的原 `E0800` 共 16 例：目标输入各自成功找到，七键各自均未找到。该测试仅验证实际 graph 的 key 查找，未伪造原游戏的 namespace association。

BEF340 的上游进一步缩到 `BEE8E0` 的 tick 与 `BEEDD0` 的事件／计时路径，二者通过 `1814540` 调用 writer。原定义 `+B4/+B8/+BC` 被用于计时，不能据此给 `+B0` 命名为 draw／ADS。当前两弓拥有的源闭包中，两个目标 hash 只出现于各自渲染定义及消费 graph；未找到能供上述 writer 使用的同实例定义。局部映像没有该 hash 字面值，不能扩大成“完整原游戏不存在”的结论。

创建参数来源也作了一处精确更正：`172C0C0` 的 RDX 来自 `17296B0` 入参 R9（`17296E0 mov r10,r9 → 1729BC0 mov rdx,r10 → 172C114 mov r15,rdx`），随后才读取 `+170/+174`。它不是 `10F1370` 返回的 runtime work 行。definition work 行为 24 字节，runtime work 行为 48 字节；原 helper 返回各自行内的 payload 指针，不能将行首的资源 handle 或邻近字节解释为参数 key。

可重跑入口为 `tools/weapon_pipeline/audit_bow_scope_live_write_routes_current.py`。证据在 `build/bow-gap-producers-20261009/scope-live-write-routes-current/report.json`，已通过 22 CALL 分类、7 槽键与 16 原查找案例；`live-input-next` 保存 BEF 上游的原反汇编。

最短缺口仍是实际 scope 同实例 namespace publisher／association，或实际 BEF／172C0C0 配置实例与目标 hash 的绑定。尚未恢复新的生产动态输入，本次没有关闭 BOW-03，也没有用初始化零值替代动态 writer。
