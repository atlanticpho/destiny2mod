package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** One behavior identity per roll family. IDs are selected plug identities,
 * independent of weapon, pool generation, localized name and roll order.
 * A third key represents a normal reissue. Dedicated weapon consumers keep
 * their own state machines; this catalog also describes their selection. */
public enum RollTrait {
    AIR_ASSAULT(3722653512L,2898218424L),
    BIPOD(1439600632L,2282937672L),
    LASTING(3927722942L,1167468626L),
    BAIT(3078487919L,3744057135L), // 诱导推销
    BLADE_LOGIC(31345821L,639190697L), // 邪剑守则
    DISORIENT(2289534249L,3914874605L), // 迷惑爆发
    MICRO_MISSILE(1202584452L,2138673996L), // 辅助炸药
    ADAGIO(3673922083L,2889515627L), // 柔缓
    CLOSE_MELEE(4190679284L,820036316L), // 近接能量
    BLOOM(2922950962L,2078520142L), // 结晶残花
    ONSLAUGHT(95528736L,956288240L), // 猛攻
    STATS_FOR_ALL(1583705720L,1409206216L), // 全面提升
    CHAOS(3640170453L,1817983009L), // 混沌重塑
    SLICE(923806249L,3422796781L), // 切割
    HATCHLING(831391274L,102912326L), // 幼雏
    HEADSEEKER(460017080L,4045335048L,2578928833L), // 死亡寻觅者
    QUICKDRAW(706527188L,1961144892L), // 光速拔枪
    WHIRLWIND(3913600130L,147913470L), // 旋风利刃
    PARACAUSAL(1546142478L,983853954L), // 二元轨道
    RIMESTEALER(1955165503L,2617553311L), // 霜华窃取者
    TEMPO(201365942L,3523746922L), // 弓手节奏
    IMPULSE(951095735L,3878366039L), // 脉冲增幅器
    HEADSTONE(124408337L,1171887445L), // 墓碑
    GAMBIT(3414324643L,2662236651L), // 弓手的智谋
    ONE_TWO(2679249093L,788178929L), // 雪上加霜
    BARREL(2360754333L,2459015849L), // 战嚎炮管
    BREACH(3182497402L,1767911158L), // 维度偏移
    MULTIKILL(2305480722L,2260261934L), // 超级杀戮弹匣
    ENVY(968510818L,424370782L), // 嫉妒刺客
    ALL_STAR(1226351311L,3251326479L), // 全明星
    CLUSTER(1275731761L,2091001077L), // 集束炸弹
    SHOOT_LOOT(3700496672L,2840833776L), // 边打边劫
    BACKUP(1600092898L,828056542L), // B计划
    FRAGILE(2451262963L,1609056795L), // 脆弱专注
    CONTROLLED(2594592626L,2037312142L), // 受控连射
    CONSTRUCT(1918398421L,3422375969L), // 爆破之构
    AIR_TRIGGER(1421772400L,3291427296L), // 空中扳机
    DESPERADO(3047969693L,624891305L), // 亡命之徒
    CLOWN(2284787283L,3563868667L), // 小丑皇弹药筒
    EDDY(684456054L,2785334058L), // 涡流电流
    FLASH(2244851822L,2860991074L), // 闪电反击
    EAGER(2077819806L,1618208178L), // 急切刀锋
    COUNTER(3016987351L,1145640183L), // 强力反击
    TURNABOUT(2209918983L,2000295559L), // 还治彼身
    GRAVE(1631667848L,402033656L), // 盗墓者
    TRACKING(3977735242L,406461158L), // 追踪模块
    TRIBUTE(113508675L,177189259L), // 收割者贡品
    SPECIAL_EDGE(4132187021L,2581144697L), // 尖锐收割
    LIGHT_TOUCH(2458610193L,2133978453L), // 光能之触
    RECURSION(1195158366L,838873202L), // 周而复始
    WITHERING(1134488199L,2904194311L), // 枯萎凝视
    LUCKY(2054520291L,4170193963L), // 幸运的一击
    STEADY(509074078L,843318450L), // 稳健之手
    STICKY(3252937884L,122204356L), // 粘附弹药
    HOWL(2720533289L,3042219245L), // 宏伟之嚎
    SEVER(960997401L,3244229373L), // 撕裂
    AMBITIOUS(2010801679L,3797647183L), // 刺客野心
    TACTICAL("tactical_mag_trait"), // 战术弹匣·特性
    PIERCING("armor_piercing"), // 穿透
    EFFIGY(798520364L), // 进化
    PACK(3874977694L), // 集群猎人
    HEIRLOOM(2496039278L), // 赶牛者
    DANGER(960810156L,1077019636L), // 危险区域
    MULLIGAN(3337692349L), // 重新调度
    FIELD(777589559L), // 沙场备战
    IGNITION(3504197951L), // 不测回响
    COMPULSIVE(671806388L), // 强制填装
    BLIGHT(745965939L), // 倾家荡产
    ADAPTIVE(1281243303L), // 适应性重炮
    REFLECT(458552176L), // 鸬鹚反转
    COMBO(640727985L), // 鸬鹚连击
    SUPERCONDUCTOR(1530804125L), // 超导体
    LIGHTNING(1419069769L), // 闪电弹药
    SHATTER(1549056416L), // 碎裂射击
    PARASITISM(3242533954L), // 寄生
    DEVOURER(2921090754L), // 灵魂吞噬者
    DISORIENT_SHIELD(3275789089L), // 盾牌迷途
    NEST(2057080438L); // 造义
    private final String normal, enhanced, reissue;
    RollTrait(String legacy){normal=legacy;enhanced=reissue=null;}
    RollTrait(long normal){this(normal,0,0);}
    RollTrait(long normal,long enhanced){this(normal,enhanced,0);}
    RollTrait(long normal,long enhanced,long reissue){
        this.normal="source_"+normal;
        this.enhanced=enhanced==0?null:"source_"+enhanced;
        this.reissue=reissue==0?null:"source_"+reissue;
    }
    private static final java.util.Map<String,RollTrait> BY_ID;
    static {
        var index=new java.util.HashMap<String,RollTrait>();
        for(var trait:values()){
            trait.register(index,trait.normal);
            trait.register(index,trait.enhanced);
            trait.register(index,trait.reissue);
        }
        BY_ID=java.util.Map.copyOf(index);
    }
    private void register(java.util.Map<String,RollTrait> index,String path){
        if(path!=null&&index.putIfAbsent(path,this)!=null)throw new IllegalStateException("Duplicate perk "+path);
    }
    public static RollTrait lookup(ResourceLocation id){
        return id==null||!"destiny2mod".equals(id.getNamespace())?null:BY_ID.get(id.getPath());
    }
    public static boolean supports(long hash){return BY_ID.containsKey("source_"+hash);}
    private int rank(ResourceLocation id){
        if(id==null||!id.getNamespace().equals("destiny2mod"))return 0;
        var path=id.getPath();
        return path.equals(enhanced)?2:path.equals(normal)||path.equals(reissue)?1:0;
    }
    public int rank(ItemStack gun){
        var data=gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        return data==null?0:Math.max(rank(data.selectedTrait1()),rank(data.selectedTrait2()));
    }
    public boolean on(ItemStack gun){return rank(gun)>0;}
    public int value(ItemStack gun,int normal,int enhanced){return switch(rank(gun)){case 1->normal;case 2->enhanced;default->0;};}
}