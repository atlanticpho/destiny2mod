# 同型不同实例的换弹 ACK 回归

`ServerMessageGunReload` 的本地 cancel 和 noncancel 共用入口按当前物品类型与武器 UUID 过滤。背景问题是同种枪的两份实例共享显示/动作对象，A 的延迟 ACK 若直接覆盖 `currentGunItem` 并触发或重定时动作，会影响已切换到的 B。

独立客户端入口为 `SourceReloadAckIdentityClientSmoke`，scope `reload_identity`。它不改 `SourceReloadDeadlineClientSmoke`，不直接调用 payload handler、身份谓词、动画 trigger 或客户端换弹标记。

实际测试顺序：

1. 服务器创建同种 Commemoration 的 A/B 两份不同 UUID 实例，真实开始 A 的换弹，保存当时实际 ACK 的物品快照及 duration。
2. 客户端发送真实热栏切换包至 B，等待原生拔枪进入 B idle；服务器也必须确认持有 B。
3. 服务器经实际 `NetworkHandler.sendToClientPlayer` 重发 A 的 ACK，后接同连接系统消息屏障。B 的 context UUID、runner 对象/速率、空 reload clock、clientReloading/时间戳及音源事件数必须保持不变。
4. 服务器正常开始 B 的换弹。当前 B 的 ACK 必须建立实际服务器 duration 对应的 clock 和换弹标记。
5. B 换弹期间再从服务器发送 A 的旧 cancel ACK；B 的 clock/runner/动作和换弹标记必须继续。
6. 等待 B 实际完成服务器装填并同步客户端弹药，核对只消耗缺少的弹药。普通 B 换弹必须发出真正 `PlaySoundEvent` 音源事件，以证明前面的“旧 ACK 没有发声”监听确实有效。

2026-10-08 **18:08:45 实际客户端 PASS**，见 `build/weapon-customization-20261008/reload-identity-acceptance.log:5532` 和 `build/fallen-client-smoke/source-reload-ack-identity-acceptance.json`。A 旧开始 ACK 被拒绝，观察窗口新增声音为 0；B 正常 ACK 接受，实际 duration 为 4300 ms；B 换弹中 A 旧取消 ACK 也被拒绝。B 保持自己的 context/clock，真实装填和客户端同步最终为 57 发、储备 1 发，正常 B 换弹产生 7 个原生音源事件；同连接三个屏障均实际收到。

简要交付证据 `docs/evidence/source-reload-ack-identity-20261008.json` 保存 PASS 行、实际网络发送记录、生产 `ServerMessageGunReload.java` 的 guard SHA256、独立 helper SHA256 及运行日志 SHA256。本子任务没有运行 Gradle，运行由主线程统一完成。
