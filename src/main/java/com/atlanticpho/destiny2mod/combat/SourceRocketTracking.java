package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.entity.MountaintopGrenade;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.*;

/** Server-owned target acquisition and projectile guidance. All tuning is labelled MC adaptation. */
@EventBusSubscriber(modid="destiny2mod")
public final class SourceRocketTracking {
    private SourceRocketTracking(){}
    private static final String ADAPTIVE_READY="source_rocket_adaptive_ready";
    public static boolean adaptiveReady(ItemStack stack){return SharedPerkEffects.state(stack).getBoolean(ADAPTIVE_READY);}
    public static void armAdaptive(ItemStack stack){
        var state=SharedPerkEffects.state(stack);state.putBoolean(ADAPTIVE_READY,true);stack.set(ModDataComponents.PERK_ACTIVE.get(),state);
    }
    /** Consume once at the accepted trigger, never once per missile or on an aim input. */
    public static float consumeAdaptive(ItemStack stack,SourceRocketTrackingProfile profile){
        var state=SharedPerkEffects.state(stack);boolean ready=state.getBoolean(ADAPTIVE_READY);
        if(ready){state.remove(ADAPTIVE_READY);stack.set(ModDataComponents.PERK_ACTIVE.get(),state);}
        return ready&&profile.adaptiveKillThreshold>0?profile.adaptiveDamageMultiplier:1;
    }
    private static final class Lock {
        long first,last;boolean acquired;
        Lock(long tick){first=last=tick;}
    }
    private static final class State {
        final String weapon;final int slot;final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
        final LinkedHashMap<UUID,Lock> locks=new LinkedHashMap<>();long lastTick=-1,lastSent=-1;float sentProgress=-1;List<Integer> sentTargets=List.of();
        List<com.atlanticpho.destiny2mod.network.SourceRocketPackets.Target> sentMarkers=List.of();
        State(ServerPlayer p,ItemStack stack){weapon=ShotContext.ensureWeaponId(stack);slot=p.getInventory().selected;dimension=p.level().dimension();}
    }
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    @SubscribeEvent public static void playerLeftLevel(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(event.getEntity() instanceof ServerPlayer player)STATES.remove(player);
    }
    public static boolean combatant(LivingEntity entity) {
        return entity instanceof Enemy||entity.getType().getCategory()==MobCategory.MONSTER
            ||entity.getTags().contains("D2RangeTarget");
    }
    private static boolean validTarget(ServerPlayer player,Entity entity,SourceRocketTrackingProfile profile) {
        return entity instanceof LivingEntity target&&(combatant(target)||target instanceof Player)
            &&StasisCrystalCombat.canAffect(player,target)&&target.canBeHitByProjectile()
            &&target.level()==player.level()&&target.distanceToSqr(player)<=profile.range*profile.range;
    }
    private static boolean visible(ServerPlayer player,LivingEntity entity) {
        Vec3 from=player.getEyePosition(),to=entity.getBoundingBox().getCenter();
        return player.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player))
            .getType()==HitResult.Type.MISS&&com.atlanticpho.destiny2mod.ability.BarricadeEntity.trace(player.level(),from,to)==null;
    }
    private static boolean awaitingReload(ServerPlayer player,ItemStack stack){
        var pending=player.getPersistentData();String id=ShotContext.weaponId(stack);
        return pending.getLong("d2_native_auto_reload_at")>0&&pending.getString("d2_native_auto_reload_weapon").equals(id)
            ||player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>player.level().getGameTime()
                &&pending.getString("d2_reload_weapon").equals(id);
    }
    public static void scan(ServerPlayer player) {
        var stack=player.getMainHandItem();var profile=SourceRocketTrackingProfile.of(stack);
        if(profile==null||!player.isAlive()||player.isSpectator()
            ||IGunOperator.fromLivingEntity(player).getSynReloadState().getStateType().isReloading()
            ||awaitingReload(player,stack)
            ||(profile.requiresAds&&IGunOperator.fromLivingEntity(player).getSynAimingProgress()<.5f)) {
            var previous=STATES.remove(player);if(previous!=null)com.atlanticpho.destiny2mod.network.SourceRocketPackets.send(player,previous.weapon,0,List.of(),false,List.of());return;
        }
        var state=STATES.get(player);
        if(state==null||state.slot!=player.getInventory().selected||!state.dimension.equals(player.level().dimension())
            ||!state.weapon.equals(ShotContext.weaponId(stack))) {state=new State(player,stack);STATES.put(player,state);}
        long now=player.level().getGameTime();if(state.lastTick==now)return;state.lastTick=now;
        var level=(ServerLevel)player.level();var current=state;
        state.locks.entrySet().removeIf(entry->!validTarget(player,level.getEntity(entry.getKey()),profile)
            ||now-entry.getValue().last>Math.max(1,profile.retainTicks));
        Vec3 eye=player.getEyePosition(),forward=player.getLookAngle();double cone=Math.cos(Math.toRadians(profile.coneDegrees));
        if(state.locks.size()>=profile.maximumTargets){
            var iterator=state.locks.entrySet().iterator();
            while(iterator.hasNext()){
                var entry=iterator.next();var target=(LivingEntity)level.getEntity(entry.getKey());
                if(target.getBoundingBox().getCenter().subtract(eye).normalize().dot(forward)>=cone&&visible(player,target)){
                    var lock=entry.getValue();
                    if(!lock.acquired&&now-lock.last>1)lock.first=now;
                    lock.last=now;if(now-lock.first>=profile.lockTicks)lock.acquired=true;
                }else if(profile.retainTicks==0)iterator.remove();
            }
            if(state.locks.size()>=profile.maximumTargets){sync(player,state,profile,false);return;}
        }
        var candidates=level.getEntitiesOfClass(LivingEntity.class,player.getBoundingBox().inflate(profile.range),
            target->validTarget(player,target,profile)&&target.getBoundingBox().getCenter().subtract(eye).normalize().dot(forward)>=cone&&visible(player,target));
        candidates.sort(Comparator.<LivingEntity>comparingDouble(target->-target.getBoundingBox().getCenter().subtract(eye).normalize().dot(forward))
            .thenComparingDouble(player::distanceToSqr).thenComparingInt(Entity::getId));
        // A zero retention window still permits consecutive observations.
        if(profile.retainTicks==0)current.locks.keySet().removeIf(id->!candidates.contains(level.getEntity(id)));
        for(var target:candidates) {
            var lock=current.locks.get(target.getUUID());
            if(lock==null) {
                if(current.locks.size()>=profile.maximumTargets)continue;
                lock=new Lock(now);current.locks.put(target.getUUID(),lock);
            }
            if(!lock.acquired&&now-lock.last>1)lock.first=now;
            lock.last=now;if(now-lock.first>=profile.lockTicks)lock.acquired=true;
        }
        sync(player,state,profile,false);
    }
    private static void sync(ServerPlayer player,State state,SourceRocketTrackingProfile profile,boolean fired){
        long now=player.level().getGameTime();float progress=0;var ids=new ArrayList<Integer>();
        var markers=new ArrayList<com.atlanticpho.destiny2mod.network.SourceRocketPackets.Target>();
        for(var entry:state.locks.entrySet()){
            var lock=entry.getValue();var target=((ServerLevel)player.level()).getEntity(entry.getKey());
            if(!validTarget(player,target,profile))continue;
            // An unfinished acquisition only progresses while this target is actually in the scan.
            if(lock.acquired){progress=1;ids.add(target.getId());
                markers.add(new com.atlanticpho.destiny2mod.network.SourceRocketPackets.Target(target.getId(),target.getUUID(),1,true));}
            else if(lock.last==now){float fraction=Math.clamp((float)(now-lock.first)/profile.lockTicks,0,1);
                progress=Math.max(progress,fraction);
                markers.add(new com.atlanticpho.destiny2mod.network.SourceRocketPackets.Target(target.getId(),target.getUUID(),fraction,false));}
        }
        if(fired||progress!=state.sentProgress||!ids.equals(state.sentTargets)||!markers.equals(state.sentMarkers)||now-state.lastSent>=10){
            com.atlanticpho.destiny2mod.network.SourceRocketPackets.send(player,state.weapon,progress,ids,fired,markers);
            state.lastSent=now;state.sentProgress=progress;state.sentTargets=List.copyOf(ids);state.sentMarkers=List.copyOf(markers);
        }
    }
    /** One immutable target selection and one refund budget for all six missiles. */
    public static final class Volley {
        final SourceRocketTrackingProfile profile;final ShotContext shot;final ServerPlayer player;
        final List<UUID> targets;final Set<UUID> kills=new HashSet<>();boolean refunded;int next;
        private final float damageMultiplier;
        private Volley(SourceRocketTrackingProfile profile,ShotContext shot,ServerPlayer player,List<UUID> targets,float damageMultiplier) {
            this.profile=profile;this.shot=shot;this.player=player;this.targets=targets;this.damageMultiplier=damageMultiplier;
        }
        public float damageMultiplier(){return damageMultiplier;}
        public int targetCount(){return targets.size();}
        /** MC lifecycle adapter: the completed salvo consumes its displayed locks.
         * In-flight guidance continues using this immutable volley selection. */
        public void finished(){
            var state=STATES.get(player);
            if(state!=null&&state.weapon.equals(shot.weaponId())){
                state.locks.clear();sync(player,state,profile,false);
            }
        }
        public void launch(ItemStack snapshot) {
            UUID target=targets.isEmpty()?null:targets.get(next++%targets.size());
            MountaintopGrenade.launchTracked(player,snapshot,shot,this,target);
            var state=STATES.get(player);
            if(state!=null&&state.weapon.equals(shot.weaponId()))sync(player,state,profile,true);
            else com.atlanticpho.destiny2mod.network.SourceRocketPackets.send(player,shot.weaponId(),0,List.of(),true,List.of());
        }
        public void guide(MountaintopGrenade projectile,UUID targetId) {
            if(targetId==null||!(projectile.level() instanceof ServerLevel level))return;
            var target=level.getEntity(targetId);
            // The missile keeps its assigned target. A dead/removed target never permits a new arbitrary lock.
            if(!validTarget(player,target,profile))return;
            Vec3 desired=target.getBoundingBox().getCenter().subtract(projectile.position());
            projectile.setDeltaMovement(turn(projectile.getDeltaMovement(),desired,Math.toRadians(profile.turnDegreesPerTick)));
            projectile.hasImpulse=true;
        }
        public void killed(LivingEntity target) {
            if(refunded||profile.adaptiveKillThreshold==0||target.isAlive()||target instanceof Player
                ||!combatant(target)||target.getTags().contains("D2RangeTarget")||!kills.add(target.getUUID())
                ||kills.size()<profile.adaptiveKillThreshold)return;
            refunded=true;
            var original=shot.findWeapon(player);
            if(!original.isEmpty()) {
                // The original volley spent one magazine round. Return that same budget to its reserve once.
                AmmoEconomy.refundReserve(original,1);armAdaptive(original);shot.persistWeapon(player,original);
                player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();
            }
        }
    }
    public static Volley begin(ServerPlayer player,ItemStack stack,ShotContext shot) {
        var profile=SourceRocketTrackingProfile.of(stack);if(profile==null)return null;
        scan(player);var level=(ServerLevel)player.level();
        var state=STATES.get(player);
        List<UUID> targets=state==null?List.of():state.locks.entrySet().stream()
            .filter(e->e.getValue().acquired&&validTarget(player,level.getEntity(e.getKey()),profile))
            .map(Map.Entry::getKey).toList();
        return new Volley(profile,shot,player,targets,consumeAdaptive(stack,profile));
    }
    /** Preserve speed while clamping heading change; no teleport, wall bypass or aim/camera adjustment. */
    public static Vec3 turn(Vec3 velocity,Vec3 desired,double radians) {
        double speed=velocity.length();if(speed<1e-8||desired.lengthSqr()<1e-8)return velocity;
        Vec3 from=velocity.scale(1/speed),to=desired.normalize();double dot=Math.clamp(from.dot(to),-1,1),angle=Math.acos(dot);
        if(angle<=radians)return to.scale(speed);
        Vec3 side=to.subtract(from.scale(dot));
        if(side.lengthSqr()<1e-12)side=from.cross(Math.abs(from.y)<.9?new Vec3(0,1,0):new Vec3(1,0,0));
        return from.scale(Math.cos(radians)).add(side.normalize().scale(Math.sin(radians))).scale(speed);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){if(event.getEntity() instanceof ServerPlayer p)scan(p);}
}
