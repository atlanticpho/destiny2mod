# Sweet Business 原生停火尾音 DSP

2026-10-09；仅使用当前新版导出和当前不可变映像。本文件记录本枪实际选中尾音的 DSP，不表示整个 Wwise 音频引擎已经移植。

## 原始绑定与边界

- 当前资源根：`E:/A1/weapons/workbench/1345867570/runs/latest_20261007_1345867570`。
- 原银行 `80D53D9A.bnk`，SHA-256 `4cfaa8870b3da1a60b9ae68f800bac0194e495efe98556f4b28afc158f33bad6`。
- 6 个实际内外环境、本地/远端尾音事件，沿原 `DirectParentID` 继承至 `976020148`。该节点明确覆盖父 FX；子节点没有截断继承。
- 原 slot `1`，shareSet `663522356`，插件 `006E1003`（McDSP FutzBox）。159 字节参数位于原银行偏移 `21802`。
- 两个阶段启用，其余五个阶段关闭；启用阶段参数包含 `4000/280`、`53/27`，输入/输出 gain 为 `1`、wet 为 `100`。转换器拒绝未移植阶段、不同增益/wet、已烘焙 FX、未支持的叠加 FX 或静态 bypass 覆盖，不使用通用滤波器代替它们。
- 当前原映像 SHA-256 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`。

## 实际恢复与执行

原 `01F03640` 解析上述 159 字节参数，原 `01F02650` 生成系数、塑形 LUT、各声道状态及尾音长度。转换时执行这些原指令，输出系数的 float32 原位模式。运行时 Java 实现原 `01F03A50` 的四级 biquad 串联，以及原 `01F040D0 → 01F040F0` 的包络/LUT 塑形和输出滤波，保留原运算次序及跨块状态。

同时执行原整个插件 `01F01F50`，验证没有漏掉本参数组合下的其他启用处理。仅 allocator/free、内存操作和编译器 security cookie 作为受控宿主边界；五个数学调用的导入身份由当前 PE 表核对，并执行本机 `ucrtbase` 的 `pow/powf/tan/log10/sin`。没有将 DSP 调用替换成自编近似。

原插件 vtable 的 Reset 为 `01F02D10 → 01F04510`。它只逐声道复制 `[58] → [8B4]`，**保留第一阶段滤波、包络及输出滤波历史**。Java 的 bypass 切换执行相同操作。重新创建全部滤波状态的早期草案已撤掉；当前黄金测试直接执行原 Reset 后比较恢复输出。

原执行器 `01E39370` 用 FX `+DC` 记录旁通状态：active 分支清零，bypass 分支仅在它为零时调用插件虚表 `+10` 的 Reset，再置为一。因此 Reset 在 active→bypass 边沿执行，连续旁通块不会重复调用。

## 原距离输入与旁通

原 XML 的参数十进制 `718051593` 正确转换为 `2ACC9909`。旧记录中的 `2AC13509` 是错误换算，不能作为 producer 扫描或运行绑定依据。

当前原代码的链条为音频对象 listener resolver `00A89420`、距离输出调用 `00AAC8D0`、audio object `+488`、`00A8DD58` 复制到 frame `+3D0`、`00A8D520` 发布正确参数。相同根 actor/listener 返回 `0`，其他来源取 XYZ 欧氏距离。独立证据在 `build/business-native-audio-20261009/distance-producer/distance-producer-proof.json`。

原 ParamID `304` 即 `(slot 1 << 8) | 0x30`；源曲线为 constant `0→1、2→0、500→1`。当前 loader `01DFD6C0`、按 FX key 查找的 `01DFD020` 及 consumer `01DFE1F0` 是稀疏 slot 的证据入口；`01DFE3F0` 的 compact ordinal 循环不能单独证明 slot 1。本轮原 slot 消费专项可执行证据由集成审计提供。

实际动态消费链已执行闭合：`01D85270 → 01DEED40 → 01DEC9F0` 按真实 slot 找到活动 FX，将 bypass count 写入实际实例 `+DA`，再由 `01E39370` 进入插件处理或边沿 Reset/旁通。`build/bow-business-next-20261009/tail-bypass-current/report.json` 的 9 个 RTPC/稀疏 slot/实际 gate 用例及 4 个 Reset 边沿用例通过；包括用 slot 0/2 的属性验证不会误更新仅存在的 slot 1，以及连续旁通不重复 Reset。

本轮已通过实际动态消费者的独立准入：`01D85270` 保存完整参数 ID，低字节 `0x30` 进入 FX 旁通分支，`01D852FC` 按原 `cvttss2si` 转换浮点增量；`01D8531B` 从保存 ID 的第二字节取得实际 slot，再经 `01DEED40 → 01DEC9F0` 按处理记录首字节查找，累加到该 FX 实例 `+DA`。`01E39370` 对相同 `+DA` 的检查直接决定处理或旁通。这条更新路径不经过 compact ordinal，因此可证明本 bank 单条记录、实际 index 1 的 `304` 绑定；不是仅有通用参数打包规则。

可重跑 `tools/weapon_pipeline/audit_business_tail_bypass_current.py <当前 root> --out build/bow-business-next-20261009/tail-bypass-current`。该报告绑定实际节点 `976020148`、源 bank SHA 与当前镜像 SHA：9 个原指令参数／稀疏槽／处理分支案例全部通过，涵盖槽 0／2 不能误写槽 1、正负增量、原浮点截断及全局旁通。另 4 个实际旁通分支案例确认连续三块 Reset 累计次数为 `[1,1,1]`，原 active 分支清除 `+DC` 后再旁通累计为 `2`。只有插件 Reset 虚调用在本专项边界计数；内部 Reset 算法与 PCM 一致性由 DSP 专项验证。完整 source-consumer 说明见 `BUSINESS_CURRENT_FX_BYPASS_CONSUMER_2026-10-09.md`。

MC 的显式空间适配为：声音 owner 与当前 camera entity 相同取 `0`；其他 owner 取声音 owner 位置到实际 camera 位置的距离，单位用 MC 方块。于是本地为旁通，远端距离 `[2,500)` 进入实际 DSP。没有虚构平滑淡入或另一条距离曲线。位置查询在客户端线程更新，音频线程仅读取 volatile 参数。

## 生产消费与通用导出

- `source_tail_dsp.build(root,slug,out)` 从当前音频 profile 的 sustained 资源及原 parent FX 链发现实际绑定，生成 `native/<slug>_tail_dsp.json`。无对应 FX 返回空；实际存在但不支持的 FX 明确报错。未按武器名称写死模板。
- `NativeSustainedAudio` 的原停火事件经 `SoundPlayManager.playNativeTailSound` 进入 `NativeFutzBoxSound`；普通 OGG 解码后的 PCM 由 `NativeFutzBoxStream` 逐声道处理。
- 保留原 MC 声音类别、音量、owner、停止及距离生命周期；流式 PCM 使用普通 effect source pool，避免占用少量音乐 streaming source。
- MC 原通道一次请求一秒 PCM、预排四块，会把短尾音的全部 DSP 在声音开始时计算完，导致之后的距离变化无法进入 PCM。本流把单次返回限制为 **2048 帧**；解码器超额返回的整块 PCM 保留在 pending buffer 并按帧分片，没有丢弃余量。四块队列在 44.1/48 kHz 下约为 186/171 ms。这是本流的宿主传输延迟适配，不修改其他声音，也不冒称原 Wwise quantum。
- 签名 PCM16 与原 float32 的转换、PCM16 最终限幅、按原 tail count 排空，以及 MC/OpenAL 提前解码队列属于宿主传输适配。不是完整原音频引擎或原空间化 DSP 的移植。
- 系数当前实际覆盖 44.1/48 kHz；原初始化给出 249/270 帧尾音。未支持的 PCM 格式或采样率拒绝处理，不重采样来冒充原计算。
- sidecar 按枪 ID 缓存，随资源重载失效；最多保留 64 个弱引用快照。诊断环不承担 PCM 所有权。

## 停止、异步解码与资源重载

最终生命周期复核发现两个实际缺口，并已修复。资源重载以前只清 profile 缓存，`NativeSustainedAudio.ACTIVE` 仍可保留旧 bank 的 voice、grain selector 和 DSP profile。现在 `NativeWeaponAudio.clearProfiles()` 先将全部 sustained session 以 `end(false)` 停止，清空后再失效 profile；不会从旧 bank 生成停火尾音。相同入口停止并清空远端换弹的 `RELOADS` marker/voice。装填完成节点和输入逻辑不属于这个修复。

`NativeSustainedAudio.clearCounters()` 返回 `[clearGeneration, lastClearedSessions, cumulativeClearedSessions]`。累计值可证明保持开火跨 F3T 时确有活动 session 被清理，不会因同轮后续空 clear 覆盖 last 而误报。

MC 的异步 OGG future 在 `ChannelHandle` 已释放后仍可完成，`execute` 会丢弃 attach 回调；因此仅设置停止标志或只在 future 完成时检查代际都不足以释放解码器。`NativeFutzBoxLease` 在真实 effect source 分配后的解码请求注册所有权，保留到实际 stream close；`SoundEngine.stop(instance)` 和 `stopAll` 的 HEAD hook 同时覆盖 pending future 与已发布、尚未 attach 的 stream。集合由实际活动 source 请求限制，失败、取消和正常关闭立即移除，不使用 64 条弱引用代替所有权。

代际、取消及 stream 发布在同一锁下交接，关闭在所有权锁外执行；`NativeFutzBoxStream.close()` 与 PCM read 使用同一 stream 锁，保证解码器不会被并发关闭。即使源 `close()` 抛异常，外层 finally 仍释放 lease。正常 host EOF/close 保持幂等，停止后不会继续处理 pending PCM。

## 验证与当前状态

1. `tail-dsp-next/native-java-acceptance.json`：14 个原整个插件用例、42 个 Java 跨块用例、79,872 帧，全部 float32 位完全一致。
2. `tail-dsp-next/native-stream-acceptance.json`：12 个 PCM16 数据用例、8 个 MC 一秒请求/解码器超额返回用例，共 50 项检查、83,004 帧；mono/stereo、44.1/48 kHz、完整/不规则/128 帧读取、2048 帧队列上限、EOF、取消/关闭、bypass 与恢复均通过。另有 2 个原整个插件 stereo 用例和 4 个原 Reset 用例，按原指令验证独立声道及保留历史。
3. `tail-dsp-next/session-dispatch/result.json`：生产 session/packet 隔离回归通过，包含变速 6 发、自包隔离、停火/切枪/换弹、当前枪 DSP profile 转发、远端确认射速参数，以及 live session 资源重载清理不放尾音、下一发新建 session 并重新取 DSP profile。
4. `tail-dsp-next/lifecycle/result.json`：实际生产 Sound / Stream / Lease / mixin 的隔离回归通过。包含单声停止后才完成解码、80 个 pending source 全局停止、已发布未 attach 时停止、正常 host close、构造和关闭异常、read/close 串行、100 次并发发布/stopAll，以及普通 effect source pool。372 项检查通过；并发调度改变时检查总数可变，全部分支断言必须通过。
5. 上述路径均相对于 `build/business-native-audio-20261009`。实际 vanilla/Photon 客户端帧数、距离跨阈值、保持开火跨 F3T 清理、最终安装及 JAR 校验由本轮根集成回执记录，独立 fixture 不冒充实机验收。

本枪已选中尾音的两阶段原 DSP 已生产接入；BUSINESS-04 整项仍须结合最大射速的原输入和最终集成验收判断，不能仅凭本专项将整个音频引擎标为完成。

## 最终客户端、资源重载与安装验收

无光影 `business-tail-dynamic-vanilla-final3` 与 Photon `business-tail-dynamic-photon-final3` 分别完成 173／173 次服务器确认射击，GL 错误与 PCM underrun 均为零。实际同一个远端 PCM 流包含处理帧和旁通帧，并经过原 Reset 边沿；本地 owner 距离为零，只有旁通帧。全部已打开效果流在收尾时关闭，资源重载时持续按住开火也确认清理了旧 sustained session／DSP profile，临时测试配置逐字节恢复，用户光影配置未修改。回执位于 `build/bow-business-repair-20261009/business-tail-dynamic-{vanilla,photon}-final3/`。

安装时间：2026-10-09 21:32:15（UTC+8）。正式 JAR：`E:\minecraft\.minecraft\versions\1.21.1-NeoForge_21.1.233\mods\destiny2mod-1.0.0.jar`。SHA-256：`b859d61a45293d029289bb92fe21e3fccec8b52bc9493ce1ca30c13ab4317545`；1274737444 字节，协议 15。全部 10,486 份生产资源和 1,798 个生产 class 与 JAR 逐字节一致。开发测试类未打包，既有弹体／射线 profile 指纹保持，旧 JAR 及前次安装回执已备份。

BOW-03 仍缺三一 8B 后续动态 writer，以及缇可 DC／三一 359 的同实例 provider／创建配置；BUSINESS-04 仍缺选中 perk／effect 到实际 barrel setter 的原调用参数，15Hz 保留为获准补充值。当前映像的未初始化缓存没有这些运行值，不据此宣称原游戏不存在对应数据。已贯通的监听者、敌我、距离旁通和本枪两阶段尾音 DSP 不再列为剩余缺口；没有移植整个 Wwise 引擎的声明。

完整安装校验：`build/business-native-audio-20261009/tail-dsp-next/install-acceptance.json`。
