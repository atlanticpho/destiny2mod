# 堕落者空中单位和透明绘制

## 游戏入口

在 MOD 物品栏或原版刷怪蛋栏中搜索 Shank。也可在有权限的测试世界中使用以下实体 ID。注册表每种机体独立，读档使用原实体类型。没有向世界生成、运输舰投放或地行者事件添加自动刷怪规则。

| 机体 | 实体 ID | 来源 | 四边面 | 动作库 |
| --- | --- | --- | ---: | --- |
| 普通 | destiny2mod:fallen_shank | 80E1AF0C | 896 | 80E133CB |
| Tracer | destiny2mod:fallen_tracer_shank | 80E1AF0D | 998 | 80E133CB |
| Exploder | destiny2mod:fallen_exploder_shank | 80E1AF0A | 1025 | 80E133CB |
| Heavy | destiny2mod:fallen_heavy_shank | 80E15758 | 1248 | 80E130BE |
| Repeater | destiny2mod:fallen_repeater_shank | 80E1AF0C 的武装分区 | 1010 | 80E133CB |

### 动作和装配

- 输入为 enemy-preflight-20261223 的五份 Shank 模型、1024 原图集和 shank_j4 的原生解算结果。检查原始动作与解算样本摘要、每个模型的 UUID 到骨序映射。Tracer 和 Exploder 使用自己的实体 ID，核对骨架、动作库成员及控制定义后复用普通型的动作数据。
- 轻型的炮座使用 6 号骨，Repeater 的炮盾与炮管随 6 号骨运动，无额外转轮动画。Heavy 侧臂为 4、6，风扇为 9、10，副舵为 16。J4 的接头和回流管采用原有刚性分组，未加软蒙皮权重。步兵手指保留四权重局部蒙皮。
- 运行时只加载有对应行为的 idle、new_target、evade_left、evade_right 和 fire_1。原始帧没有重定时或手调。以 30 Hz 读取源采样，旋转采用四元数插值，局部位置采用线性插值。对 fire_1 使用参考姿势到解算叠层的局部变换差，按当前骨架父子关系合成。以一次射击为整层触发点和全权重相加是 MC 适配选择，原生混合权重和瞄准格点仍待确认。
- 两套库一共发布 347 个采样帧。飞行、伤害、射击节奏、闪避、抵近自爆条件、遮挡及阵营检查仍由 MC 战斗逻辑驱动，保留原有 MC 爆炸音效。
- Render 资源准备阶段读取网格、纹理、两套共享动作库。跟踪实体决定 Mesh 驻留。资源版本交接和世界退出复用当前步兵路径。没有加入另一套渲染基础设施。

### 武器与特效

本地来源为 245298.26.11.11.2000.v500_live.main。复查同包组 776–783 的 11 个轻型骨架实体，其中 5 个使用普通炮管，3 个使用 Tracer，另 3 个携带 Exploder 序列。普通炮管 80E133C1 和 Tracer 炮管 80E1CE83 的条件数组都有 region=body、permutation=shank_repeater（72D19A8F），该条件不能唯一选出炮管。核对各候选直属组件，J4 武装版采用的 80E1AF0C 在 +416 只有 80E133C1。未证实活动刷怪行与这一装配的选择关系。下表速度和距离保留源单位。

| 装配 | 炮管 → 弹体 → 控制器 | 初速 | 重力倍率 | MC 采用的上限（秒 / 距离） | 枪口事件 | 响应表 → 命中主体 |
|---|---|---:|---:|---|---|---|
| 普通、Repeater | 80E133C1 → 80A6DB57 → 80A6DB55 | 45 | 0 | 2 / 50 | 80A6DB64 | 80A6DB54 → 80D8575D |
| Tracer | 80E1CE83 → 80A6DDDB → 80A6DDC6 | 150 | 0 | 1 / 90 | 80A6DDF6 | 80A6DDC5 → 80D855F8 |
| Heavy 左右武器 80CF1842、80CF1843 | 80CEAC05 → 80CF1C10 → 80CF1C0D | 70 | 0 | 15 / 65 | 80CF1BF8 | 80CF1C0C → 80D853F9 |

读取 80802AA1 的 +0xF0、+0x180、+0x70、+0x7C、+0x2B0。Tracer 的 +0xF4 为 0.5，其余为 1，未取得运行时插值证据，保留记录，当前沿用 +0xF0 作为发射速度。空间换算使用 NativeSkillMetric。重力为零的三套以当前瞄准点做直线运动。服务端逐段检查碰撞，客户端只消费发射和终点事件。Heavy 交替开火为 MC 选择。其 80CEAC4B 飞行序列未发现独立尾迹粒子，使用 80CEAC47 发光长弹体自带的 47 三角面分区。

