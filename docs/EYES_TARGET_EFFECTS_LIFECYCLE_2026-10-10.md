# 明日之眼：当前原材质输入与锁定生命周期

本页取代 `EYES_OF_TOMORROW_FIX_2026-10-07.md` 中“原标量枚举未解、7B 中性零、每枚火箭一帧脉冲”的历史结论。条目属于明日之眼，不属于尚未接入的真相。

## 当前来源和边界

当前安装命运 2 Steam build **25753312**，2458 个包，包指纹 `38ac909dd2b1cf75c4dae79aa134aade89af150111d4348bed81f8b0f09a0f7c`。本轮用 Charm 重新读取原武器组件、材质 PS/TFX 和纹理；旧工作目录只用于已校验字节相同的几何输入，未把日期较早的导出标成最新。当前 native 映像 SHA `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031` 是离线部分 bootstrap，不能等同已初始化的命运 2 运行时。

## 已接入生产

- `1067404C`：当前 `80CEDCE3 → 80A6DC77 → 80802C1E selector54 → 006F9550`。原编码为未获取 **0**、获取中 **0.5**、已获取 **1**。MC 连续 dwell 进度另存，不再误当原材质枚举。
- `7B8F8685`：`80CED584 → 80A6D536 → 80802B63 selector15 → 004D2E40`；当前 `004D1500` 把持久目标列表 `+5C0` 的数量写入 `+AD4`。生产输入接过滤后的真实存活锁定实体数，和已发射导弹计数分开。原 `CF0637C7 = 1067404C + 7B8F8685` 不改。
- `59E4FF8D`：当前 `80CEA563 → 80802A9B selector9 → 006EB710` 读取 `+12F9`，`006EE6C0` 的原写者为 `eventFlags & 3 != 0 || (phase == 1 && (remaining != 0 || phaseShotCount != 0))`。新 `native_material_firing/weapon_2399110176.json` 用当前武器自己的八个 provider；腰射与瞄准 minimum/maximum 都是 **6**，不是人为延长的渲染脉冲。
- 每枚真实服务器导弹包推进原发射阶段；扳机扣除一发弹药不再重复计为第七次。MC 在六枚开始时扣除弹药，因而空弹匣不提前中断尚未达到原 minimum-shot 的服务器 volley；死亡、换实例、切槽、换世界和换弹仍中断。
- 客户端反馈按持有者、世界、槽位、武器 UUID 与服务器 tick 隔离；无效、死亡、移除、过期和回退时钟清理。同步目标被移除时过滤。
- 测试观察器记录最后真实消费 `sample/sampleHeld` 的值，不优先读取错误的静态路线；普通交付运行不分配观察器记录，只有 smoke 属性开启时才启用。

## 验证

`audit_eyes_targeting_state_current.py`：14 个原指令用例，包括 disabled、stale handle 和原目标数量写者/读取者。`audit_weapon_firing_phase_current.py`：864 个原 predicate/getter 指令用例，未 stub predicate/getter；时间递减、cadence 续时与 gate 调度为当前原指令静态校验，未宣称整套原调度都在 Unicorn 执行。

`check_rocket_visual_lifecycle.py` 实际编译生产反馈类，通过 19 个生命周期用例（含六枚表现转发及过期包拒绝）；`check_rocket_object_runtime.py` 实际编译生产 State 与观察器，通过共享 DAG 回归和 14 项目标数/消费顺序/实例隔离用例。Java 21 定向编译生产及实际客户端 fixture 通过。

`check_eyes_target_material_gpu.py` 用重新提取的当前 PS/TFX 与实际 mip0 输入，四个原消费者 × 八种状态通过，包括目标数 0/1/6 和未锁定发射负控。原 TFX 的 lerp 是 `b + (a-b)*t`：CF=0 时外层常量遮蔽发射，因此未锁定时不应强行显示颜色变化；CF=1 时 B2D2 与 B974 发射分别改变 5395、16067 个 UV 测试像素。此为离线原材质验证，不等同实机光学、完整 HUD 或敌方附着效果验收。

