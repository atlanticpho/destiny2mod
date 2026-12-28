package com.atlanticpho.destiny2mod.armor;
/** Bounded Minecraft balance. 0–100 recovery/handling, 100–200 damage/defense. */
public final class ArmorStatRules {
 public static double low(int v){return Math.clamp(v,0,100)/100.0;}
 public static double high(int v){return Math.clamp(v-100,0,100)/100.0;}
 public static int recoveryStep(int value,int tick){int rate=Math.clamp(value,0,100);return 1+(Math.floorMod(tick,100)*rate%100+rate>=100?1:0);}
 public static float damage(ArmorStat stat,int v){return (float)(1+high(v)*switch(stat){case WEAPONS->.15;case GRENADE->.65;case MELEE->.30;case SUPER->.45;default->0;});}
 public static float reload(int v){return (float)(1-.30*low(v));}
 public static int refill(int current,int capacity,int reserve){if(current<0||capacity<=0||reserve<=0)return 0;return Math.max(0,Math.min(Math.min(capacity-current,reserve),Math.max(1,(int)Math.ceil(capacity*.1))));}
 public static boolean affordable(int balance,int cores,int prisms,int alloys,ArmorGrowth.Quote q){return q.allowed()&&balance>=q.glimmer()&&cores>=q.cores()&&prisms>=q.prisms()&&alloys>=q.alloys();}
}
