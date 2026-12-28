# Sunshot 准星去黑与动态火焰 + 战斗 HUD 缩放（2026-09-12）

产物：`build/libs/destiny2mod-1.0.0.jar`（已部署到测试实例）。改前资源备份在 `backups/sunshot-uv-20260912/`。

## 1. 问题

第一人称画面中央偏上出现一块「黑底方块」，是 Sunshot 枪管上方的准星发光卡片。用户要求：像命运2 那样是**动态火焰**，且贴图该区域**不要黑色不透明**。

## 2. 定位

| 项 | 结论 |
|---|---|
| 部件 | geo 骨骼 `bone3`，位于枪管顶部、Z 恒为 3.484 的零厚度平面（poly_mesh，40 顶点） |
| 源材质 | `80CFC204` / 源材质 `80CFC205`，scopes 含 `TRANSPARENT`、`TRANSPARENT_ADVANCED` |
| UV 区域 | U 0.3297–0.5369、V 0.682–1.0（左上原点），即像素 x 675–1099、y 1397–2048 |
| 原厂贴图 | `E:\D2RIPPER\DARE OUTPUT\GearOutput13\Textures\80CFC204_albedo.png`：纯黑底 + 红色火焰，**alpha 全 255（无 alpha 通道）** |
| 黑框成因 | D2 中该材质是透明发光卡，黑底靠叠加混合「不贡献」；烘焙管线无法还原 alpha，把黑底导成不透明黑 |

判定依据：
- 运行期 `sunshot.png`(2048) 逐像素扫描，「黑色且 alpha=255」的最大岛，正是 `bone3` 的 UV 区域。
- `bone3` 的 Y 6.16–7.14 是整枪最高点（枪管顶约 5.7），且为恒定 Z 的平面 —— 符合准星卡片。
- 离线 `preview.png` 是斜视角，该平面近于侧视不可见，故预览里看不出黑框。
- 用户实测截图确认：枪管上方两处红色火焰已出现，部件定位正确。

## 3. 修改（第一轮）

1. **去黑**：`assets/destiny2_gunpack/textures/gun/uv/sunshot.png`，在准星矩形（x 666–1102, y 1392–2048，含 4px 出血）内令 `alpha = luminance^0.85`。黑底→透明，火焰保留柔和衰减；RGB 不变。共改动 286016 个像素的 alpha。
2. **动态火焰**：新增 12 帧循环发光 `assets/destiny2_gunpack/textures/gun/uv/fx/sunshot_sight_00..11.png`（2048，仅准星区有内容，其余 alpha=0）。效果 = 火焰左右摆动（越高越明显）+ 竖向上升 + 亮度脉动。
3. **接线**：`textures/gun/uv/sunshot.surface.json` 与 `assets/destiny2mod/class_weapons/sunshot_color.surface.json` 的 `idle` 由单张全黑的 `sunshot_idle.png` 改成该 12 帧数组（`frame_ticks=2`、`loop=true`）。

### 可复现工具

```
powershell -File tool/sunshot_sight_flame.ps1 -HideBase     # 准星矩形 alpha 清 0（基础色不显示准星）
powershell -File tool/sunshot_sight_flame.ps1 -FixBase      # 备选：alpha = 亮度（保留柔和火焰底）
powershell -File tool/sunshot_sight_flame.ps1 -FramesPass   # 生成 12 帧火焰发光
```

脚本工作区：U0=0.3255 / V0=0.6800 / U1=0.5380 / V1=1.0（仅覆盖 `bone3`；`bone5` 从 U 0.541 起，`bone8/bone4` 到 U 0.318 止，互不影响）。

> 注意：源目录 `E:\命运2模型素材\sunshot\raw\sunshot_color.png` 未改动。若重跑 `tools/integrate_sunshot.py`，运行期 `sunshot.png` 会被源文件覆盖，需要重新执行 `-HideBase`。

## 4. 战斗 HUD

现象：技能 / 超能 / 武器条约占 38% 屏宽，位置偏高。

- `client/gui/CombatHudLayout.java`：新增 `SCALE=0.6f` 与 `push(g)/pop(g)`，把「本地坐标」整体缩放到 GUI 坐标；`x` 由 `guiWidth*0.035` 改为 `guiWidth*0.02`。
- `client/AbilityClient.java`（`hud`）：改用本地坐标（起点 0）并以 `push/pop` 包裹。
- `client/gui/GunHud.java`（`draw`）：同上，武器行保持本地偏移 `x=108`。

