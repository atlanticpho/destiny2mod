package com.atlanticpho.destiny2mod.client.render;

import java.util.Objects;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** One MC camera sample, shared by every stage of one grenade frame.
 * This is an explicit host adapter, not a snapshot of Destiny's scene globals.
 * MaterialGl's MC adapter retains clip Y and remaps D3D Z to GL Z. Framebuffer
 * texture origins are handled by the actual bound view, independently of the
 * original uploaded textures. sourceClipFromWorld inverts only the Z remap.
 */
final class NativeSolarMcFrame {
    static final Vec3 X_AXIS=new Vec3(1,0,0);
    private static final Vec3 Y_AXIS=new Vec3(0,1,0), Z_AXIS=new Vec3(0,0,1);

    /** View and projection sampled once for the world pass. */
    static final class WorldSnapshot {
        private final Matrix4f view,projection;
        private final Vec3 origin;
        private final java.util.IdentityHashMap<NativeSolarMcActorGraphBridge.Space,NativeSolarMcFrameBindings.Frame> frames=new java.util.IdentityHashMap<>();

        WorldSnapshot(Matrix4f view,Matrix4f projection,Vec3 origin){
            this.view=new Matrix4f(view);this.projection=new Matrix4f(projection);this.origin=Objects.requireNonNull(origin);
        }
        Vec3 origin(){return origin;}

        NativeSolarMcFrameBindings.Frame frame(NativeSolarMcActorGraphBridge.Space space,float seconds,float delta,
                NativeSolarMcFrameBindings bindings,NativeSolarMcFrame viewport,float partial){
            return bindings.capture(capture(this,space,viewport.width(),viewport.height()),
                    NativeSolarMcFrameBindings.Environment.capture(space,seconds,delta,partial,1));
        }
        // Only irregular phase lists (arc auxiliaries, wells and song carriers) can
        // independently visit the same space or give it a second clock.
        NativeSolarMcFrameBindings.Frame timedFrame(NativeSolarMcSpace common,NativeSolarMcSpace space,float seconds,float delta,
                NativeSolarMcFrameBindings bindings,NativeSolarMcFrame viewport,float partial){
            var prior=frames.get(space);
            if(prior!=null && prior.environment().seconds()==seconds && prior.environment().deltaSeconds()==delta)return prior;
            var camera=prior==null?new NativeSolarMcFrame(view,projection,origin,space,
                    viewport.width(),viewport.height(),common.offsetFrom(space)):prior.camera();
            var environment=prior==null?NativeSolarMcFrameBindings.Environment.capture(space,seconds,delta,partial,1)
                    :prior.environment().withClock(seconds,delta);
            var result=bindings.capture(camera,environment);
            frames.put(space,result);
            return result;
        }
    }
    static WorldSnapshot snapshot(RenderLevelStageEvent event){
        return new WorldSnapshot(event.getModelViewMatrix(),event.getProjectionMatrix(),event.getCamera().getPosition());
    }
    static NativeSolarMcFrame capture(WorldSnapshot snapshot,NativeSolarMcActorGraphBridge.Space space,int width,int height){
        return new NativeSolarMcFrame(snapshot.view,snapshot.projection,snapshot.origin,space,width,height);
    }
    private final Matrix4f sourceView,sourceProjection,sourceClipFromWorld,sourceInverseView;
    private final Matrix4f mcProjection,mcClipFromSource;
    private final float[] cameraSource;
    private final float[] offsetToCommon;
    float[] offsetToCommon(){return offsetToCommon;}
    private final int width,height;
    private final float horizontalFov;

    /** Menu cameras already use source axes and units. No world camera or
     * floating-origin conversion belongs to this display-owned view. */
    static NativeSolarMcFrame sourceView(Matrix4f view,Matrix4f projection,int width,int height){
        return new NativeSolarMcFrame(view,projection,width,height);
    }
    private NativeSolarMcFrame(Matrix4f view,Matrix4f projection,int width,int height){
        this.width=width;this.height=height;offsetToCommon=null;
        sourceView=new Matrix4f(view);sourceInverseView=new Matrix4f(view).invert();
        cameraSource=new float[]{sourceInverseView.m30(),sourceInverseView.m31(),sourceInverseView.m32(),1};
        mcProjection=new Matrix4f(projection);mcClipFromSource=new Matrix4f(projection).mul(view);
        sourceProjection=toSourceClip(projection);sourceClipFromWorld=new Matrix4f(sourceProjection).mul(view);
        horizontalFov=(float)(2.0*Math.atan(1.0/Math.abs(projection.m00())));
    }

