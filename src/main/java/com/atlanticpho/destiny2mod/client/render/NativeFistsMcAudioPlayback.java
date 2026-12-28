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
import java.util.concurrent.CompletionException;
import javax.sound.sampled.AudioFormat;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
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

/** MC playback adapter for the complete Work6 sources and the independently selected
 * Work30 surface sound9738. They share PCM playback, not caller contracts.
 * Source media, branch/playlist order and voice curves stay in the pinned profile.
 * Wwise bus/filter/DSP remains explicitly incomplete; no made-up filter is applied.
 * MC owns spatial channels, listener occlusion, category volume and PCM resampling.
 * Does not register an event, run native Wwise, or assume a virtual child is its carrier.
 */
final class NativeFistsMcAudioPlayback implements NativeSolarWork6.Playback,AutoCloseable {
    private static final ResourceLocation PROFILE=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/arc/fists_actions_audio/profile.json");
    private static final ResourceLocation MODEL_LINKED_PROFILE=ResourceLocation.parse(NativeFistsWork6Sources.MODEL_LINKED_PROFILE);
    private static final ResourceLocation SURFACE_PROFILE=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/arc/fists_surface_audio/profile.json");
    /** Common event identity after the original source's own caller contract
     * has executed. A surface sound never fabricates a Work6 Definition. */
    private record Source(int sequence,int workIndex,int sourceOffset,int soundTag,int entryEvent,int companionEvent,String origin){
        static Source work6(NativeSolarWork6.Definition s){return new Source(s.sequence(),s.workIndex(),s.sourceOffset(),s.soundTag(),s.entryEvent(),s.companionEvent(),"original_Work6");}
    }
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
    /** Resource-generation data; individual playbacks own inputs, clocks, RNG and voices. */
    record PreparedSource(int outputChannels,int work6MediaCount,int surfaceMediaCount,
                                  Map<Integer,SoundDefinition> definitions,Map<Integer,String> eventPrefixes,
                                  Map<String,Float> defaults,Map<String,SkillAudioMedia> clips) {}
    private static PreparedSource preparedSource;
    @EventBusSubscriber(modid="destiny2mod", value=Dist.CLIENT, bus=EventBusSubscriber.Bus.MOD)
    public static final class Reload {
        @SubscribeEvent public static void register(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener(new SimplePreparableReloadListener<PreparedSource>() {
                @Override protected PreparedSource prepare(ResourceManager manager, ProfilerFiller profiler) {
                    return prepareSource(manager);
                }

                @Override protected void apply(PreparedSource prepared, ResourceManager manager, ProfilerFiller profiler) {
                    if(preparedSource!=null)SkillAudioMedia.retire(preparedSource.clips().values());
                    SkillAudioMedia.publish(prepared.clips().values());
                    preparedSource = prepared;
                }
            });
        }
    }
    private record NodeProperty(String node,float volume,float pitch) {}
    private record MixDefinition(NativeAudioRtpcMix.Definition source,List<NativeAudioCurve> bus,List<NodeProperty> parents,String media) {}
    private record SoundDefinition(JsonObject binding,JsonObject nodes,Map<String,MixDefinition> mixes,
            Map<String,List<NativeAudioCurve>> initialDelays,List<Map<String,Object>> folded) {}
    private static final class Mix {
        final MixDefinition definition;
        final NativeAudioRtpcMix source;
        volatile float gain=1,pitch=1,positioning=Float.NaN,propertyGain=1,propertyPitch=1,outputBusGain=1;
        Mix(MixDefinition definition){this.definition=definition;source=new NativeAudioRtpcMix(definition.source());}
    }
    private record Scheduled(float at,Session session,JsonObject action,ActionTime time) {}
    private record DelayedNode(float at,Session session,String node,float fade,int curve){}
    private final List<DelayedNode> delayedNodes=new ArrayList<>();
    private final List<Trigger> triggers=new ArrayList<>();
    private final List<Map<String,Object>> facts=new ArrayList<>();
    private final java.util.concurrent.atomic.LongAdder pcmFrames=new java.util.concurrent.atomic.LongAdder(),nonzeroPcmFrames=new java.util.concurrent.atomic.LongAdder();
    private final Map<NativeSolarAudioPlacement.WeakOwner,Map<String,Map<Integer,Ramp>>> objectProperties=new LinkedHashMap<>();

    private final Entity owner;
    private final ActionTiming timing;
    private final RandomSource random;
    private final int outputChannels;
    private final int work6MediaCount,surfaceMediaCount;
    private final Map<Integer,SoundDefinition> definitions;
    private final Map<Integer,String> originalEventPrefixes;
    private final Map<String,Float> sharedInputs=new HashMap<>();
    private final Map<String,String> switches=new HashMap<>();
    private final Map<Integer,Session> controlled=new LinkedHashMap<>();
    private final List<Session> sessions=new ArrayList<>();
    private final List<Scheduled> pending=new ArrayList<>();
    private final Map<String,SkillAudioMedia> clips;
    private float now;
    private int nextHandle=1;
    private boolean closed;

