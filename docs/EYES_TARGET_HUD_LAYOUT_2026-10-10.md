# 明日之眼敌方锁定标记：当前原 HUD 布局与转换修复

后续生产接通、双模式实际验收与最新安装见 [续修交付](WEAPON_TARGET_HUD_DELIVERY_2026-10-10.md)。以下为生产接通前的原资源研究记录，其“未修改 Java/JAR”只描述该历史阶段。

本轮已找到原目标数组的 HUD 消费者及本枪实际选中的布局，并修复现行 CUI 转换器遗漏的值类型。**这不是 MOD 内锁定标记已经显示的验收。** 没有修改 Java、生产资源、网络协议或已安装 JAR；没有制作替代框图或粒子。TRUTH-02 保持开放，无时辩解 NTTE-01 的门户边界没有由本轮关闭。

## 来源和复跑

全部正确性对照来自本机现行 Steam build `25753312`，包指纹 `38ac909dd2b1cf75c4dae79aa134aade89af150111d4348bed81f8b0f09a0f7c`。新增原资源位于 `build/ntte-eyes-followup-20261010/hud/raw/`，由当前 Charm 重新提取。审计逐项校验包身份、metadata schema、源 SHA 和长度。没有使用旧批次导出作为正确性 oracle。

原指令来自 hash 冻结的部分离线 bootstrap 镜像，SHA256 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`。它不等于已初始化的命运 2 游戏。仅绕过安全 cookie helper `1AAE150`；没有替换被测 VM、选择、复制或进度指令。

在仓库根目录使用 PowerShell：

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline'
python tools/weapon_pipeline/audit_eyes_hud_layout_current.py
python -m unittest discover -s tools/weapon_pipeline -p 'test_hud*.py'
```

主回执为 `build/ntte-eyes-followup-20261010/current-hud-layout.json`。旁边保留 `marker-layout-decoded.json`、`target-layout-predicates.json`、`marker-animation-curves.json` 和 `marker-node-subtree.json`。这些生成文件属于审计证据，没有进入交付包。

## 原显示链已经找到的部分

`80CED584` definition body `0x13C8` 的 `+0x558` 为目标样式 **32**。原 tracker `4D3940 → 4D3EB0 → 1825E80` 将目标 handle、world anchor、style 和 enable 写入 local-player 的待发布记录：count `+5AC0`、rows `+5AD0`，stride `0x270`。

`7E1500` 中的发布段 `7E16B0..7E1743` 经完整原 copier `7E9A90` 将这些记录搬入显示数组 count `+CB0`、rows `+CC0`，随后清空待发布 count。总容量 32，预留 1 或 2 个位置。这里不是“记录写出后没有 reader”：`DA1480 → DA3B40` 明确读取显示数组，形成 HUD payload；`DA4A50` 构造上下文，按原顺序选择布局。

样式 32 经 `DA2210` 的真实分支 `DA2729` 置上下文 bit **107**。全局 UI `80A9E684` 的 `+0x600` 数组有 58 条 `80803B64` 规则，第 53 条（文件 `0x1C10`）读取该 bit，选择 key **`77E00439`**。当前原 `1142BB0` 将每个 bit 送入 VM 为 `(bit,0,0,0)`，不是 material hash 输入，也不是四通道 splat。原选择循环采用 first match；不能跳过更高优先级规则，亦没有据此借用其他布局作为 fallback。

对应原布局为 **`80A9F124`**。原 master `80A9F1BC` 将它导入 base 1419、count 29；原树 `80A9F1BD` 给出完整局部节点 1..29，对应全局 1420..1448，根祖先链为 `1420 → 2099 → 2097 → 0`。局部树已按真实边解出；这不等于原 widget 实例创建或父级变换已运行。

原布局有 **29 个节点、167 项赋值、3 条连接、2 组动画和 54 个动画 key**。原 image container `80A9F497` 指向 texture `80A9F496`；当前重新导出的纹理只有 **1×1 RGBA `(255,255,255,255)` 白色像素**。框形由原布局中的矩形节点和变换组成，不存在由本轮找到的一张独立框图。审计保存源纹理身份及导出 PNG 的 SHA。

这条 HUD 路径来自 tracker 自己的显示记录。默认 entity `80CEEBC2 → 80CEDCE6` 仍是只有常量通道 `9051B4CA` 的 graph；本轮没有证明该通道是上述 HUD 路径的订阅输入，不能人为补成二者相连。

## 已修复的转换器错误