根任务执行的真正 `rocket_lock` 客户端 scope 已在 Photon 的 `eyes-phase-photon-release` 通过：服务器 LOS 获取、保持、遮挡丢失、再获取、六枚实际导弹、切槽、同物品新 UUID、真正资源 reload 清除与重建。回执为 `build/ntte-eyes-rocket-20261009/eyes-phase-photon-release/actual-client-receipt.json`，wrapper 回执 `run-acceptance.json` 确认实际光影启用、Gradle exit 0、测试配置精确恢复、用户配置未改。

ADS 原状态只消费 B975；HIP 窗口要求 B2D2/B974/B975 各自真正更新，不强迫原隐藏层渲染。HIP 先等待同步换弹和本地预测换弹都结束、退出 ADS，再连续 15 tick 稳定后采样。两个实际窗口的 base VBO 热期上传增量为零；三层原 PBR producer、实际 GL/Mojang/Iris 状态恢复，以及旧 FBO/UV buffer/纹理对象销毁后重新真实绘制，均有独立实机回执。

**首轮只有一帧发射输入的原因已定位为首射同步测试探针阻塞，热期持续窗口另验。** 真正 `eyes-phase-photon-timeline/actual-client-receipt.json` 记录六枚服务器 launch tick 为 523318、523323、523326、523329、523333、523336，符合当前原速率；但首包前后的连续 render nanos 从 1662525350215500 跳到 1662526272468100，单帧约 **922ms**。首个 render 仍读 phase1/count1，余下五个包约 1.6ms 内集中入队，下个 render 直接完成原六次 gate。全部发射期间 `interrupted=false`、同步 `NOT_RELOADING`、本地未换弹；本地自动换弹直到 tick523359 才开始。因此该回执不支持提前换弹假设，也不支持人为延长原 firing 窗口。

原日志同帧执行了不属于 rocket-lock scope 的全局 smoke 弹体测试：`NativeProjectileEffects` 的两次整屏截图、深度读取、全像素扫描和两张 PNG 同步写出，以及 `NativeProjectileHdr` 的两次整屏截图、全像素扫描和两张 PNG 写出。普通客户端不启用这些探针；同帧另有首次 mip 上传，未单独计时，不把全部 922ms 归于某一个操作。

新版 fixture 先发射一次真实六枚预热齐射，等待原 phase 退出、实际 pending 清空、同步及本地换弹完成且弹药恢复，再开始正式 LOS 获取与第二次齐射；不清除生产状态、不注入包。正式窗口用 `launches - launchBase == 6`，保留逐枚服务器/接收/render 时间线，并要求至少两枚不同导弹接收被真实 render/raw59/phase1 消费，phase1 的每帧不得开始换弹。2026-10-10 的 Photon 与无光影实机均已通过：各有 **51 个真实 render/raw59 发射帧**，phase1 覆盖 launch count **1、2、3、4、5**；没有改生产发射阶段或换弹边界来延长该窗口。两份回执均确认全屏弹体像素探针已按 scope 排除。

## 六次连续发射的表现链

用户确认是一次左键发起连续六次发射。原服务器 scheduler 已分六个原 cadence deadline 创建导弹，但旧客户端只有触发请求时的开枪动画、音效、枪口和后坐。现在 `LocalPlayerShoot` 对该 source rocket trigger 仅发送一次整轮请求；每个真正 `SourceRocketPackets.State.fired` 经有效实体/槽位/UUID 守卫后调用 `SourceRocketShotPresentation.acceptedLaunch`。

