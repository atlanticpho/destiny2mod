package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.sound.NativeAudioRtpcMix;
import com.atlanticpho.destiny2mod.client.sound.NativeAudioCurve;
import com.atlanticpho.destiny2mod.client.sound.NativePcmEffectSound;
import com.atlanticpho.destiny2mod.client.sound.NativeSoundChannelParameters;
import com.atlanticpho.destiny2mod.mixin.client.SoundManagerAccessor;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** MC playback adapter for the ten definitions selected by Solar's thirteen Work6 rows.
 * The profile owns media, ordered playback branches and compiled voice curves.
 * MC owns spatial channels, listener occlusion, category volume and PCM resampling.
 * Does not register an event, run native Wwise, or assume a virtual child is its carrier.
 */
final class NativeSolarMcAudioPlayback implements NativeSolarWork6.Playback,AutoCloseable {
    private static final ResourceLocation PROFILE=ResourceLocation.fromNamespaceAndPath("destiny2mod","solar/2216698406/audio.json");
    /** Selected source action timing, in seconds.1DFF100 reads delay58;
     * 1DFF1C0 reads transition59 next to the action's original fade curve. */
    private static final ActionTime IMMEDIATE=new ActionTime(0,0);
    record ActionTime(float delaySeconds,float fadeSeconds) {
        ActionTime { if(!Float.isFinite(delaySeconds)||!Float.isFinite(fadeSeconds)||delaySeconds<0||fadeSeconds<0)
            throw new IllegalArgumentException("Invalid selected source action time"); }
    }
    @FunctionalInterface interface ActionTiming {
        ActionTime originalActionTime(int soundTag,int actionId,JsonObject originalRawProperties);
    }
    record Profile(String eventPrefix,
                           int outputChannels,boolean spatialPoints,Map<Integer,JsonObject> definitions,Map<String,Float> defaults,
                           Map<String,SkillAudioMedia> media,Map<Integer,Map<String,NativeAudioRtpcMix.Definition>> mixes, Map<Integer,Map<String,Float>> clocks){
        Profile(String eventPrefix,
                int outputChannels,boolean spatialPoints,Map<Integer,JsonObject> definitions,Map<String,Float> defaults,Map<String,SkillAudioMedia> media){
            this(eventPrefix,outputChannels,spatialPoints,playbackDefinitions(definitions),
                    defaults,media,prepareMixes(definitions),prepareClocks(definitions));
        }
    }
    // Only the event binding and node graph are walked by sessions. Clocks
    // and mixes consume the original properties and curves during preparation.
    // Build a new view so other readers of the source bank are unaffected.
    private static Map<Integer,JsonObject> playbackDefinitions(Map<Integer,JsonObject> banks){
        var result=new HashMap<Integer,JsonObject>();
        var copies=new SourceJsonCopies();
        banks.forEach((id,bank)->{
            var definition=new JsonObject();
            definition.add("binding",bank.get("binding"));
            var nodes=new JsonObject();
            bank.getAsJsonObject("nodes").entrySet().forEach(entry->{
                var node=new JsonObject();
                entry.getValue().getAsJsonObject().entrySet().forEach(field->{
                    String key=field.getKey();
                    if(!key.equals("voice_curves")&&!key.equals("properties"))
                        node.add(key,field.getValue());
                });
                nodes.add(entry.getKey(),node);
            });
            definition.add("nodes",nodes);
            result.put(id,copies.copy(definition));
        });
        return Map.copyOf(result);
    }
    private static Map<Integer,Map<String,Float>> prepareClocks(Map<Integer,JsonObject> definitions){
        var result=new HashMap<Integer,Map<String,Float>>();
        definitions.forEach((tag,bank)->{
            var durations=new HashMap<String,Float>();
            for(var node:bank.getAsJsonObject("nodes").entrySet()){
                if(!node.getValue().getAsJsonObject().has("voice_curves"))continue;
                for(var curve:node.getValue().getAsJsonObject().getAsJsonArray("voice_curves")){
                    var spec=curve.getAsJsonObject();
                    if(!spec.has("time_modulator"))continue;
                    var props=spec.getAsJsonObject("time_modulator").getAsJsonObject("properties");
                    float seconds=props.get("17").getAsFloat();
                    String key=spec.get("parameter").getAsString();
                    Float old=durations.put(key,seconds);
                    if(!Float.isFinite(seconds)||seconds<=0||props.get("0").getAsFloat()!=1
                            ||(props.has("1")&&props.get("1").getAsFloat()!=0)
                            ||(props.has("18")&&props.get("18").getAsFloat()!=0)
                            ||spec.get("parameter_type").getAsInt()!=4||old!=null&&old!=seconds)
                        throw new IllegalArgumentException("Unsupported source time modulator "+key);
                }
            }
            if(!durations.isEmpty())result.put(tag,Map.copyOf(durations));
        });
        return Map.copyOf(result);
    }
    static Map<Integer,Map<String,NativeAudioRtpcMix.Definition>> prepareMixes(Map<Integer,JsonObject> banks){
        var result=new HashMap<Integer,Map<String,NativeAudioRtpcMix.Definition>>();
        for(var bank:banks.entrySet()){
            var nodes=bank.getValue().getAsJsonObject("nodes");
            var leaves=new HashMap<String,NativeAudioRtpcMix.Definition>();
            for(var entry:nodes.entrySet()){
                if(!entry.getValue().getAsJsonObject().get("kind").getAsString().equals("CAkSound"))continue;
                var curves=new JsonArray();float volume=0,pitch=0;
                var seen=new HashSet<String>();String current=entry.getKey();
                while(nodes.has(current)&&seen.add(current)){
                    var node=nodes.getAsJsonObject(current);var properties=node.getAsJsonObject("properties");
                    if(properties.has("0"))volume+=properties.get("0").getAsFloat();
                    if(properties.has("1"))pitch+=properties.get("1").getAsFloat();
                    for(var curve:node.getAsJsonArray("voice_curves"))curves.add(curve);
                    current=node.get("parent").getAsString();
                }
                var mix=new JsonObject();mix.addProperty("volume_db",volume);mix.addProperty("pitch_cents",pitch);mix.add("rtpc_curves",curves);
                leaves.put(entry.getKey(),NativeAudioRtpcMix.prepare(mix));
            }
            result.put(bank.getKey(),Map.copyOf(leaves));
        }
        return Map.copyOf(result);
    }
    private static volatile Map<ResourceLocation,Profile> profiles=Map.of();
    private static final class Mix {
        final NativeAudioRtpcMix source;
        volatile float gain=1,pitch=1,positioning=Float.NaN;
        Mix(NativeAudioRtpcMix.Definition definition) { source=new NativeAudioRtpcMix(definition); }
    }
    private record ParameterRamp(String key,float from,float to,float start,float duration) {}
    private record Trigger(float at,String node,float fade,int curve) {}
    private record Scheduled(float at,Session session,JsonObject action,ActionTime time) {}
    private final NativeSolarActorScene scene;
    private final Entity owner;
    private final java.util.UUID fieldOwner;
    private Supplier<Vec3> actualMcPlacement;
    private final ActionTiming timing;
    private final RandomSource random;
    private final Profile profile;
    private final String eventPrefix;
    private final int outputChannels;
    private final Map<Integer,JsonObject> definitions;
    private final Map<String,Float> sharedInputs=new HashMap<>();
    private final Map<String,String> switches=new HashMap<>();
    private final Map<Integer,Session> controlled=new LinkedHashMap<>();
    private final List<Session> sessions=new ArrayList<>();
    private final List<Scheduled> pending=new ArrayList<>();
    private float now;
    private int nextHandle=1;
    private boolean closed;

