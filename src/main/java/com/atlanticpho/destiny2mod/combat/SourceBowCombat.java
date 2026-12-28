package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/** Intrinsic behavior is selected by perk, never by the appearance/weapon name.
 * Arrow fan and steering are MC adapters until the native physics consumer is decoded. */
public final class SourceBowCombat {
    private SourceBowCombat(){}
    public static int arrows(ItemStack stack,boolean aimed){
        if(SourceBowProfile.of(stack)==null)return 1;
        return SharedPerkEffects.has(stack,"",1573888036L)
            ||!aimed&&SharedPerkEffects.has(stack,"",3239299468L)?3:1;
    }
    public static Vec3 direction(Vec3 forward,int index,int count,SourceBowProfile profile,boolean aimed){
        if(profile==null||count<=1||aimed)return forward;
        return forward.yRot((float)Math.toRadians((index-(count-1)/2.0)*profile.fanDegrees));
    }
    public static List<LivingEntity> targets(ServerPlayer player,ItemStack stack,SourceBowProfile profile,boolean aimed,double flightDistance){
        if(profile==null||aimed||!SharedPerkEffects.has(stack,"",3239299468L))return List.of();
        // Tracking cannot acquire an actor outside this shot's flight envelope.
        double range=Math.min(profile.trackingRange,flightDistance);
        if(!(range>0)||!Double.isFinite(range))return List.of();
        Vec3 eye=player.getEyePosition(),look=player.getLookAngle();
        double cone=Math.cos(Math.toRadians(profile.trackingConeDegrees));
        record Candidate(LivingEntity entity,double angle,double distance){}
        var order=java.util.Comparator.comparingDouble(Candidate::angle).thenComparingDouble(Candidate::distance)
                .thenComparingInt(c->c.entity().getId());
        var best=new java.util.ArrayList<Candidate>(3);
        for(var target:player.serverLevel().getEntitiesOfClass(LivingEntity.class,player.getBoundingBox().inflate(range),
                e->(SourceRocketTracking.combatant(e)||e instanceof Player)&&StasisCrystalCombat.canAffect(player,e))){
            var offset=target.getBoundingBox().getCenter().subtract(eye);
            if(offset.lengthSqr()>range*range)continue;
            double angle=offset.normalize().dot(look);
            if(angle<cone)continue;
            var candidate=new Candidate(target,-angle,player.distanceToSqr(target));
            int index=0;
            while(index<best.size()&&order.compare(best.get(index),candidate)<=0)index++;
            if(index>=3||!StasisCrystalCombat.exposed(player.serverLevel(),eye,target,player))continue;
            if(best.size()==3)best.remove(2);
            best.add(index,candidate);
        }
        return best.stream().map(Candidate::entity).toList();
    }
}
