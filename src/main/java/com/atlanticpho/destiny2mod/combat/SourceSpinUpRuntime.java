package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Instance-owned source fraction. MC scheduling supplies a firing phase;
 * source writer/curve math supplies continuous rise, fall and rate mapping. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod")
public final class SourceSpinUpRuntime {
    private static final class Session {
        ItemStack stack;Object world;int slot;double updated;float fraction;boolean accepted;
    }
    // Entity equality is its numeric ID, shared by the integrated server's
    // ServerPlayer and client LocalPlayer. Never store both logical sides in
    // one equality-keyed map: their clocks/worlds would replace each other.
    private static final Map<LivingEntity,Session> CLIENT=new WeakHashMap<>(),SERVER=new WeakHashMap<>();
    private static Map<LivingEntity,Session> sessions(LivingEntity owner){return owner.level().isClientSide()?CLIENT:SERVER;}
    private static int slot(LivingEntity owner){return owner instanceof Player p?p.getInventory().selected:-1;}
    private static boolean same(ItemStack a,ItemStack b){
        var ga=IGun.getIGunOrNull(a);var gb=IGun.getIGunOrNull(b);
        if(ga==null||gb==null||!ga.getGunId(a).equals(gb.getGunId(b)))return false;
        String identity=ShotContext.weaponId(a);return identity.isEmpty()?a==b:identity.equals(ShotContext.weaponId(b));
    }
    private static boolean matches(Session s,LivingEntity owner,ItemStack stack){return s.world==owner.level()
        &&s.slot==slot(owner)&&same(s.stack,stack)&&same(stack,owner.getMainHandItem());}
    public static SourceSpinUpMath.Profile profile(ItemStack stack){return GunDataAccess.gunData(stack).map(d->d.getSourceSpinUpNative()).orElse(null);}
    public static synchronized float publish(LivingEntity owner,ItemStack stack,SourceSpinUpMath.Profile profile,double seconds,boolean firingPhase){
        if(!Double.isFinite(seconds))throw new IllegalArgumentException("Native spin time");
        var sessions=sessions(owner);
        if(!owner.isAlive()||owner.isRemoved()){sessions.remove(owner);return 0;}
        if(!same(stack,owner.getMainHandItem()))return 0;
        var s=sessions.get(owner);if(s==null||!matches(s,owner,stack)){
            s=new Session();s.stack=stack;s.world=owner.level();s.slot=slot(owner);s.updated=seconds;sessions.put(owner,s);
        }
        float dt=(float)Math.max(0,seconds-s.updated);s.updated=Math.max(s.updated,seconds);s.stack=stack;
        s.fraction=SourceSpinUpMath.advance(profile,s.fraction,dt,firingPhase);
        var legacy=GunDataAccess.gunData(stack).orElseThrow().getSpinUp();
        if(legacy!=null)owner.setData(ModAttachmentTypes.GUN_SPINUP_MS.get(),Math.round((double)s.fraction*Math.max(1L,(long)(legacy.getTime()*1000f))));
        return s.fraction;
    }
    private static boolean serverPhase(ServerPlayer player,ItemStack stack){
        var s=sessions(player).get(player);var gun=IGun.getIGunOrNull(stack);var op=IGunOperator.fromLivingEntity(player);
        return s!=null&&s.accepted&&WeaponTriggerState.held(player)&&gun!=null&&gun.getCurrentAmmoCount(stack)>0
            &&!player.isSpectator()&&!player.isUsingItem()&&!op.getSynReloadState().getStateType().isReloading()
            &&op.getSynDrawCoolDown()<=0&&!op.getSynIsBolting()&&op.getSynSprintTime()<=0;
    }
    public static synchronized float fraction(LivingEntity owner,ItemStack stack){
        var profile=profile(stack);if(profile==null){var data=GunDataAccess.gunData(stack).orElse(null);
            return data==null||data.getSpinUp()==null?0:(float)Math.clamp(owner.getData(ModAttachmentTypes.GUN_SPINUP_MS.get())/
                (double)Math.max(1L,(long)(data.getSpinUp().getTime()*1000f)),0,1);}
        if(owner instanceof ServerPlayer server)return publish(owner,stack,profile,owner.level().getGameTime()/20.,serverPhase(server,stack));
        var s=sessions(owner).get(owner);return s!=null&&matches(s,owner,stack)?s.fraction:0;
    }
    public static synchronized void accepted(LivingEntity owner,ItemStack stack){
        var p=profile(stack);if(p==null)return;
        if(owner instanceof ServerPlayer){fraction(owner,stack);var s=sessions(owner).get(owner);if(s!=null)s.accepted=true;}
    }
    public static synchronized void clear(LivingEntity owner){sessions(owner).remove(owner);}
    public static synchronized void clearClient(){CLIENT.clear();}
    @net.neoforged.bus.api.SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer p){var stack=p.getMainHandItem();
            if(!p.isAlive()||profile(stack)==null)clear(p);else fraction(p,stack);}
    }
    @net.neoforged.bus.api.SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){
        clear(event.getEntity());
    }
    private SourceSpinUpRuntime(){}
}
