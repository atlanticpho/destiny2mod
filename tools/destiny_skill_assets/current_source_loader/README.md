# 当前版技能源结构读取器

当前仅覆盖已锁定的245048 Snare Bomb两条3685→3653配置及四组9080表达式数据。它使用当前EXE内compiler声明补齐Tiger的managed schema；不使用旧版SK2999动作后端。

在MOD项目根目录运行（输出目录必须不存在）：

```powershell
& 'C:\Users\Administrator\AppData\Local\Programs\Python\Python312\python.exe' tools/destiny_skill_assets/current_source_loader/run_current_skill_source_loader.py --out build/snare-source-new-run
```

入口先锁定当前游戏EXE、stage3映像、原tag、源合同和10项schema的字段/继承/存储，再实际调用Tiger SchemaDeserializer、ResourcePointer、DynamicStruct与DynamicArray。输出原字节、数组地址、float32位、工具及backend程序集/方法IL指纹、执行日志、退出码和收据。所有来源位与原tag逐项对照。

依赖：项目已有bundledPython库、bundledPowerShell、D:/download/Charm_Latest/Tiger.dll及其已安装依赖。没有Rust或研究Git克隆要求。版本、字段或源字节变动会拒绝运行，需重新审计更新PINS。

此读取入口只解码源结构。下方独立工具已执行四段原表达式并核对本次使用的 opcode；真实游戏输入、输出单位、释放时点、动画求解、FP/TP绑定、MOD接入和实机验收仍未完成。该入口不会改源tag、用户模型或MOD代码。


## 当前原表达式与严格f32求值

同目录`probe_snare_expressions.py --out <新目录>`执行原443750解释器，并对四段已绑定Snare表达式逐位核对独立f32结果。只有本次用到的8个opcode被接受。`compile_program`、`evaluate`和`CurrentSourceOracle.run`可复用；必须显式提供input0，缺少输入直接拒绝，绝不默认零值。受控算术样本不代表真实游戏入参。

```powershell
& 'C:\Users\Administrator\AppData\Local\Programs\Python\Python312\python.exe' tools/destiny_skill_assets/current_source_loader/probe_snare_expressions.py --out build/snare-expression-new-run
```

该工具还锁定研究run3的typed读取收据/解码输出，用于追溯这四段真实source，需保留原build证据；它不会运行研究Git克隆或旧版解码器。原VM、安全cookie检查和源相对地址保持原字节，不替换原函数返回。已静态接到3653消费者的局部向量计算；向量的实际提供者、单位及游戏中的选择条件仍待接通，不能把显式算术输入当作释放时钟。

## 向量消费者常量与条件动作引用

`initialize_snare_vector_constants.py`实际执行39690、39880、397E0、39820四个原始常量写入函数（共12条指令），产出独立派生映像及逐条读写收据。源常量、函数指针表项和目标地址均锁定当前映像；只允许原代码向四组16B目标写入。两个比例为0.01745329238474369和57.295780181884766，另两组为-1和0.5。它供后续几何运算研究使用，不代表游戏已执行初始化或真实技能。

```powershell
& 'C:\Users\Administrator\AppData\Local\Programs\Python\Python312\python.exe' tools/destiny_skill_assets/current_source_loader/initialize_snare_vector_constants.py --out build/snare-vector-constants-new-run
& 'C:\Users\Administrator\AppData\Local\Programs\Python\Python312\python.exe' tools/destiny_skill_assets/current_source_loader/probe_snare_animation_references.py --out build/snare-animation-references-new-run
```

后一入口核对两条源配置键到动作资源的条件引用。原marker01所在帧只作为原始事件数据记录，未命名为释放。仍缺当次aggregate键发布与actor lookup请求、实际视角和事件含义，不能据此接入MOD或宣称完整动作绑定。

`probe_snare_angular_consumer.py --out <新目录>`锁定常量写入收据、原包装调用及当前 PE 的精确 `acosf/cosf/sinf` 导入，记录3653+78表达式前后到向量旋转消费者的原始数据流。成对比例支持+78表达式边界使用角度值的数学解释；它不赋予+48、源片段或技能阶段时间单位，也不命名骨骼轴向。该入口仅核对静态原字节，不执行数学导入或原生函数。

