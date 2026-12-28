# 枪械动画资源与 GeckoLib 缓存隔离

客户端 8 GB 堆资源重载失败后，`build/requested-weapons-20261007/client-oom-histogram.txt` 的存活堆记录约 740 万 GeckoLib Keyframe。当前资源中，`destiny2_gunpack/animations` 的 109 个文件合计 1,074,714,804 字节，其中 52 个 `_native.animation.json` 合计 385,658,797 字节；`tacz/animations` 另有 2 个文件。这些枪械曲线由本 MOD 的 BedrockAnimationLoader 消费，不应再作为 GeckoLib 敌人动画烘焙一份。

依据是当前依赖 `geckolib-neoforge-1.21.1-4.9.2.jar` 的 `javap -p -c software.bernie.geckolib.cache.GeckoLibCache`：

- `lambda$loadResources$7(ResourceManager, String)` 对给定路径调用 `listResources`，接受全部 `.json`。
- `lambda$loadResources$9` 为返回 Map 的每个资源提交异步烘焙。
- 公开 `registerNamespaceExclusion` 的检查位于 `lambda$loadResources$10`，发生在提交所有烘焙之后；它不能阻止误解析及临时堆分配。

`GeckoLibGunAnimationIsolationMixin` 在发现 Map 返回时过滤且仅过滤 `animations` 下的 `destiny2_gunpack`、`tacz` 命名空间，先于逐文件异步烘焙。没有迁移或删除任何资源，没有改变 BedrockAnimationLoader；`destiny2mod` 的地行者、堕落者、运输舰动画及其他 MOD 的 GeckoLib 资源仍保留。geo 模型扫描不受此过滤影响。注入绑定当前依赖 4.9.2 的合成方法；以后更新 GeckoLib 时须重新核对方法，而不是静默忽略失效注入。

重载日志 `[GeckoLibIsolation]` 输出发现总数、排除枪动画数、保留总数和保留的 `destiny2mod` 数。2026-10-08 实际客户端已经记录 `discovered=119, excluded_gunpack_tacz=111, retained=8, retained_destiny2mod=8`，隔离确实执行；后续 jcmd 存活堆中大量 GeckoLib Keyframe 已消失。该证据只证明第一条错误解析路径修复，并不代表完整资源重载成功。

随后完整客户端发现第二处峰值：自有 JsonDataManager.prepare 缓存全部目录 JsonElement，再由 apply 构造全部 POJO，两套对象同时驻留。原 `geo_models` 还有 59 份模型，合计 618,857,847 字节；动画/mesh 列表的 JsonTreeReader→POJO 转换继续出现 OOM。日志与堆证据为 `build/requested-weapons-20261007/requested-batch-client.log`、`client-oom-own-loader-histogram.txt`。

仅 ClientAssetsManager 的模型与动画两项改用 StreamingJsonDataManager：后台逐文件 Reader→原始类型 POJO，两个大型 listener 共用 prepare 锁，转换并发固定为 1；barrier 后只安装 typed Map。Generic/CommonData/Display 和网络 JSON 缓存保持原实现。原 AnimationKeyframes 自定义解析器仍可使用单个曲线通道的局部 JsonElement，不再缓存完整目录 JSON 树。

BedrockAnimationManager 逐条流式读取 display/guns 的 `animation`、`default_animation`，这是 GunDisplayInstance.checkAnimation 实际查询资源的两个入口。只有引用扫描完整且没有任何 display 根引用时，才跳过 destiny2_gunpack 的 `_native` 审阅副本；显式引用优先、其他命名空间保留、扫描失败保守保留。源码文件与 ID 路径均未移动或删除。当前真实资源引用账本 `batch-perks/animation-memory-audit.json`：56 个 display 根、113 份动画；可跳过 52 份未引用副本，385,658,797 字节；保留 61 份，698,338,915 字节。

独立 Java 21 编译通过。256 MB 独立 JVM fixture 检查通过：真正流式 Reader、两个 loader 并行请求仍最多一个转换、reload 去除移除资源、显式 native/default 引用与外部 pack 保留、坏引用扫描不剪；真实 rifle_default 的动画名/循环/时长/三个通道关键帧及插值与旧 Tree 解析一致，mesh 的位置、UV 和面索引一致。记录 `batch-perks/streaming-loader-check.log`。

完整客户端已通过：59 份模型和 61 份动画实际加载完成，新七把武器逐把真实输入、射击、瞄准与原始音频启停通过，随后两把追踪枪四个视角的光束渲染测试也通过，均未再次 OOM。完整日志分别是 `build/requested-weapons-20261007/requested-batch-client.log` 和 `beam-client.log`，实际结果是 `build/fallen-client-smoke/requested-batch-acceptance.json` 与 `source-beam-acceptance.json`。这是当前资源集和默认 8 GB 堆的运行结果，不承诺任意外部枪包或更小堆的内存上限。
