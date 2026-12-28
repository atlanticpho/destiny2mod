package com.atlanticpho.destiny2mod.armor;

import static com.atlanticpho.destiny2mod.armor.ArmorMod.*;

/** Armor Mods tab of the Destiny Data Compendium. Percentages are basis points
 * of a full charge, before host cooldown / stat conversion. */
public final class ArmorModRules {
    private ArmorModRules() {}
    public static final int LOCK_TICKS=6*20;
    public static int copies(D2ArmorData data,ArmorMod mod){
        if(data==null)return 0;
        int count=0;
        for(int key:data.partMods())if(key==(int)mod.hash)count++;
        return count;
    }
    private static int rank(int n,int first,int second,int third){
        return switch(n){case 0->0;case 1->first;case 2->second;case 3->third;
            default->throw new IllegalArgumentException("Invalid socket count");};
    }
    public static int energy(ArmorMod mod,int n,boolean pvp){
        int amount=switch(mod){
            case MOMENTUM_TRANSFER,BOLSTERING_DETONATION,IMPACT_INDUCTION,FOCUSING_STRIKE,BOMBER,OUTREACH ->
                rank(n,1200,1700,2000);
            case INNERVATION,INVIGORATION -> rank(n,1000,1300,1500);
            case INSULATION -> rank(n,400,500,600);
            case ABSOLUTION -> rank(n,500,750,1000);
            case DISTRIBUTION -> rank(n,400,600,700);
            default -> throw new IllegalArgumentException(mod.name());
        };
        return pvp&&mod.part!=ArmorSlot.LEGS?amount/2:amount;
    }
    public static int classFactor(GuardianClass kind){
        return switch(kind){case HUNTER->10;case TITAN->12;case WARLOCK->20;};
    }
    public static int superOnCast(int dynamo,int distribution,GuardianClass kind,boolean pvp){
        // Only two Dynamo ranks are documented. A third is not offered for purchase.
        int bonus=pvp?rank(dynamo,125,240,240):rank(dynamo,250,400,400);
        return (bonus+rank(distribution,200,300,400)/(pvp?2:1))*classFactor(kind)/10;
    }
    public static int killEnergy(int stacks,int tier,boolean guardian){
        int base=guardian?150:switch(tier){case 1,2->100;case 3->300;case 4->500;default->throw new IllegalArgumentException();};
        return base*rank(stacks,10,14,16)/10;
    }
    public static int restore(int count){return rank(count,16,21,21);}
    public static int healthBuff(int count){return rank(count,0,15,20);}
    private static double retained(int n){return (100-rank(n,15,25,30))/100d;}
    public static double incoming(D2ArmorData data,double distanceSq,boolean splash){
        if(data==null)return 1;
        double scale=splash?retained(copies(data,CONCUSSIVE_DAMPENER)):1;
        if(distanceSq<=25)scale*=retained(copies(data,MELEE_DAMAGE_RESISTANCE));
        if(distanceSq>=900)scale*=retained(copies(data,SNIPER_DAMAGE_RESISTANCE));
        return scale;
    }
    public static int ticks(int full,int points){return (int)(((long)full*points+5000)/10000);}
}
