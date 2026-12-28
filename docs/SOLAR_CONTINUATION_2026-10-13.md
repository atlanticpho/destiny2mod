# 2026-10-18 最新续修：A5B773输入、飞刀工厂、燃烧锻锤

本节优先于下面所有旧阶段结论。实际MC1.21.1 / NeoForge21.1.233 / Java21。用户要求烈焰战锤保持当前版待验收；本轮未重测它及已验收Solar12、Healing4。HOS冻结清单300项逐SHA未变，既有动作、通用比例U=1.0246914625167847及用户手改保留。下面的运行均是开发诊断，不能替用户视觉验收。

**本轮旋转与重击接入，run16开发验证通过。** 四条182/183/184/185原动作与持锤曲线是此前已完成的接线，不计作本轮新增。本轮新增的是旋转周身9个原粒子层、两套原Work29的自身C2F2FF事件，以及重击C3B4AC的自身C2F314、Work2真实源游标出生和C2F31F推进；原速度18源单位/秒、距离24源单位，实际414428AF moving=1000、stop=0。C30557→C3B48B的无条件W29末端也已实际接线，原发射期0.33秒、CPU尾5.05秒分别保留。MC地形、权威与伤害预算仍标明为宿主适配，未闭输入不因本轮接线自动恢复。

run10因重复stage注册在FML阶段失败，0次施放；run11因Work39 source_flags_bits静态校验误强求0在FML阶段失败，亦0次施放，二者均不能计作付费或画面PASS。C3B41E/W3原source+8=0x20不属于实际opacity消费者依赖：1F04B1→1646F80只读Work+80/C8两fade及+88/D0曲线，1F0509读取+40，1F0535相乘；本源fade0、三曲线1仍得opacity1。仅按该原Work精确核0x20，不泛化忽略未知flag。共享stage/texture只有实际载荷bytes完全一致才复用，冲突仍拒绝。run12真实付费在首次spin因9135 loader误写24字节而失败：原schema与四raw均32字节，已修为32并保末尾原字段；run13过早在首个同动作人物绘制前判腕部缺失而失败，改为等待实际同attack手臂，最终九层门不降。run14触发原普通element_count=0的耀斑，旧Placement误拒零数组，现保main/独立aux路径并允许真实零次normal循环。run15已跑完四动作与推进，但旧测试把.2666作者wait和17/60实际游标创建时刻的差误判；现锁实际17/60，并分清CPU粒子清单与GPU出生/更新/prepare。上述失败不倒写为PASS。run16同次真实7200付费四动作、spin9层、源独立区域、推进与末端/自然尾全部通过开发检查，visual_acceptance仍false。

感应9EA仍没有可接的真实writer，不猜值，也不为重复缺口继续施放；source14严格REQUIRED_INPUT_UNAVAILABLE与原full失败门保留。HOS冻结300项原SHA未变、未重测；已验收技能未重测。下方旧“当前包/最终包”、run3/4/5动作证据及“推进仍仅追查”的阶段行是各自历史快照，不覆盖本轮新增接线，也不是本轮run16通过或新正常JAR的证明；旧报告只作直接资源/reader查找入口。

| 同一次施放 | 动作、持物、投出 | 真实弹体、碰撞、持续/推进 | 结束与条件分支 | 本轮实际证据及边界 |
|---|---|---|---|---|
| 感应2946990961 / source14 | 保持当前动作、世界模型、贴附/警戒及自身触发链 | 自身C2E137、HEAD三层、D358 initializer保留；删除recipient与普通phase两处将MC阵营关系写成9EA的猜测 | 按实际CPU AST/所选TFX，只让C3106B/W4→A5B774和W3→C3A6F1明确报告REQUIRED_INPUT_UNAVAILABLE；不分配A5、不启用该贴体材质；原完整必选失败门不放宽 | source14 pin f1090bb4522d7d5e4a2faf657f918b4953846a2e81141a85378dc989884c3977；97份原视觉载荷逐byte不变。真实9EA提供者仍未知；旧source13依赖猜测9EA的橙色贴体可见证据失效，原D358数学/HEAD独立证据仍保留；当前橙爆不完整 |
| 轻质4016776974 / 感应飞刀4016776973 | 原FP A8A5A3、TP A80A、179/180、RELEASE与通用U保持；原基础C37834/C33BD4/C33BD1 stage0工厂保持 | 原post-create经owner动态2D9A→D81D50→8636，实传23；1649060／88070实际range.first+(23−first)消解为独立C3491B FP23，未借Guardian同号推断。flag2单骨root0合成逐SSE回放300组闭合，不额外乘自身grip inverse | 原FP最终composition仍未知。source2仅将原primary23当final试接，实机反证后撤回；source3严格final_live_FP_pose_composition_recovered=false、primary_curve_runtime_placement_admitted=false，正式摆放保旧显式MC掌心+自身握点逆；不可把已知工厂实参冒称最终FP完成 | source-fp23-light-run1／proximity-run1共4次真实付费流程到quiet20通过，FP有效帧8/12、TP14/29；Light真实3.32t PNG刀柄与手有间隙，原primary23相对源腕22亦偏离.268source，故其final-placement假设失效。source3 pin f216303c56d3edcd62897baac2bd70bee6b3827700164560b73cd4a5e862d5c6，只新增门元数据，source1原30与source2全部bytes保留；新source3未宣称视觉验证通过。继续追后续原FP写者，不补视觉偏移 |
| 燃烧锻锤2747500760 / Cast2、Held1、AttackActions1；AttackFx2、Windup2、Terminal2 | 沿用此前四条182/AAF9、183/AAEB、184/AAEE、185/AAE9及各自primary_weapon曲线；119/121仍仅为root施放，四动作不是本轮新增 | 本轮接入旋转周身9层、两套Work29 own C2F2FF；重击C3B4AC own C2F314＋Work2按实际源游标出生，C2F31F速度18/距离24、moving1000/stop0；C30557/C3B48B原W29末端已接，0.33秒停头后保5.05秒CPU尾 | 原两支creation参数/谓词与构造默认CCD路径保留；未闭live外部覆盖、地形/权威宿主与MC健康预算分别标明。heldF、W32/33等必需未知不强开 | run10重复stage、run11 Work39 flags静态门均为FML失败/0施放。run16同付费cast=8589934594/start=190039通过：182/184九层、四套动作早中晚同帧、185 ownC2F314、六distance与24自然STOP、moving1000/0、末端.33/5.05尾与source_tail_retired/quiet20；749持锤帧、0原玩家提前FP。整技能仍有必需输入缺口，未获视觉验收 |
| 烈焰战锤2747500761 | 用户待验收当前CastHeld5/Attack3，冻结 | 保持原载体、四子体与当前伤害/空间合同 | 不借本轮Maul开关重测或改源 | 300项冻结文件未变；协议36增加独立Maul Actor/Wave消息，HOS消息字段/codec不变；共享接线的装包检查不算重验HOS画面 |

**同次Maul run16阶段证据。** 收据 `build/solar-grenade-full-client/caster/burning-maul-development-diagnostic/maul-spin-wave-run16/timeline.jsonl`；构建日志 `build/solar-maul-attacks-20261018/paid-spin-wave-run16.log`。普通付费请求未经免费演示替代；开发旁观机位明确记录，不计原玩家FP。

| 阶段 | 当前真实接线与验证 | 保留边界 |
|---|---|---|
| 施放/动作 | 119付费root，沿用四攻击/各自同钟持锤；182..185各早中晚 | 四动作此前已有，不计本轮新增 |
| 旋转持续 | 原F0九层，真实该attack的RIGHT_HAND；两套9135及C2F2FF | 原圆柱与MC敌方AABB/LOS分别验证；本轮未知C18业务setter不填值 |
| 重击/创建 | C3B4AC原W1伤害C2F314；真实W2 cursor在17/60s创建C2F31F | CCD只来自已证默认memcpy，后续外来覆写未知 |
| 推进/碰撞 | 源18/U速度、24/U行程；4..24六distance、offset1/末0；MC地表/阻挡宿主 | 本轮付费为平地完整推进；原全地表转向尚未还原，不称原Havok已移植 |
| 终点 | C30557→C3B48B无条件W29真实火焰末层；原.33s发射与5.05s尾分别检查 | 49Works中其它必需DC44/19A4层未恢复，未借通用爆炸补齐 |
| 结束 | 原预算END、停头留尾、source_tail_retired、quiet20与原玩家FP恢复 | 整技能complete=false、用户视觉验收待定 |

已看run16同次付费的空中旋转中窗、推进、末端PNG：可见沿锤运动的弧形火迹、向前推进的火浪及远端火团；人物/方块同画面对照，未按图补尺寸或亮度。run16未改效果，仅纠正测试读取预期。当前正常JAR：`build/solar-continuation-isolated-20261018/libs/destiny2mod-1.0.0.jar`，1,792,213,017字节，SHA256 `eb9a7e02d8ea887173062d659171220f7e4ddcd07248afa9b05b2d80b901cc73`。正常构建run2与完整装包核验PASS；23个当前catalog、3058个唯一源descriptor、3708个生产class均匹配当前ZIP/编译输出/资源闭包。构建前后1657份生产Java一致、HOS冻结300项原SHA一致；测试与未引用新family文件排除，未安装外部启动器。收据 `build/solar-maul-attacks-20261018/normal-final-jar-run2-check.json`。旧held-display SHA断言已按实际source3消费链纠正，源JSON未改。run1装包本身曾通过，但末次比对发现并行枪械诊断字段更新；现保留并重编入run2，当前BodySockets的snapshot/动作/挂点/PoseStack计算与run16完全相同，仅IGun分支新增lastOwnedGripGun诊断字符串，不影响本轮技能实机证据。装包核验不替用户视觉验收。

**燃烧锻锤当前原资源与缺口。** Held1 catalog `e6033f83eb8ba90bc26f219db781a8135098da2d0980544096384e3bebeade3d`；Cast2 `686e94d4f954114cf98bfd6bd284e2f114c01fb36db9146a71fd70a73c73a199`。Cast2只增真实Work3合同，Cast1全部视觉payload/路线原bytes保持。44个原模型part完整提取，当前只准入已验证的LOD0/stage0、7；三选中part顶点骨0已核，不能据此称整个模型只有骨0。F材质/原5F关联与W32/33输入仍分项缺失；旋转周身、自身区域及重击推进/末端的本轮接线与run16开发通过、整技能仍未完成的状态以上表为准，不能沿用旧“仍仅追查”的结论。基本施放不因未选扩展分支未知被全局阻断，也不能据此称整技能完整。`prepare_burning_maul_cast_source.py stage --verify`现默认验证当前source2及不可变source1视觉；旧source1重建需显式`--legacy-source1`，避免回写旧pin。

**原工厂进一步收紧。** Maul root113A500→Guardian379A/C2FEA3 entry15→3189方法4/182EE10→7DA860(mode3)→DAB10，已证held的5F6317D5指向Guardian inventory.owner2C；尚缺DE110B选定C2F254 pattern实际apply目标与根875C同一entity的证明，故仍不能将root Work3四零喂给held96。飞刀901580的所谓op13通路已被实际resolver181E900/global2A822D0/descriptor3EC4C90/identity2376A80证为30C6，ABI也不匹配2BBF；共享6D22E0或slot15不能证明本刀factory调用。这条错误候选通路未接；后续实际typed kind28→C37834的独立基本工厂已装包/接线，仍不等于原C34923 FP locator闭合。

**新增窄核，不代表输入已恢复。** 感应 selected_writer_bef340/verify_selected_writer.py --check 由root复跑PASS（27条原指令）：2972方法3经BEE8E0/BEEDD0、1814540到BEF340，其95B2 query确能命中本C310A4；仍无本次2972实例definition+B0=9EA及目标选择证据，不能接其0/1。已看过的21个直接callsite不能否定虚调用或动态propertyset。Maul attack_context_followup/verify_current_held_context.py --check 由root复跑PASS：本家C2F2E9创建、379A内部握持槽选择、currentactor8BC到dimension3已闭；内部握持槽3不等于2E3C输入槽或B58连击3，未因此接攻击clip或root875C到held96。

**20E3引用误判已撤回，不能与38D8另一个字段混淆。** 四动作的20E3+D8/+F0共八条ref中，只有AAEB的F0确为flags1/h64=0；其余七条虽hash32=FFFFFFFF，但flags0且有效hash64，实际B337D0/B37800会继续解析并创建9AD8。实际D8两heavy为C2F312/C2F32B，F0两spin为C2F30B/C2F325、地面heavy为C2F336；不再将这些空hash32直接判为缺实体。另一条38D8 metadata+38 typed40B四项确为空的独立结论不受影响，不能混撤。D8逐step handle440与F0独立body668均读owner实体C0/D0及aim→B2E530→10EDBE0(type5)，是各自实际跟随消费者；不由CD25F0 ownership单独推位置。私有18条原指令probe `verify_action_actor_pose.py --check` SHA d9890a4abd5144dc3402d716e8b1a3e9e3b09a768eb502331c1513cca9d1a61c。相关Work16的C2F32F仍须按自身creationKind0核，不扩大这条跟随结论。

**原FP实时层与作者曲线分开。** 实际519D60/51AD70读C3E66B runtime+80层容器：12B层weight/flags及24B clip handle/+4 stored frame，并将该frame写request+D4后交1751000。原A5A3在作者时间3.32/4.84t采样raw38=0，不能据此认定实机对应时刻的live权重、不能排除其它被选层；source3两false门继续保留。`verify_first_grip_composition.py --check`当前cf3e54a228d26d182be3d8830f90bb381eed646930d4153bc47663cf32a47e71。感应主表与response表亦已分开；AF16/4078没有已证channel24写者，E3E74在当前被指位置是record字段读取，不能再称float4 writer，E0710才是明确external index/value写者。`verify_selected_main_payloads.py --check` SHA8dca9782150aaea360354f9e3327a77185d0d047b21db5fb896e3b8ac14bae3f；两项都没有据未知输入生成source4。

**锻锤实际单次接触已接。** 原20E3+100→runtime688，B337D0消费6E8一次；四触发时钟0/.6/0/.2秒分别接入真实182/183/184/185。原38E9两旋转长度3.5、九条原ray采样，MC只按真实owner eye/look与加载collider承接单最佳目标，方向/原main+B00/B20 frame与完整周身伤害不冒称恢复；两重击length0不造球，旧MC sphere+80tick静止Burn已移除。source hit合同3dc7863d5a4820e827a69a5e7cb2751ba3724bcb153180e2a0864cd9c3c49a93已装包接线；MC健康上限保profile，不用原10/10作MC HP，不填原38B6 float4。独立Maul事件通道不借其它技能。run4同一次真实付费四时钟、旋转真实敌方接触、重击invalid sentinel、四动作早中晚、END/quiet20通过；其中ground fallback事件曾标self7D0，但实际1845360输入尚未唯一排除另一38B6提供者，该条身份结论撤回，正式Event.ownerContextOffset=-1，测试预期同步改为未恢复，不能把run4算原上下文验证。完整接触873F／推进与source-qualified后续请求仍继续追。

**本轮推翻旧四请求否定结论。** 36F2原2278列表从1845CA7→1845CF8/B27360→1846014/C5810复制，kind60/63真实handler17C9420在17C991B读取request+30并于17C9946调用B31AD0实际播放；8EAC5CAB／7843564F／D8D0835E／73AC484E不是仅“前置条件”。仅使用实际context3=A0697274，四clip分别25/26/61/71原帧、16/17/40/47 MC ticks。`prepare_burning_maul_attack_source.py --check`、动作安装器与socket安装器同步生产绑定；新registry105动作／281绑定，旧行保持。`native_burning_maul_attacks.json` SHA0cbe6646fb652971d43317499cbf772e3b0f061d5fdc5d9f3cd55e342cd14e34。以下旧“上述四hash不发body request”结论失效；A7FF/A804的独立候选／live slot未知范围保留，未装它们，未将119/121改名为旋转／重击。

**参数邻值误判已拦截。** 原3832恢复确读384B参数row+4，A957F024因此写0；申请回调另读row+8且须实际localE21BAD7F选择才写1。基础DE110B入口只申请local811C9DC5且不append，不能由原行中一个1开启W20/21。实际7CC8FBDC初始写者为0，后续live消息仍未知；这些独立条件不全局阻挡已选基本动作。A50/AA0/AF0源句柄实际为C3B37F/C3B382/unbound，仅6629 contact=0且预测检查通过时替换base C3B374/C3B375/C3B377，不能按三个数组顺序全播。48条原指令proof SHA5a971f110d33171769c64e16dd86f0bae864020ddb0f831c80c8ec1973059555已核，未改这几条生产开关。

**Maul攻击动作当前分级。** `attack_entry/verify_attack_entry.py --check`由root复跑PASS。3696实际request1A写context byte0x13；24维原树在明确未覆写构造上下文`{0:811C9DC5,10:A4C2F6BD,3:A0697274}`下，FE2BC8AA/A080A249→bank1224/A8A7FF，A329CD86→bank1235/A8A804。dim3确由当前held C3B399 getter读取+C14，不能借相邻+90的19EC2C8B；不能将0x13直接当旧decoder context3。两个partial-body clip已提取/转换，26/31原帧、51/61采样，root复跑`prepare_default_action_candidates.py --check`通过；仍未装包、未接线。实际slot_number写入、B58 combo/live dim0/类别override、MC primary/secondary对原请求的映射未闭，不把119/121或combo2擅自命名成旋转/重击。

slot_number的写入者已继续收紧：root复跑`slot_setter_followup/verify_slot_setter.py --check`通过，原inventory2E3C实际在0..11循环中以当前索引调用typed2E60 setter，detach写-1；C2F2E9/C37D29精确query/实际entry14+rel18已核。本次Maul具体进入哪个动态槽记录仍未知，不能填MC5/6或静态0/1。自身36F2接口返回38D8条件元数据，其8EAC等四hash不等于发出body request。C2F251实际36C5/36C6的callback只query36BE/3870，不供3438 combo；初始B58=0也不能扩大成全部live连击值。以上不改当前攻击实现。

**感应本轮可重跑终点。** `E:/A2/tripmine_recipient_provider_20261018_run1/verify_9ea_current_boundary.py --check`已由root复跑PASS，74条原指令断言；合同`9ea_current_boundary_contract.json` SHA `ecf5eb65cef2a91da8c84a0d7edc5c35526d644402955a5adf4e91dce9231f6e`。不仅是文件空表：实际recipient创建消息经SpawnRequest+78的9599也只写channel3/7/4三个键，没有24；HEAD W7条件创建C3BA42，再到D93275的实际95CE及Work2也不供9EA。剩余最窄未知为实际`E0710(receiver=C310A4,index24,value)`调用，或`E3E74`枚举实际新增95CE、definition168精确9EA export经E1936/E194E绑定；没有直接已选外部调用可以据此接数值。Source13及97项视觉payload逐byte保持，A5严格未完成。Maul writer/held/外来A500 EDX的54条原指令综合检查`verify_maul_writer_held_boundary.py --check`也由root复跑PASS，未因MC同cast一致而补源关系。

**Maul Work30实际像素与44输入。** source2参数不改。`distortion_probe/verify_work30_inputs.py --check`由root复跑PASS：3434E0写normalized age/原strength，经342F00明确scope44复制、527990存表，TFX74按index读取；本源+50是1、两fade为0，不能只因float4长度解释44:0/1。paid `maul-distortion-pixels-run6`在正常全过程中仅加开发readback、无额外draw：同一640×360 RGBA8实际draw前后，11.48/14.52/16.82t分别有1123/1431/872个像素的净(R−B,G−A)改变，较早5.5t样本为0保留。非零RGBA但正负相消不算贡献。实际PS最后t4核为同帧真实半分辨率radial min/max深度，resinfo mip0取真实尺寸；当前人物轮廓净差及14.52t完整同帧PNG已看。1354实际held帧/0提前FP、21个允许Work4、两项requiredmissing、预算END/quiet20继续通过。readback改变该诊断run节奏，不能据此称正常帧节奏或用户画面验收；这里只证明本层真实target贡献，不单凭此宣称最终场景RGB独立差异。新增诊断helper默认关闭；正常资源/材质/尺寸未改。

**source14实际拒绝验证。** `tripmine-required-unavailable-run2`为两个真客户端、正常付费与真实Guardian伤害。独立收据位于`build/solar-grenade-full-client/caster/tripmine-required-input-guard/tripmine-required-unavailable-run2/guardian/journal.jsonl`：1573次实际Phase快照无9EA；W3/C3A6F1及W4/A5B774分别REQUIRED_INPUT_UNAVAILABLE，没有该body提交或A5分配；Guardian盾50→38、HP100、原D358目标ID数学保留，server自身事件/遮挡/边界/实体清理check PASS。233实际同帧HEAD绘制，0.6166667秒及首个bin PNG已看；HEAD火舌与普通MC受伤染色不能改称缺失A5已出现。自然source_tail_retired及quiet20通过独立guard，原完整技能门随后仍严格报`Guardian recipient actual source particles/body draw missing`并FAIL；不是全技能PASS或用户验收。

该诊断run1实际付费失败：此前Maul测试遗留未tag靶怪ID1抢先触发，真正Guardian未到样本位，没有recipient/HEAD证据。已只修Maul测试靶标记及共享诊断cleanup；原旧测试world保留，新run2单独world仅复制level/region/poi，不复制entities/playerdata，未改生产触发/伤害/范围。启动参数/模板world未入游戏的尝试不算施放证据。旧source13/贴体橙色画面的失效范围如上，原full测试门未改。

**失败范围保留。** maul run1在0施放预热时要求当前未提交的模型pass8；仅C3B392预热收窄到本次实际提交0/7，不称原其它pass不需要。run2实际正常请求后因漏接Work3中断，已按原start/tick/end回调补齐，未加入kind3忽略表。run3真实付费到18t，诊断Gson错误递归序列化整个client level导致崩溃，改为仅记录primitive Draw字段；不归咎源特效、不算完整PASS。run4完成流程，run5针对当时未核完的逐Work/socket覆盖加严并通过；没有重测已验收技能。

**原FP选择边界的新纠正。** 原7EE770在内容组not-found时有definition+558的真实fallback296记录，记录FP actor仍指C34923；因此135AF408/row26并非唯一创建来源。root已复跑fp_content_group_followup_20261018_run3/verify_fp_group_fallback.py --check通过，proof7417ebc6f4e1c70e60fda2fa459034a67ac2ea517ac8b385955b70ef851e7784。C2FEAA/3189 method3确读调用者同类型源4A0/4/8，但只给实际非空slot发送；method1能以真实请求+14覆写，1830F40还有优先provider。当前Light/Prox实际live slot/override及最终37D9分支仍未闭，其后原FP held locator也未闭。不能由离线空槽或共享C34923将contextflag改true，生产不据此改动作或握持。

**此前阶段正常包（未含本轮旋转/重击推进/末端接线，不是当前run12交付包）。** 当时source14及新默认持物工厂已入正常Jar，1,643,005,641字节，SHA256 a30eb4ceeedff762186cfeac2d1a0661d2ee128103f69712e9f4e66ca7e8d7d5；19个当前catalog、2958个唯一源descriptor、3628个生产class通过实际ZIP/当前编译输出/引用闭包严格检查。构建及检查期间1632个生产Java源、HOS冻结300项无变；测试类与资源排除，未安装外部启动器。严格收据build/solar-continuation-next-20261018/final-normal-jar-run3-check-provenance.json。正常run2曾被旧Ghost class拦下，run3保当前并行源改动重新装包，不回退其它工作。

生成输入清单另修：source14的原18项是冻结的历史provenance，仅按固定catalog路径/原SHA回读，不枚举新增家族，也不要求未来无关livePin等于旧SHA；不能把18项升级为运行依赖。重建150文件/97visual仍精确f109，生产源载荷不变。

**历史中间正常包（source13；已被上方最终包取代）。** 此包尚不含后续source14及新诊断helper，不能当当前源码完整包。 `build/solar-continuation-isolated-20261018/libs/destiny2mod-1.0.0.jar`，1,620,553,254字节，SHA256 `71f26fc7936a7ce4ec283d84fd9a2cd7a2a5ebbec4fc5da7a321a4b17737942b`。18个当前catalog、2928个唯一源descriptor、3613个生产class与实际ZIP和当前隔离编译输出一致，测试类/资源排除。严格收据`build/solar-continuation-next-20261018/maul-normal-jar-run1-check-retry2.json`。首次检查在旧相机guard字符串处失败，retry1在旧sourceModel单一方法定位失败；均跟随真实新接线校正：HOS原guard保留并叠独立Maul guard；旧入口传null filter到新增实际读取重载，再检查该真实方法的FP不发布world-depth/MRT约束，不删门、不改变生产参数。仅装包验证，不重演画面、未安装外部启动器、未录像。下面旧1,604,142,926字节包不再是当前包。

**本轮其余超能顺序。** 本项为燃烧锻锤。神枪手375052469/神射手375052468仍为cast加MC射线，刀锋弹幕375052471为cast加MC扇形，黎明2274196886为cast/原剑加MC载体，光焰之井2274196887为cast加MC场，烈日之歌2274196884为cast加MC状态；这些旧局部接入不能称完整，后续各自用同次施放阶段闭合。星相/碎片仍暂缓。

# 2026-10-18 前轮记录：感应接收者、原FP及时钟、烈焰战锤

此表为当前状态，下方同名旧结论仅作历史入口。实际 MC1.21.1 / NeoForge21.1.233 / Java21；保留用户手改与已接受动作，未重测已验收 Solar12、Healing4，星相/碎片暂缓。本轮所有运行均为开发诊断，不能替用户视觉验收。

| 同次施放 | 动作、握持与投出 | 真实碰撞、持续与结束 | 当前验证与未闭边界 |
|---|---|---|---|
| 感应2946990961/source13 | 保原动作、世界模型、贴附与警戒。接收者C31066 G6选中；C3109E自己的HEAD三层按本帧真实TP head/socket18接入。原97项视觉payload不改 | 自身C2E137；真实Guardian盾50→38、HP100保持。C31069外层root224及D358原initializer已闭；实际targetId为明确MC实体ID桥，再执行原u32 LCG/upper16/0x37800080，四lane广播 | tripmine-recipient-random-run1真实双客户端：337条实际Draw/208条正提交的D358逐bits一致，219个HEAD socket样本及C31072/75/7A实际raster；age0.60秒图可见橙色贴体与头上火舌。整体仍FAIL，A5B773必选GPU粒子未出生；9EA实际namespace/peer提供者及橙色世界爆点producer仍未知；3FF7实际C2FE8C/C3A6B3的+24是runtime component handle，旧definition+24推断失效；4099 kind6旁路不是3FF7直接输入writer，不强设0.7、不降级optional、不以CPU层可见冒充完整橙爆。明确MC五秒窗口停头保原尾，并非原总寿命 |
| 轻质4016776974、感应飞刀4016776973 | 独立default FP A561CF51→C34923→A8A5A3已接，各自819D named grip完整inverse进入明确MC掌心槽。原TP A80A、FP动作及模型尺寸保持 | own179/180 release的收包与到期hide分离；实际映射serverTick消费，pending TTL用continuous client ordinal；真实载体与各自事件不借用 | named-grip-clock-light-run10/同prox-run2共四次完整付费FP/TP通过，含真实+9tick再回退、原尾与quiet20。Prox FP5.62t早收不hide→6.98t到期hide；Light TP5.76t早收不hide→7.16t到期hide。Light该FP用例未自然触及early边，不伪造。实际PNG已看。另proximity-late-receipt-run1 ground完整付费通过：同一真实RELEASE包经连续client ordinal延迟交付，实际晚起0.11666667秒，Prox不再回拨simulationTime或start(0)，三层1秒Work剩0.8833333秒、.35秒flare剩.23333184秒，正常碰撞/退役/quiet20保持；同帧图已看，手臂显示正常，当前近距目标遮住了主要前方投出区域，不能据此宣布飞行观感验收。pending读取活clock.remaining而非缓存elapsed，短层重播假设在此路径失效，不修改。native FP held factory/locator仍未知，不把named grip闭合扩大成原工厂全闭合 |
| 星界之火1470370539、焚烧响指1470370538 | FP最终reader取同cast motion.elapsedTicks，保64/65原clip | warlock-clock-run5真实付费、实际+9及回退两例通过 | 各九个必需category7层实际raster及自然尾通过；另四个category15/17环境接口不算可见层。旧13 CPU=13可见层结论失效 |
| 烈焰战锤2747500761 CastHeld5/Attack3 | 原86/A8FE、独立181/A8AE攻击identity；C34226原模型与材质，最终真实MC握持仿射转为原VS实际读取的camera-relative bone0 palette。原生palette/FP factory未闭。真实C34258载体castIdentity在出生前同步，协议34 | 自身C2FAAF direct/C36DC8 region及LOS/边界；基本99=1、D18=0来自当前选择modifier，0179是首次目标经过时间而非DCF。真实RELEASE→CONTACT elapsed选择W7/W8，四个C310C8实体按原8492分布/速度生成，各自C304BF事件、MC独立上限4HP、10秒原expiry；MC碰撞停止响应，原反弹未闭。正常子REMOVED停头排原尾，自然超能END保已投出carrier/child；明确STOP/ownerinvalid整cast即时清理，不称该路径自然排尾 | full-run12 far、rigid-run1 far、owner-run2、cast-tail-run1 far、flight-layer-run1 long通过各自完整付费流程；long真实elapsed1.25秒选W8/F4B3，四子体都恰200tick退场。owner-run1实测动作26t提前恢复FP/END反恢复TP，已交接同cast相机lease修复；owner-run2实际851TP/0提前FP、END恢复FP。此前粉白巨面已追至两个透明材质的原动态位置路径；当前仅其zero-w分支作等价编译下放，源payload/材质/原varyings不改。production-owner-repeat-run2在关闭GPU查询/TF/replay后，同次两次真实付费攻击、八子体200t、自然END及quiet20通过，首击实际29.58t早窗和第二击PNG无此前巨面，186TP/0提前FP、END恢复FP。production-far-run1关闭诊断查询严格全层/四阶段/伤害边界/quiet20通过，29.12t早窗图无此前巨面；cancel-children-run1真实slot3早END前后均有自身子体raster与同帧图，四子体各200t及排尾/quiet20通过。不称用户视觉验收或全部native宿主已还原 |

当前pin：Trip13 `319c67b8cd4e43184a52ce766f9135f0945791ca58360df6433ba34fabb57e5b`；CastHeld5 `e7b1d7238726de01062b2f498864565d07c8d4f5b045a877651f297ab8c4655a`；Attack3 `64ee7f0198ec6d30eaa404bd8d5424a3f3f2060e2cdd5d31c706db422ebe6523`。旧source1/2/4/11/12保持不可变；误判只在新合同/绑定/导出/测试期望中纠正。HOS当前导出入口默认--verify真实重读6序列、modifier、0179读写、8492、2AA1 expiry，重建11元数据/核67引用，不重跑旧错误gate；旧source1研究须显式--legacy-source1。

