# 原版武器准星引用链：2026-10-01

## 当前更正：撤销共享圆点的奔跑映射

用户明确确认 `80A9F02F` 图形不是奔跑准星。此前的 `mc_sprint_shared_center_dot_v1` 只是错误的 MC 指派，不是原版奔跑资源绑定。已经撤销自动导出规则及 5 份显示配置中的该指派，旧报告即使仍带 `mc_shared_sprint` 也不再被编译器接受。当前奔跑使用既有 MC 回退，真正的原版奔跑资源仍未找到。

已验证的源事实仅为：`80A9F033` 节点 125、属性 `0400` 固定引用 `80A9F02F`，该程序绘制共享圆点。其原生可见性追踪停在下文的 `+7B8` 装备状态分支，状态对象来自 `r12+AF0`，`+F0` 标志含义未确认。这些事实不能用于推导 sprint。上轮的 279 组运算对照、客户端 `RETICLE_PASS` 和构建成功，只验证表达式及错误配置的运行，不验证资源语义。撤销清单见 `build/hud-sprint-source/retraction.json`。

## MC 接入更新：内容属性匹配与缺失名称查询

当前实现限定为 MC 腰射／奔跑／瞄准。普通与机瞄的具名包装分别作为状态属性签名；完整 `properties + program_guard` 能唯一对应内容覆盖时，MC 选择该源覆盖程序。匹配不依赖 `+200/+218` 的先后或武器名。空内容行不会误用组件默认；冲突继续报错。这是有源属性对应依据的 MC 选择规则，不是最新版完整原生调度已验证。

此前所有未命名图形输入均导致整图层省略，过于保守。原始 SK2999 `01655370` 在 `0165539A` 将 xmm0 清零，在组件 `+124` 开始的八个名称槽中逐项比较；匹配时才读取基础／动画值，全部不匹配则原样返回零。`check_hud_missing_inputs_native.py` 在固定 SHA 镜像实际执行该函数，10 个未提供的名称均返回零。

最新源布局 `80A9F033` 的主图形节点 111 仅声明 `C29096C3 / C4255DF6 / 4EC47F43` 三个名称。共享根 `80A9F1BE` 没有覆盖这些名称端口；没有连线动态设置名称。`hud_input_contract.py` 校验默认属性组及这些约束，并记录两份源 SHA。MC 对这些源节点未提供的名称沿旧版已验证查询规则编译成零常量，报告保留名称；源节点确实提供但 MC 尚未绑定的未知输入仍不允许默认归零。此项是明确的跨版本 MC 适配，未声称最新版原生查找函数或武器特殊动态效果已复刻。

9 条样本的普通／机瞄已能生成 MC 程序。守夜人选择 `80CF2E2F` 并已在客户端显示，烈日弹丸沿用 `80CEC223`；原有镜内 ADS 保留。灼天之誓普通选择 `80CF2E4E`、机瞄选择 `80CF2E2F`，弓类也保留各自内容图形差异。9 个程序、243 组输入、4887 个表达式结果对照通过；13 项导出／引用测试通过。

奔跑仍未绑定原版资源。本轮进一步追到旧共享圆点 `80BC6F9D` 的可见性：`79.[804].267 → 94.201`，getter `0160DA20 → 0161A770` 读取 THUD `+858`，对应 gameplay HUD `+7B8`。写入位置 `00D9F9DE` 等还检查装备状态与多个位标志，尚不能认定为 sprint。没有据此把最新共享圆点 `80A9F02F` 自动标成奔跑程序。

以下各节保留历次证据与当时的完成边界；当前 MC 范围以上述更新和工作台 README 为准。

本轮已在最新安装包中读出武器内容组到图形程序、图像容器和贴图的实际引用。没有把这两个程序槽擅自命名成腰射/奔跑，也没有安装猜测的 HUD。

## 此前遗漏的入口

旧探针只读 `80802CF4` 组件正文的 `+0x270/+0x288`。烈日弹丸等武器在那里为空，不能据此认定没有准星资源。

同一个组件在 `+0x318` 还有 `8080B773` 内容组数组，每行 `0x2A8` 字节。用 Investment 返回的武器 `content_group` 匹配行内 `+0x10`，才能读到该变种的 `+0x200/+0x218` 程序引用。两个槽的运行状态语义仍未证实。

Charm 将这个组件命名为 `PatternAudioUnnamed`，但本次读到的引用实际进入图形程序和 UI 图像容器。因此“这个组件只管音频”的推断应撤回；不能以工具的已有字段命名代替资源内容。

## 从原始字节读到的分叉

| 武器 | 内容组 | 行内 +0x200 包装 → 程序 | 行内 +0x218 包装 → 程序 |
|---|---|---|---|
| 亡者传说，两版物品 | 85CC555B | 80CF2E30 → 80CF2E2F | 80CF2E33 → 80CF2E2F |
| 守夜人 | A278170C | 80CF2E30 → 80CF2E2F | 80CF2E33 → 80CF2E2F |
| 灼天之誓 | DC9B0D90 | **80CF2E55 → 80CF2E4E** | 80CF2E33 → 80CF2E2F |
| 缇怙卜测 | E8D4A9F1 | **80CED311 → 80CED310** | 80CF2E2E → 80CF2E28 |
| 三体弓 | AA1BE4A8 | **80CEC07C → 80CEC079** | 80CF2E2E → 80CF2E28 |
| 烈日弹丸 | 7D244799 | 空 | 空 |
| 遗言 | DFD28F30 | 空 | 空 |
| 恶虫群 | 3AA2C76C | 空 | 空 |

包装类型为 `8080325A`，其 `+0x18` 直接引用 `80803BC8` 程序。这不是通过武器名字或贴图外形推测出的关联。

实例：灼天之誓的组件 `80CF2E98`，匹配行位于文件 `0xD2F8`，`0xD4F8` 处引用 `80CF2E55`，包装 `+0x18` 引用 `80CF2E4E`。守夜人在同一个组件的另一行引用 `80CF2E30`。只查共用组件的默认字段会漏掉这个差异。

同一个程序也可由不同包装使用：`80CF2E30/80CF2E33` 的八条输入记录只有 `0x010B` 的值不同，分别为 1 和 0。这说明程序引用之外还必须保留包装输入，不能仅导出一张图。`0x010B` 的运行含义尚未命名。

## 图像链与共享资源

程序中的 `80803BD7/80803BD8` 图层记录 `+0x18` 可引用 `80803ECF` 图像容器。容器通过 `80803ED2 → 80803ED5` 数组引用实际纹理。

| 程序 | 图像容器 | 纹理 | 导出尺寸 |
|---|---|---|---|
| 80CF2E2F | 80CEC540 | 80CEC53F | 48×48 |
| 80CED310 / 80CEC079 | 80CEBEEF | 80CEBEEE | 192×192 |
| 80CF2E28 | 80CEC47B | 80CEC47A | 192×192 |
| 80CF2E28 | 80CEBED9 | 80CEBED8 | 192×192 |

