# 毁灭雕像球原动作与末能量自伤：新增源检查及冻结

本轮继续追查最新原资源的球生成消费者、携物子型和动作选择器，已经实际扩导原剪辑并保存可重跑的检查工具。**球持握/站立/轻击/重击/护罩原动作尚未恢复；末能量自伤公式尚未恢复。** 未把通用携物、剑或盾动作装成蜕变球，也未新增未经证实的自伤公式。现有 `SourceEffigyOrbCombat / Renderer / Input` 的 MC 适配未修改；此前服务端四项与 Photon 结果仍只代表 MC 闭环。

持久结果为 [effigy-native-actions-20261008.json](evidence/effigy-native-actions-20261008.json)。报告保存各次搜索范围与计数、命中位置、原文件 SHA256、原生选择路径和拒绝结果；`original_sphere_action_profile=null`、`original_sphere_action_installed=false`、`native_formula_recovered=false`。原始二进制回执位于 `build/effigy-native-20261008/source/`，不能只凭这些中间文件称运行功能已恢复。

## 已实查的入口

- 枪最新来源仍为 `E:/A1/weapons/workbench/1363238943/runs/latest_20261007_1363238943`：inventory `80E0AA73`、pattern `80CED382`、content group `8DBD9819`。枪第一人称 pattern `80C3C241`、type `94AEE2AE`（`cradle_trace`）属于射线枪，不能充当球 owner。
- perk inventory `80DE0CB7 / 80DE0CBD` 经 sandbox map `80DDF861` 得到 gameplay 身份 `EBB8292F / 6386BB64 / 6386BB67 / ADE9BBF6`。其剩余 payload 无球实体或动作指针；本轮继续追这些 gameplay 身份的实际引用。
- 原字典出现 `cradle_orb`、`cradle_orb_spawner`、`cradle_trace_intrinsic` 及完整 intrinsic 路径。已按原 FNV 算法检查 `8D0FE7C2 / F2887AD3 / 9DE401D6 / 78E11702 / AFFE615C`，连同枪 group `8DBD9819` 反查；名称存在不是 sphere dispatch 已恢复。
- 第三人称原始库 `build/requested-weapons-20261006/sword-player`：registry `80C2FF9B`、action selector `80C2FF9C`、bank `80C2FF98`；站立/移动 owner `80C2FFB0` → selector `80C2FF9E` / bank `80C2FF9D`。检查工具从原始字节重新解码 bank、registry、selector，与已导出 JSON 比较，陈旧的中间表会直接失败。

## 原携物动作候选

registry dimension 3 的原继承关系为 `E24D9A0C`（字典名 `carry_object`）→ `285610BC` → `AFA6D2DC`。`carry_object_heavy` 能精确重算到 `285610BC`，但这只是已验证的 hash preimage，不能据此宣称原文件登记了此名称。`AFA6D2DC` 仍无原名，且没有证明蜕变球被分配到这个子型。

|原类型输入|站立|准备 `DCA2827A`|收起 `F38DF485`|`melee_weak_1` `D8D0835E`|
|---|---|---|---|---|
|`E24D9A0C`|`80A8A62E`，94 帧|`80A8A703`，18 帧|`80A8A862`，6 帧|`80A8A79A`，38 帧|
|`285610BC`|同上|`80A8B3AF`，18 帧|`80A8B3B0`，6 帧|`80A8A79A`，38 帧|
|`AFA6D2DC`|同上|`80A8B3AF`，18 帧|`80A8B3B0`，6 帧|`80A8B43D`，45 帧|

七个候选 raw 已重新导出并校验提取回执 SHA。站立是绝对、循环剪辑；两个近战候选为绝对剪辑。准备/收起的 raw composition 分别为 1/2，未把它们当作完整绝对姿态直接覆盖玩家。`80A8A79A` 还含明确的 `sword_weak_1` 音效/FX 路径，不能冒充球轻击；`80A8B43D` 没有这类路径，同样不能由“没有剑事件”推导“它就是球”。