**感应9EA本轮窄查终点。** 注册4020方法10/ED6690在ED69FA将新context挂到正选3FF7/C2FE8C的8E4尾链，同时写8E0 self与8E8累计组偏移；848F90确实可回溯完整24B context再查事件组。因此旧“仅本actor raw没有40AD即可排除外部输入”不成立。但ED75F0最终仅经E04B0/E0C20标记已有95CE绑定变化，未创建95CE关联；实际4063+B8 reader核C2FE8C四组与C31069单组均未选40AD。C31069的40AB只查definition+450的40BB表，不能混作+210事件组或95CE关联。47条原指令复现断言通过；仍缺实际已选40AD payload（有效resource与byte22）到本recipient的绑定，或另一真实DAB10/channel24 writer。8E4事件串接不等于namespace811获得9EA parent输入，原A5B773严格缺口保留，不改TTL/数量/尺寸，不补0或中间值。

**开发诊断与失败范围。** 时钟采用连续client tick ordinal与真实server publication下界；本轮HOS后续publication仅修正该实际cast，不给其它技能估未知网络延迟。GPU/PNG预热、readback和图像编码各自分开；强制逐层读回的run不代表正常帧节奏。held-layer-run1与composition-run1的整体FAIL保留：新增child旁观相机漏采80tick持续握持；仅诊断视角改为该实际待证帧回看玩家，再回到真实child中心，composition-run2完整通过。旧其他run失败不倒写。粒子Work停止后的attachment48可能失效，分层归属现取真实batch Entry的phase/work，不能据漏采称尾层不存在。C34226 CPU clip、shader资源或编译均不代替同帧像素。通用比例U与铝热新尺度见下节，MC重力从同一host合同读取，不冒充原全局米制。

**HOS透明模型诊断过程（保留失败范围）。** owner-front-run1实际393TP/0提前FP、结束恢复原THIRD_PERSON_FRONT；fragment-enemy-run1真实C304BF新目标直伤、子体出生/推进/实际碰撞静止/200tick退场四阶段完整付费通过，但早期图仍有巨面，不能称画面完成。async-samples/driver-snapshot/async-buffers各run在原始C34220 draw证实百万samples及实际粉白巨面，真实GPU的CB0/1/12与提交逐bits一致，VAO/顶点格式/单sample目标、原buffer payload逐byte一致；期间active pipeline各stage、实际绘制前fixed restart与FILL状态也已核。失败的同原VS对象复用实验已撤回，不能再说C3421A永远正常；该实验坏帧1A亦为1368184samples。link-only-run1实际1.483333/1.65秒仍异常，否定“只改链接即可修复”；ActualFeedback-run2同早期1.483333/1.616667秒开启原draw TF则无巨面，3942顶点/1314有向面同序匹配CPU，最大误差1.43e-6。TF主动捕获改变执行路径/节奏，仅属定位对照，未默认启用，也没有据此断言driver根因或修改源参数。triangle-transport-run3改为完全同序同向的1314面GL_TRIANGLES后，实际早帧仍2257535 samples且PNG有巨面，该实验已完整撤回。随后对已证明选中的bone0位置计算作独立下放，保留原调用与全部varyings；结果及当前生产状态见下段。

triangle-transport-run1在施放前因NeoForge early display初始化失败；run2在施放前遇并行武器资源NormalLod声明未齐，均无实际HOS draw，不混入画面证据。run3仅在隔离诊断输出冻结旧包的单个无关lens include（SHA e3e867d31fccd35f3e702a8630628cfc5eba8825e2d23c1c471cc55860542f7f），未改源资源，不代表全部当前资源可装包。当前并行源已补NormalLod声明及三个实际import程序JSON，后续恢复当前资源实跑；最终正常JAR仍须另验。

bone0-position-run1已用当前全部资源真实付费完成，未使用冻结include/TF/replay/link-only。只对C34220独立下放原骨0位置计算后，实际frame205/206（super1.483333/1.616667秒）samples为1731/358；同帧未改的C3421A仍1552701/17554，PNG也仍有巨面，因此该轮是技术流程PASS、整体画面FAIL。旧“C34220唯一异常材质”结论失效；两个透明材质虽各自PS独立，原VS wrapper/DXBC/完整ABI已分别核为相同。后续双材质对照与当前生产修正见下段，不改尺寸、材质、原varyings或源payload。

**HOS当前生产修正。** 双材质bone0-position-run2实际图已无上述全屏粉白面，但首攻击图35.12t偏晚，不能关闭早窗。现生产`NativeHammerOfSolBoneZeroPosition`（源码SHA57c57871d1acf22d18d5f0a02ff731476911bfbd66913de437138743e7ce08c5）仅对exact C3421A/C34220 Vertex wrapper/ABI，在完整原d2SourceVertex之后、原GL clip运输之前下放原骨0位置计算；runtime `v0.w==0.0`才覆盖o5，非0/NaN完整保原位置，所有原varyings、材质、索引、源payload保持。无FullHarness或实验开关依赖，不宣称native palette/driver根因已解。原指令解释与1904选中顶点逐bits核对及±0域验证通过。

production-owner-repeat-run2关闭TF、replay、link-only、AsyncSamples及分层读回，真实同次付费两primary通过；两独立动作与parent、八子体各200tick、自然预算END、原尾/quiet20均通过。实际186帧TP/0提前FP，END恢复原FP。首击PNG实际super29.580000t/frame222，第二击66.059999t/frame244，及两次攻击间62.88t重新握持图均已看，无此前巨面；不以开发观察代替用户视觉验收。repeat-run1在施放前被并行武器测试类RenegadesClientValidation的编译不一致挡住，0施放；run2仅隔离诊断compile排除此一个无关测试类，当前全部生产源码/资源未冻结或替换。production-far-run1亦已严格全层与四阶段通过，首击实际29.12t/frame203的图无此前巨面。production-cancel-children-run1在同cast真实4活体、CONTACT/REGION_COMPLETED与自身C3D666 raster后才发正常slot3；END前后源同帧图已看，实际serverTick173271.0/173277.96仍有自身child raster，四子体都恰200tick以source_expiry退场，原尾独立排空并quiet20通过。这条真实slot3路径为END保留已投出子体，不能混作STOP即时清理；明确STOP/ownerinvalid此处仍只有既有接线与代码审查，不把本例算作STOP实测。

**本轮最终正常JAR已构建并通过严格检查。** [正常包](E:/destiny2mod-template-1.21.10/build/solar-continuation-isolated-20261018/libs/destiny2mod-1.0.0.jar)，1,604,142,926字节，SHA256 `79126817a6d81be0e4f2d6005f17915ea94ce88e0e612a78a15f85c95eb54420`。16个当前catalog、2863项唯一源descriptor及3578个生产class与实际ZIP/本轮隔离编译输出一致，测试类/资源与未引用旧HOS元数据排除。实际收据为build/solar-scale-20261018/solar-continuation-production-jar-run2-check-retry3.json。首包混装、第二包旧历史参数读取、retry1/2旧compiled reader/两入口断言失败均保留；现旧基线仅从工程按原bytes/SHA读取，当前资源仍核实际ZIP，compiled门按真实$Phase/$Cast及动作TP/持续TP/FP读取者核，不删门或把旧参数加回包。旧6d2cc39b不代表本轮包。使用独立构建输出避免并行任务覆盖，当前全部生产资源无冻结替换。装包检查不重演画面，也不替用户验收；未安装外部启动器，未录像。

以下历史保持原文，过期“Light/Prox无独立FP”、“99/D18都未知所以基本四子分支全部不选”、“DCF是contact门”、“感应HEAD仅NPC/不选”及旧parentActor/零D358推论均已在上述范围失效。

# 2026-10-18 当前阶段：共同空间比例、火星与握持原材质

本节是本轮工程状态；下文 2026-10-17 及更早记录只作历史入口。实际版本仍为 Minecraft 1.21.1 / NeoForge 21.1.233 / Java 21。用户新增授权要求所有原作空间量采用共同人物比例，取代旧铝热12格及逐技能1/1.875/2源单位/格的适配；已接受动作、源payload、手改工程各自保留。没有重测已验收的烈日/治疗画面，也不以本轮开发诊断替用户验收。

**共同参照。** `NativeSkillMetric` 采用原默认 root→fp_camera `C304B0→C3ACBF/973771A3` 高度 `1.6600000858306885` 对齐MC站立眼高 `1.62`，得到 `U=1.0246914625167847` 源单位/格，所有有来源的长度统一 `MC=source/U`。原命名行offset2176、root父0/identity bind及实际读取者已校验；不是“原作米制”、完整Guardian站立mesh高度或实时camera/actor世界scale恢复的证明。未闭合的纯MC战斗/运输参数仍标MC，不把数值反推成原作。时间、角度、方向、四元数、数量、伤害不按长度缩放。

**当前空间变化。** 高耸/集结屏障去掉抵消统一比例的非等比localFit，保原放置origin和负底部顶点，MC露地最高点分别2.90294497/1.39485882；渲染、射线、最近点及凸体SAT共用实际indexed LOD0三角面，集结缺口不填包围盒。铝热源22.5行程/速度与较宽2.5火线按共同参照变为21.9578291格与2.4397588格；旧12格/1.333宽已失效，烟RGBA显示权重0.25仍是MC选择，四波及喷涌向下回缩时推出火浪的源时序保持。融合自己的C3CABF Work1球半径6、燃烧7.7、虫群查询6/自身近域1.4、飞锤终端5等已确认源长度一并转换；不能把未定位的源场体积直接拿某个共享球代替。

| 同次施放对象 | 动作/握持 | 投出与真实弹体 | 碰撞后持续/推进与结束 | 条件与当前证据边界 |
|---|---|---|---|---|
| 飞锤 852252789 | 原动作63/AB1D保留；新握持桥读取本帧真实最终attach矩阵，画C34258原0/7材质及显式MC握持C38BB9包覆 | 自身C38B8F/2AA1源48速度；原29C1三个倍率1的实际拷贝链已核；MC20Hz按源梯形位置积分 | 接触、可回收落地、拾取、终端独立事件/范围及源尾清理接线；run4 enemy/side/pickup开发通过 | 原全局gravity未闭；9.80665源单位/s²为明确MC宿主重力，源1.1倍率保留。握持run2 FP/TP各一次真实付费、同frame原opaque/trans+真实手臂+PNG通过；run1失败保留，不臆断5tick跳跃来自driver |
| 配重飞刀4016776975、刀刃戏法4016776972 | 原61/62动作与既有握持曲线/位置保留；同技能C33F25+C37818及C3DCEE原材质已接，metric-hunter-final-run1四种握持视角完整付费开发检查通过 | 原各自载体/终端/三子弹选择保持 | 不把握持材质回执计入飞行层；最终FP手深度与世界深度/法线隔离后复跑，实际FP/TP画面与完整事件/退场断言通过 | 自身世界模型用于MC握持显示，不冒称原held factory已解码。枪FP bit规则误删C3DCEE的0x4010两层火焰已修，原flags不改；实际Weighted FP8.82t为红白刀刃，Trick FP3.06t/TP3.48t可见橙白火层，不把Weighted透明pass数量称明显火焰 |
| 轻质/感应飞刀4016776974/4016776973 | 原A80A已接受动作保持；目前没有本家独立FP握持资源/绑定 | 各自原基础弹体与事件已接 | Light在metric-hunter-final-run1的第五例通过；Prox metric-prox-final-run3 ground完整付费、arm8、真实carrier/contact/region及source tail/quiet通过 | A80A曲线可追到选中骨，不能据此冒称原held装备绑定；不借配重/戏法FP补缺。Prox旧8tick采样窗漏掉合法当前动作，已只按同cast/合法18t/当前手缓存采样；run2旧3.8MC outside在新范围内，run3测试点实际最近距离6.229685>自身6/U=5.855421，保持100HP未受伤；未改生产半径 |
| 燃烧2581086849、融合1013086087 | 已接受动作与本体源payload保持 | 真投出/碰撞/反弹或附着、各自独立伤害事件保留 | 原C32085/C30525一次GPU burst、尾部与清理；火星MC宽度仍1，未采用4倍 | 原单挂点bound0已接；metric-incendiary-final-run1 ground/side与metric-fusion-spark-final-run1 entity完整付费通过。实际2560×1421同帧图已看：融合早期细橙白火星可辨，燃烧仍细，不称视频视觉已匹配。长帧与新生计时证据见下段，HDR像素增长不是验收 |
| 铝热3969294337 | 原手臂/喷涌衔接保留 | 真实抛物/地表碰撞 | metric-thermite-final-run1 near/steps/cancel全部完整付费通过；前两例四波各48投影，取消例1波12投影后清理，最大行程21.9578291格 | 含新C394D2 bound0；实际field40两张已看人物/方块/台阶与火线。烟RGBA0.25为MC选择；原12格验收不自动继承新尺寸 |
| 虫群3199702642 | 原source7动作/本体与散开/跟踪选择保持 | 源运动、查询、近域伤害长度按共同参照；各child真实接触独立事件 | metric-swarm-final-run2地面/近域/封闭遮挡/活体取消/活体死亡五例完整付费开发通过，含新C33974 bound0 | run1有限墙板可从侧面绕过，旧绝对无伤测试前提失效；仅测试改真实封闭空腔，不改生产LOS。未知live queryScale仍显式MC1，不能从共享C33973材质推同一出生 |
| 感应2946990961 | 原动作/世界模型、source10 warning选择保持 | 真贴附/警戒/自身凸体及14tick后的独立C2E137事件保持 | metric-tripmine-run3 barrier/walloverview两例完整付费开发通过；触发后2t红扇及14t末端实际PNG已看；橙爆/外飞火星producer仍未闭 | source10纠正C37222，C3C722为误读。C44B6E另读C417/3178，旧绑定清单不是读者全集；run2旧诊断目标提前触发失败保留，cleanup19后复跑。3F71实际lane1赋1流入damage request54/event49，并非VFX资源；3FF7接收者及Work75世界爆点未证，不伪造handle/层 |
| 高耸/集结屏障2495523340/2495523341 | 原动作/真实放置与源时序 | 原稳定mesh按共同比例 | metric-barricade-run1 tower_side/rally_side真实付费到清理通过，实际截图与人物/方块并置检查 | 新表面是明确MC碰撞接面，非声称恢复原物理mesh/placement宿主 |
| 烈焰2202441959、术士两近战、战锤打击 | 原已接选择/动作保持，源尺寸共同Metric | 原各自弹体/伤害身份保持 | metric-firebolt-final-run1 ground、metric-warlock-final-run2 celestial/snap及metric-strike-final-run1 normal均完整付费开发通过，含本次载体接触/自身事件/source tail与quiet | Warlock run1有付费前client/server+9tick偏移及回退，短层失去绘制，失败保留；run2只读双CLOCK同步后两项各13个原粒子实际start，未改Work/动作/调度。不称所有网络/时钟情形已恢复，不重开已验收烈日/治疗 |

**火星已证明的接线修正。** C32085/C30525（燃烧、融合）、C394D2/C394C3（铝热）和C33974/C3396B（虫群）分别核原CPU SHA、真实selector/span、Work route及kind11单pose来源，原77C010在当前geometry0、非bit9、非merge0x20002、非caller override的明确分支写真实birth pose中心、radius0；CPU+12C另是cull padding，不混为距离半径。旧通用MC radius3会压低实际prepare距离曲线，已在allocation与live collect两处窄接；别的CPU/多挂点/未知分支保原明确政策，不统一清零。合同 `native_solar_spark_source_bounds.json` 当前SHA13232962965aa049c80400569ff79a18e5ec28ec4146ffe6f9acb6aebe9549e7。

**长帧开发诊断。** C30525原A5AE03 drag含`1-saturate(3*dt)`，整个卡顿帧dt会把候选速度压零，贴面切线normalize出现尚活NaN记录。仅该精确认证链采用明确MC≤1/60分步，原kernel/总elapsed保留，同帧scene/depth近似注明，不伪称原生dt上限。旧integration-run3发现新生首更新误用整帧dt，已改真实allocation→当前sourceSim：metric-fusion-spark-final-run1首帧只积0.13333334秒，而非整帧0.36640626；400一次出生、后续new0、输入逐float等于上帧输出、寿命不变、GPU/prepare/HDR有限，完整付费事件/尾清理通过。已停止的短Work仅交付真实pendingBurst，不把延迟整帧伪造为active rate窗口；隔离真实CPU检查证明dt1.4仍400一次、普通active401行为不变。

metric-fusion-spark-stall-run1另为明确的人为长帧诊断：首完整画面后实际暂停1.4001081秒，下一真实帧dt1.8445313、111步，保全部elapsed（累计误差-4.10e-8秒）。400个已有记录和prepare/HDR均有限，上一输出到下一输入6400float完全相同，寿命不变，粒龄增量最大误差4.86微秒；真实伤害、自然尾与quiet20通过。该轮探针仅捕获两个old帧，不能倒称它证明首批出生在>1秒帧；首批证据仍分别来自final-run1与隔离检查。诊断暂停开关默认关闭。

**最终握持合成。** 实际attach矩阵捕获后才用自身原模型，未ready走既有静态fallback，同cast/release/currentframe/活owner约束保持。第一人称opaque握持曾错误refresh手深度到世界depthSample，并发布手部法线/表面到世界MRT，已修为仅写颜色0、保真实手depthRaster遮挡；世界模型仍发布其世界几何。metric-hunter-final-run1五例和metric-hammer-final-run1 enemy在修正后完整付费通过。飞锤实际同帧12.800006t截图清楚显示手持橙白轮廓与火焰包覆；没有延长已接受动作或改握持位置。

**定向开发检查的实际范围。** 共同比例外溢另核metric-extra-run1的盾掷、沉默飓风、烈日游走超能三条既有wrapper：三次真实付费、原层实际draw、carrier退役、owner cancel与quiet20通过；这只是长度/投影接线检查，不是宣布这些超能完整复刻。高耸/集结metric-barricade-run1两例、飞锤metric-hammer-run4 enemy/side/pickup及held-run2 FP/TP保留各自完整证据；最终FP深度修正后再用metric-hammer-final-run1核手持。各阶段、失败和截图年龄按对应timeline读取，不把所有历史用例合成一个“最终画面验收总数”。

**时钟与采样失效范围。** Warlock run1中同一client tick136861既发请求又收到server136852 accepted，后有client136864→136862回退；不能称网络晚到恰好9tick，更不能归咎driver或比例。run2付费前两次实际CLOCK的client-server差均0，accepted动作首龄0，三项最早pending在下一真实手姿帧交付，无pending被结束删除，两近战各13个原粒子start后完整通过。当前仍未恢复整个网络时钟宿主。Prox run1手样本0不支持缺FP资源：旧<=8tick门漏采；A80A只有rightArm.rotation而没有joint_rotation，测试保留真实null，不伪造joint，改按实际原曲线与当前同cast手缓存确认。run2正常arm8但旧outside测试点在新半径内，保留失败；run3改测试几何后完整通过，源伤害事件与半径未为测试放宽。

**状态区分。** 当前原资源均由各pin/实际选择读取，新增原材质握持属于MC呈现选择。感应橙爆资源链未知、Light/Prox独立FP绑定未接，不能用GPU计数、编译或离线零值宣布完成。旧source9“已证明无第二套爆发需求”的强结论撤回；当前只有三层已证。3F71实际已解析为伤害request标量修改，不能再当VFX资源缺口；3FF7/Work75/recipient可见资源链仍未闭。

**当前正常包已核对（2026-10-18）。** `build/libs/destiny2mod-1.0.0.jar`，1,332,578,124字节，SHA256=`6d2cc39ba831e91f9a9c481620dd1b95c41ddac3e0ed9ba3b10f90dbfcd37cda`。正常`jar -PplayerAnimatorCompat --no-daemon --no-configuration-cache`成功，未带gameTests；实际ZIP中14个当前catalog、2609项唯一原引用与传递依赖、3462个当前生产class逐字节核对通过，测试类/资源排除。七个固定手雷catalog保持，Tripmine10元数据变化与97个保留视觉payload分开核对；五个外部共享读者仅按运行时明确允许的冻结旧SHA/prefix、97个旧/当前视觉字节及13组共享参数一致性承接，45项完整参数载荷仍各按其实际版本认证，私有tripmine参数不冒称新旧相同。新增Metric、握持材质、FP不污染世界深度/MRT及精确Spark接线均核实际compiled consumer。装包检查器旧依赖硬相等与粒子tag/CPU tag混淆已同步纠正，失效范围限旧校验预期；没有据此放宽运行pin或修改原payload。结果为`build/solar-remaining-production-check.json`，成功日志`build/solar-scale-20261018/production-package-final-check-retry3.log`，原失败与retry1/2保留。未安装外部启动器，未录像。

下文旧JAR SHA、旧58例及source9强结论均为历史，不是当前包证明。真实付费用例、截图、来源与未闭边界如本节各行；编译、ZIP/hash与GPU计数分别仅支持自身证据层，新增画面没有代替用户视觉验收。

---

## 2026-10-17 当前推进：感应暂缓，接入剩余烈日手雷、近战与屏障

用户最新要求“感应的问题之后再说，完善剩余未接入的烈日手雷和近战、屏障”。因此**感应2946990961/source9暂停改动与检查**；下方此前感应主项已变成历史入口。烈日、铝热、融合、燃烧主画面、烈焰和治疗的用户验收，以及用户手改工程/已接受动作保留；没有重跑烈日或治疗的视觉检查。星相、碎片继续暂缓。本轮已完成下表MC接线、完整付费开发检查与正常装包；原宿主未知项逐项保留，**新增画面未代替用户视觉验收**。

| 当前技能/哈希 | 动作、投出与真实对象 | 接触、持续/推进、结束 | 当前证据与未闭合边界 |
|---|---|---|---|
| 烈焰2202441959 | 保留source3已验收主payload；source4补真实C2FD1F→C36002子弹四原粒子层 | C2FD01→C2FCFF独立终端；源尾排空 | source4 run18五例正常付费开发检查通过，含地面/遮挡/空中/取消/死亡；原目标工厂运行输入、MC3目标等适配边界仍在，不重判主视觉 |
| 投掷飞锤852252789 | 自身动作、原C34258刚体、C38BB9 Work5、真实手臂挂点；source2 | 接触时钟20tick标记、190tick terminal、200tick自身C38BCE；拾取/自然尾分开 | source2 run6六例付费开发suite通过：ground/enemy/pickup/late/cancel/side，自然尾独立排空。数字由原1s/9.5s/10s映射MC20Hz；健康值/能量仍MC接口。category21 C34295在run7定向side已留下真实post_particles/Raster/单target原始收据，近3格实际空中锤头/锤柄与拖尾前端相接；独立近景亮斑尚未具体归因，未称全部亮点同点或错位 |
| 星界之火1470370539 / 焚烧响指1470370538 | 各自已接受动作；真正选中20E3施放层D824B7/C329C9，source1 | 保留既有MC真实3/5载体与原C328A5接触层，施放源尾独立排空 | source1 run3八例付费开发suite通过：两技能各ground/air/cover/cancel；空中实际3/5载体全退役后再quiet20。004F9EC7实际875C baseline0，无原modifier时G4不选；原弹道/数值与所有伤害选择不能由施放层完成推成已恢复 |
| 战锤打击852252788 | 真正第一20E3 0B87F952→80A8A8F0，26tick；source2含14粒子、2screen、3个Work5实际MC手/身体覆盖 | MC实际dash/sweep，独立C3750D事件；自然tail退役 | source2 run4六例真实冲刺/付费suite通过：normal/cover/miss/cancel/death/direction；实际TP动作178、14粒子、2screen、3个身体Work5及自然尾/quiet20。native744缺席选第一action，第二action不擅开；C37D7F/B11F是选中related effect，业务宿主尚未复刻，不能冒称原query控制器 |
| 感应爆炸飞刀4016776973 | 真A561CF51→80A8A80A动作；C3464B/C3E523自身模型和3flight层，source4 | 自己C377FD凸体；MC arm8/200tick存留，真实触发后原.4f；独立C3526F及自身曲线/目标响应 | run2十例完整付费开发suite、run3-side目标投影、run6-close原刀体/真实实体移除/两视角贴Husk/quiet20通过。原14f终结reader未闭，source Work29完成用同cast真实region返回的MC桥；本轮未触发Prox预测hold，未将其记为阳性 |
| 轻质4016776974 / 权衡4016776975 / 戏法4016776972 | 轻质已闭合默认A561→A80A；权衡AB51/戏法AB11已接受动作不改 | 真实MC刀/独立命中组件保持，补4猎人刀client碰撞预测与权威校正、迟到阶段原elapsed；合法源尾独立排空 | source3 run7十例完整付费开发suite通过，run4-owner正常FP权衡刀体、run8-trick-close同帧3刀/接触实际+2/quiet20另证。自身伤害组件C377F4/C345F4/C34E15；原合法共享C37B88保留。flight19原875C基线0与条件事件已闭，cast同名父输入仍未知；原弹道/数值宿主不冒称全部恢复 |
| 高耸屏障2495523340 / 集结屏障2495523341 | 保留当前动作；真实付费构筑物绑定source4，原表面模型/粒子/光/screen | 实际原parent timer20s；G3停止→终止分支→原.4s末端模型与CPU尾；精准原稳定三角形查询 | source4 run9八例真实付费开发suite通过：两种natural/destroy/side及tower cancel/rally death；非取消均source_tail_retired+quiet20。已看真正TP动作、持续形体、实际child age0末端与空场；稳定面命中/边界/Rally上中缺口独立核对。mesh几何非原物理mesh；Rally原动作gate仍未知 |

**失败历史不能计通过。** Firebolt run18已完成五例；Barricade run1在真实placement/geometry后缺texture_dimensions:6，run2/4编译失败（0施放），run3在真实placement/geometry后拒绝未写派生位置2。已按原读取者修正：op60索引实际材质16byte Samplers表，不是最终PS t6；C330FC第6行@1800的hash64精确解析C3A6E0，真实header为64×64/depth1/mip7，cube array6不能误作depth。仅对已证明不被shader读取的未写位置允许transport padding，运行时仍逐shader检查，绝不补身份pose。新Bar清理按原G3/G5/W18/G6与实际排空，固定+2/+3清理旧假设撤回。后续PASS、实际画面年龄及正常装包见上表和下文，不改写失败原日志。

当前pin：Firebolt4 `ea758180ddad051d0be31d295d83a67add29cd802ad52a8345a94eefaad7f9a6`；Hammer2 `97301a0a37a43b0ebc360707fee42ca750d66db7ea19d0b8989f57d1d26bee8b`；Bar4 `b274816e8f4f2b0bcbe3d1db36d538b6daff2ed7e09004db1141d4864f8bd46c`；Warlock1 `873ac6e0891eac6e3bb5e562828b3fd87cfccac8df9165c5b9e6b30ac324778c`；Strike2 `48ff9e026d0021110843c588e88701b810a7e80b04a9e1b835ab88929d98f69c`；Prox4 `a4eae8d5023d43c689bf817a08b2c079098c673cc7c478fcfe22db6e4d7c1dff`；Hunter3 `6c27e92c0b5f7724c425ab2d4c9db0667010a127dff6c95559f675b370797ee6`。

**当前正常包已闭合。** `build/libs/destiny2mod-1.0.0.jar`，**1,332,289,572字节**，SHA256=`463f71dd968644dd3c4f71d14e757f81ada250ff5ae622195abff4457b625a26`。正常`jar -PplayerAnimatorCompat --no-daemon --no-configuration-cache`成功，未带gameTests；实际ZIP逐项核对14个当前catalog、**2598项唯一源引用及传递依赖**的长度/SHA/源码原字节、**3442个当前生产class**字节及核心接线，精确保留当前引用的旧payload而排除无引用快照。Firebolt4合法引用的67个source3载荷已补进传递闭包。七份既有/暂缓catalog及燃烧融合1倍宽度保持。结果：`build/solar-remaining-production-check.json`。未覆盖外部启动器，未录像；此检查不替代真实施放或视觉验收。

**58个选中真实付费开发用例已闭合。** 烈焰run18五例、屏障run9八例、飞锤run6六例及run7原post近景一例、术士两近战run3八例、战锤打击run4六例、Prox run2十例、Hunter3 run7十例；另Prox run3-side与run6-close各一例、Hunter run4-owner-postfix及run8-trick-close各一例。汇总`build/solar-remaining-paid-check.json`（SHA256=`2928433021995562e71fb355a2f11068f3dc96d207ab27a91f7aefd4ca5b1e42`），逐case核真实C2S/同cast服务器回执、实际退役原因、自然尾或合法中断、quiet至少20tick、同帧/实际年龄PNG与必要投影/原几何；不把watchdog、失败整套或旧穿地owner-probe计入通过。旧失败原图和日志保留。这里包含4项额外刀体/目标定向用例及飞锤post单例，不能把58误当不同技能数。所有新增结果`visual_acceptance=false`；已验收烈日/治疗未重测。

**选择条件再纠正。** Bar run5主/测试编译通过，但0施放：Prox声明的三组light未装阶段被初始化预热强求。它们实际上在KnifeTrick/Weighted item gate之下，当前Prox输入9E20CC5F/0C697E26均0，不能称缺失的基础可见层。source3只预热真实可选aux、补必选flight两flare四stage，未开启这些light。原scope3目标light与C3A70E第二screen材质已共享装包，后者也已有独立distortion消费者；“只画first所以缺second”的局部阅读结论撤回，未据此修改资源。Warp另四未装stage属于当前G4不选，不阻基础、不改Warp1/Strike1 pin。run6又在0施放时发现模型预热强求LowPolyGeom2/C34632；实际各MC绘制只选LOD0，已让预热选择一致，未添加未选素材、未删原buffer。

**目标响应时钟边界。** A5B712的源表达式为-1，不等于getter返回-1；B80960实际读runtime A0的u64并转秒，非正表达式经不同控制分支可写0，B11F start/消息写入时序仍未知。不得由表达式、离线0或五秒循环Work推出实体生命。当前scope3响应采用明确MC五秒窗口，4144提供该MC窗口真实剩余秒数；窗口到期停头、保CPU尾，不称原终止调用已恢复。原Work5自己选additional10[7]=0→C3A6F1，strength曲线1/空envelope已逐字节核；实际MC Living模型/玩家手臂捕获接线，Prox run3-side/run6-close实际图像已见目标贴体，未补记原B11F宿主完成。

**屏障run9结果补充。** run8首次自然流程已排空，但harness误强求FIRST_PERSON手缓存，未计PASS；实际101动作进入THIRD_PERSON。仅将检查改为当前真实视角的同帧手缓存，保留已接受动作，run9八例完整通过。原C32510 Work20经G15/G13等未知gate才可到达；旧离线绑定却无条件调用，两种屏障的whole接入已停止这层旧绑定，源资产保留。Tower birth100tick与Rally约半身形体均与MC敌人/一格石块并看，未据截图改体量；末端首帧使用实际child source age0，不能把请求age0延迟到14tick的旧图称出生图。

