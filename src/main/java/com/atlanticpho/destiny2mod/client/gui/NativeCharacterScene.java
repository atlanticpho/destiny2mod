package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.armor.*;
import net.minecraft.world.item.ItemStack;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.render.NativeSubclassEffects;
import com.google.gson.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix4f;
import java.io.IOException;
import java.util.*;

/** Main character viewport A4E83E6E/80A5E7C3, not the equipment-detail scene.
 * Reload owns clips and dispatch definitions. A displayed page owns only its
 * action state, clock and random seed. No world-player animation is queried. */
final class NativeCharacterScene {
    record Clip(GuardianMotionClips.Clip pose,double seconds) {}
    record Choice(Clip clip,float cumulativeWeight) {}
    record State(String action,boolean loop,double blend,double timer,int next) {}
    record Prepared(NativeSubclassScene.Viewport viewport,NativeSubclassScene.Camera camera,
                    Matrix4f sourceFromModel,Map<String,Map<String,List<Choice>>> variants,
                    Map<Integer,State> states,int initialState,String bodyType,String effectDefinition,
                    GuardianGhostPreview.Prepared ghost,Map<ArmorSlot,Inspection> inspection) {}
    private static Prepared current;

    // MC full-body framing: position the completed character layer, keeping
    // the entire original render target for limbs, the Ghost and its effects.
    static NativeSubclassScene.Viewport equipmentFrame(NativeSubclassScene.Viewport region){
        return new NativeSubclassScene.Viewport((640f/360-region.width())*.5f,(1-region.height())*.5f,
                region.width(),region.height(),region.density(),region.gateWidth());
    }
    private record Inspection(List<Choice> entry,List<Choice> idle,double blend) {}