    private NativeSolarMcFrame(RenderLevelStageEvent event,NativeSolarMcActorGraphBridge.Space space,
                              int actualTargetWidth,int actualTargetHeight) {
        this(Objects.requireNonNull(event).getModelViewMatrix(),event.getProjectionMatrix(),event.getCamera().getPosition(),space,actualTargetWidth,actualTargetHeight);
    }
    private NativeSolarMcFrame(Matrix4f actualWorldView,Matrix4f actualProjection,Vec3 eye,
                              NativeSolarMcActorGraphBridge.Space space,int actualTargetWidth,int actualTargetHeight) {
        this(actualWorldView,actualProjection,eye,space,actualTargetWidth,actualTargetHeight,null);
    }
    private NativeSolarMcFrame(Matrix4f actualWorldView,Matrix4f actualProjection,Vec3 eye,
                               NativeSolarMcActorGraphBridge.Space space,int actualTargetWidth,int actualTargetHeight,float[] offsetToCommon) {
        this.offsetToCommon=offsetToCommon;
        Objects.requireNonNull(actualWorldView);Objects.requireNonNull(actualProjection);Objects.requireNonNull(space);
        if(actualTargetWidth<1||actualTargetHeight<1)
            throw new IllegalArgumentException("A live MC render target is required");
        width=actualTargetWidth;height=actualTargetHeight;
        Vec3 sourceEye=space.positionFromMc(eye);
        cameraSource=new float[]{(float)sourceEye.x,(float)sourceEye.y,(float)sourceEye.z,1.0f};

        float sourceScale=(float)space.vectorFromMc(X_AXIS).length();
        sourceView=relativeView(actualWorldView,eye,space,sourceScale);
        sourceInverseView=new Matrix4f(sourceView).invert();
        mcProjection=new Matrix4f(actualProjection);
        //Scaling near/far along with the rigid view preserves the exact MC NDC
        //and depth image while depth reconstruction returns source distances.
        mcProjection.m32(mcProjection.m32()*sourceScale);
        mcClipFromSource=new Matrix4f(mcProjection).mul(sourceView);
        sourceProjection=toSourceClip(mcProjection);
        sourceClipFromWorld=new Matrix4f(sourceProjection).mul(sourceView);
        // Source flare placement uses horizontal FOV, then divides its tangent
        // by aspect for the vertical size. Read the actual event projection.
        horizontalFov=(float)(2.0*Math.atan(1.0/Math.abs(mcProjection.m00())));
    }

