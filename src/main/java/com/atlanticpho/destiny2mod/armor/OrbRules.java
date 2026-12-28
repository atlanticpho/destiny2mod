package com.atlanticpho.destiny2mod.armor;
public final class OrbRules {
 public static final int LIFETIME=600,PICKUP_DELAY=10,NORMAL_ENERGY=288,SUPER_ENERGY=504;
 public static boolean eligible(boolean alive,boolean chosen,boolean spectator,boolean superActive,boolean creator,boolean superOrb,boolean allied,boolean picked,int age){return alive&&chosen&&!spectator&&!superActive&&(!creator||!superOrb)&&allied&&!picked&&age>=PICKUP_DELAY&&age<LIFETIME;}
 public static boolean multikill(long now,long prior){return now>=prior&&now-prior<=100;}
}
