# 四元素共享手雷投掷动作接入

本批接入动作，不宣称完整手雷或四元素体系完成。沿用精简MC基础，新增4个第三人称片段、2个独立第一人称片段，覆盖26个手雷物品定义、三职业78条目录记录。没有逐种重复制作动画，没有构建、打包、重播已批准动作或实机验证。

## 实际接入

| MC动作身份 | 身体片段 | 独立FP片段 | 使用范围 |
|---|---|---|---|
| 70 | 80A8A67C | 80A8A59B | 猎人/泰坦，站立及空中普通投掷 |
| 71 | 80A8A663 | 80A8A59B | 猎人/泰坦，蹲伏投掷 |
| 72 | 80A8A6AD | 80A8A59C | 术士，站立及空中普通投掷 |
| 73 | 80A8A764 | 80A8A59C | 术士，蹲伏投掷 |

身体分支由原版注册的职业、站蹲条件树得到；MC服务端在起手时冻结选择，发送已有START/STOP身份，本人和追踪者读取相同动作。空中使用对应普通投掷是MC适配，不声称另外恢复了原版空中分支。斜向不增加投掷变体。

K页手雷槽可选择这些条目，Z使用现有手雷键。现有电弧手雷13条职业内效果入口继续使用原MC冷却、服务端投掷/碰撞/伤害与释放时点；普通电弧手雷为26 tick施法/tick7投出，猎人弹跳手雷为20 tick/tick8投出。动画身份替换，服务端逻辑动作6及原调度仍保留，不以动画长度重算投出时点。其余65条记录只有投掷动作，UI明确提示效果待接入，不扣虚构能量或制造近似原版特效。

新增选择按职业/元素保存，服务器校验范围。未实现的泰坦/术士弹跳手雷走动作入口，不错误退回先前选择的脉冲手雷。自然结束、取消、死亡、世界/职业/元素切换沿用现有authority及Cast所有权清理。滑翔覆盖/恢复识别新的投掷身份。协议源码为25，仍未统一构建或部署。

第一人称使用独立FP资源、手臂重定向及已有手臂绘制入口。修正旧镜头分支优先级：具有独立FP资源的动作不再强制切第三人称，这同时使已接入的10个FP近战动作能进入其原有绘制入口。没有重转或覆盖这10份资源。第三人称使用上身覆盖，下身继续基础移动/跳跃；身体、皮肤和护甲使用已有连接组合。

## 引用证据

版本为`245048.26.10.05.2202.v500_live.main`，来源目录、EXE/包指纹沿用`source_lock_extended.json`。Manifest目录版本244213单独保留。以下路径相对`art/abilities/d2_skills_245048_20261010/grenade_action_batch_20261012/`。

- `owned_routes_run1/reference_index.json`：21项精确物品参数路径。物品自身inventory/40字节属性 → 条件wrapper实际成员 → 366D modifier的精确参数键/367D值 → 当前668FE0读取的D20/D24状态键 → 8079804B → 身体实体80C304B0实际自有FFB0/FF9C/FF98 → 注册条件树 → 一致的16字节handle → Hash64物理包行 → 四段动画。202份本批原始输入与4段动画有新鲜版本锁提取回执和SHA。
- `default_conditional_followup_run1/reference_index.json`：另外5项。破碎手雷和治疗手雷的364D内嵌365C默认键，经实际668B70→180A360默认初始化复制到D20/D24，再由同一getter读取。保存当前类型365C的不可变descriptor身份、实际代码字段/汇编和默认原字节；离线镜像中runtime类型号未初始化，未伪造执行初始化。
- 冰川、暮域、急冻的默认item参数为空标识；各自手雷配置实际拥有的366D/367D条件行在12FD5473请求下写入同一8079804B。这些wrapper在手雷类别内具有唯一物品owner，也被相关星相引用。**已确认所属配置中的条件动作链，未确认原版当次请求/可选modifier被选中。**没有把空item参数写成等于12FD5473，也不声称它们与21项精确物品参数绑定具有同一证据强度。MC普通投掷使用该已绑定条件片段，真实原版分支条件继续留缺口。
- `independent_fp_run1/reference_index.json`：沿已有当前物品自有WeaponSkeletonEntityD2字段 → 独立FP实体80C34923 → 自有骨架/rig/动作组件 → 同一8079804B → FP职业分支 → 两份独立Hash64动画。与身体片段分开提取、解码、重定向，不共用身体转换结果。当前所有权证据仍限该具名武器FP actor，不将其外推为所有原版武器/视角组合已验证。