## 动作键发布与事件调度连接

`probe_snare_action_publisher.py --out <新目录>`核对嵌入方法引用、源accessor、kind28请求与lookup间的条件链。它不需要把原class word改成假设的模式。实际运行时选择尚未执行，默认键和修饰键分别记录。

`probe_snare_kind28_events.py --out <新目录>`把该kind28表接到起手/更新函数，核对marker1、0x18、5的阈值写入及source364D待调度回调。它实际执行原D78D70，在两份真实候选片段上查询这三个编号：marker1分别返回5、8，另两个编号均返回-1。完整kind28、回调和更新函数仅作静态原字节核对；不把marker1命名为伤害或释放，不把frame/30和未知接口速率当作已确认秒数。

`probe_snare_protected_entry.py --out <新目录>`执行原662F20保护入口，使用明确的source-derived引用输入及冻结12B Windows SystemTime。当前只验证原R8经入口保存到RBX，并在首次需要receiver+270时停止；真实receiver/actor没有补值，R8到后续RBP60及3653分支尚未接通。引用构造、缓存和真实技能调度未执行。首次把源+38相对指针误当16B引用的preflight失败、首次遇到receiver读取的运行均保留。

## 原动画键读取与一条命令复跑

`execute_snare_accessor_key_getter.py --out <新目录>`核对当前2BBF与36AC1全部31个槽位的owner/interface签名，在明确的离线postload和接口模型中执行原941540→660ED0→666F30。冷初始化返回空键811C9DC5；精确367D写入分支条件执行后返回FC3FDB00。它逐字段限制模型读取，未知字段立即拒绝。三个通用resolver是逐次记录的显式适配，原resolver、类型guard、postload、真实modifier准入及当次选片没有执行；不能把它称为无stub完整原生激活。

以下入口依次复跑typed源读取、该原getter、条件片段引用以及原marker查询，保存每一步命令、日志、退出码、收据和条件片段索引：

```powershell
& 'C:\Users\Administrator\AppData\Local\Programs\Python\Python312\python.exe' -B tools/destiny_skill_assets/current_source_loader/run_snare_source_evidence.py --out build/snare-source-evidence-new-run
```

需保留各子入口PINS指定的既有build证据。子工具或输入版本漂移会拒绝运行，输出目录不能重复使用。片段索引逐项列出职业、元素、技能、源哈希、包记录和原marker；视角、阶段、时长单位与骨架绑定未知时保留null。原有raw被复用并验指纹，不增加正式提取总量。此入口没有姿态解码、Blockbench转换、MOD接入或实机功能，所有完整技能验收标志均为false。


## 原定时记录构造与时间换算

已把两项冻结探针发布为永久工具，原 build 工具和收据保留。新工具只调整项目根目录定位，原函数、模型与检查不变；永久路径均已实际复跑。

```powershell
& 'C:\Users\Administrator\AppData\Local\Programs\Python\Python312\python.exe' -B tools/destiny_skill_assets/current_source_loader/execute_snare_timed_records.py --out build/snare-timed-records-new-run
& 'C:\Users\Administrator\AppData\Local\Programs\Python\Python312\python.exe' -B tools/destiny_skill_assets/current_source_loader/execute_snare_time_helpers.py --out build/snare-time-helpers-new-run
```

第一项执行原3685分支与96B850，构造两条源3653引用和32B定时记录，并执行有限输入下的原调度比较窗口。原时间位9565083D对应float32值0.0333000011742115，单位未知；两条顺序追加仅为夹具，不表示两个modifier实际同时启用。未写的record+4..7保留显式A5，不作为有效字段读取。原条件为旧值≤记录时间<新值；完整调度、actor查询与行为未运行。

