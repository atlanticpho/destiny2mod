package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.network.StasisResponsePacket;

import com.atlanticpho.destiny2mod.entity.StasisCrystalEntity;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import net.minecraft.core.particles.ParticleTypes;
import com.atlanticpho.destiny2mod.ability.StasisPassives;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Source API behavior with profile-owned MC geometry, damage and timing adapters. */
@EventBusSubscriber(modid="destiny2mod")
public final class StasisCrystalCombat {
    private StasisCrystalCombat(){}
    private static final class Frozen {
        final net.minecraft.world.level.Level level;
        int priorFrozenTicks=-1;
        final MobEffectInstance priorSlow;
        final long priorSlowUntil;
        long legacyUntil,appliedSlowUntil,responseUntil,movementUntil;
        final java.util.Map<Object,Long> owners=new java.util.HashMap<>();
        Frozen(LivingEntity target){level=target.level();
            var slow=target.getEffect(MobEffects.MOVEMENT_SLOWDOWN);priorSlow=slow==null?null:new MobEffectInstance(slow);
            priorSlowUntil=slow==null?0:level.getGameTime()+slow.getDuration();}
        long until(){long until=legacyUntil;for(long value:owners.values())until=Math.max(until,value);return until;}
    }
    private static final java.util.Map<LivingEntity,Frozen> FROZEN=new java.util.WeakHashMap<>();
    private record FreezeSource(Entity owner,com.atlanticpho.destiny2mod.armor.ArmorStat kind) {}
    private static Entity producer(Object source){return source instanceof FreezeSource s?s.owner():(Entity)source;}
    public static boolean canAffect(Entity owner,LivingEntity target) {
        return target.isAlive()&&!target.isSpectator()&&target!=owner&&(owner==null||!owner.isAlliedTo(target))
            &&(!(owner instanceof Player p)||!(target instanceof Player other)||p.canHarmPlayer(other));
    }
    public static boolean exposed(ServerLevel level,Vec3 origin,Entity target,Entity projectile) {
        Vec3 end=target.getBoundingBox().getCenter();
        return level.clip(new ClipContext(origin,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,projectile))
            .getType()==HitResult.Type.MISS && com.atlanticpho.destiny2mod.ability.BarricadeEntity.trace(level,origin,end)==null;
    }
    public static void freeze(LivingEntity target,int ticks) {freeze(target,ticks,null);}
    /** Independent skill attribution; the legacy/weapon producer remains separate. */
    public static void freeze(LivingEntity target,int ticks,Entity owner) {freezeImpl(target,ticks,owner);}
    public static void freeze(LivingEntity target,int ticks,Entity owner,com.atlanticpho.destiny2mod.armor.ArmorStat kind){freezeImpl(target,ticks,new FreezeSource(owner,kind));}
    private static void freezeImpl(LivingEntity target,int ticks,Object owner) {
        if(target.level().isClientSide||!target.isAlive()||target.isRemoved()||ticks<=0||com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.stasisImmune(target))return;
        long until=target.level().getGameTime()+ticks;var prior=FROZEN.get(target);
        if(prior!=null&&prior.level!=target.level())prior=null;
        if(prior==null){prior=new Frozen(target);FROZEN.put(target,prior);}
        if(owner==null)prior.legacyUntil=Math.max(until,prior.legacyUntil);else prior.owners.merge(owner,until,Math::max);
        syncMovement(target,prior);
        if(owner instanceof FreezeSource&&prior.responseUntil!=prior.until()){
            prior.responseUntil=prior.until();
            StasisResponsePacket.send(target,StasisResponsePacket.FREEZE,prior.responseUntil);
        }
        // Skill freezes are owned by FROZEN and the movement/AI mixins. Vanilla
        // FrozenTicks would additionally draw the unbound powder-snow HUD layer.
        // Do not replace an existing environment/weapon value or affect the
        // legacy weapon producer, including concurrent weapon + skill freezes.
        if(!(owner instanceof FreezeSource)&&target.getTicksFrozen()<100){
            if(prior.priorFrozenTicks<0)prior.priorFrozenTicks=target.getTicksFrozen();
            target.setTicksFrozen(100);
        }
        target.setDeltaMovement(Vec3.ZERO);target.hurtMarked=true;
        if(target instanceof Player){int remaining=(int)Math.max(1,prior.until()-target.level().getGameTime());
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,remaining,10,false,false,true));prior.appliedSlowUntil=prior.until();}
    }
    public static boolean frozen(LivingEntity target) {
        var f=FROZEN.get(target);return f!=null&&!target.isRemoved()
            &&target.level()==f.level&&target.level().getGameTime()<f.until();
    }
    private static void syncMovement(LivingEntity target,Frozen f){
        if(target instanceof net.minecraft.server.level.ServerPlayer player&&f.movementUntil!=f.until()){
            f.movementUntil=f.until();
            StasisResponsePacket.movement(player,f.movementUntil);
        }
    }
    private static void thaw(LivingEntity target,Frozen f){
        if(target instanceof net.minecraft.server.level.ServerPlayer player&&!player.isRemoved())StasisResponsePacket.movement(player,0);
        if(f.responseUntil>0&&target.level()==f.level)
            StasisResponsePacket.send(target,target.level().getGameTime()>=f.responseUntil?StasisResponsePacket.THAW:StasisResponsePacket.CANCEL,0);
        if(f.priorFrozenTicks>=0&&target.getTicksFrozen()<=100)target.setTicksFrozen(Math.min(target.getTicksFrozen(),f.priorFrozenTicks));
        var slow=target.getEffect(MobEffects.MOVEMENT_SLOWDOWN);long now=target.level().getGameTime();
        // Remove only the freeze producer's still-current effect. Keep a newer
        // unrelated slow, and restore a pre-existing effect for its remaining time.
        if(slow!=null&&slow.getAmplifier()==10&&Math.abs(slow.getDuration()-(f.appliedSlowUntil-now))<=1){
            target.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            if(f.priorSlow!=null&&f.priorSlowUntil>now)target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,(int)(f.priorSlowUntil-now),f.priorSlow.getAmplifier(),f.priorSlow.isAmbient(),f.priorSlow.isVisible(),f.priorSlow.showIcon()));
        }
    }
    public static void clearOwned(Entity owner){
        java.util.function.Predicate<Object> owned=source->producer(source)==owner;
        for(var entry:java.util.List.copyOf(FROZEN.entrySet())){
            var target=entry.getKey();var f=entry.getValue();if(!f.owners.keySet().removeIf(owned))continue;
            if(f.until()<=target.level().getGameTime()){FROZEN.remove(target);thaw(target,f);}else syncMovement(target,f);
        }
    }
    public static void clearOwned(Entity owner,com.atlanticpho.destiny2mod.armor.ArmorStat kind){
        var channel=new FreezeSource(owner,kind);
        for(var entry:java.util.List.copyOf(FROZEN.entrySet())){
            var target=entry.getKey();var state=entry.getValue();
            if(state.owners.remove(channel)==null)continue;
            if(state.until()<=target.level().getGameTime()){FROZEN.remove(target);thaw(target,state);}else syncMovement(target,state);
        }
    }
    /** Consume only a tracked Stasis freeze after an accepted shattering hit. */
    public static boolean breakFreeze(LivingEntity target){
        var frozen=FROZEN.get(target);
        if(frozen==null||target.level()!=frozen.level||target.level().getGameTime()>=frozen.until())return false;
        if(frozen.responseUntil>0){
            StasisResponsePacket.send(target,StasisResponsePacket.SHATTER,0);
            frozen.responseUntil=0;
        }
        if(target instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity cabal)cabal.stagger();
        FROZEN.remove(target);thaw(target,frozen);return true;
    }
    @SubscribeEvent public static void tick(EntityTickEvent.Pre event) {
        if(!(event.getEntity() instanceof LivingEntity target)||target.level().isClientSide)return;
        var f=FROZEN.get(target);if(f==null)return;
        f.owners.entrySet().removeIf(e->!producer(e.getKey()).isAlive()||producer(e.getKey()).isRemoved()||producer(e.getKey()).level()!=f.level||e.getValue()<=target.level().getGameTime());
        if(!target.isAlive()||target.isRemoved()||target.level()!=f.level||target.level().getGameTime()>=f.until()) {
            FROZEN.remove(target);thaw(target,f);return;
        }
        syncMovement(target,f);
        target.setDeltaMovement(Vec3.ZERO);target.hurtMarked=true;
        // Freeze AI/movement in narrow mixins. Keep the entity's ordinary tick:
        // effects, burning, death and invulnerability must continue to expire.
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){FROZEN.clear();}
    public static int chargedImpact(ServerLevel level,Entity projectile,Entity owner,Vec3 origin,SourceChargeGrenade p) {
        double diameter=2d*p.freezeRadius;
        for(var target:level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(origin,diameter,diameter,diameter)))
            if(canAffect(owner,target)&&target.getBoundingBox().getCenter().distanceToSqr(origin)<=p.freezeRadius*p.freezeRadius
                &&exposed(level,origin,target,projectile))freeze(target,p.freezeTicks);
        Vec3 heading=projectile.getDeltaMovement().multiply(1,0,1);
        if(heading.lengthSqr()<1e-6)heading=owner==null?new Vec3(0,0,1):owner.getLookAngle().multiply(1,0,1);
        Vec3 side=new Vec3(-heading.z,0,heading.x).normalize();int added=0;
        for(int i=0;i<p.crystalCount;i++) {
            Vec3 pos=origin.add(side.scale((i-(p.crystalCount-1)/2.0)*p.crystalSpacing));
            // Only settle onto an existing surface. Never replace terrain or intersect solids.
            var ground=level.clip(new ClipContext(pos.add(0,1,0),pos.add(0,-3,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,projectile));
            if(ground.getType()==HitResult.Type.MISS)continue;
            pos=new Vec3(pos.x,ground.getLocation().y+.01,pos.z);
            var crystal=StasisCrystalEntity.create(level,pos,p);
            crystal.plantWeapon(owner,(float)Math.toDegrees(Math.atan2(-heading.x,heading.z)));
            if(!level.noCollision(crystal,crystal.getBoundingBox()))continue;
            if(level.addFreshEntity(crystal))added++;
        }
        return added;
    }
    public static void shatter(ServerLevel level,Vec3 origin,SourceChargeGrenade p,DamageSource source) {
        Entity attacker=source.getEntity();
        if(attacker instanceof ServerPlayer player)StasisPassives.crystal(player,origin);
        double radius=StasisPassives.radius(attacker,p.shatterRadius);
        double diameter=2d*radius;
        for(var target:level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(origin,diameter,diameter,diameter))) {
            double distance=target.getBoundingBox().getCenter().distanceTo(origin);
            if(distance>=radius||!canAffect(attacker,target)||!exposed(level,origin.add(0,.2,0),target,attacker))continue;
            float damage=StasisPassives.damage(attacker,p.shatterDamage)*(float)(1-distance/radius);
            var damageSource=level.damageSources().indirectMagic(null,attacker);
            if(source instanceof ShotContext.GunDamageSource gun)damageSource=gun.shot().damageSource(damageSource,false);
            if(target.hurt(damageSource,damage)&&attacker instanceof ServerPlayer player&&source instanceof ShotContext.GunDamageSource gun)
                com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onImpact(player,gun.shot(),target,false,-1,ShotContext.Impact.SPLASH);
        }
        if(attacker instanceof ServerPlayer player&&source instanceof ShotContext.GunDamageSource gun)
        {
            int grant=com.atlanticpho.destiny2mod.perk.RollTrait.RIMESTEALER.value(gun.shot().weaponSnapshot(),1,2);
            if(grant>0)StasisPassives.grantFromWeapon(player,grant);
            recordShatter(player,gun.shot());
        }
    }
    public static int recordShatter(ServerPlayer player,ShotContext shot) {
        var p=SourceChargeGrenade.of(shot.weaponSnapshot());if(p==null)return 0;
        var stack=shot.findWeapon(player);if(stack.isEmpty())return 0;
        var state=SharedPerkEffects.state(stack);long now=player.level().getGameTime();
        int count=state.contains("crystal_window")&&now-state.getLong("crystal_window")<=p.rapidShatterWindowTicks
            ?state.getInt("crystal_count")+1:1;
        if(count==1)state.putLong("crystal_window",now);
        int added=0;
        if(count>=p.rapidShatterCount) {
            added=SharedPerkEffects.refill(stack,p.refillRounds,GunDataAccess.magazineSize(stack));count=0;
        }
        state.putInt("crystal_count",count);
        stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.PERK_ACTIVE.get(),state);
        shot.persistWeapon(player,stack);return added;
    }
}
