package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.ability.BarricadeEntity;
import com.atlanticpho.destiny2mod.ability.MeleeCombat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Shared MC eye anchor/collision bridge for the selected original camera track.
 * The camera selects a target; weapon and skill callers retain their physical
 * launch point, obstruction trace, range and original spread calculation. */
public final class NativeThirdPersonAim {
    public record Ray(Vec3 origin,Vec3 direction,Vec3 end) {}

    /** Client and server use the same eight MC camera probes. This anchor and
     * collision transport are MC adapters, separate from the source track. */
    public static Vec3 cameraOrigin(LivingEntity actor,Vec3 eye,float pitchDegrees,float yawDegrees){
        return cameraOrigin(actor,eye,yawDegrees,adapt(actor,NativeThirdPersonCameraProfile.sample(pitchDegrees)));
    }
    private static NativeThirdPersonCameraProfile.Sample adapt(LivingEntity actor,NativeThirdPersonCameraProfile.Sample source){
        var paid=actor instanceof ServerPlayer player?com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.trackingState(player):null;
        return NativeHunterGoldenCameraProfile.adapt(source,paid==null?0:paid.inventoryHash(),
            actor instanceof ServerPlayer player&&com.atlanticpho.destiny2mod.ability.NativeHunterGoldenActions.aiming(player),actor.getEyeHeight());

    }
    /** Actual client-selected sample or the identical server-paid ADS sample.
     * The existing eight full-offset world probes remain the collision owner. */
    public static Vec3 cameraOrigin(LivingEntity actor,Vec3 eye,float yawDegrees,NativeThirdPersonCameraProfile.Sample sample){
        Vec3 offset=world(sample.forward(),sample.left(),sample.up(),yawDegrees);
        double length=offset.length();if(length<1e-10)return eye;
        Vec3 desired=eye.add(offset);double distance=length;
        for(int probe=0;probe<8;probe++){
            double ox=(probe&1)==0?-.1:.1,oy=(probe&2)==0?-.1:.1,oz=(probe&4)==0?-.1:.1;
            Vec3 from=eye.add(ox,oy,oz);
            var hit=actor.level().clip(new ClipContext(from,desired.add(ox,oy,oz),ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,actor));
            if(hit.getType()!=HitResult.Type.MISS)distance=Math.min(distance,from.distanceTo(hit.getLocation()));
        }
        return eye.add(offset.scale(distance/length));
    }

    /** Actual source orientation, including its pitch interpolation, then the
     * MC yaw basis. The selected CEBA7F track has original zero yaw/roll. */
    public static Vec3 cameraDirection(float pitchDegrees,float yawDegrees){
        var sample=NativeThirdPersonCameraProfile.sample(pitchDegrees);
        return world(sample.directionForward(),sample.directionLeft(),sample.directionUp(),yawDegrees).normalize();
    }

    public static Vec3 rayOrigin(LivingEntity actor){
        Vec3 eye=actor.getEyePosition();
        return NativeThirdPersonView.isShoulder(actor)?cameraOrigin(actor,eye,actor.getXRot(),actor.getYRot()):eye;
    }

    /** Transport the caller's already sampled spread/fan in the same camera
     * basis. First person and FRONT keep their exact prior origin/direction. */
    public static Ray ray(LivingEntity actor,Vec3 forward,double range){
        Vec3 origin=actor.getEyePosition(),direction=forward;
        if(NativeThirdPersonView.isShoulder(actor)){
            float pitch=actor.getXRot(),yaw=actor.getYRot();
            var sample=NativeThirdPersonCameraProfile.sample(pitch);
            origin=cameraOrigin(actor,origin,yaw,adapt(actor,sample));
            direction=rayDirection(pitch,yaw,forward,world(sample.directionForward(),sample.directionLeft(),sample.directionUp(),yaw).normalize());
        }
        return new Ray(origin,direction,origin.add(direction.scale(range)));
    }

    static Vec3 rayDirection(float pitch,float yaw,Vec3 forward){
        return rayDirection(pitch,yaw,forward,cameraDirection(pitch,yaw));
    }
    private static Vec3 rayDirection(float pitch,float yaw,Vec3 forward,Vec3 newForward){
        Vec3 oldForward=Vec3.directionFromRotation(pitch,yaw).normalize(),right=Vec3.directionFromRotation(0,yaw+90).normalize();
        Vec3 oldUp=right.cross(oldForward).normalize(),newUp=right.cross(newForward).normalize();
        return right.scale(forward.dot(right)).add(newUp.scale(forward.dot(oldUp))).add(newForward.scale(forward.dot(oldForward))).normalize();
    }

    /** Skill projectiles retain their existing eye/hand launch adapter. The
     * central sight ray chooses a point before the caller applies its authored
     * fan; this adds no homing, aim-assist inflation or random samples. */
    public static Vec3 skillDirection(ServerPlayer actor,Vec3 launch,Vec3 forward,double range){
        if(!NativeThirdPersonView.isShoulder(actor))return forward;
        var sight=ray(actor,forward,range);
        Vec3 loadedEnd=sight.origin();
        for(double step=.5;step<=range+.001;step+=.5){
            Vec3 next=sight.origin().add(sight.direction().scale(step));
            if(!actor.level().hasChunkAt(BlockPos.containing(next)))break;loadedEnd=next;
        }
        var block=actor.level().clip(new ClipContext(sight.origin(),loadedEnd,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,actor));
        Vec3 target=block.getType()==HitResult.Type.MISS?loadedEnd:block.getLocation();
        var barrier=BarricadeEntity.trace(actor.level(),sight.origin(),target);
        if(barrier!=null)target=barrier.getLocation();
        var entity=ProjectileUtil.getEntityHitResult(actor.level(),actor,sight.origin(),target,new AABB(sight.origin(),target),
            candidate->candidate instanceof LivingEntity living&&MeleeCombat.enemy(actor,living)&&candidate.canBeHitByProjectile(),0);
        if(entity!=null)target=entity.getLocation();
        return ProjectileMuzzle.direction(launch,target,sight.direction());
    }

    private static Vec3 world(double forward,double left,double up,float yawDegrees){
        double yaw=Math.toRadians(yawDegrees),sin=Math.sin(yaw),cos=Math.cos(yaw);
        return new Vec3(-sin*forward+cos*left,up,cos*forward+sin*left);
    }
    private NativeThirdPersonAim(){}
}
