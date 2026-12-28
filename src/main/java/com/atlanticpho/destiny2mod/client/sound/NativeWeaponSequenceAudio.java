package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.render.NativeMaterialFiringInput;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponInstance;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.client.render.NativeSpinUpInput;
import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Conditional source-owned voices beyond the primary firing container.
 * Clips, source expressions and range tests are decoded data. Native producer
 * BF74's native clock and bound voice gain/pitch curves are recovered. Other
 * host getters and buses/DSP remain explicit adapters. Source mode 4 with
 * identical voice mixes uses continuous host PCM, not a timed crossfade. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeWeaponSequenceAudio {
    private static final Map<LivingEntity,Session> ACTIVE=new WeakHashMap<>();
    private static long serial,starts,shots,entries,exits,loopsStarted,loopsStopped,playlistGrains;
    private static Object resources,world;
    private record VoiceDefinition(JsonObject source,NativeSoundGrainSelector.Definition selector,
            NativeSampleAccurateStream.Playlist media,Map<String,NativeAudioRtpcMix.Definition> mixes,NativeAudioRtpcMix.Definition mix) {}
    static final class Definition {
        final JsonObject source;final NativeSequenceAudioState.Definition state;
        final Map<JsonObject,VoiceDefinition> voices;
        Definition(JsonObject source,NativeSequenceAudioState.Definition state,Map<JsonObject,VoiceDefinition> voices){
            this.source=source;this.state=state;this.voices=Collections.unmodifiableMap(voices);
        }
        void countPcm(long[] totals){
            for(var voice:voices.values())if(voice.media()!=null)voice.media().count(totals);
        }
    }
    static Definition prepare(JsonObject profile,net.minecraft.server.packs.resources.ResourceProvider resources,com.google.gson.Gson gson){
        var voices=new IdentityHashMap<JsonObject,VoiceDefinition>();
        for(var element:profile.getAsJsonArray("voices"))for(var view:element.getAsJsonObject().getAsJsonObject("views").entrySet())
            for(String phase:List.of("entry","exit"))for(var raw:view.getValue().getAsJsonObject().getAsJsonArray(phase)){
                var source=raw.getAsJsonObject();
                if(!"playlist".equals(source.get("kind").getAsString())){
                    voices.put(source,new VoiceDefinition(source,null,null,Map.of(),NativeAudioRtpcMix.prepare(source.getAsJsonObject("mix"))));
                    continue;
                }
                var mixes=new HashMap<String,NativeAudioRtpcMix.Definition>();
                boolean continuous=source.has("sample_accurate")&&source.get("sample_accurate").getAsBoolean();
                var media=continuous?new HashMap<String,NativeSampleAccurateStream.Clip>():null;
                for(var choice:source.getAsJsonArray("choices")){
                    var row=choice.getAsJsonObject();var name=row.get("sound").getAsString();
                    mixes.put(name,NativeAudioRtpcMix.prepare(row.getAsJsonObject("mix")));
                    if(continuous&&row.has("resource")){
                        var clip=NativeSampleAccurateAudio.decode(resources,ResourceLocation.parse(row.get("resource").getAsString()));
                        if(clip!=null)media.put(name,clip);
                    }
                }
                voices.put(source,new VoiceDefinition(source,NativeSoundGrainSelector.prepare(source),
                        continuous?new NativeSampleAccurateStream.Playlist(media):null,Map.copyOf(mixes),null));
            }
        return new Definition(profile,NativeSequenceAudioState.prepare(profile,gson),voices);
    }
    public record Snapshot(long serial,long updates,long shots,float firing,float spinFraction,
                           Map<String,Float> channels,List<Boolean> activeGates,int activeLoops,
                           long entries,long exits,long playlistGrains) {}
    public record VoiceSnapshot(String event,boolean looping,boolean originalPlaylist,boolean soundManagerActive,
                                int boundRtpcCurves,float sourceGain,float sourcePitch,long channelParameterUpdates,
                                float appliedChannelPitch,float appliedChannelVolume,boolean sampleAccurate,boolean staticPool,
                                long queuedGrains,long completedGrains,long processedFrames,long playingChecks,long underruns,
                                float sourcePositioningBlend,float appliedChannelPositioningBlend,boolean relative) {}
    private static final class Voice {
        final JsonObject source;final NativeSoundGrainSelector selector;GunSoundInstance sound;boolean observedActive;long countedGrains=1;
        final NativeSampleAccurateStream.Playlist media;
        long mixedStep;
        final Map<String,NativeAudioRtpcMix> mixes;NativeAudioRtpcMix mix;
        Voice(VoiceDefinition definition){
            this.media=definition.media();
            this.source=definition.source();selector=definition.selector()==null?null:new NativeSoundGrainSelector(definition.selector());
            if(selector!=null){
                mixes=new HashMap<>();
                for(var entry:definition.mixes().entrySet())mixes.put(entry.getKey(),new NativeAudioRtpcMix(entry.getValue()));
            }else{mixes=Map.of();mix=new NativeAudioRtpcMix(definition.mix());}
        }
    }
    private static final class Session implements java.util.function.DoubleSupplier {
        @Override public double getAsDouble(){return owner.getRandom().nextDouble();}
        final LivingEntity owner;ItemStack stack;final Object level;final int slot;final long serial;
        final JsonObject profile;final NativeSequenceAudioState state;final List<List<Voice>> active=new ArrayList<>();
        final Definition definition;
        final List<Voice> oneShots=new ArrayList<>();
        double updated,lastShot=Double.NEGATIVE_INFINITY,interval;float firing,spinFraction;
        long updates,shots,entries,exits,playlistGrains;
        Session(LivingEntity owner,ItemStack stack,Definition definition){
            this.owner=owner;this.stack=stack;this.definition=definition;this.profile=definition.source;state=new NativeSequenceAudioState(definition.state);
            level=owner.level();slot=NativeWeaponInstance.slot(owner);serial=++NativeWeaponSequenceAudio.serial;
            updated=NativeWeaponEffects.effectTimeSeconds();
            for(var ignored:profile.getAsJsonArray("voices"))active.add(new ArrayList<>());
        }
        boolean held(){return NativeWeaponInstance.same(stack,owner.getMainHandItem())&&slot==NativeWeaponInstance.slot(owner);}
        void shot(){
            double now=NativeWeaponEffects.effectTimeSeconds();var data=GunDataAccess.gunData(stack).orElseThrow();
            long authoritative=NativeMaterialFiringInput.acceptedInterval(owner,stack);
            var gun=IGun.getIGunOrNull(stack);long actual=authoritative>0?authoritative:data.getShootInterval(owner,gun.getFireMode(stack));
            interval=Math.max(.05,actual/1000.)+.05;
            lastShot=now;shots++;NativeWeaponSequenceAudio.shots++;
            advance(now);
        }
        void advance(double now){
            float dt=(float)elapsed(now,updated);if(dt<0||dt>10)dt=0;updated=now;
            var mc=Minecraft.getInstance();
            if(owner==mc.player&&held())stack=owner.getMainHandItem();
            boolean firing=Double.isFinite(lastShot)&&elapsed(now,lastShot)<=interval&&owner.isAlive();
            if(owner instanceof IGunOperator operator)firing&=!operator.getSynReloadState().getStateType().isReloading();
            if(owner==mc.player)firing&=mc.screen==null&&mc.options.keyAttack.isDown()
                &&!IClientPlayerGunOperator.fromLocalPlayer(mc.player).getDataHolder().clientReloading;
            spinFraction=NativeSpinUpInput.sample(stack,owner);
            float aim=owner instanceof IGunOperator operator?operator.getSynAimingProgress():0;
            float sourceFiring=NativeMaterialFiringInput.sample(stack,owner,now,aim);
            this.firing=Float.isFinite(sourceFiring)?sourceFiring:firing?1:0;
            var item=IGun.getIGunOrNull(stack);
            var listener=NativeAudioListenerInputs.sample(owner,mc.player);
            var inputs=Map.of("32CC5402",(float)Math.max(0,item.getCurrentAmmoCount(stack)),
                "59E4FF8D",this.firing,"6A1C27EE",held()?1f:0f,
                "9F7F13A9",(float)Math.max(1,GunDataAccess.magazineSize(stack)),"BF74EA1A",spinFraction,"79FD498A",aim,
                "39FD3B24",listener.listenerOwner(),"D6FA8024",listener.relation());
            if(dt==0)consume(state.step(0,inputs));
            else while(dt>0){float step=Math.min(dt,1f/60f);consume(state.step(step,inputs));dt-=step;}
            for(var list:active)for(var voice:list){
                parameters(voice);
                if(voice.sound instanceof NativeSampleAccurateSound continuous){
                    var stream=continuous.stream();
                    if(stream!=null){long count=stream.queuedGrains(),delta=count-voice.countedGrains;
                        playlistGrains+=delta;NativeWeaponSequenceAudio.playlistGrains+=delta;voice.countedGrains=count;}
                }else if(voice.selector!=null&&voice.sound!=null){
                    boolean audible=mc.getSoundManager().isActive(voice.sound);
                    if(audible)voice.observedActive=true;
                    else if(voice.observedActive)play(voice,false);
                }
            }
            for(int i=0;i<oneShots.size();){
                var voice=oneShots.get(i);
                if(voice.sound.isStopped()||!mc.getSoundManager().isActive(voice.sound))oneShots.remove(i);
                else{parameters(voice);i++;}
            }
            updates++;
        }
        long stepId;
        void consume(List<NativeSequenceAudioState.Transition> transitions){
            stepId++;
            for(var transition:transitions){
                int index=transition.index();var row=profile.getAsJsonArray("voices").get(index).getAsJsonObject()
                    .getAsJsonObject("views").getAsJsonObject(owner==Minecraft.getInstance().player?"local":"remote");
                if(transition.entered()){
                    entries++;NativeWeaponSequenceAudio.entries++;
                    for(var element:row.getAsJsonArray("entry")){
                        var voice=new Voice(definition.voices.get(element.getAsJsonObject()));boolean loop="loop".equals(voice.source.get("kind").getAsString());
                        play(voice,loop);if(loop||voice.selector!=null)active.get(index).add(voice);
                    }
                }else{
                    exits++;NativeWeaponSequenceAudio.exits++;stop(index);
                    for(var element:row.getAsJsonArray("exit"))play(new Voice(definition.voices.get(element.getAsJsonObject())),false);
                }
            }
        }
        void play(Voice voice,boolean loop){
            String name;
            if(voice.selector!=null){
                name=voice.selector.next(this);
                voice.mix=voice.mixes.get(name);
                playlistGrains++;NativeWeaponSequenceAudio.playlistGrains++;
            }else name=voice.source.get("sound").getAsString();
            voice.mix.update(state);
            voice.mixedStep=stepId;
            if(voice.media!=null){
                try{
                    voice.sound=new NativeSampleAccurateSound(owner,ResourceLocation.parse(name),owner==Minecraft.getInstance().player?.8f:.65f,
                            voice.mix.pitch(),voice.mix.gain(),voice.media,voice.selector,owner.getRandom().nextLong());
                }catch(IllegalArgumentException failure){
                    com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("Cannot start source playlist {}",name,failure);
                    return;
                }
                Minecraft.getInstance().getSoundManager().play(voice.sound);
            }else voice.sound=SoundPlayManager.playClientSound(owner,ResourceLocation.parse(name),owner==Minecraft.getInstance().player?.8f:.65f,voice.mix.pitch(),96,loop,voice.mix.gain());
            voice.observedActive=false;
            if(voice.sound!=null)voice.sound.sourceParameters(voice.mix.gain(),voice.mix.pitch(),voice.mix.positioningBlend());
            if(voice.sound!=null&&!loop&&voice.selector==null)oneShots.add(voice);
            if(loop||voice.selector!=null)loopsStarted++;
        }
        void parameters(Voice voice){
            if(voice.sound==null||voice.sound.isStopped()||voice.mixedStep==stepId)return;
            voice.mix.update(state);voice.sound.sourceParameters(voice.mix.gain(),voice.mix.pitch(),voice.mix.positioningBlend());
        }
        void stop(int index){for(var voice:active.get(index)){if(voice.sound!=null)voice.sound.setStop();loopsStopped++;}active.get(index).clear();}
        void stop(){for(int i=0;i<active.size();i++)stop(i);oneShots.forEach(voice->voice.sound.setStop());oneShots.clear();}
        int loops(){return active.stream().mapToInt(List::size).sum();}
    }
    private static double elapsed(double now,double before){double delta=now-before;return delta<0?delta+28800:delta;}
    private static void changed(){var mc=Minecraft.getInstance();if(world!=mc.level||resources!=mc.getResourceManager()){
        ACTIVE.values().forEach(Session::stop);ACTIVE.clear();
        world=mc.level;resources=mc.getResourceManager();}}
    public static void shoot(LivingEntity owner,ItemStack stack,JsonObject audio){
        changed();if(!audio.has("sequence_gates")||!NativeWeaponInstance.same(owner.getMainHandItem(),stack))return;
        var current=ACTIVE.get(owner);if(current!=null&&!current.held()){current.stop();ACTIVE.remove(owner);current=null;}
        if(current==null){current=new Session(owner,stack,NativeWeaponAudioResources.definition(stack).sequence());ACTIVE.put(owner,current);starts++;}
        current.stack=stack;current.shot();
    }
    @SubscribeEvent public static void leave(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(event.getLevel().isClientSide()&&event.getEntity() instanceof LivingEntity owner)stop(owner);
    }
    public static void stop(LivingEntity owner){var current=ACTIVE.remove(owner);if(current!=null)current.stop();}
    /** Reload interrupts firing; it does not replace the weapon's persistent
     * source interpolation state or erase accumulated heat. */
    public static void interrupt(LivingEntity owner,ItemStack stack){
        NativeMaterialFiringInput.interrupt(owner,stack);
        var current=ACTIVE.get(owner);if(current!=null&&current.held()&&NativeWeaponInstance.same(current.stack,stack)){
            current.stack=stack;current.lastShot=Double.NEGATIVE_INFINITY;
            current.advance(NativeWeaponEffects.effectTimeSeconds());
        }
    }
    /** Resource reload can reuse the same ResourceManager object. Stop old
     * voices explicitly rather than waiting for an identity change. */
    public static void clear(){ACTIVE.values().forEach(Session::stop);ACTIVE.clear();resources=null;world=null;}
    @SubscribeEvent(priority=EventPriority.LOWEST)public static void frame(RenderFrameEvent.Pre ignored){
        changed();var mc=Minecraft.getInstance();if(mc.isPaused())return;
        double now=NativeWeaponEffects.effectTimeSeconds();
        for(var current:ACTIVE.values())if(current.owner.isAlive()&&!current.owner.isRemoved()&&current.held())current.advance(now);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post ignored){
        changed();var iterator=ACTIVE.values().iterator();while(iterator.hasNext()){
            var current=iterator.next();if(!current.owner.isAlive()||current.owner.isRemoved()||!current.held()){
                current.stop();iterator.remove();
            }
        }
    }
    public static Snapshot snapshot(LivingEntity owner){var current=ACTIVE.get(owner);return current==null?null:
        new Snapshot(current.serial,current.updates,current.shots,current.firing,current.spinFraction,current.state.values(),
            current.state.active(),current.loops(),current.entries,current.exits,current.playlistGrains);}
    public static long[] counters(){return new long[]{starts,shots,entries,exits,loopsStarted,loopsStopped,playlistGrains,ACTIVE.size()};}
    /** Evidence from Minecraft's actual sound engine, separate from gate state. */
    public static List<VoiceSnapshot> voices(LivingEntity owner){
        var current=ACTIVE.get(owner);if(current==null)return List.of();
        var result=new ArrayList<VoiceSnapshot>();var manager=Minecraft.getInstance().getSoundManager();
        for(var list:current.active)for(var voice:list)if(voice.sound!=null)
            result.add(voiceSnapshot(voice,"loop".equals(voice.source.get("kind").getAsString()),manager.isActive(voice.sound)));
        for(var voice:current.oneShots)result.add(voiceSnapshot(voice,false,manager.isActive(voice.sound)));
        return Collections.unmodifiableList(result);
    }
    private static VoiceSnapshot voiceSnapshot(Voice voice,boolean loop,boolean active){
        var continuous=voice.sound instanceof NativeSampleAccurateSound sound?sound:null;
        var stream=continuous==null?null:continuous.stream();
        return new VoiceSnapshot(voice.sound.getRegistryName().toString(),loop,voice.selector!=null,active,
            voice.mix.boundCurves(),voice.mix.gain(),voice.mix.pitch(),voice.sound.parameterUpdates(),
            voice.sound.appliedPitch(),voice.sound.appliedVolume(),continuous!=null,continuous!=null&&continuous.staticPool(),
            stream==null?0:stream.queuedGrains(),stream==null?0:stream.completedGrains(),stream==null?0:stream.processedFrames(),
            stream==null?0:stream.playingChecks(),stream==null?0:stream.underruns(),
            positioningEvidence(voice.mix.positioningBlend()),positioningEvidence(voice.sound.appliedPositioningBlend()),voice.sound.isRelative());
    }
    /** -1 denotes an unauthored/not-yet-applied override in JSON-safe evidence. */
    private static float positioningEvidence(float value){return Float.isNaN(value)?-1:value;}
    private NativeWeaponSequenceAudio(){}
}
