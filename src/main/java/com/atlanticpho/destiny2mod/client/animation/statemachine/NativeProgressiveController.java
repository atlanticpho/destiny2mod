package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.perk.NativePerkStats;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.atlanticpho.destiny2mod.resource.manager.PreparedContent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleSupplier;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Composes each admitted source firing/idle plan in its original control space.
 * Keeps state parameters across fire/idle and advances once per rendered update.
 * Layer clocks and action-local inputs retain their separate source domains;
 * optional layers are admitted by the exporter only with closed input routes. */
public final class NativeProgressiveController {
    public record Delta(Vector3f translation, Quaternionf rotation, Vector3f scale) {
        public Matrix4f matrixModelUnits() { return new Matrix4f().translationRotateScale(translation,rotation,scale); }
    }
    private record Bone(float[][][] translation,float[][][] rotation,float[][][] scale) {}
    public static final class Overlay {
        final String action,baseClip,identity,weightParameter;
        final float literalWeight,duration;
        final int weightMode;
        final NativeAnimationLayerClock.Spec clock;
        final float[] phases,weights;
        final Map<String,Bone> bones=new HashMap<>();
        Overlay(JsonObject row) {
            action=row.get("action").getAsString();baseClip=row.get("base_clip").getAsString();
            var input=row.getAsJsonObject("original_inputs");
            identity=row.get("layer_id").getAsString()+":"+row.get("layer_clip").getAsString()+":"+input.get("source_node_offset").getAsString();
            weightMode=input.get("weight_mode").getAsInt();
            weightParameter=input.has("weight_parameter")&&!input.get("weight_parameter").isJsonNull()?input.get("weight_parameter").getAsString():null;
            literalWeight=input.get("literal_weight").getAsFloat();
            clock=NativeAnimationLayerClock.Spec.read(input.getAsJsonObject("clock"));
            duration=row.get("source_duration_seconds").getAsFloat();
            phases=axis(row.getAsJsonArray("phase_axis"));weights=axis(row.getAsJsonArray("weight_axis"));
            for(var item:row.getAsJsonArray("bones")) {
                var b=item.getAsJsonObject();String name=b.get("bone").getAsString();
                Bone value=new Bone(grid(b.getAsJsonArray("translation"),weights.length,phases.length,3),
                    grid(b.getAsJsonArray("rotation_xyzw"),weights.length,phases.length,4),
                    grid(b.getAsJsonArray("scale"),weights.length,phases.length,3));
                bones.put(name,value);
            }
        }
    }
    private final NativeAnimationInputSession session;
    private final SourceAnimationProviders providers;
    private final NativeAnimationLayerClock clocks=new NativeAnimationLayerClock();
    private final List<Overlay> overlays;
    private final NativeControlPosePlayer controlPlayer;
    private record PoseKey(String action,String clip,String ads,int phase,int scope){}
    private final Map<PoseKey,Map<String,NativeControlPosePlayer.Correction>> poseCache=new HashMap<>();
    private final Map<PoseKey,Map<String,float[][]>> channelCache=new HashMap<>();
    private long poseEvaluations;
    private float dt;
    private long frames,shots;

