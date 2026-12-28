package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/** Exact admitted MC event records submitted through the existing shared source
 * device and scene. This adapter does not start native Works or emit particles. */
final class NativeSolarMcEventParticleRenderer implements AutoCloseable {
    private final NativeSolarSourceAssets assets;
    private final NativeSolarMaterialGl device;
    private final NativeSolarMcParticleRenderer raster;
    private final NativeSolarMcFrameBindings views;
    private final int indices;
    private int records;
    private long capacity;
    private ByteBuffer staging;

    NativeSolarMcEventParticleRenderer(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,
            NativeSolarMcParticleRenderer raster,NativeSolarOriginalMath math)throws IOException {
        this.assets=assets;this.device=device;this.raster=raster;
        views=assets.frameBindings(math);
        // The same geometry0 transport used by NativeSolarMcParticleGeometry:
        // four original SV_VertexID corners, six indices, one MC record/instance.
        var quad=ByteBuffer.allocateDirect(12).order(ByteOrder.LITTLE_ENDIAN);
        for(int index:new int[]{0,1,2,2,1,3})quad.putShort((short)index);
        quad.flip();indices=device.allocateMcStorage(16);device.uploadMcStorage(indices,0,quad);
        for(String material:List.of("80C33996","80C3BDB3","80C3BD9F","80C346CD","80C3470E"))raster.prepareRaster(material);
    }

