package com.atlanticpho.destiny2mod.combat;

/** Notification ordering is independent of gameplay/animation time. The
 * connection is FIFO; this additionally rejects replayed notifications and
 * abandoned sessions after the same weapon instance is equipped again. */
public final class ReloadNotificationOrder {
    public static final String KEY="d2_reload_notice_revision";
    private long newest;
    /** A respawned actor can share its UUID while starting a new sequence. */
    public static final class Owners {
        private final java.util.Map<net.minecraft.world.entity.LivingEntity,ReloadNotificationOrder> values=new java.util.WeakHashMap<>();
        public boolean accept(net.minecraft.world.entity.LivingEntity owner,long revision) {
            return values.computeIfAbsent(owner,ignored->new ReloadNotificationOrder()).accept(revision);
        }
        public void clear(){values.clear();}
    }
    public boolean accept(long revision) {
        // Unsequenced constructors are for explicit external adapters/tests;
        // once an owned sequenced notice exists they cannot replace it.
        if(revision==0)return newest==0;
        if(revision<0||revision<=newest)return false;
        newest=revision;return true;
    }
    public static long next(net.minecraft.world.entity.LivingEntity owner) {
        var data=owner.getPersistentData();long prior=data.getLong(KEY);
        if(prior==Long.MAX_VALUE)throw new IllegalStateException("Reload notice sequence exhausted");
        long result=Math.max(1,prior+1);data.putLong(KEY,result);return result;
    }
}
