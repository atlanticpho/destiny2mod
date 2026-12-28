package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.*;

/** Actual C3E523 LOD0 streams and C37232's selected stage7 addition. */
final class NativeProximityKnifeRigidRenderer {
    static void frame(NativeProximityKnifePresentation.Cast cast,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException{
        if(cast.release==null||cast.naturalEnd)return;
        var phase=cast.phases.stream().filter(p->p.sequence==0x80C3E532).findFirst().orElse(null);if(phase==null)return;
        var poses=phase.mcPose();if(poses.isEmpty())return;
        var mc=net.minecraft.client.Minecraft.getInstance();
        if(mc.options.getCameraType().isFirstPerson()&&mc.getCameraEntity()==cast.owner){var source=poses.getFirst().positionScale();var point=cast.space.positionToMc(new net.minecraft.world.phys.Vec3(source[0],source[1],source[2]));
        if(mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(point)<.75*.75)return;} // Existing MC world-prop camera clearance.
        var inputs=new LinkedHashMap<String,float[]>();
        var hex=java.util.HexFormat.of().withUpperCase();
        for(var e:phase.scalarValues().entrySet())NativeSolarMcFrameBindings.scalar(inputs,hex.toHexDigits(e.getKey().intValue()),e.getValue());
        java.util.Map<Integer,String> additional=java.util.Map.of();
        if(phase.materialActive){var clock=Objects.requireNonNull(phase.materialClock);float remaining=NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks);float age=clock.selectedDuration>0?Math.clamp(1-remaining/clock.selectedDuration,0,1):0;
            NativeSolarMcFrameBindings.scalar(inputs,"44:0:float",age);NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",1); // Actual source curve constant1, empty90/D8 envelopes.
            additional=java.util.Map.of(7,"80C3722D");}
        meshes.rigidSource("80C3E523",poses.getFirst(),inputs,additional,shared,targets,scene,transparent,null);
    }
    private NativeProximityKnifeRigidRenderer(){}
}
