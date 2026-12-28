package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.Map;

/** Two actual Entity.Model surfaces. The source stage7 materials retain the
 * original buffers and shader programs; stage8 writes signed RG-BA distortion
 * to the shared accumulator and is composed once by the caller. */
final class NativeBarricadeRigidRenderer {
    record Surface(NativeSolarMcSharedBindings.Frame shared,String model,NativeSolarWork33.Pose pose,Map<String,float[]> inputs,float[] transform){}
    static Surface surface(NativeBarricadePresentation.Cast cast,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target scene)throws IOException {
        if(!cast.surfaceVisible())return null;
        var pose=cast.phase.pose();
        var surface=new Surface(shared,cast.modelTag(),pose,cast.surfaceInputs(),cast.mcModelToWorld(pose));
        meshes.rigidSource(surface.model(),pose,surface.inputs(),Map.of(),
            shared,targets,scene,true,surface.transform());
        return surface;
    }
    static NativeSolarMcFrameTargets.Target distortion(NativeBarricadePresentation.Cast cast,
            NativeSolarMcMeshRenderer meshes,Surface surface,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target accumulated)throws IOException {
        if(!cast.distortionVisible())return accumulated;
        return meshes.rigidSourceDistortion(surface.model(),surface.pose(),surface.inputs(),surface.shared(),
            targets,accumulated,surface.transform());
    }
    private NativeBarricadeRigidRenderer(){}
}
