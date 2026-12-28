package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.render.NativeSubclassEffects;
import com.google.gson.*;
import net.minecraft.server.packs.resources.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.*;
import java.io.IOException;
import java.util.*;

/** Source scene definitions belong to a resource version. A page owns only its
 * clock and sampled poses; it never creates a gameplay ability or a world camera.
 * Source camera coordinates are X forward/Z up. MC clip geometry uses the
 * existing articulated body retarget, with an explicit inverse unit bridge. */
public final class NativeSubclassScene extends SimplePreparableReloadListener<NativeSubclassScene.Prepared> {
    public static final NativeSubclassScene INSTANCE=new NativeSubclassScene();
    record Key(GuardianClass kind,GuardianElement element) {}
    record Camera(Matrix4f actorFromCamera,float filmWidth,float focalLength,float near,float far,
                  float pointerGainX,float pointerGainY) {
        Matrix4f view(){return view(0,0,1);}
        Matrix4f view(float pointerX,float pointerY,float referenceAspect){
            var eye=actorFromCamera.getTranslation(new Vector3f());
            var forward=actorFromCamera.transformDirection(new Vector3f(1,0,0)).normalize();
            var up=actorFromCamera.transformDirection(new Vector3f(0,0,1)).normalize();
            // 7D2D66..7D3063, including its native 0.075 factor. Gains are
            // authored CUI1043/1044 times the selected input-profile expression.
            float distance=eye.length();
            var right=new Vector3f(forward).cross(up).normalize();
            eye.fma(distance*pointerX*.075f*pointerGainX*referenceAspect,right)
                    .fma(-distance*pointerY*.075f*pointerGainY,up);
            return new Matrix4f().lookAt(eye,new Vector3f(eye).add(forward),up);
        }
        Matrix4f projection(int width,int height){
            return projection(width,height,width);
        }
        Matrix4f projection(int width,int height,int referenceWidth){
            // 7233D0 / 7D2AF0: width/referenceWidth scales the film gate.
            float aspect=(float)width/height;
            float gate=filmWidth*((float)width/referenceWidth);
            float vertical=2*(float)java.lang.Math.atan2(gate/aspect*.5f,focalLength);
            // JOML emits GL [-1,1] depth, the explicit inverse of the source
            // D3D [0,1] projection. Do not replace the lens with MC's world FOV.
            return new Matrix4f().perspective(vertical,aspect,near,far);
        }
    }
    /** CUI coordinates are normalized to the authored canvas height. The
     * cinematic texture is a child rectangle, not the full page framebuffer. */
    record Viewport(float x,float y,float width,float height,float density,float gateWidth) {
        Viewport(float x,float y,float width,float height,float density){this(x,y,width,height,density,width);}
        Viewport(float x,float y,float width,float height){this(x,y,width,height,1);}