结果：整条 HUD 约为原来 0.6 倍、更贴近左下角，宽度约 20% 屏宽，接近命运2 比例。内部布局（技能格间距 28、武器行间距 17、字号比例 1.5/0.85/0.65）保持不变。

后续若要微调，只改 `CombatHudLayout.SCALE` 与锚点常量即可。

## 5. 第二轮修正（用户实测反馈）

反馈：① HUD 太低、底部显示不全；② 小窗口下 HUD 被快捷栏遮挡；③ 射击时准星不发光，且不瞄准时不应显示准星、右键瞄准才显示。

### 5.1 HUD 抬高（① ②）

根因：本地坐标的实际高度是 `y −19…57`（不是 −19…28）。按 `SCALE=0.6` 缩放后底边落在 `guiHeight-30+34.2 = guiHeight+4`，**超出屏幕被裁掉**；同时原版快捷栏占底部约 22px，窄窗口下横向也会压住武器条。

```java
public static final int LOCAL_TOP = -19;
public static final int LOCAL_BOTTOM = 57;
public static final int HOTBAR_CLEARANCE = 26;
public static int y(GuiGraphics g){
  return Math.max(34, g.guiHeight() - HOTBAR_CLEARANCE - Math.round(LOCAL_BOTTOM * SCALE));
}
```

例：`guiHeight=285` → `y=225`，面板占 213.6–259.2，整块落在快捷栏上方且完整可见。

### 5.2 准星「仅瞄准显示 + 射击时保持发光」（③）

根因：`idle.emission` 用火焰帧后，`firing/powered/cooling` 会切到各自帧（不含准星）→ 脉动中断；且基础色里的火焰常显，与「仅瞄准显示」不符。

1. **基础色不显示准星**：`sunshot.png` 准星矩形 alpha 全清 0（`-HideBase`，清 135959 px）。
2. **瞄准门控**：`BedrockPolyMesh` 记录 `boneName`；`compile` 开头若该骨属于 `aim_only_bones` 且未瞄准，整块跳过（基础色与发光都不画）。
3. **准星专用发光通道**：`GunSurfaceProfiles.sightEmission()` 读取 surface 的 `sight` 块；`BedrockPolyMesh` 在瞄准时用 `emissiveTriangles(sightEmission())` 追加一遍叠加发光；`BedrockModel.render` 追加对应 `endBatch`。因是独立通道，**开火/冷却期间火焰照常脉动**。
4. **瞄准状态**：`GunSurfaceProfiles` 新增静态 `aiming`，在 `select()` 内用 `IClientPlayerGunOperator.getClientAimingProgress` 刷新，阈值 0.5；同时解析 `aim_only_bones`。
5. **配置**：`idle` 还原为全黑的 `sunshot_idle.png`；新增 `"aim_only_bones": ["bone3"]` 与 `"sight"`（12 帧、`frame_ticks=2`、`loop=true`）。

```json
"aim_only_bones": ["bone3"],
"sight": {
  "frame_ticks": 2,
  "loop": true,
  "emission": [".../fx/sunshot_sight_00.png", ".../fx/sunshot_sight_11.png"]
},
"idle": { "emission": ".../fx/sunshot_idle.png" }
```

行为：不瞄准 → 枪身准星完全不显示；右键瞄准 → 显示动态火焰；开火/冷却 → 火焰继续脉动。

### 涉及文件

`CombatHudLayout.java`、`AbilityClient.java`、`GunHud.java`、`GunSurfaceProfiles.java`、`BedrockPolyMesh.java`、`BedrockModel.java`、两份 `sunshot*.surface.json`、`sunshot.png`、`tool/sunshot_sight_flame.ps1`。

## 6. 验证与边界

- `gradlew build` BUILD SUCCESSFUL（`processResources`/`compileJava`/`jar` 均重新执行）；jar 内已确认含 12 张 `sunshot_sight_*.png`、带 `aim_only_bones`/`sight` 的 `sunshot.surface.json`、重新打包的 `sunshot.png`。
- 已部署 `E:\minecraft\.minecraft\versions\1.21.1-NeoForge_21.1.233\mods\destiny2mod-1.0.0.jar`。
- **未启动 Minecraft 验收**。待游戏内确认：① HUD 是否完整显示且在快捷栏上方；② 小窗口是否仍被遮挡；③ 不瞄准时枪身准星是否完全不显示；④ 右键瞄准是否出现动态火焰；⑤ 开火/冷却期间火焰是否保持脉动。
