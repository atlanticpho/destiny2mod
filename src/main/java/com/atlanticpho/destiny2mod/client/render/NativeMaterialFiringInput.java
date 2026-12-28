package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationFiringInput;
import com.atlanticpho.destiny2mod.client.animation.statemachine.SourceAnimationProviders;
import com.atlanticpho.destiny2mod.client.input.NativeTriggerInput;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Original barrel gates consumed by materials without enabling animation controls.
 * MC owns trigger input, accepted projectile dispatch, interruption and final rate.
 * A weapon's live instance owns its gate; identical channel hashes never join objects.
 * This class does not authorize an unknown parent edge or a new material program. */
public final class NativeMaterialFiringInput {

    private static final Map<LivingEntity,Session> SESSIONS=new WeakHashMap<>();
    private static Object world;
    private static long nextSerial;

    private static final class Session {
        ResourceLocation gun;
        ItemStack stack;
        Object world;
        int slot,pending;boolean interrupted;
        long acceptedInterval,shots,updates,serial;
        double volleyInterval;
        double seconds=Double.NaN;
        float snapshot;
        int hipMode,adsMode;
        SourceAnimationProviders providers;
        final NativeAnimationFiringInput input=new NativeAnimationFiringInput();
    }
    public record Snapshot(long serial,long shots,long updates,int pending,int phase,
                           float remainingSeconds,float value,boolean held,int phaseShots,
                           boolean interrupted,double sampleSeconds,double volleyIntervalMillis) {}

