package com.atlanticpho.destiny2mod.ability;

/** Minecraft tuning; bounded steering, lifetime and travel budget. */
public final class ThundercrashRules {
    // DEB0/DEB1 Work28 opens flight after 0.7659999728 source seconds.
    // Round that source boundary up to an authoritative MC tick, not 12 ticks.
    public static final int CAST=16,FLIGHT=60,IMPACT=17,DURATION=CAST+FLIGHT+IMPACT+4;
    public static final int GROUND_START_BODY=113,AIR_START_BODY=117,
            GROUND_CONTACT_BODY=120,OTHER_CONTACT_BODY=118;
    public static int startBody(boolean grounded){return grounded?GROUND_START_BODY:AIR_START_BODY;}
    public static int contactBody(boolean supportingSurface){return supportingSurface?GROUND_CONTACT_BODY:OTHER_CONTACT_BODY;}
    public static boolean body(int action,int body){return action==17&&(body==GROUND_START_BODY||body==AIR_START_BODY)
            ||action==19&&(body==GROUND_CONTACT_BODY||body==OTHER_CONTACT_BODY);}
    public static final double RANGE=64,RADIUS=6;
    public static final float DAMAGE=60;
    public static int duration(int action){return action==17?CAST:action==18?FLIGHT:IMPACT;}
    public static double speed(int tick){return .65+.5*Math.clamp(tick/12.,0,1);}
    public static double budget(double travelled,double speed){return Math.max(0,Math.min(speed,RANGE-travelled));}
    public static double[] steer(double x,double y,double z,double ax,double ay,double az,int tick){
        // Inertia prevents instant reversals; late flight naturally bends downwards.
        double drop=Math.clamp((tick-30)/30.,0,1)*.9;
        double nx=x*.86+ax*.14,ny=y*.86+(ay-drop)*.14,nz=z*.86+az*.14;
        double len=Math.sqrt(nx*nx+ny*ny+nz*nz);
        if(len<1e-8)return new double[]{0,-1,0};
        return new double[]{nx/len,ny/len,nz/len};
    }
    private ThundercrashRules(){}
}