第二项执行原10D22E0/10D2220配对换算和kind28原marker窗口。两函数共用673200；显式rate1夹具中marker帧5/8得到112200/179520。缺marker=-1时，原guard跳过helper和阈值写入，不能补为第0帧。helper负值clamp0是独立算术夹具。实际rate、物理秒、FPS及660C00浮点输入与kind28整数输入的共同producer仍未知。

更新旧边界：named Snare post-create路由现已接通原65EA80对receiver270的写入；严格栈探针已执行R8→RBX→RBP60，单owner source缓存模型继续取得源定义偏移14816。模型ID和actor参数均明确是离线输入，未知owner槽会拒绝；真实actor、原cache物化、完整行为和释放语义未恢复。相关冻结工具/正负例见current_work_index，不能把这些结果当作实际技能或FP/TP验收。


## 当前结构化包资源与Snare待调度对象

```powershell
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/powershell/pwsh.exe' -NoProfile -File tools/destiny_skill_assets/current_source_loader/read_current_structured_tags.ps1 -TagList <8位hash逐行文件> -SourceLock art/abilities/d2_skills_245048_20261010/source_lock_extended.json -OutDir <新目录>
& 'C:/Users/Administrator/AppData/Local/Programs/Python/Python312/python.exe' -B tools/destiny_skill_assets/current_source_loader/probe_snare_pending_pattern_source.py --out <新目录>
```

前者明确初始化当前Tiger策略与两个resourcer，只接受type8/subtype0、至少32B、QWORD长度前缀匹配的结构化源；纹理、音频及任意二进制不在此入口范围。不能覆盖既有输出，遇到全零/无效头部记录失败且不写bin。永久入口实际复提14组件并逐项SHA一致；真实全零80A801EA负例拒绝，exit1。

后者复查具名Snare fallback→pending→context条件链、当前hash64物理记录、目标SPattern与14组成资源。需保留PINS指定源和build/current-snare-dispatch-consumer-20261011内的原raw/提取收据。source381D+68仍是未加载FFFFFFFF，当前hash64索引包与payload包不同，报告分别列出。原loader修复、实际选择、spawn和释放/伤害含义均未恢复；本入口不导出动画或接入MOD。


## Snare当前原函数姿态与源工程（条件研究入口）

新增永久 `probe_snare_external_reference_table.py --out <新目录>` 复核25项实际外部引用及当前物理hash64记录。ordinal14/15分别对应381D+68/+80，ordinal21只归主文件；不物化运行时handle、不指定phase/damage/VFX。

下面均在项目根目录用Python3.12运行，输出必须新目录。build脚本、raw和依赖原收据须保留；它们是版本锁定的研究probe，尚未成为通用技能批量流水线。

```powershell
& 'C:/Users/Administrator/AppData/Local/Programs/Python/Python312/python.exe' -B build/current-snare-shared-prefix-20261011/probe_shared_prefix_consumer.py --sample-grid half-frames --out <新目录>
& 'C:/Users/Administrator/AppData/Local/Programs/Python/Python312/python.exe' -B build/current-snare-shared-prefix-20261011/probe_auxiliary_source_consumer.py --out <新目录>
& 'C:/Users/Administrator/AppData/Local/Programs/Python/Python312/python.exe' -B build/current-snare-shared-prefix-20261011/probe_auxiliary_record_inputs.py --out <新目录>
& 'C:/Users/Administrator/AppData/Local/Programs/Python/Python312/python.exe' -B tools/destiny_skill_assets/latest/export_basis_source_blockbench.py --basis-config build/current-snare-shared-prefix-20261011/editor_basis_config1/editor_basis.json --poses build/current-snare-shared-prefix-20261011/run2/80A8A80A.shared_prefix_primary_conditional.npz build/current-snare-shared-prefix-20261011/run2/80A8A8D8.shared_prefix_primary_conditional.npz --pose-key conditional_object_poses --out <新目录>
```

完整矩阵basis转换同时作用bind和animated object姿态，之后分解parent-local，拒绝反射basis。编辑单位1与source-frame×原float32 reciprocal只是显式authoring约定，不是物理单位、真实播放时钟或Minecraft/镜头重定向。独立source轴工程保留。每份模型2动画/72组/112姿态；原codec/实际Blockbench核8064组采样，但辅助未合成、实际rig/root/view未绑定。

