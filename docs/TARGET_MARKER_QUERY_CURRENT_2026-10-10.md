# 当前原始目标标记 query / resource / consumer

当前 Steam build 25753312，冻结 native image SHA 为 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`。以下是原始共享 player action 链的已证实结果，不能直接称为明日之眼锁定特效已还原。

## 非空资源输入

原 `80803383` action 的 method 12 是 `429130`。`1867670` 先将 runtime `+0x1050` 参数记录的四个 typed16 清空；因此这些 slot 初始为空不意味着没有原资源。随后 `B040C0` 通过继承自 `80802E05` 的 `D5C42F5B` query 接口变更参数记录。

当前 entity `80C2E79F` 的实际 binding：

```text
80C39E33 configuration property 0x4900 (80809A9F)
  → 80C2E79B property 0xDC8 (80803883)
    → accessor 80C36A9F
      → original 80803832 selector 2 / 3
        → 2C5590 / 2C5B90
          → 16CAFF0
            → 80803386 selector 1 / 17F3560
```

`80C2E79B` 当前有 20 行原 modifier。第 19 行的 action key 为 `863AFAA0`，modifier 为 `80803390`，配置 offset `0x1D98`，其中 `+0x18` 的 typed16 为：

```text
FFFFFFFF 00000000 1E38A9CCE5B30000
```

此处是原 Hash64 reference，并非空值。当前 Hash64Map 解析为 entity `80C2E9FC`。原 `17F3560` 的 `80803390` 分支将其拷贝到 query record `+0x48`，对应 action runtime `+0x1098`；`4D4520` 将第三个 typed16 写到 tracker `+0xAC0`。`4D1D60` 优先使用此 override，再回退 configuration `+0x280`。

原 target spawn 链 `160E8E0 → CD2DC0 → CCFB00 → CD25F0 → CD2620 / 561970 → 636F30 → 0D92C0` 的 create params `+0x20` 是目标实体句柄，`+0x38` 是 owner 句柄；不能把 owner 和目标空间父级混用。

## 标记消费

`80C2E9FC` 当前包含：

- `80C3A256`，原 sequence `80808179`，一个起点为 0 的 group 和一个 `80803247` work。
- `80C3B8AF`，native `808032C9` / definition `808032CA`。原接口 `80C3B8AE` selector 1 → `1828260`。

`1828260` 写入原目标关联消息（正式 schema `80802E1A`），保存目标/owner 句柄、位置和原 key。key 来自当前配置 `0x108 + 0x70 = 0x178`，值为 **`C966A857`**。`144D550` 是多种组件共用的 getter，尚不能据此将它称作 world-marker/HUD 系统；key 的样式、通道语义也尚未证明。这条已证实的路径是 target entity → 目标关联消息，不是从准星图形形状猜出来的粒子贴图。

当前 Charm 原词表精确命中 **`marked_target`**，独立重算 `FNV1_32('marked_target') = C966A857`。这证明 key 名称，不证明其最终渲染消费者、纹理或明日之眼实际选择。

## 当前 authored ability 配置

`80C0D76F` 正式 class 为 `sandbox.sandbox_configuration.c_sandbox_configuration_definition`。必须按 body 前的 schema 判断：definition body 是 `0xD8` / `80C0D76D`，instance body 是 `0xB0` / `80C0D76E`。不能将 header 内指向 instance 的 `0xB0` 当作 definition 来读。

原 `abilities` 字段是 definition `+16`，在文件 `0xE8`，具有 **109 行** `80802F9A` 原配置，不是编译程序常量区。第 74 行原八字节 key 为 `0bcaa5bd89fbb323`，其 `+8` modifier 数组确实包含 `8136C08E, 8626D0F0, 237ACD7B, 68EE13F9, 863AFAA0, BEF8CFC2`。此八字节 key 的完整类型语义尚未证明，不能仅凭外观给它命名。

`80C0D775` 正式 class 为 `players.player_datum.c_player_datum_definition`，其 `abilities_configuration +40` 正式引用 `80C0D76F / 80802091 / 0xE8`。这闭合了全局 player 默认配置的归属，但不证明明日之眼运行时选择第 74 行。其四个 `BDA5CA0B` 命中均严格位于 `preset_debug_builds` 的 90 行数据内，也不能当作明日之眼选择证明。上述结构、schema-before-body、109 行数组和 debug 范围均已纳入可复跑 audit。

## 明日之眼自己的默认 target entity（更正）

当前 `80CED584` SHA `82ea2a3344061e59107fe282d8821408687b59886017631022597ec64db6a60e`，definition body 由原 outer pointer 和 body 前 schema 确认为 `0x13C8 / 80802B5F`；其 header 与 runtime `0xC0 / 80802B63` 互指。**definition `+0x280` 并非空值**：文件 `0x1648` 的 typed16 是 `FFFFFFFF 00000000 03BCE2EE48840000`。此前将这个字段记为空的结论撤销。

当前 Hash64Map 解析 `03BCE2EE48840000 → 80CEEBC2`，原实体仅 owned component `80CEDCE6`。后者 definition 是 `80809597 @0x788`，runtime 是 `808095B1 @0x560`。这是原脚本组件，不能当成已实现的 particle/model sequence。

原 `4D1D60` 优先使用 runtime `+0xAC0` override，override 为空时读取上述原 default。因此 **共享 `863AFAA0` action 的选择未解，不再是明日之眼 own default FX 的阻塞**；它只限制是否可安装共享 override 候选。

原消息 queue `1454740 → 1452CB0 → DBB40 → DBA80 / 16778C0` 按 message type name 查 entity receiver。当前明日之眼实体 `80CED589` 原 hash table `27E3954E` 的索引为 63，正式 receiver 指向 `80CED584` property `0x1950`、accessor `80A6D538`、`80802B63 selector 6 → 4D2F30`。必须按这个实际索引取 accessor，不能误取紧邻的 `80A6D539 / selector 7`；后者读取另一种较大的消息。

原 `4D2F30` 比较 message `+0xC` 与 configuration `+0x1A4`，当前原值就是 `C966A857`，并实际读取 message `+0x10` 原位置。这里分别证明了明日之眼自己的 default 和它可接收 marker 消息的 receiver；**不证明 own default `80CEDCE6` 产生了这个消息**。receiver 将位置交给原事件调用 `18728B0 / 128220`，不能直接称其为最后的图形绘制。

当前 own default 的 `808095B1` 是 namespace 通道计算/发布组件。其当前 graph 为 `9051B4CA = float4(1)`，local namespace 为默认 `811C9DC5`，无已识别的 parent/external/forward property、shader、texture 或 geometry 引用。因此它不是已解出的粒子 emitter；这也不等于目标无锁定图形，图形可由外部通用 consumer 消费状态。

## 原持久目标列表的实际发布

另一条更直接的原目标位置链是 `80802B63` tick `4D3940 → 4D3EB0`。后者读取 tracker `+0x5C0` 的目标数量和 `+0x5C8` 开始的持久列表（每项 `0x40` 字节），从每项 `+0x10` 取两个 float4 及其后的 qword，带上目标句柄调用 `1825E80`。

下游 owner 由 `7E2B40 → 55EC30 → 56D900` 找到，实际地址为原 global `3350150 + localIndex × 0xBC30`。reader 增加这个 owner `+0x5AC0` 的数量，记录写入 `+0x5AD0` 起始、每项 `0x270` 字节的数组。`1825E80` 写 target handle 到记录 `+0`，以 `2343A0` 或 `1453EA0` 得到原 anchor 并写记录 `+0x10`，同时写参数 `+0x6C / +0x1BF` 和状态字段。

这是已确认的 **原目标记录 → 目标句柄/位置发布数组**，尚未确认读取这个数组并选择最终图元、纹理、材质和投影的图形 consumer。`1825E80` 没有被完整执行，不能把字段写入检查称作实际原游戏或 MOD 绘制验收。下一轮从这个数组的实际 reader 继续；不再把共享 action key 选择或空 default 当作阻塞。

## 可复跑证明和未关闭边界

工具 `tools/weapon_pipeline/audit_target_marker_query_current.py`；输出 `build/ntte-current-20261010/eyes-target-fx-source/current-target-marker-query.json`。它核验当前包版本、source/native SHA、正式类型身份、原 entity binding、20 行 modifier、Hash64Map、实体 component ownership 和原方法注册，并执行原指令的两段 typed16 拷贝。

复制 fixture 没有替换 copier 的 stub，但从已经选中 `80803390` 分支的位置开始执行；它不证明运行时选择了该分支。完整游戏 scheduling、GPU、最终 HUD 图形均未由此 fixture 验证。

`tools/weapon_pipeline/audit_eyes_default_marker_current.py` 输出 `build/ntte-current-20261010/eyes-default-target-fx/current-default-marker.json`，核验当前 own default、原 Hash64Map、实体 ownership、receiver 索引/接口/方法注册，逐条核验上述原列表 reader/writer 指令，并执行 3 组原 default/override 选择指令（无 copier/callee stub）。这仍不执行完整 spawn、列表 writer、游戏调度或 GPU。

当前真正剩余边界是 **原 local-player 目标发布数组 `+0x5AC0 / +0x5AD0` 的最终图形 reader、材质和投影消费**；own default namespace 与它的实际消费关系也尚未闭合。共享 override 的 `863AFAA0` 选择仍未解，但不是 own default 原资源转换的阻塞。不能把已闭合的原默认资源、消息 receiver、数据数组或 key 名称写成明日之眼敌方锁定特效已经交付。本轮没有修改这部分生产渲染。