    /** Resource-owned source program. No clock, RNG, stack or parameter state. */
    public static final class Definition {
        private final SourceAnimationProviders.Definition providers;
        private final NativeAnimationInputSession.Definition inputs;
        private final List<Overlay> overlays;
        private final NativeControlPosePlayer controlPlayer;
        public Definition(JsonObject bundle,NativeControlPosePlayer.Resources resources){
            int schema=bundle.get("schema").getAsInt();
            providers=new SourceAnimationProviders.Definition(bundle.getAsJsonObject("providers"));
            inputs=new NativeAnimationInputSession.Definition(bundle.getAsJsonObject("parameters"),bundle.getAsJsonObject("input_routes"),
                bundle.has("random_inputs")?bundle.getAsJsonObject("random_inputs"):null);
            controlPlayer=schema==2?new NativeControlPosePlayer(bundle,resources):null;
            var overlays=new ArrayList<Overlay>();
            if(controlPlayer==null){
                for(var row:bundle.getAsJsonObject("overlays").getAsJsonArray("overlays"))overlays.add(new Overlay(row.getAsJsonObject()));
            }
            this.overlays=overlays;
        }
    }
    /** Explicit JSON compilation remains available to offline conversion tools. */
    public NativeProgressiveController(JsonObject bundle,NativePerkStats owner,DoubleSupplier minecraftRandom){
        this(new Definition(bundle,location->new NativeControlClip(resource(location))),owner,minecraftRandom);
    }
    public NativeProgressiveController(Definition definition,NativePerkStats owner,DoubleSupplier minecraftRandom){
        providers=new SourceAnimationProviders(definition.providers,owner);
        session=new NativeAnimationInputSession(definition.inputs,minecraftRandom);
        controlPlayer=definition.controlPlayer;overlays=definition.overlays;
    }

    public void confirmedShot(List<String> clips,float scope,ItemStack stack,long acceptedIntervalMs) {
        session.confirmedShot(clips,scope,false,providers.sourceProviders(stack,Map.of()),(float)SourceAnimationProviders.scheduledRate(acceptedIntervalMs));
        shots++;
    }

    public void begin(float elapsedSeconds,float rawScope,float scope,boolean held,boolean forcedStop,ItemStack stack,long currentIntervalMs) {
        dt=elapsedSeconds;
        session.update(dt,rawScope,scope,held,forcedStop,providers.sourceProviders(stack,Map.of()),
            (float)SourceAnimationProviders.scheduledRate(currentIntervalMs),Map.of(),Map.of(),Map.of());
        clocks.begin();frames++;
        poseCache.clear();
        channelCache.clear();
    }

    /** Runs before the existing MC action crossfade. Frozen transition poses
     * retain their source phase while sharing this frame's live firing inputs. */
    public void bind(com.atlanticpho.destiny2mod.client.animation.ObjectAnimation animation,
                     String action,String clip,String adsClip,DoubleSupplier scopeInput) {
        if(controlPlayer==null||!controlPlayer.supports(action,clip))return;
        final float length=animation.getMaxEndTimeS();
        animation.bindPoseSampler((node,type,time,base)->{
            if(frames==0)return base;
            float scope=(float)Math.clamp(scopeInput.getAsDouble(),0,1);
            float phase=length>0?Math.clamp(time/length,0,1):0;
            var key=new PoseKey(action,clip,adsClip,Float.floatToIntBits(phase),Float.floatToIntBits(scope));
            var poses=poseCache.computeIfAbsent(key,ignored->{poseEvaluations++;return controlPlayer.sample(action,clip,phase,adsClip,scope,
                parameter->session.parameters().read(parameter)[0]);});
            var correction=poses.get(node);
            if(correction==null)return base;
            var channels=channelCache.computeIfAbsent(key,ignored->new HashMap<>())
                .computeIfAbsent(node,ignored->correction.apply(animation.sampleBasePose(node,time)));
            return channels[type.ordinal()].clone();
        },true);
    }

    // Clips contain only private immutable control data. Source selection and
    // interpolation state are still owned by each controller and its generation.
    private static final PreparedContent<NativeControlClip> CLIPS=new PreparedContent<>();
    static NativeControlClip preparedClip(String location){
        return CLIPS.resolve(location,()->new NativeControlClip(resource(location)));
    }
    private static java.io.InputStream openControl(String location){
        var id=net.minecraft.resources.ResourceLocation.parse(location);
        var stream=NativeSourceProfile.openBundled("/assets/"+id.getNamespace()+"/"+id.getPath());
        if(stream==null)throw new IllegalArgumentException("Missing original control resource "+location);
        return stream;
    }
    static JsonObject resource(String location) {
        try(var stream=openControl(location)){
            byte[] data=stream.readAllBytes();
            return com.atlanticpho.destiny2mod.resource.manager.PinnedJson.catalog(data);
        }catch(java.io.IOException error){throw new IllegalStateException(error);}
    }

