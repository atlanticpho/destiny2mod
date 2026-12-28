package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;

/** Selected Icarus identity, with explicitly authored MC core movement policy.
 * No native displacement, cooldown, clip or Heat Rises timing is asserted. */
public final class NativeIcarusDashProfile {
    public static final long INVENTORY=83039195L;
    public static final String RUNTIME_SCOPE="icarus_core_air_dash_MC_adapter";
    public record Profile(int durationTicks,int cooldownTicks,double horizontalBlocksPerSecond) {
        public double blocksPerTick(){return horizontalBlocksPerSecond/20.0;}
    }
    public record Axis(double x,double z) {}
    static Profile loadDefinitions(com.google.gson.JsonObject root){
        var a=root.getAsJsonObject("MC_adapter");
        return new Profile(a.get("duration_ticks").getAsInt(),a.get("cooldown_ticks").getAsInt(),a.get("horizontal_blocks_per_second").getAsDouble());
    }
    public static Profile profile(){return GuardianSkillDefinitions.additionalComponents().icarus().get(INVENTORY);}
    public static boolean equipped(GuardianLoadout loadout){return loadout!=null&&loadout.guardianClass()==GuardianClass.WARLOCK
        &&loadout.element()==GuardianElement.SOLAR&&loadout.aspects().contains(INVENTORY);}
    /** Only actual directional key states are accepted; no client speed/yaw/position. */
    public static boolean directionValid(int forward,int left){return forward>=-1&&forward<=1&&left>=-1&&left<=1;}
    public static Axis axis(int forward,int left,float actualServerYaw){
        if(!directionValid(forward,left)||!Float.isFinite(actualServerYaw))throw new IllegalArgumentException("Actual Icarus direction required");
        if(forward==0&&left==0)forward=1;
        double length=Math.hypot(forward,left),yaw=Math.toRadians(actualServerYaw);
        return new Axis((-Math.sin(yaw)*forward+Math.cos(yaw)*left)/length,
            (Math.cos(yaw)*forward+Math.sin(yaw)*left)/length);
    }
    private NativeIcarusDashProfile(){}
}
