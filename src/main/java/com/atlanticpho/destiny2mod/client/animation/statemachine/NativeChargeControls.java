package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.client.animation.ObjectAnimation;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;

/** Original sparse draw, jump and independent hold layers.
 * The phase/hold requests are explicitly MC input adapters, not decoded D2 AI. */
public final class NativeChargeControls {
    private record HoldKey(int id,String clip) {}
    private record Key(Object sampler,String action,String clip,String ads,int phase,int scope,int charge,int holdWeight,Map<HoldKey,Float> holdPhases) {}
    private record FrozenInput(int charge,int weight,Map<HoldKey,Float> phases) {}
    public record SamplingWitness(String action,String clip,String adsClip,float actionPhase,float chargePhase,
                                  float adsWeight,float holdWeight,float holdPhase,long evaluations) {}
    private final NativeControlPosePlayer player;
    private final String phaseParameter;
    private final NativeAnimationParameters holdParameters;
    private final String holdProperty, holdWeightParameter;
    private final Map<HoldKey,Float> holdTimes=new HashMap<>();
    private final Map<HoldKey,Float> holdDurations;
    private final Map<HoldKey,NativeAnimationLayerClock.Spec> holdSpecs;
    private Map<HoldKey,Float> liveHoldPhases=Map.of();
    private final Map<Key,Map<String,NativeControlPosePlayer.Correction>> poses=new HashMap<>();
    private final Map<Key,Map<String,float[][]>> channels=new HashMap<>();
    private float charge,holdWeight,holdPhase;
    private long frames, evaluations,holdSamples;
    private String request;
    private HoldKey consumedHold;
    private SamplingWitness witness;

    /** Fixed source player, parameter program and authored hold clocks.
     * Live hold time, interpolation state and sampler caches belong to sessions. */
    public static final class Definition {
        private final NativeControlPosePlayer player;
        private final String phaseParameter,holdProperty,holdWeightParameter;
        private final NativeAnimationParameters.Program holdProgram;
        private final Map<HoldKey,Float> holdDurations;
        private final Map<HoldKey,NativeAnimationLayerClock.Spec> holdSpecs;
        public Definition(JsonObject bundle,NativeControlPosePlayer.Resources resources){
            var holdDurations=new HashMap<HoldKey,Float>();
            var holdSpecs=new HashMap<HoldKey,NativeAnimationLayerClock.Spec>();
            var adapter=bundle.getAsJsonObject("mc_adapter");
            phaseParameter=adapter.get("phase_parameter").getAsString();
            var hold=bundle.has("hold_adapter")?bundle.getAsJsonObject("hold_adapter"):null;
            holdProgram=hold==null?null:NativeAnimationParameters.compileProgram(hold.getAsJsonObject("parameters"));
            holdProperty=hold==null?null:hold.get("property_hash").getAsString();
            holdWeightParameter=hold==null?null:hold.get("weight_parameter").getAsString();
            player=new NativeControlPosePlayer(bundle,resources);
            if(hold!=null)for(var plan:bundle.getAsJsonArray("plans"))for(var value:plan.getAsJsonObject().getAsJsonArray("layers")) {
                var layer=value.getAsJsonObject();var spec=NativeAnimationLayerClock.Spec.read(layer.getAsJsonObject("clock"));
                if(spec.mode()!=3)continue;
                int id=layer.get("id").getAsInt();String tag=layer.get("clip").getAsString();var key=new HoldKey(id,tag);
                com.google.gson.JsonObject row=null;
                for(var candidate:bundle.getAsJsonArray("clips")){
                    var clip=candidate.getAsJsonObject();
                    if(tag.equals(clip.get("tag").getAsString())){row=clip;break;}
                }
                if(row==null)throw new java.util.NoSuchElementException("No value present");
                float duration=row.get("duration_seconds").getAsFloat();
                Float previous=holdDurations.putIfAbsent(key,duration);
                if(previous!=null&&Math.abs(previous-duration)>1e-6f)throw new IllegalArgumentException("Shared hold layer has unequal source durations");
                var previousSpec=holdSpecs.putIfAbsent(key,spec);
                if(previousSpec!=null&&!previousSpec.equals(spec))throw new IllegalArgumentException("Shared hold layer has unequal source clocks");
            }
            this.holdDurations=Map.copyOf(holdDurations);this.holdSpecs=Map.copyOf(holdSpecs);
        }
    }
    /** Explicit JSON readers remain for offline conversion/parity callers. */
    public NativeChargeControls(JsonObject bundle){this(bundle,null);}
    NativeChargeControls(JsonObject bundle,java.util.function.Function<String,JsonObject> resources){
        this(new Definition(bundle,location->new NativeControlClip(resources==null?
            NativeProgressiveController.resource(location):resources.apply(location))));
    }
    public NativeChargeControls(Definition definition){
        player=definition.player;phaseParameter=definition.phaseParameter;
        holdParameters=definition.holdProgram==null?null:definition.holdProgram.newState();
        holdProperty=definition.holdProperty;holdWeightParameter=definition.holdWeightParameter;
        holdDurations=definition.holdDurations;holdSpecs=definition.holdSpecs;
    }

