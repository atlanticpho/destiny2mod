package com.atlanticpho.destiny2mod.client.gameplay;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.perk.WeaponStats;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import com.atlanticpho.destiny2mod.client.render.armor.ArmorBuffState;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.SourceRecoil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction;
import java.util.ArrayList;

/** Gameplay aim rotation. Gun/camera animation remains purely visual.
 * A source shot is queued after its facing packet and consumed over a smooth
 * cadence-dependent window. Mouse input is never overwritten.
 */
@EventBusSubscriber(value=Dist.CLIENT,modid=Destiny2Mod.MODID)
public final class LocalPlayerRecoil {
    private static final String[] RECOIL_MAX={"recoil_yaw_max","recoil_pitch_max","recoil_radial_yaw_max","recoil_radial_pitch_max"};
    private static final String[] RECOIL_MIN={"recoil_yaw_min","recoil_pitch_min","recoil_radial_yaw_min","recoil_radial_pitch_min"};
    private LocalPlayerRecoil() {}
    public static long appliedShots;
    public static double appliedPitchDegrees, appliedYawDegrees;
    public static long angularShots, angularFailures;
    public static long directSourceShots;
    private static double queuedAimPitch, queuedAimYaw, consumedAimPitch, consumedAimYaw;
    private static float lastShotDuration;
    public static final long[] angularBranchShots=new long[4];
    private static Angular angular;
    private static final class Angular {
        LocalPlayer player; ItemStack identity; int slot;
        GunData data; SourceRecoil.MotionSpec spec;
        NativeRecoilMotion.Controller controller;
        final NativeRecoilMotion.AimQueue aim = new NativeRecoilMotion.AimQueue();
        long lastTime;
        double pitchRemainder, yawRemainder;
    }
    private static final ArrayList<Pulse> pulses=new ArrayList<>();
    private static final class Pulse {
        LocalPlayer player; ItemStack stack; int slot;
        PolynomialSplineFunction pitch,yaw;
        double pitchEnd,yawEnd;
        long start=System.nanoTime(); double lastPitch,lastYaw,elapsed;
    }
    public static long rejected,confirmed;
    public static int awaiting(){return angular==null?0:angular.aim.waiting();}
    public static void receipt(long request,boolean accepted){
        var a=angular;
        if(a==null||!valid(a))return;
        var delta=a.aim.receipt(request,accepted);
        if(delta==null)return;
        if(accepted){confirmed++;return;}
        rejected++;queuedAimPitch-=delta.y();queuedAimYaw-=delta.x();
    }
    public static void fired(LocalPlayer player,ItemStack stack,GunData data) {
        predicted(player,stack,data,0,0);
    }
    static void predicted(LocalPlayer player,ItemStack stack,GunData data,long interval,long request) {
        double scale=WeaponStats.recoil(stack)*ArmorBuffState.recoil(stack);
        if(player.hasEffect(com.atlanticpho.destiny2mod.ability.VoidStatusEffects.PROWL))scale*=.8;
        double horizontal=SharedPerkEffects.horizontalRecoil(stack);
        var profile=data.getSourceRecoil();var stats=data.getNativePerkStats();
        if(profile!=null&&profile.supported()&&stats!=null){
            double p0=stats.valueFor(stack,"recoil_pitch_min",false),p1=stats.valueFor(stack,"recoil_pitch_max",false);
            double y0=stats.valueFor(stack,"recoil_yaw_min",false),y1=stats.valueFor(stack,"recoil_yaw_max",false);
            double initial=stats.valueFor(stack,"recoil",true);
            if(profile.extraScaleCurves!=null)for(String key:profile.extraScaleCurves)
                scale*=stats.valueFor(stack,key,false);
            if(!Double.isFinite(p0+p1+y0+y1+initial+scale+horizontal)||initial<0)return;
            if(profile.hasAngularMotion()&&fireAngular(player,stack,data,(float)(initial*scale),(float)horizontal,interval,request)) {
                appliedShots++;angularShots++;return;
            }
            // WeaponStats already supplies current / initial stability; use
            // initial here exactly once, preserving conditional perk changes.
            double pitch=SourceRecoil.sampleDegrees(p0,p1,player.getRandom().nextDouble())*initial*scale;
            double yaw=SourceRecoil.sampleDegrees(y0,y1,player.getRandom().nextDouble())*initial*scale*horizontal;
            rotate(player,pitch,yaw);appliedShots++;
            return;
        }
        // Existing non-native packs retain their authored recoil curves.
        // Empty source curves remain explicitly unsupported, never copied from
        // another weapon or synthesized from gun-bone motion.
        var recoil=data.getRecoil();if(recoil==null)return;
        var pulse=new Pulse();pulse.player=player;pulse.stack=stack;pulse.slot=player.getInventory().selected;
        pulse.pitch=recoil.genPitchSplineFunction((float)scale);
        pulse.yaw=recoil.genYawSplineFunction((float)(scale*horizontal));
        if(pulse.pitch!=null||pulse.yaw!=null){
            pulse.pitchEnd=end(pulse.pitch);pulse.yawEnd=end(pulse.yaw);
            pulses.add(pulse);appliedShots++;
        }
    }
    public static void clear(){angular=null;pulses.clear();}
    private static double end(PolynomialSplineFunction curve){
        if(curve==null)return 0;
        double[] knots=curve.getKnots();return knots[knots.length-1];
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Pre event){
        var mc=Minecraft.getInstance();long now=System.nanoTime();
        advanceAngular(now);
        if(pulses.isEmpty())return;
        for(var it=pulses.iterator();it.hasNext();){
            var pulse=it.next();
            if(mc.player!=pulse.player||!pulse.player.isAlive()||pulse.slot!=pulse.player.getInventory().selected
                    ||!sameWeapon(pulse.stack,pulse.player.getMainHandItem())){it.remove();continue;}
            if(mc.isPaused()){pulse.start=now-(long)(pulse.elapsed*1_000_000);continue;}
            double time=(now-pulse.start)/1_000_000d;
            double pitch=pulse.pitch==null?0:pulse.pitch.value(Math.min(time,pulse.pitchEnd));
            double yaw=pulse.yaw==null?0:pulse.yaw.value(Math.min(time,pulse.yawEnd));
            // Legacy pitch curves express positive kick-up; Minecraft pitch
            // is negative upward. Native direction tables already carry signs.
            rotate(pulse.player,-(pitch-pulse.lastPitch),yaw-pulse.lastYaw);
            pulse.lastPitch=pitch;pulse.lastYaw=yaw;pulse.elapsed=time;
            if(time>=pulse.pitchEnd&&time>=pulse.yawEnd)it.remove();
        }
    }
    /** Flush elapsed aim before the facing packet, never after dispatching a
     * projectile that should already have used this frame's aim. */
    public static void beforeShot(LocalPlayer player) {
        if(player==Minecraft.getInstance().player)advanceAngular(System.nanoTime());
    }
    public static float angularOffsetLength() {
        if(angular==null)return 0;
        var p=angular.controller.state().current();return (float)Math.hypot(p.x(),p.y());
    }
    public static float angularFraction() {return angular==null?0:angular.controller.fraction();}
    public static int pendingAimShots() {return angular==null?0:angular.aim.pendingCount();}
    public static int pendingAimCount() {return pendingAimShots();}
    public static float pendingAimLength() {return angular==null?0:angular.aim.pendingLength();}
    public static double queuedAimPitchRadians() {return queuedAimPitch;}
    public static double queuedAimYawRadians() {return queuedAimYaw;}
    public static double consumedAimPitchRadians() {return consumedAimPitch;}
    public static double consumedAimYawRadians() {return consumedAimYaw;}
    public static float lastShotDuration() {return lastShotDuration;}
    private static boolean valid(Angular a) {
        var mc=Minecraft.getInstance();
        return mc.player==a.player&&a.player.isAlive()&&a.slot==a.player.getInventory().selected
            &&sameWeapon(a.identity,a.player.getMainHandItem());
    }
    private static float inverseZoom(LocalPlayer player,ItemStack stack) {
        var mc=Minecraft.getInstance();
        float progress=com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(player)
            .getClientAimingProgress(mc.getTimer().getGameTimeDeltaPartialTick(false));
        double base=mc.options.fov().get();
        double zoom=com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(stack).map(d->(double)d.getIronZoom(stack)).orElse(1d);
        // MC bridge uses the world projection's angle ratio, not the model FOV
        // or raw API Zoom stat. Source cap and delta use the same ratio.
        return (float)(com.atlanticpho.destiny2mod.client.render.NativeGunFov.magnify(base,zoom,progress)/base);
    }
    private static void advanceAngular(long now) {
        if(angular==null)return;
        Angular a=angular;
        if(!valid(a)){angular=null;return;}
        float dt=(float)((now-a.lastTime)/1_000_000_000d);a.lastTime=now;
        if(Minecraft.getInstance().isPaused())return;
        if(a.controller.state().remaining()==0&&a.controller.fraction()<=0&&a.aim.pendingCount()==0)return;
        try {
            var stack=a.player.getMainHandItem();var stats=a.data.getNativePerkStats();
            java.util.function.ToDoubleFunction<String> values=k->stats.valueFor(stack,k,false);
            float recovery=a.spec.recovery_time.evaluate(values,0),speed=a.spec.return_speed.evaluate(values,0);
            var delta=a.controller.advance(dt,recovery,a.spec.source_fraction_bounds[0],a.spec.source_fraction_bounds[1],false,speed,NativeRecoilMotion.SOURCE_ZERO_TOLERANCE);
            // The recovering state is a presentation offset, not accumulated
            // player input. Feeding its negative return delta into player aim
            // erased every previous shot. Only the explicit legacy bridge
            // consumes those deltas; current exports consume each source shot.
            if(a.spec.usesShotAim()) {
                var aim=a.aim.advance(dt);
                rotateAim(a,aim);
            } else {
                rotate(a.player,Math.toDegrees(delta.y()),Math.toDegrees(delta.x()));
                if(a.aim.pendingCount()>0)rotateAim(a,a.aim.advance(dt));
            }
        } catch(RuntimeException failure) {
            angular=null;angularFailures++;Destiny2Mod.LOGGER.error("Source angular recoil frame rejected",failure);
        }
    }
    private static boolean fireAngular(LocalPlayer player,ItemStack stack,GunData data,float scale,float horizontal,long interval,long request) {
        try {
            var profile=data.getSourceRecoil();var spec=profile.angularMotion;
            if(angular!=null&&(!valid(angular)||angular.data!=data))angular=null;
            long now=System.nanoTime();
            // Elapsed time before this shot belongs only to older impulses.
            // beforeShot already flushes aim before the facing packet; this
            // also establishes the new impulse's precise birth time.
            if(angular!=null)advanceAngular(now);
            if(angular==null) {
                var a=new Angular();a.player=player;a.identity=stack.copy();a.slot=player.getInventory().selected;
                a.data=data;a.spec=spec;a.controller=new NativeRecoilMotion.Controller(player.getRandom().nextInt());
                a.lastTime=now;angular=a;
            }
            var a=angular;var stats=data.getNativePerkStats();
            java.util.function.ToDoubleFunction<String> values=k->stats.valueFor(stack,k,false);
            float previous=a.controller.fraction()+spec.provider_epsilon;
            float ads=com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(player)
                .getClientAimingProgress(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
            int branch=spec.branch(ads,player.onGround(),player.isCrouching());
            float growth=spec.growth(branch,values,previous),provider=spec.provider(branch,values,previous);
            float[] low=new float[4],high=new float[4];
            for(int i=0;i<4;i++) {
                float factor=scale*(i%2==0?horizontal:1);
                low[i]=(float)values.applyAsDouble(RECOIL_MIN[i])*factor;
                high[i]=(float)values.applyAsDouble(RECOIL_MAX[i])*factor;
            }
            float inverse=inverseZoom(player,stack);
            var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
            var mode=gun.getFireMode(stack);
            float period=(interval>0?interval:mode==com.atlanticpho.destiny2mod.api.item.gun.FireMode.BURST?data.getBurstShootInterval():data.getShootInterval(player,mode))/1000f;
            float cap=spec.angle_cap.evaluate(values,previous)*inverse;
            var shot=a.controller.fire(growth,provider,1,spec.source_fraction_bounds[0],spec.source_fraction_bounds[1],low,high,inverse,
                cap,spec.outward_speed.evaluate(values,previous),period);
            // Source shot delta and recovering presentation state are distinct.
            // The explicit MC aim bridge consumes the former exactly once,
            // uncapped by the model's recovery limit. No gun-bone sampling.
            if(spec.usesShotAim() || cap==0&&"mc_direct_source_delta_no_camera_offset".equals(spec.zero_cap_policy)) {
                a.aim.fire(shot,period,mode!=com.atlanticpho.destiny2mod.api.item.gun.FireMode.SEMI,request);
                queuedAimPitch+=shot.delta().y();queuedAimYaw+=shot.delta().x();lastShotDuration=shot.duration();
                directSourceShots++;
            }
            angularBranchShots[branch]++;
            return true;
        } catch(RuntimeException failure) {
            angular=null;angularFailures++;Destiny2Mod.LOGGER.error("Source angular recoil shot rejected; using existing impulse adapter",failure);return false;
        }
    }
    private static boolean sameWeapon(ItemStack before,ItemStack after){
        var a=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(before);
        var b=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(after);
        return a!=null&&b!=null&&a.getGunId(before).equals(b.getGunId(after))&&before.getItem()==after.getItem()
            && com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(before).equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(after));
    }
    private static void rotateAim(Angular a,NativeRecoilMotion.V2 delta) {
        if(delta.x()==0&&delta.y()==0)return;
        consumedAimPitch+=delta.y();consumedAimYaw+=delta.x();
        double pitch=Math.toDegrees(delta.y())+a.pitchRemainder;
        double yaw=Math.toDegrees(delta.x())+a.yawRemainder;
        double beforePitch=a.player.getXRot(),beforeYaw=a.player.getYRot();
        rotate(a.player,pitch,yaw);
        // Keep sub-ULP frame increments until representable at the player's
        // current float angle. Always add to current input, never a snapshot.
        // Deliberate pitch clamping consumes the excess rather than storing it.
        a.pitchRemainder=beforePitch+pitch < -90 || beforePitch+pitch > 90 ? 0
            :pitch-((double)a.player.getXRot()-beforePitch);
        a.yawRemainder=yaw-((double)a.player.getYRot()-beforeYaw);
    }
    private static void rotate(LocalPlayer player,double pitch,double yaw){
        if(!Double.isFinite(pitch+yaw))return;
        float previous=player.getXRot();float next=(float)Math.clamp(previous+pitch,-90d,90d);
        player.setXRot(next);player.xRotO+=next-previous;
        float previousYaw=player.getYRot();player.setYRot((float)(previousYaw+yaw));
        player.yRotO+=player.getYRot()-previousYaw;
        appliedPitchDegrees+=(double)next-previous;appliedYawDegrees+=(double)player.getYRot()-previousYaw;
    }
}