`review_source_authoring.py --out <新目录>` 复核4份root/agent NPZ逐数组字节、实际BB两工程及无模型baseline；收录相同两条离线启动renderer错误，不宣称应用无错误。索引 `current_work_index.json` 的latest_active_missing_source_edges_20261011保存最新缺边。原生query/vector发布的所有unknown/padding模型与负例见该索引evidence，不用于猜测技能释放时点。


## 当前Snare条件源流水线原型

`run_snare_source_pipeline.py --out <全新目录>` 实际重新读取五个当前资源，执行原primary/auxiliary/named消费者和两项starts证明，导出可编辑工程并可选运行安装的Blockbench5.2.1核对。`--skip-blockbench`明确省略实际应用检查。每阶段保存命令、日志、退出码、SHA和逐clip来源；A79C的24B精确适配及原reader拒绝都保留。

本次输出：`art/abilities/d2_skills_245048_20261010/source_authoring/snare_conditional_primary_20261011/pipeline_index.json`，工程在该目录`editable_source/conditional_source_editor_basis.bbmodel`。这是两段条件primary源工程，未确认实际rig/view/phase/weights，aux和named未合成；没有MOD runtime输出或技能验收。当前入口依赖固定build研究文件、stage2/3映射镜像和已安装Python库，尚非可清理build后独立运行的发布包。

starts新证明已独立覆盖8个原source头/14个存在分支，raw2B宽度不再依赖冷0；postload/liveID仍未知。`probe_snare_secondary_pattern_source.py --out <全新目录>`检查第二引用的真实覆盖查询，不将初始FFFFFFFF或37834引用命名为已发生释放。


## 当前Thunderclap work6源原型

`probe_thunderclap_sequence_source.py --out <全新目录>`读取typed源树；当前版本明确区分RET imm16=0与返回值零，历史v1已保存。`execute_current_sequence_callback_initializers.py`实际运行原AF7D90五个callback注册，不构造actor/cache。`probe_thunderclap_control_source.py`读取真实范围/终止条件和31DE；`probe_thunderclap_action_clip.py`执行原single-choice lookup，定位80A8ABF6；`probe_thunderclap_primary_source.py`原codec/solver对照47源点，保持未确认的view/事件/时钟边界。

`run_thunderclap_source_pipeline.py --out <全新目录>`实际重提当前三份raw、执行上述action与primary源步骤并导出独立可编辑工程，默认检查安装的Blockbench5.2.1，`--skip-blockbench`明确跳过应用验证。已运行输出在`art/abilities/d2_skills_245048_20261010/source_authoring/thunderclap_work6_conditional_primary_20261011/`。这是1个条件primary源动画，不是FP/TP转换、MOD或完整技能样例；外层mode0/auxiliary/root/actor、原事件意义和实际clock仍缺。仍依赖固定build映像/研究证据和安装库，尚非清理build后独立发布包。


## 当前Thunderclap控制参数与第二动作候选

永久入口 `probe_thunderclap_remaining_source_streams.py --out <新目录>` 检查ABF6自身null auxiliary/motion与原named-vector47点；不排除其他active/procedural运动。

`scan_current_action_lookups.py --rawdir build/current-thunderclap-secondary-action-20261011/action_lookup_raw --extraction build/current-thunderclap-secondary-action-20261011/action_lookup_raw/extraction_20261011T042149755.json --out <新目录>` 对当前3435份2612库存的strict提取记录复核。3430成功/5失败和所有raw SHA均保留；19命中只是候选。

`probe_thunderclap_secondary_source.py --out <新目录>` 实际复核work26原分支、19个typed controller/pool、38次原source-only单选搜索和两个物理Hash64 clip记录。A5A1/A22A为两帧、76/97节点、无事件且两端原controls相同；actual secondary host/controller/rig/view未绑定。只输出未绑定controls NPZ，未导出或接入MOD动画。

