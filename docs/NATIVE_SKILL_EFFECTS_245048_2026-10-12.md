# 新版技能特效与世界投射物模型（2026-10-12）

本轮检查并导出245048的技能自有特效资源，同时把已确认同技能的原版刚性mesh接到实际MC投射物显示。原版粒子系统没有因此完成移植；下面分别记录几何接入和粒子解码边界。

源目录 `E:/SteamLibrary/steamapps/common/Destiny 2`，EXE `245048.26.10.05.2202.v500_live.main`，SHA256 `cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3`。新导出前后检查EXE、Tiger、源包header和长度，与 `art/abilities/d2_skills_245048_20261010/source_lock_extended.json` 相同。没有使用86657脉冲研究。

## 世界投射物几何

`GuardianSkillProjectileRenderer`读取真实MC投射物实体的同步inventory hash、位置和速度。`NativeSkillMeshAssets.worldMesh(hash)`从已通过源body/mesh/纹理/socket SHA检查的TP绑定读取同一技能身份；FP绑定不会成为世界模型来源。一个技能有多套不同模型而尚未提供子类型选择时不任取其中一个。

当前近战投射物可直接显示：权衡飞刀 `4016776975`、飞刀戏法 `4016776972` 使用 `80CEC971→80CEAD23` 原刀geometry和材质；圣盾投掷 `4220332374` 使用 `80C3114F→80C36008` 原投射盾geometry。飞刀戏法每个独立MC刀实体显示一把原刀，没有自造刀模型。

投掷飞锤 `852252789` 追加查清确切配置：源item `80DE1114` 的local key `CE3240C0` →wrapper `80C30E52` →自有modifier `80C30E50` →typed `8080386B` ordinal31@12680（同key）→typed value `80803685@16480` →+40原hash64 `CA7D21F2931E0000` →entity `80C38BC4` →model `80C34258`。这条同key modifier引用独立于main共享默认项，不能只凭默认项认定绑定。7个该链资源已从当前游戏新鲜提取并核对旧缓存相同。已有asset保留历史文件名 `throwing_hammer_shared_default`，源配置证明在 `throwing_hammer_exact_key_proof.json`。1条AB1D/primary socket绑定已stage到 `throwing_hammer_stage_run1/new_bindings.json`；由主代理统一合并live registry后，worldMesh通过准确inventory hash自动使用该mesh。没有借烈日之锤超能模型。该项材质仍为原slot0的部分移植，实时选择/世界旋转/原版完整粒子未称已恢复。

世界pass不应用人物手腕、grip逆矩阵或cast socket。源坐标转换仍为 `[y,-z,-x]`；飞刀实际长轴为MC `−Y`（原几何轴向长度约0.433m），在MC适配中沿服务器实际速度，盾保留原XZ盘面。风起云涌长杖MC适配轴同样为−Y，其他唯一同技能mesh默认以−Z沿速度。此处的方向是明确的MC模型帧适配，原版投射物前向、旋转控制、attachment/显隐调度尚未解码。不整体旋转人物、不把手持坐标误用到世界坐标。

几何绘制复用已接mesh材质路径；材质的normal/GBuffer、时间/视角项以及透明/扭曲层原有缺口仍存在。没有为这些原模型增加伪造原版发光或颗粒。

实际释放时的手中显隐另由 `GuardianSkillReleasePacket` 驱动：服务器确认玩法release之后发送actor ID、完整packed cast identity、技能inventory和server tick；客户端只隐藏同一actor对象、同cast、同inventory的FP/TP手持mesh，不隐藏已飞出的世界实体。`NativeSkillReleaseClient`允许release先于START到达；旧cast和重复包不影响新cast，actor替换、死亡、切world和断线自动清理。FP的技能身份由其精确item-prop证据SHA与TP源body inventory连接，当前四条独立FP没有借用TP动作/曲线。预览不发送玩法release包，因此仍可看完整动作。这里同步的是实际MC玩法事件；源命运2释放事件语义未确认的条目仍未冒称原时点，不按动画百分比猜显隐。

## 可复查原版粒子链

