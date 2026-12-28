package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.IOException;
import java.nio.*;
import java.util.*;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** Original Rift type21 box receiver. Cube transport supplies the actual
 * field frame; the unchanged original VS/PS reconstruct receiving surfaces.
 * MC supplies scene buffers, visible opacity and ordinary-surface stencil
 * classification. Native ONE/ONE colour and original textures stay intact. */
final class NativeSolarRiftFieldProjection implements AutoCloseable {
    private record Definition(int sequence,int work,int resource,String material,NativeSolarSpawnTransform.ProjectionBox box){}
    private static final Map<Long,Definition> DEFINITIONS=new LinkedHashMap<>();
    private static long key(int sequence,int work){return Integer.toUnsignedLong(sequence)<<32|Integer.toUnsignedLong(work);}
    static void loadSource(NativeSolarSourceAssets assets)throws IOException {
        DEFINITIONS.clear();var source=assets.installationParameter("solar_rift_projection");
        for(var value:source.getAsJsonArray("sources")){
            var row=value.getAsJsonObject();int sequence=hex(row.get("sequence").getAsString()),work=row.get("work").getAsInt();
            int resource=hex(row.get("resource").getAsString());String material=row.get("material").getAsString();
            DEFINITIONS.put(key(sequence,work),new Definition(sequence,work,resource,material,
                    new NativeSolarSpawnTransform.ProjectionBox(row)));
        }
    }
    static void clearSource(){DEFINITIONS.clear();}
    static final class Stamp {
        final NativeSolarRiftFieldScene owner;
        final int sequence,work,resource;
        final String material;
        final long fieldEvent;
        final float[] quaternion,position,extent;
        final float sphereRadius,duration;
        final double born;
        boolean destroyed;
        Stamp(NativeSolarRiftFieldScene owner,Definition source,NativeSolarWork33.Pose pose,float[] local,float[] extent,float radius,double born,float duration){
            this.owner=owner;sequence=source.sequence();work=source.work();resource=source.resource();material=source.material();fieldEvent=owner.cast.event.fieldEvent();
            quaternion=NativeSolarSpawnTransform.composeUnnormalized(pose.rotation(),local);position=Arrays.copyOf(pose.positionScale(),3);this.extent=extent;sphereRadius=radius;this.born=born;this.duration=duration;
        }
        void destroy(){destroyed=true;}
    }
    static Stamp spawn(NativeSolarRiftFieldScene owner,int sequence,int work,NativeSolarWorkClock.State clock,float elapsed){
        var source=Objects.requireNonNull(DEFINITIONS.get(key(sequence,work)),"Missing original Rift projection source");
        var box=source.box();
        if(clock.selectedDuration!=box.duration)throw new IllegalStateException("Different original Rift projector clock");
        var actual=owner.poses(box.pose);
        if(actual.size()!=1)throw new IllegalArgumentException("Original Rift route1 must return its actual field frame");
        var extent=box.extent;
        var math=owner.resource().math();
        // Same original1AEDB0 mode1 [-Y,-Z,+X] transform as the field
        // projector consumer. The real route1(kind11) is composed first.
        float[] local=NativeSolarSpawnTransform.ProjectionBox.orientation(math);
        float sum=extent[0]*extent[0]+extent[1]*extent[1];sum+=extent[2]*extent[2];float radius=math.squareRoot(sum)*.5f+.01f;
        return new Stamp(owner,source,actual.getFirst(),local,extent,radius,owner.frameSeconds()-elapsed,box.duration);
    }
    private final NativeSolarSourceAssets assets;
    private final NativeSolarMaterialGl device;
    private final NativeSolarMcParticleRenderer renderer;
    private final int buffer;
    private final NativeSolarMcParticleRenderer.Geometry geometry;
    private final java.nio.ByteBuffer staging=BufferUtils.createByteBuffer(52);
    private static final int[] TRIANGLES={0,2,1,0,3,2,4,5,6,4,6,7,0,1,5,0,5,4,3,7,6,3,6,2,0,4,7,0,7,3,1,2,6,1,6,5};
    private static final float[][] CORNERS={{0,0,0},{1,0,0},{1,1,0},{0,1,0},{0,0,1},{1,0,1},{1,1,1},{0,1,1}};
    NativeSolarRiftFieldProjection(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,NativeSolarMcParticleRenderer renderer)throws IOException {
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
    static boolean cameraInside(float[] eye,Stamp stamp,float near){float x=eye[0]-stamp.position[0],y=eye[1]-stamp.position[1],z=eye[2]-stamp.position[2];float distance=x*x+y*y;distance+=z*z;float radius=stamp.sphereRadius+near;return distance<=radius*radius;}
    static int passOverride(boolean inside){return inside?0x00838E00:0x00828F00;}
    void render(NativeSolarRiftPresentation.FieldCast cast,NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene)throws IOException {
        var owner=cast.scene;if(owner==null)return;var stamp=owner.projectionStamp;if(stamp==null||stamp.destroyed)return;
        if(stamp.owner!=owner||stamp.fieldEvent!=cast.event.fieldEvent())throw new IllegalStateException("Rift projection left its deployed field");
        float age=(float)Math.max(0,owner.frameSeconds()-stamp.born);if(age>=stamp.duration)return;
        var camera=shared.values().camera();float[] depth=camera.mcDepthProjection();
        float near=Math.abs(depth[1]/(depth[0]+depth[2])),far=Math.abs(depth[1]/(depth[0]-depth[2]));
        float[] vertex9=new float[24];vertex9[23]=1;float[] pixel9=new float[20];pixel9[16]=1/near;pixel9[17]=1/far-1/near;
        float[] pixel12=new float[52];pixel12[48]=targets.width();pixel12[49]=targets.height();pixel12[50]=1f/targets.width();pixel12[51]=1f/targets.height();
        var vertexBuffers=new HashMap<>(shared.values().vertexBuffers());vertexBuffers.put("C_cb9",vertex9);vertexBuffers.put("C_cb12",camera.flareViewConstantBuffer(8));
        var pixelBuffers=new HashMap<>(shared.values().pixelBuffers());pixelBuffers.put("C_cb9",pixel9);pixelBuffers.put("C_cb12",pixel12);
        var channels=owner.channels();var value=channels.query(0x0E2D352E).orElseThrow();
        float[] actualRemaining={Float.intBitsToFloat(value.xBits()),Float.intBitsToFloat(value.yBits()),Float.intBitsToFloat(value.zBits()),Float.intBitsToFloat(value.wBits())};
        var scalars=new HashMap<>(shared.values().scalarProviders());scalars.put("47:0:float",new float[]{1,1,1,1}); // Explicit MC visible-field opacity.
        scalars.put("47:1:vec4",actualRemaining); // Original370D7 ->A792: actual remaining seconds, not normalized.
        var faction=channels.query(0xE729F6E8).orElseThrow();scalars.put("E729F6E8",new float[]{Float.intBitsToFloat(faction.xBits()),Float.intBitsToFloat(faction.yBits()),Float.intBitsToFloat(faction.zBits()),Float.intBitsToFloat(faction.wBits())});
        var textureResources=new HashMap<>(shared.resources());NativeSolarMcFrameTargets.put(textureResources,"45:1:texture",targets.normals());NativeSolarMcFrameTargets.put(textureResources,"frame:Pixel:t0",targets.hardwareDepth());

            var data=staging.clear();
            var position=stamp.position;
            for(int i=0;i<3;i++)data.putFloat(position[i]);
            for(float v:stamp.quaternion)data.putFloat(v);
            for(float v:stamp.extent)data.putFloat(v);
            data.putFloat(age).putFloat(0).putFloat(stamp.duration);
            device.uploadMcStorage(buffer,36L*12,data.flip());
        var vertex=assets.stage(stamp.material,"Vertex");var pixel=assets.stage(stamp.material,"Pixel");
        var v=new NativeSolarMcParticleRenderer.Inputs(scalars,vertexBuffers,textureResources,NativeSolarMcSourcePass.materialBuffer(vertex));
        var p=new NativeSolarMcParticleRenderer.Inputs(scalars,pixelBuffers,textureResources,NativeSolarMcSourcePass.materialBuffer(pixel));
        var output=targets.framebuffer(List.of(scene),true);boolean inside=cameraInside(camera.cameraSource(),stamp,near);int override=passOverride(inside);
        // Native category6 source sphere+near selection, blend2 and opposite
        // cube faces. MC ordinary surfaces omit native stencil bit5 while
        // retaining the corresponding14/15 read-only depth/cull policy.
        var draw=new NativeSolarMcParticleRenderer.Draw(stamp.material,v,p,geometry,output,0x81818181,override,NativeSolarMcSourcePass.dynamic(output,targets.depthFormat()));
        renderer.render(draw);
    }
    private static int hex(String value){return Integer.parseUnsignedInt(value,16);}
    @Override public void close(){device.releaseMcStorage(buffer,null);}
}