参数/receiver的版本锁定研究probe在build/current-thunderclap-behavior-consumer-20261011/probe_query_producers.py、build/current-thunderclap-status-byte-source-20261011/probe_status_byte_source.py、build/current-thunderclap-input15-source-20261011/probe_input15_writer.py、build/current-thunderclap-kind21-source-20261011/probe_kind21_source.py，均用Python3.12 `-B <脚本> --out <新目录>`，拒绝覆盖。root独立复跑已保存。它们验证当前source/原函数，不给charge/seconds/release/view赋名，也不是可清理build后的发布包。所有工具仍依赖明确记录的当前映像、raw、旧冻结研究helper和安装库；完整样例未通过。

`build/current-thunderclap-behavior-consumer-20261011/probe_parameter47_publication.py`实际检查原named lookup/setter prefix；`build/current-thunderclap-input15-source-20261011/probe_work31_channel.py`静态复核实际source constant1→index12→input15同地址及本配置终止不归零guard；`build/current-thunderclap-secondary-host-source-20261011/probe_secondary_host_source.py`复核actual host表publisher/source类型链。三者参数均`--out <新目录>`。`probe_thunderclap_kind44_source.py --out <新目录>`检查work33/95B9212 action list与原consumer，保留439B的float[0,1]/43A4原bytes，具体handler/玩法意义未确认。原v1预检拒绝和v2成功均保存。


### 2026-10-11 原操作消费者的复跑入口

以下静态探针均锁定当前245048源/映像，必须 `--out <新目录>`，拒绝覆盖旧合同。使用 Python312 的 `-B`。它们不启动游戏、不构造实际 actor，不给未知标量和事件赋释放/伤害语义。

```powershell
python -B build/current-thunderclap-kind44-handler-20261011/probe_specific_handler.py --out build/current-thunderclap-kind44-handler-20261011/check_new
python -B build/current-thunderclap-kind44-handler-20261011/probe_base_ability_operation.py --out build/current-thunderclap-kind44-handler-20261011/check_base_new
python -B build/current-thunderclap-work32-kind0-20261011/probe_work32_kind0.py --out build/current-thunderclap-work32-kind0-20261011/check_new
python -B build/current-thunderclap-group16-source-20261011/probe_group16_control.py --out build/current-thunderclap-group16-source-20261011/check_new
python -B build/current-thunderclap-secondary-host-source-20261011/probe_player_datum_import_source.py --out build/current-thunderclap-secondary-host-source-20261011/check_default_new
python -B build/current-thunderclap-secondary-host-source-20261011/probe_601a_registry_input.py --out build/current-thunderclap-secondary-host-source-20261011/check_bank_new
```

具体439B handler、base index2/原接口方法签名、group16 条件顺序和实际 source-bank 输入机制已验证为静态源边。受保护消费者、副作用、真实输入/actor/FP/TP、原释放/命中事件和游戏验证仍缺；这些入口不提高完整技能计数。


当前245048编码标量：`ability_scalar_codec.py`提供`decode_bits(stored_u32,key_u32)`与`encode_bits(decoded_u32,key_u32)`，key必须显式提供，不把offlinebootstrap key当live值。`probe_current_ability_scalar_codec.py --out <新目录>`实际执行原getter72次。条件原writer复跑用`build/current-ability-scalar-write-20261011/probe_ability_scalar_write.py --out <新目录>`，仅执行AFBD64块到AFBDD8前，共16次，不是完整AFBAB0或玩法验证。

事件源复跑入口：`build/current-actor-event-interface-publisher-20261011/probe_controller_event_provider.py`和`build/current-thunderclap-event-target-source-20261011/probe_event_target_source.py`，均`--out <新目录>`。真实配置/签名和条件same-selectedcontroller可复查；actualwork6graph、7F2020事件意义、FP/TP与游戏仍缺。当前+30 accessor公式已纠正，不能把table偏移直接命名为nativeordinal3。全部工具继续依赖固定build研究输入；不要清理这些输入后宣称流水线可独立运行。
