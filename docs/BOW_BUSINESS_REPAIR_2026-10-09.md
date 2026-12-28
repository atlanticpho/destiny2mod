# 三把弓与糖果生意：原动作、动态输入及声音修复

范围为用户点名的 BOW-01～04、BUSINESS-01～04。资源取当前工作台最新版来源；本轮没有执行旧导出或用旧导出成品作对照。以下分别记录已恢复的源运算、MC 事件适配和真实客户端证据，不把解码成功等同于全部视觉还原。

## 弓的动作与状态

覆盖 Ticuu's Divination（3260753130）、No Turning Back（720351794）、Trinity Ghoul（814876685）。问题并非仅有瞄准开关：原瞄准补箭 `80A8A20B` 没有进入导出；空中分支覆盖拉弓；持续 hold 没有独立时钟。

- 已增加 `iron_sight_reload_full/empty → 80A8A20B`，保持实际持续 ADS 权重，补箭后继续拉弓。每弓新增该原片段；原有每文件 24 个 animation entries 保持原值，共审计 22 个文件、528 条原动作。
- 已接原空中 `jump 80A8A20D` 的 25 号自有层 `80A8A21E`。空中腰射继续使用原 jump 分支并叠原拉弓层；不能为了通过测试把它改成地面动作。空中 ADS 使用自己的原瞄准分支。
- 原 14 号 hold 层：HIP `80A8A202` 长 1.6 秒、ADS `80A8A206` 长 2/3 秒，分别按原 mode 3、`1:105` 速度推进和循环。原 `1:104` 权重保留；`3E146348` 的游戏端生产者仍以明确 MC 满弦输入适配，不宣称恢复了整套原状态选择器。
- 交接快照同时冻结充能、权重和独立 hold 时钟，避免旧动作继续读取新请求的输入；每帧缓存一次不可变时钟表，通道取样不重复分配。

原新片段仍使用现行 `SK2999_original_x64_compatibility` codec 后端采样当前资源。`latest_executable_parity_verified=false`、外部 IK 未实现；这不是回退旧导出，也不能声称最新游戏完整执行器已复现。

## 弓的原材质运算

从当前 245048 映像（SHA256 `351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`）恢复 `80802CE8` 实际 getter 5/7/8/9 和状态字段：首段充能、第二段七秒时钟、第三段/最终状态、取消 state 8。三把各自原取消罚值、衰减率和恢复时间从 owned 参数读取。MC 的实际有效充能请求、释放、射击、打开背包取消、武器实例/槽位和世界是事件入口；这些表现值不授权射击。

原 variant 46 箭光已恢复，没有用 epsilon 绕过原零宽分支。stateless 后代在每个 render 重新读取当前输入，插值与反馈只按原固定时钟推进；修正共享 DAG 的 checked/active 集合污染，避免合法后继被误判循环。第三人称取消可从当前同实例 HELD 图取 profile；远端会话使用服务端现有 fire-on-release 最长 1200 ticks 合同，继续响应真实 stop/release，不在原七秒阶段结束前擅自清除。

另外在当前映像实际 object VM `0x443750` 中恢复 `0x28 = splat_x` 和 `0x47 = Spline8ConstChain`。两个生产 Expression 执行器的原 float32 分组、XOR 符号操作与链式 fallback 已对齐；No Turning Back 的 `D9ED22AC` 不再中性化。三一的已知 D9ED 消费同样保留原表达式。几何、UV、权重、采样器、顶点色和已验采样元数据受安装检查保护。

后续已恢复 47 体层 `50BC8D0A` 的实际父角色方向 getter，详见末尾追加交付。仍明确中性、不能声称全部动态层闭合的是：三一 52 的 `8F1C92AD ← 8B1CAF28`、Ticuu 49 的 `DC11C6CF`、三一 54/55 的 `3592477A`。BOW-03 的箭光及已知曲线修复不关闭这三个 producer。

## 糖果生意

源 `80CF753E` 的四组条件声音此前被 immediate-root 筛选整组跳过，现通过标准转换入口 `source_sequence_audio.py` 输出，安装 42 个原 OGG、34 个新增事件。

| 原资源 | 实际原条件与消费 |
|---|---|
| `80D53DA1` | equipped + firing；机械循环、原随机列表及收尾 |
| `80D53D9E` | `(0.3 * capacity - rounds_loaded) * equipped > 1.0001`；没有 firing 祖先，低弹量停火时不强行撤掉 |
| `80D53DA4` | 原热量 rise .05/s、fall .085/s，超过 .5001 进入 |
| `80D53DA7` | spin fraction 超过 .9799，进入/退出后可重入 |