这些纹理是分瓣和四格等图层素材，不是一张可直接贴到屏幕上的完整准星。`80CF2E4E` 的两条图层记录没有固定图像引用。标量表达式已在后续步骤解码，表达式结果到图层绘制参数的完整对应仍未完成。

四张图已按完整 RGBA 内容和尺寸导入现有共享纹理库；消费者只保存引用，缇怙卜测和三体弓共用的图不会按武器重复生成。

共享 CUI 布局 `80A9F033` 的 `+0x108` 引用数组类型为 `8080AF04`，其中 `0x3D80/0x3D90` 直接引用同一格式的 `80A9F02E/80A9F02F` 图形程序。这把武器程序和共享界面程序关联到同一种数据格式。**尚未证明它们就是空覆盖武器的回退程序或奔跑程序。**

## 已落地的工具和验证

`tools/weapon_pipeline/hud_program_links.py` 已增加：

- 按内容组精确选行，同时保留组件默认值和变种值。
- 包装输入、图形程序表、图层、图像容器、纹理引用解析。
- 目标 schema、资源 SHA-256、数组范围检查；重复内容组拒绝解析。
- 多武器目录报告、缺失依赖清单、共享纹理导入。

重放本轮已提取的源数据：

```powershell
$env:PYTHONPATH='tools;tools/weapon_pipeline;build/weapon-tools/python'
python tools/weapon_pipeline/hud_program_links.py E:/A1/weapons/workbench/_shared/hud_weapon_links --source-only --shared-textures E:/A1/weapons/workbench/_shared
```

输出位于 `E:/A1/weapons/workbench/_shared/hud_weapon_links/`：

- `catalog.json`：9 个物品记录、内容组和组件来源。
- `hud_program_links.json`：逐武器、逐槽完整解析结果与绝对字节偏移。
- `shared_layout_links.json`：共享布局中两条图形程序引用。
- `verification.json`：9 个物品、5 个不同的武器图形程序、4 张共享纹理，结构依赖缺失数 0。
- `raw/`、`textures/`：原始文件及导出图像。

验证：6 项引用解析测试、4 项共享纹理测试通过。重点覆盖“默认值为空但变种有引用”、相邻变种隔离、重复行拒绝、错误 schema 拒绝、图层到纹理链解析。没有修改 Minecraft HUD，没有进行游戏内验收或重新构建 MOD。

## 本次继续完成：CUI 连线与标量表达式

新增 `tools/weapon_pipeline/hud_cui_links.py`，从 `80A9F033` 的有类型数组读出 **32 个声明节点、141 条属性赋值、59 条连接**。每条连接保留两端的节点、路径、属性端口及源字节偏移，不根据布局位置猜测状态名。

旧版 SK2999 程序的类型注册数据，将当前布局中的类型 hash `BE2F8D76A2D041D1` 对应到 `cui::c_line_art_widget`，`DDD40627A1D59CE5` 对应到 `cui::c_list_view_widget`。结合最新布局的实际连接，得到以下关系：

| 最新布局中的接收者 | 程序来源 | 已读到的连线或赋值 |
|---|---|---|
| 主图形节点 `006F` | 动态数据 | `006E.[0805].027E → 006F.0400`，连接位于文件 `0x2FE8` |
| 图形节点 `007C` | 固定程序 `80A9F02E` | 属性 `0400`，值位于 `0x3D80` |
| 图形节点 `007D` | 固定程序 `80A9F02F` | 属性 `0400`，值位于 `0x3D90` |

这说明主图形程序由运行数据输入，共享布局中的另外两项固定引用图形程序；**没有证明这两项就是奔跑准星或空覆盖回退**。节点 `007C/007D` 分别接收数据端口 `0284/0292` 等控制值，这些值尚未获得状态语义。

主节点保存 `reticle_bloom`、`reticle_autoaim`、`reticle_fov` 的名称 hash，并有来自数据端口 `028A/0285/0289` 的数值连接。程序表达式中还找到匹配 `weapon_charge` 和 `perk_active` 的 FNV-1 名称。名称匹配不等于已确认物理单位、数值范围或 MC 输入换算；另外四个输入 hash 仍未命名。

新增 `tools/weapon_pipeline/hud_graphics.py`，读取 `80803BE5` 表达式记录中的字节码、float4 常量、输入 hash 和缩放标志，编译为 AST 并执行已支持的标量运算。所有未知操作码、原生快速路径和缺失运行输入都会显式报告，不能补零后宣称还原成功。`hud_program_links.py` 已将这些表达式写入每个程序的导出结果。

已核对的旧版原生入口如下，地址均为 RVA，基址为 `0x140000000`：

| 原生入口 | 当前证据 |
|---|---|
| `01647A60` | line-art 渲染消费者，读取程序 `+0x40` 表达式数组并保存计算结果 |
| `0164D620` | 表达式包装器，解析输入、处理参考尺度和非有限结果 |
| `01655370` | 扫描部件中的 8 个输入名称，合并基础与动画输入通道 |
| `003B7A80` | 本轮用于对照执行的通用表达式 VM |

解析器保留程序头 `+0x08` 的参考尺度（当前样本为 720），按源标志执行输入与输出缩放。视口尺度在原生中的具体坐标轴尚未核实，没有硬标成屏幕高度。旧版 wrapper 会检查所有 float4 分量后广播 X；比较运算 `0x0A` 在相等阈值处返回 1，不能照搬通用枚举中的 `LessThan` 名字。

**版本限制：**最新版 CUI 的常量、输入、输出操作码为 `42/4A/4C`，旧版 VM 对应 `34/3C/3E`，另有 `15→12`、`16→13` 算术适配。CUI 输入格式也不同于材质 TFX，不能直接调用材质解释器。旧版属性注册表的行序与最新布局端口也不能直接等同：例如旧表第 5 行是名称 hash getter，而最新 `0405` 端口接收数值、`0406` 保存名称 hash。这里只用旧程序验证已追踪的计算语义，不把旧表行号当成最新状态端口。

`check_hud_graphics_native.py` 固定原生映像 SHA-256 为 `05e1003488d03739f2e9dd7f563f751a8f77bcfe6deee77a8439530ef3b6e26c`。对 5 个武器程序及 2 个共享程序的 **88 段表达式**，进行了 **880 组 float4 运算对照，最大误差为 0**。这覆盖当前样本与测试输入，不证明所有未知程序或最新版原生执行已经兼容；报告明确记录 `latest_native_execution_verified=false` 和 `gameplay_state_binding_verified=false`。

新增可重放步骤（使用能导入 Unicorn 的 Python 环境）：

```powershell
$env:PYTHONPATH='tools;tools/weapon_pipeline;build/weapon-tools/python'
$env:PYTHONUTF8='1'
python tools/weapon_pipeline/hud_cui_links.py E:/A1/weapons/workbench/_shared/hud_weapon_links 80A9F033 --output E:/A1/weapons/workbench/_shared/hud_weapon_links/cui_connections.json
python tools/weapon_pipeline/check_hud_graphics_native.py E:/A1/weapons/workbench/_shared/hud_weapon_links --image E:/A1/fallen/blockbench_native_animation/research/old_executable_synthetic_image.bin --extra-program 80A9F02E --extra-program 80A9F02F --output E:/A1/weapons/workbench/_shared/hud_weapon_links/native_expression_validation.json
python -m unittest discover -s tools/weapon_pipeline -p 'test_hud_*.py'
```

