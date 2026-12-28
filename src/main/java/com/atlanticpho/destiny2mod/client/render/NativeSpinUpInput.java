package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.combat.SourceSpinUpMath;
import com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Current-native BF74EA1A fraction shared by materials, sound and local rate.
 * The owned barrel firing input supplies phase1; the recovered native writer
 * advances the persistent fraction with its original rise/fall divisions. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class NativeSpinUpInput {
    public static final class Profile extends SourceSpinUpMath.Profile {}
    private static final class Session {
        ItemStack stack;Object world;int slot;
    }
    private static final Map<LivingEntity,Session> SESSIONS=new WeakHashMap<>();
    private static Object world;
    private static void changed(){var next=Minecraft.getInstance().level;if(world!=next){SESSIONS.clear();SourceSpinUpRuntime.clearClient();world=next;}}
    private static boolean matches(Session s,LivingEntity owner,ItemStack stack){return s.world==owner.level()
        &&s.slot==NativeWeaponInstance.slot(owner)&&NativeWeaponInstance.same(s.stack,stack)
        &&NativeWeaponInstance.same(stack,owner.getMainHandItem());}
    public static void acceptedShot(LivingEntity owner,ItemStack stack,long interval){
        changed();var data=GunDataAccess.gunData(stack).orElse(null);
        if(data==null||data.getSourceSpinUpNative()==null||!NativeWeaponInstance.same(stack,owner.getMainHandItem()))return;
        if(interval<=0)throw new IllegalArgumentException("Missing actual spin cadence");
        var current=SESSIONS.get(owner);
        boolean created=current==null||!matches(current,owner,stack);
        if(created){current=new Session();current.world=owner.level();current.slot=NativeWeaponInstance.slot(owner);SESSIONS.put(owner,current);}
        current.stack=stack;
        // Establish the source clock at the actual first accepted dispatch.
        // Subsequent shots do not reset or accumulate this continuous state.
        if(created)SourceSpinUpRuntime.publish(owner,stack,data.getSourceSpinUpNative(),NativeWeaponEffects.effectElapsedSeconds(),false);
    }
    public static float sample(ItemStack stack,LivingEntity owner){
        changed();if(owner==null)return 0;var current=SESSIONS.get(owner);
        if(current==null)return 0;
        if(!matches(current,owner,stack)||!owner.isAlive()||owner.isRemoved()){clear(owner);return 0;}
        current.stack=stack;
        var data=GunDataAccess.gunData(stack).orElse(null);if(data==null||data.getSourceSpinUpNative()==null){clear(owner);return 0;}
        double seconds=NativeWeaponEffects.effectElapsedSeconds();
        float aim=owner instanceof IGunOperator operator?operator.getSynAimingProgress():0;
        float input=NativeMaterialFiringInput.sample(stack,owner,seconds,aim);
        var firing=NativeMaterialFiringInput.snapshot(owner);
        if(!Float.isFinite(input)||firing==null)throw new IllegalStateException("Native spin requires its owned firing phase input");
        return SourceSpinUpRuntime.publish(owner,stack,data.getSourceSpinUpNative(),seconds,firing.phase()==1);
    }
    /** Draw packets also reset remote owners whose intermediate empty hand was
     * never rendered. The same-instance switch must not retain old spin-up. */
    public static void clear(LivingEntity owner){SESSIONS.remove(owner);SourceSpinUpRuntime.clear(owner);}
    public static void clear(){SESSIONS.clear();SourceSpinUpRuntime.clearClient();world=null;}
    /** The producer belongs to the held instance even when its model is culled
     * and when no conditional sound is currently audible. */
    @net.neoforged.bus.api.SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void frame(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event){
        changed();if(Minecraft.getInstance().isPaused())return;
        var iterator=SESSIONS.entrySet().iterator();while(iterator.hasNext()){
            var entry=iterator.next();var owner=entry.getKey();var stack=owner.getMainHandItem();
            if(!owner.isAlive()||owner.isRemoved()||!matches(entry.getValue(),owner,stack)||SourceSpinUpRuntime.profile(stack)==null){
                SourceSpinUpRuntime.clear(owner);iterator.remove();
            }else sample(stack,owner);
        }
    }
    private NativeSpinUpInput(){}
}