    private static ActionTime originalActionTiming(int sound,int action,JsonObject properties) {
        for(String key:properties.keySet())if(!key.equals("58")&&!key.equals("59"))throw new IllegalArgumentException("Additional original action timing");
        return new ActionTime(properties.has("58")?properties.get("58").getAsFloat()*.001f:0,properties.has("59")?properties.get("59").getAsFloat()*.001f:0);
    }
    NativeFistsMcAudioPlayback(Entity actualOwner,long hostSeed) {
        this(actualOwner,hostSeed,Objects.requireNonNull(preparedSource,"Fists audio reload has not published"));
    }
    NativeFistsMcAudioPlayback(Entity actualOwner,long hostSeed,PreparedSource source) {
        owner=Objects.requireNonNull(actualOwner);
        var actualTiming=(ActionTiming)NativeFistsMcAudioPlayback::originalActionTiming;
        timing=Objects.requireNonNull(actualTiming);random=RandomSource.create(hostSeed);
        outputChannels=source.outputChannels();work6MediaCount=source.work6MediaCount();surfaceMediaCount=source.surfaceMediaCount();
        definitions=source.definitions();originalEventPrefixes=source.eventPrefixes();
        sharedInputs.putAll(source.defaults());clips=source.clips();
    }
    /** The selected caller closure owns preparation; an instance never opens
     * another ability's profiles or decodes PCM at first playback. */
    static PreparedSource prepareProfiles(ResourceProvider resources,List<JsonObject> profiles){
        if(profiles.isEmpty())throw new IllegalArgumentException("Actual source sound profiles required");
        int outputChannels=profiles.getFirst().get("output_channels").getAsInt();
        if(outputChannels!=1&&outputChannels!=2)throw new IllegalArgumentException("Unsupported MC audio output channels");
        Map<Integer,SoundDefinition> definitions=new HashMap<>();Map<Integer,String> prefixes=new HashMap<>();
        Map<String,Float> defaults=new HashMap<>();int workMedia=0,surfaceMedia=0;
        for(var profile:profiles){
            int count=includeWork6Profile(profile,outputChannels,definitions,prefixes,defaults);
            if(profile.has("not_a_Work6_definition")&&profile.get("not_a_Work6_definition").getAsBoolean()){
                surfaceMedia+=count;
            }else workMedia+=count;
        }
        return new PreparedSource(outputChannels,workMedia,surfaceMedia,definitions,prefixes,defaults,bindMedia(resources,profiles));
    }
    private static PreparedSource prepareSource(ResourceProvider resources){
        var base=readProfile(resources, PROFILE);
        var linked=readProfile(resources, MODEL_LINKED_PROFILE);
        int outputChannels=base.get("output_channels").getAsInt();
        if(outputChannels!=1&&outputChannels!=2)throw new IllegalArgumentException("Unsupported MC audio output channels");
        Map<Integer,SoundDefinition> definitions=new HashMap<>();Map<Integer,String> eventPrefixes=new HashMap<>();
        Map<String,Float> defaults=new HashMap<>();
        int work6MediaCount=includeWork6Profile(base,outputChannels,definitions,eventPrefixes,defaults)
            +includeWork6Profile(linked,outputChannels,definitions,eventPrefixes,defaults);
        var surface=readProfile(resources, SURFACE_PROFILE);
        var surfaceDefinition=surface.getAsJsonArray("sound_definitions").get(0).getAsJsonObject();
        int surfaceTag=hex(surfaceDefinition.get("sound").getAsString());
        definitions.put(surfaceTag,prepareSound(surfaceDefinition));
        eventPrefixes.put(surfaceTag,surface.get("sound_event_prefix").getAsString());
        includeDefaults(surface,defaults);
        var clips=bindMedia(resources,List.of(base,surface,linked));
        for(var clip:clips.values())clip.bind(com.atlanticpho.destiny2mod.ability.FistsRules.INVENTORY);
        try{SkillAudioMedia.prepareSelected(clips.values());}catch(IOException error){throw new CompletionException(error);}
        return new PreparedSource(outputChannels,work6MediaCount,surface.getAsJsonArray("media").size(),
            definitions,eventPrefixes,defaults,clips);
    }
    private static NativeAudioCurve numericCurve(JsonObject source){
        var numeric=new JsonObject();
        for(var property:source.entrySet())numeric.add(property.getKey(),property.getValue());
        numeric.addProperty("property",0);
        return new NativeAudioCurve(numeric);
    }
    private static SoundDefinition prepareSound(JsonObject data){
        var nodes=data.getAsJsonObject("nodes");
        var mixes=new LinkedHashMap<String,MixDefinition>();
        var initialDelays=new HashMap<String,List<NativeAudioCurve>>();
        for(var entry:nodes.entrySet()){
            var node=entry.getValue().getAsJsonObject();
            if(!node.has("other_source_properties"))continue;
            for(var raw:node.getAsJsonArray("other_source_properties")){
                var original=raw.getAsJsonObject();
                if(original.get("property").getAsInt()!=34)continue;
                initialDelays.computeIfAbsent(entry.getKey(),ignored->new ArrayList<>()).add(numericCurve(original));
            }
        }
        var folded=new ArrayList<Map<String,Object>>();
        for(var e:nodes.entrySet())if(e.getValue().getAsJsonObject().get("kind").getAsString().equals("CAkSound")) {
            var mix=new JsonObject();float volume=0,pitch=0;var curves=new JsonArray();var bus=new ArrayList<NativeAudioCurve>();Set<String> seen=new HashSet<>();
            var parents=new ArrayList<NodeProperty>();
            String current=e.getKey();
            while(nodes.has(current)&&seen.add(current)) {
                var n=nodes.getAsJsonObject(current);var properties=n.getAsJsonObject("properties");
                var parent=new NodeProperty(current,properties.has("0")?properties.get("0").getAsFloat():0,
                    properties.has("1")?properties.get("1").getAsFloat():0);
                parents.add(parent);volume+=parent.volume();pitch+=parent.pitch();
                for(var curveValue:n.getAsJsonArray("voice_curves")){var curve=curveValue.getAsJsonObject();if(curve.get("parameter").getAsString().equals("00885633")){
                    folded.add(Map.of("kind","constant_result_fold","parameter","00885633","original_node",current,"result",0,"parameter_not_read",true));
                }else curves.add(curve);}
                for(var raw:n.getAsJsonArray("other_source_properties")){
                    var original=raw.getAsJsonObject();
                    if(original.get("property").getAsInt()!=13)continue;
                    bus.add(numericCurve(original));
                }
                current=n.get("parent").getAsString();
            }
            mix.addProperty("volume_db",volume);mix.addProperty("pitch_cents",pitch);mix.add("rtpc_curves",curves);
            var leaf=e.getValue().getAsJsonObject();
            mixes.put(e.getKey(),new MixDefinition(NativeAudioRtpcMix.prepare(mix),List.copyOf(bus),List.copyOf(parents),
                leaf.has("media")?leaf.get("media").getAsString():null));
        }
        return new SoundDefinition(data.getAsJsonObject("binding"),nodes,mixes,initialDelays,folded);
    }
    private static JsonObject readProfile(ResourceProvider resources, ResourceLocation sourceProfile){
        try(var reader=resources.openAsReader(sourceProfile)){
            return JsonParser.parseReader(reader).getAsJsonObject();
        }catch(IOException error){
            throw new IllegalStateException("Missing original Fists audio profile: "+sourceProfile,error);
        }
    }
    private static int includeWork6Profile(JsonObject profile,int outputChannels,Map<Integer,SoundDefinition> definitions,
            Map<Integer,String> eventPrefixes,Map<String,Float> defaults){
        if(profile.get("output_channels").getAsInt()!=outputChannels)
            throw new IllegalArgumentException("Selected source profiles require different MC output layouts");
        String prefix=profile.get("sound_event_prefix").getAsString();
        for(var raw:profile.getAsJsonArray("sound_definitions")){
            var definition=raw.getAsJsonObject();int sound=hex(definition.get("sound").getAsString());
            if(definitions.containsKey(sound))continue;
            definitions.put(sound,prepareSound(definition));
            eventPrefixes.put(sound,prefix);
        }
        includeDefaults(profile,defaults);
        return profile.getAsJsonArray("media").size();
    }
    private static void includeDefaults(JsonObject profile,Map<String,Float> defaults){
        for(var row:profile.getAsJsonObject("original_parameter_defaults").entrySet()){
            float value=row.getValue().getAsJsonObject().get("value").getAsFloat();
            defaults.putIfAbsent(row.getKey(),value);
        }
    }
    private static Map<String,SkillAudioMedia> bindMedia(net.minecraft.server.packs.resources.ResourceProvider resources,List<JsonObject> profiles){
        var loaded=new HashMap<String,SkillAudioMedia>();
        for(var original:profiles){
            for(var e:original.getAsJsonArray("media")) {
                var m=e.getAsJsonObject();var resource=ResourceLocation.parse(m.get("resource").getAsString());
                String media=m.get("id").getAsString();
            if(loaded.containsKey(media))continue;
                try {
                    loaded.put(media,new SkillAudioMedia(resources,resource));
                } catch(IOException error) { throw new CompletionException(error); }
            }
        }
        for(var profile:profiles)SkillAudioMedia.index(profile,loaded);
        return loaded;
    }