    NativeSolarMcAudioPlayback(NativeSolarActorScene actualScene,Entity actualOwner,long hostSeed) {
        this(actualScene,actualOwner,hostSeed,NativeSolarMcAudioPlayback::originalActionTiming);
    }
    private static ActionTime originalActionTiming(int sound,int action,JsonObject properties) {
        for(String key:properties.keySet())if(!key.equals("58")&&!key.equals("59"))
            throw new IllegalArgumentException("Additional source action property in selected Solar event");
        //1DFF750 converts delay milliseconds into sample ticks;59 is retained in
        //milliseconds for the action transition. MC's frame timeline is seconds.
        float delay=properties.has("58")?properties.get("58").getAsFloat():0;
        float fade=properties.has("59")?properties.get("59").getAsFloat():0;
        return new ActionTime(delay*.001f,fade*.001f);
    }

    NativeSolarMcAudioPlayback(NativeSolarActorScene actualScene,Entity actualOwner,long hostSeed,ActionTiming actualTiming) {
        this(actualScene,actualOwner,hostSeed,actualTiming,PROFILE,null,null);
    }
    /** Explicit MC entity placement for another source-owned profile. Native
     * sequence/socket allocation remains the responsibility of its own host. */
    NativeSolarMcAudioPlayback(Entity actualOwner,long hostSeed,ResourceLocation profile) {
        this(actualOwner,hostSeed,profile,null);
    }
    NativeSolarMcAudioPlayback(Entity actualOwner,long hostSeed,ResourceLocation profile,
            Supplier<Vec3> actualMcPlacement) {
        this(null,actualOwner,hostSeed,NativeSolarMcAudioPlayback::originalActionTiming,profile,actualMcPlacement,null);
    }
    NativeSolarMcAudioPlayback(java.util.UUID fieldOwner,Vec3 anchor,long seed,ResourceLocation profile){
        this(null,null,seed,NativeSolarMcAudioPlayback::originalActionTiming,profile,()->Objects.requireNonNull(anchor),fieldOwner);
    }
    private boolean ownedBy(Entity listener){
        return listener!=null&&(fieldOwner==null?owner==listener:fieldOwner.equals(listener.getUUID()));
    }
    private NativeSolarMcAudioPlayback(NativeSolarActorScene actualScene,Entity actualOwner,long hostSeed,
            ActionTiming actualTiming,ResourceLocation sourceProfile,Supplier<Vec3> actualMcPlacement,java.util.UUID fieldOwner) {
        scene=actualScene;this.fieldOwner=fieldOwner;owner=actualMcPlacement==null?Objects.requireNonNull(actualOwner):actualOwner;
        this.actualMcPlacement=actualMcPlacement;
        timing=Objects.requireNonNull(actualTiming);random=RandomSource.create(hostSeed);
        profile=Objects.requireNonNull(profiles.get(sourceProfile),"Unpublished source audio profile");
        eventPrefix=profile.eventPrefix();outputChannels=profile.outputChannels();definitions=profile.definitions();
        sharedInputs.putAll(profile.defaults());
    }

    static void linkPlayback(){
        NativeRenderLayout.link(NativeSolarMcAudioPlayback.class);
        NativeRenderLayout.link(Voice.class);
    }
    static void resources(Map<ResourceLocation,Profile> prepared){
        profiles=prepared;
    }

    /** Explicit MC game-state overrides; otherwise retain the actual original init-bank value. */
    void storeMcParameter(int originalName,float value) {
        if(!Float.isFinite(value))throw new IllegalArgumentException("Nonfinite audio input");
        String key=key(originalName);if(!sharedInputs.containsKey(key))throw new IllegalArgumentException("Not a selected Solar voice input");
        sharedInputs.put(key,value);
    }
    void storeMcSwitch(int originalGroup,int originalValue) { switches.put(key(originalGroup),key(originalValue)); }

