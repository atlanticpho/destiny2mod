# 神性原弱点球：当前拥有者纠错与自身命中路径

本轮仍未恢复 Judgment 选中的原世界球。正式 `DivinityCageRenderer` 仍是明确标注的 MC precision-volume 球面，使用 `textures/effigy/white.png`；没有将共享粒子、枪身 prism 或近似贴图装成原弱点球。本轮未修改 Java、生产资源或战斗/碰撞，未运行 Gradle、MC 客户端或安装 JAR。

## 先纠正候选的真实拥有者

当前 `DESTINY2_LATEST` 的原始引用与 Investment 身份现已闭合：

```text
Tractor Cannon inventory 3580904581
pattern 80CED66B / content group 829E1106
  → PatternAudio component 80CED669
  → 80CEEBD6（原 hash64 位于 component+0x4B0、+0x7E8）
  → projectile component 80CEEBD3
  → definition 80802AA1+0x240 的 hash64 003D7D5F3C0B0000
  → entity 80CEFC6B
  → sequence 80CEE25E
```

因此，历史文档持续追踪的 `80CEE25E` overload 响应族，已有一个确切的**牵引器**原拥有者。不能继续凭 `siphon_gun_overload`、球面采样或蓝紫颜色把该链当作神性 Judgment。此结果不证明神性绝不共享其中资源；证明共享调用仍需要神性自身的实际选择边。

三次反向检查各覆盖当前 `sandbox_weapons` 的 107362 个 typed tags。原拥有者 entity 是 `80CED66B`，不是曾被初步怀疑的 `80CED665`。可复跑入口与原始回执均位于：

- `build/weapon-repair-20261011/divinity-preparation/audit_current_target_family_owner.py`
- 同目录 `current-target-family-owner-receipt.json`
- `component-incoming/`、`entity-incoming/`、`spawn-owner-incoming/`、`owner-inventory-check/catalog.json`

## 本次当前原程序恢复的实际范围