    /** Explicit MC game-state overrides; otherwise retain the actual original init-bank value. */
    void storeMcParameter(int originalName,float value) {
        if(!Float.isFinite(value))throw new IllegalArgumentException("Nonfinite audio input");
        String key=key(originalName);if(!sharedInputs.containsKey(key))throw new IllegalArgumentException("Not a selected Fists voice input");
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
        var actual=new LinkedHashMap<String,Float>();for(int i=0;i<6;i++)if(parameters.originalName00(i)!=NativeSolarWork6.EMPTY_NAME)actual.put(key(parameters.originalName00(i)),parameters.originalValue18(i));return post(Source.work6(source),(NativeFistsWholeAudio.Placement)placement,actual,store);
    }
    void postSurfaceSound(NativeFistsWholeAudio.SurfaceSourceRequest request,NativeFistsWholeAudio.Placement placement){var actual=new LinkedHashMap<String,Float>();request.actualOriginalParameters().forEach((name,value)->actual.put(key(name),value));var source=new Source(request.sequence(),request.work(),request.sourceOffset(),request.soundTag(),hex(Objects.requireNonNull(definitions.get(request.soundTag()),"Unprepared selected surface sound").binding().get("entry_event").getAsString()),NativeSolarWork6.EMPTY_NAME,"original_Work30_873F_BC7B_sound9738");facts.add(Map.of("kind","actual_surface_sound_source","actual_event",request.actualEvent(),"branch",request.actualBranchOrdinal(),"root873F",key(request.root873F()),"list_head",request.listHead(),"actual_surface_row",request.actualSurfaceRow(),"BC7B_offset",request.originalBC7BOffset(),"actual_allocation",request.actualSourceOwner(),"paid",request.actualPaidCast(),"not_Work6",true));post(source,placement,actual,false);}
    private int post(Source source,NativeFistsWholeAudio.Placement placement,Map<String,Float> actualParameters,boolean store) {
        if(closed)throw new IllegalStateException("Fists playback owner retired");
        var p=(NativeFistsWholeAudio.Placement)Objects.requireNonNull(placement);
        // A source allocation always needs its actual placement. A separate
        // MC host intentionally supplies its real entity through the MC entry.
        if(p.audioOwner==null)throw new IllegalArgumentException("Actual source audio owner required");
        if(!p.initiallyPresent()){facts.add(Map.of("kind","failed_original_placement","sequence",key(source.sequence()),"work",source.workIndex(),"actual_allocation",p.actualAllocation(),"paid",p.unit.host.actualPaidCast(),"route",p.kind));return -1;}
        var definition=Objects.requireNonNull(definitions.get(source.soundTag()),"Sound is outside the admitted original Fists sources");
        var binding=definition.binding();
        if(hex(binding.get("entry_event").getAsString())!=source.entryEvent())throw new IllegalArgumentException("Source audio event differs");
        if(source.companionEvent()!=NativeSolarWork6.EMPTY_NAME
                &&hex(binding.get("companion_event").getAsString())!=source.companionEvent())
            throw new IllegalArgumentException("Source companion audio event differs");
        var session=new Session(source,definition,p,actualParameters);sessions.add(session);
        int handle=store?nextHandle++:-1;if(store)controlled.put(handle,session);
        event(session,key(source.entryEvent()));return handle;
    }
    boolean idle(){return sessions.isEmpty()&&pending.isEmpty()&&triggers.isEmpty()&&delayedNodes.isEmpty();}
    boolean idleFor(NativeFistsWholeAudio.Unit unit){return sessions.stream().noneMatch(s->s.placement.unit==unit)&&pending.stream().noneMatch(p->p.session.placement.unit==unit)&&triggers.stream().noneMatch(t->t.session.placement.unit==unit)&&delayedNodes.stream().noneMatch(t->t.session.placement.unit==unit);}
    void closeFor(NativeFistsWholeAudio.Unit unit){pending.removeIf(p->p.session.placement.unit==unit);triggers.removeIf(p->p.session.placement.unit==unit);delayedNodes.removeIf(p->p.session.placement.unit==unit);for(var s:List.copyOf(sessions))if(s.placement.unit==unit){controlled.values().remove(s);for(var v:s.voices)v.stopMc();sessions.remove(s);}}
    private Map<String,Object> sessionSnapshot(Session s){var r=new LinkedHashMap<String,Object>();r.put("sequence",key(s.source.sequence()));r.put("work",s.source.workIndex());r.put("source_offset",s.source.sourceOffset());r.put("source_origin",s.source.origin());r.put("sound",key(s.source.soundTag()));r.put("event",key(s.source.entryEvent()));r.put("actual_allocation",s.placement.actualAllocation());r.put("route",s.placement.kind);r.put("stopped",s.stopped);r.put("voices",s.voices.size());r.put("actual_position",List.of(s.position.x,s.position.y,s.position.z));r.put("pcm_frames",s.pcm.sum());r.put("nonzero_pcm_frames",s.nonzero.sum());r.put("decode_ready",true);return r;}
    Map<String,Object> snapshotFor(NativeFistsWholeAudio.Unit unit){
        var out=new LinkedHashMap<String,Object>();
        out.put("actual_sessions",sessions.stream().filter(s->s.placement.unit==unit).map(this::sessionSnapshot).toList());

        out.put("pending_original_node_delays",delayedNodes.stream().filter(p->p.session.placement.unit==unit)
            .map(p->Map.of("node",p.node,"due_actual_audio_seconds",p.at,"source_origin",p.session.source.origin())).toList());
        out.put("shared_paid_source_facts",List.copyOf(facts));
        out.put("shared_paid_pcm_frames",pcmFrames.sum());
        out.put("shared_paid_nonzero_pcm_frames",nonzeroPcmFrames.sum());
        out.put("original_Work6_definition_count",NativeFistsWork6Sources.WORK_COUNT);
        out.put("original_Work6_media_count",work6MediaCount);
        out.put("original_surface9738_media_count",surfaceMediaCount);
        out.put("original_media_count",work6MediaCount+surfaceMediaCount);
        out.put("source_availability_is_not_Work_activation",true);
        out.put("native_bus_filter_DSP_complete",false);
        out.put("native_property_setter_priority_identity",false);
        return out;
    }
    @Override public void parameter(int handle,int name,float value) {
        var session=controlled.get(handle);if(session!=null)session.inputs.put(key(name),value);
    }
    @Override public void stop(int handle,float fade,int mode) {
        if(fade!=-1||mode!=4)throw new IllegalArgumentException("Not an owned Work6 stop request");
        var session=controlled.remove(handle);if(session==null)return;
        session.stopped=true;event(session,key(session.source.companionEvent()));
    }