    @Override public void playOneShot(NativeSolarWork6.Definition source,NativeSolarWork6.Placement placement,NativeSolarAudioParameters parameters) {
        start(source,placement,parameters,false);
    }
    @Override public int startControlled(NativeSolarWork6.Definition source,NativeSolarWork6.Placement placement,NativeSolarAudioParameters parameters) {
        return start(source,placement,parameters,true);
    }
    private int start(NativeSolarWork6.Definition source,NativeSolarWork6.Placement placement,NativeSolarAudioParameters parameters,boolean store) {
        if(closed)throw new IllegalStateException("Solar playback owner retired");
        var p=(NativeSolarAudioPlacement)placement;
        // A source allocation always needs its actual placement. A separate
        // MC host intentionally supplies its real entity through the MC entry.
        if(scene!=null&&p==null)throw new IllegalArgumentException("Missing original audio placement");
        if(p!=null&&p.mode13B==255)return -1;
        var definition=Objects.requireNonNull(definitions.get(source.soundTag()),"Sound is outside the thirteen owned works");
        var binding=definition.getAsJsonObject("binding");
        if(hex(binding.get("entry_event").getAsString())!=source.entryEvent())throw new IllegalArgumentException("Source audio event differs");
        if(source.companionEvent()!=NativeSolarWork6.EMPTY_NAME
                &&hex(binding.get("companion_event").getAsString())!=source.companionEvent())
            throw new IllegalArgumentException("Source companion audio event differs");
        var session=new Session(source,definition,p,parameters);sessions.add(session);
        int handle=store?nextHandle++:-1;if(store)controlled.put(handle,session);
        event(session,key(source.entryEvent()));
        return handle;
    }
    void playMcOneShot(NativeSolarWork6.Definition source) {
        if(scene!=null)throw new IllegalStateException("Original source allocation owns this player");
        start(source,null,NativeSolarAudioParameters.ownedWork6(List.of(),-1,null),false);
    }
    int startMcControlled(NativeSolarWork6.Definition source) {
        if(scene!=null||source.companionEvent()==NativeSolarWork6.EMPTY_NAME)throw new IllegalStateException("Explicit MC controlled source required");
        return start(source,null,NativeSolarAudioParameters.ownedWork6(List.of(),-1,null),true);
    }
    // A single MC sound object survives the equipped -> released transition.
    // Retire future starts owned by the old timeline, not its audible voices:
    // the incoming bank must still find those for its authored Stop ramp.
    void transferPlacement(int retiredSequence,Supplier<Vec3> placement){
        if(scene!=null||closed)throw new IllegalStateException("Invalid MC audio transfer");
        pending.removeIf(p->p.session.source.sequence()==retiredSequence
                &&p.action.get("kind").getAsString().equals("CAkActionPlay"));
        actualMcPlacement=placement;
    }
    boolean idle(){return sessions.isEmpty()&&pending.isEmpty();}
    @Override public void parameter(int handle,int name,float value) {
        var session=controlled.get(handle);if(session!=null)session.inputs.put(key(name),value);
    }
    @Override public void stop(int handle,float fade,int mode) {
        if(fade!=-1||mode!=4)throw new IllegalArgumentException("Not an owned Work6 stop request");
        var session=controlled.remove(handle);if(session==null)return;
        session.stopped=true;event(session,key(session.source.companionEvent()));
    }

