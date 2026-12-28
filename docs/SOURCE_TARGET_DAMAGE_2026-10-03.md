# PvE / PvP 原资源伤害与 MC 换算

## 当前结论

**用户已停止原版 PvE/PvP 最终伤害公式解码，改用稀有度转换规则。** 以下原生公式研究保留为历史记录，不再阻塞具有可靠原始基数的武器导出。

## 生效规则：稀有度转换

`MC 基础伤害 = 已绑定原资源 damage_per_bullet_column × 稀有度倍率`。

| 用户名称 | API tier | 项目注册名称 | 倍率 |
| --- | --- | --- | --- |
| basic（白） | 2 | COMMON | 0.1 |
| common（绿） | 3 | UNCOMMON | 0.2 |
| rare | 4 | RARE | 0.3 |
| legendary | 5 | LEGENDARY | 0.5 |
| exotic | 6 | EXOTIC | 0.7 |

- 用户另行确认：没有可靠原始基数的武器先保留现有伤害，得到基数后再套用倍率。不能把现有 MC 临时伤害冒充原资源再缩小一次。
- PvE/PvP 使用同一基础转换政策；已有防护、光等、perk、距离和目标响应机制继续在运行时处理。该规则不是原版最终 PvE/PvP 公式。
- 有原始 precision scalar 时使用该倍率；没有时保留原有精确命中倍率并在报告中标明。稀有度倍率只烘焙进基础伤害一次，不再次乘到精确倍率上。
- `rarity_damage.py` 接入通用导出；每次从原资源值重新计算，因此重导出不累乘。启用这套转换的条目不同时安装旧的可选 `target_damage` profile。
- 已更新 9 把武器、10 个安装条目（包含烈日弹丸旧 ID），共同步 38 个安装/转换/报告文件。烈日弹丸 42 × 0.7 = 29.4；绿装 140 手炮 44.5 × 0.2 = 8.9。
- 本次保留原值：`mountaintop`、`weapon_1946491241`、`weapon_3246523829` 缺少已绑定的榴弹原始基数及直击/爆炸拆分；`mindbendersambition`、`sweetbusiness` 缺少现有源关联。烈日弹丸旧 ID 的专属灼烧/连锁爆炸仍是既有独立 MC 规则，本次仅转换其可追溯的子弹基础伤害。
- 14 项 Python 测试通过，覆盖五档倍率、重复导出、精确倍率、缺少基数、非法值、导出入口接线及现有真实武器源表。完整 build 通过，JAR 内 30 份枪械数据逐字节验证通过；新版已部署到测试版本 mods 目录，SHA256 为 `0afd903eb4e6fcc354a8c1fe793796e2e81888e90206d7b4ad0d2094fe8e8c5f`。未做客户端实战伤害验收。

安装清单和逐文件备份：`build/rarity-damage-20261003/installation.json`。批量同步入口：`tools/weapon_pipeline/install_rarity_damage.py`。

## 进一步反查：组件身份与序列引用

- 反查 9 个 `80803F70` 资源自身的引用，得到 18 个文件、42 处命中。其中 **18 处是同一资源的 definition / instance 相互标识**：`80803F70` 与 `80803F6F` 保存自身 tag、配对类型和文件内绝对偏移。这些不是外部调用，不能计入伤害消费路径。
- 剩余 **24 处引用来自 9 个 `80808179` 动作序列组件**。4 处精确对应序列数组中的 `80803F2F` 节点 `+0x30`；20 处对应独立 `80803F33` 嵌套记录的 `+8` 引用。后者未证明从哪个序列节点进入，工具不采用“最近的前置节点”进行归属。
- 这些结果只证明资源拥有关系。尚不能把 `80803F70` 命名为目标响应计算器，也不能仅凭其被动作序列引用就断言它不会参与伤害计算。前次报告中的“消费端”应按这个限制理解。
- 新增通用只读工具 `source_damage_owners.py`，校验原始字节、配对标识、类型和字段位置，并保存原文件 SHA256。新增 4 项测试通过，其中包含这批真实原资源的集成校验。
- 检查了本地最新 `destiny2.exe`：静态 `.text` 内容呈高熵且未找到 `80802C1E` 明文类型值，**尚未定位到可执行的实际伤害处理函数**。高熵本身不等于已证明加密方式。已有旧版离线恢复镜像与 Sundial 注释使用的二进制 SHA256 不同，不能直接套用注释中的函数地址。
- 因此当前剩余缺口仍是：实际伤害处理函数、目标分类分支、精确/直击/爆炸组合及力量/活动修正。这一轮没有解出这些公式，没有生成原版伤害 profile，也没有重建或替换游戏 JAR。

