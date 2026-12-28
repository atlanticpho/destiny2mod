package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Vector3d;

/** Source controls are combined before the original rig is evaluated. The
 * existing MC holding basis is explicit and applies to each contributing view. */
public final class NativeControlPosePlayer {
    private record Clip(NativeControlClip curve,int accepted){}
    private record Layer(int id,String clip,int weightMode,float literal,String weight,NativeAnimationLayerClock.Spec clock,ActionInput input){}
    @FunctionalInterface public interface LayerPhase {
        float sample(int layerId,String clip,NativeAnimationLayerClock.Spec clock,float duration);
    }
    private record Plan(String action,String clip,List<Layer> layers){}
    private record ActionInput(int sourceFrames,float[] frames,float[] values) {
        float sample(float phase) {
            if(!Float.isFinite(phase))throw new IllegalArgumentException("Nonfinite original action phase");
            // 104F1F0 multiplies action phase by clip+13C (the frame count),
            // not the frames-minus-one domain of skeletal control sampling.
            float frame=Math.clamp(phase,0,1)*sourceFrames;
            int index=java.util.Arrays.binarySearch(frames,frame);
            if(index>=0)return values[index];
            int hi=-index-1;
            if(hi==0)return values[0];
            if(hi==frames.length)return values[values.length-1];
            int lo=hi-1;float alpha=(frame-frames[lo])/(frames[hi]-frames[lo]);
            return values[lo]+(values[hi]-values[lo])*alpha;
        }
    }
    public record Correction(Matrix4d delta,double[] restPixels) {
        /** Channels use MC blocks for translation and quaternion xyzw for rotation. */
        public float[][] apply(float[][] channels) {
            var position=new Vector3d(channels[0][0]*16+restPixels[0],-channels[0][1]*16+restPixels[1],channels[0][2]*16+restPixels[2]);
            var rotation=new Quaterniond(channels[1][0],channels[1][1],channels[1][2],channels[1][3]).normalize();
            var scale=new Vector3d(channels[2][0],channels[2][1],channels[2][2]);
            var out=new Matrix4d().translationRotateScale(position,rotation,scale).mul(delta);
            out.getTranslation(position);out.getScale(scale);out.getUnnormalizedRotation(rotation).normalize();
            return new float[][]{{(float)((position.x-restPixels[0])/16),(float)(-(position.y-restPixels[1])/16),(float)((position.z-restPixels[2])/16)},
                {(float)rotation.x,(float)rotation.y,(float)rotation.z,(float)rotation.w},
                {(float)scale.x,(float)scale.y,(float)scale.z}};
        }
    }
    /** Original evaluated object poses. TP consumers use only the weapon's
     * internal bones/locators; source FP arm/camera transforms are excluded. */
    public record ObjectSample(Map<String,NativeObjectPoseMapper.LocalPose> mapped,double[][] source) {
        private static final ObjectSample EMPTY = new ObjectSample(Map.of(),new double[0][]);
    }
    private record Evaluation(List<NativeControlCompositor.Source> baseline,float[][] controls) {}