    private void event(Session session,String event) {
        scheduleActions(session,session.nodes.getAsJsonObject(event).getAsJsonArray("actions"));
    }
    private void scheduleActions(Session session,JsonArray actions) {
        for(var a:actions) {
            var action=session.nodes.getAsJsonObject(a.getAsString());
            if(action.has("play_percent")&&random.nextFloat()*100f>=action.get("play_percent").getAsFloat())continue;
            var properties=action.getAsJsonObject("action_properties");
            ActionTime time=properties.size()==0?IMMEDIATE:Objects.requireNonNull(
                    timing.originalActionTime(session.source.soundTag(),hex(a.getAsString()),properties));
            if(time.delaySeconds()>0)pending.add(new Scheduled(now+time.delaySeconds(),session,action,time));
            else action(session,action,time);
        }
    }
    private void action(Session session,JsonObject action,ActionTime time) {
        String target=action.get("target").getAsString();

        switch(action.get("kind").getAsString()) {
            case "CAkActionPlayEvent" -> event(session,target);
            case "CAkActionPlay" -> playNode(session,target,time.fadeSeconds(),action.get("fade_curve").getAsInt());
            case "CAkActionSetGameParameter" -> {
                float start=session.inputs.getOrDefault(target,sharedInputs.get(target));
                session.ramp=new ParameterRamp(target,start,action.get("absolute_value").getAsFloat(),now,time.fadeSeconds());
            }
            case "CAkActionSetAkProp" -> {
                for(var voice:session.voices)if(voice.includes(target))voice.property(action,time.fadeSeconds());
            }
            case "CAkActionStop","CAkActionBreak" -> {
                // The explicit MC entity host owns one source sound object
                // across its repeated shot events. Source Stop trims the prior
                // shot of that same object before starting the next grain.
                boolean external=action.has("external_stop_target")&&action.get("external_stop_target").getAsBoolean();
                for(int i=pending.size()-1;i>=0;i--){
                    var p=pending.get(i);
                    if(!p.action.get("target").getAsString().equals(target))continue;
                    if(scene==null?p.session.source.soundTag()==session.source.soundTag()||external&&p.session.nodes.has(target)
                            :p.session==session)pending.remove(i);
                }
                boolean finish=action.get("kind").getAsString().equals("CAkActionBreak")&&action.has("finish_current");
                if(scene!=null)session.stopTarget(target,finish,action,time);
                else for(var active:sessions)if(active.source.soundTag()==session.source.soundTag()||external&&active.nodes.has(target))
                    active.stopTarget(target,finish,action,time);
            }
            case "CAkActionSeek" -> {
                if(!action.get("seek_relative").getAsBoolean()||action.get("snap").getAsInt()!=0)
                    throw new IllegalArgumentException("Non-owned seek mode");
                float fraction=action.get("seek").getAsFloat()+action.get("seek_min").getAsFloat()
                        +(action.get("seek_max").getAsFloat()-action.get("seek_min").getAsFloat())*random.nextFloat();
                for(var voice:session.voices)if(voice.includes(target))voice.seek(fraction);
            }
            default -> throw new IllegalStateException("Non-owned Solar audio action");
        }
    }
    @NativeRenderLayout.FrameEntry
    private void playNode(Session session,String id,float fade,int fadeCurve) {
        var n=session.nodes.getAsJsonObject(id);String kind=n.get("kind").getAsString();
        if(kind.equals("CAkLayerCntr")||kind.equals("CAkActorMixer")) {
            for(var child:n.getAsJsonArray("children"))playNode(session,child.getAsString(),fade,fadeCurve);
        } else if(kind.equals("CAkSwitchCntr")) {
            String group=n.get("group").getAsString();String selected=switches.getOrDefault(group,n.get("default").getAsString());
            // Same listener-owner perspective semantics as the existing MC weapon audio adapter.
            if(group.equals(key(3264262460L)))selected=key(ownedBy(Minecraft.getInstance().player)?4242892217L:2369155019L);
            var choices=n.getAsJsonObject("switches").getAsJsonArray(selected);
            if(choices==null)choices=n.getAsJsonObject("switches").getAsJsonArray(n.get("default").getAsString());
            for(var child:choices)playNode(session,child.getAsString(),fade,fadeCurve);
        } else if(kind.equals("CAkRanSeqCntr")&&n.get("continuous").getAsBoolean()&&n.get("transition_mode").getAsInt()==5){
            if(n.has("trigger_min_ms")){
                if(session.rates==null)session.rates=new ArrayList<>();
                var rate=new TriggerRate(session,id);
                if(rate.advance(fade,fadeCurve))session.rates.add(rate);
                return;
            }
            // TriggerRate spaces the *starts* of voices. The preceding clip can overlap the next.
            var choices=n.getAsJsonArray("choices");
            float interval=n.get("transition_ms").getAsFloat()/1000f;
            for(int i=0;i<choices.size();i++){
                String child=choices.get(i).getAsJsonObject().get("node").getAsString();
                if(i==0)playNode(session,child,fade,fadeCurve);
                else session.trigger(new Trigger(now+i*interval,child,0,fadeCurve));
            }
        } else {
            var cursor=new Cursor(session,id);String first=cursor.next();if(first==null)return;
            var voice=new Voice(session,id,cursor,first,fade,fadeCurve);session.voices.add(voice);
            Minecraft.getInstance().getSoundManager().play(voice);
        }
    }

    /** Continuous random TriggerRate shares selection history across overlapping voices. */
    private final class TriggerRate {
        final Cursor cursor;
        final float interval,lo,hi;
        float next;
        TriggerRate(Session session,String id){
            cursor=new Cursor(session,id);next=now;
            interval=cursor.node.get("transition_ms").getAsFloat();
            lo=cursor.node.get("trigger_min_ms").getAsFloat();
            hi=cursor.node.get("trigger_max_ms").getAsFloat();
        }
        boolean advance(float fade,int curve){
            while(next<=now){
                // A rate-driven ordered list can alternate switch containers.
                // Select the switch at each onset, before descending to its leaf.
                String leaf;
                if(cursor.node.get("mode").getAsInt()==1){
                    if(cursor.session.stopped)return false;
                    var choices=cursor.node.getAsJsonArray("choices");
                    int loops=cursor.node.get("loops").getAsInt();
                    if(choices.isEmpty()||loops!=0&&cursor.round>=loops)return false;
                    leaf=choices.get(cursor.step++).getAsJsonObject().get("node").getAsString();
                    if(cursor.step==choices.size()){cursor.step=0;cursor.round++;}
                }else leaf=cursor.next();
                if(leaf==null)return false;
                playNode(cursor.session,leaf,fade,curve);
                next+=(interval+lo+cursor.rng.nextFloat()*(hi-lo))*.001f;
                fade=0;
            }
            return true;
        }
    }
    /** Called by the whole-grenade owner; no separate event subscriber or timer. */
    void frame(float deltaSeconds) {
        if(closed)return;if(!Float.isFinite(deltaSeconds)||deltaSeconds<0)throw new IllegalArgumentException("Invalid audio frame time");
        now+=deltaSeconds;
        // Remove the complete due cohort before callbacks can schedule or stop another event.
        ArrayList<Scheduled> due=null;
        int write=0;
        for(int i=0;i<pending.size();i++){
            var event=pending.get(i);
            if(event.at<=now){
                if(due==null)due=new ArrayList<>();
                due.add(event);
            }else{
                if(write!=i)pending.set(write,event);
                write++;
            }
        }
        for(int i=pending.size()-1;i>=write;i--)pending.remove(i);
        if(due!=null)for(var event:due)action(event.session,event.action,event.time);
        for(var session:sessions) {
            session.sampleInputs();
            if(session.rates!=null)session.rates.removeIf(rate->!rate.advance(0,4));
            while(session.triggers!=null&&!session.triggers.isEmpty()){
                var trigger=session.triggers.peek();
                if(trigger.at()>now)break;
                session.triggers.remove();
                playNode(session,trigger.node(),trigger.fade(),trigger.curve());
            }
            for(var voice:session.voices)voice.frame();
            session.voices.removeIf(Voice::isStopped);
        }
        idle:for(int i=sessions.size()-1;i>=0;i--){
            var owner=sessions.get(i);
            if(!owner.voices.isEmpty()||owner.rates!=null&&!owner.rates.isEmpty()
                    ||owner.triggers!=null&&!owner.triggers.isEmpty()||controlled.containsValue(owner))continue;
            for(int k=0;k<pending.size();k++)if(pending.get(k).session==owner)continue idle;
            sessions.remove(i);
        }
    }
    @Override public void close() {
        if(closed)return;closed=true;pending.clear();controlled.clear();
        for(var s:sessions)for(var voice:s.voices)voice.stopMc();sessions.clear();
    }

