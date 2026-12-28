package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.*;

/** Actual per-item rigid geometry/current-view passes and selected Work5.
 * Model/world orientation and two-source-units/block are explicit MC bridges. */
final class NativeHunterSolarKnifeRigidRenderer {


    static void frame(NativeHunterSolarKnifePresentation.Cast cast,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException{
        for(var phase:cast.phases){if(phase.scope!=1||phase.stopped)continue;var poses=phase.mcPose();if(poses.isEmpty())continue;var pose=poses.getFirst();
            var mc=net.minecraft.client.Minecraft.getInstance();
            if(mc.options.getCameraType().isFirstPerson()&&mc.getCameraEntity()==cast.owner){
                var p=pose.positionScale();
                if(mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(cast.space.positionToMc(new net.minecraft.world.phys.Vec3(p[0],p[1],p[2])))<.75*.75)continue;
            }
            var hex=java.util.HexFormat.of().withUpperCase();
            var inputs=new LinkedHashMap<String,float[]>();for(var row:phase.channels().rows()){var value=row.value();inputs.put(hex.toHexDigits(row.name()),new float[]{Float.intBitsToFloat(value.xBits()),Float.intBitsToFloat(value.yBits()),Float.intBitsToFloat(value.zBits()),Float.intBitsToFloat(value.wBits())});}
            java.util.Map<Integer,String> additional=java.util.Map.of();if(phase.materialActive){var clock=Objects.requireNonNull(phase.materialClock);float remaining=NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks);float age=clock.selectedDuration>0?Math.clamp(1-remaining/clock.selectedDuration,0,1):0;var selected=NativeHunterSolarKnifeModelSources.selected(cast.resource().assets(),phase.sequence);NativeSolarMcFrameBindings.scalar(inputs,"44:0:float",age);NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",selected.strength().evaluateScalar(age));additional=java.util.Map.of(7,selected.material());}
            meshes.rigidSource(cast.profile.model(),pose,inputs,additional,shared,targets,scene,transparent,null);
        }
    }
    private NativeHunterSolarKnifeRigidRenderer(){}
}
