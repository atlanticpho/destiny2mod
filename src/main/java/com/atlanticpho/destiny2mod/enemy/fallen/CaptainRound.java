package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import net.minecraft.world.phys.Vec3;

/** 245298 weapon.barrel -> 80802AA1. Units cross the same bridge as player projectiles.
 * 0x70 and 0x7c are used as conservative time and distance bounds in MC. */
public enum CaptainRound {
    // 245298 80E13E59 / 91DB37F6. Range rows 6/84/29/80, aim rows 7/25/24/67 (+12).
    // MC interpretation: hard envelope, preferred band, outer falloff, release cone.
    CANNON("80A6D809", "80A6DFE8", 25,   0,   5, 100,  .20, 50, 25, 30, 45, 10),
    FORK  ("80A6DBF2", "80A6DC28", 22,   .1,  4, 67,  1.65, 60,  3,  8, 55, 10),
    TUBE  ("80A6DEFD", "80A6DEE1", 12.5, .1,  9, 50,  1.50, 40, 20, 25, 35, 10),
    LONG  ("80A6DFB7", "80A6DFAD", 20,   .5,  5, 100, 6.00, 80, 10, 15, 75, 20),
    // Append to keep the infantry wire IDs stable. Heavy shares the same
    // barrel on both gun entities. Each release carries the firing side.
    SHANK("80E1AF0C","80A6DB57",45,2,50),
    TRACER("80E1AF0D","80A6DDDB",150,1,90),
    HEAVY_LEFT("80CF1842","80CF1C10",70,15,65),
    HEAVY_RIGHT("80CF1843","80CF1C10",70,15,65),
    DETONATION("80E1AF0A","80E10EA1",0,0,0),
    EYE("80E109AF","80A6D980",20,.1,4,57),
    EXILE_EYE("80E324D8","80A6DBED",45,0,15,100),
    PRIME_EYE("80E2A86F","80CF3EE7",55,0,15,300),
    // 80E13E59 group 8EBA5B6C, range rows 212 (pair), 211 (arm), 210 (top).
    BRIG("80E15986","80E16003",30,.1,9,150,3,90,30,40,105,0),
    LARGE_BRIG("80E236A6","80E15AFF",30,.1,9,150,3,90,30,40,105,0),
    TRIPOD("80CB440E","80A71F4E",40,0,2,110),
    ROTARY("80CC0B7F","80CC0B64",40,0,2,110),
    BRIG_SHELL("80E1602E","80E161C5",70,.45,1,100,7,90,7,90,100,0),
    LARGE_SHELL("80E15B16","80E15A8E",70,.45,1,225,7,90,7,90,100,0),
    BRIG_BURST("80E16031","80E161C1",70,.1,4,100,3,90,25,30,150,0),
    LARGE_BURST("80E15B13","80E15B86",70,.1,4,100,3,90,25,30,150,0),
    BRIG_RIGHT("80E15986","80E16003",30,.1,9,150,3,90,30,40,105,0),
    LARGE_RIGHT("80E236A6","80E15AFF",30,.1,9,150,3,90,30,40,105,0),
    // MC indirect fire. Reuses the large Solar shell visual, distinct wire identity and ballistics.
    LARGE_RACK("80E15B16","80E15A8E"),
    CABAL_SLUG("80CF142C","80CF1410",25,0.5,5,100),
    CABAL_RIFLE("80CF176D","80CF1765",55,0,2,100),
    CABAL_HEAVY("80CF142E","80CF13E9",30,0.1,4,55),
    CABAL_SNIPER("80CF1428","80CF136A",150,0,1,150),
    CABAL_LAUNCHER("80CF1430","80CF13AE",30,0.6,6,100),
    CABAL_FLAME("80CF1426","80CF133E",40,1.25,5,100),
    CABAL_ROTARY("80CF1781","80CF1026",110,0,1,100),
    CABAL_RAIL("80CF142A","80CF1400",110,0.45,1,100),
    ZAHN_SNIPER("80D0F2DE","80D0F309",650,0,1,150),
    ZAHN_HEAVY("80D0F2E2","80D0F30D",30,0.1,4,100),
    CABAL_SCORPIUS("80E1B033","80CF1784",110,0,1,100),
    GOLIATH_MAIN("80D0F133","80CF1626",48,0.45,15,200),
    GOLIATH_MORTAR("80D0F19F","80CF1605",15,0.55,15,100),
    GOLIATH_MG("80D0F24E","80CF1597",55,0,15,100),
    CABAL_MISSILE("80E1B0EE","80E1C609",3,0,15,50),
    // 616C +1520 has no distance cap. Bound it by the 7-second flight time.
    CABAL_GRENADE("80E2EE5C","80E1C09F",26,1.4,7,182);

