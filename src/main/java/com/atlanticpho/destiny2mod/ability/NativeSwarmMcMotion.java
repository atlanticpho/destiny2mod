package com.atlanticpho.destiny2mod.ability;

import net.minecraft.world.phys.Vec3;

/** C30451's selected external-motion arithmetic with MC actor/clock inputs.
 * Target selection is NativeSwarmTargeting; MC supplies actor samples, contact
 * frame, source units per block and the20Hz host step. */
public final class NativeSwarmMcMotion {
    public static final float SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
    private float age,activeSeconds,strength;
    public float activeSeconds(){return activeSeconds;}
    public float strength(){return strength;}

    public Vec3 step(Vec3 position,Vec3 velocity,Vec3 launchAxis,Vec3 target,long gameTick) {
        final float dt=1f/20,unitsPerTick=SOURCE_UNITS_PER_BLOCK*20;
        // B7CA0: an unacquired mode3 with active160==0 keeps its existing
        // launch motion. It does not pin the actor to a hover/home point.
        if(target==null&&activeSeconds==0){age+=dt;return velocity;}
        float distance=target==null?0:(float)target.distanceTo(position)*SOURCE_UNITS_PER_BLOCK;
        strength=NativeSwarmSourceMotion.distance(distance)*NativeSwarmSourceMotion.age(age)
            *NativeSwarmSourceMotion.clock(NativeSolarChildSteering.periodicSeconds(gameTick*33660L));
        Vec3 sourceVelocity=velocity.scale(unitsPerTick);
        float speed=(float)sourceVelocity.length();
        float wanted=Math.abs(NativeSwarmSourceMotion.speed(activeSeconds));
        float change=Math.clamp((wanted-speed)*strength,-NativeSwarmSourceMotion.MAX_SPEED_CHANGE,NativeSwarmSourceMotion.MAX_SPEED_CHANGE);
        if(speed>.1f)sourceVelocity=sourceVelocity.scale((speed+change)/speed);
        else if(target!=null)sourceVelocity=sourceVelocity.add(target.subtract(position).normalize().scale(change));
        if(target!=null){
            Vec3 desired=target.subtract(position).normalize(),heading=sourceVelocity.normalize();
            double dot=Math.clamp(heading.dot(desired),-1,1);
            Vec3 axis=heading.cross(desired);
            // B9B40 uses a perpendicular fallback for parallel/opposite input;
            // def48 bit1 is set for this source, so targets behind may turn.
            if(axis.lengthSqr()<1e-8){axis=desired.cross(new Vec3(-desired.z,0,desired.x));if(axis.lengthSqr()<1e-8)axis=desired.cross(new Vec3(1,0,0));}
            if(sourceVelocity.lengthSqr()>1e-8&&axis.lengthSqr()>1e-8){
                axis=axis.normalize();
                float angle=Math.min((float)Math.acos(dot),NativeSwarmSourceMotion.TURN_RADIANS_PER_SECOND*strength*dt);
                float cos=(float)Math.cos(angle),sin=(float)Math.sin(angle);
                sourceVelocity=axis.scale((1f-cos)*axis.dot(sourceVelocity)).add(sourceVelocity.scale(cos)).add(axis.cross(sourceVelocity).scale(sin));
            }
        }
        // B7CA0 B8365 and BA7B0 BB01D accumulate the actual step after
        // evaluating speed(active160); this value is also the EDF46392 getter.
        activeSeconds+=dt;age+=dt;
        return sourceVelocity.scale(1/unitsPerTick);
    }
}