在相同已记录 Guardian/sex/context 下，遍历全部 **953** 个 action selectors，三个类型分别命中 **22 / 22 / 23** 个真正的携物类型分支，大多为跳跃/滑行/空中等继承动作。未知子型新增的专属分支是上述 `melee_weak_1`；全部原路径均保留在持久 JSON。

对现有剑轻击三段 `CE9A511F / CE9A511C / CE9A511D`、重击 `35F9730A`、护罩 `2D75B471 / 03CF0DED` 分别输入三个携物类型，共 **18** 次均落入 sword/shield 的 `entry_fallback`。这些结果全部拒绝，不生成球动作配置。原生合法父型继承与“没有匹配后执行入口 fallback”已经在工具中分开。

## 新增反查的实际结果与边界

|搜索|受支持文件/项|命中|结果|
|---|---:|---:|---|
|4 个 perk gameplay 身份；sandbox 包|259,056|0|未找到球生成/伤害消费者|
|6 个 cradle 名称/路径/group hash；sandbox 包|259,056|6|全部是已有枪 group 的引用|
|同上；globals/investment 包|286,591|1|`80AA2144`，仍为枪 group 行|
|2 个携物子型 hash；sandbox 包|259,056|9|共享 registry/selector/layer，无球所属类型分配|
|上述 12 个身份；`sr_activities / sr_gear / client_startup / sr_fx / sr_combatants`|542,235|0|扩包仍无直接消费者入口|
|named activity roots；名称含 cradle/effigy/transmutation|949|0|未发现具名球 activity|
|sandbox/globals 的 BScript class `80800000`；同样明文过滤|184|0|未发现具名球 class|

反查只覆盖 metadata type 8/16、32 字节至 2 MiB 资源，并以 4 字节对齐搜索 uint32 或已解析 uint64；class 明文检查有独立范围。零命中不证明游戏里不存在该逻辑：名称可能被去除，常量也可能采用别的编码或位于原生程序。不能由负搜索虚构一个“已证实球 consumer”。

具体剩余入口是：① 上述 perk gameplay 身份的实际产球消费者；② 该消费者生成的实体 owner 及其 animation/category token；③ 该球 owner 的重击/护罩 graph action dispatch、转移和命中时机；④ 末能量护罩自伤消费者的初值、递增关系和结束条件。已经定位的携物 registry/selector/clip 可以在获得 ② 后重新验证，但目前不能替代 ①②。

## 末能量与验证

已授权的 Clarity 固定版本 `5d5b7e31685a851d9cd5e04634193876c61bb5c9` 只提供末能量护罩自伤每 **0.7 秒**递增致死，没有初值和递增式。新反查没有找到可补上它们的 native 损伤字段；Bungie 补丁中的其他毁灭雕像数值也不能推出此公式。持久结果明确保存 `initial_damage=null / progression_formula=null`，不把固定伤害、等差或指数增长任一假设写入运行。当前末能量护罩限制仍属于已记录的 MC 暂时适配。

执行以下实际数据审计已成功，输出 `Frozen: 18 rejected substitutions; 3 source carry families; native actions and formula remain unresolved`：

```powershell
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/weapon_pipeline/audit_effigy_native_actions.py `
  --root E:/A1/weapons/workbench/1363238943/runs/latest_20261007_1363238943 `
  --player build/requested-weapons-20261006/sword-player `
  --evidence build/effigy-native-20261008/source `
  --output docs/evidence/effigy-native-actions-20261008.json
```

`test_effigy_native_action_audit.py` 四项检查覆盖：只有精确携物剪辑但无球 dispatch 时拒绝、即使声明 dispatch 仍拒绝 unrelated type fallback、无选择时拒绝、真正证明 dispatch 且存在原类型分支后允许。全部 PASS。本轮没有运行 Gradle 或客户端，没有把这四项工具检查写成新的球运行验收。

`extract_effigy_native_roots.ps1` 可重新枚举 named activity roots；带 `-ScanClassNames` 时额外检查 BScript class。引用搜索使用现有 `charm_bridge.ps1 -Action findrefs`，输入列表及原搜索回执保存在上述 source 目录。原文件 fingerprint 与各次回执内容均已固化在持久 JSON，后续进展应补上真实 consumer 证据后再生成运行配置。