    private void event(Session session,String event) {
        for(var a:session.nodes.getAsJsonObject(event).getAsJsonArray("actions")) {
            var action=session.nodes.getAsJsonObject(a.getAsString());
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
            case "CAkActionPlay" -> playNode(session,target,time.fadeSeconds(),action.get("fade_curve").getAsInt());
            case "CAkActionStop","CAkActionBreak" -> {
                // The explicit MC entity host owns one source sound object
                // across its repeated shot events. Source Stop trims the prior
                // shot of that same object before starting the next grain.
                var targets=sessions.stream().filter(s->Objects.equals(s.placement.audioOwner,session.placement.audioOwner)).toList();
                triggers.removeIf(t->targets.contains(t.session)&&t.target.equals(target));
                delayedNodes.removeIf(t->targets.contains(t.session)&&nodeIncludes(t.session,t.node,target));
                pending.removeIf(p->targets.contains(p.session)&&p.action.get("target").getAsString().equals(target));
                for(var selected:targets)for(var voice:selected.voices)if(voice.includes(target))voice.fadeOut(time.fadeSeconds(),action.get("fade_curve").getAsInt());
            }
            case "CAkActionSeek" -> {
                if(!action.get("seek_relative").getAsBoolean()||action.get("snap").getAsInt()!=0)
                    throw new IllegalArgumentException("Non-owned seek mode");
                float fraction=action.get("seek").getAsFloat()+action.get("seek_min").getAsFloat()
                        +(action.get("seek_max").getAsFloat()-action.get("seek_min").getAsFloat())*random.nextFloat();
                for(var voice:session.voices)if(voice.includes(target))voice.seek(fraction);
            }
            case "CAkActionSetAkProp" -> propertyAction(session,action,time);
            default -> throw new IllegalStateException("Non-owned Fists audio action");
        }
    }
    private void playNode(Session session,String id,float fade,int fadeCurve) {
        var node=session.nodes.getAsJsonObject(id);float delay=node.getAsJsonObject("properties").has("34")?node.getAsJsonObject("properties").get("34").getAsFloat():0;
        for(var curve:session.initialDelays.getOrDefault(id,List.of())){float actualInput=session.actualParameter(curve.parameter,session.actualBlocked);float sampled=curve.sample(actualInput);delay+=sampled;facts.add(Map.of("kind","source_node_initial_delay_curve","node",id,"parameter",curve.parameter,"actual_input",actualInput,"actual_request_override",session.inputs.containsKey(curve.parameter),"sampled_seconds",sampled,"source_origin",session.source.origin(),"native_parameter_publisher_restored",false));}
        if(!Float.isFinite(delay)||delay<0)throw new IllegalStateException("Invalid original node initial delay");if(delay>0){delayedNodes.add(new DelayedNode(now+delay,session,id,fade,fadeCurve));facts.add(Map.of("kind","source_node_initial_delay","sequence",key(session.source.sequence()),"work",session.source.workIndex(),"actual_allocation",session.placement.actualAllocation(),"node",id,"seconds",delay,"at_actual_audio_seconds",now));return;}playNodeImmediate(session,id,fade,fadeCurve);
    }
    private boolean nodeIncludes(Session session,String id,String selected){var seen=new HashSet<String>();while(session.nodes.has(id)&&seen.add(id)){if(id.equals(selected))return true;id=session.nodes.getAsJsonObject(id).get("parent").getAsString();}return false;}
    private void playNodeImmediate(Session session,String id,float fade,int fadeCurve) {
        var n=session.nodes.getAsJsonObject(id);String kind=n.get("kind").getAsString();
        if(kind.equals("CAkLayerCntr")||kind.equals("CAkActorMixer")) {
            for(var child:n.getAsJsonArray("children"))playNode(session,child.getAsString(),fade,fadeCurve);
        } else if(kind.equals("CAkSwitchCntr")) {
            var choices=selectedSwitch(session,n);
            for(var child:choices)playNode(session,child.getAsString(),fade,fadeCurve);
        } else {
            if(kind.equals("CAkRanSeqCntr")&&n.get("continuous").getAsBoolean()&&n.get("transition_mode").getAsInt()==5){var t=new Trigger(session,id,fade,fadeCurve);triggers.add(t);t.emit();return;}
            var cursor=new Cursor(session,id);String first=cursor.next();if(first==null)return;
            var voice=new Voice(session,id,cursor,first,fade,fadeCurve);session.voices.add(voice);
            Minecraft.getInstance().getSoundManager().play(voice);
        }
    }
    private JsonArray selectedSwitch(Session session,JsonObject node){String group=node.get("group").getAsString();String selected=switches.getOrDefault(group,node.get("default").getAsString());boolean actualMcListener=false;
        // Same explicit attached/detached MC listener-owner bridge as the
        // existing source weapon adapter; original native switch writer is
        // separately unrecovered. Other groups retain authored defaults.
        if(group.equals("C290B13C")){selected=key(session.placement.unit.host.actualControlledSourceActor()==Minecraft.getInstance().player?4242892217L:2369155019L);actualMcListener=true;}
        var choices=node.getAsJsonObject("switches").getAsJsonArray(selected);if(choices==null){selected=node.get("default").getAsString();choices=node.getAsJsonObject("switches").getAsJsonArray(selected);}
        facts.add(Map.of("kind","actual_switch_selection","sequence",key(session.source.sequence()),"work",session.source.workIndex(),"actual_allocation",session.placement.actualAllocation(),"group",group,"selected",selected,"MC_listener_owner_adapter",actualMcListener,"native_global_switch_writer_restored",false));return Objects.requireNonNull(choices,"Original switch default absent");}

