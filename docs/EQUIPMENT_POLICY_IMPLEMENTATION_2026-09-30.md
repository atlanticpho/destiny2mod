# 占位装备与附魔实施记录

日期：2026-09-30。依据 `GHOST_AND_EQUIPMENT_DESIGN_GUIDE_2026-09-29.md` 已确认范围实施。

## 结果

- 删除 `destiny_gun`、`destiny_helmet`、`destiny_chestplate`、`destiny_leggings`、`destiny_boots`、`destiny_class_item` 六个物品注册及对应 item model、语言项、旧占位护甲类。无旧档迁移。
- 保留实际武器、Techsec、职业套装、亚克兴战争钻机及弹丸实体。创造栏图标改为正式 Sweet Business。
- `GunItemBuilder` 按精确 gunId 对应正式物品，未知 ID 报错，取消默认占位回退；补齐 Sweet Business、Mindbender 的创建器映射。
- 随机生成器保留。武器使用原正式枪械池；非异域护甲使用 Techsec 的正式五槽、六维、Tier 与玩家职业，保持物品固定稀有度，不伪造白绿蓝 Techsec。光等奖励档位沿用原有权重。通用生成池新增护手，移除 D2 靴子；原版／外部靴子不受影响。
- 异域护甲只生成当前已有的泰坦胸甲亚克兴战争钻机；不存在的槽位／职业组合返回空，命令明确提示。更多套装掉落池与权重不在本轮扩展。
- D2 枪械拒绝附魔台／铁砧／适用性查询、ItemStack.set、EnchantmentHelper、组件 patch/map 合并、物品数据加载的 MC 附魔。仅处理附魔和存储附魔两个组件，保留其他武器状态。
- 护甲整备页增加只读“附魔”页，支持分页及原样返回装备模组。显示真实附魔和等级，不额外应用效果或扣费。

## 未定规则

护甲附魔允许列表、部位、等级、成本、耐久维修、保护系与 D2 减伤模组均未变更。现存 MC 护甲与保护效果保留，不代表默认批准全部保护附魔。原版／第三方装备仍遵循其原本规则。任意第三方直接修改底层内部存储而不经过标准 API 不在验证范围内；正常枪械附魔等级查询仍返回零。

## 验证

- `runEquipmentPolicyGameTest -PgameTests`：4 组全部通过。真实注册表检查六项消失；全部创建器映射正确；五槽三职业生成；靴子／无效异域拒绝；武器 set/helper/patch/map/NBT 附魔拦截；生存和创造铁砧拒绝；原版剑和护甲正常附魔；D2 护甲附魔存档与其他数据保留。
- `runEquipmentPolicySmoke -PgameTests`：客户端通过。服务端实际护甲附魔同步、查看与模组页往返、查看不改变装备、GUI Scale 2/3。两张截图已检查，无文字重叠。
- 日志：`build/equipment-policy-tests.log`、`build/equipment-policy-client.log`。
- 截图：`build/ghost-client-smoke/screenshots/equipment-enchantments.png`、`equipment-enchantments-compact.png`。测试附魔通过测试夹具写入，仅用于显示与持久化检查。
- 正式 `build` 和 JAR 资源检查结果记录在 `build/equipment-policy-build.log`、`build/equipment-policy-artifact.json`；正式 JAR 不包含 gameTest 类或测试资源。

未针对所有第三方附魔 MOD 做联合验收。未改动或测试保护数值平衡、新耐久规则和装备分解经济。