本次 13 项 HUD 解析与运算测试通过。没有修改 Minecraft HUD 或重新构建 MOD；可执行的是导出工具中的表达式，尚不是游戏内完整准星。

## 再次推进：组合布局的数据来源与图元参数

### 主准星已连到 HUD 数据组件

仅解析 `80A9F033` 会漏掉父界面的输入连接。`80803A29` 是 12 字节的子布局实例记录，包含资源引用和两组节点范围；当前样本两组范围一致。父界面 `80A9F1BE` 在文件 `0x2A4` 引入 `80A9F033`，节点基址为 `0x067E`、范围为 `0x008D`。因此子布局的 `006E/006F` 在父界面中是 **`06EC/06ED`**，不能用未重定位的 `006E` 查找父连接。

最新资源给出的链为：

```text
80A9F1BE 节点 0794，类型 57375D793C3628FC
  0200 → 节点 06EC 的 0803             [父文件 0x8760]
  节点 06EC 的 0801 = 1FE69DE10F5124D1 [子文件 0x3C20]
  06EC.[0805].027E → 06ED.0400         [子文件 0x2FE8]
```

旧版原生类型表 `0x0202BA58` 保存同一个完整类型 hash，分配器 `0x015FA440` 调用构造器 `0x015FDDE0`；构造器使用 `0x0304BE38` 元数据，与 `c_thud_data_component` 的注册入口 `0x00089580` 对应。`1FE69DE10F5124D1` 也在原生初始化入口 `0x0007E5A0` 中出现。已确认的是 **数据源类型与资源连线**，没有根据旧版属性表行序推定最新版 `027E` 的状态选择算法。

新增 `hud_cui_composition.py` 按每个实例的源节点基址展开图，而不是按资源 hash 去重后直接拼接。`80A9F1BE` 展开为 **100 个实例、1,944 个节点、1,671 条连接，未解析的连接节点数为 0**。复用同一个布局的不同实例保持独立；循环导入、节点重叠或未支持的双范围重定位会报错。属性组和未命名端口仍完整保留，尚未执行属性组切换规则。

`hud_cui_links.py` 同时新增 `80803ABC` 的 64 位标识解析，避免把 `0801` 的值截成 32 位未知数据。

### 图元现在保存可执行的参数绑定

新增 `hud_primitives.py`，以有类型数组校验每条引用，读取：

- `80803BDD` 中的原点、端点和前后相邻点的表达式编号。
- `80803BE4` 中的宽度与透明度表达式编号。
- 旋转角、镜像标志、未命名的对称模式、图像容器引用。
- 线段连接信息，以及面状图元的半尺寸与原始尺寸模式。

导出器已经将这些绑定写入各程序的 `primitive_bindings`。`parameters()` 接收明确提供的输入值，计算每个图元的参数；没有提供的运行输入仍会报错。未知绑定以 `status=unsupported` 保留原因，不能当成空图元成功导出。

`check_hud_primitives_native.py` 在固定 SHA 的旧版映像中执行原生 SIMD 常量初始化，再从 `01647C4D` 运行到 `01649080`，取得原生 CPU 图元顶点、UV、颜色及传给后续绘制的参数。表达式结果由已解码的求值器注入；图像管理器查找被绕过并保留容器标签，没有执行 GPU 绘制。该程序用于核对参数映射，不能当作最新版游戏或最终准星渲染验收。

7 个程序、两组明确标记的测试输入、720/1080 两种视口尺度，共 **28 次执行、104 个图元案例**：原点像素对齐、旋转、透明度、标志、面状图元边界和无邻接线段宽度均与原生结果相符。折线连接顶点由原生消费者计算并保存在报告中，尚未移植成独立 MC 绘制算法。原生图元还包含边缘扩张，不能简单把这些顶点边界当作可见线宽。

重放命令：

```powershell
python tools/weapon_pipeline/hud_cui_composition.py E:/A1/weapons/workbench/_shared/source_hud_client/ui_graph 80A9F1BE --output E:/A1/weapons/workbench/_shared/hud_weapon_links/cui_composed.json
python tools/weapon_pipeline/check_hud_primitives_native.py E:/A1/weapons/workbench/_shared/hud_weapon_links --image E:/A1/fallen/blockbench_native_animation/research/old_executable_synthetic_image.bin --extra-program 80A9F02E --extra-program 80A9F02F --output E:/A1/weapons/workbench/_shared/hud_weapon_links/native_primitive_validation.json
```

输出仍位于共享研究目录；不修改已安装枪包、不生成 ZIP。新解析能力已经进入通用导出代码，不按武器 ID 特调。

本轮最终检查：20 项 HUD 单元测试通过，104 个原生图元参数对照无失败；没有修改 Java HUD 或重新 Build MOD。

## 本轮推进：原生程序选择、属性合并和空覆盖规则

这次使用与旧版程序同版本的 SK2999 UI 包，提取了 4,752 个有类型资源。主准星布局为 `80BC7152`，布局 schema 是 `80804825`；不能用最新版 `80803C6F` 的属性编号解读旧版注册表。`hud_cui_links.py` 和 `hud_cui_composition.py` 新增显式 `--profile sk2999`，同时处理旧 tag 引用为 4 字节、最新为 16 字节的差异。旧主准星展开后为 3 个实例、102 个节点、94 条连接，没有悬空连接节点。

### 已贯通到真正的程序选择入口

旧布局 `80BC7152` 的 `004F.[0804].0255 → 0050.0400` 对应 THUD 属性表 `02027A80` 的第 85 项。getter `01619960` 读取组件 `+0734`。更新函数 `01605380` 把 gameplay HUD 块拷到组件 `+00A0`，所以这个字段来自 HUD 块 `+0694`。

原版写入链：

```text
00D896D0 按调用顺序应用默认、武器、活动等配置
  → settings +0404 中的图形程序标签
  → 00D90A2B / 00D9338B 写入 gameplay HUD +0694
  → 01605380 拷入 THUD +0734
  → 旧 CUI 的 0255 → line-art 0400
```

这确认了实际选程序的代码，而非只找到图形标签。最新版主线是 `027E`，不能把旧版 `0255` 的数值当作最新版端口。

### 已实现的通用规则

新增 `hud_settings.py`，导出器现在保存 `settings.properties`、原始程序标签及 `+1C` 有符号字段，保留现有兼容字段 `flags`。属性编号不再与图形表达式的 32 位输入 hash 混为一谈。支持只有属性、没有新图形程序的包装资源。