实际 EXE 仍为本机 `245048.26.10.05.2202.v500_live.main`，SHA256 为 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`。继续离线执行当前原 bootstrap 后，得到新的私有映像：

```text
build/weapon-repair-20261011/divinity-preparation/bootstrap/synthetic-image.bin
SHA256 215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064
```

共享默认 stage2 映像及其 `351483e7…` 指纹保持不变。新映像已经由 `CurrentNativeIndex(path=..., expected_sha=...)` 实际读取，包含 147065 个 unwind entries；它仍是部分离线初始化状态，不能称为原游戏运行态、完整 actor cache 或可运行 EXE。bootstrap 严格停在未建模的 `KERNEL32.dll!IsDebuggerPresent`，未替换返回值。没有启动 Destiny 2、加载游戏 DLL、注入或执行真实设备调用。

三个历史 protected 入口的原 prologue 已读到：`BE6690→5FD1FCD`、`BEDC30→82379CC`、`BE4500→A1C715`。`BE6690` 现已实际执行四个隔离控制，其中一个采用原 `80CEEBD3` serialized instance，只将资源 hash 替换为明确的 fixture cache handle。原函数确实从其 definition+0x240 复制同一 16 字节 handle，停在真实 `BDA0E0` 被调用之前；没有替身 callee，也没有创建 world entity。

回执为 `current-protected-definition-receipt.json`。最初的 fixture stop 判定失败保留在 `current-protected-definition-receipt-fixture-stop-fail.json`，没有用后续 PASS 擦除。这个 native 结果加强了上述牵引器拥有者链，不能转换成 Judgment 激活或视觉验收。

## 神性自己的原资源与 damage 路线

神性当前身份仍为 inventory `4103414242`、pattern `80CED382`、content group `A0F15396`。重新读取自身原资源后：

1. 原 barrel `80CEC377` 的两个 hash64 edge `0x5AA0/0x5AB8` 仍指向 projectile entity `80CEC7B9`，实际 component 为 `80CEC7B8`。
2. `80CEC7B8` 的原 definition 是 `80802AA1@0x16B0`，reciprocal runtime 为 `80802DCC@0x170`。与上述牵引器路径相同的 definition+0x240，即文件 `0x18F0`，原 16 字节为 `ffffffff010000000000000000000000`。原 `BE4541` guard 在 direct=-1 且 byte+4 非零时返回。这只是**该精确 source 槽位为空**，不是神性无弱点球或全部命中效果为空。
3. 沿神性自身 projectile 新鲜读取的其他引用，`808029F9` typed action 的 `0x3BA0/0x48C0` hash64 `908E70176FE80000` 指向 entity `80CEB893`。它实际拥有 `80CF434E` sequence 和 `80CF434F` channel graph。原分组包含 `perks→explosive_rounds`、`thump_rounds`、`damage_type` 等；这是确切的自身源依赖，但它没有因此成为 Judgment 球。没有根据组名推断未恢复的条件值或启动所有分支。
4. 同一 projectile 的 `808029F8@0x3BC0` 直接引用 damage component `80A6DCCA`。其 main body 为 `80803F70@0xE0`，formal declared size 为 `0x130`。这给后续 damage 路线一个属于神性自身的具体原入口，不能把别的 native work-definition 的 `+0x1C8` 错套到它。
5. 原 barrel 的 `handle_damage_owner_propagation` accessor `80A6DC70` 是接口 `80803F67/80803F66`，其唯一声明为 `80802C1E / selector56`。当前注册精确 join 到 `FA2BD0`、signature `B12BFFCC`。原 getter 输出 `8080B658` 类型的 cache-relative handle，指向 weapon runtime `+0xE78`；它没有直接创建球、选粒子或返回 cage-active scalar。
6. 神性自身 damage `80A6DCCA` 的 `80803F79` 事件字段实际位于 definition+`0xF0`，当前为 16 字节零。其另一条有效源引用为文件 `0x5E0` 的 hash64 `2849F2C74A310000→80C3A4DD/808031DE`。该资源的两个 `80803005` 行分别保留 `row+4=80C3A4DC/31D8`、`row+8=80C3A815或816/31C2`、`row+C=80C3A814或80C3A4E1/31D3`、`row+14=80C3A4E0/31C7`。当前原消费者对应 `A03060`、`9FFD00`、`580080`、`E89C10`。其中 view/rumble 的共享性已有源依据，其余两个槽也确实非空，但 **未取得 Judgment 激活及目标 world-FX 绑定**，不能把整个 damage feedback 资源改称原弱点球。其余七条 hash64 均是 `80809738` sound-event 资源。

上述新鲜资源保存在 `divinity-own-source/`、`divinity-hit-owner/`、`divinity-native-damage/`；相应短函数 assembly 和 typed schema/callback 记录也在本轮私有目录。`80CF434E` work0 的 source schema 是 `80803F24@0x4FE0`，其正式大小 `0x520`、`+0x1C8` 字段为 `80803F79`，当前该实例数组为空。它与 size `0x130` 的 `80803F70` 是不同结构。

重新读取当前 selected plug 后，Judgment `80DE09C5` 确切映射到 sandbox ordinal `1724/1725/1726/1727`，Penance `80DE09CF` 到 `1734`。五行的其余 28 字节全部为空，两个 plug 的 `808073A1+0x130/+0x148` 所声明 `8080ADE1` payload 也为空。这是源 inventory 引用和空值边界，不是可执行 perk 分派，也不能凭 enum ordinal 推定对应 native callee。

可复跑审计 `build/weapon-repair-20261011/divinity-preparation/audit_divinity_owned_hit_route_current.py` 已实际通过，回执为同目录 `divinity-own-hit-route-receipt.json`。该审计验证当前资源 SHA、原类型/引用、上述真实空表、selected plug 和当前原 getter 指令；`native_callbacks_executed=0`、`world_entity_created=false`、`game_client_run=false`。新 `links` 首次调用因隔离输出目录没有源文件而失败，记录保留在 `divinity-damage-links/first-links-call-failure.txt`；复制已经新鲜读取且 SHA 相同的源字节后再调用成功，没有忽略读取失败。

回执 `resources` 数组逐项记录本轮原文件路径、完整 SHA256、字节数和资源类型；审计重新核对每份新鲜读取的 sidecar SHA。以项目目录为工作目录可复跑：

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline'
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' build/weapon-repair-20261011/divinity-preparation/audit_divinity_owned_hit_route_current.py
```

这些已验证的 getter 和空表只限定上述实际源实例及接口，**不证明原 Judgment 球不存在、不证明原程序没有其他分派路径，也不意味着 MC 功能无法实现**。当前 MC 功能与原视觉保真分别记录；所缺的是可安全用于正式生产的原效果选择和输入证据。

## 原输入与生产边界

新映像中的两个 `C891C6DD` literal 位于 `8080BD8B` 的 compiler 默认字段区，属于第三个 `80802ECC` scalar 的 label 槽。神性自身该字段 accessor `80CEA56C` 已闭合到 `80802ECB/selector0→2BECB0`；原 getter 读取 runtime+`0x20`，按 source definition+`0x18/+0x1C` 的上下限约束，输出同值四通道并返回 runtime+`0x24` 的 dirty byte。它读取已经存在的值，**没有恢复实际动态 writer 或 Judgment 语义**。`9F03B41A` 的 weapon prism 暴露属性也仍未绑定真实 producer。没有将这些输入猜成 ADS、开火、draw 或当前 MC cage active。

下一段真正缺口是 **神性自身 accepted hit / perk activation → 实际 critical-volume 创建 → 选中的原 world FX handle**，随后才是该 handle 的原附着、材质、几何和场景输入。当前白球提供的 MC 碰撞/同步功能与这段原视觉保真缺口分别记录。原程序镜像恢复、source 引用和 native handle 传递不构成视觉完成；本轮没有可据此安全接入的 Judgment 原球层。
