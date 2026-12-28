package com.atlanticpho.destiny2mod.armor;

import java.util.*;
import static com.atlanticpho.destiny2mod.armor.ArmorSlot.*;

/** Persistent keys are inventory hashes, never enum positions. Slot zero owns
 * the existing stat layer; the three part-specific plugs have separate keys. */
public enum ArmorMod {
    HEALTH_10("生命值模组","+10 生命值 ▲",1180408010L,3,ArmorStat.HEALTH,10),
    HEALTH_5("小型生命值模组","+5 生命值 ▲",2532323436L,1,ArmorStat.HEALTH,5),
    MELEE_10("近战模组","+10 近战 ▲",4287799666L,3,ArmorStat.MELEE,10),
    MELEE_5("小型近战模组","+5 近战 ▲",2639422088L,1,ArmorStat.MELEE,5),
    GRENADE_10("手雷模组","+10 手雷 ▲",1435557120L,3,ArmorStat.GRENADE,10),
    GRENADE_5("小型手雷模组","+5 手雷 ▲",4021790309L,1,ArmorStat.GRENADE,5),
    SUPER_10("超能模组","+10 超能 ▲",2724608735L,3,ArmorStat.SUPER,10),
    SUPER_5("小型超能模组","+5 超能 ▲",350061697L,1,ArmorStat.SUPER,5),
    CLASS_10("职业模组","+10 职业 ▲",4204488676L,3,ArmorStat.CLASS,10),
    CLASS_5("小型职业模组","+5 职业 ▲",1237786518L,1,ArmorStat.CLASS,5),
    WEAPONS_10("武器模组","+10 武器 ▲",4183296050L,3,ArmorStat.WEAPONS,10),
    WEAPONS_5("小型武器模组","+5 武器 ▲",1703647492L,1,ArmorStat.WEAPONS,5),
    DYNAMO("充沛","在目标附近使用职业技能时缩短超能的冷却时间。",2414626352L,3,HEAD),
    ASHES_TO_ASSETS("点尸成金","手雷击杀可提供额外超能能量。",856936828L,3,HEAD),
    HANDS_ON("拳到力来","近战击杀可提供额外超能能量。",3938489430L,3,HEAD),
    MOMENTUM_TRANSFER("动量转移","使用手雷造成伤害可缩短近战技能的冷却时间。",3599522901L,2,GAUNTLET),
    BOLSTERING_DETONATION("鼓舞爆弹","使用手雷造成伤害时获得职业技能能量。",3726719281L,2,GAUNTLET),
    IMPACT_INDUCTION("伤害感应","使用充能近战攻击造成伤害可缩短手雷的冷却时间。",377010989L,2,GAUNTLET),
    FOCUSING_STRIKE("专注打击","使用充能近战攻击造成伤害时获得职业技能能量。",3685945823L,2,GAUNTLET),
    CONCUSSIVE_DAMPENER("震荡阻尼器","减少来自敌方战斗人员的范围伤害。",3719981603L,3,CHEST),
    MELEE_DAMAGE_RESISTANCE("近战伤害抗性","减少来自近距离敌人的伤害。",1763668984L,3,CHEST),
    SNIPER_DAMAGE_RESISTANCE("狙击伤害抗性","减少来自远距离敌人的伤害。",707237917L,3,CHEST),
    RECUPERATION("复原","每次拾取能量球都将恢复生命值。",4087056174L,1,LEGS),
    INNERVATION("支配","每次拾取能量球都将缩短手雷的冷却时间。",1750845415L,1,LEGS),
    INVIGORATION("鼓舞","每次拾取能量球都将缩短近战技能的冷却时间。",1848187513L,1,LEGS),
    INSULATION("绝缘","每次拾取能量球都将缩短职业技能的冷却时间。",3325390304L,1,LEGS),
    ABSOLUTION("宽恕","每次拾取能量球都将缩短所有技能的冷却时间。",2793473444L,3,LEGS),
    DISTRIBUTION("面面俱到","在目标附近使用职业技能时缩短所有技能的冷却时间。",4039026690L,3,CLASS_ITEM),
    OUTREACH("扩展","使用职业技能时缩短近战技能的冷却时间。",4160037471L,1,CLASS_ITEM),
    BOMBER("投弹手","使用职业技能时缩短手雷的冷却时间。",4188291233L,1,CLASS_ITEM),
    ARC_SIPHON("电弧虹吸","快速电弧武器最后一击可生成能量球。",2724068510L,3,HEAD,"SIPHON","arc"),
    ARC_TARGETING("电弧瞄准性能","改善电弧武器的目标捕获能力、精度和瞄准速度。",967052942L,3,HEAD,"TARGETING","arc"),
    HARMONIC_SIPHON("谐振虹吸","快速电弧武器最后一击可生成能量球。 快速烈日武器最后一击可生成能量球。 快速冰影武器最后一击可生成能量球。 快速虚空武器最后一击可生成能量球。 快速缚丝武器最后一击可生成能量球。",3832366019L,1,HEAD,"SIPHON","harmonic"),
    HARMONIC_TARGETING("谐振瞄准性能","改善电弧武器的目标捕获能力、精度和瞄准速度。 改善烈日武器的目标捕获能力、精度和瞄准速度。 改善冰影武器的目标捕获能力、精度和瞄准速度。 改善缚丝武器的目标捕获能力、精度和瞄准速度。 改善虚空武器的目标捕获能力、精度和瞄准速度。",1305536863L,2,HEAD,"TARGETING","harmonic"),
    KINETIC_SIPHON("动能虹吸","快速动能武器最后一击可生成能量球。",1388734897L,2,HEAD,"SIPHON","kinetic"),
    KINETIC_TARGETING("动能瞄准性能","改善动能武器的目标捕获能力、精度和瞄准速度。",2467203039L,3,HEAD,"TARGETING","kinetic"),
    SOLAR_SIPHON("烈日虹吸","快速烈日武器最后一击可生成能量球。",4255093903L,3,HEAD,"SIPHON","solar"),
    SOLAR_TARGETING("烈日瞄准性能","改善烈日武器的目标捕获能力、精度和瞄准速度。",2719698929L,3,HEAD,"TARGETING","solar"),
    STASIS_SIPHON("冰影虹吸","快速冰影武器最后一击可生成能量球。",837201397L,3,HEAD,"SIPHON","stasis"),
    STASIS_TARGETING("冰影瞄准性能","改善冰影武器的目标捕获能力、精度和瞄准速度。",721001747L,3,HEAD,"TARGETING","stasis"),
    STRAND_SIPHON("缚丝虹吸","快速缚丝武器最后一击可生成能量球。",3926119246L,3,HEAD,"SIPHON","strand"),
    STRAND_TARGETING("缚丝瞄准性能","改善缚丝武器的目标捕获能力、精度和瞄准速度。",3000428062L,3,HEAD,"TARGETING","strand"),
    SUPER_FONT("超能洗礼","在拥有任何护甲充能时，你会获得额外超能属性。护甲充能会逐渐衰减。",1130820873L,3,HEAD,"SUPER_FONT",""),
    VOID_SIPHON("虚空虹吸","快速虚空武器最后一击可生成能量球。",2773358872L,3,HEAD,"SIPHON","void"),
    VOID_TARGETING("虚空瞄准性能","改善虚空武器的目标捕获能力、精度和瞄准速度。",1589556860L,3,HEAD,"TARGETING","void"),
    ARC_DEXTERITY("电弧灵巧","提高电弧武器的收举速度。",2059068466L,3,GAUNTLET,"DEXTERITY","arc"),
    ARC_LOADER("电弧装弹装置","提高电弧武器的填装速度",1125523126L,3,GAUNTLET,"LOADER","arc"),
    FIREPOWER("火力无限","你的手雷最后一击可生成能量球。",2485657760L,3,GAUNTLET,"FIREPOWER",""),
    GRENADE_FONT("手雷洗礼","在拥有任何护甲充能时，你会获得额外手雷属性。你的护甲充能会逐渐衰减。",1781551382L,3,GAUNTLET,"GRENADE_FONT",""),
    HARMONIC_DEXTERITY("谐振灵巧","提高电弧武器的收举速度。 提高烈日武器的收举速度。 提高冰影武器的收举速度。 提高缚丝武器的收举速度。 提高虚空武器的收举速度。",1677180919L,2,GAUNTLET,"DEXTERITY","harmonic"),
    HARMONIC_LOADER("谐振装弹装置","提高电弧武器的填装速度 提高烈日武器的填装速度。 提高冰影武器的填装速度。 提高缚丝武器的填装速度。 提高虚空武器的填装速度。",2657604783L,2,GAUNTLET,"LOADER","harmonic"),
    HEAVY_HANDED("回天掌法","你的充能近战最后一击可生成能量球。",2447449706L,3,GAUNTLET,"HEAVY_HANDED",""),
    KINETIC_DEXTERITY("动能灵巧","提高动能武器的收举速度。",2076329105L,3,GAUNTLET,"DEXTERITY","kinetic"),
    KINETIC_LOADER("动能装弹装置","提高动能武器的填装速度。",2586562813L,3,GAUNTLET,"LOADER","kinetic"),
    MELEE_FONT("近战洗礼","在拥有任何护甲充能时，你会获得额外近战属性。你的护甲充能会逐渐衰减。",633101315L,3,GAUNTLET,"MELEE_FONT",""),
    SOLAR_DEXTERITY("烈日灵巧","提高烈日武器的收举速度。",3067648983L,3,GAUNTLET,"DEXTERITY","solar"),
    SOLAR_LOADER("烈日装弹装置","提高烈日武器的填装速度。",1079896271L,3,GAUNTLET,"LOADER","solar"),
    STASIS_DEXTERITY("冰影灵巧","提高冰影武器的收举速度。",193878019L,3,GAUNTLET,"DEXTERITY","stasis"),
    STASIS_LOADER("冰影装弹装置","提高冰影武器的填装速度。",2793548555L,3,GAUNTLET,"LOADER","stasis"),
    STRAND_DEXTERITY("缚丝灵巧","提高缚丝武器的收举速度。",3323910164L,3,GAUNTLET,"DEXTERITY","strand"),
    STRAND_LOADER("缚丝装弹装置","提高缚丝武器的填装速度。",4244246940L,3,GAUNTLET,"LOADER","strand"),
    VOID_DEXTERITY("虚空灵巧","提高虚空武器的收举速度。",467550918L,3,GAUNTLET,"DEXTERITY","void"),
    VOID_LOADER("虚空装弹装置","提高虚空武器的填装速度。",3980769162L,3,GAUNTLET,"LOADER","void"),
    ARC_AMMO_GENERATION("电弧弹药生成","提升电弧武器的弹药生成速度。",450381139L,2,CHEST,"AMMO_GENERATION","arc"),
    CHARGED_UP("完全充能","增加1层你可携带的最大护甲充能层数。",2577472338L,3,CHEST,"CHARGED_UP",""),
    HARMONIC_AMMO_GENERATION("谐振弹药生成","提升电弧武器的弹药生成速度。 提升烈日武器的弹药生成速度。 提升冰影武器的弹药生成速度。 提升缚丝武器的弹药生成速度。 提升虚空武器的弹药生成速度。",1971149752L,1,CHEST,"AMMO_GENERATION","harmonic"),
    HEALTH_FONT("生命值洗礼","在拥有任何护甲充能时，你会获得额外生命值属性。你的护甲充能会逐渐衰减。",686455429L,3,CHEST,"HEALTH_FONT",""),
    KINETIC_AMMO_GENERATION("动能弹药生成","提升动能武器的弹药生成速度。",2407398462L,2,CHEST,"AMMO_GENERATION","kinetic"),
    SOLAR_AMMO_GENERATION("烈日弹药生成","提升烈日武器的弹药生成速度。",2526773280L,2,CHEST,"AMMO_GENERATION","solar"),
    STASIS_AMMO_GENERATION("冰影弹药生成","提升冰影武器的弹药生成速度。",3462414552L,2,CHEST,"AMMO_GENERATION","stasis"),
    STRAND_AMMO_GENERATION("缚丝弹药生成","提升缚丝武器的弹药生成速度。",4287822553L,2,CHEST,"AMMO_GENERATION","strand"),
    UNFLINCHING_ARC_AIM("稳定电弧瞄准","降低用电弧武器瞄准时因受到伤害而产生的画面颤动。",319908131L,3,CHEST,"UNFLINCHING","arc"),
    UNFLINCHING_HARMONIC_AIM("稳定谐振瞄准","降低用电弧武器瞄准时因受到伤害而产生的画面颤动。 降低用烈日武器瞄准时因受到伤害而产生的画面颤动。 降低用冰影武器瞄准时因受到伤害而产生的画面颤动。 降低用缚丝武器瞄准时因受到伤害而产生的画面颤动。 降低用虚空武器瞄准时因受到伤害而产生的画面颤动。",3094620656L,2,CHEST,"UNFLINCHING","harmonic"),
    UNFLINCHING_KINETIC_AIM("稳定动能瞄准","降低用动能武器瞄准时因受到伤害而产生的画面颤动。",1262438062L,3,CHEST,"UNFLINCHING","kinetic"),
    UNFLINCHING_SOLAR_AIM("稳定烈日瞄准","降低用烈日武器瞄准时因受到伤害而产生的画面颤动。",1553790504L,3,CHEST,"UNFLINCHING","solar"),
    UNFLINCHING_STASIS_AIM("稳定冰影瞄准","降低用冰影武器瞄准时因受到伤害而产生的画面颤动。",2959504464L,3,CHEST,"UNFLINCHING","stasis"),
    UNFLINCHING_STRAND_AIM("稳定缚丝瞄准","降低用缚丝武器瞄准时因受到伤害而产生的画面颤动。",3979621113L,3,CHEST,"UNFLINCHING","strand"),
    UNFLINCHING_VOID_AIM("稳定虚空瞄准","降低用虚空武器瞄准时因受到伤害而产生的画面颤动。",3437323171L,3,CHEST,"UNFLINCHING","void"),
    VOID_AMMO_GENERATION("虚空弹药生成","提升虚空武器的弹药生成速度。",1669792723L,2,CHEST,"AMMO_GENERATION","void"),
    ARC_HOLSTER("电弧枪套","逐渐填装你已收起的电弧武器。",4294909663L,2,LEGS,"HOLSTER","arc"),
    ARC_WEAPON_SURGE("电弧武器激涌","在拥有任何护甲充能时，你的电弧武器会获得小幅额外伤害加成。你的护甲充能现在会逐渐衰减。",1834163303L,3,LEGS,"WEAPON_SURGE","arc"),
    HARMONIC_HOLSTER("谐振枪套","逐渐填装你已收起的电弧武器。 逐渐填装你已收起的烈日武器。 逐渐填装你已收起的冰影武器。 逐渐填装你已收起的缚丝武器。 逐渐填装你已收起的虚空武器。",3969361392L,1,LEGS,"HOLSTER","harmonic"),
    KINETIC_HOLSTER("动能枪套","逐渐填装你已收起的动能武器。",3573031954L,2,LEGS,"HOLSTER","kinetic"),
    KINETIC_WEAPON_SURGE("动能武器激涌","在拥有任何护甲充能时，你的动能武器会获得小幅额外伤害加成。你的护甲充能现在会逐渐衰减。",14520248L,3,LEGS,"WEAPON_SURGE","kinetic"),
    ORBS_OF_RESTORATION("恢复能量球","拾取能量球会为当前能量最少的技能填充少量能量。",1039115606L,2,LEGS,"ORBS_OF_RESTORATION",""),
    ARC_SCAVENGER("电弧回收器","拾取该电弧武器所用弹药时，获得额外弹药储量。",534479613L,3,LEGS,"SCAVENGER","arc"),
    HARMONIC_SCAVENGER("谐振回收器","拾取该电弧武器所用弹药时，获得额外弹药储量。",1301391064L,2,LEGS,"SCAVENGER","harmonic"),
    KINETIC_SCAVENGER("动能回收器","拾取该动能武器所用弹药时，获得额外弹药储量。",1097608874L,3,LEGS,"SCAVENGER","kinetic"),
    SOLAR_SCAVENGER("烈日回收器","拾取该烈日武器所用弹药时，获得额外弹药储量。",688956976L,3,LEGS,"SCAVENGER","solar"),
    STASIS_SCAVENGER("冰影回收器","拾取该冰影武器所用弹药时，获得额外弹药储量。",2734674728L,3,LEGS,"SCAVENGER","stasis"),
    STRAND_SCAVENGER("缚丝回收器","拾取该缚丝武器所用弹药时，获得额外弹药储量。",2257238439L,3,LEGS,"SCAVENGER","strand"),
    VOID_SCAVENGER("虚空回收器","拾取该虚空武器所用弹药时，获得额外弹药储量。",802695661L,3,LEGS,"SCAVENGER","void"),
    SOLAR_HOLSTER("烈日枪套","逐渐填装你已收起的烈日武器。",3775916472L,2,LEGS,"HOLSTER","solar"),
    SOLAR_WEAPON_SURGE("烈日武器激涌","在拥有任何护甲充能时，你的烈日武器会获得小幅额外伤害加成。你的护甲充能现在会逐渐衰减。",2319885414L,3,LEGS,"WEAPON_SURGE","solar"),
    STACKS_ON_STACKS("层层不绝","拾取一个能量球会赋予1层额外的护甲充能。",3994043492L,4,LEGS,"STACKS_ON_STACKS",""),
    STASIS_HOLSTER("冰影枪套","逐渐填装你已收起的冰影武器。",335129856L,2,LEGS,"HOLSTER","stasis"),
    STASIS_WEAPON_SURGE("冰影武器激涌","在拥有任何护甲充能时，你的冰影武器会获得小幅额外伤害加成。你的护甲充能现在会逐渐衰减。",2921714558L,3,LEGS,"WEAPON_SURGE","stasis"),
    STRAND_HOLSTER("缚丝枪套","逐渐填装你已收起的缚丝武器。",3581696649L,2,LEGS,"HOLSTER","strand"),
    STRAND_WEAPON_SURGE("缚丝武器激涌","在拥有任何护甲充能时，你的缚丝武器会获得小幅额外伤害加成。你的护甲充能现在会逐渐衰减。",3112965625L,3,LEGS,"WEAPON_SURGE","strand"),
    VOID_HOLSTER("虚空枪套","逐渐填装你已收起的虚空武器。",2452545487L,2,LEGS,"HOLSTER","void"),
    VOID_WEAPON_SURGE("虚空武器激涌","在拥有任何护甲充能时，你的虚空武器会获得小幅额外伤害加成。你的护甲充能现在会逐渐衰减。",3467460423L,3,LEGS,"WEAPON_SURGE","void"),
    WEAPONS_FONT("武器洗礼","在拥有任何护甲充能时，你会获得额外武器属性。你的护甲充能会逐渐衰减。",4046357305L,3,LEGS,"WEAPONS_FONT",""),
    CLASS_FONT("职业洗礼","在拥有任何护甲充能时，你会获得额外职业属性。你的护甲充能会逐渐衰减。",1193713026L,3,CLASS_ITEM,"CLASS_FONT",""),
    POWERFUL_ATTRACTION("强力吸引","激活职业技能时自动收集附近的能量球。",11126525L,2,CLASS_ITEM,"POWERFUL_ATTRACTION",""),
    REAPER("收割者","在使用你的职业技能后的短时间内，你的下一次武器最后一击会生成一个能量球。",40751621L,3,CLASS_ITEM,"REAPER",""),
    GRENADE_KICKSTART("手雷快速启动","在手雷能量完全耗尽时，你的护甲充能会被消耗，每一层被消耗的护甲充能都会赋予你额外的手雷能量。",4182064480L,3,GAUNTLET,"KICKSTART",""),
    MELEE_KICKSTART("近战快速启动","在近战能量完全耗尽时，你的护甲充能会被消耗，每一层被消耗的护甲充能都会赋予你额外的近战能量。",1763780622L,3,GAUNTLET,"KICKSTART",""),
    UTILITY_KICKSTART("实用快速启动","在职业技能能量完全耗尽时，你的护甲充能会被消耗，每一层被消耗的护甲充能都会赋予你额外的职业技能能量。",3160387771L,3,CLASS_ITEM,"KICKSTART",""),
    HEAVY_AMMO_FINDER("重型弹药搜寻者","提升对重型弹药量表的所有计入效果。",554409585L,3,HEAD,"HEAVY_AMMO_FINDER",""),
    HEAVY_AMMO_SCOUT("重型弹药斥候","当你填满重型弹药量表时，也会为盟友生成较小的重型弹药盒。",1274140735L,1,HEAD,"HEAVY_AMMO_SCOUT",""),
    IN_FLIGHT_COMPENSATOR("空中补偿器","增加所有已装备武器的空中效率。",2899505723L,3,HEAD,"IN_FLIGHT_COMPENSATOR",""),
    POWER_PRESERVATION("能量节约","你的超能最后一击会为你的盟友创造出额外的能量球。",3149307605L,3,HEAD,"POWER_PRESERVATION",""),
    POWERFUL_FRIENDS("强力伙伴","收集能量球时，会使附近所有至少拥有一层护甲充能的盟友获得额外一层。",2175577211L,1,HEAD,"POWERFUL_FRIENDS",""),
    RADIANT_LIGHT("辐射光能","施放超能时，会使附近所有至少拥有一层护甲充能的盟友获得额外一层。拥有与你不同超能元素的盟友再额外获得一层护甲充能。",2199590568L,1,HEAD,"RADIANT_LIGHT",""),
    SPECIAL_AMMO_FINDER("特殊武器弹药搜寻者","提升对特殊弹药量表的所有计入效果。",2595839237L,3,HEAD,"SPECIAL_AMMO_FINDER",""),
    SPECIAL_AMMO_SCOUT("特殊弹药斥候","当你填满特殊弹药量表时，也会为盟友生成较小的特殊弹药盒。",25154119L,1,HEAD,"SPECIAL_AMMO_SCOUT",""),
    FASTBALL("快速球","提高手雷投掷距离。",2649291407L,1,GAUNTLET,"FASTBALL",""),
    SHIELD_BREAK_CHARGE("破盾充能","用匹配的伤害类型击破战斗人员的护盾可获得护甲充能。",48578555L,4,GAUNTLET,"SHIELD_BREAK_CHARGE",""),
    BENEVOLENT_FINISHER("仁慈终结技","使用终结技击杀战斗人员会为你的盟友生成能量球。\n\n消耗3层护甲充能。",3064687909L,1,CLASS_ITEM,"FINISHER",""),
    BULWARK_FINISHER("壁垒终结技","终结技最后一击会生成一个覆盖护盾。\n\n消耗3层或更多护甲充能。每消耗一层，会延长覆盖护盾的持续时间。",4004774874L,1,CLASS_ITEM,"FINISHER",""),
    EMPOWERED_FINISH("强能终结","若你没有护甲充能，终结技最后一击会赋予1层临时的护甲充能。",1208761894L,1,CLASS_ITEM,"EMPOWERED_FINISH",""),
    EXPLOSIVE_FINISHER("爆炸终结技","终结技会恢复手雷。\n\n消耗3层或更多护甲充能，会基于消耗的充能层数赋予额外能量。",4004774877L,1,CLASS_ITEM,"FINISHER",""),
    HEALTHY_FINISHER("生命终结技","终结技会治疗你。\n\n消耗1层护甲充能。",4004774875L,1,CLASS_ITEM,"FINISHER",""),
    ONE_TWO_FINISHER("连拳终结技","终结技会恢复近战技能。\n\n消耗3层或更多护甲充能，会基于消耗的充能层数赋予额外能量。",4004774873L,1,CLASS_ITEM,"FINISHER",""),
    PROXIMITY_WARD("感应护盾","在使用终结技时获得一个强大的力场护盾。",4081595582L,2,CLASS_ITEM,"PROXIMITY_WARD",""),
    RESTORATIVE_FINISHER("恢复终结技","在你打出终结技时，当前能量值最低的技能会获得一部分能量。\n\n消耗2层护甲充能。",1170405455L,1,CLASS_ITEM,"FINISHER",""),
    SNAPLOAD_FINISHER("过载终结技","终结技会填装你所有的武器。\n\n消耗1层护甲充能。",4004774876L,1,CLASS_ITEM,"FINISHER",""),
    SPECIAL_FINISHER("特殊终结技","终结技可为整个火力战队生成特殊弹药。\n\n消耗3层护甲充能。",4004774872L,1,CLASS_ITEM,"FINISHER",""),
    UTILITY_FINISHER("实用终结技","终结技会恢复职业技能。\n\n消耗3层或更多护甲充能。每消耗一层会提供额外能量。",1125986156L,1,CLASS_ITEM,"FINISHER",""),
    ARC_RESISTANCE("电弧抗性","减少来自战斗人员的电弧伤害。",953234331L,2,CHEST,"RESISTANCE","arc"),
    EMERGENCY_REINFORCEMENT("紧急增强","当你的护盾被打破时，你会获得短暂的伤害减免。\n\n消耗3层或更多护甲充能。每消耗一层，会延长伤害减免的持续时间。",1024379611L,3,CHEST,"EMERGENCY_REINFORCEMENT",""),
    HARMONIC_RESISTANCE("谐振抗性","减少来自战斗人员的电弧伤害。 减少来自战斗人员的烈日伤害。 减少来自战斗人员的冰影伤害。 减少来自战斗人员的虚空伤害。 减少来自敌方战斗人员的缚丝伤害。",1293710444L,1,CHEST,"RESISTANCE","harmonic"),
    LUCENT_BLADES("光明利刃","提高装备中刀剑的充能速率。装备中的偃月会在使用远程攻击造成伤害时获得更多能量。",531057500L,2,CHEST,"LUCENT_BLADES",""),
    SOLAR_RESISTANCE("灼烧抗性","减少来自战斗人员的烈日伤害。",3194530172L,2,CHEST,"RESISTANCE","solar"),
    STASIS_RESISTANCE("冰影抗性","减少来自战斗人员的冰影伤害。",638704972L,2,CHEST,"RESISTANCE","stasis"),
    STRAND_RESISTANCE("缚丝抗性","减少来自敌方战斗人员的缚丝伤害。",2959732323L,2,CHEST,"RESISTANCE","strand"),
    VOID_RESISTANCE("虚空抗性","减少来自战斗人员的虚空伤害。",3410844187L,2,CHEST,"RESISTANCE","void"),
    BETTER_ALREADY("药到病除","拾取能量球后立即开始恢复生命值。",2194294579L,1,LEGS,"BETTER_ALREADY",""),
    ELEMENTAL_CHARGE("元素充能","收集元素拾取物或摧毁缠结有递增的几率提供护甲充能。\n\n元素拾取物包括焰灵、虚空裂口、离子轨迹、冰影碎片和缚丝缠结。",3712696020L,3,LEGS,"ELEMENTAL_CHARGE",""),
    ENHANCED_ATHLETICS("强化运动","提升你的基础移动速度和跳跃高度。",1133590731L,1,LEGS,"ENHANCED_ATHLETICS",""),
    TIME_DILATION("时间膨胀","延长护甲充能衰减时的持续时间。",1755737153L,3,CLASS_ITEM,"TIME_DILATION",""),
    ARC_STASIS_DUAL_SIPHON("电弧/冰影双虹吸","快速电弧武器最后一击可生成能量球。 快速冰影武器最后一击可生成能量球。",2077016094L,3,HEAD,"SIPHON","arc","stasis"),
    ARC_STRAND_SIPHON_COMBO("电弧/缚丝虹吸组合","快速电弧武器最后一击可生成能量球。 快速缚丝武器最后一击可生成能量球。",2812559045L,3,HEAD,"SIPHON","arc","strand"),
    KINETIC_CHARGE_SIPHON("动能电荷虹吸","快速动能武器最后一击可生成能量球。 快速电弧武器最后一击可生成能量球。",2733010662L,3,HEAD,"SIPHON","kinetic","arc"),
    KINETIC_ENTROPY_SIPHON("动能混乱虹吸","快速动能武器最后一击可生成能量球。 快速虚空武器最后一击可生成能量球。",1433540272L,3,HEAD,"SIPHON","kinetic","void"),
    KINETIC_THERMAL_SIPHON("动能热量虹吸","快速动能武器最后一击可生成能量球。 快速烈日武器最后一击可生成能量球。",2734970071L,3,HEAD,"SIPHON","kinetic","solar"),
    SOLAR_STRAND_DUAL_SIPHON("烈日/缚丝双虹吸","快速烈日武器最后一击可生成能量球。 快速缚丝武器最后一击可生成能量球。",2831374162L,3,HEAD,"SIPHON","solar","strand"),
    THERMODYNAMIC_SIPHON("热力虹吸","快速冰影武器最后一击可生成能量球。 快速烈日武器最后一击可生成能量球。",521530777L,3,HEAD,"SIPHON","stasis","solar"),
    VOID_STASIS_DUAL_SIPHON("虚空/冰影双虹吸","快速虚空武器最后一击可生成能量球。 快速冰影武器最后一击可生成能量球。",3458160468L,3,HEAD,"SIPHON","void","stasis"),
    VOID_STRAND_DUAL_SIPHON("虚空/缚丝双虹吸","快速虚空武器最后一击可生成能量球。 快速缚丝武器最后一击可生成能量球。",110793779L,3,HEAD,"SIPHON","void","strand");
    private final String title,description;
    public final String family,element,secondElement;
    public final long hash;
    public final int cost,points;
    public final String cooldownKey="destiny2mod:mod_ready_"+name();
    public final ArmorSlot part;
    public final ArmorStat stat;
    ArmorMod(String title,String description,long hash,int cost,ArmorStat stat,int points){
        family=element=secondElement="";this.title=title;this.description=description;this.hash=hash;this.cost=cost;this.stat=stat;this.points=points;part=null;
    }
    ArmorMod(String title,String description,long hash,int cost,ArmorSlot part){this(title,description,hash,cost,part,"","");}
    ArmorMod(String title,String description,long hash,int cost,ArmorSlot part,String family,String element){
        this(title,description,hash,cost,part,family,element,"");
    }
    ArmorMod(String title,String description,long hash,int cost,ArmorSlot part,String family,String element,String secondElement){
        this.family=family;this.element=element;this.secondElement=secondElement;
        this.title=title;this.description=description;this.hash=hash;this.cost=cost;this.part=part;points=0;stat=null;
    }
    public static final int COUNT=4;
    public static final List<Integer> EMPTY=List.of(0,0,0);
    private static final Map<Integer,ArmorMod> INDEX=new HashMap<>();
    private static final EnumMap<ArmorSlot,List<ArmorMod>> PARTS=new EnumMap<>(ArmorSlot.class);
    private static final List<ArmorMod> GENERAL;
    static {
        var general=new ArrayList<ArmorMod>();
        for(var mod:values()){
            INDEX.put((int)mod.hash,mod);
            if(mod.stat!=null)general.add(mod);
            else PARTS.computeIfAbsent(mod.part,k->new ArrayList<>()).add(mod);
        }
        GENERAL=List.copyOf(general);PARTS.replaceAll((k,v)->List.copyOf(v));
    }
    public String title(){return title;}
    public String info(){return description;}
    public static ArmorMod byKey(int id){return INDEX.get(id);}
    public static List<ArmorMod> choices(ArmorSlot slot,int socket){
        return socket==0?GENERAL:PARTS.get(slot);
    }
    public static ArmorMod installed(D2ArmorData data,int socket){
        if(socket!=0)return byKey(data.partMods().get(socket-1));
        for(var mod:GENERAL)if(data.modStats().get(mod.stat.ordinal())==mod.points)return mod;
        return null;
    }
    public boolean fits(ArmorSlot owner,int socket){
        return owner!=null&&socket>=0&&socket<COUNT&&(socket==0?stat!=null:part==owner);
    }
}