    public void begin(float phase) {
        begin(phase,phase>=1,0);
    }

    public void request(String token) {
        if(!java.util.Objects.equals(token,request)) {request=token;holdTimes.clear();liveHoldPhases=Map.of();holdPhase=0;}
    }

    public void begin(float phase,boolean fullDrawHeld,float elapsedSeconds) {
        if(!Float.isFinite(phase)||phase<0||phase>1)throw new IllegalArgumentException("Invalid MC charge fraction");
        if(!Float.isFinite(elapsedSeconds)||elapsedSeconds<0)throw new IllegalArgumentException("Invalid MC hold elapsed time");
        charge=phase;frames++;poses.clear();channels.clear();
        if(holdParameters!=null) {
            holdParameters.begin(elapsedSeconds,Map.of(holdProperty,NativeAnimationParameters.scalar(fullDrawHeld?1:0)),Map.of(),Map.of());
            holdWeight=holdParameters.read(holdWeightParameter)[0];
            for(var entry:holdSpecs.entrySet()) {
                var key=entry.getKey();var spec=entry.getValue();float duration=holdDurations.get(key);
                if(!fullDrawHeld){holdTimes.remove(key);continue;}
                Float before=holdTimes.get(key);
                holdTimes.put(key,NativeAnimationLayerClock.advance(spec,before==null?0:before,duration,elapsedSeconds,
                    before==null,holdParameters.read(spec.parameter())[0]));
            }
            if(holdTimes.isEmpty())holdPhase=0;
            else {var key=consumedHold!=null&&holdTimes.containsKey(consumedHold)?consumedHold:holdTimes.keySet().iterator().next();holdPhase=holdTimes.get(key)/holdDurations.get(key);}
            Map<HoldKey,Float> normalized=new HashMap<>();holdTimes.forEach((key,time)->normalized.put(key,time/holdDurations.get(key)));
            liveHoldPhases=Map.copyOf(normalized);
        }
    }

    public void bind(ObjectAnimation animation,String action,String clip) {
        bind(animation,action,clip,null,()->action.startsWith("iron_sight_")?1:0);
    }
    public void bind(ObjectAnimation animation,String action,String clip,String adsClip,java.util.function.DoubleSupplier scope) {
        if(!player.supports(action,clip))return;
        if(adsClip!=null&&!player.supports("iron_sight_"+action,adsClip))throw new IllegalArgumentException("Missing original charge ADS plan");
        animation.bindPoseSampler(new ChargeSampler(animation,action,clip,adsClip,scope,null,null,null),true);
    }

    private final class ChargeSampler implements ObjectAnimation.PoseSampler {
        private final ObjectAnimation animation;
        private final String action,clip,adsClip;
        private final java.util.function.DoubleSupplier scope;
        private final Float frozenCharge,frozenHoldWeight;
        private final Map<HoldKey,Float> frozenHoldPhases;