    private final Map<String,Clip> clips=new HashMap<>();
    private final Map<String,Map<String,Plan>> plans=new HashMap<>();
    private final Map<String,Map<String,Plan>> sightPlans=new HashMap<>();
    private final NativeControlRig rig;
    private final NativeObjectPoseMapper mapper;
    private final float[][] rest;
    private final Matrix4d[] adsBasis;
    /** The resource generation owns decoded curves; the player itself contains
     * only fixed rig/plan data and samples into fresh output arrays. */
    @FunctionalInterface public interface Resources {
        NativeControlClip load(String location);
    }
    public NativeControlPosePlayer(JsonObject bundle,Resources resources) {
        var sourceRig=bundle.getAsJsonObject("source_rig");
        rig=NativeControlRig.fromJson(sourceRig);mapper=NativeObjectPoseMapper.fromJson(bundle);
        var resting=sourceRig.getAsJsonArray("controls_rest");rest=new float[resting.size()][8];
        for(int i=0;i<rest.length;i++)for(int k=0;k<8;k++)rest[i][k]=resting.get(i).getAsJsonArray().get(k).getAsFloat();
        for(var element:bundle.getAsJsonArray("clips")) {
            var row=element.getAsJsonObject();String tag=row.get("tag").getAsString();
            String resource=row.get("resource").getAsString();
            clips.put(tag,new Clip(resources.load(resource),row.get("accepted_controls").getAsInt()));
        }
        var actionInputs=new HashMap<String,ActionInput>();
        if(bundle.has("action_inputs"))for(var element:bundle.getAsJsonArray("action_inputs")) {
            var row=element.getAsJsonObject();String clip=tag(row.get("clip").getAsString());
            String planKey=row.get("action").getAsString()+":"+clip;
            String parameter=row.get("parameter").getAsString();
            int count=row.get("source_frames").getAsInt();
            var axis=row.getAsJsonArray("sample_frames");var raw=row.getAsJsonArray("values");
            float[] frames=new float[axis.size()],values=new float[raw.size()];
            for(int i=0;i<frames.length;i++) {
                frames[i]=axis.get(i).getAsFloat();values[i]=raw.get(i).getAsFloat();
            }
            actionInputs.put(planKey+":"+parameter,new ActionInput(count,frames,values));
        }
        for(var element:bundle.getAsJsonArray("plans")) {
            var row=element.getAsJsonObject();var layers=new ArrayList<Layer>();
            String action=row.get("action").getAsString(),clip=row.get("base_clip").getAsString();
            String key=action+":"+clip;
            for(var e:row.getAsJsonArray("layers")) {
                var l=e.getAsJsonObject();var clock=NativeAnimationLayerClock.Spec.read(l.getAsJsonObject("clock"));
                String weight=l.get("weight_parameter").isJsonNull()?null:l.get("weight_parameter").getAsString();
                layers.add(new Layer(l.get("id").getAsInt(),l.get("clip").getAsString(),l.get("weight_mode").getAsInt(),
                    l.get("literal_weight").getAsFloat(),weight,clock,actionInputs.get(key+":"+weight)));
            }
            boolean sight=action.startsWith("iron_sight_");
            var routes=sight?sightPlans:plans;
            String name=sight?action.substring("iron_sight_".length()):action;
            routes.computeIfAbsent(name,ignored->new HashMap<>()).put(clip,new Plan(action,clip,List.copyOf(layers)));
        }
        var basis=bundle.getAsJsonArray("ads_reference_matrices");adsBasis=new Matrix4d[basis.size()];
        var s=new Vector3d();
        for(int i=0;i<basis.size();i++) {
            var m=basis.get(i).getAsJsonArray();
            var mat=new Matrix4d();
            for(int r=0;r<4;r++)for(int c=0;c<4;c++)mat.set(c,r,m.get(r).getAsJsonArray().get(c).getAsDouble());
            adsBasis[i]=mat.determineProperties();
            adsBasis[i].getScale(s);
            if(s.x<=0||Math.max(Math.abs(s.x-s.y),Math.abs(s.x-s.z))>1e-6)
                throw new IllegalArgumentException("MC control basis is not uniform-scale TRS");
        }
    }

    private Plan plan(String action,String clip,boolean sight){
        var routes=(sight?sightPlans:plans).get(action);
        return routes==null?null:routes.get(tag(clip));
    }
    private Plan plan(String action,String clip){
        return action.startsWith("iron_sight_")?plan(action.substring("iron_sight_".length()),clip,true):plan(action,clip,false);
    }
    public boolean supports(String action,String clip){return plan(action,clip)!=null;}
    public boolean hasIntegratedLayer(String action,String clip) {
        return integrated(plan(action,clip));
    }
    boolean hasIntegratedSight(String action,String clip) {
        return integrated(plan(action,clip,true));
    }
    private static boolean integrated(Plan plan) {
        if(plan!=null)for(var layer:plan.layers)if(layer.clock.mode()==3)return true;
        return false;
    }

    public Map<String,Correction> sample(String action,String selectedClip,float phase,String selectedAdsClip,
                                         float scope,ToDoubleFunction<String> parameters) {
        return sample(action,selectedClip,phase,selectedAdsClip,scope,parameters,null);
    }

