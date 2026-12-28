package com.atlanticpho.destiny2mod.combat;
/** Minecraft balance values; not a claim of original engine damage units. */
public final class SunshotRules {
    public static float radialDamage(float peak,double distance,double radius){
        if(radius<=0||distance<0||distance>radius)return 0;
        return peak*(float)(1-.6*distance/radius);
    }
    public static int scorch(int oldStacks,boolean expired){return Math.min(100,(expired?0:Math.max(0,oldStacks))+10);}
    public static int transfer(int magazine,int capacity,int reserves){return Math.max(0,Math.min(Math.max(0,capacity-magazine),Math.max(0,reserves)));}
    public static int pickup(int current,int cap,int offered){return Math.max(0,Math.min(Math.max(0,cap-current),Math.max(0,offered)));}
    private SunshotRules(){}
}