        // The inset of 80C0E4A3/2122 anchors the authored film gate, not a
        // clipping plane. Retain the original right overscan for the MC arms
        // and particles. A single off-axis projection covers the union.
        static Viewport subclass(float x,float y,float width,float height){
            float left=java.lang.Math.min(x,(1920-192)/1080f-width);
            return new Viewport(left,y,width+(x-left),height,1,width);
        }
        Matrix4f projection(Camera camera,int pixels,int rows,int reference){
            if(gateWidth==width)return camera.projection(pixels,rows,reference);
            int gatePixels=java.lang.Math.max(1,java.lang.Math.round(pixels*(gateWidth/width)));
            var lens=camera.projection(pixels,rows,gatePixels);
            return lens.m20(1f-(float)gatePixels/pixels);
        }
    }
    // Constant MC mannequin calibration in actor space, shared by every
    // element using this clip. No changes to authored cameras or FX tracks.
    record Registration(Matrix4f actor,float upper,float lower,float step,float[][] deltas) {
        private int frame(float tick){return java.lang.Math.min((int)(tick/step),deltas.length-2);}
        private float mix(float tick,int i){return java.lang.Math.clamp(tick/step-i,0,1);}
        Vector3f offset(float tick,int column){
            int i=frame(tick);float a=mix(tick,i);var x=deltas[i];var y=deltas[i+1];
            return new Vector3f(x[column]+a*(y[column]-x[column]),
                    x[column+1]+a*(y[column+1]-x[column+1]),x[column+2]+a*(y[column+2]-x[column+2]));
        }
        Matrix4f model(float tick){return new Matrix4f().translation(offset(tick,0)).mul(actor);}
        private static Vector3f vector(JsonObject data,String name)throws IOException{
            var v=data.getAsJsonArray(name);
            return new Vector3f(finite(v.get(0)),finite(v.get(1)),finite(v.get(2)));
        }
        static Registration read(JsonObject clip)throws IOException{
            var data=clip.getAsJsonObject("menu_registration");
            var actor=new Matrix4f().translation(vector(data,"translation"))
                    .scale(positive(data.get("scale"))).mul(standingModel());
            var rows=data.getAsJsonArray("deltas");
            float step=positive(data.get("step_ticks"));
            var deltas=new float[rows.size()][9];
            for(int i=0;i<rows.size();i++){
                var row=rows.get(i).getAsJsonArray();
                for(int k=0;k<9;k++)deltas[i][k]=finite(row.get(k));
            }
            return new Registration(actor,positive(data.get("upper")),positive(data.get("lower")),step,deltas);
        }
    }
    // Current camera scalar output +08/+0c/+10/+14. The depth filter on
    // this host interprets the ordered planes as two focus ramps.
    record Focus(float front,float start,float end,float back){
        static Focus read(JsonObject camera)throws IOException{
            var a=camera.getAsJsonArray("focus_planes");
            var f=new Focus(positive(a.get(0)),positive(a.get(1)),positive(a.get(2)),positive(a.get(3)));
            return f;
        }
    }
    record Definition(Key key,String cinematic,String actor,String effectActor,
                      GuardianMotionClips.Clip body,Camera camera,float modelPixelsPerSourceUnit,
                      double loopSeconds,String effectDefinition,Viewport viewport,Registration registration,Focus focus) {
        float sampleTime(double seconds){return (float)((seconds%loopSeconds)*20);}
        Matrix4f sourceFromModel(float tick){return registration.model(tick);}
    }