两块原 mesh 的材质 `80CF6829`、variant 41、outputs 6/10/12 原本消费 `BF74EA1A`，现已恢复六个原 AST 消费。停转的灰色与满速橙色、强度 0→1 是原 TFX 运算；声音与材质共同读取同一 spin 输入。

独立转轮 `80A8B76D` 继续使用原 `.45044684410095215s` 下降半衰期；没有编造“停止动画”。时钟在离屏时继续推进，松手后减速并停在最终角度，HIP/ADS 切换或每次射击不重建它。远端使用实际通知中的 accepted cadence，不从未同步的远端附件猜间隔。

音频会话按世界/实体/槽位/实例归属。本地每帧读取当前栈，远端每次通知刷新栈；播放完的单次声音释放引用。真实 draw、切枪、移除、换世界和资源重载清理声音与 spin。换弹打断 firing phase，但保留同实例原热量 State，按原 .085/s 自然下降；低弹量声音也只随实际补弹输入退出。资源重载不依赖 ResourceManager 对象身份变化。203 KB 音频 profile 按资源 ID 缓存，包含 missing/failed 结果；shader 注册重载显式失效，避免每发重读和解析。

本轮进一步恢复原 `BF74EA1A → 80CEA566 → 80802A9B selector 12` 的当前 getter 和 writer。原起转时间为 1.75 秒，下降时间为 `1.75 / 1.5` 秒；RPM 经原 Spline4 混合两条属性。`SourceSpinUpMath` 保留原 float32 运算分组及 XOR 归约，`SourceSpinUpRuntime` 让玩法、材质和声音共用实例时钟，代替原先 1.38 秒线性适配、每枪间隔累积和断档归零。客户端用不取模的 double 时钟，服务器由实际确认射击、扳机和可射击条件适配原 phase 1；登出清理服务器会话。原 modifier 尚未解出的 900 RPM 上限保留已有授权补充值，并标记 `native_max_rate_recovered=false`，没有冒称完整原调度器已移植。

严格实机准入另发现并修复三个集成遗漏：客户端 assets 与服务端 data 的枪数据必须一起安装；加速 producer 必须同时安装本枪 owned barrel/translator 的八槽 `native_material_firing` 依赖；MC 的 `Entity.equals/hashCode` 按实体编号比较，集成服客户端与服务器玩家编号相同，原 common WeakHashMap 会跨端覆盖实例时钟。现在按 logical side 分开容器，清理也对应各端。通用转换、打包和验证入口已加入依赖与双副本检查，不只手动修当前枪的成品。

后续已接入本枪可绑定的原 RTPC 音高/音量曲线，详见末尾追加交付。其余实际缺口是两个原音频输入、其他未执行的属性/总线/DSP，以及 mode 4 的逐采样列表衔接；原随机列表/avoid 规则保留，当前以 MC 实际 voice-end 调度。mode 4 是 SampleAccurate，不能把其 `fTransitionTime=1000` 当成每秒触发或淡入淡出。本枪实际 18 条 action 没有 Seek，因此 Seek 不是本枪的交付卡点。原 RPM 最大属性的额外 modifier 来源仍与授权补充值分开记录。

## 验证与证据