**新增实际失败与纠正。** Hammer run1测试编译缺import（0施放）；run2在首付费cast缺D91C50 segment t2 ABI；run3已过segment但缺本体filter85；run4修复时缺显式GL扩展import（0施放）；run5走完真实接触/terminal却留下C34299 W7，最后watchdog，均不计完整PASS。新D91C50/C34268按原geometry2/8row及实际VS t2逐lane接入；filter85实际descriptor经C3A2D0→C3A2CF再52字节读取，native4962B0证实保filter85/aniso8/mip bias-.5直达设备创建，未读8字节包头当零。W7 sourceClock INDEFINITE的client服务端占位未回完成，现只用同cast phase8真实结算回执完成此work，原flag/CPU/aux尾不变；明确MC完成桥，非移植原异步业务宿主。run6六例通过。Warp run1配置缓存准备失败（0施放）；run2地面2例过、air尚飞时source先退，完整suite失败；run3按每个实际ordinal/projectileId的release→removed延后整cast退役，原特效头尾时刻不改，八例通过。

**战锤与飞刀最新纠正。** Strike run1真实首施放拒绝缺失flags/delay，专属producer从30个原Work+08/+0C读取补全，source2只新catalog/timeline/来源合同，全部原视觉payload引用保留。14个Emitter的original56/runtime40实读字节均原本完整，不因同名字段修改。run2首实际渲染age14已错过短screen/body，未计通过；run3实际age4已看到短层，但预期目标未接触，完整检查失败，旧日志不足以归因，不假称修复。run4仅增时间/真实路径诊断，未调duration/born/范围，六例全部通过；首正常body/screen sourceAge.15秒/实际action3tick，三表面与两screen均到实际Raster。Hammer run7单例side补真实post与空中模型观察，未重复原six或已验收手雷。

Prox3首paid发现geometry1模型缺失：专属导出硬写particle_models空表；原文件SHA/长度没有错，失效范围为旧就绪结论未覆盖该几何绑定。Prox4两个mode1、Hunter2三个mode1由原particle+40→DB6929 D8A0B7→D8A0B6，实际复用Solar12已有32byte VB/原ushort IB/首part，不用通用quad；导出、清单、严格pin和新检查同步，旧空表检查现在确实失败。另七个真实mode2/4已逐项核对各自CPU描述符及五个原VS的t2分量并接入；同row数未合并布局，mode4保留原六角片，mode2不写angular69/70。C33F41/C3DCC7 stage2的incoming XY仅供未被后续消费者读取的scratch拷贝，MC限定初始化这两lane，之后由真实出生四元数写descriptor37；原分配器初值仍未知，不能称原phase已还原。几何已随Prox4 run2与Hunter3 run7实际付费验证，仍不以资源闭包替代完整检查。Prox原Work29等待问题另以同cast真实region正常返回后的phase9 MC完成桥处理，含0目标，不称原异步宿主已移植；含barrier/empty的10例已通过。

Hunter三main实际是无结束predicate的repeat组，单Work的1/5秒不能推出整条phase早结束。接触会先停止flight头，物理移除phase4可能稍后到达；现在按真实ordinal/projectileId的release→phase4及其serverTick保持整cast关联直到全部载体退役。没有新增固定4tick等待，没有更改原循环/头尾时刻；未投出的取消不等虚构载体。

**Prox4实机纠正。** run2十例完整付费开发suite通过，但输入捕获world bounds正确仍未保证最终画面：实际侧视火焰漂到Caster后方。C3A6F1原VS先减cb12[7]，仅乘VP前三列，最终加cb12[14]；普通View第14行来自sourceView平移，并非这个consumer要求的clip offset。现在只对该实际材质使用已证实的rigidModelVertexRows，真实Living与Player目标都适用；未改其他已验收玩家/手路径。run3-side同次付费定向检查通过，实际换相机前后pose frame185/186、region age1/4，目标36不变；真实绑定7/15/4行的CPU位置等式相对误差<8.5e-7、NDC误差<3.5e-7，明确不是GPU transform feedback。已逐张看实际PNG，火焰在两只Husk表面，换相机后仍贴体，旧斜带消失，quiet20无残留。旧run2两个标before/after的PNG实际均已换后，不能当换前证据，原文件保留。

run3-side真实弹体轨迹仅2tick，可用空中渲染帧1张；相机因实际TP动作另退约4格，不能把计划3.5格称真实近景，也不能用C33F24提交/源位点代替本体像素可辨认。最终run6-close仅稳住真实诊断observer视角并去HUD，原C3E523 scale=.217207、飞速和寿命保持；release实际age0已清楚看到玩家前方原黑色金属刀体，MC人物/地砖作比例参照。真实材质绑定/原5886索引1288唯一顶点、世界/屏幕投影及同帧图分别核对，clip相对误差<2.6e-7。实际实体44用phase1.projectileId追到absent，原run5读server私有未同步castIdentity造成0样本的旧诊断结论撤回；run6本例没有hold激活，未冒称Prox该分支实测。两目标surface实际region age2/4随相机对齐，quiet实际region150无技能残留；蓝色掉落/腐肉是既有世界实体，保留不清理。

**Hunter输入与时序纠正。** run1继承前轮死亡Player，单setHealth不能撤销removed，0accepted不计施放；测试改走真实vanilla复活再准备。run2首真实Light已投出/接触并自然排尾，但无条件强求C37818失败。实际Light Work5受19C4F9C0门控，Weighted Work5无此门，不能为通过检查强开。flight19由各自graph C33F4A→C37821、C3DCFE→C34E2A的原875C selector1提供；原constructor1649C30实际config+40的4B0四零复制runtime+20，getter16CADA0读取，reset2C6D70读C31034参数row1 baseline0，event2C60E0才读eventvalue1。仅node4/local46CFDE16/key47902CD1选择该覆盖，实际basic locals未选它；MC不投递该条件事件，不给未知local起扩展名称，也不称源永远0。source3只新catalog/inputs两元数据，三个真实flight19原基线getter接入，所有视觉引用保留；scope0 C3E4FC同名19仍为单独未知parent输入。旧run2/早期run3 journal把flight也叫parent的字段失效，源码测试已同步名称，不改旧文件。

四刀原MC客户端tick此前直接pos+=delta、跳过server实际Block.COLLIDER/生活体.18/精确屏障最近命中。run3-owner-probe虽技术PASS，实际模型Y79.67落到地面80以下，故不作视觉完成证据。现仅四猎人烈日刀client复用相同碰撞读者与实际client队伍关系，预测触面只本地hold、重置oldpos，权威position更新解除hold并校正；不发伤害/接触/RESTING事件，不改server物理、投速/大小/寿命。server PvP开关无client生产者的预测差异仍由权威位置纠正，未称client已恢复完整PvP政策。run7 Weighted/Trick已有真实hold=true，raw/interpolated/source均Y80.025；run4-owner正常FP刀体高于地面且可辨，那个单例hold=false不单独证明hold激活。迟到release过去硬倒simulationTime到born再start0，现沿原owner/WorkClock支持的actualelapsed入口，以真实current-born启动，保born/源时长，不补造历史轨迹。pending Work4实际读取current remaining，未添加虚假elapsed修复。

**Trick合法长尾与最终检查。** run5全套在前6例PASS后Trick遇旧transport STOP；run6单例保失败截止取到实证：7phase全stopped、aux全released、Work2refs0、3carrier已removed，仅W1/W8的C33B74/C33B67两entry，head=false/initialPending=false，remaining78=6765660，restart80分别cast+207/+210.331tick。原77C837读CPU+128→effect78，77CA80写stopNow+78→effect80，77BB80当前未选0x1000立即释放；7701A1也以该原10.05s推进粒龄，非仅由raw float命名。故仅Trick已释放的真实castEnded将**MC传输期限**保至end+201原tail ticks+20明确MC运输宽限；视觉时长不改，未释放取消/死亡/其他刀不延后。source3 run7十例全通过，Trick自然退役实际age208/208/206、quiet20完成，未靠serverSTOP/watchdog。run8-trick-close实际动作age0、releaseage0同帧3ordinal实体44/45/46、接触实际+2、自然tail+quiet229；已看画面中手前3条很近/部分重叠的窄橙白刀光，保原间距/尺寸，不以HUD遮挡图称清晰完成，也不人为拉开。本轮所有新增结果为开发诊断。

**已验收影响核对。** TFX新44(log2)/45(length4)实读入口在新屏障LOD0 stage7正命中；八手雷当前material及共享frame/light/screen/flare实际AST与原指令均无这两个操作，故对其当前消费者不可达。Healing的extern44输入及Solar的normalize31不能混成opcode44/45。未因此重测烈日/治疗，也未改其视觉payload。

## 2026-10-17 当前阶段：感应原爆发链纠正，并接回虫群/烈焰独立伤害

当前按用户“感应继续修复，同步完善其他烈日技能”推进。主项感应 **2946990961**，同步虫群 **3199702642**、烈焰 **2202441959** 的已定位伤害缺口，以及融合/燃烧/感应对屏障提前通用直伤的问题。已验收烈日、铝热、融合/燃烧主画面、烈焰和治疗的视觉与动作保持；本轮未重测烈日、治疗画面，星相/碎片仍暂缓。

**纠正上一轮关键预设。** 原证据不支持“C44B68只是提示，之后必定还缺另一套原点爆炸”。实际选中调用 `BF0B02→BDE040` 在真实查询/遮挡通过后创建 `C3C3FA→C44B68`；三Work4立即并行，使用C44B58/61两个原CPU和C44B59/5D/62三材质，加原点光、flare、屏幕层。两个CPU和实际七份辅助参数均不读取E729/DC44/C417/3178；这些未知/适配输入不能直接解释本爆发粒子缺失。原PS本身为红色扇面/核心，不能按期待改橙色。原Work23的.01/.02又经实际76A430读取者证明为空间门，不能因数小就改称淡入/淡出时间。`.7秒`后独立伤害C2E137的读取链仍成立；撤回的仅是“cue-only / 必有第二套origin prefab”的推断。

另一处旧文字归属纠正：弹体`C2E136→C2E130/2AA1`的`+1D0`实际为`C37222/3F70`；`C3C722/31DE`是另行提取的terminal9反馈，不能写成该字段的world prefab。独立伤害`C2E139→C38F73 Work29→C2E137`是另一条链，不受此归属纠正影响。当前两个导出器、装包data合同及source9参数均未含这条错引用，失效范围为旧续接文字的资源归属及据此推导的缺口。

当前感应 **tripmine_full/source_run9**，135文件，catalog SHA256=`2b56d206ae724ef80e49f1f12299ef28d37301ab01ad289f5c803fb0c6d260ed`。只更新私有来源合同、阶段标注和新可重复核对证据，shader/CPU/粒子/模型/纹理等视觉payload保留原字节。七份其他catalog保持，虫群7对感应4的冻结共享依赖兼容仍核对。可重复导出器 `prepare_tripmine_burst_selection.py` 直接重读BIN/native、fresh decode两CPU/七参数，并以真实警戒程序作通道检查正对照；其稳定合同位于 `E:/A2/tripmine_source_20261016_run1/burst_selection_run1/contract.json`，SHA256=`2ee08d959c19e1329e46b50565804818f6828bc2bd8d012ce909011dc3bc339c`。静态检查不是视觉验收。

| 同次感应施放阶段 | 当前实现及已核对内容 | 状态/边界 |
|---|---|---|
| 动作/投出 | 正常付费C2S、既有PlayerAnimator/真实手臂、C38F64/69/6C与雷体C44B17 | 动作与模型基线保持，不直接生成手雷替代施放 |
| 弹体/碰撞/静止警戒 | 世界空间pose、真实接触锚点；警戒C44B8B与原C2E131/关系/遮挡 | 屏障改为精确薄平面/集结缺口单一路径，不再先撞扩大盒；贴附正面沿实际平面法线，避免反速度造成斜雷 |
| 触发可见爆发 | BDE040按雷体pose/context创建C3C3FA/C44B68；原三粒子、点光/flare/屏幕独立尾 | 已提取/装包/接线。远景可见红扇展开与收缩；没有另造火球或放大资源，仍待用户视觉验收 |
| 触发后时钟 | BDE040之后开启父C417/3178 getter；BE0F80推进104/108 | 14 MC tick来源于原.699999988秒，非“等待另一个已证明的可见预制体” |
| 独立伤害 | C38F73→C2E137；C3C42C凸体/287510 proximity/原曲线98 | 生物及MC屏障在真正事件tick结算，各自一次；不复用融合球形事件。原Work2/3类别映射仍未知 |
| 结束 | 父场于伤害后退役，原可见序列保留自身.75秒尾；取消/死亡直接停止cast | 开发检查真实退场和quiet20，不以GPU/编译替代画面 |
| 条件与边界 | C31066→C3BA81/83目标分类子树受原tag谓词，普通MC缺原组件时两分支拒绝 | 不能无条件拿目标子树补爆点。Work75接收语义、完整原状态运行时仍不称恢复 |

**同步实际实现。** 虫群接触后走 `C30450→C3111E/C3B0F0→C3111A` 自身近域事件，不再只扣直接碰撞者。Work16/17各用1.4/2.0源单位球与各自curve98，word6的0x8000标签互斥；普通MC确无原3C/977A，实际选择16，不能双跑。Work16 `25A3FBC0`的live生产者已追到875C runtime20/getter16CADA0但写入仍未知；调用者显式提供 **MC queryScale=1.0**，不能称恢复出原值。九子弹、目标/轨迹及source_run7视觉保持。源码/原字节/指令合同为 `native_swarm_grenade_damage_events.json`，专用helper在真实contact后查询并立刻退役飞行实体，取消/死亡不制造contact。

烈焰的旧“C2FD1F是另一未选payload”结论失效：实际 `C2FCAC/29A3` 与 `C2FCAB/29D3` 同一创建路径均包含29D8子对象。子弹自身terminal9为 **C2FD01→C2FCFF**，主弹另为 **C2FCAB→C2FCA9**，不能合并。当前真实子弹命中走专属helper/一次投递与配置校验，事件记录单列controller，不把控制器冒称sequence；未给主弹另加猜出的直伤。导出器、stage2来源语义、装包data合同、实际绑定和伤害fixture已同步；source_run3视觉原字节保持。两条原目标工厂表达式仍为`3+bound`，原绑定/类别未知，MC三目标、延迟、速度/寿命、5伤/15灼烧仍是适配，不补零称原作固定3。

**屏障边界。** 融合/燃烧/感应改在各自真正事件tick用自身范围/曲线/凸体打MC Barricade；原parent接触的通用额外直伤取消。精确薄平面射线替代同时进入扩大living sweep的重复路径；rally缺口不被外包盒填平。伤害源携带本技能Event；保持原MC不分owner/队伍均可受击策略，不伪造原actor kind，不给非Living屏障新增灼烧或猜测原构筑物倍率。其余烈日持续场/子弹构筑物策略尚未因此全部闭合。烈日场源伤害组件及铝热条件分层等旧开放边界仍保留，已验收画面不能补作玩法全还原证据。

**最终定向付费开发检查。** 当前选取14例正常选择、实际付费C2S施放，每例服务器断言、完整阶段、退场和至少20tick安静期均通过；汇总为`build/solar-current-paid-check.json`。感应为source9 run33的walloverview与最终代码run34的barrier两例；虫群取run20的ground/cover/live_cancel/live_death及更强run21的region五例；烈焰run15的ground/cover/air/cancel/death五例；融合run8和燃烧run7各一例barrier。本轮未重测已验收烈日/治疗画面，所有结果均为开发诊断，不是用户验收。

感应run34真实接触tick102538与触发tick102619均不掉血，自己的C2E137在tick102633（触发+14）仅结算一次200→188。run33墙面远景实际触发年龄3tick可见红扇展开、12tick收缩为核心，退役后21tick图中雷体/扇面/光均结束；动作图实际年龄6tick，真实手臂可见。以MC玩家、Husk和方块作参照单独检查了画面体量，伤害范围/背面/遮挡另由事件断言核对；不能将两类证据混成视觉验收。远景自身关系视角静止雷体仍很小，保持观察边界，没有凭截图放大。

虫群run21明确要求受伤目标不是该子弹的直接碰撞对象，旁观目标实际受到0.95091945的自身C3111A衰减伤害；范围外及石块遮挡目标未受伤，每个child-target与实际NeoForge事件tick匹配且一次。旧run20的region只检距离，不能证明这个结论，已由强用例取代。烈焰run15共7次真实C2FD01/C2FCFF伤害事件，三个正常场景分别3/3/1个目标，各目标一次；取消/死亡为0。已验收source3视觉不变。

融合屏障在真实接触tick102064保持5HP，tick102082（+18）的自身事件打碎前屏障；同在2.5格范围的后屏障始终200HP。此用例验证先收集本事件所有遮挡结果、再统一扣血，避免前屏障破坏后后屏障因遍历顺序误伤。燃烧实际反弹tick102327不掉血，出生tick102325后40tick在102365由A5BA34事件一次200→193.92，weight=.76，未借用融合的均匀球。屏障策略仅覆盖融合/燃烧/感应；烈焰父/子弹对Barricade仍是既有通用直伤，原类别/时序映射尚未闭合，不能从本轮普通Living子弹终端推成所有构筑物已还原。

失败记录保留：run30编译失败、0施放；run32监听先于Gameplay导致次tick健康观察断言失败；融合run7未贴到指定前屏障的断言失败，随后补齐八种fixture标签清理与实际位置诊断，再以run8通过。未将失败记作PASS，未放松真实贴附/事件时刻断言。

**当前正常生产包。** 不带`-PgameTests`的`jar -PplayerAnimatorCompat --no-daemon --no-configuration-cache`实际构建通过；[destiny2mod-1.0.0.jar](E:/destiny2mod-template-1.21.10/build/libs/destiny2mod-1.0.0.jar)为 **1,323,907,346字节**，SHA256=`262879a09b96cb2f1f145c0f562845e10de8f329660022f6a8186952dbc51262`。实际ZIP核对1638项直接引用+35项传递引用（共1673）、3227个生产class与当前构建逐字节一致；测试类/测试资源和退役快照排除。八种catalog pin、profile实际读取、三项construct调用、虫群近域及烈焰子终端真实字节码调用、新data合同、source9爆发合同、虫群7冻结感应4共享兼容均通过，六份已验收catalog及1倍火星保持。结果为`build/solar-feedback-production-check.json`；`tripmine_visible_explosion_complete=false`仅保留完整画面/用户验收边界，另列`tripmine_selected_source_burst_verified=true`与`tripmine_second_origin_prefab_required_by_current_evidence=false`，不能再把false解释为已证明缺第二套资源。烈焰data合同24,531字节、SHA256=`e22e6c148d6dd0bf2c913f925e5d57c02b1479b5d95c8648a07de82fd7436925`；明确普通Living子弹终端与尚开放的Barricade路径，不冒称父事件时序已完全恢复。未安装外部启动器，未录像。

本节取代下节source8“最终可见爆炸层未定位”的必然缺失前提，不替用户判定当前感应画面通过。当前画面与原三粒子选择/变换/动态记录相符的开发证据，将与用户最终观感继续分开；不得为了制造“已修复”而换色、扩形或替用融合。

## 2026-10-17 上一轮：独立伤害事件纠正，原爆发语义尚未核对

用户明确指出燃烧、感应都有自己的伤害事件，并要求检查八种烈日手雷。当前聚焦感应 **2946990961**，同时修正已确认的燃烧 **2581086849** 伤害复用；不重开烈日、铝热、融合、燃烧主画面、烈焰和治疗的既有视觉验收。虫群 **3199702642/source_run7** 保持。**感应仍未完成视觉复刻，不能以独立扣血、红色扇束或几个可见粒子称爆炸动画已还原。**

当前感应 `tripmine_full/source_run8`，catalog SHA256=`77426d25274651b7d61c4173c3f2c91b84e4138e56d3711f8053b6d606e93eb9`，134文件。六份已验收catalog、虫群7以及燃烧/融合一倍火星保持原字节。新源证据只沿直接链提取到 `E:/A2/tripmine_source_20261016_run1/damage_run1/`；导出器 `prepare_solar_grenade_damage_events.py` 生成独立曲线、伤害凸体和可装包来源合同，不扫描整个运行时。

| 同次感应施放阶段 | 当前实现与直接证据 | 状态/边界 |
|---|---|---|
| 动作、投出、真实弹体 | 既有正常付费请求、PlayerAnimator、真实手臂、C38F64/69/6C、原C44B17 | 动作和模型基线保持；未用直接生成手雷替代付费施放 |
| 碰撞与静止警戒 | 实际接触发布FIELD2/ARMED7；BF0630→1812E80→C3C429/C44B8B；原C2E131警戒凸体与关系/遮挡策略 | 保留，不退回12tick等待；E729自身/敌方1/0保留 |
| 触发提示 | BF0B02→BDE040→C3C3FA/C44B68；phase6现在明确为TRIGGERED | 原资源红色扇束/亮核可见；这里不再扣爆炸伤害，不称完整爆炸画面 |
| 触发后的推进 | snapshot104按delta推进，108由源64/68=.699999988写入；C417=104/108，3178=104>0 | .7秒为进入后续控制器的时钟，撤回“仅爆炸后清理尾”的旧解释；MC20Hz到14tick |
| 独立伤害 | BE0F80@BE11DA比较104/108→C0=101→BE76B0@BE7921读+240→BDA0E0→BE4500→C2E139/C38F73→C2E137 | phase8为实际DETONATION；使用独立事件身份、原C3C42C凸体、原287510角度/距离权重及原Work29曲线98；最大伤害12/灼烧40仍是MC健康值适配 |
| 原可见爆炸层 | 当前C38F73有Work75与两条Work29，没有原点Work4；C44B68已证明是红色提示层 | **资源的真实可见爆炸选择链仍未定位/闭合；没有借融合爆炸或按截图扩尺寸补齐。** 客户端Work29完整目标/状态呈现尚未接线，不能以服务端事件或阶段包代替画面 |
| 结束与条件 | 实际伤害后场/雷体自然退役，原提示独立尾结束；取消、死亡、空中到期不制造伤害 | Work2/3的原生actor kind40000/B000与C3A589条件到MC实体类别的映射未闭合；当前敌方LivingEntity和世界遮挡是明确MC桥，未编造类别或重复跑两个分支 |

**最关键纠正。** C38F6B警戒体引用`C2E131`；C38F73两条伤害Work29引用另一份`C3C42C`。后者25顶点、25平面、48边，已核对烘焙支持关系/AABB/拓扑并接入完整凸体-AABB分离轴测试；不因数组长度相等就合并。源伤害体X[-1,12]、Y/Z约±6.18034单位。既有2源单位/格及MC接触锚点、Work29+70的-.5源位移是显式空间接口，不称原作米制。

伤害权重也不能取编辑字段8当球半径。`28B0C0`类型4实际调用`287510`：读取4/8/C/10/14/18六字段，在后移8单位的坐标中做近面、角度13.5..18度及投影15/cos..距离20的两段限制/插值，乘积作为proximity，再把1-proximity交给原Work29曲线98。`10433E0`的线性映射及限幅已核对。Java三角函数和epsilon1e-6是MC数值接口；原可变容差全局不能从离线零内存推断。上述曲线与几何有实际读取者证据，不是据字段名或截图猜出的锥参数。

**八种伤害事件核对。** `NativeSolarGrenadeDamage`与配置`damage_event`互相校验哈希/类型/原组件；`AbilityDamageSource`保留技能哈希、cast、tick和已知源组件。Solar误入旧通用`burst(f)`会显式拒绝。共用健康/护甲/灼烧执行器保留，选择事件、时序和空间范围分开。

| 技能/哈希 | 当前实际伤害入口 | 复用及未闭合边界 |
|---|---|---|
| 烈日2216698406 | 场每10tick伤害2、灼烧10，当前球3格；独立SOLAR_FIELD身份 | 与其他场共用targets/hit底层；不是融合爆炸。原场伤害事件的完整选择/分层未在本轮闭合，不能凭已验收画面称玩法全还原 |
| 铝热3969294337 | 四波各自扫掠范围和去重；每波3、灼烧15；已知C394D3→C2EF4B | 无融合爆炸调用；原C2EF4B/7B条件分层与MC波结算需区分。已验收视觉、12格/投影与回缩衔接保持 |
| 融合1013086087 | fusion专用事件→C3CABF Work1/C2F963；MC贴附延迟18tick、球2.5格、最大12/灼烧40 | 保留其现有MC参数与已验收视觉；未把未选Work28/强化分支自动开启 |
| 燃烧2581086849 | **incendiary专用C378C2 Work0→A5BA34**；正常投出引信/反弹，到期独立结算 | 已移出通用球爆；使用自身曲线98和9138半径7.7源单位，经既有2单位/格接口为3.85格。最大8/灼烧60与40tick释放引信仍MC选择；画面资源和1倍火星不变 |
| 感应2946990961 | **tripmine专用C38F73→C2E137**；触发后14tick，自己的C3C42C/287510/曲线98 | 旧4格球与立即扣血撤回。原Work2/3类别条件到MC的映射、最终可见爆炸层仍未闭合 |
| 烈焰2202441959 | 选敌后生成真实定目标子弹，扫掠实际命中伤害5/灼烧15；FIREBOLT身份 | 与虫群共用实体碰撞/健康底层，不调用融合爆炸；原生伤害组件来源仍未知，当前真实子弹直伤为MC适配 |
| 虫群3199702642 | 九个真实子弹各自实际碰撞，单弹3/灼烧10，有限多弹可穿过MC受伤冷却；已知C3B0F0→C3111A | 无融合爆炸调用；当前是MC子弹直伤，原Work16/17两组近域事件及其类别条件尚未逐层接回，不能以目标选择已闭合抹去该伤害缺口 |
| 治疗1841016428 | damage0、灼烧0，接触治愈与拾取恢复；配置强制NONE | 无敌方伤害事件，未重测其已验收画面 |

源中两项确实共同引用C3BA57状态子体和C3A71D反馈，3F70组件也共用schema/部分反馈动作。共享这些资源不等于可以换掉A5BA34/C2E137自己的事件。当前统一灼烧/点燃仍是明确MC元素状态适配，不称原作状态运行时完全移植。另查到`GuardianSkillProjectileEntity`对屏障的通用碰撞直伤旁路：主手雷接触屏障先扣payload直伤，再进入场；与普通LivingEntity接触不同，尚未随各自伤害事件重做。本轮没有据未知原类别映射扩大构筑物命中策略，也不能把普通敌人检查扩称所有实体通过。

**可见层继续追查的真实边界。** C38F73没有原点Work4，不等于整棵命中子树没有粒子。实际共享C3BA57下的C31066在work索引4/20（均为kind16）引用C3BA81/C3BA83；其组件C3106B、C3109E确实拥有粒子、光和屏幕序列。这些是已经提取并有既有转换代码的资源，当前仍须证明相应状态/选择条件及运行输入，未接到感应命中表现，不能直接强开称作雷体爆炸。另沿所选2AA1+1D0定向提取C3C722，原文件class为31DE反馈；并未因它是直接引用就重标为世界爆炸。C38F73 Work75发61F76DE3类型消息，已知生产者要求本地玩家接收组件，实际接收语义仍未知。上述为当前直接链上的待接线/待解析项，不是全系统扫描或零值兜底。

**旧结论失效范围。** run18/22/23可继续支持当时的模型世界空间、真实动作、警戒关系与清理观察；其中“出现红束/亮核即爆炸完整”“触发tick统一球形伤害即原伤害事件”“.7秒仅为爆后清理”“edge不伤害是正确边界”均撤回。旧编译/哈希/GPU记录不补作复刻完成证明。

**本轮开发诊断结果。** run24复现当前提示只有红扇束/亮核；run25按实际触发年龄追三个原提示粒子的出生/记录/材质，不能称完整爆炸。run26验证独立事件的地面/墙面付费路径。run27因仍拿6格处目标中心当范围外而失败，实际目标AABB伸进新伤害体；run28前四例实际付费通过，遮挡场景的旧健康值判定混入环境伤害，整轮不计PASS。已把真正范围外目标移到8格、遮挡面与目标分离，并使用真实NeoForge事件的cast/target/tick判断伤害和去重。

最终`run29-own-damage-events`在当前source8完成ground/wall/early/edge/cover/ally/timeout/cancel/death/expiry十例，服务器十项CHECK PASS、十份actual_flow_complete。六项有效触发均在触发14tick后同实际phase8产生一次C2E137事件，之前无该事件；范围外、背面、遮挡及友方门的预期分别核对，取消/死亡/空中到期不制造爆炸伤害。中心目标实扣12，边缘目标实扣11.467874（MC健康值）；不再把旧4格球外不扣血当正确范围。实际退场及20tick安静期完成。燃烧`run5-own-damage-event`的ground/cover/air/cancel/death五例HITS PASS，两项命中记录均为自己的C378C2/A5BA34，外侧目标实扣2.3135796，体现自身曲线衰减。最终半径合同调整后`run6-radius-contract`再跑一次正常地面付费，A5BA34伤害和3.85格实际/包元数据一致。以上共16次正常付费施放，未重测已验收烈日/治疗画面；汇总与逐帧实际年龄见`build/tripmine-native-policy/own-damage-paid-check.json`。

最终画面已查看：墙面TP投掷图实际动作年龄6tick，手臂姿态可见；地面触发图实际触发年龄4tick，出现红扇束/亮核。地面伤害控制器图目标有受伤颜色，但没有独立爆炸展开。edge伤害图被目标身体遮住，不作为爆炸可见证据。图片标签不是实际年龄，已逐张查timeline。保留“真实伤害事件已接入”的结论，继续撤回“爆炸画面已完成”；不以编译、GPU或十例PASS替用户验收。

正常JAR已构建为 [destiny2mod-1.0.0.jar](E:/destiny2mod-template-1.21.10/build/libs/destiny2mod-1.0.0.jar)，**1,323,866,181字节**，SHA256=`5b4994ba590c23421fc7f34301592f67ab447b58b8227aaa69b147328db263c5`。未带`-PgameTests`的正常jar实际完成后，ZIP检查1637项直接引用及35项传递引用（共1672）、3212个生产class与当前构建字节一致；测试类和退役快照不混入。八种profile的独立事件绑定、实际Gameplay/Projectile调用、两项自身曲线/凸体、TRIGGERED6/DETONATION8包常量均核对；感应8与虫群7冻结共享依赖兼容，六份验收catalog及一倍火星不变。结果见`build/solar-feedback-production-check.json`，其中`tripmine_visible_explosion_complete=false`。未安装外部启动器，未录像。当前仍聚焦感应真实可见爆炸的直接选择链，保留已接入的独立伤害与所有用户已验收基线；不得把待证明的原点爆炸层替成融合、任意火球或静态光晕。

# 烈日技能续接与当前验收边界

承接聊天 `01a12405-a9c6-7320-a0f4-54edd5795728`。三职业基础技能和移动继续推进；星相、碎片按用户此前决定暂缓。自制技能特效保持退役，已接受的手臂动作和用户 Blockbench 工程保留。