    private static final CaptainRound[] BY_ID=values();
    public final String weapon, projectile;
    public final double speed, gravity, distance;
    public final int ticks;
    final double minSq, maxSq, nearSq, farSq, falloffSq, coneSq;

    public boolean airborne(){return ordinal()>=SHANK.ordinal();}

    CaptainRound(String weapon,String projectile){
        this.weapon=weapon;this.projectile=projectile;
        speed=4;gravity=.14;distance=144;ticks=40;
        minSq=nearSq=16*16;maxSq=farSq=falloffSq=68*68;coneSq=0;
    }
    CaptainRound(String weapon,String projectile,double speed,int seconds,double distance){
        this(weapon,projectile,speed,0,seconds,distance,0,distance,0,distance,distance,0);
    }
    public boolean company(){return ordinal()>=EYE.ordinal();}
    double splash(){
        return switch(this){
            case GOLIATH_MAIN,GOLIATH_MORTAR -> 4;
            case CABAL_LAUNCHER,CABAL_MISSILE,CABAL_GRENADE -> 2.5;
            case CABAL_FLAME -> 1.4;
            case EYE,EXILE_EYE,PRIME_EYE -> 2.25;
            case BRIG,LARGE_BRIG,BRIG_RIGHT,LARGE_RIGHT -> 2.75;
            case BRIG_SHELL,LARGE_SHELL,LARGE_RACK,CANNON,LONG -> 3.5;
            default -> 0;
        };
    }
    CaptainRound(String weapon,String projectile,double speed,double scale,int seconds,double distance){
        this(weapon,projectile,speed,scale,seconds,distance,0,distance,0,distance,distance,0);
    }
    CaptainRound(String weapon,String projectile,double speed,double scale,int seconds,double distance,
                 double min,double max,double near,double far,double falloff,double degrees) {
        minSq=square(NativeSkillMetric.blocks(min));
        maxSq=square(NativeSkillMetric.blocks(Math.min(max,distance)));
        nearSq=square(NativeSkillMetric.blocks(near));
        farSq=square(NativeSkillMetric.blocks(far));
        falloffSq=square(NativeSkillMetric.blocks(falloff));
        coneSq=square(Math.cos(Math.toRadians(degrees)));
        this.weapon=weapon;
        this.projectile=projectile;
        this.speed=NativeSkillMetric.blocks(speed)/20;
        gravity=NativeSkillMetric.projectileGravityPerTickSquared(scale);
        this.distance=NativeSkillMetric.blocks(distance);
        ticks=seconds*20;
    }

    // 80E1C5F5 +344 -> 8080295A -> 8080862F. Integrate the authored
    // 3..18 smoothstep for the initial network prediction only. The
    // authoritative sweep applies target-dependent feedback each step.
    public static double missileTravel(double ticks){
        if(ticks>=40)return 140+6*(ticks-40);
        double x=Math.max(ticks,0)*.025;
        return 40*x*(1+5*x*x*(1-.5*x));
    }

    private static double square(double x) {return x*x;}

    boolean inRange(double d2) {return d2>=minSq && d2<=maxSq;}

    // Host cadence stays bounded by the existing weapon cooldown and the complete fire clip.
    // Pattern rows 11/39/34/97 are distinct, but the time pairs are not authenticated RPM.
    int salvo(double d2) {
        if(d2>falloffSq)return 1;
        return switch(this) {
            default -> 1;
            case FORK -> d2>farSq?2:3;
            case TUBE -> d2<nearSq?2:3;
        };
    }

    public static CaptainRound byId(int id) {
        if(id<0||id>=BY_ID.length)throw new IllegalArgumentException("Invalid Captain round");
        return BY_ID[id];
    }

    public static CaptainRound forWeapon(String weapon) {
        for(var round:BY_ID)if(round.weapon.equals(weapon))return round;
        throw new IllegalArgumentException("No Captain barrel for "+weapon);
    }

    /** Shorter positive flight time for |delta + g*t^2/2| = speed*t.
     * Rationalized to avoid cancellation at low gravity. */
    public Vec3 aim(Vec3 delta) {
        if(this==LARGE_RACK){
            double flight=24;
            Vec3 v=delta.scale(1/flight).add(0,.5*gravity*flight,0);
            return v.y>.25&&v.lengthSqr()<=speed*speed?v:Vec3.ZERO;
        }
        double d2=delta.lengthSqr(), b=speed*speed-gravity*delta.y;
        double disc=b*b-gravity*gravity*d2;
        if(d2<1e-10||disc<0||b<=0)return Vec3.ZERO;
        double t2=2*d2/(b+Math.sqrt(disc));
        return delta.add(0,.5*gravity*t2,0).scale(1/Math.sqrt(t2));
    }
}
