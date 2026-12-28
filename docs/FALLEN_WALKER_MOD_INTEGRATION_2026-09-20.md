# 地行者与运输舰：首版 MOD 接入

2026-09-20。目标为 Minecraft 1.21.1 / NeoForge 21.1.233 / GeckoLib 4.9.2，项目目录中的 1.21.10 不是当前运行版本。

## 已接入

- 运输舰：依照提供的 OBJ 轮廓重构的 **40 块占位模型**，11 骨骼、240 个四边面、256×128 贴图。舰长21格、宽8格，主体高6.25格，含腹部支架高8格。可编辑文件：`../art/enemies/fallen_skiff/fallen_skiff.bbmodel`。
- 地行者：沿用现有3780块模型，380骨骼、10703个有效四边面。三张2048贴图无损拼入4096图集，未降低原像素密度。原始完整 BB 文件未修改。
- 注册 `destiny2mod:fallen_skiff` 与 `destiny2mod:fallen_walker`，服务端管理运输、生命、护甲、状态与存档，客户端渲染和播放动画。运行资源含52段主体动画、15段独立武器动画。
- 运输流程：驶入→悬停→舰腹倒挂释放→翻正落地→运输舰离开。倒挂动画本身已经翻转，没有再增加180度旋转。腹部挂点及地行者原点分别为舰体Y−5和Y−8.6364125314。
- 六腿各80护甲生命，损坏状态持久保存并同步；破甲隐藏对应99块护甲、播放瘫痪动画、推出头部和引擎、暴露核心，随后恢复活动。已破坏的护甲不恢复。
- 地行者600生命，基础缓慢寻路、目标选择、2秒落点预警、范围炮击占位、普通死亡动画后移除；不破坏地形。运输和战斗阶段保存、恢复，以及运输舰丢失后的释放恢复已接线。
- 暴露核心的7个骨骼子树全亮；原有引擎放电效果跟随实际动画骨骼。全亮并不等于光影包中的动态光源或Bloom。

## 测试指令

需要单人作弊或服务器OP权限2，在空旷且已加载的区域执行：

```text
/d2walker spawn
/d2walker drop
/d2walker break 0
/d2walker status
```

`spawn` 在前方生成地行者；`drop` 从运输舰投放，也支持 `drop <x> <y> <z>` 指定落点。`break` 和 `status` 选择48格内最近的地行者。腿编号：0左前、1左中、2左后、3右前、4右中、5右后。破坏已经损坏或当前阶段不能破坏的腿会返回失败，不重复触发瘫痪。

本版不添加自然刷新，方便先验证模型与实体。单独 `/summon destiny2mod:fallen_skiff` 只产生约30秒的悬停占位舰，不执行运输；请用 `drop` 测试完整流程。

## 已完成的验证

- Gradle完整 `build compileGameTestJava` 成功，包含正式资源打包。运行依赖新增 GeckoLib 4.9.2，并声明为必需依赖。
- 独立真实服务器世界：**9项必需GameTest全部通过**。覆盖实体注册及属性、分腿护甲、瘫痪与读档、重复事件、死亡、运输与释放恢复、运输舰保存恢复及离场。
- 独立 Java 运输曲线检查：231项通过；既有30项生命周期检查及本轮扩展检查另见 `art/enemies/fallen_walker/ai_integration_20260920` 和本轮验证产物。
- 实际安装的 GeckoLib 4.9.2 JSON加载器和模型烘焙器成功加载两模型及67段动画，验证全部64种腿甲隐藏组合后能正确恢复共享骨骼状态。离线转换验证包含贴图、UV、实际烘焙顶点与动画采样，不只检查JSON能否解析。
- 实际客户端在独立临时存档完成倒挂、释放、落地及核心暴露截图。最后状态为 `EXPOSED / broken=1 / core=true`。复用临时存档曾留下旧实体，测试启动现会清理该专用存档中的旧测试演员；复查截图与实体日志确认仅一个地行者。
- 原始完整模型 SHA256 仍为 `a861a08aa6653d78ddc7a0b0772577593a22fc3572ccdf8e6a21cd6298d0d814`。

本轮实机截图保存在 `../art/enemies/fallen_walker/mod_integration_20260920/client_preview/`，测试日志在项目 `build/` 下：`walker-gametest-console.log`、`walker-client-smoke-r4.log`、`walker-gradle-final.log`。

## 当前边界与后续顺序

这是可进入游戏的首版原型，并非完整原版AI复刻：

1. **受击判定尚为近似**：六腿按攻击方向分配，核心暴露时使用整机代理增伤；下一步应做跟随骨骼的腿甲、核心精确命中体，并接入枪械弹道。
2. 炮击目前为固定预警落点后的范围伤害，音效和粒子用原版Minecraft占位；还没有完整炮塔瞄准、飞行炮弹、头部机枪、BOSS侧置火箭或召唤小怪。
3. 运输舰只承担占位与投放，尚无舰体武器、精细材质和原版飞行动画；航线不强制加载区块，未加载区域会等待或结束运输。
4. 普通死亡移除已实现；精英/BOSS的六足和炮塔炸飞、破坏主体残留、渐隐尚未接入。暂不发放战利品或经验，公共事件、奖励和遗失区域仍待接入。
5. 采用已有v3动画，不代表上游原生codec1曲线、受伤混合及全部后坐语义已经验证。未对所有67片段做逐帧实机验收。
6. 未做远程多人、Photon/Iris光影兼容或大规模同屏FPS测试。当前模型仍有10703个有效面；4096 RGBA图集基础显存约64MiB，另有mipmap与驱动开销。

## 复现构建与测试

```powershell
pwsh -NoProfile -File tools/walker_integration/gradle-local.ps1 build compileGameTestJava
pwsh -NoProfile -File tools/walker_integration/gradle-local.ps1 -PgameTests runWalkerGameTest
pwsh -NoProfile -File tools/walker_integration/gradle-local.ps1 -PgameTests runWalkerClientSmoke
```

`gradle-local.ps1` 是针对本机JDK NIO Unix-domain pipe/loopback错误的进程级替代入口，复用本机Gradle缓存；运行后恢复环境变量，不修改系统网络或防火墙。客户端测试要求专用目录 `build/walker-client-smoke/saves/walker-preview` 已存在，本轮从独立GameTest世界复制，未使用用户存档。测试代码只在显式启用测试源集时加载，不进入正式JAR。

正式输出：`../build/libs/destiny2mod-1.0.0.jar`；另存测试包 `../build/releases/destiny2mod-1.0.0-walker-preview-20260920.jar`。保留原MOD的其它依赖；新增要求 GeckoLib NeoForge 1.21.1版4.9.2。未自动替换用户整合包中的MOD。