手雷制作的方法、误判复盘及可复制的新聊天提示词，集中见 [制作经验与续接入口](E:/destiny2mod-template-1.21.10/docs/SOLAR_SKILL_REMAKE_LESSONS_2026-10-16.md)。该文区分既有已验收基线与当前绊雷开发检查，旧段落不能覆盖顶部最新纠正。

## 2026-10-16 当前：感应原警戒、触发凸体与爆发时钟已接入

用户最新“感应手雷也一样”已将当前聚焦改为感应/绊雷 **2946990961**。虫群保持 `swarm_full/source_run7`，不改已完成的原目标策略；两项仍未获用户视觉验收。烈日、铝热、融合/燃烧主画面、烈焰和治疗的已验收基线保持，燃烧/融合火星仍1倍，没有重复测试这些已验收技能。

当前感应pin为 `tripmine_full/source_run7/catalog.json`，SHA256=`2125bca7bfc6224cdd80b1ffa685cb3717e224f9c72b751bf98b545c7f0751a6`，131文件。source_run7相对run6只收紧证据字段、补入DC44读取/写入边界；着色器、原CPU、粒子、纹理及模型字节保持，运行的凸体、阶段和时钟实现相同。直接证据位于 `E:/A2/tripmine_source_20261016_run1/native_policy_run1/`，可重复导出器为 `prepare_tripmine_policy.py`，新装包器为 `stage_tripmine_policy.py`。

| 同次感应施放阶段 | 当前实际读取链与MC实现 | 状态及边界 |
|---|---|---|
| 动作/投出 | C2E12D→C38F64/C38F69；正常选择及付费C2S、真实手臂挂点和既有PlayerAnimator | 保留已接受动作；真实客户端验证依赖存在、手臂及阶段时间，没有直接生成手雷代替施放 |
| 真实弹体/碰撞 | C2E136/C38F6C与原刚体C44B17；C2E130+240/+248→C2E139/C38F73 | MC服务器提供扫掠碰撞、表面和实体身份；原模型的VP×camera绑定保留，未按截图改模型体量 |
| 贴附静止/创建警戒 | BF0630检查snapshot160未触发、settled mask204，BF0721→1812E80→635870；实际C38F6B+148/+150→C3C429/C44B8B | 选中调用者已闭合；MC实际碰撞后同tick发布警戒创建，撤销旧12tick武装等待。外部弹体变体BF1510另有bit24C门，不拿该变体的getter语义代替所选2DCC |
| 查询几何/倍率 | C38F6B/2A19→2A1A→2A1B；CB040→AF48B0→28B310 type4→28B860，实际读取80C2E131烘焙凸体 | 单份直接资源已提取、解码、装包、接线。原query曲线为常数1；不能把编辑字段3/12/20直接称锥参数。验证了顶点/平面支持、AABB、边和闭合拓扑，再用完整凸体/AABB分离轴测试 |
| 候选/关系/遮挡 | 原短路树 `((mask1FFFFFFF&&!actor3C)||(mask19000&&actor3C)) && relationMask1`；42CE登记→C50DF0→17D4AF0→17D4460→1650210，BF13C0排除自身/退休，最后mask10000080可达性 | 源关系位掩码1选实际关系0。MC提供实体、阵营/存活、碰撞体、身体中心和方块/屏障遮挡；普通MC实体明确没有原actor+3C组件，不伪造类别号码。取消旧“4格球+夹角.65”的触发近似 |
| 触发/爆发 | BF0B02→BDE040读取2AA1+1B8/+1C0→C3C3FA/C44B68；真实查询触发一次MC伤害与原序列 | 已接入及真实付费验证；MC伤害12、灼烧40、伤害球4格保留，并与原触发凸体分开核对，不称原作伤害数值 |
| 爆发后父时钟/退场 | BDFF90读取定义64/68均.699999988→snapshot108；BDE040置snapshot160 bit3；BE0F80按实际delta推进104，104≥108退役 | 2DCC getter13 BDE240实际输出104/108，getter14 BD2740输出104>0；其false返回状态不代表float4为0。C417/3178改为爆发后的比例与经过标记，父弹体及警戒效果保留约.7秒（MC20Hz为14tick）再退役，不在触发tick提前stop |
| 显示条件/重复警戒 | 1814C70→1650210由实际源方与本地玩家阵营生成关系，BD3120发布E729；C44B8C实际导入父E729，C44B8B组4/8只选[-.0001,.1001) | 原E729生产者已闭合；自身/友方1、敌方0、无观众2。移除旧诊断强制0逻辑。源初次及约2秒重复的短脉冲保留，不因脉冲间空窗就认定粒子缺失 |
| 自然/强制结束 | 14tick父尾、400tick MC场寿命、空中60tick到期、真实取消/死亡、断连与换维度作用域 | 开发检查自然及强制清理；源爆发独立尾允许结束，实际取消直接清整cast。没有把MC400tick场寿命称原作值 |

**空间与输入边界。** 提取凸体本地X为[-1,9]、Y/Z约±4.10424源单位；当前2源单位/格与实际表面外法线坐标架是MC桥，因此轴向约[-.5,4.5]格、最宽半径约2.052格，不能写成原作的MC距离。物理触发采用凸体与真实AABB相交，视觉体量另行在人、Husk与一格石砖旁检查。原刚体消费的载体+X指向支持面内部，原粒子路线翻到外侧；物理查询+X的MC接触坐标架独立提供，没有把两个消费者的矩阵混用。

**未知保持未知。** DC44E70B已追到BD3120：实际命中actor+40 bit0→sil→0/1，key27EB234经命名通道发布；C44B6E和材质读取它做颜色混合。该位的业务分类及MC对应仍未知，当前明确为关闭的MC接触特征输入，不称已恢复原分类。host4原生产者仍未知，仅C44B7B的UV wander沿现有实时MC纹理时钟桥；没有统一补齐其他未知宿主。原actor+3C业务名字、MC-only表面的原世界pose也不伪造。基础未选强化条件不因此全部强开。本次“调用链闭合”仅限上表选中分支，未移植整个原作调度器。旧stager把C38F6B定义+158误标为automatic-remove也失效：实际BF0630/BF1510读取它选择调用者年龄基准，当前源值0且query曲线恒1，未据它虚构自动删除行为；校验提示已同步纠正。

**真实付费开发诊断。** run18十例ground/wall/early/edge/cover/ally/timeout/cancel/death/expiry均取得实际服务器CHECK PASS与完整流程结束；six-axis策略探针检查凸体近/远/背面/宽端、关系位及.7秒边界。early证明警戒为接触同tick且触发无需等12tick；cover/ally在真实方块或同队关系解除前不触发。edge的中心前方4.35格目标在原凸体内触发，但其最近伤害边界仍在4格外、未受伤，证明查询没有偷用伤害球，亦未把光晕当伤害半径。六次触发均观察到父实体在源尾内存活、14tick后退役。

run19偏移场景被旧诊断生物提前撞到，虽然Gradle退出成功，实际伤害检查失败，**不计通过**。已仅在诊断场地清理八类已知fixture生物后重跑；run20 wall/worldspace两例付费完整通过，并记录清理后附近真实客户端实体。run18部分墙面黑物没有同次实体归属证据，**该帧不作为画面清理通过证据**；隔离后的run20清理帧已查看，无同类物体或雷体/光束/亮核。没有据黑物猜机制或改模型大小。

**真实敌方客户端。** run21在第二客户端首次构建前触发诊断等待超时，0施放，不计通过。延长诊断等待后，run22由SolarCaster实际扣费投掷，SolarObserver通过独立客户端连接；两端同owner/cast，实际关系分别1/0。敌方日志证实C44B8B Work8/18启动；已查看敌方静止接触年龄44/60/79tick及quiet20，红色脉冲后存在暗窗，未强开自身分支。两端收到爆发、完成独立尾并退场，施放端收到服务器伤害/遮挡/清理CHECK PASS和观察端写图完成回执。使用既有loopback双客户端入口，没有重测已验收烈日手雷。

**连续画面观察。** run18墙面实际年龄44/48可见小白警戒亮核和淡线，58tick为暗窗；爆发实际2/4tick出现红色扇束及明显亮核，12tick衰减。雷体明显小于一格，扇束超出敌人身体并延伸多格；保持原资源尺寸，没有以该画面直接扩大伤害。run20多视角/不同距离以及run22真实敌方显示与清理已检查。图片排队标签不是实际年龄；early部分“explosion2”实际已到27tick，未当成瞬时画面。截图与各阶段原年龄见各目录timeline.jsonl。上述均为开发诊断，不能替用户宣布视觉验收通过。

**共享清单。** 虫群source_run7的catalog及所有自有资源保持原SHA；它从感应source_run4复用的shader/CPU/粒子/模型/纹理及通用参数逐项不变。新感应快照装入源run4清单的原字节回执，运行时核对其冻结SHA和每项共享行（只规范资源前缀），再允许旧依赖接入；不会加载run4退役资源，也未默默改虫群pin。新policy/raw、导出、装包排除、接线和测试预期已同步，六项已验收catalog保持。

**最终快照复测与正常包。** run18/20/22使用run6，运行策略和可见资源与当前run7相同；run23使用最终source_run7做ground→wall→wall连续三次正常付费，均有服务器CHECK PASS与完整退场。已查看最终FP动作实际5tick、TP动作5tick，以及三次quiet20：463/1036/1628，无雷体、警戒光束或亮核残留，附近实际客户端实体无弹体。此前黑物未在本轮复现，未据此反推其旧归属。全部有效流程共16次付费施放，另有同次施放的独立敌方观察客户端；实际年龄和逐例完成保存在 `build/tripmine-native-policy/paid-flow-check.json`。

正常JAR为 [destiny2mod-1.0.0.jar](E:/destiny2mod-template-1.21.10/build/libs/destiny2mod-1.0.0.jar)，**1,323,845,974字节**，SHA256=`4d43d4283ea3d688ee8ea16c5513277aa833fea7b0abf273ee45897142293c2c`。未带 `-PgameTests` 的正常jar明确构建完成后，实际ZIP核对1636项直接引用与33项传递引用（共1669项）、3206个生产class及当前源码/构建字节一致，测试与退役快照未混入。包内确认感应delay0、源凸体/时钟调用、无敌方强制0覆盖，虫群7冻结依赖兼容检查及其原九子弹/查询策略保持，六份已验收catalog与1倍火星保持。结果见 `build/solar-feedback-production-check.json`。未安装外部启动器，未录像，装包与开发检查不代表用户视觉验收。

## 2026-10-16 虫群source_run7：原目标选择保持

当时用户要求先完整做好虫群、不跳到感应；现按顶部最新请求继续感应。本节虫群策略与pin仍保持。虫群`3199702642`当前pin为`swarm_full/source_run7/catalog.json`，SHA256=`3ce7ece40453681f5f9e88d6da4860bb99f0698587c5408fc49305d011a11523`，134个文件；证据导出为`E:/A2/swarm_source_20261016_run1/targeting_run2/`。**仍未获用户视觉验收**。其余七份catalog逐字节保留；烈日、铝热、融合/燃烧主画面、烈焰、治疗的验收不重开，燃烧/融合火星宽度保持1倍。

本节取代run5的“原目标获取调用者未知／8格可见敌人查询／固定目标身份”结论。真实调用为`955D50@9564D6→C90F0`，在`956534→B7CA0`运动更新之前执行。选择器C3B0E5/2040经2031查询、2026评分，`C99AB/C99B3`写入C30451的真实目标130/140，再经B79C0发布。已实现原策略，MC只提供实体、阵营/存活、物理形状、目标点和遮挡等世界输入。

| 同次虫群施放阶段 | 当前源读取链／游戏实现 | 证据与边界 |
|---|---|---|
| 动作与投出 | C2F148→C3B08C/C3B095；正常选择、真实扣费C2S、PlayerAnimator及真实手臂挂点 | 保留已接受动作；run18十流程均为真实付费，非直接生成手雷 |
| 主弹飞行与碰撞 | C2F158/C3B09E、C3659F；C2F14A+240/+248→C2F173/C3B0D0 | 真实服务器弹体、碰撞点、施放身份；MC负责物理事件入口 |
| 爆开与九子弹 | C3B0D0选中有序无谓词组，Work3/5/7；8492读取+48×+4A为4＋1＋4，142DD80→8A1090分布 | 原初速20源单位/秒、零jitter；不退回五只、预摆环、悬停或猜测等待期；.205格为MC扫掠避让 |
| 候选与条件分支 | C3B0E5→2031/2034→2A1B，9138类型2；28B515→12B6A10球查询；17EEA50关系/自身/退休筛选与91B1/91B7过滤树 | 源半径6，实际绑定倍率1，当前2源单位/格即3格；不是旧8格，且不是以施放点为中心限制整个飞行范围 |
| 刷新、评分与换目标 | 定义4C=-1选择原默认0.0999秒，经10D22E0得到67252源时钟tick；2026→17ED2E0→233B10→3904/CCD050/CCC760；B5E40升序、BBA70逐个最终可达性检查 | 当前20Hz约每2tick重查；可用更优目标替换有效旧目标。原分件采样点的距离不是实体原点距离；MC使用真实包围盒中心作为目标点，不伪造3904分件 |
| 无结果、失效与持续推进 | C99D2只在观察者列表非空时清空旧目标；本分支B8590读runtime1C0列表为空。关系失效/死亡先清目标，不等查询截止 | 查不到替代目标时保留有效旧目标，出查询球或暂被挡不等于立即丢锁；死亡后下一次到期查询重新获取。切换/丢失不清active160，保留原曲线和转角 |
| 输入、弹体与火光 | EDF46392读160，B8365/BB01D累加实际delta；原模型/星状核心跟实际子弹；虫群独立粗糙地面法线视图保留 | B6C8B清零上游条件仍未知；本次不动已修点光与模型绑定，不把源单位映射、80tick寿命、3伤害写成原作事实 |
| 命中、结束与强制清理 | 真实C30450+240/+248→C3111E/C3B0F0；命中同次客户端处理立即移除该飞行scope，再启动独立命中尾；九只自然寿命/取消/死亡退役 | launch8..16/contact32..40/removed48..56保持；run18核对九身份、实际命中/伤害/遮挡、逐只退场及quiet20；开发诊断不替代用户验收 |

**关键输入闭合。** `08C7F0`只把调用者float作为input0，`08C490`随后追加绑定图表值，查询曲线`4A01`实际选择input1，即`860B3B0F`，并非调用者的projectile224。C3046D@9E0把C3B0EF/95B0接到C2F14B/98D2；C3A659 selector1选择8768。`1649BD0@1649C1B`读取定义40写runtime20，`16CAD70`读runtime20并复制四通道，基础作者值为1；getter的false返回状态不能读成输出零。该倍率不是统一补1的未知宿主输入。

**过滤树与未知边界。** 保留原短路式：`((kindMask1FFFFFFF && !actor3C) || (kindMask19000 && actor3C)) && !(requiredTags && ownerReference0)`。42C9实际读actor+8类别，42D8读actor+3C是否为-1，42CB经941E0读取实际977A标签组件，42D4经17D46D0/854960读取关系上下文。后两项业务名称没有凭哈希猜测。普通MC生物明确没有原actor+3C及977A组件，因此在全基本类别域上对第一分支求值，并短路未选中的窄类别及关系输入；没有伪造类别0或给未知输入补零。未来若选中缺失输入，接口明确报错。9B8处的`4C`是指向A04的相对指针，不是标签位掩码。

**开发验证。** 纯策略诊断核对截止前/到期边界、周期替换、按评分顺序检查遮挡、空查询保留、死亡及重新获取、256个过滤组合和640组最多80候选排序。run18为最终source_run7的十次实际付费流程：retarget、occluded、ground、cover、idle、acquire、entity、moving、live_cancel、live_death，均收到HITS PASS并完成实际退役。retarget实测query2选A、query3换B、query4无结果仍追B、下一tick死亡清目标而查询数未增加、query5重新选A，activeSeconds连续；occluded先选可达次近目标，移除实际方块遮挡后换回更近目标。MC真实碰撞体边界还核对了中心3.2格但碰撞体入球的目标被纳入、中心3.4格且碰撞体在球外的目标被排除。

run17策略序列本身通过，但旧伤害断言仍只容许一个目标受伤，而遮挡场景实际含两个合法目标，故整套run17不计通过。已把实际可达次目标列为可命中，仍要求主目标实际受伤、其他外侧目标不受伤；run18重跑通过。不得把Gradle退出成功单独当作客户端诊断通过。截图文件名的计划年龄也不能当实际年龄，后续以timeline的实际接触年龄及源年龄为准。

**连续画面补查。** run19的retarget、occluded、side三次付费流程均完成；检查了retarget实际接触年龄4/10/15/19tick、occluded的5/13tick，以及side的3/8/13tick画面。第一组冷启动帧局部源模拟年龄与MC年龄不同，保留timeline两列原值，不把画面当作逐tick目标选择证明；选择顺序依据同次服务器实体记录。side中以人物、Husk头部和一格地砖作对照：核心明显小于敌人头部，短尾迹随运动延展，地面为多格连续受光，没有复现旧独立大亮球；本轮不改现有视觉尺寸。实际施放动作年龄5tick截图可见手臂；三个quiet20帧766/1267/1797均查看，无虫群模型、核心、尾迹或照明残留。没有依据这些截图再猜参数或替用户验收。

画面目录：`build/solar-grenade-full-client/caster/swarm-development-diagnostic/20261016-swarm-run19-policy-views/`。十流程及三组画面的逐例完成、九只身份、动作依赖和实际年龄核对保存在`build/swarm-target-native/paid-flow-check.json`。策略探针为`src/gameTest/java/com/atlanticpho/destiny2mod/gametest/NativeSwarmTargetingProbe.java`，生产策略及世界输入分别在`NativeSwarmTargeting.java`、`NativeSwarmSourceTargeting.java`、`NativeSwarmMcTargets.java`；实际`GuardianSkillProjectileEntity.guide`已接入。

**当前正常包。** `build/libs/destiny2mod-1.0.0.jar`，**1,323,645,537字节**，SHA256=`9f495ec1499fc4a20f78c761589a69fb498842e76a75c8902754e0b7fa44fe7d`。不带`-PgameTests`构建成功；实际ZIP核对1634项直接引用、28项传递引用（共1662项）及3201个生产class与当前源/构建字节一致，测试和旧快照未装包。实际JAR确认9只、初速20、contact32/removed48、查询刷新67252源tick、profile半径3，真实弹体字节码调用新的源策略。七份其他catalog及火星宽度1保持，未安装外部启动器。最初一次ZIP检查发生在JAR仍写入时，报BadZipFile，不计通过；构建退出后重跑全部通过，结果见`build/solar-feedback-production-check.json`。编译和装包校验属于开发证据。

## 历史run5：虫群原读取链、分离亮球与感应空间

本节取代下方旧表的“五只/悬停/布尔追踪桥/原160写入者未知”和“感应原因待反馈”。用户明确要求虫群追查原逻辑；其命中滞留、轨迹不符，以及感应雷体空间错误、静止提示不明显、未见爆发均为当前反馈。两项均**未获用户视觉验收**。烈日、铝热、融合主画面、燃烧主画面、烈焰、治疗的已验收基线保留，燃烧/融合火星1倍；未重复要求已接受技能视觉验收。

虫群3199702642当前为`swarm_full/source_run5/catalog.json`，SHA256=`5ede5618b55f9eca65f4d0cc4f712c6900a86734ac60468e13b77524b6ba71f9`，129文件仅表示装包范围。反馈源证据为`E:/A2/swarm_source_20261016_run1/feedback_run3/`。run5与run4运动实现相同，仅收窄原清零指令的语义说明：B6C8B写零成立，其上游调用条件未解，不能称特定退役事件已恢复。感应仍用`tripmine_full/source_run4`，SHA256=`38131672e5263ff4b7e4d3f60d5dd37d290d12908f655b733528a3e6e75b2666`；修改MC绑定，未修改原资源。

| 同次虫群施放阶段 | 实际读取链及当前实现 | 开发证据/保留边界 |
|---|---|---|
| 动作/投出 | C2F148→C3B08C/C3B095，正常扣费C2S、PlayerAnimator、FP/TP真实挂点 | 保留已接受动作；run12八流程实际付费，timeline记录真实动作/释放/接触年龄 |
| 真实主弹/接触 | C2F158/C3B09E、C3659F；实际C2F14A+240/+248→C2F173/C3B0D0 | 同服务器弹体、碰撞点和身份；原回调业务调度仍由MC桥接 |
| 爆开与分裂 | C3B0D0 group1有序、无谓词，Work3/5/7；8492方法0 `1116A30`读signed16 +48×+4A，实际4＋1＋4＝9 | 数量不是由引用/数组长度推出。方向按142DD80→8A1090原角分布与零jitter。两处源等待.01/.001秒在MC20Hz下同接触tick创建，未虚构扩散等待期 |
| 初速/无目标 | C30450定义F0=20→BD1A3D写runtime190→BE0AC2乘创建倍率→BE0B5B/BE0B8B写velocity40 | 零Work16振幅不等于零初速；撤销五点预摆环、.02初速及悬停，无目标保留出生速度。MC创建倍率1、接触坐标架及源单位/格2明确是接口 |
| 持续运动 | C30451选中B7CA0外部路径；B9F20角限制及原Rodrigues；源age/distance/clock/speed曲线 | 源角速度12.566370964rad/s、单次速度变化上限3源单位；旧lerp.18退役。turnScale原调用门0，保留资源不强开。原目标获取调用者仍未知，8格可见敌人查询及持续目标身份为MC接口 |
| 运行输入 | EDF46392→真实95AF/95B0互引→C30451/C3A1AB→B8CE0读runtime160；B8365..B8388及BB01D..BB025加实际delta | 改为服务器同步真实激活运动秒数，再执行原27D02012；旧寿命比例和布尔桥失效。B6C8B清零的上游条件未知 |
| 弹体/火光 | 模型及粒子跟同一实际子弹，刚体消费者专用cb12[14]为clip偏移；虫群点光单独使用正确MC粗糙地面法线视图 | 模型与星状核心原已对齐。用户圈出的下方大亮球是地面尖锐镜面高光，分层与同帧旧/新对照证明，见下段；没有移动或放大核心 |
| 子弹命中/自然结束 | 实际C30450+240/+248→C3111E/C3B0F0；contact先停止并移除该飞行scope，再启动独立命中scope | 九子弹事件为launch8..16/contact32..40/removed48..56，旧区间会重叠。收到真实事件同次客户端同步即移除飞行记录，命中火花仍保留源尾；网络延迟不称为零 |
| 强制/条件/边界 | 取消/死亡清同cast；出生时MC扫掠重叠只在物理离开后重新允许碰撞 | run12 ground/cover/idle/acquire/entity/moving/live_cancel/live_death八流程、九身份/逐只retire、伤害/遮挡及quiet20已检查。20Hz、80tick寿命、3伤害、8格查询、.205格避让均为MC适配，不称原作数值 |

**分离亮球实因。** run14在粒子/flare之前的点光合成就出现地面亮球，模型点与上方星状核心重合。原A5A756 PS读取法线`rgb*2-1`，将其长度转为`4*length-3`，再形成`(1-.9*x)^4`高光参数。MC旧地面n*.5+.5的单位长度产生极窄高光，旧“roughness1”注释没有读取者支持。新增独立视图n*.375+.5，仅虫群点光选择；原模型编码向量直接保留，已验收技能继续用既有视图，源材质/核心空间不变。

run15同一实际帧29的`layer_02b_legacy_light_specular_frame_29.png`完整复现分离亮球，`layer_02d_light_specular_frame_29.png`变为连续地面受光。目录为`build/solar-grenade-full-client/caster/solar-grenade-development-diagnostic/20261016-swarm-run15-surface-binding/`。run16最终ground/side正常付费完成，side实际接触年龄3/6/9/11/14tick查看，未再见独立大亮球；两项quiet20帧418/975已查看，无模型、火星、照明残留。开发诊断不是用户验收。run13旧图“体量可接受”的误判失效；run12运动/伤害/清理结论仍有其证据范围，旧亮球画面不能证明视觉正确。

**感应当前结论。** 刚体C32C7E/C32C7A/C3722D等VS先减cb12[7]、乘VP前三列再加cb12[14]；旧绑定给View.translation，现按该消费者写VP×camera。run16 worldspace四视角/距离的真实模型像素均覆盖服务器墙面落点投影，雷体固定同点，未改大小。run17实际引爆年龄2tick显示墙面落点红色扇束与亮核，推翻“爆发资源完全未装包/接线”的推断，不能据此称所有时序已验收。

静止提示仍有缺口：C44B8B Work8/18的C44B86原谓词用E729F6E8范围[-.0001,.1001)，当前MC自身/友方输入1不选择它；仅证明实际条件，**E729原业务写入者未知**，不得反转该值强开。原方法4调用者、host4语义等仍未知；12tick武装等是MC适配。未做真实敌对双客户端验证。感应run16/17均为正常付费开发诊断。

导出、清单、装包排除、绑定及九子弹测试预期已同步，七份既有catalog逐字节保持。虫群source_run1～4留作历史，正常包只选当前pin。run11在施放前被旧“最多八只”校验阻断，不计通过；现只允许虫群严格等于原读取链九只，其他技能上限未放宽。

本轮最终正常包：`build/libs/destiny2mod-1.0.0.jar`，**1,323,624,585字节**，SHA256=`11e2f61db9c9b4089de9563ad6ce84b916c507eb0e39688c5103af7952520e07`。未带`-PgameTests`构建成功；实际ZIP检查1633项直接资源引用、24项传递引用（共1657项）及3194个生产class均与当前源/构建字节一致，测试与退役快照未装包。实际JAR `javap`确认COUNT9、INITIAL_SPEED20、contact32/removed48，玩法profile9同源匹配；燃烧/融合火星宽度1。记录在`build/solar-feedback-production-check.json`，未安装外部启动器。编译/装包检查不代表视觉验收。

## 历史决定：感应暂不通过后先推进虫群（“原因待反馈”已过期）

用户明确“感应手雷视觉验收暂不通过，先进行下一项，之后我会给出不通过原因”。感应/绊雷2946990961的source_run4保留当前实现及开发证据；状态改为**用户视觉验收暂不通过，原因待反馈**，不得继续称待首次验收、不得猜原因改画面。本轮选择虫群手雷Swarm Grenade **3199702642**：开始时已有MC正常付费投掷与追踪子弹体，完整源呈现未接线；现已完成下表实现及开发检查，未获用户视觉验收。直接主弹C2F158、施放C2F148及实际2AA1 C2F14A有现成来源，实际碰撞后继和子工厂按读取链核对后再接线。已有验收结论保持；没有新增治疗/烈日的重复视觉验收。

## 历史阶段表：虫群source_run2（五只悬停/布尔桥已由顶部纠正取代）

虫群手雷3199702642当前入口为`swarm_full/source_run2/catalog.json`，SHA256=`191692b9412f1231528dc290585920a86e3261434f87f8565fec839c4d3d5503`。源文件在`E:/A2/swarm_source_20261016_run1/`。126自有文件、31新增材质阶段、18新增CPU、18新增粒子仅表示新增资源范围，不代表用户验收。下表围绕同一正常付费cast；未更改已接受动画/模型工程，感应source_run4保持暂不通过、原因待反馈。

| 同次施放阶段 | 实际资源与接线 | 当前开发证据/边界 |
|---|---|---|
| 动作/投出 | C2F148→C3B08C/C3B095；既有付费C2S、FP/TP动作与实际手挂点 | 已提取、装包、接线、开发实机检查。PlayerAnimator实际在场；run5/6/8均正常付费。基础MC不启用未知3C强化分支，C3B095保留原条件；没有补称原强化输入语义已恢复 |
| 主弹飞行 | C2F158→C3B09E，独立原模型C3659F | 已接真实主弹位置/速度。主/子模型原旋转偏移均identity、位移偏移均0，按原模型完整流与UV绘制；原stage0及子模型stage7直接接入。C3671B只列于辅助stage9，本MC主视图不选它，未造Pixel代替 |
| 主弹碰撞/扩散 | 实际2AA1 C2F14A定义+240/+248→C2F173→C3B0D0 | 已核对原字段字节和唯一hash64目标。定义+1B8/+1C0→C3C103→A5B032无可见粒子，不能当爆炸主体。MC实际碰撞/既有空中寿命到期部署均是显式事件适配，不称原调度已恢复。run8补正：已收到服务器碰撞点后，主弹尾段不再优先回退旧实体位置/旧缓存 |
| 分裂 | C3B0D0三处Work16 typed引用均→C3046D | 归属已确认，三处引用不能推导原子弹数量。保留MC五个真实子弹；原Work16不额外再创建。正常field结束不再提前终止子弹呈现，五份创建/移除身份均实际核对 |
| 无目标待机/发现目标后追踪 | C3046D→C3B0EE、原模型C3B0D8及其独立粒子 | 已接线并通过run5 idle/acquire。MC五子弹待机保持各自真实部署位置、持续查询；真实目标在field年龄25tick移入范围后才追踪。实际服务器同步布尔状态供EDF46392，再执行原27D02012字节码/曲线；不以截图名称或离线零值猜状态 |
| 子弹碰撞/命中 | 实际子弹2AA1 C30450定义+240/+248→C3111E→C3B0F0 | 每个真实扫掠碰撞独立发布contact和本身响应；纯寿命移除没有contact。run5 idle逐子弹检查无伪造命中。原C33974物理slot3未写，但实际C3396C只读CB10的0/1/2，C304E7/C33972不读3；仅允许经现存严格着色器读取扫描验证的未读传输占位，未补造世界姿态 |
| 伤害/遮挡 | 既有MC8格查询、每子弹基础伤害3与10灼烧；实际实体碰撞才造成伤害 | run5 ground/cover及run8重跑核对可见目标受伤、墙后及范围外目标未受伤。MC实际五子弹连中不应被原版共享受伤冷却吞掉，已沿既有有限多弹命中规则加入Swarm子弹；未扩大查询/伤害范围，未将光晕当命中体积 |
| 自然/强制结束 | 主弹、五子弹、contact/removed分别关联同cast；末子弹正常移除后保留源尾，真实取消/死亡STOP4整次清理 | run5 ground/cover/idle/acquire/cancel/death六项完成；run7补五子弹已经部署后的live_cancel/live_death，服务器强制STOP也核对通过。死亡导致最后子弹移除不误作自然完成；有真实死亡/重生/返回。run8 ground/side补最终碰撞尾段。上述10次付费流程有服务器检查PASS、actual_flow_complete，均为开发诊断 |

输入边界：27D02012源表达式来自C3B0EF，输入EDF46392经该图表的95AF/95B0绝对互引、wrapper绑定、C30451接口+668、C3A1AB→2D47方法15/B8CE0读取runtime+160；**原+160写入者及业务语义未知**。source_run1的MC子弹寿命进度桥不作为当前方案；source_run2使用真实同步的待机/追踪状态驱动原曲线，仍是MC接口，不称原字段就是追踪开关。FF仍沿明确MC投掷距离接口；72AC/D216原父生产者未知，基础MC中性接口与未选择强化保留，不补称完整原宿主已恢复。没有统一未知输入补零；实际缺失仍严格报错。原owner第二pattern A5BE45未选择，不自动开启。未新增三职业/真实敌对双客户端验证。

