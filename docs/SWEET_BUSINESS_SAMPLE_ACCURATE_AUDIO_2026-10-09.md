# 糖果生意 mode 4 连续 PCM 音频

本次接通最新资源中 `80D53DA1 / 47131382` 的本地、远端随机连续列表。此前依赖 render 检查上一声音是否结束，再调用下一次 play；现在单个实际声道连续读取 PCM，原片段之间没有帧调度空隙。原 `fTransitionTime=1000` 保留，不当作一秒触发器或 crossfade。

## 实现范围

- 两个转换入口统一使用 `bind_sample_accurate`。仅接受原 mode 4、各 choice 的完整 mix 相同、sound event 对应单个默认音量/音高文件的列表。资源路径从 sounds.json 解出，未按武器名称写死。其他列表保留明确未准入原因。
- 保留原权重、avoid-repeat、片段和 RTPC。首段选择后将 selector 移交音频线程，继续从同一个 PCM 流读下一段；不存在每帧重开声音、插入静音、混入其他武器音频或重新编码 PCM。随机数由 MC 提供，没有声称恢复原 Wwise PRNG。
- Minecraft 的 JOrbis 解码在 IO executor 上执行。同一资源的不可变 PCM 在实体之间共享，活动声道继续消费原 gain/pitch 曲线。声道使用普通 effect source pool，避免占满数量较少的音乐 streaming pool。
- 解码有界读取，单片段最多 8MiB；缓存采用 LRU，最多 64 条 / 64MiB。该值是缓存驻留上限，不包括仍被活动声音持有的 PCM、在途解码及 host 的音频缓冲。当前本枪实际缓存约 1.55MB。解码或格式失败会报告原因并在主线程停止声音，避免占着无声声道。
- 切枪、换弹、移除和 F3T 沿用实例生命周期；停止后不再排队，OpenAL buffer/source 由原 Channel 清理。重载即使复用 ResourceManager 也失效 PCM 缓存。

## 验证与边界

生产 PCM stream 的单声道/双声道、不同读取尺寸和片段内外边界共比较 3,963,408 字节，完全一致；另验证停止、不匹配格式拒绝和排队/实际完成的区分。严格准入、原 RTPC 和 sustained 回归共 15 项通过。

实机证据直接来自 OpenAL 已处理 buffer 和实际 PLAYING 状态，预排队数量不当作已播放。首次测试要求单个正常弹匣连续完成十段，实际换弹前完成九段，因此测试阈值改为至少八段实际完成；没有改变正常弹匣、原声音时长、射速或换弹逻辑。失败日志保留为 `business-gapless-vanilla-attempt1`。

无光影完整流程 `business-gapless-vanilla-final` 已通过：172 次服务端确认射击、2681 个实际 render 帧，单 voice 完成 9 段、处理 624000 音频帧、243 次实际 PLAYING 检查；全程观察的本地/远端 underrun 为 0、GL 错误为 0。最高实际 pitch 1.7817974，单 voice 最多 288 次声道参数更新。四组声音 gate、真实补弹、HIP/ADS、停转、切枪、离屏远端、迟到异实例消息及活动声音重载均通过。8 个文件只解码一次，重载前缓存 `[8,12,8,1548492]`，重载后 `[8,12,0,0]`。

这是原列表数据在 MC 的连续 PCM 适配，不是整个原 Wwise mixer/scheduler 的执行证明。`source_native_scheduler_executed=false` 保留。原 `39FD3B24` / `D6FA8024` 输入、其余 property/bus/DSP、原最大射速 modifier 仍未恢复；15/s 上限继续作为已获准补充值记录。BUSINESS-04 保持开放，不能因本次连续衔接关闭整个条目。

本轮弓审查修正了定位方向：三一 52 的 `8B1CAF28` 是 `80808764` 标量接口，真实 setter 为 `8F090/8EE40`，不能拿向量 writer 当其来源；三类 namespace runtime 已锁定，其中十二槽是 `player_0..11` 玩家桥。两项都没有证明本枪实际 publisher。三个弓输入缺口仍保留，未填零、未跨 owner 套值，见 BOW_CURRENT_NATIVE_INPUTS 与 BOW_RUNTIME_NAMESPACE_BINDERS 专项。

## Photon 与最终安装

`business-gapless-photon-final` 完整流程 PASS：172 次服务端确认射击、2687 个实际 render 帧；单 voice 完成 10 段、处理 672000 音频帧、243 次 PLAYING 检查，全程本地/远端 underrun=0、GL 错误=0。最高实际 pitch 1.7817974，单 voice 最多 138 次声道参数更新。缓存从 `[8,16,8,1548492]` 随真实重载变为 `[8,16,0,0]`。测试 wrapper 恢复临时开发配置，用户光影配置未修改。

2026-10-09 18:01:58（UTC+8），标准 `check build verifyGunDataParity` 通过，核对全部 10,485 个当前资源、1,774 个生产 class 与 JAR 逐字节一致。之前通过的弓/原 RTPC 生产 class 与旧安装包逐字节相同，既有弹体/射线 profile 保持原指纹；本次没有重跑弓 36 场，不将历史回执写成本次新测。

已安装至 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`，1,274,678,566 bytes，SHA256 `204cb9e15148d49ee95f6e14b1cc2da1cbf6b011f493708823335a165bc09731`。原 JAR 保存在 `build/business-gapless-20261009/previous-installed-20261009T100158Z.jar`。正式构建日志和完整安装回执在同目录，后者为 `install-acceptance.json`。开发 smoke 未打入正式包，未使用旧导出路径，未制作分发压缩包；运行中的游戏需重启加载。

最新重编更新的 42 个 OGG 容器字节与旧包不同，额外将旧安装备份及新安装包的全部 42 个文件解码比较：采样率、声道、帧数及 int16 PCM 全部一致，共 4,268,802 音频帧。此次改的是调度与播放衔接，没有改动这些原片段的已转换音频内容。回执：`build/business-gapless-20261009/audio-pcm-baseline-parity.json`。
