package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Shared MC view/environment input for every pass of a complete grenade.
 * Host camera, fog, sunlight and exposure are named here rather than emulating
 * Destiny's global scene memory. Authored per-work inputs stay with their work.
 */
final class NativeSolarMcFrameBindings {
    record Environment(float seconds,float deltaSeconds,float exposure,float fogStart,float fogRange,
                       float[] fogColour,float[] sunDirection,float[] sunColour,float sunIntensity,
                       float[] attractionGridTransform) {
        Environment {
            if(!Float.isFinite(seconds)||!Float.isFinite(deltaSeconds)||deltaSeconds<0||!(exposure>0))
                throw new IllegalArgumentException("Actual MC clock and exposure required");
            // Only RenderSystem owns a mutable source array. Capture it once below.
            // The remaining rows are owned by this frame and shared across clocks.
        }
        Environment withClock(float seconds,float delta){
            return new Environment(seconds,delta,exposure,fogStart,fogRange,fogColour,sunDirection,sunColour,sunIntensity,attractionGridTransform);
        }
        /** The existing MC framebuffer uses unit exposure. Photon/Iris may
         * supply their live exposure when composing an HDR framebuffer instead.
         * MC has no external particle-attractor registry. The grenade's own
         * category22 field replaces the base transform before GPU particles
         * bind their inputs, after all live casts publish this frame's field.
         */
        static Environment capture(NativeSolarMcActorGraphBridge.Space space,float seconds,float delta,
                                   float partialTick,float actualExposure) {
            Minecraft mc=Minecraft.getInstance();var level=Objects.requireNonNull(mc.level);
            float angle=level.getSunAngle(partialTick);
            double cosine=Math.cos(angle);
            Vec3 sun=space.directionFromMc(new Vec3(-Math.sin(angle),cosine,0));
            float sky=Math.max(0,(float)cosine);
            float[] fog=RenderSystem.getShaderFogColor().clone();
            float scale=(float)space.vectorFromMc(NativeSolarMcFrame.X_AXIS).length();
            float start=RenderSystem.getShaderFogStart()*scale,end=RenderSystem.getShaderFogEnd()*scale;
            float weather=1-level.getRainLevel(partialTick)*0.75f;
            return new Environment(seconds,delta,actualExposure,start,Math.max(0,end-start),fog,
                    new float[]{(float)sun.x,(float)sun.y,(float)sun.z,0},
                    new float[]{1,1,1,1},sky*weather,new float[]{0,0,1,1});
        }
    }
    static final class Frame {
        // Resized views belong to exactly one immutable frame. Several passes
        // may request the same target, even when another size intervenes.
        private Resized resized;
        private Viewport world;
        private record Resized(int width,int height,NativeSolarMcFrameBindings owner,Frame frame,Resized next) {}
        private final NativeSolarMcFrame camera;
        private final Environment environment;
        private final Map<String,float[]> scalarProviders,vertexBuffers,pixelBuffers,computeBuffers;
        Frame(NativeSolarMcFrame camera,Environment environment,Map<String,float[]> scalars,
              Map<String,float[]> vertex,Map<String,float[]> pixel,Map<String,float[]> compute) {
            this(camera,environment,scalars,vertex,pixel,compute,false);
        }
        // Only capture and viewport may transfer freshly created rows or
        // borrow read-only rows from the parent for this same render frame.
        private Frame(NativeSolarMcFrame camera,Environment environment,Map<String,float[]> scalars,
                      Map<String,float[]> vertex,Map<String,float[]> pixel,Map<String,float[]> compute,boolean owned) {
            this.camera=camera;this.environment=environment;
            scalarProviders=owned?NativeRenderBindings.snapshot(scalars):NativeRenderBindings.copyRows(scalars);
            vertexBuffers=owned?NativeRenderBindings.snapshot(vertex):NativeRenderBindings.copyRows(vertex);
            pixelBuffers=owned?NativeRenderBindings.snapshot(pixel):NativeRenderBindings.copyRows(pixel);
            computeBuffers=owned?NativeRenderBindings.snapshot(compute):NativeRenderBindings.copyRows(compute);
        }
        // Extend a single captured frame. Only newly supplied rows change
        // ownership here. The parent and its values are immutable for this frame.
        Frame extend(Map<String,float[]> combinedScalars,Map<String,float[]> vertex,
                     Map<String,float[]> pixel,Map<String,float[]> compute){
            return new Frame(camera,environment,combinedScalars,
                    NativeRenderBindings.overlay(vertexBuffers,vertex),NativeRenderBindings.overlay(pixelBuffers,pixel),
                    NativeRenderBindings.overlay(computeBuffers,compute),true);
        }
        Frame withHandView(Frame hand){
            return new Frame(hand.camera, hand.environment,
                    NativeRenderBindings.overlay(scalarProviders,hand.scalarProviders),
                    NativeRenderBindings.overlay(vertexBuffers,hand.vertexBuffers),
                    NativeRenderBindings.overlay(pixelBuffers,hand.pixelBuffers),
                    computeBuffers,true);
        }
        NativeSolarMcFrame camera(){return camera;}
        Environment environment(){return environment;}
        Map<String,float[]> scalarProviders(){return scalarProviders;}
        Map<String,float[]> vertexBuffers(){return vertexBuffers;}
        Map<String,float[]> pixelBuffers(){return pixelBuffers;}
        Map<String,float[]> computeBuffers(){return computeBuffers;}
    }
    private final Map<String,NativeSolarSourceTfx.Prepared> view;
    private final NativeSolarOriginalMath math;

