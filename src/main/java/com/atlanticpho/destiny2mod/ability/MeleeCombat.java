package com.atlanticpho.destiny2mod.ability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import java.util.List;
import java.util.Optional;

/** Server-only reach, occlusion and team checks shared by fists and charged attacks. */
public final class MeleeCombat {
    static <T extends LivingEntity> T nearestToPlayer(ServerPlayer player,List<T> candidates){
        if(candidates.isEmpty())return null;
        T nearest=candidates.getFirst();
        double distance=nearest.distanceToSqr(player);
        for(int i=1;i<candidates.size();i++){
            T candidate=candidates.get(i);
            double next=candidate.distanceToSqr(player);
            if(Double.compare(next,distance)<0){nearest=candidate;distance=next;}
        }
        return nearest;
    }
    public static boolean enemy(ServerPlayer p,LivingEntity e){return e!=p&&e.isAlive()&&!e.isSpectator()&&!p.isAlliedTo(e)&&(!(e instanceof Player other)||p.canHarmPlayer(other));}
    public static boolean visible(ServerPlayer p,Vec3 from,Vec3 to){return p.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS&&BarricadeEntity.trace(p.level(),from,to)==null;}
    public static LivingEntity strike(ServerPlayer p,double reach,float damage){
        return strike(p,reach,damage,true);
    }
    public interface ContactObserver {void actual(LivingEntity target,Vec3 actualContactPoint,boolean damageAccepted);}
    public static LivingEntity strike(ServerPlayer p,double reach,float damage,boolean powered){return strike(p,reach,damage,powered,null);}
    public static LivingEntity strike(ServerPlayer p,double reach,float damage,boolean powered,ContactObserver observer){
        return strike(p, p.getLookAngle(), reach, damage, powered, observer);
    }
    static LivingEntity strike(ServerPlayer p,Vec3 direction,double reach,float damage,boolean powered,ContactObserver observer){
        if(p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.SUPER_ACTIVE.get())==0)reach=ArcPassives.reach(p,reach);
        Vec3 actualContactPoint=null;
        Vec3 from=p.getEyePosition(),to=from.add(direction.scale(reach));LivingEntity best=null;double closest=reach*reach;
        for(var e:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(from,to).inflate(.35),x->enemy(p,x))){
            var box=e.getBoundingBox().inflate(.2);var hit=box.contains(from)?Optional.of(from):box.clip(from,to);
            if(hit.isPresent()&&from.distanceToSqr(hit.get())<closest&&visible(p,from,hit.get())){closest=from.distanceToSqr(hit.get());best=e;actualContactPoint=hit.get();}
        }
        if(best!=null){boolean applied=com.atlanticpho.destiny2mod.armor.ArmorEffects.hurt(p,best,com.atlanticpho.destiny2mod.armor.ArmorEffects.meleeKind(p),damage,p.damageSources().playerAttack(p),powered);if(applied)best.knockback(.35,-direction.x,-direction.z);if(observer!=null)observer.actual(best,actualContactPoint,applied);}
        return best;
    }
    /** One authoritative blind clock, including mobs already tracking a victim. */
    public static void blind(LivingEntity target,int ticks){
        if(!target.isAlive())return;
        var key=com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARC_BLIND.get();
        target.setData(key,Math.max(ticks,target.getData(key)));
        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS,ticks,0,false,false,true));
        if(target instanceof net.minecraft.world.entity.Mob mob){mob.setTarget(null);mob.getNavigation().stop();}
    }
    public static void blast(ServerPlayer p,Vec3 center,double radius,float damage){blast(p,center,radius,damage,null);}
    public static void blast(ServerPlayer p,Vec3 center,double radius,float damage,ContactObserver observer){
        for(var e:p.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,2*radius,2*radius,2*radius),x->enemy(p,x)))
            if(e.getBoundingBox().getCenter().distanceTo(center)<=radius&&visible(p,center,e.getBoundingBox().getCenter())){
                boolean applied=com.atlanticpho.destiny2mod.armor.ArmorEffects.hurt(p,e,com.atlanticpho.destiny2mod.armor.ArmorEffects.meleeKind(p),damage,p.damageSources().playerAttack(p));
                if(observer!=null)observer.actual(e,e.getBoundingBox().getCenter(),applied);
            if(applied)blind(e,ArcAbilityRules.BLIND_TICKS);
            }
    }
    private MeleeCombat(){}
}
