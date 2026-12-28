# 原版空中动作资源与源码接线

后续当前基础扩展见`NATIVE_BODY_TARGETS_RUNTIME_2026-10-12.md`：本页为前一批26条件转换/25原身体owner文件/5默认分支的历史范围。新批保留它们，追加18公共目标采样和19份MC关节适配，扩展42配置/16默认分支；28份仍未绑定，原版IK、最终持械与实机仍未完成。

状态仍为进行中。245048本批44个唯一片段已提取；26个条件primary姿态已转换，16个接受72控制、9个接受42控制、1个仅接受19控制。25份具备全部MC身体角色owner，安装为运行资源；5份接上源码播放，20份尚未绑定实际状态。18份骨骼组不匹配资源保留原始数据。没有编译、打包、启动游戏、本人1P/3P或多人验证，完整原版组合仍为0。

此前28个地面循环保持接线。原162条研究动作、模型与骨架全部保留，另存研究BB188条；原77段技能BB和用户批准的A9F9不改。本批移动统计不增加四元素技能完成数。

## 可复查来源

本批源安装仍为`E:\SteamLibrary\steamapps\common\Destiny 2`，EXE为`245048.26.10.05.2202.v500_live.main`。使用既有冻结源锁，未混入86657或旧格式假设。

`native_airborne_20261012/reference_index.json`保存身体实体`80C304B0` → 自有移动组件`80C3AB55`（实例80806402，定义80806400）→ 64字节移动记录中的成对动作键 → 自有动作组件`80C2FFB0` → `80C2FF9C/80C2FF98` → 选择表行与Hash64 → 物理源包/记录偏移 → 动画 → 当前`80C3AC72/80C3ABDE`控制rig/骨架。

202条物理动作引用、756个静态上下文探针、44份唯一片段及8份核心资源，均由`raw/extraction_20261011T172116067.json`重新提取。动作键的`double_jump`、`airborne`、`glide_activate`、`glide`、`glide_deactivate`是精确FNV前像；源字符串、移动记录字段的运行角色和实时调度仍未恢复。三个未命名键8FDF3CA7、470A647E、28789836保留哈希，不按26/11帧长度猜成起跳/落地。

`land_hard`另外来自身体动作表，未建立AB55绑定或原版落地严重程度阈值；其AD46片段组不匹配。本批没有新增原版着地接线。FF9D/FF9E地面循环也没有因传入airborne注册词而计为空中片段。

## 已接源码的范围

| MC上下文与动作 | 源片段 | 当前接线 |
|---|---|---|
| 徒手猎人二段跳 | AA10 | 现有服务器HUNTER_JUMP身份和窗口内播放 |
| 持项目SourceBowProfile弓的猎人二段跳 | AABD | 同上，独立原版持弓片段 |
| 持弓空中基础身体姿态 | AAA1 | 无身体动作或仅原版上身技能时作为下层 |
| 普通持弓术士滑翔起手 | AAB7 | 现有action38的起手身体段 |
| 普通持弓术士滑翔持续 | AAB8 | 同一action38内接续，源loop=0，末帧保持 |

同一持械上下文三职业×两性别共6个静态选择结果一致，才合并为配置。职业能力的触发资格仍由现有服务器实现决定。超能专用动作不替换为普通空中片段；没有扩展尚未实现的元素跳跃逻辑。

AABB滑翔收招虽然四个组与当前rig相同，实际仅接受19公共控制；前臂/小腿等身体owner不齐全，未安装或绑定。Java保留有源可用时的action39接线入口，但当前配置没有合格收招，不计作已接入。9个42控制片段的30个缺席控制为手指，身体owner完整；两种情况在`staged_run1/body_owner_audit.json`分别记录。

25份运行文件不等于25个状态完成。其余20份当前rig可表达的身体片段保留Hash64/选择分支/源loop，因未满足当前已知MC上下文或阶段绑定而未用于播放；没有拿其他分支外观相似的收招代替AABB。

## MC播放与身体组合

沿用PlayerAnimator的100基础层、110动作层、现有动作身份/开始tick/取消/追踪机制；新增资源契约`guardian_airborne_profiles.json`，无新增依赖或网络包。`NativeGuardianAirPose`给皮肤、护甲和关节返回同一身体采样，BendyLib不重复弯折。空中上身技能以同一骨盆参照组合胸、肩、手臂，保留源基础的腿部；AD81仍为身体动作并抑制该下层。

以下均为明确的MC适配：二段跳和收招按既有服务器动作窗口归一化源时间；滑翔起手时间采用源帧×20/30，随后两tick四元数过渡到持续段；非循环持续段保持末帧，不擅自循环。空中基础段按观察到离地的时间推进并保持末帧，原版是否按速度/状态参数采样仍未确认。动作入口/退出使用MC的2/3 tick权重，身体方向使用现有render-scoped面对视线规则，均不声明为原版调度参数。

没有把客户端根运动再次加到实体位置。服务器位移、能量、跳跃次数、冷却、伤害和技能事件时点未改动。晚到的现有动作仍按同一开始tick采样；死亡、换世界、资源重载、落地、取消沿用身份清理并释放视觉缓存。这些源码路径尚未通过多人游戏验证。

源身体片段只用于本人第三人称与远端身体。本人第一人称仍待独立原版转换；本批不将TP目标复用为FP手臂。武器瞄准、射击、换弹等未恢复层暂时交还既有系统，最终持械握点、原版头部注视、FP镜头及武器约束仍有缺口，当前MOD持械姿势从未作为重定向参考。

## 重复执行与余下工作

工具均在`tools/destiny_skill_assets/latest/`，输出目录须为新目录，保留执行脚本、SHA、源NPZ与原始键：

```powershell
python -X utf8 -B tools/destiny_skill_assets/latest/collect_native_airborne.py --out <新目录>
# 用现有read_tags.ps1与冻结source_lock_extended.json提取tags.txt到该目录/raw
python -X utf8 -B tools/destiny_skill_assets/latest/collect_native_airborne.py --out <新目录> --finalize
python -X utf8 -B tools/destiny_skill_assets/latest/convert_native_locomotion.py --domain airborne --index <新目录>/extraction_index.json --base <保留的162条BB> --out <新转换目录> --matching-groups-only
python -X utf8 -B tools/destiny_skill_assets/latest/stage_native_airborne.py --conversion <新转换目录>/output_index.json --out <新整理目录> --install
```

整理器拒绝覆盖内容不同的运行文件或契约。转换器完整保留输入BB；未知组不改哈希或强送。

非弓legacy53问题追加有界搜索：全安装中与当前8032字节rig wrapper相同大小、排除已查021D包的126份资源均已提取；得到24个rig，无19+53目标组。`native_locomotion_extended_20261012/same_layout_rigs_run1/`保存筛选、提取与结构回执。这只排除该大小集合，不能称全安装不存在，也不能据数值相似或骨骼排序重标源控制。

余下：非弓完整方向/低速/蹲伏、非弓空中身体、真正基础起跳/着地及未命名阶段、合格滑翔收招、20份状态绑定、外部IK/辅助混合、原版完整持械/瞄准/射击/换弹、独立FP、四元素剩余技能，以及批量工作后的统一编译和本人1P/3P/远端多人验收。当前仅记录源/源码进展，不是基础移动或四元素体系完成。