本地逐枚走普通枪使用的共享 `presentLocalShot`：`GunFireEvent → NativeMuzzleFlash → NativeWeaponEffects`、实际后坐、腰射准星扩散、枪身发射状态、原 source fire clip 与渐进输入、原音效。远端逐枚明确进入 `NativeWeaponEffects.onShot` 和原 remote 音效；一次旧 `ServerMessageGunShoot` trigger echo 对 source rocket 跳过，避免第七次。第三人称 player animator 对该类武器使用逐枚 `GunFireEvent`，保留 `GunShootEvent` 原准入取消语义而不在准入时提前播动作。

`check_rocket_shot_presentation.py` 编译实际生产 dispatcher，普通模式 10 项、观察模式 98 项检查通过，覆盖本地共享分发六次、远端 muzzle/surface/audio/event 各六次、取消、缺少 own cadence 和普通武器负控；MC/effect/audio 为记录端口，不能称为真正双客户端远端验收。普通交付的静态观察标志为 false，不分配逐 consumer 记录。

实际客户端 fixture 已加强：正式阶段必须有 fire/muzzle/audio/recoil/原动画各六次，已解析实际枪口 socket 的 effect starts 六次且 missing socket 为零，一个服务器准入请求、弹匣一发变零；六个不同服务器 tick 和逐 consumer nanos 时间线。每枚原动画的真实 destination runner 必须各异、action 为 `fire`、原 clips 非空且从 progress0 开始，不能把单个计数等同看到六次动画。

根任务运行的 `eyes-six-shot-photon-release` 与 `eyes-six-shot-vanilla-release` 均为 **actual client PASS**，回执位于 `build/ntte-eyes-rocket-20261009/<label>/actual-client-receipt.json`。两次均实测 fire event、枪口队列、原音频公告、实际后坐、原动画确认、已解析枪口 socket 各 **6** 次，missing socket **0**，服务器准入 **1** 次、弹匣消耗 **1** 发；连续服务器 tick 间隔均为 **4、3、4、3、3**。原 clip 六个实际 runner 各自重启，逐 consumer 接收时间线保存在回执中。远端只通过生产 dispatcher 的记录端口验证，尚未运行第二个 MC 客户端，不能称为远端实机验收。

Photon 的 ADS 与静止 HIP 窗口分别观测 98、104 帧，base VBO 分别实际 draw 1372、2392 次且热期顶点/mesh 上传都为零；无光影分别 105、105 帧、draw 1470、2415 次且上传都为零。Photon 三层原 PBR、6 组实际 GL/Mojang/Iris 状态进出比较、真实 queued release 与 reload 重建也通过。两次运行的 Java/shader/native-firing 来源 manifest 相同：`4f8511a770117f66201c80c782d2954172b99c85d2e6665064dc1f6d279eff18`。9 个冻结文件 SHA 见 `build/eyes-lock-20261010/shot-presentation/production-freeze.json`。

## 仍在追踪：敌方身上的锁定特效

当前 `004D1D60` 确有原目标附着 child 创建：运行 override `+AC0` 优先，其次组件配置 `+280`；创建参数 `+20` 是真实目标 actor，`+38` 是 owner。每目标 record 保存 child handle，移除目标销毁 child。**此前本页的“明日之眼 +280 为 NULL”结论作废：手工查询误用了 definition body 偏移。** 当前 `80CED584` 的 definition body 正式为 `0x13C8` / `80802B5F`，故 `+280` 在文件 `0x1648`，实际 typed16 为 `FFFFFFFF / 00000000 / 03BCE2EE48840000`，并非 NULL。当前 Hash64Map 已重新解析到明日之眼自己的 `80CEEBC2 → 80CEDCE6`；无需等待共享角色 action key 才能选择此默认目标效果。原资源位于 `build/ntte-current-20261010/eyes-default-target-fx`。