    public Map<String,Correction> sample(String action,String selectedClip,float phase,String selectedAdsClip,
                                         float scope,ToDoubleFunction<String> parameters,LayerPhase layerPhases) {
        var evaluated=evaluate(action,selectedClip,phase,selectedAdsClip,scope,parameters,layerPhases,true);
        if(evaluated==null)return Map.of();
        var before=runtimeBaseline(evaluated.baseline());var after=mapper.map(rig.evaluate(evaluated.controls()));
        Map<String,Correction> result=new HashMap<>();
        for(var entry:before.entrySet()) {
            var a=after.get(entry.getKey());
            result.put(entry.getKey(),new Correction(entry.getValue().invert().mul(matrix(a.matrixPixels())),a.restPixels()));
        }
        return result;
    }
    public ObjectSample sampleObjects(String action,String selectedClip,float phase,String selectedAdsClip,
            float scope,ToDoubleFunction<String> parameters,LayerPhase layerPhases) {
        var evaluated=evaluate(action,selectedClip,phase,selectedAdsClip,scope,parameters,layerPhases,false);
        if(evaluated==null)return ObjectSample.EMPTY;
        var source=rig.evaluate(evaluated.controls());return new ObjectSample(mapper.map(source),source);
    }
    private Evaluation evaluate(String action,String selectedClip,float phase,String selectedAdsClip,
                                float scope,ToDoubleFunction<String> parameters,LayerPhase layerPhases,boolean baseline) {
        if(!Float.isFinite(scope)||scope<0||scope>1)throw new IllegalArgumentException("Invalid source scope contribution");
        var first=plan(action,selectedClip);
        if(first==null)return null;
        var contributions=new LinkedHashMap<Integer,ArrayList<NativeControlCompositor.Source>>();
        var base=new ArrayList<NativeControlCompositor.Source>(2);
        var runtimeBase=baseline?new ArrayList<NativeControlCompositor.Source>(2):null;
        if(selectedAdsClip!=null) {
            var second=plan(action,selectedAdsClip,true);
            if(second==null)throw new IllegalArgumentException("Missing selected original ADS action");
            append(first,phase,1-scope,parameters,layerPhases,base,contributions,runtimeBase);
            append(second,phase,scope,parameters,layerPhases,base,contributions,runtimeBase);
        } else {
            append(first,phase,1,parameters,layerPhases,base,contributions,runtimeBase);
        }
        var baseLayer=NativeControlCompositor.accumulated(0,base);
        var layers=new ArrayList<NativeControlCompositor.Layer>(1+contributions.size());layers.add(baseLayer);
        for(var entry:contributions.entrySet())layers.add(NativeControlCompositor.accumulated(entry.getKey(),entry.getValue()));
        float[][] full=NativeControlCompositor.compose(rest,layers);
        // ObjectAnimation blends already-mapped bone channels. The native
        // compositor blends sparse controls before FK. Their baselines differ
        // for hand contact pivots and controls absent from one source prefix.
        // Correct that ordering as well, even when progressive weights are zero.
        return new Evaluation(baseline?runtimeBase:List.of(),full);
    }

    private Map<String,Matrix4d> runtimeBaseline(List<NativeControlCompositor.Source> sources) {
        Map<String,Matrix4d> result=new HashMap<>();double total=0;
        for(var source:sources) {
            // The current MC bone blend has no source-activity threshold.
            // Keep tiny view weights here; the native target applies its own.
            if(source.weight()<=0)continue;
            var controls=NativeControlCompositor.compose(rest,List.of(new NativeControlCompositor.Layer(0,1,
                List.of(new NativeControlCompositor.Source(source.sample(),1)))));
            var pose=mapper.map(rig.evaluate(controls));double alpha=source.weight()/(total+source.weight());
            if(total==0){
                for(var entry:pose.entrySet())result.put(entry.getKey(),matrix(entry.getValue().matrixPixels()));
            }else{
                var position=new Vector3d();var scale=new Vector3d();var scratch=new Vector3d();
                var rotation=new Quaterniond();var target=new Quaterniond();
                for(var entry:pose.entrySet()) {
                    var next=matrix(entry.getValue().matrixPixels());var previous=result.get(entry.getKey());
                    if(previous==null){result.put(entry.getKey(),next);continue;}
                    previous.getTranslation(position).lerp(next.getTranslation(scratch),alpha);
                    previous.getScale(scale).lerp(next.getScale(scratch),alpha);
                    previous.getUnnormalizedRotation(rotation).normalize()
                        .slerp(next.getUnnormalizedRotation(target).normalize(),alpha).normalize();
                    previous.translationRotateScale(position,rotation,scale);
                }
            }
            total+=source.weight();
        }
        return result;
    }