    /** The four owned CPU consumers use scene135 only as an RGB-gradient
     * selector. MC has no original player/settings object; the retained
     * 10A7570 absent-object branch returns zero. Select that authored baseline,
     * while retaining the source gradient evaluation. The original setting's
     * semantic name is deliberately not inferred from its byte offset.
     */
    static float[] sceneVector135(){return new float[]{0,0,0,0};}

    NativeSolarMcFrameBindings(NativeSolarSourceAssets assets,NativeSolarOriginalMath math) {
        view=assets.framePrograms("view");
        this.math=Objects.requireNonNull(math);
    }

    Frame capture(NativeSolarMcFrame camera,Environment environment) {
        var originalClock=NativeFistsSourceHostScalars.mcWorld(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        return capture(camera,environment,originalClock.bridgedSourceTicks());
    }
    /** Menus supply their display clock; they do not borrow a paused world's ordinal. */
    Frame capture(NativeSolarMcFrame camera,Environment environment,long ownerClock) {
        Map<String,float[]> p=new HashMap<>();
        scalar(p,"1:0:float",environment.seconds());scalar(p,"1:1:float",environment.seconds());
        // Actual Frame float3 is a different original host clock, modulo420s.
        // The caller supplies its owning clock: world across casts, display across menu actors.
        scalar(p,"1:3:float",NativeFistsSourceHostScalars.originalFrameFloat3(ownerClock));
        scalar(p,"1:7:float",environment.exposure());scalar(p,"1:9:float",environment.exposure());
        //A4890 stores argument2 at Frame+20 and powf(2,argument2) at+1C.
        //The actual MC linear exposure therefore determines this exponent.
        scalar(p,"1:8:float",(float)(Math.log(environment.exposure())/Math.log(2.0)));
        p.put("1:24:vec4",environment.attractionGridTransform());
        // Native33394/3339A use x only to enable derivative-based material AA.
        // The MC renderer enables that branch; the other lanes are not consumed.
        p.put("1:26:vec4",new float[]{1,0,0,0});
        scalar(p,"2:0:float",camera.width());scalar(p,"2:1:float",camera.height());
        p.put("2:1:vec4",camera.viewDepthAndProjectionParameters());
        p.put("2:2:vec4",camera.cameraSource());
        p.put("2:3:vec4",new float[4]); // Fixed cast-local origin: no floating-origin displacement.
        p.put("2:4:mat4",camera.sourceView());
        p.put("2:8:mat4",p.get("2:4:mat4"));p.put("2:12:mat4",camera.sourceInverseView());
        p.put("2:20:mat4",camera.sourceClipFromWorld());
        Matrix4f inverseClip=new Matrix4f().set(p.get("2:20:mat4")).invert();
        p.put("2:32:mat4",inverseClip.get(new float[16]));
        // View[36] unprojects normalized, top-left UVs. The Juggernaut PS
        // scales SV_POSITION by inverse dimensions and cb0[1] first, then
        // divides by w and subtracts the world point from the camera.
        var uvToClip=new Matrix4f().scaling(2f,-2f,1f).setTranslation(-1f,1f,0f);
        p.put("2:36:mat4",inverseClip.mul(uvToClip,uvToClip).get(new float[16]));
        pixelMatrices(inverseClip,camera.width(),camera.height(),p);
        float[] projection=camera.mcDepthProjection();
        float near=projection[1]/(projection[0]+projection[2]);
        float far=projection[1]/(projection[0]-projection[2]);
        // Standard MC perspective produces positive near/far distances.
        near=Math.abs(near);far=Math.abs(far);
        if(!(near>0)||!(far>near))throw new IllegalArgumentException("Unsupported actual MC perspective depth projection");
        float cotangent=(float)(1/Math.tan(camera.horizontalFov()*0.5f));
        p.put("3:0:vec4",new float[]{1/near,1/far-1/near,cotangent,1});
        // Original E6A7 pixel evaluates y*(a*y*y+b*y+c) only when w>0.
        // MC/Iris owns final scene colour processing; this source facility adds
        // no second polynomial. Identity coefficients and disabled control are
        // explicit MC environment quantities, not a captured D2 Postprocess tuple.
        p.put("38:12:vec4",new float[]{0,0,1,0});

        // These global-channel uses are concrete shader consumers: normalized
        // distance fog, directional scene illumination and surface response.
        // Their values belong to the MC environment, not the grenade resource.
        scalar(p,"global_channel:37",environment.fogStart());scalar(p,"global_channel:41",environment.fogRange());
        p.put("global_channel:98",environment.sunDirection());
        p.put("global_channel:9",environment.sunColour());scalar(p,"global_channel:8",environment.sunIntensity());
        // E6AEB9EC is shared by the particle VM and material gradients.
        p.put("global_channel:135",sceneVector135());
        scalar(p,"global_channel:145",environment.exposure());
        scalar(p,"global_channel:83",1);scalar(p,"global_channel:84",1);
        p.put("global_channel:10",environment.fogColour());
        // MC scene surface controls: unit fog opacity/illumination and a
        // standard smooth environment response, kept explicit for its host.
        scalar(p,"global_channel:25",1);scalar(p,"global_channel:26",1);scalar(p,"global_channel:35",1);

        float[] frameRows=new float[56];
        frameRows[0]=environment.seconds();frameRows[1]=environment.deltaSeconds();
        //97DD30 ->190CFB0 ->190E480 uploads Frame scope0 at CB13.
        //A4890 supplies A=pow2(EV_A), B=pow2(EV_B), R=B/A; the
        //original GPU row1 is [A,16*R,A,R]. MC currently supplies the
        //same host exposure for A and B, so R=1. It is not an emissive
        //gain: pixel readers multiplying x*w receive B once.
        frameRows[4]=environment.exposure();frameRows[5]=16;
        frameRows[6]=environment.exposure();frameRows[7]=1;
        //A4890 copies immutable0218C970=(1,1,0,1) to Frame+1C0;
        //190E480 uploads that vector unchanged as CB13 row4. Well F783/F78A
        //use y as exp2(log2(NdotView)*y), rather than an additive bias.
        frameRows[16]=1;frameRows[17]=1;frameRows[18]=0;frameRows[19]=1;
        frameRows[22]=65504; // Finite RGB ceiling of the actual RGBA16F intermediates.
        //These are explicit host inputs. Any additional consumed lane needs
        //its reader checked before being classified as transport padding.
        var vertex=Map.of("C_cb12",bindView("Vertex",p),"C_cb13",frameRows);
        var pixel=Map.of("C_cb12",bindView("Pixel",p),"C_cb13",frameRows);
        return new Frame(camera,environment,p,vertex,pixel,pixel,true);
    }

    private float[] bindView(String stage,Map<String,float[]> providers) {
        return NativeSolarSourceTfx.bind(view.get(stage),providers,math);
    }
    /** C32C7E/C32C7A/C3659E/C3671A and the selected rigid overrides
     * subtract cb12[7] before multiplying only VP columns0..2, then add
     * cb12[14]. That last row is a clip-space offset, not View.translation.
     * Keep this consumer-specific adapter out of the accepted particle/skin views. */
    static float[] rigidModelVertexRows(Frame frame) {
        float[] rows=frame.vertexBuffers().get("C_cb12").clone();
        if(rows.length<60)throw new IllegalArgumentException("Rigid model requires the actual source view rows");
        for(int lane=0;lane<4;lane++)
            rows[56+lane]=((rows[lane]*rows[28]+rows[4+lane]*rows[29])+rows[8+lane]*rows[30])+rows[12+lane];
        return rows;
    }
    /** 978540/A4A80: preserve the camera and projection while publishing the
     * current raster viewport and its pixel-to-world matrices. The temporary
     * view belongs to one pass; returning never mutates the parent frame.
     */
    Frame viewport(Frame parent,int width,int height) {
        for(var hit=parent.resized;hit!=null;hit=hit.next())
            if(hit.owner()==this&&hit.width()==width&&hit.height()==height)return hit.frame();
        var current=viewport(parent.scalarProviders(),width,height);
        var vertex=NativeRenderBindings.overlay(parent.vertexBuffers(),Map.of("C_cb12",current.vertex()));
        var pixel=NativeRenderBindings.overlay(parent.pixelBuffers(),Map.of("C_cb12",current.pixel()));
        var result=new Frame(parent.camera(),parent.environment(),current.providers(),vertex,pixel,parent.computeBuffers(),true);
        parent.resized=new Frame.Resized(width,height,this,result,parent.resized);
        return result;
    }
    record Viewport(Map<String,float[]> providers,float[] vertex,float[] pixel) {
        NativeSolarMcParticleRenderer.Inputs apply(NativeSolarMcParticleRenderer.Inputs source,boolean isVertex,Map<String,Object> resources){
            return new NativeSolarMcParticleRenderer.Inputs(providers,
                    NativeRenderBindings.overlay(source.buffers(),Map.of("C_cb12",isVertex?vertex:pixel)),resources,source.materialBuffer());
        }
    }
    Viewport viewport(Map<String,float[]> parent,int width,int height) {
        var values=new HashMap<String,float[]>();
        pixelRows(parent,width,height,values);
        return evaluate(NativeRenderBindings.overlay(parent,values));
    }
    private Viewport evaluate(Map<String,float[]> providers){
        return new Viewport(providers,bindView("Vertex",providers),bindView("Pixel",providers));
    }
    private static void pixelRows(Map<String,float[]> parent,int width,int height,Map<String,float[]> out){
        Matrix4f inverseClip=new Matrix4f().set(Objects.requireNonNull(parent.get("2:20:mat4"),"Actual cast clip matrix required")).invert();
        pixelRows(inverseClip,width,height,out);
    }
    private static void pixelRows(Matrix4f inverseClip,int width,int height,Map<String,float[]> out){
        if(width<1||height<1)throw new IllegalArgumentException("Positive source viewport required");
        scalar(out,"2:0:float",width);scalar(out,"2:1:float",height);
        pixelMatrices(inverseClip,width,height,out);
    }
    private static void pixelMatrices(Matrix4f inverseClip,int width,int height,Map<String,float[]> out){
        Matrix4f pixelToClip=new Matrix4f().scaling(2f/width,-2f/height,1).setTranslation(-1,1,0);
        float[] pixelToWorld=inverseClip.mul(pixelToClip).get(new float[16]);
        out.put("2:28:mat4",pixelToWorld);out.put("2:40:mat4",pixelToWorld);
    }

    // A shared binding owns exactly one grid, origin and camera. Source view
    // programs read scope 2. The emitter (26), particle (27), object and
    // rigid (8) values are applied to each draw and cannot change that view.
    Viewport worldViewport(NativeSolarMcSharedBindings.Frame shared){
        var frame=shared.values();
        if(frame.world==null){
            var delta=worldCamera(frame.scalarProviders(),shared.originToWorld());
            delta.putAll(shared.worldGridValues());
            pixelRows(delta,frame.camera().width(),frame.camera().height(),delta);
            var providers=NativeRenderBindings.duringBind(frame.scalarProviders(),delta);
            frame.world=new Viewport(delta,bindView("Vertex",providers),bindView("Pixel",providers));
        }
        return frame.world;
    }
    static Map<String,float[]> worldCamera(Map<String,float[]> local,float[] shift){
        Map<String,float[]> world=new HashMap<>();
        float[] eye=local.get("2:2:vec4").clone();
        for(int axis=0;axis<3;axis++)eye[axis]+=shift[axis];
        world.put("2:2:vec4",eye);
        var src=new Matrix4f();
        float x=shift[0],y=shift[1],z=shift[2];
        world.put("2:8:mat4",src.set(local.get("2:8:mat4")).translate(-x,-y,-z).get(new float[16]));
        world.put("2:20:mat4",src.set(local.get("2:20:mat4")).translate(-x,-y,-z).get(new float[16]));
        var move=new Matrix4f().translation(x,y,z);
        world.put("2:12:mat4",move.mul(src.set(local.get("2:12:mat4")),src).get(new float[16]));
        world.put("2:32:mat4",move.mul(src.set(local.get("2:32:mat4")),src).get(new float[16]));
        return world;
    }
    private static float[] worldRigid(Map<String,float[]> local,float[] shift){
        float[] rigid=local.get("8:0:mat4").clone();
        for(int axis=0;axis<3;axis++)rigid[12+axis]+=shift[axis];
        return rigid;
    }
    static Map<String,float[]> worldRasterScalars(Map<String,float[]> local,float[] shift,Map<String,float[]> world) {
        return NativeRenderBindings.overlay(NativeRenderBindings.overlay(local,world),
                Map.of("8:0:mat4",worldRigid(local,shift)));
    }

    record FieldInputs(NativeSolarMcParticleRenderer.Inputs vertex,NativeSolarMcParticleRenderer.Inputs pixel){}
    FieldInputs fieldInputs(NativeSolarMcParticleCollector.Raster raster,NativeSolarMaterialGl.Framebuffer output,
                            org.joml.Matrix4fc commonView,org.joml.Matrix4fc projection,float[] eye,boolean positionOutput){
        var vertex=raster.vertex();var pixel=raster.pixel();
        var vs=fieldView(vertex,output,commonView,projection,eye);
        var ps=vertex.scalars()==pixel.scalars()?vs:fieldView(pixel,output,commonView,projection,eye);
        var resources=pixel.resources();
        // Only the position output has an origin shift. Signed force and
        // height fields use exactly the incoming resource bindings.
        if(positionOutput){
            var castEye=pixel.scalars().get("2:2:vec4");
            resources=NativeRenderBindings.overlay(resources,Map.of("mc:field_output_shift",
                    new float[]{eye[0]-castEye[0],eye[1]-castEye[1],eye[2]-castEye[2]}));
        }
        return new FieldInputs(vs.apply(vertex,true,vertex.resources()),ps.apply(pixel,false,resources));
    }
    private Viewport fieldView(NativeSolarMcParticleRenderer.Inputs source,NativeSolarMaterialGl.Framebuffer output,
                               org.joml.Matrix4fc commonView,org.joml.Matrix4fc projection,float[] eye){
        float[] castEye=Objects.requireNonNull(source.scalars().get("2:2:vec4"),"Actual cast camera required");
        var view=new Matrix4f(commonView).translate(eye[0]-castEye[0],eye[1]-castEye[1],eye[2]-castEye[2]);
        var inverse=new Matrix4f(view).invert();var clip=new Matrix4f(projection).mul(view);
        var delta=new HashMap<String,float[]>();
        delta.put("2:2:vec4",new float[]{inverse.m30(),inverse.m31(),inverse.m32(),1});
        delta.put("2:8:mat4",view.get(new float[16]));delta.put("2:12:mat4",inverse.get(new float[16]));
        delta.put("2:20:mat4",clip.get(new float[16]));
        clip.invert();
        delta.put("2:32:mat4",clip.get(new float[16]));
        pixelRows(clip,output.originalWidth(),output.originalHeight(),delta);
        return evaluate(NativeRenderBindings.overlay(source.scalars(),delta));
    }
    static void scalar(Map<String,float[]> values,String key,float value){values.put(key,new float[]{value,value,value,value});}
}
