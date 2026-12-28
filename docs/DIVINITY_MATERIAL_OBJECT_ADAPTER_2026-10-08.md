# 神性原动态材质：独立对象路由与生产接入

2026-10-08。接入最新版资源的透明动态层 `80CFFE7E`，其动态消费者为 `1BB3068B`。已生成并安装 `weapon_4103414242_lens.json` 的第 7 层（`gear_variant=56`）。原有 6 层的材质、采样、骨骼与 UV 参数保持相同。

## 原数据与 MC 适配的边界

原资源已解出完整 PS/VS、材质 TFX、三张原始贴图及各自十级 mip、namespace 表、通道表达式和插值描述。原始 namespace 模板闭包为：

| 对象 | 原组件 | 本层所需通道 | MC 更新顺序 |
| --- | --- | --- | --- |
| 武器 pattern `80CED382` | `80CEC379` | `59E4FF8D` index 63、`F273304A` index 82、`A61C0C39` index 86 | 1 |
| 已选 art entity `80CFDDE0` | `80D23497` | parent `F273304A` index 2、local `1BB3068B` index 3 | 2 |
| 已选 art entity `80CFFE88` | `80D0AEE0` | parent `1BB3068B` index 1 | 3 |

跨对象边在当前武器 pattern 与实际所选 art entities 的 namespace 表中匹配 `(namespace, hash)`。仅当 producer 和 consumer 均唯一才输出配置；组件源字节缺失、多 producer、错误 namespace、多 consumer 或跨对象循环均拒绝。**这属于 MC 对象路由适配，不代表原游戏的 live handles、注册调用或跨对象调度时序已经复原。**

每个 MC 对象拥有独立值表、插值状态和速度表；不同对象相同 hash 不共用存储。跨对象按依赖拓扑复制已提交的 producer 值，再执行 consumer。对象内部保留原 channel index 递增、逐条立即提交：root index 82 读取上轮 index 86，index 86 读取本轮已提交的 index 82。原始 `state_index=-1` 没有被当作绕过限速。

`59E4FF8D` 消费已准入的原 barrel lifecycle；MC 提供真实 held/release、成功发射通知、当前调度间隔、瞄准值、死亡/换枪/换弹/空弹中断。没有按连续射击间隔猜 held，没有固定 timeout 代替 release。相同实例多个渲染消费者共享单调时钟；迟到 consumer 不能倒退 source phase，也不能丢掉尚未消费的成功发射。

## 生产渲染

`source_divinity_cooldown.compile_layer` 通过完整归一化 PS/VS token contract 识别源程序家族；不使用武器名、inventory ID 或 material ID 选择模板。匹配后还必须检查原 DXBC、实际 source mesh、CB、sampler、原纹理每级 mip 和当前展开生产 shader 的 SHA。准入报告变化或过期会阻止该层生成。

本层原 source `t4/t5/t6` 对应生产 `Sampler1/2/3`。使用原 RGBA8/SRGB8 mip、sRGB 在过滤前解码、原 `MIN_MAG_MIP_LINEAR`、原 `-0.5` mip bias 和原 wrap。三个输入由 `linearMipTexture` 加载，并由实际 `d2_lens_bow_forward.fsh` 的 query-LOD 路径消费；没有重新生成 mip，没有把原纹理压平为单帧颜色。

完整 PS 的非中性场景公式另行执行通过。生产 MC 适配设定为 native exposure=1、native atmosphere=1、native volume=0，并沿用 MC 世界/手部的深度与雾路径；这不等同于复原命运 2 的 HDR、场景雾和最终调色。

## 可复现证据

运行时环境为工程 Python，`PYTHONPATH=build/weapon-tools/python;tools/weapon_pipeline`。

- `check_divinity_cooldown_gpu.py`：未改动原 DXBC，完整 PS、原始三组 mip、360 个控制/时间/导数/非中性场景组合，最大绝对误差 0。
- `check_divinity_cooldown_vertices.py`：实际 source part 的原 VS stream output，288 个顶点案例，最大误差 `2.384185791015625e-7`。
- `check_divinity_cooldown_production_gpu.py`：完整展开当前生产 shader variant 56，原 RGBA8/SRGB8 十级 mip 与 source sampler，100 个整幅帧，最大归一化误差 `2.5717000085023756e-7`，固定准入阈值 `.005`。
- `check_material_object_scope.py`：源索引与安装 scope 一致；5 个错误路由用例全部拒绝。held lifecycle 的 `1BB3068B` 峰值 1.0，错误单帧 pulse 的峰值仅 `.0166666675`，release 后正确回落至 0。
- `install_staged_lens.py`：7 层及完整纹理闭包验证通过，errors=[]；安装前后 geometry/animation SHA 守护通过，原有 6 层 payload 相同。原单层 object graph 的 source channels/sha 不变，仅 adapter 文案同步真实 lifecycle。

报告在 `build/weapon-visual-repair-20261008/divinity-scope-native/`：

- `80CFFE7E-original-ps-gpu.json`
- `80CFFE7E-original-vs-gpu.json`
- `80CFFE7E-production-ps-gpu.json`
- `production-object-scope-fixtures.json`
- `install/` 与 `install-production-admitted/`

以上 source/GPU/安装闭包验收已通过；最终客户端真实发射和可见像素验收由主任务执行并另行记录。不能把离线 GPU 通过写成实机视觉已验收。

## 实现入口

- `NativeMaterialFiringInput.java`：每武器实例原 barrel lifecycle 输入适配。
- `NativeMaterialObjectScope.java`：独立对象表、原局部顺序与 MC 依赖拓扑。
- `source_material_object_scope.py`：selected-art namespace 唯一匹配与闭包。
- `source_divinity_cooldown.py`：完整源程序识别、强准入、layer/scope 生成。
- `destiny2_divinity_cooldown.glsl`：原三纹理 PS 算术的生产实现。