- 原控制数值：126 个冻结交接、30,618 个通道检查、288 个独立 hold 消费帧、6 个 ADS 补箭计划及 3 个原空中层；hold 时钟误差 0，快照最大误差约 1.19e-7。
- 当前原 getter 受控执行 1,440 案，返回四分量及 valid flag 均逐 float32 一致。生命周期的输入事件由 MC 显式适配，未冒称全部原 caller 恢复。
- 当前完整 object VM 与两个生产表达式执行器：11,214 个有限案 × 两执行器 × 四分量逐位一致，覆盖普通 Spline4/8、链式曲线、splat、非均匀分量和边界。
- 原 46 PS DXBC 与生产 GLSL：72 案，含原零宽、1/3/17 像素尺寸，最大归一化误差 0。源完整着色器运算与生产层分开验收。
- 当前原 VM → 原 TFX → 原 PS DXBC／生产 GLSL：360 个 variant 47 样本通过，最大归一化误差 0.0047151（阈值 0.005）。对照使用受控固定点表达式目标；D9ED 原 rise/fall=6 仍由生产固定时钟消费，不冒称 GPU 检验执行了原生命周期调度器。
- 糖果生意当前原 getter/writer/RPM：8 个 getter、514 个 VM、108 个 rise/fall、771 个 RPM 消费、2,700 个连续帧及 phase 分支受控执行通过。新 Java 生产数学独立复跑 108 个时钟及 771 个射速案，逐 float32 位一致。
- 糖果生意现有 HIP/ADS 控制器在当前源码重跑 60 个原执行器样本、480 个骨骼通过，最大源位置差约 6.82e-6 模型单位。
- 真实客户端最终：三弓无光影/Photon 各 18 场通过，共 36 场、GL 错误 0。实际服务端确认射击、连续 ADS 最小值 1、原 ADS 补箭采样、原独立 hold、空中腰射 jump 自有层、跳跃、真实背包取消及超过七秒的第二/第三原阶段均覆盖。回执为 `bow-vanilla-delivery`、`bow-photon-delivery`。
- 糖果生意实际客户端覆盖长连射、四原声音门槛、真实 SoundManager active、HIP/ADS 连续时钟、停转、实际补弹、切枪/重新装备、真实 tracking 消息驱动的离屏远端、实体移除和活跃声音资源重载。远端是表现探针，不冒称 NPC 战斗测试。

最终 source producer 实机回执为 `business-source-vanilla-delivery`、`business-source-photon-delivery`：两条均 PASS、173 次服务端确认射击、四个原声音 gate 全部触发，客户端/服务器 spin fraction 均达到 1，服务器原曲线消费值从 6 到 15 发/秒；GL 错误 0。无光影实际观察 2,706 个 render 帧，Photon 2,651 帧。实际自动换弹各补弹一次；离屏远端通知停止后时钟仍推进、移除后清理；真实资源重载前 audio profile cache 为一次读取、超过 200 次复用，重载后缓存和原声音 session 均清空。资源和条件声音实际被消费，不仅检查 JSON 或调用 SoundManager.play。

证据入口：`build/bow-state-repair-20261009/`、`build/bow-native-inputs-20261009/`、`build/business-completion-20261009/`、`build/bow-business-repair-20261009/`，实际截图/回执在 `build/fallen-client-smoke/{bow,business}-cycle-runtime/`。

最终构建及安装结果由 `build/bow-business-repair-20261009/install-acceptance.json` 记录。只有其中通过的最终场景用于关闭相应功能；早期 fixture 观察了错误服务端事件、未恢复客户端选中槽和仅观察远端同步 reload 字段的失败均保留，不计为通过。Photon 测试使用实际包和原配置，测试后开发配置逐字节恢复，用户配置未修改，没有关闭 TAA，也没有制作分发压缩包。

## 本轮交付

2026-10-09 15:46（UTC+8）构建、核对并安装完成：