- `00DE7D30` 按 uint16 属性编号合并两个有序表，同编号以传入值为准，容量 256 项；溢出时保留排序靠前的项。
- 程序为空时保留已有程序；非空程序受 `settings+408` 与包装 `+1C` 的有符号比较控制。该函数替换程序时**没有更新 `+408`**，因此实现保留其原值，没有擅自变成“最高优先级累加器”。
- `00C9E320` 对两个槽按一个运行布尔值选择。存在选中的内容行时，即使该行对应槽为空，也不会读取组件默认槽；调用者 `00D8C220` 对空结果另走装备接口回退。只有没有有效内容行时才读取组件默认。旧版默认偏移为 `1D0/1E0`，行 stride 为 `1C0`，槽偏移为 `150/160`；不冒充最新版的相同字段偏移。
- `00D9B5D5..00D9B63A` 比较两路 float 权重，第一路较大时选择槽 0，其余非全零情况选择槽 1，两路全零时隐藏。权重由 `00DE4D10/00DE52D0` 从同一过渡组件求值，分别涉及源曲线 `+158/+190`。上游状态名称仍待确认，不能标成 hip/sprint。

还追到 `01379A10` 将合并后的属性转成显示位集合；读取的是值的低字节。因此这些 ID 是 HUD 显示属性，不是 `reticle_bloom` 一类浮点图形输入。旧版属性编号和最新版编号的语义对应仍需单独建立，尤其不能只凭最新版 `010B` 数值直接套旧版显示位。

`check_hud_settings_native.py` 在固定 SHA 的旧版程序中执行相关函数或基本块：**192 组合并、106 组过渡比较、16 组内容槽选择，共 314 组均一致**。内容选择测试注入已解析的资源指针，过渡比较注入两路权重；没有执行游戏输入、资源管理器或最新版可执行文件。测试不是完整原版状态机验收。

```powershell
python tools/weapon_pipeline/hud_cui_composition.py E:/A1/weapons/workbench/_shared/hud_weapon_links/old_ui 80BC7152 --profile sk2999 --output E:/A1/weapons/workbench/_shared/hud_weapon_links/old_ui/composed_reticle.json
python tools/weapon_pipeline/hud_program_links.py E:/A1/weapons/workbench/_shared/hud_weapon_links --source-only --shared-textures E:/A1/weapons/workbench/_shared
python tools/weapon_pipeline/check_hud_settings_native.py E:/A1/weapons/workbench/_shared/hud_weapon_links --image E:/A1/fallen/blockbench_native_animation/research/old_executable_synthetic_image.bin --output E:/A1/weapons/workbench/_shared/hud_weapon_links/native_settings_validation.json
```

9 条武器目录记录已重新导出，继续共用原有纹理库；24 项 HUD 单元测试通过。此次改变的是通用解码工具和源报告，没有改 Java HUD 或重新构建 MOD。

## 继续推进：视野过渡曲线到准星显示输出

进一步上溯了原生调用：`00DEBCC0` 更新过渡组件，然后分别调用 `00DE4D10`、`00DE52D0`，把两路结果传给 `00D9B570`。`00DECA40` 同时更新视野相关参数；`00DE98F0` 从被引用实体的 `+0AF1` 读取请求级别到组件 `+00F4`，`-1` 是非激活条件。另一路已找到的原生校验字符串是 `&packet->desired_zoom_level`，对应包 `+00B4`；但这个包字段到实体 `+0AF1` 的完整传递还没有连通。因此“属于腰射/瞄准的视野过渡”目前是有调用上下文支持的判断，**还不是足以直接命名最新版两槽并安装的完整证据**。

### 已实现，且不是自编淡入淡出

新增 `hud_transition.py`，提供可执行的版本化流程：

```text
原始过渡持续时间、目标方向、当前进度
  → advance_sk2999（00DECD90）
  → 两条原始标量曲线（00DE4D10 / 00DE52D0 → 003B9FE0）
  → 两路透明度及程序槽
  → 原版可见性阈值
```

- 中途反向保留现有进度；持续时间为零或负值时直接到目标端点。
- 两条透明度曲线独立求值，不强制令它们相加等于 1，也不替换成 `1-progress/progress`。
- 有源资源时，进度 0 和 1 分别强制输出 `(1,0)`、`(0,1)`；缺少原生资源句柄时固定为 `(1,0)`，和“存在但尚未解码”分开处理。
- 原生标量入口会在任意 float4 分量出现非有限值时把全部分量归零；随后各路透明度限制在 `[0,1]`。
- 最终透明度低于原生常量 `0.0001f` 时，显示槽隐藏，程序选择槽仍保留。不能把“当前没有可见准星”误判成缺失程序。

`decode_scalar_curve` 支持调用者明确给定所有权和偏移的内嵌标量表达式，复用已有的 VM 求值器。新旧操作码显式转换；未知快速路径、未知操作码及缺失输入均拒绝。它目前**不自动搜索或认定每把武器的相机曲线归属**，也没有把旧版偏移套到最新版文件。

`check_hud_transition_native.py` 执行旧版完整的进度更新、两路透明度及标量 VM 函数。资源管理器记录由测试注入，使用合成的线性、非互补、越界和非有限曲线，确保测试覆盖规则而非仅验证普通线性情况。显示选择及阈值执行原生基本块，跳过程序变化时重建外部状态的回调。**120 个进度案例、135 个透明度案例、135 个显示输出案例均一致；29 项 HUD 单元测试通过。**

```powershell
python tools/weapon_pipeline/check_hud_transition_native.py --image E:/A1/fallen/blockbench_native_animation/research/old_executable_synthetic_image.bin --output E:/A1/weapons/workbench/_shared/hud_weapon_links/native_transition_validation.json
```

这些验证证明移植的数值规则与固定旧版程序一致，不证明合成曲线就是某把原始武器的曲线，也不证明最新版腰射/奔跑绑定完成。此次未修改 Java HUD、未安装推断的准星配置、未 Build MOD。

## 尚缺的明确边界

1. `+0x200/+0x218` 和包装输入 `0x010B` 在原版消费者中对应的状态；不能直接标成 hip/sprint。
2. 图元的最终 GPU 遮罩、混合、对称复制和完整 MC 绘制实现。当前样本的标量表达式、几何参数绑定及原生 CPU 顶点提取已完成。
3. 最新版完整的空覆盖装备回退链，以及奔跑状态如何改变程序或输入。旧版内容行/组件默认的选择规则和属性合并已实现，不能等同于最新版全部回退已解决。

现在已解决的是样本中灼天之誓、弓类等武器的图形引用分叉。尚未解决的部分是这些已找到的程序如何被原版状态驱动，以及空覆盖武器的回退；不能因此宣称所有武器的准星已经可导出播放。

## 继续推进：读取原始具名类型，补齐武器配置来源

这次不再只查 `80802CF4` 内容分组。动态组件的 body schema 是包内 BScript 类型资源；例如 `80CF2B2C → 80CEA147`，后者是 `weapons.weapon_types.weapon_definition`，`80CEDCCC → 80CEB620` 则是持续装填的派生类。类型资源 schema 为 `80800000`，通过 `+28` 的相对指针读取 `808000EF` 类声明，再由声明 `+28` 读取 `8080010F` 成员表。成员记录包含原始名字、类型、实例偏移和成员标志。

`source_named_fields.py` 根据每个组件自己引用的成员表读取字段，不登记武器 ID，也不通过搜索熟悉的包装标签认定字段。这两个实际类型都明确声明：