发射点使用当前模型的局部坐标。普通型使用前部光学组件，Tracer 使用聚焦环，Repeater 原装配 80E13433 有五个 primary_trigger。选取贴合腹炮前端的一项（+1760，第 7 骨），对照五段原始采样，其相对炮座的位置与绑定姿态最大差 0.000039 格。第 6 骨仍驱动炮管，不增加自制旋转。这个选择按几何和骨架核对，尚未取得游戏分派记录。

Heavy 的 80E1CDA9 在 +6576 和 +6728 引用 80CF1842 和 80CF1843。紧随的 right_turret 和 left_turret 键与 80CEAC20、80CEAC0E 的 +2472 分别一致。挂架 9EA6A5F6 和 4DF05504 的本地变换位于 +6880 和 +6960，父骨都是 1。两把枪使用 80CEABFF → 80CEABFE，枪骨架 80CF1B9A 的 2 号骨为 b_barrel。80CF1BC1 的 primary_trigger 和 primary_fire 平移一致。按挂架、枪管和出口矩阵计算的模型空间坐标为右侧 (-1.021838, 1.199281, -1.628759)，左侧 (1.027610, 1.199281, -1.628759)。取代旧的双侧舱面近似。独立枪按原模截面重建为每侧 12 个方块，138 个四边面合并到机体批次，原枪贴图 80E10999 采入原图集空白区。机体驱动挂架，枪内采用绑定姿态，未添加独立瞄准或后坐动作。

ShankPose 在注册时准备固定服务端必需的两套姿态数据，客户端按资源版本加载。双方共享选段、采样、叠层和挂点运算。首帧用主通道可见的枪口校正画面，随后沿服务端轨迹飞行。真实服务器碰撞不跟随客户端修正。

轻型推进序列为 80E1342B，Heavy 为 80E13138，光晕及喷流附在各自风扇或侧舱，长度、宽度和曝光适配 J4 机体。Exploder 机身发光取 80E1CE7D。自爆路径 80E12FD6 +11664 → 80E10EA1 → 80E1CEA0，其中 +5416 指向 80D89EF1 的 80D8E33F，+5896 指向 80D89FBA 的 80D8E699。当前选用前者中的 80D8E5AC、80D8E337。未把两个伤害工作项重复施加到 MC。

特效通过原粒子程序、材质常量和纹理离线采样主要图层。推进喷流从 AD506840 和 E56EB87E 取两端样本。MC 由客户端可见的水平、垂直位移估算推力并改变喷流长度和宽度，Heavy 同时查预计算的 64 级颜色表。原版推力信号的逐帧写入尚未证明。未完整复现动态曝光、深度软化、折射和全部辅助层。新增的 129 格排在队长 1024 图集的第 127 至 255 格，随弹体 atlas 一起重载，渲染与队长共用一次加色提交，Iris 阴影通道不重复发射。禁止将 MC 实机运行结果视作原版逐像素复现。

### 材质响应和碎片

三套命中表的组 0 均含以下类型。服务端在伤害结算前从接触面、护甲、格挡或吸收值选择材质，复用原来的命中字节。0 为未击中，1 为只有主体，2–9 为主体及附加层。旧队长弹道格式不变。MC 分类和画面亮度是适配选择。

| MC 接触面 | 原键 | 额外实体 | 本轮取样 |
|---|---|---|---|
| 无护甲生物 | 46DF4B41 | 80D93D18 | 80D8F117 |
| 金属及护甲 | 5BE7C38C | 80D93DD4 | 80D8E7AA |
| 松软地面 | 23A85690 | 80D93CCB | 80D8F1BB |
| 硬质地面 | 7F72E8D4 | 80D93CDF | 80D8F1D4 |
| 木材等韧性表面 | 865F9DDA | 80D93DA6 | 80D8F101 |
| 格挡或吸收盾 | 3441F9C8 | 80D93D55 | 80D8F025 |
| 屏障方块 | A244EF96 | 80D93C91 | 80D8F1C2 |
| 默认 | 54FC684B | 80D93C31 | 80D8E160 |

80D8E33F 的第 13 项工作引用 80D8E33E，与两种地面响应共用模型容器 80D8A187 和模型 80D8A186。246 个原始三角面离线生成八个朝向。自爆每次 10 片，地面每次 3 或 4 片，使用同一加色批次。粒子大小、颜色、速度、抛物线和时长按 MC 场景适配，无逐片碰撞。附层取各分支的主要纹理或模型，未接入全部原版发射器和音效。

