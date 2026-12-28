# 烈焰战锤原版粒子层

本批继续保持所有自制技能特效关闭；星相、碎片暂缓。这里只处理一个同技能配置直接拥有的原粒子层，不把它称为完整战锤、爆炸、火焰尾迹或完整烈日特效。

## 来源

实际资源版本 `245048.26.10.05.2202.v500_live.main`。技能中文标签来自冻结的 `244213` catalog，两者版本分别记录。

`inventory2747500761 / item80DE110A → wrapper80C2FA8C → component80C3D626@19912 → entity80C2FAAB → owner356 → sequence80C33606 → work4@7480(parent4,808067B9) → particle80C34244@7792 → program80C34240 / material80C3420B → VS80C38B4D / PS80C3C0F8`。

完整链、包、类型、SHA、原文件和锁定提取记录保存在 `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/solar_source_layers_run1/`。该次定向提取共26个粒子声明、24个程序、19个材质；这是资源调查数量，不是26个已接入特效。

原序列的 start0 只证明配置起始值，不能据此确认实战释放、飞行或命中阶段。本层配置所有权明确，原 live dispatch、发射数和密度仍未确认。

## 已转换的材质

工具 `tools/destiny_skill_assets/latest/export_solar_hammer_material_port.py` 输出 `solar_hammer_material_run1/`。

- 两张原贴图：`80D8A448` 的9级 mip、`80A683A8` 的8级 mip，共17级，全部使用已保存同版本、同哈希的原 PNG。未生成 mip。
- 保留原 UV 扰动、gamma2.2、fade 阈值、cutout、颜色乘法。原输出 alpha 恒0；原混合状态为 ONE / ONE_MINUS_SRC_ALPHA，因此 RGB 加色。
- 原 VS 的速度定向四边形、拉伸、距离门、phase、可见性、隐藏条件及 varying 均转换。CPU 程序的 bank 不能直接冒充 GPU 绘制属性。
- 原材质不读取 scene depth/fog；没有给它增加自制柔化或屏幕效果。

独立 GPU 运算批次通过：10组 PS 输入、48组 VS 输入，简化转换与寄存器直译最大误差分别为0及2.38419e-7；PS 与 NumPy 对照最大误差3.09944e-6；原 alpha0 混合误差1.49e-8。17级原 mip 上传和逐级读回一致。该记录仅证明转换运算，不是 MC 实机或命运2视觉匹配。

材质阶段清单45个文件，SHA `dff18df6a2d15eea55249c3f42f95013d5cbdf40b8d085e8d53de48e49527ad6`；GPU 回执 SHA `03884482a6d17e114481ca5ef19239772d4f7fdef4d3e0782f8d57b4982e3d0d`。必要的翻译器预检和首次 VS 对照编译失败记录另存，未覆盖。

## 原 GPU 流

直接 Compute 引用 `80C34242 / 80C34219 / 80C34209` 按当前源锁提取并确认类型，执行当前原 DXBC `80C38C23 / 80C38BEC / 80C38B49`。出生和更新状态5个 vec4，prepare 绘制输入8个 vec4。更新程序直接引用原 Texture3D `80D8A478`；其64³ BC7 mip0由原 DirectXTex 解压并以 RGBA8 Texture3D绑定，保留原 point/wrap、linear/clamp 两个采样器，未使用 NULL 纹理。源头声明7级 mip，导出的 DDS 头声明1级；本次原 update 只读 SampleLevel0，没有声称转换全部体积 mip。

`solar_hammer_program_run1/output/80C34240_runtime_stream.json` 保存8组种子、每组64年龄、完整8 vec4，SHA `fce1ad34a3c6b3312f06928d3005f5bb3b85302afc1eb7d33c94f62e018e2058`。实际寿命1.1265502～2.0595832秒。720份密集更新状态用于取样，随后逐年龄执行原 prepare；出生重跑误差0，归一年龄最大误差1.609326e-6。脚本、版本证据、输入快照及复跑命令见同目录 README。

`p4.z` 是原出生序号，本适配为0，不能当作时钟。`p5.y` 为阈值 fade，`p5.z` 为半尺寸，`p5.w` 为透明度乘数；半尺寸最大0.02867285，透明度乘数最大48.55322，没有导入时放大尺寸或把乘数截成1。颜色、随机、轨迹与这些字段均来自原 prepare/update。

MC 适配明确包括：原无提供者的 Frame 吸引场绑定零场；无继承速度与外力；本地单位一对一方块；60Hz离线积分；`Generic2.x=25` 来自当前 MC 投锤 launch1.25方块/tick，未确认它在原版中的宿主语义；`host_scalar0` 映射粒子经过秒数。运行时不会根据新速度偷偷重新执行这份冻结流。

