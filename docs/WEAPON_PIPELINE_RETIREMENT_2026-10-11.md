# PIPE-01 旧入口与验收来源收口（2026-10-11）

本项工具实现与入口验收完成，原总清单保持“修复待验收”，等待用户确认。PIPE-02 最新版 clip codec/control-rig 解码迁移仍开放；禁止旧路径不等于迁移完成。

## 实际修改

- 旧 batch、山巅专用动作/组装/校准/安装、native 家族重建与旧缓存预览停止执行，包括空目标目录。
- 工作台 HTTP、Python 方法、新建/续跑/批量 CLI 在创建任务、复制目录、更新 latest 和安装前统一执行策略。整枪包及共享 grenade 安装助手不能用历史包名绕过。
- 对直接读取历史 NPZ 的重导/验收入口增加前置限制，包括弓握持、刀剑导入、ADS参考、相机/精度重写；纯数学、原字节事件读取、当前原指令执行、GPU 像素捕获保持可用。不得把旧缓存作新的原算法正确性对照。
- 原始资源分析、材质与准星包从当前游戏包重新提取，取消默认复制旧 converted/animation_research；分析图使用隔离目录，停止混入旧山巅验证图。
- 工作台不再从历史成功报告推断可直出/安装，移除旧批量选项，动作按钮明确不可用。没有自有 latest 指针时，不再回退山巅历史项目。README 顶部明确覆盖下方历史命令与旧 buildid。

## 当前来源与保留

本地 Destiny 2 Steam build **25753312**，EXE SHA256 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`。这是本机当前安装证据，未将旧文档 buildid 当当前版本。

`build/weapon-repair-next-20261011/pipe-import-provenance.json` 逐项登记全部 **56** 个当前枪械索引及其模型、动画、运行资源的指纹和可找到的旧来源指针。全部保留为既有导入，不倒填“最新版动作解码验证”。清理的是默认入口和当前验收资格，没有删除来源证据、重导或覆盖用户手改。

PIPE 阶段对 `src/main` 的完整起始指纹比较为 **0 改动**。安装 JAR SHA256 仍为 `261c34b8456d4d2a067ab9977e2ebe0fcd1b6fcdcdcc42065120995a07f0bff8`；工具修改不需游戏加载。

## 新鲜验收

- Python **35 tests PASS**（含公共入口子案例、13个独立CLI新建/续跑/预览调用、11类真实HTTP拒绝、既有文件不变、材质重新提取及源元数据回归）。所有旧导出调用均在入口终止，没有执行旧后端或旧输出比较。
- 新增最窄历史缓存入口清单：`new-entry-guards.json`；入口无有效路径时即应报 PIPE-01/02，证明不会先创建目录或读取缓存。
- 对山巅、神性及无既有产物条目的真实工作台详情读取，历史报告仍可见，但当前安装/直出权限均 false。回执 `pipe-workbench-existing-reports.json`。
- 工作台 JavaScript 语法检查通过。本项未声称浏览器视觉验收或 Minecraft 画面验收；它改变的是开发工具的路由与文件准入。
- 日志 `pipe-tests-first.log`、`pipe-tests-second.log`、`pipe-tests-third.log` 按次保留。源码及正式包相关最终检查在后续武器交付统一执行。

## 保留边界

PIPE-02 仍阻止全新整枪动作转换；已有 MOD 生产动画继续使用当前已安装资产，后续刀剑/弓运行逻辑修复不应触发重新导出。禁止删除动态/透明层、回退已验收性能或修改用户游戏配置。PIPE-01 不宣称所有原动作已由最新版算法重新解码。

最终34项验证回执为 `pipe-tests-final-retry.log`。`pipe-tests-final.log` 保留一次测试读取UTF-8图文件误用Windows默认GBK的失败，显式指定UTF-8后通过；该失败未执行旧导出。

旧原生比较复核补充：37个SK2999比较函数入口（36个CLI）也已停用，包含旧剑code4/47对照、旧HUD/相机/后坐VM比较。当前字节读取、纯数学helper与当前原函数研究保持可导入；神性cooldown工具的纯源审计保留，仅旧image对照分支拒绝。最终35项回执为 `pipe-tests-old-comparison.log`，其中36个旧CLI均在解析参数/加载旧VM前拒绝。

最终完整入口回执为 `pipe-tests-complete.log` / `pipe-acceptance.json`，补充覆盖ADS旧hip rebase、缓存相机对照与progressive导出前置限制；仍35项测试全通过。

11:38 在新增当前刀剑窗口编译接点后重新运行，同样35项通过，回执 `build/weapon-repair-next-20261011/pipe-final-after-windows-second-receipt.json`。`source_sword_package.build()` 仍在任何源读取/姿态操作前执行 PIPE-02 门禁，未解锁整枪导出。首次复跑的包装脚本误用了缺少 SciPy 的系统 Python 且漏了 pipeline 模块路径，导入失败记录保留为 `pipe-final-after-windows.log`；改用项目既有 bundled Python 与 `build/weapon-tools/python` 后通过，没有修改生产或降低断言。