MC空间/玩法选择：源单位/格2；五子弹、8格探测、80tick子弹寿命、最高0.5格/tick追踪、部署环0.25格及表面0.4/向上0.3格偏移均为MC适配。source_run2新增无目标悬停/实际目标进入后再追踪，不能把旧通用seeker一直飞行/落地当作已覆盖这一分支。

画面和体量独立检查：已查看run5 idle实际年龄40附近五个小雷体/亮点和连续地面光，雷体明显小于一格，亮光覆盖周边数格；run8侧面与玩家、方块、敌人同框，实际field年龄2/6tick可见分裂后的亮点朝敌人推进及扩散尾。保留原颜色/数量曲线/材质/空间，不据光晕直接改伤害，也不把光斑当雷体外轮廓。run5 ground/cover/idle/acquire/cancel/death的quiet20帧879/2068/3221/4311/4688/5018，run7 live_cancel/live_death的249/564，run8 ground/side的1098/2350均已实际查看，无虫群模型、亮点或扩散残留。图中目标继续受既有灼烧影响与技能自身清场区分。

证据目录均在`build/solar-grenade-full-client/caster/swarm-development-diagnostic/`：`20261016-swarm-run5-suite/`、`20261016-swarm-run7-live-cleanup/`、`20261016-swarm-run8-final-views/`。`timeline.jsonl`有真实动作/接触年龄、相机及付费流程；排队标签不是截图实际年龄。run6的contact_age_0/8实为31/41tick，不能作为接触瞬时图；run8真正field年龄2/6tick为side_inward_bin_5_frame_1365与side_inward_bin_12_frame_1367。文件名中的inward是沿用诊断命名，不代表虫群向内收束。run6 side动作年龄2tick仍是切侧面前的FP图，不当成TP动作；run5 cover实际TP投出与run8侧面回落分开看。

失败/失效范围：首次编译遗漏graph读取的IOException边界，改为安装时缓存；run1主视图装载误要求未选stage9材质；run2漏允许已证明着色器未读的物理slot3传输占位；run3测试误把cpuTags中的粒子ID当程序ID。均不计完成。run4四项通过时尚无无目标待机，不能替代run5；source_run1及其MC寿命进度桥保留历史但正常包排除。当前导出/stager、资源清单、运行绑定与测试预期已同步；source_run2与既有七份catalog由stager精确复核。

## 2026-10-16 虫群正常包（当前交付，开发检查）

[build/libs/destiny2mod-1.0.0.jar](E:/destiny2mod-template-1.21.10/build/libs/destiny2mod-1.0.0.jar)，**1323610680字节**，SHA256=**fcd89e54506a3b690606326338284786f117e9c9f3b525917d5b636889d56992**。未启用gameTests的正常`jar`任务明确成功后才检查ZIP。`build/check-solar-feedback-production.py`与`build/solar-feedback-production-check.json`核对1631项catalog资源引用及23项JSON内部依赖共1654项长度/SHA/本地字节一致；3191个生产class的集合及字节匹配当前编译输出。虫群126自有文件全部由catalog/传递引用覆盖，测试类/测试资源与退役source_run1没有入包。stager的`--revision 2 --verify-current`通过，既有七份catalog均保持；正常JAR内燃烧/融合宽度经`javap -constants`核对仍均1.0f。未安装外部启动器，未录像。打包和开发检查不代表用户视觉验收。

## 2026-10-16 前次决定：治疗通过，保持source_run4，推进绊雷

用户明确确认“治疗手雷视觉验收通过，保持当前基线，开始下一项”。治疗1841016428的`healing_full/source_run4`据此记为**用户已验收当前视觉**；保持当前MC流程、原资源及动作。其catalog SHA256为`9daf9a309bd194cb6d97d092a28b8e97292507368bafe8147d479ddfc51a188a`。原图表实时输入生产者仍按下表保留未知，视觉验收不改变原语义证据。

本轮选择绊雷手雷Tripmine Grenade **2946990961**：开始时已有MC贴附/警戒/伤害，完整原呈现未接线；直接施放C38F64/C38F69、飞行C2E136→C38F6C及实际2AA1 C2E130有现成来源。现已完成下表所列实现与开发检查；碰撞后继、部署姿态和激光选择均按实际读取链核对，没有用owner第二pattern C2E149的存在代替碰撞语义。一次聚焦绊雷，既有六项已接受基线保持。

绊雷绑定复核时同步纠正治疗旧文字的一处定位错误：95B0的第三字段是95AF行的绝对互引，不能把该值加回接口偏移。旧“7927→C3B828”结论失效，正确归属为978DAC9D；下方治疗阶段表已改。当前治疗导出初值参数仅按原图表的真实channel index与+50模板数组读取，没有使用这条错误绑定；资源清单、装包、运行输入和run12/13测试预期均未依赖C3B828推导，已验收catalog字节保持，不据此修改画面。

## 2026-10-16 绊雷阶段表（source_run4，开发检查完成，用户视觉验收暂不通过、原因待反馈）

当前绊雷2946990961独立资源为`tripmine_full/source_run4`，catalog SHA256=`38131672e5263ff4b7e4d3f60d5dd37d290d12908f655b733528a3e6e75b2666`。原数据在`E:/A2/tripmine_source_20261016_run1/`。124文件、55新增材质阶段、8新增CPU、10新增粒子仅说明装包范围，不代表视觉验收。原引用/图表/访问器BIN和实际读取指令随`tripmine_source_contract`装包；六项已接受catalog保持。以下围绕同一次真实付费cast。

| 同次施放阶段 | 实际资源与接线 | 当前开发证据/保留边界 |
|---|---|---|
| 动作、挂点、投出 | C2E12D→C38F64/C38F69；正常付费C2S、PlayerAnimator、FP/TP实际手臂挂点 | 已提取、装包、接线、实机检查。run15 ground实际动作年龄3/9tick截图可见FP抬手和前投，wall年龄6tick可见TP动作；沿用已接受动作，没有改源动画 |
| 真实飞行弹体/雷体 | C2E136→C38F6C，C44B2A/C44B35原CPU/材质，原模型C44B17完整缓冲 | 已接入实弹位置/速度。C44B2A实际geometry2、5行及描述符6/28/29/37，逐一核对C44B29真实t2读取后复用C35D7C布局。原Work5 C37232实际additional[7]=0选择C3722D，不把五项材料清单当五层。模型读取真实载体姿态，不误读粒子路由0 |
| 碰撞与贴附 | 实际2AA1 C2E130+240/+248→C2E139→C38F73 | 同服务器碰撞点/法线，原弹体rest保留到触发/结束。C38F73只有Work0/75/29，没有可见粒子，不能称它是爆炸主体。run15服务器检查真实驻留弹体存在、身份/坐标匹配 |
| 已武装、警戒束与循环 | 服务器真实ARMED7到达后，MC调用所选C38F6B(2A17)的C3C429→C44B8B呈现；DETONATION6/结束停止该scope，允许原尾段 | 已接线/正常付费验证。原2D4B方法4=1812E80确实读取定义+148/+150并调用635870创建一次，原+158=0；**原方法4的调用事件仍未知，MC已武装事件是明确适配**。警戒时长由实际服务器profile写入packet，客户端不另造引信。原循环时钟/光束材质/粒子数量保持 |
| 真正触发爆发 | 同一C2E130定义+1B8/+1C0→C3C3FA→C44B68，接MC实际伤害事件 | 实际BDE0F7/BDE106读取及后续创建路径已核对。run15 ground/wall实际触发、服务器伤害边界及原束域/flare/点光/屏幕尾已检查；原调度事件生产者未恢复，不冒充原引爆运行时 |
| 姿态、材质和选择 | MC载体+X指向支撑面内侧；源kind10/11路由再将锥束转向外。原C32C7E G-buffer、C32C7A透明、C3A560深度通道；flare按实际phase/resource分配 | run11仅开发的恒色像素隔离显示锥体在墙后，推翻“资源缺失/应放大”的旧判断；run12恢复原材质后束线向墙外展开。撤销临时模型后沿位移，未改源颜色/大小/数量。C3A560只有Vertex，MC覆盖取C32C7E真实编码法线非零；已有太阳遮罩路径保持原行为 |
| 查看者条件 | C44B8B group4/8通过真实E729范围谓词选择Work8/C44B86；MC供给查看者与施放者关系 | owner/ally=1不启动该敌对提示层，关系0才启动。run13显式敌对输入开发检查看见红色警示域；**没有做真实敌对双客户端验证**。正常run15未开敌对输入、恒色像素或源探针开关。C2E149副pattern保留未选中，没有按存在就启动 |
| 正常/异常结束 | CAST0/RELEASE1/FIELD2/ARMED7/DETONATION6/CAST_END3/NATURAL_STOP5/STOP4均关联同cast；自然保留源尾，取消/死亡立即同cast清理 | run15 ground/wall/timeout/cancel/death/expiry六项均真实付费、服务器检查PASS和actual_flow_complete；timeout无引爆，取消/死亡无引爆，死亡实际重生返回；未碰撞弹体寿命结束只清理，不制造悬空mine。六项quiet20画面均已查看，无绊雷模型/束线/flare残留 |

MC参数明确为既有12tick警戒、400tick驻留、4格查询/伤害半径、12HP与40灼烧，源单位/格2，均是MC接口/玩法选择，不称原作数值。视觉体量和命中分别检查：run15 wall同框有施法者、方块、敌人及原扇束；雷体细长且小于一格，束域跨过数格。2格前方敌人实际受伤，墙后与5格外敌人保持100HP。源警示/爆发束的投影及泛光可延伸到伤害边界外；没有据此扩大伤害，也不将“看见束线”称为必然命中或声称视觉与命中边界完全相同。当前保持源空间，不据截图擅改体量，留给用户视觉验收。

输入边界：C38F6D的1AA7B881是channel14的原常量1，已核对无父输入。C4173DA8实际C3A88A→2DCC selector13/BDE240，读取快照314/318之比；31786B3A实际C3A88B→selector14/BD2740，读取同一314>0。**原写入者及业务含义仍未知**，不直接称原作引信。MC按实际服务器警戒时长成对提供剩余比例/正值状态，真实ARMED后归零。C44B7B单独读取host4经wander驱动UV.xy，只有该原CPU SHA允许MC实时纹理动画时钟，原host4生产者未知。FCE/1AAC/FF仍是明确MC阶段接口，不补记原宿主语义已恢复。未提供的键继续报错，没有统一未知补零。

完整开发证据：`build/solar-grenade-full-client/caster/tripmine-development-diagnostic/20261016-tripmine-run15-final-suite/`。ground/wall/timeout/cancel/death/expiry的quiet20帧分别为625/1321/4003/4379/4733/5356，均已查看。`timeline.jsonl`记录实际动作、释放、接触年龄和相机；截图排队名称不是实际年龄。run15 ground的cast_tick_6实际动作年龄9tick，不能当成投出前截图。scope自然退役和强制终止均检查实际弹体不存在；伤害后的既有灼烧状态与技能自身VFX清场区分。

失败/失效范围：run1把原深度通道误要求Pixel；run2缺图表常量；run3已供常量但漏基础材质对象输入；run4残留治疗flare资源ID；run5仅完成旧ground流程，不能代表警戒完成；run6缺UV host4，run7缺父输入3178；run8～10运行计数虽成立，但不能证明束线朝向/可见。run11恒色像素只用于开发隔离，不能作原材质观感；其结果定位了反向MC载体。run12纠正载体后恢复原材质；run13只做敌对输入分支开发检查；run14旧协议五项通过，run15进一步验证服务器警戒时长字段和未碰撞到期。上述纠正已同步到源导出/stager、资源清单、正常装包排除、运行绑定和测试预期。source_run1～3保留开发历史、正常包仅选择source_run4。

## 2026-10-16 绊雷正常包与共用绘制代码兼容回归（开发检查）

绊雷阶段当时的正常包为[build/libs/destiny2mod-1.0.0.jar](E:/destiny2mod-template-1.21.10/build/libs/destiny2mod-1.0.0.jar)，**1322988133字节**，SHA256=**6ef20970cc68be541519f189866414e17f39815d7a4078a20caca76ce291ad87**；该路径当前已更新为上方虫群交付，不再是此历史哈希。绊雷当时未启用gameTests构建，`build/tripmine-final-jar.log`明确`BUILD SUCCESSFUL`后才核对实际ZIP。检查当时1514项catalog资源引用、15项JSON内部依赖共1529项长度/SHA/本地字节一致；3170个生产class集合及字节匹配当时编译输出。绊雷124个自有文件均有引用，旧source_run1～3与测试类/测试资源没有入包。六项已接受catalog不变，当时正常JAR经`javap -constants`核对燃烧/融合宽度仍均1.0f。未安装外部启动器。

兼容回归仅针对绊雷修改的共用模型/材质绘制路径，不撤销已有验收，不要求用户重验治疗或烈日。治疗run14单次正常付费ground完成，已查看接触实际年龄10tick、驻留实际年龄71tick和退役后quiet20画面；扩散/驻留球可见，退役后无球/扩散残留。证据目录为`build/solar-grenade-full-client/caster/healing-development-diagnostic/20261016-healing-run14-tripmine-regression/ground/`。

烈日首次回归启动漏传单客户端诊断开关，走默认双客户端同步，停在`remoteReady`门槛，**没有发出AbilityRequestPacket**；超时仅说明该次诊断启动方式错误，不能据此判渲染失败。随后以`-PsolarGrenadeDiagnostic -PsolarGrenadeNormalRuntime`重跑，诊断驱动开启、运行材质诊断替换关闭，正常付费fp完整施放和清理通过。证据目录为`build/solar-grenade-full-client/caster/solar-grenade-development-diagnostic/20261016-solar-run72-tripmine-regression/`；已查看field20/60与quiet20画面，原投影/粒子可见，清场无残留。近侧旧测试村民遮住部分主体，不能用该正面视角推翻源资源或用户观感验收；没有据此调整烈日。兼容回归到此结束，不新增已接受技能视觉验收范围。

## 2026-10-16 前次决定：烈焰通过，燃烧/融合不采用4倍宽度

用户明确决定“燃烧、融合不采用4倍宽度，烈焰先验收通过。开始下一项”。烈焰2202441959当前source_run3据此记为**用户已验收当前视觉**，保持收束响应、动作与现有玩法。燃烧/融合的C32085显示宽度恢复1倍原宽度；4倍方案及对应画面仅保留为开发历史，不再作为当前采用方案。此决定不代表原宿主未知输入已解析，也不把火星具体缺口补记为用户已验收。

本轮选治疗手雷Healing Grenade **1841016428**，原因是已有付费投掷/治疗玩法与直接资源链，完整施放呈现此前未接线。本轮实现和当前检查见下表；不从owner第二pattern A5A889推定其是碰撞后继。

## 2026-10-16 治疗手雷当前阶段表（source_run4，用户已验收当前视觉）

当前代码与正常资源入口为`healing_full/source_run4/catalog.json`，SHA256=`9daf9a309bd194cb6d97d092a28b8e97292507368bafe8147d479ddfc51a188a`。源链保存在`E:/A2/healing_source_20261016_run1/`。以下围绕同一付费cast的阶段记录，不把提取、装包或绘制计数当作视觉验收。

| 同次施放阶段 | 实际选择与接线 | 当前开发证据/边界 |
|---|---|---|
| 动作、手持、投出 | C31032→C3B8F4/F5；沿用真实付费C2S、PlayerAnimator及FP/TP手臂挂点 | 已提取、装包、接线、实机检查；保留已接受动作。run12 cover动作年龄2/7tick可见TP动作，run13补FP与侧面 |
| 真实飞行弹体 | A5A7F8→C35DA3；MC实弹位置、速度、投出时间驱动 | 已接线/实机检查，不用离线identity代替世界姿态。C35D7C/D8B/D9B的段式顶点布局逐一核对实际VS t2读取与CPU描述符6/28/29/37；新MC条带仅在C35D85 bank1[5].xy、C35D95 bank1[3].xy提供明确的初始相位0，原分配器初相位未知 |
| 碰撞与治疗扩散 | 实际2AA1 A5A7C3+240/+248→A5A80E→C35DBA；读取者BE6700/BE6706及模式字节+231=1已核对 | 真实MC接触供给位置/法线，原粒子、点光、屏幕曲线接入；友军直击也实际供给反向扫掠法线。run12已核对初次治疗、敌人不受治疗/伤害、墙后及范围外不治疗 |
| 驻留拾取球 | C35DBA Work16索引1/2分别选择A5ADA1/A5AD11，共用C35E52/E53可见序列；MC实际field创建该共同呈现 | 原工厂选择输入D836BCB6/94A4817B的生产者仍未知；仅移除对应纯工厂子组1/4，未补零选分支。两项Work16均kind2、route0=父碰撞姿态、零位移/identity局部旋转/单位尺度；球体继承该姿态。C35E52 Work10经D86D48→D8CC8E的原短效也已接线，其route3=owner及无运动变换已校验 |
| 材质与原资源 | 原球材质C35E44真实静态t0=C3A6E0 Cube；原两元素Work39=A5AD0A；屏幕+2C/+30真实LUT | Cube由材质声明选择，未按array长度猜语义；保留六面/全部原mip与原材质。未采用MC场景Cube或中性替代图。LUT C369F5/D8DB74实际导出装包；它们不在材质静态纹理清单里。当前新增81 shader stages/23 CPU/25粒子/10纹理，185文件；数量不代表语义恢复完成 |
| 拾取、恢复、结束 | 初次治疗与实际近身拾取分开；服务器PICKUP6携带真实recipient；正常完成NATURAL_STOP5允许原尾段，取消/死亡STOP4同cast清理 | run12 ground/cover/ally/pickup/cancel/death全程付费；直击和主动拾取均实际获得Regen并清理实弹。已修正“拾取成功误发强制取消”导致直击落地效果被瞬时清除的问题；run10失败不能作通过证据 |
| 条件输入/未选扩展 | 414428AF由MC球体elapsed/8s提供；E729为实际查看者关系；CEC994兄弟工厂不自动开启 | scope3的00130D2C/7927E1BE、scope4的3557489A仅逐项复制原图表C35E55/D8E2FF的确切创建初值，附原BIN与偏移/位记录，**实时输入生产者未恢复、运行时写入未提供**。后续按95B0/95AF绝对互引及属性表序号复核：C35E5C/C35DFE+800→C3B828→4322 selector4实际属于978DAC9D，并非7927；7927仍为父输入，00130实际接C35DFB+19A0→C3A668，不能将字段序号或相对偏移凑成绑定语义；缺少的其他键照常报错，没有通用未知补零 |

MC玩法明确采用：初次治疗半径3格、4HP；拾取半径1.25格、Regen80tick；可拾取球驻留160tick。源单位/格2也是MC空间选择，不能称原作数值。视觉体量与玩法分别检查：run13 side同框施法者、敌人和方块，驻留球主体小于一格、约同深度敌人半个身宽；短时扩散覆盖周边数格，原flare的屏幕光斑不当成额外命中实体。接触年龄10tick的扩散、60/150tick驻留、160tick消退及361tick清场画面已逐张查看。未根据静帧擅自放大或改原颜色/速度/数量，也不据开发观察代用户通过视觉验收。

当前完整开发证据：`build/solar-grenade-full-client/caster/healing-development-diagnostic/20261016-healing-run12-suite/`和`20261016-healing-run13-views/`。每项`timeline.jsonl`记录真实动作/释放/接触年龄与实际相机；截图排队标签不等于实际年龄。run12六项quiet20帧1270/2729/3542/4745/5122/5469均已查看，无残留；死亡有实际重生返回回执。run13先ground暖机再side，避免首轮着色器准备跳过瞬时阶段；第一轮正面视角被敌人身体挡住，不能据此判球体资源缺失。仅将诊断敌人移到轴线侧边，并避开遮挡墙，技能数值与资源不因此调整。未新增三职业/敌对双客户端覆盖。

失败与失效范围：run1遗漏点光Compute注册；run2/6暴露两种条带初始相位未提供；run3遗漏t2布局、run4遗漏模型读取映射；run5遗漏屏幕动态LUT；run7严格命名输入检查停止；run8遗漏Healing帧回执开关而无PNG/主体计数；run10拾取误作取消；run11诊断敌人和墙重叠导致目标死亡。均不计全流程通过。对应导出、LUT/模型/光照绑定、装包检查和测试预期已同步修正。早期materials_run1导出未传SharedTextureDirectory，不能把空静态纹理清单当成无纹理；错误的MC环境Cube设想已删除。source_run1～3保留失败/中间快照并从正常包排除；当前`stage_healing_mc_assets.py --verify-current`实际复核185文件字节及五份既有基线catalog不变。

## 2026-10-16 治疗验收基线正常包与当时回归

[build/libs/destiny2mod-1.0.0.jar](E:/destiny2mod-template-1.21.10/build/libs/destiny2mod-1.0.0.jar)，**1322368712字节**，SHA256=**40f8dd464ad3fb2f10d796e326f1aa3dee8958dd4837d5ed178e579c533dabcc**。正常`jar`构建未启用gameTests，Gradle明确成功后才打开ZIP。实际核对1398项catalog直接资源引用与8项JSON内部依赖（含两份Healing原图表BIN），合计1406项；长度、SHA及本地字节一致。Healing目录185个实际文件全部能由catalog及传递引用覆盖；3147个生产class及其完整集合与当前编译输出一致。测试类/测试模板与退役快照未入包。检查脚本/结果为`build/check-solar-feedback-production.py`、`build/solar-feedback-production-check.json`。未安装外部启动器。

燃烧/融合C32085宽度实际写入路径为ParticleCollector的`mc:solar_spark_width`→MaterialGl的`McSolarSparkWidth`→C30521顶点v3.z；当前正常JAR经`javap -constants`核对两项常量均为**1.0f**。旧4倍包0663…不是当前交付。

共有Work39元素数接法和Cube状态保护另以烈焰`20261016-firebolt-run16-healing-regression/ground`进行一次真实付费回归：真实投出、主弹体、接触、三目标伤害、原收束birth/update/raster及source_tail_retired通过；接触年龄2/6/14tick与quiet20帧695已查看。此为开发回归，用户对source_run3的既有验收保持。run15曾让旧Healing诊断敌人进入实际eligible并抢占三目标名额，损坏了夹具的固定目标预期；已将夹具清场覆盖Healing标记的Mob后重跑，没有改烈焰技能来迁就测试。所有开发客户端均已退出。

原Work6/75等宿主接口仍由既有MC流程承接或保留时钟，不声称移植了原音频/通用事件运行时。未恢复的实时原输入继续按上表保留未知；包、编译及本轮诊断均不能替代治疗手雷的用户视觉验收。

## 2026-10-16 此前用户纠正（由顶部最新决定更新）

用户最新反馈：燃烧缺少飞溅火星；融合飞溅火星不明显或偏小；**烈焰视觉验收未通过，未看到从外向内收的粒子束**。此前燃烧、融合主画面的验收记录保留，但不能覆盖这次提出的具体缺口。烈日12、铝热8保持。本轮先修正烈焰2202441959，再逐项检查燃烧和融合；原图只作缺失阶段/形态的查找线索，不能从静帧推定速度、半径或随意放大/改色。

上一版已验证的付费、动作、碰撞、锁定子弹体、伤害和清理证据仍有效；**自身飞行Work2..4沿MC向外子弹体的细条带，不是从外向内收束的主体，不能称烈焰复刻已完成**。本轮已定位并接入下述C358DA收束响应；原事件生产者、独立子光束选择与部分父输入仍未知。以下旧“待验收”现更新为用户明确未通过，当前修复需用户重验。

## 2026-10-16 烈焰收束主体修复（历史开发记录；source_run3现已由用户验收）

确认上一版不是单纯亮度/大小问题：只沿2AA1的+240/+248追碰撞，漏掉同组件+300的嵌套响应。准确边为C2FCAB定义+300→29CC group0/C491D853→29CF action1/54E0F3BF→29FC terminal14/29D3→C2FCFB→C358DA；实际原分派BDEB02在BDEB21调用BD46B0，源码与偏移检查见`E:/A2/firebolt_source_20261016_run1/stage2/response_edge.json`。原group key的事件生产者仍未知；MC将真实碰撞事件接到该响应，不冒充原事件宿主已经移植。C2FD1F是分开的payload，未从存在直接启用。

| 同次施放阶段 | 当前资源/输入 | 实现与开发证据 |
|---|---|---|
| 动作、投出、真实弹体 | 原C34BE9/EA、C358AA | 保留付费C2S、FP/TP手臂与PlayerAnimator；run14已查看FP抬手/前投、TP投掷 |
| 碰撞与主响应 | 原C358B1等待消息与新接C358DA并行；kind13外部姿态由真实MC接触帧提供 | 不消费离线identity作世界位置；新增11个直接粒子Work及原点光/屏幕/三元素flare。427输入明确为MC活动响应，原父生产者未恢复 |
| 外圈向内收束 | C358C6→C358BF，原C358C0/C1/C2 Compute→C358C3栅格 | 原birth在半径8源单位圆周出生，update保留向心加速度100、切向项、阻尼和寿命；没有改成逆飞MC子弹体，也未按截图改原大小/颜色/数量。单位/格2仍为MC选择，初始半径约4格 |
| 目标与命中 | 原MC最多三目标、6格查询、真实定向子弹体 | 保留已有玩法；run14遮挡/范围外目标满血、可见选中目标受伤，高抛落地单独检查；不把4格可见外圈当6格目标查询边界 |
| 尾、自然结束、取消/死亡 | 响应依原Work时钟结束；主弹体/子弹体自然结束后允许响应屏幕/粒子尾完成；强制终止仍同cast清除 | run13 ground/side与run14 ground/cover/air均source_tail_retired；run14 cancel/death均terminal_packet且无SCAN/BURST。服务端检查实际主/子弹体已不存在；终态PNG已实际查看 |

主观测同一施放run13 side，owner8/cast17179869188，FIELD50355。帧823/825/827/829的实际接触年龄为2/6/10/14tick，源响应年龄约0.133/0.333/0.533/0.717秒；已实际查看外圈逐渐缩向落点并消退，施法者、方块、敌人在同框中。半径约4格、直径约8格为当前MC空间映射，画面从人物数倍宽的外圈缩到中心；没有据此宣布体量符合原作。run13 ground/side quiet20帧565/1362、run14 ground/cover/air/cancel/death quiet20帧605/1365/2393/2739/3062均实际查看。run14 air是高抛后的远处落地，不称空中引爆。

当前Firebolt源集`firebolt_full/source_run3/catalog.json` SHA256=`6e0398a7b4cd673bf5cd1a81e53ec774bac48eb0daa42d9250469a183a3869d4`，28 shader stages、9 CPU、9新增粒子定义、3纹理均保留原mip，并复用已有共有资源；本序列总11粒子不等于9新增文件。源CPU/材质/运动与MC事件桥界限分开。烈日12/铝热8/融合2/燃烧1 catalog哈希复核保持。下文source_run1包是历史，不能用它声称已包含本次修复；当前source_run3已进入下述最终正常包并核对。

失败范围：run11在准入时缺C2FCCF点光材质，0次施放，source_run2保留为失败快照；已补原Raster/Compute并增加点光/flare依赖装包前检查。run12真实到碰撞后在额外物理姿态槽2的严格检查停止；实际C358C0读取CB10[0]/[1]、C358C1读取[0]、C358C2不读CB9/10。现只在这组准确源码仍证明未读时允许该槽运输填充，不创造姿态，不套用数组长度推断语义。run13/14才是当前完整开发证据。初次编译将FloatMath传给OriginalMath类型失败，修正后已由实机使用当前生产类；失败不算通过。用户对烈焰的上一版未通过结论保留，当前等待用户重验，不自动改成视觉通过。

## 2026-10-16 燃烧与融合火星修正（历史4倍开发方案，当前已撤回至1倍）

燃烧2581086849的实际爆炸链是A5BA37→C378C2 **Work4**，融合1013086087是C2F973→C3CABF **Work6**；两者实际选择同一火星C32085→CPU C30525→birth A5AE06/update A5AE03/prepare C32083→raster C30521。不是从共有清单推定缺资源，也未把烈焰嵌套响应复制给这两项。局部核对其2AA1+300，没有发现可据以开启相同响应的直接证据。

燃烧run6/7正常付费后，GPU准备输出的实际位置、颜色、宽度均非零；C30521的实际VS/PS常量与曝光入口正常，GL样本查询也证明该层已贡献像素。C32083写准备记录row3.z，C30521顶点程序实际消费它作条带宽度及其原覆盖响应；当前源单位/格2映射下，多数火星初期宽度不足一像素。由此撤回“画面没有明显火星即缺失火星资源”的解释；计数/GL样本仅定位问题，不能作为视觉验收。

当前`NativeSolarSparkPresentation`仅对**燃烧/融合实际选中C32085**在原VS入口前施加显示宽度**4倍**，其他技能/粒子保持1。此数值是MC可见度适配，不是原作值；原出生数量曲线、速度、轨迹、寿命、颜色、长度及所有源文件不改。两份catalog哈希保持不等于最终画面没改。已接受的爆炸主层与动作保留，新增改变限于用户点出的飞溅火星。

燃烧同次施放代表：`20261016-incendiary-run8-spark-width/side`。实际查看爆炸年龄5/6tick的`spark_age_bin_11_frame_866`/`spark_age_bin_14_frame_867`（文件标签不作年龄），核心外有清楚的亮色散射火星，与完整人物、方块、敌人同框，单颗仍远小于人物；爆炸主体尺寸未放大。quiet20_frame1213已查看，尾段无残留。原始宽度的run6侧面图和run7实际读取/样本是修正前证据，不冒充修后画面。

燃烧最终完整开发流程为`20261016-incendiary-run9-spark-full`，ground/cover/air/cancel/death均为真实付费C2S。保留真实手臂、飞行/反弹、释放后40tick引信、原爆炸时钟；前三项source_tail_retired，取消/死亡terminal_packet且没有BURST。中心目标1008.85986/1024、范围外/墙后满血；空中例另核对实际高爆点与零反弹。五个quiet20帧438/1168/1953/2305/2650已逐张查看，终态视角对准实际消失位置。3.5格玩法范围未改，散射火星不能逐像素定义伤害边界。

融合侧面当前付费例为`20261016-fusion-run12-sparks/side`，owner6/cast17179869188，真实BURST53484。连续帧970/971/972/974的实际爆炸年龄2/4/6/9tick，镜头约(-8,82.2025,2.7441)，yaw=-90/pitch=14.4；已查看散射火星位于原爆炸外层与中心火焰之外，人物、方块、敌人同框，未扩大爆炸主层。quiet20_frame1759已查看，尾段排空。side使用同一正常fusion_ground服务端场景，仅提供侧面观察相机，不修改技能输入或原时钟。

