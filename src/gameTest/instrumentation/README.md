# 渲染诊断的测试构建

正式客户端只加载 `main`。粒子提交回执、像素截图、采样查询、变换反馈、回放、额外绘制和模拟迟到事件归 `gameTest`。诊断系统属性仅由测试版本读取。常规渲染仍使用光源数据、耀斑遮挡结果、材质采样、相机反馈、骨骼变换和上传预算。手动网格显示命令与采集器分开维护。

## 构建与核对

在项目根目录运行以下命令。

```powershell
.\gradlew.bat --offline --no-configuration-cache -PgameTests verifyGameTestIsolation
```

- 独立观察器和测试专用渲染器在 `src/gameTest/java`。世界时间包的观察 Mixin 由测试配置 `destiny2mod.clock-probe.mixins.json` 加载。
- 对确实需要读取方法局部变量、紧靠绘制命令采样的测试，`prepareGameTestProbes` 用本目录的差异文件生成测试源码。每个文件的路径对应 `src/main/java` 下的同名源码。减号行来自正式实现，加号行只用于测试。测试入口与局部变量保持同一调用位置。
- `compileGameTestJava` 编译生成的版本和测试类。`gameTestHostClassesOnly` 从正式类中排除这些同名实现及其内部类。NeoForge 的测试路径合并两份互不重叠的类目录，复用正式资源。独立运行需要诊断的 Java 检查时同样使用 `build/classes/java/gameTest` 和 `build/classes/gameTestHost`，并带上运行依赖及 `build/resources/main`。
- `verifyGameTestIsolation` 校验类名冲突、缺少的替换类和误入正式路径的测试入口。普通构建用 `compileJava`，不依赖测试源码生成。性能对比使用正式类。`-PproductionSmoke` 仅供外部隔离启动脚本配合自备测试源集使用，该脚本需替换测试源目录并只引用正式接口。
- `tools/tests/SourceOpaquePreparationChecks.java` 需要测试版本的图集统计。`tools/tests/NativeProjectileResourceChecks.java` 会访问测试专用的冰影附加层。其余直接核对生产几何、上传和粒子存储的检查使用正式类。

## 维护

修改正式逻辑后运行隔离校验。若测试采样点附近有改动，构建会在上下文无法匹配时报告文件和行号。以最新正式文件为基准，在临时副本中放回所需的测试语句，重新生成单文件标准统一差异（UTF-8，三行上下文，保留空行前缀）。不要把整个生成目录加入源码管理。新增无需局部变量的检查优先写成独立测试。

在测试中启用截图、查询、模拟延迟或重放会改变实际执行成本。测试数据需写明启用的采集项。正式渲染的性能结论还要结合独立客户端、相同世界和相同光影设置复查。
