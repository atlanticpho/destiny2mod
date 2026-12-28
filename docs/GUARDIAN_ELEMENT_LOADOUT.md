# 四元素配置与技能效果边界

本轮继续落实用户已确认的 K 页扩展及冰影默认解锁。后续四元素基础玩法与原版资源状态见 `docs/FOUR_ELEMENT_FOUNDATION_NATIVE_ONLY_2026-10-12.md`。用户最新要求暂缓星相/碎片效果，原配置记录保留，不计效果已接入；完整技能体系仍未通过验收。

## 当前行为

K 页保留现有电弧技能选择，可进入三职业、四元素、七类别目录。目录的职业/元素按钮用于浏览，只有当前职业的“设为当前分支”按钮会请求切换实际分支。服务端返回后更新页面及本地分支显示，客户端不提前修改选择。

当前职业和分支可配置两个不同星相及其允许容量内的碎片。星相可以指定槽位或卸下；碎片可以配置或卸下。若卸下/替换星相会让碎片超额，服务端拒绝该请求，要求先卸下碎片，不静默移除其他选择。容量来自冻结 Manifest 的 `plug.energyCapacity.capacityValue`，碎片成本来自 `plug.energyCost.energyCost`，并与对应无条件 investmentStat 逐项核对。48 条职业内星相行、192 条碎片行保留校验证据；这些是共享选项在各职业下的配置行，不是 240 个独立技能效果。

分支切换取消进行中的旧技能、已部署的旧分支技能实体及移动状态，卸载两星相和碎片，并清理增幅、空中跳跃计数和跃升状态。切换保留已有冷却及超能充能，不退回已消耗超能。相同分支的重复选择保持配置，不触发卸载。星相/碎片编辑在技能动作或持续超能期间拒绝；分支切换本身允许主动取消动作。

烈日、虚空、冰影已接部分 MC 基础主动玩法，K 页提供当前分支的技能和移动选项，目录仍分别显示源码绑定及未验收边界。原版完整事件/特效、若干特有语义和被动效果仍有缺口。服务端阻止跨元素释放旧电弧技能。冰影无临时进度锁，之后另补用户指定的成就/Boss 条件。

## 数据与网络

- `GuardianLoadout` 是带职业、元素、两个星相槽和碎片列表的不可变 attachment，实际玩家 NBT 保存并在死亡后复制。
- 公共资源 `data/destiny2mod/guardian_skill_definitions.json` 为服务端验证依据，含 433 条冻结选项；客户端发送名称、说明或目录状态均不能更改合法性。
- `GuardianLoadoutRequest` 的 QUERY/ELEMENT/ASPECT/FRAGMENT 在服务端线程处理。职业、元素、类别、槽位、无符号 32 位资源标识、重复与容量均验证；对卸下请求同样验证归属。
- `GuardianLoadoutStatePacket` 只同步给当前真实玩家实例，包含完整配置及拒绝/成功提示。片段长度在分配列表前限制为 0–16。协议版本为 18。
- 配置包使用当前连接的可靠有序传输；未引入跨连接 revision/epoch，不宣称任意应用层乱序安全。配置存储不注册未实现的被动效果。
- 旧存档默认电弧。职业变化或保存的资源标识不再合法时，服务端卸载不合法被动配置并保留元素；旧职业的星相不会迁移到新职业。

## 可重复生成

```powershell
& 'C:/Users/Administrator/AppData/Local/Programs/Python/Python312/python.exe' tools/destiny_skill_assets/build_guardian_loadout_catalog.py --source art/abilities/d2_skills_245048_20261010 --output src/main/resources/data/destiny2mod/guardian_skill_definitions.json --evidence art/abilities/d2_skills_245048_20261010/loadout_catalog_evidence.json
```

工具只读取已冻结的官方清单、覆盖矩阵与 Manifest 文件。输入、工具和输出的 SHA256、每项容量/成本原字段写入 `loadout_catalog_evidence.json`。资源中的 `runtime_available` 只保留 36 条已有手工适配主动选项；所有星相/碎片效果为 false，既有覆盖矩阵仍为 36 部分/397 缺失。

## 已执行验证与仍缺项

`build/guardian-loadout-build.log` 中 `classes/check/jar` 成功，当前实际服务端测试共 28 项通过：原技能 7、动作同步/实例归属 14、配置 7。新测试包含实际玩家 NBT 往返、预算保持、真实已部署/待释放手雷取消、三职业所有非电弧分支对旧入口的阻断、实际超能修饰清理、真实请求处理器非法参数及正向配置对照。动作组新增重生早期追踪查询的回归，实际双客户端死亡/重生记录见 `GUARDIAN_ACTION_PLAYBACK.md`。

离线 `GuardianLoadoutCodecChecks` 通过 524 项：12 分支与 433 条身份、真实容量、持久化/网络往返、完整 uint32 值域、恶意列表长度/职业/元素及错误构造拒绝。当前连同动作、移动、实例与上半身混合检查共七组通过，结果见 `build/animation-system-checks/`。`build/guardian-skill-bundle-movement-mask.log` 独立核验 10,379 份原资源指纹、28 项服务端测试、七组离线检查及相应实际客户端证据；接受的新版完整技能样例仍为 0。

真实客户端配置闭环已经执行。第三轮正式记录为 `build/guardian-loadout-client-smoke/loadout-evidence/loadout-1791627937661.json`：53 项检查、13 次真实服务端快照、9 张稳定截图。实际 K 键和页面点击经过生产 C2S 处理器与 S2C 返回，验证冰影两星相与四碎片、超容量和缩减容量拒绝、切换烈日卸载，以及断开后重新进入同一存档恢复配置。独立核验见研究目录 `loadout_client_validation.json`；星相页、容量拒绝页及重进后的 K 页已查看实际截图。

截图夹具等待两次完整渲染帧后再采集，并记录实际页面、类别及配置。此前一轮在重进后因证据路径检查失败，另一轮配置通过但截图早于页面渲染；失败/不匹配记录保留，不计入正式截图证据。测试在独立复制的存档中执行，未覆盖来源存档或部署到用户启动器。

这些结果仅验收配置闭环。新版技能绑定、FP/TP 转换、源事件时点、本人 FP/TP 和远端动作观察验收均未因此获得通过状态。双客户端现有电弧动作回归另行实跑；完整主动技能、星相效果和碎片联动继续按主任务覆盖矩阵补齐。