    /** Called by the whole-grenade owner; no separate event subscriber or timer. */
    void frame(float deltaSeconds) {
        if(closed)return;if(!Float.isFinite(deltaSeconds)||deltaSeconds<0)throw new IllegalArgumentException("Invalid audio frame time");
        now+=deltaSeconds;
        var due=pending.stream().filter(p->p.at<=now).toList();pending.removeAll(due);
        for(var p:due)action(p.session,p.action,p.time);
        var dueNodes=delayedNodes.stream().filter(p->p.at<=now).toList();delayedNodes.removeAll(dueNodes);for(var p:dueNodes)playNodeImmediate(p.session,p.node,p.fade,p.curve);
        for(var t:List.copyOf(triggers))while(t.next<=now&&!t.done)t.emit();triggers.removeIf(t->t.done);
        for(var session:sessions) {
            session.sampleInputs();
            for(var voice:session.voices)voice.frame();
            session.voices.removeIf(Voice::isStopped);
        }
        var finished=sessions.stream().filter(s->s.voices.isEmpty()&&!controlled.containsValue(s)&&pending.stream().noneMatch(p->p.session==s)&&triggers.stream().noneMatch(t->t.session==s)&&delayedNodes.stream().noneMatch(t->t.session==s)).toList();sessions.removeAll(finished);
    }
    @Override public void close() {
        if(closed)return;closed=true;pending.clear();controlled.clear();triggers.clear();delayedNodes.clear();
        for(var s:sessions)for(var voice:s.voices)voice.stopMc();sessions.clear();objectProperties.clear();
    }

