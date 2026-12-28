# 堕落者特殊单位与载具

## 在游戏里试用

用 `/summon destiny2mod:pike` 或 `/summon destiny2mod:heavy_pike` 放置无人载具。平地靠近并交互，使用快雀的移动、转向、双击侧闪和跳跃下车。按攻击键开火，使用键推进，重型同时按住攻击与使用键发射双炮。两款都能换乘，耐久和武器冷却随世界保存，乘员离开时清除驾驶权。

载具为原生三角面，普通 80C2FABE 对应 80C2F9CD，重型 80C2F306 对应 80C2F22A。使用 GenerateGbuffer 的有色贴图分区和两级原生 LOD，24 格外选择 LowPolyGeom2。未迁移贴花、透明和发动机特效层、原生车辆动作控制器与专属音效。玩家骑姿按两车分别配置，敌方沿用各自 77 骨和已有局部蒙皮。两者由 pike_seats.py 离线求解座面、肘膝与握把约束，属于 MC 适配，未识别出原版驾驶员专用选片。现有原始动作帧不变。车体缩放、炮口、驾驶参数、伤害与开火间隔为 MC 适配，普通使用 SHANK，重型交替使用 HEAVY_LEFT 和 HEAVY_RIGHT，双发使用 BRIG_SHELL。载具通过命令和实体注册表提供，未配置地图自动刷新。

用 `/d2fallen pike dreg_80a6db7c 1`、`/d2fallen heavy_pike vandal_80a6defd 1` 部署驾驶员。两车均支持渣滓和破坏者。驾驶员沿用步兵感知，车上禁止步战和手持武器显示，由载具引擎转向、保持距离、绕障和射击。持续受阻或车体剩余耐久不超过 22% 时弃车恢复步战。玩家可以接管空车。未让周围巡逻兵自行抢占停放车辆。

普通车的 80A5A8C7 直通底色，80C2F9D1 复现 80C3EBD7 主色与两张图的 alpha 遮罩。重型按 80C2F22C 和 80C2F234 的 UV 区域、常量与遮罩生成静态底色。仅还原这三种材质的 o0.rgb 分支。动态发光、反射和透明层不在此范围。

## 战斗与运输

- Avarokk 在接近时发动范围攻击，远处三连射。67% 和 34% 生命处各有一次增援机会。增援采用已接入的特殊破坏者和重型 Shank。未实现贪婪之握完整地牢流程。
- 四档过载队长共用打断、位移和近身反击流程。过载反制中止蓄力并禁止瞬移。80E11622 作为眩晕展示，80E11414 作为位移展示，均属 MOD 状态选片。两款大型魔眼用 ultra_aoe、ultra_teleport，移动前断开以太连接。fire_1 叠层按参考姿势相对待机合成，未复现原引擎动态权重。技能命中帧、冷却、触发距离均为 MOD 参数。
- 地行者用原版 fire_enter、fire_loop、fire_exit 和 spawn_shank 三段动作。生命低于 55% 时尝试释放两架 Shank，破甲或死亡可以打断。飞船在悬停后驱动 80A8AF66，叠加整机位移，F56 座位信号归零后的首个游戏刻解除父子关系。该时点为服务端适配选择。舰腹高度和倒挂上沿按 J4 现版网格复量。
- 运输舰按 16/10.5 把建模比例换回格，同步换算八个投放位、中央挂点和掩护炮口。静态网格长 31.99、宽 13.30、高 11.75 格。船体无物理碰撞。普通步兵使用两列各四个投放口。80A8A4DE 展开，80A8A4E5 收臂。每排两人，排间隔 3 刻。按各自武器在 80FE32B1 和 80FEF6B7 的 skiff_exit 中选择。离舰没有刀、长矛单列，按剑处理。长矛空中和落地恢复专用分支。侧口、地行者的中央座位和地面传送门互相独立。运输舰掩护射击沿用 ROTARY。没有给未进入步兵投放系统的兵种分配这些动作。

## 重新生成

从仓库根目录执行，使用项目提供的只读原件。下列命令更新已有动作库，保留骨骼顺序和原有网格。离线控制解算沿用项目的近似求值器。保留原始曲线，不能推断与原游戏逐骨输出完全相同。

```powershell
$root = 'E:/destiny2mod-workspace'
$ca = "$root/art/enemies/cabal_20261218"
$d = "$root/research/runs/enemy-preflight-20261223"
$z = 'tools/fallen_integration'
python -B tools/mobility/package_pikes.py "$root/research/runs/pike-heavy-pike-assets-20261218"
python -B "$z/compile_skiff_exit.py" E:/A1/fallen/blockbench_native_animation "$root/art/enemies"
python -B tools/mobility/pike_seats.py
python -B "$z/compile_company.py" $d $ca --tracks
python -B "$z/compile_company_ports.py" $d $ca "$root/research/runs/fallen-company-combat-20261223"
python -B "$z/compile_skiff_ports.py" $ca
python -B "$z/verify_special.py" $ca
```
