package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.IOException;
import java.nio.*;
import java.util.*;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** BFE2 Work9 ->19045D0/1AEDB0 ->type21's original box projection.
 * MC transports an outward unit volume, actual scene depth/normals and one
 * real deployed field. The original VS/PS reconstruct and clip receiving
 * surfaces. Opacity and ordinary-scene stencil policy are explicit MC inputs. */
final class NativeWellFieldProjection implements AutoCloseable {
    static final String MATERIAL="80C2F796";
    private static NativeSolarSpawnTransform.ProjectionBox box;
    static void loadSource(NativeSolarSourceAssets assets,JsonObject timeline)throws IOException {
        var data=assets.installationParameter("well_field_projection");
        box=new NativeSolarSpawnTransform.ProjectionBox(data);
        // This field installs projection, flare and retained groups together.
        // The installation input is private to this timeline.
        timeline.getAsJsonArray("groups").get(4).getAsJsonObject().add("children",data.getAsJsonArray("original_group4_children"));
    }
    static void clearSource(){box=null;}
    static final class Stamp {
        final NativeWellPersistentScene owner;
        final int sequence=0x80C3BFE2,work=9,resource=0x80C2F797,material=0x80C2F796;
        final long fieldEvent;
        final float[] quaternion,position,extent;
        final float sphereRadius,duration;
        final double born;
        boolean destroyed;
        Stamp(NativeWellPersistentScene owner,long fieldEvent,NativeSolarWork33.Pose pose,float[] local,float[] extent,
                float sphereRadius,double born,float duration) {
            this.owner=owner;this.fieldEvent=fieldEvent;quaternion=NativeSolarSpawnTransform.composeUnnormalized(pose.rotation(),local);
            position=Arrays.copyOf(pose.positionScale(),3);this.extent=extent;this.sphereRadius=sphereRadius;this.born=born;this.duration=duration;
        }
        void destroy(){destroyed=true;}
    }
    static Stamp spawn(NativeWellPersistentScene owner,long fieldEvent,NativeSolarWorkClock.State clock,float elapsed) {
        if(box==null||clock.selectedDuration!=box.duration)throw new IllegalStateException("Original projection source/clock missing");
        var actual=owner.poses(box.pose);
        if(actual.size()!=1)throw new IllegalArgumentException("Well projection requires its one actual route5 field socket");
        var extent=box.extent;
        var math=owner.resource().math();
        //1AEFE2..1AF0B3 selects[-Y,-Z,+X], through the shared22DFA0 path.
        //54=0 and5E bit2clear skip authored/random angles. No input-scale flag.
        float[] local=NativeSolarSpawnTransform.ProjectionBox.orientation(math);
        float sum=extent[0]*extent[0]+extent[1]*extent[1];sum+=extent[2]*extent[2];
        float radius=math.squareRoot(sum)*.5f+.01f; //1AF55D/565 exact source bits.
        return new Stamp(owner,fieldEvent,actual.getFirst(),local,extent,radius,owner.frameSeconds()-elapsed,box.duration);
    }
    private final NativeSolarSourceAssets assets;
    private final NativeSolarMaterialGl device;
    private final NativeSolarMcParticleRenderer renderer;
    private final int buffer;
    private final NativeSolarMcParticleRenderer.Geometry geometry;
    private final java.nio.ByteBuffer staging=BufferUtils.createByteBuffer(52);
    //The cube is transport geometry, not a rendered replacement surface.
    static final int[] TRIANGLES={0,2,1,0,3,2,4,5,6,4,6,7,0,1,5,0,5,4,3,7,6,3,6,2,0,4,7,0,7,3,1,2,6,1,6,5};
    static final float[][] CORNERS={{0,0,0},{1,0,0},{1,1,0},{0,1,0},{0,0,1},{1,0,1},{1,1,1},{0,1,1}};
    NativeWellFieldProjection(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,NativeSolarMcParticleRenderer renderer)throws IOException {
        this.assets=assets;this.device=device;this.renderer=renderer;renderer.prepareRaster(MATERIAL);buffer=device.allocateMcStorage(36L*12+64);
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
    static boolean cameraInside(float[] eye,Stamp stamp,float near) {
        float x=eye[0]-stamp.position[0],y=eye[1]-stamp.position[1],z=eye[2]-stamp.position[2];
        float distance=x*x+y*y;distance+=z*z;float radius=stamp.sphereRadius+near;
        return distance<=radius*radius;
    }
    static int passOverride(boolean inside){return inside?0x00838E00:0x00828F00;}
    void render(NativeWellOfRadianceParticles.FieldCast cast,NativeSolarMcSharedBindings.Frame shared,
                NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene)throws IOException {
        var owner=cast.persistent;if(owner==null)return;var stamp=owner.projectionStamp;
        if(stamp==null||stamp.destroyed)return;
        if(stamp.owner!=owner||stamp.fieldEvent!=cast.id.cast())throw new IllegalStateException("Projection left its actual deployed field");
        float age=(float)Math.max(0,owner.frameSeconds()-stamp.born);if(age>=stamp.duration)return;
        var camera=shared.values().camera();float[] depth=camera.mcDepthProjection();
        //mcDepthProjection already uses this field's source distance metric.
        float near=Math.abs(depth[1]/(depth[0]+depth[2])),far=Math.abs(depth[1]/(depth[0]-depth[2]));
        float[] vertex9=new float[24];vertex9[23]=1;
        float[] pixel9=new float[20];pixel9[16]=1/near;pixel9[17]=1/far-1/near;
        float[] pixel12=new float[52];pixel12[48]=targets.width();pixel12[49]=targets.height();pixel12[50]=1f/targets.width();pixel12[51]=1f/targets.height();
        var vertexBuffers=new HashMap<>(shared.values().vertexBuffers());vertexBuffers.put("C_cb9",vertex9);vertexBuffers.put("C_cb12",camera.flareViewConstantBuffer(8));
        var pixelBuffers=new HashMap<>(shared.values().pixelBuffers());pixelBuffers.put("C_cb9",pixel9);pixelBuffers.put("C_cb12",pixel12);
        var channels=owner.channels();var remaining=channels.originalOp92(0x414428AF);
        float[] actualRemaining={Float.intBitsToFloat(remaining.xBits()),Float.intBitsToFloat(remaining.yBits()),Float.intBitsToFloat(remaining.zBits()),Float.intBitsToFloat(remaining.wBits())};
        var scalars=new HashMap<>(shared.values().scalarProviders());
        scalars.put("47:0:float",new float[]{1,1,1,1}); //Explicit MC visible-projector opacity, not a recovered native writer.
        scalars.put("47:1:vec4",actualRemaining); //C37170 ->1910F20 actual time_remaining.
        for(int i=0;i<2;i++){
            int key=i==0?0xE729F6E8:0xEC8490C7;
            var value=channels.originalOp92(key);scalars.put(i==0?"E729F6E8":"EC8490C7",new float[]{Float.intBitsToFloat(value.xBits()),Float.intBitsToFloat(value.yBits()),Float.intBitsToFloat(value.zBits()),Float.intBitsToFloat(value.wBits())});
        }
        var resources=new HashMap<>(shared.resources());
        NativeSolarMcFrameTargets.put(resources,"45:1:texture",targets.normals());
        NativeSolarMcFrameTargets.put(resources,"frame:Pixel:t0",targets.hardwareDepth());

            var data=staging.clear();
            var position=stamp.position;
            for(int i=0;i<3;i++)data.putFloat(position[i]);
            for(float v:stamp.quaternion)data.putFloat(v);
            for(float v:stamp.extent)data.putFloat(v);
            data.putFloat(age).putFloat(0).putFloat(stamp.duration);
            device.uploadMcStorage(buffer,36L*12,data.flip());
        var vertex=assets.stage(MATERIAL,"Vertex");var pixel=assets.stage(MATERIAL,"Pixel");
        var v=new NativeSolarMcParticleRenderer.Inputs(scalars,vertexBuffers,resources,NativeSolarMcSourcePass.materialBuffer(vertex));
        var p=new NativeSolarMcParticleRenderer.Inputs(scalars,pixelBuffers,resources,NativeSolarMcSourcePass.materialBuffer(pixel));
        var output=targets.framebuffer(List.of(scene),true);
        //1ACEC8: preserve source sphere+near selection, additive blend2 and
        //opposite cube faces. MC has no source stencil bit5, so26/61 use the
        //otherwise identical no-stencil14/15; depth remains read-only.
        boolean inside=cameraInside(camera.cameraSource(),stamp,near);int override=passOverride(inside);
        var draw=new NativeSolarMcParticleRenderer.Draw(MATERIAL,v,p,geometry,output,0x81818181,
                override,NativeSolarMcSourcePass.dynamic(output,targets.depthFormat()));
        renderer.render(draw);
    }
    @Override public void close(){device.releaseMcStorage(buffer,null);}
}
