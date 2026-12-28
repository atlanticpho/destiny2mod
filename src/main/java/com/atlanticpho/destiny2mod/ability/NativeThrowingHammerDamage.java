package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorEffects;
import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** Throwing Hammer's own C38B8D contact and C38BCE terminal damage identities.
 * Health7 and MC living/construct recipient selection remain MC adapters. */
public final class NativeThrowingHammerDamage {
    public enum Kind {
        CONTACT(0x80C38B8F,-1,0x80C38B8D), TERMINAL(0x80C34299,7,0x80C38BCE);
        public final int source,work,component;
        Kind(int source,int work,int component){this.source=source;this.work=work;this.component=component;}
    }
    public record Event(Kind kind,long cast,long tick){}
    public record Seen(int target,Event event,float before,float after,float weight,boolean accepted){}

    public static Event contact(long cast,long tick){return new Event(Kind.CONTACT,cast,tick);}
    public static final double TERMINAL_RADIUS_BLOCKS=NativeSkillMetric.blocks(5.0); // C34299 Work7 9138 radius5 source units.
    public static void terminal(ServerPlayer owner,long cast,Vec3 point,Vec3 normal,Entity direct){
        var profile=Objects.requireNonNull(NativeMeleeGameplay.profile(852252789L));
        float health=profile.payload().directDamage(); // Existing explicit MC maximum, not a source3F70 HP conversion.
        double radius=TERMINAL_RADIUS_BLOCKS;var event=new Event(Kind.TERMINAL,cast,owner.level().getGameTime());
        record Pending(Entity target,float weight,Vec3 point){}
        var pending=new ArrayList<Pending>();var bounds=AABB.ofSize(point,2.0*radius,2.0*radius,2.0*radius);Vec3 from=point.add(normal.scale(.08));double minX=bounds.minX,minY=bounds.minY,minZ=bounds.minZ,maxX=bounds.maxX,maxY=bounds.maxY,maxZ=bounds.maxZ;
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,bounds,t->MeleeCombat.enemy(owner,t))){
            double distance=Math.sqrt(target.getBoundingBox().distanceToSqr(point));
            if(distance<=radius){
                Vec3 center=target.getBoundingBox().getCenter();
                minX=Math.min(minX,Math.min(from.x,center.x));minY=Math.min(minY,Math.min(from.y,center.y));minZ=Math.min(minZ,Math.min(from.z,center.z));
                maxX=Math.max(maxX,Math.max(from.x,center.x));maxY=Math.max(maxY,Math.max(from.y,center.y));maxZ=Math.max(maxZ,Math.max(from.z,center.z));
                pending.add(new Pending(target,weight(distance/radius),center));
            }
        }
        var walls=owner.level().getEntitiesOfClass(BarricadeEntity.class,new AABB(minX-.001,minY-.001,minZ-.001,maxX+.001,maxY+.001,maxZ+.001),Entity::isAlive);
        for(var wall:walls){
            if(!wall.getBoundingBox().intersects(bounds))continue;
            var closest=closestPoint(wall,point);double distance=closest.distanceTo(point);
            if(distance<=radius)pending.add(new Pending(wall,weight(distance/radius),closest));
        }
        // Resolve occlusion before health changes can remove an intervening pane.
        pending.removeIf(hit->!Float.isFinite(hit.weight)||hit.weight<=0||!visible(owner,from,hit.point,hit.target,walls));
        for(var hit:pending){
            if(hit.target instanceof LivingEntity target)SkillElementCombat.hurt(owner,target,ArmorStat.MELEE,GuardianElement.SOLAR,health*hit.weight,direct,event);
            else if(hit.target instanceof BarricadeEntity wall)wall.hurt(new ArmorEffects.AbilityDamageSource(owner.damageSources().indirectMagic(direct,owner),ArmorStat.MELEE,true,event),health*hit.weight);
            else throw new IllegalStateException("Unbound Hammer recipient");

        }
    }
    public static float weight(double normalizedDistance){return NativeThrowingHammerDamageCurves.sample("terminal",(float)normalizedDistance,0).x();}
    private static Vec3 closestPoint(BarricadeEntity wall,Vec3 point){
        if(wall.nativeStableGeometryEnabled())
            return NativeBarricadeGeometry.closestPoint(wall.rally()?NativeBarricadeGeometry.RALLY:NativeBarricadeGeometry.TOWER,wall.position(),wall.getYRot(),point);
        var b=wall.getBoundingBox();return new Vec3(Math.clamp(point.x,b.minX,b.maxX),Math.clamp(point.y,b.minY,b.maxY),Math.clamp(point.z,b.minZ,b.maxZ));
    }
    private static boolean visible(ServerPlayer owner,Vec3 from,Vec3 to,Entity recipient,List<BarricadeEntity> walls){
        if(owner.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner)).getType()!=HitResult.Type.MISS)return false;
        for(var wall:walls)if(wall!=recipient&&wall.clip(from,to).isPresent())return false;
        return true;
    }
    private NativeThrowingHammerDamage(){}
}
