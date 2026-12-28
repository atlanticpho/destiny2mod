# Iris 动态染色 PBR 桥接（2026-10-09）

## 当前状态

生产接线和真实客户端验收已完成。适用于 `SkinApplier` 统一合成的所有武器、所有着色器，没有武器/着色器白名单，不修改用户 shaderpack 配置或原通道编码；实际已验证范围见下文。

## 当前安装版本的 API 证据

直接读取 `build/fallen-client-smoke/mods/iris-neoforge-1.8.14-beta.1+mc1.21.1.jar`，SHA256 `60d5f8bf52f25e9986440f4a4270a6bd986d9cff994510e1108ac1547063b314`。原 `javap -p -c` 输出保存于 `build/iris-dynamic-pbr-20261009/api/installed-iris-javap.txt`，SHA256 `918f2c544edafd6ae6c3b594b9b8c7022711902f8089365f3e3a5e9c7e0b570e`。

- 第18–53行：公开 `PBRTextureLoaderRegistry.INSTANCE.register(Class,PBRTextureLoader)`；`getLoader` 是精确 `Map.get(class)`，默认只注册 `SimpleTexture` 与 `TextureAtlas`。原 `DynamicTexture` 没有相应 loader。
- 第137–141行：Iris 关闭 holder 通道时依次调用 `AbstractTexture.close()`、`releaseId()`。直接返回皮肤缓存拥有的法线/高光纹理会让 Iris 提前销毁这些共享资源。
- 第147行与280行：`notifyPBRTexturesChanged()` 是静态通知；`onDeleteTexture(baseId)` 才会移除该颜色的 holder 缓存，且不会删除 TextureTracker 中颜色本体的映射。
- 第566行与625行：Iris 在颜色分配 ID 时登记实际纹理对象；颜色 ID 删除时清除 tracker 和该 holder。
- 第647行：Iris 在资源 reload 时清理 PBR holder；loader registry 不随 reload 清除。

## 生产契约与生命周期

新增 `client/compat/IrisDynamicPbrBridge.java`。仅为本 MOD 的专有颜色 `DynamicTexture` 子类注册 exact-class loader，借用视图 `getId()` 委托同一合成结果的 `_n`/`_s`，其 `close()`/`releaseId()` 不拥有或销毁真实通道。无需额外 GPU 副本，也不覆盖别的 MOD 的 `DynamicTexture` loader。

`SkinApplier.upload` 先上传 N/S 与其他现有通道，再创建关联两通道的颜色；所有纹理注册后、MaterialSet 发布前，单独使该颜色的 Iris holder 缓存失效并通知更新。因此构造期间被缓存的默认 holder 也可恢复为真实通道。`ClientSkinManager` 的 generation、content key、替换和 owned 释放规则保持一致；删除颜色时原 Iris hook 清 holder，删除 N/S 仍由原 TextureManager 所有权处理。

桥接通过公开 API 的可选反射实现，生产类签名/继承不引用 Iris 类型。无 Iris 时继续创建普通行为的动态颜色纹理，原所有材质通道仍保留。该路径无需新 mixin、shader/JSON 资源或网络接线。

## 实际客户端验收

2026-10-09，真实Iris 1.8.14-beta.1 + Photon v1.3a客户端通过。纪念、受托分别应用隐秘传承和柏尔古希亚之夜，共4组实际生产选择的材质；Iris实际启用法线/高光且无fallback，holder关联本MaterialSet的N/S GL ID。每组2048²的颜色、法线、LabPBR高光图与本轮合成PNG逐像素零差异，两个预设的三个通道均不同。

Iris holder清理不释放材质拥有的N/S，单个base清理释放旧纹理且保留另一枪资源，重建和一次实际资源reload后重建均通过。9张截图及完整回执：`build/fallen-client-smoke/dynamic-pbr-runtime/acceptance.json`，日志：`build/weapon-repair-20261009/pbr-client.log`。开发配置逐字节恢复，用户游戏配置未修改。

无Iris的真实详情页客户端也已复测通过：21候选/7页点击及写回、带换色材质的模型预览正常，日志：`build/weapon-repair-20261009/refit-noiris-with-pbr-bridge.log`。

这些验证证明动态材质到Iris的绑定及资源生命周期，不证明全部武器/全部光影包的最终视觉与命运2场景光照一致。最终效果仍取决于shaderpack的PBR支持与设置，本修复不改变用户设置。
