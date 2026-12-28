package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;

/** Source-selected event identities and independent MC combat delivery.
 * MC health values are adapters; shared health/scorch executors do not select
 * another grenade's event, geometry or fuse. */
public final class NativeSolarGrenadeDamage {
    public static double incendiaryRadiusBlocks(){return NativeSkillMetric.blocks((double)Float.intBitsToFloat(0x40F66666));}
    public enum Kind {
        SOLAR_FIELD(2216698406L,0,0,0),
        FUSION(1013086087L,0x80C3CABF,1,0x80C2F963),
        INCENDIARY(2581086849L,0x80C378C2,0,0x80A5BA34),
        TRIPMINE(2946990961L,0x80C38F73,-1,0x80C2E137), // Work2/3 recipient-kind mapping unresolved for MC actors.
        FIREBOLT(2202441959L,0x80C2FD01,-1,0x80C2FCFF,true),
        SWARM(3199702642L,0x80C3B0F0,16,0x80C3111A),
        THERMITE(3969294337L,0x80C394D3,1,0x80C2EF4B);
        public final long inventoryHash;public final int sequence,controller,work,component;
        Kind(long hash,int sequence,int work,int component){this(hash,sequence,work,component,false);}
        Kind(long hash,int source,int work,int component,boolean terminal){inventoryHash=hash;sequence=terminal?0:source;controller=terminal?source:0;this.work=work;this.component=component;}
    }
    /** Zero source IDs mean unresolved provenance, never a supplied runtime input. */
    public record Event(Kind kind,long cast,long tick){}
    private static final Kind[] KINDS=Kind.values();
    public static Kind kind(long hash){for(var value:KINDS)if(value.inventoryHash==hash)return value;return null;}
    public static boolean hit(ServerPlayer owner,LivingEntity target,long hash,long cast,float damage,Entity direct){
        var kind=Objects.requireNonNull(kind(hash),"Healing/unknown grenade cannot emit solar damage");
        return SkillElementCombat.hurt(owner,target,ArmorStat.GRENADE,GuardianElement.SOLAR,damage,direct,new Event(kind,cast,owner.level().getGameTime()));
    }
    private static boolean visible(ServerPlayer owner,Vec3 point,Vec3 normal,LivingEntity target){
        return MeleeCombat.visible(owner,point.add(normal.scale(.08)),target.getBoundingBox().getCenter());
    }
    private static void apply(ServerPlayer owner,LivingEntity target,NativeGrenadeGameplay.Profile profile,long cast,float weight,Entity direct){
        if(weight<=0)return;
        if(hit(owner,target,profile.inventoryHash(),cast,profile.damage()*weight,direct)&&profile.scorchStacks()>0)
            SkillElementCombat.scorch(owner,target,profile.scorchStacks(),ArmorStat.GRENADE);
    }
    public static void fusion(ServerPlayer owner,NativeGrenadeGameplay.Profile profile,long cast,Vec3 point,Vec3 normal,Entity direct){
        if(profile.inventoryHash()!=Kind.FUSION.inventoryHash)throw new IllegalArgumentException("Fusion event identity required");
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(point,2.0*profile.radius(),2.0*profile.radius(),2.0*profile.radius()),t->MeleeCombat.enemy(owner,t)))
            if(target.getBoundingBox().distanceToSqr(point)<=profile.radius()*profile.radius()&&visible(owner,point,normal,target)){
                double distance=Math.sqrt(target.getBoundingBox().distanceToSqr(point));
                apply(owner,target,profile,cast,NativeSolarGrenadeDamageCurves.sample("fusion",(float)(distance/profile.radius()),0).x(),direct);
            }
        NativeSolarGrenadeConstructDamage.fusion(owner,profile,cast,point,normal,direct);
    }
    public static void incendiary(ServerPlayer owner,NativeGrenadeGameplay.Profile profile,long cast,Vec3 point,Vec3 normal,Entity direct){
        if(profile.inventoryHash()!=Kind.INCENDIARY.inventoryHash)throw new IllegalArgumentException("Incendiary event identity required");
        // C378C2 Work0: 9138 radius7.7 source units, shared character metric.
        double radius=incendiaryRadiusBlocks();
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(point,2.0*radius,2.0*radius,2.0*radius),t->MeleeCombat.enemy(owner,t))){
            double distance=Math.sqrt(target.getBoundingBox().distanceToSqr(point));
            if(distance<=radius&&visible(owner,point,normal,target))apply(owner,target,profile,cast,NativeSolarGrenadeDamageCurves.sample("incendiary",(float)(distance/radius),0).x(),direct);
        }
        NativeSolarGrenadeConstructDamage.incendiary(owner,profile,cast,point,normal,direct);
    }
    public static void tripmine(ServerPlayer owner,NativeGrenadeGameplay.Profile profile,long cast,Vec3 point,Vec3 normal,Entity direct){
        if(profile.inventoryHash()!=Kind.TRIPMINE.inventoryHash)throw new IllegalArgumentException("Tripmine event identity required");
        Vec3 queryOrigin=point.add(normal.scale(-.5/NativeTripmineMcTrigger.SOURCE_UNITS_PER_BLOCK)); // source Work29+70
        var volume=NativeTripmineMcTrigger.damage(queryOrigin,normal);
        // Native kind40000/B000 and referenced91B0 recipient predicates do not
        // have an original category number on MC actors. Hostile living actors
        // are the explicit MC recipient bridge; never run both branches twice.
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,volume.bounds(),t->MeleeCombat.enemy(owner,t)))
            if(volume.intersects(target.getBoundingBox())&&visible(owner,point,normal,target)){
                var box=target.getBoundingBox();var closest=new Vec3(Math.clamp(queryOrigin.x,box.minX,box.maxX),Math.clamp(queryOrigin.y,box.minY,box.maxY),Math.clamp(queryOrigin.z,box.minZ,box.maxZ));
                float proximity=tripmineProximity(closest.subtract(queryOrigin).scale(NativeTripmineMcTrigger.SOURCE_UNITS_PER_BLOCK),normal);
                apply(owner,target,profile,cast,NativeSolarGrenadeDamageCurves.sample("tripmine",1-proximity,0).x(),direct);
            }
        NativeSolarGrenadeConstructDamage.tripmine(owner,profile,cast,point,normal,direct,queryOrigin,volume);
    }
    /** 28B0C0 selector4 ->287510. The native mutable tolerance and trig
     * approximation are not recovered from offline zero memory. Java trig
     * and epsilon1e-6 are explicit MC numerical interfaces. */
    public static float tripmineProximity(Vec3 relativeSourcePoint,Vec3 forward){
        var p=NativeTripmineDamageShape.PROXIMITY;
        var delta=relativeSourcePoint.add(forward.scale(p[0]));double distance=delta.length();
        if(distance<1e-6)return 0;
        double cosine=delta.dot(forward)/distance;if(cosine<=1e-6)return 0;
        double near=(p[0]-p[5])/cosine,outerAngle=Math.toRadians(p[2]);
        if(near>distance+1e-6||distance-1e-6>=p[1]||cosine+1e-6<Math.cos(outerAngle))return 0;
        double angle=Math.acos(Math.clamp(cosine,-1,1));
        double angular=1-Math.clamp((angle-Math.toRadians(p[3]))/(outerAngle-Math.toRadians(p[3])),0,1);
        double full=Math.max(p[4]/cosine,near);
        double radial=1-Math.clamp((distance-full)/(p[1]-full),0,1);
        return (float)(angular*radial);
    }
    private NativeSolarGrenadeDamage(){}
}
