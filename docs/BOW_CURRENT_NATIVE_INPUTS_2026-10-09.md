# 弓原生动态输入：当前 getter、原曲线与剩余来源

本页取代 `BOW_DYNAMIC_INPUTS_2026-10-08.md` 末段“后三个 getter 未知、46 未启用”的历史结论。现已恢复当前版本四个 getter 的运算、原定义持续时间和取消系数，三弓46箭光已接入；后续实际父角色方向来源也已恢复并接入明确 MC 适配。最新增量已接三一52的**原标量初始化**，没有恢复其动态写入者。**BOW-03仍开放**，49/52/54/55仍有三个独立未恢复动态输入。解码表达式、执行 getter、接入 MC 生命周期分别记录；下文较早“52继续中性”的叙述为历史，以“原标量初始化”节为准。

## 当前原程序与 getter

仅执行本机当前 `245048.26.10.05.2202.v500_live.main` 资源对应程序。磁盘 EXE SHA256：`cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`；离线 bootstrap 冻结映像 SHA256：`351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031`。这是部分恢复映像，不是完整游戏初始化，未查询在线更新状态。本次没有借用旧 getter、旧 VM 或旧导出作正确性对照。

owned definition、reciprocal owner/config、float4 accessor、selector逐资源SHA核对：`7AA347DD / 8C2B3422 / F7B1BF03 / E0DE5647` 对应 `80802CE8` selector `5 / 7 / 8 / 9`。当前 type metadata / registration 将它们分别关联到 `BD13C0 / BD0DF0 / BD0290 / BD0FB0`。`source_bow_native_inputs.py` 按结构发现，不按武器ID猜值。

原时间 helper 将 ticks 除以 **673200**，零时长阈值为 float32 `0x38D1B717`。实际原函数在 Unicorn 执行1,440个受控状态/时长用例，四分量和validity逐float32位一致。只替换显式fixture的受保护scalar读取、零时长初始化及安全cookie，未执行整个游戏输入栈。

| 原 getter | 当前原行为 |
|---|---|
| 5 / `7AA347DD` | elapsed/duration0夹限0..1；state0/7用retained elapsed；0/1/2/7 validity=false |
| 7 / `8C2B3422` | 仅state4：`(elapsed-duration0)/duration1`夹限；其他0 |
| 8 / `F7B1BF03` | state5：`(elapsed-duration0-duration1)/duration2`；state6固定1但validity=false；其他0 |
| 9 / `E0DE5647` | state8返回1且validity=true；其他0 |

三弓原 duration=`1 / 7 / 0`秒。第一段在游戏中受属性/perk影响，MC使用服务器接受的实际当前charge duration；第二/三段保留原定义。取消penalty均`.9`；三一/一去不返decay=2、recovery=.25秒，缇可decay=1.75、recovery=.4秒。当前 `BD03B0 / BD17C0 / BD13F0` 指令提供3→4→5→6及state8处罚/衰减/恢复证据。外部原调用方如何在两类cancel间选择、完整retained restart语义尚未恢复。

## MC 生命周期适配

`NativeBowMaterialInputs`仅提供表现值，不授权射击。accepted charge session未夹限elapsed和实际duration驱动原getter；本地释放冻结elapsed至discharged。显式取消、同请求拒绝才进入state8；正常射出清零，不将射出当取消。取消按原系数处罚/衰减/恢复，没有补任意时长；换世界/槽/实例清旧表现。

本地第一人称及同实例`sampleHeld`第三人称都可取得取消profile。远端由匹配实体/世界/weapon instance的服务器session提供elapsed。旧`duration+5s`清理会截断原7秒hold，已使用实际server stop/release；泄漏兜底遵循 `WeaponChargeService.valid()` 的fireOnRelease 1200ticks合同。无匹配会话不复制本地值。

`State.renderBow`仅逐帧刷新无状态原DAG弓后继，不推进fixed-clock插值或反馈。已修正稳定共享前驱残留active集合而误判环的bug。实际生产State原文独立javac回归覆盖共享DAG、hold/overdraw/cancel/clear以及反馈/插值不重复推进。

