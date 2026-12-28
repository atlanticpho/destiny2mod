# 卡巴尔敌方装配

本目录的工具在开发时读取工作区。游戏只读随 MOD 分发的目录、网格、动作和图集。

```powershell
python -B tools/cabal_integration/build_cabal.py E:/destiny2mod-workspace
python -B tools/cabal_integration/verify_cabal.py
```

完整构建使用冻结的 `research/runs/enemy-preflight-20261223`、`art/enemies/cabal_20261218` 的播放缓存，以及运兵舰对应的本地 80A5A388 绑定原件。需要 NumPy、SciPy、Pillow。发布前运行完整构建和检查。检查工具会报告未引用的输出，清理前需核实归属。

## 入口

可以使用创造模式刷怪蛋或 `/summon destiny2mod:cabal_legionary_base` 测试。注册表见 `enemy/cabal/CabalRegistry.java`。可用等级后缀为 `base`、`elite`、`miniboss`、`boss`。

| 实体前缀 cabal_ 后的名称 | 装配 |
| --- | --- |
| legionary / phalanx / psion / centurion | 军团士兵、盾兵、灵能士兵、百夫长，各四档 |
| gladiator / colossus / incendior | 角斗士、巨像、焚烧者，各四档 |
| war_beast / scorpius | 战兽、天蝎炮塔，各四档 |
| barrier_colossus / unstoppable_incendior | 屏障巨像、势不可挡焚烧者，各四档 |
| bracus_zahn / goliath / harvester / drop_pod | 单独装配，无等级后缀 |

运兵舰需要上方和机腹留有空间。检测到目标后投放三名军团士兵和一名盾兵，随后升空撤出。坦克主炮使用原装配偏置轴。百夫长使用烈日元素池。屏障巨像沿用已有屏障反制。势不可挡焚烧者支持电弧致盲、点燃和冻结碎裂入口。

## 空投和战斗资源复核

从项目根目录运行下列命令。输出目录使用本轮单独登记的研究目录，禁止写回已冻结目录。空投效果依赖工作区研究目录内 cabal-native-combat-20261224 和 cabal-native-combat-20261224-r2 两组 SK2999 原件。射击图集由 compile_cabal_shots.py 生成，单独重算空投图层可用 compile_pod_effects.py 和第一组空投目录作为输入。

```powershell
$source = 'E:/destiny2mod-workspace/research/runs/cabal-native-combat-20261223'
$extra = "$source-r2"
python -B tools/cabal_integration/resolve_cabal_actions.py $source $extra $out
python -B tools/cabal_integration/check_cabal_controller.py $source $extra $out
python -B tools/cabal_integration/compile_cabal_shots.py $source $out
python -B tools/cabal_integration/verify_cabal.py
```

空投舱可用 `/summon destiny2mod:cabal_drop_pod` 测试。需要舱体下方支撑和上方净空。消散开关使用 80FDA7C8 中的延迟写入。效果根对齐直降动作、舱壳消退后释放一名焚烧者和两名灵能士兵均为 MC 场景调度。贴花读取 815ABE46 的 t3 颜色和透明度与 815B8EA4 的 t2 遮罩。10 个分段组的 60 条直接子粒子引用在准备期转换为图集和曲线。间接槽、完整 GPU 发射和原版活动出兵条件尚未还原。

## 资源与边界

- `enemy/cabal/catalog.json` 给出每档使用的贴图、CAP1 分段、每个状态的原动作标识和姿势数据。姿势由原有离线动作和装配计算得出。原动作文件只读。兵种装备、状态触发、帧时钟与战斗数值由 MC 控制器选用。原动作库未全部映射。
- 角色局部蒙皮保留多骨权重。多于四路时预合并剩余矩阵的线性组合，各段不超过 76 路。资源重载时共用相同几何和动作。每个材质仍有独立绘制状态，GPU 按跟踪实体请求。
- 勇士和 Zahn 的发光蒙版取自对应源图集，使用满亮层。当前没有完整法线与表面材质还原。盾兵面板使用 80E1C0E3 的收放帧，待机保持末帧，破盾后暂时隐藏。能量屏的两种装配共享图集下半幅。原版场景选择及完整状态机仍有缺口。
- 远程使用共享弹体配置，枪口按装配取样近似。16 种射击配置复用公共弹体和特效批次。巨像制导按 2960 的激活时间、距离、飞行年龄和周期时钟计算，肩射时机保留 MC 规则。运兵舰投放时序和落点采用 MC 规则。拦截者按独立原生载具另行处理。没有修改自然刷新、据点和公共事件表。