| 原始成员名 | 声明类型 | 本次源文件的实例偏移 | 意义 |
|---|---|---|---|
| `hud_state` | `80809FC3` | `E40`，Tag64 在字段内 `+8` | 普通 HUD 配置 |
| `hud_state_ironsights` | `80809FC3` | `E58`，Tag64 在字段内 `+8` | 机瞄 HUD 配置 |
| `crosshair_opacity_expression` | `80808632` | `E70` | 准星透明度表达式 |
| `aim_down_sights_parameters` | `808038F3` | `880` | 瞄准参数中的原始曲线组 |

因此这对**具名字段**不是 hip/sprint。不能把机瞄配置当成奔跑配置。此处源名字的结论也不等于已经执行最新版 `80802CF4` 的完整覆盖优先级与回退调度。

实际补齐的武器定义链：

| 样本 | `hud_state` 程序 | `hud_state_ironsights` 程序 |
|---|---|---|
| 烈日弹丸、遗言 | `80CEC223` | `80CEC223` |
| 亡者传说、灼天之誓、守夜人的基础定义 | `80CF2D82` | `80CF2D82` |
| 提喀乌、三一食尸鬼的基础定义 | `80CED310` | `80CF2E28` |
| 骨蚀 | `80CF15C1` | `80CED38C` |

上述是武器自身配置，不覆盖内容分组中特殊变种的配置。例如三一的内容行仍指向 `80CEC079`。导出器同时保存两种来源，未擅自选择其中一条作为最终 MC 状态。

9 条目录记录、8 把武器，现在解析到 **9 个独立图形程序**（此前 5 个）以及 **5 张独立源贴图**（此前 4 张）。所有贴图已从原包解出，并导入按 RGBA 内容寻址的共享库；各个程序引用同一份资源，不向每把枪复制贴图。新增图片来自类型化链 `80CF2D82 → 80CED3B3 → 80CED3B2`。

### 实际武器曲线已进入导出结果

新增 swizzle、saturate、四段常量样条的标量 VM 解码与 float32 求值。旧版原生 `003B9A97` 的样条是四路多项式、相邻阈值掩码和位 XOR 归并，不是浮点求和；已按实际指令移植。最新版操作码 `29/2A/45` 分别显式适配到旧版 `22/23/37`。

由具名成员取得 **80 条实际源曲线**，没有使用合成曲线充当武器数据。`808038F3` 下保留 9 条曲线的原始索引和偏移；尚未把各条曲线在最新版中的运行通道命名为确定事实。`crosshair_opacity_expression` 的输入语义也保持未确认，不能假设一定是 ADS 进度。

`check_hud_weapon_curves_native.py` 对实际曲线执行固定 SHA 的 SK2999 标量 VM，经过显式操作码适配，测试区间端点、真实阈值两侧和普通采样：**80 条曲线、3,936 次比较，最大误差 0**。9 个图形程序另有 **181 条表达式、1,810 次比较，最大误差 0**。这验证的是算术，不是最新版可执行文件、原始资源管理器或完整游戏状态机。

### 已接入工作台通用流程

`hud_program_links.py --extract-missing` 会自动逐层追取类型定义、具名引用、包装、图形程序、图像容器，并用 `extract_hud_textures.ps1` 导出其引用的贴图。失败引用保留在 `required_tags`，不会当作空状态。工作台源转换任务已使用此入口，界面区分“已读取普通／机瞄配置”和“奔跑、游戏内播放未接通”。

```powershell
python tools/weapon_pipeline/hud_program_links.py E:/A1/weapons/workbench/_shared/hud_weapon_links --source-only --extract-missing --powershell C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/powershell/pwsh.exe --shared-textures E:/A1/weapons/workbench/_shared
python tools/weapon_pipeline/check_hud_weapon_curves_native.py E:/A1/weapons/workbench/_shared/hud_weapon_links/hud_program_links.json --image E:/A1/fallen/blockbench_native_animation/research/old_executable_synthetic_image.bin --output E:/A1/weapons/workbench/_shared/hud_weapon_links/native_weapon_curve_validation.json
```

34 项 HUD／具名类型测试与 22 项工作台测试通过。资源报告已重新生成；未改变 Minecraft HUD 绘制、未重建 JAR。**剩余：奔跑的实际程序／显示条件、最新版完整覆盖调度，以及 MC 图元绘制与运行输入接线。** 对 sandbox/global/player/ui 包中 186 个 BScript 类型的限定搜索没有找到含 sprint 的具名声明；这不是“原资源不存在奔跑逻辑”的证据。

## 继续推进：内嵌条件程序与跨版本属性字典

已修正导出遗漏：布局 `+148` 是 16 字节的内嵌资源表，旧版 schema `80804688`、新版 `80803AAF`。kind 3 的相对指针指向表达式载荷（旧 `8080490D`／新 `80803D5B`），载荷 `+8` 是 12 字节指令表（旧 `8080490F`／新 `80803D5D`）。此前布局导出只保存节点、属性和连线，没有保存这些程序。

新增 `hud_cui_expressions.py` 解码并执行这类程序；`hud_cui_links.py` 和 `hud_cui_composition.py` 已纳入通用导出。它与图形程序的 float4 标量 VM 是不同的执行器：原始入口 `014F5710` 使用 32 个 double 栈槽，组件输入及输出为 float32，支持四则运算、比较、逻辑、取余与三元选择。除零返回 0；三元选择先求两侧再乘掩码相加，不能换成短路求值。取余调用 `0187E9D0`，PE 导入表明确指向 `api-ms-win-crt-math-l1-1-0.dll!fmod`。

旧版 input 索引在指令 `+2`，新版在 `+3`。验证器只适配这一字段，再执行固定 SHA 的旧版原始函数；dirty 通知回调为空操作，外部 CRT fmod 由 host `math.fmod` 代入。没有执行最新版可执行文件或游戏运行环境。实际源程序验证结果：

| 范围 | 不同程序 | 比较次数 | 不一致 |
|---|---:|---:|---:|
| 旧版 `80BC7152` 及导入布局 | 7 | 210 | 0 |
| 新版 `80A9F1BE` 及导入布局 | 145 | 4,350 | 0 |

测试包含零、一、负值、整数状态值、混合输入、随机输入和 NaN/Infinity。新版仍有两段不同的源程序被拒绝：`80A9E7DD` index 0 出现未知 kind-3 函数编码 `03 00 10 03`；`80A9EFD8` index 5 只有一个输入后接二元相等指令，按现有格式会栈不足。前者在组合布局内复用四次，因此报告保留实例时有五条未支持记录。不能将它们称为已经验证的坏源资源；可能仍有新版执行规则未覆盖。

布局 `+118` 的 uint16 表已解码为节点引用值，并随布局实例正确重定位。它和 `+148` 恰好有相同条目数，但**不是内嵌表达式到节点的一一绑定表**，禁止按序号强行配对。后续已从组件 `20B` 属性找到直接引用，详见下节。缺失输入抛错，不自动补零。