    record Definition(int hipMode,int adsMode,SourceAnimationProviders.Definition providers){}
    public static void clear(){SESSIONS.clear();world=null;}
    private static void changed(){
        var mc=Minecraft.getInstance();if(world!=mc.level){SESSIONS.clear();world=mc.level;}
    }
    static Definition profile(ResourceLocation gun){return NativeWeaponDynamicDefinitions.firing(gun);}
    static Definition read(Reader reader){
        var document=JsonParser.parseReader(reader).getAsJsonObject();

        var trigger=document.getAsJsonObject("trigger");
        int hip=trigger.get("hip_mode").getAsInt(),ads=trigger.get("ads_mode").getAsInt();

        var providers=new SourceAnimationProviders.Definition(document.getAsJsonObject("providers"));

        return new Definition(hip,ads,providers);
    }
    private static boolean matches(Session s,LivingEntity owner,ItemStack stack){
        var gun=IGun.getIGunOrNull(stack);
        return gun!=null&&matches(s,owner,stack,gun.getGunId(stack));
    }
    private static boolean matches(Session s,LivingEntity owner,ItemStack stack,ResourceLocation id){
        return s.gun.equals(id)&&NativeWeaponInstance.same(s.stack,stack)
            &&s.slot==NativeWeaponInstance.slot(owner)&&s.world==owner.level();
    }
    private static Session session(LivingEntity owner,ItemStack stack){
        changed();
        if(owner==null||owner.level()!=Minecraft.getInstance().level||!NativeWeaponInstance.same(owner.getMainHandItem(),stack))return null;
        var gun=IGun.getIGunOrNull(stack);if(gun==null)return null;
        var id=gun.getGunId(stack);
        var old=SESSIONS.get(owner);
        if(old!=null&&matches(old,owner,stack,id)){old.stack=stack;return old;}
        var definition=profile(id);if(definition==null)return null;
        var data=GunDataAccess.gunData(stack).orElse(null);if(data==null||data.getNativePerkStats()==null)return null;
        var s=new Session();s.gun=id;s.stack=stack;s.world=owner.level();s.slot=NativeWeaponInstance.slot(owner);s.serial=++nextSerial;
        s.providers=new SourceAnimationProviders(definition.providers,data.getNativePerkStats());
        s.hipMode=definition.hipMode;s.adsMode=definition.adsMode;
        SESSIONS.put(owner,s);return s;
    }
    /** Call only after an actual successful scheduler dispatch, once per bolt. */
    public static void acceptedShot(LivingEntity owner,ItemStack stack,long acceptedIntervalMs){
        NativeSpinUpInput.acceptedShot(owner,stack,acceptedIntervalMs);
        // This trigger spends one round but the authoritative volley transport
        // publishes each actual bolt. Counting both would create seven shots.
        if(com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile.of(stack)!=null)return;
        com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.shot(owner,stack,acceptedIntervalMs);
        var s=session(owner,stack);if(s==null)return;
        if(acceptedIntervalMs<=0)throw new IllegalArgumentException("Missing accepted material shot interval");
        s.interrupted=false;s.acceptedInterval=acceptedIntervalMs;s.pending=Math.addExact(s.pending,1);s.shots++;
    }
    /** Only the server's actual bolt packet enters a decoded multi-shot phase. */
    public static void acceptedVolleyBolt(LivingEntity owner,ItemStack stack){
        com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions.shot(owner,stack,50);
        var s=session(owner,stack);if(s==null)return;
        var data=GunDataAccess.gunData(stack).orElseThrow();var volley=data.getSourceRocketVolley();
        if(volley==null||com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile.of(stack)==null)
            throw new IllegalStateException("Authoritative rocket bolt has no owned volley");
        s.interrupted=false;s.volleyInterval=volley.intervalMillis;
        s.acceptedInterval=Math.round(volley.intervalMillis);s.pending=Math.addExact(s.pending,1);s.shots++;
    }
    private static boolean forcedStop(LivingEntity owner,ItemStack stack,Session s,NativeAnimationFiringInput.Providers providers){
        var mc=Minecraft.getInstance();var gun=IGun.getIGunOrNull(stack);
        if(!owner.isAlive()||gun==null||!NativeWeaponInstance.same(owner.getMainHandItem(),stack))return true;
        // Empty-mag auto reload may overlap an already committed salvo.
        // Let the source minimum-shot gate consume the actual server bolts.
        if(s.volleyInterval>0&&(s.pending>0||s.input.phase()==1&&s.input.successfulShots()<(int)providers.minimumShots()))return false;
        if(owner instanceof IGunOperator operator&&operator.getSynReloadState().getStateType().isReloading())return true;
        if(owner==mc.player&&IClientPlayerGunOperator.fromLocalPlayer(mc.player).getDataHolder().clientReloading)return true;
        return gun.getCurrentAmmoCount(stack)<=0&&!gun.hasBulletInBarrel(stack);
    }
    /** NaN means no admitted profile. Repeated consumers in one frame share one snapshot. */
    public static float sample(ItemStack stack,LivingEntity owner,double seconds,float aim){
        if(!Double.isFinite(seconds)||!Float.isFinite(aim))throw new IllegalArgumentException("Nonfinite material firing input");
        var s=session(owner,stack);if(s==null)return Float.NaN;
        // Shader-time consumers still pass a wrapped float; persistent source
        // producers pass monotonic double time. Both consume one instance epoch.
        if(!Double.isNaN(s.seconds)&&seconds<28800){
            seconds+=Math.floor(s.seconds/28800)*28800;
            if(s.seconds-seconds>28700)seconds+=28800;
        }
        if(seconds<=s.seconds&&s.pending==0)return s.snapshot;
        double elapsed=Double.isNaN(s.seconds)?0:seconds-s.seconds;
        // Render consumers may arrive with an earlier fixed step after another
        // consumer published this instance. Never reset an accepted shot or
        // move its clock backwards; instance/world lifecycle owns real resets.
        if(elapsed<0){elapsed=0;seconds=s.seconds;}
        var data=GunDataAccess.gunData(stack).orElseThrow();var gun=IGun.getIGunOrNull(stack);var mode=gun.getFireMode(stack);
        long interval=owner!=Minecraft.getInstance().player&&s.acceptedInterval>0?s.acceptedInterval
            :mode==FireMode.BURST?data.getBurstShootInterval():data.getShootInterval(owner,mode);
        var providers=s.providers.firing(stack,aim,Map.of(),()->s.volleyInterval>0
            ?(float)(1000.0/s.volleyInterval):SourceAnimationProviders.scheduledRate(interval));
        boolean stop=s.interrupted||forcedStop(owner,stack,s,providers);boolean held=NativeTriggerInput.held(owner,stack);
        s.input.beginUpdate((float)elapsed,held,stop,providers);
        while(s.pending>0){s.input.confirmedShot(aim>.5f?s.adsMode:s.hipMode,stop,providers);s.pending--;}
        s.snapshot=s.input.value();s.input.endUpdate();s.seconds=seconds;s.updates++;
        return s.snapshot;
    }
    public static Snapshot snapshot(LivingEntity owner){
        var s=SESSIONS.get(owner);return s==null?null:new Snapshot(s.serial,s.shots,s.updates,s.pending,s.input.phase(),s.input.remainingSeconds(),s.snapshot,s.input.effectiveTrigger(),
            s.input.successfulShots(),s.interrupted,Double.isFinite(s.seconds)?s.seconds:0,s.volleyInterval);
    }
    /** Last accepted cadence from the existing shot transport, without consuming
     * pending controls or advancing a render-dependent material clock. */
    public static long acceptedInterval(LivingEntity owner,ItemStack stack){
        var current=SESSIONS.get(owner);return current!=null&&matches(current,owner,stack)?current.acceptedInterval:0;
    }
    /** An actual reload action blocks phase1 without destroying this instance's
     * source object state. A later accepted dispatch releases the interruption. */
    public static void interrupt(LivingEntity owner,ItemStack stack){
        var s=SESSIONS.get(owner);if(s!=null&&matches(s,owner,stack)){
            s.interrupted=true;s.pending=0;s.seconds=Double.NaN;
        }
    }
    @net.neoforged.fml.common.EventBusSubscriber(modid=Destiny2Mod.MODID,value=net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class Lifecycle {
        @net.neoforged.bus.api.SubscribeEvent
        public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){
            changed();SESSIONS.entrySet().removeIf(entry->!entry.getKey().isAlive()
                ||!matches(entry.getValue(),entry.getKey(),entry.getKey().getMainHandItem()));
        }
    }
    private NativeMaterialFiringInput(){}
}
