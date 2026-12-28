package com.atlanticpho.destiny2mod.combat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import java.util.function.Predicate;

/** Swept target tolerance with a second visibility check against the real target box. */
public final class GrenadeCollision {
    public static final float DEFAULT_RADIUS=.30f;
    private GrenadeCollision(){}

    public static EntityHitResult trace(net.minecraft.world.entity.projectile.Projectile source,Vec3 start,Vec3 end,float radius,Predicate<Entity> predicate){
        Entity nearest=null;Vec3 contact=null;double nearestDistance=Double.POSITIVE_INFINITY;
        var barrier=com.atlanticpho.destiny2mod.ability.BarricadeEntity.trace(source.level(),start,end);
        if(barrier!=null){
            nearestDistance=start.distanceToSqr(barrier.getLocation());
            end=barrier.getLocation();
        }
        for(var target:source.level().getEntities(source,new AABB(start,end).inflate(radius),predicate)) {
            if(target instanceof com.atlanticpho.destiny2mod.ability.BarricadeEntity)continue;
            var box=target.getBoundingBox();var expanded=box.inflate(radius);
            Vec3 point=expanded.contains(start)?start:expanded.clip(start,end).orElse(null);
            if(point==null)continue;
            double distance=start.distanceToSqr(point);
            if(distance>=nearestDistance)continue;
            var actual=new Vec3(Math.clamp(point.x,box.minX,box.maxX),Math.clamp(point.y,box.minY,box.maxY),Math.clamp(point.z,box.minZ,box.maxZ));
            // An enlarged target box can protrude in front of a thin wall. It is
            // not a hit unless the real body can be reached from the contact point.
            if(source.level().clip(new ClipContext(point,actual,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,source)).getType()!=HitResult.Type.MISS)continue;
            if(com.atlanticpho.destiny2mod.ability.BarricadeEntity.trace(source.level(),point,actual)!=null)continue;
            nearest=target;contact=point;nearestDistance=distance;
        }
        return nearest==null?barrier:new EntityHitResult(nearest,contact);
    }
}