## 当前 object VM 与链式曲线

当前object VM=`443750`，dispatch table=`446690`。`0x28` handler=`4449C7`，明确为**splat_x**，不是negate；100组非均匀float4对照通过。`0x47` handler=`446235`调用当前`C2EBB0`，前一栈值是float4 fallback，栈顶是curve input，10个原float4常量。

第一knot前保留fallback四分量；进入第一组执行原spline，进入第二组替换第一组。多项式 `(c3*x+c2)*(x*x)+(c1*x+c0)` 按原比较mask对float bits做XOR，不可改为求和或重排乘加。

- 未修改当前完整object VM：3,575个chain、7,020个普通Spline4/8、774个三弓原完整D9ED程序、100个splat_x用例，四分量float32 bit一致。涵盖非均匀输入、fallback、随机原形系数、knot前/等于/后及NaN原比较。
- 实际生产 `NativeObjectChannels.Expression` 和 `NativeMaterialTime.Expression` 原文独立编译：11,214个有限native fixture×两个执行器×四分量逐位一致。后者既有spline求和/重分组已改为原f32/XOR内核。
- 一去不返原D9ED的0x47现可解码，47身体/瞄具两层恢复原charge/cancel曲线；不是该枪固定模板。

证据：`build/bow-native-inputs-20261009/current-object-vm/{report.json,production-fixtures.json}`、`current-object-java/report.json`。安全cookie是唯一VM stub，受控输入不证明其余原producer恢复。

## 实际消费者及余项

| 武器/原层 | 已接通 | 独立未恢复输入 |
|---|---|---|
| 三弓`80CF63FE` / 46箭光 | 四getter→07AA→原PS/原mesh bones | 无该层新增未知输入；MC生命周期是明确适配 |
| 三一/一去不返`80CF6A09` / 47身体/瞄具 | charge、cancel、D9ED；一去不返chain已补；实际父actor方向50BC→原两角度分量 | 原live parent-handle/actor aim override调度由MC实际角色方向适配 |
| 三一`80CF6A0F` / 52两个flow层 | D9ED/overdraw数学及`8B1CAF28`原typed初值已接；原表达式保留 | `8F1C92AD` identity→`8B1CAF28`后续动态producer/writer |
| 缇可`80CFD53F` / 49 | `288241AE/F7B1BF03/D9ED22AC`原后继 | `DC11C6CF`缺owned source provider |
| 三一`80CFA91E` / 53 | 原ADS alias、D9ED charge/cancel | 无该层新增未知输入 |
| 三一`80CFA916` / 54 | 原材质/采样及弹药通道保留 | `3592477A`缺owned provider |
| 三一`80CFA91B` / 55 | 原VS G/B动态、ADS、D9ED、equipped插值、父actor方向 | `3592477A` |

`8B1CAF28`本轮进一步发现：当前原accessor `80CEA58E`→`8080875C` selector1，`80CEA4CD`→`80808768` selector1。当前registration `DBFACC..DC0CA6`关联 `16CADA0 / 16CAD70`，原函数只读对象+20的float4 / float。**读值getter不是写入producer**，不能据此给52补draw值。原accessor/type/registry证据在 `build/bow-native-inputs-20261009/sibling-accessors/`。

继续沿实际注册表追到ordinal0 `1649C30 / 1649BD0`：它们从actor存储读取对象[8]指定字段，复制float4 / float到对象+20。原`80808760` group的`8CAF0`合并目标记录、`8D0F0`按原dt推进及发布字段；这证明通用存储/更新通路，不证明该弓具体状态调用者和目标值。`80CEC082`中的8B配置回指该group，但序列化配置偏移不能直接充当运行时actor字段偏移。