本轮证据：`build/source-target-damage/consumer_ownership.json`、`consumer-owners/reference_search.json`、`latest_image_sections.json`。

```powershell
python tools/weapon_pipeline/source_damage_owners.py --references build/source-target-damage/consumer-owners/reference_search.json --raw build/source-target-damage/consumer-owners/raw --targets-raw build/source-target-damage/references/raw --output build/source-target-damage/consumer_ownership.json
```

## 后续实质修正：标签布局与消费端输入

- 修复 `source_gameplay.damage_owner` 的数组步长：`80809787` 为 **32 字节元素**，包含标签 hash 及关联注册表；原先按 4 字节读取，多标签会被误读成零值。单标签的烈日弹丸恰好没有触发此错误。新增多标签回归用例专门覆盖该缺陷。
- 新增 `source_damage_labels.py`：解码 4 个注册表的 425 个原子标签、35 个标签组；组记录为 60 字节（4 字节 hash + 56 字节位集），编译标签位集本身为 **56 字节**。不将相邻字段计入位集。
- 9 个 `80803F70` 组件的 `+0x88` 声明数组，均能按各自注册表还原为 `+0x24` 的原始位集，逐位一致。这是源文件之间的验证，未使用实测伤害。
- `+0x98` 第二声明数组对应 `+0x60` 的编译索引数组。8 个组件包含组标签 `BC29AEE1`：其原始组位集展开为索引 85、86，但第二数组中的对应存储值为 0。**该组的索引编码尚未解释，不能把 0 当作原子标签 0，亦不能直接把第二列表命名为排除条件。** 工具返回 `partially_verified` 并保留原始值；另一组件的空第二列表可以完整核对。
- `DA448BC9` 对应 `hand cannon`：本地旧版原生标签词表给出该名称，FNV-1 重算与最新资源 hash 完全一致。它是武器类别标签，不是烈日弹丸的唯一标识。此前 142 个 hash 命中不能全部当成该枪的伤害计算路径。
- 原始处理接口 `80A6DC70` 已导出并解析 `80809B23 / 80809B25` 描述：definition interface=`80803F67`，instance interface=`80803F66`，owner schema=`80802C1E`，selector=`0x38`。保留 selector 原值，尚未证明它对应的方法或偏移含义；此描述没有给出最终伤害公式。原文件 SHA256：`0f7300c8b6ce17378dfa33a40b2326af9656433d5814766856d2a9402ef1fb9e`。
- 已将注册表与接口描述的依赖提取接入通用 `ensure_source`，后续导出自动处理，未按枪名添加模板。对现有 13 把武器重跑：12 份具名伤害声明校验通过（6 份单标签、6 份空标签）；`2060863616` 未发现该具名声明，仍作为未覆盖项，不借用其他枪的数据。
- 22 项 Python 测试通过。同步修正一个旧的 HUD 单元测试夹具，使其隔离与该测试无关的共享输入依赖；没有改 HUD 运行代码。此次仅修改提取/解码工具，未重建或替换游戏 JAR。

证据：`build/source-target-damage/weapon_label_bindings.json`、`native_damage_audit.json`、`label_decoding_verification.json`、`accessors/raw/80A6DC70.bin`。各武器源目录也保存了 `source/damage_label_decode.json`。

用户确认的约束：保留现有 MC 血量体系，所有武器和目标共用一个换算单位；伤害只能来自原始资源解码，不使用实测表补齐。统一换算的具体数值尚未确定，代码没有默认填入 0.1 或其他猜测值。

## 原资源证据与缺口

