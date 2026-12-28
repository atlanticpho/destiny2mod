package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.*;

/** Full original C34258 streams/materials at the actual MC projectile pose. */
final class NativeThrowingHammerRigidRenderer {
    static void frame(NativeThrowingHammerPresentation.Cast cast,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException{
        if(cast.release==null||cast.naturalEnd)return;
        var phase=cast.phases.stream().filter(p->p.sequence==0x80C34281).findFirst().orElse(null);if(phase==null)return;
        var poses=phase.mcPose();if(poses.isEmpty())return;
        var mc=net.minecraft.client.Minecraft.getInstance();
        if(mc.options.getCameraType().isFirstPerson()&&mc.getCameraEntity()==cast.owner){var sourcePosition=poses.getFirst().positionScale();var point=cast.space.positionToMc(new net.minecraft.world.phys.Vec3(sourcePosition[0],sourcePosition[1],sourcePosition[2]));
        if(mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(point)<.75*.75)return;} // Existing MC world-prop camera clearance.
        var inputs=new LinkedHashMap<String,float[]>();
        var hex=java.util.HexFormat.of().withUpperCase();
        for(var e:phase.scalarValues().entrySet())NativeSolarMcFrameBindings.scalar(inputs,hex.toHexDigits(e.getKey().intValue()),e.getValue());
        java.util.Map<Integer,String> additions=java.util.Map.of();
        if(phase.materialActive){var clock=Objects.requireNonNull(phase.materialClock);float remaining=NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks);float age=clock.selectedDuration>0?Math.clamp(1-remaining/clock.selectedDuration,0,1):0;
            NativeSolarMcFrameBindings.scalar(inputs,"44:0:float",age);NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",1); // Source Work5+50 constant1; original+90/+D8 zero envelope.
            additions=java.util.Map.of(7,"80C38BB9");
        }
        meshes.rigidSource("80C34258",poses.getFirst(),inputs,additions,shared,targets,scene,transparent,null);
    }
    private NativeThrowingHammerRigidRenderer(){}
}
