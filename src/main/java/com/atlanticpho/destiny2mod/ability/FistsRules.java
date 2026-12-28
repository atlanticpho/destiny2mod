package com.atlanticpho.destiny2mod.ability;
public final class FistsRules {
    public static final long INVENTORY = 119041299L;
    public static final int STARTUP = 10, SHOULDER = 11, SLAM_FLIGHT = 12, IDLE = 13, SLAM_LANDING = 16;
    public static final int AFTERSHOCK_INTERVAL = 20, AFTERSHOCK_COUNT = 3;
    public static final double AFTERSHOCK_RADIUS = 4.5;
    // Source body clocks: AD9A 44/30s, A6A7 32/30s, AD9C 27/30s.
    // The timeout for an airborne slam is a separate MC collision budget.
    public static final int CHARGE=7200,DURATION=360,CAST=30,PUNCH=22,SLAM=40,LAND=18,STARTUP_IMPACT=12,PUNCH_COST=18,SLAM_COST=40,RETRIGGER=4;
    public static final double LEAP_RANGE=5, SPEED_BONUS=.3, JUMP_BONUS=.2;
    public static final float DAMAGE_MULTIPLIER=.4f;
    public record Attack(int action, int body, int cost, int duration, int recovery, int anticipation) {
        public boolean affordable(int energy) {
            return energy >= cost + duration + recovery;
        }
    }
    public static Attack attack(boolean shoulder, boolean grounded) {
        if (shoulder) {
            int body = NativeTitanDashAnimations.seismicAction(grounded);
            return new Attack(SHOULDER, body, PUNCH_COST, NativeTitanDashAnimations.action(body).duration(), 0, 0);
        }
        var source = NativeSequenceAnimations.sourceAction(INVENTORY, grounded ? 0x1AFA5971 : 0x93015609);
        return new Attack(SLAM_FLIGHT, source.id(), SLAM_COST, SLAM, LAND, grounded ? 0 : source.duration());
    }
    public static boolean slamBody(int body) {
        return body == NativeSequenceAnimations.sourceAction(INVENTORY, 0x1AFA5971).id()
            || body == NativeSequenceAnimations.sourceAction(INVENTORY, 0x93015609).id();
    }
    public static boolean canShoulder(int action, int sinceAttack, boolean chargedKey, int meleeCooldown) {
        return action == IDLE && sinceAttack >= RETRIGGER && (!chargedKey || meleeCooldown == 0);
    }
    public static boolean canShoulder(int action, int elapsed, int sinceAttack, boolean chargedKey, int meleeCooldown) {
        return canShoulder(action, sinceAttack, chargedKey, meleeCooldown);
    }
    public static int chargedCooldown(int normal){return (normal+1)/2;}
    /** Clip the next propelled step to the leap's horizontal range, before movement happens. */
    public static double leapStepScale(double x,double z,double dx,double dz){
        double radius=LEAP_RANGE*LEAP_RANGE;
        if((x+dx)*(x+dx)+(z+dz)*(z+dz)<=radius)return 1;
        double a=dx*dx+dz*dz,c=x*x+z*z-radius;if(a<1e-12||c>=0)return 0;
        double b=2*(x*dx+z*dz);return Math.clamp((-b+Math.sqrt(Math.max(0,b*b-4*a*c)))/(2*a),0,1);
    }
    public static boolean canActivate(boolean eligible,int charge,int busy){return eligible&&charge>=CHARGE&&busy==0;}
    public static int spend(int energy,int amount){return Math.max(0,energy-Math.max(0,amount));}
    public static int actionTicks(int action){return action>=17&&action<=19?ThundercrashRules.duration(action):action==10?CAST:action==11?PUNCH:action==12?SLAM:action==16?LAND:40;}
    private FistsRules(){}
}