    static Prepared prepare(ResourceManager manager) throws IOException {
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/character.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            var data=JsonParser.parseReader(reader).getAsJsonObject();
            var clips=new HashMap<String,Clip>();
            for(var entry:data.getAsJsonObject("clips").entrySet()){
                var source=entry.getValue().getAsJsonObject();GuardianMotionClips.Clip pose;
                var resource=manager.getResourceOrThrow(ResourceLocation.parse(source.get("file").getAsString()));
                pose=GuardianMotionClips.prepareClip(resource,source.get("file").getAsString());
                double seconds=NativeSubclassScene.positive(source.get("seconds"));
                clips.put(entry.getKey(),new Clip(pose,seconds));
            }
            var variants=new HashMap<String,Map<String,List<Choice>>>();
            for(var variant:data.getAsJsonObject("variants").entrySet()){
                var actions=new HashMap<String,List<Choice>>();
                for(var action:variant.getValue().getAsJsonObject().entrySet()){
                    var choices=distribution(action.getValue().getAsJsonArray(),clips);
                    actions.put(action.getKey(),choices);
                }
                variants.put(variant.getKey(),Map.copyOf(actions));
            }
            var states=new HashMap<Integer,State>();
            for(var value:data.getAsJsonArray("states")){
                var row=value.getAsJsonObject();double blend=NativeSubclassScene.finite(row.get("blend_seconds"));
                var state=new State(row.get("action").getAsString(),row.get("loop").getAsBoolean(),blend,
                        row.has("timer_seconds")?NativeSubclassScene.positive(row.get("timer_seconds")):Double.NaN,row.get("next").getAsInt());
                states.put(row.get("id").getAsInt(),state);
            }
            int initial=data.get("initial_state").getAsInt();String bodyType=data.get("body_type").getAsString();
            var region=data.getAsJsonObject("viewport");
            var viewport=new NativeSubclassScene.Viewport(NativeSubclassScene.finite(region.get("x")),NativeSubclassScene.finite(region.get("y")),
                    NativeSubclassScene.positive(region.get("width")),NativeSubclassScene.positive(region.get("height")));
            var source=data.getAsJsonObject("camera");var values=source.getAsJsonArray("actor_from_camera_columns");
            float[] matrix=new float[16];for(int i=0;i<16;i++)matrix[i]=NativeSubclassScene.finite(values.get(i));
            float near=NativeSubclassScene.positive(source.get("near")),far=NativeSubclassScene.positive(source.get("far"));
            // The 187 decoded camera poses and all 22 named channels are
            // identical. DCA280 admits keyboard/mouse; DCE6C0 selects this
            // viewport's 80A9F79E+14 expression, not its ancestor's profile.
            var camera=new NativeSubclassScene.Camera(new Matrix4f().set(matrix),NativeSubclassScene.positive(source.get("film_width_mm")),
                    NativeSubclassScene.positive(source.get("focal_length_mm")),near,far,
                    NativeSubclassScene.finite(source.get("mouse_pan_gain_x")),NativeSubclassScene.finite(source.get("mouse_pan_gain_y")));
            var units=NativeSubclassScene.standingModel();
            return new Prepared(viewport,camera,units,Map.copyOf(variants),Map.copyOf(states),initial,bodyType,data.get("effect_definition").getAsString(),GuardianGhostPreview.prepare(manager),inspections(manager,data.getAsJsonObject("inspection")));
        }
    }
    // The preview selector is common to all six verified body variants.
    // Inspection clips are packaged dependencies. Resolve every declared clip
    // during reload so a missing asset cannot silently disable item playback.
    private static Map<ArmorSlot,Inspection> inspections(ResourceManager manager,JsonObject definition)throws IOException{
        var clips=new HashMap<String,Clip>();
        for(var item:definition.getAsJsonObject("clips").entrySet()){
            var row=item.getValue().getAsJsonObject();
            String path=row.get("file").getAsString();
            var file=manager.getResourceOrThrow(ResourceLocation.parse(path));
            double duration=NativeSubclassScene.positive(row.get("seconds"));
            var pose=GuardianMotionClips.prepareClip(file,path);
            clips.put(item.getKey(),new Clip(pose,duration));
        }
        var result=new EnumMap<ArmorSlot,Inspection>(ArmorSlot.class);
        for(var item:definition.getAsJsonObject("slots").entrySet()){
            var row=item.getValue().getAsJsonObject();
            var entry=distribution(row.getAsJsonArray("053CEBE0"),clips);
            var idle=distribution(row.getAsJsonArray("E96480A7"),clips);
            result.put(ArmorSlot.valueOf(item.getKey()),
                    new Inspection(entry,idle,NativeSubclassScene.positive(definition.get("blend_seconds"))));
        }
        return Map.copyOf(result);
    }
    private static List<Choice> distribution(JsonArray source,Map<String,Clip> clips)throws IOException{
        var choices=new ArrayList<Choice>(source.size());
        for(var value:source){
            var row=value.getAsJsonObject();var clip=clips.get(row.get("clip").getAsString());
            float weight=NativeSubclassScene.positive(row.get("cumulative_weight"));
            choices.add(new Choice(clip,weight));
        }
        return List.copyOf(choices);
    }
    static void apply(Prepared prepared){current=prepared;GuardianGhostPreview.apply(prepared.ghost);}

    // MC menu preview uses the prepared character camera and player model.
    // It has no equipment transaction, Ghost owner or subclass FX sequence.
    static void preview(GuiGraphics graphics,int width,int height,com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample pose){
        var scene=current;
        var motion=new NativeSubclassBody.Motion(pose.clip(),pose.time(),null,0,1);
        var target=NativeSubclassBody.render(graphics,scene.viewport,scene.sourceFromModel,scene.camera,motion,
                scene.camera.view(0,0,(float)width/height),null,0,null,pose.toast());
        if(target!=null)NativeSubclassBody.composite(graphics,target,scene.viewport,new Matrix4f(),1);
    }

    /** Item details own the preview request (341BF57B). The main screen's
     * 769C5F9F is independent of the MC server exchange acknowledgement. */
    static final class ItemPreview {
        private Prepared prepared;
        private ArmorSlot slot;
        private net.minecraft.world.item.Item item;
        private long started;
        private Clip entry,idle;
        private double blend;

        // One request per item. Server component updates and widget rebuilds
        // do not restart it. Never retain a pose from a previous resource era.
        void close(){
            prepared=null;slot=null;item=null;entry=idle=null;
        }

        NativeSubclassBody.Motion sample(Prepared scene,ArmorSlot part,net.minecraft.world.item.Item candidate,long now){
            if(prepared!=scene||slot!=part||item!=candidate){
                close();
                prepared=scene;slot=part;item=candidate;started=now;
                var source=scene.inspection.get(part);
                if(source!=null){
                    int seed=(int)(now^(now>>>32));
                    entry=pick(source.entry,seed);
                    idle=pick(source.idle,seed*0x19660D+0x3C6EF35F);
                    blend=source.blend;
                }
            }
            return entry==null?null:inspectionMotion(entry,idle,blend,(now-started)*1e-9);
        }

        boolean draw(GuiGraphics g,ItemStack stack,EquipmentInspection.Layout layout,float azimuth,float elevation){
            return draw(g,stack,layout.optics(),azimuth,elevation);
        }
        private boolean draw(GuiGraphics g,ItemStack stack,EquipmentInspection.Optics optics,float azimuth,float elevation){
            if(!(stack.getItem() instanceof D2ArmorPiece piece)){close();return false;}
            var scene=current;
            var motion=sample(scene,piece.armorSlot(),stack.getItem(),System.nanoTime());
            var target=NativeSubclassBody.inspect(g,scene,motion,slot,stack,optics,azimuth,elevation);
            if(target==null)return false;
            NativeSubclassBody.composite(g,target,NativeSubclassBody.inspectionRegion,new Matrix4f(),1);
            return true;
        }

        boolean drawOverview(GuiGraphics g,ItemStack stack){
            return draw(g,stack,GuiRenderResources.inspection().overviewOptics(),0,0);
        }
        boolean draw(GuiGraphics g,ItemStack stack,int center){
            if(!(stack.getItem() instanceof D2ArmorPiece piece)){close();return false;}
            var scene=current;
            var motion=sample(scene,piece.armorSlot(),stack.getItem(),System.nanoTime());
            var target=NativeSubclassBody.inspect(g,scene,motion,slot,stack);
            if(target==null)return false;
            var rect=scene.viewport;
            var shift=new Matrix4f().translation(center-(rect.x()+rect.width()*.5f)*360,0,0);
            NativeSubclassBody.composite(g,target,rect,shift,1);
            return true;
        }
    }
    static NativeSubclassBody.Motion inspectionMotion(Clip entry,Clip idle,double blend,double seconds){
        if(seconds<entry.seconds)return new NativeSubclassBody.Motion(entry.pose,(float)(seconds*20),null,0,1);
        double elapsed=seconds-entry.seconds;
        float weight=(float)Math.min(1,elapsed/blend);
        return new NativeSubclassBody.Motion(idle.pose,(float)((elapsed%idle.seconds)*20),
                weight<1?entry.pose:null,(float)(entry.seconds*20),weight);
    }
    private static Clip pick(List<Choice> choices,int seed){
        float value=(seed>>>16)*Float.intBitsToFloat(0x37800080);
        for(var choice:choices)if(value<=choice.cumulativeWeight)return choice.clip;
        throw new AssertionError("Prepared native choice interval");
    }

    static final class Display implements AutoCloseable {
        private Prepared resources;
        private GuardianClass kind;
        private Map<String,List<Choice>> actions;
        private State state,previousState;
        private Clip clip,previous;
        private double entered,previousEntered;
        private long started;
        private boolean visibleStarted;
        private int seed;
        private final NativeSubclassEffects.Display[] effects=new NativeSubclassEffects.Display[2];
        private NativeSubclassScene.Viewport equipmentDestination;
        private final NativeSubclassScene.Camera[] cameras=new NativeSubclassScene.Camera[2];
        private NativeSubclassEffects.CharacterLighting lighting;
        private final GuardianGhostPreview ghost=new GuardianGhostPreview();

        private NativeSubclassScene.Camera overviewCamera;
        private void selectActor(GuardianClass kind,long now){
            close();
            resources=current;this.kind=kind;seed=(int)(now^(now>>>32));
            // MC adapter: this page provides a seed, not the game's global RNG.
            actions=resources.variants.get(kind.name().toLowerCase(Locale.ROOT)+"_"+resources.bodyType);
            state=resources.states.get(resources.initialState);clip=choose(state.action);
            previous=null;previousState=null;entered=previousEntered=0;
        }
        void selectOverview(GuardianClass kind,long now){
            if(resources==current&&this.kind==kind&&overviewCamera!=null)return;
            selectActor(kind,now);
            overviewCamera=GuiRenderResources.inspection().overviewOptics().camera();
        }
        void select(GuardianClass kind,long now){
            if(resources==current&&this.kind==kind&&lighting!=null)return;
            selectActor(kind,now);
            lighting=new NativeSubclassEffects.CharacterLighting(kind);
            var definition=NativeSubclassScene.characterPages();var camera=resources.camera;
            equipmentDestination=equipmentFrame(resources.viewport);
            for(int page=0;page<cameras.length;page++){
                float gain=definition.pages()[page].pointerGain();
                cameras[page]=new NativeSubclassScene.Camera(camera.actorFromCamera(),camera.filmWidth(),camera.focalLength(),camera.near(),camera.far(),gain,gain);
            }
        }
        private Clip choose(String action){
            var choices=actions.get(action);if(choices.size()==1)return choices.getFirst().clip;
            seed=seed*0x19660D+0x3C6EF35F;
            return pick(choices,seed);
        }
        private double duration(){return Double.isNaN(state.timer)?clip.seconds:state.timer;}
        private static float tick(Clip clip,State state,double seconds){
            double time=state.loop?seconds%clip.seconds:Math.min(seconds,clip.seconds);
            return (float)(time*20);
        }
        NativeSubclassBody.Motion sample(double seconds){
            // Completion transitions, not modulo-looping a single pose. The
            // source state1 -> weighted selector -> state4 -> state1 is retained.
            while(seconds-entered>=duration()){
                double next=entered+duration();previous=clip;previousState=state;previousEntered=entered;
                state=resources.states.get(state.next);clip=choose(state.action);entered=next;
            }
            float weight=previous==null||state.blend==0?1:(float)Math.min(1,(seconds-entered)/state.blend);
            return new NativeSubclassBody.Motion(clip.pose,tick(clip,state,seconds-entered),
                    weight<1?previous.pose:null,weight<1?tick(previous,previousState,seconds-previousEntered):0,weight);
        }
        // FE33:16 requests EB9C2124. Share the character idle scheduler, not
        // the character menu's Ghost, held item or view-dependent page FX.
        void drawOverview(GuiGraphics graphics,long now){
            if(!visibleStarted){started=now;visibleStarted=true;}
            var lens=overviewCamera;
            var region=NativeSubclassBody.inspectionRegion;
            var target=NativeSubclassBody.render(graphics,region,resources.sourceFromModel,lens,
                    sample((now-started)*1e-9),lens.view(),null,0);
            if(target!=null)NativeSubclassBody.composite(graphics,target,region,new Matrix4f(),1);
        }
        void draw(GuiGraphics graphics,InspectTheme canvas,int mouseX,int mouseY,long now,NativeCharacterPages.Display pages){
            for(int page=0;page<effects.length;page++)if(pages.sceneRetired(page))retire(page);
            if(!pages.sceneVisible(0)&&!pages.sceneVisible(1))return;
            // Actor-local particles start at the first visible scene, not when
            // the GUI object is allocated. A second camera joins that clock.
            if(!visibleStarted){started=now;visibleStarted=true;}
            double seconds=(now-started)*1e-9;
            var motion=sample(seconds);
            var body=NativeSubclassBody.body(motion,null,null);
            float x=2*Math.clamp((mouseX-canvas.ox)/(640*canvas.scale),0,1)-1;
            float y=2*Math.clamp((mouseY-canvas.oy)/(360*canvas.scale),0,1)-1;
            // MC view adapter: one shared body/action clock and prepared GPU
            // storage; each visible CUI camera has its own view-dependent
            // particle state. No instance is advanced twice in one frame.
            // The two source input profiles differ (.08 and .025), even though
            // their film gates and viewport extents are identical.
            for(int page=0;page<effects.length;page++)if(pages.sceneVisible(page)){
                if(effects[page]==null||effects[page].closed())effects[page]=NativeSubclassEffects.open(resources.effectDefinition,lighting);
                var camera=cameras[page];
                var target=NativeSubclassBody.render(graphics,resources.viewport,resources.sourceFromModel,camera,motion,
                        camera.view(x,y,640f/360),effects[page],seconds,ghost,null,null,body,0,0);
                if(target!=null)NativeSubclassBody.composite(graphics,target,pages.viewport(page,equipmentDestination),pages.sceneMatrix(page),pages.sceneOpacity(page));
            }
        }
        private void retire(int page){
            var display=effects[page];effects[page]=null;
            if(display!=null)display.close();
        }
        @Override public void close(){
            for(int page=0;page<effects.length;page++)retire(page);
            visibleStarted=false;overviewCamera=null;lighting=null;ghost.close();resources=null;actions=null;clip=previous=null;state=previousState=null;
        }
    }
    private NativeCharacterScene(){}
}