融合最终完整开发流程为`20261016-fusion-run13-spark-full`，ground/entity/wall/cancel/death五类真实付费均完成。保留18tick粘附引信、11tick提前启动原0.4+0.1秒等待；移动目标在接触后平移/转向，实际爆点(1.76851,81.38962,6.13231)，两名近目标1006.5398/1024，范围外满血；墙后目标处于2.5格范围内仍满血。ground FP抬手190/前投192、entity真实粘附1173（实际接触15tick）与爆炸火星1178（实际爆炸6tick）、wall贴墙爆炸2230（实际2tick）均已查看。前三项自然source_tail_retired；取消/死亡均terminal_packet、无PREPARE/BURST，死亡有重生返回原场地回执。五个quiet20帧903/1956/3060/3420/3748逐张查看，无残留。原2.5格玩法边界不变，视觉火星散射与伤害半径分别核对。

观察相机另纠正：Incendiary/Fusion呈现的第一人称判断现在同时核对实际camera entity就是施法者。旁观相机不再因本地玩家仍是owner而错误沿用FP距离/挂点；正常自己施放的FP选择保留。测试夹具清除已知旧诊断目标，避免之前烈焰等场景的重叠木偶影响目标/深度；仅限隔离开发世界。

## 2026-10-16 此前修复历史包（含4倍火星，不含本轮治疗；不作为当前交付）

`build/libs/destiny2mod-1.0.0.jar`，**1321010100字节**，SHA256=**0663b6753e5e7eb5d1b9887ef865a9fd5cac89b4b9f1fb0f0c56c46687ee7fec**。未启用gameTests。最终Gradle明确成功后，实际ZIP逐项检查1216项资源引用（818+172+144+15+67）的长度/SHA/本地字节，并对比3125个MOD生产class及完整class集合；仅保留固定的Solar12/Thermite8/Fusion2/Incendiary1/Firebolt3，不含测试类/测试模板/退役快照。功能检查脚本`build/check-solar-feedback-production.py`与结果`build/solar-feedback-production-check.json`可复查。未覆盖外部启动器。

旧C3589B单层绑定仍实际退役；其说明已去除过期source_run1指向，改为指向独立固定的完整Firebolt catalog。旧导出器仍拒绝在完整技能已准入时install，注册、事件入口和既存Birth回收三处排除保持。首次归档检查把目录占位和材质来源元数据误算作退役payload/活动绑定，已改为检查实际文件和`bindings`数组；另一次校验提前读取仍在写入的JAR，BadZipFile不算装包失败或成功证据。上述最终检查在构建结束后独立运行，退出码0。三个技能的真实付费全阶段、当前实际画面与生命周期记录是开发证据，不替用户宣布视觉验收通过；未知原宿主事件/输入生产者仍按上文保留未知。

## 2026-10-16 此前用户验收（具体火星缺口以上述最新纠正为准）

用户随后确认燃烧手雷 `2581086849`（`incendiary_full/source_run1`）当前视觉验收通过；保持该基线。此前用户明确确认“融合和铝热的视觉画面验收通过”。当前融合 `1013086087`（`fusion_full/source_run2`）与铝热 `3969294337`（`thermite_full/source_run8`，12格行程、烟RGBA权重0.25）据此记为**用户已验收当前视觉画面**，与已验收烈日 `source_run12` 一起保持基线。下文“待用户验收/尚未验收”保留为当时状态，现由本条取代；原宿主未知语义与MC参数来源不因视觉验收而改写。

## 2026-10-16 烈焰初版记录（source_run1历史；当前修复为顶部source_run3）

选择原因：当前正常付费入口和三目标伤害已有，但旧呈现只发布C3589B单层，尚未承接原主序列与真实光束运动。直接施放C2FCA5→C34BE9/C34BEA；primary C2FCC0→C358AA；2AA1 C2FCAB的实际+240/+248读取指向C2FCC2→C358B1，mode0。四项已验收源集保持。来源`E:/A2/firebolt_source_20261016_run1`。

| 同次施放阶段 | 资源选择与来源 | MC接入/缺口类别 | 开发验证 |
|---|---|---|---|
| 付费/动作/抬手 | C34BE9/C34BEA；3C7695DB未知分支与72AC数值门控保留 | 保留真实FP/TP动作；基础MC不主动启用未知门控分支；原输入生产者未解析 | run5正常付费FP、run10 TP动作；PlayerAnimator实际在场，已查看抬臂/前投/收招。当前仍是泰坦诊断，未新增三职业/敌对双客户端覆盖 |
| 投出/真实弹体 | C358AA的原Work4/33和姿态路由 | 同cast实体，原粒子/原材质/原曲线，单位/格2为MC选择 | 已提取/转换/装包/接线/实机开发验证。主例run5 ground为owner8/cast8589934594，release47893、FIELD47895；真实主弹体先飞行后保留落点 |
| 碰撞/扫描 | C358B1原Work0 delay0.4秒随后Work75消息61F76DE3 | 真正扫掠碰撞，保留落点实体；MC显式延后8tick查询最多3个6格内可见敌人；原消息宿主接收者仍未知，MC8tick并非原生宿主闭合证明 | 主例FIELD47895、SCAN/BURST47903；8tick前目标满血。旧碰撞即删除/瞬时三目标伤害已退出本技能。8tick仍为MC参数，不把Work75原宿主称已实现 |
| 发射/命中 | 本技能原C358AA Work2..4飞行层，未定位独立原生bolt-prefab选择者 | MC真实独立定向子弹体，速度0.75格/tick、最大12tick，逐段墙体碰撞；自身原飞行层布置在其上属明确MC适配，不称原prefab条件已恢复 | run5 ground三目标受伤、第四个范围内和范围外均满血；run10墙后目标满血，另三个可见目标受伤。服务器1项回归验证移动锁定、近敌不抢占、发射后新增墙体拦截及clear。run9侧面客户端FIELD年龄8/9/11tick连续图，实际看到细橙条与目标亮点；不将条带记录/绘制数作画面结论 |
| 输入与条件 | C31474读取31786B3A；wrapper2640→C2FCAB+1048→C3A88B→2DCC方法14/BD2740，实际检查首目标存在及其scalar104>0 | 撤回最初“活动actor强度”的解释；MC现用实际非空目标查询结果，原scalar104生产者及语义仍未知。1AACA139同样不再改称碰撞；72AC/D216是明确的MC中性父输入，不称原生产者已恢复。C2FD22候选未从存在即启用 | 实际读取指令及准确源引用见stage1/selected_target_predicate.json；原宿主输入仍字段未解析/运行输入未提供。基础MC路线已开发验证 |
| 结束/中断 | 同cast消息、原Work停止与源尾寿命分开 | 自然回收落点与子弹体；选择/死亡清除真实实体和全部出生，保留受控自然尾，终止立即清除 | run5三类自然结束source_tail_retired；run10取消、死亡均terminal_packet、无SCAN/BURST，真实选择/死亡回执齐全。死亡重生返回原场地；终态镜头对准弹体消失前真实位置，服务端另检查主/子实体均不存在；quiet20已实际查看 |

旧“C3589B就是落点爆炸层”的发布映射撤回：它是primary序列成员，单层归属不能证明阶段。旧sourceImpact事件已退出本技能玩法调用，以免与完整呈现叠加。当前增量catalog=`1046a35ff87f73ef4bb467632abcf89b58c3fce8e407b3e36283905d1a88683d`，新增3CPU/3粒子/6shaderstage/2纹理，所有原mip保留；BC7_SRGB DXGI99与同族BC7共用16字节块，但仍按实际材质SRV的sRGB信息选择GL视图。首次上传准备器拒绝99，失败不算转换通过；补格式支持后的独立run2才用于装包，未重写已验收纹理。

**开发验证与画面边界**：run5覆盖正常落地、遮挡、高抛落地、真实选择取消、死亡/重生；run10以当前代码补验遮挡与终止镜头，均为正常付费C2S，未开启source执行override。已实际查看FP手臂、TP投掷以及run9侧面同框的施法者、方块、敌人、落点小焰和细橙色条带；落点光较小，条带较细，现空间比例为MC选择，不能据此宣布符合原作或用户已验收。末端伤害在真实子弹体扫掠命中后才发生，当前不再落点瞬时群伤。子光束原生prefab选择仍未定位，本轮自身原飞行层沿MC真实子弹体的布置保留为MC适配，**不是已经恢复原作全部分支与宿主语义**。

主例run5 ground的三个近目标最终1015.64014/1024；第四个范围内(0.5,80,6.5)与范围外(0.5,80,10.5)均1024/1024。run10 cover墙后(3.5,80,4.5)处于6格查询范围但保持满血，可见的后排(0.5,80,6.5)有真实锁定子弹体并受伤。run5高抛实际在(0.5,80.025,15.70994408)落地，回扫可命中(0.5,80,10.5)，它不是空中引爆；run4沿用燃烧“air目标都满血”的预期失败，修正的是测试预期，未修改碰撞点或伤害半径以通过测试。

**失败与失效范围**：run1碰撞后因无灯/屏幕实例的C358B1仍查询不存在的route0而崩溃，已仅在有实际辅助实例时查询，run1不计全流程通过。run3 cover暴露后排锁定光束被近敌截走；现本技能子弹体只接受各自已选目标，仍与墙/屏障碰撞，run5/10复验。速度从1.5改为0.75格/tick，是为了在MC网络/渲染帧中承接源条带历史的适配，不是原作值。run6观察相机初稿未初始化历史位置、run7未同步头部朝向，两批侧面图不作体量/光束证据；run8修正后作分层入口，run9预热后连续帧903/904/905才用于实际飞行画面检查，客户端FIELD年龄分别8/9/11tick。不能将排队截图文件名当实际年龄，也不能将CPU距离入口near=-0.1、range约1e-6推广成所有shader都无近距淡出。

服务器`firebolt-gameplay-regression-run2.log`实际执行1项测试并通过；run1 Gradle声明缺换行未运行任何测试，不计通过。run10 cover/cancel/death quiet20_frame734/1066/1390、run5 ground/高抛quiet20_frame461/2393、run9侧面quiet20_frame1499均已实际查看。run10取消前弹体位置约(0.5,86.348,10.381)，死亡前约(0.5,86.253,9.734)，终态镜头仍朝这些位置、重生已回到施放场地，无残留；未仅用低头离开弹体的旧终态图作清理证据。

旧C3589B单层impact映射在当前资源清单标为退役，旧发布器禁止再install覆盖当前完整源集；旧运行器也在注册绑定、事件入口和既存Birth回收处排除已启用的Firebolt完整呈现。旧素材留作来源历史，不重复创建。原Work6音频宿主和Work75接收者未移植，不将这些接口缺口写成新的基础配置分支阻塞。

**历史正常包（不含本次收束/火星修复）**：大小**1320817968**字节，SHA256=**5fe4b04cce9e4d4f9988720290a1aea05e4af28bed711d9c0603631fd7061f66**。当时未启用gameTests；ZIP核对1170项引用（818+172+144+15+21）及3122个MOD生产class，记录`build/firebolt-production-check.json`仅对当时source_run1有效。当前包与核对以顶部最新记录为准；未覆盖外部启动器。

## 2026-10-16 燃烧手雷 2581086849（已接受主画面；最新火星修正待复看）

选择原因：已有付费投掷/延迟伤害及直接原资源链，但旧MC首次碰撞即删除弹体、再等16tick；完整投出后反弹、引信与爆炸尚未承接。本轮只推进这一项，不改已验收的烈日12/铝热8/融合2。直接链为施放`80A5BA1D → C378AB/C378AC`，弹体`80A5BA30 → C378B4`，2AA1组件`A5BA23`的实际+240/+248读取指向`80A5BA37 → C378C2`；owner第二pattern `C39EA2`不自动当作爆炸。新来源在`E:/A2/incendiary_source_20261016_run1`。

| 同次施放阶段 | 已定位原来源与选择 | MC实现与边界 | 当前验证 |
|---|---|---|---|
| 付费/抬手 | C378AB基础分支、C378AC受3C7695DB≥0.5001门控 | 保留已有真实FP/TP动作与PlayerAnimator；基础MC明确选3C=0，不强补未选中的手中强化层 | 正常C2S付费，FP手臂与TP抬臂/前投/收招已实际查看，依赖在场；当前覆盖泰坦，未新增三职业/敌对双客户端验证 |
| 投出/飞行 | C378B4原Work4/33及源时钟，C33CAD/B5/BA实际读取C4173DA8 | 同cast tracked弹体；23项声明粒子中复用21项同版已固定源，新增C378AF/B1及两CPU、四shader、一纹理；首帧真实速度、服务端引信快照供值 | 已提取/转换/装包/接线/实机开发验证；run4实际飞行24/39tick图已查看，服务端传40，MC呈现比例约0.617/0.975，未改源曲线 |
| 碰撞/反弹 | 2AA1定义231=0；不套用融合mode1 | MC扫掠碰撞反射、恢复系数0.55、低速停留；碰撞不引爆、不造成接触伤害。以上为MC适配，不是原物理参数 | run4真实地面/实体/地面三次反弹，40tick前目标保持满血；独立服务器测试另验证真实墙体反射与清除后无晚到伤害 |
| 引信/引爆 | A5BA37→C378C2，原无融合的0.4+0.1秒Work0 | MC引信从真实release计40tick，不在碰撞后重新起表；同一tick发布世界爆点及服务端伤害；半径3.5格沿用MC参数 | 代表施放run4 ground为owner6/cast8589934594：release45670，FIELD/PREPARE/BURST45710；中心受伤/两侧满血，后续灼烧保留 |
| 爆炸/短尾 | C378C2三个直接Work4，前两项0.0001秒、第三项延迟0.033秒；Work4选择C32085原火星 | 复用原C3207C/C32080/C32085，保留一次性出生与原尾期限；当前仅火星增加4倍MC显示宽度，原世界/目标队列由MC接口承接 | 原run4/5流程保留；当前run8实际爆炸5/6tick散射火星已查看，run9五类完整付费流程与终态再验。待用户复看火星 |
| 条件分支/终止 | 原3C/72等生产者未知；Work29嵌套C3BA57实际有42CB类型条件，不能从成员存在推导无条件创建 | 基础MC不选未知手中强化；目标灼烧由既有MC战斗系统承接，不冒充原响应actor。取消/死亡沿实际弹体销毁和同cast终止回收 | 原接口仍为字段未解析/运行输入未提供；MC当前基础路线的真实选择取消、死亡/重生、空中与遮挡均已开发验证；未选中的原扩展未验 |

当前增量`incendiary_full/source_run1/catalog.json` SHA256=`cda56898e5cdcf19ea88275b29e69e1cbab22de8ef4d0ed8aa34fb1b54a19776`。主代码已编译，完整客户端run1通过开发流程；构建与哈希不替代画面。run1的`flight_age_30_frame188`实际已经爆炸后2tick，不能按文件名计为飞行；源单位/格=2为MC选择，爆炸外层已放在全身敌人和地板旁查看，视觉验收仍由用户确认。一次重叠Gradle构建导致测试类缓存打包失败，该失败不计作通过；后续串行运行。

**运行输入纠正**：当前实际读取该输入的粒子为C33CAD→C33CAB、C33CB5→C33CB2、C33CBA→C33CB6。弹体wrapper实际2528行将图C378B7的EB0接口接到A5BA23的1180接口，该接口引用accessor C3A88A、命名C4173DA8。初稿照搬融合的碰撞后计时，导致飞行期间此值恒0；run1～3的这项输入完整性结论无效，既有反弹、40tick伤害与清理证据仍保留。现独立生命周期包从真实payload.fuseTicks传40，客户端用真实release时间计算MC已用时间比例；不改catalog，不把这个MC比例写成已恢复原宿主两个标量的生产者。另已核对McParticleRecords的首次运动写入者：后续帧使用真实姿态差分，首帧现由真实弹体速度换算为源单位/秒提供，固定爆炸世界点才用静止初速度；未改已验收融合的输入。

**最终实机与失效范围**：当前生产代码的落地/遮挡/选择取消/死亡证据为`20261016-incendiary-run4-fuse-input`，空中证据为`20261016-incendiary-run5-air-aim`。run4虽由旧测试器给air流程完成标记，但真实release方向偏离高仰角、弹体落地反弹，不能计为空中验证；已增加真实释放方向、零反弹和爆点高度检查，并在普通旋转包之后发真实付费请求。run5实测零反弹，爆点(0.5,87.70553495,12.93968395)，引信40tick，三个地面目标均满血，已查看爆炸与同视角quiet20。这是测试瞄准/证据守卫修正，不修改技能物理以通过测试。run2原air镜头未对准爆点，原图不支持视觉判断；run3画面仅保留当时未修C417输入的历史证据。

run4 ground/cover的中心目标最终1008.85986/1024，两侧(-4.5/5.5,80,6.5)满血。cover墙后目标(3.5,80,6.5)的实际AABB至爆点最近距约3.465614格，小于3.5格半径，仍1024/1024，确认遮挡而不是仅离开范围。爆炸外层在全身敌人、地板与玩家旁已查看，约数个人形宽度；这是体量观察，不能升级为用户视觉验收，也不把发光外圈的每个像素定义成伤害边界。

run4 ground/cover/cancel/death的quiet20_frame_363/1065/2175/2504均已实际查看，无弹体/光/爆炸残留；取消及死亡没有BURST，均terminal_packet，实际选择/死亡有回执。run5空中quiet20_frame_569已查看。当前完整动作和同次阶段的记录来自真实付费入口，正常Java运行准入，无技能诊断override；开发截图不等于用户签收。服务端`incendiary-gameplay-regression-run2.log`实际运行1项测试并通过，验证墙体扫掠反射、保留弹体及clear后42tick无晚到伤害/灼烧；run1缺测试import的编译失败不计作通过。

**燃烧阶段生产包（历史，已由顶部烈焰包替代）**：正常`jar`未启用gameTests，大小**1320532586**字节，SHA256=**6e28a5aa2bc17f03573be8a79a93cb8eacde5f72ecf0982ec7b2b4770bd20257**。实际ZIP核对1149项资源引用（818+172+144+15）长度/SHA/本地字节、104个相关生产class，均与当前输出一致；只含Solar12/Thermite8/Fusion2/Incendiary1，无测试类/诊断模板/旧快照。前一个燃烧生产包5ecb48c6…在C417输入纠正前，已被当前包替代；下文融合/铝热旧包也属历史。未覆盖外部启动器。三份已验收catalog哈希保持；燃烧当前视觉随后已获用户验收，原宿主未知与MC数值来源继续保留。

## 2026-10-16 融合手雷 1013086087（已接受主画面；最新火星修正待复看）

承接烈日 `source_run12` 与铝热 `source_run8`，两份 catalog 已重新核对 SHA，均与本文最新基线一致。铝热的 12 格、烟 RGBA 0.25 及喷涌回缩时推出火浪保留；未替用户签收其最新观感。本轮只推进融合。

融合现代码已具备粘附/延迟伤害，但此前碰撞即删除弹体并将待爆点改到目标中心。现保留真实待爆弹体，记录实际接触偏移及目标初始朝向，随目标平移/转身，结束与取消销毁。此为 MC 宿主适配，不称原作物理控制器。

选择融合的原因是当前代码已有完整付费/投掷/延迟伤害基础，且直接弹体组件已给出可验证的碰撞后继；实际缺口集中在待爆实体、接触姿态与完整源呈现，能在一个技能内闭合。本表主施放为 run11 的 `owner6/cast8589934594`；贴墙、选择取消、死亡分支由 run10 补充，不把不同施放的层拼成一例。

| 同次施放阶段 | 直接源链与选择条件 | MC 当前实现 | 缺口类别与验证状态 |
|---|---|---|---|
| 付费、动作、手中 | `80C2F93B → C3CAA1/C3CAA2`；CAA1 基础谓词与 CAA2 的 `3C7695DB` 条件分开 | 保留已有 FP/TP 投掷与原模型；原 Work 时钟、MC 左手挂点；不伪造未知强化输入 | 已提取、已转换、已装包、已接线；run11 正常付费 FP 手臂/投出实际查看，run10 TP 抬臂、前投、收招实际查看，PlayerAnimator 在场。不是三职业/多人动作全面验收 |
| 投出、飞行 | `80C2F960 → C3CABB`；2AA1 组件 `C2F942` | 同 cast 的实际 tracked 弹体、原粒子与点光；世界路由保留选择器差异 | 当前普通运行已验证实际弹体/发光飞行；run11 cast_tick_5/6 截图在服务端接触前。名为 actual_flight 的延迟截图实际已接触3tick，不拿该文件证明飞行 |
| 碰撞、粘附、待爆 | 2AA1 实际读取 `+240/+248 → C2F973`；`+231=1` 选择 mode1 | 保留命中位置偏移、随目标平移/转身；MC 接触法线及投掷轴驱动姿态，18 tick 待爆 | run11 FIELD=43765，目标8次移动/转向的接触偏移误差均0；run10 落地/贴墙已实机开发验证。原 contact170/global302F980 生产者仍未知，18 tick 为 MC 参数 |
| 爆炸及短尾 | `C2F973 → C3CABF`；group1 消费 `42771EB3`，Work0 实际有 0.4 秒起始延迟及 0.1 秒持续；Work6实际选择C32085火星 | 保留两项源时钟；60Hz MC 解释器首个Work4约0.533秒，MC提前11 server tick启动，实际伤害回执更新最终世界点；11tick与当前火星4倍显示宽度均为MC选择 | 原run11时序保留；当前run12同次施放2/4/6/9tick散射火星已查看，run13五类完整付费再验。待用户复看火星 |
| 条件/环境接口 | `C4173DA8 → 2DCC 方法13`；`FF04497C → 2D47 方法14`；`DC44E70B → 40FF 方法15` | MC 明确提供待爆已用时间比例、碰撞距离与观察者关系；缺原引用场景 actor 的 DC44E70B 选无提供者分支；42771EB3 在 MC 爆炸阶段显式选1 | **字段未解析/运行输入未提供（原宿主）**：部分原写入者仍未知；基础 MC 分支已验证，未选扩展分支未验证。MC 供值不是原字段语义已还原，详见本节边界 |
| 自然结束、取消、死亡 | 源 Work 停止出生与粒子尾寿命分开 | 自然结束保留爆炸序列及尾寿命；真实终止按同 cast 清理；有 tombstone | run10 三种自然结束均 source_tail_retired，选择取消/死亡均 terminal_packet 且无爆炸/伤害；run11 自然排空再通过。五类 quiet20 图片已实际查看，无残留；死亡图已回到原场地 |

**先推翻的假设**：owner 第二 pattern `C372C1` 不等于融合爆炸。它的四条已闭合流不能据此标为本技能爆炸主体。实际碰撞读取者已逐指令核对，目标为 `C2F973`。原作主包/镜像锁及准确引用保存在 `E:/A2/fusion_source_20261016_run1/stage1/fusion_source.json`。

**首轮导出误判与修复范围**：`charm_bridge -Action materials` 未传 `SharedTextureDirectory` 时不枚举静态纹理，曾导致融合材质的 `textures=[]`。run1 在实际飞行中因 `C3CAAC Pixel t2` 缺绑定失败。此前暂称“动态纹理生产者缺失”的解释撤回；它实际含静态 t0/t1/t2。已按准确 35 项材质重导出，复用 24 张现有原纹理并补入两张实际新纹理，保留所有原 mip；重新转换、装包并增加 Pixel 低位纹理的提前检查。错误 `source_run1` 保留，但生产装包按 pin 排除；当前为 `fusion_full/source_run2`，catalog SHA `12c6df49f0ca45ee08570d97a2914adc95aae021a26255b0ef37f9d742994782`。三套 catalog 合计 1134 个实际资源引用长度/SHA 已逐项检查，这不等于画面验收。

run2 已越过缺纹理错误，但遇到 `A5B710 category12` 未准入；原 PS 的完整指令为 `mov o0,float4(1)` 与 `ret`，已与已有 C3053B 的同类输出分别核对。它接入隔离 mask，不合成为白色模型；原世界系统的 category12 消费者仍未提供，不冒充可见主体。run1/2 均为失败开发记录，不计作完整施放通过。当前运行回执在 `build/fusion-full-client-run*.log` 与实际 `fusion-development-diagnostic` 下；最终状态以本节后续更新为准。

空间统一使用源单位/格=2，是 MC 参数，不能称原作绝对尺度。run10 近景落地与 run11 敌人旁的原图已实际查看：可见亮核、弧状外层、放射火星及点光，爆炸外层约覆盖数个人形宽度，地板方块与全身敌人可作比例参照；该观察不等于用户确认体量恰当。原有伤害半径2.5格单独验证，不能把光照/火星照到目标当成命中，也不宣称每个发光像素就是伤害边界。源音频宿主与完整原世界接口不伪造为已恢复。

run3 已有真实碰撞、保留偏移的移动/转身粘附（连续误差 0），后在派生变换防线上停止。已核对 C32094/C3915A 的实际 CS 只读 CB10 的 0/1/2，不读物理槽3；只允许该未读槽作为运输 padding，没有提供虚构姿态。run4/5 已见完整爆炸画面但自然退休失败；发现 Work4 多子项在此 MC 独立渲染批次中没有随头项关闭发射门，且根组完成不能代替非阻塞 Work 的时钟。融合现使用显式同 Work 停止门及 `stopAll` 退役，保留源子项尾期限；原铝热调用仍不变。run6 已自然 `source_tail_retired`，GPU birth dispatch 总计10而不再无限增加；其整例仍失败，因为移动目标后的右侧夹具包围盒已进入2.5格伤害半径，却被QA标为范围外。伤害判定未放宽或缩小，只将夹具移到真正范围外后重跑。原作单位、精确接口生产者及用户观感仍不由这些修复签收。

**接触姿态的选择条件**：融合 C2F942 的2AA1定义+231确为1，铝热为0。BE46D4读取该字节，BE4713比较1；所选BE4811调用22F4C0，输入为contact170及投掷轴的平面投影。当前 `NativeFusionContactFrame` 复用已有原数学函数，明确以 MC 碰撞法线/平面入射轴提供这两个量；原contact170的写入者和global302F980的运行生产者未恢复，BSS离线零值不是运行值。纯诊断验证地面、墙面、平行和斜向的MC姿态有限且朝向一致；run10/11才是当前普通路线的画面证据。

**输入保留的未知**：3C7695DB、F6F1C6C2的原启用生产者仍未知，当前基础MC明确选0，未选择的扩展层保留。72AC5D68原graph含D2163A00等输入，不能命名为“蓄力值”；当前MC不制造强化/进度输入而显式使用0，未宣称该graph已重建。CAA1的50E1F7BE/C4C0E0DE在当前源表门控的直接子节点为空组/Work13；不能据此推导原宿主没有其他可见作用。CABF还声明25A3FBC0/DCF6345E父输入，但声明本身不证明实际消费与语义；当前MC战斗独立提供目标队列/伤害，不从这些键推断伤害语义。它们的原生产者及原扩展表现仍未知；本次完成的是已声明输入下的MC完整施放，不是将未知统一补零后宣称原作运行时完整。

**最终实机开发检查**：run10 `20261016-fusion-run10-contact-mode1` 五例均由真实C2S付费入口、正常运行准入执行，覆盖落地、移动目标、TP贴墙、真实选择取消、死亡/重生；均记录 `DEVELOPMENT_FLOW_CAPTURED_REVIEW_PNG` 和服务端 `FUSION_HITS PASS`。自然三例的GPU出生最终为9/9/12后停止，不以计数代替画面判断。当前已查看 wall/cancel/death 的 quiet20_frame_3244/3596/3932，死亡观察者回到(0.5,80,0.5)并重新静置20tick。run8死亡镜头未朝场地的旧PNG不支持空间残留判断，run9/10的返回镜头取代它。run7贴墙夹具失败来自目标z8.2与墙体重叠；run8直接记录到旧目标 `inWall amount=1`，移至不重叠z8.5后当前3个墙后目标均满血，不改遮挡逻辑以通过夹具。

run11 `20261016-fusion-run11-near-boundary` 的同次施放补查更靠近边界的真实目标：爆点(1.76851064,81.38961542,6.13230524)，移动主目标(1.46,80,6.5)与靠内目标(-0.5,80,6.5)最终均1006.5398/1024，包含12点爆炸和后续灼烧；外侧目标(4.8,80,6.5)保持1024/1024。已查看接触前cast_tick_5/6、接触21tick爆炸与quiet20_frame_900。`contact_age_0_frame_118`是排队标签，实际年龄21；run10 ground/cast_tick_13_frame_121实际接触17tick已见展开，不能将ground/contact_age_18文件当作精确18tick（实际39）。同一施放内的服务端时间、粒子时间与截图实际年龄分别记录，不以文件名取代。

服务端回归 `fusion-gameplay-regression-run3.log` 实际运行1项测试并通过，覆盖真实飞行/保留待爆弹体、延迟伤害与清除后无晚到爆炸。最初run1曾无测试被发现，不能计作通过；run2/3才有1项实际执行。源Work谓词、非阻塞Work退休和接触姿态纯诊断也已通过；它们均不等于视觉验收。当前人物比例检查与FP/TP动作仅覆盖本轮泰坦诊断，尚未新增三职业/敌对双客户端验证。

**当前生产归档**：正常 `jar`（未启用gameTests）成功，`build/libs/destiny2mod-1.0.0.jar` 大小 **1320417882** 字节，SHA256=**e5f6fc3fe741aeab5236789426adfeaf97b6e1800418b5aa868c9d3741a6693e**。实际ZIP逐项核对烈日818、铝热172、融合144，共1134项引用的长度/SHA和本地字节；80个相关生产class与当前构建输出一致。仅含Solar12/Thermite8/Fusion2快照，无GameTest/诊断Harness类。资源元数据的source_only/runtime_admitted=false保留为来源边界，正常运行准入由已固定哈希的Java pin单独开启；不能把来源元数据改成视觉验收凭据。此包替代下文铝热run57时的旧包，未安装进外部启动器目录。烈日已验收catalog及铝热source_run8均未改；未知原接口、原绝对比例与本技能观感仍按上述边界保留。

## 2026-10-16 铝热画面退回及原作读取者复核

**本轮投出蓝光、烟雾与MC尺度纠正**：run54同帧逐材质图先有正常橙色手内层，到C32130才新增大幅青蓝白光；不是用粒子名称或共享清单推导归属。原DXBC `80C32130_Pixel.bin` SHA=1b08f61731ab1374d43cac5b0d17cb60024725f11a4bd4569472df72b999b745，偏移2060/2064实际含RGB乘数0x3e6a5daf/0x3f17bc2c。其Work4属于C39453；该序列group1实际要求3C7695DB≥0.5001，C39456将该键声明为父导入。旧MC把cast-active写为1并按0.26秒伪造72AC5D68充能，错误主动启用未知输入分支；现基础MC投掷保留接收者0，不再伪造事件/充能。**这不证明原作该键的具体名称或所有原作投掷都必为0**，原作启用生产者仍未知；资源保留、条件保留、当前分支不选中，不再阻挡基础技能。此前“投出蓝光可能正常/第二次未见即可关闭”的结论及对应测试预期失效；C394A4仍是落点喷涌层，不可混作投出蓝光的来源。