`50BC8D0A`在三一`80CECBA9`和一去不返`80CEC083`均来自原parent别名 `5F6317D5:369E2D86`。后续已沿实际第一人称camera owner恢复绑定，详见下一节。`811C9DC5`是FNV空namespace，`5F6317D5`才是名为parent的namespace；不把默认namespace输入都当成父actor。

未知输入继续原有显式neutral，不删层、不复制其他charge、不猜值。表中余项没有因46完成而关闭。

## 续轮：实际父角色方向来源与接入

六个已选FP actor `80C304B0/B1/B9、80C46595、80C4697B/7C` 的 typed component/binder 分别将原graph `80C30362/80C30391/80C3001B` 的 default-namespace `369E2D86` 输出绑定到同实例 `80C2FE8F` shaped property。该property位于 **runtime `80802E74` body+0x678，absolute 0x1540**，不是definition+0x678；reciprocal configuration是`80802C28`。源 accessor `80A5B60F` 实际指向`80802E74` selector59。通用编译器验证原parent alias、typed成员序号、双方endpoint/schema/offset、reciprocal引用、property hash、accessor和源SHA后才准入50BC，不凭同名hash注入。

当前registration将selector59关联`C0390`：读取actor+0xB2C方向，经`22EFF0`原XY mask计算四分量 `[atan2(y,x),atan2(-z,sqrt(x*x+y*y)),0,0]`。当前原getter、copy、XY mask、长度及validity原指令在Unicorn执行519个方向；仅原CRT import显式桥接Windows UCRT atan2f。实际生产Java与MC/source逆变换误差最大`1.1920929e-7 rad`；两个上分量原始float位为0。

MC每render读取当前实体实际`getViewVector(partialTick)`，经既有导入坐标 `[source.y,source.z,-source.x]` 的逆变换 `source=(-MC.z,MC.x,MC.y)` 输入原getter数学。单位方向和弧度不套16→38模型缩放；weapon左右手mesh镜像不反射父actor世界方向。原live parent handle选择和actor aim override调用没有执行，明确属于MC适配，不能称整套原角色程序已移植。实际50BC写入标准State/渲染快照，随后逐帧刷新其无状态原DAG；feedback和插值仍只在原固定时钟推进。

当前package fingerprint为`38ac909dd2b1cf75c4dae79aa134aade89af150111d4348bed81f8b0f09a0f7c`，camera discovery cache为`2f5461707cb67f5b459e227273b7bab0c60342abec8a88b24af4c6944da08f92`。本轮live Charm重导六actor、三graph、同native component，十个正依赖与cache逐字节一致；getter accessor另本轮导出。三root保留十一文件及`source/bow_actor_direction/current_dependency_evidence.json`，编译器再次核对闭包与SHA并嵌入profile。**未把cache剩余组件声称为当前fingerprint重新验证。** 新增资源导出时由`ensure_binding`按当前包fingerprint发现actors及实际accessor依赖。

证据：`actor-direction-current/{report.json,fixtures.json,live-source-revalidation.json}`、`sibling-accessors/fp-actor369-bindings.json`、`actor-direction-state-runtime/report.json`（均位于`build/bow-native-inputs-20261009/`）。独立State回归覆盖actor-only graph、共享稳定前驱/方向后继、逐render转向、四分量、feedback/插值不重复推进；实际vanilla/Photon验收由主任务统一执行。

8B本轮明确实际owner：Trinity主pattern `80CED4A5@0x19A0` 把graph `80CECBA9` 的8B endpoint绑定到**标量 `80CED318@0x330`**，不是仅因同hash出现就选向量`80CEC082`。标量getter只读取+0x20。历史追踪的 `8D920→8D3B0` 与 `FD5A20` 是向量/graph发布路径，**不是该标量组的 setter**；当前实际标量调用层已在下节修正。本枪owned translator channel表没有8B输出，不能把通用writer当本枪producer。本轮259,056个sandbox资源中43个精确8B命中，保留完整匹配清单；其中8个`80806927`是TFX表达式资源，而非BScript状态writer。同枪projectile`80CF0254`的8B字段为namespace输入与property表达式消费者，尚不能推出标量目标值。