### 战术行为

队长继续使用 CaptainCombat。其他步兵根据距离、剩余生命和可见性在接近、后撤、侧移和射击之间切换。换目标时重置决策，瞄准后换目标或偏离射界会取消伤害。Shank 错开探路、更新视线和首次发射，遇障调整侧移和升降，Heavy 一侧受阻时允许换边。已有目标丢失视线时只使用短期位置记忆导航。开火和自爆仍须使用当前射线复核。这些规则是 MC 战术策略。

交叉火力下，Shank 只在首次接敌时等待完整的入场时间。目标失效可立即换人。目标仍有效时，先保持 14 至 20 tick，再根据视线及新威胁距离决定是否转火。转火时保留尚未结束的武器冷却，至少留 2 tick 重新瞄准。投影机体探测每 6 至 8 tick 错开，沿墙受阻时另用独立计时器检查左右净空，不扫描周围所有实体。发现顶部受限时也检查下方，避免直接降入地面。

非队长步兵确认眼睛到枪口、枪口到目标两段射线。若出口受阻，记住本次失败，等射击片段结束后才尝试横移。后撤优先，失去视线时优先绕障，换目标会清除旧的横移请求。没有变更动作资源、骨骼采样和绘制提交方式。

受击单位仅在服务器端以至少 40 tick 的间隔通知附近闲置单位。接收者须在 3 至 14 格范围内，且没有攻击目标。接收的内容只有受击位置，不转发通报。步兵将一次探路延后 1 至 7 tick，Shank 最多搜索 30 tick。发现真实目标后取消搜索。正在播放受击动作的步兵不再重新触发同一动作，20 tick 冷却从片段结束时计算。

双连接压力测试记录在 validation/runs/fallen-pressure-20261223。该场景通过隔离的 gameTest 运行。网络延迟、射击统计、玩家替身和提高血量的压力参数仅用于验证。

离线生成命令为 `python -B tools/fallen_integration/compile_shank_effects.py E:/destiny2mod-workspace/validation/runs/shank-fx-20261223 E:/destiny2mod-workspace/art/enemies/cabal_20261218/shank_j4`。生成附层再运行下方命令。原始索引及本轮对照见 shank-assembly-20261223/assembly-report.json 和 validation/runs/fallen-tactics-20261223/README.md。

```powershell
python -B tools/fallen_integration/compile_shank_responses.py E:/destiny2mod-workspace/validation/runs/shank-fx-20261223 E:/destiny2mod-workspace/research/runs/shank-assembly-20261223 E:/destiny2mod-workspace/art/enemies/cabal_20261218/shank_j4 src/main/resources/assets/destiny2mod
```

### Marauder 透明绘制

普通实体着色、骨骼调色板和队长的不透明批处理保持原方案。Marauder 的半透明层复用 entityTranslucent 的状态和 Iris 通道。只在可用的 OpenGL 4.3 计算路径下启用。对不支持计算、特殊顶点消费者、轮廓或旁观者半透明继续走原实体接口。

每个渲染段携带姿态、光照、受击和实体属性。先按蒙皮后四边面 0 与 2 号顶点中点调用游戏当前的 VertexSorting，对整个材质段排序，再切分为最多八个实例大小的输出。着色器按排序后的索引展开 36 字节普通实体顶点或 54 字节 Iris 顶点。透明颜色仍为原 ARGB 0x5ab4cde1，Iris 的法线、切线和中心 UV 在蒙皮后计算。GPU 读回对照只在独立验证源中执行。

## 重新生成和核对

在工程根目录执行以下命令。测试输出目录按工程约定单独登记，Java 使用正式运行时类路径。

```powershell
$preflight = 'E:/destiny2mod-workspace/research/runs/enemy-preflight-20261223'
$j4 = 'E:/destiny2mod-workspace/art/enemies/cabal_20261218/shank_j4'
$assets = 'src/main/resources/assets/destiny2mod'
python -B tools/fallen_integration/compile_shank.py $preflight $j4 $assets
javac -proc:none -classpath $cp -d $work tools/tests/ShankPoseChecks.java
java -classpath "$work;$cp" com.atlanticpho.destiny2mod.client.render.enemy.ShankPoseChecks $assets $work
python -B tools/fallen_integration/check_shank.py $j4 $work
```

原先透明绘制测试已归档为 validation/runs/fallen-air-20261223/SUMMARY.md。报告中将全场景帧间隔与实体调用耗时分开列出，后者无法覆盖 Iris 延迟提交。