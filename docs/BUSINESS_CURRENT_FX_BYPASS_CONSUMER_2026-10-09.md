# 当前原生尾音 FX 旁通槽位

本次仅使用 SHA-256 为 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031` 的当前映射镜像和 Sweet Business 当前导出目录 `E:/A1/weapons/workbench/1345867570/runs/latest_20261007_1345867570`。

结论：`ParamID=304 (0x0130)` 控制实际 FX 槽 1 的旁通，已由原程序动态更新消费者和音频处理分支确证，可以用于当前尾音 DSP 接入。不是从旧版枚举名推定。

## 实际动态路径

1. `01D85270` 保存完整原 `R8d` 参数 ID。低字节经 `sub 4 / sub 2 / sub 0x2A` 进入 `0x30` 分支，`01D852FC` 将输入浮点增量按 `cvttss2si` 截断为整数。
2. `01D8531B` 从先前保存 ID 的第二字节读取实际槽编号，`01D85327` 调用 `01DEED40`。
3. `01DEED40 -> 01DEC9F0` 按 16 字节处理记录的首字节搜索实际 FX 槽，成功后把原整数增量加到该 FX 实例的 `+0xDA` 旁通计数。此路径没有使用 compact list ordinal。
4. `01E39370` 音频处理入口检查相同实例 `+0xDA` 及全局旁通计数。非零跳到 `01E394DC` 复位并跳过插件处理，零进入 `01E393B3`，后续调用实际插件虚表 `+0x38`。

当前 bank `80D53D9A` 节点 `976020148` 是稀疏配置：`uNumFx=1, uFXIndex=1, bBypassAll=0, bBypass=0, bRendered=0`，对应插件 `006E1003`。bank 的原 `ParamID=304` 及完整 SHA 记录在审计报告中。

## 原指令执行验证

`tools/weapon_pipeline/audit_business_tail_bypass_current.py` 构造与源 bank 一致的单记录槽 1 处理链，在 Unicorn 中原样执行当前 `01D85270 -> 01DEED40 -> 01DEC9F0`，随后执行 `01E39370` 的实际选择分支。9 个案例全部通过：

- `304` 正负增量切换槽 1 的旁通/处理；
- `48`（槽 0）和 `560`（槽 2）不能误更新唯一槽 1；
- `0.999 / 1.999 / -1.999` 遵循原 `cvttss2si`；
- `305` 对应的全局旁通与槽计数独立，并正确影响处理入口。

另有 4 个原分支边沿案例：`01E394DC` 先检查 `+0xDC`，只有尚未旁通时调用插件 `+0x10 Reset`，然后置 `+0xDC=1`；连续旁通块不会重复 Reset。原 active 分支 `01E393B3` 清零 `+0xDC`，之后再次旁通才调用下一次 Reset。验证记录连续三块 Reset 累计次数 `[1,1,1]`，重新进入 active 后再旁通累计为 `2`。审计只在插件 Reset 虚调用边界计数，Reset 的内部 DSP 算法仍由专项 PCM 审计验证。

证据目录：`build/bow-business-next-20261009/tail-bypass-current/`，包含源配置、bank SHA、当前镜像 SHA、原指令反汇编和每个案例结果。该专项验证没有重复执行 DSP PCM；PCM 一致性由独立 DSP 审计负责。

## 初始化循环限制

`01DFE1F0` 可证实低字节 `0x30` 与第二字节实际槽编号的组合，以及实际 FX `entry+8` 查找。**但是**它唯一直接调用者 `01DFE3F0` 的 `EDI` 是从 0 递增的列表序号；在稀疏槽 1 场景不能把该循环当作 `304 -> slot 1` 的准入证据。本次准入使用以上独立动态消费者，不依赖这个初始化序号循环，也未修改原指令掩盖差异。

生产元数据应引用 `source_consumer_rva=01D85270`, `source_slot_dispatch_rva=01DEED40`, `source_slot_lookup_rva=01DEC9F0`, `source_processing_gate_rva=01E39370`。动态更新是对截断后的增量计数相加；计算最终旁通状态时应保留源静态值、原曲线累计值及全局旁通关系，不能把任意非零浮点直接当作布尔值。
