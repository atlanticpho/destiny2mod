package com.atlanticpho.destiny2mod.client.input;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.WeaponChargeProfile;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ClientMessageWeaponCharge;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/** Input polling never authorizes completion; only the matching server reply does. */
public final class WeaponChargeInput {
    private static ClientMessageWeaponCharge pending;
    private static boolean ready, fired, released, tapQueued;
    private static ItemStack snapshot=ItemStack.EMPTY;
    private static long beganNanos, durationMillis;
    private static float releasedFraction, releasedElapsedSeconds;
    private static net.minecraft.client.multiplayer.ClientLevel chargeWorld;
    /** Presentation of the existing validated local request; never authorizes a shot. */
    public record RenderSnapshot(String token, float fraction, boolean released,
                                 float elapsedSeconds, float durationSeconds) {
        public RenderSnapshot(String token,float fraction,boolean released) {
            this(token,fraction,released,fraction,1);
        }
    }
    public static RenderSnapshot renderSnapshot(ItemStack stack) {
        var mc=Minecraft.getInstance();var player=mc.player;var gun=IGun.getIGunOrNull(stack);
        if(pending==null||player==null||!player.isAlive()||chargeWorld!=mc.level||gun==null
            ||pending.slot()!=player.getInventory().selected||!pending.gunId().equals(gun.getGunId(stack))
            ||!pending.instance().equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack))
            ||!WeaponChargeProfile.sameWeapon(snapshot,stack)||durationMillis<=0)return null;
        float elapsed=released?releasedElapsedSeconds:Math.max(0,(System.nanoTime()-beganNanos)*1.0e-9f);
        float duration=durationMillis*.001f;
        float fraction=released?releasedFraction:Math.clamp(elapsed/duration,0,1);
        return new RenderSnapshot(pending.request(),fraction,released,elapsed,duration);
    }
    private WeaponChargeInput() {}
    /** Revalidate a delayed local charge dispatch before any shot side effect.
     * Cancellation, GUI entry, ownership changes or a later request revoke it. */
    public static boolean permitQueuedDispatch(ItemStack stack,String request) {
        if(request==null||Minecraft.getInstance().screen!=null)return false;
        var current=renderSnapshot(stack);
        return current!=null&&request.equals(current.token());
    }
    public static void cancel() {
        if(pending==null){
            tapQueued=false;fired=false;return;
        }
        com.atlanticpho.destiny2mod.client.render.NativeObjectChannels.cancelCharge(snapshot,renderSnapshot(snapshot));
        if(!released)com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.stop(Minecraft.getInstance().player,pending.request());
        if(Minecraft.getInstance().getConnection()!=null)
            NetworkHandler.sendToServer(new ClientMessageWeaponCharge(pending.request(),false,
                pending.gunId(),pending.slot(),pending.instance()));
        pending=null; ready=false; fired=false; released=false; tapQueued=false; snapshot=ItemStack.EMPTY;
        beganNanos=0;durationMillis=0;releasedFraction=0;releasedElapsedSeconds=0;chargeWorld=null;
    }
    /** Preserve a press+release that happened between client ticks. Local shoot checks
     * still run before either charge packet is sent; an interrupted tap is not queued. */
    public static void click(boolean clicked,WeaponChargeProfile p){
        tapQueued=clicked&&!Minecraft.getInstance().options.keyAttack.isDown()&&p!=null&&p.fireOnRelease;
    }
    private static void release() {
        releasedElapsedSeconds=Math.max(0,(System.nanoTime()-beganNanos)*1.0e-9f);
        releasedFraction=Math.clamp(releasedElapsedSeconds/(Math.max(1,durationMillis)*.001f),0,1);
        released=true;
        NetworkHandler.sendToServer(new ClientMessageWeaponCharge(pending.request(),false,
            pending.gunId(),pending.slot(),pending.instance()));
        com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.stop(Minecraft.getInstance().player,pending.request());
    }
    public static void reply(String token, boolean accepted) {
        if(pending==null || !pending.request().equals(token)) return;
        if(accepted) ready=true;
        else {
            com.atlanticpho.destiny2mod.client.render.NativeObjectChannels.cancelCharge(snapshot,renderSnapshot(snapshot));
            com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.stop(Minecraft.getInstance().player,token);
            pending=null;ready=false;released=false;tapQueued=false;snapshot=ItemStack.EMPTY;chargeWorld=null;
            beganNanos=durationMillis=0;releasedFraction=releasedElapsedSeconds=0;
        }
    }
    public static boolean pollHeld(ItemStack stack,WeaponChargeProfile profile){
        var mc=Minecraft.getInstance();var p=mc.player;
        if(p==null || !p.isAlive() || profile==null) { cancel(); return false; }
        var op=IGunOperator.fromLivingEntity(p);
        var gun=IGun.getIGunOrNull(stack);
        boolean requiredFeed=gun==null || gun.getCurrentAmmoCount(stack)<=0
            && (op.getSynReloadState().getStateType().isReloading()
                || com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(p).getDataHolder().clientReloading);
        if(requiredFeed || op.getSynIsBolting()
            || op.getSynDrawCoolDown()>0 || op.getSynMeleeCoolDown()>0 || p.isUsingItem()
            || p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARC_BUSY.get())>0) {
            cancel(); return false;
        }
        if(pending!=null && (chargeWorld!=mc.level || pending.slot()!=p.getInventory().selected || !WeaponChargeProfile.sameWeapon(snapshot,stack)
            ||profile.duration(snapshot)!=profile.duration(stack))) cancel();
        if(!mc.options.keyAttack.isDown()) {
            if(profile.fireOnRelease&&tapQueued&&pending==null)return true;
            if(profile.fireOnRelease && pending!=null && !fired) {
                if(!released)release();
                return true;
            }
            cancel();return false;
        }
        return profile.repeat || !fired;
    }
    /** Called only after normal local ammo, draw, cooldown, sprint and reload checks. */
    public static boolean permit(ItemStack stack) {
        var profile=WeaponChargeProfile.active(stack,Minecraft.getInstance().player);
        if(profile==null) return true;
        if(!pollHeld(stack,profile)) return false;
        if(pending==null) {
            var p=Minecraft.getInstance().player; var gun=IGun.getIGunOrNull(stack);
            snapshot=stack.copy();
            pending=new ClientMessageWeaponCharge(java.util.UUID.randomUUID().toString(),true,gun.getGunId(stack),
                p.getInventory().selected,com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack));
            beganNanos=System.nanoTime();durationMillis=profile.duration(stack);releasedFraction=0;releasedElapsedSeconds=0;
            chargeWorld=Minecraft.getInstance().level;
            NetworkHandler.sendToServer(pending);
            com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.start(p,stack,pending.request(),(int)durationMillis);
        }
        if(profile.fireOnRelease&&tapQueued&&!released)release();
        // Full charge is an available branch, not an automatic discharge.
        return profile.fireOnRelease?released:ready;
    }
    public static void discharged(ItemStack stack) {
        discharged(stack,pending==null?null:pending.request());
    }
    /** An old asynchronous shot must not consume a newer weapon/request. */
    public static void discharged(ItemStack stack,String request) {
        if(request==null||pending==null||!request.equals(pending.request()))return;
        if(WeaponChargeProfile.of(stack)==null) return;
        com.atlanticpho.destiny2mod.client.render.NativeObjectChannels.dischargedCharge(stack);
        com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.stop(Minecraft.getInstance().player,null);
        pending=null; ready=false; fired=true; released=false; tapQueued=false; snapshot=ItemStack.EMPTY;
        beganNanos=0;durationMillis=0;releasedFraction=0;releasedElapsedSeconds=0;chargeWorld=null;
    }
}