- `check build verifyGunDataParity` 通过；全部 10,485 个当前资源、1,759 个生产 class 与 JAR 逐字节核对通过，开发 smoke 类未打包。
- 安装到 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`，SHA256 `d09a0ffef94776181d35bc0942e23705e2ec56d33d4609809a94e90d3d09612d`。
- 原安装 JAR 保存在 `build/bow-business-repair-20261009/previous-installed-20261009T074617Z.jar`；之前已验的弹体/射线 profile 指纹保持原值。
- 已关闭 BOW-01、02、04 与 BUSINESS-01、02、03；BOW-03 的四个剩余 producer 和 BUSINESS-04 的原最大射速 modifier／完整 Wwise 调度继续明确开放。

这次新增三次严格运行失败分别暴露并促成修复 assets/data 漏同步、owned firing 依赖漏装、集成服跨端 Entity.id 会话覆盖。原日志分别保存在 `business-source-vanilla-attempt1/2/3`，最终仅 `*-delivery` 的四条 PASS 回执用于验收。已安装不等于将仍未知的原输入宣称为完整还原。

## 2026-10-09 后续：原 RTPC 与父角色方向贯通

糖果生意此前仅接通声音门槛和静态音高，本次进一步从当前原程序恢复曲线建表、插值和 linear-muting dB 缩放，并按本枪实际 bank 150 的原数值枚举处理 Volume/Pitch。标准转换器编译 42 条可绑定 RTPC 曲线消费；原 spin、heat、firing、同 owner 的 DC 插值及 parent ADS 输入进入每个实际 voice 的 mix。播放前即应用初始 gain/pitch，播放期间按渲染时钟更新真实 Minecraft 声道，保留声音分类及距离衰减；值未改变时不重复提交。转换后的 runtime profile、原 OGG 和作者 resourcepack 同步，避免后续标准安装覆盖成旧资源。

当前原建表与 converter 对生产 Java 的 1675 个样本逐 float32 位一致。四项新增原 bank/curve 身份、数值和版本拒绝回归通过；现有同目录测试共 12 项通过。实际声音通道双模式已在 `business-rtpc-vanilla-final` / `business-rtpc-photon-final` 验证：173 / 171 次服务端确认射击，实际 pitch 从约 .945 连续到 1.7817974，单 voice 最多 280 / 132 次真实声道参数更新，四原 gate、实际补弹、离屏远端、切枪与活跃声音资源重载均覆盖，GL 错误 0。该声道证据不同于仅调用 play 或只检查 gate。

独立复核另找到并修复迟到异实例换弹消息：原 interrupt 只核对当前 session 仍被手持，随后会把其他实例的 stack 写入该 session。现在序列声音入口和远端 reload 消息入口都检查武器实例；旧实例消息不能改变当前声音、热量或播放当前不属于该实例的换弹音。实际 tracking 回归和新安装指纹见下方最终交付追加。

三一食尸鬼和一去不返的 `50BC8D0A` 也已从原 parent `5F6317D5:369E2D86` 追到实际 FP actor binder、`80802E74 selector 59` / getter `C0390`。原函数计算 `[atan2(y,x), atan2(-z,sqrt(x*x+y*y)),0,0]`；它读取方向角，不能用拉弦量代替。MC 将当前 actor view direction 按既有逆坐标基 `(-z,x,y)` 适配，每个 render 更新无状态后继，不重复推进反馈或插值器。单位方向和弧度不乘模型 16/38 缩放。缇可当前 owned 图没有该消费，不为它额外注入此输入。

实际当前 getter/有效性/Windows CRT 对照 519 案，生产 Java 最大角误差 `1.1920929e-7`；生产 State 的共享 DAG、四分量、逐帧方向刷新及反馈/插值不重推进回归通过。通用编译器同时逐文件校验本轮 live 重导的 11 个正依赖 SHA；明确旧 discovery fingerprint 与当前 packages fingerprint 不同，不能声称整个旧缓存都已经重新验证。三份局部安装保持几何、UV、贴图采样和原动画指纹，编译缺口为 0。证据：`build/bow-native-inputs-20261009/actor-direction-current/`、`actor-direction-state-runtime/report.json`、`actor-direction-installed/`。

当前 BOW-03 仍有三个未恢复 producer：三一 52 的 `8B1CAF28`、缇可 49 的 `DC11C6CF`、三一 54/55 的 `3592477A`。同 hash 的其他武器 producer、getter 存在及 setter 接口注册均不授权猜测本枪输入；缺口继续明确保留。糖果生意同 hash 的 DC 有本枪自己的原插值来源，不能跨 owner 供给缇可。

BUSINESS-04 已执行上述 42 曲线，但实际 `39FD3B24` / `D6FA8024` producer、其他 RTPC property、总线/DSP 与原 mode 4 SampleAccurate 的逐采样队列仍未恢复。当前实际 owned 18 个 actions 没有 Seek，Seek 不是本枪卡点；mode 4 的 1000 字段也不代表固定每秒触发或交叉渐变。最大 RPM 已定位通用注册/属性链，尚无该枪实际 modifier entity；原上升/下降和 6/s 基数继续使用，15/s 上限仍标明获准补充值。研究边界详见 `SWEET_BUSINESS_NATIVE_RATE_MODIFIER_AUDIT_2026-10-09.md` 与 `BOW_DEFAULT_NAMESPACE_OWNER_AUDIT_2026-10-09.md`。

最终实际回归回执：

- `bow-direction-vanilla-final` 与 `bow-direction-photon-frame-final`：三弓各六场，共 36 场 PASS，包含持续 ADS 补箭/重拉、空中 ADS、跳跃、空中 HIP、实际背包取消、超过七秒的 overdraw。三一/一去不返有实际方向消费的每场范围大于 .2rad，缇可不虚构该消费；两模式 GL 错误均 0。
- 早期 `bow-direction-photon-final` 的第七场在双方确认发射之后、尚无新 render 的 client tick 上读取 render-owned charge phase，严格归零断言失败。测试现在等待双方 ack 后的真实 `RenderFrame.Post` 再检查，保留 `phase==0` 与原取消状态为 0 的条件，没有修改生产归零逻辑或放宽数值阈值。新标签完成全部 18 场；旧失败保留、不计通过。
- `business-rtpc-photon-lifecycle-final`：173 次确认射击、2630 个真实 render 帧、最高真实 pitch 1.7817974、单 voice 最多 136 次真实参数更新。直接异实例 interrupt 和实际 tracking 的迟到异实例 reload 消息均被忽略，当前 session serial 保持；离屏远端继续推进 119 帧，再移除并清理。实际自动换弹补弹一次，`reload_requests=0`，不冒称测试按键手动换弹。四原声音 gate、切枪/重新装备、活跃声音 F3T 清理和缓存失效通过，GL 错误 0。

两模式 wrapper 均记录临时开发配置逐字节恢复、用户配置未修改，Photon 使用真实原光影包及原选项。上述实际运行不等同于未知 producer、完整 Wwise mixer 或命运 2 逐帧听感已经完全还原。

## 最终安装：2026-10-09 17:22:37（UTC+8）

`check build verifyGunDataParity` 通过。最终核对全部 10,485 个当前资源、1,767 个生产 class 与 JAR 逐字节一致；开发 GameTest/smoke 类和测试 mixin 未打包。已安装至 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`，大小 1,274,662,531 bytes，SHA256 `1fc6e5605be43e5e97acd02ec4fce99ab976b2ce4de523d3cdbbf627bd5cdb50`。之前已验的弹体/射线 profile 指纹保持原值。

