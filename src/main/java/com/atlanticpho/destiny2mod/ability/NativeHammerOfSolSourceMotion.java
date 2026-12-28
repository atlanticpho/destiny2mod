package com.atlanticpho.destiny2mod.ability;

import java.util.HexFormat;

/** Selected C2FAB1/29C1 source baseline. Native gravity is a scale; the
 * acceleration, absent native actor feature and MC tick integrator are adapters. */
public final class NativeHammerOfSolSourceMotion {
    record Source(double speed,double gravityScale,double speedMultiplier,
                          double lerpInput,double gravityMultiplier,double hostAcceleration,int basicReleaseTicks) {}
    private static Source source(){return GuardianSkillDefinitions.additionalComponents().hammerMotion().get(NativeSolarSuperMovement.HAMMER_OF_SOL);}
    public static int basicReleaseTicks(){return source().basicReleaseTicks;}
    public static double initialSpeedBlocksPerTick(){
        var motion=source();
        return NativeSkillMetric.blocks(motion.speed*motion.speedMultiplier*motion.lerpInput)/20.0;
    }
    public static double hostGravityBlocksPerTickSquared(){
        var motion=source();
        return NativeSkillMetric.blocks(motion.hostAcceleration*motion.gravityScale*motion.gravityMultiplier)/400.0;
    }
    public static double hostAccelerationInSourceUnitsPerSecondSquared(){return source().hostAcceleration;}
    private static float multiplier(String request,int offset){
        return Float.intBitsToFloat(Integer.reverseBytes(HexFormat.fromHexDigits(request,offset*2,offset*2+8)));
    }
    static Source loadDefinitions(com.google.gson.JsonObject root,GuardianAdditionalComponents.Inputs inputs){
        try{
            var source=root.getAsJsonObject("source_definition");
            float speed=Float.intBitsToFloat(HexFormat.fromHexDigits(source.get("initial_speed_bits").getAsString()));
            float gravity=Float.intBitsToFloat(HexFormat.fromHexDigits(source.get("gravity_scale_bits").getAsString()));
            String raw=root.getAsJsonObject("creation_request").get("raw_hex").getAsString();
            var action=inputs.json("/data/destiny2mod/native_hammer_of_sol_attack_action.json");
            var timing=action.getAsJsonObject("source_duration_getters");
            var release=action.getAsJsonObject("basic_projectile_release");
            var clock=NativeSolarGrenadePhaseClock.fromResolvedSource(timing.get("default365C98").getAsFloat(),
                timing.get("default365C9C").getAsFloat(),release.get("basic_rate").getAsFloat());
            int releaseTicks=(int)Math.ceilDiv(clock.primary298()*20,(long)NativeSolarGrenadePhaseClock.SOURCE_UNITS_TO_TICKS);
            return new Source(speed,gravity,multiplier(raw,0x28),multiplier(raw,0x2C),multiplier(raw,0x30),
                NativeSkillMetric.HOST_ACCELERATION,releaseTicks);
        }catch(java.io.IOException|RuntimeException error){throw new IllegalStateException("Cannot bind selected Hammer of Sol baseline motion",error);}
    }
    private NativeHammerOfSolSourceMotion(){}
}
