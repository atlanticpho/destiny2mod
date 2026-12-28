package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** FADB's own C34258 LOD0 passes. Source Work5 is absent; no small-hammer
 * addition is enabled. Authoritative budget is an explicit MC shader bridge. */
final class NativeHammerOfSolRigidRenderer {
    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
 static void frame(NativeHammerOfSolPresentation.Cast cast,NativeSolarMcMeshRenderer meshes,NativeSolarMcSharedBindings.Frame shared,
        NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException{
  for(var phase:cast.phases){if(phase.scope!=3||phase.sequence!=0x80C3D65A||phase.stopped)continue;var poses=phase.mcPose();if(poses.isEmpty())continue;var pose=poses.getFirst();var p=pose.positionScale();var point=cast.space.positionToMc(new Vec3(p[0],p[1],p[2]));var mc=Minecraft.getInstance();var camera=mc.gameRenderer.getMainCamera().getPosition();boolean near=mc.options.getCameraType().isFirstPerson()&&mc.getCameraEntity()==cast.owner&&camera.distanceToSqr(point)<.75*.75;
   if(!near){var inputs=new LinkedHashMap<String,float[]>();for(var row:phase.channels().rows()){var v=row.value();inputs.put(CHANNEL_HEX.toHexDigits(row.name()),new float[]{Float.intBitsToFloat(v.xBits()),Float.intBitsToFloat(v.yBits()),Float.intBitsToFloat(v.zBits()),Float.intBitsToFloat(v.wBits())});}
    // This existing generic sourceModel entry returns actual draw submissions;
    // it does not consult HeldCapture. firstPerson=false uses world depth.
    meshes.heldSource("80C34258",pose,inputs,Map.of(),shared,targets,scene,transparent,null,false);
   }

  }
 }
 private NativeHammerOfSolRigidRenderer(){}
}
