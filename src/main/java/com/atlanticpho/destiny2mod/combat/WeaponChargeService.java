package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ClientMessageWeaponCharge;
import com.atlanticpho.destiny2mod.network.message.ServerMessageWeaponCharge;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Server-owned charge lifetime; optional profiles leave existing guns unchanged. */
@EventBusSubscriber(modid="destiny2mod")
public final class WeaponChargeService {
    public static final class Session {
        final ClientMessageWeaponCharge request;
        final ItemStack snapshot;
        final WeaponChargeClock clock = new WeaponChargeClock();
        final long beganTick, duration;
        boolean notified, released, perfectDraw;
        double releasedFraction;
        Session(ServerPlayer p, ClientMessageWeaponCharge request, WeaponChargeProfile profile) {
            this.request=request; snapshot=p.getMainHandItem().copy();
            duration=profile.duration(snapshot); beganTick=p.level().getGameTime();
            clock.begin(request.request(),duration);
        }
    }
    public static boolean eligible(ServerPlayer p) {
        var stack=p.getMainHandItem(); var gun=IGun.getIGunOrNull(stack);
        var op=IGunOperator.fromLivingEntity(p); var d=op.getDataHolder();
        return p.isAlive() && !p.isSpectator() && gun!=null && gun.getFireMode(stack)!=FireMode.BURST
            && !WeaponVolleyService.active(p)
            && d.currentGunItem!=null && d.currentGunItem.get()==stack
            && (HeatWeapons.isHeat(stack)?HeatWeapons.canShoot(p,stack):gun.getCurrentAmmoCount(stack)>0)
            && !d.reloadStateType.isReloading() && !d.isBolting && d.sprintTimeS<=0
            && op.getChargeStartCoolDown()==0
            && !p.isUsingItem() && !(p.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.SparrowEntity)
            && p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARC_BUSY.get())<=0;
    }
    public static void request(ServerPlayer p, ClientMessageWeaponCharge request) {
        var d=IGunOperator.fromLivingEntity(p).getDataHolder();
        if (!request.start()) {
            var s=d.chargeSession;var profile=WeaponChargeProfile.active(p.getMainHandItem(),p);
            if(s!=null && s.request.request().equals(request.request())) {
                if(profile!=null && profile.fireOnRelease && valid(p,s)) {
                    // Freeze the server clock at the first release, not a later shoot retry.
                    if(!s.released){s.releasedFraction=s.clock.fraction(s.request.request());s.perfectDraw=s.clock.perfectRelease(s.request.request());s.released=true;s.clock.clear();announce(p,s,0);}
                } else consume(p);
            }
            return;
        }
        if(d.chargeSession!=null && d.chargeSession.request.request().equals(request.request())) return;
        var profile=WeaponChargeProfile.active(p.getMainHandItem(),p);
        if(request.request().isEmpty() || request.slot()!=p.getInventory().selected || profile==null || !eligible(p)) {
            NetworkHandler.sendToClientPlayer(new ServerMessageWeaponCharge(request.request(),false),p); return;
        }
        consume(p);
        d.chargeSession=new Session(p,request,profile);
        announce(p,d.chargeSession,(int)d.chargeSession.duration);
    }
    private static boolean valid(ServerPlayer p, Session s) {
        var stack=p.getMainHandItem(); var profile=WeaponChargeProfile.active(stack,p);
        return eligible(p) && profile!=null && profile.duration(stack)==s.duration
            && p.getInventory().selected==s.request.slot()
            && WeaponChargeProfile.sameWeapon(stack,s.snapshot)
            && p.level().getGameTime()-s.beganTick<=(profile.fireOnRelease?1200:Math.ceil(s.duration/50.0)+100);
    }
    public static boolean ready(ServerPlayer p) {
        var s=IGunOperator.fromLivingEntity(p).getDataHolder().chargeSession;
        return s!=null && valid(p,s) && (WeaponChargeProfile.of(p.getMainHandItem()).fireOnRelease
            ?s.released:s.clock.ready(s.request.request()));
    }
    public static double consumeForShot(ServerPlayer p) {
        if(!ready(p))throw new IllegalStateException("Charge shot was not authorized");
        var s=IGunOperator.fromLivingEntity(p).getDataHolder().chargeSession;
        double fraction=s.released?s.releasedFraction:s.clock.fraction(s.request.request());
        var gun=p.getMainHandItem();
        if(SourceBowProfile.of(gun)!=null){
            var state=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(gun);
            state.putBoolean("perfect_draw",s.released&&s.perfectDraw&&fraction>=1);
            gun.set(com.atlanticpho.destiny2mod.component.ModDataComponents.PERK_ACTIVE.get(),state);
        }
        consume(p);return fraction;
    }
    private static void announce(ServerPlayer p,Session s,int duration) {
        NetworkHandler.sendToTrackingEntity(new com.atlanticpho.destiny2mod.network.message.ServerMessageChargeSound(
            p.getId(),s.snapshot,s.request.request(),duration),p);
    }
    public static void consume(ServerPlayer p) {
        var d=IGunOperator.fromLivingEntity(p).getDataHolder();var s=d.chargeSession;d.chargeSession=null;
        if(s!=null&&!s.released)announce(p,s,0);
    }
    public static void cancel(net.minecraft.world.entity.LivingEntity entity) {
        WeaponVolleyService.cancel(entity);
        var data=IGunOperator.fromLivingEntity(entity).getDataHolder(); var session=data.chargeSession;
        data.chargeSession=null;
        if(session!=null && entity instanceof ServerPlayer p) {
            if(!session.released)announce(p,session,0);
            NetworkHandler.sendToClientPlayer(new ServerMessageWeaponCharge(session.request.request(),false),p);
        }
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer p)) return;
        var d=IGunOperator.fromLivingEntity(p).getDataHolder(); var s=d.chargeSession;
        if(s==null) return;
        if(!valid(p,s)) {
            consume(p);
            NetworkHandler.sendToClientPlayer(new ServerMessageWeaponCharge(s.request.request(),false),p);
        } else if(!s.released&&!s.notified && s.clock.ready(s.request.request())) {
            s.notified=true;
            NetworkHandler.sendToClientPlayer(new ServerMessageWeaponCharge(s.request.request(),true),p);
        }
    }
}
