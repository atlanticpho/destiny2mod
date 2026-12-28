package com.atlanticpho.destiny2mod.ability;
public final class ArcMobilityRules {
    public static final int SLAM=40,LAND=10,WINDUP=3,THRUST=8,THRUST_COOLDOWN=400;
    public static final double SLAM_RANGE=8;
    public static boolean validInput(int forward,int strafe){return Math.abs((long)forward)<=1&&Math.abs((long)strafe)<=1;}
    public static double[] direction(double yaw,int forward,int strafe){
        if(!validInput(forward,strafe))throw new IllegalArgumentException("Direction input");
        if(forward==0&&strafe==0)forward=-1;
        double angle=Math.toRadians(yaw),length=Math.hypot(forward,strafe);
        return new double[]{(-Math.sin(angle)*forward+Math.cos(angle)*strafe)/length,(Math.cos(angle)*forward+Math.sin(angle)*strafe)/length};
    }
    public static String thrustDirection(float facing, float dx, float dz) {
        double yaw = Math.toRadians(facing);
        double forward = -Math.sin(yaw) * dx + Math.cos(yaw) * dz;
        double left = Math.cos(yaw) * dx + Math.sin(yaw) * dz;
        return Math.abs(left) > Math.abs(forward) ? left > 0 ? "left" : "right" : forward > 0 ? "forward" : "back";
    }

    public static double thrustSpeed(int tick){
        return switch(tick){
            case 0->.65; case 1->.60; case 2->.52; case 3->.43;
            case 4->.34; case 5->.25; case 6->.16; case 7->.08;
            default->0;
        };
    }
    // Ballistic Slam's selected 3433 requires 0.03 s, one measured MC movement tick.
    public static boolean ballisticPrimed(int sprintTicks){return sprintTicks>0;}
    public static boolean slamReady(boolean grounded,int measuredSprintTicks){return !grounded||ballisticPrimed(measuredSprintTicks);}
    public static int duration(int action){return action==20?SLAM:action==21?LAND:THRUST;}
    /** Bank 733 plays 28 frames at 30 Hz. Landing movement unlocks independently. */
    public static int presentationTicks(int action){return action==21?18:duration(action);}
    private ArcMobilityRules(){}
}