沿源接口又定位主实体`80CED4A5@0x3CF0→80CED318+0x230→80CEA4CC`及`@0x3958→80CEA4CB`，它们是实体的暴露/导入接口表，**不是setter实际调用**。投射物实体`80CF0258`也有相同setter accessor，但其真实owner是独立组`80CF00DD`，不能跨owner套给主枪。复跑工具`audit_bow_scalar_owner_current.py`严格核对typed binder、原scalar/accessor reciprocal pair、selector、当前owned translator输出与检索范围；回执`build/bow-native-inputs-20261009/scalar-owner-current/report.json`明确`actual_weapon_writer_recovered=false`。52的`8F1C92AD`继续中性；并未凭注册入口或零初值制造动态目标。

## 续轮：8B实际标量写接口与调用边界

当前 `80808764`（descriptor `1432DB7B0`）注册于 `DC045C`，五个方法依次为 `8ECD0 / 1649B30 / 8F090 / 8EE40 / 8EE80`，不属于向量 `80808760` 的方法表。`1649B30` 按原 definition 行中的 hash 查 index；`8EE40` 以 hash 查 index 后调用 `8F090`；`8F090` 按48字节 runtime 行、原上下界写入 scalar `+0x20`，再通知字段更新。`8ECD0` 从 `10F1750` 返回的32字节 hash/value 表恢复多个值；`8EE80` 是另外的差量应用入口。该表的实际传入者仍未定位，不把通用恢复入口当本枪状态输入。

本轮对当前冻结映像 `0x1000..0x215C000` 的 rel32 候选逐条反汇编，只承认实际 CALL/JMP immediate：`8F090` 的直接调用只有 `8EE40@8EE6D` 和 `8EE80@8F02C`；`8ECD0/8EE40/8EE80` 未出现外部直接调用。各 callback 的完整64位地址在当前映像只出现在其原注册 method table。因此最相关的剩余入口是**注册接口的间接 dispatch**，不是继续沿已排除的向量发布器找标量值。此结论仅限该部分 bootstrap 映像和已列扫描代码范围，不能声称原游戏没有其他写入者。

对本枪已导出的全部 `source/raw` 做实际 setter schema/accessor 检索，只有 `80CED318/80CED4A5` 与独立 projectile `80CF00DD/80CF0258` 命中；package BScript class（`80800000`）未引用 `8080876A/6B` 或 `80CEA4CC/CB`。这排除了本次 owned class 直接声明该 setter 的假设，仍不能由实体暴露表推出实际调用事件或目标值。主枪 `80CEC077` 的8B namespace/property 段以及 TFX/对象图中的同名输入均未取得调用该标量 setter 的证据。**没有接入猜测的 draw/过载值；52余项仍开放。**

可复跑 `audit_bow_scalar_writer_dispatch_current.py <三一当前root> --out build/bow-native-inputs-20261009/scalar-writer-current`。已运行通过，回执包含当前 schema→registration、确证直接调用、完整 callback pointer 位置及 owned source SHA/命中范围。原 `scalar-owner-current/report.json` 中 `native_generic_setters` 列是历史向量追踪信息，以本节和新的 `scalar-writer-current/report.json` 为准。该审查没有改生产 Java、安装资源或运行 Gradle/MC。

## 续轮：原标量初始化，仍不等于动态写入者

本节修正前文早期“getter前的引用位置就是runtime行”及“初始化从actor字段复制”的解释。`80CED318+0x330` getter引用的 `0x320` 是**序列化runtime handle**：`(80CED318,80808768,0x190)`；真正runtime行位于 `0x190`，其反向引用为 `(80CED318,80808769,0x320)`。因此实际8B原初值来自 definition `0x320+0x40=0x360`，runtime值在 `0x190+0x20=0x1B0`。当前 `1649BD0` 原指令解析资源表中的definition handle，将definition `+0x40`的原float bits复制到runtime `+0x20`，不是任意actor字段读取。`16CAD70`再将该float splat成四分量。

