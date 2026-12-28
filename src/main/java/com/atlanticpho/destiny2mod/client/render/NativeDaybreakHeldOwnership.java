package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;

/** Pure identity/window join for the MC post-paid sword presentation. */
final class NativeDaybreakHeldOwnership {
    static final long INVENTORY=2274196886L;
    record Stage(long parent,long identity,long start,int duration) {
        Stage {
            if(!GuardianActionIdentity.valid(parent)||!GuardianActionIdentity.valid(identity)
                    ||parent==identity||start<0||duration!=4)
                throw new IllegalArgumentException("Invalid Daybreak262 ownership");
        }
        boolean current(long paidCast,int action,long actualIdentity,long motionStart,int motionDuration,double elapsed){
            return paidCast==0&&action==262&&actualIdentity==identity&&motionStart==start&&motionDuration==duration
                &&Double.isFinite(elapsed)&&elapsed>=0&&elapsed<duration;
        }
        boolean replaced(boolean publicationRetired,int action,long actualIdentity){
            return GuardianActionIdentity.publication(actualIdentity)>GuardianActionIdentity.publication(identity)
                ||publicationRetired&&(action!=262||actualIdentity!=identity);
        }
    }
    /** A new paid owner always wins; an old262 cannot attach to it. */
    static long materialParent(long inventory,long paidCast,boolean consumesWeapons,long heldIdentity,Stage stage,
            int action,long identity,long start,int duration,double elapsed){
        if(paidCast>0)return inventory==INVENTORY&&consumesWeapons&&heldIdentity==paidCast?paidCast:0;
        return stage!=null&&heldIdentity==stage.identity()&&stage.current(0,action,identity,start,duration,elapsed)?stage.parent():0;
    }
    private NativeDaybreakHeldOwnership(){}
}