`hud_property_registry.py` 读取旧版 `80BC6F53`（`808047C1`）和新版 `80A9E684`（`80803C07`）的分组稳定键。旧版原始查找 `00E7EBF0` 从 128 起按各组原有顺序分配数值 ID；只在组内排序，不能跨组合并排序。键 `73DB43C0` 的旧 ID 为 `0085`，新版位于第一组第 11 项。**新版数值 ID 的起始基数尚未验证，导出值保持 null，不能把 `010B` 当作已确认编号。** `00D9B1B0` 使用该键写显示设置，但这仍不足以给它命名为奔跑开关。

共享输出已经更新：

- `E:/A1/weapons/workbench/_shared/hud_weapon_links/cui_composed.json`：新版 100 个布局实例、1,944 节点、条件程序及属性字典。
- 同目录 `old_ui/composed_reticle.json`：旧版 3 个实例、102 节点。
- `native_component_expression_validation_latest.json`、`native_component_expression_validation_sk2999.json`：源 SHA、对照样本、跳过程序及外部调用边界。
- `hud_property_registry_comparison.json`：旧新字典按稳定键对照。

```powershell
python tools/weapon_pipeline/hud_cui_composition.py E:/A1/weapons/workbench/_shared/source_hud_client/ui_graph 80A9F1BE --output E:/A1/weapons/workbench/_shared/hud_weapon_links/cui_composed.json
python tools/weapon_pipeline/check_hud_cui_expressions_native.py E:/A1/weapons/workbench/_shared/source_hud_client/ui_graph 80A9F1BE --image E:/A1/fallen/blockbench_native_animation/research/old_executable_synthetic_image.bin --output E:/A1/weapons/workbench/_shared/hud_weapon_links/native_component_expression_validation_latest.json
```

最初 39 项 HUD 单元测试通过。随后继续补齐了内嵌表达式的组件绑定和局部连线求值，见下节；尚未进入工作台一键任务的状态绑定，未修改 MC 绘制、未重建 JAR。

### 后续完成：从原始资源赋值连接到准星条件节点

原始 `c_expression_component` 类型为 `00000000EC981439`。静态初始化 `00083E80` 注册位于 `0200F990` 的 12 项属性描述。关键访问器：

- `201` 标识符属性：setter `014F4A90` 调用空函数 `00B94700`，不是程序资源绑定入口。
- `202` 输出：getter `014F1B40 → 014F3D30` 读取组件 `+C8`。
- `203..20A` 输入：setter 对应组件 `+A8..+C4`，输入改变会通知重新求值。
- `20B` 资源：setter `014F49F0 → 014F4AE0` 将类型化资源描述复制到组件 `+98..+A7`；`014F5710` 从这里取得资源并执行。

布局属性赋值的 value 相对指针直接指向 `+148` 表中的资源记录。这条连接不需要解出 `201` 标识符的名字，也不依赖资源数组与节点数组顺序相同。

导出器新增 `inline_resource` 属性值和 `expression_bindings`：旧版 **7 处赋值、7 个已绑定组件**；新版 **200 处赋值、197 个已绑定组件**，布局中共有 199 个表达式组件。节点 504、602 未找到这种直接资源赋值；节点 305 有来自不同布局层级的 3 处赋值，1157 有 2 处。所有 kind-3 资源都找到了源赋值，但这不等于所有表达式组件都已绑定，也不能宣称它们无条件同时执行。报告为每处保留源文件、实例、赋值偏移、条件组、输入连线和输出目标。源绑定确认与最新版 native 执行验证仍是独立字段。

原生比较现在先调用真实 `014F49F0` 安装资源描述，再调用 `014F5710` 求值；上述 210／4,350 次对照重新通过。`hud_cui_runtime.ExpressionGraph` 可沿这些连接执行纯表达式子图，尚不是完整 UI 状态调度器。重复来源、循环、未支持事件标志、上下文绑定和缺失外部端点均拒绝执行。

实际准星分支重放：旧版表达式节点 83 输出到 line-art 节点 80 的 `201` 属性；新版表达式节点 1776 输出到 line-art 节点 1773 的同类属性。两者源表达式均为 `(a != 1) && !b`，输入端口按各自源连线读取，**没有把 a 或 b 命名为 sprint**。每版测试 6 组输入，共 12 组，均通过连接图得到预期结果。

```powershell
python tools/weapon_pipeline/hud_cui_runtime.py E:/A1/weapons/workbench/_shared/hud_weapon_links/cui_composed.json E:/A1/weapons/workbench/_shared/hud_weapon_links/reticle_condition_request.json --output E:/A1/weapons/workbench/_shared/hud_weapon_links/reticle_condition_result.json
```

完整重放请求与结果另存为同目录 `reticle_condition_replay.json`。当时 44 项 HUD 单元测试通过。当前剩余是奔跑等外部端点的游戏输入来源、条件组及覆盖调度、未直接赋值的两个组件用途、MC 图元绘制与输入接线。已找到直接资源赋值的组件，其引用链已解通；这不等于全部组件及运行调度完成。未重建 JAR，未声称原版腰射／奔跑准星已在 MC 生效。

## 检修：条件组、缓存和输出端覆盖

复现并修复了三个会产生错误结果的问题：

1. 单个条件组赋值曾直接生效，即使从未确定该组是否启用。求值现在要求 `active_groups` 按布局实例显式提供组偏移；空列表代表全部关闭，缺少实例代表选择未知并报错。解析器仍不决定原版哪些条件组生效。
2. 求值器曾信任报告内缓存的 `expression_bindings`。源赋值增加冲突后，旧缓存仍可让计算通过。现在从原始赋值重建绑定，并复制图数据形成独立求值快照；重复节点 ID、重复实例资源索引和明确混用版本会被拒绝。
3. 表达式输出端如果另有连线或赋值，曾被直接忽略。现在拒绝这类未支持的输出覆盖，不擅自选用其中一个值。

输入常量同样遵守显式条件组选择。CLI 请求新增 `active_groups`，格式是 `{ "布局实例": [组偏移] }`；不能把所有组自动全部启用。现有准星重放请求已经更新，所选组标记为测试调用者明确指定，`property_group_selection_verified=false`，不再把重放通过作为原版条件组调度已完成的证据。

统计新增 `expression_binding_summary`，分别报告赋值条数、组件总数、已绑定组件数、未绑定节点及多重赋值节点，纠正之前对 199 与 200 的混用。

检修后通过 **49 项 HUD 测试 + 5 项具名字段测试**；4,560 次原始函数对照与 12 组显式条件组下的准星连线重放也重新通过。结果见共享目录 `cui_review_2026-10-01.json`。本次未改动 Minecraft 渲染或重建 JAR。

## 后续完成：原始上下文键驱动的属性组选择

布局属性组的前 32 字节不是未知填充：它们是四个 uint64 选择键。`hud_cui_groups.py` 已读取并保留这些键，旧版组合布局含 7 个组，新版含 125 个组。原始比较器 `016B9F80` 对四个字段按 unsigned uint64 字典序比较；源数组必须排序且键唯一。