## MC 接线与当前验证

`NativeSolarHammerEffect` 和 `publish_solar_hammer_source_layer.py` 已将23份声明资源接入生产源码：17份原 mip、两个保留原运算的 include、三个 MC shader文件和一个运行 profile。源 include 仅机械移除 uniform 声明，原运算字节保留；原常量和显式 MC 场景输入由 wrapper提供。资源管理器路径为 `native_skills/vfx/solar_hammer_source_layer.json`。

每个真实 MC 战锤弹体出生映射为一次源粒子出生，使用已同步的服务端出生时间。源寿命结束、弹体移除/静止/隐藏及退出世界不保留独立残影。原发射数量与阶段未确认；这一映射不是原发射器还原。渲染保持原距离门、旋转、拉伸和 alpha0 加色，不添加自制尾迹。Iris shader pack 路径不支持时跳过，无替代效果。

实际批次的两个用例已通过接线和生命周期检查，原始回执在 `build/native-solar-hammer-client/solar-hammer-1791826557414/receipt.json`，SHA `c523829d408c99e981182f5eecf0adbf1ad0c1c7c3789f3c72cec0c64d585a91`。独立审核 `solar_hammer_client_stage_run1/review_run3.json` 通过，1387文件冻结清单 SHA `0fb221072fce4f9547eafdba2d2ac416c5b51b2a86c3895a822f56f6bcb86610`。生产编译和当前 GLSL 在实际客户端加载通过，进程退出0；没有因 Gradle 成功就跳过原始回执检查。

| 实际用例 | 源 quad 提交 | 清理与预算 |
|---|---:|---|
| C2S 超能激活3 → 主攻击投锤5 → 实际超能取消3 | 4 | 激活/投锤/取消请求各1，激活释放包1，额外预算14；移除后13 tick新增提交0 |
| 同哈希服务器零伤受控弹体 | 60 | 源寿命2.0595832秒结束后12 tick新增提交0、伤害0；discard后13 tick新增提交0 |

实际服务端/客户端出生时间对照一致，绘制年龄读取世界时间加 partialTick 减出生时间；退出世界后活动弹体和提交计数清零。原 profile 和17份 mip 从实际资源管理器读取并逐 SHA核对。旧自制特效、全局候选 emitter 门保持 false，替代特效提交数0。受控弹体的0.02方块/tick不是原技能轨迹，其源流仍使用明确冻结的 MC launch25输入；不能拿受控用例冒充原实战调度。

root已逐一查看两组 before/during/after 的6张原 PNG。受控 during 可见位于准星左下、地平线附近的一枚很小的橙粉色粒子，before/after未见相应粒子；真实投锤 during 中无法独立辨认源粒子。真实提交记录不等于可见像素。QA相机2米、FOV20仅用于观察，原尺寸、透明度乘数、近距离门和服务器物理均不变。本批不接受原版画面对照或完整特效视觉还原。原输出 alpha恒0，Draw.opacity是源RGB乘数链中的准备标量，不是最终像素亮度或alpha测量。

前两次失败均保留：run1测试账号19字符超过MC的16字符限制，join前0用例；run2测试器错误地把纹理文件名当PNG SHA，资源检查阶段0用例。run3仅将测试器改为比较 profile明确记录的 PNG SHA与实际资源字节，生产贴图/粒子/Java保持原字节。旧QA输入分别按原freeze字节保存，没有把这些失败算作通过。

实际记录归档于 `skill_effects_20261012/solar_hammer_actual_run1/`，`archive_manifest.json` SHA `4a94efcd91526e2988c32b551029665c28eaf481d42c18f85c4ecb140364ba1b`。当前1387份冻结输入、两次失败的2774份原输入、6PNG、原回执、审核、日志、进程、世界环境及root人工观察全部保留；三次输入共用1381个SHA对象，4189条复制记录逐字节核对。归档未重跑MC或材质测试，也未改变原证据。

另有限定只读检查 `solar_hammer_emission_inventory_run1/report.json`：已有本地schema确认work4的StartTime0、Duration5（序列本地配置值）。CPU bank2:0.w有80→50数值写者，但没有明确burst/rate消费语义，仍不把它当50/80粒子每秒；单条粒子引用也不等于出生数。

未完成：原发射器和原触发阶段、原出生数量/密度、命运2画面对照、完整战锤特效、第一人称及真实远端多人验证。已接入生产源码，尚未为本层重新打包或安装；先前冰影审查包不含这层。没有为了单个新增粒子重复打包，也没有提升四元素体系验收状态。