    private final class Session {
        final Source source;
        final NativeFistsWholeAudio.Placement placement;
        final Map<String,Map<Integer,Ramp>> properties;
        final JsonObject nodes;
        final Map<String,List<NativeAudioCurve>> initialDelays;
        final Map<String,Float> inputs=new HashMap<>();
        final Map<String,Mix> mixes=new HashMap<>();
        final List<Voice> voices=new ArrayList<>();
        boolean stopped;final java.util.concurrent.atomic.LongAdder pcm=new java.util.concurrent.atomic.LongAdder(),nonzero=new java.util.concurrent.atomic.LongAdder();
        Vec3 position;float actualBlocked;
        float propertyGain(String leaf){return(float)Math.pow(10,propertyDelta(leaf,0)/20.);}
        float propertyPitch(String leaf){return(float)Math.pow(2,propertyDelta(leaf,1)/1200.);}
        float actualParameter(String hash,float actualBlocked){Float bound=inputs.get(hash);if(bound!=null)return bound;if(hash.equals("39FD3B24"))return placement.unit.host.actualControlledSourceActor()==Minecraft.getInstance().player?1:0;if(hash.equals("462B3CA3")||hash.equals("2DC034AA"))return actualBlocked;return Objects.requireNonNull(sharedInputs.get(hash),"Unbound original audio parameter");}
        float propertyDelta(String leaf,int property){
            if(properties.isEmpty())return 0;
            float value=0;
            for(var parent:mixes.get(leaf).definition.parents()){
                var row=properties.get(parent.node());var ramp=row==null?null:row.get(property);
                if(ramp!=null)value+=ramp.value(now)-(property==0?parent.volume():parent.pitch());
            }
            return value;
        }