    void render(List<NativeSolarLayerRuntime.SharedEventRecord> live,NativeSolarMcSpace space,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target scene)throws IOException {
        if(live.isEmpty())return;
        int bytes=0;
        for(var record:live)bytes=Math.addExact(bytes,Math.multiplyExact(record.rows(),16));
        if(bytes>capacity){
            if(records!=0)device.releaseMcStorage(records,null);
            capacity=Math.max(16,bytes);records=device.allocateMcStorage(capacity);
        }
        if(staging==null||bytes>staging.capacity()){
            var next=org.lwjgl.system.MemoryUtil.memAlloc(Math.max(16,bytes)).order(ByteOrder.LITTLE_ENDIAN);
            if(staging!=null)org.lwjgl.system.MemoryUtil.memFree(staging);
            staging=next;
        }
        var data=staging.clear().limit(bytes);
        //The existing alpha0 records keep their post-Iris HDR bridge.
        //Song is native alpha: preserve incoming list order by resolving each
        //continuous HDR run before drawing the following Song to the scene.
        NativeSolarMcFrameTargets.Target eventHdr=null;
        NativeSolarMaterialGl.Framebuffer output=null,sceneOutput=null;
        var viewport=views.viewport(shared.values(),scene.width(),scene.height());
        var depth=new HashMap<String,Object>();
        NativeSolarMcFrameTargets.put(depth,"3:15:texture",targets.hardwareDepth());
        NativeSolarMcFrameTargets.put(depth,"frame:Pixel:t10",targets.hardwareDepth());
        var resources=NativeRenderBindings.overlay(shared.resources(),depth);
        var draws=new ArrayList<NativeSolarMcParticleRenderer.Draw>();
        var consumed=new ArrayList<float[]>();
        long offset=0;
        float[] eye=shared.values().camera().cameraSource();
        float[] inverseView=shared.values().camera().sourceInverseView();
        var forward=new Vector3f(-inverseView[8],-inverseView[9],-inverseView[10]).normalize();
        var sharedView=new NativeSolarParticleAttributes.View(eye[0],eye[1],eye[2],forward.x,forward.y,forward.z);
        var inverse=new Matrix4f();var localEye=new Vector3f();var localForward=new Vector3f();
        float[] opacity={1,1,1,1},channel={0,1,0,0},clear={0,0,0,0};
        for(var record:live){
            boolean song=record.state().requiresOwnerPose();
            var ownerPose=song?record.state().sampleOwnerPose(record.actualOwner(),record.partialTick(),space):null;
            NativeSolarParticleAttributes.View view;
            float[] rigid;
            if(song) {
                //CPU transforms already occupy shared source space; its view
                //must stay in that same space. Do not apply eventFrame again.
                rigid=NativeSolarMcParticleScopes.rigid(ownerPose);
                view=sharedView;
            } else {
                var model=eventFrame(record,space);
                model.invert(inverse);
                inverse.transformPosition(localEye.set(eye[0],eye[1],eye[2]));
                inverse.transformDirection(localForward.set(-inverseView[8],-inverseView[9],-inverseView[10])).normalize();
                view=new NativeSolarParticleAttributes.View(localEye.x,localEye.y,localEye.z,localForward.x,localForward.y,localForward.z);
                rigid=new float[32];model.get(rigid);
            }
            if(song){
                if(sceneOutput==null)sceneOutput=targets.framebuffer(List.of(scene),true);
            }else if(output==null){
                eventHdr=targets.createTarget("warlock_event_source_hdr",scene.width(),scene.height(),GL30.GL_RGBA32F);
                output=targets.framebuffer(List.of(eventHdr),true);
            }
            var drawOutput=song?sceneOutput:output;
            var drawViewport=viewport;
            // This is the only record-math call for this draw. Legacy core
            // rendering skips shared-owned records; same elapsed is idempotent.
            float[] values=record.state().shaderInputs(record.elapsed(),view,record.consumedLanes(),record.rows(),ownerPose);
            for(float value:values)data.putFloat(value);
            consumed.add(values);
            // Only the record-local opacity adapters and rigid rows change.
            var scalars=NativeRenderBindings.overlay(drawViewport.scalarProviders(),Map.of(
                    "27:77:float",opacity,"26:0:vec4",channel,
                    "8:0:mat4",Arrays.copyOf(rigid,16)));
            var rigidRows=Map.of("C_cb1",rigid);
            var vertexBuffers=NativeRenderBindings.overlay(drawViewport.vertexBuffers(),rigidRows);
            var pixelBuffers=NativeRenderBindings.overlay(drawViewport.pixelBuffers(),rigidRows);
            var source=assets.stage(record.material(),"Vertex");
            var attributes=new ArrayList<NativeSolarMcParticleRenderer.Vertex>();
            for(var input:source.vertexInputs()){
                String semantic=input.semantic();
                if(!semantic.startsWith("TEXCOORD"))continue;
                int index=Integer.parseInt(semantic.substring(8));
                if(index>=record.rows())throw new IllegalArgumentException("Event record source stride differs");
                attributes.add(new NativeSolarMcParticleRenderer.Vertex(semantic,records,4,GL11.GL_FLOAT,false,
                        record.rows()*16,offset+index*16L,1,false));
            }
            var vertex=new NativeSolarMcParticleRenderer.Inputs(scalars,vertexBuffers,resources,
                    NativeSolarMcSourcePass.materialBuffer(source));
            var pixel=new NativeSolarMcParticleRenderer.Inputs(scalars,pixelBuffers,resources,
                    NativeSolarMcSourcePass.materialBuffer(assets.stage(record.material(),"Pixel")));
            var geometry=new NativeSolarMcParticleRenderer.Geometry(attributes,GL11.GL_TRIANGLES,0,6,1,
                    indices,GL11.GL_UNSIGNED_SHORT,0,0);
            //Song follows the existing category7/full-res scene contract:
            //Collector defaults8182C082, only depth overridden to MC LEQUAL15.
            //Material00820088 retains blend8 RGB/alpha ONE,INV_SRC_ALPHA/ADD.
            draws.add(new NativeSolarMcParticleRenderer.Draw(record.material(),vertex,pixel,geometry,drawOutput,
                    song?0x8182C082:0x81828F81,song?0x00008F00:0,
                    NativeSolarMcSourcePass.dynamic(drawOutput,targets.depthFormat())));
            offset+=record.rows()*16L;
        }
        data.flip();device.uploadMcStorage(records,0,data);

        //Incoming MC live-list order is the explicit host ordering policy;
        //this is not a reconstruction of native global particle sorting.
        for(int first=0;first<live.size();) {
            boolean alpha=live.get(first).state().requiresOwnerPose();
            int end=first+1;
            if(!alpha)while(end<live.size()&&!live.get(end).state().requiresOwnerPose())end++;
            if(!alpha)targets.clear(eventHdr,clear);
            raster.render(new NativeSolarMcParticleRenderer.Frame(List.of(),Map.of(),List.of(),draws.subList(first,end)));
            for(int index=first;index<end;index++)
                NativeSolarLayerRuntime.sharedEventSubmitted(live.get(index),consumed.get(index));
            if(!alpha) {
                //Resolve exactly this continuous alpha0 run before the next
                //native alpha draw attenuates the current scene background.
                var display=targets.createTarget("warlock_event_source_display",scene.width(),scene.height(),GL30.GL_RGBA16F);
                targets.compose(NativeSolarMcFrameTargets.Composition.EVENT_HDR_DISPLAY,scene,eventHdr,null,display);
                targets.copy(display,scene);
            }
            first=end;
        }
    }

    /** Convert the existing event-local horizontal frame exactly once into the
     * shared source coordinate system. No camera subtraction or second metric. */
    static Matrix4f eventFrame(NativeSolarLayerRuntime.SharedEventRecord record,NativeSolarMcSpace space){
        var forward=new Vec3(record.direction().x,0,record.direction().z);
        if(forward.lengthSqr()<1e-8)forward=new Vec3(0,0,1);
        forward=forward.normalize();
        var left=new Vec3(0,1,0).cross(forward);
        return new Matrix4f().setColumn(0,column(space.directionFromMc(forward),0))
                .setColumn(1,column(space.directionFromMc(left),0))
                .setColumn(2,column(space.directionFromMc(new Vec3(0,1,0)),0))
                .setColumn(3,column(space.positionFromMc(record.position()),1));
    }
    private static Vector4f column(Vec3 value,float w){return new Vector4f((float)value.x,(float)value.y,(float)value.z,w);}
    @Override public void close(){
        if(staging!=null){org.lwjgl.system.MemoryUtil.memFree(staging);staging=null;}
        if(records!=0)device.releaseMcStorage(records,null);device.releaseMcStorage(indices,null);records=0;capacity=0;}
}