    private void append(Plan plan,float phase,float activityWeight,ToDoubleFunction<String> parameters,LayerPhase layerPhases,
                        List<NativeControlCompositor.Source> base,Map<Integer,ArrayList<NativeControlCompositor.Source>> layers,
                        List<NativeControlCompositor.Source> runtimeBase) {
        if(activityWeight<=0 || runtimeBase==null&&activityWeight<=.0001f)return;
        boolean ads=plan.action.startsWith("iron_sight_");
        var source=new NativeControlCompositor.Source(sample(plan.clip,phase,ads),activityWeight);
        if(runtimeBase!=null)runtimeBase.add(source);
        if(activityWeight<=.0001f)return;
        base.add(source);
        for(var layer:plan.layers) {
            // Action-local values belong to this selected clip at its frozen
            // shot phase. A replayed transition cannot read another shot's
            // global action channel or advance the old clip's curve time.
            var local=layer.input;
            float weight=layer.weightMode==1?layer.literal:local!=null?local.sample(phase):(float)parameters.applyAsDouble(layer.weight);
            float clock;
            if(layer.clock.mode()==2)clock=(float)parameters.applyAsDouble(layer.clock.parameter());
            else {
                if(layerPhases==null)throw new IllegalArgumentException("Unbound original integrated layer clock");
                clock=layerPhases.sample(layer.id,layer.clip,layer.clock,clips.get(layer.clip).curve.duration());
            }
            if(!Float.isFinite(weight)||weight<0||!Float.isFinite(clock))throw new IllegalArgumentException("Invalid original layer input");
            layers.computeIfAbsent(layer.id,ignored->new ArrayList<>()).add(
                new NativeControlCompositor.Source(sample(layer.clip,Math.clamp(clock,0,1),ads),weight*activityWeight));
        }
    }

    private NativeControlCompositor.Sample sample(String tag,float phase,boolean ads) {
        Clip clip=clips.get(tag);if(clip==null)throw new IllegalArgumentException("Unknown source curve "+tag);
        var sample=clip.curve.sample(phase,clip.accepted);
        if(!ads||adsBasis.length==0)return sample;
        if(sample.compositionMode()==0) {
            float[][] values=NativeControlCompositor.compose(rest,List.of(new NativeControlCompositor.Layer(0,1,
                List.of(new NativeControlCompositor.Source(sample,1)))));
            // The original source-prefix exclusion also applies to an MC
            // basis. Expanding it would overwrite the previous HIP tail.
            int count=sample.acceptedControls();
            var transformed=new Matrix4d();
            var local=new Matrix4d();
            var p=new Vector3d();var q=new Quaterniond();var scale=new Vector3d();
            for(int i=0;i<Math.min(count,adsBasis.length);i++) {
                var value=values[i];
                local.translationRotateScale(p.set(value[4],value[5],value[6]),
                        q.set(value[0],value[1],value[2],value[3]).normalize(),scale.set(value[7]));
                transformed.set(adsBasis[i]).mul(local);
                transformed.getTranslation(p);transformed.getUnnormalizedRotation(q).normalize();transformed.getScale(scale);
                value[0]=(float)q.x;value[1]=(float)q.y;value[2]=(float)q.z;value[3]=(float)q.w;
                value[4]=(float)p.x;value[5]=(float)p.y;value[6]=(float)p.z;value[7]=(float)scale.x;
            }
            int[] all=new int[count];for(int i=0;i<count;i++)all[i]=i;
            return new NativeControlCompositor.Sample(0,count,values,new int[][]{all,all,all});
        }
        // A * (base rotation * delta rotation, base translation + delta T):
        // delta quaternion/scale stay local; delta T changes by A.linear only.
        float[][] values=sample.controls();
        var p=new Vector3d();
        for(int i:sample.masks()[2])if(i<sample.acceptedControls()&&i<adsBasis.length) {
            adsBasis[i].transformDirection(p.set(values[i][4],values[i][5],values[i][6]));
            values[i][4]=(float)p.x;values[i][5]=(float)p.y;values[i][6]=(float)p.z;
        }
        return sample;
    }

    private static String tag(String clip){return (clip.startsWith("native.")?clip.substring(7):clip).toUpperCase(java.util.Locale.ROOT);}
    private static Matrix4d matrix(double[][] a){var m=new Matrix4d();for(int r=0;r<4;r++)for(int c=0;c<4;c++)m.set(c,r,a[r][c]);return m.determineProperties();}
}