- 武器翻译表读出的烈日弹丸伤害列为 42、precision scalar 为 1.85；普通 140 手炮伤害列为 44.5。这些是输入列，尚不能标注为最终 PvE 或 PvP 伤害。
- `damage_labels_spec` 的类型声明、成员偏移、标签数组，以及 `damage_propagate_in_handler_interface` 的 owner backlink / accessor 已可读。这证明武器提供了伤害标签和处理接口，不证明目标最终响应公式。
- 针对烈日弹丸标签 `DA448BC9`，本地 package 搜索检查了 654081 个资源，142 个资源包含该值。其中 4 个是 `808097A2` 标签注册表、56 个是 `80809B06` 组件，其余 82 个仍只确认字节命中。
- 标签注册表 `80A682F0`、`80C3A713`、`80CEA5F8`、`80E12C98` 的第一数组能按序列化指针和类型 `80800070` 解码；包含 425 个标签，目标标签在索引 90。**90 是数组序号，不是伤害倍率。** 后续已对上上述 9 个组件的第一位集；不代表其过滤运算或数值响应已经解出。
- 消费端包含 `80803F70`、`8080B11F` 等原生组件和 `8080B835` 编译程序。目前未确认它们如何按玩家/敌人类别选择系数、如何组合精确伤害与直击/爆炸，以及如何应用原版活动/力量缩放。能读取文件不等于已解码这些字段和运算。

可复现审计工具：`tools/weapon_pipeline/source_damage_audit.py`。

```powershell
python tools/weapon_pipeline/source_damage_audit.py --references build/source-target-damage/references/reference_search.json --raw build/source-target-damage/references/raw --label DA448BC9 --output build/source-target-damage/native_damage_audit.json
```

输出逐项保存 package、资源 hash、SHA256、引用偏移和可验证类型。`runtime_installable` 固定为 false；不把原始字节命中当作已验证调用关系，不写入枪包数据。

## 本轮运行接口

- 可选 `GunData.target_damage` 包含 player / minor / major / ultra / boss 五种目标的 body、precision、blast 响应。precision 为绝对精确伤害，不再次乘旧的爆头倍率。
- 单位来自全局 `entity_config.json` 的 `native_damage_mc_health_per_source_unit`。仅使用原资源伤害 profile 的枪才要求此项；缺失时报错，没有猜测回退值。当前没有安装该配置或任一实际武器 profile。
- `ShotContext` 在发射时保存 profile、基础直击/爆炸参考值、单位和已有的武器/光等快照。命中时不读取后来切换的武器。
- hitscan、子弹实体和榴弹实体接入相同的目标选择。已有 perk、弹丸分摊与距离衰减以相对修正保留；精确伤害与统一单位各应用一次。
- 榴弹逐受害者计算。直击和爆炸保持分离，最后一次 hurt；使用原资源 profile 时不再叠加旧的玩家直击 0.6 倍率。自伤比例仍属于现有 MC 策略，不能称作原版解码结果。
- 光等仍由现有服务端伤害事件处理，不烘焙进该 profile；这不代表现有 MC 光等曲线已等同原版。
- 无 profile 的枪完全沿用现有临时伤害。烈日弹丸专属爆炸/灼烧、原版活动曲线、其他目标免疫/弱点响应等尚未由此接口完成原资源解码。

该 profile 是运行数据结构，`provenance` 字符串本身不是来源证明。转换工具尚不会生成它；必须先有可核对的原资源字段和计算结果，才能启用自动安装。

## 验证

- Python：10 项通过（包含现有 9 把武器原表的集成校验，以及未解出的伤害不可覆盖现有值的保护）。
- 服务端 GameTest：7 项通过，覆盖玩家与全部敌人等级、修正/精确伤害、切枪快照、光等只计算一次、旧数据兼容、不可变反序列化/非法输入，以及同一枚榴弹的普通敌人直击和首领范围伤害。
- GameTest 的数值是明确标记的合成测试数据，仅在测试源码内，不进入发布枪包，不能作为原版伤害证据。
- 独立运行入口：`runTargetDamageGameTest -PgameTests`。
