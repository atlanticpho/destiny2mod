"""Semantic coverage ledger. A source identity reference is never full parity."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import collections
import csv
import json
import re

ROOT = _project_path(Path(__file__)).resolve().parents[2]
OUT = _project_path(ROOT / "build/perk-completion-20261008")
SOURCE = json.loads((OUT / "pending-research.json").read_text(encoding="utf-8"))

# name: executable behavior; remaining native parity gap. Empty gaps still do
# not imply native visual/engine parity: the global MC adapter applies to all.
RULES = {
    "Unrelenting": ("5秒内按敌阶累计100%，恢复65/70源HP并启动实际恢复", "恢复速率复用现有MC护甲曲线；非原版生命恢复曲线"),
    "Voltshot": ("击杀后5.3秒内完成装填，7/8秒下一次命中消耗并施加共享Jolt", "Jolt为非武器归属电伤；源电弧视觉未绑定"),
    "Elemental Honing": ("携带时累计五种真实元素命中，独立PvE/PvP/动能伤害表，20/23秒且满层不延长", ""),
    "Well-Rounded": ("真实手雷/元素近战/超能入口累计两层，15秒范围/稳定/操控点数", "当前已实现职业技能均为ARC，未伪造其他职业元素"),
    "Repulsor Brace": ("真实虚空减益击杀，45源HP虚空罩8/10秒；罩部分PvE减伤70%", "减益来源限目前共享状态消费者；源视觉未绑定"),
    "Keep Away": ("15米无敌人时范围+10、装填+30/35", "原生精度锥增长基础曲线未解，未消费增长项"),
    "Genesis": ("匹配元素PvE护盾实际受击生成1发，真实破盾从有限备弹补满", "没有勇士屏障实体，不称已还原反勇士"),
    "Assassin's Blade": ("击杀增伤15%持续5/5.5秒，移动上限buff收起仍保持", "原生速度上限换算为MC基础属性比例，未替换MC移动物理"),
    "Dynamic Sway Reduction": ("实际按扳机生命周期累计最多10发稳定点数，松开清零", "原精度初始锥与每发锥增长基础缺失；增长API未完整消费"),
    "Offhand Strike": ("击杀7/8秒腰射稳定+30、距离乘1.45", "精确辅助锥+3度API未贯通；原95%初始/增长锥项未完整消费"),
    "Dual Loader": ("实际单发装填消费者每次多装1发，有限备弹与弹匣上限保持", ""),
    "Discord": ("其他武器击杀后ready激活7/8秒，ADS时长/精度乘0.75、空效+30；原发击杀每次齐射只返一次弹", "ready可用窗口采用5秒MC调度；无源窗口值"),
    "Envious Arsenal": ("两把不同其他武器实例造成命中后，实际ready从自身有限备弹装填", ""),
    "Perfect Float": ("连续交战6秒激活空效+30、真实受击抖动乘0.65，10/12秒", ""),
    "Shot Swap": ("每杀+2层最多6层，draw/stow时长乘0.7/0.65，每次收起耗1层", "最新原文操控100?不可靠，未当成确定点数接入"),
    "En Garde": ("刀剑ready后1.5/2秒增伤30%", "重复ready间隔采用额外2秒MC保护；原重复门槛未知"),
    "Meganeura": ("精确命中三层，精确杀敌7.5米范围；PvE123.89/173.6/207.57", "PvP第二/三层未公布，仅复用已知95.3基础；未称完整PvP"),
    "Opening Shot": ("3秒冷却第一发范围/辅助点数、初始精度，特殊弹减半并向上取整；不可变齐射快照", "原精度锥增长基础曲线缺失，增长API未完整消费"),
    "No Distractions": ("按实际ADS输入独立计时1/0.9秒后真实flinch乘0.65，射击不清除，退出ADS清除", ""),
    "Pugilist": ("击杀近战能量10/11%，狙击/霰弹/融合翻倍；近战命中操控+35持续3秒", "无偃月武器接口；按已实现ARC所选技能chunk换算MC冷却"),
    "Swashbuckler": ("武器击杀加层，真实近战击杀五层，4.5/6.5秒分层增伤，收起清除", ""),
    "Relentless Strikes": ("三次原发付费刀剑命中生成1发，免费挥击及secondary不生成", "快速命中间隔采用2秒MC窗口；未验证所有剑框原生门槛"),
    "Valiant Charge": ("仅真实格挡命中触发1/1.5秒下一挥击突进范围乘1.8", "格挡同时恢复队友生命未接通；原范围/治疗数值未知"),
    "Killing Wind": ("击杀移动+50/操控+40/范围+20、距离乘1.05；5/5.5秒并延长至上限8秒，收起清除", "Mobility按原walk表比例作用MC移动；不增加独立sprint速度"),
    "Heal Clip": ("击杀后完成装填，自身Cure2、15米实际队友Cure1，共享治疗状态", "装填可用窗口5.3秒为MC调度；Cure战斗模式用最近受玩家伤害上下文适配"),
    "Trickle Charge": ("获得Bolt Charge有限备弹装填10%，放电20%，携带收起同样生效", "热量武器清空heat的专用消费者缺失"),
    "Osmosis": ("真实手雷使用临时匹配手雷元素，一次有限装填50%，收起恢复原元素", "原动能被动伤害加成移除未有对应源基础消费者；强化+5操控仍走investment"),
    "Slideways": ("真实滑铲从有限备弹装15%，3秒操控+30/强化33，0.5秒重复间隔；强化身份共用相同生命周期", "原文稳定15?/强化17?未确定，未接；强化hash2396422520不在旧93候选集合，另列来源"),
    "Slideshot": ("真实滑铲有限补15%，下次原发范围/稳定+20/22，2.5秒窗口，0.3秒重复间隔", ""),
    "Burning Ambition": ("已灼烧目标每0.5秒施加已知附加层；未灼烧目标按武器类型/弹匣累计触发共享Scorch", "首次施加量和3秒累计窗口未完整公布，复用已知附加量/MC窗口；非完整原生算法"),
    "Box Breathing": ("实际ADS独立计时1.5/1.4秒，下一次原发精确伤害按斥候/重狙/其他分档，射击重置自身timer", "辅助距离1.1 API未实际消费；未还原所有狙击框专属例外"),
    "Gutshot Straight": ("ADS身体伤害按类别乘1.2/1.1，辅助锥乘0.85/0.9进入实际碰撞容差", "MC碰撞容差是明确适配，非原生瞄准磁性算法"),
    "Zen Moment": ("命中累计独立状态并公开visualShake衰减参数", "visualShake尚无原始基础shake消费；类别层数/原抗flinch量未完整核实，不算效果完成"),
    "Cascade Point": ("其他武器击杀或按类别精确命中蓄能，ready后2.5/2.75秒实际开火间隔乘0.6，微冲/机枪0.7", "ready窗口5秒使用MC调度；原生类框例外未全验证"),
    "Aggregate Charge": ("共享真实目标减益计数，每种增伤10/11%，最多3种", "减益全集仍限当前MOD实际拥有的元素消费者"),
    "Energy Transfer": ("持剑真实格挡/未挡受伤均按每源HP不同百分比恢复职业能量，强化单列", "仅已知职业chunk采用原系数；未解职业chunk明确按MC1适配"),
    "Surrounded": ("15米3敌激活并保留1.5秒，直接/爆炸/刀剑各自倍率；混合hit按实际blast份额加权", "敌人/队伍按MC真实实体关系判断；没有把同一hit拆成两次hurt"),
    "Dragonfly": ("精确击杀4.5米范围，PvE123.89/PvP95.3，强化1.1，真实LOS/友伤限制", "源爆炸视觉未绑定"),
    "Supercharged Magazine": ("增幅每1.5秒有限装5%，速度推进时每0.25秒且可至双弹匣", "强化+15弹匣investment仍走原曲线，不按15发重复增加"),
    "Under Pressure": ("半弹匣以下初始精度锥12.5→25%，强化15→30%", "最新原文稳定端点30?不可靠，未当成确定点数接入"),
    "Incandescent": ("杀敌范围伤害30、共享Scorch30，普通敌4米/高阶或玩家8米，强化高阶额外15层", "Ember of Ashes职业碎片未有源接口；源火焰视觉未绑定"),
    "Chain Reaction": ("原发杀敌范围，重弹109.2/72.8及3米，特殊弹67.2/44.8及2.4米，强化1.1", "源爆炸视觉未绑定"),
    "Adaptive Munitions": ("非匹配元素护盾真实连续命中分类型增长，匹配/无盾命中清零，盾与health spill不重复乘", "融合枪框专属表及勇士屏障消费者未完整接入"),
    "Lead from Gold": ("真实重弹实体拾取给所有携带匹配特殊枪25/35%备弹，两把特殊时各减半", "按用户携带背包全部武器范围适配，非D2仅装备槽"),
    "Flash Counter": ("无条件伤害/格挡处理；只有原始API候选身份", "已知失明5秒/CD2.5秒；cone角度、8?米范围、伤害距离拐点及PvP失明强度缩放未知，未猜测目标范围"),
    "Stopping Power": ("敌人低于30/33%生命时7→15%增伤", "原生硬直/辅助项及某些敌阶判据未完整接入"),
    "Jolting Feedback": ("连续真实原发命中按已公布武器类型/增幅/强化阈值施加共享Jolt，3秒断档清零", "融合/火箭手枪等框身份尚未全区分，不能用普通类型表宣称全覆盖"),
    "Eye of the Storm": ("实际护盾低于40%触发、80%退出，操控/初始精度按状态渐变", "原40/80源HP目前按MC比例适配；原增长基础曲线未贯通"),
    "Rolling Storm": ("杀敌加1层BoltCharge，增幅加2，强化空层额外1，复用共享放电生命周期", "源电弧视觉未绑定"),
    "High-Impact Reserves": ("捕获射出时弹量，半弹匣/强化55%以下按PvE/PvP及融合独立端点增伤，排除secondary", "侵略线性融合框专属例外尚未按源身份区分"),
}

def main():
    grouped = collections.defaultdict(list)
    for r in SOURCE:
        grouped[r["source_name"]].append(r)
    assert set(grouped) == set(RULES), set(grouped) ^ set(RULES)
    production = (_project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/perk/SourceExpandedPerks.java")).read_text(encoding="utf-8")
    semantic = []
    for name, values in sorted(grouped.items()):
        behavior, gap = RULES[name]
        for r in values:
            referenced = bool(re.search(r"(?<!\d)" + r["hash"] + r"L?\b", production))
            semantic.append({"source_name":name,"local_name":r["name"],"plug_hash":r["hash"],"runtime_identity_found":referenced,"status":"blocked_source_values" if name=="Flash Counter" else "partial" if gap else "published_main_mechanism","executable_behavior":behavior,"remaining_native_gap":gap,"complete_native_effect_verified":False})
    assert len(semantic)==93
    assert sum(r["runtime_identity_found"] for r in semantic)==92
    with (OUT / "expanded-coverage.csv").open("w",encoding="utf-8-sig",newline="") as f:
        w=csv.DictWriter(f,fieldnames=semantic[0].keys());w.writeheader();w.writerows(semantic)
    receipt=json.loads((OUT/"source-receipt.json").read_text(encoding="utf-8"))
    tests=(_project_path(ROOT/"src/gameTest/java/com/atlanticpho/destiny2mod/gametest/SourceExpandedPerkTests.java")).read_text(encoding="utf-8")
    methods=re.findall(r"@GameTest\(template=\"empty\"\) public static void (\w+)\(",tests)
    (OUT/"expanded-gametest-inventory.json").write_text(json.dumps({"class":"SourceExpandedPerkTests","count":len(methods),"methods":methods,"independent_javac_pass":True,"actual_server_result":"root unified log; see main coverage document"},indent=2),encoding="utf-8")
    lines=["# 本批候选 perk：当前可执行机制与未完成项","",
      "2026-10-08 当前状态：旧表的51个中文名对应50个原文语义族、93个普通/强化hash；Surrounded的两个中文译名合并为同一规则。本轮49族/92hash已有共享条件处理或部分处理，只有Flash Counter仍无条件处理。**49族存在代码不代表49族原版全部完成。** 下表逐条给出剩余边界，Zen Moment等只有参数/部分状态的条目仍明确记为部分。所有条目 complete_native_effect_verified 均为 false。","",
      f"最新数值来源：[Clarity固定提交]({receipt['url']}) `{receipt['commit']}`，提交时间 `{receipt['commit_time']}`，SHA256 `{receipt['sha256']}`。逐hash原文、回执及本表CSV在 `build/perk-completion-20261008/`。","",
      "生产共用实现：SourceExpandedPerks/SharedPerkEffects/SourcePerkEffects/SourceConditionalPerks/WeaponPerkEvents；同一perk只按选中hash匹配一次，不按枪复制实现。实际元素/护盾/技能/拾取消费者由SourcePerkBridge等接入。","",
      "|原文名称 / 中文名|普通与强化hash|本轮实际机制|仍未完成 / 明确适配|","|---|---|---|---|"]
    for name,values in sorted(grouped.items()):
        behavior,gap=RULES[name]
        local=" / ".join(sorted({r['name'] for r in values}))
        hashes=" / ".join(r['hash'] for r in sorted(values,key=lambda r:int(r['hash'])))
        lines.append(f"|{name} / {local}|{hashes}|{behavior}|{gap or '已知主机制接通；仍受下述统一MC边界限制'}|")
    lines += ["","统一边界：源HP治疗/罩按MC最大生命/200换算；武器拥有的状态伤害仅套一次用户稀有度倍率。已实现ARC技能能量按源chunk系数和实际MC冷却换算并保留小数，未知职业chunk使用MC1；这不是原版绝对冷却移植。原生精度增长、精确辅助锥及辅助距离、枪体visualShake虽有共享API，缺基础源曲线的分支尚未全部贯通。MC命中/队伍/移动/20Hz调度是适配，不冒充D2原算法。","",
      "原51中文名之外，本轮还补入Golden Tricorn、Adrenaline Junkie、Under-Over的已知条件分支及Disruption Break真实破盾入口；Under-Over的Woven Mail分支、强化Disruption Break额外持续时间仍未完整。原始最新文本在 `additional-research.json`。","",
      f"新增SourceExpandedPerkTests {len(methods)}项；根代理2026-10-08 07:47:31统一96项服务端通过，见主覆盖账本与server-tests-final.log:823。最终运行包含强化Slideways扩展断言、SourcePerkBridgeTests8项、SourceFallenShieldTests3项和SourceScorchTests6项；此前59/77/83/90项仅为历史记录，不能代替后续修改的验证。"]
    (_project_path(ROOT/"docs/PERK_BATCH_PENDING_2026-10-07.md")).write_text("\n".join(lines)+"\n",encoding="utf-8")
    print(json.dumps({"source_families":len(grouped),"local_names":len({r['name'] for r in SOURCE}),"hashes":len(semantic),"families_with_some_runtime":49,"hashes_with_some_runtime":92,"no_conditional_handler":"Flash Counter","added_gametests":len(methods)},ensure_ascii=False))

if __name__=="__main__":main()