`source_scalar_material_inputs.py` 从每把枪实际pattern的typed binder验证owned graph、标量component、getter接口、成员序号、runtime/definition reciprocal引用、accessor `80CEA4CD→80808768 selector1` 及SHA，才生成 `scalar_initialization`。三弓共有标量组，但只有三一实际消费8B的52层准入此profile。原8B初始化为float32 `00000000`；该值是原定义明确给出的初始化，不是未知运行值填零。三一52保留原8B输入和完整后继AST，移除了编译时neutral常量替代；缇可和一去不返没有不必要地注入该叶。

生产 `NativeScalarMaterialInputs`/`NativeObjectChannels.State` 只在新实例初始化一次，之后 `publishScalar` 的实际状态发布可在tick和render间保留，范围与当前原setter `8F090` 的 `[-100,100]` 一致。尚未猜测或安装draw、Lightning Rod、ADS等动态调用者；profile、property及proof均保留 **`dynamic_writer_recovered=false`**。状态发布接口存在不能当作原事件已接。

原指令验证将runtime值先污染为77，再执行未修改的 `1649BD0→16CAD70`；三弓3个owned scalar行共9案与各原配置float bits完全一致。仅资源表是显式离线loader fixture，无scalar读取stub。实际生产State/Expression原文独立javac回归另验证初始化、后续发布、5次tick/render不覆盖、未知key拒绝、原上下界及换实例重置，既有弓/方向/DAG/反馈检查保持通过。

可复跑：

```powershell
$env:PYTHONPATH='build/weapon-tools/python;tools/weapon_pipeline'
python tools/weapon_pipeline/check_scalar_material_initialization_current.py <3个当前root> --out build/bow-gap-producers-20261009/scalar-current-oracle
python tools/weapon_pipeline/test_bow_native_material_runtime.py --out build/bow-gap-producers-20261009/scalar-state-runtime
python tools/weapon_pipeline/install_bow_native_material_inputs.py <当前root> --out <独立报告目录> --install
```

三份源profile已重新生成安装，均0 compiler gaps；它们不表示剩余producer全部恢复。正式Gradle、客户端和JAR验收仍由主任务执行。

## 续轮：DC/359的精确工厂参数接口

实际object graph runtime是 **`808095B1`**，不是名称相近的 `80809598` 接口。当前typed registration明确：ordinal2 `E03C0`初始化，ordinal10 `E0710`按channel index写float4并传播dirty状态，ordinal8/11 `E2650`取槽，`1647370` accessor最终读取runtime `+0x58`相对数组中 `index*16`的四分量。两实际scope的runtime/definition reciprocal引用和 `80800090` float4数组已核。

原 `E03C0` 通过 `10F1750` 查询 **`80809599`** 创建参数，再调用 `E2680`。该参数 `+0x10` 为32字节patch行数，行首在 `+0x20`，hash在行 `+0`、float4在 `+0x10`；另有四组inline hash `+0x420/+0x440/+0x460/+0x480`，float4在各自后16字节。unused hash为 `811C9DC5`。创建参数的原注册ordinal0 `164A340`向该表追加hash/float4，容量32；实际工厂取参数入口为 `929E0`。这条路径是值覆盖入口，不会因为graph import使用default namespace就自然关闭。

已对当前映像的真实CALL/JMP反汇编确认6个 `164A340` 调用点，归属 `414650/851A80/172C0C0/178C4D0` 四个函数；其完整原代码及动态/配置hash取值位置在新报告目录保存。尚未从这些调用者取得**这两把弓对应scope实例**的参数/事件和目标float4，不能把通用append/write接口当本弓producer。

继续对6处实参窄追：4处实际固定key为 `54D040A9 / 49FCE899 / DC44E70B / 22748177`，均不是缺失的DC/359。剩下 `172C0C0@172C2C2/@172C2EE` 两处从该函数原RDX配置 `+0x170/+0x174`读取hash；直接上游为 `17296B0@1729BD1`。新回执记录原key load指令、实际storage地址和这两个配置来源；仍未取得本弓同实例的typed配置及目标值，不把“配置hash可变”当匹配证据。

