package com.atlanticpho.destiny2mod.ability;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;

/** Shared MC terrain policy for Thermite damage and presentation. C2EFA5's
 * selected2D53 reader955360 advances abs(speed*dt);955D50 accumulates that
 * distance and stops at definition+168. Authored travel and presentation share
 * the common default-eye-height metric; source units are not called metres. */
public final class ThermiteWaveMotion {
    public static final double SOURCE_SPEED=22.5,SOURCE_DISTANCE=22.5;
    public static final double SOURCE_UNITS_PER_BLOCK=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
    public static final double RANGE=NativeSkillMetric.blocks(SOURCE_DISTANCE),MAX_AGE=SOURCE_DISTANCE/SOURCE_SPEED,SPEED=NativeSkillMetric.blocks(SOURCE_SPEED);
    public static final double VISUAL_CLEARANCE=.035/SOURCE_UNITS_PER_BLOCK;
    /**MC combat envelope follows the wider selected C30423 projector's2.5
     * source-unit width. Height is an explicit MC combat policy. Neither is
     * a recovered native combat collider. */
    public static final double DAMAGE_HALF_WIDTH=NativeSkillMetric.blocks(1.25),DAMAGE_HEIGHT=1.4;
    public static final double EXIT_DISTANCE=21.5,EXIT_UP_OFFSET=1;
    public static final double[] SURFACE_DISTANCES={3.5,6.5,9.5,12.5,15.5,18.5};
    public static final int MAX_AGE_TICKS=(int)Math.round(MAX_AGE*20);
    // Rounded source Work16 starts under the chosen fixed60Hz MC clock.
    public static final int[] START_TICKS={3,31,62,93};
    public static AABB damageBounds(Vec3 from,Vec3 to) {
        return new AABB(from,to).inflate(DAMAGE_HALF_WIDTH,0,DAMAGE_HALF_WIDTH).expandTowards(0,DAMAGE_HEIGHT,0);
    }
    /**Swept horizontal strip versus actual target box. The world-axis broad
     * phase alone over-hits the sides of diagonal waves. */
    public static boolean intersectsDamage(Vec3 from,Vec3 to,AABB target) {
        return new Strip(from,to).intersects(target);
    }
    static final class Strip {
        final AABB bounds;
        final Vec3 forward,side,center;
        final double halfLength;
        Strip(Vec3 from,Vec3 to){
            bounds=damageBounds(from,to);
            var span=to.subtract(from);
            forward=span.multiply(1,0,1).normalize();
            side=new Vec3(-forward.z,0,forward.x);
            center=from.add(to).scale(.5);
            halfLength=span.horizontalDistance()*.5;
        }
        boolean intersects(AABB target){
            if(!bounds.intersects(target))return false;
            if(forward.lengthSqr()<1e-9)return true;
            var delta=target.getCenter().subtract(center);
            double hx=target.getXsize()*.5,hz=target.getZsize()*.5;
            return Math.abs(delta.dot(side))<=DAMAGE_HALF_WIDTH+Math.abs(side.x)*hx+Math.abs(side.z)*hz
                &&Math.abs(delta.dot(forward))<=halfLength+Math.abs(forward.x)*hx+Math.abs(forward.z)*hz;
        }
    }
    public static Vec3 step(Level level,Entity owner,Vec3 from,Vec3 heading,double seconds) {
        Vec3 next=from.add(heading.multiply(1,0,1).normalize().scale(SPEED*seconds));
        if(!level.hasChunkAt(net.minecraft.core.BlockPos.containing(next)))return null;
        var ground=level.clip(new ClipContext(next.add(0,1.05,0),next.add(0,-1.25,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));
        if(ground.getType()==HitResult.Type.MISS)return null;
        Vec3 destination=ground.getLocation().add(0,VISUAL_CLEARANCE,0);
        if(Math.abs(destination.y-from.y)>1.01)return null;
        double height=Math.max(from.y,destination.y)+.12;
        var wall=level.clip(new ClipContext(new Vec3(from.x,height,from.z),new Vec3(next.x,height,next.z),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));
        return wall.getType()==HitResult.Type.MISS?destination:null;
    }
    private ThermiteWaveMotion(){}
}
