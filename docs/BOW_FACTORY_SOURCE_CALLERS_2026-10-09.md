# BOW-03：创建参数的窄调用链补充

这是生产冻结后的离线补充，不改 Java、已安装资源或正式 JAR。当前交付仍为：三一52的原标量初始化接通，`dynamic_writer_recovered=false`；三一52后续writer、缇可49的DC、三一54/55的359仍开放。主要状态见 `BOW_CURRENT_NATIVE_INPUTS_2026-10-09.md`。

当前映像中，两处可变key追加由 `172C0C0@172C2C2/@172C2EE` 执行，key来自该函数原RDX配置 `+170/+174`。唯一直接上游是 `17296B0@1729BD1`。该分支实际选择器为 `80803F32/80803F31`，不是由弓draw变量名称推断；第一参数值来自实际actor的相对空间float4，第二参数从调用者标量取得。没有恢复本弓的配置key，因而不能把两者命名为DC或359。

再上一层的真实调用为：

| 目标 | 原CALL地址 | 归属函数 |
| --- | --- | --- |
| `172C0C0` | `1729BD1` | `17296B0` |
| `17296B0` | `17293E2` | `17291B0` |
| `17296B0` | `1729AE3` | `17296B0`，递归effect分支 |
| `17291B0` | `1725B11` | `1725740` |
| `17291B0` | `1725EFB/1726113` | `1725CA0` |
| `17291B0` | `17269B0/172702E` | `1726180` |

`1725740` 从实际事件实例 `+58` 的资源handle及 `+5C` 的subindex构建view，经原 `10F10C0/10F1130` 取得definition数组条目。当前compiler metadata明确对应 `80808179` 的work数组：count在 `+1D8`，relative在 `+1E0`，元素为 `8080816B`，宽24字节；原helper访问 `definition + relative + 200 + 24*index` 的相对配置指针。相同caller还调用另一个view入口 `10F1370`，不能将其返回对象与上述配置指针混用。

同一弓的实际effect-owner清单及源SHA逐项检查，共87个work节点，声明类型仅 `80802FFD/80806640/808067B9/80806A52`。这一步没有恢复它们与上述factory common配置的typed变换/实例绑定。没有把这些节点邻近 `+170/+174` 的原字节当key，也没有因为未直接找到某类型就宣称完整游戏不存在该值。单纯将原source payload的物理偏移套到factory配置会把相对指针读成参数hash，不能用此途径关闭余项。

可重跑审查：

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline'
python tools/weapon_pipeline/audit_bow_factory_source_callers_current.py `
 E:/A1/weapons/workbench/814876685/runs/latest_20261007_814876685 `
 E:/A1/weapons/workbench/3260753130/runs/latest_20261007_3260753130 `
 --out build/bow-gap-producers-20261009/factory-source-callers-current
```

已通过8处精确CALL集合、两个实际typed dispatch descriptor、work数组声明及87个owned node/源SHA检查。`report.json`保留 `source_configuration_instance_resolved=false`、`dynamic_writer_recovered=false`、`production_modified=false`；原helper和全部直接caller反汇编一起保存。

最短未完成入口是 `172C0C0` 的这两把弓同实例RDX配置及目标值，或scope graph原 `E0710` 的同实例写槽事件。若恢复到准确的实际字段/事件，可直接产生profile并接现有对象图，毋须先移植整个命运2引擎。现有离线映像和已拥有资源尚不能证明该输入属于draw、ADS、perk计数或其他游戏状态，因此没有安装推测的动态效果。
