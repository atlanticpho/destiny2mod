package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorEffects;
import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** Default C2FADB/FAB1 contact and C3D664 Work0 own damage delivery.
 * MC health/recipient/occlusion policies do not establish native actor kinds,
 * 3F70 health conversion, or the unresolved 9D6F1C04 live scale producer. */
public final class NativeHammerOfSolDamage {
    public static final long INVENTORY_HASH=2747500761L;
    public static final double REGION_RADIUS_SOURCE=3.299999952316284;
    /** Explicit basic MC input, not a proven native8768 runtime value. */
    public static final double MC_BASE_QUERY_SCALE=1.0;
    public static final double REGION_RADIUS_BLOCKS=NativeSkillMetric.blocks(REGION_RADIUS_SOURCE*MC_BASE_QUERY_SCALE);
    /** Preserve the pre-existing roaming-super secondary health budget. */
    public static final float MC_REGION_HEALTH_FACTOR=.35F;
    public enum Kind {
        DIRECT(0x80C2FAB1,-1,0x80C2FAAF), REGION(0x80C3D664,0,0x80C36DC8),
        FRAGMENT_DIRECT(0x80C310C3,-1,0x80C304BF);
        public final int source,work,component;
        Kind(int source,int work,int component){this.source=source;this.work=work;this.component=component;}
    }
    public record Event(Kind kind,long cast,long tick,int projectile) {
        public long inventoryHash(){return INVENTORY_HASH;}
        public int source(){return kind.source;}
        public int work(){return kind.work;}
        public int component(){return kind.component;}
    }
    public record Attempt(int target,int directTarget,Event event,double distanceSource,float weight,
            boolean visible,float amount,float before,float after,boolean accepted){}
    private record Pending(Entity target,Kind kind,double distanceSource,float weight,boolean visible,float amount){}
    private static final Set<GuardianSkillProjectileEntity> CONTACTED=Collections.newSetFromMap(new WeakHashMap<>());

    public static float weight(double normalizedDistance){
        if(!Double.isFinite(normalizedDistance))throw new IllegalArgumentException("Finite source radial input required");
        return NativeHammerOfSolDamageCurves.sample((float)normalizedDistance,0).x();
    }
    /** Called by the real server collision before generic super_child delivery.
     * The caller owns the actual contact/remove lifecycle and transport packet. */
    public static void impact(GuardianSkillProjectileEntity projectile,Entity direct,Vec3 point,Vec3 normal){
        if(projectile.inventoryHash()!=INVENTORY_HASH||!projectile.payload().kind().equals("super_child")
                ||!(projectile.getOwner() instanceof ServerPlayer owner)||projectile.castIdentity()<=0
                ||owner.level()!=projectile.level()||!owner.isAlive()||owner.isRemoved()||owner.hasDisconnected())return;
        if(!finite(point)||!finite(normal))throw new IllegalArgumentException("Actual finite Hammer of Sol collision required");
        if(!CONTACTED.add(projectile))return;
        var profile=Objects.requireNonNull(NativeRoamingSupers.profile(INVENTORY_HASH));
        // One point per actual Hammer collision, even for a terrain impact.
        SolarPassives.spot(owner,point);
        // profile.damage is an explicit MC health maximum (currently16), not
        // source3F70's authored5/270. Do not take the old generic splash radius.
        float directHealth=profile.damage(),regionHealth=directHealth*MC_REGION_HEALTH_FACTOR;
        var pending=new ArrayList<Pending>();
        if(direct instanceof LivingEntity living&&MeleeCombat.enemy(owner,living)
                ||direct instanceof BarricadeEntity wall&&wall.isAlive())
            pending.add(new Pending(direct,Kind.DIRECT,0,1,true,directHealth));
        Vec3 from=point.add(normal.scale(.08));
        var query=AABB.ofSize(point,2.0*REGION_RADIUS_BLOCKS,2.0*REGION_RADIUS_BLOCKS,2.0*REGION_RADIUS_BLOCKS);
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,query,t->t!=direct&&MeleeCombat.enemy(owner,t))){
            double distance=Math.sqrt(target.getBoundingBox().distanceToSqr(point));
            if(distance<=REGION_RADIUS_BLOCKS)pending.add(new Pending(target,Kind.REGION,
                distance*NativeSkillMetric.SOURCE_UNITS_PER_BLOCK,weight(distance/REGION_RADIUS_BLOCKS),
                visible(owner,from,target.getBoundingBox().getCenter(),null),regionHealth));
        }
        // Existing MC construct admission remains owner/team-independent.
        // Its exact stable source geometry is used where actually bound.
        for(var wall:owner.level().getEntitiesOfClass(BarricadeEntity.class,query,t->t!=direct&&t.isAlive())){
            Vec3 closest=closestPoint(wall,point);double distance=closest.distanceTo(point);
            if(distance<=REGION_RADIUS_BLOCKS)pending.add(new Pending(wall,Kind.REGION,
                distance*NativeSkillMetric.SOURCE_UNITS_PER_BLOCK,weight(distance/REGION_RADIUS_BLOCKS),
                visible(owner,from,closest,wall),regionHealth));
        }
        // Snapshot every LOS before DIRECT can destroy the struck pane or a
        // region hit can change another recipient's occlusion this event.
        long tick=owner.level().getGameTime();
        for(var row:pending){
            var event=new Event(row.kind,projectile.castIdentity(),tick,projectile.getId());
            float amount=row.amount*row.weight;boolean accepted=false;
            if(row.target instanceof LivingEntity target){

                if(row.visible&&row.weight>0&&Float.isFinite(amount)&&amount>0){
                    accepted=SkillElementCombat.hurt(owner,target,ArmorStat.SUPER,GuardianElement.SOLAR,amount,projectile,event);
                    if(accepted)SkillElementCombat.apply(owner,target,projectile.payload(),point);
                }

            }else if(row.target instanceof BarricadeEntity wall){

                if(row.visible&&row.weight>0&&Float.isFinite(amount)&&amount>0)
                    wall.hurt(new ArmorEffects.AbilityDamageSource(owner.damageSources().indirectMagic(projectile,owner),ArmorStat.SUPER,true,event),amount);

            }else throw new IllegalStateException("Unbound Hammer of Sol MC recipient");

        }

    }
    private static boolean finite(Vec3 p){return p!=null&&Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z);}
    private static Vec3 closestPoint(BarricadeEntity wall,Vec3 point){
        if(wall.nativeStableGeometryEnabled())return NativeBarricadeGeometry.closestPoint(
            wall.rally()?NativeBarricadeGeometry.RALLY:NativeBarricadeGeometry.TOWER,wall.position(),wall.getYRot(),point);
        var b=wall.getBoundingBox();return new Vec3(Math.clamp(point.x,b.minX,b.maxX),Math.clamp(point.y,b.minY,b.maxY),Math.clamp(point.z,b.minZ,b.maxZ));
    }
    private static boolean visible(ServerPlayer owner,Vec3 from,Vec3 to,BarricadeEntity recipient){
        if(owner.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner)).getType()!=HitResult.Type.MISS)return false;
        for(var wall:owner.level().getEntitiesOfClass(BarricadeEntity.class,new AABB(from,to).inflate(.001),Entity::isAlive))
            if(wall!=recipient&&wall.clip(from,to).isPresent())return false;
        return true;
    }
    private NativeHammerOfSolDamage(){}
}
