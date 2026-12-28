package com.atlanticpho.destiny2mod.armor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.*;

/** Immutable layers. Power stays solely in LIGHT_LEVEL so infusion cannot diverge. */
public record D2ArmorData(int schemaVersion, int tier, GuardianClass guardianClass, ArmorArchetype archetype,
                          List<Integer> baseStats, String setId, int masterworkLevel, List<Integer> modStats,
                          Tuning tuning, boolean exotic, String exoticPerk, String source, List<Integer> partMods) {
    public D2ArmorData(int version,int tier,GuardianClass owner,ArmorArchetype type,List<Integer> base,String set,
                       int level,List<Integer> mods,Tuning tuning,boolean exotic,String perk,String source){
        this(version,tier,owner,type,base,set,level,mods,tuning,exotic,perk,source,ArmorMod.EMPTY);
    }
    public static final List<Integer> ZERO = List.of(0,0,0,0,0,0);
    private static final Codec<List<Integer>> STATS = Codec.intRange(0,200).listOf().validate(v -> v.size()==6
        ? com.mojang.serialization.DataResult.success(v) : com.mojang.serialization.DataResult.error(()->"Expected six armor stats"));
    public record Tuning(int tunedStat, String mode, int donor) {
        public static final Codec<Tuning> CODEC=RecordCodecBuilder.<Tuning>create(i->i.group(
            Codec.intRange(0,5).fieldOf("tuned_stat").forGetter(Tuning::tunedStat),
            Codec.STRING.fieldOf("mode").forGetter(Tuning::mode),
            Codec.intRange(-1,5).fieldOf("donor").forGetter(Tuning::donor)).apply(i,Tuning::new)).validate(v->v.valid()?com.mojang.serialization.DataResult.success(v):com.mojang.serialization.DataResult.error(()->"Invalid tuning"));
        public boolean valid() { return tunedStat>=0 && tunedStat<=5 && donor>=-1 && donor<=5 && (mode.equals("none")||mode.equals("swap")||mode.equals("balance"))
            && (!mode.equals("swap") || (donor>=0 && donor!=tunedStat)); }

    }
    public static final Codec<D2ArmorData> CODEC=RecordCodecBuilder.<D2ArmorData>create(i->i.group(
        Codec.intRange(1,1).fieldOf("schema_version").forGetter(D2ArmorData::schemaVersion),
        Codec.intRange(1,5).fieldOf("tier").forGetter(D2ArmorData::tier),
        GuardianClass.CODEC.fieldOf("class").forGetter(D2ArmorData::guardianClass),
        ArmorArchetype.CODEC.fieldOf("archetype").forGetter(D2ArmorData::archetype),
        STATS.fieldOf("base_stats").forGetter(D2ArmorData::baseStats),
        Codec.STRING.fieldOf("set").forGetter(D2ArmorData::setId),
        Codec.intRange(0,5).fieldOf("masterwork_level").forGetter(D2ArmorData::masterworkLevel),
        STATS.fieldOf("mod_stats").forGetter(D2ArmorData::modStats),
        Tuning.CODEC.fieldOf("tuning").forGetter(D2ArmorData::tuning),
        Codec.BOOL.fieldOf("exotic").forGetter(D2ArmorData::exotic),
        Codec.STRING.fieldOf("exotic_perk").forGetter(D2ArmorData::exoticPerk),
        Codec.STRING.fieldOf("source").forGetter(D2ArmorData::source),
        Codec.INT.listOf().optionalFieldOf("part_mods",ArmorMod.EMPTY).forGetter(D2ArmorData::partMods)).apply(i,D2ArmorData::new)).validate(v->v.valid()?com.mojang.serialization.DataResult.success(v):com.mojang.serialization.DataResult.error(()->"Invalid armor layers"));
    public D2ArmorData {
        baseStats=List.copyOf(baseStats);modStats=List.copyOf(modStats);partMods=List.copyOf(partMods);
    }
    public boolean valid() {
        if(schemaVersion!=1 || tier<1 || tier>5 || masterworkLevel<0 || masterworkLevel>5
            || baseStats.size()!=6 || modStats.size()!=6
            || (exotic && tier!=5) || !tuning.valid())return false;
        int sum=0, positives=0, added=0;
        for(int i=0;i<6;i++){
            int stat=baseStats.get(i), mod=modStats.get(i);
            if(stat<0 || stat>200 || mod<0 || mod>10)return false;
            if(stat>0)positives++;
            sum+=stat;
            added+=mod;
        }
        int min=tier==5?75:46+6*tier;
        if(added>10 || positives!=3 || sum<min || sum>(tier==5?75:min+5))return false;
        if(partMods.size()!=ArmorMod.COUNT-1)return false;
        ArmorSlot owner=null;
        for(int key:partMods)if(key!=0){
            var mod=ArmorMod.byKey(key);
            if(mod==null||mod.part==null||owner!=null&&owner!=mod.part)return false;
            owner=mod.part;
        }
        if(energyUsed()>energyCapacity())return false;
        if(!tuning.mode().equals("none") && (tier!=5 || masterworkLevel!=5))return false;
        return baseStats.get(archetype.primary)>baseStats.get(archetype.secondary)
            && (tier!=5 || (baseStats.get(archetype.primary)==30 && baseStats.get(archetype.secondary)==25));
    }
    /** The shared roll id and the class-specific appearance keys map to
     * the same six-socket profile. Legacy and exotic profiles keep their own slots. */
    public boolean hasPartSockets(){
        if(setId.equals("techsec"))return true;
        var def=ArmorCatalog.get(setId);
        return def!=null&&(def.exotic()||def.rarity()==com.atlanticpho.destiny2mod.component.Rarity.LEGENDARY);
    }
    public boolean fits(ArmorSlot part){
        for(int key:partMods)if(key!=0&&ArmorMod.byKey(key).part!=part)return false;
        return true;
    }
    public int energyUsed(){
        int cost=0;
        for(int bonus:modStats)if(bonus!=0)cost+=bonus==5?1:3;
        for(int key:partMods)if(key!=0)cost+=ArmorMod.byKey(key).cost;
        return cost;
    }
    public int energyCapacity(){return tier>=4?11:10;}
    private int beforeTuning(int index){
        // A valid roll has exactly three positive lanes. Its other three receive masterwork.
        int base=baseStats.get(index);
        return (base==0?masterworkLevel:base)+modStats.get(index);
    }
    int effectiveStat(int index){
        int value=beforeTuning(index);
        if(tuning.mode().equals("swap")&&beforeTuning(tuning.donor())>=5){
            if(index==tuning.donor())value-=5;
            if(index==tuning.tunedStat())value+=5;
        }else if(tuning.mode().equals("balance")){
            int lower=0;
            for(int i=0;i<6;i++){
                int other=beforeTuning(i);
                if(other<value||other==value&&i<index)lower++;
            }
            if(lower<3)value++;
        }
        return value;
    }
    public List<Integer> effectiveStats(){
        return List.of(effectiveStat(0),effectiveStat(1),effectiveStat(2),effectiveStat(3),effectiveStat(4),effectiveStat(5));
    }
    public D2ArmorData withGrowth(int level,List<Integer> mods,Tuning selection) {
        return new D2ArmorData(schemaVersion,tier,guardianClass,archetype,baseStats,setId,level,mods,selection,exotic,exoticPerk,source,partMods);
    }
    D2ArmorData withSocket(int socket,ArmorMod mod){
        if(socket==0){
            var stats=new ArrayList<>(ZERO);
            if(mod!=null)stats.set(mod.stat.ordinal(),mod.points);
            return withGrowth(masterworkLevel,stats,tuning);
        }
        var parts=new ArrayList<>(partMods);
        parts.set(socket-1,mod==null?0:(int)mod.hash);
        return new D2ArmorData(schemaVersion,tier,guardianClass,archetype,baseStats,setId,masterworkLevel,
                modStats,tuning,exotic,exoticPerk,source,parts);
    }
    public static D2ArmorData roll(int tier,GuardianClass clazz,ArmorArchetype archetype,String set,boolean exotic,String source,Random random) {
        if(exotic)tier=5;
        if(tier<1 || tier>5)throw new IllegalArgumentException("tier");
        int budget=tier==5?75:46+6*tier+random.nextInt(6);
        var stats=new ArrayList<>(ZERO);int third;
        do{third=random.nextInt(6);}while(third==archetype.primary || third==archetype.secondary);
        int primary=Math.round(budget*.4f),secondary=Math.round(budget/3f);
        stats.set(archetype.primary,primary);stats.set(archetype.secondary,secondary);stats.set(third,budget-primary-secondary);
        return new D2ArmorData(1,tier,clazz,archetype,stats,set,0,ZERO,new Tuning(random.nextInt(6),"none",-1),exotic,"",source);
    }
}