    public Overlay find(String action,String clip) {
        String tag=clip.startsWith("native.")?clip.substring(7).toUpperCase(java.util.Locale.ROOT):clip.toUpperCase(java.util.Locale.ROOT);
        for(var overlay:overlays)if(overlay.action.equals(action)&&overlay.baseClip.equals(tag))return overlay;
        return null;
    }

    /** incomingActivityWeight is supplied once by the source activity compositor. */
    public Map<String,Delta> sample(Overlay overlay,float incomingActivityWeight) {
        if(frames==0)throw new IllegalStateException("Progressive sample before input update");
        if(!Float.isFinite(incomingActivityWeight)||incomingActivityWeight<0||incomingActivityWeight>1)
            throw new IllegalArgumentException("Invalid activity contribution");
        var parameters=session.parameters();
        float weight=(overlay.weightMode==1?overlay.literalWeight:parameters.read(overlay.weightParameter)[0])*incomingActivityWeight;
        float phase=clocks.sample(overlay.identity,overlay.clock,overlay.duration,dt,parameters,null)/overlay.duration;
        return sample(overlay,phase,weight);
    }

    /** Dense original-FK samples, preserving quaternion paths and parent-local units. */
    public static Map<String,Delta> sample(Overlay overlay,float phase,float weight) {
        if(!Float.isFinite(phase)||!Float.isFinite(weight))throw new IllegalArgumentException("Invalid layer sample");
        int p=segment(overlay.phases,phase),w=segment(overlay.weights,weight);
        float pt=fraction(overlay.phases,p,phase),wt=fraction(overlay.weights,w,weight);
        var result=new HashMap<String,Delta>();
        for(var entry:overlay.bones.entrySet()) {
            Bone bone=entry.getValue();
            var t=vector(bone.translation,w,p,pt).lerp(vector(bone.translation,w+1,p,pt),wt);
            var s=vector(bone.scale,w,p,pt).lerp(vector(bone.scale,w+1,p,pt),wt);
            var q=rotation(bone.rotation,w,p,pt).slerp(rotation(bone.rotation,w+1,p,pt),wt).normalize();
            result.put(entry.getKey(),new Delta(t,q,s));
        }
        return result;
    }

    public long inputFrames(){return frames;}
    public long confirmedShots(){return shots;}
    public long poseEvaluations(){return poseEvaluations;}
    public float parameter(String key){return session.parameters().read(key)[0];}
    private static Vector3f vector(float[][][] grid,int w,int p,float t){return new Vector3f(grid[w][p]).lerp(new Vector3f(grid[w][p+1]),t);}
    private static Quaternionf rotation(float[][][] grid,int w,int p,float t){var a=grid[w][p];var b=grid[w][p+1];return new Quaternionf(a[0],a[1],a[2],a[3]).slerp(new Quaternionf(b[0],b[1],b[2],b[3]),t).normalize();}
    private static int segment(float[] axis,float value){int i=0;while(i<axis.length-2&&value>=axis[i+1])i++;return i;}
    private static float fraction(float[] axis,int i,float value){return Math.clamp((value-axis[i])/(axis[i+1]-axis[i]),0,1);}
    private static float[] axis(JsonArray values) {
        float[] result=new float[values.size()];
        for(int i=0;i<result.length;i++)result[i]=values.get(i).getAsFloat();
        return result;
    }
    private static float[][][] grid(JsonArray values,int weights,int phases,int components) {
        float[][][] result=new float[weights][phases][components];
        for(int w=0;w<weights;w++) {
            var row=values.get(w).getAsJsonArray();
            for(int p=0;p<phases;p++) {
                var item=row.get(p).getAsJsonArray();
                for(int c=0;c<components;c++)result[w][p][c]=item.get(c).getAsFloat();
            }
        }
        return result;
    }
}
