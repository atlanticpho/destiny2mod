package com.atlanticpho.destiny2mod.workshop;

import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.GunItem;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Manifest 245114.26.10.13.2000-1-bnet.66137. Each weapon owns the alternatives
 * of its 2323986101 socket. Masterwork choices are never imported as mods. */
public final class WeaponMods {
    public record Definition(long hash,ResourceLocation id,String label,String english,String description,
                             boolean enhanced,Map<String,Integer> stats){
        public String path(){return english;}
        public String display(){return enhanced?"强化 · "+label:label;}
    }
    private static final Map<Long,Definition> HASH=new LinkedHashMap<>();
    private static final Map<ResourceLocation,Definition> IDS=new HashMap<>();
    private static final Map<String,List<Definition>> POOLS=new HashMap<>();
    public static final List<Definition> ALL;
    private static Definition add(long hash,String zh,String en,String info,boolean enhanced,Map<String,Integer> stats){
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","source_"+hash);
        var def=new Definition(hash,id,zh,en,info,enhanced,stats);
        HASH.put(hash,def);
        IDS.put(id,def);
        return def;
    }
    private static void pool(List<Definition> pool,String... guns){
        for(var gun:guns)POOLS.put(gun,pool);
    }
    static {
        var m117884138=add(117884138L,"专家精准","Adept Accuracy","+10精准",false,Map.of("1591432999",10));
        var m1197814525=add(1197814525L,"丰足弹药","Abundant Ammo","小幅提升弹药生成速度。",false,Map.of("1931675084",10));
        var m1225726778=add(1225726778L,"专家弹匣","Adept Mag","大幅提高弹匣容量。",false,Map.of("3871231066",40,"925767036",40));
        var m1252257233=add(1252257233L,"强化爆炸范围","Enhanced Blast Radius","+10 爆炸范围",true,Map.of("3614673599",10));
        var m3564974257=add(3564974257L,"全自动改造","Full Auto Retrofit","扣住扳机时将以全自动模式进行射击。",false,Map.of());
        var m1334978104=add(1334978104L,"快速切换枪带","Quick Access Sling","提高此武器的准备和收起速度。",false,Map.of());
        var m1350538053=add(1350538053L,"弹药带","Bandolier","提升弹药生成速度和弹匣容量。",true,Map.of("1931675084",7,"3871231066",20,"925767036",1));
        var m1455043575=add(1455043575L,"强化排气速度","Enhanced Vent Speed","+10排气速度",true,Map.of("4188031367",10));
        var m1523545668=add(1523545668L,"备用弹匣","Backup Mag","大幅提升弹匣容量。",true,Map.of("3871231066",40,"925767036",40));
        var m1525622117=add(1525622117L,"专家平衡","Adept Counterbalance","大幅改善后坐力方向。",false,Map.of("2715839340",35));
        var m1588595445=add(1588595445L,"平衡枪托","Counterbalance Stock","降低武器的后坐力偏转。",false,Map.of("2715839340",15));
        var m1592913511=add(1592913511L,"紧绷","Tension","大幅提升拔枪速度和精度。",true,Map.of("447667954",7,"2961396640",7,"1591432999",7));
        var m1596513538=add(1596513538L,"战术","Tactical","略微提升排气速度和操控性。",false,Map.of("4188031367",6,"943549884",6));
        var m1653281839=add(1653281839L,"强化射弹速度","Enhanced Projectile Speed","+10 射弹速度",true,Map.of("2523465841",10));
        var m1710791394=add(1710791394L,"专家目标获取","Adept Targeting","大幅提升目标获取能力。",false,Map.of("1345609583",7));
        var m1772241052=add(1772241052L,"战术","Tactical","大幅提升填装速度和操控性。",true,Map.of("4188031367",7,"943549884",7));
        var m1847129788=add(1847129788L,"神枪手光学瞄准镜：高","Marksman Optics: High","小幅提高变焦倍率。",false,Map.of("3555269338",2));
        var m1882549863=add(1882549863L,"紧绷","Tension","提升拔枪速度和精度。",false,Map.of("447667954",6,"2961396640",6,"1591432999",6));
        var m1885045197=add(1885045197L,"专家拔枪速度","Adept Draw Time","+10拔枪速度",false,Map.of("2961396640",10,"447667954",10));
        var m2057879635=add(2057879635L,"强化稳定性","Enhanced Stability","+10 稳定性",true,Map.of("155624089",10));
        var m2136827418=add(2136827418L,"空气动力学","Aerodynamics","大幅提升爆炸范围和射弹速度。",true,Map.of("3614673599",7,"2523465841",7));
        var m2243475693=add(2243475693L,"强化精度","Enhanced Accuracy","+10 精度",true,Map.of("1591432999",10));
        var m2254149382=add(2254149382L,"空气动力学","Aerodynamics","提高爆炸范围和射弹速度。",false,Map.of("3614673599",6,"2523465841",6));
        var m2274738792=add(2274738792L,"强化拔枪速度","Enhanced Draw Time","+10 拔枪速度",true,Map.of("2961396640",10,"447667954",10));
        var m229003538=add(229003538L,"专家爆炸范围","Adept Blast Radius","+10爆炸范围",false,Map.of("3614673599",10));
        var m2299766748=add(2299766748L,"专家弹速","Adept Projectile Speed","+10弹速",false,Map.of("2523465841",10));
        var m2400144052=add(2400144052L,"战术","Tactical","提高填装速度和操控性。",false,Map.of("4188031367",6,"943549884",6));
        var m2420924065=add(2420924065L,"弹药带","Bandolier","小幅提升弹药生成速度和弹匣容量。",false,Map.of("1931675084",5,"3871231066",10,"925767036",15));
        var m260490301=add(260490301L,"强化射程","Enhanced Range","+10 射程",true,Map.of("1240592695",10));
        var m2649250174=add(2649250174L,"神枪手光学瞄准镜：低","Marksman Optics: Low","小幅降低变焦倍率。",false,Map.of("3555269338",-2));
        var m285783873=add(285783873L,"平衡枪托","Counterbalance Stock","大幅改善后坐力方向。",true,Map.of("2715839340",35));
        var m2924082573=add(2924082573L,"强化操控性","Enhanced Handling","+10 操控性",true,Map.of("943549884",10));
        var m299264772=add(299264772L,"专家射程","Adept Range","+10射程",false,Map.of("1240592695",10));
        var m3115937974=add(3115937974L,"瞄准协调器","Targeting Adjuster","大幅提升目标获取能力。",true,Map.of("1345609583",7));
        var m3159358855=add(3159358855L,"防抖动","Anti-Flinch","为此武器减少受到的抖动。",false,Map.of());
        var m3228611386=add(3228611386L,"瞄准协调器","Targeting Adjuster","武器具有更好的目标获取能力。",false,Map.of("1345609583",5));
        var m325500297=add(325500297L,"丰足弹药","Abundant Ammo","提升弹药生成速度。",true,Map.of("1931675084",12));
        var m3310993845=add(3310993845L,"近战光学瞄准镜：低","CQC Optics: Low","小幅降低变焦倍率。",false,Map.of("3555269338",-1));
        var m3336648220=add(3336648220L,"备用弹匣","Backup Mag","提高弹匣容量。",false,Map.of("3871231066",30,"925767036",30));
        var m3417406043=add(3417406043L,"弹道","Ballistics","提高射程和稳定性。",false,Map.of("1240592695",6,"155624089",6));
        var m3487893044=add(3487893044L,"边缘","Edge","大幅提升充能速度和防御抗性。",true,Map.of("3022301683",7,"2961396640",7,"209426660",7,"155624089",7));
        var m3656042814=add(3656042814L,"伊卡洛斯握把","Icarus Grip","大幅提升空中效率。",true,Map.of("2714457168",15,"943549884",5));
        var m3720500948=add(3720500948L,"强化发热量","Enhanced Heat Generated","-10发热量",true,Map.of("3481294762",10));
        var m3779301690=add(3779301690L,"强化充能时间","Enhanced Charge Time","+10 充能时间",true,Map.of("2961396640",10));
        var m3789184904=add(3789184904L,"专家伊卡洛斯握把","Adept Icarus Grip","中幅提高空中效率。略微提高操控性。",false,Map.of("2714457168",15,"943549884",5));
        var m4003264426=add(4003264426L,"专家稳定性","Adept Stability","+10稳定性",false,Map.of("155624089",10));
        var m414077027=add(414077027L,"弹道","Ballistics","大幅提升射程和稳定性。",true,Map.of("1240592695",7,"155624089",7));
        var m4278960718=add(4278960718L,"专家操控","Adept Handling","+10操控性",false,Map.of("943549884",10));
        var m52638289=add(52638289L,"近战光学瞄准镜：高","CQC Optics: High","小幅提高变焦倍率。",false,Map.of("3555269338",1));
        var m574010092=add(574010092L,"边缘","Edge","提高充能速度和防御抗性。",false,Map.of("3022301683",6,"2961396640",6,"209426660",6,"155624089",6));
        var m634781242=add(634781242L,"专家填装","Adept Reload","+10填装",false,Map.of("4188031367",10));
        var m711469637=add(711469637L,"强化填装","Enhanced Reload","+10 填装",true,Map.of("4188031367",10));
        var m736000386=add(736000386L,"徒手握把","Freehand Grip","提高腰际射击时的命中率和准备速度。",false,Map.of());
        var m81592656=add(81592656L,"强化冲击力","Enhanced Impact","+10 冲击力",true,Map.of("4043523819",10));
        var m941997506=add(941997506L,"伊卡洛斯握把","Icarus Grip","中幅提高空中效率。",false,Map.of("2714457168",15));
        var m974161790=add(974161790L,"战术","Tactical","提升排气速度和操控性。",true,Map.of("4188031367",7,"943549884",7));
        var m967505927=add(967505927L,"防抖动","Anti-Flinch","大幅减少此武器受到的抖动。",true,Map.of());
        var m2483028032=add(2483028032L,"混乱动能","Chaotic Motion","提供对爆炸范围的不可叠加增益，并降低自我伤害。对自己造成伤害时，你被推行的距离比平常更远。\n\n使用此武器打出快速最后一击时，必定掉落一个强化的重型弹药盒。",false,Map.of());
        var m2483028035=add(2483028035L,"费克鲁的朋友们","Fikrul's Friends","此武器在命中时会召唤友方迷你变异体。",false,Map.of());
        var m2268413950=add(2268413950L,"徒手握把","Freehand Grip","显著提升腰射时的精度和准备速度。",true,Map.of());
        var m1285109625=add(1285109625L,"跳跃射击","Jumpshot","在空中时拉弓会触发更高伤害、更快的拉弓时间、改进的目标捕获能力，以及大幅增加的移动速度，在一小段时间后或你触地时失效。\n\n每次跳跃触发该效果一次，落地片刻后可再次触发。",false,Map.of());
        var m2483028033=add(2483028033L,"满溢枪套","Overflowing Holster","此武器在收回枪套一小段时间后会自动填装弹药。\n\n此效果完全无视弹匣容量。",false,Map.of());
        var m139132552=add(139132552L,"快速切换枪带","Quick Access Sling","大幅提升此武器的收举速度。",true,Map.of());
        var m3785661089=add(3785661089L,"雷达增强装置","Radar Booster","在雷达监测到敌人时，侦测范围略微提高。",false,Map.of());
        var m371216963=add(371216963L,"雷达调谐器","Radar Tuner","当停止瞄准时雷达立即返回。",false,Map.of());
        var m4068571787=add(4068571787L,"雷达调谐器","Radar Tuner","当停止瞄准时雷达立即返回，且略微提升雷达能监测到战斗人员的范围。",true,Map.of());
        var m1285109627=add(1285109627L,"碎裂箭杆","Shattershafts","箭矢和弩弹在飞行一小段距离后会分裂成几个射弹。",false,Map.of());
        var m890612500=add(890612500L,"冲刺之握","Sprint Grip","在冲刺后短暂地大幅提升武器的准备速度和瞄准速度。",true,Map.of());
        var m518387148=add(518387148L,"冲刺之握","Sprint Grip","在冲刺后短暂提高武器的准备速度和瞄准速度。",false,Map.of());
        var m3550545621=add(3550545621L,"眩晕装弹","Stunloader","眩晕勇士可为此武器散热。",false,Map.of());
        var m1893041875=add(1893041875L,"眩晕装弹","Stunloader","眩晕勇士可从备弹中大量填充此武器的弹匣。",true,Map.of());
        var m3024601835=add(3024601835L,"眩晕装弹","Stunloader","眩晕勇士可从备弹中填充此武器的部分弹匣。",false,Map.of());
        var m2554933025=add(2554933025L,"眩晕装弹","Stunloader","眩晕勇士可为此武器散去大量热量。",true,Map.of());
        var m3820243349=add(3820243349L,"协同","Synergy","用此武器造成最后一击，有几率生成与其伤害类型匹配的元素拾取物，或为造成动能伤害的武器生成一个能量球。",false,Map.of());
        var m3634656993=add(3634656993L,"协同","Synergy","用此武器造成最后一击，有更高几率生成与其伤害类型匹配的元素拾取物，或为造成动能伤害的武器生成一个能量球。",true,Map.of());
        var m1285109626=add(1285109626L,"钨弓弦","Tungsten Bowstring","造成更高伤害，但会牺牲拉弓时间和操控性。拉满弓会释放与该武器匹配的元素爆炸。\n\n动能武器会释放与你装备的超能匹配的爆炸。",false,Map.of());
        pool(List.of(m1197814525,m1334978104,m1525622117,m1588595445,m1710791394,m2254149382,m229003538,m2299766748,m2400144052,m3159358855,m3228611386,m3310993845,m3789184904,m4278960718,m52638289,m634781242,m736000386,m941997506,m3785661089,m371216963,m518387148,m3024601835,m3820243349),"weapon_1946491241");
        pool(List.of(m1197814525,m1334978104,m1350538053,m1523545668,m1588595445,m1772241052,m2057879635,m2400144052,m2420924065,m260490301,m285783873,m2924082573,m3115937974,m3159358855,m3228611386,m325500297,m3310993845,m3336648220,m3417406043,m3564974257,m3656042814,m414077027,m52638289,m711469637,m736000386,m941997506,m967505927,m2268413950,m139132552,m3785661089,m371216963,m4068571787,m890612500,m518387148,m1893041875,m3024601835,m3820243349,m3634656993),"weapon_3281285075","weapon_1731355324","weapon_70083888","weapon_501329015","weapon_2563668388","weapon_3961462214","weapon_52683113");
        pool(List.of(m1197814525,m1334978104,m1350538053,m1523545668,m1588595445,m1772241052,m1847129788,m2057879635,m2400144052,m2420924065,m260490301,m2649250174,m285783873,m2924082573,m3115937974,m3159358855,m3228611386,m325500297,m3336648220,m3417406043,m3656042814,m414077027,m711469637,m736000386,m941997506,m967505927,m2268413950,m139132552,m3785661089,m371216963,m4068571787,m890612500,m518387148,m1893041875,m3024601835,m3820243349,m3634656993),"weapon_4230965989","weapon_2990047042","weapon_2302346155","weapon_2884596447","weapon_4153087276","weapon_2531614757","weapon_1346714574");
        pool(List.of(m1197814525,m1334978104,m1350538053,m1523545668,m1588595445,m1772241052,m1847129788,m2057879635,m2400144052,m2420924065,m260490301,m2649250174,m285783873,m2924082573,m3115937974,m3159358855,m3228611386,m325500297,m3336648220,m3417406043,m3564974257,m3656042814,m414077027,m711469637,m736000386,m941997506,m967505927,m2268413950,m139132552,m3785661089,m371216963,m4068571787,m890612500,m518387148,m1893041875,m3024601835,m3820243349,m3634656993),"weapon_1392919471","weapon_3885259140","weapon_1271275406");
        pool(List.of(m1197814525,m1334978104,m1350538053,m1523545668,m1588595445,m1772241052,m2057879635,m2400144052,m2420924065,m260490301,m285783873,m2924082573,m3115937974,m3159358855,m3228611386,m325500297,m3310993845,m3336648220,m3417406043,m3656042814,m414077027,m52638289,m711469637,m736000386,m941997506,m967505927,m2268413950,m139132552,m3785661089,m371216963,m4068571787,m890612500,m518387148,m1893041875,m3024601835,m3820243349,m3634656993),"weapon_4248569242","weapon_1168625549","weapon_2149683300","weapon_424291879","weapon_92459755","weapon_1523151869","weapon_3326135421");
        pool(List.of(m1523545668,m3336648220,m3487893044,m574010092,m81592656,m3785661089,m4068571787,m3820243349,m3634656993),"weapon_3366545721","weapon_1085743380","weapon_2490460292");
        pool(List.of(m117884138,m1197814525,m1334978104,m1525622117,m1588595445,m1710791394,m1847129788,m1882549863,m1885045197,m2400144052,m2649250174,m3159358855,m3228611386,m3789184904,m4003264426,m4278960718,m634781242,m736000386,m941997506,m1285109625,m3785661089,m371216963,m1285109627,m518387148,m3820243349,m1285109626),"weapon_720351794");
        pool(List.of(m1197814525,m1225726778,m1334978104,m1525622117,m1588595445,m1710791394,m1847129788,m2400144052,m2420924065,m2649250174,m299264772,m3159358855,m3228611386,m3336648220,m3417406043,m3564974257,m3789184904,m4003264426,m4278960718,m634781242,m736000386,m941997506,m3785661089,m371216963,m518387148,m3024601835,m3820243349),"weapon_3504336176");
        pool(List.of(m1197814525,m1225726778,m1334978104,m1525622117,m1588595445,m1710791394,m2400144052,m2420924065,m299264772,m3159358855,m3228611386,m3310993845,m3336648220,m3417406043,m3789184904,m4003264426,m4278960718,m52638289,m634781242,m736000386,m941997506,m3785661089,m371216963,m518387148,m3024601835,m3820243349),"weapon_3354242550");
        pool(List.of(m1197814525,m1334978104,m1588595445,m1592913511,m1772241052,m1847129788,m1882549863,m2057879635,m2243475693,m2274738792,m2400144052,m2649250174,m285783873,m2924082573,m3115937974,m3159358855,m3228611386,m325500297,m3656042814,m711469637,m736000386,m941997506,m967505927,m2268413950,m1285109625,m139132552,m3785661089,m371216963,m4068571787,m1285109627,m890612500,m518387148,m3820243349,m3634656993,m1285109626),"weapon_3388655311","weapon_3710082365","weapon_1094998581");
        pool(List.of(m1197814525,m1334978104,m1350538053,m1523545668,m1588595445,m1772241052,m2057879635,m2400144052,m2420924065,m260490301,m285783873,m2924082573,m3115937974,m3159358855,m3228611386,m325500297,m3310993845,m3336648220,m3417406043,m3656042814,m3779301690,m414077027,m52638289,m711469637,m736000386,m941997506,m967505927,m2268413950,m139132552,m3785661089,m371216963,m4068571787,m890612500,m518387148,m1893041875,m3024601835,m3820243349,m3634656993),"weapon_3591141932","weapon_2558925366","weapon_2274706510");
        pool(List.of(m1197814525,m1252257233,m1334978104,m1588595445,m1653281839,m1772241052,m1847129788,m2136827418,m2254149382,m2400144052,m2649250174,m285783873,m2924082573,m3115937974,m3159358855,m3228611386,m325500297,m3656042814,m711469637,m736000386,m941997506,m967505927,m2483028032,m2483028035,m2268413950,m2483028033,m139132552,m3785661089,m371216963,m4068571787,m890612500,m518387148,m1893041875,m3024601835,m3820243349,m3634656993),"weapon_1851777734","weapon_412265080");
        pool(List.of(m1197814525,m1334978104,m1350538053,m1523545668,m1588595445,m1772241052,m1847129788,m2057879635,m2400144052,m2420924065,m260490301,m2649250174,m285783873,m2924082573,m3115937974,m3159358855,m3228611386,m325500297,m3336648220,m3417406043,m3656042814,m3779301690,m414077027,m711469637,m736000386,m941997506,m967505927,m2268413950,m139132552,m3785661089,m371216963,m4068571787,m890612500,m518387148,m1893041875,m3024601835,m3820243349,m3634656993),"weapon_1501688142");
        pool(List.of(m1197814525,m1334978104,m1455043575,m1588595445,m1596513538,m2057879635,m260490301,m285783873,m2924082573,m3115937974,m3159358855,m3228611386,m325500297,m3310993845,m3417406043,m3564974257,m3656042814,m3720500948,m414077027,m52638289,m736000386,m941997506,m974161790,m967505927,m2268413950,m139132552,m3785661089,m371216963,m4068571787,m890612500,m518387148,m3550545621,m2554933025,m3820243349,m3634656993),"weapon_1863583117","weapon_2873508409","weapon_71057630","weapon_4062069077","weapon_954563454","weapon_1419158093","weapon_3984776322","weapon_2819552809","weapon_3146657389","weapon_3146657388","weapon_3210792817");
        pool(List.of(m1197814525,m1334978104,m1588595445,m2254149382,m2400144052,m3159358855,m3228611386,m3310993845,m52638289,m736000386,m941997506,m3785661089,m371216963,m518387148,m3024601835,m3820243349),"mountaintop");
        pool(List.of(m1197814525,m1334978104,m1588595445,m2400144052,m2420924065,m3159358855,m3228611386,m3310993845,m3336648220,m3417406043,m52638289,m736000386,m941997506,m3785661089,m371216963,m518387148,m3024601835,m3820243349),"mindbendersambition");
        ALL=List.copyOf(HASH.values());
    }
    public static Definition get(ResourceLocation id){return IDS.get(id);}
    public static Definition byHash(int key){return HASH.get(Integer.toUnsignedLong(key));}
    public static List<Definition> choices(ItemStack stack){
        if(!(stack.getItem() instanceof GunItem gun))return List.of();
        var key=gun.getGunId(stack);
        return key==null||!key.getNamespace().equals("destiny2_gunpack")?List.of():POOLS.getOrDefault(key.getPath(),List.of());
    }
    public static boolean hasGeneralSlot(ItemStack stack){return !choices(stack).isEmpty();}
    public static boolean isAdept(ItemStack stack){
        return stack.getItem() instanceof GunItem gun&&gun.getFixedRarity()==Rarity.LEGENDARY&&stack.getOrDefault(ModDataComponents.ADEPT.get(),false);
    }
    public static boolean allowed(ItemStack stack,Definition d){
        return d!=null&&(!d.enhanced||stack.getOrDefault(ModDataComponents.TIER.get(),1)>=4)
            &&(!d.english.startsWith("Adept ")||isAdept(stack))&&choices(stack).contains(d);
    }
    public static Definition current(ItemStack stack){
        var data=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if(data==null||data.mods().isEmpty())return null;
        for(var key:data.mods()){
            var d=get(key);
            if(allowed(stack,d))return d;
        }
        return null;
    }
    public static boolean active(ItemStack gun,long hash){var d=current(gun);return d!=null&&d.hash==hash;}
    public static double investment(ItemStack gun,String stat){
        var d=current(gun);return d==null?0:d.stats.getOrDefault(stat,0);
    }
    public static float timing(ItemStack gun,String action){
        if(!action.equals("draw")&&!action.equals("put_away"))return 1;
        var mod=current(gun);if(mod==null)return 1;
        if(mod.hash==1334978104L)return .9f;
        return action.equals("draw")&&mod.hash==736000386L?.95f:1;
    }
    private WeaponMods(){}
}
