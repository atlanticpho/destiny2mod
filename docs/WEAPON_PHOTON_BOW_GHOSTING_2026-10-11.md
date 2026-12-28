# Photon 弓与手臂残影：2026-10-11 新失败

当前状态：**开放，未修复验收**。用户确认 Photon 第一人称弓和手臂残影；第三人称本次未测，不能把“大概率也有”写成实际复现。

用户最新澄清：10月9日21:34反馈即确认残影关闭，当前失败应按**关闭后回归**调查。已查看关闭后的`build/fallen-client-smoke/bow-cycle-runtime/feedback-bow-actual-photon/02-weapon_3260753130-jump_ads-released.png`（10月9日22:45:28），已有历史弓轮廓。该图不是关闭前基线，不能据此说问题从未修复。21:34至22:45之间的父矩阵、透明分层／常驻绘制及材质变更必须纳入对照，不能只排除10月11日新增运动历史后便结束原因调查。总清单顶部记录了关闭时磁盘包、用户截图时间和实际加载身份的区别。

后续更新：11:45 的本轮刀剑 Photon 客户端实际第三人称截图也出现淡的历史刀刃轮廓，新增这一具体组合的视觉 FAIL，详见文末。用户没有测过第三人称的原反馈保持原义；第三人称弓与全人物组合仍未完成专项验收。

## 新鲜证据与测试边界

- Photon：`build/weapon-repair-next-20261011/bow-cancel-photon/screenshots/02-weapon_3260753130-jump_ads-released.png`，弓的轮廓旁可见多个历史位置残留。
- 无光影对应场景：`build/weapon-repair-next-20261011/bow-cancel-nosha/screenshots/02-weapon_3260753130-jump_ads-released.png`，未见同样残留。两图的姿态/动画采样时刻不同，不作严格像素差分。
- 两模式各18项弓周期/输入/取消检查PASS、GL错误0，证明其断言覆盖的行为；**不证明没有残影**。保留原回执，另记此次视觉失败，不将历史PASS覆盖新失败。
- 未改变用户光影/TAA设置，没有删除透明、发光或动态层；不据此重开或回退已确认的性能修复。

## 当前可证与待证

源码 `IrisWeaponTemporalBridge` 捕获武器根节点矩阵，`WeaponHandTemporalState` 保存刚性根节点的相邻帧变换，`PhotonHandTemporalPatch` 对匹配的Photon TAA hand历史UV进行修正。该记录不包含逐骨骼前帧蒙皮位置，也不覆盖第三人称世界实体。

以上支持优先排查时域渲染，但尚不能单独确定此次残影唯一根因。需要从实际测试帧读取补丁/注册/capture/实际uniform消费、帧序号和帧时，而不是测试主动调用enabled()制造“已生效”计数。低帧率可能放大运动跨度；当前没有证据把它定为性能故障。后续数据追加于本文件，最终视觉仍须独立验收。

## 11:15 新鲜 Photon 短场景

`build/weapon-repair-next-20261011/bow-temporal-photon/` 使用同一当前生产源码（manifest SHA256 `9e41ef5cd6dbb7cde6c9bf243cfb2294faafbf7c249d31b53b5ced6b48abc7b3`），开发测试仅筛选原缇可 `jump_ads` 场景，保留真实输入、跳跃、射击和截图。行为断言PASS，**released截图再次视觉FAIL**。源/测试在运行前后未变化，用户配置未改，测试端配置准确恢复。

- 实际 Photon `composite4` 已安装 `IrisWeaponTemporalBridge` 的矩阵supplier；补丁与uniform注册累计均为1（本案开始前已注册，案内新增均为0）。frame428 released截图时捕获383次、实际有效uniform读取381次；最终frame429分别为384/382。没有测试主动调用enabled()。
- 观察279个最终帧，捕获序号与当前渲染帧全部一致，未出现旧帧或漏帧捕获。因此不能再把此次失败解释成补丁整体未启用。
- 渲染帧间隔中位数17.1463 ms，95分位19.8243 ms，99分位25.1505 ms。唯一超过33 ms的帧为421帧/201.0259 ms，紧接420帧的同步测试截图；428帧released截图仍有多重弓轮廓。此统计包含CPU调度及测试截图耗时，不是GPU独立计时；也不能把测试截图造成的停顿归为正式包持续性能故障。
- 当前缇可主体刚性网格挂在root下的 `native_4a0810c4`，两手为独立子骨，另有加权网格。已导入的原动画直接改变这些子骨，根矩阵不能表达它们相对root的运动。此为已证覆盖缺口，尚不宣称完整唯一根因。

