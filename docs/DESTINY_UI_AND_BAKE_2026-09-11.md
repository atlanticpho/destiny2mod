# 界面与武器材质更新（2026-09-11）

## 交付内容

- 11 个既有泰坦技能图标替换为官方高清来源：常规技能 96×96，超能源图 340×340，游戏资源统一为 96×96。保留官方背景；来源与 SHA256 记录见 guardian-skill-icon-sources.json、refreshed-titan-icon-sources.json。
- 职业选择采用左侧三维人物、右侧三个职业旗帜与说明的布局。术士显示 Riskrunner，猎人显示 Sunshot，泰坦沿用 Sweet Business。
- H 打开角色装备页，包含人物预览、护甲入口、六维及能量；右上进入模组概览，点击护甲进入详情。
- 模组概览连接现有升级、属性模组、调谐操作；详情页保留服务端报价、材料、锻造台、物品身份和版本校验。展示实际支持的操作，不伪造尚未实现的模组槽。
- 两把新枪这批只接入职业展示，不是新增可开火的武器注册。装备页左侧武器卡片为展示；主手详情进入现有武器界面。

## 烘焙工具

已修改用户工具 D:/D2BakeTool/d2_bake.py、gui_server.py，新增 source_materials.py。修改前备份位于 D:/D2BakeTool/backups/20260911-232430。

修复普通 Principled 材质缺少 PGS Bake 节点时的输出回退；Emission Strength 参与发光输出；Alpha 按线性数据处理，并乘原始 UV 覆盖 Alpha。GLB 导出恢复材质，连接颜色、法线、粗糙度、金属、发光与透明度。界面默认选中发光和透明度输出。

新增 --source-config 读取源材质描述，--repair-source-alpha 仅对满足安全条件的未连接普通图像 Alpha 自动修复。CHANNEL_PACKED 图像不会被当作普通透明度，因为该通道可能存储其他材质数据。

两把武器重新输出到 art/class_weapons/riskrunner 和 art/class_weapons/sunshot，包含 GLB、OBJ、六种贴图、来源审计报告及 preview.png。源 .blend 未保存覆盖。

## 四个问题的结论与剩余工作

1. **开火动态**：静态烘焙只能保存一个状态。模组新增可选 .surface.json，支持 idle/firing/powered 的颜色及发光贴图、序列帧。开火状态由弹药减少触发四 tick；强化状态由服务端写入 CUSTOM_DATA 的 d2_surface_powered 驱动。还没有两把枪原版特效的完整状态资源及特性触发实现，因此不能称为原版开火效果已还原。
2. **常亮与条件发光**：网格增加独立发光绘制通道；常亮可写 idle.emission，条件发光写 firing/powered.emission。发光图的黑色区域不发光。当前 Sunshot 源材质烘出的发光图全黑，仍需重建源材质或补充可靠发光遮罩。
3. **Blender 着色器差异**：检查到源文件使用 PGS 3.1.4；通用节点无法完整承载游戏专用着色器、动态输入及游戏照明。此批修复数据输出链路，没有宣称完整复刻命运2着色器。Blender 4.2 起 EEVEE 的材质渲染设置有变化，4.3 不能直接套旧版透明设置。
4. **透明部件**：需同时有正确的源透明度、导出连接和游戏透明绘制，三者缺一不可。工具与运行时通道已补齐；Riskrunner 的 80CFCC9C 材质仍是 Alpha=1 且未连接，相关图像标记 CHANNEL_PACKED。来源 scopes 虽含 TRANSPARENT，但不足以决定实际透明度。没有随意降低整把枪透明度；该具体部件尚未完成原版还原。

Cycles 烘焙说明：https://docs.blender.org/manual/en/4.3/render/cycles/baking.html
EEVEE 迁移说明：https://developer.blender.org/docs/release_notes/4.2/eevee_migration/

## 运行时配置示例

把配置放在武器颜色贴图同目录、同名的 .surface.json。下面资源名只是示例，必须提供对应贴图：

```json
{
  "translucent": true,
  "idle": {"emission": "destiny2mod:textures/example/idle_emission.png"},
  "firing": {
    "emission": ["destiny2mod:textures/example/fire_0.png", "destiny2mod:textures/example/fire_1.png"],
    "frame_ticks": 1
  },
  "powered": {"emission": "destiny2mod:textures/example/powered_emission.png"}
}
```

没有配置时沿用旧渲染。新增发光通道针对网格；复杂交叠半透明表面仍可能需要进一步排序处理。条件发光不会自动推断异域特性的触发逻辑。

## 验证

- Gradle build 成功，包含 verifyGunDataParity；已有弃用警告仍在。
- 1800 组护甲生成、存取、升级与消费链、调谐锁、弹药、光球、套装和数据包检查通过。
- 6000 帧布料动作测试、28 个特效发射器检查通过。
- 13 个动画与 JAR 回读、既有泰坦落地动作、11 个图标哈希及资源打包检查通过。
- 48 个已验收模型未变，护甲模型、配方检查通过。
- Blender 4.3.2 实际运行透明/发光材质测试通过：线性 Alpha、覆盖相乘、PBR 节点连接及 GLB 材质输出。
- 两把枪离线渲染预览已检查。未启动 Minecraft，三维人物握持位置、界面不同缩放、光影兼容与游戏内动态效果尚未实测。

JAR: build/libs/destiny2mod-1.0.0.jar
SHA256: 210AF7F8F712CE6C7F0980905766449ECD233206E54E505E22F03425279B04F0
