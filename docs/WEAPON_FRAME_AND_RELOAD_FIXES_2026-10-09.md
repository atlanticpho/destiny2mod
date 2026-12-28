# 2026-10-09 同帧武器采样与换弹修复

本轮范围：BOW-03、BUSINESS-04、RELOAD-01、RELOAD-02、RELOAD-03、RETICLE-01。本文记录共同集成与最终交付；各原资源恢复证据仍在专项文档中。源数据尚未恢复的部分不以初始化、模型加载或局部数值检查冒充完成。

## RETICLE-01 根因和生产修改

1. `FirstPersonRenderGunEvent` 原先对全部武器叠加 TACZ 的 `player view - xBob/yBob` 摆动。`xBob/yBob` 是 MC tick 缓动追随量，即使原生枪已经有 camera-relative 姿态，仍会在腰射和 ADS 过渡中被第二次旋转、平移。原生状态机现在直接保留其原动画，共用的旧摆动权重为零；既有非原生包保持原实现。
2. `ComputeCameraAngles` 在 `RenderHand` 前消费 camera 骨骼，但原动画在后者才更新、绘制后又清零。新增 `NativeFirstPersonFrame` 在相机阶段评估原状态机，手部阶段复用同帧结果；bobView 关闭时仍准备原姿态，只禁用可选的视觉相机旋转。手部未执行时，下次准备先清除遗留变换。没有额外模型绘制、顶点提交或 GPU 读回。
3. `AdsReticleMotion` 加入渲染帧所有权校验，武器实例、槽位、世界和帧均匹配才允许消费。
4. 相机阶段提前采样后，共用枪模可能在手部绘制前被世界物品/实体消费。`GunItemRenderer` 仅对当前挂起的同款第一人称模型进入 `worldScope`，保存骨骼/相机/约束，清到世界姿态，退出后还原。存储按模型复用，不提交额外顶点，不增加绘制。相机 quaternion 独立缓存，手部清理后的同帧相机消费者也读取同一次结果；第三人称不消费该第一人称缓存。

原机瞄中性对齐、枪身独立原动画和玩法后坐仍分别存在，没有用当前射击姿态对准中心来抵消后坐。此修复不宣称关闭 Photon TAA 拖影或其他材质问题。

## 验证合同

`SourceReticleFrameClientSmoke` 运行全部已安装的原生枪（52 把），其余 3 个非原生状态机条目列入 receipt 的 excluded，未声称覆盖它们。每把包括实际 `Entity.turn` 输入、前进、开镜和退出过渡、射击准入；交替 bobView，覆盖 30/60/144 FPS 限制。

每个 body 渲染帧检查 camera/animation/body/optic 帧号、一次原动画评估以及真实 input rotation。MC 缓动量保留原生命周期，实际转向必须产生可观察的 bob 滞后，以验证修复确实经过该问题路径。HUD 准星在实际 drawWithShader 后读回 GL ProjMat，并与本帧 HUD 投影比较；有 optical anchor 时核对同帧实际瞄具投影与 HUD 偏移。正常游戏未安装测试回调，不执行这些读回。

完整无光影运行：`build/bow-business-repair-20261009/six-reticle-frame-vanilla/actual-client-receipt.json`，52 案、16,426 帧；完整 Photon 为 `six-reticle-frame-photon`，52 案、16,006 帧、5,869 次实际 GPU HUD 绘制。两条运行 GL 错误、实际 GPU 投影误差和瞄具/HUD 偏移误差均为 0。

随后增加世界姿态隔离与相机缓存收尾，用山巅、糖果生意、纪念、后无退路、三一食尸鬼各跑无光影/Photon，回执 `six-reticle-world-{vanilla,photon}-final`。每把均实际在世界绘制同款盔甲架武器、经过隔离和恢复；同帧合同、骨骼中性世界姿态及实际 GPU 检查通过。完整 52 案是共同采样修复证据，最终五枪两模式是随后隔离改动的回归，不把前者伪写成最后文件版本又跑了 52 案。

## 换弹

生产合同和源完成节点见 `WEAPON_RELOAD_INPUT_CONTRACT_2026-10-09.md`。实际装填完成、可射击、视觉尾段分别处理；空弹时短点击绑定到武器实例，等待真实补弹；已装入的逐发弹药允许射击打断后续装填。网络输入绑定 gunId、槽位、UUID，通知 revision 与原 sessionTick 独立；同 UUID 重生的新 actor 不继承旧 actor 高水位。

首次 `six-reload-input-vanilla` 测试在遗产逐发场景失败，原因是 fixture 在首发已装入后仍要求整个 reload 不可取消。日志确认原 40% feed 已补入 1 发且真实射击合法打断；修正该断言时未为让测试通过改动生产装填时间。失败记录保留，后续通过记录另存。

## 原资源恢复边界

BOW-03 原初始化与动态 publisher 分开标记；BUSINESS-04 原输入、曲线和实际音频通道分别验证。不得以默认值恢复声称动态 writer 恢复，不得以 MC 声音调度声称执行了整个 Wwise 引擎。最终状态及安装指纹见末节。

BOW-03 新增三一 `8B1CAF28` 实际 typed definition→runtime 原初始化，并保留完整动态 AST 与一次初始化生命周期；9 个原指令案及生产 State 回归通过。后续 8B 动态 writer、缇可 49 的 `DC11C6CF`、三一 54/55 的 `3592477A` 仍未恢复。DC/359 的实际 runtime、创建参数和写槽接口均已定位，但通用接口不是本弓实例事件，未用序列化 0 或 draw/ADS 值补齐。专项证据见 `BOW_CURRENT_NATIVE_INPUTS_2026-10-09.md`。

