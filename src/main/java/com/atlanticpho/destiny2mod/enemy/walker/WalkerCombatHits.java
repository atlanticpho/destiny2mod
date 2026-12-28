package com.atlanticpho.destiny2mod.enemy.walker;

import java.util.Optional;
import javax.annotation.Nullable;
import com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerHitGeometry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Explicit direct-impact routing. No global/thread state can leak into Sunshot splash damage. */
public final class WalkerCombatHits {
    public static Optional<WalkerHitGeometry.Hit> trace(FallenWalkerEntity walker,Vec3 from,Vec3 to) {
        return WalkerHitGeometry.intersect(walker.getCombatAI().worldPose(),from,to,walker.getBrokenLegMask(),walker.isCoreExposed());
    }
    public static Optional<Vec3> clip(Entity target,Vec3 from,Vec3 to,double ordinaryMargin) {
        if(target instanceof FallenWalkerEntity walker)return trace(walker,from,to).map(WalkerHitGeometry.Hit::point);
        return target.getBoundingBox().inflate(ordinaryMargin).clip(from,to);
    }
    public static boolean precision(LivingEntity target,Vec3 point,@Nullable WalkerHitGeometry.Hit walkerHit) {
        if(target instanceof FallenWalkerEntity walker)
            return walkerHit!=null && walkerHit.zone()==WalkerHitGeometry.Zone.CORE && walker.isCoreExposed();
        return point!=null && point.y>=target.getY()+target.getBbHeight()*.7;
    }
    public static boolean hurt(LivingEntity target,DamageSource source,float amount,@Nullable WalkerHitGeometry.Hit hit) {
        // Independent rounds bypass vanilla cooldown only for the attempted hit.
        int previous=target.invulnerableTime;
        target.invulnerableTime=0;
        boolean accepted=false;
        try {
            accepted=target instanceof FallenWalkerEntity walker && hit!=null
                ?walker.hurtGeometry(hit,source,amount):target.hurt(source,amount);
            return accepted;
        } finally {
            if(!accepted&&target.invulnerableTime==0)target.invulnerableTime=previous;
        }
    }
    private WalkerCombatHits(){}
}