    private final class Session implements com.atlanticpho.destiny2mod.client.sound.NativeAudioRtpcMix.Inputs {
        private Entity samplingListener;
        private float obstruction;
        @Override public float sample(String hash){
            Float bound=inputs.get(hash);
            if(bound!=null)return bound;
            if(hash.equals("39FD3B24"))return ownedBy(samplingListener)?1:0;
            if(hash.equals("462B3CA3")){
                // Original built-in 6. Query the actual world once per spatial
                // update, only if a live mix consumes this parameter.
                if(obstruction<0){
                    var listener=samplingListener;
                    obstruction=listener!=null&&listener.level().clip(new ClipContext(listener.getEyePosition(),position,
                            ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,listener)).getType()!=HitResult.Type.MISS?100:0;
                }
                return obstruction;
            }
            return Objects.requireNonNull(sharedInputs.get(hash),"Unbound selected audio parameter");
        }
        final NativeSolarWork6.Definition source;
        final NativeSolarAudioPlacement placement;
        final long sourceEntityAllocation;
        final JsonObject nodes;
        final Map<String,Float> inputs=new HashMap<>();
        final Map<String,Mix> mixes=new HashMap<>();
        final List<Voice> voices=new ArrayList<>();
        List<TriggerRate> rates;
        java.util.PriorityQueue<Trigger> triggers;
        void trigger(Trigger request){
            if(triggers==null)triggers=new java.util.PriorityQueue<>(java.util.Comparator.comparingDouble(Trigger::at));
            triggers.add(request);
        }
        void stopTarget(String target,boolean finish,JsonObject action,ActionTime time){
            if(rates!=null)for(int i=rates.size()-1;i>=0;i--)
                if(includes(rates.get(i).cursor.id,target))rates.remove(i);
            if(finish)return;
            if(triggers!=null)triggers.removeIf(trigger->includes(trigger.node(),target));
            for(var voice:voices)if(voice.includes(target))voice.fadeOut(time.fadeSeconds(),action.get("fade_curve").getAsInt());
        }
        boolean includes(String current,String selected){
            for(int remaining=nodes.size();remaining>0&&nodes.has(current);remaining--){
                if(current.equals(selected))return true;
                current=nodes.getAsJsonObject(current).get("parent").getAsString();
            }
            return false;
        }
        final float started=now;
        ParameterRamp ramp;
        Map<String,Float> clocks;
        boolean stopped;
        Vec3 position;

        Session(NativeSolarWork6.Definition source,JsonObject definition,NativeSolarAudioPlacement placement,NativeSolarAudioParameters parameters) {
            this.source=source;this.placement=placement;nodes=definition.getAsJsonObject("nodes");
            sourceEntityAllocation=scene==null?0:scene.actors().require(placement.sourceEntity).allocation();
            for(int i=0;i<6;i++)if(parameters.originalName00(i)!=NativeSolarWork6.EMPTY_NAME)
                inputs.put(key(parameters.originalName00(i)),parameters.originalValue18(i));
            clocks=profile.clocks().get(source.soundTag());
            for(var e:profile.mixes().get(source.soundTag()).entrySet())mixes.put(e.getKey(),new Mix(e.getValue()));

            sampleInputs();
        }
        void sampleInputs() {
            if(clocks!=null)for(var e:clocks.entrySet())inputs.put(e.getKey(),Math.min(now-started,e.getValue()));
            if(ramp!=null){
                float t=ramp.duration<=0?1:Math.clamp((now-ramp.start)/ramp.duration,0f,1f);
                inputs.put(ramp.key,ramp.from+(ramp.to-ramp.from)*t);
                if(t==1)ramp=null;
            }
            NativeSolarWork33.Pose pose=null;
            boolean live=scene!=null&&scene.actors().resolveOriginal(placement.sourceEntity,sourceEntityAllocation)!=null;
            if(live&&placement.mode13B==4) {
                var sampled=placement.socket20.sample(1,0);
                pose=sampled.poses().isEmpty()?sampled.zeroCountPose():sampled.poses().getFirst();
                if(pose==null)throw new IllegalStateException("Source socket did not publish an audio pose");
            } else if(live)pose=scene.originalEntityPose(placement.sourceEntity);
            // A source companion tail keeps the final spatial point after its owner
            // retires; it cannot sample an unrelated replacement allocation.
            if(pose!=null) { var p=pose.positionScale();position=scene.sourceSpace().positionToMc(new Vec3(p[0],p[1],p[2])); }
            else if(scene==null&&(owner==null||!owner.isRemoved()&&owner.isAlive())){
                var actual=actualMcPlacement==null?owner.position():actualMcPlacement.get();
                if(actual!=null){
                    if(!Double.isFinite(actual.x)||!Double.isFinite(actual.y)||!Double.isFinite(actual.z))
                        throw new IllegalArgumentException("Nonfinite actual super audio placement");
                    position=actual;
                }else Objects.requireNonNull(position,"Audio placement retired before first publication");
            }
            else Objects.requireNonNull(position,"Audio placement retired before first publication");
            samplingListener=Minecraft.getInstance().player;
            obstruction=-1;
            try{
                for(var mix:mixes.values()) {
                    mix.source.updateSpatial(this);
                    mix.gain=mix.source.gain();mix.pitch=mix.source.pitch();mix.positioning=mix.source.positioningBlend();
                }
            }finally{samplingListener=null;}
        }
    }