烟来自当前确实选中的C394DC Work8→C338CE/C338C9→C32709。PS实际输出预乘RGB/alpha，源出生、尺寸、寿命、色彩与曲线保留；本轮仅在MC呈现末端将该烟层RGBA权重设为0.25，减轻旧画面中黑烟遮住窄火线的表现。**0.25为MC设计选择，不是从原作恢复的数值，也未证明旧烟量由缺失原作资产造成**。源文件与catalog均不改，不能用源哈希相同声称屏幕输出未调整。已验收烈日source_run12没有C32709材质，未引入其烟层变化。

run55/56曾采用源22.5单位→8格的单一换算；当时C30423/C30429投影宽分别约0.889/0.711格、长约2.133格、厚约0.071格，事件间隔约1.067格。旧伤害扫掠独立膨胀0.9（宽1.8格）且起始抬高0.035MC，与当时画面不一致；已改为共用单位与离地高度，伤害宽取较宽地表投影，高1.4格仍是MC战斗设计。新增斜向条带/AABB相交约束，排除只有宽泛包围盒重叠的侧向伤害；纯诊断覆盖中心、侧边、斜向、高处与配置行程终点外。

**用户随后澄清：询问的是放在MC人物/场景旁是否太小，不仅是伤害一致性。此前将数值对齐视为体量适配正确的解释失效。** 旧近景画面的固定喷涌与火浪偏小；当前按MC人物对照将整套空间尺寸增至上一版1.5倍：源22.5单位→**12格**，单位/格=1.875；投影宽约**1.333/1.067格**、长3.2格、厚0.107格，事件间距1.6格，离地高度约0.01867格。喷涌、火浪、地表投影、火星、光与伤害宽使用相同换算，时序/粒子寿命保持；**12格/1.5倍是本轮MC重制参数，原作人物绝对比例仍未确认**。斜向旧测试点随宽度扩大已进入新条带，先失败再将“条带外但宽泛盒内”的点移至真正外侧；未放宽相交判定以通过测试。

run57正常付费近景/白天台阶/真实取消，override=false。近景与台阶各4波/48投影，实测前进行程约12格，台阶最大高度增量约2.994格；服务端中心目标受伤、左右偏1格和新的终点外(0.5,80,15.5)均未受伤。已查看near field40/88与steps field24/88，喷涌与地表火线相对方块/人形目标增大，烟仍保留较低显示权重；完整自然结束与取消清理按各自日志检查。原始相机淡出保留，不能因改尺度就宣称原作每个观察距离均已验收。

run57 near quiet20_frame810与cancel quiet20_frame2241均已实际查看，无火焰/火线/烟残留；取消有真实选择回执、retirement=terminal_packet。run57当时的12格正常生产包 `build/libs/destiny2mod-1.0.0.jar`（未启用gameTests）大小1319731659字节，SHA256=**1cdf7bd22a859a2eecc93aa5877812838f93dcc8f8a07b393fcc0feb42ac0c5f**。当时实际ZIP核对990项资源引用长度/SHA、五项生产class逐字节一致、无gameTest类及旧铝热资源集；烈日source_run12/铝热source_run8的catalog哈希保持。该历史包现已被顶部融合增量生产包替代；较早8格蓝光/烟修正包SHA6e773709…同为历史，均未安装进外部启动器目录。

run52/53针对抬手的时钟窗口未捕获实际贡献层，不作定位证据；run54改为实际手部粒子存在时抓取才取得上述同帧证据。run55正常付费近景、台阶、真实取消均override=false；近景/台阶各4波、48投影、自然退休与quiet20，取消12投影、终止回执后quiet20。实际服务端中心目标(0.5,80,9.5)血量1000.53986/1024，左右偏1格和范围外(0.5,80,11.5)均1024/1024。已查看夜景火线/前缘、日景台阶以及减弱后的烟。**run55连续场景的hideGui遗留使后两例抬手不可见，不能将其无蓝色画面计作真实手臂验证**；测试器已改为每例抬手阶段恢复手臂，并在run56补验。旧强制GPU出生>0预期也已移除：未知抬手分支撤选后不能要求它提供GPU计数，仍严格检查实际粒子、四波、48投影及完整生命周期。

run56正常运行再做两次真实付费投掷，第二次near逐刻已查看frame965/968/970/971/972：手臂经历抬起、前投、收招，未见旧青蓝白光；投出后仍见橙色飞行/地面光。该cast17179869188四波/48投影、自然退休，quiet20_frame1720已查看无残留；中心/左右侧/终点外服务端检查再次相同通过。此为本轮蓝光纠正的实际画面证据，未升级为整个铝热技能原作逐帧保真验收。

**2026-10-17继续推翻旧阶段假设**：用户明确指出是喷涌回缩过程中推出火浪。当前C394D3源分组并未要求粒子画面结束后才创建波浪；Work4停止出生与已出生粒子结束必须分开。run47正常付费远景、无改色/增益，实际已查看上冲大焰、回落时地面前缘开始的连续帧。其源时钟Work11在0.9秒、第二次Work16在1.55秒；0.65秒是当前60Hz MC回调下的实测间隔，不能直接说成原作固定等待。原声明由并行喷涌组、后续0.2秒Work0、0.167秒Work0及Work29完成共同决定。

同次错误传播检查发现，旧MC将所有Work4选择器替换成一个姿态，丢失C394D3路由2(kind11轴变换)与路由4(kind1单位姿态)的出生/参考区别。已从五个准确序列BIN生成NativeThermiteRouteSources，复用既有10F0060/E272E0路由实现，接入飞行/落点/火浪；光与屏幕的selector忽略也一并修复。抬手命名骨骼仍用明确的MC手腕适配，不将u8索引称为骨骼编号。run44实际寿命2/2.25秒、归一化年龄约0.05，推翻“初始短粒子已在首次绘制前死掉”的假设。C394A4实际顶点程序另有近距淡出；run46近景无该层、run47较远场景可见大喷涌，不能将近景无贡献统一归为缺资源。

**“末端即结束”与“必有后续火浪”均不能成立**：C30421的C394E2有两个直接粒子Work、灯、屏幕；其Work29/0.1秒Work0/Work16创建C333B2位于group5，实际起始条件是父导入2DD6E239大于约0.0001。C394E3、C394DF、C394D4将该键声明为父导入，实际原作生产者尚未确认；不能拿序列成员关系或初值零推断所有原作分支。C333B2的2D53宿主、旋转及D8748D后续已提取但未准入当前基础MC技能，不构成阻塞。MC当前保留该接收者零模板、未启用未知星相/碎片输入；这是有边界的MC选择，不称原作永久为零。独立分组诊断以0/1分别得到两个粒子Work/0或1个子对象请求。旧terminal_stage的TERMINAL命名失效，实际运行序列改为HANDOFF。953050事件+8是沿原actor上轴的标量偏移，已复用其实际轴重建计算，不把事件首float4解释为四元数。

用户否决当前铝热表现：地面出现方片、火浪像匀速平推、缺少推出前喷涌。run34~39只保留各自流程/绘制诊断证据，不构成视觉通过。先前按截图制作的地面平片、模型横截面缩放及相关着色器覆盖已撤下；恢复原C338FA模型和C338F5顶点公式继续核查。下方run30~32“已查看”不能升级为当前画面合格，run25~30隐藏HUD同时隐藏了第一人称手臂，故其抬手画面覆盖结论失效。run38第二次施放未见蓝光，早先单帧蓝色不能证明投出效果已正确。

本轮仅沿C2EFA8选中宿主C2EFA5追查，未扫描其他技能或移植通用引擎。源码镜像SHA=215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064，局部反汇编在build/thermite-source-reader-local-20261016。2D53实例才是运动回调所有者，2D63为定义。955D50依定义+68选择955360，速度表达式经08C7F0采样为常数22.5；955360输出每步绝对行进距离，955D50累加到实例+214并与定义+178的事件阈值比较，不能把该字段当作时间。事件阈值3.5/6.5/9.5/12.5/15.5/18.5/21.5、最大距离22.5。MC原5块/秒、1.6秒及只平移宿主的方案未覆盖这条事件路径，其原作等价结论失效；MC空间比例仍须明确适配。

wrapper的实际56字节绑定将C394DF输入414428AF接到C2EFA5接口+760，accessor C3A936选择2D53方法13=957A90。运动时返回1000，终止后返回实例+220递减值；953F00从第二标量表达式初始化该尾时长，当前资源该表达式为0。这是停止剩余时间输入，先前称为“强度包络”的解释失效，MC固定1亦无原作依据。该输入的CPU消费者为C338BF，不能据此推断其他粒子依赖它或缺少喷涌的唯一原因。

七个距离事件通过原hash64唯一解析为前六个C3042C、末尾C30421，受阻也接C30421。**漏接地面主路径已查实并修复**：C394E9虽无Work4，却有两个Work34。1AC0D0注册kind34，19045D0读取资源+20并调用1AEDB0→1AE4A0。实际资源C30423/C30429分别选C3821D/C30428材质，尺寸2.5×6×0.2及2×6×0.2、偏移(0,0,-1)，50字段2/1.25沿创建者进入持续时长限制；flags5E/5F=0、54=0明确排除其他姿态/随机分支。源VS保留体积姿态和年龄包络，PS实际读取深度与法线、重建表面位置、按±0.5局部边界及原纹理裁切。它是表面投影，不能以自制可见平片代替。事件953050上偏1与投影本地Z偏-1在当前水平宿主抵消。现已装包接线六个源距离事件、两项Work34及C30421可见出口；不可再将这些遗漏算成源粒子天然没有地面火线。

源基线修复已撤下所有铝热材质改色/增亮/改透明度、固定火核0.4缩放、其他0.55缩放和火星三采样。MC保留8格范围作为设计选择，遍历时长按已核速度/距离改为1秒，服务端伤害与客户端共用。run41同cast8589934594、FIELD tick32236完整经过四次源模型提交、最大前进约8格、自然尾段及静置20tick，override=false。实际查看碰撞4/12tick、24/40/64/88tick画面：方片消失，可见起伏火焰前缘；固定火核仍小，推出前喷涌尚未关闭。源模型提交数量只证明接线，不能再称为“贴地火线已验证”。run40启动堆内存不足未进入施放；run42/43的分层属性名输入错误，未实际启用目标分层，保留其流程记录，不作为粒子寿命假设的证据。run44改用实际分层属性并等待C39480对应Work2启动才抓取。

**当前MC单位与运行包**：源行程22.5映射为8格是MC设计选择，现统一源单位/格=22.5/8，覆盖粒子、原模型、相机距离/深度、光、屏幕与共享栅格，撤销“只压缩行程、图形仍1:1”的混用。源相机轴必须单位长度，不能让逆视图轴缩放抵消billboard尺度；独立诊断比较1、22.5/8、4三种单位，同一世界点投影/深度不变，953050姿态及2DD条件诊断通过。2AA1定义231=0实际保留碰撞姿态，MC此前换成法线的解释失效；当前使用MC弹体朝向、竖直喷涌由原kind11路由负责。源相机近距淡出公式不改。当前增量source_run8、catalog SHA=40f9574464c5be6942fbad850cd0834de31056c6484af921bbc1a280635b37ca；173项文件、实际材质/CPU/纹理引用闭合检查通过。source_run6元数据误将源清单运行准入置真，run48在加载时被拒、0次施放；已保留并以source_run7/8修正。Java运行准入和源清单元数据不是同一权限。

run49正常近景同cast已看见喷涌、回落时前缘出现；run50接入投影后，已查看同一帧138绘制前/后：后者新增沿地面细火线，源纹理边界可见而无可见投影方片。该次4个移动宿主、48个投影出生、2244次投影提交，末端源Work0..5实际启动，后续条件Work8未启动；自然退休及quiet20画面无残留。提交数只证明接线，画面结论来自实际PNG。run51台阶与真实取消均正常路线、override=false：台阶4波/48投影，MC地形跟随与自然清理通过；取消前12投影，真实选择回执后退休、quiet20已查看无残留。精确原作逐帧保真与蓝光归属未被这些诊断自动证明。

上一轮run50/51正常生产JAR（未带gameTests）的SHA256=`ecfe80e1ecb9170105cf44c3d81f5b9c3317e0609c503069d0bf6b813d37ce72`，已被本轮蓝光/烟/人物尺寸修改替代。该次实际归档只含烈日source_run12及铝热source_run8，990项运行引用长度/SHA逐项一致，无gameTest类；此为历史构建记录，不能据此证明当前编译输出或当前大小。未擅自覆盖外部启动器实例。

| 同次施放阶段 | 资源与实际来源 | MC实现 | 当前缺口分类与验证 |
|---|---|---|---|
| 抬手/投出 | C39452/C39453、3C父导入谓词、已接受动作 | 基础MC输入0，撤销伪造cast-active/充能；原Work时钟与实际手腕 | run54已实机定位C32130青蓝层；原作启用生产者**运行输入未提供**，当前基础分支不选中；run56已查看真实手臂连续投掷无旧蓝光 |
| 飞行/碰撞 | C39472；2AA1+240/248→C2EF9D，231=0 | tracked弹体、MC碰撞姿态；法线与朝向分开 | run49~51真实付费/弹体/落点贯通；最终原作外观仍**已接入未验证** |
| 固定喷涌、回缩与火浪衔接 | C394D3源分组、Work4/16、原CPU/VS年龄曲线 | 保留源并行组、等待、粒子独立寿命；MC60Hz、Work29空目标队列适配 | run47远景、run49近景已见喷涌与推进重叠；源0.2/0.167等待不等于MC实测0.65固定原作值 |
| 移动前缘与MC体量 | 2D53:955360→955D50，C394DC→C338FA/F5→D8A059；Work8原烟 | 常速源宿主、MC地形碰撞、当前行程12格/宽1.333格；烟RGBA显示权重0.25为MC选择；伤害宽与较宽投影一致 | run57四波、12格实际行程、中心受伤/侧边与终点外不受伤、台阶与取消清理实机通过；人物绝对原作比例未确认，当前1.5倍体量待用户观感确认 |
| 沿途地表火线/焦痕 | 六个C3042C→C394E9 Work34→C30423/C30429→C3821D/C30428 | 原体积VS/深度法线PS、原纹理与年龄曲线；MC场景表面/opacity47=1显式适配 | **已提取、已装包、已接入、已实机验证**当前细火线及清理；原作运行opacity47生产者/精确GBuffer混合是**运行输入未提供**的适配边界，不是缺技能资产 |
| 末端与受阻出口 | C30421→C394E2直接粒子/灯/屏幕 | 源953050上偏及轴重建、原Work，独立尾段 | run49~51实际触发并清理；最终视觉仍**已接入未验证**。绝不当作推出前喷涌 |
| 额外后续条件分支 | C394E2 group5，父导入2DD6E239→C333B2 | 保留源谓词；当前基础MC不启用未知生产者 | **字段未解析/运行输入未提供**原作开关生产者；子链**已提取未装包**且未被当前分支选中，不阻挡基础技能 |
| 自然结束/取消 | 原Work停止出生及粒子尾寿命、独立投影持续字段 | 自然到期允许已生投影退尽；真实STOP清空同cast全部层 | run50自然、run51台阶自然与真实取消及静置20tick实际通过；不是视觉保真验收 |


## 2026-10-15 用户验收与下一技能

用户明确确认“特效已符合我的验收标准”。烈日手雷2216698406的当前可见效果据此验收通过，基线为source_run12及run69~71实际画面。下面较早的“未最终验收”描述保留为当时状态，已由本次用户验收结论取代；未确认的原作内部语义不改写为已知事实。

下一项为铝热手雷3969294337。当前增量资源为`thermite_full/source_run5`，catalog SHA256=`803aaf8d197e5b6504b50330108afdfe3f8a5c35eb937a8b1c63c27e18ded47b`；独立引用已验收烈日source_run12，未改写其数据。已接真实付费施放、弹体、碰撞、四道前进火浪、点光和近距离屏幕反馈。原C39471单层已在新路线启用时退役。当前仍处于开发诊断，铝热的运行准入与用户视觉验收分开。

run16敌对双客户端和run18正常运行路线已完成真实同cast施放、弹体、碰撞、四次火浪、CPU/GPU绘制及清理诊断；run18还覆盖第三人称撞墙、台阶、真实选择取消和死亡/重生，运行override=false。run12的提前停止和run14的watchdog退场不支持自然尾段结论；run16/18实际退场原因为source_tail_retired，已取代旧推断。不可见category12/15/17通用世界接口停止后直接回收，原50.05秒遮罩尾段不继续占用可见施放。烈日回归run73完整FP流程及场60/静置20tick画面已检查，source_run12 catalog未变。

用户随后提供六张铝热原作截图，现以其白金色贴地窄火线、固定亮核、间歇上冲波峰及放射火星为目标；截图不支持推断精确脉冲间隔。run19同帧逐材质抓取定位浓烟来自实际选中的C32709，蓝白亮层来自C394A4，地面模型来自C338FA/C338F5。run20单纯提高亮度造成过曝，参数已由带高亮限制的MC参数替代。颜色重配、烟透明度、固定亮核尺寸、火星三采样与火线横截面/长度都是MC重制选择，不是原作事实；原始shader、CPU、纹理及catalog仍保持校验值。

run19/20/21还暴露0.0001秒Work4可能在两次MC渲染之间启动并停止，初次出生事件丢失；此前“完整可见层已覆盖”的推断失效，旧流程/清理证据仍有效。已为铝热增加一次性待消费启动事件，并在原Work重新发布时重新置位；烈日批次默认不启用此交接。run22实际抓到C338FA出生与绘制，完整四波及自然尾段继续通过。run23起检查每波窄火线和近景。分层读回会拖慢运行，PNG名称是请求标签，阶段时间以timeline内actual_field_age_ticks为准。下表只跟踪这一条施放链。

run23的MC模型适配uniform声明位置错误，在进入世界前被GLSL守卫拒绝，已修正到函数之前；不改原GLSL文件。run24近景场景名曾仍发往fp fixture，仅保留FP流程证据，run25后已实际发往near。run30近景4/4、source_tail_retired、override=false。最终姿态下run31正常路线TP墙面/台阶分别记录4道火线raster geometry；墙面前进0、台阶高差2.01/前进8块。真实选择取消及死亡/重生均有回执、terminal_packet清理和终态静置。run32实际敌对双客户端为同一owner6/cast8589934594，双方4/4、GPU出生、自然排空及barrier ACK通过，双方override=false；脚本现核对这个字段，不再把Thermite诊断override称作正常路线。

run74最终烈日回归完成正常FP施放和静置20tick，PlayerAnimator在场、override=false；已查看场60的球面/火星/外环与无残留终态。新增铝热呈现材质与已验收烈日catalog材质交集为空，两个catalog校验值均未变。本轮没有把流程成功改写为铝热用户视觉验收。

run28修复了飞行实体消失后错误回退到release位置的问题：已知碰撞后冻结在真实FIELD点，暂不可见时保留最后真实实体采样。这个代码缺陷不等于近景火团的归属证据；run29同帧逐层实际证明近景火团由C394A4画出，早先把它归为拖尾残留的解释失效。该次实际FIELD=(0.5,80.025,2.7440664)，C3945F/C39471的reference已在该撞点；C394A4则属于原落点层。其VS按记录方向伸展，旧MC落点姿态把伸展轴放平。run30改用MC碰撞法线作为落点阶段局部X，波浪阶段仍以水平投掷方向为局部X；近景已见立起的固定火核、贴地环纹、前进亮纹及火星。这个姿态选择依照读取者与目标画面作MC适配，未宣称确认原u8选择器的骨骼/宿主语义。最终高亮采用MC热色输出和有限HDR增益；原始资源校验值不变。

代表性完整施放固定为`20261015-thermite-run30-surface-frame`，owner6/cast8589934594，FIELD服务端tick27853；下表主流程均来自这一施放。run31/32只补充条件分支验证。

| 铝热同次施放阶段 | 已定位原来源 | MC承接与当前缺口 | 验证状态 |
|---|---|---|---|
| 抬手、投出 | 默认属性wrapper C2EF2E；C39452/C39453；原动作及Work4/33/23 | 正常付费/动作入口；实际MC手腕，必要时使用上一帧真实手腕；挂点未提供时在本Work寿命内等待。原u8路由选择器不解释为骨骼编号 | run30实际抬手/投出PNG已查看，PlayerAnimator在场；最终视觉待用户验收 |
| 弹体与拖尾 | 直属primary C2EF46→C39472，含C39471及其余源层 | 独立生命周期包关联同cast/实体，保留原CPU、材质、时钟与粒子寿命；碰撞后尾段冻结真实撞点，实体暂不可见保留最后采样；C39471旧field_start映射退役 | run30正常路线真实tracked实体、同cast FIELD及完整PNG已记录；run29实际ref pose核对撞点通过；最终视觉待用户验收 |
| 碰撞与展开 | C2EF34定义+240/248→C2EF9D→C394D3 | 已核BE6700/BE6706实际读取者及唯一hash64；真实MC碰撞触发原独立效果；MC落点姿态沿碰撞法线、前进子效果沿投掷方向 | run30近景已核立起的亮核及贴地环纹；原宿主/路由含义未知不阻断这项MC姿态选择 |
| 火墙及条件子效果 | C394D3→Work16 C2EFA8→C394DC，追加14项粒子声明；源循环为初次加3轮 | 原分组、关系范围条件、曲线/材质；MC地形推进及伤害共用碰撞规则。C385C5实际元素数组为空；点光/屏幕有实际源参数。category12为独立MC遮罩；原世界消费者仍**字段未解析**，不合成白色模型进场景。窄火线、烟量、热色和火星采样为MC呈现选择 | run30四次创建、4道火线geometry及CPU/GPU绘制已记录并查看近景；run31地形、run32敌对观察补验通过；不以声明清单推导所有分支同时播放 |
| 收招与结束 | CAST_END、FIELD截止、NATURAL_STOP/STOP与原Work/粒子寿命 | 收招只退施放；自然到期停止出生并让记录自行排空，取消/死亡/退出直接清同cast | run30 source_tail_retired后静置20tick终态PNG已查看；run31取消/死亡、run32双端自然排空通过；视觉验收仍由用户确认 |

MC设计选择：同次施放固定60Hz呈现时钟；在该适配下源Work16启动约为0.117/1.55/3.083/4.617秒，火场改为130MCticks以容纳最后火浪。地形前进5块/秒、最多1.6秒，实际伤害同路径；它们不是已确认的原作数值。原2D63内部运动、部分原宿主叶输入含义仍未知；MC提供明确的施放进度和火浪有效包络，不把这些值写成原作事实。原音频接收者和通用世界接口不算本次可见资产遗漏。

本轮错误及失效范围：①最初timeline游标导出v1无效，未装包/执行，已由核对实际读取者的v2替代；②材质读取器原先假定每项有VS/PS，Compute-only导出失败，已按实际stage修复，并修正依赖该工具文本补丁的owned-wrapper；失败materials_run1/2未装包；③新CPU常量表超过64行暴露内部地址限制，已按实际u8行操作数修正，40程序/7大表的独立初始化与记录继承诊断通过；④新条带与模型按实际CPU描述符、已选着色器、hash64模型边核对接线，没有用数组长度推断挂点；⑤探针实际77059F/7705A8只选descriptor46.bank=0，原“字段存在即执行”的判断失效，bank4声明不触发该分支；⑥新宿主曾把644930抑制标志当作可见标志，run9只保留流程证据，其完整可见覆盖结论无效，run12已修正；⑦source_run4的Work23误用了邻近Work33的304字节长度，在初始化守卫处被拒绝；该snapshot及auxiliary_parameters初稿失效，已修导出、source_run5、pin、绑定与检查。构建排除所有退休snapshot。哈希通过从未单独代表完整视觉通过。

## 2026-10-15 当前工作方式与单次施放阶段表

用户已撤回“完整前禁止所有局部测试”。允许编译、解析器/绑定检查和明确假设的最小运行、画面诊断；它们一律属于开发诊断。下面旧段落中的禁测要求与“尚未编译”状态仅作历史记录，已被本节取代。目标为MC中烈日手雷的完整可见表现；通用引擎内部机制只在实际影响该表现且MC现有方案无法承接时局部追查。

阶段表始终跟踪同一实际服务端cast，不能把不同预览层拼成完成证据。原资源哈希是来源标识；MC时长、重力、空间与渲染接口是适配设计，不自动称作原作事实。

当前运行基线为`source_run12`，catalog SHA256=`f79a0005feb60518ad3a3ac56e67589f42b42b47161acf7b14fc6b38baf62318`。正常完整路线已开放；开发诊断流程与运行覆盖开关独立。run67在两客户端均记录`runtime_diagnostic_override=false`，仍完成同次施放FP地面/TP墙面两场，并逐张检查关键实际截图。该结论是MC流程及当前可见表现的实机证据，不自动升级为全部原作表现逐帧一致。用户已取消录像需求，后续仅保留截图和阶段记录，原作视频不作为继续实现的阻塞条件。

**后续画面复查纠正**：run67观察者的连续动作截图中，角色手臂保持静止。实际读取者`GuardianAnimationBridge.play`受`PlayerAnimatorCompat.isInstalled()`控制，而这批测试启动只带编译期API、漏启用已有`playerAnimatorCompat`运行依赖。故run62/67及相同环境的TP“动作完整”结论失效，FP独立手臂和火场/分支/清理证据仍各自有效。分类为**运行输入未提供：测试环境动画依赖**，不是继续搜索原作技能资产。已修双客户端启动器装入本地现成2.0.4依赖，完整诊断在未加载该依赖时直接拒绝；动作截图改为每游戏刻一帧并覆盖松手后的收招，防止20张预算集中在最初几刻。run69重新检查真实动作与特效同次施放。

修正后run69双方均实际加载PlayerAnimator，`runtime_diagnostic_override=false`。FP/TP各一次真实cast完整完成；远端逐刻截图已见抬臂、前投和收招，日志实际clip=`native_245048_grenade_cast_a67c`。本人B2、敌对观察者B7分别被实际raster选中；双方TP场60ticks与到期后20ticks的图片已查看，保留正常路线、阵营分支及自然清理结论。run70在同一正常路线/动画环境检查夜间台阶的完整TP施放，场60截图已见黄白核、橙色外焰、火星和几何遮挡；run71再按参考图的第一人称视角复查。

run71第一人称台阶完整施放已完成，实际动画依赖=true、诊断运行覆盖=false。场60截图`fp_field_60_frame_295.png`与终态`fp_whole_cast_retired_quiet20_frame_490.png`已查看；黄白亮核、橙色外焰、火星及台阶下缘裁挡可见，终态无残留。参考仅一帧，当前不把火焰幅度、阶段节奏或原作全部可见分支标为最终保真通过；这也不构成继续实现必须索要录像的条件。后续差异以实际画面假设局部处理，不回到全系统扫描。

正常生产`jar`构建已完成（未带`-PgameTests`）。包内实际检查818项catalog资源的长度/SHA全部一致，只有source_run12、0个测试类，当前MaterialGl/Factory/Pins class与构建输出一致，native math DLL校验一致。JAR SHA256=`b553927048934eda68fed51b81800bed5ddbadaebb1c9229c49dd080bf0684f2`；这些是装包证据，独立于前述实际画面证据，不代表最终保真验收。第三人称动作运行仍使用项目现成的PlayerAnimator依赖，编译期API不会自动提供该功能。

| 同一次施放阶段 | 已有资源/来源 | MC实际实现 | 当前缺口分类与处理 | 验证状态 |
|---|---|---|---|---|
| 按键、付费、抬手与蓄势 | 已接受的FP/TP投掷动作；`80A5A74D`施放根及其选中Work | `AbilityRequestPacket(1)`→服务端动作权威→CAST；Factory创建施放根、实际手腕挂点；TP使用已有PlayerAnimator运行依赖 | **已接入未验证**仅指最终原作动作/亮效保真；MC正常请求、FP手臂及远端TP动作已实机验证。不得用挂点数组长度推断挂点ID | run69修正测试动画依赖后，双方同cast逐刻图片见抬臂/前投/收招；旧无依赖TP动作结论作废，不声称原作节奏逐帧匹配 |
| 松手、真实弹体与拖尾 | `80A5A77F`弹体根、run12实际选中的7项粒子（见下）及原曲线 | 服务端真实弹体；RELEASE快照和tracked entity驱动源空间；当前MC释放tick7；收集前调用placement50 | **已接入未验证**：最终原作时序与尾迹保真；MC实际位置跟随与动作同次运行已获画面支持 | run69同cast远端逐刻7/9/12帧见飞行亮核与条带；run38长抛提供较长轨迹证据。旧run13的计数证据不足结论保留 |
| 碰撞与瞬时展开 | 碰撞元数据、`80A5A7BD`场地根、被条件选中的粒子/灯/屏幕材质 | 真实MC块/实体碰撞→FIELD；同cast转入场地根 | **已接入未验证**：最终时序与完整展开对照；截图请求排队不能仅凭文件名判断阶段 | run33碰撞展开层已可见；run31~32真实墙面撞点/法线与球体正反面诊断已完成 |
| 持续火场 | A7BD实际Work4链；CPU/GPU粒子、力场、材质与原曲线；本人/友方B3→B2，敌对BA→B7 | Collector出生→更新→prepare→主视图合成；MC场地100ticks；专用FIELD包携带实际结束时间 | **已接入未验证**：最终原作时序/画面保真。本人、友方与敌对正常路线均有实际选中记录/像素；MC颜色桥/光晕明确为设计选择 | run69同cast本人橙色外焰、敌对额外红色边缘均已查看；run67友方分支仍有效。run55及以前错误self=0证据不能作为本人正确分支验收 |
| 相关接触子分支 | `80C304C9/C304C0`→合法pending条件→`80C3293C`；C304BF→A44C；声明的接触声音 | `NativeSolarMcChildTargets`真实运动/碰撞、原控制曲线；MC重力显式适配；接收者反馈桥 | **已接入未验证**：运动、寿命与pending路由；**字段未解析/运行输入未提供**：声音接收者flag40/2C3E的含义和MC映射尚未证实。未被选中的声音不阻挡主流程 | 条件分支与声音选择仍未知，不宣称必播或已完成 |
| 收招、自然结束与取消 | 各选中Work的停止/粒子寿命与尾段曲线 | CAST_END仅结束施放；FIELD实际到期/取消/STOP按同cast清理 | **已接入未验证**：最终原作消退保真、音尾与迟到包扩展场景；MC自然终止及切换清理已获实机证据 | run67双方同cast自然到期并静置20ticks，记录为空且所查终态截图无残留球体/火焰/光晕；run58真实C2S切换7799请求、7800退休、7820记录为空；旧死亡清理为旧分支证据 |

缺口统一使用六种状态：**资源未定位、字段未解析、已提取未装包、已装包未接线、运行输入未提供、已接入未验证**。通用场景功能的MC适配边界单独写明，不能改名为“缺技能资源”。

