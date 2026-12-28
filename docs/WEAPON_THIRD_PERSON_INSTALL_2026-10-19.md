# 全武器第三人称绑定与安装（2026-10-19）

## 当前安装：原版第三人称武器动作补齐

2026-10-19 14:41 后的更新已覆盖下述旧版安装。用户要求所有武器缺失的原版第三人称开镜、射击、换弹和拔枪动作补齐，并明确不需要测试。本轮只做原版数据转换、接入、编译和包内容指纹核对，没有启动游戏、测试或截图采集。

覆盖完整注册清单的 71 个条目（66 个枪械/弓条目、5 个剑条目，包含变体及别名）：

- 66 个枪械/弓条目接入原版第三人称开镜、射击、拔枪及各自的换弹阶段；50 个弹匣换弹条目、12 个热能泄热条目、4 个分段装填条目分别绑定真实阶段。站立、蹲姿均有原版源选择记录。
- 5 个剑条目补齐原版拔刀，保留已接入的原版攻击、防御与移动链；没有给剑伪造枪械开镜或换弹动作。
- 原版身体动作来自当前 D2 构建 `245048.26.10.05.2202.v500_live.main` 的第三人称 actor `80C304B0`，经原版 primary/auxiliary 求值和 MC 骨架适配。开镜使用该 actor 所有的 `iron_sight_offset` 源动作及参数曲线。
- 修正动作路由表的步长为 32 字节（primary/secondary 各 16 字节），按原版武器族选择身体基础动作，避免按界面枪种误选上下文。
- 原版动作连接实际射击、换弹确认与分段装填消息、热能阶段、拔枪及上膛事件。泄热持续段保持原版末帧至退出阶段；停止旧持枪/开镜层覆盖新的原版身体层。
- 保留现有第一人称动作、模型与第三人称比例适配。远端拔枪/上膛消息不会再触发本地第一人称状态机。

转换结果包含 82 个不同源片段，导出 520 个运行时动作片段及 520 个参考姿态。构建包逐项核对了 1,042 个资源文件和 40 个相关编译类文件，未将这些文件检查记为实机验证。

MC 仍负责游戏事件、时间推进、人物比例以及开镜进度/视角输入适配。这次接入不代表完整复刻 D2 actor 状态机，也不代表外部地形和环境瞄准 IK 的原版输入生产者已全部重建。没有新的画面或多人实机验收结果。

正式安装：`E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`。Gradle 构建成功（2 分 17 秒，`jar --console=plain -x test --no-daemon`），受管理安装器已替换旧 JAR 并回读校验；文件大小 2,046,561,668 字节，SHA256 为 `2da06f18d19781cfc4007afe0d864337010d68d1683800bffdb7c3d2814c3d37`。

对应记录：

- `E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/catalog_coverage.json`：逐条动作覆盖及源选择。
- 同目录 `package_inputs.json`：本次冻结资源指纹；`runtime_export.json` 和 `aim/runtime_export.json`：动作/开镜转换记录。
- `E:/destiny2mod-workspace/releases/catalog-native-body-actions-20261019-build.json`：构建与打包核对。
- `E:/destiny2mod-workspace/releases/catalog-native-body-actions-20261019-install.json`：正式安装、回读指纹和旧版本备份。

## 之前的基础持械绑定版本（已被上述安装替换）

以下保留旧版本记录；其中“本轮”“当前”“最终结果”均指 SHA256 `a07916fd...` 的旧版，不代表上述动作补齐版本。

用户明确要求覆盖 MOD 内全部武器、构建到正式 mods 目录，并且不再测试。本轮没有启动游戏、自动化测试或截图采集。

当前 `assets/destiny2_gunpack/index/guns` 有 71 个条目（包括变体及旧别名），不等于 71 种不同枪型。全部类型已匹配现有原版基础身体动作的站立、移动、蹲姿上下文；5 把剑由独立 `SourceSwordPose` 接管。

本轮修改：

- 阻止 `InnerThirdPersonManager` 在已有原版身体/刀剑展示时再次写入旧持枪姿态。
- 63 个枪械/弓条目使用武器自有 grip/support；其中 50 个旧条目新迁移到掌心与左手支撑约束，并补自己的内部待机姿态。保留源动画、模型、比例和已接入机械层。
- `mindbendersambition`、`mountaintop`、`weapon_1946491241` 三个旧模型没有当前具名 source mounts。为其接上相同原版身体入口，但握点采用各自现有模型的 `thirdperson_hand`，以模型 SHA 绑定。没有将这个 MC 模型定位声明成原版 D2 socket。
- 5 把剑既有原版动作链保持，未覆盖其动作或模型。
- 安装工具支持明确声明目标原先不存在的首次安装，并保持新包哈希、并发写入检查和原子替换。

边界：这完成的是全注册清单的原版基础身体动作与持械绑定。枪械专属第三人称 ADS、换弹、拔枪身体层仍未全部恢复；既有状态门控保留，不能将静止握持适配称为这些动作已接入。未做新的实机或多人验证。

绑定回执：`E:/destiny2mod-workspace/releases/catalog-third-person-20261019-bindings.json`，含全部 71 条、103 个资源写入指纹和受管理的旧资源备份路径。运行资源只有 mounts 与 internal held-rest 改动，没有重写几何或第一人称动画。

构建使用 `gradlew jar -x test --no-daemon`。本机 JDK 的 AF_UNIX 管道连接报 `Invalid argument: connect`；仅对这次构建设置不存在的 `jdk.net.unixdomain.tmpdir`，使 JDK 自己回退到 TCP 管道，未改变系统或游戏启动配置。

正式安装目标：`E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/mods/destiny2mod-1.0.0.jar`。最终构建与安装指纹记录在同工作区 releases 下的 `catalog-third-person-20261019-install.json`；以该回执的 `installed` 字段为安装完成依据。

最终结果：Gradle 构建成功（2 分 22 秒），已通过受管理安装器安装，目标原先没有 MOD JAR。新 JAR 为 2,038,821,093 字节，SHA256 `a07916fd17150ec8361872fcf078855bcd71f3e1d52ab5e0c38108b94bcac798`；安装回读指纹一致。仅核对包内 204 个必需条目及 103 个绑定资源字节，没有运行游戏或测试。
