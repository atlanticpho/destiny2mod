package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.ability.BarricadeEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** Shared camera targeting and barrel obstruction checks for gun ammunition. */
public final class WeaponShotGeometry {
    private WeaponShotGeometry() {}
    public static final class FieldHit extends EntityHitResult {
        public FieldHit(com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity bearer,Vec3 point){super(bearer,point);}
        public void absorb(LivingEntity shooter,float amount){
            ((com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity)getEntity()).blockShot(amount,shooter,getLocation());
        }
    }

    /** One actual discharge owns its weapon-derived targeting inputs. Pellet
     * rays and muzzle clearance share them without a global or timed cache. */
    // MC projects assist onto its ordinary collision margin. Beyond the
    // selected range the projected margin decays continuously with distance.
    public record Query(LivingEntity shooter,double ordinaryMargin,double assistRange) {
        public Query(LivingEntity shooter,double ordinaryMargin){this(shooter,ordinaryMargin,Double.POSITIVE_INFINITY);}
        public double marginAt(double distance){
            return distance<=assistRange?ordinaryMargin:ordinaryMargin*assistRange/distance;
        }
    }
    public static double assistRange(net.minecraft.world.item.ItemStack gun){
        if(com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(gun)==null)return Double.POSITIVE_INFINITY;
        double range=com.atlanticpho.destiny2mod.item.GunDataAccess.effectiveRange(gun);
        return range>0?range*com.atlanticpho.destiny2mod.perk.SharedPerkEffects.aimAssistFalloff(gun):Double.POSITIVE_INFINITY;
    }
    public static Query query(LivingEntity shooter){
        var weapon=shooter.getMainHandItem();
        double assist=com.atlanticpho.destiny2mod.perk.NativePerkStats.ratio(weapon,"aim_assist");
        assist*=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.aimAssistCone(weapon);
        return new Query(shooter,.3*Math.clamp(assist,.25,2),assistRange(weapon));
    }

    public static HitResult trace(LivingEntity shooter, Vec3 from, Vec3 to) {
        return trace(shooter,from,to,java.util.Set.of());
    }
    public static HitResult trace(LivingEntity shooter, Vec3 from, Vec3 to,java.util.Set<Integer> excluded) {
        return trace(query(shooter),from,to,excluded);
    }
    public static HitResult trace(Query query,Vec3 from,Vec3 to){return trace(query,from,to,java.util.Set.of());}
    public static HitResult trace(Query query,Vec3 from,Vec3 to,java.util.Set<Integer> excluded){
        var shooter=query.shooter();
        var level=shooter.level();
        HitResult nearest=level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,shooter));
        Vec3 end=nearest.getType()==HitResult.Type.MISS?to:nearest.getLocation();
        var barrier=BarricadeEntity.trace(level,from,end);
        if(barrier!=null){nearest=barrier;end=barrier.getLocation();}
        double distance=from.distanceToSqr(end);
        net.minecraft.world.entity.Entity selected=null;Vec3 contact=null;
        com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity field=null;
        // Walker animated hit parts can extend beyond its locomotion bounding box.
        var rayBox=new AABB(from,end);
        var ordinaryBox=rayBox.inflate(query.ordinaryMargin());
        for(var entity:level.getEntities(shooter,rayBox.inflate(16),
                e->(e instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity
                        ||e instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity cabal&&cabal.field()!=null
                        ||e instanceof com.atlanticpho.destiny2mod.entity.DivinityCageEntity
                        ||ordinaryBox.intersects(e.getBoundingBox())&&(e instanceof LivingEntity||e instanceof com.atlanticpho.destiny2mod.entity.StasisCrystalEntity))
                    &&e.isAlive()&&!e.isSpectator()&&e.canBeHitByProjectile()&&!excluded.contains(e.getId())
                    &&(!(e instanceof com.atlanticpho.destiny2mod.entity.DivinityCageEntity cage)||!excluded.contains(cage.targetId())))) {
            // Inflating a caged host can put its assisted body in front of the
            // real sphere at the rim. Keep Walker's precise animated parts,
            // while a shared weakpoint competes with the actual host volume.
            if(entity instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity c&&c.field()!=null){
                double t=c.field().clip(c,from,end);
                if(t>=0){
                    var point=from.lerp(end,t);
                    double d=from.distanceToSqr(point);
                    if(d<distance){
                        field=c;contact=point;distance=d;
                    }
                    continue;
                }
            }
            java.util.Optional<Vec3> hit;
            if(entity instanceof com.atlanticpho.destiny2mod.entity.DivinityCageEntity cage){
                hit=clipSphere(from,end,cage.center(),cage.radius());
            }else{
                double margin=0;
                if(barrier==null&&!(entity instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity)){
                    margin=query.marginAt(from.distanceTo(entity.getBoundingBox().getCenter()));
                    if(margin!=0&&entity instanceof LivingEntity living&&SourceDivinityCombat.active(living))margin=0;
                }
                hit=WalkerCombatHits.clip(entity,from,end,margin);
            }
            if(hit.isPresent()){
                double candidate=from.distanceToSqr(hit.get());
                if(candidate<distance){field=null;selected=entity;contact=hit.get();distance=candidate;}
            }
        }
        if(field!=null)return new FieldHit(field,contact);
        return selected==null?nearest:new EntityHitResult(selected,contact);
    }

    /** Actual shared weakpoint volume, not an enlarged target AABB or a fake
     * head location. The caller has already truncated the ray at solid cover. */
    public static java.util.Optional<Vec3> clipSphere(Vec3 from,Vec3 to,Vec3 center,double radius){
        var offset=from.subtract(center);double c=offset.lengthSqr()-radius*radius;
        if(c<=0)return java.util.Optional.of(from);
        var ray=to.subtract(from);double a=ray.lengthSqr();if(a<1e-15)return java.util.Optional.empty();
        double b=offset.dot(ray),discriminant=b*b-a*c;if(discriminant<0)return java.util.Optional.empty();
        double t=(-b-Math.sqrt(discriminant))/a;
        return t>=0&&t<=1?java.util.Optional.of(from.add(ray.scale(t))):java.util.Optional.empty();
    }

    /** Camera chooses the point, while collision and damage start at the barrel. */
    public static Vec3 direction(LivingEntity shooter,Vec3 muzzle,Vec3 forward,double range) {
        return direction(query(shooter),muzzle,forward,range);
    }
    public static Vec3 direction(Query query,Vec3 muzzle,Vec3 forward,double range){
        var shooter=query.shooter();
        var ray=NativeThirdPersonAim.ray(shooter,forward,range);
        var hit=trace(query,ray.origin(),ray.end());
        return ProjectileMuzzle.direction(muzzle,hit.getType()==HitResult.Type.MISS?ray.end():hit.getLocation(),ray.direction());
    }
}