证据目录为 `art/abilities/d2_skills_245048_20261010/skill_effects_20261012/`。`owned_run1/skill_owned_effects.json`记录：技能定义/条件配置 → 所属wrapper → typed组件 → hash64原始实体引用 → 实体自有组件数组 → EntitySequencer → `808067B9`粒子引用数组。技能到prop是已确认配置引用，实时条件选中和原生释放阶段仍单列未验证。

| 技能 | 自有FX组件 | 原粒子声明 | 当前解码状态 |
|---|---|---:|---|
| 圣盾投掷 | `80C3114F→80C36022` | `80C36016 / 80C3601F`，2个 | 前者表达式解码；后者程序 `80C36019`遇到未支持opcode `0x5D@0x25` |
| 风起云涌 | `80C34DEB→80C3CDBB` | 7个 | 6个表达式解码；`80C3CDAF→80C3CD99`遇到`0x5D@0x2B` |
| 狂啸冰镰刀 | `80C392BD→80C31EB3` | 7个 | 7个表达式解码；host输入、发射和分支仍未恢复 |
| 沉默冰镰刀 | `80C392C8→80C31942/80C31945/80C31950` | 本次自有序列无直接粒子引用 | 不推断技能没有特效，外部归属尚未追踪 |
| 权衡飞刀、飞刀戏法 | `80CEC971` | 该prop无自有EntitySequencer | 不把其他刀或火花粒子归到此技能 |

新鲜导出16个粒子声明、14个程序、15个材质；30份原DXBC和30份HLSL保存。12个独立程序得到表达式树，对应14/16粒子声明；另2个具体程序失败原因保留。18个唯一原纹理输入全部导出，包括 `80C3A6E0` 原cube DDS、六个DX face和mip链；cube没有单张D2 file是正确结构，不是缺纹理。`inputs_run5/particle_input_index.json`是最终审计，额外逐个核对程序metadata类型80806927和原始SHA；run1为提取前计划，run2为初版cube审计失败，run3的cube单张file判定已被run4纠正，保留原记录。

序列节点start只表示该源序列局部偏移，不能作为技能释放时点。每个节点的parent、name hash、源offset、粒子和包信息均保存，未知name不编造名称。粒子host_scalar、bank读取、named channel（例如风起云涌 `BBE0B10F`）保持显式；没有把未知bank默认为0或用手写发射器冒充原发射。parent gate、实时分支、宿主附着、emission/lifetime/size/color调度以及材质runtime尚未完整移植，因此本批原版粒子全部为“已提取/部分表达式解码，尚未接入”。

现有 `ArcClassVisuals`、`SnowstormEffects`、`SkillVfxPrototypes` 与新投射物的普通MC粒子/命中特效属于MC适配表现。旧 `ArcGrenadeFx` 和脉冲HTML的来源版本与真实技能调度边界不因此改变，不计为新版完整原版特效。

## 复现与边界

- `tools/destiny_skill_assets/latest/audit_skill_effect_owners.py --out <fresh directory>`：精确源配置/实体组件/序列粒子归属与请求表。
- `extract_locked_skill_effects.ps1 -Action tags|materials -TagList <request> -OutputDirectory <fresh directory>`：当前安装锁定下的原始粒子/程序/材质/纹理导出。每次操作有源锁前后回执。
- `inspect_skill_particle_inputs.py --owners <skill_owned_effects.json> --particles <particle_run> --programs <program_run> --materials <material_run> --out <fresh directory>`：表达式、材质、纹理输入审计，未支持opcode记录为未解码。
- `audit_skill_world_mesh_contract.py --out <receipt.json>`：核对world几何的技能身份、SHA和多模型选择边界，不重播身体动作。
- `publish_skill_mesh_bindings.py --throwing-hammer --out <fresh directory> --install-sockets`：验证投锤精确同key modifier引用并stage绑定，不覆写live registry；统一合并使用既有merge工具。

客户端模型显示不参与伤害、能量、状态或实体位移；实际投射物合法性、轨迹、命中和寿命由服务器实体负责。编译、资源复制、静态合同检查分别由本轮统一验证记录；本文不把源码接入或解码清单称为实机/多人验收。
