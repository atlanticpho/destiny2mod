package com.atlanticpho.destiny2mod.combat;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Continuous actor-box collision. Ordinary living entities are pushable in
 * Minecraft, so Entity.move does not supply this attack-only obstruction. */
public final class SourceSwordEntityCollision {
    /** First contact in [0,1], or positive infinity. Exact side tangencies and
     * touching while moving away remain free. An existing overlap can escape
     * outwards; it cannot move farther through the target's centre. */
    public static double firstContact(AABB actor,Vec3 delta,AABB target) {
        if(delta.lengthSqr()<1e-20)return Double.POSITIVE_INFINITY;
        var centre=actor.getCenter();
        if(actor.intersects(target)) {
            var away=centre.subtract(target.getCenter());
            return away.lengthSqr()<1e-20||away.dot(delta)>=0
                ?Double.POSITIVE_INFINITY:0;
        }
        double enter=Double.NEGATIVE_INFINITY,exit=Double.POSITIVE_INFINITY;
        for(int axis=0;axis<3;axis++) {
            double origin=axis==0?centre.x:axis==1?centre.y:centre.z;
            double step=axis==0?delta.x:axis==1?delta.y:delta.z;
            double half=(axis==0?actor.getXsize():axis==1?actor.getYsize():actor.getZsize())*.5;
            double lo=(axis==0?target.minX:axis==1?target.minY:target.minZ)-half;
            double hi=(axis==0?target.maxX:axis==1?target.maxY:target.maxZ)+half;
            if(Math.abs(step)<1e-14) {
                if(origin<=lo+1e-12||origin>=hi-1e-12)return Double.POSITIVE_INFINITY;
            } else {
                double a=(lo-origin)/step,b=(hi-origin)/step;
                enter=Math.max(enter,Math.min(a,b));exit=Math.min(exit,Math.max(a,b));
            }
        }
        if(enter>1||exit<=Math.max(0,enter)+1e-12)return Double.POSITIVE_INFINITY;
        return Math.max(0,enter);
    }
    private SourceSwordEntityCollision() { }
}
