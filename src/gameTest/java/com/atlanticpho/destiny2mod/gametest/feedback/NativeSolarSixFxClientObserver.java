package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.network.BladeBarrageFxPacket;
import com.atlanticpho.destiny2mod.network.BurningMaulWavePacket;
import com.atlanticpho.destiny2mod.network.HammerOfSolLifecyclePacket;
import com.atlanticpho.destiny2mod.network.GuardianDamageReceipt;
import com.google.gson.*;
import java.lang.reflect.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.phys.Vec3;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.DaybreakFxPacket;

/** Test-only reader of delivered packets and completed original source draws.
 * Never calls liveCasts, collect, advance, pose sampling, damage or source setters. */
public final class NativeSolarSixFxClientObserver {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final int PRIOR_SCREENSHOTS=0,MAXIMUM_SCREENSHOTS=6,QUIET_FRAMES=3;
    private static final Map<Long,String> CASES=Map.of(375052468L,"hunter_solar_375052468_ground",375052469L,"hunter_solar_375052469_ground",375052471L,"hunter_solar_375052471_ground",2274196886L,"daybreak_ground_parallel_exit_shoot",2274196884L,"warlock_body_song_ground",2274196887L,"well_high_air_landing",2747500760L,"titan_maul_source_audio",2747500761L,"titan_hos_source_audio");
    private static final String[] READERS={"NativeHunterGoldenActivationPresentation","NativeHunterGoldenFxPresentation","NativeGoldenProjectilePresentation","NativeBladeBarrageFxPresentation","NativeDaybreakFxPresentation","NativeSongOfFlamePresentation","NativeWellOfRadianceParticles","NativeBurningMaulPresentation","NativeHammerOfSolPresentation"};
    private static final class Run {
        final Map<Long,Set<String>> activationBodyDraws=new LinkedHashMap<>();
        final Map<Long,Set<Integer>> activationCallbacks=new LinkedHashMap<>(),activationRasters=new LinkedHashMap<>(),activationAuxiliary=new LinkedHashMap<>();
        final JsonArray activationFlareFrames=new JsonArray();
        final Set<Long> daybreakFlarePositive=new HashSet<>();
        final JsonArray activationDraws=new JsonArray(),activationAuxiliarySamples=new JsonArray();
        final JsonArray heldSwordLights=new JsonArray();
        final Set<String> activationSampleKeys=new HashSet<>();
        final String name;final long inventory;final JsonArray packets=new JsonArray(),frames=new JsonArray(),photos=new JsonArray(),actionPackets=new JsonArray(),heldDraws=new JsonArray(),rasterJoins=new JsonArray(),songPrimaryDraws=new JsonArray(),bladeTailSources=new JsonArray(),wellSnapshots=new JsonArray(),wellFieldPreparations=new JsonArray();
        final Set<Long> wellBdcaDrawParents=new LinkedHashSet<>(),wellCoreStartedParents=new LinkedHashSet<>(),wellDeployJoinedParents=new LinkedHashSet<>(),wellNaturalTailParents=new LinkedHashSet<>();
        final Set<String> wellSnapshotKeys=new HashSet<>(),wellFieldPreparationKeys=new HashSet<>();
        final JsonArray goldenMuzzleBirths=new JsonArray();final Set<Long> goldenMuzzleEvents=new HashSet<>();
        final JsonArray maulSustainDraws=new JsonArray(),maulSustainStates=new JsonArray();
        final Set<BurningMaulWavePacket> maulWaveEvents=new LinkedHashSet<>();
        final JsonArray maulTerminalStripStates=new JsonArray();
        final Set<String> maulTerminalStripStateKeys=new HashSet<>();
        final Map<String,Set<Integer>> maulSustainHandles=new LinkedHashMap<>();
        final Map<String,Set<String>> maulSustainRestartEpochs=new LinkedHashMap<>();
        final Map<String,MaulRestart> maulSustainPackedRestarts=new HashMap<>();
        final Set<Object> maulSustainActors=Collections.newSetFromMap(new IdentityHashMap<>());
        long maulSustainSampleTick=-1;boolean maulMode2,maulMode0,maulSustainDrained;
        final JsonArray goldenStartupDraws=new JsonArray();final Set<String> goldenStartupKeys=new HashSet<>();long goldenStartupFrame=-1;String goldenStartupWork="";
        long daybreakPhotoFrame=-1;
        final Map<String,DaybreakDraw> daybreakVisible=new LinkedHashMap<>();
        DaybreakFxPacket lastRelease,photoRelease,photoContact;
        final JsonArray sourceAudio=new JsonArray(),audioStates=new JsonArray(),daybreakParentInputs=new JsonArray(),daybreakParentDraws=new JsonArray();
        final Set<String> audioKeys=new HashSet<>(),audioStarts=new LinkedHashSet<>(),audioCompanions=new LinkedHashSet<>(),daybreakInputKeys=new HashSet<>(),daybreakDrawKeys=new HashSet<>();
        final Map<Object,Long> daybreakVoiceSamples=new java.util.concurrent.ConcurrentHashMap<>();
        final Map<Object,Long> daybreakPlaybackParents=new IdentityHashMap<>();
        final Map<Long,Long> paidDaybreakSamples=new LinkedHashMap<>();
        final Set<Object> audioHelpers=Collections.newSetFromMap(new IdentityHashMap<>());
        long audioTick=-1;String audioState="";boolean audioDirty,sourceAudioIdle=true,daybreakUnlinkedZero;
        final Set<String> bladeTailCpus=new HashSet<>(),bladeDestroyedFlights=new LinkedHashSet<>(),bladeSuppressedFlights=new LinkedHashSet<>(),bladeReleaseReturnKeys=new HashSet<>(),bladeServerRemovalKeys=new HashSet<>(),bladeFlightTickKeys=new HashSet<>();
        final JsonArray bladeOwnerRetirements=new JsonArray(),bladeReleaseReturns=new JsonArray(),bladeServerRemovals=new JsonArray(),bladeFlightTicks=new JsonArray();int bladeAttachedDrawsAfterRemoval;long bladeAttachedRasterFrame=-1;JsonObject bladeAttachedRasterLatest;
        final Map<GuardianDamageReceipt,BladeBarrageFxPacket> bladeDamage=new IdentityHashMap<>();
        final Set<String> bladeRecipientDrawKeys=new LinkedHashSet<>();
        final JsonArray bladeRecipientDraws=new JsonArray();
        long bladeTailTicks,bladeStoppedDeadline,bladeServerTick=-1,bladeWatchdogDeadline,bladeWatchdogFrame=-1;int bladeWatchdogFrames;
        final Set<String> packetKeys=new HashSet<>(),works=new LinkedHashSet<>(),materials=new LinkedHashSet<>(),actions=new LinkedHashSet<>(),flightJoins=new HashSet<>();
        final Set<CastId> ids=new LinkedHashSet<>();final Set<Long> parents=new LinkedHashSet<>();
        final Map<Integer,Long> release=new LinkedHashMap<>(),contact=new LinkedHashMap<>(),removed=new LinkedHashMap<>();
        final Set<String> previousAudioTails=new LinkedHashSet<>();
        final Set<String> heldPhases=new LinkedHashSet<>(),heldKeys=new HashSet<>();
        final List<String> failures=new ArrayList<>();int sourceFrames,cleanFrames,wellSustainFrames;long firstSourceTick=-1,lastFrame=-1,lastRowTick=-1,lastWriteTick=-1;boolean finished,wellLandingCompleted;
        Run(String name,long inventory){this.name=name;this.inventory=inventory;}
    }
    private static final Map<String,Run> RUNS=new LinkedHashMap<>();private static Set<String> requiredCases=Set.of();private static volatile Run active;private static Path output;private static String candidate;private static boolean enabled,postureOnly;private static int photos;
    private record CastId(int owner,long cast){}
    private record RasterOrigin(CastId cast,String work,String material,int projectile,int sourcePass,Float parentInput,int poolHandle,int definitionFlags44,double sourceSeconds,GuardianDamageReceipt recipient,Vec3 sourcePoint,long attack){}
    private record DaybreakDraw(RasterOrigin origin,String material,int vertices,int instances){}
    private record MaulRestart(long restartClock80,long workRemainingTicks,int workClockState,int flagsAC,long frame){}
    private record AudioHook(Field field,Object prior,Object installed){}
    private static final List<AudioHook> AUDIO_HOOKS=new ArrayList<>();
    // A projectile can finish after its originating case. Preserve its observed start owner.
    private static final Map<String,Run> AUDIO_START_CASES=new HashMap<>();
    private static final Map<Object,RasterOrigin> GEOMETRY=new IdentityHashMap<>();private static long geometryFrame=-1;private static int displaySubmissions;
    public static boolean enabled(){return enabled;}
    public static void configure(JsonObject plan,Path directory,String sha){
        GoldenActivationAuxiliaryObserver.configure(plan,directory,sha);
        enabled=plan.has("solar_six_vfx")&&plan.get("solar_six_vfx").getAsBoolean();if(!enabled)return;
        postureOnly=plan.has("solar_posture_only")&&plan.get("solar_posture_only").getAsBoolean();
        var selected=plan.getAsJsonObject("selected");var names=new LinkedHashSet<String>();for(var e:selected.entrySet())for(var v:e.getValue().getAsJsonArray())names.add(v.getAsString());
        var sourceNames=new LinkedHashSet<>(names);
        sourceNames.removeAll(Set.of("well_bdca_original_auxiliary","well_bdca_original_body","warlock_daybreak_direction_closure","warlock_daybreak_late_carrier_lifecycle","warlock_icarus_dash_core","titan_hos_fragment_native_audio","titan_maul_mode2_original_body_fire"));
        // The locomotion case records actual source-to-skin samples in NativeDaybreakMotionFeedback.
        sourceNames.remove("daybreak_native_motion_layers_and_landing");
        sourceNames.removeAll(Set.of("golden_camera_first_natural","golden_camera_third_natural"));
        sourceNames.removeIf(NativeSolarPersistentFeedback::matches);
        sourceNames.removeIf(NativeSolarRiftFeedback::matches);
        if(postureOnly)sourceNames.removeIf(name->!name.startsWith("hunter_solar_375052468_")&&!name.startsWith("hunter_solar_375052469_"));
        if(plan.has("shoulder_camera")&&plan.get("shoulder_camera").getAsBoolean())
            sourceNames.removeAll(Set.of("shoulder_gun","shoulder_sword","shoulder_hos","shoulder_maul","shoulder_daybreak"));
        if(names.size()<2||!supportedCases().containsAll(sourceNames))throw new IllegalStateException("Solar batch requires multiple explicitly selected current cases");
        requiredCases=Set.copyOf(sourceNames);
        output=directory.resolve("solar-six-fx");candidate=sha;RUNS.clear();AUDIO_START_CASES.clear();active=null;photos=PRIOR_SCREENSHOTS;GEOMETRY.clear();geometryFrame=-1;
        FeedbackDaybreakGeometryProbe.reset();
        restoreAudioHooks();
        if(names.stream().anyMatch(n->n.equals("titan_maul_source_audio")||n.equals("titan_maul_sustain_natural")||n.equals("titan_hos_source_audio")))hookAudio("NativeTitanSuperAudio");
        if(names.stream().anyMatch(n->n.equals("warlock_body_song_ground")||n.equals("daybreak_ground_parallel_exit_shoot")))hookAudio("NativeWarlockSuperAudio");
        System.setProperty("destiny2mod.guardianFeedbackSolarSix","true");
    }
    private static void hookAudio(String name){
        try{
            var type=Class.forName("com.atlanticpho.destiny2mod.client.render."+name);var f=type.getDeclaredField("sourceEventProbe");f.setAccessible(true);Object prior=f.get(null);
            java.util.function.Consumer<Object> installed=event->{if(prior instanceof java.util.function.Consumer<?> consumer){@SuppressWarnings("unchecked") var before=(java.util.function.Consumer<Object>)consumer;before.accept(event);}sourceAudioEvent(name,event);};
            f.set(null,installed);AUDIO_HOOKS.add(new AudioHook(f,prior,installed));
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Actual source audio observer unavailable: "+name,e);}
    }
    private static void restoreAudioHooks(){for(var hook:AUDIO_HOOKS)try{if(hook.field().get(null)==hook.installed())hook.field().set(null,hook.prior());}catch(IllegalAccessException e){throw new IllegalStateException(e);}AUDIO_HOOKS.clear();}
    public static void cleanup(){restoreAudioHooks();BLADE_FLIGHT_TICKS.clear();BLADE_REMOVALS.clear();}
    private static Set<String> supportedCases(){var result=new HashSet<>(CASES.values());result.add("titan_maul_sustain_natural");result.add("hunter_solar_375052471_air");return result;}
    private static boolean ownsCase(long inventory,String name){return Objects.equals(CASES.get(inventory),name)
            ||inventory==375052471L&&name.equals("hunter_solar_375052471_air");}
    private static boolean maulSustain(Run r){return r.name.equals("titan_maul_sustain_natural");}
    private static Set<String> expectedAudio(Run r){return maulSustain(r)?Set.of("80C3B374:1"):expectedAudio(r.inventory);}
    private static Set<String> expectedAudio(long inventory){
        if(inventory==2747500760L)return Set.of("80C3B374:1","80C3B40E:3","80C3B4A2:3","80C3B408:15","80C3B4A1:16","80C3B41E:19");
        if(inventory==2747500761L)return Set.of("80C3D634:30","80C3D65A:0");
        if(inventory==2274196884L)return Set.of("80C34B0F:5","80C34BDE:7");
        if(inventory==2274196886L)return Set.of("80C348B1:33","80C35CE3:0","80C35D14:17");
        return Set.of();
    }
    private static void sourceAudioEvent(String helper,Object event){
        if(!enabled)return;
        var mc=Minecraft.getInstance();if(mc.player==null||read(event,"owner")!=mc.player)return;
        String work=String.format("%08X",number(event,"sequence").intValue())+":"+number(event,"work").intValue();
        long paid=number(event,"parent").longValue();String phase=String.valueOf(read(event,"phase"));
        String stream=helper+"/"+paid+"/"+work;
        Run owner=active!=null&&!active.finished&&expectedAudio(active).contains(work)?active:null;
        if(phase.equals("start"))AUDIO_START_CASES.put(stream,owner);
        if(owner==null)return;
        if(phase.equals("companion")&&AUDIO_START_CASES.containsKey(stream)&&AUDIO_START_CASES.get(stream)!=owner){
            owner.previousAudioTails.add(stream);
            return;
        }
        Object point=read(event,"point");
        String key=paid+"/"+work+"/"+phase;if(!active.audioKeys.add(key))return;
        if(phase.equals("start"))active.audioStarts.add(work);if(phase.equals("companion"))active.audioCompanions.add(work);
        if(active.sourceAudio.size()<96){var row=new JsonObject();row.addProperty("helper",helper);row.addProperty("paid_parent",paid);row.addProperty("source_work",work);row.addProperty("phase",phase);row.addProperty("tick",mc.level.getGameTime());row.addProperty("frame",GuardianPoseSockets.frame());row.add("point",JSON.toJsonTree(List.of(number(point,"x").doubleValue(),number(point,"y").doubleValue(),number(point,"z").doubleValue())));active.sourceAudio.add(row);}
        active.audioDirty=true;
        if(work.equals("80C348B1:33")&&phase.equals("start")){
            for(Object cast:values(staticField("NativeDaybreakFxPresentation","CASTS"))){
                var id=id(read(cast,"identity"));if(id.cast()!=paid||id.owner()!=mc.player.getId())continue;
                for(Object source:collection(field(cast,"phases"))){
                    if(number(source,"sequence").intValue()!=0x80C348B1)continue;
                    Object playbackOwner=field(source,"audio");var w=((Map<?,?>)field(playbackOwner,"works")).get(33);
                    Object player=field(w,"audio");if(player!=null)active.daybreakPlaybackParents.put(player,paid);
                }
            }
        }
    }
    public static void daybreakPcm(Object pcm,java.nio.ByteBuffer bytes){
        var run=active;
        if(run==null||run.inventory!=2274196886L||bytes==null||bytes.remaining()<2)return;
        Object voice=field(pcm,"voice"),session=field(voice,"session"),source=field(session,"source");
        if(source==null||number(source,"sequence").intValue()!=0x80C348B1||number(source,"workIndex").intValue()!=33)return;
        var samples=bytes.asReadOnlyBuffer().order(java.nio.ByteOrder.LITTLE_ENDIAN).asShortBuffer();
        long nonzero=0;
        while(samples.hasRemaining())if(samples.get()!=0)nonzero++;
        if(nonzero>0)run.daybreakVoiceSamples.merge(field(voice,"this$0"),nonzero,Long::sum);
    }
    private static void joinDaybreakPcm(Run run){
        for(var playback:run.daybreakPlaybackParents.entrySet()){
            Long samples=run.daybreakVoiceSamples.get(playback.getKey());
            var accepted=daybreakPacket(run,playback.getValue(),-1,DaybreakFxPacket.ACTIVATION);
            if(samples!=null&&samples>0&&accepted!=null)run.paidDaybreakSamples.merge(playback.getValue(),samples,Long::sum);
        }
        if(run.paidDaybreakSamples.isEmpty())run.failures.add("daybreak_paid_activation_W33_no_nonzero_PCM");
    }
    private static void audioHelpers(Run run,Object cast){
        for(String name:List.of("primaryAudio","audio")){Object audio=field(cast,name);if(audio!=null&&audio.getClass().getSimpleName().endsWith("SuperAudio"))run.audioHelpers.add(audio);}
        var hosts=new ArrayList<Object>();Object phase=field(cast,"phase");if(phase!=null)hosts.add(phase);hosts.addAll(collection(field(cast,"phases")));hosts.addAll(values(field(cast,"carriers")));
        for(Object host:hosts){Object audio=field(host,"audio");if(audio!=null&&audio.getClass().getSimpleName().endsWith("SuperAudio"))run.audioHelpers.add(audio);}
    }
    private static void audioSnapshot(Run run,Collection<Object> casts,boolean force){
        if(expectedAudio(run).isEmpty())return;var mc=Minecraft.getInstance();long tick=mc.level.getGameTime();
        if(!force&&!run.audioDirty&&run.audioTick>=0&&tick-run.audioTick<10)return;
        run.audioDirty=false;run.audioTick=tick;for(Object cast:casts)audioHelpers(run,cast);
        run.sourceAudioIdle=run.audioHelpers.stream().allMatch(audio->Boolean.TRUE.equals(read(audio,"idle")));
        String state=run.audioHelpers.size()+"/"+run.sourceAudioIdle;
        if((force||!run.audioState.equals(state))&&run.audioStates.size()<24){var row=new JsonObject();row.addProperty("tick",tick);row.addProperty("actual_helpers",run.audioHelpers.size());row.addProperty("all_idle",run.sourceAudioIdle);row.addProperty("final",force);run.audioStates.add(row);run.audioState=state;}
    }
    public static int caseTicks(String name,int authored){
        if(!enabled)return authored;
        if(name.equals("warlock_body_song_ground"))return 340;
        // Blade completion uses its received carrier deadlines and original
        // CPU128 tail below, rather than a guessed fixed case duration.
        return authored;
    }
    public static void sample(String name,long inventory,Object server){
        if(NativeSolarPersistentFeedback.matches(name)){active=null;return;}
        if(!enabled||!requiredCases.contains(name)||!(ownsCase(inventory,name)||inventory==2747500760L&&name.equals("titan_maul_sustain_natural")))return;
        active=RUNS.computeIfAbsent(name,k->new Run(name,inventory));var mc=Minecraft.getInstance();if(mc.player==null)return;
        var roaming=NativeRoamingSuperClient.state(mc.player);if(roaming!=null&&roaming.inventoryHash()==inventory)active.parents.add(roaming.castId());
        int action=GuardianActionClient.actionKind(mc.player);long instance=GuardianActionClient.actionInstance(mc.player);if(action>0)active.actions.add(action+":"+instance);
        if(server!=null){Object a=read(server,"throwAction"),s=read(server,"throwStart"),id=read(server,"throwCast");if(a instanceof Number&&s instanceof Number&&id instanceof Number)active.actions.add(a+":"+id+":"+s);if(inventory==375052471L&&read(server,"tick") instanceof Number tick)active.bladeServerTick=tick.longValue();}
    }
    /** Runs at RETURN of the actual main-thread receive method, even when its
     * pending queue is consumed before the next rendered frame. */
    public static void delivered(Object packet){
        if(!enabled||active==null)return;var mc=Minecraft.getInstance();
        if(packet instanceof com.atlanticpho.destiny2mod.network.GuardianActionPacket a){if(mc.player!=null&&a.entityId()==mc.player.getId()){
            active.actions.add(a.action()+":"+a.instance()+":"+a.start());
            // The real packet uses NaN for optional aim fields. This observer
            // joins action identity/time only; never serialize those sentinels
            // or throw from the production receive handler after it completes.
            if(active.actionPackets.size()<80){var row=new JsonObject();row.addProperty("entityId",a.entityId());row.addProperty("action",a.action());row.addProperty("instance",a.instance());row.addProperty("start",a.start());active.actionPackets.add(row);}
        }return;}
        if(packet instanceof HammerOfSolLifecyclePacket hammer){
            if(active.inventory!=HammerOfSolLifecyclePacket.INVENTORY_HASH||mc.player==null||hammer.ownerId()!=mc.player.getId())return;
            var row=new JsonObject();
            row.addProperty("transport","HammerOfSolLifecyclePacket");
            row.addProperty("owner",hammer.ownerId());row.addProperty("cast",hammer.castIdentity());
            row.addProperty("phase",hammer.phase());row.addProperty("ordinal",hammer.ordinal());
            row.addProperty("action",hammer.actionIdentity());row.addProperty("projectile",hammer.projectileId());
            row.addProperty("serverTick",hammer.serverTick());
            record(row,hammer.castIdentity());return;
        }
        Object owner=read(packet,"owner"),cast=read(packet,"cast");
        if(mc.player==null||!(owner instanceof Number o)||o.intValue()!=mc.player.getId()||!(cast instanceof Number c))return;
        String type=packet.getClass().getSimpleName();boolean owns=active.inventory==375052471L&&type.equals("BladeBarrageFxPacket")||active.inventory==2274196884L&&type.equals("SongOfFlameFxPacket")||active.inventory==2274196886L&&type.equals("DaybreakFxPacket")||active.inventory==2274196887L&&type.equals("WellOfRadianceFxPacket");if(!owns)return;
        if(packet instanceof BladeBarrageFxPacket blade&&blade.phase()==BladeBarrageFxPacket.REMOVED)
            for(var hit:blade.recipients())active.bladeDamage.put(hit,blade);
        var row=JSON.toJsonTree(packet).getAsJsonObject();row.addProperty("transport",type);record(row,c.longValue());
        if(packet instanceof DaybreakFxPacket p){
            if(p.phase()==DaybreakFxPacket.RELEASE)active.lastRelease=p;
            if(p.phase()==DaybreakFxPacket.CONTACT){
                if(active.photoRelease!=null&&p.cast()==active.photoRelease.cast()&&p.projectile()==active.photoRelease.projectile())active.photoContact=p;
                FeedbackDaybreakGeometryProbe.contact(p.owner(),p.cast(),p.projectile(),p.serverTick());
            }
        }
    }
    public static void deliveredGolden(int owner,long inventory,String phase,long event,long tick){
        if(!enabled||active==null||inventory!=active.inventory||(inventory!=375052468L&&inventory!=375052469L)||Minecraft.getInstance().player==null||owner!=Minecraft.getInstance().player.getId()||!Set.of("beam","impact").contains(phase))return;
        var row=new JsonObject();row.addProperty("transport","GoldenElement");row.addProperty("phase",phase);row.addProperty("event",event);row.addProperty("sourceTick",tick);row.addProperty("accepted_action",GuardianActionClient.actionKind(Minecraft.getInstance().player));row.addProperty("accepted_action_identity",GuardianActionClient.actionInstance(Minecraft.getInstance().player));var parent=NativeRoamingSuperClient.state(Minecraft.getInstance().player);row.addProperty("paid_parent_at_delivery",parent==null?0:parent.castId());record(row,0);
    }
    private static void record(JsonObject row,long parent){String key=row.toString();if(active.packetKeys.add(key)){if(active.packets.size()<160){row.addProperty("receive_order",active.packets.size());active.packets.add(row);}if(parent>0)active.parents.add(parent);}}
    /** Associates the actual allocator effect with geometry objects returned by
     * the production packer. A material tag alone cannot identify an ordinal. */
    public static void packed(Object work,List<?> rasters){
        boolean historical=GuardianMotionFeedbackSegment.observingDaybreakStartWork();
        if(!historical&&(!enabled||active==null||active.finished))return;
        long inventory=historical?DaybreakFxPacket.INVENTORY:active.inventory;
        Object view=read(work,"view"),source=read(view,"cast");
        if(source==null||Minecraft.getInstance().player==null)return;
        Class<?> enclosing=source.getClass().getEnclosingClass();String reader=enclosing==null?source.getClass().getSimpleName():enclosing.getSimpleName();
        boolean recipientScene=inventory==375052471L&&reader.equals("NativeTripmineGrenadePresentation")&&field(source,"accepted")==null;
        if(!recipientScene&&!ownsReader(reader,inventory))return;
        var cast=id(read(source,"identity"));if(cast.owner()!=Minecraft.getInstance().player.getId())return;
        long frame=GuardianPoseSockets.frame();if(geometryFrame!=frame){GEOMETRY.clear();geometryFrame=frame;displaySubmissions=0;}
        if(reader.equals("NativeGoldenProjectilePresentation"))goldenMuzzleBirth(active,source,cast,frame);
        Object effect=read(read(read(work,"frame"),"collected"),"effect");
        for(Object entry:values(field(read(source,"batch"),"entries")))if(field(entry,"effect")==effect){
            Object request=field(entry,"request"),particle=field(entry,"source"),scene=field(entry,"owner"),phase=field(scene,"phase");
            if(request==null||particle==null)return;
            Object ordinal=field(phase,"ordinal"),projectile=field(phase,"projectileId");if(projectile==null)projectile=field(phase,"projectile");
            String key=String.format("%08X",number(read(request,"definition"),"sequence").intValue())+":"+number(request,"workIndex").intValue()+":"+(ordinal==null?"-1":ordinal)+":"+read(particle,"tag");
            if(historical&&!key.equals("80C348B1:15:-1:80C34809"))return;
            GuardianDamageReceipt hit=null;
            if(recipientScene){
                Object damage=read(field(phase,"recipient"),"packet");
                if(!(damage instanceof GuardianDamageReceipt actual)||!active.bladeDamage.containsKey(actual))return;
                hit=actual;
            }
            String material=particleRasterSlot(particle);
            if(!historical&&maulSustain(active)&&Set.of("80C3B374:44:-1:80C32DBC","80C3B374:45:-1:80C32DC1").contains(key)){
                // Original38C1F0 normally republishes the same live head on
                // repeat. Read its actual restart writer and original Work
                // clock here, then require that geometry to draw below.
                int handle=number(field(effect,"identity"),"poolHandle").intValue();
                Object clocks=field(field(field(phase,"timeline"),"owner"),"workState");
                Object clock=java.lang.reflect.Array.get(clocks,number(request,"workIndex").intValue());
                active.maulSustainPackedRestarts.put(key+"/"+handle,new MaulRestart(number(effect,"restartClock80").longValue(),
                    number(clock,"remainingTicks").longValue(),number(clock,"clockState").intValue(),number(effect,"flagsAC").intValue(),frame));
            }
            if(inventory==375052471L&&number(phase,"scope").intValue()==1&&rasters.stream().anyMatch(r->Set.of(7,8).contains(number(r,"sourcePass").intValue())))bladeTail(active,entry);
            int entity=projectile instanceof Number n?n.intValue():-1;
            if(!historical&&inventory==DaybreakFxPacket.INVENTORY&&(key.startsWith("80C348B1:16:")||key.startsWith("80C348B1:17:"))){
                boolean distance=key.startsWith("80C348B1:16:");String channel=distance?"3557489A":"6A68789F";
                Object collected=read(read(work,"frame"),"collected");
                var named=(Map<?,?>)read(read(collected,"cpuInputs"),"channels");
                var actual=named.get(channel);
                if(!(actual instanceof Number sample)||!Float.isFinite(sample.floatValue())||sample.floatValue()<0||
                        !distance&&sample.floatValue()!=(Minecraft.getInstance().player.onGround()?0f:1f))
                    active.failures.add("daybreak_wrong_effect_local_particle_input:"+key+":"+channel);
                else if(active.activationSampleKeys.add(cast.cast()+"/"+channel)){
                    var row=new JsonObject();row.addProperty("paid_cast",cast.cast());row.addProperty("work",distance?16:17);row.addProperty("source_input",channel);
                    row.addProperty("actual_collected_value",sample.floatValue());row.addProperty("actual_actor_supported",Minecraft.getInstance().player.onGround());row.addProperty("frame",frame);active.activationDraws.add(row);
                }
            }
            Float parentInput=inventory==2274196886L&&String.valueOf(read(particle,"tag")).equals("80C35D10")?daybreakParentInput(active,work,source,cast,entity,frame):null;
            Vec3 daybreakPoint=inventory==DaybreakFxPacket.INVENTORY?(Vec3)field(phase,"lastPoint"):null;
            long attack=inventory==2747500760L&&key.startsWith("80C3B48B:")?number(phase,"sourceAttack").longValue():0;
            if(attack!=0&&key.equals("80C3B48B:31:-1:80C320BD")){
                Object update=read(work,"frame"),collected=read(update,"collected");
                int records=number(work,"recordCount").intValue();
                boolean visible=Boolean.TRUE.equals(read(collected,"visible"));
                String state=cast.cast()+"/"+attack+"/"+records+"/"+visible+"/"+rasters.size();
                if(active.maulTerminalStripStates.size()<32&&active.maulTerminalStripStateKeys.add(state)){
                    var row=new JsonObject();row.addProperty("cast",cast.cast());row.addProperty("attack",attack);
                    row.addProperty("source_work",key);row.addProperty("visible",visible);
                    row.addProperty("active",Boolean.TRUE.equals(read(update,"active")));
                    row.addProperty("gpu_birth",Boolean.TRUE.equals(read(update,"gpuBirth")));
                    row.addProperty("live_records",records);row.addProperty("raster_groups",rasters.size());
                    row.addProperty("frame",frame);active.maulTerminalStripStates.add(row);
                }
            }
            for(Object raster:rasters){Object geometry=read(raster,"geometry"),pass=read(raster,"sourcePass");if(geometry!=null&&pass instanceof Number n)GEOMETRY.put(geometry,new RasterOrigin(cast,key,material,entity,n.intValue(),parentInput,number(field(effect,"identity"),"poolHandle").intValue(),number(effect,"definitionFlags44").intValue(),reader.equals("NativeBladeBarrageFxPresentation")?number(source,"simulationTime").doubleValue():0,hit,daybreakPoint,attack));}return;
        }
    }
    private static Float daybreakParentInput(Run run,Object work,Object source,CastId cast,int projectile,long frame){
        Object channels=read(read(read(work,"frame"),"collected"),"channels");Float actual=null;
        for(Object row:collection(read(channels,"rows")))if(number(row,"name").intValue()==0xFF04497C){Object value=read(row,"value");actual=Float.intBitsToFloat(number(value,"xBits").intValue());}
        if(actual==null){run.failures.add("daybreak_35D10_actual_collected_FF_missing");return null;}
        var contact=daybreakPacket(run,cast.cast(),projectile,1);var removed=daybreakPacket(run,cast.cast(),projectile,3);
        double now=number(source,"simulationTime").doubleValue();boolean unlinked=removed!=null&&now+1e-8>=removed.get("serverTick").getAsDouble()/20.;
        float expected=unlinked||contact==null?0:contact.get("parentTargetDistance").getAsFloat();
        boolean same=Float.floatToRawIntBits(actual)==Float.floatToRawIntBits(expected);
        if(!same)run.failures.add("daybreak_35D10_FF_differs_from_actual_parent_contact_or_unlink:"+projectile);
        if(unlinked&&actual==0)run.daybreakUnlinkedZero=true;
        String key=cast.cast()+"/"+projectile+"/"+Float.floatToRawIntBits(actual)+"/"+unlinked;
        if(run.daybreakInputKeys.add(key)&&run.daybreakParentInputs.size()<32){var row=new JsonObject();row.addProperty("frame",frame);row.addProperty("paid_parent",cast.cast());row.addProperty("projectile",projectile);row.addProperty("particle","80C35D10");row.addProperty("source_CPU","80C35D0A");row.addProperty("actual_source_seconds",now);row.addProperty("actual_collected_FF04497C",actual);row.addProperty("expected_from_real_parent",expected);row.addProperty("actual_parent_removed_due",unlinked);row.addProperty("matches",same);run.daybreakParentInputs.add(row);}
        return actual;
    }
    static int liveDaybreakStartWork(int owner,long paid){
        for(Object cast:values(staticField("NativeDaybreakFxPresentation","CASTS"))){
            var id=id(read(cast,"identity"));if(id.owner()!=owner||id.cast()!=paid)continue;
            int live=0;
            for(Object entry:values(field(read(cast,"batch"),"entries"))){
                Object request=field(entry,"request");
                if(number(read(request,"definition"),"sequence").intValue()==0x80C348B1
                        &&number(request,"workIndex").intValue()==15&&"80C34809".equals(read(field(entry,"source"),"tag")))live++;
            }
            return live;
        }
        return 0;
    }
    private record DaybreakAux(long paid,int work,int handle,boolean selected,String raster,long expected,JsonObject sword){
        DaybreakAux(long paid,int work,int handle,boolean selected){this(paid,work,handle,selected,"",0,null);}
        DaybreakAux(long paid,int work,int handle,boolean selected,String raster,long expected){this(paid,work,handle,selected,raster,expected,null);}
    }
    private static final Map<Object,List<DaybreakAux>> DAYBREAK_AUX=new IdentityHashMap<>();
    private static final Map<Object,Map<String,Long>> DAYBREAK_BEFORE=new IdentityHashMap<>();
    public static void daybreakScreens(Object renderer,Object effects){
        if(active==null||active.finished||active.inventory!=DaybreakFxPacket.INVENTORY)return;
        List<DaybreakAux> found=new ArrayList<>();
        for(Object cast:values(staticField("NativeDaybreakFxPresentation","CASTS"))){
            var id=id(read(cast,"identity"));if(daybreakPacket(active,id.cast(),-1,DaybreakFxPacket.ACTIVATION)==null)continue;
            for(Object phase:collection(field(cast,"phases")))if(number(phase,"sequence").intValue()==0x80C348B1){
                var entries=(Map<?,?>)field(field(phase,"auxiliary"),"screens");
                for(var entry:entries.entrySet())for(Object effect:collection(read(effects,"effects"))){
                    int handle=number(entry.getValue(),"handle").intValue();
                    if(number(effect,"instance").intValue()!=handle)continue;
                    Object colour=read(effects,"colour"),radial=read(effects,"radial");
                    boolean selected=colour!=null&&number(colour,"instance").intValue()==handle||radial!=null&&number(radial,"instance").intValue()==handle;
                    found.add(new DaybreakAux(id.cast(),((Number)entry.getKey()).intValue(),handle,selected));
                }
            }
        }
        rememberAux(renderer,found);
    }
    private static JsonObject daybreakFlareFrame;
    public static void daybreakFlare(Object renderer,List<?> records){
        daybreakFlareFrame=null;
        if(active==null||active.finished||active.inventory!=DaybreakFxPacket.INVENTORY||records.isEmpty())return;
        Object session=staticField("NativeSolarMcRenderer","session");
        if(!(field(session,"daybreakFlares") instanceof Map<?,?> flares))return;
        for(var instance:flares.entrySet())if(instance.getValue()==renderer){
            Object phase=instance.getKey();if(number(phase,"sequence").intValue()!=0x80C348B1)return;
            var id=id(read(field(phase,"cast"),"identity"));
            if(daybreakPacket(active,id.cast(),-1,DaybreakFxPacket.ACTIVATION)==null)return;
            var works=(Map<?,?>)field(field(phase,"auxiliary"),"flares");
            Object flare=works.get(25);if(flare==null||number(field(flare,"request"),"sourceResource").intValue()!=0x80A5A910)return;
            rememberAux(renderer,List.of(new DaybreakAux(id.cast(),25,number(flare,"handle").intValue(),true)));
            // This sequence has one Work39. Capture the original renderer invocation from HEAD to RETURN.
            daybreakFlareFrame=new JsonObject();
            daybreakFlareFrame.addProperty("paid_cast",id.cast());
            daybreakFlareFrame.addProperty("work",25);
            daybreakFlareFrame.addProperty("frame",GuardianPoseSockets.frame());
            daybreakFlareFrame.addProperty("records",records.size());
            daybreakFlareFrame.addProperty("query_pool_index",number(records.get(0),"originalType24PoolIndex"));
            var wall=GuardianMotionFeedbackSegment.daybreakCameraOccluder();
            if(wall!=null)daybreakFlareFrame.add("actual_block_on_sightline",JSON.toJsonTree(List.of(wall.getX(),wall.getY(),wall.getZ())));
            Object input=read(records.get(0),"frame");
            daybreakFlareFrame.addProperty("source_visibility54",number(input,"visibility54"));
            daybreakFlareFrame.addProperty("source_resource_mask",number(field(renderer,"render"),"resourceFlags"));
            daybreakFlareFrame.addProperty("source_progress",number(input,"progress48"));
        }
    }
    /** RETURN of the actual range/forward decision, shared by the normal and query draws of this record. */
    public static void daybreakFlarePlacement(Object view,float[] main,boolean admitted){
        var row=daybreakFlareFrame;
        if(row==null)return;
        var eye=(float[])read(view,"cameraPosition");var origin=(float[])read(view,"worldPosition");
        double dx=eye[0]-origin[0],dy=eye[1]-origin[1],dz=eye[2]-origin[2];
        var distance=Math.sqrt(dx*dx+dy*dy+dz*dz);
        row.add("range_limits",JSON.toJsonTree(java.util.Arrays.copyOfRange(main,16,20)));
        row.add("source_eye",JSON.toJsonTree(eye));row.add("source_origin",JSON.toJsonTree(origin));
        row.addProperty("source_distance",distance);
        row.addProperty("actual_range_and_forward_return",admitted);
        row.addProperty("actual_filtered_visibility",number(view,"sourceVisibility"));
    }
    public static void daybreakQueryReceipt(int index,Object receipt){
        var row=daybreakFlareFrame;
        if(row==null||row.get("query_pool_index").getAsInt()!=index)return;
        row.addProperty("actual_query_result_ready",(Boolean)read(receipt,"originalResultReady"));
        row.addProperty("actual_query_samples",Integer.toUnsignedLong(number(receipt,"originalUnsignedSamples").intValue()));
        row.addProperty("actual_query_expected_samples",Integer.toUnsignedLong(number(receipt,"originalUnsignedExpectedSamples").intValue()));
    }
    /** Return of Unit.sample() inside the ordinary camera feedback compositor. */
    public static void daybreakFeedback(Object unit,long clock,Object sampled){
        if(!enabled||active==null||active.finished||active.inventory!=DaybreakFxPacket.INVENTORY)return;
        Object phase=field(unit,"provider");
        if(phase==null||!phase.getClass().getName().endsWith("NativeDaybreakFxPresentation$Phase")||field(phase,"feedback")!=unit)return;
        var id=id(read(field(phase,"cast"),"identity"));
        if(daybreakPacket(active,id.cast(),-1,DaybreakFxPacket.ACTIVATION)==null)return;
        boolean own=false;for(Object value:collection(field(unit,"receipts")))if(value instanceof Map<?,?> row
                &&"80C38D98".equals(row.get("resource"))&&Integer.valueOf(38).equals(row.get("work"))
                &&Long.valueOf(id.cast()).equals(row.get("actual_paid_cast"))&&Integer.valueOf(id.owner()).equals(row.get("actual_recipient_actor"))){own=true;break;}
        if(!own)return;
        var offset=(Vec3)read(sampled,"sourceLocalOffset");float pitch=number(sampled,"pitchRadians").floatValue(),yaw=number(sampled,"yawRadians").floatValue(),roll=number(sampled,"rollRadians").floatValue();
        boolean motion=offset.lengthSqr()>0||pitch!=0||yaw!=0||roll!=0;
        double gain=Minecraft.getInstance().options.screenEffectScale().get();
        if(motion||gain==0)active.activationAuxiliary.computeIfAbsent(id.cast(),k->new LinkedHashSet<>()).add(38);
        if(active.activationSampleKeys.add(id.cast()+"/camera-feedback/"+motion)){
            var row=new JsonObject();row.addProperty("paid_cast",id.cast());row.addProperty("work",38);
            row.addProperty("recipient",id.owner());row.addProperty("resource","80C38D98");row.addProperty("source_clock",clock);
            row.add("source_offset",JSON.toJsonTree(List.of(offset.x,offset.y,offset.z)));row.add("radians",JSON.toJsonTree(List.of(pitch,yaw,roll)));
            row.addProperty("actual_mc_screen_effect_scale",gain);row.addProperty("actual_motion",motion);active.activationAuxiliarySamples.add(row);
        }
    }
    private record DaybreakBody(long cast,int work,int stage,String material,long before){}
    private static final Map<Object,DaybreakBody> BODY_DRAWS=new IdentityHashMap<>();
    public static void daybreakBodyBegin(Object renderer,Object actor,Object space,String material,int stage){
        if(active==null||active.finished||active.inventory!=DaybreakFxPacket.INVENTORY)return;
        for(Object cast:values(staticField("NativeDaybreakFxPresentation","CASTS"))){
            var id=id(read(cast,"identity"));
            if(field(cast,"owner")!=actor||field(cast,"space")!=space||daybreakPacket(active,id.cast(),-1,DaybreakFxPacket.ACTIVATION)==null)continue;
            for(Object phase:collection(field(cast,"phases")))for(Object body:values(field(phase,"bodyMaterials"))){
                var shaders=(Map<?,?>)field(body,"posedMaterials");
                if(!material.equals(shaders.get(stage))||!Boolean.TRUE.equals(read(body,"active")))continue;
                long before=GoldenActivationAuxiliaryObserver.commands().getOrDefault("Raster/"+material,0L);
                BODY_DRAWS.put(renderer,new DaybreakBody(id.cast(),number(body,"work").intValue(),stage,material,before));return;
            }
        }
    }
    public static void daybreakBodyEnd(Object renderer){
        var sample=BODY_DRAWS.remove(renderer);if(sample==null)return;
        long count=GoldenActivationAuxiliaryObserver.commands().getOrDefault("Raster/"+sample.material(),0L)-sample.before();
        if(count<=0)return;
        String key=sample.work()+"/"+sample.stage();
        if(active.activationBodyDraws.computeIfAbsent(sample.cast(),k->new LinkedHashSet<>()).add(key)){
            var row=new JsonObject();row.addProperty("paid_cast",sample.cast());row.addProperty("work",sample.work());row.addProperty("source_stage",sample.stage());
            row.addProperty("material",sample.material());row.addProperty("actual_actor_surface_commands",count);row.addProperty("frame",GuardianPoseSockets.frame());active.activationDraws.add(row);
        }
    }
    public static void daybreakLights(Object renderer,Object prepared){
        if(active==null||active.finished||active.inventory!=DaybreakFxPacket.INVENTORY)return;
        var actual=collection(read(read(prepared,"lights"),"lights"));var found=new ArrayList<DaybreakAux>();
        for(Object cast:values(staticField("NativeDaybreakFxPresentation","CASTS"))){
            var id=id(read(cast,"identity"));if(daybreakPacket(active,id.cast(),-1,DaybreakFxPacket.ACTIVATION)==null)continue;
            var held=field(cast,"heldLight");
            if(held!=null&&active.heldSwordLights.size()<8){
                var poses=collection(field(held,"poses"));
                var own=((Map<?,?>)field(field(held,"auxiliary"),"lights")).get(0);
                if(own!=null&&!poses.isEmpty())for(Object candidate:actual){
                    int handle=number(own,"handle").intValue();
                    if(number(candidate,"instance").intValue()!=handle||number(candidate,"sourceTag").intValue()!=0x80A5A9FF
                            ||!"80A5A9FB".equals(read(candidate,"rasterMaterial"))||!"80A5A9FC".equals(read(candidate,"computeMaterial")))continue;
                    var placement=(float[])read(poses.iterator().next(),"positionScale");
                    var emitted=(float[])read(read(read(candidate,"sourceView"),"pose"),"positionScale");
                    if(!Arrays.equals(placement,0,3,emitted,0,3))continue;
                    var row=new JsonObject();row.addProperty("owner",id.owner());row.addProperty("paid_cast",id.cast());
                    row.addProperty("sequence","80C34D11");row.addProperty("work",0);row.addProperty("light","80A5A9FF");
                    row.addProperty("socket","D477036D");row.addProperty("raster","80A5A9FB");row.addProperty("compute","80A5A9FC");
                    row.addProperty("frame",GuardianPoseSockets.frame());row.addProperty("handle",handle);row.add("socket_position",JSON.toJsonTree(placement));
                    long count=actual.stream().filter(e->"80A5A9FB".equals(read(e,"rasterMaterial"))).count();
                    found.add(new DaybreakAux(id.cast(),0,handle,true,"80A5A9FB",count,row));
                }
            }
            for(Object phase:collection(field(cast,"phases")))if(number(phase,"sequence").intValue()==0x80C348B1){
                Object light=((Map<?,?>)field(field(phase,"auxiliary"),"lights")).get(7);if(light==null)continue;
                int handle=number(light,"handle").intValue();
                for(Object value:actual)if(number(value,"instance").intValue()==handle){
                    String material=String.valueOf(read(value,"rasterMaterial"));long duty=actual.stream().filter(e->material.equals(read(e,"rasterMaterial"))).count();
                    found.add(new DaybreakAux(id.cast(),7,handle,true,material,duty));
                }
            }
        }
        rememberAux(renderer,found);
    }
    private static void rememberAux(Object renderer,List<DaybreakAux> found){
        if(found.isEmpty())return;
        DAYBREAK_AUX.put(renderer,found);DAYBREAK_BEFORE.put(renderer,GoldenActivationAuxiliaryObserver.commands());
    }
    public static void daybreakAuxCompleted(Object renderer){
        var found=DAYBREAK_AUX.remove(renderer);if(found==null)return;
        var before=DAYBREAK_BEFORE.remove(renderer);var after=GoldenActivationAuxiliaryObserver.commands();
        for(var src:found){
            if(src.sword()!=null){
                String key="Raster/"+src.raster();
                long draws=after.getOrDefault(key,0L)-before.getOrDefault(key,0L);
                if(draws>0&&draws==src.expected()){
                    src.sword().addProperty("actual_raster_draws",draws);active.heldSwordLights.add(src.sword());
                }
                continue;
            }
            int work=src.work();var materials=work==7?Set.of(src.raster()):work==25?Set.of("80A5A90E","80A5A90F"):Set.of("80C0D44B","80C0D448","80C0D3F5","80C0D497");
            long submitted=0;for(String m:materials){String key="Raster/"+m;submitted+=after.getOrDefault(key,0L)-before.getOrDefault(key,0L);}
            if(work!=7||submitted==src.expected()&&submitted>0)active.activationAuxiliary.computeIfAbsent(src.paid(),key->new LinkedHashSet<>()).add(work);
            if(work==25&&daybreakFlareFrame!=null){
                String query="Raster/80C0D541";
                daybreakFlareFrame.addProperty("actual_query_draws",after.getOrDefault(query,0L)-before.getOrDefault(query,0L));
                daybreakFlareFrame.addProperty("actual_colour_draws",submitted);
                if(!daybreakFlareFrame.has("actual_block_on_sightline")&&submitted>0
                        &&daybreakFlareFrame.has("actual_filtered_visibility")
                        &&daybreakFlareFrame.get("actual_filtered_visibility").getAsDouble()>0){
                    active.daybreakFlarePositive.add(src.paid());
                }
                active.activationFlareFrames.add(daybreakFlareFrame);
                daybreakFlareFrame=null;
            }
            if(active.activationSampleKeys.add(src.paid()+"/"+work+"/"+src.selected()+"/"+(submitted>0))){
                var row=new JsonObject();row.addProperty("paid_cast",src.paid());row.addProperty("work",work);row.addProperty("handle",src.handle());
                row.addProperty("source_selected",src.selected());row.addProperty("normal_colour_commands_in_call",submitted);
                row.addProperty("selected_and_colour_submitted",src.selected()&&submitted>0);row.addProperty("frame",GuardianPoseSockets.frame());
                active.activationAuxiliarySamples.add(row);
            }
        }
    }
    private static JsonObject daybreakPacket(Run run,long cast,int projectile,int phase){return run.packets.asList().stream().map(JsonElement::getAsJsonObject).filter(p->p.get("transport").getAsString().equals("DaybreakFxPacket")&&p.get("cast").getAsLong()==cast&&p.get("projectile").getAsInt()==projectile&&p.get("phase").getAsInt()==phase).findFirst().orElse(null);}
    private static void goldenMuzzleBirth(Run run,Object source,CastId event,long frame){
        Object birth=field(source,"muzzleBirth");if(birth==null||!run.goldenMuzzleEvents.add(event.cast()))return;
        Object accepted=read(birth,"accepted"),point=read(birth,"point"),origin=field(field(source,"space"),"origin");
        long shot=number(accepted,"shot").longValue(),start=number(accepted,"start").longValue(),paid=number(accepted,"parent").longValue();
        boolean joined=number(accepted,"owner").intValue()==event.owner()&&number(accepted,"inventory").longValue()==run.inventory
            &&run.parents.contains(paid)&&number(birth,"frame").longValue()<=frame
            &&run.actionPackets.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(a->a.get("entityId").getAsInt()==event.owner()&&a.get("action").getAsInt()==187&&a.get("instance").getAsLong()==shot&&a.get("start").getAsLong()==start);
        var p=List.of(number(point,"x").doubleValue(),number(point,"y").doubleValue(),number(point,"z").doubleValue());
        var o=List.of(number(origin,"x").doubleValue(),number(origin,"y").doubleValue(),number(origin,"z").doubleValue());
        joined&=p.equals(o);
        var row=new JsonObject();row.addProperty("event",event.cast());row.addProperty("owner",event.owner());row.addProperty("paid_parent",paid);row.addProperty("accepted_shot",shot);row.addProperty("accepted_start",start);
        row.addProperty("actual_capture_frame",number(birth,"frame").longValue());row.addProperty("first_pack_frame",frame);row.addProperty("first_person",Boolean.TRUE.equals(read(birth,"firstPerson")));
        row.addProperty("source_socket","80C2E042/60FECDD4");row.add("actual_muzzle_mc",JSON.toJsonTree(p));row.add("fixed_birth_space_origin_mc",JSON.toJsonTree(o));row.addProperty("accepted_join_and_fixed_origin_match",joined);run.goldenMuzzleBirths.add(row);
        if(!joined)run.failures.add("golden_muzzle_birth_not_joined_to_actual187_paid_capture");
    }
    /** Called only after the original renderer returns from its real draw. */
    public static void submitted(Object actual){
        boolean historical=GuardianMotionFeedbackSegment.observingDaybreakStartWork();
        if((!historical&&(!enabled||active==null||active.finished))||geometryFrame!=GuardianPoseSockets.frame())return;
        if(actual==null||!actual.getClass().getName().equals("com.atlanticpho.destiny2mod.client.render.NativeSolarMcParticleRenderer$Draw"))return;
        Object geometry=read(actual,"geometry");int count=number(geometry,"count").intValue(),instances=number(geometry,"instances").intValue();String material=String.valueOf(read(actual,"material"));
        if(count<=0||instances<=0)return;
        var origin=GEOMETRY.get(geometry);if(origin==null||!origin.material().equals(material))return;
        if(historical){
            if(origin.projectile()==-1&&origin.work().equals("80C348B1:15:-1:80C34809")&&material.equals("80C346CD"))
                GuardianMotionFeedbackSegment.completedDaybreakStartWork(origin.cast().owner(),origin.cast().cast(),
                        geometryFrame,origin.poolHandle(),origin.sourcePass(),count,instances);
            return;
        }
        if(active.inventory==DaybreakFxPacket.INVENTORY&&origin.projectile()==-1&&origin.work().startsWith("80C348B1:")
                &&daybreakPacket(active,origin.cast().cast(),-1,DaybreakFxPacket.ACTIVATION)!=null){
            int index=Integer.parseInt(origin.work().split(":",3)[1]);long parent=origin.cast().cast();
            if(active.activationRasters.computeIfAbsent(parent,k->new LinkedHashSet<>()).add(index)){
                var row=new JsonObject();row.addProperty("paid_cast",parent);row.addProperty("source_work",origin.work());
                row.addProperty("original_raster",material);row.addProperty("source_pass",origin.sourcePass());
                row.addProperty("frame",geometryFrame);row.addProperty("vertices",count);row.addProperty("instances",instances);active.activationDraws.add(row);
            }
        }
        if(maulSustain(active)&&Set.of("80C3B374:44:-1:80C32DBC","80C3B374:45:-1:80C32DC1").contains(origin.work())&&Set.of(7,8).contains(origin.sourcePass())){
            String work=origin.work();var restart=active.maulSustainPackedRestarts.get(work+"/"+origin.poolHandle());
            // End writes a tail deadline to the same80 field. Tail draws must
            // not count as repeats: the source head and Work must still run.
            if(restart!=null&&restart.frame()==geometryFrame&&(restart.flagsAC()&1)!=0&&restart.workClockState()==1&&restart.workRemainingTicks()>0){
                active.maulSustainHandles.computeIfAbsent(work,k->new LinkedHashSet<>()).add(origin.poolHandle());
                String epoch=origin.poolHandle()+"/"+Long.toUnsignedString(restart.restartClock80());
                var epochs=active.maulSustainRestartEpochs.computeIfAbsent(work,k->new LinkedHashSet<>());
                if(epochs.add(epoch)&&active.maulSustainDraws.size()<16){var row=new JsonObject();row.add("cast",JSON.toJsonTree(origin.cast()));row.addProperty("source_work",work);row.addProperty("pool_handle",origin.poolHandle());row.addProperty("actual_restart_clock80",restart.restartClock80());row.addProperty("actual_work_remaining_source_ticks",restart.workRemainingTicks());row.addProperty("actual_work_clock_state",restart.workClockState());row.addProperty("actual_emission_enabled",true);row.addProperty("actual_raster_material",material);row.addProperty("source_pass",origin.sourcePass());row.addProperty("frame",geometryFrame);row.addProperty("tick",Minecraft.getInstance().level.getGameTime());row.addProperty("vertices",count);row.addProperty("instances",instances);active.maulSustainDraws.add(row);}
            }
        }
        if(origin.sourcePass()==22){
            if(active.inventory==2274196887L&&origin.work().startsWith("80C3BDCA:")&&active.wellFieldPreparationKeys.add(origin.cast()+"/"+origin.work())&&active.wellFieldPreparations.size()<16){var row=new JsonObject();row.add("cast",JSON.toJsonTree(origin.cast()));row.addProperty("source_work",origin.work());row.addProperty("frame",geometryFrame);row.addProperty("material",material);row.addProperty("vertices",count);row.addProperty("instances",instances);row.addProperty("source_pass",22);active.wellFieldPreparations.add(row);}return;
        }
        displaySubmissions++;
        active.ids.add(origin.cast());boolean first=active.works.add(origin.work());
        if(active.inventory==2274196886L&&origin.projectile()>=0&&active.parents.contains(origin.cast().cast())){
            if(active.daybreakPhotoFrame!=geometryFrame){active.daybreakPhotoFrame=geometryFrame;active.daybreakVisible.clear();}
            String work=origin.work();
            if(work.startsWith("80C35CE3:")||work.startsWith("80C35D14:"))
                active.daybreakVisible.putIfAbsent(origin.projectile()+"/"+work,new DaybreakDraw(origin,material,count,instances));
        }
        if(origin.recipient()!=null){
            var hit=origin.recipient();
            var impact=active.bladeDamage.get(hit);
            String key=impact.cast()+"/"+impact.ordinal()+"/"+impact.projectile()+"/"+hit.targetUuid()+"/"+origin.work();
            if(active.bladeRecipientDrawKeys.add(key)){
                var receipt=new JsonObject();
                receipt.addProperty("owner",impact.owner());receipt.addProperty("cast",impact.cast());
                receipt.addProperty("ordinal",impact.ordinal());receipt.addProperty("projectile",impact.projectile());
                receipt.addProperty("target",hit.targetId());receipt.addProperty("target_uuid",hit.targetUuid().toString());
                receipt.addProperty("impact_tick",impact.serverTick());receipt.addProperty("source_work",origin.work());
                receipt.addProperty("frame",geometryFrame);receipt.addProperty("material",material);
                receipt.addProperty("vertices",count);receipt.addProperty("instances",instances);
                active.bladeRecipientDraws.add(receipt);
            }
        }
        if(active.inventory==2274196887L&&origin.work().startsWith("80C3BDCA:")&&(origin.sourcePass()==7||origin.sourcePass()==8))active.wellBdcaDrawParents.add(origin.cast().cast());
        if(origin.work().startsWith("80C38B6D:")){
            int ordinal=Integer.parseInt(origin.work().split(":")[2]);active.flightJoins.add(origin.cast().cast()+"/"+origin.projectile()+"/"+ordinal);
            var removed=bladePacket(active,origin.cast(),origin.projectile(),ordinal,3);
            if((origin.definitionFlags44()&1)!=0&&(removed==null||origin.sourceSeconds()+1e-8<removed.get("serverTick").getAsDouble()/20.)&&(!active.name.endsWith("_air")||ordinal>=6)){
                active.bladeAttachedRasterFrame=geometryFrame;var witness=new JsonObject();witness.add("paid_cast",JSON.toJsonTree(origin.cast()));witness.addProperty("ordinal",ordinal);witness.addProperty("projectile",origin.projectile());witness.addProperty("actual_source_work",origin.work());witness.addProperty("material",material);witness.addProperty("source_pass",origin.sourcePass());witness.addProperty("source_definition_flags44",Integer.toUnsignedString(origin.definitionFlags44(),16));witness.addProperty("actual_source_seconds",origin.sourceSeconds());witness.addProperty("actual_geometry_object_identity",System.identityHashCode(geometry));witness.addProperty("frame",geometryFrame);witness.addProperty("vertices",count);witness.addProperty("instances",instances);witness.addProperty("completed_original_draw_RETURN",true);active.bladeAttachedRasterLatest=witness;
            }
            if((origin.definitionFlags44()&1)!=0&&removed!=null&&origin.sourceSeconds()+1e-8>=removed.get("serverTick").getAsDouble()/20.){
                active.bladeAttachedDrawsAfterRemoval++;if(!active.failures.contains("blade_attached_flight_draw_after_actual_REMOVED"))active.failures.add("blade_attached_flight_draw_after_actual_REMOVED");
            }
        }
        if(first&&active.rasterJoins.size()<320){var row=new JsonObject();row.add("cast",JSON.toJsonTree(origin.cast()));row.addProperty("source_work",origin.work());row.addProperty("projectile",origin.projectile());row.addProperty("material",material);row.addProperty("source_pass",origin.sourcePass());row.addProperty("frame",geometryFrame);row.addProperty("vertices",count);row.addProperty("instances",instances);row.addProperty("geometry_object_identity",System.identityHashCode(geometry));if(origin.attack()!=0)row.addProperty("source_attack",origin.attack());active.rasterJoins.add(row);}
        if((active.inventory==375052468L||active.inventory==375052469L)&&origin.work().startsWith("80C38C62:")){
            boolean joined=active.actionPackets.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(p->p.get("action").getAsInt()==144&&p.get("instance").getAsLong()==origin.cast().cast());
            if(active.goldenStartupKeys.add(origin.work())&&active.goldenStartupDraws.size()<32){var row=new JsonObject();row.add("cast",JSON.toJsonTree(origin.cast()));row.addProperty("source_work",origin.work());row.addProperty("actual_source_material",material);row.addProperty("frame",geometryFrame);row.addProperty("vertices",count);row.addProperty("instances",instances);row.addProperty("accepted144_joined",joined);active.goldenStartupDraws.add(row);}
            if(joined&&(origin.work().startsWith("80C38C62:9:")||origin.work().startsWith("80C38C62:11:"))){active.goldenStartupFrame=geometryFrame;active.goldenStartupWork=origin.work();}
        }
        if(active.inventory==2274196886L&&origin.work().endsWith(":80C35D10")&&origin.parentInput()!=null&&Set.of(7,8).contains(origin.sourcePass())){
            String key=origin.cast()+"/"+origin.projectile()+"/"+Float.floatToRawIntBits(origin.parentInput());
            if(active.daybreakDrawKeys.add(key)&&active.daybreakParentDraws.size()<32){var row=new JsonObject();row.add("cast",JSON.toJsonTree(origin.cast()));row.addProperty("projectile",origin.projectile());row.addProperty("source_work",origin.work());row.addProperty("frame",geometryFrame);row.addProperty("material",material);row.addProperty("actual_collected_FF04497C",origin.parentInput());row.addProperty("vertices",count);row.addProperty("instances",instances);row.addProperty("source_pass",origin.sourcePass());active.daybreakParentDraws.add(row);}
        }
    }
    /** R31 already captured the required D40D values. Keep the installed test
     * mixin entry compatible without further GPU readback or probe frames. */
    public static void mrtBeforeDraw(String material,Object outputTarget,Map<String,float[]> scalars,Map<String,Object> resources){}
    private static void bladeTail(Run run,Object entry){
        Object particle=field(entry,"source");String cpu=String.valueOf(((Map<?,?>)read(particle,"slots")).get(0));
        int scope=number(field(field(entry,"owner"),"phase"),"scope").intValue();
        if(!run.bladeTailCpus.add(cpu+"/"+scope))return;
        byte[] raw=(byte[])read(field(entry,"cpuSource"),"originalSource");
        float seconds=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).getFloat(0x128);
        int definitionFlags=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).getInt(0x44);
        boolean attached=(definitionFlags&1)!=0,ownerBoundFlight=scope==1&&attached;long ticks=NativeSolarGrenadePhaseClock.toSourceTicks(seconds);if(!ownerBoundFlight)run.bladeTailTicks=Math.max(run.bladeTailTicks,ticks);
        var row=new JsonObject();row.addProperty("particle",String.valueOf(read(particle,"tag")));row.addProperty("cpu",cpu);
        row.addProperty("source_offset",0x128);row.addProperty("original_f32_bits",Integer.toUnsignedString(Float.floatToRawIntBits(seconds),16));
        row.addProperty("seconds",seconds);row.addProperty("original_source_ticks",ticks);row.addProperty("definition_flags44",Integer.toUnsignedString(definitionFlags,16));row.addProperty("mc_phase_scope",scope);row.addProperty("released_by_flight_owner_destructor28",ownerBoundFlight);run.bladeTailSources.add(row);
    }
    private static JsonObject bladePacket(Run run,CastId cast,int projectile,int ordinal,int phase){
        for(var value:run.packets){var p=value.getAsJsonObject();if("BladeBarrageFxPacket".equals(p.get("transport").getAsString())&&p.get("owner").getAsInt()==cast.owner()&&p.get("cast").getAsLong()==cast.cast()&&p.get("projectile").getAsInt()==projectile&&p.get("ordinal").getAsInt()==ordinal&&p.get("phase").getAsInt()==phase)return p;}return null;
    }
    /** Observe already-completed carrier removal and the real source allocations.
     * No source advancement, placement refresh, or substituted terminal time. */
    private static void bladeOwnerRetirement(Run run,Collection<Object> casts,long frame){
        for(Object cast:casts){var identity=id(read(cast,"identity"));double now=number(cast,"simulationTime").doubleValue();
            for(Object phase:collection(field(cast,"phases"))){if(number(phase,"scope").intValue()!=1)continue;
                int ordinal=number(phase,"ordinal").intValue(),projectile=number(phase,"projectileId").intValue();var removed=bladePacket(run,identity,projectile,ordinal,3);
                if(removed==null||now+1e-8<removed.get("serverTick").getAsDouble()/20.)continue;
                boolean destroyed=Boolean.TRUE.equals(field(phase,"destroyed"));int attached=0,free=0,stillBound=0,emitting=0,placed=0;
                for(Object entry:values(field(read(cast,"batch"),"entries")))if(field(field(entry,"owner"),"phase")==phase){Object effect=field(entry,"effect");
                    if((number(effect,"definitionFlags44").intValue()&1)!=0)attached++;else free++;
                    if(number(effect,"attachment48").intValue()!=-1)stillBound++;if((number(effect,"flagsAC").intValue()&1)!=0)emitting++;if(!collection(field(entry,"poses")).isEmpty())placed++;
                }
                String key=identity.cast()+"/"+projectile+"/"+ordinal;
                if(!destroyed||attached!=0||stillBound!=0||placed!=0){String failure="blade_actual_REMOVED_did_not_destroy_exact_flight_source:"+key;if(!run.failures.contains(failure))run.failures.add(failure);}
                if(destroyed&&attached==0&&stillBound==0&&placed==0&&run.bladeDestroyedFlights.add(key)){
                    var row=new JsonObject();row.add("paid_cast",JSON.toJsonTree(identity));row.addProperty("ordinal",ordinal);row.addProperty("projectile",projectile);row.addProperty("frame",frame);row.addProperty("actual_source_seconds",now);row.addProperty("actual_removed_server_tick",removed.get("serverTick").getAsLong());row.addProperty("registry28_destroyed",true);row.addProperty("attached_source_entries_remaining",attached);row.addProperty("raw_emission_bit_entries_remaining",emitting);row.addProperty("current_attachment_pose_entries_remaining",placed);row.addProperty("emission_field_scope","Raw child flags are preserved as evidence. MC stopMcWork currently clears its independent collector entries; native linked child flags alone do not establish live emission after detach.");row.addProperty("entries_still_bound_to_destroyed_actor",stillBound);row.addProperty("independent_free_source_tails_remaining",free);run.bladeOwnerRetirements.add(row);
                }
            }
        }
    }
    private static boolean bladeReleaseProofsComplete(Run run){
        boolean any=false;for(var value:run.packets){var packet=value.getAsJsonObject();if("BladeBarrageFxPacket".equals(packet.get("transport").getAsString())&&packet.get("phase").getAsInt()==1){any=true;String key=packet.get("cast").getAsLong()+"/"+packet.get("projectile").getAsInt()+"/"+packet.get("ordinal").getAsInt();if(!run.bladeDestroyedFlights.contains(key)&&!run.bladeSuppressedFlights.contains(key))return false;}}return any;
    }
    private static JsonObject bladeFlightContinuity(Run run,CastId cast,int projectile){
        var ticks=run.bladeFlightTicks.asList().stream().map(JsonElement::getAsJsonObject).filter(row->row.get("owner").getAsInt()==cast.owner()&&row.get("cast").getAsLong()==cast.cast()&&row.get("projectile").getAsInt()==projectile).sorted(Comparator.comparingLong(row->row.get("serverTick").getAsLong())).toList();
        boolean continuous=ticks.size()>=2,identities=true,boundary=false;int breaks=0;
        for(int i=0;i<ticks.size();i++){var tick=ticks.get(i);identities&=tick.get("sourceMapIdentityMatches").getAsBoolean()&&tick.get("exactOwnedTickets").getAsInt()==1;
            boundary|=Math.abs(tick.get("chunkX").getAsInt())>=5&&tick.get("positionEntityTicking").getAsBoolean()&&tick.get("distanceManagerEntityTicking").getAsBoolean();
            if(i>0){var before=ticks.get(i-1);long world=tick.get("serverTick").getAsLong()-before.get("serverTick").getAsLong(),age=tick.get("actualAge").getAsInt()-before.get("actualAge").getAsInt();if(world!=age){continuous=false;breaks++;}}
        }
        var row=new JsonObject();row.addProperty("actual_server_tick_samples",ticks.size());row.addProperty("actual_entity_age_advances_with_each_world_tick",continuous);row.addProperty("age_world_tick_discontinuities",breaks);row.addProperty("each_sample_exact_flight_map_and_single_owned_ticket",identities&&!ticks.isEmpty());row.addProperty("actual_chunk_absX_at_least5_seen_entity_ticking",boundary);return row;
    }
    private static JsonArray bladeNaturalExpiries(Run run){
        var result=new JsonArray();var profile=Objects.requireNonNull(com.atlanticpho.destiny2mod.ability.NativeSuperGameplay.profile(375052471L));
        for(var value:run.packets){var release=value.getAsJsonObject();if(!"BladeBarrageFxPacket".equals(release.get("transport").getAsString())||release.get("phase").getAsInt()!=1)continue;
            var cast=new CastId(release.get("owner").getAsInt(),release.get("cast").getAsLong());int ordinal=release.get("ordinal").getAsInt(),projectile=release.get("projectile").getAsInt();
            var removed=bladePacket(run,cast,projectile,ordinal,3);if(removed==null||bladePacket(run,cast,projectile,ordinal,2)!=null)continue;
            long elapsed=removed.get("serverTick").getAsLong()-release.get("serverTick").getAsLong();
            var row=new JsonObject();row.add("paid_cast",JSON.toJsonTree(cast));row.addProperty("ordinal",ordinal);row.addProperty("projectile",projectile);row.addProperty("release_server_tick",release.get("serverTick").getAsLong());row.addProperty("removed_server_tick",removed.get("serverTick").getAsLong());row.addProperty("actual_flight_ticks",elapsed);row.addProperty("current_MC_profile_flightTicks",profile.flightTicks());row.addProperty("no_actual_CONTACT_packet",true);row.addProperty("world_tick_interval_matches_profile",elapsed==profile.flightTicks());var witness=bladeServerRemoval(run,cast,projectile);boolean actualExpiry=witness!=null&&witness.get("serverTick").getAsLong()==removed.get("serverTick").getAsLong()&&witness.get("actualAge").getAsInt()==witness.get("payloadFlightTicks").getAsInt()&&witness.get("payloadFlightTicks").getAsInt()==profile.flightTicks()&&witness.get("payloadFuseTicks").getAsInt()==0&&witness.get("armed").getAsBoolean()&&!witness.get("resting").getAsBoolean()&&witness.getAsJsonArray("actualCallSites").asList().stream().anyMatch(call->call.getAsString().equals("com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity#tick"))&&witness.getAsJsonArray("actualCallSites").asList().stream().noneMatch(call->call.getAsString().equals("com.atlanticpho.destiny2mod.ability.NativeSuperGameplay#remove"));var continuity=bladeFlightContinuity(run,cast,projectile);actualExpiry&=witness!=null&&!witness.get("exactFlightStillTracked").getAsBoolean()&&witness.get("exactOwnedTicketsAfterRemoval").getAsInt()==0&&continuity.get("actual_entity_age_advances_with_each_world_tick").getAsBoolean()&&continuity.get("each_sample_exact_flight_map_and_single_owned_ticket").getAsBoolean();row.add("actual_server_flight_tick_continuity",continuity);row.addProperty("actual_entity_age_and_remove_writer_prove_flight_expiry",actualExpiry);if(witness!=null)row.add("actual_server_remove_RETURN_witness",witness);row.addProperty("native_flight_time_recovered",false);result.add(row);
        }return result;
    }
    private record BladeServerRemoval(int owner,long cast,int projectile,long serverTick,long birthTick,int actualAge,int payloadFlightTicks,int payloadFuseTicks,boolean armed,boolean resting,boolean hasChunk,boolean positionEntityTicking,boolean distanceManagerEntityTicking,int entityTickCount,int chunkX,int chunkZ,double x,double y,double z,int trackedFlightsAfterRemoval,boolean exactFlightStillTracked,int exactOwnedTicketsAfterRemoval,List<String> actualCallSites){}
    private static final java.util.concurrent.ConcurrentLinkedQueue<BladeServerRemoval> BLADE_REMOVALS=new java.util.concurrent.ConcurrentLinkedQueue<>();
    private record BladeTickets(int flights,boolean exactTracked,int exactOwnedTickets){}
    private record BladeFlightTick(int owner,long cast,int projectile,long serverTick,int actualAge,int chunkX,int chunkZ,boolean positionEntityTicking,boolean distanceManagerEntityTicking,int exactOwnedTickets,boolean sourceMapIdentityMatches){}
    private static final java.util.concurrent.ConcurrentLinkedQueue<BladeFlightTick> BLADE_FLIGHT_TICKS=new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static Class<?> bladeFlightType(){try{return Class.forName("com.atlanticpho.destiny2mod.ability.NativeBladeBarrageFlight");}catch(ClassNotFoundException error){throw new IllegalStateException("Actual Blade carrier ticking adapter missing",error);}}
    private static BladeTickets bladeTickets(com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity projectile){
        Object flightsRaw=field(bladeFlightType(),"FLIGHTS"),type=field(bladeFlightType(),"TICKET");
        if(!(flightsRaw instanceof Map<?,?> flights)||type==null||!(projectile.level() instanceof net.minecraft.server.level.ServerLevel world))throw new IllegalStateException("Actual Blade flight ownership unavailable");
        Object raw=field(world.getChunkSource().chunkMap.getDistanceManager(),"tickets");if(!(raw instanceof Map<?,?> tickets))throw new IllegalStateException("Actual DistanceManager ticket table unavailable");int count=0;
        for(Object set:tickets.values())if(set instanceof Iterable<?> values)for(Object ticket:values)if(read(ticket,"getType")==type&&projectile.getUUID().equals(field(ticket,"key")))count++;
        return new BladeTickets(flights.size(),flights.containsKey(projectile),count);
    }
    /** Actual RETURN of the adapter's ServerTick.Pre renewal. All values are
     * read on the owning server thread; no entity tick or ticket mutation. */
    public static void bladeFlightTickReturned(){
        Object raw=field(bladeFlightType(),"FLIGHTS");if(!(raw instanceof Map<?,?> flights))throw new IllegalStateException("Actual Blade flight map missing");
        for(var entry:flights.entrySet())if(entry.getKey() instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity projectile&&projectile.level() instanceof net.minecraft.server.level.ServerLevel world){
            var owner=projectile.getOwner();var chunk=projectile.chunkPosition();var tickets=bladeTickets(projectile);Object flight=entry.getValue();
            BLADE_FLIGHT_TICKS.add(new BladeFlightTick(owner==null?-1:owner.getId(),projectile.castIdentity(),projectile.getId(),world.getGameTime(),number(projectile,"age").intValue(),chunk.x,chunk.z,world.isPositionEntityTicking(projectile.blockPosition()),world.getChunkSource().chunkMap.getDistanceManager().inEntityTickingRange(chunk.toLong()),tickets.exactOwnedTickets(),field(flight,"projectile")==projectile&&field(flight,"level")==world&&projectile.getUUID().equals(field(flight,"uuid"))));
        }
    }

    /** Actual RETURN of the production server REMOVED publisher. Raw carrier
     * fields and caller stack distinguish entity-age expiry from cast cleanup. */
    public static void bladeCarrierRemoved(com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity projectile){
        if(projectile.inventoryHash()!=375052471L||!(projectile.level() instanceof net.minecraft.server.level.ServerLevel world))return;
        var payload=projectile.payload();var owner=projectile.getOwner();var pos=projectile.position();var chunk=projectile.chunkPosition();var tickets=bladeTickets(projectile);
        var calls=StackWalker.getInstance().walk(stream->stream.filter(frame->Set.of("com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity","com.atlanticpho.destiny2mod.ability.NativeSuperGameplay","com.atlanticpho.destiny2mod.ability.NativeBladeBarrageEvents").contains(frame.getClassName())).limit(12).map(frame->frame.getClassName()+"#"+frame.getMethodName()).toList());
        BLADE_REMOVALS.add(new BladeServerRemoval(owner==null?-1:owner.getId(),projectile.castIdentity(),projectile.getId(),world.getGameTime(),projectile.birthGameTime(),number(projectile,"age").intValue(),payload==null?-1:payload.lifetimeTicks(),payload==null?-1:payload.fuseTicks(),Boolean.TRUE.equals(field(projectile,"armed")),projectile.isResting(),world.hasChunkAt(projectile.blockPosition()),world.isPositionEntityTicking(projectile.blockPosition()),world.getChunkSource().chunkMap.getDistanceManager().inEntityTickingRange(chunk.toLong()),projectile.tickCount,chunk.x,chunk.z,pos.x,pos.y,pos.z,tickets.flights(),tickets.exactTracked(),tickets.exactOwnedTickets(),calls));
    }
    private static void bladeServerRemovals(){
        // A synchronous spawn/contact can precede CAST delivery to the client.
        // Retain the actual immutable server witness until that identity joins.
        int tickCount=BLADE_FLIGHT_TICKS.size();for(int i=0;i<tickCount;i++){var actual=BLADE_FLIGHT_TICKS.poll();if(actual==null)break;boolean joined=false;
            for(var run:RUNS.values())if(run.inventory==375052471L&&run.parents.contains(actual.cast())){String key=actual.cast()+"/"+actual.projectile()+"/"+actual.serverTick();if(run.bladeFlightTickKeys.add(key))run.bladeFlightTicks.add(JSON.toJsonTree(actual));joined=true;break;}
            if(!joined)BLADE_FLIGHT_TICKS.add(actual);
        }
        int removalCount=BLADE_REMOVALS.size();for(int i=0;i<removalCount;i++){var actual=BLADE_REMOVALS.poll();if(actual==null)break;boolean joined=false;
            for(var run:RUNS.values())if(run.inventory==375052471L&&run.parents.contains(actual.cast())){String key=actual.cast()+"/"+actual.projectile();if(run.bladeServerRemovalKeys.add(key))run.bladeServerRemovals.add(JSON.toJsonTree(actual));joined=true;break;}
            if(!joined)BLADE_REMOVALS.add(actual);
        }
    }
    private static JsonObject bladeServerRemoval(Run run,CastId cast,int projectile){for(var value:run.bladeServerRemovals){var row=value.getAsJsonObject();if(row.get("owner").getAsInt()==cast.owner()&&row.get("cast").getAsLong()==cast.cast()&&row.get("projectile").getAsInt()==projectile)return row;}return null;}
    /** Actual RETURN of Cast.released, including a terminal received before its
     * first rendered source frame. Suppression never invents a destroyed Phase. */
    public static void bladeReleaseReturned(Object cast,com.atlanticpho.destiny2mod.network.BladeBarrageFxPacket release){
        if(!enabled||active==null||active.finished||active.inventory!=375052471L||Minecraft.getInstance().player==null||release.owner()!=Minecraft.getInstance().player.getId())return;
        var identity=id(read(cast,"identity"));if(identity.owner()!=release.owner()||identity.cast()!=release.cast())return;
        double now=number(cast,"simulationTime").doubleValue();Object packets=staticField("NativeBladeBarrageFxPresentation","PACKETS");Object events=packets instanceof Map<?,?> map?map.get(field(cast,"id")):null;
        Object terminal=events instanceof Map<?,?> map?map.get((3L<<32)|Integer.toUnsignedLong(release.ordinal())):null;
        boolean due=terminal instanceof com.atlanticpho.destiny2mod.network.BladeBarrageFxPacket removed&&removed.projectile()==release.projectile()&&removed.serverTick()>=release.serverTick()&&removed.serverTick()/20.<=now+1e-8;
        int phases=0,entries=0;for(Object phase:collection(field(cast,"phases")))if(number(phase,"scope").intValue()==1&&number(phase,"ordinal").intValue()==release.ordinal()&&number(phase,"projectileId").intValue()==release.projectile())phases++;
        for(Object entry:values(field(read(cast,"batch"),"entries"))){Object phase=field(field(entry,"owner"),"phase");if(number(phase,"scope").intValue()==1&&number(phase,"ordinal").intValue()==release.ordinal()&&number(phase,"projectileId").intValue()==release.projectile())entries++;}
        String key=release.cast()+"/"+release.projectile()+"/"+release.ordinal();boolean suppressed=due&&phases==0&&entries==0;
        if(active.bladeReleaseReturnKeys.add(key)){var row=new JsonObject();row.add("paid_cast",JSON.toJsonTree(identity));row.addProperty("projectile",release.projectile());row.addProperty("ordinal",release.ordinal());row.addProperty("actual_source_seconds",now);row.addProperty("release_server_tick",release.serverTick());row.addProperty("phase_count_after_actual_release_RETURN",phases);row.addProperty("source_entry_count_after_actual_release_RETURN",entries);row.addProperty("cached_same_carrier_REMOVED_already_due",due);row.addProperty("source_head_never_created_for_retired_carrier",suppressed);if(terminal instanceof com.atlanticpho.destiny2mod.network.BladeBarrageFxPacket removed)row.addProperty("actual_cached_removed_server_tick",removed.serverTick());active.bladeReleaseReturns.add(row);}
        if(suppressed)active.bladeSuppressedFlights.add(key);
        else if(phases!=1){String failure="blade_release_return_without_exact_phase_or_proven_terminal_suppression:"+key;if(!active.failures.contains(failure))active.failures.add(failure);}
    }
    private record BladeBudget(boolean allRemoved,long lastRemoved,long carrierDeadline,long tailDeadline,long watchdogDeadline){}
    private static long bladeSourceTick(long serverTick){return NativeSolarGrenadePhaseClock.toSourceTicks((float)(serverTick/20.));}
    private static BladeBudget bladeBudget(Run run){
        var releases=new HashSet<String>();var removed=new HashSet<String>();long last=-1,deadline=-1;
        for(var value:run.packets){var packet=value.getAsJsonObject();if(!"BladeBarrageFxPacket".equals(packet.get("transport").getAsString()))continue;
            deadline=Math.max(deadline,packet.get("deadline").getAsLong());int phase=packet.get("phase").getAsInt();
            String key=packet.get("cast").getAsString()+"/"+packet.get("projectile").getAsString()+"/"+packet.get("ordinal").getAsString();
            if(phase==1)releases.add(key);if(phase==3){removed.add(key);last=Math.max(last,packet.get("serverTick").getAsLong());}
        }
        long tail=last>=0?bladeSourceTick(last)+run.bladeTailTicks:0;
        return new BladeBudget(!releases.isEmpty()&&removed.containsAll(releases),last,deadline,
            Math.max(tail,run.bladeStoppedDeadline),deadline>=0?Math.max(bladeSourceTick(deadline)+run.bladeTailTicks,run.bladeStoppedDeadline):0);
    }
    /** The successful end requires actual quiet render frames. The failure
     * watchdog derives from received carrier deadlines plus original CPU128;
     * it cannot cut a live tail at an unrelated fixture age. */
    public static boolean finishReady(String name,long now,long began,int authoredTicks,boolean normalDue){
        var run=RUNS.get(name);
        if(run==null)return normalDue;
        if(!enabled||run.inventory!=375052471L)return normalDue&&(!enabled||clean(name)||now-began>=authoredTicks+80);
        var budget=bladeBudget(run);
        if(run.bladeTailTicks<=0||budget.carrierDeadline()<0)return normalDue&&(clean(name)||now-began>=authoredTicks+80);
        long sourceNow=bladeSourceTick(run.bladeServerTick);
        if(budget.allRemoved()&&sourceNow>=budget.tailDeadline()&&run.cleanFrames>=QUIET_FRAMES)return true;
        if(sourceNow>=budget.watchdogDeadline()&&run.bladeWatchdogDeadline==budget.watchdogDeadline()&&run.bladeWatchdogFrames>=QUIET_FRAMES)return true;
        // If rendered observations stop, retain a finite failure bound. These
        // three server ticks are the observation watchdog, never a success or
        // a substitute for the three actual quiet frames above.
        long watchdogTick=(long)Math.ceil(budget.watchdogDeadline()*20./NativeSolarGrenadePhaseClock.SOURCE_UNITS_TO_TICKS);
        return run.bladeServerTick>=watchdogTick+QUIET_FRAMES;
    }
    private static List<JsonObject> wellPackets(Run run,int phase){return run.packets.asList().stream().map(JsonElement::getAsJsonObject).filter(p->"WellOfRadianceFxPacket".equals(p.get("transport").getAsString())&&p.get("phase").getAsInt()==phase).toList();}
    private static boolean sameWellParent(JsonObject first,JsonObject second){return first.get("owner").getAsInt()==second.get("owner").getAsInt()&&first.get("cast").getAsLong()==second.get("cast").getAsLong();}
    private static void wellSnapshot(Run run,Map<CastId,Object> starts,Map<CastId,Object> fields,long frame){
        for(var entry:starts.entrySet()){
            Object cast=entry.getValue(),phase=field(cast,"phase"),timeline=field(phase,"timeline"),owner=field(timeline,"owner");
            var started=collection(field(phase,"started"));Object callbacks=field(phase,"callbacks");
            if(started.containsAll(Set.of(20,21,22,23,24))&&callbacks instanceof Map<?,?> map&&map.keySet().containsAll(Set.of(20,21,22,23,24)))run.wellCoreStartedParents.add(entry.getKey().cast());
            Object works=field(owner,"workState"),groups=field(owner,"groupState");
            if(!(works instanceof Object[] workStates)||workStates.length<=19||!(groups instanceof Object[] groupStates)||groupStates.length<=10){if(!run.failures.contains("well_bdca_actual_timeline_state_unavailable"))run.failures.add("well_bdca_actual_timeline_state_unavailable");continue;}
            int wait=number(workStates[19],"clockState").intValue(),next=number(groupStates[10],"clockState").intValue();
            String key=entry.getKey()+"/"+started+"/"+wait+"/"+next;
            if(run.wellSnapshotKeys.add(key)&&run.wellSnapshots.size()<64){var row=new JsonObject();row.add("paid_identity",JSON.toJsonTree(entry.getKey()));row.addProperty("frame",frame);row.addProperty("actual_source_seconds",number(cast,"simulationTime").doubleValue());row.add("started_work4",JSON.toJsonTree(started));row.add("actual_callback_keys",JSON.toJsonTree(callbacks instanceof Map<?,?> map?map.keySet():Set.of()));row.addProperty("work19_clock_state",wait);row.addProperty("work19_remaining_source_ticks",number(workStates[19],"remainingTicks").longValue());row.addProperty("group9_clock_state",number(groupStates[9],"clockState").intValue());row.addProperty("group10_clock_state",next);row.addProperty("timeline_active",Boolean.TRUE.equals(read(timeline,"active")));run.wellSnapshots.add(row);}
        }
        for(var deploy:wellPackets(run,1)){
            var fieldId=new CastId(deploy.get("owner").getAsInt(),deploy.get("fieldEvent").getAsLong());
            if(fields.containsKey(fieldId)&&wellPackets(run,0).stream().anyMatch(start->sameWellParent(start,deploy)))run.wellDeployJoinedParents.add(deploy.get("cast").getAsLong());
        }
        Object accepted=staticField("NativeWellOfRadianceParticles","ACCEPTED");
        if(accepted instanceof Map<?,?> map)for(var entry:map.entrySet()){var identity=id(entry.getKey());if(identity.owner()!=Minecraft.getInstance().player.getId())continue;if(Boolean.TRUE.equals(field(entry.getValue(),"drained"))&&!Boolean.TRUE.equals(field(entry.getValue(),"stopped")))run.wellNaturalTailParents.add(identity.cast());}
    }
    public static void frame(){
        GoldenActivationAuxiliaryObserver.frame();
        bladeServerRemovals();
        if(!enabled||active==null||active.finished)return;var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)return;long frame=GuardianPoseSockets.frame();if(active.lastFrame==frame)return;active.lastFrame=frame;
        var owned=new LinkedHashMap<CastId,Object>();var wellStarts=new LinkedHashMap<CastId,Object>();var wellFields=new LinkedHashMap<CastId,Object>();
        for(String name:READERS)if(ownsReader(name,active.inventory))for(Object value:values(staticField(name,"CASTS"))){var identity=id(read(value,"identity"));if(identity.owner()==mc.player.getId()){active.ids.add(identity);owned.put(identity,value);if(active.inventory==2274196887L)wellFields.put(identity,value);}}
        if(active.inventory==DaybreakFxPacket.INVENTORY)for(var cast:owned.entrySet()){
            long paid=cast.getKey().cast();
            if(daybreakPacket(active,paid,-1,DaybreakFxPacket.ACTIVATION)==null)continue;
            for(Object phase:collection(field(cast.getValue(),"phases")))if(number(phase,"sequence").intValue()==0x80C348B1){
                if(field(phase,"bodyMaterials") instanceof Map<?,?> bodies)for(Object index:bodies.keySet())
                    active.activationCallbacks.computeIfAbsent(paid,k->new LinkedHashSet<>()).add(((Number)index).intValue());
                if(field(phase,"callbacks") instanceof Map<?,?> callbacks)for(Object index:callbacks.keySet())
                    active.activationCallbacks.computeIfAbsent(paid,k->new LinkedHashSet<>()).add(((Number)index).intValue());
            }
        }
        audioSnapshot(active,owned.values(),false);
        if(maulSustain(active))maulSustainSnapshot(active,owned.values(),frame);
        if(active.name.equals("titan_maul_source_audio")){
            for(Object packets:values(staticField("NativeBurningMaulPresentation","WAVES")))for(Object packet:collection(packets))
                if(packet instanceof BurningMaulWavePacket wave && wave.ownerId()==mc.player.getId()
                        && wave.stage()!=BurningMaulWavePacket.MOVE)active.maulWaveEvents.add(wave);
        }
        if(active.inventory==2274196887L){for(Object value:values(staticField("NativeWellOfRadianceParticles","STARTS"))){var identity=id(read(value,"identity"));if(identity.owner()==mc.player.getId()){active.ids.add(identity);owned.put(identity,value);wellStarts.put(identity,value);}}wellSnapshot(active,wellStarts,wellFields,frame);}
        if(active.inventory==375052471L){
            bladeOwnerRetirement(active,owned.values(),frame);
            for(Object cast:owned.values())for(Object entry:values(field(read(cast,"batch"),"entries"))){
                Object phase=field(field(entry,"owner"),"phase"),effect=field(entry,"effect");
                byte[] raw=(byte[])read(field(entry,"cpuSource"),"originalSource");int category=Byte.toUnsignedInt(raw[0x14E]);
                if(category==12||category==15||category==17)continue;bladeTail(active,entry);
                boolean ownerBoundFlight=number(phase,"scope").intValue()==1&&(number(effect,"definitionFlags44").intValue()&1)!=0;
                if((number(effect,"flagsAC").intValue()&1)==0&&!ownerBoundFlight)active.bladeStoppedDeadline=Math.max(active.bladeStoppedDeadline,number(effect,"restartClock80").longValue());
            }
            var budget=bladeBudget(active);
            if(active.bladeWatchdogDeadline!=budget.watchdogDeadline()){active.bladeWatchdogDeadline=budget.watchdogDeadline();active.bladeWatchdogFrame=-1;active.bladeWatchdogFrames=0;}
            if(budget.watchdogDeadline()>0&&active.bladeServerTick>=0&&bladeSourceTick(active.bladeServerTick)>=budget.watchdogDeadline()&&active.bladeWatchdogFrame!=frame){active.bladeWatchdogFrame=frame;active.bladeWatchdogFrames++;}
        }
        if(active.inventory==375052468L||active.inventory==375052469L)for(var draw:NativeHunterGoldenHeldSource.diagnosticDraws())
            if(draw.owner()==mc.player.getId()&&draw.frame()==frame&&draw.parts()>0&&active.parents.contains(draw.castId())){
                active.heldPhases.add(draw.phase());if(active.heldKeys.add(draw.firstPerson()+"/"+draw.phase()+"/"+draw.sourceClip())&&active.heldDraws.size()<100)active.heldDraws.add(JSON.toJsonTree(draw));
            }
        int draws=0;var receiptRows=new JsonArray();var completed=staticRead("NativeSolarFrameReceipt","latest");
        boolean currentFrame=completed!=null&&number(completed,"gameTick").longValue()==mc.level.getGameTime();
        for(Object receipt:collection(staticRead("NativeSolarMcRenderer","particleReceipts")))if(currentFrame&&number(receipt,"frameSerial").longValue()==number(completed,"serial").longValue()&&active.ids.contains(id(read(receipt,"cast")))){
            draws+=number(receipt,"rasterDraws").intValue();for(Object tag:collection(read(receipt,"rasterTags")))active.materials.add(String.valueOf(tag));if(receiptRows.size()<12)receiptRows.add(JSON.toJsonTree(receipt));
        }
        draws=geometryFrame==frame&&currentFrame?displaySubmissions:0;
        var submissions=collection(read(completed,"submissions"));
        boolean wellModel=currentFrame&&submissions.stream().anyMatch(s->"Raster".equals(read(s,"stage"))&&"80C34CDD".equals(read(s,"material"))&&number(s,"elements").longValue()>0);
        boolean songPrimary=false;
        if(active.inventory==2274196884L&&currentFrame)for(var row:owned.entrySet()){
            Object primary=field(row.getValue(),"primary");
            if(!Boolean.TRUE.equals(field(primary,"materialActive"))||!Boolean.FALSE.equals(field(primary,"stopped")))continue;
            boolean accepted=active.packets.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(p->p.get("transport").getAsString().equals("SongOfFlameFxPacket")&&p.get("phase").getAsInt()==5&&p.get("cast").getAsLong()==row.getKey().cast());
            var submits=submissions.stream().filter(s->"80C301C6".equals(read(s,"material"))&&"Raster".equals(read(s,"stage"))&&number(s,"elements").longValue()>0&&String.valueOf(read(s,"domain")).startsWith("song_primary_")).toList();
            if(accepted&&!submits.isEmpty()){
                songPrimary=true;
                if(active.songPrimaryDraws.size()<32){var source=new JsonObject();source.addProperty("frame",frame);source.addProperty("paid_parent",row.getKey().cast());source.addProperty("source_actor","80C301CE");source.addProperty("source_sequence","80C34B0F");source.addProperty("actual_remaining_source_ticks",((Number)field(primary,"remaining")).longValue());source.add("original_80BA7B45",JSON.toJsonTree(field(field(primary,"local"),"value")));source.add("actual_stage7_submissions",JSON.toJsonTree(submits));active.songPrimaryDraws.add(source);}
            }
        }
        if(draws>0){active.sourceFrames++;if(active.firstSourceTick<0)active.firstSourceTick=mc.level.getGameTime();}
        boolean live=!owned.isEmpty(); // A retained actor may still own light/screen or timeline tails after its last particle.
        boolean fieldLive=active.inventory==2274196887L&&!wellFields.isEmpty()&&!collection(staticRead("NativeWellOfRadiancePresentation","liveFields")).isEmpty();
        if(fieldLive&&active.sourceFrames>0){active.wellSustainFrames++;for(Object cast:wellFields.values()){Object timeline=field(field(cast,"phase"),"timeline");if(Boolean.FALSE.equals(read(timeline,"active")))active.wellLandingCompleted=true;}}
        if(active.sourceFrames>0&&!live&&!fieldLive&&active.sourceAudioIdle&&NativeRoamingSuperClient.state(mc.player)==null&&GuardianActionClient.actionKind(mc.player)==0)active.cleanFrames++;else active.cleanFrames=0;
        if(active.frames.size()<320&&active.lastRowTick!=mc.level.getGameTime()&&(draws>0||active.cleanFrames>0||fieldLive||songPrimary)){active.lastRowTick=mc.level.getGameTime();var row=new JsonObject();row.addProperty("frame",frame);row.addProperty("tick",mc.level.getGameTime());row.addProperty("camera",mc.options.getCameraType().name());row.addProperty("actual_source_draws",draws);row.addProperty("song_primary_original_stage7_draw",songPrimary);row.addProperty("placed_source_model",wellModel);row.addProperty("field_start_still_live",fieldLive);row.addProperty("original_landing_timeline_completed",active.wellLandingCompleted);row.addProperty("quiet_frames",active.cleanFrames);row.add("receipts",receiptRows);active.frames.add(row);}
        if((draws>0&&(active.inventory!=2274196887L||wellModel&&fieldLive))||active.inventory==375052471L&&active.cleanFrames>=QUIET_FRAMES)capture(mc,frame);
        if(active.lastWriteTick<0||mc.level.getGameTime()-active.lastWriteTick>=10){active.lastWriteTick=mc.level.getGameTime();persist();}
    }
    private static void maulSustainSnapshot(Run run,Collection<Object> casts,long frame){
        run.maulSustainActors.addAll(casts);long tick=Minecraft.getInstance().level.getGameTime();
        boolean due=run.maulSustainSampleTick<0||tick-run.maulSustainSampleTick>=10;
        for(Object cast:run.maulSustainActors){int mode=number(cast,"mode6F0").intValue();boolean changed=mode==2&&!run.maulMode2||mode==0&&!run.maulMode0;
            run.maulMode2|=mode==2;run.maulMode0|=mode==0;boolean drained=Boolean.TRUE.equals(read(cast,"drained"));Object retired=staticField("NativeBurningMaulPresentation","RETIRED");Object retirement=retired instanceof Map<?,?> map?map.get(read(cast,"identity")):null;run.maulSustainDrained|=drained&&"source_tail_retired".equals(retirement);
            if((due||changed||drained)&&run.maulSustainStates.size()<64){var row=new JsonObject();row.add("paid_identity",JSON.toJsonTree(id(read(cast,"identity"))));row.addProperty("frame",frame);row.addProperty("tick",tick);row.addProperty("actual_source_seconds",number(cast,"simulationTime").doubleValue());row.addProperty("actual_signed_mode6F0",mode);row.addProperty("actual_paid_release_received",field(cast,"released")!=null);row.addProperty("actual_end_received",field(cast,"ended")!=null);row.addProperty("actual_all_sources_drained",drained);row.addProperty("actual_retirement_reason",String.valueOf(retirement));row.addProperty("actual_batch_empty",Boolean.TRUE.equals(read(read(cast,"batch"),"empty")));run.maulSustainStates.add(row);}
        }
        if(due)run.maulSustainSampleTick=tick;
    }
    /** Keep the completed submission list at the actual photograph request.
     * Earlier per-Work first sightings cannot identify a later white frame. */
    public static JsonObject completedFrameForPhoto(){
        var result=new JsonObject();var mc=Minecraft.getInstance();
        result.addProperty("actual_pose_frame",GuardianPoseSockets.frame());
        var completed=enabled?staticRead("NativeSolarFrameReceipt","latest"):null;
        boolean current=mc.level!=null&&completed!=null&&number(completed,"gameTick").longValue()==mc.level.getGameTime();
        result.addProperty("same_current_world_tick",current);
        if(current)result.add("actual_completed_renderer_frame",JSON.toJsonTree(completed));
        result.addProperty("observer_sampled_source_or_read_pixels",false);return result;
    }
    private static boolean ownsReader(String name,long inventory){return inventory==375052468L||inventory==375052469L?name.contains("Golden"):inventory==375052471L?name.contains("BladeBarrageFx"):inventory==2274196884L?name.contains("Song"):inventory==2274196886L?name.contains("DaybreakFx"):inventory==2747500760L?name.equals("NativeBurningMaulPresentation"):inventory==2747500761L?name.equals("NativeHammerOfSolPresentation"):name.contains("WellOfRadianceParticles")||name.equals("NativeWellBdcaScene");}
    private static GuardianSkillProjectileEntity liveDaybreakCarrier(Minecraft mc,DaybreakFxPacket release){
        var entity=mc.level.getEntity(release.projectile());
        return entity instanceof GuardianSkillProjectileEntity carrier&&!carrier.isRemoved()&&carrier.getOwner()==mc.player
                &&carrier.inventoryHash()==DaybreakFxPacket.INVENTORY&&carrier.castIdentity()==release.cast()?carrier:null;
    }
    /** Center the existing collision-clipped third-person side camera between subject and shot. */
    static boolean daybreakActivationFlareStarted(long paid){
        return active!=null&&active.inventory==DaybreakFxPacket.INVENTORY
            &&active.activationCallbacks.getOrDefault(paid,Set.of()).contains(25);
    }
    static boolean daybreakFlareColourSeen(long paid){
        return active!=null&&active.inventory==DaybreakFxPacket.INVENTORY&&active.daybreakFlarePositive.contains(paid);
    }
    public static Vec3 daybreakCameraFocus(Vec3 caster,float partial){
        if(!enabled||active==null||active.finished||active.inventory!=DaybreakFxPacket.INVENTORY||active.lastRelease==null||active.photos.size()>1)return caster;
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return caster;
        if(active.photoContact!=null)return caster.lerp(active.photoContact.point(),.65);
        var carrier=liveDaybreakCarrier(mc,active.photoRelease==null?active.lastRelease:active.photoRelease);
        return carrier==null?caster:caster.lerp(carrier.getPosition(partial),.65);
    }
    private static Vec3 daybreakScreenPoint(Vec3 world,Vec3 eye){
        var view=GuardianPoseSockets.currentWorldView();var projection=GuardianPoseSockets.currentWorldProjection();
        if(view.isEmpty()||projection.isEmpty())return null;
        Vec3 d=world.subtract(eye);
        var p=new org.joml.Vector4f((float)d.x,(float)d.y,(float)d.z,1).mul(view.get()).mul(projection.get());
        if(!p.isFinite()||p.w<=0||Math.abs(p.z)>p.w||Math.abs(p.x)>.9*p.w||Math.abs(p.y)>.9*p.w)return null;
        return new Vec3(p.x/p.w,p.y/p.w,p.z/p.w);
    }
    private static void capture(Minecraft mc,long frame){
        int limit=photoLimit(active.inventory);if(photos>=MAXIMUM_SCREENSHOTS||active.photos.size()>=limit)return;
        if(active.inventory==2274196886L){
            if(active.daybreakPhotoFrame!=frame)return;
            for(var draw:active.daybreakVisible.values()){
                var origin=draw.origin();
                boolean flight=origin.work().startsWith("80C35CE3:");
                var release=flight?active.lastRelease:active.photoRelease;
                if(release==null||origin.cast().cast()!=release.cast()||origin.projectile()!=release.projectile()||origin.sourcePoint()==null)continue;
                if(flight){
                    if(active.photoRelease!=null||liveDaybreakCarrier(mc,release)==null)continue;
                    // These original flight particles carry the two source meshes, also used by the compositor.
                    if(!Set.of("80C35CE3:2:-1:80C35CA9","80C35CE3:3:-1:80C35CB2","80C35CE3:10:-1:80C35CE0").contains(origin.work()))continue;
                    if(origin.sourcePoint().distanceTo(release.point())<mc.player.getBbHeight()*1.5)continue;
                    if(daybreakPacket(active,release.cast(),release.projectile(),DaybreakFxPacket.CONTACT)!=null)continue;
                }else if(active.photoContact==null||active.photos.size()>1)continue;
                var camera=mc.gameRenderer.getMainCamera();
                var ndc=daybreakScreenPoint(origin.sourcePoint(),camera.getPosition());
                if(ndc==null)continue;
                if(flight){
                    var eye=camera.getPosition();var point=origin.sourcePoint();
                    if(mc.player.getBoundingBox().clip(eye,point).isPresent())continue;
                    var occlusion=mc.level.clip(new net.minecraft.world.level.ClipContext(eye,point,
                            net.minecraft.world.level.ClipContext.Block.VISUAL,net.minecraft.world.level.ClipContext.Fluid.NONE,mc.player));
                    if(occlusion.getType()!=net.minecraft.world.phys.HitResult.Type.MISS)continue;
                }
                var scope=flight?"flight":"impact";
                try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
                    Files.createDirectories(output);Path file=output.resolve(active.name+"-"+scope+".png");image.writeToFile(file);
                    var row=new JsonObject();row.addProperty("file",file.toString());row.addProperty("phase",scope);row.addProperty("frame",frame);
                    row.addProperty("source_work",origin.work());row.addProperty("projectile",origin.projectile());row.addProperty("cast",origin.cast().cast());
                    row.addProperty("source_pass",origin.sourcePass());row.addProperty("raster_material",draw.material());row.addProperty("vertices",draw.vertices());row.addProperty("instances",draw.instances());
                    row.add("release_world",JSON.toJsonTree(release.point()));row.add("source_world",JSON.toJsonTree(origin.sourcePoint()));row.add("camera_world",JSON.toJsonTree(camera.getPosition()));
                    row.addProperty("travel_blocks",origin.sourcePoint().distanceTo(release.point()));row.addProperty("camera_to_source_blocks",camera.getPosition().distanceTo(origin.sourcePoint()));
                    row.add("source_ndc",JSON.toJsonTree(ndc));row.addProperty("source_pixel_x",(ndc.x+1)*image.getWidth()/2);row.addProperty("source_pixel_y",(1-ndc.y)*image.getHeight()/2);
                    row.addProperty("release_server_tick",release.serverTick());row.addProperty("client_world_tick",mc.level.getGameTime());
                    row.addProperty("camera_yaw",camera.getYRot());row.addProperty("camera_pitch",camera.getXRot());row.add("completed_native_frame_at_capture",completedFrameForPhoto());
                    row.addProperty("view",mc.options.getCameraType().name());row.addProperty("candidate_sha256",candidate);row.addProperty("visual_acceptance",false);
                    if(flight)active.photoRelease=release;
                    active.photos.add(row);photos++;
                }catch(java.io.IOException e){active.failures.add("daybreak_picture_"+scope+":"+e);}
                return;
            }
            return;
        }
        boolean blade=active.inventory==375052471L;String photoScope="";
        if(blade){
            if(active.bladeAttachedRasterFrame==frame&&active.bladeAttachedRasterLatest!=null)photoScope="attached-flight";
            else if(bladeBudget(active).allRemoved()&&active.cleanFrames>=QUIET_FRAMES&&active.bladeAttachedDrawsAfterRemoval==0&&bladeReleaseProofsComplete(active))photoScope="post-terminal-quiet";
            else return;
        }
        boolean fp=mc.options.getCameraType().isFirstPerson();String view=fp?"FP":"TP";for(var v:active.photos){var prior=v.getAsJsonObject();if(blade?prior.has("blade_photo_scope")&&prior.get("blade_photo_scope").getAsString().equals(photoScope):prior.get("view").getAsString().equals(view))return;}
        if((active.inventory==2274196884L)&&(!fp||!phase("SongOfFlameFxPacket",3)))return;
        if(active.inventory==375052471L&&!phase("BladeBarrageFxPacket",1))return;
        if(active.inventory==2274196886L&&!phase("DaybreakFxPacket",1))return;
        if((active.inventory==375052468L||active.inventory==375052469L)&&active.goldenStartupFrame!=frame)return;
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            int low=255,high=0;for(int y=0;y<image.getHeight();y+=Math.max(1,image.getHeight()/16))for(int x=0;x<image.getWidth();x+=Math.max(1,image.getWidth()/16)){int p=image.getPixelRGBA(x,y);int l=((p&255)+((p>>>8)&255)+((p>>>16)&255))/3;low=Math.min(low,l);high=Math.max(high,l);}if(!blade&&(high-low<8||high<12))return;
            Files.createDirectories(output);Path path=output.resolve(active.name+"-"+view+(blade?"-"+photoScope:"")+".png");image.writeToFile(path);
            var row=new JsonObject();row.addProperty("file",path.toString());row.addProperty("view",view);row.addProperty("frame",frame);row.addProperty("tick",mc.level.getGameTime());row.addProperty("candidate_sha256",candidate);row.addProperty("nonblank_sample_range",high-low);row.addProperty("actual_same_frame_startup_work",active.goldenStartupWork);if(blade){row.addProperty("blade_photo_scope",photoScope);row.addProperty("actual_post_terminal_quiet_frames",active.cleanFrames);row.addProperty("all_actual_carriers_REMOVED",bladeBudget(active).allRemoved());row.addProperty("actual_attached_draws_after_REMOVED",active.bladeAttachedDrawsAfterRemoval);row.addProperty("retired_or_proven_never_created_flight_identities",active.bladeDestroyedFlights.size()+active.bladeSuppressedFlights.size());if(photoScope.equals("attached-flight"))row.add("same_frame_actual_attached_flight_draw_RETURN",active.bladeAttachedRasterLatest.deepCopy());row.add("completed_native_frame_at_capture",completedFrameForPhoto());row.addProperty("uniform_or_white_frame_was_not_filtered",true);}row.addProperty("visual_acceptance",false);active.photos.add(row);photos++;
        }catch(Exception e){active.failures.add("actual_frame_capture:"+e);}
    }
    private static int photoLimit(long inventory){return !postureOnly&&(inventory==375052471L||inventory==2274196886L)?2:!postureOnly&&(inventory==375052468L||inventory==375052469L)?1:0;}
    public static boolean clean(String name){var r=RUNS.get(name);return r!=null&&r.cleanFrames>=QUIET_FRAMES;}
    public static boolean wellLandingCompleted(String name){var r=RUNS.get(name);return r!=null&&r.wellLandingCompleted;}
    public static boolean secondaryRetired(String name){var r=RUNS.get(name);if(r==null)return false;var release=new HashSet<Integer>();var removed=new HashSet<Integer>();boolean contact=false;for(var v:r.packets){var p=v.getAsJsonObject();if(!p.get("transport").getAsString().equals("SongOfFlameFxPacket"))continue;int phase=p.get("phase").getAsInt();if(phase==2)release.add(p.get("projectile").getAsInt());if(phase==3)contact=true;if(phase==4)removed.add(p.get("projectile").getAsInt());}return contact&&!release.isEmpty()&&removed.containsAll(release);}
    public static List<String> finish(String name){if(!enabled||!requiredCases.contains(name))return List.of();var r=RUNS.get(name);if(r==null)return List.of("solar_six_no_actual_frame_observation");active=r;
        r.failures.addAll(GoldenActivationAuxiliaryObserver.finish(name));
        audioSnapshot(r,List.of(),true);
        if(r.inventory==2274196886L)joinDaybreakPcm(r);
        if(!expectedAudio(r).isEmpty()){
            for(String work:expectedAudio(r))if(!r.audioStarts.contains(work))r.failures.add("actual_original_audio_start_missing:"+work);
            String companion=maulSustain(r)?"":r.inventory==2747500760L?"80C3B41E:19":r.inventory==2747500761L?"80C3D65A:0":r.inventory==2274196884L?"80C34BDE:7":"";
            if(!companion.isEmpty()&&!r.audioCompanions.contains(companion))r.failures.add("actual_original_audio_companion_missing:"+companion);
            if(r.audioHelpers.isEmpty()||!r.sourceAudioIdle)r.failures.add("actual_source_audio_idle_after_actor_end_missing");
            for(var value:r.sourceAudio){var event=value.getAsJsonObject();long paid=event.get("paid_parent").getAsLong();if(!r.parents.contains(paid)&&r.actionPackets.asList().stream().map(JsonElement::getAsJsonObject).noneMatch(p->p.get("instance").getAsLong()==paid))r.failures.add("actual_source_audio_not_joined_to_paid_parent:"+paid);}
        }
        if(r.inventory==HammerOfSolLifecyclePacket.INVENTORY_HASH){
            var packets=r.packets.asList().stream().map(JsonElement::getAsJsonObject)
                .filter(p->"HammerOfSolLifecyclePacket".equals(p.get("transport").getAsString())).toList();
            var attacks=packets.stream().filter(p->p.get("phase").getAsInt()==HammerOfSolLifecyclePacket.ATTACK).toList();
            if(attacks.isEmpty())r.failures.add("hammer_paid_action_for_release_missing");
            for(var attack:attacks){
                long id=attack.get("action").getAsLong(),start=attack.get("serverTick").getAsLong();
                boolean action=r.actionPackets.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(p->
                    p.get("action").getAsInt()==181&&p.get("instance").getAsLong()==id&&p.get("start").getAsLong()==start);
                var releases=packets.stream().filter(p->p.get("phase").getAsInt()==HammerOfSolLifecyclePacket.RELEASE
                    &&p.get("cast").equals(attack.get("cast"))&&p.get("ordinal").equals(attack.get("ordinal"))
                    &&p.get("action").getAsLong()==id&&p.get("projectile").getAsInt()>0).toList();
                if(!action||releases.size()!=1||releases.getFirst().get("serverTick").getAsLong()-start!=6)
                    r.failures.add("hammer_181_to_own_carrier_source_tick6_missing:"+id);
            }
        }
        if(maulSustain(r)){
            for(String work:List.of("80C3B374:44:-1:80C32DBC","80C3B374:45:-1:80C32DC1"))if(r.maulSustainRestartEpochs.getOrDefault(work,Set.of()).size()<3)r.failures.add("maul_original_5s_repeat_three_actual_drawn_restart_epochs_missing:"+work);
            if(!r.maulMode2||!r.maulMode0||!r.maulSustainDrained)r.failures.add("maul_actual_release_to_end_and_source_drain_missing");
        }
        if(r.sourceFrames==0)r.failures.add("solar_six_no_joined_original_source_raster");if(photoLimit(r.inventory)>0&&r.photos.isEmpty())r.failures.add("solar_six_actual_nonblank_source_frame_missing");
        if(r.inventory==375052468L||r.inventory==375052469L){
            for(int a:List.of(186,187,188))if(r.actions.stream().noneMatch(s->s.startsWith(a+":")))r.failures.add("golden_actual_action_"+a+"_missing");
            if(!goldenPhase("beam")||!goldenPhase("impact"))r.failures.add("golden_delivered_shot_contact_missing");
            for(var value:r.packets){var p=value.getAsJsonObject();if(!p.get("transport").getAsString().equals("GoldenElement"))continue;
                long sourceTick=p.get("sourceTick").getAsLong();boolean accepted=r.actionPackets.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(a->a.get("action").getAsInt()==187&&a.get("start").getAsLong()==sourceTick);
                if(!accepted||!r.parents.contains(p.get("paid_parent_at_delivery").getAsLong()))r.failures.add("golden_event_not_joined_to_actual187_start_and_paid_parent");
                if(p.get("phase").getAsString().equals("beam")&&!r.goldenMuzzleEvents.contains(p.get("event").getAsLong()))r.failures.add("golden_beam_actual_held_muzzle_birth_missing:"+p.get("event").getAsLong());
            }
            if(!r.heldPhases.containsAll(Set.of("ready","iron_sight_idle","iron_sight_fire","fire")))r.failures.add("golden_same_paid_source_ready_ADS_fire_draws_missing");
            if(r.goldenStartupDraws.isEmpty()||r.goldenStartupDraws.asList().stream().map(JsonElement::getAsJsonObject).noneMatch(p->p.get("accepted144_joined").getAsBoolean()))r.failures.add("golden_actual_original_startup_not_joined_to_paid144");
            for(int work:List.of(4,7,27,34))if(r.goldenStartupDraws.asList().stream().map(JsonElement::getAsJsonObject)
                .noneMatch(p->p.get("accepted144_joined").getAsBoolean()&&p.get("source_work").getAsString().startsWith("80C38C62:"+work+":")))
                    r.failures.add("golden_new_original_startup_work_"+work+"_actual_draw_missing");
            if(photoLimit(r.inventory)>0&&r.photos.size()!=1)r.failures.add("golden_actual_same_frame_startup_image_missing");
            if(r.works.stream().noneMatch(s->s.startsWith("80C354E1:"))||r.works.stream().noneMatch(s->s.startsWith("80C354F7:")))r.failures.add("golden_original_shot_contact_raster_join_missing");
        }
        if(name.equals("titan_maul_source_audio")){
            var terminal=r.maulWaveEvents.stream().filter(w->w.stage()==BurningMaulWavePacket.DISTANCE&&w.ordinal()==5
                    &&w.definition()==0x80C30557&&w.travelledSource()==24&&r.parents.contains(w.cast())
                    &&r.actionPackets.asList().stream().map(JsonElement::getAsJsonObject)
                        .anyMatch(a->a.get("action").getAsInt()==185&&a.get("instance").getAsLong()==w.attack())).findFirst();
            if(terminal.isEmpty())r.failures.add("maul_accepted185_ground_wave_did_not_reach_terminal_actor");
            for(int work:List.of(28,29,30,31)){
                String prefix="80C3B48B:"+work+":";
                boolean drawn=r.rasterJoins.asList().stream().map(JsonElement::getAsJsonObject)
                    .anyMatch(row->row.get("source_work").getAsString().startsWith(prefix)&&row.has("source_attack")
                            &&terminal.filter(w->w.cast()==row.getAsJsonObject("cast").get("cast").getAsLong()
                                    &&w.attack()==row.get("source_attack").getAsLong()).isPresent());
                if(!drawn)r.failures.add("maul_terminal_particle_W"+work+"_actual_paid_draw_missing");
            }
            boolean stripDrawn=r.rasterJoins.asList().stream().map(JsonElement::getAsJsonObject)
                    .filter(row->row.get("source_work").getAsString().equals("80C3B48B:31:-1:80C320BD"))
                    .anyMatch(row->row.get("material").getAsString().equals("80C320BA")
                            &&row.get("source_pass").getAsInt()==7&&row.get("vertices").getAsInt()>0
                            &&row.get("instances").getAsInt()>0&&row.has("source_attack")
                            &&terminal.filter(w->w.cast()==row.getAsJsonObject("cast").get("cast").getAsLong()
                                    &&w.attack()==row.get("source_attack").getAsLong()).isPresent());
            if(!stripDrawn)r.failures.add("maul_terminal_W31_third_emitter_actual_strip_draw_missing");
        }
        if(r.inventory==2274196887L&&!r.works.contains("80C3BDCA:6:-1:80C3BD97"))
            r.failures.add("well_W6_swept_particle_draw_not_observed");
        if(r.inventory==375052471L&&r.works.stream().noneMatch(key->key.startsWith("80C38B1A:32:")&&key.endsWith(":80C346D9")))
            r.failures.add("blade_W32_source_particle_draw_not_observed");
        if(r.inventory==375052471L){requireChain(r,"BladeBarrageFxPacket",1,2,3);if(r.works.stream().noneMatch(s->s.startsWith("80C38B1A:"))||r.works.stream().noneMatch(s->s.startsWith("80C38B6D:")))r.failures.add("blade_original_cast_flight_raster_join_missing");
            boolean ordinalJoin=r.packets.asList().stream().map(JsonElement::getAsJsonObject).filter(p->p.get("transport").getAsString().equals("BladeBarrageFxPacket")&&p.get("phase").getAsInt()==1).anyMatch(p->r.flightJoins.contains(p.get("cast").getAsString()+"/"+p.get("projectile").getAsString()+"/"+p.get("ordinal").getAsString()));
            if(!ordinalJoin)r.failures.add("blade_actual_flight_raster_not_joined_to_release_ordinal");
            for(String photoScope:List.of("attached-flight","post-terminal-quiet"))if(r.photos.asList().stream().map(JsonElement::getAsJsonObject).noneMatch(photo->photo.has("blade_photo_scope")&&photo.get("blade_photo_scope").getAsString().equals(photoScope)))r.failures.add("blade_actual_frame_photo_coverage_missing:"+photoScope);

            for(var value:r.packets){var release=value.getAsJsonObject();if("BladeBarrageFxPacket".equals(release.get("transport").getAsString())&&release.get("phase").getAsInt()==1){var cast=new CastId(release.get("owner").getAsInt(),release.get("cast").getAsLong());var removal=bladeServerRemoval(r,cast,release.get("projectile").getAsInt());if(removal==null||removal.get("exactFlightStillTracked").getAsBoolean()||removal.get("exactOwnedTicketsAfterRemoval").getAsInt()!=0)r.failures.add("blade_actual_removed_carrier_retains_ticking_ownership_or_ticket:"+release.get("projectile").getAsInt());}}
            if(r.name.endsWith("_air")){
                var expiry=bladeNaturalExpiries(r);var ordinals=new HashSet<Integer>();for(var value:expiry)ordinals.add(value.getAsJsonObject().get("ordinal").getAsInt());if(expiry.size()!=6||!ordinals.equals(Set.of(6,7,8,9,10,11)))r.failures.add("blade_actual_second_salvo_six_unmodified_flight_expiries_not_observed");
                boolean boundary=expiry.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(row->row.getAsJsonObject("actual_server_flight_tick_continuity").get("actual_chunk_absX_at_least5_seen_entity_ticking").getAsBoolean());if(!boundary)r.failures.add("blade_actual_outside_viewer_chunk_boundary_entity_ticking_not_observed");
                for(var value:expiry)if(!value.getAsJsonObject().get("actual_entity_age_and_remove_writer_prove_flight_expiry").getAsBoolean())r.failures.add("blade_no_contact_removal_not_proven_as_actual_entity_age_expiry:"+value.getAsJsonObject().get("projectile").getAsInt());
            }
            for(var value:r.packets){var packet=value.getAsJsonObject();if("BladeBarrageFxPacket".equals(packet.get("transport").getAsString())&&packet.get("phase").getAsInt()==1){String key=packet.get("cast").getAsLong()+"/"+packet.get("projectile").getAsInt()+"/"+packet.get("ordinal").getAsInt();if(!r.bladeDestroyedFlights.contains(key)&&!r.bladeSuppressedFlights.contains(key))r.failures.add("blade_exact_flight_retirement_or_proven_never_created_suppression_not_observed:"+key);}}
        }
        if(r.inventory==2274196886L){
            var normal=r.activationCallbacks.keySet().stream().filter(paid->r.actionPackets.asList().stream().map(JsonElement::getAsJsonObject)
                .anyMatch(p->(p.get("action").getAsInt()==87||p.get("action").getAsInt()==98)&&p.get("instance").getAsLong()==paid))
                .filter(paid->r.activationCallbacks.get(paid).containsAll(Set.of(2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,28,29,30,31,32,33,38)))
                .filter(paid->r.activationRasters.getOrDefault(paid,Set.of()).containsAll(Set.of(18,19,20,21,22,26)))
                .filter(paid->r.activationAuxiliary.getOrDefault(paid,Set.of()).containsAll(Set.of(7,11,23,24,25,38)))
                .filter(paid->r.activationBodyDraws.getOrDefault(paid,Set.of()).containsAll(Set.of("4/7","14/7","14/8"))).findFirst();
            if(normal.isEmpty())r.failures.add("daybreak_paid_activation_work_callbacks_body_draws_particle_draws_or_auxiliary_consumers_missing");
            else{
                var midRange=r.activationFlareFrames.asList().stream().map(JsonElement::getAsJsonObject)
                    .filter(row->row.get("paid_cast").getAsLong()==normal.get()&&row.has("range_limits")
                        &&row.get("actual_range_and_forward_return").getAsBoolean())
                    .filter(row->{
                        var range=row.getAsJsonArray("range_limits");
                        double distance=row.get("source_distance").getAsDouble();
                        return distance>=range.get(1).getAsDouble()&&distance<=range.get(2).getAsDouble();
                    }).toList();
                if(midRange.stream().noneMatch(row->row.get("actual_query_draws").getAsLong()>0))
                    r.failures.add("daybreak_W25_midrange_actual_visibility_query_missing");
                if(midRange.stream().noneMatch(row->row.get("actual_filtered_visibility").getAsDouble()>0
                        &&row.get("actual_colour_draws").getAsLong()>0))
                    r.failures.add("daybreak_W25_midrange_visible_colour_draw_missing");
                boolean suppressed=r.activationFlareFrames.asList().stream().map(JsonElement::getAsJsonObject)
                    .anyMatch(row->row.get("paid_cast").getAsLong()==normal.get()&&row.has("actual_block_on_sightline")
                        &&row.has("actual_range_and_forward_return")&&row.get("actual_range_and_forward_return").getAsBoolean()
                        &&row.get("actual_query_draws").getAsLong()>0&&row.has("actual_query_result_ready")
                        &&row.get("actual_query_result_ready").getAsBoolean()&&row.get("actual_query_expected_samples").getAsLong()>0
                        &&row.get("actual_query_samples").getAsLong()==0&&row.get("actual_filtered_visibility").getAsDouble()==0
                        &&row.get("actual_colour_draws").getAsLong()==0);
                if(!suppressed)r.failures.add("daybreak_W25_occluding_wall_ready_zero_samples_and_colour_suppression_missing");
            }
            requireChain(r,"DaybreakFxPacket",0,1,3);if(!phase("DaybreakFxPacket",2))r.failures.add("daybreak_real_region_completed_missing");
            boolean positive=r.packets.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(p->p.get("transport").getAsString().equals("DaybreakFxPacket")&&p.get("phase").getAsInt()==1&&p.get("parentTargetDistance").getAsFloat()>0);
            if(!positive)r.failures.add("daybreak_actual_contact_tracking_target_positive_distance_missing");
            for(String phase:List.of("flight","impact"))if(r.photos.asList().stream().map(JsonElement::getAsJsonObject)
                    .noneMatch(row->row.has("phase")&&row.get("phase").getAsString().equals(phase)))
                r.failures.add("daybreak_actual_"+phase+"_picture_missing");
            if(r.daybreakParentDraws.isEmpty()||r.daybreakParentInputs.isEmpty())r.failures.add("daybreak_original_35D10_collected_input_and_actual_raster_missing");
            if(!r.daybreakUnlinkedZero)r.failures.add("daybreak_original_35D10_parent_unlink_zero_not_observed");
            if(r.heldSwordLights.isEmpty())r.failures.add("daybreak_paid_sword_W0_socket_and_light_raster_missing");
        }
        if(r.inventory==2274196884L){if(!phase("SongOfFlameFxPacket",0)||!phase("SongOfFlameFxPacket",5)||!phase("SongOfFlameFxPacket",1))r.failures.add("song_actual_start_primary_stop_missing");if(r.songPrimaryDraws.isEmpty())r.failures.add("song_actual_primary_301C6_stage7_same_paid_parent_draw_missing");requireChain(r,"SongOfFlameFxPacket",2,3,4);}
        if(r.inventory==2274196887L){requireWell(r);if(!r.wellLandingCompleted||r.wellSustainFrames<10)r.failures.add("well_live_field_and_original_landing_timeline_completion_missing");}
        if(r.cleanFrames<QUIET_FRAMES)r.failures.add("solar_six_actual_source_cleanup_not_observed");r.finished=true;persist();return List.copyOf(new LinkedHashSet<>(r.failures));
    }
    private static void requireChain(Run r,String type,int release,int contact,int removed){
        var rel=new LinkedHashMap<Integer,JsonObject>();var con=new HashMap<Integer,JsonObject>();var rem=new HashMap<Integer,JsonObject>();
        for(var v:r.packets){var p=v.getAsJsonObject();if(!p.get("transport").getAsString().equals(type))continue;int phase=p.get("phase").getAsInt(),id=p.get("projectile").getAsInt();if(id<0)continue;if(phase==release)rel.put(id,p);else if(phase==contact)con.put(id,p);else if(phase==removed)rem.put(id,p);}
        if(rel.isEmpty()||con.isEmpty())r.failures.add(type+"_actual_release_contact_missing");
        for(var e:rel.entrySet()){
            var a=e.getValue();var b=rem.get(e.getKey());
            if(b==null||!sameCarrier(type,a,b)||tick(a)>tick(b)||order(a)>=order(b))r.failures.add(type+"_same_parent_projectile_remove_missing:"+e.getKey());
        }
        for(var e:con.entrySet()){
            var a=rel.get(e.getKey());var c=e.getValue();
            if(a==null||!sameCarrier(type,a,c)||tick(a)>tick(c)||order(a)>=order(c))r.failures.add(type+"_release_contact_identity_or_order_mismatch");
        }
    }
    private static void requireWell(Run run){
        var starts=wellPackets(run,0);if(starts.isEmpty())run.failures.add("well_actual_paid_START_missing");
        for(var start:starts){long paid=start.get("cast").getAsLong();
            boolean accepted=run.actionPackets.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(p->p.get("entityId").getAsInt()==start.get("owner").getAsInt()&&p.get("instance").getAsLong()==paid&&p.get("start").getAsLong()==start.get("acceptedStart").getAsLong());
            if(!accepted)run.failures.add("well_START_not_joined_to_actual_paid_action:"+paid);
            if(!run.wellBdcaDrawParents.contains(paid))run.failures.add("well_BDCA_actual_colour_or_distortion_draw_missing:"+paid);
            if(!run.wellCoreStartedParents.contains(paid))run.failures.add("well_BDCA_actual_core_work20_24_callbacks_missing:"+paid);
            var deploy=wellPackets(run,1).stream().filter(p->sameWellParent(start,p)&&p.get("fieldEvent").getAsLong()>0&&order(start)<order(p)).findFirst().orElse(null);
            if(deploy==null||!run.wellDeployJoinedParents.contains(paid))run.failures.add("well_DEPLOY_actual_fieldEvent_join_missing:"+paid);
            else{long fieldEvent=deploy.get("fieldEvent").getAsLong();boolean raster=run.rasterJoins.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(p->p.get("source_work").getAsString().startsWith("80C3BE47:")&&p.getAsJsonObject("cast").get("owner").getAsInt()==deploy.get("owner").getAsInt()&&p.getAsJsonObject("cast").get("cast").getAsLong()==fieldEvent);if(!raster)run.failures.add("well_deployed_BE47_actual_fieldEvent_raster_missing:"+paid);}
            // Normal server completion publishes END; only interruption publishes STOP.
            if(java.util.stream.Stream.concat(wellPackets(run,2).stream(),wellPackets(run,3).stream()).noneMatch(p->sameWellParent(start,p)&&order(p)>order(deploy==null?start:deploy)))run.failures.add("well_same_paid_END_or_STOP_missing:"+paid);
        }
    }
    private static boolean sameCarrier(String type,JsonObject a,JsonObject b){return a.get("cast").getAsLong()==b.get("cast").getAsLong()&&(!type.equals("BladeBarrageFxPacket")||a.get("ordinal").getAsInt()==b.get("ordinal").getAsInt());}
    private static int order(JsonObject p){return p.get("receive_order").getAsInt();}
    private static long tick(JsonObject p){return p.get(p.has("sourceTick")?"sourceTick":"serverTick").getAsLong();}
    private static boolean phase(String type,int phase){return active.packets.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(p->p.get("transport").getAsString().equals(type)&&p.get("phase").getAsInt()==phase);}
    private static boolean goldenPhase(String phase){return active.packets.asList().stream().map(JsonElement::getAsJsonObject).anyMatch(p->p.get("transport").getAsString().equals("GoldenElement")&&p.get("phase").getAsString().equals(phase));}
    private static Object staticField(String name,String key){try{return field(Class.forName("com.atlanticpho.destiny2mod.client.render."+name),key);}catch(ClassNotFoundException e){return null;}}
    private static Object staticRead(String name,String key){try{return read(Class.forName("com.atlanticpho.destiny2mod.client.render."+name),key);}catch(ClassNotFoundException e){throw new IllegalStateException("Expected production reader is absent: "+name,e);}}
    private static Object field(Object value,String key){if(value==null)return null;Class<?> type=value instanceof Class<?> c?c:value.getClass();for(Class<?> c=type;c!=null;c=c.getSuperclass())try{var f=c.getDeclaredField(key);f.setAccessible(true);return f.get(value instanceof Class<?>?null:value);}catch(NoSuchFieldException e){}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}return null;}
    static Object read(Object value,String key){if(value==null)return null;var type=value instanceof Class<?> c?c:value.getClass();try{var method=type.getDeclaredMethod(key);method.setAccessible(true);return method.invoke(value instanceof Class<?>?null:value);}catch(NoSuchMethodException e){return field(value,key);}catch(ReflectiveOperationException e){throw new IllegalStateException("Read-only production getter failed: "+type.getName()+"#"+key,e);}}
    private static Number number(Object value,String key){var result=read(value,key);if(result instanceof Number number)return number;throw new IllegalStateException("Expected actual numeric getter: "+key);}
    private static CastId id(Object actual){return new CastId(number(actual,"owner").intValue(),number(actual,"cast").longValue());}
    private static String particleRasterSlot(Object particle){try{var method=particle.getClass().getDeclaredMethod("requireSlot",int.class);method.setAccessible(true);return (String)method.invoke(particle,24);}catch(ReflectiveOperationException e){throw new IllegalStateException("Read-only original particle raster slot unavailable",e);}}
    private static Collection<?> values(Object value){return value instanceof Map<?,?> m?m.values():List.of();}
    private static Collection<?> collection(Object value){return value instanceof Collection<?> c?c:List.of();}
    private static void persist(){
        GoldenActivationAuxiliaryObserver.persist();
        if(!enabled)return;var doc=new JsonObject();doc.addProperty("candidate_sha256",candidate);
        doc.addProperty("complete",RUNS.keySet().containsAll(requiredCases)&&requiredCases.stream().allMatch(name->RUNS.get(name).finished));
        doc.add("required_current_case_names",JSON.toJsonTree(requiredCases));
        doc.addProperty("visual_acceptance",false);doc.addProperty("prior_screenshots",PRIOR_SCREENSHOTS);doc.addProperty("current_screenshots",photos-PRIOR_SCREENSHOTS);doc.addProperty("screenshots",photos);doc.addProperty("maximum_screenshots",MAXIMUM_SCREENSHOTS);doc.addProperty("maximum_current_screenshots",MAXIMUM_SCREENSHOTS-PRIOR_SCREENSHOTS);doc.addProperty("d40d_probe_enabled",false);
        doc.addProperty("observer_advances_source",false);doc.addProperty("observer_injects_hit_or_private_state",false);
        var rows=new JsonArray();
        for(var r:RUNS.values()){
            var row=new JsonObject();row.addProperty("case",r.name);row.addProperty("inventory",r.inventory);row.addProperty("finished",r.finished);
            row.addProperty("supported_scope_checks_passed",r.finished&&r.failures.isEmpty());row.addProperty("whole_native_super_complete",false);
            row.addProperty("source_frames",r.sourceFrames);row.addProperty("quiet_frames",r.cleanFrames);
            row.addProperty("current_screenshot_limit",photoLimit(r.inventory));
            row.add("actual_parents",JSON.toJsonTree(r.parents));row.add("actual_actions",JSON.toJsonTree(r.actions));row.add("accepted_action_packets",r.actionPackets);
            row.add("actual_source_works",JSON.toJsonTree(r.works));row.add("actual_effect_geometry_submissions",r.rasterJoins);row.add("actual_held_source_draws",r.heldDraws);
            if(!expectedAudio(r).isEmpty()){var audio=new JsonObject();audio.add("actual_source_events",r.sourceAudio);audio.add("companion_tails_with_observed_start_in_previous_case",JSON.toJsonTree(r.previousAudioTails));audio.add("actual_idle_state_changes",r.audioStates);audio.add("required_original_works",JSON.toJsonTree(expectedAudio(r)));audio.addProperty("actual_helpers_seen",r.audioHelpers.size());audio.addProperty("all_source_audio_idle",r.sourceAudioIdle);audio.addProperty("audibility_accepted",false);row.add("actual_original_audio",audio);}
            if(r.name.equals("titan_maul_source_audio")){
                row.add("actual_ground_wave_events",JSON.toJsonTree(r.maulWaveEvents));
                row.add("terminal_w31_strip_before_submission",r.maulTerminalStripStates);
            }
            row.add("actual_packets",r.packets);row.add("actual_frames",r.frames);row.add("images",r.photos);row.add("failures",JSON.toJsonTree(r.failures));
            if(r.inventory==2274196887L){row.addProperty("landing_source_timeline_completed_while_field_live",r.wellLandingCompleted);row.addProperty("actual_live_field_frames_after_source",r.wellSustainFrames);var well=new JsonObject();well.add("actual_start_scene_snapshots",r.wellSnapshots);well.add("BDCA_colour_or_distortion_paid_casts",JSON.toJsonTree(r.wellBdcaDrawParents));well.add("core_work20_24_started_callback_paid_casts",JSON.toJsonTree(r.wellCoreStartedParents));well.add("DEPLOY_fieldEvent_joined_paid_casts",JSON.toJsonTree(r.wellDeployJoinedParents));well.add("naturally_drained_start_paid_casts",JSON.toJsonTree(r.wellNaturalTailParents));well.add("actual_category22_field_preparations",r.wellFieldPreparations);well.addProperty("core_work_scope","20/21/22 category15 world impulse,23 category17 water interface,24 category22 field preparation; callback admission is separate from scene colour drawing");well.addProperty("serial_timing_evidence_scope","Offline SourceReader WellBdcaSourceGraphCheck.check executes original Work19/group9-to-10; MC frame snapshots do not assert an unobserved wait interval");row.add("well_bdca_actual_lifecycle",well);}
            if(maulSustain(r)){var sustain=new JsonObject();sustain.add("actual_original_W44_W45_drawn_restart_epochs",r.maulSustainDraws);sustain.add("actual_mode_and_drain_states",r.maulSustainStates);sustain.add("unique_drawn_handles_by_original_work",JSON.toJsonTree(r.maulSustainHandles));sustain.add("unique_drawn_restart_epochs_by_original_work",JSON.toJsonTree(r.maulSustainRestartEpochs));sustain.addProperty("repeat_identity","original work + actual head handle + active restartClock80, joined to a subsequent same-frame successful draw; end tail deadline excluded");sustain.addProperty("actual_mode2_seen",r.maulMode2);sustain.addProperty("actual_mode0_seen",r.maulMode0);sustain.addProperty("actual_sources_drained",r.maulSustainDrained);sustain.addProperty("visual_acceptance",false);row.add("maul_original_sustained_particles",sustain);}
            if(r.inventory==375052471L){var budget=bladeBudget(r);var tail=new JsonObject();tail.add("actual_cpu128_sources",r.bladeTailSources);tail.addProperty("all_actual_carriers_removed",budget.allRemoved());tail.addProperty("last_removed_server_tick",budget.lastRemoved());tail.addProperty("actual_carrier_deadline",budget.carrierDeadline());tail.addProperty("tail_deadline_source_ticks",budget.tailDeadline());tail.addProperty("observed_stopped_entry_deadline_source_ticks",r.bladeStoppedDeadline);tail.addProperty("watchdog_deadline_source_ticks",budget.watchdogDeadline());tail.addProperty("actual_watchdog_frames",r.bladeWatchdogFrames);tail.addProperty("required_quiet_frames",QUIET_FRAMES);row.add("actual_tail_finish_budget",tail);row.add("actual_flight_owner_registry28_retirements",r.bladeOwnerRetirements);row.add("actual_no_contact_flight_expiry_chains",bladeNaturalExpiries(r));row.add("actual_flight_release_RETURN_witnesses",r.bladeReleaseReturns);row.add("actual_server_carrier_remove_RETURN_witnesses",r.bladeServerRemovals);row.add("actual_server_flight_tick_RETURN_witnesses",r.bladeFlightTicks);row.add("actual_never_created_terminal_suppressed_flights",JSON.toJsonTree(r.bladeSuppressedFlights));row.addProperty("attached_flight_actual_draws_after_REMOVED",r.bladeAttachedDrawsAfterRemoval);row.addProperty("flight_retirement_scope","Actual MC REMOVED invokes recovered owner registry28. Original definitionFlags44 bit0 selects attached releases; detached free source tails retain their authored CPU clocks. CONTACT owns a separate source scene.");row.add("actual_guardian_recipient_draws",r.bladeRecipientDraws);row.addProperty("guardian_recipient_status",r.bladeDamage.isEmpty()?"NOT_EXERCISED_NO_REAL_GUARDIAN_DAMAGE":r.bladeRecipientDraws.isEmpty()?"DAMAGE_RECEIVED_NO_COMPLETED_RECIPIENT_DRAW":"COMPLETED_DRAW_JOINED_TO_ORIGINAL_CARRIER_AND_ACTUAL_TARGET");row.addProperty("unclosed","BA83 combatant actor has no verified MC tag/target surface producer; BA81 conditional parent and HEAD inputs remain open");}
            if(r.inventory==375052468L||r.inventory==375052469L){row.add("actual_shot_muzzle_births",r.goldenMuzzleBirths);row.add("actual_original_activation_draws",r.goldenStartupDraws);row.addProperty("unclosed","sixth held original parent ports; not replaced with zero");}
            if(r.inventory==2274196884L){row.add("actual_primary_body_stage7",r.songPrimaryDraws);row.addProperty("primary_native_surface_scope","Original301CE/B0F0.8s actor, Work2 80BA7B45 and Work5 stage7 301C6 require actual completed draw of the same paid parent; Work74 preserves original query-miss for absent MC interface4/property handle");}
            if(r.inventory==2274196886L){
                var activation=new JsonObject();activation.add("started_by_paid_cast",JSON.toJsonTree(r.activationCallbacks));activation.add("particle_submissions_by_paid_cast",JSON.toJsonTree(r.activationRasters));activation.add("body_submissions_by_paid_cast",JSON.toJsonTree(r.activationBodyDraws));activation.add("actual_body_and_particle_draws",r.activationDraws);
                activation.add("W25_per_rendered_frame",r.activationFlareFrames);activation.add("actual_screen_and_flare_consumers",r.activationAuxiliarySamples);row.add("daybreak_normal_activation",activation);
                row.add("daybreak_paid_W33_nonzero_PCM_samples",JSON.toJsonTree(r.paidDaybreakSamples));
                row.add("daybreak_held_sword_W0_raster",r.heldSwordLights);
                var parent=new JsonObject();parent.add("actual_collected_CPU_inputs",r.daybreakParentInputs);parent.add("actual_35D10_geometry_draws",r.daybreakParentDraws);parent.addProperty("actual_parent_unlink_zero_observed",r.daybreakUnlinkedZero);parent.addProperty("input_scope","Original interface5E0+20/C3A1AA/selector14 target distance, actual server steering target measured at contact; no clock/paid boolean. CONTACT and REMOVED may share a tick, so a positive CONTACT does not require a nonzero post-unlink CPU value.");row.add("daybreak_original_parent_distance",parent);row.addProperty("unclosed","35C9C named socket follows original absent branch; native targeting algorithm remains a separate MC steering adapter");}
            rows.add(row);
        }
        doc.add("cases",rows);
        try{Files.createDirectories(output);Files.writeString(output.resolve("source_lifecycle.json"),JSON.toJson(doc));}
        catch(Exception e){throw new IllegalStateException("Solar six evidence write failed",e);}
        if(RUNS.values().stream().anyMatch(r->r.inventory==2274196886L))FeedbackDaybreakGeometryProbe.finish(output,candidate);
    }
    private NativeSolarSixFxClientObserver(){}
}
