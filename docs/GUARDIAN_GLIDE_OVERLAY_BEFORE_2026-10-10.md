# 普通滑翔被投掷覆盖后的恢复缺口：实机修复前证据

本记录确认一个现有手工 Arc 动作的客户端缺陷，未修复生产代码。它不是新版命运2动画转换验收，也不覆盖持续超能或仅取消投掷而保留滑翔的输入规则。

## 真实执行与结果

正式修复前复现：`glide-overlay-before-1791642685461`。两个独立测试客户端实际退出码均为0；PlayerAnimator实际加载；协议19。26项只读证据检查全部通过，**通过的含义是缺陷复现成立，行为仍不正确**。

两个实例仅使用新目录 `build/guardian-glide-overlay-{host,observer}`，独立25585端口。源存档只复制到测试目录。测试世界初始化时选术士/电弧、清库存、补初始预算并将本人放到空中。此后从生产 C2S `GuardianJumpPacket` 与 `AbilityRequestPacket(1)` 发起动作，不在施法期间重置 busy，不注入动作包，不强制 onGround，不改用户 JSON/BB。

观察者在滑翔开始前真实移出800格，确认本人实体已退出追踪，投掷自然结束后再真实返回。服务端实际 `StopTracking/StartTracking` 事件与原始7字段动作包均已记录。

| 实际游戏时刻 | 事实 |
| --- | --- |
| 259576 | 观察者对本人触发 `StopTracking` |
| 259584 | 本人生产C2S启动滑翔38，原duration90，instance8589934594 |
| 259589 | 本人渲染38：手臂向外、腿部滑翔姿态 |
| 259592 | 本人生产C2S启动投掷6，duration26，独立cast |
| 259599 | 本人实际渲染投掷6 |
| 259618 | 服务端busy0，手雷冷却874，真实手雷实体1；本人仍空中，原滑翔包仍在tracking列表 |
| 259619 | 本人action0、motion=false，仍空中；截图手臂垂下 |
| 259622 | 观察者对本人实际触发新的 `StartTracking` |
| 259628 | 观察者action38、motion=true，原start259584/duration90及instance不变；截图仍滑翔 |
| 259701 | 本人实际落地，action0、motion=false |

观察者从未收到这次投掷6的START；其滑翔来自当前生产追踪补发，未重算start。两端比较均在投掷结束之后、原滑翔90 tick期限之内。

## 当前生产来源

- `ArcClassAbilities.java:185` 为普通滑翔创建独立 `GLIDE` cast；该分支不占用Arc grenade的busy。
- `ArcAbilities.java:79`、`:88` 的真实手雷入口允许此时释放；`:208` 负责现有MOD适配释放事件；`:219` 自然结束清busy。
- `GuardianActionClient.java:104` 只存当前一个Action，6替换38。
- `GuardianActionClient.java:173` 与`:216` 自然结束6后移除当前动作，没有保留/恢复仍有效38。
- `GuardianActionAuthority.java:68`、`:79` 则给新追踪者补发仍有效的原38，因此实际出现本人0、观察者38。
- `GuardianActionSequence.resumeOwned` 只接受同一已接受实例在实体重入时恢复。已接受较新6的旧观察者与从未接受6的新追踪者需要分开讨论；本次对照是后者。

生产SHA、实际main class字节与原current41编译/JAR记录一致。新探针采用独立init Gradle配置，未改变build.gradle或旧7个GameTest源码。本轮还保存并核对旧7个GameTest当前class的真实pre/post SHA；不补造此前current41未记录的测试class SHA。

## 证据文件与重现

- 回执：`build/guardian-glide-overlay-host/overlay-evidence/glide-overlay-before-1791642685461-host.json` 与对应observer回执。
- 实际完整日志：`build/guardian-glide-overlay-client-probe/run-20261010-223054/{host,observer}.log`。
- 实际launcher日志：`build/guardian-glide-overlay-launcher-20261010-before-render-ready.log`。
- 只读验证：同run下 `before-validation.json`，SHA `099298b1beee61a2c950f010305df93b21878249fbf35243621cc33df267e255`。
- 冻结：同run下 `frozen-before-evidence.json`，SHA `8246a0b97e3cf6ed1a6c3e7af132cdd98180cce45ec2b987208d753849fac237`，91份源/字节码/回执/原图/日志精确副本位于 `frozen-before-closure/`。此闭包只引用current41的明确main class与测试源码字段，不宣称复制其整个JAR递归依赖。

可执行入口：`tools/tests/run_guardian_glide_overlay_clients.ps1`。只读校验：`verify_guardian_glide_overlay_before.py`；冻结工具：`freeze_guardian_glide_overlay_before.py`。均为独立新工具。

推荐人工复查：host `base-glide.png`、host `after-throw.png`、observer `after-throw.png`。本轮已亲看，角色完整可见。原始前两轮 `1791642227599`、`1791642523729` 的回执/日志/图与失败验证均保留：前者相机未指向角色，后者新实体已收到动作但该角色尚未渲染；它们不能作为远端视觉通过证据。第三轮等待真实 `RenderPlayerEvent.Post` 后再排两帧捕获，26项验证与原图一致。

## 最小修复方向（尚未实施）

在客户端保留被6覆盖的有效普通38的exact actor、原instance、clip和Motion，6结束后恢复原始时间采样；不降低协议19publication high-water，不以旧START重播恢复。对应STOP需退休被覆盖项；CLEAR即使不能停止较新top，也必须退休较旧base。死亡、世界切换、落地、非法移动状态和logout清理必须同时覆盖base。

持续超能同cast阶段、落地39与投掷的优先关系，以及已看过throw的观察者重入，继续作为独立边界。本次不把普通38→6的复现推广为全部动作混合或持枪兼容验收。新版原生技能完整样例仍为0。