BUSINESS-04 此前恢复 `39FD3B24` 原监听者身份 producer 与 `D6FA8024 → parent.E729F6E8` 原敌我关系，实际绑定曲线 42→74，空间 type-blend 0/100 由真实音频 channel 消费。无光影/Photon 两条 `six-business-listener-*-final` 已通过实际 local relative、remote world、服务器队伍 packet 切换和零 PCM underrun 验收。随后本轮已接通两个原 FutzBox 阶段、正确的 `2ACC9909` 距离 producer 与稀疏 slot1 的动态旁通；最终验收见下方追加节。原 900RPM 额外 modifier 仍未取得，当前 15Hz 维持获准补充值，整个 BUSINESS-04 保持开放。原射速范围见 `SWEET_BUSINESS_NATIVE_RATE_MODIFIER_AUDIT_2026-10-09.md`，新 DSP 证据见 `SWEET_BUSINESS_TAIL_DSP_2026-10-09.md`。

## 本轮最终验收与安装

- RELOAD-01、02、03、RETICLE-01 已关闭本轮缺陷；BOW-03、BUSINESS-04 保持部分完成/开放，上述原资源缺口没有用自造值补齐。
- 服务端 `six-reload-server-final.log` 5 项通过，覆盖 50 把整匣武器、47 套原数据的 188 个唯一边界及 49 注册条目的 196 个边界；`six-segmented-server-final.log` 3 项通过。
- `six-reload-intent-vanilla-retry` / `six-reload-intent-photon-final` 各 10/10 实际连接案通过；`six-reload-deadline-final`、`six-reload-identity-final`、`six-heritage-final` 均通过。
- 三弓 `six-bow-scalar-{vanilla,photon}-final` 各 18/18 实际场景通过。糖果生意 `six-business-listener-{vanilla,photon}-final` 的实际监听者/队伍/声道/连续PCM通过，underrun=0；19 项源音频回归通过。
- 准星两条完整 52 案和随后五枪两模式世界隔离回归见前文，均 GL 错误 0；未声称执行原游戏引擎或逐像素原版等价。
- 正式 `build` 通过，JAR 内的全部当前生产资源与 main class 已逐字节核对；GameTest 类与测试 mixin 未打包，原弹道/射线profile保持此前验收版本。用户光影配置未修改，临时测试配置逐字节恢复。仅安装正式 JAR，没有制作 ZIP。

安装路径：`E:\minecraft\.minecraft\versions\1.21.1-NeoForge_21.1.233\mods\destiny2mod-1.0.0.jar`  
SHA-256：`f6ddac8f14f46746258e6f68bc06cd2ebe84484ba0c7fd35d40878c6c229d5fd`  
大小：`1274711231` 字节；协议 `15`。安装前旧 JAR 已备份，指纹与完整测试索引在 `build/bow-business-repair-20261009/final-install/install-acceptance.json`。

## 后续交付：原停火 DSP 与声音生命周期

本次交付原尾音的两个启用 FutzBox 阶段、原距离 producer、稀疏 slot1 旁通与 Reset 边沿。修复 MC 预读四秒使整段尾音过早处理、资源重载保留旧 sustained 配置、异步解码在停止后返回时漏关三个宿主生命周期问题。算法、原绑定与独立黄金比较见 `SWEET_BUSINESS_TAIL_DSP_2026-10-09.md`。

无光影 `business-tail-dynamic-vanilla-final3` 与 Photon `business-tail-dynamic-photon-final3` 分别完成 173／173 次服务器确认射击，GL 错误与 PCM underrun 均为零。实际同一个远端 PCM 流包含处理帧和旁通帧，并经过原 Reset 边沿；本地 owner 距离为零，只有旁通帧。全部已打开效果流在收尾时关闭，资源重载时持续按住开火也确认清理了旧 sustained session／DSP profile，临时测试配置逐字节恢复，用户光影配置未修改。回执位于 `build/bow-business-repair-20261009/business-tail-dynamic-{vanilla,photon}-final3/`。

安装时间：2026-10-09 21:32:15（UTC+8）。正式 JAR：`E:\minecraft\.minecraft\versions\1.21.1-NeoForge_21.1.233\mods\destiny2mod-1.0.0.jar`。SHA-256：`b859d61a45293d029289bb92fe21e3fccec8b52bc9493ce1ca30c13ab4317545`；1274737444 字节，协议 15。全部 10,486 份生产资源和 1,798 个生产 class 与 JAR 逐字节一致。开发测试类未打包，既有弹体／射线 profile 指纹保持，旧 JAR 及前次安装回执已备份。

BOW-03 仍缺三一 8B 后续动态 writer，以及缇可 DC／三一 359 的同实例 provider／创建配置；BUSINESS-04 仍缺选中 perk／effect 到实际 barrel setter 的原调用参数，15Hz 保留为获准补充值。当前映像的未初始化缓存没有这些运行值，不据此宣称原游戏不存在对应数据。已贯通的监听者、敌我、距离旁通和本枪两阶段尾音 DSP 不再列为剩余缺口；没有移植整个 Wwise 引擎的声明。