完整逐帧数据、实际supplier与两张PNG保存于上述目录的 `actual-runtime/`。目前结论是**已有补偿生效但运动覆盖不足，优先修渲染时域路径**；第三人称和其它武器组合尚未在本短场景验证。

紧接的 `bow-temporal-nosha` 在完全相同生产源码下完成同一缇可jump_ads短案，行为PASS，released截图未见Photon的多重轮廓。实际pipeline为 `VanillaRenderingPipeline`，补丁/注册/capture/uniform读取均为0，符合无光影路径。帧间隔中位数16.8743 ms、95分位22.2998 ms，测试截图附近最长97.9095 ms。两轮均为本地客户端＋集成服，配置保持，截图仍不是同一动画采样帧，不能宣称严格像素一致性比较。

## 11:45 新增第三人称刀剑观察

`sword-window-photon/screenshots/source-sword-chain-weapon_3366545721_light1_to_light2.png` 等普通三剑接段截图，在当前刀刃右上方可见淡的历史轮廓；原无光影同案截图未见这些重复轮廓，但采样时刻不同，不作像素匹配结论。根线程实际查看了6张 Photon 最终帧截图，动作/原clip显示与行为断言通过，**无残影视觉不通过**。`build/weapon-repair-next-20261011/sword-visual-review.json` 保存两模式全部12张图片 SHA、当前源码清单及实际覆盖边界。

该观察把本轮新增实际范围扩展到本地第三人称刀剑，不推导第三人称弓、所有人物或远端多人结果；原根矩阵补偿本身不覆盖这些世界实体骨骼。用户最新要求后续直接用 Photon，已执行，未再补跑无光影。

## 18:44 关闭基线更正后的冻结包对照

已先按用户澄清更正状态沿革，再启动两次隔离真实客户端：`historical-bow-b859-first`（18:43:07—18:43:49）与`historical-bow-d117-first`（18:44:03—18:44:44）。两者加载完整冻结JAR，实际六个生产class资源SHA与各自JAR一致；同两份开发class、同77份运行输入种子、同世界种子与用户Photon及设置。没有重编当前main，没有替换生产动画／shader，没有关闭TAA；两轮统一跳过释放前PNG，最后仅采释放图，用户配置未改。

两轮真实客户端／服务端射击均为1次，原clip均为`native.80a8a200`及`native.80a8a22e`，Photon开启、GL错误0、身份及流程检查PASS。根线程已分别查看两张released PNG，均仍见淡的偏移弓轮廓，**无残影视觉均FAIL**。实际帧间隔中位数分别16.7099／16.7187ms；统计包含调度、观察和最终截图，不能用最长帧归因持续性能。

这不是用户原来确认无残影的同枪／同场景复原。两轮仅说明该脚本在旧、新渲染版本都能观察到残留，**不能否定用户关闭反馈，不能据此宣布哪次生产改动导致回归，也不能据此排除关闭后的共用渲染变更。** 图片不是相同partial-tick／jitter采样，不排列残影严重程度。当前因果定位仍未完成。

独立回执：`build/weapon-pipe02-20261011/temporal-regression-audit/same-fixture-historical-comparison.json`（SHA256 `a01a3796405ff1d6942c80d4b12d48e04f14cbacb287eec6a3443556ef5479df`）；关闭沿革修正证据：同目录`closed-baseline-correction.json`（`62a32dcf…`）。此前四轮消融及三次启动失败全部保留；测试没有修改正式包，本次重新核对安装JAR仍为`d117f9e1…`。

