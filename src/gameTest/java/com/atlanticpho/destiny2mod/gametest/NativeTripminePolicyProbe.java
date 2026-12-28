package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.NativeTripmineMcTrigger;
import com.atlanticpho.destiny2mod.ability.NativeTripmineSourcePolicy;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Development boundary checks, run before the real paid fixture. */
public final class NativeTripminePolicyProbe {
    private static boolean checked;
    public static void verify(){if(checked)return;
        var axis=new Vec3(1,0,0);
        require(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadeDamage.tripmineProximity(new Vec3(7,0,0),axis)==1,"source full-strength axial projection");
        require(Math.abs(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadeDamage.tripmineProximity(new Vec3(9.5,0,0),axis)-.5)<1e-6,"source axial half falloff");
        require(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadeDamage.tripmineProximity(new Vec3(12,0,0),axis)==0,"source far falloff boundary");
        require(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadeDamage.tripmineProximity(new Vec3(-1.1,0,0),axis)==0,"source near plane");
        var origin=new Vec3(224,81,-160);
        for(var n:new Vec3[]{new Vec3(1,0,0),new Vec3(-1,0,0),new Vec3(0,1,0),new Vec3(0,-1,0),new Vec3(0,0,1),new Vec3(0,0,-1)}){
            var hull=new NativeTripmineMcTrigger(origin,n);
            // The earlier MC probe used the historical2-units/block bridge.
            // Preserve those actual source samples, then use the current metric.
            require(hull.intersects(sourceBox(sourcePoint(origin,n,4),.1)),"inner axis");
            require(hull.intersects(sourceBox(sourcePoint(origin,n,8.8),.04)),"inside authored tip");
            require(!hull.intersects(sourceBox(sourcePoint(origin,n,9.2),.04)),"past authored tip");
            require(!hull.intersects(sourceBox(sourcePoint(origin,n,-1.2),.04)),"behind authored back face");
            var tangent=Math.abs(n.y)<.9?n.cross(new Vec3(0,1,0)):n.cross(new Vec3(1,0,0));
            require(!hull.intersects(sourceBox(sourcePoint(origin,n,.2).add(tangent.scale(NativeSkillMetric.blocks(2))),.04)),"outside narrow near section");
            require(hull.intersects(sourceBox(sourcePoint(origin,n,8.276).add(tangent.scale(NativeSkillMetric.blocks(4.04))),.04)),"wide authored end section");
            require(!hull.intersects(sourceBox(sourcePoint(origin,n,8.276).add(tangent.scale(NativeSkillMetric.blocks(4.24))),.04)),"outside wide section");
        }
        for(int relation=0;relation<3;relation++){
            final int r=relation;
            require(NativeTripmineSourcePolicy.accepts(new NativeTripmineSourcePolicy.Facts(){
                public boolean kindMask(int mask){if(mask!=0x1fffffff)throw new AssertionError("Unselected kind input queried");return true;}
                public boolean hasField3c(){return false;}public int relation(){return r;}
            })==(relation==0),"source relation mask1");
        }
        require(NativeTripmineSourcePolicy.elapsedRatio(0)==0&&!NativeTripmineSourcePolicy.elapsedStarted(0),"clock before burst");
        require(Math.abs(NativeTripmineSourcePolicy.elapsedRatio(.35)-.5)<1e-6&&NativeTripmineSourcePolicy.elapsedStarted(.35),"half post-burst clock");
        require(NativeTripmineSourcePolicy.elapsedRatio(.7)>=1,"source lifetime boundary");
        checked=true;com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[TripminePolicyProbe] PASS six orientations, convex boundaries, relationship and post-burst clocks");
    }
    private static Vec3 sourcePoint(Vec3 origin,Vec3 axis,double distance){return origin.add(axis.scale(NativeSkillMetric.blocks(distance)));}
    private static AABB sourceBox(Vec3 c,double sourceHalf){return box(c,NativeSkillMetric.blocks(sourceHalf));}
    private static AABB box(Vec3 c,double half){return new AABB(c,c).inflate(half);}
    private static void require(boolean b,String why){if(!b)throw new AssertionError("Tripmine policy: "+why);}
    private NativeTripminePolicyProbe(){}
}
