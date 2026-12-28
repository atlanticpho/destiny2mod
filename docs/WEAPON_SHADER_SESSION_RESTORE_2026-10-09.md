# 已安装着色器的存档会话恢复（2026-10-09）

## 根因核对与边界

`GUN_SKIN` 原注册已具备 `persistent(Codec.STRING)` 和网络同步。支持品级的武器初始化不会清除它；普通第一人称、第三人称、掉落物与检视均把当前 ItemStack 传入 `SourceOpaqueFallback → GunSkins`。打开着色器页本身没有重新写组件。因此本轮没有通过修改服务器选择、扩大允许品级或打开 UI 修复外观。

当前客户端请求状态存在三处确定缺陷：

1. `FAILED` 在同一资源 generation 永久拦截加载，启动或切换期间一次输入/上传失败可使正常渲染一直返回原厂。
2. 原 `PENDING.putIfAbsent` 不检查票据所属 generation。`ClientSkinManager.clear(base)` 已递增全局 generation，却没有清理票据；旧请求尚未完成时会挡住新代际的加载。
3. 登录/退出没有 skin 会话清理，失败、挂起与旧材质状态可跨存档会话保留。

以上是源码可复现的加载恢复缺陷。没有取得玩家出问题时的客户端请求日志，不能把其中某一条称作该现场已经实测确认的唯一触发原因；真正退出/重进存档验收必须另外执行。

## 已实施

- 新 `SkinLoadRequests` 用每次尝试的唯一身份票据管理 single-flight。跨 generation 可立即取得新票据；旧成功/失败回调不能移除或污染后来尝试。
- 失败采用 2000ms 有界重试，每 generation 每请求仅首次记录 warn；该间隔是客户端防止重复合成的调度规则，不是 Destiny 材质参数。恢复输入后正常渲染可以重新合成，无需进入着色器页。
- `GunSkins` 在真实客户端 LoggingIn/LoggingOut 清理会话；组件仍由服务器 ItemStack 保存。
- `ClientSkinManager.clear(base)` 在递增其既有全局 generation 时同步清除请求票据。其他 base 已就绪的材质保持现有选择，尚未完成的请求可按新 generation 重新加载。
- `SkinApplier` 使用请求取得票据时的同一个 generation；旧准备任务的异常按已取消完成处理，不能成为新会话失败状态。上传仍保留原 generation 发布守卫与 Iris 借用通道生命周期。
- 上传异常回滚原来无条件按稳定 ResourceLocation 删除缓存，即使本次尚未注册也可能误删同 key 的旧材质。现在仅在 TextureManager 当前对象与本次创建对象身份相同时释放该 location，未注册/已被替换的对象只关闭本次拥有的纹理，不删除他人的 manager entry。

生产文件仅 `GunSkins.java`、`SkinLoadRequests.java`、`ClientSkinManager.java`、`SkinApplier.java`。没有修改武器/着色器资源、渲染算法、网络组件、shaderpack 设置或服务端权限。

## 验证

`tools/weapon_pipeline/check_skin_load_requests.py` 编译并执行当前生产 `SkinLoadRequests.java`，15 个断言 PASS：single-flight、旧代际重取、旧 done/error 不污染新请求、失败 backoff/自动重试、重复日志限制、成功清失败、同代际 clear 的新身份和独立请求隔离。收据为 `build/skin-restore-20261009/request-tests/receipt.json`。

以上局部回归只验证生产 Java 请求状态；真实客户端结果另外记录如下，不混作同一种证据。

### 实际无光影客户端（2026-10-09 01:48）

纪念、受托、隐士各装隐秘传承和柏尔古希亚之夜，共六个真实物品实例。真正退出并重进同一个存档后，服务器保存的槽位、UUID、GUN_SKIN 保持；12 个重进前后用例由正常第一人称渲染自行恢复，着色器页打开次数为 0。helper 不调用合成或材质选择方法预热，只观察实际 renderer 的返回值。

实际记录 6085 帧、5968 次 NativeGearShader apply、144712 个已存在的 sampler ID 检查，GL error 与已释放 ID 均为 0。同 key 上传异常的回滚负例也通过，原 11 个已拥有纹理对象及 GL ID 保持。隐士两种染色的实际 GPU 颜色不同，且各有 1225950 个像素与当前原厂不同；重进后相同染色的像素哈希保持。

回执：`build/ghost-client-smoke/skin-relogin-runtime/vanilla/acceptance.json`；日志：`build/weapon-repair-20261009/skin-rejoin-vanilla-recluse.log`。这是六实例、两染色的正常第一人称恢复范围，不代表全部武器、第三人称、其他光影包或最终原版视觉已验收。

早期测试失败保留：第一次 observer 未在 transformer 启动前安装；第二次 fixture 未先断开 level，导致退出等待；第三次虽然选择恢复通过，却检测到真实失效 sampler GL 错误，触发了 `WEAPON_GEAR_SAMPLER_LIFETIME_FIX_2026-10-09.md` 的生产修复。不能将这些日志冒称全通过。最终无光影回执是上述修复后的重新运行。

### 实际 Photon 客户端与最终交付

Photon 下同样六实例、12 个重进前后用例通过，全程没有打开着色器页或由 helper 预热材质。12 例的只读观察均确认实际 renderer 已加载的 Iris PBR holder，法线/高光对应当前 MaterialSet 的真实 GL ID，三通道均 live。测试在配置、重进及最终验收前强制核对实际 Photon pack 启用且无 fallback。实际 2130 帧，GL error 为 0；Iris 本就绕过 NativeGearShader，专用 sampler 观察在该模式不适用，不能把零 apply 写成此 shader 已测通过。开发配置逐字节恢复，用户配置未修改。

回执：`build/fallen-client-smoke/skin-relogin-runtime/iris/acceptance.json`；最终修复日志：`build/weapon-repair-20261009/skin-rejoin-iris-static-emission.log`。最终 JAR SHA256 `c2e8af71bd034fdc068c5a5e0ab890c41ee6bde5220a0aa83db9f9cdd98a9166`，安装时间 2026-10-09 02:24:30 UTC+8。
