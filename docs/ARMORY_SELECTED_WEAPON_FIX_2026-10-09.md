# 角色九宫格交换与选中武器着色器

## 已确认原因

- `SourceExpandedPerks.tick` 每个 tick 更新所有携带武器的 `PERK_ACTIVE.batch_x_now`。角色页面的旧服务端快照与被替换武器相比因此必然产生差异。
- `ArmoryService` 原先对装备交换的目标使用完整组件比较。空目标没有运行状态，能成功；已占用目标经过 tick 后被判为变化。这解释了三槽均有武器时九宫格不能换枪，而护甲仍可交换。
- 武器详情已经拥有真实的 `sourceKey`，但原着色器按钮要求 UUID 等于主手，外观页、网络包和服务均重新读取主手，丢掉所选实例的来源。

## 本次实现

1. `equip` 的源与目标比较仅排除易变的 `PERK_ACTIVE`，继续比较物品类型、数量、UUID、弹药、候选 perk、选中项、成长、锁定、着色器以及其余组件。交换使用当前 live stack 的副本写回原来源：库存到库存保留最新运行状态；reserve/vault 按既有持久化合同保存全部永久组件，不保存 network-only 临时 buff。保留原分组和 0/1/2 槽规则。
2. 武器详情向外观页传递 `sourceKey` 与真实实例供应器。外观页预览、关闭条件、当前染色与应用都读取该来源，不再将非主手武器退回主手处理。
3. `SkinRequestPacket` 增加来源键和一次性快照 token，服务端沿既有 Armory 事务验证来源、当前 UUID、永久组件、容器状态和保险库权限，写回 `i#`、`r#` 或 `v#`。
4. 保留原两参数请求构造供主手命令使用；没有选中来源的命令仍精确校验主手 UUID。蓝色、紫色可染色的品质规则保持不变，perk 切换逻辑未修改。

## 验证范围

- `ArmoryPerkSnapshotTests` 新覆盖三槽已满且目标运行状态变化的交换、源与目标均变化的背包交换、永久目标组件变化仍拒绝。原来要求目标运行状态变化必须阻止交换的断言已替换，理由是它会拒绝正常游戏 tick。
- `SelectedWeaponShaderTests` 覆盖非主手库存与随身/保险库来源持久化、无关主手保留、单次 token、错误 UUID、弹药变化、品质/容器限制，以及网络包往返。
- `SelectedWeaponClientSmoke` 使用真实角色页九宫格点击与实际外观页长按操作，测试全满三槽交换和 `i9`、`r0` 两个非主手实例染色。开关为 `destiny2mod.selectedWeaponClientSmoke=true`；输出 `selected-weapon-client-acceptance.json` 与截图。
- 静态检查：所涉文件 `git diff --check` 无空白错误。
- 此文档创建时尚未执行编译、GameTest、实际客户端验收；其结果应以本轮主任务随后生成的回执为准。

## 实机测试发现的来源初始化时间窗

首次 UI 实机测试在交换成功后失败于测试自己的永久组件比较。失败当时 `2026-10-09 22:10:32` 的玩家存档显示 `selected-nine-grid-weapon`（UUID `7ee36842-f241-4edc-b5ae-1220d631e04d`）已在槽 0，弹药 1、备弹 29、候选/选中 perk、名称均正确；与测试初始化快照相比，增加了 `weapon_source=destiny2mod:legacy`。原主手也完整回到 `r0`，并带有相同的来源初始化。原始存档组件已保存为 `build/user-feedback-20261009/selected-ui-failure-actual-components.json`。测试没有放宽比较：它现在预置独立测试来源，在取预期快照前使永久组件完整，并在失败时输出完整 expected/actual SNBT。

同时检查到真实时间窗：首次从 reserve 装备到当前选中的槽位，事务原先先发布快照，下一次 `GunItem.inventoryTick` 才自动补来源，导致紧接的第一次 perk/着色器请求被严格 CAS 拒绝并要求刷新。现将原有的一次性来源初始化提取为 `GunItem.initializeSelectedProvenance`；装备事务在源、目标完整通过 CAS 后，对即将进入当前选中槽位的新副本调用同一入口，再分配和发布快照。未选中的装备槽不触发初始化，已有来源不改写，所有永久组件仍受原 CAS 保护。

服务端新增两项测试：首次装备后的真实 `inventoryTick` 不使快照失效且第一条着色器请求立即成功；非选中槽保留未初始化状态。原有拒绝测试增加了来源被外部改动后必须拒绝，防止把此修复误写成忽略来源组件。

后续真实测试又确认两处 fixture 预期不符合现有合同，均未通过放宽生产校验处理：

- 第二个装备槽原测试由注册顺序选到了旧 `sunshot_gun` alias。真实 `GunItem.inventoryTick` 按既有迁移规则将其改为 `weapon_2907129557_gun`，组件不变；UI fixture 现直接创建当前生成版烈日弹丸，其他自动选枪也排除两个已退役 alias。
- reserve 交换测试原先要求 `PERK_ACTIVE` 临时运行状态随 `ItemStack.save` 持久化，但该组件只有 network codec，没有 persistent codec。测试现完整比较真实 save/parse 预期与实际 `r7` 回写，另完整比较所有永久组件，明确断言临时 buff 不持久化。库存到库存交换仍要求原始 live telemetry 完整保留。