    // MC adapter. The retargeter's pelvis-to-foot conversion applies to authored
    // track offsets only. A standing skin is 32 pixels high with its feet at 24.
    static Matrix4f standingModel(){
        // PlayerRenderer.scale in MC 1.21.1 multiplies the 1/16 model
        // units by .9375. The entity collision box is not a render scale.
        float unit=.9375f/16;
        float s=16*unit;
        return new Matrix4f().zero().m20(-s).m01(s).m12(-s).m32(24*unit).m33(1);
    }
    record Dispatch(NativeSubclassTransitions.Layout tracks,float pivotX,float pivotY,String enter,String exit) {}
    // Only the decoded loop and private registration source survive a reload.
    // Each generation still constructs its own matrices and correction arrays.
    private record Loop(GuardianMotionClips.Clip clip,JsonObject metadata) {}
    private static final com.atlanticpho.destiny2mod.client.PreparedJson<Loop> loops=
            new com.atlanticpho.destiny2mod.client.PreparedJson<>(reader->{
                var metadata=new JsonObject();
                var clip=GuardianMotionClips.read(reader,metadata);
                metadata.keySet().retainAll(java.util.Set.of("menu_registration","source_last_key_tick"));
                return new Loop(clip,metadata);
            });
    record Prepared(Map<ResourceLocation,Loop> sources,Map<Key,Definition> definitions,Dispatch dispatch,NativeCharacterScene.Prepared character,NativeCharacterPages.Prepared pages,NativeSubclassBody.Models models) {}
    private static volatile Prepared current=new Prepared(Map.of(),Map.of(),null,null,null,null);
    private static long generation;
    @Override protected Prepared prepare(ResourceManager manager,ProfilerFiller profiler){
        var definitions=new HashMap<Key,Definition>();
        var clips=new HashMap<ResourceLocation,Loop>();
        var previous=current.sources();
        var registrations=new HashMap<ResourceLocation,Registration>();
        for(var entry:manager.listResources("native_skills/subclass_scenes",id->id.getPath().endsWith("/scene.json")).entrySet()){
            try(var reader=entry.getValue().openAsReader()){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                var key=new Key(GuardianClass.valueOf(root.get("guardian_class").getAsString()),GuardianElement.valueOf(root.get("element").getAsString()));
                var clipId=ResourceLocation.parse(root.get("body_clip_file").getAsString());
                var pose=clips.get(clipId);
                if(pose==null){
                    pose=loops.read(manager.getResourceOrThrow(clipId),clipId.toString());
                    registrations.put(clipId,Registration.read(pose.metadata()));
                    clips.put(clipId,pose);
                }
                var body=pose.clip();
                var source=root.getAsJsonObject("camera");
                var values=source.getAsJsonArray("actor_from_camera_columns");
        var matrix=new Matrix4f();
        for(int i=0;i<16;i++)matrix.set(i/4,i%4,finite(values.get(i)));
        var camera=new Camera(matrix.determineProperties(),positive(source.get("film_width_mm")),positive(source.get("focal_length_mm")),positive(source.get("near")),positive(source.get("far")),
                        finite(source.get("mouse_pan_gain_x")),finite(source.get("mouse_pan_gain_y")));
                double loop=root.get("body_loop_seconds").getAsDouble();
                var region=root.getAsJsonObject("viewport");
                var viewport=Viewport.subclass(finite(region.get("x")),finite(region.get("y")),positive(region.get("width")),positive(region.get("height")));
                var definition=new Definition(key,root.get("cinematic").getAsString(),root.get("actor").getAsString(),root.get("effect_actor").getAsString(),body,camera,
                        positive(root.get("model_pixels_per_source_unit")),loop,root.has("effect_definition")?root.get("effect_definition").getAsString():null,viewport,registrations.get(clipId),Focus.read(source));
                definitions.put(key,definition);
            }catch(Exception error){throw new IllegalStateException("Cannot prepare native menu scene "+entry.getKey(),error);}
        }
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/subclass_scene_dispatch.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var data=JsonParser.parseReader(reader).getAsJsonObject();var pivot=data.getAsJsonArray("pivot");
            var dispatch=new Dispatch(NativeSubclassTransitions.prepare(data).get("menu_scene"),finite(pivot.get(0)),finite(pivot.get(1)),data.get("entry_event").getAsString(),data.get("exit_event").getAsString());
            var character=NativeCharacterScene.prepare(manager);var pages=NativeCharacterPages.prepare(manager);
            return new Prepared(Map.copyOf(clips),Map.copyOf(definitions),dispatch,character,pages,NativeSubclassBody.prepare());
        }catch(IOException error){throw new java.io.UncheckedIOException("Menu scene dispatch",error);}
    }
    static float finite(JsonElement value){float result=value.getAsFloat();if(!Float.isFinite(result))throw new IllegalArgumentException("Nonfinite scene value");return result;}
    static float positive(JsonElement value){float result=finite(value);if(result<=0)throw new IllegalArgumentException("Nonpositive scene quantity");return result;}
    @Override protected void apply(Prepared prepared,ResourceManager manager,ProfilerFiller profiler){
        NativeSubclassBody.apply(prepared.models);current=prepared;NativeCharacterScene.apply(prepared.character);prepareViewport();generation++;
    }
    static NativeCharacterPages.Prepared characterPages(){return current.pages;}
    /** Called on resource apply and page initialization/resize, never by draw. */
    public static void prepareViewport(){
        var viewports=new ArrayList<Viewport>();for(var definition:current.definitions.values())viewports.add(definition.viewport);
        if(current.character!=null){
            viewports.add(current.character.viewport());
            var inspection=GuiRenderResources.inspection();
            var rect=inspection.camera();
            NativeSubclassBody.inspectionRegion=new Viewport(rect[0]/1080f,rect[1]/1080f,rect[2]/1080f,
                    rect[3]/1080f,inspection.resolution_scale());
            viewports.add(NativeSubclassBody.inspectionRegion);
        }
        NativeSubclassBody.prepareTargets(viewports,current.character==null?null:current.character.viewport());
    }
    /** The imported 80A9F5A2 cinematic uses one captured transition owner in
     * both character and subclass pages. No page-specific camera substitute. */
    static final class Transition {
        private boolean exiting;
        private Dispatch dispatch;
        private NativeSubclassTransitions.Instance transition;
        private int xSlot,ySlot,sxSlot,sySlot,alphaSlot,visibleSlot;
        void prepare(long now){
            if(dispatch==current.dispatch)return;
            dispatch=current.dispatch;transition=dispatch.tracks.instance();
            xSlot=dispatch.tracks.index(6,NativeSubclassTransitions.X);ySlot=dispatch.tracks.index(6,NativeSubclassTransitions.Y);
            sxSlot=dispatch.tracks.index(6,NativeSubclassTransitions.SCALE_X);sySlot=dispatch.tracks.index(6,NativeSubclassTransitions.SCALE_Y);
            alphaSlot=dispatch.tracks.index(6,NativeSubclassTransitions.ALPHA);visibleSlot=dispatch.tracks.index(8,0x2F4EF26BL);
            transition.play(exiting?dispatch.exit:dispatch.enter,now*1e-6);
        }
        void advance(long now){prepare(now);transition.advance(now*1e-6);}
        void event(String event,long now){prepare(now);transition.play(event,now*1e-6);}
        boolean visible(){return transition.value(visibleSlot)!=0;}
        float opacity(){return transition.value(alphaSlot);}
        Matrix4f matrix(){
            float px=dispatch.pivotX*360,py=dispatch.pivotY*360;
            return new Matrix4f().translation(transition.value(xSlot)*360+px,transition.value(ySlot)*360+py,0)
                    .scale(transition.value(sxSlot),transition.value(sySlot),1).translate(-px,-py,0);
        }
        void requestExit(long now){if(exiting)return;prepare(now);exiting=true;transition.play(dispatch.exit,now*1e-6);}
        boolean exitComplete(long now){if(!exiting)return false;advance(now);return !transition.running();}
    }
    /** A resize keeps this owner and its clock. A branch change replaces both
     * actors together. Closing releases instance state, never shared resources. */
    public static final class Display implements AutoCloseable {
        private Definition definition;
        private NativeSubclassEffects.Display effects;
        private long resourceVersion=-1,started;
        private boolean closed;
        private final Transition transition=new Transition();
        private void openEffects(){
            effects=definition==null||definition.effectDefinition==null?null:NativeSubclassEffects.open(definition.effectDefinition);
            if(effects!=null)effects.bindMannequin(Integer.parseUnsignedInt(definition.actor,16),Integer.parseUnsignedInt(definition.effectActor,16));
        }
        public void select(GuardianClass kind,GuardianElement element,long now){
            if(closed)throw new IllegalStateException("Closed subclass display");
            transition.prepare(now);
            var selected=current.definitions.get(new Key(kind,element));
            if(definition!=selected||resourceVersion!=generation){
                if(effects!=null)effects.close();
                definition=selected;resourceVersion=generation;started=-1;
                openEffects();
            }
        }
        public void draw(net.minecraft.client.gui.GuiGraphics graphics,int width,int height,int mouseX,int mouseY,long now){
            if(definition==null)return; // No other branch's pose is substituted.
            transition.advance(now);
            if(!transition.visible())return;
            if(started==-1)started=now;
            double seconds=(now-started)*1e-9;
            if(definition.effectDefinition!=null&&(effects==null||effects.closed()))openEffects();
            // MC pointer adapter: normalize the actual page viewport, with the
            // source FE9320 clamp. The page does not borrow the world camera.
            float scale=java.lang.Math.min(width/640f,height/360f);
            float x=java.lang.Math.clamp((mouseX-width*.5f)/(320*scale),-1,1);
            float y=java.lang.Math.clamp((mouseY-height*.5f)/(180*scale),-1,1);
            var view=definition.camera.view(x,y,640f/360);
            // 2115 stretches 4 to the overscan area; 5 then centers the canvas.
            NativeSubclassBody.draw(graphics,definition,definition.sampleTime(seconds),view,effects,seconds,transition.matrix(),transition.opacity());
        }
        public void requestExit(long now){if(!closed)transition.requestExit(now);}
        public boolean exitComplete(long now){return transition.exitComplete(now);}
        @Override public void close(){if(effects!=null)effects.close();effects=null;closed=true;definition=null;}
    }
    private NativeSubclassScene(){}
}