原安装的 `d09a0ffe…` JAR 已保存为 `build/business-native-audio-20261009/previous-installed-20261009T092237Z.jar`。完整安装及四条最终实机回执索引在 `build/business-native-audio-20261009/install-acceptance.json`，正式构建日志为同目录 `production-build.log`。没有改用户光影设置，没有使用旧导出途径或制作分发压缩包。运行中的游戏需重启加载此 JAR。

本轮正式交付新增父角色方向消费、42 条原音量/音高 RTPC 及迟到实例消息隔离。BOW-03 的三个独立原 producer 与 BUSINESS-04 的原最大 RPM modifier/其余已列声音边界仍开放，其余历史问题也不因本次构建与局部验证关闭。

## 2026-10-09 18:01 后续：连续 PCM 衔接

糖果生意 mode4 的本地/远端两个同 mix 列表现已从逐 render voice-end 续播改为同一 MC PCM 流连续衔接，保留原权重、avoid-repeat、片段和 RTPC。标准转换和局部重编入口都从原 sounds.json 解出实际文件；不同 mix 或多文件 event 不强行准入。共享 PCM 缓存实际八文件约 1.55MB，解码失败主动停止声音；切枪、换弹和 F3T 沿原生命周期清理。

生产 PCM 比较 3,963,408 字节一致；15 项准入/RTPC/sustained 回归通过。新无光影/Photon 完整实机各 172 次确认射击、2681/2687 个 render 帧，实际完成 9/10 段，观察 underrun 和 GL 错误均 0；两模式真实音高最高仍为 1.7817974。详细实现、首次过严十段测试失败及最终通过证据见 `SWEET_BUSINESS_SAMPLE_ACCURATE_AUDIO_2026-10-09.md`。

本轮还修正三一 52 的标量 writer 定位，并证明原十二 namespace 槽属于玩家 bridge。没有找到三项未知弓 producer 的 owned 来源，没有填值。原最大 RPM 的两个精确注册 caller 也只是各自内部 property 注册，不能当作 barrel property1 modifier。BOW-03、BUSINESS-04 仍开放；`source_native_scheduler_executed=false` 保留，不能冒称原 Wwise bus/DSP 或全部运行输入完成。

`check build verifyGunDataParity` 通过后已于 18:01:58（UTC+8）安装新 JAR，SHA256 `204cb9e15148d49ee95f6e14b1cc2da1cbf6b011f493708823335a165bc09731`。全部 10,485 个资源、1,774 个生产 class 与正式包逐字节匹配，之前弓/RTPC class 与已验安装包相同，弹体/射线 profile 保持。最终回执为 `build/business-gapless-20261009/install-acceptance.json`；未更改用户光影配置或制作压缩包。
