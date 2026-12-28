package com.atlanticpho.destiny2mod.ability;

import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Shared server/client timing and playback policy for hunter action clips. */
public final class HunterActionRules {
    public static final int GAMBLER_TICKS=24,MARKSMAN_TICKS=20,JUMP_TICKS=14,
        BLINK_TICKS=14,BLINK_RELEASE=6,BLINK_COOLDOWN=32,BLINK_FP_TICKS=26,
        SKIP_TICKS=20,SKIP_RELEASE=8,SKIP_COUNT=5,SKIP_LIFETIME=60,
        STAFF_CAST=30,STAFF_IDLE=40,STAFF_SWEEP_HIT=8,
        STAFF_HEAVY_HIT=6,STAFF_AIR_HIT=16,HOLD_TIMEOUT=15;
    public static boolean nativeMarksman(int action){return action==NATIVE_MARKSMAN_DODGE||action==NATIVE_MARKSMAN_BACK||action==NATIVE_MARKSMAN_LEFT||action==NATIVE_MARKSMAN_RIGHT;}
    public static boolean nativeGambler(int action){return action==NATIVE_GAMBLER_DODGE||action==NATIVE_GAMBLER_BACK||action==NATIVE_GAMBLER_LEFT||action==NATIVE_GAMBLER_RIGHT;}
    public static boolean nativeDodge(int action){return nativeMarksman(action)||nativeGambler(action);}
    public static boolean dodge(int action){return action==GAMBLER_DODGE||action==MARKSMAN_DODGE||nativeDodge(action);}
    /** Source selector: lateral only if its magnitude is strictly larger; ties use forward/back.
     * MC input axes are an adapter. This chooses an existing clip, never a new diagonal clip.
     */
    public record DodgeAxis(int forward,int left){}
    public static DodgeAxis dodgeAxis(int forward,int left){
        if(forward==0&&left==0)return new DodgeAxis(-1,0);
        return Math.abs((long)left)>Math.abs((long)forward)?new DodgeAxis(0,Integer.signum(left)):new DodgeAxis(Integer.signum(forward),0);
    }
    /** Historical authored export/fixture helper; action23/41 are rejected by production playback. */
    public static String dodgeClip(boolean gambler,double forward,double left){
        String direction=Math.abs(left)>Math.abs(forward)?left>0?"left":"right":forward>0?"forward":"back";
        return (gambler?"gambler_dodge_":"marksman_dodge_")+direction;
    }
    public static int dodgeDuration(boolean gambler){return gambler?GAMBLER_TICKS:MARKSMAN_TICKS;}
    public static String worldDodgeClip(boolean gambler,float facing,double dx,double dz){
        double yaw=Math.toRadians(facing);
        return dodgeClip(gambler,-Math.sin(yaw)*dx+Math.cos(yaw)*dz,Math.cos(yaw)*dx+Math.sin(yaw)*dz);
    }
    public static int dodgeRewardTick(boolean gambler){return gambler?12:10;}
    /** Historical authored motion helper; current dodges read independent source curves. */
    public static double dodgeSpeed(int elapsed,int duration){
        // Roughly four blocks, with complete take-off and recovery rather than a 14-tick impulse.
        return elapsed<=0||elapsed>=duration?0:6.5/duration*Math.sin(Math.PI*elapsed/duration);
    }
    public static int maxAirJumps(int style){return style==2?2:1;}
    public static boolean blinkHidden(float elapsed){return elapsed>=6&&elapsed<11;}
    public static float blinkLens(float t){return t<6||t>=17?0:(float)Math.sin(Math.PI*(t-6)/11);}
    public static boolean freshHold(long now,long last){return now>=last&&now-last<=HOLD_TIMEOUT;}
    public static boolean castArms(String clip){return clip.startsWith("gambler_dodge_")||clip.startsWith("marksman_dodge_")
        ||clip.startsWith("hunter_")||clip.equals("skip_throw");}
    /** Authored full turns must be unloaded, never Euler-blended back through zero. */
    public static boolean immediateStop(int action){return NativeArcStaffAttackSource.action(action)||dodge(action)||action==HUNTER_JUMP
        ||action>=HUNTER_BLINK&&action<=ARC_STAFF_SWEEP_REVERSE||action>=27&&action<=30;}
    public static int strikeTick(int action){if(action==190||action==192)return STAFF_SWEEP_HIT;if(action==191)return STAFF_HEAVY_HIT;return switch(action){
        case 29,ARC_STAFF_SWEEP_REVERSE->STAFF_SWEEP_HIT;
        case 30->STAFF_HEAVY_HIT;
        case ARC_STAFF_AIR_SLAM->STAFF_AIR_HIT;
        default->-1;};}
    private HunterActionRules(){}
}