`independent_fp_run1/class_binding_addendum.json`另记录FP的20维条件与MC职业映射。FP自有武器registry没有20维，原版该维的host/provider未确认；MC使用精确职业FNV及已提取身体registry中的职业祖先关系映射三个条件，其中泰坦匹配050F2FB4祖先。没有声称在FP自有registry中执行成功，也不继续追查无关消费者来阻塞已绑定动作。

这些链证明静态默认或条件资源绑定，不代表已在原游戏观察激活、阶段、投出事件或实时完整混合。片段marker继续保留未知含义；没有把它们指定为原版投出时点。

## 转换与编辑工程

4段身体primary各59个半源帧采样点。猎人/泰坦两段实际在场S/R/T各12控制，术士两段各61控制；按已接受owner导出上身，并保留源参考的肩/头FK位置，不把C8参考当作新增动画。下身及世界根运动不加入投掷覆盖。原骨骼无法表达的腕/手指、独立扭转及辅助层仍有损失。

2段FP各59点；原版接受72项主控制，4项武器尾保持真实C8。使用原FP绑定骨长、相机provider默认以及既有MC双骨约束，保留逐帧残差。原版实时相机/FOV/IK、手指/腕部细节和其他武器actor变体仍未恢复。

时间为`MC tick = source frame ×20/30`编辑/播放适配。MC动作寿命由现有服务端Cast决定，FP与TP按同一个Cast相位采样；该适配不是原版帧率或事件秒数证明。

- `converted_run2/guardian_skill_release_batch.bbmodel`：保留精简MC工程72条动画、模型/骨架/定位骨及关键帧，再追加4条，共76条。原386条研究工程和A9F9原名/内容不覆盖。
- `independent_fp_run1/converted_run1/guardian_native_independent_fp_melee.bbmodel`：单独的2条FP投掷编辑工程；文件名沿用转换器历史名，内容为本批投掷。
- `combined_FP_run1/guardian_skill_release_batch.bbmodel`：将原10条独立FP近战与本批2条投掷合并为12条检查工程，模型/骨架与每条动画内容相同，原两个输入不覆盖。不是把身体79条转作第一人称。
- 生产目录新增4份身体JSON、2份FP JSON；FP契约追加4个身份映射，原10个身份保留。没有引入新的动画依赖。

`converted_run1`首次在含空weapon定位骨的目标组严格检查处退出，未生成动作；记录保留。转换器只允许已有的空定位骨位于rightArm__bend下，其他目标组检查保留；`converted_run2`一次解码4段成功，不重复转换已有技能。后续5项引用补充没有再次解码动作。

## 复现入口

1. `collect_named_melee_actions.py --categories grenade --prepare`生成缺失组件请求；`read_tags.ps1`按source lock提取。
2. `collect_native_grenade_actions.py --out <新目录>`生成确切输入请求，提取至其raw，再加`--finalize`解析21项并生成4个clip请求。
3. `collect_native_grenade_followup.py --references <reference_index.json> --out <新目录>`补默认/条件5项，复用已提取字节。
4. `prepare_native_grenade_conversion.py --references <最终reference_index.json> --clips-raw <4段提取目录> --out <新目录>`生成四项去重任务；再用`convert_named_melee_batch.py --routes <conversion_routes.json> --specs <conversion_specs.json> --base <MC精简BB> --out <新目录>`批量转换4段。
5. `collect_native_grenade_fp.py --body-routes <reference_index.json> --out <新目录>`，提取并加`--finalize`；再用`decode_native_melee_fp.py`和`retarget_native_melee_fp.py --arm-constraint mc_two_bone --action-map <action_map.json>`。

转换路由、配置、解码日志、原始回执和工具快照随批次保存。物品映射的5项后续证据单独补充，不改写21项和4+2段的冻结转换回执。

## 继续保留的缺口

本批实机、第一/第三人称、追踪者/多人验证均为0。65条手雷效果、原版释放时点及条件激活仍缺；手持投掷物模型、原版手部握持和实时投影仍未还原，当前FP只绘制双臂。脉冲手雷研究`art/abilities/d2_pulse_86657/`未覆盖。剩余职业技能、近战、超能/持续攻击和主动星相动作继续接入，不将本手雷批次当作四元素完成。动作齐备后再统一构建和实机验收。