        Session(Source source,SoundDefinition definition,NativeFistsWholeAudio.Placement placement,Map<String,Float> actualParameters) {
            this.source=source;this.placement=placement;nodes=definition.nodes();initialDelays=definition.initialDelays();properties=objectProperties.computeIfAbsent(placement.audioOwner,k->new LinkedHashMap<>());
            facts.add(Map.of("kind","source_event_start","sequence",key(source.sequence()),"work",source.workIndex(),"sound",key(source.soundTag()),"actual_allocation",placement.actualAllocation(),"paid",placement.unit.host.actualPaidCast(),"route",placement.kind,"at_actual_audio_seconds",now));
            inputs.putAll(actualParameters);
            definition.mixes().forEach((id,plan)->mixes.put(id,new Mix(plan)));
            facts.addAll(definition.folded());
            sampleInputs();
        }
        void sampleInputs() {
            Vec3 actual=placement.position();
            // Retain only this already-born voice's final actual point during
            // a temporary missing socket or retired child; never create a new
            // voice there or bind an unrelated replacement allocation.
            if(actual!=null)position=actual;else Objects.requireNonNull(position,"Audio placement disappeared before actual birth");
            var listener=Minecraft.getInstance().player;float occlusion=0;
            if(listener!=null&&listener.level().clip(new ClipContext(listener.getEyePosition(),position,
                    ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,listener)).getType()!=HitResult.Type.MISS)occlusion=100;
            final float blocked=occlusion;
            actualBlocked=blocked;
            NativeAudioRtpcMix.Inputs values=hash->actualParameter(hash,blocked);
            for(var entry:mixes.entrySet()) {var mix=entry.getValue();
                mix.source.update(values);
                mix.gain=mix.source.gain();mix.pitch=mix.source.pitch();mix.positioning=mix.source.positioningBlend();mix.propertyGain=propertyGain(entry.getKey());mix.propertyPitch=propertyPitch(entry.getKey());float output=0;for(var curve:mix.definition.bus())output+=curve.sample(actualParameter(curve.parameter,blocked));mix.outputBusGain=(float)Math.pow(10,output/20.);
            }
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
            if(node.get("kind").getAsString().equals("CAkSwitchCntr")){
                if(child==null){if(emitted)return null;emitted=true;var selected=selectedSwitch(session,node);if(selected.isEmpty())return null;if(selected.size()!=1)throw new IllegalArgumentException("Unconverted layered switch inside original playlist");child=new Cursor(session,selected.get(0).getAsString(),rng.nextLong());}return child.next();}
            if(!node.get("kind").getAsString().equals("CAkRanSeqCntr"))throw new IllegalArgumentException("Nested non-playlist Fists node");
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
                    boolean avoidRecent=false;
                    for(int i=0;i<count;i++)if((!shuffle||!bag.contains(i))&&!recent.contains(i)){avoidRecent=true;break;}
                    double total=0;
                    selected=-1;
                    for(int i=0;i<count;i++)if((!shuffle||!bag.contains(i))&&(!avoidRecent||!recent.contains(i))){
                        total+=choices.get(i).getAsJsonObject().get("weight").getAsDouble();
                        selected=i;
                    }
                    double draw=rng.nextDouble()*total;
                    for(int i=0;i<count;i++)if((!shuffle||!bag.contains(i))&&(!avoidRecent||!recent.contains(i))){
                        draw-=choices.get(i).getAsJsonObject().get("weight").getAsDouble();
                        if(draw<0){selected=i;break;}
                    }
                    bag.add(selected);recent.addLast(selected);int avoid=Math.min(node.get("avoid").getAsInt(),count-1);
                    while(recent.size()>avoid)recent.removeFirst();round++;
                }
                emitted=true;child=new Cursor(session,choices.get(selected).getAsJsonObject().get("node").getAsString(),rng.nextLong());
            }
            throw new IllegalStateException("Selected Fists playlist contains no audible leaf");
        }
    }

    private final class Voice extends AbstractTickableSoundInstance implements NativePcmEffectSound {
        final Session session;final String target;final Cursor cursor;
        final CompletableFuture<Pcm> pendingStream;

        volatile String currentLeaf;
        volatile boolean ended,staticPool;
        boolean wasActive;
        float inactiveSince=Float.NaN;
        float fadeStart,fadeDuration,fadeFrom=1,fadeTo=1,fadeValue=1;
        NativeAudioCurve fadeCurve;
        Voice(Session session,String target,Cursor cursor,String first,float fade,int curve) {
            super(SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("destiny2mod",
                    originalEventPrefixes.get(session.source.soundTag())+session.nodes.getAsJsonObject(first).get("media").getAsString().toLowerCase())),
                    SoundSource.PLAYERS,RandomSource.create(NativeFistsMcAudioPlayback.this.random.nextLong()));
            this.session=session;this.target=target;this.cursor=cursor;currentLeaf=first;attenuation=Attenuation.NONE;volume=1;pitch=1;
            if(fade>0){fadeValue=0;fadeTo(1,fade,curve);}frame();
            pendingStream=SkillAudioMedia.acquire(clips,session.nodes,cursor.mediaRoot()).thenApply(samples->new Pcm(this,samples,first));
            pendingStream.exceptionally(error->{ended=true;return null;});
        }
        int outputChannels(){return NativeFistsMcAudioPlayback.this.outputChannels;}
        boolean includes(String selected) {
            String current=target;Set<String> seen=new HashSet<>();
            while(session.nodes.has(current)&&seen.add(current)) {
                if(current.equals(selected))return true;current=session.nodes.getAsJsonObject(current).get("parent").getAsString();
            }
            return false;
        }
        void seek(float fraction) { pendingStream.thenAccept(p->p.seek=Math.max(0,Math.min(fraction,.99999994f))); }
        void fadeOut(float duration,int curve) { if(duration==0)stopMc();else fadeTo(0,duration,curve); }
        void fadeTo(float target,float duration,int curve) {
            fadeStart=now;fadeDuration=duration;fadeFrom=fadeValue;fadeTo=target;
            fadeCurve=new NativeAudioCurve(fadeFrom,fadeTo,curve);
        }
        void frame() {
            if(ended){stopMc();return;}
            var manager=Minecraft.getInstance().getSoundManager();
            if(manager.isActive(this)){wasActive=true;inactiveSince=Float.NaN;}
            else if(wasActive){stopMc();return;}
            else {
                if(Float.isNaN(inactiveSince))inactiveSince=now;
                // A muted/rejected MC channel is not an immortal original handle.
                else if(now-inactiveSince>1){stopMc();return;}
            }
            if(fadeCurve!=null) {
                float t=Math.min(1,(now-fadeStart)/fadeDuration);fadeValue=fadeCurve.sample(t);
                if(t>=1){fadeCurve=null;if(fadeTo==0){stopMc();return;}}
            }
            var p=session.position;x=p.x;y=p.y;z=p.z;
            float positioning=session.mixes.get(currentLeaf).positioning;
            relative=!Float.isNaN(positioning)&&positioning==0;
            var listener=Minecraft.getInstance().player;
            // MC distance adapter matches the existing host weapon sound falloff; source DSP/buses stay outside this class.
            float distance=relative||listener==null?1:Math.max(0,1-(float)listener.position().distanceTo(p)/96f);
            volume=distance*distance*fadeValue;
            var engine=((SoundManagerAccessor)Minecraft.getInstance().getSoundManager()).destiny2mod$soundEngine();
            ((NativeSoundChannelParameters)engine).destiny2mod$updateParameters(this);
        }
        void stopMc(){stop();pendingStream.thenAccept(Pcm::close);}
        @Override public void tick(){if(ended)stopMc();}
        @Override public double getX(){return relative?0:super.getX();}
        @Override public double getY(){return relative?0:super.getY();}
        @Override public double getZ(){return relative?0:super.getZ();}
        @Override public void staticPoolSelected(){
            staticPool=true;
            facts.add(Map.of("kind","MC_PCM_effect_pool_selected","sequence",key(session.source.sequence()),
                "work",session.source.workIndex(),"sound",key(session.source.soundTag()),
                "actual_allocation",session.placement.actualAllocation(),"paid",session.placement.unit.host.actualPaidCast(),
                "actual_voice",System.identityHashCode(this),"pool","STATIC","at_actual_audio_seconds",now));
        }
        @Override public boolean staticPool(){return staticPool;}
        @Override public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers,Sound sound,boolean loop) {
            return pendingStream.thenApply(p->p);
        }
    }
    /** MC mono PCM queue: sample-accurate mode4 concatenation, with the selected source
     * per-leaf volume/pitch applied by the host. No source bus/filter/DSP is emulated. */
    private static final class Pcm implements AudioStream {
        final int channels;
        final AudioFormat format;
        final Voice voice;final Map<String,PreparedAudioClip> clips;
        private final PreparedAudioClip.Reader reader=new PreparedAudioClip.Reader();
        PreparedAudioClip clip;Mix mix;String leaf;double offset;volatile float seek=Float.NaN;volatile boolean closed;
        Pcm(Voice voice,Map<String,PreparedAudioClip> clips,String first){this.voice=voice;this.clips=clips;select(first);channels=voice.outputChannels();format=new AudioFormat(48000,16,channels,true,false);}
        private void select(String id){
            leaf=id;mix=Objects.requireNonNull(voice.session.mixes.get(id));
            clip=Objects.requireNonNull(clips.get(mix.definition.media()));
        }
        @Override public AudioFormat getFormat(){return format;}
        @Override public synchronized ByteBuffer read(int size) {
            if(closed)return null;var result=ByteBuffer.allocateDirect(size).order(ByteOrder.LITTLE_ENDIAN);
            int audibleFrames=0;
            while(result.remaining()>=2*channels) {
                int frames=clip.frames();
                if(!Float.isNaN(seek)){offset=seek*frames;seek=Float.NaN;}
                if(offset>=frames) {
                    leaf=voice.cursor.next();offset=0;
                    if(leaf==null){closed=true;break;}select(leaf);voice.currentLeaf=leaf;continue;
                }
                int i=(int)offset;float blend=(float)(offset-i);
                boolean nonzero=false;for(int channel=0;channel<channels;channel++){
                    float value=reader.interpolate(clip,i,blend,channels,channel)*mix.gain*mix.propertyGain*mix.outputBusGain;int sample=Math.round(value);if(sample!=0)nonzero=true;result.putShort((short)Math.max(Short.MIN_VALUE,Math.min(Short.MAX_VALUE,sample)));
                }
                if(nonzero)audibleFrames++;
                offset+=mix.pitch*mix.propertyPitch;
            }
            // Let OpenAL drain the final buffer; do not stop at decoder lookahead EOF.
            voice.session.nonzero.add(audibleFrames);voice.session.placement.unit.shared.player.nonzeroPcmFrames.add(audibleFrames);
            int count=result.position()/(2*channels);voice.session.pcm.add(count);voice.session.placement.unit.shared.player.pcmFrames.add(count);return result.position()==0?null:result.flip();
        }
        @Override public synchronized void close(){closed=true;}
    }

    private record PropertyAction(int type,float value,int meaning){}
    private record Ramp(float start,float duration,float from,float to,NativeAudioCurve curve){float value(float now){if(duration==0)return to;return curve.sample(Math.max(0,Math.min(1,(now-start)/duration)));}}
    private void propertyAction(Session session,JsonObject action,ActionTime time){String id=key(session.source.soundTag())+":"+action.get("id").getAsString();PropertyAction source=switch(id){
            case "80D48597:1BE830EB" -> new PropertyAction(2819,0.0f,1);
            case "80D48597:2EBDC0A2" -> new PropertyAction(3843,0.0f,1);
            case "80D4B56D:1EA816CC" -> new PropertyAction(2819,0.0f,1);
            case "80D4B56D:0B4C1924" -> new PropertyAction(2307,0.0f,1);
            case "80D4B56D:11D9C845" -> new PropertyAction(2563,-6.0f,1);
            case "80D4B56D:0D2134F9" -> new PropertyAction(2051,1000.0f,1);
            case "80D4B56D:04118109" -> new PropertyAction(3587,60.0f,1);
            case "80D4B56D:2332565B" -> new PropertyAction(2051,-50.0f,1);
            case "80D4B56D:1F0F8428" -> new PropertyAction(3843,0.0f,1);
            default->throw new IllegalArgumentException("Unconverted original Fists property action "+id);};
        int family=source.type()>>>8;int property=switch(family){case 8,9->1;case 10,11->0;case 14,15->2;default->throw new IllegalArgumentException("Unknown original property action family");};boolean reset=(family&1)!=0;
        String target=action.get("target").getAsString();facts.add(Map.of("kind","original_property_action","sound",key(session.source.soundTag()),"action",action.get("id").getAsString(),"type",source.type(),"target",target,"original_value",source.value(),"fade_seconds",time.fadeSeconds(),"at_actual_audio_seconds",now,"filter_backend_applied",false));
        if(property==2)return; // Original LPF request retained; no fabricated Wwise coefficient table.
        for(var selected:sessions)if(Objects.equals(selected.placement.audioOwner,session.placement.audioOwner)&&selected.nodes.has(target)){
            var node=selected.nodes.getAsJsonObject(target);var original=node.getAsJsonObject("properties");float authored=original.has(Integer.toString(property))?original.get(Integer.toString(property)).getAsFloat():0;
            var table=selected.properties.computeIfAbsent(target,k->new LinkedHashMap<>());float from=table.containsKey(property)?table.get(property).value(now):authored;float to=reset?authored:source.value();
            table.put(property,new Ramp(now,time.fadeSeconds(),from,to,new NativeAudioCurve(from,to,action.get("fade_curve").getAsInt())));
            selected.sampleInputs();
        }
    }
    private final class Trigger {final Session session;final String target;final Cursor cursor;final float interval,fade;final int curve;float next;boolean done;
        Trigger(Session session,String target,float fade,int curve){this.session=session;this.target=target;this.fade=fade;this.curve=curve;cursor=new Cursor(session,target);interval=session.nodes.getAsJsonObject(target).get("transition_ms").getAsFloat()*.001f;if(!(interval>0))throw new IllegalArgumentException("Original trigger interval required");next=now;}
        void emit(){String leaf=cursor.next();if(leaf==null){done=true;return;}var voice=new Voice(session,target,new Cursor(session,leaf),leaf,fade,curve);voice.cursor.emitted=true;session.voices.add(voice);Minecraft.getInstance().getSoundManager().play(voice);facts.add(Map.of("kind","original_trigger_grain","target",target,"leaf",leaf,"source_interval_seconds",interval,"due",next,"actual",now));next+=interval;}
    }

    private static int hex(String value){return (int)Long.parseUnsignedLong(value,16);}
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    private static String key(long value){return HEX.toHexDigits((int)value);}
}
