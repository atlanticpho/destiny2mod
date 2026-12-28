package com.atlanticpho.destiny2mod.combat;

/** Server-tick heat and authored vent phases. Entry/exit gates use source clip
 * durations; active duration remains heat / the per-stack native vent rate. */
public record HeatWeaponState(float heat,int mode,int delay,int limiter,int phaseTicks) {
    public static final int READY=0,VENTING=1,OVERHEATED=2,PERFECT_VENT=3,
        ENTER=4,PERFECT_ENTER=5,OVERHEAT_ENTER=6,EXIT=7;
    public static final HeatWeaponState COLD=new HeatWeaponState(0,READY,0,0);
    public HeatWeaponState(float heat,int mode,int delay,int limiter){this(heat,mode,delay,limiter,0);}
    public HeatWeaponState {
        if(!Float.isFinite(heat)||heat<0||heat>1||mode<0||mode>EXIT||delay<0||limiter<0||phaseTicks<0)
            throw new IllegalArgumentException("Invalid heat state");
    }
    public boolean venting(){return mode!=READY;}
    public boolean overheated(){return mode==OVERHEATED||mode==OVERHEAT_ENTER;}
    public boolean entering(){return mode>=ENTER&&mode<=OVERHEAT_ENTER;}
    public boolean blocked(){return overheated()||entering()||mode==EXIT;}
    public boolean perfect(){return mode==PERFECT_VENT||mode==PERFECT_ENTER;}
    public String animationStage(){return entering()?"vent_enter":mode==EXIT?"vent_exit":venting()?"vent_loop":null;}
    public boolean limiterWindow(HeatWeaponProfile p){return p.dynamic()&&!entering()&&mode!=EXIT&&venting()&&heat>0&&heat<=p.limiterThreshold;}
    private HeatWeaponState exit(HeatWeaponProfile p,int buff){
        return new HeatWeaponState(heat,p.ventExitTicks>0?EXIT:READY,p.coolingDelayTicks,buff,p.ventExitTicks);
    }
    public HeatWeaponState reload(HeatWeaponProfile p){
        if(heat==0)return this;
        if(limiterWindow(p))return exit(p,p.limiterTicks);
        if(venting())return this; // Repeated R must not restart a forced vent or grant reload perks.
        boolean perfect=!p.dynamic()&&heat>=p.perfectVentThreshold;
        return new HeatWeaponState(heat,p.ventEnterTicks>0?(perfect?PERFECT_ENTER:ENTER):(perfect?PERFECT_VENT:VENTING),0,limiter,p.ventEnterTicks);
    }
    HeatWeaponState aimHeat(HeatWeaponProfile p){
        if(venting())return this;
        return accumulate(p,.03f/20f,Math.max(0,limiter-1));
    }
    public HeatWeaponState shot(HeatWeaponProfile p){
        if(blocked())return this;
        int buff=limiterWindow(p)?p.limiterTicks:limiter;
        return accumulate(p,p.heatPerShot*(buff>0?p.limiterHeatMultiplier:1),buff);
    }
    private HeatWeaponState accumulate(HeatWeaponProfile p,float gain,int buff){
        float next=Math.min(1,heat+gain);
        return new HeatWeaponState(next,next>=1?(p.ventEnterTicks>0?OVERHEAT_ENTER:OVERHEATED):READY,
            p.coolingDelayTicks,buff,next>=1?p.ventEnterTicks:0);
    }
    public HeatWeaponState tick(HeatWeaponProfile p,boolean held){
        if(equals(COLD))return this;
        int remaining=Math.max(0,limiter-1),cooldown=Math.max(0,delay-1);
        if(!held){
            // Holstering cancels manual animation and its reward. Forced cooling
            // continues on this physical stack; drawing cannot bypass overheat.
            remaining=0;
            if(!overheated())return new HeatWeaponState(Math.max(0,heat-(delay>0?0:p.passivePerTick)),READY,cooldown,0);
        }
        if(entering()){
            int left=Math.max(0,phaseTicks-1);
            int next=left>0?mode:mode==OVERHEAT_ENTER?OVERHEATED:mode==PERFECT_ENTER?PERFECT_VENT:VENTING;
            return new HeatWeaponState(heat,next,0,remaining,left);
        }
        if(mode==EXIT){
            int left=Math.max(0,phaseTicks-1);
            return new HeatWeaponState(heat,left>0?EXIT:READY,cooldown,remaining,left);
        }
        float rate=mode==READY?(delay>0?0:p.passivePerTick):p.ventPerTick*(mode==PERFECT_VENT?p.perfectVentMultiplier:1);
        float next=Math.max(0,heat-rate);
        if(next<1e-6f)next=0;
        boolean complete=mode!=READY&&(next==0||mode==OVERHEATED&&next<p.overheatReleaseThreshold);
        if(complete)return new HeatWeaponState(next,held&&p.ventExitTicks>0?EXIT:READY,cooldown,remaining,held?p.ventExitTicks:0);
        return new HeatWeaponState(next,mode,cooldown,remaining);
    }
}
