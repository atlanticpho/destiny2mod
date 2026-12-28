package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.ArcAbilityRules;
import com.atlanticpho.destiny2mod.ability.NativeMeleeGameplay;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** The authority uses an instantaneous sweep. The displayed projectile travels along that
 * accepted segment at the 2AA1 speed. Both native children share this flight clock. */
final class NativeChainLightningBeam {
    record Source(float unitsPerSecond,float samplesPerTick,float[][][] markers) {
        Source {
            if(!(unitsPerSecond>0 && samplesPerTick>0) || markers.length!=2)
                throw new IllegalArgumentException("Invalid chain projectile source");
            for(var track:markers){
                if(track.length<2)throw new IllegalArgumentException("Missing chain marker track");
                for(var point:track)if(point.length!=3)throw new IllegalArgumentException("Invalid chain marker");
            }
        }
        Vec3 marker(int branch,float clipTime) {
            var track=markers[branch];
            float index=Math.clamp(clipTime*samplesPerTick,0,track.length-1);
            int first=(int)index,second=Math.min(first+1,track.length-1);
            float t=index-first;
            return new Vec3(Mth.lerp(t,track[first][0],track[second][0]),Mth.lerp(t,track[first][1],track[second][1]),
                    Mth.lerp(t,track[first][2],track[second][2]));
        }
    }

    private static final long SOURCE_FRAME=
            com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);

    // The group schedules its children after the Work pass. Keep the original
    // 60 Hz boundaries; only the last flight sample may be a partial frame.
    static long nextSourceSample(long previous,long observed,long contact){
        long next=Math.min(previous+SOURCE_FRAME,contact);
        return next<=observed?next:previous;
    }

    final Source source;
    final int branch;
    final Vec3 from,to;
    final float seconds;
    final double startTick;
    private final GuardianMotionClips.Clip clip;
    private final int releaseTick;

    NativeChainLightningBeam(Source source,int branch,Vec3 from,Vec3 to,double startTick){
        this.source=source;
        this.branch=branch;
        this.from=from;
        this.to=to;
        this.startTick=startTick;
        this.seconds=(float)(from.distanceTo(to)/NativeSkillMetric.blocks(source.unitsPerSecond()));
        clip=GuardianMotionClips.get("native_245048_ball_lightning_a926");
        releaseTick=NativeMeleeGameplay.profile(1232050831L).releaseTick();
    }

    // 22BBA0 builds the horizontal side (-y,x,0); its vertical case uses +X.
    static void orientMarker(Quaternionf result,Vec3 axis){
        double horizontal=Math.hypot(axis.x,axis.y);
        if(horizontal==0 && axis.z==0){result.identity();return;}
        double yaw=horizontal==0?-Math.PI/2:Math.atan2(axis.y,axis.x);
        result.rotationZYX((float)yaw,(float)-Math.atan2(axis.z,horizontal),0);
    }

    void place(NativeArcGrenadeParticles particles,LivingEntity owner,float partial,double tick){
        double age=Math.clamp(tick-startTick,0,seconds*20d);
        var end=from.lerp(to,seconds>0?Math.min(1,age/(seconds*20)):1);
        // 2E08's two locators are on the actor's world skeleton, including in first person.
        float time=GuardianActionPlayback.sample(GuardianActionPlayback.Mode.SOURCE_ONCE,clip,
                (float)(releaseTick+age),ArcAbilityRules.CHAIN_CAST_TICKS,false).time();
        Vec3 local=source.marker(branch,time);
        float yaw=Mth.rotLerp(partial,owner.yBodyRotO,owner.yBodyRot);
        Vec3 worldOffset=new Vec3(local.y,local.z,local.x).scale(NativeSkillMetric.blocks(1d)).yRot(-yaw*Mth.DEG_TO_RAD);
        particles.chainEndpoints(owner.getPosition(partial).add(worldOffset),end);
    }
}