SK2999 初始化函数 `014EBDF0` 读取三个上下文键，建立跳过重复默认项的掩码。`014EC3D0` 按 mask 0..7 枚举；`014EC470` 按 7..0 枚举。每一位控制取对应上下文值还是原始默认值：

| 字段 | 原始默认键 |
|---|---|
| 0 | `701CFA3E7F9B89AF` |
| 1 | `ECBABAE340FB9D24` |
| 2 | `00000000AD52C0B9` |
| 3 | `00000000B93A719D`（枚举器固定写入） |

其中三个上下文维度的运行含义仍未命名，不假设它们代表 sprint、ADS 或武器类型。输入某维已经等于默认键时，原始迭代器跳过重复组合。顺序由 mask 决定，不能改成按匹配字段数量或键值大小排序。

原始加载函数 `013B4BC0` 对每个递增候选键在源 `+48` 属性组数组中二分查找，命中后调用 `013B5540` 应用该组赋值，再继续下一个候选。因此在**同一布局实例**内，可以依次应用通用组与具体组，后应用的组覆盖同一属性。求值器已支持这种覆盖；同组重复赋值仍报错。

`check_hud_cui_groups_native.py` 对固定 SHA 的旧版可执行镜像执行初始化、双向迭代和完整组查找函数。只在 `013B5540` 捕获所选源组地址，不实例化 UI 组件，不伪装完成节点属性写入。

| 源布局范围 | 候选顺序对照 | 实际源组查找对照 | 不一致 |
|---|---:|---:|---:|
| SK2999 | 64 | 7 | 0 |
| 最新版格式适配 | 64 | 97 | 0 |

合计 232 次比较。这确认了旧版算法及其对这些新版键表的适配结果，`latest_native_scheduler_verified=false` 仍保留。父子布局调用顺序另有 `013C1540` 先递归导入、再应用当前布局的证据；其节点范围过滤及完整加载过程尚未复现，所以此次求值器没有擅自消解跨实例覆盖。

CLI 请求现在可二选一：

- `active_groups`：调用者明确指定组偏移，不推断覆盖优先级。
- `group_contexts`：布局实例到三个十六进制原始键的映射，自动按上述算法选组并应用同实例覆盖；不默认激活全部组。

更新后的组合报告包含 `property_groups`，旧报告缺少此字段时要求重新导出，不会把缺失数据当成空组。新增 `reticle_context_request.json`、`reticle_context_result.json` 和 `reticle_context_replay.json`。新旧实际准星分支共 12 组输入通过原始键自动选组后完成连线求值；上下文仍是明确的测试输入，不代表已从 Minecraft 或命运2游戏状态读取。

```powershell
python tools/weapon_pipeline/check_hud_cui_groups_native.py E:/A1/weapons/workbench/_shared/source_hud_client/ui_graph 80A9F1BE --image E:/A1/fallen/blockbench_native_animation/research/old_executable_synthetic_image.bin --output E:/A1/weapons/workbench/_shared/hud_weapon_links/native_group_selection_latest.json
python tools/weapon_pipeline/hud_cui_runtime.py E:/A1/weapons/workbench/_shared/hud_weapon_links/cui_composed.json E:/A1/weapons/workbench/_shared/hud_weapon_links/reticle_context_request.json --output E:/A1/weapons/workbench/_shared/hud_weapon_links/reticle_context_result.json
```

54 项 HUD 单元测试通过。**本轮交付为组选择算法、源键导出和实例内覆盖执行；奔跑输入来源、完整运行调度与 MC 绘制仍未完成。** 没有更新 JAR。

## 后续完成：跨布局覆盖与导入范围过滤

`hud_cui_hierarchy.py` 已接入递归加载顺序：按源 import 数组顺序加载子布局，再应用当前布局的属性组。父布局后写入的同一属性覆盖子布局值；不是按文件名、节点 ID 或武器模板挑选。组内重复赋值仍拒绝执行。

节点范围采用 `013C1540` 的原始判断：导入区间 `[start,end]` 满足 `end >= low && start < high` 时递归。`end` 等于请求下界时仍加载，不能直接套用两端半开区间相交规则。组合报告新增父实例、源 import 序号、节点数量和导入范围；旧报告缺少这些元数据时必须重新导出。

新增互斥选择方式 `load_context`，一次提供三个原始上下文键和 `[low,high]` 节点范围，自动完成整棵布局树的组选择与跨实例覆盖。运行请求见 `reticle_hierarchy_request.json`，CLI：

```powershell
python tools/weapon_pipeline/hud_cui_runtime.py E:/A1/weapons/workbench/_shared/hud_weapon_links/cui_composed.json E:/A1/weapons/workbench/_shared/hud_weapon_links/reticle_hierarchy_request.json --output E:/A1/weapons/workbench/_shared/hud_weapon_links/reticle_hierarchy_result.json
```

`check_hud_cui_hierarchy_native.py` 实际运行固定 SHA 的 SK2999 `013C1540`、组查找及键迭代器；源资源句柄重映射到测试内存。它对比递归顺序、节点范围和所选组，**跳过 UI 属性写入、连线安装和其他 UI 初始化**。旧版 10 组、新版布局格式适配 287 组边界测试全部一致；这不是最新版原生调度器验证，也不是完整 UI 加载执行验证。属性 owner 的静态范围和特殊节点规则依据 `013B5540` 实现，未实例化原版 UI vector。

两处真实多重绑定已通过新模式解开：

| 节点 | 源赋值数 | 最终资源 | 求值结果 |
|---|---:|---|---|
| 305 | 3 | `80A9EA5B` 内嵌资源 17 | `0` |
| 1157 | 2 | `80A9EFFC` 内嵌资源 1 | `a == 4 || (a == 5 && b < 1)` |

节点 1157 的外部输入沿源连线到节点 1238、路径 `805`、端口 `259`／`25C`；只记录数值关系，不将其命名为 sprint。`cui_hierarchy_override_replay.json` 保存上述节点的 6 组请求及实际所选绑定；`reticle_hierarchy_replay.json` 保存新旧准星分支 12 组层级加载重放，均通过。两版组合图已重新导出。

本次 59 项 HUD 单元测试通过。剩余包括外部游戏输入含义及接线、连线安装/覆盖时序、两个未直接绑定组件的用途、两段未支持的新版条件程序，以及 Minecraft 图元绘制。多条输入连线或常量与连线冲突仍明确报错。没有修改 Minecraft 运行资源或重建 JAR。

## 后续完成：输入连线替换与四类线路转换

`hud_cui_connections.py` 已复现 `013C1540 → 013B2F10 → 013B5CB0` 的静态连线安装。父布局对**本次递归的子布局连线集合**进行查找，目标节点及完整属性路径相同才替换来源。新追加的本层连线不加入这个查找集合；因此同层重复连线不能按“最后一条有效”处理。源节点 0 取上下文的外部源组件，不重定位成 import 的 base+0。端点范围及源记录中的第二个 uint16 节点号按原函数处理。

`check_hud_cui_connections_native.py` 运行原始递归、排序、二分查找、替换、连接记录构造和复制函数，使用具有原始节点身份的测试组件。属性写入、组件初始化和通知仍跳过。旧版 10 组、新版格式适配 287 组节点范围输入，最终连接来源与原始函数全部一致。

