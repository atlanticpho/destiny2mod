# 移动物品栏中的手持武器导致客户端崩溃

## 原因与证据

用户测试实例的 `crash-2026-10-06_11.26.13-client.txt` 报告 `Ticking entity`。异常链为：

```
GunAnimationStateMachineDriver.tick:58
AnimationStateMachine.trigger
NativeSourceStateMachine.MainState.transition:328
NativeSourceStateMachine.play:197
IGun.getIGunOrNull(stack).getGunId(stack) -> NullPointerException
```

`GunAnimationStateContext` 持有菜单槽位中可变的 `ItemStack`。整个物品被取到鼠标光标上时，原引用可能已被减到 count=0；此时 `getItem()` 返回空气，`IGun.getIGunOrNull` 返回 null。动画驱动在玩家 `aiStep` 尾部检测到主手离枪，仍直接向旧状态机发送 `put_away`。输入处理器在 `ClientTick.Post` 才运行，无法提前修复这个上下文。

同实例的 `crash-2026-10-06_01.26.03-client.txt` 也有同一异常链，旧版代码对应 `play:128`、`tick:58`。这不是本次枪械材质变更引起的渲染异常。

另查到共同生命周期问题：切枪检测调用 `draw(previousGunItem)` 时传的是新主手物品，未传保存的上一把枪快照；同型号同槽位替换不同武器实例也不会被识别。

## 修复

- 收枪动作统一由 `LocalPlayerDraw` 使用上一把武器的完整快照执行。动画 tick 驱动先结束旧装备状态、清除旧轨道，不再对已失效的物品引用合成收枪事件。
- 装备判定同时比较枪械资源、快捷栏槽位和 `WEAPON_INSTANCE_ID`。重新装备已退出的状态机时重新初始化。
- 同一显示资源共享控制器的两把枪切换时，直接绑定并拔出新实例，避免保留渲染把新上下文反复覆盖成旧实例。
- 取消离手后的延迟拔枪任务；执行回调前验证玩家、槽位、武器实例、上下文和初始化状态。
- 原版动画状态机对空堆叠加入口防护；动画上下文切到非枪时清除旧显示、枪械数据和 NBT 派生引用。玩家对象更换时解除旧状态机缓存。

## 验证

Java 编译通过。使用 NeoForge 21.1.233 / Minecraft 1.21.1 真实客户端、集成服务器和真实物品栏点击执行两轮回归：

- 常规与 MOD 物品栏页面：24 个场景、2355 个断言、1155 个实体 tick、3209 个渲染帧，全部通过。
- 瞄准中移动专项：4 个场景（含初始稳定姿态）、466 个断言、267 个实体 tick、794 个渲染帧，全部通过。
- 合计覆盖 27 个不同场景。包含 PICKUP / QUICK_MOVE / SWAP、同型号不同实例、异型号、普通物品、刀剑、换弹 / 拔枪 / 瞄准过程中移出主手，以及 `GuardianInventoryScreen` 页面实际鼠标点击。每个场景都核对集成服务器的库存和鼠标携带物同步。
- 动画断言检查旧状态机退出、仅允许旧快照的原版收枪、新实例上下文正确、原版拔枪 / idle / ADS / 换弹选择正确，并确认动画时钟实际运行。

结果：`build/inventory-weapon-crash-20261006/inventory-24-scenarios.json` 和 `inventory-ads-scenarios.json`。测试文件属于 `src/gameTest`，不进入发布 JAR。

`gradlew --no-daemon build` 通过，包括 `verifyGunDataParity`。发布 JAR 已确认不含 `gametest` 测试类。

安装到 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`，原 JAR 已备份到同版本目录的 `backups/destiny2mod-before-inventory-crash-fix-20261006-aca13d6e70b3.jar`。构建与已安装文件 SHA-256 一致：

```
de0350e8c9da0618a337b1d01702863cb131098678e7c0e4c3875914d624a2c0
```

文件大小 931782094 字节，安装时间 `2026-10-06T18:43:21.6005475Z`。安装记录见 `build/inventory-weapon-crash-20261006/install-receipt.json`。需要重新启动用户的游戏实例加载新 JAR；本轮没有修改用户存档。