        private ChargeSampler lastFrozenSampler;
        private FrozenInput lastFrozenInput;
        ChargeSampler(ObjectAnimation animation,String action,String clip,String adsClip,java.util.function.DoubleSupplier scope,
                      Float frozenCharge,Float frozenHoldWeight,Map<HoldKey,Float> frozenHoldPhases) {
            this.animation=animation;this.action=action;this.clip=clip;this.adsClip=adsClip;this.scope=scope;
            this.frozenCharge=frozenCharge;this.frozenHoldWeight=frozenHoldWeight;this.frozenHoldPhases=frozenHoldPhases;
        }
        @Override public ObjectAnimation.PoseSampler freeze() {
            // The old draw phase belongs to this action, not to the next
            // charge request. Retain authored clip time/live ADS separately.
            if(frozenCharge!=null)return this;
            var phases=liveHoldPhases;var input=new FrozenInput(Float.floatToIntBits(charge),Float.floatToIntBits(holdWeight),phases);
            if(lastFrozenSampler==null||!input.equals(lastFrozenInput)) {
                lastFrozenSampler=new ChargeSampler(animation,action,clip,adsClip,scope,charge,holdWeight,phases);
                lastFrozenInput=input;
            }
            // Channels share this snapshot. Retiring snapshots retain their
            // own sampler; the live action only keeps its most recent one.
            return lastFrozenSampler;
        }
        @Override public float[] sample(String node,com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel.ChannelType type,float time,float[] base) {
            if(frames==0)return base;
            float length=animation.getMaxEndTimeS();
            float phase=length>0?Math.clamp(time/length,0,1):0;
            float input=frozenCharge==null?charge:frozenCharge;
            float weight=frozenHoldWeight==null?holdWeight:frozenHoldWeight;
            var phases=frozenHoldPhases==null?liveHoldPhases:frozenHoldPhases;
            float aim=(float)Math.clamp(scope.getAsDouble(),0,1);
            var key=new Key(this,action,clip,adsClip,Float.floatToIntBits(phase),Float.floatToIntBits(aim),Float.floatToIntBits(input),Float.floatToIntBits(weight),phases);
            var sampled=poses.computeIfAbsent(key,ignored->{evaluations++;
                boolean consumesHold=player.hasIntegratedLayer(action,clip)&&(adsClip==null||aim<1)
                    ||adsClip!=null&&aim>0&&player.hasIntegratedSight(action,adsClip);
                float[] sampledHoldPhase={0};
                var result=player.sample(action,clip,phase,adsClip,aim,
                parameter->{
                    if(phaseParameter.equals(parameter))return input;
                    if("0:64".equals(parameter))return phase;
                    if(holdWeightParameter!=null&&holdWeightParameter.equals(parameter))return weight;
                    throw new IllegalArgumentException("Unbound original charge parameter "+parameter);
                },(id,tag,spec,duration)->{
                    var holdKey=new HoldKey(id,tag);float selectedPhase=phases.getOrDefault(holdKey,0f);
                    sampledHoldPhase[0]=selectedPhase;
                    if(frozenCharge==null){holdSamples++;consumedHold=holdKey;holdPhase=selectedPhase;}
                    return selectedPhase;
                });
                if(frozenCharge==null)witness=new SamplingWitness(action,clip,adsClip,phase,input,aim,
                    consumesHold?weight:0,consumesHold?sampledHoldPhase[0]:0,evaluations);
                return result;});
            var correction=sampled.get(node);if(correction==null)return base;
            // Live ADS participates in Key. All TRS readers share only this update's result.
            var value=channels.computeIfAbsent(key,ignored->new HashMap<>())
                .computeIfAbsent(node,ignored->correction.apply(animation.sampleBasePose(node,time)));
            return value[type.ordinal()].clone();
        }
    }
    public float phase(){return charge;}
    public NativeControlPosePlayer.ObjectSample sampleObjects(String action,String clip,float actionPhase,String adsClip,float aim) {
        return player.sampleObjects(action,clip,actionPhase,adsClip,aim,parameter->{
            if(phaseParameter.equals(parameter))return charge;
            if("0:64".equals(parameter))return actionPhase;
            if(holdWeightParameter!=null&&holdWeightParameter.equals(parameter))return holdWeight;
            throw new IllegalArgumentException("Unbound original charge parameter "+parameter);
        },(id,tag,spec,duration)->liveHoldPhases.getOrDefault(new HoldKey(id,tag),0f));
    }
    public float holdWeight(){return holdWeight;}
    public float holdPhase(){return holdPhase;}
    public SamplingWitness samplingWitness(){return witness;}
    public long holdSamples(){return holdSamples;}
    public long poseEvaluations(){return evaluations;}
}
