package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/** Original per-barrel accuracy, driven by admitted MC discharges and game time.
 * The old envelope is retained only for content without an owned source profile.
 */
public final class ReticleBloomInput {
    private ReticleBloomInput() {}
    private static Object level;
    private static Object owner;
    private static ItemStack heldStack=ItemStack.EMPTY;
    private static GunData sourceData;
    private static int heldSlot=-1;
    private static net.minecraft.resources.ResourceLocation heldGun;
    private static String heldInstance="";
    private static boolean suppressAuthoredShotEnvelope;
    private static com.atlanticpho.destiny2mod.resource.pojo.data.gun.SourceAccuracy accuracy;
    private static float fraction, lastAngle, lastPeriod, lastRecovery, lastBaseline, lastAirborneAdditive;
    private static boolean lastAirborne;
    private static double updated;
    private static int lastBranch;
    private static long acceptedShots, nativeFrames, airborneDischarges, groundedDischarges;
    private static final Envelope envelope = new Envelope();
    public static final class Envelope {
        private float peak, recovery = 1;
        private double at;
        public void clear() { peak = 0; }
        public float sample(double tick) { return peak * (float)Math.clamp(1-(tick-at)/recovery,0,1); }
        public void fire(double tick, float recoveryTicks) {
            // Explicit MC readability policy: 3 reference pixels per shot, at most 12 at 720p.
            peak = Math.min(12f/720f, sample(tick)+3f/720f);
            at=tick; recovery=Math.max(1,recoveryTicks);
        }
    }
    private static void select(ItemStack stack) {
        var mc=Minecraft.getInstance();var gun=IGun.getIGunOrNull(stack);
        var gunId=gun==null?null:gun.getGunId(stack);
        GunData currentData=gun==null?null:TimelessAPI.getCommonGunIndex(gunId)
            .map(index->index.getGunData()).orElse(null);
        String instance=stack.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.WEAPON_INSTANCE_ID.get(), "");
        int slot=gun==null||mc.player==null?-1:mc.player.getInventory().selected;
        if(level!=mc.level || owner!=mc.player || sourceData!=currentData || heldSlot!=slot
                || slot>=0&&(!java.util.Objects.equals(heldGun,gunId)||!heldInstance.equals(instance))
                || instance.isEmpty()&&heldStack!=stack) {
            level=mc.level;owner=mc.player;heldStack=stack;sourceData=currentData;
            heldSlot=slot;heldGun=gunId;heldInstance=instance;envelope.clear();
            suppressAuthoredShotEnvelope=currentData!=null
                &&Boolean.TRUE.equals(currentData.getSourceAccuracyShotFractionIndependent());
            accuracy=currentData==null?null:currentData.getSourceAccuracy();
            fraction=accuracy==null?0:Math.clamp(0f,accuracy.fraction_bounds[0],accuracy.fraction_bounds[1]);
            updated=clock(mc.getTimer().getGameTimeDeltaPartialTick(false));
            lastAngle=lastPeriod=lastRecovery=lastBaseline=lastAirborneAdditive=0;lastAirborne=false;
            lastBranch=0;acceptedShots=nativeFrames=airborneDischarges=groundedDischarges=0;
        }
    }
    private static double clock(float partialTick) {
        var mc=Minecraft.getInstance();
        return mc.level==null?0:((double)mc.level.getGameTime()+partialTick)/20d;
    }
    private static void advance(ItemStack stack,double now) {
        if(accuracy==null)return;
        float seconds=(float)Math.max(0,now-updated);updated=Math.max(updated,now);
        if(seconds>0)fraction=accuracy.recover(fraction,seconds,stack,accuracy.inputs());
    }
    /** Compatibility entry still obtains this gun's actual current fire interval. */
    public static void fired(ItemStack stack) {
        var mc=Minecraft.getInstance();var gun=IGun.getIGunOrNull(stack);
        if(mc.player==null||gun==null)return;
        var data=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).map(index->index.getGunData()).orElse(null);
        if(data!=null)fired(stack,data.getShootInterval(mc.player,gun.getFireMode(stack)));
    }
    public static void fired(ItemStack stack,long acceptedIntervalMillis) {
        select(stack);var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null)return;
        float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        if(accuracy!=null) {
            if(acceptedIntervalMillis<=0)throw new IllegalArgumentException("Accepted accuracy discharge interval");
            advance(stack,clock(partial));
            float ads=com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player)
                .getClientAimingProgress(partial);
            boolean onGround=mc.player.onGround();
            lastBranch=accuracy.branch(ads,onGround,mc.player.getPose()==net.minecraft.world.entity.Pose.CROUCHING);
            lastPeriod=acceptedIntervalMillis/1000f;
            var inputs=accuracy.inputs();
            lastRecovery=accuracy.recoveryRate(stack,inputs);
            fraction=accuracy.shot(fraction,lastBranch,lastPeriod,stack,inputs,
                    com.atlanticpho.destiny2mod.perk.SharedPerkEffects.coneGrowth(mc.player,stack));
            acceptedShots++;
            if(onGround)groundedDischarges++;else airborneDischarges++;
        } else if(!suppressAuthoredShotEnvelope&&sourceData!=null)
            envelope.fire(mc.level.getGameTime(),sourceData.getNativeFireRecoveryTicks());
    }
    /** The original unzoomed endpoints replace the static move/stand table for
     * HIP CUI. ADS keeps its existing optical input and follow transform.
     * MC onGround adapts the native 2E08 selector10 physical-support predicate.
     */
    public static float errorAngleRadians(ItemStack stack,float partialTick,float legacyAngle,boolean hip) {
        select(stack);
        if(accuracy==null)return legacyAngle;
        advance(stack,clock(partialTick));
        if(!hip)return legacyAngle;
        var mc=Minecraft.getInstance();
        lastAirborne=mc.player!=null&&!mc.player.onGround();
        var inputs=accuracy.inputs();
        lastBaseline=accuracy.hipAngle(fraction,stack,inputs);
        lastAirborneAdditive=accuracy.airborneAdditive(lastAirborne,stack,inputs);
        float angle=lastAirborneAdditive==0?lastBaseline:accuracy.hipAngle(fraction,stack,inputs,lastAirborneAdditive);
        // Same existing MC-only accuracy/masterwork modifiers; owned investment
        // curves above already include source sockets and live stat effects.
        if(mc.player!=null)angle*=com.atlanticpho.destiny2mod.combat.WeaponAccuracy.hipScale(mc.player,stack);
        lastAngle=angle;nativeFrames++;
        return angle;
    }
    public static float sample(ItemStack stack,float partialTick) {
        select(stack);var mc=Minecraft.getInstance();
        return mc.level==null || accuracy!=null || suppressAuthoredShotEnvelope ? 0 : envelope.sample((double)mc.level.getGameTime()+partialTick);
    }
    public record Snapshot(long inventory,boolean owned,float fraction,int branch,float acceptedPeriodSeconds,
                           float recoveryRate,float errorAngleRadians,long acceptedShots,long nativeFrames,
                           boolean airborne,float baselineErrorAngleRadians,float airborneAdditiveRadians,
                           long airborneDischarges,long groundedDischarges) {
        public boolean airborneInputBound() { return owned; }
        public String airborneAdapter() { return owned ? "mc_local_player_on_ground" : "unbound"; }
        /** Actual source addend before the existing MC accuracy/masterwork multiplier. */
        public float airborneErrorRadians() { return airborneAdditiveRadians; }
        /** Same fraction's source ground angle before that same MC multiplier. */
        public float groundErrorAngleRadians() { return baselineErrorAngleRadians; }
    }
    /** Observer allocation only when explicitly requested, never per HUD frame. */
    public static Snapshot snapshot() {
        return new Snapshot(sourceData==null?0:sourceData.getSourceInventoryHash(),accuracy!=null,fraction,
            lastBranch,lastPeriod,lastRecovery,lastAngle,acceptedShots,nativeFrames,
            lastAirborne,lastBaseline,lastAirborneAdditive,airborneDischarges,groundedDischarges);
    }
    public static void clear() {
        heldSlot=-1;heldGun=null;heldInstance="";level=null;owner=null;heldStack=ItemStack.EMPTY;sourceData=null;accuracy=null;suppressAuthoredShotEnvelope=false;fraction=0;
        lastAngle=lastPeriod=lastRecovery=lastBaseline=lastAirborneAdditive=0;lastAirborne=false;lastBranch=0;
        acceptedShots=nativeFrames=airborneDischarges=groundedDischarges=0;envelope.clear();
    }
}
