# 堕落者步兵接入

本批覆盖现有注册表中的 Dreg、Wretch、Vandal、Marauder。队长仍使用原有 CAP1 数据、着色器和提交方式。四种步兵沿用相同实现，按物种选择姿态库和绑定空间。未新增注册项，也没有把 Special3 外观分配给常规 Wretch。

## 装配与存档

输入取自工作区 `research/runs/enemy-preflight-20261223` 的 `motion.json`、`mounts.json` 和按内容摘要存储的对象。使用 V4 常规装配，保留独立武器。原来的 17 个非队长装备 ID 对应 15 组装配。

| 物种 | 装备 ID 数 | 身体顶点 | 携武器后顶点 | 骨骼矩阵槽 |
| --- | ---: | ---: | ---: | ---: |
| Dreg | 6 | 5176 | 7384–9084 | 73 |
| Wretch | 3 | 5532 | 6376–8380 | 73 |
| Vandal | 4 | 5596 | 7804–8924 | 72 |
| Marauder | 4 | 5504 | 7852–7984 | 74 |

同一组内的两个武器 ID 均可从存档或刷怪蛋选中。Dreg 的 80A6DB7C 与 80A6DD0B 组合显示手枪和短刀。Marauder 的 80A6DFDC 与 80A6DB65 组合显示两把剑。Wretch 的 80A6DD0B 在两个插槽使用同一材质，合并为一次武器提交。左右顺序按交付表的 R 和 L 挂点执行。将旧 ID 映射到整组外观是 MOD 适配决定，保留原 ID 的攻击类型和动作选择，双持外观不自动授予另一种攻击。

非队长的远程攻击仍走现有 WalkerProjectileEntity。没有将队长的射速、AI、弹道或枪口特效套用到其他兵种。枪口锚点沿用已有数据，其中部分来自几何估计。骨骼随动通过也不能证明各武器的原生发射器语义。

## 资源与运行时

资源准备阶段从 variants.json 的 textures 有序数组读取身体与武器依赖，按物种和零件名区分网格，按资源路径共享贴图。含队长共 27 份网格、21 张基础贴图。沿用交付分辨率，18 张为 1024，三张近战武器贴图为 2048。每个资源版本仅注册一次共享纹理，重载时由版本持有者统一释放。跟踪中的实体决定实际网格驻留与高分辨率上传，世界退出释放网格。普通绘制不访问文件。

每个身体的 36 个手指方块由 552 个局部蒙皮三角形替换，保持原对角线、骨序、UV 和权重。姿态采样沿用队长的每实体缓冲。实体隐身、轮廓和特殊顶点消费者仍通过游戏的顶点接口提交身体及每件武器。诊断和回读仅在外部 gameTest 运行。

## 复核

从工程根目录运行以下命令。编译时需保持 assets/destiny2mod 的目录结构，工具在同级 data 树写入装备索引。为核对成品，可将输出指向外部已登记目录下的 assets/destiny2mod。

```powershell
$ep = 'E:/destiny2mod-workspace/research/runs/enemy-preflight-20261223'
$assets = 'src/main/resources/assets/destiny2mod'
python -B tools/fallen_integration/compile_captain.py $ep --infantry --out $assets
python -B tools/fallen_integration/check_assets.py
```

逐物种用 check_captain.py 的 `--actor fallen-V4-dreg` 等参数执行 `--prepare`。用 Java 21 在正式运行时类路径下执行 tools/tests/CaptainPoseChecks.java，依次传入 reference.bin、draw.bin、物种小写 ID。最后以同一 actor 去掉 `--prepare` 再执行检查。队长使用 `captain-captain` 和 `captain`。

测试方法、场景和实测结果见工作区 `validation/runs/fallen-squad-20261223`。每种步兵的 190 段参考流用于矩阵和挂点复核，游戏实际加载的动作库另行核对。二者的段数不能相加作为游戏中可用动作数。