本轮优先诊断顺序：①当前整合能否编译与初始化；②一次真实施放能否产生位置/尺度正确的弹体、碰撞与持续画面；③本次实际选中分支的绑定与生命周期。若诊断推翻某个字段/归属解释，同步检查受影响的导出器、运行清单、绑定和测试预期；保留旧证据并在此标记失效。

最近实机收口：run59未进入有效世界；run60虽有流程标记，但观察画面被职业选择屏遮挡，因此远端视觉证据失效。run61 FP远端可见，TP因测试传送让观察者与施法者重叠而遮挡，不能作为TP视觉证据。已修正测试配置/ready屏障、仅传送caster及相机距离检查；run62、run67同次施放的双方FP/TP关键截图已查看，保留了远端同步路线，未改源特效来掩盖测试问题。

run68仅改变测试世界中观察者的MC队伍，未强制源材质：双方仍看同cast8589934594/17179869188，本人实际raster包含B2且不含B7，敌对观察者实际raster包含B7且不含B2，保留了读取者所证明的阵营分支映射。它仍漏装上述TP动画运行依赖，不作为动作通过证据。

run64在默认4GB诊断堆执行整包资源重载时内存不足，不能算重载通过，也尚不能把全部峰值归因于本技能。run65用单次8GB诊断堆，真实活跃场20ticks时重载完成，同cast场继续至实际截止并清理，field60截图已查看。保留4GB重载峰值限制，不修改用户正式启动参数、不扩展为全MOD内存重构。run66观察客户端在进入世界前退出，0次共享施放，明确作废；不将Gradle的BUILD SUCCESSFUL替代实际测试。run67重新测试且不录制，双方完成两场、同cast/实际tracked弹体/出生更新绘制/终态屏障，并在正常路线关闭诊断覆盖的条件下保留正确亮核、外焰、火星及清理结果。

已知误判的传播处理：挂点count/index解释失效，当前按实际selector及读取者绑定；四分量变量不能推导RGBA纹理，当前纹理格式以原声明/实际读取者为准；按四输出纳入category19的六助手归属失效，已从运行catalog/装包过滤剔除；“清单校验通过即依赖齐全”结论失效，A0B0/A165已补装并在生成器检查材质引用。旧资源数量与旧测试预期均不再作为这些结论的证明。

开发诊断记录：首轮`compileJava`失败，4处代码错误（音频ByteOrder常量误作方法、音频随机数引用、粒子时钟缺导入）；修正后`compileJava compileGameTestJava processResources`通过。日志保留在`build/solar-grenade-full-client/diagnostic-build-20261015-run1.log`与`diagnostic-build-20261015-run2.log`。通过只说明能构建，未证明可见表现。

第1次客户端开发诊断在`RegisterShadersEvent`失败：`scene/renderStates.json`不符合MC小写资源路径要求，0次实际施放、0张技能截图。因此run9的“文件/SHA正确”不再支持“可被MC加载”的结论。已修生成器对所有宿主文件地址统一小写（原tag键不变）、重新装入同一批818项引用并更新`NativeSolarSourceAssetPins`与Gradle装包选择。当前是`source_run10`，catalog SHA=`a610480ae12fb526d8c826bcf71d96c3a02ebe8f72d82b1841692917a574ef05`；818地址语法检查通过，实际资源管理器加载仍由第2次客户端诊断验证。run9及旧哈希报告保留为历史输入，不能再当运行目录。开发诊断仅由`-PsolarGrenadeDiagnostic`显式开启，正常生产和最终验收标志仍为false。

第2次客户端诊断推翻了“所有运行ABI已统一”的假设：四个D470/473/476/479屏幕材质仍使用旧`loads: {t0:"uint"}`结构。实际读取指令均为`ld_indexable(texture2d)`，以该读取者核实二维类型后统一其ABI格式，同时补齐运行类型检查所需的维度表；没有从临时向量长度推导格式。运行目录现为`source_run11`，catalog SHA=`b146b976acfad01774c62ebcef0f728c5ce348ed6ffa60e4705f2ce8b9ed8d61`。run10的地址修正继续有效，其ABI完备结论失效。

第3次启动完成资源加载但停在首次启动流程，未施放。第4次对独立诊断目录关闭首次无障碍引导和失焦暂停后进入实际世界：同cast `8589934594`服务端已付费、动作start78、创建真实弹体，客户端却在CAST装配抛出`Actual635DF0 index3 query was not published`。实际调用栈证明Sequence构造立即绑定挂点，Factory此前在构造后才发布缓存。已把缓存/MC姿态桥发布前移，第5次真实施放诊断继续验证。以上均不证明技能画面完成。

第5次诊断越过挂点创建，在首个施放渲染帧创建MC深度目标失败；第6次对MC报告的unsized `GL_DEPTH_COMPONENT`保留其可变纹理分配方式后越过此处。该结果支持“宿主分配方式不兼容”的解释，不能解释为缺原版深度资源。随后实际读取共享frame scope的sampler0时，导出scope没有设备sampler描述。MC设计选择为共享场景/深度纹理使用linear/clamp、无mip偏移；材质自身sampler按原绑定顺序覆盖。原作全局sampler0描述仍未知，不把该MC选择称为原版参数，也不因此逆向全局设备初始化。第7次开发诊断检查这一适配及后续实际绘制。

run7已捕获并查看`fp_cast_frame_3.png`：可见实际手臂与测试场景，该帧CPU/粒子raster为0，不能据此证明火焰。随后弹体创建暴露3FFC分派误判：C356F5与C31069/C31163相同schema并不保证适用同一冻结生命周期。已同时修正组件装配与恢复回调分派；C356F5的实际主弹体寿命/碰撞由MC服务端管理，其原内部规则未声称已还原。run8暴露灯光raster漏传共享输入，已把同一shared frame传入实际调用，并移除仍走旧签名的无调用入口（run9编译暴露并纠正）。run10越过此处进入粒子更新。

CPU时钟槽0此前未提供。实际读取者可见`fraction(time*frequency)`动画计算，现与槽1一样使用MC非暂停世界秒数；原作槽0时钟域/epoch未知，此为显式MC设计选择。run11又观察到MC时间同步回退导致负delta异常，现序列、组件及render delta均保留高水位，避免倒退或重复推进。

run12同cast弹体阶段实际选择：`80C356FB→80C356F8`、`80C35700→80C3052A`、`80C35703→80C3052B`、`80C35709→80C35705`、`80C35710→80C3570E`、`80C3571B→80C35711`、`80C3571F→80A5B011`（particle→CPU）；全部实际parentToken=-1。因此尚未接完的linked-parent链不阻挡此阶段开发诊断。出生时80C35705/80C35711的stage2读取bank1 row5 XY尚未初始化；MC为这两个新条带通道采用零相位初值，其余lane写入检查保留，原作分配器初值仍未知。run13检查该设计选择的实际结果，不把“未再异常”当作视觉通过。

run13同cast `owner6/cast8589934594`完成真实付费→动作→弹体→碰撞→持续→自然退休，8张最终帧截图已逐张查看。画面明确失败：无可用拖尾，持续画面主要是黑半球及小亮核；95次CPU出生、37次GPU出生派发、192次raster均不能证明视觉正确。run14分层抓取虽在FIELD已发布后，但实际持续材质尚未绘制，不能用于归因。run15改为实际持续材质出现后抓取，证明黑半球在粒子绘制环节进入。run16逐次绘制抓图证实`80C357A4`后无半球、`80C357AB`后出现黑半球。

已核对AB实际像素读取者：颜色乘`C_cb13[1].w`，当前MC公共绑定却将其保留为0。“其他CB13 lane未使用”的旧注释失效；由此产生的黑色输出不能解释成纹理资源缺失，也不能再用此前绘制记录证明颜色绑定正确。导出shader和纹理清单未因此改变；修正公共绑定并重新检查所有选中阶段画面。MC设计选择为此乘数提供单位发光增益1，曝光仍由`C_cb13[1].x`提供；原作全局生产者/语义未知。run17验证其实际画面影响，不等同于完整技能验收。

run17画面支持零增益归因：半球恢复橙黄色表面，但两组持续GPU粒子未形成可见火场。run18诊断读回代码编译失败（GL常量所属类），run19修正后读回同一真实绘制输入：prepare记录反复出现`(x,0,0,1)`，YZ为0不是正确坐标证据。实际GPU写入者按UAV索引写16字节行，prepare读取者按`3*particleId+baseRow`取相同记录行，scope的字节offset也除16；MC的SRV却统一用了R32F（每texel4字节）。已将这批MC粒子缓冲视图改为RGBA32F，使每索引对应16字节；依据是写入/读取地址契约，不是临时float4长度。源文件、catalog和原贴图格式不变，CPU条带arena、GPU更新/prepare、空SRV及历史缓冲都走同一修正。此前run13~19的有限值/出生/派发/绘制计数不能再证明粒子传输正确，须以修正后的读回与画面重验；run20执行该诊断。

run20读回恢复非零YZ和变化的寿命值，支持步长修正；画面仍以球壳为主，不是完整通过。run21~22计时反驳GL状态快照是主瓶颈的猜测：快照/恢复不足1ms，粒子提交仍需数十至数百ms。run23~24在一次实际施放期间采样，渲染线程472个样本中355个处于`StageText.originalAbi`深拷贝，356个经过`beginCompleteSourceScope`。原因是每次子绘制进入scope都重扫全部已加载program并复制ABI，而不是GL保护本身。已把相同绑定范围计算移至catalog预留/单个stage加载时，各帧直接复用范围，状态快照保留，原特效公式和资源不改。run23~24同时未能及时观察tracked弹体，开发流程失败记录保留；这不是“弹体已验证”。run25检查性能修正及各阶段画面。

run25真实施放记录140帧，投掷动作已可捕获，清理了测试区域旧Item/经验/AmmoPickup/Glimmer实体，避免把旧掉落亮效归于本技能。run26的TP独例被诊断器写死的fp=0/tp=1匹配错误挡住（服务端确实已接受施放）；已修正为当前case表查找，不能把该失败解释为未施放。run27~29发现TP整屏红光，逐层截图定位到最终colour_feedback，屏幕blur与模型/粒子/flare均不是这层红光来源。原作3FF7上下文含义未知，旧MC“FP=1、TP=0”映射没有原作证据；run30让本地接收者两种视角使用同一variant1后红光消失。此为MC呈现策略修正，不声称解出3FF7含义，相关原作分支仍保留。

run31在同次真实墙面撞击后侧移，确认实际撞点`(0.5,81.23416879747793,6.975)`、法线`(0,0,-1)`，火球只剩亮圈。核对AC/BA/62的实际particle72+40字段均为同一hash64，保留它们共用80D8A366球面的归属；原网格960面全部朝外绕序一致。run32只对三个球面材质诊断性改变正面判断，墙面亮圈恢复完整火球，证实此前MC绕序转换绘制了背半球。已修正`NativeSolarGlRenderStates`的MC朝向转换，移除临时诊断覆盖；源网格、原state描述、shader导出和catalog未改。此前GL执行/绘制回执及“薄圈代表缺模型/纹理”的解释不能再作为正面可见性证明，run33继续检查该转换对同次施放其余选中粒子的影响。

run33持续画面恢复球面、上升火花和周围细粒子，碰撞展开层可见，但近距离投掷仍未清楚证明飞行。run34在加载时链接已实际选中的7项主弹体材质；run35长抛仍未见正确跟随，推翻“只是截图遗漏”的充分解释。run36~37读取实际输入：弹体模型位置持续移动，距离淡出32=1，但80C3571F挂点一直固定在释放点`[0,-0.24756815,-0.1452147,1]`。该粒子的实际材质为80C3571D；共享80A5BA95属于另一条带，不能混作它的材质。C308C5当前实际VS开关1、PS两组RGB为0，按原读取者丢弃；未强制给它上色，不把它当作缺失资产。

MC帧收集此前漏调已实现的Work4 placement50回调。现于实际MC姿态/序列工作完成后、粒子收集前调用该入口，让现有路由刷新并保留其原挂点选择，退休链沿原生命周期处理。run38挂点读数随弹体从`[0,-5.4624186,0.5371215,1]`推进到`[0,-12.7195425,-0.7933005,1]`；长抛实际帧可见飞行亮核及细尾迹，支持漏接刷新归因。旧释放点附近的绘制与出生计数不再证明弹体跟随正确。以上仍是开发诊断，最终完整施放、取消及画面对照验收未宣布通过。

run40通过实际C2S手雷切换验证同cast取消：tick4699请求，4700负载确认且全部装配退休，4720没有残余collector记录；安静期最终PNG已查看，无火球/火星/屏幕残留。run41自然TP完整施放发现第95tick已无火场、而服务端第100tick才结束。不能将“自然退休流程通过”解释为视觉寿命同步。

run42新增日志漏导入导致编译失败，0次施放。run43扩大AD9E剩余寿命后第95tick恢复可见，但其依据有误：通用GuardianElementEffects事件的serverEnd也包含20tick传输余量，并非真实玩法结束；同时日志误把源时钟tick按MC tick打印，117810s等数值失效，实际原倒计时为3.5s。已检查生产者NativeGrenadeGameplay及消费者Owner/Factory：烈日专用FIELD包改为实际duration+delay，通用FX传输策略不动；Factory直接从专用阶段deadline同步AD9E倒计时，原命名输入/曲线保留，日志使用源时钟换算。run44实际剩余4.15s，第95tick画面仍有球体和火星，第100tick退出，20tick后记录为空。此为MC玩法/画面同步选择，不声称原作总时长为5s；run43的“通用事件是真实结束时间”解释明确失效。源shader/资源catalog/导出文件均不受该宿主时间错误影响。

用户2026-10-15提供单帧原作截图，原文件保存在`solar_grenade_full_source_closure_run1/reference_user_20261015.png`。它支持黄白亮核、外围橙焰、向上/外散火星及场景遮挡；不能证明各段持续时间或投掷时序。当前MC球面纹理更清晰、亮核与光晕层次仍有差距，下一步检查实际HDR输入/显示转换，不扩展全系统资源扫描。

run45读回实际浮点目标：峰值亮度13.51、3282像素超过单位亮度；直接blit到MC显示目标会截断超亮信息。新增MC光晕合成只从“技能合成后－本帧原场景”的正增量提取大于1的亮度，四分之一/八分之一/十六分之一目标扩散后叠加，位于手部绘制前。阈值、半径和权重为MC设计，非原版后处理参数；原shader/贴图/网格未重着色。run46受用户人工操作影响，实际落点偏为(-4.86,80.025,-0.91)，不在相机内，其无火球画面不能用来评价合成。按用户要求run47重测，实际撞点恢复(0.5,81.234,6.975)，同帧05/05b可见柔光扩展、场景遮挡保留；第100tick退休、第120tick安静期记录为空。图像对照仍是开发诊断，原图逐阶段最终验收未完成。

run48通过实际致死伤害验证：tick6038请求、6039客户端死亡确认且同cast全部退休、6059无collector记录。死亡界面遮挡了远景，不能据这张PNG单独宣称远处每个像素均无残留。该轮施放前只有1张截图；诊断器此前在渲染线程同步压缩PNG，会在相邻图之间推进数个服务端tick。已将PNG编码移至单独写入线程，仍在原渲染帧读取实际像素，退出/用例屏障等待全部文件写完。run49获得松手前age4~7的8张连续实际帧和12张飞行帧，手臂姿态随动作推进；没有原作抬手录像，未把尚未观察到手内亮核判断成必需缺失资源。以上不改变生产动画或技能施放时长。

run50在暗处/台阶近距的同cast施放中触发此前未执行的颜色分支，实际调用D448/D44B时因ABI缺resource_dimensions退出。旧归一化函数在loads全为结构或为空时提前返回，漏掉只采样、不Load的材质。已按实际sample_indexable(texture2d)读取者补维度，不从临时向量猜类型；同时绑定器对未导出维度给出明确错误。当前运行目录为`source_run12`，catalog SHA=`f79a0005feb60518ad3a3ac56e67589f42b42b47161acf7b14fc6b38baf62318`，350阶段仍为同一批；新增/补齐16项ABI维度表（含空资源阶段），所有声明资源的维度均完整。shader/纹理/二进制payload未变；6份模型JSON仅把装包引用前缀run11改为run12，已逐份核对。Java pin和Gradle装包跟随新目录。run11“所选近距后处理可运行”的推断失效，run51实际重跑已越过该分支并完成持续/结束。无资源数量扩张。

run51近距实际画面仍比参考图纹理清晰、亮核偏橙，且无实际受伤的施法者周围出现红色边缘。MC普通归一化颜色目标与原材质曝光后线性发光现通过显式sRGB桥接：捕获世界时解码、合成后编码，float HDR宿主保留其输入域；此为MC颜色策略，未宣称原作色调映射或光影包兼容。run52可见较淡黄的亮核。对红边的HUD归因未被证实，run52只限制方向标记、run53限制全部健康向量后均仍有红边；实际同帧01/03无相应贡献、04粒子阶段已有，05/06仍保留。因此“D518健康反馈导致这些红边”的解释失效，两项限制均已撤回，未改原接收者分支。run53实际浮点场景解码/编码往返最大RGB误差0.0001037，超过1/255的通道数为0，支持颜色桥不改变原场景的判断；不把它当作原作视觉时序验收。下一步沿本次实际低分辨率粒子合成定位，避免再凭颜色猜归属。

run54实际服务端已撞中minecraft:husk，但诊断器误要求实体提供墙面法线而失败；实际GuardianSkillProjectileEntity只有块/屏障碰撞更新法线，普通实体保留向上法线。已按真实消费者改预期为实体所在空间区域，并保留服务端collider类型回执；run55完成同一次实体命中→持续→退休。未因此修改原材质或MC实体碰撞法线策略。该轮当前持久帧没有低分辨率分支，不能继续把红边归给MRT合成。

红边最终由同帧03→首次80C357B7绘制定位。B7材质的RGB来自CPU80C357B4的Generic26 row4，颜色确有源梯度依据；不能任意改成橙色。其实际来源80C357BA属于sequence80C357D6的Work14，仅group10的E729F6E8（faction_relationship标签）值接近0时选择。旧MC桥把本人0、同盟1、其他2当作枚举，未核实返回者。当前image中1650210的实际读取/返回链：1650239比较两队，若相等跳165028B返回1；关系位表假分支1650295返回0；原无效队值分支165029C返回2。故本人0的MC映射错误，且影响施放根/弹体根/持续根的同一属性桥。已统一改为本人或MCisAlliedTo=1，其他=0，无本地玩家=2；MC同盟资格仍是宿主规则，不声称移植原队伍系统。

run56在真实本人施放中实际选中80C357B3→材质80C357B2，不再选择BA/B7；红边由原橙色外焰取代，火星/亮核/台阶遮挡均可见。run57 TP墙面同样保留完整橙焰及火星。run58长抛及真实选择取消通过开发流程。旧run1~55的资源装载、步长、零增益、朝向、挂点刷新等独立归因继续保留；它们的“本人已选对阶段分支”推断明确失效，阶段画面与测试预期改按新映射重验。源CPU/shader/纹理/catalog不因这一宿主错误改变，未改色或补造资产。分层抓取触发器由错误分支B7改为共享持续球面AB，避免把未选中红球当作诊断前置条件。

## 历史验收要求：先完成单技能完整还原（局部禁测已被上方2026-10-15规则撤回）

用户在上述局部交付后明确要求：没有完成一个完整还原之前持续推进；有明确资源缺失时禁止单独测试个别特效；只有单技能所有特效完整后才能测试。以下批次属于该要求提出之前的历史证据，不作为继续局部测试的依据。

当前优先目标为烈日手雷 `2216698406`。继续补齐同技能全部源资源、动态通道生产者、原发射数量与调度、真实阶段分支、几何/材质输入和完整生命周期。缺口存在时只进行原始资源提取、解码、静态研究和接入，不运行单层效果、GPU/MC 预览或局部打包。源资源清单、编译通过或局部可见均不关闭完整技能验收。

2026-10-14 用户指出研究范围已扩散到整个特效系统，后续工作据此收束：从本技能入口沿实际阶段、条件、资源与参数追踪到 MOD 接入。粒子公式、材质、动画、可见时序及使用条件继续按原资源恢复；通用句柄池、线程调度、资源分配、空间索引和音频设备由 Minecraft 适配，不以复刻 Destiny 引擎内部结构为验收前置。已有静态研究保留，但不继续扩展无关引擎机制。

本次静态收口已剔除误按 MRT 输出数量纳入的六个 category19 助手材质；该手雷实际低分辨率粒子走 category7 的 resolution group1。当前运行资源引用固定为 `source_run9`，catalog SHA256 为 `9cdf327c43588ea8acdef50356e0c162f8d9447c7447daa6a44633af6477a8b0`，包含350个shader阶段、209个材质、106项粒子声明、105个CPU程序和60份纹理。run8漏收了早已提取的 A0B0/A165 两张纹理，run9补入其原始native payload与完整mip，生成器现逐条检查所有静态材质纹理依赖。数量是已打入源码资源目录的依赖清单，既不代表独占资源，也不代表每次施放都会执行。

本轮静态文件复核保存于 `build/solar-grenade-full-client/static-source-reference-inspection-run9.json` 与 `static-audio-reference-inspection-run6.json`：818项运行资源文件引用和111个OGG文件的长度、SHA均与当前清单一致，所有非静音音频节点均能解析到媒体。此前60媒体报告只覆盖13个Work6引用的10个sound定义；本轮补入早已冻结的C304BF/A782接触组件声明的6个sound，运行profile现有16个sound定义，SHA为`ebc5424a9c4c2dbff505c355dd254938ce6b99a89e26877ce5f72177e66b859e`。声明候选不强制播放，实际接收者和选择条件仍在接入审查。它们仅证明文件与引用可解析，没有运行音频、shader、JVM或客户端，不代替完整接线与实机验收。

category22 为本技能实际消费的同帧粒子力场，已接在 GPU 出生/更新之前。category15/17 的世界交互/水面目标和模型 stage9 的反射视图在 MC 中没有对应环境提供者，且本手雷没有消费这些前两项输出的下游 shader；因此保留原资源及条件，主视图不额外播放它们。MC 适配的分配、最高细节等级、环境接口必须显式记录，不能以补零方式伪装原资源参数。当前仍在核对粒子运行参数与缓冲传递，尚未开放整技能测试，更未运行局部效果。

资源归属图计数只表示依赖范围：106 项粒子引用中90项在四个已限定根的字段图内可达，16项经 C3293C 条件入口展开；当前正在核对该入口从 C304C0 实际条件到 MC 子实体的接线。355个唯一依赖中349个来自明确 typed 字段边，6个 LUT 来自 Work23 声明边。后者已沿实际颜色权重条件收口：5个可被颜色分支选择，D8A35E 所属 D7CE 仅走径向分支，其颜色条件恒为0；不为了播放清单中的纹理而强行启用颜色分支。证据位于 `solar_grenade_full_source_closure_run1/screen_lut_scope_run1/report.json`。共享资源不称为技能独占资源，字段图可达不表示每次投掷必播。验收依据是完整技能各阶段的内容与接入是否齐全，不能用局部清单“缺失0”表示整颗技能完整。

当前清单为 57 条职业内基础选项、41 个唯一技能哈希：泰坦 17、猎人 21、术士 19，其中 48 条核心主动、9 条移动。全部已有部分 MC 玩法路由，不能据此宣布完整原版技能体系完成。清单语义使用保存的 Manifest `244213.26.06.29.2000-1-bnet.65864`，二进制动作与特效资源使用 `245048.26.10.05.2202.v500_live.main`。

## 本轮实现

- 焕光、井和烈焰之歌的武器增伤取最强有效来源，保持各施法者独立清理；轻质飞刀焕光可增强黄金枪。
- 烈焰之歌为范围和视线内友军回复近战、手雷、职业技能冷却，重叠来源不重复加速；回复速率明确属于 MC 适配。
- 治愈手雷对受 PVP 保护的友军使用一致的碰撞与治疗规则，排除投掷者自身的出生碰撞。
- 利刃弹幕的不同服务端刀弹不再被共享受伤冷却吞掉伤害；重复碰撞、失效或取消后的回调继续拒绝。
- 黄金枪神枪手的成功付费精准射线生成既有能量球，穿透和精准击杀去重，沿用既有总量上限。
- 烈焰手雷的短传输窗口与原粒子寿命分开维护，切换、死亡或清理通过同 identity 的 `impact_stop` 退休出生层。新增协议为 **29**，客户端和服务端需使用同版。
- 导入 41 个官方烈日技能图标，接到五个基础选择槽。原下载、Manifest 路径及 SHA 保存在 `solar_official_icon_import_run3`，仅做 UI RGBA/尺寸转换，没有生成或重画图标。
- 烈日手雷 A7BD 第九粒子使用原出生、更新、prepare 程序及原三维纹理。额外读取 GPU 坐标和有限值，避免仅凭派发成功漏掉错误。
- 铝热与烈焰手雷分别接入自己的原粒子层：`3969294337 / field_start / 80C39471`、`2202441959 / impact / 80C3589B`，一次出生、不续生，原 5 秒粒子寿命保留。

逐技能玩法与缺口见 [玩法覆盖报告](SOLAR_GAMEPLAY_CONTINUATION_2026-10-13.md)。七种其他手雷的直接引用、47 个 CPU 程序、94 份 shader 阶段、251 个原 mip 及输入缺口见 [原特效接续报告](SOLAR_EFFECTS_CONTINUATION_2026-10-13.md)。源转换数量不表示对应技能已经接入或实机验收。

## 已执行验证

最终服务端批次 **44/44 GameTest 通过**，包含本轮八项回归。`solar_gameplay_continuation_run2` 保存 17 项最终生产、测试和数据输入及实际完整日志，输入漂移为 0。先前 42 项批次保留为修复撞击终态之前的证据。

烈日手雷第九层的单客户端批次通过：一次正常付费 C2S 施放；早、晚 GPU 观察均为 64 颗活粒子，无非有限状态或绘制值，最大绝对位置分别 4.250/4.792 源单位；113 次 Compute 派发、68 次绘制，原 0.75 秒寿命结束后无续生，真实场地结束和退出清理通过。实际资源管理器核对 524 个唯一资源 SHA，60 项自制资产缺失；三职业五槽共 57 个实际选择项的图标非空且可加载。

该批 4 张原始截图均已查看：施放时可见斜向橙焰与展开球面，球面下半部被地面截去，前后图没有相应亮层。第九层贡献尚未逐层隔离；这里通过的是组合可见性及第九层 GPU/生命周期检查。短时球面和火焰不能当成完整持续火场，也不构成本人 FP、TP 动作或真实多人验收。

实际字节归档位于 `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/solar_grenade_a7bd_gpu_actual_run2/`，原回执 SHA `bd0f0487a5512869511e999cd6c31eceaf7c9c4f7b7805b6c1653b0ff2c08a94`，归档 manifest SHA `ac09c20971827772f7e1601aa84deeedc5c362f6abd4483b15d4ed58d94223b7`。

铝热和烈焰手雷的最终独立两例客户端复查已通过，6 张原始 PNG 全部逐张查看。烈焰首例保留原 5 秒寿命自然结束；第二次正常付费施放后，通过真实 C2S 烈日→电弧切换收到同 identity 的 `impact_stop`，12 tick 无新增提交。铝热在服务端 tick257470、busy0/abilityCast0 且场地源层仍活跃时发送正常 C2S 选择请求，同 id5 的 `field_stop` 于 tick257471 到达；其后 13 tick 无提交。第二次正常付费铝热施放后施加实际致死伤害，死亡后 12 tick 无提交。最后退出世界，出生、事件与去重状态均清零。

两例共 652 次源绘制，524 项资源 SHA 一致、60 项退役资源缺失，原资源与生产源码没有为了本轮重跑再次修改。原回执 SHA `7b86636f5cfa01f4aff36490cbb68625d34a579ace63e7e569512e3b028d7420`，字节归档位于 `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/solar_other_grenade_actual_run3/`，manifest SHA `94185f030237735d388fee5d842c6565756367208ac4578bf95561fcaca48380`。前两次失败分别保留，未被后续通过覆盖。

人工观察：烈焰 during 中央有小橙黄/白亮点，铝热 during 中央有很淡的橙色斑，before/after 无相应亮层。铝热 before 已存在青色平板及远处命名 NPC，它们没有本层归属证据。这里仅确认两个原版局部层的有限可见性，未得到完整烈焰光束、多目标表现或铝热火墙；没有 D2 同期对照，也没有重新验收本人 FP/TP 动作或远端多人。

## 当前生产审查包

生产 `compileJava processResources jar verifyGunDataParity` 已通过，未启用 gameTest 源集。实际 JAR 中 524 个契约资源 SHA 全部一致，60 项退役资产、旧 guardian_effects 目录及 QA 类均缺失；另将 2120 个 main 编译类和 7 份 guardian 数据逐字节与包内条目核对，全部一致。

审查包为 [destiny2mod-1.0.0-native-skill-cleanup-review.jar](../art/abilities/d2_skills_245048_20261010/skill_effects_20261012/solar_continuation_package_run1/destiny2mod-1.0.0-native-skill-cleanup-review.jar)，1,307,086,830 字节，SHA256 `5003616480d48c246d251826a1a895329f26f386b5d9d1f45be5e6be94c24c31`。资源/退役核对见同目录 `receipt.json`，编译类/数据核对见 `compiled_inputs_verification.json`。原 build/libs 包已另存备份。本包只作为当前实现审查交付，完整烈日验收仍为 false，未安装到正式实例。

## 失败记录与剩余范围

新两手雷初次出现哈希/名称误配，已按官方清单和实际 MC 行为校正并保存旧安装证据。第一次统一客户端在资源加载时发现空 Generic 表被错误拒绝；修复只允许原程序确实不消费 Generic 时使用非 null 空表，没有补造输入。两手雷第一次测试另因 QA 读取退役资源对象格式出错而在用例开始前停止，0 技能、0 截图；第二次铝热截图时仍有 2 tick 忙碌，下一 tick 发出选择请求后始终未切换，根据保存状态及选择合法性路径判断为过早请求被拒，未直接观察 handler 瞬间状态，整个批次仍记失败。修正测试等待合法可切换阶段，不放宽生产合法性规则。Gradle exit0 没有被计为通过。打包首轮未带本机 AF_UNIX 回退而在 Gradle 建立本地连接时失败，补回同服务器/客户端使用的进程局部回退后构建通过；两份日志保留。所有原冻结、回执和日志分别保留。

完整烈日技能仍未验收。其余五种手雷的动态通道、Generic、原 mesh/segment 或 Compute 输入，部分近战的原分支，持续超能攻击/循环动作和持物，以及原发射器阶段、数量、调度、完整材质/后处理、真正远端多人和光影包兼容均有缺口。原版金枪模型、完整持续火场也没有因本轮源层可见而关闭。原版未知输入不填零，缺失效果不用自制特效替代。

当前正式游戏实例未替换；已安装的旧 JAR 不会随源码修改自动更新。