`004D4520` 的两个原动作调用者 `429130` / `42BC90` 可设置该 override；当前共享 player-query 源 `80C2E79B` 的 row19 / action key `863AFAA0`、modifier `80803390` 确实由原 copier `17F3560` 把 hash64 `1E38A9CCE5B30000` 写到 query record+48→runtime+1098→override+AC0。该资源已新解析为 `80C2E9FC`，含 `80C3B8AF` 的原 marker work。但当前未证明明日之眼选中此共享 override，不能把它替换已找到的明日之眼自有 default FX。

自有 default FX 的唯一组件 `80CEDCE6` 正式定义为 `80809597 @0x788`，实例互指为 `808095B1 @0x560`，含原接口 `80CEA643..80CEA649` 与 source `80CEA088`。它不是已支持的 `8179` 粒子 sequence，也不含已恢复的可绘制 shader/纹理/几何组件。其真实 object graph 只有 `9051B4CA`，原 bytecode `42 00 4C 00` 输出 `(1,1,1,1)`；local namespace 是空名称 FNV `811C9DC5`，无 parent/external 引用，forward property 范围 `255..254` 为空。`80CEA088` 正式为四个属性类型的 namespace descriptor，并非图形 layout。

`audit_eyes_target_graph_current.py` 已用重新提取原字节、正式 typed 数组及七个 own interface 校验上述结果，回执为 `build/ntte-current-20261010/eyes-default-target-fx/current-default-graph.json`。原指令额外验证 `E4330` 对 `9051B4CA` 返回 local slot0，对相邻值与 `C966A857` 返回 −1；原 VM `443750` 执行该真实 bytecode 得到全 1，原初始存储全零不冒称 live 值。回执为该目录 `native-readonly/original-export-oracle.json`。

对 `9051B4CA` 的当前 `global|ui_` 精确搜索覆盖 298,374 个结构资源、命中为零，当前 native 映像精确 32 位搜索也为零，原 Charm wordlist 未命中名称；这些都是范围明确的负证据，不能表述为原效果不存在。最终断点为此目标 actor 的已发布 channel/持久 target-list 数据怎样进入原 CUI/state 图形消费者；尚无恢复的敌方锁定原图形可安装。当前进一步找到持久列表 reader `4D3940 → 4D3EB0`，其 `4D43F9..44B0` 经 `1825E80` 传递目标 handle、record 数据到 owner 下游表，具体图形消费者仍未解出。此次偏移纠正不影响生产 range/cone/lock/retain/turn-rate：这些字段从始至终显式为 MC adapter，没有按此 definition 偏移解码；已接入的枚举/count/firing 走独立命名 accessor 注册链。

marker creator `1828260` 创建 `80802E1A` / descriptor `143ECDBF0` 的 32 字节组件，写真实 target/owner、`C966A857` 名称以及原目标位置。`C966A857` 精确 FNV1 命中 `marked_target`，不能把它解释成图形样式。`144D550` 是通用组件读取函数，并非专用 marker renderer。当前 `global|ui_` 的 298,374 个结构资源精确搜索该值无命中；这是该范围的负证据，不能解释成效果不存在。

末端已进一步追到原消息 flush `1454740 → 1452CB0 → DBB40`：读取正式 message descriptor+8 的名称 `27E3954E`，从实体 source+38 receiver table 经 `DBA80 → 16778C0` 查找 listener。当前重新提取的明日之眼实体 `80CED589` 在 `0x22A0` 包含此 receiver 名称，tracker `80CED584` 在 `0x1970` 包含实际 `80802E1A`；仍在解该 receiver 的原 handler 与图形消费者，尚未将未知图形接入生产。

PatternAudio 的 `Unk18/48/60` 已由原 host setter 证实附在武器，不是敌方目标。其持续火焰、枪口、音频和所见图形不能替代用户要求的敌方锁定标记。目前尚未安装自制图形冒充原效果，此项保持未完成。

原获取/制导范围、锥角、保持时长及转向参数仍明确是 MC adapter。不得将本轮恢复的枚举、目标计数、发射阶段和材质输入合并表述为完整原版锁定系统完成。
