package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** Selected C394E9 Work34 ->19045D0/1AEDB0 surface projections.
 * Original volume VS and depth/normal/texture-clipping PS are retained. The box
 * is a projector, never a visible substitute plane. MC owns depth, normals,
 * opacity47=1, storage identities and elapsed-time transport to v4.x/z.
 */
final class NativeThermiteGroundProjection implements AutoCloseable {
    private static final java.util.HexFormat MATERIAL_HEX=java.util.HexFormat.of().withUpperCase();
    record Stamp(String material,float[] quaternion,float[] position,float[] extent,double born,float duration) {
        Stamp {quaternion=quaternion.clone();position=position.clone();extent=extent.clone();}
    }
    private static ByteBuffer bytes(String value){return ByteBuffer.wrap(HexFormat.of().parseHex(value)).order(ByteOrder.LITTLE_ENDIAN);}
    record Template(String material,int pose,float x,float y,float z,float[] extent,float duration){}
    static Map<Integer,Template> prepare(NativeSolarSourceAssets assets)throws IOException {
        if(!NativeThermiteGrenadePresentation.enabled())return Map.of();
        var result=new LinkedHashMap<Integer,Template>();
        for(var row:assets.installationParameter("thermite_ground_projection").getAsJsonArray("works")){
            var source=row.getAsJsonObject();
            var raw=bytes(source.get("original_resource").getAsString());
            var definition=bytes(source.get("original_work").getAsString());
            if(raw.capacity()!=112||raw.get(0x5e)!=0||raw.get(0x5f)!=0||raw.getFloat(0x54)!=0)
                throw new IllegalStateException("New original projection transform branch needs its consumer");
            int material=raw.getInt(4)!=-1?raw.getInt(4):raw.getInt(0x10);
            if(material==-1)throw new IllegalStateException("Selected projection has no actual material");
            float scale=raw.getFloat(0x28);
            float[] extent={scale*raw.getFloat(0x30),scale*raw.getFloat(0x34),scale*raw.getFloat(0x38)};
            var template=new Template(MATERIAL_HEX.toHexDigits(material),definition.getInt(0x24),
                    raw.getFloat(0x40),raw.getFloat(0x44),raw.getFloat(0x48),extent,raw.getFloat(0x50));
            if(result.put(source.get("work").getAsInt(),template)!=null)throw new IOException("Duplicate projection work");
        }
        return Map.copyOf(result);
    }

    static Stamp spawn(NativeThermiteGrenadePresentation.Phase phase,int work) {
        var t=phase.cast.resource().assets().groundProjections.get(work);
        if(t==null)throw new IllegalArgumentException("Undeclared selected Thermite Work34");
        var frame=phase.poses(t.pose()).getFirst();
        float half=phase.cast.resource().math().squareRoot(.5f);
        float[] q=NativeSolarSpawnTransform.composeUnnormalized(frame.rotation(),new float[]{0,0,-half,half});
        var p=frame.positionScale();
        var offset=NativeSolarSpawnTransform.rotate(q,new float[]{t.x(),t.y(),t.z(),0});
        for(int i=0;i<3;i++)p[i]+=offset[i];
        return new Stamp(t.material(),q,p,t.extent(),phase.cast.simulationTime,t.duration());
    }

    private final NativeSolarSourceAssets assets;
    private final NativeSolarMaterialGl device;
    private final NativeSolarMcParticleRenderer renderer;
    private final int buffer;
    private final NativeSolarMcParticleRenderer.Geometry geometry;
    private final ByteBuffer staging=BufferUtils.createByteBuffer(52);
    //MC volume transport: a unit cube's outward faces. Source VS authors its
    //pose/extent; source PS reconstructs the actual surface and clips the box.
    private static final int[] TRIANGLES={0,2,1,0,3,2,4,5,6,4,6,7,0,1,5,0,5,4,3,7,6,3,6,2,0,4,7,0,7,3,1,2,6,1,6,5};
    private static final float[][] CORNERS={{0,0,0},{1,0,0},{1,1,0},{0,1,0},{0,0,1},{1,0,1},{1,1,1},{0,1,1}};
    NativeThermiteGroundProjection(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,NativeSolarMcParticleRenderer renderer)throws IOException {
        this.assets=assets;this.device=device;this.renderer=renderer;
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
    void render(NativeThermiteGrenadePresentation.Cast cast,NativeSolarMcSharedBindings.Frame shared,
                NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene)throws IOException {
        if(cast.projections.isEmpty())return;
        var camera=shared.values().camera();float[] depth=camera.mcDepthProjection();
        float near=Math.abs(depth[1]/(depth[0]+depth[2])),far=Math.abs(depth[1]/(depth[0]-depth[2]));
        float[] pixel9=new float[20];pixel9[16]=1/near;pixel9[17]=1/far-1/near;
        float[] vertex9=new float[24];vertex9[23]=1; //zero local origin and identity extra orientation.
        float[] pixel12=new float[52];pixel12[48]=targets.width();pixel12[49]=targets.height();pixel12[50]=1f/targets.width();pixel12[51]=1f/targets.height();
        var vb=new HashMap<>(shared.values().vertexBuffers());vb.put("C_cb9",vertex9);vb.put("C_cb12",camera.flareViewConstantBuffer(8));
        var pb=new HashMap<>(shared.values().pixelBuffers());pb.put("C_cb9",pixel9);pb.put("C_cb12",pixel12);
        var scalars=new HashMap<>(shared.values().scalarProviders());scalars.put("47:0:float",new float[]{1,1,1,1});
        var resources=new HashMap<>(shared.resources());
        NativeSolarMcFrameTargets.put(resources,"45:1:texture",targets.normals());
        NativeSolarMcFrameTargets.put(resources,"frame:Pixel:t0",targets.hardwareDepth());
        var output=targets.framebuffer(List.of(scene),true);
        for(var stamp:cast.projections) {
            float age=(float)Math.max(0,cast.simulationTime-stamp.born());if(age>=stamp.duration())continue;
            var data=staging.clear();
            var position=stamp.position();
            for(int i=0;i<3;i++)data.putFloat(position[i]);
            for(float v:stamp.quaternion())data.putFloat(v);
            for(float v:stamp.extent())data.putFloat(v);
            data.putFloat(age).putFloat(0).putFloat(stamp.duration());
            device.uploadMcStorage(buffer,36L*12,data.flip());
            var materialV=assets.stage(stamp.material(),"Vertex");var materialP=assets.stage(stamp.material(),"Pixel");
            var v=new NativeSolarMcParticleRenderer.Inputs(scalars,vb,resources,NativeSolarMcSourcePass.materialBuffer(materialV));
            var p=new NativeSolarMcParticleRenderer.Inputs(scalars,pb,resources,NativeSolarMcSourcePass.materialBuffer(materialP));
            var draw=new NativeSolarMcParticleRenderer.Draw(stamp.material(),v,p,geometry,output,0x81818181,0,
                NativeSolarMcSourcePass.dynamic(output,targets.depthFormat()));
            renderer.render(draw);cast.projectionDraws++;
        }
    }
    @Override public void close(){device.releaseMcStorage(buffer,null);}
}
