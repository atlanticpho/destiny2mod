package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;

/** An accepted air movement covered by an independent cast; never reorders a wire START. */
public final class GuardianGlideOverlayState<T> {
    private Object actor,world;
    private long start,instance;
    private int duration;
    private T value;

    public boolean cover(Object actor,Object world,int baseKind,boolean superActive,long start,int duration,long instance,
                         int topKind,long topInstance,T value){
        clear();
        if(actor==null||world==null||value==null||!movementAction(baseKind)||!throwAction(topKind)||duration<1||duration>240
            ||!GuardianActionIdentity.valid(instance)||!GuardianActionIdentity.valid(topInstance)
            ||GuardianActionIdentity.cast(instance)==GuardianActionIdentity.cast(topInstance))return false;
        this.actor=actor;this.world=world;this.start=start;this.duration=duration;this.instance=instance;this.value=value;return true;
    }
    public boolean activeFor(Object actor,Object world,long now,boolean eligible){
        double elapsed=(double)now-start;
        return value!=null&&this.actor==actor&&this.world==world&&eligible&&elapsed>=-2&&elapsed<duration;
    }
    /** Take once; old-owner callbacks cannot consume a replacement's retained action. */
    public T take(Object actor,Object world,long now,boolean eligible){
        if(value==null||this.actor!=actor)return null;
        var result=activeFor(actor,world,now,eligible)?value:null;clear();return result;
    }
    public void retireStop(long identity){if(value!=null&&GuardianActionIdentity.valid(identity)&&GuardianActionIdentity.cast(instance)==GuardianActionIdentity.cast(identity))clear();}
    public void retireClear(long barrier){if(value!=null&&retiredBy(instance,barrier))clear();}
    public static boolean retiredBy(long instance,long barrier){return GuardianActionIdentity.valid(instance)&&GuardianActionIdentity.valid(barrier)&&GuardianActionIdentity.cast(instance)<=GuardianActionIdentity.cast(barrier);}
    public boolean belongsTo(Object actor){return value!=null&&this.actor==actor;}
    /** Current covered movement, without consuming its original identity/clock. */
    public T current(Object actor,Object world,long now,boolean eligible){return activeFor(actor,world,now,eligible)?value:null;}
    public static boolean movementAction(int action){return action==1||action==5||action==34||action==38||action==39;}
    /** Historical method name retained for callers; all independent casts may
     * cover air presentation, including the native solar super attack181. */
    public static boolean throwAction(int action){return action>=3&&!movementAction(action)&&action!=35&&action!=39&&action!=42;}
    public boolean present(){return value!=null;}
    public void clear(){actor=null;world=null;value=null;instance=0;start=0;duration=0;}
}