    /** Only the random/sequence combinations actually found in the selected profile.
     * Each cursor owns its history; no unrelated game-wide playlist system is recreated. */
    private final class Cursor {
        final Session session;final JsonObject node;final String id;final RandomSource rng;
        final ArrayDeque<Integer> recent=new ArrayDeque<>();final Set<Integer> bag=new HashSet<>();
        Cursor child;int step,round;boolean emitted;
        Cursor(Session session,String id) { this(session,id,random.nextLong()); }
        Cursor(Session session,String id,long seed) { this.session=session;this.id=id;node=session.nodes.getAsJsonObject(id);rng=RandomSource.create(seed); }
        String mediaRoot(){
            // After selecting the first leaf only a continuing ancestor can
            // move this voice into another branch.
            if(child==null||node.has("continuous")&&node.get("continuous").getAsBoolean()
                    &&(node.get("loops").getAsInt()==0||round<node.get("loops").getAsInt()))return id;
            return child.mediaRoot();
        }
        String next() {
            if(node.get("kind").getAsString().equals("CAkSound")) {
                if(emitted||node.get("silence").getAsBoolean())return null;emitted=true;return id;
            }
            if(!node.get("kind").getAsString().equals("CAkRanSeqCntr"))throw new IllegalArgumentException("Nested non-playlist Solar node");
            var choices=node.getAsJsonArray("choices");int count=choices.size();
            for(int bounded=0;bounded<1024;bounded++) {
                if(child!=null) { String value=child.next();if(value!=null)return value;child=null; }
                boolean sequence=node.get("mode").getAsInt()==1;
                if(!node.get("continuous").getAsBoolean()&&emitted)return null;
                int loops=node.get("loops").getAsInt();if(loops!=0&&round>=loops)return null;
                int selected;
                if(sequence) { selected=step++;if(step==count){step=0;round++;} }
                else {
                    if(bag.size()==count)bag.clear();
                    boolean shuffle=node.get("random_mode").getAsInt()==1;
                    // Preserve source iteration order and exactly one RNG draw, even for zero total weight.
                double total=0;
                selected=-1;
                for(int i=0;i<count;i++)if((!shuffle||!bag.contains(i))&&!recent.contains(i)){
                    total+=choices.get(i).getAsJsonObject().get("weight").getAsDouble();
                    selected=i;
                }
                boolean allowRecent=selected<0;
                if(allowRecent)for(int i=0;i<count;i++)if(!shuffle||!bag.contains(i)){
                    total+=choices.get(i).getAsJsonObject().get("weight").getAsDouble();
                    selected=i;
                }
                double draw=rng.nextDouble()*total;
                for(int i=0;i<selected;i++)if((!shuffle||!bag.contains(i))&&(allowRecent||!recent.contains(i))){
                    draw-=choices.get(i).getAsJsonObject().get("weight").getAsDouble();
                    if(draw<0){selected=i;break;}
                }
                bag.add(selected);recent.addLast(selected);int avoid=Math.min(node.get("avoid").getAsInt(),count-1);
                    while(recent.size()>avoid)recent.removeFirst();round++;
                }
                emitted=true;child=new Cursor(session,choices.get(selected).getAsJsonObject().get("node").getAsString(),rng.nextLong());
            }
            throw new IllegalStateException("Selected Solar playlist contains no audible leaf");
        }
    }

    private final class Voice extends AbstractTickableSoundInstance implements NativePcmEffectSound {
        private boolean effectPool;
        @Override public void staticPoolSelected(){
            effectPool=true;
            // The sound engine has acquired this voice's channel and is resuming play.
            if(releaseAwaitingChannel){fadeStart=now;releaseAwaitingChannel=false;}
        }
        @Override public boolean staticPool(){return effectPool;}
        final Session session;final String target;final Cursor cursor;
        final CompletableFuture<Map<String,PreparedAudioClip>> samples;
        final CompletableFuture<Pcm> stream;
        volatile String currentLeaf;
        volatile boolean ended;
        float fadeStart,fadeDuration,fadeFrom=1,fadeTo=1,fadeValue=1;
        NativeAudioCurve fadeCurve;
        boolean releaseAwaitingChannel;
        NativeAudioCurve propertyRamp;
        boolean pitchProperty;
        float propertyStart,propertyDuration,propertyValue;
        volatile float pitchRatio=1;
        @NativeRenderLayout.FrameEntry
        void property(JsonObject action,float duration){
            int type=action.get("property_type").getAsInt();
            pitchProperty=type!=0x0a03;
            float to=type==0x0903?0:propertyValue+action.get("amount").getAsFloat();
            propertyStart=now;propertyDuration=duration;
            propertyRamp=ramp(propertyValue,to,action.get("fade_curve").getAsInt());
        }
        Voice(Session session,String target,Cursor cursor,String first,float fade,int curve) {
            super(SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("destiny2mod",
                    eventPrefix+session.nodes.getAsJsonObject(first).get("media").getAsString().toLowerCase())),
                    SoundSource.PLAYERS,RandomSource.create(NativeSolarMcAudioPlayback.this.random.nextLong()));
            this.session=session;this.target=target;this.cursor=cursor;currentLeaf=first;attenuation=Attenuation.NONE;volume=1;pitch=1;
            // OpenAL spatializes point sources in mono. Keep normal stereo for
            // listener-relative cues. Resolve the channel layout BEFORE the
            // per-voice stream selects its output format.
            float initial=session.mixes.get(first).positioning;
            pointSource=profile.spatialPoints()&&(Float.isNaN(initial)||initial==100);
            samples=SkillAudioMedia.acquire(profile.media(),session.nodes,cursor.mediaRoot());
            stream=samples.thenApply(ready->new Pcm(this,ready.get(session.nodes.getAsJsonObject(first).get("media").getAsString()),first));
            stream.exceptionally(error->{ended=true;return null;});
            if(fade>0){fadeValue=0;fadeTo(1,fade,curve);}
            updateParameters();

        }
        private PreparedAudioClip clip(String leaf){
            var media=session.nodes.getAsJsonObject(leaf).get("media").getAsString();
            return Objects.requireNonNull(samples.getNow(null).get(media),"Unbound source audio media");
        }
        private final boolean pointSource;
        // Intermediate property 42 values keep stereo. The audio thread reads
        // the listener and point contributions published by the client thread.
        private record StereoBlend(float direct,float left,float right){}
        private volatile StereoBlend stereoBlend;
        int outputChannels(){return pointSource?1:NativeSolarMcAudioPlayback.this.outputChannels;}
        boolean includes(String selected) {
            return session.includes(target,selected);
        }
        void seek(float fraction) { stream.thenAccept(p->p.seek=Math.max(0,Math.min(fraction,.99999994f))); }

