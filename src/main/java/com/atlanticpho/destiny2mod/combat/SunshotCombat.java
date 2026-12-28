package com.atlanticpho.destiny2mod.combat;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import java.util.*;

/** Sunburn impacts and queued Sun Blast chains; all damage is server authoritative.
 * Balance uses Minecraft health/blocks. Solar affinity alone never applies scorch. */
@EventBusSubscriber(modid="destiny2mod")
public final class SunshotCombat {
    private record Blast(Vec3 position, ShotContext shot, int depth) {}
    private static final class State {
        final ArrayDeque<Blast> blasts=new ArrayDeque<>();
        final Set<LivingEntity> exploded=Collections.newSetFromMap(new WeakHashMap<>());
        int depth;
    }
    private static final Map<ServerLevel,State> STATES=new WeakHashMap<>();
    public static boolean isSunshot(ShotContext shot){
        return hasTrait(shot,"sunburn",4045839491L);
    }
    public static boolean hasSunBlast(ShotContext shot){
        return hasTrait(shot,"sun_blast",4115637021L);
    }
    private static boolean hasTrait(ShotContext shot,String legacy,long hash){
        return shot!=null && com.atlanticpho.destiny2mod.perk.TraitEffects.identity(
            shot.weaponSnapshot().get(com.atlanticpho.destiny2mod.component.ModDataComponents.WEAPON_PERK_DATA.get()),legacy,hash);
    }
    private static boolean enemy(ServerPlayer p,LivingEntity t){return t!=p&&t.isAlive()&&!t.isSpectator()&&!p.isAlliedTo(t)&&(!(t instanceof Player other)||p.canHarmPlayer(other));}
    private static boolean visible(ServerLevel level,Vec3 from,LivingEntity target,ServerPlayer p){
        return level.clip(new ClipContext(from,target.getBoundingBox().getCenter(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS
            && com.atlanticpho.destiny2mod.ability.BarricadeEntity.trace(level,from,target.getBoundingBox().getCenter())==null;
    }
    public static void impact(ServerPlayer p,ShotContext shot,LivingEntity target,Vec3 point,float directDamage,boolean precision){
        impact(p,shot,target,point,directDamage,precision,null);
    }
    public static void impact(ServerPlayer p,ShotContext shot,LivingEntity target,Vec3 point,float directDamage,boolean precision,
            com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerHitGeometry.Hit walkerHit){
        if(!enemy(p,target))return;
        float body=precision?directDamage/Math.max(1,shot.headMultiplier()):directDamage;
        float blastFraction=target instanceof Player?.5f:83f/(71f+83f);
        boolean accepted=com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.hurt(target,
            shot.damageSource(p.damageSources().playerAttack(p),precision),Math.max(0,directDamage-body*blastFraction),walkerHit);
        if(!accepted)return;
        if(target.isAlive())target.addEffect(new MobEffectInstance(MobEffects.GLOWING,20,0,false,false));
        com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onHit(p,shot,target,precision);
        com.atlanticpho.destiny2mod.perk.PerkBallistics.splash(p,shot,point,3,body*83f/154f,body*.5f,target,1);
    }
    public static void blockImpact(ServerPlayer p,ShotContext shot,Vec3 point){
        float body=com.atlanticpho.destiny2mod.item.GunDataAccess.baseDamage(shot.weaponSnapshot());
        com.atlanticpho.destiny2mod.perk.PerkBallistics.splash(p,shot,point,3,body*83f/154f,body*.5f,null,1);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void killed(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getEntity().level() instanceof ServerLevel level)
            ||!(e.getSource() instanceof ShotContext.GunDamageSource source)||!hasSunBlast(source.shot()))return;
        var state=STATES.computeIfAbsent(level,k->new State());
        if(state.depth<16&&state.blasts.size()<128&&state.exploded.add(e.getEntity()))state.blasts.add(new Blast(e.getEntity().getBoundingBox().getCenter(),source.shot(),state.depth+1));
    }
    private static void splash(ServerPlayer p,ShotContext shot,Vec3 point,double radius,float damage,boolean scorch){
        var level=p.serverLevel();var state=STATES.computeIfAbsent(level,k->new State());
        level.sendParticles(ParticleTypes.FLAME,point.x,point.y,point.z,scorch?24:8,radius*.2,radius*.2,radius*.2,.035);
        level.sendParticles(ParticleTypes.FLASH,point.x,point.y,point.z,1,0,0,0,0);
        double diameter=2d*radius;
        for(var t:level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(point,diameter,diameter,diameter),t->enemy(p,t))){
            double distance=t.getBoundingBox().getCenter().distanceTo(point);if(distance>radius||!visible(level,point,t,p))continue;
            // Recent update: strongest near the centre, smoothly falls to 25% at the rim.
            float peak=scorch?com.atlanticpho.destiny2mod.perk.PerkBallistics.units(shot.weaponSnapshot(),t instanceof Player?160:432):damage;
            float amount=SunshotRules.radialDamage(peak,distance,radius);
            t.invulnerableTime=0;
            if(!t.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),amount))continue;
            if(scorch&&t.isAlive())SourcePerkBridge.applyScorch(p,shot,t,10);
        }
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        for(var level:e.getServer().getAllLevels()){
            var state=STATES.get(level);if(state==null)continue;
            state.exploded.removeIf(entity->entity.isRemoved()||entity.isAlive());
            int budget=32;
            while(budget-->0&&!state.blasts.isEmpty()){
                var blast=state.blasts.remove();var p=level.getServer().getPlayerList().getPlayer(blast.shot.shooterId());
                if(p!=null&&p.level()==level){state.depth=blast.depth;try{splash(p,blast.shot,blast.position,6,12,true);}finally{state.depth=0;}}
            }
        }
    }
    @SubscribeEvent public static void stop(net.neoforged.neoforge.event.server.ServerStoppedEvent e){STATES.clear();}
    private SunshotCombat(){}
}
