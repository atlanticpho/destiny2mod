# 原生武器材质 sampler 生命周期修复（2026-10-09）

root 的无 Iris 真实存档重进测试报告 8 例 renderer selection 通过，但 `build/weapon-repair-20261009/skin-rejoin-vanilla-final.log` 第 4232–5326 行包含 1050 条 OpenGL debug `id=1014`，首末时间为 `01:34:54–01:35:10`。日志明确为 non-debug context，不能仅由编号断言哪一条 GL 调用报错；renderer selection PASS 也不证明纹理最终像素或 GL 状态正确。

已确认的代码缺口是共享 `NativeGearShader` 长期保存上一材质的 borrowed Integer GL ID。`NativeDynamicDye.configure` 把 Sampler12–15 写到 `extraTextures`；`clear()` 只恢复 raw GL texture/sampler lease，不清这些输入。`ClientSkinManager.clearAll` 释放动态材质 owned textures 后，工厂/legacy 分支只关闭 `NativeDye` 并重写普通 8/9 槽；下一次 `NativeGearShader.apply()` 仍无条件绑定旧 extra ID。分支不采样不等于绑定已释放 ID 合法。

具体 ownership：12/13 对应原资源 stack/normal，通常不属于这次生成纹理释放；14 对应生成的 normal，15 对应生成的 material fallback，二者明确在 `SkinApplier.upload` 的 `textures` 集合并由 MaterialSet owned 生命周期释放。不能笼统声称四个 ID 全部已释放。

生产修复仅涉及两个文件：

- `NativeGearShader.beginMaterial()` 清空四个额外 borrowed 输入和解析缓存，在本次 material configure 前开始新输入合同。
- `NativeGearRenderer` 每次 shader-state supplier 起点调用该方法，并为未必被当前 scope 覆盖的普通 1/11 槽设置当前 color baseline；正常原材质 scope 随后覆盖。0/2 的 color/lightmap host 合同保留。私有 shader 类型与 register callback 同时改为对应 `NativeGearShader`。

原 12 个标准 sampler / 4 个额外 sampler 布局不变。未修改 `NativeDynamicDye`、Pixel/Vertex 程序、原纹理、材质、动画或数量。`apply/clear/close` 的 raw GL lease、active texture cache/raw GL 对称恢复与重复 apply 语义不变；未过滤错误日志。

冻结 SHA256：

| 文件 | SHA256 |
| --- | --- |
| `NativeGearShader.java` | `fbd7387b468cff08e13504e01e03cd433f64f20ada3463c70e67e34d006ac8fc` |
| `NativeGearRenderer.java` | `1c55440a71693df0278098e036ff949a779531ac3b3dc7b4a28da52753ab9a14` |

可复跑局部回归：`tools/weapon_pipeline/test_native_gear_sampler_lifetime.py`。它直接用 javac 编译当前生产 `NativeGearShader.java`，对 MC/GL API 使用有限状态桩，不启动 OpenGL context、Gradle 或 Minecraft。

结果 `PASS_PRODUCTION_CLASS_GL_STUB`，111 个断言：A 材质、重复 apply、释放 ID 负例、新 factory 合同、B 材质、super apply/clear 异常、部分 raw bind 异常、close 恢复。负例不开始新合同会尝试两个已释放 ID；新 factory 合同 invalid bind 为 0。回执为 `build/weapon-layer-frame-20261009/sampler-lifetime/receipt.json`，含实际生产源码和工具 SHA。

### 修复后实际 GL 验证（2026-10-09 01:48）

真实无光影客户端中，纪念、受托、隐士各两种染色，实际退出/重进同一存档的 12 个用例通过。观察 6085 帧、5968 次生产 shader apply、144712 个已存在的 sampler ID，其中额外 sampler 1480 次；GL error 为 0，已释放 ID 为 0。观察器不调用纹理 `getId()` 创建/修复输入、不预热材质、不滤错误日志。

修复前真实重进日志有 1050 个 GL 错误，修复后这次运行没有；前后回执分别保留在 `build/weapon-repair-20261009/skin-rejoin-vanilla-before-sampler-reset.json` 与 `build/ghost-client-smoke/skin-relogin-runtime/vanilla/acceptance.json`。这验证当前运行的 sampler 生命周期，不将用户透明层错动的全部原因归为该项。