        void fadeOut(float duration,int curve) { if(duration==0)stopMc();else fadeTo(0,duration,curve); }
        void fadeTo(float target,float duration,int curve) {
            // A positive companion fade belongs to the voice. The skill clock can
            // advance several ticks while its async channel request is still queued.
            releaseAwaitingChannel=target==0&&!effectPool;
            fadeStart=now;fadeDuration=duration;fadeFrom=fadeValue;fadeTo=target;
            fadeCurve=ramp(fadeFrom,fadeTo,curve);

        }
        private NativeAudioCurve ramp(float from,float to,int curve){
            return new NativeAudioCurve(from,to,curve);
        }
        void frame() {
            var manager=Minecraft.getInstance().getSoundManager();
            var engine=((SoundManagerAccessor)manager).destiny2mod$soundEngine();
            if(ended||(!manager.isActive(this)&&!((NativePcmEffectSound.ChannelRequests)engine).destiny2mod$hasPendingStart(this))){
                stopMc();
                return;
            }
            updateParameters();
        }
        private void updateParameters() {
            boolean fadedIn=false;
            if(fadeCurve!=null&&!releaseAwaitingChannel) {
                float t=Math.min(1,(now-fadeStart)/fadeDuration);fadeValue=fadeCurve.sample(t);
                if(t>=1){fadeCurve=null;fadedIn=fadeTo==1;if(fadeTo==0){
                    volume=0;
                    var soundEngine=((SoundManagerAccessor)Minecraft.getInstance().getSoundManager()).destiny2mod$soundEngine();
                    ((NativeSoundChannelParameters)soundEngine).destiny2mod$updateParameters(this);
                    stopMc();return;
                }}
            }
            var p=session.position;x=p.x;y=p.y;z=p.z;
            float positioning=session.mixes.get(currentLeaf).positioning;
            boolean blended=positioning>0&&positioning<100&&!pointSource&&outputChannels()==2;
            relative=positioning==0||blended;
            var listener=Minecraft.getInstance().player;
            // MC distance adapter matches the existing host weapon sound falloff; source DSP/buses stay outside this class.
            var ear=pointSource?Minecraft.getInstance().gameRenderer.getMainCamera().getPosition():listener==null?null:listener.position();
            float distance=relative||ear==null?1:Math.max(0,1-(float)ear.distanceTo(p)/96f);
            if(blended){
                var camera=Minecraft.getInstance().gameRenderer.getMainCamera();
                var delta=p.subtract(camera.getPosition());
                var left=camera.getLeftVector();
                float pan=Math.clamp((float)delta.normalize().dot(new Vec3(left.x(),left.y(),left.z())),-1f,1f);
                float amount=positioning*.01f;
                float attenuation=Math.max(0,1-(float)delta.length()/96f);
                float point=amount*attenuation*attenuation;
                stereoBlend=new StereoBlend(1-amount,point*(float)Math.sqrt((1+pan)*.5f),
                        point*(float)Math.sqrt((1-pan)*.5f));
            }else stereoBlend=null;
            if(propertyRamp!=null){
                float t=propertyDuration==0?1:Math.min(1,(now-propertyStart)/propertyDuration);
                propertyValue=propertyRamp.sample(t);
                if(pitchProperty)pitchRatio=(float)Math.pow(2,propertyValue/1200);
                if(t>=1)propertyRamp=null;
            }
            volume=distance*distance*fadeValue;
            if(!pitchProperty&&propertyValue!=0)volume*=(float)Math.pow(10,propertyValue/20);
            var engine=((SoundManagerAccessor)Minecraft.getInstance().getSoundManager()).destiny2mod$soundEngine();

            ((NativeSoundChannelParameters)engine).destiny2mod$updateParameters(this);
        }
        void stopMc(){stop();stream.thenAccept(Pcm::close);}
        // MC evaluates volume before opening a channel. An authored fade-in
        // starts at zero but still needs its stream from the first sample.
        @Override public boolean canStartSilent(){return fadeCurve!=null&&fadeTo>0;}
        @Override public void tick(){if(ended)stopMc();}
        @Override public double getX(){return relative?0:super.getX();}
        @Override public double getY(){return relative?0:super.getY();}
        @Override public double getZ(){return relative?0:super.getZ();}
        @Override public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers,Sound sound,boolean loop) {
            return stream.thenApply(p->p);
        }
    }
    /** MC mono PCM queue: sample-accurate mode4 concatenation, with the selected source
     * per-leaf volume/pitch applied by the host. No source bus/filter/DSP is emulated. */
    private static final class Pcm implements AudioStream {
        private final NativeAudioRtpcMix.Oscillator oscillator=new NativeAudioRtpcMix.Oscillator();
        final int channels;
        final AudioFormat format;
        final Voice voice;
        final int overlapFrames;
        final boolean constantPower;
        PreparedAudioClip current,incoming;
        private final PreparedAudioClip.Reader primary=new PreparedAudioClip.Reader();
        private final PreparedAudioClip.Reader overlap;
        String incomingLeaf;
        double incomingOffset;
        boolean last;
        String leaf;double offset;boolean exhausted;volatile float seek=Float.NaN;volatile boolean closed;
        Pcm(Voice voice,PreparedAudioClip firstClip,String first){this.voice=voice;current=firstClip;leaf=first;
            var node=voice.cursor.node;
            int mode=node.has("continuous")&&node.get("continuous").getAsBoolean()?node.get("transition_mode").getAsInt():0;
            overlapFrames=mode==1||mode==2?Math.round(node.get("transition_ms").getAsFloat()*48):0;
            constantPower=mode==2;
            overlap=overlapFrames>0?new PreparedAudioClip.Reader():null;
            channels=voice.outputChannels();format=new AudioFormat(48000,16,channels,true,false);}
        @Override public AudioFormat getFormat(){return format;}
        private float sample(PreparedAudioClip.Reader reader,PreparedAudioClip clip,double at,int channel){
            int i=Math.min((int)at,clip.frames()-1);
            return reader.interpolate(clip,i,(float)(at-i),channels,channel);
        }
        // A continuous leaf needs no transition clocks or second source.
        // Leave this loop on a seek or spatial blend so the normal state
        // machine can apply the change without losing a single sample.
        private void continuous(ByteBuffer dst,PreparedAudioClip clip,Mix mix){
            int frames=clip.frames();
            double at=offset;
            while(at<frames&&dst.remaining()>=2*channels&&!closed&&Float.isNaN(seek)&&voice.stereoBlend==null){
                float step=mix.pitch*voice.pitchRatio;
                float out=mix.gain*oscillator.next(mix.source);
                int frame=(int)at;
                float fraction=(float)(at-frame);
                for(int lane=0;lane<channels;lane++){
                    float value=primary.interpolate(clip,frame,fraction,channels,lane)*out;
                    dst.putShort((short)Math.clamp(Math.round(value),Short.MIN_VALUE,Short.MAX_VALUE));
                }
                at+=step;
            }
            offset=at;
        }
        @Override public ByteBuffer read(int size)throws IOException {
            if(closed||exhausted)return null;var result=ByteBuffer.allocateDirect(size).order(ByteOrder.LITTLE_ENDIAN);
            // Leaf membership is fixed for the session. Keep the live Mix objects,
            // including volatile controls, and reselect only on a leaf change.
            var mix=voice.session.mixes.get(leaf);
            var other=incoming==null?null:voice.session.mixes.get(incomingLeaf);
            while(!closed&&result.remaining()>=2*channels) {
                var clip=current;
                int frames=clip.frames();
                if(!Float.isNaN(seek)){offset=seek*frames;seek=Float.NaN;}
                if(offset>=frames){
                    if(incoming!=null){
                        leaf=incomingLeaf;current=incoming;offset=incomingOffset;
                        incoming=null;incomingOffset=0;
                    }else{
                        leaf=last?null:voice.cursor.next();
                        if(leaf==null){exhausted=true;break;}
                        current=voice.clip(leaf);offset=0;
                    }
                    mix=voice.session.mixes.get(leaf);
                    other=null;
                    voice.currentLeaf=leaf;continue;
                }
                if(overlapFrames==0&&voice.stereoBlend==null){
                    continuous(result,clip,mix);
                    continue;
                }
                float step=mix.pitch*voice.pitchRatio;
                float left=(float)((frames-offset)/step);
                if(overlapFrames>0&&incoming==null&&!last&&left<=overlapFrames){
                    incomingLeaf=voice.cursor.next();
                    if(incomingLeaf==null)last=true;
                    else{
                        incoming=voice.clip(incomingLeaf);
                        other=voice.session.mixes.get(incomingLeaf);
                    }
                }
                float out=mix.gain,in=0;
                if(other!=null){
                    float duration=Math.min(overlapFrames,Math.min(frames/step,incoming.frames()/(other.pitch*voice.pitchRatio)));
                    float t=Math.clamp(1-left/duration,0f,1f);
                    out*=constantPower?(float)Math.cos(t*Math.PI*.5):1-t;
                    in=other.gain*(constantPower?(float)Math.sin(t*Math.PI*.5):t);
                    if(left<=duration)incomingOffset=Math.max(0,(duration-left)*other.pitch*voice.pitchRatio);
                }
                out*=oscillator.next(mix.source);
                var blend=voice.stereoBlend;
                if(blend!=null){
                    float leftSample=sample(primary,clip,offset,0)*out,rightSample=sample(primary,clip,offset,1)*out;
                    if(other!=null){
                        leftSample+=sample(overlap,incoming,incomingOffset,0)*in;
                        rightSample+=sample(overlap,incoming,incomingOffset,1)*in;
                    }
                    float mono=(leftSample+rightSample)*.5f;
                    result.putShort((short)Math.clamp(Math.round(leftSample*blend.direct()+mono*blend.left()),Short.MIN_VALUE,Short.MAX_VALUE));
                    result.putShort((short)Math.clamp(Math.round(rightSample*blend.direct()+mono*blend.right()),Short.MIN_VALUE,Short.MAX_VALUE));
                }else for(int channel=0;channel<channels;channel++){
                    float sample=sample(primary,clip,offset,channel)*out;
                    if(other!=null)sample+=sample(overlap,incoming,incomingOffset,channel)*in;
                    result.putShort((short)Math.clamp(Math.round(sample),Short.MIN_VALUE,Short.MAX_VALUE));
                }
                offset+=step;
            }

            // Let OpenAL drain the final buffer; do not stop at decoder lookahead EOF.
            return closed||result.position()==0?null:result.flip();
        }
        @Override public void close(){closed=true;}
    }
    private static int hex(String value){return (int)Long.parseUnsignedLong(value,16);}
    private static String key(long value){return String.format("%08X",value&0xffffffffL);}
}