用户随后再次提供原图并明确指出该版本没看到残影。附件`codex-clipboard-97f35094-85d4-483a-9d9a-b166bce41a55.png`与10月9日21:34首张附件字节完全相同（SHA256 `57ec5a47c724b255c258ca3bf5dcce552fe9aed9c10f26bcb53a07947355fc1f`）。图中白灰枪体和青色瞄具未见当前弓式重复轮廓，接受为用户确认的干净视觉基线，已保存在上述证据目录`user-confirmed-clean-baseline.png`。后续因果对照应复现该枪／ADS／转向场景，不能继续用不同弓场景替代；对应`user-clean-picture-acceptance.json`保留用户原话及身份边界。

## 18:57 遗产同枪 ADS 转向对照

已通过实际存档实机图、快捷栏图标、display及名称映射确认用户图中武器为**遗产`weapon_4248569242`**。新增纯开发同枪fixture，仅使用旧包API编译，一份相同class运行两个完整冻结包；真实服务端装备后保持ADS至少60tick且aim≥.99，再做80tick实际yaw转向，pitch为用户图中的3.4°，在最终RenderFrame.Post仅采一次PNG。没有更改生产渲染／动画／材质，也没有给该枪加生产特判。

`historical-heritage-b859-first`（18:54:11—18:54:55）和`historical-heritage-d117-first`（18:56:33—18:57:19）均实际Photon、GL 0、六个生产class身份验证及流程通过。根线程分别查看最终`heritage-ads-turn-final.png`，**两轮枪体及瞄具均未见明显偏移重复轮廓**，这一最终帧范围视觉通过。因此用户这张图的干净表现成立，且同枪测试可在当前包重现；独立弓释放／第三人称刀剑失败仍保留，不能用它们否定本图。

回执`same-weapon-heritage-comparison.json`的SHA256为`3652b269a1b24e4502dd8e215c11ff58ca343ef748b85e41e3d07871d3557427`。同枪同ADS转向不等于原世界、分辨率、partial-tick、jitter及截帧完全复原；此处不作全武器／连续视频／远端验收，也没有确定引入复发的具体生产变更。

## 19:05 实际 Photon 消费帧的像素证据

在冻结安装包`d117`上追加纯开发观察器，保持真实弓输入、原动画、Photon与用户设置。观察器在实际Iris `Program.use`完成绑定时核对运动纹理、深度纹理与availability uniform，最终目标帧只做两次GPU内纹理快照；同帧RenderFrame.Post采集最终画面，随后下一tick批量读取快照。没有改生产shader或关闭TAA；同步读取不混入性能结论。

`pixel-witness-d117-second`（19:05:11—19:05:53）实际客户端、身份及流程检查PASS，Photon开启、GL错误0。63,024个运动纹理有效像素均有限且与实际绑定深度逐像素一致；按Photon五点最近深度选择与`2e-7`阈值复算，72,335个输出像素符合实际运动输入使用条件，depth拒绝为0，实际availability为true。前帧UV超界为1个；运动偏移平均5.56px、最大23.38px。根线程查看同帧PNG仍见淡的历史弓轮廓，**无残影视觉继续FAIL**。

因此本帧不能再归因为“所有运动数据都没接到消费纹理”或“深度校验全部拒绝”。这些数据仍不证明前帧坐标正确，也未验证上一帧表面覆盖、遮挡变化及历史丢弃是否正确；不能据此认定唯一根因或宣称修复。遗产同枪的干净结果不受此弓失败覆盖。

第二轮回执：`build/weapon-pipe02-20261011/temporal-regression-audit/pixel-witness-d117-second/run-acceptance.json`；像素回执SHA256为`98f6432d457672d6d7c5374821ba63416e725cbae6f5e766d6a2f14b8c93d443`。第一轮`pixel-witness-d117-first`实际观察已完成，但外层路径校验把游戏相对PNG路径按仓库目录解析而报FAIL；原失败回执保留，只修开发启动器路径校验后重新跑第二轮，未重写旧结果。本次仅诊断与文档更正，没有生产修复或替换安装包；重新核对正式JAR仍为`d117f9e17bc5423454fb371192c8ff0cf7dccf0b425573a11531522b99bfc20f`。
