package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.*;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** Source volume projector transport. Receiver depth/normals and the three
 * output attachments are real MC frame targets. No material output is dropped.
 * This target mapping is an MC adapter, not a reconstructed D2 deferred engine.
 */
final class NativeFistsSurfaceProjectionRenderer implements AutoCloseable {
    interface ActualFrames {
        /** Same allocation's space, real active camera and full frame providers. */
        NativeSolarMcSharedBindings.Frame frame(NativeFistsSurfaceProjection.ActualHost actualHost);
    }
    private static final float[] IDENTITY_EXTRA=new float[24];
    static {IDENTITY_EXTRA[23]=1;}
    private static final float[] UNIT={1,1,1,1};
    private static final int[] TRIANGLES={0,2,1,0,3,2,4,5,6,4,6,7,0,1,5,0,5,4,3,7,6,3,6,2,0,4,7,0,7,3,1,2,6,1,6,5};
    private static final float[][] CORNERS={{0,0,0},{1,0,0},{1,1,0},{0,1,0},{0,0,1},{1,0,1},{1,1,1},{0,1,1}};
    private record Material(NativeSolarSourceAssets.Stage vertex,NativeSolarSourceAssets.Stage pixel,
                            List<NativeSolarOwnedMaterialBindings.ObjectChannel> channels) {}
    private final Map<String,Material> materials;
    private final NativeSolarMaterialGl device;
    private final NativeSolarMcParticleRenderer renderer;private final int buffer;
    private final java.nio.ByteBuffer staging=BufferUtils.createByteBuffer(52);
    private final NativeSolarMcParticleRenderer.Geometry geometry;
    NativeFistsSurfaceProjectionRenderer(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,NativeSolarMcParticleRenderer renderer)throws IOException {
        this.device=device;this.renderer=renderer;
        var tags=new LinkedHashSet<>(NativeFistsSurfaceProjection.requiredMaterials());
        tags.addAll(assets.arcProjectionMaterials());
        var prepared=new HashMap<String,Material>();
        for(var tag:tags){
            var vertex=assets.stage(tag,"Vertex");
            var pixel=assets.stage(tag,"Pixel");
            // Projection type chooses render targets. Only the material TFX
            // determines which per-allocation object channels must be read.
            var channels=new LinkedHashSet<>(vertex.prepared().objectChannels());
            channels.addAll(pixel.prepared().objectChannels());
            prepared.put(tag,new Material(vertex,pixel,List.copyOf(channels)));
            renderer.prepareRaster(tag);
        }
        materials=Map.copyOf(prepared);
        buffer=device.allocateMcStorage(36L*12+64);
        var corners=BufferUtils.createByteBuffer(36*12);
        for(int corner:TRIANGLES)for(float v:CORNERS[corner])corners.putFloat(v);
        device.uploadMcStorage(buffer,0,corners.flip());

        geometry=new NativeSolarMcParticleRenderer.Geometry(List.of(
            new NativeSolarMcParticleRenderer.Vertex("POSITION0",buffer,3,GL11.GL_FLOAT,false,12,0,0,false),
            new NativeSolarMcParticleRenderer.Vertex("TEXCOORD0",buffer,3,GL11.GL_FLOAT,false,52,432,1,false),
            new NativeSolarMcParticleRenderer.Vertex("NORMAL0",buffer,4,GL11.GL_FLOAT,false,52,444,1,false),
            new NativeSolarMcParticleRenderer.Vertex("TEXCOORD1",buffer,3,GL11.GL_FLOAT,false,52,460,1,false),
            new NativeSolarMcParticleRenderer.Vertex("TEXCOORD2",buffer,3,GL11.GL_FLOAT,false,52,472,1,false)),GL11.GL_TRIANGLES,0,36,1,null,null,0,0);
    }
    void render(NativeFistsSurfaceProjection.Pool pool,ActualFrames actualFrames,NativeSolarMcFrameTargets targets,
                NativeSolarMcFrameTargets.Target actualScene,boolean emissionPass,float[] pixel12)throws IOException {
        for(var stamp:pool.stamps()) {
            if((stamp.type==6)!=emissionPass)continue; // Original1: MRT receiver; original6: additive o0 emission.
            float age=stamp.age(pool.actualWorldSeconds());if(age<0||age>stamp.duration)continue;
            var shared=Objects.requireNonNull(actualFrames.frame(stamp.host),"Real allocation projection frame required");
            var camera=shared.values().camera();float[] depth=camera.mcDepthProjection();
            float near=Math.abs(depth[1]/(depth[0]+depth[2])),far=Math.abs(depth[1]/(depth[0]-depth[2]));
            var pixel9=new float[20];pixel9[16]=1/near;pixel9[17]=1/far-1/near;
            var vertexBuffers=NativeRenderBindings.overlay(shared.values().vertexBuffers(),
                    Map.of("C_cb9",IDENTITY_EXTRA,"C_cb12",camera.flareViewConstantBuffer(8)));
            var pixelBuffers=NativeRenderBindings.overlay(shared.values().pixelBuffers(),Map.of("C_cb9",pixel9,"C_cb12",pixel12));
            var overrides=new HashMap<String,float[]>();
            // FD8F1C initializes record74=1, and every selected Work has F8=0.
            overrides.put("47:0:float",UNIT);
            // 80C2F3D6 +8 -> 80C2F3D5. Its only 80800070 row names B5AB9993.
            if(stamp.sourceFlags==0x34)overrides.put("47:1:vec4",stamp.host.actualMaterialChannel(0xB5AB9993));
            var material=materials.get(stamp.material);
            for(var input:material.channels()){
                var value=stamp.host.actualMaterialChannel(input.hash());
                if(value==null)throw new IllegalStateException("Missing projection input "+input.providerKey()+" for "+stamp.material);
                overrides.put(input.providerKey(),value);
            }
            var scalars=NativeRenderBindings.overlay(shared.values().scalarProviders(),overrides);
            var textures=new HashMap<String,Object>();
            // Source material TFX binds this normal snapshot at its actual t3/t5/t6.
            // Copy before each real pass so read and MRT write never alias.
            var normalRead=targets.createTarget("fists_source_decal_receiver_normals",targets.width(),targets.height(),targets.normals().format());
            targets.copy(targets.normals(),normalRead);
            NativeSolarMcFrameTargets.put(textures,"45:1:texture",normalRead);
            NativeSolarMcFrameTargets.put(textures,"frame:Pixel:t0",targets.hardwareDepth());
            var resources=NativeRenderBindings.overlay(shared.resources(),textures);
            List<NativeSolarMcFrameTargets.Target> colors=stamp.type==6?List.of(actualScene):List.of(actualScene,targets.normals(),targets.surface());
            var output=targets.framebuffer(colors,true);
            var data=staging.clear();
            var position=stamp.position;
            for(int i=0;i<3;i++)data.putFloat(position[i]);
            for(float v:stamp.quaternion)data.putFloat(v);
            for(float v:stamp.extent)data.putFloat(v);
            data.putFloat(age).putFloat(0).putFloat(stamp.duration);
            device.uploadMcStorage(buffer,36L*12,data.flip());
            var v=new NativeSolarMcParticleRenderer.Inputs(scalars,vertexBuffers,resources,NativeSolarMcSourcePass.materialBuffer(material.vertex()));
            var p=new NativeSolarMcParticleRenderer.Inputs(scalars,pixelBuffers,resources,NativeSolarMcSourcePass.materialBuffer(material.pixel()));
            int passOverride=0;
            if(stamp.sourceFlags==0x34){
                var eye=camera.cameraSource();
                float dx=eye[0]-stamp.position[0],dy=eye[1]-stamp.position[1],dz=eye[2]-stamp.position[2];
                float radius=stamp.radius+near;
                passOverride=NativeSolarRiftFieldProjection.passOverride(dx*dx+dy*dy+dz*dz<=radius*radius);
            }
            var draw=new NativeSolarMcParticleRenderer.Draw(stamp.material,v,p,geometry,output,0x81818181,passOverride,
                NativeSolarMcSourcePass.dynamic(output,targets.depthFormat()));

            renderer.render(draw);

            pool.actualRendererReturn(stamp);

        }
    }
    @Override public void close(){device.releaseMcStorage(buffer,null);}
}