缇可 `80D0914B` 的DC channel5和三一 `80D03397` 的359 channel2均有原序列化float4初值0。未修改 `1647370` 在两实际原数组上执行并逐位一致，仅证明源初始存储；**未执行原actor factory及其覆盖，也未把这两个0作为已恢复live输入安装**。最短剩余链是选中art实例的 `80809599` 创建参数，或matching owner/index的真实 `E0710` 发布事件，不需要先移植整个游戏引擎。

可复跑 `audit_bow_scope_initialization_current.py <3个当前root> --out build/bow-gap-producers-20261009/scope-typed-factory-current`。已通过2个实际源getter案；`report.json`机器可读记录typed dispatch、源SHA/offset/float bits、创建参数布局、6个确证append调用及 `actual_bow_creation_context_instance_obtained=false`、`dynamic_writer_recovered=false`、`production_modified=false`。三项动态writer仍开放，不称BOW-03完成。

## 材质及验证范围

三弓局部安装保护既有几何、UV、纹理采样、颜色和动画，46引用已存在原mesh bones，不整枪重编。原46 `0.2/width`收起态可产生IEEE infinite slope，保留原值，不补epsilon、不改GLSL掩盖。未修改原PS DXBC与生产GLSL的72案最大归一误差0。

链式曲线增量另完成360案GPU对照：当前原getter/完整原object VM产生受控输入→原TFX常量→未修改原PS DXBC与生产GLSL，覆盖三一/一去不返47（后者身体和瞄具两层）及缇可48、12组状态/elapsed、三组UV与原顶点色。最大归一误差`0.00471506267786026`，低于既有`0.005`阈值，结果`build/bow-native-inputs-20261009/current-curve-gpu.json`。原D9ED有rise/fall=6插值；GPU矩阵明确使用受控固定点表达式目标，不冒称运行原调度或完整原插值器。生产保留原插值描述与固定时钟。

34项object-channel/bow-forward/reticle单元测试通过，含链式曲线、未知叶拒绝、截断、fallback、插值/反馈与既有浏览器参考回归。实际MC输入/第三人称/资源reload和vanilla/Photon渲染由主任务统一验收。本子任务不运行Gradle、不启动MC、不安装正式JAR；数学oracle不替代游戏观感验收。

可复跑（`PYTHONPATH=build/weapon-tools/python;tools/weapon_pipeline`）：

```powershell
python tools/weapon_pipeline/audit_bow_current_native_inputs.py <3个当前root> --out build/bow-native-inputs-20261009/current-getters
python tools/weapon_pipeline/check_bow_current_object_vm.py <3个当前root> --out build/bow-native-inputs-20261009/current-object-vm
python tools/weapon_pipeline/test_bow_current_object_java.py build/bow-native-inputs-20261009/current-object-vm/production-fixtures.json --out build/bow-native-inputs-20261009/current-object-java
python tools/weapon_pipeline/check_bow_arrow_lifecycle_gpu.py <三一当前root> --out build/bow-native-inputs-20261009/arrow-lifecycle-gpu.json
python tools/weapon_pipeline/check_bow_current_curve_gpu.py <3个当前root> --out build/bow-native-inputs-20261009/current-curve-gpu.json
python tools/weapon_pipeline/test_bow_native_material_runtime.py --out build/bow-native-inputs-20261009/production-runtime
python tools/weapon_pipeline/audit_bow_actor_direction_current.py <3个当前root> --out build/bow-native-inputs-20261009/actor-direction-current
python tools/weapon_pipeline/audit_bow_scalar_owner_current.py <三一当前root> --scan build/bow-native-inputs-20261009/sibling-accessors/current-sandbox-8B369 --out build/bow-native-inputs-20261009/scalar-owner-current
```