`hud_cui_links.py` 过去没有读取当前 `+0x88` 布尔表、`+0x98` 整数表和 `+0xD8` float4 表，导致原颜色赋值及颜色动画值落入四字节 `uninterpreted` 回退。现已按当前 metadata 的 **1/4/16 bytes** 解码，并让赋值与动画 key 共用同一份完整值；布尔值只接受 0/1，浮点各通道拒绝 NaN/Inf，整数保留原 uint32 位值，不猜测有符号语义。当前 name 表也按有序原 hash 保存。

`hud_graphics.py` 补齐当前 VM opcode **6 的 addps**：用于规则组合时仍保留数值结果，两项为真相加得到 2，不能自行改成布尔 1。

新增 `hud_target_layout.py` 将目标布局规则与材质 TFX ABI 分开，校验 typed schema、最多 8 个输入、512-bit 上下文边界、当前未支持的 native fast path，并保留 first-match 规则及显式无匹配。导入子树按原 ancestry 校验，缺失或越出导入范围的节点直接拒绝，不能静默丢弃。

当前原 reflection 表中 UID `A50BCB42 / B82EAC56 / B4AD3452 / 70037E22` 的 getter 实际读取 property storage slots `1 / 2 / 3 / 4`。审计执行了各 getter 的值读取段，使用不同 slot 值作交叉负控。当前报告保留 UID、descriptor ordinal 和 storage slot；没有把尚未执行的 serialized-port resolver 或最终坐标轴映射记为通过。

## 原进度与动画的具体边界

正在获取的目标从它自己的记录 `+0x24` 提供进度，已持续锁定的目标提供常量 1。原 writer 将该值写入发布记录 `+0x60`，显示 reader 搬至 payload `+0x50`，`8ECB30` 再写入 root widget `+0x258`，经 `19DC040 → BC1ED0 → BC1F00` 消费。

原 `BC1F00` 使用当前 CUI property slot 12 和原 `BC1FE0`，构造范围为 0..1。它引用动画名 `5EC663C9`，并将归一化进度乘以各动画记录的 duration，截断后写 manual time。fixture 中两条 duration=1000 的记录，在进度 `0/.25/.5/.75/1` 下分别得到 `0/250/500/750/1000`。本轮执行的是原归一化和有明确入口/出口的更新时间段；**没有执行 `BC4B00` 的动画创建，也没有证明动画激活、继承、循环或整体时钟**。

原 `5EC663C9` 的节点 8、15 包含尺寸、颜色和透明度轨道；另一组 `F463098E` 包含矩形节点的透明度变化。解码器保留原 `time_word` 顺序和值，不把 `0,750,250` 或 `0,200,200` 排序为绝对时间点，也不在缺少原 scheduler 验证时宣称其单位为毫秒。两条原插值程序 `80A9F491 / 80A9F4A0` 已与当前 `443750` 独立取样对照；曲线算术通过不等于动画播放已恢复。

现有 MOD `SourceRocketPackets.State` 只发送总体进度和已锁定目标 ID；`SourceRocketVisualState` 同样没有每个正在获取目标的 ID/进度。枪身材质的 0/.5/1 状态不能替代逐目标动画输入。接入时需要从服务器真实锁定状态补足逐目标数据，并覆盖失锁、切槽、UUID 更换、齐射和过期清除。

## 本轮验证和未完成项

| 验证 | 本轮结果 | 适用边界 |
| --- | --- | --- |
| 58 条规则各自全部输入组合 | 186 次，与当前原 VM 完全一致 | 当前规则和上下文 ABI |
| 样式构造 | 31/32/33 三例，32 选择本枪第 53 条规则 | 在 debug-property query 之前停止，其余 payload 为明确零值 fixture |
| 原 first-match 循环 | 无 bit、107、106、全 bit、高优先级和三种 style 共 8 例一致 | 未执行已缓存实例复用 |
| 原发布与完整 copier | 两个 player、预留 1/2、pending 0/6/40 共 5 例通过 | handle、anchor、style、enable、容量及 count/reset |
| 原曲线 | 每条 51 点，共 102 点；四通道误差均为 0 | 插值程序算术，非调度 |
| 原 getter / 手动进度 | 4 个独立 storage slot；5 个进度值通过 | 有界 getter/normalize/update，非 widget 生命周期 |
| HUD 转换回归 | 92 项测试通过 | 包含坏 schema、坏指针/范围、NaN、非规范布尔等拒绝路径；非实机 |

仍需闭合：`DA0630` 等 world-anchor 投影与屏幕边界分支、完整 CUI 类型变换及父级继承、原动画创建/激活/时间语义、逐目标服务器同步，以及普通/Photon 实际客户端的获取、保持、丢失和发射后清除。主回执的 `world_projection_verified`、`animation_activation_verified`、`graphical_consumer_converted`、`gpu_verified`、`ready_to_install` 均保持 **false**。
