package com.atlanticpho.destiny2mod.ability;

/** C3B0F0 Work16/17 -> C3111A, selected by original recipient predicates.
 * Exported source and instruction evidence: native_swarm_grenade_damage_events.json.
 * This policy does not assign a native actor type to a Minecraft entity. */
public final class NativeSwarmDamagePolicy {
    public static final double SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
    public interface Facts {
        boolean hasField3c();
        /** Required only for the selected original actor+3C branch. */
        boolean kindMask18000();
        /** Null means the actual absence of native977A, not an unknown input.
         * Unavailable inputs on an actor that has the component must throw. */
        int[] merged977ATags();
    }
    /** Ordinary MC actors have neither original3C nor native977A. This is a
     * concrete absence interface; no authored native category is fabricated. */
    public static final Facts ORDINARY_MC=new Facts(){
        public boolean hasField3c(){return false;}
        public boolean kindMask18000(){throw new IllegalStateException("Native category input was not selected for ordinary MC actors");}
        public int[] merged977ATags(){return null;}
    };
    public static int selectWork(Facts facts){
        int[] tags=facts.merged977ATags();
        if(tags!=null&&tags.length!=14)throw new IllegalArgumentException("Original977A must provide fourteen tag words");
        boolean tagged=tags!=null&&(tags[6]&0x8000)!=0;
        // Native compiled976E masks: Work17 requires this bit, Work16
        // excludes it. Simplifying the pure predicate under known absence
        // avoids querying an unavailable native category on MC entities.
        if(tagged)return 17;
        return !facts.hasField3c()||facts.kindMask18000()?16:-1;
    }
    public static double sourceRadius(int work,double work16QueryScale){
        if(!Double.isFinite(work16QueryScale)||work16QueryScale<0)throw new IllegalArgumentException("Explicit finite nonnegative query scale required");
        return switch(work){
            case 16 -> Float.intBitsToFloat(0x3FB33333)*work16QueryScale;
            case 17 -> Float.intBitsToFloat(0x40000000); // own C8 constant1
            default -> throw new IllegalArgumentException("Not a selected Swarm damage work");
        };
    }
    public static float weight(int work,double closestDistanceSource,double work16QueryScale){
        return weightAtRadius(work,closestDistanceSource,sourceRadius(work,work16QueryScale));
    }
    static float weightAtRadius(int work,double closestDistanceSource,double radius){
        if(!Double.isFinite(closestDistanceSource)||closestDistanceSource<0)throw new IllegalArgumentException("Actual source-space distance required");

        if(radius<=0||closestDistanceSource>radius)return 0;
        // 28B0C0 type2: proximity=clamp(1-distance/effectiveRadius).
        // 17266C6..17266CE passes1-proximity to this work's own curve98.
        return NativeSwarmDamageCurves.sample(work==16?"16":"17",(float)(closestDistanceSource/radius),0).x();
    }
    private NativeSwarmDamagePolicy(){}
}
