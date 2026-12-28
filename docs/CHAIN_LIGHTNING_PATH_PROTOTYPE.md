# 连锁闪电视觉路径协议

`ChainLightningPathPacket(casterId, serverTime, origin, hitPoints)` 只传可视化数据。
`ArcClassAbilities.chainLightning` 在原来的伤害循环中采集主目标中心与后续目标中心，
保持原命中顺序，循环和原音效完成后发送一次。未命中主目标时不发送。
寻敌、伤害、击退、增幅判断、命中顺序和已有 `ArcVisualPacket` 特效均保留。

## 字段与界限

| 字段 | 含义 |
| --- | --- |
| `casterId` | 施法玩家实体 ID |
| `serverTime` | 本次连锁伤害释放的服务端 game time |
| `origin` | 既有服务端 hand 坐标：眼睛位置 + 朝向 × 1.1，再向下 0.15 格 |
| `hitPoints` | 主目标及实际遍历到的次级目标中心，按命中顺序排列，1–5 个 |
| `duration()` | 固定 10 tick；不作为可变字段编码 |

`ChainLightningPathRules` 检查坐标有限、各轴绝对值不超过 3000 万、
第一个中心距释放 origin 不超过 8 格、相邻中心不超过 6.1 格。
这仅是视觉数据界限，不参与技能命中判定。极大实体的中心如果越界，仅跳过新增视觉包。

构造器将列表复制为不可变列表；解码器在分配目标数组前拒绝 0、负数或超过 5 的数量，
拒绝非法坐标、距离及截断内容。编码顺序为 ID、时间、origin、数量、各目标位置；
有效包最多 160 字节。

## 兼容与客户端接入

- 类型：`destiny2mod:chain_lightning_path`，注册到既有 optional registrar。
- 只向同世界、距离释放 origin 小于 64 格且
  `observer.connection.hasChannel(ChainLightningPathPacket.TYPE)` 的观察者发送。
- 该 API 已核实本地 NeoForge 21.1.233 的
  `ICommonPacketListener.hasChannel(CustomPacketPayload.Type<?>)` 源码，表示此连接已协商允许该 payload。
  不支持新增类型的旧客户端继续收到原来的特效包。
- 主线程入口：`client.effects.SkillVfxPrototypes.receive(ChainLightningPathPacket)`。
  客户端负责开关、时间过期判断及渲染，服务端无需知道视觉验证开关。

## 回归测试

构建后运行：

```text
python tools/tests/run_animation_system_checks.py ChainLightningPathPacketChecks
```

覆盖实际 codec 的 1–5 点回环、元数据边界、顺序保持、160 字节上限、非法数量在读点前拒绝、
非有限与超界坐标、过长线段、不可变副本、空列表以及每一个字节处的截断。
联网协商和最终画面仍需游戏内验证。