    private static Matrix4f relativeView(Matrix4f actualWorldView,Vec3 eye,NativeSolarMcActorGraphBridge.Space space,float sourceScale){
        // Subtract the double-precision MC eye before the conversion to floats.
        // Space is the same affine coordinate/unit bridge used by actors and audio.
        Vec3 origin=space.positionToMc(Vec3.ZERO).subtract(eye);
        Vec3 x=space.vectorToMc(X_AXIS);
        Vec3 y=space.vectorToMc(Y_AXIS);
        Vec3 z=space.vectorToMc(Z_AXIS);
        Matrix4f relative=new Matrix4f((float)x.x,(float)x.y,(float)x.z,0,
                (float)y.x,(float)y.y,(float)y.z,0,
                (float)z.x,(float)z.y,(float)z.z,0,
                (float)origin.x,(float)origin.y,(float)origin.z,1);
        //A source camera is rigid. Keep its axes unit length when MC and source
        //distance units differ; otherwise billboard axes cancel the unit bridge.
        return new Matrix4f(actualWorldView).mul(relative).scaleLocal(sourceScale);
    }
    static float[] historyClip(RenderLevelStageEvent event,NativeSolarMcActorGraphBridge.Space space){
        float scale=(float)space.vectorFromMc(X_AXIS).length();
        var projection=new Matrix4f(event.getProjectionMatrix());
        projection.m32(projection.m32()*scale);
        return toSourceClip(projection).mul(relativeView(event.getModelViewMatrix(),event.getCamera().getPosition(),space,scale)).get(new float[16]);
    }
    static NativeSolarMcFrame capture(RenderLevelStageEvent event,NativeSolarMcActorGraphBridge.Space space,
                                     int actualTargetWidth,int actualTargetHeight) {
        return new NativeSolarMcFrame(event,space,actualTargetWidth,actualTargetHeight);
    }
    static NativeSolarMcFrame captureHand(NativeSolarMcActorGraphBridge.Space space,int width,int height) {
        var camera=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera();
        var world=GuardianPoseSockets.currentWorldView().orElseThrow(()->new IllegalStateException("Current world camera is absent"));
        //GameRenderer leaves the actual hand projection installed through the
        //renderLevel tail. Vertices were captured beside that same hand draw.
        return new NativeSolarMcFrame(world,new Matrix4f(com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix()),camera.getPosition(),space,width,height);
    }
    /** Deferred held meshes retain the camera of their actual hand draw. Iris
     * and vanilla may restore a different projection before renderLevel tail. */
    static NativeSolarMcFrame captureHand(NativeSolarMcActorGraphBridge.Space space,int width,int height,
                                         NativeSkillHeldSourceCapture.Held held) {
        return new NativeSolarMcFrame(held.worldView(),held.projection(),held.cameraOrigin(),space,width,height);
    }
    int width(){return width;}
    int height(){return height;}
    float aspect(){return (float)width/height;}
    float horizontalFov(){return horizontalFov;}
    // Frame-owned read-only row. World-space shifts write their own rows.
    float[] cameraSource(){return cameraSource;}
    org.joml.Matrix4fc viewMatrix(){return sourceView;}
    org.joml.Matrix4fc inverseViewMatrix(){return sourceInverseView;}
    org.joml.Matrix4fc clipMatrix(){return sourceClipFromWorld;}
    float[] sourceView(){return sourceView.get(new float[16]);}
    float[] sourceProjection(){return sourceProjection.get(new float[16]);}
    float[] sourceClipFromWorld(){return sourceClipFromWorld.get(new float[16]);}
    float[] sourceInverseView(){return sourceInverseView.get(new float[16]);}
    float[] mcClipFromSource(){return mcClipFromSource.get(new float[16]);}
    float[] mcInverseClipToSource(){return new Matrix4f(mcClipFromSource).invert().get(new float[16]);}
    /** z_clip = a*z_view+b; w_clip = c*z_view+d. These are paired with
     * the captured MC depth image, whose normalized depth is (z_clip/w_clip+1)/2.
     */
    float[] mcDepthProjection(){return new float[]{mcProjection.m22(),mcProjection.m32(),mcProjection.m23(),mcProjection.m33()};}
    /** A3F50 publishes View1.y from the view's byte4.978E40 derives that
     * byte from (sourceCamera.flags110 & ~2)==0.97D0D0 admits that same
     * class to build a perspective matrix (homogeneousW=-z);97CD10's
     * orthographic class has homogeneousW=1. The MC bridge classifies its
     * actual captured projection, rather than inventing a material weight.
     * Only ordinary world/hand projections are admitted by this renderer;
     * this does not reconstruct every native camera flag bit. */
    float[] viewDepthAndProjectionParameters(){
        boolean perspective=mcProjection.m23()!=0f&&mcProjection.m33()==0f;
        // MC's existing D3D clip bridge puts its near plane at0. The last
        // two source lanes have no closed producer in this host adapter.
        return new float[]{0f,perspective?1f:0f,0f,0f};
    }

    /** Shader-consumed cb12 rows: VP columns0..3, inverse-view axes4..6,
     * inverse-view translation7. QueryD541 consumes0..5; flareAD1D/E/F and
     * auxiliaryD558 consume0..7. Larger shader banks need their own explicit
     * producers; allocating trailing zero rows would hide missing inputs.
     */
    float[] flareViewConstantBuffer(int vec4Count) {
        if(vec4Count<1||vec4Count>8)
            throw new IllegalArgumentException("Only the consumed flare view rows are mapped here");
        float[] rows=new float[vec4Count*4];
        Vector4f value=new Vector4f();
        for(int i=0;i<Math.min(vec4Count,4);i++) {
            sourceClipFromWorld.getColumn(i,value);put(rows,i,value);
        }
        for(int i=4;i<vec4Count;i++) {
            sourceInverseView.getColumn(i-4,value);put(rows,i,value);
        }
        return rows;
    }

    private static Matrix4f toSourceClip(Matrix4f mcMatrix) {
        Matrix4f result=new Matrix4f(mcMatrix);
        Vector4f value=new Vector4f();
        for(int i=0;i<4;i++) {
            result.getColumn(i,value);
            value.z=(value.z+value.w)*0.5f;
            result.setColumn(i,value);
        }
        return result;
    }
    private static void put(float[] rows,int row,Vector4f value) {
        int offset=row*4;rows[offset]=value.x;rows[offset+1]=value.y;
        rows[offset+2]=value.z;rows[offset+3]=value.w;
    }
}