完整范围加载的实际结果：旧版 94 条源连线安装为 92 条，2 处替换，无重复目标；新版 1,671 条安装为 1,665 条，6 处替换，仍有 7 个重复目标。剩下的同层/独立分支冲突继续明确报错，没有用覆盖规则强行抹掉。两个版本均无静态范围排除端点。安装图保存在 `cui_installed_connections_sk2999.json` 和 `cui_installed_connections_latest.json`。

**纠正此前的字段解释：连接记录 `+30` 不是 `flags`。** 原始 `0135FD30` 和 `01375D8D..01375DA4` 把它作为可为空的相对指针，指向线路转换描述。此前“非零事件标志不支持”的报错实际挡住了这些转换。导出器已改为有来源偏移、schema、操作和常量的 `converter`，旧非零 `flags` 报告需要重新导出。

| 转换类型 | 旧版 / 新版 schema | 原始执行 |
|---|---|---|
| 布尔取反 | `808046E0` / `80803B18` | `01375ECE` |
| int32 比较 | `808046DC` / `80803B14` | `01368080` |
| float32 比较 | `808046DB` / `80803B13` | `01368100` |
| uint32 名称哈希比较 | `808046DA` / `80803B12` | `0136E640` |

比较操作按原枚举为 `==, !=, <, <=, >=, >`。`hud_cui_converters.py` 保留 int32 与 uint32 区别、float32 精度和 NaN 比较行为，拒绝错误输入类型或未知 schema。求值器沿已安装连线读取源值后执行转换，再交给目标属性/表达式。

旧版 13 处转换（8 种不同描述）、新版 154 处转换（36 种不同描述）全部被解码。原生运算对照分别 47、222 次，共 269 次一致；它验证转换数学和布尔取反，不代表已执行整个 UI 类型调度或 setter。实际主准星线路也新增 16 组端到端重放：旧节点 80/92、新节点 1773/1785，原描述将输入与整数 1 比较，不等时输出 true。这些线路此前因误读 `flags` 无法求值。请求和结果见 `reticle_connection_replay.json`。

### 外部输入的进一步来源

旧版主准星的 `79.[804].260`，在 THUD 属性表 `02027A80 + 96*64` 中对应键 `B867FEE93F410443`，getter `0160B970 → 01619B20` 读取 THUD `+6D70`。THUD 从 gameplay HUD 块拷入数据，偏移相差 `+A0`，故来源为 HUD `+6CD0`；这个字段由已有的 `00D9B5D5..00D9B66F` 权重选择/隐藏分支写入。`015FBD10` 对返回字节做有符号扩展，隐藏值 `FF` 应为 **-1**，不能当成 255。

因此，旧版条件中的这一路输入是 HUD 显示槽选择结果，不是一个已经确认的 sprint 布尔量。最新版 `1772.[805].28B` 在对应布局中连接到相同用途的主图形和条件比较；这里只保留结构对应，尚未验证最新版 getter，未把旧版内存偏移套给新版。

本次 74 项 HUD 单元测试通过，已有准星与覆盖重放保持通过。剩余仍包括游戏输入映射、动态组件/通知时序、常量与活动连线共存时的运行时写入、7 个重复连接目标及 Minecraft 绘制。**这轮交付的是通用连线安装与线路转换执行；没有更新 JAR，也不宣称原版奔跑准星已在游戏内生效。**


## 从原版奔跑状态正向追踪：动画事件与 HUD 证据分开

本次不使用图形形状或候选图形的反向引用作为搜索入口。固定旧版 SK2999 可执行镜像中，`010B1309` 读取 `00F7E470` 状态查询；满足条件时经 `00B3E6D0 → 00D5EE90 → 00E31980` 发送事件 `2B`。`00D5EE90` 选择对象 `+240` 的动画控制器，`00E31980` 调用 `00E30AC0` 将事件转换成动作 hash，再写入控制器 `+74` 的待播放动作。

直接读取原版 switch 表并与源 `80C3E6A2` 的动作名称对照：

| 事件 | 动作 hash | 源名称 |
| --- | --- | --- |
| 00 | 6FB760FF | idle |
| 2A | F0D5C336 | sprint_enter |
| 2B | B9EEE3BE | sprint_loop |
| 2C | B98E423C | sprint_exit |

该消费者在查询变为 false 后按自身计数再发送 `00`；不能描述成它直接发送 `2C`。这里证明的是状态查询到动画请求的原版路径，尚不是状态到准星资源的路径。`00D9EFF0` 同样读取此查询，但仅凭共享查询不足以确定它负责 HUD 程序切换。

接口查找仍需解析具体实现：`80809BF9` 出现在多种编译器类型记录中，不能单靠资源 `+8` 等于该值筛出奔跑接口实现。此前限定扫描的零匹配不证明原资源缺失。

证据和 51 项事件映射保存于 `build/hud-sprint-search/forward-state-events.json`，包含镜像 SHA256、源动作表 SHA256 和调用块反汇编。真正的奔跑图形资源保持 null；最新版对应关系、HUD 配置切换和游戏内绑定均未验证。本次没有修改 MC 准星配置或构建 JAR。


## 追踪范围更正及状态的实际影响

撤回“奔跑状态必经 HUD 配置切换”的前提。已知动画状态链与图形程序设置链之间没有建立连接；后续跟踪状态对绘制输入和行为的实际影响，不预设换图、改参数或显隐中的某一种机制。两份早期正向报告的 unresolved 项也已更正。

本次沿相同状态接口补查直接消费者，得到以下旧版静态证据：

- `00D9F059` 查询为真时跳至返回，不生成本函数后面的数据项。查询为 false 也不保证生成，还需通过其他条件。生成路径在每玩家块 `+810` 计数、`+820` 起始、步长 `190` 的列表中增加一项，写入三维位置 `entry+10`、类型字节 `entry+10B=18`、启用标记 `entry+122=1`。
- 生产者 `00D98AF0` 与界面读取路径 `015F6868 → 00D99270` 的正常分支使用同一全局数组 `0280FE30`、每玩家步长 `7910`。`015F68A8 → 015F89F0` 接收列表并检查启用字段、读取位置。这证明状态会抑制一类界面列表项，但该项类型的名字以及与中央奔跑准星的关系未确定。不能把“奔跑时省略的图形”当作“奔跑时显示的准星”。
- `00CB0C15` 和 `00F5C95D` 直接使用 `00BC34A0 → 00B35260` 的同一接口查询，绕过包装函数 `00F7E470`。返回值传入 `01826DB0` 第五参数；为真时该函数直接返回 float 0。`00CB0F40` 两次调用后以 1 减去返回值，输出 `[1,1,1,1]`。已追到数值缓存写入，尚未确定这些数值是否是准星绘制输入。

报告：`build/hud-sprint-search/forward-state-effects.json`。这里的读取检查并非所有内联和间接调用的穷尽分析。原版奔跑准星资源仍未识别，最新版与游戏内效果未验证，MC 配置和 JAR 未修改。
