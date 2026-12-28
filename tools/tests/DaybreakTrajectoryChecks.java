package com.atlanticpho.destiny2mod.entity;

import com.atlanticpho.destiny2mod.ability.NativeRoamingSupers;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeWarlockSuperMovement;
import net.minecraft.world.phys.Vec3;

/** An untargeted paid sword wave uses the same quantized payload and sweep on both sides. */
public final class DaybreakTrajectoryChecks {
    public static void main(String[] args) {
        var source=NativeRoamingSupers.profile(NativeWarlockSuperMovement.DAYBREAK);
        float gravity=(float)source.gravity();
        double expected=NativeSkillMetric.blocks(NativeSkillMetric.HOST_ACCELERATION*Float.intBitsToFloat(0x3F866666))/400.0;
        if(Float.floatToIntBits(gravity)!=Float.floatToIntBits((float)expected)
                || !GuardianSkillProjectileEntity.Flight.usesMidpoint(source.inventoryHash()))
            throw new AssertionError("Sword wave must consume its current 2AA1 and 29C1 gravity scale");
        var velocity=new Vec3(source.speed(),0,0);
        Vec3 position=Vec3.ZERO;
        for(int tick=1;tick<=source.flightTicks();tick++){
            Vec3 next=GuardianSkillProjectileEntity.Flight.accelerate(velocity,1,gravity);
            Vec3 sweep=GuardianSkillProjectileEntity.Flight.midpoint(velocity,next);
            if(sweep.y>=0 || sweep.y!=((velocity.y+next.y)*.5))
                throw new AssertionError("Collision sweep missed half-step curvature at "+tick);
            position=position.add(sweep);
            if(Math.abs(position.x-source.speed()*tick)>1e-8||Math.abs(position.y+0.5*gravity*tick*tick)>1e-8)
                throw new AssertionError("Untracked sword wave diverged from the analytic trajectory at "+tick);
            velocity=next;
        }
        System.out.printf("PASS Daybreak shared untargeted sweep, ticks=%d, initial_speed=%.9f, gravity=%.9f, first_drop=%.9f, drop_20=%.9f, drop_60=%.9f%n",
            source.flightTicks(),source.speed(),gravity,gravity*.5,gravity*200, -position.y);
    }
}
