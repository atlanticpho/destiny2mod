package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Server-thread only. No extra shoot packets or magazine consumption per bolt. */
@EventBusSubscriber(modid="destiny2mod")
public final class WeaponVolleyService {
    public static final class Session {
        final ItemStack original;
        final String weaponId;
        final int slot;
        final net.minecraft.world.level.Level level;
        final Runnable projectile, finished;
        final WeaponVolleyClock clock;
        final net.minecraft.world.phys.Vec3 muzzleViewOffset;
        final boolean thirdPerson;
        Session(ServerPlayer player,ItemStack original,WeaponVolleyProfile profile,Runnable projectile,Runnable finished) {
            this.original=original; weaponId=ShotContext.ensureWeaponId(original);
            slot=player.getInventory().selected; level=player.level();
            this.projectile=projectile; this.finished=finished;
            var data=IGunOperator.fromLivingEntity(player).getDataHolder();
            thirdPerson=data.shotMuzzleThirdPerson;
            muzzleViewOffset=ProjectileMuzzle.valid(data.shotMuzzleViewOffset,thirdPerson)?data.shotMuzzleViewOffset:null;
            clock=new WeaponVolleyClock(profile.projectileCount,profile.intervalMillis);
        }
    }
    public static boolean active(LivingEntity player) {
        return IGunOperator.fromLivingEntity(player).getDataHolder().volleySession!=null;
    }
    public static void cancel(LivingEntity player) {
        IGunOperator.fromLivingEntity(player).getDataHolder().volleySession=null;
    }
    public static void begin(ServerPlayer player,ItemStack stack,WeaponVolleyProfile profile,Runnable projectile,Runnable finished) {
        var data=IGunOperator.fromLivingEntity(player).getDataHolder();
        if(data.volleySession!=null)throw new IllegalStateException("Overlapping timed volley");
        data.volleySession=new Session(player,stack,profile,projectile,finished);
        tickPlayer(player);
    }
    private static boolean valid(ServerPlayer p,Session s) {
        var d=IGunOperator.fromLivingEntity(p).getDataHolder();
        return p.isAlive() && !p.isSpectator() && p.level()==s.level
            && p.getMainHandItem()==s.original && p.getInventory().selected==s.slot
            && ShotContext.weaponId(s.original).equals(s.weaponId)
            && d.currentGunItem!=null && d.currentGunItem.get()==s.original
            && !d.reloadStateType.isReloading() && !d.isBolting && d.sprintTimeS<=0
            && !p.isUsingItem() && !(p.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.SparrowEntity)
            && p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARC_BUSY.get())<=0;
    }
    public static void tickPlayer(ServerPlayer p) {
        var d=IGunOperator.fromLivingEntity(p).getDataHolder();var s=d.volleySession;
        if(s==null)return;
        if(!valid(p,s)){d.volleySession=null;return;}
        int due=s.clock.drain();
        for(int i=0;i<due;i++) {
            // A projectile hit can invoke external events that invalidate its owner.
            if(d.volleySession!=s)return;
            if(!valid(p,s)){d.volleySession=null;return;}
            // Keep the accepted view-space muzzle sample for the whole volley,
            // transformed by the current player pose on each bolt. A later tick
            // must not switch from the accepted muzzle to a different fallback.
            var previousOffset=d.shotMuzzleViewOffset;boolean previousView=d.shotMuzzleThirdPerson;
            d.shotMuzzleViewOffset=s.muzzleViewOffset;d.shotMuzzleThirdPerson=s.thirdPerson;
            try {s.projectile.run();}
            finally {d.shotMuzzleViewOffset=previousOffset;d.shotMuzzleThirdPerson=previousView;}
        }
        if(d.volleySession==s && s.clock.complete()) {
            d.volleySession=null;
            if(valid(p,s))s.finished.run();
        }
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
        if(event.getEntity() instanceof ServerPlayer p)tickPlayer(p);
    }
}
